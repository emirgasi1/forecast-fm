package com.emirgasic.forecastfm.core.theme

import com.emirgasic.forecastfm.data.model.TimeOfDay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Calendar

enum class AppTheme {
    AUTO,
    MORNING,
    AFTERNOON,
    NIGHT
}

object ThemeManager {

    private val _selectedTheme = MutableStateFlow(AppTheme.AUTO)
    val selectedTheme: StateFlow<AppTheme> = _selectedTheme.asStateFlow()

    fun setTheme(theme: AppTheme) {
        _selectedTheme.value = theme
    }

    fun resolveTheme(): AppTheme {
        val selected = _selectedTheme.value
        return if (selected == AppTheme.AUTO) autoThemeForTimeOfDay() else selected
    }

    fun currentHour(): Int {
        return Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    }

    private fun autoThemeForTimeOfDay(): AppTheme {
        return when (TimeOfDay.current()) {
            TimeOfDay.MORNING -> AppTheme.MORNING
            TimeOfDay.AFTERNOON -> AppTheme.AFTERNOON
            TimeOfDay.EVENING -> AppTheme.NIGHT
            TimeOfDay.NIGHT -> AppTheme.NIGHT
        }
    }
}