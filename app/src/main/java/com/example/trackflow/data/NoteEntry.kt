package com.example.trackflow.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate
import java.util.UUID

@Entity(tableName = "notes")
data class NoteEntry(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val date: LocalDate,
    val text: String
) {
    fun toMap(): Map<String, Any?> = mapOf(
        "id" to id,
        "date" to date.toString(),
        "text" to text
    )

    companion object {
        fun fromMap(map: Map<String, Any>): NoteEntry {
            return NoteEntry(
                id = map["id"] as? String ?: UUID.randomUUID().toString(),
                date = LocalDate.parse(map["date"] as String),
                text = map["text"] as String
            )
        }
    }
}