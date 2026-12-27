package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.domain.BusinessLogic
import com.example.data.model.BusinessSettings
import com.example.data.model.DecorationSetup
import com.example.data.model.DeliveryPreference
import com.example.data.model.Enquiry
import com.example.data.model.EnquiryType
import com.example.data.model.Product
import com.example.data.model.SetupMaterial
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.GoogleSignInButton
import com.example.ui.components.StatusPill
import com.example.ui.components.StudioAsyncImage
import com.example.ui.components.openWhatsApp
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldLight
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.HairlineGold
import com.example.ui.theme.NeutralGrey
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianCharcoal
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusDangerBg
import com.example.ui.theme.StatusPositive
import com.example.ui.theme.StatusPositiveBg
import com.example.ui.theme.WarmIvory

@Composable
fun SetupDetailScreen(
    setup: DecorationSetup,
    materials: List<SetupMaterial>,
    products: List<Product>,
    settings: BusinessSettings,
    isSignedIn: Boolean,
    isSaved: Boolean,
    defaultCustomerName: String,
    onBack: () -> Unit,
    onToggleSave: () -> Unit,
    onSubmitEnquiry: (Enquiry, (String) -> Unit) -> Unit,
    onAuthError: (String) -> Unit,
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    var customerName by remember(defaultCustomerName) { mutableStateOf(defaultCustomerName) }
    var phone by remember { mutableStateOf("") }
    var eventDate by remember { mutableStateOf(BusinessLogic.todayIso()) }
    var eventLocation by remember { mutableStateOf("Pune") }
    var notes by remember { mutableStateOf("") }
    var submittedRef by remember { mutableStateOf<String?>(null) }

    val setupMaterials = remember(materials, setup.id) { materials.filter { it.setupId == setup.id } }
    val availabilityChecks = remember(setupMaterials, products, eventDate) {
        BusinessLogic.checkSetupMaterialAvailability(setupMaterials, products, emptyList(), eventDate, eventDate)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBlack),
        contentPadding = PaddingValues(bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Box(Modifier.fillMaxWidth().aspectRatio(4f / 3f)) {
                StudioAsyncImage(
                    model = setup.mainImageUrl.ifBlank { R.drawable.img_setup_showcase },
                    contentDescription = setup.name,
                    fallbackRes = R.drawable.img_setup_showcase,
                    modifier = Modifier.fillMaxSize()
                )
                Row(
                    Modifier.fillMaxWidth().padding(14.dp),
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
                                contentDescription = "Save setup",
                                tint = ChampagneGold
                            )
                        }
                    }
                }
                StatusPill(
                    text = setup.labelTypeEnum.label,
                    modifier = Modifier.align(Alignment.BottomStart).padding(14.dp)
                )
            }
        }

        item {
            Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(setup.eventCategory.uppercase(), style = MaterialTheme.typography.labelMedium, color = ChampagneGold)
                Text(setup.name, style = MaterialTheme.typography.headlineLarge, color = WarmIvory)
                setup.startingPrice?.let {
                    Text("Starting from ${BusinessLogic.formatInr(it)}", style = MaterialTheme.typography.titleLarge, color = ChampagneGoldLight)
                }
                if (setup.description.isNotBlank()) {
                    Text(setup.description, style = MaterialTheme.typography.bodyLarge, color = WarmIvory.copy(alpha = 0.9f))
                }
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                color = ObsidianCharcoal,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, HairlineBorder)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("SETUP DETAILS", style = MaterialTheme.typography.labelMedium, color = ChampagneGold)
                    if (setup.theme.isNotBlank()) DetailPair("Theme", setup.theme)
                    if (setup.colourCombination.isNotBlank()) DetailPair("Colour Palette", setup.colourCombination)
                    if (setup.suitableEventType.isNotBlank()) DetailPair("Suitable For", setup.suitableEventType)
                    if (setup.spaceRequirements.isNotBlank()) DetailPair("Space Needed", setup.spaceRequirements)
                    if (setup.setupTimeEstimate.isNotBlank()) DetailPair("Estimated Setup Time", setup.setupTimeEstimate)
                    if (setup.customisationOptions.isNotBlank()) DetailPair("Customisation", setup.customisationOptions)
                }
            }
        }

        // Material Breakdown linked to Inventory
        item {
            Surface(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                color = ObsidianCharcoal,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, HairlineBorder)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("INCLUDED MATERIALS (INVENTORY LINKED)", style = MaterialTheme.typography.labelMedium, color = ChampagneGold)
                    if (availabilityChecks.isEmpty()) {
                        Text("Material bill will be attached by AUREON EVENTS during quotation.", style = MaterialTheme.typography.bodySmall, color = NeutralGrey)
                    } else {
                        availabilityChecks.forEach { check ->
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        "${check.material.productName} × ${check.material.quantityRequired}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = WarmIvory
                                    )
                                    if (check.material.optionalItem) {
                                        Text("Optional add-on", style = MaterialTheme.typography.bodySmall, color = NeutralGrey)
                                    }
                                }
                                StatusPill(
                                    text = if (check.isSufficient) "In Stock (${check.availableForDates})" else "Check Stock",
                                    containerColor = if (check.isSufficient) StatusPositiveBg else StatusDangerBg,
                                    contentColor = if (check.isSufficient) StatusPositive else StatusDanger,
                                    borderColor = HairlineBorder
                                )
                            }
                            HorizontalDivider(color = HairlineBorder)
                        }
                    }
                    if (setup.optionalAddOns.isNotEmpty()) {
                        Spacer(Modifier.height(4.dp))
                        Text("OPTIONAL ADD-ONS", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                        setup.optionalAddOns.forEach { addon ->
                            Text("• $addon", style = MaterialTheme.typography.bodySmall, color = WarmIvory)
                        }
                    }
                }
            }
        }

        // Enquiry Form
        item {
            Surface(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                color = ObsidianCharcoal,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, HairlineGold)
            ) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("ENQUIRE ABOUT THIS SETUP", style = MaterialTheme.typography.labelMedium, color = ChampagneGold)
                    if (!isSignedIn) {
                        GoogleSignInButton(
                            text = "Sign in to Submit Setup Enquiry",
                            onAuthSuccess = {},
                            onAuthError = onAuthError
                        )
                    }
                    OutlinedTextField(value = customerName, onValueChange = { customerName = it }, label = { Text("Your Name *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone / WhatsApp *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(value = eventDate, onValueChange = { eventDate = it }, label = { Text("Event Date (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(value = eventLocation, onValueChange = { eventLocation = it }, label = { Text("Venue Location *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Customisation Notes") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                    GoldPrimaryButton(
                        text = "Submit Setup Enquiry",
                        enabled = isSignedIn && customerName.isNotBlank() && phone.length >= 6 && eventLocation.isNotBlank(),
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            val summary = setupMaterials.joinToString("\n") { "${it.productName} x${it.quantityRequired}" }
                            onSubmitEnquiry(
                                Enquiry(
                                    enquiryType = EnquiryType.SETUP.name,
                                    customerName = customerName,
                                    phone = phone,
                                    whatsapp = phone,
                                    eventDate = eventDate,
                                    rentalStartDate = eventDate,
                                    rentalReturnDate = eventDate,
                                    eventLocation = eventLocation,
                                    deliveryPreference = DeliveryPreference.SETUP_ON_SITE.name,
                                    itemTitle = setup.name,
                                    itemId = setup.id,
                                    quantity = 1L,
                                    selectedItemsSummary = summary,
                                    instructions = notes,
                                    estimatedRentalAmount = setup.startingPrice
                                )
                            ) { ref -> submittedRef = ref }
                        }
                    )
                    GoldOutlinedButton(
                        text = if (submittedRef != null) "Open WhatsApp ($submittedRef)" else "Enquire on WhatsApp",
                        icon = Icons.Outlined.Chat,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            val msg = BusinessLogic.buildEnquiryWhatsAppMessage(
                                customerName, setup.name, 1, eventDate, eventLocation, submittedRef.orEmpty()
                            )
                            openWhatsApp(context, settings.whatsapp, msg)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailPair(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = NeutralGrey)
        Text(value, style = MaterialTheme.typography.bodySmall, color = WarmIvory)
    }
}
