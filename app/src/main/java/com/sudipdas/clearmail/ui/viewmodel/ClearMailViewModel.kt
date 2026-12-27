package com.sudipdas.clearmail.ui.viewmodel

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sudipdas.clearmail.data.db.ClearMailDatabase
import com.sudipdas.clearmail.data.model.CampaignRecipient
import com.sudipdas.clearmail.data.model.CampaignStatus
import com.sudipdas.clearmail.data.model.FilterRule
import com.sudipdas.clearmail.data.model.InboxMessage
import com.sudipdas.clearmail.data.model.MailTemplate
import com.sudipdas.clearmail.data.model.MessageSource
import com.sudipdas.clearmail.data.model.PriorityBucket
import com.sudipdas.clearmail.data.model.RuleType
import com.sudipdas.clearmail.data.model.SenderBundle
import com.sudipdas.clearmail.data.model.SenderStat
import com.sudipdas.clearmail.data.model.SmartSuggestion
import com.sudipdas.clearmail.data.model.UpdateInfo
import com.sudipdas.clearmail.data.prefs.AppSettings
import com.sudipdas.clearmail.data.remote.GitHubUpdater
import com.sudipdas.clearmail.data.repository.ClearMailRepository
import com.sudipdas.clearmail.domain.engine.TemplateEngine
import com.sudipdas.clearmail.domain.worker.NotificationHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class BulkQueueState(
    val isRunning: Boolean = false,
    val isPaused: Boolean = false,
    val countdownSeconds: Int = 0,
    val currentStatusText: String = "Ready to send",
    val isCoolingPause: Boolean = false
)

class ClearMailViewModel(application: Application) : AndroidViewModel(application) {

    private val db = ClearMailDatabase.getInstance(application)
    val repo = ClearMailRepository(application, db)

    val settings: StateFlow<AppSettings> = repo.prefs.settingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())

    val messages: StateFlow<List<InboxMessage>> = repo.activeMessages
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val rules: StateFlow<List<FilterRule>> = repo.rules
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val senderStats: StateFlow<List<SenderStat>> = repo.senderStats
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val suggestions: StateFlow<List<SmartSuggestion>> = repo.suggestions
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val recipients: StateFlow<List<CampaignRecipient>> = repo.recipients
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val templates: StateFlow<List<MailTemplate>> = repo.templates
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _bundles = MutableStateFlow<List<SenderBundle>>(emptyList())
    val bundles: StateFlow<List<SenderBundle>> = _bundles.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _updateInfo = MutableStateFlow<UpdateInfo?>(null)
    val updateInfo: StateFlow<UpdateInfo?> = _updateInfo.asStateFlow()

    private val _isCheckingUpdate = MutableStateFlow(false)
    val isCheckingUpdate: StateFlow<Boolean> = _isCheckingUpdate.asStateFlow()

    private val _downloadProgress = MutableStateFlow<Float?>(null)
    val downloadProgress: StateFlow<Float?> = _downloadProgress.asStateFlow()

    private val _bulkState = MutableStateFlow(BulkQueueState())
    val bulkState: StateFlow<BulkQueueState> = _bulkState.asStateFlow()

    private val _activeSubject = MutableStateFlow("Quick update regarding {{project}} for {{company}}")
    val activeSubject: StateFlow<String> = _activeSubject.asStateFlow()

    private val _activeBody = MutableStateFlow(
        "Hi {{name}},\n\nHope you're doing well. I wanted to share a quick update on {{project}} for {{company}}. Please let me know a good time to connect on {{date}}.\n\nBest regards,\nSudip Das"
    )
    val activeBody: StateFlow<String> = _activeBody.asStateFlow()

    private var bulkJob: Job? = null

    init {
        viewModelScope.launch {
            repo.seedDemoDataIfEmpty()
            messages.collect { list ->
                _bundles.value = repo.buildSenderBundles(list)
            }
        }
        viewModelScope.launch {
            checkForAppUpdate(silent = true)
        }
    }

    fun showToast(msg: String) {
        Toast.makeText(getApplication(), msg, Toast.LENGTH_SHORT).show()
    }

    fun triggerScan() {
        viewModelScope.launch {
            _isScanning.value = true
            val result = repo.rescanAll()
            _isScanning.value = false
            showToast(result)
        }
    }

    fun trashMessages(list: List<InboxMessage>) {
        viewModelScope.launch {
            val count = repo.trashOrDeleteMessages(list)
            showToast(if (settings.value.permanentDeleteMode) "Deleted $count items" else "Moved $count items to Trash")
        }
    }

    fun keepNewestForBundle(bundle: SenderBundle) {
        if (bundle.messages.size <= 1) {
            showToast("Already has only 1 message")
            return
        }
        val older = bundle.messages.drop(1)
        trashMessages(older)
    }

    fun blackHoleSender(senderAddress: String, source: MessageSource, displayName: String) {
        viewModelScope.launch {
            repo.applyBlackHole(senderAddress, source, displayName)
            showToast("$displayName added to BlackHole")
        }
    }

    fun addRule(type: RuleType, value: String, label: String, gmail: Boolean, sms: Boolean) {
        if (value.isBlank()) return
        viewModelScope.launch {
            repo.addRule(FilterRule(type = type, value = value.trim(), label = label.trim(), appliesToGmail = gmail, appliesToSms = sms))
            showToast("Rule added")
        }
    }

    fun deleteRule(id: Long) {
        viewModelScope.launch {
            repo.deleteRule(id)
            showToast("Rule removed")
        }
    }

    fun acceptSuggestion(s: SmartSuggestion) {
        viewModelScope.launch {
            repo.acceptSuggestion(s)
            showToast("Applied: ${s.title}")
        }
    }

    fun dismissSuggestion(id: String) {
        viewModelScope.launch { repo.dismissSuggestion(id) }
    }

    fun copyOtp(code: String) {
        val cb = getApplication<Application>().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cb.setPrimaryClip(ClipData.newPlainText("ClearMail OTP", code))
        showToast("OTP $code copied")
    }

    // ---- Campaign / Personalized Bulk Mail ----

    fun updateActiveTemplate(subject: String, body: String) {
        _activeSubject.value = subject
        _activeBody.value = body
    }

    fun saveCurrentTemplate(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            db.campaignDao().saveTemplate(
                MailTemplate(name = name.trim(), subject = _activeSubject.value, body = _activeBody.value)
            )
            showToast("Template '$name' saved")
        }
    }

    fun addRecipient(email: String, vars: Map<String, String>) {
        if (!email.contains("@")) {
            showToast("Enter a valid email address")
            return
        }
        viewModelScope.launch {
            db.campaignDao().insertRecipient(
                CampaignRecipient(
                    email = email.trim(),
                    variablesJson = TemplateEngine.encodeVariables(vars)
                )
            )
            showToast("Recipient added")
        }
    }

    fun importRecipientsCsv(rawText: String) {
        val vars = TemplateEngine.extractVariables(_activeSubject.value, _activeBody.value)
        val parsed = TemplateEngine.parseCsv(rawText, vars)
        if (parsed.isEmpty()) {
            showToast("No valid emails found in CSV")
            return
        }
        viewModelScope.launch {
            val entities = parsed.map { (email, map) ->
                CampaignRecipient(email = email, variablesJson = TemplateEngine.encodeVariables(map))
            }
            db.campaignDao().insertRecipients(entities)
            showToast("Imported ${entities.size} recipients")
        }
    }

    fun removeRecipient(id: Long) {
        viewModelScope.launch { db.campaignDao().deleteRecipient(id) }
    }

    fun resetFailedRecipients() {
        viewModelScope.launch {
            val all = recipients.value
            all.filter { it.status == CampaignStatus.FAILED }.forEach {
                db.campaignDao().updateStatus(it.id, CampaignStatus.PENDING, null, null)
            }
            showToast("Failed items queued for retry")
        }
    }

    fun startBulkSendQueue() {
        if (_bulkState.value.isRunning) return
        bulkJob = viewModelScope.launch {
            val pending = db.campaignDao().getByStatus(CampaignStatus.PENDING)
            if (pending.isEmpty()) {
                showToast("No pending recipients")
                return@launch
            }
            val cfg = settings.value
            val subjectTpl = _activeSubject.value
            val bodyTpl = _activeBody.value
            var sentInBatch = 0

            _bulkState.value = BulkQueueState(isRunning = true, currentStatusText = "Starting natural send queue...")

            for ((idx, rec) in pending.withIndex()) {
                while (_bulkState.value.isPaused) {
                    delay(400)
                }
                if (settings.value.sentTodayCount >= settings.value.dailyBulkLimit) {
                    _bulkState.value = BulkQueueState(
                        isRunning = false,
                        currentStatusText = "Daily safety cap reached (${settings.value.dailyBulkLimit}/day)"
                    )
                    showToast("Daily limit reached")
                    break
                }

                val vars = TemplateEngine.decodeVariables(rec.variablesJson)
                val renderedSubject = TemplateEngine.render(subjectTpl, vars)
                val renderedBody = TemplateEngine.render(bodyTpl, vars)

                _bulkState.value = _bulkState.value.copy(
                    currentStatusText = "Sending to ${rec.email} (${idx + 1}/${pending.size})",
                    isCoolingPause = false,
                    countdownSeconds = 0
                )

                val ok = repo.sendSinglePersonalizedEmail(rec.email, renderedSubject, renderedBody)
                if (ok) {
                    db.campaignDao().updateStatus(rec.id, CampaignStatus.SENT, null, System.currentTimeMillis())
                    repo.prefs.update { it.copy(sentTodayCount = it.sentTodayCount + 1) }
                    sentInBatch++
                } else {
                    db.campaignDao().updateStatus(rec.id, CampaignStatus.FAILED, "Gmail API send failed", null)
                }

                if (idx < pending.lastIndex) {
                    val isCooling = sentInBatch >= cfg.batchCoolingSize
                    val waitSec = if (isCooling) {
                        sentInBatch = 0
                        TemplateEngine.nextBatchCoolingSeconds(cfg.batchCoolingMinSec, cfg.batchCoolingMaxSec)
                    } else {
                        TemplateEngine.nextRandomDelaySeconds(cfg.bulkMinDelaySec, cfg.bulkMaxDelaySec)
                    }
                    for (left in waitSec downTo 1) {
                        while (_bulkState.value.isPaused) delay(400)
                        _bulkState.value = _bulkState.value.copy(
                            countdownSeconds = left,
                            isCoolingPause = isCooling,
                            currentStatusText = if (isCooling) {
                                "Batch cooling pause: ${left}s remaining"
                            } else {
                                "Next email in ${left}s (randomized delay)"
                            }
                        )
                        delay(1000)
                    }
                }
            }

            _bulkState.value = BulkQueueState(isRunning = false, currentStatusText = "Campaign queue finished")
            showToast("Bulk campaign completed")
        }
    }

    fun togglePauseBulkQueue() {
        val paused = !_bulkState.value.isPaused
        _bulkState.value = _bulkState.value.copy(
            isPaused = paused,
            currentStatusText = if (paused) "Queue paused" else "Resuming..."
        )
    }

    fun cancelBulkQueue() {
        bulkJob?.cancel()
        bulkJob = null
        _bulkState.value = BulkQueueState(isRunning = false, currentStatusText = "Queue stopped")
    }

    // ---- Settings & GitHub Auto-Updater ----

    fun updateSettings(transform: (AppSettings) -> AppSettings) {
        viewModelScope.launch { repo.prefs.update(transform) }
    }

    fun checkForAppUpdate(silent: Boolean = false) {
        viewModelScope.launch {
            _isCheckingUpdate.value = true
            val info = GitHubUpdater.checkLatestRelease(settings.value.githubRepoSlug)
            _isCheckingUpdate.value = false
            if (info != null) {
                _updateInfo.value = info
                repo.prefs.update {
                    it.copy(
                        latestKnownVersion = info.latestVersion,
                        updateBadgeVisible = info.isUpdateAvailable
                    )
                }
                if (info.isUpdateAvailable) {
                    NotificationHelper.showUpdateAlert(getApplication(), info.latestVersion)
                    if (!silent) showToast("New version v${info.latestVersion} available!")
                } else if (!silent) {
                    showToast("You're on the latest version")
                }
            } else if (!silent) {
                showToast("No GitHub release found yet for this repo")
            }
        }
    }

    fun downloadAndInstallUpdate(apkUrl: String) {
        viewModelScope.launch {
            _downloadProgress.value = 0f
            val file = GitHubUpdater.downloadApk(getApplication(), apkUrl) { p ->
                _downloadProgress.value = p
            }
            _downloadProgress.value = null
            if (file != null) {
                GitHubUpdater.launchInstaller(getApplication(), file)
            } else {
                showToast("APK download failed")
            }
        }
    }

    fun computeHealthScore(list: List<InboxMessage>): Int {
        if (list.isEmpty()) return 100
        val junkCount = list.count { it.bucket == PriorityBucket.JUNK }
        val ratio = junkCount.toFloat() / list.size.toFloat()
        return ((1f - ratio * 0.85f) * 100f).toInt().coerceIn(12, 100)
    }
}
