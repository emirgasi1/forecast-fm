package com.emirgasic.forecastfm.data.model

enum class TimeOfDay {
    MORNING,
    AFTERNOON,
    EVENING,
    NIGHT;

    companion object {
        fun current(): TimeOfDay {
            val hour = java.time.LocalTime.now().hour
            return when (hour) {
                in 5..11 -> MORNING
                in 12..16 -> AFTERNOON
                in 17..20 -> EVENING
                else -> NIGHT
            }
        }

        fun from(raw: String?): TimeOfDay? = when (raw?.trim()?.lowercase()) {
            "morning" -> MORNING
            "afternoon" -> AFTERNOON
            "evening" -> EVENING
            "night", "late night", "midnight" -> NIGHT
            else -> null
        }
    }
}