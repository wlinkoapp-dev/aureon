package com.example.data.domain

import com.example.data.model.Booking
import com.example.data.model.BookingStatus
import com.example.data.model.Category
import com.example.data.model.DecorationSetup
import com.example.data.model.DeliveryPreference
import com.example.data.model.ListingMode
import com.example.data.model.PricingMethod
import com.example.data.model.Product
import com.example.data.model.ProductCondition
import com.example.data.model.SetupLabelType
import com.example.data.model.SetupMaterial
import com.example.data.model.SupplyType
import java.net.URLEncoder
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

data class CostBreakdown(
    val rentalOrPurchaseAmount: Double?,
    val rentalDays: Int,
    val pricingMethodLabel: String,
    val securityDeposit: Double,
    val deliveryCharge: Double,
    val estimatedTotal: Double?,
)

data class MaterialAvailabilityResult(
    val material: SetupMaterial,
    val availableForDates: Long,
    val isSufficient: Boolean,
)

object BusinessLogic {
    const val ADMIN_EMAIL = "aureonevntspune77@gmail.com"
    const val DEFAULT_PHONE = "92253 30615"
    const val DEFAULT_WHATSAPP = "919225330615"
    const val DEFAULT_INSTAGRAM = "@_AUREON_EVENTS_77"
    const val DEFAULT_LOCATION = "Pune, Maharashtra, India"

    private val isoDateFormat: SimpleDateFormat
        get() = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }

    val setupEventCategories = listOf(
        "Birthday Celebrations",
        "Welcome Baby",
        "Anniversary",
        "Engagement",
        "Wedding",
        "Stage Decoration",
        "Private Celebrations",
        "Custom Event Styling"
    )

    val specialEffectServices = listOf(
        "Cold Spark",
        "CO2 Jet",
        "Low Fog",
        "Fog/Haze",
        "Confetti",
        "Bubble Effects",
        "Fire Show"
    )

    /**
     * Formula:
     * Available = Total Owned - Confirmed Reserved - Maintenance - Damaged
     */
    fun calculateAvailableQuantity(
        totalOwned: Long,
        reserved: Long,
        maintenance: Long,
        damaged: Long,
    ): Long = (totalOwned - reserved - maintenance - damaged).coerceAtLeast(0L)

    fun parseIsoDate(dateStr: String): Date? {
        if (dateStr.isBlank()) return null
        return try {
            isoDateFormat.parse(dateStr.trim())
        } catch (_: Exception) {
            null
        }
    }

    fun formatIsoDate(millis: Long): String = isoDateFormat.format(Date(millis))

    fun todayIso(): String = isoDateFormat.format(Date())

    fun calculateRentalDays(startDateIso: String, returnDateIso: String, minRentalDays: Int = 1): Int {
        val start = parseIsoDate(startDateIso) ?: return minRentalDays.coerceAtLeast(1)
        val end = parseIsoDate(returnDateIso) ?: return minRentalDays.coerceAtLeast(1)
        val diffMs = end.time - start.time
        val diffDays = TimeUnit.MILLISECONDS.toDays(diffMs).toInt()
        // Inclusive count if same day -> 1 day; 15th to 17th -> 2 days as prompt example
        val computed = if (diffDays <= 0) 1 else diffDays
        return maxOf(computed, minRentalDays.coerceAtLeast(1))
    }

    /**
     * Returns true if [startA..endA] overlaps with [startB..endB] inclusively.
     */
    fun hasDateOverlap(startA: String, endA: String, startB: String, endB: String): Boolean {
        val sA = parseIsoDate(startA)?.time ?: return false
        val eA = parseIsoDate(endA)?.time ?: sA
        val sB = parseIsoDate(startB)?.time ?: return false
        val eB = parseIsoDate(endB)?.time ?: sB
        val rangeAStart = minOf(sA, eA)
        val rangeAEnd = maxOf(sA, eA)
        val rangeBStart = minOf(sB, eB)
        val rangeBEnd = maxOf(sB, eB)
        return rangeAStart <= rangeBEnd && rangeBStart <= rangeAEnd
    }

    /**
     * Computes stock available for a specific date window using confirmed/in-progress/return-pending bookings.
     * Pending enquiries do NOT reduce available stock.
     * Cancelled / completed / returned-verified bookings release inventory.
     */
    fun computeAvailableForDates(
        product: Product,
        allBookings: List<Booking>,
        requestStart: String,
        requestEnd: String,
    ): Long {
        if (requestStart.isBlank()) {
            return calculateAvailableQuantity(
                product.totalOwned,
                product.reservedCount,
                product.maintenanceCount,
                product.damagedCount
            )
        }
        val endToUse = requestEnd.ifBlank { requestStart }
        val activeStatuses = setOf(
            BookingStatus.CONFIRMED.name,
            BookingStatus.IN_PROGRESS.name,
            BookingStatus.RETURN_PENDING.name
        )
        val overlappingReserved = allBookings
            .filter { booking ->
                booking.itemId == product.id &&
                    !booking.inventoryReleased &&
                    booking.status in activeStatuses &&
                    hasDateOverlap(
                        requestStart,
                        endToUse,
                        booking.rentalStartDate.ifBlank { booking.eventDate },
                        booking.rentalReturnDate.ifBlank { booking.eventDate }
                    )
            }
            .sumOf { it.quantity }

        return calculateAvailableQuantity(
            totalOwned = product.totalOwned,
            reserved = overlappingReserved,
            maintenance = product.maintenanceCount,
            damaged = product.damagedCount
        )
    }

    fun calculateEnquiryEstimate(
        product: Product,
        isPurchase: Boolean,
        quantity: Int,
        startDateIso: String,
        returnDateIso: String,
        deliveryPreference: DeliveryPreference,
        defaultDeliveryCharge: Double,
    ): CostBreakdown {
        val qty = quantity.coerceAtLeast(1)
        val delivery = if (deliveryPreference == DeliveryPreference.PICKUP) 0.0 else defaultDeliveryCharge
        if (isPurchase) {
            val unitPrice = product.purchasePrice
            val subtotal = unitPrice?.let { it * qty }
            return CostBreakdown(
                rentalOrPurchaseAmount = subtotal,
                rentalDays = 1,
                pricingMethodLabel = "Purchase",
                securityDeposit = 0.0,
                deliveryCharge = delivery,
                estimatedTotal = subtotal?.let { it + delivery }
            )
        }

        val days = calculateRentalDays(startDateIso, returnDateIso, product.minRentalDays.toInt())
        val deposit = (product.securityDeposit ?: 0.0) * qty
        val subtotal = when (product.pricingMethodEnum) {
            PricingMethod.PER_DAY -> product.rentalPricePerDay?.let { it * days * qty }
            PricingMethod.PER_EVENT -> (product.rentalPricePerEvent ?: product.rentalPricePerDay)?.let { it * qty }
        }
        val methodLabel = when (product.pricingMethodEnum) {
            PricingMethod.PER_DAY -> "$days day${if (days > 1) "s" else ""}"
            PricingMethod.PER_EVENT -> "Per Event"
        }
        return CostBreakdown(
            rentalOrPurchaseAmount = subtotal,
            rentalDays = days,
            pricingMethodLabel = methodLabel,
            securityDeposit = deposit,
            deliveryCharge = delivery,
            estimatedTotal = subtotal?.let { it + deposit + delivery }
        )
    }

    fun checkSetupMaterialAvailability(
        materials: List<SetupMaterial>,
        products: List<Product>,
        bookings: List<Booking>,
        requestStart: String,
        requestEnd: String,
    ): List<MaterialAvailabilityResult> {
        val productMap = products.associateBy { it.id }
        return materials.map { mat ->
            val product = productMap[mat.productId]
            val avail = if (product != null) {
                computeAvailableForDates(product, bookings, requestStart, requestEnd)
            } else {
                0L
            }
            MaterialAvailabilityResult(
                material = mat,
                availableForDates = avail,
                isSufficient = avail >= mat.quantityRequired
            )
        }
    }

    fun formatInr(amount: Double): String {
        val formatter = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
        formatter.maximumFractionDigits = if (amount % 1.0 == 0.0) 0 else 2
        return formatter.format(amount)
    }

    fun generateRef(prefix: String): String {
        val stamp = SimpleDateFormat("yyMMdd", Locale.US).format(Date())
        val rand = ((System.currentTimeMillis() / 17L) % 9000L + 1000L).toString()
        return "$prefix-$stamp-$rand"
    }

    fun buildEnquiryWhatsAppMessage(
        customerName: String,
        itemTitle: String,
        quantity: Long,
        eventDate: String,
        location: String,
        referenceNo: String,
    ): String = buildString {
        appendLine("Hello AUREON EVENTS,")
        appendLine()
        appendLine("I would like to enquire about:")
        appendLine("• Item / Setup: $itemTitle")
        appendLine("• Quantity: $quantity")
        if (eventDate.isNotBlank()) appendLine("• Event Date: $eventDate")
        if (location.isNotBlank()) appendLine("• Location: $location")
        if (customerName.isNotBlank()) appendLine("• Name: $customerName")
        if (referenceNo.isNotBlank()) appendLine("• Ref: $referenceNo")
        appendLine()
        append("Please share availability and quotation. Thank you!")
    }

    fun buildWhatsAppUrl(phoneRaw: String, message: String): String {
        val digits = phoneRaw.filter { it.isDigit() }
        val formattedPhone = when {
            digits.length == 10 -> "91$digits"
            digits.isNotBlank() -> digits
            else -> DEFAULT_WHATSAPP
        }
        val encoded = URLEncoder.encode(message, "UTF-8")
        return "https://wa.me/$formattedPhone?text=$encoded"
    }

    /**
     * Initial empty category structure (zero fabricated products, prices, reviews, or completed events).
     */
    fun defaultCategories(): List<Category> = listOf(
        Category(id = "backdrops", name = "Backdrops", slug = "backdrops", description = "Arches, panel systems & drapery frames", iconKey = "arch", sortOrder = 1, active = true),
        Category(id = "birthday_decoration", name = "Birthday Decoration", slug = "birthday-decoration", description = "Bespoke birthday styling essentials", iconKey = "cake", sortOrder = 2, active = true),
        Category(id = "stage_decoration", name = "Stage Decoration", slug = "stage-decoration", description = "Grand stages & focal backdrops", iconKey = "stage", sortOrder = 3, active = true),
        Category(id = "lighting", name = "Lighting", slug = "lighting", description = "Warm uplights, chandeliers & ambient accents", iconKey = "light", sortOrder = 4, active = true),
        Category(id = "props", name = "Props", slug = "props", description = "Plinths, signage frames & curated decor props", iconKey = "props", sortOrder = 5, active = true),
        Category(id = "furniture", name = "Furniture", slug = "furniture", description = "Lounges, accent tables & event seating", iconKey = "chair", sortOrder = 6, active = true),
        Category(id = "event_accessories", name = "Event Accessories", slug = "event-accessories", description = "Drapery, tableware & finishing accents", iconKey = "accessories", sortOrder = 7, active = true),
        Category(id = "special_effects", name = "Special Effects", slug = "special-effects", description = "Cold sparks, fog, CO2 & operator-led FX", iconKey = "fx", sortOrder = 8, active = true),
        Category(id = "complete_setups", name = "Complete Setups", slug = "complete-setups", description = "Curated end-to-end event installations", iconKey = "setup", sortOrder = 9, active = true),
    )

    /**
     * The 5 real initial rental inventory categories provided by the AUREON EVENTS owner.
     */
    fun initialRealCategories(): List<Category> = listOf(
        Category(
            id = "special_effects_equipment",
            name = "Special Effects Equipment",
            slug = "special-effects-equipment",
            description = "Operator-led special effects equipment for grand entries and celebrations",
            iconKey = "fx",
            sortOrder = 1,
            active = true
        ),
        Category(
            id = "stage_and_lighting",
            name = "Stage and Lighting",
            slug = "stage-and-lighting",
            description = "Modular stage platforms and event lighting units",
            iconKey = "light",
            sortOrder = 2,
            active = true
        ),
        Category(
            id = "neon_sign_boards",
            name = "Neon Sign Boards",
            slug = "neon-sign-boards",
            description = "Illuminated neon signage boards for backdrops and photo zones",
            iconKey = "sparkles",
            sortOrder = 3,
            active = true
        ),
        Category(
            id = "decoration_structures_and_frames",
            name = "Decoration Structures and Frames",
            slug = "decoration-structures-and-frames",
            description = "Individual metallic backdrop frames, arches, rings, hearts, and stands",
            iconKey = "arch",
            sortOrder = 4,
            active = true
        ),
        Category(
            id = "cake_and_display_furniture",
            name = "Cake and Display Furniture",
            slug = "cake-and-display-furniture",
            description = "Cake tables and display furniture sets for celebration setups",
            iconKey = "chair",
            sortOrder = 5,
            active = true
        ),
    )

    /**
     * The 17 real initial rental inventory items provided by the business owner.
     * Rules strictly enforced:
     * - Separate individual entry for every frame/size/product.
     * - No fabricated dimensions, prices, quantities, or photos (blank/null/0 until admin updates).
     * - Only facts literally stated in the item names are pre-populated (e.g., 50W, 100W, frame sizes).
     * - Sale disabled by default (listingMode = RENT).
     * - Hidden from customers until admin uploads photos, enters rental prices, and activates listing (active = false).
     */
    fun initialRealInventoryProducts(): List<Product> = listOf(
        // CATEGORY 1: SPECIAL EFFECTS EQUIPMENT
        Product(
            id = "aur_sfx_001",
            sku = "AUR-SFX-001",
            name = "Cold Fire Machine",
            categoryId = "special_effects_equipment",
            categoryName = "Special Effects Equipment",
            listingMode = ListingMode.RENT.name,
            pricingMethod = PricingMethod.PER_EVENT.name,
            supplyType = SupplyType.SERVICE_WITH_OPERATOR.name,
            fireSafetyRequired = true,
            operatorRequired = true,
            totalOwned = 0L,
            active = false,
            demoData = false
        ),
        Product(
            id = "aur_sfx_002",
            sku = "AUR-SFX-002",
            name = "Low Fog Machine",
            categoryId = "special_effects_equipment",
            categoryName = "Special Effects Equipment",
            listingMode = ListingMode.RENT.name,
            pricingMethod = PricingMethod.PER_EVENT.name,
            supplyType = SupplyType.SERVICE_WITH_OPERATOR.name,
            operatorRequired = true,
            totalOwned = 0L,
            active = false,
            demoData = false
        ),
        // CATEGORY 2: STAGE AND LIGHTING
        Product(
            id = "aur_stl_001",
            sku = "AUR-STL-001",
            name = "Stage",
            categoryId = "stage_and_lighting",
            categoryName = "Stage and Lighting",
            listingMode = ListingMode.RENT.name,
            pricingMethod = PricingMethod.PER_EVENT.name,
            supplyType = SupplyType.OWNED_EQUIPMENT.name,
            totalOwned = 0L,
            active = false,
            demoData = false
        ),
        Product(
            id = "aur_stl_002",
            sku = "AUR-STL-002",
            name = "LED Halogen Light – 50W",
            categoryId = "stage_and_lighting",
            categoryName = "Stage and Lighting",
            listingMode = ListingMode.RENT.name,
            pricingMethod = PricingMethod.PER_EVENT.name,
            supplyType = SupplyType.OWNED_EQUIPMENT.name,
            wattage = "50W",
            totalOwned = 0L,
            active = false,
            demoData = false
        ),
        Product(
            id = "aur_stl_003",
            sku = "AUR-STL-003",
            name = "LED Halogen Light – 100W",
            categoryId = "stage_and_lighting",
            categoryName = "Stage and Lighting",
            listingMode = ListingMode.RENT.name,
            pricingMethod = PricingMethod.PER_EVENT.name,
            supplyType = SupplyType.OWNED_EQUIPMENT.name,
            wattage = "100W",
            totalOwned = 0L,
            active = false,
            demoData = false
        ),
        // CATEGORY 3: NEON SIGN BOARDS
        Product(
            id = "aur_nen_001",
            sku = "AUR-NEN-001",
            name = "Happy Birthday Neon Board",
            categoryId = "neon_sign_boards",
            categoryName = "Neon Sign Boards",
            listingMode = ListingMode.RENT.name,
            pricingMethod = PricingMethod.PER_EVENT.name,
            supplyType = SupplyType.OWNED_EQUIPMENT.name,
            totalOwned = 0L,
            active = false,
            demoData = false
        ),
        Product(
            id = "aur_nen_002",
            sku = "AUR-NEN-002",
            name = "Happy Anniversary Neon Board",
            categoryId = "neon_sign_boards",
            categoryName = "Neon Sign Boards",
            listingMode = ListingMode.RENT.name,
            pricingMethod = PricingMethod.PER_EVENT.name,
            supplyType = SupplyType.OWNED_EQUIPMENT.name,
            totalOwned = 0L,
            active = false,
            demoData = false
        ),
        // CATEGORY 4: DECORATION STRUCTURES AND FRAMES
        Product(
            id = "aur_frm_001",
            sku = "AUR-FRM-001",
            name = "Ghangali Set",
            categoryId = "decoration_structures_and_frames",
            categoryName = "Decoration Structures and Frames",
            listingMode = ListingMode.RENT.name,
            pricingMethod = PricingMethod.PER_EVENT.name,
            supplyType = SupplyType.OWNED_EQUIPMENT.name,
            totalOwned = 0L,
            active = false,
            demoData = false
        ),
        Product(
            id = "aur_frm_002",
            sku = "AUR-FRM-002",
            name = "Foldable Extended Heavy Backdrop Frame",
            categoryId = "decoration_structures_and_frames",
            categoryName = "Decoration Structures and Frames",
            listingMode = ListingMode.RENT.name,
            pricingMethod = PricingMethod.PER_EVENT.name,
            supplyType = SupplyType.OWNED_EQUIPMENT.name,
            totalOwned = 0L,
            active = false,
            demoData = false
        ),
        Product(
            id = "aur_frm_003",
            sku = "AUR-FRM-003",
            name = "4 × 6 ft Metallic U Frame",
            categoryId = "decoration_structures_and_frames",
            categoryName = "Decoration Structures and Frames",
            dimensions = "4 × 6 ft",
            listingMode = ListingMode.RENT.name,
            pricingMethod = PricingMethod.PER_EVENT.name,
            supplyType = SupplyType.OWNED_EQUIPMENT.name,
            totalOwned = 0L,
            active = false,
            demoData = false
        ),
        Product(
            id = "aur_frm_004",
            sku = "AUR-FRM-004",
            name = "4 × 7 ft Metallic U Frame",
            categoryId = "decoration_structures_and_frames",
            categoryName = "Decoration Structures and Frames",
            dimensions = "4 × 7 ft",
            listingMode = ListingMode.RENT.name,
            pricingMethod = PricingMethod.PER_EVENT.name,
            supplyType = SupplyType.OWNED_EQUIPMENT.name,
            totalOwned = 0L,
            active = false,
            demoData = false
        ),
        Product(
            id = "aur_frm_005",
            sku = "AUR-FRM-005",
            name = "4 × 8 ft Metallic U Frame",
            categoryId = "decoration_structures_and_frames",
            categoryName = "Decoration Structures and Frames",
            dimensions = "4 × 8 ft",
            listingMode = ListingMode.RENT.name,
            pricingMethod = PricingMethod.PER_EVENT.name,
            supplyType = SupplyType.OWNED_EQUIPMENT.name,
            totalOwned = 0L,
            active = false,
            demoData = false
        ),
        Product(
            id = "aur_frm_006",
            sku = "AUR-FRM-006",
            name = "6 × 6 ft Metallic Ring Frame",
            categoryId = "decoration_structures_and_frames",
            categoryName = "Decoration Structures and Frames",
            dimensions = "6 × 6 ft",
            listingMode = ListingMode.RENT.name,
            pricingMethod = PricingMethod.PER_EVENT.name,
            supplyType = SupplyType.OWNED_EQUIPMENT.name,
            totalOwned = 0L,
            active = false,
            demoData = false
        ),
        Product(
            id = "aur_frm_007",
            sku = "AUR-FRM-007",
            name = "6 × 7 ft Metallic Heart Shape Frame",
            categoryId = "decoration_structures_and_frames",
            categoryName = "Decoration Structures and Frames",
            dimensions = "6 × 7 ft",
            listingMode = ListingMode.RENT.name,
            pricingMethod = PricingMethod.PER_EVENT.name,
            supplyType = SupplyType.OWNED_EQUIPMENT.name,
            totalOwned = 0L,
            active = false,
            demoData = false
        ),
        Product(
            id = "aur_frm_008",
            sku = "AUR-FRM-008",
            name = "6 × 7 ft Metallic Entry Arch Frame",
            categoryId = "decoration_structures_and_frames",
            categoryName = "Decoration Structures and Frames",
            dimensions = "6 × 7 ft",
            listingMode = ListingMode.RENT.name,
            pricingMethod = PricingMethod.PER_EVENT.name,
            supplyType = SupplyType.OWNED_EQUIPMENT.name,
            totalOwned = 0L,
            active = false,
            demoData = false
        ),
        Product(
            id = "aur_frm_009",
            sku = "AUR-FRM-009",
            name = "Balloon / Cutout Stands",
            categoryId = "decoration_structures_and_frames",
            categoryName = "Decoration Structures and Frames",
            listingMode = ListingMode.RENT.name,
            pricingMethod = PricingMethod.PER_EVENT.name,
            supplyType = SupplyType.OWNED_EQUIPMENT.name,
            totalOwned = 0L,
            active = false,
            demoData = false
        ),
        // CATEGORY 5: CAKE AND DISPLAY FURNITURE
        Product(
            id = "aur_fur_001",
            sku = "AUR-FUR-001",
            name = "Round Cake Table Set – 3 Piece",
            categoryId = "cake_and_display_furniture",
            categoryName = "Cake and Display Furniture",
            listingMode = ListingMode.RENT.name,
            pricingMethod = PricingMethod.PER_EVENT.name,
            supplyType = SupplyType.OWNED_EQUIPMENT.name,
            individualPieceRentalEnabled = false,
            totalOwned = 0L,
            active = false,
            demoData = false
        ),
    )

    /**
     * Clearly-labeled DEMO records created ONLY when admin explicitly triggers "Load Demo Data" for testing.
     * Never loaded automatically!
     */
    fun sampleDemoProducts(): List<Product> = listOf(
        Product(
            sku = "DEMO-BK-01",
            name = "[DEMO] Brushed Brass Arch Backdrop",
            categoryId = "backdrops",
            categoryName = "Backdrops",
            description = "Demo sample record for workflow testing only. Freestanding matte brass arch structure.",
            dimensions = "7 ft x 4.5 ft",
            material = "Powder-coated Steel (Demo)",
            colour = "Warm Gold",
            listingMode = ListingMode.RENT.name,
            pricingMethod = PricingMethod.PER_DAY.name,
            supplyType = SupplyType.OWNED_EQUIPMENT.name,
            rentalPricePerDay = 1500.0,
            securityDeposit = 1000.0,
            minRentalDays = 1,
            deliveryInfo = "Delivery or studio pickup (Demo)",
            condition = ProductCondition.EXCELLENT.name,
            totalOwned = 6,
            reservedCount = 0,
            maintenanceCount = 0,
            damagedCount = 0,
            featured = true,
            active = true,
            demoData = true
        ),
        Product(
            sku = "DEMO-PR-02",
            name = "[DEMO] Ivory Travertine Plinth Set",
            categoryId = "props",
            categoryName = "Props",
            description = "Demo sample record for testing rental & purchase pricing flows.",
            dimensions = "3 heights (24\", 30\", 36\")",
            material = "Composite Matte Stone (Demo)",
            colour = "Ivory",
            listingMode = ListingMode.BOTH.name,
            pricingMethod = PricingMethod.PER_EVENT.name,
            supplyType = SupplyType.OWNED_EQUIPMENT.name,
            rentalPricePerEvent = 1200.0,
            purchasePrice = 9500.0,
            securityDeposit = 800.0,
            minRentalDays = 1,
            condition = ProductCondition.EXCELLENT.name,
            totalOwned = 4,
            featured = true,
            active = true,
            demoData = true
        ),
        Product(
            sku = "DEMO-FX-03",
            name = "[DEMO] Cold Spark Effect (Operator Led)",
            categoryId = "special_effects",
            categoryName = "Special Effects",
            description = "Demo sample record demonstrating partner-supplied operator-led FX safety notice.",
            listingMode = ListingMode.RENT.name,
            pricingMethod = PricingMethod.PER_EVENT.name,
            supplyType = SupplyType.SERVICE_WITH_OPERATOR.name,
            rentalPricePerEvent = 4500.0,
            securityDeposit = 0.0,
            minRentalDays = 1,
            fireSafetyRequired = true,
            safetyNotes = "Demo notice: Requires trained operator, venue approval, permissions, and safety clearance.",
            condition = ProductCondition.EXCELLENT.name,
            totalOwned = 2,
            featured = false,
            active = true,
            demoData = true
        ),
    )

    fun sampleDemoSetup(): DecorationSetup = DecorationSetup(
        name = "[DEMO] Minimalist Ivory & Gold Arch Setup",
        eventCategory = "Engagement",
        labelType = SetupLabelType.CONCEPT_DESIGN.name,
        description = "Demo concept design created strictly for testing setup material breakdowns and enquiry quotations.",
        theme = "Architectural Minimalism",
        colourCombination = "Ivory, Brushed Gold & Charcoal",
        suitableEventType = "Engagement / Intimate Celebration",
        spaceRequirements = "12 ft x 8 ft stage footprint",
        setupTimeEstimate = "2.5 Hours",
        startingPrice = 18500.0,
        customisationOptions = "Floral tones, signage & plinth layout customizable (Demo)",
        optionalAddOns = listOf("Warm uplighting pair", "Custom monogram signage"),
        available = true,
        featured = true,
        active = true,
        demoData = true
    )
}
