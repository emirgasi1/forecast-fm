package com.emirgasic.forecastfm.feature.locationdetails.placerecommendation

import com.emirgasic.forecastfm.core.onboarding.OnboardingPreferencesSnapshot
import com.emirgasic.forecastfm.data.model.Place
import kotlin.math.abs

data class RankedPlaceResult(
    val places: List<Place>,
    val reasonsByPlaceId: Map<String, String>
)

object PlaceRecommendationRanker {

    private var latestReasons: Map<String, String> = emptyMap()

    private val outdoorScenic = setOf(
        "viewpoint", "park", "garden", "picnic_site", "camp_site", "attraction"
    )
    private val indoorCozy = setOf(
        "cafe", "internet_cafe", "library", "museum", "gallery", "theatre", "arts_centre", "restaurant"
    )
    private val adultOnly = setOf(
        "nightclub", "casino", "bar", "pub"
    )
    private val clubOrCasino = setOf(
        "nightclub", "casino"
    )
    private val kidUnfriendly = setOf(
        "playground", "kindergarten"
    )
    private val colleagueFriendly = setOf(
        "cafe", "restaurant", "fast_food", "bar", "pub"
    )

    fun reasonForPlace(placeId: String): String = latestReasons[placeId].orEmpty()

    fun rank(
        allPlaces: List<Place>,
        snapshot: OnboardingPreferencesSnapshot?,
        category: String,
        companion: String,
        weather: String,
        ageGroup: String
    ): RankedPlaceResult {
        val catFilter = category.trim().lowercase()
        val compFilter = companion.trim().lowercase()
        val weatherFilter = weather.trim().lowercase()
        val ageFilter = ageGroup.trim().lowercase()
        val signature = "$catFilter|$compFilter|$weatherFilter|$ageFilter".hashCode()

        val strictMatches = allPlaces.filter { place ->
            val pCat = place.category.lowercase()
            val matchesCat = catFilter.isEmpty() || catFilter == "all" || pCat.contains(catFilter)
            val matchesComp = when (compFilter) {
                "", "alone", "friends", "partner" -> true
                "family" -> pCat !in adultOnly
                "colleagues" -> pCat in colleagueFriendly
                else -> true
            }
            val matchesAge = if (ageFilter == "all ages") pCat !in adultOnly else true
            matchesCat && matchesComp && matchesAge
        }

        val pool = strictMatches.ifEmpty { allPlaces }

        val scored = pool.map { place ->
            val (score, reason) = scorePlace(
                place = place,
                snapshot = snapshot,
                catFilter = catFilter,
                compFilter = compFilter,
                weatherFilter = weatherFilter,
                ageFilter = ageFilter
            )
            Triple(place, score, reason)
        }

        val sorted = scored.sortedWith(
            compareByDescending<Triple<Place, Int, String>> { it.second }
                .thenBy { abs((it.first.id.ifEmpty { it.first.name }).hashCode() xor signature) }
        )

        val reasonsMap = sorted.associate { it.first.id to it.third }
        latestReasons = reasonsMap

        return RankedPlaceResult(
            places = sorted.map { it.first },
            reasonsByPlaceId = reasonsMap
        )
    }

    private fun scorePlace(
        place: Place,
        snapshot: OnboardingPreferencesSnapshot?,
        catFilter: String,
        compFilter: String,
        weatherFilter: String,
        ageFilter: String
    ): Pair<Int, String> {
        val pCat = place.category.lowercase()
        val text = "${place.name} ${place.category} ${place.description.orEmpty()}".lowercase()
        var score = 0
        val reasons = mutableListOf<String>()

        if (weatherFilter.isNotEmpty()) {
            val delta = weatherPoints(pCat, text, weatherFilter, 4)
            score += delta
            if (delta > 0) reasons += "$weatherFilter fit"
        }
        if (ageFilter.isNotEmpty()) {
            val delta = agePoints(pCat, text, ageFilter, 4)
            score += delta
            if (delta > 0) reasons += "$ageFilter fit"
        }
        if (compFilter.isNotEmpty()) {
            val delta = companionPoints(pCat, text, compFilter, 4)
            score += delta
            if (delta > 0) reasons += "$compFilter fit"
        }
        if (catFilter.isNotEmpty() && catFilter != "all" && pCat.contains(catFilter)) {
            score += 3
            reasons += catFilter.replaceFirstChar { it.uppercase() }
        }

        if (snapshot != null && snapshot.onboardingCompleted) {
            snapshot.placeCategories.forEach { pref ->
                val p = pref.lowercase()
                if (p.isNotEmpty() && (p in pCat || p in text)) {
                    score += 3
                    if (reasons.size < 2) reasons += pref
                }
            }
            if (compFilter.isEmpty()) {
                snapshot.companions.forEach { comp ->
                    val delta = companionPoints(pCat, text, comp.lowercase(), 2)
                    score += delta
                    if (delta > 0 && reasons.size < 2) reasons += comp
                }
            }
            if (weatherFilter.isEmpty()) {
                snapshot.weatherPrefs.forEach { w ->
                    val delta = weatherPoints(pCat, text, w.lowercase(), 2)
                    score += delta
                    if (delta > 0 && reasons.size < 2) reasons += w
                }
            }
            if (ageFilter.isEmpty() && !snapshot.ageGroup.isNullOrBlank()) {
                score += agePoints(pCat, text, snapshot.ageGroup.lowercase(), 2)
            }
            snapshot.moods.forEach { mood ->
                val m = mood.lowercase()
                when {
                    "chill" in m || "cozy" in m || "relaxed" in m ->
                        if (pCat in indoorCozy) score += 2
                    "focused" in m || "productive" in m || "study" in m ->
                        if ("cafe" in pCat || "library" in pCat) score += 3
                    "energetic" in m || "social" in m || "active" in m ->
                        if (pCat in outdoorScenic || pCat in adultOnly) {
                            score += 2
                            if (reasons.size < 2) reasons += mood
                        }
                }
            }
            snapshot.musicGenres.forEach { genre ->
                val g = genre.lowercase()
                if (g.isNotEmpty() && g in text) score += 2
            }
        }

        val label = if (reasons.isEmpty()) {
            place.category.replace("_", " ").replaceFirstChar { it.uppercase() }
        } else {
            reasons.distinct().take(2).joinToString(" · ")
        }
        return score to label
    }

    private fun weatherPoints(pCat: String, text: String, key: String, w: Int): Int = when {
        "sunny" in key || "hot" in key || "clear" in key -> when {
            pCat in outdoorScenic -> w + 3
            "terrace" in text || "garden" in text || "view" in text -> w + 2
            pCat in indoorCozy -> w
            pCat in clubOrCasino -> -3
            else -> 0
        }
        "rain" in key || "snow" in key -> when {
            pCat in indoorCozy && pCat !in outdoorScenic -> w + 3
            "fast_food" == pCat || "fast food" in text -> w + 1
            pCat in outdoorScenic -> -(w + 4)
            else -> 0
        }
        "cloud" in key || "crisp" in key -> when {
            "viewpoint" in pCat || pCat in indoorCozy -> w + 2
            else -> 0
        }
        else -> 0
    }

    private fun agePoints(pCat: String, text: String, key: String, w: Int): Int = when {
        "teen" in key -> when {
            pCat in clubOrCasino -> -(w + 4)
            "fast_food" == pCat || "fast food" in text -> w + 3
            "cafe" in pCat || "park" in pCat || "playground" in pCat || "library" in pCat -> w + 2
            else -> 0
        }
        "18" in key || "young" in key -> when {
            "playground" in pCat -> -3
            "cafe" in pCat || pCat in adultOnly || "viewpoint" in pCat || "museum" in pCat -> w + 2
            else -> 0
        }
        "senior" in key || "65" in key -> when {
            pCat in clubOrCasino || "playground" in pCat -> -(w + 3)
            "džamija" in text || "mosque" in text || pCat in indoorCozy || "park" in pCat -> w + 3
            else -> 0
        }
        "adult" in key -> when {
            "restaurant" in pCat || "cafe" in pCat || "museum" in pCat || "viewpoint" in pCat -> w + 2
            else -> 0
        }
        else -> 0
    }

    private fun companionPoints(pCat: String, text: String, key: String, w: Int): Int = when {
        "alone" in key || "solo" in key -> when {
            "fast_food" == pCat || "fast food" in text -> w + 3
            "cafe" in pCat || "library" in pCat || "museum" in pCat || "viewpoint" in pCat -> w + 2
            else -> 0
        }
        "partner" in key || "date" in key -> when {
            "viewpoint" in pCat || "park" in pCat || "cafe" in pCat || "restaurant" in pCat -> w + 2
            pCat in kidUnfriendly -> -2
            else -> 0
        }
        "family" in key || "kid" in key -> when {
            pCat in adultOnly -> -(w + 3)
            "park" in pCat || "garden" in pCat || "playground" in pCat || "restaurant" in pCat -> w + 2
            else -> 0
        }
        "friend" in key -> when {
            "cafe" in pCat || "restaurant" in pCat || pCat in adultOnly || "viewpoint" in pCat -> w + 2
            else -> 0
        }
        "colleague" in key -> when {
            pCat in colleagueFriendly -> w + 2
            pCat in clubOrCasino -> -3
            else -> 0
        }
        else -> 0
    }
}