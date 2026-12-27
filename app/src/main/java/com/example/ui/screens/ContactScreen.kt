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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.BusinessSettings
import com.example.ui.components.AureonBrandMark
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.GoogleSignInButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.openInstagram
import com.example.ui.components.openPhoneDialer
import com.example.ui.components.openWhatsApp
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.HairlineGold
import com.example.ui.theme.NeutralGrey
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianCharcoal
import com.example.ui.theme.WarmIvory

@Composable
fun ContactScreen(
    settings: BusinessSettings,
    isSignedIn: Boolean,
    isAdmin: Boolean,
    onOpenAdmin: () -> Unit,
    onAuthError: (String) -> Unit,
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBlack),
        contentPadding = PaddingValues(top = 18.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            SectionHeader(
                eyebrow = "Pune Studio",
                title = "Contact AUREON EVENTS",
                subtitle = "Reach out for rentals, bespoke setups, quotations & venue walkthroughs.",
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                color = ObsidianCharcoal,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, HairlineGold)
            ) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AureonBrandMark(size = 48.dp)
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text(settings.businessName, style = MaterialTheme.typography.headlineMedium, color = WarmIvory)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(settings.location, style = MaterialTheme.typography.bodyMedium, color = NeutralGrey)
                            }
                        }
                    }

                    HorizontalDivider(color = HairlineBorder)

                    ContactDetailRow(Icons.Outlined.Phone, "Phone", settings.phone) {
                        openPhoneDialer(context, settings.phone)
                    }
                    ContactDetailRow(Icons.Outlined.Chat, "WhatsApp", settings.phone) {
                        openWhatsApp(context, settings.whatsapp, "Hello AUREON EVENTS, I would like to connect regarding an upcoming event in Pune.")
                    }
                    ContactDetailRow(Icons.Outlined.CameraAlt, "Instagram", settings.instagram) {
                        openInstagram(context, settings.instagram)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        GoldPrimaryButton(
                            text = "WhatsApp Now",
                            icon = Icons.Outlined.Chat,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                openWhatsApp(context, settings.whatsapp, "Hello AUREON EVENTS, please share rental availability details.")
                            }
                        )
                        GoldOutlinedButton(
                            text = "Call Studio",
                            icon = Icons.Outlined.Phone,
                            modifier = Modifier.weight(1f),
                            onClick = { openPhoneDialer(context, settings.phone) }
                        )
                    }
                }
            }
        }

        // Admin Access Entry (verified role check enforced server-side & in client)
        item {
            Surface(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                color = ObsidianCharcoal,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, if (isAdmin) HairlineGold else HairlineBorder)
            ) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.AdminPanelSettings, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(10.dp))
                            Text("Owner Admin Console", style = MaterialTheme.typography.titleMedium, color = WarmIvory)
                        }
                        if (isAdmin) StatusPill(text = "Authorized")
                    }
                    when {
                        isAdmin -> {
                            Text(
                                "Manage inventory, products, setups, pricing, enquiries, bookings, quotations, and studio settings.",
                                style = MaterialTheme.typography.bodySmall,
                                color = NeutralGrey
                            )
                            GoldPrimaryButton(
                                text = "Open Admin Dashboard",
                                onClick = onOpenAdmin,
                                testTag = "open_admin_dashboard_button",
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        !isSignedIn -> {
                            Text(
                                "Business owners can sign in with their authorized Google account to access inventory and booking management.",
                                style = MaterialTheme.typography.bodySmall,
                                color = NeutralGrey
                            )
                            GoogleSignInButton(
                                text = "Owner Sign in with Google",
                                onAuthSuccess = {},
                                onAuthError = onAuthError
                            )
                        }
                        else -> {
                            Text(
                                "Admin access is restricted to verified AUREON EVENTS owner accounts. Customer accounts cannot access admin functions.",
                                style = MaterialTheme.typography.bodySmall,
                                color = NeutralGrey
                            )
                        }
                    }
                }
            }
        }

        // Studio Policies
        item {
            Surface(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                color = ObsidianCharcoal,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, HairlineBorder)
            ) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("RENTAL POLICIES & DEPOSIT RULES", style = MaterialTheme.typography.labelMedium, color = ChampagneGold)
                    Text(settings.rentalPolicies, style = MaterialTheme.typography.bodyMedium, color = WarmIvory.copy(alpha = 0.88f))
                    HorizontalDivider(color = HairlineBorder)
                    Text("SECURITY DEPOSIT", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                    Text(settings.securityDepositRules, style = MaterialTheme.typography.bodySmall, color = NeutralGrey)
                }
            }
        }
    }
}

@Composable
private fun ContactDetailRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = label, tint = ChampagneGold, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(12.dp))
            Column {
                Text(label, style = MaterialTheme.typography.bodySmall, color = NeutralGrey)
                Text(value, style = MaterialTheme.typography.titleSmall, color = WarmIvory)
            }
        }
        Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(18.dp))
    }
}
