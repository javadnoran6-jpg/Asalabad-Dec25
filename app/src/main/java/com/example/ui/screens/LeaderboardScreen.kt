package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Verified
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LeaderboardEntryEntity
import com.example.ui.components.AvatarCircle
import com.example.ui.components.BackdropStyle
import com.example.ui.components.FantasyBackdrop
import com.example.ui.components.LaurelRankMedallion
import com.example.ui.components.RoyalCrown3D
import com.example.ui.components.formatPersianCompact
import com.example.ui.theme.BerryPink
import com.example.ui.theme.DeepPlum
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.HotPinkGlow
import com.example.ui.theme.LalezarFontFamily
import com.example.ui.theme.NebulaDeep
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalPurple

@Composable
fun LeaderboardScreen(
    entries: List<LeaderboardEntryEntity>,
    currentUserCustomPhotoUri: String? = null,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var sortMode by remember { mutableStateOf("xp") }
    val sorted = remember(entries, sortMode) {
        when (sortMode) {
            "coins" -> entries.sortedByDescending { it.coinsScore }
            "diamonds" -> entries.sortedByDescending { it.diamondsScore }
            else -> entries.sortedByDescending { it.xpScore }
        }
    }

    fun scoreValue(e: LeaderboardEntryEntity): Int = when (sortMode) {
        "coins" -> e.coinsScore
        "diamonds" -> e.diamondsScore
        else -> e.xpScore
    }

    // Inspired by "برترین بازیکنان عسل‌آباد" pastel sky-blue & cotton-pink reference screenshot
    FantasyBackdrop(
        style = BackdropStyle.PASTEL_FANTASY,
        scrimColor = Color(0x22FFFFFF)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 14.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(DeepPlum.copy(0.75f))
                        .testTag("leaderboard_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        RoyalCrown3D(crownStyle = "gold", modifier = Modifier.size(30.dp))
                        Text(
                            text = "برترین بازیکنان عسل‌آباد",
                            fontFamily = LalezarFontFamily,
                            fontSize = 23.sp,
                            color = DeepPlum,
                            maxLines = 1
                        )
                    }
                    Text(
                        text = "تاثیرگذارترین قهرمانان و تاجداران ماه",
                        color = RoyalPurple,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
            ) {
                listOf("xp" to "جام / امتیاز", "coins" to "سکه", "diamonds" to "الماس").forEach { (key, label) ->
                    val active = sortMode == key
                    FilterChip(
                        selected = active,
                        onClick = { sortMode = key },
                        label = {
                            Text(
                                text = label,
                                color = if (active) Color.White else DeepPlum,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BerryPink,
                            containerColor = Color.White.copy(0.78f)
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = active,
                            borderColor = RoyalPurple.copy(0.35f),
                            selectedBorderColor = GoldHighlight
                        ),
                        modifier = Modifier.height(48.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(sorted, key = { _, e -> e.id }) { idx, entry ->
                    val rank = idx + 1
                    PastelPlayerRankBar(
                        rank = rank,
                        entry = entry,
                        score = scoreValue(entry),
                        sortMode = sortMode,
                        customPhotoUri = if (entry.isCurrentUser) currentUserCustomPhotoUri else null
                    )
                }

                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "سازنده: پریا چشم رنگی",
                            color = DeepPlum,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PastelPlayerRankBar(
    rank: Int,
    entry: LeaderboardEntryEntity,
    score: Int,
    sortMode: String,
    customPhotoUri: String?
) {
    // 8 distinct glossy pastel gradients matching reference screenshot (#1 cream gold .. #8 ocean pastel)
    val barColors = when (rank) {
        1 -> listOf(Color(0xFFFFF4C2), Color(0xFFFFDE82))
        2 -> listOf(Color(0xFFDCE6FF), Color(0xFFB4C8FA))
        3 -> listOf(Color(0xFFFFDCE9), Color(0xFFFBB1CE))
        4 -> listOf(Color(0xFFD0F0FF), Color(0xFF9ADDFB))
        5 -> listOf(Color(0xFFFFE5CC), Color(0xFFFFC599))
        6 -> listOf(Color(0xFFD3F8E9), Color(0xFF9BE7CA))
        7 -> listOf(Color(0xFFEBDCFF), Color(0xFFCBB0FA))
        else -> listOf(Color(0xFFD4F1F4), Color(0xFFA1D8E2))
    }

    val borderColor = when {
        entry.isCurrentUser -> HotPinkGlow
        rank == 1 -> RoyalGold
        else -> Color.White.copy(alpha = 0.92f)
    }

    val crownStyle = when (rank) {
        1 -> "gold"
        2 -> "silver"
        3 -> "bronze"
        4 -> "diamond"
        5 -> "sakura"
        else -> "royal"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(if (rank <= 3 || entry.isCurrentUser) 10.dp else 5.dp, RoundedCornerShape(50))
            .clip(RoundedCornerShape(50))
            .background(Brush.horizontalGradient(barColors))
            .border(
                width = if (entry.isCurrentUser || rank == 1) 2.2.dp else 1.5.dp,
                color = borderColor,
                shape = RoundedCornerShape(50)
            )
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Ornate Laurel Wreath Rank Medallion
        LaurelRankMedallion(rank = rank, size = 48.dp)

        // Circular user avatar with optional custom photo
        AvatarCircle(
            avatarId = entry.avatarId,
            size = 46.dp,
            frameKey = if (rank == 1) "gold_ring" else entry.frameKey,
            isVerified = entry.isVerified,
            customPhotoUri = customPhotoUri
        )

        // Name + colored 3D mini crown + role
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                RoyalCrown3D(crownStyle = crownStyle, modifier = Modifier.size(18.dp))
                Text(
                    text = entry.displayName,
                    color = NebulaDeep,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (entry.isVerified) {
                    Icon(Icons.Filled.Verified, contentDescription = null, tint = Color(0xFF1E88E5), modifier = Modifier.size(15.dp))
                }
            }
            Text(
                text = if (entry.isCurrentUser) "رتبه فعلی شما ✨" else entry.role,
                color = DeepPlum.copy(alpha = 0.8f),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }

        // Trophy / Score pill
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(Color.White.copy(0.75f))
                .border(1.dp, DeepPlum.copy(0.22f), RoundedCornerShape(50))
                .padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = when (sortMode) {
                    "coins" -> Icons.Filled.MonetizationOn
                    "diamonds" -> Icons.Filled.Diamond
                    else -> Icons.Filled.EmojiEvents
                },
                contentDescription = null,
                tint = when (sortMode) {
                    "diamonds" -> Color(0xFF00ACC1)
                    else -> Color(0xFFD98200)
                },
                modifier = Modifier.size(16.dp)
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = score.formatPersianCompact(),
                    color = NebulaDeep,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = when (sortMode) {
                        "coins" -> "سکه"
                        "diamonds" -> "الماس"
                        else -> "جام"
                    },
                    color = DeepPlum.copy(0.7f),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
