package com.northfield.beatweave.domain

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class BeatWeaveBackupPayload(
    val schemaVersion: Int = 1,
    val novel: NovelProject,
    val beats: List<BeatCard>,
    val characters: List<CharacterNode>,
    val edges: List<CharacterEdge>,
    val sprints: List<WordSprintSession>,
)

object ExportCodec {

    const val MAX_IMPORT_BYTES = 2 * 1024 * 1024 // 2 MB cap
    const val MAX_IMPORT_BEATS = 500
    const val MAX_IMPORT_CHARACTERS = 200
    const val MAX_IMPORT_EDGES = 600
    const val MAX_IMPORT_SPRINTS = 1000

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    /**
     * Neutralizes spreadsheet formula injection (CWE-1236) by prefixing an apostrophe
     * whenever the trimmed cell starts with `=`, `+`, `-`, `@`, `\t`, or `\r`,
     * and wraps in RFC 4180 quotes cleanly.
     */
    fun sanitizeCsvCell(raw: String): String {
        val trimmedStart = raw.trimStart(' ')
        val startsWithFormula = trimmedStart.firstOrNull()?.let { ch ->
            ch == '=' || ch == '+' || ch == '-' || ch == '@' || ch == '\t' || ch == '\r'
        } == true
        val neutralized = if (startsWithFormula) "'$raw" else raw
        val escapedQuotes = neutralized.replace("\"", "\"\"")
        val needsQuotes = startsWithFormula ||
            neutralized.contains(',') ||
            neutralized.contains('"') ||
            neutralized.contains('\n') ||
            neutralized.contains('\r')
        return if (needsQuotes) "\"$escapedQuotes\"" else escapedQuotes
    }

    fun toCsv(
        novel: NovelProject,
        beats: List<BeatCard>,
    ): String {
        val sb = StringBuilder()
        sb.appendLine("Novel,Order,BeatName,Title,Act,TargetPercent,POV,WordCount,TargetWordCount,EmotionalCharge,Completed,Synopsis")
        beats.sortedBy { it.orderIndex }.forEach { beat ->
            val row = listOf(
                novel.title,
                (beat.orderIndex + 1).toString(),
                beat.beatName,
                beat.title,
                beat.act.displayLabel,
                "${beat.targetPercent}%",
                beat.povCharacter,
                beat.wordCount.toString(),
                beat.targetWordCount.toString(),
                beat.emotionalCharge.toString(),
                if (beat.isCompleted) "YES" else "NO",
                beat.synopsis,
            ).joinToString(",") { sanitizeCsvCell(it) }
            sb.appendLine(row)
        }
        return sb.toString()
    }

    fun toMarkdown(
        novel: NovelProject,
        beats: List<BeatCard>,
        characters: List<CharacterNode>,
        edges: List<CharacterEdge>,
    ): String {
        val charById = characters.associateBy { it.id }
        return buildString {
            appendLine("# ${novel.title}")
            appendLine()
            appendLine("**Genre:** ${novel.genre} · **Target Words:** ${novel.targetTotalWords} · **Template:** ${novel.templateType.displayName}")
            if (novel.logline.isNotBlank()) {
                appendLine()
                appendLine("> ${novel.logline}")
            }
            appendLine()
            appendLine("## Beat Sheet")
            BeatAct.entries.forEach { act ->
                val actBeats = beats.filter { it.act == act }.sortedBy { it.orderIndex }
                if (actBeats.isNotEmpty()) {
                    appendLine()
                    appendLine("### ${act.displayLabel} (${act.rangeLabel})")
                    actBeats.forEach { beat ->
                        val status = if (beat.isCompleted) "[x]" else "[ ]"
                        appendLine("- $status **${beat.orderIndex + 1}. ${beat.title}** _(${beat.beatName} · ${beat.targetPercent}% · ${beat.wordCount}/${beat.targetWordCount} words · POV: ${beat.povCharacter.ifBlank { "Any" }})_")
                        if (beat.synopsis.isNotBlank()) {
                            appendLine("  ${beat.synopsis}")
                        }
                    }
                }
            }
            if (characters.isNotEmpty()) {
                appendLine()
                appendLine("## Character Web")
                characters.forEach { char ->
                    appendLine("- **${char.name}** (${char.role.displayLabel}): ${char.arcSummary}")
                }
            }
            if (edges.isNotEmpty()) {
                appendLine()
                appendLine("### Relationship Arcs")
                edges.forEach { edge ->
                    val from = charById[edge.fromCharacterId]?.name ?: edge.fromCharacterId
                    val to = charById[edge.toCharacterId]?.name ?: edge.toCharacterId
                    appendLine("- $from --[${edge.relationType.displayLabel}]--> $to: ${edge.tensionNote}")
                }
            }
        }
    }

    fun toFountain(
        novel: NovelProject,
        beats: List<BeatCard>,
    ): String = buildString {
        appendLine("Title: ${novel.title}")
        appendLine("Credit: Written with BeatWeave")
        appendLine("Notes: ${novel.logline}")
        appendLine()
        beats.sortedBy { it.orderIndex }.forEach { beat ->
            appendLine("# ${beat.act.displayLabel}: ${beat.beatName} (${beat.targetPercent}%)")
            appendLine()
            val slug = "INT./EXT. ${beat.title.uppercase()} - DAY"
            appendLine(slug)
            appendLine()
            if (beat.povCharacter.isNotBlank()) {
                appendLine("/* POV: ${beat.povCharacter} | Words: ${beat.wordCount}/${beat.targetWordCount} */")
            }
            appendLine(beat.synopsis.ifBlank { "Scene action and conflict unfold here." })
            appendLine()
        }
    }

    fun toOpml(
        novel: NovelProject,
        beats: List<BeatCard>,
    ): String = buildString {
        appendLine("""<?xml version="1.0" encoding="UTF-8"?>""")
        appendLine("""<opml version="2.0">""")
        appendLine("  <head><title>${escapeXml(novel.title)}</title></head>")
        appendLine("  <body>")
        BeatAct.entries.forEach { act ->
            val actBeats = beats.filter { it.act == act }.sortedBy { it.orderIndex }
            appendLine("""    <outline text="${escapeXml(act.displayLabel)}">""")
            actBeats.forEach { beat ->
                appendLine(
                    """      <outline text="${escapeXml("${beat.title} (${beat.beatName} ${beat.targetPercent}%)")}" _note="${escapeXml(beat.synopsis)}"/>""",
                )
            }
            appendLine("    </outline>")
        }
        appendLine("  </body>")
        appendLine("</opml>")
    }

    fun toBackupJson(
        novel: NovelProject,
        beats: List<BeatCard>,
        characters: List<CharacterNode>,
        edges: List<CharacterEdge>,
        sprints: List<WordSprintSession>,
    ): String = json.encodeToString(
        BeatWeaveBackupPayload(
            novel = novel,
            beats = beats,
            characters = characters,
            edges = edges,
            sprints = sprints,
        ),
    )

    fun fromBackupJson(rawJson: String): Result<BeatWeaveBackupPayload> = runCatching {
        val bytes = rawJson.toByteArray(Charsets.UTF_8).size
        require(bytes <= MAX_IMPORT_BYTES) {
            "Backup file exceeds 2 MB safety limit ($bytes bytes)."
        }
        val payload = json.decodeFromString<BeatWeaveBackupPayload>(rawJson)
        require(payload.novel.title.isNotBlank()) { "Backup novel title cannot be blank." }
        require(payload.beats.size <= MAX_IMPORT_BEATS) {
            "Too many beats in backup (${payload.beats.size} > $MAX_IMPORT_BEATS)."
        }
        require(payload.characters.size <= MAX_IMPORT_CHARACTERS) {
            "Too many characters in backup (${payload.characters.size} > $MAX_IMPORT_CHARACTERS)."
        }
        require(payload.edges.size <= MAX_IMPORT_EDGES) {
            "Too many relationship edges in backup (${payload.edges.size} > $MAX_IMPORT_EDGES)."
        }
        require(payload.sprints.size <= MAX_IMPORT_SPRINTS) {
            "Too many sprint records in backup (${payload.sprints.size} > $MAX_IMPORT_SPRINTS)."
        }
        payload
    }

    private fun escapeXml(input: String): String = input
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&apos;")
}
