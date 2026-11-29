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
import com.desilife.app.ui.DesiPremiumFx
import com.desilife.app.ui.DesiSoundFX
import com.desilife.app.ui.DesiTheme
import com.desilife.app.ui.LiveAnimations
import com.desilife.app.ui.LiveKundaliWheelView
import kotlin.random.Random

object DesiAstrologyHub {

    private val RASHIS = listOf(
        "♈ Mesha (Aries)", "♉ Vrishabha (Taurus)", "♊ Mithuna (Gemini)",
        "♋ Karka (Cancer)", "♌ Simha (Leo)", "♍ Kanya (Virgo)",
        "♎ Tula (Libra)", "♏ Vrishchika (Scorpio)", "♐ Dhanu (Sagittarius)",
        "♑ Makara (Capricorn)", "♒ Kumbha (Aquarius)", "♓ Meena (Pisces)"
    )

    private val NAKSHATRAS = listOf(
        "Ashwini", "Rohini", "Mrigashira", "Pushya", "Magha", "Hasta",
        "Swati", "Anuradha", "Shravana", "Revati", "Chitra", "Vishakha"
    )

    fun initBirthChart(save: SharedPreferences) {
        save.edit()
            .putString("kt_rashi", RASHIS.random())
            .putString("kt_nakshatra", NAKSHATRAS.random())
            .putString("kt_astro_buff", "NONE")
            .putString("kt_gemstone", "")
            .putBoolean("kt_astro_read_year", false)
            .apply()
    }

    fun getRashi(save: SharedPreferences): String {
        val r = save.getString("kt_rashi", "") ?: ""
        if (r.isEmpty()) {
            initBirthChart(save)
            return save.getString("kt_rashi", RASHIS.first()) ?: RASHIS.first()
        }
        return r
    }

    fun getNakshatra(save: SharedPreferences): String =
        save.getString("kt_nakshatra", "Rohini") ?: "Rohini"

    fun getActiveBuff(save: SharedPreferences): String =
        save.getString("kt_astro_buff", "NONE") ?: "NONE"

    fun getBuffDisplayName(buff: String): String = when (buff) {
        "LAKSHMI" -> "✨ Lakshmi Yoga (Wealth & Luck Boost)"
        "VIDYA" -> "📘 Vidya Yoga (Smarts & Exam Clarity)"
        "RAJ" -> "👑 Raj Yoga (Fame & Leadership Aura)"
        "SHANTI" -> "🪷 Shanti Yoga (Deep Peace & Stress Shield)"
        else -> "No Active Annual Blessing"
    }

    fun openAstrologyStudio(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        val save = engine.save
        val rashi = getRashi(save)
        val nakshatra = getNakshatra(save)
        val buff = getActiveBuff(save)
        val gem = save.getString("kt_gemstone", "") ?: ""

        val dialog = Dialog(activity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val wheel = LiveKundaliWheelView(activity).apply {
            setChart(rashi, nakshatra, engine.getKarma())
        }

        val card = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            background = DesiTheme.rounded(DesiTheme.BG_SURFACE, 24, activity, strokeColor = DesiTheme.GOLD, strokeDp = 1)
            setPadding(DesiTheme.dp(activity, 18), DesiTheme.dp(activity, 18), DesiTheme.dp(activity, 18), DesiTheme.dp(activity, 16))

            addView(DesiTheme.pill(activity, "🔮 VEDIC KUNDALI & HOROSCOPE", DesiTheme.BG_CARD_ALT, DesiTheme.GOLD, strokeColor = DesiTheme.BORDER_GOLD))

            addView(wheel, LinearLayout.LayoutParams(
                DesiTheme.dp(activity, 200),
                DesiTheme.dp(activity, 200)
            ).apply { setMargins(0, DesiTheme.dp(activity, 10), 0, DesiTheme.dp(activity, 8)) })

            addView(DesiTheme.label(activity, "$rashi  •  $nakshatra Nakshatra", 14.5f, DesiTheme.TEXT_PRIMARY, bold = true, gravity = Gravity.CENTER))
            addView(DesiTheme.label(
                activity,
                "${getBuffDisplayName(buff)}${if (gem.isNotEmpty()) "\n💍 Wearing: $gem" else ""}",
                12f,
                DesiTheme.GOLD,
                gravity = Gravity.CENTER
            ).apply { setPadding(0, DesiTheme.dp(activity, 4), 0, DesiTheme.dp(activity, 14)) })

            val readBtn = DesiTheme.primaryButton(activity, "📜  ANNUAL HOROSCOPE READING (₹1,500)") {
                dialog.dismiss()
                performAnnualHoroscope(activity, engine, onShellSync)
            }
            addView(readBtn, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                setMargins(0, 0, 0, DesiTheme.dp(activity, 8))
            })

            val gemBtn = DesiTheme.secondaryButton(activity, "💎  BUY LUCKY GEMSTONE RING / NAVAGRAHA PUJA") {
                dialog.dismiss()
                openGemstoneAndPujaMenu(activity, engine, onShellSync)
            }
            addView(gemBtn, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                setMargins(0, 0, 0, DesiTheme.dp(activity, 8))
            })

            val closeBtn = DesiTheme.secondaryButton(activity, "CLOSE") { dialog.dismiss() }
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
    }

    private fun performAnnualHoroscope(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        val save = engine.save
        if (save.getBoolean("kt_astro_read_year", false)) {
            DesiTheme.showInfoSheet(activity, "📜 Horoscope Read", "Your annual planetary transit has already been read this year: ${getBuffDisplayName(getActiveBuff(save))}.")
            return
        }
        if (engine.money < 1_500) {
            DesiTheme.showInfoSheet(activity, "Dakshina Fee", "Vedic consultation dakshina is ₹1,500.")
            return
        }

        val buffs = listOf("LAKSHMI", "VIDYA", "RAJ", "SHANTI")
        val rolled = buffs.random()
        save.edit()
            .putBoolean("kt_astro_read_year", true)
            .putString("kt_astro_buff", rolled)
            .apply()

        when (rolled) {
            "LAKSHMI" -> engine.applyDelta(cashDelta = -1_500, karmaDelta = 6, happinessDelta = 8, logText = "🔮 Pandit predicted LAKSHMI YOGA this year! Wealth & casino luck boosted.", celebrate = "LAKSHMI YOGA!")
            "VIDYA" -> engine.applyDelta(cashDelta = -1_500, intelDelta = 6, happinessDelta = 6, logText = "🔮 Pandit predicted VIDYA YOGA this year! Smarts +6%.", celebrate = "VIDYA YOGA!")
            "RAJ" -> engine.applyDelta(cashDelta = -1_500, fameDelta = 6, looksDelta = 3, happinessDelta = 8, logText = "🔮 Pandit predicted RAJ YOGA this year! Fame +6%, Looks +3%.", celebrate = "RAJ YOGA!")
            else -> engine.applyDelta(cashDelta = -1_500, stressDelta = -18, karmaDelta = 8, happinessDelta = 10, logText = "🔮 Pandit predicted SHANTI YOGA this year! Deep inner calm.", celebrate = "SHANTI YOGA!")
        }
        onShellSync()
    }

    private fun openGemstoneAndPujaMenu(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        val choices = listOf(
            DesiDialogChoice("💚", "Panna (Emerald Ring) — ₹25,000", "Smarts +8%, Looks +4%, Karma +5%") {
                buyGem(activity, engine, "Panna Emerald Ring", 25_000, intel = 8, looks = 4, fame = 0, karma = 5, onShellSync = onShellSync)
            },
            DesiDialogChoice("💛", "Pukhraj (Yellow Sapphire) — ₹45,000", "Karma +12%, Happiness +10%, Wealth Luck") {
                buyGem(activity, engine, "Pukhraj Yellow Sapphire", 45_000, intel = 2, looks = 4, fame = 3, karma = 12, onShellSync = onShellSync)
            },
            DesiDialogChoice("❤️", "Manik (Royal Ruby Ring) — ₹60,000", "Fame +8%, Looks +6%, Raj Yoga Aura") {
                buyGem(activity, engine, "Manik Royal Ruby", 60_000, intel = 0, looks = 6, fame = 8, karma = 6, onShellSync = onShellSync)
            },
            DesiDialogChoice("🪔", "Navagraha Shanti Puja — ₹11,000", "Karma +15%, Stress -20%, Health +6%") {
                if (engine.money < 11_000) {
                    DesiTheme.showInfoSheet(activity, "Budget Short", "Navagraha Puja requires ₹11,000.")
                } else {
                    engine.applyDelta(
                        cashDelta = -11_000,
                        karmaDelta = 15,
                        stressDelta = -20,
                        healthDelta = 6,
                        happinessDelta = 10,
                        logText = "🪔 Performed Navagraha Shanti Puja with family! Karma +15, Stress -20.",
                        celebrate = "SHANTI BLESSING!"
                    )
                    onShellSync()
                }
            }
        )
        DesiTheme.showChoiceSheet(activity, "💎 GEMSTONES & VEDIC PUJA", "Align your stars, Karma & personal energy", choices)
    }

    private fun buyGem(
        activity: Activity,
        engine: DesiEngine,
        name: String,
        cost: Int,
        intel: Int,
        looks: Int,
        fame: Int,
        karma: Int,
        onShellSync: () -> Unit
    ) {
        if (engine.money < cost) {
            DesiSoundFX.alert()
            DesiTheme.showInfoSheet(activity, "Insufficient Cash", "$name costs ${DesiLifeProfile.formatInr(cost.toLong())}.")
            return
        }
        engine.save.edit().putString("kt_gemstone", name).apply()
        engine.applyDelta(
            cashDelta = -cost,
            intelDelta = intel,
            looksDelta = looks,
            fameDelta = fame,
            karmaDelta = karma,
            happinessDelta = 8,
            logText = "💍 Wore a blessed $name for lifelong planetary alignment!",
            celebrate = name.uppercase()
        )
        onShellSync()
    }

    fun onAnnualReset(engine: DesiEngine) {
        engine.save.edit()
            .putBoolean("kt_astro_read_year", false)
            .putString("kt_astro_buff", "NONE")
            .apply()
    }
}
