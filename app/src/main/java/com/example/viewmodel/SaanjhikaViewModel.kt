package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AccountSubscription
import com.example.data.BlockedUser
import com.example.data.ContactInfo
import com.example.data.ContactPref
import com.example.data.DiscoveryFilters
import com.example.data.IndiaCatalog
import com.example.data.InterestRequest
import com.example.data.PlanCode
import com.example.data.PublicProfile
import com.example.data.ReportReason
import com.example.data.SaanjhikaRepository
import com.example.data.SharedContact
import com.example.data.ShortlistItem
import com.example.data.UiState
import com.example.data.friendlyFirestoreMessage
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class SaanjhikaViewModel(
    private val repository: SaanjhikaRepository,
    val currentUserId: String,
    val userEmail: String,
    val userDisplayName: String
) : ViewModel() {

    private val _filters = MutableStateFlow(DiscoveryFilters())
    val filters: StateFlow<DiscoveryFilters> = _filters.asStateFlow()

    private val _bannerMessage = MutableStateFlow<String?>(null)
    val bannerMessage: StateFlow<String?> = _bannerMessage.asStateFlow()

    private val _selectedProfile = MutableStateFlow<PublicProfile?>(null)
    val selectedProfile: StateFlow<PublicProfile?> = _selectedProfile.asStateFlow()

    private val _sharedContactsCache = MutableStateFlow<Map<String, SharedContact>>(emptyMap())
    val sharedContactsCache: StateFlow<Map<String, SharedContact>> = _sharedContactsCache.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _greetingLanguage = MutableStateFlow("Punjabi")
    val greetingLanguage: StateFlow<String> = _greetingLanguage.asStateFlow()

    private fun <T> Flow<T>.asUiState(fallback: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                emit(UiState.Error(friendlyFirestoreMessage(error, fallback)))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val myProfileState: StateFlow<UiState<PublicProfile?>> =
        repository.observeMyProfile(currentUserId).asUiState("Unable to load your profile")

    val myContactState: StateFlow<UiState<ContactInfo?>> =
        repository.observeMyContact(currentUserId).asUiState("Unable to load contact details")

    val myAccountState: StateFlow<UiState<AccountSubscription?>> =
        repository.observeMyAccount(currentUserId).asUiState("Unable to load membership details")

    val visibleProfilesState: StateFlow<UiState<List<PublicProfile>>> =
        repository.observeVisibleProfiles().asUiState("Unable to load matches")

    val shortlistState: StateFlow<UiState<List<ShortlistItem>>> =
        repository.observeShortlist(currentUserId).asUiState("Unable to load shortlist")

    val interestsState: StateFlow<UiState<List<InterestRequest>>> =
        repository.observeMyInterests(currentUserId).asUiState("Unable to load interests")

    val blockedUsersState: StateFlow<UiState<List<BlockedUser>>> =
        repository.observeBlockedUsers(currentUserId).asUiState("Unable to load blocked members")

    // Derived filtered discovery list (excludes self & blocked members; optional clearly-flagged samples)
    val filteredProfiles: StateFlow<List<PublicProfile>> = combine(
        visibleProfilesState,
        blockedUsersState,
        filters
    ) { state, blockedState, f ->
        val blockedIds = (blockedState as? UiState.Success)?.data
            ?.map { it.targetUserId }
            ?.toSet()
            ?: emptySet()
        val realProfiles = (state as? UiState.Success)?.data
            ?.filter { it.userId != currentUserId && it.userId !in blockedIds }
            ?: emptyList()
        val combined = if (f.showSamples) {
            realProfiles + IndiaCatalog.SAMPLE_PROFILES
        } else {
            realProfiles
        }
        val q = f.query.trim().lowercase()
        combined.filter { p ->
            val genderOk = f.gender == "ALL" || p.gender == f.gender
            val langOk = f.language == "All Languages" || p.motherTongue.equals(f.language, ignoreCase = true)
            val cityOk = f.city == "All Cities" || p.city.equals(f.city, ignoreCase = true)
            val ageOk = p.age in f.minAge..f.maxAge
            val queryOk = q.isEmpty() ||
                p.displayName.lowercase().contains(q) ||
                p.city.lowercase().contains(q) ||
                p.state.lowercase().contains(q) ||
                p.motherTongue.lowercase().contains(q) ||
                p.profession.lowercase().contains(q) ||
                p.education.lowercase().contains(q)
            genderOk && langOk && cityOk && ageOk && queryOk
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = emptyList()
    )

    init {
        viewModelScope.launch {
            repository.ensureTrialAccount(currentUserId)
        }
    }

    fun trialDaysRemaining(account: AccountSubscription?): Int {
        val startedMillis = account?.trialStartedAt?.toDate()?.time ?: return 7
        val elapsedDays = TimeUnit.MILLISECONDS.toDays((System.currentTimeMillis() - startedMillis).coerceAtLeast(0L))
        return (7 - elapsedDays.toInt()).coerceIn(0, 7)
    }

    fun updateFilters(transform: (DiscoveryFilters) -> DiscoveryFilters) {
        _filters.update(transform)
    }

    fun resetFilters() {
        _filters.update { DiscoveryFilters(showSamples = it.showSamples) }
    }

    fun setGreetingLanguage(lang: String) {
        _greetingLanguage.value = lang
    }

    fun openProfile(profile: PublicProfile) {
        _selectedProfile.value = profile
    }

    fun closeProfile() {
        _selectedProfile.value = null
    }

    fun clearBanner() {
        _bannerMessage.value = null
    }

    fun showMessage(msg: String) {
        _bannerMessage.value = msg
    }

    fun saveProfile(profile: PublicProfile, onDone: () -> Unit = {}) {
        val exists = (myProfileState.value as? UiState.Success)?.data != null
        viewModelScope.launch {
            _isSaving.value = true
            val res = repository.saveMyProfile(profile, exists)
            _isSaving.value = false
            res.onSuccess {
                _greetingLanguage.value = profile.motherTongue.ifEmpty { "Punjabi" }
                _bannerMessage.value = "Your RishteHub profile is saved and live."
                onDone()
            }.onFailure { err ->
                _bannerMessage.value = friendlyFirestoreMessage(err, "Could not save profile.")
            }
        }
    }

    fun saveContact(
        phone: String,
        email: String,
        familyPhone: String,
        contactPref: ContactPref
    ) {
        val exists = (myContactState.value as? UiState.Success)?.data != null
        viewModelScope.launch {
            _isSaving.value = true
            val res = repository.savePrivateContact(phone, email, familyPhone, contactPref, exists)
            _isSaving.value = false
            res.onSuccess {
                _bannerMessage.value = "Private contact details secured in your vault."
            }.onFailure { err ->
                _bannerMessage.value = friendlyFirestoreMessage(err, "Could not save contact info.")
            }
        }
    }

    fun selectPlan(plan: PlanCode) {
        val hasProfile = (myProfileState.value as? UiState.Success)?.data != null
        viewModelScope.launch {
            _isSaving.value = true
            val res = repository.selectPlanPreview(plan, hasProfile)
            _isSaving.value = false
            res.onSuccess {
                _bannerMessage.value = "${plan.title} activated (Demo Preview — no real charge)."
            }.onFailure { err ->
                _bannerMessage.value = friendlyFirestoreMessage(err, "Could not update plan.")
            }
        }
    }

    fun confirmPlayBillingPurchase(plan: PlanCode, orderId: String, isRestore: Boolean) {
        val hasProfile = (myProfileState.value as? UiState.Success)?.data != null
        viewModelScope.launch {
            _isSaving.value = true
            val res = repository.recordPlayBillingPurchase(plan, orderId, hasProfile)
            _isSaving.value = false
            res.onSuccess {
                _bannerMessage.value = if (isRestore) {
                    "${plan.title} restored from Google Play! Order: $orderId"
                } else {
                    "${plan.title} activated via Google Play! Order: $orderId"
                }
            }.onFailure { err ->
                _bannerMessage.value = friendlyFirestoreMessage(
                    err,
                    "Subscription verified ($orderId), but could not sync your profile yet. Tap Restore Purchases to retry."
                )
            }
        }
    }

    fun toggleShortlist(candidate: PublicProfile) {
        if (candidate.samplePreview) {
            _bannerMessage.value = "Sample Preview profile — shortlist works with live members."
            return
        }
        val targetId = candidate.userId.ifEmpty { candidate.id }
        val savedIds = (shortlistState.value as? UiState.Success)?.data?.map { it.targetUserId }?.toSet() ?: emptySet()
        val isSaved = targetId in savedIds
        viewModelScope.launch {
            val res = repository.toggleShortlist(candidate, isSaved)
            res.onSuccess {
                _bannerMessage.value = if (isSaved) "Removed from Chuninda shortlist." else "Added to Chuninda shortlist."
            }.onFailure { err ->
                _bannerMessage.value = friendlyFirestoreMessage(err, "Could not update shortlist.")
            }
        }
    }

    fun saveFamilyNote(targetUserId: String, note: String) {
        viewModelScope.launch {
            val res = repository.saveFamilyNote(targetUserId, note)
            res.onSuccess {
                _bannerMessage.value = "Family note saved privately."
            }.onFailure { err ->
                _bannerMessage.value = friendlyFirestoreMessage(err, "Could not save note.")
            }
        }
    }

    fun sendInterest(receiver: PublicProfile, message: String) {
        if (receiver.samplePreview) {
            _bannerMessage.value = "Sample Preview profile — invite friends or real members to connect!"
            return
        }
        val myProf = (myProfileState.value as? UiState.Success)?.data
        if (myProf == null) {
            _bannerMessage.value = "Please complete your profile in the Profile tab before sending interests."
            return
        }
        viewModelScope.launch {
            _isSaving.value = true
            val res = repository.sendInterest(myProf, receiver, message)
            _isSaving.value = false
            res.onSuccess {
                _bannerMessage.value = "Rishta interest sent to ${receiver.displayName}."
            }.onFailure { err ->
                _bannerMessage.value = friendlyFirestoreMessage(err, "Could not send interest.")
            }
        }
    }

    fun respondInterest(interestId: String, accept: Boolean) {
        viewModelScope.launch {
            val res = repository.respondToInterest(interestId, accept)
            res.onSuccess {
                _bannerMessage.value = if (accept) "Connected! You can now choose to share your contact." else "Interest declined."
            }.onFailure { err ->
                _bannerMessage.value = friendlyFirestoreMessage(err, "Could not update interest.")
            }
        }
    }

    fun shareMyContact(interest: InterestRequest) {
        val myProf = (myProfileState.value as? UiState.Success)?.data
        val myContact = (myContactState.value as? UiState.Success)?.data
        if (myProf == null || myContact == null || (myContact.phone.isBlank() && myContact.email.isBlank())) {
            _bannerMessage.value = "Add your phone number or email in Profile before sharing."
            return
        }
        viewModelScope.launch {
            _isSaving.value = true
            val res = repository.shareMyContactWithMatch(interest, myProf, myContact)
            _isSaving.value = false
            res.onSuccess {
                _bannerMessage.value = "Your phone & email are now shared with this match only."
            }.onFailure { err ->
                _bannerMessage.value = friendlyFirestoreMessage(err, "Could not share contact.")
            }
        }
    }

    fun revokeMyContact(interest: InterestRequest) {
        viewModelScope.launch {
            val res = repository.revokeSharedContact(interest)
            res.onSuccess {
                _bannerMessage.value = "Contact sharing revoked."
            }.onFailure { err ->
                _bannerMessage.value = friendlyFirestoreMessage(err, "Could not revoke contact.")
            }
        }
    }

    fun loadPeerContact(peerUid: String) {
        viewModelScope.launch {
            val res = repository.fetchPeerSharedContact(peerUid, currentUserId)
            res.onSuccess { contact ->
                if (contact != null) {
                    _sharedContactsCache.update { it + (peerUid to contact) }
                } else {
                    _bannerMessage.value = "This match hasn't shared their contact card yet."
                }
            }.onFailure { err ->
                _bannerMessage.value = friendlyFirestoreMessage(err, "Unable to fetch contact details.")
            }
        }
    }

    fun blockUser(candidate: PublicProfile, closeDetail: Boolean = true) {
        if (candidate.samplePreview) {
            _bannerMessage.value = "Sample Preview profile — blocking applies to live members."
            return
        }
        val targetId = candidate.userId.ifEmpty { candidate.id }
        viewModelScope.launch {
            _isSaving.value = true
            val res = repository.blockUser(targetId, candidate.displayName)
            _isSaving.value = false
            res.onSuccess {
                if (closeDetail) _selectedProfile.value = null
                _bannerMessage.value = "${candidate.displayName} has been blocked and hidden from Discover."
            }.onFailure { err ->
                _bannerMessage.value = friendlyFirestoreMessage(err, "Could not block member.")
            }
        }
    }

    fun unblockUser(blocked: BlockedUser) {
        viewModelScope.launch {
            val res = repository.unblockUser(blocked.targetUserId)
            res.onSuccess {
                _bannerMessage.value = "${blocked.displayName} has been unblocked."
            }.onFailure { err ->
                _bannerMessage.value = friendlyFirestoreMessage(err, "Could not unblock member.")
            }
        }
    }

    fun reportUser(candidate: PublicProfile, reason: ReportReason, details: String, alsoBlock: Boolean) {
        if (candidate.samplePreview) {
            _bannerMessage.value = "Sample Preview profile — reporting applies to live members."
            return
        }
        val targetId = candidate.userId.ifEmpty { candidate.id }
        viewModelScope.launch {
            _isSaving.value = true
            val res = repository.reportUser(targetId, candidate.displayName, reason, details)
            val blockedOk = if (res.isSuccess && alsoBlock) {
                val blockRes = repository.blockUser(targetId, candidate.displayName)
                if (blockRes.isSuccess) _selectedProfile.value = null
                blockRes.isSuccess
            } else false
            _isSaving.value = false
            res.onSuccess {
                _bannerMessage.value = when {
                    alsoBlock && blockedOk -> "Report submitted and ${candidate.displayName} has been blocked."
                    alsoBlock && !blockedOk -> "Report submitted. Could not block member right now — please try again."
                    else -> "Thank you — your safety report has been submitted for review."
                }
            }.onFailure { err ->
                _bannerMessage.value = friendlyFirestoreMessage(err, "Could not submit report.")
            }
        }
    }

    fun deleteMyAccount(onDeleted: () -> Unit) {
        viewModelScope.launch {
            _isSaving.value = true
            val res = repository.deleteMyAccountData(currentUserId)
            _isSaving.value = false
            res.onSuccess {
                onDeleted()
            }.onFailure { err ->
                _bannerMessage.value = friendlyFirestoreMessage(err, "Could not delete account data.")
            }
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5000L
    }
}
