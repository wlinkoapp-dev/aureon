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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.domain.BusinessLogic
import com.example.data.model.DecorationSetup
import com.example.ui.components.EditorialEmptyState
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.StudioAsyncImage
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldLight
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.HairlineGold
import com.example.ui.theme.NeutralGrey
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianCharcoal
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StatusWarningBg
import com.example.ui.theme.WarmIvory

@Composable
fun SetupsScreen(
    setups: List<DecorationSetup>,
    onOpenSetup: (DecorationSetup) -> Unit,
    onOpenCustomBuilder: () -> Unit,
) {
    var selectedEventCategory by remember { mutableStateOf<String?>(null) }

    val filtered = remember(setups, selectedEventCategory) {
        if (selectedEventCategory == null) setups
        else setups.filter { it.eventCategory.equals(selectedEventCategory, ignoreCase = true) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBlack),
        contentPadding = PaddingValues(top = 18.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            SectionHeader(
                eyebrow = "Complete Installations",
                title = "Explore Our Event Setups",
                subtitle = "Every listing clearly identifies whether it is an Actual Project, Concept Design, or Custom Package.",
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }

        // Custom Setup Builder CTA Banner
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                color = ObsidianCharcoal,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, HairlineGold)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatusPill(text = "Bespoke Service")
                    Text("Custom Setup Builder", style = MaterialTheme.typography.headlineMedium, color = WarmIvory)
                    Text(
                        "Pick products from our catalogue, enter quantities, share inspiration photos, budget & event date for a tailored studio quotation.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = NeutralGrey
                    )
                    GoldPrimaryButton(
                        text = "Build My Setup Enquiry",
                        icon = Icons.Outlined.AutoAwesome,
                        onClick = onOpenCustomBuilder,
                        testTag = "open_custom_builder_button",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Event Category Chips
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedEventCategory == null,
                        onClick = { selectedEventCategory = null },
                        label = { Text("All Events") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ChampagneGold,
                            selectedLabelColor = ObsidianBlack
                        )
                    )
                }
                items(BusinessLogic.setupEventCategories) { cat ->
                    FilterChip(
                        selected = selectedEventCategory == cat,
                        onClick = { selectedEventCategory = if (selectedEventCategory == cat) null else cat },
                        label = { Text(cat) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ChampagneGold,
                            selectedLabelColor = ObsidianBlack
                        )
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EditorialEmptyState(
                    title = if (setups.isEmpty()) "No Setups Published Yet" else "No Setups In This Category",
                    message = "AUREON EVENTS never displays invented past events. Create a custom enquiry below and our team will craft a concept for your date.",
                    actionLabel = "Start Custom Setup Enquiry",
                    onAction = onOpenCustomBuilder,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
        } else {
            items(filtered, key = { it.id }) { setup ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .clickable { onOpenSetup(setup) },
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
                                model = setup.mainImageUrl.ifBlank { R.drawable.img_setup_showcase },
                                contentDescription = setup.name,
                                fallbackRes = R.drawable.img_setup_showcase,
                                modifier = Modifier.fillMaxSize()
                            )
                            Row(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(12.dp),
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
                            if (setup.colourCombination.isNotBlank()) {
                                Text("Palette: ${setup.colourCombination}", style = MaterialTheme.typography.bodySmall, color = NeutralGrey)
                            }
                            Spacer(Modifier.height(4.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    setup.startingPrice?.let { "From ${BusinessLogic.formatInr(it)}" } ?: "Price on quotation",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ChampagneGoldLight
                                )
                                Text("View Setup →", style = MaterialTheme.typography.labelLarge, color = ChampagneGold)
                            }
                        }
                    }
                }
            }
        }
    }
}
