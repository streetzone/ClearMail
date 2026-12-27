package com.sudipdas.clearmail.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class MessageSource { GMAIL, SMS }

enum class PriorityBucket { URGENT, NORMAL, JUNK }

enum class RuleType { VIP, BLOCK_BLACKHOLE, KEYWORD_URGENT, KEYWORD_JUNK, KEEP_NEWEST }

enum class CampaignStatus { PENDING, SENT, FAILED, PAUSED }

@Entity(tableName = "inbox_messages")
data class InboxMessage(
    @PrimaryKey val id: String,
    val source: MessageSource,
    val senderAddress: String,
    val senderName: String,
    val subject: String,
    val snippet: String,
    val timestampMillis: Long,
    val sizeBytes: Long = 0L,
    val hasUnsubscribeHeader: Boolean = false,
    val unsubscribeUrl: String? = null,
    val isPromoCategory: Boolean = false,
    val isUnread: Boolean = true,
    val categoryTag: String = "General",
    val otpCode: String? = null,
    val score: Int = 50,
    val bucket: PriorityBucket = PriorityBucket.NORMAL,
    val scoreReasons: String = "",
    val isTrashed: Boolean = false
)

@Entity(tableName = "filter_rules")
data class FilterRule(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: RuleType,
    val value: String,
    val label: String = "",
    val appliesToGmail: Boolean = true,
    val appliesToSms: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "sender_stats")
data class SenderStat(
    @PrimaryKey val senderAddress: String,
    val source: MessageSource,
    val displayName: String,
    val receivedCount: Int = 0,
    val trashedCount: Int = 0,
    val keptCount: Int = 0,
    val repliedCount: Int = 0,
    val hasUnsubscribe: Boolean = false,
    val lastSeenMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "smart_suggestions")
data class SmartSuggestion(
    @PrimaryKey val id: String,
    val senderAddress: String,
    val source: MessageSource,
    val title: String,
    val reason: String,
    val recommendedAction: RuleType,
    val dismissed: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "campaign_recipients")
data class CampaignRecipient(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val email: String,
    val variablesJson: String, // e.g., JSON map of {"name":"Rahul","company":"Apex"}
    val status: CampaignStatus = CampaignStatus.PENDING,
    val errorMessage: String? = null,
    val sentAtMillis: Long? = null
)

@Entity(tableName = "mail_templates")
data class MailTemplate(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val subject: String,
    val body: String,
    val updatedAt: Long = System.currentTimeMillis()
)

data class SenderBundle(
    val senderAddress: String,
    val senderName: String,
    val source: MessageSource,
    val count: Int,
    val totalSizeBytes: Long,
    val avgScore: Int,
    val hasUnsubscribe: Boolean,
    val messages: List<InboxMessage>
)

data class UpdateInfo(
    val latestVersion: String,
    val releaseTitle: String,
    val releaseNotes: String,
    val apkDownloadUrl: String?,
    val htmlUrl: String,
    val isUpdateAvailable: Boolean
)
