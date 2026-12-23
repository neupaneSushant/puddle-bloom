package com.puddlebloom.game.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.puddlebloom.game.R
import com.puddlebloom.game.engine.GameMode
import com.puddlebloom.game.engine.GameSession
import com.puddlebloom.game.engine.GameStatus
import com.puddlebloom.game.engine.TileColor
import com.puddlebloom.game.ui.theme.PuddlePalette
import java.io.File
import java.io.FileOutputStream

/**
 * Renders a bright, shareable 1080x1350 Candy-Parchment Puddle Bloom Postcard PNG
 * matching the exact sunny 3D Jelly & Cream-Parchment graphics!
 */
object PostcardExporter {

    fun renderSharePostcardUri(
        context: Context,
        session: GameSession,
        dailyStreak: Int
    ): Uri? {
        return try {
            val width = 1080
            val height = 1350
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)

            val titleFace = runCatching {
                ResourcesCompat.getFont(context, R.font.lilita_one)
            }.getOrNull() ?: Typeface.DEFAULT_BOLD
            val bodyFace = runCatching {
                ResourcesCompat.getFont(context, R.font.poppins_bold)
            }.getOrNull() ?: Typeface.SANS_SERIF

            // 1. Sunny Green Meadow Gradient Background
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, 0f, 0f, height.toFloat(),
                    intArrayOf(
                        0xFF6CD943.toInt(),
                        0xFF47B825.toInt(),
                        0xFF2D8A16.toInt()
                    ),
                    floatArrayOf(0f, 0.55f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

            // 2. Purple Ribbon Header Pill
            val ribbonPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = PuddlePalette.PurpleMid.toArgb()
            }
            val ribbonRect = RectF(140f, 52f, width - 140f, 178f)
            canvas.drawRoundRect(ribbonRect, 64f, 64f, ribbonPaint)

            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = titleFace
                textSize = 72f
                textAlign = Paint.Align.CENTER
                color = PuddlePalette.StarGoldTop.toArgb()
            }
            canvas.drawText("Puddle Bloom!", width * 0.5f, 140f, titlePaint)

            // 3. Ivory Board Tray + 3D Jelly Tiles
            val boardLeft = 140f
            val boardTop = 235f
            val boardSide = 800f
            val trayRect = RectF(boardLeft - 26f, boardTop - 26f, boardLeft + boardSide + 26f, boardTop + boardSide + 26f)

            val trayPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = PuddlePalette.BoardTrayOuter.toArgb()
            }
            canvas.drawRoundRect(trayRect, 52f, 52f, trayPaint)

            val grid = session.board.size
            val cell = boardSide / grid.toFloat()
            val pad = cell * 0.08f
            val tilePaint = Paint(Paint.ANTI_ALIAS_FLAG)
            val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFFFFFFF.toInt()
            }

            for (r in 0 until grid) {
                for (c in 0 until grid) {
                    val idx = r * grid + c
                    val swatch = PuddlePalette.swatchFor(TileColor.fromId(session.board.colorAt(idx)))
                    val sRect = RectF(
                        boardLeft + c * cell + pad,
                        boardTop + r * cell + pad,
                        boardLeft + (c + 1) * cell - pad,
                        boardTop + (r + 1) * cell - pad
                    )
                    if (idx in session.bloomed) {
                        val gRect = RectF(sRect.left - 5f, sRect.top - 5f, sRect.right + 5f, sRect.bottom + 5f)
                        canvas.drawRoundRect(gRect, cell * 0.25f, cell * 0.25f, glowPaint)
                    }
                    tilePaint.color = swatch.jellyMid.toArgb()
                    canvas.drawRoundRect(sRect, cell * 0.24f, cell * 0.24f, tilePaint)
                }
            }

            // 4. Cream Parchment Footer Card
            val footerRect = RectF(114f, 1088f, width - 114f, 1296f)
            val creamPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = PuddlePalette.CreamCardMid.toArgb()
            }
            canvas.drawRoundRect(footerRect, 46f, 46f, creamPaint)

            val mainStatPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = titleFace
                textSize = 54f
                textAlign = Paint.Align.CENTER
                color = PuddlePalette.PlumInk.toArgb()
            }
            val modeLabel = if (session.mode == GameMode.DAILY) {
                "Daily ${session.level.dailyDateIso ?: ""}"
            } else {
                "Level ${session.levelNumber}"
            }
            val starsStr = if (session.status == GameStatus.WON) " · " + "★".repeat(session.earnedStars) else ""
            canvas.drawText("$modeLabel · ${session.bloomPercent}% Bloomed!$starsStr", width * 0.5f, 1172f, mainStatPaint)

            val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = bodyFace
                textSize = 32f
                textAlign = Paint.Align.CENTER
                color = PuddlePalette.BrownInk.toArgb()
            }
            val streakPart = if (dailyStreak > 0) "  ·  Streak: ${dailyStreak}d" else ""
            canvas.drawText("Drops Used: ${session.dropsUsed}  (Par: ${session.par})$streakPart", width * 0.5f, 1242f, subPaint)

            val dir = File(context.cacheDir, "postcards").apply { mkdirs() }
            val outFile = File(dir, "puddle_bloom_postcard.png")
            FileOutputStream(outFile).use { fos ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 95, fos)
            }
            bitmap.recycle()

            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile
            )
        } catch (_: Throwable) {
            null
        }
    }
}
