package com.example.trackflow.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(viewModel: PeriodViewModel) {
    val periods by viewModel.allPeriods.collectAsState()
    val stats by viewModel.stats.collectAsState()
    val symptoms by viewModel.allSymptoms.collectAsState(initial = emptyList())

    Scaffold(
        topBar = { TopAppBar(title = { Text("Statistics") }) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Cycle Statistics", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        StatRow("Total periods", "${stats.totalPeriods}")
                        StatRow("Average cycle", stats.averageCycleLength?.let { plural(it.roundToInt(), "day") } ?: "--")
                        StatRow("Average period", stats.averagePeriodDuration?.let { plural(it.roundToInt(), "day") } ?: "--")
                        StatRow("Shortest cycle", stats.shortestCycle?.let { plural(it, "day") } ?: "--")
                        StatRow("Longest cycle", stats.longestCycle?.let { plural(it, "day") } ?: "--")
                        StatRow("Last period", stats.lastPeriodDate?.format(DateFormat) ?: "--")
                        AverageHints(stats)
                    }
                }
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Recent Cycle Lengths", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        // periods are newest first; show the last six, oldest at the top
                        val cycles = periods.filter { (it.cycleLength ?: 0) > 0 }.take(6).reversed()
                        if (cycles.isEmpty()) {
                            Text("Log 2 periods to see a chart")
                        } else {
                            val longest = cycles.maxOf { it.cycleLength!! }
                            cycles.forEach {
                                BarRow(it.startDate.format(DateTimeFormatter.ofPattern("d MMM yy")), it.cycleLength!!, longest)
                            }
                        }
                    }
                }
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Symptoms per Month", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        val months = (5 downTo 0).map { YearMonth.now().minusMonths(it.toLong()) }
                        val byMonth = months.map { month -> symptoms.filter { YearMonth.from(it.date) == month } }
                        val most = byMonth.maxOf { it.size }.coerceAtLeast(1)
                        months.zip(byMonth).forEach { (month, logged) ->
                            BarRow(month.format(DateTimeFormatter.ofPattern("MMM yy")), logged.size, most)
                            logged.groupingBy { it.name }.eachCount().maxByOrNull { it.value }?.let {
                                Text("Most often: ${it.key}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Symptom Frequency", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        val symptomCounts = symptoms.groupingBy { it.name }.eachCount()
                        if (symptomCounts.isEmpty()) {
                            Text("No symptoms logged yet")
                        } else {
                            symptomCounts.entries.sortedByDescending { it.value }.forEach { (name, count) ->
                                StatRow(name, plural(count, "time"))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BarRow(label: String, value: Int, max: Int) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, modifier = Modifier.width(76.dp))
        Box(modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(value.toFloat() / max)
                    .height(10.dp)
                    .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(5.dp))
            )
        }
        Text("$value", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(start = 8.dp))
    }
}

@Composable
fun StatRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text(value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
    }
}