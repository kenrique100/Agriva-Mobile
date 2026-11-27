package com.example.data.local

import kotlinx.coroutines.flow.Flow

class LocalCropScheduleRepository(
    private val dao: CropScheduleDao
) {
    val cropCycleDetails: Flow<List<CropCycleWithDetails>> = dao.observeAllCropCycleDetails()
    val cropVarieties: Flow<List<CropVarietyEntity>> = dao.observeCropVarieties()
    val totalPendingExpectedYieldKg: Flow<Double> = dao.observeTotalPendingExpectedYieldKg()

    fun observeUpcomingHarvests(startDateIso: String, endDateIso: String): Flow<List<CropCycleWithDetails>> =
        dao.observeUpcomingHarvests(startDateIso, endDateIso)

    suspend fun ensureSeeded() {
        if (dao.varietyCount() == 0) {
            val varietyIds = dao.insertVarieties(
                listOf(
                    CropVarietyEntity(
                        cropName = "Maize",
                        varietyCode = "CMS-8704",
                        defaultMaturityDays = 130,
                        baselineYieldKgPerHa = 4200.0
                    ),
                    CropVarietyEntity(
                        cropName = "Cassava",
                        varietyCode = "TMS-98/0505",
                        defaultMaturityDays = 195,
                        baselineYieldKgPerHa = 18500.0
                    ),
                    CropVarietyEntity(
                        cropName = "Soybeans",
                        varietyCode = "TGX-1904",
                        defaultMaturityDays = 105,
                        baselineYieldKgPerHa = 2400.0
                    ),
                    CropVarietyEntity(
                        cropName = "Plantain",
                        varietyCode = "FHIA-21",
                        defaultMaturityDays = 270,
                        baselineYieldKgPerHa = 14000.0
                    )
                )
            )
            if (dao.scheduleCount() == 0 && varietyIds.size >= 3) {
                val maizeId = varietyIds[0]
                val cassavaId = varietyIds[1]
                val soyId = varietyIds[2]
                val scheduleIds = dao.insertCycleSchedules(
                    listOf(
                        CropCycleScheduleEntity(
                            varietyId = maizeId,
                            cycleCode = "CC-2026-01",
                            fieldName = "Field B – North Ridge",
                            areaHectares = 12.5,
                            plantingDateIso = "2026-08-12",
                            expectedHarvestDateIso = "2026-12-20",
                            expectedYieldKg = 52_500.0,
                            cycleStatus = "Growing",
                            notes = "Top-dressed with urea; cob filling on schedule."
                        ),
                        CropCycleScheduleEntity(
                            varietyId = cassavaId,
                            cycleCode = "CC-2026-02",
                            fieldName = "Field A – Clay Loam",
                            areaHectares = 8.0,
                            plantingDateIso = "2026-09-02",
                            expectedHarvestDateIso = "2027-03-15",
                            expectedYieldKg = 148_000.0,
                            cycleStatus = "Planted",
                            notes = "High-density ridge spacing (1m x 1m)."
                        ),
                        CropCycleScheduleEntity(
                            varietyId = soyId,
                            cycleCode = "CC-2026-03",
                            fieldName = "Field D – East Slope",
                            areaHectares = 6.0,
                            plantingDateIso = "2026-07-05",
                            expectedHarvestDateIso = "2026-10-18",
                            actualHarvestDateIso = "2026-10-20",
                            expectedYieldKg = 14_400.0,
                            actualYieldKg = 15_120.0,
                            cycleStatus = "Harvested",
                            notes = "Dry pods threshed and bagged at 11% moisture."
                        )
                    )
                )
                if (scheduleIds.isNotEmpty()) {
                    dao.insertYieldObservations(
                        listOf(
                            CropYieldObservationEntity(
                                cycleId = scheduleIds[0],
                                recordedDateIso = "2026-11-15",
                                projectedYieldKg = 52_500.0,
                                growthProgressPercent = 78,
                                observationNote = "Uniform tassel density across Field B."
                            )
                        )
                    )
                }
            }
        }
    }

    suspend fun createCropCycleSchedule(
        varietyId: Long,
        fieldName: String,
        areaHectares: Double,
        plantingDateIso: String,
        expectedHarvestDateIso: String,
        expectedYieldKg: Double,
        notes: String = ""
    ): Long {
        val nextNum = dao.scheduleCount() + 1
        val code = "CC-2026-${nextNum.toString().padStart(2, '0')}-${System.currentTimeMillis() % 100}"
        val scheduleId = dao.insertCycleSchedule(
            CropCycleScheduleEntity(
                varietyId = varietyId,
                cycleCode = code,
                fieldName = fieldName.trim(),
                areaHectares = areaHectares.coerceAtLeast(0.1),
                plantingDateIso = plantingDateIso.trim(),
                expectedHarvestDateIso = expectedHarvestDateIso.trim(),
                expectedYieldKg = expectedYieldKg.coerceAtLeast(1.0),
                cycleStatus = "Planted",
                notes = notes.trim()
            )
        )
        dao.insertYieldObservation(
            CropYieldObservationEntity(
                cycleId = scheduleId,
                recordedDateIso = plantingDateIso.trim(),
                projectedYieldKg = expectedYieldKg.coerceAtLeast(1.0),
                growthProgressPercent = 5,
                observationNote = "Initial planting & baseline yield target logged."
            )
        )
        return scheduleId
    }

    suspend fun logYieldProjection(
        cycle: CropCycleScheduleEntity,
        projectedYieldKg: Double,
        progressPercent: Int,
        note: String
    ) {
        val clampedProgress = progressPercent.coerceIn(0, 100)
        val nextStatus = when {
            cycle.cycleStatus == "Harvested" -> "Harvested"
            clampedProgress >= 25 -> "Growing"
            else -> "Planted"
        }
        dao.updateCycleExpectedYieldAndStatus(
            cycleId = cycle.cycleId,
            expectedYieldKg = projectedYieldKg.coerceAtLeast(1.0),
            cycleStatus = nextStatus
        )
        dao.insertYieldObservation(
            CropYieldObservationEntity(
                cycleId = cycle.cycleId,
                recordedDateIso = CropDateUtils.todayIso(),
                projectedYieldKg = projectedYieldKg.coerceAtLeast(1.0),
                growthProgressPercent = clampedProgress,
                observationNote = note.trim().ifBlank { "Field yield check recorded." }
            )
        )
    }

    suspend fun recordActualHarvest(
        cycleId: Long,
        actualHarvestDateIso: String,
        actualYieldKg: Double
    ) {
        dao.markCycleHarvested(
            cycleId = cycleId,
            actualHarvestDateIso = actualHarvestDateIso.trim(),
            actualYieldKg = actualYieldKg.coerceAtLeast(0.0)
        )
        dao.insertYieldObservation(
            CropYieldObservationEntity(
                cycleId = cycleId,
                recordedDateIso = actualHarvestDateIso.trim(),
                projectedYieldKg = actualYieldKg.coerceAtLeast(0.0),
                growthProgressPercent = 100,
                observationNote = "Actual harvest completed ($actualYieldKg kg)."
            )
        )
    }

    suspend fun deleteCropCycle(cycleId: Long) = dao.deleteCycleById(cycleId)
}
