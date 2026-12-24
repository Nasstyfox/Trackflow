package com.example.trackflow.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

// Flow intensity for one day: "light", "medium" or "heavy"
@Entity(tableName = "flow")
data class FlowEntry(
    @PrimaryKey val date: LocalDate,
    val level: String
) {
    fun toMap(): Map<String, Any?> = mapOf("date" to date.toString(), "level" to level)

    companion object {
        fun fromMap(map: Map<String, Any>) =
            FlowEntry(LocalDate.parse(map["date"] as String), map["level"] as String)
    }
}

@Dao
interface FlowDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: FlowEntry)

    @Delete
    suspend fun delete(entry: FlowEntry)

    @Query("SELECT * FROM flow")
    fun getAll(): Flow<List<FlowEntry>>
}
