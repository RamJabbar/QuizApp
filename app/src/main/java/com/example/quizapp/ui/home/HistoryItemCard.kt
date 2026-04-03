package com.example.quizapp.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.quizapp.data.QuizResult
import com.example.quizapp.ui.theme.CardBg
import com.example.quizapp.ui.theme.Danger
import com.example.quizapp.ui.theme.Success
import com.example.quizapp.ui.theme.TextPrimary
import com.example.quizapp.ui.theme.TextSecond
import com.example.quizapp.ui.theme.Warning

@Composable
fun HistoryItemCard(result: QuizResult, onDelete: ((Long) -> Unit)?) {
    val percentage = (result.score.toFloat() / (result.total * 10) * 100).toInt()
    val color = when {
        percentage >= 80 -> Success
        percentage >= 60 -> Warning
        else -> Danger
    }
    val mins = result.durationSeconds / 60
    val secs = result.durationSeconds % 60
    val durationLabel = if (mins > 0) "${mins}m ${secs}s" else "${secs}s"

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(
            Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                Modifier.size(52.dp).clip(RoundedCornerShape(14.dp)).background(color.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Text("$percentage%", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = color)
            }
            Column(Modifier.weight(1f)) {
                Text(
                    "Skor ${result.score} / ${result.total * 10}",
                    fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary
                )
                Spacer(Modifier.height(2.dp))
                Text(result.dateLabel, fontSize = 12.sp, color = TextSecond)
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MiniChip("${result.score / 10}/${result.total} benar", color)
                    MiniChip(durationLabel, Color(0xFF06B6D4))
                }
            }
            if (onDelete != null) {
                IconButton(onClick = { onDelete(result.id) }, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Filled.Delete, null, tint = Danger.copy(alpha = 0.6f), modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun MiniChip(label: String, color: Color) {
    Box(
        Modifier.clip(RoundedCornerShape(20.dp)).background(color.copy(alpha = 0.1f)).padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(label, fontSize = 11.sp, color = color, fontWeight = FontWeight.Medium)
    }
}