package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ReportReason

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReportBlockDialog(
    memberName: String,
    isSample: Boolean,
    onDismiss: () -> Unit,
    onSubmitReport: (ReportReason, String, Boolean) -> Unit,
    onBlockOnly: () -> Unit
) {
    var selectedReason by remember { mutableStateOf(ReportReason.FAKE_PROFILE) }
    var details by remember { mutableStateOf("") }
    var alsoBlock by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                Icons.Outlined.Flag,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error
            )
        },
        title = {
            Text(
                text = "Safety Options for ${memberName.substringBefore(' ')}",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (isSample) {
                    Text(
                        text = "This is a Sample Preview profile. Report and Block controls apply to real live members.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        text = "Select a reason to report this profile confidentially. Our team never shares your identity with the reported member.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ReportReason.entries.forEach { reason ->
                            HeritageFilterPill(
                                text = reason.label,
                                selected = selectedReason == reason,
                                onClick = { selectedReason = reason },
                                testTag = "report_reason_${reason.name}"
                            )
                        }
                    }
                    OutlinedTextField(
                        value = details,
                        onValueChange = { if (it.length <= 300) details = it },
                        label = { Text("Details (optional, max 300 chars)") },
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("report_details_input")
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Checkbox(
                            checked = alsoBlock,
                            onCheckedChange = { alsoBlock = it },
                            modifier = Modifier.testTag("report_also_block_checkbox")
                        )
                        Text(
                            text = "Also block & hide this member",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    OutlinedButton(
                        onClick = {
                            onBlockOnly()
                            onDismiss()
                        },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("block_member_only_button")
                    ) {
                        Icon(Icons.Outlined.Block, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Just Block Member")
                    }
                }
            }
        },
        confirmButton = {
            if (!isSample) {
                Button(
                    onClick = {
                        onSubmitReport(selectedReason, details, alsoBlock)
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.testTag("submit_report_button")
                ) {
                    Text("Submit Report")
                }
            } else {
                TextButton(onClick = onDismiss) { Text("Close") }
            }
        },
        dismissButton = {
            if (!isSample) {
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        }
    )
}

@Composable
fun PrivacyPolicyDialog(
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                Icons.Rounded.Shield,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.tertiary
            )
        },
        title = { Text("Privacy Policy & Terms") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PolicySection(
                    title = "1. What We Store",
                    body = "RishteHub uses Google Sign-In for authentication. Your public matrimony card (name, age, city, mother tongue, education, profession, interests) is visible only to signed-in members when Discover visibility is on."
                )
                PolicySection(
                    title = "2. Private Contact Vault",
                    body = "Your mobile number, family contact number, and email live in a strictly owner-only vault. Other members can see them only after you accept an interest and explicitly tap Share My Contact."
                )
                PolicySection(
                    title = "3. Selected Portrait Photo",
                    body = "Photos chosen via Android Photo Picker are stored locally on your device for preview and are not uploaded publicly."
                )
                PolicySection(
                    title = "4. Safety, Blocking & Respect",
                    body = "RishteHub is for genuine 18+ matrimonial introductions only. You may block or confidentially report any profile directly from their Profile Story screen."
                )
                PolicySection(
                    title = "5. Account & Data Deletion",
                    body = "You can delete your profile, private contact vault, shortlist, blocked list, and mutual interest records anytime using Delete My Account in Profile → Safety & Legal."
                )
                PolicySection(
                    title = "6. Membership & Razorpay Payments",
                    body = "RishteHub supports Razorpay Checkout (UPI, Cards, NetBanking) when configured. Payment processing is handled directly by Razorpay over encrypted HTTPS; RishteHub never stores your card, CVV, or UPI PIN. When unconfigured, plans operate in free preview mode."
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(50),
                modifier = Modifier.testTag("privacy_dialog_close_button")
            ) {
                Text("Got It")
            }
        }
    )
}

@Composable
private fun PolicySection(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun DeleteAccountDialog(
    isDeleting: Boolean,
    onDismiss: () -> Unit,
    onConfirmDelete: () -> Unit
) {
    var confirmChecked by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = { if (!isDeleting) onDismiss() },
        icon = {
            Icon(
                Icons.Outlined.DeleteForever,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error
            )
        },
        title = { Text("Delete My RishteHub Account?") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "This permanently deletes your public matrimony profile, private phone/email vault, shortlist, family notes, blocked list, and local preview photo, then signs you out.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Note: If your Google Sign-In session is older, your cloud profile and private data are wiped immediately and you will be signed out; re-signing in lets you delete the empty Auth login record if desired.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = confirmChecked,
                        enabled = !isDeleting,
                        onCheckedChange = { confirmChecked = it },
                        modifier = Modifier.testTag("delete_account_confirm_checkbox")
                    )
                    Text(
                        text = "I understand this cannot be undone.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmDelete,
                enabled = confirmChecked && !isDeleting,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ),
                shape = RoundedCornerShape(50),
                modifier = Modifier.testTag("confirm_delete_account_button")
            ) {
                Text(if (isDeleting) "Deleting…" else "Delete Permanently")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isDeleting
            ) {
                Text("Cancel")
            }
        }
    )
}
