package com.example.quizapp.ui.history

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.quizapp.data.QuizResult
import com.example.quizapp.ui.home.HistoryItemCard
import com.example.quizapp.ui.theme.CardBg
import com.example.quizapp.ui.theme.Danger
import com.example.quizapp.ui.theme.Primary
import com.example.quizapp.ui.theme.Success
import com.example.quizapp.ui.theme.Surface
import com.example.quizapp.ui.theme.TextPrimary
import com.example.quizapp.ui.theme.TextSecond
import com.example.quizapp.ui.theme.Warning

@Composable
fun HistoryScreen(viewModel: HistoryViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showConfirm by remember { mutableStateOf(false) }

    if (showConfirm) {
        AlertDialog(
            onDismissRequest = { showConfirm = false },
            title = { Text("Hapus Semua?") },
            text = { Text("Seluruh riwayat quiz akan dihapus permanen.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.sendIntent(HistoryIntent.ClearAll)
                    showConfirm = false
                }) { Text("Hapus", color = Danger) }
            },
            dismissButton = {
                TextButton(onClick = { showConfirm = false }) { Text("Batal") }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize().background(Surface)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Riwayat Quiz", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            if (state.results.isNotEmpty()) {
                IconButton(onClick = { showConfirm = true }) {
                    Icon(Icons.Filled.Delete, contentDescription = "Hapus semua", tint = Danger.copy(alpha = 0.7f))
                }
            }
        }

        when {
            state.isLoading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Primary)
                }
            }
            state.results.isEmpty() -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Filled.List, null, tint = TextSecond.copy(alpha = 0.3f), modifier = Modifier.size(64.dp))
                        Spacer(Modifier.height(12.dp))
                        Text("Belum ada riwayat quiz", fontSize = 16.sp, color = TextSecond)
                        Spacer(Modifier.height(4.dp))
                        Text("Yuk mulai quiz pertamamu!", fontSize = 13.sp, color = TextSecond.copy(alpha = 0.6f))
                    }
                }
            }
            else -> {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        SummaryBar(results = state.results)
                        Spacer(Modifier.height(6.dp))
                    }
                    items(state.results, key = { it.id }) { result ->
                        HistoryItemCard(
                            result = result,
                            onDelete = { id -> viewModel.sendIntent(HistoryIntent.DeleteResult(id)) }
                        )
                    }
                    item { Spacer(Modifier.height(8.dp)) }
                }
            }
        }
    }
}

@Composable
private fun SummaryBar(results: List<QuizResult>) {
    val best = results.maxOfOrNull { it.score } ?: 0
    val avg  = results.sumOf { it.score } / results.size
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        SummaryChip(Modifier.weight(1f), "Total",     "${results.size} quiz", Primary)
        SummaryChip(Modifier.weight(1f), "Terbaik",   "$best poin",           Success)
        SummaryChip(Modifier.weight(1f), "Rata-rata", "$avg poin",            Warning)
    }
}

@Composable
private fun SummaryChip(modifier: Modifier, label: String, value: String, color: Color) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, fontSize = 11.sp, color = TextSecond)
            Spacer(Modifier.height(2.dp))
            Text(value, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary, textAlign = TextAlign.Center)
        }
    }
}