package com.example.quizapp.data

data class Question(
    val id: Int,
    val text: String,
    val options: List<String>,
    val correctIndex: Int
)

data class QuizResult(
    val id: Long = System.currentTimeMillis(),
    val score: Int,
    val total: Int,
    val durationSeconds: Int,
    val dateLabel: String
)

val SampleQuestions = listOf(
    Question(1, "Bahasa apa yang biasa digunakan agar web menjadi interaktif?", listOf(
        "Python", "CSS", "JavaScript", "PHP"), 2),
    Question(2,"Apa fungsi dari CSS?", listOf(
        "Mengatur tampilan website","Menyimpan data di server","menjalankan perintah di terminal","mengelola database"
    ), 0),
    Question(3, "React adalah?", listOf(
        "Framework Css", "Database NoSql", "Library Javascript", "Framework Javascript"
    ),2),
    Question(4, "Apa kepanjangan UX dalam design?", listOf(
        "User Interface", "User Xenon", "User Xerox", "User Experience"
    ), 3),
    Question(5, "Apa tools yang sering digunakan untuk UI/UX design?", listOf(
        "Visual studio code", "Figma", "MySql","Unity"
    ),1),
    Question(6, "RAM singkatan dari?", listOf(
        "Read Access Memory", "Random Access Memory", "Rapid Access Module", "Read All Memory"),
        1),
    Question(7, "Apa kegunaan Git?", listOf(
        "Membuat animasi", "Versi kontrol kode", "membuat server","mengelola hosting"),
        1),
    Question(8, "Struktur data yang berbentuk LIFO adalah?",
        listOf("Queue", "Array", "Stack", "Linked List"), 2),
    Question(9, "Database yang bersifat NoSQL adalah?",
        listOf("MySQL", "MongoDB", "PostgreSQL", "Oracle"), 1),
    Question(10, "Sistem operasi berbasis open-source adalah?",
        listOf("Windows", "macOS", "Linux", "iOS"), 2)

)