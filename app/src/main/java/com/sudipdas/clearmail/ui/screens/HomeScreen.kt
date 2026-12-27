package com.sudipdas.clearmail.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sudipdas.clearmail.core.icons.ClearMailIcons
import com.sudipdas.clearmail.core.theme.ObsidianColors
import com.sudipdas.clearmail.data.model.MessageSource
import com.sudipdas.clearmail.data.model.PriorityBucket
import com.sudipdas.clearmail.ui.components.ClearMailTopBrandBar
import com.sudipdas.clearmail.ui.components.FilterChipPill
import com.sudipdas.clearmail.ui.components.GlassCard
import com.sudipdas.clearmail.ui.components.HealthScoreRing
import com.sudipdas.clearmail.ui.components.ScoreBadge
import com.sudipdas.clearmail.ui.components.SourcePill
import com.sudipdas.clearmail.ui.viewmodel.ClearMailViewModel

@Composable
fun HomeScreen(
    vm: ClearMailViewModel,
    onNavigate: (String) -> Unit
) {
    val allMessages by vm.messages.collectAsState()
    val isScanning by vm.isScanning.collectAsState()
    val updateInfo by vm.updateInfo.collectAsState()
    val suggestions by vm.suggestions.collectAsState()
    var sourceFilter by remember { mutableStateOf<MessageSource?>(null) }

    val filtered = remember(allMessages, sourceFilter) {
        if (sourceFilter == null) allMessages else allMessages.filter { it.source == sourceFilter }
    }
    val healthScore = vm.computeHealthScore(filtered)
    val urgentList = filtered.filter { it.bucket == PriorityBucket.URGENT }
    val junkCount = filtered.count { it.bucket == PriorityBucket.JUNK }

    Column(modifier = Modifier.fillMaxSize().background(ObsidianColors.Background)) {
        ClearMailTopBrandBar(
            subtitle = "On-Device Gmail & SMS Guard",
            trailing = {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(ObsidianColors.SurfaceElevated)
                        .clickable(enabled = !isScanning) { vm.triggerScan() }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    if (isScanning) {
                        CircularProgressIndicator(
                            color = ObsidianColors.Emerald,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(ClearMailIcons.Refresh, "Scan", tint = ObsidianColors.Emerald, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Scan", style = MaterialTheme.typography.labelMedium, color = ObsidianColors.TextPrimary)
                        }
                    }
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Live GitHub Update Available Banner
            if (updateInfo?.isUpdateAvailable == true) {
                item {
                    GlassCard(
                        borderColor = ObsidianColors.Emerald,
                        onClick = { onNavigate("settings") }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(ClearMailIcons.Download, "Update", tint = ObsidianColors.EmeraldGlow, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Update Available: v${updateInfo?.latestVersion}", style = MaterialTheme.typography.titleMedium, color = ObsidianColors.EmeraldGlow)
                                Text("Tap to download & install from GitHub Releases", style = MaterialTheme.typography.bodySmall, color = ObsidianColors.TextSecondary)
                            }
                        }
                    }
                }
            }

            // Health Score Hero Card
            item {
                GlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HealthScoreRing(score = healthScore, size = 108.dp)
                        Spacer(modifier = Modifier.width(18.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Inbox Radar", style = MaterialTheme.typography.titleMedium, color = ObsidianColors.TextPrimary)
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                StatMini("Urgent", "${urgentList.size}", ObsidianColors.EmeraldGlow)
                                StatMini("Junk", "$junkCount", ObsidianColors.Coral)
                                StatMini("Tips", "${suggestions.size}", ObsidianColors.Amber)
                            }
                            Text(
                                "100% local scoring • zero cloud server",
                                style = MaterialTheme.typography.labelSmall,
                                color = ObsidianColors.TextMuted
                            )
                        }
                    }
                }
            }

            // Unified Source Switcher
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { FilterChipPill("All Sources", sourceFilter == null) { sourceFilter = null } }
                    item { FilterChipPill("Gmail", sourceFilter == MessageSource.GMAIL) { sourceFilter = MessageSource.GMAIL } }
                    item { FilterChipPill("SMS", sourceFilter == MessageSource.SMS) { sourceFilter = MessageSource.SMS } }
                }
            }

            // Quick Actions Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { onNavigate("clean") },
                        colors = ButtonDefaults.buttonColors(containerColor = ObsidianColors.Emerald, contentColor = Color(0xFF042F2E)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(ClearMailIcons.Clean, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Clean ($junkCount)", fontWeight = FontWeight.SemiBold)
                    }
                    OutlinedButton(
                        onClick = { onNavigate("campaign") },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(ClearMailIcons.Send, null, tint = ObsidianColors.Cyan, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Bulk Mail", color = ObsidianColors.TextPrimary)
                    }
                }
            }

            // Urgent Alerts Section Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(ClearMailIcons.Bell, null, tint = ObsidianColors.EmeraldGlow, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Priority & Urgent Alerts", style = MaterialTheme.typography.titleMedium, color = ObsidianColors.TextPrimary)
                    }
                    Text("${urgentList.size} items", style = MaterialTheme.typography.labelSmall, color = ObsidianColors.TextMuted)
                }
            }

            if (urgentList.isEmpty()) {
                item {
                    GlassCard {
                        Text("No urgent alerts right now. ClearMail is monitoring locally.", style = MaterialTheme.typography.bodyMedium, color = ObsidianColors.TextSecondary)
                    }
                }
            } else {
                items(urgentList, key = { it.id }) { msg ->
                    GlassCard(borderColor = ObsidianColors.Emerald.copy(alpha = 0.25f)) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    SourcePill(msg.source)
                                    Text(msg.senderName, style = MaterialTheme.typography.labelMedium, color = ObsidianColors.TextSecondary, maxLines = 1)
                                }
                                ScoreBadge(msg.score, msg.bucket)
                            }
                            Text(msg.subject, style = MaterialTheme.typography.titleMedium, color = ObsidianColors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(msg.snippet, style = MaterialTheme.typography.bodySmall, color = ObsidianColors.TextSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(msg.categoryTag, style = MaterialTheme.typography.labelSmall, color = ObsidianColors.Cyan)
                                if (msg.otpCode != null) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(ObsidianColors.EmeraldDim)
                                            .clickable { vm.copyOtp(msg.otpCode) }
                                            .padding(horizontal = 10.dp, vertical = 5.dp)
                                    ) {
                                        Text("Copy OTP: ${msg.otpCode}", style = MaterialTheme.typography.labelSmall, color = ObsidianColors.EmeraldGlow)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun StatMini(label: String, value: String, color: Color) {
    Column {
        Text(value, style = MaterialTheme.typography.headlineMedium, color = color, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = ObsidianColors.TextMuted)
    }
}
