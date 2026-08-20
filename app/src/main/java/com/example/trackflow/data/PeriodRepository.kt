package com.example.trackflow.data

import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.roundToInt

data class Prediction(
    val nextPeriodDate: LocalDate?,
    val avgCycleLength: Double?,
    val avgPeriodDuration: Double?,
    val daysUntilNextPeriod: Long?,
    val confidence: String,
    val message: String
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
    private val noteDao: NoteDao
) {

    fun getAllPeriods(): Flow<List<PeriodEntry>> = periodDao.getAllPeriods()

    suspend fun insertPeriod(period: PeriodEntry) {
        val previous = periodDao.getPreviousPeriod(period.startDate)
        val cycleLength = previous?.let {
            ChronoUnit.DAYS.between(it.startDate, period.startDate).toInt()
        }
        val duration = period.endDate?.let {
            ChronoUnit.DAYS.between(period.startDate, it).toInt() + 1
        }
        periodDao.insert(period.copy(cycleLength = cycleLength, periodDuration = duration))
    }

    suspend fun updatePeriod(period: PeriodEntry) {
        val duration = period.endDate?.let {
            ChronoUnit.DAYS.between(period.startDate, it).toInt() + 1
        }
        periodDao.update(period.copy(periodDuration = duration))
    }

    suspend fun deletePeriod(period: PeriodEntry) = periodDao.delete(period)

    // --- Symptoms ---
    suspend fun insertSymptom(symptom: SymptomEntry) = symptomDao.insert(symptom)
    suspend fun updateSymptom(symptom: SymptomEntry) = symptomDao.update(symptom)
    suspend fun deleteSymptom(symptom: SymptomEntry) = symptomDao.delete(symptom)
    suspend fun getSymptomsForDate(date: LocalDate): List<SymptomEntry> =
        symptomDao.getSymptomsForDate(date)
    fun getAllSymptoms(): Flow<List<SymptomEntry>> = symptomDao.getAllSymptoms()

    // --- Moods ---
    suspend fun insertMood(mood: MoodEntry) = moodDao.insert(mood)
    suspend fun updateMood(mood: MoodEntry) = moodDao.update(mood)
    suspend fun deleteMood(mood: MoodEntry) = moodDao.delete(mood)
    suspend fun getMoodForDate(date: LocalDate): MoodEntry? =
        moodDao.getMoodForDate(date)
    fun getAllMoods(): Flow<List<MoodEntry>> = moodDao.getAllMoods()

    // --- Notes ---
    suspend fun insertNote(note: NoteEntry) = noteDao.insert(note)
    suspend fun updateNote(note: NoteEntry) = noteDao.update(note)
    suspend fun deleteNote(note: NoteEntry) = noteDao.delete(note)
    suspend fun getNoteForDate(date: LocalDate): NoteEntry? =
        noteDao.getNoteForDate(date)
    fun getAllNotes(): Flow<List<NoteEntry>> = noteDao.getAllNotes()

    data class DayDetails(
        val date: LocalDate,
        val isPeriod: Boolean,
        val symptoms: List<SymptomEntry>,
        val mood: MoodEntry?,
        val note: NoteEntry?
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
            return Prediction(
                nextPeriodDate = null,
                avgCycleLength = null,
                avgPeriodDuration = null,
                daysUntilNextPeriod = null,
                confidence = "none",
                message = "Start tracking by logging your first period!"
            )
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
            daysUntil < 0 -> "Your period was expected ${-daysUntil} days ago"
            daysUntil == 0L -> "Your period is expected today"
            daysUntil == 1L -> "Your period is expected tomorrow"
            else -> "Your next period is predicted in $daysUntil days"
        }

        return Prediction(
            nextPeriodDate = predictedDate,
            avgCycleLength = avgCycle,
            avgPeriodDuration = avgDuration,
            daysUntilNextPeriod = daysUntil,
            confidence = confidence,
            message = message
        )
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