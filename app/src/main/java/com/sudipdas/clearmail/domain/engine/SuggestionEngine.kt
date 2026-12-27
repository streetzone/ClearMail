package com.sudipdas.clearmail.domain.engine

import com.sudipdas.clearmail.data.model.FilterRule
import com.sudipdas.clearmail.data.model.InboxMessage
import com.sudipdas.clearmail.data.model.RuleType
import com.sudipdas.clearmail.data.model.SenderStat
import com.sudipdas.clearmail.data.model.SmartSuggestion

/**
 * Generates actionable smart suggestions based on sender frequency,
 * unsubscribe headers, and user keep/trash history.
 */
object SuggestionEngine {

    fun generate(
        messages: List<InboxMessage>,
        stats: List<SenderStat>,
        existingRules: List<FilterRule>
    ): List<SmartSuggestion> {
        val suggestions = mutableListOf<SmartSuggestion>()
        val ruledSenders = existingRules.map { it.value.lowercase() }.toSet()

        stats.forEach { stat ->
            val senderLower = stat.senderAddress.lowercase()
            if (ruledSenders.any { senderLower.contains(it) }) return@forEach

            val senderMsgs = messages.filter { it.senderAddress.equals(stat.senderAddress, ignoreCase = true) }
            val hasOtpOrFinance = senderMsgs.any { it.categoryTag == "OTP" || it.categoryTag == "Finance" || it.categoryTag == "Work" }

            when {
                // High-frequency promo / ignored sender -> BlackHole suggestion
                (stat.receivedCount >= 4 || stat.hasUnsubscribe) && !hasOtpOrFinance && stat.repliedCount == 0 -> {
                    suggestions += SmartSuggestion(
                        id = "block_${stat.senderAddress}",
                        senderAddress = stat.senderAddress,
                        source = stat.source,
                        title = "Block ${stat.displayName}",
                        reason = "Sent ${stat.receivedCount} messages with no replies" +
                            if (stat.hasUnsubscribe) " and carries an Unsubscribe header." else ".",
                        recommendedAction = RuleType.BLOCK_BLACKHOLE
                    )
                }

                // Frequent Finance / OTP / Alert sender -> Keep Newest rule suggestion
                hasOtpOrFinance && senderMsgs.size >= 3 -> {
                    suggestions += SmartSuggestion(
                        id = "newest_${stat.senderAddress}",
                        senderAddress = stat.senderAddress,
                        source = stat.source,
                        title = "Keep Newest from ${stat.displayName}",
                        reason = "${senderMsgs.size} recurring ${senderMsgs.firstOrNull()?.categoryTag ?: "alert"} messages. Keep only the latest 1 automatically.",
                        recommendedAction = RuleType.KEEP_NEWEST
                    )
                }

                // Important low-noise sender -> VIP suggestion
                hasOtpOrFinance && stat.trashedCount == 0 -> {
                    suggestions += SmartSuggestion(
                        id = "vip_${stat.senderAddress}",
                        senderAddress = stat.senderAddress,
                        source = stat.source,
                        title = "Mark ${stat.displayName} as VIP",
                        reason = "Contains ${senderMsgs.firstOrNull()?.categoryTag ?: "important"} updates. Add to VIP for instant priority alerts.",
                        recommendedAction = RuleType.VIP
                    )
                }
            }
        }

        return suggestions.take(12)
    }
}
