package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.PictureAsPdf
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.domain.BusinessLogic
import com.example.data.model.AdminNote
import com.example.data.model.Booking
import com.example.data.model.BookingStatus
import com.example.data.model.BusinessSettings
import com.example.data.model.DecorationSetup
import com.example.data.model.Enquiry
import com.example.data.model.EnquiryStatus
import com.example.data.model.Product
import com.example.data.model.Quotation
import com.example.data.model.QuotationStatus
import com.example.data.model.SetupLabelType
import com.example.data.model.SetupMaterial
import com.example.data.model.UserProfile
import com.example.ui.components.EnquiryStatusPill
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.QuotationPdfExporter
import com.example.ui.components.StatusPill
import com.example.ui.components.openWhatsApp
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldLight
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.HairlineGold
import com.example.ui.theme.NeutralGrey
import com.example.ui.theme.ObsidianCharcoal
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusPositive
import com.example.ui.theme.StatusPositiveBg
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StatusWarningBg
import com.example.ui.theme.WarmIvory

@Composable
fun AdminSetupsSection(
    setups: List<DecorationSetup>,
    products: List<Product>,
    setupMaterials: List<SetupMaterial>,
    onSaveSetup: (DecorationSetup) -> Unit,
    onDeleteSetup: (String) -> Unit,
    onAddMaterial: (SetupMaterial) -> Unit,
    onDeleteMaterial: (String) -> Unit,
) {
    var editingSetup by remember { mutableStateOf<DecorationSetup?>(null) }
    var linkingSetup by remember { mutableStateOf<DecorationSetup?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GoldPrimaryButton(
                text = "Create Decoration Setup",
                icon = Icons.Outlined.Add,
                onClick = { editingSetup = DecorationSetup(eventCategory = BusinessLogic.setupEventCategories.first()) },
                modifier = Modifier.fillMaxWidth()
            )
        }
        items(setups, key = { it.id }) { s ->
            val mats = setupMaterials.filter { it.setupId == s.id }
            Surface(color = ObsidianCharcoal, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, HairlineBorder), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(s.eventCategory.uppercase(), style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                            Text(s.name, style = MaterialTheme.typography.titleMedium, color = WarmIvory)
                        }
                        IconButton(onClick = { onDeleteSetup(s.id) }) {
                            Icon(Icons.Outlined.Delete, contentDescription = "Delete setup", tint = StatusDanger)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusPill(text = s.labelTypeEnum.label)
                        if (s.demoData) StatusPill(text = "DEMO", containerColor = StatusWarningBg, contentColor = StatusWarning)
                    }
                    Text("Linked materials: ${mats.size} item(s)", style = MaterialTheme.typography.bodySmall, color = NeutralGrey)
                    mats.forEach { m ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("• ${m.productName} × ${m.quantityRequired}", style = MaterialTheme.typography.bodySmall, color = WarmIvory)
                            IconButton(onClick = { onDeleteMaterial(m.id) }) {
                                Icon(Icons.Outlined.Delete, contentDescription = "Remove material", tint = NeutralGrey)
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GoldOutlinedButton("Edit", onClick = { editingSetup = s }, modifier = Modifier.weight(1f).height(48.dp))
                        GoldOutlinedButton("Link Product", onClick = { linkingSetup = s }, modifier = Modifier.weight(1f).height(48.dp))
                    }
                }
            }
        }
    }

    editingSetup?.let { initial ->
        var name by remember { mutableStateOf(initial.name) }
        var cat by remember { mutableStateOf(initial.eventCategory) }
        var label by remember { mutableStateOf(initial.labelTypeEnum) }
        var price by remember { mutableStateOf(initial.startingPrice?.toString().orEmpty()) }
        var theme by remember { mutableStateOf(initial.theme) }
        var colours by remember { mutableStateOf(initial.colourCombination) }
        var space by remember { mutableStateOf(initial.spaceRequirements) }
        var time by remember { mutableStateOf(initial.setupTimeEstimate) }
        var desc by remember { mutableStateOf(initial.description) }
        var active by remember { mutableStateOf(initial.active) }

        AlertDialog(
            onDismissRequest = { editingSetup = null },
            containerColor = ObsidianCharcoal,
            title = { Text("Setup Details", color = WarmIvory) },
            text = {
                LazyColumn(Modifier.height(380.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Setup Name *") }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(BusinessLogic.setupEventCategories) { c ->
                                FilterChip(selected = cat == c, onClick = { cat = c }, label = { Text(c) })
                            }
                        }
                    }
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(SetupLabelType.entries) { lt ->
                                FilterChip(selected = label == lt, onClick = { label = lt }, label = { Text(lt.label) })
                            }
                        }
                    }
                    item { OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Starting Price ₹ (optional)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth(), singleLine = true) }
                    item { OutlinedTextField(value = theme, onValueChange = { theme = it }, label = { Text("Theme") }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
                    item { OutlinedTextField(value = colours, onValueChange = { colours = it }, label = { Text("Colour Combination") }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
                    item { OutlinedTextField(value = space, onValueChange = { space = it }, label = { Text("Space Requirements") }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
                    item { OutlinedTextField(value = time, onValueChange = { time = it }, label = { Text("Estimated Setup Time") }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
                    item { OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth(), minLines = 2) }
                    item { Row(verticalAlignment = Alignment.CenterVertically) { Switch(active, { active = it }); Text(" Active", color = WarmIvory) } }
                }
            },
            confirmButton = {
                TextButton(enabled = name.isNotBlank(), onClick = {
                    onSaveSetup(initial.copy(name = name, eventCategory = cat, labelType = label.name, startingPrice = price.toDoubleOrNull(), theme = theme, colourCombination = colours, spaceRequirements = space, setupTimeEstimate = time, description = desc, active = active))
                    editingSetup = null
                }) { Text("Save", color = ChampagneGold) }
            },
            dismissButton = { TextButton(onClick = { editingSetup = null }) { Text("Cancel", color = NeutralGrey) } }
        )
    }

    linkingSetup?.let { setup ->
        var chosenProduct by remember { mutableStateOf(products.firstOrNull()) }
        var qty by remember { mutableStateOf("1") }
        AlertDialog(
            onDismissRequest = { linkingSetup = null },
            containerColor = ObsidianCharcoal,
            title = { Text("Link Inventory Material", color = WarmIvory) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (products.isEmpty()) {
                        Text("Add products in the Products tab first.", color = NeutralGrey)
                    } else {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(products) { p ->
                                FilterChip(selected = chosenProduct?.id == p.id, onClick = { chosenProduct = p }, label = { Text(p.name) })
                            }
                        }
                        OutlinedTextField(value = qty, onValueChange = { qty = it.filter(Char::isDigit) }, label = { Text("Required Quantity") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth(), singleLine = true)
                    }
                }
            },
            confirmButton = {
                TextButton(enabled = chosenProduct != null, onClick = {
                    chosenProduct?.let { p ->
                        onAddMaterial(
                            SetupMaterial(
                                setupId = setup.id,
                                productId = p.id,
                                productName = p.name,
                                quantityRequired = (qty.toLongOrNull() ?: 1L).coerceAtLeast(1L),
                                active = setup.active
                            )
                        )
                    }
                    linkingSetup = null
                }) { Text("Link", color = ChampagneGold) }
            },
            dismissButton = { TextButton(onClick = { linkingSetup = null }) { Text("Close", color = NeutralGrey) } }
        )
    }
}

@Composable
fun AdminEnquiriesSection(
    enquiries: List<Enquiry>,
    products: List<Product>,
    bookings: List<Booking>,
    notes: List<AdminNote>,
    onObserveNotes: (String) -> Unit,
    onUpdateStatus: (String, EnquiryStatus) -> Unit,
    onAddNote: (String, String) -> Unit,
    onConfirmBooking: (Enquiry, Product?, Double, Double, Double, Double, Double) -> Unit,
) {
    var activeEnquiry by remember { mutableStateOf<Enquiry?>(null) }
    var noteDraft by remember { mutableStateOf("") }

    LaunchedEffect(activeEnquiry?.id) {
        onObserveNotes(activeEnquiry?.id.orEmpty())
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(enquiries, key = { it.id }) { enq ->
            Surface(color = ObsidianCharcoal, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, HairlineBorder), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(enq.referenceNo, style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                        EnquiryStatusPill(enq.statusEnum)
                    }
                    Text("${enq.customerName} — ${enq.itemTitle}", style = MaterialTheme.typography.titleMedium, color = WarmIvory)
                    Text("${enq.phone} • Qty ${enq.quantity} • ${enq.eventDate} • ${enq.eventLocation}", style = MaterialTheme.typography.bodySmall, color = NeutralGrey)
                    GoldOutlinedButton("Manage & Confirm", onClick = { activeEnquiry = enq }, modifier = Modifier.fillMaxWidth().height(48.dp))
                }
            }
        }
    }

    activeEnquiry?.let { enq ->
        val prod = products.firstOrNull { it.id == enq.itemId }
        val availForDates = prod?.let {
            BusinessLogic.computeAvailableForDates(
                it, bookings,
                enq.rentalStartDate.ifBlank { enq.eventDate },
                enq.rentalReturnDate.ifBlank { enq.eventDate }
            )
        }
        var rentalAmt by remember { mutableStateOf((enq.estimatedRentalAmount ?: 0.0).toString()) }
        var depositAmt by remember { mutableStateOf((enq.estimatedSecurityDeposit ?: 0.0).toString()) }
        var deliveryAmt by remember { mutableStateOf((enq.estimatedDeliveryCharge ?: 0.0).toString()) }
        var advanceAmt by remember { mutableStateOf("0") }

        AlertDialog(
            onDismissRequest = { activeEnquiry = null },
            containerColor = ObsidianCharcoal,
            title = { Text(enq.referenceNo, color = WarmIvory) },
            text = {
                LazyColumn(Modifier.height(400.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item {
                        Text("${enq.customerName} (${enq.phone})\n${enq.itemTitle} × ${enq.quantity}", color = WarmIvory)
                        if (availForDates != null) {
                            Text(
                                "Date-overlap check: $availForDates unit(s) free for selected dates",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (availForDates >= enq.quantity) StatusPositive else StatusDanger
                            )
                        }
                    }
                    item {
                        Text("Update Status", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(EnquiryStatus.entries) { st ->
                                FilterChip(selected = enq.statusEnum == st, onClick = { onUpdateStatus(enq.id, st) }, label = { Text(st.label) })
                            }
                        }
                    }
                    item {
                        HorizontalDivider(color = HairlineBorder)
                        Text("Confirm Booking & Reserve Stock", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                        OutlinedTextField(rentalAmt, { rentalAmt = it }, label = { Text("Rental / Setup ₹") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth(), singleLine = true)
                        OutlinedTextField(depositAmt, { depositAmt = it }, label = { Text("Security Deposit ₹") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth(), singleLine = true)
                        OutlinedTextField(deliveryAmt, { deliveryAmt = it }, label = { Text("Delivery ₹") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth(), singleLine = true)
                        OutlinedTextField(advanceAmt, { advanceAmt = it }, label = { Text("Advance Paid ₹") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth(), singleLine = true)
                        GoldPrimaryButton("Confirm & Reserve Stock", modifier = Modifier.fillMaxWidth(), onClick = {
                            onConfirmBooking(enq, prod, rentalAmt.toDoubleOrNull() ?: 0.0, depositAmt.toDoubleOrNull() ?: 0.0, deliveryAmt.toDoubleOrNull() ?: 0.0, 0.0, advanceAmt.toDoubleOrNull() ?: 0.0)
                            activeEnquiry = null
                        })
                    }
                    item {
                        HorizontalDivider(color = HairlineBorder)
                        Text("Private Internal Admin Notes (Hidden from Customer)", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                        notes.forEach { n ->
                            Text("• ${n.noteText}", style = MaterialTheme.typography.bodySmall, color = NeutralGrey)
                        }
                        OutlinedTextField(noteDraft, { noteDraft = it }, label = { Text("Add Internal Note") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                        GoldOutlinedButton("Save Note", enabled = noteDraft.isNotBlank(), onClick = {
                            onAddNote(enq.id, noteDraft); noteDraft = ""
                        })
                    }
                }
            },
            confirmButton = { TextButton(onClick = { activeEnquiry = null }) { Text("Close", color = ChampagneGold) } }
        )
    }
}

@Composable
fun AdminBookingsSection(
    bookings: List<Booking>,
    products: List<Product>,
    onUpdateBooking: (Booking, BookingStatus, Product?, Double, String) -> Unit,
) {
    var activeBooking by remember { mutableStateOf<Booking?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(bookings, key = { it.id }) { bk ->
            Surface(color = ObsidianCharcoal, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, HairlineGold), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(bk.referenceNo, style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                        StatusPill(text = bk.statusEnum.label, containerColor = StatusPositiveBg, contentColor = StatusPositive)
                    }
                    Text("${bk.customerName} — ${bk.itemName} × ${bk.quantity}", style = MaterialTheme.typography.titleMedium, color = WarmIvory)
                    Text("Dates: ${bk.rentalStartDate} → ${bk.rentalReturnDate} | Total: ${BusinessLogic.formatInr(bk.totalAmount)}", style = MaterialTheme.typography.bodySmall, color = NeutralGrey)
                    Text("Advance: ${BusinessLogic.formatInr(bk.advancePaid)} | Balance: ${BusinessLogic.formatInr(bk.balanceDue)} | Deposit: ${BusinessLogic.formatInr(bk.securityDeposit)}", style = MaterialTheme.typography.bodySmall, color = ChampagneGoldLight)
                    GoldOutlinedButton("Update / Return Check", onClick = { activeBooking = bk }, modifier = Modifier.fillMaxWidth().height(48.dp))
                }
            }
        }
    }

    activeBooking?.let { bk ->
        var newStatus by remember { mutableStateOf(bk.statusEnum) }
        var advanceText by remember { mutableStateOf(bk.advancePaid.toString()) }
        var notes by remember { mutableStateOf(bk.returnConditionNotes) }
        val linkedProd = products.firstOrNull { it.id == bk.itemId }

        AlertDialog(
            onDismissRequest = { activeBooking = null },
            containerColor = ObsidianCharcoal,
            title = { Text("Manage ${bk.referenceNo}", color = WarmIvory) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Cancelling or marking Returned & Checked automatically releases reserved stock.", style = MaterialTheme.typography.bodySmall, color = NeutralGrey)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(BookingStatus.entries) { st ->
                            FilterChip(selected = newStatus == st, onClick = { newStatus = st }, label = { Text(st.label) })
                        }
                    }
                    OutlinedTextField(advanceText, { advanceText = it }, label = { Text("Advance / Paid ₹") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(notes, { notes = it }, label = { Text("Return Condition Notes") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onUpdateBooking(bk, newStatus, linkedProd, advanceText.toDoubleOrNull() ?: bk.advancePaid, notes)
                    activeBooking = null
                }) { Text("Update", color = ChampagneGold) }
            },
            dismissButton = { TextButton(onClick = { activeBooking = null }) { Text("Cancel", color = NeutralGrey) } }
        )
    }
}

@Composable
fun AdminQuotationsSection(
    quotations: List<Quotation>,
    enquiries: List<Enquiry>,
    settings: BusinessSettings,
    onSaveQuotation: (Quotation) -> Unit,
    onMessage: (String, Boolean) -> Unit,
) {
    val context = LocalContext.current
    var editingQuote by remember { mutableStateOf<Quotation?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GoldPrimaryButton(
                text = "Generate New Quotation",
                icon = Icons.Outlined.Add,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    val enq = enquiries.firstOrNull()
                    editingQuote = Quotation(
                        enquiryId = enq?.id.orEmpty(),
                        userId = enq?.userId ?: "manual_quote",
                        customerName = enq?.customerName.orEmpty(),
                        customerPhone = enq?.phone.orEmpty(),
                        eventDate = enq?.eventDate.orEmpty(),
                        eventLocation = enq?.eventLocation.orEmpty(),
                        lineItemsSummary = enq?.let { "${it.itemTitle} x ${it.quantity}" }.orEmpty(),
                        subtotalAmount = enq?.estimatedRentalAmount ?: 0.0,
                        securityDeposit = enq?.estimatedSecurityDeposit ?: 0.0,
                        transportSetupCharges = enq?.estimatedDeliveryCharge ?: settings.deliveryChargeFlat,
                        taxPercent = settings.taxPercent,
                        termsAndConditions = settings.rentalPolicies,
                        status = QuotationStatus.DRAFT.name
                    )
                }
            )
        }
        items(quotations, key = { it.id }) { q ->
            Surface(color = ObsidianCharcoal, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, HairlineBorder), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(q.quotationNo, style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                        StatusPill(text = q.statusEnum.label)
                    }
                    Text("${q.customerName} • ${BusinessLogic.formatInr(q.finalAmount)}", style = MaterialTheme.typography.titleMedium, color = WarmIvory)
                    Text(q.lineItemsSummary, style = MaterialTheme.typography.bodySmall, color = NeutralGrey)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GoldOutlinedButton(
                            text = "PDF",
                            icon = Icons.Outlined.PictureAsPdf,
                            modifier = Modifier.weight(1f).height(48.dp),
                            onClick = {
                                QuotationPdfExporter.generateAndSharePdf(context, q, settings)
                                    .onFailure { onMessage("PDF failed: ${it.localizedMessage}", true) }
                            }
                        )
                        GoldOutlinedButton(
                            text = "WhatsApp",
                            icon = Icons.Outlined.Chat,
                            modifier = Modifier.weight(1f).height(48.dp),
                            onClick = {
                                val msg = "Hello ${q.customerName}, here is your AUREON EVENTS quotation ${q.quotationNo} for ${BusinessLogic.formatInr(q.finalAmount)} (Deposit separate: ${BusinessLogic.formatInr(q.securityDeposit)}). Valid till ${q.validityDate.ifBlank { "confirmation" }}."
                                openWhatsApp(context, q.customerPhone.ifBlank { settings.whatsapp }, msg)
                            }
                        )
                        GoldOutlinedButton(
                            text = "Edit",
                            modifier = Modifier.weight(1f).height(48.dp),
                            onClick = { editingQuote = q }
                        )
                    }
                }
            }
        }
    }

    editingQuote?.let { initial ->
        var custName by remember { mutableStateOf(initial.customerName) }
        var custPhone by remember { mutableStateOf(initial.customerPhone) }
        var date by remember { mutableStateOf(initial.eventDate) }
        var loc by remember { mutableStateOf(initial.eventLocation) }
        var summary by remember { mutableStateOf(initial.lineItemsSummary) }
        var subtotal by remember { mutableStateOf(initial.subtotalAmount.toString()) }
        var deposit by remember { mutableStateOf(initial.securityDeposit.toString()) }
        var transport by remember { mutableStateOf(initial.transportSetupCharges.toString()) }
        var tax by remember { mutableStateOf(initial.taxPercent.toString()) }
        var advance by remember { mutableStateOf(initial.advanceAmount.toString()) }
        var validity by remember { mutableStateOf(initial.validityDate) }
        var status by remember { mutableStateOf(initial.statusEnum) }

        AlertDialog(
            onDismissRequest = { editingQuote = null },
            containerColor = ObsidianCharcoal,
            title = { Text("Quotation Builder", color = WarmIvory) },
            text = {
                LazyColumn(Modifier.height(400.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { OutlinedTextField(custName, { custName = it }, label = { Text("Customer Name *") }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
                    item { OutlinedTextField(custPhone, { custPhone = it }, label = { Text("Phone / WhatsApp") }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
                    item { OutlinedTextField(date, { date = it }, label = { Text("Event Date") }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
                    item { OutlinedTextField(loc, { loc = it }, label = { Text("Event Location") }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
                    item { OutlinedTextField(summary, { summary = it }, label = { Text("Line Items Breakdown *") }, modifier = Modifier.fillMaxWidth(), minLines = 3) }
                    item { OutlinedTextField(subtotal, { subtotal = it }, label = { Text("Subtotal ₹") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth(), singleLine = true) }
                    item { OutlinedTextField(deposit, { deposit = it }, label = { Text("Security Deposit ₹ (Separate)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth(), singleLine = true) }
                    item { OutlinedTextField(transport, { transport = it }, label = { Text("Transport & Setup ₹") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth(), singleLine = true) }
                    item { OutlinedTextField(tax, { tax = it }, label = { Text("Tax %") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth(), singleLine = true) }
                    item { OutlinedTextField(advance, { advance = it }, label = { Text("Advance Requested ₹") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth(), singleLine = true) }
                    item { OutlinedTextField(validity, { validity = it }, label = { Text("Validity Date") }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(QuotationStatus.entries) { st ->
                                FilterChip(selected = status == st, onClick = { status = st }, label = { Text(st.label) })
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(enabled = custName.isNotBlank() && summary.isNotBlank(), onClick = {
                    onSaveQuotation(
                        initial.copy(
                            customerName = custName,
                            customerPhone = custPhone,
                            eventDate = date,
                            eventLocation = loc,
                            lineItemsSummary = summary,
                            subtotalAmount = subtotal.toDoubleOrNull() ?: 0.0,
                            securityDeposit = deposit.toDoubleOrNull() ?: 0.0,
                            transportSetupCharges = transport.toDoubleOrNull() ?: 0.0,
                            taxPercent = tax.toDoubleOrNull() ?: 0.0,
                            advanceAmount = advance.toDoubleOrNull() ?: 0.0,
                            validityDate = validity,
                            status = status.name
                        )
                    )
                    editingQuote = null
                }) { Text("Save Quote", color = ChampagneGold) }
            },
            dismissButton = { TextButton(onClick = { editingQuote = null }) { Text("Cancel", color = NeutralGrey) } }
        )
    }
}

@Composable
fun AdminCustomersSection(
    customers: List<UserProfile>,
    enquiries: List<Enquiry>,
    bookings: List<Booking>,
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(customers, key = { it.id }) { c ->
            val enqCount = enquiries.count { it.userId == c.userId }
            val bkCount = bookings.count { it.userId == c.userId }
            Surface(color = ObsidianCharcoal, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, HairlineBorder), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(c.displayName.ifBlank { "Customer" }, style = MaterialTheme.typography.titleMedium, color = WarmIvory)
                    Text(c.email, style = MaterialTheme.typography.bodySmall, color = NeutralGrey)
                    Text("$enqCount enquiries • $bkCount bookings", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                }
            }
        }
    }
}

@Composable
fun AdminSettingsSection(
    settings: BusinessSettings,
    onSave: (BusinessSettings) -> Unit,
) {
    var name by remember(settings) { mutableStateOf(settings.businessName) }
    var location by remember(settings) { mutableStateOf(settings.location) }
    var phone by remember(settings) { mutableStateOf(settings.phone) }
    var whatsapp by remember(settings) { mutableStateOf(settings.whatsapp) }
    var instagram by remember(settings) { mutableStateOf(settings.instagram) }
    var delivery by remember(settings) { mutableStateOf(settings.deliveryChargeFlat.toString()) }
    var tax by remember(settings) { mutableStateOf(settings.taxPercent.toString()) }
    var policies by remember(settings) { mutableStateOf(settings.rentalPolicies) }
    var depositRules by remember(settings) { mutableStateOf(settings.securityDepositRules) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { OutlinedTextField(name, { name = it }, label = { Text("Business Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
        item { OutlinedTextField(location, { location = it }, label = { Text("Address / Location") }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
        item { OutlinedTextField(phone, { phone = it }, label = { Text("Phone Number") }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
        item { OutlinedTextField(whatsapp, { whatsapp = it }, label = { Text("WhatsApp Number (with country code)") }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
        item { OutlinedTextField(instagram, { instagram = it }, label = { Text("Instagram Handle") }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
        item { OutlinedTextField(delivery, { delivery = it }, label = { Text("Default Flat Delivery Charge ₹") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth(), singleLine = true) }
        item { OutlinedTextField(tax, { tax = it }, label = { Text("Default Tax %") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth(), singleLine = true) }
        item { OutlinedTextField(policies, { policies = it }, label = { Text("Rental Policies") }, modifier = Modifier.fillMaxWidth(), minLines = 3) }
        item { OutlinedTextField(depositRules, { depositRules = it }, label = { Text("Security Deposit Rules") }, modifier = Modifier.fillMaxWidth(), minLines = 3) }
        item {
            GoldPrimaryButton(
                text = "Save Studio Settings",
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    onSave(
                        settings.copy(
                            businessName = name,
                            location = location,
                            phone = phone,
                            whatsapp = whatsapp,
                            instagram = instagram,
                            deliveryChargeFlat = delivery.toDoubleOrNull() ?: 0.0,
                            taxPercent = tax.toDoubleOrNull() ?: 0.0,
                            rentalPolicies = policies,
                            securityDepositRules = depositRules
                        )
                    )
                }
            )
        }
    }
}
