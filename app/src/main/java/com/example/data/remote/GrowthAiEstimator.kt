package com.example.data.remote

import android.util.Log
import com.example.ui.state.PoultryGrowthStage
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "GrowthAiEstimator"

data class GrowthAiEstimate(
    val speciesCategory: String,
    val summary: String,
    val estimatedCurrentAvgWeightGrams: Int,
    val projectedHarvestWeightGrams: Int,
    val estimatedDaysToTarget: Int,
    val expectedGrowthPercentNext14Days: Int,
    val projectedFeedConversionRatio: Double,
    val recommendedDailyRationNote: String,
    val keyActions: List<String>
)

sealed interface GrowthAiState {
    data object Idle : GrowthAiState
    data class Loading(val speciesCategory: String, val subjectLabel: String) : GrowthAiState
    data class Success(
        val speciesCategory: String,
        val subjectLabel: String,
        val estimate: GrowthAiEstimate
    ) : GrowthAiState
    data class Error(val message: String) : GrowthAiState
}

class GrowthAiEstimator {
    private val growthSchema = Schema.obj(
        properties = mapOf(
            "speciesCategory" to Schema.enumeration(
                values = listOf("Poultry", "Fishery"),
                description = "Animal sector being estimated"
            ),
            "summary" to Schema.string(
                description = "Concise 1-2 sentence growth projection based on count, stage/weight, and tropical integrated farm conditions"
            ),
            "estimatedCurrentAvgWeightGrams" to Schema.integer(
                description = "Estimated current average weight per bird or fish in grams"
            ),
            "projectedHarvestWeightGrams" to Schema.integer(
                description = "Projected target harvest or maturity weight in grams"
            ),
            "estimatedDaysToTarget" to Schema.integer(
                description = "Estimated days remaining to reach target harvest weight or stage milestone"
            ),
            "expectedGrowthPercentNext14Days" to Schema.integer(
                description = "Expected percentage weight/cycle gain over the next 14 days (0-100)"
            ),
            "projectedFeedConversionRatio" to Schema.double(
                description = "Projected Feed Conversion Ratio (FCR), e.g. 1.72"
            ),
            "recommendedDailyRationNote" to Schema.string(
                description = "Practical daily feeding and ration schedule advice"
            ),
            "keyActions" to Schema.array(
                items = Schema.string(),
                description = "3 concise operational recommendations for growth optimization"
            )
        )
    )

    private val model by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = growthSchema
            }
        )
    }

    suspend fun estimatePoultryGrowth(
        batchOrFlockLabel: String,
        birdCount: Int,
        growthStage: PoultryGrowthStage,
        ageDays: Int,
        observedAvgWeightGrams: Int?
    ): GrowthAiEstimate {
        val observedClause = observedAvgWeightGrams?.let { "Observed average bird weight: $it g." }
            ?: "Observed average weight not measured yet; estimate from age and stage."
        val prompt = """
            You are an agronomic livestock advisor for Agriva Integrated Farm in Central Africa (Cameroon).
            Estimate poultry growth metrics for the following flock:
            - Flock/Batch: $batchOrFlockLabel
            - Bird count: $birdCount birds
            - Growth stage: ${growthStage.label} (${growthStage.feedSpecLabel}, ~${growthStage.gramsPerBirdPerDay} g/bird/day)
            - Flock age: $ageDays days
            - $observedClause
            Provide realistic FCR, current average weight in grams, target market/stage weight in grams, days remaining to target, 14-day growth percentage, daily ration advice, and 3 concise farm actions.
        """.trimIndent()

        return runStructuredEstimation(prompt, expectedCategory = "Poultry")
    }

    suspend fun estimateFishGrowth(
        pondName: String,
        species: String,
        fishCount: Int,
        currentProgressPercent: Int,
        currentAvgWeightGrams: Int,
        targetWeightGrams: Int
    ): GrowthAiEstimate {
        val prompt = """
            You are an aquaculture growth advisor for Agriva Integrated Farm in Central Africa (Cameroon).
            Estimate fish pond growth trajectory for:
            - Pond: $pondName
            - Species: $species
            - Stock count: $fishCount fish
            - Current cycle completion: $currentProgressPercent%
            - Current average weight: $currentAvgWeightGrams g
            - Target harvest weight: $targetWeightGrams g
            Provide realistic aquaculture FCR, days remaining to reach target weight, 14-day growth gain percentage, daily ration advice (water temperature/oxygen aware), and 3 concise pond management actions.
        """.trimIndent()

        return runStructuredEstimation(prompt, expectedCategory = "Fishery")
    }

    private suspend fun runStructuredEstimation(
        prompt: String,
        expectedCategory: String
    ): GrowthAiEstimate {
        try {
            val response = withTimeout(60_000L) {
                model.generateContent(prompt)
            }
            val jsonString = response.text
                ?: throw IllegalStateException("AI model returned an empty response.")
            val json = JSONObject(jsonString)

            val actionsArray = json.optJSONArray("keyActions")
            val actions = if (actionsArray != null) {
                (0 until actionsArray.length()).mapNotNull { idx ->
                    actionsArray.optString(idx).takeIf { it.isNotBlank() }
                }
            } else {
                emptyList()
            }

            return GrowthAiEstimate(
                speciesCategory = json.optString("speciesCategory", expectedCategory),
                summary = json.optString("summary", "Growth projection generated."),
                estimatedCurrentAvgWeightGrams = json.optInt("estimatedCurrentAvgWeightGrams", 0).coerceAtLeast(1),
                projectedHarvestWeightGrams = json.optInt("projectedHarvestWeightGrams", 0).coerceAtLeast(1),
                estimatedDaysToTarget = json.optInt("estimatedDaysToTarget", 14).coerceAtLeast(0),
                expectedGrowthPercentNext14Days = json.optInt("expectedGrowthPercentNext14Days", 15).coerceIn(0, 100),
                projectedFeedConversionRatio = json.optDouble("projectedFeedConversionRatio", 1.7).coerceAtLeast(0.5),
                recommendedDailyRationNote = json.optString("recommendedDailyRationNote", ""),
                keyActions = actions
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI growth estimation timed out", e)
            throw IllegalStateException("AI growth estimation timed out after 60 seconds. Please retry.", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Firebase AI growth estimation failed", e)
            throw e
        }
    }
}
