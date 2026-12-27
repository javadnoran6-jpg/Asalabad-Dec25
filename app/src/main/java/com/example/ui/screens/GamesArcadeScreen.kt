package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameRecordEntity
import com.example.data.UserProfileEntity
import com.example.ui.components.BackdropStyle
import com.example.ui.components.FantasyBackdrop
import com.example.ui.components.ResourceStatusBar
import com.example.ui.components.RoyalCrown3D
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

@Composable
fun GamesArcadeScreen(
    profile: UserProfileEntity?,
    gameRecords: List<GameRecordEntity>,
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onLaunchGame: (MiniGameType) -> Unit
) {
    val user = profile ?: return
    val categories = remember { listOf("همه", "جدید", "کلاسیک", "فکری", "اکشن", "شانس") }
    var selectedCategory by remember { mutableStateOf("همه") }

    val recordsByKey = remember(gameRecords) {
        gameRecords.associateBy { it.gameKey }
    }

    val displayedGames = remember(selectedCategory) {
        when (selectedCategory) {
            "همه" -> MiniGameType.entries
            "جدید" -> MiniGameType.entries.filter { it.isNew }
            else -> MiniGameType.entries.filter { it.category == selectedCategory }
        }
    }

    FantasyBackdrop(
        style = BackdropStyle.GAMES_NEBULA,
        scrimColor = Color(0x3812032A)
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 112.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Glowing crowned header
            item(span = { GridItemSpan(2) }) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onToggleSound,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.White.copy(0.14f))
                                .border(1.dp, GoldHighlight.copy(0.6f), CircleShape)
                                .testTag("arcade_sound_toggle")
                        ) {
                            Icon(
                                imageVector = if (soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                                contentDescription = if (soundEnabled) "قطع صدا" else "پخش صدا",
                                tint = GoldHighlight
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            RoyalCrown3D(crownStyle = "gold", modifier = Modifier.size(34.dp))
                            Text(
                                text = "تالار بازی عسل‌آباد",
                                fontFamily = LalezarFontFamily,
                                fontSize = 27.sp,
                                color = Color.White
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color(0xDD4B1478))
                                .border(1.dp, RoyalGold, RoundedCornerShape(50))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = RoyalGold, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "${user.gamesWon.toPersianDigits()} برد",
                                    color = GoldHighlight,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    ResourceStatusBar(
                        coins = user.coins,
                        diamonds = user.diamonds,
                        hearts = user.hearts,
                        stars = user.stars
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Stats ribbon
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Brush.horizontalGradient(listOf(Color(0xCC56147E), Color(0xCC2C0B57))))
                            .border(1.dp, NeonCyan.copy(0.6f), RoundedCornerShape(18.dp))
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🎮 ${MiniGameType.entries.size.toPersianDigits()} بازی واقعی و مرحله‌ای",
                            color = Color.White,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${user.gamesPlayed.toPersianDigits()} دست بازی شده",
                            color = GoldHighlight,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Featured spotlight game card
                    val featured = remember { MiniGameType.BRICK_BREAKER }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(12.dp, RoundedCornerShape(24.dp), ambientColor = HotPinkGlow)
                            .clip(RoundedCornerShape(24.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xEE6B1B9A), Color(0xEEC2185B), Color(0xEE311B92))
                                )
                            )
                            .border(1.8.dp, Brush.horizontalGradient(listOf(GoldHighlight, Color.White, NeonCyan)), RoundedCornerShape(24.dp))
                            .clickable { onLaunchGame(featured) }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("پیشنهاد ویژه • گرافیک ارتقایافته ✨", color = GoldHighlight, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            Text("${featured.emoji} ${featured.title}", fontFamily = LalezarFontFamily, fontSize = 24.sp, color = Color.White)
                            Text("۳ جان، کمبو، افکت ذرات و مراحل طلایی!", color = Color.White.copy(0.9f), style = MaterialTheme.typography.labelSmall)
                        }
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(Brush.verticalGradient(listOf(GoldHighlight, RoyalGold)))
                                .border(2.dp, Color.White, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = "شروع سریع", tint = NebulaDeep, modifier = Modifier.size(30.dp))
                        }
                    }
                }
            }

            // Category chips
            item(span = { GridItemSpan(2) }) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(categories) { cat ->
                        val active = selectedCategory == cat
                        FilterChip(
                            selected = active,
                            onClick = { selectedCategory = cat },
                            label = {
                                Text(
                                    text = if (cat == "جدید") "✨ جدید (۸)" else cat,
                                    color = if (active) NebulaDeep else Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalGold,
                                containerColor = Color(0xBB3B1466)
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = active,
                                borderColor = if (cat == "جدید") HotPinkGlow else Color.White.copy(0.45f),
                                selectedBorderColor = Color.White
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("arcade_filter_$cat")
                        )
                    }
                }
            }

            // All 15 Arcade Game Cards
            items(displayedGames, key = { it.routeKey }) { game ->
                val record = recordsByKey[game.routeKey]
                ArcadeGameCard(
                    game = game,
                    record = record,
                    onClick = { onLaunchGame(game) }
                )
            }

            // Bottom motto & creator credit
            item(span = { GridItemSpan(2) }) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Brush.horizontalGradient(listOf(BerryPink.copy(0.85f), RoyalPurple.copy(0.85f))))
                            .border(1.dp, GoldHighlight.copy(0.75f), RoundedCornerShape(50))
                            .padding(horizontal = 18.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "⭐ بازی کن، بخند، کنار هم باشیم ⭐",
                            color = Color.White,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "سازنده: پریا چشم رنگی",
                        color = SakuraPink,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun ArcadeGameCard(
    game: MiniGameType,
    record: GameRecordEntity?,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(166.dp)
            .shadow(10.dp, shape, ambientColor = game.borderColor, spotColor = game.borderColor)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xEE3E1372),
                        Color(0xEE210847),
                        Color(0xEE13032B)
                    )
                )
            )
            .border(
                width = 2.dp,
                brush = Brush.verticalGradient(listOf(game.borderColor, Color.White.copy(0.65f), game.borderColor)),
                shape = shape
            )
            .clickable(onClick = onClick)
            .testTag("game_card_${game.routeKey}")
    ) {
        // Soft top glow aura
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(64.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(game.borderColor.copy(alpha = 0.28f), Color.Transparent)
                    )
                )
        )

        // Category badge + NEW ribbon
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color.Black.copy(0.45f))
                    .border(0.8.dp, Color.White.copy(0.35f), RoundedCornerShape(50))
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            ) {
                Text(game.category, color = Color.White.copy(0.92f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }

            if (game.isNew) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Brush.horizontalGradient(listOf(HotPinkGlow, BerryPink)))
                        .border(1.dp, GoldHighlight, RoundedCornerShape(50))
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text("جدید", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 26.dp, start = 8.dp, end = 8.dp, bottom = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Glowing emoji medallion
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(game.borderColor.copy(alpha = 0.55f), Color(0xCC280A52))
                        )
                    )
                    .border(1.8.dp, game.borderColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(game.emoji, fontSize = 28.sp)
            }

            // Star-flanked title pill (matching reference screenshot!)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xDD1A0538))
                    .border(1.dp, game.borderColor.copy(0.85f), RoundedCornerShape(50))
                    .padding(horizontal = 6.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Filled.Star, contentDescription = null, tint = GoldHighlight, modifier = Modifier.size(11.dp))
                Spacer(Modifier.width(3.dp))
                Text(
                    text = game.title,
                    fontFamily = LalezarFontFamily,
                    fontSize = 14.sp,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.width(3.dp))
                Icon(Icons.Filled.Star, contentDescription = null, tint = GoldHighlight, modifier = Modifier.size(11.dp))
            }

            // Saved best record or reward hint + Play cue
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val subLabel = if (record != null && record.playsCount > 0) {
                    "بهترین: ${record.bestScore.toPersianDigits()} • م${record.highestStage.toPersianDigits()}"
                } else {
                    game.rewardHint
                }
                Text(
                    text = subLabel,
                    color = GoldHighlight,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(game.borderColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = "شروع ${game.title}", tint = NebulaDeep, modifier = Modifier.size(15.dp))
                }
            }
        }
    }
}
