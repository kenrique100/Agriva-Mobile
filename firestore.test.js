const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(offsetMs = 5000) {
  return new Date(Date.now() - offsetMs);
}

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
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user: denied read and write on profile, transactions, and tasks", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = pastDate();

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("transactions").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("tasks").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_1").set({
      userId: ALICE_UID,
      refCode: "TX-2026-0150",
      kind: "income",
      title: "Unauthorized sale",
      subtitle: "Today",
      categoryTag: "Crop sales",
      categoryGroup: "crop",
      amountXaf: 10000,
      status: "Posted",
      createdOrder: 150,
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("Cross-user isolation: Alice cannot read, list, create, update, or delete Bob's data", async () => {
  const ts = pastDate(10000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      fullName: "Bob Farmer",
      email: "bob@agriva.farm",
      farmName: "Bob Farm",
      currency: "XAF",
      notifyHelpReady: false,
      seeded: true,
      createdAt: ts,
      updatedAt: ts,
    });
    await db.collection("users").doc(BOB_UID).collection("transactions").doc("bob_tx").set({
      userId: BOB_UID,
      refCode: "TX-2026-0100",
      kind: "income",
      title: "Bob Maize",
      subtitle: "Today · Bob",
      categoryTag: "Crop sales",
      categoryGroup: "crop",
      amountXaf: 50000,
      status: "Posted",
      createdOrder: 100,
      createdAt: ts,
      updatedAt: ts,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("transactions").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("transactions").doc("bob_tx").get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("transactions").doc("bob_tx").update({
      status: "Draft",
      updatedAt: pastDate(),
    })
  );
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("transactions").doc("bob_tx").delete());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("tasks").doc("hijack").set({
      userId: BOB_UID,
      title: "Hijack",
      assignee: "Alice",
      department: "Crops",
      deadlineLabel: "28 Nov",
      loggedHours: 0,
      targetHours: 2,
      validated: false,
      status: "Pending",
      mine: true,
      overdue: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("Authenticated owner: UserProfile create, update, and immutable field rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = pastDate(10000);
  const profileRef = aliceDb.collection("users").doc(ALICE_UID);

  await assertSucceeds(
    profileRef.set({
      userId: ALICE_UID,
      fullName: "Kenrique Anyere",
      email: "kenrique@agriva.farm",
      farmName: "Mfou Integrated Farm",
      currency: "XAF",
      notifyHelpReady: false,
      seeded: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    profileRef.update({
      farmName: "Mfou Integrated Farm v2",
      notifyHelpReady: true,
      seeded: true,
      updatedAt: pastDate(1000),
    })
  );

  // Reject immutable email / createdAt mutation
  await assertFails(
    profileRef.update({
      email: "spoof@evil.com",
      updatedAt: pastDate(500),
    })
  );
  await assertFails(
    profileRef.update({
      createdAt: pastDate(500),
      updatedAt: pastDate(500),
    })
  );
});

test("Authenticated owner: Finance (transactions & investments) create, update, and security guards", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = pastDate(10000);
  const userRef = aliceDb.collection("users").doc(ALICE_UID);

  // Empty subcollection list must succeed without reading existing()
  await assertSucceeds(userRef.collection("transactions").get());

  // Create transaction
  const txRef = userRef.collection("transactions").doc("tx_0149");
  await assertSucceeds(
    txRef.set({
      userId: ALICE_UID,
      refCode: "TX-2026-0149",
      kind: "income",
      title: "Egg crate sale",
      subtitle: "Today · Kenrique A.",
      categoryTag: "Table birds",
      categoryGroup: "bird",
      amountXaf: 125000,
      status: "Posted",
      createdOrder: 149,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Toggle status
  await assertSucceeds(
    txRef.update({
      status: "Draft",
      updatedAt: pastDate(1000),
    })
  );

  // Reject @DocumentId 'id' inside payload and shadow fields
  await assertFails(
    userRef.collection("transactions").doc("tx_bad_id").set({
      id: "tx_bad_id",
      userId: ALICE_UID,
      refCode: "TX-2026-0150",
      kind: "income",
      title: "Bad ID",
      subtitle: "Today",
      categoryTag: "Table birds",
      categoryGroup: "bird",
      amountXaf: 5000,
      status: "Posted",
      createdOrder: 150,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject future timestamp
  await assertFails(
    userRef.collection("transactions").doc("tx_future").set({
      userId: ALICE_UID,
      refCode: "TX-2026-0151",
      kind: "expense",
      title: "Future write",
      subtitle: "Today",
      categoryTag: "Feed",
      categoryGroup: "feed",
      amountXaf: 5000,
      status: "Posted",
      createdOrder: 151,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Investments
  const invRef = userRef.collection("investments").doc("inv_1");
  await assertSucceeds(
    invRef.set({
      userId: ALICE_UID,
      title: "Solar borehole",
      investor: "Ndi Holdings",
      capitalXaf: 1200000,
      spentPercent: 0,
      status: "Active",
      accentTone: "green",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    invRef.update({
      spentPercent: 10,
      updatedAt: pastDate(1000),
    })
  );
});

test("Authenticated owner: Farm operations (poultry, crops, fishery, feeding) create & update", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = pastDate(10000);
  const userRef = aliceDb.collection("users").doc(ALICE_UID);

  await assertSucceeds(
    userRef.collection("poultryHouses").doc("house_a").set({
      userId: ALICE_UID,
      name: "House A",
      blockMeta: "North block · capacity 2,000",
      birdsCount: 1840,
      batchesCount: 1,
      species: "Layer",
      occupancyPercent: 92,
      status: "Active",
      accentTone: "amber",
      createdAt: created,
      updatedAt: created,
    })
  );

  const batchRef = userRef.collection("poultryBatches").doc("batch_1");
  await assertSucceeds(
    batchRef.set({
      userId: ALICE_UID,
      code: "B-2026-07",
      speciesAndHouse: "Layer · House A",
      liveBirds: 1840,
      initialBirds: 1900,
      status: "Active",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    batchRef.update({
      liveBirds: 0,
      status: "Completed",
      updatedAt: pastDate(1000),
    })
  );
  // Terminal state locking: Completed batch cannot be modified
  await assertFails(
    batchRef.update({
      liveBirds: 100,
      status: "Active",
      updatedAt: pastDate(500),
    })
  );

  const cropRef = userRef.collection("cropCycles").doc("crop_1");
  await assertSucceeds(
    cropRef.set({
      userId: ALICE_UID,
      title: "Maize – Field B",
      datesMeta: "Planted 12 Aug · harvest 20 Dec",
      detailMeta: "Planted 12 Aug · 12.5 ha",
      progressPercent: 18,
      status: "Planted",
      accentTone: "green",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    cropRef.update({
      progressPercent: 28,
      status: "Growing",
      updatedAt: pastDate(1000),
    })
  );

  const pondRef = userRef.collection("fishPonds").doc("pond_1");
  await assertSucceeds(
    pondRef.set({
      userId: ALICE_UID,
      name: "Pond 1 – Tilapia",
      siteMeta: "Mfou site · 800 m²",
      targetLabel: "To target weight (450 g)",
      progressPercent: 68,
      status: "Active",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    pondRef.update({
      progressPercent: 76,
      updatedAt: pastDate(1000),
    })
  );

  const ingRef = userRef.collection("feedIngredients").doc("ing_1");
  await assertSucceeds(
    ingRef.set({
      userId: ALICE_UID,
      name: "Blood Meal",
      supplier: "Abattoir Douala",
      priceXaf: 700,
      stockKg: 32,
      lowStock: true,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    ingRef.update({
      stockKg: 82,
      lowStock: false,
      updatedAt: pastDate(1000),
    })
  );

  await assertSucceeds(
    userRef.collection("feedFormulations").doc("form_1").set({
      userId: ALICE_UID,
      name: "Tilapia grower 35% CP",
      meta: "Tilapia · 18 Nov 2026",
      costXaf: 285000,
      modeTag: "Auto",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    userRef.collection("feedProductions").doc("prod_1").set({
      userId: ALICE_UID,
      name: "Tilapia grower 35% CP",
      dateAndUser: "18 Nov 2026 · Joel F.",
      quantityKg: 500,
      costXaf: 285000,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    userRef.collection("feedForecasts").doc("fc_1").set({
      userId: ALICE_UID,
      unitName: "Tilapia – Pond 1",
      speciesTag: "Tilapia",
      demandMeta: "6,200 fish · Total feed 3.4 t",
      progressPercent: 68,
      accentTone: "blue",
      createdAt: created,
      updatedAt: created,
    })
  );

  const storeRef = userRef.collection("feedStoreItems").doc("store_1");
  await assertSucceeds(
    storeRef.set({
      userId: ALICE_UID,
      productName: "Layer mash (18 x 25 kg)",
      stockMeta: "450 kg in store",
      status: "Low",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    storeRef.update({
      status: "In stock",
      updatedAt: pastDate(1000),
    })
  );
});

test("Authenticated owner: Team (personnel optional field, payroll terminal lock, tasks validation)", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = pastDate(10000);
  const userRef = aliceDb.collection("users").doc(ALICE_UID);

  // Personnel with productivityPercent
  const activeMemberRef = userRef.collection("personnel").doc("mem_1");
  await assertSucceeds(
    activeMemberRef.set({
      userId: ALICE_UID,
      name: "Mary Ndzi",
      department: "Poultry",
      email: "mary@agriva.farm",
      hoursWorked: 142,
      targetHours: 160,
      productivityPercent: 89,
      status: "Active",
      accentTone: "green",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Personnel without productivityPercent (omitted null optional key)
  await assertSucceeds(
    userRef.collection("personnel").doc("mem_2").set({
      userId: ALICE_UID,
      name: "Grace Eto",
      department: "Administration",
      email: "grace@agriva.farm",
      hoursWorked: 0,
      targetHours: 160,
      status: "On leave",
      accentTone: "amber",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Explicit null productivityPercent must fail
  await assertFails(
    userRef.collection("personnel").doc("mem_3").set({
      userId: ALICE_UID,
      name: "Bad Null",
      department: "Crops",
      email: "bad@agriva.farm",
      hoursWorked: 0,
      targetHours: 160,
      productivityPercent: null,
      status: "On leave",
      accentTone: "amber",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Payroll retry + terminal lock
  const payRef = userRef.collection("payroll").doc("pay_1");
  await assertSucceeds(
    payRef.set({
      userId: ALICE_UID,
      employeeName: "Grace Eto",
      refCode: "SAL-2026-1100",
      amountXaf: 150000,
      status: "Failed",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    payRef.update({
      status: "Processed",
      updatedAt: pastDate(1000),
    })
  );
  await assertFails(
    payRef.update({
      status: "Pending",
      updatedAt: pastDate(500),
    })
  );

  // Tasks create, log hours, validate, terminal lock
  const taskRef = userRef.collection("tasks").doc("task_1");
  await assertSucceeds(
    taskRef.set({
      userId: ALICE_UID,
      title: "Weigh broiler batch 4",
      assignee: "Mary Ndzi",
      department: "Poultry",
      deadlineLabel: "24 Nov",
      loggedHours: 3.0,
      targetHours: 3,
      validated: false,
      status: "Submitted",
      mine: true,
      overdue: false,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    taskRef.update({
      loggedHours: 3.5,
      status: "Completed",
      validated: true,
      overdue: false,
      updatedAt: pastDate(1000),
    })
  );
  await assertFails(
    taskRef.update({
      status: "Pending",
      validated: false,
      updatedAt: pastDate(500),
    })
  );
});
