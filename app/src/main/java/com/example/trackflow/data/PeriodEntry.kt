package com.example.trackflow.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate
import java.util.UUID

@Entity(tableName = "periods")
data class PeriodEntry(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val startDate: LocalDate,
    val endDate: LocalDate? = null,
    val cycleLength: Int? = null,
    val periodDuration: Int? = null
) {
    fun toMap(): Map<String, Any?> = mapOf(
        "id" to id,
        "startDate" to startDate.toString(),
        "endDate" to endDate?.toString(),
        "cycleLength" to cycleLength,
        "periodDuration" to periodDuration
    )

    companion object {
        fun fromMap(map: Map<String, Any>): PeriodEntry {
            return PeriodEntry(
                id = map["id"] as? String ?: UUID.randomUUID().toString(),
                startDate = LocalDate.parse(map["startDate"] as String),
                endDate = (map["endDate"] as? String)?.let { LocalDate.parse(it) },
                cycleLength = (map["cycleLength"] as? Number)?.toInt(),
                periodDuration = (map["periodDuration"] as? Number)?.toInt()
            )
        }
    }
}