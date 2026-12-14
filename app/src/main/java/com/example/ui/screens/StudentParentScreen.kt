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
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Loyalty
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.UserRole
import com.example.ui.SikapViewModel
import com.example.ui.components.PointChip
import com.example.ui.components.SikapTopAppBar
import com.example.ui.components.StatCard
import com.example.ui.components.StudentAvatar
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

@Composable
fun StudentParentScreen(viewModel: SikapViewModel) {
    val context = LocalContext.current
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val allStudents by viewModel.allStudents.collectAsStateWithLifecycle()
    val allTransactions by viewModel.allTransactions.collectAsStateWithLifecycle()
    val allRewards by viewModel.allRewards.collectAsStateWithLifecycle()

    val studentNisn = currentUser?.studentNisn ?: currentUser?.username ?: ""
    val student = allStudents.find { it.nisn == studentNisn }
    val transactions = allTransactions.filter { it.studentNisn == studentNisn }

    Scaffold(
        containerColor = HighDensityBg,
        topBar = {
            SikapTopAppBar(
                title = "Portal Siswa & Wali Murid",
                subtitle = "Transparansi Karakter & Poin SIKAP",
                userRole = UserRole.SISWA,
                onLogout = { viewModel.logout() }
            )
        }
    ) { paddingValues ->
        if (student == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Data siswa dengan NISN $studentNisn tidak ditemukan.\nSilakan hubungi admin sekolah.",
                    textAlign = TextAlign.Center,
                    color = HighDensityTextMuted
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Main Character Points Showcase
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = HighDensitySurface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, HighDensityBorder),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StudentAvatar(name = student.name, size = 52)
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = student.name,
                                        fontWeight = FontWeight.Bold,
                                        color = HighDensityTextDark,
                                        fontSize = 16.sp
                                    )
                                    Text(
                                        text = "NISN: ${student.nisn} • Kelas: ${student.className}",
                                        color = HighDensityTextMuted,
                                        fontSize = 12.sp
                                    )
                                    if (student.parentName.isNotBlank()) {
                                        Text(
                                            text = "Wali: ${student.parentName}",
                                            color = HighDensityTextMuted,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Score Container
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = HighDensitySurfaceElevated,
                                border = androidx.compose.foundation.BorderStroke(1.dp, HighDensityBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "TOTAL POIN KARAKTER SAAT INI",
                                        color = HighDensityTextMuted,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${student.currentPoints}",
                                        color = HighDensityDark,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 42.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = HighDensityPrimaryContainer
                                    ) {
                                        Text(
                                            text = student.characterLevel,
                                            color = HighDensityDark,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 12.sp,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Download Student PDF Report
                            Button(
                                onClick = { viewModel.downloadStudentPdf(context, student) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .testTag("btn_student_download_pdf"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = HighDensityPrimaryContainer,
                                    contentColor = HighDensityDark
                                ),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PictureAsPdf,
                                    contentDescription = null,
                                    tint = HighDensityDark,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Unduh Rapor Karakter Siswa (PDF)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }

                // Points Breakdown
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatCard(
                            title = "Poin Positif",
                            value = "+${student.positivePoints}",
                            icon = Icons.AutoMirrored.Filled.TrendingUp,
                            color = HighDensityMetricGreenText,
                            modifier = Modifier.weight(1f),
                            subtitle = "Prestasi & Akhlak"
                        )
                        StatCard(
                            title = "Pelanggaran",
                            value = "-${student.violationPoints}",
                            icon = Icons.Default.Warning,
                            color = HighDensityMetricRedText,
                            modifier = Modifier.weight(1f),
                            subtitle = "Disiplin"
                        )
                    }
                }

                // Reward Catalog for Student
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🎁 Katalog Hadiah & Apresiasi",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = HighDensityTextDark,
                                fontSize = 15.sp
                            )
                        )
                        Text(
                            text = "Tukar Poin",
                            color = HighDensityPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }

                items(allRewards.take(3)) { reward ->
                    val canAfford = student.currentPoints >= reward.pointsCost
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = HighDensitySurface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, HighDensityBorder),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(HighDensityPrimaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Loyalty,
                                    contentDescription = null,
                                    tint = HighDensityDark,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = reward.title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = HighDensityTextDark
                                )
                                Text(
                                    text = "Biaya: ${reward.pointsCost} Poin • Sisa: ${reward.stock}",
                                    fontSize = 11.sp,
                                    color = HighDensityTextMuted
                                )
                            }
                            Button(
                                onClick = { viewModel.redeemReward(student.nisn, reward) },
                                enabled = canAfford && reward.stock > 0,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (canAfford) HighDensityPrimary else HighDensitySecondaryContainer,
                                    contentColor = if (canAfford) HighDensityBg else HighDensityTextMuted
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = if (canAfford) "Tukar" else "Kurang",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // History of points timeline
                item {
                    Text(
                        text = "📋 Catatan Riwayat Penilaian Guru (${transactions.size})",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = HighDensityTextDark,
                            fontSize = 15.sp
                        )
                    )
                }

                if (transactions.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = HighDensitySurface),
                            border = androidx.compose.foundation.BorderStroke(1.dp, HighDensityBorder)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Belum ada catatan penilaian karakter dari guru untuk siswa ini.",
                                    color = HighDensityTextMuted,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                } else {
                    items(transactions) { tx ->
                        val dateStr = SimpleDateFormat("EEEE, dd MMMM yyyy - HH:mm", Locale("id", "ID"))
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
                                        text = tx.ruleTitle,
                                        fontWeight = FontWeight.Bold,
                                        color = HighDensityTextDark,
                                        fontSize = 14.sp,
                                        modifier = Modifier.weight(1f)
                                    )
                                    PointChip(points = tx.points)
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                Text(
                                    text = "Kategori: ${tx.category}",
                                    color = HighDensityTextMuted,
                                    fontSize = 11.sp
                                )

                                if (tx.notes.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Catatan: \"${tx.notes}\"",
                                        color = HighDensityTextDark,
                                        fontSize = 12.sp,
                                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                                    )
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    text = "Dinilai oleh: ${tx.recordedBy} • $dateStr",
                                    color = HighDensityTextMuted,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(24.dp)) }
            }
        }
    }
}

