package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class ListingMode(val label: String) {
    RENT("For Rent"),
    SALE("For Sale"),
    BOTH("Rent & Buy");

    companion object {
        fun fromRaw(raw: String?): ListingMode =
            entries.firstOrNull { it.name == raw } ?: RENT
    }
}

enum class PricingMethod(val label: String) {
    PER_DAY("Per Day"),
    PER_EVENT("Per Event");

    companion object {
        fun fromRaw(raw: String?): PricingMethod =
            entries.firstOrNull { it.name == raw } ?: PER_DAY
    }
}

enum class SupplyType(val label: String, val badgeShort: String) {
    OWNED_EQUIPMENT("Owned Equipment", "Owned"),
    PARTNER_SUPPLIED("Partner Supplied", "Partner"),
    SERVICE_WITH_OPERATOR("Service With Operator", "Operator Incl."),
    AVAILABLE_ON_REQUEST("Available On Request", "On Request");

    companion object {
        fun fromRaw(raw: String?): SupplyType =
            entries.firstOrNull { it.name == raw } ?: OWNED_EQUIPMENT
    }
}

enum class ProductCondition(val label: String) {
    EXCELLENT("Excellent"),
    GOOD("Good"),
    FAIR("Fair"),
    UNDER_REPAIR("Under Repair");

    companion object {
        fun fromRaw(raw: String?): ProductCondition =
            entries.firstOrNull { it.name == raw } ?: EXCELLENT
    }
}

enum class SetupLabelType(val label: String) {
    ACTUAL_PROJECT("Actual AUREON Project"),
    CONCEPT_DESIGN("Concept Design"),
    CUSTOM_PACKAGE("Custom Package");

    companion object {
        fun fromRaw(raw: String?): SetupLabelType =
            entries.firstOrNull { it.name == raw } ?: CONCEPT_DESIGN
    }
}

enum class EnquiryType(val label: String) {
    RENTAL("Rental"),
    PURCHASE("Purchase"),
    SETUP("Decoration Setup"),
    CUSTOM_SETUP("Custom Setup");

    companion object {
        fun fromRaw(raw: String?): EnquiryType =
            entries.firstOrNull { it.name == raw } ?: RENTAL
    }
}

enum class EnquiryStatus(val label: String, val description: String) {
    NEW_ENQUIRY("New Enquiry", "Received and waiting for studio review"),
    UNDER_REVIEW("Under Review", "Checking stock dates and setup logistics"),
    QUOTATION_SENT("Quotation Sent", "Formal quotation ready for your review"),
    AWAITING_ADVANCE("Awaiting Advance", "Pending advance confirmation"),
    CONFIRMED("Confirmed", "Dates and inventory reserved by AUREON EVENTS"),
    IN_PROGRESS("In Progress", "Event execution or rental underway"),
    COMPLETED("Completed", "Successfully completed and returned"),
    CANCELLED("Cancelled", "Enquiry or booking cancelled");

    companion object {
        fun fromRaw(raw: String?): EnquiryStatus =
            entries.firstOrNull { it.name == raw } ?: NEW_ENQUIRY
    }
}

enum class DeliveryPreference(val label: String) {
    DELIVERY("Venue Delivery"),
    PICKUP("Studio Pickup"),
    SETUP_ON_SITE("Full On-Site Setup");

    companion object {
        fun fromRaw(raw: String?): DeliveryPreference =
            entries.firstOrNull { it.name == raw } ?: DELIVERY
    }
}

enum class BookingStatus(val label: String) {
    CONFIRMED("Confirmed"),
    IN_PROGRESS("In Progress"),
    RETURN_PENDING("Return Pending"),
    RETURNED_VERIFIED("Returned & Checked"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled");

    companion object {
        fun fromRaw(raw: String?): BookingStatus =
            entries.firstOrNull { it.name == raw } ?: CONFIRMED
    }
}

enum class QuotationStatus(val label: String) {
    DRAFT("Draft"),
    APPROVED("Approved"),
    SENT("Sent"),
    ACCEPTED("Accepted"),
    EXPIRED("Expired");

    companion object {
        fun fromRaw(raw: String?): QuotationStatus =
            entries.firstOrNull { it.name == raw } ?: DRAFT
    }
}

enum class InventoryTxType(val label: String) {
    STOCK_ADD("Stock Added"),
    STOCK_ADJUST("Stock Adjusted"),
    RESERVED("Reserved for Booking"),
    RELEASED("Released from Booking"),
    MAINTENANCE_IN("Sent to Maintenance"),
    MAINTENANCE_OUT("Returned from Maintenance"),
    DAMAGED("Marked Damaged"),
    RETURNED_CHECKED("Returned & Verified");

    companion object {
        fun fromRaw(raw: String?): InventoryTxType =
            entries.firstOrNull { it.name == raw } ?: STOCK_ADJUST
    }
}

@Keep
@IgnoreExtraProperties
data class BusinessSettings(
    @DocumentId val id: String = "studio",
    val businessName: String = "AUREON EVENTS",
    val tagline: String = "Explore premium event essentials and thoughtfully designed setups.",
    val location: String = "Pune, Maharashtra, India",
    val phone: String = "92253 30615",
    val whatsapp: String = "919225330615",
    val instagram: String = "@_AUREON_EVENTS_77",
    val deliveryChargeFlat: Double = 0.0,
    val rentalPolicies: String = "All enquiries require studio confirmation before stock is reserved. Security deposit is refundable after return and condition check.",
    val securityDepositRules: String = "Security deposits are billed separately from rental charges and refunded within 48 hours after safe return verification.",
    val taxPercent: Double = 0.0,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val phone: String = "",
    val whatsapp: String = "",
    val savedProductIds: List<String> = emptyList(),
    val savedSetupIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Category(
    @DocumentId val id: String = "",
    val name: String = "",
    val slug: String = "",
    val description: String = "",
    val iconKey: String = "sparkles",
    val sortOrder: Long = 0L,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Product(
    @DocumentId val id: String = "",
    val sku: String = "",
    val name: String = "",
    val categoryId: String = "",
    val categoryName: String = "",
    val description: String = "",
    val mainImageUrl: String = "",
    val galleryUrls: List<String> = emptyList(),
    val dimensions: String = "",
    val material: String = "",
    val colour: String = "",
    val listingMode: String = ListingMode.RENT.name,
    val pricingMethod: String = PricingMethod.PER_DAY.name,
    val supplyType: String = SupplyType.OWNED_EQUIPMENT.name,
    val rentalPricePerDay: Double? = null,
    val rentalPricePerEvent: Double? = null,
    val purchasePrice: Double? = null,
    val securityDeposit: Double? = null,
    val minRentalDays: Long = 1L,
    val rentalTerms: String = "",
    val deliveryInfo: String = "",
    val condition: String = ProductCondition.EXCELLENT.name,
    val totalOwned: Long = 0L,
    val reservedCount: Long = 0L,
    val maintenanceCount: Long = 0L,
    val damagedCount: Long = 0L,
    val fireSafetyRequired: Boolean = false,
    val operatorRequired: Boolean = false,
    val safetyNotes: String = "",
    val transportRequirements: String = "",
    val stageHeight: String = "",
    val sizeOptions: String = "",
    val setupRequirements: String = "",
    val wattage: String = "",
    val lightingSpecs: String = "",
    val powerRequirements: String = "",
    val installationRequirements: String = "",
    val assemblyRequirements: String = "",
    val compatibleDecorOptions: String = "",
    val individualPieceDetails: String = "",
    val individualPieceRentalEnabled: Boolean = false,
    val individualPieceRentalPrice: Double? = null,
    val finish: String = "",
    val featured: Boolean = false,
    val active: Boolean = false,
    val demoData: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val listingModeEnum: ListingMode get() = ListingMode.fromRaw(listingMode)
    val pricingMethodEnum: PricingMethod get() = PricingMethod.fromRaw(pricingMethod)
    val supplyTypeEnum: SupplyType get() = SupplyType.fromRaw(supplyType)
    val conditionEnum: ProductCondition get() = ProductCondition.fromRaw(condition)
    val availableQuantity: Long
        get() = (totalOwned - reservedCount - maintenanceCount - damagedCount).coerceAtLeast(0L)
    val allPhotoUrls: List<String>
        get() = (listOf(mainImageUrl) + galleryUrls).map { it.trim() }.filter { it.isNotBlank() }.distinct()
    val hasListingPhoto: Boolean
        get() = allPhotoUrls.isNotEmpty()
    val hasRentalPrice: Boolean
        get() = (rentalPricePerDay ?: 0.0) > 0.0 || (rentalPricePerEvent ?: 0.0) > 0.0
    val hasSalePrice: Boolean
        get() = (purchasePrice ?: 0.0) > 0.0
    val hasRequiredPrice: Boolean
        get() = when (listingModeEnum) {
            ListingMode.RENT -> hasRentalPrice
            ListingMode.SALE -> hasSalePrice
            ListingMode.BOTH -> hasRentalPrice || hasSalePrice
        }
    val readyForCustomerListing: Boolean
        get() = active && hasListingPhoto && hasRequiredPrice
    val missingPublishRequirements: List<String>
        get() = buildList {
            if (!hasListingPhoto) add("Photo")
            if (!hasRequiredPrice) {
                add(if (listingModeEnum == ListingMode.SALE) "Sale price" else "Rental price")
            }
            if (totalOwned <= 0L) add("Quantity")
        }
}

@Keep
@IgnoreExtraProperties
data class DecorationSetup(
    @DocumentId val id: String = "",
    val name: String = "",
    val eventCategory: String = "",
    val labelType: String = SetupLabelType.CONCEPT_DESIGN.name,
    val description: String = "",
    val mainImageUrl: String = "",
    val galleryUrls: List<String> = emptyList(),
    val theme: String = "",
    val colourCombination: String = "",
    val suitableEventType: String = "",
    val spaceRequirements: String = "",
    val setupTimeEstimate: String = "",
    val startingPrice: Double? = null,
    val customisationOptions: String = "",
    val optionalAddOns: List<String> = emptyList(),
    val available: Boolean = true,
    val featured: Boolean = false,
    val active: Boolean = true,
    val demoData: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val labelTypeEnum: SetupLabelType get() = SetupLabelType.fromRaw(labelType)
}

@Keep
@IgnoreExtraProperties
data class SetupMaterial(
    @DocumentId val id: String = "",
    val setupId: String = "",
    val productId: String = "",
    val productName: String = "",
    val quantityRequired: Long = 1L,
    val optionalItem: Boolean = false,
    val notes: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Enquiry(
    @DocumentId val id: String = "",
    val referenceNo: String = "",
    val userId: String = "",
    val enquiryType: String = EnquiryType.RENTAL.name,
    val status: String = EnquiryStatus.NEW_ENQUIRY.name,
    val customerName: String = "",
    val phone: String = "",
    val whatsapp: String = "",
    val eventDate: String = "",
    val rentalStartDate: String = "",
    val rentalReturnDate: String = "",
    val eventLocation: String = "",
    val deliveryPreference: String = DeliveryPreference.DELIVERY.name,
    val itemTitle: String = "",
    val itemId: String = "",
    val quantity: Long = 1L,
    val budget: Double? = null,
    val customEventCategory: String = "",
    val selectedItemsSummary: String = "",
    val inspirationImageNotes: String = "",
    val instructions: String = "",
    val estimatedRentalAmount: Double? = null,
    val estimatedSecurityDeposit: Double? = null,
    val estimatedDeliveryCharge: Double? = null,
    val estimatedTotal: Double? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val enquiryTypeEnum: EnquiryType get() = EnquiryType.fromRaw(enquiryType)
    val statusEnum: EnquiryStatus get() = EnquiryStatus.fromRaw(status)
    val deliveryPreferenceEnum: DeliveryPreference get() = DeliveryPreference.fromRaw(deliveryPreference)
}

@Keep
@IgnoreExtraProperties
data class AdminNote(
    @DocumentId val id: String = "",
    val noteText: String = "",
    val authorUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Booking(
    @DocumentId val id: String = "",
    val referenceNo: String = "",
    val enquiryId: String = "",
    val userId: String = "",
    val customerName: String = "",
    val phone: String = "",
    val eventDate: String = "",
    val rentalStartDate: String = "",
    val rentalReturnDate: String = "",
    val eventLocation: String = "",
    val itemId: String = "",
    val itemName: String = "",
    val itemType: String = "PRODUCT",
    val quantity: Long = 1L,
    val status: String = BookingStatus.CONFIRMED.name,
    val rentalAmount: Double = 0.0,
    val securityDeposit: Double = 0.0,
    val deliveryCharge: Double = 0.0,
    val otherCharges: Double = 0.0,
    val totalAmount: Double = 0.0,
    val advancePaid: Double = 0.0,
    val balanceDue: Double = 0.0,
    val returnConditionNotes: String = "",
    val inventoryReleased: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val statusEnum: BookingStatus get() = BookingStatus.fromRaw(status)
}

@Keep
@IgnoreExtraProperties
data class Quotation(
    @DocumentId val id: String = "",
    val quotationNo: String = "",
    val enquiryId: String = "",
    val userId: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val eventDate: String = "",
    val eventLocation: String = "",
    val lineItemsSummary: String = "",
    val subtotalAmount: Double = 0.0,
    val securityDeposit: Double = 0.0,
    val transportSetupCharges: Double = 0.0,
    val taxPercent: Double = 0.0,
    val taxAmount: Double = 0.0,
    val finalAmount: Double = 0.0,
    val advanceAmount: Double = 0.0,
    val balanceAmount: Double = 0.0,
    val validityDate: String = "",
    val termsAndConditions: String = "",
    val status: String = QuotationStatus.DRAFT.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val statusEnum: QuotationStatus get() = QuotationStatus.fromRaw(status)
}

@Keep
@IgnoreExtraProperties
data class InventoryTransaction(
    @DocumentId val id: String = "",
    val productId: String = "",
    val productName: String = "",
    val txType: String = InventoryTxType.STOCK_ADJUST.name,
    val quantityDelta: Long = 0L,
    val referenceNo: String = "",
    val reason: String = "",
    val actorUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
) {
    val txTypeEnum: InventoryTxType get() = InventoryTxType.fromRaw(txType)
}
