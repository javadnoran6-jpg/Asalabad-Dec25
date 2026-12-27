package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserProfileEntity::class,
        RoomMessageEntity::class,
        ConversationEntity::class,
        ChatGroupEntity::class,
        ShopItemEntity::class,
        PurchaseHistoryEntity::class,
        GameRecordEntity::class,
        MissionEntity::class,
        LeaderboardEntryEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AsalabadDatabase : RoomDatabase() {
    abstract fun dao(): AsalabadDao

    companion object {
        @Volatile
        private var INSTANCE: AsalabadDatabase? = null

        fun getInstance(context: Context): AsalabadDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context.applicationContext).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(context: Context): AsalabadDatabase {
            lateinit var instanceRef: AsalabadDatabase
            instanceRef = Room.databaseBuilder(
                context,
                AsalabadDatabase::class.java,
                "asalabad_db"
            )
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        CoroutineScope(Dispatchers.IO).launch {
                            seedIfNeeded(instanceRef.dao())
                        }
                    }
                })
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
            return instanceRef
        }

        suspend fun seedIfNeeded(dao: AsalabadDao) {
            if (dao.getProfileOnce() == null) {
                dao.upsertProfile(SeedData.defaultProfile)
                dao.insertGroups(SeedData.initialGroups)
                dao.insertConversations(SeedData.initialConversations)
                dao.insertMessages(SeedData.initialMessages())
                dao.insertShopItems(SeedData.initialShopItems)
                dao.insertMissions(SeedData.initialMissions)
                dao.insertLeaderboard(SeedData.initialLeaderboard)
            }
        }
    }
}
