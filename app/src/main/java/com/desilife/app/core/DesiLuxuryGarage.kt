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

object DesiLuxuryGarage {

    private data class LuxuryAsset(
        val id: String,
        val emoji: String,
        val name: String,
        val category: String, // "Garage", "Estate", "SkySea"
        val priceInr: Int,
        val annualDriftPct: Int, // Positive for estates, negative for vehicles
        val annualUpkeepInr: Int,
        val looksBonus: Int,
        val fameBonus: Int,
        val partyTitle: String
    )

    private val CATALOG = listOf(
        // Bikes & Cars
        LuxuryAsset("re_classic", "🏍️", "Royal Enfield Classic 350", "Garage", 2_25_000, -5, 8_000, 3, 1, "Coastal Highway Bullet Ride"),
        LuxuryAsset("thar_roxx", "🚙", "Mahindra Thar ROXX 4x4", "Garage", 22_00_000, -6, 35_000, 5, 2, "Western Ghats Off-Road Drive"),
        LuxuryAsset("fortuner", "🚘", "Toyota Fortuner Legender", "Garage", 52_00_000, -5, 65_000, 6, 4, "VIP Convoy Night Cruise"),
        LuxuryAsset("porsche_911", "🏎️", "Porsche 911 Carrera", "Garage", 2_10_00_000, -7, 2_40_000, 10, 8, "Midnight Marine Drive Sprint"),
        LuxuryAsset("lambo", "🔥", "Lamborghini Huracán EVO", "Garage", 4_10_00_000, -6, 4_50_000, 14, 14, "Supercar Meet & Viral Reels"),
        LuxuryAsset("rolls_royce", "👑", "Rolls-Royce Phantom VIII", "Garage", 10_50_00_000, -4, 8_00_000, 16, 20, "Red-Carpet Starlight Arrival"),

        // Iconic Indian Estates & Mansions
        LuxuryAsset("coorg_estate", "☕", "Coorg Heritage Coffee Estate", "Estate", 1_80_00_000, 10, 1_20_000, 4, 5, "Host Misty Estate Retreat"),
        LuxuryAsset("goa_villa", "🏖️", "Goa Private Beachfront Villa", "Estate", 4_50_00_000, 12, 2_50_000, 8, 10, "Throw Sunset Pool Villa Party"),
        LuxuryAsset("mumbai_penthouse", "🏙️", "Sea-Facing Mumbai Penthouse", "Estate", 14_00_00_000, 14, 6_00_000, 12, 16, "Host Bollywood Rooftop Gala"),
        LuxuryAsset("udaipur_haveli", "🏰", "Udaipur Royal Lake Haveli", "Estate", 28_00_00_000, 15, 10_00_000, 14, 22, "Host Royal Heritage Banquet"),

        // Sky & Sea Ultra-Luxury
        LuxuryAsset("goa_yacht", "🛥️", "Arabian Sea Luxury Yacht", "SkySea", 18_00_00_000, -5, 12_00_000, 15, 20, "Throw Celebrity Yacht Party"),
        LuxuryAsset("private_jet", "🛩️", "Private Gulfstream Jet", "SkySea", 55_00_00_000, -4, 25_00_000, 18, 30, "Fly Friends to Dubai for Dinner")
    )

    fun isOwned(save: SharedPreferences, id: String): Boolean =
        save.getBoolean("kt_lux_own_$id", false)

    private fun getCurrentValue(save: SharedPreferences, asset: LuxuryAsset): Long {
        val stored = save.getLong("kt_lux_val_${asset.id}", -1L)
        return if (stored > 0L) stored else asset.priceInr.toLong()
    }

    fun getOwnedCount(save: SharedPreferences): Int =
        CATALOG.count { isOwned(save, it.id) }

    fun getTotalLuxuryValueInr(save: SharedPreferences): Long =
        CATALOG.filter { isOwned(save, it.id) }.sumOf { getCurrentValue(save, it) }

    fun getSummary(save: SharedPreferences): String {
        val count = getOwnedCount(save)
        val total = getTotalLuxuryValueInr(save)
        return if (count == 0) {
            "Supercars, Royal Enfield, Goa Villas, Yachts & Private Jets"
        } else {
            "$count Luxury Asset(s) Owned • Live Value: ${DesiLifeProfile.formatInr(total)}"
        }
    }

    fun openShowroomHub(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        if (engine.age < 18) {
            DesiTheme.showInfoSheet(activity, "🏎️ Royal Garage & Luxury", "Luxury showrooms & estates unlock at age 18!")
            return
        }

        val save = engine.save
        var filter = "ALL"

        DesiTheme.showLiveActionHub(
            activity = activity,
            title = "🏎️ ROYAL GARAGE, MANSIONS & JETS",
            subtitleProvider = {
                "Owned: ${getOwnedCount(save)}/${CATALOG.size} • Tap owned items to flex, host parties or sell!"
            },
            statsProvider = {
                listOf(
                    DesiLiveStatPill("💰 Cash", DesiLifeProfile.formatInr(engine.money.toLong()), DesiTheme.GOLD),
                    DesiLiveStatPill("👑 Collection", DesiLifeProfile.formatInr(getTotalLuxuryValueInr(save)), DesiTheme.STAT_HAPPY),
                    DesiLiveStatPill("🌟 Fame", "${engine.getFame()}%", DesiTheme.STAT_LOOKS)
                )
            },
            actionsProvider = {
                val list = mutableListOf<DesiLiveHubAction>()

                // Quick category filter switcher inside the live hub
                val nextFilter = when (filter) {
                    "ALL" -> "Garage"
                    "Garage" -> "Estate"
                    "Estate" -> "SkySea"
                    else -> "ALL"
                }
                val filterLabel = when (filter) {
                    "Garage" -> "Filter: 🏎️ Bikes & Supercars (Tap to cycle)"
                    "Estate" -> "Filter: 🏰 Mansions & Estates (Tap to cycle)"
                    "SkySea" -> "Filter: 🛩️ Yachts & Jets (Tap to cycle)"
                    else -> "Filter: ✨ Showing All Luxury Assets (Tap to cycle)"
                }
                list.add(
                    DesiLiveHubAction("🔎", filterLabel, "Switch between Garage, Estates & Sky/Sea") {
                        filter = nextFilter
                        "Showing: $filter"
                    }
                )

                val visible = if (filter == "ALL") CATALOG else CATALOG.filter { it.category == filter }

                visible.forEach { asset ->
                    val owned = isOwned(save, asset.id)
                    val curVal = getCurrentValue(save, asset)
                    if (!owned) {
                        val trend = if (asset.annualDriftPct > 0) "Appreciates +${asset.annualDriftPct}%/yr" else "Status +${asset.fameBonus} Fame"
                        list.add(
                            DesiLiveHubAction(
                                asset.emoji,
                                "${asset.name} — ${DesiLifeProfile.formatInr(asset.priceInr.toLong())}",
                                "$trend • Looks +${asset.looksBonus}"
                            ) {
                                if (engine.money < asset.priceInr) {
                                    DesiSoundFX.alert()
                                    "⚠️ Need ${DesiLifeProfile.formatInr(asset.priceInr.toLong())} cash to buy ${asset.name}."
                                } else {
                                    save.edit()
                                        .putBoolean("kt_lux_own_${asset.id}", true)
                                        .putLong("kt_lux_val_${asset.id}", asset.priceInr.toLong())
                                        .apply()
                                    val hasDl = DesiDrivingAcademy.hasLicense(save)
                                    val bonusFame = if (asset.category == "Garage" && hasDl) 2 else 0
                                    if (asset.category == "Estate" && (save.getString("kt_partner_name", "") ?: "").isNotEmpty()) {
                                        val pb = (save.getInt("kt_partner_bond", 70) + 10).coerceAtMost(100)
                                        save.edit().putInt("kt_partner_bond", pb).apply()
                                    }
                                    if (asset.priceInr >= 4_00_00_000) {
                                        DesiWorldSync.pushBreakingHeadline(save, "👑 LUXURY WATCH: ${engine.playerName.uppercase()} ACQUIRES ${asset.name.uppercase()}!")
                                    }
                                    engine.applyDelta(
                                        cashDelta = -asset.priceInr,
                                        looksDelta = asset.looksBonus,
                                        fameDelta = asset.fameBonus + bonusFame,
                                        happinessDelta = 14,
                                        logText = "${asset.emoji} Bought ${asset.name} for ${DesiLifeProfile.formatInr(asset.priceInr.toLong())}!",
                                        celebrate = "${asset.name.uppercase()}!"
                                    )
                                    onShellSync()
                                    if (asset.category == "Garage" && !hasDl) {
                                        "🎉 Bought ${asset.name}! Tip: Pass the RTO Driving Test in Highway Racing to cruise legally!"
                                    } else {
                                        "🎉 Keys handed over! ${asset.name} added to your Royal Collection!"
                                    }
                                }
                            }
                        )
                    } else {
                        val flexUsed = save.getBoolean("kt_lux_flex_${asset.id}", false)
                        list.add(
                            DesiLiveHubAction(
                                "✅",
                                "${asset.emoji} ${asset.name} (OWNED)",
                                "Value: ${DesiLifeProfile.formatInr(curVal)} • Tap to ${if (flexUsed) "Sell at live market value" else asset.partyTitle}"
                            ) {
                                if (!flexUsed) {
                                    save.edit().putBoolean("kt_lux_flex_${asset.id}", true).apply()
                                    engine.applyDelta(
                                        happinessDelta = 12,
                                        fameDelta = maxOf(3, asset.fameBonus / 2),
                                        stressDelta = -12,
                                        looksDelta = 2,
                                        logText = "${asset.emoji} ${asset.partyTitle} with your ${asset.name}! Fans went wild online!",
                                        celebrate = asset.partyTitle
                                    )
                                    onShellSync()
                                    "🔥 ${asset.partyTitle}! Happiness +12, Stress -12, Fame boosted!"
                                } else {
                                    val saleInt = curVal.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
                                    save.edit()
                                        .putBoolean("kt_lux_own_${asset.id}", false)
                                        .remove("kt_lux_val_${asset.id}")
                                        .apply()
                                    engine.applyDelta(
                                        cashDelta = saleInt,
                                        logText = "💵 Sold ${asset.name} for ${DesiLifeProfile.formatInr(saleInt.toLong())}."
                                    )
                                    onShellSync()
                                    "💵 Sold ${asset.name} for ${DesiLifeProfile.formatInr(saleInt.toLong())}!"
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
        var totalUpkeep = 0L
        var estateGainCount = 0

        for (asset in CATALOG) {
            save.edit().putBoolean("kt_lux_flex_${asset.id}", false).apply()
            if (!isOwned(save, asset.id)) continue

            val curVal = getCurrentValue(save, asset)
            val drift = asset.annualDriftPct + Random.nextInt(-3, 5)
            val newVal = (curVal * (100.0 + drift) / 100.0).roundToLong().coerceAtLeast((asset.priceInr * 0.35).toLong())
            save.edit().putLong("kt_lux_val_${asset.id}", newVal).apply()
            if (asset.category == "Estate" && newVal > curVal) estateGainCount++
            totalUpkeep += asset.annualUpkeepInr
        }

        if (totalUpkeep > 0L) {
            val paid = minOf(engine.money.toLong(), totalUpkeep).toInt()
            if (paid > 0) engine.money -= paid
        }
        if (estateGainCount > 0) {
            engine.addLifeEvent("🏰 Your luxury Indian estate portfolio appreciated to ${DesiLifeProfile.formatInr(getTotalLuxuryValueInr(save))}!")
        }
    }
}
