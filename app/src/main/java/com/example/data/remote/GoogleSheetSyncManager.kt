package com.example.data.remote

import android.content.Context
import android.content.SharedPreferences
import com.example.data.model.PointTransaction
import com.example.data.model.Student
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class SyncResult(
    val success: Boolean,
    val message: String,
    val pushedRecordsCount: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
)

class GoogleSheetSyncManager(private val context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("sikap_sheet_prefs", Context.MODE_PRIVATE)

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    var webAppUrl: String
        get() = prefs.getString("web_app_url", "") ?: ""
        set(value) = prefs.edit().putString("web_app_url", value.trim()).apply()

    var sheetId: String
        get() = prefs.getString("sheet_id", "SIKAP-Master-Sheet-2026") ?: "SIKAP-Master-Sheet-2026"
        set(value) = prefs.edit().putString("sheet_id", value.trim()).apply()

    var autoSyncEnabled: Boolean
        get() = prefs.getBoolean("auto_sync_enabled", true)
        set(value) = prefs.edit().putBoolean("auto_sync_enabled", value).apply()

    var lastSyncTimestamp: Long
        get() = prefs.getLong("last_sync_time", 0L)
        set(value) = prefs.edit().putLong("last_sync_time", value).apply()

    /**
     * Synchronize students and point transactions to Google Sheets via Google Apps Script Web App.
     */
    suspend fun syncToGoogleSheet(
        students: List<Student>,
        transactions: List<PointTransaction>
    ): SyncResult = withContext(Dispatchers.IO) {
        val targetUrl = webAppUrl.trim()

        if (targetUrl.isEmpty()) {
            // Local simulation mode when user hasn't set an Apps Script URL yet
            lastSyncTimestamp = System.currentTimeMillis()
            return@withContext SyncResult(
                success = true,
                message = "Mode Lokal Aktif: Data tersimpan aman di database offline. Konfigurasikan URL Apps Script Google Sheet untuk sinkronisasi cloud langsung.",
                pushedRecordsCount = transactions.size
            )
        }

        try {
            val rootJson = JSONObject().apply {
                put("action", "SYNC_ALL")
                put("sheetId", sheetId)
                put("timestamp", System.currentTimeMillis())

                val studentsArr = JSONArray()
                students.forEach { s ->
                    val sObj = JSONObject().apply {
                        put("nisn", s.nisn)
                        put("nama", s.name)
                        put("kelas", s.className)
                        put("jenisKelamin", s.gender)
                        put("noHpOrtu", s.parentPhone)
                        put("namaOrtu", s.parentName)
                        put("poinPositif", s.positivePoints)
                        put("poinPelanggaran", s.violationPoints)
                        put("poinDitebus", s.redeemedPoints)
                        put("poinBersih", s.currentPoints)
                        put("levelKarakter", s.characterLevel)
                    }
                    studentsArr.put(sObj)
                }
                put("students", studentsArr)

                val transactionsArr = JSONArray()
                transactions.forEach { t ->
                    val tObj = JSONObject().apply {
                        put("id", t.id)
                        put("nisn", t.studentNisn)
                        put("namaSiswa", t.studentName)
                        put("kelas", t.className)
                        put("kegiatan", t.ruleTitle)
                        put("kategori", t.category)
                        put("poin", t.points)
                        put("guruPenilai", t.recordedBy)
                        put("catatan", t.notes)
                        put("waktu", t.timestamp)
                    }
                    transactionsArr.put(tObj)
                }
                put("transactions", transactionsArr)
            }

            val body = rootJson.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
            val request = Request.Builder()
                .url(targetUrl)
                .post(body)
                .build()

            val response = client.newCall(request).execute()
            if (response.isSuccessful) {
                lastSyncTimestamp = System.currentTimeMillis()
                SyncResult(
                    success = true,
                    message = "Sinkronisasi Google Sheet berhasil! ${students.size} siswa & ${transactions.size} riwayat poin terkirim.",
                    pushedRecordsCount = transactions.size
                )
            } else {
                SyncResult(
                    success = false,
                    message = "Gagal menghubungi Google Sheet: HTTP ${response.code} - ${response.message}"
                )
            }
        } catch (e: Exception) {
            SyncResult(
                success = false,
                message = "Kesalahan koneksi Google Sheet: ${e.localizedMessage ?: e.message}"
            )
        }
    }

    /**
     * Generates the sample Google Apps Script code for the user to copy-paste into their Google Sheets.
     */
    fun getSampleAppsScriptCode(): String {
        return """
// ============================================================
// GOOGLE APPS SCRIPT UNTUK DATABASE SIKAP
// Langkah Instalasi:
// 1. Buat Google Sheet baru di Google Drive
// 2. Klik menu 'Extensions' (Ekstensi) > 'Apps Script'
// 3. Hapus semua kode yang ada, ganti dengan skrip di bawah ini
// 4. Klik 'Deploy' (Terapkan) > 'New deployment' (Penerapan Baru)
// 5. Pilih tipe 'Web app', jalankan sebagai 'Me', akses 'Anyone'
// 6. Salin Web App URL dan tempel ke menu Sinkronisasi di aplikasi SIKAP
// ============================================================

function doPost(e) {
  try {
    var ss = SpreadsheetApp.getActiveSpreadsheet();
    var data = JSON.parse(e.postData.contents);
    
    // Sheet Data Siswa
    var studentSheet = ss.getSheetByName("Data_Siswa");
    if (!studentSheet) {
      studentSheet = ss.insertSheet("Data_Siswa");
      studentSheet.appendRow(["NISN", "Nama Lengkap", "Kelas", "L/P", "HP Ortu", "Poin Positif", "Pelanggaran", "Poin Bersih", "Predikat Karakter"]);
      studentSheet.getRange(1, 1, 1, 9).setBackground("#1D4ED8").setFontColor("#FFFFFF").setFontWeight("bold");
    }
    
    // Sheet Riwayat Poin
    var logSheet = ss.getSheetByName("Log_Poin");
    if (!logSheet) {
      logSheet = ss.insertSheet("Log_Poin");
      logSheet.appendRow(["ID", "Waktu", "NISN", "Nama Siswa", "Kelas", "Karakter/Kegiatan", "Kategori", "Poin", "Guru Penilai", "Catatan"]);
      logSheet.getRange(1, 1, 1, 10).setBackground("#1D4ED8").setFontColor("#FFFFFF").setFontWeight("bold");
    }
    
    if (data.students && data.students.length > 0) {
      // Perbarui Data Siswa
      var lastRow = studentSheet.getLastRow();
      if (lastRow > 1) {
        studentSheet.getRange(2, 1, lastRow - 1, 9).clearContent();
      }
      var studentRows = [];
      data.students.forEach(function(s) {
        studentRows.push([s.nisn, s.nama, s.kelas, s.jenisKelamin, s.noHpOrtu, s.poinPositif, s.poinPelanggaran, s.poinBersih, s.levelKarakter]);
      });
      if (studentRows.length > 0) {
        studentSheet.getRange(2, 1, studentRows.length, 9).setValues(studentRows);
      }
    }
    
    if (data.transactions && data.transactions.length > 0) {
      var logRows = [];
      data.transactions.forEach(function(t) {
        var dateStr = new Date(t.waktu).toLocaleString("id-ID");
        logRows.push([t.id, dateStr, t.nisn, t.namaSiswa, t.kelas, t.kegiatan, t.kategori, t.poin, t.guruPenilai, t.catatan]);
      });
      if (logRows.length > 0) {
        var lastLogRow = logSheet.getLastRow();
        if (lastLogRow > 1) {
          logSheet.getRange(2, 1, lastLogRow - 1, 10).clearContent();
        }
        logSheet.getRange(2, 1, logRows.length, 10).setValues(logRows);
      }
    }
    
    return ContentService.createTextOutput(JSON.stringify({
      status: "SUCCESS",
      message: "Data SIKAP berhasil disinkronkan ke Google Sheet",
      time: new Date().toISOString()
    })).setMimeType(ContentService.MimeType.JSON);
    
  } catch(err) {
    return ContentService.createTextOutput(JSON.stringify({
      status: "ERROR",
      message: err.toString()
    })).setMimeType(ContentService.MimeType.JSON);
  }
}

function doGet(e) {
  return ContentService.createTextOutput(JSON.stringify({
    status: "OK",
    service: "SIKAP Google Sheets Webhook Service",
    timestamp: new Date().toISOString()
  })).setMimeType(ContentService.MimeType.JSON);
}
""".trimIndent()
    }
}
