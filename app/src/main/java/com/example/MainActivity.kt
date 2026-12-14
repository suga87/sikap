package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.UserRole
import com.example.ui.NavigationScreen
import com.example.ui.SikapViewModel
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AssessmentAuditScreen
import com.example.ui.screens.GoogleSheetSyncScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.RewardCatalogScreen
import com.example.ui.screens.StudentParentScreen
import com.example.ui.screens.StudentsManagementScreen
import com.example.ui.screens.TeacherInputScreen
import com.example.ui.theme.HighDensityBg
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = HighDensityBg) {
                    SikapApp()
                }
            }
        }
    }
}

@Composable
fun SikapApp(viewModel: SikapViewModel = viewModel()) {
    val context = LocalContext.current
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()

    // Handle Toast notifications
    LaunchedEffect(Unit) {
        viewModel.toastEvent.collect { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    // Back button handling
    BackHandler(enabled = currentScreen != NavigationScreen.LOGIN && currentScreen != NavigationScreen.ADMIN_DASHBOARD && currentScreen != NavigationScreen.TEACHER_INPUT && currentScreen != NavigationScreen.STUDENT_PORTAL) {
        when (currentUser?.role) {
            UserRole.ADMIN -> viewModel.navigateTo(NavigationScreen.ADMIN_DASHBOARD)
            UserRole.GURU -> viewModel.navigateTo(NavigationScreen.TEACHER_INPUT)
            UserRole.SISWA -> viewModel.navigateTo(NavigationScreen.STUDENT_PORTAL)
            null -> viewModel.navigateTo(NavigationScreen.LOGIN)
        }
    }

    AnimatedContent(
        targetState = currentScreen,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "screen_transition"
    ) { screen ->
        when (screen) {
            NavigationScreen.LOGIN -> LoginScreen(viewModel)
            NavigationScreen.ADMIN_DASHBOARD -> AdminDashboardScreen(viewModel)
            NavigationScreen.TEACHER_INPUT -> TeacherInputScreen(viewModel)
            NavigationScreen.STUDENT_PORTAL -> StudentParentScreen(viewModel)
            NavigationScreen.STUDENT_MANAGEMENT -> StudentsManagementScreen(viewModel)
            NavigationScreen.LEADERBOARD -> LeaderboardScreen(viewModel)
            NavigationScreen.ASSESSMENT_AUDIT -> AssessmentAuditScreen(viewModel)
            NavigationScreen.REWARD_CATALOG -> RewardCatalogScreen(viewModel)
            NavigationScreen.GOOGLE_SHEET_SYNC,
            NavigationScreen.BACKUP_RESTORE -> GoogleSheetSyncScreen(viewModel)
        }
    }
}

