package com.northfield.beatweave.data.remote

import android.content.Context
import android.graphics.Bitmap
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.northfield.beatweave.domain.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class ImportedCardDraft(
    val title: String,
    val beatName: String,
    val act: String,
    val povCharacter: String,
    val synopsis: String,
)

@Serializable
private data class GeminiAuditPayload(
    val overallScore: Int = 80,
    val summary: String = "",
    val findings: List<GeminiFindingPayload> = emptyList(),
)

@Serializable
private data class GeminiFindingPayload(
    val severity: String = "WARNING",
    val title: String = "",
    val detail: String = "",
    val beatReference: String? = null,
)

class ContinuityAuditorService(
    private val context: Context,
) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    fun isCloudAiAvailable(): Boolean = runCatching {
        FirebaseApp.getApps(context).isNotEmpty()
    }.getOrDefault(false)

    suspend fun auditNovelContinuity(
        novel: NovelProject,
        beats: List<BeatCard>,
        characters: List<CharacterNode>,
        edges: List<CharacterEdge>,
    ): ContinuityAuditReport = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val offlineFallback = BeatPacingEngine.runOfflineContinuityAudit(
            novel = novel,
            beats = beats,
            characters = characters,
            edges = edges,
            nowEpochMs = now,
        )

        if (!isCloudAiAvailable()) {
            return@withContext offlineFallback
        }

        val liveResult = runCatching {
            val model = Firebase.ai.generativeModel(
                modelName = "gemini-2.5-flash",
                generationConfig = generationConfig {
                    responseMimeType = "application/json"
                    temperature = 0.25f
                },
            )
            val prompt = buildAuditPrompt(novel, beats, characters, edges)
            val response = model.generateContent(prompt)
            val raw = response.text?.trim().orEmpty()
            val parsed = json.decodeFromString<GeminiAuditPayload>(raw)
            ContinuityAuditReport(
                source = "gemini-2.5-flash",
                overallScore = parsed.overallScore.coerceIn(1, 100),
                summary = parsed.summary.ifBlank { "Gemini 2.5 Flash continuity audit completed." },
                findings = parsed.findings.map { item ->
                    val severity = runCatching {
                        AuditSeverity.valueOf(item.severity.uppercase())
                    }.getOrDefault(AuditSeverity.WARNING)
                    ContinuityFinding(
                        severity = severity,
                        title = item.title.ifBlank { "Continuity Note" },
                        detail = item.detail,
                        beatReference = item.beatReference,
                    )
                }.ifEmpty { offlineFallback.findings },
                generatedAtEpochMs = now,
            )
        }

        liveResult.getOrElse { offlineFallback }
    }

    suspend fun extractBeatCardFromPhoto(
        bitmap: Bitmap,
        novel: NovelProject,
    ): Result<ImportedCardDraft> = withContext(Dispatchers.IO) {
        if (!isCloudAiAvailable()) {
            return@withContext Result.success(
                ImportedCardDraft(
                    title = "Scanned Index Scene",
                    beatName = "Scene Draft",
                    act = BeatAct.ACT_II_A.name,
                    povCharacter = "Protagonist",
                    synopsis = "Offline preview card created from selected index-card photo (${bitmap.width}x${bitmap.height}px) for '${novel.title}'.",
                ),
            )
        }

        runCatching {
            val model = Firebase.ai.generativeModel(
                modelName = "gemini-2.5-flash",
                generationConfig = generationConfig {
                    responseMimeType = "application/json"
                    temperature = 0.2f
                },
            )
            val prompt = """
                Transcribe this photographed handwritten or printed story index card for the novel "${novel.title}" (${novel.genre}).
                Return strict JSON with keys:
                title (short scene title), beatName (matching Blake Snyder beat if obvious else Scene Beat),
                act (one of ACT_I, ACT_II_A, ACT_II_B, ACT_III), povCharacter (string), synopsis (concise 1-2 sentences).
            """.trimIndent()
            val response = model.generateContent(
                content {
                    image(bitmap)
                    text(prompt)
                },
            )
            val raw = response.text?.trim().orEmpty()
            json.decodeFromString<ImportedCardDraft>(raw)
        }.recoverCatching {
            ImportedCardDraft(
                title = "Scanned Index Card",
                beatName = "Scene Draft",
                act = BeatAct.ACT_II_A.name,
                povCharacter = "",
                synopsis = "Imported index-card photo ready for beat details.",
            )
        }
    }

    private fun buildAuditPrompt(
        novel: NovelProject,
        beats: List<BeatCard>,
        characters: List<CharacterNode>,
        edges: List<CharacterEdge>,
    ): String {
        val beatJson = ExportCodec.toBackupJson(novel, beats, characters, edges, emptyList())
        return """
            You are a senior story editor auditing a Save-the-Cat / 3-act beat sheet.
            Analyze the following story graph JSON for pacing drift, missing Act II midpoint stakes, dropped character subplots, and weak causal links.
            Return strict JSON with schema:
            {
              "overallScore": 0..100,
              "summary": "1-2 sentence executive verdict",
              "findings": [
                {
                  "severity": "CRITICAL" | "WARNING" | "STRENGTH",
                  "title": "short headline",
                  "detail": "actionable editorial guidance",
                  "beatReference": "optional beat or character name"
                }
              ]
            }
            Story JSON:
            $beatJson
        """.trimIndent()
    }
}
