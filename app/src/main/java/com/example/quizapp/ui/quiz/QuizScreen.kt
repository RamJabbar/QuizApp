package com.example.quizapp.ui.quiz

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.quizapp.data.QuizResult
import com.example.quizapp.ui.theme.Border
import com.example.quizapp.ui.theme.CardBg
import com.example.quizapp.ui.theme.Danger
import com.example.quizapp.ui.theme.DangerLight
import com.example.quizapp.ui.theme.Primary
import com.example.quizapp.ui.theme.PrimaryLight
import com.example.quizapp.ui.theme.Success
import com.example.quizapp.ui.theme.SuccessLight
import com.example.quizapp.ui.theme.Surface
import com.example.quizapp.ui.theme.TextPrimary
import com.example.quizapp.ui.theme.TextSecond
import com.example.quizapp.ui.theme.Warning


@Composable
fun QuizScreen(
    viewModel: QuizViewModel,
    onQuizDone: (QuizResult) -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    // Start quiz when screen appears
    LaunchedEffect(Unit) {
        viewModel.sendIntent(QuizIntent.StartQuiz)
    }

    // Collect effects
    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is QuizEffect.QuizDone -> onQuizDone(effect.result)
            }
        }
    }

    when (state.phase) {
        QuizPhase.FINISHED -> {
            state.finishedResult?.let { result ->
                ResultScreen(
                    result = result,
                    onRestart = { viewModel.sendIntent(QuizIntent.RestartQuiz) }
                )
            }
        }
        else -> {
            state.currentQuestion?.let { question ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Surface)
                        .padding(16.dp)
                ) {
                    // Header
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "Soal ${state.currentIndex + 1}/${state.questions.size}",
                            fontSize = 14.sp, color = TextSecond, fontWeight = FontWeight.Medium
                        )
                        Box(
                            Modifier.clip(RoundedCornerShape(20.dp))
                                .background(PrimaryLight)
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text("${state.score} poin", fontSize = 13.sp, color = Primary, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { state.progress },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                        color = Primary,
                        trackColor = Color(0xFFE8E6FF)
                    )
                    Spacer(Modifier.height(24.dp))

                    // Question
                    Card(
                        Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = CardBg),
                        elevation = CardDefaults.cardElevation(0.dp)
                    ) {
                        Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = question.text,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary,
                                textAlign = TextAlign.Center,
                                lineHeight = 26.sp
                            )
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    // Options
                    question.options.forEachIndexed { index, option ->
                        val answered = state.phase == QuizPhase.ANSWERED
                        val isSelected = state.selectedOption == index
                        val isCorrect = index == question.correctIndex

                        val bgColor = when {
                            !answered -> if (isSelected) PrimaryLight else CardBg
                            isCorrect -> SuccessLight
                            isSelected -> DangerLight
                            else -> CardBg
                        }
                        val borderColor = when {
                            !answered -> if (isSelected) Primary else Border
                            isCorrect -> Success
                            isSelected -> Danger
                            else -> Border
                        }
                        val textColor = when {
                            !answered -> if (isSelected) Primary else TextPrimary
                            isCorrect -> Success
                            isSelected -> Danger
                            else -> TextSecond
                        }
                        val trailingIcon = when {
                            !answered -> null
                            isCorrect -> Icons.Filled.CheckCircle to Success
                            isSelected -> Icons.Filled.Close to Danger
                            else -> null
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(bgColor)
                                .border(1.dp, borderColor, RoundedCornerShape(14.dp))
                                .clickable(enabled = !answered) {
                                    viewModel.sendIntent(QuizIntent.SelectOption(index))
                                }
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(option, fontSize = 15.sp, color = textColor, modifier = Modifier.weight(1f))
                            trailingIcon?.let { (icon, color) ->
                                Icon(icon, null, tint = color, modifier = Modifier.size(20.dp))
                            }
                        }
                    }

                    Spacer(Modifier.weight(1f))

                    // Next button
                    AnimatedVisibility(visible = state.phase == QuizPhase.ANSWERED) {
                        Button(
                            onClick = { viewModel.sendIntent(QuizIntent.NextQuestion) },
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Primary)
                        ) {
                            val isLast = state.currentIndex >= state.questions.size - 1
                            Text(
                                if (isLast) "Lihat Hasil" else "Soal Berikutnya",
                                fontSize = 16.sp, fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.width(8.dp))
                            Icon(Icons.Filled.ArrowForward, null, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultScreen(result: QuizResult, onRestart: () -> Unit) {
    val percentage = (result.score.toFloat() / (result.total * 10) * 100).toInt()
    val emoji = when {
        percentage >= 80 -> "Luar Biasa!"
        percentage >= 60 -> "Bagus!"
        percentage >= 40 -> "Lumayan!"
        else -> "Ayo Coba Lagi!"
    }
    val color = when {
        percentage >= 80 -> Success
        percentage >= 60 -> Warning
        else -> Danger
    }
    val mins = result.durationSeconds / 60
    val secs = result.durationSeconds % 60
    val durationLabel = if (mins > 0) "${mins}m ${secs}s" else "${secs}s"

    Column(
        modifier = Modifier.fillMaxSize().background(Surface).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            Modifier.size(120.dp).clip(RoundedCornerShape(60.dp)).background(color.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Text("$percentage%", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = color)
        }
        Spacer(Modifier.height(20.dp))
        Text(emoji, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        Spacer(Modifier.height(8.dp))
        Text("Kamu menjawab ${result.score / 10} dari ${result.total} soal dengan benar",
            fontSize = 15.sp, color = TextSecond, textAlign = TextAlign.Center)
        Spacer(Modifier.height(24.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ResultChip("Skor", "${result.score}", Primary)
            ResultChip("Durasi", durationLabel, Warning)
            ResultChip("Benar", "${result.score / 10}/${result.total}", Success)
        }

        Spacer(Modifier.height(36.dp))
        Button(
            onClick = onRestart,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Primary)
        ) {
            Icon(Icons.Filled.Refresh, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Main Lagi", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun ResultChip(label: String, value: String, color: Color) {
    Column(
        Modifier.clip(RoundedCornerShape(12.dp)).background(color.copy(alpha = 0.1f)).padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = color)
        Text(label, fontSize = 11.sp, color = TextSecond)
    }
}