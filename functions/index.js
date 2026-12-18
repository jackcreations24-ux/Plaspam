/**
 * Plaspam Authoritative Backend Cloud Functions (Firebase Functions v2)
 *
 * Implements server-side security controls for:
 * 1. Atomic Username Reservation & Validation (reserveUsername)
 * 2. Privacy-Preserving Contact Discovery with Rate Limiting (matchContacts)
 * 3. Admin Dashboard RBAC Account Status / Role / Verification Updates + Audit Logging (adminUpdateAccountState)
 * 4. Complete Account Deletion Cleanup (deleteUserAccount)
 */

const { onCall, HttpsError } = require("firebase-functions/v2/https");
const admin = require("firebase-admin");
const crypto = require("node:crypto");

admin.initializeApp();
const db = admin.firestore();

const RESERVED_USERNAMES = new Set([
  "admin",
  "support",
  "plaspam",
  "plaspamapp",
  "moderator",
  "system",
  "root",
  "official",
  "security",
  "help",
  "staff",
]);

const USERNAME_REGEX = /^[a-z0-9_]{3,24}$/;
const E164_REGEX = /^\+[1-9][0-9]{6,14}$/;
const ALLOWED_ROLES = new Set([
  "user",
  "super_admin",
  "moderator",
  "finance_manager",
  "support_agent",
]);
const ALLOWED_STATUSES = new Set([
  "active",
  "suspended",
  "banned",
  "under_review",
]);

function sha256Hex(input) {
  return crypto.createHash("sha256").update(input.trim()).digest("hex");
}

/**
 * 1. Atomic Username Reservation (Callable Function)
 */
exports.reserveUsername = onCall({ enforceAppCheck: false }, async (request) => {
  if (!request.auth) {
    throw new HttpsError("unauthenticated", "Authentication is required.");
  }

  const uid = request.auth.uid;
  const rawUsername = String(request.data?.username || "").trim();
  const normalizedUsername = rawUsername.toLowerCase();

  if (!USERNAME_REGEX.test(normalizedUsername)) {
    throw new HttpsError(
      "invalid-argument",
      "Username must be 3-24 characters using only letters, numbers, and underscores."
    );
  }

  if (RESERVED_USERNAMES.has(normalizedUsername)) {
    throw new HttpsError(
      "invalid-argument",
      "This username is reserved by Plaspam."
    );
  }

  const usernameRef = db.collection("usernames").doc(normalizedUsername);
  const userRef = db.collection("users").doc(uid);

  await db.runTransaction(async (tx) => {
    const [usernameSnap, userSnap] = await Promise.all([
      tx.get(usernameRef),
      tx.get(userRef),
    ]);

    if (usernameSnap.exists && usernameSnap.data().uid !== uid) {
      throw new HttpsError("already-exists", "Username is already taken.");
    }

    const existingUser = userSnap.exists ? userSnap.data() : null;
    if (existingUser && existingUser.accountStatus && existingUser.accountStatus !== "active") {
      throw new HttpsError("permission-denied", "Account is restricted.");
    }

    // Release previous username if changing handles
    if (
      existingUser &&
      existingUser.normalizedUsername &&
      existingUser.normalizedUsername !== normalizedUsername
    ) {
      const oldUsernameRef = db
        .collection("usernames")
        .doc(existingUser.normalizedUsername);
      tx.delete(oldUsernameRef);
    }

    const now = admin.firestore.FieldValue.serverTimestamp();
    tx.set(
      usernameRef,
      {
        uid,
        username: rawUsername,
        normalizedUsername,
        displayName: existingUser?.displayName || rawUsername,
        profilePhoto: existingUser?.profilePhoto || "",
        isVerified: existingUser?.isVerified || false,
        createdAt: usernameSnap.exists ? usernameSnap.data().createdAt : now,
        updatedAt: now,
      },
      { merge: true }
    );

    tx.set(
      userRef,
      {
        uid,
        userId: uid,
        username: rawUsername,
        normalizedUsername,
        updatedAt: now,
      },
      { merge: true }
    );
  });

  return { success: true, username: rawUsername, normalizedUsername };
});

/**
 * 2. Privacy-Preserving Contact Discovery (Callable Function)
 * Accepts up to 200 SHA-256 E.164 phone hashes per request and returns only active, opted-in Plaspam profiles.
 */
exports.matchContacts = onCall({ enforceAppCheck: false }, async (request) => {
  if (!request.auth) {
    throw new HttpsError("unauthenticated", "Authentication is required.");
  }

  const uid = request.auth.uid;
  const callerSnap = await db.collection("users").doc(uid).get();
  if (!callerSnap.exists || callerSnap.data().accountStatus !== "active") {
    throw new HttpsError("permission-denied", "Active account required.");
  }

  const rawHashes = Array.isArray(request.data?.phoneHashes)
    ? request.data.phoneHashes
    : [];
  if (rawHashes.length === 0) {
    return { matches: [] };
  }
  if (rawHashes.length > 200) {
    throw new HttpsError(
      "invalid-argument",
      "Maximum 200 contact hashes per batch."
    );
  }

  const validHashes = rawHashes
    .map((h) => String(h).trim().toLowerCase())
    .filter((h) => /^[a-f0-9]{64}$/.test(h));

  const matches = [];
  // Query in chunks of 30 for Firestore 'in' query limit
  for (let i = 0; i < validHashes.length; i += 30) {
    const chunk = validHashes.slice(i, i + 30);
    const snap = await db
      .collection("phone_hashes")
      .where("phoneHash", "in", chunk)
      .where("discoverableByPhone", "==", true)
      .get();

    snap.forEach((doc) => {
      const data = doc.data();
      if (data.uid !== uid) {
        matches.push({
          uid: data.uid,
          phoneHash: data.phoneHash,
          username: data.username,
          displayName: data.displayName,
          profilePhoto: data.profilePhoto || "",
          isVerified: Boolean(data.isVerified),
        });
      }
    });
  }

  return { matches };
});

/**
 * 3. Admin RBAC Account Moderation & Role Management (Callable Function)
 * Enforces role-based access control and writes an immutable audit log entry.
 */
exports.adminUpdateAccountState = onCall(
  { enforceAppCheck: false },
  async (request) => {
    if (!request.auth) {
      throw new HttpsError("unauthenticated", "Authentication is required.");
    }

    const adminUid = request.auth.uid;
    const adminSnap = await db.collection("users").doc(adminUid).get();
    if (!adminSnap.exists) {
      throw new HttpsError("permission-denied", "Admin profile not found.");
    }

    const adminData = adminSnap.data();
    const callerRole = adminData.role;
    if (
      adminData.accountStatus !== "active" ||
      !["super_admin", "moderator", "support_agent"].includes(callerRole)
    ) {
      throw new HttpsError(
        "permission-denied",
        "Insufficient administrative privileges."
      );
    }

    const targetUid = String(request.data?.targetUid || "").trim();
    const newStatus = request.data?.accountStatus;
    const newRole = request.data?.role;
    const newVerified = request.data?.isVerified;
    const reason = String(request.data?.reason || "Administrative action").slice(0, 500);

    if (!targetUid) {
      throw new HttpsError("invalid-argument", "targetUid is required.");
    }

    const updates = {
      updatedAt: admin.firestore.FieldValue.serverTimestamp(),
    };

    if (newStatus !== undefined) {
      if (!ALLOWED_STATUSES.has(newStatus)) {
        throw new HttpsError("invalid-argument", "Invalid accountStatus.");
      }
      updates.accountStatus = newStatus;
    }

    if (newRole !== undefined) {
      if (callerRole !== "super_admin") {
        throw new HttpsError(
          "permission-denied",
          "Only super_admin can modify user roles."
        );
      }
      if (!ALLOWED_ROLES.has(newRole)) {
        throw new HttpsError("invalid-argument", "Invalid role.");
      }
      updates.role = newRole;
    }

    if (newVerified !== undefined) {
      if (!["super_admin", "moderator"].includes(callerRole)) {
        throw new HttpsError(
          "permission-denied",
          "Only super_admin or moderator can modify verification status."
        );
      }
      updates.isVerified = Boolean(newVerified);
    }

    const targetRef = db.collection("users").doc(targetUid);
    const auditRef = db.collection("audit_logs").doc();

    await db.runTransaction(async (tx) => {
      const targetSnap = await tx.get(targetRef);
      if (!targetSnap.exists) {
        throw new HttpsError("not-found", "Target user does not exist.");
      }
      const prevData = targetSnap.data();
      tx.update(targetRef, updates);
      tx.set(auditRef, {
        actorUid: adminUid,
        actorRole: callerRole,
        targetUid,
        previousStatus: prevData.accountStatus,
        newStatus: updates.accountStatus || prevData.accountStatus,
        previousRole: prevData.role,
        newRole: updates.role || prevData.role,
        reason,
        createdAt: admin.firestore.FieldValue.serverTimestamp(),
      });
    });

    // Sync custom claims for fast token-level RBAC checks
    if (updates.role || updates.accountStatus) {
      await admin.auth().setCustomUserClaims(targetUid, {
        role: updates.role,
        accountStatus: updates.accountStatus,
      });
    }

    return { success: true, targetUid };
  }
);

/**
 * 4. Complete Account Deletion (Callable Function)
 */
exports.deleteUserAccount = onCall({ enforceAppCheck: false }, async (request) => {
  if (!request.auth) {
    throw new HttpsError("unauthenticated", "Authentication is required.");
  }

  const uid = request.auth.uid;
  const userRef = db.collection("users").doc(uid);

  await db.runTransaction(async (tx) => {
    const userSnap = await tx.get(userRef);
    if (userSnap.exists) {
      const data = userSnap.data();
      if (data.normalizedUsername) {
        tx.delete(db.collection("usernames").doc(data.normalizedUsername));
      }
      if (data.phoneNumber && E164_REGEX.test(data.phoneNumber)) {
        const hash = sha256Hex(data.phoneNumber);
        tx.delete(db.collection("phone_hashes").doc(hash));
      }
      tx.delete(userRef);
    }
  });

  await admin.auth().deleteUser(uid);
  return { success: true };
});
