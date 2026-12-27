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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.data.ChatGroupEntity
import com.example.data.RoomMessageEntity
import com.example.data.UserProfileEntity
import com.example.ui.components.AvatarCircle
import com.example.ui.components.BackdropStyle
import com.example.ui.components.FantasyBackdrop
import com.example.ui.components.formatPersianCompact
import com.example.ui.components.toPersianDigits
import com.example.ui.theme.BerryPink
import com.example.ui.theme.DeepPlum
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.HotPinkGlow
import com.example.ui.theme.NebulaDeep
import com.example.ui.theme.PlumGlass
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SakuraPink

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublicChatScreen(
    profile: UserProfileEntity?,
    currentRoom: ChatGroupEntity?,
    availableRooms: List<ChatGroupEntity>,
    messages: List<RoomMessageEntity>,
    showBackButton: Boolean = false,
    onBack: () -> Unit = {},
    onSelectRoom: (String) -> Unit,
    onOpenGroupsDirectory: () -> Unit,
    onSendMessage: (String, RoomMessageEntity?) -> Unit,
    onReact: (Int, String) -> Unit
) {
    var draft by remember { mutableStateOf("") }
    var replyTarget by remember { mutableStateOf<RoomMessageEntity?>(null) }
    var activeReactionId by remember { mutableStateOf<Int?>(null) }
    var showRulesSheet by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    FantasyBackdrop(
        style = BackdropStyle.SAKURA_CASTLE,
        scrimColor = Color(0x28340B46)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .then(
                    if (showBackButton) Modifier
                    else Modifier.windowInsetsPadding(WindowInsets.navigationBars).padding(bottom = 86.dp)
                )
                .imePadding()
        ) {
            // Top floating group header pill (directly echoing Screenshot 2!)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .shadow(10.dp, RoundedCornerShape(50), ambientColor = HotPinkGlow)
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xD8B9467E), Color(0xD89A3F7A), Color(0xD8C65B90))
                        )
                    )
                    .border(1.5.dp, Color.White.copy(alpha = 0.72f), RoundedCornerShape(50))
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (showBackButton) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("chat_back_button")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت", tint = Color.White)
                        }
                    }
                    AvatarCircle(
                        avatarId = currentRoom?.avatarId ?: 0,
                        size = 46.dp,
                        frameKey = "sakura_glow",
                        crownKey = "gold"
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = currentRoom?.name ?: "دنیای صورتی Pink world",
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${(currentRoom?.memberCount ?: 1709).formatPersianCompact()} عضو • ${(currentRoom?.starsScore ?: 9840).formatPersianCompact()} ستاره",
                            color = GoldHighlight,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1
                        )
                    }
                }

                IconButton(
                    onClick = { showRulesSheet = true },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.22f))
                        .testTag("chat_menu_button")
                ) {
                    Icon(Icons.Filled.Menu, contentDescription = "قوانین و اتاق‌ها", tint = Color.White)
                }
            }

            // Sleek dark plum rules banner pill (matching Screenshot 2!)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .shadow(6.dp, RoundedCornerShape(50))
                    .clip(RoundedCornerShape(50))
                    .background(Brush.horizontalGradient(listOf(Color(0xDA481B5E), PlumGlass, Color(0xDA481B5E))))
                    .border(1.2.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape(50))
                    .clickable { showRulesSheet = true }
                    .padding(horizontal = 16.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Star, contentDescription = null, tint = RoyalGold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "قوانین و اطلاعات گپ",
                    color = Color.White,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(Icons.Filled.Star, contentDescription = null, tint = RoyalGold, modifier = Modifier.size(16.dp))
            }

            // Chat message stream
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    FantasyMessageBubble(
                        message = msg,
                        equippedFrame = profile?.equippedFrameId ?: "sakura_glow",
                        equippedCrown = profile?.equippedCrownId ?: "gold",
                        isExpandedReactions = activeReactionId == msg.id,
                        onToggleReactions = {
                            activeReactionId = if (activeReactionId == msg.id) null else msg.id
                        },
                        onReact = { emoji -> onReact(msg.id, emoji) },
                        onReply = { replyTarget = msg }
                    )
                }
            }

            // Reply preview banner
            if (replyTarget != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xE6401563))
                        .border(1.dp, SakuraPink, RoundedCornerShape(16.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "در پاسخ به ${replyTarget?.senderName}",
                            color = GoldHighlight,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = replyTarget?.text ?: "",
                            color = Color.White,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = { replyTarget = null }) {
                        Icon(Icons.Filled.Close, contentDescription = "لغو پاسخ", tint = Color.White)
                    }
                }
            }

            // Message composer bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (showBackButton) Modifier.windowInsetsPadding(WindowInsets.navigationBars) else Modifier)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text("پیامت رو بنویس...", color = Color.White.copy(0.75f)) },
                    singleLine = true,
                    shape = RoundedCornerShape(50),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedContainerColor = Color(0xCC3B1359),
                        unfocusedContainerColor = Color(0xCC3B1359),
                        focusedBorderColor = RoyalGold,
                        unfocusedBorderColor = Color.White.copy(0.65f),
                        cursorColor = GoldHighlight
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("public_chat_input")
                )
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .shadow(8.dp, CircleShape, ambientColor = HotPinkGlow)
                        .clip(CircleShape)
                        .background(Brush.verticalGradient(listOf(HotPinkGlow, BerryPink, RoyalPurple)))
                        .border(1.5.dp, Color.White.copy(0.85f), CircleShape)
                        .testTag("public_chat_send_button")
                        .clickable {
                            if (draft.isNotBlank()) {
                                onSendMessage(draft, replyTarget)
                                draft = ""
                                replyTarget = null
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "ارسال پیام",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }

    if (showRulesSheet) {
        ModalBottomSheet(
            onDismissRequest = { showRulesSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = DeepPlum,
            contentColor = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = currentRoom?.name ?: "اطلاعات اتاق",
                    style = MaterialTheme.typography.headlineMedium,
                    color = GoldHighlight
                )
                Text(
                    text = currentRoom?.rulesText ?: "",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(0.92f)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "اتاق‌های عمومی عسل‌آباد:",
                    style = MaterialTheme.typography.titleMedium,
                    color = SakuraPink
                )
                availableRooms.forEach { room ->
                    val isCurrent = room.id == currentRoom?.id
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(if (isCurrent) BerryPink.copy(0.55f) else Color.White.copy(0.10f))
                            .border(1.dp, if (isCurrent) RoyalGold else Color.White.copy(0.3f), RoundedCornerShape(18.dp))
                            .clickable {
                                onSelectRoom(room.id)
                                showRulesSheet = false
                            }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AvatarCircle(avatarId = room.avatarId, size = 40.dp, frameKey = if (isCurrent) "gold_ring" else "basic")
                        Column(modifier = Modifier.weight(1f)) {
                            Text(room.name, color = Color.White, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                            Text("${room.memberCount.toPersianDigits()} عضو • ${room.subtitle}", color = Color.White.copy(0.8f), style = MaterialTheme.typography.labelSmall, maxLines = 1)
                        }
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(50))
                        .background(Brush.horizontalGradient(listOf(RoyalPurple, BerryPink)))
                        .clickable {
                            showRulesSheet = false
                            onOpenGroupsDirectory()
                        }
                        .padding(vertical = 14.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Groups, contentDescription = null, tint = GoldHighlight)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("مشاهده همه گروه‌ها و ساخت گروه جدید", color = Color.White, style = MaterialTheme.typography.labelLarge)
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
