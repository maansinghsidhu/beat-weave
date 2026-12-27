package com.northfield.beatweave.ui

import android.app.Activity
import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.northfield.beatweave.data.BeatWeaveRepository
import com.northfield.beatweave.data.billing.BillingUiState
import com.northfield.beatweave.data.export.AndroidDocumentExporter
import com.northfield.beatweave.data.local.BeatWeaveSettings
import com.northfield.beatweave.data.local.ThemeModePreference
import com.northfield.beatweave.data.remote.CloudAccountState
import com.northfield.beatweave.domain.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.UUID

enum class StudioLens(val label: String) {
    CORKBOARD("Corkboard"),
    CHARACTER_WEB("Web"),
    WORD_SPRINT("Sprint"),
    STUDIO_VAULT("Vault"),
}

data class SprintTimerState(
    val selectedDurationMinutes: Int = 15,
    val remainingSeconds: Int = 15 * 60,
    val isRunning: Boolean = false,
    val selectedBeatId: String? = null,
    val draftText: String = "",
    val quickLoggedWords: String = "",
    val markBeatDoneOnLog: Boolean = false,
)

data class StudioUiState(
    val isLoading: Boolean = true,
    val currentLens: StudioLens = StudioLens.CORKBOARD,
    val isCorkboardListMode: Boolean = false,
    val showNewBeatDialog: Boolean = false,
    val editingBeat: BeatCard? = null,
    val showPaywallSheet: Boolean = false,
    val showCreateNovelDialog: Boolean = false,
    val novels: List<NovelProject> = emptyList(),
    val activeNovel: NovelProject? = null,
    val beats: List<BeatCard> = emptyList(),
    val characters: List<CharacterNode> = emptyList(),
    val edges: List<CharacterEdge> = emptyList(),
    val sprints: List<WordSprintSession> = emptyList(),
    val snapshots: List<ProjectSnapshot> = emptyList(),
    val pacingSummary: PacingSummary? = null,
    val settings: BeatWeaveSettings = BeatWeaveSettings(),
    val effectiveTier: AppTier = AppTier.FREE,
    val billingState: BillingUiState = BillingUiState(),
    val cloudAccount: CloudAccountState = CloudAccountState(),
    val sprintTimer: SprintTimerState = SprintTimerState(),
    val isAuditing: Boolean = false,
    val auditReport: ContinuityAuditReport? = null,
    val statusBanner: String? = null,
)

class StudioViewModel(
    private val repository: BeatWeaveRepository,
    private val exporter: AndroidDocumentExporter,
) : ViewModel() {

    private val localUiState = MutableStateFlow(LocalControlState())
    private var timerJob: Job? = null

    private data class LocalControlState(
        val isLoading: Boolean = true,
        val currentLens: StudioLens = StudioLens.CORKBOARD,
        val isCorkboardListMode: Boolean = false,
        val showNewBeatDialog: Boolean = false,
        val editingBeat: BeatCard? = null,
        val showPaywallSheet: Boolean = false,
        val showCreateNovelDialog: Boolean = false,
        val sprintTimer: SprintTimerState = SprintTimerState(),
        val isAuditing: Boolean = false,
        val auditReport: ContinuityAuditReport? = null,
        val statusBanner: String? = null,
    )

    private data class DomainBundle(
        val novels: List<NovelProject>,
        val activeNovel: NovelProject?,
        val beats: List<BeatCard>,
        val characters: List<CharacterNode>,
        val edges: List<CharacterEdge>,
        val sprints: List<WordSprintSession>,
        val snapshots: List<ProjectSnapshot>,
    )

    private data class PlatformBundle(
        val settings: BeatWeaveSettings,
        val effectiveTier: AppTier,
        val billing: BillingUiState,
        val cloud: CloudAccountState,
    )

    private val domainFlow: Flow<DomainBundle> = combine(
        repository.novelsFlow,
        repository.activeNovelFlow,
        repository.activeBeatsFlow,
        repository.activeCharactersFlow,
        repository.activeEdgesFlow,
    ) { novels, activeNovel, beats, characters, edges ->
        DomainBundle(
            novels = novels,
            activeNovel = activeNovel,
            beats = beats,
            characters = characters,
            edges = edges,
            sprints = emptyList(),
            snapshots = emptyList(),
        )
    }.combine(
        combine(repository.activeSprintsFlow, repository.activeSnapshotsFlow) { sprints, snapshots ->
            sprints to snapshots
        },
    ) { bundle, (sprints, snapshots) ->
        bundle.copy(sprints = sprints, snapshots = snapshots)
    }

    private val platformFlow: Flow<PlatformBundle> = combine(
        repository.settingsFlow,
        repository.effectiveTierFlow,
        repository.billingState,
        repository.cloudAccountState,
    ) { settings, tier, billing, cloud ->
        PlatformBundle(settings, tier, billing, cloud)
    }

    val uiState: StateFlow<StudioUiState> = combine(
        localUiState,
        domainFlow,
        platformFlow,
    ) { local, domain, platform ->
        val today = LocalDate.now().toEpochDay()
        val pacing = domain.activeNovel?.let { novel ->
            BeatPacingEngine.computePacingSummary(
                novel = novel,
                beats = domain.beats,
                sprints = domain.sprints,
                todayEpochDay = today,
            )
        }
        val selectedBeatId = local.sprintTimer.selectedBeatId
            ?.takeIf { id -> domain.beats.any { it.id == id } }
            ?: pacing?.nextUncompletedBeat?.id
            ?: domain.beats.firstOrNull()?.id

        StudioUiState(
            isLoading = local.isLoading,
            currentLens = local.currentLens,
            isCorkboardListMode = local.isCorkboardListMode,
            showNewBeatDialog = local.showNewBeatDialog,
            editingBeat = local.editingBeat,
            showPaywallSheet = local.showPaywallSheet,
            showCreateNovelDialog = local.showCreateNovelDialog,
            novels = domain.novels,
            activeNovel = domain.activeNovel,
            beats = domain.beats,
            characters = domain.characters,
            edges = domain.edges,
            sprints = domain.sprints,
            snapshots = domain.snapshots,
            pacingSummary = pacing,
            settings = platform.settings,
            effectiveTier = platform.effectiveTier,
            billingState = platform.billing,
            cloudAccount = platform.cloud,
            sprintTimer = local.sprintTimer.copy(selectedBeatId = selectedBeatId),
            isAuditing = local.isAuditing,
            auditReport = local.auditReport,
            statusBanner = local.statusBanner,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StudioUiState(),
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            repository.startBilling()
            localUiState.update { it.copy(isLoading = false) }
        }
    }

    fun onResumeRefresh() {
        repository.refreshBilling(fromRestoreButton = false)
    }

    fun handleLaunchIntentAction(action: String?) {
        when (action) {
            "com.northfield.beatweave.ACTION_START_SPRINT_15" -> {
                localUiState.update {
                    it.copy(
                        currentLens = StudioLens.WORD_SPRINT,
                        sprintTimer = it.sprintTimer.copy(
                            selectedDurationMinutes = 15,
                            remainingSeconds = 15 * 60,
                        ),
                    )
                }
                startSprintTimer()
            }
            "com.northfield.beatweave.ACTION_NEW_BEAT" -> {
                localUiState.update {
                    it.copy(
                        currentLens = StudioLens.CORKBOARD,
                        showNewBeatDialog = true,
                    )
                }
            }
        }
    }

    fun selectLens(lens: StudioLens) {
        localUiState.update { it.copy(currentLens = lens) }
    }

    fun toggleCorkboardListMode() {
        localUiState.update { it.copy(isCorkboardListMode = !it.isCorkboardListMode) }
    }

    fun setShowNewBeatDialog(show: Boolean) {
        localUiState.update { it.copy(showNewBeatDialog = show) }
    }

    fun setEditingBeat(beat: BeatCard?) {
        localUiState.update { it.copy(editingBeat = beat) }
    }

    fun setShowPaywallSheet(show: Boolean) {
        localUiState.update { it.copy(showPaywallSheet = show) }
    }

    fun setShowCreateNovelDialog(show: Boolean) {
        localUiState.update { it.copy(showCreateNovelDialog = show) }
    }

    fun clearStatusBanner() {
        localUiState.update { it.copy(statusBanner = null) }
        repository.clearBillingMessage()
    }

    fun selectNovel(novelId: String) {
        viewModelScope.launch {
            repository.selectNovel(novelId)
            localUiState.update { it.copy(auditReport = null) }
        }
    }

    fun createNovel(
        title: String,
        logline: String,
        genre: String,
        targetTotalWords: Int,
        templateType: BeatTemplateType,
    ) {
        val current = uiState.value
        val requiresPro = current.novels.isNotEmpty() || templateType.isProOnly
        if (requiresPro && current.effectiveTier != AppTier.PRO) {
            localUiState.update {
                it.copy(
                    showCreateNovelDialog = false,
                    showPaywallSheet = true,
                    statusBanner = "Multiple projects & advanced templates require BeatWeave Pro.",
                )
            }
            return
        }
        viewModelScope.launch {
            repository.createNovel(title, logline, genre, targetTotalWords, templateType)
            localUiState.update {
                it.copy(
                    showCreateNovelDialog = false,
                    statusBanner = "Created '$title' with ${BeatPacingEngine.templatesFor(templateType).size} beats.",
                )
            }
        }
    }

    fun deleteNovel(novelId: String) {
        viewModelScope.launch {
            repository.deleteNovel(novelId)
            localUiState.update { it.copy(statusBanner = "Novel deleted.") }
        }
    }

    fun addBeat(
        title: String,
        beatName: String,
        act: BeatAct,
        targetPercent: Int,
        synopsis: String,
        povCharacter: String,
        targetWordCount: Int,
        emotionalCharge: Int,
    ) {
        val novelId = uiState.value.activeNovel?.id ?: return
        viewModelScope.launch {
            repository.addNewBeat(
                novelId = novelId,
                title = title,
                beatName = beatName,
                act = act,
                targetPercent = targetPercent,
                synopsis = synopsis,
                povCharacter = povCharacter,
                targetWordCount = targetWordCount,
                emotionalCharge = emotionalCharge,
            )
            localUiState.update {
                it.copy(
                    showNewBeatDialog = false,
                    statusBanner = "Pinned '$title' to ${act.displayLabel}.",
                )
            }
        }
    }

    fun saveBeat(beat: BeatCard) {
        viewModelScope.launch {
            repository.upsertBeat(beat)
            localUiState.update {
                it.copy(
                    editingBeat = null,
                    statusBanner = "Updated '${beat.title}'.",
                )
            }
        }
    }

    fun moveBeat(beatId: String, delta: Int) {
        val novelId = uiState.value.activeNovel?.id ?: return
        viewModelScope.launch {
            repository.moveBeat(novelId, beatId, delta)
        }
    }

    fun toggleBeatCompleted(beat: BeatCard) {
        viewModelScope.launch {
            repository.upsertBeat(beat.copy(isCompleted = !beat.isCompleted))
        }
    }

    fun deleteBeat(beatId: String) {
        val novelId = uiState.value.activeNovel?.id ?: return
        viewModelScope.launch {
            repository.deleteBeat(novelId, beatId)
            localUiState.update {
                it.copy(
                    editingBeat = null,
                    statusBanner = "Beat card removed.",
                )
            }
        }
    }

    fun addCharacter(
        name: String,
        role: CharacterRole,
        arcSummary: String,
    ) {
        val novelId = uiState.value.activeNovel?.id ?: return
        val existingCount = uiState.value.characters.size
        val angle = existingCount * 1.15f
        val x = (0.5f + 0.28f * kotlin.math.cos(angle.toDouble()).toFloat()).coerceIn(0.14f, 0.86f)
        val y = (0.5f + 0.26f * kotlin.math.sin(angle.toDouble()).toFloat()).coerceIn(0.14f, 0.86f)
        val node = CharacterNode(
            id = "char_${UUID.randomUUID().toString().take(8)}",
            novelId = novelId,
            name = name.trim(),
            role = role,
            arcSummary = arcSummary.trim(),
            xFraction = x,
            yFraction = y,
            updatedAtEpochMs = System.currentTimeMillis(),
        )
        viewModelScope.launch {
            repository.upsertCharacter(node)
            localUiState.update { it.copy(statusBanner = "Added character '${node.name}'.") }
        }
    }

    fun updateCharacter(character: CharacterNode) {
        viewModelScope.launch {
            repository.upsertCharacter(character)
            localUiState.update { it.copy(statusBanner = "Saved '${character.name}'.") }
        }
    }

    fun moveCharacterOnWeb(character: CharacterNode, xFraction: Float, yFraction: Float) {
        viewModelScope.launch {
            repository.updateCharacterPosition(character, xFraction, yFraction)
        }
    }

    fun deleteCharacter(characterId: String) {
        viewModelScope.launch {
            repository.deleteCharacter(characterId)
            localUiState.update { it.copy(statusBanner = "Character & linked arcs removed.") }
        }
    }

    fun addCharacterEdge(
        fromId: String,
        toId: String,
        relationType: CharacterRelationType,
        tensionNote: String,
    ) {
        val novelId = uiState.value.activeNovel?.id ?: return
        viewModelScope.launch {
            repository.addCharacterEdge(novelId, fromId, toId, relationType, tensionNote)
            localUiState.update {
                it.copy(statusBanner = "Connected ${relationType.displayLabel} arc.")
            }
        }
    }

    fun deleteCharacterEdge(edgeId: String) {
        viewModelScope.launch {
            repository.deleteCharacterEdge(edgeId)
        }
    }

    fun selectSprintDuration(minutes: Int) {
        timerJob?.cancel()
        localUiState.update {
            it.copy(
                sprintTimer = it.sprintTimer.copy(
                    selectedDurationMinutes = minutes,
                    remainingSeconds = minutes * 60,
                    isRunning = false,
                ),
            )
        }
    }

    fun selectSprintBeat(beatId: String) {
        localUiState.update {
            it.copy(sprintTimer = it.sprintTimer.copy(selectedBeatId = beatId))
        }
    }

    fun updateSprintDraftText(text: String) {
        localUiState.update {
            it.copy(sprintTimer = it.sprintTimer.copy(draftText = text))
        }
    }

    fun updateQuickLoggedWords(text: String) {
        localUiState.update {
            it.copy(sprintTimer = it.sprintTimer.copy(quickLoggedWords = text.filter(Char::isDigit).take(6)))
        }
    }

    fun setMarkBeatDoneOnLog(mark: Boolean) {
        localUiState.update {
            it.copy(sprintTimer = it.sprintTimer.copy(markBeatDoneOnLog = mark))
        }
    }

    fun toggleSprintTimer() {
        if (uiState.value.sprintTimer.isRunning) {
            pauseSprintTimer()
        } else {
            startSprintTimer()
        }
    }

    private fun startSprintTimer() {
        timerJob?.cancel()
        localUiState.update {
            val currentRem = it.sprintTimer.remainingSeconds
            val resetRem = if (currentRem <= 0) it.sprintTimer.selectedDurationMinutes * 60 else currentRem
            it.copy(sprintTimer = it.sprintTimer.copy(isRunning = true, remainingSeconds = resetRem))
        }
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1_000L)
                val current = localUiState.value.sprintTimer
                if (!current.isRunning) break
                if (current.remainingSeconds <= 1) {
                    localUiState.update {
                        it.copy(
                            sprintTimer = it.sprintTimer.copy(remainingSeconds = 0, isRunning = false),
                            statusBanner = "Sprint bell! Log your words to lock today's streak.",
                        )
                    }
                    break
                } else {
                    localUiState.update {
                        it.copy(sprintTimer = it.sprintTimer.copy(remainingSeconds = current.remainingSeconds - 1))
                    }
                }
            }
        }
    }

    private fun pauseSprintTimer() {
        timerJob?.cancel()
        localUiState.update {
            it.copy(sprintTimer = it.sprintTimer.copy(isRunning = false))
        }
    }

    fun resetSprintTimer() {
        timerJob?.cancel()
        localUiState.update {
            it.copy(
                sprintTimer = it.sprintTimer.copy(
                    remainingSeconds = it.sprintTimer.selectedDurationMinutes * 60,
                    isRunning = false,
                ),
            )
        }
    }

    fun logSprintWords() {
        val state = uiState.value
        val novel = state.activeNovel ?: return
        val timer = state.sprintTimer
        val draftWordCount = timer.draftText
            .trim()
            .split(Regex("\\s+"))
            .count { it.isNotBlank() }
        val manualWords = timer.quickLoggedWords.toIntOrNull() ?: 0
        val totalLogged = (manualWords.takeIf { it > 0 } ?: draftWordCount)
        if (totalLogged <= 0) {
            localUiState.update {
                it.copy(statusBanner = "Enter word count or type a sprint passage before logging.")
            }
            return
        }
        val elapsedMinutes = ((timer.selectedDurationMinutes * 60 - timer.remainingSeconds) / 60)
            .coerceAtLeast(1)
        timerJob?.cancel()
        viewModelScope.launch {
            val session = repository.logWordSprint(
                novelId = novel.id,
                beatCardId = timer.selectedBeatId,
                durationMinutes = elapsedMinutes,
                wordsWritten = totalLogged,
                markBeatCompleted = timer.markBeatDoneOnLog,
            )
            localUiState.update {
                it.copy(
                    sprintTimer = SprintTimerState(
                        selectedDurationMinutes = timer.selectedDurationMinutes,
                        remainingSeconds = timer.selectedDurationMinutes * 60,
                        isRunning = false,
                        selectedBeatId = timer.selectedBeatId,
                    ),
                    statusBanner = "Logged ${session.wordsWritten} words (${session.wpm} WPM) to streak.",
                )
            }
        }
    }

    fun exportMarkdown() {
        val state = uiState.value
        val novel = state.activeNovel ?: return
        viewModelScope.launch {
            val content = ExportCodec.toMarkdown(novel, state.beats, state.characters, state.edges)
            val file = exporter.writeExportFile("${novel.title}.md", "text/markdown", content)
            exporter.launchShareIntent(file, "text/markdown", "Export Beat Sheet (Markdown)")
            localUiState.update { it.copy(statusBanner = "Prepared ${file.name} for sharing.") }
        }
    }

    fun exportFountain() {
        val state = uiState.value
        val novel = state.activeNovel ?: return
        viewModelScope.launch {
            val content = ExportCodec.toFountain(novel, state.beats)
            val file = exporter.writeExportFile("${novel.title}.fountain", "text/plain", content)
            exporter.launchShareIntent(file, "text/plain", "Export Fountain Screenplay")
            localUiState.update { it.copy(statusBanner = "Prepared ${file.name} for sharing.") }
        }
    }

    fun exportCsv() {
        val state = uiState.value
        val novel = state.activeNovel ?: return
        viewModelScope.launch {
            val content = ExportCodec.toCsv(novel, state.beats)
            val file = exporter.writeExportFile("${novel.title}-beats.csv", "text/csv", content)
            exporter.launchShareIntent(file, "text/csv", "Export Beat Sheet CSV")
            localUiState.update { it.copy(statusBanner = "Prepared ${file.name} (formula-safe CSV).") }
        }
    }

    fun exportJsonBackup() {
        val state = uiState.value
        val novel = state.activeNovel ?: return
        viewModelScope.launch {
            val content = ExportCodec.toBackupJson(novel, state.beats, state.characters, state.edges, state.sprints)
            val file = exporter.writeExportFile("${novel.title}-backup.json", "application/json", content)
            exporter.launchShareIntent(file, "application/json", "Export BeatWeave JSON Backup")
            localUiState.update { it.copy(statusBanner = "Prepared ${file.name} backup.") }
        }
    }

    fun exportProPdfTreatment() {
        val state = uiState.value
        if (state.effectiveTier != AppTier.PRO) {
            localUiState.update {
                it.copy(
                    showPaywallSheet = true,
                    statusBanner = "Branded PDF Treatments are part of BeatWeave Pro.",
                )
            }
            return
        }
        val novel = state.activeNovel ?: return
        viewModelScope.launch {
            val file = exporter.writeTreatmentPdf(novel, state.beats, state.characters)
            exporter.launchShareIntent(file, "application/pdf", "Share Branded PDF Treatment")
            localUiState.update { it.copy(statusBanner = "Generated branded PDF: ${file.name}.") }
        }
    }

    fun exportProScrivenerZip() {
        val state = uiState.value
        if (state.effectiveTier != AppTier.PRO) {
            localUiState.update {
                it.copy(
                    showPaywallSheet = true,
                    statusBanner = "Scrivener OPML + Fountain ZIP export requires BeatWeave Pro.",
                )
            }
            return
        }
        val novel = state.activeNovel ?: return
        viewModelScope.launch {
            val file = exporter.writeScrivenerBundleZip(novel, state.beats, state.characters, state.edges)
            exporter.launchShareIntent(file, "application/zip", "Share Scrivener OPML + Fountain ZIP")
            localUiState.update { it.copy(statusBanner = "Generated Scrivener bundle: ${file.name}.") }
        }
    }

    fun importBackupJson(rawJson: String) {
        viewModelScope.launch {
            val result = repository.importBackupJson(rawJson)
            localUiState.update {
                it.copy(
                    statusBanner = result.fold(
                        onSuccess = { "Imported BeatWeave project backup cleanly." },
                        onFailure = { err -> err.message ?: "Backup import failed." },
                    ),
                )
            }
        }
    }

    fun runContinuityAudit() {
        val state = uiState.value
        if (state.effectiveTier != AppTier.PRO) {
            localUiState.update {
                it.copy(
                    showPaywallSheet = true,
                    statusBanner = "Gemini 2.5 Flash Continuity Auditor requires BeatWeave Pro.",
                )
            }
            return
        }
        val novel = state.activeNovel ?: return
        viewModelScope.launch {
            localUiState.update { it.copy(isAuditing = true) }
            val report = repository.runContinuityAudit(
                novel = novel,
                beats = state.beats,
                characters = state.characters,
                edges = state.edges,
            )
            localUiState.update {
                it.copy(
                    isAuditing = false,
                    auditReport = report,
                    statusBanner = "Continuity audit complete (${report.source}).",
                )
            }
        }
    }

    fun importIndexCardPhoto(bitmap: Bitmap) {
        val state = uiState.value
        if (state.effectiveTier != AppTier.PRO) {
            localUiState.update {
                it.copy(
                    showPaywallSheet = true,
                    statusBanner = "Photo-to-card OCR requires BeatWeave Pro.",
                )
            }
            return
        }
        val novel = state.activeNovel ?: return
        viewModelScope.launch {
            localUiState.update { it.copy(isAuditing = true) }
            val result = repository.extractCardFromPhoto(bitmap, novel)
            result.onSuccess { draft ->
                val act = runCatching { BeatAct.valueOf(draft.act) }.getOrDefault(BeatAct.ACT_II_A)
                repository.addNewBeat(
                    novelId = novel.id,
                    title = draft.title,
                    beatName = draft.beatName,
                    act = act,
                    targetPercent = 50,
                    synopsis = draft.synopsis,
                    povCharacter = draft.povCharacter,
                    targetWordCount = 3000,
                    emotionalCharge = 1,
                )
                localUiState.update {
                    it.copy(
                        isAuditing = false,
                        currentLens = StudioLens.CORKBOARD,
                        statusBanner = "Imported index card '${draft.title}' onto Corkboard.",
                    )
                }
            }.onFailure { err ->
                localUiState.update {
                    it.copy(
                        isAuditing = false,
                        statusBanner = err.localizedMessage ?: "Failed to read index card photo.",
                    )
                }
            }
        }
    }

    fun createSnapshot(label: String) {
        val state = uiState.value
        if (state.effectiveTier != AppTier.PRO) {
            localUiState.update { it.copy(showPaywallSheet = true) }
            return
        }
        val novel = state.activeNovel ?: return
        viewModelScope.launch {
            repository.createSnapshot(novel, label)
            localUiState.update { it.copy(statusBanner = "Saved snapshot '$label'.") }
        }
    }

    fun restoreSnapshot(snapshot: ProjectSnapshot) {
        viewModelScope.launch {
            repository.restoreSnapshot(snapshot)
            localUiState.update { it.copy(statusBanner = "Restored snapshot '${snapshot.label}'.") }
        }
    }

    fun setUseDynamicColor(enabled: Boolean) {
        viewModelScope.launch { repository.setUseDynamicColor(enabled) }
    }

    fun setThemeMode(mode: ThemeModePreference) {
        viewModelScope.launch { repository.setThemeMode(mode) }
    }

    fun setProPreviewEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setProPreviewEnabled(enabled)
            localUiState.update {
                it.copy(
                    statusBanner = if (enabled) {
                        "Pro Preview enabled for local QA & evaluation."
                    } else {
                        "Switched back to Free tier preview."
                    },
                )
            }
        }
    }

    fun purchasePlan(activity: Activity, productId: String) {
        repository.launchPurchase(activity, productId)
    }

    fun restorePurchases() {
        repository.refreshBilling(fromRestoreButton = true)
    }

    fun signInWithGoogle(activity: Activity) {
        viewModelScope.launch {
            repository.signInWithGoogle(activity)
        }
    }

    fun signOut() {
        repository.signOut()
    }

    fun syncCloudNow() {
        if (uiState.value.effectiveTier != AppTier.PRO) {
            localUiState.update {
                it.copy(
                    showPaywallSheet = true,
                    statusBanner = "Cloud sync across devices requires BeatWeave Pro.",
                )
            }
            return
        }
        viewModelScope.launch {
            repository.syncWorkspaceToCloud()
        }
    }

    class Factory(
        private val repository: BeatWeaveRepository,
        private val exporter: AndroidDocumentExporter,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return StudioViewModel(repository, exporter) as T
        }
    }
}
