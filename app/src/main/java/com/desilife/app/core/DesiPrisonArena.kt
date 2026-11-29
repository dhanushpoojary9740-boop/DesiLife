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
import com.desilife.app.ui.DesiLiveHubAction
import com.desilife.app.ui.DesiLiveStatPill
import com.desilife.app.ui.DesiPremiumFx
import com.desilife.app.ui.DesiSoundFX
import com.desilife.app.ui.DesiTheme
import com.desilife.app.ui.LiveAnimations
import com.desilife.app.ui.TimingMeterView
import kotlin.math.abs
import kotlin.random.Random

object DesiPrisonArena {

    fun openCentralJailHub(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        val save = engine.save
        val yearsLeft = save.getInt("kt_prison_years_left", 0)
        val respect = save.getInt("kt_prison_respect", 30)

        DesiTheme.showLiveActionHub(
            activity = activity,
            title = "⛓️ CENTRAL JAIL & PRISON YARD",
            subtitleProvider = {
                val y = save.getInt("kt_prison_years_left", 0)
                if (y > 0) "Active Sentence: $y Year(s) Remaining • Respect: ${save.getInt("kt_prison_respect", 30)}%"
                else "Currently Free Citizen • Serve Volunteer Legal Clinic or Test Escape Challenge!"
            },
            statsProvider = {
                val y = save.getInt("kt_prison_years_left", 0)
                listOf(
                    DesiLiveStatPill("⛓️ Sentence", if (y > 0) "${y}y Left" else "Free ✓", if (y > 0) DesiTheme.STAT_HEALTH else DesiTheme.STAT_HAPPY),
                    DesiLiveStatPill("💪 Respect", "${save.getInt("kt_prison_respect", 30)}%", DesiTheme.GOLD),
                    DesiLiveStatPill("❤️ Health", "${engine.health}%", DesiTheme.STAT_HAPPY)
                )
            },
            actionsProvider = {
                val y = save.getInt("kt_prison_years_left", 0)
                val list = mutableListOf<DesiLiveHubAction>()

                list.add(
                    DesiLiveHubAction("🏋️", "Hit the Prison Yard Weights (Free)", "Health +6%, Looks +4%, Jail Respect +8%") {
                        val nr = (save.getInt("kt_prison_respect", 30) + 8).coerceAtMost(100)
                        save.edit().putInt("kt_prison_respect", nr).apply()
                        engine.applyDelta(healthDelta = 6, looksDelta = 4, stressDelta = -5, logText = "🏋️ Trained hard in the Central Jail yard (Respect: $nr%).")
                        onShellSync()
                        "💪 Yard respect climbed to $nr%! Health +6%."
                    }
                )

                list.add(
                    DesiLiveHubAction("📚", "Study Law in Prison Library (Free)", "Smarts +6%, Karma +5%, improves bail odds!") {
                        engine.applyDelta(intelDelta = 6, karmaDelta = 5, stressDelta = -4, logText = "📚 Studied IPC & legal appeals in the Central Jail library.")
                        onShellSync()
                        "📚 Smarts +6%, Karma +5% — strong preparation for bail!"
                    }
                )

                if (y > 0) {
                    list.add(
                        DesiLiveHubAction("⚖️", "File Emergency High Court Bail (₹1,00,000)", "Attempt immediate release & reduce sentence") {
                            if (engine.money < 1_00_000) {
                                DesiSoundFX.alert()
                                "⚠️ Emergency bail bond costs ₹1,00,000."
                            } else {
                                val chance = (50 + engine.intelligence / 3 + engine.getKarma() / 4).coerceIn(30, 92)
                                if (Random.nextInt(100) < chance) {
                                    save.edit().putInt("kt_prison_years_left", 0).apply()
                                    engine.applyDelta(
                                        cashDelta = -1_00_000,
                                        happinessDelta = 16,
                                        stressDelta = -18,
                                        logText = "⚖️ High Court granted immediate bail! Walked out of Central Jail a free citizen.",
                                        celebrate = "BAIL GRANTED!"
                                    )
                                    onShellSync()
                                    "🎉 BAIL GRANTED! You are free!"
                                } else {
                                    engine.applyDelta(cashDelta = -1_00_000, stressDelta = 6, logText = "⚖️ Bail plea rejected this session.")
                                    onShellSync()
                                    "❌ Bail plea denied. Boost Smarts/Karma or try a Prison Break!"
                                }
                            }
                        }
                    )

                    list.add(
                        DesiLiveHubAction("🚨", "ATTEMPT LIVE 60FPS PRISON BREAK!", "Time the guard patrol sweep in the GOLD zone to escape!") {
                            launchLivePrisonEscapeMiniGame(activity, engine, onShellSync)
                            "🚨 Slipping past the searchlight tower..."
                        }
                    )
                } else {
                    list.add(
                        DesiLiveHubAction("🚨", "Practice Prison-Break Timing Simulator", "Test the 60fps guard-patrol stealth meter for fun (+Smarts)") {
                            launchLivePrisonEscapeMiniGame(activity, engine, onShellSync)
                            "🚨 Starting stealth escape drill..."
                        }
                    )
                }

                list
            },
            onClose = { onShellSync() }
        )
    }

    private fun launchLivePrisonEscapeMiniGame(
        activity: Activity,
        engine: DesiEngine,
        onShellSync: () -> Unit
    ) {
        val dialog = Dialog(activity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val meter = TimingMeterView(activity, 0.031f)
        var locked = false

        lateinit var msgView: TextView
        lateinit var btn: TextView

        val card = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            background = DesiTheme.rounded(DesiTheme.BG_SURFACE, 24, activity, strokeColor = DesiTheme.GOLD, strokeDp = 1)
            setPadding(DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 18), DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 18))

            addView(DesiTheme.pill(activity, "🚨 SEARCHLIGHT STEALTH ESCAPE", DesiTheme.BG_CARD_ALT, DesiTheme.GOLD, strokeColor = DesiTheme.BORDER_GOLD))
            msgView = DesiTheme.label(
                activity,
                "Tap SPRINT when the white beam hits the GOLD or GREEN shadow gap to slip past the tower!",
                13.5f,
                DesiTheme.TEXT_SECONDARY
            ).apply { setPadding(0, DesiTheme.dp(activity, 12), 0, DesiTheme.dp(activity, 14)) }
            addView(msgView)

            addView(meter, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                DesiTheme.dp(activity, 46)
            ).apply { setMargins(0, 0, 0, DesiTheme.dp(activity, 16)) })

            btn = DesiTheme.primaryButton(activity, "🏃  SPRINT PAST GUARD!") {
                LiveAnimations.hapticTick(this)
                if (locked) {
                    dialog.dismiss()
                    onShellSync()
                    return@primaryButton
                }
                locked = true
                val dist = abs(meter.stop() - 0.5f)
                val inJail = engine.save.getInt("kt_prison_years_left", 0) > 0
                if (dist <= 0.19f) {
                    DesiSoundFX.celebrate()
                    engine.save.edit().putInt("kt_prison_years_left", 0).apply()
                    engine.applyDelta(
                        happinessDelta = 15,
                        fameDelta = if (inJail) 10 else 1,
                        intelDelta = 3,
                        logText = if (inJail) "🚨 PULLED OFF A DARING CENTRAL JAIL ESCAPE!" else "🏃 Aced the stealth escape challenge!",
                        celebrate = if (inJail) "PRISON BREAK!" else "STEALTH MASTER!"
                    )
                    msgView.text = if (inJail) "🔥 CLEAN ESCAPE! You vanished into the night!" else "✅ Shadow ninja timing! +3 Smarts."
                    msgView.setTextColor(DesiTheme.GOLD)
                } else {
                    DesiSoundFX.alert()
                    if (inJail) {
                        val curY = engine.save.getInt("kt_prison_years_left", 1)
                        engine.save.edit().putInt("kt_prison_years_left", curY + 1).apply()
                        engine.applyDelta(healthDelta = -8, stressDelta = 12, logText = "🚨 Spotted by the searchlight! Sentence extended by +1 year.")
                        msgView.text = "🚨 CAUGHT IN THE SEARCHLIGHT! Sentence extended +1 year."
                    } else {
                        msgView.text = "🚨 Spotted in the drill! Try timing closer to the center."
                    }
                    msgView.setTextColor(DesiTheme.STAT_HEALTH)
                }
                btn.text = "CLOSE"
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
}
