package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.domain.BusinessLogic
import com.example.data.model.AdminNote
import com.example.data.model.Booking
import com.example.data.model.BookingStatus
import com.example.data.model.BusinessSettings
import com.example.data.model.Category
import com.example.data.model.DecorationSetup
import com.example.data.model.Enquiry
import com.example.data.model.EnquiryStatus
import com.example.data.model.InventoryTransaction
import com.example.data.model.InventoryTxType
import com.example.data.model.Product
import com.example.data.model.Quotation
import com.example.data.model.QuotationStatus
import com.example.data.model.SetupMaterial
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class AureonRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to continue.")

    private fun mapNonNull(vararg pairs: Pair<String, Any?>): Map<String, Any> {
        val result = linkedMapOf<String, Any>()
        for ((k, v) in pairs) {
            if (v != null) result[k] = v
        }
        return result
    }

    private fun <T> Flow<T>.logFirestoreErrors(op: OperationType, path: String): Flow<T> =
        catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            handleFirestoreError(firestoreError ?: error, op, path)
            throw error
        }

    // --- Admin verification ---
    suspend fun checkIsAdmin(uid: String, email: String?, emailVerified: Boolean): Boolean {
        if (uid.isBlank()) return false
        if (email.equals(BusinessLogic.ADMIN_EMAIL, ignoreCase = true) && emailVerified) return true
        return try {
            val doc = db.collection("admins").document(uid).get().await()
            doc.exists()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "admins/$uid")
            false
        }
    }

    // --- Public Catalogue Streams (No PII) ---
    fun observeBusinessSettings(): Flow<BusinessSettings> =
        db.collection("businessSettings").document("studio")
            .snapshots()
            .map { snap ->
                snap.toObject(BusinessSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: BusinessSettings()
            }
            .logFirestoreErrors(OperationType.GET, "businessSettings/studio")

    fun observeActiveCategories(): Flow<List<Category>> =
        db.collection("categories")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snap ->
                snap.toObjects(Category::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.sortOrder }
            }
            .logFirestoreErrors(OperationType.LIST, "categories")

    fun observeActiveProducts(): Flow<List<Product>> =
        db.collection("products")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snap ->
                snap.toObjects(Product::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .logFirestoreErrors(OperationType.LIST, "products")

    fun observeActiveSetups(): Flow<List<DecorationSetup>> =
        db.collection("setups")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snap ->
                snap.toObjects(DecorationSetup::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .logFirestoreErrors(OperationType.LIST, "setups")

    fun observeActiveSetupMaterials(): Flow<List<SetupMaterial>> =
        db.collection("setupMaterials")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snap ->
                snap.toObjects(SetupMaterial::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .logFirestoreErrors(OperationType.LIST, "setupMaterials")

    // --- Admin Full Collection Streams ---
    fun observeAllCategoriesAdmin(): Flow<List<Category>> =
        db.collection("categories")
            .snapshots()
            .map { snap ->
                snap.toObjects(Category::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.sortOrder }
            }
            .logFirestoreErrors(OperationType.LIST, "categories")

    fun observeAllProductsAdmin(): Flow<List<Product>> =
        db.collection("products")
            .snapshots()
            .map { snap ->
                snap.toObjects(Product::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .logFirestoreErrors(OperationType.LIST, "products")

    fun observeAllSetupsAdmin(): Flow<List<DecorationSetup>> =
        db.collection("setups")
            .snapshots()
            .map { snap ->
                snap.toObjects(DecorationSetup::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .logFirestoreErrors(OperationType.LIST, "setups")

    fun observeAllSetupMaterialsAdmin(): Flow<List<SetupMaterial>> =
        db.collection("setupMaterials")
            .snapshots()
            .map { snap ->
                snap.toObjects(SetupMaterial::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .logFirestoreErrors(OperationType.LIST, "setupMaterials")

    fun observeAllEnquiriesAdmin(): Flow<List<Enquiry>> =
        db.collection("enquiries")
            .snapshots()
            .map { snap ->
                snap.toObjects(Enquiry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .logFirestoreErrors(OperationType.LIST, "enquiries")

    fun observeAllBookingsAdmin(): Flow<List<Booking>> =
        db.collection("bookings")
            .snapshots()
            .map { snap ->
                snap.toObjects(Booking::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .logFirestoreErrors(OperationType.LIST, "bookings")

    fun observeAllQuotationsAdmin(): Flow<List<Quotation>> =
        db.collection("quotations")
            .snapshots()
            .map { snap ->
                snap.toObjects(Quotation::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .logFirestoreErrors(OperationType.LIST, "quotations")

    fun observeAllCustomersAdmin(): Flow<List<UserProfile>> =
        db.collection("users")
            .snapshots()
            .map { snap ->
                snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .logFirestoreErrors(OperationType.LIST, "users")

    fun observeInventoryTransactionsAdmin(): Flow<List<InventoryTransaction>> =
        db.collection("inventoryTransactions")
            .snapshots()
            .map { snap ->
                snap.toObjects(InventoryTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .logFirestoreErrors(OperationType.LIST, "inventoryTransactions")

    fun observeAdminNotes(enquiryId: String): Flow<List<AdminNote>> =
        db.collection("enquiries").document(enquiryId).collection("adminNotes")
            .snapshots()
            .map { snap ->
                snap.toObjects(AdminNote::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .logFirestoreErrors(OperationType.LIST, "enquiries/$enquiryId/adminNotes")

    // --- Authenticated Customer-Scoped Streams ---
    fun observeUserProfile(userId: String): Flow<UserProfile?> =
        db.collection("users").document(userId)
            .snapshots()
            .map { snap ->
                snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .logFirestoreErrors(OperationType.GET, "users/$userId")

    fun observeUserEnquiries(userId: String): Flow<List<Enquiry>> =
        db.collection("enquiries")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snap ->
                snap.toObjects(Enquiry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .logFirestoreErrors(OperationType.LIST, "enquiries")

    fun observeUserBookings(userId: String): Flow<List<Booking>> =
        db.collection("bookings")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snap ->
                snap.toObjects(Booking::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .logFirestoreErrors(OperationType.LIST, "bookings")

    fun observeUserQuotations(userId: String): Flow<List<Quotation>> =
        db.collection("quotations")
            .whereEqualTo("userId", userId)
            .whereIn("status", listOf("APPROVED", "SENT", "ACCEPTED"))
            .snapshots()
            .map { snap ->
                snap.toObjects(Quotation::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .logFirestoreErrors(OperationType.LIST, "quotations")

    // --- User Profile & Saved Items ---
    suspend fun ensureUserProfile(displayName: String, email: String): Result<Unit> = runCatchingMutation(
        OperationType.WRITE,
        "users/${auth.currentUser?.uid ?: "unauth"}"
    ) {
        val uid = requireUserId()
        val docRef = db.collection("users").document(uid)
        val existing = docRef.get().await()
        if (!existing.exists()) {
            docRef.set(
                mapNonNull(
                    "userId" to uid,
                    "displayName" to displayName.take(120),
                    "email" to email.take(200),
                    "savedProductIds" to emptyList<String>(),
                    "savedSetupIds" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun toggleSavedProduct(productId: String, currentIds: List<String>): Result<Unit> =
        runCatchingMutation(OperationType.UPDATE, "users/${auth.currentUser?.uid}/savedProductIds") {
            val uid = requireUserId()
            val updated = if (productId in currentIds) currentIds - productId else (currentIds + productId).take(100)
            db.collection("users").document(uid)
                .update(
                    mapOf(
                        "savedProductIds" to updated,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
        }

    suspend fun toggleSavedSetup(setupId: String, currentIds: List<String>): Result<Unit> =
        runCatchingMutation(OperationType.UPDATE, "users/${auth.currentUser?.uid}/savedSetupIds") {
            val uid = requireUserId()
            val updated = if (setupId in currentIds) currentIds - setupId else (currentIds + setupId).take(100)
            db.collection("users").document(uid)
                .update(
                    mapOf(
                        "savedSetupIds" to updated,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
        }

    // --- Customer Enquiry Mutations ---
    suspend fun submitEnquiry(enquiry: Enquiry): Result<String> {
        val refPath = "enquiries"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("enquiries").document()
            val referenceNo = enquiry.referenceNo.ifBlank { BusinessLogic.generateRef("AUR-ENQ") }
            val payload = mapNonNull(
                "referenceNo" to referenceNo.take(40),
                "userId" to uid,
                "enquiryType" to enquiry.enquiryType,
                "status" to EnquiryStatus.NEW_ENQUIRY.name,
                "customerName" to enquiry.customerName.trim().take(120),
                "phone" to enquiry.phone.trim().take(25),
                "whatsapp" to enquiry.whatsapp.trim().take(25).ifBlank { null },
                "eventDate" to enquiry.eventDate.trim().take(20).ifBlank { null },
                "rentalStartDate" to enquiry.rentalStartDate.trim().take(20).ifBlank { null },
                "rentalReturnDate" to enquiry.rentalReturnDate.trim().take(20).ifBlank { null },
                "eventLocation" to enquiry.eventLocation.trim().take(250),
                "deliveryPreference" to enquiry.deliveryPreference,
                "itemTitle" to enquiry.itemTitle.trim().take(200),
                "itemId" to enquiry.itemId.trim().take(128).ifBlank { null },
                "quantity" to enquiry.quantity.coerceIn(1L, 500L),
                "budget" to enquiry.budget?.takeIf { it >= 0.0 },
                "customEventCategory" to enquiry.customEventCategory.trim().take(80).ifBlank { null },
                "selectedItemsSummary" to enquiry.selectedItemsSummary.trim().take(2000).ifBlank { null },
                "inspirationImageNotes" to enquiry.inspirationImageNotes.trim().take(1000).ifBlank { null },
                "instructions" to enquiry.instructions.trim().take(1500).ifBlank { null },
                "estimatedRentalAmount" to enquiry.estimatedRentalAmount?.takeIf { it >= 0.0 },
                "estimatedSecurityDeposit" to enquiry.estimatedSecurityDeposit?.takeIf { it >= 0.0 },
                "estimatedDeliveryCharge" to enquiry.estimatedDeliveryCharge?.takeIf { it >= 0.0 },
                "estimatedTotal" to enquiry.estimatedTotal?.takeIf { it >= 0.0 },
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(referenceNo)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, refPath)
            Result.failure(e)
        }
    }

    suspend fun cancelOwnEnquiry(enquiryId: String): Result<Unit> =
        runCatchingMutation(OperationType.UPDATE, "enquiries/$enquiryId") {
            requireUserId()
            db.collection("enquiries").document(enquiryId).update(
                mapOf(
                    "status" to EnquiryStatus.CANCELLED.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    // --- Admin Mutations ---
    suspend fun saveBusinessSettings(settings: BusinessSettings): Result<Unit> =
        runCatchingMutation(OperationType.WRITE, "businessSettings/studio") {
            requireUserId()
            db.collection("businessSettings").document("studio").set(
                mapNonNull(
                    "businessName" to settings.businessName.trim().take(120),
                    "tagline" to settings.tagline.trim().take(240),
                    "location" to settings.location.trim().take(200),
                    "phone" to settings.phone.trim().take(40),
                    "whatsapp" to settings.whatsapp.trim().take(40),
                    "instagram" to settings.instagram.trim().take(80),
                    "deliveryChargeFlat" to settings.deliveryChargeFlat.coerceAtLeast(0.0),
                    "rentalPolicies" to settings.rentalPolicies.trim().take(2000),
                    "securityDepositRules" to settings.securityDepositRules.trim().take(2000),
                    "taxPercent" to settings.taxPercent.coerceIn(0.0, 50.0),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    suspend fun seedDefaultCategories(): Result<Unit> =
        runCatchingMutation(OperationType.WRITE, "categories") {
            requireUserId()
            val batch = db.batch()
            BusinessLogic.defaultCategories().forEach { cat ->
                val docRef = db.collection("categories").document(cat.id)
                batch.set(
                    docRef,
                    mapNonNull(
                        "name" to cat.name,
                        "slug" to cat.slug,
                        "description" to cat.description,
                        "iconKey" to cat.iconKey,
                        "sortOrder" to cat.sortOrder,
                        "active" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
        }

    suspend fun seedInitialRealInventory(): Result<Int> = try {
        requireUserId()
        val existingCatIds = db.collection("categories").get().await().documents.map { it.id }.toSet()
        val existingProdIds = db.collection("products").get().await().documents.map { it.id }.toSet()
        val batch = db.batch()
        var createdCount = 0
        var hasWrites = false

        BusinessLogic.initialRealCategories().forEach { cat ->
            if (cat.id !in existingCatIds) {
                val catRef = db.collection("categories").document(cat.id)
                batch.set(
                    catRef,
                    mapNonNull(
                        "name" to cat.name,
                        "slug" to cat.slug,
                        "description" to cat.description,
                        "iconKey" to cat.iconKey,
                        "sortOrder" to cat.sortOrder,
                        "active" to cat.active,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                hasWrites = true
            }
        }

        BusinessLogic.initialRealInventoryProducts().forEach { prod ->
            if (prod.id !in existingProdIds) {
                val prodRef = db.collection("products").document(prod.id)
                batch.set(prodRef, buildProductCreateMap(prod))
                createdCount++
                hasWrites = true
            }
        }

        if (hasWrites) {
            batch.commit().await()
        }
        Result.success(createdCount)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "products+categories")
        Result.failure(e)
    }

    suspend fun loadLabeledDemoData(): Result<Unit> =
        runCatchingMutation(OperationType.WRITE, "products+setups") {
            val uid = requireUserId()
            val batch = db.batch()
            val demoProducts = BusinessLogic.sampleDemoProducts()
            val demoProductRefs = demoProducts.map { prod ->
                val ref = db.collection("products").document()
                batch.set(ref, buildProductCreateMap(prod))
                ref to prod
            }
            val setupRef = db.collection("setups").document()
            batch.set(setupRef, buildSetupCreateMap(BusinessLogic.sampleDemoSetup()))
            demoProductRefs.take(2).forEachIndexed { idx, (prodRef, prod) ->
                val matRef = db.collection("setupMaterials").document()
                batch.set(
                    matRef,
                    mapNonNull(
                        "setupId" to setupRef.id,
                        "productId" to prodRef.id,
                        "productName" to prod.name,
                        "quantityRequired" to if (idx == 0) 2L else 1L,
                        "optionalItem" to false,
                        "notes" to "Demo material link",
                        "active" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                val txRef = db.collection("inventoryTransactions").document()
                batch.set(
                    txRef,
                    mapNonNull(
                        "productId" to prodRef.id,
                        "productName" to prod.name,
                        "txType" to InventoryTxType.STOCK_ADD.name,
                        "quantityDelta" to prod.totalOwned,
                        "referenceNo" to "DEMO-INIT",
                        "reason" to "Demo stock created for workflow testing",
                        "actorUid" to uid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
        }

    suspend fun clearDemoData(): Result<Unit> =
        runCatchingMutation(OperationType.DELETE, "demoData") {
            requireUserId()
            val demoProds = db.collection("products").whereEqualTo("demoData", true).get().await()
            val demoSetups = db.collection("setups").whereEqualTo("demoData", true).get().await()
            val demoSetupIds = demoSetups.documents.map { it.id }.toSet()
            val batch = db.batch()
            demoProds.documents.forEach { batch.delete(it.reference) }
            demoSetups.documents.forEach { batch.delete(it.reference) }
            if (demoSetupIds.isNotEmpty()) {
                val mats = db.collection("setupMaterials").get().await()
                mats.documents.filter { it.getString("setupId") in demoSetupIds }
                    .forEach { batch.delete(it.reference) }
            }
            batch.commit().await()
        }

    suspend fun saveCategory(category: Category): Result<Unit> =
        runCatchingMutation(OperationType.WRITE, "categories") {
            requireUserId()
            val safeId = category.id.ifBlank {
                category.name.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').take(60)
                    .ifBlank { "cat_${System.currentTimeMillis()}" }
            }
            val ref = db.collection("categories").document(safeId)
            if (category.id.isBlank()) {
                ref.set(
                    mapNonNull(
                        "name" to category.name.trim().take(80),
                        "slug" to safeId,
                        "description" to category.description.trim().take(400),
                        "iconKey" to category.iconKey.ifBlank { "sparkles" }.take(40),
                        "sortOrder" to category.sortOrder.coerceIn(0L, 999L),
                        "active" to category.active,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.update(
                    mapNonNull(
                        "name" to category.name.trim().take(80),
                        "slug" to category.slug.ifBlank { safeId }.take(80),
                        "description" to category.description.trim().take(400),
                        "iconKey" to category.iconKey.ifBlank { "sparkles" }.take(40),
                        "sortOrder" to category.sortOrder.coerceIn(0L, 999L),
                        "active" to category.active,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        }

    suspend fun saveProduct(product: Product): Result<String> {
        val path = if (product.id.isBlank()) "products" else "products/${product.id}"
        return try {
            val uid = requireUserId()
            val docRef = if (product.id.isBlank()) {
                db.collection("products").document()
            } else {
                db.collection("products").document(product.id)
            }
            if (product.id.isBlank()) {
                docRef.set(buildProductCreateMap(product)).await()
                if (product.totalOwned > 0) {
                    db.collection("inventoryTransactions").document().set(
                        mapNonNull(
                            "productId" to docRef.id,
                            "productName" to product.name.trim().take(140),
                            "txType" to InventoryTxType.STOCK_ADD.name,
                            "quantityDelta" to product.totalOwned,
                            "referenceNo" to product.sku.take(40),
                            "reason" to "Initial stock added",
                            "actorUid" to uid,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            } else {
                docRef.update(buildProductUpdateMap(product)).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteProduct(productId: String): Result<Unit> =
        runCatchingMutation(OperationType.DELETE, "products/$productId") {
            requireUserId()
            db.collection("products").document(productId).delete().await()
        }

    suspend fun adjustProductInventory(
        product: Product,
        txType: InventoryTxType,
        delta: Long,
        reason: String,
        referenceNo: String = "",
    ): Result<Unit> = runCatchingMutation(OperationType.UPDATE, "products/${product.id}") {
        val uid = requireUserId()
        var newOwned = product.totalOwned
        var newReserved = product.reservedCount
        var newMaintenance = product.maintenanceCount
        var newDamaged = product.damagedCount
        when (txType) {
            InventoryTxType.STOCK_ADD -> newOwned = (newOwned + delta).coerceAtLeast(0L)
            InventoryTxType.STOCK_ADJUST -> newOwned = (newOwned + delta).coerceAtLeast(0L)
            InventoryTxType.MAINTENANCE_IN -> newMaintenance = (newMaintenance + delta.coerceAtLeast(1L)).coerceAtMost(newOwned)
            InventoryTxType.MAINTENANCE_OUT -> newMaintenance = (newMaintenance - delta.coerceAtLeast(1L)).coerceAtLeast(0L)
            InventoryTxType.DAMAGED -> newDamaged = (newDamaged + delta.coerceAtLeast(1L)).coerceAtMost(newOwned)
            InventoryTxType.RESERVED -> newReserved = (newReserved + delta.coerceAtLeast(1L)).coerceAtMost(newOwned)
            InventoryTxType.RELEASED, InventoryTxType.RETURNED_CHECKED -> newReserved = (newReserved - delta.coerceAtLeast(1L)).coerceAtLeast(0L)
        }
        val batch = db.batch()
        batch.update(
            db.collection("products").document(product.id),
            mapOf(
                "totalOwned" to newOwned,
                "reservedCount" to newReserved,
                "maintenanceCount" to newMaintenance,
                "damagedCount" to newDamaged,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.set(
            db.collection("inventoryTransactions").document(),
            mapNonNull(
                "productId" to product.id,
                "productName" to product.name.take(140),
                "txType" to txType.name,
                "quantityDelta" to delta.coerceIn(-1000L, 1000L),
                "referenceNo" to referenceNo.take(40).ifBlank { null },
                "reason" to reason.trim().take(400).ifBlank { txType.label },
                "actorUid" to uid,
                "createdAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()
    }

    suspend fun saveSetup(setup: DecorationSetup): Result<String> {
        val path = if (setup.id.isBlank()) "setups" else "setups/${setup.id}"
        return try {
            requireUserId()
            val docRef = if (setup.id.isBlank()) {
                db.collection("setups").document()
            } else {
                db.collection("setups").document(setup.id)
            }
            if (setup.id.isBlank()) {
                docRef.set(buildSetupCreateMap(setup)).await()
            } else {
                docRef.update(buildSetupUpdateMap(setup)).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteSetup(setupId: String): Result<Unit> =
        runCatchingMutation(OperationType.DELETE, "setups/$setupId") {
            requireUserId()
            db.collection("setups").document(setupId).delete().await()
        }

    suspend fun addSetupMaterial(material: SetupMaterial): Result<Unit> =
        runCatchingMutation(OperationType.CREATE, "setupMaterials") {
            requireUserId()
            db.collection("setupMaterials").document().set(
                mapNonNull(
                    "setupId" to material.setupId,
                    "productId" to material.productId,
                    "productName" to material.productName.trim().take(140),
                    "quantityRequired" to material.quantityRequired.coerceIn(1L, 500L),
                    "optionalItem" to material.optionalItem,
                    "notes" to material.notes.trim().take(300).ifBlank { null },
                    "active" to material.active,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    suspend fun deleteSetupMaterial(materialId: String): Result<Unit> =
        runCatchingMutation(OperationType.DELETE, "setupMaterials/$materialId") {
            requireUserId()
            db.collection("setupMaterials").document(materialId).delete().await()
        }

    suspend fun updateEnquiryStatus(enquiryId: String, status: EnquiryStatus): Result<Unit> =
        runCatchingMutation(OperationType.UPDATE, "enquiries/$enquiryId") {
            requireUserId()
            db.collection("enquiries").document(enquiryId).update(
                mapOf(
                    "status" to status.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    suspend fun addAdminNote(enquiryId: String, noteText: String): Result<Unit> =
        runCatchingMutation(OperationType.CREATE, "enquiries/$enquiryId/adminNotes") {
            val uid = requireUserId()
            db.collection("enquiries").document(enquiryId).collection("adminNotes").document().set(
                mapOf(
                    "noteText" to noteText.trim().take(1000),
                    "authorUid" to uid,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    suspend fun confirmBookingFromEnquiry(
        enquiry: Enquiry,
        product: Product?,
        rentalAmount: Double,
        securityDeposit: Double,
        deliveryCharge: Double,
        otherCharges: Double,
        advancePaid: Double,
    ): Result<String> {
        return try {
            val uid = requireUserId()
            val bookingRef = db.collection("bookings").document()
            val bookingRefNo = BusinessLogic.generateRef("AUR-BK")
            val total = rentalAmount + securityDeposit + deliveryCharge + otherCharges
            val balance = (total - advancePaid).coerceAtLeast(0.0)
            val batch = db.batch()
            batch.set(
                bookingRef,
                mapNonNull(
                    "referenceNo" to bookingRefNo,
                    "enquiryId" to enquiry.id.ifBlank { null },
                    "userId" to enquiry.userId,
                    "customerName" to enquiry.customerName.take(120),
                    "phone" to enquiry.phone.take(25),
                    "eventDate" to enquiry.eventDate.ifBlank { BusinessLogic.todayIso() },
                    "rentalStartDate" to enquiry.rentalStartDate.ifBlank { enquiry.eventDate.ifBlank { BusinessLogic.todayIso() } },
                    "rentalReturnDate" to enquiry.rentalReturnDate.ifBlank { enquiry.eventDate.ifBlank { BusinessLogic.todayIso() } },
                    "eventLocation" to enquiry.eventLocation.take(250),
                    "itemId" to enquiry.itemId.ifBlank { "custom" },
                    "itemName" to enquiry.itemTitle.take(200),
                    "itemType" to if (enquiry.enquiryType == "SETUP" || enquiry.enquiryType == "CUSTOM_SETUP") "SETUP" else "PRODUCT",
                    "quantity" to enquiry.quantity.coerceIn(1L, 500L),
                    "status" to BookingStatus.CONFIRMED.name,
                    "rentalAmount" to rentalAmount.coerceAtLeast(0.0),
                    "securityDeposit" to securityDeposit.coerceAtLeast(0.0),
                    "deliveryCharge" to deliveryCharge.coerceAtLeast(0.0),
                    "otherCharges" to otherCharges.coerceAtLeast(0.0),
                    "totalAmount" to total.coerceAtLeast(0.0),
                    "advancePaid" to advancePaid.coerceAtLeast(0.0),
                    "balanceDue" to balance,
                    "inventoryReleased" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (enquiry.id.isNotBlank()) {
                batch.update(
                    db.collection("enquiries").document(enquiry.id),
                    mapOf(
                        "status" to EnquiryStatus.CONFIRMED.name,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            if (product != null) {
                val newReserved = (product.reservedCount + enquiry.quantity).coerceAtMost(product.totalOwned)
                batch.update(
                    db.collection("products").document(product.id),
                    mapOf(
                        "reservedCount" to newReserved,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.set(
                    db.collection("inventoryTransactions").document(),
                    mapNonNull(
                        "productId" to product.id,
                        "productName" to product.name.take(140),
                        "txType" to InventoryTxType.RESERVED.name,
                        "quantityDelta" to enquiry.quantity,
                        "referenceNo" to bookingRefNo,
                        "reason" to "Reserved for confirmed booking (${enquiry.customerName})",
                        "actorUid" to uid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(bookingRefNo)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "bookings")
            Result.failure(e)
        }
    }

    suspend fun updateBookingStatusAndRelease(
        booking: Booking,
        newStatus: BookingStatus,
        product: Product?,
        advancePaid: Double = booking.advancePaid,
        conditionNotes: String = booking.returnConditionNotes,
    ): Result<Unit> = runCatchingMutation(OperationType.UPDATE, "bookings/${booking.id}") {
        val uid = requireUserId()
        val shouldRelease = !booking.inventoryReleased &&
            (newStatus == BookingStatus.CANCELLED || newStatus == BookingStatus.RETURNED_VERIFIED || newStatus == BookingStatus.COMPLETED)
        val balance = (booking.totalAmount - advancePaid).coerceAtLeast(0.0)
        val batch = db.batch()
        batch.update(
            db.collection("bookings").document(booking.id),
            mapNonNull(
                "status" to newStatus.name,
                "advancePaid" to advancePaid.coerceAtLeast(0.0),
                "balanceDue" to balance,
                "returnConditionNotes" to conditionNotes.trim().take(600).ifBlank { null },
                "inventoryReleased" to (booking.inventoryReleased || shouldRelease),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        if (shouldRelease && product != null) {
            val newReserved = (product.reservedCount - booking.quantity).coerceAtLeast(0L)
            batch.update(
                db.collection("products").document(product.id),
                mapOf(
                    "reservedCount" to newReserved,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val txType = if (newStatus == BookingStatus.CANCELLED) InventoryTxType.RELEASED else InventoryTxType.RETURNED_CHECKED
            batch.set(
                db.collection("inventoryTransactions").document(),
                mapNonNull(
                    "productId" to product.id,
                    "productName" to product.name.take(140),
                    "txType" to txType.name,
                    "quantityDelta" to -booking.quantity,
                    "referenceNo" to booking.referenceNo,
                    "reason" to "${txType.label}: ${conditionNotes.ifBlank { "Booking updated" }}",
                    "actorUid" to uid,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
        }
        batch.commit().await()
    }

    suspend fun saveQuotation(quotation: Quotation): Result<String> {
        val path = if (quotation.id.isBlank()) "quotations" else "quotations/${quotation.id}"
        return try {
            requireUserId()
            val ref = if (quotation.id.isBlank()) {
                db.collection("quotations").document()
            } else {
                db.collection("quotations").document(quotation.id)
            }
            val qNo = quotation.quotationNo.ifBlank { BusinessLogic.generateRef("AUR-QT") }
            val taxAmount = (quotation.subtotalAmount + quotation.transportSetupCharges) * (quotation.taxPercent / 100.0)
            val finalAmount = quotation.subtotalAmount + quotation.securityDeposit + quotation.transportSetupCharges + taxAmount
            val balanceAmount = (finalAmount - quotation.advanceAmount).coerceAtLeast(0.0)
            if (quotation.id.isBlank()) {
                ref.set(
                    mapNonNull(
                        "quotationNo" to qNo,
                        "enquiryId" to quotation.enquiryId.ifBlank { null },
                        "userId" to quotation.userId,
                        "customerName" to quotation.customerName.trim().take(120),
                        "customerPhone" to quotation.customerPhone.trim().take(25).ifBlank { null },
                        "eventDate" to quotation.eventDate.trim().take(20).ifBlank { null },
                        "eventLocation" to quotation.eventLocation.trim().take(250).ifBlank { null },
                        "lineItemsSummary" to quotation.lineItemsSummary.trim().take(3000),
                        "subtotalAmount" to quotation.subtotalAmount.coerceAtLeast(0.0),
                        "securityDeposit" to quotation.securityDeposit.coerceAtLeast(0.0),
                        "transportSetupCharges" to quotation.transportSetupCharges.coerceAtLeast(0.0),
                        "taxPercent" to quotation.taxPercent.coerceIn(0.0, 50.0),
                        "taxAmount" to taxAmount.coerceAtLeast(0.0),
                        "finalAmount" to finalAmount.coerceAtLeast(0.0),
                        "advanceAmount" to quotation.advanceAmount.coerceAtLeast(0.0),
                        "balanceAmount" to balanceAmount,
                        "validityDate" to quotation.validityDate.trim().take(20).ifBlank { null },
                        "termsAndConditions" to quotation.termsAndConditions.trim().take(2000).ifBlank { null },
                        "status" to quotation.status,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.update(
                    mapNonNull(
                        "customerName" to quotation.customerName.trim().take(120),
                        "customerPhone" to quotation.customerPhone.trim().take(25).ifBlank { null },
                        "eventDate" to quotation.eventDate.trim().take(20).ifBlank { null },
                        "eventLocation" to quotation.eventLocation.trim().take(250).ifBlank { null },
                        "lineItemsSummary" to quotation.lineItemsSummary.trim().take(3000),
                        "subtotalAmount" to quotation.subtotalAmount.coerceAtLeast(0.0),
                        "securityDeposit" to quotation.securityDeposit.coerceAtLeast(0.0),
                        "transportSetupCharges" to quotation.transportSetupCharges.coerceAtLeast(0.0),
                        "taxPercent" to quotation.taxPercent.coerceIn(0.0, 50.0),
                        "taxAmount" to taxAmount.coerceAtLeast(0.0),
                        "finalAmount" to finalAmount.coerceAtLeast(0.0),
                        "advanceAmount" to quotation.advanceAmount.coerceAtLeast(0.0),
                        "balanceAmount" to balanceAmount,
                        "validityDate" to quotation.validityDate.trim().take(20).ifBlank { null },
                        "termsAndConditions" to quotation.termsAndConditions.trim().take(2000).ifBlank { null },
                        "status" to quotation.status,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            if (quotation.enquiryId.isNotBlank() && quotation.status == QuotationStatus.SENT.name) {
                db.collection("enquiries").document(quotation.enquiryId).update(
                    mapOf(
                        "status" to EnquiryStatus.QUOTATION_SENT.name,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(qNo)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    private fun buildProductCreateMap(p: Product): Map<String, Any> =
        buildProductUpdateMap(p) + ("createdAt" to FieldValue.serverTimestamp())

    private fun buildProductUpdateMap(p: Product): Map<String, Any> = mapNonNull(
        "sku" to p.sku.trim().take(40).ifBlank { BusinessLogic.generateRef("AUR") },
        "name" to p.name.trim().take(140),
        "categoryId" to p.categoryId.trim().take(128),
        "categoryName" to p.categoryName.trim().take(80),
        "description" to p.description.trim().take(2000).ifBlank { null },
        "mainImageUrl" to p.mainImageUrl.trim().take(1000).ifBlank { null },
        "galleryUrls" to p.galleryUrls.take(10),
        "dimensions" to p.dimensions.trim().take(160).ifBlank { null },
        "material" to p.material.trim().take(160).ifBlank { null },
        "colour" to p.colour.trim().take(120).ifBlank { null },
        "listingMode" to p.listingMode,
        "pricingMethod" to p.pricingMethod,
        "supplyType" to p.supplyType,
        "rentalPricePerDay" to p.rentalPricePerDay?.takeIf { it >= 0.0 },
        "rentalPricePerEvent" to p.rentalPricePerEvent?.takeIf { it >= 0.0 },
        "purchasePrice" to p.purchasePrice?.takeIf { it >= 0.0 },
        "securityDeposit" to p.securityDeposit?.takeIf { it >= 0.0 },
        "minRentalDays" to p.minRentalDays.coerceIn(1L, 365L),
        "rentalTerms" to p.rentalTerms.trim().take(1000).ifBlank { null },
        "deliveryInfo" to p.deliveryInfo.trim().take(500).ifBlank { null },
        "condition" to p.condition,
        "totalOwned" to p.totalOwned.coerceAtLeast(0L),
        "reservedCount" to p.reservedCount.coerceAtLeast(0L),
        "maintenanceCount" to p.maintenanceCount.coerceAtLeast(0L),
        "damagedCount" to p.damagedCount.coerceAtLeast(0L),
        "fireSafetyRequired" to p.fireSafetyRequired,
        "operatorRequired" to p.operatorRequired,
        "safetyNotes" to p.safetyNotes.trim().take(600).ifBlank { null },
        "transportRequirements" to p.transportRequirements.trim().take(600).ifBlank { null },
        "stageHeight" to p.stageHeight.trim().take(120).ifBlank { null },
        "sizeOptions" to p.sizeOptions.trim().take(400).ifBlank { null },
        "setupRequirements" to p.setupRequirements.trim().take(600).ifBlank { null },
        "wattage" to p.wattage.trim().take(80).ifBlank { null },
        "lightingSpecs" to p.lightingSpecs.trim().take(600).ifBlank { null },
        "powerRequirements" to p.powerRequirements.trim().take(400).ifBlank { null },
        "installationRequirements" to p.installationRequirements.trim().take(600).ifBlank { null },
        "assemblyRequirements" to p.assemblyRequirements.trim().take(600).ifBlank { null },
        "compatibleDecorOptions" to p.compatibleDecorOptions.trim().take(600).ifBlank { null },
        "individualPieceDetails" to p.individualPieceDetails.trim().take(800).ifBlank { null },
        "individualPieceRentalEnabled" to p.individualPieceRentalEnabled,
        "individualPieceRentalPrice" to p.individualPieceRentalPrice?.takeIf { it >= 0.0 },
        "finish" to p.finish.trim().take(160).ifBlank { null },
        "featured" to p.featured,
        "active" to p.active,
        "demoData" to p.demoData,
        "updatedAt" to FieldValue.serverTimestamp()
    )

    private fun buildSetupCreateMap(s: DecorationSetup): Map<String, Any> =
        buildSetupUpdateMap(s) + ("createdAt" to FieldValue.serverTimestamp())

    private fun buildSetupUpdateMap(s: DecorationSetup): Map<String, Any> = mapNonNull(
        "name" to s.name.trim().take(140),
        "eventCategory" to s.eventCategory.trim().take(80),
        "labelType" to s.labelType,
        "description" to s.description.trim().take(2000).ifBlank { null },
        "mainImageUrl" to s.mainImageUrl.trim().take(1000).ifBlank { null },
        "galleryUrls" to s.galleryUrls.take(10),
        "theme" to s.theme.trim().take(120).ifBlank { null },
        "colourCombination" to s.colourCombination.trim().take(160).ifBlank { null },
        "suitableEventType" to s.suitableEventType.trim().take(160).ifBlank { null },
        "spaceRequirements" to s.spaceRequirements.trim().take(240).ifBlank { null },
        "setupTimeEstimate" to s.setupTimeEstimate.trim().take(120).ifBlank { null },
        "startingPrice" to s.startingPrice?.takeIf { it >= 0.0 },
        "customisationOptions" to s.customisationOptions.trim().take(600).ifBlank { null },
        "optionalAddOns" to s.optionalAddOns.take(20),
        "available" to s.available,
        "featured" to s.featured,
        "active" to s.active,
        "demoData" to s.demoData,
        "updatedAt" to FieldValue.serverTimestamp()
    )

    private suspend fun runCatchingMutation(
        op: OperationType,
        path: String,
        block: suspend () -> Unit,
    ): Result<Unit> = try {
        block()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, op, path)
        Result.failure(e)
    }
}
