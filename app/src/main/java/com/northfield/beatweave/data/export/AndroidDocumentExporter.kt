package com.northfield.beatweave.data.export

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.northfield.beatweave.domain.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class AndroidDocumentExporter(
    private val context: Context,
) {
    suspend fun writeExportFile(
        fileName: String,
        content: String,
    ): File = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val safeName = fileName.replace(Regex("[^A-Za-z0-9._-]"), "_")
        val file = File(dir, safeName)
        file.writeText(content, Charsets.UTF_8)
        file
    }

    suspend fun writeTreatmentPdf(
        novel: NovelProject,
        beats: List<BeatCard>,
        characters: List<CharacterNode>,
    ): File = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val safeSlug = novel.title.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-').ifBlank { "novel" }
        val outFile = File(dir, "$safeSlug-treatment.pdf")

        val pdf = PdfDocument()
        val paints = PdfPaints()
        val cursor = PdfCursor(pdf = pdf, pageWidth = 595, pageHeight = 842, margin = 44f)
        cursor.startNewPage()

        cursor.drawHeader(novel, paints)
        beats.sortedBy { it.orderIndex }.forEach { beat ->
            cursor.ensureSpace(100f)
            cursor.drawLine(
                "${beat.orderIndex + 1}. ${beat.title}",
                paints.heading,
                15f,
            )
            cursor.drawLine(
                "${beat.act.displayLabel} · ${beat.beatName} (${beat.targetPercent}%) · ${beat.wordCount}/${beat.targetWordCount} words",
                paints.meta,
                14f,
            )
            if (beat.synopsis.isNotBlank()) {
                cursor.drawWrapped(beat.synopsis, paints.body, 13f)
            }
            cursor.advance(10f)
        }

        if (characters.isNotEmpty()) {
            cursor.ensureSpace(120f)
            cursor.drawLine("Character Roster", paints.title, 20f)
            characters.forEach { character ->
                cursor.ensureSpace(70f)
                cursor.drawLine("${character.name} (${character.role.displayLabel})", paints.heading, 14f)
                cursor.drawWrapped(character.arcSummary, paints.body, 13f)
                cursor.advance(8f)
            }
        }

        cursor.finish()
        FileOutputStream(outFile).use { stream ->
            pdf.writeTo(stream)
        }
        pdf.close()
        outFile
    }

    suspend fun writeScrivenerBundleZip(
        novel: NovelProject,
        beats: List<BeatCard>,
        characters: List<CharacterNode>,
        edges: List<CharacterEdge>,
    ): File = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val safeSlug = novel.title.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-').ifBlank { "novel" }
        val zipFile = File(dir, "$safeSlug-scrivener-bundle.zip")

        ZipOutputStream(FileOutputStream(zipFile)).use { zip ->
            zip.putNextEntry(ZipEntry("$safeSlug.opml"))
            zip.write(ExportCodec.toOpml(novel, beats).toByteArray(Charsets.UTF_8))
            zip.closeEntry()

            zip.putNextEntry(ZipEntry("$safeSlug.fountain"))
            zip.write(ExportCodec.toFountain(novel, beats).toByteArray(Charsets.UTF_8))
            zip.closeEntry()

            zip.putNextEntry(ZipEntry("$safeSlug.md"))
            zip.write(ExportCodec.toMarkdown(novel, beats, characters, edges).toByteArray(Charsets.UTF_8))
            zip.closeEntry()
        }
        zipFile
    }

    fun launchShareIntent(
        file: File,
        mimeType: String,
        chooserTitle: String,
    ) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file,
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val chooser = Intent.createChooser(intent, chooserTitle).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    private class PdfPaints {
        val title = Paint().apply {
            color = Color.parseColor("#9E3B24")
            textSize = 22f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            isAntiAlias = true
        }
        val heading = Paint().apply {
            color = Color.parseColor("#1E1A16")
            textSize = 13f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            isAntiAlias = true
        }
        val body = Paint().apply {
            color = Color.parseColor("#3B332C")
            textSize = 10.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            isAntiAlias = true
        }
        val meta = Paint().apply {
            color = Color.parseColor("#2F6B5E")
            textSize = 9.5f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            isAntiAlias = true
        }
    }

    private class PdfCursor(
        private val pdf: PdfDocument,
        private val pageWidth: Int,
        private val pageHeight: Int,
        private val margin: Float,
    ) {
        private var pageNumber = 0
        private var currentPage: PdfDocument.Page? = null
        private var y = 56f

        fun startNewPage() {
            currentPage?.let(pdf::finishPage)
            pageNumber++
            val info = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
            currentPage = pdf.startPage(info).also {
                it.canvas.drawColor(Color.parseColor("#FAF6EE"))
            }
            y = 54f
        }

        fun ensureSpace(requiredHeight: Float) {
            if (y > pageHeight - requiredHeight) {
                startNewPage()
            }
        }

        fun drawHeader(novel: NovelProject, paints: PdfPaints) {
            drawLine(novel.title, paints.title, 22f)
            drawLine(
                "${novel.genre} · ${novel.templateType.displayName} · Target ${novel.targetTotalWords} words",
                paints.meta,
                20f,
            )
            if (novel.logline.isNotBlank()) {
                drawWrapped(novel.logline, paints.body, 14f)
                advance(12f)
            }
        }

        fun drawLine(text: String, paint: Paint, stepY: Float) {
            currentPage?.canvas?.drawText(text, margin, y, paint)
            y += stepY
        }

        fun advance(stepY: Float) {
            y += stepY
        }

        fun drawWrapped(text: String, paint: Paint, lineHeight: Float) {
            val canvas = currentPage?.canvas ?: return
            val maxWidth = pageWidth - margin * 2
            val words = text.split(Regex("\\s+"))
            val line = StringBuilder()
            for (word in words) {
                val candidate = if (line.isEmpty()) word else "$line $word"
                if (paint.measureText(candidate) <= maxWidth) {
                    line.clear()
                    line.append(candidate)
                } else {
                    canvas.drawText(line.toString(), margin, y, paint)
                    y += lineHeight
                    line.clear()
                    line.append(word)
                }
            }
            if (line.isNotEmpty()) {
                canvas.drawText(line.toString(), margin, y, paint)
                y += lineHeight
            }
        }

        fun finish() {
            currentPage?.let(pdf::finishPage)
            currentPage = null
        }
    }
}
