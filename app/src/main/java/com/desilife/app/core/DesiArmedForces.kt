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
import com.desilife.app.ui.TimingMeterView
import kotlin.math.abs

object DesiArmedForces {

    private data class BranchDef(
        val id: String,
        val emoji: String,
        val name: String,
        val academy: String,
        val ranks: List<String>
    )

    private data class DefenceOp(
        val id: String,
        val emoji: String,
        val title: String,
        val minRank: Int,
        val grantInr: Int,
        val speed: Float,
        val medalName: String
    )

    private val BRANCHES = listOf(
        BranchDef(
            "ARMY", "🪖", "Indian Army (Infantry & Para SF)", "IMA Dehradun / NDA Khadakwasla",
            listOf("Lieutenant", "Captain", "Major", "Colonel", "Major General", "🇮🇳 Chief of Army Staff (General)")
        ),
        BranchDef(
            "IAF", "✈️", "Indian Air Force (Tejas / Rafale Wing)", "Air Force Academy, Dundigal",
            listOf("Flying Officer", "Flight Lieutenant", "Squadron Leader", "Group Captain", "Air Vice Marshal", "🇮🇳 Air Chief Marshal")
        ),
        BranchDef(
            "NAVY", "⚓", "Indian Navy (INS Vikrant Fleet)", "Indian Naval Academy, Ezhimala",
            listOf("Sub-Lieutenant", "Lieutenant (Navy)", "Lieutenant Commander", "Captain (IN)", "Rear Admiral", "🇮🇳 Chief of Naval Staff (Admiral)")
        )
    )

    private val OPS = listOf(
        DefenceOp("patrol", "🏔️", "Siachen High-Altitude Border Patrol", 1, 1_50_000, 0.024f, "Sena / Vayu / Nao Sena Medal"),
        DefenceOp("maritime", "🚢", "Arabian Sea Anti-Piracy Fleet Escort", 2, 3_50_000, 0.027f, "Shaurya Chakra"),
        DefenceOp("scramble", "🚀", "Supersonic Airspace Radar Scramble", 3, 7_50_000, 0.031f, "Maha Vir Chakra"),
        DefenceOp("paracommando", "🇮🇳", "Joint Tri-Services Special Counter-Op", 4, 18_00_000, 0.035f, "🇮🇳 Param Vir Chakra")
    )

    fun hasEnlisted(save: SharedPreferences): Boolean =
        !(save.getString("kt_def_branch", "") ?: "").isEmpty()

    fun getBranchId(save: SharedPreferences): String =
        save.getString("kt_def_branch", "") ?: ""

    fun getBranchName(save: SharedPreferences): String =
        BRANCHES.firstOrNull { it.id == getBranchId(save) }?.name ?: "Indian Armed Forces"

    fun getRank(save: SharedPreferences): Int =
        save.getInt("kt_def_rank", 0).coerceIn(0, 6)

    fun getRankTitle(save: SharedPreferences): String {
        val r = getRank(save)
        if (r <= 0) return "Civilian"
        val br = BRANCHES.firstOrNull { it.id == getBranchId(save) } ?: BRANCHES.first()
        return br.ranks.getOrElse(r - 1) { br.ranks.first() }
    }

    fun getMedals(save: SharedPreferences): Int =
        save.getInt("kt_def_medals", 0).coerceAtLeast(0)

    fun hasParamVirChakra(save: SharedPreferences): Boolean =
        save.getBoolean("kt_def_pvc", false)

    fun getAnnualPay(rank: Int): Int = when (rank) {
        1 -> 12_00_000
        2 -> 18_00_000
        3 -> 28_00_000
        4 -> 42_00_000
        5 -> 65_00_000
        6 -> 95_00_000
        else -> 0
    }

    fun getSummary(save: SharedPreferences): String {
        if (!hasEnlisted(save)) return "NDA / IMA / IAF / Navy • 60fps Tactical Ops & Param Vir Chakra!"
        return "${getRankTitle(save)} • 🎖️ ${getMedals(save)} Medal(s)"
    }

    fun openDefenceAcademyHub(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        if (!DesiWorldSync.guardFreeCitizen(activity, engine, "Indian Armed Forces Command")) return
        if (engine.age < 18) {
            DesiTheme.showInfoSheet(activity, "🎖️ Indian Armed Forces", "NDA / CDS officer commissioning opens at age 18!")
            return
        }

        val save = engine.save
        if (!hasEnlisted(save)) {
            val choices = BRANCHES.map { br ->
                DesiDialogChoice(br.emoji, "Join ${br.name}", "${br.academy} • Needs Clean Record & Health 65%+") {
                    when {
                        DesiWorldSync.hasCriminalRecord(save) -> {
                            DesiSoundFX.alert()
                            DesiTheme.showInfoSheet(activity, "🚨 Clearance Denied", "SSB Defence verification requires a clean legal record. Clear your record at the High Court Hub first.")
                        }
                        engine.health < 65 -> {
                            DesiSoundFX.alert()
                            DesiTheme.showInfoSheet(activity, "Medical Standards", "SSB Physical & Medical board requires at least 65% Health.")
                        }
                        else -> {
                            save.edit()
                                .putString("kt_def_branch", br.id)
                                .putInt("kt_def_rank", 1)
                                .putInt("kt_def_ops_done", 0)
                                .putInt("kt_def_medals", 0)
                                .putInt("kt_def_years", 0)
                                .apply()
                            engine.applyDelta(
                                healthDelta = 6,
                                fameDelta = 6,
                                karmaDelta = 10,
                                happinessDelta = 14,
                                logText = "🎖️ Cleared SSB & commissioned into ${br.name} as ${br.ranks.first()}!",
                                celebrate = "JAI HIND! COMMISSIONED!"
                            )
                            onShellSync()
                            openDefenceAcademyHub(activity, engine, onShellSync)
                        }
                    }
                }
            }
            DesiTheme.showChoiceSheet(
                activity,
                "🎖️ INDIAN ARMED FORCES — SSB COMMISSION",
                "Choose your Tri-Services branch (Army, Air Force or Navy) to serve Bharat!",
                choices
            )
            return
        }

        DesiTheme.showLiveActionHub(
            activity = activity,
            title = "🎖️ ${getBranchName(save).uppercase()}",
            subtitleProvider = {
                val r = getRank(save)
                "${getRankTitle(save)} • Service: ${save.getInt("kt_def_years", 0)}y • Ops: ${save.getInt("kt_def_ops_done", 0)} • 🎖️ ${getMedals(save)} Medals"
            },
            statsProvider = {
                val r = getRank(save)
                listOf(
                    DesiLiveStatPill("🎖️ Rank", "Lv $r/6", DesiTheme.GOLD),
                    DesiLiveStatPill("🏅 Medals", "${getMedals(save)}", DesiTheme.STAT_HAPPY),
                    DesiLiveStatPill("💰 Pay/yr", DesiLifeProfile.formatInr(getAnnualPay(r).toLong()), DesiTheme.STAT_SMARTS)
                )
            },
            actionsProvider = {
                val r = getRank(save)
                val opsYr = save.getInt("kt_def_ops_yr", 0)
                val drillsYr = save.getInt("kt_def_drills_yr", 0)
                val list = mutableListOf<DesiLiveHubAction>()

                list.add(
                    DesiLiveHubAction(
                        "🏃",
                        "Commando Obstacle Drill & Tactical Briefing (Free)",
                        if (drillsYr >= 2) "⏳ Already completed 2 tactical drills this year"
                        else "Health +6%, Smarts +3%, Karma +4%, boosts combat readiness!"
                    ) {
                        if (drillsYr >= 2) {
                            DesiSoundFX.alert()
                            "⏳ Completed 2 tactical drills this year. Age up!"
                        } else {
                            save.edit().putInt("kt_def_drills_yr", drillsYr + 1).apply()
                            engine.applyDelta(
                                healthDelta = 6,
                                intelDelta = 3,
                                karmaDelta = 4,
                                stressDelta = -5,
                                logText = "🏃 Completed intense Tri-Services obstacle & tactical command drill."
                            )
                            onShellSync()
                            "💪 Combat readiness razor-sharp! Health +6%, Smarts +3%."
                        }
                    }
                )

                if (r < 6) {
                    val reqOps = r * 2
                    val br = BRANCHES.firstOrNull { it.id == getBranchId(save) } ?: BRANCHES.first()
                    val nextTitle = br.ranks.getOrElse(r) { "Chief of Staff" }
                    list.add(
                        DesiLiveHubAction(
                            "⭐",
                            "Defence Promotion Board → $nextTitle",
                            "Requires $reqOps+ Successful Ops & Health 65%+"
                        ) {
                            val done = save.getInt("kt_def_ops_done", 0)
                            if (done < reqOps || engine.health < 65) {
                                DesiSoundFX.alert()
                                "⚠️ Need $reqOps completed ops & 65%+ Health for promotion to $nextTitle."
                            } else {
                                val next = r + 1
                                save.edit().putInt("kt_def_rank", next).apply()
                                if (next == 6) {
                                    DesiWorldSync.pushBreakingHeadline(
                                        save,
                                        "🇮🇳 HISTORIC HONOUR: ${engine.playerName.uppercase()} APPOINTED ${nextTitle.uppercase()}!"
                                    )
                                }
                                engine.applyDelta(
                                    fameDelta = if (next == 6) 20 else 7,
                                    karmaDelta = 10,
                                    happinessDelta = 15,
                                    logText = "⭐ Promoted in ${getBranchName(save)} to $nextTitle!",
                                    celebrate = if (next == 6) "🇮🇳 CHIEF OF STAFF!" else "PROMOTED!"
                                )
                                onShellSync()
                                "🎖️ Salute! Promoted to $nextTitle!"
                            }
                        }
                    )
                }

                OPS.forEach { op ->
                    val unlocked = r >= op.minRank
                    val sub = when {
                        !unlocked -> "🔒 Unlocks at Officer Rank Lv ${op.minRank}+"
                        opsYr >= 2 -> "⏳ Max 2 active deployments per year — age up!"
                        else -> "60fps Radar Lock • Gallantry: ${op.medalName} • Grant: ${DesiLifeProfile.formatInr(op.grantInr.toLong())}"
                    }
                    list.add(
                        DesiLiveHubAction(op.emoji, "DEPLOY: ${op.title}", sub) {
                            when {
                                !unlocked -> {
                                    DesiSoundFX.alert()
                                    "🔒 Reach Officer Rank Lv ${op.minRank}+ to lead ${op.title}."
                                }
                                opsYr >= 2 -> {
                                    DesiSoundFX.alert()
                                    "⏳ Already completed 2 deployments this year. Age up!"
                                }
                                engine.health < 40 -> {
                                    DesiSoundFX.alert()
                                    "🏥 Military medical board requires 40%+ Health before deployment!"
                                }
                                else -> {
                                    launchTacticalDefenceOp(activity, engine, op, onShellSync)
                                    "🎖️ Deploying for ${op.title}..."
                                }
                            }
                        }
                    )
                }

                list.add(
                    DesiLiveHubAction("🇮🇳", "Honourable Discharge & Veteran Pension", "Retire from active duty with lifetime veteran respect") {
                        val yrs = save.getInt("kt_def_years", 0)
                        val pension = (getAnnualPay(r) * 0.40).toInt().coerceAtLeast(3_00_000)
                        save.edit()
                            .putString("kt_def_branch", "")
                            .putInt("kt_def_rank", 0)
                            .putInt("kt_def_veteran_pension", if (yrs >= 3) pension else 0)
                            .apply()
                        engine.applyDelta(
                            karmaDelta = 10,
                            happinessDelta = 8,
                            stressDelta = -12,
                            logText = "🇮🇳 Took honourable discharge from ${getBranchName(save)} after $yrs year(s) of service!"
                        )
                        onShellSync()
                        if (yrs >= 3) "🇮🇳 Discharged with honours! Veteran Pension: ${DesiLifeProfile.formatInr(pension.toLong())}/yr."
                        else "🇮🇳 Honourably discharged back to civilian life!"
                    }
                )

                list
            },
            onClose = { onShellSync() }
        )
    }

    private fun launchTacticalDefenceOp(
        activity: Activity,
        engine: DesiEngine,
        op: DefenceOp,
        onShellSync: () -> Unit
    ) {
        val save = engine.save
        val dialog = Dialog(activity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val meter = TimingMeterView(activity, op.speed)
        var locked = false
        lateinit var msgView: TextView
        lateinit var btn: TextView

        val card = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            background = DesiTheme.rounded(DesiTheme.BG_SURFACE, 24, activity, strokeColor = DesiTheme.GOLD, strokeDp = 2)
            setPadding(DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 18), DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 18))

            addView(DesiTheme.pill(activity, "🎖️ LIVE TACTICAL INTERCEPT", DesiTheme.BG_CARD_ALT, DesiTheme.GOLD, strokeColor = DesiTheme.BORDER_GOLD))
            addView(DesiTheme.label(activity, op.title.uppercase(), 15f, DesiTheme.TEXT_PRIMARY, bold = true).apply {
                setPadding(0, DesiTheme.dp(activity, 10), 0, DesiTheme.dp(activity, 4))
            })
            msgView = DesiTheme.label(
                activity,
                "Lock the tactical radar beam inside the GOLD or GREEN zone to neutralize the threat cleanly!",
                12.5f,
                DesiTheme.TEXT_SECONDARY
            ).apply { setPadding(0, 0, 0, DesiTheme.dp(activity, 14)) }
            addView(msgView)

            addView(meter, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                DesiTheme.dp(activity, 46)
            ).apply { setMargins(0, 0, 0, DesiTheme.dp(activity, 16)) })

            btn = DesiTheme.primaryButton(activity, "🎯  EXECUTE TACTICAL LOCK!") {
                LiveAnimations.hapticTick(this)
                if (locked) {
                    dialog.dismiss()
                    onShellSync()
                    return@primaryButton
                }
                locked = true
                save.edit().putInt("kt_def_ops_yr", save.getInt("kt_def_ops_yr", 0) + 1).apply()
                val dist = abs(meter.stop() - 0.5f)
                if (dist <= 0.21f) {
                    val heroic = dist <= 0.075f
                    val grant = if (heroic) (op.grantInr * 1.4).toInt() else op.grantInr
                    val ed = save.edit()
                        .putInt("kt_def_ops_done", save.getInt("kt_def_ops_done", 0) + 1)
                    if (heroic || op.minRank >= 3) {
                        ed.putInt("kt_def_medals", getMedals(save) + 1)
                    }
                    if (op.id == "paracommando" && heroic) {
                        ed.putBoolean("kt_def_pvc", true)
                        DesiWorldSync.pushBreakingHeadline(
                            save,
                            "🇮🇳 REPUBLIC DAY HONOUR: ${engine.playerName.uppercase()} AWARDED THE PARAM VIR CHAKRA!"
                        )
                    }
                    ed.apply()
                    DesiSoundFX.celebrate()
                    engine.applyDelta(
                        cashDelta = grant,
                        fameDelta = if (heroic) 12 else 5,
                        karmaDelta = 12,
                        happinessDelta = 12,
                        healthDelta = -4,
                        logText = "🎖️ Mission Accomplished: ${op.title}! Awarded ${if (heroic) op.medalName else "Commendation"} & ${DesiLifeProfile.formatInr(grant.toLong())}!",
                        celebrate = if (heroic) op.medalName else "MISSION ACCOMPLISHED!"
                    )
                    msgView.text = "🇮🇳 TARGET NEUTRALISED! ${if (heroic) "Awarded ${op.medalName}!" else "Clean tactical op!"} +${DesiLifeProfile.formatInr(grant.toLong())}."
                    msgView.setTextColor(DesiTheme.GOLD)
                } else {
                    DesiSoundFX.alert()
                    engine.applyDelta(
                        healthDelta = -16,
                        stressDelta = 14,
                        happinessDelta = -5,
                        logText = "⚠️ Took shrapnel injury during ${op.title} — evacuated safely to Base Hospital (Health -16%)."
                    )
                    msgView.text = "⚠️ AMBUSH! Evacuated safely to Base Hospital (Health -16%). Visit Hospital to recover!"
                    msgView.setTextColor(DesiTheme.STAT_HEALTH)
                }
                btn.text = "RETURN TO BASE"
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
            .putInt("kt_def_ops_yr", 0)
            .putInt("kt_def_drills_yr", 0)
            .apply()

        val r = getRank(save)
        if (r > 0 && !DesiWorldSync.isJailed(save)) {
            val pay = getAnnualPay(r)
            save.edit().putInt("kt_def_years", save.getInt("kt_def_years", 0) + 1).apply()
            engine.money = (engine.money.toLong() + pay).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
            engine.addLifeEvent("🎖️ Armed Forces pay credited (${getRankTitle(save)}): +${DesiLifeProfile.formatInr(pay.toLong())}.")
        } else {
            val vetPension = save.getInt("kt_def_veteran_pension", 0)
            if (vetPension > 0) {
                engine.money = (engine.money.toLong() + vetPension).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
                engine.addLifeEvent("🇮🇳 Armed Forces Veteran Pension credited: +${DesiLifeProfile.formatInr(vetPension.toLong())}.")
            }
        }
    }
}
