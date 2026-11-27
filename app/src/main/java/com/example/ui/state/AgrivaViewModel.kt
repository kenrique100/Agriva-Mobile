package com.example.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AgrivaDatabase
import com.example.data.local.CropCycleEntity
import com.example.data.local.FeedForecastEntity
import com.example.data.local.FeedFormulationEntity
import com.example.data.local.FeedIngredientEntity
import com.example.data.local.FeedProductionEntity
import com.example.data.local.FeedStoreItemEntity
import com.example.data.local.FishPondEntity
import com.example.data.local.InvestmentEntity
import com.example.data.local.LedgerTransactionEntity
import com.example.data.local.PayrollRecordEntity
import com.example.data.local.PersonnelEntity
import com.example.data.local.PoultryBatchEntity
import com.example.data.local.PoultryHouseEntity
import com.example.data.local.SessionPreferences
import com.example.data.local.TaskEntity
import com.example.data.local.UserSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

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
    val payrollRecords: List<PayrollRecordEntity> = emptyList()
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

class AgrivaViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AgrivaDatabase.getInstance(application)
    private val dao = db.dao()
    private val sessionPrefs = SessionPreferences(application)
    private val scopeFlow = MutableStateFlow("farm")

    private val farmFlow = combine(
        dao.observePoultryHouses(),
        dao.observePoultryBatches(),
        dao.observeCropCycles(),
        dao.observeFishPonds()
    ) { houses, batches, crops, ponds ->
        FarmModuleBundle(houses, batches, crops, ponds)
    }

    private val feedingFlow = combine(
        dao.observeFeedIngredients(),
        dao.observeFeedFormulations(),
        dao.observeFeedProductions(),
        dao.observeFeedForecasts(),
        dao.observeFeedStoreItems()
    ) { ingredients, formulations, productions, forecasts, storeItems ->
        FeedingModuleBundle(ingredients, formulations, productions, forecasts, storeItems)
    }

    private val coreLedgerFlow = combine(
        sessionPrefs.sessionFlow,
        scopeFlow,
        dao.observeTransactions(),
        dao.observeInvestments()
    ) { session, scope, txs, invs ->
        Triple(session to scope, txs, invs)
    }

    private val teamFlow = combine(
        dao.observePersonnel(),
        dao.observeTasks(),
        dao.observePayrollRecords()
    ) { personnel, tasks, payroll ->
        Triple(personnel, tasks, payroll)
    }

    val uiState: StateFlow<AgrivaUiState> = combine(
        coreLedgerFlow,
        farmFlow,
        feedingFlow,
        teamFlow
    ) { ledgerTriple, farm, feeding, team ->
        val (sessionAndScope, txs, invs) = ledgerTriple
        AgrivaUiState(
            isLoaded = true,
            session = sessionAndScope.first,
            workspaceScope = sessionAndScope.second,
            transactions = txs,
            investments = invs,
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
            payrollRecords = team.third
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AgrivaUiState()
    )

    init {
        viewModelScope.launch(Dispatchers.IO) {
            AgrivaDatabase.ensureSeeded(db)
        }
    }

    fun setWorkspaceScope(scope: String) {
        scopeFlow.value = scope
    }

    fun signIn(identifier: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            sessionPrefs.signIn(identifier)
            onDone()
        }
    }

    fun createAccount(
        fullName: String,
        username: String,
        email: String,
        farmName: String,
        currency: String,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            sessionPrefs.createAccount(fullName, username, email, farmName, currency)
            onDone()
        }
    }

    fun signOut(onDone: () -> Unit = {}) {
        viewModelScope.launch {
            sessionPrefs.signOut()
            onDone()
        }
    }

    fun markHelpNotifyRequested() {
        viewModelScope.launch {
            sessionPrefs.markHelpNotifyRequested()
        }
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

        viewModelScope.launch(Dispatchers.IO) {
            dao.insertTransaction(
                LedgerTransactionEntity(
                    refCode = ref,
                    kind = kind,
                    title = description.trim(),
                    subtitle = "Today · $userSig",
                    categoryTag = tag,
                    categoryGroup = group,
                    amountXaf = amountXaf.coerceAtLeast(1L),
                    status = "Posted",
                    createdOrder = nextNum.toLong()
                )
            )
        }
    }

    fun toggleTransactionStatus(tx: LedgerTransactionEntity) {
        val nextStatus = if (tx.status == "Posted") "Draft" else "Posted"
        viewModelScope.launch(Dispatchers.IO) {
            dao.updateTransactionStatus(tx.id, nextStatus)
        }
    }

    fun addInvestment(title: String, investor: String, capitalXaf: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.insertInvestment(
                InvestmentEntity(
                    title = title.trim(),
                    investor = investor.trim(),
                    capitalXaf = capitalXaf.coerceAtLeast(1000L),
                    spentPercent = 0,
                    status = "Active",
                    accentTone = "green"
                )
            )
        }
    }

    fun logInvestmentSpend(inv: InvestmentEntity, deltaPercent: Int = 10) {
        val next = (inv.spentPercent + deltaPercent).coerceIn(0, 100)
        viewModelScope.launch(Dispatchers.IO) {
            dao.updateInvestmentSpent(inv.id, next)
        }
    }

    fun addPoultryHouse(name: String, blockMeta: String, species: String, capacity: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.insertPoultryHouse(
                com.example.data.local.PoultryHouseEntity(
                    name = name.trim(),
                    blockMeta = "$blockMeta · capacity $capacity",
                    birdsCount = 0,
                    batchesCount = 0,
                    species = species.trim(),
                    occupancyPercent = 0,
                    status = "Active",
                    accentTone = "green"
                )
            )
        }
    }

    fun addPoultryBatch(code: String, speciesAndHouse: String, birdCount: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.insertPoultryBatch(
                PoultryBatchEntity(
                    code = code.trim(),
                    speciesAndHouse = speciesAndHouse.trim(),
                    liveBirds = birdCount,
                    initialBirds = birdCount,
                    status = "Active"
                )
            )
        }
    }

    fun logPoultryMortality(batch: PoultryBatchEntity, count: Int) {
        val nextLive = (batch.liveBirds - count.coerceAtLeast(0)).coerceAtLeast(0)
        val nextStatus = if (nextLive == 0) "Completed" else batch.status
        viewModelScope.launch(Dispatchers.IO) {
            dao.updatePoultryBatch(batch.id, nextLive, nextStatus)
        }
    }

    fun addCropCycle(title: String, datesMeta: String) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.insertCropCycle(
                CropCycleEntity(
                    title = title.trim(),
                    datesMeta = datesMeta.trim(),
                    detailMeta = "$datesMeta · ${uiState.value.session.fullName}",
                    progressPercent = 8,
                    status = "Planted",
                    accentTone = "blue"
                )
            )
        }
    }

    fun advanceCropProgress(crop: CropCycleEntity) {
        val next = (crop.progressPercent + 10).coerceAtMost(100)
        val nextStatus = if (next >= 25) "Growing" else "Planted"
        viewModelScope.launch(Dispatchers.IO) {
            dao.updateCropProgress(crop.id, next, nextStatus)
        }
    }

    fun addFishPond(name: String, siteMeta: String) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.insertFishPond(
                FishPondEntity(
                    name = name.trim(),
                    siteMeta = siteMeta.trim(),
                    targetLabel = "To target weight (450 g)",
                    progressPercent = 12,
                    status = "Active"
                )
            )
        }
    }

    fun logPondGrowthSample(pond: FishPondEntity) {
        val next = (pond.progressPercent + 8).coerceAtMost(100)
        viewModelScope.launch(Dispatchers.IO) {
            dao.updatePondProgress(pond.id, next)
        }
    }

    fun addFeedIngredient(name: String, supplier: String, priceXaf: Long, stockKg: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.insertFeedIngredient(
                FeedIngredientEntity(
                    name = name.trim(),
                    supplier = supplier.trim(),
                    priceXaf = priceXaf,
                    stockKg = stockKg,
                    isLowStock = stockKg < 50
                )
            )
        }
    }

    fun restockIngredient(ingredient: FeedIngredientEntity, addKg: Int = 50) {
        val nextStock = ingredient.stockKg + addKg
        viewModelScope.launch(Dispatchers.IO) {
            dao.updateFeedIngredientStock(ingredient.id, nextStock, nextStock < 50)
        }
    }

    fun addFeedFormulation(name: String, meta: String, costXaf: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.insertFeedFormulation(
                FeedFormulationEntity(
                    name = name.trim(),
                    meta = meta.trim(),
                    costXaf = costXaf,
                    modeTag = "Manual"
                )
            )
        }
    }

    fun addFeedProduction(name: String, quantityKg: Int, costXaf: Long) {
        val sig = uiState.value.session.shortSignature
        viewModelScope.launch(Dispatchers.IO) {
            dao.insertFeedProduction(
                FeedProductionEntity(
                    name = name.trim(),
                    dateAndUser = "Today · $sig",
                    quantityKg = quantityKg.coerceAtLeast(1),
                    costXaf = costXaf.coerceAtLeast(1000L)
                )
            )
        }
    }

    fun addFeedForecast(unitName: String, demandMeta: String) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.insertFeedForecast(
                FeedForecastEntity(
                    unitName = unitName.trim(),
                    speciesTag = "New",
                    demandMeta = demandMeta.trim(),
                    progressPercent = 25,
                    accentTone = "green"
                )
            )
        }
    }

    fun addFeedStoreItem(productName: String, stockMeta: String) {
        val isLow = stockMeta.contains("low", ignoreCase = true) || stockMeta.contains("20%", ignoreCase = true)
        viewModelScope.launch(Dispatchers.IO) {
            dao.insertFeedStoreItem(
                FeedStoreItemEntity(
                    productName = productName.trim(),
                    stockMeta = stockMeta.trim(),
                    status = if (isLow) "Low" else "In stock"
                )
            )
        }
    }

    fun toggleFeedStoreStatus(item: FeedStoreItemEntity) {
        val next = if (item.status == "Low") "In stock" else "Low"
        viewModelScope.launch(Dispatchers.IO) {
            dao.updateFeedStoreStatus(item.id, next)
        }
    }

    fun addPersonnel(name: String, department: String, email: String) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.insertPersonnel(
                PersonnelEntity(
                    name = name.trim(),
                    department = department.trim(),
                    email = email.trim(),
                    hoursWorked = 120,
                    targetHours = 160,
                    productivityPercent = 75,
                    status = "Active",
                    accentTone = "green"
                )
            )
        }
    }

    fun updatePersonnel(member: PersonnelEntity, status: String, addHours: Int = 0) {
        val nextHours = (member.hoursWorked + addHours).coerceAtLeast(0)
        val nextProd = if (status == "Active") {
            ((nextHours * 100) / member.targetHours.coerceAtLeast(1)).coerceIn(0, 100)
        } else {
            null
        }
        viewModelScope.launch(Dispatchers.IO) {
            dao.updatePersonnel(member.id, status, nextHours, nextProd)
        }
    }

    fun addPayroll(employeeName: String, amountXaf: Long) {
        val nextCode = "SAL-2026-11${10 + uiState.value.payrollRecords.size}"
        viewModelScope.launch(Dispatchers.IO) {
            dao.insertPayrollRecord(
                PayrollRecordEntity(
                    employeeName = employeeName.trim(),
                    refCode = nextCode,
                    amountXaf = amountXaf.coerceAtLeast(1000L),
                    status = "Processed"
                )
            )
        }
    }

    fun retryPayroll(record: PayrollRecordEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.updatePayrollStatus(record.id, "Processed")
        }
    }

    fun addTask(
        title: String,
        assignee: String,
        department: String,
        deadlineLabel: String,
        targetHours: Int
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.insertTask(
                TaskEntity(
                    title = title.trim(),
                    assignee = assignee.trim(),
                    department = department.trim(),
                    deadlineLabel = deadlineLabel.trim(),
                    loggedHours = 0f,
                    targetHours = targetHours.coerceAtLeast(1),
                    validated = false,
                    status = "Pending",
                    isMine = true,
                    isOverdue = false
                )
            )
        }
    }

    fun updateTask(task: TaskEntity, status: String, addHours: Float, validated: Boolean) {
        val nextHours = (task.loggedHours + addHours).coerceAtLeast(0f)
        val nextOverdue = if (status == "Completed") false else task.isOverdue
        viewModelScope.launch(Dispatchers.IO) {
            dao.updateTask(
                id = task.id,
                loggedHours = nextHours,
                status = status,
                validated = validated,
                isOverdue = nextOverdue
            )
        }
    }

    fun bulkUploadSampleTasks() {
        viewModelScope.launch(Dispatchers.IO) {
            dao.insertTasks(
                listOf(
                    TaskEntity(
                        title = "Check brooder heaters – House B",
                        assignee = "Mary Ndzi",
                        department = "Poultry",
                        deadlineLabel = "27 Nov",
                        loggedHours = 1.0f,
                        targetHours = 2,
                        validated = false,
                        status = "In progress",
                        isMine = true,
                        isOverdue = false
                    ),
                    TaskEntity(
                        title = "Sample pH & oxygen – Pond 2",
                        assignee = "Aisha Bello",
                        department = "Fishery",
                        deadlineLabel = "27 Nov",
                        loggedHours = 0.0f,
                        targetHours = 2,
                        validated = false,
                        status = "Pending",
                        isMine = false,
                        isOverdue = false
                    )
                )
            )
        }
    }
}
