package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class CloudUserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val bio: String = "",
    val statusText: String = "",
    val avatarId: Long = 0L,
    val coins: Long = 1250L,
    val diamonds: Long = 65L,
    val hearts: Long = 340L,
    val stars: Long = 48L,
    val xp: Long = 720L,
    val level: Long = 5L,
    val equippedFrameId: String = "sakura_glow",
    val equippedCrownId: String = "gold",
    val equippedBubbleId: String = "pink",
    val equippedBgId: String = "pastel",
    val soundEnabled: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudChatRoom(
    @DocumentId val id: String = "",
    val name: String = "",
    val subtitle: String = "",
    val category: String = "دوستانه",
    val themeKey: String = "pink",
    val creatorId: String = "",
    val publicRoom: Boolean = true,
    val memberCount: Long = 1L,
    val starsScore: Long = 100L,
    val avatarId: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudChatMessage(
    @DocumentId val id: String = "",
    val roomId: String = "",
    val roomPublic: Boolean = true,
    val senderId: String = "",
    val senderName: String = "",
    val senderAvatarId: Long = 0L,
    val senderRole: String = "دوست",
    val verified: Boolean = false,
    val text: String = "",
    val replyToSender: String? = null,
    val replyToText: String? = null,
    val bubbleStyle: String = "pink",
    val heartCount: Long = 0L,
    val reactionEmoji: String? = null,
    val gift: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudLeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val listed: Boolean = true,
    val displayName: String = "",
    val avatarId: Long = 0L,
    val role: String = "بازیکن",
    val xpScore: Long = 0L,
    val coinsScore: Long = 0L,
    val diamondsScore: Long = 0L,
    val frameKey: String = "sakura_glow",
    val crownKey: String = "gold",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
