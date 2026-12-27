package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.domain.BusinessLogic
import com.example.data.model.Category
import com.example.data.model.ListingMode
import com.example.data.model.Product
import com.example.data.model.SupplyType
import com.example.ui.components.EditorialEmptyState
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.StudioAsyncImage
import com.example.ui.components.formatProductRentalDisplay
import com.example.ui.components.formatProductSaleDisplay
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldLight
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.HairlineGold
import com.example.ui.theme.NeutralGrey
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianCharcoal
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.StatusPositive
import com.example.ui.theme.StatusPositiveBg
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StatusWarningBg
import com.example.ui.theme.WarmIvory
import com.example.ui.viewmodel.ExploreFilterState
import com.example.ui.viewmodel.ListingFilter

@Composable
fun ExploreScreen(
    categories: List<Category>,
    products: List<Product>,
    filter: ExploreFilterState,
    onUpdateFilter: ((ExploreFilterState) -> ExploreFilterState) -> Unit,
    onClearFilters: () -> Unit,
    onOpenProduct: (Product) -> Unit,
    onOpenCustomBuilder: () -> Unit,
    isAdmin: Boolean = false,
    draftCount: Int = 0,
    onOpenAdmin: () -> Unit = {},
) {
    var showAdvancedFilters by remember { mutableStateOf(false) }

    val filteredProducts = remember(products, filter) {
        products.filter { p ->
            val matchesQuery = filter.searchQuery.isBlank() ||
                p.name.contains(filter.searchQuery, ignoreCase = true) ||
                p.sku.contains(filter.searchQuery, ignoreCase = true) ||
                p.categoryName.contains(filter.searchQuery, ignoreCase = true)

            val matchesMode = when (filter.listingFilter) {
                ListingFilter.ALL -> true
                ListingFilter.RENT -> p.listingModeEnum == ListingMode.RENT || p.listingModeEnum == ListingMode.BOTH
                ListingFilter.BUY -> p.listingModeEnum == ListingMode.SALE || p.listingModeEnum == ListingMode.BOTH
            }

            val matchesCategory = filter.selectedCategoryId == null ||
                p.categoryId == filter.selectedCategoryId

            val matchesAvail = !filter.onlyAvailable || p.availableQuantity > 0

            val matchesSupply = filter.supplyTypeFilter == null || p.supplyType == filter.supplyTypeFilter

            val matchesPrice = filter.maxPrice == null || run {
                val price = when (filter.listingFilter) {
                    ListingFilter.BUY -> p.purchasePrice
                    else -> p.rentalPricePerDay ?: p.rentalPricePerEvent ?: p.purchasePrice
                }
                price == null || price <= filter.maxPrice
            }

            matchesQuery && matchesMode && matchesCategory && matchesAvail && matchesSupply && matchesPrice
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(top = 18.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SectionHeader(
                eyebrow = "Rental & Sales Catalogue",
                title = "Explore Collection",
                subtitle = "${filteredProducts.size} item${if (filteredProducts.size == 1) "" else "s"} matching your view",
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }

        // Search Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = filter.searchQuery,
                    onValueChange = { q -> onUpdateFilter { it.copy(searchQuery = q) } },
                    placeholder = { Text("Search product name or ID...") },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = ChampagneGold) },
                    trailingIcon = {
                        if (filter.searchQuery.isNotBlank()) {
                            IconButton(onClick = { onUpdateFilter { it.copy(searchQuery = "") } }) {
                                Icon(Icons.Outlined.Close, contentDescription = "Clear search", tint = NeutralGrey)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ChampagneGold,
                        unfocusedBorderColor = HairlineBorder,
                        focusedContainerColor = ObsidianCharcoal,
                        unfocusedContainerColor = ObsidianCharcoal,
                        focusedTextColor = WarmIvory,
                        unfocusedTextColor = WarmIvory
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("explore_search_input")
                )
                Surface(
                    color = if (showAdvancedFilters) MaterialTheme.colorScheme.primaryContainer else ObsidianCharcoal,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, if (showAdvancedFilters) ChampagneGold else HairlineBorder)
                ) {
                    IconButton(onClick = { showAdvancedFilters = !showAdvancedFilters }) {
                        Icon(
                            Icons.Outlined.FilterList,
                            contentDescription = "Toggle filters",
                            tint = ChampagneGoldLight
                        )
                    }
                }
            }
        }

        // Rent / Buy / Availability Quick Chips
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(ListingFilter.entries) { mode ->
                    FilterChip(
                        selected = filter.listingFilter == mode,
                        onClick = { onUpdateFilter { it.copy(listingFilter = mode) } },
                        label = { Text(mode.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = ChampagneGoldLight,
                            containerColor = ObsidianCharcoal,
                            labelColor = NeutralGrey
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = filter.listingFilter == mode,
                            borderColor = HairlineBorder,
                            selectedBorderColor = ChampagneGold
                        )
                    )
                }
                item {
                    FilterChip(
                        selected = filter.onlyAvailable,
                        onClick = { onUpdateFilter { it.copy(onlyAvailable = !it.onlyAvailable) } },
                        label = { Text("In Stock") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = StatusPositiveBg,
                            selectedLabelColor = StatusPositive,
                            containerColor = ObsidianCharcoal,
                            labelColor = NeutralGrey
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = filter.onlyAvailable,
                            borderColor = HairlineBorder,
                            selectedBorderColor = StatusPositive
                        )
                    )
                }
            }
        }

        // Category Chips (Active only)
        if (categories.isNotEmpty()) {
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = filter.selectedCategoryId == null,
                            onClick = { onUpdateFilter { it.copy(selectedCategoryId = null) } },
                            label = { Text("All Categories") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ChampagneGold,
                                selectedLabelColor = ObsidianBlack,
                                containerColor = ObsidianElevated,
                                labelColor = WarmIvory
                            ),
                            border = null
                        )
                    }
                    items(categories, key = { it.id }) { cat ->
                        FilterChip(
                            selected = filter.selectedCategoryId == cat.id,
                            onClick = {
                                onUpdateFilter {
                                    it.copy(selectedCategoryId = if (it.selectedCategoryId == cat.id) null else cat.id)
                                }
                            },
                            label = { Text(cat.name) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ChampagneGold,
                                selectedLabelColor = ObsidianBlack,
                                containerColor = ObsidianElevated,
                                labelColor = WarmIvory
                            ),
                            border = null
                        )
                    }
                }
            }
        }

        // Advanced Filter Panel (Event Date, Price Range, Supply Type)
        if (showAdvancedFilters) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    color = ObsidianCharcoal,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, HairlineGold)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("REFINE SEARCH", style = MaterialTheme.typography.labelMedium, color = ChampagneGold)
                        OutlinedTextField(
                            value = filter.eventDate,
                            onValueChange = { d -> onUpdateFilter { it.copy(eventDate = d) } },
                            label = { Text("Preferred Event Date (YYYY-MM-DD)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ChampagneGold,
                                unfocusedBorderColor = HairlineBorder,
                                focusedTextColor = WarmIvory,
                                unfocusedTextColor = WarmIvory
                            )
                        )
                        Text("Max Price Tier", style = MaterialTheme.typography.bodySmall, color = NeutralGrey)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val caps = listOf(null to "Any", 1000.0 to "≤ ₹1K", 3000.0 to "≤ ₹3K", 10000.0 to "≤ ₹10K", 25000.0 to "≤ ₹25K")
                            items(caps) { (cap, label) ->
                                FilterChip(
                                    selected = filter.maxPrice == cap,
                                    onClick = { onUpdateFilter { it.copy(maxPrice = cap) } },
                                    label = { Text(label) }
                                )
                            }
                        }
                        Text("Supply / Equipment Type", style = MaterialTheme.typography.bodySmall, color = NeutralGrey)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = filter.supplyTypeFilter == null,
                                    onClick = { onUpdateFilter { it.copy(supplyTypeFilter = null) } },
                                    label = { Text("All Types") }
                                )
                            }
                            items(SupplyType.entries) { st ->
                                FilterChip(
                                    selected = filter.supplyTypeFilter == st.name,
                                    onClick = { onUpdateFilter { it.copy(supplyTypeFilter = st.name) } },
                                    label = { Text(st.badgeShort) }
                                )
                            }
                        }
                        GoldOutlinedButton(
                            text = "Reset Filters",
                            onClick = onClearFilters,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        // Special Effects Safety Notice Banner when filtering FX
        if (filter.selectedCategoryId == "special_effects" || filter.selectedCategoryId == "special_effects_equipment") {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    color = StatusWarningBg,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, StatusWarning.copy(alpha = 0.5f))
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = StatusWarning, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(
                            "Special effects list exact supply type (Owned, Partner Supplied, Operator-Led, or On Request). Fire-related effects strictly require trained operators, venue approval, permissions, and safety checks.",
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmIvory
                        )
                    }
                }
            }
        }

        if (filteredProducts.isEmpty()) {
            item {
                val showAdminDraftCallout = isAdmin && products.isEmpty()
                EditorialEmptyState(
                    title = when {
                        showAdminDraftCallout && draftCount > 0 -> "$draftCount Draft Item${if (draftCount == 1) "" else "s"} Waiting in Admin"
                        showAdminDraftCallout -> "Manage Inventory in Admin Panel"
                        products.isEmpty() -> "Catalogue Preparing Soon"
                        else -> "No Matching Items"
                    },
                    message = when {
                        showAdminDraftCallout -> "Your initial inventory items are kept as private drafts. Upload photos, enter rental prices, and activate them in Admin Panel to make them visible here."
                        products.isEmpty() -> "AUREON EVENTS keeps its rental catalogue 100% real. Items appear here once photos and rental prices are added and activated."
                        else -> "Try adjusting your filters or submit a custom requirement enquiry."
                    },
                    actionLabel = when {
                        showAdminDraftCallout -> "Open Admin Inventory"
                        products.isEmpty() -> "Request Custom Items"
                        else -> "Clear Filters"
                    },
                    onAction = when {
                        showAdminDraftCallout -> onOpenAdmin
                        products.isEmpty() -> onOpenCustomBuilder
                        else -> onClearFilters
                    },
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
        } else {
            items(filteredProducts, key = { it.id }) { product ->
                CatalogueProductCard(
                    product = product,
                    onClick = { onOpenProduct(product) },
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
        }
    }
}

@Composable
private fun CatalogueProductCard(
    product: Product,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val rentText = formatProductRentalDisplay(product)
    val buyText = formatProductSaleDisplay(product)
    val avail = product.availableQuantity
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("product_card_${product.id}"),
        color = ObsidianCharcoal,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f)
            ) {
                StudioAsyncImage(
                    model = product.mainImageUrl.ifBlank { R.drawable.img_catalogue_editorial },
                    contentDescription = product.name,
                    fallbackRes = R.drawable.img_catalogue_editorial,
                    modifier = Modifier.fillMaxSize()
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StatusPill(text = product.listingModeEnum.label)
                    StatusPill(
                        text = product.supplyTypeEnum.badgeShort,
                        containerColor = ObsidianBlack.copy(alpha = 0.78f),
                        contentColor = WarmIvory,
                        borderColor = HairlineBorder
                    )
                    if (product.demoData) {
                        StatusPill(
                            text = "DEMO",
                            containerColor = StatusWarningBg,
                            contentColor = StatusWarning,
                            borderColor = StatusWarning.copy(alpha = 0.5f)
                        )
                    }
                }
            }
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(product.categoryName.uppercase(), style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                    Text(product.sku, style = MaterialTheme.typography.labelSmall, color = NeutralGrey)
                }
                Text(
                    product.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = WarmIvory,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (rentText != null) {
                        Text(rentText, style = MaterialTheme.typography.titleMedium, color = ChampagneGoldLight, fontWeight = FontWeight.SemiBold)
                    }
                    if (buyText != null) {
                        Text(buyText, style = MaterialTheme.typography.bodyMedium, color = WarmIvory)
                    }
                    if (rentText == null && buyText == null) {
                        Text("Price available on enquiry", style = MaterialTheme.typography.bodySmall, color = NeutralGrey)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(
                        text = if (avail > 0) "$avail available (confirm required)" else "Check availability",
                        containerColor = if (avail > 0) StatusPositiveBg else ObsidianElevated,
                        contentColor = if (avail > 0) StatusPositive else NeutralGrey,
                        borderColor = HairlineBorder
                    )
                    Text("View Details →", style = MaterialTheme.typography.labelLarge, color = ChampagneGold)
                }
            }
        }
    }
}
