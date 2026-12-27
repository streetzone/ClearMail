package com.sudipdas.clearmail.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sudipdas.clearmail.core.icons.ClearMailIcons
import com.sudipdas.clearmail.core.theme.ObsidianColors
import com.sudipdas.clearmail.data.model.PriorityBucket
import com.sudipdas.clearmail.data.model.SenderBundle
import com.sudipdas.clearmail.ui.components.ClearMailTopBrandBar
import com.sudipdas.clearmail.ui.components.FilterChipPill
import com.sudipdas.clearmail.ui.components.GlassCard
import com.sudipdas.clearmail.ui.components.ScoreBadge
import com.sudipdas.clearmail.ui.components.SourcePill
import com.sudipdas.clearmail.ui.viewmodel.ClearMailViewModel

private enum class CleanFilter { ALL, JUNK, HEAVY_5MB, NEWSLETTER, OTP }

@Composable
fun CleanScreen(vm: ClearMailViewModel) {
    val bundles by vm.bundles.collectAsState()
    val settings by vm.settings.collectAsState()
    var activeFilter by remember { mutableStateOf(CleanFilter.ALL) }
    var confirmBundle by remember { mutableStateOf<SenderBundle?>(null) }

    val filteredBundles = remember(bundles, activeFilter) {
        when (activeFilter) {
            CleanFilter.ALL -> bundles
            CleanFilter.JUNK -> bundles.filter { it.avgScore < 40 }
            CleanFilter.HEAVY_5MB -> bundles.filter { it.totalSizeBytes >= 5_000_000L }
            CleanFilter.NEWSLETTER -> bundles.filter { it.hasUnsubscribe }
            CleanFilter.OTP -> bundles.filter { b -> b.messages.any { it.categoryTag == "OTP" } }
        }
    }

    val totalJunkMessages = remember(bundles) {
        bundles.flatMap { it.messages }.filter { it.bucket == PriorityBucket.JUNK }
    }

    Column(modifier = Modifier.fillMaxSize().background(ObsidianColors.Background)) {
        ClearMailTopBrandBar(subtitle = "Bundles, Heavy Slicer & BlackHole")

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // One-tap batch clean summary card
            item {
                GlassCard(borderColor = ObsidianColors.Coral.copy(alpha = 0.35f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Unnecessary Queue", style = MaterialTheme.typography.titleMedium, color = ObsidianColors.TextPrimary)
                            Text(
                                "${totalJunkMessages.size} low-score items • Mode: ${if (settings.permanentDeleteMode) "Permanent Delete" else "Safe Trash"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = ObsidianColors.TextSecondary
                            )
                        }
                        Button(
                            onClick = { if (totalJunkMessages.isNotEmpty()) vm.trashMessages(totalJunkMessages) },
                            enabled = totalJunkMessages.isNotEmpty(),
                            colors = ButtonDefaults.buttonColors(containerColor = ObsidianColors.Coral, contentColor = Color.White),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Clean All", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // Smart Bundle Filters
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { FilterChipPill("All Bundles", activeFilter == CleanFilter.ALL) { activeFilter = CleanFilter.ALL } }
                    item { FilterChipPill("Junk", activeFilter == CleanFilter.JUNK) { activeFilter = CleanFilter.JUNK } }
                    item { FilterChipPill("> 5 MB Heavy", activeFilter == CleanFilter.HEAVY_5MB) { activeFilter = CleanFilter.HEAVY_5MB } }
                    item { FilterChipPill("Newsletters", activeFilter == CleanFilter.NEWSLETTER) { activeFilter = CleanFilter.NEWSLETTER } }
                    item { FilterChipPill("OTPs", activeFilter == CleanFilter.OTP) { activeFilter = CleanFilter.OTP } }
                }
            }

            items(filteredBundles, key = { "${it.source.name}_${it.senderAddress}" }) { bundle ->
                val mbSize = bundle.totalSizeBytes / (1024f * 1024f)
                val bucket = when {
                    bundle.avgScore >= 65 -> PriorityBucket.URGENT
                    bundle.avgScore >= 35 -> PriorityBucket.NORMAL
                    else -> PriorityBucket.JUNK
                }

                GlassCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                SourcePill(bundle.source)
                                Text(bundle.senderName, style = MaterialTheme.typography.titleMedium, color = ObsidianColors.TextPrimary)
                            }
                            ScoreBadge(bundle.avgScore, bucket)
                        }

                        Text(
                            "${bundle.senderAddress} • ${bundle.count} msg(s)" +
                                (if (mbSize >= 0.5f) " • %.1f MB".format(mbSize) else "") +
                                (if (bundle.hasUnsubscribe) " • Unsubscribe available" else ""),
                            style = MaterialTheme.typography.bodySmall,
                            color = ObsidianColors.TextSecondary
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { confirmBundle = bundle },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(vertical = 8.dp)
                            ) {
                                Icon(ClearMailIcons.Clean, null, tint = ObsidianColors.Coral, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Trash", color = ObsidianColors.Coral, style = MaterialTheme.typography.labelMedium)
                            }

                            if (bundle.count > 1) {
                                OutlinedButton(
                                    onClick = { vm.keepNewestForBundle(bundle) },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(vertical = 8.dp)
                                ) {
                                    Text("Keep Newest", color = ObsidianColors.Cyan, style = MaterialTheme.typography.labelMedium)
                                }
                            }

                            OutlinedButton(
                                onClick = { vm.blackHoleSender(bundle.senderAddress, bundle.source, bundle.senderName) },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(vertical = 8.dp)
                            ) {
                                Icon(ClearMailIcons.Ban, null, tint = ObsidianColors.Amber, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("BlackHole", color = ObsidianColors.Amber, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    confirmBundle?.let { target ->
        AlertDialog(
            onDismissRequest = { confirmBundle = null },
            containerColor = ObsidianColors.Surface,
            title = { Text("Clean ${target.senderName}?", color = ObsidianColors.TextPrimary) },
            text = {
                Text(
                    "This will ${if (settings.permanentDeleteMode) "permanently delete" else "move to Trash"} ${target.count} message(s) from ${target.senderAddress}.",
                    color = ObsidianColors.TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        vm.trashMessages(target.messages)
                        confirmBundle = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ObsidianColors.Coral)
                ) { Text("Confirm") }
            },
            dismissButton = {
                TextButton(onClick = { confirmBundle = null }) { Text("Cancel", color = ObsidianColors.TextSecondary) }
            }
        )
    }
}
