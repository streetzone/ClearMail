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
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sudipdas.clearmail.core.icons.ClearMailIcons
import com.sudipdas.clearmail.core.theme.ObsidianColors
import com.sudipdas.clearmail.data.model.CampaignStatus
import com.sudipdas.clearmail.domain.engine.TemplateEngine
import com.sudipdas.clearmail.ui.components.ClearMailTopBrandBar
import com.sudipdas.clearmail.ui.components.FilterChipPill
import com.sudipdas.clearmail.ui.components.GlassCard
import com.sudipdas.clearmail.ui.viewmodel.ClearMailViewModel

/**
 * Guided 3-step Personalized Bulk Mail (Mail Merge) Wizard:
 * Step 1: Template + auto-detected {{variables}}
 * Step 2: Recipients + Manual / CSV Import + missing-field highlight
 * Step 3: Individual Preview + Human-Like Randomized Delay Queue
 */
@Composable
fun CampaignScreen(vm: ClearMailViewModel) {
    val subject by vm.activeSubject.collectAsState()
    val body by vm.activeBody.collectAsState()
    val recipients by vm.recipients.collectAsState()
    val templates by vm.templates.collectAsState()
    val settings by vm.settings.collectAsState()
    val bulkState by vm.bulkState.collectAsState()

    var step by remember { mutableIntStateOf(1) }
    var templateName by remember { mutableStateOf("") }
    var newEmail by remember { mutableStateOf("") }
    var csvText by remember { mutableStateOf("") }
    var showCsvImport by remember { mutableStateOf(false) }
    var previewIndex by remember { mutableIntStateOf(0) }
    val manualVars = remember { mutableStateMapOf<String, String>() }

    val detectedVars = remember(subject, body) {
        TemplateEngine.extractVariables(subject, body)
    }

    Column(modifier = Modifier.fillMaxSize().background(ObsidianColors.Background)) {
        ClearMailTopBrandBar(subtitle = "Personalized Bulk Mail & Random Queue")

        // 3-Step Wizard Selector
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChipPill("1. Template", step == 1) { step = 1 }
            FilterChipPill("2. People (${recipients.size})", step == 2) { step = 2 }
            FilterChipPill("3. Preview & Send", step == 3) { step = 3 }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (step) {
                1 -> {
                    if (templates.isNotEmpty()) {
                        item {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(templates) { tpl ->
                                    FilterChipPill(tpl.name, false) {
                                        vm.updateActiveTemplate(tpl.subject, tpl.body)
                                    }
                                }
                            }
                        }
                    }

                    item {
                        GlassCard {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Use {{name}}, {{company}}, {{date}} for custom fields", style = MaterialTheme.typography.bodySmall, color = ObsidianColors.EmeraldGlow)
                                OutlinedTextField(
                                    value = subject,
                                    onValueChange = { vm.updateActiveTemplate(it, body) },
                                    label = { Text("Subject Template") },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = body,
                                    onValueChange = { vm.updateActiveTemplate(subject, it) },
                                    label = { Text("Message Body Template") },
                                    modifier = Modifier.fillMaxWidth().height(160.dp)
                                )
                            }
                        }
                    }

                    item {
                        GlassCard {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Detected Dynamic Fields (${detectedVars.size})", style = MaterialTheme.typography.titleMedium, color = ObsidianColors.TextPrimary)
                                if (detectedVars.isEmpty()) {
                                    Text("No {{variables}} detected yet.", style = MaterialTheme.typography.bodySmall, color = ObsidianColors.TextMuted)
                                } else {
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(detectedVars) { v ->
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(ObsidianColors.CyanDim)
                                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                                            ) {
                                                Text("{{$v}}", style = MaterialTheme.typography.labelMedium, color = ObsidianColors.Cyan)
                                            }
                                        }
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    OutlinedTextField(
                                        value = templateName,
                                        onValueChange = { templateName = it },
                                        label = { Text("Save template as...") },
                                        modifier = Modifier.weight(1f),
                                        singleLine = true
                                    )
                                    Button(
                                        onClick = {
                                            vm.saveCurrentTemplate(templateName)
                                            templateName = ""
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = ObsidianColors.SurfaceElevated)
                                    ) { Text("Save", color = ObsidianColors.TextPrimary) }
                                }
                            }
                        }
                    }

                    item {
                        Button(
                            onClick = { step = 2 },
                            colors = ButtonDefaults.buttonColors(containerColor = ObsidianColors.Emerald, contentColor = Color(0xFF042F2E)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Next: Add Recipients", fontWeight = FontWeight.SemiBold) }
                    }
                }

                2 -> {
                    item {
                        GlassCard {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Add Individual Recipient", style = MaterialTheme.typography.titleMedium, color = ObsidianColors.TextPrimary)
                                    Text(
                                        if (showCsvImport) "Manual Form" else "Paste CSV",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ObsidianColors.Cyan,
                                        modifier = Modifier.clickable { showCsvImport = !showCsvImport }
                                    )
                                }

                                if (showCsvImport) {
                                    OutlinedTextField(
                                        value = csvText,
                                        onValueChange = { csvText = it },
                                        label = { Text("email,${detectedVars.joinToString(",")}") },
                                        modifier = Modifier.fillMaxWidth().height(120.dp)
                                    )
                                    Button(
                                        onClick = {
                                            vm.importRecipientsCsv(csvText)
                                            csvText = ""
                                            showCsvImport = false
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = ObsidianColors.Cyan, contentColor = Color(0xFF082F49)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) { Text("Import CSV List", fontWeight = FontWeight.SemiBold) }
                                } else {
                                    OutlinedTextField(
                                        value = newEmail,
                                        onValueChange = { newEmail = it },
                                        label = { Text("Recipient Email Address") },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true
                                    )
                                    detectedVars.forEach { variable ->
                                        OutlinedTextField(
                                            value = manualVars[variable] ?: "",
                                            onValueChange = { manualVars[variable] = it },
                                            label = { Text("Value for {{$variable}}") },
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true
                                        )
                                    }
                                    Button(
                                        onClick = {
                                            vm.addRecipient(newEmail, manualVars.toMap())
                                            newEmail = ""
                                            manualVars.clear()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = ObsidianColors.Emerald, contentColor = Color(0xFF042F2E)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(ClearMailIcons.Plus, null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Add to Queue", fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }

                    items(recipients, key = { it.id }) { rec ->
                        val varsMap = remember(rec.variablesJson) { TemplateEngine.decodeVariables(rec.variablesJson) }
                        val missing = remember(detectedVars, varsMap) { TemplateEngine.findMissingVariables(detectedVars, varsMap) }

                        GlassCard(
                            borderColor = if (missing.isNotEmpty()) ObsidianColors.Amber.copy(alpha = 0.6f) else ObsidianColors.SurfaceStroke
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(rec.email, style = MaterialTheme.typography.titleMedium, color = ObsidianColors.TextPrimary)
                                    if (missing.isNotEmpty()) {
                                        Text(
                                            "Missing field: ${missing.joinToString { "{{$it}}" }}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ObsidianColors.Amber
                                        )
                                    } else {
                                        Text(
                                            "Status: ${rec.status.name} • All fields ready",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (rec.status == CampaignStatus.SENT) ObsidianColors.EmeraldGlow else ObsidianColors.TextSecondary
                                        )
                                    }
                                }
                                Icon(
                                    ClearMailIcons.Close,
                                    "Remove",
                                    tint = ObsidianColors.TextMuted,
                                    modifier = Modifier.size(18.dp).clickable { vm.removeRecipient(rec.id) }
                                )
                            }
                        }
                    }

                    item {
                        Button(
                            onClick = { step = 3 },
                            colors = ButtonDefaults.buttonColors(containerColor = ObsidianColors.Emerald, contentColor = Color(0xFF042F2E)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Next: Preview & Send Queue", fontWeight = FontWeight.SemiBold) }
                    }
                }

                3 -> {
                    // Individual Live Preview
                    item {
                        if (recipients.isNotEmpty()) {
                            val safeIdx = previewIndex.coerceIn(0, recipients.lastIndex)
                            val target = recipients[safeIdx]
                            val varsMap = TemplateEngine.decodeVariables(target.variablesJson)
                            val renderedSubject = TemplateEngine.render(subject, varsMap)
                            val renderedBody = TemplateEngine.render(body, varsMap)

                            GlassCard(borderColor = ObsidianColors.Cyan.copy(alpha = 0.4f)) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Preview ${safeIdx + 1}/${recipients.size}", style = MaterialTheme.typography.labelMedium, color = ObsidianColors.Cyan)
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text("Prev", color = ObsidianColors.TextSecondary, modifier = Modifier.clickable { previewIndex = (safeIdx - 1).coerceAtLeast(0) })
                                            Text("Next", color = ObsidianColors.EmeraldGlow, modifier = Modifier.clickable { previewIndex = (safeIdx + 1).coerceAtMost(recipients.lastIndex) })
                                        }
                                    }
                                    Text("To: ${target.email}", style = MaterialTheme.typography.labelMedium, color = ObsidianColors.TextSecondary)
                                    Text(renderedSubject, style = MaterialTheme.typography.titleMedium, color = ObsidianColors.TextPrimary)
                                    Text(renderedBody, style = MaterialTheme.typography.bodySmall, color = ObsidianColors.TextSecondary)
                                }
                            }
                        }
                    }

                    // Human-Like Randomized Delay Engine Controls
                    item {
                        GlassCard {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(ClearMailIcons.Clock, null, tint = ObsidianColors.EmeraldGlow, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Human-Like Randomized Delay", style = MaterialTheme.typography.titleMedium, color = ObsidianColors.TextPrimary)
                                }
                                Text(
                                    "Each email waits a random interval between ${settings.bulkMinDelaySec}s and ${settings.bulkMaxDelaySec}s so sending looks genuine and avoids spam triggers.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ObsidianColors.TextSecondary
                                )
                                Text("Min Delay: ${settings.bulkMinDelaySec}s", style = MaterialTheme.typography.labelMedium, color = ObsidianColors.TextPrimary)
                                Slider(
                                    value = settings.bulkMinDelaySec.toFloat(),
                                    onValueChange = { v ->
                                        val nextMin = v.toInt()
                                        vm.updateSettings { s ->
                                            s.copy(bulkMinDelaySec = nextMin, bulkMaxDelaySec = maxOf(s.bulkMaxDelaySec, nextMin + 4))
                                        }
                                    },
                                    valueRange = 3f..30f,
                                    colors = SliderDefaults.colors(thumbColor = ObsidianColors.Emerald, activeTrackColor = ObsidianColors.Emerald)
                                )
                                Text("Max Delay: ${settings.bulkMaxDelaySec}s", style = MaterialTheme.typography.labelMedium, color = ObsidianColors.TextPrimary)
                                Slider(
                                    value = settings.bulkMaxDelaySec.toFloat(),
                                    onValueChange = { v ->
                                        val nextMax = v.toInt()
                                        vm.updateSettings { s ->
                                            s.copy(bulkMaxDelaySec = maxOf(nextMax, s.bulkMinDelaySec + 2))
                                        }
                                    },
                                    valueRange = 8f..90f,
                                    colors = SliderDefaults.colors(thumbColor = ObsidianColors.Cyan, activeTrackColor = ObsidianColors.Cyan)
                                )
                                Text(
                                    "Batch cooling pause: ${settings.batchCoolingMinSec}–${settings.batchCoolingMaxSec}s every ${settings.batchCoolingSize} emails • Sent today: ${settings.sentTodayCount}/${settings.dailyBulkLimit}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ObsidianColors.TextMuted
                                )
                            }
                        }
                    }

                    // Live Send Queue Status & Controls
                    item {
                        val sentCount = recipients.count { it.status == CampaignStatus.SENT }
                        val pendingCount = recipients.count { it.status == CampaignStatus.PENDING }
                        val failedCount = recipients.count { it.status == CampaignStatus.FAILED }
                        val progress = if (recipients.isNotEmpty()) sentCount.toFloat() / recipients.size.toFloat() else 0f

                        GlassCard(borderColor = if (bulkState.isRunning) ObsidianColors.Emerald else ObsidianColors.SurfaceStroke) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(bulkState.currentStatusText, style = MaterialTheme.typography.titleMedium, color = if (bulkState.isCoolingPause) ObsidianColors.Amber else ObsidianColors.EmeraldGlow)
                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
                                    color = ObsidianColors.Emerald,
                                    trackColor = ObsidianColors.SurfaceElevated
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                    Text("Sent: $sentCount", style = MaterialTheme.typography.labelSmall, color = ObsidianColors.EmeraldGlow)
                                    Text("Pending: $pendingCount", style = MaterialTheme.typography.labelSmall, color = ObsidianColors.Cyan)
                                    Text("Failed: $failedCount", style = MaterialTheme.typography.labelSmall, color = ObsidianColors.Coral)
                                }
                                if (bulkState.isRunning) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        OutlinedButton(onClick = { vm.togglePauseBulkQueue() }, modifier = Modifier.weight(1f)) {
                                            Text(if (bulkState.isPaused) "Resume" else "Pause", color = ObsidianColors.Amber)
                                        }
                                        Button(
                                            onClick = { vm.cancelBulkQueue() },
                                            colors = ButtonDefaults.buttonColors(containerColor = ObsidianColors.Coral),
                                            modifier = Modifier.weight(1f)
                                        ) { Text("Stop") }
                                    }
                                } else {
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Button(
                                            onClick = { vm.startBulkSendQueue() },
                                            colors = ButtonDefaults.buttonColors(containerColor = ObsidianColors.Emerald, contentColor = Color(0xFF042F2E)),
                                            modifier = Modifier.weight(1f)
                                        ) { Text("Send All Individually", fontWeight = FontWeight.SemiBold) }
                                        if (failedCount > 0) {
                                            OutlinedButton(onClick = { vm.resetFailedRecipients() }) {
                                                Text("Retry Failed", color = ObsidianColors.Cyan)
                                            }
                                        }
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
