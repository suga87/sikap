package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.Student
import com.example.data.model.UserRole
import com.example.ui.NavigationScreen
import com.example.ui.SikapViewModel
import com.example.ui.components.PointChip
import com.example.ui.components.SikapTopAppBar
import com.example.ui.components.StudentAvatar
import com.example.ui.theme.HighDensityBg
import com.example.ui.theme.HighDensityBorder
import com.example.ui.theme.HighDensityDark
import com.example.ui.theme.HighDensityMetricGreen
import com.example.ui.theme.HighDensityMetricGreenText
import com.example.ui.theme.HighDensityMetricRed
import com.example.ui.theme.HighDensityMetricRedText
import com.example.ui.theme.HighDensityPrimary
import com.example.ui.theme.HighDensityPrimaryContainer
import com.example.ui.theme.HighDensitySecondaryContainer
import com.example.ui.theme.HighDensitySurface
import com.example.ui.theme.HighDensitySurfaceElevated
import com.example.ui.theme.HighDensityTextDark
import com.example.ui.theme.HighDensityTextMuted
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate800
import com.example.util.CsvExcelUtil

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentsManagementScreen(viewModel: SikapViewModel) {
    val context = LocalContext.current
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val students by viewModel.filteredStudents.collectAsStateWithLifecycle()
    val allClasses by viewModel.allClasses.collectAsStateWithLifecycle()
    val selectedClass by viewModel.selectedClassFilter.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()

    var showAddStudentDialog by remember { mutableStateOf(false) }
    var editingStudent by remember { mutableStateOf<Student?>(null) }
    var studentToDelete by remember { mutableStateOf<Student?>(null) }
    var showBulkImportDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = HighDensityBg,
        topBar = {
            SikapTopAppBar(
                title = "Manajemen Data Murid",
                subtitle = "Impor Excel, PDF, & Pembuatan Akun NISN",
                userRole = UserRole.ADMIN,
                onBack = { viewModel.navigateTo(NavigationScreen.ADMIN_DASHBOARD) },
                onLogout = { viewModel.logout() }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingStudent = null
                    showAddStudentDialog = true
                },
                containerColor = HighDensityPrimary,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.testTag("fab_add_student")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Siswa")
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Action Buttons: Impor Excel & Unduh PDF Rekap
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { showBulkImportDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .testTag("btn_bulk_import_excel"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = HighDensityMetricGreen,
                            contentColor = HighDensityMetricGreenText
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.FileUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Impor Excel", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    Button(
                        onClick = { viewModel.downloadSchoolSummaryPdf(context) },
                        modifier = Modifier
                            .weight(1.2f)
                            .height(42.dp)
                            .testTag("btn_download_summary_pdf"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = HighDensityMetricRed,
                            contentColor = HighDensityMetricRedText
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Unduh PDF", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    Button(
                        onClick = { viewModel.exportStudentsCsv(context) },
                        modifier = Modifier
                            .weight(1.1f)
                            .height(42.dp)
                            .testTag("btn_export_csv"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = HighDensityPrimaryContainer,
                            contentColor = HighDensityDark
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.TableChart, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Ekspor CSV", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }

            // Search Bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.searchQuery.value = it },
                    placeholder = { Text("Cari berdasarkan nama murid atau NISN...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = HighDensityPrimary) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = HighDensityPrimary,
                        unfocusedBorderColor = HighDensityBorder,
                        focusedContainerColor = HighDensitySurfaceElevated,
                        unfocusedContainerColor = HighDensitySurfaceElevated,
                        focusedTextColor = HighDensityTextDark,
                        unfocusedTextColor = HighDensityTextDark,
                        focusedPlaceholderColor = HighDensityTextMuted,
                        unfocusedPlaceholderColor = HighDensityTextMuted
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("student_search_bar")
                )
            }

            // Class Filter Chips
            item {
                val classes = listOf("Semua") + allClasses
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(classes) { cls ->
                        val isSelected = (cls == "Semua" && selectedClass == null) || (cls == selectedClass)
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                viewModel.selectedClassFilter.value = if (cls == "Semua") null else cls
                            },
                            label = { Text(if (cls == "Semua") "Semua Kelas" else "Kelas $cls", fontSize = 12.sp) },
                            shape = RoundedCornerShape(14.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = HighDensityPrimaryContainer,
                                selectedLabelColor = HighDensityDark
                            ),
                            modifier = Modifier.testTag("filter_class_$cls")
                        )
                    }
                }
            }

            // Student Count Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Daftar Siswa (${students.size})",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = HighDensityTextDark
                        )
                    )
                    Text(
                        text = "Akun NISN Otomatis Aktif",
                        fontSize = 11.sp,
                        color = HighDensityMetricGreenText,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Student Cards
            if (students.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = HighDensitySurface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, HighDensityBorder)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Tidak ada data murid yang sesuai pencarian / filter.",
                                color = HighDensityTextMuted,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            } else {
                items(students) { student ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("student_card_${student.nisn}"),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = HighDensitySurface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, HighDensityBorder),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StudentAvatar(name = student.name, size = 42)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = student.name,
                                        fontWeight = FontWeight.Bold,
                                        color = HighDensityTextDark,
                                        fontSize = 14.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "NISN: ${student.nisn} • Kelas: ${student.className} (${student.gender})",
                                        color = HighDensityTextMuted,
                                        fontSize = 12.sp
                                    )
                                    if (student.parentPhone.isNotBlank()) {
                                        Text(
                                            text = "Wali: ${student.parentName} (${student.parentPhone})",
                                            color = HighDensityTextMuted,
                                            fontSize = 11.sp
                                        )
                                    }
                                }

                                PointChip(points = student.currentPoints)
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Badges & Actions Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = student.characterLevel,
                                    color = HighDensityDark,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp
                                )

                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    // Print PDF
                                    IconButton(
                                        onClick = { viewModel.downloadStudentPdf(context, student) },
                                        modifier = Modifier
                                            .size(32.dp)
                                            .testTag("btn_pdf_student_${student.nisn}")
                                    ) {
                                        Icon(
                                            Icons.Default.PictureAsPdf,
                                            contentDescription = "Cetak Rapor PDF",
                                            tint = HighDensityMetricRedText,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }

                                    // Edit
                                    IconButton(
                                        onClick = {
                                            editingStudent = student
                                            showAddStudentDialog = true
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Edit,
                                            contentDescription = "Edit Data Siswa",
                                            tint = HighDensityPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }

                                    // Delete
                                    IconButton(
                                        onClick = { studentToDelete = student },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Hapus Siswa",
                                            tint = Slate500,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(60.dp)) }
        }
    }

    // Add / Edit Student Dialog
    if (showAddStudentDialog) {
        AddEditStudentDialog(
            initialStudent = editingStudent,
            onDismiss = { showAddStudentDialog = false },
            onSave = { student ->
                viewModel.saveStudent(student)
                showAddStudentDialog = false
            }
        )
    }

    // Delete Confirmation Dialog
    if (studentToDelete != null) {
        AlertDialog(
            onDismissRequest = { studentToDelete = null },
            shape = RoundedCornerShape(24.dp),
            containerColor = HighDensitySurface,
            title = { Text("Hapus Siswa?", fontWeight = FontWeight.Bold, color = HighDensityTextDark) },
            text = { Text("Apakah Anda yakin ingin menghapus '${studentToDelete!!.name}' (NISN: ${studentToDelete!!.nisn}) beserta akun login orang tua?", color = HighDensityTextMuted) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteStudent(studentToDelete!!)
                        studentToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = HighDensityMetricRedText),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { studentToDelete = null }) {
                    Text("Batal", color = HighDensityTextMuted)
                }
            }
        )
    }

    // Bulk Import Excel/CSV Dialog
    if (showBulkImportDialog) {
        BulkImportExcelDialog(
            onDismiss = { showBulkImportDialog = false },
            onImport = { csvText ->
                viewModel.importBulkStudents(csvText)
                showBulkImportDialog = false
            }
        )
    }
}

@Composable
fun AddEditStudentDialog(
    initialStudent: Student?,
    onDismiss: () -> Unit,
    onSave: (Student) -> Unit
) {
    var nisn by remember { mutableStateOf(initialStudent?.nisn ?: "") }
    var name by remember { mutableStateOf(initialStudent?.name ?: "") }
    var className by remember { mutableStateOf(initialStudent?.className ?: "7A") }
    var gender by remember { mutableStateOf(initialStudent?.gender ?: "L") }
    var parentName by remember { mutableStateOf(initialStudent?.parentName ?: "") }
    var parentPhone by remember { mutableStateOf(initialStudent?.parentPhone ?: "") }

    val isEditing = initialStudent != null

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = HighDensityPrimary,
        unfocusedBorderColor = HighDensityBorder,
        focusedContainerColor = HighDensitySurfaceElevated,
        unfocusedContainerColor = HighDensitySurfaceElevated,
        focusedTextColor = HighDensityTextDark,
        unfocusedTextColor = HighDensityTextDark,
        focusedLabelColor = HighDensityPrimary,
        unfocusedLabelColor = HighDensityTextMuted
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        containerColor = HighDensitySurface,
        title = {
            Text(
                text = if (isEditing) "Edit Data Siswa" else "Tambah Siswa Baru",
                fontWeight = FontWeight.Bold,
                color = HighDensityTextDark
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Akun login siswa/wali murid akan otomatis dibuat dengan Username = NISN dan Password = NISN.",
                    fontSize = 11.sp,
                    color = HighDensityTextMuted,
                    lineHeight = 14.sp
                )

                OutlinedTextField(
                    value = nisn,
                    onValueChange = { nisn = it },
                    label = { Text("NISN (Wajib & Unik)") },
                    singleLine = true,
                    enabled = !isEditing,
                    shape = RoundedCornerShape(14.dp),
                    colors = textFieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Lengkap Siswa") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = textFieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = className,
                        onValueChange = { className = it },
                        label = { Text("Kelas (e.g. 7A)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = textFieldColors,
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = gender,
                        onValueChange = { gender = it.take(1).uppercase() },
                        label = { Text("L / P") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = textFieldColors,
                        modifier = Modifier.weight(0.6f)
                    )
                }

                OutlinedTextField(
                    value = parentName,
                    onValueChange = { parentName = it },
                    label = { Text("Nama Wali Murid") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = textFieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = parentPhone,
                    onValueChange = { parentPhone = it },
                    label = { Text("No. HP / WhatsApp Wali") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = textFieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (nisn.isNotBlank() && name.isNotBlank()) {
                        val s = (initialStudent ?: Student(
                            nisn = nisn.trim(),
                            name = name.trim(),
                            className = className.trim(),
                            gender = gender.trim()
                        )).copy(
                            nisn = nisn.trim(),
                            name = name.trim(),
                            className = className.trim(),
                            gender = gender.trim(),
                            parentName = parentName.trim(),
                            parentPhone = parentPhone.trim()
                        )
                        onSave(s)
                    }
                },
                enabled = nisn.isNotBlank() && name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = HighDensityPrimary, contentColor = HighDensityBg),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Simpan", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal", color = HighDensityTextMuted) }
        }
    )
}

@Composable
fun BulkImportExcelDialog(
    onDismiss: () -> Unit,
    onImport: (String) -> Unit
) {
    var rawText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        containerColor = HighDensitySurface,
        title = {
            Text("Impor Massal Data Murid (Excel / CSV)", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = HighDensityTextDark)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Tempel data teks dari Microsoft Excel / Google Sheets dengan format:\nNISN, Nama Siswa, Kelas, L/P, No HP Ortu, Nama Ortu",
                    fontSize = 11.sp,
                    color = HighDensityTextMuted,
                    lineHeight = 15.sp
                )

                OutlinedTextField(
                    value = rawText,
                    onValueChange = { rawText = it },
                    placeholder = { Text("Tempel baris data siswa di sini...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = HighDensityPrimary,
                        unfocusedBorderColor = HighDensityBorder,
                        focusedContainerColor = HighDensitySurfaceElevated,
                        unfocusedContainerColor = HighDensitySurfaceElevated,
                        focusedTextColor = HighDensityTextDark,
                        unfocusedTextColor = HighDensityTextDark,
                        focusedPlaceholderColor = HighDensityTextMuted,
                        unfocusedPlaceholderColor = HighDensityTextMuted
                    )
                )

                OutlinedButton(
                    onClick = {
                        rawText = CsvExcelUtil.getSampleCsvTemplate()
                    },
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, HighDensityBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Gunakan Contoh Data Excel (5 Siswa)", fontSize = 11.sp, color = HighDensityPrimary, fontWeight = FontWeight.SemiBold)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onImport(rawText) },
                enabled = rawText.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = HighDensityPrimary, contentColor = HighDensityBg),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Impor Sekarang", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal", color = HighDensityTextMuted) }
        }
    )
}

