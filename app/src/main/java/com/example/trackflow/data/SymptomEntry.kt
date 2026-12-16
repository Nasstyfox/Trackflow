package com.example.trackflow.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate
import java.util.UUID

@Entity(tableName = "symptoms")
data class SymptomEntry(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val date: LocalDate,
    val name: String,
    val intensity: String? = null,
    val custom: Boolean = false
) {
    fun toMap(): Map<String, Any?> = mapOf(
        "id" to id,
        "date" to date.toString(),
        "name" to name,
        "intensity" to intensity,
        "custom" to custom
    )

    companion object {
        fun fromMap(map: Map<String, Any>): SymptomEntry {
            return SymptomEntry(
                id = map["id"] as? String ?: UUID.randomUUID().toString(),
                date = LocalDate.parse(map["date"] as String),
                name = map["name"] as String,
                intensity = map["intensity"] as? String,
                custom = map["custom"] as? Boolean ?: false
            )
        }
    }
}