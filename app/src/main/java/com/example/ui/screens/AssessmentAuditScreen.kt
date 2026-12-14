package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.UserRole
import com.example.ui.NavigationScreen
import com.example.ui.SikapViewModel
import com.example.ui.components.PointChip
import com.example.ui.components.SikapTopAppBar
import com.example.ui.components.StatCard
import com.example.ui.theme.HighDensityBg
import com.example.ui.theme.HighDensityBorder
import com.example.ui.theme.HighDensityDark
import com.example.ui.theme.HighDensityMetricGreen
import com.example.ui.theme.HighDensityMetricGreenText
import com.example.ui.theme.HighDensityMetricOrange
import com.example.ui.theme.HighDensityMetricOrangeText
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssessmentAuditScreen(viewModel: SikapViewModel) {
    val context = LocalContext.current
    val transactions by viewModel.allTransactions.collectAsStateWithLifecycle()
    val students by viewModel.allStudents.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }

    val filteredTransactions = transactions.filter {
        searchQuery.isBlank() ||
        it.studentName.contains(searchQuery, ignoreCase = true) ||
        it.recordedBy.contains(searchQuery, ignoreCase = true) ||
        it.ruleTitle.contains(searchQuery, ignoreCase = true) ||
        it.className.contains(searchQuery, ignoreCase = true)
    }

    // Evaluator analytics: group by teacher name
    val teacherStats = transactions.groupBy { it.recordedBy }
        .mapValues { (_, txs) -> txs.size }
        .toList()
        .sortedByDescending { it.second }

    // Category breakdown
    val categoryStats = transactions.groupBy { it.category }
        .mapValues { (_, txs) -> txs.size }
        .toList()
        .sortedByDescending { it.second }

    val totalCount = transactions.size
    val positiveCount = transactions.count { it.points > 0 }
    val violationCount = transactions.count { it.points < 0 }

    Scaffold(
        containerColor = HighDensityBg,
        topBar = {
            SikapTopAppBar(
                title = "Dasbor Pantau Penilaian",
                subtitle = "Monitoring Aktivitas Guru & Siswa Keseluruhan",
                userRole = UserRole.ADMIN,
                onBack = { viewModel.navigateTo(NavigationScreen.ADMIN_DASHBOARD) },
                onLogout = { viewModel.logout() }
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
            // Overview stats
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatCard(
                            title = "Total Penilaian",
                            value = "$totalCount",
                            icon = Icons.AutoMirrored.Filled.Assignment,
                            color = HighDensityPrimary,
                            modifier = Modifier.weight(1f),
                            subtitle = "Tercatat di sistem"
                        )
                        StatCard(
                            title = "Poin Positif",
                            value = "$positiveCount",
                            icon = Icons.AutoMirrored.Filled.TrendingUp,
                            color = HighDensityMetricGreenText,
                            modifier = Modifier.weight(1f),
                            subtitle = "Apresiasi karakter"
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatCard(
                            title = "Pelanggaran",
                            value = "$violationCount",
                            icon = Icons.Default.Warning,
                            color = HighDensityMetricRedText,
                            modifier = Modifier.weight(1f),
                            subtitle = "Catatan kedisiplinan"
                        )
                        StatCard(
                            title = "Guru Aktif",
                            value = "${teacherStats.size}",
                            icon = Icons.Default.Group,
                            color = HighDensityMetricOrangeText,
                            modifier = Modifier.weight(1f),
                            subtitle = "Pencatat penilaian"
                        )
                    }
                }
            }

            // Export CSV button
            item {
                Button(
                    onClick = { viewModel.exportTransactionsCsv(context) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .testTag("btn_export_audit_csv"),
                    colors = ButtonDefaults.buttonColors(containerColor = HighDensityPrimary, contentColor = HighDensityBg),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.TableChart, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Ekspor Riwayat Lengkap ke CSV / Excel", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }

            // Guru Activity Section
            item {
                Text(
                    text = "Aktivitas Guru Penilai",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = HighDensityTextDark,
                        fontSize = 15.sp
                    )
                )
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = HighDensitySurface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, HighDensityBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        teacherStats.forEach { (teacher, count) ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = teacher,
                                    fontWeight = FontWeight.Medium,
                                    color = HighDensityTextDark,
                                    fontSize = 13.sp
                                )
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = HighDensityPrimaryContainer
                                ) {
                                    Text(
                                        text = "$count entri penilaian",
                                        fontWeight = FontWeight.Bold,
                                        color = HighDensityDark,
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Category Breakdown Section
            item {
                Text(
                    text = "Distribusi Kategori Penilaian",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = HighDensityTextDark,
                        fontSize = 15.sp
                    )
                )
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = HighDensitySurface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, HighDensityBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        categoryStats.forEach { (cat, count) ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = cat,
                                    fontWeight = FontWeight.Medium,
                                    color = HighDensityTextDark,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "$count kejadian",
                                    color = HighDensityTextMuted,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }

            // Real-Time Activity Feed
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Audit Trail Penilaian Real-Time",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = HighDensityTextDark,
                            fontSize = 15.sp
                        )
                    )
                    Text(
                        text = "${filteredTransactions.size} Transaksi",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = HighDensityTextMuted
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Filter berdasarkan guru, siswa, kelas, judul...") },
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
                        .testTag("audit_search_input")
                )
            }

            items(filteredTransactions) { tx ->
                val dateStr = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale("id", "ID"))
                    .format(Date(tx.timestamp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = HighDensitySurface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, HighDensityBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${tx.studentName} (${tx.className})",
                                fontWeight = FontWeight.Bold,
                                color = HighDensityTextDark,
                                fontSize = 14.sp
                            )
                            PointChip(points = tx.points)
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = tx.ruleTitle,
                            color = HighDensityDark,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(
                            text = "Kategori: ${tx.category} • Penilai: ${tx.recordedBy}",
                            color = HighDensityTextMuted,
                            fontSize = 11.sp
                        )

                        if (tx.notes.isNotBlank()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Catatan: \"${tx.notes}\"",
                                color = HighDensityTextDark,
                                fontSize = 11.sp,
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = dateStr,
                            color = HighDensityTextMuted,
                            fontSize = 10.sp
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

