package com.awqat.app.core.share

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.awqat.app.R
import com.awqat.app.core.model.AwqatEntry
import com.awqat.app.ui.components.drawAndroidSparkle
import java.io.File
import java.io.FileOutputStream

/**
 * Renders a dua as an editorial card — night-sky background, parchment card,
 * Amiri Arabic, a gold star ornament and the Awqat wordmark — and hands it to
 * the system share sheet. Only the entry's own fields are drawn.
 */
object DuaCardSharer {

    private const val WIDTH = 1080
    private const val PAD = 76
    private const val CARD_PAD = 68

    fun share(context: Context, entry: AwqatEntry) {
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

    fun renderToCache(context: Context, entry: AwqatEntry): Uri {
        val bitmap = render(context, entry)
        val dir = File(context.cacheDir, "shared_cards").apply { mkdirs() }
        val file = File(dir, "dua-${entry.id}.png")
        FileOutputStream(file).use { out -> bitmap.compress(Bitmap.CompressFormat.PNG, 100, out) }
        bitmap.recycle()
        return FileProvider.getUriForFile(context, context.packageName + ".fileprovider", file)
    }

    fun render(context: Context, entry: AwqatEntry): Bitmap {
        val amiri = ResourcesCompat.getFont(context, R.font.amiri_regular) ?: Typeface.SERIF
        val serif = ResourcesCompat.getFont(context, R.font.instrument_serif_regular) ?: Typeface.SERIF
        val serifItalic = ResourcesCompat.getFont(context, R.font.instrument_serif_italic)
            ?: Typeface.create(Typeface.SERIF, Typeface.ITALIC)
        val inter = ResourcesCompat.getFont(context, R.font.inter_regular) ?: Typeface.SANS_SERIF
        val interMedium = ResourcesCompat.getFont(context, R.font.inter_medium) ?: Typeface.SANS_SERIF

        val ink = Color.rgb(0x27, 0x1F, 0x0D)
        val muted = Color.rgb(0x6D, 0x62, 0x4D)
        val cream = Color.rgb(0xF6, 0xF1, 0xE7)
        val gold = Color.rgb(0xF1, 0xD1, 0x8A)
        val paper = Color.rgb(0xFD, 0xF7, 0xEC)
        val paperBorder = Color.rgb(0xE7, 0xD9, 0xC2)
        val line = Color.rgb(0xD9, 0xC8, 0xAE)

        val contentWidth = WIDTH - PAD * 2 - CARD_PAD * 2
        val arabic = textLayout(entry.arabic, 62f, amiri, contentWidth, rtl = true, lineSpacing = 1.6f, color = ink)
        val translit = if (entry.transliteration.isNotBlank()) {
            textLayout(entry.transliteration, 38f, serifItalic, contentWidth, rtl = false, lineSpacing = 1.25f, color = muted)
        } else {
            null
        }
        val translation = textLayout(entry.translation, 36f, inter, contentWidth, rtl = false, lineSpacing = 1.45f, color = ink)
        val source = textLayout(
            entry.source.ifBlank { "Awqat" },
            24f, interMedium, contentWidth, rtl = false, lineSpacing = 1.3f, color = muted,
        )

        val headerHeight = 128f
        val gap = 40f
        val dividerHeight = 58f
        val contentHeight = arabic.height + gap + (translit?.let { it.height + gap } ?: 0f) +
            dividerHeight + translation.height + gap + source.height + CARD_PAD * 2
        val footerHeight = 132f
        val height = (PAD + headerHeight + contentHeight + footerHeight).toInt()

        val bitmap = Bitmap.createBitmap(WIDTH, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Night-sky backdrop with a warm glow in the upper right.
        canvas.drawRect(
            0f, 0f, WIDTH.toFloat(), height.toFloat(),
            Paint().apply {
                shader = LinearGradient(
                    0f, 0f, 0f, height.toFloat(),
                    Color.rgb(0x12, 0x1C, 0x36), Color.rgb(0x1E, 0x2C, 0x4C), Shader.TileMode.CLAMP,
                )
            },
        )
        canvas.drawRect(
            0f, 0f, WIDTH.toFloat(), height.toFloat(),
            Paint().apply {
                shader = RadialGradient(
                    WIDTH * 0.82f, headerHeight * 0.9f, WIDTH * 0.62f,
                    Color.argb(96, 0xF1, 0xD1, 0x8A), Color.argb(0, 0xF1, 0xD1, 0x8A),
                    Shader.TileMode.CLAMP,
                )
            },
        )
        val star = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(150, 0xF6, 0xF1, 0xE7) }
        listOf(520f to 92f, 610f to 150f, 930f to 250f, 260f to 70f, 980f to 70f).forEach { (x, y) ->
            canvas.drawCircle(x, y, 3.2f, star)
        }

        // Wordmark + sparkle constellation.
        val sparkleGold = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = gold }
        val sparkleCream = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(170, 0xF6, 0xF1, 0xE7) }
        drawAndroidSparkle(canvas, WIDTH - PAD - 44f, PAD + 36f, 48f, 8.2f, 8, sparkleGold)
        drawAndroidSparkle(canvas, WIDTH - PAD - 120f, PAD + 78f, 21f, 3.6f, 4, sparkleCream)
        drawAndroidSparkle(canvas, WIDTH - PAD - 186f, PAD + 22f, 14f, 2.4f, 4, Paint(sparkleGold).apply { alpha = 200 })

        val wordmark = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = gold
            textSize = 40f
            typeface = interMedium
        }
        canvas.drawText("✦", PAD.toFloat(), PAD + 26f, wordmark)
        canvas.drawText(
            "Awqat",
            PAD + 54f, PAD + 30f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = cream; textSize = 58f; typeface = serif },
        )
        canvas.drawText(
            "DAILY ADHKAR TIMELINE",
            PAD.toFloat(), PAD + 68f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(150, 0xBB, 0xB0, 0x9C)
                textSize = 20f
                typeface = interMedium
                letterSpacing = 0.24f
            },
        )

        // Parchment card.
        val cardTop = PAD + headerHeight
        val cardRect = RectF(PAD.toFloat(), cardTop, (WIDTH - PAD).toFloat(), cardTop + contentHeight)
        canvas.drawRoundRect(cardRect, 48f, 48f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = paper })
        canvas.drawRoundRect(
            cardRect, 48f, 48f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 2f
                color = paperBorder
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

        // Ornament divider: hairline — gold star — hairline.
        val lineY = y + dividerHeight / 2f
        canvas.drawRect((PAD + CARD_PAD).toFloat(), lineY, WIDTH / 2f - 34f, lineY + 2f, Paint().apply { color = line })
        canvas.drawRect(WIDTH / 2f + 34f, lineY, (WIDTH - PAD - CARD_PAD).toFloat(), lineY + 2f, Paint().apply { color = line })
        val ornament = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(0x9B, 0x7A, 0x00)
            textSize = 34f
            typeface = serif
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("✦", WIDTH / 2f, lineY + 12f, ornament)
        y += dividerHeight.toInt()

        draw(translation, PAD + CARD_PAD)
        y += gap.toInt()
        draw(source, PAD + CARD_PAD)

        // Footer.
        val footerY = (height - 78).toFloat()
        canvas.drawText(
            "✦",
            PAD.toFloat(), footerY,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = gold; textSize = 30f; typeface = interMedium },
        )
        canvas.drawText(
            "Shared from Awqat · daily adhkar timeline",
            PAD + 40f, footerY,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(210, 0xF6, 0xF1, 0xE7); textSize = 33f; typeface = serifItalic },
        )
        drawAndroidSparkle(canvas, WIDTH - PAD - 40f, footerY - 12f, 20f, 3.4f, 4, Paint(sparkleGold).apply { alpha = 150 })
        drawAndroidSparkle(canvas, WIDTH - PAD - 88f, footerY - 34f, 9f, 1.5f, 4, Paint(sparkleCream).apply { alpha = 120 })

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
