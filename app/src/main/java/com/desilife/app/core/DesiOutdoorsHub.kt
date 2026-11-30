package com.desilife.app.core

import android.app.Activity
import android.content.SharedPreferences
import com.desilife.app.engine.DesiLifeProfile
import com.desilife.app.ui.DesiLiveHubAction
import com.desilife.app.ui.DesiLiveStatPill
import com.desilife.app.ui.DesiSoundFX
import com.desilife.app.ui.DesiTheme
import kotlin.random.Random

object DesiOutdoorsHub {

    private data class IndianTrek(
        val id: String,
        val emoji: String,
        val name: String,
        val region: String,
        val altitudeFt: Int,
        val costInr: Int,
        val minHealth: Int
    )

    private data class CatchSpecies(
        val name: String,
        val emoji: String,
        val rewardInr: Int,
        val rarityLabel: String
    )

    private val TREKS = listOf(
        IndianTrek("kudremukh", "🌿", "Kudremukh Peak Trail", "Western Ghats, Karnataka", 6_207, 4_500, 45),
        IndianTrek("triund", "⛰️", "Triund Ridge Camp", "Dharamshala, Himachal", 9_350, 8_500, 52),
        IndianTrek("valley", "🌸", "Valley of Flowers Expedition", "Uttarakhand Himalayas", 12_000, 14_000, 60),
        IndianTrek("kedarkantha", "❄️", "Kedarkantha Snow Summit", "Garhwal Himalayas", 12_500, 18_000, 65),
        IndianTrek("sandakphu", "🏔️", "Sandakphu Everest View Trek", "Darjeeling, West Bengal", 11_930, 22_000, 68),
        IndianTrek("chadar", "🧊", "Chadar Frozen River Expedition", "Zanskar, Ladakh", 11_123, 35_000, 76)
    )

    private val FISH_POOL = listOf(
        CatchSpecies("Malabar Silver Pomfret", "🐟", 3_500, "Fresh Catch"),
        CatchSpecies("Konkan Seer / Surmai", "🐠", 6_500, "Coastal Prize"),
        CatchSpecies("Bengal Padma Hilsa", "✨", 11_000, "Rare Delicacy"),
        CatchSpecies("Cauvery Golden Mahseer", "🏆", 28_000, "Trophy Legend"),
        CatchSpecies("Arabian Bluefin Kingfish", "💎", 45_000, "Mythic Catch")
    )

    fun getSummitsCount(save: SharedPreferences): Int =
        TREKS.count { save.getBoolean("kt_out_trek_${it.id}", false) }

    fun getTrophyFishCount(save: SharedPreferences): Int =
        save.getInt("kt_out_fish_count", 0).coerceAtLeast(0)

    fun hasOutdoorActivity(save: SharedPreferences): Boolean =
        getSummitsCount(save) > 0 || getTrophyFishCount(save) > 0 || save.getInt("kt_out_camps", 0) > 0

    fun getGearValuationInr(save: SharedPreferences): Long {
        val base = if (save.getBoolean("kt_out_caravan", false)) 18_00_000L else 0L
        return base + getSummitsCount(save) * 50_000L + getTrophyFishCount(save) * 15_000L
    }

    fun getSummary(save: SharedPreferences): String =
        "Summits: ${getSummitsCount(save)}/6 • Catches: ${getTrophyFishCount(save)} • Himalayan Treks & Coastal Fishing"

    fun openOutdoorsHub(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        if (!DesiWorldSync.guardFreeCitizen(activity, engine, "Bharat Outdoors & Trekking")) return
        if (engine.age < 10) {
            DesiTheme.showInfoSheet(activity, "🏔️ Bharat Outdoors & Trekking", "Mountain treks, coastal fishing & camping unlock at age 10!")
            return
        }

        val save = engine.save
        DesiTheme.showLiveActionHub(
            activity = activity,
            title = "🏔️ BHARAT OUTDOORS, TREKS & FISHING",
            subtitleProvider = {
                val caravan = if (save.getBoolean("kt_out_caravan", false)) " • 🚐 Expedition Caravan Owned ✓" else ""
                "Summits: ${getSummitsCount(save)}/${TREKS.size} • Trophy Catches: ${getTrophyFishCount(save)}$caravan"
            },
            statsProvider = {
                listOf(
                    DesiLiveStatPill("🏔️ Peaks", "${getSummitsCount(save)}/${TREKS.size}", DesiTheme.GOLD),
                    DesiLiveStatPill("🎣 Catches", "${getTrophyFishCount(save)}", DesiTheme.STAT_SMARTS),
                    DesiLiveStatPill("❤️ Health", "${engine.health}%", DesiTheme.STAT_HAPPY)
                )
            },
            actionsProvider = {
                val tripsYr = save.getInt("kt_out_trips_yr", 0)
                val list = mutableListOf<DesiLiveHubAction>()

                // Coastal & River Fishing
                list.add(
                    DesiLiveHubAction(
                        "🎣",
                        "Coastal / River Angling Trip (₹2,000)",
                        if (tripsYr >= 3) "⏳ Max 3 outdoor expeditions per year — age up!"
                        else "Catch Pomfret, Surmai, Hilsa or ₹45K Trophy Mahseer! (Stress -14%)"
                    ) {
                        when {
                            tripsYr >= 3 -> {
                                DesiSoundFX.alert()
                                "⏳ Already took 3 major outdoor expeditions this year!"
                            }
                            engine.money < 2_000 -> {
                                DesiSoundFX.alert()
                                "⚠️ Fishing boat & rod hire requires ₹2,000 cash."
                            }
                            else -> {
                                save.edit().putInt("kt_out_trips_yr", tripsYr + 1).apply()
                                val roll = Random.nextInt(100)
                                val catch = when {
                                    roll >= 92 -> FISH_POOL[4]
                                    roll >= 78 -> FISH_POOL[3]
                                    roll >= 55 -> FISH_POOL[2]
                                    roll >= 28 -> FISH_POOL[1]
                                    else -> FISH_POOL[0]
                                }
                                save.edit().putInt("kt_out_fish_count", getTrophyFishCount(save) + 1).apply()
                                engine.applyDelta(
                                    cashDelta = catch.rewardInr - 2_000,
                                    healthDelta = 4,
                                    stressDelta = -14,
                                    happinessDelta = 10,
                                    fameDelta = if (catch.rewardInr >= 28_000) 4 else 0,
                                    logText = "${catch.emoji} Reeled in a ${catch.rarityLabel}: ${catch.name} (Auction value: ${DesiLifeProfile.formatInr(catch.rewardInr.toLong())})!",
                                    celebrate = if (catch.rewardInr >= 28_000) "TROPHY CATCH!" else null
                                )
                                onShellSync()
                                "${catch.emoji} ${catch.rarityLabel}! Landed ${catch.name} (+${DesiLifeProfile.formatInr(catch.rewardInr.toLong())}), Stress -14%!"
                            }
                        }
                    }
                )

                // Starlight Camping with Partner / Family / Pet
                list.add(
                    DesiLiveHubAction(
                        "⛺",
                        "Starlight Bonfire Camping (₹3,500)",
                        if (tripsYr >= 3) "⏳ Max 3 outdoor expeditions per year"
                        else "Boosts Partner, Family & Pet bonds +12%, Stress -20%, Happy +12%!"
                    ) {
                        when {
                            tripsYr >= 3 -> {
                                DesiSoundFX.alert()
                                "⏳ Already took 3 major outdoor trips this year!"
                            }
                            engine.money < 3_500 -> {
                                DesiSoundFX.alert()
                                "⚠️ Tent site & campfire meals cost ₹3,500 cash."
                            }
                            else -> {
                                val ed = save.edit()
                                    .putInt("kt_out_trips_yr", tripsYr + 1)
                                    .putInt("kt_out_camps", save.getInt("kt_out_camps", 0) + 1)
                                if ((save.getString("kt_partner_name", "") ?: "").isNotEmpty()) {
                                    ed.putInt("kt_partner_bond", (save.getInt("kt_partner_bond", 70) + 12).coerceAtMost(100))
                                }
                                if ((save.getString("kt_pet_name", "") ?: "").isNotEmpty()) {
                                    ed.putInt("kt_pet_bond", (save.getInt("kt_pet_bond", 75) + 12).coerceAtMost(100))
                                }
                                ed.apply()
                                engine.applyDelta(
                                    cashDelta = -3_500,
                                    healthDelta = 5,
                                    stressDelta = -20,
                                    happinessDelta = 12,
                                    karmaDelta = 4,
                                    logText = "⛺ Camped under a starlit Indian sky with campfire music & loved ones!"
                                )
                                onShellSync()
                                "⛺ Unforgettable campfire night! Stress -20%, Happy +12%, Bonds boosted!"
                            }
                        }
                    }
                )

                // Buy Custom Indian Expedition Caravan
                if (!save.getBoolean("kt_out_caravan", false) && engine.age >= 18) {
                    list.add(
                        DesiLiveHubAction("🚐", "Buy Custom Overland Expedition Caravan (₹18,00,000)", "Rolls into Net Worth, Fame +6, Looks +4 & luxury road-tripping!") {
                            if (engine.money < 18_00_000) {
                                DesiSoundFX.alert()
                                "⚠️ Custom Overland Caravan costs ₹18,00,000 cash."
                            } else {
                                save.edit().putBoolean("kt_out_caravan", true).apply()
                                engine.applyDelta(
                                    cashDelta = -18_00_000,
                                    fameDelta = 6,
                                    looksDelta = 4,
                                    happinessDelta = 14,
                                    logText = "🚐 Bought a custom Overland Expedition Caravan for pan-India mountain & coastal road trips!",
                                    celebrate = "CARAVAN UNLOCKED!"
                                )
                                onShellSync()
                                "🚐 Overland Expedition Caravan parked & ready!"
                            }
                        }
                    )
                }

                // 6 Iconic Indian Mountain Summits
                TREKS.forEach { trek ->
                    val summited = save.getBoolean("kt_out_trek_${trek.id}", false)
                    val sub = if (summited) {
                        "✅ SUMMITED (${trek.altitudeFt} ft) • ${trek.region}"
                    } else {
                        "${trek.region} (${trek.altitudeFt} ft) • Cost: ${DesiLifeProfile.formatInr(trek.costInr.toLong())} • Min Health ${trek.minHealth}%"
                    }
                    list.add(
                        DesiLiveHubAction(if (summited) "✅" else trek.emoji, trek.name, sub) {
                            when {
                                summited -> "🏔️ You already planted your flag atop ${trek.name}!"
                                tripsYr >= 3 -> {
                                    DesiSoundFX.alert()
                                    "⏳ Max 3 outdoor expeditions per year. Age up!"
                                }
                                engine.health < trek.minHealth -> {
                                    DesiSoundFX.alert()
                                    "⚠️ Requires ${trek.minHealth}%+ Health to climb ${trek.name} safely!"
                                }
                                engine.money < trek.costInr -> {
                                    DesiSoundFX.alert()
                                    "⚠️ Trek permits & Sherpa guide cost ${DesiLifeProfile.formatInr(trek.costInr.toLong())}."
                                }
                                else -> {
                                    save.edit()
                                        .putBoolean("kt_out_trek_${trek.id}", true)
                                        .putInt("kt_out_trips_yr", tripsYr + 1)
                                        .apply()
                                    if (trek.altitudeFt >= 11_900) {
                                        DesiWorldSync.pushBreakingHeadline(
                                            save,
                                            "🏔️ SUMMIT TRIUMPH: ${engine.playerName.uppercase()} CONQUERS ${trek.name.uppercase()} (${trek.altitudeFt} FT)!"
                                        )
                                    }
                                    engine.applyDelta(
                                        cashDelta = -trek.costInr,
                                        healthDelta = 8,
                                        happinessDelta = 14,
                                        stressDelta = -18,
                                        fameDelta = 4,
                                        karmaDelta = 5,
                                        logText = "${trek.emoji} Summited ${trek.name} (${trek.altitudeFt} ft, ${trek.region})!",
                                        celebrate = "SUMMIT CONQUERED!"
                                    )
                                    onShellSync()
                                    "🏔️ BREATHTAKING VIEW! Summited ${trek.name} (${trek.altitudeFt} ft)! Health +8, Stress -18."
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

    fun onAnnualReset(engine: DesiEngine) {
        engine.save.edit().putInt("kt_out_trips_yr", 0).apply()
    }
}
