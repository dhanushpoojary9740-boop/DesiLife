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

object DesiLandlordEmpire {

    private data class IndianProperty(
        val id: String,
        val emoji: String,
        val name: String,
        val city: String,
        val basePriceInr: Int,
        val baseAnnualRentInr: Int,
        val fameBonus: Int
    )

    private val PROPERTIES = listOf(
        IndianProperty("blr_1bhk", "🏢", "1BHK IT Corridor Flat", "Bengaluru", 55_00_000, 4_20_000, 2),
        IndianProperty("mlr_villa", "🌴", "Coastal Homestay Villa", "Mangaluru / Udupi", 1_40_00_000, 11_50_000, 4),
        IndianProperty("bom_bandra", "🏙️", "Bandra Boutique Apartment", "Mumbai", 3_80_00_000, 28_00_000, 7),
        IndianProperty("hyd_tech", "🏛️", "Commercial Tech Park Floor", "Hyderabad", 7_50_00_000, 65_00_000, 10),
        IndianProperty("goa_resort", "🏖️", "Beachfront Boutique Resort", "Goa", 14_00_00_000, 1_35_00_000, 15),
        IndianProperty("jpr_palace", "🏰", "Heritage Royal Palace Hotel", "Jaipur", 32_00_00_000, 3_40_00_000, 24)
    )

    private fun isOwned(save: SharedPreferences, id: String): Boolean =
        save.getBoolean("kt_re_own_$id", false)

    private fun getVal(save: SharedPreferences, p: IndianProperty): Long {
        val v = save.getLong("kt_re_val_${p.id}", -1L)
        return if (v > 0L) v else p.basePriceInr.toLong()
    }

    private fun getCondition(save: SharedPreferences, id: String): Int =
        save.getInt("kt_re_cond_$id", 85).coerceIn(10, 100)

    private fun isRenovated(save: SharedPreferences, id: String): Boolean =
        save.getBoolean("kt_re_reno_$id", false)

    private fun getAnnualRentFor(save: SharedPreferences, p: IndianProperty): Long {
        val condFactor = 0.65 + (getCondition(save, p.id) / 100.0) * 0.45
        val renoFactor = if (isRenovated(save, p.id)) 1.35 else 1.0
        return (p.baseAnnualRentInr * condFactor * renoFactor).roundToLong()
    }

    fun getOwnedCount(save: SharedPreferences): Int =
        PROPERTIES.count { isOwned(save, it.id) }

    fun getTotalRealEstateValueInr(save: SharedPreferences): Long =
        PROPERTIES.filter { isOwned(save, it.id) }.sumOf { getVal(save, it) }

    fun getTotalAnnualRentInr(save: SharedPreferences): Long =
        PROPERTIES.filter { isOwned(save, it.id) }.sumOf { getAnnualRentFor(save, it) }

    fun getSummary(save: SharedPreferences): String {
        val count = getOwnedCount(save)
        return if (count == 0) {
            "Buy, Renovate & Rent Indian Flats, Resorts & Palace Hotels (0ms)"
        } else {
            "$count Property(s) • Value: ${DesiLifeProfile.formatInr(getTotalRealEstateValueInr(save))} • Rent: ${DesiLifeProfile.formatInr(getTotalAnnualRentInr(save))}/yr"
        }
    }

    fun openLandlordHub(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        if (engine.age < 18) {
            DesiTheme.showInfoSheet(activity, "🏠 Real Estate Landlord Empire", "Property registration & leasing unlocks at age 18!")
            return
        }

        val save = engine.save
        var manageMode = "BUY_RENO" // Cycles: BUY_RENO -> SELL

        DesiTheme.showLiveActionHub(
            activity = activity,
            title = "🏠 REAL ESTATE LANDLORD EMPIRE",
            subtitleProvider = {
                "Properties: ${getOwnedCount(save)}/${PROPERTIES.size} • Passive Annual Rent: ${DesiLifeProfile.formatInr(getTotalAnnualRentInr(save))}/yr"
            },
            statsProvider = {
                listOf(
                    DesiLiveStatPill("💰 Cash", DesiLifeProfile.formatInr(engine.money.toLong()), DesiTheme.GOLD),
                    DesiLiveStatPill("🏠 Portfolio", DesiLifeProfile.formatInr(getTotalRealEstateValueInr(save)), DesiTheme.STAT_SMARTS),
                    DesiLiveStatPill("💵 Rent/yr", DesiLifeProfile.formatInr(getTotalAnnualRentInr(save)), DesiTheme.STAT_HAPPY)
                )
            },
            actionsProvider = {
                val list = mutableListOf<DesiLiveHubAction>()

                val modeLabel = if (manageMode == "BUY_RENO") {
                    "Mode: 🏗️ BUY & RENOVATE Properties (Tap to switch to Sell)"
                } else {
                    "Mode: 💵 SELL Properties for Capital Gains (Tap to switch)"
                }
                list.add(
                    DesiLiveHubAction("⚡", modeLabel, "Toggle between growing your portfolio & cashing out profits") {
                        manageMode = if (manageMode == "BUY_RENO") "SELL" else "BUY_RENO"
                        "Switched mode to ${if (manageMode == "BUY_RENO") "Buy & Renovate" else "Sell & Book Gains"}!"
                    }
                )

                PROPERTIES.forEach { prop ->
                    val owned = isOwned(save, prop.id)
                    val curVal = getVal(save, prop)
                    val cond = getCondition(save, prop.id)
                    val reno = isRenovated(save, prop.id)
                    val annualRent = getAnnualRentFor(save, prop)

                    if (!owned) {
                        list.add(
                            DesiLiveHubAction(
                                prop.emoji,
                                "${prop.name} (${prop.city}) — ${DesiLifeProfile.formatInr(prop.basePriceInr.toLong())}",
                                "Est. Rent: ${DesiLifeProfile.formatInr(prop.baseAnnualRentInr.toLong())}/yr • Appreciates yearly"
                            ) {
                                if (engine.money < prop.basePriceInr) {
                                    DesiSoundFX.alert()
                                    "⚠️ Requires ${DesiLifeProfile.formatInr(prop.basePriceInr.toLong())} cash to register."
                                } else {
                                    save.edit()
                                        .putBoolean("kt_re_own_${prop.id}", true)
                                        .putLong("kt_re_val_${prop.id}", prop.basePriceInr.toLong())
                                        .putInt("kt_re_cond_${prop.id}", 88)
                                        .putBoolean("kt_re_reno_${prop.id}", false)
                                        .apply()
                                    engine.applyDelta(
                                        cashDelta = -prop.basePriceInr,
                                        fameDelta = prop.fameBonus,
                                        happinessDelta = 10,
                                        logText = "${prop.emoji} Registered ${prop.name} in ${prop.city} for ${DesiLifeProfile.formatInr(prop.basePriceInr.toLong())}!",
                                        celebrate = "PROPERTY REGISTERED!"
                                    )
                                    onShellSync()
                                    "🎉 Keys handed over! ${prop.name} is now generating rental income!"
                                }
                            }
                        )
                    } else if (manageMode == "SELL") {
                        list.add(
                            DesiLiveHubAction(
                                "💵",
                                "SELL ${prop.emoji} ${prop.name} — ${DesiLifeProfile.formatInr(curVal)}",
                                "Condition: $cond% • Instant capital-gains settlement"
                            ) {
                                val payout = curVal.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
                                val profit = curVal - prop.basePriceInr.toLong()
                                save.edit()
                                    .putBoolean("kt_re_own_${prop.id}", false)
                                    .remove("kt_re_val_${prop.id}")
                                    .apply()
                                engine.applyDelta(
                                    cashDelta = payout,
                                    happinessDelta = if (profit > 0) 6 else 0,
                                    logText = "💵 Sold ${prop.name} (${prop.city}) for ${DesiLifeProfile.formatInr(curVal)}!",
                                    celebrate = if (profit >= 25_00_000L) "REAL ESTATE EXIT!" else null
                                )
                                onShellSync()
                                "💵 Sold ${prop.name} for ${DesiLifeProfile.formatInr(curVal)}!"
                            }
                        )
                    } else {
                        val renoCost = (prop.basePriceInr * 0.14).toInt().coerceAtLeast(3_00_000)
                        val statusTitle = "${prop.emoji} ${prop.name} ${if (reno) "✨ LUXURY" else "(OWNED)"}"
                        val statusSub = if (!reno) {
                            "Val: ${DesiLifeProfile.formatInr(curVal)} • Rent: ${DesiLifeProfile.formatInr(annualRent)}/yr • Tap to Renovate (${DesiLifeProfile.formatInr(renoCost.toLong())} → +35% Rent!)"
                        } else {
                            "Val: ${DesiLifeProfile.formatInr(curVal)} • Rent: ${DesiLifeProfile.formatInr(annualRent)}/yr • Cond: $cond% • Tap to Maintain (₹50K)"
                        }
                        list.add(
                            DesiLiveHubAction(if (reno) "✨" else "🛠️", statusTitle, statusSub) {
                                if (!reno) {
                                    if (engine.money < renoCost) {
                                        DesiSoundFX.alert()
                                        "⚠️ Luxury renovation costs ${DesiLifeProfile.formatInr(renoCost.toLong())}."
                                    } else {
                                        val boostedVal = (curVal * 1.28).roundToLong()
                                        save.edit()
                                            .putBoolean("kt_re_reno_${prop.id}", true)
                                            .putInt("kt_re_cond_${prop.id}", 100)
                                            .putLong("kt_re_val_${prop.id}", boostedVal)
                                            .apply()
                                        engine.applyDelta(
                                            cashDelta = -renoCost,
                                            fameDelta = 3,
                                            happinessDelta = 8,
                                            logText = "🛠️ Renovated ${prop.name} into a Luxury Residence! Value jumped to ${DesiLifeProfile.formatInr(boostedVal)} & Rent +35%!",
                                            celebrate = "LUXURY RENOVATION!"
                                        )
                                        onShellSync()
                                        "✨ Renovated ${prop.name}! Market Value +28% & Rent +35%!"
                                    }
                                } else {
                                    if (engine.money < 50_000) {
                                        DesiSoundFX.alert()
                                        "⚠️ Annual upkeep costs ₹50,000."
                                    } else {
                                        save.edit().putInt("kt_re_cond_${prop.id}", 100).apply()
                                        engine.applyDelta(cashDelta = -50_000, logText = "🧹 Restored ${prop.name} to 100% showroom condition.")
                                        onShellSync()
                                        "✅ ${prop.name} restored to 100% condition!"
                                    }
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
        var totalRent = 0L
        var count = 0

        for (p in PROPERTIES) {
            if (!isOwned(save, p.id)) continue
            count++
            val oldVal = getVal(save, p)
            val growthPct = Random.nextInt(5, 15)
            val newVal = (oldVal * (100.0 + growthPct) / 100.0).roundToLong()
            val newCond = (getCondition(save, p.id) - Random.nextInt(2, 6)).coerceAtLeast(35)
            save.edit()
                .putLong("kt_re_val_${p.id}", newVal)
                .putInt("kt_re_cond_${p.id}", newCond)
                .apply()
            totalRent += getAnnualRentFor(save, p)
        }

        if (count > 0 && totalRent > 0L) {
            // 15% chance of tenant excitement (celebrity tenant bonus or minor plumbing repair)
            val roll = Random.nextInt(100)
            if (roll < 10) {
                val bonus = (totalRent * 0.25).roundToLong()
                totalRent += bonus
                engine.addLifeEvent("🌟 A Bollywood star leased your property! Extra bonus rent: +${DesiLifeProfile.formatInr(bonus)}.")
            }
            val safe = totalRent.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
            engine.money = (engine.money.toLong() + safe).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
            engine.addLifeEvent("🏠 Collected ${DesiLifeProfile.formatInr(safe.toLong())} in annual rental income across $count property(s)!")
        }
    }
}
