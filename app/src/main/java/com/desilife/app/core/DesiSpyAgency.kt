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
import com.desilife.app.ui.TimingMeterView
import kotlin.math.abs

object DesiSpyAgency {

    private data class CovertOp(
        val id: String,
        val emoji: String,
        val name: String,
        val minRank: Int,
        val rewardInr: Int,
        val speed: Float,
        val coverRisk: Int
    )

    private val OPS = listOf(
        CovertOp("cipher", "📡", "Intercept Encrypted Border Signal", 1, 2_20_000, 0.025f, 12),
        CovertOp("mole", "🕶️", "Expose Double Agent in Syndicate", 2, 5_50_000, 0.029f, 18),
        CovertOp("cyber", "💻", "Neutralise Offshore Financial Cyber-Ring", 3, 12_00_000, 0.032f, 22),
        CovertOp("extraction", "🚁", "High-Altitude Asset Extraction Op", 4, 28_00_000, 0.036f, 28)
    )

    fun getRank(save: SharedPreferences): Int =
        save.getInt("kt_raw_rank", 0).coerceIn(0, 5)

    fun getRankTitle(rank: Int): String = when (rank) {
        1 -> "RAW Field Operative"
        2 -> "Covert Station Chief"
        3 -> "Double-Agent Handler"
        4 -> "RAW Joint Director"
        5 -> "🕵️ RAW Director-General"
        else -> "Civilian"
    }

    fun getAnnualStipend(rank: Int): Int = when (rank) {
        1 -> 14_00_000
        2 -> 24_00_000
        3 -> 38_00_000
        4 -> 58_00_000
        5 -> 92_00_000
        else -> 0
    }

    fun getCoverIntegrity(save: SharedPreferences): Int =
        save.getInt("kt_raw_cover", 100).coerceIn(0, 100)

    fun getSummary(save: SharedPreferences): String {
        val r = getRank(save)
        val ops = save.getInt("kt_raw_ops_done", 0)
        return if (r == 0) {
            "Join India's RAW Secret Agency • 60fps Cipher Lock Covert Ops!"
        } else {
            "${getRankTitle(r)} • $ops Op(s) • Cover: ${getCoverIntegrity(save)}%"
        }
    }

    fun openSpyAgencyHub(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        if (!DesiWorldSync.guardFreeCitizen(activity, engine, "RAW Secret Intelligence HQ")) return
        if (engine.age < 21) {
            DesiTheme.showInfoSheet(activity, "🕵️ RAW Secret Agency", "Covert intelligence recruitment opens at age 21!")
            return
        }

        val save = engine.save
        DesiTheme.showLiveActionHub(
            activity = activity,
            title = "🕵️ R&AW — COVERT INTELLIGENCE HQ",
            subtitleProvider = {
                val r = getRank(save)
                if (r == 0) "Top-Secret Recruitment • Needs Clean Legal Record, Smarts 68%+ & Health 60%+"
                else "${getRankTitle(r)} • Missions Cleared: ${save.getInt("kt_raw_ops_done", 0)} • Cover: ${getCoverIntegrity(save)}%"
            },
            statsProvider = {
                val r = getRank(save)
                val cov = getCoverIntegrity(save)
                listOf(
                    DesiLiveStatPill("🕵️ Rank", "Lv $r/5", DesiTheme.GOLD),
                    DesiLiveStatPill("🎭 Cover", "$cov%", if (cov >= 60) DesiTheme.STAT_HAPPY else DesiTheme.STAT_HEALTH),
                    DesiLiveStatPill("💰 Stipend", if (r > 0) DesiLifeProfile.formatInr(getAnnualStipend(r).toLong()) else "₹0", DesiTheme.STAT_SMARTS)
                )
            },
            actionsProvider = {
                val r = getRank(save)
                val cov = getCoverIntegrity(save)
                val opsYr = save.getInt("kt_raw_ops_year", 0)
                val list = mutableListOf<DesiLiveHubAction>()

                if (r == 0) {
                    list.add(
                        DesiLiveHubAction(
                            "🔐",
                            "Apply for Classified R&AW Recruitment",
                            "Clean Legal Record + Smarts 68%+ + Health 60%+ required"
                        ) {
                            when {
                                DesiWorldSync.hasCriminalRecord(save) -> {
                                    DesiSoundFX.alert()
                                    "🚨 Background Clearance Failed! Expunge your criminal record at High Court first."
                                }
                                engine.intelligence < 68 || engine.health < 60 -> {
                                    DesiSoundFX.alert()
                                    "⚠️ Requires 68%+ Smarts and 60%+ Health to pass R&AW field selection."
                                }
                                else -> {
                                    val alias = listOf("Agent Vikramaditya", "Agent Kaveri", "Agent Rudra", "Agent Shadow").random()
                                    save.edit()
                                        .putInt("kt_raw_rank", 1)
                                        .putInt("kt_raw_cover", 100)
                                        .putString("kt_raw_alias", alias)
                                        .apply()
                                    engine.applyDelta(
                                        intelDelta = 5,
                                        happinessDelta = 12,
                                        karmaDelta = 8,
                                        logText = "🕵️ Inducted into R&AW under classified codename '$alias'!",
                                        celebrate = "WELCOME TO R&AW!"
                                    )
                                    onShellSync()
                                    "🕵️ Welcome aboard, $alias! Keep your Cover Integrity high."
                                }
                            }
                        }
                    )
                } else {
                    list.add(
                        DesiLiveHubAction("🎭", "Rotate Cover Passport & Safe-House (₹25,000)", "Restores Cover Integrity (+35%) & lowers Stress -8%") {
                            if (engine.money < 25_000) {
                                DesiSoundFX.alert()
                                "⚠️ Safe-house rotation requires ₹25,000."
                            } else {
                                val nc = (cov + 35).coerceAtMost(100)
                                save.edit().putInt("kt_raw_cover", nc).apply()
                                engine.applyDelta(cashDelta = -25_000, stressDelta = -8, logText = "🎭 Rotated covert identity & safehouse (Cover Integrity: $nc%).")
                                onShellSync()
                                "✅ Cover restored to $nc%!"
                            }
                        }
                    )

                    if (r < 5) {
                        val reqOps = r * 2
                        list.add(
                            DesiLiveHubAction("⭐", "Secret Promotion Board → ${getRankTitle(r + 1)}", "Needs $reqOps+ Covert Ops completed & Cover 65%+") {
                                val done = save.getInt("kt_raw_ops_done", 0)
                                if (done < reqOps || cov < 65) {
                                    DesiSoundFX.alert()
                                    "⚠️ Need $reqOps completed ops & 65%+ Cover Integrity for ${getRankTitle(r + 1)}."
                                } else {
                                    val next = r + 1
                                    save.edit().putInt("kt_raw_rank", next).apply()
                                    engine.applyDelta(
                                        happinessDelta = 14,
                                        karmaDelta = 10,
                                        logText = "🕵️ Promoted inside R&AW to ${getRankTitle(next)}!",
                                        celebrate = getRankTitle(next).uppercase()
                                    )
                                    onShellSync()
                                    "⭐ Promoted to ${getRankTitle(next)}!"
                                }
                            }
                        )
                    }

                    OPS.forEach { op ->
                        val unlocked = r >= op.minRank
                        val sub = when {
                            !unlocked -> "🔒 Unlocks at ${getRankTitle(op.minRank)}"
                            opsYr >= 2 -> "⏳ Max 2 covert missions per year — age up to cool surveillance!"
                            else -> "60fps Signal Lock • Grant: ${DesiLifeProfile.formatInr(op.rewardInr.toLong())} • Cover Risk: -${op.coverRisk}%"
                        }
                        list.add(
                            DesiLiveHubAction(op.emoji, "OP: ${op.name}", sub) {
                                when {
                                    !unlocked -> {
                                        DesiSoundFX.alert()
                                        "🔒 Reach ${getRankTitle(op.minRank)} to unlock this operation."
                                    }
                                    opsYr >= 2 -> {
                                        DesiSoundFX.alert()
                                        "⏳ Completed 2 covert ops this year. Age up!"
                                    }
                                    else -> {
                                        launchCipherSignalMiniGame(activity, engine, op, onShellSync)
                                        "📡 Connecting to encrypted satellite uplink..."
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

    private fun launchCipherSignalMiniGame(
        activity: Activity,
        engine: DesiEngine,
        op: CovertOp,
        onShellSync: () -> Unit
    ) {
        val save = engine.save
        val dialog = Dialog(activity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val adjustedSpeed = if (engine.getTalent() == SpecialTalent.CODING) op.speed * 0.85f else op.speed
        val meter = TimingMeterView(activity, adjustedSpeed)
        var locked = false
        lateinit var msgView: TextView
        lateinit var btn: TextView

        val card = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            background = DesiTheme.rounded(DesiTheme.BG_SURFACE, 24, activity, strokeColor = DesiTheme.GOLD, strokeDp = 2)
            setPadding(DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 18), DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 18))

            addView(DesiTheme.pill(activity, "🕵️ CLASSIFIED SIGNAL INTERCEPT", DesiTheme.BG_CARD_ALT, DesiTheme.GOLD, strokeColor = DesiTheme.BORDER_GOLD))
            addView(DesiTheme.label(activity, op.name.uppercase(), 15.5f, DesiTheme.TEXT_PRIMARY, bold = true).apply {
                setPadding(0, DesiTheme.dp(activity, 10), 0, DesiTheme.dp(activity, 4))
            })
            msgView = DesiTheme.label(activity, "Lock the cipher beam inside the GOLD or GREEN zone to complete the covert mission!", 12.5f, DesiTheme.TEXT_SECONDARY).apply {
                setPadding(0, 0, 0, DesiTheme.dp(activity, 14))
            }
            addView(msgView)

            addView(meter, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                DesiTheme.dp(activity, 46)
            ).apply { setMargins(0, 0, 0, DesiTheme.dp(activity, 16)) })

            btn = DesiTheme.primaryButton(activity, "📡  DECODE & LOCK SIGNAL!") {
                LiveAnimations.hapticTick(this)
                if (locked) {
                    dialog.dismiss()
                    onShellSync()
                    return@primaryButton
                }
                locked = true
                save.edit().putInt("kt_raw_ops_year", save.getInt("kt_raw_ops_year", 0) + 1).apply()
                val dist = abs(meter.stop() - 0.5f)
                val cov = getCoverIntegrity(save)

                if (dist <= 0.21f) {
                    val perfect = dist <= 0.07f
                    val payout = if (perfect) (op.rewardInr * 1.4).toInt() else op.rewardInr
                    val newCov = (cov - op.coverRisk / 3).coerceAtLeast(10)
                    save.edit()
                        .putInt("kt_raw_ops_done", save.getInt("kt_raw_ops_done", 0) + 1)
                        .putInt("kt_raw_cover", newCov)
                        .apply()
                    DesiSoundFX.celebrate()
                    engine.applyDelta(
                        cashDelta = payout,
                        intelDelta = 3,
                        karmaDelta = 8,
                        happinessDelta = 10,
                        logText = "🕵️ R&AW Mission Success: '${op.name}' (${if (perfect) "GHOST PERFECTION" else "CLEAN"} • +${DesiLifeProfile.formatInr(payout.toLong())}).",
                        celebrate = if (perfect) "GHOST OPERATIVE!" else "MISSION CLEARED!"
                    )
                    msgView.text = "✅ CIPHER CRACKED! Secret bonus: +${DesiLifeProfile.formatInr(payout.toLong())} (Cover: $newCov%)."
                    msgView.setTextColor(DesiTheme.GOLD)
                } else {
                    val newCov = (cov - op.coverRisk).coerceAtLeast(0)
                    save.edit().putInt("kt_raw_cover", newCov).apply()
                    DesiSoundFX.alert()
                    engine.applyDelta(
                        healthDelta = -8,
                        stressDelta = 12,
                        happinessDelta = -5,
                        logText = "⚠️ Covert op '${op.name}' compromised! Escaped with minor injury (Cover dropped to $newCov%)."
                    )
                    msgView.text = "🚨 SIGNAL LOST! Cover dropped to $newCov% (Health -8%). Rotate safehouse!"
                    msgView.setTextColor(DesiTheme.STAT_HEALTH)
                }
                btn.text = "CLOSE CHANNEL"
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
        save.edit().putInt("kt_raw_ops_year", 0).apply()
        val r = getRank(save)
        if (r <= 0 || DesiWorldSync.isJailed(save)) return
        val stipend = getAnnualStipend(r)
        engine.money = (engine.money.toLong() + stipend).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
        engine.addLifeEvent("🕵️ R&AW covert stipend credited (${getRankTitle(r)}): +${DesiLifeProfile.formatInr(stipend.toLong())}.")
    }
}
