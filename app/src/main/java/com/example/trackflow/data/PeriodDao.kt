package com.example.trackflow.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface PeriodDao {
    @Query("SELECT * FROM periods ORDER BY startDate DESC")
    fun getAllPeriods(): Flow<List<PeriodEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(period: PeriodEntry)

    @Update
    suspend fun update(period: PeriodEntry)

    @Delete
    suspend fun delete(period: PeriodEntry)

    @Query("SELECT * FROM periods WHERE id = :id")
    suspend fun getPeriodById(id: String): PeriodEntry?

    @Query("SELECT * FROM periods ORDER BY startDate DESC LIMIT 1")
    suspend fun getLatestPeriod(): PeriodEntry?

    @Query("SELECT * FROM periods WHERE startDate <= :date AND (endDate IS NULL OR endDate >= :date) LIMIT 1")
    suspend fun getPeriodByDate(date: LocalDate): PeriodEntry?

    @Query("SELECT * FROM periods WHERE startDate < :date ORDER BY startDate DESC LIMIT 1")
    suspend fun getPreviousPeriod(date: LocalDate): PeriodEntry?
}