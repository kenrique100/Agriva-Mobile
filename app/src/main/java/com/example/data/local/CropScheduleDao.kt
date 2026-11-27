package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CropScheduleDao {

    @Transaction
    @Query("SELECT * FROM crop_cycle_schedules ORDER BY expectedHarvestDateIso ASC, cycleId DESC")
    fun observeAllCropCycleDetails(): Flow<List<CropCycleWithDetails>>

    @Transaction
    @Query(
        """
        SELECT * FROM crop_cycle_schedules
        WHERE expectedHarvestDateIso BETWEEN :startDateIso AND :endDateIso
        ORDER BY expectedHarvestDateIso ASC
        """
    )
    fun observeUpcomingHarvests(
        startDateIso: String,
        endDateIso: String
    ): Flow<List<CropCycleWithDetails>>

    @Query("SELECT * FROM crop_varieties ORDER BY cropName ASC")
    fun observeCropVarieties(): Flow<List<CropVarietyEntity>>

    @Query("SELECT COALESCE(SUM(expectedYieldKg), 0.0) FROM crop_cycle_schedules WHERE cycleStatus != 'Harvested'")
    fun observeTotalPendingExpectedYieldKg(): Flow<Double>

    @Query("SELECT COUNT(*) FROM crop_varieties")
    suspend fun varietyCount(): Int

    @Query("SELECT COUNT(*) FROM crop_cycle_schedules")
    suspend fun scheduleCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVariety(variety: CropVarietyEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVarieties(varieties: List<CropVarietyEntity>): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCycleSchedule(schedule: CropCycleScheduleEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCycleSchedules(schedules: List<CropCycleScheduleEntity>): List<Long>

    @Update
    suspend fun updateCycleSchedule(schedule: CropCycleScheduleEntity)

    @Query(
        """
        UPDATE crop_cycle_schedules
        SET cycleStatus = 'Harvested',
            actualHarvestDateIso = :actualHarvestDateIso,
            actualYieldKg = :actualYieldKg,
            updatedAtMillis = :updatedAtMillis
        WHERE cycleId = :cycleId
        """
    )
    suspend fun markCycleHarvested(
        cycleId: Long,
        actualHarvestDateIso: String,
        actualYieldKg: Double,
        updatedAtMillis: Long = System.currentTimeMillis()
    )

    @Query(
        """
        UPDATE crop_cycle_schedules
        SET expectedYieldKg = :expectedYieldKg,
            cycleStatus = :cycleStatus,
            updatedAtMillis = :updatedAtMillis
        WHERE cycleId = :cycleId
        """
    )
    suspend fun updateCycleExpectedYieldAndStatus(
        cycleId: Long,
        expectedYieldKg: Double,
        cycleStatus: String,
        updatedAtMillis: Long = System.currentTimeMillis()
    )

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertYieldObservation(observation: CropYieldObservationEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertYieldObservations(observations: List<CropYieldObservationEntity>)

    @Query("DELETE FROM crop_cycle_schedules WHERE cycleId = :cycleId")
    suspend fun deleteCycleById(cycleId: Long)
}
