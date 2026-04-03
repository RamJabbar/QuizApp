package com.example.quizapp.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.quizapp.ui.theme.CardBg
import com.example.quizapp.ui.theme.Primary
import com.example.quizapp.ui.theme.PrimaryLight
import com.example.quizapp.ui.theme.Success
import com.example.quizapp.ui.theme.Surface
import com.example.quizapp.ui.theme.TextPrimary
import com.example.quizapp.ui.theme.TextSecond
import com.example.quizapp.ui.theme.Warning

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onStartQuiz: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                HomeEffect.NavigateToQuiz -> onStartQuiz()
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Surface),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { HeroBanner(onStart = { viewModel.sendIntent(HomeIntent.StartQuiz) }) }
        item { StatsSection(state) }
        item { InfoSection() }
        if (state.lastResult != null) {
            item { LastResultSection(state.lastResult!!) }
        }
    }
}

@Composable
private fun HeroBanner(onStart: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
            .background(Primary).padding(24.dp)
    ) {
        Column {
            Text("Halo, Quizzer!", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
            Spacer(Modifier.height(4.dp))
            Text("Siap uji\npengetahuanmu?", color = Color.White, fontSize = 26.sp,
                fontWeight = FontWeight.Bold, lineHeight = 32.sp)
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = onStart,
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Primary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Filled.PlayArrow, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Mulai Quiz", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun StatsSection(state: HomeState) {
    Column {
        Text("Statistik Kamu", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard(Modifier.weight(1f), "Total Quiz", "${state.totalQuiz}", Icons.Filled.List, Primary)
            StatCard(Modifier.weight(1f), "Terbaik", "${state.bestScore}", Icons.Filled.Star, Warning)
            StatCard(Modifier.weight(1f), "Rata-rata", "${state.avgScore}", Icons.Filled.CheckCircle, Success)
        }
    }
}

@Composable
private fun StatCard(modifier: Modifier, label: String, value: String, icon: ImageVector, color: Color) {
    Card(modifier = modifier, shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(0.dp)) {
        Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(36.dp).clip(CircleShape).background(color.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = color, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.height(8.dp))
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Text(label, fontSize = 11.sp, color = TextSecond, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun InfoSection() {
    Column {
        Text("Info Quiz", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
        Spacer(Modifier.height(10.dp))
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardBg),
            elevation = CardDefaults.cardElevation(0.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                InfoRow(Icons.Filled.List, "10 pertanyaan pilihan ganda", Primary)
                InfoRow(Icons.Filled.Star, "Tiap jawaban benar = 10 poin", Warning)
                InfoRow(Icons.Filled.CheckCircle, "Skor maksimal = 100 poin", Success)
                InfoRow(Icons.Filled.Refresh, "Bisa diulang kapan saja", Color(0xFF06B6D4))
            }
        }
    }
}

@Composable
private fun InfoRow(icon: ImageVector, text: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(icon, null, tint = color, modifier = Modifier.size(18.dp))
        Text(text, fontSize = 13.sp, color = TextSecond)
    }
}

@Composable
private fun LastResultSection(result: com.example.quizapp.data.QuizResult) {
    Column {
        Text("Quiz Terakhir", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
        Spacer(Modifier.height(10.dp))
        HistoryItemCard(result = result, onDelete = null)
    }
}