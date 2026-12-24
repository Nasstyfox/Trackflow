package com.example.trackflow.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.trackflow.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

class PeriodViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: PeriodRepository
    private val authManager = FirebaseAuthManager()

    val allPeriods: StateFlow<List<PeriodEntry>>

    private val _isLoggedIn = MutableStateFlow(authManager.currentUser != null)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    init {
        val database = PeriodDatabase.getDatabase(application)
        repository = PeriodRepository(
            database.periodDao(),
            database.symptomDao(),
            database.moodDao(),
            database.noteDao(),
            database.flowDao()
        )

        // If already logged in from previous session, start syncing immediately
        if (authManager.currentUser != null) {
            repository.startSyncing()
        }

        allPeriods = repository.getAllPeriods()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }

    fun signInWithGoogle(idToken: String) {
        viewModelScope.launch {
            try {
                authManager.signInWithGoogle(idToken)
                _isLoggedIn.value = true
                repository.startSyncing() // Start syncing after login
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun signOut() {
        authManager.signOut()
        _isLoggedIn.value = false
        repository.stopSyncing() // Stop syncing on logout
    }

    // ... (Keep all your existing prediction, stats, and CRUD methods exactly as they are below this line) ...
    val prediction: StateFlow<Prediction> = allPeriods
        .map { repository.getPrediction(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000),
            Prediction(null, null, null, null, "none", "Loading..."))

    val stats: StateFlow<Stats> = allPeriods
        .map { repository.getStats(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000),
            Stats(0, null, null, null, null, null))

    val allSymptoms: StateFlow<List<SymptomEntry>> = repository.getAllSymptoms()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allMoods: StateFlow<List<MoodEntry>> = repository.getAllMoods()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allNotes: StateFlow<List<NoteEntry>> = repository.getAllNotes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Details for one date, updated whenever the stored data changes
    fun dayDetails(date: LocalDate): Flow<PeriodRepository.DayDetails> = combine(
        repository.getAllPeriods(),
        repository.getAllSymptoms(),
        repository.getAllMoods(),
        repository.getAllNotes(),
        repository.getAllFlows()
    ) { periods, symptoms, moods, notes, flows ->
        PeriodRepository.DayDetails(
            date = date,
            isPeriod = isDateInRecordedPeriods(date, periods),
            symptoms = symptoms.filter { it.date == date },
            mood = moods.firstOrNull { it.date == date },
            note = notes.firstOrNull { it.date == date },
            flow = flows.firstOrNull { it.date == date }?.level
        )
    }

    fun addSymptom(date: LocalDate, name: String, intensity: String? = null, custom: Boolean = false) {
        viewModelScope.launch {
            repository.insertSymptom(SymptomEntry(date = date, name = name, intensity = intensity, custom = custom))
        }
    }

    fun deleteSymptom(symptom: SymptomEntry) {
        viewModelScope.launch {
            repository.deleteSymptom(symptom)
        }
    }

    fun setMood(date: LocalDate, mood: String) {
        viewModelScope.launch {
            val existing = repository.getMoodForDate(date)
            if (existing != null) {
                repository.updateMood(existing.copy(mood = mood))
            } else {
                repository.insertMood(MoodEntry(date = date, mood = mood))
            }
        }
    }

    fun setNote(date: LocalDate, text: String) {
        viewModelScope.launch {
            val existing = repository.getNoteForDate(date)
            if (existing != null) {
                repository.updateNote(existing.copy(text = text))
            } else {
                repository.insertNote(NoteEntry(date = date, text = text))
            }
        }
    }

    fun setFlow(date: LocalDate, level: String?) {
        viewModelScope.launch { repository.setFlow(date, level) }
    }

    fun updateSymptom(symptom: SymptomEntry) {
        viewModelScope.launch { repository.updateSymptom(symptom) }
    }

    // Symptoms and the note are saved on the start date
    fun addPeriod(startDate: LocalDate, endDate: LocalDate?, symptoms: List<String> = emptyList(), note: String = "") {
        viewModelScope.launch {
            repository.insertPeriod(PeriodEntry(startDate = startDate, endDate = endDate))
            val logged = repository.getSymptomsForDate(startDate).map { it.name }
            symptoms.filterNot { it in logged }.forEach { addSymptom(startDate, it) }
            if (note.isNotBlank()) {
                val existing = repository.getNoteForDate(startDate)
                setNote(startDate, listOfNotNull(existing?.text, note).joinToString("\n"))
            }
        }
    }

    fun updatePeriod(id: String, startDate: LocalDate, endDate: LocalDate?) {
        viewModelScope.launch {
            repository.updatePeriod(PeriodEntry(id = id, startDate = startDate, endDate = endDate))
        }
    }

    fun deletePeriod(period: PeriodEntry) {
        viewModelScope.launch {
            repository.deletePeriod(period)
        }
    }

    private val _currentMonth = MutableStateFlow(YearMonth.now())
    val currentMonth: StateFlow<YearMonth> = _currentMonth.asStateFlow()

    fun setCurrentMonth(month: YearMonth) {
        _currentMonth.value = month
    }
}