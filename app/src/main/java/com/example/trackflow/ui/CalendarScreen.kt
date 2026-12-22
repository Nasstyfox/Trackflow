package com.example.trackflow.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.trackflow.data.PeriodEntry
import com.example.trackflow.data.Prediction
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    viewModel: PeriodViewModel,
    symptomDates: Set<LocalDate>,
    moodDates: Set<LocalDate>,
    noteDates: Set<LocalDate>,
    onDayClick: (LocalDate) -> Unit
) {
    val periods by viewModel.allPeriods.collectAsState()
    val prediction by viewModel.prediction.collectAsState()
    val currentMonth by viewModel.currentMonth.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Calendar") },
                actions = {
                    IconButton(onClick = { viewModel.setCurrentMonth(currentMonth.minusMonths(1)) }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous Month")
                    }
                    Text(
                        text = currentMonth.format(DateTimeFormatter.ofPattern("MMM yyyy")),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                    IconButton(onClick = { viewModel.setCurrentMonth(currentMonth.plusMonths(1)) }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next Month")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth()) {
                val daysOfWeek = listOf("Su", "Mo", "Tu", "We", "Th", "Fr", "Sa")
                daysOfWeek.forEach { day ->
                    Text(
                        text = day,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.Gray
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))

            CalendarGrid(
                yearMonth = currentMonth,
                periods = periods,
                prediction = prediction,
                symptomDates = symptomDates,
                moodDates = moodDates,
                noteDates = noteDates,
                onDayClick = onDayClick
            )

            Spacer(modifier = Modifier.height(24.dp))
            TodayLegendItem()
            Spacer(modifier = Modifier.height(8.dp))
            LegendItem(color = Color(0xFFFF69B4), label = "Recorded Period")
            Spacer(modifier = Modifier.height(8.dp))
            LegendItem(color = Color(0xFFFFB6C1), label = "Predicted Period")
            Spacer(modifier = Modifier.height(8.dp))
            LegendItem(color = Color.Green, label = "Has Symptoms")
            Spacer(modifier = Modifier.height(8.dp))
            LegendItem(color = Color.Blue, label = "Has Mood")
            Spacer(modifier = Modifier.height(8.dp))
            LegendItem(color = Color.Yellow, label = "Has Note")
        }
    }
}

@Composable
fun CalendarGrid(
    yearMonth: YearMonth,
    periods: List<PeriodEntry>,
    prediction: Prediction,
    symptomDates: Set<LocalDate>,
    moodDates: Set<LocalDate>,
    noteDates: Set<LocalDate>,
    onDayClick: (LocalDate) -> Unit
) {
    val firstDayOfMonth = yearMonth.atDay(1)
    val daysInMonth = yearMonth.lengthOfMonth()
    val firstDayOfWeek = firstDayOfMonth.dayOfWeek.value % 7

    val days = (1..daysInMonth).map { yearMonth.atDay(it) }
    val beforeDays = (0 until firstDayOfWeek).map { null }
    val calendarDays = beforeDays + days

    LazyVerticalGrid(
        columns = GridCells.Fixed(7),
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        items(calendarDays) { date ->
            if (date != null) {
                DayItem(
                    date = date,
                    isPeriod = isDateInRecordedPeriods(date, periods),
                    isPredicted = isDateInPredictedPeriod(date, prediction),
                    hasSymptoms = date in symptomDates,
                    hasMood = date in moodDates,
                    hasNote = date in noteDates,
                    onClick = { onDayClick(date) }
                )
            } else {
                Box(modifier = Modifier.aspectRatio(1f))
            }
        }
    }
}

@Composable
fun DayItem(
    date: LocalDate,
    isPeriod: Boolean,
    isPredicted: Boolean,
    hasSymptoms: Boolean,
    hasMood: Boolean,
    hasNote: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = when {
        isPeriod -> Color(0xFFFF69B4)
        isPredicted -> Color(0xFFFFB6C1)
        else -> Color.Transparent
    }
    val contentColor = when {
        isPeriod -> Color.White
        isPredicted -> Color.Black
        else -> Color.Black
    }
    // An outline, so today stays visible on top of the period and prediction colours
    val isToday = date == LocalDate.now()
    val todayOutline = if (isToday) {
        Modifier.border(2.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
    } else {
        Modifier
    }

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(CircleShape)
            .background(backgroundColor)
            .then(todayOutline)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = date.dayOfMonth.toString(),
                color = contentColor,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isToday || isPeriod || isPredicted) FontWeight.Bold else FontWeight.Normal
            )
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                if (hasSymptoms) Dot(Color.Green)
                if (hasMood) Dot(Color.Blue)
                if (hasNote) Dot(Color.Yellow)
            }
        }
    }
}

@Composable
fun Dot(color: Color) {
    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(color))
}

@Composable
fun TodayLegendItem() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(16.dp).border(2.dp, MaterialTheme.colorScheme.onSurface, CircleShape))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = "Today", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(16.dp).clip(CircleShape).background(color))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = label, style = MaterialTheme.typography.bodySmall)
    }
}

fun isDateInRecordedPeriods(date: LocalDate, periods: List<PeriodEntry>): Boolean {
    return periods.any { period ->
        val start = period.startDate
        if (period.endDate == null) {
            !date.isBefore(start) && !date.isAfter(LocalDate.now())
        } else {
            !date.isBefore(start) && !date.isAfter(period.endDate)
        }
    }
}

fun isDateInPredictedPeriod(date: LocalDate, prediction: Prediction): Boolean {
    val start = prediction.nextPeriodDate ?: return false
    val duration = (prediction.avgPeriodDuration?.toInt() ?: 5)
    val end = start.plusDays(duration.toLong() - 1)
    return !date.isBefore(start) && !date.isAfter(end)
}