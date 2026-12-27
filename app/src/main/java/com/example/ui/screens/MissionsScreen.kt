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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import com.example.data.MissionEntity
import com.example.data.UserProfileEntity
import com.example.ui.components.BackdropStyle
import com.example.ui.components.FantasyBackdrop
import com.example.ui.components.GlossyButton
import com.example.ui.components.TitleRibbonBanner
import com.example.ui.components.toPersianDigits
import com.example.ui.theme.BerryPink
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.HotPinkGlow
import com.example.ui.theme.MintSageDark
import com.example.ui.theme.NebulaDeep
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.WarmGold

@Composable
fun MissionsScreen(
    profile: UserProfileEntity?,
    missions: List<MissionEntity>,
    onBack: () -> Unit,
    onClaim: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedTab by remember { mutableStateOf("daily") }
    val filtered = remember(missions, selectedTab) {
        missions.filter { it.category == selectedTab }
    }
    val completedCount = missions.count { it.isClaimed }

    FantasyBackdrop(
        style = BackdropStyle.PASTEL_FANTASY,
        scrimColor = Color(0x32341059)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0xBB3B1466))
                        .testTag("missions_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(8.dp))
                TitleRibbonBanner(
                    title = "مأموریت‌های طلایی",
                    subtitle = "تکمیل شده: ${completedCount.toPersianDigits()} از ${missions.size.toPersianDigits()}",
                    isDarkNeon = false,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Streak Banner
            if (profile != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(8.dp, RoundedCornerShape(22.dp))
                        .clip(RoundedCornerShape(22.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xEE591D8A), Color(0xEEC44785))))
                        .border(1.5.dp, RoyalGold, RoundedCornerShape(22.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "رشته فعالیت: ${profile.dailyStreak.toPersianDigits()} روز متوالی 🔥",
                            color = GoldHighlight,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { if (missions.isEmpty()) 0f else completedCount.toFloat() / missions.size },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                            color = RoyalGold,
                            trackColor = Color.White.copy(0.28f)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = RoyalGold, modifier = Modifier.size(34.dp))
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf("daily" to "روزانه", "weekly" to "هفتگی").forEach { (key, label) ->
                    val active = selectedTab == key
                    FilterChip(
                        selected = active,
                        onClick = { selectedTab = key },
                        label = { Text(label, color = if (active) NebulaDeep else Color.White, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalGold,
                            containerColor = Color(0xCC4B1971)
                        ),
                        modifier = Modifier.height(48.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.id }) { mission ->
                    MissionCard(mission = mission, onClaim = { onClaim(mission.id) })
                }
            }
        }
    }
}

@Composable
private fun MissionCard(
    mission: MissionEntity,
    onClaim: () -> Unit
) {
    val readyToClaim = !mission.isClaimed && mission.currentCount >= mission.targetCount
    val progress = (mission.currentCount.toFloat() / mission.targetCount.coerceAtLeast(1)).coerceIn(0f, 1f)
    val icon = when (mission.iconKey) {
        "chat" -> Icons.Filled.ChatBubble
        "heart" -> Icons.Filled.Favorite
        "game" -> Icons.Filled.SportsEsports
        "trophy" -> Icons.Filled.EmojiEvents
        "shop" -> Icons.Filled.Storefront
        "group" -> Icons.Filled.Groups
        else -> Icons.Filled.CardGiftcard
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(22.dp), ambientColor = if (readyToClaim) RoyalGold else RoyalPurple)
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.horizontalGradient(
                    if (mission.isClaimed) listOf(Color(0xD8294A4B), Color(0xD81D3A3E))
                    else listOf(Color(0xEA4A1B70), Color(0xEA7A2C7C))
                )
            )
            .border(
                width = if (readyToClaim) 2.dp else 1.2.dp,
                color = if (readyToClaim) RoyalGold else Color.White.copy(0.55f),
                shape = RoundedCornerShape(22.dp)
            )
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(
                    if (mission.isClaimed) MintSageDark
                    else if (readyToClaim) RoyalGold
                    else HotPinkGlow.copy(0.5f)
                )
                .border(1.5.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (mission.isClaimed) Icons.Filled.CheckCircle else icon,
                contentDescription = null,
                tint = if (readyToClaim) NebulaDeep else Color.White,
                modifier = Modifier.size(24.dp)
            )
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(mission.title, color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(mission.description, color = Color.White.copy(0.86f), style = MaterialTheme.typography.labelSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.weight(1f).height(7.dp).clip(RoundedCornerShape(50)),
                    color = if (readyToClaim) RoyalGold else SkyBlue,
                    trackColor = Color.White.copy(0.24f)
                )
                Text(
                    "${mission.currentCount.toPersianDigits()}/${mission.targetCount.toPersianDigits()}",
                    color = GoldHighlight,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    Icon(Icons.Filled.MonetizationOn, contentDescription = null, tint = RoyalGold, modifier = Modifier.size(13.dp))
                    Text("+${mission.rewardCoins.toPersianDigits()}", color = GoldHighlight, style = MaterialTheme.typography.labelSmall)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    Icon(Icons.Filled.Diamond, contentDescription = null, tint = DiamondCyan, modifier = Modifier.size(13.dp))
                    Text("+${mission.rewardDiamonds.toPersianDigits()}", color = DiamondCyan, style = MaterialTheme.typography.labelSmall)
                }
            }
        }

        GlossyButton(
            text = when {
                mission.isClaimed -> "دریافت شد"
                readyToClaim -> "جایزه!"
                else -> "در حال انجام"
            },
            enabled = readyToClaim,
            onClick = onClaim,
            colors = if (readyToClaim) listOf(GoldHighlight, RoyalGold, WarmGold) else listOf(Color(0xFF6B5D7A), Color(0xFF493E56)),
            textColor = if (readyToClaim) NebulaDeep else Color.White,
            testTag = "claim_mission_${mission.id}"
        )
    }
}
