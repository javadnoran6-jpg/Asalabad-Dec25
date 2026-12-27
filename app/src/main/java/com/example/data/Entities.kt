package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val displayName: String,
    val bio: String,
    val statusText: String,
    val avatarId: Int,
    val customAvatarUri: String? = null,
    val coins: Int,
    val diamonds: Int,
    val hearts: Int,
    val stars: Int,
    val xp: Int,
    val level: Int,
    val messagesSent: Int,
    val gamesPlayed: Int,
    val gamesWon: Int,
    val dailyStreak: Int,
    val lastDailyClaimDay: Long,
    val equippedFrameId: String,
    val equippedCrownId: String,
    val equippedBubbleId: String,
    val equippedBgId: String = "pastel",
    val equippedOutfitId: String = "none",
    val soundEnabled: Boolean = true,
    val selectedRoomId: String,
    val lastWheelSpinMillis: Long = 0L
)

@Entity(tableName = "room_messages")
data class RoomMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val roomId: String,
    val senderName: String,
    val senderAvatarId: Int,
    val senderRole: String,
    val isVerified: Boolean,
    val isMine: Boolean,
    val text: String,
    val replyToSender: String? = null,
    val replyToText: String? = null,
    val bubbleStyle: String = "pink",
    val timestampText: String,
    val timestampMillis: Long,
    val heartCount: Int = 0,
    val reactionEmoji: String? = null,
    val isGift: Boolean = false
)

@Entity(tableName = "conversations")
data class ConversationEntity(
    @PrimaryKey val id: String,
    val peerName: String,
    val peerAvatarId: Int,
    val peerRole: String,
    val isVerified: Boolean,
    val isOnline: Boolean,
    val cardStyle: String,
    val lastMessage: String,
    val lastTime: String,
    val lastMillis: Long,
    val unreadCount: Int,
    val isFavorited: Boolean,
    val crownLevel: Int,
    val affinityHearts: Int
)

@Entity(tableName = "chat_groups")
data class ChatGroupEntity(
    @PrimaryKey val id: String,
    val name: String,
    val subtitle: String,
    val rulesText: String,
    val memberCount: Int,
    val starsScore: Int,
    val category: String,
    val themeKey: String,
    val isJoined: Boolean,
    val avatarId: Int,
    val isPublicRoom: Boolean = false
)

@Entity(tableName = "shop_items")
data class ShopItemEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val category: String, // diamonds, gift, crown, outfit, background, frame, bubble
    val priceCoins: Int,
    val priceDiamonds: Int,
    val styleKey: String,
    val isOwned: Boolean,
    val iconKey: String
)

@Entity(tableName = "purchase_history")
data class PurchaseHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val itemId: String,
    val itemTitle: String,
    val categoryLabel: String,
    val priceSummary: String,
    val timestampText: String,
    val timestampMillis: Long
)

@Entity(tableName = "missions")
data class MissionEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val category: String, // daily, weekly
    val targetCount: Int,
    val currentCount: Int,
    val rewardCoins: Int,
    val rewardDiamonds: Int,
    val rewardXp: Int,
    val isClaimed: Boolean,
    val iconKey: String
)

@Entity(tableName = "leaderboard_entries")
data class LeaderboardEntryEntity(
    @PrimaryKey val id: String,
    val displayName: String,
    val avatarId: Int,
    val role: String,
    val isVerified: Boolean,
    val xpScore: Int,
    val coinsScore: Int,
    val diamondsScore: Int,
    val frameKey: String,
    val crownKey: String,
    val isCurrentUser: Boolean = false
)

@Entity(tableName = "game_records")
data class GameRecordEntity(
    @PrimaryKey val gameKey: String,
    val bestScore: Int = 0,
    val highestStage: Int = 1,
    val playsCount: Int = 0,
    val winsCount: Int = 0
)
