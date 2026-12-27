package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Architecture
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Cake
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Chair
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Diamond
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.TheaterComedy
import androidx.compose.material.icons.outlined.ViewInAr
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.domain.BusinessLogic
import com.example.data.model.BusinessSettings
import com.example.data.model.Category
import com.example.data.model.DecorationSetup
import com.example.data.model.Product
import com.example.ui.components.AureonBrandMark
import com.example.ui.components.EditorialEmptyState
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.StudioAsyncImage
import com.example.ui.components.formatProductRentalDisplay
import com.example.ui.components.formatProductSaleDisplay
import com.example.ui.components.openInstagram
import com.example.ui.components.openPhoneDialer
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
fun HomeScreen(
    settings: BusinessSettings,
    categories: List<Category>,
    products: List<Product>,
    setups: List<DecorationSetup>,
    onExploreCollection: (String?) -> Unit,
    onExploreSetups: () -> Unit,
    onOpenProduct: (Product) -> Unit,
    onOpenSetup: (DecorationSetup) -> Unit,
    onOpenCustomBuilder: () -> Unit,
    onOpenAdmin: () -> Unit,
    isAdmin: Boolean,
) {
    val context = LocalContext.current
    val featuredProducts = products.filter { it.featured }.ifEmpty { products.take(6) }
    val featuredSetups = setups.filter { it.featured }.ifEmpty { setups.take(4) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(32.dp)
    ) {
        // 1. Minimalist Luxury Hero Section
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(470.dp)
            ) {
                StudioAsyncImage(
                    model = R.drawable.img_hero_celebration,
                    contentDescription = "AUREON EVENTS luxury draped gold arch installation",
                    fallbackRes = R.drawable.img_hero_celebration,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    ObsidianBlack.copy(alpha = 0.55f),
                                    ObsidianBlack.copy(alpha = 0.40f),
                                    ObsidianBlack.copy(alpha = 0.88f),
                                    ObsidianBlack
                                )
                            )
                        )
                )

                // Top Brand Bar inside Hero
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AureonBrandMark(size = 38.dp)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = settings.businessName.ifBlank { "AUREON EVENTS" },
                                style = MaterialTheme.typography.titleMedium,
                                color = WarmIvory,
                                letterSpacing = 1.6.sp
                            )
                            Text(
                                text = "PUNE • EVENT STUDIO",
                                style = MaterialTheme.typography.labelSmall,
                                color = ChampagneGold
                            )
                        }
                    }
                    if (isAdmin) {
                        Surface(
                            color = ObsidianBlack.copy(alpha = 0.78f),
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, ChampagneGold),
                            modifier = Modifier
                                .height(48.dp)
                                .clickable(onClick = onOpenAdmin)
                                .testTag("home_admin_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Admin Panel",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ChampagneGoldLight
                                )
                            }
                        }
                    }
                }

                // Hero Editorial Copy
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 20.dp, vertical = 22.dp)
                ) {
                    Text(
                        text = "RENTALS  •  STYLING  •  SETUPS",
                        style = MaterialTheme.typography.labelMedium,
                        color = ChampagneGold,
                        letterSpacing = 2.sp
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Create Your\nCelebration.",
                        style = MaterialTheme.typography.displayLarge,
                        color = WarmIvory
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Explore premium event essentials and thoughtfully designed setups.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = WarmIvory.copy(alpha = 0.84f)
                    )
                    Spacer(Modifier.height(22.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        GoldPrimaryButton(
                            text = "Explore Collection",
                            onClick = { onExploreCollection(null) },
                            testTag = "hero_explore_collection",
                            modifier = Modifier.weight(1f)
                        )
                        GoldOutlinedButton(
                            text = "Explore Setups",
                            onClick = onExploreSetups,
                            testTag = "hero_explore_setups",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // 2. Active Category Shortcuts (only categories activated by admin)
        if (categories.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    SectionHeader(
                        eyebrow = "Curated Catalogue",
                        title = "Browse by Category",
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(categories, key = { it.id }) { category ->
                            CategoryShortcutCard(
                                category = category,
                                onClick = {
                                    if (category.slug == "complete-setups" || category.id == "complete_setups") {
                                        onExploreSetups()
                                    } else {
                                        onExploreCollection(category.id)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }

        // 3. Featured Products
        item {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                SectionHeader(
                    eyebrow = "Collection Highlights",
                    title = "Featured Products",
                    subtitle = "Real availability verified prior to booking confirmation.",
                    actionLabel = "View All",
                    onAction = { onExploreCollection(null) },
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
                if (featuredProducts.isEmpty()) {
                    EditorialEmptyState(
                        title = if (isAdmin) "Drafts Ready in Admin" else "Catalogue Ready for Curation",
                        message = if (isAdmin) {
                            "Your real inventory items stay hidden from customers until you upload photos, enter rental prices, and activate them in the Admin Panel."
                        } else {
                            "AUREON EVENTS keeps its catalogue 100% real—no invented products or prices. New rentals and essentials appear here as soon as the studio adds them."
                        },
                        actionLabel = if (isAdmin) "Open Admin Inventory" else "Build Custom Enquiry",
                        onAction = if (isAdmin) onOpenAdmin else onOpenCustomBuilder,
                        secondaryActionLabel = "Contact Studio",
                        onSecondaryAction = {
                            openWhatsApp(
                                context,
                                settings.whatsapp,
                                "Hello AUREON EVENTS, I would like to enquire about upcoming event decoration rentals in Pune."
                            )
                        },
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(featuredProducts, key = { it.id }) { product ->
                            FeaturedProductCard(
                                product = product,
                                onClick = { onOpenProduct(product) }
                            )
                        }
                    }
                }
            }
        }

        // 4. Featured Setups
        item {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                SectionHeader(
                    eyebrow = "Signature Direction",
                    title = "Featured Setups",
                    subtitle = "Complete event installations and concept designs.",
                    actionLabel = "All Setups",
                    onAction = onExploreSetups,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
                if (featuredSetups.isEmpty()) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .clickable { onOpenCustomBuilder() },
                        color = ObsidianCharcoal,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, HairlineGold)
                    ) {
                        Column {
                            StudioAsyncImage(
                                model = R.drawable.img_setup_showcase,
                                contentDescription = "AUREON EVENTS custom styling direction",
                                fallbackRes = R.drawable.img_setup_showcase,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9f)
                            )
                            Column(modifier = Modifier.padding(18.dp)) {
                                StatusPill(text = "Bespoke Styling")
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    "Request a Custom Setup",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = WarmIvory
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    "No setups published yet. Share your event date, theme, budget, and inspiration photos to receive a tailored concept quotation.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = NeutralGrey
                                )
                                Spacer(Modifier.height(14.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("Open Custom Builder", style = MaterialTheme.typography.labelLarge, color = ChampagneGoldLight)
                                    Spacer(Modifier.width(6.dp))
                                    Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = null, tint = ChampagneGoldLight, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        featuredSetups.forEach { setup ->
                            FeaturedSetupCard(setup = setup, onClick = { onOpenSetup(setup) })
                        }
                    }
                }
            }
        }

        // 5. How It Works (5 Exact Steps)
        item {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SectionHeader(eyebrow = "Effortless Process", title = "How It Works")
                val steps = listOf(
                    "01" to "Explore products or setups.",
                    "02" to "Select rental or purchase.",
                    "03" to "Choose event date and requirements.",
                    "04" to "Submit enquiry.",
                    "05" to "Receive confirmation and quotation from AUREON EVENTS."
                )
                Surface(
                    color = ObsidianCharcoal,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, HairlineBorder)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        steps.forEachIndexed { idx, (num, text) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = num,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ChampagneGold,
                                    modifier = Modifier.width(34.dp)
                                )
                                Text(
                                    text = text,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = WarmIvory
                                )
                            }
                            if (idx < steps.lastIndex) {
                                HorizontalDivider(color = HairlineBorder)
                            }
                        }
                    }
                }
            }
        }

        // 6. Why Choose AUREON EVENTS
        item {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SectionHeader(eyebrow = "Studio Standards", title = "Why Choose AUREON EVENTS")
                val pillars = listOf(
                    "Thoughtful planning" to "Every element is curated to fit your venue, theme, and timeline.",
                    "Professional execution" to "Punctual delivery, disciplined installation, and clean teardown.",
                    "Transparent communication" to "Deposits, logistics, and rental pricing itemized clearly.",
                    "Attention to detail" to "Consistent finishes, balanced lighting, and inspected stock.",
                    "Customised solutions" to "Mix individual rentals with bespoke styling to match your budget."
                )
                pillars.forEach { (title, desc) ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = ObsidianElevated,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(0.75.dp, HairlineBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                Icons.Outlined.CheckCircle,
                                contentDescription = null,
                                tint = ChampagneGold,
                                modifier = Modifier.size(20.dp).padding(top = 2.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(title, style = MaterialTheme.typography.titleMedium, color = WarmIvory)
                                Spacer(Modifier.height(2.dp))
                                Text(desc, style = MaterialTheme.typography.bodyMedium, color = NeutralGrey)
                            }
                        }
                    }
                }
            }
        }

        // 7. Contact & Instagram Section
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                color = ObsidianCharcoal,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, HairlineGold)
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AureonBrandMark(size = 42.dp)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(settings.businessName, style = MaterialTheme.typography.titleLarge, color = WarmIvory)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(settings.location, style = MaterialTheme.typography.bodySmall, color = NeutralGrey)
                            }
                        }
                    }
                    HorizontalDivider(color = HairlineBorder)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        GoldPrimaryButton(
                            text = "WhatsApp",
                            icon = Icons.Outlined.Chat,
                            onClick = {
                                openWhatsApp(
                                    context,
                                    settings.whatsapp,
                                    "Hello AUREON EVENTS, I'm reaching out from your app regarding event decoration services in Pune."
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )
                        GoldOutlinedButton(
                            text = "Call Studio",
                            icon = Icons.Outlined.Phone,
                            onClick = { openPhoneDialer(context, settings.phone) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.dp, HairlineBorder, RoundedCornerShape(10.dp))
                            .clickable { openInstagram(context, settings.instagram) }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.CameraAlt, contentDescription = "Instagram", tint = ChampagneGold, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text("Follow on Instagram", style = MaterialTheme.typography.bodySmall, color = NeutralGrey)
                                Text(settings.instagram, style = MaterialTheme.typography.titleSmall, color = WarmIvory)
                            }
                        }
                        Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(18.dp))
                    }
                    Text(
                        text = "Direct line: ${settings.phone}",
                        style = MaterialTheme.typography.labelSmall,
                        color = NeutralGrey
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryShortcutCard(category: Category, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .width(138.dp)
            .clickable(onClick = onClick),
        color = ObsidianCharcoal,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    categoryIconFor(category.iconKey),
                    contentDescription = category.name,
                    tint = ChampagneGoldLight,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = category.name,
                style = MaterialTheme.typography.titleSmall,
                color = WarmIvory,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun FeaturedProductCard(product: Product, onClick: () -> Unit) {
    val rentalText = formatProductRentalDisplay(product)
    val saleText = formatProductSaleDisplay(product)
    val avail = product.availableQuantity
    Surface(
        modifier = Modifier
            .width(220.dp)
            .clickable(onClick = onClick),
        color = ObsidianCharcoal,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
            ) {
                StudioAsyncImage(
                    model = product.mainImageUrl.ifBlank { R.drawable.img_catalogue_editorial },
                    contentDescription = product.name,
                    fallbackRes = R.drawable.img_catalogue_editorial,
                    modifier = Modifier.fillMaxSize()
                )
                if (product.demoData) {
                    StatusPill(
                        text = "DEMO",
                        containerColor = StatusWarningBg,
                        contentColor = StatusWarning,
                        borderColor = StatusWarning.copy(alpha = 0.5f),
                        modifier = Modifier.align(Alignment.TopStart).padding(8.dp)
                    )
                }
            }
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    product.categoryName.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = ChampagneGold
                )
                Text(
                    product.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = WarmIvory,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (rentalText != null) {
                    Text(rentalText, style = MaterialTheme.typography.bodyMedium, color = ChampagneGoldLight, fontWeight = FontWeight.SemiBold)
                } else if (saleText != null) {
                    Text(saleText, style = MaterialTheme.typography.bodyMedium, color = ChampagneGoldLight, fontWeight = FontWeight.SemiBold)
                } else {
                    Text("Price on enquiry", style = MaterialTheme.typography.bodySmall, color = NeutralGrey)
                }
                StatusPill(
                    text = if (avail > 0) "$avail available (subject to confirm)" else "On request",
                    containerColor = if (avail > 0) StatusPositiveBg else ObsidianElevated,
                    contentColor = if (avail > 0) StatusPositive else NeutralGrey,
                    borderColor = HairlineBorder
                )
            }
        }
    }
}

@Composable
private fun FeaturedSetupCard(setup: DecorationSetup, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        color = ObsidianCharcoal,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
            ) {
                StudioAsyncImage(
                    model = setup.mainImageUrl.ifBlank { R.drawable.img_setup_showcase },
                    contentDescription = setup.name,
                    fallbackRes = R.drawable.img_setup_showcase,
                    modifier = Modifier.fillMaxSize()
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StatusPill(text = setup.labelTypeEnum.label)
                    if (setup.demoData) {
                        StatusPill(
                            text = "DEMO",
                            containerColor = StatusWarningBg,
                            contentColor = StatusWarning,
                            borderColor = StatusWarning.copy(alpha = 0.5f)
                        )
                    }
                }
            }
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(setup.eventCategory.uppercase(), style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                Text(setup.name, style = MaterialTheme.typography.headlineMedium, color = WarmIvory)
                if (setup.startingPrice != null) {
                    Text(
                        "Starting from ${BusinessLogic.formatInr(setup.startingPrice)}",
                        style = MaterialTheme.typography.titleSmall,
                        color = ChampagneGoldLight
                    )
                }
            }
        }
    }
}

fun categoryIconFor(key: String): ImageVector = when (key.lowercase()) {
    "arch" -> Icons.Outlined.Architecture
    "cake" -> Icons.Outlined.Cake
    "stage" -> Icons.Outlined.TheaterComedy
    "light" -> Icons.Outlined.Lightbulb
    "props" -> Icons.Outlined.ViewInAr
    "chair" -> Icons.Outlined.Chair
    "fx" -> Icons.Outlined.AutoAwesome
    "setup" -> Icons.Outlined.Diamond
    else -> Icons.Outlined.AutoAwesome
}
