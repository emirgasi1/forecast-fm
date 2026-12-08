package com.emirgasic.forecastfm.utils

import com.emirgasic.forecastfm.R

object TagIconMapper {

    fun getIconForTag(tag: String): Int {
        return when (tag.lowercase().trim()) {
            "morning coffee" -> R.drawable.coffee
            "studying" -> R.drawable.library_big
            "late night walk" -> R.drawable.moon
            "rainy day" -> R.drawable.cloud_rain_wind
            "reading" -> R.drawable.library_big
            "cozy evening" -> R.drawable.moon
            "relaxing" -> R.drawable.moon
            "working" -> R.drawable.library_big
            "afternoon" -> R.drawable.sun
            "winter walk" -> R.drawable.snowflake
            "cozy night" -> R.drawable.moon
            "hot chocolate" -> R.drawable.coffee
            "evening drive" -> R.drawable.moon
            "night out" -> R.drawable.ic_nav_music_solid
            "party" -> R.drawable.flame
            "traditional evening" -> R.drawable.ic_nav_music_solid
            "romantic dinner" -> R.drawable.ic_nav_feed_outline
            "culture" -> R.drawable.library_big
            "shop" -> R.drawable.library_big
            "shopping" -> R.drawable.library_big
            "nightlife" -> R.drawable.ic_nav_music_solid
            "restaurant" -> R.drawable.coffee
            "cafe" -> R.drawable.coffee
            else -> R.drawable.ic_nav_music_solid
        }
    }
}