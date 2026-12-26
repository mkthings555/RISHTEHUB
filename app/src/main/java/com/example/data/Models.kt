package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class Gender(val label: String) {
    BRIDE("Bride"),
    GROOM("Groom"),
    OTHER("Other");

    companion object {
        fun safeParse(raw: String?): Gender =
            entries.firstOrNull { it.name == raw } ?: BRIDE
    }
}

enum class ProfileFor(val label: String) {
    SELF("Myself"),
    SON("Son"),
    DAUGHTER("Daughter"),
    SIBLING("Sibling"),
    FRIEND("Friend");

    companion object {
        fun safeParse(raw: String?): ProfileFor =
            entries.firstOrNull { it.name == raw } ?: SELF
    }
}

enum class MaritalStatus(val label: String) {
    NEVER_MARRIED("Never Married"),
    DIVORCED("Divorced"),
    WIDOWED("Widowed"),
    AWAITING_DIVORCE("Awaiting Divorce");

    companion object {
        fun safeParse(raw: String?): MaritalStatus =
            entries.firstOrNull { it.name == raw } ?: NEVER_MARRIED
    }
}

enum class ContactPref(val label: String) {
    BOTH("Call & Email"),
    CALL("Phone Call"),
    EMAIL("Email First"),
    FAMILY_FIRST("Family First");

    companion object {
        fun safeParse(raw: String?): ContactPref =
            entries.firstOrNull { it.name == raw } ?: BOTH
    }
}

enum class PlanCode(
    val title: String,
    val badgeLabel: String,
    val priceLabel: String,
    val playProductId: String?
) {
    TRIAL_7D("7-Day Free Trial", "Trial", "₹0", null),
    FIRST_MONTH_59("First Month Intro", "₹59 Intro", "₹59", "rishtehub_intro_59"),
    STANDARD_129("Monthly Heritage", "Monthly", "₹129/mo", "rishtehub_monthly_129"),
    YEARLY_999("Annual Royal Plan", "Royal Yearly", "₹999/yr", "rishtehub_yearly_999"),
    EXPIRED("Free Explorer", "Free", "₹0", null);

    companion object {
        fun safeParse(raw: String?): PlanCode =
            entries.firstOrNull { it.name == raw } ?: TRIAL_7D

        fun fromPlayProductId(productId: String): PlanCode? =
            entries.firstOrNull { it.playProductId == productId }
    }
}

enum class MembershipBadge(val label: String) {
    FREE("Member"),
    TRIAL("7-Day Trial"),
    MONTHLY_59("Plus Member"),
    MONTHLY_129("Saanjh Plus"),
    YEARLY_999("Royal Member");

    companion object {
        fun safeParse(raw: String?): MembershipBadge =
            entries.firstOrNull { it.name == raw } ?: TRIAL

        fun fromPlan(plan: PlanCode): MembershipBadge = when (plan) {
            PlanCode.TRIAL_7D -> TRIAL
            PlanCode.FIRST_MONTH_59 -> MONTHLY_59
            PlanCode.STANDARD_129 -> MONTHLY_129
            PlanCode.YEARLY_999 -> YEARLY_999
            PlanCode.EXPIRED -> FREE
        }
    }
}

enum class InterestStatus(val label: String) {
    PENDING("Pending"),
    ACCEPTED("Connected"),
    DECLINED("Declined");

    companion object {
        fun safeParse(raw: String?): InterestStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

@Keep
@IgnoreExtraProperties
data class PublicProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val age: Long = 25L,
    val gender: String = Gender.BRIDE.name,
    val profileFor: String = ProfileFor.SELF.name,
    val motherTongue: String = "Punjabi",
    val city: String = "Chandigarh",
    val state: String = "Chandigarh",
    val education: String = "",
    val profession: String = "",
    val incomeRange: String = "",
    val maritalStatus: String = MaritalStatus.NEVER_MARRIED.name,
    val heightCm: Long = 165L,
    val diet: String = "Vegetarian",
    val community: String = "Open to All",
    val familyType: String = "Moderate Joint",
    val bio: String = "",
    val avatarKey: String = "bride_classic",
    val interests: List<String> = emptyList(),
    val partnerPrefLanguages: List<String> = emptyList(),
    val partnerPrefCities: List<String> = emptyList(),
    val verifiedProfile: Boolean = false,
    val membershipBadge: String = MembershipBadge.TRIAL.name,
    val visibility: String = "VISIBLE",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
    // Client-only UI flag (never written to Firestore)
    val samplePreview: Boolean = false,
    val samplePhoneMasked: String = "",
    val sampleEmailMasked: String = ""
)

@Keep
@IgnoreExtraProperties
data class ContactInfo(
    @DocumentId val id: String = "",
    val userId: String = "",
    val phone: String = "",
    val email: String = "",
    val familyPhone: String = "",
    val contactPref: String = ContactPref.BOTH.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AccountSubscription(
    @DocumentId val id: String = "",
    val userId: String = "",
    val planCode: String = PlanCode.TRIAL_7D.name,
    val monthsCompleted: Long = 0L,
    @ServerTimestamp val trialStartedAt: Timestamp? = null,
    @ServerTimestamp val planStartedAt: Timestamp? = null,
    val autoRenew: Boolean = false,
    val contactViewsUsed: Long = 0L,
    val demoModeNote: String = "Demo preview mode — no real billing charge.",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SharedContact(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val peerUid: String = "",
    val displayName: String = "",
    val phone: String = "",
    val email: String = "",
    val familyPhone: String = "",
    val contactPref: String = ContactPref.BOTH.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ShortlistItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val targetUserId: String = "",
    val displayName: String = "",
    val age: Long = 25L,
    val city: String = "",
    val state: String = "",
    val motherTongue: String = "",
    val profession: String = "",
    val avatarKey: String = "bride_classic",
    val gender: String = Gender.BRIDE.name,
    val familyNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class InterestRequest(
    @DocumentId val id: String = "",
    val senderId: String = "",
    val receiverId: String = "",
    val memberUids: List<String> = emptyList(),
    val senderName: String = "",
    val senderAge: Long = 25L,
    val senderCity: String = "",
    val senderLanguage: String = "",
    val senderProfession: String = "",
    val senderAvatarKey: String = "bride_classic",
    val receiverName: String = "",
    val receiverAge: Long = 25L,
    val receiverCity: String = "",
    val receiverLanguage: String = "",
    val receiverProfession: String = "",
    val receiverAvatarKey: String = "groom_classic",
    val status: String = InterestStatus.PENDING.name,
    val message: String = "",
    val senderContactShared: Boolean = false,
    val receiverContactShared: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class HarmonyBreakdown(
    val overallScore: Int,
    val languageScore: Int,
    val locationScore: Int,
    val lifestyleScore: Int,
    val valuesScore: Int,
    val summaryLabel: String
)

data class DiscoveryFilters(
    val query: String = "",
    val gender: String = "ALL", // ALL, BRIDE, GROOM
    val language: String = "All Languages",
    val city: String = "All Cities",
    val minAge: Int = 18,
    val maxAge: Int = 60,
    val showSamples: Boolean = false
)

enum class ReportReason(val label: String) {
    FAKE_PROFILE("Fake / Misleading Profile"),
    INAPPROPRIATE("Inappropriate Content"),
    SPAM_SCAM("Spam or Financial Scam"),
    HARASSMENT("Harassment or Disrespect"),
    OTHER("Other Safety Concern");

    companion object {
        fun safeParse(raw: String?): ReportReason =
            entries.firstOrNull { it.name == raw } ?: OTHER
    }
}

@Keep
@IgnoreExtraProperties
data class BlockedUser(
    @DocumentId val id: String = "",
    val userId: String = "",
    val targetUserId: String = "",
    val displayName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SafetyReport(
    @DocumentId val id: String = "",
    val reporterId: String = "",
    val targetUserId: String = "",
    val targetName: String = "",
    val reason: String = ReportReason.OTHER.name,
    val details: String = "",
    val status: String = "OPEN",
    @ServerTimestamp val createdAt: Timestamp? = null
)

