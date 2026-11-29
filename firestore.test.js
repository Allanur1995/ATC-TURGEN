const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_atc_123";
const BOB_UID = "bob_atc_456";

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

function buildValidProfile(uid, now) {
  return {
    userId: uid,
    displayName: "Serdar Ataýew",
    controllerCallsign: "UTAM-TWR",
    totalXp: 0,
    radarBestScore: 0,
    phraseologyBestScore: 0,
    totalLandedAircraft: 0,
    phraseologyCorrect: 0,
    phraseologyAttempts: 0,
    phraseologyDrillsCompleted: [],
    totalSimulationSeconds: 0,
    scenariosCompleted: [],
    createdAt: now,
    updatedAt: now,
  };
}

function buildValidSession(uid, now) {
  return {
    userId: uid,
    moduleType: "RADAR",
    title: "UTAM Mary Approach — Başlangyç",
    score: 850,
    accuracyPercent: 95,
    aircraftHandled: 5,
    conflictsCount: 0,
    durationSeconds: 180,
    createdAt: now,
  };
}

function buildValidLeaderboard(uid, now) {
  return {
    userId: uid,
    displayName: "Serdar Ataýew",
    controllerCallsign: "UTAM-TWR",
    totalXp: 250,
    radarBestScore: 920,
    phraseologyScore: 480,
    totalLandedAircraft: 6,
    updatedAt: now,
  };
}

test("Unauthenticated user: denied access to profiles, sessions, and leaderboard", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 2000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(buildValidProfile(ALICE_UID, now))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("sessions").get()
  );
  await assertFails(unauthDb.collection("leaderboard").get());
});

test("Owner: can create and partially update TraineeProfile with valid fields", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(buildValidProfile(ALICE_UID, created))
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      totalXp: 250,
      radarBestScore: 920,
      phraseologyBestScore: 480,
      totalLandedAircraft: 6,
      phraseologyDrillsCompleted: ["rb_1", "rb_2"],
      totalSimulationSeconds: 420,
      scenariosCompleted: ["utam_basic_17r"],
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Profile guards: reject ghost fields, immutable createdAt change, future timestamps, and invalid stats", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(buildValidProfile(ALICE_UID, created))
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      totalXp: 500,
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      phraseologyCorrect: 5,
      phraseologyAttempts: 3,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Cross-user isolation: Bob cannot read Alice's private profile or mutate Alice's leaderboard entry", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(buildValidProfile(ALICE_UID, now))
  );
  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(ALICE_UID).set(buildValidLeaderboard(ALICE_UID, now))
  );

  // Private user profile blocked for Bob
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      displayName: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Signed-in Bob CAN list leaderboard, but CANNOT update Alice's leaderboard document
  await assertSucceeds(bobDb.collection("leaderboard").get());
  await assertFails(
    bobDb.collection("leaderboard").doc(ALICE_UID).update({
      totalXp: 99999,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Sessions subcollection: owner can create and list, update is denied, @DocumentId id rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 3000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("sessions").get()
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("sessions")
      .doc("sess_radar_1")
      .set(buildValidSession(ALICE_UID, now))
  );

  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("sessions")
      .doc("sess_radar_1")
      .update({ score: 9999 })
  );

  const withId = { ...buildValidSession(ALICE_UID, now), id: "sess_bad" };
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("sessions")
      .doc("sess_bad")
      .set(withId)
  );
});
