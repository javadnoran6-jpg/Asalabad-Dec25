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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

function baseProfile(uid, ts) {
  return {
    userId: uid,
    displayName: "ملکه عسل",
    bio: "دوستدار بازی",
    statusText: "آنلاین",
    avatarId: 0,
    coins: 1250,
    diamonds: 65,
    hearts: 340,
    stars: 48,
    xp: 720,
    level: 5,
    equippedFrameId: "sakura_glow",
    equippedCrownId: "gold",
    equippedBubbleId: "pink",
    equippedBgId: "pastel",
    soundEnabled: true,
    createdAt: ts,
    updatedAt: ts,
  };
}

function baseRoom(creatorId, ts) {
  return {
    name: "دنیای صورتی",
    subtitle: "گپ اصلی عسل‌آباد",
    category: "دوستانه",
    themeKey: "pink",
    creatorId,
    publicRoom: true,
    memberCount: 10,
    starsScore: 100,
    avatarId: 0,
    createdAt: ts,
    updatedAt: ts,
  };
}

test("Unauthenticated user is denied on all collections", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 2000);
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("chat_rooms").where("publicRoom", "==", true).get());
  await assertFails(db.collection("chat_rooms").doc("pink_world").collection("messages").where("roomPublic", "==", true).get());
  await assertFails(db.collection("leaderboard").where("listed", "==", true).get());
  await assertFails(db.collection("users").doc(ALICE_UID).set(baseProfile(ALICE_UID, ts)));
});

test("User profile enforces strict owner isolation and immutable createdAt", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(baseProfile(ALICE_UID, created)));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).update({
    displayName: "پرنسس عسل",
    coins: 1300,
    updatedAt: new Date(Date.now() - 1000),
  }));

  // Bob cannot read or hijack Alice's profile
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ coins: 999999, updatedAt: new Date(Date.now() - 1000) }));

  // Alice cannot inject ghost fields, future timestamp, or mutate createdAt
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).update({
    isAdmin: true,
    updatedAt: new Date(Date.now() - 1000),
  }));
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).update({
    createdAt: new Date(Date.now() - 500),
    updatedAt: new Date(Date.now() - 500),
  }));
  await assertFails(aliceDb.collection("users").doc(BOB_UID).set({
    ...baseProfile(BOB_UID, new Date(Date.now() + 60000)),
  }));
});

test("Online chat rooms enforce filtered query, creator updates, and bounded score updates", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 10000);

  await assertSucceeds(aliceDb.collection("chat_rooms").doc("pink_world").set(baseRoom(ALICE_UID, ts)));
  // Filtered query matches rule
  await assertSucceeds(bobDb.collection("chat_rooms").where("publicRoom", "==", true).get());
  // Unfiltered query is rejected
  await assertFails(bobDb.collection("chat_rooms").get());

  // Bob can increment memberCount & starsScore by small bounded delta
  await assertSucceeds(bobDb.collection("chat_rooms").doc("pink_world").update({
    memberCount: 11,
    starsScore: 105,
    updatedAt: new Date(Date.now() - 1000),
  }));
  // Bob cannot jump starsScore by 1000 or rename room
  await assertFails(bobDb.collection("chat_rooms").doc("pink_world").update({
    starsScore: 1000,
    updatedAt: new Date(Date.now() - 1000),
  }));
  await assertFails(bobDb.collection("chat_rooms").doc("pink_world").update({
    name: "Hacked",
    updatedAt: new Date(Date.now() - 1000),
  }));
});

test("Real-time messages validate room existence, senderId, reactions, and delete ownership", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 10000);

  await assertSucceeds(aliceDb.collection("chat_rooms").doc("pink_world").set(baseRoom(ALICE_UID, ts)));

  const msgPayload = {
    roomId: "pink_world",
    roomPublic: true,
    senderId: ALICE_UID,
    senderName: "ملکه عسل",
    senderAvatarId: 0,
    senderRole: "VIP",
    verified: true,
    text: "سلام به همه دوستان عسل‌آباد!",
    bubbleStyle: "pink",
    heartCount: 0,
    gift: false,
    createdAt: ts,
    updatedAt: ts,
  };

  // Orphan message in nonexistent room denied
  await assertFails(aliceDb.collection("chat_rooms").doc("missing_room").collection("messages").doc("m1").set({
    ...msgPayload,
    roomId: "missing_room",
  }));

  // Valid message succeeds
  await assertSucceeds(aliceDb.collection("chat_rooms").doc("pink_world").collection("messages").doc("m1").set(msgPayload));

  // Spoofed senderId denied
  await assertFails(bobDb.collection("chat_rooms").doc("pink_world").collection("messages").doc("m2").set(msgPayload));

  // Filtered query succeeds, unfiltered query denied
  await assertSucceeds(bobDb.collection("chat_rooms").doc("pink_world").collection("messages").where("roomPublic", "==", true).get());
  await assertFails(bobDb.collection("chat_rooms").doc("pink_world").collection("messages").get());

  // Bob can react (+1 heart), cannot edit text or delete Alice's message
  await assertSucceeds(bobDb.collection("chat_rooms").doc("pink_world").collection("messages").doc("m1").update({
    heartCount: 1,
    reactionEmoji: "❤️",
    updatedAt: new Date(Date.now() - 1000),
  }));
  await assertFails(bobDb.collection("chat_rooms").doc("pink_world").collection("messages").doc("m1").update({
    heartCount: 50,
    updatedAt: new Date(Date.now() - 1000),
  }));
  await assertFails(bobDb.collection("chat_rooms").doc("pink_world").collection("messages").doc("m1").update({
    text: "edited",
    updatedAt: new Date(Date.now() - 1000),
  }));
  await assertFails(bobDb.collection("chat_rooms").doc("pink_world").collection("messages").doc("m1").delete());
  await assertSucceeds(aliceDb.collection("chat_rooms").doc("pink_world").collection("messages").doc("m1").delete());
});

test("Leaderboard enforces listed query and owner-only writes", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 10000);

  await assertSucceeds(aliceDb.collection("leaderboard").doc(ALICE_UID).set({
    userId: ALICE_UID,
    listed: true,
    displayName: "ملکه عسل",
    avatarId: 0,
    role: "قهرمان",
    xpScore: 720,
    coinsScore: 1250,
    diamondsScore: 65,
    frameKey: "sakura_glow",
    crownKey: "gold",
    createdAt: ts,
    updatedAt: ts,
  }));

  await assertSucceeds(bobDb.collection("leaderboard").where("listed", "==", true).get());
  await assertFails(bobDb.collection("leaderboard").get());
  await assertFails(bobDb.collection("leaderboard").doc(ALICE_UID).update({ xpScore: 1, updatedAt: new Date(Date.now() - 1000) }));
});
