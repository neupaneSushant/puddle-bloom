package com.puddlebloom.game.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.puddlebloom.game.ui.theme.CartoonTitleFont
import com.puddlebloom.game.ui.theme.GameBodyFont
import com.puddlebloom.game.ui.theme.PuddlePalette
import kotlin.math.roundToInt

enum class CandyButtonColor {
    GREEN,
    PURPLE,
    BLUE,
    PINK
}

/**
 * Multi-layered 3D extruded cartoon text (Lilita One) with thick outer outline, drop shadow,
 * and bright inner gradient fill — matching "Puddle Bloom", "Level Complete!", "Out of Drops!", etc.
 */
@Composable
fun OutlinedCartoonText(
    text: String,
    fontSize: TextUnit,
    fillColors: List<Color> = listOf(Color.White, Color(0xFFF0E8FF)),
    outlineColor: Color = PuddlePalette.PurpleOutline,
    strokeWidthPx: Float = 10f,
    shadowOffsetYDp: Dp = 2.5.dp,
    modifier: Modifier = Modifier,
    textAlign: TextAlign = TextAlign.Center
) {
    val baseStyle = TextStyle(
        fontFamily = CartoonTitleFont,
        fontWeight = FontWeight.Normal,
        fontSize = fontSize,
        textAlign = textAlign
    )

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        // 1. Extruded 3D drop shadow stroke
        Text(
            text = text,
            style = baseStyle.copy(
                color = outlineColor.copy(alpha = 0.85f),
                drawStyle = Stroke(width = strokeWidthPx, join = StrokeJoin.Round)
            ),
            modifier = Modifier.offset(y = shadowOffsetYDp)
        )
        // 2. Crisp cartoon outline stroke
        Text(
            text = text,
            style = baseStyle.copy(
                color = outlineColor,
                drawStyle = Stroke(width = strokeWidthPx, join = StrokeJoin.Round)
            )
        )
        // 3. Glossy gradient fill
        Text(
            text = text,
            style = baseStyle.copy(
                brush = Brush.verticalGradient(colors = fillColors)
            )
        )
    }
}

/**
 * Chunky, bouncy 3D Glossy Candy Pill Button (Green, Purple, Blue, Pink) with physical bottom
 * lip compression, top-half glossy candy highlight, cartoon outline, and optional red "!" badge.
 */
@Composable
fun CandyPillButton(
    text: String,
    colorStyle: CandyButtonColor,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leadingIcon: ImageVector? = null,
    badgeText: String? = null,
    height: Dp = 58.dp,
    fontSize: TextUnit = 21.sp,
    enabled: Boolean = true
) {
    val (topC, midC, botC, lipC, outC) = when (colorStyle) {
        CandyButtonColor.GREEN -> listOf(
            PuddlePalette.GreenBtnTop, PuddlePalette.GreenBtnMid,
            PuddlePalette.GreenBtnBottom, PuddlePalette.GreenBtnLip, PuddlePalette.GreenBtnOutline
        )
        CandyButtonColor.PURPLE -> listOf(
            PuddlePalette.PurpleTop, PuddlePalette.PurpleMid,
            PuddlePalette.PurpleBottom, PuddlePalette.PurpleLip, PuddlePalette.PurpleOutline
        )
        CandyButtonColor.BLUE -> listOf(
            PuddlePalette.BlueBtnTop, PuddlePalette.BlueBtnMid,
            PuddlePalette.BlueBtnBottom, PuddlePalette.BlueBtnLip, PuddlePalette.BlueBtnOutline
        )
        CandyButtonColor.PINK -> listOf(
            PuddlePalette.PinkBtnTop, PuddlePalette.PinkBtnMid,
            PuddlePalette.PinkBtnBottom, PuddlePalette.PinkBtnLip, PuddlePalette.PinkBtnOutline
        )
    }

    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressAnim by animateFloatAsState(
        targetValue = if (pressed) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "candyPress"
    )

    Box(
        modifier = modifier
            .height(height + 6.dp)
            .alpha(if (enabled) 1f else 0.55f)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                onClick = onClick
            )
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 3.dp, end = if (badgeText != null) 4.dp else 0.dp)
        ) {
            val lipPx = 6.dp.toPx() * (1f - pressAnim * 0.75f)
            val yShift = 4.5.dp.toPx() * pressAnim
            val faceH = size.height - 6.dp.toPx()
            val cr = CornerRadius(faceH * 0.5f, faceH * 0.5f)

            // Ground shadow
            drawRoundRect(
                color = Color(0x420A1708),
                topLeft = Offset(2f, yShift + lipPx + 3.5f),
                size = Size(size.width - 4f, faceH),
                cornerRadius = cr
            )
            // 3D Bottom candy bevel lip
            drawRoundRect(
                color = lipC,
                topLeft = Offset(0f, yShift + lipPx),
                size = Size(size.width, faceH),
                cornerRadius = cr
            )
            // Glossy candy body
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(topC, midC, botC),
                    startY = yShift,
                    endY = yShift + faceH
                ),
                topLeft = Offset(0f, yShift),
                size = Size(size.width, faceH),
                cornerRadius = cr
            )
            // Crisp dark cartoon outline
            drawRoundRect(
                color = outC.copy(alpha = 0.75f),
                topLeft = Offset(0f, yShift),
                size = Size(size.width, faceH),
                cornerRadius = cr,
                style = Stroke(width = 2.dp.toPx())
            )
            // Top-half curved white candy gloss reflection
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.45f), Color.White.copy(alpha = 0.04f)),
                    startY = yShift + 2.dp.toPx(),
                    endY = yShift + faceH * 0.48f
                ),
                topLeft = Offset(size.width * 0.06f, yShift + 3.dp.toPx()),
                size = Size(size.width * 0.88f, faceH * 0.42f),
                cornerRadius = CornerRadius(faceH * 0.42f, faceH * 0.42f)
            )
        }

        // Foreground icon + outlined cartoon text
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 5.dp, top = 3.dp, end = if (badgeText != null) 4.dp else 0.dp)
                .offset { IntOffset(0, (pressAnim * 4.5.dp.toPx()).roundToInt()) },
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size((fontSize.value + 5f).dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                OutlinedCartoonText(
                    text = text,
                    fontSize = fontSize,
                    fillColors = listOf(Color.White, Color(0xFFF6F2FF)),
                    outlineColor = outC,
                    strokeWidthPx = 7.5f,
                    shadowOffsetYDp = 1.5.dp
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        fontFamily = GameBodyFont,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.92f),
                        fontSize = 10.sp,
                        lineHeight = 11.sp
                    )
                }
            }
        }

        // Red circular notification badge ("!", "1", etc.)
        if (badgeText != null) {
            CandyRedBadge(
                text = badgeText,
                modifier = Modifier.align(Alignment.TopEnd)
            )
        }
    }
}

/**
 * Glossy 3D Purple Circle / Squircle Icon Button (Settings gear, Calendar, Pause, Audio, Undo/Hint/Restart).
 */
@Composable
fun CandyPurpleIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    iconTint: Color = Color.White,
    badgeText: String? = null,
    size: Dp = 50.dp,
    enabled: Boolean = true
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressAnim by animateFloatAsState(
        targetValue = if (pressed) 1f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessHigh),
        label = "purpleRoundPress"
    )

    val boxWidth = if (label != null) (size + 24.dp) else size
    val boxHeight = if (label != null) (size + 14.dp) else size

    Box(
        modifier = modifier
            .size(width = boxWidth + 6.dp, height = boxHeight + 6.dp)
            .alpha(if (enabled) 1f else 0.5f)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .size(width = boxWidth, height = boxHeight)
        ) {
            val lip = 4.5.dp.toPx() * (1f - pressAnim * 0.7f)
            val yOff = 3.5.dp.toPx() * pressAnim
            val h = this.size.height - 4.5.dp.toPx()
            val cr = CornerRadius(h * 0.44f, h * 0.44f)

            drawRoundRect(
                color = Color(0x45120526),
                topLeft = Offset(1f, yOff + lip + 2.5f),
                size = Size(this.size.width - 2f, h),
                cornerRadius = cr
            )
            drawRoundRect(
                color = PuddlePalette.PurpleLip,
                topLeft = Offset(0f, yOff + lip),
                size = Size(this.size.width, h),
                cornerRadius = cr
            )
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        PuddlePalette.PurpleTop,
                        PuddlePalette.PurpleMid,
                        PuddlePalette.PurpleBottom
                    ),
                    startY = yOff,
                    endY = yOff + h
                ),
                topLeft = Offset(0f, yOff),
                size = Size(this.size.width, h),
                cornerRadius = cr
            )
            drawRoundRect(
                color = PuddlePalette.PurpleOutline,
                topLeft = Offset(0f, yOff),
                size = Size(this.size.width, h),
                cornerRadius = cr,
                style = Stroke(width = 1.8.dp.toPx())
            )
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.45f), Color.Transparent),
                    startY = yOff + 2.dp.toPx(),
                    endY = yOff + h * 0.46f
                ),
                topLeft = Offset(this.size.width * 0.12f, yOff + 2.5.dp.toPx()),
                size = Size(this.size.width * 0.76f, h * 0.38f),
                cornerRadius = CornerRadius(h * 0.35f, h * 0.35f)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .padding(bottom = 4.dp)
                .offset { IntOffset(0, (pressAnim * 3.5.dp.toPx()).roundToInt()) }
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = iconTint,
                modifier = Modifier.size(if (label != null) 22.dp else (size * 0.50f))
            )
            if (label != null) {
                OutlinedCartoonText(
                    text = label,
                    fontSize = 13.sp,
                    outlineColor = PuddlePalette.PurpleOutline,
                    strokeWidthPx = 5.5f,
                    shadowOffsetYDp = 1.dp
                )
            }
        }

        if (badgeText != null) {
            CandyRedBadge(
                text = badgeText,
                modifier = Modifier.align(Alignment.TopEnd)
            )
        }
    }
}

@Composable
fun CandyRedBadge(
    text: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(23.dp)
            .shadow(4.dp, CircleShape)
            .clip(CircleShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(PuddlePalette.BadgeRedTop, PuddlePalette.BadgeRedBottom)
                )
            )
            .border(1.6.dp, Color.White, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontFamily = CartoonTitleFont,
            color = Color.White,
            fontSize = 13.sp
        )
    }
}

/**
 * Warm Cream-Parchment 3D Card matching the Gameplay Top HUD, Win/Lose cards, and Bottom Strip banners.
 */
@Composable
fun CreamParchmentCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .shadow(12.dp, shape, ambientColor = Color(0x552E1A05), spotColor = Color(0x552E1A05))
            .clip(shape)
            .background(PuddlePalette.CreamCardLip)
            .padding(bottom = 4.5.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            PuddlePalette.CreamCardTop,
                            PuddlePalette.CreamCardMid,
                            PuddlePalette.CreamCardBottom
                        )
                    )
                )
                .border(1.6.dp, PuddlePalette.CreamCardBorder, shape),
            content = content
        )
    }
}

/**
 * Arched Royal-Purple Ribbon Banner with swallowtail ends & golden 3D text
 * ("Level Complete!", "Out of Drops!", "Levels", "Achievements").
 */
@Composable
fun PurpleRibbonBanner(
    title: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 28.sp
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(68.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Left & right darker folded ribbon tails
            val leftTail = Path().apply {
                moveTo(w * 0.11f, h * 0.30f)
                lineTo(w * 0.01f, h * 0.42f)
                lineTo(w * 0.055f, h * 0.64f)
                lineTo(w * 0.01f, h * 0.88f)
                lineTo(w * 0.14f, h * 0.80f)
                close()
            }
            val rightTail = Path().apply {
                moveTo(w * 0.89f, h * 0.30f)
                lineTo(w * 0.99f, h * 0.42f)
                lineTo(w * 0.945f, h * 0.64f)
                lineTo(w * 0.99f, h * 0.88f)
                lineTo(w * 0.86f, h * 0.80f)
                close()
            }
            drawPath(leftTail, color = PuddlePalette.PurpleLip)
            drawPath(leftTail, color = PuddlePalette.PurpleOutline, style = Stroke(width = 2.dp.toPx(), join = StrokeJoin.Round))
            drawPath(rightTail, color = PuddlePalette.PurpleLip)
            drawPath(rightTail, color = PuddlePalette.PurpleOutline, style = Stroke(width = 2.dp.toPx(), join = StrokeJoin.Round))

            // Main arched front purple ribbon
            val mainRibbon = Path().apply {
                moveTo(w * 0.09f, h * 0.24f)
                quadraticTo(w * 0.5f, h * 0.04f, w * 0.91f, h * 0.24f)
                lineTo(w * 0.88f, h * 0.80f)
                quadraticTo(w * 0.5f, h * 0.60f, w * 0.12f, h * 0.80f)
                close()
            }
            drawPath(
                path = mainRibbon,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        PuddlePalette.PurpleTop,
                        PuddlePalette.PurpleMid,
                        PuddlePalette.PurpleBottom
                    )
                )
            )
            drawPath(
                path = mainRibbon,
                color = PuddlePalette.PurpleOutline,
                style = Stroke(width = 2.4.dp.toPx(), join = StrokeJoin.Round)
            )

            // Subtle inner lavender highlight stitch line
            val topHighlight = Path().apply {
                moveTo(w * 0.12f, h * 0.29f)
                quadraticTo(w * 0.5f, h * 0.10f, w * 0.88f, h * 0.29f)
            }
            drawPath(
                path = topHighlight,
                color = Color.White.copy(alpha = 0.40f),
                style = Stroke(width = 2.dp.toPx())
            )
        }

        OutlinedCartoonText(
            text = title,
            fontSize = fontSize,
            fillColors = listOf(
                PuddlePalette.StarGoldTop,
                PuddlePalette.StarGoldMid,
                PuddlePalette.StarGoldBottom
            ),
            outlineColor = PuddlePalette.PurpleOutline,
            strokeWidthPx = 10f,
            shadowOffsetYDp = 2.dp,
            modifier = Modifier.offset(y = (-3).dp)
        )
    }
}

/**
 * Hero 3D Splash Logo Crest from the Home screen:
 * - Animated blue water splash wave + flying droplets left & right
 * - Blooming pink cartoon lotus on lime lily pads at the crown
 * - Stacked 3D extruded "Puddle" (white-lavender) + "Bloom" (sunny gold-orange)
 * - Carved wooden sign "Flood the board, make it bloom!" with green leaves on left & right!
 */
@Composable
fun PuddleBloomHeroLogo(
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "heroSplash")
    val floatAnim by infinite.animateFloat(
        initialValue = -2.5f,
        targetValue = 2.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logoFloat"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .offset(y = floatAnim.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp),
            contentAlignment = Alignment.Center
        ) {
            // Water splashes + top pink lotus drawn behind/above the 3D text
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width * 0.5f
                val cy = size.height * 0.52f

                // Big juicy blue cartoon water splash wave arcing out to the left
                val leftSplash = Path().apply {
                    moveTo(cx - 80.dp.toPx(), cy)
                    cubicTo(
                        cx - 145.dp.toPx(), cy - 58.dp.toPx(),
                        cx - 168.dp.toPx(), cy - 8.dp.toPx(),
                        cx - 130.dp.toPx(), cy + 6.dp.toPx()
                    )
                    cubicTo(
                        cx - 162.dp.toPx(), cy + 16.dp.toPx(),
                        cx - 152.dp.toPx(), cy + 52.dp.toPx(),
                        cx - 115.dp.toPx(), cy + 34.dp.toPx()
                    )
                    close()
                }
                drawPath(
                    path = leftSplash,
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF99E6FF), Color(0xFF2296F3))
                    )
                )
                drawPath(leftSplash, color = Color(0xFF0E5BB5), style = Stroke(width = 2.2.dp.toPx(), join = StrokeJoin.Round))

                // Flying water droplets left & right
                val drops = listOf(
                    Triple(cx - 146.dp.toPx(), cy - 42.dp.toPx(), 7.dp.toPx()),
                    Triple(cx - 142.dp.toPx(), cy + 44.dp.toPx(), 8.dp.toPx()),
                    Triple(cx + 138.dp.toPx(), cy - 18.dp.toPx(), 8.dp.toPx()),
                    Triple(cx + 146.dp.toPx(), cy + 18.dp.toPx(), 6.5.dp.toPx())
                )
                for ((dx, dy, dr) in drops) {
                    drawCircle(color = Color(0xFF36A8FF), radius = dr, center = Offset(dx, dy))
                    drawCircle(color = Color(0xFF9EE8FF), radius = dr * 0.45f, center = Offset(dx - dr * 0.25f, dy - dr * 0.25f))
                }

                // Blooming Pink Cartoon Lotus crowning the top of "Puddle"
                drawCartoonPinkLotus(
                    center = Offset(cx, 32.dp.toPx()),
                    radius = 27.dp.toPx()
                )
            }

            // Stacked 3D Cartoon Title Lettering
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 34.dp)
            ) {
                OutlinedCartoonText(
                    text = "Puddle",
                    fontSize = 54.sp,
                    fillColors = listOf(Color.White, Color(0xFFF3EBFF), Color(0xFFDDC9FF)),
                    outlineColor = PuddlePalette.PurpleOutline,
                    strokeWidthPx = 17f,
                    shadowOffsetYDp = 4.dp
                )
                OutlinedCartoonText(
                    text = "Bloom",
                    fontSize = 62.sp,
                    fillColors = listOf(
                        Color(0xFFFFF878),
                        Color(0xFFFFCC24),
                        Color(0xFFF58D0E)
                    ),
                    outlineColor = PuddlePalette.PurpleOutline,
                    strokeWidthPx = 19f,
                    shadowOffsetYDp = 4.5.dp,
                    modifier = Modifier.offset(y = (-14).dp)
                )
            }
        }

        // Carved Wooden Tagline Plaque with sprouting green leaves on left & right!
        Box(
            modifier = Modifier
                .offset(y = (-8).dp)
                .height(54.dp)
                .width(248.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Left & right sprouting green leaves behind the wooden sign
                for (dir in listOf(-1f, 1f)) {
                    val baseX = if (dir < 0f) 24.dp.toPx() else w - 24.dp.toPx()
                    val cy = h * 0.52f
                    rotate(degrees = dir * 18f, pivot = Offset(baseX, cy)) {
                        drawOval(
                            color = Color(0xFF49CC24),
                            topLeft = Offset(baseX + dir * 14.dp.toPx() - 12.dp.toPx(), cy - 9.dp.toPx()),
                            size = Size(24.dp.toPx(), 14.dp.toPx())
                        )
                        drawOval(
                            color = Color(0xFF1E7508),
                            topLeft = Offset(baseX + dir * 14.dp.toPx() - 12.dp.toPx(), cy - 9.dp.toPx()),
                            size = Size(24.dp.toPx(), 14.dp.toPx()),
                            style = Stroke(width = 1.6.dp.toPx())
                        )
                    }
                }

                // Wooden plaque body
                val signLeft = 22.dp.toPx()
                val signW = w - 44.dp.toPx()
                val cr = CornerRadius(14.dp.toPx(), 14.dp.toPx())

                drawRoundRect(
                    color = Color(0x401F0F03),
                    topLeft = Offset(signLeft + 1f, 6.dp.toPx()),
                    size = Size(signW, h - 6.dp.toPx()),
                    cornerRadius = cr
                )
                drawRoundRect(
                    color = PuddlePalette.WoodLip,
                    topLeft = Offset(signLeft, 4.dp.toPx()),
                    size = Size(signW, h - 6.dp.toPx()),
                    cornerRadius = cr
                )
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFFADCA8),
                            Color(0xFFE8BC7B),
                            Color(0xFFD6A35E)
                        )
                    ),
                    topLeft = Offset(signLeft, 0f),
                    size = Size(signW, h - 6.dp.toPx()),
                    cornerRadius = cr
                )
                drawRoundRect(
                    color = PuddlePalette.WoodBottom,
                    topLeft = Offset(signLeft, 0f),
                    size = Size(signW, h - 6.dp.toPx()),
                    cornerRadius = cr,
                    style = Stroke(width = 2.dp.toPx())
                )
            }

            Text(
                text = "Flood the board,\nmake it bloom!",
                fontFamily = GameBodyFont,
                fontWeight = FontWeight.ExtraBold,
                color = PuddlePalette.BrownInk,
                fontSize = 13.sp,
                lineHeight = 16.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }
    }
}
