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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GlossyButton
import com.example.ui.components.toPersianDigits
import com.example.ui.theme.BerryPink
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.HotPinkGlow
import com.example.ui.theme.LalezarFontFamily
import com.example.ui.theme.NebulaDeep
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SakuraPink
import com.example.ui.theme.SkyBlue
import com.example.util.SoundManager
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

/**
 * 1. جورچین آب‌نبات (Upgraded Candy Match-3 with glossy tiles, hint, reshuffle, combos & haptics)
 */
@Composable
fun CandyMatchGame(
    restartKey: Int,
    isPaused: Boolean,
    sound: SoundManager,
    onStageChange: (Int) -> Unit,
    onScoreChange: (Int) -> Unit,
    onFinish: (Boolean, Int, Int, Int, Int, Int) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val candyPalette = remember {
        listOf(
            "🍬" to Color(0xFFEC407A),
            "🍭" to Color(0xFFAB47BC),
            "🧁" to Color(0xFF29B6F6),
            "🍩" to Color(0xFFFFB300),
            "🍓" to Color(0xFF26A69A)
        )
    }
    var stage by remember(restartKey) { mutableIntStateOf(1) }
    var score by remember(restartKey) { mutableIntStateOf(0) }
    var movesLeft by remember(restartKey) { mutableIntStateOf(15) }
    var combo by remember(restartKey) { mutableIntStateOf(0) }
    var selectedIdx by remember(restartKey) { mutableStateOf<Int?>(null) }
    var hintPair by remember(restartKey) { mutableStateOf<Pair<Int, Int>?>(null) }
    var lastBurst by remember(restartKey) { mutableStateOf<Set<Int>>(emptySet()) }
    var message by remember(restartKey) { mutableStateOf("دو آب‌نبات کنار هم را برای جابجایی لمس کن!") }
    var popupSeq by remember(restartKey) { mutableIntStateOf(0) }
    val popups = remember(restartKey) { mutableStateListOf<FloatingPopup>() }
    val targetScore = stage * 130
    val grid = remember(restartKey) { mutableStateListOf<Int>().apply { repeat(25) { add(Random.nextInt(5)) } } }

    fun findMatches(): Set<Int> {
        val matched = mutableSetOf<Int>()
        for (r in 0..4) {
            for (c in 0..2) {
                val i = r * 5 + c
                val v = grid[i]
                if (v == grid[i + 1] && v == grid[i + 2]) matched += listOf(i, i + 1, i + 2)
            }
        }
        for (c in 0..4) {
            for (r in 0..2) {
                val i = r * 5 + c
                val v = grid[i]
                if (v == grid[i + 5] && v == grid[i + 10]) matched += listOf(i, i + 5, i + 10)
            }
        }
        return matched
    }

    fun findValidSwap(): Pair<Int, Int>? {
        val deltas = listOf(1 to 0, 0 to 1)
        for (r in 0..4) {
            for (c in 0..4) {
                val i = r * 5 + c
                for ((dr, dc) in deltas) {
                    val nr = r + dr
                    val nc = c + dc
                    if (nr in 0..4 && nc in 0..4) {
                        val j = nr * 5 + nc
                        if (grid[i] == grid[j]) continue
                        val tmp = grid[i]; grid[i] = grid[j]; grid[j] = tmp
                        val ok = findMatches().isNotEmpty()
                        val t2 = grid[i]; grid[i] = grid[j]; grid[j] = t2
                        if (ok) return i to j
                    }
                }
            }
        }
        return null
    }

    fun reshuffleBoard() {
        repeat(8) {
            for (i in grid.indices) grid[i] = Random.nextInt(5)
            // clear accidental matches gently
            var p = 0
            while (p < 4) {
                val hits = findMatches()
                if (hits.isEmpty()) break
                hits.forEach { grid[it] = Random.nextInt(5) }
                p++
            }
            if (findValidSwap() != null) return
        }
    }

    fun resolveBoard(): Pair<Int, Int> {
        var totalCleared = 0
        var cascades = 0
        val clearedSet = mutableSetOf<Int>()
        while (cascades < 5) {
            val hits = findMatches()
            if (hits.isEmpty()) break
            cascades++
            totalCleared += hits.size
            clearedSet.addAll(hits)
            // Column gravity shift
            for (c in 0..4) {
                val remaining = mutableListOf<Int>()
                for (r in 4 downTo 0) {
                    val idx = r * 5 + c
                    if (idx !in hits) remaining.add(grid[idx])
                }
                while (remaining.size < 5) remaining.add(Random.nextInt(5))
                for (r in 4 downTo 0) {
                    grid[r * 5 + c] = remaining[4 - r]
                }
            }
        }
        lastBurst = clearedSet
        return totalCleared to cascades
    }

    LaunchedEffect(restartKey) {
        resolveBoard()
        lastBurst = emptySet()
        if (findValidSwap() == null) reshuffleBoard()
    }

    LaunchedEffect(lastBurst) {
        if (lastBurst.isNotEmpty()) {
            delay(240L)
            lastBurst = emptySet()
        }
    }

    LaunchedEffect(popups.size) {
        while (popups.isNotEmpty()) {
            delay(36L)
            popups.stepPopups(0.055f)
        }
    }

    ArcadePanelCard {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("هدف: ${targetScore.toPersianDigits()}", color = GoldHighlight, fontWeight = FontWeight.Bold)
            ArcadeStreakBadge(combo = combo)
            Text("حرکت: ${movesLeft.toPersianDigits()}", color = if (movesLeft <= 3) HotPinkGlow else SakuraPink, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { (score.toFloat() / targetScore).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(9.dp).clip(RoundedCornerShape(50)),
            color = HotPinkGlow,
            trackColor = Color.White.copy(0.22f)
        )
        Spacer(Modifier.height(6.dp))
        Text(message, color = Color.White, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
        Spacer(Modifier.height(10.dp))

        Box(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                for (r in 0..4) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (c in 0..4) {
                            val idx = r * 5 + c
                            val (emoji, col) = candyPalette[grid[idx]]
                            val isSel = selectedIdx == idx
                            val isHint = hintPair?.let { it.first == idx || it.second == idx } == true
                            val isBurst = idx in lastBurst
                            val tileScale by animateFloatAsState(
                                targetValue = when {
                                    isBurst -> 1.18f
                                    isSel -> 1.10f
                                    isHint -> 1.05f
                                    else -> 1f
                                },
                                animationSpec = spring(dampingRatio = 0.48f, stiffness = Spring.StiffnessMedium),
                                label = "candy_scale_$idx"
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .scale(tileScale)
                                    .clip(RoundedCornerShape(15.dp))
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                col.copy(alpha = if (isBurst) 1f else 0.96f),
                                                col.copy(alpha = 0.68f)
                                            )
                                        )
                                    )
                                    .border(
                                        width = if (isSel || isHint) 3.dp else 1.4.dp,
                                        color = when {
                                            isSel -> GoldHighlight
                                            isHint -> NeonCyan
                                            else -> Color.White.copy(0.65f)
                                        },
                                        shape = RoundedCornerShape(15.dp)
                                    )
                                    .clickable(enabled = !isPaused && movesLeft > 0) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        sound.playTap()
                                        hintPair = null
                                        val prev = selectedIdx
                                        if (prev == null) {
                                            selectedIdx = idx
                                        } else if (prev == idx) {
                                            selectedIdx = null
                                        } else {
                                            val pr = prev / 5; val pc = prev % 5
                                            if (abs(pr - r) + abs(pc - c) == 1) {
                                                val tmp = grid[prev]; grid[prev] = grid[idx]; grid[idx] = tmp
                                                val (cleared, cascades) = resolveBoard()
                                                if (cleared > 0) {
                                                    combo = if (cascades >= 2) combo + cascades else combo + 1
                                                    val mult = combo.coerceIn(1, 4)
                                                    val gain = cleared * 16 + (mult - 1) * 18
                                                    score += gain
                                                    movesLeft--
                                                    onScoreChange(score)
                                                    sound.playPurchase()
                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    popupSeq++
                                                    popups.add(
                                                        FloatingPopup(
                                                            id = popupSeq,
                                                            text = "+${gain.toPersianDigits()}${if (cascades > 1) " آبشار!" else ""}",
                                                            xNorm = (c + 0.5f) / 5f,
                                                            yNorm = (r + 0.35f) / 5f,
                                                            color = if (cascades > 1) NeonCyan else GoldHighlight
                                                        )
                                                    )
                                                    message = "عالی! ${cleared.toPersianDigits()} آب‌نبات ترکید 🍬"
                                                    if (score >= targetScore) {
                                                        sound.playWin()
                                                        onFinish(true, stage, score, 150 + stage * 30, 5, 95)
                                                        stage++
                                                        onStageChange(stage)
                                                        movesLeft = 15
                                                        combo = 0
                                                        message = "مرحله ${stage.toPersianDigits()} باز شد! 🎉"
                                                    } else if (findValidSwap() == null) {
                                                        reshuffleBoard()
                                                        message = "چیدمان تازه شد! ادامه بده ✨"
                                                    }
                                                } else {
                                                    val t2 = grid[prev]; grid[prev] = grid[idx]; grid[idx] = t2
                                                    combo = 0
                                                    message = "این حرکت جفت سه‌تایی نساخت!"
                                                }
                                                if (movesLeft <= 0 && score < targetScore) {
                                                    sound.playLose()
                                                    onFinish(false, stage, score, 40, 0, 28)
                                                    message = "حرکت‌ها تمام شد! دکمه شروع مجدد را بزن"
                                                }
                                                selectedIdx = null
                                            } else {
                                                selectedIdx = idx
                                            }
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                // Gloss highlight strip
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopCenter)
                                        .fillMaxWidth(0.76f)
                                        .height(6.dp)
                                        .padding(top = 2.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(Color.White.copy(0.38f))
                                )
                                Text(emoji, fontSize = 25.sp)
                            }
                        }
                    }
                }
            }
            FloatingPopupsOverlay(popups = popups, modifier = Modifier.matchParentSize())
        }

        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GlossyButton(
                text = "راهنمایی 💡",
                onClick = {
                    val hint = findValidSwap()
                    if (hint != null) {
                        hintPair = hint
                        message = "دو خانه آبی درخشان را جابجا کن!"
                        sound.playSpinTick()
                    } else {
                        reshuffleBoard()
                        message = "چیدمان تازه شد!"
                    }
                },
                colors = listOf(SkyBlue, RoyalPurple),
                modifier = Modifier.weight(1f)
            )
            GlossyButton(
                text = "بُر زدن 🔀",
                onClick = {
                    reshuffleBoard()
                    hintPair = null
                    selectedIdx = null
                    sound.playTap()
                    message = "آب‌نبات‌ها بُر خوردند!"
                },
                colors = listOf(GoldHighlight, RoyalGold),
                textColor = NebulaDeep,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

/**
 * 2. توپ‌های رنگی (Glossy 3D orb cluster popper with combos, bonus time & floating popups)
 */
@Composable
fun ColorBallsGame(
    restartKey: Int,
    isPaused: Boolean,
    sound: SoundManager,
    onStageChange: (Int) -> Unit,
    onScoreChange: (Int) -> Unit,
    onFinish: (Boolean, Int, Int, Int, Int, Int) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val ballColors = remember {
        listOf(Color(0xFFFF4081), Color(0xFF40C4FF), Color(0xFFFFD740), Color(0xFFB366FF))
    }
    var stage by remember(restartKey) { mutableIntStateOf(1) }
    var score by remember(restartKey) { mutableIntStateOf(0) }
    var timeLeft by remember(restartKey) { mutableIntStateOf(28) }
    var combo by remember(restartKey) { mutableIntStateOf(0) }
    var finished by remember(restartKey) { mutableStateOf(false) }
    var popSeq by remember(restartKey) { mutableIntStateOf(0) }
    val popups = remember(restartKey) { mutableStateListOf<FloatingPopup>() }
    val grid = remember(restartKey) { mutableStateListOf<Int>().apply { repeat(30) { add(Random.nextInt(4)) } } }
    val goal = stage * 120

    LaunchedEffect(restartKey, isPaused, finished) {
        while (!isPaused && !finished && timeLeft > 0) {
            delay(1000L)
            timeLeft--
            if (timeLeft <= 0) {
                finished = true
                onFinish(
                    score >= goal,
                    stage,
                    score,
                    if (score >= goal) 185 else 40,
                    if (score >= goal) 5 else 0,
                    if (score >= goal) 100 else 28
                )
            }
        }
    }

    LaunchedEffect(popups.size) {
        while (popups.isNotEmpty()) {
            delay(36L)
            popups.stepPopups(0.055f)
        }
    }

    fun floodGroup(start: Int): List<Int> {
        val target = grid[start]
        val visited = mutableSetOf<Int>()
        val stack = mutableListOf(start)
        while (stack.isNotEmpty()) {
            val cur = stack.removeAt(stack.lastIndex)
            if (cur !in visited && grid[cur] == target) {
                visited.add(cur)
                val r = cur / 5; val c = cur % 5
                if (r > 0) stack.add(cur - 5)
                if (r < 5) stack.add(cur + 5)
                if (c > 0) stack.add(cur - 1)
                if (c < 4) stack.add(cur + 1)
            }
        }
        return visited.toList()
    }

    ArcadePanelCard {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("هدف: ${goal.toPersianDigits()}", color = GoldHighlight, fontWeight = FontWeight.Bold)
            ArcadeStreakBadge(combo = combo)
            Text(
                "زمان: ${timeLeft.toPersianDigits()} ث",
                color = if (timeLeft < 8) HotPinkGlow else NeonCyan,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { (timeLeft / 28f).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50)),
            color = if (timeLeft < 8) HotPinkGlow else NeonCyan,
            trackColor = Color.White.copy(0.2f)
        )
        Spacer(Modifier.height(10.dp))

        Box(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(7.dp), modifier = Modifier.fillMaxWidth()) {
                for (r in 0..5) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        for (c in 0..4) {
                            val idx = r * 5 + c
                            val col = ballColors[grid[idx]]
                            val groupSize = floodGroup(idx).size
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.radialGradient(
                                            colors = listOf(Color.White, col, col.copy(alpha = 0.72f)),
                                            center = Offset(24f, 24f),
                                            radius = 95f
                                        )
                                    )
                                    .border(
                                        width = if (groupSize >= 4) 2.5.dp else 1.5.dp,
                                        color = if (groupSize >= 4) GoldHighlight else Color.White.copy(0.82f),
                                        shape = CircleShape
                                    )
                                    .clickable(enabled = !isPaused && !finished) {
                                        val group = floodGroup(idx)
                                        if (group.size >= 2) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            sound.playSpinTick()
                                            group.forEach { grid[it] = Random.nextInt(4) }
                                            combo = if (group.size >= 3) combo + 1 else 1
                                            val gain = group.size * group.size * 5 + (combo - 1) * 8
                                            score += gain
                                            onScoreChange(score)
                                            popSeq++
                                            popups.add(
                                                FloatingPopup(
                                                    id = popSeq,
                                                    text = "+${gain.toPersianDigits()}",
                                                    xNorm = (c + 0.5f) / 5f,
                                                    yNorm = (r + 0.35f) / 6f,
                                                    color = if (group.size >= 4) NeonCyan else GoldHighlight
                                                )
                                            )
                                            if (score >= goal) {
                                                stage++
                                                timeLeft += 12
                                                onStageChange(stage)
                                                sound.playWin()
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                popSeq++
                                                popups.add(
                                                    FloatingPopup(
                                                        id = popSeq,
                                                        text = "+۱۲ ثانیه! ⭐",
                                                        xNorm = 0.5f,
                                                        yNorm = 0.45f,
                                                        color = GoldHighlight
                                                    )
                                                )
                                            }
                                        } else {
                                            combo = 0
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .offset(x = 9.dp, y = 7.dp)
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(0.75f))
                                )
                            }
                        }
                    }
                }
            }
            FloatingPopupsOverlay(popups = popups, modifier = Modifier.matchParentSize())
        }
        if (finished) {
            Spacer(Modifier.height(10.dp))
            Text("پایان زمان! امتیاز نهایی: ${score.toPersianDigits()}", color = GoldHighlight, fontFamily = LalezarFontFamily, fontSize = 22.sp)
        }
    }
}

/**
 * 3. فرار از قلعه (Parallax castle runner with double-jump, 3 lives, proportional Canvas & particles)
 */
@Composable
fun CastleEscapeGame(
    restartKey: Int,
    isPaused: Boolean,
    sound: SoundManager,
    onStageChange: (Int) -> Unit,
    onScoreChange: (Int) -> Unit,
    onFinish: (Boolean, Int, Int, Int, Int, Int) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var playerY by remember(restartKey) { mutableFloatStateOf(0f) }
    var velocityY by remember(restartKey) { mutableFloatStateOf(0f) }
    var jumpsUsed by remember(restartKey) { mutableIntStateOf(0) }
    var obstacleX by remember(restartKey) { mutableFloatStateOf(1.12f) }
    var obstacleTall by remember(restartKey) { mutableStateOf(false) }
    var starX by remember(restartKey) { mutableFloatStateOf(0.78f) }
    var starHeight by remember(restartKey) { mutableFloatStateOf(0.36f) }
    var bgOffset by remember(restartKey) { mutableFloatStateOf(0f) }
    var lives by remember(restartKey) { mutableIntStateOf(3) }
    var invulnTicks by remember(restartKey) { mutableIntStateOf(0) }
    var tick by remember(restartKey) { mutableIntStateOf(0) }
    var shakeTicks by remember(restartKey) { mutableIntStateOf(0) }
    var score by remember(restartKey) { mutableIntStateOf(0) }
    var stage by remember(restartKey) { mutableIntStateOf(1) }
    var gameOver by remember(restartKey) { mutableStateOf(false) }
    var popSeq by remember(restartKey) { mutableIntStateOf(0) }
    val particles = remember(restartKey) { mutableStateListOf<GameParticle>() }
    val popups = remember(restartKey) { mutableStateListOf<FloatingPopup>() }

    fun doJump() {
        if (isPaused || gameOver) return
        if (jumpsUsed < 2) {
            velocityY = if (jumpsUsed == 0) 0.125f else 0.105f
            jumpsUsed++
            sound.playTap()
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            particles.spawnBurst(0.18f, 0.78f - playerY * 0.65f, GoldHighlight, count = 6, speed = 0.015f)
        }
    }

    LaunchedEffect(restartKey, isPaused, gameOver) {
        while (!isPaused && !gameOver) {
            delay(28L)
            tick++
            val speed = 0.020f + (stage * 0.0035f).coerceAtMost(0.022f)
            bgOffset = (bgOffset + speed * 0.45f) % 1f
            if (invulnTicks > 0) invulnTicks--
            if (shakeTicks > 0) shakeTicks--

            // Gravity
            if (playerY > 0f || velocityY > 0f) {
                playerY += velocityY
                velocityY -= 0.0115f
                if (playerY <= 0f) {
                    playerY = 0f
                    velocityY = 0f
                    jumpsUsed = 0
                }
            }

            obstacleX -= speed
            if (obstacleX < -0.10f) {
                obstacleX = 1.12f + Random.nextFloat() * 0.2f
                obstacleTall = stage >= 2 && Random.nextFloat() < 0.45f
                score += 20
                onScoreChange(score)
                val nextStage = (score / 120) + 1
                if (nextStage > stage) {
                    stage = nextStage
                    onStageChange(stage)
                    sound.playPurchase()
                    popSeq++
                    popups.add(FloatingPopup(popSeq, "مرحله ${stage.toPersianDigits()}! ✨", 0.5f, 0.35f, NeonCyan))
                }
            }

            starX -= speed * 0.88f
            if (starX < -0.10f) {
                starX = 1.15f + Random.nextFloat() * 0.35f
                starHeight = 0.26f + Random.nextFloat() * 0.26f
            }

            // Star collect check
            val heroCenterY = 0.78f - playerY * 0.65f
            val starCenterY = 0.82f - starHeight
            if (abs(starX - 0.18f) < 0.075f && abs(heroCenterY - starCenterY) < 0.14f) {
                score += 35
                onScoreChange(score)
                particles.spawnBurst(starX, starCenterY, RoyalGold, count = 12, speed = 0.024f)
                popSeq++
                popups.add(FloatingPopup(popSeq, "+۳۵ ⭐", 0.24f, starCenterY - 0.05f, GoldHighlight))
                starX = 1.3f
                sound.playSpinTick()
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }

            // Obstacle collision check (with 3 lives + invulnerability blink)
            val reqJump = if (obstacleTall) 0.22f else 0.15f
            if (invulnTicks == 0 && abs(obstacleX - 0.18f) < 0.06f && playerY < reqJump) {
                lives--
                invulnTicks = 32
                shakeTicks = 10
                particles.spawnBurst(0.18f, 0.74f, HotPinkGlow, count = 14, speed = 0.028f)
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                sound.playLose()
                if (lives <= 0) {
                    gameOver = true
                    onFinish(score >= 80, stage, score, (score + 45).coerceAtMost(220), (score / 60).coerceAtMost(6), (score / 2 + 25).coerceAtMost(145))
                }
            }

            particles.stepParticles(0.06f, 0.001f)
            popups.stepPopups(0.045f)
        }
    }

    ArcadePanelCard {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("جان: ${"❤️".repeat(lives.coerceAtLeast(0))}", color = Color.White, fontWeight = FontWeight.Bold)
            Text("دبل‌پرش فعال ✨", color = NeonCyan, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = if (gameOver) "بازی تمام شد! امتیاز: ${score.toPersianDigits()}" else "برای پرش و دبل‌پرش روی صفحه بزن!",
            color = GoldHighlight,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(225.dp)
                .clip(RoundedCornerShape(22.dp))
                .border(1.8.dp, if (shakeTicks > 0) HotPinkGlow else Color.White.copy(0.75f), RoundedCornerShape(22.dp))
                .pointerInput(isPaused, gameOver) {
                    detectTapGestures { doJump() }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val shakeX = if (shakeTicks > 0) sin(tick * 2.5f) * size.width * 0.015f else 0f
                val groundY = size.height * 0.82f
                val minDim = size.minDimension

                // Sunset-to-galaxy fantasy sky
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(Color(0xFF280B56), Color(0xFF6B2282), Color(0xFFC8509B), Color(0xFFF69BC0))
                    )
                )
                drawAmbientStars(tick, count = 20)

                // Glowing crescent moon
                val moonCenter = Offset(size.width * 0.82f, size.height * 0.22f)
                drawCircle(GoldHighlight.copy(0.22f), minDim * 0.16f, moonCenter)
                drawCircle(Color(0xFFFFF3C4), minDim * 0.085f, moonCenter)
                drawCircle(Color(0xFF47156B), minDim * 0.072f, Offset(moonCenter.x - minDim * 0.03f, moonCenter.y - minDim * 0.02f))

                // Parallax distant castle towers
                val towerCount = 5
                for (i in 0..towerCount) {
                    val tx = ((i.toFloat() / towerCount - bgOffset) % 1.2f + 1.2f) % 1.2f * size.width - size.width * 0.1f + shakeX * 0.4f
                    val tw = size.width * 0.11f
                    val th = size.height * (0.28f + (i % 3) * 0.09f)
                    drawRect(Color(0xFF39126A), Offset(tx, groundY - th), Size(tw, th))
                    // Pointed spire
                    val roof = Path().apply {
                        moveTo(tx - tw * 0.08f, groundY - th)
                        lineTo(tx + tw / 2f, groundY - th - size.height * 0.10f)
                        lineTo(tx + tw * 1.08f, groundY - th)
                        close()
                    }
                    drawPath(roof, Color(0xFF531E8D))
                    // Glowing lit window
                    drawRoundRect(
                        color = GoldHighlight.copy(0.75f),
                        topLeft = Offset(tx + tw * 0.36f, groundY - th + th * 0.28f),
                        size = Size(tw * 0.28f, th * 0.22f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                }

                // Castle ground with royal gold edge
                drawRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFF2B0A59), Color(0xFF160430))),
                    topLeft = Offset(0f, groundY),
                    size = Size(size.width, size.height - groundY)
                )
                drawLine(RoyalGold, Offset(0f, groundY), Offset(size.width, groundY), strokeWidth = minDim * 0.014f)

                // Collectible golden star
                val sCenter = Offset(size.width * starX + shakeX, size.height * (0.82f - starHeight))
                drawCircle(RoyalGold.copy(0.32f), minDim * 0.075f, sCenter)
                drawFourPointStar(sCenter, minDim * 0.048f, GoldHighlight)
                drawFourPointStar(sCenter, minDim * 0.025f, Color.White)

                // Faceted cyan crystal spike obstacle
                val ox = size.width * obstacleX + shakeX
                val oH = size.height * if (obstacleTall) 0.26f else 0.19f
                val oW = minDim * 0.11f
                val crystal = Path().apply {
                    moveTo(ox, groundY - oH)
                    lineTo(ox + oW * 0.55f, groundY - oH * 0.22f)
                    lineTo(ox + oW * 0.38f, groundY)
                    lineTo(ox - oW * 0.38f, groundY)
                    lineTo(ox - oW * 0.55f, groundY - oH * 0.22f)
                    close()
                }
                drawPath(crystal, Brush.verticalGradient(listOf(Color.White, NeonCyan, Color(0xFF00838F)), startY = groundY - oH, endY = groundY))
                drawPath(crystal, Color.White.copy(0.8f), style = Stroke(width = 2.2f))

                // Hero runner crowned orb (blinks gently when invulnerable)
                if (invulnTicks == 0 || (invulnTicks / 4) % 2 == 0) {
                    val heroR = minDim * 0.068f
                    val heroCenter = Offset(size.width * 0.18f + shakeX, groundY - heroR - (playerY * size.height * 0.65f))
                    // Motion glow trail
                    drawCircle(HotPinkGlow.copy(0.28f), heroR * 0.9f, Offset(heroCenter.x - heroR * 0.9f, heroCenter.y + heroR * 0.1f))
                    drawGlossyOrb(heroCenter, heroR, HotPinkGlow, GoldHighlight)
                    // Little golden crown on top of hero
                    val cw = heroR * 1.15f
                    val ch = heroR * 0.65f
                    val cy = heroCenter.y - heroR * 0.92f
                    val crown = Path().apply {
                        moveTo(heroCenter.x - cw * 0.5f, cy)
                        lineTo(heroCenter.x - cw * 0.4f, cy - ch)
                        lineTo(heroCenter.x - cw * 0.15f, cy - ch * 0.45f)
                        lineTo(heroCenter.x, cy - ch * 1.1f)
                        lineTo(heroCenter.x + cw * 0.15f, cy - ch * 0.45f)
                        lineTo(heroCenter.x + cw * 0.4f, cy - ch)
                        lineTo(heroCenter.x + cw * 0.5f, cy)
                        close()
                    }
                    drawPath(crown, GoldHighlight)
                }

                drawParticles(particles)
            }
            FloatingPopupsOverlay(popups = popups, modifier = Modifier.fillMaxSize())
        }

        Spacer(Modifier.height(12.dp))
        GlossyButton(
            text = if (gameOver) "شروع مجدد از دکمه بالا" else if (jumpsUsed == 1) "پرش دوم! ✨" else "پرش! 🦘",
            enabled = !gameOver && !isPaused,
            onClick = { doJump() },
            colors = if (jumpsUsed == 1) listOf(NeonCyan, SkyBlue) else listOf(HotPinkGlow, BerryPink),
            textColor = if (jumpsUsed == 1) NebulaDeep else Color.White,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/**
 * 4. میوه‌چین (Multi-wave proportional fruit catcher with golden stars, bombs, drag & particles)
 */
@Composable
fun FruitCatcherGame(
    restartKey: Int,
    isPaused: Boolean,
    sound: SoundManager,
    onStageChange: (Int) -> Unit,
    onScoreChange: (Int) -> Unit,
    onFinish: (Boolean, Int, Int, Int, Int, Int) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    data class FallingItem(val x: Float, val y: Float, val speed: Float, val kind: Int) // 0=berry, 1=golden star, 2=bomb
    var basketX by remember(restartKey) { mutableFloatStateOf(0.5f) }
    val items = remember(restartKey) {
        mutableStateListOf(
            FallingItem(0.30f, 0.08f, 0.015f, 0),
            FallingItem(0.72f, -0.35f, 0.017f, 1)
        )
    }
    var score by remember(restartKey) { mutableIntStateOf(0) }
    var combo by remember(restartKey) { mutableIntStateOf(0) }
    var lives by remember(restartKey) { mutableIntStateOf(3) }
    var stage by remember(restartKey) { mutableIntStateOf(1) }
    var tick by remember(restartKey) { mutableIntStateOf(0) }
    var finished by remember(restartKey) { mutableStateOf(false) }
    var popSeq by remember(restartKey) { mutableIntStateOf(0) }
    val particles = remember(restartKey) { mutableStateListOf<GameParticle>() }
    val popups = remember(restartKey) { mutableStateListOf<FloatingPopup>() }

    fun spawnItem(offsetY: Float = -0.04f): FallingItem {
        val roll = Random.nextFloat()
        val kind = when {
            roll < 0.24f -> 2
            roll < 0.44f -> 1
            else -> 0
        }
        return FallingItem(
            x = 0.12f + Random.nextFloat() * 0.76f,
            y = offsetY,
            speed = 0.014f + stage * 0.0028f + Random.nextFloat() * 0.004f,
            kind = kind
        )
    }

    LaunchedEffect(restartKey, isPaused, finished) {
        while (!isPaused && !finished) {
            delay(28L)
            tick++
            val desiredCount = if (stage >= 2) 3 else 2
            if (items.size < desiredCount) items.add(spawnItem(-0.25f))

            for (i in items.indices) {
                val it = items[i]
                val ny = it.y + it.speed
                if (ny >= 0.79f && ny <= 0.91f && abs(it.x - basketX) < 0.145f) {
                    when (it.kind) {
                        2 -> {
                            lives--
                            combo = 0
                            sound.playLose()
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            particles.spawnBurst(it.x, 0.84f, Color(0xFFFF1744), count = 14, speed = 0.026f)
                            popSeq++
                            popups.add(FloatingPopup(popSeq, "بمب! 💔", it.x, 0.76f, HotPinkGlow))
                        }
                        1 -> {
                            combo++
                            val gain = 45 + (combo.coerceAtMost(4) - 1) * 10
                            score += gain
                            onScoreChange(score)
                            sound.playPurchase()
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            particles.spawnBurst(it.x, 0.84f, GoldHighlight, count = 14, speed = 0.025f)
                            popSeq++
                            popups.add(FloatingPopup(popSeq, "+${gain.toPersianDigits()} ⭐", it.x, 0.76f, GoldHighlight))
                        }
                        else -> {
                            combo++
                            val gain = 20 + (combo.coerceAtMost(4) - 1) * 5
                            score += gain
                            onScoreChange(score)
                            sound.playSpinTick()
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            particles.spawnBurst(it.x, 0.84f, HotPinkGlow, count = 9, speed = 0.02f)
                            popSeq++
                            popups.add(FloatingPopup(popSeq, "+${gain.toPersianDigits()}", it.x, 0.76f, NeonCyan))
                        }
                    }
                    val nextStage = (score / 120) + 1
                    if (nextStage > stage) {
                        stage = nextStage
                        onStageChange(stage)
                        sound.playWin()
                    }
                    items[i] = spawnItem()
                } else if (ny > 0.99f) {
                    if (it.kind != 2) {
                        lives--
                        combo = 0
                    }
                    items[i] = spawnItem()
                } else {
                    items[i] = it.copy(y = ny)
                }
            }

            particles.stepParticles(0.06f, 0.001f)
            popups.stepPopups(0.048f)

            if (lives <= 0) {
                finished = true
                onFinish(score >= 60, stage, score, (score + 45).coerceAtMost(210), (score / 55).coerceAtMost(6), (score / 2 + 25).coerceAtMost(135))
            }
        }
    }

    ArcadePanelCard {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("جان: ${"❤️".repeat(lives.coerceAtLeast(0))}", color = Color.White, fontWeight = FontWeight.Bold)
            ArcadeStreakBadge(combo = combo)
            Text("مرحله ${stage.toPersianDigits()}", color = GoldHighlight, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(235.dp)
                .clip(RoundedCornerShape(22.dp))
                .border(1.8.dp, Color.White.copy(0.72f), RoundedCornerShape(22.dp))
                .pointerInput(isPaused, finished) {
                    detectHorizontalDragGestures { change, _ ->
                        if (!isPaused && !finished) {
                            basketX = (change.position.x / size.width).coerceIn(0.11f, 0.89f)
                        }
                    }
                }
                .pointerInput(isPaused, finished) {
                    detectTapGestures { offset ->
                        if (!isPaused && !finished) {
                            basketX = (offset.x / size.width).coerceIn(0.11f, 0.89f)
                        }
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val minDim = size.minDimension
                drawRect(Brush.verticalGradient(listOf(Color(0xFF210847), Color(0xFF561D7A), Color(0xFF9C3E8B))))
                drawAmbientStars(tick, count = 16)

                // Soft glowing orchard floor
                drawRect(Color(0x44FF67A8), Offset(0f, size.height * 0.89f), Size(size.width, size.height * 0.11f))

                // Falling items
                for (it in items) {
                    if (it.y < -0.02f) continue
                    val center = Offset(size.width * it.x, size.height * it.y)
                    val r = minDim * 0.056f
                    when (it.kind) {
                        2 -> {
                            drawCircle(Color(0xFF20102A), r, center)
                            val pulse = 0.7f + 0.3f * sin(tick * 0.4f)
                            drawCircle(Color(0xFFFF1744).copy(alpha = pulse), r * 0.62f, center)
                            drawCircle(GoldHighlight, r * 0.2f, Offset(center.x, center.y - r * 0.95f))
                        }
                        1 -> {
                            drawCircle(RoyalGold.copy(0.38f), r * 1.6f, center)
                            drawFourPointStar(center, r * 1.1f, GoldHighlight)
                            drawFourPointStar(center, r * 0.55f, Color.White)
                        }
                        else -> {
                            drawGlossyOrb(center, r, HotPinkGlow, SakuraPink)
                            // Little green leaf
                            drawOval(
                                color = Color(0xFF69F0AE),
                                topLeft = Offset(center.x - r * 0.1f, center.y - r * 1.32f),
                                size = Size(r * 0.55f, r * 0.36f)
                            )
                        }
                    }
                }

                // Catcher basket (proportional!)
                val bw = size.width * 0.24f
                val bh = size.height * 0.095f
                val bx = size.width * basketX - bw / 2f
                val by = size.height * 0.84f
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(GoldHighlight, RoyalGold, HotPinkGlow), startY = by, endY = by + bh),
                    topLeft = Offset(bx, by),
                    size = Size(bw, bh),
                    cornerRadius = CornerRadius(bh * 0.45f, bh * 0.45f)
                )
                drawRoundRect(
                    color = Color.White.copy(0.8f),
                    topLeft = Offset(bx, by),
                    size = Size(bw, bh),
                    cornerRadius = CornerRadius(bh * 0.45f, bh * 0.45f),
                    style = Stroke(width = 2.4f)
                )
                // Glossy top rim
                drawRoundRect(
                    color = Color.White.copy(0.5f),
                    topLeft = Offset(bx + bw * 0.1f, by + bh * 0.14f),
                    size = Size(bw * 0.8f, bh * 0.24f),
                    cornerRadius = CornerRadius(bh * 0.2f, bh * 0.2f)
                )

                drawParticles(particles)
            }
            FloatingPopupsOverlay(popups = popups, modifier = Modifier.fillMaxSize())
        }

        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GlossyButton("راست ➡️", { basketX = (basketX + 0.15f).coerceAtMost(0.89f) }, colors = listOf(SkyBlue, RoyalPurple), modifier = Modifier.weight(1f))
            GlossyButton("⬅️ چپ", { basketX = (basketX - 0.15f).coerceAtLeast(0.11f) }, colors = listOf(SkyBlue, RoyalPurple), modifier = Modifier.weight(1f))
        }
        if (finished) {
            Spacer(Modifier.height(8.dp))
            Text("بازی تمام شد! امتیاز: ${score.toPersianDigits()}", color = GoldHighlight, fontFamily = LalezarFontFamily, fontSize = 20.sp)
        }
    }
}
