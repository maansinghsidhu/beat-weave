package com.northfield.beatweave.domain

import kotlinx.serialization.Serializable

enum class AppTier {
    FREE,
    PRO,
}

enum class BeatAct(
    val displayLabel: String,
    val targetSharePercent: Int,
    val rangeLabel: String,
) {
    ACT_I("Act I · Setup", 25, "0–25%"),
    ACT_II_A("Act II-A · Promise", 25, "25–50%"),
    ACT_II_B("Act II-B · Descent", 25, "50–75%"),
    ACT_III("Act III · Finale", 25, "75–100%"),
}

enum class BeatTemplateType(
    val displayName: String,
    val isProOnly: Boolean,
) {
    SAVE_THE_CAT_15("Save the Cat (15 Beats)", isProOnly = false),
    THREE_ACT_9("Classic 3-Act (9 Beats)", isProOnly = false),
    HERO_JOURNEY_12("Hero's Journey (12 Stages)", isProOnly = true),
    ROMANCING_BEAT_15("Romancing the Beat (15 Beats)", isProOnly = true),
}

data class StoryBeatTemplate(
    val beatKey: String,
    val title: String,
    val act: BeatAct,
    val targetPercent: Int,
    val guidance: String,
)

@Serializable
data class BeatCard(
    val id: String,
    val novelId: String,
    val orderIndex: Int,
    val title: String,
    val beatName: String,
    val act: BeatAct,
    val targetPercent: Int,
    val synopsis: String,
    val povCharacter: String,
    val wordCount: Int,
    val targetWordCount: Int,
    val emotionalCharge: Int, // -5..+5 polarity shift
    val isCompleted: Boolean,
    val updatedAtEpochMs: Long,
)

data class NewBeatDraft(
    val title: String,
    val beatName: String,
    val act: BeatAct,
    val targetPercent: Int,
    val synopsis: String,
    val povCharacter: String,
    val targetWordCount: Int,
    val emotionalCharge: Int,
)

enum class CharacterRole(val displayLabel: String) {
    PROTAGONIST("Protagonist"),
    ANTAGONIST("Antagonist"),
    MENTOR("Mentor"),
    ALLY("Ally"),
    WILDCARD("Wildcard"),
}

enum class CharacterRelationType(val displayLabel: String) {
    ALLY("Ally"),
    RIVAL("Rival"),
    SECRET("Secret"),
    MENTOR("Mentor"),
}

@Serializable
data class CharacterNode(
    val id: String,
    val novelId: String,
    val name: String,
    val role: CharacterRole,
    val arcSummary: String,
    val xFraction: Float,
    val yFraction: Float,
    val updatedAtEpochMs: Long,
)

@Serializable
data class CharacterEdge(
    val id: String,
    val novelId: String,
    val fromCharacterId: String,
    val toCharacterId: String,
    val relationType: CharacterRelationType,
    val tensionNote: String,
    val updatedAtEpochMs: Long,
)

@Serializable
data class WordSprintSession(
    val id: String,
    val novelId: String,
    val beatCardId: String?,
    val durationMinutes: Int,
    val wordsWritten: Int,
    val wpm: Int,
    val completedEpochDay: Long,
    val createdAtEpochMs: Long,
)

@Serializable
data class NovelProject(
    val id: String,
    val title: String,
    val logline: String,
    val genre: String,
    val targetTotalWords: Int,
    val templateType: BeatTemplateType,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
)

@Serializable
data class ProjectSnapshot(
    val id: String,
    val novelId: String,
    val label: String,
    val totalWords: Int,
    val beatCount: Int,
    val payloadJson: String,
    val createdAtEpochMs: Long,
)

data class ActPacingMetric(
    val act: BeatAct,
    val actualWords: Int,
    val targetWords: Int,
    val actualPercent: Int,
    val targetPercent: Int,
    val beatCount: Int,
    val completedBeats: Int,
    val driftPercent: Int,
)

data class PacingSummary(
    val totalWords: Int,
    val targetTotalWords: Int,
    val completionPercent: Int,
    val actMetrics: List<ActPacingMetric>,
    val nextUncompletedBeat: BeatCard?,
    val currentStreakDays: Int,
    val averageWpm: Int,
)

enum class AuditSeverity {
    CRITICAL,
    WARNING,
    STRENGTH,
}

@Serializable
data class ContinuityFinding(
    val severity: AuditSeverity,
    val title: String,
    val detail: String,
    val beatReference: String? = null,
)

@Serializable
data class ContinuityAuditReport(
    val source: String, // "gemini-2.5-flash" or "offline-engine"
    val overallScore: Int,
    val summary: String,
    val findings: List<ContinuityFinding>,
    val generatedAtEpochMs: Long,
)
