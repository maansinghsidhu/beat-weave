package com.northfield.beatweave.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.northfield.beatweave.domain.*

@Entity(tableName = "novels")
data class NovelEntity(
    @PrimaryKey val id: String,
    val title: String,
    val logline: String,
    val genre: String,
    val targetTotalWords: Int,
    val templateType: String,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
) {
    fun toDomain(): NovelProject = NovelProject(
        id = id,
        title = title,
        logline = logline,
        genre = genre,
        targetTotalWords = targetTotalWords,
        templateType = runCatching { BeatTemplateType.valueOf(templateType) }
            .getOrDefault(BeatTemplateType.SAVE_THE_CAT_15),
        createdAtEpochMs = createdAtEpochMs,
        updatedAtEpochMs = updatedAtEpochMs,
    )

    companion object {
        fun fromDomain(model: NovelProject): NovelEntity = NovelEntity(
            id = model.id,
            title = model.title,
            logline = model.logline,
            genre = model.genre,
            targetTotalWords = model.targetTotalWords,
            templateType = model.templateType.name,
            createdAtEpochMs = model.createdAtEpochMs,
            updatedAtEpochMs = model.updatedAtEpochMs,
        )
    }
}

@Entity(
    tableName = "beat_cards",
    indices = [Index(value = ["novelId", "orderIndex"])],
)
data class BeatCardEntity(
    @PrimaryKey val id: String,
    val novelId: String,
    val orderIndex: Int,
    val title: String,
    val beatName: String,
    val act: String,
    val targetPercent: Int,
    val synopsis: String,
    val povCharacter: String,
    val wordCount: Int,
    val targetWordCount: Int,
    val emotionalCharge: Int,
    val isCompleted: Boolean,
    val updatedAtEpochMs: Long,
) {
    fun toDomain(): BeatCard = BeatCard(
        id = id,
        novelId = novelId,
        orderIndex = orderIndex,
        title = title,
        beatName = beatName,
        act = runCatching { BeatAct.valueOf(act) }.getOrDefault(BeatAct.ACT_I),
        targetPercent = targetPercent,
        synopsis = synopsis,
        povCharacter = povCharacter,
        wordCount = wordCount,
        targetWordCount = targetWordCount,
        emotionalCharge = emotionalCharge,
        isCompleted = isCompleted,
        updatedAtEpochMs = updatedAtEpochMs,
    )

    companion object {
        fun fromDomain(model: BeatCard): BeatCardEntity = BeatCardEntity(
            id = model.id,
            novelId = model.novelId,
            orderIndex = model.orderIndex,
            title = model.title,
            beatName = model.beatName,
            act = model.act.name,
            targetPercent = model.targetPercent,
            synopsis = model.synopsis,
            povCharacter = model.povCharacter,
            wordCount = model.wordCount,
            targetWordCount = model.targetWordCount,
            emotionalCharge = model.emotionalCharge,
            isCompleted = model.isCompleted,
            updatedAtEpochMs = model.updatedAtEpochMs,
        )
    }
}

@Entity(
    tableName = "character_nodes",
    indices = [Index(value = ["novelId"])],
)
data class CharacterNodeEntity(
    @PrimaryKey val id: String,
    val novelId: String,
    val name: String,
    val role: String,
    val arcSummary: String,
    val xFraction: Float,
    val yFraction: Float,
    val updatedAtEpochMs: Long,
) {
    fun toDomain(): CharacterNode = CharacterNode(
        id = id,
        novelId = novelId,
        name = name,
        role = runCatching { CharacterRole.valueOf(role) }.getOrDefault(CharacterRole.ALLY),
        arcSummary = arcSummary,
        xFraction = xFraction,
        yFraction = yFraction,
        updatedAtEpochMs = updatedAtEpochMs,
    )

    companion object {
        fun fromDomain(model: CharacterNode): CharacterNodeEntity = CharacterNodeEntity(
            id = model.id,
            novelId = model.novelId,
            name = model.name,
            role = model.role.name,
            arcSummary = model.arcSummary,
            xFraction = model.xFraction,
            yFraction = model.yFraction,
            updatedAtEpochMs = model.updatedAtEpochMs,
        )
    }
}

@Entity(
    tableName = "character_edges",
    indices = [Index(value = ["novelId"])],
)
data class CharacterEdgeEntity(
    @PrimaryKey val id: String,
    val novelId: String,
    val fromCharacterId: String,
    val toCharacterId: String,
    val relationType: String,
    val tensionNote: String,
    val updatedAtEpochMs: Long,
) {
    fun toDomain(): CharacterEdge = CharacterEdge(
        id = id,
        novelId = novelId,
        fromCharacterId = fromCharacterId,
        toCharacterId = toCharacterId,
        relationType = runCatching { CharacterRelationType.valueOf(relationType) }
            .getOrDefault(CharacterRelationType.ALLY),
        tensionNote = tensionNote,
        updatedAtEpochMs = updatedAtEpochMs,
    )

    companion object {
        fun fromDomain(model: CharacterEdge): CharacterEdgeEntity = CharacterEdgeEntity(
            id = model.id,
            novelId = model.novelId,
            fromCharacterId = model.fromCharacterId,
            toCharacterId = model.toCharacterId,
            relationType = model.relationType.name,
            tensionNote = model.tensionNote,
            updatedAtEpochMs = model.updatedAtEpochMs,
        )
    }
}

@Entity(
    tableName = "word_sprints",
    indices = [Index(value = ["novelId", "createdAtEpochMs"])],
)
data class WordSprintEntity(
    @PrimaryKey val id: String,
    val novelId: String,
    val beatCardId: String?,
    val durationMinutes: Int,
    val wordsWritten: Int,
    val wpm: Int,
    val completedEpochDay: Long,
    val createdAtEpochMs: Long,
) {
    fun toDomain(): WordSprintSession = WordSprintSession(
        id = id,
        novelId = novelId,
        beatCardId = beatCardId,
        durationMinutes = durationMinutes,
        wordsWritten = wordsWritten,
        wpm = wpm,
        completedEpochDay = completedEpochDay,
        createdAtEpochMs = createdAtEpochMs,
    )

    companion object {
        fun fromDomain(model: WordSprintSession): WordSprintEntity = WordSprintEntity(
            id = model.id,
            novelId = model.novelId,
            beatCardId = model.beatCardId,
            durationMinutes = model.durationMinutes,
            wordsWritten = model.wordsWritten,
            wpm = model.wpm,
            completedEpochDay = model.completedEpochDay,
            createdAtEpochMs = model.createdAtEpochMs,
        )
    }
}

@Entity(
    tableName = "project_snapshots",
    indices = [Index(value = ["novelId", "createdAtEpochMs"])],
)
data class ProjectSnapshotEntity(
    @PrimaryKey val id: String,
    val novelId: String,
    val label: String,
    val totalWords: Int,
    val beatCount: Int,
    val payloadJson: String,
    val createdAtEpochMs: Long,
) {
    fun toDomain(): ProjectSnapshot = ProjectSnapshot(
        id = id,
        novelId = novelId,
        label = label,
        totalWords = totalWords,
        beatCount = beatCount,
        payloadJson = payloadJson,
        createdAtEpochMs = createdAtEpochMs,
    )

    companion object {
        fun fromDomain(model: ProjectSnapshot): ProjectSnapshotEntity = ProjectSnapshotEntity(
            id = model.id,
            novelId = model.novelId,
            label = model.label,
            totalWords = model.totalWords,
            beatCount = model.beatCount,
            payloadJson = model.payloadJson,
            createdAtEpochMs = model.createdAtEpochMs,
        )
    }
}
