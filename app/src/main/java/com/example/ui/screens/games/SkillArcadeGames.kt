package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GlossyButton
import com.example.ui.components.toPersianDigits
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.HotPinkGlow
import com.example.ui.theme.LalezarFontFamily
import com.example.ui.theme.NebulaDeep
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SkyBlue
import com.example.util.SoundManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * 5. حافظه طلایی (Glowing Simon jewel pads with spring pulse, progress dots & haptics)
 */
@Composable
fun GoldenMemoryGame(
    restartKey: Int,
    isPaused: Boolean,
    sound: SoundManager,
    onStageChange: (Int) -> Unit,
    onScoreChange: (Int) -> Unit,
    onFinish: (Boolean, Int, Int, Int, Int, Int) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val gems = remember {
        listOf(
            "💖" to HotPinkGlow,
            "💎" to NeonCyan,
            "👑" to RoyalGold,
            "🔮" to Color(0xFFB366FF)
        )
    }
    val sequence = remember(restartKey) { mutableStateListOf<Int>() }
    var inputIdx by remember(restartKey) { mutableIntStateOf(0) }
    var litGem by remember(restartKey) { mutableIntStateOf(-1) }
    var showingSeq by remember(restartKey) { mutableStateOf(true) }
    var stage by remember(restartKey) { mutableIntStateOf(1) }
    var score by remember(restartKey) { mutableIntStateOf(0) }
    var failed by remember(restartKey) { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    suspend fun playSequence() {
        showingSeq = true
        delay(420L)
        for (g in sequence) {
            litGem = g
            sound.playSpinTick()
            delay((440L - stage * 18L).coerceAtLeast(240L))
            litGem = -1
            delay(200L)
        }
        showingSeq = false
        inputIdx = 0
    }

    LaunchedEffect(restartKey) {
        sequence.clear()
        sequence.add(Random.nextInt(4))
        playSequence()
    }

    ArcadePanelCard {
        Text(
            text = when {
                failed -> "اشتباه شد! امتیاز نهایی: ${score.toPersianDigits()}"
                showingSeq -> "خوب نگاه کن و ترتیب را حفظ کن... 👀"
                else -> "حالا دقیقاً همان ترتیب را لمس کن!"
            },
            color = GoldHighlight,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        // Sequence progress dots
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            repeat(sequence.size) { i ->
                val done = i < inputIdx && !showingSeq
                Box(
                    modifier = Modifier
                        .size(if (done) 12.dp else 9.dp)
                        .clip(CircleShape)
                        .background(if (done) GoldHighlight else Color.White.copy(0.28f))
                        .border(1.dp, Color.White.copy(0.65f), CircleShape)
                )
            }
        }
        Spacer(Modifier.height(14.dp))

        Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth(0.86f)) {
            for (r in 0..1) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    for (c in 0..1) {
                        val idx = r * 2 + c
                        val (emoji, col) = gems[idx]
                        val active = litGem == idx
                        val padScale by animateFloatAsState(
                            targetValue = if (active) 1.09f else 1f,
                            animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium),
                            label = "gem_scale_$idx"
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .scale(padScale)
                                .clip(RoundedCornerShape(26.dp))
                                .background(
                                    if (active) Brush.radialGradient(listOf(Color.White, col, col))
                                    else Brush.verticalGradient(listOf(col.copy(0.92f), col.copy(0.55f)))
                                )
                                .border(
                                    width = if (active) 3.5.dp else 1.8.dp,
                                    color = if (active) GoldHighlight else Color.White.copy(0.65f),
                                    shape = RoundedCornerShape(26.dp)
                                )
                                .clickable(enabled = !showingSeq && !failed && !isPaused) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    scope.launch {
                                        litGem = idx; sound.playTap(); delay(140L); litGem = -1
                                    }
                                    if (sequence[inputIdx] == idx) {
                                        inputIdx++
                                        if (inputIdx >= sequence.size) {
                                            score += stage * 40
                                            stage++
                                            onScoreChange(score)
                                            onStageChange(stage)
                                            sound.playPurchase()
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            sequence.add(Random.nextInt(4))
                                            scope.launch { playSequence() }
                                        }
                                    } else {
                                        failed = true
                                        sound.playLose()
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onFinish(stage >= 3, stage, score, (score + 45).coerceAtMost(220), (stage - 1).coerceIn(0, 7), (score / 2 + 25).coerceAtMost(140))
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .fillMaxWidth(0.72f)
                                    .height(10.dp)
                                    .padding(top = 4.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(Color.White.copy(if (active) 0.72f else 0.34f))
                            )
                            Text(emoji, fontSize = 42.sp)
                        }
                    }
                }
            }
        }
    }
}

/**
 * 6. آجرشکن (Proportional Canvas Breakout with 2-hit gold bricks, ball trail, particles, 3 lives & shake)
 */
@Composable
fun BrickBreakerGame(
    restartKey: Int,
    isPaused: Boolean,
    sound: SoundManager,
    onStageChange: (Int) -> Unit,
    onScoreChange: (Int) -> Unit,
    onFinish: (Boolean, Int, Int, Int, Int, Int) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val rows = 4
    val cols = 5
    var paddleX by remember(restartKey) { mutableFloatStateOf(0.5f) }
    var ballX by remember(restartKey) { mutableFloatStateOf(0.5f) }
    var ballY by remember(restartKey) { mutableFloatStateOf(0.78f) }
    var vx by remember(restartKey) { mutableFloatStateOf(0.013f) }
    var vy by remember(restartKey) { mutableFloatStateOf(-0.016f) }
    var serving by remember(restartKey) { mutableStateOf(true) }
    var lives by remember(restartKey) { mutableIntStateOf(3) }
    var stage by remember(restartKey) { mutableIntStateOf(1) }
    var score by remember(restartKey) { mutableIntStateOf(0) }
    var combo by remember(restartKey) { mutableIntStateOf(0) }
    var tick by remember(restartKey) { mutableIntStateOf(0) }
    var shakeTicks by remember(restartKey) { mutableIntStateOf(0) }
    var finished by remember(restartKey) { mutableStateOf(false) }
    var popSeq by remember(restartKey) { mutableIntStateOf(0) }
    val trail = remember(restartKey) { mutableStateListOf<Offset>() }
    val particles = remember(restartKey) { mutableStateListOf<GameParticle>() }
    val popups = remember(restartKey) { mutableStateListOf<FloatingPopup>() }
    val bricksHp = remember(restartKey) { mutableStateListOf<Int>().apply { repeat(rows * cols) { add(1) } } }
    val bricksMaxHp = remember(restartKey) { mutableStateListOf<Int>().apply { repeat(rows * cols) { add(1) } } }

    fun populateStageBricks(s: Int) {
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val idx = r * cols + c
                val maxHp = if (s >= 2 && r == 0) 2 else 1
                bricksHp[idx] = maxHp
                bricksMaxHp[idx] = maxHp
            }
        }
    }

    LaunchedEffect(restartKey, isPaused, finished) {
        while (!isPaused && !finished) {
            delay(22L)
            tick++
            if (shakeTicks > 0) shakeTicks--

            if (serving) {
                ballX = paddleX
                ballY = 0.81f
                trail.clear()
            } else {
                trail.add(Offset(ballX, ballY))
                if (trail.size > 7) trail.removeAt(0)

                ballX += vx
                ballY += vy
                if (ballX <= 0.035f) { ballX = 0.035f; vx = abs(vx); sound.playTap() }
                if (ballX >= 0.965f) { ballX = 0.965f; vx = -abs(vx); sound.playTap() }
                if (ballY <= 0.035f) { ballY = 0.035f; vy = abs(vy); sound.playTap() }

                // Responsive paddle bounce
                if (ballY >= 0.83f && ballY <= 0.89f && abs(ballX - paddleX) < 0.17f && vy > 0f) {
                    vy = -abs(vy)
                    vx = ((ballX - paddleX) * 0.115f).coerceIn(-0.025f, 0.025f)
                    combo = 0
                    sound.playTap()
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    particles.spawnBurst(ballX, 0.85f, NeonCyan, count = 6, speed = 0.015f)
                }

                // Brick collisions
                val rowColors = listOf(HotPinkGlow, RoyalGold, NeonCyan, Color(0xFFB366FF))
                var hitSomething = false
                for (r in 0 until rows) {
                    if (hitSomething) break
                    for (c in 0 until cols) {
                        val idx = r * cols + c
                        if (bricksHp[idx] > 0) {
                            val bx = 0.04f + c * 0.186f
                            val by = 0.08f + r * 0.088f
                            val bw = 0.17f
                            val bh = 0.072f
                            if (ballX in (bx - 0.02f)..(bx + bw + 0.02f) && ballY in (by - 0.02f)..(by + bh + 0.02f)) {
                                hitSomething = true
                                vy = -vy
                                bricksHp[idx] = bricksHp[idx] - 1
                                shakeTicks = 4
                                val cx = bx + bw / 2f
                                val cy = by + bh / 2f
                                if (bricksHp[idx] <= 0) {
                                    combo++
                                    val gain = 25 + (combo.coerceAtMost(5) - 1) * 8
                                    score += gain
                                    onScoreChange(score)
                                    sound.playSpinTick()
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    particles.spawnBurst(cx, cy, rowColors[r], count = 12, speed = 0.024f)
                                    popSeq++
                                    popups.add(FloatingPopup(popSeq, "+${gain.toPersianDigits()}", cx, cy, GoldHighlight))
                                } else {
                                    sound.playTap()
                                    particles.spawnBurst(cx, cy, GoldHighlight, count = 7, speed = 0.016f)
                                }
                                break
                            }
                        }
                    }
                }

                if (bricksHp.all { it <= 0 }) {
                    stage++
                    onStageChange(stage)
                    sound.playWin()
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    populateStageBricks(stage)
                    serving = true
                    vx = 0.013f + (stage * 0.0018f).coerceAtMost(0.012f)
                    vy = -(0.016f + (stage * 0.0018f).coerceAtMost(0.012f))
                    onFinish(true, stage, score, 190 + stage * 25, 5, 115)
                }

                if (ballY > 0.99f) {
                    lives--
                    combo = 0
                    sound.playLose()
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    if (lives <= 0) {
                        finished = true
                        onFinish(score >= 100, stage, score, (score / 2 + 40).coerceAtMost(240), (score / 75).coerceAtMost(7), (score / 2 + 25).coerceAtMost(155))
                    } else {
                        serving = true
                    }
                }
            }

            particles.stepParticles(0.055f, 0.0012f)
            popups.stepPopups(0.05f)
        }
    }

    ArcadePanelCard {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("جان: ${"❤️".repeat(lives.coerceAtLeast(0))}", color = Color.White, fontWeight = FontWeight.Bold)
            ArcadeStreakBadge(combo = combo)
            Text("مرحله ${stage.toPersianDigits()}", color = GoldHighlight, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = when {
                finished -> "بازی تمام شد! امتیاز: ${score.toPersianDigits()}"
                serving -> "برای پرتاب توپ روی صفحه بزن! 🚀"
                else -> "سکو را بکش تا آجرهای درخشان را بشکنی!"
            },
            color = GoldHighlight,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .clip(RoundedCornerShape(22.dp))
                .border(1.8.dp, Color.White.copy(0.72f), RoundedCornerShape(22.dp))
                .pointerInput(isPaused, finished) {
                    detectHorizontalDragGestures { change, _ ->
                        if (!isPaused && !finished) {
                            paddleX = (change.position.x / size.width).coerceIn(0.14f, 0.86f)
                        }
                    }
                }
                .pointerInput(isPaused, finished, serving) {
                    detectTapGestures {
                        if (!isPaused && !finished && serving) {
                            serving = false
                            sound.playSpinTick()
                        }
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val minDim = size.minDimension
                val shakeX = if (shakeTicks > 0) sin(tick * 2.8f) * size.width * 0.009f else 0f
                val shakeY = if (shakeTicks > 0) cos(tick * 3.1f) * size.height * 0.007f else 0f
                drawRect(Brush.verticalGradient(listOf(Color(0xFF190636), Color(0xFF3A1268), Color(0xFF561877))))
                drawAmbientStars(tick, count = 16)

                val rowColors = listOf(HotPinkGlow, RoyalGold, NeonCyan, Color(0xFFB366FF))
                for (r in 0 until rows) {
                    for (c in 0 until cols) {
                        val idx = r * cols + c
                        val hp = bricksHp[idx]
                        if (hp > 0) {
                            drawGlossyBrick(
                                topLeft = Offset(size.width * (0.04f + c * 0.186f) + shakeX, size.height * (0.08f + r * 0.088f) + shakeY),
                                brickSize = Size(size.width * 0.17f, size.height * 0.072f),
                                baseColor = rowColors[r],
                                hp = hp,
                                maxHp = bricksMaxHp[idx]
                            )
                        }
                    }
                }

                // Glowing ball trail
                val ballR = minDim * 0.028f
                trail.forEachIndexed { i, pos ->
                    val alpha = (i + 1).toFloat() / (trail.size + 1)
                    drawCircle(
                        color = GoldHighlight.copy(alpha = alpha * 0.42f),
                        radius = ballR * (0.45f + alpha * 0.5f),
                        center = Offset(size.width * pos.x, size.height * pos.y)
                    )
                }

                // Main glossy ball
                drawGlossyOrb(Offset(size.width * ballX, size.height * ballY), ballR, GoldHighlight, HotPinkGlow)

                // Proportional glossy paddle
                val pw = size.width * 0.27f
                val ph = size.height * 0.048f
                val px = size.width * paddleX - pw / 2f
                val py = size.height * 0.86f
                drawRoundRect(
                    color = HotPinkGlow.copy(0.32f),
                    topLeft = Offset(px - 6f, py - 4f),
                    size = Size(pw + 12f, ph + 8f),
                    cornerRadius = CornerRadius(ph, ph)
                )
                drawRoundRect(
                    brush = Brush.horizontalGradient(listOf(HotPinkGlow, GoldHighlight, NeonCyan)),
                    topLeft = Offset(px, py),
                    size = Size(pw, ph),
                    cornerRadius = CornerRadius(ph * 0.55f, ph * 0.55f)
                )
                drawRoundRect(
                    color = Color.White.copy(0.7f),
                    topLeft = Offset(px + pw * 0.1f, py + ph * 0.15f),
                    size = Size(pw * 0.8f, ph * 0.28f),
                    cornerRadius = CornerRadius(ph * 0.3f, ph * 0.3f)
                )

                drawParticles(particles)
            }
            FloatingPopupsOverlay(popups = popups, modifier = Modifier.fillMaxSize())
        }

        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GlossyButton("راست ➡️", { paddleX = (paddleX + 0.14f).coerceAtMost(0.86f) }, colors = listOf(SkyBlue, RoyalPurple), modifier = Modifier.weight(1f))
            if (serving && !finished) {
                GlossyButton("پرتاب 🚀", { serving = false; sound.playSpinTick() }, colors = listOf(GoldHighlight, RoyalGold), textColor = NebulaDeep, modifier = Modifier.weight(1f))
            }
            GlossyButton("⬅️ چپ", { paddleX = (paddleX - 0.14f).coerceAtLeast(0.14f) }, colors = listOf(SkyBlue, RoyalPurple), modifier = Modifier.weight(1f))
        }
    }
}

/**
 * 7. بلوک‌چین (Glossy 3D gem dropper with real row gravity, next-2 preview & multi-row combos)
 */
@Composable
fun BlockDropGame(
    restartKey: Int,
    isPaused: Boolean,
    sound: SoundManager,
    onStageChange: (Int) -> Unit,
    onScoreChange: (Int) -> Unit,
    onFinish: (Boolean, Int, Int, Int, Int, Int) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val rows = 6
    val cols = 5
    val grid = remember(restartKey) { mutableStateListOf<Int>().apply { repeat(rows * cols) { add(0) } } }
    val colors = remember { listOf(Color(0xFF280B52), HotPinkGlow, RoyalGold, NeonCyan, Color(0xFFB366FF)) }
    val icons = remember { listOf("", "💖", "👑", "💎", "🔮") }
    var nextColor by remember(restartKey) { mutableIntStateOf(1) }
    var queueColor by remember(restartKey) { mutableIntStateOf(3) }
    var score by remember(restartKey) { mutableIntStateOf(0) }
    var stage by remember(restartKey) { mutableIntStateOf(1) }
    var finished by remember(restartKey) { mutableStateOf(false) }
    var lastStatus by remember(restartKey) { mutableStateOf("ستون را لمس کن تا ردیف کامل شود!") }

    fun dropInColumn(col: Int) {
        if (finished || isPaused) return
        val targetRow = (rows - 1 downTo 0).firstOrNull { r -> grid[r * cols + col] == 0 }
        if (targetRow == null) {
            finished = true
            sound.playLose()
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onFinish(score >= 80, stage, score, (score + 45).coerceAtMost(230), (score / 60).coerceAtMost(6), (score / 2 + 25).coerceAtMost(145))
            return
        }
        grid[targetRow * cols + col] = nextColor
        sound.playTap()
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)

        // Check full rows and shift upper rows down!
        var cleared = 0
        var r = rows - 1
        while (r >= 0) {
            if ((0 until cols).all { c -> grid[r * cols + c] != 0 }) {
                cleared++
                for (rr in r downTo 1) {
                    for (c in 0 until cols) grid[rr * cols + c] = grid[(rr - 1) * cols + c]
                }
                for (c in 0 until cols) grid[c] = 0
            } else {
                r--
            }
        }
        if (cleared > 0) {
            val gain = cleared * 60 + if (cleared > 1) 40 else 0
            score += gain
            onScoreChange(score)
            sound.playPurchase()
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            lastStatus = "عالی! ${cleared.toPersianDigits()} ردیف پاک شد (+${gain.toPersianDigits()}) ✨"
            val ns = (score / 120) + 1
            if (ns > stage) { stage = ns; onStageChange(stage); sound.playWin() }
        } else {
            score += 5
            onScoreChange(score)
            lastStatus = "ستون را لمس کن تا ردیف کامل شود!"
        }
        nextColor = queueColor
        queueColor = Random.nextInt(1, 5)
    }

    ArcadePanelCard {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(lastStatus, color = GoldHighlight, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("بعدی:", color = Color.White, style = MaterialTheme.typography.labelSmall)
                Box(
                    Modifier.size(30.dp).clip(RoundedCornerShape(8.dp))
                        .background(Brush.verticalGradient(listOf(Color.White.copy(0.4f), colors[nextColor])))
                        .border(2.dp, GoldHighlight, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) { Text(icons[nextColor], fontSize = 14.sp) }
                Box(
                    Modifier.size(22.dp).clip(RoundedCornerShape(6.dp))
                        .background(colors[queueColor].copy(0.8f))
                        .border(1.dp, Color.White.copy(0.6f), RoundedCornerShape(6.dp))
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { ((score % 120) / 120f).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50)),
            color = NeonCyan,
            trackColor = Color.White.copy(0.2f)
        )
        Spacer(Modifier.height(8.dp))
        // Column drop arrows
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            for (c in 0 until cols) {
                Box(
                    modifier = Modifier.weight(1f).clickable { dropInColumn(c) },
                    contentAlignment = Alignment.Center
                ) { Text("▼", color = colors[nextColor], fontSize = 14.sp, fontWeight = FontWeight.Bold) }
            }
        }
        Spacer(Modifier.height(2.dp))
        Column(verticalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
            for (r in 0 until rows) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    for (c in 0 until cols) {
                        val v = grid[r * cols + c]
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(
                                    if (v == 0) Brush.verticalGradient(listOf(Color(0xFF280B52), Color(0xFF190636)))
                                    else Brush.verticalGradient(listOf(colors[v], colors[v].copy(0.68f)))
                                )
                                .border(
                                    width = if (v == 0) 1.dp else 1.8.dp,
                                    color = if (v == 0) Color.White.copy(0.22f) else Color.White.copy(0.82f),
                                    shape = RoundedCornerShape(11.dp)
                                )
                                .clickable { dropInColumn(c) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (v != 0) Text(icons[v], fontSize = 18.sp)
                        }
                    }
                }
            }
        }
        if (finished) {
            Spacer(Modifier.height(8.dp))
            Text("ستون پر شد! امتیاز: ${score.toPersianDigits()}", color = GoldHighlight, fontFamily = LalezarFontFamily, fontSize = 20.sp)
        }
    }
}

/**
 * 8. ماهیگیری (Lush underwater fantasy Canvas with stylized swimming fish, light rays, bubbles & aim guide)
 */
@Composable
fun FishingGame(
    restartKey: Int,
    isPaused: Boolean,
    sound: SoundManager,
    onStageChange: (Int) -> Unit,
    onScoreChange: (Int) -> Unit,
    onFinish: (Boolean, Int, Int, Int, Int, Int) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var hookAngle by remember(restartKey) { mutableFloatStateOf(0f) }
    var angleDir by remember(restartKey) { mutableIntStateOf(1) }
    var hookLen by remember(restartKey) { mutableFloatStateOf(0.16f) }
    var casting by remember(restartKey) { mutableStateOf(false) }
    var fishX by remember(restartKey) { mutableFloatStateOf(0.28f) }
    var fishY by remember(restartKey) { mutableFloatStateOf(0.58f) }
    var fishDir by remember(restartKey) { mutableFloatStateOf(1f) }
    var cyanX by remember(restartKey) { mutableFloatStateOf(0.75f) }
    var cyanY by remember(restartKey) { mutableFloatStateOf(0.46f) }
    var cyanDir by remember(restartKey) { mutableFloatStateOf(-1f) }
    var goldenX by remember(restartKey) { mutableFloatStateOf(0.60f) }
    var goldenDir by remember(restartKey) { mutableFloatStateOf(-1f) }
    var score by remember(restartKey) { mutableIntStateOf(0) }
    var stage by remember(restartKey) { mutableIntStateOf(1) }
    var timeLeft by remember(restartKey) { mutableIntStateOf(32) }
    var tick by remember(restartKey) { mutableIntStateOf(0) }
    var finished by remember(restartKey) { mutableStateOf(false) }
    var popSeq by remember(restartKey) { mutableIntStateOf(0) }
    val particles = remember(restartKey) { mutableStateListOf<GameParticle>() }
    val popups = remember(restartKey) { mutableStateListOf<FloatingPopup>() }

    LaunchedEffect(restartKey, isPaused, finished) {
        while (!isPaused && !finished) {
            delay(28L)
            tick++
            if (tick % 34 == 0) {
                timeLeft--
                if (timeLeft <= 0) {
                    finished = true
                    onFinish(score >= 60, stage, score, (score + 50).coerceAtMost(220), (score / 50).coerceAtMost(6), (score / 2 + 25).coerceAtMost(140))
                }
            }

            // Smooth swimming animation
            fishX += fishDir * 0.0055f
            if (fishX > 0.88f) fishDir = -1f
            if (fishX < 0.12f) fishDir = 1f

            cyanX += cyanDir * (0.0085f + stage * 0.001f)
            if (cyanX > 0.90f) cyanDir = -1f
            if (cyanX < 0.10f) cyanDir = 1f

            goldenX += goldenDir * 0.007f
            if (goldenX > 0.86f) goldenDir = -1f
            if (goldenX < 0.14f) goldenDir = 1f

            if (!casting) {
                hookAngle += angleDir * (2.1f + stage * 0.25f)
                if (hookAngle > 56f) angleDir = -1
                if (hookAngle < -56f) angleDir = 1
            } else {
                hookLen += 0.036f
                val rad = hookAngle * (PI / 180.0)
                val hx = (0.5f + sin(rad).toFloat() * hookLen * 0.65f)
                val hy = (0.14f + cos(rad).toFloat() * hookLen)

                when {
                    abs(hx - fishX) < 0.095f && abs(hy - fishY) < 0.09f -> {
                        score += 30; onScoreChange(score); sound.playPurchase()
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        particles.spawnBurst(hx, hy, HotPinkGlow, count = 10, speed = 0.02f)
                        popSeq++; popups.add(FloatingPopup(popSeq, "+۳۰ 🐟", hx, hy, SakuraPinkCompat()))
                        fishX = 0.15f + Random.nextFloat() * 0.7f; fishY = 0.50f + Random.nextFloat() * 0.22f
                        casting = false; hookLen = 0.16f
                    }
                    abs(hx - cyanX) < 0.085f && abs(hy - cyanY) < 0.085f -> {
                        score += 40; onScoreChange(score); sound.playPurchase()
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        particles.spawnBurst(hx, hy, NeonCyan, count = 11, speed = 0.022f)
                        popSeq++; popups.add(FloatingPopup(popSeq, "+۴۰ 💎", hx, hy, NeonCyan))
                        cyanX = 0.15f + Random.nextFloat() * 0.7f; cyanY = 0.38f + Random.nextFloat() * 0.22f
                        casting = false; hookLen = 0.16f
                    }
                    abs(hx - goldenX) < 0.10f && abs(hy - 0.80f) < 0.095f -> {
                        score += 65; onScoreChange(score); sound.playWin()
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        particles.spawnBurst(hx, hy, GoldHighlight, count = 16, speed = 0.028f)
                        popSeq++; popups.add(FloatingPopup(popSeq, "+۶۵ ⭐", hx, hy, GoldHighlight))
                        goldenX = 0.15f + Random.nextFloat() * 0.7f
                        casting = false; hookLen = 0.16f
                    }
                    hookLen > 0.90f -> {
                        casting = false; hookLen = 0.16f
                    }
                }
                val ns = (score / 100) + 1
                if (ns > stage) { stage = ns; onStageChange(stage) }
            }

            particles.stepParticles(0.055f, -0.0008f) // bubbles float upward!
            popups.stepPopups(0.048f)
        }
    }

    ArcadePanelCard {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("زمان: ${timeLeft.toPersianDigits()} ث", color = if (timeLeft < 8) HotPinkGlow else NeonCyan, fontWeight = FontWeight.Bold)
            Text("مرحله ${stage.toPersianDigits()}", color = GoldHighlight, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { (timeLeft / 32f).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50)),
            color = if (timeLeft < 8) HotPinkGlow else NeonCyan,
            trackColor = Color.White.copy(0.2f)
        )
        Spacer(Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .clip(RoundedCornerShape(22.dp))
                .border(1.8.dp, Color.White.copy(0.72f), RoundedCornerShape(22.dp))
                .pointerInput(casting, isPaused, finished) {
                    detectTapGestures {
                        if (!casting && !isPaused && !finished) {
                            casting = true
                            sound.playTap()
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val minDim = size.minDimension
                // Sky above water
                drawRect(Brush.verticalGradient(listOf(Color(0xFF9CD8FF), Color(0xFF6AB2F5))), Offset.Zero, Size(size.width, size.height * 0.25f))
                // Deep royal ocean gradient
                drawRect(
                    Brush.verticalGradient(listOf(Color(0xFF2B88E0), Color(0xFF1D3F9E), Color(0xFF15124B))),
                    Offset(0f, size.height * 0.25f),
                    Size(size.width, size.height * 0.75f)
                )
                // Sunbeams underwater
                for (i in 0..3) {
                    val bx = size.width * (0.18f + i * 0.22f)
                    val beam = Path().apply {
                        moveTo(bx, size.height * 0.25f)
                        lineTo(bx + size.width * 0.08f, size.height * 0.25f)
                        lineTo(bx + size.width * 0.16f, size.height)
                        lineTo(bx - size.width * 0.02f, size.height)
                        close()
                    }
                    drawPath(beam, Color.White.copy(0.08f))
                }
                // Shimmering wave line
                val wave = Path().apply {
                    moveTo(0f, size.height * 0.25f)
                    for (x in 0..20) {
                        val px = x / 20f * size.width
                        val py = size.height * 0.25f + sin(x * 0.7f + tick * 0.12f) * (minDim * 0.015f)
                        lineTo(px, py)
                    }
                }
                drawPath(wave, Color.White.copy(0.7f), style = Stroke(width = 3.5f, cap = StrokeCap.Round))

                // Drifting bubbles
                for (i in 0..9) {
                    val bx = ((i * 37) % 90 + 5) / 100f * size.width
                    val by = size.height - ((tick * (0.8f + i % 3 * 0.3f) + i * 35f) % (size.height * 0.72f))
                    drawCircle(Color.White.copy(0.32f), minDim * (0.008f + (i % 3) * 0.004f), Offset(bx, by))
                }

                // Anchor / Boat hull
                val anchor = Offset(size.width * 0.5f, size.height * 0.14f)
                drawRoundRect(
                    brush = Brush.horizontalGradient(listOf(RoyalGold, GoldHighlight, RoyalGold)),
                    topLeft = Offset(anchor.x - minDim * 0.14f, anchor.y - minDim * 0.05f),
                    size = Size(minDim * 0.28f, minDim * 0.08f),
                    cornerRadius = CornerRadius(14f, 14f)
                )

                val rad = hookAngle * (PI / 180.0)
                // Aim guide dotted line while swinging
                if (!casting) {
                    val guideEnd = Offset(anchor.x + sin(rad).toFloat() * size.height * 0.75f, anchor.y + cos(rad).toFloat() * size.height * 0.75f)
                    drawLine(
                        color = GoldHighlight.copy(0.38f),
                        start = anchor,
                        end = guideEnd,
                        strokeWidth = 2.5f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f))
                    )
                }

                // Active hook line + golden hook
                val tip = Offset(anchor.x + sin(rad).toFloat() * size.height * hookLen, anchor.y + cos(rad).toFloat() * size.height * hookLen)
                drawLine(GoldHighlight, anchor, tip, strokeWidth = minDim * 0.014f)
                drawGlossyOrb(tip, minDim * 0.025f, GoldHighlight, RoyalGold)

                // Stylized fish!
                drawStylizedFish(Offset(size.width * fishX, size.height * fishY), minDim * 0.068f, HotPinkGlow, fishDir > 0f, tick)
                drawStylizedFish(Offset(size.width * cyanX, size.height * cyanY), minDim * 0.056f, NeonCyan, cyanDir > 0f, tick + 7)
                drawStylizedFish(Offset(size.width * goldenX, size.height * 0.80f), minDim * 0.082f, RoyalGold, goldenDir > 0f, tick + 13, isGolden = true)

                drawParticles(particles)
            }
            FloatingPopupsOverlay(popups = popups, modifier = Modifier.fillMaxSize())
        }

        Spacer(Modifier.height(10.dp))
        GlossyButton(
            text = if (finished) "زمان تمام شد!" else "رها کردن قلاب! 🎣",
            enabled = !casting && !finished && !isPaused,
            onClick = { casting = true; sound.playTap() },
            colors = listOf(GoldHighlight, RoyalGold),
            textColor = NebulaDeep,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

private fun SakuraPinkCompat(): Color = Color(0xFFFFB2DC)

private fun DrawScope.drawStylizedFish(
    center: Offset,
    bodyW: Float,
    color: Color,
    facingRight: Boolean,
    tick: Int,
    isGolden: Boolean = false
) {
    val dir = if (facingRight) 1f else -1f
    val bodyH = bodyW * 0.62f
    val wag = sin(tick * 0.35f) * bodyH * 0.22f
    if (isGolden) {
        drawCircle(GoldHighlight.copy(0.28f), bodyW * 1.1f, center)
    }
    // Tail fin
    val tail = Path().apply {
        moveTo(center.x - dir * bodyW * 0.48f, center.y)
        lineTo(center.x - dir * bodyW * 0.98f, center.y - bodyH * 0.56f + wag)
        lineTo(center.x - dir * bodyW * 0.98f, center.y + bodyH * 0.56f + wag)
        close()
    }
    drawPath(tail, color.copy(alpha = 0.88f))
    // Main plump oval body with gradient
    drawOval(
        brush = Brush.verticalGradient(
            listOf(Color.White.copy(0.85f), color, color.copy(0.75f)),
            startY = center.y - bodyH,
            endY = center.y + bodyH
        ),
        topLeft = Offset(center.x - bodyW * 0.58f, center.y - bodyH * 0.55f),
        size = Size(bodyW * 1.16f, bodyH * 1.1f)
    )
    // Eye
    val eyePos = Offset(center.x + dir * bodyW * 0.30f, center.y - bodyH * 0.14f)
    drawCircle(Color.White, bodyH * 0.16f, eyePos)
    drawCircle(NebulaDeep, bodyH * 0.085f, Offset(eyePos.x + dir * 2f, eyePos.y))
}
