package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ConversationEntity
import com.example.data.RoomMessageEntity
import com.example.data.UserProfileEntity
import com.example.ui.components.AvatarCircle
import com.example.ui.components.BackdropStyle
import com.example.ui.components.FantasyBackdrop
import com.example.ui.components.GlossyButton
import com.example.ui.components.RoyalCrown3D
import com.example.ui.components.TitleRibbonBanner
import com.example.ui.components.toPersianDigits
import com.example.ui.theme.AwayRed
import com.example.ui.theme.BerryPink
import com.example.ui.theme.DeepPlum
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.HeartCrimson
import com.example.ui.theme.HotPinkGlow
import com.example.ui.theme.MauveCard
import com.example.ui.theme.MintSage
import com.example.ui.theme.MintSageDark
import com.example.ui.theme.NebulaDeep
import com.example.ui.theme.OnlineGreen
import com.example.ui.theme.RoseCard
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SakuraPink
import com.example.ui.theme.SteelBlueCard
import com.example.ui.theme.VerifiedBlue

@Composable
fun PrivateChatListScreen(
    conversations: List<ConversationEntity>,
    onOpenConversation: (ConversationEntity) -> Unit,
    onToggleFavorite: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(conversations, query) {
        if (query.isBlank()) conversations
        else conversations.filter { it.peerName.contains(query, ignoreCase = true) || it.lastMessage.contains(query, ignoreCase = true) }
    }

    FantasyBackdrop(
        style = BackdropStyle.PASTEL_FANTASY,
        scrimColor = Color(0x14FFFFFF)
    ) {
        // Subtle heart doodle accents inspired by Screenshot 1
        Canvas(modifier = Modifier.fillMaxSize()) {
            val doodleColor = BerryPink.copy(alpha = 0.22f)
            listOf(
                Offset(size.width * 0.14f, size.height * 0.12f) to 18f,
                Offset(size.width * 0.86f, size.height * 0.18f) to 15f,
                Offset(size.width * 0.10f, size.height * 0.56f) to 20f,
                Offset(size.width * 0.90f, size.height * 0.72f) to 16f
            ).forEach { (center, r) ->
                val heart = Path().apply {
                    moveTo(center.x, center.y + r * 0.6f)
                    cubicTo(center.x - r * 1.2f, center.y - r * 0.1f, center.x - r * 0.6f, center.y - r * 1.1f, center.x, center.y - r * 0.35f)
                    cubicTo(center.x + r * 0.6f, center.y - r * 1.1f, center.x + r * 1.2f, center.y - r * 0.1f, center.x, center.y + r * 0.6f)
                    close()
                }
                drawPath(heart, color = doodleColor, style = Stroke(width = 3.5f))
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 14.dp)
        ) {
            Spacer(modifier = Modifier.height(14.dp))
            Box(modifier = Modifier.fillMaxWidth()) {
                TitleRibbonBanner(
                    title = "چت خصوصی",
                    subtitle = "با هم، خاص‌تر باشیم...",
                    isDarkNeon = false
                )
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = null,
                    tint = Color(0xCC5368A6),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 16.dp, top = 8.dp)
                        .size(26.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Search pill
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("جستجو در چت‌های خصوصی...", color = Color(0xCC3C165E)) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = DeepPlum) },
                singleLine = true,
                shape = RoundedCornerShape(50),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = DeepPlum,
                    unfocusedTextColor = DeepPlum,
                    focusedContainerColor = Color(0xD9FFFFFF),
                    unfocusedContainerColor = Color(0xC2FFFFFF),
                    focusedBorderColor = BerryPink,
                    unfocusedBorderColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("private_search_input")
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Glossy capsule conversation cards alternating colors (Screenshot 1!)
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                itemsIndexed(filtered, key = { _, c -> c.id }) { index, conv ->
                    PrivateConversationCapsuleCard(
                        conv = conv,
                        flipSide = index == 1,
                        onClick = { onOpenConversation(conv) },
                        onToggleFavorite = { onToggleFavorite(conv.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PrivateConversationCapsuleCard(
    conv: ConversationEntity,
    flipSide: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val (bgColors, borderColor, timeBg) = when (conv.cardStyle) {
        "mint" -> Triple(
            listOf(Color(0xE882C9B1), Color(0xE863B097)),
            Color(0xFFE0FFF3),
            MintSageDark.copy(alpha = 0.45f)
        )
        "sky" -> Triple(
            listOf(Color(0xEA6485C2), Color(0xEA4A6AA8)),
            Color(0xFFD5E6FF),
            Color(0x552B4478)
        )
        "mauve" -> Triple(
            listOf(Color(0xEBBE5C85), Color(0xEB9C426B)),
            Color(0xFFFFD3E6),
            Color(0x55712147)
        )
        else -> Triple(
            listOf(Color(0xECCB5B82), Color(0xECA74067)),
            Color(0xFFFFD3E6),
            Color(0x557A2143)
        )
    }

    val shape = RoundedCornerShape(32.dp)
    val startPad = if (flipSide) 0.dp else 10.dp
    val endPad = if (flipSide) 10.dp else 0.dp

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = startPad, end = endPad)
            .shadow(10.dp, shape, ambientColor = bgColors.first(), spotColor = RoyalPurple)
            .clip(shape)
            .background(Brush.horizontalGradient(bgColors))
            .border(1.8.dp, borderColor, shape)
            .testTag("dm_card_${conv.id}")
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Crown + Favorite heart button (48dp touch area)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .clickable { onToggleFavorite() }
                .padding(horizontal = 2.dp)
        ) {
            RoyalCrown3D(
                crownStyle = if (conv.crownLevel >= 3) "gold" else if (conv.crownLevel == 2) "sakura" else "silver",
                modifier = Modifier.size(22.dp)
            )
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (conv.isFavorited) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = "علاقه‌مندی",
                    tint = if (conv.isFavorited) Color(0xFFFFD6EA) else Color.White.copy(0.75f),
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        // Circular avatar with white ring
        AvatarCircle(
            avatarId = conv.peerAvatarId,
            size = 56.dp,
            frameKey = if (conv.isFavorited) "gold_ring" else "basic",
            isOnline = conv.isOnline
        )

        // Name, badge, last message
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = conv.peerName,
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (conv.isVerified) {
                    Icon(
                        imageVector = Icons.Filled.Verified,
                        contentDescription = "تأیید شده",
                        tint = Color(0xFF9CD4FF),
                        modifier = Modifier.size(16.dp)
                    )
                }
                if (conv.unreadCount > 0) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(HeartCrimson)
                            .border(1.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(conv.unreadCount.toPersianDigits(), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = conv.lastMessage,
                color = Color.White.copy(alpha = 0.94f),
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = "صمیمیت: ${conv.affinityHearts.toPersianDigits()} قلب",
                color = GoldHighlight,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1
            )
        }

        // Time pill with glowing online/away dot (exact Screenshot 1 motif!)
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(timeBg)
                .border(1.dp, Color.White.copy(0.6f), RoundedCornerShape(50))
                .padding(horizontal = 9.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(if (conv.isOnline) OnlineGreen else AwayRed)
                    .border(1.dp, Color.White, CircleShape)
            )
            Text(
                text = conv.lastTime,
                color = Color.White,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivateThreadScreen(
    profile: UserProfileEntity?,
    conversation: ConversationEntity?,
    messages: List<RoomMessageEntity>,
    onBack: () -> Unit,
    onSendMessage: (String, RoomMessageEntity?) -> Unit,
    onReact: (Int, String) -> Unit,
    onSendGift: (String, Int, Int) -> Unit
) {
    BackHandler(onBack = onBack)

    var draft by remember { mutableStateOf("") }
    var replyTarget by remember { mutableStateOf<RoomMessageEntity?>(null) }
    var activeReactionId by remember { mutableStateOf<Int?>(null) }
    var showGiftSheet by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    FantasyBackdrop(
        style = BackdropStyle.PASTEL_FANTASY,
        scrimColor = Color(0x38280D48)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .imePadding()
        ) {
            // Private thread header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .shadow(8.dp, RoundedCornerShape(50))
                    .clip(RoundedCornerShape(50))
                    .background(Brush.horizontalGradient(listOf(RoseCard, RoyalPurple)))
                    .border(1.5.dp, Color.White.copy(0.75f), RoundedCornerShape(50))
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("dm_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت", tint = Color.White)
                    }
                    AvatarCircle(
                        avatarId = conversation?.peerAvatarId ?: 0,
                        size = 44.dp,
                        frameKey = "gold_ring",
                        isOnline = conversation?.isOnline ?: true
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = conversation?.peerName ?: "",
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            if (conversation?.isVerified == true) {
                                Icon(Icons.Filled.Verified, contentDescription = null, tint = Color(0xFF9CD4FF), modifier = Modifier.size(15.dp))
                            }
                        }
                        Text(
                            text = if (conversation?.isOnline == true) "آنلاین • ${conversation.affinityHearts.toPersianDigits()} قلب صمیمیت" else "آخرین بازدید ${conversation?.lastTime ?: ""}",
                            color = GoldHighlight,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1
                        )
                    }
                }
                IconButton(
                    onClick = { showGiftSheet = true },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(RoyalGold.copy(0.3f))
                        .testTag("dm_gift_button")
                ) {
                    Icon(Icons.Filled.CardGiftcard, contentDescription = "ارسال هدیه", tint = GoldHighlight)
                }
            }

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
                    Text(
                        text = "پاسخ به ${replyTarget?.senderName}: ${replyTarget?.text}",
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { replyTarget = null }) {
                        Icon(Icons.Filled.Close, contentDescription = "لغو", tint = Color.White)
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text("پیام خصوصی بنویس...", color = Color.White.copy(0.75f)) },
                    singleLine = true,
                    shape = RoundedCornerShape(50),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedContainerColor = Color(0xCC3B1359),
                        unfocusedContainerColor = Color(0xCC3B1359),
                        focusedBorderColor = RoyalGold,
                        unfocusedBorderColor = Color.White.copy(0.65f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dm_input")
                )
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .shadow(8.dp, CircleShape)
                        .clip(CircleShape)
                        .background(Brush.verticalGradient(listOf(HotPinkGlow, BerryPink)))
                        .border(1.5.dp, Color.White.copy(0.85f), CircleShape)
                        .testTag("dm_send_button")
                        .clickable {
                            if (draft.isNotBlank()) {
                                onSendMessage(draft, replyTarget)
                                draft = ""
                                replyTarget = null
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "ارسال", tint = Color.White)
                }
            }
        }
    }

    if (showGiftSheet) {
        ModalBottomSheet(
            onDismissRequest = { showGiftSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = DeepPlum,
            contentColor = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("ارسال هدیه ویژه", style = MaterialTheme.typography.headlineMedium, color = GoldHighlight)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Filled.MonetizationOn, contentDescription = null, tint = RoyalGold, modifier = Modifier.size(18.dp))
                        Text((profile?.coins ?: 0).toPersianDigits(), color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
                listOf(
                    Triple("شاخه گل رز صورتی 🌹", 50, 10),
                    Triple("باکس قلب درخشان 💖", 120, 25),
                    Triple("تاج کوچک طلایی 👑", 250, 50),
                    Triple("ستاره کهکشانی ✨", 400, 85)
                ).forEach { (title, cost, boost) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color.White.copy(0.10f))
                            .border(1.dp, SakuraPink.copy(0.6f), RoundedCornerShape(18.dp))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(title, color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("+${boost.toPersianDigits()} قلب صمیمیت", color = SakuraPink, style = MaterialTheme.typography.labelSmall)
                        }
                        GlossyButton(
                            text = "${cost.toPersianDigits()} سکه",
                            onClick = {
                                onSendGift(title, cost, boost)
                                showGiftSheet = false
                            },
                            colors = listOf(GoldHighlight, RoyalGold),
                            textColor = NebulaDeep
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }
}
