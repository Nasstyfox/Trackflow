package com.example.trackflow.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface NoteDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: NoteEntry)

    @Update
    suspend fun update(note: NoteEntry)

    @Delete
    suspend fun delete(note: NoteEntry)

    @Query("SELECT * FROM notes WHERE date = :date")
    suspend fun getNoteForDate(date: LocalDate): NoteEntry?

    @Query("SELECT * FROM notes WHERE date BETWEEN :start AND :end")
    suspend fun getNotesInRange(start: LocalDate, end: LocalDate): List<NoteEntry>

    @Query("SELECT * FROM notes WHERE date = :date")
    fun getNoteForDateFlow(date: LocalDate): Flow<NoteEntry?>

    @Query("SELECT * FROM notes ORDER BY date DESC")
    fun getAllNotes(): Flow<List<NoteEntry>>
}