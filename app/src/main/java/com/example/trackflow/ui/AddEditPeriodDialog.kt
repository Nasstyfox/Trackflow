package com.example.trackflow.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.trackflow.data.PeriodEntry
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditPeriodDialog(
    period: PeriodEntry? = null,
    onDismiss: () -> Unit,
    onConfirm: (LocalDate, LocalDate?, List<String>, String) -> Unit,
    initialStart: LocalDate = LocalDate.now()
) {
    var startDate by remember { mutableStateOf(period?.startDate ?: initialStart) }
    var symptoms by remember { mutableStateOf(emptySet<String>()) }
    var note by remember { mutableStateOf("") }
    var endDate by remember { mutableStateOf(period?.endDate) }
    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }
    val endBeforeStart = endDate?.isBefore(startDate) == true

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (period == null) "Log Period" else "Edit Period") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { showStartPicker = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Start Date: ${startDate.format(DateFormat)}")
                }

                OutlinedButton(
                    onClick = { showEndPicker = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = endDate?.let { "End Date: ${it.format(DateFormat)}" } ?: "End Date: Ongoing")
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

                // Only when logging a new period; edit existing days in Daily Log
                if (period == null) {
                    Text("Symptoms on the start date", style = MaterialTheme.typography.titleMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        predefinedSymptoms.forEach { name ->
                            FilterChip(
                                selected = name in symptoms,
                                onClick = { symptoms = if (name in symptoms) symptoms - name else symptoms + name },
                                label = { Text(name) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Note") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(startDate, endDate, symptoms.toList(), note.trim()) }, enabled = !endBeforeStart) {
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
