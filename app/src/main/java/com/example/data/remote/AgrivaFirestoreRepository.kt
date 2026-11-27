package com.example.data.remote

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
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class AgrivaFirestoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("User must be signed in")

    private fun userDoc(uid: String): DocumentReference =
        db.collection("users").document(uid)

    private fun userSubCollection(uid: String, name: String): CollectionReference =
        userDoc(uid).collection(name)

    private inline fun <reified T : Any> Query.observeList(
        path: String,
        crossinline mapper: (T) -> Any?
    ): Flow<List<Any>> = snapshots(MetadataChanges.EXCLUDE)
        .map { snapshot ->
            snapshot.documents.mapNotNull { doc ->
                doc.toObject(T::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?.let(mapper)
            }
        }
        .catch { e ->
            if (e is CancellationException) throw e
            handleFirestoreError(e, OperationType.LIST, path)
            throw e
        }

    fun observeUserProfile(uid: String): Flow<FsUserProfile?> {
        val path = "users/$uid"
        return userDoc(uid)
            .snapshots(MetadataChanges.EXCLUDE)
            .map { doc ->
                if (!doc.exists()) null
                else doc.toObject(FsUserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { e ->
                if (e is CancellationException) throw e
                handleFirestoreError(e, OperationType.GET, path)
                throw e
            }
    }

    @Suppress("UNCHECKED_CAST")
    fun observeTransactions(uid: String): Flow<List<LedgerTransactionEntity>> =
        userSubCollection(uid, "transactions")
            .orderBy("createdOrder", Query.Direction.DESCENDING)
            .observeList<FsTransaction>("users/$uid/transactions") { it.toUiEntity() }
            as Flow<List<LedgerTransactionEntity>>

    @Suppress("UNCHECKED_CAST")
    fun observeInvestments(uid: String): Flow<List<InvestmentEntity>> =
        userSubCollection(uid, "investments")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .observeList<FsInvestment>("users/$uid/investments") { it.toUiEntity() }
            as Flow<List<InvestmentEntity>>

    @Suppress("UNCHECKED_CAST")
    fun observePoultryHouses(uid: String): Flow<List<PoultryHouseEntity>> =
        userSubCollection(uid, "poultryHouses")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .observeList<FsPoultryHouse>("users/$uid/poultryHouses") { it.toUiEntity() }
            as Flow<List<PoultryHouseEntity>>

    @Suppress("UNCHECKED_CAST")
    fun observePoultryBatches(uid: String): Flow<List<PoultryBatchEntity>> =
        userSubCollection(uid, "poultryBatches")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .observeList<FsPoultryBatch>("users/$uid/poultryBatches") { it.toUiEntity() }
            as Flow<List<PoultryBatchEntity>>

    @Suppress("UNCHECKED_CAST")
    fun observeCropCycles(uid: String): Flow<List<CropCycleEntity>> =
        userSubCollection(uid, "cropCycles")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .observeList<FsCropCycle>("users/$uid/cropCycles") { it.toUiEntity() }
            as Flow<List<CropCycleEntity>>

    @Suppress("UNCHECKED_CAST")
    fun observeFishPonds(uid: String): Flow<List<FishPondEntity>> =
        userSubCollection(uid, "fishPonds")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .observeList<FsFishPond>("users/$uid/fishPonds") { it.toUiEntity() }
            as Flow<List<FishPondEntity>>

    @Suppress("UNCHECKED_CAST")
    fun observeFeedIngredients(uid: String): Flow<List<FeedIngredientEntity>> =
        userSubCollection(uid, "feedIngredients")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .observeList<FsFeedIngredient>("users/$uid/feedIngredients") { it.toUiEntity() }
            as Flow<List<FeedIngredientEntity>>

    @Suppress("UNCHECKED_CAST")
    fun observeFeedFormulations(uid: String): Flow<List<FeedFormulationEntity>> =
        userSubCollection(uid, "feedFormulations")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .observeList<FsFeedFormulation>("users/$uid/feedFormulations") { it.toUiEntity() }
            as Flow<List<FeedFormulationEntity>>

    @Suppress("UNCHECKED_CAST")
    fun observeFeedProductions(uid: String): Flow<List<FeedProductionEntity>> =
        userSubCollection(uid, "feedProductions")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .observeList<FsFeedProduction>("users/$uid/feedProductions") { it.toUiEntity() }
            as Flow<List<FeedProductionEntity>>

    @Suppress("UNCHECKED_CAST")
    fun observeFeedForecasts(uid: String): Flow<List<FeedForecastEntity>> =
        userSubCollection(uid, "feedForecasts")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .observeList<FsFeedForecast>("users/$uid/feedForecasts") { it.toUiEntity() }
            as Flow<List<FeedForecastEntity>>

    @Suppress("UNCHECKED_CAST")
    fun observeFeedStoreItems(uid: String): Flow<List<FeedStoreItemEntity>> =
        userSubCollection(uid, "feedStoreItems")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .observeList<FsFeedStoreItem>("users/$uid/feedStoreItems") { it.toUiEntity() }
            as Flow<List<FeedStoreItemEntity>>

    @Suppress("UNCHECKED_CAST")
    fun observePersonnel(uid: String): Flow<List<PersonnelEntity>> =
        userSubCollection(uid, "personnel")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .observeList<FsPersonnelMember>("users/$uid/personnel") { it.toUiEntity() }
            as Flow<List<PersonnelEntity>>

    @Suppress("UNCHECKED_CAST")
    fun observePayroll(uid: String): Flow<List<PayrollRecordEntity>> =
        userSubCollection(uid, "payroll")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .observeList<FsPayrollRecord>("users/$uid/payroll") { it.toUiEntity() }
            as Flow<List<PayrollRecordEntity>>

    @Suppress("UNCHECKED_CAST")
    fun observeTasks(uid: String): Flow<List<TaskEntity>> =
        userSubCollection(uid, "tasks")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .observeList<FsTask>("users/$uid/tasks") { it.toUiEntity() }
            as Flow<List<TaskEntity>>

    private suspend fun executeWrite(
        operationType: OperationType,
        path: String,
        block: suspend () -> Unit
    ): Result<Unit> {
        return try {
            block()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, operationType, path)
            Result.failure(e)
        }
    }

    suspend fun ensureUserWorkspaceSeeded(
        fullName: String,
        email: String,
        farmName: String,
        currency: String,
        overrideFarmSettings: Boolean = false
    ): Result<Unit> {
        val uid = requireUserId()
        val path = "users/$uid"
        return executeWrite(OperationType.WRITE, path) {
            val profileSnapshot = userDoc(uid).get().await()
            val existingProfile = if (profileSnapshot.exists()) {
                profileSnapshot.toObject(FsUserProfile::class.java)
            } else {
                null
            }

            val safeName = fullName.trim().take(100).ifBlank { "Farm Manager" }
            val safeEmail = email.trim().take(200)
            val safeFarmName = farmName.trim().take(120).ifBlank { "Mfou Integrated Farm" }
            val safeCurrency = currency.takeIf { it in setOf("XAF", "USD", "EUR") } ?: "XAF"

            if (existingProfile == null || !existingProfile.seeded) {
                val batch = db.batch()
                val now = FieldValue.serverTimestamp()

                if (existingProfile == null) {
                    batch.set(
                        userDoc(uid),
                        mapOf(
                            "userId" to uid,
                            "fullName" to safeName,
                            "email" to safeEmail,
                            "farmName" to safeFarmName,
                            "currency" to safeCurrency,
                            "notifyHelpReady" to false,
                            "seeded" to true,
                            "createdAt" to now,
                            "updatedAt" to now
                        )
                    )
                } else {
                    batch.update(
                        userDoc(uid),
                        mapOf(
                            "fullName" to safeName,
                            "farmName" to if (overrideFarmSettings) safeFarmName else existingProfile.farmName,
                            "currency" to if (overrideFarmSettings) safeCurrency else existingProfile.currency,
                            "seeded" to true,
                            "updatedAt" to now
                        )
                    )
                }

                // Seed Transactions (6)
                starterTransactions(uid, now).forEach { (docId, map) ->
                    batch.set(userSubCollection(uid, "transactions").document(docId), map)
                }
                // Seed Investments (3)
                starterInvestments(uid, now).forEach { (docId, map) ->
                    batch.set(userSubCollection(uid, "investments").document(docId), map)
                }
                // Seed Poultry Houses (3)
                starterPoultryHouses(uid, now).forEach { (docId, map) ->
                    batch.set(userSubCollection(uid, "poultryHouses").document(docId), map)
                }
                // Seed Poultry Batches (2)
                starterPoultryBatches(uid, now).forEach { (docId, map) ->
                    batch.set(userSubCollection(uid, "poultryBatches").document(docId), map)
                }
                // Seed Crop Cycles (2)
                starterCropCycles(uid, now).forEach { (docId, map) ->
                    batch.set(userSubCollection(uid, "cropCycles").document(docId), map)
                }
                // Seed Fish Ponds (2)
                starterFishPonds(uid, now).forEach { (docId, map) ->
                    batch.set(userSubCollection(uid, "fishPonds").document(docId), map)
                }
                // Seed Feed Ingredients (3)
                starterFeedIngredients(uid, now).forEach { (docId, map) ->
                    batch.set(userSubCollection(uid, "feedIngredients").document(docId), map)
                }
                // Seed Feed Formulations (2)
                starterFeedFormulations(uid, now).forEach { (docId, map) ->
                    batch.set(userSubCollection(uid, "feedFormulations").document(docId), map)
                }
                // Seed Feed Productions (2)
                starterFeedProductions(uid, now).forEach { (docId, map) ->
                    batch.set(userSubCollection(uid, "feedProductions").document(docId), map)
                }
                // Seed Feed Forecasts (2)
                starterFeedForecasts(uid, now).forEach { (docId, map) ->
                    batch.set(userSubCollection(uid, "feedForecasts").document(docId), map)
                }
                // Seed Feed Store Items (3)
                starterFeedStoreItems(uid, now).forEach { (docId, map) ->
                    batch.set(userSubCollection(uid, "feedStoreItems").document(docId), map)
                }
                // Seed Personnel (6)
                starterPersonnel(uid, now).forEach { (docId, map) ->
                    batch.set(userSubCollection(uid, "personnel").document(docId), map)
                }
                // Seed Payroll (3)
                starterPayroll(uid, now).forEach { (docId, map) ->
                    batch.set(userSubCollection(uid, "payroll").document(docId), map)
                }
                // Seed Tasks (9)
                starterTasks(uid, now).forEach { (docId, map) ->
                    batch.set(userSubCollection(uid, "tasks").document(docId), map)
                }

                batch.commit().await()
            } else if (overrideFarmSettings) {
                userDoc(uid).update(
                    mapOf(
                        "farmName" to safeFarmName,
                        "currency" to safeCurrency,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        }
    }

    suspend fun markHelpNotifyRequested(): Result<Unit> {
        val uid = requireUserId()
        return executeWrite(OperationType.UPDATE, "users/$uid") {
            userDoc(uid).update(
                mapOf(
                    "notifyHelpReady" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun addTransaction(
        refCode: String,
        kind: String,
        title: String,
        subtitle: String,
        categoryTag: String,
        categoryGroup: String,
        amountXaf: Long,
        createdOrder: Long
    ): Result<Unit> {
        val uid = requireUserId()
        val safeTitle = title.trim().take(160)
        if (safeTitle.isEmpty()) return Result.failure(IllegalArgumentException("Enter a description."))
        val safeKind = if (kind == "expense") "expense" else "income"
        val path = "users/$uid/transactions"
        val now = FieldValue.serverTimestamp()
        return executeWrite(OperationType.CREATE, path) {
            userSubCollection(uid, "transactions").add(
                mapOf(
                    "userId" to uid,
                    "refCode" to refCode.trim().take(40).ifBlank { "TX-2026-0001" },
                    "kind" to safeKind,
                    "title" to safeTitle,
                    "subtitle" to subtitle.trim().take(120).ifBlank { "Today" },
                    "categoryTag" to categoryTag.trim().take(60).ifBlank { "Farm sales" },
                    "categoryGroup" to categoryGroup.trim().take(40).ifBlank { "inputs" },
                    "amountXaf" to amountXaf.coerceAtLeast(1L),
                    "status" to "Posted",
                    "createdOrder" to createdOrder.coerceAtLeast(0L),
                    "createdAt" to now,
                    "updatedAt" to now
                )
            ).await()
        }
    }

    suspend fun toggleTransactionStatus(tx: LedgerTransactionEntity): Result<Unit> {
        val uid = requireUserId()
        if (tx.docId.isBlank()) return Result.failure(IllegalArgumentException("Missing transaction ID."))
        val nextStatus = if (tx.status == "Posted") "Draft" else "Posted"
        val path = "users/$uid/transactions/${tx.docId}"
        return executeWrite(OperationType.UPDATE, path) {
            userSubCollection(uid, "transactions").document(tx.docId).update(
                mapOf(
                    "status" to nextStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun addInvestment(title: String, investor: String, capitalXaf: Long): Result<Unit> {
        val uid = requireUserId()
        val safeTitle = title.trim().take(120)
        val safeInvestor = investor.trim().take(100)
        if (safeTitle.isEmpty() || safeInvestor.isEmpty()) {
            return Result.failure(IllegalArgumentException("Enter title and investor name."))
        }
        val path = "users/$uid/investments"
        val now = FieldValue.serverTimestamp()
        return executeWrite(OperationType.CREATE, path) {
            userSubCollection(uid, "investments").add(
                mapOf(
                    "userId" to uid,
                    "title" to safeTitle,
                    "investor" to safeInvestor,
                    "capitalXaf" to capitalXaf.coerceAtLeast(1000L),
                    "spentPercent" to 0,
                    "status" to "Active",
                    "accentTone" to "green",
                    "createdAt" to now,
                    "updatedAt" to now
                )
            ).await()
        }
    }

    suspend fun logInvestmentSpend(inv: InvestmentEntity, deltaPercent: Int = 10): Result<Unit> {
        val uid = requireUserId()
        if (inv.docId.isBlank()) return Result.failure(IllegalArgumentException("Missing investment ID."))
        val next = (inv.spentPercent + deltaPercent).coerceIn(0, 100)
        val nextStatus = if (next >= 100) "Completed" else "Active"
        val path = "users/$uid/investments/${inv.docId}"
        return executeWrite(OperationType.UPDATE, path) {
            userSubCollection(uid, "investments").document(inv.docId).update(
                mapOf(
                    "spentPercent" to next,
                    "status" to nextStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun addPoultryHouse(name: String, blockMeta: String, species: String, capacity: Int): Result<Unit> {
        val uid = requireUserId()
        val safeName = name.trim().take(80)
        val safeSpecies = species.trim().take(60)
        if (safeName.isEmpty() || safeSpecies.isEmpty()) {
            return Result.failure(IllegalArgumentException("Enter house name and species."))
        }
        val path = "users/$uid/poultryHouses"
        val now = FieldValue.serverTimestamp()
        return executeWrite(OperationType.CREATE, path) {
            userSubCollection(uid, "poultryHouses").add(
                mapOf(
                    "userId" to uid,
                    "name" to safeName,
                    "blockMeta" to "${blockMeta.trim()} · capacity ${capacity.coerceAtLeast(1)}".take(140),
                    "birdsCount" to 0,
                    "batchesCount" to 0,
                    "species" to safeSpecies,
                    "occupancyPercent" to 0,
                    "status" to "Active",
                    "accentTone" to "green",
                    "createdAt" to now,
                    "updatedAt" to now
                )
            ).await()
        }
    }

    suspend fun addPoultryBatch(code: String, speciesAndHouse: String, birdCount: Int): Result<Unit> {
        val uid = requireUserId()
        val safeCode = code.trim().take(40)
        val safeHouse = speciesAndHouse.trim().take(100)
        if (safeCode.isEmpty() || safeHouse.isEmpty()) {
            return Result.failure(IllegalArgumentException("Enter batch code and house."))
        }
        val count = birdCount.coerceAtLeast(1)
        val path = "users/$uid/poultryBatches"
        val now = FieldValue.serverTimestamp()
        return executeWrite(OperationType.CREATE, path) {
            userSubCollection(uid, "poultryBatches").add(
                mapOf(
                    "userId" to uid,
                    "code" to safeCode,
                    "speciesAndHouse" to safeHouse,
                    "liveBirds" to count,
                    "initialBirds" to count,
                    "status" to "Active",
                    "createdAt" to now,
                    "updatedAt" to now
                )
            ).await()
        }
    }

    suspend fun logPoultryMortality(batch: PoultryBatchEntity, count: Int): Result<Unit> {
        val uid = requireUserId()
        if (batch.docId.isBlank()) return Result.failure(IllegalArgumentException("Missing batch ID."))
        if (batch.status == "Completed") {
            return Result.failure(IllegalStateException("Completed poultry batches are locked."))
        }
        val nextLive = (batch.liveBirds - count.coerceAtLeast(0)).coerceAtLeast(0)
        val nextStatus = if (nextLive == 0) "Completed" else batch.status
        val path = "users/$uid/poultryBatches/${batch.docId}"
        return executeWrite(OperationType.UPDATE, path) {
            userSubCollection(uid, "poultryBatches").document(batch.docId).update(
                mapOf(
                    "liveBirds" to nextLive,
                    "status" to nextStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun addCropCycle(title: String, datesMeta: String, managerName: String): Result<Unit> {
        val uid = requireUserId()
        val safeTitle = title.trim().take(120)
        val safeDates = datesMeta.trim().take(140)
        if (safeTitle.isEmpty() || safeDates.isEmpty()) {
            return Result.failure(IllegalArgumentException("Enter crop title and dates."))
        }
        val path = "users/$uid/cropCycles"
        val now = FieldValue.serverTimestamp()
        return executeWrite(OperationType.CREATE, path) {
            userSubCollection(uid, "cropCycles").add(
                mapOf(
                    "userId" to uid,
                    "title" to safeTitle,
                    "datesMeta" to safeDates,
                    "detailMeta" to "$safeDates · ${managerName.trim().ifBlank { "Farm Team" }}".take(200),
                    "progressPercent" to 8,
                    "status" to "Planted",
                    "accentTone" to "blue",
                    "createdAt" to now,
                    "updatedAt" to now
                )
            ).await()
        }
    }

    suspend fun advanceCropProgress(crop: CropCycleEntity): Result<Unit> {
        val uid = requireUserId()
        if (crop.docId.isBlank()) return Result.failure(IllegalArgumentException("Missing crop ID."))
        if (crop.status == "Harvested") {
            return Result.failure(IllegalStateException("Harvested crop cycles are already completed."))
        }
        val next = (crop.progressPercent + 10).coerceAtMost(100)
        val nextStatus = when {
            next >= 100 -> "Harvested"
            next >= 25 -> "Growing"
            else -> "Planted"
        }
        val path = "users/$uid/cropCycles/${crop.docId}"
        return executeWrite(OperationType.UPDATE, path) {
            userSubCollection(uid, "cropCycles").document(crop.docId).update(
                mapOf(
                    "progressPercent" to next,
                    "status" to nextStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun addFishPond(name: String, siteMeta: String): Result<Unit> {
        val uid = requireUserId()
        val safeName = name.trim().take(100)
        val safeMeta = siteMeta.trim().take(180)
        if (safeName.isEmpty() || safeMeta.isEmpty()) {
            return Result.failure(IllegalArgumentException("Enter pond name and site details."))
        }
        val path = "users/$uid/fishPonds"
        val now = FieldValue.serverTimestamp()
        return executeWrite(OperationType.CREATE, path) {
            userSubCollection(uid, "fishPonds").add(
                mapOf(
                    "userId" to uid,
                    "name" to safeName,
                    "siteMeta" to safeMeta,
                    "targetLabel" to "To target weight (450 g)",
                    "progressPercent" to 12,
                    "status" to "Active",
                    "createdAt" to now,
                    "updatedAt" to now
                )
            ).await()
        }
    }

    suspend fun logPondGrowthSample(pond: FishPondEntity): Result<Unit> {
        val uid = requireUserId()
        if (pond.docId.isBlank()) return Result.failure(IllegalArgumentException("Missing pond ID."))
        val next = (pond.progressPercent + 8).coerceAtMost(100)
        val path = "users/$uid/fishPonds/${pond.docId}"
        return executeWrite(OperationType.UPDATE, path) {
            userSubCollection(uid, "fishPonds").document(pond.docId).update(
                mapOf(
                    "progressPercent" to next,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun addFeedIngredient(name: String, supplier: String, priceXaf: Long, stockKg: Int): Result<Unit> {
        val uid = requireUserId()
        val safeName = name.trim().take(100)
        val safeSupplier = supplier.trim().take(120)
        if (safeName.isEmpty() || safeSupplier.isEmpty()) {
            return Result.failure(IllegalArgumentException("Enter ingredient name and supplier."))
        }
        val safeStock = stockKg.coerceAtLeast(0)
        val path = "users/$uid/feedIngredients"
        val now = FieldValue.serverTimestamp()
        return executeWrite(OperationType.CREATE, path) {
            userSubCollection(uid, "feedIngredients").add(
                mapOf(
                    "userId" to uid,
                    "name" to safeName,
                    "supplier" to safeSupplier,
                    "priceXaf" to priceXaf.coerceAtLeast(0L),
                    "stockKg" to safeStock,
                    "lowStock" to (safeStock < 50),
                    "createdAt" to now,
                    "updatedAt" to now
                )
            ).await()
        }
    }

    suspend fun restockIngredient(ingredient: FeedIngredientEntity, addKg: Int = 50): Result<Unit> {
        val uid = requireUserId()
        if (ingredient.docId.isBlank()) return Result.failure(IllegalArgumentException("Missing ingredient ID."))
        val nextStock = (ingredient.stockKg + addKg).coerceAtLeast(0)
        val path = "users/$uid/feedIngredients/${ingredient.docId}"
        return executeWrite(OperationType.UPDATE, path) {
            userSubCollection(uid, "feedIngredients").document(ingredient.docId).update(
                mapOf(
                    "stockKg" to nextStock,
                    "lowStock" to (nextStock < 50),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun addFeedFormulation(name: String, meta: String, costXaf: Long): Result<Unit> {
        val uid = requireUserId()
        val safeName = name.trim().take(120)
        val safeMeta = meta.trim().take(140)
        if (safeName.isEmpty() || safeMeta.isEmpty()) {
            return Result.failure(IllegalArgumentException("Enter formulation name and details."))
        }
        val path = "users/$uid/feedFormulations"
        val now = FieldValue.serverTimestamp()
        return executeWrite(OperationType.CREATE, path) {
            userSubCollection(uid, "feedFormulations").add(
                mapOf(
                    "userId" to uid,
                    "name" to safeName,
                    "meta" to safeMeta,
                    "costXaf" to costXaf.coerceAtLeast(0L),
                    "modeTag" to "Manual",
                    "createdAt" to now,
                    "updatedAt" to now
                )
            ).await()
        }
    }

    suspend fun addFeedProduction(name: String, dateAndUser: String, quantityKg: Int, costXaf: Long): Result<Unit> {
        val uid = requireUserId()
        val safeName = name.trim().take(120)
        if (safeName.isEmpty()) return Result.failure(IllegalArgumentException("Enter feed name."))
        val path = "users/$uid/feedProductions"
        val now = FieldValue.serverTimestamp()
        return executeWrite(OperationType.CREATE, path) {
            userSubCollection(uid, "feedProductions").add(
                mapOf(
                    "userId" to uid,
                    "name" to safeName,
                    "dateAndUser" to dateAndUser.trim().take(140).ifBlank { "Today" },
                    "quantityKg" to quantityKg.coerceAtLeast(1),
                    "costXaf" to costXaf.coerceAtLeast(0L),
                    "createdAt" to now,
                    "updatedAt" to now
                )
            ).await()
        }
    }

    suspend fun addFeedForecast(unitName: String, demandMeta: String): Result<Unit> {
        val uid = requireUserId()
        val safeUnit = unitName.trim().take(100)
        val safeDemand = demandMeta.trim().take(160)
        if (safeUnit.isEmpty() || safeDemand.isEmpty()) {
            return Result.failure(IllegalArgumentException("Enter unit and demand details."))
        }
        val path = "users/$uid/feedForecasts"
        val now = FieldValue.serverTimestamp()
        return executeWrite(OperationType.CREATE, path) {
            userSubCollection(uid, "feedForecasts").add(
                mapOf(
                    "userId" to uid,
                    "unitName" to safeUnit,
                    "speciesTag" to "New",
                    "demandMeta" to safeDemand,
                    "progressPercent" to 25,
                    "accentTone" to "green",
                    "createdAt" to now,
                    "updatedAt" to now
                )
            ).await()
        }
    }

    suspend fun addFeedStoreItem(productName: String, stockMeta: String): Result<Unit> {
        val uid = requireUserId()
        val safeProduct = productName.trim().take(120)
        val safeStock = stockMeta.trim().take(160)
        if (safeProduct.isEmpty() || safeStock.isEmpty()) {
            return Result.failure(IllegalArgumentException("Enter product and stock details."))
        }
        val isLow = safeStock.contains("low", ignoreCase = true) || safeStock.contains("20%", ignoreCase = true)
        val path = "users/$uid/feedStoreItems"
        val now = FieldValue.serverTimestamp()
        return executeWrite(OperationType.CREATE, path) {
            userSubCollection(uid, "feedStoreItems").add(
                mapOf(
                    "userId" to uid,
                    "productName" to safeProduct,
                    "stockMeta" to safeStock,
                    "status" to if (isLow) "Low" else "In stock",
                    "createdAt" to now,
                    "updatedAt" to now
                )
            ).await()
        }
    }

    suspend fun toggleFeedStoreStatus(item: FeedStoreItemEntity): Result<Unit> {
        val uid = requireUserId()
        if (item.docId.isBlank()) return Result.failure(IllegalArgumentException("Missing feed store ID."))
        val next = if (item.status == "Low") "In stock" else "Low"
        val path = "users/$uid/feedStoreItems/${item.docId}"
        return executeWrite(OperationType.UPDATE, path) {
            userSubCollection(uid, "feedStoreItems").document(item.docId).update(
                mapOf(
                    "status" to next,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun addPersonnel(name: String, department: String, email: String): Result<Unit> {
        val uid = requireUserId()
        val safeName = name.trim().take(100)
        val safeDept = department.trim().take(80)
        val safeEmail = email.trim().take(160)
        if (safeName.isEmpty() || safeDept.isEmpty() || safeEmail.isEmpty()) {
            return Result.failure(IllegalArgumentException("Enter member name, department, and email."))
        }
        val path = "users/$uid/personnel"
        val now = FieldValue.serverTimestamp()
        return executeWrite(OperationType.CREATE, path) {
            userSubCollection(uid, "personnel").add(
                mapOf(
                    "userId" to uid,
                    "name" to safeName,
                    "department" to safeDept,
                    "email" to safeEmail,
                    "hoursWorked" to 120,
                    "targetHours" to 160,
                    "productivityPercent" to 75,
                    "status" to "Active",
                    "accentTone" to "green",
                    "createdAt" to now,
                    "updatedAt" to now
                )
            ).await()
        }
    }

    suspend fun updatePersonnel(member: PersonnelEntity, status: String, addHours: Int = 0): Result<Unit> {
        val uid = requireUserId()
        if (member.docId.isBlank()) return Result.failure(IllegalArgumentException("Missing personnel ID."))
        val safeStatus = status.takeIf { it in setOf("Active", "On leave", "Suspended") } ?: member.status
        val nextHours = (member.hoursWorked + addHours).coerceAtLeast(0)
        val nextProd: Any = if (safeStatus == "Active") {
            ((nextHours * 100) / member.targetHours.coerceAtLeast(1)).coerceIn(0, 100)
        } else {
            FieldValue.delete()
        }
        val path = "users/$uid/personnel/${member.docId}"
        return executeWrite(OperationType.UPDATE, path) {
            userSubCollection(uid, "personnel").document(member.docId).update(
                mapOf(
                    "status" to safeStatus,
                    "hoursWorked" to nextHours,
                    "productivityPercent" to nextProd,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun addPayroll(employeeName: String, refCode: String, amountXaf: Long): Result<Unit> {
        val uid = requireUserId()
        val safeEmployee = employeeName.trim().take(100)
        if (safeEmployee.isEmpty()) return Result.failure(IllegalArgumentException("Enter employee name."))
        val path = "users/$uid/payroll"
        val now = FieldValue.serverTimestamp()
        return executeWrite(OperationType.CREATE, path) {
            userSubCollection(uid, "payroll").add(
                mapOf(
                    "userId" to uid,
                    "employeeName" to safeEmployee,
                    "refCode" to refCode.trim().take(40).ifBlank { "SAL-2026-1199" },
                    "amountXaf" to amountXaf.coerceAtLeast(1L),
                    "status" to "Processed",
                    "createdAt" to now,
                    "updatedAt" to now
                )
            ).await()
        }
    }

    suspend fun retryPayroll(record: PayrollRecordEntity): Result<Unit> {
        val uid = requireUserId()
        if (record.docId.isBlank()) return Result.failure(IllegalArgumentException("Missing payroll ID."))
        if (record.status == "Processed") {
            return Result.failure(IllegalStateException("Processed salary receipts cannot be modified."))
        }
        val path = "users/$uid/payroll/${record.docId}"
        return executeWrite(OperationType.UPDATE, path) {
            userSubCollection(uid, "payroll").document(record.docId).update(
                mapOf(
                    "status" to "Processed",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun addTask(
        title: String,
        assignee: String,
        department: String,
        deadlineLabel: String,
        targetHours: Int
    ): Result<Unit> {
        val uid = requireUserId()
        val safeTitle = title.trim().take(160)
        val safeAssignee = assignee.trim().take(100)
        if (safeTitle.isEmpty() || safeAssignee.isEmpty()) {
            return Result.failure(IllegalArgumentException("Enter a task title and assignee."))
        }
        val path = "users/$uid/tasks"
        val now = FieldValue.serverTimestamp()
        return executeWrite(OperationType.CREATE, path) {
            userSubCollection(uid, "tasks").add(
                mapOf(
                    "userId" to uid,
                    "title" to safeTitle,
                    "assignee" to safeAssignee,
                    "department" to department.trim().take(80).ifBlank { "Poultry" },
                    "deadlineLabel" to deadlineLabel.trim().take(40).ifBlank { "28 Nov" },
                    "loggedHours" to 0.0,
                    "targetHours" to targetHours.coerceAtLeast(1),
                    "validated" to false,
                    "status" to "Pending",
                    "mine" to true,
                    "overdue" to false,
                    "createdAt" to now,
                    "updatedAt" to now
                )
            ).await()
        }
    }

    suspend fun updateTask(task: TaskEntity, status: String, addHours: Float, validated: Boolean): Result<Unit> {
        val uid = requireUserId()
        if (task.docId.isBlank()) return Result.failure(IllegalArgumentException("Missing task ID."))
        if (task.status == "Completed" && task.validated) {
            return Result.failure(IllegalStateException("Validated completed tasks are locked."))
        }
        val safeStatus = status.takeIf {
            it in setOf("Pending", "In progress", "Submitted", "Completed", "Uncompleted")
        } ?: task.status
        val nextHours = (task.loggedHours + addHours).coerceAtLeast(0f).toDouble()
        val nextOverdue = if (safeStatus == "Completed") false else task.isOverdue
        val path = "users/$uid/tasks/${task.docId}"
        return executeWrite(OperationType.UPDATE, path) {
            userSubCollection(uid, "tasks").document(task.docId).update(
                mapOf(
                    "loggedHours" to nextHours,
                    "status" to safeStatus,
                    "validated" to validated,
                    "overdue" to nextOverdue,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun bulkUploadSampleTasks(): Result<Unit> {
        val uid = requireUserId()
        val path = "users/$uid/tasks"
        val now = FieldValue.serverTimestamp()
        return executeWrite(OperationType.WRITE, path) {
            val batch = db.batch()
            val samples = listOf(
                mapOf(
                    "userId" to uid,
                    "title" to "Check brooder heaters – House B",
                    "assignee" to "Mary Ndzi",
                    "department" to "Poultry",
                    "deadlineLabel" to "27 Nov",
                    "loggedHours" to 1.0,
                    "targetHours" to 2,
                    "validated" to false,
                    "status" to "In progress",
                    "mine" to true,
                    "overdue" to false,
                    "createdAt" to now,
                    "updatedAt" to now
                ),
                mapOf(
                    "userId" to uid,
                    "title" to "Sample pH & oxygen – Pond 2",
                    "assignee" to "Aisha Bello",
                    "department" to "Fishery",
                    "deadlineLabel" to "27 Nov",
                    "loggedHours" to 0.0,
                    "targetHours" to 2,
                    "validated" to false,
                    "status" to "Pending",
                    "mine" to false,
                    "overdue" to false,
                    "createdAt" to now,
                    "updatedAt" to now
                )
            )
            samples.forEach { data ->
                val ref = userSubCollection(uid, "tasks").document()
                batch.set(ref, data)
            }
            batch.commit().await()
        }
    }

    // --- Seed Helpers ---

    private fun starterTransactions(uid: String, now: Any): List<Pair<String, Map<String, Any>>> = listOf(
        "seed_tx_0148" to mapOf(
            "userId" to uid, "refCode" to "TX-2026-0148", "kind" to "income",
            "title" to "Maize sale – Bafoussam Coop", "subtitle" to "16 Nov · Mary N.",
            "categoryTag" to "Crop sales", "categoryGroup" to "crop",
            "amountXaf" to 420_000L, "status" to "Posted", "createdOrder" to 148L,
            "createdAt" to now, "updatedAt" to now
        ),
        "seed_tx_0147" to mapOf(
            "userId" to uid, "refCode" to "TX-2026-0147", "kind" to "expense",
            "title" to "NPK Fertilizer – AgroPlus Douala", "subtitle" to "08 Nov · Paul T.",
            "categoryTag" to "Farm inputs", "categoryGroup" to "inputs",
            "amountXaf" to 128_500L, "status" to "Posted", "createdOrder" to 147L,
            "createdAt" to now, "updatedAt" to now
        ),
        "seed_tx_0146" to mapOf(
            "userId" to uid, "refCode" to "TX-2026-0146", "kind" to "income",
            "title" to "Tilapia harvest – Pond 1", "subtitle" to "11 Nov · Aisha B.",
            "categoryTag" to "Fish sales", "categoryGroup" to "fish",
            "amountXaf" to 275_000L, "status" to "Draft", "createdOrder" to 146L,
            "createdAt" to now, "updatedAt" to now
        ),
        "seed_tx_0145" to mapOf(
            "userId" to uid, "refCode" to "TX-2026-0145", "kind" to "income",
            "title" to "Broiler birds – 120 pcs", "subtitle" to "13 Nov · Mary N.",
            "categoryTag" to "Table birds", "categoryGroup" to "bird",
            "amountXaf" to 540_000L, "status" to "Posted", "createdOrder" to 145L,
            "createdAt" to now, "updatedAt" to now
        ),
        "seed_tx_0144" to mapOf(
            "userId" to uid, "refCode" to "TX-2026-0144", "kind" to "expense",
            "title" to "Broiler starter feed – 40 bags", "subtitle" to "13 Nov · Joel F.",
            "categoryTag" to "Animal feed", "categoryGroup" to "feed",
            "amountXaf" to 210_000L, "status" to "Posted", "createdOrder" to 144L,
            "createdAt" to now, "updatedAt" to now
        ),
        "seed_tx_0143" to mapOf(
            "userId" to uid, "refCode" to "TX-2026-0143", "kind" to "expense",
            "title" to "Monthly wages – field team", "subtitle" to "10 Nov · Kenrique A.",
            "categoryTag" to "Wages", "categoryGroup" to "wages",
            "amountXaf" to 150_000L, "status" to "Posted", "createdOrder" to 143L,
            "createdAt" to now, "updatedAt" to now
        )
    )

    private fun starterInvestments(uid: String, now: Any): List<Pair<String, Map<String, Any>>> = listOf(
        "seed_inv_1" to mapOf(
            "userId" to uid, "title" to "Greenhouse expansion", "investor" to "Ndi Holdings",
            "capitalXaf" to 1_500_000L, "spentPercent" to 73, "status" to "Active",
            "accentTone" to "green", "createdAt" to now, "updatedAt" to now
        ),
        "seed_inv_2" to mapOf(
            "userId" to uid, "title" to "Fish pond liners", "investor" to "Kenrique A.",
            "capitalXaf" to 950_000L, "spentPercent" to 60, "status" to "Active",
            "accentTone" to "blue", "createdAt" to now, "updatedAt" to now
        ),
        "seed_inv_3" to mapOf(
            "userId" to uid, "title" to "Layer house build", "investor" to "Fon Family Fund",
            "capitalXaf" to 950_000L, "spentPercent" to 32, "status" to "Active",
            "accentTone" to "amber", "createdAt" to now, "updatedAt" to now
        )
    )

    private fun starterPoultryHouses(uid: String, now: Any): List<Pair<String, Map<String, Any>>> = listOf(
        "seed_house_a" to mapOf(
            "userId" to uid, "name" to "House A", "blockMeta" to "North block · capacity 2,000",
            "birdsCount" to 1840, "batchesCount" to 1, "species" to "Layer",
            "occupancyPercent" to 92, "status" to "Active", "accentTone" to "amber",
            "createdAt" to now, "updatedAt" to now
        ),
        "seed_house_b" to mapOf(
            "userId" to uid, "name" to "House B", "blockMeta" to "South block · capacity 2,200",
            "birdsCount" to 1900, "batchesCount" to 1, "species" to "Broiler",
            "occupancyPercent" to 86, "status" to "Active", "accentTone" to "green",
            "createdAt" to now, "updatedAt" to now
        ),
        "seed_house_c" to mapOf(
            "userId" to uid, "name" to "House C", "blockMeta" to "East block · capacity 1,500",
            "birdsCount" to 1490, "batchesCount" to 1, "species" to "Cockerel",
            "occupancyPercent" to 99, "status" to "Active", "accentTone" to "blue",
            "createdAt" to now, "updatedAt" to now
        )
    )

    private fun starterPoultryBatches(uid: String, now: Any): List<Pair<String, Map<String, Any>>> = listOf(
        "seed_batch_07" to mapOf(
            "userId" to uid, "code" to "B-2026-07", "speciesAndHouse" to "Layer · House A",
            "liveBirds" to 1840, "initialBirds" to 1900, "status" to "Active",
            "createdAt" to now, "updatedAt" to now
        ),
        "seed_batch_08" to mapOf(
            "userId" to uid, "code" to "B-2026-08", "speciesAndHouse" to "Broiler · House B",
            "liveBirds" to 1900, "initialBirds" to 1950, "status" to "Active",
            "createdAt" to now, "updatedAt" to now
        )
    )

    private fun starterCropCycles(uid: String, now: Any): List<Pair<String, Map<String, Any>>> = listOf(
        "seed_crop_maize" to mapOf(
            "userId" to uid, "title" to "Maize – Field B",
            "datesMeta" to "Planted 12 Aug · harvest 20 Dec",
            "detailMeta" to "Planted 12 Aug · Harvest 20 Dec · 12.5 ha · Paul Tabi",
            "progressPercent" to 78, "status" to "Growing", "accentTone" to "green",
            "createdAt" to now, "updatedAt" to now
        ),
        "seed_crop_cassava" to mapOf(
            "userId" to uid, "title" to "Cassava – Field A",
            "datesMeta" to "Planted 02 Sep · harvest 15 Mar",
            "detailMeta" to "Planted 02 Sep · Harvest 15 Mar · 8.0 ha · Paul Tabi",
            "progressPercent" to 22, "status" to "Planted", "accentTone" to "blue",
            "createdAt" to now, "updatedAt" to now
        )
    )

    private fun starterFishPonds(uid: String, now: Any): List<Pair<String, Map<String, Any>>> = listOf(
        "seed_pond_1" to mapOf(
            "userId" to uid, "name" to "Pond 1 – Tilapia",
            "siteMeta" to "Mfou site · 800 m² · 1.4 m deep · 6,200 fish",
            "targetLabel" to "To target weight (450 g)",
            "progressPercent" to 68, "status" to "Active",
            "createdAt" to now, "updatedAt" to now
        ),
        "seed_pond_2" to mapOf(
            "userId" to uid, "name" to "Pond 2 – Catfish",
            "siteMeta" to "Mfou site · 600 m² · 1.5 m deep · 5,800 fish",
            "targetLabel" to "To target weight (650 g)",
            "progressPercent" to 82, "status" to "Active",
            "createdAt" to now, "updatedAt" to now
        )
    )

    private fun starterFeedIngredients(uid: String, now: Any): List<Pair<String, Map<String, Any>>> = listOf(
        "seed_ing_soya" to mapOf(
            "userId" to uid, "name" to "Soya beans", "supplier" to "Local supplier",
            "priceXaf" to 450L, "stockKg" to 320, "lowStock" to false,
            "createdAt" to now, "updatedAt" to now
        ),
        "seed_ing_fish" to mapOf(
            "userId" to uid, "name" to "Fish Meal", "supplier" to "Coastal Feeds",
            "priceXaf" to 900L, "stockKg" to 140, "lowStock" to false,
            "createdAt" to now, "updatedAt" to now
        ),
        "seed_ing_blood" to mapOf(
            "userId" to uid, "name" to "Blood Meal", "supplier" to "Abattoir Douala",
            "priceXaf" to 700L, "stockKg" to 32, "lowStock" to true,
            "createdAt" to now, "updatedAt" to now
        )
    )

    private fun starterFeedFormulations(uid: String, now: Any): List<Pair<String, Map<String, Any>>> = listOf(
        "seed_form_tilapia" to mapOf(
            "userId" to uid, "name" to "Tilapia grower 35% CP", "meta" to "Tilapia · 18 Nov 2026",
            "costXaf" to 285_000L, "modeTag" to "Auto",
            "createdAt" to now, "updatedAt" to now
        ),
        "seed_form_broiler" to mapOf(
            "userId" to uid, "name" to "Broiler starter 22% CP", "meta" to "Broiler · 15 Nov 2026",
            "costXaf" to 410_000L, "modeTag" to "Manual",
            "createdAt" to now, "updatedAt" to now
        )
    )

    private fun starterFeedProductions(uid: String, now: Any): List<Pair<String, Map<String, Any>>> = listOf(
        "seed_prod_1" to mapOf(
            "userId" to uid, "name" to "Tilapia grower 35% CP", "dateAndUser" to "18 Nov 2026 · Joel F.",
            "quantityKg" to 500, "costXaf" to 285_000L,
            "createdAt" to now, "updatedAt" to now
        ),
        "seed_prod_2" to mapOf(
            "userId" to uid, "name" to "Broiler starter 22% CP", "dateAndUser" to "15 Nov 2026 · Joel F.",
            "quantityKg" to 800, "costXaf" to 410_000L,
            "createdAt" to now, "updatedAt" to now
        )
    )

    private fun starterFeedForecasts(uid: String, now: Any): List<Pair<String, Map<String, Any>>> = listOf(
        "seed_fc_1" to mapOf(
            "userId" to uid, "unitName" to "Tilapia – Pond 1", "speciesTag" to "Tilapia",
            "demandMeta" to "6,200 fish · Total feed 3.4 t · 142 d",
            "progressPercent" to 68, "accentTone" to "blue",
            "createdAt" to now, "updatedAt" to now
        ),
        "seed_fc_2" to mapOf(
            "userId" to uid, "unitName" to "Broilers – House B", "speciesTag" to "Broiler",
            "demandMeta" to "1,900 birds · Total feed 8.0 t · 42 d",
            "progressPercent" to 45, "accentTone" to "amber",
            "createdAt" to now, "updatedAt" to now
        )
    )

    private fun starterFeedStoreItems(uid: String, now: Any): List<Pair<String, Map<String, Any>>> = listOf(
        "seed_store_1" to mapOf(
            "userId" to uid, "productName" to "Tilapia grower (24 × 25 kg)",
            "stockMeta" to "620 kg in store · 62% target", "status" to "In stock",
            "createdAt" to now, "updatedAt" to now
        ),
        "seed_store_2" to mapOf(
            "userId" to uid, "productName" to "Layer mash (18 × 25 kg)",
            "stockMeta" to "450 kg in store · 30% target", "status" to "Low",
            "createdAt" to now, "updatedAt" to now
        ),
        "seed_store_3" to mapOf(
            "userId" to uid, "productName" to "Broiler starter (31 × 25 kg)",
            "stockMeta" to "780 kg in store · 78% target", "status" to "In stock",
            "createdAt" to now, "updatedAt" to now
        )
    )

    private fun starterPersonnel(uid: String, now: Any): List<Pair<String, Map<String, Any>>> = listOf(
        "seed_staff_mary" to mapOf(
            "userId" to uid, "name" to "Mary Ndzi", "department" to "Poultry",
            "email" to "mary@agriva.farm", "hoursWorked" to 142, "targetHours" to 160,
            "productivityPercent" to 89, "status" to "Active", "accentTone" to "green",
            "createdAt" to now, "updatedAt" to now
        ),
        "seed_staff_paul" to mapOf(
            "userId" to uid, "name" to "Paul Tabi", "department" to "Crops",
            "email" to "paul@agriva.farm", "hoursWorked" to 128, "targetHours" to 160,
            "productivityPercent" to 80, "status" to "Active", "accentTone" to "amber",
            "createdAt" to now, "updatedAt" to now
        ),
        "seed_staff_aisha" to mapOf(
            "userId" to uid, "name" to "Aisha Bello", "department" to "Fishery",
            "email" to "aisha@agriva.farm", "hoursWorked" to 96, "targetHours" to 160,
            "productivityPercent" to 60, "status" to "Active", "accentTone" to "blue",
            "createdAt" to now, "updatedAt" to now
        ),
        "seed_staff_joel" to mapOf(
            "userId" to uid, "name" to "Joel Fon", "department" to "Feeding",
            "email" to "joel@agriva.farm", "hoursWorked" to 61, "targetHours" to 160,
            "productivityPercent" to 38, "status" to "Active", "accentTone" to "red",
            "createdAt" to now, "updatedAt" to now
        ),
        "seed_staff_grace" to mapOf(
            "userId" to uid, "name" to "Grace Eto", "department" to "Administration",
            "email" to "grace@agriva.farm", "hoursWorked" to 0, "targetHours" to 160,
            "status" to "On leave", "accentTone" to "amber",
            "createdAt" to now, "updatedAt" to now
        ),
        "seed_staff_samuel" to mapOf(
            "userId" to uid, "name" to "Samuel Nji", "department" to "Construction",
            "email" to "samuel@agriva.farm", "hoursWorked" to 0, "targetHours" to 160,
            "status" to "Suspended", "accentTone" to "red",
            "createdAt" to now, "updatedAt" to now
        )
    )

    private fun starterPayroll(uid: String, now: Any): List<Pair<String, Map<String, Any>>> = listOf(
        "seed_sal_1104" to mapOf(
            "userId" to uid, "employeeName" to "Mary Ndzi", "refCode" to "SAL-2026-1104",
            "amountXaf" to 120_000L, "status" to "Processed",
            "createdAt" to now, "updatedAt" to now
        ),
        "seed_sal_1101" to mapOf(
            "userId" to uid, "employeeName" to "Joel Fon", "refCode" to "SAL-2026-1101",
            "amountXaf" to 95_000L, "status" to "Pending",
            "createdAt" to now, "updatedAt" to now
        ),
        "seed_sal_1100" to mapOf(
            "userId" to uid, "employeeName" to "Grace Eto", "refCode" to "SAL-2026-1100",
            "amountXaf" to 150_000L, "status" to "Failed",
            "createdAt" to now, "updatedAt" to now
        )
    )

    private fun starterTasks(uid: String, now: Any): List<Pair<String, Map<String, Any>>> = listOf(
        "seed_task_1" to mapOf(
            "userId" to uid, "title" to "Spray maize field B", "assignee" to "Paul Tabi",
            "department" to "Crops", "deadlineLabel" to "22 Nov", "loggedHours" to 4.5,
            "targetHours" to 6, "validated" to false, "status" to "In progress",
            "mine" to false, "overdue" to false, "createdAt" to now, "updatedAt" to now
        ),
        "seed_task_2" to mapOf(
            "userId" to uid, "title" to "Weigh broiler batch 4", "assignee" to "Mary Ndzi",
            "department" to "Poultry", "deadlineLabel" to "24 Nov", "loggedHours" to 3.0,
            "targetHours" to 3, "validated" to false, "status" to "Submitted",
            "mine" to true, "overdue" to false, "createdAt" to now, "updatedAt" to now
        ),
        "seed_task_3" to mapOf(
            "userId" to uid, "title" to "Clean pond 2 filters", "assignee" to "Aisha Bello",
            "department" to "Fishery", "deadlineLabel" to "21 Nov", "loggedHours" to 2.0,
            "targetHours" to 2, "validated" to true, "status" to "Completed",
            "mine" to false, "overdue" to false, "createdAt" to now, "updatedAt" to now
        ),
        "seed_task_4" to mapOf(
            "userId" to uid, "title" to "Mix tilapia grower feed", "assignee" to "Joel Fon",
            "department" to "Feeding", "deadlineLabel" to "23 Nov", "loggedHours" to 0.0,
            "targetHours" to 5, "validated" to false, "status" to "Pending",
            "mine" to true, "overdue" to false, "createdAt" to now, "updatedAt" to now
        ),
        "seed_task_5" to mapOf(
            "userId" to uid, "title" to "Repair fence – north block", "assignee" to "Samuel Nji",
            "department" to "Construction", "deadlineLabel" to "18 Nov", "loggedHours" to 1.0,
            "targetHours" to 8, "validated" to false, "status" to "Uncompleted",
            "mine" to false, "overdue" to true, "createdAt" to now, "updatedAt" to now
        ),
        "seed_task_6" to mapOf(
            "userId" to uid, "title" to "Vaccinate House C", "assignee" to "Mary Ndzi",
            "department" to "Poultry", "deadlineLabel" to "25 Nov", "loggedHours" to 0.0,
            "targetHours" to 2, "validated" to false, "status" to "Pending",
            "mine" to true, "overdue" to false, "createdAt" to now, "updatedAt" to now
        ),
        "seed_task_7" to mapOf(
            "userId" to uid, "title" to "Irrigate field E", "assignee" to "Paul Tabi",
            "department" to "Crops", "deadlineLabel" to "24 Nov", "loggedHours" to 5.0,
            "targetHours" to 5, "validated" to false, "status" to "Submitted",
            "mine" to false, "overdue" to false, "createdAt" to now, "updatedAt" to now
        ),
        "seed_task_8" to mapOf(
            "userId" to uid, "title" to "Harvest tilapia – Pond 1", "assignee" to "Aisha Bello",
            "department" to "Fishery", "deadlineLabel" to "26 Nov", "loggedHours" to 2.5,
            "targetHours" to 4, "validated" to false, "status" to "In progress",
            "mine" to true, "overdue" to false, "createdAt" to now, "updatedAt" to now
        ),
        "seed_task_9" to mapOf(
            "userId" to uid, "title" to "Disinfect House A drinkers", "assignee" to "Mary Ndzi",
            "department" to "Poultry", "deadlineLabel" to "19 Nov", "loggedHours" to 1.5,
            "targetHours" to 3, "validated" to false, "status" to "Uncompleted",
            "mine" to false, "overdue" to true, "createdAt" to now, "updatedAt" to now
        )
    )
}
