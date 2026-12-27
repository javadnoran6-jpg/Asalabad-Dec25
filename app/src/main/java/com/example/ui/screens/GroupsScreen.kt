package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ChatGroupEntity
import com.example.ui.components.AvatarCircle
import com.example.ui.components.BackdropStyle
import com.example.ui.components.FantasyBackdrop
import com.example.ui.components.GlossyButton
import com.example.ui.components.LaurelRankMedallion
import com.example.ui.components.TitleRibbonBanner
import com.example.ui.components.formatPersianCompact
import com.example.ui.theme.BerryPink
import com.example.ui.theme.DeepPlum
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.HotPinkGlow
import com.example.ui.theme.MintSageDark
import com.example.ui.theme.NebulaDeep
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SakuraPink
import com.example.ui.theme.SkyBlue

@Composable
fun GroupsScreen(
    groups: List<ChatGroupEntity>,
    onBack: () -> Unit,
    onToggleJoin: (String) -> Unit,
    onOpenGroupChat: (String) -> Unit,
    onCreateGroup: (String, String, String, String) -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedCategory by remember { mutableStateOf("همه") }
    var showCreateDialog by remember { mutableStateOf(false) }
    val categories = remember { listOf("همه", "دوستانه", "بازی", "هنری", "ویژه") }

    val filtered = remember(groups, selectedCategory) {
        val base = if (selectedCategory == "همه") groups else groups.filter { it.category == selectedCategory }
        base.sortedByDescending { it.starsScore }
    }

    FantasyBackdrop(
        style = BackdropStyle.PASTEL_FANTASY,
        scrimColor = Color(0x2E2E0C54)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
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
                            .testTag("groups_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت", tint = Color.White)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    TitleRibbonBanner(
                        title = "برترین گروه‌های ماه",
                        subtitle = "با هم بهتر، قوی‌تر 👑",
                        isDarkNeon = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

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
                                    cat,
                                    color = if (active) NebulaDeep else Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalGold,
                                containerColor = Color(0xCC3B1466)
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = active,
                                borderColor = Color.White.copy(0.45f),
                                selectedBorderColor = Color.White
                            ),
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 110.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    itemsIndexed(filtered, key = { _, g -> g.id }) { idx, group ->
                        RainbowGroupRankCard(
                            rank = idx + 1,
                            group = group,
                            onOpenChat = { onOpenGroupChat(group.id) },
                            onToggleJoin = { onToggleJoin(group.id) }
                        )
                    }

                    // Bottom motto & creator credit matching reference
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp, bottom = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(Brush.horizontalGradient(listOf(BerryPink, RoyalPurple)))
                                    .border(1.2.dp, GoldHighlight, RoundedCornerShape(50))
                                    .padding(horizontal = 20.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "💖 با هم بهتر، قوی‌تر 💖",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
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

            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = HotPinkGlow,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(start = 18.dp, bottom = 18.dp)
                    .border(2.dp, GoldHighlight, CircleShape)
                    .testTag("create_group_fab")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "ساخت گروه جدید", modifier = Modifier.size(28.dp))
            }
        }
    }

    if (showCreateDialog) {
        var name by remember { mutableStateOf("") }
        var subtitle by remember { mutableStateOf("") }
        var cat by remember { mutableStateOf("دوستانه") }
        var theme by remember { mutableStateOf("pink") }

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            containerColor = DeepPlum,
            titleContentColor = GoldHighlight,
            textContentColor = Color.White,
            title = { Text("ساخت گروه تازه 🌸", style = MaterialTheme.typography.headlineMedium) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("نام گروه", color = SakuraPink) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = RoyalGold,
                            unfocusedBorderColor = Color.White.copy(0.5f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("new_group_name_input")
                    )
                    OutlinedTextField(
                        value = subtitle,
                        onValueChange = { subtitle = it },
                        label = { Text("توضیح کوتاه", color = SakuraPink) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = RoyalGold,
                            unfocusedBorderColor = Color.White.copy(0.5f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("دسته‌بندی:", style = MaterialTheme.typography.labelLarge, color = GoldHighlight)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("دوستانه", "بازی", "هنری").forEach { c ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(if (cat == c) HotPinkGlow else Color.White.copy(0.15f))
                                    .clickable { cat = c }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(c, color = Color.White, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Text("رنگ تم گروه:", style = MaterialTheme.typography.labelLarge, color = GoldHighlight)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf("pink" to HotPinkGlow, "sky" to SkyBlue, "purple" to RoyalPurple, "mint" to MintSageDark).forEach { (key, col) ->
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(col)
                                    .border(if (theme == key) 3.dp else 1.dp, if (theme == key) GoldHighlight else Color.White, CircleShape)
                                    .clickable { theme = key }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                GlossyButton(
                    text = "ساخت گروه",
                    onClick = {
                        if (name.isNotBlank()) {
                            onCreateGroup(name, subtitle, cat, theme)
                            showCreateDialog = false
                        }
                    },
                    colors = listOf(GoldHighlight, RoyalGold),
                    textColor = NebulaDeep,
                    testTag = "confirm_create_group_button"
                )
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) {
                    Text("انصراف", color = SakuraPink)
                }
            }
        )
    }
}

@Composable
private fun RainbowGroupRankCard(
    rank: Int,
    group: ChatGroupEntity,
    onOpenChat: () -> Unit,
    onToggleJoin: () -> Unit
) {
    // 8 distinct rainbow-tinted horizontal group rank pill cards matching reference screenshot!
    val colors = when (rank) {
        1 -> listOf(Color(0xEEB71C4A), Color(0xEED4A017)) // crimson-gold
        2 -> listOf(Color(0xEE355C7D), Color(0xEE4A7B9D)) // ocean slate
        3 -> listOf(Color(0xEE9C1F78), Color(0xEEC94B9A)) // royal magenta
        4 -> listOf(Color(0xEE0D7377), Color(0xEE14919B)) // emerald teal
        5 -> listOf(Color(0xEE7D7A22), Color(0xEEB39B2B)) // olive gold
        6 -> listOf(Color(0xEE005C73), Color(0xEE028090)) // deep cyan
        7 -> listOf(Color(0xEEB8406E), Color(0xEED96C94)) // rose pink
        else -> listOf(Color(0xEE2C6E63), Color(0xEE4A9B8E)) // mint sage
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(26.dp), ambientColor = colors.first())
            .clip(RoundedCornerShape(26.dp))
            .background(Brush.horizontalGradient(colors))
            .border(
                width = if (rank == 1) 2.2.dp else 1.4.dp,
                color = if (rank == 1) RoyalGold else Color.White.copy(0.68f),
                shape = RoundedCornerShape(26.dp)
            )
            .clickable(onClick = onOpenChat)
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Crowned laurel rank medallion 1..8
        LaurelRankMedallion(rank = rank, size = 46.dp)

        AvatarCircle(
            avatarId = group.avatarId,
            size = 46.dp,
            frameKey = if (rank == 1) "gold_ring" else "basic"
        )

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = group.name,
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Filled.Groups, contentDescription = null, tint = Color(0xFFCDEEFF), modifier = Modifier.size(13.dp))
                Text(
                    text = "${group.memberCount.formatPersianCompact()} عضو • ${group.category}",
                    color = Color.White.copy(0.9f),
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Dark star score pill ("امتیاز") matching reference screenshot
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.Black.copy(0.45f))
                        .border(0.8.dp, RoyalGold.copy(0.7f), RoundedCornerShape(50))
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(Icons.Filled.Star, contentDescription = null, tint = RoyalGold, modifier = Modifier.size(12.dp))
                    Text(
                        text = "امتیاز ${group.starsScore.formatPersianCompact()}",
                        color = GoldHighlight,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        GlossyButton(
            text = if (group.isJoined) "عضو ✓" else "عضویت",
            onClick = onToggleJoin,
            colors = if (group.isJoined) listOf(Color(0xFF42A885), MintSageDark) else listOf(HotPinkGlow, BerryPink),
            testTag = "join_group_${group.id}"
        )
    }
}
