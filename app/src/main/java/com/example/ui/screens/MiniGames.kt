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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GlossyButton
import com.example.ui.components.RoyalCrown3D
import com.example.ui.components.toPersianDigits
import com.example.ui.theme.BerryPink
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.HotPinkGlow
import com.example.ui.theme.LalezarFontFamily
import com.example.ui.theme.NebulaDeep
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.SakuraPink
import com.example.util.SoundManager

private data class GameResultSummary(
    val won: Boolean,
    val stage: Int,
    val score: Int,
    val coins: Int,
    val diamonds: Int,
    val xp: Int
)

@Composable
fun MiniGameHostScreen(
    game: MiniGameType,
    soundEnabled: Boolean,
    sound: SoundManager,
    onToggleSound: () -> Unit,
    onBack: () -> Unit,
    onFinishGame: (gameKey: String, won: Boolean, stage: Int, score: Int, coins: Int, diamonds: Int, xp: Int) -> Unit
) {
    var isStarted by remember(game) { mutableStateOf(false) }
    var isPaused by remember(game) { mutableStateOf(false) }
    var restartKey by remember(game) { mutableIntStateOf(0) }
    var stage by remember(game) { mutableIntStateOf(1) }
    var score by remember(game) { mutableIntStateOf(0) }
    var summary by remember(game) { mutableStateOf<GameResultSummary?>(null) }

    val handleFinish: (Boolean, Int, Int, Int, Int, Int) -> Unit = { won, reachedStage, finalScore, coins, diamonds, xp ->
        stage = reachedStage
        score = finalScore
        summary = GameResultSummary(won, reachedStage, finalScore, coins, diamonds, xp)
        onFinishGame(game.routeKey, won, reachedStage, finalScore, coins, diamonds, xp)
    }

    val doRestart: () -> Unit = {
        sound.playTap()
        restartKey += 1
        stage = 1
        score = 0
        summary = null
        isPaused = false
        isStarted = true
    }

    Box(modifier = Modifier.fillMaxSize()) {
        ArcadeGameScaffold(
            game = game,
            stage = stage,
            score = score,
            isStarted = isStarted,
            isPaused = isPaused,
            soundEnabled = soundEnabled,
            onBack = onBack,
            onToggleSound = onToggleSound,
            onTogglePause = { isPaused = !isPaused },
            onStart = {
                sound.playTap()
                summary = null
                isStarted = true
                isPaused = false
            },
            onRestart = doRestart,
            scrollable = true
        ) {
            when (game) {
                MiniGameType.SNAKES_LADDERS -> ClassicSnakesGame(
                    restartKey = restartKey,
                    sound = sound,
                    onScoreChange = { score = it },
                    onFinish = handleFinish
                )
                MiniGameType.TIC_TAC_TOE -> TicTacToeGame(
                    restartKey = restartKey,
                    sound = sound,
                    onScoreChange = { score = it },
                    onFinish = handleFinish
                )
                MiniGameType.WORD_GUESS -> ClassicWordGuessGame(
                    restartKey = restartKey,
                    sound = sound,
                    onScoreChange = { score = it },
                    onFinish = handleFinish
                )
                MiniGameType.DOTS_BOXES -> ClassicDotsGame(
                    restartKey = restartKey,
                    sound = sound,
                    onScoreChange = { score = it },
                    onFinish = handleFinish
                )
                MiniGameType.NUMBER_GUESS -> ClassicNumberGuessGame(
                    restartKey = restartKey,
                    sound = sound,
                    onScoreChange = { score = it },
                    onFinish = handleFinish
                )
                MiniGameType.MEMORY_PUZZLE -> MemoryPuzzleGame(
                    restartKey = restartKey,
                    sound = sound,
                    onScoreChange = { score = it },
                    onFinish = handleFinish
                )
                MiniGameType.LUCKY_WHEEL -> LuckyWheelGame(
                    restartKey = restartKey,
                    sound = sound,
                    onScoreChange = { score = it },
                    onFinish = handleFinish
                )
                MiniGameType.CANDY_MATCH -> CandyMatchGame(
                    restartKey = restartKey,
                    isPaused = isPaused,
                    sound = sound,
                    onStageChange = { stage = it },
                    onScoreChange = { score = it },
                    onFinish = handleFinish
                )
                MiniGameType.COLOR_BALLS -> ColorBallsGame(
                    restartKey = restartKey,
                    isPaused = isPaused,
                    sound = sound,
                    onStageChange = { stage = it },
                    onScoreChange = { score = it },
                    onFinish = handleFinish
                )
                MiniGameType.CASTLE_ESCAPE -> CastleEscapeGame(
                    restartKey = restartKey,
                    isPaused = isPaused,
                    sound = sound,
                    onStageChange = { stage = it },
                    onScoreChange = { score = it },
                    onFinish = handleFinish
                )
                MiniGameType.FRUIT_CATCHER -> FruitCatcherGame(
                    restartKey = restartKey,
                    isPaused = isPaused,
                    sound = sound,
                    onStageChange = { stage = it },
                    onScoreChange = { score = it },
                    onFinish = handleFinish
                )
                MiniGameType.GOLDEN_MEMORY -> GoldenMemoryGame(
                    restartKey = restartKey,
                    isPaused = isPaused,
                    sound = sound,
                    onStageChange = { stage = it },
                    onScoreChange = { score = it },
                    onFinish = handleFinish
                )
                MiniGameType.BRICK_BREAKER -> BrickBreakerGame(
                    restartKey = restartKey,
                    isPaused = isPaused,
                    sound = sound,
                    onStageChange = { stage = it },
                    onScoreChange = { score = it },
                    onFinish = handleFinish
                )
                MiniGameType.BLOCK_DROP -> BlockDropGame(
                    restartKey = restartKey,
                    isPaused = isPaused,
                    sound = sound,
                    onStageChange = { stage = it },
                    onScoreChange = { score = it },
                    onFinish = handleFinish
                )
                MiniGameType.FISHING -> FishingGame(
                    restartKey = restartKey,
                    isPaused = isPaused,
                    sound = sound,
                    onStageChange = { stage = it },
                    onScoreChange = { score = it },
                    onFinish = handleFinish
                )
            }
        }

        // Celebratory Reward / Victory Popup Card
        AnimatedVisibility(
            visible = summary != null,
            enter = fadeIn() + scaleIn(spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium)),
            exit = fadeOut() + scaleOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            val res = summary ?: return@AnimatedVisibility
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x9912032A))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(18.dp, RoundedCornerShape(30.dp), ambientColor = if (res.won) RoyalGold else HotPinkGlow)
                        .clip(RoundedCornerShape(30.dp))
                        .background(
                            Brush.verticalGradient(
                                if (res.won) listOf(Color(0xFF5D1F96), Color(0xFF280B54))
                                else listOf(Color(0xFF4B156E), Color(0xFF20073E))
                            )
                        )
                        .border(
                            2.5.dp,
                            Brush.horizontalGradient(listOf(RoyalGold, HotPinkGlow, SakuraPink)),
                            RoundedCornerShape(30.dp)
                        )
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    RoyalCrown3D(crownStyle = if (res.won) "gold" else "silver", modifier = Modifier.size(60.dp))
                    Text(
                        text = if (res.won) "آفرین قهرمان! 🎉" else "عالی تلاش کردی! ✨",
                        fontFamily = LalezarFontFamily,
                        fontSize = 30.sp,
                        color = GoldHighlight,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "امتیاز: ${res.score.toPersianDigits()}  •  مرحله ${res.stage.toPersianDigits()}",
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.White.copy(0.12f))
                            .border(1.dp, RoyalGold.copy(0.6f), RoundedCornerShape(20.dp))
                            .padding(vertical = 10.dp, horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        RewardChip(Icons.Filled.MonetizationOn, "+${res.coins.toPersianDigits()}", "سکه", RoyalGold)
                        RewardChip(Icons.Filled.Diamond, "+${res.diamonds.toPersianDigits()}", "الماس", DiamondCyan)
                        RewardChip(Icons.Filled.Star, "+${res.xp.toPersianDigits()}", "امتیاز", GoldHighlight)
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GlossyButton(
                            text = "ادامه",
                            icon = Icons.Filled.PlayArrow,
                            onClick = { summary = null },
                            colors = listOf(Color(0xFF66BB6A), Color(0xFF2E7D32)),
                            modifier = Modifier.weight(1f)
                        )
                        GlossyButton(
                            text = "دوباره",
                            icon = Icons.Filled.Refresh,
                            onClick = doRestart,
                            colors = listOf(HotPinkGlow, BerryPink),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RewardChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    label: String,
    color: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = label, tint = color, modifier = Modifier.size(22.dp))
        Text(value, color = Color.White, fontFamily = LalezarFontFamily, fontSize = 18.sp)
        Text(label, color = SakuraPink, style = MaterialTheme.typography.labelSmall)
    }
}
