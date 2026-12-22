package com.example.trackflow.ui

import java.time.format.DateTimeFormatter

// Date formats used across the app
val DateFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMM yyyy")
val DayDateFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE, d MMM yyyy")

fun plural(count: Int, word: String) = if (count == 1) "$count $word" else "$count ${word}s"
