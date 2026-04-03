package com.example.quizapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.quizapp.data.room.QuizDatabase
import com.example.quizapp.data.room.QuizRepository
import com.example.quizapp.ui.history.HistoryScreen
import com.example.quizapp.ui.history.HistoryViewModel
import com.example.quizapp.ui.home.HomeScreen
import com.example.quizapp.ui.home.HomeViewModel
import com.example.quizapp.ui.quiz.QuizScreen
import com.example.quizapp.ui.quiz.QuizViewModel
import com.example.quizapp.ui.theme.NavBarBg
import com.example.quizapp.ui.theme.Primary
import com.example.quizapp.ui.theme.PrimaryLight
import com.example.quizapp.ui.theme.Surface
import com.example.quizapp.ui.theme.TextSecond

// ── Nav Tabs ──────────────────────────────────────────────────────────────────

sealed class Tab(val label: String, val icon: ImageVector) {
    object Home    : Tab("Home", Icons.Filled.Home)
    object Quiz    : Tab("Mulai Quiz", Icons.Filled.PlayArrow)
    object History : Tab("History", Icons.Filled.List)
}

private val tabs = listOf(Tab.Home, Tab.Quiz, Tab.History)

// ── Activity ──────────────────────────────────────────────────────────────────

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                QuizApp()
            }
        }
    }
}

// ── Root Composable ───────────────────────────────────────────────────────────

@Composable
fun QuizApp() {
    val context = LocalContext.current
    var currentTab by remember { mutableStateOf<Tab>(Tab.Home) }

    // Buat Repository sekali, shared ke semua ViewModel
    val repository = remember {
        QuizRepository(QuizDatabase.getInstance(context).quizResultDao())
    }

    // Inject Repository via Factory ke masing-masing ViewModel
    val homeVm:    HomeViewModel    = viewModel(factory = HomeViewModel.Factory(repository))
    val quizVm:    QuizViewModel    = viewModel(factory = QuizViewModel.Factory(repository))
    val historyVm: HistoryViewModel = viewModel(factory = HistoryViewModel.Factory(repository))

    Scaffold(
        containerColor = Surface,
        bottomBar = {
            NavigationBar(containerColor = NavBarBg, tonalElevation = 0.dp) {
                tabs.forEach { tab ->
                    val selected = currentTab == tab
                    NavigationBarItem(
                        selected = selected,
                        onClick  = { currentTab = tab },
                        icon     = { Icon(tab.icon, contentDescription = tab.label) },
                        label    = {
                            Text(tab.label, fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor   = Primary,
                            selectedTextColor   = Primary,
                            indicatorColor      = PrimaryLight,
                            unselectedIconColor = TextSecond,
                            unselectedTextColor = TextSecond
                        )
                    )
                }
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding)) {
            when (currentTab) {
                Tab.Home -> HomeScreen(
                    viewModel   = homeVm,
                    onStartQuiz = { currentTab = Tab.Quiz }
                )
                Tab.Quiz -> QuizScreen(
                    viewModel  = quizVm,
                    onQuizDone = { currentTab = Tab.History }  // history sudah auto-update dari Room
                )
                Tab.History -> HistoryScreen(viewModel = historyVm)
            }
        }
    }
}