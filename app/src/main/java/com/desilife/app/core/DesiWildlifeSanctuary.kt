package com.desilife.app.core

import android.app.Activity
import android.content.SharedPreferences
import com.desilife.app.engine.DesiLifeProfile
import com.desilife.app.ui.DesiDialogChoice
import com.desilife.app.ui.DesiLiveHubAction
import com.desilife.app.ui.DesiLiveStatPill
import com.desilife.app.ui.DesiSoundFX
import com.desilife.app.ui.DesiTheme
import kotlin.math.roundToLong
import kotlin.random.Random

object DesiWildlifeSanctuary {

    private data class IndianSpecies(
        val id: String,
        val emoji: String,
        val name: String,
        val habitat: String,
        val rescueCostInr: Int,
        val annualSafariRevInr: Int,
        val karmaGain: Int,
        val fameGain: Int
    )

    private val RESERVES = listOf(
        "🌿 Kabini & Western Ghats Eco-Reserve",
        "🐅 Corbett Foothills Tiger Sanctuary",
        "🦏 Kaziranga Brahmaputra Wetlands",
        "🦁 Sasan Gir Heritage Wildlife Park"
    )

    private val SPECIES = listOf(
        IndianSpecies("peacock", "🦚", "Indian Peacock & Hornbill Aviary", "Canopy Forest", 2_50_000, 1_10_000, 6, 2),
        IndianSpecies("deer", "🦌", "Spotted Chital & Nilgiri Tahr Herd", "Grassland Zone", 4_50_000, 1_90_000, 7, 3),
        IndianSpecies("elephant", "🐘", "Indian Tusker Elephant Corridor", "Riverbank Reserve", 15_00_000, 6_20_000, 12, 6),
        IndianSpecies("lion", "🦁", "Asiatic Lion Pride Conservation", "Dry Scrubland", 28_00_000, 11_50_000, 14, 9),
        IndianSpecies("rhino", "🦏", "Greater One-Horned Assam Rhino", "Marshland Zone", 35_00_000, 14_00_000, 16, 11),
        IndianSpecies("tiger", "🐅", "Royal Bengal Tiger Core Zone", "Dense Bamboo Core", 50_00_000, 22_00_000, 20, 15),
        IndianSpecies("panther", "🐆", "Melanistic Black Panther (Kabini Ghost)", "Misty Rainforest", 75_00_000, 34_00_000, 22, 20)
    )

    fun hasReserve(save: SharedPreferences): Boolean =
        !(save.getString("kt_wild_name", "") ?: "").isEmpty()

    fun getReserveName(save: SharedPreferences): String =
        save.getString("kt_wild_name", "") ?: ""

    private fun isRescued(save: SharedPreferences, id: String): Boolean =
        save.getBoolean("kt_wild_sp_$id", false)

    fun getSpeciesCount(save: SharedPreferences): Int =
        SPECIES.count { isRescued(save, it.id) }

    fun getSafariLevel(save: SharedPreferences): Int =
        save.getInt("kt_wild_safari_lv", 1).coerceIn(1, 5)

    fun getConservationScore(save: SharedPreferences): Int =
        save.getInt("kt_wild_score", 70).coerceIn(10, 100)

    fun getReserveValuationInr(save: SharedPreferences): Long {
        if (!hasReserve(save)) return 0L
        val speciesVal = SPECIES.filter { isRescued(save, it.id) }.sumOf { (it.rescueCostInr * 1.35).roundToLong() }
        val infraVal = getSafariLevel(save) * 12_00_000L
        return 10_00_000L + speciesVal + infraVal
    }

    fun getAnnualEcoRevenueInr(save: SharedPreferences): Long {
        if (!hasReserve(save)) return 0L
        val base = SPECIES.filter { isRescued(save, it.id) }.sumOf { it.annualSafariRevInr.toLong() }
        val safariMult = 1.0 + (getSafariLevel(save) - 1) * 0.25
        val scoreMult = 0.70 + (getConservationScore(save) / 100.0) * 0.50
        return (base * safariMult * scoreMult).roundToLong()
    }

    fun getSummary(save: SharedPreferences): String {
        if (!hasReserve(save)) return "Rescue Bengal Tigers, Elephants & Black Panthers • Eco-Safaris!"
        return "${getReserveName(save)} • ${getSpeciesCount(save)}/7 Species • ${DesiLifeProfile.formatInr(getAnnualEcoRevenueInr(save))}/yr"
    }

    fun openSanctuaryHub(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        if (!DesiWorldSync.guardFreeCitizen(activity, engine, "Indian Wildlife Sanctuary")) return
        if (engine.age < 18) {
            DesiTheme.showInfoSheet(activity, "🐅 Indian Wildlife Sanctuary", "Founding a conservation reserve unlocks at age 18!")
            return
        }

        val save = engine.save
        if (!hasReserve(save)) {
            val choices = RESERVES.map { r ->
                DesiDialogChoice("🌿", "Found $r", "Forest lease & wildlife rescue permit: ₹8,00,000") {
                    if (engine.money < 8_00_000) {
                        DesiTheme.showInfoSheet(activity, "Conservation Grant", "Founding your wildlife sanctuary requires ₹8,00,000.")
                        return@DesiDialogChoice
                    }
                    val clean = r.substringAfter(" ")
                    save.edit()
                        .putString("kt_wild_name", clean)
                        .putInt("kt_wild_safari_lv", 1)
                        .putInt("kt_wild_score", 78)
                        .apply()
                    engine.applyDelta(
                        cashDelta = -8_00_000,
                        karmaDelta = 14,
                        fameDelta = 5,
                        happinessDelta = 12,
                        logText = "🐅 Established '$clean' under India's Eco-Conservation initiative!",
                        celebrate = "SANCTUARY FOUNDED!"
                    )
                    onShellSync()
                    openSanctuaryHub(activity, engine, onShellSync)
                }
            }
            DesiTheme.showChoiceSheet(
                activity,
                "🐅 FOUND AN INDIAN WILDLIFE SANCTUARY",
                "Rescue endangered Indian species & build a world-famous eco-safari reserve!",
                choices
            )
            return
        }

        DesiTheme.showLiveActionHub(
            activity = activity,
            title = "🐅 ${getReserveName(save).uppercase()}",
            subtitleProvider = {
                "Species: ${getSpeciesCount(save)}/${SPECIES.size} • Eco-Safari Lv ${getSafariLevel(save)}/5 • Welfare: ${getConservationScore(save)}%"
            },
            statsProvider = {
                listOf(
                    DesiLiveStatPill("🐾 Species", "${getSpeciesCount(save)}/${SPECIES.size}", DesiTheme.STAT_HAPPY),
                    DesiLiveStatPill("🌿 Welfare", "${getConservationScore(save)}%", DesiTheme.GOLD),
                    DesiLiveStatPill("💵 Safari/yr", DesiLifeProfile.formatInr(getAnnualEcoRevenueInr(save)), DesiTheme.STAT_SMARTS)
                )
            },
            actionsProvider = {
                val safariLv = getSafariLevel(save)
                val list = mutableListOf<DesiLiveHubAction>()

                list.add(
                    DesiLiveHubAction(
                        "🚙",
                        if (safariLv < 5) "Upgrade Eco-Safari Jeeps & Drone Patrols (Lv ${safariLv + 1}) — ${DesiLifeProfile.formatInr((safariLv * 6_00_000L))}"
                        else "Eco-Safari & Anti-Poaching Grid MAXED (Lv 5/5) 👑",
                        if (safariLv < 5) "+25% Annual Safari Revenue & +15% Wildlife Welfare!" else "Top-rated UNESCO-grade conservation reserve in India!"
                    ) {
                        val cost = safariLv * 6_00_000
                        when {
                            safariLv >= 5 -> "👑 Your Eco-Safari & drone patrol grid is already at maximum Level 5!"
                            engine.money < cost -> {
                                DesiSoundFX.alert()
                                "⚠️ Upgrading to Lv ${safariLv + 1} requires ${DesiLifeProfile.formatInr(cost.toLong())}."
                            }
                            else -> {
                                save.edit()
                                    .putInt("kt_wild_safari_lv", safariLv + 1)
                                    .putInt("kt_wild_score", (getConservationScore(save) + 15).coerceAtMost(100))
                                    .apply()
                                engine.applyDelta(
                                    cashDelta = -cost,
                                    karmaDelta = 8,
                                    fameDelta = 4,
                                    happinessDelta = 8,
                                    logText = "🚙 Upgraded ${getReserveName(save)} to Eco-Safari Level ${safariLv + 1} with anti-poaching drones!"
                                )
                                onShellSync()
                                "✅ Upgraded to Eco-Safari Lv ${safariLv + 1}! Safari revenue +25%!"
                            }
                        }
                    }
                )

                list.add(
                    DesiLiveHubAction("📸", "Host National Geographic / VIP Photo Safari (2/yr)", "Earn instant ₹ ticket revenue + Fame + Karma!") {
                        val tours = save.getInt("kt_wild_tours_year", 0)
                        when {
                            getSpeciesCount(save) == 0 -> {
                                DesiSoundFX.alert()
                                "🐾 Rescue at least 1 Indian species first before opening VIP safaris!"
                            }
                            tours >= 2 -> {
                                DesiSoundFX.alert()
                                "⏳ Keep the forest peaceful — max 2 VIP photo safaris per year!"
                            }
                            else -> {
                                val payout = (1_20_000 + getSpeciesCount(save) * 95_000 + safariLv * 60_000)
                                save.edit().putInt("kt_wild_tours_year", tours + 1).apply()
                                engine.applyDelta(
                                    cashDelta = payout,
                                    fameDelta = 5,
                                    karmaDelta = 6,
                                    happinessDelta = 8,
                                    stressDelta = -8,
                                    logText = "📸 Hosted a sold-out wildlife photo safari at ${getReserveName(save)} (+${DesiLifeProfile.formatInr(payout.toLong())})!"
                                )
                                onShellSync()
                                "📸 Stunning tiger & forest shots went viral! +${DesiLifeProfile.formatInr(payout.toLong())}, Fame +5."
                            }
                        }
                    }
                )

                SPECIES.forEach { sp ->
                    val rescued = isRescued(save, sp.id)
                    if (!rescued) {
                        list.add(
                            DesiLiveHubAction(
                                sp.emoji,
                                "Rescue ${sp.name} — ${DesiLifeProfile.formatInr(sp.rescueCostInr.toLong())}",
                                "${sp.habitat} • Safari Rev: +${DesiLifeProfile.formatInr(sp.annualSafariRevInr.toLong())}/yr • Karma +${sp.karmaGain}"
                            ) {
                                if (engine.money < sp.rescueCostInr) {
                                    DesiSoundFX.alert()
                                    "⚠️ Habitat enclosure & rescue transit requires ${DesiLifeProfile.formatInr(sp.rescueCostInr.toLong())}."
                                } else {
                                    save.edit()
                                        .putBoolean("kt_wild_sp_${sp.id}", true)
                                        .putInt("kt_wild_score", (getConservationScore(save) + 6).coerceAtMost(100))
                                        .apply()
                                    if (sp.id == "tiger" || sp.id == "panther") {
                                        DesiWorldSync.pushBreakingHeadline(
                                            save,
                                            "🐅 WILDLIFE MILESTONE: ${engine.playerName.uppercase()} RESCUES ${sp.name.uppercase()} AT ${getReserveName(save).uppercase()}!"
                                        )
                                    }
                                    engine.applyDelta(
                                        cashDelta = -sp.rescueCostInr,
                                        karmaDelta = sp.karmaGain,
                                        fameDelta = sp.fameGain,
                                        happinessDelta = 12,
                                        logText = "${sp.emoji} Rescued and rehomed ${sp.name} at ${getReserveName(save)}!",
                                        celebrate = "${sp.name.uppercase()} RESCUED!"
                                    )
                                    onShellSync()
                                    "🎉 ${sp.name} safely settled in ${sp.habitat}! Karma +${sp.karmaGain}, Fame +${sp.fameGain}!"
                                }
                            }
                        )
                    } else {
                        list.add(
                            DesiLiveHubAction(
                                "✅",
                                "${sp.emoji} ${sp.name} (PROTECTED)",
                                "${sp.habitat} • Thriving! Tap for Vet Care & Feeding (₹25K → Welfare +10%, Karma +4)"
                            ) {
                                if (engine.money < 25_000) {
                                    DesiSoundFX.alert()
                                    "⚠️ Wildlife vet care & nutrition costs ₹25,000."
                                } else {
                                    val ns = (getConservationScore(save) + 10).coerceAtMost(100)
                                    save.edit().putInt("kt_wild_score", ns).apply()
                                    engine.applyDelta(
                                        cashDelta = -25_000,
                                        karmaDelta = 4,
                                        happinessDelta = 5,
                                        logText = "🩺 Provided specialized vet nutrition for ${sp.name} (Welfare: $ns%)."
                                    )
                                    onShellSync()
                                    "🌿 ${sp.name} is healthy & happy! Sanctuary Welfare: $ns%."
                                }
                            }
                        )
                    }
                }

                list
            },
            onClose = { onShellSync() }
        )
    }

    fun onAnnualUpdate(engine: DesiEngine) {
        val save = engine.save
        save.edit().putInt("kt_wild_tours_year", 0).apply()
        if (!hasReserve(save)) return

        val rev = getAnnualEcoRevenueInr(save)
        val drift = Random.nextInt(-5, 4)
        save.edit().putInt("kt_wild_score", (getConservationScore(save) + drift).coerceIn(30, 100)).apply()

        if (rev > 0L) {
            val safe = rev.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
            engine.money = (engine.money.toLong() + safe).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
            engine.addLifeEvent("🐅 ${getReserveName(save)} eco-safari tickets & conservation grants: +${DesiLifeProfile.formatInr(safe.toLong())}!")
        }
    }
}
