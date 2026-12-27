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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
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
import com.sudipdas.clearmail.data.model.RuleType
import com.sudipdas.clearmail.ui.components.ClearMailTopBrandBar
import com.sudipdas.clearmail.ui.components.FilterChipPill
import com.sudipdas.clearmail.ui.components.GlassCard
import com.sudipdas.clearmail.ui.components.SourcePill
import com.sudipdas.clearmail.ui.viewmodel.ClearMailViewModel

@Composable
fun RulesScreen(vm: ClearMailViewModel) {
    val suggestions by vm.suggestions.collectAsState()
    val rules by vm.rules.collectAsState()
    val stats by vm.senderStats.collectAsState()

    var selectedType by remember { mutableStateOf(RuleType.VIP) }
    var ruleValue by remember { mutableStateOf("") }
    var ruleLabel by remember { mutableStateOf("") }
    var applyGmail by remember { mutableStateOf(true) }
    var applySms by remember { mutableStateOf(true) }

    Column(modifier = Modifier.fillMaxSize().background(ObsidianColors.Background)) {
        ClearMailTopBrandBar(subtitle = "Auto-Suggestions, Frequency & Rules")

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Smart Auto-Suggestions Section
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(ClearMailIcons.Spark, null, tint = ObsidianColors.Amber, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Smart Auto-Suggestions (${suggestions.size})", style = MaterialTheme.typography.titleMedium, color = ObsidianColors.TextPrimary)
                }
            }

            if (suggestions.isEmpty()) {
                item {
                    GlassCard {
                        Text("No new suggestions right now. Scan more Gmail/SMS messages to discover sender patterns.", style = MaterialTheme.typography.bodySmall, color = ObsidianColors.TextSecondary)
                    }
                }
            } else {
                items(suggestions, key = { it.id }) { s ->
                    GlassCard(borderColor = ObsidianColors.Amber.copy(alpha = 0.4f)) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(s.title, style = MaterialTheme.typography.titleMedium, color = ObsidianColors.TextPrimary, modifier = Modifier.weight(1f))
                                SourcePill(s.source)
                            }
                            Text(s.reason, style = MaterialTheme.typography.bodySmall, color = ObsidianColors.TextSecondary)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { vm.acceptSuggestion(s) },
                                    colors = ButtonDefaults.buttonColors(containerColor = ObsidianColors.Emerald, contentColor = Color(0xFF042F2E)),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) { Text("Apply Rule", fontWeight = FontWeight.SemiBold) }
                                OutlinedButton(
                                    onClick = { vm.dismissSuggestion(s.id) },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) { Text("Dismiss", color = ObsidianColors.TextSecondary) }
                            }
                        }
                    }
                }
            }

            // Add Custom Rule Form
            item {
                GlassCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Add Keyword, VIP or Block Rule", style = MaterialTheme.typography.titleMedium, color = ObsidianColors.TextPrimary)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item { FilterChipPill("VIP", selectedType == RuleType.VIP) { selectedType = RuleType.VIP } }
                            item { FilterChipPill("BlackHole", selectedType == RuleType.BLOCK_BLACKHOLE) { selectedType = RuleType.BLOCK_BLACKHOLE } }
                            item { FilterChipPill("Urgent Word", selectedType == RuleType.KEYWORD_URGENT) { selectedType = RuleType.KEYWORD_URGENT } }
                            item { FilterChipPill("Junk Word", selectedType == RuleType.KEYWORD_JUNK) { selectedType = RuleType.KEYWORD_JUNK } }
                            item { FilterChipPill("Keep Newest", selectedType == RuleType.KEEP_NEWEST) { selectedType = RuleType.KEEP_NEWEST } }
                        }
                        OutlinedTextField(
                            value = ruleValue,
                            onValueChange = { ruleValue = it },
                            label = { Text("Sender email, domain, SMS header or keyword") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = ruleLabel,
                            onValueChange = { ruleLabel = it },
                            label = { Text("Optional label (e.g. Bank Alerts)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = applyGmail, onCheckedChange = { applyGmail = it })
                            Text("Gmail", color = ObsidianColors.TextSecondary, style = MaterialTheme.typography.bodySmall)
                            Spacer(modifier = Modifier.width(16.dp))
                            Checkbox(checked = applySms, onCheckedChange = { applySms = it })
                            Text("SMS", color = ObsidianColors.TextSecondary, style = MaterialTheme.typography.bodySmall)
                        }
                        Button(
                            onClick = {
                                vm.addRule(selectedType, ruleValue, ruleLabel, applyGmail, applySms)
                                ruleValue = ""
                                ruleLabel = ""
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ObsidianColors.Emerald, contentColor = Color(0xFF042F2E)),
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Save & Re-Score Inbox", fontWeight = FontWeight.SemiBold) }
                    }
                }
            }

            // Active Rules List
            item {
                Text("Active Rules (${rules.size})", style = MaterialTheme.typography.titleMedium, color = ObsidianColors.TextPrimary)
            }

            items(rules, key = { it.id }) { rule ->
                GlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${rule.type.name.replace('_', ' ')} • ${rule.value}", style = MaterialTheme.typography.titleMedium, color = ObsidianColors.TextPrimary)
                            Text(
                                (if (rule.label.isNotBlank()) "${rule.label} • " else "") +
                                    listOfNotNull(if (rule.appliesToGmail) "Gmail" else null, if (rule.appliesToSms) "SMS" else null).joinToString(" + "),
                                style = MaterialTheme.typography.bodySmall,
                                color = ObsidianColors.TextSecondary
                            )
                        }
                        Icon(
                            ClearMailIcons.Close,
                            "Delete rule",
                            tint = ObsidianColors.Coral,
                            modifier = Modifier.size(18.dp).clickable { vm.deleteRule(rule.id) }
                        )
                    }
                }
            }

            // Sender Frequency Tracker
            item {
                Text("Top Sender Frequency Tracker", style = MaterialTheme.typography.titleMedium, color = ObsidianColors.TextPrimary)
            }

            items(stats.take(8), key = { it.senderAddress }) { st ->
                GlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(st.displayName, style = MaterialTheme.typography.titleMedium, color = ObsidianColors.TextPrimary)
                            Text(st.senderAddress, style = MaterialTheme.typography.bodySmall, color = ObsidianColors.TextMuted)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("${st.receivedCount} msgs", style = MaterialTheme.typography.labelMedium, color = ObsidianColors.Cyan)
                            Text("Trashed: ${st.trashedCount}", style = MaterialTheme.typography.labelSmall, color = ObsidianColors.TextMuted)
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
