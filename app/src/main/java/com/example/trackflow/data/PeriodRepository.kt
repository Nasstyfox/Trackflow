package com.example.trackflow.data

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.roundToInt

data class Prediction(
    val nextPeriodDate: LocalDate?,
    val avgCycleLength: Double?,
    val avgPeriodDuration: Double?,
    val daysUntilNextPeriod: Long?,
    val confidence: String,
    val message: String,
    val confidenceReason: String = ""
)

data class Stats(
    val totalPeriods: Int,
    val averageCycleLength: Double?,
    val averagePeriodDuration: Double?,
    val shortestCycle: Int?,
    val longestCycle: Int?,
    val lastPeriodDate: LocalDate?
)

class PeriodRepository(
    private val periodDao: PeriodDao,
    private val symptomDao: SymptomDao,
    private val moodDao: MoodDao,
    private val noteDao: NoteDao,
    private val flowDao: FlowDao
) {
    private val firestore = FirebaseFirestore.getInstance()
    private val syncScope = CoroutineScope(Dispatchers.IO)
    private val syncListeners = mutableListOf<ListenerRegistration>()
    private var syncJob: Job? = null

    // Helper to get user's specific collection
    private fun getUserCollection(collectionName: String) =
        FirebaseAuth.getInstance().currentUser?.let { user ->
            firestore.collection("users").document(user.uid).collection(collectionName)
        }

    // --- SYNC LISTENERS (PULL FROM CLOUD) ---
    fun startSyncing() {
        stopSyncing() // Clear existing listeners just in case

        val periodsRef = getUserCollection("periods") ?: return
        val symptomsRef = getUserCollection("symptoms") ?: return
        val moodsRef = getUserCollection("moods") ?: return
        val notesRef = getUserCollection("notes") ?: return
        val flowRef = getUserCollection("flow") ?: return

        syncJob = syncScope.launch(Dispatchers.Main) {
        // Upload what is on the phone BEFORE pulling, so older cloud copies don't replace it.
        // Single user, single device: the phone's copy wins.
        // Not awaited: Firestore queues the writes and sends them when online.
        periodDao.getAllPeriods().first().forEach { periodsRef.document(it.id).set(it.toMap()).logFailure() }
        symptomDao.getAllSymptoms().first().forEach { symptomsRef.document(it.id).set(it.toMap()).logFailure() }
        moodDao.getAllMoods().first().forEach { moodsRef.document(it.id).set(it.toMap()).logFailure() }
        noteDao.getAllNotes().first().forEach { notesRef.document(it.id).set(it.toMap()).logFailure() }

        flowDao.getAll().first().forEach { flowRef.document(it.date.toString()).set(it.toMap()).logFailure() }

        syncListeners.add(flowRef.addSnapshotListener { snapshot, error ->
            if (error != null || snapshot == null) {
                Log.e("TrackFlowSync", "Download failed", error)
                return@addSnapshotListener
            }
            syncScope.launch {
                for (change in snapshot.documentChanges) {
                    if (change.type == DocumentChange.Type.REMOVED || change.document.metadata.hasPendingWrites()) continue
                    flowDao.insert(FlowEntry.fromMap(change.document.data))
                }
            }
        })

        // 1. Sync Periods
        syncListeners.add(periodsRef.addSnapshotListener { snapshot, error ->
            if (error != null || snapshot == null) {
                Log.e("TrackFlowSync", "Download failed", error)
                return@addSnapshotListener
            }
            syncScope.launch {
                // Only apply what changed in the cloud. Our own writes are already saved locally,
                // and re-applying unchanged records could undo a recalculation in progress.
                for (change in snapshot.documentChanges) {
                    if (change.type == DocumentChange.Type.REMOVED || change.document.metadata.hasPendingWrites()) continue
                    periodDao.insert(PeriodEntry.fromMap(change.document.data))
                }
            }
        })

        // 2. Sync Symptoms
        syncListeners.add(symptomsRef.addSnapshotListener { snapshot, error ->
            if (error != null || snapshot == null) {
                Log.e("TrackFlowSync", "Download failed", error)
                return@addSnapshotListener
            }
            syncScope.launch {
                for (doc in snapshot.documents) {
                    doc.data?.let { symptomDao.insert(SymptomEntry.fromMap(it)) }
                }
            }
        })

        // 3. Sync Moods
        syncListeners.add(moodsRef.addSnapshotListener { snapshot, error ->
            if (error != null || snapshot == null) {
                Log.e("TrackFlowSync", "Download failed", error)
                return@addSnapshotListener
            }
            syncScope.launch {
                for (doc in snapshot.documents) {
                    doc.data?.let { moodDao.insert(MoodEntry.fromMap(it)) }
                }
            }
        })

        // 4. Sync Notes
        syncListeners.add(notesRef.addSnapshotListener { snapshot, error ->
            if (error != null || snapshot == null) {
                Log.e("TrackFlowSync", "Download failed", error)
                return@addSnapshotListener
            }
            syncScope.launch {
                for (doc in snapshot.documents) {
                    doc.data?.let { noteDao.insert(NoteEntry.fromMap(it)) }
                }
            }
        })
        }
    }

    private fun com.google.android.gms.tasks.Task<Void>.logFailure() {
        addOnFailureListener { Log.e("TrackFlowSync", "Upload failed", it) }
    }

    fun stopSyncing() {
        syncJob?.cancel()
        syncListeners.forEach { it.remove() }
        syncListeners.clear()
    }

    // --- LOCAL & CLOUD WRITES ---

    fun getAllPeriods(): Flow<List<PeriodEntry>> = periodDao.getAllPeriods()

    suspend fun insertPeriod(period: PeriodEntry) {
        val duration = period.endDate?.let {
            ChronoUnit.DAYS.between(period.startDate, it).toInt() + 1
        }
        periodDao.insert(period.copy(periodDuration = duration)) // Local
        recalculateCycleLengths(changedId = period.id)
    }

    suspend fun updatePeriod(period: PeriodEntry) {
        val duration = period.endDate?.let {
            ChronoUnit.DAYS.between(period.startDate, it).toInt() + 1
        }
        periodDao.update(period.copy(periodDuration = duration)) // Local
        recalculateCycleLengths(changedId = period.id)
    }

    suspend fun deletePeriod(period: PeriodEntry) {
        periodDao.delete(period) // Local
        getUserCollection("periods")?.document(period.id)?.delete()?.logFailure() // Cloud
        recalculateCycleLengths()
    }

    // A change to one period can alter its neighbours' cycle lengths, so recalculate them all.
    // All local updates happen first, then the changed records are uploaded (not awaited, so offline works).
    private suspend fun recalculateCycleLengths(changedId: String? = null) {
        val sorted = periodDao.getAllPeriods().first().sortedBy { it.startDate }
        val toUpload = mutableListOf<PeriodEntry>()
        sorted.forEachIndexed { index, period ->
            val length = if (index == 0) null
                else ChronoUnit.DAYS.between(sorted[index - 1].startDate, period.startDate).toInt()
            val fixed = period.copy(cycleLength = length)
            if (length != period.cycleLength) periodDao.update(fixed)
            if (length != period.cycleLength || period.id == changedId) toUpload.add(fixed)
        }
        toUpload.forEach { getUserCollection("periods")?.document(it.id)?.set(it.toMap())?.logFailure() }
    }

    // --- Flow ---
    fun getAllFlows(): Flow<List<FlowEntry>> = flowDao.getAll()

    // A null level clears the day
    suspend fun setFlow(date: LocalDate, level: String?) {
        val doc = getUserCollection("flow")?.document(date.toString())
        if (level == null) {
            flowDao.delete(FlowEntry(date, ""))
            doc?.delete()?.logFailure()
        } else {
            val entry = FlowEntry(date, level)
            flowDao.insert(entry)
            doc?.set(entry.toMap())?.logFailure()
        }
    }

    // --- Symptoms ---
    suspend fun insertSymptom(symptom: SymptomEntry) {
        symptomDao.insert(symptom)
        try { getUserCollection("symptoms")?.document(symptom.id)?.set(symptom.toMap())?.await() } catch (e: Exception) { e.printStackTrace() }
    }
    suspend fun updateSymptom(symptom: SymptomEntry) {
        symptomDao.update(symptom)
        try { getUserCollection("symptoms")?.document(symptom.id)?.set(symptom.toMap())?.await() } catch (e: Exception) { e.printStackTrace() }
    }
    suspend fun deleteSymptom(symptom: SymptomEntry) {
        symptomDao.delete(symptom)
        try { getUserCollection("symptoms")?.document(symptom.id)?.delete()?.await() } catch (e: Exception) { e.printStackTrace() }
    }
    suspend fun getSymptomsForDate(date: LocalDate): List<SymptomEntry> = symptomDao.getSymptomsForDate(date)
    fun getAllSymptoms(): Flow<List<SymptomEntry>> = symptomDao.getAllSymptoms()

    // --- Moods ---
    suspend fun insertMood(mood: MoodEntry) {
        moodDao.insert(mood)
        try { getUserCollection("moods")?.document(mood.id)?.set(mood.toMap())?.await() } catch (e: Exception) { e.printStackTrace() }
    }
    suspend fun updateMood(mood: MoodEntry) {
        moodDao.update(mood)
        try { getUserCollection("moods")?.document(mood.id)?.set(mood.toMap())?.await() } catch (e: Exception) { e.printStackTrace() }
    }
    suspend fun deleteMood(mood: MoodEntry) {
        moodDao.delete(mood)
        try { getUserCollection("moods")?.document(mood.id)?.delete()?.await() } catch (e: Exception) { e.printStackTrace() }
    }
    suspend fun getMoodForDate(date: LocalDate): MoodEntry? = moodDao.getMoodForDate(date)
    fun getAllMoods(): Flow<List<MoodEntry>> = moodDao.getAllMoods()

    // --- Notes ---
    suspend fun insertNote(note: NoteEntry) {
        noteDao.insert(note)
        try { getUserCollection("notes")?.document(note.id)?.set(note.toMap())?.await() } catch (e: Exception) { e.printStackTrace() }
    }
    suspend fun updateNote(note: NoteEntry) {
        noteDao.update(note)
        try { getUserCollection("notes")?.document(note.id)?.set(note.toMap())?.await() } catch (e: Exception) { e.printStackTrace() }
    }
    suspend fun deleteNote(note: NoteEntry) {
        noteDao.delete(note)
        try { getUserCollection("notes")?.document(note.id)?.delete()?.await() } catch (e: Exception) { e.printStackTrace() }
    }
    suspend fun getNoteForDate(date: LocalDate): NoteEntry? = noteDao.getNoteForDate(date)
    fun getAllNotes(): Flow<List<NoteEntry>> = noteDao.getAllNotes()


    // --- Existing Math & Stats Logic ---
    data class DayDetails(
        val date: LocalDate,
        val isPeriod: Boolean,
        val symptoms: List<SymptomEntry>,
        val mood: MoodEntry?,
        val note: NoteEntry?,
        val flow: String? = null
    )

    suspend fun getDayDetails(date: LocalDate): DayDetails {
        val isPeriod = periodDao.getPeriodByDate(date) != null
        val symptoms = symptomDao.getSymptomsForDate(date)
        val mood = moodDao.getMoodForDate(date)
        val note = noteDao.getNoteForDate(date)
        return DayDetails(date, isPeriod, symptoms, mood, note)
    }

    fun getPrediction(periods: List<PeriodEntry>): Prediction {
        if (periods.isEmpty()) {
            return Prediction(null, null, null, null, "none", "Start tracking by logging your first period!")
        }
        val completedPeriods = periods.filter { it.endDate != null }
        val cycleLengths = periods.mapNotNull { it.cycleLength }.filter { it > 0 }
        val durations = completedPeriods.mapNotNull { it.periodDuration }
        val avgCycle = if (cycleLengths.isEmpty()) 28.0 else cycleLengths.average()
        val avgDuration = if (durations.isEmpty()) 5.0 else durations.average()
        val confidence = calculateConfidence(cycleLengths)
        val lastStart = periods.first().startDate
        val predictedDate = lastStart.plusDays(avgCycle.roundToInt().toLong())
        val daysUntil = ChronoUnit.DAYS.between(LocalDate.now(), predictedDate)
        val message = when {
            daysUntil == -1L -> "Your period was expected yesterday"
            daysUntil < 0 -> "Your period was expected ${-daysUntil} days ago"
            daysUntil == 0L -> "Your period is expected today"
            daysUntil == 1L -> "Your period is expected tomorrow"
            else -> "Your next period is predicted in $daysUntil days"
        }
        return Prediction(predictedDate, avgCycle, avgDuration, daysUntil, confidence, message, explainConfidence(cycleLengths))
    }

    private fun explainConfidence(cycleLengths: List<Int>): String {
        val n = cycleLengths.size
        if (n < 2) return "Needs at least 2 recorded cycle lengths (3 periods). You have $n."
        val mean = cycleLengths.average()
        val spread = kotlin.math.sqrt(cycleLengths.map { (it - mean) * (it - mean) }.average())
        return "Based on $n cycle lengths that vary by about ${"%.1f".format(spread)} days. " +
            "More cycles with less variation raise confidence."
    }

    private fun calculateConfidence(cycleLengths: List<Int>): String {
        val n = cycleLengths.size
        if (n < 2) return "low"
        val mean = cycleLengths.average()
        val variance = cycleLengths.map { (it - mean).let { d -> d * d } }.average()
        val stdDev = kotlin.math.sqrt(variance)
        return when {
            n <= 3 -> if (stdDev <= 2.0) "medium" else "low"
            n <= 5 -> when {
                stdDev <= 2.0 -> "high"
                stdDev <= 3.5 -> "medium"
                else -> "low"
            }
            else -> when {
                stdDev <= 2.5 -> "high"
                stdDev <= 4.5 -> "medium"
                else -> "low"
            }
        }
    }

    fun getStats(periods: List<PeriodEntry>): Stats {
        val cycleLengths = periods.mapNotNull { it.cycleLength }.filter { it > 0 }
        val durations = periods.mapNotNull { it.periodDuration }
        return Stats(
            totalPeriods = periods.size,
            averageCycleLength = if (cycleLengths.isNotEmpty()) cycleLengths.average() else null,
            averagePeriodDuration = if (durations.isNotEmpty()) durations.average() else null,
            shortestCycle = cycleLengths.minOrNull(),
            longestCycle = cycleLengths.maxOrNull(),
            lastPeriodDate = periods.firstOrNull()?.startDate
        )
    }
}