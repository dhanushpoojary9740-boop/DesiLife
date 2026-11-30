package com.desilife.app.core

import android.app.Activity
import android.content.SharedPreferences
import com.desilife.app.engine.DesiLifeProfile
import com.desilife.app.engine.SpecialTalent
import com.desilife.app.ui.DesiDialogChoice
import com.desilife.app.ui.DesiLiveHubAction
import com.desilife.app.ui.DesiLiveStatPill
import com.desilife.app.ui.DesiSoundFX
import com.desilife.app.ui.DesiTheme
import kotlin.math.roundToLong
import kotlin.random.Random

object DesiFilmProductionStudio {

    private data class FilmTier(
        val id: String,
        val emoji: String,
        val title: String,
        val budgetInr: Int,
        val ottPreSalePct: Double,
        val maxBoxOfficeMult: Double,
        val minRep: Int
    )

    private val BANNERS = listOf(
        "🎬 Bharat Cine Pictures",
        "🦁 Deccan Mass Studios",
        "🌟 Coastal Wave Creations",
        "👑 Royal Heritage Films"
    )

    private val FILM_TIERS = listOf(
        FilmTier("indie", "📽️", "Indie Festival Drama / Thriller", 25_00_000, 0.45, 2.8, 0),
        FilmTier("commercial", "🔥", "Mass Commercial Action Entertainer", 2_00_00_000, 0.50, 3.6, 25),
        FilmTier("pan_india", "👑", "Pan-India Mytho / Sci-Fi Tentpole", 12_00_00_000, 0.60, 4.8, 55)
    )

    private val GENRE_TITLES = listOf(
        "Kaveri Rising", "Deccan Protocol", "Surya Putra", "Midnight in Mumbai",
        "Karavali Chronicles", "Operation Trishul", "The Last Maharaja", "Neon Bengaluru",
        "Monsoon Raga", "Chanakya's Shadow", "Vikramaditya 2099", "Gully to Glory"
    )

    private val OTT_PLATFORMS = listOf("Prime Video India", "Netflix India", "JioHotstar", "ZEE5 Global")

    fun hasBanner(save: SharedPreferences): Boolean =
        !(save.getString("kt_prod_banner", "") ?: "").isEmpty()

    fun getBannerName(save: SharedPreferences): String =
        save.getString("kt_prod_banner", "") ?: ""

    fun getDirectorRep(save: SharedPreferences): Int =
        save.getInt("kt_prod_rep", 20).coerceIn(0, 100)

    fun getFilmsDirected(save: SharedPreferences): Int =
        save.getInt("kt_prod_films", 0).coerceAtLeast(0)

    fun getNationalAwards(save: SharedPreferences): Int =
        save.getInt("kt_prod_awards", 0).coerceAtLeast(0)

    fun getTotalBoxOfficeCr(save: SharedPreferences): Long =
        save.getLong("kt_prod_bo_cr", 0L).coerceAtLeast(0L)

    fun getStudioValuationInr(save: SharedPreferences): Long {
        if (!hasBanner(save)) return 0L
        val films = getFilmsDirected(save)
        val rep = getDirectorRep(save)
        val boCr = getTotalBoxOfficeCr(save)
        val awards = getNationalAwards(save)
        return (15_00_000L + films * 20_00_000L + rep * 2_50_000L + boCr * 25_00_000L + awards * 1_50_00_000L)
    }

    fun getSummary(save: SharedPreferences): String {
        if (!hasBanner(save)) return "Launch a Production House, direct films & sell OTT digital rights!"
        return "${getBannerName(save)} • ${getFilmsDirected(save)} Film(s) • ₹${getTotalBoxOfficeCr(save)} Cr BO • 🏆 ${getNationalAwards(save)}"
    }

    fun openDirectorStudioHub(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        if (!DesiWorldSync.guardFreeCitizen(activity, engine, "Film Producer & Director Studio")) return
        if (engine.age < 18) {
            DesiTheme.showInfoSheet(activity, "🎬 Film Director & Producer Studio", "Founding a film production banner unlocks at age 18!")
            return
        }

        val save = engine.save
        if (!hasBanner(save)) {
            val choices = BANNERS.map { b ->
                DesiDialogChoice("🎬", "Found $b", "Studio registration & camera gear: ₹10,00,000") {
                    if (engine.money < 10_00_000) {
                        DesiTheme.showInfoSheet(activity, "Seed Budget", "Registering your film production banner requires ₹10,00,000.")
                        return@DesiDialogChoice
                    }
                    val cleanName = b.substringAfter(" ")
                    save.edit()
                        .putString("kt_prod_banner", cleanName)
                        .putInt("kt_prod_rep", 25)
                        .putInt("kt_prod_films", 0)
                        .putLong("kt_prod_bo_cr", 0L)
                        .apply()
                    engine.applyDelta(
                        cashDelta = -10_00_000,
                        fameDelta = 6,
                        happinessDelta = 12,
                        logText = "🎬 Launched your Indian production banner '$cleanName'!",
                        celebrate = "BANNER LAUNCHED!"
                    )
                    onShellSync()
                    openDirectorStudioHub(activity, engine, onShellSync)
                }
            }
            DesiTheme.showChoiceSheet(
                activity,
                "🎬 FOUND YOUR FILM PRODUCTION HOUSE",
                "Direct blockbusters, negotiate OTT deals & chase National Film Awards!",
                choices
            )
            return
        }

        DesiTheme.showLiveActionHub(
            activity = activity,
            title = "🎬 ${getBannerName(save).uppercase()}",
            subtitleProvider = {
                "Films: ${getFilmsDirected(save)} • Total Box Office: ₹${getTotalBoxOfficeCr(save)} Cr • National Awards: 🏆 ${getNationalAwards(save)}"
            },
            statsProvider = {
                listOf(
                    DesiLiveStatPill("⭐ Rep", "${getDirectorRep(save)}%", DesiTheme.GOLD),
                    DesiLiveStatPill("🏢 Studio", DesiLifeProfile.formatInr(getStudioValuationInr(save)), DesiTheme.STAT_SMARTS),
                    DesiLiveStatPill("💰 Cash", DesiLifeProfile.formatInr(engine.money.toLong()), DesiTheme.STAT_HAPPY)
                )
            },
            actionsProvider = {
                val rep = getDirectorRep(save)
                val producedYr = save.getBoolean("kt_prod_released_year", false)
                val list = mutableListOf<DesiLiveHubAction>()

                list.add(
                    DesiLiveHubAction("✍️", "Writer's Room & Script Lab (₹1,50,000)", "Boosts Director Reputation +10% & next film Box Office odds! (2/yr)") {
                        val labs = save.getInt("kt_prod_labs_year", 0)
                        when {
                            labs >= 2 -> {
                                DesiSoundFX.alert()
                                "⏳ Already completed 2 script workshops this year!"
                            }
                            engine.money < 1_50_000 -> {
                                DesiSoundFX.alert()
                                "⚠️ Script lab & screenwriters cost ₹1,50,000."
                            }
                            else -> {
                                val nr = (rep + 10).coerceAtMost(100)
                                save.edit()
                                    .putInt("kt_prod_rep", nr)
                                    .putInt("kt_prod_labs_year", labs + 1)
                                    .apply()
                                engine.applyDelta(
                                    cashDelta = -1_50_000,
                                    intelDelta = 3,
                                    happinessDelta = 5,
                                    logText = "✍️ Locked a razor-sharp screenplay in ${getBannerName(save)}'s writers' room (Director Rep: $nr%)."
                                )
                                onShellSync()
                                "✍️ Tight screenplay locked! Director Rep jumped to $nr%."
                            }
                        }
                    }
                )

                FILM_TIERS.forEach { tier ->
                    val unlocked = rep >= tier.minRep
                    val sub = when {
                        !unlocked -> "🔒 Requires Director Reputation ${tier.minRep}%+ (Current: $rep%)"
                        producedYr -> "⏳ Already released a theatrical film this year — age up for next slate!"
                        else -> "Budget: ${DesiLifeProfile.formatInr(tier.budgetInr.toLong())} • OTT Pre-Sale + Theatrical Box Office!"
                    }
                    list.add(
                        DesiLiveHubAction(tier.emoji, "DIRECT & PRODUCE: ${tier.title}", sub) {
                            when {
                                !unlocked -> {
                                    DesiSoundFX.alert()
                                    "🔒 Build Director Rep to ${tier.minRep}%+ via Indie films & Script Labs first!"
                                }
                                producedYr -> {
                                    DesiSoundFX.alert()
                                    "⏳ Production slate full for this year. Age up to release your next film!"
                                }
                                engine.money < tier.budgetInr -> {
                                    DesiSoundFX.alert()
                                    "⚠️ Funding this production needs ${DesiLifeProfile.formatInr(tier.budgetInr.toLong())} cash."
                                }
                                else -> {
                                    openCastingAndReleasePicker(activity, engine, tier, onShellSync)
                                    "🎬 Greenlighting ${tier.title} — picking star cast & release strategy!"
                                }
                            }
                        }
                    )
                }

                list
            },
            onClose = { onShellSync() }
        )
    }

    private fun openCastingAndReleasePicker(
        activity: Activity,
        engine: DesiEngine,
        tier: FilmTier,
        onShellSync: () -> Unit
    ) {
        val filmTitle = GENRE_TITLES.random()
        val choices = listOf(
            DesiDialogChoice("🌟", "Cast A-List Pan-India Superstar (Mass Hype)", "Huge opening weekend & OTT digital rights bidding") {
                releaseProducedFilm(activity, engine, tier, filmTitle, styleBonus = 12, awardBonus = 0, onShellSync = onShellSync)
            },
            DesiDialogChoice("🏆", "Cast Method Actors & Shoot Practical Locations", "High critic scores & strong National Film Award odds!") {
                releaseProducedFilm(activity, engine, tier, filmTitle, styleBonus = 6, awardBonus = 22, onShellSync = onShellSync)
            },
            DesiDialogChoice("🎵", "Chartbuster Music Album + Diwali Festival Release", "Viral reels, massive family footfall & high audio rights") {
                releaseProducedFilm(activity, engine, tier, filmTitle, styleBonus = 15, awardBonus = 8, onShellSync = onShellSync)
            }
        )
        DesiTheme.showChoiceSheet(
            activity,
            "🎬 PRODUCTION CALL — '$filmTitle'",
            "Budget: ${DesiLifeProfile.formatInr(tier.budgetInr.toLong())} • Choose creative & release strategy:",
            choices
        )
    }

    private fun releaseProducedFilm(
        activity: Activity,
        engine: DesiEngine,
        tier: FilmTier,
        filmTitle: String,
        styleBonus: Int,
        awardBonus: Int,
        onShellSync: () -> Unit
    ) {
        val save = engine.save
        save.edit().putBoolean("kt_prod_released_year", true).apply()

        val rep = getDirectorRep(save)
        val editSkill = DesiRealismManager.getSkillLevel(save, "editing")
        val actingTalent = if (engine.getTalent() == SpecialTalent.ACTING) 14 else 0
        val econMult = DesiEconomyNewsEngine.getPhase(save).hustleMultiplier

        val qualityScore = (
            28 + (rep / 3) + (engine.intelligence / 5) + editSkill * 3 + actingTalent + styleBonus + Random.nextInt(-14, 24)
            ).coerceIn(15, 100)

        val ottPlatform = OTT_PLATFORMS.random()
        val ottDealInr = (tier.budgetInr * tier.ottPreSalePct * (0.75 + qualityScore / 140.0)).roundToLong()

        val (verdict, boMult) = when {
            qualityScore >= 86 -> "👑 ALL-TIME BLOCKBUSTER" to (tier.maxBoxOfficeMult * Random.nextDouble(0.82, 1.10))
            qualityScore >= 70 -> "🔥 SUPERHIT" to (tier.maxBoxOfficeMult * Random.nextDouble(0.55, 0.80))
            qualityScore >= 52 -> "✅ CLEAN HIT" to (tier.maxBoxOfficeMult * Random.nextDouble(0.32, 0.54))
            else -> "😬 BOX OFFICE FLOP" to Random.nextDouble(0.10, 0.28)
        }

        val theatricalShareInr = (tier.budgetInr * boMult * econMult).roundToLong()
        val totalGrossCr = maxOf(1L, ((theatricalShareInr + ottDealInr) * 1.8 / 1_00_00_000.0).roundToLong())
        val netProfitLong = (theatricalShareInr + ottDealInr) - tier.budgetInr.toLong()
        val safeDelta = netProfitLong.coerceIn(-tier.budgetInr.toLong(), Int.MAX_VALUE.toLong()).toInt()

        val wonNationalAward = qualityScore >= 78 && Random.nextInt(100) < (28 + awardBonus)
        val newRep = (rep + if (qualityScore >= 70) 10 else if (qualityScore >= 52) 4 else -6).coerceIn(10, 100)

        save.edit()
            .putInt("kt_prod_films", getFilmsDirected(save) + 1)
            .putInt("kt_prod_rep", newRep)
            .putLong("kt_prod_bo_cr", getTotalBoxOfficeCr(save) + totalGrossCr)
            .putString("kt_prod_last_film", filmTitle)
            .putInt("kt_prod_awards", getNationalAwards(save) + if (wonNationalAward) 1 else 0)
            .apply()

        if (qualityScore >= 84 || wonNationalAward) {
            DesiWorldSync.pushBreakingHeadline(
                save,
                "🎬 BOX OFFICE STORM: ${engine.playerName.uppercase()}'S '$filmTitle' GROSSES ₹$totalGrossCr CR — $verdict!"
            )
        }

        engine.applyDelta(
            cashDelta = safeDelta,
            fameDelta = if (qualityScore >= 70) 12 else 2,
            happinessDelta = if (netProfitLong >= 0) 14 else -8,
            stressDelta = if (netProfitLong >= 0) -6 else 10,
            logText = "🎬 Directed '$filmTitle' (${getBannerName(save)}): $verdict (₹$totalGrossCr Cr Gross, OTT: $ottPlatform, Net P&L: ${if (netProfitLong >= 0) "+" else "-"}${DesiLifeProfile.formatInr(kotlin.math.abs(netProfitLong))})" +
                if (wonNationalAward) " 🏆 WON NATIONAL FILM AWARD!" else ".",
            celebrate = if (wonNationalAward) "🏆 NATIONAL FILM AWARD!" else if (qualityScore >= 70) verdict else null
        )

        val report = buildString {
            append("Film: $filmTitle (${getBannerName(save)})\n")
            append("Critics & Audience Score: $qualityScore / 100\n")
            append("Verdict: $verdict\n\n")
            append("• Budget Spent: ${DesiLifeProfile.formatInr(tier.budgetInr.toLong())}\n")
            append("• $ottPlatform Digital Rights: +${DesiLifeProfile.formatInr(ottDealInr)}\n")
            append("• Producer Theatrical Share: +${DesiLifeProfile.formatInr(theatricalShareInr)}\n")
            append("• Net Producer P&L: ${if (netProfitLong >= 0) "+" else "-"}${DesiLifeProfile.formatInr(kotlin.math.abs(netProfitLong))}\n")
            if (wonNationalAward) append("\n🏆 HONOURED WITH A NATIONAL FILM AWARD!")
        }
        DesiTheme.showInfoSheet(activity, "🎬 BOX OFFICE REPORT", report)
        onShellSync()
    }

    fun onAnnualUpdate(engine: DesiEngine) {
        val save = engine.save
        save.edit()
            .putBoolean("kt_prod_released_year", false)
            .putInt("kt_prod_labs_year", 0)
            .apply()

        if (!hasBanner(save)) return
        val boCr = getTotalBoxOfficeCr(save)
        if (boCr >= 5L) {
            val royalty = (boCr * 1_80_000L).coerceAtMost(4_00_00_000L).toInt()
            engine.money = (engine.money.toLong() + royalty).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
            engine.addLifeEvent("🎬 ${getBannerName(save)} catalogue OTT & satellite royalties: +${DesiLifeProfile.formatInr(royalty.toLong())}!")
        }
    }
}
