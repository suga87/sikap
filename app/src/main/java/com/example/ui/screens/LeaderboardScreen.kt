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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import com.example.ui.theme.HighDensityMetricOrange
import com.example.ui.theme.HighDensityMetricOrangeText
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeaderboardScreen(viewModel: SikapViewModel) {
    val context = LocalContext.current
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val students by viewModel.filteredStudents.collectAsStateWithLifecycle()
    val allClasses by viewModel.allClasses.collectAsStateWithLifecycle()
    val selectedClass by viewModel.selectedClassFilter.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()

    val sortedStudents = students.sortedByDescending { it.currentPoints }
    val rank1 = sortedStudents.getOrNull(0)
    val rank2 = sortedStudents.getOrNull(1)
    val rank3 = sortedStudents.getOrNull(2)

    Scaffold(
        containerColor = HighDensityBg,
        topBar = {
            SikapTopAppBar(
                title = "Peringkat & Leaderboard",
                subtitle = "Keteladanan Karakter Siswa",
                userRole = currentUser?.role,
                onBack = {
                    if (currentUser?.role == UserRole.ADMIN) {
                        viewModel.navigateTo(NavigationScreen.ADMIN_DASHBOARD)
                    } else if (currentUser?.role == UserRole.GURU) {
                        viewModel.navigateTo(NavigationScreen.TEACHER_INPUT)
                    } else {
                        viewModel.navigateTo(NavigationScreen.STUDENT_PORTAL)
                    }
                },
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
            // Search & Class filter
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.searchQuery.value = it },
                    placeholder = { Text("Cari siswa di papan peringkat...") },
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
                        .testTag("leaderboard_search_input")
                )
            }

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
                            )
                        )
                    }
                }
            }

            // Top 3 Podium Visual (if at least 1 student)
            if (sortedStudents.isNotEmpty() && searchQuery.isBlank()) {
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
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    Icons.Default.EmojiEvents,
                                    contentDescription = null,
                                    tint = HighDensityPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "BINTANG KARAKTER TELADAN",
                                    color = HighDensityTextDark,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    letterSpacing = 0.5.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(16.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                // Rank 2
                                if (rank2 != null) {
                                    PodiumPillar(
                                        student = rank2,
                                        rank = 2,
                                        badgeColor = HighDensitySecondaryContainer,
                                        pillarHeight = 85,
                                        textColor = HighDensityDark,
                                        onDownloadPdf = { viewModel.downloadStudentPdf(context, rank2) }
                                    )
                                } else {
                                    Spacer(modifier = Modifier.width(80.dp))
                                }

                                // Rank 1 (Tallest)
                                if (rank1 != null) {
                                    PodiumPillar(
                                        student = rank1,
                                        rank = 1,
                                        badgeColor = HighDensityPrimaryContainer,
                                        pillarHeight = 115,
                                        textColor = HighDensityDark,
                                        onDownloadPdf = { viewModel.downloadStudentPdf(context, rank1) }
                                    )
                                }

                                // Rank 3
                                if (rank3 != null) {
                                    PodiumPillar(
                                        student = rank3,
                                        rank = 3,
                                        badgeColor = HighDensityMetricOrange,
                                        pillarHeight = 65,
                                        textColor = HighDensityMetricOrangeText,
                                        onDownloadPdf = { viewModel.downloadStudentPdf(context, rank3) }
                                    )
                                } else {
                                    Spacer(modifier = Modifier.width(80.dp))
                                }
                            }
                        }
                    }
                }
            }

            // Full Ranking Table Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Klasemen Lengkap Siswa (${sortedStudents.size})",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = HighDensityTextDark,
                            fontSize = 15.sp
                        )
                    )
                }
            }

            // All Ranked Items
            itemsIndexed(sortedStudents) { index, student ->
                val rank = index + 1
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.downloadStudentPdf(context, student) }
                        .testTag("leaderboard_item_rank_$rank"),
                    shape = RoundedCornerShape(20.dp),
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
                        // Rank Number Badge
                        Surface(
                            shape = CircleShape,
                            color = when (rank) {
                                1 -> HighDensityPrimaryContainer
                                2 -> HighDensitySecondaryContainer
                                3 -> HighDensityMetricOrange
                                else -> HighDensitySurfaceElevated
                            },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "$rank",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    color = when (rank) {
                                        1, 2 -> HighDensityDark
                                        3 -> HighDensityMetricOrangeText
                                        else -> HighDensityTextMuted
                                    }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        StudentAvatar(name = student.name, size = 40)

                        Spacer(modifier = Modifier.width(10.dp))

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
                                text = "Kelas ${student.className} • NISN: ${student.nisn}",
                                color = HighDensityTextMuted,
                                fontSize = 11.sp
                            )
                            Text(
                                text = student.characterLevel,
                                color = HighDensityDark,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 10.sp
                            )
                        }

                        PointChip(points = student.currentPoints)

                        IconButton(
                            onClick = { viewModel.downloadStudentPdf(context, student) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                Icons.Default.PictureAsPdf,
                                contentDescription = "Unduh Rapor PDF",
                                tint = HighDensityMetricRedText,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Composable
fun PodiumPillar(
    student: Student,
    rank: Int,
    badgeColor: Color,
    pillarHeight: Int,
    textColor: Color,
    onDownloadPdf: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(96.dp)
            .clickable { onDownloadPdf() }
    ) {
        Box(contentAlignment = Alignment.TopCenter) {
            StudentAvatar(name = student.name, size = if (rank == 1) 46 else 38)
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = student.name.split(" ").firstOrNull() ?: student.name,
            color = HighDensityTextDark,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Text(
            text = "${student.currentPoints} Poin",
            color = HighDensityDark,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 11.sp
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Pillar block
        Surface(
            shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp),
            color = badgeColor,
            modifier = Modifier
                .width(76.dp)
                .height(pillarHeight.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = when (rank) {
                            1 -> "🥇 1"
                            2 -> "🥈 2"
                            else -> "🥉 3"
                        },
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        color = textColor
                    )
                    Text(
                        text = "Kelas ${student.className}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = textColor.copy(alpha = 0.85f)
                    )
                }
            }
        }
    }
}

