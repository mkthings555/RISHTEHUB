package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ContactPref
import com.example.data.IndiaCatalog
import com.example.data.InterestRequest
import com.example.data.InterestStatus
import com.example.data.MaritalStatus
import com.example.data.ProfileFor
import com.example.data.PublicProfile
import com.example.data.ReportReason
import com.example.data.SharedContact
import com.example.ui.components.BadgeChip
import com.example.ui.components.MemberAvatar
import com.example.ui.components.MembershipCrownBadge
import com.example.ui.components.PhulkariDivider
import com.example.ui.components.ReportBlockDialog
import com.example.ui.components.SaanjhScoreRing
import com.example.ui.components.VerifiedSeal
import com.example.ui.components.shareBiodata

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MatchDetailScreen(
    candidate: PublicProfile,
    myProfile: PublicProfile?,
    currentUserId: String,
    isShortlisted: Boolean,
    interest: InterestRequest?,
    peerSharedContact: SharedContact?,
    onBack: () -> Unit,
    onToggleShortlist: () -> Unit,
    onSendInterest: (String) -> Unit,
    onShareMyContact: (InterestRequest) -> Unit,
    onLoadPeerContact: (String) -> Unit,
    onReportUser: (ReportReason, String, Boolean) -> Unit,
    onBlockUser: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val targetId = candidate.userId.ifEmpty { candidate.id }
    val harmony = remember(myProfile, candidate) {
        IndiaCatalog.computeHarmony(myProfile, candidate)
    }
    var greetingNote by remember {
        mutableStateOf("Sat Sri Akal / Namaste! Our families would love to connect.")
    }
    var showSafetyDialog by remember { mutableStateOf(false) }

    val isSender = interest?.senderId == currentUserId
    val peerSharedFlag = if (interest != null) {
        if (isSender) interest.receiverContactShared else interest.senderContactShared
    } else false
    val iSharedFlag = if (interest != null) {
        if (isSender) interest.senderContactShared else interest.receiverContactShared
    } else false

    LaunchedEffect(peerSharedFlag, targetId, candidate.samplePreview) {
        if (!candidate.samplePreview && peerSharedFlag && peerSharedContact == null) {
            onLoadPeerContact(targetId)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("detail_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = "Profile Story",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Row {
                IconButton(
                    onClick = { showSafetyDialog = true },
                    modifier = Modifier.testTag("detail_report_block_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Flag,
                        contentDescription = "Report or block member",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = { shareBiodata(context, candidate, null) }) {
                    Icon(Icons.Outlined.Share, contentDescription = "Share biodata")
                }
                IconButton(onClick = onToggleShortlist) {
                    Icon(
                        imageVector = if (isShortlisted) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "Shortlist",
                        tint = if (isShortlisted) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Identity Card
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    MemberAvatar(
                        avatarKey = candidate.avatarKey,
                        gender = candidate.gender,
                        displayName = candidate.displayName,
                        size = 112.dp
                    )
                    Spacer(Modifier.height(12.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (candidate.samplePreview) {
                            BadgeChip(
                                label = stringResource(R.string.sample_badge),
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                        if (candidate.verifiedProfile) VerifiedSeal()
                        MembershipCrownBadge(candidate.membershipBadge)
                        BadgeChip(
                            label = "For ${ProfileFor.safeParse(candidate.profileFor).label}",
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "${candidate.displayName}, ${candidate.age}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${candidate.city}, ${candidate.state} • ${candidate.motherTongue}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${candidate.profession} • ${candidate.education}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // 4-Pillar Saanjh Harmony Breakdown
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Saanjh Harmony",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = harmony.summaryLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                        SaanjhScoreRing(score = harmony.overallScore, size = 62.dp)
                    }
                    Spacer(Modifier.height(14.dp))
                    HarmonyBar("Boli & Heritage (Language)", harmony.languageScore)
                    HarmonyBar("Shehar & Roots (Location)", harmony.locationScore)
                    HarmonyBar("Jeevan Shaili (Lifestyle)", harmony.lifestyleScore)
                    HarmonyBar("Mann & Soch (Shared Values)", harmony.valuesScore)
                }
            }

            // Dil Di Gall (Bio)
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Dil Di Gall • About",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = candidate.bio.ifBlank { "Looking forward to getting to know each other and our families." },
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    PhulkariDivider()
                    Spacer(Modifier.height(12.dp))
                    DetailRow("Height", IndiaCatalog.formatHeight(candidate.heightCm))
                    DetailRow("Marital Status", MaritalStatus.safeParse(candidate.maritalStatus).label)
                    DetailRow("Diet", candidate.diet.ifBlank { "Not specified" })
                    DetailRow("Family Values", candidate.familyType.ifBlank { "Not specified" })
                    if (candidate.community.isNotBlank()) DetailRow("Community", candidate.community)
                    if (candidate.incomeRange.isNotBlank()) DetailRow("Annual Income", candidate.incomeRange)
                }
            }

            // Interests Tags
            if (candidate.interests.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "Passions & Interests",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            candidate.interests.forEach { tag ->
                                BadgeChip(
                                    label = tag,
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }
            }

            // Consent-Gated Contact Vault Card
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Protected Contact Details",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(Modifier.height(8.dp))

                    when {
                        candidate.samplePreview -> {
                            Text(
                                text = "Phone: ${candidate.samplePhoneMasked}\nEmail: ${candidate.sampleEmailMasked}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Sample Preview profile. On real matches, phone and email unlock only after mutual acceptance and consent.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        peerSharedContact != null -> {
                            Text(
                                text = "Contact preference: ${ContactPref.safeParse(peerSharedContact.contactPref).label}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                            Spacer(Modifier.height(8.dp))
                            if (peerSharedContact.phone.isNotBlank()) {
                                OutlinedButton(
                                    onClick = {
                                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${peerSharedContact.phone}"))
                                        context.startActivity(intent)
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Outlined.Phone, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Call ${peerSharedContact.phone}")
                                }
                            }
                            if (peerSharedContact.familyPhone.isNotBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "Family Number: ${peerSharedContact.familyPhone}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (peerSharedContact.email.isNotBlank()) {
                                Spacer(Modifier.height(6.dp))
                                OutlinedButton(
                                    onClick = {
                                        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${peerSharedContact.email}"))
                                        context.startActivity(intent)
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Outlined.Email, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text(peerSharedContact.email)
                                }
                            }
                        }
                        else -> {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Outlined.Lock,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "+91 ••••• •••••   •   ••••@••••.com",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Phone & email remain masked until both families connect and approve contact sharing.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (interest?.status == InterestStatus.ACCEPTED.name && !iSharedFlag) {
                                Spacer(Modifier.height(10.dp))
                                Button(
                                    onClick = { onShareMyContact(interest) },
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Share My Phone & Email")
                                }
                            }
                        }
                    }
                }
            }

            // Send Interest Box (if not yet sent)
            if (interest == null) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "Send a Warm Rishta Greeting",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = greetingNote,
                            onValueChange = { if (it.length <= 240) greetingNote = it },
                            label = { Text("Personal note (optional)") },
                            minLines = 2,
                            maxLines = 3,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = { onSendInterest(greetingNote) },
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("detail_send_interest_button")
                        ) {
                            Icon(Icons.Rounded.FavoriteBorder, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Send Interest to ${candidate.displayName.substringBefore(' ')}")
                        }
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Rounded.Favorite,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Interest Status: ${InterestStatus.safeParse(interest.status).label}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
            OutlinedButton(
                onClick = { showSafetyDialog = true },
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("detail_safety_bottom_button")
            ) {
                Icon(
                    Icons.Outlined.Flag,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Report or Block Member",
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(Modifier.height(18.dp))
        }
    }

    if (showSafetyDialog) {
        ReportBlockDialog(
            memberName = candidate.displayName,
            isSample = candidate.samplePreview,
            onDismiss = { showSafetyDialog = false },
            onSubmitReport = onReportUser,
            onBlockOnly = onBlockUser
        )
    }
}

@Composable
private fun HarmonyBar(label: String, score: Int) {
    Column(modifier = Modifier.padding(vertical = 5.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                "$score%",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
        }
        Spacer(Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { (score / 100f).coerceIn(0f, 1f) },
            color = if (score >= 88) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondary,
            trackColor = MaterialTheme.colorScheme.outlineVariant,
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(50))
        )
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
