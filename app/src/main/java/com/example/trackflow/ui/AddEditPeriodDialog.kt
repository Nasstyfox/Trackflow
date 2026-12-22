package com.example.trackflow.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.trackflow.data.PeriodEntry
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditPeriodDialog(
    period: PeriodEntry? = null,
    onDismiss: () -> Unit,
    onConfirm: (LocalDate, LocalDate?) -> Unit
) {
    var startDate by remember { mutableStateOf(period?.startDate ?: LocalDate.now()) }
    var endDate by remember { mutableStateOf(period?.endDate) }
    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }
    val endBeforeStart = endDate?.isBefore(startDate) == true

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (period == null) "Log Period" else "Edit Period") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { showStartPicker = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Start Date: ${startDate.format(DateTimeFormatter.ISO_LOCAL_DATE)}")
                }

                OutlinedButton(
                    onClick = { showEndPicker = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = endDate?.let { "End Date: ${it.format(DateTimeFormatter.ISO_LOCAL_DATE)}" } ?: "End Date: Ongoing")
                }
                
                if (endBeforeStart) {
                    Text(
                        "End date can't be before the start date.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                if (endDate != null) {
                    TextButton(onClick = { endDate = null }) {
                        Text("Clear End Date (Ongoing)")
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(startDate, endDate) }, enabled = !endBeforeStart) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )

    if (showStartPicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = startDate.toEpochDay() * 24 * 60 * 60 * 1000
        )
        DatePickerDialog(
            onDismissRequest = { showStartPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let {
                        startDate = LocalDate.ofEpochDay(it / (24 * 60 * 60 * 1000))
                    }
                    showStartPicker = false
                }) { Text("OK") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showEndPicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = (endDate ?: startDate).toEpochDay() * 24 * 60 * 60 * 1000
        )
        DatePickerDialog(
            onDismissRequest = { showEndPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let {
                        endDate = LocalDate.ofEpochDay(it / (24 * 60 * 60 * 1000))
                    }
                    showEndPicker = false
                }) { Text("OK") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
