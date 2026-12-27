package com.sudipdas.clearmail.ui.screens

import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Telephony
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sudipdas.clearmail.BuildConfig
import com.sudipdas.clearmail.R
import com.sudipdas.clearmail.core.icons.ClearMailIcons
import com.sudipdas.clearmail.core.theme.ObsidianColors
import com.sudipdas.clearmail.sms.SmsReader
import com.sudipdas.clearmail.ui.components.ClearMailTopBrandBar
import com.sudipdas.clearmail.ui.components.GlassCard
import com.sudipdas.clearmail.ui.viewmodel.ClearMailViewModel

@Composable
fun SettingsScreen(
    vm: ClearMailViewModel,
    onRequestGoogleSignIn: () -> Unit,
    onRequestSmsPermission: () -> Unit,
    onOpenPolicies: () -> Unit
) {
    val context = LocalContext.current
    val settings by vm.settings.collectAsState()
    val updateInfo by vm.updateInfo.collectAsState()
    val isChecking by vm.isCheckingUpdate.collectAsState()
    val downloadProgress by vm.downloadProgress.collectAsState()

    var repoInput by remember(settings.githubRepoSlug) { mutableStateOf(settings.githubRepoSlug) }
    val isDefaultSms = SmsReader.isDefaultSmsApp(context)

    Column(modifier = Modifier.fillMaxSize().background(ObsidianColors.Background)) {
        ClearMailTopBrandBar(subtitle = "Settings, Auto-Updater & Credits")

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. GitHub In-App Auto-Updater Card
            item {
                GlassCard(
                    borderColor = if (updateInfo?.isUpdateAvailable == true) ObsidianColors.Emerald else ObsidianColors.SurfaceStroke
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(ClearMailIcons.Download, null, tint = ObsidianColors.EmeraldGlow, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("GitHub Auto-Updater", style = MaterialTheme.typography.titleMedium, color = ObsidianColors.TextPrimary)
                            }
                            Text("v${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.labelMedium, color = ObsidianColors.Cyan)
                        }

                        OutlinedTextField(
                            value = repoInput,
                            onValueChange = { repoInput = it },
                            label = { Text("GitHub Repo (owner/repo)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        if (updateInfo?.isUpdateAvailable == true) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(ObsidianColors.EmeraldDim)
                                    .padding(10.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("New release: v${updateInfo?.latestVersion}", style = MaterialTheme.typography.titleMedium, color = ObsidianColors.EmeraldGlow)
                                    Text(updateInfo?.releaseNotes?.take(140) ?: "", style = MaterialTheme.typography.bodySmall, color = ObsidianColors.TextPrimary)
                                }
                            }
                        }

                        if (downloadProgress != null) {
                            LinearProgressIndicator(
                                progress = { downloadProgress ?: 0f },
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
                                color = ObsidianColors.Emerald
                            )
                            Text("Downloading APK: ${((downloadProgress ?: 0f) * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = ObsidianColors.EmeraldGlow)
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    vm.updateSettings { it.copy(githubRepoSlug = repoInput.trim()) }
                                    vm.checkForAppUpdate(silent = false)
                                },
                                enabled = !isChecking,
                                modifier = Modifier.weight(1f)
                            ) {
                                if (isChecking) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = ObsidianColors.Emerald)
                                } else {
                                    Text("Check Updates", color = ObsidianColors.TextPrimary)
                                }
                            }
                            if (updateInfo?.isUpdateAvailable == true && !updateInfo?.apkDownloadUrl.isNullOrBlank()) {
                                Button(
                                    onClick = { vm.downloadAndInstallUpdate(updateInfo!!.apkDownloadUrl!!) },
                                    colors = ButtonDefaults.buttonColors(containerColor = ObsidianColors.Emerald, contentColor = Color(0xFF042F2E)),
                                    modifier = Modifier.weight(1f)
                                ) { Text("Install v${updateInfo?.latestVersion}", fontWeight = FontWeight.SemiBold) }
                            }
                        }
                    }
                }
            }

            // 2. Gmail & SMS Connections
            item {
                GlassCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Accounts & Permissions", style = MaterialTheme.typography.titleMedium, color = ObsidianColors.TextPrimary)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Gmail API (OAuth 2.0)", style = MaterialTheme.typography.bodyMedium, color = ObsidianColors.TextPrimary)
                                Text(
                                    settings.connectedEmail.ifBlank { "Offline demo mode (tap to connect)" },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ObsidianColors.TextSecondary
                                )
                            }
                            Button(
                                onClick = onRequestGoogleSignIn,
                                colors = ButtonDefaults.buttonColors(containerColor = ObsidianColors.SurfaceElevated)
                            ) { Text(if (settings.connectedEmail.isBlank()) "Connect" else "Switch", color = ObsidianColors.EmeraldGlow) }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("SMS Access (Companion)", style = MaterialTheme.typography.bodyMedium, color = ObsidianColors.TextPrimary)
                                Text(
                                    if (SmsReader.hasReadPermission(context)) "Granted • Live OTP & scoring active" else "Tap to grant READ_SMS & RECEIVE_SMS",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ObsidianColors.TextSecondary
                                )
                            }
                            OutlinedButton(onClick = onRequestSmsPermission) {
                                Text(if (SmsReader.hasReadPermission(context)) "Active" else "Allow", color = ObsidianColors.Cyan)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Full SMS Handler (ROLE_SMS)", style = MaterialTheme.typography.bodyMedium, color = ObsidianColors.TextPrimary)
                                Text(
                                    if (isDefaultSms) "Default SMS app • Native delete enabled" else "Optional: enables deleting SMS from inbox",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ObsidianColors.TextSecondary
                                )
                            }
                            OutlinedButton(onClick = { requestDefaultSmsRole(context) }) {
                                Text(if (isDefaultSms) "Default" else "Set", color = ObsidianColors.Amber)
                            }
                        }
                    }
                }
            }

            // 3. Cleanup & Notification Safety Preferences
            item {
                GlassCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Cleanup & Alerts", style = MaterialTheme.typography.titleMedium, color = ObsidianColors.TextPrimary)
                        SettingSwitchRow(
                            title = "Permanent Delete Mode",
                            subtitle = "Off = Safe Trash (30-day recovery)",
                            checked = settings.permanentDeleteMode
                        ) { checked -> vm.updateSettings { it.copy(permanentDeleteMode = checked) } }

                        SettingSwitchRow(
                            title = "Urgent Email & SMS Alerts",
                            subtitle = "High-priority alerts for score >= 65",
                            checked = settings.urgentAlertsEnabled
                        ) { checked -> vm.updateSettings { it.copy(urgentAlertsEnabled = checked) } }

                        SettingSwitchRow(
                            title = "1-Tap Copy OTP Notification",
                            subtitle = "Adds instant Copy button for OTP alerts",
                            checked = settings.otpCopyNotification
                        ) { checked -> vm.updateSettings { it.copy(otpCopyNotification = checked) } }

                        Text(
                            "Background scan interval: ${settings.scanIntervalMinutes} min • Daily bulk cap: ${settings.dailyBulkLimit}/day",
                            style = MaterialTheme.typography.labelSmall,
                            color = ObsidianColors.TextMuted
                        )
                    }
                }
            }

            // 4. Policies, Legal & Permissions Guide
            item {
                GlassCard(onClick = onOpenPolicies) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(ClearMailIcons.Document, null, tint = ObsidianColors.Cyan, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Policies, Privacy & Legal", style = MaterialTheme.typography.titleMedium, color = ObsidianColors.TextPrimary)
                                Text("Privacy Policy, Terms, Data Safety & Licenses", style = MaterialTheme.typography.bodySmall, color = ObsidianColors.TextSecondary)
                            }
                        }
                        Text("View", style = MaterialTheme.typography.labelMedium, color = ObsidianColors.EmeraldGlow)
                    }
                }
            }

            // 5. About ClearMail & Developer Credit (Sudip Das)
            item {
                GlassCard(borderColor = ObsidianColors.Emerald.copy(alpha = 0.4f)) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(ObsidianColors.Background)
                                .border(1.dp, ObsidianColors.Emerald.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.clearmail_logo),
                                contentDescription = "ClearMail CM Logo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(54.dp)
                            )
                        }
                        Text("ClearMail (CM) v${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.titleMedium, color = ObsidianColors.TextPrimary)
                        Text("Developed & Designed by Sudip Das", style = MaterialTheme.typography.bodyMedium, color = ObsidianColors.EmeraldGlow, fontWeight = FontWeight.SemiBold)
                        Text(
                            "GitHub: github.com/sudip9933das",
                            style = MaterialTheme.typography.labelMedium,
                            color = ObsidianColors.Cyan,
                            modifier = Modifier.clickable {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/sudip9933das"))
                                context.startActivity(intent)
                            }
                        )
                        Text(
                            "100% On-Device Privacy • No External Servers",
                            style = MaterialTheme.typography.labelSmall,
                            color = ObsidianColors.TextMuted
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, color = ObsidianColors.TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = ObsidianColors.TextSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF042F2E),
                checkedTrackColor = ObsidianColors.Emerald
            )
        )
    }
}

private fun requestDefaultSmsRole(context: Context) {
    try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val rm = context.getSystemService(RoleManager::class.java)
            if (rm != null && rm.isRoleAvailable(RoleManager.ROLE_SMS) && !rm.isRoleHeld(RoleManager.ROLE_SMS)) {
                val intent = rm.createRequestRoleIntent(RoleManager.ROLE_SMS)
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
                return
            }
        }
        val intent = Intent(Telephony.Sms.Intents.ACTION_CHANGE_DEFAULT).apply {
            putExtra(Telephony.Sms.Intents.EXTRA_PACKAGE_NAME, context.packageName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (_: Exception) {}
}
