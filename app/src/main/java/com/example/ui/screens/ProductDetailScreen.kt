package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.domain.BusinessLogic
import com.example.data.model.BusinessSettings
import com.example.data.model.DeliveryPreference
import com.example.data.model.Enquiry
import com.example.data.model.EnquiryType
import com.example.data.model.ListingMode
import com.example.data.model.Product
import com.example.ui.components.CostBreakdownCard
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.GoogleSignInButton
import com.example.ui.components.StatusPill
import com.example.ui.components.StudioAsyncImage
import com.example.ui.components.formatProductRentalDisplay
import com.example.ui.components.formatProductSaleDisplay
import com.example.ui.components.openWhatsApp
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

@Composable
fun ProductDetailScreen(
    product: Product,
    settings: BusinessSettings,
    isSignedIn: Boolean,
    isSaved: Boolean,
    defaultCustomerName: String,
    onBack: () -> Unit,
    onToggleSave: () -> Unit,
    onSubmitEnquiry: (Enquiry, (String) -> Unit) -> Unit,
    onAuthError: (String) -> Unit,
    onAddToCustomBuilder: (Product) -> Unit,
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val gallery = remember(product) {
        (listOf(product.mainImageUrl) + product.galleryUrls)
            .filter { it.isNotBlank() }
            .ifEmpty { listOf("") }
    }
    var activePhotoIdx by remember { mutableIntStateOf(0) }
    var purchaseMode by remember(product.id) {
        mutableStateOf(product.listingModeEnum == ListingMode.SALE)
    }

    var customerName by remember(defaultCustomerName) { mutableStateOf(defaultCustomerName) }
    var phone by remember { mutableStateOf("") }
    var whatsapp by remember { mutableStateOf("") }
    var eventDate by remember { mutableStateOf(BusinessLogic.todayIso()) }
    var startDate by remember { mutableStateOf(BusinessLogic.todayIso()) }
    var returnDate by remember { mutableStateOf(BusinessLogic.todayIso()) }
    var eventLocation by remember { mutableStateOf("Pune") }
    var quantityText by remember { mutableStateOf("1") }
    var deliveryPreference by remember { mutableStateOf(DeliveryPreference.DELIVERY) }
    var instructions by remember { mutableStateOf("") }
    var submittedRef by remember { mutableStateOf<String?>(null) }

    val quantity = quantityText.toIntOrNull()?.coerceIn(1, 500) ?: 1
    val breakdown = remember(product, purchaseMode, quantity, startDate, returnDate, deliveryPreference, settings.deliveryChargeFlat) {
        BusinessLogic.calculateEnquiryEstimate(
            product = product,
            isPurchase = purchaseMode,
            quantity = quantity,
            startDateIso = startDate,
            returnDateIso = returnDate,
            deliveryPreference = deliveryPreference,
            defaultDeliveryCharge = settings.deliveryChargeFlat
        )
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = ChampagneGold,
        unfocusedBorderColor = HairlineBorder,
        focusedTextColor = WarmIvory,
        unfocusedTextColor = WarmIvory
    )

    Box(modifier = Modifier.fillMaxSize().background(ObsidianBlack)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Hero Image & Top Actions
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 3f)
                ) {
                    StudioAsyncImage(
                        model = gallery.getOrElse(activePhotoIdx) { "" }.ifBlank { R.drawable.img_catalogue_editorial },
                        contentDescription = product.name,
                        fallbackRes = R.drawable.img_catalogue_editorial,
                        modifier = Modifier.fillMaxSize()
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(color = ObsidianBlack.copy(alpha = 0.72f), shape = CircleShape) {
                            IconButton(onClick = onBack) {
                                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back", tint = WarmIvory)
                            }
                        }
                        Surface(color = ObsidianBlack.copy(alpha = 0.72f), shape = CircleShape) {
                            IconButton(onClick = onToggleSave) {
                                Icon(
                                    if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                    contentDescription = if (isSaved) "Remove from saved" else "Save product",
                                    tint = ChampagneGold
                                )
                            }
                        }
                    }
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatusPill(text = product.listingModeEnum.label)
                        StatusPill(
                            text = product.supplyTypeEnum.label,
                            containerColor = ObsidianBlack.copy(alpha = 0.85f),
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
                if (gallery.size > 1) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(gallery) { idx, url ->
                            StudioAsyncImage(
                                model = url.ifBlank { R.drawable.img_catalogue_editorial },
                                contentDescription = "Gallery image ${idx + 1}",
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .border(
                                        width = if (idx == activePhotoIdx) 2.dp else 1.dp,
                                        color = if (idx == activePhotoIdx) ChampagneGold else HairlineBorder,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { activePhotoIdx = idx }
                            )
                        }
                    }
                }
            }

            // Title & Pricing
            item {
                Column(modifier = Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(product.categoryName.uppercase(), style = MaterialTheme.typography.labelMedium, color = ChampagneGold)
                        Text("ID: ${product.sku}", style = MaterialTheme.typography.labelSmall, color = NeutralGrey)
                    }
                    Text(product.name, style = MaterialTheme.typography.headlineLarge, color = WarmIvory)
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        formatProductRentalDisplay(product)?.let {
                            Text(it, style = MaterialTheme.typography.titleLarge, color = ChampagneGoldLight, fontWeight = FontWeight.SemiBold)
                        }
                        formatProductSaleDisplay(product)?.let {
                            Text(it, style = MaterialTheme.typography.titleMedium, color = WarmIvory)
                        }
                    }
                    if (product.securityDeposit != null && product.securityDeposit > 0.0 && product.listingModeEnum != ListingMode.SALE) {
                        Text(
                            "Refundable Security Deposit: ${BusinessLogic.formatInr(product.securityDeposit)} / unit (separate from rental)",
                            style = MaterialTheme.typography.bodySmall,
                            color = NeutralGrey
                        )
                    }
                    if (product.description.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(product.description, style = MaterialTheme.typography.bodyLarge, color = WarmIvory.copy(alpha = 0.88f))
                    }
                }
            }

            // Fire / Operator Safety Warning (Special Effects)
            if (product.operatorRequired ||
                product.fireSafetyRequired ||
                product.categoryId == "special_effects" ||
                product.categoryId == "special_effects_equipment"
            ) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                        color = StatusWarningBg,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, StatusWarning.copy(alpha = 0.55f))
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                            Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = StatusWarning, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(10.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Supply Type: ${product.supplyTypeEnum.label}", style = MaterialTheme.typography.titleSmall, color = StatusWarning)
                                Text(
                                    product.safetyNotes.ifBlank {
                                        "Special effects involving sparks, CO2, fog, or fire are strictly provided with trained operators and require venue approval, permissions, and safety checks."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = WarmIvory
                                )
                            }
                        }
                    }
                }
            }

            // Stock & Availability Card (transparent formula, never promises before confirm)
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    color = ObsidianCharcoal,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, HairlineBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("INVENTORY SNAPSHOT", style = MaterialTheme.typography.labelMedium, color = ChampagneGold)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            StockStat("Owned", product.totalOwned.toString())
                            StockStat("Reserved", product.reservedCount.toString())
                            StockStat("Maint.", product.maintenanceCount.toString())
                            StockStat("Available*", product.availableQuantity.toString(), highlight = product.availableQuantity > 0)
                        }
                        Text(
                            "*Stock is only reserved once AUREON EVENTS confirms your booking for overlapping dates.",
                            style = MaterialTheme.typography.bodySmall,
                            color = NeutralGrey
                        )
                    }
                }
            }

            // Specifications Table
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    color = ObsidianCharcoal,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, HairlineBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("SPECIFICATIONS & TERMS", style = MaterialTheme.typography.labelMedium, color = ChampagneGold)
                        SpecRow("Dimensions", product.dimensions.ifBlank { "Shared on enquiry" })
                        SpecRow("Material", product.material.ifBlank { "Shared on enquiry" })
                        SpecRow("Colour", product.colour.ifBlank { "As pictured" })
                        if (product.finish.isNotBlank()) SpecRow("Finish", product.finish)
                        SpecRow("Condition", product.conditionEnum.label)
                        SpecRow("Min. Rental Duration", "${product.minRentalDays} day(s)")
                        SpecRow("Pricing Method", product.pricingMethodEnum.label)
                        if (product.operatorRequired) SpecRow("Operator Requirement", "Trained operator required")
                        if (product.transportRequirements.isNotBlank()) SpecRow("Transport Requirements", product.transportRequirements)
                        if (product.stageHeight.isNotBlank()) SpecRow("Stage Height", product.stageHeight)
                        if (product.sizeOptions.isNotBlank()) SpecRow("Size Options", product.sizeOptions)
                        if (product.setupRequirements.isNotBlank()) SpecRow("Setup Requirements", product.setupRequirements)
                        if (product.wattage.isNotBlank()) SpecRow("Wattage", product.wattage)
                        if (product.lightingSpecs.isNotBlank()) SpecRow("Lighting Specs", product.lightingSpecs)
                        if (product.powerRequirements.isNotBlank()) SpecRow("Power Requirements", product.powerRequirements)
                        if (product.installationRequirements.isNotBlank()) SpecRow("Installation Requirements", product.installationRequirements)
                        if (product.assemblyRequirements.isNotBlank()) SpecRow("Assembly Requirements", product.assemblyRequirements)
                        if (product.compatibleDecorOptions.isNotBlank()) SpecRow("Compatible Decoration", product.compatibleDecorOptions)
                        if (product.individualPieceDetails.isNotBlank()) SpecRow("Individual Pieces", product.individualPieceDetails)
                        if (product.individualPieceRentalEnabled) {
                            SpecRow(
                                "Individual Piece Rental",
                                product.individualPieceRentalPrice?.takeIf { it > 0.0 }?.let { BusinessLogic.formatInr(it) }
                                    ?: "Available on enquiry"
                            )
                        }
                        if (product.deliveryInfo.isNotBlank()) SpecRow("Delivery / Pickup", product.deliveryInfo)
                        if (product.rentalTerms.isNotBlank()) SpecRow("Rental Terms", product.rentalTerms)
                    }
                }
            }

            // Add to Custom Builder quick button
            item {
                GoldOutlinedButton(
                    text = "Add to Custom Setup Builder",
                    onClick = { onAddToCustomBuilder(product) },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
                )
            }

            // Rental / Purchase Booking Enquiry Form
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    color = ObsidianCharcoal,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, HairlineGold)
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("SUBMIT BOOKING ENQUIRY", style = MaterialTheme.typography.labelMedium, color = ChampagneGold)
                        Text(
                            "Enquiries do not reserve stock automatically. AUREON EVENTS reviews availability and shares a final quotation.",
                            style = MaterialTheme.typography.bodySmall,
                            color = NeutralGrey
                        )

                        if (product.listingModeEnum == ListingMode.BOTH) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                FilterChip(
                                    selected = !purchaseMode,
                                    onClick = { purchaseMode = false },
                                    label = { Text("Rent") }
                                )
                                FilterChip(
                                    selected = purchaseMode,
                                    onClick = { purchaseMode = true },
                                    label = { Text("Purchase") }
                                )
                            }
                        }

                        if (!isSignedIn) {
                            Text(
                                "Sign in with Google to track this enquiry, receive official quotations, and check booking status.",
                                style = MaterialTheme.typography.bodySmall,
                                color = ChampagneGoldLight
                            )
                            GoogleSignInButton(
                                text = "Sign in to Submit Enquiry",
                                onAuthSuccess = {},
                                onAuthError = onAuthError
                            )
                        }

                        OutlinedTextField(
                            value = customerName,
                            onValueChange = { customerName = it },
                            label = { Text("Customer Name *") },
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = phone,
                                onValueChange = { phone = it },
                                label = { Text("Phone *") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                colors = fieldColors,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = whatsapp,
                                onValueChange = { whatsapp = it },
                                label = { Text("WhatsApp") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                colors = fieldColors,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        OutlinedTextField(
                            value = eventDate,
                            onValueChange = { eventDate = it },
                            label = { Text("Event Date (YYYY-MM-DD)") },
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (!purchaseMode) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = startDate,
                                    onValueChange = { startDate = it },
                                    label = { Text("Rental Start") },
                                    singleLine = true,
                                    colors = fieldColors,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = returnDate,
                                    onValueChange = { returnDate = it },
                                    label = { Text("Return Date") },
                                    singleLine = true,
                                    colors = fieldColors,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = eventLocation,
                                onValueChange = { eventLocation = it },
                                label = { Text("Event Location *") },
                                singleLine = true,
                                colors = fieldColors,
                                modifier = Modifier.weight(2f)
                            )
                            OutlinedTextField(
                                value = quantityText,
                                onValueChange = { quantityText = it.filter(Char::isDigit) },
                                label = { Text("Qty *") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = fieldColors,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Text("Delivery Preference", style = MaterialTheme.typography.bodySmall, color = NeutralGrey)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            itemsIndexed(DeliveryPreference.entries) { _, pref ->
                                FilterChip(
                                    selected = deliveryPreference == pref,
                                    onClick = { deliveryPreference = pref },
                                    label = { Text(pref.label) }
                                )
                            }
                        }

                        OutlinedTextField(
                            value = instructions,
                            onValueChange = { instructions = it },
                            label = { Text("Additional Instructions") },
                            minLines = 2,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )

                        CostBreakdownCard(breakdown = breakdown)

                        GoldPrimaryButton(
                            text = if (purchaseMode) "Submit Purchase Enquiry" else "Submit Rental Enquiry",
                            enabled = isSignedIn && customerName.isNotBlank() && phone.length >= 6 && eventLocation.isNotBlank(),
                            testTag = "submit_product_enquiry_button",
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                val enq = Enquiry(
                                    enquiryType = if (purchaseMode) EnquiryType.PURCHASE.name else EnquiryType.RENTAL.name,
                                    customerName = customerName,
                                    phone = phone,
                                    whatsapp = whatsapp.ifBlank { phone },
                                    eventDate = eventDate,
                                    rentalStartDate = if (purchaseMode) "" else startDate,
                                    rentalReturnDate = if (purchaseMode) "" else returnDate,
                                    eventLocation = eventLocation,
                                    deliveryPreference = deliveryPreference.name,
                                    itemTitle = product.name,
                                    itemId = product.id,
                                    quantity = quantity.toLong(),
                                    instructions = instructions,
                                    estimatedRentalAmount = breakdown.rentalOrPurchaseAmount,
                                    estimatedSecurityDeposit = breakdown.securityDeposit,
                                    estimatedDeliveryCharge = breakdown.deliveryCharge,
                                    estimatedTotal = breakdown.estimatedTotal
                                )
                                onSubmitEnquiry(enq) { ref -> submittedRef = ref }
                            }
                        )

                        if (submittedRef != null) {
                            Surface(
                                color = StatusPositiveBg,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, StatusPositive.copy(alpha = 0.5f))
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        "Enquiry received! Ref: $submittedRef",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = StatusPositive
                                    )
                                    Text(
                                        "Tap below to open WhatsApp with your prefilled summary. Messages are only sent once you press Send in WhatsApp.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = WarmIvory
                                    )
                                    GoldOutlinedButton(
                                        text = "Continue on WhatsApp",
                                        icon = Icons.Outlined.Chat,
                                        onClick = {
                                            val msg = BusinessLogic.buildEnquiryWhatsAppMessage(
                                                customerName, product.name, quantity.toLong(), eventDate, eventLocation, submittedRef!!
                                            )
                                            openWhatsApp(context, settings.whatsapp, msg)
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        } else {
                            GoldOutlinedButton(
                                text = "Enquire on WhatsApp",
                                icon = Icons.Outlined.Chat,
                                onClick = {
                                    val msg = BusinessLogic.buildEnquiryWhatsAppMessage(
                                        customerName, product.name, quantity.toLong(), eventDate, eventLocation, ""
                                    )
                                    openWhatsApp(context, settings.whatsapp, msg)
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StockStat(label: String, value: String, highlight: Boolean = false) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            value,
            style = MaterialTheme.typography.titleLarge,
            color = if (highlight) StatusPositive else WarmIvory
        )
        Text(label, style = MaterialTheme.typography.bodySmall, color = NeutralGrey)
    }
}

@Composable
private fun SpecRow(label: String, value: String) {
    Column {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = NeutralGrey)
            Spacer(Modifier.width(12.dp))
            Text(value, style = MaterialTheme.typography.bodyMedium, color = WarmIvory)
        }
        Spacer(Modifier.height(6.dp))
        HorizontalDivider(color = HairlineBorder)
    }
}
