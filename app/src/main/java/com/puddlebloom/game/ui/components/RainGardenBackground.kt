package com.puddlebloom.game.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.puddlebloom.game.R
import kotlin.math.PI
import kotlin.math.sin

enum class PaintedScene {
    HOME_KINGDOM,
    GAMEPLAY_MEADOW
}

private data class SparkleMote(
    val xFrac: Float,
    val yFrac: Float,
    val radiusDp: Float,
    val phase: Float,
    val warmGold: Boolean
)

/**
 * Renders our studio-painted fantasy backgrounds (`bg_home_kingdom` and `bg_gameplay_meadow`)
 * enhanced with 60fps animated water shimmers, waterfall mist sparkles, and sunlit pollen motes.
 */
@Composable
fun RainGardenBackground(
    scene: PaintedScene = PaintedScene.GAMEPLAY_MEADOW,
    bloomFraction: Float = 0.5f,
    modifier: Modifier = Modifier
) {
    val smoothBloom by animateFloatAsState(
        targetValue = bloomFraction.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 600),
        label = "bloomSunlight"
    )

    val infinite = rememberInfiniteTransition(label = "sceneSparkle")
    val clock by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sparkleClock"
    )

    val motes = remember {
        List(18) { i ->
            SparkleMote(
                xFrac = ((i * 59 + 11) % 92 + 4) / 100f,
                yFrac = ((i * 41 + 17) % 88 + 6) / 100f,
                radiusDp = 3.5f + (i % 4) * 2.2f,
                phase = i * 0.72f,
                warmGold = i % 2 == 0
            )
        }
    }

    val resId = when (scene) {
        PaintedScene.HOME_KINGDOM -> R.drawable.bg_home_kingdom
        PaintedScene.GAMEPLAY_MEADOW -> R.drawable.bg_gameplay_meadow
    }

    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = resId),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            // Warm sunlight bloom glow as gameplay board approaches 100%
            if (scene == PaintedScene.GAMEPLAY_MEADOW && smoothBloom > 0.1f) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFFFF59D).copy(alpha = 0.18f * smoothBloom),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.48f),
                        radius = size.minDimension * 0.75f
                    ),
                    radius = size.minDimension * 0.75f,
                    center = Offset(size.width * 0.5f, size.height * 0.48f)
                )
            }

            // Animated fairy-tale sparkles (waterfall mist on Home, wildflower pollen on Meadow)
            for (m in motes) {
                val pulse = (0.5f + 0.5f * sin(clock * 1.5f + m.phase)).coerceIn(0f, 1f)
                val driftX = sin(clock + m.phase) * 10f
                val driftY = sin(clock * 0.8f + m.phase * 1.3f) * 8f
                val pos = Offset(
                    m.xFrac * size.width + driftX,
                    m.yFrac * size.height + driftY
                )
                val color = if (m.warmGold) Color(0xFFFFF394) else Color.White
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            color.copy(alpha = 0.55f * pulse),
                            Color.Transparent
                        ),
                        center = pos,
                        radius = m.radiusDp * density * 1.3f
                    ),
                    radius = m.radiusDp * density * 1.3f,
                    center = pos
                )
            }
        }
    }
}
