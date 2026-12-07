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

test("Unauthenticated user: denied all reads and writes on users and events", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("events").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      preferredLanguageCode: "hi",
      selectedStateCode: "MH",
      useNativeNumerals: true,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("events")
      .doc("evt_1")
      .set({
        userId: ALICE_UID,
        title: "Diwali Puja",
        dateIso: "2026-11-08",
        category: "FESTIVAL",
        languageCode: "hi",
        createdAt: now,
        updatedAt: now,
      })
  );
});

test("UserSettings: owner can create, read, and partially update settings; shadow and immutable updates rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Aarav",
      preferredLanguageCode: "hi",
      selectedStateCode: "MH",
      useNativeNumerals: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  // Partial update mirroring Kotlin repository updateSettings()
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      preferredLanguageCode: "ta",
      selectedStateCode: "TN",
      useNativeNumerals: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject shadow field injection
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      preferredLanguageCode: "bn",
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("CalendarEvent: owner CRUD, list query, partial update, and strict schema validation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const eventsRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("events");

  // Empty subcollection list query must succeed for owner
  await assertSucceeds(eventsRef.get());

  // Create event mirroring CalendarRepository.addEvent (no `id` key)
  await assertSucceeds(
    eventsRef.doc("evt_1").set({
      userId: ALICE_UID,
      title: "Family Pongal Feast",
      notes: "Prepare sweet pongal at sunrise",
      dateIso: "2026-01-14",
      timeLabel: "07:00 AM",
      category: "FESTIVAL",
      stateCode: "TN",
      languageCode: "ta",
      reminderEnabled: true,
      reminderLeadDays: 1,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(eventsRef.doc("evt_1").get());
  await assertSucceeds(eventsRef.get());

  // Partial update mirroring CalendarRepository.updateEvent
  await assertSucceeds(
    eventsRef.doc("evt_1").update({
      title: "Pongal Celebration",
      notes: "Decorate kolams at 6:30 AM",
      reminderEnabled: true,
      reminderLeadDays: 3,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject out-of-bounds reminderLeadDays (> 14)
  await assertFails(
    eventsRef.doc("evt_bad_lead").set({
      userId: ALICE_UID,
      title: "Invalid lead days",
      dateIso: "2026-01-15",
      category: "PERSONAL",
      languageCode: "en",
      reminderEnabled: true,
      reminderLeadDays: 30,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject unexpected @DocumentId `id` field on create
  await assertFails(
    eventsRef.doc("evt_bad_id").set({
      id: "evt_bad_id",
      userId: ALICE_UID,
      title: "Bad payload",
      dateIso: "2026-01-15",
      category: "PERSONAL",
      languageCode: "en",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject invalid dateIso format
  await assertFails(
    eventsRef.doc("evt_bad_date").set({
      userId: ALICE_UID,
      title: "Bad date",
      dateIso: "15-01-2026",
      category: "PERSONAL",
      languageCode: "en",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject invalid category enum
  await assertFails(
    eventsRef.doc("evt_bad_cat").set({
      userId: ALICE_UID,
      title: "Bad category",
      dateIso: "2026-01-15",
      category: "UNKNOWN",
      languageCode: "en",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject oversized title (> 120 chars)
  await assertFails(
    eventsRef.doc("evt_big_title").set({
      userId: ALICE_UID,
      title: "A".repeat(121),
      dateIso: "2026-01-15",
      category: "WORK",
      languageCode: "en",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Delete succeeds for owner
  await assertSucceeds(eventsRef.doc("evt_1").delete());
});

test("Cross-user isolation: Bob cannot read, list, create, update, or delete Alice's data", async () => {
  const created = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      preferredLanguageCode: "hi",
      selectedStateCode: "DL",
      useNativeNumerals: false,
      createdAt: created,
      updatedAt: created,
    });
    await db
      .collection("users")
      .doc(ALICE_UID)
      .collection("events")
      .doc("alice_evt")
      .set({
        userId: ALICE_UID,
        title: "Alice Private Event",
        dateIso: "2026-12-06",
        category: "PERSONAL",
        languageCode: "hi",
        createdAt: created,
        updatedAt: created,
      });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("events").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("events")
      .doc("alice_evt")
      .get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("events")
      .doc("alice_evt")
      .update({
        title: "Hijacked",
        updatedAt: new Date(Date.now() - 1000),
      })
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("events")
      .doc("alice_evt")
      .delete()
  );
  // Spoofing userId in own collection rejected
  await assertFails(
    bobDb
      .collection("users")
      .doc(BOB_UID)
      .collection("events")
      .doc("spoof_evt")
      .set({
        userId: ALICE_UID,
        title: "Spoof",
        dateIso: "2026-12-06",
        category: "PERSONAL",
        languageCode: "en",
        createdAt: created,
        updatedAt: created,
      })
  );
});
