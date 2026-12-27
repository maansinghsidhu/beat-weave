package com.northfield.beatweave.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExportCodecTest {

    private val novel = NovelProject(
        id = "n1",
        title = "Glass Meridian",
        logline = "A cartographer maps a sinking city.",
        genre = "Speculative",
        targetTotalWords = 60000,
        templateType = BeatTemplateType.SAVE_THE_CAT_15,
        createdAtEpochMs = 1L,
        updatedAtEpochMs = 1L,
    )

    @Test
    fun `csv sanitization neutralizes formula injection prefixes`() {
        assertEquals("\"'=CMD('calc')\"", ExportCodec.sanitizeCsvCell("=CMD('calc')"))
        assertEquals("\"'+1+1\"", ExportCodec.sanitizeCsvCell("+1+1"))
        assertEquals("\"'-2*3\"", ExportCodec.sanitizeCsvCell("-2*3"))
        assertEquals("\"'@SUM(A1:A2)\"", ExportCodec.sanitizeCsvCell("@SUM(A1:A2)"))
        assertEquals("\"'\tstealth\"", ExportCodec.sanitizeCsvCell("\tstealth"))
        assertEquals("\"'\rstealth\"", ExportCodec.sanitizeCsvCell("\rstealth"))
        assertEquals("\"'  =evil\"", ExportCodec.sanitizeCsvCell("  =evil"))
        assertEquals("Safe Scene", ExportCodec.sanitizeCsvCell("Safe Scene"))
        assertEquals("\"Hello, \"\"World\"\"\"", ExportCodec.sanitizeCsvCell("Hello, \"World\""))
    }

    @Test
    fun `csv markdown fountain and opml exports contain core story details`() {
        val beats = listOf(
            BeatCard("b1", "n1", 0, "=DangerousTitle", "Catalyst", BeatAct.ACT_I, 10, "Tide rises", "Kael", 1200, 3000, -2, false, 1L),
        )
        val chars = listOf(CharacterNode("c1", "n1", "Kael", CharacterRole.PROTAGONIST, "Survive", 0.5f, 0.5f, 1L))
        val edges = listOf<CharacterEdge>()

        val csv = ExportCodec.toCsv(novel, beats)
        assertTrue(csv.contains("\"'=DangerousTitle\""))

        val md = ExportCodec.toMarkdown(novel, beats, chars, edges)
        assertTrue(md.contains("# Glass Meridian"))
        assertTrue(md.contains("Catalyst"))

        val fountain = ExportCodec.toFountain(novel, beats)
        assertTrue(fountain.contains("Title: Glass Meridian"))
        assertTrue(fountain.contains("INT./EXT. =DANGEROUSTITLE - DAY"))

        val opml = ExportCodec.toOpml(novel, beats)
        assertTrue(opml.contains("<opml version=\"2.0\">"))
        assertTrue(opml.contains("Act I"))
    }

    @Test
    fun `backup json roundtrips and rejects oversized payloads`() {
        val beats = listOf(
            BeatCard("b1", "n1", 0, "Harbor Bell", "Opening Image", BeatAct.ACT_I, 1, "Bell rings", "Kael", 400, 2000, 0, true, 1L),
        )
        val json = ExportCodec.toBackupJson(novel, beats, emptyList(), emptyList(), emptyList())
        val parsed = ExportCodec.fromBackupJson(json)
        assertTrue(parsed.isSuccess)
        assertEquals("Glass Meridian", parsed.getOrThrow().novel.title)
        assertEquals(1, parsed.getOrThrow().beats.size)

        val oversized = "x".repeat(ExportCodec.MAX_IMPORT_BYTES + 128)
        val rejected = ExportCodec.fromBackupJson(oversized)
        assertFalse(rejected.isSuccess)
    }
}
