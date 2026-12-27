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
        mimeType: String,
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
        val pageWidth = 595
        val pageHeight = 842
        val margin = 44f

        val titlePaint = Paint().apply {
            color = Color.parseColor("#9E3B24")
            textSize = 22f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            isAntiAlias = true
        }
        val headingPaint = Paint().apply {
            color = Color.parseColor("#1E1A16")
            textSize = 13f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            isAntiAlias = true
        }
        val bodyPaint = Paint().apply {
            color = Color.parseColor("#3B332C")
            textSize = 10.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            isAntiAlias = true
        }
        val metaPaint = Paint().apply {
            color = Color.parseColor("#2F6B5E")
            textSize = 9.5f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            isAntiAlias = true
        }

        var pageNumber = 1
        var page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
        var canvas = page.canvas
        var y = 56f

        canvas.drawColor(Color.parseColor("#FAF6EE"))
        canvas.drawText(novel.title, margin, y, titlePaint)
        y += 22f
        canvas.drawText("${novel.genre} · ${novel.templateType.displayName} · Target ${novel.targetTotalWords} words", margin, y, metaPaint)
        y += 20f
        if (novel.logline.isNotBlank()) {
            y = drawWrappedText(canvas, novel.logline, margin, y, pageWidth - margin * 2, bodyPaint, 14f)
            y += 12f
        }

        beats.sortedBy { it.orderIndex }.forEach { beat ->
            if (y > pageHeight - 100f) {
                pdf.finishPage(page)
                pageNumber++
                page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
                canvas = page.canvas
                canvas.drawColor(Color.parseColor("#FAF6EE"))
                y = 52f
            }
            canvas.drawText("${beat.orderIndex + 1}. ${beat.title}", margin, y, headingPaint)
            y += 15f
            canvas.drawText(
                "${beat.act.displayLabel} · ${beat.beatName} (${beat.targetPercent}%) · ${beat.wordCount}/${beat.targetWordCount} words",
                margin,
                y,
                metaPaint,
            )
            y += 14f
            if (beat.synopsis.isNotBlank()) {
                y = drawWrappedText(canvas, beat.synopsis, margin, y, pageWidth - margin * 2, bodyPaint, 13f)
            }
            y += 10f
        }

        if (characters.isNotEmpty()) {
            if (y > pageHeight - 120f) {
                pdf.finishPage(page)
                pageNumber++
                page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
                canvas = page.canvas
                canvas.drawColor(Color.parseColor("#FAF6EE"))
                y = 52f
            }
            canvas.drawText("Character Roster", margin, y, titlePaint)
            y += 20f
            characters.forEach { character ->
                if (y > pageHeight - 70f) {
                    pdf.finishPage(page)
                    pageNumber++
                    page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
                    canvas = page.canvas
                    canvas.drawColor(Color.parseColor("#FAF6EE"))
                    y = 52f
                }
                canvas.drawText("${character.name} (${character.role.displayLabel})", margin, y, headingPaint)
                y += 14f
                y = drawWrappedText(canvas, character.arcSummary, margin, y, pageWidth - margin * 2, bodyPaint, 13f)
                y += 8f
            }
        }

        pdf.finishPage(page)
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
            val opml = ExportCodec.toOpml(novel, beats)
            zip.putNextEntry(ZipEntry("$safeSlug.opml"))
            zip.write(opml.toByteArray(Charsets.UTF_8))
            zip.closeEntry()

            val fountain = ExportCodec.toFountain(novel, beats)
            zip.putNextEntry(ZipEntry("$safeSlug.fountain"))
            zip.write(fountain.toByteArray(Charsets.UTF_8))
            zip.closeEntry()

            val markdown = ExportCodec.toMarkdown(novel, beats, characters, edges)
            zip.putNextEntry(ZipEntry("$safeSlug.md"))
            zip.write(markdown.toByteArray(Charsets.UTF_8))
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

    private fun drawWrappedText(
        canvas: android.graphics.Canvas,
        text: String,
        x: Float,
        startY: Float,
        maxWidth: Float,
        paint: Paint,
        lineHeight: Float,
    ): Float {
        var y = startY
        val words = text.split(Regex("\\s+"))
        val line = StringBuilder()
        for (word in words) {
            val candidate = if (line.isEmpty()) word else "$line $word"
            if (paint.measureText(candidate) <= maxWidth) {
                line.clear()
                line.append(candidate)
            } else {
                canvas.drawText(line.toString(), x, y, paint)
                y += lineHeight
                line.clear()
                line.append(word)
            }
        }
        if (line.isNotEmpty()) {
            canvas.drawText(line.toString(), x, y, paint)
            y += lineHeight
        }
        return y
    }
}
