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
    bio: "Plaspam Creator",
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
  await assertFails(unauthDb.collection("usernames").doc("alice_ht").get());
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
    aliceDb.collection("usernames").doc("alice_ht").set({
      uid: ALICE_UID,
      username: "Alice_HT",
      normalizedUsername: "alice_ht",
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
          username: "Alice_HT",
          normalizedUsername: "alice_ht",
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

test("4. Reserved & deceptive brand usernames (plaspam, plaspamapp, prefixes/suffixes) are rejected for normal users, allowed only for super_admin", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID).firestore();
  const now = new Date();

  for (const reserved of [
    "admin",
    "support",
    "plaspam",
    "plaspamapp",
    "plaspam_app",
    "admin_haiti",
    "haiti_official",
    "plaspam_official",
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

  // Active super_admin CAN claim protected brand username 'plaspam'
  await assertSucceeds(
    adminDb.collection("usernames").doc("plaspam").set({
      uid: ADMIN_UID,
      username: "Plaspam",
      normalizedUsername: "plaspam",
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

test("13. Saved contacts subcollection (/users/{uid}/saved_contacts/{contactId}) enforces strict owner-only isolation, schema validation, and immutable createdAt", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  const validContact = {
    contactId: "contact_001",
    ownerUid: ALICE_UID,
    firstName: "Jean",
    lastName: "Baptiste",
    displayName: "Jean Baptiste",
    phoneNumber: "+509 3700 1234",
    countryDialCode: "+509",
    username: "jeanbaptiste",
    bio: "Kontak Plaspam",
    avatarUrl: "",
    syncedToDevice: false,
    createdAt: created,
    updatedAt: created,
  };

  // Unauthenticated client cannot read or write saved contacts
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("saved_contacts").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("saved_contacts")
      .doc("contact_001")
      .set(validContact)
  );

  // Alice can create, read, list, update, and delete her own saved contacts
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("saved_contacts")
      .doc("contact_001")
      .set(validContact)
  );
  // Username-first contact WITHOUT phone number succeeds (phone is optional on Plaspam)
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("saved_contacts")
      .doc("contact_username_only")
      .set({
        ...validContact,
        contactId: "contact_username_only",
        phoneNumber: "",
        countryDialCode: "",
        username: "marie_plaspam",
      })
  );
  // Missing/blank username fails even when phone number is supplied
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("saved_contacts")
      .doc("contact_missing_username")
      .set({
        ...validContact,
        contactId: "contact_missing_username",
        username: "",
      })
  );
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("saved_contacts")
      .doc("contact_001")
      .get()
  );
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("saved_contacts")
      .get()
  );

  // Partial update preserving createdAt succeeds
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("saved_contacts")
      .doc("contact_001")
      .update({
        syncedToDevice: true,
        updatedAt: new Date(Date.now() - 500),
      })
  );

  // Mutating immutable createdAt or injecting unexpected keys fails
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("saved_contacts")
      .doc("contact_001")
      .update({
        createdAt: new Date(Date.now() - 200),
        updatedAt: new Date(Date.now() - 200),
      })
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("saved_contacts")
      .doc("contact_bad_id")
      .set({
        ...validContact,
        contactId: "contact_bad_id",
        id: "contact_bad_id",
      })
  );

  // Bob cannot read, list, update, or delete Alice's saved contacts
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("saved_contacts")
      .doc("contact_001")
      .get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("saved_contacts").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("saved_contacts")
      .doc("contact_001")
      .delete()
  );

  // Alice can delete her own saved contact
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("saved_contacts")
      .doc("contact_001")
      .delete()
  );
});

test("14. Recovery handles (/recovery_handles/{username}) allow single-doc lookup with masked hint only, block listing and raw emails, and enforce owner writes", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  // Raw unmasked email is rejected by rules (must include masked asterisk)
  await assertFails(
    aliceDb.collection("recovery_handles").doc("alice_ht").set({
      uid: ALICE_UID,
      normalizedUsername: "alice_ht",
      maskedEmailHint: "alice.real@gmail.com",
      hasPasswordAuth: true,
      hasGoogleAuth: true,
      updatedAt: now,
    })
  );

  // Owner can register valid masked recovery handle
  await assertSucceeds(
    aliceDb.collection("recovery_handles").doc("alice_ht").set({
      uid: ALICE_UID,
      normalizedUsername: "alice_ht",
      maskedEmailHint: "al***al@g***.com",
      hasPasswordAuth: false,
      hasGoogleAuth: true,
      updatedAt: now,
    })
  );

  // Unauthenticated user can perform single-document point lookup (get) for account recovery
  await assertSucceeds(
    unauthDb.collection("recovery_handles").doc("alice_ht").get()
  );

  // Listing / enumerating recovery_handles is strictly forbidden for everyone
  await assertFails(unauthDb.collection("recovery_handles").get());
  await assertFails(aliceDb.collection("recovery_handles").get());
  await assertFails(bobDb.collection("recovery_handles").get());

  // Owner can update hasPasswordAuth flag; Bob cannot overwrite or delete Alice's handle
  await assertSucceeds(
    aliceDb.collection("recovery_handles").doc("alice_ht").update({
      hasPasswordAuth: true,
      updatedAt: new Date(Date.now() - 200),
    })
  );
  await assertFails(
    bobDb.collection("recovery_handles").doc("alice_ht").set({
      uid: BOB_UID,
      normalizedUsername: "alice_ht",
      maskedEmailHint: "bo***@g***.com",
      hasPasswordAuth: true,
      hasGoogleAuth: true,
      updatedAt: now,
    })
  );
  await assertFails(
    bobDb.collection("recovery_handles").doc("alice_ht").delete()
  );

  // Owner can delete their own recovery handle
  await assertSucceeds(
    aliceDb.collection("recovery_handles").doc("alice_ht").delete()
  );
});

test("15. Public profiles (/public_profiles/{uid}) sync coverUrl & avatarUrl safely with zero PII, allow signed-in reads, and block unauthorized writes or self-verification", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  const validPublicProfile = {
    uid: ALICE_UID,
    username: "alice_plaspam",
    normalizedUsername: "alice_plaspam",
    displayName: "Alice Jean",
    avatarUrl: "https://example.com/alice_avatar.jpg",
    coverUrl: "https://example.com/alice_cover.jpg",
    bio: "Kreyatè Plaspam",
    isVerified: false,
    followersCount: 42,
    followingCount: 18,
    updatedAt: now,
  };

  // Owner can create/update public profile including coverUrl
  await assertSucceeds(
    aliceDb.collection("public_profiles").doc(ALICE_UID).set(validPublicProfile)
  );

  // Authenticated Bob can read Alice's public profile (for Contact Info Sheet cover + avatar sync)
  await assertSucceeds(bobDb.collection("public_profiles").doc(ALICE_UID).get());

  // Unauthenticated client cannot read public_profiles
  await assertFails(unauthDb.collection("public_profiles").doc(ALICE_UID).get());

  // Bob cannot overwrite Alice's public profile
  await assertFails(
    bobDb.collection("public_profiles").doc(ALICE_UID).update({
      coverUrl: "https://evil.example/hijack.jpg",
      updatedAt: now,
    })
  );

  // Attempting to store raw email or phoneNumber in public_profiles is rejected
  await assertFails(
    aliceDb.collection("public_profiles").doc(ALICE_UID).set({
      ...validPublicProfile,
      email: "alice@example.com",
    })
  );

  // Self-verification without verified /users/{uid} record is rejected
  await assertFails(
    aliceDb.collection("public_profiles").doc(ALICE_UID).set({
      ...validPublicProfile,
      isVerified: true,
    })
  );
});

test("16. Personal auto-reply settings (/users/{uid}/messaging_settings/auto_reply) enforce strict owner-only access and 300-char limit", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("messaging_settings")
      .doc("auto_reply")
      .set({
        ownerUid: ALICE_UID,
        enabled: true,
        message: "M ap okipe kounye a, m ap reponn ou talè.",
        updatedAt: now,
      })
  );

  // Owner can read own auto-reply config
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("messaging_settings")
      .doc("auto_reply")
      .get()
  );

  // Bob cannot read or modify Alice's auto-reply config
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("messaging_settings")
      .doc("auto_reply")
      .get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("messaging_settings")
      .doc("auto_reply")
      .set({
        ownerUid: ALICE_UID,
        enabled: false,
        message: "Hijacked",
        updatedAt: now,
      })
  );

  // Over-long message (> 300 chars) is rejected
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("messaging_settings")
      .doc("auto_reply")
      .set({
        ownerUid: ALICE_UID,
        enabled: true,
        message: "x".repeat(301),
        updatedAt: now,
      })
  );
});

test("17. Real user-to-user conversations and messages enforce participant isolation, prevent sender spoofing, and block non-participants", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const eveDb = testEnv.authenticatedContext("eve_999").firestore();
  const created = new Date(Date.now() - 2000);
  const dmId = `dm--${ALICE_UID}--${BOB_UID}`;

  // Participant can read deterministic DM doc even before creation; non-participant cannot
  await assertSucceeds(aliceDb.collection("conversations").doc(dmId).get());
  await assertSucceeds(bobDb.collection("conversations").doc(dmId).get());
  await assertFails(eveDb.collection("conversations").doc(dmId).get());

  // Alice creates conversation with Bob
  const convDoc = {
    conversationId: dmId,
    participantIds: [ALICE_UID, BOB_UID],
    participantNames: { [ALICE_UID]: "Alice Jean", [BOB_UID]: "Bob Pierre" },
    participantUsernames: { [ALICE_UID]: "alice", [BOB_UID]: "bob" },
    participantAvatars: { [ALICE_UID]: "", [BOB_UID]: "" },
    participantCovers: { [ALICE_UID]: "", [BOB_UID]: "" },
    lastMessage: "Bonjou Bob!",
    lastSenderId: ALICE_UID,
    lastMessageType: "TEXT",
    lastMessageAt: created,
    deliveredTimestamps: { [ALICE_UID]: created.getTime() },
    readTimestamps: { [ALICE_UID]: created.getTime() },
    createdAt: created,
    updatedAt: created,
  };
  await assertSucceeds(aliceDb.collection("conversations").doc(dmId).set(convDoc));

  // Alice sends real message to Bob
  await assertSucceeds(
    aliceDb
      .collection("conversations")
      .doc(dmId)
      .collection("messages")
      .doc("msg_001")
      .set({
        messageId: "msg_001",
        conversationId: dmId,
        senderId: ALICE_UID,
        recipientId: BOB_UID,
        text: "Bonjou Bob!",
        mediaUrl: "",
        mediaType: "TEXT",
        isAutoReply: false,
        createdAt: created,
      })
  );

  // Bob can read conversation, list messages, update read timestamp, and send real personal auto-reply as himself
  await assertSucceeds(bobDb.collection("conversations").doc(dmId).get());
  await assertSucceeds(
    bobDb.collection("conversations").doc(dmId).collection("messages").get()
  );
  await assertSucceeds(
    bobDb.collection("conversations").doc(dmId).update({
      readTimestamps: { [ALICE_UID]: created.getTime(), [BOB_UID]: Date.now() },
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    bobDb
      .collection("conversations")
      .doc(dmId)
      .collection("messages")
      .doc("msg_002")
      .set({
        messageId: "msg_002",
        conversationId: dmId,
        senderId: BOB_UID,
        recipientId: ALICE_UID,
        text: "M ap okipe kounye a, m ap reponn ou talè.",
        mediaUrl: "",
        mediaType: "TEXT",
        isAutoReply: true,
        createdAt: new Date(Date.now() - 400),
      })
  );

  // Sender spoofing: Bob CANNOT send a message pretending to be Alice
  await assertFails(
    bobDb
      .collection("conversations")
      .doc(dmId)
      .collection("messages")
      .doc("msg_spoof")
      .set({
        messageId: "msg_spoof",
        conversationId: dmId,
        senderId: ALICE_UID,
        recipientId: BOB_UID,
        text: "Fake message",
        mediaUrl: "",
        mediaType: "TEXT",
        isAutoReply: false,
        createdAt: new Date(Date.now() - 300),
      })
  );

  // Eve (non-participant) cannot read conversation, read messages, or inject a message
  await assertFails(eveDb.collection("conversations").doc(dmId).get());
  await assertFails(
    eveDb.collection("conversations").doc(dmId).collection("messages").get()
  );
  await assertFails(
    eveDb
      .collection("conversations")
      .doc(dmId)
      .collection("messages")
      .doc("msg_eve")
      .set({
        messageId: "msg_eve",
        conversationId: dmId,
        senderId: "eve_999",
        recipientId: ALICE_UID,
        text: "Intruder",
        mediaUrl: "",
        mediaType: "TEXT",
        isAutoReply: false,
        createdAt: new Date(Date.now() - 200),
      })
  );

  // Message tampering (update) is forbidden and non-participant deletion is forbidden
  await assertFails(
    aliceDb
      .collection("conversations")
      .doc(dmId)
      .collection("messages")
      .doc("msg_001")
      .update({ text: "Tampered" })
  );
  await assertFails(eveDb.collection("conversations").doc(dmId).delete());
});

test("18. Follow graph (/follows/{followerUid}--{targetUid}) and atomic followersCount delta on /public_profiles enforce caller identity and prevent self-follow", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  // Seed Bob's public profile with 0 followers
  await assertSucceeds(
    bobDb.collection("public_profiles").doc(BOB_UID).set({
      uid: BOB_UID,
      username: "bob_creator",
      normalizedUsername: "bob_creator",
      displayName: "Bob Pierre",
      avatarUrl: "",
      coverUrl: "",
      bio: "Kreyatè Plaspam",
      isVerified: false,
      followersCount: 0,
      followingCount: 0,
      isOnline: true,
      lastActiveAt: Date.now(),
      updatedAt: now,
    })
  );

  const followDocId = `${ALICE_UID}--${BOB_UID}`;

  // Self-follow is forbidden
  await assertFails(
    aliceDb.collection("follows").doc(`${ALICE_UID}--${ALICE_UID}`).set({
      followerUid: ALICE_UID,
      targetUid: ALICE_UID,
      followerName: "Alice Jean",
      createdAt: now,
    })
  );

  // Spoofed follow document ID is rejected
  await assertFails(
    aliceDb.collection("follows").doc(`${BOB_UID}--${ALICE_UID}`).set({
      followerUid: ALICE_UID,
      targetUid: BOB_UID,
      followerName: "Alice Jean",
      createdAt: now,
    })
  );

  // Direct followersCount manipulation outside batch with follow doc creation fails
  await assertFails(
    aliceDb.collection("public_profiles").doc(BOB_UID).update({
      followersCount: 99,
      updatedAt: now,
    })
  );

  // Valid batched follow creation + atomic +1 followersCount update succeeds
  const followBatch = aliceDb.batch();
  followBatch.set(aliceDb.collection("follows").doc(followDocId), {
    followerUid: ALICE_UID,
    targetUid: BOB_UID,
    followerName: "Alice Jean",
    followerUsername: "alice_ht",
    followerAvatarUrl: "",
    createdAt: now,
  });
  followBatch.update(aliceDb.collection("public_profiles").doc(BOB_UID), {
    followersCount: 1,
    updatedAt: now,
  });
  await assertSucceeds(followBatch.commit());

  // Bob cannot delete Alice's follow edge
  await assertFails(bobDb.collection("follows").doc(followDocId).delete());

  // Valid batched unfollow deletion + atomic -1 followersCount update succeeds
  const unfollowBatch = aliceDb.batch();
  unfollowBatch.delete(aliceDb.collection("follows").doc(followDocId));
  unfollowBatch.update(aliceDb.collection("public_profiles").doc(BOB_UID), {
    followersCount: 0,
    updatedAt: new Date(Date.now() - 200),
  });
  await assertSucceeds(unfollowBatch.commit());
});

test("19. Cloud statuses (/users/{uid}/statuses), reactions, and comments allow real interactions while blocking tampering and private visibility", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  // Alice publishes a public status
  const publicStatusRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("statuses")
    .doc("stat_public_1");

  await assertSucceeds(
    publicStatusRef.set({
      userId: ALICE_UID,
      authorName: "Alice Jean",
      authorUsername: "alice",
      authorAvatarUrl: "",
      authorIsVerified: false,
      title: "Ide Jounen an",
      content: "Travay sou bon pwodwi an tan reyèl!",
      mediaUrl: "",
      mediaType: "TEXT",
      categoryBadge: "Ide Itil",
      privacyAudience: "Piblik",
      durationHours: 24,
      viewsCount: 0,
      likesCount: 0,
      commentsCount: 0,
      reactionsCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Alice also publishes a private "Sèlman mwen" status that Bob cannot read or interact with
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("statuses")
      .doc("stat_private_1")
      .set({
        userId: ALICE_UID,
        content: "Nòt prive",
        mediaType: "TEXT",
        categoryBadge: "Prive",
        privacyAudience: "Sèlman mwen",
        createdAt: now,
        updatedAt: now,
      })
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("statuses")
      .doc("stat_private_1")
      .get()
  );

  // Bob can react to Alice's public status under his own reactorUid and update aggregated counters
  await assertSucceeds(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("statuses")
      .doc("stat_public_1")
      .collection("reactions")
      .doc(BOB_UID)
      .set({
        reactorUid: BOB_UID,
        statusId: "stat_public_1",
        reactorName: "Bob Pierre",
        reactorAvatarUrl: "",
        reactionId: "entertainment_blazing_hype_fire_002",
        isLiked: true,
        updatedAt: now,
      })
  );

  await assertSucceeds(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("statuses")
      .doc("stat_public_1")
      .update({
        likesCount: 1,
        reactionsCount: 1,
        latestReactorUid: BOB_UID,
        latestReactorName: "Bob Pierre",
        latestReactionId: "entertainment_blazing_hype_fire_002",
        updatedAt: new Date(Date.now() - 200),
      })
  );

  // Bob CANNOT alter Alice's status content
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("statuses")
      .doc("stat_public_1")
      .update({
        content: "Hacked status text",
        updatedAt: now,
      })
  );

  // Bob cannot write a reaction claiming Alice's reactorUid
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("statuses")
      .doc("stat_public_1")
      .collection("reactions")
      .doc(ALICE_UID)
      .set({
        reactorUid: ALICE_UID,
        statusId: "stat_public_1",
        reactorName: "Alice",
        reactionId: "love_ruby_red_heart_001",
        isLiked: true,
        updatedAt: now,
      })
  );

  // Bob adds a comment and cannot spoof another author
  await assertSucceeds(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("statuses")
      .doc("stat_public_1")
      .collection("comments")
      .doc("cmt_1")
      .set({
        commentId: "cmt_1",
        statusId: "stat_public_1",
        authorUid: BOB_UID,
        authorName: "Bob Pierre",
        text: "Bèl ide!",
        createdAt: now,
      })
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("statuses")
      .doc("stat_public_1")
      .collection("comments")
      .doc("cmt_spoof")
      .set({
        commentId: "cmt_spoof",
        statusId: "stat_public_1",
        authorUid: ALICE_UID,
        authorName: "Alice",
        text: "Spoofed!",
        createdAt: now,
      })
  );
});

test("20. Notifications (/users/{uid}/notifications) allow sender-verified creation, restrict reads/read-state updates to recipient, and prevent spoofing", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  // Alice sends a valid MESSAGE notification to Bob
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("notifications")
      .doc("notif_msg_1")
      .set({
        notificationId: "notif_msg_1",
        recipientId: BOB_UID,
        senderId: ALICE_UID,
        senderName: "Alice Jean",
        senderAvatarUrl: "",
        title: "Nouvo mesaj",
        message: "Bonjou Bob!",
        type: "MESSAGE",
        targetId: `dm--${ALICE_UID}--${BOB_UID}`,
        isRead: false,
        createdAt: now,
      })
  );

  // Alice cannot read Bob's notifications or mark Bob's notifications as read
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("notifications").get()
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("notifications")
      .doc("notif_msg_1")
      .update({ isRead: true })
  );

  // Alice cannot spoof senderId when creating notification
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("notifications")
      .doc("notif_spoof")
      .set({
        notificationId: "notif_spoof",
        recipientId: BOB_UID,
        senderId: "someone_else",
        title: "Spoof",
        message: "Fake",
        type: "FOLLOW",
        targetId: "someone_else",
        isRead: false,
        createdAt: now,
      })
  );

  // Bob can read and mark his own notification read
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).collection("notifications").get()
  );
  await assertSucceeds(
    bobDb
      .collection("users")
      .doc(BOB_UID)
      .collection("notifications")
      .doc("notif_msg_1")
      .update({ isRead: true })
  );
});

test("21. Conversations support real-time typingTimestamps updates by participants only", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const eveDb = testEnv.authenticatedContext("eve_999").firestore();
  const created = new Date(Date.now() - 2000);
  const dmId = `dm--${ALICE_UID}--${BOB_UID}`;

  await assertSucceeds(
    aliceDb.collection("conversations").doc(dmId).set({
      conversationId: dmId,
      participantIds: [ALICE_UID, BOB_UID],
      lastMessage: "Alo",
      lastSenderId: ALICE_UID,
      lastMessageType: "TEXT",
      lastMessageAt: created,
      typingTimestamps: { [ALICE_UID]: 0 },
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    bobDb.collection("conversations").doc(dmId).update({
      typingTimestamps: { [ALICE_UID]: 0, [BOB_UID]: Date.now() },
      updatedAt: new Date(Date.now() - 100),
    })
  );

  await assertFails(
    eveDb.collection("conversations").doc(dmId).update({
      typingTimestamps: { eve_999: Date.now() },
      updatedAt: new Date(Date.now() - 100),
    })
  );
});

test("22. Per-user conversation_prefs enforce strict owner isolation, schema validation, and reject tampered keys/timestamps", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const dmId = `dm--${ALICE_UID}--${BOB_UID}`;
  const now = new Date(Date.now() - 1000);

  const validPref = {
    ownerUid: ALICE_UID,
    conversationId: dmId,
    pinned: true,
    pinnedAtMs: Date.now() - 500,
    archived: false,
    archivedAtMs: 0,
    muted: true,
    clearedBeforeMs: 0,
    hiddenFromList: false,
    updatedAt: now,
  };

  // Unauthenticated read/write denied
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("conversation_prefs").doc(dmId).set(validPref)
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("conversation_prefs").get()
  );

  // Alice can create, update, list, and delete her own conversation_prefs
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("conversation_prefs").doc(dmId).set(validPref)
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("conversation_prefs").get()
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("conversation_prefs").doc(dmId).update({
      archived: true,
      archivedAtMs: Date.now() - 200,
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Bob cannot read, modify, or delete Alice's conversation_prefs
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("conversation_prefs").doc(dmId).get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("conversation_prefs").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("conversation_prefs").doc(dmId).set({
      ...validPref,
      ownerUid: BOB_UID,
    })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("conversation_prefs").doc(dmId).delete()
  );

  // Ghost field and future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("conversation_prefs").doc(dmId).set({
      ...validPref,
      ghostField: "bad",
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("conversation_prefs").doc(dmId).set({
      ...validPref,
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("conversation_prefs").doc(dmId).delete()
  );
});

test("23. Bilateral conversation reset allows verified participants to delete messages and conversation, while blocking outsiders", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const eveDb = testEnv.authenticatedContext("eve_999").firestore();
  const created = new Date(Date.now() - 3000);
  const dmId = `dm--${ALICE_UID}--${BOB_UID}`;

  // Alice creates conversation and message; Bob replies with a message
  await assertSucceeds(
    aliceDb.collection("conversations").doc(dmId).set({
      conversationId: dmId,
      participantIds: [ALICE_UID, BOB_UID],
      lastMessage: "Bonjou Bob",
      lastSenderId: ALICE_UID,
      lastMessageType: "TEXT",
      lastMessageAt: created,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("conversations").doc(dmId).collection("messages").doc("msg_a1").set({
      messageId: "msg_a1",
      conversationId: dmId,
      senderId: ALICE_UID,
      recipientId: BOB_UID,
      text: "Bonjou Bob",
      mediaUrl: "",
      mediaType: "TEXT",
      isAutoReply: false,
      createdAt: created,
    })
  );
  await assertSucceeds(
    bobDb.collection("conversations").doc(dmId).collection("messages").doc("msg_b1").set({
      messageId: "msg_b1",
      conversationId: dmId,
      senderId: BOB_UID,
      recipientId: ALICE_UID,
      text: "Bonjou Alice",
      mediaUrl: "",
      mediaType: "TEXT",
      isAutoReply: false,
      createdAt: new Date(Date.now() - 2000),
    })
  );

  // Outsider Eve cannot delete messages or conversation
  await assertFails(
    eveDb.collection("conversations").doc(dmId).collection("messages").doc("msg_a1").delete()
  );
  await assertFails(
    eveDb.collection("conversations").doc(dmId).delete()
  );

  // Participant Alice can delete both her own and Bob's messages, then delete the conversation for bilateral reset
  await assertSucceeds(
    aliceDb.collection("conversations").doc(dmId).collection("messages").doc("msg_a1").delete()
  );
  await assertSucceeds(
    aliceDb.collection("conversations").doc(dmId).collection("messages").doc("msg_b1").delete()
  );
  await assertSucceeds(
    aliceDb.collection("conversations").doc(dmId).delete()
  );
});

test("24. Compressed JPEG Data URIs (up to 200000 chars) are accepted on users, public_profiles, saved_contacts, and follows while >200000 chars are rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 1000);
  const avatarDataUri = "data:image/jpeg;base64," + "A".repeat(45000);
  const coverDataUri = "data:image/jpeg;base64," + "B".repeat(120000);
  const oversizedUri = "data:image/jpeg;base64," + "C".repeat(200001);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .set(
        buildValidUserDoc(ALICE_UID, {
          profilePhoto: avatarDataUri,
          avatarUrl: avatarDataUri,
          coverUrl: coverDataUri,
        })
      )
  );

  await assertSucceeds(
    aliceDb.collection("public_profiles").doc(ALICE_UID).set({
      uid: ALICE_UID,
      username: "alice_sync",
      normalizedUsername: "alice_sync",
      displayName: "Alice Jean",
      avatarUrl: avatarDataUri,
      coverUrl: coverDataUri,
      bio: "Cross-device Plaspam profile",
      isVerified: false,
      followersCount: 1,
      followingCount: 1,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("saved_contacts")
      .doc("contact_data_uri")
      .set({
        contactId: "contact_data_uri",
        ownerUid: ALICE_UID,
        firstName: "Marc",
        lastName: "Pierre",
        displayName: "Marc Pierre",
        phoneNumber: "+50937000000",
        countryDialCode: "+509",
        username: "marc_pierre",
        bio: "Kontak Plaspam",
        avatarUrl: avatarDataUri,
        syncedToDevice: false,
        createdAt: now,
        updatedAt: now,
      })
  );

  await assertFails(
    aliceDb.collection("public_profiles").doc(ALICE_UID).update({
      coverUrl: oversizedUri,
      updatedAt: new Date(Date.now() - 200),
    })
  );
});







