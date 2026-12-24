package com.example.trackflow.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.trackflow.data.*
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: PeriodViewModel, onAddPeriod: () -> Unit) {
    val prediction by viewModel.prediction.collectAsState()
    val stats by viewModel.stats.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("TrackFlow") })
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddPeriod,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Log Period") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            PredictionCard(prediction)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                StatCard("Avg Cycle", "${stats.averageCycleLength?.roundToInt() ?: "--"}d", Icons.Default.Refresh, Modifier.weight(1f))
                StatCard("Avg Length", "${stats.averagePeriodDuration?.roundToInt() ?: "--"}d", Icons.Default.DateRange, Modifier.weight(1f))
                StatCard("Total", "${stats.totalPeriods}", Icons.Default.Info, Modifier.weight(1f))
            }

            AverageHints(stats)

            if (stats.lastPeriodDate != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Last Period Started", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = stats.lastPeriodDate!!.format(DateFormat),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Room to scroll content above the floating button
            Spacer(modifier = Modifier.height(72.dp))
        }
    }
}

@Composable
fun AverageHints(stats: Stats) {
    val hints = listOfNotNull(
        if (stats.averageCycleLength == null) "Log 2 periods to see your average cycle." else null,
        if (stats.averagePeriodDuration == null) "Add an end date to see your average period length." else null
    )
    if (hints.isNotEmpty()) {
        Text(
            text = hints.joinToString("\n"),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun PredictionCard(prediction: Prediction) {
    val backgroundColor = when {
        prediction.daysUntilNextPeriod == null -> Color(0xFFFFE8F0)
        prediction.daysUntilNextPeriod < 0 -> Color(0xFFFF3B30).copy(alpha = 0.1f)
        prediction.daysUntilNextPeriod <= 3 -> Color(0xFFFF9500).copy(alpha = 0.1f)
        else -> Color(0xFFFF69B4).copy(alpha = 0.1f)
    }

    val statusText = when {
        prediction.daysUntilNextPeriod == null -> "Not enough data"
        prediction.daysUntilNextPeriod < 0 -> "Period may be here"
        prediction.daysUntilNextPeriod == 0L -> "Today"
        prediction.daysUntilNextPeriod == 1L -> "Tomorrow"
        else -> "${prediction.daysUntilNextPeriod} days away"
    }

    // The countdown changes colour when a period is near or overdue
    val days = prediction.daysUntilNextPeriod
    val statusColor = when {
        days == null -> MaterialTheme.colorScheme.primary
        days < 0 -> Color(0xFFB3261E)
        days <= 3 -> Color(0xFF9A4600)
        else -> MaterialTheme.colorScheme.primary
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = statusText,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = statusColor
            )
            
            prediction.nextPeriodDate?.let {
                Text(
                    text = it.format(DayDateFormat),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = prediction.message,
                style = MaterialTheme.typography.bodySmall,
                color = Color.DarkGray
            )
            
            if (prediction.confidence != "none") {
                Surface(
                    modifier = Modifier.padding(top = 12.dp),
                    color = Color.White.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "CONFIDENCE: ${prediction.confidence.uppercase()}",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = prediction.confidenceReason,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.DarkGray,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}

@Composable
fun StatCard(label: String, value: String, icon: ImageVector, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
