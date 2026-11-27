package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AgrivaDatabase
import com.example.data.local.CropDateUtils
import com.example.data.local.LocalCropScheduleRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CropScheduleRoomTest {

    private lateinit var db: AgrivaDatabase
    private lateinit var repository: LocalCropScheduleRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AgrivaDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = LocalCropScheduleRepository(db.cropScheduleDao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun seedsVarietiesAndTracksPlantingHarvestAndExpectedYields() = runTest {
        repository.ensureSeeded()

        val varieties = repository.cropVarieties.first()
        val schedules = repository.cropCycleDetails.first()

        assertEquals(4, varieties.size)
        assertEquals(3, schedules.size)

        val pendingYieldKg = repository.totalPendingExpectedYieldKg.first()
        // 52,500 (Maize) + 148,000 (Cassava); Soybeans is already Harvested
        assertEquals(200_500.0, pendingYieldKg, 0.01)

        val upcoming = repository.observeUpcomingHarvests("2026-12-01", "2026-12-31").first()
        assertEquals(1, upcoming.size)
        assertEquals("Maize", upcoming.first().variety?.cropName)
        assertEquals("2026-08-12", upcoming.first().schedule.plantingDateIso)
        assertEquals("2026-12-20", upcoming.first().schedule.expectedHarvestDateIso)
    }

    @Test
    fun createsUpdatesAndHarvestsCropCycleAcrossRelationalTables() = runTest {
        repository.ensureSeeded()
        val plantain = repository.cropVarieties.first().first { it.cropName == "Plantain" }

        val plantingDate = "2026-11-27"
        val harvestDate = CropDateUtils.addDaysIso(plantingDate, plantain.defaultMaturityDays)
        val createdId = repository.createCropCycleSchedule(
            varietyId = plantain.varietyId,
            fieldName = "Field E – Valley Plot",
            areaHectares = 3.0,
            plantingDateIso = plantingDate,
            expectedHarvestDateIso = harvestDate,
            expectedYieldKg = 42_000.0,
            notes = "Mulched suckers at 2m spacing"
        )

        val createdDetail = repository.cropCycleDetails.first().first { it.schedule.cycleId == createdId }
        assertEquals("Planted", createdDetail.schedule.cycleStatus)
        assertEquals(42_000.0, createdDetail.schedule.expectedYieldKg, 0.01)
        assertEquals(1, createdDetail.observations.size)

        repository.logYieldProjection(
            cycle = createdDetail.schedule,
            projectedYieldKg = 44_500.0,
            progressPercent = 55,
            note = "Strong bunch emergence"
        )
        val updated = repository.cropCycleDetails.first().first { it.schedule.cycleId == createdId }
        assertEquals("Growing", updated.schedule.cycleStatus)
        assertEquals(44_500.0, updated.schedule.expectedYieldKg, 0.01)
        assertEquals(2, updated.observations.size)

        repository.recordActualHarvest(
            cycleId = createdId,
            actualHarvestDateIso = harvestDate,
            actualYieldKg = 43_800.0
        )
        val harvested = repository.cropCycleDetails.first().first { it.schedule.cycleId == createdId }
        assertEquals("Harvested", harvested.schedule.cycleStatus)
        assertNotNull(harvested.schedule.actualHarvestDateIso)
        assertEquals(43_800.0, harvested.schedule.actualYieldKg ?: 0.0, 0.01)
        assertEquals(3, harvested.observations.size)

        repository.deleteCropCycle(createdId)
        val remaining = repository.cropCycleDetails.first()
        assertTrue(remaining.none { it.schedule.cycleId == createdId })
    }
}
