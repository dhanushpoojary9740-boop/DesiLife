package com.desilife.app.core

import android.app.Activity
import android.app.Dialog
import android.content.SharedPreferences
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.Window
import android.widget.LinearLayout
import com.desilife.app.engine.DesiLifeProfile
import com.desilife.app.engine.SpecialTalent
import com.desilife.app.ui.DesiLiveHubAction
import com.desilife.app.ui.DesiLiveStatPill
import com.desilife.app.ui.DesiPremiumFx
import com.desilife.app.ui.DesiSoundFX
import com.desilife.app.ui.DesiTheme
import com.desilife.app.ui.LiveAnimations
import com.desilife.app.ui.LiveTerritoryMapView
import kotlin.random.Random

object DesiSyndicateEmpire {

    private val ZONES = listOf(
        Triple("docks", "⚓ Port Docks", 2_50_000),
        Triple("bazaar", "🏮 Old Bazaar", 4_00_000),
        Triple("toll", "🛣️ Highway Toll", 6_50_000),
        Triple("film", "🎥 Film Hub", 10_00_000),
        Triple("tech", "💻 Cyber Ring", 15_00_000),
        Triple("harbour", "🎲 Harbour Deck", 24_00_000)
    )

    fun getRank(save: SharedPreferences): Int =
        save.getInt("mafia_rank", 0).coerceIn(0, 5)

    fun getRankTitle(rank: Int): String = when (rank) {
        1 -> "Street Runner"
        2 -> "Syndicate Enforcer"
        3 -> "Area Captain"
        4 -> "City Underboss"
        5 -> "♛ Supreme Syndicate Don"
        else -> "Civilian"
    }

    fun getHeat(save: SharedPreferences): Int =
        save.getInt("mafia_heat", 0).coerceIn(0, 100)

    fun getControlledZoneCount(save: SharedPreferences): Int =
        ZONES.count { save.getBoolean("kt_syn_zone_${it.first}", false) }

    fun getZoneControlFlags(save: SharedPreferences): List<Boolean> =
        ZONES.map { save.getBoolean("kt_syn_zone_${it.first}", false) }

    fun getSummary(save: SharedPreferences): String {
        val r = getRank(save)
        return if (r == 0) {
            "Fictional Syndicate storyline • 60fps Live City Territory Map!"
        } else {
            "${getRankTitle(r)} • ${getControlledZoneCount(save)}/6 Zones • Heat: ${getHeat(save)}%"
        }
    }

    fun openSyndicateHub(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        if (engine.age < 18) {
            DesiTheme.showInfoSheet(activity, "♛ Underworld Syndicate", "Fictional syndicate storyline unlocks at age 18.")
            return
        }

        val save = engine.save
        DesiTheme.showLiveActionHub(
            activity = activity,
            title = "♛ INDIAN SYNDICATE EMPIRE",
            subtitleProvider = {
                val r = getRank(save)
                "Rank: ${getRankTitle(r)} • Zones Held: ${getControlledZoneCount(save)}/6 • Ops this yr: ${save.getInt("kt_syn_ops_year", 0)}/3"
            },
            statsProvider = {
                val h = getHeat(save)
                listOf(
                    DesiLiveStatPill("♛ Rank", "Lv ${getRank(save)}/5", DesiTheme.GOLD),
                    DesiLiveStatPill("🗺️ Zones", "${getControlledZoneCount(save)}/6", DesiTheme.STAT_HAPPY),
                    DesiLiveStatPill("🚨 Heat", "$h%", if (h >= 65) DesiTheme.STAT_HEALTH else DesiTheme.SAFFRON)
                )
            },
            actionsProvider = {
                val r = getRank(save)
                val heat = getHeat(save)
                val ops = save.getInt("kt_syn_ops_year", 0)
                val list = mutableListOf<DesiLiveHubAction>()

                list.add(
                    DesiLiveHubAction("🗺️", "OPEN LIVE 60FPS CITY TERRITORY MAP", "View glowing syndicate nodes, supply lines & police heat radar!") {
                        showLiveTerritoryMapDialog(activity, save)
                        "🗺️ Inspecting city syndicate control grid..."
                    }
                )

                if (r == 0) {
                    list.add(
                        DesiLiveHubAction("🕶️", "Join the Coastal Syndicate (Initiation)", "Enter the fictional rise-to-power underworld storyline") {
                            save.edit()
                                .putInt("mafia_rank", 1)
                                .putInt("mafia_heat", 12)
                                .apply()
                            engine.applyDelta(
                                happinessDelta = 6,
                                karmaDelta = -8,
                                logText = "🕶️ Joined the fictional Coastal Syndicate as a Street Runner.",
                                celebrate = "SYNDICATE INITIATE!"
                            )
                            onShellSync()
                            "🕶️ Welcome to the Syndicate! Start expanding city territories."
                        }
                    )
                } else {
                    list.add(
                        DesiLiveHubAction(
                            "💼",
                            "Run Syndicate Hustle & Collection",
                            if (ops >= 3) "Cooldown: 3/3 ops done this year" else "Earn ₹1.5L–₹12L scaled by Rank & Zones (+Heat)"
                        ) {
                            if (ops >= 3) {
                                DesiSoundFX.alert()
                                "⏳ Lay low — 3 syndicate ops already executed this year!"
                            } else {
                                runSyndicateOp(engine, onShellSync)
                            }
                        }
                    )

                    val nextZone = ZONES.firstOrNull { !save.getBoolean("kt_syn_zone_${it.first}", false) }
                    if (nextZone != null) {
                        val (zId, zName, zCost) = nextZone
                        list.add(
                            DesiLiveHubAction(
                                "⚔️",
                                "Capture Territory: $zName (${DesiLifeProfile.formatInr(zCost.toLong())})",
                                "Generates passive annual syndicate tribute & boosts Rank!"
                            ) {
                                if (engine.money < zCost) {
                                    DesiSoundFX.alert()
                                    "⚠️ Turf takeover budget needs ${DesiLifeProfile.formatInr(zCost.toLong())}."
                                } else {
                                    val newZones = getControlledZoneCount(save) + 1
                                    val newRank = maxOf(r, (1 + newZones).coerceAtMost(5))
                                    save.edit()
                                        .putBoolean("kt_syn_zone_$zId", true)
                                        .putInt("mafia_rank", newRank)
                                        .putInt("mafia_heat", (heat + 16).coerceAtMost(100))
                                        .apply()
                                    engine.applyDelta(
                                        cashDelta = -zCost,
                                        fameDelta = 6,
                                        karmaDelta = -10,
                                        happinessDelta = 10,
                                        logText = "⚔️ Syndicate captured $zName! Promoted to ${getRankTitle(newRank)} ($newZones/6 zones).",
                                        celebrate = if (newRank == 5) "♛ SUPREME DON!" else "TURF CAPTURED!"
                                    )
                                    onShellSync()
                                    "🔥 Captured $zName! You now control $newZones/6 city zones (${getRankTitle(newRank)})!"
                                }
                            }
                        )
                    }

                    list.add(
                        DesiLiveHubAction("🧼", "Lay Low & Clear Police Heat (₹75,000)", "Drops Police Heat by -35% & prevents raids") {
                            if (engine.money < 75_000) {
                                DesiSoundFX.alert()
                                "⚠️ Requires ₹75,000 for safehouse & legal cover."
                            } else {
                                val nh = (heat - 35).coerceAtLeast(0)
                                save.edit().putInt("mafia_heat", nh).apply()
                                engine.applyDelta(cashDelta = -75_000, stressDelta = -10, logText = "🧼 Laid low at a coastal safehouse (Syndicate Heat dropped to $nh%).")
                                onShellSync()
                                "✅ Heat cooled down to $nh%! Safe from raids."
                            }
                        }
                    )
                }

                list
            },
            onClose = { onShellSync() }
        )
    }

    private fun runSyndicateOp(engine: DesiEngine, onShellSync: () -> Unit): String {
        val save = engine.save
        val r = getRank(save)
        val zones = getControlledZoneCount(save)
        val heat = getHeat(save)
        val streetSmart = if (engine.getTalent() == SpecialTalent.CRIME) 14 else 0
        val bustChance = (heat - 20 - streetSmart).coerceIn(6, 70)

        save.edit().putInt("kt_syn_ops_year", save.getInt("kt_syn_ops_year", 0) + 1).apply()

        if (Random.nextInt(100) < bustChance) {
            val fine = minOf(engine.money, 1_50_000)
            save.edit()
                .putInt("mafia_heat", (heat - 20).coerceAtLeast(10))
                .putBoolean("criminal_record", true)
                .putInt("crime_count", save.getInt("crime_count", 0) + 1)
                .putInt("kt_prison_years_left", 2)
                .apply()
            DesiWorldSync.onArrestConsequence(save, "SYNDICATE RAID")
            engine.applyDelta(
                cashDelta = -fine,
                stressDelta = 16,
                happinessDelta = -10,
                logText = "🚨 Syndicate op ambushed! Paid ${DesiLifeProfile.formatInr(fine.toLong())} fine & 2-yr sentence."
            )
            onShellSync()
            return "🚨 AMBUSHED! Heat was too high — check Central Jail / High Court!"
        }

        val payout = (Random.nextInt(1_50_000, 3_50_000) * r + zones * 1_80_000).coerceAtMost(35_00_000)
        val newHeat = (heat + Random.nextInt(10, 19)).coerceAtMost(100)
        save.edit().putInt("mafia_heat", newHeat).apply()
        engine.applyDelta(
            cashDelta = payout,
            karmaDelta = -6,
            happinessDelta = 6,
            logText = "♛ Syndicate operation succeeded! Collected ${DesiLifeProfile.formatInr(payout.toLong())} (Heat: $newHeat%).",
            celebrate = if (payout >= 8_00_000) "SYNDICATE SCORE!" else null
        )
        onShellSync()
        return "💰 Syndicate score: +${DesiLifeProfile.formatInr(payout.toLong())}! (Heat: $newHeat%)"
    }

    private fun showLiveTerritoryMapDialog(activity: Activity, save: SharedPreferences) {
        val dialog = Dialog(activity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val mapView = LiveTerritoryMapView(activity).apply {
            setMapState(
                labels = ZONES.map { it.second.substringAfter(" ") },
                controlled = getZoneControlFlags(save),
                heatPercent = getHeat(save)
            )
        }

        val card = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            background = DesiTheme.rounded(DesiTheme.BG_SURFACE, 24, activity, strokeColor = DesiTheme.GOLD, strokeDp = 1)
            setPadding(DesiTheme.dp(activity, 18), DesiTheme.dp(activity, 18), DesiTheme.dp(activity, 18), DesiTheme.dp(activity, 16))

            addView(DesiTheme.pill(activity, "🗺️ LIVE SYNDICATE TERRITORY GRID", DesiTheme.BG_CARD_ALT, DesiTheme.GOLD, strokeColor = DesiTheme.BORDER_GOLD))
            addView(DesiTheme.label(
                activity,
                "${getRankTitle(getRank(save))} • ${getControlledZoneCount(save)}/6 Zones Held • Heat: ${getHeat(save)}%",
                12.5f,
                DesiTheme.TEXT_SECONDARY,
                gravity = Gravity.CENTER
            ).apply { setPadding(0, DesiTheme.dp(activity, 8), 0, DesiTheme.dp(activity, 10)) })

            addView(mapView, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                DesiTheme.dp(activity, 280)
            ).apply { setMargins(0, 0, 0, DesiTheme.dp(activity, 14)) })

            addView(DesiTheme.primaryButton(activity, "CLOSE RADAR MAP") { dialog.dismiss() }, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ))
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
    }

    fun onAnnualUpdate(engine: DesiEngine) {
        val save = engine.save
        save.edit().putInt("kt_syn_ops_year", 0).apply()
        val zones = getControlledZoneCount(save)
        val heat = getHeat(save)
        if (heat > 0) {
            save.edit().putInt("mafia_heat", (heat - 8).coerceAtLeast(0)).apply()
        }
        if (zones > 0) {
            val tribute = (zones * 3_50_000L).coerceAtMost(40_00_000L).toInt()
            engine.money = (engine.money.toLong() + tribute).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
            engine.addLifeEvent("♛ Collected ${DesiLifeProfile.formatInr(tribute.toLong())} annual tribute from $zones syndicate zone(s).")
        }
    }
}
