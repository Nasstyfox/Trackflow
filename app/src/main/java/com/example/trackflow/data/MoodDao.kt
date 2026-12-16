package com.example.trackflow.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface MoodDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(mood: MoodEntry)

    @Update
    suspend fun update(mood: MoodEntry)

    @Delete
    suspend fun delete(mood: MoodEntry)

    @Query("SELECT * FROM moods WHERE date = :date")
    suspend fun getMoodForDate(date: LocalDate): MoodEntry?

    @Query("SELECT * FROM moods WHERE date BETWEEN :start AND :end")
    suspend fun getMoodsInRange(start: LocalDate, end: LocalDate): List<MoodEntry>

    @Query("SELECT * FROM moods WHERE date = :date")
    fun getMoodForDateFlow(date: LocalDate): Flow<MoodEntry?>

    @Query("SELECT * FROM moods ORDER BY date DESC")
    fun getAllMoods(): Flow<List<MoodEntry>>
}