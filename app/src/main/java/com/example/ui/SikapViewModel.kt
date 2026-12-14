package com.example.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.PointRule
import com.example.data.model.PointTransaction
import com.example.data.model.RewardItem
import com.example.data.model.RewardRedemption
import com.example.data.model.Student
import com.example.data.model.UserAccount
import com.example.data.model.UserRole
import com.example.data.remote.SyncResult
import com.example.data.repository.SikapRepository
import com.example.util.CsvExcelUtil
import com.example.util.PdfExporter
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

enum class NavigationScreen {
    LOGIN,
    ADMIN_DASHBOARD,
    TEACHER_INPUT,
    STUDENT_PORTAL,
    STUDENT_MANAGEMENT,
    LEADERBOARD,
    ASSESSMENT_AUDIT,
    REWARD_CATALOG,
    GOOGLE_SHEET_SYNC,
    BACKUP_RESTORE
}

class SikapViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SikapRepository(application)

    // Current logged in user
    private val _currentUser = MutableStateFlow<UserAccount?>(null)
    val currentUser: StateFlow<UserAccount?> = _currentUser.asStateFlow()

    // Navigation
    private val _currentScreen = MutableStateFlow(NavigationScreen.LOGIN)
    val currentScreen: StateFlow<NavigationScreen> = _currentScreen.asStateFlow()

    // Toast/Snackbar notifications
    private val _toastEvent = MutableSharedFlow<String>()
    val toastEvent: SharedFlow<String> = _toastEvent.asSharedFlow()

    // Filter states
    val selectedClassFilter = MutableStateFlow<String?>(null)
    val searchQuery = MutableStateFlow("")

    // Raw Flows from Repository
    val allStudents = repository.allStudentsFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val allTransactions = repository.allTransactionsFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val allRules = repository.allRulesFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val allRewards = repository.allRewardsFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val allRedemptions = repository.allRedemptionsFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val allClasses = repository.allClassesFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val allUsers = repository.allUsersFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    // Filtered students
    val filteredStudents: StateFlow<List<Student>> = combine(
        allStudents,
        selectedClassFilter,
        searchQuery
    ) { students, classFilter, query ->
        students.filter { s ->
            val matchesClass = classFilter == null || s.className.equals(classFilter, ignoreCase = true)
            val matchesQuery = query.isBlank() ||
                    s.name.contains(query, ignoreCase = true) ||
                    s.nisn.contains(query, ignoreCase = true)
            matchesClass && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Sync State
    private val _syncResult = MutableStateFlow<SyncResult?>(null)
    val syncResult: StateFlow<SyncResult?> = _syncResult.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    val sheetConfigManager = repository.sheetSyncManager

    // --- Authentication ---

    fun login(username: String, password: String) {
        viewModelScope.launch {
            val user = repository.authenticate(username, password)
            if (user != null) {
                _currentUser.value = user
                when (user.role) {
                    UserRole.ADMIN -> _currentScreen.value = NavigationScreen.ADMIN_DASHBOARD
                    UserRole.GURU -> _currentScreen.value = NavigationScreen.TEACHER_INPUT
                    UserRole.SISWA -> _currentScreen.value = NavigationScreen.STUDENT_PORTAL
                }
                _toastEvent.emit("Selamat datang, ${user.fullName}!")
            } else {
                _toastEvent.emit("Username atau password salah. Periksa kembali NISN atau username Anda.")
            }
        }
    }

    fun quickLoginAs(role: UserRole, studentNisn: String = "1001") {
        viewModelScope.launch {
            when (role) {
                UserRole.ADMIN -> login("admin", "admin123")
                UserRole.GURU -> login("guru", "guru123")
                UserRole.SISWA -> login(studentNisn, studentNisn)
            }
        }
    }

    fun logout() {
        _currentUser.value = null
        _currentScreen.value = NavigationScreen.LOGIN
    }

    fun navigateTo(screen: NavigationScreen) {
        _currentScreen.value = screen
    }

    // --- Point Recording (Pencatatan Poin Otomatis & Real-time) ---

    fun recordPoint(
        studentNisn: String,
        ruleTitle: String,
        category: String,
        points: Int,
        notes: String
    ) {
        val recorder = _currentUser.value?.fullName ?: "Guru Penilai"
        viewModelScope.launch {
            val ok = repository.recordPoint(
                studentNisn = studentNisn,
                ruleTitle = ruleTitle,
                category = category,
                points = points,
                recordedBy = recorder,
                notes = notes
            )
            if (ok) {
                val sign = if (points >= 0) "+$points" else "$points"
                _toastEvent.emit("Berhasil! Poin $sign telah dicatat untuk NISN $studentNisn.")
            } else {
                _toastEvent.emit("Gagal: Siswa dengan NISN $studentNisn tidak ditemukan.")
            }
        }
    }

    // --- Student Management ---

    fun saveStudent(student: Student) {
        viewModelScope.launch {
            repository.saveStudent(student)
            _toastEvent.emit("Data siswa ${student.name} berhasil disimpan.")
        }
    }

    fun deleteStudent(student: Student) {
        viewModelScope.launch {
            repository.deleteStudent(student)
            _toastEvent.emit("Data siswa ${student.name} telah dihapus.")
        }
    }

    fun importBulkStudents(csvText: String) {
        viewModelScope.launch {
            try {
                val parsed = CsvExcelUtil.parseBulkStudentsCsv(csvText)
                if (parsed.isEmpty()) {
                    _toastEvent.emit("Format data tidak valid atau kosong. Harap ikuti template CSV.")
                    return@launch
                }
                val count = repository.importBulkStudents(parsed)
                _toastEvent.emit("Berhasil mengimpor $count siswa! Akun NISN otomatis dibuat.")
            } catch (e: Exception) {
                _toastEvent.emit("Gagal impor data: ${e.localizedMessage}")
            }
        }
    }

    // --- Reward Catalog ---

    fun redeemReward(studentNisn: String, reward: RewardItem) {
        viewModelScope.launch {
            val success = repository.redeemReward(studentNisn, reward)
            if (success) {
                _toastEvent.emit("Hadiah '${reward.title}' berhasil ditukarkan!")
            } else {
                _toastEvent.emit("Poin tidak mencukupi untuk menukar hadiah ini.")
            }
        }
    }

    fun saveReward(reward: RewardItem) {
        viewModelScope.launch {
            if (reward.id == 0L) {
                repository.insertReward(reward)
                _toastEvent.emit("Hadiah baru ditambahkan ke katalog.")
            } else {
                repository.updateReward(reward)
                _toastEvent.emit("Data hadiah berhasil diperbarui.")
            }
        }
    }

    fun deleteReward(reward: RewardItem) {
        viewModelScope.launch {
            repository.deleteReward(reward)
            _toastEvent.emit("Hadiah telah dihapus dari katalog.")
        }
    }

    // --- Rules Management ---

    fun saveRule(rule: PointRule) {
        viewModelScope.launch {
            repository.insertRule(rule)
            _toastEvent.emit("Aturan karakter '${rule.title}' disimpan.")
        }
    }

    fun deleteRule(rule: PointRule) {
        viewModelScope.launch {
            repository.deleteRule(rule)
            _toastEvent.emit("Aturan karakter dihapus.")
        }
    }

    // --- PDF and CSV Reporting ---

    fun exportStudentsCsv(context: Context) {
        viewModelScope.launch {
            try {
                val students = allStudents.value
                val file = CsvExcelUtil.exportStudentsCsv(context, students)
                CsvExcelUtil.shareFile(
                    context,
                    file,
                    "text/csv",
                    "Ekspor Data Siswa SIKAP CSV"
                )
                _toastEvent.emit("File CSV berhasil dibuat: ${file.name}")
            } catch (e: Exception) {
                _toastEvent.emit("Gagal ekspor CSV: ${e.localizedMessage}")
            }
        }
    }

    fun exportTransactionsCsv(context: Context) {
        viewModelScope.launch {
            try {
                val transactions = allTransactions.value
                val file = CsvExcelUtil.exportTransactionsCsv(context, transactions)
                CsvExcelUtil.shareFile(
                    context,
                    file,
                    "text/csv",
                    "Ekspor Riwayat Poin SIKAP CSV"
                )
                _toastEvent.emit("File CSV riwayat berhasil dibuat: ${file.name}")
            } catch (e: Exception) {
                _toastEvent.emit("Gagal ekspor riwayat: ${e.localizedMessage}")
            }
        }
    }

    fun downloadStudentPdf(context: Context, student: Student) {
        viewModelScope.launch {
            try {
                val txs = allTransactions.value.filter { it.studentNisn == student.nisn }
                val pdfFile = PdfExporter.generateStudentPdf(context, student, txs)
                PdfExporter.sharePdf(context, pdfFile, "Rapor Karakter - ${student.name}")
                _toastEvent.emit("Rapor PDF siswa ${student.name} siap diunduh/dibagikan.")
            } catch (e: Exception) {
                _toastEvent.emit("Gagal membuat PDF: ${e.localizedMessage}")
            }
        }
    }

    fun downloadSchoolSummaryPdf(context: Context) {
        viewModelScope.launch {
            try {
                val students = filteredStudents.value
                val selectedClass = selectedClassFilter.value
                val pdfFile = PdfExporter.generateSchoolSummaryPdf(context, students, selectedClass)
                PdfExporter.sharePdf(context, pdfFile, "Rekapitulasi Karakter SIKAP")
                _toastEvent.emit("Laporan Rekapitulasi PDF siap diunduh/dibagikan.")
            } catch (e: Exception) {
                _toastEvent.emit("Gagal membuat Rekapitulasi PDF: ${e.localizedMessage}")
            }
        }
    }

    // --- Google Sheets Sync & Backup ---

    fun syncWithGoogleSheet() {
        viewModelScope.launch {
            _isSyncing.value = true
            val res = repository.syncWithGoogleSheet()
            _syncResult.value = res
            _isSyncing.value = false
            _toastEvent.emit(res.message)
        }
    }

    fun updateGoogleSheetConfig(url: String, sheetId: String, autoSync: Boolean) {
        sheetConfigManager.webAppUrl = url
        sheetConfigManager.sheetId = sheetId
        sheetConfigManager.autoSyncEnabled = autoSync
        viewModelScope.launch {
            _toastEvent.emit("Pengaturan Google Sheet tersimpan.")
        }
    }

    fun exportBackup(onResult: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val json = repository.exportBackupJson()
                onResult(json)
                _toastEvent.emit("Cadangan data (JSON) berhasil dibuat.")
            } catch (e: Exception) {
                _toastEvent.emit("Gagal backup: ${e.localizedMessage}")
            }
        }
    }

    fun restoreBackup(json: String) {
        viewModelScope.launch {
            val ok = repository.importBackupJson(json)
            if (ok) {
                _toastEvent.emit("Pemulihan data (Restore) berhasil!")
            } else {
                _toastEvent.emit("Format file backup tidak valid.")
            }
        }
    }
}
