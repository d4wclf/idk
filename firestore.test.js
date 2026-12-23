const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_student_1";
const BOB_UID = "bob_other_2";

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

test("Unauthenticated users cannot read or write any Toán 6 Master collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("chapters").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Hacker",
      role: "STUDENT",
      totalExp: 0,
      streakDays: 1,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Authenticated owner can create and partially update profile, chapters, examAttempts, and weaknesses", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const updated = new Date(Date.now() - 1000);

  // 1. UserProfile create & partial update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Minh Anh",
      role: "STUDENT",
      totalExp: 50,
      streakDays: 1,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "MENTOR",
      totalExp: 120,
      mentorPinHash: "a".repeat(64),
      updatedAt: updated,
    })
  );
  // Reject plaintext 4-digit PIN stored in mentorPinHash
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      mentorPinHash: "1234",
      updatedAt: updated,
    })
  );
  // Reject ghost field & future timestamp & createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: updated,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: updated,
      updatedAt: updated,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      totalExp: 200,
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // 2. ChapterProgress create, list, & update (no @DocumentId 'id' field)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("chapters").doc("chapter_3").set({
      userId: ALICE_UID,
      chapterId: 3,
      masteryPercent: 60,
      practiceCorrect: 3,
      practiceAttempted: 5,
      videoMastered: false,
      bestSpeedScore: 140,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("chapters").get()
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("chapters").doc("chapter_3").update({
      masteryPercent: 85,
      videoMastered: true,
      updatedAt: updated,
    })
  );
  // Reject invalid chapterId out of 1..9 or extra 'id' key
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("chapters").doc("chapter_99").set({
      userId: ALICE_UID,
      chapterId: 99,
      masteryPercent: 10,
      practiceCorrect: 0,
      practiceAttempted: 1,
      videoMastered: false,
      bestSpeedScore: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  // 3. ExamAttempt create, list, & mentor score update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("examAttempts").doc("attempt_1").set({
      userId: ALICE_UID,
      examId: "exam_hk1_standard",
      examTitle: "Đề 1: Đề chuẩn Cuối HKI",
      mcqScore: 2.75,
      essayScore: 5.5,
      totalScore: 8.25,
      maxScore: 10.0,
      feedbackSummary: "Làm tốt phần tính hợp lý, cần cẩn thận dấu ngoặc.",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("examAttempts").get()
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("examAttempts").doc("attempt_1").update({
      essayScore: 5.75,
      totalScore: 8.5,
      updatedAt: updated,
    })
  );

  // 4. Weakness create, list, update resolved, & delete
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("weaknesses").doc("weak_c3_1").set({
      userId: ALICE_UID,
      chapterId: 3,
      topicLabel: "Quy tắc dấu ngoặc",
      errorDetail: "Quên đổi dấu số hạng thứ hai khi phá ngoặc có dấu trừ.",
      priorityLevel: "HIGH",
      resolved: false,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("weaknesses").get()
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("weaknesses").doc("weak_c3_1").update({
      priorityLevel: "RESOLVED",
      resolved: true,
      updatedAt: updated,
    })
  );
});

test("Cross-user isolation: Bob cannot read or write Alice's data", async () => {
  const created = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Minh Anh",
      role: "STUDENT",
      totalExp: 100,
      streakDays: 2,
      createdAt: created,
      updatedAt: created,
    });
    await db.collection("users").doc(ALICE_UID).collection("chapters").doc("chapter_1").set({
      userId: ALICE_UID,
      chapterId: 1,
      masteryPercent: 90,
      practiceCorrect: 5,
      practiceAttempted: 5,
      videoMastered: true,
      bestSpeedScore: 200,
      createdAt: created,
      updatedAt: created,
    });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("chapters").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("chapters").doc("chapter_1").update({
      masteryPercent: 0,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("weaknesses").doc("spoof").set({
      userId: ALICE_UID,
      chapterId: 1,
      topicLabel: "Spoof",
      errorDetail: "Spoof",
      priorityLevel: "HIGH",
      resolved: false,
      createdAt: created,
      updatedAt: created,
    })
  );
});
