package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        LedgerTransactionEntity::class,
        InvestmentEntity::class,
        PoultryHouseEntity::class,
        PoultryBatchEntity::class,
        CropCycleEntity::class,
        FishPondEntity::class,
        FeedIngredientEntity::class,
        FeedFormulationEntity::class,
        FeedProductionEntity::class,
        FeedForecastEntity::class,
        FeedStoreItemEntity::class,
        PersonnelEntity::class,
        PayrollRecordEntity::class,
        TaskEntity::class,
        CropVarietyEntity::class,
        CropCycleScheduleEntity::class,
        CropYieldObservationEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AgrivaDatabase : RoomDatabase() {
    abstract fun dao(): AgrivaDao
    abstract fun cropScheduleDao(): CropScheduleDao

    companion object {
        @Volatile
        private var INSTANCE: AgrivaDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `farm_tasks` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `title` TEXT NOT NULL,
                        `assignee` TEXT NOT NULL,
                        `department` TEXT NOT NULL,
                        `deadlineLabel` TEXT NOT NULL,
                        `loggedHours` REAL NOT NULL,
                        `targetHours` INTEGER NOT NULL,
                        `validated` INTEGER NOT NULL,
                        `status` TEXT NOT NULL,
                        `isMine` INTEGER NOT NULL,
                        `isOverdue` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `crop_varieties` (
                        `varietyId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `cropName` TEXT NOT NULL,
                        `varietyCode` TEXT NOT NULL,
                        `defaultMaturityDays` INTEGER NOT NULL,
                        `baselineYieldKgPerHa` REAL NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_crop_varieties_varietyCode` ON `crop_varieties` (`varietyCode`)"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `crop_cycle_schedules` (
                        `cycleId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `varietyId` INTEGER NOT NULL,
                        `cycleCode` TEXT NOT NULL,
                        `fieldName` TEXT NOT NULL,
                        `areaHectares` REAL NOT NULL,
                        `plantingDateIso` TEXT NOT NULL,
                        `expectedHarvestDateIso` TEXT NOT NULL,
                        `actualHarvestDateIso` TEXT,
                        `expectedYieldKg` REAL NOT NULL,
                        `actualYieldKg` REAL,
                        `cycleStatus` TEXT NOT NULL,
                        `notes` TEXT NOT NULL,
                        `updatedAtMillis` INTEGER NOT NULL,
                        FOREIGN KEY(`varietyId`) REFERENCES `crop_varieties`(`varietyId`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_crop_cycle_schedules_varietyId` ON `crop_cycle_schedules` (`varietyId`)"
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_crop_cycle_schedules_cycleCode` ON `crop_cycle_schedules` (`cycleCode`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_crop_cycle_schedules_plantingDateIso` ON `crop_cycle_schedules` (`plantingDateIso`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_crop_cycle_schedules_expectedHarvestDateIso` ON `crop_cycle_schedules` (`expectedHarvestDateIso`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_crop_cycle_schedules_cycleStatus` ON `crop_cycle_schedules` (`cycleStatus`)"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `crop_yield_observations` (
                        `observationId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `cycleId` INTEGER NOT NULL,
                        `recordedDateIso` TEXT NOT NULL,
                        `projectedYieldKg` REAL NOT NULL,
                        `growthProgressPercent` INTEGER NOT NULL,
                        `observationNote` TEXT NOT NULL,
                        FOREIGN KEY(`cycleId`) REFERENCES `crop_cycle_schedules`(`cycleId`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_crop_yield_observations_cycleId` ON `crop_yield_observations` (`cycleId`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_crop_yield_observations_recordedDateIso` ON `crop_yield_observations` (`recordedDateIso`)"
                )
            }
        }

        fun getInstance(context: Context): AgrivaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AgrivaDatabase::class.java,
                    "agriva_mfou.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_3_4)
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }

        suspend fun ensureSeeded(db: AgrivaDatabase) {
            val dao = db.dao()
            if (dao.transactionCount() == 0) {

            dao.insertTransactions(
                listOf(
                    LedgerTransactionEntity(
                        refCode = "TX-2026-0148",
                        kind = "income",
                        title = "Maize sale – Bafoussam Coop",
                        subtitle = "16 Nov · Mary N.",
                        categoryTag = "Crop sales",
                        categoryGroup = "crop",
                        amountXaf = 420_000,
                        status = "Posted",
                        createdOrder = 148
                    ),
                    LedgerTransactionEntity(
                        refCode = "TX-2026-0147",
                        kind = "expense",
                        title = "NPK Fertilizer – AgroPlus Douala",
                        subtitle = "08 Nov · Paul T.",
                        categoryTag = "Farm inputs",
                        categoryGroup = "inputs",
                        amountXaf = 128_500,
                        status = "Posted",
                        createdOrder = 147
                    ),
                    LedgerTransactionEntity(
                        refCode = "TX-2026-0146",
                        kind = "income",
                        title = "Tilapia harvest – Pond 1",
                        subtitle = "11 Nov · Aisha B.",
                        categoryTag = "Fish sales",
                        categoryGroup = "fish",
                        amountXaf = 275_000,
                        status = "Draft",
                        createdOrder = 146
                    ),
                    LedgerTransactionEntity(
                        refCode = "TX-2026-0145",
                        kind = "income",
                        title = "Broiler birds – 120 pcs",
                        subtitle = "13 Nov · Mary N.",
                        categoryTag = "Table birds",
                        categoryGroup = "bird",
                        amountXaf = 540_000,
                        status = "Posted",
                        createdOrder = 145
                    ),
                    LedgerTransactionEntity(
                        refCode = "TX-2026-0144",
                        kind = "expense",
                        title = "Broiler starter feed – 40 bags",
                        subtitle = "13 Nov · Joel F.",
                        categoryTag = "Animal feed",
                        categoryGroup = "feed",
                        amountXaf = 210_000,
                        status = "Posted",
                        createdOrder = 144
                    ),
                    LedgerTransactionEntity(
                        refCode = "TX-2026-0143",
                        kind = "expense",
                        title = "Monthly wages – field team",
                        subtitle = "10 Nov · Kenrique A.",
                        categoryTag = "Wages",
                        categoryGroup = "wages",
                        amountXaf = 150_000,
                        status = "Posted",
                        createdOrder = 143
                    )
                )
            )

            dao.insertInvestments(
                listOf(
                    InvestmentEntity(
                        title = "Greenhouse expansion",
                        investor = "Ndi Holdings",
                        capitalXaf = 1_500_000,
                        spentPercent = 73,
                        status = "Active",
                        accentTone = "green"
                    ),
                    InvestmentEntity(
                        title = "Fish pond liners",
                        investor = "Kenrique A.",
                        capitalXaf = 950_000,
                        spentPercent = 60,
                        status = "Active",
                        accentTone = "blue"
                    ),
                    InvestmentEntity(
                        title = "Layer house build",
                        investor = "Fon Family Fund",
                        capitalXaf = 950_000,
                        spentPercent = 32,
                        status = "Active",
                        accentTone = "amber"
                    )
                )
            )

            dao.insertPoultryHouses(
                listOf(
                    PoultryHouseEntity(
                        name = "House A",
                        blockMeta = "North block · capacity 2,000",
                        birdsCount = 1840,
                        batchesCount = 1,
                        species = "Layer",
                        occupancyPercent = 92,
                        status = "Active",
                        accentTone = "amber"
                    ),
                    PoultryHouseEntity(
                        name = "House B",
                        blockMeta = "South block · capacity 2,200",
                        birdsCount = 1900,
                        batchesCount = 1,
                        species = "Broiler",
                        occupancyPercent = 86,
                        status = "Active",
                        accentTone = "green"
                    ),
                    PoultryHouseEntity(
                        name = "House C",
                        blockMeta = "East block · capacity 1,500",
                        birdsCount = 1490,
                        batchesCount = 1,
                        species = "Cockerel",
                        occupancyPercent = 99,
                        status = "Active",
                        accentTone = "blue"
                    )
                )
            )

            dao.insertPoultryBatches(
                listOf(
                    PoultryBatchEntity(
                        code = "B-2026-07",
                        speciesAndHouse = "Layer · House A",
                        liveBirds = 1840,
                        initialBirds = 1900,
                        status = "Active"
                    ),
                    PoultryBatchEntity(
                        code = "B-2026-08",
                        speciesAndHouse = "Broiler · House B",
                        liveBirds = 1900,
                        initialBirds = 1950,
                        status = "Active"
                    )
                )
            )

            dao.insertCropCycles(
                listOf(
                    CropCycleEntity(
                        title = "Maize – Field B",
                        datesMeta = "Planted 12 Aug · harvest 20 Dec",
                        detailMeta = "Planted 12 Aug · Harvest 20 Dec · 12.5 ha · Paul Tabi",
                        progressPercent = 78,
                        status = "Growing",
                        accentTone = "green"
                    ),
                    CropCycleEntity(
                        title = "Cassava – Field A",
                        datesMeta = "Planted 02 Sep · harvest 15 Mar",
                        detailMeta = "Planted 02 Sep · Harvest 15 Mar · 8.0 ha · Paul Tabi",
                        progressPercent = 22,
                        status = "Planted",
                        accentTone = "blue"
                    )
                )
            )

            dao.insertFishPonds(
                listOf(
                    FishPondEntity(
                        name = "Pond 1 – Tilapia",
                        siteMeta = "Mfou site · 800 m² · 1.4 m deep · 6,200 fish",
                        targetLabel = "To target weight (450 g)",
                        progressPercent = 68,
                        status = "Active"
                    ),
                    FishPondEntity(
                        name = "Pond 2 – Catfish",
                        siteMeta = "Mfou site · 600 m² · 1.5 m deep · 5,800 fish",
                        targetLabel = "To target weight (650 g)",
                        progressPercent = 82,
                        status = "Active"
                    )
                )
            )

            dao.insertFeedIngredients(
                listOf(
                    FeedIngredientEntity(
                        name = "Soya beans",
                        supplier = "Local supplier",
                        priceXaf = 450,
                        stockKg = 320,
                        isLowStock = false
                    ),
                    FeedIngredientEntity(
                        name = "Fish Meal",
                        supplier = "Coastal Feeds",
                        priceXaf = 900,
                        stockKg = 140,
                        isLowStock = false
                    ),
                    FeedIngredientEntity(
                        name = "Blood Meal",
                        supplier = "Abattoir Douala",
                        priceXaf = 700,
                        stockKg = 32,
                        isLowStock = true
                    )
                )
            )

            dao.insertFeedFormulations(
                listOf(
                    FeedFormulationEntity(
                        name = "Tilapia grower 35% CP",
                        meta = "Tilapia · 18 Nov 2026",
                        costXaf = 285_000,
                        modeTag = "Auto"
                    ),
                    FeedFormulationEntity(
                        name = "Broiler starter 22% CP",
                        meta = "Broiler · 15 Nov 2026",
                        costXaf = 410_000,
                        modeTag = "Manual"
                    )
                )
            )

            dao.insertFeedProductions(
                listOf(
                    FeedProductionEntity(
                        name = "Tilapia grower 35% CP",
                        dateAndUser = "18 Nov 2026 · Joel F.",
                        quantityKg = 500,
                        costXaf = 285_000
                    ),
                    FeedProductionEntity(
                        name = "Broiler starter 22% CP",
                        dateAndUser = "15 Nov 2026 · Joel F.",
                        quantityKg = 800,
                        costXaf = 410_000
                    )
                )
            )

            dao.insertFeedForecasts(
                listOf(
                    FeedForecastEntity(
                        unitName = "Tilapia – Pond 1",
                        speciesTag = "Tilapia",
                        demandMeta = "6,200 fish · Total feed 3.4 t · 142 d",
                        progressPercent = 68,
                        accentTone = "blue"
                    ),
                    FeedForecastEntity(
                        unitName = "Broilers – House B",
                        speciesTag = "Broiler",
                        demandMeta = "1,900 birds · Total feed 8.0 t · 42 d",
                        progressPercent = 45,
                        accentTone = "amber"
                    )
                )
            )

            dao.insertFeedStoreItems(
                listOf(
                    FeedStoreItemEntity(
                        productName = "Tilapia grower (24 × 25 kg)",
                        stockMeta = "620 kg in store · 62% target",
                        status = "In stock"
                    ),
                    FeedStoreItemEntity(
                        productName = "Layer mash (18 × 25 kg)",
                        stockMeta = "450 kg in store · 30% target",
                        status = "Low"
                    ),
                    FeedStoreItemEntity(
                        productName = "Broiler starter (31 × 25 kg)",
                        stockMeta = "780 kg in store · 78% target",
                        status = "In stock"
                    )
                )
            )

            dao.insertPersonnelList(
                listOf(
                    PersonnelEntity(
                        name = "Mary Ndzi",
                        department = "Poultry",
                        email = "mary@agriva.farm",
                        hoursWorked = 142,
                        targetHours = 160,
                        productivityPercent = 89,
                        status = "Active",
                        accentTone = "green"
                    ),
                    PersonnelEntity(
                        name = "Paul Tabi",
                        department = "Crops",
                        email = "paul@agriva.farm",
                        hoursWorked = 128,
                        targetHours = 160,
                        productivityPercent = 80,
                        status = "Active",
                        accentTone = "amber"
                    ),
                    PersonnelEntity(
                        name = "Aisha Bello",
                        department = "Fishery",
                        email = "aisha@agriva.farm",
                        hoursWorked = 96,
                        targetHours = 160,
                        productivityPercent = 60,
                        status = "Active",
                        accentTone = "blue"
                    ),
                    PersonnelEntity(
                        name = "Joel Fon",
                        department = "Feeding",
                        email = "joel@agriva.farm",
                        hoursWorked = 61,
                        targetHours = 160,
                        productivityPercent = 38,
                        status = "Active",
                        accentTone = "red"
                    ),
                    PersonnelEntity(
                        name = "Grace Eto",
                        department = "Administration",
                        email = "grace@agriva.farm",
                        hoursWorked = 0,
                        targetHours = 160,
                        productivityPercent = null,
                        status = "On leave",
                        accentTone = "amber"
                    ),
                    PersonnelEntity(
                        name = "Samuel Nji",
                        department = "Construction",
                        email = "samuel@agriva.farm",
                        hoursWorked = 0,
                        targetHours = 160,
                        productivityPercent = null,
                        status = "Suspended",
                        accentTone = "red"
                    )
                )
            )

            dao.insertPayrollRecords(
                listOf(
                    PayrollRecordEntity(
                        employeeName = "Mary Ndzi",
                        refCode = "SAL-2026-1104",
                        amountXaf = 120_000,
                        status = "Processed"
                    ),
                    PayrollRecordEntity(
                        employeeName = "Joel Fon",
                        refCode = "SAL-2026-1101",
                        amountXaf = 95_000,
                        status = "Pending"
                    ),
                    PayrollRecordEntity(
                        employeeName = "Grace Eto",
                        refCode = "SAL-2026-1100",
                        amountXaf = 150_000,
                        status = "Failed"
                    )
                )
            )
            }

            if (dao.taskCount() == 0) {
                dao.insertTasks(
                    listOf(
                        TaskEntity(
                            title = "Spray maize field B",
                            assignee = "Paul Tabi",
                            department = "Crops",
                            deadlineLabel = "22 Nov",
                            loggedHours = 4.5f,
                            targetHours = 6,
                            validated = false,
                            status = "In progress",
                            isMine = false,
                            isOverdue = false
                        ),
                        TaskEntity(
                            title = "Weigh broiler batch 4",
                            assignee = "Mary Ndzi",
                            department = "Poultry",
                            deadlineLabel = "24 Nov",
                            loggedHours = 3.0f,
                            targetHours = 3,
                            validated = false,
                            status = "Submitted",
                            isMine = true,
                            isOverdue = false
                        ),
                        TaskEntity(
                            title = "Clean pond 2 filters",
                            assignee = "Aisha Bello",
                            department = "Fishery",
                            deadlineLabel = "21 Nov",
                            loggedHours = 2.0f,
                            targetHours = 2,
                            validated = true,
                            status = "Completed",
                            isMine = false,
                            isOverdue = false
                        ),
                        TaskEntity(
                            title = "Mix tilapia grower feed",
                            assignee = "Joel Fon",
                            department = "Feeding",
                            deadlineLabel = "23 Nov",
                            loggedHours = 0.0f,
                            targetHours = 5,
                            validated = false,
                            status = "Pending",
                            isMine = true,
                            isOverdue = false
                        ),
                        TaskEntity(
                            title = "Repair fence – north block",
                            assignee = "Samuel Nji",
                            department = "Construction",
                            deadlineLabel = "18 Nov",
                            loggedHours = 1.0f,
                            targetHours = 8,
                            validated = false,
                            status = "Uncompleted",
                            isMine = false,
                            isOverdue = true
                        ),
                        TaskEntity(
                            title = "Vaccinate House C",
                            assignee = "Mary Ndzi",
                            department = "Poultry",
                            deadlineLabel = "25 Nov",
                            loggedHours = 0.0f,
                            targetHours = 2,
                            validated = false,
                            status = "Pending",
                            isMine = true,
                            isOverdue = false
                        ),
                        TaskEntity(
                            title = "Irrigate field E",
                            assignee = "Paul Tabi",
                            department = "Crops",
                            deadlineLabel = "24 Nov",
                            loggedHours = 5.0f,
                            targetHours = 5,
                            validated = false,
                            status = "Submitted",
                            isMine = false,
                            isOverdue = false
                        ),
                        TaskEntity(
                            title = "Harvest tilapia – Pond 1",
                            assignee = "Aisha Bello",
                            department = "Fishery",
                            deadlineLabel = "26 Nov",
                            loggedHours = 2.5f,
                            targetHours = 4,
                            validated = false,
                            status = "In progress",
                            isMine = true,
                            isOverdue = false
                        ),
                        TaskEntity(
                            title = "Disinfect House A drinkers",
                            assignee = "Mary Ndzi",
                            department = "Poultry",
                            deadlineLabel = "19 Nov",
                            loggedHours = 1.5f,
                            targetHours = 3,
                            validated = false,
                            status = "Uncompleted",
                            isMine = false,
                            isOverdue = true
                        )
                    )
                )
            }
        }
    }
}
