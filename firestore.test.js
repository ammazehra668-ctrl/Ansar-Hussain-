const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_uid_001";
const ADMIN_EMAIL = "ansarh265@gmail.com";
const STUDENT_UID = "student_alice_123";
const OTHER_STUDENT_UID = "student_bob_456";
const TEACHER_UID = "teacher_qari_789";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function adminContext() {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  });
}

function unverifiedAdminSpoofContext() {
  return testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  });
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

test("Unauthenticated user cannot read or write any academy collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("teachers").where("visibility", "==", "public_directory").get());
  await assertFails(unauthDb.collection("enrollments").where("studentUid", "==", STUDENT_UID).get());
  await assertFails(unauthDb.collection("classes").where("participantUids", "array-contains", STUDENT_UID).get());
  await assertFails(unauthDb.collection("announcements").where("visibility", "==", "academy_public").get());
  await assertFails(
    unauthDb.collection("users").doc(STUDENT_UID).set({
      userId: STUDENT_UID,
      displayName: "Zainab Ali",
      country: "United Kingdom",
      timezone: "Europe/London",
      role: "student",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Email spoofing with email_verified=false is rejected for admin operations", async () => {
  const spoofDb = unverifiedAdminSpoofContext().firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(
    spoofDb.collection("announcements").doc("ann_1").set({
      title: "Fake Announcement",
      message: "Should be blocked",
      category: "General",
      visibility: "academy_public",
      authorUid: "spoof_uid",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(spoofDb.collection("enrollments").get());
});

test("User profile: owner can create student profile but cannot self-escalate role or spoof id", async () => {
  const studentDb = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const now = new Date(Date.now() - 5000);

  // Reject self-assigned admin role
  await assertFails(
    studentDb.collection("users").doc(STUDENT_UID).set({
      userId: STUDENT_UID,
      displayName: "Hassan Raza",
      country: "Canada",
      timezone: "America/Toronto",
      role: "admin",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reject ghost `id` field
  await assertFails(
    studentDb.collection("users").doc(STUDENT_UID).set({
      id: STUDENT_UID,
      userId: STUDENT_UID,
      displayName: "Hassan Raza",
      country: "Canada",
      timezone: "America/Toronto",
      role: "student",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Valid create
  await assertSucceeds(
    studentDb.collection("users").doc(STUDENT_UID).set({
      userId: STUDENT_UID,
      displayName: "Hassan Raza",
      country: "Canada",
      timezone: "America/Toronto",
      role: "student",
      preferredCourse: "Tajweed & Qirat",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Partial update allowed fields
  await assertSucceeds(
    studentDb.collection("users").doc(STUDENT_UID).update({
      country: "USA",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject user changing their own role
  await assertFails(
    studentDb.collection("users").doc(STUDENT_UID).update({
      role: "admin",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Other user cannot read PII profile
  const otherDb = testEnv.authenticatedContext(OTHER_STUDENT_UID).firestore();
  await assertFails(otherDb.collection("users").doc(STUDENT_UID).get());
});

test("User bookmarks subcollection: isolated per user with valid Kotlin-aligned payloads", async () => {
  const studentDb = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const otherDb = testEnv.authenticatedContext(OTHER_STUDENT_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    studentDb.collection("users").doc(STUDENT_UID).collection("bookmarks").doc("bm_1").set({
      userId: STUDENT_UID,
      itemType: "quran",
      refKey: "surah_36_1",
      title: "Surah Yaseen - Ayah 1",
      subtitle: "Ya-Sin",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    studentDb.collection("users").doc(STUDENT_UID).collection("bookmarks").get()
  );

  await assertFails(
    otherDb.collection("users").doc(STUDENT_UID).collection("bookmarks").get()
  );
});

test("Enrollments: student submits pending trial, cannot self-approve, admin assigns teacher", async () => {
  const studentDb = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const otherDb = testEnv.authenticatedContext(OTHER_STUDENT_UID).firestore();
  const adminDb = adminContext().firestore();
  const now = new Date(Date.now() - 3000);

  // Student cannot submit pre-approved enrollment
  await assertFails(
    studentDb.collection("enrollments").doc("enr_bad").set({
      studentUid: STUDENT_UID,
      studentName: "Fatima Zahra",
      studentAge: 10,
      country: "UK",
      timezone: "Europe/London",
      courseName: "Noorani Qaida",
      preferredDays: "Mon, Wed, Fri",
      preferredTime: "17:00 GMT",
      contactHandle: "WhatsApp +44 7700 900077",
      status: "approved",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Valid pending enrollment
  await assertSucceeds(
    studentDb.collection("enrollments").doc("enr_1").set({
      studentUid: STUDENT_UID,
      studentName: "Fatima Zahra",
      studentAge: 10,
      country: "UK",
      timezone: "Europe/London",
      courseName: "Noorani Qaida",
      preferredDays: "Mon, Wed, Fri",
      preferredTime: "17:00 GMT",
      contactHandle: "WhatsApp +44 7700 900077",
      notes: "Beginner level",
      status: "pending",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Student scoped query succeeds; unfiltered query fails
  await assertSucceeds(
    studentDb.collection("enrollments").where("studentUid", "==", STUDENT_UID).get()
  );
  await assertFails(studentDb.collection("enrollments").get());
  await assertFails(
    otherDb.collection("enrollments").doc("enr_1").get()
  );

  // Admin lists all and approves + assigns teacher
  await assertSucceeds(adminDb.collection("enrollments").get());
  await assertSucceeds(
    adminDb.collection("enrollments").doc("enr_1").update({
      status: "approved",
      assignedTeacherUid: TEACHER_UID,
      assignedTeacherName: "Maulana Qari Sadiq",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Teachers, Classes, Progress, and Announcements: role isolation and query alignment", async () => {
  const adminDb = adminContext().firestore();
  const studentDb = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const teacherDb = testEnv.authenticatedContext(TEACHER_UID).firestore();
  const otherDb = testEnv.authenticatedContext(OTHER_STUDENT_UID).firestore();
  const now = new Date(Date.now() - 4000);

  // Admin creates teacher profile keyed by TEACHER_UID
  await assertSucceeds(
    adminDb.collection("teachers").doc(TEACHER_UID).set({
      name: "Qari Syed Baqir",
      title: "Senior Qari & Shia Fiqh Instructor",
      specialties: ["Tajweed", "Hifz", "Shia Fiqh"],
      languages: ["Urdu", "English", "Arabic"],
      timezone: "Asia/Karachi (PKT)",
      experienceYears: 12,
      bio: "Experienced international Quran & Ahlulbayt studies teacher.",
      linkedUid: TEACHER_UID,
      visibility: "public_directory",
      createdByUid: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Student can list public_directory teachers with matching filter, not unfiltered
  await assertSucceeds(
    studentDb.collection("teachers").where("visibility", "==", "public_directory").get()
  );
  await assertFails(studentDb.collection("teachers").get());
  await assertFails(
    studentDb.collection("teachers").doc(TEACHER_UID).update({ bio: "Hacked" })
  );

  // Admin schedules online class
  await assertSucceeds(
    adminDb.collection("classes").doc("cls_1").set({
      title: "Surah Yaseen & Tajweed",
      courseName: "Tajweed & Qirat",
      studentUid: STUDENT_UID,
      studentName: "Fatima Zahra",
      teacherUid: TEACHER_UID,
      teacherName: "Qari Syed Baqir",
      participantUids: [STUDENT_UID, TEACHER_UID],
      scheduleDay: "Mon / Wed / Fri",
      scheduleTimeUtc: "17:00 UTC",
      meetingUrl: "https://meet.google.com/alsadiq-class",
      currentLesson: "Madd Lazim & Idgham",
      status: "scheduled",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Student & Teacher can list own classes via array-contains
  await assertSucceeds(
    studentDb.collection("classes").where("participantUids", "array-contains", STUDENT_UID).get()
  );
  await assertSucceeds(
    teacherDb.collection("classes").where("participantUids", "array-contains", TEACHER_UID).get()
  );
  await assertFails(
    otherDb.collection("classes").where("participantUids", "array-contains", STUDENT_UID).get()
  );

  // Teacher updates lesson note on assigned class
  await assertSucceeds(
    teacherDb.collection("classes").doc("cls_1").update({
      currentLesson: "Surah Al-Mulk Ayah 1-10",
      status: "live",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Teacher writes progress report; student cannot fake a progress report
  await assertFails(
    studentDb.collection("progress").doc("prog_fake").set({
      studentUid: STUDENT_UID,
      studentName: "Fatima Zahra",
      teacherUid: STUDENT_UID,
      teacherName: "Self",
      participantUids: [STUDENT_UID],
      surahOrLesson: "Fake 100%",
      tajweedScore: 100,
      memorizationNote: "Self graded",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    teacherDb.collection("progress").doc("prog_1").set({
      studentUid: STUDENT_UID,
      studentName: "Fatima Zahra",
      teacherUid: TEACHER_UID,
      teacherName: "Qari Syed Baqir",
      participantUids: [STUDENT_UID, TEACHER_UID],
      surahOrLesson: "Surah Al-Mulk (1-10)",
      tajweedScore: 94,
      memorizationNote: "Very clear Makharij and smooth Ghunnah.",
      homework: "Revise Ayah 11-15 with slow Tarteel",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Student reads own progress
  await assertSucceeds(
    studentDb.collection("progress").where("participantUids", "array-contains", STUDENT_UID).get()
  );

  // Admin creates announcement; student reads with visibility filter
  await assertSucceeds(
    adminDb.collection("announcements").doc("ann_1").set({
      title: "Shaban & Ramadan Admissions Open",
      message: "New international batches for USA, UK, Canada, and Europe.",
      category: "Admissions",
      visibility: "academy_public",
      authorUid: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    studentDb.collection("announcements").where("visibility", "==", "academy_public").get()
  );
  await assertFails(studentDb.collection("announcements").get());
});
