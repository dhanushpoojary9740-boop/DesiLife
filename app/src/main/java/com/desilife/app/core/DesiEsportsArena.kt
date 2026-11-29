package com.desilife.app.core

import android.app.Activity
import android.app.Dialog
import android.content.SharedPreferences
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
import com.desilife.app.ui.LiveEsportsTargetView

object DesiEsportsArena {

    private val TEAMS = listOf(
        "⚡ Team Karavali",
        "🔥 Bengaluru Blitz",
        "🦁 Mumbai Mavericks",
        "👑 Bharat Titans"
    )

    fun getTier(save: SharedPreferences): Int =
        save.getInt("kt_esports_tier", 0).coerceIn(0, 4)

    fun getTierTitle(tier: Int): String = when (tier) {
        1 -> "Underdog T3 Grinder"
        2 -> "BGIS Pro Roster"
        3 -> "🇮🇳 National LAN Champion"
        4 -> "🏆 Global Esports Superstar"
        else -> "Casual Gamer"
    }

    fun getSummary(save: SharedPreferences): String {
        val t = getTier(save)
        val cups = save.getInt("kt_esports_cups", 0)
        return if (t == 0) {
            "Compete in BGIS, eCricket & LIVE 60fps Reflex LAN Finals!"
        } else {
            "${getTierTitle(t)} (${save.getString("kt_esports_team", "Free Agent")}) • 🏆 $cups Cup(s)"
        }
    }

    fun openEsportsHub(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        if (engine.age < 13) {
            DesiTheme.showInfoSheet(activity, "🎮 Bharat Esports Arena", "Competitive Indian esports qualifiers unlock at age 13!")
            return
        }

        val save = engine.save
        if (getTier(save) == 0) {
            val choices = TEAMS.map { org ->
                DesiDialogChoice("🎮", "Join $org (Open Tryouts)", "Gaming setup & entry: ₹10,000 • Unlock LAN Tournaments!") {
                    if (engine.money < 10_000) {
                        DesiTheme.showInfoSheet(activity, "Pro Gear", "Pro gaming phone/headset & entry requires ₹10,000.")
                        return@DesiDialogChoice
                    }
                    save.edit()
                        .putInt("kt_esports_tier", 1)
                        .putString("kt_esports_team", org)
                        .putInt("kt_esports_rating", 60)
                        .apply()
                    engine.applyDelta(
                        cashDelta = -10_000,
                        fameDelta = 4,
                        happinessDelta = 10,
                        logText = "🎮 Signed with $org! Your Bharat Esports pro journey begins!",
                        celebrate = "PRO ROSTER SIGNED!"
                    )
                    onShellSync()
                    openEsportsHub(activity, engine, onShellSync)
                }
            }
            DesiTheme.showChoiceSheet(activity, "🎮 JOIN AN INDIAN ESPORTS ORG", "Pick your squad to enter the BGIS & Global circuit!", choices)
            return
        }

        DesiTheme.showLiveActionHub(
            activity = activity,
            title = "🎮 BHARAT ESPORTS & LAN ARENA",
            subtitleProvider = {
                val org = save.getString("kt_esports_team", "Squad") ?: "Squad"
                "$org • ${getTierTitle(getTier(save))} • Trophies: 🏆 ${save.getInt("kt_esports_cups", 0)}"
            },
            statsProvider = {
                listOf(
                    DesiLiveStatPill("🎯 Rating", "${save.getInt("kt_esports_rating", 60)}", DesiTheme.STAT_SMARTS),
                    DesiLiveStatPill("🏆 Cups", "${save.getInt("kt_esports_cups", 0)}", DesiTheme.GOLD),
                    DesiLiveStatPill("🌟 Fame", "${engine.getFame()}%", DesiTheme.STAT_LOOKS)
                )
            },
            actionsProvider = {
                val played = save.getInt("kt_esports_lan_year", 0)
                listOf(
                    DesiLiveHubAction(
                        "🎯",
                        "PLAY LIVE 60FPS LAN CLUTCH FINALS!",
                        if (played >= 2) "Cooldown: 2/2 LAN tournaments played this year"
                        else "Tap 8 shrinking radar targets fast to win ₹2L–₹50L Prize Pool!"
                    ) {
                        if (played >= 2) {
                            DesiSoundFX.alert()
                            "⏳ Already played 2 major LAN tournaments this year. Age up!"
                        } else {
                            launchReflexTargetMiniGame(activity, engine, onShellSync)
                            "🎮 Loading packed Hyderabad / Mumbai LAN Arena..."
                        }
                    },
                    DesiLiveHubAction("💻", "Scrims & Aim Lab Boot-Camp (Free)", "Pro Rating +6, Smarts +2, Stress +4") {
                        val nr = (save.getInt("kt_esports_rating", 60) + 6).coerceAtMost(100)
                        save.edit().putInt("kt_esports_rating", nr).apply()
                        engine.applyDelta(intelDelta = 2, stressDelta = 4, happinessDelta = 3, logText = "🎮 Grinded 6 hours of pro scrims (Esports Rating: $nr).")
                        onShellSync()
                        "🎯 Cracked aim! Pro Rating climbed to $nr/100."
                    },
                    DesiLiveHubAction("🎥", "Stream Clutch Highlights on YouTube (Free)", "Fame +4%, +₹15,000–₹80,000 Creator Ad Revenue!") {
                        if (save.getBoolean("kt_esports_stream_year", false)) {
                            DesiSoundFX.alert()
                            "⏳ Already dropped your yearly montage stream. Age up!"
                        } else {
                            save.edit().putBoolean("kt_esports_stream_year", true).apply()
                            val payout = 15_000 + getTier(save) * 22_000 + engine.getFame() * 500
                            engine.applyDelta(
                                cashDelta = payout,
                                fameDelta = 4,
                                happinessDelta = 6,
                                logText = "🎥 Esports highlight stream hit trending #2 Gaming (+${DesiLifeProfile.formatInr(payout.toLong())})!"
                            )
                            onShellSync()
                            "🔥 Trending on Gaming! Earned ${DesiLifeProfile.formatInr(payout.toLong())} & +4 Fame!"
                        }
                    }
                )
            },
            onClose = { onShellSync() }
        )
    }

    private fun launchReflexTargetMiniGame(
        activity: Activity,
        engine: DesiEngine,
        onShellSync: () -> Unit
    ) {
        val save = engine.save
        val dialog = Dialog(activity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val targetArena = LiveEsportsTargetView(activity)
        lateinit var hudLabel: TextView
        lateinit var closeBtn: TextView

        val card = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            background = DesiTheme.rounded(DesiTheme.BG_SURFACE, 24, activity, strokeColor = DesiTheme.GOLD, strokeDp = 2)
            setPadding(DesiTheme.dp(activity, 18), DesiTheme.dp(activity, 18), DesiTheme.dp(activity, 18), DesiTheme.dp(activity, 16))

            addView(DesiTheme.pill(activity, "🎮 LIVE LAN CLUTCH ARENA", DesiTheme.BG_CARD_ALT, DesiTheme.GOLD, strokeColor = DesiTheme.BORDER_GOLD))

            hudLabel = DesiTheme.label(activity, "TAP THE GLOWING GOLD TARGETS BEFORE THEY VANISH!", 13f, DesiTheme.TEXT_PRIMARY, bold = true, gravity = Gravity.CENTER).apply {
                setPadding(0, DesiTheme.dp(activity, 8), 0, DesiTheme.dp(activity, 8))
            }
            addView(hudLabel)

            addView(targetArena, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                DesiTheme.dp(activity, 260)
            ).apply { setMargins(0, 0, 0, DesiTheme.dp(activity, 12)) })

            closeBtn = DesiTheme.primaryButton(activity, "🎯  MATCH LIVE...") {}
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

        targetArena.startMatch(
            totalTargets = 8,
            onHitFeedback = { hits, total ->
                DesiSoundFX.coin()
                LiveAnimations.hapticTick(targetArena)
                hudLabel.text = "🔥 CLUTCH KILLS: $hits / $total!"
            },
            onComplete = { hits, total ->
                save.edit().putInt("kt_esports_lan_year", save.getInt("kt_esports_lan_year", 0) + 1).apply()
                val curTier = getTier(save).coerceAtLeast(1)
                val wonTrophy = hits >= 6
                val prize = when {
                    hits == total -> curTier * 12_50_000
                    hits >= 6 -> curTier * 5_50_000
                    hits >= 4 -> curTier * 1_50_000
                    else -> 25_000
                }
                if (wonTrophy) {
                    DesiSoundFX.celebrate()
                    LiveAnimations.hapticCelebrate(targetArena)
                    hudLabel.text = "🏆 WINNER WINNER! $hits/$total TARGETS — PRIZE ${DesiLifeProfile.formatInr(prize.toLong())}!"
                    hudLabel.setTextColor(DesiTheme.GOLD)
                } else {
                    hudLabel.text = "🎮 Match Finished: $hits/$total Hits — Prize ${DesiLifeProfile.formatInr(prize.toLong())}"
                }
                closeBtn.isEnabled = true
                closeBtn.alpha = 1f
                closeBtn.text = if (wonTrophy) "🏆  LIFT LAN TROPHY" else "COLLECT PRIZE"
                closeBtn.setOnClickListener {
                    dialog.dismiss()
                    val newTier = if (wonTrophy) (curTier + 1).coerceAtMost(4) else curTier
                    val cups = save.getInt("kt_esports_cups", 0) + if (wonTrophy) 1 else 0
                    save.edit()
                        .putInt("kt_esports_tier", newTier)
                        .putInt("kt_esports_cups", cups)
                        .apply()
                    engine.applyDelta(
                        cashDelta = prize,
                        fameDelta = if (wonTrophy) 12 else 3,
                        happinessDelta = if (wonTrophy) 14 else 4,
                        logText = "🎮 LAN Finals (${save.getString("kt_esports_team", "Squad")}): Hit $hits/$total targets! Won ${DesiLifeProfile.formatInr(prize.toLong())}" +
                            if (wonTrophy) " & lifted LAN Trophy #$cups!" else ".",
                        celebrate = if (wonTrophy) "🏆 LAN CHAMPION!" else null
                    )
                    onShellSync()
                }
            }
        )
    }

    fun onAnnualUpdate(engine: DesiEngine) {
        val save = engine.save
        save.edit()
            .putInt("kt_esports_lan_year", 0)
            .putBoolean("kt_esports_stream_year", false)
            .apply()
        val t = getTier(save)
        if (t <= 0) return
        val retainer = t * 2_50_000
        engine.money = (engine.money.toLong() + retainer).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
        engine.addLifeEvent("🎮 Esports org salary (${save.getString("kt_esports_team", "Pro")}): +${DesiLifeProfile.formatInr(retainer.toLong())}.")
    }
}
