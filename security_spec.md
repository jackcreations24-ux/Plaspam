# GwowApp Firestore Security Specification (`security_spec.md`)

## 1. Data Invariants
1. **Strict Multi-Tenant Ownership**: Every document under `/users/{userId}`, `/users/{userId}/posts/{postId}`, and `/users/{userId}/statuses/{statusId}` belongs exclusively to `userId` and requires `request.auth != null && request.auth.uid == userId`.
2. **Immutable Identity & Creation Timestamps**: `userId` and `createdAt` can never be mutated during an `update` operation (`incoming().userId == existing().userId && incoming().createdAt == existing().createdAt`).
3. **Temporal Server Timestamp Enforcement**: `createdAt` and `updatedAt` must be Firestore `timestamp` objects satisfying `<= request.time`.
4. **Strict Key Allowlists & Size Bounds**: Every `create` and `update` operation enforces `.keys().hasOnly(...)` / `affectedKeys().hasOnly(...)` and bounded string lengths via `isValidUserProfile`, `isValidCloudPost`, and `isValidCloudStatus`.

## 2. The "Dirty Dozen" Payloads
1. Unauthenticated read/write to `/users/alice_123` (`auth == null`).
2. Cross-user read by `alice_123` against `/users/bob_456/posts/post_1`.
3. Cross-user write by `alice_123` to `/users/bob_456/statuses/stat_1`.
4. Identity spoofing on create: `alice_123` writes to `/users/alice_123/posts/post_1` with `userId: "bob_456"`.
5. Shadow field injection on create: payload includes unauthorized key `"isAdmin": true`.
6. Shadow field injection on update: payload modifies `"isVerified": true`.
7. Immortal field mutation: update changes `createdAt` or `userId`.
8. Type poisoning: `likesCount` passed as string `"100"` instead of `int`.
9. Boundary overflow: `title` > 200 chars or `content` > 4000 chars.
10. Invalid enum value: `postType` set to `"HACKED_TYPE"`.
11. Future timestamp spoofing: `createdAt` set in the future (`> request.time`).
12. Invalid path ID poisoning: document ID with forbidden characters or > 128 chars.
