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
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("sessions").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("sessions").doc("sess_1").set({
      userId: ALICE_UID,
      title: "Hack",
      lastMessagePreview: "",
      messageCount: 0,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("snippets").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("guideProgress").get());
});

test("Owner can create, update, list, and delete chat sessions and messages", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const updated = new Date(Date.now() - 1000);

  const sessionRef = aliceDb.collection("users").doc(ALICE_UID).collection("sessions").doc("sess_01");
  await assertSucceeds(
    sessionRef.set({
      userId: ALICE_UID,
      title: "FastAPI Backend Help",
      lastMessagePreview: "How do I start?",
      messageCount: 1,
      createdAt: created,
      updatedAt: created,
    })
  );

  // List matches repository query
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("sessions").get());

  // Partial update preserving createdAt
  await assertSucceeds(
    sessionRef.update({
      lastMessagePreview: "Here is the code",
      messageCount: 2,
      updatedAt: updated,
    })
  );

  // Reject mutating createdAt or adding ghost field
  await assertFails(
    sessionRef.update({
      createdAt: updated,
      updatedAt: updated,
    })
  );
  await assertFails(
    sessionRef.update({
      isAdmin: true,
      updatedAt: updated,
    })
  );

  // Create message with optional modelName omitted (user message) and present (model message)
  const msg1Ref = sessionRef.collection("messages").doc("msg_01");
  await assertSucceeds(
    msg1Ref.set({
      userId: ALICE_UID,
      sessionId: "sess_01",
      role: "user",
      text: "Show me a FastAPI example",
      hasImage: false,
      createdAt: created,
    })
  );
  const msg2Ref = sessionRef.collection("messages").doc("msg_02");
  await assertSucceeds(
    msg2Ref.set({
      userId: ALICE_UID,
      sessionId: "sess_01",
      role: "model",
      text: "```python\nprint('hi')\n```",
      hasImage: false,
      modelName: "gemini-4-hydrogen",
      createdAt: updated,
    })
  );

  // Messages are immutable on update
  await assertFails(msg1Ref.update({ text: "Tampered" }));

  // Reject invalid role or extra @DocumentId field
  await assertFails(
    sessionRef.collection("messages").doc("msg_03").set({
      id: "msg_03",
      userId: ALICE_UID,
      sessionId: "sess_01",
      role: "user",
      text: "Bad payload",
      hasImage: false,
      createdAt: updated,
    })
  );
  await assertFails(
    sessionRef.collection("messages").doc("msg_04").set({
      userId: ALICE_UID,
      sessionId: "sess_01",
      role: "system",
      text: "Bad role",
      hasImage: false,
      createdAt: updated,
    })
  );

  // Reject future timestamp
  await assertFails(
    sessionRef.collection("messages").doc("msg_05").set({
      userId: ALICE_UID,
      sessionId: "sess_01",
      role: "user",
      text: "Future",
      hasImage: false,
      createdAt: new Date(Date.now() + 60000),
    })
  );

  await assertSucceeds(sessionRef.collection("messages").get());
  await assertSucceeds(msg1Ref.delete());
  await assertSucceeds(sessionRef.delete());
});

test("Cross-user access is denied across all collections", async () => {
  const past = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(BOB_UID).collection("sessions").doc("bob_s").set({
      userId: BOB_UID,
      title: "Bob Private Chat",
      lastMessagePreview: "secret",
      messageCount: 1,
      createdAt: past,
      updatedAt: past,
    });
    await db.collection("users").doc(BOB_UID).collection("snippets").doc("bob_snip").set({
      userId: BOB_UID,
      title: "Bob Snippet",
      language: "python",
      code: "print('secret')",
      favorite: false,
      createdAt: past,
      updatedAt: past,
    });
    await db.collection("users").doc(BOB_UID).collection("guideProgress").doc("step_1").set({
      userId: BOB_UID,
      stepKey: "step_1",
      completed: true,
      updatedAt: past,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("sessions").doc("bob_s").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("sessions").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("snippets").doc("bob_snip").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("snippets").doc("bob_snip").delete());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("guideProgress").doc("step_1").get());
});

test("Snippets and guideProgress enforce strict schema and ownership", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const updated = new Date(Date.now() - 1000);

  const snipRef = aliceDb.collection("users").doc(ALICE_UID).collection("snippets").doc("snip_01");
  await assertSucceeds(
    snipRef.set({
      userId: ALICE_UID,
      title: "FastAPI Endpoint",
      language: "python",
      code: "@app.post('/chat')\nasync def chat(prompt: str):\n    return {'ok': True}",
      description: "Starter chat endpoint",
      favorite: true,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    snipRef.update({
      favorite: false,
      updatedAt: updated,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("snippets").doc("snip_bad").set({
      userId: ALICE_UID,
      title: "",
      language: "python",
      code: "x",
      favorite: false,
      createdAt: created,
      updatedAt: created,
    })
  );
  // Explicit null on optional description rejected (Kotlin strips nulls)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("snippets").doc("snip_null").set({
      userId: ALICE_UID,
      title: "Null Test",
      language: "python",
      code: "x = 1",
      description: null,
      favorite: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Guide progress create & update
  const stepRef = aliceDb.collection("users").doc(ALICE_UID).collection("guideProgress").doc("step_1");
  await assertSucceeds(
    stepRef.set({
      userId: ALICE_UID,
      stepKey: "step_1",
      completed: true,
      notes: "Selected React + FastAPI",
      updatedAt: created,
    })
  );
  await assertSucceeds(
    stepRef.update({
      completed: false,
      updatedAt: updated,
    })
  );
  // Reject mismatched stepKey
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("guideProgress").doc("step_2").set({
      userId: ALICE_UID,
      stepKey: "step_1",
      completed: true,
      updatedAt: created,
    })
  );
});
