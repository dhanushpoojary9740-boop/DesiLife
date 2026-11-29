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
import com.desilife.app.engine.SpecialTalent
import com.desilife.app.ui.DesiLiveHubAction
import com.desilife.app.ui.DesiLiveStatPill
import com.desilife.app.ui.DesiPremiumFx
import com.desilife.app.ui.DesiSoundFX
import com.desilife.app.ui.DesiTheme
import com.desilife.app.ui.LiveAnimations
import com.desilife.app.ui.LiveRocketLaunchView
import kotlin.random.Random

object DesiSpaceAgency {

    private data class SpaceMission(
        val id: String,
        val emoji: String,
        val name: String,
        val rocket: String,
        val minRank: Int,
        val targetAltitudeKm: Int,
        val grantInr: Int,
        val fameReward: Int,
        val successBasePct: Int
    )

    private val MISSIONS = listOf(
        SpaceMission("pslv", "🛰️", "PSLV Commercial Satellite Array", "PSLV-XL", 1, 520, 3_50_000, 6, 86),
        SpaceMission("g1_vyommitra", "🤖", "Gaganyaan G1 (Vyommitra Test)", "HLVM3", 2, 400, 9_00_000, 12, 82),
        SpaceMission("chandrayaan", "🌕", "Chandrayaan Lunar South Pole Rover", "LVM3-M5", 2, 384_400, 16_00_000, 16, 78),
        SpaceMission("gaganyaan_crew", "👨‍🚀", "Gaganyaan Crewed Human Spaceflight", "HLVM3-Crewed", 3, 400, 32_00_000, 26, 76),
        SpaceMission("mangalyaan2", "🔴", "Mangalyaan-2 Mars Lander Mission", "Next-Gen NGLV", 4, 225_000, 60_00_000, 34, 72)
    )

    fun getRank(save: SharedPreferences): Int =
        save.getInt("kt_isro_rank", 0).coerceIn(0, 5)

    fun getRankTitle(rank: Int): String = when (rank) {
        1 -> "ISRO Junior Scientist"
        2 -> "ISRO Mission Engineer"
        3 -> "🚀 Gaganyaan Vyomanaut"
        4 -> "ISRO Flight Director"
        5 -> "🛰️ ISRO Chairman"
        else -> "Not Joined"
    }

    fun getAnnualSalary(rank: Int): Int = when (rank) {
        1 -> 12_00_000
        2 -> 22_00_000
        3 -> 38_00_000
        4 -> 55_00_000
        5 -> 85_00_000
        else -> 0
    }

    fun getSummary(save: SharedPreferences): String {
        val r = getRank(save)
        val launches = save.getInt("kt_isro_launches", 0)
        return if (r == 0) {
            "Join ISRO Sriharikota, fly Gaganyaan & launch LIVE 60fps rockets!"
        } else {
            "${getRankTitle(r)} • $launches Successful Mission(s)"
        }
    }

    fun openSpaceAgencyHub(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        if (engine.age < 20) {
            DesiTheme.showInfoSheet(activity, "🛰️ ISRO Space Odyssey", "ISRO Scientist & Vyomanaut selection opens at age 20!")
            return
        }

        val save = engine.save
        DesiTheme.showLiveActionHub(
            activity = activity,
            title = "🛰️ ISRO — SRIHARIKOTA SPACE HUB",
            subtitleProvider = {
                val r = getRank(save)
                val launches = save.getInt("kt_isro_launches", 0)
                if (r == 0) "Requires Smarts 70%+ or Undergraduate Degree • Launch Bharat into Orbit!"
                else "${getRankTitle(r)} • Missions Completed: $launches • Salary: ${DesiLifeProfile.formatInr(getAnnualSalary(r).toLong())}/yr"
            },
            statsProvider = {
                listOf(
                    DesiLiveStatPill("🛰️ Rank", "Lv ${getRank(save)}/5", DesiTheme.GOLD),
                    DesiLiveStatPill("🧠 Smarts", "${engine.intelligence}%", DesiTheme.STAT_SMARTS),
                    DesiLiveStatPill("🚀 Launches", "${save.getInt("kt_isro_launches", 0)}", DesiTheme.STAT_HAPPY)
                )
            },
            actionsProvider = {
                val r = getRank(save)
                val launchedYr = save.getBoolean("kt_isro_launched_year", false)
                val list = mutableListOf<DesiLiveHubAction>()

                if (r == 0) {
                    list.add(
                        DesiLiveHubAction(
                            "📝",
                            "Apply for ISRO Scientist Selection Exam",
                            "Needs Smarts 70%+ or College Degree (Coding talent gives bonus!)"
                        ) {
                            val qualified = engine.intelligence >= 70 || engine.degreeCompleted || engine.getTalent() == SpecialTalent.CODING
                            if (DesiWorldSync.hasCriminalRecord(save)) {
                                DesiSoundFX.alert()
                                "🚨 ISRO National Security Clearance Denied! Clear your criminal record at the High Court Hub first."
                            } else if (!qualified) {
                                DesiSoundFX.alert()
                                "⚠️ Boost Intelligence to 70%+ or complete a college degree to clear ISRO ICRB!"
                            } else {
                                save.edit().putInt("kt_isro_rank", 1).apply()
                                engine.applyDelta(
                                    fameDelta = 6,
                                    happinessDelta = 14,
                                    intelDelta = 4,
                                    logText = "🛰️ Cleared ISRO ICRB! Joined Satish Dhawan Space Centre, Sriharikota as Junior Scientist!",
                                    celebrate = "WELCOME TO ISRO!"
                                )
                                onShellSync()
                                "🎉 Selected into ISRO! Ready for your first PSLV mission!"
                            }
                        }
                    )
                } else {
                    // Centrifuge & Zero-G Astronaut Training
                    list.add(
                        DesiLiveHubAction("🏋️", "Zero-G Vyomanaut & Centrifuge Training (Free)", "Health +5%, Smarts +4%, boosts launch reliability!") {
                            engine.applyDelta(
                                healthDelta = 5,
                                intelDelta = 4,
                                stressDelta = 2,
                                logText = "🚀 Completed high-G centrifuge and orbital docking simulation at Bengaluru HSFC."
                            )
                            onShellSync()
                            "🚀 Flight readiness sharpened! Health +5%, Smarts +4%."
                        }
                    )

                    if (r < 5) {
                        val reqLaunches = r
                        list.add(
                            DesiLiveHubAction(
                                "⭐",
                                "Apply for Promotion → ${getRankTitle(r + 1)}",
                                "Needs $reqLaunches+ Successful Missions & Smarts ${(65 + r * 6).coerceAtMost(95)}%+"
                            ) {
                                val launches = save.getInt("kt_isro_launches", 0)
                                val reqIntel = (65 + r * 6).coerceAtMost(95)
                                if (launches < reqLaunches || engine.intelligence < reqIntel) {
                                    DesiSoundFX.alert()
                                    "⚠️ Need $reqLaunches mission(s) & $reqIntel%+ Smarts for ${getRankTitle(r + 1)}."
                                } else {
                                    val next = r + 1
                                    save.edit().putInt("kt_isro_rank", next).apply()
                                    engine.applyDelta(
                                        fameDelta = 10,
                                        happinessDelta = 14,
                                        logText = "🛰️ Promoted at ISRO to ${getRankTitle(next)}!",
                                        celebrate = getRankTitle(next).uppercase()
                                    )
                                    onShellSync()
                                    "⭐ Promoted to ${getRankTitle(next)}!"
                                }
                            }
                        )
                    }

                    // Missions
                    MISSIONS.forEach { m ->
                        val unlocked = r >= m.minRank
                        val sub = when {
                            !unlocked -> "🔒 Unlocks at ${getRankTitle(m.minRank)}"
                            launchedYr -> "⏳ Launch pad refurbishing — next window next year!"
                            else -> "Vehicle: ${m.rocket} • Grant: ${DesiLifeProfile.formatInr(m.grantInr.toLong())} • Fame +${m.fameReward}"
                        }
                        list.add(
                            DesiLiveHubAction(m.emoji, "LAUNCH: ${m.name}", sub) {
                                when {
                                    !unlocked -> {
                                        DesiSoundFX.alert()
                                        "🔒 Reach ${getRankTitle(m.minRank)} to command ${m.name}."
                                    }
                                    launchedYr -> {
                                        DesiSoundFX.alert()
                                        "⏳ Already launched a major mission this year. Age up!"
                                    }
                                    else -> {
                                        launchLiveRocketModal(activity, engine, m, onShellSync)
                                        "🚀 T-Minus countdown live at Sriharikota Launch Pad 2!"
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

    private fun launchLiveRocketModal(
        activity: Activity,
        engine: DesiEngine,
        mission: SpaceMission,
        onShellSync: () -> Unit
    ) {
        val save = engine.save
        save.edit().putBoolean("kt_isro_launched_year", true).apply()

        val successChance = (
            mission.successBasePct +
                ((engine.intelligence - 70) / 3) +
                (if (engine.getTalent() == SpecialTalent.CODING) 8 else 0) +
                (if (DesiAstrologyHub.getActiveBuff(save) == "VIDYA") 10 else 0)
            ).coerceIn(55, 99)
        val missionSuccess = Random.nextInt(100) < successChance

        val dialog = Dialog(activity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val rocketView = LiveRocketLaunchView(activity, mission.rocket, mission.targetAltitudeKm)
        lateinit var statusText: TextView
        lateinit var closeBtn: TextView

        val card = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            background = DesiTheme.rounded(DesiTheme.BG_SURFACE, 24, activity, strokeColor = DesiTheme.GOLD, strokeDp = 2)
            setPadding(DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 18), DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 18))

            addView(DesiTheme.pill(activity, "🛰️ SRIHARIKOTA MISSION CONTROL", DesiTheme.BG_CARD_ALT, DesiTheme.GOLD, strokeColor = DesiTheme.BORDER_GOLD))
            addView(DesiTheme.label(activity, mission.name.uppercase(), 16f, DesiTheme.TEXT_PRIMARY, bold = true, gravity = Gravity.CENTER).apply {
                setPadding(0, DesiTheme.dp(activity, 8), 0, DesiTheme.dp(activity, 8))
            })

            addView(rocketView, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                DesiTheme.dp(activity, 240)
            ).apply { setMargins(0, 0, 0, DesiTheme.dp(activity, 10)) })

            statusText = DesiTheme.label(activity, "🔥 Main Cryogenic Engine Ignition...", 13.5f, DesiTheme.GOLD, bold = true, gravity = Gravity.CENTER).apply {
                setPadding(0, 0, 0, DesiTheme.dp(activity, 14))
            }
            addView(statusText)

            closeBtn = DesiTheme.primaryButton(activity, "🚀  FLIGHT IN PROGRESS...") {}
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

        rocketView.startLaunch(missionSuccess) {
            if (missionSuccess) {
                DesiSoundFX.celebrate()
                LiveAnimations.hapticCelebrate(rocketView)
                statusText.text = "🇮🇳 ORBIT INSERTION NOMINAL! ${mission.name} SUCCEEDED!"
                statusText.setTextColor(DesiTheme.STAT_HAPPY)
            } else {
                DesiSoundFX.alert()
                statusText.text = "⚠️ STAGE ANOMALY — Crew Escape System deployed safely!"
                statusText.setTextColor(DesiTheme.STAT_HEALTH)
            }
            closeBtn.isEnabled = true
            closeBtn.alpha = 1f
            closeBtn.text = if (missionSuccess) "🏆  COLLECT GRANT & CELEBRATE" else "RETURN TO CONTROL ROOM"
            closeBtn.setOnClickListener {
                dialog.dismiss()
                if (missionSuccess) {
                    save.edit().putInt("kt_isro_launches", save.getInt("kt_isro_launches", 0) + 1).apply()
                    DesiWorldSync.pushBreakingHeadline(save, "🛰️ HISTORIC ISRO LAUNCH: ${engine.playerName.uppercase()} COMMANDED ${mission.name.uppercase()} TO ORBIT!")
                    engine.applyDelta(
                        cashDelta = mission.grantInr,
                        fameDelta = mission.fameReward,
                        intelDelta = 4,
                        happinessDelta = 15,
                        karmaDelta = 6,
                        logText = "🚀 ISRO MISSION SUCCESS! Commanded ${mission.name} (${mission.rocket})! Award: ${DesiLifeProfile.formatInr(mission.grantInr.toLong())}.",
                        celebrate = "🇮🇳 JAI VIGYAN!"
                    )
                } else {
                    engine.applyDelta(
                        intelDelta = 3,
                        stressDelta = 8,
                        happinessDelta = -4,
                        logText = "🛰️ ${mission.name} aborted safely via Crew Escape System — valuable telemetry logged (+3 Smarts)."
                    )
                }
                onShellSync()
            }
        }
    }

    fun onAnnualUpdate(engine: DesiEngine) {
        val save = engine.save
        save.edit().putBoolean("kt_isro_launched_year", false).apply()
        val r = getRank(save)
        if (r <= 0) return
        val sal = getAnnualSalary(r)
        engine.money = (engine.money.toLong() + sal).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
        engine.addLifeEvent("🛰️ ISRO annual salary credited (${getRankTitle(r)}): +${DesiLifeProfile.formatInr(sal.toLong())}.")
    }
}
