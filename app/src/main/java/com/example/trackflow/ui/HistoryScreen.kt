package com.example.trackflow.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.trackflow.data.PeriodEntry
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(viewModel: PeriodViewModel, onEditPeriod: (PeriodEntry) -> Unit) {
    val periods by viewModel.allPeriods.collectAsState()
    var periodToDelete by remember { mutableStateOf<PeriodEntry?>(null) }

    periodToDelete?.let { period ->
        AlertDialog(
            onDismissRequest = { periodToDelete = null },
            title = { Text("Delete period?") },
            text = {
                val start = period.startDate.format(DateTimeFormatter.ofPattern("MMM d, yyyy"))
                Text("The period starting $start will be removed from this phone and the cloud.")
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deletePeriod(period)
                    periodToDelete = null
                }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { periodToDelete = null }) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("History") })
        }
    ) { padding ->
        if (periods.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("No periods tracked yet", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(periods) { period ->
                    PeriodHistoryItem(
                        period = period,
                        onDelete = { periodToDelete = period },
                        onEdit = { onEditPeriod(period) }
                    )
                }
            }
        }
    }
}

@Composable
fun PeriodHistoryItem(period: PeriodEntry, onDelete: () -> Unit, onEdit: () -> Unit) {
    val formatter = DateTimeFormatter.ofPattern("MMM d, yyyy")
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    val dateRange = if (period.endDate != null) {
                        "${period.startDate.format(formatter)} - ${period.endDate.format(formatter)}"
                    } else {
                        "${period.startDate.format(formatter)} - Ongoing"
                    }
                    Text(text = dateRange, fontWeight = FontWeight.Bold)
                    
                    period.periodDuration?.let {
                        Text(text = "$it days duration", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
                
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
            
            period.cycleLength?.let {
                Divider(modifier = Modifier.padding(vertical = 8.dp), thickness = 0.5.dp)
                Text(text = "Cycle length: $it days", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
