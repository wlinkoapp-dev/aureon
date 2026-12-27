const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_aureon";
const ADMIN_EMAIL = "aureonevntspune77@gmail.com";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

function pastDate(msAgo = 5000) {
  return new Date(Date.now() - msAgo);
}

test("Unauthenticated can read only active catalogue items & public studio settings", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("businessSettings").doc("studio").set({
      businessName: "AUREON EVENTS",
      updatedAt: pastDate(),
    });
    await db.collection("products").doc("prod_active").set({
      sku: "AUR-001",
      name: "Brass Arch",
      categoryId: "backdrops",
      categoryName: "Backdrops",
      listingMode: "RENT",
      pricingMethod: "PER_DAY",
      supplyType: "OWNED_EQUIPMENT",
      rentalPricePerDay: 1200,
      minRentalDays: 1,
      condition: "EXCELLENT",
      totalOwned: 4,
      reservedCount: 0,
      maintenanceCount: 0,
      damagedCount: 0,
      fireSafetyRequired: false,
      featured: true,
      active: true,
      demoData: false,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    });
    await db.collection("products").doc("prod_hidden").set({
      sku: "AUR-002",
      name: "Draft Prop",
      categoryId: "props",
      categoryName: "Props",
      listingMode: "RENT",
      pricingMethod: "PER_DAY",
      supplyType: "OWNED_EQUIPMENT",
      minRentalDays: 1,
      condition: "GOOD",
      totalOwned: 1,
      reservedCount: 0,
      maintenanceCount: 0,
      damagedCount: 0,
      fireSafetyRequired: false,
      featured: false,
      active: false,
      demoData: false,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    });
  });

  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertSucceeds(unauth.collection("businessSettings").doc("studio").get());
  await assertFails(unauth.collection("businessSettings").get());
  await assertSucceeds(unauth.collection("products").doc("prod_active").get());
  await assertFails(unauth.collection("products").doc("prod_hidden").get());
  await assertSucceeds(unauth.collection("products").where("active", "==", true).get());
  await assertFails(unauth.collection("products").get());
  await assertFails(unauth.collection("enquiries").get());
});

test("Email spoofing test: unverified admin email is rejected", async () => {
  const spoofedDb = testEnv
    .authenticatedContext("spoof_uid", { email: ADMIN_EMAIL, email_verified: false })
    .firestore();
  await assertFails(
    spoofedDb.collection("categories").doc("backdrops").set({
      name: "Backdrops",
      slug: "backdrops",
      iconKey: "arch",
      sortOrder: 1,
      active: true,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
});

test("Verified admin can manage catalogue, bookings, quotations, and internal notes", async () => {
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();

  await assertSucceeds(
    adminDb.collection("categories").doc("backdrops").set({
      name: "Backdrops",
      slug: "backdrops",
      description: "Architectural backdrops",
      iconKey: "arch",
      sortOrder: 1,
      active: true,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  await assertSucceeds(
    adminDb.collection("enquiries").doc("enq_1").collection("adminNotes").doc("n1").set({
      noteText: "Check truck availability for Baner venue",
      authorUid: ADMIN_UID,
      createdAt: pastDate(),
    })
  );

  // Admin draft quotation is invisible to customer
  await assertSucceeds(
    adminDb.collection("quotations").doc("q_draft").set({
      quotationNo: "QT-1001",
      userId: ALICE_UID,
      customerName: "Alice",
      lineItemsSummary: "Brass Arch x2",
      subtotalAmount: 2400,
      securityDeposit: 1000,
      transportSetupCharges: 500,
      taxPercent: 18,
      taxAmount: 522,
      finalAmount: 4422,
      advanceAmount: 1500,
      balanceAmount: 2922,
      status: "DRAFT",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("quotations").doc("q_draft").get());
  await assertFails(
    aliceDb.collection("enquiries").doc("enq_1").collection("adminNotes").doc("n1").get()
  );

  // Once marked SENT, customer can read own quotation
  await assertSucceeds(
    adminDb.collection("quotations").doc("q_draft").update({
      status: "SENT",
      updatedAt: pastDate(1000),
    })
  );
  await assertSucceeds(aliceDb.collection("quotations").doc("q_draft").get());
});

test("Customer enquiry ownership, status restriction, and cross-user isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  // Valid enquiry
  await assertSucceeds(
    aliceDb.collection("enquiries").doc("enq_a1").set({
      referenceNo: "AUR-ENQ-001",
      userId: ALICE_UID,
      enquiryType: "RENTAL",
      status: "NEW_ENQUIRY",
      customerName: "Alice Rao",
      phone: "9876543210",
      eventDate: "2027-01-15",
      rentalStartDate: "2027-01-15",
      rentalReturnDate: "2027-01-16",
      eventLocation: "Koregaon Park, Pune",
      deliveryPreference: "DELIVERY",
      itemTitle: "Brass Arch",
      quantity: 2,
      estimatedRentalAmount: 2400,
      estimatedSecurityDeposit: 1000,
      estimatedDeliveryCharge: 500,
      estimatedTotal: 3900,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  // Cannot self-confirm
  await assertFails(
    aliceDb.collection("enquiries").doc("enq_a1").update({
      status: "CONFIRMED",
      updatedAt: pastDate(1000),
    })
  );

  // Cannot create enquiry with CONFIRMED status
  await assertFails(
    aliceDb.collection("enquiries").doc("enq_bad").set({
      referenceNo: "AUR-ENQ-002",
      userId: ALICE_UID,
      enquiryType: "RENTAL",
      status: "CONFIRMED",
      customerName: "Alice Rao",
      phone: "9876543210",
      eventLocation: "Pune",
      deliveryPreference: "DELIVERY",
      itemTitle: "Arch",
      quantity: 1,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  // Bob cannot read Alice's enquiry
  await assertFails(bobDb.collection("enquiries").doc("enq_a1").get());
  await assertFails(bobDb.collection("enquiries").where("userId", "==", ALICE_UID).get());

  // Alice can query her own enquiries and cancel while NEW_ENQUIRY
  await assertSucceeds(aliceDb.collection("enquiries").where("userId", "==", ALICE_UID).get());
  await assertSucceeds(
    aliceDb.collection("enquiries").doc("enq_a1").update({
      status: "CANCELLED",
      updatedAt: pastDate(1000),
    })
  );
});

test("Shadow update & role escalation rejected on users/{uid}", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      savedProductIds: [],
      savedSetupIds: [],
      isAdmin: true,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      savedProductIds: [],
      savedSetupIds: [],
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "admin",
      updatedAt: pastDate(1000),
    })
  );
});

test("Customers cannot write products, bookings, or inventoryTransactions", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(
    aliceDb.collection("inventoryTransactions").doc("tx1").set({
      productId: "p1",
      productName: "Arch",
      txType: "STOCK_ADD",
      quantityDelta: 10,
      reason: "Hijack",
      actorUid: ALICE_UID,
      createdAt: pastDate(),
    })
  );
  await assertFails(
    aliceDb.collection("bookings").doc("b1").set({
      referenceNo: "BK-1",
      userId: ALICE_UID,
      customerName: "Alice",
      phone: "9876543210",
      eventDate: "2027-01-15",
      rentalStartDate: "2027-01-15",
      rentalReturnDate: "2027-01-16",
      eventLocation: "Pune",
      itemId: "p1",
      itemName: "Arch",
      itemType: "PRODUCT",
      quantity: 1,
      status: "CONFIRMED",
      rentalAmount: 1000,
      securityDeposit: 500,
      deliveryCharge: 0,
      otherCharges: 0,
      totalAmount: 1500,
      advancePaid: 0,
      balanceDue: 1500,
      inventoryReleased: false,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
});

test("Admin can save draft real inventory products with category-specific specs and drafts stay private", async () => {
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  await assertSucceeds(
    adminDb.collection("products").doc("aur_sfx_001").set({
      sku: "AUR-SFX-001",
      name: "Cold Fire Machine",
      categoryId: "special_effects_equipment",
      categoryName: "Special Effects Equipment",
      listingMode: "RENT",
      pricingMethod: "PER_EVENT",
      supplyType: "SERVICE_WITH_OPERATOR",
      minRentalDays: 1,
      condition: "EXCELLENT",
      totalOwned: 0,
      reservedCount: 0,
      maintenanceCount: 0,
      damagedCount: 0,
      fireSafetyRequired: true,
      operatorRequired: true,
      transportRequirements: "Compact flight case",
      featured: false,
      active: false,
      demoData: false,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  await assertSucceeds(
    adminDb.collection("products").doc("aur_fur_001").set({
      sku: "AUR-FUR-001",
      name: "Round Cake Table Set – 3 Piece",
      categoryId: "cake_and_display_furniture",
      categoryName: "Cake and Display Furniture",
      listingMode: "RENT",
      pricingMethod: "PER_EVENT",
      supplyType: "OWNED_EQUIPMENT",
      minRentalDays: 1,
      condition: "EXCELLENT",
      totalOwned: 0,
      reservedCount: 0,
      maintenanceCount: 0,
      damagedCount: 0,
      fireSafetyRequired: false,
      operatorRequired: false,
      finish: "Ivory matte",
      individualPieceDetails: "Small, Medium, Large",
      individualPieceRentalEnabled: true,
      individualPieceRentalPrice: 750,
      featured: false,
      active: false,
      demoData: false,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  await assertSucceeds(
    adminDb.collection("products").doc("aur_sfx_001").update({
      stageHeight: "2 ft",
      sizeOptions: "Standard",
      setupRequirements: "Dry surface",
      wattage: "50W",
      lightingSpecs: "Warm white",
      powerRequirements: "230V AC",
      installationRequirements: "Wall or grid mount",
      assemblyRequirements: "Tool-free lock",
      compatibleDecorOptions: "Balloons & drapes",
      updatedAt: pastDate(1000),
    })
  );

  // Draft real inventory items are completely hidden from unauth and customers
  await assertFails(unauthDb.collection("products").doc("aur_sfx_001").get());
  await assertFails(aliceDb.collection("products").doc("aur_sfx_001").get());
  await assertFails(aliceDb.collection("products").doc("aur_fur_001").get());

  // Admin can safely check non-existent category/product docs before seeding
  const missingCatSnap = await assertSucceeds(
    adminDb.collection("categories").doc("special_effects_equipment").get()
  );
  if (missingCatSnap.exists) throw new Error("Expected missing category doc");
  const missingProdSnap = await assertSucceeds(
    adminDb.collection("products").doc("aur_nen_001").get()
  );
  if (missingProdSnap.exists) throw new Error("Expected missing product doc");

  // Non-admin cannot modify draft specs
  await assertFails(
    aliceDb.collection("products").doc("aur_sfx_001").update({
      active: true,
      updatedAt: pastDate(500),
    })
  );
});

