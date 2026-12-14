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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Loyalty
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.model.RewardItem
import com.example.data.model.Student
import com.example.data.model.UserRole
import com.example.ui.NavigationScreen
import com.example.ui.SikapViewModel
import com.example.ui.components.SikapTopAppBar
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
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate800
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun RewardCatalogScreen(viewModel: SikapViewModel) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val rewards by viewModel.allRewards.collectAsStateWithLifecycle()
    val redemptions by viewModel.allRedemptions.collectAsStateWithLifecycle()
    val allStudents by viewModel.allStudents.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableIntStateOf(0) } // 0: Katalog, 1: Riwayat Penukaran
    var showAddDialog by remember { mutableStateOf(false) }
    var editingReward by remember { mutableStateOf<RewardItem?>(null) }
    var rewardToRedeem by remember { mutableStateOf<RewardItem?>(null) }

    val isAdmin = currentUser?.role == UserRole.ADMIN

    Scaffold(
        containerColor = HighDensityBg,
        topBar = {
            SikapTopAppBar(
                title = "Katalog Hadiah SIKAP",
                subtitle = "Apresiasi Karakter Positif Siswa",
                userRole = currentUser?.role,
                onBack = {
                    if (isAdmin) {
                        viewModel.navigateTo(NavigationScreen.ADMIN_DASHBOARD)
                    } else if (currentUser?.role == UserRole.GURU) {
                        viewModel.navigateTo(NavigationScreen.TEACHER_INPUT)
                    } else {
                        viewModel.navigateTo(NavigationScreen.STUDENT_PORTAL)
                    }
                },
                onLogout = { viewModel.logout() }
            )
        },
        floatingActionButton = {
            if (isAdmin && selectedTab == 0) {
                FloatingActionButton(
                    onClick = {
                        editingReward = null
                        showAddDialog = true
                    },
                    containerColor = HighDensityPrimary,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.testTag("fab_add_reward")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah Hadiah")
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = HighDensitySurface,
                contentColor = HighDensityPrimary,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = HighDensityPrimary,
                        height = 3.dp
                    )
                }
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = {
                        Text(
                            "Katalog Hadiah (${rewards.size})",
                            fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Medium,
                            color = if (selectedTab == 0) HighDensityPrimary else HighDensityTextMuted
                        )
                    }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = {
                        Text(
                            "Riwayat Klaim (${redemptions.size})",
                            fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Medium,
                            color = if (selectedTab == 1) HighDensityPrimary else HighDensityTextMuted
                        )
                    }
                )
            }

            if (selectedTab == 0) {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(rewards) { reward ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reward_item_${reward.id}"),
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
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(HighDensityPrimaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Default.CardGiftcard,
                                            contentDescription = null,
                                            tint = HighDensityDark,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = reward.title,
                                            fontWeight = FontWeight.Bold,
                                            color = HighDensityTextDark,
                                            fontSize = 15.sp
                                        )
                                        Text(
                                            text = reward.description,
                                            color = HighDensityTextMuted,
                                            fontSize = 12.sp,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = HighDensitySecondaryContainer
                                    ) {
                                        Text(
                                            text = "${reward.pointsCost} Poin Karakter",
                                            fontWeight = FontWeight.ExtraBold,
                                            color = HighDensityDark,
                                            fontSize = 12.sp,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }

                                    Text(
                                        text = "Stok: ${reward.stock} unit",
                                        color = if (reward.stock > 0) HighDensityMetricGreenText else HighDensityMetricRedText,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )

                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        if (isAdmin) {
                                            IconButton(
                                                onClick = {
                                                    editingReward = reward
                                                    showAddDialog = true
                                                },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(
                                                    Icons.Default.Edit,
                                                    contentDescription = "Edit Hadiah",
                                                    tint = HighDensityPrimary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }

                                            IconButton(
                                                onClick = { viewModel.deleteReward(reward) },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(
                                                    Icons.Default.Delete,
                                                    contentDescription = "Hapus Hadiah",
                                                    tint = Slate500,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }

                                        Button(
                                            onClick = { rewardToRedeem = reward },
                                            enabled = reward.stock > 0,
                                            colors = ButtonDefaults.buttonColors(containerColor = HighDensityPrimary),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text("Tukarkan", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(48.dp)) }
                }
            } else {
                // Redemptions list
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (redemptions.isEmpty()) {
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
                                        text = "Belum ada penukaran hadiah yang dilakukan.",
                                        color = HighDensityTextMuted,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                    } else {
                        items(redemptions) { red ->
                            val dateStr = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("id", "ID"))
                                .format(Date(red.timestamp))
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
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(HighDensityMetricGreen),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Loyalty, contentDescription = null, tint = HighDensityMetricGreenText, modifier = Modifier.size(20.dp))
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${red.studentName} (NISN: ${red.studentNisn})",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = HighDensityTextDark
                                        )
                                        Text(
                                            text = "Menukar: ${red.rewardTitle}",
                                            fontSize = 12.sp,
                                            color = HighDensityDark,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = "Waktu: $dateStr • Status: ${red.status}",
                                            fontSize = 10.sp,
                                            color = HighDensityTextMuted
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = HighDensitySecondaryContainer
                                    ) {
                                        Text(
                                            text = "-${red.pointsCost} Poin",
                                            fontWeight = FontWeight.Bold,
                                            color = HighDensityDark,
                                            fontSize = 11.sp,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    item { Spacer(modifier = Modifier.height(24.dp)) }
                }
            }
        }
    }

    // Add / Edit Reward Dialog
    if (showAddDialog) {
        AddEditRewardDialog(
            initialReward = editingReward,
            onDismiss = { showAddDialog = false },
            onSave = { r ->
                viewModel.saveReward(r)
                showAddDialog = false
            }
        )
    }

    // Redeem Dialog: select student to redeem for
    if (rewardToRedeem != null) {
        RedeemRewardDialog(
            reward = rewardToRedeem!!,
            students = allStudents,
            currentUser = currentUser,
            onDismiss = { rewardToRedeem = null },
            onRedeem = { nisn ->
                viewModel.redeemReward(nisn, rewardToRedeem!!)
                rewardToRedeem = null
            }
        )
    }
}

@Composable
fun AddEditRewardDialog(
    initialReward: RewardItem?,
    onDismiss: () -> Unit,
    onSave: (RewardItem) -> Unit
) {
    var title by remember { mutableStateOf(initialReward?.title ?: "") }
    var description by remember { mutableStateOf(initialReward?.description ?: "") }
    var costStr by remember { mutableStateOf((initialReward?.pointsCost ?: 50).toString()) }
    var stockStr by remember { mutableStateOf((initialReward?.stock ?: 20).toString()) }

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
                if (initialReward == null) "Tambah Hadiah Baru" else "Edit Hadiah",
                fontWeight = FontWeight.Bold,
                color = HighDensityTextDark
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Nama Hadiah") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = textFieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Deskripsi") },
                    shape = RoundedCornerShape(14.dp),
                    colors = textFieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = costStr,
                        onValueChange = { costStr = it },
                        label = { Text("Poin Dibutuhkan") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = textFieldColors,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = stockStr,
                        onValueChange = { stockStr = it },
                        label = { Text("Jumlah Stok") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = textFieldColors,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cost = costStr.toIntOrNull() ?: 50
                    val stock = stockStr.toIntOrNull() ?: 10
                    val r = (initialReward ?: RewardItem(title = title, pointsCost = cost)).copy(
                        title = title.trim(),
                        description = description.trim(),
                        pointsCost = cost,
                        stock = stock
                    )
                    onSave(r)
                },
                enabled = title.isNotBlank(),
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
fun RedeemRewardDialog(
    reward: RewardItem,
    students: List<Student>,
    currentUser: com.example.data.model.UserAccount?,
    onDismiss: () -> Unit,
    onRedeem: (String) -> Unit
) {
    // If student user logged in, default to self
    val defaultStudent = if (currentUser?.role == UserRole.SISWA) {
        students.find { it.nisn == currentUser.studentNisn }
    } else null

    var selectedStudent by remember { mutableStateOf(defaultStudent) }
    var searchStudent by remember { mutableStateOf("") }

    val eligibleStudents = if (currentUser?.role == UserRole.SISWA && defaultStudent != null) {
        listOf(defaultStudent)
    } else {
        students.filter {
            it.name.contains(searchStudent, ignoreCase = true) ||
            it.nisn.contains(searchStudent, ignoreCase = true)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        containerColor = HighDensitySurface,
        title = {
            Text("Konfirmasi Penukaran Hadiah", fontWeight = FontWeight.Bold, color = HighDensityTextDark)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Hadiah: ${reward.title}\nBiaya: ${reward.pointsCost} Poin",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = HighDensityTextDark
                )

                if (selectedStudent != null) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = HighDensitySurfaceElevated),
                        border = androidx.compose.foundation.BorderStroke(1.dp, HighDensityBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StudentAvatar(name = selectedStudent!!.name, size = 36)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = selectedStudent!!.name,
                                    fontWeight = FontWeight.Bold,
                                    color = HighDensityTextDark,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "Sisa Poin: ${selectedStudent!!.currentPoints} Poin",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (selectedStudent!!.currentPoints >= reward.pointsCost) HighDensityMetricGreenText else HighDensityMetricRedText
                                )
                            }
                            if (currentUser?.role != UserRole.SISWA) {
                                TextButton(onClick = { selectedStudent = null }) {
                                    Text("Ganti", fontSize = 11.sp, color = HighDensityPrimary)
                                }
                            }
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = searchStudent,
                        onValueChange = { searchStudent = it },
                        placeholder = { Text("Cari siswa yang menukarkan...") },
                        singleLine = true,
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
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    LazyColumn(
                        modifier = Modifier.height(140.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(eligibleStudents.take(5)) { s ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedStudent = s },
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = HighDensitySurfaceElevated),
                                border = androidx.compose.foundation.BorderStroke(1.dp, HighDensityBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${s.name} (${s.className})",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = HighDensityTextDark,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "${s.currentPoints} Pts",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (s.currentPoints >= reward.pointsCost) HighDensityMetricGreenText else HighDensityMetricRedText
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            val canRedeem = selectedStudent != null && selectedStudent!!.currentPoints >= reward.pointsCost
            Button(
                onClick = {
                    if (selectedStudent != null) {
                        onRedeem(selectedStudent!!.nisn)
                    }
                },
                enabled = canRedeem,
                colors = ButtonDefaults.buttonColors(containerColor = HighDensityPrimary, contentColor = HighDensityBg),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Tukarkan Sekarang", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal", color = HighDensityTextMuted) }
        }
    )
}

