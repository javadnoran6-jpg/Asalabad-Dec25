package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import com.example.ui.components.GlossyButton
import com.example.ui.components.RoyalCrown3D
import com.example.ui.components.toPersianDigits
import com.example.ui.theme.BerryPink
import com.example.ui.theme.CeruleanBubble
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.HotPinkGlow
import com.example.ui.theme.LalezarFontFamily
import com.example.ui.theme.MintSageDark
import com.example.ui.theme.NebulaDeep
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SakuraPink
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.WarmGold
import com.example.util.SoundManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

@Composable
fun ClassicSnakesGame(
    restartKey: Int,
    sound: SoundManager,
    onScoreChange: (Int) -> Unit,
    onFinish: (Boolean, Int, Int, Int, Int, Int) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val ladders = remember { mapOf(3 to 11, 7 to 16, 12 to 20) }
    val snakes = remember { mapOf(14 to 5, 19 to 8, 23 to 15) }
    var playerPos by remember(restartKey) { mutableIntStateOf(1) }
    var botPos by remember(restartKey) { mutableIntStateOf(1) }
    var lastDice by remember(restartKey) { mutableIntStateOf(1) }
    var rolling by remember(restartKey) { mutableStateOf(false) }
    var status by remember(restartKey) { mutableStateOf("تاس بینداز تا به تاج خانه ۲۵ برسی! 🎲") }
    var finished by remember(restartKey) { mutableStateOf(false) }
    val diceScale by animateFloatAsState(
        targetValue = if (rolling) 1.18f else 1f,
        animationSpec = spring(dampingRatio = 0.45f),
        label = "dice_scale"
    )

    ArcadePanelCard {
        Text(status, color = GoldHighlight, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
            for (row in 4 downTo 0) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    val cols = if (row % 2 == 0) 0..4 else 4 downTo 0
                    for (col in cols) {
                        val cell = row * 5 + col + 1
                        val isLadder = ladders.containsKey(cell)
                        val isSnake = snakes.containsKey(cell)
                        val hasPlayer = playerPos == cell
                        val bg = when {
                            cell == 25 -> RoyalGold
                            isLadder -> MintSageDark
                            isSnake -> Color(0xFFB71C5C)
                            (row + col) % 2 == 0 -> Color(0xFF4A217B)
                            else -> Color(0xFF6B359F)
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(bg)
                                .border(
                                    width = if (hasPlayer) 2.dp else 1.dp,
                                    color = if (hasPlayer) GoldHighlight else Color.White.copy(0.45f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                        ) {
                            Text(
                                text = when {
                                    cell == 25 -> "👑"
                                    isLadder -> "🪜"
                                    isSnake -> "🐍"
                                    else -> cell.toPersianDigits()
                                },
                                color = Color.White,
                                fontSize = if (isLadder || isSnake || cell == 25) 14.sp else 11.sp,
                                modifier = Modifier.align(Alignment.TopStart).padding(3.dp)
                            )
                            Row(Modifier.align(Alignment.BottomEnd).padding(2.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                if (playerPos == cell) Box(Modifier.size(14.dp).clip(CircleShape).background(HotPinkGlow).border(1.5.dp, Color.White, CircleShape))
                                if (botPos == cell) Box(Modifier.size(14.dp).clip(CircleShape).background(NeonCyan).border(1.5.dp, Color.White, CircleShape))
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
            Text("🔴 تو: ${playerPos.toPersianDigits()}", color = Color.White, fontWeight = FontWeight.Bold)
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .scale(diceScale)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.verticalGradient(listOf(GoldHighlight, RoyalGold)))
                    .border(1.5.dp, Color.White, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(lastDice.toPersianDigits(), color = NebulaDeep, fontFamily = LalezarFontFamily, fontSize = 22.sp)
            }
            Text("🔵 حریف: ${botPos.toPersianDigits()}", color = NeonCyan, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(12.dp))
        if (!finished) {
            GlossyButton(
                text = if (rolling) "تاس می‌چرخد..." else "تاس بینداز 🎲",
                enabled = !rolling,
                onClick = {
                    rolling = true
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    scope.launch {
                        repeat(5) {
                            lastDice = Random.nextInt(1, 7)
                            sound.playSpinTick()
                            delay(65L)
                        }
                        val roll = Random.nextInt(1, 7)
                        lastDice = roll
                        rolling = false
                        var np = (playerPos + roll).coerceAtMost(25)
                        var note = "تاس ${roll.toPersianDigits()} آوردی!"
                        ladders[np]?.let { np = it; note = "نردبان! پرش به ${it.toPersianDigits()} 🪜"; sound.playPurchase(); haptic.performHapticFeedback(HapticFeedbackType.LongPress) }
                        snakes[np]?.let { np = it; note = "مار! سقوط به ${it.toPersianDigits()} 🐍"; sound.playLose(); haptic.performHapticFeedback(HapticFeedbackType.LongPress) }
                        playerPos = np
                        onScoreChange(playerPos * 10)
                        if (playerPos >= 25) {
                            finished = true
                            status = "برنده شدی! 👑"
                            sound.playWin()
                            onFinish(true, 1, 250, 200, 6, 120)
                            return@launch
                        }
                        val br = Random.nextInt(1, 6)
                        var nb = (botPos + br).coerceAtMost(25)
                        ladders[nb]?.let { nb = it }
                        snakes[nb]?.let { nb = it }
                        botPos = nb
                        status = note
                        if (botPos >= 25) {
                            finished = true
                            status = "حریف زودتر رسید!"
                            sound.playLose()
                            onFinish(false, 1, playerPos * 10, 35, 0, 30)
                        }
                    }
                },
                colors = listOf(Color(0xFF66BB6A), MintSageDark),
                modifier = Modifier.fillMaxWidth(),
                testTag = "snakes_roll_button"
            )
        }
    }
}

@Composable
fun TicTacToeGame(
    restartKey: Int,
    sound: SoundManager,
    onScoreChange: (Int) -> Unit,
    onFinish: (Boolean, Int, Int, Int, Int, Int) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var vsBot by remember { mutableStateOf(true) }
    var winCells by remember(restartKey, vsBot) { mutableStateOf<Set<Int>>(emptySet()) }
    val board = remember(restartKey, vsBot) { mutableStateListOf<String>().apply { repeat(9) { add("") } } }
    var turnX by remember(restartKey, vsBot) { mutableStateOf(true) }
    var xWins by remember { mutableIntStateOf(0) }
    var oWins by remember { mutableIntStateOf(0) }
    var status by remember(restartKey, vsBot) { mutableStateOf("نوبت بازیکن اول (❌)") }
    var finished by remember(restartKey, vsBot) { mutableStateOf(false) }

    val winLines = remember {
        listOf(
            listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
            listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
            listOf(0, 4, 8), listOf(2, 4, 6)
        )
    }

    fun checkWinner(): Pair<String, Set<Int>>? {
        for (l in winLines) {
            val a = board[l[0]]
            if (a.isNotEmpty() && a == board[l[1]] && a == board[l[2]]) return a to l.toSet()
        }
        return if (board.none { it.isEmpty() }) "DRAW" to emptySet() else null
    }

    fun pickSmartBotCell(): Int? {
        val empty = board.indices.filter { board[it].isEmpty() }
        if (empty.isEmpty()) return null
        for (i in empty) {
            board[i] = "O"
            val win = checkWinner()?.first == "O"
            board[i] = ""
            if (win) return i
        }
        for (i in empty) {
            board[i] = "X"
            val block = checkWinner()?.first == "X"
            board[i] = ""
            if (block) return i
        }
        if (4 in empty) return 4
        return empty.random()
    }

    fun handleResult(res: String, cells: Set<Int>) {
        finished = true
        winCells = cells
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        when (res) {
            "X" -> {
                xWins++
                sound.playWin()
                onScoreChange(xWins * 50)
                status = "بازیکن ❌ برنده شد! 🎉"
                onFinish(true, 1, xWins * 50, 140, 4, 90)
            }
            "O" -> {
                oWins++
                if (vsBot) sound.playLose() else sound.playWin()
                status = if (vsBot) "هوش مصنوعی ⭕ برنده شد!" else "بازیکن دوم ⭕ برنده شد! 🎉"
                onFinish(!vsBot, 1, xWins * 50, if (vsBot) 35 else 110, if (vsBot) 0 else 2, 42)
            }
            else -> {
                status = "مساوی شد! 🤝"
                onFinish(false, 1, xWins * 50 + 10, 55, 1, 38)
            }
        }
    }

    ArcadePanelCard {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = vsBot,
                onClick = { vsBot = true },
                label = { Text("با هوش مصنوعی", color = if (vsBot) NebulaDeep else Color.White, fontWeight = FontWeight.Bold) },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = RoyalGold, containerColor = Color(0xFF4A1E75))
            )
            FilterChip(
                selected = !vsBot,
                onClick = { vsBot = false },
                label = { Text("دونفره روی گوشی", color = if (!vsBot) NebulaDeep else Color.White, fontWeight = FontWeight.Bold) },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = HotPinkGlow, containerColor = Color(0xFF4A1E75))
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            Text("❌ بازیکن ۱: ${xWins.toPersianDigits()}", color = SakuraPink, fontWeight = FontWeight.Bold)
            Text("⭕ بازیکن ۲: ${oWins.toPersianDigits()}", color = NeonCyan, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(6.dp))
        Text(status, color = GoldHighlight, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))

        Column(verticalArrangement = Arrangement.spacedBy(9.dp), modifier = Modifier.fillMaxWidth(0.86f)) {
            for (r in 0..2) {
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    for (c in 0..2) {
                        val idx = r * 3 + c
                        val value = board[idx]
                        val isWin = idx in winCells
                        val cellScale by animateFloatAsState(
                            targetValue = if (isWin) 1.08f else 1f,
                            animationSpec = spring(dampingRatio = 0.45f),
                            label = "ttt_scale_$idx"
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .scale(cellScale)
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    if (isWin) Brush.verticalGradient(listOf(GoldHighlight.copy(0.6f), RoyalGold.copy(0.35f)))
                                    else Brush.verticalGradient(listOf(Color(0xFF481C80), Color(0xFF2D0F57)))
                                )
                                .border(
                                    width = if (isWin) 3.dp else 2.dp,
                                    color = when {
                                        isWin -> GoldHighlight
                                        value == "X" -> HotPinkGlow
                                        value == "O" -> NeonCyan
                                        else -> Color.White.copy(0.45f)
                                    },
                                    shape = RoundedCornerShape(18.dp)
                                )
                                .testTag("ttt_cell_$idx")
                                .clickable(enabled = !finished && value.isEmpty()) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    sound.playTap()
                                    val mark = if (turnX) "X" else "O"
                                    board[idx] = mark
                                    val res = checkWinner()
                                    if (res != null) {
                                        handleResult(res.first, res.second)
                                    } else if (vsBot && turnX) {
                                        val botMove = pickSmartBotCell()
                                        if (botMove != null) {
                                            board[botMove] = "O"
                                            val botRes = checkWinner()
                                            if (botRes != null) handleResult(botRes.first, botRes.second)
                                            else status = "نوبت تو (❌)"
                                        }
                                    } else {
                                        turnX = !turnX
                                        status = if (turnX) "نوبت بازیکن اول (❌)" else "نوبت بازیکن دوم (⭕)"
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = when (value) {
                                    "X" -> "❌"
                                    "O" -> "⭕"
                                    else -> ""
                                },
                                fontSize = 38.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ClassicWordGuessGame(
    restartKey: Int,
    sound: SoundManager,
    onScoreChange: (Int) -> Unit,
    onFinish: (Boolean, Int, Int, Int, Int, Int) -> Unit
) {
    val wordBank = remember {
        listOf(
            "عسل" to "نام شیرین همین بازی!",
            "تاج" to "روی سر ملکه و سلطان می‌درخشد",
            "ستاره" to "در آسمان شب می‌درخشد",
            "الماس" to "سنگی آبی و گرانبها",
            "قلب" to "نماد محبت و دوستی در چت",
            "شکوفه" to "گل‌های صورتی ساکورا"
        )
    }
    var roundIdx by remember(restartKey) { mutableIntStateOf(0) }
    val (targetWord, clue) = wordBank[roundIdx % wordBank.size]
    val guessed = remember(restartKey, roundIdx) { mutableStateListOf<Char>() }
    var lives by remember(restartKey, roundIdx) { mutableIntStateOf(4) }
    var finished by remember(restartKey, roundIdx) { mutableStateOf(false) }
    val alphabet = remember { listOf('ا', 'ب', 'پ', 'ت', 'ج', 'د', 'ر', 'س', 'ش', 'ف', 'ق', 'ک', 'ل', 'م', 'ن', 'و', 'ه', 'ی') }

    ArcadePanelCard {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Filled.Lightbulb, contentDescription = null, tint = GoldHighlight)
            Text("راهنما: $clue", color = GoldHighlight, style = MaterialTheme.typography.bodyMedium)
        }
        Spacer(Modifier.height(6.dp))
        Text("جان‌ها: ${"❤️".repeat(lives.coerceAtLeast(0))}", color = Color.White)
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            targetWord.forEach { ch ->
                val show = ch in guessed || finished
                Box(
                    modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp))
                        .background(if (show) BerryPink else Color(0xFF3E186E))
                        .border(1.5.dp, if (show) RoyalGold else Color.White.copy(0.6f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(if (show) ch.toString() else "؟", color = Color.White, fontFamily = LalezarFontFamily, fontSize = 24.sp)
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        if (!finished) {
            alphabet.chunked(6).forEach { rowChars ->
                Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    rowChars.forEach { ch ->
                        val used = ch in guessed
                        val hit = used && ch in targetWord
                        Box(
                            modifier = Modifier.weight(1f).height(46.dp).clip(RoundedCornerShape(10.dp))
                                .background(when { hit -> MintSageDark; used -> Color(0xFF453654); else -> RoyalPurple })
                                .border(1.dp, Color.White.copy(if (used) 0.25f else 0.7f), RoundedCornerShape(10.dp))
                                .clickable(enabled = !used) {
                                    sound.playTap()
                                    guessed.add(ch)
                                    if (ch !in targetWord) {
                                        lives--
                                        if (lives <= 0) {
                                            finished = true
                                            onFinish(false, roundIdx + 1, roundIdx * 60, 25, 0, 20)
                                        }
                                    } else if (targetWord.all { it in guessed }) {
                                        finished = true
                                        val sc = (roundIdx + 1) * 80
                                        onScoreChange(sc)
                                        onFinish(true, roundIdx + 1, sc, 160, 5, 95)
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) { Text(ch.toString(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp) }
                    }
                }
            }
        } else {
            Text("کلمه: «$targetWord»", color = GoldHighlight, fontFamily = LalezarFontFamily, fontSize = 22.sp)
            Spacer(Modifier.height(10.dp))
            GlossyButton("کلمه بعدی", { roundIdx++ }, icon = Icons.Filled.Refresh, colors = listOf(GoldHighlight, RoyalGold), textColor = NebulaDeep)
        }
    }
}

@Composable
fun ClassicDotsGame(
    restartKey: Int,
    sound: SoundManager,
    onScoreChange: (Int) -> Unit,
    onFinish: (Boolean, Int, Int, Int, Int, Int) -> Unit
) {
    val hEdges = remember(restartKey) { mutableStateListOf<Int>().apply { repeat(6) { add(0) } } }
    val vEdges = remember(restartKey) { mutableStateListOf<Int>().apply { repeat(6) { add(0) } } }
    val boxes = remember(restartKey) { mutableStateListOf<Int>().apply { repeat(4) { add(0) } } }
    var pScore by remember(restartKey) { mutableIntStateOf(0) }
    var bScore by remember(restartKey) { mutableIntStateOf(0) }
    var finished by remember(restartKey) { mutableStateOf(false) }

    fun claim(owner: Int): Boolean {
        var got = false
        for (r in 0..1) for (c in 0..1) {
            val b = r * 2 + c
            if (boxes[b] == 0 && hEdges[r * 2 + c] != 0 && hEdges[(r + 1) * 2 + c] != 0 && vEdges[r * 3 + c] != 0 && vEdges[r * 3 + c + 1] != 0) {
                boxes[b] = owner; got = true
            }
        }
        pScore = boxes.count { it == 1 }
        bScore = boxes.count { it == 2 }
        onScoreChange(pScore * 50)
        if (boxes.all { it != 0 } && !finished) {
            finished = true
            val won = pScore >= bScore
            onFinish(won, 1, pScore * 50, if (won) 180 else 40, if (won) 5 else 0, if (won) 110 else 30)
        }
        return got
    }

    fun botMove() {
        if (finished) return
        val choices = hEdges.indices.filter { hEdges[it] == 0 }.map { true to it } + vEdges.indices.filter { vEdges[it] == 0 }.map { false to it }
        if (choices.isEmpty()) return
        // Smart bot: grab any edge that immediately completes a square!
        val winning = choices.firstOrNull { (isH, idx) ->
            if (isH) hEdges[idx] = 2 else vEdges[idx] = 2
            val completes = (0..1).any { r ->
                (0..1).any { c ->
                    val b = r * 2 + c
                    boxes[b] == 0 && hEdges[r * 2 + c] != 0 && hEdges[(r + 1) * 2 + c] != 0 && vEdges[r * 3 + c] != 0 && vEdges[r * 3 + c + 1] != 0
                }
            }
            if (isH) hEdges[idx] = 0 else vEdges[idx] = 0
            completes
        }
        val (isH, idx) = winning ?: choices.random()
        if (isH) hEdges[idx] = 2 else vEdges[idx] = 2
        if (claim(2) && !finished) botMove()
    }

    ArcadePanelCard {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            Text("👑 تو: ${pScore.toPersianDigits()}", color = HotPinkGlow, fontWeight = FontWeight.Bold)
            Text("💎 حریف: ${bScore.toPersianDigits()}", color = NeonCyan, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(14.dp))
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            for (r in 0..2) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    for (c in 0..1) {
                        Box(Modifier.size(16.dp).clip(CircleShape).background(Color.White).border(2.dp, NeonCyan, CircleShape))
                        val idx = r * 2 + c
                        val owner = hEdges[idx]
                        Box(
                            Modifier.width(80.dp).height(34.dp).clickable {
                                if (!finished && owner == 0) {
                                    sound.playTap(); hEdges[idx] = 1
                                    if (!claim(1) && !finished) botMove()
                                }
                            },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(Modifier.fillMaxWidth().height(if (owner == 0) 6.dp else 10.dp).clip(RoundedCornerShape(50))
                                .background(when (owner) { 1 -> HotPinkGlow; 2 -> NeonCyan; else -> Color.White.copy(0.28f) }))
                        }
                    }
                    Box(Modifier.size(16.dp).clip(CircleShape).background(Color.White).border(2.dp, NeonCyan, CircleShape))
                }
                if (r < 2) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        for (c in 0..2) {
                            val vIdx = r * 3 + c
                            val owner = vEdges[vIdx]
                            Box(
                                Modifier.width(34.dp).height(68.dp).clickable {
                                    if (!finished && owner == 0) {
                                        sound.playTap(); vEdges[vIdx] = 1
                                        if (!claim(1) && !finished) botMove()
                                    }
                                },
                                contentAlignment = Alignment.Center
                            ) {
                                Box(Modifier.width(if (owner == 0) 6.dp else 10.dp).height(68.dp).clip(RoundedCornerShape(50))
                                    .background(when (owner) { 1 -> HotPinkGlow; 2 -> NeonCyan; else -> Color.White.copy(0.28f) }))
                            }
                            if (c < 2) {
                                val bOwner = boxes[r * 2 + c]
                                Box(Modifier.size(64.dp).clip(RoundedCornerShape(14.dp))
                                    .background(when (bOwner) { 1 -> HotPinkGlow.copy(0.45f); 2 -> NeonCyan.copy(0.40f); else -> Color.Transparent }),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (bOwner == 1) Text("👑", fontSize = 24.sp)
                                    if (bOwner == 2) Text("💎", fontSize = 22.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ClassicNumberGuessGame(
    restartKey: Int,
    sound: SoundManager,
    onScoreChange: (Int) -> Unit,
    onFinish: (Boolean, Int, Int, Int, Int, Int) -> Unit
) {
    var secret by remember(restartKey) { mutableIntStateOf(Random.nextInt(1, 51)) }
    var guessInput by remember(restartKey) { mutableStateOf("") }
    var lastDiff by remember(restartKey) { mutableIntStateOf(50) }
    var attemptsLeft by remember(restartKey) { mutableIntStateOf(6) }
    var hint by remember(restartKey) { mutableStateOf("عددی بین ۱ تا ۵۰ حدس بزن!") }
    var finished by remember(restartKey) { mutableStateOf(false) }

    ArcadePanelCard {
        Text("شانس باقی‌مانده: ${attemptsLeft.toPersianDigits()}", color = GoldHighlight, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        Box(
            Modifier.size(96.dp).clip(RoundedCornerShape(24.dp))
                .background(Brush.verticalGradient(listOf(SkyBlue, CeruleanBubble)))
                .border(2.dp, if (finished) RoyalGold else Color.White, RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(if (finished) secret.toPersianDigits() else "؟", fontFamily = LalezarFontFamily, fontSize = 44.sp, color = Color.White)
        }
        Spacer(Modifier.height(8.dp))
        if (lastDiff < 50 && !finished) {
            val warmth = (1f - lastDiff / 50f).coerceIn(0.08f, 1f)
            LinearProgressIndicator(
                progress = { warmth },
                modifier = Modifier.fillMaxWidth(0.75f).height(8.dp).clip(RoundedCornerShape(50)),
                color = if (warmth > 0.7f) HotPinkGlow else GoldHighlight,
                trackColor = Color.White.copy(0.2f)
            )
            Spacer(Modifier.height(4.dp))
        }
        Text(hint, color = Color.White, textAlign = TextAlign.Center)
        Spacer(Modifier.height(12.dp))
        if (!finished) {
            OutlinedTextField(
                value = guessInput,
                onValueChange = { if (it.length <= 2) guessInput = it.filter(Char::isDigit) },
                label = { Text("عدد (۱ تا ۵۰)", color = SakuraPink) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                    focusedBorderColor = RoyalGold, unfocusedBorderColor = Color.White.copy(0.6f)
                ),
                modifier = Modifier.fillMaxWidth().testTag("number_guess_input")
            )
            Spacer(Modifier.height(10.dp))
            GlossyButton("ثبت حدس", {
                sound.playTap()
                val g = guessInput.toIntOrNull()
                if (g == null || g !in 1..50) { hint = "یک عدد بین ۱ تا ۵۰ بنویس!"; return@GlossyButton }
                lastDiff = abs(secret - g)
                if (g == secret) {
                    val sc = attemptsLeft * 25
                    onScoreChange(sc)
                    hint = "آفرین! درست حدس زدی (${secret.toPersianDigits()}) 🎉"
                    finished = true
                    sound.playWin()
                    onFinish(true, 1, sc, 130, 4, 85)
                } else {
                    attemptsLeft--
                    guessInput = ""
                    if (attemptsLeft <= 0) {
                        hint = "تمام شد! عدد ${secret.toPersianDigits()} بود"
                        finished = true
                        sound.playLose()
                        onFinish(false, 1, 10, 25, 0, 20)
                    } else {
                        val temp = if (lastDiff <= 5) "خیلی نزدیکی! 🔥" else if (lastDiff <= 12) "نزدیک شدی!" else ""
                        hint = (if (g < secret) "بزرگ‌تر از ${g.toPersianDigits()} ⬆️" else "کوچک‌تر از ${g.toPersianDigits()} ⬇️") + (if (temp.isNotEmpty()) "  $temp" else "")
                    }
                }
            }, colors = listOf(HotPinkGlow, BerryPink), modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
fun MemoryPuzzleGame(
    restartKey: Int,
    sound: SoundManager,
    onScoreChange: (Int) -> Unit,
    onFinish: (Boolean, Int, Int, Int, Int, Int) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val symbols = remember(restartKey) { (listOf("👑", "💎", "💖", "⭐", "🌸", "🎁") + listOf("👑", "💎", "💖", "⭐", "🌸", "🎁")).shuffled() }
    val revealed = remember(restartKey) { mutableStateListOf<Boolean>().apply { repeat(12) { add(false) } } }
    val matched = remember(restartKey) { mutableStateListOf<Boolean>().apply { repeat(12) { add(false) } } }
    var firstIdx by remember(restartKey) { mutableStateOf<Int?>(null) }
    var secondIdx by remember(restartKey) { mutableStateOf<Int?>(null) }
    var moves by remember(restartKey) { mutableIntStateOf(0) }
    var pairs by remember(restartKey) { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()

    ArcadePanelCard {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            Text("حرکت‌ها: ${moves.toPersianDigits()}", color = Color.White, fontWeight = FontWeight.Bold)
            Text("جفت‌ها: ${pairs.toPersianDigits()}/۶", color = GoldHighlight, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (r in 0..2) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (c in 0..3) {
                        val idx = r * 4 + c
                        val isOpen = revealed[idx] || matched[idx]
                        val cardScale by animateFloatAsState(
                            targetValue = if (matched[idx]) 1.04f else if (isOpen) 1.06f else 1f,
                            animationSpec = spring(dampingRatio = 0.5f),
                            label = "mem_scale_$idx"
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(0.95f)
                                .scale(cardScale)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (matched[idx]) Brush.verticalGradient(listOf(MintSageDark, Color(0xFF1F5D52)))
                                    else if (isOpen) Brush.verticalGradient(listOf(HotPinkGlow, BerryPink))
                                    else Brush.verticalGradient(listOf(RoyalPurple, Color(0xFF2D0D57)))
                                )
                                .border(1.8.dp, if (matched[idx]) RoyalGold else Color.White.copy(0.65f), RoundedCornerShape(16.dp))
                                .clickable(enabled = !isOpen && secondIdx == null) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    sound.playTap()
                                    revealed[idx] = true
                                    val first = firstIdx
                                    if (first == null) {
                                        firstIdx = idx
                                    } else {
                                        secondIdx = idx
                                        moves++
                                        scope.launch {
                                            delay(520L)
                                            if (symbols[first] == symbols[idx]) {
                                                matched[first] = true
                                                matched[idx] = true
                                                pairs++
                                                sound.playPurchase()
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                onScoreChange(pairs * 30)
                                                if (pairs == 6) {
                                                    sound.playWin()
                                                    val bonus = (210 - moves * 6).coerceAtLeast(65)
                                                    onFinish(true, 1, bonus, 180, 5, 105)
                                                }
                                            } else {
                                                revealed[first] = false
                                                revealed[idx] = false
                                            }
                                            firstIdx = null
                                            secondIdx = null
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(if (isOpen) symbols[idx] else "❓", fontSize = if (isOpen) 30.sp else 24.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LuckyWheelGame(
    restartKey: Int,
    sound: SoundManager,
    onScoreChange: (Int) -> Unit,
    onFinish: (Boolean, Int, Int, Int, Int, Int) -> Unit
) {
    val prizes = remember {
        listOf(
            Triple("+۱۰۰ سکه", Color(0xFFE91E63), Triple(100, 0, 25)),
            Triple("+۸ الماس", Color(0xFF00ACC1), Triple(0, 8, 40)),
            Triple("+۱۸۰ سکه", Color(0xFFFFB300), Triple(180, 0, 45)),
            Triple("+۵ الماس", Color(0xFF8E24AA), Triple(20, 5, 35)),
            Triple("+۶۰ سکه", Color(0xFF43A047), Triple(60, 0, 20)),
            Triple("+۱۲ الماس", Color(0xFF3949AB), Triple(0, 12, 60)),
            Triple("+۲۵۰ سکه", Color(0xFFEC407A), Triple(250, 0, 75)),
            Triple("+۱۰۰ XP", Color(0xFFF57C00), Triple(40, 2, 100))
        )
    }
    val rotation = remember { Animatable(0f) }
    var spinning by remember { mutableStateOf(false) }
    var resultText by remember(restartKey) { mutableStateOf("گردونه طلایی را بچرخان و جایزه بگیر! 🎡") }
    val scope = rememberCoroutineScope()

    ArcadePanelCard {
        Text(resultText, color = GoldHighlight, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(10.dp))
        Box(modifier = Modifier.size(258.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Outer golden carnival bezel + glowing bulbs
                val outerR = size.minDimension * 0.49f
                val center = Offset(size.width / 2f, size.height / 2f)
                drawCircle(Brush.radialGradient(listOf(RoyalGold.copy(0.45f), Color.Transparent), center, outerR * 1.1f), outerR * 1.05f, center)
                drawCircle(Brush.verticalGradient(listOf(GoldHighlight, RoyalGold, WarmGold)), outerR, center)
                for (i in 0 until 16) {
                    val ang = i * (2.0 * PI / 16.0)
                    val bx = center.x + cos(ang).toFloat() * (outerR * 0.94f)
                    val by = center.y + sin(ang).toFloat() * (outerR * 0.94f)
                    drawCircle(if (i % 2 == 0) Color.White else NeonCyan, size.minDimension * 0.018f, Offset(bx, by))
                }
            }
            Canvas(modifier = Modifier.size(226.dp).rotate(rotation.value)) {
                val sweep = 360f / prizes.size
                prizes.forEachIndexed { idx, (_, col, _) ->
                    drawArc(
                        color = col,
                        startAngle = idx * sweep - 90f,
                        sweepAngle = sweep,
                        useCenter = true
                    )
                    drawArc(
                        color = Color.White.copy(0.7f),
                        startAngle = idx * sweep - 90f,
                        sweepAngle = sweep,
                        useCenter = true,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(3.2f)
                    )
                }
                drawCircle(GoldHighlight, radius = size.width * 0.16f)
                drawCircle(NebulaDeep, radius = size.width * 0.105f)
            }
            RoyalCrown3D(crownStyle = "gold", modifier = Modifier.size(34.dp))
            // Pointer triangle at top
            Canvas(modifier = Modifier.align(Alignment.TopCenter).offset(y = (-6).dp).size(30.dp)) {
                val p = Path().apply {
                    moveTo(size.width / 2f, size.height)
                    lineTo(0f, 0f)
                    lineTo(size.width, 0f)
                    close()
                }
                drawPath(p, color = HotPinkGlow)
                drawPath(p, color = Color.White, style = androidx.compose.ui.graphics.drawscope.Stroke(2.2f))
            }
        }
        Spacer(Modifier.height(16.dp))
        GlossyButton(
            text = if (spinning) "در حال چرخش..." else "چرخش گردونه شانس 🎡",
            enabled = !spinning,
            onClick = {
                spinning = true
                sound.playSpinTick()
                scope.launch {
                    val idx = Random.nextInt(prizes.size)
                    val sweep = 360f / prizes.size
                    val target = rotation.value + 360f * 6 + (360f - (idx * sweep + sweep / 2f)) - (rotation.value % 360f)
                    rotation.animateTo(target, tween(2600, easing = FastOutSlowInEasing))
                    val (label, _, rew) = prizes[idx]
                    sound.playWin()
                    resultText = "تبریک! برنده شدی: $label 🎉"
                    onScoreChange(rew.first + rew.second * 15)
                    onFinish(true, 1, rew.first + rew.second * 15, rew.first, rew.second, rew.third)
                    spinning = false
                }
            },
            colors = listOf(GoldHighlight, RoyalGold, WarmGold),
            textColor = NebulaDeep,
            modifier = Modifier.fillMaxWidth(),
            testTag = "spin_wheel_button"
        )
    }
}
