package com.example.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Entity(
    tableName = "crop_varieties",
    indices = [
        Index(value = ["varietyCode"], unique = true)
    ]
)
data class CropVarietyEntity(
    @PrimaryKey(autoGenerate = true) val varietyId: Long = 0,
    val cropName: String,
    val varietyCode: String,
    val defaultMaturityDays: Int,
    val baselineYieldKgPerHa: Double
)

@Entity(
    tableName = "crop_cycle_schedules",
    foreignKeys = [
        ForeignKey(
            entity = CropVarietyEntity::class,
            parentColumns = ["varietyId"],
            childColumns = ["varietyId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["varietyId"]),
        Index(value = ["cycleCode"], unique = true),
        Index(value = ["plantingDateIso"]),
        Index(value = ["expectedHarvestDateIso"]),
        Index(value = ["cycleStatus"])
    ]
)
data class CropCycleScheduleEntity(
    @PrimaryKey(autoGenerate = true) val cycleId: Long = 0,
    val varietyId: Long,
    val cycleCode: String,
    val fieldName: String,
    val areaHectares: Double,
    val plantingDateIso: String,
    val expectedHarvestDateIso: String,
    val actualHarvestDateIso: String? = null,
    val expectedYieldKg: Double,
    val actualYieldKg: Double? = null,
    val cycleStatus: String, // "Planted", "Growing", "Harvested"
    val notes: String = "",
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "crop_yield_observations",
    foreignKeys = [
        ForeignKey(
            entity = CropCycleScheduleEntity::class,
            parentColumns = ["cycleId"],
            childColumns = ["cycleId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["cycleId"]),
        Index(value = ["recordedDateIso"])
    ]
)
data class CropYieldObservationEntity(
    @PrimaryKey(autoGenerate = true) val observationId: Long = 0,
    val cycleId: Long,
    val recordedDateIso: String,
    val projectedYieldKg: Double,
    val growthProgressPercent: Int,
    val observationNote: String
)

data class CropCycleWithDetails(
    @Embedded val schedule: CropCycleScheduleEntity,
    @Relation(
        parentColumn = "varietyId",
        entityColumn = "varietyId"
    )
    val variety: CropVarietyEntity?,
    @Relation(
        parentColumn = "cycleId",
        entityColumn = "cycleId"
    )
    val observations: List<CropYieldObservationEntity> = emptyList()
)

object CropDateUtils {
    private val isoFormat: SimpleDateFormat
        get() = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }

    fun todayIso(): String = isoFormat.format(Calendar.getInstance().time)

    fun addDaysIso(startDateIso: String, days: Int): String {
        return try {
            val parsed = isoFormat.parse(startDateIso) ?: Calendar.getInstance().time
            val cal = Calendar.getInstance().apply {
                time = parsed
                add(Calendar.DAY_OF_YEAR, days)
            }
            isoFormat.format(cal.time)
        } catch (_: Exception) {
            startDateIso
        }
    }

    fun isValidIsoDate(dateIso: String): Boolean {
        if (!Regex("""\d{4}-\d{2}-\d{2}""").matches(dateIso.trim())) return false
        return try {
            isoFormat.parse(dateIso.trim()) != null
        } catch (_: Exception) {
            false
        }
    }
}
