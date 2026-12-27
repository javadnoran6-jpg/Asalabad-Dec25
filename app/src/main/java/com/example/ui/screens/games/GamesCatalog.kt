package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.BackdropStyle
import com.example.ui.components.FantasyBackdrop
import com.example.ui.components.GlossyButton
import com.example.ui.components.RoyalCrown3D
import com.example.ui.components.toPersianDigits
import com.example.ui.theme.BerryPink
import com.example.ui.theme.DeepPlum
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.HotPinkGlow
import com.example.ui.theme.LalezarFontFamily
import com.example.ui.theme.NebulaDeep
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.SakuraPink
import com.example.util.SoundManager

enum class MiniGameType(
    val routeKey: String,
    val title: String,
    val rewardHint: String,
    val borderColor: Color,
    val emoji: String,
    val category: String,
    val guideText: String,
    val isNew: Boolean = false
) {
    // 7 Classic / Upgraded Games
    SNAKES_LADDERS("snakes", "مار و پله", "+۲۰۰ سکه", Color(0xFF8CFF66), "🎲", "کلاسیک", "تاس بینداز و به خانه ۲۵ برس. نردبان تو را بالا می‌برد و مار پایین می‌آورد!"),
    TIC_TAC_TOE("tictactoe", "دوز دونفره", "+۱۳۰ سکه", Color(0xFFFF80AB), "❌", "کلاسیک", "می‌توانی با دوستت روی یک گوشی (دونفره) یا با هوش مصنوعی بازی کنی. ۳ تا در یک ردیف = برد!"),
    WORD_GUESS("word_guess", "حدس کلمه", "+۱۶۰ سکه", RoyalGold, "💡", "فکری", "با کمک راهنما، حروف فارسی را انتخاب کن و کلمه مخفی را قبل از اتمام جان‌ها حدس بزن."),
    DOTS_BOXES("dots", "نقطه و خط", "+۱۸۰ سکه", NeonCyan, "✏️", "فکری", "روی خط‌های خاکستری بزن تا مربع‌ها را ببندی و امتیاز بگیری. بیشترین مربع برنده است!"),
    NUMBER_GUESS("number_guess", "حدس عدد", "+۱۲۰ سکه", Color(0xFFB366FF), "🔢", "فکری", "عدد مخفی بین ۱ تا ۵۰ را در ۶ شانس با راهنمای بزرگ‌تر / کوچک‌تر پیدا کن!"),
    MEMORY_PUZZLE("puzzle", "بازی جورچین", "+۱۷۰ سکه", Color(0xFF64FFDA), "🧩", "فکری", "روی کارت‌ها بزن و جفت‌های یکسان را پیدا کن تا کل صفحه پاک شود و جایزه بگیری!"),
    LUCKY_WHEEL("lucky_wheel", "گردونه شانس", "جوایز طلایی", Color(0xFFFFD740), "🎡", "شانس", "دکمه چرخش را بزن تا گردونه جادویی بچرخد و سکه، الماس، ستاره یا قلب هدیه بگیری!"),

    // 8 Brand-New Arcade Games
    CANDY_MATCH("candy_match", "جورچین آب‌نبات", "+۱۹۰ سکه", Color(0xFFFF5CA8), "🍬", "فکری", "دو آب‌نبات همسایه را انتخاب کن تا جابجا شوند و ۳ تا یا بیشتر هم‌شکل بسازند. با رسیدن به امتیاز هدف، مرحله بعدی باز می‌شود!", true),
    COLOR_BALLS("color_balls", "توپ‌های رنگی", "+۱۷۵ سکه", Color(0xFF40C4FF), "🔮", "اکشن", "روی گروه‌های ۲ تایی یا بیشتر از توپ‌های هم‌رنگ بزن تا بترکند و کمبو بگیری! قبل از تمام شدن زمان، امتیاز مرحله را بزن.", true),
    CASTLE_ESCAPE("castle_escape", "فرار از قلعه", "+۲۱۰ سکه", Color(0xFFEA80FC), "🏰", "اکشن", "با لمس صفحه یا دکمه پرش از روی کریستال‌ها و موانع بپر و ستاره‌ها را جمع کن. در مراحل بالاتر سرعت بیشتر می‌شود!", true),
    FRUIT_CATCHER("fruit_catcher", "میوه‌چین", "+۱۸۵ سکه", Color(0xFFAEEA00), "🍓", "اکشن", "سبد جادویی را با دکمه‌های چپ/راست یا لمس حرکت بده، میوه‌ها و ستاره‌ها را بگیر و از خارهای تیره دوری کن!", true),
    GOLDEN_MEMORY("golden_memory", "حافظه طلایی", "+۱۹۵ سکه", Color(0xFFFFC107), "✨", "فکری", "ترتیب روشن شدن نگین‌های رنگی را به خاطر بسپار و دقیقاً همان ترتیب را لمس کن. هر مرحله یک نگین اضافه می‌شود!", true),
    BRICK_BREAKER("brick_breaker", "آجرشکن", "+۲۱۵ سکه", Color(0xFFFF6E40), "🧱", "اکشن", "سکو را با کشیدن انگشت یا دکمه‌ها حرکت بده و توپ را نگه دار تا همه آجرهای رنگی مرحله بشکنند!", true),
    BLOCK_DROP("block_drop", "بلوک‌چین", "+۲۰۰ سکه", Color(0xFF7C4DFF), "🟪", "فکری", "ستون مناسب را لمس کن تا بلوک الماسی بیفتد و ردیف کامل را پاک کند. با هر ردیف کامل امتیاز مرحله می‌گیری!", true),
    FISHING("fishing", "ماهیگیری", "+۱۹۵ سکه", Color(0xFF18FFFF), "🎣", "اکشن", "قلاب طلایی را در لحظه مناسب رها کن تا ماهی‌های درخشان و مرواریدهای گرانبها را قبل از پایان زمان صید کنی!", true)
}

@Composable
fun ArcadeGameScaffold(
    game: MiniGameType,
    stage: Int,
    score: Int,
    isStarted: Boolean,
    isPaused: Boolean,
    soundEnabled: Boolean,
    onBack: () -> Unit,
    onToggleSound: () -> Unit,
    onTogglePause: () -> Unit,
    onStart: () -> Unit,
    onRestart: () -> Unit,
    scrollable: Boolean = true,
    content: @Composable () -> Unit
) {
    BackHandler(onBack = onBack)
    var showGuide by remember { mutableStateOf(false) }

    FantasyBackdrop(
        style = BackdropStyle.GAMES_NEBULA,
        scrimColor = Color(0x4512032A)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Unified top bar: Back, Title, Stage, Sound, Help, Pause, Restart
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.clip(CircleShape).background(Color.White.copy(0.16f)).testTag("minigame_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت", tint = Color.White)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${game.emoji} ${game.title}",
                        fontFamily = LalezarFontFamily,
                        fontSize = 21.sp,
                        color = Color.White,
                        maxLines = 1
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "مرحله ${stage.toPersianDigits()}",
                            color = GoldHighlight,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text("•", color = Color.White.copy(0.5f))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            Icon(Icons.Filled.Star, contentDescription = null, tint = RoyalGold, modifier = Modifier.size(12.dp))
                            Text(score.toPersianDigits(), color = Color.White, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    IconButton(onClick = onToggleSound) {
                        Icon(
                            imageVector = if (soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                            contentDescription = "صدا",
                            tint = GoldHighlight
                        )
                    }
                    IconButton(onClick = { showGuide = true }) {
                        Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = "راهنما", tint = Color.White)
                    }
                }
            }

            // Secondary control pill bar: Pause / Resume & Restart
            if (isStarted) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                ) {
                    GlossyButton(
                        text = if (isPaused) "ادامه" else "توقف",
                        icon = if (isPaused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                        onClick = onTogglePause,
                        colors = if (isPaused) listOf(Color(0xFF42A885), Color(0xFF1F6E6E)) else listOf(Color(0xFF7B1FA2), Color(0xFF4A148C)),
                        modifier = Modifier.weight(1f),
                        testTag = "game_pause_button"
                    )
                    GlossyButton(
                        text = "شروع مجدد",
                        icon = Icons.Filled.Refresh,
                        onClick = onRestart,
                        colors = listOf(GoldHighlight, RoyalGold),
                        textColor = NebulaDeep,
                        modifier = Modifier.weight(1f),
                        testTag = "game_restart_button"
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            val bodyMod = Modifier
                .weight(1f)
                .fillMaxWidth()
                .then(if (scrollable) Modifier.verticalScroll(rememberScrollState()) else Modifier)

            Box(modifier = bodyMod, contentAlignment = Alignment.TopCenter) {
                if (!isStarted) {
                    GameStartOverlay(game = game, onStart = onStart, onGuide = { showGuide = true })
                } else {
                    content()
                    androidx.compose.animation.AnimatedVisibility(
                        visible = isPaused,
                        enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.92f),
                        exit = fadeOut(tween(140)) + scaleOut(targetScale = 0.92f),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(26.dp))
                                .background(Color(0xDD1A0536)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                RoyalCrown3D(crownStyle = "gold", modifier = Modifier.size(56.dp))
                                Text("بازی متوقف شد", fontFamily = LalezarFontFamily, fontSize = 28.sp, color = GoldHighlight)
                                GlossyButton(
                                    text = "ادامه بازی",
                                    icon = Icons.Filled.PlayArrow,
                                    onClick = onTogglePause,
                                    colors = listOf(HotPinkGlow, BerryPink)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showGuide) {
        AlertDialog(
            onDismissRequest = { showGuide = false },
            containerColor = DeepPlum,
            titleContentColor = GoldHighlight,
            textContentColor = Color.White,
            title = { Text("راهنمای ${game.title} ${game.emoji}", style = MaterialTheme.typography.headlineMedium) },
            text = { Text(game.guideText, style = MaterialTheme.typography.bodyLarge) },
            confirmButton = {
                TextButton(onClick = { showGuide = false }) {
                    Text("متوجه شدم", color = GoldHighlight, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun GameStartOverlay(
    game: MiniGameType,
    onStart: () -> Unit,
    onGuide: () -> Unit
) {
    val pulse by rememberInfiniteTransition(label = "start_pulse").animateFloat(
        initialValue = 1f,
        targetValue = 1.045f,
        animationSpec = infiniteRepeatable(tween(850), RepeatMode.Reverse),
        label = "pulse_scale"
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 24.dp)
            .shadow(16.dp, RoundedCornerShape(30.dp), ambientColor = game.borderColor)
            .clip(RoundedCornerShape(30.dp))
            .background(Brush.verticalGradient(listOf(Color(0xEE3C126B), Color(0xEE1A0536))))
            .border(2.2.dp, game.borderColor, RoundedCornerShape(30.dp))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        RoyalCrown3D(crownStyle = "gold", modifier = Modifier.size(58.dp).scale(pulse))
        Text(game.emoji, fontSize = 56.sp)
        Text(game.title, fontFamily = LalezarFontFamily, fontSize = 32.sp, color = Color.White)
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(RoyalGold.copy(0.25f))
                .border(1.dp, RoyalGold, RoundedCornerShape(50))
                .padding(horizontal = 14.dp, vertical = 4.dp)
        ) {
            Text("جایزه: ${game.rewardHint}", color = GoldHighlight, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        }
        Text(game.guideText, color = Color.White.copy(0.92f), style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(6.dp))
        GlossyButton(
            text = "شروع بازی",
            icon = Icons.Filled.PlayArrow,
            onClick = onStart,
            colors = listOf(HotPinkGlow, BerryPink),
            modifier = Modifier.fillMaxWidth().scale(pulse),
            testTag = "game_start_button"
        )
        TextButton(onClick = onGuide) {
            Text("مشاهده دوباره راهنما", color = SakuraPink)
        }
    }
}

@Composable
fun ArcadePanelCard(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(12.dp, RoundedCornerShape(26.dp), ambientColor = HotPinkGlow)
            .clip(RoundedCornerShape(26.dp))
            .background(Brush.verticalGradient(listOf(Color(0xEE351063), Color(0xEE1A0536))))
            .border(1.8.dp, Brush.horizontalGradient(listOf(RoyalGold, HotPinkGlow, NeonCyan)), RoundedCornerShape(26.dp))
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        content()
    }
}
