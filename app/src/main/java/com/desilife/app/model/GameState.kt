package com.desilife.app.model

enum class SpecialTalent(val displayName: String, val bonusArea: String) {
    NONE("None", "Balanced"),
    CRICKET("Cricket Prodigy", "Sports & IPL"),
    ACTING("Born Performer", "Cinema & Fame"),
    CODING("Tech Genius", "Startups & IT"),
    CRIME("Street Smart", "Mafia & Heists"),
    POLITICS("Silver Tongue", "Elections & Public Service")
}

enum class WillMode {
    SPLIT_EQUALLY,
    ALL_TO_CHOSEN_HEIR,
    DONATE_TO_CHARITY
}

data class NpcRelation(
    val id: String,
    val name: String,
    val role: String,             // "Mother", "Spouse", "Child", "Rival", "Colleague"
    var age: Int,
    var isAlive: Boolean = true,
    var relationship: Int = 70,   // 0..100
    val loyalty: Int = 50,        // Hidden: cheating/betrayal resistance
    val craziness: Int = 30,      // Hidden: likelihood of dramatic events
    val generosity: Int = 50      // Hidden: financial support / gifts
)

data class SocialAccount(
    val platform: String,         // "Instagram", "YouTube", "X"
    var followers: Long = 0L,
    var isVerified: Boolean = false,
    var isSuspended: Boolean = false,
    var totalPosts: Int = 0
)

data class GenerationRecord(
    val generationNumber: Int,
    val fullName: String,
    val livedYears: Int,
    val peakNetWorthInr: Long,
    val ribbonEarned: String,
    val causeOfDeath: String
)

data class GameState(
    var slotId: String = "slot_1",
    var generation: Int = 1,
    var firstName: String = "Aarav",
    var lastName: String = "Sharma",
    var gender: String = "Male",
    var city: String = "Bengaluru",
    var country: String = "India",
    var age: Int = 0,
    var isAlive: Boolean = true,

    // Visible Core Stats (0..100)
    var happiness: Int = 75,
    var health: Int = 85,
    var smarts: Int = 70,
    var looks: Int = 65,
    var fame: Int = 0,

    // Hidden BitLife-Style Attributes (0..100)
    var karma: Int = 55,
    var willpower: Int = 60,
    var discipline: Int = 55,
    var fertility: Int = 80,

    // Identity & Financials (in ₹)
    var talent: SpecialTalent = SpecialTalent.NONE,
    var bankBalanceInr: Long = 0L,
    var netWorthInr: Long = 0L,
    var peakNetWorthInr: Long = 0L,
    var totalDebtInr: Long = 0L,

    // Career & Life Flags (for Ribbons & Milestones)
    var currentJobTitle: String = "None",
    var yearsInGovtService: Int = 0,
    var businessesFounded: Int = 0,
    var crimesCommitted: Int = 0,
    var prisonYearsServed: Int = 0,
    var mafiaRankLevel: Int = 0,
    var electionsWon: Int = 0,
    var isNri: Boolean = false,

    // Relationships, Social Media & Legacy
    var willMode: WillMode = WillMode.SPLIT_EQUALLY,
    var chosenHeirId: String? = null,
    val relationships: MutableList<NpcRelation> = mutableListOf(),
    val socialAccounts: MutableList<SocialAccount> = mutableListOf(),
    val lineageHistory: MutableList<GenerationRecord> = mutableListOf(),
    val yearlyLog: MutableList<String> = mutableListOf()
) {
    val fullName: String get() = "$firstName $lastName"

    fun clampStats() {
        happiness = happiness.coerceIn(0, 100)
        health = health.coerceIn(0, 100)
        smarts = smarts.coerceIn(0, 100)
        looks = looks.coerceIn(0, 100)
        fame = fame.coerceIn(0, 100)
        karma = karma.coerceIn(0, 100)
        willpower = willpower.coerceIn(0, 100)
        discipline = discipline.coerceIn(0, 100)
        if (netWorthInr > peakNetWorthInr) peakNetWorthInr = netWorthInr
    }
}
