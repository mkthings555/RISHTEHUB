const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE = "alice_uid_01";
const BOB = "bob_uid_02";
const CHARLIE = "charlie_uid_03";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfile(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    displayName: "Harpreet Kaur",
    age: 26,
    gender: "BRIDE",
    profileFor: "SELF",
    motherTongue: "Punjabi",
    city: "Chandigarh",
    state: "Chandigarh",
    education: "M.Tech Computer Science",
    profession: "Product Designer",
    incomeRange: "15-20 LPA",
    maritalStatus: "NEVER_MARRIED",
    heightCm: 165,
    diet: "Vegetarian",
    community: "Open to All",
    familyType: "Moderate Joint",
    bio: "Warm, family-oriented creative who loves travel and poetry.",
    avatarKey: "bride_classic",
    interests: ["Travel", "Music", "Heritage"],
    partnerPrefLanguages: ["Punjabi", "Hindi"],
    partnerPrefCities: ["Chandigarh", "Delhi NCR"],
    verifiedProfile: false,
    membershipBadge: "TRIAL",
    visibility: "VISIBLE",
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validContact(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    phone: "+919876543210",
    email: "alice@example.com",
    familyPhone: "+919811112222",
    contactPref: "BOTH",
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validAccount(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    planCode: "TRIAL_7D",
    monthsCompleted: 0,
    trialStartedAt: now,
    planStartedAt: now,
    autoRenew: false,
    contactViewsUsed: 0,
    demoModeNote: "Preview plan",
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validInterest(senderId, receiverId, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    senderId,
    receiverId,
    memberUids: [senderId, receiverId],
    senderName: "Harpreet Kaur",
    senderAge: 26,
    senderCity: "Chandigarh",
    senderLanguage: "Punjabi",
    senderProfession: "Product Designer",
    senderAvatarKey: "bride_classic",
    receiverName: "Arjun Nair",
    receiverAge: 28,
    receiverCity: "Bengaluru",
    receiverLanguage: "Malayalam",
    receiverProfession: "Architect",
    receiverAvatarKey: "groom_classic",
    status: "PENDING",
    message: "Sat Sri Akal! Would love for our families to connect.",
    senderContactShared: false,
    receiverContactShared: false,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: { rules, host: emulatorHost, port: emulatorPort },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write profiles", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("profiles").where("visibility", "==", "VISIBLE").get());
  await assertFails(unauth.collection("profiles").doc(ALICE).set(validProfile(ALICE)));
});

test("Public profile: owner create, partial update, verified flag blocked, ghost field rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE).firestore();
  await assertSucceeds(aliceDb.collection("profiles").doc(ALICE).set(validProfile(ALICE)));

  // Partial update succeeds
  await assertSucceeds(
    aliceDb.collection("profiles").doc(ALICE).update({
      city: "Amritsar",
      state: "Punjab",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Self-verifying blocked
  await assertFails(
    aliceDb.collection("profiles").doc(ALICE).update({
      verifiedProfile: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Ghost PII field rejected
  await assertFails(
    aliceDb.collection("profiles").doc(BOB).set(validProfile(BOB, { phone: "+9100000" }))
  );

  // Filtered discovery query succeeds; unfiltered fails
  await assertSucceeds(aliceDb.collection("profiles").where("visibility", "==", "VISIBLE").get());
  await assertFails(aliceDb.collection("profiles").get());
});

test("Private contact PII and account docs are strictly owner-only", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE).firestore();
  const bobDb = testEnv.authenticatedContext(BOB).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE).collection("private").doc("contact").set(validContact(ALICE))
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE).collection("private").doc("account").set(validAccount(ALICE))
  );

  // Cross-user read/write blocked
  await assertFails(
    bobDb.collection("users").doc(ALICE).collection("private").doc("contact").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE).collection("private").doc("account").get()
  );

  // Plan upgrade preserves trialStartedAt and createdAt
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE).collection("private").doc("account").update({
      planCode: "FIRST_MONTH_59",
      planStartedAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE).collection("private").doc("account").update({
      trialStartedAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );
});

test("Consent-gated shared_contacts allows only owner and named peer", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE).firestore();
  const bobDb = testEnv.authenticatedContext(BOB).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE).collection("shared_contacts").doc(BOB).set({
      ownerId: ALICE,
      peerUid: BOB,
      displayName: "Harpreet Kaur",
      phone: "+919876543210",
      email: "alice@example.com",
      contactPref: "BOTH",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    bobDb.collection("users").doc(ALICE).collection("shared_contacts").doc(BOB).get()
  );
  await assertFails(
    charlieDb.collection("users").doc(ALICE).collection("shared_contacts").doc(BOB).get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE).collection("shared_contacts").get()
  );
});

test("Mutual interests enforce sender/receiver state transitions and terminal DECLINED lock", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE).firestore();
  const bobDb = testEnv.authenticatedContext(BOB).firestore();
  const id = `${ALICE}_${BOB}`;

  await assertSucceeds(
    aliceDb.collection("interests").doc(id).set(validInterest(ALICE, BOB))
  );

  // Scoped memberUids query succeeds; unfiltered fails
  await assertSucceeds(
    bobDb.collection("interests").where("memberUids", "array-contains", BOB).get()
  );
  await assertFails(bobDb.collection("interests").get());

  // Sender cannot self-accept
  await assertFails(
    aliceDb.collection("interests").doc(id).update({
      status: "ACCEPTED",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Receiver accepts
  await assertSucceeds(
    bobDb.collection("interests").doc(id).update({
      status: "ACCEPTED",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Sender marks contact shared
  await assertSucceeds(
    aliceDb.collection("interests").doc(id).update({
      senderContactShared: true,
      updatedAt: new Date(Date.now() - 300),
    })
  );

  // Receiver declines another interest -> terminal lock blocks subsequent changes
  const id2 = `${CHARLIE}_${BOB}`;
  const charlieDb = testEnv.authenticatedContext(CHARLIE).firestore();
  await assertSucceeds(
    charlieDb.collection("interests").doc(id2).set(validInterest(CHARLIE, BOB))
  );
  await assertSucceeds(
    bobDb.collection("interests").doc(id2).update({
      status: "DECLINED",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    bobDb.collection("interests").doc(id2).update({
      status: "ACCEPTED",
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("Blocked users are owner-only and safety reports are create-only confidential records", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE).firestore();
  const bobDb = testEnv.authenticatedContext(BOB).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE).collection("blocked").doc(BOB).set({
      userId: ALICE,
      targetUserId: BOB,
      displayName: "Arjun Nair",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE).collection("blocked").doc(BOB).get()
  );

  // Confidential report create allowed, read/update/delete denied
  await assertSucceeds(
    aliceDb.collection("reports").doc("rep_alice_bob_1").set({
      reporterId: ALICE,
      targetUserId: BOB,
      targetName: "Arjun Nair",
      reason: "SPAM_SCAM",
      details: "Asked for money transfer",
      status: "OPEN",
      createdAt: now,
    })
  );
  await assertFails(aliceDb.collection("reports").doc("rep_alice_bob_1").get());
  await assertFails(aliceDb.collection("reports").get());
  await assertFails(
    aliceDb.collection("reports").doc("rep_alice_bob_1").delete()
  );
});

