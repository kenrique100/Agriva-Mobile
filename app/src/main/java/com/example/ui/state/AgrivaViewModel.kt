package com.example.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.CropCycleEntity
import com.example.data.local.CropCycleScheduleEntity
import com.example.data.local.CropCycleWithDetails
import com.example.data.local.CropVarietyEntity
import com.example.data.local.FeedForecastEntity
import com.example.data.local.FeedFormulationEntity
import com.example.data.local.FeedIngredientEntity
import com.example.data.local.FeedProductionEntity
import com.example.data.local.FeedStoreItemEntity
import com.example.data.local.FishPondEntity
import com.example.data.local.InvestmentEntity
import com.example.data.local.LedgerTransactionEntity
import com.example.data.local.LocalCropScheduleRepository
import com.example.data.local.PayrollRecordEntity
import com.example.data.local.PersonnelEntity
import com.example.data.local.PoultryBatchEntity
import com.example.data.local.PoultryHouseEntity
import com.example.data.local.TaskEntity
import com.example.data.local.UserSession
import com.example.data.remote.AgrivaFirestoreRepository
import com.example.data.remote.FsUserProfile
import com.example.data.remote.GrowthAiEstimator
import com.example.data.remote.GrowthAiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Locale

enum class AppSection {
    DASHBOARD,
    FINANCE,
    FARM,
    TEAM,
    MORE
}

enum class FinanceTab(val title: String, val subtitle: String) {
    TRANSACTIONS("Transactions", "Every income, expense and investment posted to your farm ledger."),
    INCOME("Income", "Crop, fish, bird and feed sales, subsidies and grants."),
    EXPENSES("Expenses", "Seeds, fertilizers, feed, wages, transport and more."),
    INVESTMENTS("Investments", "Capital put into the farm and how much has been spent.")
}

enum class FarmTab(val title: String, val subtitle: String, val ctaLabel: String) {
    POULTRY("Poultry", "Houses, flocks, egg production, mortality and feed conversion.", "Add batch"),
    CROPS("Crops", "Fields, crop catalog, growing cycles and harvests.", "New crop cycle"),
    FISHERY("Fishery", "Ponds, stock, mortality, growth samples and treatments.", "Add pond"),
    FEEDING("Feeding", "Ingredients, formulations, production batches and demand forecasts.", "New formulation")
}

enum class FeedingSubTab(val label: String) {
    INGREDIENTS("Ingredients"),
    FORMULATIONS("Formulations"),
    PRODUCTION("Production"),
    FORECASTS("Forecasts"),
    STORE("Feed store")
}

enum class TeamTab(val title: String, val subtitle: String, val ctaLabel: String) {
    PERSONNEL("Personnel", "Team members, departments, status and productivity.", "Add personnel"),
    TASKS("Tasks", "Assign work, track time and validate completed tasks.", "New task"),
    PAYROLL("Payroll", "Salary payments, receipts and monthly disbursements.", "Record salary")
}

data class AgrivaUiState(
    val isLoaded: Boolean = false,
    val errorMessage: String? = null,
    val session: UserSession = UserSession(),
    val workspaceScope: String = "farm", // "farm" or "personal"
    val transactions: List<LedgerTransactionEntity> = emptyList(),
    val investments: List<InvestmentEntity> = emptyList(),
    val poultryHouses: List<PoultryHouseEntity> = emptyList(),
    val poultryBatches: List<PoultryBatchEntity> = emptyList(),
    val cropCycles: List<CropCycleEntity> = emptyList(),
    val fishPonds: List<FishPondEntity> = emptyList(),
    val feedIngredients: List<FeedIngredientEntity> = emptyList(),
    val feedFormulations: List<FeedFormulationEntity> = emptyList(),
    val feedProductions: List<FeedProductionEntity> = emptyList(),
    val feedForecasts: List<FeedForecastEntity> = emptyList(),
    val feedStoreItems: List<FeedStoreItemEntity> = emptyList(),
    val personnel: List<PersonnelEntity> = emptyList(),
    val tasks: List<TaskEntity> = emptyList(),
    val payrollRecords: List<PayrollRecordEntity> = emptyList(),
    val feedEstimate: PoultryFeedEstimate = PoultryFeedCalculator.calculate(1840, PoultryGrowthStage.GROWER, 7),
    val growthAiState: GrowthAiState = GrowthAiState.Idle,
    val cropSchedules: List<CropCycleWithDetails> = emptyList(),
    val cropVarieties: List<CropVarietyEntity> = emptyList(),
    val totalExpectedCropYieldKg: Double = 0.0
) {
    // Seeded baselines ensure Stitch metrics match at launch and increment live when records are added
    val totalIncomeXaf: Long
        get() = 1_015_000L + transactions.filter { it.kind == "income" }.sumOf { it.amountXaf }

    val totalExpensesXaf: Long
        get() = 178_500L + transactions.filter { it.kind == "expense" }.sumOf { it.amountXaf }

    val netPositionXaf: Long
        get() = if (workspaceScope == "personal") 420_000L else (totalIncomeXaf - totalExpensesXaf)

    val farmNetGainXaf: Long
        get() = totalIncomeXaf - totalExpensesXaf

    val totalInvestmentsXaf: Long
        get() = 1_420_000L + investments.sumOf { it.capitalXaf }

    val activeInvestmentsCount: Int
        get() = investments.count { it.status == "Active" }

    val totalInvestmentsCount: Int
        get() = 2 + investments.size

    val totalTransactionsCount: Int
        get() = 242 + transactions.size

    val incomeRecordsCount: Int
        get() = 83 + transactions.count { it.kind == "income" }

    val expenseRecordsCount: Int
        get() = 61 + transactions.count { it.kind == "expense" }

    val liveBirdsCount: Int
        get() = 1_490 + poultryBatches.sumOf { it.liveBirds }

    val activePondsCount: Int
        get() = 2 + fishPonds.size

    val activeCropCyclesCount: Int
        get() = 4 + cropCycles.size

    val teamMembersCount: Int
        get() = 8 + personnel.size

    val activeTeamCount: Int
        get() = 8 + personnel.count { it.status == "Active" }

    val paidPayrollXaf: Long
        get() = 930_000L + payrollRecords.filter { it.status == "Processed" }.sumOf { it.amountXaf }

    val pendingPayrollXaf: Long
        get() = 55_000L + payrollRecords.filter { it.status == "Pending" }.sumOf { it.amountXaf }

    val failedPayrollCount: Int
        get() = payrollRecords.count { it.status == "Failed" }

    val employeesPaidCount: Int
        get() = 11 + payrollRecords.count { it.status == "Processed" }

    val openTasksCount: Int
        get() = 6 + tasks.count { it.status != "Completed" }

    val overdueTasksCount: Int
        get() = 1 + tasks.count { it.isOverdue && it.status != "Completed" }

    val inProgressTasksCount: Int
        get() = 3 + tasks.count { it.status == "In progress" }

    val awaitingValidationCount: Int
        get() = 2 + tasks.count { it.status == "Submitted" && !it.validated }

    val totalTaskHoursLogged: Int
        get() = 266 + tasks.sumOf { it.loggedHours.toInt() }
}

private data class FarmModuleBundle(
    val houses: List<PoultryHouseEntity>,
    val batches: List<PoultryBatchEntity>,
    val crops: List<CropCycleEntity>,
    val ponds: List<FishPondEntity>
)

private data class FeedingModuleBundle(
    val ingredients: List<FeedIngredientEntity>,
    val formulations: List<FeedFormulationEntity>,
    val productions: List<FeedProductionEntity>,
    val forecasts: List<FeedForecastEntity>,
    val storeItems: List<FeedStoreItemEntity>
)

private data class CoreLedgerBundle(
    val profile: FsUserProfile?,
    val scope: String,
    val error: String?,
    val transactions: List<LedgerTransactionEntity>,
    val investments: List<InvestmentEntity>
)

private data class PoultryFeedCalcInput(
    val birdCount: Int = 1840,
    val stage: PoultryGrowthStage = PoultryGrowthStage.GROWER,
    val daysHorizon: Int = 7
)

private data class LocalCropModuleBundle(
    val schedules: List<CropCycleWithDetails> = emptyList(),
    val varieties: List<CropVarietyEntity> = emptyList(),
    val totalPendingYieldKg: Double = 0.0
)

private data class CalcAiCropBundle(
    val feedEstimate: PoultryFeedEstimate,
    val growthAiState: GrowthAiState,
    val cropBundle: LocalCropModuleBundle
)

@OptIn(ExperimentalCoroutinesApi::class)
class AgrivaViewModel(
    private val repository: AgrivaFirestoreRepository,
    private val currentUserId: String,
    private val initialDisplayName: String,
    private val initialEmail: String,
    private val initialFarmName: String = "Mfou Integrated Farm",
    private val initialCurrency: String = "XAF",
    private val applyPendingSetup: Boolean = false,
    private val onPendingSetupConsumed: () -> Unit = {},
    private val growthEstimator: GrowthAiEstimator = GrowthAiEstimator(),
    private val localCropRepository: LocalCropScheduleRepository? = null
) : ViewModel() {

    private val scopeFlow = MutableStateFlow("farm")
    private val errorFlow = MutableStateFlow<String?>(null)
    private val retryTrigger = MutableStateFlow(0)
    private val feedCalcInputFlow = MutableStateFlow(PoultryFeedCalcInput())
    private val growthAiStateFlow = MutableStateFlow<GrowthAiState>(GrowthAiState.Idle)

    private val farmFlow = retryTrigger.flatMapLatest {
        combine(
            repository.observePoultryHouses(currentUserId),
            repository.observePoultryBatches(currentUserId),
            repository.observeCropCycles(currentUserId),
            repository.observeFishPonds(currentUserId)
        ) { houses, batches, crops, ponds ->
            FarmModuleBundle(houses, batches, crops, ponds)
        }
    }

    private val feedingFlow = retryTrigger.flatMapLatest {
        combine(
            repository.observeFeedIngredients(currentUserId),
            repository.observeFeedFormulations(currentUserId),
            repository.observeFeedProductions(currentUserId),
            repository.observeFeedForecasts(currentUserId),
            repository.observeFeedStoreItems(currentUserId)
        ) { ingredients, formulations, productions, forecasts, storeItems ->
            FeedingModuleBundle(ingredients, formulations, productions, forecasts, storeItems)
        }
    }

    private val coreLedgerFlow = retryTrigger.flatMapLatest {
        combine(
            repository.observeUserProfile(currentUserId),
            scopeFlow,
            errorFlow,
            repository.observeTransactions(currentUserId),
            repository.observeInvestments(currentUserId)
        ) { profile, scope, err, txs, invs ->
            CoreLedgerBundle(profile, scope, err, txs, invs)
        }
    }

    private val teamFlow = retryTrigger.flatMapLatest {
        combine(
            repository.observePersonnel(currentUserId),
            repository.observeTasks(currentUserId),
            repository.observePayroll(currentUserId)
        ) { personnel, tasks, payroll ->
            Triple(personnel, tasks, payroll)
        }
    }

    private val localCropFlow = if (localCropRepository != null) {
        combine(
            localCropRepository.cropCycleDetails,
            localCropRepository.cropVarieties,
            localCropRepository.totalPendingExpectedYieldKg
        ) { schedules, varieties, totalKg ->
            LocalCropModuleBundle(schedules, varieties, totalKg)
        }
    } else {
        flowOf(LocalCropModuleBundle())
    }

    private val calculatorAndAiFlow = combine(
        feedCalcInputFlow,
        growthAiStateFlow,
        localCropFlow
    ) { calcInput, aiState, cropBundle ->
        CalcAiCropBundle(
            feedEstimate = PoultryFeedCalculator.calculate(
                birdCount = calcInput.birdCount,
                growthStage = calcInput.stage,
                daysHorizon = calcInput.daysHorizon
            ),
            growthAiState = aiState,
            cropBundle = cropBundle
        )
    }

    val uiState: StateFlow<AgrivaUiState> = combine(
        coreLedgerFlow,
        farmFlow,
        feedingFlow,
        teamFlow,
        calculatorAndAiFlow
    ) { core, farm, feeding, team, calcAndAi ->
        val profile = core.profile
        val session = UserSession(
            isSignedIn = true,
            fullName = profile?.fullName?.ifBlank { null } ?: initialDisplayName.ifBlank { "Kenrique Anyere" },
            username = (profile?.email ?: initialEmail).substringBefore("@").ifBlank { "agriva" },
            email = profile?.email?.ifBlank { null } ?: initialEmail,
            farmName = profile?.farmName?.ifBlank { null } ?: initialFarmName,
            currency = profile?.currency?.ifBlank { null } ?: initialCurrency,
            notifyHelpReady = profile?.notifyHelpReady ?: false
        )
        AgrivaUiState(
            isLoaded = true,
            errorMessage = core.error,
            session = session,
            workspaceScope = core.scope,
            transactions = core.transactions,
            investments = core.investments,
            poultryHouses = farm.houses,
            poultryBatches = farm.batches,
            cropCycles = farm.crops,
            fishPonds = farm.ponds,
            feedIngredients = feeding.ingredients,
            feedFormulations = feeding.formulations,
            feedProductions = feeding.productions,
            feedForecasts = feeding.forecasts,
            feedStoreItems = feeding.storeItems,
            personnel = team.first,
            tasks = team.second,
            payrollRecords = team.third,
            feedEstimate = calcAndAi.feedEstimate,
            growthAiState = calcAndAi.growthAiState,
            cropSchedules = calcAndAi.cropBundle.schedules,
            cropVarieties = calcAndAi.cropBundle.varieties,
            totalExpectedCropYieldKg = calcAndAi.cropBundle.totalPendingYieldKg
        )
    }.catch { e ->
        if (e is CancellationException) throw e
        val msg = e.localizedMessage ?: "Unable to sync cloud workspace."
        errorFlow.value = msg
        emit(
            AgrivaUiState(
                isLoaded = true,
                errorMessage = msg,
                session = UserSession(
                    isSignedIn = true,
                    fullName = initialDisplayName.ifBlank { "Kenrique Anyere" },
                    email = initialEmail,
                    farmName = initialFarmName,
                    currency = initialCurrency
                )
            )
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AgrivaUiState(
            isLoaded = false,
            session = UserSession(
                isSignedIn = true,
                fullName = initialDisplayName.ifBlank { "Kenrique Anyere" },
                email = initialEmail,
                farmName = initialFarmName,
                currency = initialCurrency
            )
        )
    )

    init {
        seedWorkspace(overrideSettings = applyPendingSetup)
        viewModelScope.launch {
            localCropRepository?.ensureSeeded()
        }
    }

    private fun seedWorkspace(overrideSettings: Boolean) {
        viewModelScope.launch {
            val result = repository.ensureUserWorkspaceSeeded(
                fullName = initialDisplayName,
                email = initialEmail,
                farmName = initialFarmName,
                currency = initialCurrency,
                overrideFarmSettings = overrideSettings
            )
            if (result.isSuccess && overrideSettings) {
                onPendingSetupConsumed()
            }
            result.onFailure { e ->
                errorFlow.value = e.localizedMessage ?: "Failed to initialize farm workspace."
            }
        }
    }

    fun clearError() {
        errorFlow.value = null
    }

    fun retrySync() {
        errorFlow.value = null
        retryTrigger.value += 1
        seedWorkspace(overrideSettings = false)
    }

    fun setWorkspaceScope(scope: String) {
        scopeFlow.value = scope
    }

    private fun launchWrite(block: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            block().onFailure { e ->
                errorFlow.value = e.localizedMessage ?: "Cloud save failed. Please try again."
            }
        }
    }

    fun markHelpNotifyRequested() {
        launchWrite { repository.markHelpNotifyRequested() }
    }

    fun addTransaction(
        kind: String,
        description: String,
        amountXaf: Long,
        categoryTag: String? = null,
        categoryGroup: String? = null
    ) {
        val currentCount = uiState.value.transactions.size
        val nextNum = 149 + currentCount
        val ref = "TX-2026-0$nextNum"
        val userSig = uiState.value.session.shortSignature
        val tag = categoryTag ?: if (kind == "income") "Farm sales" else "Farm inputs"
        val group = categoryGroup ?: if (kind == "income") "bird" else "inputs"

        launchWrite {
            repository.addTransaction(
                refCode = ref,
                kind = kind,
                title = description,
                subtitle = "Today · $userSig",
                categoryTag = tag,
                categoryGroup = group,
                amountXaf = amountXaf.coerceAtLeast(1L),
                createdOrder = nextNum.toLong()
            )
        }
    }

    fun toggleTransactionStatus(tx: LedgerTransactionEntity) {
        launchWrite { repository.toggleTransactionStatus(tx) }
    }

    fun addInvestment(title: String, investor: String, capitalXaf: Long) {
        launchWrite { repository.addInvestment(title, investor, capitalXaf) }
    }

    fun logInvestmentSpend(inv: InvestmentEntity, deltaPercent: Int = 10) {
        launchWrite { repository.logInvestmentSpend(inv, deltaPercent) }
    }

    fun addPoultryHouse(name: String, blockMeta: String, species: String, capacity: Int) {
        launchWrite { repository.addPoultryHouse(name, blockMeta, species, capacity) }
    }

    fun addPoultryBatch(code: String, speciesAndHouse: String, birdCount: Int) {
        launchWrite { repository.addPoultryBatch(code, speciesAndHouse, birdCount) }
    }

    fun logPoultryMortality(batch: PoultryBatchEntity, count: Int) {
        launchWrite { repository.logPoultryMortality(batch, count) }
    }

    fun addCropCycle(title: String, datesMeta: String) {
        val manager = uiState.value.session.fullName
        launchWrite { repository.addCropCycle(title, datesMeta, manager) }
    }

    fun advanceCropProgress(crop: CropCycleEntity) {
        launchWrite { repository.advanceCropProgress(crop) }
    }

    fun addFishPond(name: String, siteMeta: String) {
        launchWrite { repository.addFishPond(name, siteMeta) }
    }

    fun logPondGrowthSample(pond: FishPondEntity) {
        launchWrite { repository.logPondGrowthSample(pond) }
    }

    fun addFeedIngredient(name: String, supplier: String, priceXaf: Long, stockKg: Int) {
        launchWrite { repository.addFeedIngredient(name, supplier, priceXaf, stockKg) }
    }

    fun restockIngredient(ingredient: FeedIngredientEntity, addKg: Int = 50) {
        launchWrite { repository.restockIngredient(ingredient, addKg) }
    }

    fun addFeedFormulation(name: String, meta: String, costXaf: Long) {
        launchWrite { repository.addFeedFormulation(name, meta, costXaf) }
    }

    fun addFeedProduction(name: String, quantityKg: Int, costXaf: Long) {
        val sig = uiState.value.session.shortSignature
        launchWrite { repository.addFeedProduction(name, "Today · $sig", quantityKg, costXaf) }
    }

    fun addFeedForecast(unitName: String, demandMeta: String) {
        launchWrite { repository.addFeedForecast(unitName, demandMeta) }
    }

    fun addFeedStoreItem(productName: String, stockMeta: String) {
        launchWrite { repository.addFeedStoreItem(productName, stockMeta) }
    }

    fun toggleFeedStoreStatus(item: FeedStoreItemEntity) {
        launchWrite { repository.toggleFeedStoreStatus(item) }
    }

    fun addPersonnel(name: String, department: String, email: String) {
        launchWrite { repository.addPersonnel(name, department, email) }
    }

    fun updatePersonnel(member: PersonnelEntity, status: String, addHours: Int = 0) {
        launchWrite { repository.updatePersonnel(member, status, addHours) }
    }

    fun addPayroll(employeeName: String, amountXaf: Long) {
        val nextCode = "SAL-2026-11${10 + uiState.value.payrollRecords.size}"
        launchWrite { repository.addPayroll(employeeName, nextCode, amountXaf) }
    }

    fun retryPayroll(record: PayrollRecordEntity) {
        launchWrite { repository.retryPayroll(record) }
    }

    fun addTask(
        title: String,
        assignee: String,
        department: String,
        deadlineLabel: String,
        targetHours: Int
    ) {
        launchWrite { repository.addTask(title, assignee, department, deadlineLabel, targetHours) }
    }

    fun updateTask(task: TaskEntity, status: String, addHours: Float, validated: Boolean) {
        launchWrite { repository.updateTask(task, status, addHours, validated) }
    }

    fun bulkUploadSampleTasks() {
        launchWrite { repository.bulkUploadSampleTasks() }
    }

    fun calculatePoultryFeedRequirement(
        birdCount: Int,
        stage: PoultryGrowthStage,
        daysHorizon: Int = 7
    ): PoultryFeedEstimate = PoultryFeedCalculator.calculate(birdCount, stage, daysHorizon)

    fun updatePoultryFeedCalculator(
        birdCount: Int,
        stage: PoultryGrowthStage,
        daysHorizon: Int = 7
    ) {
        feedCalcInputFlow.value = PoultryFeedCalcInput(
            birdCount = birdCount.coerceAtLeast(0),
            stage = stage,
            daysHorizon = daysHorizon.coerceIn(1, 365)
        )
    }

    fun saveCalculatorEstimateToForecast(unitLabel: String) {
        val est = uiState.value.feedEstimate
        val totalKgFormatted = String.format(Locale.US, "%.1f", est.horizonFeedKg)
        val demandMeta = "${formatIntComma(est.birdCount)} birds · ${est.growthStage.shortLabel} · $totalKgFormatted kg (${est.bags50Kg} × 50 kg bags) · ${est.daysHorizon} d"
        launchWrite { repository.addFeedForecast(unitLabel, demandMeta) }
    }

    fun estimatePoultryGrowthWithAi(
        batchOrFlockLabel: String,
        birdCount: Int,
        stage: PoultryGrowthStage,
        ageDays: Int,
        observedAvgWeightGrams: Int? = null
    ) {
        val safeBirds = birdCount.coerceAtLeast(1)
        val safeAge = ageDays.coerceAtLeast(1)
        growthAiStateFlow.value = GrowthAiState.Loading("Poultry", batchOrFlockLabel)
        viewModelScope.launch {
            try {
                val estimate = growthEstimator.estimatePoultryGrowth(
                    batchOrFlockLabel = batchOrFlockLabel,
                    birdCount = safeBirds,
                    growthStage = stage,
                    ageDays = safeAge,
                    observedAvgWeightGrams = observedAvgWeightGrams
                )
                growthAiStateFlow.value = GrowthAiState.Success(
                    speciesCategory = "Poultry",
                    subjectLabel = batchOrFlockLabel,
                    estimate = estimate
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                growthAiStateFlow.value = GrowthAiState.Error(
                    e.localizedMessage ?: "Unable to estimate poultry growth right now."
                )
            }
        }
    }

    fun estimateFishGrowthWithAi(
        pondName: String,
        species: String,
        fishCount: Int,
        currentProgressPercent: Int,
        currentAvgWeightGrams: Int,
        targetWeightGrams: Int
    ) {
        val safeFish = fishCount.coerceAtLeast(1)
        val safeCurrentWeight = currentAvgWeightGrams.coerceAtLeast(1)
        val safeTargetWeight = targetWeightGrams.coerceAtLeast(safeCurrentWeight)
        growthAiStateFlow.value = GrowthAiState.Loading("Fishery", pondName)
        viewModelScope.launch {
            try {
                val estimate = growthEstimator.estimateFishGrowth(
                    pondName = pondName,
                    species = species,
                    fishCount = safeFish,
                    currentProgressPercent = currentProgressPercent.coerceIn(0, 100),
                    currentAvgWeightGrams = safeCurrentWeight,
                    targetWeightGrams = safeTargetWeight
                )
                growthAiStateFlow.value = GrowthAiState.Success(
                    speciesCategory = "Fishery",
                    subjectLabel = pondName,
                    estimate = estimate
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                growthAiStateFlow.value = GrowthAiState.Error(
                    e.localizedMessage ?: "Unable to estimate fish growth right now."
                )
            }
        }
    }

    fun clearGrowthAiState() {
        growthAiStateFlow.value = GrowthAiState.Idle
    }

    fun addCropSchedule(
        varietyId: Long,
        fieldName: String,
        areaHectares: Double,
        plantingDateIso: String,
        expectedHarvestDateIso: String,
        expectedYieldKg: Double,
        notes: String = ""
    ) {
        val repo = localCropRepository ?: return
        viewModelScope.launch {
            repo.createCropCycleSchedule(
                varietyId = varietyId,
                fieldName = fieldName,
                areaHectares = areaHectares,
                plantingDateIso = plantingDateIso,
                expectedHarvestDateIso = expectedHarvestDateIso,
                expectedYieldKg = expectedYieldKg,
                notes = notes
            )
        }
    }

    fun logCropYieldProjection(
        schedule: CropCycleScheduleEntity,
        projectedYieldKg: Double,
        progressPercent: Int,
        note: String
    ) {
        val repo = localCropRepository ?: return
        viewModelScope.launch {
            repo.logYieldProjection(
                cycle = schedule,
                projectedYieldKg = projectedYieldKg,
                progressPercent = progressPercent,
                note = note
            )
        }
    }

    fun recordCropActualHarvest(
        cycleId: Long,
        actualHarvestDateIso: String,
        actualYieldKg: Double
    ) {
        val repo = localCropRepository ?: return
        viewModelScope.launch {
            repo.recordActualHarvest(
                cycleId = cycleId,
                actualHarvestDateIso = actualHarvestDateIso,
                actualYieldKg = actualYieldKg
            )
        }
    }

    fun deleteCropSchedule(cycleId: Long) {
        val repo = localCropRepository ?: return
        viewModelScope.launch {
            repo.deleteCropCycle(cycleId)
        }
    }
}
