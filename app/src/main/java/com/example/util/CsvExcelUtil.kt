package com.example.util

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.data.model.PointTransaction
import com.example.data.model.Student
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CsvExcelUtil {

    private val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale("id", "ID"))

    /**
     * Exports students list into CSV format (compatible with Microsoft Excel & Google Sheets).
     */
    fun exportStudentsCsv(context: Context, students: List<Student>): File {
        val outputDir = File(context.cacheDir, "exports")
        if (!outputDir.exists()) outputDir.mkdirs()
        val file = File(outputDir, "Data_Siswa_SIKAP_${System.currentTimeMillis()}.csv")

        FileOutputStream(file).use { out ->
            val header = "NISN,Nama Siswa,Kelas,Jenis Kelamin,Nama Wali Murid,No HP Wali,Poin Positif,Pelanggaran,Poin Ditebus,Total Poin Bersih,Predikat Karakter\n"
            out.write(header.toByteArray(Charsets.UTF_8))

            students.forEach { s ->
                val line = buildString {
                    append("\"${s.nisn}\",")
                    append("\"${s.name.replace("\"", "\"\"")}\",")
                    append("\"${s.className}\",")
                    append("\"${s.gender}\",")
                    append("\"${s.parentName.replace("\"", "\"\"")}\",")
                    append("\"${s.parentPhone}\",")
                    append("${s.positivePoints},")
                    append("${s.violationPoints},")
                    append("${s.redeemedPoints},")
                    append("${s.currentPoints},")
                    append("\"${s.characterLevel}\"\n")
                }
                out.write(line.toByteArray(Charsets.UTF_8))
            }
        }
        return file
    }

    /**
     * Exports transactions list into CSV format.
     */
    fun exportTransactionsCsv(context: Context, transactions: List<PointTransaction>): File {
        val outputDir = File(context.cacheDir, "exports")
        if (!outputDir.exists()) outputDir.mkdirs()
        val file = File(outputDir, "Riwayat_Poin_SIKAP_${System.currentTimeMillis()}.csv")

        FileOutputStream(file).use { out ->
            val header = "ID Transaksi,Waktu,NISN,Nama Siswa,Kelas,Aktivitas Karakter,Kategori,Perubahan Poin,Guru Penilai,Catatan\n"
            out.write(header.toByteArray(Charsets.UTF_8))

            transactions.forEach { t ->
                val dateStr = dateFormat.format(Date(t.timestamp))
                val line = buildString {
                    append("${t.id},")
                    append("\"$dateStr\",")
                    append("\"${t.studentNisn}\",")
                    append("\"${t.studentName.replace("\"", "\"\"")}\",")
                    append("\"${t.className}\",")
                    append("\"${t.ruleTitle.replace("\"", "\"\"")}\",")
                    append("\"${t.category.replace("\"", "\"\"")}\",")
                    append("${t.points},")
                    append("\"${t.recordedBy.replace("\"", "\"\"")}\",")
                    append("\"${t.notes.replace("\"", "\"\"")}\"\n")
                }
                out.write(line.toByteArray(Charsets.UTF_8))
            }
        }
        return file
    }

    /**
     * Parse raw CSV or Excel text copied by user for bulk student import.
     * Expected format: NISN, Nama, Kelas, Jenis Kelamin (L/P), No HP Ortu, Nama Ortu
     */
    fun parseBulkStudentsCsv(text: String): List<Student> {
        val result = mutableListOf<Student>()
        val lines = text.lines()

        for (line in lines) {
            val trimmed = line.trim()
            if (trimmed.isEmpty()) continue

            // Support comma or semicolon or tab
            val separator = when {
                trimmed.contains(";") -> ";"
                trimmed.contains("\t") -> "\t"
                else -> ","
            }

            val tokens = trimmed.split(separator).map { it.trim().removeSurrounding("\"") }
            if (tokens.isEmpty()) continue

            // Skip header if line starts with non-digit like "NISN" or "No"
            val firstToken = tokens[0]
            if (firstToken.equals("NISN", ignoreCase = true) ||
                firstToken.equals("No", ignoreCase = true) ||
                firstToken.equals("Nama", ignoreCase = true)
            ) {
                continue
            }

            if (tokens.size >= 3) {
                val nisn = tokens[0]
                val name = tokens[1]
                val className = tokens[2]
                val gender = if (tokens.size > 3 && tokens[3].isNotEmpty()) {
                    if (tokens[3].uppercase(Locale.ROOT).startsWith("P")) "P" else "L"
                } else "L"

                val phone = if (tokens.size > 4) tokens[4] else ""
                val parentName = if (tokens.size > 5) tokens[5] else "Wali Murid"

                if (nisn.isNotBlank() && name.isNotBlank()) {
                    result.add(
                        Student(
                            nisn = nisn,
                            name = name,
                            className = className.ifBlank { "7A" },
                            gender = gender,
                            parentPhone = phone,
                            parentName = parentName,
                            positivePoints = 0,
                            violationPoints = 0,
                            redeemedPoints = 0,
                            currentPoints = 0
                        )
                    )
                }
            }
        }
        return result
    }

    fun getSampleCsvTemplate(): String {
        return """NISN,Nama Siswa,Kelas,Jenis Kelamin,No HP Ortu,Nama Ortu
1010,Dimas Danendra,7A,L,081234567890,Bpk. Danendra
1011,Annisa Fitriani,7A,P,081298765432,Ibu. Fitriani
1012,Farhan Alamsyah,7B,L,081355556666,Bpk. Alamsyah
1013,Zahra Aulia,8A,P,081477778888,Ibu. Aulia
1014,Kevin Julio,8B,L,081512344321,Bpk. Julio"""
    }

    fun shareFile(context: Context, file: File, mimeType: String, title: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.provider",
            file
        )

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, title)
        if (context !is android.app.Activity) {
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }
}
