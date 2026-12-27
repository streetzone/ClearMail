package com.sudipdas.clearmail.data.db

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.sudipdas.clearmail.data.model.CampaignRecipient
import com.sudipdas.clearmail.data.model.CampaignStatus
import com.sudipdas.clearmail.data.model.FilterRule
import com.sudipdas.clearmail.data.model.InboxMessage
import com.sudipdas.clearmail.data.model.MailTemplate
import com.sudipdas.clearmail.data.model.SenderStat
import com.sudipdas.clearmail.data.model.SmartSuggestion
import kotlinx.coroutines.flow.Flow

@Dao
interface InboxDao {
    @Query("SELECT * FROM inbox_messages WHERE isTrashed = 0 ORDER BY timestampMillis DESC")
    fun observeActiveMessages(): Flow<List<InboxMessage>>

    @Query("SELECT * FROM inbox_messages WHERE isTrashed = 0")
    suspend fun getActiveMessagesOnce(): List<InboxMessage>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<InboxMessage>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: InboxMessage)

    @Query("UPDATE inbox_messages SET isTrashed = 1 WHERE id IN (:ids)")
    suspend fun markTrashed(ids: List<String>)

    @Query("UPDATE inbox_messages SET isTrashed = 0 WHERE id IN (:ids)")
    suspend fun restoreFromTrash(ids: List<String>)

    @Query("DELETE FROM inbox_messages WHERE id IN (:ids)")
    suspend fun deletePermanently(ids: List<String>)

    @Query("DELETE FROM inbox_messages")
    suspend fun clearAll()
}

@Dao
interface RuleDao {
    @Query("SELECT * FROM filter_rules ORDER BY createdAt DESC")
    fun observeRules(): Flow<List<FilterRule>>

    @Query("SELECT * FROM filter_rules")
    suspend fun getRulesOnce(): List<FilterRule>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRule(rule: FilterRule)

    @Query("DELETE FROM filter_rules WHERE id = :id")
    suspend fun deleteRule(id: Long)
}

@Dao
interface SenderStatDao {
    @Query("SELECT * FROM sender_stats ORDER BY receivedCount DESC")
    fun observeStats(): Flow<List<SenderStat>>

    @Query("SELECT * FROM sender_stats")
    suspend fun getStatsOnce(): List<SenderStat>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(stats: List<SenderStat>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(stat: SenderStat)
}

@Dao
interface SuggestionDao {
    @Query("SELECT * FROM smart_suggestions WHERE dismissed = 0 ORDER BY createdAt DESC")
    fun observeActive(): Flow<List<SmartSuggestion>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<SmartSuggestion>)

    @Query("UPDATE smart_suggestions SET dismissed = 1 WHERE id = :id")
    suspend fun dismiss(id: String)
}

@Dao
interface CampaignDao {
    @Query("SELECT * FROM campaign_recipients ORDER BY id ASC")
    fun observeRecipients(): Flow<List<CampaignRecipient>>

    @Query("SELECT * FROM campaign_recipients WHERE status = :status ORDER BY id ASC")
    suspend fun getByStatus(status: CampaignStatus): List<CampaignRecipient>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecipient(recipient: CampaignRecipient)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecipients(list: List<CampaignRecipient>)

    @Query("UPDATE campaign_recipients SET status = :status, errorMessage = :error, sentAtMillis = :sentAt WHERE id = :id")
    suspend fun updateStatus(id: Long, status: CampaignStatus, error: String? = null, sentAt: Long? = null)

    @Query("DELETE FROM campaign_recipients WHERE id = :id")
    suspend fun deleteRecipient(id: Long)

    @Query("DELETE FROM campaign_recipients")
    suspend fun clearRecipients()

    @Query("SELECT * FROM mail_templates ORDER BY updatedAt DESC")
    fun observeTemplates(): Flow<List<MailTemplate>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveTemplate(template: MailTemplate)

    @Query("DELETE FROM mail_templates WHERE id = :id")
    suspend fun deleteTemplate(id: Long)
}

@Database(
    entities = [
        InboxMessage::class,
        FilterRule::class,
        SenderStat::class,
        SmartSuggestion::class,
        CampaignRecipient::class,
        MailTemplate::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ClearMailDatabase : RoomDatabase() {
    abstract fun inboxDao(): InboxDao
    abstract fun ruleDao(): RuleDao
    abstract fun senderStatDao(): SenderStatDao
    abstract fun suggestionDao(): SuggestionDao
    abstract fun campaignDao(): CampaignDao

    companion object {
        @Volatile
        private var INSTANCE: ClearMailDatabase? = null

        fun getInstance(context: Context): ClearMailDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ClearMailDatabase::class.java,
                    "clearmail_local.db"
                ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
        }
    }
}
