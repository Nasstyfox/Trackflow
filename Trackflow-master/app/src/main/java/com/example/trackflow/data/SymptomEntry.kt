package com.example.trackflow.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "symptoms")
data class SymptomEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val date: LocalDate,
    val name: String,               // e.g., "Cramps", "Headache"
    val intensity: String? = null,  // "light", "medium", "heavy" (optional)
    val custom: Boolean = false     // true if user-created
)