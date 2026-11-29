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

object DesiBusinessFranchise {

    private data class FranchiseDef(
        val id: String,
        val emoji: String,
        val name: String,
        val setupCostInr: Int,
        val baseAnnualProfitInr: Int,
        val fameBonus: Int
    )

    private val FRANCHISES = listOf(
        FranchiseDef("kaapi_cafe", "☕", "Filter Kaapi & Chai Cafe Chain", 3_50_000, 1_40_000, 3),
        FranchiseDef("darshini", "🍛", "Udupi Darshini Veg Restaurant", 12_00_000, 4_20_000, 5),
        FranchiseDef("turf_arena", "🏏", "Floodlit Box-Cricket & Badminton Turf", 22_00_000, 7_80_000, 7),
        FranchiseDef("ev_hub", "⚡", "Highway EV Fast-Charging Plaza", 45_00_000, 15_50_000, 9),
        FranchiseDef("cinema_hall", "🎬", "Boutique 4K Multiplex Theatre", 1_40_00_000, 48_00_000, 15),
        FranchiseDef("jewellery", "💎", "Heritage 24K Gold Jewellery Showroom", 3_20_00_000, 1_15_00_000, 22)
    )

    private fun getOutlets(save: SharedPreferences, id: String): Int =
        save.getInt("kt_fr_outlets_$id", 0).coerceIn(0, 5)

    private fun getRating(save: SharedPreferences, id: String): Int =
        save.getInt("kt_fr_rating_$id", 78).coerceIn(20, 100)

    private fun getValuationFor(save: SharedPreferences, f: FranchiseDef): Long {
        val outlets = getOutlets(save, f.id)
        if (outlets <= 0) return 0L
        val ratingMult = 0.75 + (getRating(save, f.id) / 100.0) * 0.65
        return (f.setupCostInr.toLong() * outlets * 1.25 * ratingMult).roundToLong()
    }

    private fun getAnnualProfitFor(save: SharedPreferences, f: FranchiseDef): Long {
        val outlets = getOutlets(save, f.id)
        if (outlets <= 0) return 0L
        val econMult = DesiEconomyNewsEngine.getPhase(save).hustleMultiplier
        val ratingMult = 0.60 + (getRating(save, f.id) / 100.0) * 0.75
        return (f.baseAnnualProfitInr.toLong() * outlets * ratingMult * econMult).roundToLong()
    }

    fun getOwnedBrandCount(save: SharedPreferences): Int =
        FRANCHISES.count { getOutlets(save, it.id) > 0 }

    fun getTotalValuationInr(save: SharedPreferences): Long =
        FRANCHISES.sumOf { getValuationFor(save, it) }

    fun getTotalAnnualProfitInr(save: SharedPreferences): Long =
        FRANCHISES.sumOf { getAnnualProfitFor(save, it) }

    fun getSummary(save: SharedPreferences): String {
        val brands = getOwnedBrandCount(save)
        return if (brands == 0) {
            "Launch Cafe Chains, Darshinis, Cricket Turfs & Multiplexes (0ms)"
        } else {
            "$brands Brand(s) • Val: ${DesiLifeProfile.formatInr(getTotalValuationInr(save))} • Profit: ${DesiLifeProfile.formatInr(getTotalAnnualProfitInr(save))}/yr"
        }
    }

    fun openFranchiseEmpireHub(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        if (engine.age < 18) {
            DesiTheme.showInfoSheet(activity, "🏪 Indian Franchise Empire", "GST business registration & franchise ownership unlocks at age 18!")
            return
        }

        val save = engine.save
        var mode = "EXPAND" // EXPAND vs SELL

        DesiTheme.showLiveActionHub(
            activity = activity,
            title = "🏪 INDIAN FRANCHISE & RETAIL EMPIRE",
            subtitleProvider = {
                "Brands: ${getOwnedBrandCount(save)}/${FRANCHISES.size} • Annual Net Profit: ${DesiLifeProfile.formatInr(getTotalAnnualProfitInr(save))}/yr"
            },
            statsProvider = {
                listOf(
                    DesiLiveStatPill("💰 Cash", DesiLifeProfile.formatInr(engine.money.toLong()), DesiTheme.GOLD),
                    DesiLiveStatPill("🏪 Value", DesiLifeProfile.formatInr(getTotalValuationInr(save)), DesiTheme.STAT_SMARTS),
                    DesiLiveStatPill("📈 Profit/yr", DesiLifeProfile.formatInr(getTotalAnnualProfitInr(save)), DesiTheme.STAT_HAPPY)
                )
            },
            actionsProvider = {
                val list = mutableListOf<DesiLiveHubAction>()

                list.add(
                    DesiLiveHubAction(
                        "⚡",
                        if (mode == "EXPAND") "Mode: 🚀 LAUNCH & EXPAND Outlets (Tap to switch to Sell)"
                        else "Mode: 💵 SELL Franchises for Exit Payout (Tap to switch)",
                        "Expand up to 5 outlets per brand or cash out at full valuation"
                    ) {
                        mode = if (mode == "EXPAND") "SELL" else "EXPAND"
                        "Switched mode to ${if (mode == "EXPAND") "Launch & Expand" else "Sell & Exit"}!"
                    }
                )

                if (getOwnedBrandCount(save) > 0) {
                    list.add(
                        DesiLiveHubAction("📣", "Run Pan-City Festival Ad Campaign (₹35,000)", "Boosts Customer Rating +12% across all your franchises!") {
                            if (engine.money < 35_000) {
                                DesiSoundFX.alert()
                                "⚠️ Ad campaign budget is ₹35,000."
                            } else {
                                val ed = save.edit()
                                FRANCHISES.forEach { f ->
                                    if (getOutlets(save, f.id) > 0) {
                                        ed.putInt("kt_fr_rating_${f.id}", (getRating(save, f.id) + 12).coerceAtMost(100))
                                    }
                                }
                                ed.apply()
                                engine.applyDelta(cashDelta = -35_000, fameDelta = 3, logText = "📣 Ran a blockbuster festival ad campaign across all your outlets!")
                                onShellSync()
                                "📣 Footfall surging! All franchise customer ratings jumped +12%!"
                            }
                        }
                    )
                }

                FRANCHISES.forEach { f ->
                    val outlets = getOutlets(save, f.id)
                    val rating = getRating(save, f.id)
                    val valInr = getValuationFor(save, f)
                    val profitInr = getAnnualProfitFor(save, f)

                    if (outlets == 0) {
                        list.add(
                            DesiLiveHubAction(
                                f.emoji,
                                "${f.name} — ${DesiLifeProfile.formatInr(f.setupCostInr.toLong())}",
                                "Est. Profit: ${DesiLifeProfile.formatInr(f.baseAnnualProfitInr.toLong())}/yr • Fame +${f.fameBonus}"
                            ) {
                                if (engine.money < f.setupCostInr) {
                                    DesiSoundFX.alert()
                                    "⚠️ Setup investment requires ${DesiLifeProfile.formatInr(f.setupCostInr.toLong())}."
                                } else {
                                    save.edit()
                                        .putInt("kt_fr_outlets_${f.id}", 1)
                                        .putInt("kt_fr_rating_${f.id}", 80)
                                        .putInt("business_count", save.getInt("business_count", 0) + 1)
                                        .apply()
                                    engine.applyDelta(
                                        cashDelta = -f.setupCostInr,
                                        fameDelta = f.fameBonus,
                                        happinessDelta = 10,
                                        logText = "${f.emoji} Grand Opening! Launched ${f.name} (${DesiLifeProfile.formatInr(f.setupCostInr.toLong())})!",
                                        celebrate = "GRAND OPENING!"
                                    )
                                    onShellSync()
                                    "🎉 Ribbon cut! ${f.name} Outlet #1 is open for business!"
                                }
                            }
                        )
                    } else if (mode == "SELL") {
                        list.add(
                            DesiLiveHubAction(
                                "💵",
                                "SELL ${f.emoji} ${f.name} ($outlets Outlets) — ${DesiLifeProfile.formatInr(valInr)}",
                                "Rating: $rating% • Instant acquisition exit payout"
                            ) {
                                val payout = valInr.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
                                save.edit().putInt("kt_fr_outlets_${f.id}", 0).apply()
                                engine.applyDelta(
                                    cashDelta = payout,
                                    happinessDelta = 8,
                                    logText = "💵 Exited ${f.name} ($outlets outlets) for ${DesiLifeProfile.formatInr(payout.toLong())}!",
                                    celebrate = "FRANCHISE EXIT!"
                                )
                                onShellSync()
                                "💵 Sold ${f.name} for ${DesiLifeProfile.formatInr(payout.toLong())}!"
                            }
                        )
                    } else {
                        val expandCost = (f.setupCostInr * 0.85).roundToLong().toInt()
                        val sub = if (outlets < 5) {
                            "Outlets: $outlets/5 • Rating: $rating% • Profit: ${DesiLifeProfile.formatInr(profitInr)}/yr • Tap to Open Outlet #${outlets + 1} (${DesiLifeProfile.formatInr(expandCost.toLong())})"
                        } else {
                            "MAX 5/5 OUTLETS 👑 • Rating: $rating% • Profit: ${DesiLifeProfile.formatInr(profitInr)}/yr"
                        }
                        list.add(
                            DesiLiveHubAction(f.emoji, "${f.name} (Lv $outlets/5)", sub) {
                                if (outlets >= 5) {
                                    "👑 ${f.name} is already maxed at 5 flagship outlets!"
                                } else if (engine.money < expandCost) {
                                    DesiSoundFX.alert()
                                    "⚠️ Opening Outlet #${outlets + 1} requires ${DesiLifeProfile.formatInr(expandCost.toLong())}."
                                } else {
                                    save.edit().putInt("kt_fr_outlets_${f.id}", outlets + 1).apply()
                                    engine.applyDelta(
                                        cashDelta = -expandCost,
                                        fameDelta = 3,
                                        happinessDelta = 6,
                                        logText = "${f.emoji} Expanded ${f.name} to Outlet #${outlets + 1}!"
                                    )
                                    onShellSync()
                                    "🚀 Expanded ${f.name} to ${outlets + 1}/5 outlets!"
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
        val totalProfit = getTotalAnnualProfitInr(save)
        val brands = getOwnedBrandCount(save)
        if (brands > 0 && totalProfit > 0L) {
            val safe = totalProfit.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
            engine.money = (engine.money.toLong() + safe).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
            engine.addLifeEvent("🏪 Retail franchises earned +${DesiLifeProfile.formatInr(safe.toLong())} net profit across $brands brand(s)!")
            // Slight random rating drift
            val ed = save.edit()
            FRANCHISES.forEach { f ->
                if (getOutlets(save, f.id) > 0) {
                    val nr = (getRating(save, f.id) + Random.nextInt(-5, 6)).coerceIn(45, 100)
                    ed.putInt("kt_fr_rating_${f.id}", nr)
                }
            }
            ed.apply()
        }
    }
}
