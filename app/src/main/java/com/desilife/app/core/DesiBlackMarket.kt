package com.desilife.app.core

import android.app.Activity
import android.content.SharedPreferences
import com.desilife.app.engine.DesiLifeProfile
import com.desilife.app.ui.DesiLiveHubAction
import com.desilife.app.ui.DesiLiveStatPill
import com.desilife.app.ui.DesiSoundFX
import com.desilife.app.ui.DesiTheme
import kotlin.math.roundToLong
import kotlin.random.Random

object DesiBlackMarket {

    private data class RareRelic(
        val id: String,
        val emoji: String,
        val name: String,
        val askPriceInr: Int,
        val annualTicketInr: Int,
        val fameBonus: Int,
        val raidRiskPct: Int
    )

    private val RELICS = listOf(
        RareRelic("wc_1983_bat", "🏏", "1983 World Cup Signed Willow Bat", 8_50_000, 1_10_000, 8, 12),
        RareRelic("mysore_sword", "⚔️", "18th-Century Mysore Royal Ceremonial Sword", 24_00_000, 2_80_000, 12, 22),
        RareRelic("vintage_ambassador", "🚕", "1965 Collector's Vintage Ambassador Classic", 16_00_000, 1_80_000, 7, 10),
        RareRelic("chola_bronze", "🗿", "Ancient Chola Temple Bronze Sculpture", 65_00_000, 7_50_000, 16, 30),
        RareRelic("nizam_brooch", "💎", "Nizam Era Golconda Diamond Brooch", 1_40_00_000, 16_00_000, 22, 34),
        RareRelic("film_poster", "🎞️", "Original 1975 Sholay Hand-Painted Poster", 5_50_000, 75_000, 6, 8)
    )

    private fun isOwned(save: SharedPreferences, id: String): Boolean =
        save.getBoolean("kt_bm_own_$id", false)

    private fun getRelicValue(save: SharedPreferences, relic: RareRelic): Long {
        val v = save.getLong("kt_bm_val_${relic.id}", -1L)
        return if (v > 0L) v else relic.askPriceInr.toLong()
    }

    fun getOwnedCount(save: SharedPreferences): Int =
        RELICS.count { isOwned(save, it.id) }

    fun getMuseumValueInr(save: SharedPreferences): Long =
        RELICS.filter { isOwned(save, it.id) }.sumOf { getRelicValue(save, it) }

    fun getSummary(save: SharedPreferences): String {
        val count = getOwnedCount(save)
        return if (count == 0) {
            "Secret antique auctions, mystery crates & Private Museum vault!"
        } else {
            "$count Rare Relic(s) in Museum • Value: ${DesiLifeProfile.formatInr(getMuseumValueInr(save))}"
        }
    }

    fun openBlackMarketHub(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        if (engine.age < 18) {
            DesiTheme.showInfoSheet(activity, "🕶️ Underground Bazaar & Museum", "Secret antique auctions unlock at age 18.")
            return
        }

        val save = engine.save
        var appraised = false

        DesiTheme.showLiveActionHub(
            activity = activity,
            title = "🕶️ BLACK MARKET & PRIVATE MUSEUM",
            subtitleProvider = {
                val verified = if (appraised) "🔍 Expert Appraiser ON (Zero Fake Risk)" else "⚠️ Unverified Sellers — watch for fakes or raids!"
                "Vault: ${getOwnedCount(save)}/${RELICS.size} Relics • $verified"
            },
            statsProvider = {
                listOf(
                    DesiLiveStatPill("💰 Cash", DesiLifeProfile.formatInr(engine.money.toLong()), DesiTheme.GOLD),
                    DesiLiveStatPill("🏛️ Museum", DesiLifeProfile.formatInr(getMuseumValueInr(save)), DesiTheme.STAT_HAPPY),
                    DesiLiveStatPill("🌟 Fame", "${engine.getFame()}%", DesiTheme.STAT_LOOKS)
                )
            },
            actionsProvider = {
                val list = mutableListOf<DesiLiveHubAction>()

                if (!appraised) {
                    list.add(
                        DesiLiveHubAction("🔍", "Hire Heritage Appraiser (₹25,000)", "Guarantees 100% authentic relics & halves police raid risk!") {
                            if (engine.money < 25_000) {
                                DesiSoundFX.alert()
                                "⚠️ Appraiser fee is ₹25,000."
                            } else {
                                appraised = true
                                engine.applyDelta(cashDelta = -25_000, intelDelta = 1, logText = "🔍 Hired a heritage antique appraiser at the secret bazaar.")
                                onShellSync()
                                "✅ Appraiser active! Every item verified genuine for this visit."
                            }
                        }
                    )
                }

                // Mystery Smuggler's Sealed Crate
                val crateUsed = save.getBoolean("kt_bm_crate_year", false)
                list.add(
                    DesiLiveHubAction(
                        "📦",
                        "Open Mystery Sealed Shipping Crate (₹1,50,000)",
                        if (crateUsed) "Next sealed crate arrives next year" else "Could hold ₹8L antique treasure, rare gold... or junk!"
                    ) {
                        if (crateUsed) {
                            DesiSoundFX.alert()
                            "⏳ Only 1 mystery shipping crate arrives per year!"
                        } else if (engine.money < 1_50_000) {
                            DesiSoundFX.alert()
                            "⚠️ Sealed crate costs ₹1,50,000."
                        } else {
                            save.edit().putBoolean("kt_bm_crate_year", true).apply()
                            val roll = Random.nextInt(100)
                            when {
                                roll < 32 -> {
                                    val treasure = Random.nextInt(4_50_000, 12_50_000)
                                    engine.applyDelta(
                                        cashDelta = treasure - 1_50_000,
                                        happinessDelta = 14,
                                        fameDelta = 5,
                                        logText = "📦 JACKPOT CRATE! Uncovered rare antique coins worth ${DesiLifeProfile.formatInr(treasure.toLong())}!",
                                        celebrate = "TREASURE CRATE!"
                                    )
                                    onShellSync()
                                    "💎 JACKPOT! Crate held rare coins worth ${DesiLifeProfile.formatInr(treasure.toLong())}!"
                                }
                                roll < 68 -> {
                                    val goldGrams = Random.nextInt(18, 35)
                                    save.edit().putInt("kt_gold_grams", save.getInt("kt_gold_grams", 0) + goldGrams).apply()
                                    engine.applyDelta(
                                        cashDelta = -1_50_000,
                                        happinessDelta = 8,
                                        logText = "📦 Found ${goldGrams}g of unmarked 24K Gold inside a mystery crate!"
                                    )
                                    onShellSync()
                                    "🪙 Found ${goldGrams}g of 24K Gold — added straight to your Bullion Locker!"
                                }
                                else -> {
                                    engine.applyDelta(
                                        cashDelta = -1_50_000,
                                        happinessDelta = -6,
                                        stressDelta = 5,
                                        logText = "📦 Mystery crate was packed with counterfeit watches (-₹1.5L)."
                                    )
                                    onShellSync()
                                    "😬 Bust! The crate was full of cheap replicas."
                                }
                            }
                        }
                    }
                )

                // Individual Iconic Indian Relics
                RELICS.forEach { relic ->
                    val owned = isOwned(save, relic.id)
                    val curVal = getRelicValue(save, relic)
                    if (!owned) {
                        list.add(
                            DesiLiveHubAction(
                                relic.emoji,
                                "${relic.name} — ${DesiLifeProfile.formatInr(relic.askPriceInr.toLong())}",
                                "Museum Income: +${DesiLifeProfile.formatInr(relic.annualTicketInr.toLong())}/yr • Risk: ${if (appraised) relic.raidRiskPct / 2 else relic.raidRiskPct}%"
                            ) {
                                if (engine.money < relic.askPriceInr) {
                                    DesiSoundFX.alert()
                                    "⚠️ Requires ${DesiLifeProfile.formatInr(relic.askPriceInr.toLong())} cash."
                                } else {
                                    val risk = if (appraised) relic.raidRiskPct / 2 else relic.raidRiskPct
                                    if (Random.nextInt(100) < risk) {
                                        val fine = minOf(engine.money, (relic.askPriceInr * 0.25).toInt())
                                        save.edit()
                                            .putBoolean("criminal_record", true)
                                            .putInt("crime_count", save.getInt("crime_count", 0) + 1)
                                            .putInt("kt_prison_years_left", 2)
                                            .apply()
                                        DesiWorldSync.onArrestConsequence(save, "SECRET AUCTION STING")
                                        engine.applyDelta(
                                            cashDelta = -fine,
                                            stressDelta = 15,
                                            happinessDelta = -10,
                                            karmaDelta = -10,
                                            logText = "🚨 STING OPERATION! Police raided the secret auction for ${relic.name} (Fine: ${DesiLifeProfile.formatInr(fine.toLong())})!"
                                        )
                                        onShellSync()
                                        "🚨 POLICE STING! Paid ${DesiLifeProfile.formatInr(fine.toLong())} fine — check Central Jail / High Court!"
                                    } else {
                                        val genuine = appraised || Random.nextInt(100) < 78
                                        val actualVal = if (genuine) (relic.askPriceInr * 1.15).roundToLong() else (relic.askPriceInr * 0.30).roundToLong()
                                        save.edit()
                                            .putBoolean("kt_bm_own_${relic.id}", true)
                                            .putLong("kt_bm_val_${relic.id}", actualVal)
                                            .apply()
                                        engine.applyDelta(
                                            cashDelta = -relic.askPriceInr,
                                            fameDelta = if (genuine) relic.fameBonus else 1,
                                            happinessDelta = if (genuine) 12 else -4,
                                            logText = "${relic.emoji} Acquired ${relic.name} for your Private Museum (${if (genuine) "100% Authentic!" else "Replica!"}).",
                                            celebrate = if (genuine) "RARE RELIC ACQUIRED!" else null
                                        )
                                        onShellSync()
                                        if (genuine) "🏆 Authentic masterpiece! Placed in your Private Museum (+${relic.fameBonus} Fame)!"
                                        else "😬 Uh-oh! Turns out it's a replica worth only ${DesiLifeProfile.formatInr(actualVal)}."
                                    }
                                }
                            }
                        )
                    } else {
                        list.add(
                            DesiLiveHubAction(
                                "🏛️",
                                "${relic.emoji} ${relic.name} (IN MUSEUM)",
                                "Live Appraisal: ${DesiLifeProfile.formatInr(curVal)} • Tap to Auction & Sell"
                            ) {
                                val payout = curVal.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
                                save.edit()
                                    .putBoolean("kt_bm_own_${relic.id}", false)
                                    .remove("kt_bm_val_${relic.id}")
                                    .apply()
                                engine.applyDelta(
                                    cashDelta = payout,
                                    logText = "🔨 Auctioned ${relic.name} for ${DesiLifeProfile.formatInr(payout.toLong())}."
                                )
                                onShellSync()
                                "🔨 Sold ${relic.name} at auction for ${DesiLifeProfile.formatInr(payout.toLong())}!"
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
        save.edit().putBoolean("kt_bm_crate_year", false).apply()

        var ticketIncome = 0L
        for (relic in RELICS) {
            if (!isOwned(save, relic.id)) continue
            val cur = getRelicValue(save, relic)
            val newVal = (cur * (100 + Random.nextInt(5, 16)) / 100.0).roundToLong()
            save.edit().putLong("kt_bm_val_${relic.id}", newVal).apply()
            ticketIncome += relic.annualTicketInr
        }

        if (ticketIncome > 0L) {
            val safe = ticketIncome.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
            engine.money = (engine.money.toLong() + safe).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
            engine.addLifeEvent("🏛️ Private Museum ticket sales earned +${DesiLifeProfile.formatInr(safe.toLong())}!")
        }
    }
}
