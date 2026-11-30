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
import kotlin.random.Random

object DesiFashionRunway {

    private data class RunwayGig(
        val id: String,
        val emoji: String,
        val title: String,
        val briefStyle: String, // "REGAL", "ENERGY", "AVANT"
        val minTier: Int,
        val payoutInr: Int,
        val fameGain: Int
    )

    private val GIGS = listOf(
        RunwayGig("catalog", "📸", "Myntra & Ethnic Festive Lookbook Shoot", "ENERGY", 1, 85_000, 3),
        RunwayGig("lakme", "✨", "Lakmé Fashion Week — Mumbai Main Ramp", "REGAL", 2, 4_50_000, 8),
        RunwayGig("vogue", "📰", "Vogue India & Harper's Bazaar Cover Shoot", "AVANT", 3, 12_00_000, 12),
        RunwayGig("paris", "👑", "Paris & Milan Luxury Couture Showstopper", "REGAL", 4, 42_00_000, 18)
    )

    fun getTier(save: SharedPreferences): Int =
        save.getInt("kt_mod_tier", 0).coerceIn(0, 5)

    fun getTierTitle(tier: Int): String = when (tier) {
        1 -> "Catalog & Print Model"
        2 -> "Editorial Ramp Model"
        3 -> "Lakmé Showstopper"
        4 -> "Pan-India Luxury Face"
        5 -> "👑 Global Couture Supermodel"
        else -> "Aspiring Model"
    }

    fun getCoversCount(save: SharedPreferences): Int =
        save.getInt("kt_mod_covers", 0).coerceAtLeast(0)

    fun hasCoutureLabel(save: SharedPreferences): Boolean =
        save.getBoolean("kt_mod_own_label", false)

    fun getCoutureValuationInr(save: SharedPreferences): Long {
        if (!hasCoutureLabel(save)) return 0L
        return 35_00_000L + getCoversCount(save) * 18_00_000L + getTier(save) * 25_00_000L
    }

    fun getSummary(save: SharedPreferences): String {
        val t = getTier(save)
        return if (t == 0) "Audition for Lakmé Fashion Week, Vogue Covers & Paris Runways!"
        else "${getTierTitle(t)} • 📸 ${getCoversCount(save)} Show(s)${if (hasCoutureLabel(save)) " • 👗 Couture Label ✓" else ""}"
    }

    fun openFashionRunwayHub(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        if (!DesiWorldSync.guardFreeCitizen(activity, engine, "Fashion & Couture Runway Agency")) return
        if (engine.age < 16) {
            DesiTheme.showInfoSheet(activity, "👑 Fashion & Supermodel Agency", "Modelling portfolios & runway auditions open at age 16!")
            return
        }

        val save = engine.save
        if (getTier(save) == 0) {
            DesiTheme.showChoiceSheet(
                activity,
                "👑 INDIAN FASHION & MODEL AGENCY",
                "Build your portfolio and audition for Mumbai & Delhi modelling scouts (Looks 60%+ recommended)!",
                listOf(
                    DesiDialogChoice("📸", "Shoot Pro Modelling Portfolio & Audition (₹15,000)", "Looks 60%+ gives high agency sign-up odds!") {
                        if (engine.money < 15_000) {
                            DesiTheme.showInfoSheet(activity, "Portfolio Budget", "Professional studio portfolio & agency casting costs ₹15,000 cash.")
                            return@DesiDialogChoice
                        }
                        val looks = engine.getLooks()
                        val bonus = if (engine.getTalent() == SpecialTalent.ACTING) 14 else 0
                        val chance = (28 + looks / 2 + bonus).coerceIn(20, 95)
                        if (Random.nextInt(100) < chance) {
                            save.edit().putInt("kt_mod_tier", 1).putInt("kt_mod_covers", 0).apply()
                            engine.applyDelta(
                                cashDelta = -15_000,
                                looksDelta = 5,
                                fameDelta = 5,
                                happinessDelta = 12,
                                logText = "👑 Signed with a top Mumbai Fashion Agency as a Catalog & Print Model!",
                                celebrate = "SIGNED TO AGENCY!"
                            )
                            onShellSync()
                            openFashionRunwayHub(activity, engine, onShellSync)
                        } else {
                            engine.applyDelta(
                                cashDelta = -15_000,
                                happinessDelta = -4,
                                logText = "📸 Agency scouts loved your energy — boost Looks (Salon/Gym) & audition again!"
                            )
                            DesiTheme.showInfoSheet(activity, "Try Again!", "Scouts advised boosting your Looks (current: $looks%) via Gym/Salon & re-auditioning!")
                            onShellSync()
                        }
                    }
                )
            )
            return
        }

        DesiTheme.showLiveActionHub(
            activity = activity,
            title = "👑 COUTURE RUNWAY & SUPERMODEL HQ",
            subtitleProvider = {
                "${getTierTitle(getTier(save))} • Shows & Covers: ${getCoversCount(save)} • Gigs yr: ${save.getInt("kt_mod_gigs_yr", 0)}/2"
            },
            statsProvider = {
                listOf(
                    DesiLiveStatPill("✨ Looks", "${engine.getLooks()}%", DesiTheme.STAT_LOOKS),
                    DesiLiveStatPill("🌟 Fame", "${engine.getFame()}%", DesiTheme.GOLD),
                    DesiLiveStatPill("📸 Covers", "${getCoversCount(save)}", DesiTheme.STAT_SMARTS)
                )
            },
            actionsProvider = {
                val tier = getTier(save)
                val gigsYr = save.getInt("kt_mod_gigs_yr", 0)
                val list = mutableListOf<DesiLiveHubAction>()

                list.add(
                    DesiLiveHubAction("💃", "Runway Grooming, Pilates & Styling Coach (₹12,000)", "Looks +7%, Health +4%, boosts runway showstopper odds! (2/yr)") {
                        val sessions = save.getInt("kt_mod_train_yr", 0)
                        when {
                            sessions >= 2 -> {
                                DesiSoundFX.alert()
                                "⏳ Already completed 2 styling bootcamps this year!"
                            }
                            engine.money < 12_000 -> {
                                DesiSoundFX.alert()
                                "⚠️ Styling & runway coaching costs ₹12,000 cash."
                            }
                            else -> {
                                save.edit().putInt("kt_mod_train_yr", sessions + 1).apply()
                                engine.applyDelta(
                                    cashDelta = -12_000,
                                    looksDelta = 7,
                                    healthDelta = 4,
                                    happinessDelta = 6,
                                    logText = "💃 Completed elite runway walk & high-fashion styling bootcamp."
                                )
                                onShellSync()
                                "✨ Camera-ready glow! Looks +7%, Health +4%."
                            }
                        }
                    }
                )

                GIGS.forEach { gig ->
                    val unlocked = tier >= gig.minTier
                    val sub = when {
                        !unlocked -> "🔒 Unlocks at ${getTierTitle(gig.minTier)}"
                        gigsYr >= 2 -> "⏳ Max 2 headline fashion gigs per year — age up!"
                        else -> "Pay: ${DesiLifeProfile.formatInr(gig.payoutInr.toLong())} • Match the Designer's Runway Brief!"
                    }
                    list.add(
                        DesiLiveHubAction(gig.emoji, "WALK: ${gig.title}", sub) {
                            when {
                                !unlocked -> {
                                    DesiSoundFX.alert()
                                    "🔒 Advance to ${getTierTitle(gig.minTier)} via earlier shows first!"
                                }
                                gigsYr >= 2 -> {
                                    DesiSoundFX.alert()
                                    "⏳ Fashion calendar full (2/2 gigs this year). Age up!"
                                }
                                else -> {
                                    openRunwayPosePicker(activity, engine, gig, onShellSync)
                                    "✨ Stepping backstage at ${gig.title}..."
                                }
                            }
                        }
                    )
                }

                if (!hasCoutureLabel(save) && tier >= 3) {
                    list.add(
                        DesiLiveHubAction("👗", "Launch Your Own Indian Couture Label (₹25,00,000)", "Adds ₹35L+ valuation to Net Worth & pays annual designer royalties!") {
                            if (engine.money < 25_00_000) {
                                DesiSoundFX.alert()
                                "⚠️ Launching your flagship couture boutique requires ₹25,00,000 cash."
                            } else {
                                save.edit().putBoolean("kt_mod_own_label", true).apply()
                                DesiWorldSync.pushBreakingHeadline(
                                    save,
                                    "👗 COUTURE DEBUT: ${engine.playerName.uppercase()} LAUNCHES LUXURY INDIAN FASHION HOUSE!"
                                )
                                engine.applyDelta(
                                    cashDelta = -25_00_000,
                                    fameDelta = 12,
                                    looksDelta = 4,
                                    happinessDelta = 15,
                                    logText = "👗 Launched your signature Indian Luxury Couture Label!",
                                    celebrate = "COUTURE LABEL LIVE!"
                                )
                                onShellSync()
                                "👑 Your signature couture house is open! Annual royalties unlocked!"
                            }
                        }
                    )
                }

                list
            },
            onClose = { onShellSync() }
        )
    }

    private fun openRunwayPosePicker(
        activity: Activity,
        engine: DesiEngine,
        gig: RunwayGig,
        onShellSync: () -> Unit
    ) {
        val briefHint = when (gig.briefStyle) {
            "REGAL" -> "Designer Brief: Slow, majestic royal heritage poise & eye contact."
            "ENERGY" -> "Designer Brief: Bright smile, crisp turns & youthful festive energy."
            else -> "Designer Brief: Fierce editorial gaze & bold high-fashion stillness."
        }
        val choices = listOf(
            DesiDialogChoice("👑", "Regal Royal Heritage Walk", "Poised, graceful Sabyasachi / Couture energy") {
                resolveRunwayShow(activity, engine, gig, "REGAL", onShellSync)
            },
            DesiDialogChoice("⚡", "High-Energy Festive Showstopper", "Radiant smile & dynamic crowd presence") {
                resolveRunwayShow(activity, engine, gig, "ENERGY", onShellSync)
            },
            DesiDialogChoice("🕶️", "Fierce Avant-Garde Editorial Pose", "Sharp angles & magazine-cover drama") {
                resolveRunwayShow(activity, engine, gig, "AVANT", onShellSync)
            }
        )
        DesiTheme.showChoiceSheet(activity, "✨ ${gig.title.uppercase()}", briefHint, choices)
    }

    private fun resolveRunwayShow(
        activity: Activity,
        engine: DesiEngine,
        gig: RunwayGig,
        chosenStyle: String,
        onShellSync: () -> Unit
    ) {
        val save = engine.save
        save.edit().putInt("kt_mod_gigs_yr", save.getInt("kt_mod_gigs_yr", 0) + 1).apply()

        val matched = chosenStyle == gig.briefStyle
        val score = (engine.getLooks() * 0.55 + engine.getFame() * 0.20 + if (matched) 28 else 8 + Random.nextInt(-8, 12)).toInt()
        val showstopper = score >= 74
        val payout = if (showstopper) (gig.payoutInr * 1.45).toInt() else gig.payoutInr

        val curTier = getTier(save).coerceAtLeast(1)
        val nextTier = if (showstopper) (curTier + 1).coerceAtMost(5) else curTier
        save.edit()
            .putInt("kt_mod_tier", nextTier)
            .putInt("kt_mod_covers", getCoversCount(save) + 1)
            .apply()

        if (nextTier == 5) {
            DesiWorldSync.pushBreakingHeadline(
                save,
                "👑 PARIS & MILAN BOW DOWN: ${engine.playerName.uppercase()} CROWNED GLOBAL COUTURE SUPERMODEL!"
            )
        }

        engine.applyDelta(
            cashDelta = payout,
            fameDelta = if (showstopper) gig.fameGain else gig.fameGain / 2,
            looksDelta = 2,
            happinessDelta = if (showstopper) 13 else 6,
            logText = "${gig.emoji} Walked ${gig.title} (${if (showstopper) "SHOWSTOPPER OVATION!" else "Solid Ramp"}) • Paid ${DesiLifeProfile.formatInr(payout.toLong())}.",
            celebrate = if (showstopper) "👑 SHOWSTOPPER!" else null
        )
        val briefNote = if (matched) "🔥 Nailed the designer's brief!\n" else ""
        DesiTheme.showInfoSheet(
            activity,
            if (showstopper) "👑 STANDING OVATION!" else "✨ Runway Completed",
            "${briefNote}Earned ${DesiLifeProfile.formatInr(payout.toLong())}!\nCurrent Status: ${getTierTitle(nextTier)}"
        )
        onShellSync()
    }

    fun onAnnualUpdate(engine: DesiEngine) {
        val save = engine.save
        save.edit()
            .putInt("kt_mod_gigs_yr", 0)
            .putInt("kt_mod_train_yr", 0)
            .apply()

        val tier = getTier(save)
        if (tier >= 2 && engine.age < 48) {
            val retainer = tier * 3_20_000
            engine.money = (engine.money.toLong() + retainer).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
            engine.addLifeEvent("👑 Luxury brand ambassador retainer (${getTierTitle(tier)}): +${DesiLifeProfile.formatInr(retainer.toLong())}.")
        }
        if (hasCoutureLabel(save)) {
            val sales = (12_00_000L + getCoversCount(save) * 2_80_000L).coerceAtMost(2_50_00_000L).toInt()
            engine.money = (engine.money.toLong() + sales).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
            engine.addLifeEvent("👗 Signature Couture Label annual boutique sales: +${DesiLifeProfile.formatInr(sales.toLong())}!")
        }
    }
}
