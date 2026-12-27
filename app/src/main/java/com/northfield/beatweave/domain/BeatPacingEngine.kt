package com.northfield.beatweave.domain

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

object BeatPacingEngine {

    val saveTheCat15Templates: List<StoryBeatTemplate> = listOf(
        StoryBeatTemplate("opening_image", "Opening Image", BeatAct.ACT_I, 1, "Snapshot of the protagonist's flawed world before change."),
        StoryBeatTemplate("theme_stated", "Theme Stated", BeatAct.ACT_I, 5, "A secondary voice hints at the moral truth to be learned."),
        StoryBeatTemplate("setup", "Set-Up", BeatAct.ACT_I, 8, "Introduce stakes, allies, and six things that need fixing."),
        StoryBeatTemplate("catalyst", "Catalyst", BeatAct.ACT_I, 10, "Inciting disruption shatters the status quo."),
        StoryBeatTemplate("debate", "Debate", BeatAct.ACT_I, 18, "Protagonist resists or tests the risky threshold."),
        StoryBeatTemplate("break_into_two", "Break into Two", BeatAct.ACT_I, 25, "Proactive choice commits the hero to Act II."),
        StoryBeatTemplate("b_story", "B Story", BeatAct.ACT_II_A, 30, "Relationship or mentor thread carrying the theme."),
        StoryBeatTemplate("fun_and_games", "Fun & Games", BeatAct.ACT_II_A, 40, "Promise of the premise: escalating set-pieces."),
        StoryBeatTemplate("midpoint", "Midpoint", BeatAct.ACT_II_A, 50, "False victory or defeat raises public & personal stakes."),
        StoryBeatTemplate("bad_guys_close_in", "Bad Guys Close In", BeatAct.ACT_II_B, 62, "External pressure and internal cracks tighten."),
        StoryBeatTemplate("all_is_lost", "All Is Lost", BeatAct.ACT_II_B, 75, "Whiff of death: apparent total defeat."),
        StoryBeatTemplate("dark_night", "Dark Night of the Soul", BeatAct.ACT_II_B, 78, "Rock bottom reflection before insight."),
        StoryBeatTemplate("break_into_three", "Break into Three", BeatAct.ACT_III, 80, "A-story and B-story fuse into a new plan."),
        StoryBeatTemplate("finale", "Finale", BeatAct.ACT_III, 92, "Synthesized hero storms the castle and transforms."),
        StoryBeatTemplate("final_image", "Final Image", BeatAct.ACT_III, 99, "Mirror opposite of Opening Image proving change."),
    )

    val threeAct9Templates: List<StoryBeatTemplate> = listOf(
        StoryBeatTemplate("hook", "Hook & Ordinary World", BeatAct.ACT_I, 5, "Anchor voice, tone, and daily tension."),
        StoryBeatTemplate("inciting_incident", "Inciting Incident", BeatAct.ACT_I, 12, "Disruption forces a decisive problem."),
        StoryBeatTemplate("plot_point_1", "Plot Point 1", BeatAct.ACT_I, 25, "Door locks behind the protagonist."),
        StoryBeatTemplate("rising_complications", "Rising Complications", BeatAct.ACT_II_A, 38, "Attempts fail or cost more than expected."),
        StoryBeatTemplate("midpoint_reversal", "Midpoint Reversal", BeatAct.ACT_II_A, 50, "New truth shifts goal from reactive to active."),
        StoryBeatTemplate("crisis_squeeze", "Crisis Squeeze", BeatAct.ACT_II_B, 68, "Antagonist counter-strikes at weak flank."),
        StoryBeatTemplate("low_point", "Low Point", BeatAct.ACT_II_B, 75, "Old strategy collapses completely."),
        StoryBeatTemplate("climax", "Climax", BeatAct.ACT_III, 90, "Irreversible showdown resolving core conflict."),
        StoryBeatTemplate("resolution", "Resolution", BeatAct.ACT_III, 98, "Aftermath showing the new equilibrium."),
    )

    val heroJourney12Templates: List<StoryBeatTemplate> = listOf(
        StoryBeatTemplate("ordinary_world", "Ordinary World", BeatAct.ACT_I, 5, "Hero's baseline home and flaw."),
        StoryBeatTemplate("call_to_adventure", "Call to Adventure", BeatAct.ACT_I, 10, "Challenge summons hero outward."),
        StoryBeatTemplate("refusal", "Refusal of the Call", BeatAct.ACT_I, 15, "Fear of cost creates hesitation."),
        StoryBeatTemplate("meeting_mentor", "Meeting the Mentor", BeatAct.ACT_I, 20, "Wisdom or tool equips the hero."),
        StoryBeatTemplate("crossing_threshold", "Crossing the Threshold", BeatAct.ACT_I, 25, "Hero enters the special world."),
        StoryBeatTemplate("tests_allies_enemies", "Tests, Allies, Enemies", BeatAct.ACT_II_A, 40, "Rules of the new world tested."),
        StoryBeatTemplate("inmost_cave", "Approach to Inmost Cave", BeatAct.ACT_II_A, 50, "Preparing for the central ordeal."),
        StoryBeatTemplate("ordeal", "Central Ordeal", BeatAct.ACT_II_B, 65, "Brush with death and rebirth."),
        StoryBeatTemplate("reward", "Reward (Seizing Sword)", BeatAct.ACT_II_B, 75, "Claiming insight or prize under threat."),
        StoryBeatTemplate("road_back", "The Road Back", BeatAct.ACT_III, 82, "Pursuit forces urgent return."),
        StoryBeatTemplate("resurrection", "Resurrection", BeatAct.ACT_III, 93, "Final purifying test of transformation."),
        StoryBeatTemplate("return_elixir", "Return with the Elixir", BeatAct.ACT_III, 99, "Transformed gift shared with home."),
    )

    val romancingBeat15Templates: List<StoryBeatTemplate> = listOf(
        StoryBeatTemplate("setup_life", "Incomplete Life", BeatAct.ACT_I, 5, "Establish emotional armor and longing."),
        StoryBeatTemplate("meet_cute", "Meet Cute", BeatAct.ACT_I, 10, "Charged first collision."),
        StoryBeatTemplate("no_way_1", "No Way / Resistance", BeatAct.ACT_I, 18, "Why this pairing can never work."),
        StoryBeatTemplate("adhesion", "The Adhesion", BeatAct.ACT_I, 25, "Shared constraint locks them together."),
        StoryBeatTemplate("inklings", "Inklings of Attraction", BeatAct.ACT_II_A, 34, "Unwanted sparks in close quarters."),
        StoryBeatTemplate("deepening_desire", "Deepening Desire", BeatAct.ACT_II_A, 43, "Shared vulnerability builds trust."),
        StoryBeatTemplate("midpoint_shift", "Midpoint Intimacy Shift", BeatAct.ACT_II_A, 50, "First kiss or undeniable confession."),
        StoryBeatTemplate("shields_up", "Shields Back Up", BeatAct.ACT_II_B, 58, "Old wound resurfaces against closeness."),
        StoryBeatTemplate("retreat", "Retreat & Doubt", BeatAct.ACT_II_B, 66, "Misreading motives widens distance."),
        StoryBeatTemplate("black_moment", "The Black Moment", BeatAct.ACT_II_B, 75, "Breakup triggered by central flaw."),
        StoryBeatTemplate("dark_night_heart", "Dark Night of Heart", BeatAct.ACT_II_B, 79, "Each chooses growth over safety."),
        StoryBeatTemplate("wake_up", "Wake-Up Realization", BeatAct.ACT_III, 84, "Truth about love outweighs fear."),
        StoryBeatTemplate("grand_gesture", "Grand Gesture", BeatAct.ACT_III, 91, "Public risk proving transformation."),
        StoryBeatTemplate("hea_choice", "What-It-Takes Choice", BeatAct.ACT_III, 96, "Mutual commitment sealed."),
        StoryBeatTemplate("hea_epilogue", "Happily Ever After", BeatAct.ACT_III, 99, "Warm mirror of transformed lives."),
    )

    fun templatesFor(type: BeatTemplateType): List<StoryBeatTemplate> = when (type) {
        BeatTemplateType.SAVE_THE_CAT_15 -> saveTheCat15Templates
        BeatTemplateType.THREE_ACT_9 -> threeAct9Templates
        BeatTemplateType.HERO_JOURNEY_12 -> heroJourney12Templates
        BeatTemplateType.ROMANCING_BEAT_15 -> romancingBeat15Templates
    }

    fun computePacingSummary(
        novel: NovelProject,
        beats: List<BeatCard>,
        sprints: List<WordSprintSession>,
        todayEpochDay: Long,
    ): PacingSummary {
        val sortedBeats = beats.sortedBy { it.orderIndex }
        val totalWords = sortedBeats.sumOf { max(0, it.wordCount) }
        val safeTargetTotal = max(1, novel.targetTotalWords)
        val completionPercent = ((totalWords * 100.0) / safeTargetTotal).roundToInt().coerceIn(0, 999)

        val actMetrics = BeatAct.entries.map { act ->
            val actBeats = sortedBeats.filter { it.act == act }
            val actualWords = actBeats.sumOf { max(0, it.wordCount) }
            val targetWords = (safeTargetTotal * (act.targetSharePercent / 100.0)).roundToInt()
            val actualPercent = if (totalWords > 0) {
                ((actualWords * 100.0) / totalWords).roundToInt()
            } else {
                0
            }
            val driftPercent = if (totalWords > 0) actualPercent - act.targetSharePercent else 0
            ActPacingMetric(
                act = act,
                actualWords = actualWords,
                targetWords = targetWords,
                actualPercent = actualPercent,
                targetPercent = act.targetSharePercent,
                beatCount = actBeats.size,
                completedBeats = actBeats.count { it.isCompleted },
                driftPercent = driftPercent,
            )
        }

        val nextBeat = sortedBeats.firstOrNull { !it.isCompleted } ?: sortedBeats.firstOrNull()
        val streakDays = computeStreakDays(sprints, todayEpochDay)
        val avgWpm = if (sprints.isEmpty()) 0 else sprints.map { it.wpm }.average().roundToInt()

        return PacingSummary(
            totalWords = totalWords,
            targetTotalWords = safeTargetTotal,
            completionPercent = completionPercent,
            actMetrics = actMetrics,
            nextUncompletedBeat = nextBeat,
            currentStreakDays = streakDays,
            averageWpm = avgWpm,
        )
    }

    fun computeStreakDays(
        sprints: List<WordSprintSession>,
        todayEpochDay: Long,
    ): Int {
        val activeDays = sprints
            .filter { it.wordsWritten > 0 }
            .map { it.completedEpochDay }
            .toSet()
        if (activeDays.isEmpty()) return 0

        var cursor = when {
            activeDays.contains(todayEpochDay) -> todayEpochDay
            activeDays.contains(todayEpochDay - 1L) -> todayEpochDay - 1L
            else -> return 0
        }
        var streak = 0
        while (activeDays.contains(cursor)) {
            streak++
            cursor--
        }
        return streak
    }

    fun calculateWpm(wordsWritten: Int, durationMinutes: Int): Int {
        if (wordsWritten <= 0 || durationMinutes <= 0) return 0
        return (wordsWritten.toDouble() / durationMinutes.toDouble()).roundToInt().coerceAtLeast(1)
    }

    fun runOfflineContinuityAudit(
        novel: NovelProject,
        beats: List<BeatCard>,
        characters: List<CharacterNode>,
        edges: List<CharacterEdge>,
        nowEpochMs: Long,
    ): ContinuityAuditReport {
        val findings = mutableListOf<ContinuityFinding>()
        val summary = computePacingSummary(novel, beats, emptyList(), todayEpochDay = 0L)

        checkMissingMidpointOrLowPoint(beats, findings)
        checkActDrift(summary.actMetrics, summary.totalWords, findings)
        checkCharacterWebIntegrity(beats, characters, edges, findings)

        if (findings.none { it.severity != AuditSeverity.STRENGTH }) {
            findings += ContinuityFinding(
                severity = AuditSeverity.STRENGTH,
                title = "Balanced Structural Spine",
                detail = "All four dramatic quadrants, Midpoint stakes, and character relationships are connected cleanly.",
            )
        }

        val penalty = findings.sumOf { finding ->
            val points: Int = when (finding.severity) {
                AuditSeverity.CRITICAL -> 20
                AuditSeverity.WARNING -> 9
                AuditSeverity.STRENGTH -> 0
            }
            points
        }
        val score = (96 - penalty).coerceIn(25, 99)

        return ContinuityAuditReport(
            source = "offline-engine",
            overallScore = score,
            summary = "Evaluated ${beats.size} beat cards, ${characters.size} character nodes, and ${edges.size} arc edges locally.",
            findings = findings,
            generatedAtEpochMs = nowEpochMs,
        )
    }

    private fun checkMissingMidpointOrLowPoint(
        beats: List<BeatCard>,
        findings: MutableList<ContinuityFinding>,
    ) {
        val hasCatalyst = beats.any { it.targetPercent in 8..15 && it.synopsis.isNotBlank() }
        if (!hasCatalyst) {
            findings += ContinuityFinding(
                severity = AuditSeverity.CRITICAL,
                title = "Weak or Missing Catalyst (10%)",
                detail = "No drafted beat around 10% carries a concrete inciting disruption in its synopsis.",
                beatReference = "Act I · ~10%",
            )
        }

        val midpoint = beats.firstOrNull { it.act == BeatAct.ACT_II_A && it.targetPercent in 45..55 }
        if (midpoint == null || midpoint.synopsis.isBlank()) {
            findings += ContinuityFinding(
                severity = AuditSeverity.CRITICAL,
                title = "Missing Act II Midpoint Stakes (50%)",
                detail = "Add a Midpoint reversal or false victory/defeat card near 50% to raise irreversible stakes.",
                beatReference = "Act II-A · 50%",
            )
        } else if (midpoint.emotionalCharge == 0) {
            findings += ContinuityFinding(
                severity = AuditSeverity.WARNING,
                title = "Neutral Midpoint Polarity",
                detail = "'${midpoint.title}' has neutral emotional charge (0). Midpoints hit harder when polarity swings sharply.",
                beatReference = midpoint.title,
            )
        }

        val allIsLost = beats.firstOrNull { it.act == BeatAct.ACT_II_B && it.targetPercent in 70..80 }
        if (allIsLost == null) {
            findings += ContinuityFinding(
                severity = AuditSeverity.WARNING,
                title = "Missing All Is Lost Turn (75%)",
                detail = "Act II-B lacks a clear 75% nadir beat before the Break into Three.",
                beatReference = "Act II-B · 75%",
            )
        }
    }

    private fun checkActDrift(
        actMetrics: List<ActPacingMetric>,
        totalWords: Int,
        findings: MutableList<ContinuityFinding>,
    ) {
        if (totalWords <= 0) return
        actMetrics.forEach { metric ->
            if (abs(metric.driftPercent) >= 12) {
                val direction = if (metric.driftPercent > 0) "over-weighted" else "under-drafted"
                findings += ContinuityFinding(
                    severity = AuditSeverity.WARNING,
                    title = "${metric.act.displayLabel} Pacing Drift (${if (metric.driftPercent > 0) "+" else ""}${metric.driftPercent}%)",
                    detail = "${metric.act.displayLabel} currently holds ${metric.actualPercent}% of drafted words vs ${metric.targetPercent}% target ($direction).",
                    beatReference = metric.act.displayLabel,
                )
            }
        }
    }

    private fun checkCharacterWebIntegrity(
        beats: List<BeatCard>,
        characters: List<CharacterNode>,
        edges: List<CharacterEdge>,
        findings: MutableList<ContinuityFinding>,
    ) {
        val connectedIds = edges.flatMap { listOf(it.fromCharacterId, it.toCharacterId) }.toSet()
        val isolated = characters.filter { it.id !in connectedIds }
        if (isolated.isNotEmpty()) {
            findings += ContinuityFinding(
                severity = AuditSeverity.WARNING,
                title = "Isolated Character Subplot (${isolated.size})",
                detail = "${isolated.joinToString { it.name }} has no directed relationship edges in the Character Web.",
                beatReference = isolated.first().name,
            )
        }

        val povNames = beats.mapNotNull { it.povCharacter.trim().takeIf(String::isNotEmpty)?.lowercase() }.toSet()
        val droppedProtagonist = characters
            .filter { it.role == CharacterRole.PROTAGONIST }
            .filter { it.name.lowercase() !in povNames }
        if (droppedProtagonist.isNotEmpty() && beats.isNotEmpty()) {
            findings += ContinuityFinding(
                severity = AuditSeverity.WARNING,
                title = "Protagonist POV Absent on Corkboard",
                detail = "${droppedProtagonist.joinToString { it.name }} does not appear as POV on any beat card yet.",
                beatReference = droppedProtagonist.first().name,
            )
        }
    }
}
