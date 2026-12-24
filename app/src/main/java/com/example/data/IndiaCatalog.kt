package com.example.data

import kotlin.math.abs

data class LanguageOption(
    val name: String,
    val nativeScript: String,
    val greeting: String
)

data class CityOption(
    val city: String,
    val state: String,
    val region: String
)

object IndiaCatalog {

    // All 22 Scheduled Indian Languages + English
    val LANGUAGES: List<LanguageOption> = listOf(
        LanguageOption("Punjabi", "ਪੰਜਾਬੀ", "Sat Sri Akal"),
        LanguageOption("Hindi", "हिन्दी", "Namaste"),
        LanguageOption("English", "English", "Warm Greetings"),
        LanguageOption("Tamil", "தமிழ்", "Vanakkam"),
        LanguageOption("Telugu", "తెలుగు", "Namaskaram"),
        LanguageOption("Bengali", "বাংলা", "Nomoshkar"),
        LanguageOption("Marathi", "मराठी", "Namaskar"),
        LanguageOption("Gujarati", "ગુજરાતી", "Namaste"),
        LanguageOption("Kannada", "ಕನ್ನಡ", "Namaskara"),
        LanguageOption("Malayalam", "മലയാളം", "Namaskaram"),
        LanguageOption("Odia", "ଓଡ଼ିଆ", "Namaskar"),
        LanguageOption("Assamese", "অসমীয়া", "Nomoskar"),
        LanguageOption("Urdu", "اردو", "Adaab"),
        LanguageOption("Kashmiri", "کٲشُر", "Adaab"),
        LanguageOption("Konkani", "कोंकणी", "Dev Borem Korum"),
        LanguageOption("Maithili", "मैथिली", "Pranam"),
        LanguageOption("Manipuri", "মৈতৈলোন্", "Khurumjari"),
        LanguageOption("Nepali", "नेपाली", "Namaste"),
        LanguageOption("Sanskrit", "संस्कृतम्", "Namaskarah"),
        LanguageOption("Santali", "ᱥᱟᱱᱛᱟᱲᱤ", "Johar"),
        LanguageOption("Sindhi", "سنڌي", "Jhulelal"),
        LanguageOption("Bodo", "बड़ो", "Khulumbai"),
        LanguageOption("Dogri", "डोगरी", "Jai Dev")
    )

    val LANGUAGE_NAMES: List<String> = LANGUAGES.map { it.name }

    // 60+ Indian Cities across all regions
    val CITIES: List<CityOption> = listOf(
        // Punjab & North India
        CityOption("Amritsar", "Punjab", "Punjab & North"),
        CityOption("Ludhiana", "Punjab", "Punjab & North"),
        CityOption("Jalandhar", "Punjab", "Punjab & North"),
        CityOption("Patiala", "Punjab", "Punjab & North"),
        CityOption("Bathinda", "Punjab", "Punjab & North"),
        CityOption("Mohali", "Punjab", "Punjab & North"),
        CityOption("Chandigarh", "Chandigarh", "Punjab & North"),
        CityOption("Delhi NCR", "Delhi", "Punjab & North"),
        CityOption("Gurugram", "Haryana", "Punjab & North"),
        CityOption("Noida", "Uttar Pradesh", "Punjab & North"),
        CityOption("Faridabad", "Haryana", "Punjab & North"),
        CityOption("Panipat", "Haryana", "Punjab & North"),
        CityOption("Karnal", "Haryana", "Punjab & North"),
        CityOption("Jaipur", "Rajasthan", "Punjab & North"),
        CityOption("Udaipur", "Rajasthan", "Punjab & North"),
        CityOption("Jodhpur", "Rajasthan", "Punjab & North"),
        CityOption("Kota", "Rajasthan", "Punjab & North"),
        CityOption("Lucknow", "Uttar Pradesh", "Punjab & North"),
        CityOption("Kanpur", "Uttar Pradesh", "Punjab & North"),
        CityOption("Varanasi", "Uttar Pradesh", "Punjab & North"),
        CityOption("Agra", "Uttar Pradesh", "Punjab & North"),
        CityOption("Prayagraj", "Uttar Pradesh", "Punjab & North"),
        CityOption("Dehradun", "Uttarakhand", "Punjab & North"),
        CityOption("Shimla", "Himachal Pradesh", "Punjab & North"),
        CityOption("Jammu", "Jammu & Kashmir", "Punjab & North"),
        CityOption("Srinagar", "Jammu & Kashmir", "Punjab & North"),
        CityOption("Leh", "Ladakh", "Punjab & North"),
        // West India
        CityOption("Mumbai", "Maharashtra", "West"),
        CityOption("Pune", "Maharashtra", "West"),
        CityOption("Nagpur", "Maharashtra", "West"),
        CityOption("Nashik", "Maharashtra", "West"),
        CityOption("Thane", "Maharashtra", "West"),
        CityOption("Aurangabad", "Maharashtra", "West"),
        CityOption("Ahmedabad", "Gujarat", "West"),
        CityOption("Surat", "Gujarat", "West"),
        CityOption("Vadodara", "Gujarat", "West"),
        CityOption("Rajkot", "Gujarat", "West"),
        CityOption("Gandhinagar", "Gujarat", "West"),
        CityOption("Panaji", "Goa", "West"),
        // South India
        CityOption("Bengaluru", "Karnataka", "South"),
        CityOption("Mysuru", "Karnataka", "South"),
        CityOption("Mangaluru", "Karnataka", "South"),
        CityOption("Hubballi", "Karnataka", "South"),
        CityOption("Hyderabad", "Telangana", "South"),
        CityOption("Warangal", "Telangana", "South"),
        CityOption("Chennai", "Tamil Nadu", "South"),
        CityOption("Coimbatore", "Tamil Nadu", "South"),
        CityOption("Madurai", "Tamil Nadu", "South"),
        CityOption("Tiruchirappalli", "Tamil Nadu", "South"),
        CityOption("Kochi", "Kerala", "South"),
        CityOption("Thiruvananthapuram", "Kerala", "South"),
        CityOption("Kozhikode", "Kerala", "South"),
        CityOption("Thrissur", "Kerala", "South"),
        CityOption("Visakhapatnam", "Andhra Pradesh", "South"),
        CityOption("Vijayawada", "Andhra Pradesh", "South"),
        CityOption("Tirupati", "Andhra Pradesh", "South"),
        CityOption("Puducherry", "Puducherry", "South"),
        // Central India
        CityOption("Indore", "Madhya Pradesh", "Central"),
        CityOption("Bhopal", "Madhya Pradesh", "Central"),
        CityOption("Jabalpur", "Madhya Pradesh", "Central"),
        CityOption("Gwalior", "Madhya Pradesh", "Central"),
        CityOption("Raipur", "Chhattisgarh", "Central"),
        // East & Northeast India
        CityOption("Kolkata", "West Bengal", "East & Northeast"),
        CityOption("Siliguri", "West Bengal", "East & Northeast"),
        CityOption("Bhubaneswar", "Odisha", "East & Northeast"),
        CityOption("Cuttack", "Odisha", "East & Northeast"),
        CityOption("Patna", "Bihar", "East & Northeast"),
        CityOption("Ranchi", "Jharkhand", "East & Northeast"),
        CityOption("Jamshedpur", "Jharkhand", "East & Northeast"),
        CityOption("Guwahati", "Assam", "East & Northeast"),
        CityOption("Shillong", "Meghalaya", "East & Northeast"),
        CityOption("Imphal", "Manipur", "East & Northeast"),
        CityOption("Agartala", "Tripura", "East & Northeast"),
        CityOption("Aizawl", "Mizoram", "East & Northeast"),
        CityOption("Gangtok", "Sikkim", "East & Northeast")
    )

    val DIET_OPTIONS = listOf("Vegetarian", "Eggetarian", "Non-Vegetarian", "Vegan", "Jain")
    val FAMILY_TYPES = listOf("Traditional Joint", "Moderate Joint", "Warm Nuclear", "Independent")
    val INCOME_BANDS = listOf(
        "Prefer not to say",
        "Under ₹5 LPA",
        "₹5–10 LPA",
        "₹10–20 LPA",
        "₹20–35 LPA",
        "₹35–60 LPA",
        "₹60+ LPA"
    )
    val INTEREST_TAGS = listOf(
        "Travel", "Music", "Heritage", "Cooking",
        "Fitness", "Reading", "Cinema", "Family Values",
        "Art & Design", "Nature", "Spirituality", "Career Growth",
        "Cricket", "Photography", "Coffee & Chai", "Volunteering"
    )

    fun stateForCity(city: String): String =
        CITIES.firstOrNull { it.city.equals(city, ignoreCase = true) }?.state ?: "India"

    fun greetingForLanguage(language: String): Pair<String, String> {
        val match = LANGUAGES.firstOrNull { it.name.equals(language, ignoreCase = true) }
            ?: LANGUAGES.first()
        return match.greeting to match.nativeScript
    }

    fun formatHeight(heightCm: Long): String {
        val totalInches = (heightCm / 2.54).toInt()
        val feet = totalInches / 12
        val inches = totalInches % 12
        return "$feet'$inches\" ($heightCm cm)"
    }

    /**
     * Deterministic, transparent 4-pillar Saanjh Harmony Score.
     * Boli & Heritage (Language), Shehar & Roots (Location), Jeevan Shaili (Lifestyle), Mann & Soch (Values).
     */
    fun computeHarmony(me: PublicProfile?, candidate: PublicProfile): HarmonyBreakdown {
        if (me == null) {
            return HarmonyBreakdown(
                overallScore = 82,
                languageScore = 84,
                locationScore = 80,
                lifestyleScore = 81,
                valuesScore = 83,
                summaryLabel = "Create your profile for a personalized score"
            )
        }

        val langScore = when {
            candidate.motherTongue.equals(me.motherTongue, ignoreCase = true) -> 98
            me.partnerPrefLanguages.any { it.equals(candidate.motherTongue, ignoreCase = true) } -> 92
            candidate.partnerPrefLanguages.any { it.equals(me.motherTongue, ignoreCase = true) } -> 88
            else -> 72
        }

        val locScore = when {
            candidate.city.equals(me.city, ignoreCase = true) -> 97
            me.partnerPrefCities.any { it.equals(candidate.city, ignoreCase = true) } -> 91
            candidate.state.equals(me.state, ignoreCase = true) -> 85
            else -> 70
        }

        val ageGap = abs(candidate.age - me.age).toInt()
        val dietMatch = if (candidate.diet.equals(me.diet, ignoreCase = true)) 12 else 4
        val familyMatch = if (candidate.familyType.equals(me.familyType, ignoreCase = true)) 10 else 6
        val ageScore = when {
            ageGap <= 3 -> 76
            ageGap <= 6 -> 68
            else -> 58
        }
        val lifestyleScore = (ageScore + dietMatch + familyMatch).coerceIn(55, 98)

        val sharedInterests = me.interests.count { myTag ->
            candidate.interests.any { it.equals(myTag, ignoreCase = true) }
        }
        val valuesScore = (68 + sharedInterests * 8).coerceIn(66, 98)

        val overall = ((langScore * 0.28) + (locScore * 0.22) + (lifestyleScore * 0.25) + (valuesScore * 0.25))
            .toInt()
            .coerceIn(58, 98)

        val label = when {
            overall >= 90 -> "Khaas Saanjh • Exceptional Alignment"
            overall >= 82 -> "Warm & Balanced Match"
            overall >= 74 -> "Promising Connection"
            else -> "Diverse Cultural Blend"
        }

        return HarmonyBreakdown(
            overallScore = overall,
            languageScore = langScore,
            locationScore = locScore,
            lifestyleScore = lifestyleScore,
            valuesScore = valuesScore,
            summaryLabel = label
        )
    }

    /**
     * Clearly-marked opt-in Sample Directory profiles so users can preview the luxury UI
     * even before other members sign up in a brand-new database.
     */
    val SAMPLE_PROFILES: List<PublicProfile> = listOf(
        PublicProfile(
            id = "sample_meher",
            userId = "sample_meher",
            displayName = "Meherpreet Kaur Gill",
            age = 27L,
            gender = Gender.BRIDE.name,
            profileFor = ProfileFor.SELF.name,
            motherTongue = "Punjabi",
            city = "Chandigarh",
            state = "Chandigarh",
            education = "M.Arch, SPA Delhi",
            profession = "Heritage Architect",
            incomeRange = "₹20–35 LPA",
            maritalStatus = MaritalStatus.NEVER_MARRIED.name,
            heightCm = 166L,
            diet = "Vegetarian",
            community = "Open to All",
            familyType = "Moderate Joint",
            bio = "Raised in Amritsar and practicing architecture in Chandigarh. I adore morning chai, classical music, weekend drives to the hills, and building a home filled with warmth and laughter.",
            avatarKey = "bride_classic",
            interests = listOf("Heritage", "Travel", "Coffee & Chai", "Music", "Family Values"),
            partnerPrefLanguages = listOf("Punjabi", "Hindi", "English"),
            partnerPrefCities = listOf("Chandigarh", "Delhi NCR", "Amritsar"),
            verifiedProfile = true,
            membershipBadge = MembershipBadge.YEARLY_999.name,
            visibility = "VISIBLE",
            samplePreview = true,
            samplePhoneMasked = "+91 98••• ••412",
            sampleEmailMasked = "me•••@example.com"
        ),
        PublicProfile(
            id = "sample_kabir",
            userId = "sample_kabir",
            displayName = "Kabirveer Singh Bedi",
            age = 29L,
            gender = Gender.GROOM.name,
            profileFor = ProfileFor.SELF.name,
            motherTongue = "Punjabi",
            city = "Gurugram",
            state = "Haryana",
            education = "MBA, IIM Ahmedabad",
            profession = "Product Lead, FinTech",
            incomeRange = "₹35–60 LPA",
            maritalStatus = MaritalStatus.NEVER_MARRIED.name,
            heightCm = 181L,
            diet = "Vegetarian",
            community = "Open to All",
            familyType = "Warm Nuclear",
            bio = "Grounded in Punjabi hospitality with a global outlook. Passionate about marathon running, home-cooked dal makhani, and supporting my partner's ambitions wholeheartedly.",
            avatarKey = "groom_classic",
            interests = listOf("Fitness", "Cooking", "Travel", "Family Values", "Reading"),
            partnerPrefLanguages = listOf("Punjabi", "Hindi", "English"),
            partnerPrefCities = listOf("Delhi NCR", "Gurugram", "Chandigarh", "Mumbai"),
            verifiedProfile = true,
            membershipBadge = MembershipBadge.YEARLY_999.name,
            visibility = "VISIBLE",
            samplePreview = true,
            samplePhoneMasked = "+91 99••• ••809",
            sampleEmailMasked = "ka•••@example.com"
        ),
        PublicProfile(
            id = "sample_ananya",
            userId = "sample_ananya",
            displayName = "Ananya Subramanian",
            age = 26L,
            gender = Gender.BRIDE.name,
            profileFor = ProfileFor.DAUGHTER.name,
            motherTongue = "Tamil",
            city = "Bengaluru",
            state = "Karnataka",
            education = "MS Data Science",
            profession = "AI Research Scientist",
            incomeRange = "₹20–35 LPA",
            maritalStatus = MaritalStatus.NEVER_MARRIED.name,
            heightCm = 162L,
            diet = "Vegetarian",
            community = "Open to All",
            familyType = "Warm Nuclear",
            bio = "Curious mind with deep respect for Carnatic music and filter coffee. Looking for a kind, witty companion who values lifelong learning and family warmth across cultures.",
            avatarKey = "bride_classic",
            interests = listOf("Music", "Reading", "Nature", "Coffee & Chai", "Career Growth"),
            partnerPrefLanguages = listOf("Tamil", "English", "Kannada", "Hindi"),
            partnerPrefCities = listOf("Bengaluru", "Chennai", "Hyderabad"),
            verifiedProfile = true,
            membershipBadge = MembershipBadge.MONTHLY_129.name,
            visibility = "VISIBLE",
            samplePreview = true,
            samplePhoneMasked = "+91 97••• ••215",
            sampleEmailMasked = "an•••@example.com"
        ),
        PublicProfile(
            id = "sample_rohan",
            userId = "sample_rohan",
            displayName = "Rohan Deshmukh",
            age = 30L,
            gender = Gender.GROOM.name,
            profileFor = ProfileFor.SELF.name,
            motherTongue = "Marathi",
            city = "Pune",
            state = "Maharashtra",
            education = "MBBS, MD Cardiology",
            profession = "Resident Cardiologist",
            incomeRange = "₹20–35 LPA",
            maritalStatus = MaritalStatus.NEVER_MARRIED.name,
            heightCm = 178L,
            diet = "Eggetarian",
            community = "Open to All",
            familyType = "Traditional Joint",
            bio = "Devoted doctor who unwinds with Sahyadri treks, photography, and Marathi theatre. Seeking an empathetic partner ready for a joyful, grounded partnership.",
            avatarKey = "groom_classic",
            interests = listOf("Nature", "Photography", "Fitness", "Family Values", "Cinema"),
            partnerPrefLanguages = listOf("Marathi", "Hindi", "English"),
            partnerPrefCities = listOf("Pune", "Mumbai", "Nashik"),
            verifiedProfile = false,
            membershipBadge = MembershipBadge.MONTHLY_59.name,
            visibility = "VISIBLE",
            samplePreview = true,
            samplePhoneMasked = "+91 98••• ••673",
            sampleEmailMasked = "ro•••@example.com"
        ),
        PublicProfile(
            id = "sample_ishita",
            userId = "sample_ishita",
            displayName = "Ishita Chatterjee",
            age = 28L,
            gender = Gender.BRIDE.name,
            profileFor = ProfileFor.SELF.name,
            motherTongue = "Bengali",
            city = "Kolkata",
            state = "West Bengal",
            education = "MA Literature, Jadavpur",
            profession = "Editorial Director",
            incomeRange = "₹10–20 LPA",
            maritalStatus = MaritalStatus.NEVER_MARRIED.name,
            heightCm = 160L,
            diet = "Non-Vegetarian",
            community = "Open to All",
            familyType = "Warm Nuclear",
            bio = "Book lover, Rabindra Sangeet enthusiast, and passionate cook who believes great conversations are the soul of marriage. Open to relocating across India.",
            avatarKey = "bride_classic",
            interests = listOf("Reading", "Art & Design", "Cooking", "Music", "Travel"),
            partnerPrefLanguages = listOf("Bengali", "Hindi", "English"),
            partnerPrefCities = listOf("Kolkata", "Mumbai", "Delhi NCR", "Bengaluru"),
            verifiedProfile = true,
            membershipBadge = MembershipBadge.TRIAL.name,
            visibility = "VISIBLE",
            samplePreview = true,
            samplePhoneMasked = "+91 90••• ••334",
            sampleEmailMasked = "is•••@example.com"
        ),
        PublicProfile(
            id = "sample_devansh",
            userId = "sample_devansh",
            displayName = "Devansh Patel",
            age = 28L,
            gender = Gender.GROOM.name,
            profileFor = ProfileFor.SON.name,
            motherTongue = "Gujarati",
            city = "Ahmedabad",
            state = "Gujarat",
            education = "B.Tech, NIT Surat",
            profession = "Solar Energy Founder",
            incomeRange = "₹35–60 LPA",
            maritalStatus = MaritalStatus.NEVER_MARRIED.name,
            heightCm = 176L,
            diet = "Vegetarian",
            community = "Open to All",
            familyType = "Traditional Joint",
            bio = "Entrepreneur building clean energy projects across Gujarat and Rajasthan. Family dinners, cricket nights, and Garba season mean the world to us.",
            avatarKey = "groom_classic",
            interests = listOf("Cricket", "Career Growth", "Family Values", "Travel", "Volunteering"),
            partnerPrefLanguages = listOf("Gujarati", "Hindi", "English"),
            partnerPrefCities = listOf("Ahmedabad", "Surat", "Vadodara", "Mumbai"),
            verifiedProfile = true,
            membershipBadge = MembershipBadge.YEARLY_999.name,
            visibility = "VISIBLE",
            samplePreview = true,
            samplePhoneMasked = "+91 98••• ••501",
            sampleEmailMasked = "de•••@example.com"
        )
    )
}
