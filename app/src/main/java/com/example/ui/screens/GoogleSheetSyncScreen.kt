package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.UserRole
import com.example.ui.NavigationScreen
import com.example.ui.SikapViewModel
import com.example.ui.components.SikapTopAppBar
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
fun GoogleSheetSyncScreen(viewModel: SikapViewModel) {
    val context = LocalContext.current
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val syncResult by viewModel.syncResult.collectAsStateWithLifecycle()
    val isSyncing by viewModel.isSyncing.collectAsStateWithLifecycle()

    val sheetConfig = viewModel.sheetConfigManager

    var webAppUrl by remember { mutableStateOf(sheetConfig.webAppUrl) }
    var sheetId by remember { mutableStateOf(sheetConfig.sheetId) }
    var autoSync by remember { mutableStateOf(sheetConfig.autoSyncEnabled) }

    var showBackupDialog by remember { mutableStateOf(false) }
    var backupJsonText by remember { mutableStateOf("") }
    var showRestoreDialog by remember { mutableStateOf(false) }
    var restoreJsonInput by remember { mutableStateOf("") }

    Scaffold(
        containerColor = HighDensityBg,
        topBar = {
            SikapTopAppBar(
                title = "Database Google Sheet & Backup",
                subtitle = "Sinkronisasi Real-Time & Cadangan Data",
                userRole = UserRole.ADMIN,
                onBack = { viewModel.navigateTo(NavigationScreen.ADMIN_DASHBOARD) },
                onLogout = { viewModel.logout() },
                isSyncing = isSyncing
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
            // Status Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = HighDensitySurface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, HighDensityBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Status Google Sheet",
                                    color = HighDensityTextMuted,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = if (autoSync) "Real-Time Otomatis Aktif" else "Manual Sync Mode",
                                    color = HighDensityTextDark,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (autoSync) HighDensityMetricGreen else HighDensityMetricOrange
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(if (autoSync) HighDensityMetricGreenText else HighDensityMetricOrangeText)
                                    )
                                    Text(
                                        text = if (autoSync) "ONLINE" else "MANUAL",
                                        color = if (autoSync) HighDensityMetricGreenText else HighDensityMetricOrangeText,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        val lastSync = sheetConfig.lastSyncTimestamp
                        val lastSyncStr = if (lastSync > 0) {
                            SimpleDateFormat("dd MMMM yyyy, HH:mm:ss", Locale("id", "ID")).format(Date(lastSync))
                        } else {
                            "Belum pernah sinkronisasi"
                        }

                        Text(
                            text = "Terakhir Sinkron: $lastSyncStr",
                            color = HighDensityTextMuted,
                            fontSize = 12.sp
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = { viewModel.syncWithGoogleSheet() },
                            enabled = !isSyncing,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("btn_trigger_sync_now"),
                            colors = ButtonDefaults.buttonColors(containerColor = HighDensityPrimary, contentColor = HighDensityBg),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            if (isSyncing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = HighDensityBg,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Menyinkronkan ke Google Sheet...", color = HighDensityBg, fontWeight = FontWeight.Bold)
                            } else {
                                Icon(Icons.Default.CloudUpload, contentDescription = null, tint = HighDensityBg)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Sinkronkan Sekarang ke Google Sheet", color = HighDensityBg, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }

            // Sync Result message
            if (syncResult != null) {
                item {
                    val isSuccess = syncResult!!.success
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSuccess) HighDensityMetricGreen else HighDensityMetricRed
                        ),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isSuccess) HighDensityMetricGreenText.copy(alpha = 0.2f) else HighDensityMetricRedText.copy(alpha = 0.2f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isSuccess) Icons.Default.CloudDone else Icons.Default.Error,
                                contentDescription = null,
                                tint = if (isSuccess) HighDensityMetricGreenText else HighDensityMetricRedText,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (isSuccess) "Sinkronisasi Berhasil!" else "Sinkronisasi Perlu Konfigurasi",
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSuccess) HighDensityMetricGreenText else HighDensityMetricRedText,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = syncResult!!.message,
                                    color = HighDensityTextDark,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }

            // Settings & Configuration
            item {
                Text(
                    text = "Pengaturan Google Sheets API (Apps Script)",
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
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Pencatatan Otomatis Real-Time",
                                    fontWeight = FontWeight.Bold,
                                    color = HighDensityTextDark,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "Setiap guru menginput poin karakter, data langsung otomatis didorong ke Google Sheet",
                                    color = HighDensityTextMuted,
                                    fontSize = 11.sp
                                )
                            }
                            Switch(
                                checked = autoSync,
                                onCheckedChange = {
                                    autoSync = it
                                    viewModel.updateGoogleSheetConfig(webAppUrl, sheetId, autoSync)
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = HighDensityBg,
                                    checkedTrackColor = HighDensityPrimary
                                )
                            )
                        }

                        OutlinedTextField(
                            value = webAppUrl,
                            onValueChange = { webAppUrl = it },
                            label = { Text("Google Apps Script Web App URL") },
                            placeholder = { Text("https://script.google.com/macros/s/.../exec") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = HighDensityPrimary,
                                unfocusedBorderColor = HighDensityBorder,
                                focusedContainerColor = HighDensitySurfaceElevated,
                                unfocusedContainerColor = HighDensitySurfaceElevated,
                                focusedTextColor = HighDensityTextDark,
                                unfocusedTextColor = HighDensityTextDark,
                                focusedLabelColor = HighDensityPrimary,
                                unfocusedLabelColor = HighDensityTextMuted,
                                focusedPlaceholderColor = HighDensityTextMuted,
                                unfocusedPlaceholderColor = HighDensityTextMuted
                            )
                        )

                        OutlinedTextField(
                            value = sheetId,
                            onValueChange = { sheetId = it },
                            label = { Text("Google Spreadsheet ID (Opsional)") },
                            placeholder = { Text("1BxiMVs0XRA5nFMdKvBdBZjgmUUqptlbs74OgvE2upms") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = HighDensityPrimary,
                                unfocusedBorderColor = HighDensityBorder,
                                focusedContainerColor = HighDensitySurfaceElevated,
                                unfocusedContainerColor = HighDensitySurfaceElevated,
                                focusedTextColor = HighDensityTextDark,
                                unfocusedTextColor = HighDensityTextDark,
                                focusedLabelColor = HighDensityPrimary,
                                unfocusedLabelColor = HighDensityTextMuted,
                                focusedPlaceholderColor = HighDensityTextMuted,
                                unfocusedPlaceholderColor = HighDensityTextMuted
                            )
                        )

                        Button(
                            onClick = {
                                viewModel.updateGoogleSheetConfig(webAppUrl, sheetId, autoSync)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = HighDensityPrimary, contentColor = HighDensityBg),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Simpan Pengaturan Google Sheet", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Copy Apps Script Template Box
            item {
                Text(
                    text = "Panduan & Kode Google Apps Script",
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
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Cara Menghubungkan Google Sheet:",
                            fontWeight = FontWeight.Bold,
                            color = HighDensityTextDark,
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "1. Buka Google Spreadsheet baru di browser.\n2. Klik menu 'Extensions' -> 'Apps Script'.\n3. Tempel kode di bawah dan simpan.\n4. Klik 'Deploy' -> 'New deployment' -> Pilih 'Web app'.\n5. Set 'Who has access' = 'Anyone' dan klik 'Deploy'.\n6. Salin Web App URL dan tempelkan pada kolom URL di atas.",
                            color = HighDensityTextMuted,
                            fontSize = 11.sp,
                            lineHeight = 16.sp
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedButton(
                            onClick = {
                                val script = sheetConfig.getSampleAppsScriptCode()
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText("Apps Script SIKAP", script))
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = HighDensityPrimary),
                            border = androidx.compose.foundation.BorderStroke(1.dp, HighDensityPrimary)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Salin Kode Google Apps Script (1-Klik)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Backup & Restore Section
            item {
                Text(
                    text = "Cadangkan & Pulihkan Data (Backup / Restore)",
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
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Simpan seluruh rekaman murid, nilai karakter, dan riwayat transaksi dalam format JSON aman, atau pulihkan data dari file cadangan sebelumnya.",
                            color = HighDensityTextMuted,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    viewModel.exportBackup { json ->
                                        backupJsonText = json
                                        showBackupDialog = true
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = HighDensityPrimary),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Cadangkan", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }

                            Button(
                                onClick = {
                                    restoreJsonInput = ""
                                    showRestoreDialog = true
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = HighDensityMetricOrangeText),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Pulihkan", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(30.dp)) }
        }
    }

    // Backup View/Copy Dialog
    if (showBackupDialog) {
        AlertDialog(
            onDismissRequest = { showBackupDialog = false },
            shape = RoundedCornerShape(24.dp),
            containerColor = HighDensitySurface,
            title = { Text("Cadangan Data SIKAP (JSON)", fontWeight = FontWeight.Bold, color = HighDensityTextDark) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Data telah berhasil dikonversi ke JSON. Anda dapat menyalin teks ini untuk disimpan secara aman:",
                        fontSize = 12.sp,
                        color = HighDensityTextMuted
                    )
                    OutlinedTextField(
                        value = backupJsonText,
                        onValueChange = {},
                        readOnly = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = HighDensityPrimary,
                            unfocusedBorderColor = HighDensityBorder,
                            focusedContainerColor = HighDensitySurfaceElevated,
                            unfocusedContainerColor = HighDensitySurfaceElevated,
                            focusedTextColor = HighDensityTextDark,
                            unfocusedTextColor = HighDensityTextDark
                        ),
                        textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace, fontSize = 10.sp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("Backup SIKAP", backupJsonText))
                        showBackupDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = HighDensityPrimary, contentColor = HighDensityBg),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Salin ke Clipboard", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showBackupDialog = false }) { Text("Tutup", color = HighDensityTextMuted) }
            }
        )
    }

    // Restore Dialog
    if (showRestoreDialog) {
        AlertDialog(
            onDismissRequest = { showRestoreDialog = false },
            shape = RoundedCornerShape(24.dp),
            containerColor = HighDensitySurface,
            title = { Text("Pulihkan Data Cadangan", fontWeight = FontWeight.Bold, color = HighDensityTextDark) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Tempel teks JSON cadangan data SIKAP yang pernah Anda unduh sebelumnya:",
                        fontSize = 12.sp,
                        color = HighDensityTextMuted
                    )
                    OutlinedTextField(
                        value = restoreJsonInput,
                        onValueChange = { restoreJsonInput = it },
                        placeholder = { Text("Tempel JSON di sini...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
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
                        textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace, fontSize = 10.sp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.restoreBackup(restoreJsonInput)
                        showRestoreDialog = false
                    },
                    enabled = restoreJsonInput.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = HighDensityMetricOrangeText, contentColor = HighDensityBg),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Pulihkan Sekarang", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRestoreDialog = false }) { Text("Batal", color = HighDensityTextMuted) }
            }
        )
    }
}

