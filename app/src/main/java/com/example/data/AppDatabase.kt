package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

@Entity(tableName = "contacts")
data class ContactEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String,
    val subtitle: String = "",
    val isFavorite: Boolean = false,
    val avatarColorIndex: Int = 0,
    val isBlocked: Boolean = false,
    val spamCategory: String = SpamCategory.NONE.name,
    val useStudioAvatar: Boolean = false
)

@Entity(tableName = "call_logs")
data class CallLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String,
    val callType: String,
    val spamCategory: String = SpamCategory.NONE.name,
    val timestamp: Long,
    val durationSec: Int = 0,
    val simSlot: Int = 1,
    val avatarColorIndex: Int = 0,
    val note: String = "",
    val useStudioAvatar: Boolean = false
)

@Entity(tableName = "recordings")
data class RecordingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val contactName: String,
    val phone: String,
    val durationSec: Int,
    val timestamp: Long,
    val note: String = ""
)

@Entity(tableName = "blocked_rules")
data class BlockedRuleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val pattern: String,
    val label: String,
    val category: String = SpamCategory.SPAM.name,
    val createdAt: Long = System.currentTimeMillis()
)

@Dao
interface ContactDao {
    @Query("SELECT * FROM contacts ORDER BY name COLLATE NOCASE ASC")
    fun observeAll(): Flow<List<ContactEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: ContactEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<ContactEntity>)

    @Query("UPDATE contacts SET isFavorite = :favorite WHERE id = :id")
    suspend fun setFavorite(id: Long, favorite: Boolean)

    @Query("UPDATE contacts SET isBlocked = :blocked WHERE id = :id")
    suspend fun setBlocked(id: Long, blocked: Boolean)

    @Query("DELETE FROM contacts WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface CallLogDao {
    @Query("SELECT * FROM call_logs ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<CallLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: CallLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<CallLogEntity>)

    @Query("UPDATE call_logs SET note = :note WHERE id = :id")
    suspend fun updateNote(id: Long, note: String)

    @Query("DELETE FROM call_logs WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM call_logs")
    suspend fun clearAll()
}

@Dao
interface RecordingDao {
    @Query("SELECT * FROM recordings ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<RecordingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: RecordingEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<RecordingEntity>)

    @Query("DELETE FROM recordings WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface BlockedRuleDao {
    @Query("SELECT * FROM blocked_rules ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<BlockedRuleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: BlockedRuleEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<BlockedRuleEntity>)

    @Query("DELETE FROM blocked_rules WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Database(
    entities = [
        ContactEntity::class,
        CallLogEntity::class,
        RecordingEntity::class,
        BlockedRuleEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun contactDao(): ContactDao
    abstract fun callLogDao(): CallLogDao
    abstract fun recordingDao(): RecordingDao
    abstract fun blockedRuleDao(): BlockedRuleDao

    companion object {
        const val TEST_LINE_NAME = "ZIORDR Test Line"
        const val TEST_LINE_PHONE = "+49 151 0000 0000"
        const val TEST_LINE_SUBTITLE = "Тестовая линия проверки звонка и фона"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context.applicationContext).also { INSTANCE = it }
            }

        @Suppress("DEPRECATION")
        private fun buildDatabase(context: Context): AppDatabase {
            lateinit var db: AppDatabase
            db = Room.databaseBuilder(context, AppDatabase::class.java, "oretm_call.db")
                .fallbackToDestructiveMigration()
                .addCallback(object : Callback() {
                    override fun onCreate(sqlDb: SupportSQLiteDatabase) {
                        super.onCreate(sqlDb)
                        CoroutineScope(Dispatchers.IO).launch {
                            seedInitialData(db)
                        }
                    }
                })
                .build()
            return db
        }

        private suspend fun seedInitialData(db: AppDatabase) {
            db.contactDao().insert(
                ContactEntity(
                    name = TEST_LINE_NAME,
                    phone = TEST_LINE_PHONE,
                    subtitle = TEST_LINE_SUBTITLE,
                    isFavorite = true,
                    avatarColorIndex = 0,
                    useStudioAvatar = true
                )
            )
        }
    }
}
