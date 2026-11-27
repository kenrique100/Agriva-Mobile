package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AgrivaDao {
    @Query("SELECT * FROM ledger_transactions ORDER BY createdOrder DESC, id DESC")
    fun observeTransactions(): Flow<List<LedgerTransactionEntity>>

    @Query("SELECT COUNT(*) FROM ledger_transactions")
    suspend fun transactionCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(item: LedgerTransactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransactions(items: List<LedgerTransactionEntity>)

    @Query("UPDATE ledger_transactions SET status = :status WHERE id = :id")
    suspend fun updateTransactionStatus(id: Long, status: String)

    @Query("SELECT * FROM investments ORDER BY id DESC")
    fun observeInvestments(): Flow<List<InvestmentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvestment(item: InvestmentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvestments(items: List<InvestmentEntity>)

    @Query("UPDATE investments SET spentPercent = :spentPercent WHERE id = :id")
    suspend fun updateInvestmentSpent(id: Long, spentPercent: Int)

    @Query("SELECT * FROM poultry_houses ORDER BY id ASC")
    fun observePoultryHouses(): Flow<List<PoultryHouseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPoultryHouse(item: PoultryHouseEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPoultryHouses(items: List<PoultryHouseEntity>)

    @Query("SELECT * FROM poultry_batches ORDER BY id DESC")
    fun observePoultryBatches(): Flow<List<PoultryBatchEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPoultryBatch(item: PoultryBatchEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPoultryBatches(items: List<PoultryBatchEntity>)

    @Query("UPDATE poultry_batches SET liveBirds = :liveBirds, status = :status WHERE id = :id")
    suspend fun updatePoultryBatch(id: Long, liveBirds: Int, status: String)

    @Query("SELECT * FROM crop_cycles ORDER BY id DESC")
    fun observeCropCycles(): Flow<List<CropCycleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCropCycle(item: CropCycleEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCropCycles(items: List<CropCycleEntity>)

    @Query("UPDATE crop_cycles SET progressPercent = :progress, status = :status WHERE id = :id")
    suspend fun updateCropProgress(id: Long, progress: Int, status: String)

    @Query("SELECT * FROM fish_ponds ORDER BY id DESC")
    fun observeFishPonds(): Flow<List<FishPondEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFishPond(item: FishPondEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFishPonds(items: List<FishPondEntity>)

    @Query("UPDATE fish_ponds SET progressPercent = :progress WHERE id = :id")
    suspend fun updatePondProgress(id: Long, progress: Int)

    @Query("SELECT * FROM feed_ingredients ORDER BY id DESC")
    fun observeFeedIngredients(): Flow<List<FeedIngredientEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeedIngredient(item: FeedIngredientEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeedIngredients(items: List<FeedIngredientEntity>)

    @Query("UPDATE feed_ingredients SET stockKg = :stockKg, isLowStock = :isLowStock WHERE id = :id")
    suspend fun updateFeedIngredientStock(id: Long, stockKg: Int, isLowStock: Boolean)

    @Query("SELECT * FROM feed_formulations ORDER BY id DESC")
    fun observeFeedFormulations(): Flow<List<FeedFormulationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeedFormulation(item: FeedFormulationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeedFormulations(items: List<FeedFormulationEntity>)

    @Query("SELECT * FROM feed_productions ORDER BY id DESC")
    fun observeFeedProductions(): Flow<List<FeedProductionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeedProduction(item: FeedProductionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeedProductions(items: List<FeedProductionEntity>)

    @Query("SELECT * FROM feed_forecasts ORDER BY id DESC")
    fun observeFeedForecasts(): Flow<List<FeedForecastEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeedForecast(item: FeedForecastEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeedForecasts(items: List<FeedForecastEntity>)

    @Query("SELECT * FROM feed_store_items ORDER BY id DESC")
    fun observeFeedStoreItems(): Flow<List<FeedStoreItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeedStoreItem(item: FeedStoreItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeedStoreItems(items: List<FeedStoreItemEntity>)

    @Query("UPDATE feed_store_items SET status = :status WHERE id = :id")
    suspend fun updateFeedStoreStatus(id: Long, status: String)

    @Query("SELECT * FROM personnel ORDER BY id ASC")
    fun observePersonnel(): Flow<List<PersonnelEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPersonnel(item: PersonnelEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPersonnelList(items: List<PersonnelEntity>)

    @Query("UPDATE personnel SET status = :status, hoursWorked = :hoursWorked, productivityPercent = :productivityPercent WHERE id = :id")
    suspend fun updatePersonnel(id: Long, status: String, hoursWorked: Int, productivityPercent: Int?)

    @Query("SELECT * FROM payroll_records ORDER BY id DESC")
    fun observePayrollRecords(): Flow<List<PayrollRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayrollRecord(item: PayrollRecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayrollRecords(items: List<PayrollRecordEntity>)

    @Query("UPDATE payroll_records SET status = :status WHERE id = :id")
    suspend fun updatePayrollStatus(id: Long, status: String)

    @Query("SELECT * FROM farm_tasks ORDER BY id ASC")
    fun observeTasks(): Flow<List<TaskEntity>>

    @Query("SELECT COUNT(*) FROM farm_tasks")
    suspend fun taskCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(item: TaskEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(items: List<TaskEntity>)

    @Query("UPDATE farm_tasks SET loggedHours = :loggedHours, status = :status, validated = :validated, isOverdue = :isOverdue WHERE id = :id")
    suspend fun updateTask(id: Long, loggedHours: Float, status: String, validated: Boolean, isOverdue: Boolean)
}
