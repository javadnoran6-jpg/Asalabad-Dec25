package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.RoomMessageEntity
import com.example.ui.components.AvatarCircle
import com.example.ui.components.RoyalCrown3D
import com.example.ui.components.toPersianDigits
import com.example.ui.theme.BerryPink
import com.example.ui.theme.BubblePink
import com.example.ui.theme.BubblePinkSoft
import com.example.ui.theme.BubblePurple
import com.example.ui.theme.CeruleanBubble
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.HotPinkGlow
import com.example.ui.theme.MintSage
import com.example.ui.theme.MintSageDark
import com.example.ui.theme.NebulaDeep
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.VerifiedBlue
import com.example.ui.theme.WarmGold

fun bubbleGradient(style: String): Pair<List<Color>, Color> {
    return when (style) {
        "sky" -> listOf(Color(0xDA5F8CE0), Color(0xDA4C72C4)) to Color(0xFFD6EAFF)
        "purple" -> listOf(Color(0xDD7D3FA3), Color(0xDD57247A)) to Color(0xFFE7C7FF)
        "gold" -> listOf(Color(0xE8F3B52A), Color(0xE8C97316)) to GoldHighlight
        "mint" -> listOf(Color(0xDC6EC0A5), Color(0xDC488C76)) to Color(0xFFD8FFF0)
        else -> listOf(Color(0xDCBE528B), Color(0xDC9B356C)) to Color(0xFFFFCEE5)
    }
}

@Composable
fun FantasyMessageBubble(
    message: RoomMessageEntity,
    equippedFrame: String,
    equippedCrown: String,
    isExpandedReactions: Boolean,
    onToggleReactions: () -> Unit,
    onReact: (String) -> Unit,
    onReply: () -> Unit
) {
    val (colors, borderTint) = bubbleGradient(message.bubbleStyle)
    val bubbleShape = if (message.isMine) {
        RoundedCornerShape(topStart = 20.dp, topEnd = 6.dp, bottomStart = 20.dp, bottomEnd = 20.dp)
    } else {
        RoundedCornerShape(topStart = 6.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 20.dp)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (message.isMine) Alignment.Start else Alignment.End
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = if (message.isMine) Arrangement.Start else Arrangement.End,
            verticalAlignment = Alignment.Bottom
        ) {
            if (message.isMine) {
                AvatarCircle(
                    avatarId = message.senderAvatarId,
                    size = 42.dp,
                    frameKey = equippedFrame,
                    crownKey = equippedCrown,
                    isVerified = true,
                    showHeartCorner = true
                )
                Spacer(modifier = Modifier.width(8.dp))
            }

            Column(
                horizontalAlignment = if (message.isMine) Alignment.Start else Alignment.End,
                modifier = Modifier.widthIn(max = 278.dp)
            ) {
                Box(
                    modifier = Modifier
                        .shadow(6.dp, bubbleShape, ambientColor = colors.first(), spotColor = NebulaDeep)
                        .clip(bubbleShape)
                        .background(Brush.verticalGradient(colors))
                        .border(1.3.dp, borderTint.copy(alpha = 0.85f), bubbleShape)
                        .clickable { onToggleReactions() }
                        .padding(horizontal = 12.dp, vertical = 9.dp)
                ) {
                    Column {
                        // Header row: Name + Verified + Role badge
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = message.senderName,
                                color = if (message.bubbleStyle == "gold") NebulaDeep else Color.White,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (message.isVerified) {
                                Icon(
                                    imageVector = Icons.Filled.Verified,
                                    contentDescription = "تأیید شده",
                                    tint = if (message.bubbleStyle == "gold") RoyalPurple else Color(0xFF81D4FA),
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            if (message.senderRole.isNotBlank()) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(Color.White.copy(alpha = 0.22f))
                                        .padding(horizontal = 6.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = message.senderRole,
                                        color = if (message.bubbleStyle == "gold") NebulaDeep else GoldHighlight,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            }
                            if (message.isMine && equippedCrown != "none") {
                                RoyalCrown3D(crownStyle = equippedCrown, modifier = Modifier.size(16.dp))
                            }
                        }

                        // Inline quoted reply box (echoing Screenshot 2!)
                        if (!message.replyToText.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(5.dp))
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.White.copy(alpha = 0.16f))
                                    .border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = message.replyToSender ?: "",
                                    color = GoldHighlight,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                                Text(
                                    text = message.replyToText,
                                    color = Color.White.copy(0.92f),
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        // Message text / gift layout
                        if (message.isGift) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CardGiftcard,
                                    contentDescription = "هدیه",
                                    tint = NebulaDeep,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = message.text,
                                    color = NebulaDeep,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        } else {
                            Text(
                                text = message.text,
                                color = if (message.bubbleStyle == "gold") NebulaDeep else Color.White,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        // Timestamp + reaction pills row
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = message.timestampText,
                                color = if (message.bubbleStyle == "gold") NebulaDeep.copy(0.75f) else Color.White.copy(0.78f),
                                fontSize = 10.sp
                            )
                            if (message.reactionEmoji != null) {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(Color.White.copy(0.26f))
                                        .padding(horizontal = 6.dp, vertical = 1.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(message.reactionEmoji, fontSize = 11.sp)
                                    if (message.heartCount > 0) {
                                        Text(
                                            message.heartCount.toPersianDigits(),
                                            color = Color.White,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            } else if (message.heartCount > 0) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Icon(Icons.Filled.Favorite, contentDescription = null, tint = HotPinkGlow, modifier = Modifier.size(12.dp))
                                    Text(message.heartCount.toPersianDigits(), color = Color.White, fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }

                // Quick reaction + reply popup bar
                if (isExpandedReactions) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier
                            .shadow(6.dp, RoundedCornerShape(50))
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xEE35105B))
                            .border(1.dp, Color.White.copy(0.6f), RoundedCornerShape(50))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf("❤️", "⭐", "😂", "👑", "👏").forEach { emoji ->
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        onReact(emoji)
                                        onToggleReactions()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(emoji, fontSize = 17.sp)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(HotPinkGlow.copy(0.35f))
                                .clickable {
                                    onReply()
                                    onToggleReactions()
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                Icon(Icons.AutoMirrored.Filled.Reply, contentDescription = "پاسخ", tint = Color.White, modifier = Modifier.size(14.dp))
                                Text("پاسخ", color = Color.White, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            if (!message.isMine) {
                Spacer(modifier = Modifier.width(8.dp))
                AvatarCircle(
                    avatarId = message.senderAvatarId,
                    size = 42.dp,
                    frameKey = if (message.bubbleStyle == "gold") "gold_ring" else "basic",
                    crownKey = if (message.senderRole == "ملکه" || message.senderRole == "سلطان") "gold" else "none",
                    isVerified = message.isVerified,
                    showHeartCorner = true
                )
            }
        }
    }
}
