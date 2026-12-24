package com.example.trackflow.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.trackflow.data.PeriodRepository
import com.example.trackflow.data.SymptomEntry
import java.time.LocalDate

val predefinedSymptoms = listOf(
    "Cramps", "Headache", "Backache", "Bloating", "Fatigue",
    "Nausea", "Breast tenderness", "Acne", "Mood changes", "Appetite changes"
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DailyLogScreen(
    viewModel: PeriodViewModel,
    date: LocalDate,
    onBack: () -> Unit
) {
    val dayDetails by remember(date) { viewModel.dayDetails(date) }
        .collectAsState(initial = PeriodRepository.DayDetails(date, false, emptyList(), null, null))
    var showAddSymptomDialog by remember { mutableStateOf(false) }
    var showNoteDialog by remember { mutableStateOf(false) }
    var showPeriodDialog by remember { mutableStateOf(false) }
    var editingSymptom by remember { mutableStateOf<SymptomEntry?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(date.format(DayDateFormat)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddSymptomDialog = true },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Add Symptom") }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize(),
            // Extra bottom space keeps the floating button off the last delete icon
            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Period and flow section
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Period", style = MaterialTheme.typography.titleMedium)
                        if (dayDetails.isPeriod) {
                            Text("Recorded period day", style = MaterialTheme.typography.bodyMedium)
                        } else if (!date.isAfter(LocalDate.now())) {
                            TextButton(onClick = { showPeriodDialog = true }) { Text("Log period from this date") }
                        }
                        Text("Flow", style = MaterialTheme.typography.bodySmall)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("light", "medium", "heavy").forEach { level ->
                                val selected = dayDetails.flow == level
                                FilterChip(
                                    selected = selected,
                                    onClick = { viewModel.setFlow(date, if (selected) null else level) },
                                    label = { Text(level.replaceFirstChar { it.uppercase() }) }
                                )
                            }
                        }
                    }
                }
            }

            // Mood section
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Mood", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        val currentMood = dayDetails.mood?.mood
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MoodChip("😊 Great", selected = currentMood == "great") {
                                viewModel.setMood(date, "great")
                            }
                            MoodChip("😐 Okay", selected = currentMood == "okay") {
                                viewModel.setMood(date, "okay")
                            }
                            MoodChip("😔 Low", selected = currentMood == "low") {
                                viewModel.setMood(date, "low")
                            }
                            MoodChip("😡 Irritated", selected = currentMood == "irritated") {
                                viewModel.setMood(date, "irritated")
                            }
                            MoodChip("😰 Anxious", selected = currentMood == "anxious") {
                                viewModel.setMood(date, "anxious")
                            }
                            MoodChip("😴 Tired", selected = currentMood == "tired") {
                                viewModel.setMood(date, "tired")
                            }
                        }
                    }
                }
            }

            // Note section
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        val note = dayDetails.note
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Note", style = MaterialTheme.typography.titleMedium)
                            TextButton(onClick = { showNoteDialog = true }) {
                                Text(if (note == null) "Add" else "Edit")
                            }
                        }
                        if (note != null) {
                            Text(note.text, style = MaterialTheme.typography.bodyMedium)
                        } else {
                            Text("No note", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            // Symptoms list
            item {
                Text("Symptoms", style = MaterialTheme.typography.titleMedium)
            }
            items(dayDetails.symptoms) { symptom ->
                SymptomItem(
                    symptom = symptom,
                    onDelete = { viewModel.deleteSymptom(it) },
                    onEdit = { editingSymptom = it }
                )
            }
            if (dayDetails.symptoms.isEmpty()) {
                item {
                    Text("No symptoms logged", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }

    if (showAddSymptomDialog) {
        AddSymptomDialog(
            onDismiss = { showAddSymptomDialog = false },
            onAdd = { name, intensity ->
                viewModel.addSymptom(date, name, intensity)
                showAddSymptomDialog = false
            }
        )
    }

    editingSymptom?.let { symptom ->
        AddSymptomDialog(
            existing = symptom,
            onDismiss = { editingSymptom = null },
            onAdd = { name, intensity ->
                viewModel.updateSymptom(symptom.copy(name = name, intensity = intensity))
                editingSymptom = null
            }
        )
    }

    if (showPeriodDialog) {
        AddEditPeriodDialog(
            initialStart = date,
            onDismiss = { showPeriodDialog = false },
            onConfirm = { start, end, symptoms, note ->
                viewModel.addPeriod(start, end, symptoms, note)
                showPeriodDialog = false
            }
        )
    }

    if (showNoteDialog) {
        EditNoteDialog(
            initialText = dayDetails.note?.text ?: "",
            onDismiss = { showNoteDialog = false },
            onSave = { text ->
                viewModel.setNote(date, text)
                showNoteDialog = false
            }
        )
    }
}

@Composable
fun MoodChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        modifier = Modifier.padding(2.dp)
    )
}

@Composable
fun SymptomItem(symptom: SymptomEntry, onDelete: (SymptomEntry) -> Unit, onEdit: (SymptomEntry) -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(symptom.name, style = MaterialTheme.typography.bodyLarge)
                if (symptom.intensity != null) {
                    Text("Intensity: ${symptom.intensity}", style = MaterialTheme.typography.bodySmall)
                }
            }
            IconButton(onClick = { onEdit(symptom) }) {
                Icon(Icons.Default.Edit, contentDescription = "Edit")
            }
            IconButton(onClick = { onDelete(symptom) }) {
                Icon(Icons.Default.Delete, contentDescription = "Delete")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddSymptomDialog(
    onDismiss: () -> Unit,
    onAdd: (name: String, intensity: String?) -> Unit,
    existing: SymptomEntry? = null
) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var intensity by remember { mutableStateOf(existing?.intensity) }
    var isCustom by remember { mutableStateOf(existing != null && existing.name !in predefinedSymptoms) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "Add Symptom" else "Edit Symptom") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (isCustom) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Symptom name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    var expanded by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded }
                    ) {
                        TextField(
                            value = name,
                            onValueChange = {},
                            label = { Text("Select symptom") },
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            modifier = Modifier.menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            predefinedSymptoms.forEach { symptom ->
                                DropdownMenuItem(
                                    text = { Text(symptom) },
                                    onClick = {
                                        name = symptom
                                        expanded = false
                                    }
                                )
                            }
                            DropdownMenuItem(
                                text = { Text("Custom...") },
                                onClick = {
                                    isCustom = true
                                    name = ""
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                // Intensity selection
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = intensity == "light",
                        onClick = { intensity = if (intensity == "light") null else "light" },
                        label = { Text("Light") }
                    )
                    FilterChip(
                        selected = intensity == "medium",
                        onClick = { intensity = if (intensity == "medium") null else "medium" },
                        label = { Text("Medium") }
                    )
                    FilterChip(
                        selected = intensity == "heavy",
                        onClick = { intensity = if (intensity == "heavy") null else "heavy" },
                        label = { Text("Heavy") }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (name.isNotBlank()) onAdd(name, intensity) },
                enabled = name.isNotBlank()
            ) {
                Text(if (existing == null) "Add" else "Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun EditNoteDialog(
    initialText: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var text by remember { mutableStateOf(initialText) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Note") },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("Note") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )
        },
        confirmButton = {
            Button(onClick = { onSave(text) }) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}