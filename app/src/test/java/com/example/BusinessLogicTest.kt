package com.example

import com.example.data.domain.BusinessLogic
import com.example.data.model.Booking
import com.example.data.model.BookingStatus
import com.example.data.model.DeliveryPreference
import com.example.data.model.ListingMode
import com.example.data.model.PricingMethod
import com.example.data.model.Product
import com.example.data.model.SetupMaterial
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BusinessLogicTest {

    @Test
    fun availabilityFormula_subtractsReservedMaintenanceAndDamaged() {
        val avail = BusinessLogic.calculateAvailableQuantity(
            totalOwned = 10,
            reserved = 4,
            maintenance = 2,
            damaged = 1
        )
        assertEquals(3L, avail)
    }

    @Test
    fun dateOverlap_preventsDoubleBookingOnlyForActiveOverlappingBookings() {
        val product = Product(
            id = "arch_1",
            name = "Brass Arch",
            totalOwned = 10,
            maintenanceCount = 0,
            damagedCount = 0
        )
        val bookings = listOf(
            Booking(
                id = "b1",
                itemId = "arch_1",
                quantity = 7,
                rentalStartDate = "2027-02-10",
                rentalReturnDate = "2027-02-12",
                status = BookingStatus.CONFIRMED.name,
                inventoryReleased = false
            ),
            Booking(
                id = "b2",
                itemId = "arch_1",
                quantity = 5,
                rentalStartDate = "2027-02-10",
                rentalReturnDate = "2027-02-12",
                status = BookingStatus.CANCELLED.name,
                inventoryReleased = true
            )
        )
        assertEquals(3L, BusinessLogic.computeAvailableForDates(product, bookings, "2027-02-11", "2027-02-13"))
        assertEquals(10L, BusinessLogic.computeAvailableForDates(product, bookings, "2027-02-20", "2027-02-21"))
    }

    @Test
    fun rentalPricing_calculatesPerDayAndSeparatesSecurityDeposit() {
        val product = Product(
            id = "p1",
            listingMode = ListingMode.RENT.name,
            pricingMethod = PricingMethod.PER_DAY.name,
            rentalPricePerDay = 500.0,
            securityDeposit = 1000.0,
            minRentalDays = 1
        )
        val breakdown = BusinessLogic.calculateEnquiryEstimate(
            product = product,
            isPurchase = false,
            quantity = 1,
            startDateIso = "2027-03-01",
            returnDateIso = "2027-03-03",
            deliveryPreference = DeliveryPreference.DELIVERY,
            defaultDeliveryCharge = 300.0
        )
        assertEquals(2, breakdown.rentalDays)
        assertEquals(1000.0, breakdown.rentalOrPurchaseAmount ?: 0.0, 0.001)
        assertEquals(1000.0, breakdown.securityDeposit, 0.001)
        assertEquals(300.0, breakdown.deliveryCharge, 0.001)
        assertEquals(2300.0, breakdown.estimatedTotal ?: 0.0, 0.001)
    }

    @Test
    fun setupMaterialCheck_detectsInsufficientSharedStock() {
        val p1 = Product(id = "a", totalOwned = 2)
        val p2 = Product(id = "b", totalOwned = 5)
        val mats = listOf(
            SetupMaterial(setupId = "s1", productId = "a", productName = "Arch", quantityRequired = 3),
            SetupMaterial(setupId = "s1", productId = "b", productName = "Plinth", quantityRequired = 2)
        )
        val results = BusinessLogic.checkSetupMaterialAvailability(mats, listOf(p1, p2), emptyList(), "2027-04-01", "2027-04-01")
        assertFalse(results[0].isSufficient)
        assertTrue(results[1].isSufficient)
    }

    @Test
    fun initialRealInventory_hasExact5CategoriesAnd17UnfabricatedDrafts() {
        val categories = BusinessLogic.initialRealCategories()
        assertEquals(5, categories.size)
        assertEquals(5, categories.map { it.id }.toSet().size)

        val products = BusinessLogic.initialRealInventoryProducts()
        assertEquals(17, products.size)
        assertEquals(17, products.map { it.id }.toSet().size)
        assertEquals(17, products.map { it.sku }.toSet().size)

        products.forEach { p ->
            assertFalse("${p.name} must start inactive", p.active)
            assertFalse("${p.name} must not be demo data", p.demoData)
            assertEquals("${p.name} must keep sale disabled", ListingMode.RENT.name, p.listingMode)
            assertEquals("${p.name} must not fabricate quantity", 0L, p.totalOwned)
            assertEquals("${p.name} must not fabricate daily rental", null, p.rentalPricePerDay)
            assertEquals("${p.name} must not fabricate event rental", null, p.rentalPricePerEvent)
            assertEquals("${p.name} must not fabricate purchase price", null, p.purchasePrice)
            assertTrue("${p.name} must start without photos", p.allPhotoUrls.isEmpty())
            assertFalse("${p.name} must not appear to customers", p.readyForCustomerListing)
        }

        // Verify facts explicitly provided in item names
        val byId = products.associateBy { it.id }
        assertTrue(byId.getValue("aur_sfx_001").operatorRequired)
        assertTrue(byId.getValue("aur_sfx_001").fireSafetyRequired)
        assertTrue(byId.getValue("aur_sfx_002").operatorRequired)
        assertEquals("50W", byId.getValue("aur_stl_002").wattage)
        assertEquals("100W", byId.getValue("aur_stl_003").wattage)
        assertEquals("4 × 6 ft", byId.getValue("aur_frm_003").dimensions)
        assertEquals("4 × 7 ft", byId.getValue("aur_frm_004").dimensions)
        assertEquals("4 × 8 ft", byId.getValue("aur_frm_005").dimensions)
        assertEquals("6 × 6 ft", byId.getValue("aur_frm_006").dimensions)
        assertEquals("6 × 7 ft", byId.getValue("aur_frm_007").dimensions)
        assertEquals("6 × 7 ft", byId.getValue("aur_frm_008").dimensions)
        assertFalse(byId.getValue("aur_fur_001").individualPieceRentalEnabled)
    }

    @Test
    fun readyForCustomerListing_requiresActivePhotoAndPrice() {
        val base = Product(
            id = "p_gate",
            name = "4 × 6 ft Metallic U Frame",
            listingMode = ListingMode.RENT.name
        )
        assertFalse(base.readyForCustomerListing)
        assertFalse(base.copy(active = true).readyForCustomerListing)
        assertFalse(base.copy(active = true, mainImageUrl = "https://example.com/a.jpg").readyForCustomerListing)
        assertFalse(base.copy(active = true, rentalPricePerEvent = 900.0).readyForCustomerListing)
        assertFalse(base.copy(mainImageUrl = "https://example.com/a.jpg", rentalPricePerEvent = 900.0).readyForCustomerListing)
        assertTrue(
            base.copy(
                active = true,
                mainImageUrl = "https://example.com/a.jpg",
                rentalPricePerEvent = 900.0
            ).readyForCustomerListing
        )
    }
}

