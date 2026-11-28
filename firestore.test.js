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
const DEVICE_ID = "primary_device";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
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

test("Unauthenticated user cannot read or write devices or location_logs", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("devices").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("location_logs").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("devices").doc(DEVICE_ID).set({
      userId: ALICE_UID,
      deviceName: "Pixel 8",
      osVersion: "Android 15",
      ownerEmail: "alice@example.com",
      consentEnabled: true,
      lostModeActive: false,
      lastNetworkStatus: "ONLINE",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Authenticated owner: valid DeviceGuardProfile create, partial updates, and LocationLog create succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Create device profile without optional location fields yet
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("devices").doc(DEVICE_ID).set({
      userId: ALICE_UID,
      deviceName: "Samsung Galaxy S24",
      osVersion: "Android 15",
      ownerEmail: "alice@example.com",
      consentEnabled: false,
      lostModeActive: false,
      lastNetworkStatus: "ONLINE",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Action: Update sharing settings & owner email
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("devices").doc(DEVICE_ID).update({
      ownerEmail: "alice.recovery@example.com",
      consentEnabled: true,
      updatedAt: new Date(Date.now() - 5000),
    })
  );

  // Action: Toggle Lost Phone Mode
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("devices").doc(DEVICE_ID).update({
      lostModeActive: true,
      updatedAt: new Date(Date.now() - 3000),
    })
  );

  // Action: Update Location Telemetry
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("devices").doc(DEVICE_ID).update({
      deviceName: "Samsung Galaxy S24",
      osVersion: "Android 15",
      lastLatitude: 12.0022,
      lastLongitude: 8.5920,
      lastAccuracyMeters: 14.5,
      lastLocationUpdatedAtMillis: Date.now() - 2000,
      lastNetworkStatus: "ONLINE",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // List devices (user-scoped subcollection)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("devices").get()
  );

  // Create LocationLog
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("location_logs").doc("log_001").set({
      userId: ALICE_UID,
      deviceId: DEVICE_ID,
      latitude: 12.0022,
      longitude: 8.5920,
      accuracyMeters: 14.5,
      source: "MANUAL_REFRESH",
      recordedAtMillis: Date.now() - 2000,
      createdAt: new Date(Date.now() - 1000),
    })
  );

  // List LocationLogs ordered by recordedAtMillis
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("location_logs")
      .orderBy("recordedAtMillis", "desc")
      .limit(20)
      .get()
  );
});

test("Reject invalid payloads, @DocumentId id field, immutable createdAt/userId tampering, future timestamps, and location_log updates", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Reject ghost `id` field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("devices").doc("bad_doc").set({
      id: "bad_doc",
      userId: ALICE_UID,
      deviceName: "Pixel 8",
      osVersion: "Android 15",
      ownerEmail: "alice@example.com",
      consentEnabled: true,
      lostModeActive: false,
      lastNetworkStatus: "ONLINE",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject tampered future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("devices").doc("future_doc").set({
      userId: ALICE_UID,
      deviceName: "Pixel 8",
      osVersion: "Android 15",
      ownerEmail: "alice@example.com",
      consentEnabled: true,
      lostModeActive: false,
      lastNetworkStatus: "ONLINE",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: created,
    })
  );

  // Create valid doc first
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("devices").doc(DEVICE_ID).set({
      userId: ALICE_UID,
      deviceName: "Pixel 8",
      osVersion: "Android 15",
      ownerEmail: "alice@example.com",
      consentEnabled: true,
      lostModeActive: false,
      lastNetworkStatus: "ONLINE",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("devices").doc(DEVICE_ID).update({
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject invalid latitude out of range
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("devices").doc(DEVICE_ID).update({
      lastLatitude: 120.0,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject LocationLog update (append-only)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("location_logs").doc("log_1").set({
      userId: ALICE_UID,
      deviceId: DEVICE_ID,
      latitude: 9.0765,
      longitude: 7.3986,
      accuracyMeters: 10.0,
      source: "LOST_MODE_CHECK",
      recordedAtMillis: Date.now() - 2000,
      createdAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("location_logs").doc("log_1").update({
      latitude: 10.0,
    })
  );
});

test("Cross-user isolation: Bob cannot read or write Alice's devices or location_logs", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(ALICE_UID).collection("devices").doc(DEVICE_ID).set({
      userId: ALICE_UID,
      deviceName: "Alice Phone",
      osVersion: "Android 15",
      ownerEmail: "alice@example.com",
      consentEnabled: true,
      lostModeActive: false,
      lastNetworkStatus: "ONLINE",
      createdAt: new Date(Date.now() - 10000),
      updatedAt: new Date(Date.now() - 10000),
    });
    await db.collection("users").doc(ALICE_UID).collection("location_logs").doc("log_alice").set({
      userId: ALICE_UID,
      deviceId: DEVICE_ID,
      latitude: 9.0765,
      longitude: 7.3986,
      accuracyMeters: 8.0,
      source: "MANUAL_REFRESH",
      recordedAtMillis: Date.now() - 5000,
      createdAt: new Date(Date.now() - 5000),
    });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("devices").doc(DEVICE_ID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("devices").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("devices").doc(DEVICE_ID).update({ lostModeActive: true }));
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("devices").doc(DEVICE_ID).delete());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("location_logs").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("location_logs").doc("log_alice").delete());
});
