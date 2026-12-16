package com.example.trackflow.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate
import java.util.UUID

@Entity(tableName = "moods")
data class MoodEntry(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val date: LocalDate,
    val mood: String
) {
    fun toMap(): Map<String, Any?> = mapOf(
        "id" to id,
        "date" to date.toString(),
        "mood" to mood
    )

    companion object {
        fun fromMap(map: Map<String, Any>): MoodEntry {
            return MoodEntry(
                id = map["id"] as? String ?: UUID.randomUUID().toString(),
                date = LocalDate.parse(map["date"] as String),
                mood = map["mood"] as String
            )
        }
    }
}