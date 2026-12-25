package com.example.ui.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.Policy
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AccountSubscription
import com.example.data.BlockedUser
import com.example.data.ContactInfo
import com.example.data.ContactPref
import com.example.data.Gender
import com.example.data.IndiaCatalog
import com.example.data.MaritalStatus
import com.example.data.MembershipBadge
import com.example.data.PlanCode
import com.example.data.ProfileFor
import com.example.data.PublicProfile
import com.example.ui.components.DeleteAccountDialog
import com.example.ui.components.HeritageFilterPill
import com.example.ui.components.MemberAvatar
import com.example.ui.components.PrivacyPolicyDialog
import com.example.ui.components.SearchablePickerDialog
import com.example.ui.components.shareBiodata
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    currentUserId: String,
    defaultEmail: String,
    defaultName: String,
    myProfile: PublicProfile?,
    myContact: ContactInfo?,
    account: AccountSubscription?,
    blockedUsers: List<BlockedUser>,
    isSaving: Boolean,
    onSaveProfile: (PublicProfile) -> Unit,
    onSaveContact: (String, String, String, ContactPref) -> Unit,
    onUnblockUser: (BlockedUser) -> Unit,
    onDeleteAccount: (() -> Unit) -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val localPhotoFile = remember(currentUserId) {
        File(context.filesDir, "avatar_$currentUserId.jpg")
    }
    var localPhotoPath by remember(currentUserId) {
        mutableStateOf(if (localPhotoFile.exists()) localPhotoFile.absolutePath else null)
    }

    // Zero-permission Android Photo Picker (Play Policy Compliant)
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            saveUriToInternalFile(context, uri, localPhotoFile)?.let { path ->
                localPhotoPath = path
            }
        }
    }

    // Editable Public Profile state
    var displayName by remember { mutableStateOf(myProfile?.displayName ?: defaultName) }
    var ageText by remember { mutableStateOf((myProfile?.age ?: 26L).toString()) }
    var gender by remember { mutableStateOf(Gender.safeParse(myProfile?.gender)) }
    var profileFor by remember { mutableStateOf(ProfileFor.safeParse(myProfile?.profileFor)) }
    var motherTongue by remember { mutableStateOf(myProfile?.motherTongue ?: "Punjabi") }
    var city by remember { mutableStateOf(myProfile?.city ?: "Chandigarh") }
    var education by remember { mutableStateOf(myProfile?.education ?: "") }
    var profession by remember { mutableStateOf(myProfile?.profession ?: "") }
    var incomeRange by remember { mutableStateOf(myProfile?.incomeRange ?: IndiaCatalog.INCOME_BANDS[0]) }
    var maritalStatus by remember { mutableStateOf(MaritalStatus.safeParse(myProfile?.maritalStatus)) }
    var heightCm by remember { mutableFloatStateOf((myProfile?.heightCm ?: 168L).toFloat()) }
    var diet by remember { mutableStateOf(myProfile?.diet ?: IndiaCatalog.DIET_OPTIONS[0]) }
    var community by remember { mutableStateOf(myProfile?.community ?: "Open to All") }
    var familyType by remember { mutableStateOf(myProfile?.familyType ?: IndiaCatalog.FAMILY_TYPES[1]) }
    var bio by remember { mutableStateOf(myProfile?.bio ?: "") }
    var interests by remember { mutableStateOf(myProfile?.interests ?: listOf("Travel", "Music", "Family Values")) }
    var visibleInDiscover by remember { mutableStateOf((myProfile?.visibility ?: "VISIBLE") == "VISIBLE") }

    // Private Contact Vault state
    var phone by remember { mutableStateOf(myContact?.phone ?: "") }
    var email by remember { mutableStateOf(myContact?.email?.ifBlank { defaultEmail } ?: defaultEmail) }
    var familyPhone by remember { mutableStateOf(myContact?.familyPhone ?: "") }
    var contactPref by remember { mutableStateOf(ContactPref.safeParse(myContact?.contactPref)) }

    var showLanguagePicker by remember { mutableStateOf(false) }
    var showCityPicker by remember { mutableStateOf(false) }
    var showDietMenu by remember { mutableStateOf(false) }
    var showIncomeMenu by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(myProfile) {
        if (myProfile != null) {
            displayName = myProfile.displayName
            ageText = myProfile.age.toString()
            gender = Gender.safeParse(myProfile.gender)
            profileFor = ProfileFor.safeParse(myProfile.profileFor)
            motherTongue = myProfile.motherTongue
            city = myProfile.city
            education = myProfile.education
            profession = myProfile.profession
            incomeRange = myProfile.incomeRange.ifBlank { IndiaCatalog.INCOME_BANDS[0] }
            maritalStatus = MaritalStatus.safeParse(myProfile.maritalStatus)
            heightCm = myProfile.heightCm.toFloat()
            diet = myProfile.diet.ifBlank { IndiaCatalog.DIET_OPTIONS[0] }
            community = myProfile.community
            familyType = myProfile.familyType.ifBlank { IndiaCatalog.FAMILY_TYPES[1] }
            bio = myProfile.bio
            interests = myProfile.interests
            visibleInDiscover = myProfile.visibility == "VISIBLE"
        }
    }
    LaunchedEffect(myContact) {
        if (myContact != null) {
            phone = myContact.phone
            email = myContact.email.ifBlank { defaultEmail }
            familyPhone = myContact.familyPhone
            contactPref = ContactPref.safeParse(myContact.contactPref)
        }
    }

    val planBadge = MembershipBadge.fromPlan(PlanCode.safeParse(account?.planCode))

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "ਮੇਰੀ ਪ੍ਰੋਫ਼ਾਈਲ • Account",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "My Profile & Vault",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                OutlinedButton(
                    onClick = onSignOut,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.testTag("sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Sign Out")
                }
            }
        }

        // Avatar Header + Photo Picker + Share Biodata
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    MemberAvatar(
                        avatarKey = if (gender == Gender.GROOM) "groom_classic" else "bride_classic",
                        gender = gender.name,
                        displayName = displayName.ifBlank { "You" },
                        size = 96.dp,
                        localPhotoPath = localPhotoPath
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = displayName.ifBlank { "Your Name" },
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "$city • $motherTongue • ${planBadge.label}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = {
                                photoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.testTag("pick_photo_button")
                        ) {
                            Icon(Icons.Outlined.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Choose Photo")
                        }
                        if (myProfile != null) {
                            OutlinedButton(
                                onClick = { shareBiodata(context, myProfile, myContact) },
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.testTag("share_biodata_button")
                            ) {
                                Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Share Biodata")
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Selected portrait is stored privately on this device for preview.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Private Contact Vault (Strictly Owner-Only PII)
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Private Contact Vault",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = stringResource(R.string.privacy_shield_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { if (it.length <= 20) phone = it },
                        label = { Text("Mobile Number") },
                        placeholder = { Text("+91 98765 43210") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("contact_phone_input")
                    )
                    OutlinedTextField(
                        value = familyPhone,
                        onValueChange = { if (it.length <= 20) familyPhone = it },
                        label = { Text("Parent / Family Number (Optional)") },
                        placeholder = { Text("+91 98111 22334") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = email,
                        onValueChange = { if (it.length <= 120) email = it },
                        label = { Text("Email Address") },
                        placeholder = { Text("name@example.com") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("contact_email_input")
                    )
                    Text("Preferred Contact Style", style = MaterialTheme.typography.labelMedium)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ContactPref.entries.forEach { pref ->
                            HeritageFilterPill(
                                text = pref.label,
                                selected = contactPref == pref,
                                onClick = { contactPref = pref },
                                testTag = "contact_pref_${pref.name}"
                            )
                        }
                    }
                    Button(
                        onClick = { onSaveContact(phone, email, familyPhone, contactPref) },
                        enabled = !isSaving,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("save_contact_button")
                    ) {
                        Text("Save Private Contact Details")
                    }
                }
            }
        }

        // Public Heritage Profile Details
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Public Matrimony Profile",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    OutlinedTextField(
                        value = displayName,
                        onValueChange = { if (it.length <= 60) displayName = it },
                        label = { Text("Full Name") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("profile_name_input")
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = ageText,
                            onValueChange = { v ->
                                if (v.length <= 2 && v.all { it.isDigit() }) ageText = v
                            },
                            label = { Text("Age") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        )
                        Column(modifier = Modifier.weight(2f)) {
                            Text(
                                text = "Height: ${IndiaCatalog.formatHeight(heightCm.toLong())}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Slider(
                                value = heightCm,
                                onValueChange = { heightCm = it },
                                valueRange = 140f..210f
                            )
                        }
                    }

                    Text("Profile Role", style = MaterialTheme.typography.labelMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Gender.entries.forEach { g ->
                            HeritageFilterPill(g.label, gender == g, { gender = g }, "gender_${g.name}")
                        }
                    }

                    Text("Created For", style = MaterialTheme.typography.labelMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ProfileFor.entries.forEach { pf ->
                            HeritageFilterPill(pf.label, profileFor == pf, { profileFor = pf }, "profile_for_${pf.name}")
                        }
                    }

                    // Searchable Mother Tongue & City Selectors
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = motherTongue,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Mother Tongue (22 Indian Languages + English)") },
                            shape = RoundedCornerShape(14.dp),
                            enabled = false,
                            colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                                disabledTextColor = MaterialTheme.colorScheme.onSurface,
                                disabledBorderColor = MaterialTheme.colorScheme.outline,
                                disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clickable { showLanguagePicker = true }
                                .testTag("profile_language_selector")
                        )
                    }
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = "$city, ${IndiaCatalog.stateForCity(city)}",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("City & State (60+ Cities)") },
                            shape = RoundedCornerShape(14.dp),
                            enabled = false,
                            colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                                disabledTextColor = MaterialTheme.colorScheme.onSurface,
                                disabledBorderColor = MaterialTheme.colorScheme.outline,
                                disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clickable { showCityPicker = true }
                                .testTag("profile_city_selector")
                        )
                    }

                    OutlinedTextField(
                        value = education,
                        onValueChange = { if (it.length <= 80) education = it },
                        label = { Text("Highest Education") },
                        placeholder = { Text("e.g., B.Tech, MBA, MBBS") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("profile_education_input")
                    )
                    OutlinedTextField(
                        value = profession,
                        onValueChange = { if (it.length <= 80) profession = it },
                        label = { Text("Profession / Career") },
                        placeholder = { Text("e.g., Software Architect, Doctor") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("profile_profession_input")
                    )

                    ExposedDropdownMenuBox(
                        expanded = showIncomeMenu,
                        onExpandedChange = { showIncomeMenu = it }
                    ) {
                        OutlinedTextField(
                            value = incomeRange,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Annual Income") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(showIncomeMenu) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                        )
                        ExposedDropdownMenu(
                            expanded = showIncomeMenu,
                            onDismissRequest = { showIncomeMenu = false }
                        ) {
                            IndiaCatalog.INCOME_BANDS.forEach { band ->
                                DropdownMenuItem(
                                    text = { Text(band) },
                                    onClick = { incomeRange = band; showIncomeMenu = false }
                                )
                            }
                        }
                    }

                    ExposedDropdownMenuBox(
                        expanded = showDietMenu,
                        onExpandedChange = { showDietMenu = it }
                    ) {
                        OutlinedTextField(
                            value = diet,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Dietary Preference") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(showDietMenu) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                        )
                        ExposedDropdownMenu(
                            expanded = showDietMenu,
                            onDismissRequest = { showDietMenu = false }
                        ) {
                            IndiaCatalog.DIET_OPTIONS.forEach { opt ->
                                DropdownMenuItem(
                                    text = { Text(opt) },
                                    onClick = { diet = opt; showDietMenu = false }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = community,
                        onValueChange = { if (it.length <= 50) community = it },
                        label = { Text("Heritage / Community (Optional)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Marital Status", style = MaterialTheme.typography.labelMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        MaritalStatus.entries.forEach { ms ->
                            HeritageFilterPill(ms.label, maritalStatus == ms, { maritalStatus = ms }, "marital_${ms.name}")
                        }
                    }

                    Text("Family Style", style = MaterialTheme.typography.labelMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        IndiaCatalog.FAMILY_TYPES.forEach { ft ->
                            HeritageFilterPill(ft, familyType == ft, { familyType = ft }, "family_$ft")
                        }
                    }

                    OutlinedTextField(
                        value = bio,
                        onValueChange = { if (it.length <= 500) bio = it },
                        label = { Text("Dil Di Gall • About Me & Family") },
                        placeholder = { Text("Share your values, passions, and what you look for in a partner…") },
                        minLines = 3,
                        maxLines = 5,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Interests (Choose up to 8)", style = MaterialTheme.typography.labelMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        IndiaCatalog.INTEREST_TAGS.forEach { tag ->
                            val selected = tag in interests
                            HeritageFilterPill(
                                text = tag,
                                selected = selected,
                                onClick = {
                                    interests = if (selected) interests - tag
                                    else if (interests.size < 8) interests + tag
                                    else interests
                                },
                                testTag = "interest_$tag"
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Show in Discover", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Pause anytime to hide your profile from discovery.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = visibleInDiscover,
                            onCheckedChange = { visibleInDiscover = it }
                        )
                    }

                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = {
                            val parsedAge = ageText.toLongOrNull()?.coerceIn(18L, 90L) ?: 26L
                            onSaveProfile(
                                PublicProfile(
                                    userId = currentUserId,
                                    displayName = displayName,
                                    age = parsedAge,
                                    gender = gender.name,
                                    profileFor = profileFor.name,
                                    motherTongue = motherTongue,
                                    city = city,
                                    state = IndiaCatalog.stateForCity(city),
                                    education = education,
                                    profession = profession,
                                    incomeRange = incomeRange,
                                    maritalStatus = maritalStatus.name,
                                    heightCm = heightCm.toLong(),
                                    diet = diet,
                                    community = community,
                                    familyType = familyType,
                                    bio = bio,
                                    avatarKey = if (gender == Gender.GROOM) "groom_classic" else "bride_classic",
                                    interests = interests,
                                    partnerPrefLanguages = listOf(motherTongue, "English", "Hindi").distinct().take(5),
                                    partnerPrefCities = listOf(city),
                                    membershipBadge = planBadge.name,
                                    visibility = if (visibleInDiscover) "VISIBLE" else "HIDDEN"
                                )
                            )
                        },
                        enabled = !isSaving,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("save_profile_button")
                    ) {
                        Text(if (myProfile == null) "Publish My Profile" else "Update My Profile")
                    }
                }
            }
        }

        // Safety & Legal (Blocked Members, Privacy Policy, Delete Account)
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Outlined.Policy,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Safety & Legal",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    // Blocked Members List
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Outlined.Block,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Blocked Members (${blockedUsers.size})",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (blockedUsers.isEmpty()) {
                            Text(
                                text = "No members blocked. You can report or block anyone from their Profile Story.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            blockedUsers.forEach { blocked ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                            RoundedCornerShape(12.dp)
                                        )
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = blocked.displayName.ifBlank { "Member" },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    TextButton(
                                        onClick = { onUnblockUser(blocked) },
                                        modifier = Modifier.testTag("unblock_user_${blocked.targetUserId}")
                                    ) {
                                        Text("Unblock")
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    OutlinedButton(
                        onClick = { showPrivacyDialog = true },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("privacy_policy_button")
                    ) {
                        Icon(Icons.Rounded.Shield, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Privacy Policy & Community Terms")
                    }

                    OutlinedButton(
                        onClick = { showDeleteDialog = true },
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.7f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("delete_account_button")
                    ) {
                        Icon(Icons.Outlined.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Delete My Account")
                    }
                }
            }
        }
    }

    if (showLanguagePicker) {
        SearchablePickerDialog(
            title = "Select Mother Tongue",
            options = IndiaCatalog.LANGUAGES.map { it.name to "${it.nativeScript} • ${it.greeting}" },
            selectedValue = motherTongue,
            onSelect = { motherTongue = it },
            onDismiss = { showLanguagePicker = false }
        )
    }

    if (showCityPicker) {
        SearchablePickerDialog(
            title = "Select Your City",
            options = IndiaCatalog.CITIES.map { it.city to "${it.state} • ${it.region}" },
            selectedValue = city,
            onSelect = { city = it },
            onDismiss = { showCityPicker = false }
        )
    }

    if (showPrivacyDialog) {
        PrivacyPolicyDialog(onDismiss = { showPrivacyDialog = false })
    }

    if (showDeleteDialog) {
        DeleteAccountDialog(
            isDeleting = isSaving,
            onDismiss = { showDeleteDialog = false },
            onConfirmDelete = {
                onDeleteAccount {
                    runCatching {
                        if (localPhotoFile.exists()) localPhotoFile.delete()
                    }
                    localPhotoPath = null
                    showDeleteDialog = false
                }
            }
        )
    }
}

private fun saveUriToInternalFile(context: Context, uri: Uri, dest: File): String? = try {
    context.contentResolver.openInputStream(uri)?.use { input ->
        FileOutputStream(dest).use { output ->
            input.copyTo(output)
        }
    }
    dest.absolutePath
} catch (_: Exception) {
    null
}
