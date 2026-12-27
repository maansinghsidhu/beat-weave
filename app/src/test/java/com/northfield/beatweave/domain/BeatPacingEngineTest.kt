package com.northfield.beatweave.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BeatPacingEngineTest {

    private val sampleNovel = NovelProject(
        id = "n1",
        title = "Clockwork Harbor",
        logline = "A lighthouse keeper decodes ghost transmissions.",
        genre = "Mystery",
        targetTotalWords = 80000,
        templateType = BeatTemplateType.SAVE_THE_CAT_15,
        createdAtEpochMs = 1000L,
        updatedAtEpochMs = 1000L,
    )

    @Test
    fun `save the cat template includes catalyst 10 midpoint 50 and all is lost 75`() {
        val templates = BeatPacingEngine.templatesFor(BeatTemplateType.SAVE_THE_CAT_15)
        assertEquals(15, templates.size)
        assertEquals(10, templates.first { it.beatKey == "catalyst" }.targetPercent)
        assertEquals(50, templates.first { it.beatKey == "midpoint" }.targetPercent)
        assertEquals(75, templates.first { it.beatKey == "all_is_lost" }.targetPercent)
    }

    @Test
    fun `compute pacing summary aggregates act shares and next uncompleted beat`() {
        val beats = listOf(
            BeatCard("b1", "n1", 0, "Dock Fog", "Opening Image", BeatAct.ACT_I, 5, "Fog rolls in", "Mira", 10000, 10000, 1, true, 1L),
            BeatCard("b2", "n1", 1, "Signal Mirror", "Midpoint", BeatAct.ACT_II_A, 50, "Betrayal revealed", "Mira", 10000, 10000, -4, false, 1L),
            BeatCard("b3", "n1", 2, "Storm Surge", "All Is Lost", BeatAct.ACT_II_B, 75, "Beacon fails", "Mira", 0, 10000, -5, false, 1L),
        )
        val sprints = listOf(
            WordSprintSession("s1", "n1", "b1", 15, 450, 30, 20000L, 1L),
            WordSprintSession("s2", "n1", "b2", 20, 600, 30, 20001L, 2L),
        )

        val summary = BeatPacingEngine.computePacingSummary(sampleNovel, beats, sprints, todayEpochDay = 20001L)
        assertEquals(20000, summary.totalWords)
        assertEquals(25, summary.completionPercent)
        assertEquals("b2", summary.nextUncompletedBeat?.id)
        assertEquals(2, summary.currentStreakDays)
        assertEquals(30, summary.averageWpm)

        val act1 = summary.actMetrics.first { it.act == BeatAct.ACT_I }
        assertEquals(50, act1.actualPercent)
        assertEquals(25, act1.driftPercent)
    }

    @Test
    fun `streak calculation resets when last active day is older than yesterday`() {
        val sprints = listOf(
            WordSprintSession("s1", "n1", null, 15, 300, 20, 100L, 1L),
            WordSprintSession("s2", "n1", null, 15, 0, 0, 103L, 2L),
        )
        assertEquals(0, BeatPacingEngine.computeStreakDays(sprints, todayEpochDay = 103L))
        assertEquals(1, BeatPacingEngine.computeStreakDays(sprints, todayEpochDay = 101L))
    }

    @Test
    fun `offline continuity audit flags missing midpoint and isolated character`() {
        val beats = listOf(
            BeatCard("b1", "n1", 0, "Intro", "Opening", BeatAct.ACT_I, 5, "Start", "Mira", 5000, 5000, 1, true, 1L),
        )
        val chars = listOf(
            CharacterNode("c1", "n1", "Mira", CharacterRole.PROTAGONIST, "Seek truth", 0.5f, 0.5f, 1L),
            CharacterNode("c2", "n1", "Orson", CharacterRole.WILDCARD, "Hidden thief", 0.2f, 0.2f, 1L),
        )
        val report = BeatPacingEngine.runOfflineContinuityAudit(sampleNovel, beats, chars, emptyList(), 999L)
        assertEquals("offline-engine", report.source)
        assertTrue(report.findings.any { it.title.contains("Midpoint", ignoreCase = true) })
        assertTrue(report.findings.any { it.title.contains("Isolated Character", ignoreCase = true) })
        assertNotNull(report.summary)
    }

    @Test
    fun `wpm handles zero boundaries safely`() {
        assertEquals(0, BeatPacingEngine.calculateWpm(0, 15))
        assertEquals(0, BeatPacingEngine.calculateWpm(300, 0))
        assertEquals(25, BeatPacingEngine.calculateWpm(375, 15))
    }
}
