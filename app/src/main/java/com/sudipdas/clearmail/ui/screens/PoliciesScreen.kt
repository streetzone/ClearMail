package com.sudipdas.clearmail.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sudipdas.clearmail.core.icons.ClearMailIcons
import com.sudipdas.clearmail.core.theme.ObsidianColors
import com.sudipdas.clearmail.ui.components.GlassCard

@Composable
fun PoliciesScreen(onBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().background(ObsidianColors.Background)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                ClearMailIcons.ArrowBack,
                contentDescription = "Back",
                tint = ObsidianColors.TextPrimary,
                modifier = Modifier.size(24.dp).clickable { onBack() }
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text("Policies, Privacy & Legal", style = MaterialTheme.typography.headlineMedium, color = ObsidianColors.TextPrimary)
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                PolicyCard(
                    title = "1. Privacy Policy (100% On-Device)",
                    body = "ClearMail (CM) runs entirely on your local Android device. We do NOT operate any external backend server, analytics tracker, or cloud database. All scoring rules, sender frequency logs, VIP/BlackHole lists, mail merge templates, and recipient lists are stored locally inside your phone's Room database and DataStore preferences."
                )
            }
            item {
                PolicyCard(
                    title = "2. Google API Limited Use Disclosure",
                    body = "When you connect your Google account, ClearMail accesses Gmail solely via Google's official REST API v1 directly from your device to:\n• Read message metadata (sender, subject, date, size, unsubscribe header) for local priority scoring.\n• Move unwanted messages to Trash or permanently delete them when you confirm.\n• Create auto-filters inside your Gmail account when you use BlackHole.\n• Send individualized bulk emails you explicitly queue.\n\nWe never sell, share, transfer, or use Gmail data for advertising or AI model training."
                )
            }
            item {
                PolicyCard(
                    title = "3. Permissions Explainer",
                    body = "• READ_SMS & RECEIVE_SMS: Used locally to score incoming SMS, detect OTP codes for 1-tap copy, and identify spam headers.\n• Default SMS App (Optional ROLE_SMS): Android only permits deleting SMS from the system inbox when an app holds the Default SMS role. You can use ClearMail in Companion Mode without changing your default app.\n• POST_NOTIFICATIONS: Delivers urgent email/SMS alerts and GitHub release notifications.\n• REQUEST_INSTALL_PACKAGES: Required only so the built-in GitHub Auto-Updater can install new APK versions you approve."
                )
            }
            item {
                PolicyCard(
                    title = "4. Terms of Use & Anti-Spam Policy",
                    body = "ClearMail's Personalized Bulk Mail (Mail Merge) module is intended solely for legitimate personal, client, or business communication with recipients who expect your message. Users are responsible for complying with applicable email laws, Gmail's daily sending limits (~500/day for free Gmail), and anti-spam regulations. Randomized delays and batch cooling pauses are provided to maintain healthy sending pacing."
                )
            }
            item {
                PolicyCard(
                    title = "5. Data Safety & Deletion",
                    body = "You may disconnect your Gmail token or clear ClearMail's app storage at any time from Android Settings to instantly erase all local rules, history, and templates. No copy of your data exists on any remote server."
                )
            }
            item {
                PolicyCard(
                    title = "6. Open-Source Libraries & Credits",
                    body = "Built with Kotlin, Jetpack Compose, Material 3, Room, DataStore, WorkManager, Retrofit, OkHttp, Gson, and Google Play Services Auth (Apache 2.0 / MIT licenses).\n\nCreated and maintained by Sudip Das (github.com/sudip9933das)."
                )
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun PolicyCard(title: String, body: String) {
    GlassCard {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = ObsidianColors.EmeraldGlow)
            Text(body, style = MaterialTheme.typography.bodySmall, color = ObsidianColors.TextSecondary)
        }
    }
}
