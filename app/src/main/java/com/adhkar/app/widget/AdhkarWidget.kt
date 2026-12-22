package com.adhkar.app.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalContext
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.adhkar.app.AdhkarApplication
import com.adhkar.app.MainActivity
import com.adhkar.app.core.settings.ReadingMode
import kotlinx.coroutines.flow.first
import java.time.Instant

class AdhkarWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = AdhkarWidget()
}

data class WidgetModel(
    val windowLabel: String,
    val arabic: String?,
    val count: Int,
    val modeLabel: String,
    val hasLocation: Boolean,
)

/**
 * Home-screen widget (and lock-screen where the launcher supports widget
 * categories): shows the current adhkar window and the first dua for it in
 * the active reading mode. Tapping opens the app.
 */
class AdhkarWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val model = loadModel(context)
        provideContent { WidgetBody(model) }
    }

    private suspend fun loadModel(context: Context): WidgetModel {
        val container = (context.applicationContext as? AdhkarApplication)?.container
            ?: return WidgetModel("Adhkar", null, 0, "", false)
        val location = container.settingsRepository.locationFlow.first()
        val mode = container.settingsRepository.readingModeFlow.first()
        val latitude = location.latitude
        val longitude = location.longitude
        if (!location.isUsable || latitude == null || longitude == null) {
            return WidgetModel("Adhkar", null, 0, "", false)
        }

        val provider = container.prayerProviderFactory.providerFor(latitude, longitude)
        val at = container.windowEngine.windowAt(Instant.now(), location.resolvedZone, provider)
        val entries = container.adhkarRepository.observeAll().first()
            .filter { it.window == at.window }
            .filter { mode == ReadingMode.FULL || it.essential }
            .sortedBy { it.sortOrder }
        val first = entries.firstOrNull()
        return WidgetModel(
            windowLabel = at.window.label,
            arabic = first?.arabic,
            count = entries.size,
            modeLabel = if (mode == ReadingMode.ESSENTIAL) "Essential" else "Full",
            hasLocation = true,
        )
    }
}

@Composable
private fun WidgetBody(model: WidgetModel) {
    val background = ColorProvider(Color(0xFF10192E))
    val foreground = ColorProvider(Color(0xFFF2E8D5))
    val muted = ColorProvider(Color(0xFF9FB0C8))
    val context = LocalContext.current

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(background)
            .cornerRadius(20.dp)
            .clickable(actionStartActivity(Intent(context, MainActivity::class.java)))
            .padding(14.dp),
    ) {
        Text(
            "NOW",
            style = TextStyle(color = muted, fontSize = 10.sp, fontWeight = FontWeight.Medium),
        )
        Text(
            model.windowLabel,
            style = TextStyle(color = foreground, fontSize = 16.sp, fontWeight = FontWeight.Bold),
            maxLines = 1,
        )
        Spacer(GlanceModifier.height(6.dp))
        val arabic = model.arabic
        if (arabic != null) {
            Text(
                arabic.take(140),
                style = TextStyle(color = foreground, fontSize = 17.sp),
                maxLines = 2,
            )
            Spacer(GlanceModifier.height(6.dp))
            Text(
                "${model.count} ${if (model.count == 1) "dua" else "duas"} · ${model.modeLabel} · tap to read",
                style = TextStyle(color = muted, fontSize = 11.sp),
                maxLines = 1,
            )
        } else {
            Text(
                if (model.hasLocation) {
                    "Nothing for this window in ${model.modeLabel} mode — tap to open."
                } else {
                    "Choose a city in Adhkar to see your current window."
                },
                style = TextStyle(color = muted, fontSize = 13.sp),
                maxLines = 2,
            )
        }
    }
}
