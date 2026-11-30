package com.desilife.app.core

import android.app.Activity
import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.Window
import android.widget.LinearLayout
import com.desilife.app.engine.DesiLifeProfile
import com.desilife.app.ui.DesiPremiumFx
import com.desilife.app.ui.DesiSoundFX
import com.desilife.app.ui.DesiTheme
import com.desilife.app.ui.LiveAnimations
import com.desilife.app.ui.LiveFestivalSkyView

object DesiFestivalCalendar {

    private data class FestivalDef(
        val emoji: String,
        val name: String,
        val tagline: String,
        val grandCost: Int,
        val grandKarma: Int,
        val grandHappy: Int,
        val grandFame: Int
    )

    private fun currentFestivalFor(engine: DesiEngine): FestivalDef {
        return when (engine.getSeason()) {
            IndianSeason.DIWALI_AUTUMN -> FestivalDef(
                "🪔", "Grand Diwali & Deepotsava",
                "Light clay diyas, launch golden sky lanterns & celebrate Lakshmi Puja!",
                6_000, 14, 16, 4
            )
            IndianSeason.MONSOON -> FestivalDef(
                "🐘", "Ganesh Chaturthi & Coastal Utsav",
                "Welcome Bappa home with modaks, dhol-tasha & community blessings!",
                4_500, 15, 14, 3
            )
            IndianSeason.WINTER -> FestivalDef(
                "🪁", "Makar Sankranti & Pongal Harvest",
                "Fly kites on sunlit rooftops, share til-gul & celebrate new beginnings!",
                3_000, 10, 12, 2
            )
            IndianSeason.SUMMER -> FestivalDef(
                "🎨", "Holi Rangotsav & Ugadi New Year",
                "Splash vibrant gulal, sip chilled thandai & welcome fresh prosperity!",
                3_500, 10, 15, 3
            )
        }
    }

    fun isFestivalReady(engine: DesiEngine): Boolean =
        !engine.save.getBoolean("kt_festival_claimed_year", false)

    fun getCurrentFestivalBadge(engine: DesiEngine): String {
        val f = currentFestivalFor(engine)
        return "${f.emoji} ${f.name.substringBefore(" &")}"
    }

    fun openFestivalCelebrationModal(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        val fest = currentFestivalFor(engine)
        val alreadyCelebrated = !isFestivalReady(engine)

        val dialog = Dialog(activity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val skyView = LiveFestivalSkyView(activity)

        val card = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            background = DesiTheme.rounded(DesiTheme.BG_SURFACE, 24, activity, strokeColor = DesiTheme.GOLD, strokeDp = 2)
            setPadding(DesiTheme.dp(activity, 18), DesiTheme.dp(activity, 18), DesiTheme.dp(activity, 18), DesiTheme.dp(activity, 16))

            addView(DesiTheme.pill(activity, "${fest.emoji} BHARAT UTSAV CALENDAR", DesiTheme.BG_CARD_ALT, DesiTheme.GOLD, strokeColor = DesiTheme.BORDER_GOLD))
            addView(DesiTheme.label(activity, fest.name.uppercase(), 18f, DesiTheme.TEXT_PRIMARY, bold = true, gravity = Gravity.CENTER).apply {
                setPadding(0, DesiTheme.dp(activity, 10), 0, DesiTheme.dp(activity, 4))
            })
            addView(DesiTheme.label(activity, fest.tagline, 12.5f, DesiTheme.TEXT_SECONDARY, gravity = Gravity.CENTER).apply {
                setPadding(0, 0, 0, DesiTheme.dp(activity, 10))
            })

            addView(skyView, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                DesiTheme.dp(activity, 165)
            ).apply { setMargins(0, 0, 0, DesiTheme.dp(activity, 14)) })

            if (alreadyCelebrated) {
                addView(DesiTheme.label(activity, "✅ You already celebrated this year's grand festival! Age up for the next season's Utsav.", 12.5f, DesiTheme.STAT_HAPPY, bold = true, gravity = Gravity.CENTER).apply {
                    setPadding(0, 0, 0, DesiTheme.dp(activity, 12))
                })
            } else {
                val canAffordGrand = engine.money >= fest.grandCost
                val grandLabel = if (canAffordGrand) {
                    "${fest.emoji}  HOST GRAND UTSAV (${DesiLifeProfile.formatInr(fest.grandCost.toLong())})"
                } else {
                    "🔒  HOST GRAND UTSAV (Need ${DesiLifeProfile.formatInr(fest.grandCost.toLong())})"
                }
                val grandBtn = DesiTheme.primaryButton(activity, grandLabel) {
                    if (engine.money < fest.grandCost) {
                        DesiSoundFX.alert()
                        DesiTheme.showInfoSheet(
                            activity,
                            "Insufficient Cash",
                            "Hosting a Grand ${fest.name} requires ${DesiLifeProfile.formatInr(fest.grandCost.toLong())} cash (you currently have ${DesiLifeProfile.formatInr(engine.money.toLong())}).\n\nChoose the Free Simple Family Puja & Sweets option below instead!"
                        )
                        return@primaryButton
                    }
                    engine.save.edit().putBoolean("kt_festival_claimed_year", true).apply()
                    DesiSoundFX.celebrate()
                    dialog.dismiss()
                    engine.applyDelta(
                        cashDelta = -fest.grandCost,
                        karmaDelta = fest.grandKarma,
                        happinessDelta = fest.grandHappy,
                        fameDelta = fest.grandFame,
                        stressDelta = -16,
                        logText = "${fest.emoji} Celebrated ${fest.name} with glowing sky lanterns, sweets & family (-${DesiLifeProfile.formatInr(fest.grandCost.toLong())})!",
                        celebrate = "HAPPY ${fest.name.substringBefore(" ").uppercase()}!"
                    )
                    onShellSync()
                }
                if (!canAffordGrand) grandBtn.alpha = 0.62f
                addView(grandBtn, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                    setMargins(0, 0, 0, DesiTheme.dp(activity, 8))
                })

                val simpleBtn = DesiTheme.secondaryButton(activity, "🙏  SIMPLE FAMILY PUJA & SWEETS (FREE)") {
                    engine.save.edit().putBoolean("kt_festival_claimed_year", true).apply()
                    dialog.dismiss()
                    engine.applyDelta(
                        karmaDelta = 8,
                        happinessDelta = 10,
                        stressDelta = -12,
                        logText = "${fest.emoji} Celebrated a peaceful, heartfelt ${fest.name} at home with family."
                    )
                    onShellSync()
                }
                addView(simpleBtn, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                    setMargins(0, 0, 0, DesiTheme.dp(activity, 8))
                })
            }

            addView(DesiTheme.secondaryButton(activity, "CLOSE") { dialog.dismiss() }, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ))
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
}
