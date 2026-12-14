package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppPreferences
import com.example.data.XenoRepository
import com.example.network.AccountDto
import com.example.network.AdminUserDto
import com.example.network.GeneratedKeyDto
import com.example.network.GuildGloryResponse
import com.example.network.SupportTicketDto
import com.example.security.SecurityCheck
import com.example.security.SecurityStatus
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

@Immutable
data class ToastMessage(
    val id: Long = System.currentTimeMillis(),
    val title: String,
    val subtitle: String,
    val isError: Boolean = false
)

@Immutable
data class AccountUiModel(
    val uid: String,
    val nickname: String,
    val server: String,
    val password: String = "",
    val avatarIndex: Int,
    val isSelected: Boolean = false
)

@Immutable
data class TamperWarningPrompt(
    val warnings: Int,
    val reason: String,
    val message: String
)

@Immutable
data class XenoUiState(
    val isActivated: Boolean = false,
    val isAdmin: Boolean = false,
    val isVerifyingKey: Boolean = false,
    val licenseKeyInput: String = "",
    val userId: String = "CARLOS-MODZ-ZX6L-7D4E",
    val expiryDate: String = "14 Dec 2026 • 09:15 PM",
    val keyRemaining: String = "23h 45m left",
    val serverOnline: Boolean = true,
    val deviceLockEnabled: Boolean = true,
    val deviceId: String = "",
    val securityStatus: SecurityStatus? = null,
    val tamperWarnings: Int = 0,
    val isPermanentlyBlocked: Boolean = false,
    val tamperWarningPrompt: TamperWarningPrompt? = null,

    // Clean Single-Start Home Dashboard State
    val selectedMode: String = "BR", // "BR" or "CS"
    val selectedServer: String = "IND",
    val selectedRounds: String = "Unlimited",
    val selectedSquadUids: List<String> = emptyList(),
    val isBotRunning: Boolean = false,
    val isBotLoading: Boolean = false,
    val currentRound: Int = 4,
    val totalRounds: String = "Unlimited",
    val queuePosition: Int = 1,
    val elapsedSeconds: Int = 258,
    val progress: Float = 0.68f,
    val consoleLogs: List<String> = listOf(
        "> Live Console Log:",
        "[+] XENO Engine Ready.",
        "[+] Mode: BR Ranked (BR) | Server: IND",
        "[+] Tap START BOT to begin grinding ♡"
    ),

    // Accounts & Guild Tools
    val accounts: List<AccountUiModel> = emptyList(),
    val accountsPage: Int = 1,
    val hasMoreAccounts: Boolean = true,
    val searchQuery: String = "",
    val isAccountsLoading: Boolean = false,
    val guildGloryStats: GuildGloryResponse? = null,
    val isCheckingGlory: Boolean = false,

    // Support & Owner Reply Inbox
    val selectedScreenshotUri: Uri? = null,
    val supportNote: String = "",
    val isSendingSupport: Boolean = false,
    val supportInbox: List<SupportTicketDto> = emptyList(),
    val isInboxLoading: Boolean = false,

    // All-in-One Admin Control (only when isAdmin == true)
    val adminUsers: List<AdminUserDto> = emptyList(),
    val adminUserQuery: String = "",
    val isAdminLoading: Boolean = false,
    val generatedKeys: List<GeneratedKeyDto> = emptyList(),
    val adminSupportTickets: List<SupportTicketDto> = emptyList(),

    // Overlays & Toasts
    val activeToast: ToastMessage? = null,
    val showInAppMiniOverlay: Boolean = false,
    val isSystemOverlayActive: Boolean = false
) {
    val selectedModeLabel: String
        get() = if (selectedMode == "CS") "Clash Squad (CS)" else "BR Ranked (BR)"

    val filteredAccounts: List<AccountUiModel>
        get() {
            val q = searchQuery.trim()
            if (q.isEmpty()) return accounts
            return accounts.filter {
                it.nickname.contains(q, ignoreCase = true) ||
                    it.uid.contains(q, ignoreCase = true) ||
                    it.server.contains(q, ignoreCase = true)
            }
        }

    val selectedAccountCount: Int
        get() = accounts.count { it.isSelected }

    val allAccountsSelected: Boolean
        get() = accounts.isNotEmpty() && accounts.all { it.isSelected }

    val formattedElapsedTime: String
        get() {
            val mins = elapsedSeconds / 60
            val secs = elapsedSeconds % 60
            return "%02dm %02ds".format(mins, secs)
        }
}

class XenoViewModel(application: Application) : AndroidViewModel(application) {

    private val preferences = AppPreferences(application)
    private val repository = XenoRepository(application, preferences)

    private val _uiState = MutableStateFlow(XenoUiState())
    val uiState: StateFlow<XenoUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var statusPollJob: Job? = null
    private var toastDismissJob: Job? = null
    private var isHomeOrOverlayActive: Boolean = true

    init {
        val deviceId = SecurityCheck.getDeviceId(application)
        _uiState.update {
            it.copy(
                deviceId = deviceId,
                accounts = repository.defaultRoster().map { dto -> dto.toUi() }
            )
        }

        viewModelScope.launch {
            val session = preferences.sessionFlow.first()
            _uiState.update {
                it.copy(
                    licenseKeyInput = session.licenseKey,
                    isActivated = session.isActivated && !session.isPermanentlyBlocked,
                    isAdmin = session.isAdmin,
                    userId = session.userId,
                    expiryDate = session.expiryDate,
                    keyRemaining = session.remainingTime,
                    selectedMode = session.selectedMode,
                    selectedServer = session.selectedServer,
                    selectedRounds = session.selectedRounds,
                    totalRounds = session.selectedRounds,
                    showInAppMiniOverlay = session.miniOverlayEnabled,
                    tamperWarnings = session.tamperWarnings,
                    isPermanentlyBlocked = session.isPermanentlyBlocked
                )
            }
            repository.syncServerConfigFromFirebase()
            runIntegrityCheck()
            if (session.isActivated && !session.isPermanentlyBlocked) {
                refreshInitialData(session.isAdmin)
            }
        }
    }

    fun runIntegrityCheck() {
        viewModelScope.launch {
            val status = SecurityCheck.verifyAppIntegrity(getApplication())
            _uiState.update { it.copy(securityStatus = status) }

            if (!status.isSecure) {
                val state = _uiState.value
                val report = repository.reportTamper(
                    key = state.licenseKeyInput,
                    reason = status.statusLabel,
                    certSha256 = status.certSha256,
                    assetDigest = status.assetManifestDigest
                )
                if (report.blocked || report.warnings >= 3) {
                    stopActiveLoops()
                    _uiState.update {
                        it.copy(
                            tamperWarnings = 3,
                            isPermanentlyBlocked = true,
                            isActivated = false,
                            isBotRunning = false,
                            tamperWarningPrompt = null
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            tamperWarnings = report.warnings,
                            tamperWarningPrompt = TamperWarningPrompt(
                                warnings = report.warnings,
                                reason = status.statusLabel,
                                message = "Security Warning ${report.warnings}/3: Tampering detected. 3 warnings will permanently block your access"
                            )
                        )
                    }
                }
            }
        }
    }

    private fun certSha(): String = _uiState.value.securityStatus?.certSha256.orEmpty()
    private fun assetDigest(): String = _uiState.value.securityStatus?.assetManifestDigest.orEmpty()

    fun setHomeOrOverlayActive(active: Boolean) {
        if (isHomeOrOverlayActive == active) return
        isHomeOrOverlayActive = active
        if (active && _uiState.value.isActivated && _uiState.value.isBotRunning) {
            startStatusPollingLoop()
        } else if (!active) {
            statusPollJob?.cancel()
            statusPollJob = null
        }
    }

    fun onLicenseKeyChanged(value: String) {
        _uiState.update { it.copy(licenseKeyInput = value.uppercase()) }
    }

    fun activateKey(overrideKey: String? = null) {
        val state = _uiState.value
        if (state.isPermanentlyBlocked) return

        val keyToVerify = (overrideKey ?: state.licenseKeyInput).trim()
        if (keyToVerify.isEmpty()) {
            showToast("License Key Required", "Enter a valid XENO-XXXX-XXXX key.", isError = true)
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isVerifyingKey = true, licenseKeyInput = keyToVerify) }
            val result = repository.verifyKey(keyToVerify, certSha(), assetDigest())
            result.onSuccess { res ->
                if (res.blocked) {
                    _uiState.update {
                        it.copy(
                            isVerifyingKey = false,
                            isActivated = false,
                            isPermanentlyBlocked = true,
                            tamperWarnings = 3
                        )
                    }
                    return@onSuccess
                }
                _uiState.update {
                    it.copy(
                        isVerifyingKey = false,
                        isActivated = true,
                        isAdmin = res.isAdmin,
                        userId = res.userId.ifBlank { it.userId },
                        expiryDate = res.expiresAt.ifBlank { it.expiryDate },
                        keyRemaining = res.remainingTime.ifBlank { it.keyRemaining },
                        serverOnline = res.serverOnline,
                        deviceLockEnabled = res.deviceLocked,
                        tamperWarnings = res.warnings
                    )
                }
                showToast("Key Activated Successfully!", res.message ?: "Enjoy your journey ♡")
                refreshInitialData(res.isAdmin)
            }.onFailure { err ->
                _uiState.update { it.copy(isVerifyingKey = false) }
                showToast("Activation Failed", err.message ?: "Unable to verify license key.", isError = true)
            }
        }
    }

    fun activateTrialKey() = activateKey("XENO-FREE-24HR")

    fun logoutSession() {
        stopActiveLoops()
        viewModelScope.launch {
            preferences.clearActivation()
            _uiState.update {
                it.copy(
                    isActivated = false,
                    isAdmin = false,
                    isBotRunning = false,
                    showInAppMiniOverlay = false
                )
            }
            showToast("Session Locked", "Enter your key to unlock again.")
        }
    }

    // Single-Start Bot Flow (POST /api/start, POST /api/stop, GET /api/status)
    fun launchBot(
        mode: String,
        server: String,
        squadUids: List<String>,
        rounds: String
    ) {
        val state = _uiState.value
        if (state.isBotLoading) return

        viewModelScope.launch {
            preferences.saveBotConfig(mode, server, rounds)
            _uiState.update {
                it.copy(
                    isBotLoading = true,
                    selectedMode = mode,
                    selectedServer = server,
                    selectedSquadUids = squadUids,
                    selectedRounds = rounds
                )
            }
            repository.startBot(mode, server, squadUids, rounds, certSha(), assetDigest())
                .onSuccess { status ->
                    _uiState.update {
                        it.copy(
                            isBotLoading = false,
                            isBotRunning = status.running,
                            currentRound = status.currentRound.coerceAtLeast(1),
                            totalRounds = status.totalRounds,
                            queuePosition = status.queuePosition,
                            elapsedSeconds = status.elapsedSeconds,
                            progress = status.progress.coerceIn(0.05f, 1f),
                            serverOnline = status.serverOnline,
                            consoleLogs = status.consoleLogs
                        )
                    }
                    startActiveLoops()
                    showToast("Bot Started", "${if (mode == "CS") "Clash Squad" else "BR Ranked"} on $server ($rounds)")
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isBotLoading = false) }
                    showToast("Start Failed", err.message ?: "Unable to start bot", isError = true)
                }
        }
    }

    fun stopBot() {
        val state = _uiState.value
        if (state.isBotLoading || !state.isBotRunning) return

        viewModelScope.launch {
            _uiState.update { it.copy(isBotLoading = true) }
            repository.stopBot(state.selectedMode, state.selectedServer, certSha(), assetDigest())
                .onSuccess { status ->
                    stopActiveLoops()
                    _uiState.update {
                        it.copy(
                            isBotLoading = false,
                            isBotRunning = false,
                            queuePosition = 0,
                            consoleLogs = status.consoleLogs.ifEmpty { it.consoleLogs }
                        )
                    }
                    showToast("Bot Stopped", "Automation safely paused.")
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isBotLoading = false) }
                    showToast("Stop Failed", err.message ?: "Network error", isError = true)
                }
        }
    }

    private fun refreshInitialData(isAdmin: Boolean) {
        val state = _uiState.value
        viewModelScope.launch {
            repository.fetchBotStatus(state.selectedMode, state.selectedServer, state.selectedRounds, certSha(), assetDigest())
                .onSuccess { status ->
                    _uiState.update {
                        it.copy(
                            isBotRunning = status.running,
                            selectedMode = status.mode.ifBlank { it.selectedMode },
                            currentRound = status.currentRound,
                            totalRounds = status.totalRounds,
                            queuePosition = status.queuePosition,
                            elapsedSeconds = status.elapsedSeconds,
                            progress = status.progress,
                            serverOnline = status.serverOnline,
                            keyRemaining = status.keyRemaining.ifBlank { it.keyRemaining },
                            consoleLogs = status.consoleLogs.ifEmpty { it.consoleLogs }
                        )
                    }
                    if (status.running) startActiveLoops()
                }
            loadAccounts(page = 1, silent = true)
            refreshSupportInbox(silent = true)
            if (isAdmin) {
                loadAdminUsers()
                loadAdminSupportTickets()
            }
        }
    }

    private fun startActiveLoops() {
        startTimerLoop()
        if (isHomeOrOverlayActive) startStatusPollingLoop()
    }

    private fun stopActiveLoops() {
        timerJob?.cancel()
        timerJob = null
        statusPollJob?.cancel()
        statusPollJob = null
    }

    private fun startTimerLoop() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                _uiState.update { state ->
                    if (!state.isBotRunning) return@update state
                    val nextElapsed = state.elapsedSeconds + 1
                    val nextProgress = ((state.progress + 0.008f) % 1.0f).coerceAtLeast(0.12f)
                    state.copy(elapsedSeconds = nextElapsed, progress = nextProgress)
                }
            }
        }
    }

    private fun startStatusPollingLoop() {
        if (statusPollJob?.isActive == true) return
        statusPollJob = viewModelScope.launch {
            while (isActive && isHomeOrOverlayActive && _uiState.value.isBotRunning) {
                delay(4000L)
                val s = _uiState.value
                if (!s.isBotRunning || !isHomeOrOverlayActive) break
                repository.fetchBotStatus(s.selectedMode, s.selectedServer, s.selectedRounds, certSha(), assetDigest())
                    .onSuccess { status ->
                        _uiState.update { cur ->
                            cur.copy(
                                serverOnline = status.serverOnline,
                                keyRemaining = status.keyRemaining.ifBlank { cur.keyRemaining },
                                currentRound = status.currentRound.coerceAtLeast(cur.currentRound),
                                totalRounds = status.totalRounds,
                                queuePosition = status.queuePosition,
                                consoleLogs = status.consoleLogs.ifEmpty { cur.consoleLogs }
                            )
                        }
                    }
            }
        }
    }

    // Accounts & Guild Tools
    fun makeAccounts(server: String, count: Int, fastMode: Boolean) {
        viewModelScope.launch {
            repository.generateAccounts(server, count, fastMode, certSha(), assetDigest())
                .onSuccess { created ->
                    val newUi = created.map { it.toUi() }
                    _uiState.update { state ->
                        state.copy(accounts = (newUi + state.accounts).distinctBy { it.uid })
                    }
                    showToast("Accounts Generated", "${created.size} $server account(s) added.")
                }
                .onFailure { err ->
                    showToast("Generation Failed", err.message ?: "Error creating accounts", isError = true)
                }
        }
    }

    fun joinGuild(guildId: String, uids: List<String>) {
        if (guildId.isBlank() || uids.isEmpty()) {
            showToast("Missing Input", "Enter a Guild ID and select at least 1 account.", isError = true)
            return
        }
        viewModelScope.launch {
            repository.joinGuild(guildId.trim(), uids, certSha(), assetDigest())
                .onSuccess { msg -> showToast("Join Guild Queued", msg) }
                .onFailure { err -> showToast("Join Guild Failed", err.message ?: "Request failed", isError = true) }
        }
    }

    fun checkGuildGlory(guildId: String) {
        if (guildId.isBlank()) {
            showToast("Guild ID Required", "Enter a Guild ID to inspect stats.", isError = true)
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isCheckingGlory = true) }
            repository.checkGuildGlory(guildId.trim(), certSha(), assetDigest())
                .onSuccess { stats ->
                    _uiState.update { it.copy(isCheckingGlory = false, guildGloryStats = stats) }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isCheckingGlory = false) }
                    showToast("Glory Lookup Failed", err.message ?: "Unavailable", isError = true)
                }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun toggleSelectAll() {
        _uiState.update { state ->
            val target = !state.allAccountsSelected
            state.copy(accounts = state.accounts.map { it.copy(isSelected = target) })
        }
    }

    fun toggleAccountSelection(uid: String) {
        _uiState.update { state ->
            state.copy(
                accounts = state.accounts.map {
                    if (it.uid == uid) it.copy(isSelected = !it.isSelected) else it
                }
            )
        }
    }

    fun deleteAccount(uid: String) {
        viewModelScope.launch {
            repository.deleteAccounts(listOf(uid), deleteAll = false, certSha(), assetDigest())
            _uiState.update { state ->
                state.copy(accounts = state.accounts.filterNot { it.uid == uid })
            }
            showToast("Account Removed", "UID $uid removed from squad list.")
        }
    }

    fun deleteSelectedAccounts() {
        val selected = _uiState.value.accounts.filter { it.isSelected }.map { it.uid }
        if (selected.isEmpty()) {
            showToast("Nothing Selected", "Select at least one account first.", isError = true)
            return
        }
        viewModelScope.launch {
            repository.deleteAccounts(selected, deleteAll = false, certSha(), assetDigest())
            _uiState.update { state ->
                state.copy(accounts = state.accounts.filterNot { it.isSelected })
            }
            showToast("Accounts Deleted", "${selected.size} selected account(s) removed.")
        }
    }

    fun deleteAllAccounts() {
        val count = _uiState.value.accounts.size
        if (count == 0) return
        viewModelScope.launch {
            repository.deleteAccounts(emptyList(), deleteAll = true, certSha(), assetDigest())
            _uiState.update { it.copy(accounts = emptyList(), hasMoreAccounts = false) }
            showToast("All Accounts Cleared", "Removed $count account(s).")
        }
    }

    fun loadAccounts(page: Int = 1, silent: Boolean = false) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAccountsLoading = true) }
            repository.fetchAccounts(page, certSha(), assetDigest())
                .onSuccess { res ->
                    val incoming = res.accounts.map { it.toUi() }
                    _uiState.update { state ->
                        val updated = if (page == 1) incoming else (state.accounts + incoming).distinctBy { it.uid }
                        state.copy(
                            isAccountsLoading = false,
                            accounts = updated,
                            accountsPage = page,
                            hasMoreAccounts = res.hasMore
                        )
                    }
                    if (!silent) {
                        showToast("Names Loaded", "Synced ${incoming.size} account(s) (Page $page).")
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isAccountsLoading = false) }
                    if (!silent) showToast("Sync Failed", err.message ?: "Could not load accounts.", isError = true)
                }
        }
    }

    fun loadNextAccountsPage() {
        val state = _uiState.value
        if (!state.isAccountsLoading && state.hasMoreAccounts) {
            loadAccounts(page = state.accountsPage + 1, silent = false)
        }
    }

    fun importAccountsFromText(rawText: String) {
        val lines = rawText.lines().map { it.trim() }.filter { it.isNotEmpty() }
        if (lines.isEmpty()) {
            showToast("Import Empty", "Paste UID:PASS or Nickname,UID,Server lines.", isError = true)
            return
        }
        val parsed = lines.mapIndexed { idx, line ->
            val parts = line.split(",", "|", ":", "\t").map { it.trim() }.filter { it.isNotEmpty() }
            when {
                parts.size >= 3 -> AccountDto(parts[1], parts[0], parts[2].uppercase(), avatarIndex = idx % 5)
                parts.size == 2 -> {
                    val firstNumeric = parts[0].all { it.isDigit() }
                    if (firstNumeric) {
                        AccountDto(parts[0], "XENO_${parts[0].takeLast(4)}", _uiState.value.selectedServer, parts[1], idx % 5)
                    } else {
                        AccountDto(parts[1], parts[0], _uiState.value.selectedServer, avatarIndex = idx % 5)
                    }
                }
                else -> AccountDto(parts[0], "SQUAD_${parts[0].takeLast(4)}", _uiState.value.selectedServer, avatarIndex = idx % 5)
            }
        }
        viewModelScope.launch {
            val merged = (_uiState.value.accounts.map { it.toDto() } + parsed).distinctBy { it.uid }
            repository.importAccounts(merged, certSha(), assetDigest())
                .onSuccess { list ->
                    _uiState.update { it.copy(accounts = list.map { dto -> dto.toUi() }) }
                    showToast("Import Complete", "${parsed.size} account(s) imported.")
                }
                .onFailure { err ->
                    showToast("Import Failed", err.message ?: "Server rejected import.", isError = true)
                }
        }
    }

    fun formatAccountsExportText(): String {
        return _uiState.value.accounts.joinToString("\n") { acc ->
            if (acc.password.isNotBlank()) "${acc.uid}:${acc.password}" else "${acc.nickname},${acc.uid},${acc.server}"
        }
    }

    // Support & Owner Inbox
    fun onScreenshotSelected(uri: Uri?) {
        _uiState.update { it.copy(selectedScreenshotUri = uri) }
        if (uri != null) showToast("Screenshot Attached", "Ready to send to owner.")
    }

    fun onSupportNoteChanged(note: String) {
        _uiState.update { it.copy(supportNote = note) }
    }

    fun sendSupportTicket() {
        val state = _uiState.value
        if (state.selectedScreenshotUri == null && state.supportNote.isBlank()) {
            showToast("Attachment or Note Needed", "Select a screenshot or describe your issue.", isError = true)
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSendingSupport = true) }
            repository.sendSupportTicket(
                userId = state.userId,
                note = state.supportNote.ifBlank { "Screenshot attached from XENO MODZZ" },
                screenshotUri = state.selectedScreenshotUri,
                certSha256 = certSha(),
                assetDigest = assetDigest()
            ).onSuccess { res ->
                _uiState.update {
                    it.copy(isSendingSupport = false, selectedScreenshotUri = null, supportNote = "")
                }
                showToast("Sent to Support!", res.message.ifBlank { "Ticket ${res.ticketId ?: ""} submitted." })
                refreshSupportInbox(silent = true)
            }.onFailure { err ->
                _uiState.update { it.copy(isSendingSupport = false) }
                showToast("Upload Failed", err.message ?: "Could not reach support server.", isError = true)
            }
        }
    }

    fun refreshSupportInbox(silent: Boolean = false) {
        viewModelScope.launch {
            _uiState.update { it.copy(isInboxLoading = true) }
            repository.fetchSupportInbox(certSha(), assetDigest())
                .onSuccess { tickets ->
                    _uiState.update { it.copy(isInboxLoading = false, supportInbox = tickets) }
                }
                .onFailure {
                    _uiState.update { it.copy(isInboxLoading = false) }
                    if (!silent) showToast("Inbox Refresh Failed", "Could not sync owner replies.", isError = true)
                }
        }
    }

    // All-in-One Admin Control (isAdmin == true)
    fun onAdminQueryChanged(query: String) {
        _uiState.update { it.copy(adminUserQuery = query) }
        loadAdminUsers(query)
    }

    fun loadAdminUsers(query: String = _uiState.value.adminUserQuery) {
        if (!_uiState.value.isAdmin) return
        viewModelScope.launch {
            _uiState.update { it.copy(isAdminLoading = true) }
            repository.fetchAdminUsers(query, 1, certSha(), assetDigest())
                .onSuccess { res ->
                    _uiState.update { it.copy(isAdminLoading = false, adminUsers = res.users) }
                }
                .onFailure {
                    _uiState.update { it.copy(isAdminLoading = false) }
                }
        }
    }

    fun performAdminAction(targetUserId: String, action: String, days: Int? = null) {
        if (!_uiState.value.isAdmin) return
        viewModelScope.launch {
            repository.performAdminUserAction(targetUserId, action, days, certSha(), assetDigest())
                .onSuccess { msg ->
                    _uiState.update { state ->
                        val updatedUsers = state.adminUsers.map { user ->
                            if (user.userId != targetUserId) user
                            else when (action) {
                                "block" -> user.copy(isBlocked = true)
                                "unblock" -> user.copy(isBlocked = false, isRevoked = false)
                                "reset_warnings" -> user.copy(tamperWarnings = 0, isBlocked = false)
                                "reset_device" -> user.copy(deviceLocked = false, deviceId = "UNBOUND")
                                "extend_days" -> user.copy(keyExpiry = "+${days ?: 7}d extended")
                                "reset_2h" -> user.copy(keyExpiry = "2h 00m")
                                "revoke" -> user.copy(isRevoked = true, keyExpiry = "REVOKED")
                                else -> user
                            }
                        }
                        state.copy(adminUsers = updatedUsers)
                    }
                    showToast("Admin Action Applied", msg)
                }
                .onFailure { err ->
                    showToast("Action Failed", err.message ?: "Admin request rejected", isError = true)
                }
        }
    }

    fun generateAdminKeys(days: Int, count: Int) {
        if (!_uiState.value.isAdmin) return
        viewModelScope.launch {
            repository.generateKeys(days.coerceAtLeast(1), count.coerceIn(1, 50), certSha(), assetDigest())
                .onSuccess { keys ->
                    _uiState.update { it.copy(generatedKeys = keys + it.generatedKeys) }
                    showToast("Keys Generated", "Created ${keys.size} key(s) for ${days}d.")
                }
                .onFailure { err ->
                    showToast("Generation Failed", err.message ?: "Unable to generate keys", isError = true)
                }
        }
    }

    fun loadAdminSupportTickets() {
        if (!_uiState.value.isAdmin) return
        viewModelScope.launch {
            _uiState.update { it.copy(isAdminLoading = true) }
            repository.fetchAdminSupportTickets(certSha(), assetDigest())
                .onSuccess { tickets ->
                    _uiState.update { it.copy(isAdminLoading = false, adminSupportTickets = tickets) }
                }
                .onFailure {
                    _uiState.update { it.copy(isAdminLoading = false) }
                }
        }
    }

    fun replyAdminSupportTicket(ticketId: String, reply: String) {
        if (!_uiState.value.isAdmin || reply.isBlank()) return
        viewModelScope.launch {
            repository.replySupportTicket(ticketId, reply.trim(), certSha(), assetDigest())
                .onSuccess { msg ->
                    _uiState.update { state ->
                        val updatedAdmin = state.adminSupportTickets.map {
                            if (it.ticketId == ticketId) it.copy(adminReply = reply.trim()) else it
                        }
                        val updatedInbox = state.supportInbox.map {
                            if (it.ticketId == ticketId) it.copy(adminReply = reply.trim()) else it
                        }
                        state.copy(adminSupportTickets = updatedAdmin, supportInbox = updatedInbox)
                    }
                    showToast("Reply Sent", msg)
                }
                .onFailure { err ->
                    showToast("Reply Failed", err.message ?: "Could not deliver reply", isError = true)
                }
        }
    }

    // Overlays & Toasts
    fun toggleInAppMiniOverlay() {
        val next = !_uiState.value.showInAppMiniOverlay
        _uiState.update { it.copy(showInAppMiniOverlay = next) }
        viewModelScope.launch { preferences.setMiniOverlayEnabled(next) }
    }

    fun setInAppMiniOverlay(visible: Boolean) {
        _uiState.update { it.copy(showInAppMiniOverlay = visible) }
        viewModelScope.launch { preferences.setMiniOverlayEnabled(visible) }
    }

    fun setSystemOverlayActive(active: Boolean) {
        _uiState.update { it.copy(isSystemOverlayActive = active) }
    }

    fun showToast(title: String, subtitle: String, isError: Boolean = false) {
        toastDismissJob?.cancel()
        val msg = ToastMessage(title = title, subtitle = subtitle, isError = isError)
        _uiState.update { it.copy(activeToast = msg) }
        toastDismissJob = viewModelScope.launch {
            delay(3600L)
            dismissToast()
        }
    }

    fun dismissToast() {
        toastDismissJob?.cancel()
        _uiState.update { it.copy(activeToast = null) }
    }

    override fun onCleared() {
        super.onCleared()
        stopActiveLoops()
    }
}

private fun AccountDto.toUi(): AccountUiModel = AccountUiModel(
    uid = uid,
    nickname = nickname,
    server = server,
    password = password,
    avatarIndex = avatarIndex
)

private fun AccountUiModel.toDto(): AccountDto = AccountDto(
    uid = uid,
    nickname = nickname,
    server = server,
    password = password,
    avatarIndex = avatarIndex
)
