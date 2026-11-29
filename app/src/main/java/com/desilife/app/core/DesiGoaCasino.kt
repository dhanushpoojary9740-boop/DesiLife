package com.desilife.app.core

import android.app.Activity
import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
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
import com.desilife.app.ui.LiveRouletteWheelView
import kotlin.random.Random

object DesiGoaCasino {

    private val HORSES = listOf(
        Triple("🐎 Deccan Thunder", 3, 34),
        Triple("⚡ Mysore Maharaja", 4, 26),
        Triple("🔥 Maratha Storm", 6, 18),
        Triple("💎 Malabar Lightning", 9, 12)
    )

    fun openCasinoHub(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        if (engine.age < 18) {
            DesiTheme.showInfoSheet(activity, "🎲 Goa Floating Casino", "Entry to Mandovi River Floating Casino unlocks at age 18!")
            return
        }

        val save = engine.save
        val netProfit = save.getLong("kt_casino_net_inr", 0L)

        DesiTheme.showLiveActionHub(
            activity = activity,
            title = "🎲 MANDOVI FLOATING CASINO (GOA)",
            subtitleProvider = {
                val visits = save.getInt("kt_casino_plays_year", 0)
                "VIP Lounge • Lifetime Casino P&L: ${if (netProfit >= 0) "+" else "-"}${DesiLifeProfile.formatInr(kotlin.math.abs(save.getLong("kt_casino_net_inr", 0L)))} • Plays this yr: $visits/5"
            },
            statsProvider = {
                val addPct = DesiWorldSync.getGamblingAddiction(save)
                listOf(
                    DesiLiveStatPill("💰 Cash", DesiLifeProfile.formatInr(engine.money.toLong()), DesiTheme.GOLD),
                    DesiLiveStatPill("🎰 Risk", if (addPct >= 60) "ADDICTED!" else "$addPct%", if (addPct >= 60) DesiTheme.STAT_HEALTH else DesiTheme.SAFFRON),
                    DesiLiveStatPill("🪷 Luck", "${engine.getKarma()}%", DesiTheme.STAT_HAPPY)
                )
            },
            actionsProvider = {
                val plays = save.getInt("kt_casino_plays_year", 0)
                val limitNote = if (plays >= 5) "Reached 5 casino games this year — age up to return!" else null

                listOf(
                    DesiLiveHubAction(
                        "🎡",
                        "LIVE 60FPS ROYAL ROULETTE WHEEL",
                        limitNote ?: "Spin the brass & velvet wheel • Red/Black (2x) or Gold Zero (10x!)"
                    ) {
                        if (plays >= 5) {
                            DesiSoundFX.alert()
                            "⏳ VIP table cooldown: max 5 plays per year."
                        } else if (engine.money < 10_000) {
                            DesiSoundFX.alert()
                            "⚠️ Minimum roulette chip buy-in is ₹10,000."
                        } else {
                            openRouletteStakePicker(activity, engine, onShellSync)
                            "🎡 Stepping up to the Royal Roulette table..."
                        }
                    },
                    DesiLiveHubAction(
                        "🃏",
                        "VIP TEEN PATTI HIGH-ROLLER TABLE",
                        limitNote ?: "3-Card Indian Showdown (₹25,000 stake) • Trail pays 5x!"
                    ) {
                        if (plays >= 5) {
                            DesiSoundFX.alert()
                            "⏳ Max 5 casino sessions per year."
                        } else if (engine.money < 25_000) {
                            DesiSoundFX.alert()
                            "⚠️ VIP Teen Patti buy-in requires ₹25,000."
                        } else {
                            playTeenPattiRound(engine, onShellSync)
                        }
                    },
                    DesiLiveHubAction(
                        "🏇",
                        "MAHALAXMI DERBY HORSE RACING",
                        limitNote ?: "Pick a champion thoroughbred (₹20,000 bet) • Win 3x–9x!"
                    ) {
                        if (plays >= 5) {
                            DesiSoundFX.alert()
                            "⏳ Max 5 bets per year."
                        } else if (engine.money < 20_000) {
                            DesiSoundFX.alert()
                            "⚠️ Derby ticket costs ₹20,000."
                        } else {
                            openHorseDerbyPicker(activity, engine, onShellSync)
                            "🏇 Opening Mahalaxmi Racecourse Tote Board..."
                        }
                    },
                    DesiLiveHubAction(
                        "🥂",
                        "Order Mocktail & Watch Cruise Band (₹2,000)",
                        "Stress -12%, Happiness +8% (Zero gambling risk)"
                    ) {
                        if (engine.money < 2_000) {
                            DesiSoundFX.alert()
                            "⚠️ Lounge entry is ₹2,000."
                        } else {
                            engine.applyDelta(
                                cashDelta = -2_000,
                                stressDelta = -12,
                                happinessDelta = 8,
                                logText = "🥂 Enjoyed live music and sea breeze on the Mandovi casino cruise deck."
                            )
                            onShellSync()
                            "🥂 Relaxing Goa evening! Stress -12%, Happiness +8%."
                        }
                    }
                )
            },
            onClose = { onShellSync() }
        )
    }

    private fun openRouletteStakePicker(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        val stakes = listOf(10_000, 50_000, 2_50_000).filter { engine.money >= it }
        val choices = mutableListOf<DesiDialogChoice>()
        val activeStake = stakes.lastOrNull() ?: 10_000

        choices.add(
            DesiDialogChoice("🔴", "Bet RED — ${DesiLifeProfile.formatInr(activeStake.toLong())} (Pays 2x)", "Classic crimson pocket bet") {
                launchLiveRouletteModal(activity, engine, activeStake, "RED", onShellSync)
            }
        )
        choices.add(
            DesiDialogChoice("⚫", "Bet BLACK — ${DesiLifeProfile.formatInr(activeStake.toLong())} (Pays 2x)", "Obsidian pocket bet") {
                launchLiveRouletteModal(activity, engine, activeStake, "BLACK", onShellSync)
            }
        )
        choices.add(
            DesiDialogChoice("🌟", "Bet GOLDEN ZERO — ${DesiLifeProfile.formatInr(minOf(50_000, engine.money).toLong())} (Pays 10x!)", "High-voltage 10x jackpot pocket!") {
                launchLiveRouletteModal(activity, engine, minOf(50_000, engine.money), "GOLD", onShellSync)
            }
        )
        if (activeStake > 10_000) {
            choices.add(
                DesiDialogChoice("💵", "Low-Stakes Spin — ₹10,000 on RED (Pays 2x)", "Play it safe with a ₹10K chip") {
                    launchLiveRouletteModal(activity, engine, 10_000, "RED", onShellSync)
                }
            )
        }

        DesiTheme.showChoiceSheet(
            activity,
            "🎡 PLACE YOUR ROULETTE BET",
            "Choose pocket colour before the croupier spins the wheel!",
            choices
        )
    }

    private fun launchLiveRouletteModal(
        activity: Activity,
        engine: DesiEngine,
        stake: Int,
        betType: String,
        onShellSync: () -> Unit
    ) {
        val save = engine.save
        save.edit().putInt("kt_casino_plays_year", save.getInt("kt_casino_plays_year", 0) + 1).apply()
        if (DesiWorldSync.addGamblingRisk(save, 14)) {
            engine.addLifeEvent("⚠️ Developed a Gambling Addiction from heavy Goa Casino play! Visit Mental Wellness Rehab to recover.")
        }

        val dialog = Dialog(activity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val wheel = LiveRouletteWheelView(activity)
        val karmaEdge = (engine.getKarma() - 50) / 14
        val lakshmiBoost = if (DesiAstrologyHub.getActiveBuff(save) == "LAKSHMI") 5 else 0

        // 12 pockets: 0 = GOLD, odd = RED, even(non-zero) = BLACK
        val targetPocket = when {
            betType == "GOLD" && Random.nextInt(100) < (10 + karmaEdge + lakshmiBoost).coerceIn(5, 22) -> 0
            betType == "RED" && Random.nextInt(100) < (47 + karmaEdge + lakshmiBoost).coerceIn(32, 64) -> listOf(1, 3, 5, 7, 9, 11).random()
            betType == "BLACK" && Random.nextInt(100) < (47 + karmaEdge + lakshmiBoost).coerceIn(32, 64) -> listOf(2, 4, 6, 8, 10).random()
            else -> {
                val losers = (0..11).filter { idx ->
                    when (betType) {
                        "GOLD" -> idx != 0
                        "RED" -> idx % 2 == 0
                        else -> idx == 0 || idx % 2 == 1
                    }
                }
                losers.random()
            }
        }

        val landColor = when {
            targetPocket == 0 -> "GOLD"
            targetPocket % 2 == 1 -> "RED"
            else -> "BLACK"
        }
        val won = landColor == betType
        val netChange = if (won) {
            if (betType == "GOLD") stake * 9 else stake
        } else {
            -stake
        }

        lateinit var statusLabel: TextView
        lateinit var closeBtn: TextView

        val card = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            background = DesiTheme.rounded(DesiTheme.BG_SURFACE, 24, activity, strokeColor = DesiTheme.GOLD, strokeDp = 2)
            setPadding(DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 18), DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 18))

            addView(DesiTheme.pill(activity, "🎡 GOA ROYAL ROULETTE", DesiTheme.BG_CARD_ALT, DesiTheme.GOLD, strokeColor = DesiTheme.BORDER_GOLD))
            addView(DesiTheme.label(activity, "Bet: ${DesiLifeProfile.formatInr(stake.toLong())} on $betType", 15f, DesiTheme.TEXT_PRIMARY, bold = true, gravity = Gravity.CENTER).apply {
                setPadding(0, DesiTheme.dp(activity, 8), 0, DesiTheme.dp(activity, 8))
            })

            addView(wheel, LinearLayout.LayoutParams(
                DesiTheme.dp(activity, 224),
                DesiTheme.dp(activity, 224)
            ).apply { setMargins(0, DesiTheme.dp(activity, 2), 0, DesiTheme.dp(activity, 10)) })

            statusLabel = DesiTheme.label(activity, "Croupier spins the ivory ball...", 14f, DesiTheme.TEXT_SECONDARY, bold = true, gravity = Gravity.CENTER).apply {
                setPadding(0, 0, 0, DesiTheme.dp(activity, 14))
            }
            addView(statusLabel)

            closeBtn = DesiTheme.primaryButton(activity, "⏳  WHEEL SPINNING...") {}
            closeBtn.isEnabled = false
            closeBtn.alpha = 0.55f
            addView(closeBtn, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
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

        wheel.spinToPocket(targetPocket) {
            val prevNet = save.getLong("kt_casino_net_inr", 0L)
            save.edit().putLong("kt_casino_net_inr", prevNet + netChange).apply()

            if (won) {
                DesiSoundFX.celebrate()
                LiveAnimations.hapticCelebrate(wheel)
                statusLabel.text = "🎉 LANDED ON $landColor #$targetPocket! WON +${DesiLifeProfile.formatInr(netChange.toLong())}!"
                statusLabel.setTextColor(DesiTheme.GOLD)
            } else {
                DesiSoundFX.alert()
                statusLabel.text = "😬 Landed on $landColor #$targetPocket. Lost ${DesiLifeProfile.formatInr(stake.toLong())}."
                statusLabel.setTextColor(DesiTheme.STAT_HEALTH)
            }

            closeBtn.isEnabled = true
            closeBtn.alpha = 1f
            closeBtn.text = if (won) "💰  COLLECT WINNINGS" else "LEAVE TABLE"
            closeBtn.setOnClickListener {
                dialog.dismiss()
                engine.applyDelta(
                    cashDelta = netChange,
                    happinessDelta = if (won) 10 else -6,
                    stressDelta = if (won) -5 else 6,
                    fameDelta = if (won && betType == "GOLD") 6 else 0,
                    logText = if (won) "🎡 Goa Roulette WIN (+${DesiLifeProfile.formatInr(netChange.toLong())}) on $betType #$targetPocket!"
                    else "🎡 Goa Roulette loss (-${DesiLifeProfile.formatInr(stake.toLong())}) — ball dropped on $landColor #$targetPocket.",
                    celebrate = if (won && netChange >= 50_000) "GOA CASINO JACKPOT!" else null
                )
                onShellSync()
            }
        }
    }

    private fun playTeenPattiRound(engine: DesiEngine, onShellSync: () -> Unit): String {
        val save = engine.save
        save.edit().putInt("kt_casino_plays_year", save.getInt("kt_casino_plays_year", 0) + 1).apply()
        if (DesiWorldSync.addGamblingRisk(save, 15)) {
            engine.addLifeEvent("⚠️ Developed a Gambling Addiction at VIP Teen Patti! Visit Mental Wellness Rehab.")
        }

        val stake = 25_000
        val luck = (engine.getKarma() - 50) / 10 + if (DesiAstrologyHub.getActiveBuff(save) == "LAKSHMI") 6 else 0
        val roll = Random.nextInt(100) + luck

        return when {
            roll >= 94 -> {
                val profit = stake * 4
                save.edit().putLong("kt_casino_net_inr", save.getLong("kt_casino_net_inr", 0L) + profit).apply()
                engine.applyDelta(
                    cashDelta = profit,
                    happinessDelta = 14,
                    fameDelta = 4,
                    logText = "🃏 TRAIL OF ACES (A♠ A♥ A♦) at Goa VIP Teen Patti! Won +${DesiLifeProfile.formatInr(profit.toLong())}!",
                    celebrate = "TRAIL OF ACES!"
                )
                onShellSync()
                "🔥 TRAIL OF ACES! Swept the VIP pot (+${DesiLifeProfile.formatInr(profit.toLong())})!"
            }
            roll >= 52 -> {
                val profit = stake
                save.edit().putLong("kt_casino_net_inr", save.getLong("kt_casino_net_inr", 0L) + profit).apply()
                engine.applyDelta(
                    cashDelta = profit,
                    happinessDelta = 7,
                    logText = "🃏 Won a sharp Teen Patti showdown with a Pure Sequence (+${DesiLifeProfile.formatInr(profit.toLong())})."
                )
                onShellSync()
                "✅ Pure Sequence beat the dealer! Won +${DesiLifeProfile.formatInr(profit.toLong())}."
            }
            else -> {
                save.edit().putLong("kt_casino_net_inr", save.getLong("kt_casino_net_inr", 0L) - stake).apply()
                engine.applyDelta(
                    cashDelta = -stake,
                    happinessDelta = -5,
                    stressDelta = 5,
                    logText = "🃏 Lost ₹25,000 at the Goa VIP Teen Patti table."
                )
                onShellSync()
                "😬 Dealer revealed a higher Colour! Lost ₹25,000."
            }
        }
    }

    private fun openHorseDerbyPicker(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        val stake = 20_000
        val choices = HORSES.map { (name, mult, baseWin) ->
            DesiDialogChoice("🏇", "$name (${mult}x Odds)", "Stake ₹20,000 → Win ${DesiLifeProfile.formatInr((stake * mult).toLong())}") {
                val save = engine.save
                save.edit().putInt("kt_casino_plays_year", save.getInt("kt_casino_plays_year", 0) + 1).apply()
                if (DesiWorldSync.addGamblingRisk(save, 12)) {
                    engine.addLifeEvent("⚠️ Developed a Gambling Addiction from racecourse betting! Seek Rehab in Mental Wellness.")
                }
                val luck = (engine.getKarma() - 50) / 14
                val won = Random.nextInt(100) < (baseWin + luck).coerceIn(8, 55)
                if (won) {
                    val net = stake * (mult - 1)
                    save.edit().putLong("kt_casino_net_inr", save.getLong("kt_casino_net_inr", 0L) + net).apply()
                    engine.applyDelta(
                        cashDelta = net,
                        happinessDelta = 12,
                        fameDelta = 2,
                        logText = "🏇 PHOTO FINISH! $name won the Mahalaxmi Derby (+${DesiLifeProfile.formatInr(net.toLong())})!",
                        celebrate = "DERBY WINNER!"
                    )
                } else {
                    save.edit().putLong("kt_casino_net_inr", save.getLong("kt_casino_net_inr", 0L) - stake).apply()
                    engine.applyDelta(
                        cashDelta = -stake,
                        happinessDelta = -4,
                        logText = "🏇 Backed $name at Mahalaxmi Derby — finished 3rd (-₹20,000)."
                    )
                }
                onShellSync()
            }
        }
        DesiTheme.showChoiceSheet(
            activity,
            "🏇 MAHALAXMI RACECOURSE DERBY",
            "Pick your horse for the ₹20,000 Mumbai Classic!",
            choices
        )
    }

    fun onAnnualUpdate(engine: DesiEngine) {
        val save = engine.save
        save.edit().putInt("kt_casino_plays_year", 0).apply()
        val add = DesiWorldSync.getGamblingAddiction(save)
        if (add >= 60) {
            val relapseLoss = minOf(engine.money, (engine.money * 0.08).toInt().coerceIn(15_000, 3_50_000))
            if (relapseLoss > 0) engine.money -= relapseLoss
            engine.happiness = (engine.happiness - 8).coerceAtLeast(0)
            engine.setStress(engine.getStress() + 10)
            engine.addLifeEvent("🎰 Gambling Addiction Relapse: Lost ${DesiLifeProfile.formatInr(relapseLoss.toLong())} & Stress +10%. Visit Mental Wellness Rehab!")
        } else if (add > 0) {
            save.edit().putInt("kt_gamble_addiction", (add - 8).coerceAtLeast(0)).apply()
        }
    }
}
