package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ContactPref
import com.example.data.InterestRequest
import com.example.data.InterestStatus
import com.example.data.SharedContact
import com.example.data.ShortlistItem
import com.example.ui.components.BadgeChip
import com.example.ui.components.EmptyHeritageState
import com.example.ui.components.MemberAvatar

@Composable
fun InterestsScreen(
    currentUserId: String,
    interests: List<InterestRequest>,
    shortlist: List<ShortlistItem>,
    sharedContactsCache: Map<String, SharedContact>,
    onRespondInterest: (String, Boolean) -> Unit,
    onShareContact: (InterestRequest) -> Unit,
    onRevokeContact: (InterestRequest) -> Unit,
    onLoadPeerContact: (String) -> Unit,
    onSaveFamilyNote: (String, String) -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var editingNoteFor by remember { mutableStateOf<ShortlistItem?>(null) }

    val received = remember(interests, currentUserId) {
        interests.filter { it.receiverId == currentUserId && it.status == InterestStatus.PENDING.name }
    }
    val sent = remember(interests, currentUserId) {
        interests.filter { it.senderId == currentUserId && it.status != InterestStatus.ACCEPTED.name }
    }
    val connected = remember(interests) {
        interests.filter { it.status == InterestStatus.ACCEPTED.name }
    }

    val tabs = listOf(
        "Received (${received.size})",
        "Sent (${sent.size})",
        "Connected (${connected.size})",
        "Chuninda (${shortlist.size})"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 6.dp)) {
            Text(
                text = "ਰਿਸ਼ਤੇ • Connections",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary
            )
            Text(
                text = "Rishte & Shortlist",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        PrimaryScrollableTabRow(
            selectedTabIndex = selectedTab,
            edgePadding = 16.dp,
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = {
                        Text(
                            text = title,
                            maxLines = 1,
                            style = MaterialTheme.typography.labelLarge
                        )
                    },
                    modifier = Modifier.testTag("interests_tab_$idx")
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedTab) {
                0 -> {
                    if (received.isEmpty()) {
                        item {
                            EmptyHeritageState(
                                icon = Icons.Rounded.FavoriteBorder,
                                title = "No Pending Requests",
                                subtitle = "When families send you a Rishta greeting, you can review and accept or decline right here."
                            )
                        }
                    } else {
                        items(received, key = { it.id }) { req ->
                            InterestCard(
                                peerName = req.senderName,
                                peerAge = req.senderAge,
                                peerCity = req.senderCity,
                                peerLanguage = req.senderLanguage,
                                peerProfession = req.senderProfession,
                                peerAvatarKey = req.senderAvatarKey,
                                message = req.message,
                                status = InterestStatus.safeParse(req.status),
                                showAcceptActions = true,
                                isConnected = false,
                                iShared = false,
                                peerShared = false,
                                peerContact = null,
                                onAccept = { onRespondInterest(req.id, true) },
                                onDecline = { onRespondInterest(req.id, false) },
                                onShareContact = {},
                                onRevokeContact = {},
                                onViewPeerContact = {},
                                onDial = {},
                                onEmail = {}
                            )
                        }
                    }
                }
                1 -> {
                    if (sent.isEmpty()) {
                        item {
                            EmptyHeritageState(
                                icon = Icons.Rounded.FavoriteBorder,
                                title = "No Sent Interests Yet",
                                subtitle = "Browse Discover and tap Connect to send a thoughtful greeting to families."
                            )
                        }
                    } else {
                        items(sent, key = { it.id }) { req ->
                            InterestCard(
                                peerName = req.receiverName,
                                peerAge = req.receiverAge,
                                peerCity = req.receiverCity,
                                peerLanguage = req.receiverLanguage,
                                peerProfession = req.receiverProfession,
                                peerAvatarKey = req.receiverAvatarKey,
                                message = req.message,
                                status = InterestStatus.safeParse(req.status),
                                showAcceptActions = false,
                                isConnected = false,
                                iShared = false,
                                peerShared = false,
                                peerContact = null,
                                onAccept = {},
                                onDecline = {},
                                onShareContact = {},
                                onRevokeContact = {},
                                onViewPeerContact = {},
                                onDial = {},
                                onEmail = {}
                            )
                        }
                    }
                }
                2 -> {
                    if (connected.isEmpty()) {
                        item {
                            EmptyHeritageState(
                                icon = Icons.Rounded.Shield,
                                title = "No Connected Matches Yet",
                                subtitle = "Once an interest is mutually accepted, both families can safely share phone numbers and emails here."
                            )
                        }
                    } else {
                        items(connected, key = { it.id }) { req ->
                            val isSender = req.senderId == currentUserId
                            val peerUid = if (isSender) req.receiverId else req.senderId
                            val iShared = if (isSender) req.senderContactShared else req.receiverContactShared
                            val peerShared = if (isSender) req.receiverContactShared else req.senderContactShared
                            val peerContact = sharedContactsCache[peerUid]

                            InterestCard(
                                peerName = if (isSender) req.receiverName else req.senderName,
                                peerAge = if (isSender) req.receiverAge else req.senderAge,
                                peerCity = if (isSender) req.receiverCity else req.senderCity,
                                peerLanguage = if (isSender) req.receiverLanguage else req.senderLanguage,
                                peerProfession = if (isSender) req.receiverProfession else req.senderProfession,
                                peerAvatarKey = if (isSender) req.receiverAvatarKey else req.senderAvatarKey,
                                message = req.message,
                                status = InterestStatus.ACCEPTED,
                                showAcceptActions = false,
                                isConnected = true,
                                iShared = iShared,
                                peerShared = peerShared,
                                peerContact = peerContact,
                                onAccept = {},
                                onDecline = {},
                                onShareContact = { onShareContact(req) },
                                onRevokeContact = { onRevokeContact(req) },
                                onViewPeerContact = { onLoadPeerContact(peerUid) },
                                onDial = { phone ->
                                    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")))
                                },
                                onEmail = { email ->
                                    context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$email")))
                                }
                            )
                        }
                    }
                }
                else -> {
                    if (shortlist.isEmpty()) {
                        item {
                            EmptyHeritageState(
                                icon = Icons.Outlined.BookmarkBorder,
                                title = "Your Chuninda Shortlist Is Empty",
                                subtitle = "Bookmark favorite matches to save them privately and record family notes."
                            )
                        }
                    } else {
                        items(shortlist, key = { it.targetUserId.ifEmpty { it.id } }) { item ->
                            ShortlistCard(
                                item = item,
                                onEditNote = { editingNoteFor = item }
                            )
                        }
                    }
                }
            }
        }
    }

    if (editingNoteFor != null) {
        val target = editingNoteFor!!
        var noteText by remember(target.targetUserId) { mutableStateOf(target.familyNote) }
        AlertDialog(
            onDismissRequest = { editingNoteFor = null },
            title = { Text("Family Note • ${target.displayName}") },
            text = {
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { if (it.length <= 300) noteText = it },
                    label = { Text("Private note (visible only to you)") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    onSaveFamilyNote(target.targetUserId, noteText)
                    editingNoteFor = null
                }) {
                    Text("Save Note")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingNoteFor = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun InterestCard(
    peerName: String,
    peerAge: Long,
    peerCity: String,
    peerLanguage: String,
    peerProfession: String,
    peerAvatarKey: String,
    message: String,
    status: InterestStatus,
    showAcceptActions: Boolean,
    isConnected: Boolean,
    iShared: Boolean,
    peerShared: Boolean,
    peerContact: SharedContact?,
    onAccept: () -> Unit,
    onDecline: () -> Unit,
    onShareContact: () -> Unit,
    onRevokeContact: () -> Unit,
    onViewPeerContact: () -> Unit,
    onDial: (String) -> Unit,
    onEmail: (String) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MemberAvatar(
                    avatarKey = peerAvatarKey,
                    gender = if (peerAvatarKey.contains("groom")) "GROOM" else "BRIDE",
                    displayName = peerName,
                    size = 60.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "$peerName, $peerAge",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        BadgeChip(
                            label = status.label,
                            containerColor = when (status) {
                                InterestStatus.ACCEPTED -> MaterialTheme.colorScheme.tertiaryContainer
                                InterestStatus.DECLINED -> MaterialTheme.colorScheme.errorContainer
                                InterestStatus.PENDING -> MaterialTheme.colorScheme.secondaryContainer
                            },
                            contentColor = when (status) {
                                InterestStatus.ACCEPTED -> MaterialTheme.colorScheme.onTertiaryContainer
                                InterestStatus.DECLINED -> MaterialTheme.colorScheme.onErrorContainer
                                InterestStatus.PENDING -> MaterialTheme.colorScheme.onSecondaryContainer
                            }
                        )
                    }
                    Text(
                        text = "$peerCity • $peerLanguage",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = peerProfession,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            if (message.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                ) {
                    Text(
                        text = "\"$message\"",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            if (showAcceptActions) {
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onDecline,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Decline")
                    }
                    Button(
                        onClick = onAccept,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Accept")
                    }
                }
            }

            if (isConnected) {
                Spacer(Modifier.height(12.dp))
                if (!iShared) {
                    Button(
                        onClick = onShareContact,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Shield, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Share My Phone & Email")
                    }
                } else {
                    OutlinedButton(
                        onClick = onRevokeContact,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Contact Shared • Tap to Revoke")
                    }
                }

                Spacer(Modifier.height(8.dp))
                if (peerShared && peerContact == null) {
                    Button(
                        onClick = onViewPeerContact,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Unlock Their Contact Card", color = MaterialTheme.colorScheme.onSecondary)
                    }
                } else if (peerContact != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "Preference: ${ContactPref.safeParse(peerContact.contactPref).label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (peerContact.phone.isNotBlank()) {
                                    OutlinedButton(
                                        onClick = { onDial(peerContact.phone) },
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Outlined.Phone, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Call", maxLines = 1)
                                    }
                                }
                                if (peerContact.email.isNotBlank()) {
                                    OutlinedButton(
                                        onClick = { onEmail(peerContact.email) },
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Outlined.Email, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Email", maxLines = 1)
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Text(
                        text = "Waiting for them to approve sharing their phone & email.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun ShortlistCard(
    item: ShortlistItem,
    onEditNote: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MemberAvatar(
                    avatarKey = item.avatarKey,
                    gender = item.gender,
                    displayName = item.displayName,
                    size = 58.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${item.displayName}, ${item.age}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${item.city}, ${item.state} • ${item.motherTongue}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = item.profession,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = item.familyNote.ifBlank { "No private family note added yet." },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (item.familyNote.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = onEditNote) {
                        Icon(Icons.Outlined.EditNote, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Note")
                    }
                }
            }
        }
    }
}
