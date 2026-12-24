package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AccountSubscription
import com.example.data.DiscoveryFilters
import com.example.data.Gender
import com.example.data.IndiaCatalog
import com.example.data.InterestRequest
import com.example.data.PlanCode
import com.example.data.PublicProfile
import com.example.data.ShortlistItem
import com.example.data.UiState
import com.example.ui.components.BadgeChip
import com.example.ui.components.EmptyHeritageState
import com.example.ui.components.HeritageFilterPill
import com.example.ui.components.MemberAvatar
import com.example.ui.components.MembershipCrownBadge
import com.example.ui.components.SaanjhScoreRing
import com.example.ui.components.SearchablePickerDialog
import com.example.ui.components.VerifiedSeal

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DiscoverScreen(
    myProfile: PublicProfile?,
    account: AccountSubscription?,
    trialDaysLeft: Int,
    profilesState: UiState<List<PublicProfile>>,
    filteredProfiles: List<PublicProfile>,
    shortlist: List<ShortlistItem>,
    interests: List<InterestRequest>,
    filters: DiscoveryFilters,
    greetingLanguage: String,
    currentUserId: String,
    onGreetingLanguageChange: (String) -> Unit,
    onUpdateFilters: ((DiscoveryFilters) -> DiscoveryFilters) -> Unit,
    onOpenProfile: (PublicProfile) -> Unit,
    onToggleShortlist: (PublicProfile) -> Unit,
    onQuickInterest: (PublicProfile) -> Unit,
    onNavigateToMembership: () -> Unit,
    onNavigateToProfile: () -> Unit
) {
    var showLanguagePicker by remember { mutableStateOf(false) }
    var showCityPicker by remember { mutableStateOf(false) }
    var showGreetingPicker by remember { mutableStateOf(false) }

    val (greetingText, nativeScript) = remember(greetingLanguage) {
        IndiaCatalog.greetingForLanguage(greetingLanguage)
    }
    val shortlistIds = remember(shortlist) { shortlist.map { it.targetUserId }.toSet() }
    val sentIds = remember(interests, currentUserId) {
        interests.filter { it.senderId == currentUserId }.map { it.receiverId }.toSet()
    }
    val planCode = PlanCode.safeParse(account?.planCode)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Heritage Greeting Header + Plan Pill
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { showGreetingPicker = true }
                            .padding(vertical = 2.dp)
                    ) {
                        Text(
                            text = "$greetingText • $nativeScript",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Icon(
                            Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Switch greeting language",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = if (myProfile != null) "Find Your Rishta" else "Welcome to RishteHub",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onNavigateToMembership)
                        .testTag("discover_plan_badge")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            Icons.Rounded.WorkspacePremium,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (planCode == PlanCode.TRIAL_7D) "${trialDaysLeft}d Free" else planCode.badgeLabel,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
        }

        // 2. Onboarding Prompt Card (if user hasn't created their profile yet)
        if (myProfile == null) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = Color.Transparent
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFF6B1224), Color(0xFF932037))
                                ),
                                RoundedCornerShape(20.dp)
                            )
                            .padding(18.dp)
                    ) {
                        Column {
                            Text(
                                text = "Complete Your Heritage Profile",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color(0xFFFFF6E8)
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Add your language, city, family values, and private phone/email to unlock personalized Saanjh Scores and send interests.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFF0DADA)
                            )
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = onNavigateToProfile,
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFE2B354),
                                    contentColor = Color(0xFF2B1200)
                                ),
                                modifier = Modifier.testTag("complete_profile_cta")
                            ) {
                                Text("Create Profile Now", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }

        // 3. Search Bar
        item {
            OutlinedTextField(
                value = filters.query,
                onValueChange = { q -> onUpdateFilters { it.copy(query = q) } },
                placeholder = { Text("Search name, city, language or career…") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("discover_search_input")
            )
        }

        // 4. Filter Pills (Gender + Pan-India Language & City Pickers)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HeritageFilterPill("All", filters.gender == "ALL", {
                    onUpdateFilters { it.copy(gender = "ALL") }
                }, "filter_gender_all")
                HeritageFilterPill("Brides", filters.gender == Gender.BRIDE.name, {
                    onUpdateFilters { it.copy(gender = Gender.BRIDE.name) }
                }, "filter_gender_bride")
                HeritageFilterPill("Grooms", filters.gender == Gender.GROOM.name, {
                    onUpdateFilters { it.copy(gender = Gender.GROOM.name) }
                }, "filter_gender_groom")
                HeritageFilterPill(
                    text = if (filters.language == "All Languages") "Language ▾" else "${filters.language} ▾",
                    selected = filters.language != "All Languages",
                    onClick = { showLanguagePicker = true },
                    testTag = "filter_language_picker"
                )
                HeritageFilterPill(
                    text = if (filters.city == "All Cities") "City ▾" else "${filters.city} ▾",
                    selected = filters.city != "All Cities",
                    onClick = { showCityPicker = true },
                    testTag = "filter_city_picker"
                )
            }
        }

        // 5. Optional Sample Directory Toggle Strip (transparent preview mode)
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                        Text(
                            text = "Sample Preview Directory",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Toggle clearly labeled sample profiles from Chandigarh, Bengaluru, Pune, Kolkata & Ahmedabad.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = filters.showSamples,
                        onCheckedChange = { checked ->
                            onUpdateFilters { it.copy(showSamples = checked) }
                        },
                        modifier = Modifier.testTag("toggle_sample_profiles")
                    )
                }
            }
        }

        // 6. Content State
        when (profilesState) {
            is UiState.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            is UiState.Error -> {
                item {
                    EmptyHeritageState(
                        icon = Icons.Rounded.Groups,
                        title = "Couldn't Load Profiles",
                        subtitle = profilesState.message
                    )
                }
            }
            is UiState.Success -> {
                if (filteredProfiles.isEmpty()) {
                    item {
                        val hasFilters = filters.query.isNotBlank() ||
                            filters.gender != "ALL" ||
                            filters.language != "All Languages" ||
                            filters.city != "All Cities"
                        EmptyHeritageState(
                            icon = Icons.Rounded.Groups,
                            title = if (hasFilters) "No Matches For This Filter" else "No Live Profiles Yet",
                            subtitle = if (hasFilters) {
                                "Try widening your language or city filter to discover more profiles across India."
                            } else {
                                "You're among the first families on RishteHub! Toggle 'Sample Preview Directory' above to explore the matching experience right away."
                            },
                            actionLabel = if (hasFilters) "Clear Filters" else "Show Sample Previews",
                            onAction = {
                                if (hasFilters) {
                                    onUpdateFilters { DiscoveryFilters(showSamples = it.showSamples) }
                                } else {
                                    onUpdateFilters { it.copy(showSamples = true) }
                                }
                            }
                        )
                    }
                } else {
                    items(filteredProfiles, key = { it.userId.ifEmpty { it.id } }) { candidate ->
                        val targetId = candidate.userId.ifEmpty { candidate.id }
                        val harmony = remember(myProfile, candidate) {
                            IndiaCatalog.computeHarmony(myProfile, candidate)
                        }
                        MatchDiscoveryCard(
                            profile = candidate,
                            harmonyScore = harmony.overallScore,
                            harmonyLabel = harmony.summaryLabel,
                            shortlisted = targetId in shortlistIds,
                            interestSent = targetId in sentIds,
                            onCardClick = { onOpenProfile(candidate) },
                            onShortlistClick = { onToggleShortlist(candidate) },
                            onInterestClick = { onQuickInterest(candidate) }
                        )
                    }
                }
            }
        }
    }

    if (showLanguagePicker) {
        val opts = listOf("All Languages" to "Show all 22 Indian languages + English") +
            IndiaCatalog.LANGUAGES.map { it.name to "${it.nativeScript} • ${it.greeting}" }
        SearchablePickerDialog(
            title = "Filter by Language",
            options = opts,
            selectedValue = filters.language,
            onSelect = { lang -> onUpdateFilters { it.copy(language = lang) } },
            onDismiss = { showLanguagePicker = false }
        )
    }

    if (showCityPicker) {
        val opts = listOf("All Cities" to "Pan-India discovery (60+ cities)") +
            IndiaCatalog.CITIES.map { it.city to "${it.state} • ${it.region}" }
        SearchablePickerDialog(
            title = "Filter by City",
            options = opts,
            selectedValue = filters.city,
            onSelect = { city -> onUpdateFilters { it.copy(city = city) } },
            onDismiss = { showCityPicker = false }
        )
    }

    if (showGreetingPicker) {
        SearchablePickerDialog(
            title = "Greeting Language",
            options = IndiaCatalog.LANGUAGES.map { it.name to "${it.nativeScript} • ${it.greeting}" },
            selectedValue = greetingLanguage,
            onSelect = onGreetingLanguageChange,
            onDismiss = { showGreetingPicker = false }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MatchDiscoveryCard(
    profile: PublicProfile,
    harmonyScore: Int,
    harmonyLabel: String,
    shortlisted: Boolean,
    interestSent: Boolean,
    onCardClick: () -> Unit,
    onShortlistClick: () -> Unit,
    onInterestClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onCardClick)
            .testTag("match_card_${profile.userId.ifEmpty { profile.id }}"),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                MemberAvatar(
                    avatarKey = profile.avatarKey,
                    gender = profile.gender,
                    displayName = profile.displayName,
                    size = 76.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (profile.samplePreview) {
                            BadgeChip(
                                label = stringResource(R.string.sample_badge),
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                        if (profile.verifiedProfile) {
                            VerifiedSeal()
                        }
                        MembershipCrownBadge(profile.membershipBadge)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${profile.displayName}, ${profile.age}",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "${profile.city}, ${profile.state}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Outlined.Translate,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "${profile.motherTongue} • ${IndiaCatalog.formatHeight(profile.heightCm)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    SaanjhScoreRing(score = harmonyScore, size = 54.dp)
                    Text(
                        text = "Saanjh",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Education + Career Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        Icons.Rounded.School,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = profile.education.ifBlank { "Graduate" },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        Icons.Outlined.WorkOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = profile.profession.ifBlank { "Professional" },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (profile.bio.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = profile.bio,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.height(10.dp))
            Text(
                text = harmonyLabel,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.tertiary
            )
            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onShortlistClick,
                    modifier = Modifier.testTag("shortlist_button")
                ) {
                    Icon(
                        imageVector = if (shortlisted) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = if (shortlisted) "Remove from shortlist" else "Save to shortlist",
                        tint = if (shortlisted) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedButton(
                    onClick = onCardClick,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("View Profile", maxLines = 1)
                }
                Button(
                    onClick = onInterestClick,
                    enabled = !interestSent,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("send_interest_button")
                ) {
                    Icon(
                        imageVector = if (interestSent) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (interestSent) "Sent" else "Connect", maxLines = 1)
                }
            }
        }
    }
}
