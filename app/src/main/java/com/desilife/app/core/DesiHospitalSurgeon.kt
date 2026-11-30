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
import com.desilife.app.ui.DesiLiveHubAction
import com.desilife.app.ui.DesiLiveStatPill
import com.desilife.app.ui.DesiPremiumFx
import com.desilife.app.ui.DesiSoundFX
import com.desilife.app.ui.DesiTheme
import com.desilife.app.ui.LiveAnimations
import com.desilife.app.ui.TimingMeterView
import kotlin.math.abs

object DesiHospitalSurgeon {

    private data class ErCase(
        val id: String,
        val emoji: String,
        val title: String,
        val feeInr: Int,
        val speed: Float,
        val karmaGain: Int,
        val minIntel: Int
    )

    private val CASES = listOf(
        ErCase("trauma", "🚑", "Highway Trauma & Fracture Stabilization", 65_000, 0.023f, 10, 55),
        ErCase("cardiac", "❤️", "Emergency Angioplasty & Stent Implant", 1_60_000, 0.027f, 14, 68),
        ErCase("neuro", "🧠", "Micro-Neurosurgery Clot Extraction", 3_80_000, 0.032f, 18, 78),
        ErCase("transplant", "🫀", "Critical Organ Transplant Marathon", 7_50_000, 0.035f, 24, 85)
    )

    fun getLivesSaved(save: SharedPreferences): Int =
        save.getInt("kt_er_saved", 0).coerceAtLeast(0)

    fun getMedicalRankTitle(save: SharedPreferences): String {
        val saved = getLivesSaved(save)
        return when {
            saved >= 12 -> "🩺 Padma Chief Surgeon"
            saved >= 6 -> "❤️ Senior Consultant Surgeon"
            saved >= 2 -> "🏥 Attending ER Surgeon"
            else -> "Medical Resident"
        }
    }

    fun getSummary(save: SharedPreferences): String {
        val saved = getLivesSaved(save)
        return if (saved == 0) "60fps ER Surgery Mini-Game, Rural Medical Camps & Lifesaving Fees!"
        else "${getMedicalRankTitle(save)} • ❤️ $saved Life(s) Saved"
    }

    fun openEmergencySurgeonHub(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        if (!DesiWorldSync.guardFreeCitizen(activity, engine, "Emergency Room & Surgery Wing")) return
        if (engine.age < 21) {
            DesiTheme.showInfoSheet(activity, "🩺 ER & Surgery Wing", "Hospital surgical shifts unlock at age 21!")
            return
        }

        val save = engine.save
        DesiTheme.showLiveActionHub(
            activity = activity,
            title = "🩺 EMERGENCY ROOM & SURGERY WING",
            subtitleProvider = {
                "${getMedicalRankTitle(save)} • Lives Saved: ${getLivesSaved(save)} • ER Shifts yr: ${save.getInt("kt_er_shifts_yr", 0)}/2"
            },
            statsProvider = {
                listOf(
                    DesiLiveStatPill("❤️ Saved", "${getLivesSaved(save)}", DesiTheme.STAT_HAPPY),
                    DesiLiveStatPill("🧠 Smarts", "${engine.intelligence}%", DesiTheme.STAT_SMARTS),
                    DesiLiveStatPill("🪷 Karma", "${engine.getKarma()}%", DesiTheme.GOLD)
                )
            },
            actionsProvider = {
                val shiftsYr = save.getInt("kt_er_shifts_yr", 0)
                val list = mutableListOf<DesiLiveHubAction>()

                list.add(
                    DesiLiveHubAction(
                        "🚐",
                        "Run Free Rural Mobile Health Camp (₹15,000)",
                        if (save.getBoolean("kt_er_camp_yr", false)) "⏳ Already organized this year's rural health camp"
                        else "Karma +16%, Fame +6%, Happiness +10%!"
                    ) {
                        when {
                            save.getBoolean("kt_er_camp_yr", false) -> {
                                DesiSoundFX.alert()
                                "⏳ Already led a rural health camp this year. Age up!"
                            }
                            engine.money < 15_000 -> {
                                DesiSoundFX.alert()
                                "⚠️ Medicines & mobile diagnostic kits cost ₹15,000 cash."
                            }
                            else -> {
                                save.edit().putBoolean("kt_er_camp_yr", true).apply()
                                engine.applyDelta(
                                    cashDelta = -15_000,
                                    karmaDelta = 16,
                                    fameDelta = 6,
                                    happinessDelta = 10,
                                    logText = "🚐 Led a free rural mobile health & cataract camp for 400+ villagers!"
                                )
                                onShellSync()
                                "🪷 Hundreds of villagers blessed you! Karma +16%, Fame +6%."
                            }
                        }
                    }
                )

                CASES.forEach { c ->
                    val unlocked = engine.intelligence >= c.minIntel || engine.degreeCompleted
                    val sub = when {
                        !unlocked -> "🔒 Requires Smarts ${c.minIntel}%+ or Undergraduate Degree"
                        shiftsYr >= 2 -> "⏳ Max 2 critical ER operations per year — age up!"
                        else -> "60fps Surgical Pulse Lock • Honorarium: ${DesiLifeProfile.formatInr(c.feeInr.toLong())} • Karma +${c.karmaGain}"
                    }
                    list.add(
                        DesiLiveHubAction(c.emoji, "OPERATE: ${c.title}", sub) {
                            when {
                                !unlocked -> {
                                    DesiSoundFX.alert()
                                    "🔒 Boost Intelligence to ${c.minIntel}%+ or earn a College Degree first!"
                                }
                                shiftsYr >= 2 -> {
                                    DesiSoundFX.alert()
                                    "⏳ Surgical roster full (2/2 operations this year). Age up!"
                                }
                                else -> {
                                    launchSurgeryMiniGame(activity, engine, c, onShellSync)
                                    "🩺 Scrubbing into Operation Theatre 1..."
                                }
                            }
                        }
                    )
                }

                list
            },
            onClose = { onShellSync() }
        )
    }

    private fun launchSurgeryMiniGame(
        activity: Activity,
        engine: DesiEngine,
        erCase: ErCase,
        onShellSync: () -> Unit
    ) {
        val save = engine.save
        val dialog = Dialog(activity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val intelBonus = (1.0f - (engine.intelligence - 50).coerceAtLeast(0) * 0.004f).coerceAtLeast(0.75f)
        val meter = TimingMeterView(activity, erCase.speed * intelBonus)
        var locked = false
        lateinit var msgView: TextView
        lateinit var btn: TextView

        val card = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            background = DesiTheme.rounded(DesiTheme.BG_SURFACE, 24, activity, strokeColor = DesiTheme.STAT_HAPPY, strokeDp = 2)
            setPadding(DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 18), DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 18))

            addView(DesiTheme.pill(activity, "🩺 EMERGENCY OPERATION THEATRE", DesiTheme.BG_CARD_ALT, DesiTheme.STAT_HAPPY, strokeColor = DesiTheme.BORDER_GOLD))
            addView(DesiTheme.label(activity, erCase.title.uppercase(), 15f, DesiTheme.TEXT_PRIMARY, bold = true).apply {
                setPadding(0, DesiTheme.dp(activity, 10), 0, DesiTheme.dp(activity, 4))
            })
            msgView = DesiTheme.label(
                activity,
                "Lock the surgical laser inside the GOLD or GREEN heartbeat window to save the patient!",
                12.5f,
                DesiTheme.TEXT_SECONDARY
            ).apply { setPadding(0, 0, 0, DesiTheme.dp(activity, 14)) }
            addView(msgView)

            addView(meter, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                DesiTheme.dp(activity, 46)
            ).apply { setMargins(0, 0, 0, DesiTheme.dp(activity, 16)) })

            btn = DesiTheme.primaryButton(activity, "🩺  COMPLETE PRECISION SUTURE!") {
                LiveAnimations.hapticTick(this)
                if (locked) {
                    dialog.dismiss()
                    onShellSync()
                    return@primaryButton
                }
                locked = true
                save.edit().putInt("kt_er_shifts_yr", save.getInt("kt_er_shifts_yr", 0) + 1).apply()
                val dist = abs(meter.stop() - 0.5f)
                if (dist <= 0.22f) {
                    val savedNow = getLivesSaved(save) + 1
                    save.edit().putInt("kt_er_saved", savedNow).apply()
                    if (savedNow == 10) {
                        DesiWorldSync.pushBreakingHeadline(
                            save,
                            "🩺 MEDICAL HERO: DR. ${engine.playerName.uppercase()} SAVES 10TH CRITICAL PATIENT IN ER!"
                        )
                    }
                    DesiSoundFX.celebrate()
                    engine.applyDelta(
                        cashDelta = erCase.feeInr,
                        karmaDelta = erCase.karmaGain,
                        intelDelta = 3,
                        fameDelta = 5,
                        happinessDelta = 12,
                        logText = "🩺 Saved a critical patient via ${erCase.title}! Fee: +${DesiLifeProfile.formatInr(erCase.feeInr.toLong())} (Total Saved: $savedNow).",
                        celebrate = "LIFE SAVED!"
                    )
                    msgView.text = "❤️ PATIENT STABILISED! Fee: +${DesiLifeProfile.formatInr(erCase.feeInr.toLong())} • Karma +${erCase.karmaGain}!"
                    msgView.setTextColor(DesiTheme.GOLD)
                } else {
                    DesiSoundFX.alert()
                    engine.applyDelta(
                        stressDelta = 12,
                        happinessDelta = -6,
                        logText = "⚠️ Critical complications during ${erCase.title} — senior team took over ICU stabilization."
                    )
                    msgView.text = "⚠️ Complications in OT! Senior ICU team stepped in (Stress +12%)."
                    msgView.setTextColor(DesiTheme.STAT_HEALTH)
                }
                btn.text = "EXIT OT"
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

    fun onAnnualReset(engine: DesiEngine) {
        engine.save.edit()
            .putInt("kt_er_shifts_yr", 0)
            .putBoolean("kt_er_camp_yr", false)
            .apply()
    }
}
