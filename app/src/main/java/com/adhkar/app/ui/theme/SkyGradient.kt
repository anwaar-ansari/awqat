package com.adhkar.app.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.adhkar.app.core.model.AdhkarWindow

/**
 * The sky gradient shifts with the timeline: pre-dawn indigo, morning
 * blue, bright day, golden afternoon, sunset, night.
 */
fun skyGradientFor(window: AdhkarWindow, dark: Boolean): Brush {
    val (top, bottom) = when (window) {
        AdhkarWindow.WAKING ->
            if (dark) Color(0xFF1B2A45) to Color(0xFF33456B)
            else Color(0xFFBBD3EE) to Color(0xFFE9F2FB)

        AdhkarWindow.NIGHT_LAST_THIRD ->
            if (dark) Color(0xFF0A0F1E) to Color(0xFF16233E)
            else Color(0xFF8AA6C9) to Color(0xFFCBD9EA)

        AdhkarWindow.FAJR_MORNING ->
            if (dark) Color(0xFF2A3350) to Color(0xFF4A5578)
            else Color(0xFFF2C79B) to Color(0xFFFBEAD5)

        AdhkarWindow.DUHA_DAYWORK ->
            if (dark) Color(0xFF1F2C45) to Color(0xFF3D5070)
            else Color(0xFF9CC4EC) to Color(0xFFDDECFA)

        AdhkarWindow.DHUHR_MEALS ->
            if (dark) Color(0xFF22314C) to Color(0xFF44608A)
            else Color(0xFF8FBDE8) to Color(0xFFD5E9F8)

        AdhkarWindow.ASR_EVENING ->
            if (dark) Color(0xFF2B2740) to Color(0xFF57503F)
            else Color(0xFFD9B77E) to Color(0xFFF6E7C6)

        AdhkarWindow.MAGHRIB_HOME ->
            if (dark) Color(0xFF33203A) to Color(0xFF6B3A46)
            else Color(0xFFE2946B) to Color(0xFFF8DCC8)

        AdhkarWindow.ISHA_SLEEP ->
            if (dark) Color(0xFF0C1220) to Color(0xFF1E2A44)
            else Color(0xFF7C93B8) to Color(0xFFBCC8DD)

        AdhkarWindow.NONE ->
            if (dark) Color(0xFF1A2230) to Color(0xFF2C374B)
            else Color(0xFFC4D2E2) to Color(0xFFE7EDF4)
    }
    return Brush.verticalGradient(listOf(top, bottom))
}
