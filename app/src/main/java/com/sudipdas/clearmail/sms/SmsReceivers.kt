package com.sudipdas.clearmail.sms

import android.app.Service
import android.content.BroadcastReceiver
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.IBinder
import android.provider.Telephony
import android.widget.Toast
import com.sudipdas.clearmail.data.db.ClearMailDatabase
import com.sudipdas.clearmail.data.model.InboxMessage
import com.sudipdas.clearmail.data.model.MessageSource
import com.sudipdas.clearmail.data.model.PriorityBucket
import com.sudipdas.clearmail.domain.engine.ScoringEngine
import com.sudipdas.clearmail.domain.worker.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Companion-mode real-time SMS scorer. Fires high-priority notification
 * for Urgent / OTP / Bank messages and adds a 1-tap Copy OTP action.
 */
class SmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return
        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        if (messages.isEmpty()) return

        val sender = messages.first().originatingAddress ?: "Unknown"
        val body = messages.joinToString(separator = "") { it.messageBody ?: "" }
        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = ClearMailDatabase.getInstance(context)
                val rules = db.ruleDao().getRulesOnce()
                val raw = InboxMessage(
                    id = "sms_live_${System.currentTimeMillis()}",
                    source = MessageSource.SMS,
                    senderAddress = sender,
                    senderName = sender,
                    subject = if (body.length > 42) body.take(42) + "..." else body,
                    snippet = body,
                    timestampMillis = System.currentTimeMillis(),
                    sizeBytes = body.toByteArray().size.toLong(),
                    isUnread = true
                )
                val scored = ScoringEngine.score(raw, rules, null)
                db.inboxDao().upsert(scored)

                if (scored.bucket == PriorityBucket.URGENT || scored.otpCode != null) {
                    NotificationHelper.showUrgentAlert(
                        context = context,
                        id = (System.currentTimeMillis() % 10000).toInt(),
                        title = if (scored.otpCode != null) "OTP from $sender" else "Urgent SMS: $sender",
                        body = body,
                        otpCode = scored.otpCode
                    )
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}

class OtpCopyReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val code = intent.getStringExtra("otp_code") ?: return
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("ClearMail OTP", code))
        Toast.makeText(context, "OTP $code copied", Toast.LENGTH_SHORT).show()
    }
}

/** Required stubs to allow optional Default SMS App (ROLE_SMS) mode. */
class SmsDeliverReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) = Unit
}

class MmsDeliverReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) = Unit
}

class HeadlessSmsSendService : Service() {
    override fun onBind(intent: Intent?): IBinder? = null
}
