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
const ADMIN_UID = "admin_789";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function buildValidUserDoc(uid, overrides = {}) {
  const now = new Date();
  const uname = overrides.username || `user_${uid}`;
  return {
    uid,
    userId: uid,
    phoneNumber: "+50937123456",
    phoneVerified: true,
    username: uname,
    normalizedUsername: uname.toLowerCase(),
    displayName: "Alice Jean",
    name: "Alice Jean",
    profilePhoto: "https://example.com/alice.jpg",
    avatarUrl: "https://example.com/alice.jpg",
    bio: "GwowApp Creator",
    accountStatus: "active",
    role: "user",
    isVerified: false,
    onboardingCompleted: true,
    privacySettings: {
      discoverableByPhone: true,
      showPhoneNumber: false,
    },
    followersCount: 10,
    followingCount: 5,
    createdAt: now,
    updatedAt: now,
    lastLoginAt: now,
    ...overrides,
  };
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

test("1. Unauthenticated user cannot read or write users, usernames, phone_hashes, or posts", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("usernames").doc("alice_gwow").get());
  await assertFails(
    unauthDb
      .collection("phone_hashes")
      .doc("a".repeat(64))
      .get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("posts").get()
  );
});

test("2. Authenticated user can create valid phone-verified identity and reserve unique username", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date();

  await assertSucceeds(
    aliceDb.collection("usernames").doc("alice_gwow").set({
      uid: ALICE_UID,
      username: "Alice_Gwow",
      normalizedUsername: "alice_gwow",
      displayName: "Alice Jean",
      profilePhoto: "",
      isVerified: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .set(
        buildValidUserDoc(ALICE_UID, {
          username: "Alice_Gwow",
          normalizedUsername: "alice_gwow",
        })
      )
  );
});

test("3. Duplicate username and case-insensitive collision are rejected by Firestore rules", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date();

  await assertSucceeds(
    aliceDb.collection("usernames").doc("sarah_tech").set({
      uid: ALICE_UID,
      username: "Sarah_Tech",
      normalizedUsername: "sarah_tech",
      createdAt: now,
    })
  );

  // Bob attempts to claim the same normalized username
  await assertFails(
    bobDb.collection("usernames").doc("sarah_tech").set({
      uid: BOB_UID,
      username: "sarah_tech",
      normalizedUsername: "sarah_tech",
      createdAt: now,
    })
  );

  // Bob attempts to overwrite or delete Alice's username
  await assertFails(bobDb.collection("usernames").doc("sarah_tech").delete());
});

test("4. Reserved & deceptive brand usernames (gwowapp, growapp, growap, gwowap, gwowup, prefixes/suffixes) are rejected for normal users, allowed only for super_admin", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID).firestore();
  const now = new Date();

  for (const reserved of [
    "admin",
    "support",
    "gwowapp",
    "growapp",
    "growap",
    "gwowap",
    "gwowup",
    "grow_app",
    "gwow_up",
    "admin_haiti",
    "haiti_official",
    "gwow_official",
    "moderator",
    "system",
  ]) {
    await assertFails(
      aliceDb.collection("usernames").doc(reserved).set({
        uid: ALICE_UID,
        username: reserved,
        normalizedUsername: reserved,
        createdAt: now,
      })
    );
  }

  // Invalid characters (spaces / symbols) or too short (< 3 chars)
  await assertFails(
    aliceDb.collection("usernames").doc("ab").set({
      uid: ALICE_UID,
      username: "ab",
      normalizedUsername: "ab",
      createdAt: now,
    })
  );

  // Seed active super_admin in users collection
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context
      .firestore()
      .collection("users")
      .doc(ADMIN_UID)
      .set(
        buildValidUserDoc(ADMIN_UID, {
          role: "super_admin",
          accountStatus: "active",
        })
      );
  });

  // Active super_admin CAN claim protected brand username 'gwowapp'
  await assertSucceeds(
    adminDb.collection("usernames").doc("gwowapp").set({
      uid: ADMIN_UID,
      username: "GwowApp",
      normalizedUsername: "gwowapp",
      createdAt: now,
    })
  );
});

test("5. Privilege escalation (modifying role, accountStatus, or isVerified) is rejected on create and update", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  // Attempt to create user with super_admin role
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .set(buildValidUserDoc(ALICE_UID, { role: "super_admin" }))
  );

  // Attempt to create user with isVerified = true
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .set(buildValidUserDoc(ALICE_UID, { isVerified: true }))
  );

  // Create valid normal user first
  const initialDoc = buildValidUserDoc(ALICE_UID);
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(initialDoc)
  );

  // Attempt to escalate role on update
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .update({ role: "moderator", updatedAt: new Date() })
  );

  // Attempt to self-verify badge on update
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .update({ isVerified: true, updatedAt: new Date() })
  );

  // Attempt to modify accountStatus on update
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .update({ accountStatus: "suspended", updatedAt: new Date() })
  );
});

test("6. Cross-user privacy: Bob cannot read Alice's private user doc unless showPhoneNumber is true", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  // Default showPhoneNumber is false
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(buildValidUserDoc(ALICE_UID))
  );

  // Bob cannot read Alice's private user document containing her phoneNumber
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());

  // Bob cannot modify Alice's profile
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .update({ bio: "Hacked by Bob", updatedAt: new Date() })
  );

  // When Alice explicitly enables showPhoneNumber = true, Bob can read her profile
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      privacySettings: {
        discoverableByPhone: true,
        showPhoneNumber: true,
      },
      updatedAt: new Date(),
    })
  );
  await assertSucceeds(bobDb.collection("users").doc(ALICE_UID).get());
});

test("7. Suspended or banned accounts cannot update their profile", async () => {
  const now = new Date();
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context
      .firestore()
      .collection("users")
      .doc(ALICE_UID)
      .set(
        buildValidUserDoc(ALICE_UID, {
          accountStatus: "suspended",
          createdAt: now,
          updatedAt: now,
          lastLoginAt: now,
        })
      );
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  // Owner can still read their own document to see restriction status
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());
  // But suspended user cannot update their profile
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .update({ bio: "Trying to update while suspended", updatedAt: new Date() })
  );
});

test("8. Audit logs are strictly read-only for active Admins and forbidden for client writes", async () => {
  const now = new Date();
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db
      .collection("users")
      .doc(ADMIN_UID)
      .set(
        buildValidUserDoc(ADMIN_UID, {
          role: "super_admin",
          accountStatus: "active",
        })
      );
    await db
      .collection("users")
      .doc(ALICE_UID)
      .set(buildValidUserDoc(ALICE_UID, { role: "user" }));
    await db.collection("audit_logs").doc("log_1").set({
      actorUid: ADMIN_UID,
      targetUid: ALICE_UID,
      reason: "Security review",
      createdAt: now,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID).firestore();

  // Normal user cannot read audit logs
  await assertFails(aliceDb.collection("audit_logs").doc("log_1").get());
  // Active super_admin can read audit logs
  await assertSucceeds(adminDb.collection("audit_logs").doc("log_1").get());
  // Even super_admin cannot forge audit logs from client (Cloud Functions only)
  await assertFails(
    adminDb.collection("audit_logs").doc("log_2").set({
      actorUid: ADMIN_UID,
      targetUid: BOB_UID,
      reason: "Client forged log",
      createdAt: new Date(),
    })
  );
});

test("9. Standard user can change username at most 2 times per month tracked via lastUsernameChange", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(
      buildValidUserDoc(ALICE_UID, {
        username: "alice_one",
        normalizedUsername: "alice_one",
        usernameChangeCountMonth: 0,
      })
    )
  );

  // Change #1 this month -> succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      username: "alice_two",
      normalizedUsername: "alice_two",
      lastUsernameChange: now,
      usernameChangeCountMonth: 1,
      updatedAt: now,
    })
  );

  // Change #2 this month -> succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      username: "alice_three",
      normalizedUsername: "alice_three",
      lastUsernameChange: now,
      usernameChangeCountMonth: 2,
      updatedAt: now,
    })
  );

  // Change #3 within same 30-day window -> rejected by Firestore rules
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      username: "alice_four",
      normalizedUsername: "alice_four",
      lastUsernameChange: now,
      usernameChangeCountMonth: 2,
      updatedAt: now,
    })
  );
});

test("10. Privacy settings support email/phone visibility and activity status audience controls and reject invalid values", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(
      buildValidUserDoc(ALICE_UID, {
        username: "alice_priv",
        normalizedUsername: "alice_priv",
        privacySettings: {
          discoverableByPhone: false,
          showPhoneNumber: true,
          showEmail: true,
          emailVisibility: "EVERYONE",
          phoneVisibility: "FOLLOWERS",
          showActivityStatus: true,
          activityStatusVisibility: "FOLLOWERS",
          showLastSeen: false,
          showBioAndDetails: true,
        },
      })
    )
  );

  // Updating privacy settings with valid audience values succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      privacySettings: {
        discoverableByPhone: false,
        showPhoneNumber: false,
        showEmail: false,
        emailVisibility: "ONLY_ME",
        phoneVisibility: "ONLY_ME",
        showActivityStatus: false,
        activityStatusVisibility: "NOBODY",
        showLastSeen: false,
        showBioAndDetails: false,
      },
      updatedAt: now,
    })
  );

  // Invalid activityStatusVisibility value is rejected by rules
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      privacySettings: {
        discoverableByPhone: false,
        showPhoneNumber: false,
        showEmail: false,
        emailVisibility: "ONLY_ME",
        phoneVisibility: "ONLY_ME",
        showActivityStatus: true,
        activityStatusVisibility: "PUBLIC_INVALID",
        showLastSeen: false,
        showBioAndDetails: true,
      },
      updatedAt: now,
    })
  );
});

test("11. Block and Report user rules enforce ownership, prevent self-block/self-report, and validate report schema", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date();

  // Alice blocks Bob in her own subcollection
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("blocked_users")
      .doc(BOB_UID)
      .set({
        blockerUid: ALICE_UID,
        blockedUid: BOB_UID,
        blockedUsername: "bob_creator",
        blockedDisplayName: "Bob Creator",
        blockedAvatarUrl: "https://example.com/bob.jpg",
        reason: "SPAM",
        createdAt: now,
        updatedAt: now,
      })
  );

  // Alice can read her own blocked users list
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("blocked_users")
      .doc(BOB_UID)
      .get()
  );

  // Bob CANNOT read or modify Alice's blocked_users list
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("blocked_users")
      .doc(BOB_UID)
      .get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("blocked_users")
      .doc(BOB_UID)
      .delete()
  );

  // Self-blocking is rejected by security rules
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("blocked_users")
      .doc(ALICE_UID)
      .set({
        blockerUid: ALICE_UID,
        blockedUid: ALICE_UID,
        blockedUsername: "alice_self",
        blockedDisplayName: "Alice",
        blockedAvatarUrl: "",
        reason: "SPAM",
        createdAt: now,
        updatedAt: now,
      })
  );

  // Alice unblocks Bob
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("blocked_users")
      .doc(BOB_UID)
      .delete()
  );

  // Alice submits a valid moderation report against Bob
  const reportId = "rep_alice_bob_01";
  await assertSucceeds(
    aliceDb
      .collection("user_reports")
      .doc(reportId)
      .set({
        reportId: reportId,
        reporterUid: ALICE_UID,
        reportedUid: BOB_UID,
        reportedUsername: "bob_creator",
        reportedDisplayName: "Bob Creator",
        reason: "harassment",
        details: "Sa se yon siyale pou tès sekirite.",
        status: "pending",
        alsoBlocked: true,
        createdAt: now,
        updatedAt: now,
      })
  );

  // Alice can read her own submitted report, but Bob cannot read it
  await assertSucceeds(aliceDb.collection("user_reports").doc(reportId).get());
  await assertFails(bobDb.collection("user_reports").doc(reportId).get());

  // Regular user cannot update or delete a submitted report
  await assertFails(
    aliceDb.collection("user_reports").doc(reportId).update({
      status: "resolved",
      updatedAt: now,
    })
  );
  await assertFails(aliceDb.collection("user_reports").doc(reportId).delete());

  // Self-reporting or invalid reason is rejected
  await assertFails(
    aliceDb
      .collection("user_reports")
      .doc("rep_self_invalid")
      .set({
        reportId: "rep_self_invalid",
        reporterUid: ALICE_UID,
        reportedUid: ALICE_UID,
        reportedUsername: "alice",
        reportedDisplayName: "Alice",
        reason: "harassment",
        details: "Self report",
        status: "pending",
        alsoBlocked: false,
        createdAt: now,
        updatedAt: now,
      })
  );
});

test("12. Dynamic Feature Module Registry (feature_modules) allows authenticated reads, enforces admin-only create/update, and super_admin-only delete", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db
      .collection("users")
      .doc(ALICE_UID)
      .set(buildValidUserDoc(ALICE_UID, { role: "user", accountStatus: "active" }));
    await db
      .collection("users")
      .doc(ADMIN_UID)
      .set(
        buildValidUserDoc(ADMIN_UID, {
          role: "super_admin",
          accountStatus: "active",
        })
      );
  });

  const validFeaturePayload = {
    moduleId: "feature_live_rooms",
    title: "Live Rooms & Battles",
    subtitle: "Sal dirèk, batay kreyatè ak kado 3D an tan reyèl",
    category: "SOCIAL_COMMUNICATION",
    placement: "TOP_BAR",
    actionType: "NATIVE_ROUTE",
    iconKey: "live",
    badgeText: "LIVE",
    enabled: true,
    minRole: "user",
    rolloutPercentage: 100,
    sortOrder: 10,
    configJson: '{"allowBattles":true}',
    updatedByUid: ADMIN_UID,
    createdAt: now,
    updatedAt: now,
  };

  // Normal user cannot register or overwrite a feature module in Firestore
  await assertFails(
    aliceDb
      .collection("feature_modules")
      .doc("feature_live_rooms")
      .set({
        ...validFeaturePayload,
        updatedByUid: ALICE_UID,
      })
  );

  // Active SuperAdmin/Admin can create a valid feature module config
  await assertSucceeds(
    adminDb
      .collection("feature_modules")
      .doc("feature_live_rooms")
      .set(validFeaturePayload)
  );

  // Authenticated user can read and list feature_modules to configure the app Registry
  await assertSucceeds(
    aliceDb.collection("feature_modules").doc("feature_live_rooms").get()
  );
  await assertSucceeds(aliceDb.collection("feature_modules").get());

  // Unauthenticated client cannot read feature_modules
  await assertFails(
    unauthDb.collection("feature_modules").doc("feature_live_rooms").get()
  );

  // Active Admin can toggle enabled = false via update while preserving createdAt
  const later = new Date(Date.now() - 500);
  await assertSucceeds(
    adminDb
      .collection("feature_modules")
      .doc("feature_live_rooms")
      .update({
        enabled: false,
        updatedByUid: ADMIN_UID,
        updatedAt: later,
      })
  );

  // Invalid category or rolloutPercentage > 100 is rejected
  await assertFails(
    adminDb
      .collection("feature_modules")
      .doc("feature_live_rooms")
      .update({
        rolloutPercentage: 150,
        updatedByUid: ADMIN_UID,
        updatedAt: later,
      })
  );

  // Normal user cannot delete a feature module, SuperAdmin can
  await assertFails(
    aliceDb.collection("feature_modules").doc("feature_live_rooms").delete()
  );
  await assertSucceeds(
    adminDb.collection("feature_modules").doc("feature_live_rooms").delete()
  );
});



