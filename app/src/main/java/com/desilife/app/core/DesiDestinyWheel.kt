package com.desilife.app.core

import android.app.Activity
import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.Window
import android.widget.LinearLayout
import android.widget.TextView
import com.desilife.app.ui.DesiPremiumFx
import com.desilife.app.ui.DesiSoundFX
import com.desilife.app.ui.DesiTheme
import com.desilife.app.ui.LiveAnimations
import com.desilife.app.ui.LiveDestinyWheelView
import kotlin.random.Random

object DesiDestinyWheel {

    private data class Slice(
        val label: String,
        val colorHex: String,
        val apply: (DesiEngine) -> String
    )

    private val SLICES = listOf(
        Slice("₹2.5L CASH", "#D99B26") { e ->
            e.applyDelta(cashDelta = 2_50_000, happinessDelta = 10, logText = "🎡 Desi Destiny Wheel: Won a ₹2,50,000 Cash Windfall!", celebrate = "₹2.5L WINDFALL!")
            "💰 JACKPOT! Won ₹2,50,000 Cash!"
        },
        Slice("+12 SMARTS", "#2980B9") { e ->
            e.applyDelta(intelDelta = 12, happinessDelta = 5, logText = "🎡 Desi Destiny Wheel: Breakthrough wisdom (+12 Smarts)!", celebrate = "+12 SMARTS!")
            "🧠 Genius spark! Intelligence boosted by +12%!"
        },
        Slice("5g 24K GOLD", "#B8860B") { e ->
            e.save.edit().putInt("kt_gold_grams", e.save.getInt("kt_gold_grams", 0) + 5).apply()
            e.applyDelta(happinessDelta = 8, logText = "🎡 Desi Destiny Wheel: Added 5g of 24K Gold to your Bullion Locker!", celebrate = "+5g 24K GOLD!")
            "🪙 5g of 24K Gold dropped straight into your Bullion Locker!"
        },
        Slice("+10 FAME", "#8E44AD") { e ->
            e.applyDelta(fameDelta = 10, looksDelta = 4, happinessDelta = 8, logText = "🎡 Desi Destiny Wheel: Overnight viral spotlight (+10 Fame, +4 Looks)!", celebrate = "VIRAL FAME!")
            "🌟 Overnight spotlight! Fame +10%, Looks +4%!"
        },
        Slice("FULL HEALTH", "#27AE60") { e ->
            val boost = (100 - e.health).coerceAtLeast(10)
            e.applyDelta(healthDelta = boost, stressDelta = -25, happinessDelta = 8, logText = "🎡 Desi Destiny Wheel: Full vitality & zero-stress rejuvenation!", celebrate = "100% VITALITY!")
            "❤️ Complete vitality boost! Health restored & Stress -25%!"
        },
        Slice("+15 KARMA", "#16A085") { e ->
            e.applyDelta(karmaDelta = 15, happinessDelta = 8, logText = "🎡 Desi Destiny Wheel: Cosmic blessings (+15 Hidden Karma)!", celebrate = "+15 KARMA!")
            "🪷 Pure blessings! Hidden Karma surged +15%!"
        },
        Slice("SKILL LV+1", "#E67E22") { e ->
            val keys = listOf("coding", "trading", "cricket", "speaking", "cooking", "editing")
            val pick = keys.random()
            val next = (DesiRealismManager.getSkillLevel(e.save, pick) + 1).coerceAtMost(10)
            e.save.edit().putInt("kt_skill_lv_$pick", next).apply()
            e.applyDelta(intelDelta = 3, happinessDelta = 8, logText = "🎡 Desi Destiny Wheel: Instant level-up in $pick to Lv $next!", celebrate = "SKILL LV $next!")
            "⚡ Instant mastery! Your ${pick.replaceFirstChar { it.uppercase() }} Skill jumped to Level $next!"
        },
        Slice("TAX AUDIT", "#C0392B") { e ->
            val penalty = minOf(e.money, 15_000)
            e.applyDelta(cashDelta = -penalty, stressDelta = 6, logText = "🎡 Desi Destiny Wheel: Surprise GST / Tax Audit (-₹$penalty).")
            "😬 Surprise Tax Audit! Paid ₹$penalty — better luck next year!"
        }
    )

    fun isAvailableThisYear(engine: DesiEngine): Boolean =
        !engine.save.getBoolean("kt_destiny_spun_year", false)

    fun openDestinyWheelModal(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        if (!isAvailableThisYear(engine)) {
            DesiTheme.showInfoSheet(
                activity,
                "🎡 Desi Destiny Wheel",
                "You already spun the annual Destiny Wheel this year!\n\nTap ＋ AGE to unlock your next free yearly spin."
            )
            return
        }

        val dialog = Dialog(activity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val wheelView = LiveDestinyWheelView(
            activity,
            SLICES.map { it.label },
            SLICES.map { Color.parseColor(it.colorHex) }
        )

        var spun = false
        lateinit var resultLabel: TextView
        lateinit var spinBtn: TextView

        val card = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            background = DesiTheme.rounded(DesiTheme.BG_SURFACE, 24, activity, strokeColor = DesiTheme.GOLD, strokeDp = 2)
            setPadding(DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 18), DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 18))

            addView(DesiTheme.pill(activity, "🎡 ANNUAL DESI DESTINY WHEEL", DesiTheme.BG_CARD_ALT, DesiTheme.GOLD, strokeColor = DesiTheme.BORDER_GOLD))
            addView(DesiTheme.label(activity, "1 Free Yearly Spin • Age ${engine.age}", 13f, DesiTheme.TEXT_SECONDARY, gravity = Gravity.CENTER).apply {
                setPadding(0, DesiTheme.dp(activity, 6), 0, DesiTheme.dp(activity, 10))
            })

            addView(wheelView, LinearLayout.LayoutParams(
                DesiTheme.dp(activity, 236),
                DesiTheme.dp(activity, 236)
            ).apply { setMargins(0, 0, 0, DesiTheme.dp(activity, 10)) })

            resultLabel = DesiTheme.label(activity, "Tap SPIN to test your annual Bharat fortune!", 13.5f, DesiTheme.TEXT_PRIMARY, bold = true, gravity = Gravity.CENTER).apply {
                setPadding(0, 0, 0, DesiTheme.dp(activity, 14))
            }
            addView(resultLabel)

            spinBtn = DesiTheme.primaryButton(activity, "🎡  SPIN THE DESTINY WHEEL!") {
                if (spun) {
                    dialog.dismiss()
                    onShellSync()
                    return@primaryButton
                }
                spun = true
                engine.save.edit().putBoolean("kt_destiny_spun_year", true).apply()
                spinBtn.isEnabled = false
                spinBtn.alpha = 0.55f
                spinBtn.text = "⏳  SPINNING..."
                resultLabel.text = "Wheel spinning fast..."

                val targetIdx = Random.nextInt(SLICES.size)
                wheelView.spinToSlice(targetIdx) {
                    val outcome = SLICES[targetIdx].apply(engine)
                    resultLabel.text = outcome
                    resultLabel.setTextColor(if (targetIdx == 7) DesiTheme.STAT_HEALTH else DesiTheme.GOLD)
                    if (targetIdx == 7) DesiSoundFX.alert() else DesiSoundFX.celebrate()
                    LiveAnimations.hapticCelebrate(wheelView)
                    spinBtn.isEnabled = true
                    spinBtn.alpha = 1f
                    spinBtn.text = "✨  CLAIM & CONTINUE"
                    onShellSync()
                }
            }
            addView(spinBtn, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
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

    fun onAnnualReset(engine: DesiEngine) {
        engine.save.edit().putBoolean("kt_destiny_spun_year", false).apply()
    }
}
