package com.puddlebloom.game.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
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
import com.puddlebloom.game.ui.theme.GardenBiome
import com.puddlebloom.game.ui.theme.PuddlePalette
import java.io.File
import java.io.FileOutputStream
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Renders a high-resolution (1080x1350) artisanal Botanical Garden Postcard PNG
 * depicting the player's actual bloomed pond, multi-petal blossoms, kintsugi gold frame,
 * editorial typography, par seal, and daily streak for social sharing.
 */
object PostcardExporter {

    fun renderSharePostcardUri(
        context: Context,
        session: GameSession,
        biome: GardenBiome,
        dailyStreak: Int
    ): Uri? {
        return try {
            val width = 1080
            val height = 1350
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)

            val serifFace = runCatching {
                ResourcesCompat.getFont(context, R.font.dm_serif_display)
            }.getOrNull() ?: Typeface.SERIF
            val sansFace = runCatching {
                ResourcesCompat.getFont(context, R.font.poppins_semibold)
            }.getOrNull() ?: Typeface.SANS_SERIF

            // 1. Biome Watercolor Background Wash
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, 0f, 0f, height.toFloat(),
                    intArrayOf(
                        biome.bloomTop.toArgb(),
                        biome.bloomMid.toArgb(),
                        biome.skyTop.toArgb()
                    ),
                    floatArrayOf(0f, 0.55f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

            // 2. Outer Kintsugi Gold Card Frame
            val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 3.5f
                color = biome.kintsugiGold.copy(alpha = 0.55f).toArgb()
            }
            canvas.drawRoundRect(RectF(44f, 44f, width - 44f, height - 44f), 42f, 42f, framePaint)

            // 3. Editorial Header
            val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = sansFace
                textSize = 26f
                letterSpacing = 0.22f
                textAlign = Paint.Align.CENTER
                color = biome.kintsugiGold.toArgb()
            }
            val headerTag = if (session.mode == GameMode.DAILY) {
                "DAILY SANCTUARY · ${session.level.dailyDateIso ?: ""}"
            } else {
                "GARDEN ${session.levelNumber} · ${biome.name.uppercase()}"
            }
            canvas.drawText(headerTag, width * 0.5f, 126f, subtitlePaint)

            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = serifFace
                textSize = 74f
                textAlign = Paint.Align.CENTER
                color = PuddlePalette.PorcelainCream.toArgb()
            }
            canvas.drawText("Puddle Bloom", width * 0.5f, 206f, titlePaint)

            // 4. Carved Hinoki Pond Tray & Actual Bloomed Pond Grid
            val boardLeft = 140f
            val boardTop = 265f
            val boardSide = 800f
            val trayRect = RectF(boardLeft - 24f, boardTop - 24f, boardLeft + boardSide + 24f, boardTop + boardSide + 24f)

            val trayPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = biome.basinRimOuter.toArgb()
            }
            canvas.drawRoundRect(trayRect, 54f, 54f, trayPaint)
            canvas.drawRoundRect(trayRect, 54f, 54f, framePaint)

            val bedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = biome.basinBed.toArgb()
            }
            canvas.drawRoundRect(
                RectF(boardLeft - 8f, boardTop - 8f, boardLeft + boardSide + 8f, boardTop + boardSide + 8f),
                42f, 42f, bedPaint
            )

            val grid = session.board.size
            val cell = boardSide / grid.toFloat()
            val pad = cell * 0.08f
            val tilePaint = Paint(Paint.ANTI_ALIAS_FLAG)
            val waterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = biome.waterShallow.toArgb()
            }
            val corePaint = Paint(Paint.ANTI_ALIAS_FLAG)

            for (r in 0 until grid) {
                for (c in 0 until grid) {
                    val idx = r * grid + c
                    val swatch = PuddlePalette.swatchFor(TileColor.fromId(session.board.colorAt(idx)))
                    val cx = boardLeft + (c + 0.5f) * cell
                    val cy = boardTop + (r + 0.5f) * cell

                    if (idx in session.bloomed) {
                        // Connected water cell
                        val rect = RectF(
                            boardLeft + c * cell,
                            boardTop + r * cell,
                            boardLeft + (c + 1) * cell,
                            boardTop + (r + 1) * cell
                        )
                        canvas.drawRoundRect(rect, cell * 0.18f, cell * 0.18f, waterPaint)

                        // 6-petal flower rosette
                        tilePaint.color = swatch.petalMain.toArgb()
                        val pr = cell * 0.34f
                        for (p in 0 until 6) {
                            val a = p * (PI / 3.0)
                            val px = cx + (cos(a) * pr * 0.52f).toFloat()
                            val py = cy + (sin(a) * pr * 0.52f).toFloat()
                            canvas.drawCircle(px, py, pr * 0.44f, tilePaint)
                        }
                        corePaint.color = PuddlePalette.KintsugiGoldBright.toArgb()
                        canvas.drawCircle(cx, cy, cell * 0.13f, corePaint)
                    } else {
                        // Dry stone
                        tilePaint.color = swatch.stoneFace.toArgb()
                        val sRect = RectF(
                            boardLeft + c * cell + pad,
                            boardTop + r * cell + pad,
                            boardLeft + (c + 1) * cell - pad,
                            boardTop + (r + 1) * cell - pad
                        )
                        canvas.drawRoundRect(sRect, cell * 0.22f, cell * 0.22f, tilePaint)
                    }
                }
            }

            // 5. Footer Medallion Stats
            val statsY = 1175f
            val statMainPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = serifFace
                textSize = 52f
                textAlign = Paint.Align.CENTER
                color = PuddlePalette.KintsugiGoldBright.toArgb()
            }
            val summaryLine = if (session.status == GameStatus.WON) {
                val stars = "★".repeat(session.earnedStars) + "☆".repeat(3 - session.earnedStars)
                "$stars   ·   ${session.dropsUsed} Drops (Par ${session.par})"
            } else {
                "${session.bloomPercent}% Bloomed   ·   Par ${session.par}"
            }
            canvas.drawText(summaryLine, width * 0.5f, statsY, statMainPaint)

            val footerSubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = sansFace
                textSize = 26f
                textAlign = Paint.Align.CENTER
                color = PuddlePalette.CeladonMist.toArgb()
            }
            val footerSub = if (dailyStreak > 0) {
                "100% Botanical Flood Puzzle  ·  Daily Streak: $dailyStreak ${if (dailyStreak == 1) "Day" else "Days"}"
            } else {
                "${biome.subtitle}  ·  100% Botanical Flood Puzzle"
            }
            canvas.drawText(footerSub, width * 0.5f, 1245f, footerSubPaint)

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
