package com.example.ui.state

import kotlin.math.ceil

enum class PoultryGrowthStage(
    val label: String,
    val shortLabel: String,
    val weekRange: String,
    val gramsPerBirdPerDay: Int,
    val crudeProteinPercent: Int,
    val feedSpecLabel: String
) {
    STARTER(
        label = "Starter (0–2 wks)",
        shortLabel = "Starter",
        weekRange = "0–2 weeks",
        gramsPerBirdPerDay = 42,
        crudeProteinPercent = 22,
        feedSpecLabel = "22% CP Starter Mash / Crumble"
    ),
    GROWER(
        label = "Grower (3–5 wks)",
        shortLabel = "Grower",
        weekRange = "3–5 weeks",
        gramsPerBirdPerDay = 95,
        crudeProteinPercent = 19,
        feedSpecLabel = "19% CP Grower Pellet"
    ),
    FINISHER(
        label = "Finisher (6+ wks)",
        shortLabel = "Finisher",
        weekRange = "6–8 weeks",
        gramsPerBirdPerDay = 145,
        crudeProteinPercent = 18,
        feedSpecLabel = "18% CP Broiler Finisher"
    ),
    LAYER_PULLET(
        label = "Pullet (9–18 wks)",
        shortLabel = "Pullet",
        weekRange = "9–18 weeks",
        gramsPerBirdPerDay = 78,
        crudeProteinPercent = 16,
        feedSpecLabel = "16% CP Pullet Developer"
    ),
    LAYER_PEAK(
        label = "Peak Layer (19+ wks)",
        shortLabel = "Peak Layer",
        weekRange = "19+ weeks",
        gramsPerBirdPerDay = 120,
        crudeProteinPercent = 17,
        feedSpecLabel = "17% CP Layer Mash (Calcium enriched)"
    )
}

data class PoultryFeedEstimate(
    val birdCount: Int = 1840,
    val growthStage: PoultryGrowthStage = PoultryGrowthStage.GROWER,
    val daysHorizon: Int = 7,
    val gramsPerBirdPerDay: Int = 95,
    val dailyFeedKg: Double = 174.8,
    val weeklyFeedKg: Double = 1223.6,
    val horizonFeedKg: Double = 1223.6,
    val bags25Kg: Int = 49,
    val bags50Kg: Int = 25,
    val dailyWaterLiters: Double = 349.6,
    val recommendedFeedSpec: String = "19% CP Grower Pellet"
)

object PoultryFeedCalculator {
    fun calculate(
        birdCount: Int,
        growthStage: PoultryGrowthStage,
        daysHorizon: Int = 7
    ): PoultryFeedEstimate {
        val safeBirds = birdCount.coerceAtLeast(0)
        val safeDays = daysHorizon.coerceIn(1, 365)
        val gramsPerBird = growthStage.gramsPerBirdPerDay

        val dailyKg = (safeBirds.toDouble() * gramsPerBird) / 1000.0
        val weeklyKg = dailyKg * 7.0
        val horizonKg = dailyKg * safeDays
        val bags25 = if (horizonKg <= 0.0) 0 else ceil(horizonKg / 25.0).toInt()
        val bags50 = if (horizonKg <= 0.0) 0 else ceil(horizonKg / 50.0).toInt()
        // Standard poultry hydration ratio is ~2.0 L water per 1 kg dry feed at tropical ambient temperatures
        val waterLiters = dailyKg * 2.0

        return PoultryFeedEstimate(
            birdCount = safeBirds,
            growthStage = growthStage,
            daysHorizon = safeDays,
            gramsPerBirdPerDay = gramsPerBird,
            dailyFeedKg = dailyKg,
            weeklyFeedKg = weeklyKg,
            horizonFeedKg = horizonKg,
            bags25Kg = bags25,
            bags50Kg = bags50,
            dailyWaterLiters = waterLiters,
            recommendedFeedSpec = growthStage.feedSpecLabel
        )
    }
}
