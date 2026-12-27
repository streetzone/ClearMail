package com.sudipdas.clearmail.sms

import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Telephony
import androidx.core.content.ContextCompat
import com.sudipdas.clearmail.data.model.InboxMessage
import com.sudipdas.clearmail.data.model.MessageSource

object SmsReader {

    fun hasReadPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.READ_SMS
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun isDefaultSmsApp(context: Context): Boolean {
        return Telephony.Sms.getDefaultSmsPackage(context) == context.packageName
    }

    fun readRecentSms(context: Context, limit: Int = 80): List<InboxMessage> {
        if (!hasReadPermission(context)) return emptyList()
        val result = mutableListOf<InboxMessage>()
        val projection = arrayOf(
            Telephony.Sms._ID,
            Telephony.Sms.ADDRESS,
            Telephony.Sms.BODY,
            Telephony.Sms.DATE,
            Telephony.Sms.READ
        )
        try {
            context.contentResolver.query(
                Telephony.Sms.Inbox.CONTENT_URI,
                projection,
                null,
                null,
                "${Telephony.Sms.DATE} DESC LIMIT $limit"
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndexOrThrow(Telephony.Sms._ID)
                val addrIdx = cursor.getColumnIndexOrThrow(Telephony.Sms.ADDRESS)
                val bodyIdx = cursor.getColumnIndexOrThrow(Telephony.Sms.BODY)
                val dateIdx = cursor.getColumnIndexOrThrow(Telephony.Sms.DATE)
                val readIdx = cursor.getColumnIndexOrThrow(Telephony.Sms.READ)

                while (cursor.moveToNext()) {
                    val id = cursor.getString(idIdx)
                    val addr = cursor.getString(addrIdx) ?: "Unknown"
                    val body = cursor.getString(bodyIdx) ?: ""
                    val date = cursor.getLong(dateIdx)
                    val isRead = cursor.getInt(readIdx) == 1

                    result += InboxMessage(
                        id = "sms_$id",
                        source = MessageSource.SMS,
                        senderAddress = addr,
                        senderName = addr,
                        subject = if (body.length > 42) body.take(42) + "..." else body,
                        snippet = body,
                        timestampMillis = date,
                        sizeBytes = body.toByteArray().size.toLong(),
                        isUnread = !isRead
                    )
                }
            }
        } catch (_: Exception) {
            // Permission revoked or device restriction
        }
        return result
    }

    /**
     * Deletes an SMS from the system inbox. Succeeds only when ClearMail
     * is set as the Default SMS App (ROLE_SMS).
     */
    fun deleteSystemSmsIfDefault(context: Context, smsMessageId: String): Boolean {
        if (!isDefaultSmsApp(context)) return false
        val rawId = smsMessageId.removePrefix("sms_")
        return try {
            val rows = context.contentResolver.delete(
                Uri.parse("content://sms/$rawId"),
                null,
                null
            )
            rows > 0
        } catch (_: Exception) {
            false
        }
    }
}
