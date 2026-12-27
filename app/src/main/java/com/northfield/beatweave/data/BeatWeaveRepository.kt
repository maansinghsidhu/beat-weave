package com.northfield.beatweave.data

import android.app.Activity
import android.content.Context
import android.graphics.Bitmap
import com.northfield.beatweave.data.billing.BillingGateway
import com.northfield.beatweave.data.billing.BillingUiState
import com.northfield.beatweave.data.local.*
import com.northfield.beatweave.data.remote.CloudAccountState
import com.northfield.beatweave.data.remote.CloudSyncRepository
import com.northfield.beatweave.data.remote.ContinuityAuditorService
import com.northfield.beatweave.data.remote.ImportedCardDraft
import com.northfield.beatweave.domain.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class BeatWeaveRepository(
    private val context: Context,
    private val dao: BeatWeaveDao,
    private val preferences: BeatWeavePreferences,
    private val billingGateway: BillingGateway,
    private val continuityAuditor: ContinuityAuditorService,
    private val cloudSync: CloudSyncRepository,
    private val onWidgetRefreshRequested: suspend () -> Unit,
) {
    val settingsFlow: Flow<BeatWeaveSettings> = preferences.settingsFlow
    val billingState: StateFlow<BillingUiState> = billingGateway.billingState
    val cloudAccountState: StateFlow<CloudAccountState> = cloudSync.accountState

    val novelsFlow: Flow<List<NovelProject>> = dao.observeNovels().map { list ->
        list.map { it.toDomain() }
    }

    val allSprintsFlow: Flow<List<WordSprintSession>> = dao.observeAllSprints().map { list ->
        list.map { it.toDomain() }
    }

    val activeNovelFlow: Flow<NovelProject?> = combine(
        novelsFlow,
        settingsFlow,
    ) { novels, settings ->
        novels.firstOrNull { it.id == settings.activeNovelId } ?: novels.firstOrNull()
    }

    val activeBeatsFlow: Flow<List<BeatCard>> = activeNovelFlow.flatMapLatest { novel ->
        if (novel == null) flowOf(emptyList()) else dao.observeBeatsForNovel(novel.id).map { it.map(BeatCardEntity::toDomain) }
    }

    val activeCharactersFlow: Flow<List<CharacterNode>> = activeNovelFlow.flatMapLatest { novel ->
        if (novel == null) flowOf(emptyList()) else dao.observeCharactersForNovel(novel.id).map { it.map(CharacterNodeEntity::toDomain) }
    }

    val activeEdgesFlow: Flow<List<CharacterEdge>> = activeNovelFlow.flatMapLatest { novel ->
        if (novel == null) flowOf(emptyList()) else dao.observeEdgesForNovel(novel.id).map { it.map(CharacterEdgeEntity::toDomain) }
    }

    val activeSprintsFlow: Flow<List<WordSprintSession>> = activeNovelFlow.flatMapLatest { novel ->
        if (novel == null) flowOf(emptyList()) else dao.observeSprintsForNovel(novel.id).map { it.map(WordSprintEntity::toDomain) }
    }

    val activeSnapshotsFlow: Flow<List<ProjectSnapshot>> = activeNovelFlow.flatMapLatest { novel ->
        if (novel == null) flowOf(emptyList()) else dao.observeSnapshotsForNovel(novel.id).map { it.map(ProjectSnapshotEntity::toDomain) }
    }

    val effectiveTierFlow: Flow<AppTier> = combine(
        billingState,
        settingsFlow,
    ) { billing, settings ->
        if (billing.isProPurchased || settings.proPreviewEnabled) AppTier.PRO else AppTier.FREE
    }

    suspend fun ensureSeeded() {
        withContext(Dispatchers.IO) {
            if (dao.countNovels() == 0) {
                val now = System.currentTimeMillis()
                val starterNovel = DemoSeeder.buildStarterNovel(now)
                dao.importNovelBundle(
                    novel = NovelEntity.fromDomain(starterNovel),
                    beats = DemoSeeder.buildStarterBeats(starterNovel.id, now).map(BeatCardEntity::fromDomain),
                    characters = DemoSeeder.buildStarterCharacters(starterNovel.id, now).map(CharacterNodeEntity::fromDomain),
                    edges = DemoSeeder.buildStarterEdges(starterNovel.id, now).map(CharacterEdgeEntity::fromDomain),
                    sprints = DemoSeeder.buildStarterSprints(starterNovel.id, now).map(WordSprintEntity::fromDomain),
                )
                preferences.setActiveNovelId(starterNovel.id)
            } else {
                val prefs = preferences.getSnapshot()
                if (prefs.activeNovelId == null) {
                    dao.getAllNovels().firstOrNull()?.let { first ->
                        preferences.setActiveNovelId(first.id)
                    }
                }
            }
        }
        onWidgetRefreshRequested()
    }

    suspend fun selectNovel(novelId: String) {
        preferences.setActiveNovelId(novelId)
        onWidgetRefreshRequested()
    }

    suspend fun createNovel(
        title: String,
        logline: String,
        genre: String,
        targetTotalWords: Int,
        templateType: BeatTemplateType,
    ): NovelProject {
        val now = System.currentTimeMillis()
        val id = "novel_${UUID.randomUUID().toString().take(8)}"
        val novel = NovelProject(
            id = id,
            title = title.trim(),
            logline = logline.trim(),
            genre = genre.trim().ifBlank { "Fiction" },
            targetTotalWords = targetTotalWords.coerceIn(5000, 300000),
            templateType = templateType,
            createdAtEpochMs = now,
            updatedAtEpochMs = now,
        )
        val templates = BeatPacingEngine.templatesFor(templateType)
        val perBeatTarget = (novel.targetTotalWords / templates.size.coerceAtLeast(1)).coerceAtLeast(500)
        val initialBeats = templates.mapIndexed { idx, tmpl ->
            BeatCard(
                id = "beat_${id}_${idx + 1}",
                novelId = id,
                orderIndex = idx,
                title = tmpl.title,
                beatName = tmpl.title,
                act = tmpl.act,
                targetPercent = tmpl.targetPercent,
                synopsis = tmpl.guidance,
                povCharacter = "",
                wordCount = 0,
                targetWordCount = perBeatTarget,
                emotionalCharge = 0,
                isCompleted = false,
                updatedAtEpochMs = now,
            )
        }
        withContext(Dispatchers.IO) {
            dao.importNovelBundle(
                novel = NovelEntity.fromDomain(novel),
                beats = initialBeats.map(BeatCardEntity::fromDomain),
                characters = emptyList(),
                edges = emptyList(),
                sprints = emptyList(),
            )
        }
        preferences.setActiveNovelId(id)
        onWidgetRefreshRequested()
        return novel
    }

    suspend fun deleteNovel(novelId: String) {
        withContext(Dispatchers.IO) {
            dao.deleteNovelCascade(novelId)
            val remaining = dao.getAllNovels()
            if (remaining.isEmpty()) {
                ensureSeeded()
            } else {
                preferences.setActiveNovelId(remaining.first().id)
            }
        }
        onWidgetRefreshRequested()
    }

    suspend fun upsertBeat(beat: BeatCard) {
        withContext(Dispatchers.IO) {
            dao.upsertBeat(BeatCardEntity.fromDomain(beat.copy(updatedAtEpochMs = System.currentTimeMillis())))
        }
        onWidgetRefreshRequested()
    }

    suspend fun addNewBeat(
        novelId: String,
        title: String,
        beatName: String,
        act: BeatAct,
        targetPercent: Int,
        synopsis: String,
        povCharacter: String,
        targetWordCount: Int,
        emotionalCharge: Int,
    ): BeatCard {
        val now = System.currentTimeMillis()
        val existing = withContext(Dispatchers.IO) { dao.getBeatsForNovel(novelId) }
        val newBeat = BeatCard(
            id = "beat_${UUID.randomUUID().toString().take(8)}",
            novelId = novelId,
            orderIndex = existing.size,
            title = title.trim(),
            beatName = beatName.trim().ifBlank { "Scene Beat" },
            act = act,
            targetPercent = targetPercent.coerceIn(1, 100),
            synopsis = synopsis.trim(),
            povCharacter = povCharacter.trim(),
            wordCount = 0,
            targetWordCount = targetWordCount.coerceIn(100, 50000),
            emotionalCharge = emotionalCharge.coerceIn(-5, 5),
            isCompleted = false,
            updatedAtEpochMs = now,
        )
        withContext(Dispatchers.IO) {
            dao.upsertBeat(BeatCardEntity.fromDomain(newBeat))
        }
        onWidgetRefreshRequested()
        return newBeat
    }

    suspend fun moveBeat(novelId: String, beatId: String, delta: Int) {
        withContext(Dispatchers.IO) {
            val current = dao.getBeatsForNovel(novelId)
                .map(BeatCardEntity::toDomain)
                .sortedBy { it.orderIndex }
                .toMutableList()
            val idx = current.indexOfFirst { it.id == beatId }
            val targetIdx = (idx + delta).coerceIn(0, current.lastIndex.coerceAtLeast(0))
            if (idx >= 0 && idx != targetIdx) {
                val item = current.removeAt(idx)
                current.add(targetIdx, item)
                val now = System.currentTimeMillis()
                val reindexed = current.mapIndexed { index, beat ->
                    val newTargetPercent = (((index + 1).toDouble() / current.size.coerceAtLeast(1)) * 99.0)
                        .toInt().coerceIn(1, 99)
                    BeatCardEntity.fromDomain(
                        beat.copy(
                            orderIndex = index,
                            targetPercent = newTargetPercent,
                            updatedAtEpochMs = now,
                        ),
                    )
                }
                dao.upsertBeats(reindexed)
            }
        }
        onWidgetRefreshRequested()
    }

    suspend fun deleteBeat(novelId: String, beatId: String) {
        withContext(Dispatchers.IO) {
            dao.deleteBeat(beatId)
            val reindexed = dao.getBeatsForNovel(novelId)
                .map(BeatCardEntity::toDomain)
                .sortedBy { it.orderIndex }
                .mapIndexed { index, beat ->
                    BeatCardEntity.fromDomain(beat.copy(orderIndex = index))
                }
            dao.upsertBeats(reindexed)
        }
        onWidgetRefreshRequested()
    }

    suspend fun upsertCharacter(character: CharacterNode) {
        withContext(Dispatchers.IO) {
            dao.upsertCharacter(CharacterNodeEntity.fromDomain(character.copy(updatedAtEpochMs = System.currentTimeMillis())))
        }
    }

    suspend fun updateCharacterPosition(character: CharacterNode, xFraction: Float, yFraction: Float) {
        withContext(Dispatchers.IO) {
            dao.upsertCharacter(
                CharacterNodeEntity.fromDomain(
                    character.copy(
                        xFraction = xFraction.coerceIn(0.08f, 0.92f),
                        yFraction = yFraction.coerceIn(0.08f, 0.92f),
                        updatedAtEpochMs = System.currentTimeMillis(),
                    ),
                ),
            )
        }
    }

    suspend fun deleteCharacter(characterId: String) {
        withContext(Dispatchers.IO) {
            dao.deleteEdgesForCharacter(characterId)
            dao.deleteCharacter(characterId)
        }
    }

    suspend fun addCharacterEdge(
        novelId: String,
        fromId: String,
        toId: String,
        relationType: CharacterRelationType,
        tensionNote: String,
    ) {
        if (fromId == toId) return
        val edge = CharacterEdge(
            id = "edge_${UUID.randomUUID().toString().take(8)}",
            novelId = novelId,
            fromCharacterId = fromId,
            toCharacterId = toId,
            relationType = relationType,
            tensionNote = tensionNote.trim(),
            updatedAtEpochMs = System.currentTimeMillis(),
        )
        withContext(Dispatchers.IO) {
            dao.upsertEdge(CharacterEdgeEntity.fromDomain(edge))
        }
    }

    suspend fun deleteCharacterEdge(edgeId: String) {
        withContext(Dispatchers.IO) {
            dao.deleteEdge(edgeId)
        }
    }

    suspend fun logWordSprint(
        novelId: String,
        beatCardId: String?,
        durationMinutes: Int,
        wordsWritten: Int,
        markBeatCompleted: Boolean,
    ): WordSprintSession {
        val now = System.currentTimeMillis()
        val safeWords = wordsWritten.coerceAtLeast(0)
        val safeMinutes = durationMinutes.coerceAtLeast(1)
        val sprint = WordSprintSession(
            id = "sprint_${UUID.randomUUID().toString().take(8)}",
            novelId = novelId,
            beatCardId = beatCardId,
            durationMinutes = safeMinutes,
            wordsWritten = safeWords,
            wpm = BeatPacingEngine.calculateWpm(safeWords, safeMinutes),
            completedEpochDay = LocalDate.now().toEpochDay(),
            createdAtEpochMs = now,
        )
        withContext(Dispatchers.IO) {
            dao.upsertSprint(WordSprintEntity.fromDomain(sprint))
            if (beatCardId != null) {
                val targetBeat = dao.getBeatsForNovel(novelId).firstOrNull { it.id == beatCardId }?.toDomain()
                if (targetBeat != null) {
                    dao.upsertBeat(
                        BeatCardEntity.fromDomain(
                            targetBeat.copy(
                                wordCount = targetBeat.wordCount + safeWords,
                                isCompleted = targetBeat.isCompleted || markBeatCompleted,
                                updatedAtEpochMs = now,
                            ),
                        ),
                    )
                }
            }
        }
        onWidgetRefreshRequested()
        return sprint
    }

    suspend fun createSnapshot(novel: NovelProject, label: String): ProjectSnapshot {
        val now = System.currentTimeMillis()
        return withContext(Dispatchers.IO) {
            val beats = dao.getBeatsForNovel(novel.id).map(BeatCardEntity::toDomain)
            val characters = dao.getCharactersForNovel(novel.id).map(CharacterNodeEntity::toDomain)
            val edges = dao.getEdgesForNovel(novel.id).map(CharacterEdgeEntity::toDomain)
            val sprints = dao.getAllSprints().filter { it.novelId == novel.id }.map(WordSprintEntity::toDomain)
            val payloadJson = ExportCodec.toBackupJson(novel, beats, characters, edges, sprints)
            val snapshot = ProjectSnapshot(
                id = "snap_${UUID.randomUUID().toString().take(8)}",
                novelId = novel.id,
                label = label.trim().ifBlank { "Manual Checkpoint" },
                totalWords = beats.sumOf { it.wordCount },
                beatCount = beats.size,
                payloadJson = payloadJson,
                createdAtEpochMs = now,
            )
            dao.upsertSnapshot(ProjectSnapshotEntity.fromDomain(snapshot))
            snapshot
        }
    }

    suspend fun restoreSnapshot(snapshot: ProjectSnapshot): Result<Unit> = importBackupJson(snapshot.payloadJson)

    suspend fun importBackupJson(rawJson: String): Result<Unit> {
        val parsed = ExportCodec.fromBackupJson(rawJson)
        val payload = parsed.getOrElse { return Result.failure(it) }
        withContext(Dispatchers.IO) {
            dao.importNovelBundle(
                novel = NovelEntity.fromDomain(payload.novel),
                beats = payload.beats.map(BeatCardEntity::fromDomain),
                characters = payload.characters.map(CharacterNodeEntity::fromDomain),
                edges = payload.edges.map(CharacterEdgeEntity::fromDomain),
                sprints = payload.sprints.map(WordSprintEntity::fromDomain),
            )
        }
        preferences.setActiveNovelId(payload.novel.id)
        onWidgetRefreshRequested()
        return Result.success(Unit)
    }

    suspend fun runContinuityAudit(
        novel: NovelProject,
        beats: List<BeatCard>,
        characters: List<CharacterNode>,
        edges: List<CharacterEdge>,
    ): ContinuityAuditReport {
        val report = continuityAuditor.auditNovelContinuity(novel, beats, characters, edges)
        cloudSync.logAiAuditToCloud(novel.id, report)
        return report
    }

    suspend fun extractCardFromPhoto(bitmap: Bitmap, novel: NovelProject): Result<ImportedCardDraft> =
        continuityAuditor.extractBeatCardFromPhoto(bitmap, novel)

    suspend fun setUseDynamicColor(enabled: Boolean) = preferences.setUseDynamicColor(enabled)
    suspend fun setThemeMode(mode: ThemeModePreference) = preferences.setThemeMode(mode)
    suspend fun setProPreviewEnabled(enabled: Boolean) = preferences.setProPreviewEnabled(enabled)
    suspend fun setCloudSyncEnabled(enabled: Boolean) = preferences.setCloudSyncEnabled(enabled)

    fun startBilling() = billingGateway.startConnection()
    fun refreshBilling(fromRestoreButton: Boolean = false) = billingGateway.refreshPurchases(fromRestoreButton)
    fun launchPurchase(activity: Activity, productId: String) = billingGateway.launchPurchase(activity, productId)
    fun clearBillingMessage() = billingGateway.clearStatusMessage()

    suspend fun signInWithGoogle(activity: Activity): Result<Unit> = cloudSync.signInWithGoogle(activity)
    fun signOut() = cloudSync.signOut()

    suspend fun syncWorkspaceToCloud(): Result<Int> {
        val settings = preferences.getSnapshot()
        val (novels, beats, chars, edges, sprints) = withContext(Dispatchers.IO) {
            listOf(
                dao.getAllNovels().map(NovelEntity::toDomain),
                dao.getAllBeats().map(BeatCardEntity::toDomain),
                dao.getAllCharacters().map(CharacterNodeEntity::toDomain),
                dao.getAllEdges().map(CharacterEdgeEntity::toDomain),
                dao.getAllSprints().map(WordSprintEntity::toDomain),
            )
        }
        @Suppress("UNCHECKED_CAST")
        return cloudSync.pushWorkspaceSnapshot(
            novels = novels as List<NovelProject>,
            beats = beats as List<BeatCard>,
            characters = chars as List<CharacterNode>,
            edges = edges as List<CharacterEdge>,
            sprints = sprints as List<WordSprintSession>,
            useDynamicColor = settings.useDynamicColor,
        )
    }
}
