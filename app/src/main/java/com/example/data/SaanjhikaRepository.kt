package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class SaanjhikaRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUid(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to continue.")

    private fun <T> Flow<T>.logAndRethrow(op: OperationType, path: String, expectedUid: String): Flow<T> =
        catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            val toLog = fsError ?: (error as? Exception)
            if (toLog != null && auth.currentUser?.uid == expectedUid) {
                handleFirestoreError(toLog, op, path)
            }
            throw error
        }

    // ---- Real-time Observations ----

    fun observeVisibleProfiles(): Flow<List<PublicProfile>> = flow {
        val uid = requireUid()
        val path = "profiles"
        emitAll(
            db.collection(path)
                .whereEqualTo("visibility", "VISIBLE")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        PublicProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .logAndRethrow(OperationType.LIST, path, uid)
        )
    }

    fun observeMyProfile(userId: String): Flow<PublicProfile?> = flow {
        val uid = requireUid()
        check(uid == userId) { "Session mismatch" }
        val path = "profiles/$userId"
        emitAll(
            db.collection("profiles").document(userId)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(
                            PublicProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .logAndRethrow(OperationType.GET, path, uid)
        )
    }

    fun observeMyContact(userId: String): Flow<ContactInfo?> = flow {
        val uid = requireUid()
        check(uid == userId) { "Session mismatch" }
        val path = "users/$userId/private/contact"
        emitAll(
            db.collection("users").document(userId)
                .collection("private").document("contact")
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(
                            ContactInfo::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .logAndRethrow(OperationType.GET, path, uid)
        )
    }

    fun observeMyAccount(userId: String): Flow<AccountSubscription?> = flow {
        val uid = requireUid()
        check(uid == userId) { "Session mismatch" }
        val path = "users/$userId/private/account"
        emitAll(
            db.collection("users").document(userId)
                .collection("private").document("account")
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(
                            AccountSubscription::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .logAndRethrow(OperationType.GET, path, uid)
        )
    }

    fun observeShortlist(userId: String): Flow<List<ShortlistItem>> = flow {
        val uid = requireUid()
        check(uid == userId) { "Session mismatch" }
        val path = "users/$userId/shortlist"
        emitAll(
            db.collection("users").document(userId).collection("shortlist")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        ShortlistItem::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .logAndRethrow(OperationType.LIST, path, uid)
        )
    }

    fun observeMyInterests(userId: String): Flow<List<InterestRequest>> = flow {
        val uid = requireUid()
        check(uid == userId) { "Session mismatch" }
        val path = "interests"
        emitAll(
            db.collection(path)
                .whereArrayContains("memberUids", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        InterestRequest::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .logAndRethrow(OperationType.LIST, path, uid)
        )
    }

    suspend fun fetchPeerSharedContact(ownerUid: String, myUid: String): Result<SharedContact?> {
        val path = "users/$ownerUid/shared_contacts/$myUid"
        return try {
            val uid = requireUid()
            check(uid == myUid) { "Session mismatch" }
            val snap = db.collection("users").document(ownerUid)
                .collection("shared_contacts").document(myUid)
                .get()
                .await()
            val contact = if (snap.exists()) {
                snap.toObject(
                    SharedContact::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            } else null
            Result.success(contact)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    // ---- One-Shot Safe Mutations (Result<Unit>) ----

    suspend fun ensureTrialAccount(userId: String): Result<Unit> {
        val path = "users/$userId/private/account"
        return try {
            val uid = requireUid()
            check(uid == userId) { "Session mismatch" }
            val ref = db.collection("users").document(userId)
                .collection("private").document("account")
            val snap = ref.get().await()
            if (!snap.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "planCode" to PlanCode.TRIAL_7D.name,
                    "monthsCompleted" to 0L,
                    "trialStartedAt" to FieldValue.serverTimestamp(),
                    "planStartedAt" to FieldValue.serverTimestamp(),
                    "autoRenew" to false,
                    "contactViewsUsed" to 0L,
                    "demoModeNote" to "7-day free trial active (preview mode)",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveMyProfile(profile: PublicProfile, existsAlready: Boolean): Result<Unit> {
        val path = "profiles/${auth.currentUser?.uid ?: "unauth"}"
        return try {
            val uid = requireUid()
            val cleanName = profile.displayName.trim().take(60)
            require(cleanName.length >= 2) { "Please enter your full name (at least 2 characters)." }
            val age = profile.age.coerceIn(18L, 90L)
            val heightCm = profile.heightCm.coerceIn(120L, 220L)
            val edu = profile.education.trim().ifEmpty { "Graduate" }.take(80)
            val prof = profile.profession.trim().ifEmpty { "Professional" }.take(80)
            val docRef = db.collection("profiles").document(uid)

            val safeInterests = profile.interests.map { it.trim().take(32) }.filter { it.isNotEmpty() }.take(8)
            val safePrefLangs = profile.partnerPrefLanguages.map { it.trim().take(40) }.filter { it.isNotEmpty() }.take(5)
            val safePrefCities = profile.partnerPrefCities.map { it.trim().take(50) }.filter { it.isNotEmpty() }.take(5)

            val baseFields = mutableMapOf<String, Any?>(
                "displayName" to cleanName,
                "age" to age,
                "gender" to Gender.safeParse(profile.gender).name,
                "profileFor" to ProfileFor.safeParse(profile.profileFor).name,
                "motherTongue" to profile.motherTongue.trim().ifEmpty { "Punjabi" }.take(40),
                "city" to profile.city.trim().ifEmpty { "Chandigarh" }.take(50),
                "state" to profile.state.trim().ifEmpty { IndiaCatalog.stateForCity(profile.city) }.take(50),
                "education" to edu,
                "profession" to prof,
                "incomeRange" to profile.incomeRange.trim().take(40),
                "maritalStatus" to MaritalStatus.safeParse(profile.maritalStatus).name,
                "heightCm" to heightCm,
                "diet" to profile.diet.trim().take(32),
                "community" to profile.community.trim().take(50),
                "familyType" to profile.familyType.trim().take(40),
                "bio" to profile.bio.trim().take(500),
                "avatarKey" to profile.avatarKey.trim().ifEmpty {
                    if (profile.gender == Gender.GROOM.name) "groom_classic" else "bride_classic"
                }.take(40),
                "interests" to safeInterests,
                "partnerPrefLanguages" to safePrefLangs,
                "partnerPrefCities" to safePrefCities,
                "membershipBadge" to MembershipBadge.safeParse(profile.membershipBadge).name,
                "visibility" to if (profile.visibility == "HIDDEN") "HIDDEN" else "VISIBLE",
                "updatedAt" to FieldValue.serverTimestamp()
            )

            if (existsAlready) {
                docRef.update(baseFields.filterValues { it != null }).await()
            } else {
                baseFields["userId"] = uid
                baseFields["verifiedProfile"] = false
                baseFields["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(baseFields.filterValues { it != null }).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (existsAlready) OperationType.UPDATE else OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun savePrivateContact(
        phone: String,
        email: String,
        familyPhone: String,
        contactPref: ContactPref,
        existsAlready: Boolean
    ): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unauth"}/private/contact"
        return try {
            val uid = requireUid()
            val ref = db.collection("users").document(uid)
                .collection("private").document("contact")
            val cleanPhone = phone.trim().take(20)
            val cleanEmail = email.trim().take(120)
            val cleanFamily = familyPhone.trim().take(20)

            val map = mutableMapOf<String, Any>(
                "phone" to cleanPhone,
                "email" to cleanEmail,
                "familyPhone" to cleanFamily,
                "contactPref" to contactPref.name,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (existsAlready) {
                ref.update(map).await()
            } else {
                map["userId"] = uid
                map["createdAt"] = FieldValue.serverTimestamp()
                ref.set(map).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (existsAlready) OperationType.UPDATE else OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun selectPlanPreview(plan: PlanCode, hasProfile: Boolean): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unauth"}/private/account"
        return try {
            val uid = requireUid()
            val ref = db.collection("users").document(uid)
                .collection("private").document("account")
            val snap = ref.get().await()
            val note = when (plan) {
                PlanCode.TRIAL_7D -> "7-day free trial active (preview mode)"
                PlanCode.FIRST_MONTH_59 -> "Intro ₹59 first month selected • ₹129/mo after (demo preview)"
                PlanCode.STANDARD_129 -> "Monthly ₹129/mo plan selected (demo preview)"
                PlanCode.YEARLY_999 -> "Annual ₹999/yr Royal Plan selected • Save 35% (demo preview)"
                PlanCode.EXPIRED -> "Free explorer mode"
            }
            val months = if (plan == PlanCode.STANDARD_129) 1L else 0L
            if (snap.exists()) {
                ref.update(
                    mapOf(
                        "planCode" to plan.name,
                        "monthsCompleted" to months,
                        "planStartedAt" to FieldValue.serverTimestamp(),
                        "autoRenew" to (plan == PlanCode.FIRST_MONTH_59 || plan == PlanCode.STANDARD_129),
                        "demoModeNote" to note,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "planCode" to plan.name,
                        "monthsCompleted" to months,
                        "trialStartedAt" to FieldValue.serverTimestamp(),
                        "planStartedAt" to FieldValue.serverTimestamp(),
                        "autoRenew" to (plan == PlanCode.FIRST_MONTH_59 || plan == PlanCode.STANDARD_129),
                        "contactViewsUsed" to 0L,
                        "demoModeNote" to note,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            if (hasProfile) {
                db.collection("profiles").document(uid)
                    .update(
                        mapOf(
                            "membershipBadge" to MembershipBadge.fromPlan(plan).name,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    /**
     * Records a completed Razorpay Checkout payment against the authenticated user's
     * private account record and syncs their crown badge on the public profile.
     * Note: Uses the existing bounded demoModeNote field so deployed Firestore rules stay intact.
     * Production launches should verify razorpay_signature on a backend before granting paid access.
     */
    suspend fun recordRazorpayPlanPurchase(
        plan: PlanCode,
        paymentId: String,
        isTestMode: Boolean,
        hasProfile: Boolean
    ): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unauth"}/private/account"
        return try {
            val uid = requireUid()
            val ref = db.collection("users").document(uid)
                .collection("private").document("account")
            val snap = ref.get().await()
            val safePayId = paymentId.trim().replace(Regex("[^a-zA-Z0-9_]"), "").take(40)
            val modeLabel = if (isTestMode) "TEST" else "LIVE"
            val receiptNote = "Razorpay $modeLabel paid ($safePayId) • server verify pending".take(120)
            val months = if (plan == PlanCode.STANDARD_129) 1L else 0L
            if (snap.exists()) {
                ref.update(
                    mapOf(
                        "planCode" to plan.name,
                        "monthsCompleted" to months,
                        "planStartedAt" to FieldValue.serverTimestamp(),
                        "autoRenew" to false,
                        "demoModeNote" to receiptNote,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "planCode" to plan.name,
                        "monthsCompleted" to months,
                        "trialStartedAt" to FieldValue.serverTimestamp(),
                        "planStartedAt" to FieldValue.serverTimestamp(),
                        "autoRenew" to false,
                        "contactViewsUsed" to 0L,
                        "demoModeNote" to receiptNote,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            if (hasProfile) {
                db.collection("profiles").document(uid)
                    .update(
                        mapOf(
                            "membershipBadge" to MembershipBadge.fromPlan(plan).name,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleShortlist(candidate: PublicProfile, isCurrentlySaved: Boolean): Result<Unit> {
        val targetId = candidate.userId.ifEmpty { candidate.id }
        val path = "users/${auth.currentUser?.uid ?: "unauth"}/shortlist/$targetId"
        return try {
            val uid = requireUid()
            require(targetId.isNotBlank()) { "Invalid profile ID" }
            val ref = db.collection("users").document(uid).collection("shortlist").document(targetId)
            if (isCurrentlySaved) {
                ref.delete().await()
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "targetUserId" to targetId,
                    "displayName" to candidate.displayName.take(60),
                    "age" to candidate.age.coerceIn(18L, 90L),
                    "city" to candidate.city.ifEmpty { "India" }.take(50),
                    "state" to candidate.state.ifEmpty { "India" }.take(50),
                    "motherTongue" to candidate.motherTongue.ifEmpty { "Punjabi" }.take(40),
                    "profession" to candidate.profession.ifEmpty { "Member" }.take(80),
                    "avatarKey" to candidate.avatarKey.take(40),
                    "gender" to candidate.gender.ifEmpty { Gender.BRIDE.name }.take(20),
                    "familyNote" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isCurrentlySaved) OperationType.DELETE else OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveFamilyNote(targetUserId: String, note: String): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unauth"}/shortlist/$targetUserId"
        return try {
            val uid = requireUid()
            val ref = db.collection("users").document(uid).collection("shortlist").document(targetUserId)
            ref.update(
                mapOf(
                    "familyNote" to note.trim().take(300),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun sendInterest(
        senderProfile: PublicProfile,
        receiver: PublicProfile,
        message: String
    ): Result<Unit> {
        val receiverId = receiver.userId.ifEmpty { receiver.id }
        val senderId = auth.currentUser?.uid ?: "unauth"
        val docId = "${senderId}_${receiverId}"
        val path = "interests/$docId"
        return try {
            val uid = requireUid()
            require(receiverId.isNotBlank() && receiverId != uid) { "Cannot send interest to yourself." }
            val ref = db.collection("interests").document(docId)
            val payload = mapOf(
                "senderId" to uid,
                "receiverId" to receiverId,
                "memberUids" to listOf(uid, receiverId),
                "senderName" to senderProfile.displayName.ifEmpty { "RishteHub Member" }.take(60),
                "senderAge" to senderProfile.age.coerceIn(18L, 90L),
                "senderCity" to senderProfile.city.ifEmpty { "India" }.take(50),
                "senderLanguage" to senderProfile.motherTongue.ifEmpty { "Punjabi" }.take(40),
                "senderProfession" to senderProfile.profession.ifEmpty { "Member" }.take(80),
                "senderAvatarKey" to senderProfile.avatarKey.take(40),
                "receiverName" to receiver.displayName.ifEmpty { "Member" }.take(60),
                "receiverAge" to receiver.age.coerceIn(18L, 90L),
                "receiverCity" to receiver.city.ifEmpty { "India" }.take(50),
                "receiverLanguage" to receiver.motherTongue.ifEmpty { "Punjabi" }.take(40),
                "receiverProfession" to receiver.profession.ifEmpty { "Member" }.take(80),
                "receiverAvatarKey" to receiver.avatarKey.take(40),
                "status" to InterestStatus.PENDING.name,
                "message" to message.trim().take(240),
                "senderContactShared" to false,
                "receiverContactShared" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun respondToInterest(interestId: String, accept: Boolean): Result<Unit> {
        val path = "interests/$interestId"
        return try {
            requireUid()
            val status = if (accept) InterestStatus.ACCEPTED.name else InterestStatus.DECLINED.name
            db.collection("interests").document(interestId)
                .update(
                    mapOf(
                        "status" to status,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun shareMyContactWithMatch(
        interest: InterestRequest,
        myProfile: PublicProfile,
        myContact: ContactInfo
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val isSender = interest.senderId == uid
        val peerUid = if (isSender) interest.receiverId else interest.senderId
        val sharedPath = "users/$uid/shared_contacts/$peerUid"
        return try {
            requireUid()
            require(myContact.phone.isNotBlank() || myContact.email.isNotBlank()) {
                "Please save your phone or email in Profile first."
            }
            val sharedRef = db.collection("users").document(uid)
                .collection("shared_contacts").document(peerUid)
            val existingShared = sharedRef.get().await()
            val payload = mutableMapOf<String, Any>(
                "displayName" to myProfile.displayName.take(60),
                "phone" to myContact.phone.take(20),
                "email" to myContact.email.take(120),
                "familyPhone" to myContact.familyPhone.take(20),
                "contactPref" to ContactPref.safeParse(myContact.contactPref).name,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (existingShared.exists()) {
                sharedRef.update(payload).await()
            } else {
                payload["ownerId"] = uid
                payload["peerUid"] = peerUid
                payload["createdAt"] = FieldValue.serverTimestamp()
                sharedRef.set(payload).await()
            }
            val flagKey = if (isSender) "senderContactShared" else "receiverContactShared"
            db.collection("interests").document(interest.id)
                .update(
                    mapOf(
                        flagKey to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, sharedPath)
            Result.failure(e)
        }
    }

    suspend fun revokeSharedContact(interest: InterestRequest): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val isSender = interest.senderId == uid
        val peerUid = if (isSender) interest.receiverId else interest.senderId
        val sharedPath = "users/$uid/shared_contacts/$peerUid"
        return try {
            requireUid()
            db.collection("users").document(uid)
                .collection("shared_contacts").document(peerUid)
                .delete()
                .await()
            val flagKey = if (isSender) "senderContactShared" else "receiverContactShared"
            db.collection("interests").document(interest.id)
                .update(
                    mapOf(
                        flagKey to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, sharedPath)
            Result.failure(e)
        }
    }

    // ---- In-App Safety: Block, Unblock, Report, Account Deletion ----

    fun observeBlockedUsers(userId: String): Flow<List<BlockedUser>> = flow {
        val uid = requireUid()
        check(uid == userId) { "Session mismatch" }
        val path = "users/$userId/blocked"
        emitAll(
            db.collection("users").document(userId).collection("blocked")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        BlockedUser::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .logAndRethrow(OperationType.LIST, path, uid)
        )
    }

    suspend fun blockUser(targetUserId: String, displayName: String): Result<Unit> {
        val safeTarget = targetUserId.trim()
        val path = "users/${auth.currentUser?.uid ?: "unauth"}/blocked/$safeTarget"
        return try {
            val uid = requireUid()
            require(safeTarget.isNotBlank() && safeTarget != uid) { "Invalid member selected." }
            val ref = db.collection("users").document(uid).collection("blocked").document(safeTarget)
            val existing = ref.get().await()
            val cleanName = displayName.trim().ifEmpty { "Member" }.take(60)
            if (existing.exists()) {
                ref.update(
                    mapOf(
                        "displayName" to cleanName,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "targetUserId" to safeTarget,
                        "displayName" to cleanName,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            // Best-effort removal from shortlist if present
            runCatching {
                db.collection("users").document(uid).collection("shortlist").document(safeTarget)
                    .delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun unblockUser(targetUserId: String): Result<Unit> {
        val safeTarget = targetUserId.trim()
        val path = "users/${auth.currentUser?.uid ?: "unauth"}/blocked/$safeTarget"
        return try {
            val uid = requireUid()
            db.collection("users").document(uid).collection("blocked").document(safeTarget)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun reportUser(
        targetUserId: String,
        targetName: String,
        reason: ReportReason,
        details: String
    ): Result<Unit> {
        val safeTarget = targetUserId.trim()
        val path = "reports"
        return try {
            val uid = requireUid()
            require(safeTarget.isNotBlank() && safeTarget != uid) { "Invalid member selected." }
            val reportId = "rep_${uid.take(20).replace(Regex("[^a-zA-Z0-9_-]"), "")}_${System.currentTimeMillis()}"
            val cleanName = targetName.trim().ifEmpty { "Member" }.take(60)
            val cleanDetails = details.trim().take(300)
            val payload = mutableMapOf<String, Any>(
                "reporterId" to uid,
                "targetUserId" to safeTarget,
                "targetName" to cleanName,
                "reason" to reason.name,
                "status" to "OPEN",
                "createdAt" to FieldValue.serverTimestamp()
            )
            if (cleanDetails.isNotEmpty()) {
                payload["details"] = cleanDetails
            }
            db.collection(path).document(reportId).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    /**
     * Deletes the authenticated user's profile, private contact/account records,
     * shortlist, blocked list, shared contacts, and mutual interest entries.
     * Also attempts to remove the Firebase Auth user record if the sign-in session is recent.
     * Returns true if Auth account was also deleted, false if only data was wiped and sign-out is needed.
     */
    suspend fun deleteMyAccountData(userId: String): Result<Boolean> {
        val path = "users/$userId"
        return try {
            val uid = requireUid()
            check(uid == userId) { "Session mismatch" }

            // Delete subcollections owned by the user
            val userDoc = db.collection("users").document(uid)
            for (sub in listOf("shortlist", "blocked", "shared_contacts")) {
                val snap = userDoc.collection(sub).get().await()
                for (doc in snap.documents) {
                    doc.reference.delete().await()
                }
            }

            // Delete mutual interests involving the user
            val interestsSnap = db.collection("interests")
                .whereArrayContains("memberUids", uid)
                .get()
                .await()
            for (doc in interestsSnap.documents) {
                doc.reference.delete().await()
            }

            // Delete private vault docs and public discovery profile
            userDoc.collection("private").document("contact").delete().await()
            userDoc.collection("private").document("account").delete().await()
            db.collection("profiles").document(uid).delete().await()

            // Best-effort Firebase Auth record deletion (succeeds when sign-in is recent)
            val authDeleted = try {
                auth.currentUser?.delete()?.await()
                true
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                false
            }
            Result.success(authDeleted)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}

