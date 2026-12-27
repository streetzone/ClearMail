package com.sudipdas.clearmail.domain.engine

import com.sudipdas.clearmail.data.model.FilterRule
import com.sudipdas.clearmail.data.model.InboxMessage
import com.sudipdas.clearmail.data.model.MessageSource
import com.sudipdas.clearmail.data.model.PriorityBucket
import com.sudipdas.clearmail.data.model.RuleType
import com.sudipdas.clearmail.data.model.SenderStat

/**
 * 100% On-Device Metadata-First Scoring Engine.
 * Assigns every Gmail message and SMS a 0..100 priority score.
 */
object ScoringEngine {

    private val defaultUrgentKeywords = listOf(
        "otp", "verification code", "one time password", "bank", "debited", "credited",
        "upi", "neft", "imps", "invoice", "receipt", "order confirmed", "shipped",
        "out for delivery", "interview", "offer letter", "salary", "appointment",
        "flight", "pnr", "train", "bill due", "urgent", "security alert", "password reset"
    )

    private val defaultJunkKeywords = listOf(
        "unsubscribe", "sale", "discount", "off today", "flash deal", "coupon",
        "promo", "offer expires", "limited time", "win cash", "jackpot", "lottery",
        "claim reward", "free gift", "newsletter", "digest", "special offer", "flat 50%"
    )

    private val otpRegex = Regex("\\b(\\d{4,8})\\b")
    private val telemarketerPrefixRegex = Regex("^[A-Z]{2}-[A-Z0-9]{4,8}$")

    fun extractOtp(text: String): String? {
        val lower = text.lowercase()
        val hasOtpWord = lower.contains("otp") || lower.contains("code") ||
            lower.contains("verification") || lower.contains("passcode")
        if (!hasOtpWord) return null
        return otpRegex.find(text)?.groupValues?.getOrNull(1)
    }

    fun detectCategory(msg: InboxMessage): String {
        val text = "${msg.subject} ${msg.snippet} ${msg.senderAddress}".lowercase()
        return when {
            extractOtp(text) != null -> "OTP"
            text.contains("bank") || text.contains("debited") || text.contains("credited") ||
                text.contains("upi") || text.contains("statement") || text.contains("bill") -> "Finance"
            text.contains("shipped") || text.contains("delivered") || text.contains("order") ||
                text.contains("pnr") || text.contains("flight") || text.contains("train") -> "Travel/Order"
            text.contains("interview") || text.contains("offer") && text.contains("letter") ||
                text.contains("client") || text.contains("github") || text.contains("project") -> "Work"
            msg.isPromoCategory || msg.hasUnsubscribeHeader ||
                defaultJunkKeywords.any { text.contains(it) } -> "Promo"
            else -> "General"
        }
    }

    fun score(
        message: InboxMessage,
        rules: List<FilterRule>,
        senderStat: SenderStat?
    ): InboxMessage {
        var score = 50
        val reasons = mutableListOf<String>()
        val senderLower = message.senderAddress.lowercase()
        val textLower = "${message.subject} ${message.snippet}".lowercase()
        val applicableRules = rules.filter {
            (message.source == MessageSource.GMAIL && it.appliesToGmail) ||
                (message.source == MessageSource.SMS && it.appliesToSms)
        }

        // 1. BlackHole / Block check (highest priority override)
        val isBlocked = applicableRules.any {
            it.type == RuleType.BLOCK_BLACKHOLE && senderLower.contains(it.value.lowercase())
        }
        if (isBlocked) {
            return message.copy(
                score = 0,
                bucket = PriorityBucket.JUNK,
                categoryTag = "Blocked",
                otpCode = extractOtp("${message.subject} ${message.snippet}"),
                scoreReasons = "BlackHole rule"
            )
        }

        // 2. VIP / Whitelist check
        val isVip = applicableRules.any {
            it.type == RuleType.VIP && senderLower.contains(it.value.lowercase())
        }
        if (isVip) {
            score += 45
            reasons += "VIP sender (+45)"
        }

        // 3. Custom & Default Urgent Keywords
        val customUrgent = applicableRules
            .filter { it.type == RuleType.KEYWORD_URGENT }
            .map { it.value.lowercase() }
        val urgentMatch = (customUrgent + defaultUrgentKeywords).firstOrNull { textLower.contains(it) }
        if (urgentMatch != null) {
            score += 30
            reasons += "Urgent keyword '$urgentMatch' (+30)"
        }

        // 4. Custom & Default Junk Keywords
        val customJunk = applicableRules
            .filter { it.type == RuleType.KEYWORD_JUNK }
            .map { it.value.lowercase() }
        val junkMatch = (customJunk + defaultJunkKeywords).firstOrNull { textLower.contains(it) }
        if (junkMatch != null) {
            score -= 22
            reasons += "Promo/junk keyword '$junkMatch' (-22)"
        }

        // 5. Metadata Promo / Unsubscribe Signals
        if (message.hasUnsubscribeHeader) {
            score -= 20
            reasons += "List-Unsubscribe header (-20)"
        }
        if (message.isPromoCategory) {
            score -= 15
            reasons += "Promotions category (-15)"
        }
        if (message.source == MessageSource.SMS &&
            telemarketerPrefixRegex.matches(message.senderAddress.uppercase()) &&
            extractOtp("${message.subject} ${message.snippet}") == null
        ) {
            score -= 18
            reasons += "SMS promo header (-18)"
        }

        // 6. Sender Frequency & Engagement Ratio
        if (senderStat != null) {
            if (senderStat.receivedCount >= 5 && senderStat.repliedCount == 0 && senderStat.keptCount == 0) {
                score -= 20
                reasons += "High frequency, no replies (${senderStat.receivedCount}x) (-20)"
            }
            if (senderStat.trashedCount >= 3) {
                score -= 15
                reasons += "Previously trashed ${senderStat.trashedCount}x (-15)"
            }
            if (senderStat.repliedCount > 0 || senderStat.keptCount >= 2) {
                score += 18
                reasons += "Engaged sender (+18)"
            }
        }

        val finalScore = score.coerceIn(0, 100)
        val bucket = when {
            finalScore >= 65 -> PriorityBucket.URGENT
            finalScore >= 35 -> PriorityBucket.NORMAL
            else -> PriorityBucket.JUNK
        }

        return message.copy(
            score = finalScore,
            bucket = bucket,
            categoryTag = detectCategory(message),
            otpCode = extractOtp("${message.subject} ${message.snippet}"),
            scoreReasons = reasons.joinToString(" • ").ifEmpty { "Standard metadata baseline" }
        )
    }
}
