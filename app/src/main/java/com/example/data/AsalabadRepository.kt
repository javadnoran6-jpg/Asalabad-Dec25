package com.example.data

import com.example.ui.components.currentTimePersian
import com.example.ui.components.toPersianDigits
import com.example.ui.components.todayDayKey
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlin.math.max

class AsalabadRepository(private val dao: AsalabadDao) {
    val profile: Flow<UserProfileEntity?> = dao.observeProfile()
    val conversations: Flow<List<ConversationEntity>> = dao.observeConversations()
    val groups: Flow<List<ChatGroupEntity>> = dao.observeGroups()
    val publicRooms: Flow<List<ChatGroupEntity>> = dao.observePublicRooms()
    val shopItems: Flow<List<ShopItemEntity>> = dao.observeShopItems()
    val purchaseHistory: Flow<List<PurchaseHistoryEntity>> = dao.observePurchaseHistory()
    val gameRecords: Flow<List<GameRecordEntity>> = dao.observeGameRecords()
    val missions: Flow<List<MissionEntity>> = dao.observeMissions()
    val leaderboard: Flow<List<LeaderboardEntryEntity>> = dao.observeLeaderboard()

    fun messagesForRoom(roomId: String): Flow<List<RoomMessageEntity>> = dao.observeMessages(roomId)

    suspend fun ensureSeeded() {
        AsalabadDatabase.seedIfNeeded(dao)
    }

    private suspend fun syncLeaderboardUser(profile: UserProfileEntity) {
        dao.upsertLeaderboardEntry(
            LeaderboardEntryEntity(
                id = "lb_me",
                displayName = profile.displayName,
                avatarId = profile.avatarId,
                role = "شما",
                isVerified = true,
                xpScore = profile.xp,
                coinsScore = profile.coins,
                diamondsScore = profile.diamonds,
                frameKey = profile.equippedFrameId,
                crownKey = profile.equippedCrownId,
                isCurrentUser = true
            )
        )
    }

    private suspend fun incrementMission(missionId: String, amount: Int = 1) {
        val m = dao.getMissionById(missionId) ?: return
        if (!m.isClaimed && m.currentCount < m.targetCount) {
            dao.updateMission(m.copy(currentCount = (m.currentCount + amount).coerceAtMost(m.targetCount)))
        }
    }

    private fun calcLevel(xp: Int): Int = max(1, (xp / 180) + 1)

    suspend fun selectPublicRoom(roomId: String) {
        val p = dao.getProfileOnce() ?: return
        dao.upsertProfile(p.copy(selectedRoomId = roomId))
    }

    suspend fun toggleSoundEnabled(): Boolean {
        val p = dao.getProfileOnce() ?: return true
        val next = !p.soundEnabled
        dao.upsertProfile(p.copy(soundEnabled = next))
        return next
    }

    suspend fun sendMessage(
        roomId: String,
        text: String,
        replyTo: RoomMessageEntity? = null,
        isPrivate: Boolean = false
    ) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        val p = dao.getProfileOnce() ?: return
        val now = System.currentTimeMillis()
        val timeText = currentTimePersian()

        dao.insertMessage(
            RoomMessageEntity(
                roomId = roomId,
                senderName = p.displayName,
                senderAvatarId = p.avatarId,
                senderRole = "سطح ${p.level}",
                isVerified = true,
                isMine = true,
                text = trimmed,
                replyToSender = replyTo?.senderName,
                replyToText = replyTo?.text,
                bubbleStyle = p.equippedBubbleId,
                timestampText = timeText,
                timestampMillis = now
            )
        )

        val updatedXp = p.xp + 12
        val updatedProfile = p.copy(
            messagesSent = p.messagesSent + 1,
            xp = updatedXp,
            level = calcLevel(updatedXp),
            stars = p.stars + 1
        )
        dao.upsertProfile(updatedProfile)
        syncLeaderboardUser(updatedProfile)
        incrementMission("m_chat_3")

        if (isPrivate) {
            val conv = dao.getConversationById(roomId)
            if (conv != null) {
                dao.updateConversation(
                    conv.copy(lastMessage = trimmed, lastTime = timeText, lastMillis = now, unreadCount = 0)
                )
            }
        }
    }

    suspend fun sendLocalAutoReply(roomId: String, isPrivate: Boolean) {
        delay(900L)
        val now = System.currentTimeMillis()
        val timeText = currentTimePersian()
        if (isPrivate) {
            val conv = dao.getConversationById(roomId) ?: return
            val replyText = SeedData.botPrivateReplies.random()
            dao.insertMessage(
                RoomMessageEntity(
                    roomId = roomId,
                    senderName = conv.peerName,
                    senderAvatarId = conv.peerAvatarId,
                    senderRole = conv.peerRole,
                    isVerified = conv.isVerified,
                    isMine = false,
                    text = replyText,
                    bubbleStyle = when (conv.cardStyle) {
                        "mint" -> "mint"
                        "sky" -> "sky"
                        "mauve" -> "purple"
                        else -> "pink"
                    },
                    timestampText = timeText,
                    timestampMillis = now
                )
            )
            dao.updateConversation(
                conv.copy(lastMessage = replyText, lastTime = timeText, lastMillis = now, unreadCount = 0)
            )
        } else {
            val peers = listOf(
                Triple("پریا", 0, "Lady"),
                Triple("آرمان", 1, "قهرمان"),
                Triple("نگار", 5, "ستاره"),
                Triple("پینکی", 2, "دوست")
            )
            val peer = peers.random()
            val styles = listOf("pink", "sky", "purple", "mint")
            dao.insertMessage(
                RoomMessageEntity(
                    roomId = roomId,
                    senderName = peer.first,
                    senderAvatarId = peer.second,
                    senderRole = peer.third,
                    isVerified = peer.second <= 1,
                    isMine = false,
                    text = SeedData.botPublicReplies.random(),
                    bubbleStyle = styles.random(),
                    timestampText = timeText,
                    timestampMillis = now
                )
            )
        }
    }

    suspend fun reactToMessage(messageId: Int, emoji: String) {
        val msg = dao.getMessageById(messageId) ?: return
        val newEmoji = if (msg.reactionEmoji == emoji) null else emoji
        val delta = if (emoji == "❤️" && msg.reactionEmoji != "❤️") 1 else 0
        dao.updateMessage(msg.copy(reactionEmoji = newEmoji, heartCount = msg.heartCount + delta))
        incrementMission("m_react_2")
        val p = dao.getProfileOnce() ?: return
        dao.upsertProfile(p.copy(hearts = p.hearts + 1))
    }

    suspend fun markConversationRead(conversationId: String) {
        val conv = dao.getConversationById(conversationId) ?: return
        if (conv.unreadCount > 0) dao.updateConversation(conv.copy(unreadCount = 0))
    }

    suspend fun toggleConversationFavorite(conversationId: String) {
        val conv = dao.getConversationById(conversationId) ?: return
        dao.updateConversation(conv.copy(isFavorited = !conv.isFavorited))
    }

    suspend fun sendGiftInPrivate(conversationId: String, giftTitle: String, costCoins: Int, affinityBoost: Int): Boolean {
        val p = dao.getProfileOnce() ?: return false
        val conv = dao.getConversationById(conversationId) ?: return false
        if (costCoins < 0 || p.coins < costCoins) return false

        val now = System.currentTimeMillis()
        val timeText = currentTimePersian()
        dao.insertMessage(
            RoomMessageEntity(
                roomId = conversationId,
                senderName = p.displayName,
                senderAvatarId = p.avatarId,
                senderRole = "هدیه",
                isVerified = true,
                isMine = true,
                text = "هدیه ویژه ارسال شد: $giftTitle (+$affinityBoost قلب)",
                bubbleStyle = "gold",
                timestampText = timeText,
                timestampMillis = now,
                isGift = true,
                reactionEmoji = "❤️",
                heartCount = 1
            )
        )
        dao.updateConversation(
            conv.copy(
                lastMessage = "🎁 $giftTitle",
                lastTime = timeText,
                lastMillis = now,
                affinityHearts = conv.affinityHearts + affinityBoost,
                crownLevel = max(conv.crownLevel, (conv.affinityHearts + affinityBoost) / 45)
            )
        )
        val newXp = p.xp + 30
        val updatedProfile = p.copy(
            coins = p.coins - costCoins,
            hearts = p.hearts + affinityBoost,
            xp = newXp,
            level = calcLevel(newXp)
        )
        dao.upsertProfile(updatedProfile)
        dao.insertPurchaseRecord(
            PurchaseHistoryEntity(
                itemId = "gift_$now",
                itemTitle = giftTitle,
                categoryLabel = "هدیه خصوصی",
                priceSummary = "${costCoins.toPersianDigits()} سکه",
                timestampText = timeText,
                timestampMillis = now
            )
        )
        syncLeaderboardUser(updatedProfile)
        incrementMission("m_gift_1")
        return true
    }

    suspend fun toggleGroupJoin(groupId: String): Boolean {
        val g = dao.getGroupById(groupId) ?: return false
        val joining = !g.isJoined
        dao.upsertGroup(
            g.copy(isJoined = joining, memberCount = (g.memberCount + if (joining) 1 else -1).coerceAtLeast(1))
        )
        if (joining) incrementMission("m_group_1")
        return joining
    }

    suspend fun createGroup(name: String, subtitle: String, category: String, themeKey: String): String? {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return null
        val id = "grp_${System.currentTimeMillis()}"
        val p = dao.getProfileOnce()
        dao.upsertGroup(
            ChatGroupEntity(
                id = id,
                name = cleanName,
                subtitle = subtitle.trim().ifEmpty { "گروه دوستانه تازه در عسل‌آباد ✨" },
                rulesText = "به گروه «$cleanName» خوش آمدید! احترام و انرژی مثبت اولویت ماست.",
                memberCount = 1,
                starsScore = 50,
                category = category,
                themeKey = themeKey,
                isJoined = true,
                avatarId = p?.avatarId ?: 4,
                isPublicRoom = false
            )
        )
        dao.insertMessage(
            RoomMessageEntity(
                roomId = id,
                senderName = p?.displayName ?: "ملکه عسل",
                senderAvatarId = p?.avatarId ?: 4,
                senderRole = "مدیر",
                isVerified = true,
                isMine = true,
                text = "گروه «$cleanName» ساخته شد! خوش اومدید 🌸",
                bubbleStyle = themeKey,
                timestampText = currentTimePersian(),
                timestampMillis = System.currentTimeMillis()
            )
        )
        incrementMission("m_group_1")
        return id
    }

    suspend fun purchaseOrEquipShopItem(itemId: String): Pair<Boolean, String> {
        val item = dao.getShopItemById(itemId) ?: return false to "آیتم پیدا نشد"
        val p = dao.getProfileOnce() ?: return false to "خطا در پروفایل"

        val isConsumable = item.category == "gift" || item.category == "diamonds"
        if (!item.isOwned || isConsumable) {
            EconomyGuard.validatePurchase(p, item)?.let { err -> return false to err }

            val now = System.currentTimeMillis()
            var updated = p.copy(
                coins = p.coins - item.priceCoins,
                diamonds = p.diamonds - item.priceDiamonds
            )
            val catLabel = when (item.category) {
                "diamonds" -> "فروشگاه الماس"
                "gift" -> "هدیه مجازی"
                "crown" -> "تاج و مدال"
                "outfit" -> "لباس آواتار"
                "background" -> "پس‌زمینه پروفایل"
                else -> "حباب چت"
            }
            val priceSummary = buildString {
                if (item.priceCoins > 0) append("${item.priceCoins.toPersianDigits()} سکه")
                if (item.priceCoins > 0 && item.priceDiamonds > 0) append(" + ")
                if (item.priceDiamonds > 0) append("${item.priceDiamonds.toPersianDigits()} الماس")
                if (isEmpty()) append("رایگان")
            }

            if (isConsumable) {
                updated = when (item.styleKey) {
                    "dia_10" -> updated.copy(diamonds = updated.diamonds + 10)
                    "dia_30" -> updated.copy(diamonds = updated.diamonds + 30)
                    "dia_65" -> updated.copy(diamonds = updated.diamonds + 65, xp = updated.xp + 60, level = calcLevel(updated.xp + 60))
                    "heart_25" -> updated.copy(hearts = updated.hearts + 25, xp = updated.xp + 40, level = calcLevel(updated.xp + 40))
                    "heart_50" -> updated.copy(hearts = updated.hearts + 50, xp = updated.xp + 80, level = calcLevel(updated.xp + 80))
                    "xp_150" -> updated.copy(hearts = updated.hearts + 35, xp = updated.xp + 150, level = calcLevel(updated.xp + 150))
                    else -> updated
                }
            } else {
                dao.updateShopItem(item.copy(isOwned = true))
                updated = applyEquipped(updated, item)
            }

            dao.upsertProfile(updated)
            dao.insertPurchaseRecord(
                PurchaseHistoryEntity(
                    itemId = item.id,
                    itemTitle = item.title,
                    categoryLabel = catLabel,
                    priceSummary = priceSummary,
                    timestampText = currentTimePersian(),
                    timestampMillis = now
                )
            )
            syncLeaderboardUser(updated)
            incrementMission("m_shop_1")
            return true to "«${item.title}» با موفقیت انجام شد! 🎉"
        } else {
            val updated = applyEquipped(p, item)
            dao.upsertProfile(updated)
            syncLeaderboardUser(updated)
            return true to "«${item.title}» روی پروفایل فعال شد! 👑"
        }
    }

    private fun applyEquipped(p: UserProfileEntity, item: ShopItemEntity): UserProfileEntity {
        return when (item.category) {
            "outfit", "frame" -> p.copy(equippedFrameId = item.styleKey)
            "crown" -> p.copy(equippedCrownId = item.styleKey)
            "bubble" -> p.copy(equippedBubbleId = item.styleKey)
            "background" -> p.copy(equippedBgId = item.styleKey)
            else -> p
        }
    }

    suspend fun claimMissionReward(missionId: String): String {
        val m = dao.getMissionById(missionId) ?: return "مأموریت پیدا نشد"
        if (m.isClaimed) return "قبلاً دریافت شده"
        if (m.currentCount < m.targetCount) return "هنوز کامل نشده است"
        val p = dao.getProfileOnce() ?: return "خطا"
        val newXp = p.xp + m.rewardXp
        val updated = p.copy(
            coins = p.coins + m.rewardCoins,
            diamonds = p.diamonds + m.rewardDiamonds,
            xp = newXp,
            level = calcLevel(newXp),
            stars = p.stars + 3
        )
        dao.updateMission(m.copy(isClaimed = true))
        dao.upsertProfile(updated)
        syncLeaderboardUser(updated)
        return "جایزه دریافت شد! +${m.rewardCoins.toPersianDigits()} سکه و +${m.rewardDiamonds.toPersianDigits()} الماس"
    }

    suspend fun claimDailyBonus(): String {
        val p = dao.getProfileOnce() ?: return "خطا"
        val today = todayDayKey()
        if (p.lastDailyClaimDay == today) {
            return "جایزه امروز را قبلاً دریافت کردی! فردا برگرد 🌟"
        }
        val streak = if (p.lastDailyClaimDay == today - 1) p.dailyStreak + 1 else 1
        val coinBonus = 150 + (streak * 30).coerceAtMost(210)
        val diamondBonus = 5 + (streak / 2).coerceAtMost(10)
        val newXp = p.xp + 60
        val updated = p.copy(
            coins = p.coins + coinBonus,
            diamonds = p.diamonds + diamondBonus,
            stars = p.stars + 2,
            xp = newXp,
            level = calcLevel(newXp),
            dailyStreak = streak,
            lastDailyClaimDay = today
        )
        dao.upsertProfile(updated)
        syncLeaderboardUser(updated)
        return "پاداش روزانه! +${coinBonus.toPersianDigits()} سکه و +${diamondBonus.toPersianDigits()} الماس 🎁"
    }

    suspend fun recordGameResult(
        gameKey: String,
        won: Boolean,
        stageReached: Int,
        score: Int,
        coinsReward: Int,
        diamondsReward: Int,
        xpReward: Int
    ): Boolean {
        val validated = EconomyGuard.validateGameReward(gameKey, coinsReward, diamondsReward, xpReward)
            ?: return false
        val (safeCoins, safeDiamonds, safeXp) = validated

        val p = dao.getProfileOnce() ?: return false
        val newXp = p.xp + safeXp
        val updated = p.copy(
            coins = p.coins + safeCoins,
            diamonds = p.diamonds + safeDiamonds,
            xp = newXp,
            level = calcLevel(newXp),
            stars = p.stars + if (won) 4 else 1,
            hearts = p.hearts + if (won) 5 else 1,
            gamesPlayed = p.gamesPlayed + 1,
            gamesWon = p.gamesWon + if (won) 1 else 0
        )
        dao.upsertProfile(updated)

        val prevRec = dao.getGameRecord(gameKey) ?: GameRecordEntity(gameKey = gameKey)
        dao.upsertGameRecord(
            prevRec.copy(
                bestScore = max(prevRec.bestScore, score),
                highestStage = max(prevRec.highestStage, stageReached),
                playsCount = prevRec.playsCount + 1,
                winsCount = prevRec.winsCount + if (won) 1 else 0
            )
        )
        syncLeaderboardUser(updated)
        incrementMission("m_game_1")
        if (won) incrementMission("m_win_1")
        return true
    }

    suspend fun updateProfileDetails(
        name: String,
        bio: String,
        status: String,
        avatarId: Int,
        customAvatarUri: String?
    ) {
        val p = dao.getProfileOnce() ?: return
        val updated = p.copy(
            displayName = name.trim().ifEmpty { p.displayName },
            bio = bio.trim(),
            statusText = status.trim().ifEmpty { p.statusText },
            avatarId = avatarId,
            customAvatarUri = customAvatarUri
        )
        dao.upsertProfile(updated)
        syncLeaderboardUser(updated)
    }
}
