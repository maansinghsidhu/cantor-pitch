package com.northfield.cantorpitch.data.export

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.northfield.cantorpitch.domain.dsp.PitchMath
import com.northfield.cantorpitch.domain.export.CsvAndTextSanitizer
import com.northfield.cantorpitch.domain.model.PracticeTakeRecord
import com.northfield.cantorpitch.domain.model.RangeAnalysis
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DossierExportManager(
    context: Context,
) {
    private val appContext = context.applicationContext

    suspend fun exportCsv(takes: List<PracticeTakeRecord>): ExportResult =
        withContext(Dispatchers.IO) {
            val dir = ensureExportDir()
            val file = File(dir, "cantorpitch_takes.csv")
            file.writeText(CsvAndTextSanitizer.buildTakesCsv(takes), Charsets.UTF_8)
            ExportResult(file.name, toContentUri(file), "text/csv")
        }

    suspend fun exportJsonBackup(takes: List<PracticeTakeRecord>): ExportResult =
        withContext(Dispatchers.IO) {
            val dir = ensureExportDir()
            val file = File(dir, "cantorpitch_backup.json")
            file.writeText(
                CsvAndTextSanitizer.encodeBackupJson(takes, System.currentTimeMillis()),
                Charsets.UTF_8,
            )
            ExportResult(file.name, toContentUri(file), "application/json")
        }

    suspend fun exportRangeTextSummary(
        analysis: RangeAnalysis,
        a4Hz: Double,
    ): ExportResult =
        withContext(Dispatchers.IO) {
            val dir = ensureExportDir()
            val file = File(dir, "cantorpitch_range_summary.txt")
            file.writeText(CsvAndTextSanitizer.buildRangeSummaryText(analysis, a4Hz), Charsets.UTF_8)
            ExportResult(file.name, toContentUri(file), "text/plain")
        }

    suspend fun exportPdfDossier(
        takes: List<PracticeTakeRecord>,
        analysis: RangeAnalysis,
        a4Hz: Double,
    ): ExportResult =
        withContext(Dispatchers.IO) {
            val dir = ensureExportDir()
            val file = File(dir, "cantorpitch_audition_dossier.pdf")
            val document = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = document.startPage(pageInfo)
            val canvas = page.canvas

            val titlePaint = Paint().apply {
                color = Color.rgb(166, 51, 66)
                textSize = 22f
                isFakeBoldText = true
            }
            val headerPaint = Paint().apply {
                color = Color.rgb(28, 24, 28)
                textSize = 14f
                isFakeBoldText = true
            }
            val bodyPaint = Paint().apply {
                color = Color.rgb(60, 52, 58)
                textSize = 11.5f
            }

            var y = 56f
            canvas.drawText("CantorPitch Audition & Vocal Progress Dossier", 42f, y, titlePaint)
            y += 26f
            canvas.drawText("Classified Fach: ${analysis.detectedFach.displayName}", 42f, y, headerPaint)
            y += 20f
            val lowNote = PitchMath.midiToNoteName(analysis.lowMidi)
            val highNote = PitchMath.midiToNoteName(analysis.highMidi)
            val comfortNote = PitchMath.midiToNoteName(analysis.comfortCenterMidi)
            canvas.drawText(
                "Range: $lowNote – $highNote (${analysis.semitoneSpan} semitones) · Tessitura: $comfortNote",
                42f,
                y,
                bodyPaint,
            )
            y += 18f
            canvas.drawText(
                "Passaggio: Primo ${analysis.primoPassaggioNote} · " +
                    "Secondo ${analysis.secondoPassaggioNote} · A4 = ${a4Hz.toInt()} Hz",
                42f,
                y,
                bodyPaint,
            )
            y += 32f
            canvas.drawText("Recent Intonation & Vibrato Telemetry", 42f, y, headerPaint)
            y += 20f

            takes.take(16).forEach { take ->
                val line = String.format(
                    Locale.US,
                    "%s (%s) — %.0f%% in-band | %.1f Hz vibrato (±%.0fc)",
                    take.title,
                    take.targetNote,
                    take.inBandPercent,
                    take.vibratoRateHz,
                    take.vibratoExtentCents,
                )
                canvas.drawText(line, 42f, y, bodyPaint)
                y += 18f
            }

            document.finishPage(page)
            FileOutputStream(file).use { stream -> document.writeTo(stream) }
            document.close()
            ExportResult(file.name, toContentUri(file), "application/pdf")
        }

    private fun ensureExportDir(): File =
        File(appContext.cacheDir, "exports").apply { mkdirs() }

    private fun toContentUri(file: File): Uri? =
        runCatching {
            FileProvider.getUriForFile(
                appContext,
                "${appContext.packageName}.fileprovider",
                file,
            )
        }.getOrNull()
}

data class ExportResult(
    val fileName: String,
    val contentUri: Uri?,
    val mimeType: String,
)
