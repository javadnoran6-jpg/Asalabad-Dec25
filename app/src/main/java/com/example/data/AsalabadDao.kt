package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AsalabadDao {
    // Profile
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getProfileOnce(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)

    // Messages
    @Query("SELECT * FROM room_messages WHERE roomId = :roomId ORDER BY timestampMillis ASC, id ASC")
    fun observeMessages(roomId: String): Flow<List<RoomMessageEntity>>

    @Query("SELECT * FROM room_messages WHERE id = :id")
    suspend fun getMessageById(id: Int): RoomMessageEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: RoomMessageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessages(messages: List<RoomMessageEntity>)

    @Update
    suspend fun updateMessage(message: RoomMessageEntity)

    // Conversations
    @Query("SELECT * FROM conversations ORDER BY isFavorited DESC, lastMillis DESC")
    fun observeConversations(): Flow<List<ConversationEntity>>

    @Query("SELECT * FROM conversations WHERE id = :id")
    suspend fun getConversationById(id: String): ConversationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConversations(items: List<ConversationEntity>)

    @Update
    suspend fun updateConversation(item: ConversationEntity)

    // Groups
    @Query("SELECT * FROM chat_groups ORDER BY starsScore DESC")
    fun observeGroups(): Flow<List<ChatGroupEntity>>

    @Query("SELECT * FROM chat_groups WHERE isPublicRoom = 1 ORDER BY starsScore DESC")
    fun observePublicRooms(): Flow<List<ChatGroupEntity>>

    @Query("SELECT * FROM chat_groups WHERE id = :id")
    suspend fun getGroupById(id: String): ChatGroupEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGroup(group: ChatGroupEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroups(groups: List<ChatGroupEntity>)

    // Shop
    @Query("SELECT * FROM shop_items ORDER BY category ASC, priceCoins ASC, priceDiamonds ASC")
    fun observeShopItems(): Flow<List<ShopItemEntity>>

    @Query("SELECT * FROM shop_items WHERE id = :id")
    suspend fun getShopItemById(id: String): ShopItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShopItems(items: List<ShopItemEntity>)

    @Update
    suspend fun updateShopItem(item: ShopItemEntity)

    // Missions
    @Query("SELECT * FROM missions ORDER BY isClaimed ASC, category ASC, id ASC")
    fun observeMissions(): Flow<List<MissionEntity>>

    @Query("SELECT * FROM missions WHERE id = :id")
    suspend fun getMissionById(id: String): MissionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMissions(items: List<MissionEntity>)

    @Update
    suspend fun updateMission(item: MissionEntity)

    // Leaderboard
    @Query("SELECT * FROM leaderboard_entries ORDER BY xpScore DESC")
    fun observeLeaderboard(): Flow<List<LeaderboardEntryEntity>>

    @Query("SELECT * FROM leaderboard_entries WHERE isCurrentUser = 1 LIMIT 1")
    suspend fun getCurrentUserEntry(): LeaderboardEntryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLeaderboard(entries: List<LeaderboardEntryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLeaderboardEntry(entry: LeaderboardEntryEntity)

    // Purchase History
    @Query("SELECT * FROM purchase_history ORDER BY timestampMillis DESC, id DESC")
    fun observePurchaseHistory(): Flow<List<PurchaseHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPurchaseRecord(record: PurchaseHistoryEntity)

    // Game Records (stage & best score per game)
    @Query("SELECT * FROM game_records")
    fun observeGameRecords(): Flow<List<GameRecordEntity>>

    @Query("SELECT * FROM game_records WHERE gameKey = :gameKey")
    suspend fun getGameRecord(gameKey: String): GameRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGameRecord(record: GameRecordEntity)
}
