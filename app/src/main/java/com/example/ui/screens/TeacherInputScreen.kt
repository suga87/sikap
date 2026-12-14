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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.PointRule
import com.example.data.model.RuleType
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
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate800
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherInputScreen(viewModel: SikapViewModel) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val allStudents by viewModel.allStudents.collectAsStateWithLifecycle()
    val allRules by viewModel.allRules.collectAsStateWithLifecycle()
    val transactions by viewModel.allTransactions.collectAsStateWithLifecycle()

    var studentSearchQuery by remember { mutableStateOf("") }
    var selectedStudent by remember { mutableStateOf<Student?>(null) }
    var selectedRule by remember { mutableStateOf<PointRule?>(null) }
    var ruleCategoryFilter by remember { mutableStateOf("Semua") }
    var ruleTypeFilter by remember { mutableStateOf<RuleType?>(null) }
    var customNotes by remember { mutableStateOf("") }

    val filteredRules = allRules.filter { r ->
        val matchesType = ruleTypeFilter == null || r.type == ruleTypeFilter
        val matchesCat = ruleCategoryFilter == "Semua" || r.category.equals(ruleCategoryFilter, ignoreCase = true)
        matchesType && matchesCat
    }

    val studentSearchResults = if (studentSearchQuery.isBlank()) {
        allStudents.take(5)
    } else {
        allStudents.filter {
            it.name.contains(studentSearchQuery, ignoreCase = true) ||
            it.nisn.contains(studentSearchQuery, ignoreCase = true) ||
            it.className.contains(studentSearchQuery, ignoreCase = true)
        }
    }

    val isTeacher = currentUser?.role == UserRole.GURU
    val teacherTxs = transactions.filter { it.recordedBy == (currentUser?.fullName ?: "") }.take(10)

    Scaffold(
        containerColor = HighDensityBg,
        topBar = {
            SikapTopAppBar(
                title = "Input Poin Karakter",
                subtitle = if (isTeacher) "Portal Guru Penilai" else "Pencatatan Poin Otomatis",
                userRole = currentUser?.role ?: UserRole.GURU,
                onBack = if (!isTeacher) { { viewModel.navigateTo(NavigationScreen.ADMIN_DASHBOARD) } } else null,
                onLogout = { viewModel.logout() },
                onSyncClick = if (!isTeacher) { { viewModel.navigateTo(NavigationScreen.GOOGLE_SHEET_SYNC) } } else null
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Notice for teacher role
            if (isTeacher) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = HighDensitySurface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, HighDensityBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(HighDensityPrimaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Person, contentDescription = null, tint = HighDensityDark)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = currentUser?.fullName ?: "Guru Penilai",
                                    fontWeight = FontWeight.Bold,
                                    color = HighDensityTextDark,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "Akun Guru: Akses resmi input poin prestasi & disiplin siswa.",
                                    color = HighDensityTextMuted,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }

            // Step 1: Select Student
            item {
                Text(
                    text = "1. Pilih Siswa Penerima Poin",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = HighDensityTextDark,
                        fontSize = 15.sp
                    )
                )
            }

            item {
                OutlinedTextField(
                    value = studentSearchQuery,
                    onValueChange = { studentSearchQuery = it },
                    placeholder = { Text("Cari nama siswa, kelas, atau NISN...") },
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
                        .testTag("teacher_search_student_input")
                )
            }

            // Display selected student card OR quick selection chips
            if (selectedStudent != null) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = HighDensityPrimaryContainer.copy(alpha = 0.45f)),
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, HighDensityPrimary)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StudentAvatar(name = selectedStudent!!.name, size = 42)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = selectedStudent!!.name,
                                        fontWeight = FontWeight.Bold,
                                        color = HighDensityTextDark,
                                        fontSize = 14.sp
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        Icons.Default.CheckCircle,
                                        contentDescription = "Terpilih",
                                        tint = HighDensityPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Text(
                                    text = "Kelas ${selectedStudent!!.className} • NISN: ${selectedStudent!!.nisn}",
                                    color = HighDensityTextMuted,
                                    fontSize = 12.sp
                                )
                                Text(
                                    text = "Poin Saat Ini: ${selectedStudent!!.currentPoints} Poin",
                                    color = HighDensityDark,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp
                                )
                            }
                            Button(
                                onClick = { selectedStudent = null },
                                colors = ButtonDefaults.buttonColors(containerColor = HighDensitySurfaceElevated, contentColor = HighDensityTextDark),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 1.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Ganti", color = HighDensityTextDark, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                // List of matching students
                items(studentSearchResults) { s ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedStudent = s
                                studentSearchQuery = ""
                            }
                            .testTag("student_select_item_${s.nisn}"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = HighDensitySurface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, HighDensityBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StudentAvatar(name = s.name, size = 36)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = s.name,
                                    fontWeight = FontWeight.Bold,
                                    color = HighDensityTextDark,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "Kelas ${s.className} • NISN: ${s.nisn}",
                                    color = HighDensityTextMuted,
                                    fontSize = 11.sp
                                )
                            }
                            PointChip(points = s.currentPoints)
                        }
                    }
                }
            }

            // Step 2: Select Character Point Preset
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "2. Pilih Aktivitas / Pelanggaran Karakter (Otomatis)",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = HighDensityTextDark,
                        fontSize = 15.sp
                    )
                )
            }

            // Type Filter: Positif vs Pelanggaran
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = ruleTypeFilter == null,
                        onClick = { ruleTypeFilter = null },
                        label = { Text("Semua Poin", fontSize = 12.sp) },
                        shape = RoundedCornerShape(14.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = HighDensityPrimaryContainer,
                            selectedLabelColor = HighDensityDark
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = ruleTypeFilter == RuleType.POSITIVE,
                        onClick = { ruleTypeFilter = RuleType.POSITIVE },
                        label = { Text("Prestasi (+)", fontSize = 12.sp) },
                        leadingIcon = {
                            Icon(Icons.Default.ThumbUp, contentDescription = null, tint = HighDensityMetricGreenText, modifier = Modifier.size(14.dp))
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = HighDensityMetricGreen,
                            selectedLabelColor = HighDensityMetricGreenText
                        ),
                        modifier = Modifier.weight(1.2f)
                    )
                    FilterChip(
                        selected = ruleTypeFilter == RuleType.VIOLATION,
                        onClick = { ruleTypeFilter = RuleType.VIOLATION },
                        label = { Text("Pelanggaran (-)", fontSize = 12.sp) },
                        leadingIcon = {
                            Icon(Icons.Default.ThumbDown, contentDescription = null, tint = HighDensityMetricRedText, modifier = Modifier.size(14.dp))
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = HighDensityMetricRed,
                            selectedLabelColor = HighDensityMetricRedText
                        ),
                        modifier = Modifier.weight(1.3f)
                    )
                }
            }

            // Presets Cards
            items(filteredRules) { rule ->
                val isSelected = selectedRule?.id == rule.id
                val isPos = rule.type == RuleType.POSITIVE
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedRule = rule }
                        .testTag("rule_select_item_${rule.code}"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) {
                            if (isPos) HighDensityMetricGreen.copy(alpha = 0.6f) else HighDensityMetricRed.copy(alpha = 0.6f)
                        } else HighDensitySurface
                    ),
                    border = if (isSelected) {
                        androidx.compose.foundation.BorderStroke(1.5.dp, if (isPos) HighDensityMetricGreenText else HighDensityMetricRedText)
                    } else androidx.compose.foundation.BorderStroke(1.dp, HighDensityBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(if (isPos) HighDensityMetricGreen else HighDensityMetricRed),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isPos) Icons.Default.Star else Icons.Default.Warning,
                                contentDescription = null,
                                tint = if (isPos) HighDensityMetricGreenText else HighDensityMetricRedText,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = rule.title,
                                fontWeight = FontWeight.Bold,
                                color = HighDensityTextDark,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "${rule.category} • ${rule.description}",
                                color = HighDensityTextMuted,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        PointChip(points = rule.points)
                    }
                }
            }

            // Step 3: Optional Notes & Submit
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "3. Catatan Tambahan (Opsional)",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = HighDensityTextDark,
                        fontSize = 15.sp
                    )
                )
            }

            item {
                OutlinedTextField(
                    value = customNotes,
                    onValueChange = { customNotes = it },
                    placeholder = { Text("Contoh: Di laci meja ruang kelas, saat jam istirahat kedua...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("teacher_notes_input"),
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
                    minLines = 2
                )
            }

            item {
                val canSubmit = selectedStudent != null && selectedRule != null
                Button(
                    onClick = {
                        if (canSubmit) {
                            viewModel.recordPoint(
                                studentNisn = selectedStudent!!.nisn,
                                ruleTitle = selectedRule!!.title,
                                category = selectedRule!!.category,
                                points = selectedRule!!.points,
                                notes = customNotes
                            )
                            selectedStudent = null
                            selectedRule = null
                            customNotes = ""
                        }
                    },
                    enabled = canSubmit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("btn_submit_character_point"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selectedRule?.type == RuleType.VIOLATION) HighDensityMetricRedText else HighDensityPrimary
                    )
                ) {
                    val label = when {
                        !canSubmit -> "Pilih Siswa & Aktivitas Karakter"
                        selectedRule?.type == RuleType.POSITIVE -> "Simpan Poin Prestasi (+${selectedRule!!.points} Poin)"
                        else -> "Simpan Catatan Disiplin (${selectedRule!!.points} Poin)"
                    }
                    Text(
                        text = label,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }

            // Recent Logs inputted by this teacher
            if (teacherTxs.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Riwayat Penilaian Karakter Anda",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = HighDensityTextDark,
                            fontSize = 15.sp
                        )
                    )
                }

                items(teacherTxs) { tx ->
                    val dateStr = SimpleDateFormat("dd/MM HH:mm", Locale("id", "ID")).format(Date(tx.timestamp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = HighDensitySurface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, HighDensityBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${tx.studentName} (${tx.className})",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = HighDensityTextDark
                                )
                                Text(
                                    text = "${tx.ruleTitle} • $dateStr",
                                    fontSize = 11.sp,
                                    color = HighDensityTextMuted
                                )
                            }
                            PointChip(points = tx.points)
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

