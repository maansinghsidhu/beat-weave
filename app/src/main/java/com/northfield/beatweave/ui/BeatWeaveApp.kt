package com.northfield.beatweave.ui

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.beatweave.data.local.ThemeModePreference
import com.northfield.beatweave.domain.NewBeatDraft
import com.northfield.beatweave.ui.components.*
import com.northfield.beatweave.ui.theme.BeatWeaveTheme

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun BeatWeaveApp(
    viewModel: StudioViewModel,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = context as? Activity
    val snackbarHostState = remember { SnackbarHostState() }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.onResumeRefresh()
    }

    val combinedBanner = state.statusBanner ?: state.billingState.statusMessage
    LaunchedEffect(combinedBanner) {
        if (!combinedBanner.isNullOrBlank()) {
            snackbarHostState.showSnackbar(combinedBanner)
            viewModel.clearStatusBanner()
        }
    }

    val darkTheme = when (state.settings.themeMode) {
        ThemeModePreference.SYSTEM -> isSystemInDarkTheme()
        ThemeModePreference.LIGHT -> false
        ThemeModePreference.DARK -> true
    }

    BackHandler(
        enabled = state.showPaywallSheet ||
            state.showNewBeatDialog ||
            state.editingBeat != null ||
            state.showCreateNovelDialog ||
            state.currentLens != StudioLens.CORKBOARD,
    ) {
        when {
            state.showPaywallSheet -> viewModel.setShowPaywallSheet(false)
            state.showNewBeatDialog -> viewModel.setShowNewBeatDialog(false)
            state.editingBeat != null -> viewModel.setEditingBeat(null)
            state.showCreateNovelDialog -> viewModel.setShowCreateNovelDialog(false)
            else -> viewModel.selectLens(StudioLens.CORKBOARD)
        }
    }

    BeatWeaveTheme(
        darkTheme = darkTheme,
        dynamicColor = state.settings.useDynamicColor,
    ) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .semantics { testTagsAsResourceId = true },
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.padding(bottom = 84.dp),
                )
            },
            topBar = {
                StudioHeaderBar(
                    novel = state.activeNovel,
                    pacing = state.pacingSummary,
                    tier = state.effectiveTier,
                    onOpenVault = { viewModel.selectLens(StudioLens.STUDIO_VAULT) },
                    onOpenPaywall = { viewModel.setShowPaywallSheet(true) },
                )
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (state.isLoading) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator()
                    }
                } else {
                    when (state.currentLens) {
                        StudioLens.CORKBOARD -> CorkboardStudioPane(
                            beats = state.beats,
                            isListMode = state.isCorkboardListMode,
                            onToggleListMode = viewModel::toggleCorkboardListMode,
                            onOpenNewBeat = { viewModel.setShowNewBeatDialog(true) },
                            onEditBeat = { viewModel.setEditingBeat(it) },
                            onMoveBeat = viewModel::moveBeat,
                            onToggleCompleted = viewModel::toggleBeatCompleted,
                        )
                        StudioLens.CHARACTER_WEB -> CharacterWebStudioPane(
                            characters = state.characters,
                            edges = state.edges,
                            onAddCharacter = viewModel::addCharacter,
                            onUpdateCharacter = viewModel::updateCharacter,
                            onMoveCharacter = viewModel::moveCharacterOnWeb,
                            onDeleteCharacter = viewModel::deleteCharacter,
                            onAddEdge = viewModel::addCharacterEdge,
                            onDeleteEdge = viewModel::deleteCharacterEdge,
                        )
                        StudioLens.WORD_SPRINT -> WordSprintStudioPane(
                            novel = state.activeNovel,
                            beats = state.beats,
                            sprints = state.sprints,
                            pacing = state.pacingSummary,
                            timerState = state.sprintTimer,
                            effectiveTier = state.effectiveTier,
                            onSelectDuration = viewModel::selectSprintDuration,
                            onSelectBeat = viewModel::selectSprintBeat,
                            onToggleTimer = viewModel::toggleSprintTimer,
                            onResetTimer = viewModel::resetSprintTimer,
                            onDraftTextChange = viewModel::updateSprintDraftText,
                            onQuickWordsChange = viewModel::updateQuickLoggedWords,
                            onToggleMarkBeatDone = viewModel::setMarkBeatDoneOnLog,
                            onLogSprint = viewModel::logSprintWords,
                            onExportMarkdown = viewModel::exportMarkdown,
                            onExportFountain = viewModel::exportFountain,
                            onExportCsv = viewModel::exportCsv,
                            onExportJson = viewModel::exportJsonBackup,
                            onImportJson = viewModel::importBackupJson,
                            onExportPdf = viewModel::exportProPdfTreatment,
                            onExportScrivenerZip = viewModel::exportProScrivenerZip,
                        )
                        StudioLens.STUDIO_VAULT -> StudioVaultPane(
                            novels = state.novels,
                            activeNovel = state.activeNovel,
                            snapshots = state.snapshots,
                            settings = state.settings,
                            effectiveTier = state.effectiveTier,
                            cloudAccount = state.cloudAccount,
                            isAuditing = state.isAuditing,
                            auditReport = state.auditReport,
                            onRunContinuityAudit = viewModel::runContinuityAudit,
                            onImportCardPhoto = viewModel::importIndexCardPhoto,
                            onSelectNovel = viewModel::selectNovel,
                            onOpenCreateNovel = { viewModel.setShowCreateNovelDialog(true) },
                            onDeleteNovel = viewModel::deleteNovel,
                            onCreateSnapshot = viewModel::createSnapshot,
                            onRestoreSnapshot = viewModel::restoreSnapshot,
                            onSignInGoogle = { act -> viewModel.signInWithGoogle(act) },
                            onSignOutGoogle = viewModel::signOut,
                            onSyncCloudNow = viewModel::syncCloudNow,
                            onSetThemeMode = viewModel::setThemeMode,
                            onSetDynamicColor = viewModel::setUseDynamicColor,
                            onSetProPreview = viewModel::setProPreviewEnabled,
                            onOpenPaywall = { viewModel.setShowPaywallSheet(true) },
                        )
                    }
                }

                StudioCommandDock(
                    currentLens = state.currentLens,
                    onSelectLens = viewModel::selectLens,
                    modifier = Modifier.align(Alignment.BottomCenter),
                )
            }
        }

        if (state.showNewBeatDialog) {
            BeatEditorDialog(
                initialBeat = null,
                onDismiss = { viewModel.setShowNewBeatDialog(false) },
                onSave = { title, beatName, act, pct, synopsis, pov, targetWords, charge ->
                    viewModel.addBeat(
                        NewBeatDraft(
                            title = title,
                            beatName = beatName,
                            act = act,
                            targetPercent = pct,
                            synopsis = synopsis,
                            povCharacter = pov,
                            targetWordCount = targetWords,
                            emotionalCharge = charge,
                        ),
                    )
                },
            )
        }

        val editing = state.editingBeat
        if (editing != null) {
            BeatEditorDialog(
                initialBeat = editing,
                onDismiss = { viewModel.setEditingBeat(null) },
                onSave = { title, beatName, act, pct, synopsis, pov, targetWords, charge ->
                    viewModel.saveBeat(
                        editing.copy(
                            title = title,
                            beatName = beatName,
                            act = act,
                            targetPercent = pct,
                            synopsis = synopsis,
                            povCharacter = pov,
                            targetWordCount = targetWords,
                            emotionalCharge = charge,
                        ),
                    )
                },
                onDelete = { viewModel.deleteBeat(editing.id) },
            )
        }

        if (state.showCreateNovelDialog) {
            CreateNovelDialog(
                effectiveTier = state.effectiveTier,
                onDismiss = { viewModel.setShowCreateNovelDialog(false) },
                onCreate = viewModel::createNovel,
            )
        }

        if (state.showPaywallSheet) {
            ProPaywallSheet(
                billingState = state.billingState,
                effectiveTier = state.effectiveTier,
                onSelectPlan = { productId ->
                    if (activity != null) {
                        viewModel.purchasePlan(activity, productId)
                    }
                },
                onRestorePurchases = viewModel::restorePurchases,
                onDismiss = { viewModel.setShowPaywallSheet(false) },
            )
        }
    }
}
