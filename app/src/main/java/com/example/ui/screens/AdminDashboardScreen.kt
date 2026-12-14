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
import androidx.compose.material.icons.filled.AddModerator
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Loyalty
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.TrendingUp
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.ui.components.HighDensityMetricCard
import com.example.ui.components.HighDensityPill
import com.example.ui.components.PointChip
import com.example.ui.components.SikapTopAppBar
import com.example.ui.components.StudentAvatar
import com.example.ui.theme.HighDensityBg
import com.example.ui.theme.HighDensityBorder
import com.example.ui.theme.HighDensityDark
import com.example.ui.theme.HighDensityMetricBlue
import com.example.ui.theme.HighDensityMetricBlueText
import com.example.ui.theme.HighDensityMetricGreen
import com.example.ui.theme.HighDensityMetricGreenText
import com.example.ui.theme.HighDensityMetricPink
import com.example.ui.theme.HighDensityMetricPinkText
import com.example.ui.theme.HighDensityPrimary
import com.example.ui.theme.HighDensitySecondaryContainer
import com.example.ui.theme.HighDensitySurface
import com.example.ui.theme.HighDensityTextDark
import com.example.ui.theme.HighDensityTextMuted
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate800
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AdminDashboardScreen(viewModel: SikapViewModel) {
    val context = LocalContext.current
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val students by viewModel.allStudents.collectAsStateWithLifecycle()
    val transactions by viewModel.allTransactions.collectAsStateWithLifecycle()
    val isSyncing by viewModel.isSyncing.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableIntStateOf(0) } // 0: Overview, 1: Monitoring, 2: Database

    val totalStudents = students.size
    val totalPositive = students.sumOf { it.positivePoints }
    val totalViolations = students.sumOf { it.violationPoints }
    val avgPoints = if (totalStudents > 0) students.sumOf { it.currentPoints } / totalStudents else 0
    val topStudent = students.maxByOrNull { it.currentPoints }

    Scaffold(
        containerColor = HighDensityBg,
        topBar = {
            SikapTopAppBar(
                title = "SIKAP",
                subtitle = "Sistem Karakter Poin",
                userRole = UserRole.ADMIN,
                onLogout = { viewModel.logout() },
                onSyncClick = { viewModel.navigateTo(NavigationScreen.GOOGLE_SHEET_SYNC) },
                isSyncing = isSyncing,
                headerTabs = {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        item {
                            HighDensityPill(
                                text = "Overview",
                                isSelected = selectedTab == 0,
                                onClick = { selectedTab = 0 }
                            )
                        }
                        item {
                            HighDensityPill(
                                text = "Monitoring",
                                isSelected = selectedTab == 1,
                                onClick = {
                                    selectedTab = 1
                                    viewModel.navigateTo(NavigationScreen.ASSESSMENT_AUDIT)
                                }
                            )
                        }
                        item {
                            HighDensityPill(
                                text = "Database",
                                isSelected = selectedTab == 2,
                                onClick = {
                                    selectedTab = 2
                                    viewModel.navigateTo(NavigationScreen.GOOGLE_SHEET_SYNC)
                                }
                            )
                        }
                    }
                }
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
            // High Density Metric Grid (2x2)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HighDensityMetricCard(
                        title = "Total Siswa",
                        value = "$totalStudents",
                        subtitle = "+${students.count { it.currentPoints > 0 }} Aktif Berpoin",
                        containerColor = HighDensityMetricBlue,
                        contentColor = HighDensityMetricBlueText,
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.Group
                    )

                    HighDensityMetricCard(
                        title = "Rata-rata Poin",
                        value = "$avgPoints",
                        subtitle = "Target Kelulusan 75",
                        containerColor = HighDensityMetricPink,
                        contentColor = HighDensityMetricPinkText,
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.EmojiEvents
                    )
                }
            }

            // Top Student Rank Highlight Banner (High Density Violet Card)
            if (topStudent != null) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.navigateTo(NavigationScreen.LEADERBOARD) },
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = HighDensitySecondaryContainer),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(Color.White),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = "🏆", fontSize = 20.sp)
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column {
                                    Text(
                                        text = "PERINGKAT SEKOLAH",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = HighDensityDark.copy(alpha = 0.7f),
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.5.sp,
                                            fontSize = 10.sp
                                        )
                                    )
                                    Text(
                                        text = "${topStudent.name} • ${topStudent.currentPoints} Pts",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = HighDensityDark,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color.White),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "#1",
                                    color = HighDensityDark,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }

            // Real-time Activity Card (matching section styling)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = HighDensitySurface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, HighDensityBorder, RoundedCornerShape(24.dp))
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Aktivitas Real-time",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = HighDensityTextDark,
                                    fontSize = 14.sp
                                )
                            )

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = HighDensityMetricGreen
                            ) {
                                Text(
                                    text = "CONNECTED",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = HighDensityMetricGreenText,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 10.sp,
                                        letterSpacing = 0.5.sp
                                    ),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        val recentTxs = transactions.take(4)
                        if (recentTxs.isEmpty()) {
                            Text(
                                text = "Belum ada riwayat aktivitas penilaian.",
                                color = Slate500,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(vertical = 12.dp)
                            )
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                recentTxs.forEach { tx ->
                                    val timeAgoStr = SimpleDateFormat("HH:mm", Locale.getDefault())
                                        .format(Date(tx.timestamp))

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(Slate50)
                                            .padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        StudentAvatar(name = tx.studentName, size = 38)

                                        Spacer(modifier = Modifier.width(10.dp))

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = tx.studentName,
                                                fontWeight = FontWeight.Bold,
                                                color = HighDensityTextDark,
                                                fontSize = 12.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${tx.ruleTitle} • ${if (tx.points > 0) "+${tx.points}" else "${tx.points}"} Poin",
                                                color = Slate500,
                                                fontSize = 10.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(8.dp))

                                        Text(
                                            text = timeAgoStr,
                                            color = Slate400,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { viewModel.navigateTo(NavigationScreen.ASSESSMENT_AUDIT) },
                            color = Slate50,
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, Slate200.copy(alpha = 0.8f), RoundedCornerShape(14.dp))
                                    .padding(vertical = 9.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "LIHAT SEMUA LOG",
                                    color = Slate500,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                )
                            }
                        }
                    }
                }
            }

            // Primary Feature Actions Grid (Menu SIKAP)
            item {
                Text(
                    text = "Menu & Fitur SIKAP",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = HighDensityTextDark,
                        fontSize = 14.sp
                    )
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DashboardActionTile(
                            title = "Data Murid",
                            subtitle = "Impor Excel & Ekspor PDF",
                            icon = Icons.Default.Group,
                            accentColor = HighDensityPrimary,
                            modifier = Modifier.weight(1f),
                            testTag = "btn_nav_students",
                            onClick = { viewModel.navigateTo(NavigationScreen.STUDENT_MANAGEMENT) }
                        )

                        DashboardActionTile(
                            title = "Input Poin",
                            subtitle = "Pencatatan Otomatis",
                            icon = Icons.Default.AddModerator,
                            accentColor = HighDensityMetricGreenText,
                            modifier = Modifier.weight(1f),
                            testTag = "btn_nav_input_points",
                            onClick = { viewModel.navigateTo(NavigationScreen.TEACHER_INPUT) }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DashboardActionTile(
                            title = "Peringkat",
                            subtitle = "Leaderboard Siswa",
                            icon = Icons.Default.EmojiEvents,
                            accentColor = Color(0xFFD97706),
                            modifier = Modifier.weight(1f),
                            testTag = "btn_nav_leaderboard",
                            onClick = { viewModel.navigateTo(NavigationScreen.LEADERBOARD) }
                        )

                        DashboardActionTile(
                            title = "Dasbor Pantau",
                            subtitle = "Audit Penilaian Guru",
                            icon = Icons.Default.Analytics,
                            accentColor = Color(0xFF7C3AED),
                            modifier = Modifier.weight(1f),
                            testTag = "btn_nav_audit",
                            onClick = { viewModel.navigateTo(NavigationScreen.ASSESSMENT_AUDIT) }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DashboardActionTile(
                            title = "Katalog Hadiah",
                            subtitle = "Reward & Klaim Poin",
                            icon = Icons.Default.Loyalty,
                            accentColor = Color(0xFFE11D48),
                            modifier = Modifier.weight(1f),
                            testTag = "btn_nav_rewards",
                            onClick = { viewModel.navigateTo(NavigationScreen.REWARD_CATALOG) }
                        )

                        DashboardActionTile(
                            title = "Google Sheets",
                            subtitle = "Sync & Backup JSON",
                            icon = Icons.Default.CloudSync,
                            accentColor = Color(0xFF0D9488),
                            modifier = Modifier.weight(1f),
                            testTag = "btn_nav_sync",
                            onClick = { viewModel.navigateTo(NavigationScreen.GOOGLE_SHEET_SYNC) }
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Composable
fun DashboardActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    Card(
        modifier = modifier
            .clickable { onClick() }
            .testTag(testTag),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = HighDensitySurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, HighDensityBorder, RoundedCornerShape(20.dp))
                .padding(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accentColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = HighDensityTextDark,
                    fontSize = 13.sp
                )
            )

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = Slate500,
                    fontSize = 10.sp,
                    lineHeight = 13.sp
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

