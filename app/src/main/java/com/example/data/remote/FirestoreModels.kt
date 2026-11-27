package com.example.data.remote

import androidx.annotation.Keep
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
import com.example.data.local.TaskEntity
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

private fun stableLocalId(docId: String): Long =
    (docId.hashCode().toLong() and 0x7fff_ffffL).let { if (it == 0L) 1L else it }

@Keep
@IgnoreExtraProperties
data class FsUserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val email: String = "",
    val farmName: String = "",
    val currency: String = "XAF",
    val notifyHelpReady: Boolean = false,
    val seeded: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FsTransaction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val refCode: String = "",
    val kind: String = "income",
    val title: String = "",
    val subtitle: String = "",
    val categoryTag: String = "",
    val categoryGroup: String = "",
    val amountXaf: Long = 0L,
    val status: String = "Posted",
    val createdOrder: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toUiEntity(): LedgerTransactionEntity = LedgerTransactionEntity(
        id = stableLocalId(id),
        refCode = refCode,
        kind = kind,
        title = title,
        subtitle = subtitle,
        categoryTag = categoryTag,
        categoryGroup = categoryGroup,
        amountXaf = amountXaf,
        status = status,
        createdOrder = createdOrder,
        docId = id
    )
}

@Keep
@IgnoreExtraProperties
data class FsInvestment(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val investor: String = "",
    val capitalXaf: Long = 0L,
    val spentPercent: Int = 0,
    val status: String = "Active",
    val accentTone: String = "green",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toUiEntity(): InvestmentEntity = InvestmentEntity(
        id = stableLocalId(id),
        title = title,
        investor = investor,
        capitalXaf = capitalXaf,
        spentPercent = spentPercent,
        status = status,
        accentTone = accentTone,
        docId = id
    )
}

@Keep
@IgnoreExtraProperties
data class FsPoultryHouse(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val blockMeta: String = "",
    val birdsCount: Int = 0,
    val batchesCount: Int = 0,
    val species: String = "",
    val occupancyPercent: Int = 0,
    val status: String = "Active",
    val accentTone: String = "green",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toUiEntity(): PoultryHouseEntity = PoultryHouseEntity(
        id = stableLocalId(id),
        name = name,
        blockMeta = blockMeta,
        birdsCount = birdsCount,
        batchesCount = batchesCount,
        species = species,
        occupancyPercent = occupancyPercent,
        status = status,
        accentTone = accentTone,
        docId = id
    )
}

@Keep
@IgnoreExtraProperties
data class FsPoultryBatch(
    @DocumentId val id: String = "",
    val userId: String = "",
    val code: String = "",
    val speciesAndHouse: String = "",
    val liveBirds: Int = 0,
    val initialBirds: Int = 0,
    val status: String = "Active",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toUiEntity(): PoultryBatchEntity = PoultryBatchEntity(
        id = stableLocalId(id),
        code = code,
        speciesAndHouse = speciesAndHouse,
        liveBirds = liveBirds,
        initialBirds = initialBirds,
        status = status,
        docId = id
    )
}

@Keep
@IgnoreExtraProperties
data class FsCropCycle(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val datesMeta: String = "",
    val detailMeta: String = "",
    val progressPercent: Int = 0,
    val status: String = "Planted",
    val accentTone: String = "blue",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toUiEntity(): CropCycleEntity = CropCycleEntity(
        id = stableLocalId(id),
        title = title,
        datesMeta = datesMeta,
        detailMeta = detailMeta,
        progressPercent = progressPercent,
        status = status,
        accentTone = accentTone,
        docId = id
    )
}

@Keep
@IgnoreExtraProperties
data class FsFishPond(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val siteMeta: String = "",
    val targetLabel: String = "",
    val progressPercent: Int = 0,
    val status: String = "Active",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toUiEntity(): FishPondEntity = FishPondEntity(
        id = stableLocalId(id),
        name = name,
        siteMeta = siteMeta,
        targetLabel = targetLabel,
        progressPercent = progressPercent,
        status = status,
        docId = id
    )
}

@Keep
@IgnoreExtraProperties
data class FsFeedIngredient(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val supplier: String = "",
    val priceXaf: Long = 0L,
    val stockKg: Int = 0,
    val lowStock: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toUiEntity(): FeedIngredientEntity = FeedIngredientEntity(
        id = stableLocalId(id),
        name = name,
        supplier = supplier,
        priceXaf = priceXaf,
        stockKg = stockKg,
        isLowStock = lowStock,
        docId = id
    )
}

@Keep
@IgnoreExtraProperties
data class FsFeedFormulation(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val meta: String = "",
    val costXaf: Long = 0L,
    val modeTag: String = "Manual",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toUiEntity(): FeedFormulationEntity = FeedFormulationEntity(
        id = stableLocalId(id),
        name = name,
        meta = meta,
        costXaf = costXaf,
        modeTag = modeTag,
        docId = id
    )
}

@Keep
@IgnoreExtraProperties
data class FsFeedProduction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val dateAndUser: String = "",
    val quantityKg: Int = 0,
    val costXaf: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toUiEntity(): FeedProductionEntity = FeedProductionEntity(
        id = stableLocalId(id),
        name = name,
        dateAndUser = dateAndUser,
        quantityKg = quantityKg,
        costXaf = costXaf,
        docId = id
    )
}

@Keep
@IgnoreExtraProperties
data class FsFeedForecast(
    @DocumentId val id: String = "",
    val userId: String = "",
    val unitName: String = "",
    val speciesTag: String = "",
    val demandMeta: String = "",
    val progressPercent: Int = 0,
    val accentTone: String = "green",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toUiEntity(): FeedForecastEntity = FeedForecastEntity(
        id = stableLocalId(id),
        unitName = unitName,
        speciesTag = speciesTag,
        demandMeta = demandMeta,
        progressPercent = progressPercent,
        accentTone = accentTone,
        docId = id
    )
}

@Keep
@IgnoreExtraProperties
data class FsFeedStoreItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val productName: String = "",
    val stockMeta: String = "",
    val status: String = "In stock",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toUiEntity(): FeedStoreItemEntity = FeedStoreItemEntity(
        id = stableLocalId(id),
        productName = productName,
        stockMeta = stockMeta,
        status = status,
        docId = id
    )
}

@Keep
@IgnoreExtraProperties
data class FsPersonnelMember(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val department: String = "",
    val email: String = "",
    val hoursWorked: Int = 0,
    val targetHours: Int = 160,
    val productivityPercent: Int? = null,
    val status: String = "Active",
    val accentTone: String = "green",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toUiEntity(): PersonnelEntity = PersonnelEntity(
        id = stableLocalId(id),
        name = name,
        department = department,
        email = email,
        hoursWorked = hoursWorked,
        targetHours = targetHours,
        productivityPercent = productivityPercent,
        status = status,
        accentTone = accentTone,
        docId = id
    )
}

@Keep
@IgnoreExtraProperties
data class FsPayrollRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val employeeName: String = "",
    val refCode: String = "",
    val amountXaf: Long = 0L,
    val status: String = "Processed",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toUiEntity(): PayrollRecordEntity = PayrollRecordEntity(
        id = stableLocalId(id),
        employeeName = employeeName,
        refCode = refCode,
        amountXaf = amountXaf,
        status = status,
        docId = id
    )
}

@Keep
@IgnoreExtraProperties
data class FsTask(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val assignee: String = "",
    val department: String = "",
    val deadlineLabel: String = "",
    val loggedHours: Double = 0.0,
    val targetHours: Int = 1,
    val validated: Boolean = false,
    val status: String = "Pending",
    val mine: Boolean = false,
    val overdue: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toUiEntity(): TaskEntity = TaskEntity(
        id = stableLocalId(id),
        title = title,
        assignee = assignee,
        department = department,
        deadlineLabel = deadlineLabel,
        loggedHours = loggedHours.toFloat(),
        targetHours = targetHours,
        validated = validated,
        status = status,
        isMine = mine,
        isOverdue = overdue,
        docId = id
    )
}
