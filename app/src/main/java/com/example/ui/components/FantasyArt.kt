package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.BerryPink
import com.example.ui.theme.CeruleanBubble
import com.example.ui.theme.CosmicViolet
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.HeartCrimson
import com.example.ui.theme.HotPinkGlow
import com.example.ui.theme.LavenderMist
import com.example.ui.theme.MintSage
import com.example.ui.theme.NebulaDeep
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SakuraPink
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.VerifiedBlue
import com.example.ui.theme.WarmGold
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class BackdropStyle {
    SAKURA_CASTLE,
    GAMES_NEBULA,
    PASTEL_FANTASY
}

@Composable
fun FantasyBackdrop(
    style: BackdropStyle,
    modifier: Modifier = Modifier,
    scrimColor: Color = Color.Transparent,
    showSparkles: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val drawableRes = when (style) {
        BackdropStyle.SAKURA_CASTLE -> R.drawable.img_bg_sakura_castle_1798128476732
        BackdropStyle.GAMES_NEBULA -> R.drawable.img_bg_games_nebula_1798128475809
        BackdropStyle.PASTEL_FANTASY -> R.drawable.img_bg_pastel_fantasy_1798128476219
    }
    val previewPainter = if (LocalInspectionMode.current) painterResource(drawableRes) else null

    Box(modifier = modifier.fillMaxSize()) {
        AsyncImage(
            model = drawableRes,
            contentDescription = null,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        if (scrimColor != Color.Transparent) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(scrimColor)
            )
        }
        if (showSparkles) {
            FloatingSparkleOverlay(
                isDark = style == BackdropStyle.GAMES_NEBULA,
                modifier = Modifier.fillMaxSize()
            )
        }
        content()
    }
}

@Composable
fun FloatingSparkleOverlay(
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "sparkles")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sparkle_phase"
    )

    val seeds = remember {
        listOf(
            Triple(0.10f, 0.14f, 6f),
            Triple(0.88f, 0.11f, 8f),
            Triple(0.20f, 0.36f, 5f),
            Triple(0.82f, 0.28f, 7f),
            Triple(0.08f, 0.62f, 6f),
            Triple(0.92f, 0.56f, 5f),
            Triple(0.32f, 0.80f, 6f),
            Triple(0.74f, 0.78f, 8f),
            Triple(0.50f, 0.08f, 5f)
        )
    }

    Canvas(modifier = modifier) {
        seeds.forEachIndexed { idx, (fx, fy, radius) ->
            val drift = sin(phase + idx * 0.9f) * 8f
            val twinkle = 0.45f + 0.45f * sin(phase * 1.4f + idx * 1.3f)
            val center = Offset(size.width * fx, size.height * fy + drift)
            val starColor = when {
                isDark && idx % 2 == 0 -> RoyalGold.copy(alpha = twinkle * 0.85f)
                isDark -> DiamondCyan.copy(alpha = twinkle * 0.7f)
                idx % 3 == 0 -> Color.White.copy(alpha = twinkle * 0.9f)
                idx % 3 == 1 -> RoyalGold.copy(alpha = twinkle * 0.55f)
                else -> HotPinkGlow.copy(alpha = twinkle * 0.45f)
            }
            val path = Path().apply {
                moveTo(center.x, center.y - radius)
                quadraticTo(center.x, center.y, center.x + radius, center.y)
                quadraticTo(center.x, center.y, center.x, center.y + radius)
                quadraticTo(center.x, center.y, center.x - radius, center.y)
                quadraticTo(center.x, center.y, center.x, center.y - radius)
                close()
            }
            drawPath(path, color = starColor)
        }
    }
}

@Composable
fun RoyalCrown3D(
    modifier: Modifier = Modifier,
    crownStyle: String = "gold"
) {
    val (highlight, mid, shadow, gemColor) = when (crownStyle) {
        "sakura" -> listOf(Color(0xFFFFD6EB), SakuraPink, BerryPink, RoyalGold)
        "diamond" -> listOf(Color(0xFFE6FCFF), DiamondCyan, CeruleanBubble, HotPinkGlow)
        "royal" -> listOf(GoldHighlight, RoyalGold, WarmGold, RoyalPurple)
        "emerald" -> listOf(Color(0xFFC8FFE6), MintSage, Color(0xFF28735B), RoyalGold)
        "silver" -> listOf(Color.White, Color(0xFFDCE6F4), Color(0xFF8DA2C0), SkyBlue)
        "bronze" -> listOf(Color(0xFFFFD7B5), Color(0xFFDC8A50), Color(0xFF9A4F22), RoyalGold)
        else -> listOf(GoldHighlight, RoyalGold, WarmGold, HotPinkGlow)
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Soft shadow underneath crown
        drawOval(
            color = Color.Black.copy(alpha = 0.25f),
            topLeft = Offset(w * 0.14f, h * 0.80f),
            size = androidx.compose.ui.geometry.Size(w * 0.72f, h * 0.14f)
        )

        // Main crown silhouette
        val crownPath = Path().apply {
            moveTo(w * 0.14f, h * 0.78f)
            lineTo(w * 0.08f, h * 0.34f)
            lineTo(w * 0.31f, h * 0.54f)
            lineTo(w * 0.50f, h * 0.14f)
            lineTo(w * 0.69f, h * 0.54f)
            lineTo(w * 0.92f, h * 0.34f)
            lineTo(w * 0.86f, h * 0.78f)
            quadraticTo(w * 0.50f, h * 0.88f, w * 0.14f, h * 0.78f)
            close()
        }

        drawPath(
            path = crownPath,
            brush = Brush.verticalGradient(
                colors = listOf(highlight, mid, shadow)
            )
        )
        drawPath(
            path = crownPath,
            color = shadow.copy(alpha = 0.85f),
            style = Stroke(width = w * 0.032f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Base glossy rim band
        val bandPath = Path().apply {
            moveTo(w * 0.15f, h * 0.68f)
            quadraticTo(w * 0.50f, h * 0.77f, w * 0.85f, h * 0.68f)
            lineTo(w * 0.86f, h * 0.78f)
            quadraticTo(w * 0.50f, h * 0.87f, w * 0.14f, h * 0.78f)
            close()
        }
        drawPath(
            path = bandPath,
            brush = Brush.horizontalGradient(listOf(shadow, highlight, mid, shadow))
        )

        // Crown tip pearls
        listOf(
            Offset(w * 0.08f, h * 0.31f),
            Offset(w * 0.50f, h * 0.12f),
            Offset(w * 0.92f, h * 0.31f)
        ).forEachIndexed { i, pos ->
            val r = if (i == 1) w * 0.075f else w * 0.06f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White, highlight, shadow),
                    center = Offset(pos.x - r * 0.3f, pos.y - r * 0.3f)
                ),
                radius = r,
                center = pos
            )
        }

        // Center diamond jewel
        val gem = Path().apply {
            moveTo(w * 0.50f, h * 0.42f)
            lineTo(w * 0.60f, h * 0.55f)
            lineTo(w * 0.50f, h * 0.68f)
            lineTo(w * 0.40f, h * 0.55f)
            close()
        }
        drawPath(
            path = gem,
            brush = Brush.linearGradient(
                colors = listOf(Color.White, gemColor, gemColor.copy(alpha = 0.85f)),
                start = Offset(w * 0.42f, h * 0.42f),
                end = Offset(w * 0.58f, h * 0.68f)
            )
        )
        drawPath(
            path = gem,
            color = Color.White.copy(alpha = 0.9f),
            style = Stroke(width = w * 0.02f)
        )
        // Side mini jewels
        drawCircle(color = DiamondCyan, radius = w * 0.036f, center = Offset(w * 0.28f, h * 0.66f))
        drawCircle(color = DiamondCyan, radius = w * 0.036f, center = Offset(w * 0.72f, h * 0.66f))
    }
}

@Composable
fun DiamondGem3D(
    modifier: Modifier = Modifier,
    colorTop: Color = Color(0xFFD6FCFF),
    colorMid: Color = DiamondCyan,
    colorDark: Color = CeruleanBubble
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val outer = Path().apply {
            moveTo(w * 0.28f, h * 0.16f)
            lineTo(w * 0.72f, h * 0.16f)
            lineTo(w * 0.92f, h * 0.40f)
            lineTo(w * 0.50f, h * 0.90f)
            lineTo(w * 0.08f, h * 0.40f)
            close()
        }
        drawPath(outer, brush = Brush.linearGradient(listOf(colorTop, colorMid, colorDark)))
        // Facets
        drawLine(Color.White.copy(alpha = 0.7f), Offset(w * 0.08f, h * 0.40f), Offset(w * 0.92f, h * 0.40f), strokeWidth = w * 0.03f)
        drawLine(Color.White.copy(alpha = 0.6f), Offset(w * 0.28f, h * 0.16f), Offset(w * 0.50f, h * 0.90f), strokeWidth = w * 0.025f)
        drawLine(Color.White.copy(alpha = 0.5f), Offset(w * 0.72f, h * 0.16f), Offset(w * 0.50f, h * 0.90f), strokeWidth = w * 0.025f)
        drawPath(outer, color = Color.White.copy(alpha = 0.8f), style = Stroke(width = w * 0.03f, join = StrokeJoin.Round))
    }
}

data class AvatarVisual(
    val id: Int,
    val label: String,
    val gradient: List<Color>,
    val icon: ImageVector,
    val accent: Color
)

val AvatarPresets = listOf(
    AvatarVisual(0, "ملکه ساکورا", listOf(Color(0xFFFF9EC7), Color(0xFF9C4DCC)), Icons.Filled.LocalFlorist, Color(0xFFFFF0F7)),
    AvatarVisual(1, "شاهزاده شب", listOf(Color(0xFF42A5F5), Color(0xFF311B92)), Icons.Filled.NightsStay, GoldHighlight),
    AvatarVisual(2, "پیشی عسلی", listOf(Color(0xFFFFD54F), Color(0xFFFF7043)), Icons.Filled.Pets, Color(0xFFFFF8E1)),
    AvatarVisual(3, "الماس آبی", listOf(Color(0xFF4DD0E1), Color(0xFF3949AB)), Icons.Filled.Diamond, Color.White),
    AvatarVisual(4, "ستاره طلایی", listOf(Color(0xFFF06292), Color(0xFFFFB300)), Icons.Filled.AutoAwesome, Color.White),
    AvatarVisual(5, "نغمه صورتی", listOf(Color(0xFFCE93D8), Color(0xFFC2185B)), Icons.Filled.MusicNote, GoldHighlight),
    AvatarVisual(6, "قهرمان کهکشان", listOf(Color(0xFF26C6DA), Color(0xFF6A1B9A)), Icons.Filled.RocketLaunch, Color.White),
    AvatarVisual(7, "رعد بنفش", listOf(Color(0xFF7E57C2), Color(0xFFE91E63)), Icons.Filled.Bolt, GoldHighlight),
    AvatarVisual(8, "نابغه عسل", listOf(Color(0xFF66BB6A), Color(0xFF00897B)), Icons.Filled.Psychology, Color.White),
    AvatarVisual(9, "افسانه تاجدار", listOf(Color(0xFFFFCA28), Color(0xFFD81B60)), Icons.Filled.EmojiEvents, Color.White)
)

fun avatarById(id: Int): AvatarVisual = AvatarPresets.getOrElse(id.coerceIn(0, AvatarPresets.lastIndex)) { AvatarPresets.first() }

fun frameBrush(frameKey: String): Brush {
    return when (frameKey) {
        "gold_ring" -> Brush.sweepGradient(listOf(GoldHighlight, RoyalGold, WarmGold, GoldHighlight))
        "sakura_glow" -> Brush.sweepGradient(listOf(Color(0xFFFFD6EA), HotPinkGlow, BerryPink, SakuraPink, Color(0xFFFFD6EA)))
        "diamond_halo" -> Brush.sweepGradient(listOf(Color.White, DiamondCyan, NeonCyan, RoyalPurple, DiamondCyan, Color.White))
        "royal_rainbow" -> Brush.sweepGradient(listOf(RoyalGold, HotPinkGlow, RoyalPurple, NeonCyan, RoyalGold))
        "mint_crystal" -> Brush.sweepGradient(listOf(Color.White, MintSage, SkyBlue, MintSage, Color.White))
        else -> Brush.linearGradient(listOf(Color.White, Color(0xFFFCE4EC)))
    }
}

@Composable
fun AvatarCircle(
    avatarId: Int,
    size: Dp = 48.dp,
    modifier: Modifier = Modifier,
    frameKey: String = "basic",
    crownKey: String = "none",
    customPhotoUri: String? = null,
    isVerified: Boolean = false,
    showHeartCorner: Boolean = false,
    isOnline: Boolean? = null
) {
    val preset = avatarById(avatarId)
    val ringWidth = if (frameKey == "basic") 2.dp else 3.2.dp

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        // Circular avatar with glossy ring frame
        Box(
            modifier = Modifier
                .fillMaxSize()
                .shadow(
                    elevation = if (frameKey != "basic") 6.dp else 3.dp,
                    shape = CircleShape,
                    ambientColor = HotPinkGlow,
                    spotColor = RoyalPurple
                )
                .clip(CircleShape)
                .background(brush = frameBrush(frameKey))
                .padding(ringWidth)
                .clip(CircleShape)
                .background(brush = Brush.linearGradient(preset.gradient)),
            contentAlignment = Alignment.Center
        ) {
            if (!customPhotoUri.isNullOrBlank()) {
                AsyncImage(
                    model = customPhotoUri,
                    contentDescription = "تصویر پروفایل کاربر",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                // Subtle glossy top sheen
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawOval(
                        color = Color.White.copy(alpha = 0.25f),
                        topLeft = Offset(this.size.width * 0.14f, this.size.height * 0.04f),
                        size = androidx.compose.ui.geometry.Size(this.size.width * 0.72f, this.size.height * 0.36f)
                    )
                }
                Icon(
                    imageVector = preset.icon,
                    contentDescription = preset.label,
                    tint = preset.accent,
                    modifier = Modifier.size(size * 0.48f)
                )
            }
        }

        // Equipped crown floating atop the avatar
        if (crownKey != "none" && crownKey.isNotBlank()) {
            RoyalCrown3D(
                crownStyle = crownKey,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = -(size * 0.24f))
                    .size(size * 0.46f)
            )
        }

        // Verified blue tick badge
        if (isVerified) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = (-1).dp, y = (-1).dp)
                    .size((size * 0.30f).coerceAtLeast(14.dp))
                    .clip(CircleShape)
                    .background(Color.White)
                    .padding(1.dp)
                    .clip(CircleShape)
                    .background(VerifiedBlue),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = "تأیید شده",
                    tint = Color.White,
                    modifier = Modifier.size((size * 0.20f).coerceAtLeast(10.dp))
                )
            }
        }

        // Corner heart badge (like Screenshot 2 chat avatars)
        if (showHeartCorner) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset(x = (-2).dp, y = 2.dp)
                    .size((size * 0.34f).coerceAtLeast(16.dp))
                    .clip(CircleShape)
                    .background(Color(0xEE5E1D56))
                    .border(1.dp, Color.White.copy(alpha = 0.8f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Favorite,
                    contentDescription = null,
                    tint = HotPinkGlow,
                    modifier = Modifier.size((size * 0.20f).coerceAtLeast(10.dp))
                )
            }
        } else if (isOnline != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset(x = 1.dp, y = 1.dp)
                    .size((size * 0.26f).coerceAtLeast(12.dp))
                    .clip(CircleShape)
                    .background(Color.White)
                    .padding(1.5.dp)
                    .clip(CircleShape)
                    .background(if (isOnline) com.example.ui.theme.OnlineGreen else com.example.ui.theme.AwayRed)
            )
        }
    }
}

@Composable
fun LaurelRankMedallion(
    rank: Int,
    size: Dp = 50.dp,
    modifier: Modifier = Modifier
) {
    val (outerTop, outerBot, innerFill, textCol) = when (rank) {
        1 -> listOf(GoldHighlight, WarmGold, Color(0xFFFFE57F), Color(0xFF7D4300))
        2 -> listOf(Color.White, Color(0xFF90A4AE), Color(0xFFE3ECF5), Color(0xFF33475B))
        3 -> listOf(Color(0xFFFFD5B2), Color(0xFFB35A24), Color(0xFFF6C29D), Color(0xFF5D2605))
        4 -> listOf(Color(0xFFD5A9FF), Color(0xFF6A2FB5), Color(0xFFDEC4FF), Color(0xFF3B1370))
        5 -> listOf(Color(0xFFFFB2DF), Color(0xFFC2185B), Color(0xFFFFD6EC), Color(0xFF6A0C3C))
        6 -> listOf(Color(0xFFB8F7FF), Color(0xFF0097A7), Color(0xFFDDFCFF), Color(0xFF004F5C))
        7 -> listOf(Color(0xFFE6C8FF), Color(0xFF7B1FA2), Color(0xFFF0DEFF), Color(0xFF3F0B5F))
        else -> listOf(Color(0xFFB3E5FC), Color(0xFF1976D2), Color(0xFFE1F5FE), Color(0xFF0D47A1))
    }

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h * 0.56f
            // Laurel wreath side arcs
            drawArc(
                brush = Brush.verticalGradient(listOf(outerTop, outerBot)),
                startAngle = 115f,
                sweepAngle = 135f,
                useCenter = false,
                topLeft = Offset(w * 0.08f, h * 0.16f),
                size = androidx.compose.ui.geometry.Size(w * 0.84f, h * 0.78f),
                style = Stroke(width = w * 0.10f, cap = StrokeCap.Round)
            )
            drawArc(
                brush = Brush.verticalGradient(listOf(outerTop, outerBot)),
                startAngle = -70f,
                sweepAngle = 135f,
                useCenter = false,
                topLeft = Offset(w * 0.08f, h * 0.16f),
                size = androidx.compose.ui.geometry.Size(w * 0.84f, h * 0.78f),
                style = Stroke(width = w * 0.10f, cap = StrokeCap.Round)
            )
            // Inner glossy medal coin
            drawCircle(
                brush = Brush.verticalGradient(listOf(outerTop, outerBot)),
                radius = w * 0.34f,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = innerFill,
                radius = w * 0.27f,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.75f),
                radius = w * 0.27f,
                center = Offset(cx, cy),
                style = Stroke(width = w * 0.03f)
            )
        }
        if (rank <= 3) {
            RoyalCrown3D(
                crownStyle = when (rank) {
                    1 -> "gold"
                    2 -> "silver"
                    else -> "bronze"
                },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-size * 0.08f))
                    .size(size * 0.44f)
            )
        }
        androidx.compose.material3.Text(
            text = rank.toPersianDigits(),
            color = textCol,
            fontFamily = com.example.ui.theme.LalezarFontFamily,
            fontSize = with(androidx.compose.ui.unit.TextUnitType) { androidx.compose.ui.unit.TextUnit(size.value * 0.36f, Sp) },
            modifier = Modifier.offset(y = size * 0.06f)
        )
    }
}
