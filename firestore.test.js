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
const CHARLIE_UID = "charlie_789";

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
  await assertFails(unauthDb.collection("familyCircles").doc("fc_sharma26").get());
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

test("FamilyCircle & Shared Puja Events: member scoping, atomic join-by-code, and outsider isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const circleId = "fc_surya26";

  // Alice creates family circle
  await assertSucceeds(
    aliceDb.collection("familyCircles").doc(circleId).set({
      ownerId: ALICE_UID,
      name: "Sharma Family Puja Circle",
      joinCode: "SURYA26",
      inviteEnabled: true,
      traditionNote: "Drik Siddhanta · Varanasi",
      memberUids: [ALICE_UID],
      memberNames: { [ALICE_UID]: "Aarav" },
      createdAt: created,
      updatedAt: created,
    })
  );

  // Scoped list query succeeds for Alice
  await assertSucceeds(
    aliceDb
      .collection("familyCircles")
      .where("memberUids", "array-contains", ALICE_UID)
      .get()
  );

  // Unscoped blanket list query rejected even for Alice
  await assertFails(aliceDb.collection("familyCircles").get());

  // Outsider Bob cannot read circle doc before joining
  await assertFails(bobDb.collection("familyCircles").doc(circleId).get());

  // Bob fails to join with wrong code
  await assertFails(
    bobDb.collection("familyCircles").doc(circleId).update({
      memberUids: [ALICE_UID, BOB_UID],
      [`memberNames.${BOB_UID}`]: "Bob",
      lastJoinCodeAttempt: "WRONGCODE",
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  // Bob joins atomically with valid secret joinCode
  await assertSucceeds(
    bobDb.collection("familyCircles").doc(circleId).update({
      memberUids: [ALICE_UID, BOB_UID],
      [`memberNames.${BOB_UID}`]: "Meera",
      lastJoinCodeAttempt: "SURYA26",
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  // Now Bob can read circle
  await assertSucceeds(bobDb.collection("familyCircles").doc(circleId).get());

  // Alice creates a shared Griha Pravesh event inside the circle
  const sharedEventsRef = aliceDb
    .collection("familyCircles")
    .doc(circleId)
    .collection("events");
  await assertSucceeds(
    sharedEventsRef.doc("puja_1").set({
      circleId: circleId,
      createdByUid: ALICE_UID,
      createdByName: "Aarav",
      title: "Griha Pravesh Muhurat & Havan",
      notes: "Bring mango leaves, Kalash, coconut",
      dateIso: "2026-05-18",
      timeLabel: "07:15 AM – 09:05 AM",
      category: "GRIHA_PRAVESH",
      assignedToName: "Meera",
      isCompleted: false,
      reminderEnabled: true,
      reminderLeadDays: 2,
      memberUids: [ALICE_UID, BOB_UID],
      createdAt: created,
      updatedAt: created,
    })
  );

  // Bob queries shared events and toggles completion
  await assertSucceeds(
    bobDb
      .collection("familyCircles")
      .doc(circleId)
      .collection("events")
      .where("memberUids", "array-contains", BOB_UID)
      .get()
  );
  await assertSucceeds(
    bobDb
      .collection("familyCircles")
      .doc(circleId)
      .collection("events")
      .doc("puja_1")
      .update({
        isCompleted: true,
        completedByName: "Meera",
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  // Outsider Charlie cannot read, list, create, or delete shared events
  await assertFails(
    charlieDb
      .collection("familyCircles")
      .doc(circleId)
      .collection("events")
      .doc("puja_1")
      .get()
  );
  await assertFails(
    charlieDb
      .collection("familyCircles")
      .doc(circleId)
      .collection("events")
      .get()
  );
  await assertFails(
    charlieDb
      .collection("familyCircles")
      .doc(circleId)
      .collection("events")
      .where("memberUids", "array-contains", ALICE_UID)
      .get()
  );
  await assertFails(
    charlieDb
      .collection("familyCircles")
      .doc(circleId)
      .collection("events")
      .doc("intruder")
      .set({
        circleId: circleId,
        createdByUid: CHARLIE_UID,
        title: "Unauthorized",
        dateIso: "2026-05-19",
        category: "PUJA",
        isCompleted: false,
        memberUids: [CHARLIE_UID],
        createdAt: created,
        updatedAt: created,
      })
  );

  // Non-creator / non-owner Bob cannot delete Alice's shared event
  await assertFails(
    bobDb
      .collection("familyCircles")
      .doc(circleId)
      .collection("events")
      .doc("puja_1")
      .delete()
  );

  // Owner Alice can delete the shared event and delete the circle
  await assertSucceeds(sharedEventsRef.doc("puja_1").delete());
  await assertSucceeds(aliceDb.collection("familyCircles").doc(circleId).delete());
});
