package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.data.model.PointTransaction
import com.example.data.model.Student
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfExporter {

    private val dateFormat = SimpleDateFormat("dd MMMM yyyy, HH:mm", Locale("id", "ID"))
    private val dateOnlyFormat = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID"))

    /**
     * Generates a formal Character Report Card (Rapor Karakter Siswa) for an individual student.
     */
    fun generateStudentPdf(
        context: Context,
        student: Student,
        transactions: List<PointTransaction>
    ): File {
        val document = PdfDocument()
        val pageWidth = 595 // A4 standard pt (72 dpi)
        val pageHeight = 842
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val page = document.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val titlePaint = Paint().apply {
            color = Color.rgb(29, 78, 216) // BluePrimary
            textSize = 18f
            isFakeBoldText = true
            textAlign = Paint.Align.CENTER
        }

        val subTitlePaint = Paint().apply {
            color = Color.rgb(71, 85, 105)
            textSize = 11f
            textAlign = Paint.Align.CENTER
        }

        val headerPaint = Paint().apply {
            color = Color.rgb(30, 41, 59)
            textSize = 12f
            isFakeBoldText = true
        }

        val bodyPaint = Paint().apply {
            color = Color.rgb(51, 65, 85)
            textSize = 10f
        }

        val boldPaint = Paint().apply {
            color = Color.rgb(15, 23, 42)
            textSize = 10f
            isFakeBoldText = true
        }

        val linePaint = Paint().apply {
            color = Color.rgb(203, 213, 225)
            strokeWidth = 1f
        }

        val primaryLinePaint = Paint().apply {
            color = Color.rgb(29, 78, 216)
            strokeWidth = 2.5f
        }

        var y = 45f

        // Header
        canvas.drawText("SISTEM INFORMASI KARAKTER POIN (SIKAP)", (pageWidth / 2).toFloat(), y, titlePaint)
        y += 18f
        canvas.drawText("LEMBAR LAPORAN POIN PRESTASI & KEDISIPLINAN SISWA", (pageWidth / 2).toFloat(), y, subTitlePaint)
        y += 14f
        canvas.drawText("Dicetak pada: ${dateFormat.format(Date())}", (pageWidth / 2).toFloat(), y, subTitlePaint)
        y += 14f
        canvas.drawLine(40f, y, (pageWidth - 40).toFloat(), y, primaryLinePaint)
        y += 24f

        // Student Info Box
        val infoBox = RectF(40f, y, (pageWidth - 40).toFloat(), y + 80f)
        val bgPaint = Paint().apply { color = Color.rgb(241, 245, 249) }
        canvas.drawRoundRect(infoBox, 8f, 8f, bgPaint)

        val infoY = y + 22f
        canvas.drawText("Nama Siswa :", 56f, infoY, boldPaint)
        canvas.drawText(student.name, 140f, infoY, boldPaint)

        canvas.drawText("NISN :", 340f, infoY, bodyPaint)
        canvas.drawText(student.nisn, 420f, infoY, boldPaint)

        val infoY2 = infoY + 20f
        canvas.drawText("Kelas :", 56f, infoY2, bodyPaint)
        canvas.drawText(student.className, 140f, infoY2, bodyPaint)

        canvas.drawText("Jenis Kelamin :", 340f, infoY2, bodyPaint)
        canvas.drawText(if (student.gender == "L") "Laki-laki" else "Perempuan", 420f, infoY2, bodyPaint)

        val infoY3 = infoY2 + 20f
        canvas.drawText("Wali Murid :", 56f, infoY3, bodyPaint)
        canvas.drawText(student.parentName.ifEmpty { "-" }, 140f, infoY3, bodyPaint)

        canvas.drawText("Predikat :", 340f, infoY3, bodyPaint)
        canvas.drawText(student.characterLevel, 420f, infoY3, boldPaint)

        y += 98f

        // Score Summary Cards
        val cardWidth = (pageWidth - 80f - 24f) / 3f

        // Positive
        drawScoreCard(canvas, 40f, y, cardWidth, 54f, "Poin Positif", "+${student.positivePoints}", Color.rgb(22, 163, 74), Color.rgb(220, 252, 231))
        // Violation
        drawScoreCard(canvas, 40f + cardWidth + 12f, y, cardWidth, 54f, "Pelanggaran", "-${student.violationPoints}", Color.rgb(220, 38, 38), Color.rgb(254, 226, 226))
        // Net
        drawScoreCard(canvas, 40f + (cardWidth + 12f) * 2, y, cardWidth, 54f, "Poin Bersih", "${student.currentPoints}", Color.rgb(29, 78, 216), Color.rgb(238, 242, 255))

        y += 74f

        // Table Title
        canvas.drawText("Riwayat Pencatatan Karakter Terakhir (${transactions.size} Aktivitas)", 40f, y, headerPaint)
        y += 14f

        // Table Header
        val tableHeaderBox = RectF(40f, y, (pageWidth - 40).toFloat(), y + 22f)
        val thBgPaint = Paint().apply { color = Color.rgb(226, 232, 240) }
        canvas.drawRoundRect(tableHeaderBox, 4f, 4f, thBgPaint)

        canvas.drawText("Tanggal", 48f, y + 15f, boldPaint)
        canvas.drawText("Aktivitas Karakter", 150f, y + 15f, boldPaint)
        canvas.drawText("Kategori", 340f, y + 15f, boldPaint)
        canvas.drawText("Poin", 430f, y + 15f, boldPaint)
        canvas.drawText("Guru", 475f, y + 15f, boldPaint)

        y += 24f

        val displayTransactions = transactions.take(15) // fit neatly on 1 page
        displayTransactions.forEachIndexed { index, tr ->
            val rowY = y + 18f
            val dateStr = SimpleDateFormat("dd/MM/yy HH:mm", Locale("id", "ID")).format(Date(tr.timestamp))
            canvas.drawText(dateStr, 48f, rowY, bodyPaint)

            val shortTitle = if (tr.ruleTitle.length > 28) tr.ruleTitle.take(26) + "..." else tr.ruleTitle
            canvas.drawText(shortTitle, 150f, rowY, bodyPaint)

            val shortCat = if (tr.category.length > 15) tr.category.take(13) + ".." else tr.category
            canvas.drawText(shortCat, 340f, rowY, bodyPaint)

            val pointPaint = Paint().apply {
                color = if (tr.points >= 0) Color.rgb(22, 163, 74) else Color.rgb(220, 38, 38)
                textSize = 10f
                isFakeBoldText = true
            }
            val sign = if (tr.points > 0) "+${tr.points}" else "${tr.points}"
            canvas.drawText(sign, 430f, rowY, pointPaint)

            val shortGuru = if (tr.recordedBy.length > 12) tr.recordedBy.take(10) + ".." else tr.recordedBy
            canvas.drawText(shortGuru, 475f, rowY, bodyPaint)

            y += 24f
            canvas.drawLine(40f, y, (pageWidth - 40).toFloat(), y, linePaint)
        }

        if (displayTransactions.isEmpty()) {
            y += 20f
            canvas.drawText("Belum ada catatan poin untuk siswa ini.", (pageWidth / 2).toFloat(), y, subTitlePaint)
            y += 20f
        }

        // Signatures at bottom
        y = 720f
        canvas.drawText("Mengetahui,", 70f, y, bodyPaint)
        canvas.drawText("Guru Bimbingan Konseling / Wali Kelas,", 330f, y, bodyPaint)

        y += 55f
        canvas.drawText("_________________________", 70f, y, bodyPaint)
        canvas.drawText("_________________________", 330f, y, bodyPaint)

        y += 14f
        canvas.drawText("Kepala Sekolah", 70f, y, boldPaint)
        canvas.drawText("Guru / Petugas Penilai", 330f, y, boldPaint)

        document.finishPage(page)

        val outputDir = File(context.cacheDir, "reports")
        if (!outputDir.exists()) outputDir.mkdirs()
        val file = File(outputDir, "Laporan_Karakter_${student.nisn}_${System.currentTimeMillis()}.pdf")
        FileOutputStream(file).use { out ->
            document.writeTo(out)
        }
        document.close()

        return file
    }

    /**
     * Generates a School Summary PDF of all students character rankings.
     */
    fun generateSchoolSummaryPdf(
        context: Context,
        students: List<Student>,
        selectedClass: String?
    ): File {
        val document = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val page = document.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val titlePaint = Paint().apply {
            color = Color.rgb(29, 78, 216)
            textSize = 16f
            isFakeBoldText = true
            textAlign = Paint.Align.CENTER
        }

        val subTitlePaint = Paint().apply {
            color = Color.rgb(71, 85, 105)
            textSize = 10f
            textAlign = Paint.Align.CENTER
        }

        val boldPaint = Paint().apply {
            color = Color.rgb(15, 23, 42)
            textSize = 9f
            isFakeBoldText = true
        }

        val bodyPaint = Paint().apply {
            color = Color.rgb(51, 65, 85)
            textSize = 9f
        }

        val linePaint = Paint().apply {
            color = Color.rgb(226, 232, 240)
            strokeWidth = 0.8f
        }

        var y = 45f
        canvas.drawText("SISTEM INFORMASI KARAKTER POIN (SIKAP)", (pageWidth / 2).toFloat(), y, titlePaint)
        y += 16f
        val classLabel = if (!selectedClass.isNullOrEmpty()) "Kelas $selectedClass" else "Semua Kelas"
        canvas.drawText("REKAPITULASI POIN KARAKTER SISWA ($classLabel)", (pageWidth / 2).toFloat(), y, subTitlePaint)
        y += 14f
        canvas.drawText("Dicetak: ${dateOnlyFormat.format(Date())} • Total: ${students.size} Siswa", (pageWidth / 2).toFloat(), y, subTitlePaint)
        y += 16f

        // Table Header
        val thBg = RectF(35f, y, (pageWidth - 35).toFloat(), y + 20f)
        val thPaint = Paint().apply { color = Color.rgb(241, 245, 249) }
        canvas.drawRoundRect(thBg, 4f, 4f, thPaint)

        canvas.drawText("No", 42f, y + 14f, boldPaint)
        canvas.drawText("NISN", 68f, y + 14f, boldPaint)
        canvas.drawText("Nama Siswa", 130f, y + 14f, boldPaint)
        canvas.drawText("Kelas", 280f, y + 14f, boldPaint)
        canvas.drawText("Positif", 330f, y + 14f, boldPaint)
        canvas.drawText("Pelanggaran", 380f, y + 14f, boldPaint)
        canvas.drawText("Total Poin", 450f, y + 14f, boldPaint)
        canvas.drawText("Predikat", 505f, y + 14f, boldPaint)

        y += 24f

        students.take(26).forEachIndexed { idx, s ->
            val rowY = y + 14f
            canvas.drawText("${idx + 1}", 42f, rowY, bodyPaint)
            canvas.drawText(s.nisn, 68f, rowY, bodyPaint)

            val shortName = if (s.name.length > 22) s.name.take(20) + ".." else s.name
            canvas.drawText(shortName, 130f, rowY, boldPaint)
            canvas.drawText(s.className, 280f, rowY, bodyPaint)
            canvas.drawText("+${s.positivePoints}", 330f, rowY, bodyPaint)
            canvas.drawText("-${s.violationPoints}", 380f, rowY, bodyPaint)

            val ptPaint = Paint().apply {
                color = if (s.currentPoints >= 0) Color.rgb(22, 163, 74) else Color.rgb(220, 38, 38)
                textSize = 9f
                isFakeBoldText = true
            }
            canvas.drawText("${s.currentPoints}", 450f, rowY, ptPaint)

            val shortLevel = when {
                s.currentPoints >= 150 -> "Emas"
                s.currentPoints >= 100 -> "Perak"
                s.currentPoints >= 50 -> "Perunggu"
                s.currentPoints >= 0 -> "Tunas"
                else -> "Konseling"
            }
            canvas.drawText(shortLevel, 505f, rowY, bodyPaint)

            y += 20f
            canvas.drawLine(35f, y, (pageWidth - 35).toFloat(), y, linePaint)
        }

        y = 740f
        canvas.drawText("Mengetahui, Kepala Sekolah", (pageWidth - 180).toFloat(), y, bodyPaint)
        y += 50f
        canvas.drawText("_________________________", (pageWidth - 180).toFloat(), y, bodyPaint)

        document.finishPage(page)

        val outputDir = File(context.cacheDir, "reports")
        if (!outputDir.exists()) outputDir.mkdirs()
        val file = File(outputDir, "Rekapitulasi_SIKAP_${System.currentTimeMillis()}.pdf")
        FileOutputStream(file).use { out ->
            document.writeTo(out)
        }
        document.close()

        return file
    }

    private fun drawScoreCard(
        canvas: Canvas,
        x: Float,
        y: Float,
        w: Float,
        h: Float,
        title: String,
        value: String,
        textColor: Int,
        bgColor: Int
    ) {
        val rect = RectF(x, y, x + w, y + h)
        val bgPaint = Paint().apply { color = bgColor }
        canvas.drawRoundRect(rect, 6f, 6f, bgPaint)

        val labelPaint = Paint().apply {
            color = Color.rgb(71, 85, 105)
            textSize = 9f
            textAlign = Paint.Align.CENTER
        }
        val valPaint = Paint().apply {
            color = textColor
            textSize = 15f
            isFakeBoldText = true
            textAlign = Paint.Align.CENTER
        }

        canvas.drawText(title, x + (w / 2f), y + 18f, labelPaint)
        canvas.drawText(value, x + (w / 2f), y + 42f, valPaint)
    }

    /**
     * Launch share intent for the generated PDF.
     */
    fun sharePdf(context: Context, file: File, title: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.provider",
            file
        )

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, "Bagikan Dokumen Laporan PDF")
        if (context !is android.app.Activity) {
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }
}
