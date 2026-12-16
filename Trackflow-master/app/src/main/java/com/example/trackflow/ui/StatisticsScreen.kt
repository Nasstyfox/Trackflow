package com.example.trackflow.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.time.format.DateTimeFormatter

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
                        Text("Cycle Statistics", style = MaterialTheme.typography.titleLarge)
                        Spacer(modifier = Modifier.height(8.dp))
                        StatRow("Total periods", "${stats.totalPeriods}")
                        StatRow("Average cycle", "${stats.averageCycleLength?.toInt() ?: "--"} days")
                        StatRow("Average period", "${stats.averagePeriodDuration?.toInt() ?: "--"} days")
                        StatRow("Shortest cycle", "${stats.shortestCycle ?: "--"} days")
                        StatRow("Longest cycle", "${stats.longestCycle ?: "--"} days")
                        StatRow("Last period", stats.lastPeriodDate?.format(DateTimeFormatter.ofPattern("MMM d, yyyy")) ?: "--")
                    }
                }
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Symptom Frequency", style = MaterialTheme.typography.titleLarge)
                        Spacer(modifier = Modifier.height(8.dp))
                        val symptomCounts = symptoms.groupingBy { it.name }.eachCount()
                        if (symptomCounts.isEmpty()) {
                            Text("No symptoms logged yet")
                        } else {
                            symptomCounts.forEach { (name, count) ->
                                StatRow(name, "$count times")
                            }
                        }
                    }
                }
            }
        }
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