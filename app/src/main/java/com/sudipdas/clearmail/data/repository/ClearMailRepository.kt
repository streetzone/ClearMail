package com.sudipdas.clearmail.data.repository

import android.content.Context
import com.sudipdas.clearmail.data.db.ClearMailDatabase
import com.sudipdas.clearmail.data.model.CampaignRecipient
import com.sudipdas.clearmail.data.model.CampaignStatus
import com.sudipdas.clearmail.data.model.FilterRule
import com.sudipdas.clearmail.data.model.InboxMessage
import com.sudipdas.clearmail.data.model.MailTemplate
import com.sudipdas.clearmail.data.model.MessageSource
import com.sudipdas.clearmail.data.model.RuleType
import com.sudipdas.clearmail.data.model.SenderBundle
import com.sudipdas.clearmail.data.model.SenderStat
import com.sudipdas.clearmail.data.model.SmartSuggestion
import com.sudipdas.clearmail.data.prefs.ClearMailPrefs
import com.sudipdas.clearmail.data.remote.GmailApiService
import com.sudipdas.clearmail.data.remote.GmailFilterAction
import com.sudipdas.clearmail.data.remote.GmailFilterCriteria
import com.sudipdas.clearmail.data.remote.GmailFilterRequest
import com.sudipdas.clearmail.data.remote.GmailSendRequest
import com.sudipdas.clearmail.domain.engine.ScoringEngine
import com.sudipdas.clearmail.domain.engine.SuggestionEngine
import com.sudipdas.clearmail.domain.engine.TemplateEngine
import com.sudipdas.clearmail.sms.SmsReader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class ClearMailRepository(
    private val context: Context,
    private val db: ClearMailDatabase = ClearMailDatabase.getInstance(context),
    val prefs: ClearMailPrefs = ClearMailPrefs(context),
    private val gmailApi: GmailApiService = GmailApiService.create()
) {
    val activeMessages: Flow<List<InboxMessage>> = db.inboxDao().observeActiveMessages()
    val rules: Flow<List<FilterRule>> = db.ruleDao().observeRules()
    val senderStats: Flow<List<SenderStat>> = db.senderStatDao().observeStats()
    val suggestions: Flow<List<SmartSuggestion>> = db.suggestionDao().observeActive()
    val recipients: Flow<List<CampaignRecipient>> = db.campaignDao().observeRecipients()
    val templates: Flow<List<MailTemplate>> = db.campaignDao().observeTemplates()

    suspend fun seedDemoDataIfEmpty() = withContext(Dispatchers.IO) {
        if (db.inboxDao().getActiveMessagesOnce().isNotEmpty()) return@withContext

        val now = System.currentTimeMillis()
        val hour = 3_600_000L
        val sampleRules = listOf(
            FilterRule(type = RuleType.VIP, value = "alerts@hdfcbank.net", label = "HDFC Bank"),
            FilterRule(type = RuleType.KEYWORD_URGENT, value = "interview", label = "Job Alerts"),
            FilterRule(type = RuleType.KEYWORD_JUNK, value = "flash sale", label = "Promo Filter")
        )
        sampleRules.forEach { db.ruleDao().insertRule(it) }

        val sampleMsgs = listOf(
            InboxMessage("gm_1", MessageSource.GMAIL, "alerts@hdfcbank.net", "HDFC Bank Alerts", "Rs. 4,500 debited via UPI", "Your account ending 4821 was debited by Rs. 4,500. Ref #99821.", now - 1 * hour, 45_000L, isUnread = true),
            InboxMessage("gm_2", MessageSource.GMAIL, "noreply@github.com", "GitHub", "Security alert: New sign-in", "A new login was detected for sudip9933das from West Bengal, India.", now - 2 * hour, 62_000L, isUnread = true),
            InboxMessage("gm_3", MessageSource.GMAIL, "deals@megastore.in", "MegaStore Deals", "Flash Sale! Flat 50% off today", "Limited time coupon inside! Unsubscribe anytime.", now - 3 * hour, 6_400_000L, hasUnsubscribeHeader = true, isPromoCategory = true),
            InboxMessage("gm_4", MessageSource.GMAIL, "deals@megastore.in", "MegaStore Deals", "Special Offer expires midnight", "Claim reward & free gift on electronics.", now - 8 * hour, 5_800_000L, hasUnsubscribeHeader = true, isPromoCategory = true),
            InboxMessage("gm_5", MessageSource.GMAIL, "deals@megastore.in", "MegaStore Deals", "Weekend Digest Newsletter", "Top trending offers just for you.", now - 28 * hour, 1_200_000L, hasUnsubscribeHeader = true, isPromoCategory = true),
            InboxMessage("gm_6", MessageSource.GMAIL, "deals@megastore.in", "MegaStore Deals", "Clearance Promo: Win cash vouchers", "Don't miss our weekly promo blast.", now - 48 * hour, 900_000L, hasUnsubscribeHeader = true, isPromoCategory = true),
            InboxMessage("gm_7", MessageSource.GMAIL, "hr@techstudio.io", "TechStudio Careers", "Interview schedule confirmation", "Hi Sudip, your technical interview is scheduled for tomorrow at 11 AM.", now - 5 * hour, 180_000L, isUnread = true),
            InboxMessage("sms_1", MessageSource.SMS, "VK-HDFCBK", "VK-HDFCBK", "OTP 482910 for UPI login", "Your OTP is 482910 for HDFC NetBanking verification. Do not share.", now - 30 * 60_000L, 140L, isUnread = true),
            InboxMessage("sms_2", MessageSource.SMS, "AD-MYNTRA", "AD-MYNTRA", "Flash Sale 60% OFF!", "Exclusive promo code SALE60 valid only today. Shop now.", now - 4 * hour, 120L, isPromoCategory = true),
            InboxMessage("sms_3", MessageSource.SMS, "AD-MYNTRA", "AD-MYNTRA", "Final call: Coupon expires", "Flat discount on winter wear. Unsubscribe via app.", now - 16 * hour, 120L, isPromoCategory = true),
            InboxMessage("sms_4", MessageSource.SMS, "VM-FLIPKT", "VM-FLIPKT", "Out for delivery today", "Your order #OD44219 is out for delivery. Share OTP 7742 with agent.", now - 6 * hour, 130L, isUnread = true)
        )

        val defaultTemplates = listOf(
            MailTemplate(
                name = "Client Follow-Up",
                subject = "Quick update regarding {{project}} for {{company}}",
                body = "Hi {{name}},\n\nHope you're doing well. I wanted to share a quick update on {{project}} for {{company}}. Please let me know a good time to connect on {{date}}.\n\nBest regards,\nSudip Das"
            ),
            MailTemplate(
                name = "Invoice Reminder",
                subject = "Invoice reminder: {{invoice_id}} ({{amount}})",
                body = "Hello {{name}},\n\nThis is a friendly reminder regarding invoice {{invoice_id}} for {{amount}}, due on {{date}}. Let me know if you need anything else.\n\nThanks,\nSudip Das"
            )
        )
        defaultTemplates.forEach { db.campaignDao().saveTemplate(it) }

        val sampleRecipients = listOf(
            CampaignRecipient(email = "rahul.sen@example.com", variablesJson = TemplateEngine.encodeVariables(mapOf("name" to "Rahul", "company" to "Apex Labs", "project" to "App v2", "date" to "Monday"))),
            CampaignRecipient(email = "ananya.roy@example.com", variablesJson = TemplateEngine.encodeVariables(mapOf("name" to "Ananya", "company" to "Roy Studio", "project" to "Dashboard UI", "date" to "Tuesday"))),
            CampaignRecipient(email = "kiran.das@example.com", variablesJson = TemplateEngine.encodeVariables(mapOf("name" to "Kiran", "company" to "", "project" to "API Setup", "date" to "Wednesday")))
        )
        db.campaignDao().insertRecipients(sampleRecipients)

        saveAndRescore(sampleMsgs)
    }

    suspend fun rescanAll(): String = withContext(Dispatchers.IO) {
        val settings = prefs.settingsFlow.first()
        val fetched = mutableListOf<InboxMessage>()

        // 1. Real SMS scan (if permission granted)
        if (SmsReader.hasReadPermission(context)) {
            fetched.addAll(SmsReader.readRecentSms(context, limit = 80))
        }

        // 2. Real Gmail REST API scan (if OAuth token connected)
        if (settings.oauthAccessToken.isNotBlank()) {
            try {
                val auth = "Bearer ${settings.oauthAccessToken}"
                val list = gmailApi.listMessages(auth, maxResults = 40)
                list.messages?.forEach { ref ->
                    val detail = gmailApi.getMessageMetadata(auth, ref.id)
                    val headers = detail.payload?.headers.orEmpty()
                    val fromRaw = headers.firstOrNull { it.name.equals("From", true) }?.value ?: "unknown"
                    val subject = headers.firstOrNull { it.name.equals("Subject", true) }?.value ?: "(No subject)"
                    val unsub = headers.firstOrNull { it.name.equals("List-Unsubscribe", true) }?.value
                    val emailMatch = Regex("<([^>]+)>").find(fromRaw)?.groupValues?.getOrNull(1) ?: fromRaw
                    val namePart = fromRaw.substringBefore("<").trim().ifEmpty { emailMatch }
                    val isPromo = detail.labelIds?.contains("CATEGORY_PROMOTIONS") == true
                    val isUnread = detail.labelIds?.contains("UNREAD") == true

                    fetched += InboxMessage(
                        id = "gm_${detail.id}",
                        source = MessageSource.GMAIL,
                        senderAddress = emailMatch.trim(),
                        senderName = namePart.replace("\"", ""),
                        subject = subject,
                        snippet = detail.snippet ?: "",
                        timestampMillis = detail.internalDate?.toLongOrNull() ?: System.currentTimeMillis(),
                        sizeBytes = detail.sizeEstimate ?: 0L,
                        hasUnsubscribeHeader = !unsub.isNullOrBlank(),
                        unsubscribeUrl = unsub,
                        isPromoCategory = isPromo,
                        isUnread = isUnread
                    )
                }
            } catch (e: Exception) {
                if (fetched.isEmpty()) return@withContext "Gmail sync skipped: ${e.message?.take(60)}"
            }
        }

        if (fetched.isNotEmpty()) {
            saveAndRescore(fetched)
            "Scanned ${fetched.size} messages locally"
        } else {
            val current = db.inboxDao().getActiveMessagesOnce()
            saveAndRescore(current)
            "Re-scored ${current.size} local messages"
        }
    }

    private suspend fun saveAndRescore(rawList: List<InboxMessage>) {
        val rules = db.ruleDao().getRulesOnce()
        val statsMap = db.senderStatDao().getStatsOnce().associateBy { it.senderAddress.lowercase() }.toMutableMap()

        // Update frequency counts
        val grouped = rawList.groupBy { it.senderAddress.lowercase() }
        grouped.forEach { (key, list) ->
            val existing = statsMap[key]
            val first = list.first()
            statsMap[key] = SenderStat(
                senderAddress = first.senderAddress,
                source = first.source,
                displayName = first.senderName,
                receivedCount = maxOf(existing?.receivedCount ?: 0, list.size),
                trashedCount = existing?.trashedCount ?: 0,
                keptCount = existing?.keptCount ?: 0,
                repliedCount = existing?.repliedCount ?: 0,
                hasUnsubscribe = (existing?.hasUnsubscribe == true) || list.any { it.hasUnsubscribeHeader },
                lastSeenMillis = list.maxOf { it.timestampMillis }
            )
        }

        val scored = rawList.map { msg ->
            ScoringEngine.score(msg, rules, statsMap[msg.senderAddress.lowercase()])
        }

        db.senderStatDao().upsertAll(statsMap.values.toList())
        db.inboxDao().upsertAll(scored)

        val suggestions = SuggestionEngine.generate(scored, statsMap.values.toList(), rules)
        db.suggestionDao().upsertAll(suggestions)
    }

    suspend fun buildSenderBundles(messages: List<InboxMessage>): List<SenderBundle> =
        messages.groupBy { "${it.source.name}|${it.senderAddress.lowercase()}" }
            .values
            .map { list ->
                val first = list.first()
                SenderBundle(
                    senderAddress = first.senderAddress,
                    senderName = first.senderName,
                    source = first.source,
                    count = list.size,
                    totalSizeBytes = list.sumOf { it.sizeBytes },
                    avgScore = list.map { it.score }.average().toInt(),
                    hasUnsubscribe = list.any { it.hasUnsubscribeHeader },
                    messages = list.sortedByDescending { it.timestampMillis }
                )
            }
            .sortedBy { it.avgScore }

    suspend fun trashOrDeleteMessages(messages: List<InboxMessage>): Int = withContext(Dispatchers.IO) {
        if (messages.isEmpty()) return@withContext 0
        val settings = prefs.settingsFlow.first()
        val ids = messages.map { it.id }

        if (settings.permanentDeleteMode) {
            db.inboxDao().deletePermanently(ids)
        } else {
            db.inboxDao().markTrashed(ids)
        }

        // Sync Gmail API deletions if connected
        if (settings.oauthAccessToken.isNotBlank()) {
            val auth = "Bearer ${settings.oauthAccessToken}"
            messages.filter { it.source == MessageSource.GMAIL }.forEach { msg ->
                val rawId = msg.id.removePrefix("gm_")
                try {
                    if (settings.permanentDeleteMode) {
                        gmailApi.deleteMessagePermanently(auth, rawId)
                    } else {
                        gmailApi.trashMessage(auth, rawId)
                    }
                } catch (_: Exception) {}
            }
        }

        // Sync SMS deletion if ClearMail is Default SMS App
        messages.filter { it.source == MessageSource.SMS }.forEach { msg ->
            SmsReader.deleteSystemSmsIfDefault(context, msg.id)
        }

        // Update sender trashed counts for future scoring accuracy
        val statsMap = db.senderStatDao().getStatsOnce().associateBy { it.senderAddress.lowercase() }.toMutableMap()
        messages.forEach { msg ->
            val key = msg.senderAddress.lowercase()
            val cur = statsMap[key] ?: SenderStat(msg.senderAddress, msg.source, msg.senderName)
            statsMap[key] = cur.copy(trashedCount = cur.trashedCount + 1)
        }
        db.senderStatDao().upsertAll(statsMap.values.toList())
        messages.size
    }

    suspend fun applyBlackHole(senderAddress: String, source: MessageSource, displayName: String) {
        db.ruleDao().insertRule(
            FilterRule(
                type = RuleType.BLOCK_BLACKHOLE,
                value = senderAddress,
                label = "BlackHole: $displayName",
                appliesToGmail = source == MessageSource.GMAIL,
                appliesToSms = source == MessageSource.SMS
            )
        )
        // Push server-side Gmail auto-filter if connected
        val settings = prefs.settingsFlow.first()
        if (source == MessageSource.GMAIL && settings.oauthAccessToken.isNotBlank()) {
            withContext(Dispatchers.IO) {
                try {
                    gmailApi.createFilter(
                        "Bearer ${settings.oauthAccessToken}",
                        GmailFilterRequest(
                            criteria = GmailFilterCriteria(from = senderAddress),
                            action = GmailFilterAction()
                        )
                    )
                } catch (_: Exception) {}
            }
        }
        val matching = db.inboxDao().getActiveMessagesOnce().filter {
            it.senderAddress.equals(senderAddress, ignoreCase = true)
        }
        trashOrDeleteMessages(matching)
        rescanAll()
    }

    suspend fun addRule(rule: FilterRule) {
        db.ruleDao().insertRule(rule)
        rescanAll()
    }

    suspend fun deleteRule(id: Long) {
        db.ruleDao().deleteRule(id)
        rescanAll()
    }

    suspend fun dismissSuggestion(id: String) = db.suggestionDao().dismiss(id)

    suspend fun acceptSuggestion(suggestion: SmartSuggestion) {
        db.ruleDao().insertRule(
            FilterRule(
                type = suggestion.recommendedAction,
                value = suggestion.senderAddress,
                label = suggestion.title,
                appliesToGmail = suggestion.source == MessageSource.GMAIL,
                appliesToSms = suggestion.source == MessageSource.SMS
            )
        )
        if (suggestion.recommendedAction == RuleType.BLOCK_BLACKHOLE) {
            applyBlackHole(suggestion.senderAddress, suggestion.source, suggestion.senderAddress)
        }
        db.suggestionDao().dismiss(suggestion.id)
        rescanAll()
    }

    suspend fun sendSinglePersonalizedEmail(toEmail: String, subject: String, body: String): Boolean =
        withContext(Dispatchers.IO) {
            val settings = prefs.settingsFlow.first()
            if (settings.oauthAccessToken.isBlank() || settings.connectedEmail.isBlank()) {
                // Offline preview/simulation mode succeeds gracefully
                return@withContext true
            }
            return@withContext try {
                val raw = GmailApiService.buildRawEmail(
                    fromEmail = settings.connectedEmail,
                    toEmail = toEmail,
                    subject = subject,
                    body = body
                )
                gmailApi.sendMessage(
                    "Bearer ${settings.oauthAccessToken}",
                    GmailSendRequest(raw = raw)
                )
                true
            } catch (_: Exception) {
                false
            }
        }
}
