package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AccountSubscription
import com.example.data.PlanCode
import com.example.data.PlayBillingStatus
import com.example.ui.components.BadgeChip

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MembershipScreen(
    account: AccountSubscription?,
    trialDaysLeft: Int,
    isSaving: Boolean,
    billingStatus: PlayBillingStatus,
    playFormattedPrices: Map<PlanCode, String>,
    onRestorePurchases: () -> Unit,
    onSelectPlan: (PlanCode) -> Unit
) {
    val activePlan = PlanCode.safeParse(account?.planCode)
    val isPlayReady = billingStatus == PlayBillingStatus.READY
    val bannerPreview = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_phulkari_banner)
    } else null

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = "ਮਹਿਫ਼ਿਲ • Membership",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = "RishteHub Mehfil Plans",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        // Phulkari Hero Banner Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(24.dp))
            ) {
                AsyncImage(
                    model = R.drawable.img_phulkari_banner,
                    contentDescription = stringResource(R.string.content_desc_phulkari_banner),
                    placeholder = bannerPreview,
                    error = bannerPreview,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                0.0f to Color(0xEC320712),
                                0.62f to Color(0xCC4A0B1B),
                                1.0f to Color(0x554A0B1B)
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    BadgeChip(
                        label = if (activePlan == PlanCode.TRIAL_7D) "$trialDaysLeft Days Free Remaining" else "Active: ${activePlan.badgeLabel}",
                        containerColor = Color(0xFFE2B354),
                        contentColor = Color(0xFF281200),
                        icon = Icons.Rounded.WorkspacePremium
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "7 Days Free,\nThen Honest Pricing",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color(0xFFFFF8EE)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Start at ₹59 for your 1st month, ₹129/mo from month 2 — or save 35% at ₹999/year.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFF3E2DA),
                        modifier = Modifier.fillMaxWidth(0.76f)
                    )
                }
            }
        }

        // Visual Pricing Timeline Strip
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Your Membership Journey",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TimelineStep("Days 1–7", "₹0", "Free Trial", true, Modifier.weight(1f))
                        TimelineStep("Month 1", "₹59", "Intro Rate", activePlan == PlanCode.FIRST_MONTH_59, Modifier.weight(1f))
                        TimelineStep("Month 2+", "₹129", "Per Month", activePlan == PlanCode.STANDARD_129, Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Or lock the Annual Royal Plan at ₹999/year (~₹83/month — Save 35% vs ₹129/month!)",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                        )
                    }
                }
            }
        }

        // Google Play Billing Status, Accepted Methods & Restore Card
        item {
            val badgeLabel = when (billingStatus) {
                PlayBillingStatus.READY -> "Play Billing Live"
                PlayBillingStatus.PRODUCTS_NOT_CREATED -> "Setup Pending"
                PlayBillingStatus.CONNECTING -> "Connecting…"
                PlayBillingStatus.UNAVAILABLE -> "Preview Mode"
            }
            val noticeRes = when (billingStatus) {
                PlayBillingStatus.READY -> R.string.billing_ready_notice
                PlayBillingStatus.PRODUCTS_NOT_CREATED,
                PlayBillingStatus.CONNECTING -> R.string.billing_setup_notice
                PlayBillingStatus.UNAVAILABLE -> R.string.billing_unavailable_notice
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (isPlayReady) Icons.Rounded.VerifiedUser else Icons.Outlined.Info,
                                contentDescription = null,
                                tint = if (isPlayReady) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Google Play Billing",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        BadgeChip(
                            label = badgeLabel,
                            containerColor = when (billingStatus) {
                                PlayBillingStatus.READY -> MaterialTheme.colorScheme.tertiaryContainer
                                PlayBillingStatus.PRODUCTS_NOT_CREATED,
                                PlayBillingStatus.CONNECTING -> MaterialTheme.colorScheme.secondaryContainer
                                PlayBillingStatus.UNAVAILABLE -> MaterialTheme.colorScheme.surfaceVariant
                            },
                            contentColor = when (billingStatus) {
                                PlayBillingStatus.READY -> MaterialTheme.colorScheme.onTertiaryContainer
                                PlayBillingStatus.PRODUCTS_NOT_CREATED,
                                PlayBillingStatus.CONNECTING -> MaterialTheme.colorScheme.onSecondaryContainer
                                PlayBillingStatus.UNAVAILABLE -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                    Text(
                        text = stringResource(noticeRes),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("UPI", "GPay", "PhonePe", "Cards", "Play Balance").forEach { method ->
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = method,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                    val lastNote = account?.demoModeNote.orEmpty()
                    if (lastNote.startsWith("Google Play")) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = lastNote,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = onRestorePurchases,
                        enabled = !isSaving,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("restore_purchases_button")
                    ) {
                        Icon(
                            Icons.Rounded.Restore,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Restore Google Play Purchases")
                    }
                }
            }
        }

        // Plan Cards
        item {
            PlanOptionCard(
                title = "7-Day Free Trial",
                price = "₹0",
                cadence = "for first 7 days",
                subtitle = "Full exploration across all 22 languages & 60+ cities, Saanjh Score, shortlist & family notes.",
                features = listOf(
                    "Unlimited pan-India profile browsing",
                    "Saanjh 4-pillar harmony breakdown",
                    "Send & accept Rishta greetings",
                    "Consent-gated private contact sharing"
                ),
                isSelected = activePlan == PlanCode.TRIAL_7D,
                highlightBadge = "$trialDaysLeft days left",
                isPrimaryAccent = false,
                ctaLabel = "Switch to Free Trial",
                showLockIcon = false,
                enabled = !isSaving,
                testTag = "plan_trial_7d",
                onClick = { onSelectPlan(PlanCode.TRIAL_7D) }
            )
        }

        item {
            val introPrice = playFormattedPrices[PlanCode.FIRST_MONTH_59] ?: "₹59"
            val introReady = playFormattedPrices.containsKey(PlanCode.FIRST_MONTH_59)
            PlanOptionCard(
                title = "First Month Introductory",
                price = introPrice,
                cadence = "1st month • then ₹129/mo",
                subtitle = "Special welcome rate for your first 30 days. Continues at ₹129/month from month 2 onwards.",
                features = listOf(
                    "Everything in Free Trial",
                    "Plus Member crown badge on your card",
                    "Priority visibility in city & language filters",
                    "Direct Family Biodata Card sharing"
                ),
                isSelected = activePlan == PlanCode.FIRST_MONTH_59,
                highlightBadge = "54% Off 1st Month",
                isPrimaryAccent = true,
                ctaLabel = if (introReady) "Subscribe $introPrice • Google Play" else "Select Preview Plan",
                showLockIcon = introReady,
                enabled = !isSaving,
                testTag = "plan_first_month_59",
                onClick = { onSelectPlan(PlanCode.FIRST_MONTH_59) }
            )
        }

        item {
            val monthlyPrice = playFormattedPrices[PlanCode.STANDARD_129] ?: "₹129"
            val monthlyReady = playFormattedPrices.containsKey(PlanCode.STANDARD_129)
            PlanOptionCard(
                title = "Monthly Heritage Plan",
                price = monthlyPrice,
                cadence = "per month (month 2+)",
                subtitle = "Flexible ongoing monthly membership with full advance matchmaking features and cancel anytime.",
                features = listOf(
                    "Saanjh Plus badge on your profile",
                    "Unlimited Rishta interests & notes",
                    "Priority placement in Discover feed",
                    "Private family contact vault controls"
                ),
                isSelected = activePlan == PlanCode.STANDARD_129,
                highlightBadge = null,
                isPrimaryAccent = false,
                ctaLabel = if (monthlyReady) "Subscribe $monthlyPrice • Google Play" else "Select Preview Plan",
                showLockIcon = monthlyReady,
                enabled = !isSaving,
                testTag = "plan_standard_129",
                onClick = { onSelectPlan(PlanCode.STANDARD_129) }
            )
        }

        item {
            val yearlyPrice = playFormattedPrices[PlanCode.YEARLY_999] ?: "₹999"
            val yearlyReady = playFormattedPrices.containsKey(PlanCode.YEARLY_999)
            PlanOptionCard(
                title = "Annual Royal Plan",
                price = yearlyPrice,
                cadence = "per year (~₹83/mo)",
                subtitle = "Our best value for serious families — a full year of heritage matchmaking with gold Royal status.",
                features = listOf(
                    "Save ₹549/year compared to ₹129/mo",
                    "Gold Royal Member crown badge",
                    "Top priority across all Indian cities",
                    "Complete year of family-safe matching"
                ),
                isSelected = activePlan == PlanCode.YEARLY_999,
                highlightBadge = "Best Value • Save 35%",
                isPrimaryAccent = true,
                ctaLabel = if (yearlyReady) "Subscribe $yearlyPrice • Google Play" else "Select Preview Plan",
                showLockIcon = yearlyReady,
                enabled = !isSaving,
                testTag = "plan_yearly_999",
                onClick = { onSelectPlan(PlanCode.YEARLY_999) }
            )
        }
    }
}

@Composable
private fun TimelineStep(
    step: String,
    price: String,
    sub: String,
    active: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        border = BorderStroke(
            1.dp,
            if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = step,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = price,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = sub,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun PlanOptionCard(
    title: String,
    price: String,
    cadence: String,
    subtitle: String,
    features: List<String>,
    isSelected: Boolean,
    highlightBadge: String?,
    isPrimaryAccent: Boolean,
    ctaLabel: String,
    showLockIcon: Boolean,
    enabled: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isSelected || isPrimaryAccent) 1.5.dp else 1.dp,
            color = when {
                isSelected -> MaterialTheme.colorScheme.tertiary
                isPrimaryAccent -> MaterialTheme.colorScheme.secondary
                else -> MaterialTheme.colorScheme.outlineVariant
            }
        )
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (isSelected) {
                    BadgeChip(
                        label = "Active",
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        icon = Icons.Rounded.CheckCircle
                    )
                } else if (highlightBadge != null) {
                    BadgeChip(
                        label = highlightBadge,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = price,
                    style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = cadence,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 5.dp)
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))
            features.forEach { feat ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 3.dp)
                ) {
                    Icon(
                        Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = feat,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            if (isSelected) {
                OutlinedButton(
                    onClick = {},
                    enabled = false,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag(testTag)
                ) {
                    Text("Current Plan")
                }
            } else {
                Button(
                    onClick = onClick,
                    enabled = enabled,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isPrimaryAccent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                        contentColor = if (isPrimaryAccent) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag(testTag)
                ) {
                    if (showLockIcon) {
                        Icon(
                            Icons.Rounded.Lock,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(ctaLabel)
                }
            }
        }
    }
}
