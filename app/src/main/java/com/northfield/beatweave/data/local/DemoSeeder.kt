package com.northfield.beatweave.data.local

import com.northfield.beatweave.domain.*
import java.time.LocalDate

object DemoSeeder {

    const val STARTER_NOVEL_ID = "novel_brass_cartridge"

    fun buildStarterNovel(nowEpochMs: Long): NovelProject = NovelProject(
        id = STARTER_NOVEL_ID,
        title = "The Brass Cartridge",
        logline = "A disgraced archival restorer uncovers a coded typewriter cylinder that predicts London blackouts—and her own brother's betrayal.",
        genre = "Historical Mystery",
        targetTotalWords = 75000,
        templateType = BeatTemplateType.SAVE_THE_CAT_15,
        createdAtEpochMs = nowEpochMs,
        updatedAtEpochMs = nowEpochMs,
    )

    fun buildStarterBeats(
        novelId: String = STARTER_NOVEL_ID,
        nowEpochMs: Long,
    ): List<BeatCard> {
        val synopses = listOf(
            Triple("Cluttered Desk in Rain", "Clara", 1200 to 1),
            Triple("Archivist's Rule of Ink", "Clara", 1800 to 0),
            Triple("Fleet Street Basement", "Clara", 3100 to 1),
            Triple("The Cipher Cylinder", "Clara", 2400 to -3),
            Triple("Midnight Ledger Check", "Clara", 2900 to -1),
            Triple("Night Train to Greenwich", "Clara", 3600 to 2),
            Triple("Julian's Brass Key", "Julian", 2700 to 2),
            Triple("The Clocktower Press", "Clara", 5200 to 3),
            Triple("Blackout Blueprint Found", "Clara", 4100 to 4),
            Triple("Inspector Vance's Warrant", "Vance", 3200 to -3),
            Triple("Burned Archive Vault", "Clara", 0 to -5),
            Triple("Ashes on the Thames", "Clara", 0 to -4),
            Triple("The Missing Margin Note", "Julian", 0 to 2),
            Triple("Live Typewriter Broadcast", "Clara", 0 to 5),
            Triple("Restored Typebar Desk", "Clara", 0 to 3),
        )
        return BeatPacingEngine.saveTheCat15Templates.mapIndexed { idx, tmpl ->
            val (title, pov, wordAndCharge) = synopses[idx]
            val words = wordAndCharge.first
            val charge = wordAndCharge.second
            BeatCard(
                id = "beat_${novelId}_${idx + 1}",
                novelId = novelId,
                orderIndex = idx,
                title = title,
                beatName = tmpl.title,
                act = tmpl.act,
                targetPercent = tmpl.targetPercent,
                synopsis = tmpl.guidance,
                povCharacter = pov,
                wordCount = words,
                targetWordCount = 5000,
                emotionalCharge = charge,
                isCompleted = idx < 10,
                updatedAtEpochMs = nowEpochMs,
            )
        }
    }

    fun buildStarterCharacters(
        novelId: String = STARTER_NOVEL_ID,
        nowEpochMs: Long,
    ): List<CharacterNode> = listOf(
        CharacterNode("char_clara", novelId, "Clara", CharacterRole.PROTAGONIST, "Archival restorer chasing truth over comfort.", 0.50f, 0.45f, nowEpochMs),
        CharacterNode("char_julian", novelId, "Julian", CharacterRole.ALLY, "Brother hiding debts to the syndicate.", 0.22f, 0.26f, nowEpochMs),
        CharacterNode("char_vance", novelId, "Insp. Vance", CharacterRole.ANTAGONIST, "Chief censor enforcing the Blackout Act.", 0.80f, 0.30f, nowEpochMs),
        CharacterNode("char_edith", novelId, "Edith Finch", CharacterRole.MENTOR, "Retired typesetter who taught Clara cipher craft.", 0.24f, 0.74f, nowEpochMs),
        CharacterNode("char_thorne", novelId, "Lord Thorne", CharacterRole.WILDCARD, "Financier playing both Whitehall and the press.", 0.76f, 0.72f, nowEpochMs),
    )

    fun buildStarterEdges(
        novelId: String = STARTER_NOVEL_ID,
        nowEpochMs: Long,
    ): List<CharacterEdge> = listOf(
        CharacterEdge("edge_1", novelId, "char_clara", "char_julian", CharacterRelationType.SECRET, "Borrowed her seal without telling her.", nowEpochMs),
        CharacterEdge("edge_2", novelId, "char_clara", "char_vance", CharacterRelationType.RIVAL, "Wants the cipher cylinder destroyed.", nowEpochMs),
        CharacterEdge("edge_3", novelId, "char_edith", "char_clara", CharacterRelationType.MENTOR, "Passed down the brass cipher gauge.", nowEpochMs),
        CharacterEdge("edge_4", novelId, "char_thorne", "char_vance", CharacterRelationType.ALLY, "Secretly funds the blackout patrols.", nowEpochMs),
    )

    fun buildStarterSprints(
        novelId: String = STARTER_NOVEL_ID,
        nowEpochMs: Long,
    ): List<WordSprintSession> {
        val today = LocalDate.now().toEpochDay()
        return listOf(
            WordSprintSession("sprint_1", novelId, "beat_${novelId}_9", 15, 420, 28, today - 1, nowEpochMs - 86_400_000L),
            WordSprintSession("sprint_2", novelId, "beat_${novelId}_10", 30, 810, 27, today, nowEpochMs - 3_600_000L),
        )
    }
}
