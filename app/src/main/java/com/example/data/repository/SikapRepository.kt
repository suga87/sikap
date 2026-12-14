package com.example.data.repository

import android.content.Context
import com.example.data.local.AppDatabase
import com.example.data.model.PointRule
import com.example.data.model.PointTransaction
import com.example.data.model.RewardItem
import com.example.data.model.RewardRedemption
import com.example.data.model.RuleType
import com.example.data.model.Student
import com.example.data.model.UserAccount
import com.example.data.model.UserRole
import com.example.data.remote.GoogleSheetSyncManager
import com.example.data.remote.SyncResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class SikapRepository(
    context: Context,
    private val database: AppDatabase = AppDatabase.getDatabase(context)
) {
    private val studentDao = database.studentDao()
    private val pointTransactionDao = database.pointTransactionDao()
    private val pointRuleDao = database.pointRuleDao()
    private val rewardDao = database.rewardDao()
    private val userDao = database.userDao()

    val sheetSyncManager = GoogleSheetSyncManager(context)

    init {
        CoroutineScope(Dispatchers.IO).launch {
            initializeDefaultDataIfNeeded()
        }
    }

    // Flows
    val allStudentsFlow: Flow<List<Student>> = studentDao.getAllStudentsFlow()
    val allTransactionsFlow: Flow<List<PointTransaction>> = pointTransactionDao.getAllTransactionsFlow()
    val allRulesFlow: Flow<List<PointRule>> = pointRuleDao.getAllRulesFlow()
    val allRewardsFlow: Flow<List<RewardItem>> = rewardDao.getAllRewardsFlow()
    val allRedemptionsFlow: Flow<List<RewardRedemption>> = rewardDao.getAllRedemptionsFlow()
    val allUsersFlow: Flow<List<UserAccount>> = userDao.getAllUsersFlow()
    val allClassesFlow: Flow<List<String>> = studentDao.getAllClassesFlow()

    fun getStudentByNisnFlow(nisn: String): Flow<Student?> = studentDao.getStudentByNisnFlow(nisn)
    fun getTransactionsForStudentFlow(nisn: String): Flow<List<PointTransaction>> =
        pointTransactionDao.getTransactionsForStudentFlow(nisn)
    fun getRedemptionsForStudentFlow(nisn: String): Flow<List<RewardRedemption>> =
        rewardDao.getRedemptionsForStudentFlow(nisn)

    suspend fun authenticate(username: String, passwordHash: String): UserAccount? =
        withContext(Dispatchers.IO) {
            userDao.authenticate(username.trim(), passwordHash.trim())
        }

    suspend fun getStudentByNisn(nisn: String): Student? = withContext(Dispatchers.IO) {
        studentDao.getStudentByNisn(nisn)
    }

    /**
     * Record character points automatically in real-time.
     */
    suspend fun recordPoint(
        studentNisn: String,
        ruleTitle: String,
        category: String,
        points: Int,
        recordedBy: String,
        notes: String = ""
    ): Boolean = withContext(Dispatchers.IO) {
        val student = studentDao.getStudentByNisn(studentNisn) ?: return@withContext false

        val newPos = if (points > 0) student.positivePoints + points else student.positivePoints
        val newViol = if (points < 0) student.violationPoints + (-points) else student.violationPoints
        val newCurrent = newPos - newViol - student.redeemedPoints

        val updatedStudent = student.copy(
            positivePoints = newPos,
            violationPoints = newViol,
            currentPoints = newCurrent,
            lastUpdated = System.currentTimeMillis()
        )
        studentDao.updateStudent(updatedStudent)

        val tx = PointTransaction(
            studentNisn = student.nisn,
            studentName = student.name,
            className = student.className,
            ruleTitle = ruleTitle,
            category = category,
            points = points,
            recordedBy = recordedBy,
            notes = notes,
            timestamp = System.currentTimeMillis(),
            isSyncedToSheet = false
        )
        pointTransactionDao.insertTransaction(tx)

        // If auto-sync is enabled, trigger sync in background
        if (sheetSyncManager.autoSyncEnabled && sheetSyncManager.webAppUrl.isNotBlank()) {
            CoroutineScope(Dispatchers.IO).launch {
                syncWithGoogleSheet()
            }
        }

        true
    }

    /**
     * Insert or update student and guarantee their NISN login account exists.
     */
    suspend fun saveStudent(student: Student) = withContext(Dispatchers.IO) {
        val currentPoints = student.positivePoints - student.violationPoints - student.redeemedPoints
        val adjusted = student.copy(
            currentPoints = currentPoints,
            lastUpdated = System.currentTimeMillis()
        )
        studentDao.insertStudent(adjusted)

        // Ensure user account for NISN exists
        val existingUser = userDao.getUserByUsername(student.nisn)
        if (existingUser == null) {
            userDao.insertUser(
                UserAccount(
                    username = student.nisn,
                    passwordHash = student.nisn, // NISN as password
                    fullName = student.name,
                    role = UserRole.SISWA,
                    studentNisn = student.nisn,
                    phoneNumber = student.parentPhone
                )
            )
        } else {
            // update full name if changed
            userDao.updateUser(
                existingUser.copy(
                    fullName = student.name,
                    phoneNumber = student.parentPhone
                )
            )
        }
    }

    suspend fun deleteStudent(student: Student) = withContext(Dispatchers.IO) {
        studentDao.deleteStudent(student)
        userDao.deleteUserByUsername(student.nisn)
    }

    suspend fun importBulkStudents(students: List<Student>): Int = withContext(Dispatchers.IO) {
        val userAccounts = mutableListOf<UserAccount>()
        val processedStudents = students.map { s ->
            val pts = s.positivePoints - s.violationPoints - s.redeemedPoints
            userAccounts.add(
                UserAccount(
                    username = s.nisn,
                    passwordHash = s.nisn,
                    fullName = s.name,
                    role = UserRole.SISWA,
                    studentNisn = s.nisn,
                    phoneNumber = s.parentPhone
                )
            )
            s.copy(currentPoints = pts, lastUpdated = System.currentTimeMillis())
        }

        studentDao.insertAll(processedStudents)
        userDao.insertAll(userAccounts)
        processedStudents.size
    }

    suspend fun insertUser(user: UserAccount) = withContext(Dispatchers.IO) {
        userDao.insertUser(user)
    }

    suspend fun deleteUser(username: String) = withContext(Dispatchers.IO) {
        userDao.deleteUserByUsername(username)
    }

    suspend fun insertRule(rule: PointRule) = withContext(Dispatchers.IO) {
        pointRuleDao.insertRule(rule)
    }

    suspend fun deleteRule(rule: PointRule) = withContext(Dispatchers.IO) {
        pointRuleDao.deleteRule(rule)
    }

    suspend fun insertReward(reward: RewardItem) = withContext(Dispatchers.IO) {
        rewardDao.insertReward(reward)
    }

    suspend fun updateReward(reward: RewardItem) = withContext(Dispatchers.IO) {
        rewardDao.updateReward(reward)
    }

    suspend fun deleteReward(reward: RewardItem) = withContext(Dispatchers.IO) {
        rewardDao.deleteReward(reward)
    }

    suspend fun redeemReward(studentNisn: String, reward: RewardItem): Boolean = withContext(Dispatchers.IO) {
        val student = studentDao.getStudentByNisn(studentNisn) ?: return@withContext false
        if (student.currentPoints < reward.pointsCost) return@withContext false

        val updatedRedeemed = student.redeemedPoints + reward.pointsCost
        val updatedCurrent = student.positivePoints - student.violationPoints - updatedRedeemed

        studentDao.updateStudent(
            student.copy(
                redeemedPoints = updatedRedeemed,
                currentPoints = updatedCurrent,
                lastUpdated = System.currentTimeMillis()
            )
        )

        // Decrease stock if limited
        if (reward.stock > 0) {
            rewardDao.updateReward(reward.copy(stock = reward.stock - 1))
        }

        rewardDao.insertRedemption(
            RewardRedemption(
                studentNisn = student.nisn,
                studentName = student.name,
                rewardId = reward.id,
                rewardTitle = reward.title,
                pointsCost = reward.pointsCost,
                status = "SELESAI",
                timestamp = System.currentTimeMillis()
            )
        )

        // Log transaction
        pointTransactionDao.insertTransaction(
            PointTransaction(
                studentNisn = student.nisn,
                studentName = student.name,
                className = student.className,
                ruleTitle = "Tukar Hadiah: ${reward.title}",
                category = "Penukaran Hadiah",
                points = -reward.pointsCost,
                recordedBy = "Sistem SIKAP",
                notes = "Penukaran katalog hadiah berhasil",
                timestamp = System.currentTimeMillis()
            )
        )

        true
    }

    suspend fun syncWithGoogleSheet(): SyncResult = withContext(Dispatchers.IO) {
        val students = studentDao.getAllStudentsList()
        val transactions = pointTransactionDao.getAllTransactionsList()
        val result = sheetSyncManager.syncToGoogleSheet(students, transactions)
        if (result.success) {
            val unSynced = pointTransactionDao.getUnsyncedTransactions()
            if (unSynced.isNotEmpty()) {
                pointTransactionDao.markAsSynced(unSynced.map { it.id })
            }
        }
        result
    }

    suspend fun exportBackupJson(): String = withContext(Dispatchers.IO) {
        val students = studentDao.getAllStudentsList()
        val transactions = pointTransactionDao.getAllTransactionsList()
        val rewards = rewardDao.getAllRewardsList()

        val root = JSONObject().apply {
            put("version", 1)
            put("appName", "SIKAP")
            put("exportTimestamp", System.currentTimeMillis())

            val studentsArr = JSONArray()
            students.forEach { s ->
                val obj = JSONObject().apply {
                    put("nisn", s.nisn)
                    put("name", s.name)
                    put("className", s.className)
                    put("gender", s.gender)
                    put("parentPhone", s.parentPhone)
                    put("parentName", s.parentName)
                    put("positivePoints", s.positivePoints)
                    put("violationPoints", s.violationPoints)
                    put("redeemedPoints", s.redeemedPoints)
                    put("currentPoints", s.currentPoints)
                }
                studentsArr.put(obj)
            }
            put("students", studentsArr)

            val txArr = JSONArray()
            transactions.forEach { t ->
                val obj = JSONObject().apply {
                    put("id", t.id)
                    put("studentNisn", t.studentNisn)
                    put("studentName", t.studentName)
                    put("className", t.className)
                    put("ruleTitle", t.ruleTitle)
                    put("category", t.category)
                    put("points", t.points)
                    put("recordedBy", t.recordedBy)
                    put("notes", t.notes)
                    put("timestamp", t.timestamp)
                }
                txArr.put(obj)
            }
            put("transactions", txArr)
        }
        root.toString(2)
    }

    suspend fun importBackupJson(jsonStr: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val root = JSONObject(jsonStr)
            val studentsArr = root.optJSONArray("students")
            if (studentsArr != null) {
                val studentList = mutableListOf<Student>()
                val userAccounts = mutableListOf<UserAccount>()
                for (i in 0 until studentsArr.length()) {
                    val o = studentsArr.getJSONObject(i)
                    val s = Student(
                        nisn = o.getString("nisn"),
                        name = o.getString("name"),
                        className = o.optString("className", "7A"),
                        gender = o.optString("gender", "L"),
                        parentPhone = o.optString("parentPhone", ""),
                        parentName = o.optString("parentName", "Wali Murid"),
                        positivePoints = o.optInt("positivePoints", 0),
                        violationPoints = o.optInt("violationPoints", 0),
                        redeemedPoints = o.optInt("redeemedPoints", 0),
                        currentPoints = o.optInt("currentPoints", 0)
                    )
                    studentList.add(s)
                    userAccounts.add(
                        UserAccount(
                            username = s.nisn,
                            passwordHash = s.nisn,
                            fullName = s.name,
                            role = UserRole.SISWA,
                            studentNisn = s.nisn,
                            phoneNumber = s.parentPhone
                        )
                    )
                }
                studentDao.insertAll(studentList)
                userDao.insertAll(userAccounts)
            }

            val txArr = root.optJSONArray("transactions")
            if (txArr != null) {
                val txList = mutableListOf<PointTransaction>()
                for (i in 0 until txArr.length()) {
                    val o = txArr.getJSONObject(i)
                    val t = PointTransaction(
                        id = 0, // new ID
                        studentNisn = o.getString("studentNisn"),
                        studentName = o.getString("studentName"),
                        className = o.optString("className", "7A"),
                        ruleTitle = o.getString("ruleTitle"),
                        category = o.optString("category", "Umum"),
                        points = o.getInt("points"),
                        recordedBy = o.optString("recordedBy", "Admin"),
                        notes = o.optString("notes", ""),
                        timestamp = o.optLong("timestamp", System.currentTimeMillis())
                    )
                    txList.add(t)
                }
                pointTransactionDao.insertAll(txList)
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    private suspend fun initializeDefaultDataIfNeeded() {
        // 1. Check & Seed Users
        if (userDao.getUserCount() == 0) {
            userDao.insertAll(
                listOf(
                    UserAccount(
                        username = "admin",
                        passwordHash = "admin123",
                        fullName = "Bapak Hendra (Kepala Admin SIKAP)",
                        role = UserRole.ADMIN
                    ),
                    UserAccount(
                        username = "guru",
                        passwordHash = "guru123",
                        fullName = "Ibu Siti Rahayu, S.Pd",
                        role = UserRole.GURU
                    ),
                    UserAccount(
                        username = "guru2",
                        passwordHash = "guru123",
                        fullName = "Bapak Ahmad Fauzi, M.Pd",
                        role = UserRole.GURU
                    )
                )
            )
        }

        // 2. Check & Seed Rules (Pencatatan Poin Otomatis)
        if (pointRuleDao.getRuleCount() == 0) {
            pointRuleDao.insertAll(
                listOf(
                    // POSITIVE RULES
                    PointRule(
                        code = "PR-01",
                        title = "Jujur Menemukan & Mengembalikan Barang",
                        category = "Kejujuran & Akhlak",
                        type = RuleType.POSITIVE,
                        points = 25,
                        description = "Menyerahkan barang hilang kepada guru piket / pemilik"
                    ),
                    PointRule(
                        code = "PR-02",
                        title = "Juara Lomba Akademik / Olahraga / Seni",
                        category = "Prestasi",
                        type = RuleType.POSITIVE,
                        points = 40,
                        description = "Meraih prestasi tingkat sekolah, kota, atau nasional"
                    ),
                    PointRule(
                        code = "PR-03",
                        title = "Sholat Berjamaah / Ibadah Rutin Tepat Waktu",
                        category = "Keagamaan",
                        type = RuleType.POSITIVE,
                        points = 15,
                        description = "Mengikuti kegiatan ibadah sekolah dengan tertib dan khusyuk"
                    ),
                    PointRule(
                        code = "PR-04",
                        title = "Menjaga Kebersihan & Membuang Sampah",
                        category = "Kepedulian Lingkungan",
                        type = RuleType.POSITIVE,
                        points = 10,
                        description = "Inisiatif memungut sampah dan menjaga keasrian kelas/sekolah"
                    ),
                    PointRule(
                        code = "PR-05",
                        title = "Membantu Guru / Teman Yang Kesulitan",
                        category = "Sosial & Empati",
                        type = RuleType.POSITIVE,
                        points = 15,
                        description = "Tolong menolong dan gotong royong tanpa pamrih"
                    ),
                    PointRule(
                        code = "PR-06",
                        title = "Petugas Upacara / Pemimpin Doa Kelas",
                        category = "Kepemimpinan",
                        type = RuleType.POSITIVE,
                        points = 20,
                        description = "Menjalankan tugas amanah upacara bendera dengan disiplin prima"
                    ),
                    PointRule(
                        code = "PR-07",
                        title = "Kehadiran 100% Disiplin Tanpa Terlambat",
                        category = "Kedisiplinan",
                        type = RuleType.POSITIVE,
                        points = 20,
                        description = "Hadir setiap hari tepat waktu selama periode penilaian"
                    ),
                    PointRule(
                        code = "PR-08",
                        title = "Membaca & Mereview Buku Perpustakaan",
                        category = "Literasi",
                        type = RuleType.POSITIVE,
                        points = 15,
                        description = "Menyelesaikan pinjaman buku dan mengisi jurnal literasi"
                    ),

                    // VIOLATION RULES
                    PointRule(
                        code = "PL-01",
                        title = "Terlambat Hadir di Sekolah",
                        category = "Kedisiplinan",
                        type = RuleType.VIOLATION,
                        points = -10,
                        description = "Tiba setelah bel masuk sekolah berbunyi"
                    ),
                    PointRule(
                        code = "PL-02",
                        title = "Seragam Tidak Lengkap / Tidak Rapi",
                        category = "Kerapian",
                        type = RuleType.VIOLATION,
                        points = -5,
                        description = "Atribut badge, dasi, atau sepatu tidak sesuai tata tertib"
                    ),
                    PointRule(
                        code = "PL-03",
                        title = "Tidak Mengerjakan Tugas / PR",
                        category = "Akademik",
                        type = RuleType.VIOLATION,
                        points = -10,
                        description = "Melalaikan kewajiban tugas belajar mandiri"
                    ),
                    PointRule(
                        code = "PL-04",
                        title = "Membuat Kegaduhan Saat KBM",
                        category = "Ketertiban",
                        type = RuleType.VIOLATION,
                        points = -10,
                        description = "Mengganggu konsentrasi belajar teman sekelas"
                    ),
                    PointRule(
                        code = "PL-05",
                        title = "Membuang Sampah Sembarangan",
                        category = "Kebersihan",
                        type = RuleType.VIOLATION,
                        points = -10,
                        description = "Meninggalkan sampah di laci meja atau halaman"
                    ),
                    PointRule(
                        code = "PL-06",
                        title = "Main HP / Game Tanpa Instruksi Guru",
                        category = "Kedisiplinan",
                        type = RuleType.VIOLATION,
                        points = -15,
                        description = "Menggunakan gawai saat kegiatan pembelajaran"
                    ),
                    PointRule(
                        code = "PL-07",
                        title = "Berkata Kasar atau Tidak Sopan",
                        category = "Etika & Akhlak",
                        type = RuleType.VIOLATION,
                        points = -20,
                        description = "Mengucapkan kata makian kepada sesama atau staf sekolah"
                    ),
                    PointRule(
                        code = "PL-08",
                        title = "Meninggalkan Jam Pelajaran Tanpa Izin",
                        category = "Pelanggaran Berat",
                        type = RuleType.VIOLATION,
                        points = -30,
                        description = "Membolos kelas atau keluar dari lingkungan sekolah"
                    )
                )
            )
        }

        // 3. Check & Seed Rewards
        if (rewardDao.getRewardCount() == 0) {
            rewardDao.insertAllRewards(
                listOf(
                    RewardItem(
                        title = "Piagam Penghargaan Bintang Karakter",
                        description = "Sertifikat resmi bertanda tangan Kepala Sekolah untuk portofolio siswa",
                        pointsCost = 150,
                        stock = 50,
                        iconKey = "trophy"
                    ),
                    RewardItem(
                        title = "Voucher Belanja Koperasi Rp 25.000",
                        description = "Dapat dibelanjakan untuk alat tulis atau makanan sehat di koperasi",
                        pointsCost = 100,
                        stock = 25,
                        iconKey = "voucher"
                    ),
                    RewardItem(
                        title = "Pin Logam 'Siswa Berbudi Pekerti'",
                        description = "Pin enamel eksklusif untuk disematkan di seragam sekolah",
                        pointsCost = 75,
                        stock = 30,
                        iconKey = "medal"
                    ),
                    RewardItem(
                        title = "Buku Tulis Hardcover SIKAP Limited",
                        description = "Notebook premium bergaris tebal untuk mencatat materi pelajaran",
                        pointsCost = 60,
                        stock = 40,
                        iconKey = "book"
                    ),
                    RewardItem(
                        title = "Bebas Tiket Antre Perpustakaan 1 Bulan",
                        description = "Akses prioritas peminjaman buku terpopuler dan ruang baca ber-AC",
                        pointsCost = 50,
                        stock = 20,
                        iconKey = "ticket"
                    )
                )
            )
        }

        // 4. Check & Seed Sample Students
        val existingStudents = studentDao.getAllStudentsList()
        if (existingStudents.isEmpty()) {
            val sampleStudents = listOf(
                Student(
                    nisn = "1001",
                    name = "Ahmad Pratama",
                    className = "7A",
                    gender = "L",
                    parentPhone = "081234567890",
                    parentName = "Bpk. Hendro Pratama",
                    positivePoints = 145,
                    violationPoints = 10,
                    redeemedPoints = 0,
                    currentPoints = 135
                ),
                Student(
                    nisn = "1002",
                    name = "Siti Rahma Azzahra",
                    className = "7A",
                    gender = "P",
                    parentPhone = "081298765432",
                    parentName = "Ibu Sri Rahayu",
                    positivePoints = 180,
                    violationPoints = 0,
                    redeemedPoints = 50,
                    currentPoints = 130
                ),
                Student(
                    nisn = "1003",
                    name = "Budi Santoso",
                    className = "7B",
                    gender = "L",
                    parentPhone = "081355556666",
                    parentName = "Bpk. Joko Santoso",
                    positivePoints = 95,
                    violationPoints = 20,
                    redeemedPoints = 0,
                    currentPoints = 75
                ),
                Student(
                    nisn = "1004",
                    name = "Dewi Lestari",
                    className = "8A",
                    gender = "P",
                    parentPhone = "081477778888",
                    parentName = "Ibu Endang Lestari",
                    positivePoints = 160,
                    violationPoints = 5,
                    redeemedPoints = 0,
                    currentPoints = 155
                ),
                Student(
                    nisn = "1005",
                    name = "Rizky Ramadhan",
                    className = "8B",
                    gender = "L",
                    parentPhone = "081512344321",
                    parentName = "Bpk. Dani Ramadhan",
                    positivePoints = 65,
                    violationPoints = 15,
                    redeemedPoints = 0,
                    currentPoints = 50
                ),
                Student(
                    nisn = "1006",
                    name = "Nurul Hidayah",
                    className = "9A",
                    gender = "P",
                    parentPhone = "081699990000",
                    parentName = "Bpk. Hidayat",
                    positivePoints = 120,
                    violationPoints = 10,
                    redeemedPoints = 25,
                    currentPoints = 85
                )
            )

            studentDao.insertAll(sampleStudents)

            // Seed user accounts for each student with username = NISN, password = NISN
            val studentAccounts = sampleStudents.map { s ->
                UserAccount(
                    username = s.nisn,
                    passwordHash = s.nisn,
                    fullName = s.name,
                    role = UserRole.SISWA,
                    studentNisn = s.nisn,
                    phoneNumber = s.parentPhone
                )
            }
            userDao.insertAll(studentAccounts)

            // Seed initial activity transactions
            val currentTime = System.currentTimeMillis()
            val sampleTransactions = listOf(
                PointTransaction(
                    studentNisn = "1004",
                    studentName = "Dewi Lestari",
                    className = "8A",
                    ruleTitle = "Juara Lomba Akademik / Olahraga / Seni",
                    category = "Prestasi",
                    points = 40,
                    recordedBy = "Ibu Siti Rahayu, S.Pd",
                    notes = "Juara 1 Olimpiade Sains Matematika Tingkat Kota",
                    timestamp = currentTime - 3600000 * 2
                ),
                PointTransaction(
                    studentNisn = "1002",
                    studentName = "Siti Rahma Azzahra",
                    className = "7A",
                    ruleTitle = "Jujur Menemukan & Mengembalikan Barang",
                    category = "Kejujuran & Akhlak",
                    points = 25,
                    recordedBy = "Bapak Ahmad Fauzi, M.Pd",
                    notes = "Mengembalikan dompet berisi uang milik staf tata usaha",
                    timestamp = currentTime - 3600000 * 5
                ),
                PointTransaction(
                    studentNisn = "1001",
                    studentName = "Ahmad Pratama",
                    className = "7A",
                    ruleTitle = "Petugas Upacara / Pemimpin Doa Kelas",
                    category = "Kepemimpinan",
                    points = 20,
                    recordedBy = "Ibu Siti Rahayu, S.Pd",
                    notes = "Menjadi komandan upacara hari Senin dengan sangat baik",
                    timestamp = currentTime - 3600000 * 12
                ),
                PointTransaction(
                    studentNisn = "1003",
                    studentName = "Budi Santoso",
                    className = "7B",
                    ruleTitle = "Terlambat Hadir di Sekolah",
                    category = "Kedisiplinan",
                    points = -10,
                    recordedBy = "Bapak Ahmad Fauzi, M.Pd",
                    notes = "Tiba pukul 07.25 WIB (gerbang ditutup 07.00)",
                    timestamp = currentTime - 3600000 * 24
                ),
                PointTransaction(
                    studentNisn = "1005",
                    studentName = "Rizky Ramadhan",
                    className = "8B",
                    ruleTitle = "Menjaga Kebersihan & Membuang Sampah",
                    category = "Kepedulian Lingkungan",
                    points = 10,
                    recordedBy = "Ibu Siti Rahayu, S.Pd",
                    notes = "Membersihkan area taman sekolah sukarela",
                    timestamp = currentTime - 3600000 * 30
                )
            )
            pointTransactionDao.insertAll(sampleTransactions)
        }
    }
}
