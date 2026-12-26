package com.example

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.InterestStatus
import com.example.data.RazorpayEvent
import com.example.data.RazorpayHelper
import com.example.data.SaanjhikaRepository
import com.example.data.UiState
import com.example.data.signOutSafely
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.InterestsScreen
import com.example.ui.screens.MatchDetailScreen
import com.example.ui.screens.MembershipScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.SaanjhikaTheme
import com.example.viewmodel.SaanjhikaViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.razorpay.PaymentData
import com.razorpay.PaymentResultWithDataListener

class MainActivity : ComponentActivity(), PaymentResultWithDataListener {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SaanjhikaTheme {
                AppContent()
            }
        }
    }

    override fun onPaymentSuccess(razorpayPaymentId: String?, paymentData: PaymentData?) {
        RazorpayHelper.dispatchSuccess(razorpayPaymentId, paymentData)
    }

    override fun onPaymentError(errorCode: Int, response: String?, paymentData: PaymentData?) {
        RazorpayHelper.dispatchError(errorCode, response, paymentData)
    }

    override fun onDestroy() {
        if (isFinishing) {
            RazorpayHelper.clearPendingSession()
        }
        super.onDestroy()
    }
}

private fun Context.findActivity(): Activity? =
    generateSequence(this) { (it as? ContextWrapper)?.baseContext }
        .filterIsInstance<Activity>()
        .firstOrNull()

private data class NavDestination(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val DESTINATIONS = listOf(
    NavDestination(R.string.nav_discover, Icons.Rounded.Search, Icons.Outlined.Search, "nav_discover"),
    NavDestination(R.string.nav_interests, Icons.Rounded.Favorite, Icons.Outlined.FavoriteBorder, "nav_interests"),
    NavDestination(R.string.nav_membership, Icons.Rounded.WorkspacePremium, Icons.Outlined.WorkspacePremium, "nav_membership"),
    NavDestination(R.string.nav_profile, Icons.Rounded.Person, Icons.Outlined.PersonOutline, "nav_profile")
)

@Composable
private fun AppContent() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            SaanjhikaMainShell(
                currentUserId = user.uid,
                userEmail = user.email.orEmpty(),
                userDisplayName = user.displayName.orEmpty()
            )
        }
    }
}

@Composable
private fun SaanjhikaMainShell(
    currentUserId: String,
    userEmail: String,
    userDisplayName: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: SaanjhikaViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) { "APPLICATION_KEY missing" }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                SaanjhikaViewModel(
                    repository = SaanjhikaRepository(db),
                    currentUserId = currentUserId,
                    userEmail = userEmail,
                    userDisplayName = userDisplayName
                )
            }
        }
    )

    val myProfileState by viewModel.myProfileState.collectAsStateWithLifecycle()
    val myContactState by viewModel.myContactState.collectAsStateWithLifecycle()
    val myAccountState by viewModel.myAccountState.collectAsStateWithLifecycle()
    val profilesState by viewModel.visibleProfilesState.collectAsStateWithLifecycle()
    val filteredProfiles by viewModel.filteredProfiles.collectAsStateWithLifecycle()
    val shortlistState by viewModel.shortlistState.collectAsStateWithLifecycle()
    val interestsState by viewModel.interestsState.collectAsStateWithLifecycle()
    val blockedUsersState by viewModel.blockedUsersState.collectAsStateWithLifecycle()
    val filters by viewModel.filters.collectAsStateWithLifecycle()
    val greetingLanguage by viewModel.greetingLanguage.collectAsStateWithLifecycle()
    val selectedProfile by viewModel.selectedProfile.collectAsStateWithLifecycle()
    val sharedContactsCache by viewModel.sharedContactsCache.collectAsStateWithLifecycle()
    val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()
    val bannerMessage by viewModel.bannerMessage.collectAsStateWithLifecycle()
    val razorpayEvent by RazorpayHelper.lastEvent.collectAsStateWithLifecycle()

    val myProfile = (myProfileState as? UiState.Success)?.data
    val myContact = (myContactState as? UiState.Success)?.data
    val myAccount = (myAccountState as? UiState.Success)?.data
    val shortlist = (shortlistState as? UiState.Success)?.data ?: emptyList()
    val interests = (interestsState as? UiState.Success)?.data ?: emptyList()
    val blockedUsers = (blockedUsersState as? UiState.Success)?.data ?: emptyList()
    val pendingReceivedCount = remember(interests, currentUserId) {
        interests.count { it.receiverId == currentUserId && it.status == InterestStatus.PENDING.name }
    }

    var currentTab by rememberSaveable { mutableIntStateOf(0) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(bannerMessage) {
        val msg = bannerMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearBanner()
        }
    }

    LaunchedEffect(razorpayEvent) {
        val event = razorpayEvent ?: return@LaunchedEffect
        RazorpayHelper.consumeEvent()
        when (event) {
            is RazorpayEvent.Success -> {
                viewModel.confirmRazorpayPayment(event.plan, event.paymentId, event.isTestMode)
            }
            is RazorpayEvent.Cancelled -> {
                viewModel.showMessage("Payment cancelled — no money was deducted.")
            }
            is RazorpayEvent.Failed -> {
                viewModel.showMessage(event.message)
            }
        }
    }

    // Full-screen profile detail overlay (handles hardware back via BackHandler)
    val detailCandidate = selectedProfile
    if (detailCandidate != null) {
        val targetId = detailCandidate.userId.ifEmpty { detailCandidate.id }
        val isShortlisted = shortlist.any { it.targetUserId == targetId }
        val existingInterest = interests.firstOrNull {
            (it.senderId == currentUserId && it.receiverId == targetId) ||
                (it.receiverId == currentUserId && it.senderId == targetId)
        }
        MatchDetailScreen(
            candidate = detailCandidate,
            myProfile = myProfile,
            currentUserId = currentUserId,
            isShortlisted = isShortlisted,
            interest = existingInterest,
            peerSharedContact = sharedContactsCache[targetId],
            onBack = viewModel::closeProfile,
            onToggleShortlist = { viewModel.toggleShortlist(detailCandidate) },
            onSendInterest = { msg -> viewModel.sendInterest(detailCandidate, msg) },
            onShareMyContact = { req -> viewModel.shareMyContact(req) },
            onLoadPeerContact = viewModel::loadPeerContact,
            onReportUser = { reason, details, alsoBlock ->
                viewModel.reportUser(detailCandidate, reason, details, alsoBlock)
            },
            onBlockUser = { viewModel.blockUser(detailCandidate, closeDetail = true) }
        )
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets.statusBars,
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 3.dp
                    ) {
                        DESTINATIONS.forEachIndexed { idx, dest ->
                            val selected = currentTab == idx
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = idx },
                                icon = {
                                    if (idx == 1 && pendingReceivedCount > 0) {
                                        BadgedBox(badge = { Badge { Text("$pendingReceivedCount") } }) {
                                            Icon(
                                                if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = stringResource(dest.labelRes)
                                            )
                                        }
                                    } else {
                                        Icon(
                                            if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes)
                                        )
                                    }
                                },
                                label = { Text(stringResource(dest.labelRes), maxLines = 1) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        DESTINATIONS.forEachIndexed { idx, dest ->
                            val selected = currentTab == idx
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = idx },
                                icon = {
                                    Icon(
                                        if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes), maxLines = 1) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (currentTab) {
                        0 -> DiscoverScreen(
                            myProfile = myProfile,
                            account = myAccount,
                            trialDaysLeft = viewModel.trialDaysRemaining(myAccount),
                            profilesState = profilesState,
                            filteredProfiles = filteredProfiles,
                            shortlist = shortlist,
                            interests = interests,
                            filters = filters,
                            greetingLanguage = greetingLanguage,
                            currentUserId = currentUserId,
                            onGreetingLanguageChange = viewModel::setGreetingLanguage,
                            onUpdateFilters = viewModel::updateFilters,
                            onOpenProfile = viewModel::openProfile,
                            onToggleShortlist = viewModel::toggleShortlist,
                            onQuickInterest = { candidate ->
                                viewModel.sendInterest(
                                    candidate,
                                    "Sat Sri Akal / Namaste! Our families would love to connect."
                                )
                            },
                            onNavigateToMembership = { currentTab = 2 },
                            onNavigateToProfile = { currentTab = 3 }
                        )
                        1 -> InterestsScreen(
                            currentUserId = currentUserId,
                            interests = interests,
                            shortlist = shortlist,
                            sharedContactsCache = sharedContactsCache,
                            onRespondInterest = viewModel::respondInterest,
                            onShareContact = viewModel::shareMyContact,
                            onRevokeContact = viewModel::revokeMyContact,
                            onLoadPeerContact = viewModel::loadPeerContact,
                            onSaveFamilyNote = viewModel::saveFamilyNote
                        )
                        2 -> MembershipScreen(
                            account = myAccount,
                            trialDaysLeft = viewModel.trialDaysRemaining(myAccount),
                            isSaving = isSaving,
                            razorpayMode = RazorpayHelper.currentMode(),
                            onSelectPlan = { plan ->
                                if (plan.amountInPaise > 0L && RazorpayHelper.isConfigured()) {
                                    val activity = context.findActivity()
                                    if (activity == null) {
                                        viewModel.showMessage("Unable to open Razorpay checkout right now.")
                                    } else {
                                        RazorpayHelper.startCheckout(
                                            activity = activity,
                                            plan = plan,
                                            userId = currentUserId,
                                            userName = myProfile?.displayName?.ifEmpty { userDisplayName } ?: userDisplayName,
                                            userEmail = myContact?.email?.ifEmpty { userEmail } ?: userEmail,
                                            userPhone = myContact?.phone.orEmpty()
                                        ).onFailure { err ->
                                            viewModel.showMessage(
                                                err.localizedMessage ?: "Could not start Razorpay checkout."
                                            )
                                        }
                                    }
                                } else {
                                    viewModel.selectPlan(plan)
                                }
                            }
                        )
                        else -> ProfileScreen(
                            currentUserId = currentUserId,
                            defaultEmail = userEmail,
                            defaultName = userDisplayName,
                            myProfile = myProfile,
                            myContact = myContact,
                            account = myAccount,
                            blockedUsers = blockedUsers,
                            isSaving = isSaving,
                            onSaveProfile = { profile -> viewModel.saveProfile(profile) },
                            onSaveContact = viewModel::saveContact,
                            onUnblockUser = viewModel::unblockUser,
                            onDeleteAccount = { onLocalCleanup ->
                                viewModel.deleteMyAccount {
                                    onLocalCleanup()
                                    signOutSafely(credentialManager, scope)
                                }
                            },
                            onSignOut = {
                                signOutSafely(credentialManager, scope)
                            }
                        )
                    }
                }
            }
        }
    }
}
