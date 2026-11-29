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
import com.desilife.app.ui.DesiLiveHubAction
import com.desilife.app.ui.DesiLiveStatPill
import com.desilife.app.ui.DesiPremiumFx
import com.desilife.app.ui.DesiSoundFX
import com.desilife.app.ui.DesiTheme
import com.desilife.app.ui.LiveAnimations
import com.desilife.app.ui.LiveRoadDriveView

object DesiDrivingAcademy {

    fun hasLicense(save: SharedPreferences): Boolean =
        save.getBoolean("kt_rto_license", false)

    fun getRaceWins(save: SharedPreferences): Int =
        save.getInt("kt_race_wins", 0)

    fun getSummary(save: SharedPreferences): String =
        if (hasLicense(save)) "RTO License ✓ • Coastal Race Wins: 🏆 ${getRaceWins(save)}"
        else "Pass LIVE 60fps RTO Highway Test & Race on Coastal Roads!"

    fun openDrivingHub(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        if (engine.age < 16) {
            DesiTheme.showInfoSheet(activity, "🛣️ RTO & Coastal Racing", "Learner's & RTO Driving Tests open at age 16!")
            return
        }

        val save = engine.save
        DesiTheme.showLiveActionHub(
            activity = activity,
            title = "🛣️ RTO DRIVING & COASTAL RACING",
            subtitleProvider = {
                if (hasLicense(save)) "Indian RTO DL Active ✓ • Midnight Highway Wins: 🏆 ${getRaceWins(save)}"
                else "Clear the LIVE 60fps Traffic Dodge Test to earn your Indian Driving License!"
            },
            statsProvider = {
                listOf(
                    DesiLiveStatPill("🪪 RTO DL", if (hasLicense(save)) "PASSED ✓" else "Pending", if (hasLicense(save)) DesiTheme.STAT_HAPPY else DesiTheme.SAFFRON),
                    DesiLiveStatPill("🏆 Races", "${getRaceWins(save)} Wins", DesiTheme.GOLD),
                    DesiLiveStatPill("🏎️ Garage", "${DesiLuxuryGarage.getOwnedCount(save)} Owned", DesiTheme.STAT_SMARTS)
                )
            },
            actionsProvider = {
                val list = mutableListOf<DesiLiveHubAction>()
                val licensed = hasLicense(save)
                val racedYr = save.getInt("kt_races_year", 0)

                if (!licensed) {
                    list.add(
                        DesiLiveHubAction("🪪", "TAKE LIVE 60FPS RTO DRIVING TEST (₹1,500)", "Dodge 12 highway obstacles in 3 lanes to earn your Indian DL!") {
                            if (engine.money < 1_500) {
                                DesiSoundFX.alert()
                                "⚠️ RTO test fee is ₹1,500."
                            } else {
                                engine.applyDelta(cashDelta = -1_500)
                                launchHighwayDriveModal(activity, engine, isLicenseTest = true, onShellSync = onShellSync)
                                "🪪 Starting live RTO Coastal Highway Driving Test..."
                            }
                        }
                    )
                } else {
                    list.add(
                        DesiLiveHubAction(
                            "🏁",
                            "ENTER MIDNIGHT COASTAL HIGHWAY CUP (60FPS)",
                            if (racedYr >= 2) "Cooldown: 2/2 races finished this year — age up!"
                            else "High-speed 18-obstacle race • Win ₹75,000–₹2,50,000 & Fame!"
                        ) {
                            if (racedYr >= 2) {
                                DesiSoundFX.alert()
                                "⏳ Already raced twice this year. Age up for next championship!"
                            } else {
                                launchHighwayDriveModal(activity, engine, isLicenseTest = false, onShellSync = onShellSync)
                                "🏁 Engines revving on NH-66 Coastal Highway..."
                            }
                        }
                    )
                }

                list.add(
                    DesiLiveHubAction("🏎️", "Open Royal Garage & Supercars", DesiLuxuryGarage.getSummary(save)) {
                        DesiLuxuryGarage.openShowroomHub(activity, engine, onShellSync)
                        "🏎️ Opening Royal Garage Showroom..."
                    }
                )

                list
            },
            onClose = { onShellSync() }
        )
    }

    private fun launchHighwayDriveModal(
        activity: Activity,
        engine: DesiEngine,
        isLicenseTest: Boolean,
        onShellSync: () -> Unit
    ) {
        val save = engine.save
        val dialog = Dialog(activity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val targetDodges = if (isLicenseTest) 12 else 18
        val speed = if (isLicenseTest) 10.5f else 13.8f
        val roadView = LiveRoadDriveView(activity, targetDodges, speed)

        lateinit var hudLabel: TextView
        lateinit var finishBtn: TextView

        val card = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            background = DesiTheme.rounded(DesiTheme.BG_SURFACE, 24, activity, strokeColor = DesiTheme.GOLD, strokeDp = 2)
            setPadding(DesiTheme.dp(activity, 18), DesiTheme.dp(activity, 16), DesiTheme.dp(activity, 18), DesiTheme.dp(activity, 16))

            addView(
                DesiTheme.pill(
                    activity,
                    if (isLicenseTest) "🪪 RTO DRIVING LICENSE TEST" else "🏁 NH-66 COASTAL HIGHWAY CUP",
                    DesiTheme.BG_CARD_ALT,
                    DesiTheme.GOLD,
                    strokeColor = DesiTheme.BORDER_GOLD
                )
            )

            hudLabel = DesiTheme.label(
                activity,
                "Steer LEFT / RIGHT (or tap road lanes) to dodge traffic!",
                12.5f,
                DesiTheme.TEXT_PRIMARY,
                bold = true,
                gravity = Gravity.CENTER
            ).apply { setPadding(0, DesiTheme.dp(activity, 8), 0, DesiTheme.dp(activity, 8)) }
            addView(hudLabel)

            addView(roadView, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                DesiTheme.dp(activity, 250)
            ).apply { setMargins(0, 0, 0, DesiTheme.dp(activity, 10)) })

            val steerRow = LinearLayout(activity).apply {
                orientation = LinearLayout.HORIZONTAL
                val leftBtn = DesiTheme.secondaryButton(activity, "⬅️  LEFT LANE") {
                    roadView.moveLeft()
                }
                val rightBtn = DesiTheme.secondaryButton(activity, "RIGHT LANE  ➡️") {
                    roadView.moveRight()
                }
                addView(leftBtn, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                    setMargins(0, 0, DesiTheme.dp(activity, 5), 0)
                })
                addView(rightBtn, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                    setMargins(DesiTheme.dp(activity, 5), 0, 0, 0)
                })
            }
            addView(steerRow, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, DesiTheme.dp(activity, 8)) })

            finishBtn = DesiTheme.primaryButton(activity, "🛣️  DRIVING LIVE...") {}
            finishBtn.isEnabled = false
            finishBtn.alpha = 0.55f
            addView(finishBtn, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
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

        roadView.startDrive { passed, dodged ->
            if (!isLicenseTest) {
                save.edit().putInt("kt_races_year", save.getInt("kt_races_year", 0) + 1).apply()
            }
            if (passed) {
                DesiSoundFX.celebrate()
                LiveAnimations.hapticCelebrate(roadView)
                hudLabel.text = if (isLicenseTest) "🪪 RTO TEST PASSED! Cleanly dodged all $dodged obstacles!"
                else "🏆 CHECKERED FLAG! Won the NH-66 Coastal Highway Cup!"
                hudLabel.setTextColor(DesiTheme.GOLD)
            } else {
                DesiSoundFX.alert()
                hudLabel.text = "💥 Fender Bender after $dodged/$targetDodges dodges! Try again!"
                hudLabel.setTextColor(DesiTheme.STAT_HEALTH)
            }
            finishBtn.isEnabled = true
            finishBtn.alpha = 1f
            finishBtn.text = if (passed) "🏆  CLAIM REWARD" else "CLOSE"
            finishBtn.setOnClickListener {
                dialog.dismiss()
                if (passed) {
                    if (isLicenseTest) {
                        save.edit().putBoolean("kt_rto_license", true).apply()
                        engine.applyDelta(
                            happinessDelta = 12,
                            intelDelta = 2,
                            logText = "🪪 Passed the live RTO Highway Test & earned your Indian Driving License!",
                            celebrate = "RTO LICENSE EARNED!"
                        )
                    } else {
                        val hasSuperCar = DesiLuxuryGarage.getOwnedCount(save) > 0
                        val prize = if (hasSuperCar) 2_50_000 else 85_000
                        save.edit().putInt("kt_race_wins", getRaceWins(save) + 1).apply()
                        engine.applyDelta(
                            cashDelta = prize,
                            fameDelta = 7,
                            happinessDelta = 12,
                            logText = "🏁 WON THE NH-66 COASTAL HIGHWAY CUP! Prize: ${DesiLifeProfile.formatInr(prize.toLong())}.",
                            celebrate = "HIGHWAY CHAMPION!"
                        )
                    }
                } else {
                    engine.applyDelta(
                        healthDelta = -4,
                        stressDelta = 5,
                        logText = if (isLicenseTest) "🪪 Clipped a cone during the RTO Driving Test ($dodged/$targetDodges)."
                        else "🏁 Spun out on the Coastal Highway Cup ($dodged/$targetDodges)."
                    )
                }
                onShellSync()
            }
        }
    }

    fun onAnnualReset(engine: DesiEngine) {
        engine.save.edit().putInt("kt_races_year", 0).apply()
    }
}
