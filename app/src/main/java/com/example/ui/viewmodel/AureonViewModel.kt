package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.domain.BusinessLogic
import com.example.data.firebase.AureonRepository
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
import com.example.data.model.SetupMaterial
import com.example.data.model.UserProfile
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ListingFilter(val label: String) {
    ALL("All"),
    RENT("Rent"),
    BUY("Buy")
}

data class CustomSelectionItem(
    val product: Product,
    val quantity: Int = 1,
)

data class ExploreFilterState(
    val searchQuery: String = "",
    val listingFilter: ListingFilter = ListingFilter.ALL,
    val selectedCategoryId: String? = null,
    val maxPrice: Double? = null,
    val onlyAvailable: Boolean = false,
    val eventDate: String = "",
    val supplyTypeFilter: String? = null,
)

data class UiFeedback(
    val message: String,
    val isError: Boolean = false,
    val whatsappMessage: String? = null,
)

class AureonViewModel(
    private val repository: AureonRepository,
) : ViewModel() {

    private companion object {
        const val TAG = "AureonVM"
        const val STOP_MS = 5000L
    }

    private fun <T> safeCatch(flow: kotlinx.coroutines.flow.Flow<T>, label: String, fallback: T) =
        flow.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Stream error ($label)", firestoreError ?: error)
            emit(fallback)
        }

    // --- Public Catalogue Streams ---
    val settings: StateFlow<BusinessSettings> =
        safeCatch(repository.observeBusinessSettings(), "settings", BusinessSettings())
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), BusinessSettings())

    val categories: StateFlow<List<Category>> =
        safeCatch(repository.observeActiveCategories(), "categories", emptyList())
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), emptyList())

    val products: StateFlow<List<Product>> =
        safeCatch(repository.observeActiveProducts(), "products", emptyList())
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), emptyList())

    val setups: StateFlow<List<DecorationSetup>> =
        safeCatch(repository.observeActiveSetups(), "setups", emptyList())
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), emptyList())

    val setupMaterials: StateFlow<List<SetupMaterial>> =
        safeCatch(repository.observeActiveSetupMaterials(), "setupMaterials", emptyList())
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), emptyList())

    // --- Filters & Custom Builder ---
    private val _exploreFilter = MutableStateFlow(ExploreFilterState())
    val exploreFilter: StateFlow<ExploreFilterState> = _exploreFilter.asStateFlow()

    private val _customSelection = MutableStateFlow<List<CustomSelectionItem>>(emptyList())
    val customSelection: StateFlow<List<CustomSelectionItem>> = _customSelection.asStateFlow()

    private val _feedback = MutableSharedFlow<UiFeedback>(extraBufferCapacity = 4)
    val feedback: SharedFlow<UiFeedback> = _feedback.asSharedFlow()

    // --- Session-scoped State ---
    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _userProfile = MutableStateFlow<UserProfile?>(null)
    val userProfile: StateFlow<UserProfile?> = _userProfile.asStateFlow()

    private val _userEnquiries = MutableStateFlow<List<Enquiry>>(emptyList())
    val userEnquiries: StateFlow<List<Enquiry>> = _userEnquiries.asStateFlow()

    private val _userBookings = MutableStateFlow<List<Booking>>(emptyList())
    val userBookings: StateFlow<List<Booking>> = _userBookings.asStateFlow()

    private val _userQuotations = MutableStateFlow<List<Quotation>>(emptyList())
    val userQuotations: StateFlow<List<Quotation>> = _userQuotations.asStateFlow()

    // --- Admin Streams ---
    private val _adminCategories = MutableStateFlow<List<Category>>(emptyList())
    val adminCategories: StateFlow<List<Category>> = _adminCategories.asStateFlow()

    private val _adminProducts = MutableStateFlow<List<Product>>(emptyList())
    val adminProducts: StateFlow<List<Product>> = _adminProducts.asStateFlow()

    private val _adminSetups = MutableStateFlow<List<DecorationSetup>>(emptyList())
    val adminSetups: StateFlow<List<DecorationSetup>> = _adminSetups.asStateFlow()

    private val _adminSetupMaterials = MutableStateFlow<List<SetupMaterial>>(emptyList())
    val adminSetupMaterials: StateFlow<List<SetupMaterial>> = _adminSetupMaterials.asStateFlow()

    private val _adminEnquiries = MutableStateFlow<List<Enquiry>>(emptyList())
    val adminEnquiries: StateFlow<List<Enquiry>> = _adminEnquiries.asStateFlow()

    private val _adminBookings = MutableStateFlow<List<Booking>>(emptyList())
    val adminBookings: StateFlow<List<Booking>> = _adminBookings.asStateFlow()

    private val _adminQuotations = MutableStateFlow<List<Quotation>>(emptyList())
    val adminQuotations: StateFlow<List<Quotation>> = _adminQuotations.asStateFlow()

    private val _adminCustomers = MutableStateFlow<List<UserProfile>>(emptyList())
    val adminCustomers: StateFlow<List<UserProfile>> = _adminCustomers.asStateFlow()

    private val _inventoryLogs = MutableStateFlow<List<InventoryTransaction>>(emptyList())
    val inventoryLogs: StateFlow<List<InventoryTransaction>> = _inventoryLogs.asStateFlow()

    private val _selectedEnquiryNotes = MutableStateFlow<List<AdminNote>>(emptyList())
    val selectedEnquiryNotes: StateFlow<List<AdminNote>> = _selectedEnquiryNotes.asStateFlow()

    private val _activeUid = MutableStateFlow<String?>(null)
    private var userJobs = mutableListOf<Job>()
    private var adminJobs = mutableListOf<Job>()
    private var notesJob: Job? = null

    fun onAuthChanged(user: FirebaseUser?) {
        val uid = user?.uid
        if (uid == _activeUid.value) return
        clearSessionListeners()
        _activeUid.value = uid
        if (user == null || uid.isNullOrBlank()) {
            _isAdmin.value = false
            _userProfile.value = null
            _userEnquiries.value = emptyList()
            _userBookings.value = emptyList()
            _userQuotations.value = emptyList()
            return
        }

        viewModelScope.launch {
            repository.ensureUserProfile(
                displayName = user.displayName ?: user.email?.substringBefore("@") ?: "Customer",
                email = user.email ?: ""
            )
            val adminVerified = repository.checkIsAdmin(uid, user.email, user.isEmailVerified)
            _isAdmin.value = adminVerified
            if (adminVerified) {
                attachAdminListeners()
                repository.seedInitialRealInventory()
                    .onSuccess { count ->
                        if (count > 0) {
                            _feedback.emit(
                                UiFeedback("Loaded $count initial AUREON inventory items as drafts in Admin Dashboard")
                            )
                        }
                    }
                    .onFailure {
                        Log.w(TAG, "Auto-seed initial inventory failed: ${it.localizedMessage}", it)
                    }
            }
        }

        userJobs += viewModelScope.launch {
            safeCatch(repository.observeUserProfile(uid), "profile", null).collect { _userProfile.value = it }
        }
        userJobs += viewModelScope.launch {
            safeCatch(repository.observeUserEnquiries(uid), "userEnquiries", emptyList()).collect { _userEnquiries.value = it }
        }
        userJobs += viewModelScope.launch {
            safeCatch(repository.observeUserBookings(uid), "userBookings", emptyList()).collect { _userBookings.value = it }
        }
        userJobs += viewModelScope.launch {
            safeCatch(repository.observeUserQuotations(uid), "userQuotations", emptyList()).collect { _userQuotations.value = it }
        }
    }

    private fun attachAdminListeners() {
        adminJobs.forEach { it.cancel() }
        adminJobs.clear()
        adminJobs += viewModelScope.launch {
            safeCatch(repository.observeAllCategoriesAdmin(), "adminCats", emptyList()).collect { _adminCategories.value = it }
        }
        adminJobs += viewModelScope.launch {
            safeCatch(repository.observeAllProductsAdmin(), "adminProds", emptyList()).collect { _adminProducts.value = it }
        }
        adminJobs += viewModelScope.launch {
            safeCatch(repository.observeAllSetupsAdmin(), "adminSetups", emptyList()).collect { _adminSetups.value = it }
        }
        adminJobs += viewModelScope.launch {
            safeCatch(repository.observeAllSetupMaterialsAdmin(), "adminMats", emptyList()).collect { _adminSetupMaterials.value = it }
        }
        adminJobs += viewModelScope.launch {
            safeCatch(repository.observeAllEnquiriesAdmin(), "adminEnq", emptyList()).collect { _adminEnquiries.value = it }
        }
        adminJobs += viewModelScope.launch {
            safeCatch(repository.observeAllBookingsAdmin(), "adminBook", emptyList()).collect { _adminBookings.value = it }
        }
        adminJobs += viewModelScope.launch {
            safeCatch(repository.observeAllQuotationsAdmin(), "adminQuotes", emptyList()).collect { _adminQuotations.value = it }
        }
        adminJobs += viewModelScope.launch {
            safeCatch(repository.observeAllCustomersAdmin(), "adminCust", emptyList()).collect { _adminCustomers.value = it }
        }
        adminJobs += viewModelScope.launch {
            safeCatch(repository.observeInventoryTransactionsAdmin(), "invTx", emptyList()).collect { _inventoryLogs.value = it }
        }
    }

    fun observeNotesForEnquiry(enquiryId: String) {
        notesJob?.cancel()
        if (!_isAdmin.value || enquiryId.isBlank()) {
            _selectedEnquiryNotes.value = emptyList()
            return
        }
        notesJob = viewModelScope.launch {
            safeCatch(repository.observeAdminNotes(enquiryId), "adminNotes", emptyList())
                .collect { _selectedEnquiryNotes.value = it }
        }
    }

    fun clearSessionListeners() {
        userJobs.forEach { it.cancel() }
        userJobs.clear()
        adminJobs.forEach { it.cancel() }
        adminJobs.clear()
        notesJob?.cancel()
        notesJob = null
    }

    // --- Filter Actions ---
    fun updateFilter(transform: (ExploreFilterState) -> ExploreFilterState) {
        _exploreFilter.update(transform)
    }

    fun clearFilters() {
        _exploreFilter.value = ExploreFilterState()
    }

    // --- Custom Builder Cart ---
    fun addOrIncrementCustomProduct(product: Product) {
        _customSelection.update { list ->
            val existing = list.firstOrNull { it.product.id == product.id }
            if (existing != null) {
                list.map { if (it.product.id == product.id) it.copy(quantity = it.quantity + 1) else it }
            } else {
                list + CustomSelectionItem(product, 1)
            }
        }
        _feedback.tryEmit(UiFeedback("Added ${product.name} to your custom selection"))
    }

    fun updateCustomQuantity(productId: String, qty: Int) {
        _customSelection.update { list ->
            if (qty <= 0) list.filterNot { it.product.id == productId }
            else list.map { if (it.product.id == productId) it.copy(quantity = qty) else it }
        }
    }

    fun clearCustomSelection() {
        _customSelection.value = emptyList()
    }

    // --- Customer Actions ---
    fun toggleSavedProduct(productId: String) {
        val profile = _userProfile.value
        if (profile == null) {
            _feedback.tryEmit(UiFeedback("Please sign in with Google to save products.", isError = true))
            return
        }
        viewModelScope.launch {
            repository.toggleSavedProduct(productId, profile.savedProductIds)
                .onSuccess {
                    val saved = productId !in profile.savedProductIds
                    _feedback.emit(UiFeedback(if (saved) "Saved to your shortlist" else "Removed from saved"))
                }
                .onFailure { _feedback.emit(UiFeedback(it.localizedMessage ?: "Could not update saved list", isError = true)) }
        }
    }

    fun toggleSavedSetup(setupId: String) {
        val profile = _userProfile.value
        if (profile == null) {
            _feedback.tryEmit(UiFeedback("Please sign in with Google to save setups.", isError = true))
            return
        }
        viewModelScope.launch {
            repository.toggleSavedSetup(setupId, profile.savedSetupIds)
                .onSuccess {
                    val saved = setupId !in profile.savedSetupIds
                    _feedback.emit(UiFeedback(if (saved) "Setup saved to shortlist" else "Removed from saved"))
                }
                .onFailure { _feedback.emit(UiFeedback(it.localizedMessage ?: "Could not update saved list", isError = true)) }
        }
    }

    fun submitEnquiry(enquiry: Enquiry, onSuccess: (String) -> Unit = {}) {
        viewModelScope.launch {
            repository.submitEnquiry(enquiry)
                .onSuccess { refNo ->
                    val waMsg = BusinessLogic.buildEnquiryWhatsAppMessage(
                        customerName = enquiry.customerName,
                        itemTitle = enquiry.itemTitle,
                        quantity = enquiry.quantity,
                        eventDate = enquiry.eventDate.ifBlank { enquiry.rentalStartDate },
                        location = enquiry.eventLocation,
                        referenceNo = refNo
                    )
                    _feedback.emit(
                        UiFeedback(
                            message = "Enquiry submitted ($refNo). Pending studio review.",
                            whatsappMessage = waMsg
                        )
                    )
                    onSuccess(refNo)
                }
                .onFailure {
                    _feedback.emit(
                        UiFeedback(
                            message = it.localizedMessage ?: "Please sign in with Google before submitting an enquiry.",
                            isError = true
                        )
                    )
                }
        }
    }

    fun cancelOwnEnquiry(enquiryId: String) {
        viewModelScope.launch {
            repository.cancelOwnEnquiry(enquiryId)
                .onSuccess { _feedback.emit(UiFeedback("Enquiry cancelled")) }
                .onFailure { _feedback.emit(UiFeedback(it.localizedMessage ?: "Could not cancel enquiry", isError = true)) }
        }
    }

    // --- Admin Actions ---
    fun notifyMessage(msg: String, isError: Boolean = false) {
        _feedback.tryEmit(UiFeedback(msg, isError))
    }

    fun seedDefaultCategories() = launchAdminMutation("Default 9 categories activated") {
        repository.seedDefaultCategories()
    }

    fun seedInitialRealInventory() {
        viewModelScope.launch {
            repository.seedInitialRealInventory()
                .onSuccess { count ->
                    val msg = if (count > 0) {
                        "Imported $count initial AUREON inventory items as drafts (5 real categories ready)"
                    } else {
                        "All 17 initial AUREON inventory items are already in your admin list"
                    }
                    _feedback.emit(UiFeedback(msg))
                }
                .onFailure {
                    _feedback.emit(UiFeedback(it.localizedMessage ?: "Failed to import initial inventory", isError = true))
                }
        }
    }

    fun loadDemoData() = launchAdminMutation("Clearly-labeled [DEMO] sample records loaded for testing") {
        repository.loadLabeledDemoData()
    }

    fun clearDemoData() = launchAdminMutation("All [DEMO] sample records removed") {
        repository.clearDemoData()
    }

    fun saveCategory(category: Category) = launchAdminMutation("Category saved") {
        repository.saveCategory(category)
    }

    fun saveProduct(product: Product, onSaved: (String) -> Unit = {}) {
        viewModelScope.launch {
            repository.saveProduct(product)
                .onSuccess { id ->
                    _feedback.emit(UiFeedback("Product saved"))
                    onSaved(id)
                }
                .onFailure { _feedback.emit(UiFeedback(it.localizedMessage ?: "Failed to save product", isError = true)) }
        }
    }

    fun deleteProduct(productId: String) = launchAdminMutation("Product removed") {
        repository.deleteProduct(productId)
    }

    fun adjustInventory(product: Product, txType: InventoryTxType, delta: Long, reason: String) =
        launchAdminMutation("Inventory updated (${txType.label})") {
            repository.adjustProductInventory(product, txType, delta, reason)
        }

    fun saveSetup(setup: DecorationSetup, onSaved: (String) -> Unit = {}) {
        viewModelScope.launch {
            repository.saveSetup(setup)
                .onSuccess { id ->
                    _feedback.emit(UiFeedback("Setup saved"))
                    onSaved(id)
                }
                .onFailure { _feedback.emit(UiFeedback(it.localizedMessage ?: "Failed to save setup", isError = true)) }
        }
    }

    fun deleteSetup(setupId: String) = launchAdminMutation("Setup removed") {
        repository.deleteSetup(setupId)
    }

    fun addSetupMaterial(material: SetupMaterial) = launchAdminMutation("Material linked to setup") {
        repository.addSetupMaterial(material)
    }

    fun deleteSetupMaterial(materialId: String) = launchAdminMutation("Material removed from setup") {
        repository.deleteSetupMaterial(materialId)
    }

    fun updateEnquiryStatus(enquiryId: String, status: EnquiryStatus) =
        launchAdminMutation("Status updated to ${status.label}") {
            repository.updateEnquiryStatus(enquiryId, status)
        }

    fun addAdminNote(enquiryId: String, noteText: String) =
        launchAdminMutation("Internal note saved (hidden from customer)") {
            repository.addAdminNote(enquiryId, noteText)
        }

    fun confirmBooking(
        enquiry: Enquiry,
        product: Product?,
        rentalAmount: Double,
        securityDeposit: Double,
        deliveryCharge: Double,
        otherCharges: Double,
        advancePaid: Double,
    ) {
        viewModelScope.launch {
            if (product != null) {
                val start = enquiry.rentalStartDate.ifBlank { enquiry.eventDate }
                val end = enquiry.rentalReturnDate.ifBlank { start }
                val available = BusinessLogic.computeAvailableForDates(product, _adminBookings.value, start, end)
                if (available < enquiry.quantity) {
                    _feedback.emit(
                        UiFeedback(
                            "Stock conflict: only $available unit(s) available for $start to $end.",
                            isError = true
                        )
                    )
                    return@launch
                }
            }
            repository.confirmBookingFromEnquiry(
                enquiry, product, rentalAmount, securityDeposit, deliveryCharge, otherCharges, advancePaid
            )
                .onSuccess { ref -> _feedback.emit(UiFeedback("Booking confirmed ($ref) & stock reserved")) }
                .onFailure { _feedback.emit(UiFeedback(it.localizedMessage ?: "Failed to confirm booking", isError = true)) }
        }
    }

    fun updateBookingStatus(
        booking: Booking,
        newStatus: BookingStatus,
        product: Product?,
        advancePaid: Double,
        conditionNotes: String,
    ) = launchAdminMutation("Booking updated to ${newStatus.label}") {
        repository.updateBookingStatusAndRelease(booking, newStatus, product, advancePaid, conditionNotes)
    }

    fun saveQuotation(quotation: Quotation, onSaved: (String) -> Unit = {}) {
        viewModelScope.launch {
            repository.saveQuotation(quotation)
                .onSuccess { qNo ->
                    _feedback.emit(UiFeedback("Quotation saved ($qNo)"))
                    onSaved(qNo)
                }
                .onFailure { _feedback.emit(UiFeedback(it.localizedMessage ?: "Failed to save quotation", isError = true)) }
        }
    }

    fun saveSettings(settings: BusinessSettings) = launchAdminMutation("Studio settings updated") {
        repository.saveBusinessSettings(settings)
    }

    private fun launchAdminMutation(successMsg: String, block: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            block()
                .onSuccess { _feedback.emit(UiFeedback(successMsg)) }
                .onFailure { _feedback.emit(UiFeedback(it.localizedMessage ?: "Action failed", isError = true)) }
        }
    }

    override fun onCleared() {
        super.onCleared()
        clearSessionListeners()
    }
}
