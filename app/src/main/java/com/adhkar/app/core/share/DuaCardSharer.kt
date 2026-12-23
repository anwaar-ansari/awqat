package com.adhkar.app.core.share

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.adhkar.app.core.model.AdhkarEntry
import java.io.File
import java.io.FileOutputStream

/**
 * Renders a dua as a calm editorial PNG card and hands it to the system
 * share sheet. Only the entry's own fields are drawn (no invented text);
 * the footer carries the app name and the entry's source line.
 */
object DuaCardSharer {

    private const val WIDTH = 1080
    private const val PAD = 88
    private const val CARD_PAD = 64

    fun share(context: Context, entry: AdhkarEntry) {
        val uri = runCatching { renderToCache(context, entry) }.getOrNull() ?: return
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(send, "Share dua card").apply {
            if (context !is Activity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    fun renderToCache(context: Context, entry: AdhkarEntry): Uri {
        val bitmap = render(entry)
        val dir = File(context.cacheDir, "shared_cards").apply { mkdirs() }
        val file = File(dir, "dua-${entry.id}.png")
        FileOutputStream(file).use { out -> bitmap.compress(Bitmap.CompressFormat.PNG, 100, out) }
        bitmap.recycle()
        return FileProvider.getUriForFile(context, context.packageName + ".fileprovider", file)
    }

    fun render(entry: AdhkarEntry): Bitmap {
        val contentWidth = WIDTH - PAD * 2 - CARD_PAD * 2
        val ink = Color.rgb(0x20, 0x21, 0x1F)
        val muted = Color.rgb(0x5A, 0x5C, 0x58)

        val arabic = textLayout(
            entry.arabic, 56f, Typeface.create("serif", Typeface.BOLD), contentWidth,
            rtl = true, lineSpacing = 1.45f, color = ink,
        )
        val translit = if (entry.transliteration.isNotBlank()) {
            textLayout(entry.transliteration, 32f, Typeface.create("sans-serif", Typeface.ITALIC), contentWidth, rtl = false, lineSpacing = 1.3f, color = muted)
        } else {
            null
        }
        val translation = textLayout(entry.translation, 40f, Typeface.create("sans-serif", Typeface.NORMAL), contentWidth, rtl = false, lineSpacing = 1.35f, color = ink)
        val sourceLine = entry.source.ifBlank { "Adhkar" }
        val source = textLayout(sourceLine, 26f, Typeface.create("sans-serif", Typeface.NORMAL), contentWidth, rtl = false, lineSpacing = 1.2f, color = Color.rgb(0x6A, 0x6D, 0x6A))

        val headerHeight = 92f
        val gap = 36f
        val contentHeight = arabic.height + gap + (translit?.let { it.height + gap } ?: 0f) +
            translation.height + gap + source.height + CARD_PAD * 2
        val height = (PAD + headerHeight + contentHeight + PAD + 56f).toInt()

        val bitmap = Bitmap.createBitmap(WIDTH, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val background = Paint().apply {
            shader = LinearGradient(
                0f, 0f, 0f, height.toFloat(),
                Color.rgb(0xE9, 0xF0, 0xF8), Color.rgb(0xFA, 0xF8, 0xF3), Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRect(0f, 0f, WIDTH.toFloat(), height.toFloat(), background)

        val wordmark = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(0x37, 0x55, 0x6E)
            textSize = 30f
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            letterSpacing = 0.18f
        }
        canvas.drawText("ADHKAR", PAD.toFloat(), PAD + 30f, wordmark)

        val cardTop = PAD + headerHeight
        val cardRect = RectF(PAD.toFloat(), cardTop, (WIDTH - PAD).toFloat(), cardTop + contentHeight)
        canvas.drawRoundRect(cardRect, 40f, 40f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })
        canvas.drawRoundRect(
            cardRect, 40f, 40f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 2f
                color = Color.rgb(0xE3, 0xDF, 0xD5)
            },
        )

        var y = (cardTop + CARD_PAD).toInt()
        fun draw(layout: StaticLayout, left: Int) {
            canvas.save()
            canvas.translate(left.toFloat(), y.toFloat())
            layout.draw(canvas)
            canvas.restore()
            y += layout.height
        }
        draw(arabic, PAD + CARD_PAD)
        y += gap.toInt()
        translit?.let {
            draw(it, PAD + CARD_PAD)
            y += gap.toInt()
        }
        draw(translation, PAD + CARD_PAD)
        y += gap.toInt()
        draw(source, PAD + CARD_PAD)

        val footer = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(0x6A, 0x6D, 0x6A)
            textSize = 24f
            typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        }
        canvas.drawText("Shared from Adhkar — daily adhkar timeline", PAD.toFloat(), (height - PAD + 6).toFloat(), footer)

        return bitmap
    }

    private fun textLayout(
        text: String,
        size: Float,
        typeface: Typeface,
        width: Int,
        rtl: Boolean,
        lineSpacing: Float,
        color: Int,
    ): StaticLayout {
        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = size
            this.typeface = typeface
            this.color = color
        }
        val builder = StaticLayout.Builder.obtain(text, 0, text.length, paint, width)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(0f, lineSpacing)
            .setIncludePad(false)
        if (rtl) builder.setTextDirection(TextDirectionHeuristics.RTL) else builder.setTextDirection(TextDirectionHeuristics.LTR)
        return builder.build()
    }
}
