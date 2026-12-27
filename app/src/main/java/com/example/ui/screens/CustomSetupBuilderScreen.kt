package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.domain.BusinessLogic
import com.example.data.model.BusinessSettings
import com.example.data.model.DeliveryPreference
import com.example.data.model.Enquiry
import com.example.data.model.EnquiryType
import com.example.data.model.Product
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.GoogleSignInButton
import com.example.ui.components.StudioAsyncImage
import com.example.ui.components.openWhatsApp
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.HairlineGold
import com.example.ui.theme.NeutralGrey
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianCharcoal
import com.example.ui.theme.WarmIvory
import com.example.ui.viewmodel.CustomSelectionItem

@Composable
fun CustomSetupBuilderScreen(
    products: List<Product>,
    selection: List<CustomSelectionItem>,
    settings: BusinessSettings,
    isSignedIn: Boolean,
    defaultCustomerName: String,
    onBack: () -> Unit,
    onAddProduct: (Product) -> Unit,
    onUpdateQuantity: (String, Int) -> Unit,
    onClearSelection: () -> Unit,
    onSubmitEnquiry: (Enquiry, (String) -> Unit) -> Unit,
    onAuthError: (String) -> Unit,
) {
    BackHandler { onBack() }
    val context = LocalContext.current

    var selectedCategory by remember { mutableStateOf(BusinessLogic.setupEventCategories.first()) }
    var budgetText by remember { mutableStateOf("") }
    var eventDate by remember { mutableStateOf(BusinessLogic.todayIso()) }
    var customerName by remember(defaultCustomerName) { mutableStateOf(defaultCustomerName) }
    var phone by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("Pune") }
    var notes by remember { mutableStateOf("") }
    var inspirationUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var submittedRef by remember { mutableStateOf<String?>(null) }

    // Zero-permission Android Photo Picker (Google Play compliant)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 5)
    ) { uris ->
        if (uris.isNotEmpty()) inspirationUris = uris
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBlack),
        contentPadding = PaddingValues(top = 12.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back", tint = WarmIvory)
                }
                Column {
                    Text("CUSTOM SETUP BUILDER", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                    Text("Design Your Enquiry", style = MaterialTheme.typography.headlineMedium, color = WarmIvory)
                }
            }
        }

        // Step 1: Event Category
        item {
            Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("1. Select Event Category", style = MaterialTheme.typography.titleMedium, color = WarmIvory)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(BusinessLogic.setupEventCategories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) }
                        )
                    }
                }
            }
        }

        // Step 2: Add Decoration Products
        item {
            Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("2. Select Products & Quantities", style = MaterialTheme.typography.titleMedium, color = WarmIvory)
                if (products.isEmpty()) {
                    Surface(
                        color = ObsidianCharcoal,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, HairlineBorder)
                    ) {
                        Text(
                            "No individual products published yet. Describe your desired elements in notes and share inspiration photos below.",
                            style = MaterialTheme.typography.bodySmall,
                            color = NeutralGrey,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                } else {
                    products.take(12).forEach { prod ->
                        val chosen = selection.firstOrNull { it.product.id == prod.id }
                        Surface(
                            color = ObsidianCharcoal,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, if (chosen != null) HairlineGold else HairlineBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(prod.name, style = MaterialTheme.typography.titleSmall, color = WarmIvory)
                                    Text(prod.categoryName, style = MaterialTheme.typography.bodySmall, color = NeutralGrey)
                                }
                                if (chosen == null) {
                                    GoldOutlinedButton(
                                        text = "Add",
                                        onClick = { onAddProduct(prod) },
                                        modifier = Modifier.height(48.dp)
                                    )
                                } else {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(onClick = { onUpdateQuantity(prod.id, chosen.quantity - 1) }) {
                                            Icon(Icons.Outlined.Remove, contentDescription = "Decrease quantity", tint = ChampagneGold)
                                        }
                                        Text("${chosen.quantity}", style = MaterialTheme.typography.titleMedium, color = WarmIvory)
                                        IconButton(onClick = { onUpdateQuantity(prod.id, chosen.quantity + 1) }) {
                                            Icon(Icons.Outlined.Add, contentDescription = "Increase quantity", tint = ChampagneGold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Step 3: Inspiration Photos (Zero-permission Photo Picker)
        item {
            Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("3. Inspiration Photos (Optional)", style = MaterialTheme.typography.titleMedium, color = WarmIvory)
                GoldOutlinedButton(
                    text = if (inspirationUris.isEmpty()) "Choose Inspiration Photos" else "${inspirationUris.size} Photo(s) Selected",
                    icon = Icons.Outlined.AddPhotoAlternate,
                    onClick = {
                        photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                if (inspirationUris.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(inspirationUris) { uri ->
                            StudioAsyncImage(
                                model = uri,
                                contentDescription = "Selected inspiration photo",
                                modifier = Modifier.size(72.dp).clip(RoundedCornerShape(10.dp))
                            )
                        }
                    }
                }
            }
        }

        // Step 4: Summary & Enquiry Form
        item {
            Surface(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                color = ObsidianCharcoal,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, HairlineGold)
            ) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("4. SELECTION SUMMARY & DETAILS", style = MaterialTheme.typography.labelMedium, color = ChampagneGold)
                    if (selection.isNotEmpty()) {
                        selection.forEach { item ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${item.product.name} × ${item.quantity}", style = MaterialTheme.typography.bodySmall, color = WarmIvory)
                            }
                        }
                        HorizontalDivider(color = HairlineBorder)
                    } else {
                        Text("Custom styling brief (no specific products selected yet).", style = MaterialTheme.typography.bodySmall, color = NeutralGrey)
                    }

                    if (!isSignedIn) {
                        GoogleSignInButton(
                            text = "Sign in to Submit Custom Enquiry",
                            onAuthSuccess = {},
                            onAuthError = onAuthError
                        )
                    }

                    OutlinedTextField(value = customerName, onValueChange = { customerName = it }, label = { Text("Your Name *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone / WhatsApp *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(value = eventDate, onValueChange = { eventDate = it }, label = { Text("Event Date") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = budgetText, onValueChange = { budgetText = it.filter { c -> c.isDigit() || c == '.' } }, label = { Text("Budget (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f), singleLine = true)
                    }
                    OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Venue / Location *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Theme, Colours & Special Requirements") }, modifier = Modifier.fillMaxWidth(), minLines = 3)

                    GoldPrimaryButton(
                        text = "Submit Custom Setup Enquiry",
                        enabled = isSignedIn && customerName.isNotBlank() && phone.length >= 6 && location.isNotBlank(),
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            val summary = selection.joinToString("\n") { "${it.product.name} x${it.quantity}" }
                            val photoNote = if (inspirationUris.isNotEmpty()) "${inspirationUris.size} inspiration photo(s) selected on device (share via WhatsApp)" else ""
                            onSubmitEnquiry(
                                Enquiry(
                                    enquiryType = EnquiryType.CUSTOM_SETUP.name,
                                    customerName = customerName,
                                    phone = phone,
                                    whatsapp = phone,
                                    eventDate = eventDate,
                                    eventLocation = location,
                                    deliveryPreference = DeliveryPreference.SETUP_ON_SITE.name,
                                    itemTitle = "Custom $selectedCategory Setup",
                                    quantity = selection.sumOf { it.quantity }.coerceAtLeast(1).toLong(),
                                    budget = budgetText.toDoubleOrNull(),
                                    customEventCategory = selectedCategory,
                                    selectedItemsSummary = summary,
                                    inspirationImageNotes = photoNote,
                                    instructions = notes
                                )
                            ) { ref ->
                                submittedRef = ref
                                onClearSelection()
                            }
                        }
                    )

                    if (submittedRef != null) {
                        GoldOutlinedButton(
                            text = "Share Summary on WhatsApp ($submittedRef)",
                            icon = Icons.Outlined.Chat,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                val msg = BusinessLogic.buildEnquiryWhatsAppMessage(
                                    customerName, "Custom $selectedCategory Setup", 1, eventDate, location, submittedRef!!
                                )
                                openWhatsApp(context, settings.whatsapp, msg)
                            }
                        )
                    }
                }
            }
        }
    }
}
