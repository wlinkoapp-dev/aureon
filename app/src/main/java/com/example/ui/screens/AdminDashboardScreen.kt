package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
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
import com.example.data.model.SetupMaterial
import com.example.data.model.UserProfile
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.StatusPill
import com.example.ui.components.StudioAsyncImage
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldLight
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.HairlineGold
import com.example.ui.theme.NeutralGrey
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianCharcoal
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusPositive
import com.example.ui.theme.StatusPositiveBg
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StatusWarningBg
import com.example.ui.theme.WarmIvory

enum class AdminModule(val label: String) {
    OVERVIEW("Overview"),
    PRODUCTS("Products"),
    CATEGORIES("Categories"),
    SETUPS("Setups"),
    ENQUIRIES("Enquiries"),
    BOOKINGS("Bookings"),
    QUOTATIONS("Quotes"),
    INVENTORY("Inventory"),
    CUSTOMERS("Customers"),
    SETTINGS("Settings")
}

@Composable
fun AdminDashboardScreen(
    isAdmin: Boolean,
    settings: BusinessSettings,
    categories: List<Category>,
    products: List<Product>,
    setups: List<DecorationSetup>,
    setupMaterials: List<SetupMaterial>,
    enquiries: List<Enquiry>,
    bookings: List<Booking>,
    quotations: List<Quotation>,
    customers: List<UserProfile>,
    inventoryLogs: List<InventoryTransaction>,
    selectedEnquiryNotes: List<AdminNote>,
    onObserveNotes: (String) -> Unit,
    onBack: () -> Unit,
    onSeedDefaultCategories: () -> Unit,
    onSeedInitialInventory: () -> Unit,
    onLoadDemoData: () -> Unit,
    onClearDemoData: () -> Unit,
    onSaveCategory: (Category) -> Unit,
    onSaveProduct: (Product) -> Unit,
    onDeleteProduct: (String) -> Unit,
    onAdjustInventory: (Product, InventoryTxType, Long, String) -> Unit,
    onSaveSetup: (DecorationSetup) -> Unit,
    onDeleteSetup: (String) -> Unit,
    onAddSetupMaterial: (SetupMaterial) -> Unit,
    onDeleteSetupMaterial: (String) -> Unit,
    onUpdateEnquiryStatus: (String, EnquiryStatus) -> Unit,
    onAddAdminNote: (String, String) -> Unit,
    onConfirmBooking: (Enquiry, Product?, Double, Double, Double, Double, Double) -> Unit,
    onUpdateBookingStatus: (Booking, BookingStatus, Product?, Double, String) -> Unit,
    onSaveQuotation: (Quotation) -> Unit,
    onSaveSettings: (BusinessSettings) -> Unit,
    onMessage: (String, Boolean) -> Unit,
) {
    BackHandler { onBack() }
    var activeModule by remember { mutableStateOf(AdminModule.PRODUCTS) }

    if (!isAdmin) {
        Column(
            modifier = Modifier.fillMaxSize().background(ObsidianBlack).padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Access Denied", style = MaterialTheme.typography.headlineLarge, color = WarmIvory)
            Spacer(Modifier.height(8.dp))
            Text(
                "Admin dashboard access is strictly restricted to verified AUREON EVENTS owner accounts.",
                style = MaterialTheme.typography.bodyMedium,
                color = NeutralGrey
            )
            Spacer(Modifier.height(20.dp))
            GoldPrimaryButton(text = "Return to App", onClick = onBack)
        }
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(ObsidianBlack)) {
        val isWide = maxWidth >= 720.dp
        Row(modifier = Modifier.fillMaxSize()) {
            if (isWide) {
                NavigationRail(
                    containerColor = ObsidianCharcoal,
                    modifier = Modifier.fillMaxHeight()
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back", tint = WarmIvory)
                    }
                    AdminModule.entries.forEach { mod ->
                        NavigationRailItem(
                            selected = activeModule == mod,
                            onClick = { activeModule = mod },
                            icon = { Text(mod.label.take(2).uppercase(), style = MaterialTheme.typography.labelSmall) },
                            label = { Text(mod.label, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
            }

            Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ObsidianCharcoal)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (!isWide) {
                            IconButton(onClick = onBack) {
                                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back", tint = WarmIvory)
                            }
                        }
                        Column {
                            Text("OWNER ADMIN DASHBOARD", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                            Text(activeModule.label, style = MaterialTheme.typography.titleLarge, color = WarmIvory)
                        }
                    }
                    StatusPill(text = "Verified")
                }

                // Compact scrollable module chips on phones
                if (!isWide) {
                    LazyRow(
                        modifier = Modifier.fillMaxWidth().background(ObsidianCharcoal).padding(bottom = 10.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(AdminModule.entries) { mod ->
                            FilterChip(
                                selected = activeModule == mod,
                                onClick = { activeModule = mod },
                                label = { Text(mod.label) }
                            )
                        }
                    }
                }

                when (activeModule) {
                    AdminModule.OVERVIEW -> AdminOverviewSection(
                        products = products,
                        setups = setups,
                        enquiries = enquiries,
                        bookings = bookings,
                        onSeedCategories = onSeedDefaultCategories,
                        onSeedInitialInventory = onSeedInitialInventory,
                        onLoadDemoData = onLoadDemoData,
                        onClearDemoData = onClearDemoData,
                        onNavigate = { activeModule = it }
                    )
                    AdminModule.PRODUCTS -> AdminProductsSection(
                        categories = categories,
                        products = products,
                        onSeedInitialInventory = onSeedInitialInventory,
                        onSaveProduct = onSaveProduct,
                        onDeleteProduct = onDeleteProduct
                    )
                    AdminModule.CATEGORIES -> AdminCategoriesSection(
                        categories = categories,
                        onSeedDefaults = onSeedDefaultCategories,
                        onSaveCategory = onSaveCategory
                    )
                    AdminModule.SETUPS -> AdminSetupsSection(
                        setups = setups,
                        products = products,
                        setupMaterials = setupMaterials,
                        onSaveSetup = onSaveSetup,
                        onDeleteSetup = onDeleteSetup,
                        onAddMaterial = onAddSetupMaterial,
                        onDeleteMaterial = onDeleteSetupMaterial
                    )
                    AdminModule.ENQUIRIES -> AdminEnquiriesSection(
                        enquiries = enquiries,
                        products = products,
                        bookings = bookings,
                        notes = selectedEnquiryNotes,
                        onObserveNotes = onObserveNotes,
                        onUpdateStatus = onUpdateEnquiryStatus,
                        onAddNote = onAddAdminNote,
                        onConfirmBooking = onConfirmBooking
                    )
                    AdminModule.BOOKINGS -> AdminBookingsSection(
                        bookings = bookings,
                        products = products,
                        onUpdateBooking = onUpdateBookingStatus
                    )
                    AdminModule.QUOTATIONS -> AdminQuotationsSection(
                        quotations = quotations,
                        enquiries = enquiries,
                        settings = settings,
                        onSaveQuotation = onSaveQuotation,
                        onMessage = onMessage
                    )
                    AdminModule.INVENTORY -> AdminInventorySection(
                        products = products,
                        logs = inventoryLogs,
                        onAdjust = onAdjustInventory
                    )
                    AdminModule.CUSTOMERS -> AdminCustomersSection(
                        customers = customers,
                        enquiries = enquiries,
                        bookings = bookings
                    )
                    AdminModule.SETTINGS -> AdminSettingsSection(
                        settings = settings,
                        onSave = onSaveSettings
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminOverviewSection(
    products: List<Product>,
    setups: List<DecorationSetup>,
    enquiries: List<Enquiry>,
    bookings: List<Booking>,
    onSeedCategories: () -> Unit,
    onSeedInitialInventory: () -> Unit,
    onLoadDemoData: () -> Unit,
    onClearDemoData: () -> Unit,
    onNavigate: (AdminModule) -> Unit,
) {
    val activeProds = products.count { it.readyForCustomerListing }
    val draftProds = products.count { !it.readyForCustomerListing }
    val availStock = products.sumOf { it.availableQuantity }
    val reserved = products.sumOf { it.reservedCount }
    val maint = products.sumOf { it.maintenanceCount }
    val upcomingBookings = bookings.count { it.statusEnum == BookingStatus.CONFIRMED || it.statusEnum == BookingStatus.IN_PROGRESS }
    val pendingEnq = enquiries.count { it.statusEnum == EnquiryStatus.NEW_ENQUIRY || it.statusEnum == EnquiryStatus.UNDER_REVIEW }
    val hasDemo = products.any { it.demoData } || setups.any { it.demoData }
    val initialIds = remember { BusinessLogic.initialRealInventoryProducts().map { it.id }.toSet() }
    val missingInitialCount = initialIds.count { id -> products.none { it.id == id } }

    val kpis = listOf(
        "Total Products" to products.size.toString(),
        "Live Listings" to activeProds.toString(),
        "Draft Listings" to draftProds.toString(),
        "Available Stock" to availStock.toString(),
        "Reserved Items" to reserved.toString(),
        "Upcoming Bookings" to upcomingBookings.toString(),
        "Pending Enquiries" to pendingEnq.toString(),
        "Setup Designs" to setups.size.toString(),
        "Under Maintenance" to maint.toString()
    )

    LazyColumn(
        contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GoldPrimaryButton(
                text = "Manage Products & Drafts (${products.size})",
                onClick = { onNavigate(AdminModule.PRODUCTS) },
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                kpis.chunked(2).forEach { pair ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { (label, value) ->
                            Surface(
                                modifier = Modifier.weight(1f),
                                color = ObsidianCharcoal,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, HairlineBorder)
                            ) {
                                Column(Modifier.padding(14.dp)) {
                                    Text(value, style = MaterialTheme.typography.headlineLarge, color = ChampagneGold)
                                    Text(label, style = MaterialTheme.typography.bodySmall, color = NeutralGrey)
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Surface(
                color = ObsidianCharcoal,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, HairlineGold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("STUDIO INVENTORY & ONBOARDING", style = MaterialTheme.typography.labelMedium, color = ChampagneGold)
                    Text(
                        "Import the 17 real AUREON rental items across 5 categories as drafts (no invented prices, quantities, or dimensions). Upload photos, add rental prices, and activate when ready.",
                        style = MaterialTheme.typography.bodySmall,
                        color = NeutralGrey
                    )
                    GoldPrimaryButton(
                        text = if (missingInitialCount > 0) "Import Initial 17 AUREON Items ($missingInitialCount missing)" else "All 17 Initial Items Imported",
                        enabled = missingInitialCount > 0,
                        onClick = onSeedInitialInventory,
                        testTag = "admin_import_initial_inventory_button",
                        modifier = Modifier.fillMaxWidth()
                    )
                    GoldOutlinedButton(
                        text = "Activate 9 Default Categories",
                        onClick = onSeedCategories,
                        modifier = Modifier.fillMaxWidth()
                    )
                    GoldOutlinedButton(
                        text = "Load Clearly-Labeled [DEMO] Test Data",
                        onClick = onLoadDemoData,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (hasDemo) {
                        GoldOutlinedButton(
                            text = "Remove All [DEMO] Test Records",
                            onClick = onClearDemoData,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GoldOutlinedButton("Add Product", onClick = { onNavigate(AdminModule.PRODUCTS) }, modifier = Modifier.weight(1f))
                GoldOutlinedButton("View Enquiries", onClick = { onNavigate(AdminModule.ENQUIRIES) }, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun AdminCategoriesSection(
    categories: List<Category>,
    onSeedDefaults: () -> Unit,
    onSaveCategory: (Category) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(color = ObsidianCharcoal, shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, HairlineGold)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("ADD CATEGORY", style = MaterialTheme.typography.labelMedium, color = ChampagneGold)
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Category Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Short Description") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        GoldPrimaryButton(
                            text = "Save Category",
                            enabled = name.isNotBlank(),
                            modifier = Modifier.weight(1f),
                            onClick = {
                                onSaveCategory(
                                    Category(name = name, description = desc, sortOrder = (categories.size + 1).toLong(), active = true)
                                )
                                name = ""; desc = ""
                            }
                        )
                        GoldOutlinedButton(text = "Seed 9", onClick = onSeedDefaults)
                    }
                }
            }
        }
        items(categories, key = { it.id }) { cat ->
            Surface(color = ObsidianCharcoal, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, HairlineBorder), modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(cat.name, style = MaterialTheme.typography.titleMedium, color = WarmIvory)
                        Text(cat.description, style = MaterialTheme.typography.bodySmall, color = NeutralGrey)
                    }
                    Switch(checked = cat.active, onCheckedChange = { onSaveCategory(cat.copy(active = it)) })
                }
            }
        }
    }
}

@Composable
private fun AdminProductsSection(
    categories: List<Category>,
    products: List<Product>,
    onSeedInitialInventory: () -> Unit,
    onSaveProduct: (Product) -> Unit,
    onDeleteProduct: (String) -> Unit,
) {
    var editingProduct by remember { mutableStateOf<Product?>(null) }
    var statusFilter by remember { mutableStateOf("ALL") } // ALL, LIVE, DRAFT
    var selectedCategoryId by remember { mutableStateOf<String?>(null) }

    val availableCategories = remember(categories) {
        if (categories.isNotEmpty()) categories else BusinessLogic.initialRealCategories()
    }
    val initialIds = remember { BusinessLogic.initialRealInventoryProducts().map { it.id }.toSet() }
    val missingInitialCount = remember(products) { initialIds.count { id -> products.none { it.id == id } } }

    val filtered = remember(products, statusFilter, selectedCategoryId) {
        products.filter { p ->
            val matchesStatus = when (statusFilter) {
                "LIVE" -> p.readyForCustomerListing
                "DRAFT" -> !p.readyForCustomerListing
                else -> true
            }
            val matchesCat = selectedCategoryId == null || p.categoryId == selectedCategoryId
            matchesStatus && matchesCat
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                GoldPrimaryButton(
                    text = "Add New Product",
                    icon = Icons.Outlined.Add,
                    onClick = {
                        val firstCat = availableCategories.firstOrNull()
                        editingProduct = Product(
                            sku = BusinessLogic.generateRef("AUR"),
                            categoryId = firstCat?.id ?: "decoration_structures_and_frames",
                            categoryName = firstCat?.name ?: "Decoration Structures and Frames",
                            active = false
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                if (missingInitialCount > 0) {
                    GoldOutlinedButton(
                        text = "Import Initial 17 Items ($missingInitialCount missing)",
                        onClick = onSeedInitialInventory,
                        testTag = "admin_products_import_button",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Status filter chips
        item {
            val liveCount = products.count { it.readyForCustomerListing }
            val draftCount = products.size - liveCount
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item { FilterChip(selected = statusFilter == "ALL", onClick = { statusFilter = "ALL" }, label = { Text("All (${products.size})") }) }
                item { FilterChip(selected = statusFilter == "LIVE", onClick = { statusFilter = "LIVE" }, label = { Text("Live ($liveCount)") }) }
                item { FilterChip(selected = statusFilter == "DRAFT", onClick = { statusFilter = "DRAFT" }, label = { Text("Drafts ($draftCount)") }) }
            }
        }

        // Category filter chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedCategoryId == null,
                        onClick = { selectedCategoryId = null },
                        label = { Text("All Categories") }
                    )
                }
                items(availableCategories, key = { it.id }) { cat ->
                    FilterChip(
                        selected = selectedCategoryId == cat.id,
                        onClick = { selectedCategoryId = if (selectedCategoryId == cat.id) null else cat.id },
                        label = { Text(cat.name) }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                Surface(
                    color = ObsidianCharcoal,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, HairlineBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("No matching inventory items", style = MaterialTheme.typography.titleMedium, color = WarmIvory)
                        Text(
                            if (products.isEmpty()) "Tap \"Import Initial 17 Items\" to load your draft AUREON rental inventory." else "Try switching status or category filters.",
                            style = MaterialTheme.typography.bodySmall,
                            color = NeutralGrey
                        )
                    }
                }
            }
        } else {
            items(filtered, key = { it.id }) { p ->
                val missing = p.missingPublishRequirements
                Surface(
                    color = ObsidianCharcoal,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, if (p.readyForCustomerListing) HairlineGold else HairlineBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StudioAsyncImage(
                                model = p.allPhotoUrls.firstOrNull() ?: R.drawable.img_catalogue_editorial,
                                contentDescription = p.name,
                                fallbackRes = R.drawable.img_catalogue_editorial,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                            Column(Modifier.weight(1f)) {
                                Text("${p.sku} • ${p.categoryName}", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                                Text(p.name, style = MaterialTheme.typography.titleMedium, color = WarmIvory)
                            }
                            Row {
                                IconButton(onClick = { editingProduct = p }) {
                                    Icon(Icons.Outlined.Edit, contentDescription = "Edit product", tint = ChampagneGoldLight)
                                }
                                IconButton(onClick = { onDeleteProduct(p.id) }) {
                                    Icon(Icons.Outlined.Delete, contentDescription = "Delete product", tint = StatusDanger)
                                }
                            }
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            item {
                                StatusPill(
                                    text = if (p.readyForCustomerListing) "LIVE" else "DRAFT",
                                    containerColor = if (p.readyForCustomerListing) StatusPositiveBg else StatusWarningBg,
                                    contentColor = if (p.readyForCustomerListing) StatusPositive else StatusWarning
                                )
                            }
                            item { StatusPill(text = p.listingModeEnum.label) }
                            if (p.operatorRequired) item { StatusPill(text = "Operator Req.") }
                            if (p.demoData) item { StatusPill(text = "DEMO", containerColor = StatusWarningBg, contentColor = StatusWarning) }
                            if (!p.readyForCustomerListing && missing.isNotEmpty()) {
                                items(missing) { req ->
                                    StatusPill(
                                        text = "Needs: $req",
                                        containerColor = ObsidianBlack,
                                        contentColor = NeutralGrey,
                                        borderColor = HairlineBorder
                                    )
                                }
                            }
                        }
                        val rentLabel = when {
                            (p.rentalPricePerEvent ?: 0.0) > 0.0 -> "${BusinessLogic.formatInr(p.rentalPricePerEvent!!)} / event"
                            (p.rentalPricePerDay ?: 0.0) > 0.0 -> "${BusinessLogic.formatInr(p.rentalPricePerDay!!)} / day"
                            else -> "Rental price not set"
                        }
                        Text(
                            "$rentLabel  •  Qty: ${if (p.totalOwned > 0) "${p.totalOwned} owned (${p.availableQuantity} avail)" else "Not set"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = NeutralGrey
                        )
                    }
                }
            }
        }
    }

    editingProduct?.let { prod ->
        val editorCategories = (availableCategories + BusinessLogic.initialRealCategories())
            .distinctBy { it.id }
            .sortedBy { it.sortOrder }
        ProductEditorDialog(
            initial = prod,
            categories = editorCategories,
            onDismiss = { editingProduct = null },
            onSave = {
                onSaveProduct(it)
                editingProduct = null
            }
        )
    }
}


@Composable
private fun AdminInventorySection(
    products: List<Product>,
    logs: List<InventoryTransaction>,
    onAdjust: (Product, InventoryTxType, Long, String) -> Unit,
) {
    var selectedProduct by remember { mutableStateOf<Product?>(null) }
    var txType by remember { mutableStateOf(InventoryTxType.STOCK_ADD) }
    var deltaText by remember { mutableStateOf("1") }
    var reason by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(products, key = { it.id }) { p ->
            Surface(color = ObsidianCharcoal, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, HairlineBorder), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(p.name, style = MaterialTheme.typography.titleMedium, color = WarmIvory, modifier = Modifier.weight(1f))
                        GoldOutlinedButton("Adjust", onClick = { selectedProduct = p }, modifier = Modifier.height(48.dp))
                    }
                    Text(
                        "Owned: ${p.totalOwned} • Reserved: ${p.reservedCount} • Maint: ${p.maintenanceCount} • Damaged: ${p.damagedCount} • Avail: ${p.availableQuantity}",
                        style = MaterialTheme.typography.bodySmall,
                        color = NeutralGrey
                    )
                }
            }
        }
        item {
            Spacer(Modifier.height(6.dp))
            Text("IMMUTABLE STOCK HISTORY", style = MaterialTheme.typography.labelMedium, color = ChampagneGold)
        }
        items(logs.take(30), key = { it.id }) { log ->
            Surface(color = ObsidianCharcoal, shape = RoundedCornerShape(10.dp), border = BorderStroke(0.75.dp, HairlineBorder), modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text("${log.productName} • ${log.txTypeEnum.label}", style = MaterialTheme.typography.bodySmall, color = WarmIvory)
                        Text(log.reason, style = MaterialTheme.typography.bodySmall, color = NeutralGrey)
                    }
                    Text(
                        if (log.quantityDelta >= 0) "+${log.quantityDelta}" else "${log.quantityDelta}",
                        style = MaterialTheme.typography.titleSmall,
                        color = if (log.quantityDelta >= 0) StatusPositive else StatusDanger
                    )
                }
            }
        }
    }

    selectedProduct?.let { prod ->
        AlertDialog(
            onDismissRequest = { selectedProduct = null },
            containerColor = ObsidianCharcoal,
            title = { Text("Adjust Stock: ${prod.name}", color = WarmIvory) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(InventoryTxType.entries) { t ->
                            FilterChip(selected = txType == t, onClick = { txType = t }, label = { Text(t.label) })
                        }
                    }
                    OutlinedTextField(value = deltaText, onValueChange = { deltaText = it }, label = { Text("Quantity (+/-)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(value = reason, onValueChange = { reason = it }, label = { Text("Reason / Note") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onAdjust(prod, txType, deltaText.toLongOrNull() ?: 1L, reason)
                    selectedProduct = null
                    reason = ""
                }) { Text("Apply", color = ChampagneGold) }
            },
            dismissButton = { TextButton(onClick = { selectedProduct = null }) { Text("Cancel", color = NeutralGrey) } }
        )
    }
}
