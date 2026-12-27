package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.domain.BusinessLogic
import com.example.data.model.Category
import com.example.data.model.ListingMode
import com.example.data.model.PricingMethod
import com.example.data.model.Product
import com.example.data.model.SupplyType
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.StatusPill
import com.example.ui.components.StudioAsyncImage
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.HairlineGold
import com.example.ui.theme.NeutralGrey
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianCharcoal
import com.example.ui.theme.StatusPositive
import com.example.ui.theme.StatusPositiveBg
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StatusWarningBg
import com.example.ui.theme.WarmIvory

@Composable
internal fun ProductEditorDialog(
    initial: Product,
    categories: List<Category>,
    onDismiss: () -> Unit,
    onSave: (Product) -> Unit,
) {
    var name by remember { mutableStateOf(initial.name) }
    var sku by remember { mutableStateOf(initial.sku) }
    var desc by remember { mutableStateOf(initial.description) }
    var photos by remember { mutableStateOf(initial.allPhotoUrls) }
    var urlInput by remember { mutableStateOf("") }
    var catId by remember { mutableStateOf(initial.categoryId) }
    var catName by remember { mutableStateOf(initial.categoryName) }
    var listingMode by remember { mutableStateOf(initial.listingModeEnum) }
    var pricingMethod by remember { mutableStateOf(initial.pricingMethodEnum) }
    var supplyType by remember { mutableStateOf(initial.supplyTypeEnum) }
    var rentDay by remember { mutableStateOf(initial.rentalPricePerDay?.takeIf { it > 0.0 }?.toString().orEmpty()) }
    var rentEvent by remember { mutableStateOf(initial.rentalPricePerEvent?.takeIf { it > 0.0 }?.toString().orEmpty()) }
    var buyPrice by remember { mutableStateOf(initial.purchasePrice?.takeIf { it > 0.0 }?.toString().orEmpty()) }
    var deposit by remember { mutableStateOf(initial.securityDeposit?.takeIf { it >= 0.0 }?.toString().orEmpty()) }
    var totalOwned by remember { mutableStateOf(initial.totalOwned.toString()) }
    var dimensions by remember { mutableStateOf(initial.dimensions) }
    var material by remember { mutableStateOf(initial.material) }
    var colour by remember { mutableStateOf(initial.colour) }
    var finish by remember { mutableStateOf(initial.finish) }
    var deliveryInfo by remember { mutableStateOf(initial.deliveryInfo) }
    var rentalTerms by remember { mutableStateOf(initial.rentalTerms) }

    // Category-specific specification fields
    var operatorRequired by remember { mutableStateOf(initial.operatorRequired) }
    var fireSafety by remember { mutableStateOf(initial.fireSafetyRequired) }
    var safetyNotes by remember { mutableStateOf(initial.safetyNotes) }
    var transportRequirements by remember { mutableStateOf(initial.transportRequirements) }
    var stageHeight by remember { mutableStateOf(initial.stageHeight) }
    var sizeOptions by remember { mutableStateOf(initial.sizeOptions) }
    var setupRequirements by remember { mutableStateOf(initial.setupRequirements) }
    var wattage by remember { mutableStateOf(initial.wattage) }
    var lightingSpecs by remember { mutableStateOf(initial.lightingSpecs) }
    var powerRequirements by remember { mutableStateOf(initial.powerRequirements) }
    var installationRequirements by remember { mutableStateOf(initial.installationRequirements) }
    var assemblyRequirements by remember { mutableStateOf(initial.assemblyRequirements) }
    var compatibleDecorOptions by remember { mutableStateOf(initial.compatibleDecorOptions) }
    var individualPieceDetails by remember { mutableStateOf(initial.individualPieceDetails) }
    var individualPieceRentalEnabled by remember { mutableStateOf(initial.individualPieceRentalEnabled) }
    var individualPieceRentalPrice by remember {
        mutableStateOf(initial.individualPieceRentalPrice?.takeIf { it > 0.0 }?.toString().orEmpty())
    }

    var featured by remember { mutableStateOf(initial.featured) }
    var active by remember { mutableStateOf(initial.active) }
    var publishWarning by remember { mutableStateOf<String?>(null) }

    val multiPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 10)
    ) { uris ->
        if (uris.isNotEmpty()) {
            val newEntries = uris.map { it.toString() }
            photos = (photos + newEntries).distinct().take(10)
            publishWarning = null
        }
    }

    val parsedRentDay = rentDay.toDoubleOrNull()?.takeIf { it > 0.0 }
    val parsedRentEvent = rentEvent.toDoubleOrNull()?.takeIf { it > 0.0 }
    val parsedBuyPrice = buyPrice.toDoubleOrNull()?.takeIf { it > 0.0 }
    val hasPhoto = photos.isNotEmpty()
    val hasRentalPrice = parsedRentDay != null || parsedRentEvent != null
    val hasSalePrice = parsedBuyPrice != null
    val hasRequiredPrice = when (listingMode) {
        ListingMode.RENT -> hasRentalPrice
        ListingMode.SALE -> hasSalePrice
        ListingMode.BOTH -> hasRentalPrice || hasSalePrice
    }
    val canActivate = hasPhoto && hasRequiredPrice
    val effectiveActive = active && canActivate

    val missingLabels = buildList {
        if (!hasPhoto) add("Photo")
        if (!hasRequiredPrice) add(if (listingMode == ListingMode.SALE) "Sale price" else "Rental price")
    }

    val isSpecialEffects = catId == "special_effects_equipment" || catId == "special_effects"
    val isStageOrLight = catId == "stage_and_lighting" || catId == "lighting"
    val isStageItem = isStageOrLight && (
        name.contains("stage", ignoreCase = true) ||
            stageHeight.isNotBlank() || sizeOptions.isNotBlank() || setupRequirements.isNotBlank()
        )
    val isLightItem = isStageOrLight && (
        name.contains("led", ignoreCase = true) ||
            name.contains("halogen", ignoreCase = true) ||
            name.contains("light", ignoreCase = true) ||
            wattage.isNotBlank() || lightingSpecs.isNotBlank()
        )
    val isNeon = catId == "neon_sign_boards" || name.contains("neon", ignoreCase = true)
    val isFrame = catId == "decoration_structures_and_frames" || catId == "backdrops"
    val isFurniture = catId == "cake_and_display_furniture" || catId == "furniture"

    val saleEnabled = listingMode != ListingMode.RENT

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCharcoal,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = if (initial.id.isBlank()) "New Product" else "Edit Product",
                    color = WarmIvory,
                    style = MaterialTheme.typography.titleLarge
                )
                StatusPill(
                    text = if (effectiveActive) "LIVE FOR CUSTOMERS" else if (missingLabels.isEmpty()) "DRAFT • READY" else "DRAFT • MISSING ${missingLabels.joinToString(", ").uppercase()}",
                    containerColor = if (effectiveActive) StatusPositiveBg else StatusWarningBg,
                    contentColor = if (effectiveActive) StatusPositive else StatusWarning,
                    borderColor = (if (effectiveActive) StatusPositive else StatusWarning).copy(alpha = 0.45f)
                )
            }
        },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp)
            ) {
                item { OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Product Name *") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(value = sku, onValueChange = { sku = it }, label = { Text("Unique SKU / ID *") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                item {
                    Text("Category", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(categories, key = { it.id }) { c ->
                            FilterChip(
                                selected = catId == c.id,
                                onClick = { catId = c.id; catName = c.name },
                                label = { Text(c.name) }
                            )
                        }
                    }
                }

                // Multi-photo upload section
                item {
                    HorizontalDivider(color = HairlineBorder)
                    Spacer(Modifier.height(6.dp))
                    Text("PHOTOS (${photos.size}/10)", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                    Text(
                        "First photo is the cover image. Use device picker for multiple photos or paste an https:// image URL.",
                        style = MaterialTheme.typography.bodySmall,
                        color = NeutralGrey
                    )
                    Spacer(Modifier.height(6.dp))
                    GoldOutlinedButton(
                        text = "Add Photos from Device",
                        icon = Icons.Outlined.AddPhotoAlternate,
                        onClick = {
                            multiPhotoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        testTag = "admin_pick_photos_button",
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = urlInput,
                            onValueChange = { urlInput = it },
                            label = { Text("Paste Image URL (https://...)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            enabled = urlInput.isNotBlank() && photos.size < 10,
                            onClick = {
                                val trimmed = urlInput.trim()
                                if (trimmed.isNotBlank()) {
                                    photos = (photos + trimmed).distinct().take(10)
                                    urlInput = ""
                                    publishWarning = null
                                }
                            }
                        ) { Text("Add", color = ChampagneGold) }
                    }
                    if (photos.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(end = 4.dp)
                        ) {
                            itemsIndexed(photos) { idx, uri ->
                                Box(modifier = Modifier.size(76.dp)) {
                                    StudioAsyncImage(
                                        model = uri,
                                        contentDescription = "Product photo ${idx + 1}",
                                        fallbackRes = R.drawable.img_catalogue_editorial,
                                        modifier = Modifier
                                            .matchParentSize()
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable {
                                                // Promote tapped photo to cover image
                                                photos = listOf(uri) + photos.filterIndexed { i, _ -> i != idx }
                                            }
                                    )
                                    if (idx == 0) {
                                        Text(
                                            text = "COVER",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ObsidianBlack,
                                            modifier = Modifier
                                                .align(Alignment.BottomCenter)
                                                .fillMaxWidth()
                                                .background(ChampagneGold.copy(alpha = 0.9f))
                                                .padding(vertical = 2.dp)
                                        )
                                    }
                                    Surface(
                                        color = ObsidianBlack.copy(alpha = 0.8f),
                                        shape = CircleShape,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .size(48.dp)
                                    ) {
                                        IconButton(onClick = { photos = photos.filterIndexed { i, _ -> i != idx } }) {
                                            Icon(
                                                Icons.Outlined.Close,
                                                contentDescription = "Remove photo",
                                                tint = WarmIvory,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Listing & Pricing
                item {
                    HorizontalDivider(color = HairlineBorder)
                    Spacer(Modifier.height(6.dp))
                    Text("LISTING MODE", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(ListingMode.entries) { m ->
                            FilterChip(selected = listingMode == m, onClick = { listingMode = m }, label = { Text(m.label) })
                        }
                    }
                    Text("Rental Pricing Method", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PricingMethod.entries.forEach { pm ->
                            FilterChip(selected = pricingMethod == pm, onClick = { pricingMethod = pm }, label = { Text(pm.label) })
                        }
                    }
                    Text("Supply Type", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(SupplyType.entries) { st ->
                            FilterChip(selected = supplyType == st, onClick = { supplyType = st }, label = { Text(st.badgeShort) })
                        }
                    }
                }

                item { OutlinedTextField(value = rentEvent, onValueChange = { rentEvent = it }, label = { Text("Rental ₹ / Event") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth(), singleLine = true) }
                item { OutlinedTextField(value = rentDay, onValueChange = { rentDay = it }, label = { Text("Rental ₹ / Day") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth(), singleLine = true) }
                item { OutlinedTextField(value = deposit, onValueChange = { deposit = it }, label = { Text("Security Deposit ₹") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth(), singleLine = true) }
                item {
                    OutlinedTextField(
                        value = buyPrice,
                        onValueChange = { buyPrice = it },
                        enabled = saleEnabled,
                        label = { Text("Sale / Purchase Price ₹ (optional)") },
                        supportingText = {
                            if (!saleEnabled) {
                                Text("Sale disabled until mode is set to Rent & Buy or For Sale.", color = NeutralGrey)
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
                item { OutlinedTextField(value = totalOwned, onValueChange = { totalOwned = it.filter(Char::isDigit) }, label = { Text("Quantity Owned") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth(), singleLine = true) }

                // General Specifications
                item {
                    HorizontalDivider(color = HairlineBorder)
                    Spacer(Modifier.height(6.dp))
                    Text("GENERAL SPECIFICATIONS", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                }
                item { OutlinedTextField(value = dimensions, onValueChange = { dimensions = it }, label = { Text("Dimensions (blank if unspecified)") }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
                item { OutlinedTextField(value = material, onValueChange = { material = it }, label = { Text("Material") }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
                item { OutlinedTextField(value = colour, onValueChange = { colour = it }, label = { Text("Colour") }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
                item { OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth(), minLines = 2) }

                // Category-Specific Specification Fields
                if (isSpecialEffects) {
                    item {
                        Text("SPECIAL EFFECTS DETAILS", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Switch(checked = operatorRequired, onCheckedChange = { operatorRequired = it })
                            Spacer(Modifier.width(8.dp))
                            Text("Operator Required", color = WarmIvory)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Switch(checked = fireSafety, onCheckedChange = { fireSafety = it })
                            Spacer(Modifier.width(8.dp))
                            Text("Fire / Safety Check Required", color = WarmIvory)
                        }
                        OutlinedTextField(value = safetyNotes, onValueChange = { safetyNotes = it }, label = { Text("Safety & Usage Instructions") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(value = transportRequirements, onValueChange = { transportRequirements = it }, label = { Text("Transport Requirements") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                    }
                }

                if (isStageOrLight && (isStageItem || !isLightItem)) {
                    item {
                        Text("STAGE SPECIFICATIONS", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                        OutlinedTextField(value = stageHeight, onValueChange = { stageHeight = it }, label = { Text("Stage Height") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(value = sizeOptions, onValueChange = { sizeOptions = it }, label = { Text("Size Options") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(value = setupRequirements, onValueChange = { setupRequirements = it }, label = { Text("Setup Requirements") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                    }
                }

                if (isStageOrLight && (isLightItem || !isStageItem)) {
                    item {
                        Text("LIGHTING SPECIFICATIONS", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                        OutlinedTextField(value = wattage, onValueChange = { wattage = it }, label = { Text("Wattage (e.g. 50W / 100W)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(value = lightingSpecs, onValueChange = { lightingSpecs = it }, label = { Text("Lighting Specifications") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                    }
                }

                if (isNeon) {
                    item {
                        Text("NEON SIGN DETAILS", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                        OutlinedTextField(value = powerRequirements, onValueChange = { powerRequirements = it }, label = { Text("Power Requirements") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(value = installationRequirements, onValueChange = { installationRequirements = it }, label = { Text("Installation Requirements") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                    }
                }

                if (isFrame) {
                    item {
                        Text("STRUCTURE & FRAME DETAILS", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                        OutlinedTextField(value = assemblyRequirements, onValueChange = { assemblyRequirements = it }, label = { Text("Assembly Requirements") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(value = compatibleDecorOptions, onValueChange = { compatibleDecorOptions = it }, label = { Text("Compatible Decoration Options") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                    }
                }

                if (isFurniture) {
                    item {
                        Text("CAKE & DISPLAY FURNITURE DETAILS", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                        OutlinedTextField(value = finish, onValueChange = { finish = it }, label = { Text("Colour & Finish") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(value = individualPieceDetails, onValueChange = { individualPieceDetails = it }, label = { Text("Individual Piece Details") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Switch(checked = individualPieceRentalEnabled, onCheckedChange = { individualPieceRentalEnabled = it })
                            Spacer(Modifier.width(8.dp))
                            Text("Allow Individual Piece Rental", color = WarmIvory)
                        }
                        if (individualPieceRentalEnabled) {
                            OutlinedTextField(
                                value = individualPieceRentalPrice,
                                onValueChange = { individualPieceRentalPrice = it },
                                label = { Text("Individual Piece Rental ₹") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                        }
                    }
                }

                item {
                    OutlinedTextField(value = deliveryInfo, onValueChange = { deliveryInfo = it }, label = { Text("Delivery / Pickup Info") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                }
                item {
                    OutlinedTextField(value = rentalTerms, onValueChange = { rentalTerms = it }, label = { Text("Rental Terms") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                }

                // Publish controls with guard
                item {
                    HorizontalDivider(color = HairlineBorder)
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(checked = featured, onCheckedChange = { featured = it })
                        Spacer(Modifier.width(8.dp))
                        Text("Featured on Home", color = WarmIvory)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(
                            checked = effectiveActive,
                            onCheckedChange = { turnOn ->
                                if (turnOn && !canActivate) {
                                    active = false
                                    publishWarning = "Add ${missingLabels.joinToString(" and ")} before activating this listing for customers."
                                } else {
                                    active = turnOn
                                    publishWarning = null
                                }
                            },
                            modifier = Modifier.testTag("admin_product_active_switch")
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Active in Customer Catalogue", color = WarmIvory)
                    }
                    if (publishWarning != null || (active && !canActivate)) {
                        Surface(
                            color = StatusWarningBg,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, StatusWarning.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = StatusWarning, modifier = Modifier.size(18.dp))
                                Text(
                                    publishWarning ?: "Saved as Draft until ${missingLabels.joinToString(" and ")} are entered.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = WarmIvory
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank(),
                modifier = Modifier.testTag("admin_save_product_button"),
                onClick = {
                    val cover = photos.firstOrNull().orEmpty()
                    val extras = if (photos.size > 1) photos.drop(1) else emptyList()
                    onSave(
                        initial.copy(
                            sku = sku.ifBlank { BusinessLogic.generateRef("AUR") },
                            name = name,
                            categoryId = catId,
                            categoryName = catName,
                            description = desc,
                            mainImageUrl = cover,
                            galleryUrls = extras,
                            dimensions = dimensions,
                            material = material,
                            colour = colour,
                            finish = finish,
                            listingMode = listingMode.name,
                            pricingMethod = pricingMethod.name,
                            supplyType = supplyType.name,
                            rentalPricePerDay = parsedRentDay,
                            rentalPricePerEvent = parsedRentEvent,
                            purchasePrice = if (saleEnabled) parsedBuyPrice else null,
                            securityDeposit = deposit.toDoubleOrNull()?.takeIf { it >= 0.0 },
                            totalOwned = totalOwned.toLongOrNull() ?: 0L,
                            deliveryInfo = deliveryInfo,
                            rentalTerms = rentalTerms,
                            operatorRequired = operatorRequired,
                            fireSafetyRequired = fireSafety,
                            safetyNotes = safetyNotes,
                            transportRequirements = transportRequirements,
                            stageHeight = stageHeight,
                            sizeOptions = sizeOptions,
                            setupRequirements = setupRequirements,
                            wattage = wattage,
                            lightingSpecs = lightingSpecs,
                            powerRequirements = powerRequirements,
                            installationRequirements = installationRequirements,
                            assemblyRequirements = assemblyRequirements,
                            compatibleDecorOptions = compatibleDecorOptions,
                            individualPieceDetails = individualPieceDetails,
                            individualPieceRentalEnabled = individualPieceRentalEnabled,
                            individualPieceRentalPrice = if (individualPieceRentalEnabled) {
                                individualPieceRentalPrice.toDoubleOrNull()?.takeIf { it >= 0.0 }
                            } else null,
                            featured = featured,
                            active = effectiveActive
                        )
                    )
                }
            ) { Text("Save", color = ChampagneGold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = NeutralGrey) } }
    )
}
