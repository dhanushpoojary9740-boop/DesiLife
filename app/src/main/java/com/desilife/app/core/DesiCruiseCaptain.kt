package com.desilife.app.core

import android.app.Activity
import android.app.Dialog
import android.content.SharedPreferences
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Window
import android.widget.LinearLayout
import android.widget.TextView
import com.desilife.app.engine.DesiLifeProfile
import com.desilife.app.ui.DesiDialogChoice
import com.desilife.app.ui.DesiLiveHubAction
import com.desilife.app.ui.DesiLiveStatPill
import com.desilife.app.ui.DesiPremiumFx
import com.desilife.app.ui.DesiSoundFX
import com.desilife.app.ui.DesiTheme
import com.desilife.app.ui.LiveAnimations
import com.desilife.app.ui.TimingMeterView
import kotlin.math.abs

object DesiCruiseCaptain {

    private data class VesselTier(
        val id: String,
        val emoji: String,
        val name: String,
        val priceInr: Int,
        val annualCharterInr: Int,
        val voyageProfitInr: Int,
        val speed: Float
    )

    private val VESSELS = listOf(
        VesselTier("konkan_yacht", "⛵", "Konkan Pearl Luxury Yacht", 45_00_000, 14_00_000, 2_20_000, 0.023f),
        VesselTier("arabian_cruiser", "🛥️", "Arabian Star Coastal Cruiser", 1_60_00_000, 52_00_000, 6_80_000, 0.026f),
        VesselTier("lakshadweep_liner", "🛳️", "Lakshadweep Coral Boutique Liner", 5_50_00_000, 1_85_00_000, 19_50_000, 0.030f),
        VesselTier("bharat_sovereign", "🚢", "Imperial Bharat Ocean Sovereign", 16_00_00_000, 5_60_00_000, 48_00_000, 0.034f)
    )

    private val ROUTES = listOf(
        "Mumbai Gateway → Goa Sunset Voyage",
        "Kochi Harbour → Lakshadweep Coral Atoll",
        "Mangaluru Coast → Maldives VIP Charter",
        "Chennai → Andaman Emerald Expedition"
    )

    fun hasVessel(save: SharedPreferences): Boolean =
        !(save.getString("kt_sea_vessel_id", "") ?: "").isEmpty()

    private fun getActiveVessel(save: SharedPreferences): VesselTier? {
        val id = save.getString("kt_sea_vessel_id", "") ?: ""
        return VESSELS.firstOrNull { it.id == id }
    }

    fun getVesselName(save: SharedPreferences): String =
        getActiveVessel(save)?.name ?: ""

    fun getVoyagesCount(save: SharedPreferences): Int =
        save.getInt("kt_sea_voyages", 0).coerceAtLeast(0)

    fun getHullCondition(save: SharedPreferences): Int =
        save.getInt("kt_sea_hull", 95).coerceIn(10, 100)

    fun getVesselValuationInr(save: SharedPreferences): Long {
        val v = getActiveVessel(save) ?: return 0L
        return (v.priceInr.toLong() * (0.65 + getHullCondition(save) / 200.0)).toLong()
    }

    fun getSummary(save: SharedPreferences): String {
        val v = getActiveVessel(save)
        return if (v == null) "Captain Luxury Yachts & Liners across Mumbai, Goa, Lakshadweep & Andamans!"
        else "${v.emoji} ${v.name} • ⚓ ${getVoyagesCount(save)} Voyage(s) • Hull ${getHullCondition(save)}%"
    }

    fun openCruiseCaptainHub(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        if (!DesiWorldSync.guardFreeCitizen(activity, engine, "Luxury Cruise & Yacht Captaincy")) return
        if (engine.age < 18) {
            DesiTheme.showInfoSheet(activity, "🚢 Cruise & Yacht Captaincy", "Maritime command & yacht ownership unlock at age 18!")
            return
        }

        val save = engine.save
        if (!hasVessel(save)) {
            val choices = VESSELS.map { v ->
                DesiDialogChoice(
                    v.emoji,
                    "Buy ${v.name} — ${DesiLifeProfile.formatInr(v.priceInr.toLong())}",
                    "Charter Profit: ${DesiLifeProfile.formatInr(v.annualCharterInr.toLong())}/yr • Voyage Payout: ${DesiLifeProfile.formatInr(v.voyageProfitInr.toLong())}"
                ) {
                    if (engine.money < v.priceInr) {
                        DesiSoundFX.alert()
                        DesiTheme.showInfoSheet(activity, "Maritime Shipyard", "Purchasing ${v.name} requires ${DesiLifeProfile.formatInr(v.priceInr.toLong())} cash.")
                    } else {
                        save.edit()
                            .putString("kt_sea_vessel_id", v.id)
                            .putInt("kt_sea_hull", 100)
                            .apply()
                        DesiWorldSync.pushBreakingHeadline(
                            save,
                            "🚢 MARITIME LUXURY: CAPTAIN ${engine.playerName.uppercase()} LAUNCHES '${v.name.uppercase()}'!"
                        )
                        engine.applyDelta(
                            cashDelta = -v.priceInr,
                            fameDelta = 10,
                            looksDelta = 4,
                            happinessDelta = 15,
                            logText = "${v.emoji} Commissioned ${v.name} (${DesiLifeProfile.formatInr(v.priceInr.toLong())}) and took the Captain's helm!",
                            celebrate = "CAPTAIN ON DECK!"
                        )
                        onShellSync()
                        openCruiseCaptainHub(activity, engine, onShellSync)
                    }
                }
            }
            DesiTheme.showChoiceSheet(
                activity,
                "🚢 INDIAN LUXURY CRUISE & YACHT SHIPYARD",
                "Acquire your own luxury yacht or ocean liner and command VIP voyages across the Indian Ocean!",
                choices
            )
            return
        }

        val vessel = getActiveVessel(save)!!
        DesiTheme.showLiveActionHub(
            activity = activity,
            title = "🚢 CAPTAIN: ${vessel.name.uppercase()}",
            subtitleProvider = {
                "Voyages Completed: ${getVoyagesCount(save)} • Hull Integrity: ${getHullCondition(save)}% • Sailings yr: ${save.getInt("kt_sea_sail_yr", 0)}/2"
            },
            statsProvider = {
                listOf(
                    DesiLiveStatPill("⚓ Voyages", "${getVoyagesCount(save)}", DesiTheme.GOLD),
                    DesiLiveStatPill("🛡️ Hull", "${getHullCondition(save)}%", if (getHullCondition(save) >= 60) DesiTheme.STAT_HAPPY else DesiTheme.STAT_HEALTH),
                    DesiLiveStatPill("💰 Charter/yr", DesiLifeProfile.formatInr(vessel.annualCharterInr.toLong()), DesiTheme.STAT_SMARTS)
                )
            },
            actionsProvider = {
                val sailYr = save.getInt("kt_sea_sail_yr", 0)
                val hull = getHullCondition(save)
                val list = mutableListOf<DesiLiveHubAction>()

                list.add(
                    DesiLiveHubAction(
                        "🧭",
                        "COMMAND 60FPS VIP CRUISE VOYAGE!",
                        if (sailYr >= 2) "⏳ Vessel docked for port turnaround (2/2 voyages this year)"
                        else "Navigate Monsoon Squalls • Earn ${DesiLifeProfile.formatInr(vessel.voyageProfitInr.toLong())} + Fame!"
                    ) {
                        when {
                            sailYr >= 2 -> {
                                DesiSoundFX.alert()
                                "⏳ Already completed 2 flagship voyages this year. Age up!"
                            }
                            hull < 35 -> {
                                DesiSoundFX.alert()
                                "⚠️ Hull Integrity is ${hull}%! Dry-dock and repair at Kochi Shipyard first."
                            }
                            else -> {
                                launchCycloneHelmMiniGame(activity, engine, vessel, onShellSync)
                                "⚓ Weighing anchor from port..."
                            }
                        }
                    }
                )

                list.add(
                    DesiLiveHubAction("🥂", "Host Celebrity Sunset Yacht Gala (₹1,50,000)", "Once/yr • Fame +9%, Looks +3%, Partner Bond +12%!") {
                        when {
                            save.getBoolean("kt_sea_party_yr", false) -> {
                                DesiSoundFX.alert()
                                "⏳ Already hosted this year's Celebrity Yacht Gala!"
                            }
                            engine.money < 1_50_000 -> {
                                DesiSoundFX.alert()
                                "⚠️ Gourmet catering & fireworks on deck cost ₹1,50,000 cash."
                            }
                            else -> {
                                val ed = save.edit().putBoolean("kt_sea_party_yr", true)
                                if ((save.getString("kt_partner_name", "") ?: "").isNotEmpty()) {
                                    ed.putInt("kt_partner_bond", (save.getInt("kt_partner_bond", 70) + 12).coerceAtMost(100))
                                }
                                ed.apply()
                                engine.applyDelta(
                                    cashDelta = -1_50_000,
                                    fameDelta = 9,
                                    looksDelta = 3,
                                    happinessDelta = 12,
                                    stressDelta = -10,
                                    logText = "🥂 Hosted an exclusive sunset yacht gala aboard ${vessel.name}!"
                                )
                                onShellSync()
                                "🥂 Paparazzi boats circled the harbour! Fame +9%, Stress -10%."
                            }
                        }
                    }
                )

                list.add(
                    DesiLiveHubAction("🔧", "Kochi Shipyard Dry-Dock Overhaul (₹2,00,000)", "Restores Hull Integrity to 100% & boosts vessel valuation") {
                        when {
                            hull >= 100 -> "✅ ${vessel.name} is already at 100% pristine hull condition!"
                            engine.money < 2_00_000 -> {
                                DesiSoundFX.alert()
                                "⚠️ Dry-dock marine engineering costs ₹2,00,000 cash."
                            }
                            else -> {
                                save.edit().putInt("kt_sea_hull", 100).apply()
                                engine.applyDelta(cashDelta = -2_00_000, logText = "🔧 Completed full dry-dock overhaul on ${vessel.name} (Hull: 100%).")
                                onShellSync()
                                "⚓ Hull restored to 100% seaworthy perfection!"
                            }
                        }
                    }
                )

                // Upgrade to next larger vessel
                val curIdx = VESSELS.indexOfFirst { it.id == vessel.id }
                if (curIdx in 0 until VESSELS.lastIndex) {
                    val nextV = VESSELS[curIdx + 1]
                    val tradeIn = (getVesselValuationInr(save) * 0.75).toLong()
                    val upgradeNet = (nextV.priceInr.toLong() - tradeIn).coerceAtLeast(10_00_000L).toInt()
                    list.add(
                        DesiLiveHubAction(
                            nextV.emoji,
                            "Trade-In & Upgrade → ${nextV.name} (${DesiLifeProfile.formatInr(upgradeNet.toLong())})",
                            "Charter jumps to ${DesiLifeProfile.formatInr(nextV.annualCharterInr.toLong())}/yr!"
                        ) {
                            if (engine.money < upgradeNet) {
                                DesiSoundFX.alert()
                                "⚠️ Net trade-in upgrade requires ${DesiLifeProfile.formatInr(upgradeNet.toLong())} cash."
                            } else {
                                save.edit()
                                    .putString("kt_sea_vessel_id", nextV.id)
                                    .putInt("kt_sea_hull", 100)
                                    .apply()
                                engine.applyDelta(
                                    cashDelta = -upgradeNet,
                                    fameDelta = 10,
                                    happinessDelta = 14,
                                    logText = "🚢 Upgraded fleet flagship to ${nextV.name}!",
                                    celebrate = "NEW FLAGSHIP!"
                                )
                                onShellSync()
                                "🚢 Command transferred to ${nextV.name}!"
                            }
                        }
                    )
                }

                list
            },
            onClose = { onShellSync() }
        )
    }

    private fun launchCycloneHelmMiniGame(
        activity: Activity,
        engine: DesiEngine,
        vessel: VesselTier,
        onShellSync: () -> Unit
    ) {
        val save = engine.save
        val dialog = Dialog(activity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val meter = TimingMeterView(activity, vessel.speed)
        var locked = false
        lateinit var msgView: TextView
        lateinit var btn: TextView
        val route = ROUTES.random()

        val card = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            background = DesiTheme.rounded(DesiTheme.BG_SURFACE, 24, activity, strokeColor = DesiTheme.GOLD, strokeDp = 2)
            setPadding(DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 18), DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 18))

            addView(DesiTheme.pill(activity, "🧭 CAPTAIN'S BRIDGE — MONSOON SQUALL", DesiTheme.BG_CARD_ALT, DesiTheme.GOLD, strokeColor = DesiTheme.BORDER_GOLD))
            addView(DesiTheme.label(activity, route.uppercase(), 14.5f, DesiTheme.TEXT_PRIMARY, bold = true).apply {
                setPadding(0, DesiTheme.dp(activity, 10), 0, DesiTheme.dp(activity, 4))
            })
            msgView = DesiTheme.label(activity, "Lock the compass rudder inside the GOLD or GREEN channel to clear the squall!", 12.5f, DesiTheme.TEXT_SECONDARY).apply {
                setPadding(0, 0, 0, DesiTheme.dp(activity, 14))
            }
            addView(msgView)

            addView(meter, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                DesiTheme.dp(activity, 46)
            ).apply { setMargins(0, 0, 0, DesiTheme.dp(activity, 16)) })

            btn = DesiTheme.primaryButton(activity, "⚓  STEER THROUGH CHANNEL!") {
                LiveAnimations.hapticTick(this)
                if (locked) {
                    dialog.dismiss()
                    onShellSync()
                    return@primaryButton
                }
                locked = true
                save.edit().putInt("kt_sea_sail_yr", save.getInt("kt_sea_sail_yr", 0) + 1).apply()
                val dist = abs(meter.stop() - 0.5f)
                if (dist <= 0.22f) {
                    val smooth = dist <= 0.075f
                    val profit = if (smooth) (vessel.voyageProfitInr * 1.3).toInt() else vessel.voyageProfitInr
                    val vCount = getVoyagesCount(save) + 1
                    save.edit()
                        .putInt("kt_sea_voyages", vCount)
                        .putInt("kt_sea_hull", (getHullCondition(save) - 4).coerceAtLeast(20))
                        .apply()
                    DesiSoundFX.celebrate()
                    engine.applyDelta(
                        cashDelta = profit,
                        fameDelta = if (smooth) 8 else 4,
                        happinessDelta = 11,
                        logText = "🚢 Captained ${vessel.name} on $route (+${DesiLifeProfile.formatInr(profit.toLong())}, Voyage #$vCount)!",
                        celebrate = "SMOOTH SAILING!"
                    )
                    msgView.text = "⚓ SAFE HARBOUR! VIP passengers tipped generously: +${DesiLifeProfile.formatInr(profit.toLong())}!"
                    msgView.setTextColor(DesiTheme.GOLD)
                } else {
                    DesiSoundFX.alert()
                    val nh = (getHullCondition(save) - 18).coerceAtLeast(15)
                    save.edit().putInt("kt_sea_hull", nh).apply()
                    engine.applyDelta(stressDelta = 10, logText = "🌊 Rough waves battered ${vessel.name} on $route (Hull dropped to $nh%).")
                    msgView.text = "🌊 Heavy waves scraped the hull! Hull Integrity: $nh%."
                    msgView.setTextColor(DesiTheme.STAT_HEALTH)
                }
                btn.text = "DROP ANCHOR"
            }
            addView(btn, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
        }

        val wrap = LinearLayout(activity).apply {
            setPadding(DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 14))
            addView(card, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
        }
        dialog.setContentView(wrap)
        dialog.window?.setLayout((activity.resources.displayMetrics.widthPixels * 0.95f).toInt(), LinearLayout.LayoutParams.WRAP_CONTENT)
        dialog.setOnDismissListener { DesiPremiumFx.popModalBlur() }
        DesiPremiumFx.pushModalBlur()
        dialog.show()
        LiveAnimations.popIn(card)
        meter.start()
    }

    fun onAnnualUpdate(engine: DesiEngine) {
        val save = engine.save
        save.edit()
            .putInt("kt_sea_sail_yr", 0)
            .putBoolean("kt_sea_party_yr", false)
            .apply()

        val v = getActiveVessel(save) ?: return
        if (DesiWorldSync.isJailed(save)) return
        val charter = (v.annualCharterInr * (0.65 + getHullCondition(save) / 250.0)).toInt()
        engine.money = (engine.money.toLong() + charter).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
        engine.addLifeEvent("🚢 ${v.name} luxury Arabian Sea charter revenue: +${DesiLifeProfile.formatInr(charter.toLong())}!")
    }
}
