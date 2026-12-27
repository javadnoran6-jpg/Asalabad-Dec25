package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.toPersianDigits
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.HotPinkGlow
import com.example.ui.theme.LalezarFontFamily
import com.example.ui.theme.NebulaDeep
import com.example.ui.theme.RoyalGold
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

/**
 * Lightweight normalized (0..1 coordinate space) particle used across Canvas arcade games.
 */
data class GameParticle(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val color: Color,
    val sizeRatio: Float = 0.018f,
    val life: Float = 1f,
    val isStar: Boolean = false
)

/**
 * Floating score / combo badge rendered above arcade boards.
 */
data class FloatingPopup(
    val id: Int,
    val text: String,
    val xNorm: Float,
    val yNorm: Float,
    val color: Color = GoldHighlight,
    val life: Float = 1f
)

fun MutableList<GameParticle>.spawnBurst(
    x: Float,
    y: Float,
    color: Color,
    count: Int = 10,
    speed: Float = 0.022f,
    starMix: Boolean = true
) {
    val maxCap = 72
    if (size > maxCap) {
        repeat((size - maxCap + count).coerceAtMost(size)) { removeAt(0) }
    }
    repeat(count) { i ->
        val angle = (2.0 * PI * i / count) + (Random.nextFloat() - 0.5f) * 0.45f
        val mag = speed * (0.45f + Random.nextFloat() * 0.9f)
        add(
            GameParticle(
                x = x,
                y = y,
                vx = cos(angle).toFloat() * mag,
                vy = sin(angle).toFloat() * mag - 0.005f,
                color = if (i % 3 == 0) GoldHighlight else color,
                sizeRatio = 0.012f + Random.nextFloat() * 0.014f,
                life = 1f,
                isStar = starMix && i % 2 == 0
            )
        )
    }
}

fun MutableList<GameParticle>.stepParticles(decay: Float = 0.055f, gravity: Float = 0.0012f) {
    var i = lastIndex
    while (i >= 0) {
        val p = this[i]
        val nextLife = p.life - decay
        if (nextLife <= 0f) {
            removeAt(i)
        } else {
            this[i] = p.copy(
                x = p.x + p.vx,
                y = p.y + p.vy,
                vx = p.vx * 0.96f,
                vy = p.vy + gravity,
                life = nextLife
            )
        }
        i--
    }
}

fun MutableList<FloatingPopup>.stepPopups(decay: Float = 0.04f) {
    var i = lastIndex
    while (i >= 0) {
        val p = this[i]
        val nextLife = p.life - decay
        if (nextLife <= 0f) {
            removeAt(i)
        } else {
            this[i] = p.copy(yNorm = p.yNorm - 0.012f, life = nextLife)
        }
        i--
    }
}

fun DrawScope.drawParticles(particles: List<GameParticle>) {
    val minDim = size.minDimension
    for (p in particles) {
        val center = Offset(p.x * size.width, p.y * size.height)
        val radius = (minDim * p.sizeRatio * p.life).coerceAtLeast(1.5f)
        val alpha = p.life.coerceIn(0f, 1f)
        if (p.isStar) {
            drawFourPointStar(center, radius * 1.35f, p.color.copy(alpha = alpha))
        } else {
            drawCircle(p.color.copy(alpha = alpha * 0.38f), radius * 1.9f, center)
            drawCircle(p.color.copy(alpha = alpha), radius, center)
            drawCircle(Color.White.copy(alpha = alpha * 0.8f), radius * 0.4f, center)
        }
    }
}

fun DrawScope.drawFourPointStar(center: Offset, radius: Float, color: Color) {
    val inner = radius * 0.34f
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        lineTo(center.x + inner, center.y - inner)
        lineTo(center.x + radius, center.y)
        lineTo(center.x + inner, center.y + inner)
        lineTo(center.x, center.y + radius)
        lineTo(center.x - inner, center.y + inner)
        lineTo(center.x - radius, center.y)
        lineTo(center.x - inner, center.y - inner)
        close()
    }
    drawPath(path, color = color)
}

fun DrawScope.drawAmbientStars(tick: Int, count: Int = 18) {
    val minDim = size.minDimension
    for (i in 0 until count) {
        val sx = ((i * 73 + 17) % 97) / 97f * size.width
        val sy = ((i * 41 + 11) % 61) / 61f * (size.height * 0.78f)
        val phase = ((tick * 0.08f) + i * 1.37f)
        val twinkle = (0.35f + 0.65f * ((sin(phase) + 1f) * 0.5f))
        val r = minDim * (0.004f + (i % 3) * 0.0028f) * (0.75f + twinkle * 0.35f)
        if (i % 4 == 0) {
            drawFourPointStar(Offset(sx, sy), r * 2.1f, GoldHighlight.copy(alpha = twinkle * 0.8f))
        } else {
            drawCircle(Color.White.copy(alpha = twinkle * 0.65f), r, Offset(sx, sy))
        }
    }
}

fun DrawScope.drawGlossyOrb(
    center: Offset,
    radius: Float,
    color: Color,
    glowColor: Color = color
) {
    // Soft outer halo
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(glowColor.copy(alpha = 0.55f), Color.Transparent),
            center = center,
            radius = radius * 1.85f
        ),
        radius = radius * 1.85f,
        center = center
    )
    // Main glossy sphere
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White, color, color.copy(alpha = 0.78f)),
            center = Offset(center.x - radius * 0.28f, center.y - radius * 0.28f),
            radius = radius * 1.35f
        ),
        radius = radius,
        center = center
    )
    // Subtle specular highlight
    drawCircle(
        color = Color.White.copy(alpha = 0.78f),
        radius = radius * 0.28f,
        center = Offset(center.x - radius * 0.32f, center.y - radius * 0.32f)
    )
    // Rim stroke
    drawCircle(
        color = Color.White.copy(alpha = 0.55f),
        radius = radius,
        center = center,
        style = Stroke(width = (radius * 0.12f).coerceAtLeast(1.2f))
    )
}

fun DrawScope.drawGlossyBrick(
    topLeft: Offset,
    brickSize: Size,
    baseColor: Color,
    hp: Int = 1,
    maxHp: Int = 1
) {
    val corner = CornerRadius(brickSize.height * 0.30f, brickSize.height * 0.30f)
    // Drop shadow
    drawRoundRect(
        color = Color.Black.copy(alpha = 0.30f),
        topLeft = Offset(topLeft.x, topLeft.y + brickSize.height * 0.12f),
        size = brickSize,
        cornerRadius = corner
    )
    // Main beveled gradient
    val topCol = if (maxHp > 1 && hp > 1) GoldHighlight else baseColor.copy(alpha = 0.98f)
    val botCol = if (maxHp > 1 && hp > 1) Color(0xFFE65100) else Color(
        red = (baseColor.red * 0.62f).coerceIn(0f, 1f),
        green = (baseColor.green * 0.55f).coerceIn(0f, 1f),
        blue = (baseColor.blue * 0.72f).coerceIn(0f, 1f),
        alpha = 1f
    )
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(topCol, baseColor, botCol), startY = topLeft.y, endY = topLeft.y + brickSize.height),
        topLeft = topLeft,
        size = brickSize,
        cornerRadius = corner
    )
    // Top specular gloss strip
    drawRoundRect(
        color = Color.White.copy(alpha = 0.42f),
        topLeft = Offset(topLeft.x + brickSize.width * 0.08f, topLeft.y + brickSize.height * 0.10f),
        size = Size(brickSize.width * 0.84f, brickSize.height * 0.28f),
        cornerRadius = CornerRadius(brickSize.height * 0.18f, brickSize.height * 0.18f)
    )
    // Outer bright border
    drawRoundRect(
        color = Color.White.copy(alpha = if (maxHp > 1 && hp > 1) 0.9f else 0.55f),
        topLeft = topLeft,
        size = brickSize,
        cornerRadius = corner,
        style = Stroke(width = if (maxHp > 1 && hp > 1) 2.5f else 1.5f)
    )
    // Crack lines on damaged multi-hit brick
    if (maxHp > 1 && hp == 1) {
        val cx = topLeft.x + brickSize.width * 0.48f
        val cy = topLeft.y + brickSize.height * 0.5f
        val crack = Path().apply {
            moveTo(cx - brickSize.width * 0.18f, topLeft.y)
            lineTo(cx, cy)
            lineTo(cx + brickSize.width * 0.10f, topLeft.y + brickSize.height)
            moveTo(cx, cy)
            lineTo(cx + brickSize.width * 0.22f, cy - brickSize.height * 0.2f)
        }
        drawPath(crack, color = NebulaDeep.copy(alpha = 0.85f), style = Stroke(width = 2.6f, cap = StrokeCap.Round))
    }
}

@Composable
fun FloatingPopupsOverlay(
    popups: List<FloatingPopup>,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val wPx = constraints.maxWidth.toFloat()
        val hPx = constraints.maxHeight.toFloat()
        popups.forEach { pop ->
            val xOff = (pop.xNorm * wPx).roundToInt()
            val yOff = (pop.yNorm * hPx).roundToInt()
            Box(
                modifier = Modifier
                    .offset { IntOffset((xOff - 54).coerceAtLeast(4), (yOff - 20).coerceAtLeast(4)) }
                    .alpha(pop.life.coerceIn(0f, 1f))
                    .clip(RoundedCornerShape(50))
                    .background(NebulaDeep.copy(alpha = 0.72f))
                    .border(1.dp, pop.color.copy(alpha = 0.85f), RoundedCornerShape(50))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = pop.text,
                    color = pop.color,
                    fontFamily = LalezarFontFamily,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun ArcadeStreakBadge(
    combo: Int,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = combo >= 2,
        enter = scaleIn(spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium)) + fadeIn(),
        exit = scaleOut() + fadeOut(),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(Brush.horizontalGradient(listOf(HotPinkGlow, RoyalGold)))
                .border(1.5.dp, Color.White, RoundedCornerShape(50))
                .padding(horizontal = 12.dp, vertical = 3.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "کمبو ×${combo.toPersianDigits()}! 🔥",
                color = NebulaDeep,
                fontFamily = LalezarFontFamily,
                fontSize = 14.sp
            )
        }
    }
}
