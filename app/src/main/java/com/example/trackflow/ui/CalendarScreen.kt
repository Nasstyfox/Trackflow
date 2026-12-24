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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.trackflow.data.PeriodEntry
import com.example.trackflow.data.Prediction
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

// Marker colours dark enough to see on a light background
private val SymptomDot = Color(0xFF2E7D32)
private val MoodDot = Color(0xFF1565C0)
private val NoteDot = Color(0xFFA85D00)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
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
                    TextButton(onClick = { viewModel.setCurrentMonth(YearMonth.now()) }) {
                        Text("Today")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            // Month header
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { viewModel.setCurrentMonth(currentMonth.minusMonths(1)) }) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous Month")
                }
                Text(
                    text = currentMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy")),
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { viewModel.setCurrentMonth(currentMonth.plusMonths(1)) }) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next Month")
                }
            }
            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                val daysOfWeek = listOf("Su", "Mo", "Tu", "We", "Th", "Fr", "Sa")
                daysOfWeek.forEach { day ->
                    Text(
                        text = day,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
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
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TodayLegendItem()
                LegendItem(color = MaterialTheme.colorScheme.primary, label = "Recorded Period")
                PredictedLegendItem()
                LegendItem(color = SymptomDot, label = "Has Symptoms")
                LegendItem(color = MoodDot, label = "Has Mood")
                LegendItem(color = NoteDot, label = "Has Note")
            }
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
    // Recorded periods are filled; predicted periods have a dashed ring
    val backgroundColor = if (isPeriod) MaterialTheme.colorScheme.primary else Color.Transparent
    val contentColor = if (isPeriod) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
    val predictedRing = if (isPredicted && !isPeriod) {
        Modifier.dashedRing(MaterialTheme.colorScheme.primary)
    } else {
        Modifier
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
            .then(predictedRing)
            .then(todayOutline)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        // What a screen reader says in place of the number and dots
        val description = listOfNotNull(
            date.format(DayDateFormat),
            if (isToday) "today" else null,
            if (isPeriod) "recorded period" else if (isPredicted) "predicted period" else null,
            if (hasSymptoms) "has symptoms" else null,
            if (hasMood) "has mood" else null,
            if (hasNote) "has note" else null
        ).joinToString(", ")

        Column(
            modifier = Modifier.clearAndSetSemantics { contentDescription = description },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = date.dayOfMonth.toString(),
                color = contentColor,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isToday || isPeriod || isPredicted) FontWeight.Bold else FontWeight.Normal
            )
            if (hasSymptoms || hasMood || hasNote) {
                // A white backing keeps the dots visible on the filled period colour
                Row(
                    modifier = Modifier.clip(CircleShape).background(Color.White).padding(horizontal = 2.dp, vertical = 1.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    if (hasSymptoms) Dot(SymptomDot)
                    if (hasMood) Dot(MoodDot)
                    if (hasNote) Dot(NoteDot)
                }
            }
        }
    }
}

@Composable
fun Dot(color: Color) {
    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(color))
}

private fun Modifier.dashedRing(color: Color, inset: Int = 4) = drawBehind {
    drawCircle(
        color = color,
        radius = size.minDimension / 2 - inset.dp.toPx(),
        style = Stroke(
            width = 2.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 3.dp.toPx()))
        )
    )
}

@Composable
fun PredictedLegendItem() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(16.dp).dashedRing(MaterialTheme.colorScheme.primary, inset = 1))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = "Predicted Period", style = MaterialTheme.typography.bodySmall)
    }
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