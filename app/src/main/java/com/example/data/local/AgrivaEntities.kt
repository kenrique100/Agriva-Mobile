package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ledger_transactions")
data class LedgerTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val refCode: String,
    val kind: String, // "income" or "expense"
    val title: String,
    val subtitle: String,
    val categoryTag: String,
    val categoryGroup: String, // "crop", "bird", "fish", "feed", "wages", "inputs"
    val amountXaf: Long,
    val status: String, // "Posted" or "Draft"
    val createdOrder: Long,
    val docId: String = ""
)

@Entity(tableName = "investments")
data class InvestmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val investor: String,
    val capitalXaf: Long,
    val spentPercent: Int,
    val status: String,
    val accentTone: String, // "green", "blue", "amber"
    val docId: String = ""
)

@Entity(tableName = "poultry_houses")
data class PoultryHouseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val blockMeta: String,
    val birdsCount: Int,
    val batchesCount: Int,
    val species: String,
    val occupancyPercent: Int,
    val status: String,
    val accentTone: String, // "amber", "green", "blue"
    val docId: String = ""
)

@Entity(tableName = "poultry_batches")
data class PoultryBatchEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val code: String,
    val speciesAndHouse: String,
    val liveBirds: Int,
    val initialBirds: Int,
    val status: String,
    val docId: String = ""
)

@Entity(tableName = "crop_cycles")
data class CropCycleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val datesMeta: String,
    val detailMeta: String,
    val progressPercent: Int,
    val status: String, // "Growing", "Planted", "Harvested"
    val accentTone: String, // "green" or "blue"
    val docId: String = ""
)

@Entity(tableName = "fish_ponds")
data class FishPondEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val siteMeta: String,
    val targetLabel: String,
    val progressPercent: Int,
    val status: String,
    val docId: String = ""
)

@Entity(tableName = "feed_ingredients")
data class FeedIngredientEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val supplier: String,
    val priceXaf: Long,
    val stockKg: Int,
    val isLowStock: Boolean,
    val docId: String = ""
)

@Entity(tableName = "feed_formulations")
data class FeedFormulationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val meta: String,
    val costXaf: Long,
    val modeTag: String, // "Auto" or "Manual"
    val docId: String = ""
)

@Entity(tableName = "feed_productions")
data class FeedProductionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val dateAndUser: String,
    val quantityKg: Int,
    val costXaf: Long,
    val docId: String = ""
)

@Entity(tableName = "feed_forecasts")
data class FeedForecastEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val unitName: String,
    val speciesTag: String,
    val demandMeta: String,
    val progressPercent: Int,
    val accentTone: String, // "blue", "amber", "green"
    val docId: String = ""
)

@Entity(tableName = "feed_store_items")
data class FeedStoreItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productName: String,
    val stockMeta: String,
    val status: String, // "In stock" or "Low"
    val docId: String = ""
)

@Entity(tableName = "personnel")
data class PersonnelEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val department: String,
    val email: String,
    val hoursWorked: Int,
    val targetHours: Int,
    val productivityPercent: Int?, // null if on leave/suspended
    val status: String, // "Active", "On leave", "Suspended"
    val accentTone: String, // "green", "amber", "blue", "red"
    val docId: String = ""
)

@Entity(tableName = "payroll_records")
data class PayrollRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val employeeName: String,
    val refCode: String,
    val amountXaf: Long,
    val status: String, // "Processed", "Pending", "Failed"
    val docId: String = ""
)

@Entity(tableName = "farm_tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val assignee: String,
    val department: String,
    val deadlineLabel: String,
    val loggedHours: Float,
    val targetHours: Int,
    val validated: Boolean,
    val status: String, // "Pending", "In progress", "Submitted", "Completed", "Uncompleted"
    val isMine: Boolean = false,
    val isOverdue: Boolean = false,
    val docId: String = ""
)
