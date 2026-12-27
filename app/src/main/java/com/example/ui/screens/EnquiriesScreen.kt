package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.domain.BusinessLogic
import com.example.data.firebase.signOutUser
import com.example.data.model.Booking
import com.example.data.model.BusinessSettings
import com.example.data.model.DecorationSetup
import com.example.data.model.Enquiry
import com.example.data.model.EnquiryStatus
import com.example.data.model.Product
import com.example.data.model.Quotation
import com.example.data.model.UserProfile
import com.example.ui.components.EditorialEmptyState
import com.example.ui.components.EnquiryStatusPill
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoogleSignInButton
import com.example.ui.components.QuotationPdfExporter
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.openWhatsApp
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
import com.example.ui.theme.WarmIvory

@Composable
fun EnquiriesScreen(
    isSignedIn: Boolean,
    userDisplayName: String,
    userEmail: String,
    profile: UserProfile?,
    enquiries: List<Enquiry>,
    bookings: List<Booking>,
    quotations: List<Quotation>,
    products: List<Product>,
    setups: List<DecorationSetup>,
    settings: BusinessSettings,
    onCancelEnquiry: (String) -> Unit,
    onOpenProduct: (Product) -> Unit,
    onOpenSetup: (DecorationSetup) -> Unit,
    onExploreCollection: () -> Unit,
    onAuthError: (String) -> Unit,
    onMessage: (String, Boolean) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var activeTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("My Enquiries", "Bookings", "Quotations", "Saved")

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBlack),
        contentPadding = PaddingValues(top = 18.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SectionHeader(
                eyebrow = "Customer Portal",
                title = "My Enquiries",
                subtitle = if (isSignedIn) "Signed in as $userDisplayName" else "Optional account to track enquiries, quotes & saved items",
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }

        if (!isSignedIn) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    color = ObsidianCharcoal,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, HairlineGold)
                ) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text("Track Your Celebration", style = MaterialTheme.typography.headlineMedium, color = WarmIvory)
                        Text(
                            "You can browse freely without signing in. Sign in with Google whenever you want to submit enquiries, save products & setups, view approved quotations, or check booking confirmations.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = NeutralGrey
                        )
                        GoogleSignInButton(
                            text = "Sign in with Google",
                            onAuthSuccess = {},
                            onAuthError = onAuthError
                        )
                        GoldOutlinedButton(
                            text = "Contact Support on WhatsApp",
                            icon = Icons.Outlined.Chat,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                openWhatsApp(context, settings.whatsapp, "Hello AUREON EVENTS, I need assistance with my event enquiry.")
                            }
                        )
                    }
                }
            }
        } else {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    color = ObsidianCharcoal,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, HairlineBorder)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(userDisplayName.ifBlank { "Customer" }, style = MaterialTheme.typography.titleMedium, color = WarmIvory)
                            Text(userEmail, style = MaterialTheme.typography.bodySmall, color = NeutralGrey)
                        }
                        GoldOutlinedButton(
                            text = "Sign Out",
                            icon = Icons.AutoMirrored.Outlined.Logout,
                            onClick = { signOutUser(credentialManager, scope) },
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }
            }

            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(tabs.indices.toList()) { idx ->
                        FilterChip(
                            selected = activeTab == idx,
                            onClick = { activeTab = idx },
                            label = { Text(tabs[idx]) }
                        )
                    }
                }
            }

            when (activeTab) {
                0 -> {
                    if (enquiries.isEmpty()) {
                        item {
                            EditorialEmptyState(
                                title = "No Enquiries Yet",
                                message = "Explore products or setups and submit an enquiry to receive confirmation and a quotation from AUREON EVENTS.",
                                actionLabel = "Explore Collection",
                                onAction = onExploreCollection,
                                modifier = Modifier.padding(horizontal = 20.dp)
                            )
                        }
                    } else {
                        items(enquiries, key = { it.id }) { enq ->
                            CustomerEnquiryCard(
                                enquiry = enq,
                                settings = settings,
                                onCancel = { onCancelEnquiry(enq.id) }
                            )
                        }
                    }
                }
                1 -> {
                    if (bookings.isEmpty()) {
                        item {
                            EditorialEmptyState(
                                title = "No Confirmed Bookings",
                                message = "Once AUREON EVENTS confirms availability and advance details, your reserved bookings appear here.",
                                modifier = Modifier.padding(horizontal = 20.dp)
                            )
                        }
                    } else {
                        items(bookings, key = { it.id }) { bk ->
                            CustomerBookingCard(booking = bk)
                        }
                    }
                }
                2 -> {
                    if (quotations.isEmpty()) {
                        item {
                            EditorialEmptyState(
                                title = "No Quotations Shared Yet",
                                message = "Approved quotations prepared by AUREON EVENTS appear here with PDF download and WhatsApp support.",
                                modifier = Modifier.padding(horizontal = 20.dp)
                            )
                        }
                    } else {
                        items(quotations, key = { it.id }) { q ->
                            CustomerQuotationCard(
                                quotation = q,
                                settings = settings,
                                onExportPdf = {
                                    QuotationPdfExporter.generateAndSharePdf(context, q, settings)
                                        .onFailure { onMessage("Could not export PDF: ${it.localizedMessage}", true) }
                                }
                            )
                        }
                    }
                }
                3 -> {
                    val savedProds = products.filter { it.id in (profile?.savedProductIds ?: emptyList()) }
                    val savedSetups = setups.filter { it.id in (profile?.savedSetupIds ?: emptyList()) }
                    if (savedProds.isEmpty() && savedSetups.isEmpty()) {
                        item {
                            EditorialEmptyState(
                                title = "Nothing Saved Yet",
                                message = "Tap the bookmark icon on any product or decoration setup to keep it handy here.",
                                actionLabel = "Browse Collection",
                                onAction = onExploreCollection,
                                modifier = Modifier.padding(horizontal = 20.dp)
                            )
                        }
                    } else {
                        items(savedProds, key = { "p_${it.id}" }) { p ->
                            Surface(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).clickable { onOpenProduct(p) },
                                color = ObsidianCharcoal,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, HairlineBorder)
                            ) {
                                Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text("SAVED PRODUCT", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                                        Text(p.name, style = MaterialTheme.typography.titleMedium, color = WarmIvory)
                                    }
                                    Text("View →", style = MaterialTheme.typography.labelMedium, color = ChampagneGoldLight)
                                }
                            }
                        }
                        items(savedSetups, key = { "s_${it.id}" }) { s ->
                            Surface(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).clickable { onOpenSetup(s) },
                                color = ObsidianCharcoal,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, HairlineBorder)
                            ) {
                                Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text("SAVED SETUP", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                                        Text(s.name, style = MaterialTheme.typography.titleMedium, color = WarmIvory)
                                    }
                                    Text("View →", style = MaterialTheme.typography.labelMedium, color = ChampagneGoldLight)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomerEnquiryCard(
    enquiry: Enquiry,
    settings: BusinessSettings,
    onCancel: () -> Unit,
) {
    val context = LocalContext.current
    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        color = ObsidianCharcoal,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(enquiry.referenceNo, style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                EnquiryStatusPill(enquiry.statusEnum)
            }
            Text(enquiry.itemTitle, style = MaterialTheme.typography.titleLarge, color = WarmIvory)
            Text(enquiry.statusEnum.description, style = MaterialTheme.typography.bodySmall, color = NeutralGrey)
            Text(
                "${enquiry.enquiryTypeEnum.label} • Qty ${enquiry.quantity} • ${enquiry.eventDate.ifBlank { "Date TBC" }}",
                style = MaterialTheme.typography.bodyMedium,
                color = WarmIvory.copy(alpha = 0.85f)
            )
            Text("Location: ${enquiry.eventLocation}", style = MaterialTheme.typography.bodySmall, color = NeutralGrey)
            enquiry.estimatedTotal?.let {
                Text("Estimated Total: ${BusinessLogic.formatInr(it)} (includes deposit if applicable)", style = MaterialTheme.typography.bodySmall, color = ChampagneGoldLight)
            }
            HorizontalDivider(color = HairlineBorder)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                GoldOutlinedButton(
                    text = "WhatsApp",
                    icon = Icons.Outlined.Chat,
                    modifier = Modifier.weight(1f).height(48.dp),
                    onClick = {
                        val msg = BusinessLogic.buildEnquiryWhatsAppMessage(
                            enquiry.customerName, enquiry.itemTitle, enquiry.quantity, enquiry.eventDate, enquiry.eventLocation, enquiry.referenceNo
                        )
                        openWhatsApp(context, settings.whatsapp, msg)
                    }
                )
                if (enquiry.statusEnum == EnquiryStatus.NEW_ENQUIRY || enquiry.statusEnum == EnquiryStatus.UNDER_REVIEW) {
                    GoldOutlinedButton(
                        text = "Cancel",
                        modifier = Modifier.weight(1f).height(48.dp),
                        onClick = onCancel
                    )
                }
            }
        }
    }
}

@Composable
private fun CustomerBookingCard(booking: Booking) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        color = ObsidianCharcoal,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, HairlineGold)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(booking.referenceNo, style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                StatusPill(
                    text = booking.statusEnum.label,
                    containerColor = StatusPositiveBg,
                    contentColor = StatusPositive
                )
            }
            Text(booking.itemName, style = MaterialTheme.typography.titleLarge, color = WarmIvory)
            Text("Dates: ${booking.rentalStartDate} → ${booking.rentalReturnDate}  •  Qty ${booking.quantity}", style = MaterialTheme.typography.bodySmall, color = NeutralGrey)
            HorizontalDivider(color = HairlineBorder)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Rental / Service Amount", style = MaterialTheme.typography.bodySmall, color = NeutralGrey)
                Text(BusinessLogic.formatInr(booking.rentalAmount), style = MaterialTheme.typography.bodySmall, color = WarmIvory)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Security Deposit (Separate)", style = MaterialTheme.typography.bodySmall, color = NeutralGrey)
                Text(BusinessLogic.formatInr(booking.securityDeposit), style = MaterialTheme.typography.bodySmall, color = ChampagneGoldLight)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Advance Paid / Balance Due", style = MaterialTheme.typography.bodySmall, color = NeutralGrey)
                Text(
                    "${BusinessLogic.formatInr(booking.advancePaid)} / ${BusinessLogic.formatInr(booking.balanceDue)}",
                    style = MaterialTheme.typography.titleSmall,
                    color = ChampagneGold
                )
            }
        }
    }
}

@Composable
private fun CustomerQuotationCard(
    quotation: Quotation,
    settings: BusinessSettings,
    onExportPdf: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        color = ObsidianCharcoal,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, HairlineGold)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(quotation.quotationNo, style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                StatusPill(text = quotation.statusEnum.label)
            }
            Text(quotation.lineItemsSummary, style = MaterialTheme.typography.bodyMedium, color = WarmIvory)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Final Total", style = MaterialTheme.typography.titleMedium, color = WarmIvory)
                Text(BusinessLogic.formatInr(quotation.finalAmount), style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
            }
            Text(
                "Includes refundable deposit: ${BusinessLogic.formatInr(quotation.securityDeposit)} • Advance: ${BusinessLogic.formatInr(quotation.advanceAmount)}",
                style = MaterialTheme.typography.bodySmall,
                color = NeutralGrey
            )
            GoldOutlinedButton(
                text = "Download / Share PDF Quotation",
                icon = Icons.Outlined.PictureAsPdf,
                onClick = onExportPdf,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
