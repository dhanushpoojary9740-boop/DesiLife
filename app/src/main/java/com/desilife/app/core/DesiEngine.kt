package com.desilife.app.core

import android.app.Activity
import android.content.Context
import android.content.SharedPreferences
import com.desilife.app.engine.DesiLifeProfile
import com.desilife.app.engine.FameCreatorManager
import com.desilife.app.engine.LegacyRibbonManager
import com.desilife.app.engine.MatrimonyDramaManager
import com.desilife.app.engine.NriEmigrationManager
import com.desilife.app.engine.SpecialTalent
import kotlin.math.ln
import kotlin.random.Random

data class JournalEntry(
    val age: Int,
    val tag: String,
    val text: String
)

data class StatDelta(
    val cashDelta: Int = 0,
    val healthDelta: Int = 0,
    val happinessDelta: Int = 0,
    val intelDelta: Int = 0,
    val looksDelta: Int = 0,
    val fameDelta: Int = 0,
    val stressDelta: Int = 0,
    val karmaDelta: Int = 0,
    val highlightText: String? = null
) {
    fun hasAny(): Boolean =
        cashDelta != 0 || healthDelta != 0 || happinessDelta != 0 ||
            intelDelta != 0 || looksDelta != 0 || fameDelta != 0 ||
            stressDelta != 0 || karmaDelta != 0 || !highlightText.isNullOrBlank()
}

class DesiEngine(private val activity: Activity) {

    val save: SharedPreferences = activity.getSharedPreferences("DesiLifeSave", Context.MODE_PRIVATE)

    // Core Character Identity
    var playerName: String = "Player"
    var gender: String = "Male"
    var city: String = "Bengaluru, Karnataka"
    var family: String = "Middle Class"

    // Time & Core Stats
    var age: Int = 0
    var ageMonths: Int = 0
    var health: Int = 100
    var happiness: Int = 100
    var intelligence: Int = 50
    var money: Int = 5000
    var examMarks: Int = 0

    // Education State (100% compatible with existing DesiLifeSave keys)
    var schoolType: String = ""
    var pucStream: String = ""
    var degreeCourse: String = ""
    var educationStatus: String = "Not enrolled"
    var masterCourse: String = ""

    var schoolStudyEffort: Int = 0
    var pucStudyEffort: Int = 0
    var pucStudySessions: Int = 0
    var pucStartAge: Int = -1
    var degreeStudyEffort: Int = 0
    var degreeStudySessions: Int = 0
    var degreeStartAge: Int = -1
    var degreeExamLastAge: Int = -1
    var masterStartAge: Int = -1
    var masterStudyEffort: Int = 0
    var masterStudySessions: Int = 0
    var masterExamLastAge: Int = -1

    var sslcAttempted: Boolean = false
    var sslcPassed: Boolean = false
    var pucAttempted: Boolean = false
    var pucPassed: Boolean = false
    var degreeCompleted: Boolean = false
    var masterCompleted: Boolean = false

    // UI Callbacks for Live Animations & Celebrations
    var onDeltaEvent: ((StatDelta) -> Unit)? = null
    var onCelebration: ((String) -> Unit)? = null
    var onFatalHealthZero: (() -> Unit)? = null

    fun hasSavedLife(): Boolean = save.getBoolean("created", false)

    fun getStress(): Int = save.getInt("mental_stress", 20).coerceIn(0, 100)
    fun setStress(value: Int) {
        save.edit().putInt("mental_stress", value.coerceIn(0, 100)).apply()
    }

    fun getLooks(): Int = DesiLifeProfile.getLooks(save)
    fun getFame(): Int = DesiLifeProfile.getFame(save)
    fun getKarma(): Int = DesiLifeProfile.getKarma(save)
    fun getGeneration(): Int = DesiLifeProfile.getGeneration(save)
    fun getTalent(): SpecialTalent = DesiLifeProfile.getTalent(save)
    fun getSeason(): IndianSeason = DesiEconomyNewsEngine.getSeason(save)
    fun getEconomyPhase(): EconomyPhase = DesiEconomyNewsEngine.getPhase(save)
    fun getBullionValueInr(): Long = DesiRealismManager.getBullionValueInr(save)

    fun getStartupEquityInr(): Long = DesiStartupTank.getFounderEquityValueInr(save)

    fun getLuxuryCollectionInr(): Long = DesiLuxuryGarage.getTotalLuxuryValueInr(save)

    fun getMuseumCollectionInr(): Long = DesiBlackMarket.getMuseumValueInr(save)

    fun getWealthPortfolioInr(): Long = DesiWealthTerminal.getPortfolioValueInr(save)

    fun getLandlordPortfolioInr(): Long = DesiLandlordEmpire.getTotalRealEstateValueInr(save)

    fun getVaultDepositsInr(): Long = DesiBankingVault.getTotalDepositsInr(save)

    fun getVaultLoanDebtInr(): Long = DesiBankingVault.getLoanOutstanding(save)

    fun getFranchiseValuationInr(): Long = DesiBusinessFranchise.getTotalValuationInr(save)

    fun getFilmStudioValuationInr(): Long = DesiFilmProductionStudio.getStudioValuationInr(save)

    fun getWildlifeReserveValuationInr(): Long = DesiWildlifeSanctuary.getReserveValuationInr(save)

    fun getYogaAshramValuationInr(): Long = DesiYogaAshram.getAshramValuationInr(save)

    fun getMusicLabelValuationInr(): Long = DesiMusicProducer.getLabelValuationInr(save)

    fun getOutdoorGearValuationInr(): Long = DesiOutdoorsHub.getGearValuationInr(save)

    fun getCoutureLabelValuationInr(): Long = DesiFashionRunway.getCoutureValuationInr(save)

    fun getRoyalTrustValuationInr(): Long = DesiRoyalDynasty.getRoyalTrustValuationInr(save)

    fun getCruiseVesselValuationInr(): Long = DesiCruiseCaptain.getVesselValuationInr(save)

    fun getNetWorth(): Long = DesiWorldSync.computeTrueTotalNetWorth(activity, save, money)

    /**
     * Dynamic 0–1000 Desi Life Score combining core stats, wealth, fame, skills & bucket-list progress.
     */
    fun getLifeScore(): Int {
        val statScore = ((health + happiness + intelligence + getLooks()) / 4.0 * 4.5).toInt() // up to 450
        val wealthScore = if (getNetWorth() <= 0L) 0 else (ln((getNetWorth() / 1000.0).coerceAtLeast(1.0)) * 22.0).toInt().coerceIn(0, 260)
        val fameKarmaScore = ((getFame() * 1.1) + (getKarma() * 0.8)).toInt().coerceIn(0, 170)
        val trophyBonus = DesiChallengesManager.getPermanentTrophyCount(activity) * 15
        val goalSkillScore = (DesiRealismManager.getCompletedGoalCount(this) * 7 + DesiRealismManager.getHighestSkillLevel(save) * 4 + trophyBonus).coerceIn(0, 150)
        return (statScore + wealthScore + fameKarmaScore + goalSkillScore).coerceIn(0, 1000)
    }

    fun getLifeRankTitle(): String {
        val score = getLifeScore()
        return when {
            score >= 880 -> "👑 Bharatiya Legend"
            score >= 760 -> "💎 Icon of India"
            score >= 640 -> "🌟 Rising Powerhouse"
            score >= 520 -> "🚀 Ambitious Achiever"
            score >= 380 -> "🇮🇳 Grounded Citizen"
            else -> "🌱 Fresh Journey"
        }
    }

    fun isLightFeedTheme(): Boolean =
        activity.getSharedPreferences(DesiLifeProfile.PERMANENT_PREFS, Context.MODE_PRIVATE)
            .getBoolean("ui_light_feed", false)

    fun toggleFeedTheme(): Boolean {
        val prefs = activity.getSharedPreferences(DesiLifeProfile.PERMANENT_PREFS, Context.MODE_PRIVATE)
        val next = !prefs.getBoolean("ui_light_feed", false)
        prefs.edit().putBoolean("ui_light_feed", next).apply()
        return next
    }

    fun isYearlyAgeMode(): Boolean =
        activity.getSharedPreferences(DesiLifeProfile.PERMANENT_PREFS, Context.MODE_PRIVATE)
            .getBoolean("ui_yearly_mode", true)

    fun toggleAgeMode(): Boolean {
        val prefs = activity.getSharedPreferences(DesiLifeProfile.PERMANENT_PREFS, Context.MODE_PRIVATE)
        val next = !prefs.getBoolean("ui_yearly_mode", true)
        prefs.edit().putBoolean("ui_yearly_mode", next).apply()
        return next
    }

    fun isSoundEnabled(): Boolean =
        activity.getSharedPreferences(DesiLifeProfile.PERMANENT_PREFS, Context.MODE_PRIVATE)
            .getBoolean("ui_sound_fx", true)

    fun toggleSoundEnabled(): Boolean {
        val prefs = activity.getSharedPreferences(DesiLifeProfile.PERMANENT_PREFS, Context.MODE_PRIVATE)
        val next = !prefs.getBoolean("ui_sound_fx", true)
        prefs.edit().putBoolean("ui_sound_fx", next).apply()
        return next
    }

    fun recordNetWorthPoint() {
        val nw = getNetWorth()
        val old = save.getString("kt_nw_history", "") ?: ""
        val list = if (old.isBlank()) mutableListOf() else old.split(",").mapNotNull { it.toLongOrNull() }.toMutableList()
        list.add(nw)
        val trimmed = if (list.size > 30) list.takeLast(30) else list
        save.edit().putString("kt_nw_history", trimmed.joinToString(",")).apply()
    }

    fun getNetWorthHistory(): List<Long> {
        val raw = save.getString("kt_nw_history", "") ?: ""
        val list = if (raw.isBlank()) mutableListOf() else raw.split(",").mapNotNull { it.toLongOrNull() }.toMutableList()
        val live = getNetWorth()
        if (list.isEmpty() || list.last() != live) list.add(live)
        return list
    }

    fun getFormattedAge(): String {
        if (ageMonths == 0) return "$age ${if (age == 1) "yr" else "yrs"}"
        return "$age yr ${ageMonths}m"
    }

    fun getActiveRoleTag(): String {
        if (DesiWorldSync.isJailed(save)) {
            return "⛓️ Central Jail (${DesiWorldSync.getPrisonYearsLeft(save)}y left)"
        }
        if (DesiElectionArena.getOfficeLevel(save) >= 3) {
            return "🏛️ ${DesiElectionArena.getOfficeTitle(save)}"
        }
        if (DesiStartupTank.hasStartup(save) && DesiStartupTank.getValuationLakhs(save) >= 400L) {
            return "🦄 Founder @ ${DesiStartupTank.getStartupName(save)}"
        }
        val isroRank = DesiSpaceAgency.getRank(save)
        if (isroRank >= 3) return "🛰️ ${DesiSpaceAgency.getRankTitle(isroRank)}"
        val rawRank = DesiSpyAgency.getRank(save)
        if (rawRank >= 3) return "🕵️ ${DesiSpyAgency.getRankTitle(rawRank)}"
        if (DesiFighterMode.getBelts(save) >= 1) return "🥊 World Combat Champion"
        val esportsTier = DesiEsportsArena.getTier(save)
        if (esportsTier >= 3) return "🎮 ${DesiEsportsArena.getTierTitle(esportsTier)}"
        val proCricketLv = DesiCricketCareer.getLevel(this)
        if (proCricketLv >= 3) return "🏏 ${DesiCricketCareer.getLevelTitle(proCricketLv)}"
        if (DesiFilmProductionStudio.getFilmsDirected(save) >= 2) {
            return "🎬 Director @ ${DesiFilmProductionStudio.getBannerName(save)}"
        }
        if (DesiWildlifeSanctuary.getSpeciesCount(save) >= 3) {
            return "🐅 Wildlife Guardian"
        }
        if (DesiYogaAshram.getDisciples(save) >= 1_000L) {
            return "✨ Guru @ ${DesiYogaAshram.getAshramName(save)}"
        }
        if (DesiMusicProducer.getPlatinumPlaques(save) >= 1) {
            return "🎧 Platinum Producer"
        }
        if (DesiCyberOps.getWhiteHatBounties(save) >= 3) {
            return "💻 White-Hat Security Ace"
        }
        if (DesiArmedForces.getRank(save) >= 3) {
            return "🎖️ ${DesiArmedForces.getRankTitle(save)}"
        }
        if (DesiFashionRunway.getTier(save) >= 3) {
            return "👑 ${DesiFashionRunway.getTierTitle(DesiFashionRunway.getTier(save))}"
        }
        if (DesiProSportsLeagues.hasContract(save)) {
            return "🏅 ${DesiProSportsLeagues.getRoleTitle(save)}"
        }
        if (DesiMysticAcademy.getRank(save) >= 3) {
            return "🔮 ${DesiMysticAcademy.getRankTitle(DesiMysticAcademy.getRank(save))}"
        }
        if (DesiNightLord.isNightLord(save) && DesiNightLord.getRank(save) >= 4) {
            return DesiNightLord.getRankTitle(DesiNightLord.getRank(save))
        }
        if (DesiRoyalDynasty.hasRoyalTitle(save)) {
            return DesiRoyalDynasty.getRoyalTitle(save, gender)
        }
        if (DesiCruiseCaptain.hasVessel(save)) {
            return "🚢 Captain @ ${DesiCruiseCaptain.getVesselName(save)}"
        }
        if (DesiHospitalSurgeon.getLivesSaved(save) >= 5) {
            return DesiHospitalSurgeon.getMedicalRankTitle(save)
        }
        if (DesiCivicMovements.getReformsPassed(save) >= 1) {
            return "🇮🇳 Civic Reform Leader"
        }
        val cinemaTier = DesiCinemaStudio.getActorTier(this)
        if (cinemaTier >= 2) return "🎬 ${DesiCinemaStudio.getActorTierTitle(cinemaTier)}"
        val honour = DesiPhilanthropyTrust.getNationalHonour(save)
        if (honour.contains("Bharat Ratna")) return "🇮🇳 Bharat Ratna Icon"
        val mafiaRank = save.getInt("mafia_rank", 0)
        if (mafiaRank >= 3) return "♛ ${DesiSyndicateEmpire.getRankTitle(mafiaRank)}"
        val office = save.getString("political_office", "Ordinary Citizen") ?: "Ordinary Citizen"
        if (office != "Ordinary Citizen" && office.isNotBlank()) return "🏛️ $office"
        if (DesiJobsDirectory.hasActiveJob(save)) {
            return "💼 ${DesiJobsDirectory.getActiveJobTitle(save)}"
        }
        val job = save.getString("employment_job_name", "") ?: ""
        if (job.isNotBlank()) return "💼 $job"
        if (DesiUnderworldJobs.hasIllegalJob(save)) {
            return "🕶️ ${DesiUnderworldJobs.getRankTitle(save)}"
        }
        val legacyJob = save.getString("job", "") ?: ""
        if (legacyJob.isNotBlank()) return "💼 $legacyJob"
        if (getFame() >= 45) return "🌟 Indian Creator"
        if (DesiLifeProfile.isNri(save)) return "✈️ NRI in ${DesiLifeProfile.getCountry(save)}"
        if (age < 5) return "🍼 Toddler"
        if (educationStatus != "Not enrolled") return "🎓 $educationStatus"
        return "🇮🇳 Citizen"
    }

    fun getMoodEmoji(): String {
        if (health < 25) return "🤒"
        if (getStress() > 80) return "😫"
        if (happiness >= 85) return if (gender.equals("Female", true)) "👩🏽‍💼" else "👨🏽‍💼"
        if (happiness >= 55) return if (gender.equals("Female", true)) "👩🏽" else "👨🏽"
        return "😔"
    }

    fun startNewLife(
        name: String,
        chosenGender: String,
        chosenCity: String,
        chosenFamily: String,
        chosenTalent: SpecialTalent
    ) {
        DesiTimeMachine.clearHistory(activity)
        resetAllGamePrefs()

        playerName = name
        gender = chosenGender
        city = chosenCity
        family = chosenFamily

        age = 0
        ageMonths = 0
        health = Random.nextInt(82, 100)
        happiness = Random.nextInt(78, 100)
        intelligence = Random.nextInt(45, 78)
        examMarks = 0

        schoolType = ""
        pucStream = ""
        degreeCourse = ""
        masterCourse = ""
        educationStatus = "Not enrolled"

        schoolStudyEffort = 0
        pucStudyEffort = 0
        pucStudySessions = 0
        pucStartAge = -1
        degreeStudyEffort = 0
        degreeStudySessions = 0
        degreeStartAge = -1
        degreeExamLastAge = -1
        masterStartAge = -1
        masterStudyEffort = 0
        masterStudySessions = 0
        masterExamLastAge = -1

        sslcAttempted = false
        sslcPassed = false
        pucAttempted = false
        pucPassed = false
        degreeCompleted = false
        masterCompleted = false

        money = when (family) {
            "Poor" -> 500
            "Rich" -> 500_000
            else -> 5_000
        }

        DesiLifeProfile.initNewLifeProfile(save, chosenTalent, 1)
        DesiEconomyNewsEngine.initForNewLife(save)
        DesiAstrologyHub.initBirthChart(save)
        if (chosenTalent == SpecialTalent.CODING) {
            intelligence = (intelligence + 12).coerceAtMost(100)
            save.edit().putInt("kt_skill_lv_coding", 3).apply()
        } else if (chosenTalent == SpecialTalent.CRICKET) {
            save.edit().putInt("kt_skill_lv_cricket", 3).apply()
        } else if (chosenTalent == SpecialTalent.ACTING) {
            save.edit().putInt("kt_skill_lv_speaking", 3).apply()
        }
        setStress(12)

        val monthName = listOf("January", "March", "May", "August", "October", "November").random()
        recordNetWorthPoint()
        addLifeEvent("🍼 Born as $playerName in $city ($monthName). Family: $family. Talent: ${chosenTalent.displayName}.")
        saveGame()
    }

    fun startNextGeneration(
        childName: String,
        childAge: Int,
        inheritedCash: Int,
        newIntelligence: Int,
        nextGeneration: Int,
        inheritedTalent: SpecialTalent,
        parentName: String
    ) {
        DesiTimeMachine.clearHistory(activity)
        resetAllGamePrefs()

        playerName = childName
        age = childAge
        ageMonths = 0
        money = inheritedCash
        health = Random.nextInt(80, 96)
        happiness = 65
        intelligence = newIntelligence
        examMarks = 0

        schoolType = if (childAge >= 6) "Private School" else ""
        pucStream = if (childAge >= 16) "Science" else ""
        degreeCourse = ""
        masterCourse = ""
        sslcAttempted = childAge >= 16
        sslcPassed = childAge >= 16
        pucAttempted = childAge >= 18
        pucPassed = childAge >= 18
        degreeCompleted = false
        masterCompleted = false
        educationStatus = if (childAge >= 18) "PUC Passed" else "Continuing education"

        DesiLifeProfile.initNewLifeProfile(save, inheritedTalent, nextGeneration)
        DesiEconomyNewsEngine.initForNewLife(save)
        DesiAstrologyHub.initBirthChart(save)
        setStress(18)
        val (heirloomSummary, trustFd) = DesiWorldSync.applyStagedInheritance(save)
        recordNetWorthPoint()
        addLifeEvent("👑 Generation #$nextGeneration began! Inherited ${DesiLifeProfile.formatInr(inheritedCash.toLong())} cash from $parentName.")
        if (heirloomSummary.isNotEmpty()) {
            addLifeEvent("🏛️ Inherited Physical Family Heirlooms: $heirloomSummary!")
        }
        if (trustFd > 0L) {
            addLifeEvent("🏦 Inherited ${DesiLifeProfile.formatInr(trustFd)} Family Trust FD (7.2% p.a.)!")
        }
        saveGame()
    }

    fun resetAllGamePrefs() {
        save.edit().clear().commit()
        listOf(
            "desilife_finance_data",
            "desilife_loan_data",
            "desilife_bank_data",
            "desilife_household_data",
            "desilife_insurance_data",
            "desilife_investment_data",
            "desilife_career_data"
        ).forEach { prefName ->
            activity.getSharedPreferences(prefName, Context.MODE_PRIVATE).edit().clear().commit()
        }
    }

    fun saveGame() {
        save.edit()
            .putBoolean("created", true)
            .putString("name", playerName)
            .putString("gender", gender)
            .putString("city", city)
            .putString("family", family)
            .putString("schoolType", schoolType)
            .putString("pucStream", pucStream)
            .putString("degreeCourse", degreeCourse)
            .putString("educationStatus", educationStatus)
            .putString("masterCourse", masterCourse)
            .putInt("schoolStudyEffort", schoolStudyEffort)
            .putInt("pucStudyEffort", pucStudyEffort)
            .putInt("pucStudySessions", pucStudySessions)
            .putInt("pucStartAge", pucStartAge)
            .putInt("degreeStudyEffort", degreeStudyEffort)
            .putInt("degreeStudySessions", degreeStudySessions)
            .putInt("degreeStartAge", degreeStartAge)
            .putInt("degreeExamLastAge", degreeExamLastAge)
            .putInt("masterStartAge", masterStartAge)
            .putInt("masterStudyEffort", masterStudyEffort)
            .putInt("masterStudySessions", masterStudySessions)
            .putInt("masterExamLastAge", masterExamLastAge)
            .putBoolean("masterCompleted", masterCompleted)
            .putInt("age", age)
            .putInt("age_months", ageMonths)
            .putInt("health", health)
            .putInt("happiness", happiness)
            .putInt("intelligence", intelligence)
            .putInt("money", money)
            .putInt("examMarks", examMarks)
            .putBoolean("sslcAttempted", sslcAttempted)
            .putBoolean("sslcPassed", sslcPassed)
            .putBoolean("pucAttempted", pucAttempted)
            .putBoolean("pucPassed", pucPassed)
            .putBoolean("degreeCompleted", degreeCompleted)
            .apply()
    }

    fun loadGame() {
        playerName = save.getString("name", "Player") ?: "Player"
        gender = save.getString("gender", "Male") ?: "Male"
        city = save.getString("city", "Bengaluru, Karnataka") ?: "Bengaluru, Karnataka"
        family = save.getString("family", "Middle Class") ?: "Middle Class"

        age = save.getInt("age", 0)
        ageMonths = save.getInt("age_months", 0).coerceIn(0, 11)
        health = save.getInt("health", 100).coerceIn(0, 100)
        happiness = save.getInt("happiness", 100).coerceIn(0, 100)
        intelligence = save.getInt("intelligence", 50).coerceIn(0, 100)
        money = save.getInt("money", 5000).coerceAtLeast(0)

        schoolType = save.getString("schoolType", "") ?: ""
        pucStream = save.getString("pucStream", "") ?: ""
        degreeCourse = save.getString("degreeCourse", "") ?: ""
        educationStatus = save.getString("educationStatus", "Not enrolled") ?: "Not enrolled"
        masterCourse = save.getString("masterCourse", "") ?: ""

        schoolStudyEffort = save.getInt("schoolStudyEffort", 0)
        pucStudyEffort = save.getInt("pucStudyEffort", 0)
        pucStudySessions = save.getInt("pucStudySessions", 0)
        pucStartAge = save.getInt("pucStartAge", -1)
        degreeStudyEffort = save.getInt("degreeStudyEffort", 0)
        degreeStudySessions = save.getInt("degreeStudySessions", 0)
        degreeStartAge = save.getInt("degreeStartAge", -1)
        degreeExamLastAge = save.getInt("degreeExamLastAge", -1)
        masterStartAge = save.getInt("masterStartAge", -1)
        masterStudyEffort = save.getInt("masterStudyEffort", 0)
        masterStudySessions = save.getInt("masterStudySessions", 0)
        masterExamLastAge = save.getInt("masterExamLastAge", -1)
        masterCompleted = save.getBoolean("masterCompleted", false)
        examMarks = save.getInt("examMarks", 0)

        sslcPassed = save.getBoolean(
            "sslcPassed",
            educationStatus == "SSLC Passed" || educationStatus == "PUC Passed" || degreeCourse.isNotEmpty()
        )
        pucPassed = save.getBoolean(
            "pucPassed",
            educationStatus == "PUC Passed" || degreeCourse.isNotEmpty()
        )
        degreeCompleted = save.getBoolean("degreeCompleted", educationStatus == "Graduated")
        sslcAttempted = save.getBoolean("sslcAttempted", sslcPassed)
        pucAttempted = save.getBoolean("pucAttempted", pucPassed)

        if (age in 6..14 && schoolType.isEmpty()) {
            educationStatus = "Class ${age - 5}"
        }
    }

    // --- MUTATION HELPERS WITH LIVE DELTA FEEDBACK ---

    fun applyDelta(
        cashDelta: Int = 0,
        healthDelta: Int = 0,
        happinessDelta: Int = 0,
        intelDelta: Int = 0,
        looksDelta: Int = 0,
        fameDelta: Int = 0,
        stressDelta: Int = 0,
        karmaDelta: Int = 0,
        logText: String? = null,
        celebrate: String? = null
    ) {
        val adj = DesiWorldSync.applyActiveYogaToDeltas(save, cashDelta, intelDelta, fameDelta, stressDelta)
        val effCash = adj[0]
        val effIntel = adj[1]
        val effFame = adj[2]
        val effStress = adj[3]

        if (effCash != 0) {
            val rawTotal = (money.toLong() + effCash).coerceAtLeast(0L)
            val (liquid, swept) = DesiWorldSync.sweepLongCashToFd(save, rawTotal)
            money = liquid
            if (swept > 0L) {
                addLifeEvent("🏦 Auto-swept ${DesiLifeProfile.formatInr(swept)} excess cash into your 7.2% FD Vault!")
            }
            if (effCash > 0) DesiWorldSync.recordAnnualIncome(save, effCash.toLong())
        }
        if (healthDelta != 0) health = (health + healthDelta).coerceIn(0, 100)
        if (happinessDelta != 0) happiness = (happiness + happinessDelta).coerceIn(0, 100)
        if (effIntel != 0) intelligence = (intelligence + effIntel).coerceIn(0, 100)
        if (looksDelta != 0) DesiLifeProfile.adjustStat(save, "kt_looks", looksDelta)
        if (effFame != 0) DesiLifeProfile.adjustStat(save, "kt_fame", effFame)
        if (karmaDelta != 0) DesiLifeProfile.adjustStat(save, "kt_karma", karmaDelta)
        if (effStress != 0) setStress(getStress() + effStress)

        if (!logText.isNullOrBlank()) {
            addLifeEvent(logText)
        }
        getNetWorth()
        saveGame()

        val delta = StatDelta(
            cashDelta = effCash,
            healthDelta = healthDelta,
            happinessDelta = happinessDelta,
            intelDelta = effIntel,
            looksDelta = looksDelta,
            fameDelta = effFame,
            stressDelta = effStress,
            karmaDelta = karmaDelta,
            highlightText = celebrate
        )
        if (delta.hasAny()) {
            onDeltaEvent?.invoke(delta)
        }
        if (!celebrate.isNullOrBlank()) {
            onCelebration?.invoke(celebrate)
        }
        if (health <= 0) {
            onFatalHealthZero?.invoke()
        }
    }

    fun applyExternalDelta(
        newMoney: Int,
        newHealth: Int,
        newHappiness: Int,
        newIntelligence: Int?,
        description: String?
    ) {
        val dCash = newMoney.coerceAtLeast(0) - money
        val dHealth = newHealth.coerceIn(0, 100) - health
        val dHappy = newHappiness.coerceIn(0, 100) - happiness
        val dIntel = if (newIntelligence != null) newIntelligence.coerceIn(0, 100) - intelligence else 0

        if (dCash > 0) DesiWorldSync.recordAnnualIncome(save, dCash.toLong())
        val (liquidExt, sweptExt) = DesiWorldSync.sweepLongCashToFd(save, newMoney.coerceAtLeast(0).toLong())
        money = liquidExt
        if (sweptExt > 0L) {
            addLifeEvent("🏦 Auto-swept ${DesiLifeProfile.formatInr(sweptExt)} excess cash into your 7.2% FD Vault!")
        }
        health = newHealth.coerceIn(0, 100)
        happiness = newHappiness.coerceIn(0, 100)
        if (newIntelligence != null) intelligence = newIntelligence.coerceIn(0, 100)

        if (!description.isNullOrBlank()) addLifeEvent(description)
        getNetWorth()
        saveGame()

        val delta = StatDelta(
            cashDelta = dCash,
            healthDelta = dHealth,
            happinessDelta = dHappy,
            intelDelta = dIntel
        )
        if (delta.hasAny()) {
            onDeltaEvent?.invoke(delta)
        }
        if (health <= 0) {
            onFatalHealthZero?.invoke()
        }
    }

    // --- LIFE CHRONOLOGY JOURNAL ---

    fun addLifeEvent(description: String?) {
        if (description.isNullOrBlank()) return
        val old = save.getString("life_events", "") ?: ""
        val entry = "Age $age • ${description.trim()}"
        var updated = if (old.isEmpty()) entry else "$old\n$entry"
        val entries = updated.split("\n")
        if (entries.size > 240) {
            updated = entries.takeLast(240).joinToString("\n")
        }
        save.edit().putString("life_events", updated).apply()
    }

    fun getGroupedJournal(): List<Pair<Int, List<String>>> {
        val raw = save.getString("life_events", "") ?: ""
        if (raw.isBlank()) return emptyList()

        val grouped = linkedMapOf<Int, MutableList<String>>()
        val regex = Regex("^Age\\s+(\\d+)\\s*•\\s*(.*)$")
        for (line in raw.split("\n")) {
            val trimmed = line.trim()
            if (trimmed.isEmpty()) continue
            val m = regex.find(trimmed)
            val entryAge = m?.groupValues?.get(1)?.toIntOrNull() ?: age
            val body = m?.groupValues?.get(2)?.trim() ?: trimmed
            grouped.getOrPut(entryAge) { mutableListOf() }.add(body)
        }
        return grouped.entries.map { it.key to it.value.toList() }
    }

    fun getEventCount(): Int {
        val raw = save.getString("life_events", "") ?: ""
        return if (raw.isBlank()) 0 else raw.split("\n").size
    }

    fun recordFinancialTransaction(category: String, amount: Long, balance: Long) {
        if (amount == 0L) return
        val dir = if (amount > 0) "INCOME" else "EXPENSE"
        val signed = (if (amount > 0) "+₹" else "-₹") + kotlin.math.abs(amount)
        val entry = "Age ${getFormattedAge()} | $dir | $category | $signed | Balance: ₹$balance"
        val old = save.getString("transaction_history", "") ?: ""
        var updated = if (old.isEmpty()) entry else "$old\n$entry"
        val entries = updated.split("\n")
        if (entries.size > 500) updated = entries.takeLast(500).joinToString("\n")
        save.edit().putString("transaction_history", updated).apply()
        addLifeEvent("${if (amount > 0) "💰 Income" else "💸 Expense"}: $category ($signed).")
        saveGame()
    }

    fun recordFinancialAssetEvent(category: String, change: Long, details: String) {
        if (change == 0L) return
        val sign = if (change > 0) "+₹" else "-₹"
        val entry = "Age ${getFormattedAge()} | $category | $sign${kotlin.math.abs(change)} | $details"
        val old = save.getString("asset_history", "") ?: ""
        var updated = if (old.isEmpty()) entry else "$old\n$entry"
        val entries = updated.split("\n")
        if (entries.size > 300) updated = entries.takeLast(300).joinToString("\n")
        save.edit().putString("asset_history", updated).apply()
        addLifeEvent("📈 Asset update: $category $sign${kotlin.math.abs(change)} ($details).")
        saveGame()
    }

    // --- EDUCATION ENGINE ---

    fun getDegreeDuration(course: String): Int = when {
        course.startsWith("MBBS") || course.startsWith("B.V.Sc") -> 6
        course.startsWith("BDS") || course.startsWith("B.Arch") -> 5
        course.startsWith("B.E.") || course.startsWith("B.Tech") ||
            course.startsWith("B.Pharm") || course.startsWith("B.Des") -> 4
        course.startsWith("B.Ed") -> 2
        else -> 3
    }

    fun getMasterDuration(course: String): Int = when {
        course.startsWith("LLM") -> 1
        course.startsWith("PhD") -> 5
        else -> 2
    }

    fun studyEducation(level: String): String {
        return when (level) {
            "School" -> {
                schoolStudyEffort = (schoolStudyEffort + 15).coerceAtMost(100)
                applyDelta(intelDelta = 3, happinessDelta = -1, stressDelta = 2, logText = "📖 Focused school study session completed.")
                "Studied hard! Prep is now $schoolStudyEffort/100."
            }
            "PUC" -> {
                if (pucStudySessions >= 5) return "Already completed 5 PUC study sessions this year."
                pucStudySessions++
                pucStudyEffort = (pucStudyEffort + 20).coerceAtMost(100)
                applyDelta(intelDelta = 4, happinessDelta = -1, stressDelta = 3, logText = "📖 Studied hard for PUC ($pucStream).")
                "PUC prep boosted to $pucStudyEffort/100."
            }
            "Degree" -> {
                if (degreeStudySessions >= 3) return "Already completed 3 college study sessions this year."
                degreeStudySessions++
                degreeStudyEffort = (degreeStudyEffort + 25).coerceAtMost(100)
                applyDelta(intelDelta = 4, happinessDelta = -1, stressDelta = 3, logText = "📖 Completed focused study for $degreeCourse.")
                "College prep boosted to $degreeStudyEffort/100."
            }
            else -> {
                if (masterStudySessions >= 3) return "Already completed 3 postgraduate sessions this year."
                masterStudySessions++
                masterStudyEffort = (masterStudyEffort + 25).coerceAtMost(100)
                applyDelta(intelDelta = 4, happinessDelta = -1, stressDelta = 4, logText = "📖 Researched & studied for $masterCourse.")
                "PG prep boosted to $masterStudyEffort/100."
            }
        }
    }

    fun processAnnualBirthdayInternals(): List<String> {
        val highlights = mutableListOf<String>()

        // Reset yearly cooldowns for extras & mini-games
        save.edit()
            .putInt("kt_gym_sessions_year", 0)
            .putInt("kt_cricket_matches_year", 0)
            .putInt("kt_lottery_tickets_year", 0)
            .putInt("kt_superover_year", 0)
            .putInt("kt_flashtrade_year", 0)
            .putInt("kt_quiz_year", 0)
            .putInt("kt_lockpick_year", 0)
            .putBoolean("kt_festival_claimed_year", false)
            .apply()

        // STEP 1: Check PREVIOUS year's ITR compliance BEFORE clearing or adding new year's income!
        val prevIncome = DesiWorldSync.getAnnualIncome(save)
        val filedItr = save.getBoolean("kt_itr_filed_year", false)
        if (age >= 19 && prevIncome > 15_00_000L && !filedItr) {
            val noticeFine = minOf(money.toLong(), (DesiBankingVault.computeNewRegimeTaxInr(prevIncome) * 0.25).toLong().coerceAtLeast(15_000L)).toInt()
            if (noticeFine > 0) money -= noticeFine
            val cibilNow = (DesiBankingVault.getCibil(save) - 18).coerceAtLeast(300)
            save.edit().putInt("kt_cibil_score", cibilNow).apply()
            addLifeEvent("🧾 Income Tax Notice: Missed ITR on ${DesiLifeProfile.formatInr(prevIncome)} income (Late fee: ${DesiLifeProfile.formatInr(noticeFine.toLong())}, CIBIL: $cibilNow).")
        }
        DesiWorldSync.resetAnnualIncome(save)

        // STEP 2: Run annual career payroll (records its own taxable salary) & resets
        DesiBankingVault.onAnnualUpdate(this)
        DesiSocialCircle.onAnnualReset(this)
        DesiCareerSuite.applyAnnualCareerPayroll(this)
        DesiCareerSuite.onAnnualReset(this)
        DesiCinemaStudio.onAnnualReset(this)
        DesiCricketCareer.onAnnualReset(this)
        DesiSocialFeed.onAnnualReset(this)
        DesiAstrologyHub.onAnnualReset(this)
        DesiDestinyWheel.onAnnualReset(this)
        DesiDrivingAcademy.onAnnualReset(this)

        // STEP 3: Run all passive empire updates & capture their REAL net income for this year's ITR!
        val cashBeforeEmpires = money.toLong()
        DesiStartupTank.onAnnualUpdate(this)
        DesiElectionArena.onAnnualUpdate(this)
        DesiBlackMarket.onAnnualUpdate(this)
        DesiWealthTerminal.onAnnualUpdate(this)
        DesiPodcastEmpire.onAnnualUpdate(this)
        DesiLandlordEmpire.onAnnualUpdate(this)
        DesiSyndicateEmpire.onAnnualUpdate(this)
        DesiSpaceAgency.onAnnualUpdate(this)
        DesiSpyAgency.onAnnualUpdate(this)
        DesiFighterMode.onAnnualUpdate(this)
        DesiEsportsArena.onAnnualUpdate(this)
        DesiBusinessFranchise.onAnnualUpdate(this)
        DesiFilmProductionStudio.onAnnualUpdate(this)
        DesiWildlifeSanctuary.onAnnualUpdate(this)
        DesiYogaAshram.onAnnualUpdate(this)
        DesiMusicProducer.onAnnualUpdate(this)
        DesiJobsDirectory.onAnnualUpdate(this)
        DesiArmedForces.onAnnualUpdate(this)
        DesiFashionRunway.onAnnualUpdate(this)
        DesiProSportsLeagues.onAnnualUpdate(this)
        DesiRoyalDynasty.onAnnualUpdate(this)
        DesiCruiseCaptain.onAnnualUpdate(this)
        DesiNightLord.onAnnualUpdate(this)
        DesiCivicMovements.onAnnualUpdate(this)
        DesiHospitalSurgeon.onAnnualReset(this)
        DesiRhythmConcert.onAnnualReset(this)
        DesiMysticAcademy.onAnnualReset(this)
        DesiOutdoorsHub.onAnnualReset(this)
        DesiCyberOps.onAnnualReset(this)
        val empireNetGain = (money.toLong() - cashBeforeEmpires).coerceAtLeast(0L)
        if (empireNetGain > 0L) {
            DesiWorldSync.recordAnnualIncome(save, empireNetGain)
        }

        // Underground black-money street cuts (kept off legal ITR books!), Upkeep, Family & Gambling ticks
        DesiUnderworldJobs.onAnnualUpdate(this)
        DesiLuxuryGarage.onAnnualUpdate(this)
        DesiGoaCasino.onAnnualUpdate(this)
        DesiFamilyStudio.onAnnualUpdate(this)
        val jailLeft = save.getInt("kt_prison_years_left", 0)
        if (jailLeft > 0) {
            val nextY = (jailLeft - 1).coerceAtLeast(0)
            save.edit()
                .putInt("kt_prison_years_left", nextY)
                .putInt("jail_years", save.getInt("jail_years", 0) + 1)
                .apply()
            addLifeEvent(if (nextY == 0) "⛓️ Completed your Central Jail sentence and walked free!" else "⛓️ Served 1 year in Central Jail ($nextY year(s) left).")
        }

        // Advance Indian Economy Cycle, Season & Bullion Prices
        val econLog = DesiEconomyNewsEngine.advanceYear(this)

        // Family age-up & upkeep
        processAnnualFamilyUpdate()

        // Realism update: Lifestyle rent/benefits, Pet aging, Skill cooldown reset
        DesiRealismManager.onAnnualUpdate(this)

        // Milestone age log
        val milestone = when (age) {
            1 -> "🎂 Celebrated your 1st birthday with family & laddoos!"
            5 -> "🎒 Ready to start primary school!"
            6 -> "🏫 First day of school begins."
            15 -> "📝 Entered Class 10 — SSLC board exam year!"
            16 -> "🎓 Ready to pick your PUC stream."
            18 -> "🇮🇳 Turned 18! Adult careers, driving, voting, NRI, trading & romance unlocked!"
            21 -> "✨ Turned 21 — prime career & business building years!"
            60 -> "🪷 Turned 60 — eligible for senior benefits & legacy planning."
            else -> {
                happiness = (happiness - 1).coerceAtLeast(0)
                "🎂 Turned $age years old. $econLog"
            }
        }
        addLifeEvent(milestone)

        // Reset study counters for new academic year
        schoolStudyEffort = (schoolStudyEffort - 15).coerceAtLeast(0)
        pucStudySessions = 0
        pucStudyEffort = (pucStudyEffort - 15).coerceAtLeast(0)
        degreeStudySessions = 0
        degreeStudyEffort = (degreeStudyEffort - 20).coerceAtLeast(0)
        masterStudySessions = 0
        masterStudyEffort = (masterStudyEffort - 20).coerceAtLeast(0)

        if (!sslcPassed) sslcAttempted = false
        if (!pucPassed) pucAttempted = false

        if (age in 6..14 && schoolType.isNotEmpty()) {
            educationStatus = "Class ${age - 5}"
        } else if (age >= 15 && !sslcPassed) {
            educationStatus = "SSLC Exam Prep"
        }
        if (age >= 16 && sslcPassed && !pucPassed) {
            educationStatus = if (pucStream.isEmpty()) "PUC Admission Pending"
            else "PUC Year ${(age - 15).coerceIn(1, 2)}"
        }
        if (age >= 18 && degreeCourse.isNotEmpty() && !degreeCompleted && pucPassed) {
            val yrs = (age - degreeStartAge).coerceAtLeast(0)
            educationStatus = "Degree Year ${(yrs + 1).coerceAtMost(getDegreeDuration(degreeCourse))}"
        }
        if (age >= 18 && masterCourse.isNotEmpty() && !masterCompleted) {
            val yrs = (age - masterStartAge).coerceAtLeast(0)
            educationStatus = "$masterCourse – Yr ${(yrs + 1).coerceAtMost(getMasterDuration(masterCourse))}"
        }

        // Automatic board & university exams
        highlights.addAll(processAutomaticExams())

        // Kotlin engine annual ticks (Fame, NRI, Romance)
        val beforeSideTicks = money.toLong()
        val fameTick = FameCreatorManager.applyAnnualFameUpdate(save, money)
        money = fameTick.newMoney
        fameTick.logMessage?.let { addLifeEvent("🎬 $it") }

        val nriTick = NriEmigrationManager.applyAnnualNriUpdate(save, money)
        money = nriTick.newMoney
        nriTick.logMessage?.let { addLifeEvent("✈️ $it") }

        val romanceTick = MatrimonyDramaManager.applyAnnualRomanceUpdate(save, money)
        money = romanceTick.newMoney
        romanceTick.logMessage?.let { addLifeEvent("❤️ $it") }

        val sideGain = (money.toLong() - beforeSideTicks).coerceAtLeast(0L)
        if (sideGain > 0L) DesiWorldSync.recordAnnualIncome(save, sideGain)

        val (liquidPost, sweptPost) = DesiWorldSync.sweepLongCashToFd(save, money.toLong())
        money = liquidPost
        if (sweptPost > 0L) {
            addLifeEvent("🏦 Auto-swept ${DesiLifeProfile.formatInr(sweptPost)} excess cash into your 7.2% FD Vault!")
        }

        recordNetWorthPoint()
        saveGame()
        return highlights
    }

    private fun processAnnualFamilyUpdate() {
        val married = save.getBoolean("family_married", false)
        val children = save.getString("family_children", "") ?: ""
        var childCount = 0

        if (children.isNotBlank()) {
            val updated = children.split("|").mapNotNull { raw ->
                val item = raw.trim()
                if (item.isEmpty()) return@mapNotNull null
                childCount++
                val start = item.lastIndexOf("(Age ")
                val end = item.lastIndexOf(")")
                if (start >= 0 && end > start) {
                    val parsed = item.substring(start + 5, end).trim().toIntOrNull()
                    if (parsed != null) {
                        "${item.substring(0, start).trim()} (Age ${parsed + 1})"
                    } else item
                } else item
            }.joinToString("|")
            save.edit().putString("family_children", updated).apply()
        }

        if (married) {
            val upkeep = 5000 + childCount * 2000
            if (money >= upkeep) {
                money -= upkeep
                addLifeEvent("🏠 Paid annual family upkeep of ${DesiLifeProfile.formatInr(upkeep.toLong())}.")
            } else {
                happiness = (happiness - 3).coerceAtLeast(0)
                addLifeEvent("⚠️ Struggled to afford family upkeep of ${DesiLifeProfile.formatInr(upkeep.toLong())}.")
            }
        }
    }

    private fun processAutomaticExams(): List<String> {
        val results = mutableListOf<String>()

        if (!sslcPassed && schoolType.isNotEmpty() && age >= 15) {
            sslcAttempted = true
            examMarks = (20 + intelligence / 3 + schoolStudyEffort / 3 + Random.nextInt(26)).coerceAtMost(100)
            sslcPassed = examMarks >= 40
            educationStatus = if (sslcPassed) "SSLC Passed" else "SSLC Failed"
            val msg = "📝 SSLC Board Exam: ${if (sslcPassed) "PASSED 🎉" else "FAILED"} ($examMarks/100)."
            addLifeEvent(msg)
            results.add(msg)
            if (sslcPassed) onCelebration?.invoke("SSLC Passed!")
        }

        if (sslcPassed && !pucPassed && pucStream.isNotEmpty() && pucStartAge >= 0 && age >= pucStartAge + 2) {
            pucAttempted = true
            examMarks = (18 + intelligence / 3 + pucStudyEffort / 3 + Random.nextInt(26)).coerceAtMost(100)
            pucPassed = examMarks >= 40
            educationStatus = if (pucPassed) "PUC Passed" else "PUC Failed"
            val msg = "🎓 PUC ($pucStream) Board Exam: ${if (pucPassed) "PASSED 🎉" else "FAILED"} ($examMarks/100)."
            addLifeEvent(msg)
            results.add(msg)
            if (pucPassed) onCelebration?.invoke("PUC Passed!")
        }

        if (pucPassed && degreeCourse.isNotEmpty() && !degreeCompleted &&
            degreeStartAge >= 0 && age >= degreeStartAge + getDegreeDuration(degreeCourse)
        ) {
            examMarks = (15 + intelligence / 3 + degreeStudyEffort / 3 + Random.nextInt(26)).coerceAtMost(100)
            if (examMarks >= 40) {
                degreeCompleted = true
                educationStatus = "Graduated ($degreeCourse)"
                intelligence = (intelligence + 10).coerceAtMost(100)
                happiness = (happiness + 10).coerceAtMost(100)
                val msg = "🎓 Graduated in $degreeCourse with $examMarks/100!"
                addLifeEvent(msg)
                results.add(msg)
                onCelebration?.invoke("Graduated!")
            } else {
                educationStatus = "Degree Exam Failed"
                val msg = "📝 Failed final $degreeCourse exam ($examMarks/100). Retake next year."
                addLifeEvent(msg)
                results.add(msg)
            }
        }

        if (degreeCompleted && masterCourse.isNotEmpty() && !masterCompleted &&
            masterStartAge >= 0 && age >= masterStartAge + getMasterDuration(masterCourse)
        ) {
            examMarks = (15 + intelligence / 3 + masterStudyEffort / 3 + Random.nextInt(26)).coerceAtMost(100)
            if (examMarks >= 40) {
                masterCompleted = true
                educationStatus = "Postgraduate ($masterCourse)"
                intelligence = (intelligence + 12).coerceAtMost(100)
                happiness = (happiness + 10).coerceAtMost(100)
                val msg = "🏆 Completed $masterCourse with $examMarks/100!"
                addLifeEvent(msg)
                results.add(msg)
                onCelebration?.invoke("Master's Complete!")
            } else {
                educationStatus = "PG Exam Failed"
                val msg = "📝 Failed final $masterCourse exam ($examMarks/100). Retake next year."
                addLifeEvent(msg)
                results.add(msg)
            }
        }

        return results
    }

    fun checkDeath(): String? = LegacyRibbonManager.checkMortality(age, health)
}
