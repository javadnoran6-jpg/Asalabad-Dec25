package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AsalabadRepository
import com.example.data.ChatGroupEntity
import com.example.data.CloudChatMessage
import com.example.data.CloudChatRepository
import com.example.data.ConversationEntity
import com.example.data.GameRecordEntity
import com.example.data.LeaderboardEntryEntity
import com.example.data.MissionEntity
import com.example.data.PurchaseHistoryEntity
import com.example.data.RoomMessageEntity
import com.example.data.ShopItemEntity
import com.example.data.UserProfileEntity
import com.example.ui.components.toPersianDigits
import com.example.util.SoundManager
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

import kotlinx.coroutines.flow.flowOf

class AsalabadViewModel(
    private val repository: AsalabadRepository,
    private val cloudRepo: CloudChatRepository? = null,
    private val currentUserId: String = "local_player"
) : ViewModel() {
    val sound = SoundManager()

    private val onlineMsgDocIds = ConcurrentHashMap<Int, Pair<String, String>>() // localId -> (roomId, firestoreDocId)

    val profile: StateFlow<UserProfileEntity?> = repository.profile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val conversations: StateFlow<List<ConversationEntity>> = repository.conversations
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val localGroups: Flow<List<ChatGroupEntity>> = repository.groups
    private val cloudGroupsFlow: Flow<List<ChatGroupEntity>> = (cloudRepo?.observePublicRooms() ?: flowOf(emptyList()))
        .map { rooms ->
            rooms.map { r ->
                ChatGroupEntity(
                    id = r.id,
                    name = r.name,
                    subtitle = r.subtitle,
                    rulesText = "۱. احترام به همه دوستان در چت الزامی است.\n۲. پیام‌های دوستانه و هدایا امتیاز ستاره می‌گیرند.",
                    memberCount = r.memberCount.toInt(),
                    starsScore = r.starsScore.toInt(),
                    category = r.category,
                    themeKey = r.themeKey,
                    isJoined = true,
                    avatarId = r.avatarId.toInt(),
                    isPublicRoom = r.publicRoom
                )
            }
        }
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            Log.w(TAG, "Cloud groups error, falling back to local cache", fsError ?: error)
            emit(emptyList())
        }

    val groups: StateFlow<List<ChatGroupEntity>> = combine(localGroups, cloudGroupsFlow) { local, cloud ->
        if (cloud.isEmpty()) local
        else {
            val cloudIds = cloud.map { it.id }.toSet()
            val merged = cloud + local.filter { it.id !in cloudIds }
            merged.sortedByDescending { it.starsScore }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val publicRooms: StateFlow<List<ChatGroupEntity>> = groups
        .map { list -> list.filter { it.isPublicRoom } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val shopItems: StateFlow<List<ShopItemEntity>> = repository.shopItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val purchaseHistory: StateFlow<List<PurchaseHistoryEntity>> = repository.purchaseHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val gameRecords: StateFlow<List<GameRecordEntity>> = repository.gameRecords
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val missions: StateFlow<List<MissionEntity>> = repository.missions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val cloudLeaderboardFlow: Flow<List<LeaderboardEntryEntity>> = (cloudRepo?.observeLeaderboard() ?: flowOf(emptyList()))
        .map { entries ->
            entries.map { e ->
                LeaderboardEntryEntity(
                    id = "cloud_${e.userId}",
                    displayName = e.displayName,
                    avatarId = e.avatarId.toInt(),
                    role = if (e.userId == currentUserId) "شما ✨" else e.role,
                    isVerified = true,
                    xpScore = e.xpScore.toInt(),
                    coinsScore = e.coinsScore.toInt(),
                    diamondsScore = e.diamondsScore.toInt(),
                    frameKey = e.frameKey,
                    crownKey = e.crownKey,
                    isCurrentUser = e.userId == currentUserId
                )
            }
        }
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            Log.w(TAG, "Cloud leaderboard error, falling back to local cache", fsError ?: error)
            emit(emptyList())
        }

    val leaderboard: StateFlow<List<LeaderboardEntryEntity>> = combine(repository.leaderboard, cloudLeaderboardFlow) { local, cloud ->
        if (cloud.isEmpty()) local
        else {
            val nonSelfLocal = local.filter { !it.isCurrentUser }
            val cloudNames = cloud.map { it.displayName }.toSet()
            (cloud + nonSelfLocal.filter { it.displayName !in cloudNames })
                .sortedByDescending { it.xpScore }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _onlineStatus = MutableStateFlow(if (cloudRepo != null) "آنلاین • متصل 🟢" else "آماده بازی • ذخیره روی گوشی ✨")
    val onlineStatus: StateFlow<String> = _onlineStatus.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            cloudRepo?.ensureDefaultRoomsSeeded()
        }
        viewModelScope.launch {
            profile.collect { p ->
                if (p != null) {
                    sound.enabled = p.soundEnabled
                }
            }
        }
        if (cloudRepo != null) {
            @Suppress("OPT_IN_USAGE")
            viewModelScope.launch {
                profile.filterNotNull()
                    .distinctUntilChanged()
                    .debounce(1500L)
                    .collect { p ->
                        val res = cloudRepo.syncUserAndLeaderboard(p)
                        _onlineStatus.value = if (res.isFailure) "ذخیره محلی فعال" else "آنلاین • متصل 🟢"
                    }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        sound.release()
    }

    fun observeMessages(roomId: String): Flow<List<RoomMessageEntity>> = repository.messagesForRoom(roomId)

    fun observeOnlineMessages(roomId: String): Flow<List<RoomMessageEntity>> {
        val localFlow = repository.messagesForRoom(roomId)
        val cloud = cloudRepo ?: return localFlow
        val cloudFlow = cloud.observeRoomMessages(roomId)
            .map { list ->
                list.map { m -> m.toUiMessage(currentUserId) }
            }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                Log.w(TAG, "Online chat stream error for $roomId", fsError ?: error)
                emit(emptyList())
            }
        return combine(localFlow, cloudFlow) { local, cloudMsgs ->
            if (cloudMsgs.isNotEmpty()) cloudMsgs else local
        }
    }

    private fun CloudChatMessage.toUiMessage(myUid: String): RoomMessageEntity {
        val syntheticId = id.hashCode().let { if (it == 0) 1 else if (it < 0) -it else it }
        onlineMsgDocIds[syntheticId] = roomId to id
        val timeMs = createdAt?.toDate()?.time ?: System.currentTimeMillis()
        val timeStr = SimpleDateFormat("HH:mm", Locale.US).format(Date(timeMs)).toPersianDigits()
        return RoomMessageEntity(
            id = syntheticId,
            roomId = roomId,
            senderName = senderName,
            senderAvatarId = senderAvatarId.toInt(),
            senderRole = senderRole,
            isVerified = verified,
            isMine = senderId == myUid,
            text = text,
            replyToSender = replyToSender,
            replyToText = replyToText,
            bubbleStyle = bubbleStyle,
            timestampText = timeStr,
            timestampMillis = timeMs,
            heartCount = heartCount.toInt(),
            reactionEmoji = reactionEmoji,
            isGift = gift
        )
    }

    fun showToast(message: String) {
        viewModelScope.launch {
            _toastMessage.value = message
            delay(2800L)
            if (_toastMessage.value == message) {
                _toastMessage.value = null
            }
        }
    }

    fun toggleSound() {
        viewModelScope.launch {
            val enabled = repository.toggleSoundEnabled()
            sound.enabled = enabled
            if (enabled) sound.playTap()
            showToast(if (enabled) "صدای بازی‌ها روشن شد 🔊" else "صدای بازی‌ها خاموش شد 🔇")
        }
    }

    fun selectPublicRoom(roomId: String) {
        sound.playTap()
        viewModelScope.launch { repository.selectPublicRoom(roomId) }
    }

    fun sendMessage(
        roomId: String,
        text: String,
        replyTo: RoomMessageEntity? = null,
        isPrivate: Boolean = false
    ) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        sound.playTap()
        viewModelScope.launch {
            if (isPrivate) {
                repository.sendMessage(roomId, trimmed, replyTo, isPrivate = true)
                repository.sendLocalAutoReply(roomId, isPrivate = true)
            } else {
                val p = profile.value
                val cloud = cloudRepo
                if (cloud != null) {
                    cloud.sendMessage(
                        roomId = roomId,
                        senderName = p?.displayName ?: "ملکه عسل",
                        senderAvatarId = p?.avatarId ?: 0,
                        senderRole = "سطح ${(p?.level ?: 1).toPersianDigits()}",
                        text = trimmed,
                        bubbleStyle = p?.equippedBubbleId ?: "pink",
                        replyToSender = replyTo?.senderName,
                        replyToText = replyTo?.text
                    )
                }
                repository.sendMessage(roomId, trimmed, replyTo, isPrivate = false)
                if (cloud == null) {
                    repository.sendLocalAutoReply(roomId, isPrivate = false)
                }
            }
        }
    }

    fun reactToMessage(messageId: Int, emoji: String, isOnlineRoom: Boolean = false) {
        sound.playTap()
        viewModelScope.launch {
            val cloudRef = if (isOnlineRoom && cloudRepo != null) onlineMsgDocIds[messageId] else null
            if (cloudRef != null) {
                val (rId, docId) = cloudRef
                cloudRepo?.reactToMessage(rId, docId, emoji)
            } else {
                repository.reactToMessage(messageId, emoji)
            }
        }
    }

    fun markConversationRead(conversationId: String) {
        viewModelScope.launch { repository.markConversationRead(conversationId) }
    }

    fun toggleConversationFavorite(conversationId: String) {
        sound.playTap()
        viewModelScope.launch { repository.toggleConversationFavorite(conversationId) }
    }

    fun sendGift(conversationId: String, title: String, costCoins: Int, affinityBoost: Int) {
        viewModelScope.launch {
            val ok = repository.sendGiftInPrivate(conversationId, title, costCoins, affinityBoost)
            if (ok) {
                sound.playGift()
                showToast("هدیه «$title» ارسال شد! (+${affinityBoost.toPersianDigits()} قلب)")
            } else {
                sound.playLose()
                showToast("سکه کافی نداری! در بازی‌ها شرکت کن")
            }
        }
    }

    fun toggleGroupJoin(groupId: String) {
        sound.playTap()
        viewModelScope.launch {
            val joined = repository.toggleGroupJoin(groupId)
            showToast(if (joined) "عضو گروه شدی! خوش اومدی" else "از گروه خارج شدی")
        }
    }

    fun createGroup(name: String, subtitle: String, category: String, themeKey: String, onCreated: (String) -> Unit) {
        viewModelScope.launch {
            val newId = repository.createGroup(name, subtitle, category, themeKey)
            if (newId != null) {
                val avatarId = profile.value?.avatarId ?: 0
                cloudRepo?.createPublicRoom(newId, name, subtitle, category, themeKey, avatarId)
                sound.playWin()
                showToast("گروه جدید ساخته شد! 🎉")
                onCreated(newId)
            } else {
                showToast("لطفاً نام گروه را وارد کن")
            }
        }
    }

    fun buyOrEquipShopItem(itemId: String) {
        viewModelScope.launch {
            val (ok, msg) = repository.purchaseOrEquipShopItem(itemId)
            if (ok) sound.playPurchase() else sound.playLose()
            showToast(msg)
        }
    }

    fun claimMission(missionId: String) {
        viewModelScope.launch {
            val msg = repository.claimMissionReward(missionId)
            sound.playWin()
            showToast(msg)
        }
    }

    fun claimDailyBonus() {
        viewModelScope.launch {
            val msg = repository.claimDailyBonus()
            sound.playWin()
            showToast(msg)
        }
    }

    fun recordGameResult(
        gameKey: String,
        won: Boolean,
        stageReached: Int,
        score: Int,
        coinsReward: Int,
        diamondsReward: Int,
        xpReward: Int
    ) {
        viewModelScope.launch {
            val accepted = repository.recordGameResult(
                gameKey, won, stageReached, score, coinsReward, diamondsReward, xpReward
            )
            if (accepted) {
                if (won) sound.playWin() else sound.playLose()
                val prefix = if (won) "آفرین قهرمان!" else "مرحله ثبت شد!"
                showToast("$prefix +${coinsReward.toPersianDigits()} سکه • +${xpReward.toPersianDigits()} امتیاز")
            } else {
                showToast("لطفاً کمی صبر کن و دوباره امتیاز ثبت کن")
            }
        }
    }

    fun updateProfile(name: String, bio: String, status: String, avatarId: Int, customAvatarUri: String?) {
        sound.playTap()
        viewModelScope.launch {
            repository.updateProfileDetails(name, bio, status, avatarId, customAvatarUri)
            showToast("پروفایل به‌روزرسانی شد! ✨")
        }
    }

    private companion object {
        const val TAG = "AsalabadVM"
    }
}
