package com.desilife.app.core

import android.content.SharedPreferences
import com.desilife.app.engine.DesiLifeProfile
import kotlin.math.roundToInt
import kotlin.random.Random

enum class IndianSeason(val emoji: String, val label: String) {
    SUMMER("☀️", "Summer"),
    MONSOON("🌧️", "Monsoon"),
    DIWALI_AUTUMN("🪔", "Festive Season"),
    WINTER("❄️", "Winter");

    companion object {
        fun fromOrdinal(ord: Int): IndianSeason = entries[ord.mod(entries.size)]
    }
}

enum class EconomyPhase(
    val emoji: String,
    val title: String,
    val hustleMultiplier: Double,
    val inflationNote: String,
    val goldDriftPercent: Int
) {
    BULL_RUN("🚀", "Sensex Bull Run", 1.25, "High startup hiring & booming markets", 4),
    STEADY_GROWTH("📈", "Steady Growth", 1.05, "Balanced inflation & steady raises", 5),
    MONSOON_INFLATION("🌧️", "Monsoon Inflation", 0.95, "Higher living costs; gold rallies strongly", 11),
    MARKET_DIP("📉", "Market Correction", 0.85, "Tighter budgets; great dip to accumulate gold", -4),
    FESTIVE_BOOM("🪔", "Festive Consumption Boom", 1.18, "Strong retail & creator sponsorships", 8);

    companion object {
        fun fromName(name: String?): EconomyPhase =
            entries.firstOrNull { it.name == name } ?: STEADY_GROWTH
    }
}

object DesiEconomyNewsEngine {

    private const val KEY_PHASE = "kt_econ_phase"
    private const val KEY_SEASON = "kt_indian_season"
    private const val KEY_GOLD_10G = "kt_gold_price_10g"
    private const val KEY_SILVER_100G = "kt_silver_price_100g"
    private const val KEY_SENSEX = "kt_sensex_level"
    private const val KEY_HEADLINE = "kt_breaking_headline"

    fun getSeason(save: SharedPreferences): IndianSeason =
        IndianSeason.fromOrdinal(save.getInt(KEY_SEASON, 0))

    fun getPhase(save: SharedPreferences): EconomyPhase =
        EconomyPhase.fromName(save.getString(KEY_PHASE, EconomyPhase.STEADY_GROWTH.name))

    fun getGoldPricePer10g(save: SharedPreferences): Int =
        save.getInt(KEY_GOLD_10G, 78_500).coerceIn(48_000, 1_85_000)

    fun getGoldPricePerGram(save: SharedPreferences): Int =
        (getGoldPricePer10g(save) / 10.0).roundToInt()

    fun getSilverPricePer100g(save: SharedPreferences): Int =
        save.getInt(KEY_SILVER_100G, 9_600).coerceIn(5_500, 28_000)

    fun getSensexLevel(save: SharedPreferences): Int =
        save.getInt(KEY_SENSEX, 82_400).coerceIn(42_000, 2_50_000)

    fun initForNewLife(save: SharedPreferences) {
        save.edit()
            .putString(KEY_PHASE, EconomyPhase.STEADY_GROWTH.name)
            .putInt(KEY_SEASON, Random.nextInt(IndianSeason.entries.size))
            .putInt(KEY_GOLD_10G, 78_500)
            .putInt(KEY_SILVER_100G, 9_600)
            .putInt(KEY_SENSEX, 82_400)
            .putString(KEY_HEADLINE, "🇮🇳 SENSEX STEADY AT 82,400  •  24K GOLD AT ₹78,500/10g  •  MONSOON FORECAST NORMAL  •  UPI CROSSES RECORD VOLUMES")
            .apply()
    }

    fun advanceSeasonMonthly(save: SharedPreferences) {
        val next = (save.getInt(KEY_SEASON, 0) + 1) % IndianSeason.entries.size
        save.edit().putInt(KEY_SEASON, next).apply()
    }

    fun advanceYear(engine: DesiEngine): String {
        val save = engine.save
        val oldPhase = getPhase(save)
        // 55% chance economy shifts to a new realistic macro phase
        val newPhase = if (Random.nextInt(100) < 55) {
            EconomyPhase.entries.random()
        } else oldPhase

        val nextSeason = (save.getInt(KEY_SEASON, 0) + 1) % IndianSeason.entries.size
        val season = IndianSeason.fromOrdinal(nextSeason)

        // Update 24K Gold & Silver realistically in ₹
        val oldGold = getGoldPricePer10g(save)
        val goldPct = newPhase.goldDriftPercent + Random.nextInt(-5, 9)
        val newGold = (oldGold * (1.0 + goldPct / 100.0)).roundToInt().coerceIn(52_000, 1_85_000)

        val oldSilver = getSilverPricePer100g(save)
        val silverPct = newPhase.goldDriftPercent + Random.nextInt(-7, 11)
        val newSilver = (oldSilver * (1.0 + silverPct / 100.0)).roundToInt().coerceIn(5_800, 28_000)

        val oldSensex = getSensexLevel(save)
        val sensexPct = when (newPhase) {
            EconomyPhase.BULL_RUN -> Random.nextInt(8, 22)
            EconomyPhase.FESTIVE_BOOM -> Random.nextInt(5, 14)
            EconomyPhase.STEADY_GROWTH -> Random.nextInt(3, 11)
            EconomyPhase.MONSOON_INFLATION -> Random.nextInt(-4, 6)
            EconomyPhase.MARKET_DIP -> Random.nextInt(-16, -2)
        }
        val newSensex = (oldSensex * (1.0 + sensexPct / 100.0)).roundToInt().coerceIn(45_000, 2_50_000)

        val ticker = buildTickerText(engine, newPhase, season, newGold, newSilver, newSensex, sensexPct)

        save.edit()
            .putString(KEY_PHASE, newPhase.name)
            .putInt(KEY_SEASON, nextSeason)
            .putInt(KEY_GOLD_10G, newGold)
            .putInt(KEY_SILVER_100G, newSilver)
            .putInt(KEY_SENSEX, newSensex)
            .putString(KEY_HEADLINE, ticker)
            .apply()

        return "${newPhase.emoji} Economy: ${newPhase.title} (Sensex ${formatNumber(newSensex)}, Gold ₹${formatNumber(newGold)}/10g)."
    }

    fun getCurrentTicker(engine: DesiEngine): String {
        val saved = engine.save.getString(KEY_HEADLINE, null)
        if (!saved.isNullOrBlank()) return saved
        return buildTickerText(
            engine,
            getPhase(engine.save),
            getSeason(engine.save),
            getGoldPricePer10g(engine.save),
            getSilverPricePer100g(engine.save),
            getSensexLevel(engine.save),
            4
        )
    }

    private fun buildTickerText(
        engine: DesiEngine,
        phase: EconomyPhase,
        season: IndianSeason,
        gold10g: Int,
        silver100g: Int,
        sensex: Int,
        sensexPct: Int
    ): String {
        val parts = mutableListOf<String>()
        val arrow = if (sensexPct >= 0) "▲ +$sensexPct%" else "▼ $sensexPct%"
        parts.add("${phase.emoji} ${phase.title.uppercase()}: SENSEX ${formatNumber(sensex)} ($arrow)")
        parts.add("🪙 24K GOLD ₹${formatNumber(gold10g)}/10g  •  SILVER ₹${formatNumber(silver100g)}/100g")
        parts.add("${season.emoji} ${season.label.uppercase()} ACROSS INDIA")

        // Personalised breaking news when the player makes waves!
        val netWorth = engine.getNetWorth()
        val fame = engine.getFame()
        val save = engine.save
        when {
            DesiWorldSync.isJailed(save) ->
                parts.add("⛓️ BREAKING: ${engine.playerName.uppercase()} SERVING SENTENCE IN CENTRAL JAIL (${DesiWorldSync.getPrisonYearsLeft(save)}Y LEFT)")
            DesiElectionArena.getOfficeLevel(save) >= 4 ->
                parts.add("🇮🇳 NATIONAL DESK: ${DesiElectionArena.getOfficeTitle(save).uppercase()} ${engine.playerName.uppercase()} LEADS POLICY REFORMS")
            DesiSpaceAgency.getRank(save) >= 3 ->
                parts.add("🛰️ ISRO SRIHARIKOTA: ${engine.playerName.uppercase()} SPEARHEADS BHARAT SPACE MISSIONS")
            DesiStartupTank.hasStartup(save) && DesiStartupTank.getValuationLakhs(save) >= 10_000L ->
                parts.add("🦄 UNICORN ALERT: ${DesiStartupTank.getStartupName(save).uppercase()} VALUED AT ${DesiStartupTank.formatValuation(DesiStartupTank.getValuationLakhs(save))}")
            netWorth >= 10_00_00_000L ->
                parts.add("💎 FORBES INDIA: ${engine.playerName.uppercase()} CROSSES ${DesiLifeProfile.formatInr(netWorth)} NET WORTH!")
            DesiFilmProductionStudio.getTotalBoxOfficeCr(save) >= 50L ->
                parts.add("🎬 PAN-INDIA BOX OFFICE: ${DesiFilmProductionStudio.getBannerName(save).uppercase()} CROSSES ₹${DesiFilmProductionStudio.getTotalBoxOfficeCr(save)} CR GROSS!")
            DesiWildlifeSanctuary.getSpeciesCount(save) >= 3 ->
                parts.add("🐅 CONSERVATION WATCH: ${DesiWildlifeSanctuary.getReserveName(save).uppercase()} HAILED AS INDIA'S MODEL ECO-RESERVE!")
            DesiYogaAshram.getDisciples(save) >= 2_500L ->
                parts.add("✨ WELLNESS WAVE: ${DesiYogaAshram.getAshramName(save).uppercase()} ATTRACTS GLOBAL SEEKERS!")
            DesiMusicProducer.getPlatinumPlaques(save) >= 1 ->
                parts.add("🎧 MUSIC CHARTS: ${DesiMusicProducer.getLabelName(save).uppercase()} TOPS SPOTIFY INDIA WITH ${DesiMusicProducer.getPlatinumPlaques(save)} PLATINUM HIT(S)!")
            DesiOutdoorsHub.getSummitsCount(save) >= 3 ->
                parts.add("🏔️ ADVENTURE INDIA: ${engine.playerName.uppercase()} CONQUERS ${DesiOutdoorsHub.getSummitsCount(save)} ICONIC INDIAN PEAKS!")
            DesiCyberOps.getWhiteHatBounties(save) >= 2 ->
                parts.add("💻 CYBER SECURITY: ${engine.playerName.uppercase()} PATCHES CRITICAL BANKING ZERO-DAYS ACROSS BHARAT!")
            DesiArmedForces.getRank(save) >= 4 ->
                parts.add("🇮🇳 DEFENCE DESK: ${DesiArmedForces.getRankTitle(save).uppercase()} ${engine.playerName.uppercase()} LEADS TRI-SERVICES OPERATIONS!")
            DesiFashionRunway.getTier(save) >= 4 ->
                parts.add("👑 FASHION WEEK: ${engine.playerName.uppercase()} DAZZLES PARIS & LAKMÉ RUNWAYS!")
            DesiJobsDirectory.getHighestTierReached(save) >= 5 && DesiJobsDirectory.hasActiveJob(save) ->
                parts.add("💼 INDUSTRY ICON: ${engine.playerName.uppercase()} NAMED ${DesiJobsDirectory.getActiveJobTitle(save).uppercase()}!")
            DesiUnderworldJobs.hasIllegalJob(save) && DesiUnderworldJobs.getRank(save) >= 4 ->
                parts.add("🚨 SPECIAL TASK FORCE: SHADOW KINGPIN '${DesiUnderworldJobs.getRankTitle(save).uppercase()}' EVADES POLICE ACROSS ${engine.city.substringBefore(",").uppercase()}!")
            DesiProSportsLeagues.getTrophies(save) >= 1 ->
                parts.add("🏅 SPORTS FLASH: ${engine.playerName.uppercase()} LIFTS ${DesiProSportsLeagues.getSportId(save)} CHAMPIONSHIP WITH ${DesiProSportsLeagues.getFranchiseName(save).uppercase()}!")
            DesiCivicMovements.getReformsPassed(save) >= 1 ->
                parts.add("🇮🇳 CIVIC WAVE: ${engine.playerName.uppercase()}'S '${DesiCivicMovements.getMovementName(save).uppercase()}' INSPIRES NATIONWIDE REFORMS!")
            DesiRoyalDynasty.getRoyalTier(save) >= 2 ->
                parts.add("👑 ROYAL HERITAGE: ${DesiRoyalDynasty.getRoyalTitle(save, engine.gender).uppercase()} HOSTS GRAND PALACE DURBAR!")
            DesiHospitalSurgeon.getLivesSaved(save) >= 5 ->
                parts.add("🩺 MEDICAL EXCELLENCE: ${DesiHospitalSurgeon.getMedicalRankTitle(save).uppercase()} ${engine.playerName.uppercase()} HONOURED FOR LIFESAVING SURGERIES!")
            DesiNightLord.isNightLord(save) && DesiNightLord.getRank(save) >= 4 ->
                parts.add("🧛 MIDNIGHT CHRONICLES: ${DesiNightLord.getRankTitle(DesiNightLord.getRank(save)).uppercase()} ${engine.playerName.uppercase()} RULES THE SHADOWS!")
            DesiCruiseCaptain.hasVessel(save) && DesiCruiseCaptain.getVoyagesCount(save) >= 2 ->
                parts.add("🚢 MARITIME LUXURY: CAPTAIN ${engine.playerName.uppercase()}'S '${DesiCruiseCaptain.getVesselName(save).uppercase()}' SETS NEW CHARTER RECORDS!")
            DesiCricketCareer.getLevel(engine) >= 3 ->
                parts.add("🏏 IPL BUZZ: ${engine.playerName.uppercase()} SHINES FOR ${DesiCricketCareer.getTeamName(engine).uppercase()}")
            fame >= 65 ->
                parts.add("🌟 TRENDING ON X: ${engine.playerName.uppercase()} DOMINATES INDIAN SOCIAL FEEDS!")
            save.getInt("mafia_rank", 0) >= 3 ->
                parts.add("🚨 UNDERWORLD ALERT: COASTAL SYNDICATE EXPANDS ACROSS ${DesiSyndicateEmpire.getControlledZoneCount(save)}/6 ZONES")
            DesiLifeProfile.isNri(save) ->
                parts.add("✈️ GLOBAL DESI: INDIAN DIASPORA REMITTANCES HIT ALL-TIME HIGH")
            else -> {
                val flavour = listOf(
                    "🏏 IPL AUCTION BUZZ HEATS UP ACROSS FRANCHISES",
                    "🚀 BENGALURU STARTUPS RAISE RECORD SEED ROUNDS",
                    "🚆 VANDE BHARAT EXPRESS ADDS NEW COASTAL ROUTES",
                    "🏛️ RBI REVIEWS REPO RATE AMID STRONG DOMESTIC DEMAND",
                    "🎬 INDIAN CINEMA SETS NEW BOX OFFICE RECORDS"
                )
                parts.add(flavour.random())
            }
        }
        return parts.joinToString("     •     ")
    }

    fun buildEconomyReport(engine: DesiEngine): String {
        val save = engine.save
        val phase = getPhase(save)
        val season = getSeason(save)
        val gold10g = getGoldPricePer10g(save)
        val silver100g = getSilverPricePer100g(save)
        val sensex = getSensexLevel(save)
        val ownedGoldG = save.getInt("kt_gold_grams", 0)
        val ownedSilver100 = save.getInt("kt_silver_units", 0)
        val bullionVal = DesiRealismManager.getBullionValueInr(save)

        return buildString {
            append("${phase.emoji} MACRO CYCLE: ${phase.title}\n")
            append("${phase.inflationNote}\n")
            append("Side-Hustle Payout Multiplier: ${(phase.hustleMultiplier * 100).roundToInt()}%\n\n")
            append("${season.emoji} CURRENT SEASON: ${season.label}\n")
            append("The live backdrop & random events react to the Indian season.\n\n")
            append("📈 DALAL STREET & BULLION RATES\n")
            append("• Sensex Index: ${formatNumber(sensex)}\n")
            append("• 24K Gold (10g): ${DesiLifeProfile.formatInr(gold10g.toLong())}\n")
            append("• Silver (100g): ${DesiLifeProfile.formatInr(silver100g.toLong())}\n\n")
            append("🪙 YOUR BULLION LOCKER\n")
            append("• 24K Gold Held: ${ownedGoldG}g\n")
            append("• Silver Held: ${ownedSilver100 * 100}g\n")
            append("• Live Bullion Value: ${DesiLifeProfile.formatInr(bullionVal)}")
        }
    }

    private fun formatNumber(v: Int): String =
        java.text.NumberFormat.getNumberInstance(java.util.Locale("en", "IN")).format(v)
}
