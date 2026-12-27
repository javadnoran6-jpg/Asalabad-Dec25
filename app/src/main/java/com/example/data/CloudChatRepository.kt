package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class CloudChatRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("برای استفاده از چت آنلاین ابتدا با گوگل وارد شوید.")

    private fun safeId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(64).ifBlank { "room_${UUID.randomUUID().toString().take(8)}" }

    // Real-time stream of public online chat rooms (query filter matches firestore.rules)
    fun observePublicRooms(): Flow<List<CloudChatRoom>> = flow {
        val uid = requireUserId()
        val path = "chat_rooms"
        emitAll(
            db.collection(path)
                .whereEqualTo("publicRoom", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CloudChatRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.starsScore }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    // Real-time stream of messages for a given online room (denormalized roomPublic filter matches rules)
    fun observeRoomMessages(roomId: String): Flow<List<CloudChatMessage>> = flow {
        val uid = requireUserId()
        val cleanRoomId = safeId(roomId)
        val path = "chat_rooms/$cleanRoomId/messages"
        emitAll(
            db.collection("chat_rooms")
                .document(cleanRoomId)
                .collection("messages")
                .whereEqualTo("roomPublic", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CloudChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.toDate()?.time ?: Long.MAX_VALUE }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    // Real-time leaderboard query (listed == true filter matches rules)
    fun observeLeaderboard(): Flow<List<CloudLeaderboardEntry>> = flow {
        val uid = requireUserId()
        val path = "leaderboard"
        emitAll(
            db.collection(path)
                .whereEqualTo("listed", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CloudLeaderboardEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.xpScore }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureDefaultRoomsSeeded(): Result<Unit> {
        val path = "chat_rooms"
        return try {
            val uid = requireUserId()
            val defaults = listOf(
                Triple("pink_world", "دنیای صورتی Pink world", "گپ آنلاین اصلی عسل‌آباد 💖") to ("دوستانه" to "pink"),
                Triple("royal_palace", "قصر ستاره‌ها و تاج", "چت آنلاین قهرمانان بازی‌ها 👑") to ("بازی" to "purple"),
                Triple("honey_cafe", "کافه عسل‌آباد", "گفتگوی دوستانه و آرامشبخش ☕") to ("دوستانه" to "sky")
            )
            defaults.forEachIndexed { idx, (info, meta) ->
                val (id, name, subtitle) = info
                val (category, theme) = meta
                val docRef = db.collection(path).document(id)
                val existing = docRef.get().await()
                if (!existing.exists()) {
                    val payload = mapOf(
                        "name" to name,
                        "subtitle" to subtitle,
                        "category" to category,
                        "themeKey" to theme,
                        "creatorId" to uid,
                        "publicRoom" to true,
                        "memberCount" to (120L + idx * 45L),
                        "starsScore" to (5000L - idx * 600L),
                        "avatarId" to idx.toLong(),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    docRef.set(payload).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun createPublicRoom(
        roomId: String,
        name: String,
        subtitle: String,
        category: String,
        themeKey: String,
        avatarId: Int
    ): Result<String> {
        val cleanId = safeId(roomId)
        val path = "chat_rooms/$cleanId"
        return try {
            val uid = requireUserId()
            val cleanName = name.trim().take(60)
            require(cleanName.isNotEmpty()) { "نام گروه نمی‌تواند خالی باشد" }
            val payload = mapOf(
                "name" to cleanName,
                "subtitle" to subtitle.trim().ifBlank { "گروه دوستانه جدید در عسل‌آباد ✨" }.take(160),
                "category" to category.take(30),
                "themeKey" to themeKey.take(20),
                "creatorId" to uid,
                "publicRoom" to true,
                "memberCount" to 1L,
                "starsScore" to 100L,
                "avatarId" to avatarId.coerceIn(0, 20).toLong(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("chat_rooms").document(cleanId).set(payload).await()
            Result.success(cleanId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun sendMessage(
        roomId: String,
        senderName: String,
        senderAvatarId: Int,
        senderRole: String,
        text: String,
        bubbleStyle: String,
        replyToSender: String? = null,
        replyToText: String? = null,
        gift: Boolean = false
    ): Result<Unit> {
        val cleanRoomId = safeId(roomId)
        val msgId = "msg_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
        val path = "chat_rooms/$cleanRoomId/messages/$msgId"
        return try {
            val uid = requireUserId()
            val trimmed = text.trim().take(500)
            require(trimmed.isNotEmpty()) { "پیام خالی ارسال نمی‌شود" }
            val raw = mutableMapOf<String, Any?>(
                "roomId" to cleanRoomId,
                "roomPublic" to true,
                "senderId" to uid,
                "senderName" to senderName.trim().ifBlank { "دوست عسل‌آباد" }.take(40),
                "senderAvatarId" to senderAvatarId.coerceIn(0, 20).toLong(),
                "senderRole" to senderRole.take(30),
                "verified" to true,
                "text" to trimmed,
                "replyToSender" to replyToSender?.trim()?.take(40)?.ifBlank { null },
                "replyToText" to replyToText?.trim()?.take(160)?.ifBlank { null },
                "bubbleStyle" to bubbleStyle.take(24),
                "heartCount" to 0L,
                "gift" to gift,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            @Suppress("UNCHECKED_CAST")
            val payload = raw.filterValues { it != null } as Map<String, Any>
            db.collection("chat_rooms").document(cleanRoomId)
                .collection("messages").document(msgId)
                .set(payload)
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun reactToMessage(roomId: String, messageId: String, emoji: String): Result<Unit> {
        val cleanRoomId = safeId(roomId)
        val cleanMsgId = safeId(messageId)
        val path = "chat_rooms/$cleanRoomId/messages/$cleanMsgId"
        return try {
            requireUserId()
            db.collection("chat_rooms").document(cleanRoomId)
                .collection("messages").document(cleanMsgId)
                .update(
                    mapOf(
                        "heartCount" to FieldValue.increment(1L),
                        "reactionEmoji" to emoji.take(16),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun syncUserAndLeaderboard(profile: UserProfileEntity): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            val snap = userRef.get().await()
            if (!snap.exists()) {
                val createMap = mapOf(
                    "userId" to uid,
                    "displayName" to profile.displayName.take(40).ifBlank { "ملکه عسل" },
                    "bio" to profile.bio.take(240),
                    "statusText" to profile.statusText.take(80),
                    "avatarId" to profile.avatarId.coerceIn(0, 20).toLong(),
                    "coins" to profile.coins.coerceIn(0, 1_000_000).toLong(),
                    "diamonds" to profile.diamonds.coerceIn(0, 100_000).toLong(),
                    "hearts" to profile.hearts.coerceIn(0, 1_000_000).toLong(),
                    "stars" to profile.stars.coerceIn(0, 1_000_000).toLong(),
                    "xp" to profile.xp.coerceIn(0, 10_000_000).toLong(),
                    "level" to profile.level.coerceIn(1, 500).toLong(),
                    "equippedFrameId" to profile.equippedFrameId.take(40),
                    "equippedCrownId" to profile.equippedCrownId.take(40),
                    "equippedBubbleId" to profile.equippedBubbleId.take(40),
                    "equippedBgId" to profile.equippedBgId.take(40),
                    "soundEnabled" to profile.soundEnabled,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                userRef.set(createMap).await()
            } else {
                val updateMap = mapOf(
                    "displayName" to profile.displayName.take(40).ifBlank { "ملکه عسل" },
                    "bio" to profile.bio.take(240),
                    "statusText" to profile.statusText.take(80),
                    "avatarId" to profile.avatarId.coerceIn(0, 20).toLong(),
                    "coins" to profile.coins.coerceIn(0, 1_000_000).toLong(),
                    "diamonds" to profile.diamonds.coerceIn(0, 100_000).toLong(),
                    "hearts" to profile.hearts.coerceIn(0, 1_000_000).toLong(),
                    "stars" to profile.stars.coerceIn(0, 1_000_000).toLong(),
                    "xp" to profile.xp.coerceIn(0, 10_000_000).toLong(),
                    "level" to profile.level.coerceIn(1, 500).toLong(),
                    "equippedFrameId" to profile.equippedFrameId.take(40),
                    "equippedCrownId" to profile.equippedCrownId.take(40),
                    "equippedBubbleId" to profile.equippedBubbleId.take(40),
                    "equippedBgId" to profile.equippedBgId.take(40),
                    "soundEnabled" to profile.soundEnabled,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                userRef.update(updateMap).await()
            }

            // Mirror public non-PII summary to leaderboard/{uid}
            val lbRef = db.collection("leaderboard").document(uid)
            val lbSnap = lbRef.get().await()
            if (!lbSnap.exists()) {
                lbRef.set(
                    mapOf(
                        "userId" to uid,
                        "listed" to true,
                        "displayName" to profile.displayName.take(40).ifBlank { "ملکه عسل" },
                        "avatarId" to profile.avatarId.coerceIn(0, 20).toLong(),
                        "role" to "سطح ${profile.level}",
                        "xpScore" to profile.xp.coerceIn(0, 10_000_000).toLong(),
                        "coinsScore" to profile.coins.coerceIn(0, 1_000_000).toLong(),
                        "diamondsScore" to profile.diamonds.coerceIn(0, 100_000).toLong(),
                        "frameKey" to profile.equippedFrameId.take(40),
                        "crownKey" to profile.equippedCrownId.take(40),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                lbRef.update(
                    mapOf(
                        "listed" to true,
                        "displayName" to profile.displayName.take(40).ifBlank { "ملکه عسل" },
                        "avatarId" to profile.avatarId.coerceIn(0, 20).toLong(),
                        "role" to "سطح ${profile.level}",
                        "xpScore" to profile.xp.coerceIn(0, 10_000_000).toLong(),
                        "coinsScore" to profile.coins.coerceIn(0, 1_000_000).toLong(),
                        "diamondsScore" to profile.diamonds.coerceIn(0, 100_000).toLong(),
                        "frameKey" to profile.equippedFrameId.take(40),
                        "crownKey" to profile.equippedCrownId.take(40),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }
}
