package com.sudipdas.clearmail.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "clearmail_settings")

data class AppSettings(
    val connectedEmail: String = "",
    val oauthAccessToken: String = "",
    val permanentDeleteMode: Boolean = false,
    val smsFullHandlerEnabled: Boolean = false,
    val scanIntervalMinutes: Int = 15,
    val urgentAlertsEnabled: Boolean = true,
    val otpCopyNotification: Boolean = true,
    val autoCleanOldOtpHours: Int = 24,
    val dailyBulkLimit: Int = 250,
    val sentTodayCount: Int = 0,
    val bulkMinDelaySec: Int = 8,
    val bulkMaxDelaySec: Int = 28,
    val batchCoolingSize: Int = 12,
    val batchCoolingMinSec: Int = 60,
    val batchCoolingMaxSec: Int = 180,
    val githubRepoSlug: String = "streetzone/ClearMail",
    val latestKnownVersion: String = "",
    val updateBadgeVisible: Boolean = false,
    val onboardingCompleted: Boolean = false
)

class ClearMailPrefs(private val context: Context) {

    private object Keys {
        val CONNECTED_EMAIL = stringPreferencesKey("connected_email")
        val OAUTH_TOKEN = stringPreferencesKey("oauth_token")
        val PERMANENT_DELETE = booleanPreferencesKey("permanent_delete")
        val SMS_FULL_HANDLER = booleanPreferencesKey("sms_full_handler")
        val SCAN_INTERVAL = intPreferencesKey("scan_interval_min")
        val URGENT_ALERTS = booleanPreferencesKey("urgent_alerts")
        val OTP_COPY = booleanPreferencesKey("otp_copy")
        val OTP_CLEAN_HOURS = intPreferencesKey("otp_clean_hours")
        val DAILY_BULK_LIMIT = intPreferencesKey("daily_bulk_limit")
        val SENT_TODAY = intPreferencesKey("sent_today_count")
        val MIN_DELAY = intPreferencesKey("bulk_min_delay")
        val MAX_DELAY = intPreferencesKey("bulk_max_delay")
        val BATCH_SIZE = intPreferencesKey("batch_cooling_size")
        val COOL_MIN = intPreferencesKey("batch_cooling_min")
        val COOL_MAX = intPreferencesKey("batch_cooling_max")
        val GITHUB_REPO = stringPreferencesKey("github_repo_slug")
        val LATEST_VERSION = stringPreferencesKey("latest_known_version")
        val UPDATE_BADGE = booleanPreferencesKey("update_badge_visible")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { p ->
        AppSettings(
            connectedEmail = p[Keys.CONNECTED_EMAIL] ?: "",
            oauthAccessToken = p[Keys.OAUTH_TOKEN] ?: "",
            permanentDeleteMode = p[Keys.PERMANENT_DELETE] ?: false,
            smsFullHandlerEnabled = p[Keys.SMS_FULL_HANDLER] ?: false,
            scanIntervalMinutes = p[Keys.SCAN_INTERVAL] ?: 15,
            urgentAlertsEnabled = p[Keys.URGENT_ALERTS] ?: true,
            otpCopyNotification = p[Keys.OTP_COPY] ?: true,
            autoCleanOldOtpHours = p[Keys.OTP_CLEAN_HOURS] ?: 24,
            dailyBulkLimit = p[Keys.DAILY_BULK_LIMIT] ?: 250,
            sentTodayCount = p[Keys.SENT_TODAY] ?: 0,
            bulkMinDelaySec = p[Keys.MIN_DELAY] ?: 8,
            bulkMaxDelaySec = p[Keys.MAX_DELAY] ?: 28,
            batchCoolingSize = p[Keys.BATCH_SIZE] ?: 12,
            batchCoolingMinSec = p[Keys.COOL_MIN] ?: 60,
            batchCoolingMaxSec = p[Keys.COOL_MAX] ?: 180,
            githubRepoSlug = p[Keys.GITHUB_REPO] ?: "streetzone/ClearMail",
            latestKnownVersion = p[Keys.LATEST_VERSION] ?: "",
            updateBadgeVisible = p[Keys.UPDATE_BADGE] ?: false,
            onboardingCompleted = p[Keys.ONBOARDING_DONE] ?: false
        )
    }

    suspend fun update(transform: (AppSettings) -> AppSettings) {
        context.dataStore.edit { p ->
            val current = AppSettings(
                connectedEmail = p[Keys.CONNECTED_EMAIL] ?: "",
                oauthAccessToken = p[Keys.OAUTH_TOKEN] ?: "",
                permanentDeleteMode = p[Keys.PERMANENT_DELETE] ?: false,
                smsFullHandlerEnabled = p[Keys.SMS_FULL_HANDLER] ?: false,
                scanIntervalMinutes = p[Keys.SCAN_INTERVAL] ?: 15,
                urgentAlertsEnabled = p[Keys.URGENT_ALERTS] ?: true,
                otpCopyNotification = p[Keys.OTP_COPY] ?: true,
                autoCleanOldOtpHours = p[Keys.OTP_CLEAN_HOURS] ?: 24,
                dailyBulkLimit = p[Keys.DAILY_BULK_LIMIT] ?: 250,
                sentTodayCount = p[Keys.SENT_TODAY] ?: 0,
                bulkMinDelaySec = p[Keys.MIN_DELAY] ?: 8,
                bulkMaxDelaySec = p[Keys.MAX_DELAY] ?: 28,
                batchCoolingSize = p[Keys.BATCH_SIZE] ?: 12,
                batchCoolingMinSec = p[Keys.COOL_MIN] ?: 60,
                batchCoolingMaxSec = p[Keys.COOL_MAX] ?: 180,
                githubRepoSlug = p[Keys.GITHUB_REPO] ?: "streetzone/ClearMail",
                latestKnownVersion = p[Keys.LATEST_VERSION] ?: "",
                updateBadgeVisible = p[Keys.UPDATE_BADGE] ?: false,
                onboardingCompleted = p[Keys.ONBOARDING_DONE] ?: false
            )
            val next = transform(current)
            p[Keys.CONNECTED_EMAIL] = next.connectedEmail
            p[Keys.OAUTH_TOKEN] = next.oauthAccessToken
            p[Keys.PERMANENT_DELETE] = next.permanentDeleteMode
            p[Keys.SMS_FULL_HANDLER] = next.smsFullHandlerEnabled
            p[Keys.SCAN_INTERVAL] = next.scanIntervalMinutes
            p[Keys.URGENT_ALERTS] = next.urgentAlertsEnabled
            p[Keys.OTP_COPY] = next.otpCopyNotification
            p[Keys.OTP_CLEAN_HOURS] = next.autoCleanOldOtpHours
            p[Keys.DAILY_BULK_LIMIT] = next.dailyBulkLimit
            p[Keys.SENT_TODAY] = next.sentTodayCount
            p[Keys.MIN_DELAY] = next.bulkMinDelaySec
            p[Keys.MAX_DELAY] = next.bulkMaxDelaySec
            p[Keys.BATCH_SIZE] = next.batchCoolingSize
            p[Keys.COOL_MIN] = next.batchCoolingMinSec
            p[Keys.COOL_MAX] = next.batchCoolingMaxSec
            p[Keys.GITHUB_REPO] = next.githubRepoSlug
            p[Keys.LATEST_VERSION] = next.latestKnownVersion
            p[Keys.UPDATE_BADGE] = next.updateBadgeVisible
            p[Keys.ONBOARDING_DONE] = next.onboardingCompleted
        }
    }
}
