package com.example

import com.example.ui.state.PoultryFeedCalculator
import com.example.ui.state.PoultryGrowthStage
import org.junit.Assert.assertEquals
import org.junit.Test

class PoultryFeedCalculatorTest {

    @Test
    fun calculatesGrowerWeeklyFeedAndBagsAccurately() {
        val estimate = PoultryFeedCalculator.calculate(
            birdCount = 1840,
            growthStage = PoultryGrowthStage.GROWER,
            daysHorizon = 7
        )

        // 1840 * 95g / 1000 = 174.8 kg/day -> 1223.6 kg/week
        assertEquals(1840, estimate.birdCount)
        assertEquals(95, estimate.gramsPerBirdPerDay)
        assertEquals(174.8, estimate.dailyFeedKg, 0.001)
        assertEquals(1223.6, estimate.horizonFeedKg, 0.001)
        // ceil(1223.6 / 25) = 49, ceil(1223.6 / 50) = 25
        assertEquals(49, estimate.bags25Kg)
        assertEquals(25, estimate.bags50Kg)
        assertEquals(349.6, estimate.dailyWaterLiters, 0.001)
    }

    @Test
    fun calculatesStarterFinisherAndLayerStages() {
        val starter = PoultryFeedCalculator.calculate(1000, PoultryGrowthStage.STARTER, 14)
        assertEquals(42.0, starter.dailyFeedKg, 0.001)
        assertEquals(588.0, starter.horizonFeedKg, 0.001)
        assertEquals(12, starter.bags50Kg) // ceil(588 / 50) = 12

        val finisher = PoultryFeedCalculator.calculate(500, PoultryGrowthStage.FINISHER, 10)
        assertEquals(72.5, finisher.dailyFeedKg, 0.001)
        assertEquals(725.0, finisher.horizonFeedKg, 0.001)
        assertEquals(29, finisher.bags25Kg)
        assertEquals(15, finisher.bags50Kg)

        val peakLayer = PoultryFeedCalculator.calculate(1200, PoultryGrowthStage.LAYER_PEAK, 1)
        assertEquals(144.0, peakLayer.dailyFeedKg, 0.001)
        assertEquals(6, peakLayer.bags25Kg)
        assertEquals(3, peakLayer.bags50Kg)
    }

    @Test
    fun handlesZeroAndNegativeInputsSafely() {
        val zeroBirds = PoultryFeedCalculator.calculate(-25, PoultryGrowthStage.LAYER_PULLET, 0)
        assertEquals(0, zeroBirds.birdCount)
        assertEquals(1, zeroBirds.daysHorizon)
        assertEquals(0.0, zeroBirds.dailyFeedKg, 0.001)
        assertEquals(0, zeroBirds.bags25Kg)
        assertEquals(0, zeroBirds.bags50Kg)
        assertEquals(0.0, zeroBirds.dailyWaterLiters, 0.001)
    }
}
