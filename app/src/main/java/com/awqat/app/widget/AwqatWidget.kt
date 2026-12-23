package com.awqat.app.widget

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
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.awqat.app.AwqatApplication
import com.awqat.app.MainActivity
import com.awqat.app.core.settings.ReadingMode
import kotlinx.coroutines.flow.first
import java.time.Instant

class AwqatWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = AwqatWidget()
}

private val WidgetNight = 0xFF130C02.toInt().let { Color(it) }
private val WidgetCream = 0xFFF6F1E7.toInt().let { Color(it) }
private val WidgetMuted = 0xFFBBB09C.toInt().let { Color(it) }
private val WidgetGold = 0xFFF1D18A.toInt().let { Color(it) }

data class WidgetModel(
    val windowLabel: String,
    val arabic: String?,
    val count: Int,
    val modeLabel: String,
    val hasLocation: Boolean,
)

/**
 * Home-screen widget (and lock-screen where the launcher supports widget
 * categories): the current adhkar window and the first dua for it in the
 * active reading mode. Tapping opens the app.
 */
class AwqatWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val model = loadModel(context)
        provideContent { WidgetBody(model) }
    }

    private suspend fun loadModel(context: Context): WidgetModel {
        val container = (context.applicationContext as? AwqatApplication)?.container
            ?: return WidgetModel("Awqat", null, 0, "", false)
        val location = container.settingsRepository.locationFlow.first()
        val mode = container.settingsRepository.readingModeFlow.first()
        val latitude = location.latitude
        val longitude = location.longitude
        if (!location.isUsable || latitude == null || longitude == null) {
            return WidgetModel("Awqat", null, 0, "", false)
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
    val background = ColorProvider(WidgetNight)
    val foreground = ColorProvider(WidgetCream)
    val muted = ColorProvider(WidgetMuted)
    val gold = ColorProvider(WidgetGold)
    val context = LocalContext.current

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(background)
            .cornerRadius(26.dp)
            .clickable(actionStartActivity(Intent(context, MainActivity::class.java)))
            .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("✦", style = TextStyle(color = gold, fontSize = 12.sp, fontWeight = FontWeight.Bold))
            Spacer(GlanceModifier.width(6.dp))
            Text("AWQAT", style = TextStyle(color = muted, fontSize = 10.sp, fontWeight = FontWeight.Bold))
            Spacer(GlanceModifier.width(6.dp))
            Text("· NOW", style = TextStyle(color = gold, fontSize = 10.sp, fontWeight = FontWeight.Bold))
        }
        Spacer(GlanceModifier.height(4.dp))
        Text(
            model.windowLabel,
            style = TextStyle(color = foreground, fontSize = 18.sp, fontWeight = FontWeight.Bold),
            maxLines = 1,
        )
        Spacer(GlanceModifier.height(8.dp))
        val arabic = model.arabic
        if (arabic != null) {
            Text(
                arabic.take(140),
                style = TextStyle(color = foreground, fontSize = 19.sp),
                maxLines = 2,
            )
            Spacer(GlanceModifier.height(8.dp))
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
                    "Choose a city in Awqat to see your current window."
                },
                style = TextStyle(color = muted, fontSize = 13.sp),
                maxLines = 2,
            )
        }
    }
}
