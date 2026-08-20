package com.example.trackflow.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface SymptomDao {
    @Insert
    suspend fun insert(symptom: SymptomEntry)

    @Update
    suspend fun update(symptom: SymptomEntry)

    @Delete
    suspend fun delete(symptom: SymptomEntry)

    @Query("SELECT * FROM symptoms WHERE date = :date")
    suspend fun getSymptomsForDate(date: LocalDate): List<SymptomEntry>

    @Query("SELECT * FROM symptoms WHERE date BETWEEN :start AND :end")
    suspend fun getSymptomsInRange(start: LocalDate, end: LocalDate): List<SymptomEntry>

    @Query("SELECT * FROM symptoms WHERE date = :date")
    fun getSymptomsForDateFlow(date: LocalDate): Flow<List<SymptomEntry>>

    @Query("SELECT * FROM symptoms ORDER BY date DESC")
    fun getAllSymptoms(): Flow<List<SymptomEntry>>

    // Optional: get distinct symptom names for autocomplete
    @Query("SELECT DISTINCT name FROM symptoms")
    suspend fun getAllSymptomNames(): List<String>
}