package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import coil.compose.AsyncImage
import com.example.R
import com.example.data.domain.BusinessLogic
import com.example.data.domain.CostBreakdown
import com.example.data.firebase.onGoogleSignInClicked
import com.example.data.model.EnquiryStatus
import com.example.data.model.Product
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldLight
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.HairlineGold
import com.example.ui.theme.NeutralGrey
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusDangerBg
import com.example.ui.theme.StatusInfo
import com.example.ui.theme.StatusInfoBg
import com.example.ui.theme.StatusPositive
import com.example.ui.theme.StatusPositiveBg
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StatusWarningBg
import com.example.ui.theme.WarmIvory

@Composable
fun StudioAsyncImage(
    model: Any,
    contentDescription: String,
    modifier: Modifier = Modifier,
    fallbackRes: Int = R.drawable.img_catalogue_editorial,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(fallbackRes)
    } else {
        null
    }
    AsyncImage(
        model = model,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = painterResource(fallbackRes),
        fallback = painterResource(fallbackRes),
        modifier = modifier,
        contentScale = contentScale,
    )
}

@Composable
fun AureonBrandMark(
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
) {
    StudioAsyncImage(
        model = R.drawable.aureon_icon_mark,
        contentDescription = "AUREON EVENTS logo",
        fallbackRes = R.drawable.aureon_icon_mark,
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(8.dp))
            .border(1.dp, HairlineGold, RoundedCornerShape(8.dp))
    )
}

@Composable
fun SectionHeader(
    eyebrow: String? = null,
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            if (!eyebrow.isNullOrBlank()) {
                Text(
                    text = eyebrow.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = ChampagneGold,
                    letterSpacing = 1.6.sp
                )
                Spacer(Modifier.height(4.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = WarmIvory,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = NeutralGrey
                )
            }
        }
        if (actionLabel != null && onAction != null) {
            OutlinedButton(
                onClick = onAction,
                border = BorderStroke(1.dp, HairlineGold),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(actionLabel, style = MaterialTheme.typography.labelMedium, color = ChampagneGoldLight)
            }
        }
    }
}

@Composable
fun StatusPill(
    text: String,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = ChampagneGoldLight,
    borderColor: Color = HairlineGold,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = containerColor,
        contentColor = contentColor,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(0.75.dp, borderColor)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun EnquiryStatusPill(status: EnquiryStatus) {
    val (bg, fg, border) = when (status) {
        EnquiryStatus.CONFIRMED, EnquiryStatus.COMPLETED -> Triple(StatusPositiveBg, StatusPositive, StatusPositive.copy(alpha = 0.4f))
        EnquiryStatus.NEW_ENQUIRY, EnquiryStatus.UNDER_REVIEW -> Triple(StatusInfoBg, StatusInfo, StatusInfo.copy(alpha = 0.4f))
        EnquiryStatus.QUOTATION_SENT, EnquiryStatus.AWAITING_ADVANCE, EnquiryStatus.IN_PROGRESS -> Triple(StatusWarningBg, StatusWarning, StatusWarning.copy(alpha = 0.4f))
        EnquiryStatus.CANCELLED -> Triple(StatusDangerBg, StatusDanger, StatusDanger.copy(alpha = 0.4f))
    }
    StatusPill(text = status.label, containerColor = bg, contentColor = fg, borderColor = border)
}

@Composable
fun GoldPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    testTag: String? = null,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .height(50.dp)
            .let { if (testTag != null) it.testTag(testTag) else it },
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = ChampagneGold,
            contentColor = ObsidianBlack,
            disabledContainerColor = ObsidianElevated,
            disabledContentColor = NeutralGrey
        ),
        contentPadding = PaddingValues(horizontal = 20.dp)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun GoldOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    testTag: String? = null,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .height(50.dp)
            .let { if (testTag != null) it.testTag(testTag) else it },
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, HairlineGold),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = ChampagneGoldLight),
        contentPadding = PaddingValues(horizontal = 20.dp)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun EditorialEmptyState(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    secondaryActionLabel: String? = null,
    onSecondaryAction: (() -> Unit)? = null,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            StudioAsyncImage(
                model = R.drawable.img_empty_studio,
                contentDescription = "Minimal studio arch illustration",
                fallbackRes = R.drawable.img_empty_studio,
                modifier = Modifier
                    .size(110.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, HairlineGold.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
            )
            Spacer(Modifier.height(18.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = WarmIvory,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = NeutralGrey,
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(20.dp))
                GoldPrimaryButton(text = actionLabel, onClick = onAction)
            }
            if (secondaryActionLabel != null && onSecondaryAction != null) {
                Spacer(Modifier.height(10.dp))
                GoldOutlinedButton(text = secondaryActionLabel, onClick = onSecondaryAction)
            }
        }
    }
}

@Composable
fun CostBreakdownCard(
    breakdown: CostBreakdown,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, HairlineGold)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "ESTIMATED COST BREAKDOWN (${breakdown.pricingMethodLabel.uppercase()})",
                style = MaterialTheme.typography.labelMedium,
                color = ChampagneGold
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Product Amount", style = MaterialTheme.typography.bodyMedium, color = NeutralGrey)
                Text(
                    breakdown.rentalOrPurchaseAmount?.let { BusinessLogic.formatInr(it) } ?: "Quoted on review",
                    style = MaterialTheme.typography.bodyMedium,
                    color = WarmIvory
                )
            }
            if (breakdown.securityDeposit > 0.0) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Security Deposit (Separate)", style = MaterialTheme.typography.bodyMedium, color = NeutralGrey)
                    Text(BusinessLogic.formatInr(breakdown.securityDeposit), style = MaterialTheme.typography.bodyMedium, color = ChampagneGoldLight)
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Delivery / Pickup Estimate", style = MaterialTheme.typography.bodyMedium, color = NeutralGrey)
                Text(
                    if (breakdown.deliveryCharge > 0.0) BusinessLogic.formatInr(breakdown.deliveryCharge) else "As applicable",
                    style = MaterialTheme.typography.bodyMedium,
                    color = WarmIvory
                )
            }
            HorizontalDivider(color = HairlineBorder, modifier = Modifier.padding(vertical = 4.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Estimated Total", style = MaterialTheme.typography.titleMedium, color = WarmIvory)
                Text(
                    breakdown.estimatedTotal?.let { BusinessLogic.formatInr(it) } ?: "Pending quotation",
                    style = MaterialTheme.typography.titleMedium,
                    color = ChampagneGold
                )
            }
            Text(
                text = "Submission creates an enquiry only. Final availability and pricing are confirmed by AUREON EVENTS.",
                style = MaterialTheme.typography.bodySmall,
                color = NeutralGrey
            )
        }
    }
}

@Composable
fun GoogleSignInButton(
    text: String = "Sign in with Google",
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }

    GoldPrimaryButton(
        text = if (isLoading) "Signing in..." else text,
        enabled = !isLoading,
        icon = if (isLoading) null else Icons.Outlined.AccountCircle,
        testTag = "google_sign_in_button",
        modifier = modifier.fillMaxWidth(),
        onClick = {
            isLoading = true
            onGoogleSignInClicked(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {
                    isLoading = false
                    onAuthSuccess()
                },
                onAuthError = { msg ->
                    isLoading = false
                    onAuthError(msg)
                },
                scope = scope,
                onAuthCancelled = { isLoading = false }
            )
        }
    )
}

fun formatProductRentalDisplay(product: Product): String? = when {
    product.listingModeEnum.name == "SALE" -> null
    product.pricingMethodEnum.name == "PER_EVENT" && product.rentalPricePerEvent != null ->
        "${BusinessLogic.formatInr(product.rentalPricePerEvent)} / event"
    product.rentalPricePerDay != null ->
        "${BusinessLogic.formatInr(product.rentalPricePerDay)} / day"
    product.rentalPricePerEvent != null ->
        "${BusinessLogic.formatInr(product.rentalPricePerEvent)} / event"
    else -> null
}

fun formatProductSaleDisplay(product: Product): String? =
    if (product.listingModeEnum.name != "RENT" && product.purchasePrice != null) {
        "Buy ${BusinessLogic.formatInr(product.purchasePrice)}"
    } else null

fun openWhatsApp(context: Context, phone: String, message: String) {
    val url = BusinessLogic.buildWhatsAppUrl(phone, message)
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    runCatching { context.startActivity(intent) }
}

fun openPhoneDialer(context: Context, phone: String) {
    val digits = phone.filter { it.isDigit() || it == '+' }
    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$digits"))
    runCatching { context.startActivity(intent) }
}

fun openInstagram(context: Context, handle: String) {
    val clean = handle.trim().removePrefix("@")
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.instagram.com/$clean/"))
    runCatching { context.startActivity(intent) }
}

@Composable
fun StudioGradientHeroOverlay(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        ObsidianBlack.copy(alpha = 0.25f),
                        ObsidianBlack.copy(alpha = 0.65f),
                        ObsidianBlack.copy(alpha = 0.96f),
                    )
                )
            )
    )
}
