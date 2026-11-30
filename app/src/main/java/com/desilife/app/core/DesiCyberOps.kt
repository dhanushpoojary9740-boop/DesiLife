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

object DesiCyberOps {

    private data class CyberTarget(
        val id: String,
        val emoji: String,
        val title: String,
        val isWhiteHat: Boolean,
        val rewardInr: Int,
        val speed: Float,
        val minCodingLv: Int
    )

    private val TARGETS = listOf(
        CyberTarget("upi_audit", "🛡️", "White-Hat: Audit Indian UPI Gateway Bug", true, 1_50_000, 0.024f, 0),
        CyberTarget("bank_bounty", "🏦", "White-Hat: Patch Tier-1 Bank Zero-Day", true, 5_50_000, 0.028f, 2),
        CyberTarget("cloud_bounty", "☁️", "White-Hat: Global Cloud Kernel Bounty", true, 14_00_000, 0.032f, 4),
        CyberTarget("phish_ring", "🕶️", "Black-Hat: Siphon Offshore Crypto Mixer", false, 8_50_000, 0.030f, 1),
        CyberTarget("dark_vault", "💀", "Black-Hat: Breach Syndicate Cayman Ledger", false, 28_00_000, 0.036f, 3)
    )

    fun getWhiteHatBounties(save: SharedPreferences): Int =
        save.getInt("kt_cyber_white", 0).coerceAtLeast(0)

    fun getBlackHatHeists(save: SharedPreferences): Int =
        save.getInt("kt_cyber_black", 0).coerceAtLeast(0)

    fun getTotalOps(save: SharedPreferences): Int =
        getWhiteHatBounties(save) + getBlackHatHeists(save)

    fun getSummary(save: SharedPreferences): String {
        val w = getWhiteHatBounties(save)
        val b = getBlackHatHeists(save)
        return if (w + b == 0) {
            "60fps Firewall Breach • Legal Bug Bounties or Black-Hat Cyber Heists!"
        } else {
            "🛡️ $w Bounties • 💀 $b Breaches • Coding Lv ${DesiRealismManager.getSkillLevel(save, "coding")}"
        }
    }

    fun openCyberGridHub(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        if (!DesiWorldSync.guardFreeCitizen(activity, engine, "Desi Cyber Grid Terminal")) return
        if (engine.age < 15) {
            DesiTheme.showInfoSheet(activity, "💻 Desi Cyber Grid", "Ethical hacking & cyber terminals unlock at age 15!")
            return
        }

        val save = engine.save
        DesiTheme.showLiveActionHub(
            activity = activity,
            title = "💻 DESI CYBER GRID — BUG BOUNTY & HACKING",
            subtitleProvider = {
                val opsYr = save.getInt("kt_cyber_ops_yr", 0)
                "Coding Lv ${DesiRealismManager.getSkillLevel(save, "coding")} • Ops this yr: $opsYr/2 • White-Hat = Legal ✓ | Black-Hat = High Jail Risk!"
            },
            statsProvider = {
                listOf(
                    DesiLiveStatPill("🛡️ Bounties", "${getWhiteHatBounties(save)}", DesiTheme.STAT_HAPPY),
                    DesiLiveStatPill("💀 Breaches", "${getBlackHatHeists(save)}", DesiTheme.STAT_HEALTH),
                    DesiLiveStatPill("🧠 Smarts", "${engine.intelligence}%", DesiTheme.STAT_SMARTS)
                )
            },
            actionsProvider = {
                val opsYr = save.getInt("kt_cyber_ops_yr", 0)
                val codingLv = DesiRealismManager.getSkillLevel(save, "coding")
                val list = mutableListOf<DesiLiveHubAction>()

                list.add(
                    DesiLiveHubAction("🖥️", "Upgrade Kali Workstation & VPN Rig (₹40,000)", "Boosts Coding Skill +1 Lv & slows Firewall timing speed!") {
                        if (engine.money < 40_000) {
                            DesiSoundFX.alert()
                            "⚠️ Workstation & multi-hop VPN rig costs ₹40,000 cash."
                        } else if (codingLv >= 10) {
                            "👑 Your Coding Skill is already maxed at Level 10!"
                        } else {
                            val nextLv = (codingLv + 1).coerceAtMost(10)
                            save.edit().putInt("kt_skill_lv_coding", nextLv).apply()
                            engine.applyDelta(
                                cashDelta = -40_000,
                                intelDelta = 4,
                                happinessDelta = 5,
                                logText = "🖥️ Upgraded cyber workstation & levelled Coding Skill to Lv $nextLv!"
                            )
                            onShellSync()
                            "💻 Rig online! Coding Skill jumped to Level $nextLv & Smarts +4."
                        }
                    }
                )

                TARGETS.forEach { t ->
                    val unlocked = codingLv >= t.minCodingLv
                    val sub = when {
                        !unlocked -> "🔒 Requires Coding Skill Lv ${t.minCodingLv}+ (Current: Lv $codingLv)"
                        opsYr >= 2 -> "⏳ Max 2 cyber operations per year — age up!"
                        t.isWhiteHat -> "100% Legal Bounty • Reward: ${DesiLifeProfile.formatInr(t.rewardInr.toLong())} • Karma +8"
                        else -> "⚠️ ILLEGAL HEIST • Payout: ${DesiLifeProfile.formatInr(t.rewardInr.toLong())} • Failure = Cyber Police Arrest!"
                    }
                    list.add(
                        DesiLiveHubAction(t.emoji, t.title, sub) {
                            when {
                                !unlocked -> {
                                    DesiSoundFX.alert()
                                    "🔒 Train Coding Skill to Level ${t.minCodingLv}+ first!"
                                }
                                opsYr >= 2 -> {
                                    DesiSoundFX.alert()
                                    "⏳ Already executed 2 cyber operations this year. Age up!"
                                }
                                else -> {
                                    launchFirewallBreachMiniGame(activity, engine, t, onShellSync)
                                    "💻 Spinning up encrypted terminal for ${t.title}..."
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

    private fun launchFirewallBreachMiniGame(
        activity: Activity,
        engine: DesiEngine,
        target: CyberTarget,
        onShellSync: () -> Unit
    ) {
        val save = engine.save
        val dialog = Dialog(activity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val codingLv = DesiRealismManager.getSkillLevel(save, "coding")
        val talentMult = if (engine.getTalent() == SpecialTalent.CODING) 0.84f else 1.0f
        val skillMult = (1.0f - codingLv * 0.03f).coerceAtLeast(0.72f)
        val meter = TimingMeterView(activity, target.speed * talentMult * skillMult)
        var locked = false
        lateinit var msgView: TextView
        lateinit var btn: TextView

        val card = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            background = DesiTheme.rounded(DesiTheme.BG_SURFACE, 24, activity, strokeColor = if (target.isWhiteHat) DesiTheme.STAT_HAPPY else DesiTheme.STAT_HEALTH, strokeDp = 2)
            setPadding(DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 18), DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 18))

            addView(
                DesiTheme.pill(
                    activity,
                    if (target.isWhiteHat) "🛡️ BUG BOUNTY TERMINAL" else "💀 BLACK-HAT FIREWALL BREACH",
                    DesiTheme.BG_CARD_ALT,
                    if (target.isWhiteHat) DesiTheme.STAT_HAPPY else DesiTheme.STAT_HEALTH,
                    strokeColor = DesiTheme.BORDER_GOLD
                )
            )
            addView(DesiTheme.label(activity, target.title, 15f, DesiTheme.TEXT_PRIMARY, bold = true).apply {
                setPadding(0, DesiTheme.dp(activity, 10), 0, DesiTheme.dp(activity, 4))
            })
            msgView = DesiTheme.label(
                activity,
                "Tap INJECT PAYLOAD inside the GOLD or GREEN zero-day window!",
                12.5f,
                DesiTheme.TEXT_SECONDARY
            ).apply { setPadding(0, 0, 0, DesiTheme.dp(activity, 14)) }
            addView(msgView)

            addView(meter, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                DesiTheme.dp(activity, 46)
            ).apply { setMargins(0, 0, 0, DesiTheme.dp(activity, 16)) })

            btn = DesiTheme.primaryButton(activity, "💻  INJECT PAYLOAD!") {
                LiveAnimations.hapticTick(this)
                if (locked) {
                    dialog.dismiss()
                    onShellSync()
                    return@primaryButton
                }
                locked = true
                save.edit().putInt("kt_cyber_ops_yr", save.getInt("kt_cyber_ops_yr", 0) + 1).apply()
                val dist = abs(meter.stop() - 0.5f)
                val successWindow = if (target.isWhiteHat) 0.23f else 0.18f

                if (dist <= successWindow) {
                    val perfect = dist <= 0.065f
                    val payout = if (perfect) (target.rewardInr * 1.35).toInt() else target.rewardInr
                    DesiSoundFX.celebrate()
                    if (target.isWhiteHat) {
                        save.edit().putInt("kt_cyber_white", getWhiteHatBounties(save) + 1).apply()
                        engine.applyDelta(
                            cashDelta = payout,
                            intelDelta = 4,
                            karmaDelta = 8,
                            fameDelta = 4,
                            happinessDelta = 10,
                            logText = "🛡️ Patched critical zero-day (${target.title})! Bounty: +${DesiLifeProfile.formatInr(payout.toLong())}.",
                            celebrate = "BUG BOUNTY WON!"
                        )
                        msgView.text = "✅ ZERO-DAY PATCHED! Bounty paid: +${DesiLifeProfile.formatInr(payout.toLong())} (+8 Karma)."
                    } else {
                        save.edit().putInt("kt_cyber_black", getBlackHatHeists(save) + 1).apply()
                        engine.applyDelta(
                            cashDelta = payout,
                            intelDelta = 3,
                            karmaDelta = -12,
                            happinessDelta = 8,
                            logText = "💀 Ghost-breached ${target.title} without a trace! Siphoned ${DesiLifeProfile.formatInr(payout.toLong())}.",
                            celebrate = "CYBER HEIST!"
                        )
                        msgView.text = "💀 ROOT ACCESS GRANTED! Siphoned ${DesiLifeProfile.formatInr(payout.toLong())} cleanly."
                    }
                    msgView.setTextColor(DesiTheme.GOLD)
                } else {
                    DesiSoundFX.alert()
                    if (target.isWhiteHat) {
                        engine.applyDelta(intelDelta = 2, stressDelta = 4, logText = "💻 Couldn't reproduce the bug in ${target.title} — gained +2 Smarts.")
                        msgView.text = "⏳ Patch window missed! No harm done — gained +2 Smarts from debugging."
                        msgView.setTextColor(DesiTheme.SAFFRON)
                    } else {
                        val fine = minOf(engine.money, 1_50_000)
                        save.edit()
                            .putBoolean("criminal_record", true)
                            .putInt("crime_count", save.getInt("crime_count", 0) + 1)
                            .putInt("kt_prison_years_left", 2)
                            .apply()
                        DesiWorldSync.onArrestConsequence(save, "CYBER CRIME CELL TRACE")
                        engine.applyDelta(
                            cashDelta = -fine,
                            stressDelta = 16,
                            happinessDelta = -12,
                            karmaDelta = -12,
                            logText = "🚨 CYBER POLICE TRACE! IP leaked during ${target.title} — 2-yr Central Jail sentence & ${DesiLifeProfile.formatInr(fine.toLong())} fine!"
                        )
                        msgView.text = "🚨 IP TRACED BY CYBER CELL! 2-year Central Jail sentence & fine ${DesiLifeProfile.formatInr(fine.toLong())}."
                        msgView.setTextColor(DesiTheme.STAT_HEALTH)
                    }
                }
                btn.text = "CLOSE TERMINAL"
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
        engine.save.edit().putInt("kt_cyber_ops_yr", 0).apply()
    }
}
