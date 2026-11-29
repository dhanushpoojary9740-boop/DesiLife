package com.desilife.app.core

import android.animation.ValueAnimator
import android.app.Activity
import android.app.Dialog
import android.content.SharedPreferences
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.Window
import android.view.animation.DecelerateInterpolator
import android.widget.LinearLayout
import android.widget.TextView
import com.desilife.app.engine.DesiLifeProfile
import com.desilife.app.engine.SpecialTalent
import com.desilife.app.ui.DesiDialogChoice
import com.desilife.app.ui.DesiSoundFX
import com.desilife.app.ui.DesiTheme
import com.desilife.app.ui.LiveAnimations
import kotlin.math.roundToLong
import kotlin.random.Random

object DesiStartupTank {

    private data class Sector(
        val emoji: String,
        val name: String,
        val brandNames: List<String>,
        val seedCostInr: Int,
        val growthFactor: Double
    )

    private val SECTORS = listOf(
        Sector("⚡", "10-Min Quick-Commerce", listOf("JhatpatKart", "BlinkDesi", "TadkaNow"), 1_50_000, 1.35),
        Sector("💳", "UPI Fintech & Wealth", listOf("RupeePulse", "BharatPayX", "DhanFlow"), 2_00_000, 1.45),
        Sector("☕", "D2C Chai & Desi Snacks", listOf("ChaiVibe", "FilterKaapi Co.", "MasalaBox"), 85_000, 1.15),
        Sector("🤖", "AI EdTech & Upskilling", listOf("GuruAI", "SkillBharat", "CodeYatra"), 1_20_000, 1.30),
        Sector("🛵", "EV Two-Wheeler Startup", listOf("VayuEV", "BijliRide", "SuryaMotors"), 3_50_000, 1.50),
        Sector("🎮", "Desi Mobile Gaming Studio", listOf("DesiPlay Labs", "GullyGames", "Chanakya Studios"), 1_00_000, 1.25)
    )

    private val SHARKS = listOf(
        Triple("🦈 Rohan (D2C Brand King)", "Branding & Viral Growth", 1.15),
        Triple("🦈 Meera (Consumer & Health Boss)", "Profitability & Margins", 1.05),
        Triple("🦈 Vikram (Tech & AI Visionary)", "Scale & Deep Tech", 1.25),
        Triple("🦈 Kabir (Dalal Street Fintech Shark)", "Valuation & IPO Track", 1.30)
    )

    fun hasStartup(save: SharedPreferences): Boolean =
        !(save.getString("kt_startup_name", "") ?: "").isEmpty()

    fun getStartupName(save: SharedPreferences): String =
        save.getString("kt_startup_name", "") ?: ""

    fun getValuationLakhs(save: SharedPreferences): Long =
        save.getLong("kt_startup_val_lakhs", 0L).coerceAtLeast(0L)

    fun getEquityPercent(save: SharedPreferences): Int =
        save.getInt("kt_startup_equity", 0).coerceIn(0, 100)

    fun getFounderEquityValueInr(save: SharedPreferences): Long {
        if (!hasStartup(save)) return 0L
        val valInr = getValuationLakhs(save) * 1_00_000L
        return ((valInr * getEquityPercent(save)) / 100L).coerceAtLeast(0L)
    }

    fun getStageTitle(valLakhs: Long, isPublic: Boolean): String = when {
        isPublic -> "🏛️ NSE/BSE Listed Giant"
        valLakhs >= 100_000L -> "🦄 Unicorn Startup (₹1,000 Cr+)"
        valLakhs >= 10_000L -> "🚀 Soonicorn (₹100 Cr+)"
        valLakhs >= 2_000L -> "📈 Series B Scale-up"
        valLakhs >= 400L -> "⚡ Series A Startup"
        valLakhs >= 80L -> "🌱 Seed Funded"
        else -> " garage MVP"
    }.trim()

    fun formatValuation(valLakhs: Long): String {
        return if (valLakhs >= 100L) {
            val cr = valLakhs / 100.0
            if (cr >= 100.0) "₹${cr.toLong()} Cr" else String.format("₹%.1f Cr", cr)
        } else {
            "₹$valLakhs Lakh"
        }
    }

    fun getSummary(engine: DesiEngine): String {
        val save = engine.save
        if (!hasStartup(save)) return "Launch a startup, pitch on Bharat Shark Tank & ring the IPO bell!"
        val name = getStartupName(save)
        val valL = getValuationLakhs(save)
        val eq = getEquityPercent(save)
        val isPublic = save.getBoolean("kt_startup_ipo_done", false)
        return "$name • ${formatValuation(valL)} • You own $eq% (${getStageTitle(valL, isPublic)})"
    }

    fun openStartupTankHub(activity: Activity, engine: DesiEngine, onDone: () -> Unit) {
        if (engine.age < 18) {
            DesiTheme.showInfoSheet(activity, "🦄 Startup & Bharat Shark Tank", "Founding startups & pitching investors unlocks at age 18!")
            return
        }

        val save = engine.save
        if (!hasStartup(save)) {
            val choices = SECTORS.map { s ->
                DesiDialogChoice(
                    s.emoji,
                    "Launch ${s.name}",
                    "Seed capital: ${DesiLifeProfile.formatInr(s.seedCostInr.toLong())} • High growth (${s.growthFactor}x)"
                ) {
                    if (engine.money < s.seedCostInr) {
                        DesiTheme.showInfoSheet(
                            activity,
                            "Seed Capital Needed",
                            "Launching in ${s.name} requires ${DesiLifeProfile.formatInr(s.seedCostInr.toLong())}."
                        )
                        return@DesiDialogChoice
                    }
                    val brand = s.brandNames.random()
                    val startValLakhs = maxOf(15L, (s.seedCostInr / 15_000L))
                    save.edit()
                        .putString("kt_startup_name", brand)
                        .putString("kt_startup_sector", s.name)
                        .putLong("kt_startup_val_lakhs", startValLakhs)
                        .putInt("kt_startup_equity", 100)
                        .putInt("kt_startup_team", 3)
                        .putInt("kt_startup_product_lv", 1)
                        .putBoolean("kt_startup_shark_deal", false)
                        .putBoolean("kt_startup_ipo_done", false)
                        .putInt("kt_startup_actions_year", 0)
                        .apply()

                    engine.applyDelta(
                        cashDelta = -s.seedCostInr,
                        intelDelta = 5,
                        happinessDelta = 12,
                        fameDelta = 4,
                        logText = "🚀 Founded '$brand' (${s.name})! Starting valuation: ${formatValuation(startValLakhs)} (100% equity).",
                        celebrate = "$brand LAUNCHED!"
                    )
                    onDone()
                }
            }
            DesiTheme.showChoiceSheet(
                activity,
                "🚀 LAUNCH AN INDIAN STARTUP",
                "Pick your industry and build India's next Unicorn!",
                choices
            )
            return
        }

        val name = getStartupName(save)
        val sector = save.getString("kt_startup_sector", "Tech") ?: "Tech"
        val valL = getValuationLakhs(save)
        val eq = getEquityPercent(save)
        val team = save.getInt("kt_startup_team", 3)
        val prodLv = save.getInt("kt_startup_product_lv", 1)
        val isPublic = save.getBoolean("kt_startup_ipo_done", false)
        val actionsUsed = save.getInt("kt_startup_actions_year", 0)
        val sharkBacked = save.getBoolean("kt_startup_shark_deal", false)

        val subtitle = "$sector • ${formatValuation(valL)} • Equity: $eq% • Team: $team • Product Lv $prodLv"
        val choices = mutableListOf<DesiDialogChoice>()

        choices.add(
            DesiDialogChoice("🛠️", "Ship Product Upgrade & Growth Sprint (₹50,000)", "Boosts Valuation & Product Lv (${2 - actionsUsed} actions left/yr)") {
                if (actionsUsed >= 2) {
                    DesiTheme.showInfoSheet(activity, "Sprint Limit", "You already ran 2 major startup sprints this year. Age up for next quarter!")
                    return@DesiDialogChoice
                }
                if (engine.money < 50_000) {
                    DesiTheme.showInfoSheet(activity, "Runway Tight", "Product sprint requires ₹50,000 cash.")
                    return@DesiDialogChoice
                }
                val codingLv = DesiRealismManager.getSkillLevel(save, "coding")
                val econMult = DesiEconomyNewsEngine.getPhase(save).hustleMultiplier
                val growthPct = ((Random.nextInt(22, 58) + codingLv * 4 + if (engine.getTalent() == SpecialTalent.CODING) 15 else 0) * econMult).toInt()
                val newVal = (valL * (100 + growthPct) / 100L).coerceAtLeast(valL + 18L)
                save.edit()
                    .putLong("kt_startup_val_lakhs", newVal)
                    .putInt("kt_startup_product_lv", prodLv + 1)
                    .putInt("kt_startup_team", team + Random.nextInt(2, 8))
                    .putInt("kt_startup_actions_year", actionsUsed + 1)
                    .apply()

                val hitUnicorn = valL < 100_000L && newVal >= 100_000L
                engine.applyDelta(
                    cashDelta = -50_000,
                    intelDelta = 2,
                    fameDelta = if (hitUnicorn) 20 else 3,
                    happinessDelta = if (hitUnicorn) 20 else 6,
                    stressDelta = 5,
                    logText = "🚀 Shipped $name v${prodLv + 1}! Valuation surged +$growthPct% to ${formatValuation(newVal)}.",
                    celebrate = if (hitUnicorn) "🦄 UNICORN ACHIEVED!" else null
                )
                onDone()
            }
        )

        if (!isPublic) {
            choices.add(
                DesiDialogChoice(
                    "🦈",
                    "PITCH ON LIVE BHARAT SHARK TANK!",
                    if (sharkBacked) "Raise a follow-on Shark round for massive scaling!" else "Face 4 Indian Sharks live — trade equity for ₹ Crores & Fame!"
                ) {
                    if (save.getBoolean("kt_shark_pitched_year", false)) {
                        DesiTheme.showInfoSheet(activity, "Season Complete", "You already pitched on Bharat Shark Tank this year. Age up for next season!")
                        return@DesiDialogChoice
                    }
                    launchLiveSharkTankPitch(activity, engine, onDone)
                }
            )
        }

        if (!isPublic && valL >= 10_000L) {
            choices.add(
                DesiDialogChoice("🔔", "RING THE NSE / BSE IPO BELL!", "Take $name public on Dalal Street & cash out massive ₹ Crores!") {
                    launchLiveIpoBellCeremony(activity, engine, onDone)
                }
            )
        } else if (!isPublic) {
            choices.add(
                DesiDialogChoice("🔔", "NSE / BSE IPO Bell (Unlocks at ₹100 Cr)", "Current Valuation: ${formatValuation(valL)} / ₹100 Cr") {
                    DesiTheme.showInfoSheet(activity, "IPO Eligibility", "Grow $name to ₹100 Cr+ valuation via Product Sprints & Shark Tank rounds to list on NSE/BSE!")
                }
            )
        }

        choices.add(
            DesiDialogChoice("💵", "Sell 10% Secondary Stake (Cash Out)", "Instant payout: ${DesiLifeProfile.formatInr((valL * 10_000L).coerceAtMost(Int.MAX_VALUE.toLong()))}") {
                if (eq <= 15) {
                    DesiTheme.showInfoSheet(activity, "Minimum Founder Stake", "Keep at least 15% founder control in $name!")
                    return@DesiDialogChoice
                }
                val payout = ((valL * 1_00_000L) * 10L / 100L).coerceIn(50_000L, 1_00_00_00_000L)
                val safeInt = payout.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
                save.edit().putInt("kt_startup_equity", eq - 10).apply()
                engine.applyDelta(
                    cashDelta = safeInt,
                    happinessDelta = 8,
                    logText = "💵 Sold 10% secondary stake in $name for ${DesiLifeProfile.formatInr(safeInt.toLong())} (Remaining equity: ${eq - 10}%).",
                    celebrate = "SECONDARY EXIT!"
                )
                onDone()
            }
        )

        choices.add(
            DesiDialogChoice("📊", "View Founder Cap Table & Financials", "Your Stake Value: ${DesiLifeProfile.formatInr(getFounderEquityValueInr(save))}") {
                val report = buildString {
                    append("Startup: $name ($sector)\n")
                    append("Stage: ${getStageTitle(valL, isPublic)}\n")
                    append("Valuation: ${formatValuation(valL)}\n")
                    append("Your Equity: $eq%\n")
                    append("Your Stake Worth: ${DesiLifeProfile.formatInr(getFounderEquityValueInr(save))}\n")
                    append("Team Size: $team employees\n")
                    append("Product Version: v$prodLv.0\n")
                    append("Shark Tank Backed: ${if (sharkBacked) "YES 🦈" else "Bootstrapped"}\n")
                    append("Stock Exchange Status: ${if (isPublic) "Listed on NSE/BSE 🔔" else "Private Ltd"}")
                }
                DesiTheme.showInfoSheet(activity, "📊 $name Cap Table", report)
            }
        )

        DesiTheme.showChoiceSheet(activity, "🦄 $name — FOUNDER HQ", subtitle, choices)
    }

    private fun launchLiveSharkTankPitch(activity: Activity, engine: DesiEngine, onDone: () -> Unit) {
        val save = engine.save
        save.edit().putBoolean("kt_shark_pitched_year", true).apply()

        val name = getStartupName(save)
        val valL = getValuationLakhs(save).coerceAtLeast(25L)
        val eq = getEquityPercent(save)
        val speakingLv = DesiRealismManager.getSkillLevel(save, "speaking")

        val dialog = Dialog(activity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val offerEquity = Random.nextInt(5, 16).coerceAtMost((eq - 10).coerceAtLeast(5))
        val sharkIdx = Random.nextInt(SHARKS.size)
        val leadShark = SHARKS[sharkIdx]
        val offerLakhs = ((valL * offerEquity / 100.0) * leadShark.third * (1.0 + speakingLv * 0.05))
            .roundToLong().coerceIn(25L, 25_000L)
        val dealPossible = Random.nextInt(100) < (68 + speakingLv * 4 + engine.getFame() / 4)

        lateinit var feedView: TextView
        lateinit var offerBox: TextView
        lateinit var acceptBtn: TextView
        lateinit var walkBtn: TextView

        val card = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            background = DesiTheme.rounded(DesiTheme.BG_SURFACE, 24, activity, strokeColor = DesiTheme.GOLD, strokeDp = 1)
            setPadding(DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 18), DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 18))

            addView(DesiTheme.pill(activity, "🦈 LIVE BHARAT SHARK TANK", DesiTheme.BG_CARD_ALT, DesiTheme.GOLD, strokeColor = DesiTheme.BORDER_GOLD))
            addView(DesiTheme.label(activity, "PITCHING: ${name.uppercase()}", 19f, DesiTheme.TEXT_PRIMARY, bold = true, gravity = Gravity.CENTER).apply {
                setPadding(0, DesiTheme.dp(activity, 10), 0, DesiTheme.dp(activity, 4))
            })

            feedView = DesiTheme.label(activity, "🎤 Stepping onto the red carpet in front of the Sharks...", 13f, DesiTheme.TEXT_SECONDARY, gravity = Gravity.CENTER).apply {
                setLineSpacing(4f, 1.14f)
                setPadding(0, DesiTheme.dp(activity, 4), 0, DesiTheme.dp(activity, 12))
            }
            addView(feedView)

            offerBox = DesiTheme.label(activity, "⏳ SHARKS ARE EVALUATING...", 18f, DesiTheme.GOLD, bold = true, gravity = Gravity.CENTER).apply {
                background = DesiTheme.rounded(DesiTheme.BG_CARD, 16, activity, strokeColor = DesiTheme.BORDER_SUBTLE)
                setPadding(DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 14))
            }
            addView(offerBox, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                setMargins(0, 0, 0, DesiTheme.dp(activity, 14))
            })

            acceptBtn = DesiTheme.primaryButton(activity, "⏳  WAITING FOR OFFER...") {}
            acceptBtn.isEnabled = false
            acceptBtn.alpha = 0.5f
            addView(acceptBtn, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                setMargins(0, 0, 0, DesiTheme.dp(activity, 8))
            })

            walkBtn = DesiTheme.secondaryButton(activity, "WALK AWAY & BOOTSTRAP") {
                dialog.dismiss()
                engine.applyDelta(
                    fameDelta = 5,
                    happinessDelta = 2,
                    logText = "🦈 Pitched $name on Bharat Shark Tank and walked away to keep 100% control! (+5 TV Fame)"
                )
                onDone()
            }
            walkBtn.isEnabled = false
            walkBtn.alpha = 0.5f
            addView(walkBtn, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
        }

        val wrap = LinearLayout(activity).apply {
            setPadding(DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 14))
            addView(card, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
        }
        dialog.setContentView(wrap)
        dialog.window?.setLayout((activity.resources.displayMetrics.widthPixels * 0.95f).toInt(), LinearLayout.LayoutParams.WRAP_CONTENT)
        dialog.show()
        LiveAnimations.popIn(card)

        val handler = Handler(Looper.getMainLooper())
        val lines = mutableListOf<String>()
        val otherSharks = SHARKS.filterIndexed { i, _ -> i != sharkIdx }

        handler.postDelayed({
            lines.add("${otherSharks[0].first}: \"Great energy! What are your unit economics?\"")
            feedView.text = lines.joinToString("\n")
            DesiSoundFX.tap()
        }, 550L)

        handler.postDelayed({
            lines.add("${otherSharks[1].first}: \"Not my expertise right now — for that reason, I'm out!\"")
            feedView.text = lines.joinToString("\n")
            DesiSoundFX.tap()
        }, 1250L)

        handler.postDelayed({
            if (dealPossible) {
                lines.add("${leadShark.first}: \"I LOVE this Bharat story! Let's make a deal!\"")
                feedView.text = lines.joinToString("\n")
                offerBox.text = "🤝 OFFER: ${formatValuation(offerLakhs)} for $offerEquity% Equity!"
                offerBox.setTextColor(DesiTheme.STAT_HAPPY)
                LiveAnimations.bounceTap(offerBox)
                LiveAnimations.hapticCelebrate(offerBox)
                DesiSoundFX.celebrate()

                acceptBtn.isEnabled = true
                acceptBtn.alpha = 1f
                acceptBtn.text = "🤝  SHAKE HANDS & TAKE DEAL"
                acceptBtn.setOnClickListener {
                    dialog.dismiss()
                    val cashAdded = (offerLakhs * 1_00_000L).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
                    val postMoneyVal = ((offerLakhs * 100L) / offerEquity).coerceAtLeast((valL * 155L) / 100L)
                    save.edit()
                        .putLong("kt_startup_val_lakhs", postMoneyVal)
                        .putInt("kt_startup_equity", (eq - offerEquity).coerceAtLeast(10))
                        .putBoolean("kt_startup_shark_deal", true)
                        .apply()

                    engine.applyDelta(
                        cashDelta = cashAdded,
                        fameDelta = 14,
                        happinessDelta = 16,
                        logText = "🦈 SHARK TANK DEAL CLOSED! ${leadShark.first} invested ${formatValuation(offerLakhs)} in $name for $offerEquity% (Post-money: ${formatValuation(postMoneyVal)}).",
                        celebrate = "SHARK TANK DEAL!"
                    )
                    onDone()
                }
            } else {
                lines.add("${leadShark.first}: \"Valuation is too high today — I'm out!\"")
                feedView.text = lines.joinToString("\n")
                offerBox.text = "😬 NO DEAL — BUT YOUR PITCH WENT VIRAL!"
                offerBox.setTextColor(DesiTheme.SAFFRON)
                DesiSoundFX.alert()
                acceptBtn.visibility = android.view.View.GONE
            }
            walkBtn.isEnabled = true
            walkBtn.alpha = 1f
            walkBtn.text = if (dealPossible) "WALK AWAY & KEEP EQUITY" else "CLOSE (+5 TV FAME)"
        }, 2050L)
    }

    private fun launchLiveIpoBellCeremony(activity: Activity, engine: DesiEngine, onDone: () -> Unit) {
        val save = engine.save
        val name = getStartupName(save)
        val preVal = getValuationLakhs(save)
        val eq = getEquityPercent(save)
        val listingGainPct = Random.nextInt(45, 145)
        val postVal = (preVal * (100 + listingGainPct)) / 100L
        val cashoutPct = minOf(25, eq / 2).coerceAtLeast(5)
        val cashoutInr = ((postVal * 1_00_000L) * cashoutPct / 100L).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()

        val dialog = Dialog(activity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        lateinit var tickerVal: TextView
        lateinit var gainBadge: TextView

        val card = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            background = DesiTheme.rounded(DesiTheme.BG_SURFACE, 24, activity, strokeColor = DesiTheme.GOLD, strokeDp = 2)
            setPadding(DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 18))

            addView(DesiTheme.pill(activity, "🔔 DALAL STREET NSE / BSE IPO BELL", DesiTheme.BG_CARD_ALT, DesiTheme.GOLD, strokeColor = DesiTheme.BORDER_GOLD))
            addView(DesiTheme.label(activity, "${name.uppercase()} GOES PUBLIC!", 20f, DesiTheme.TEXT_PRIMARY, bold = true, gravity = Gravity.CENTER).apply {
                setPadding(0, DesiTheme.dp(activity, 12), 0, DesiTheme.dp(activity, 8))
            })

            tickerVal = DesiTheme.label(activity, formatValuation(preVal), 34f, DesiTheme.GOLD, bold = true, gravity = Gravity.CENTER).apply {
                background = DesiTheme.rounded(DesiTheme.BG_CARD, 18, activity, strokeColor = DesiTheme.BORDER_GOLD)
                setPadding(DesiTheme.dp(activity, 18), DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 18), DesiTheme.dp(activity, 14))
            }
            addView(tickerVal, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))

            gainBadge = DesiTheme.label(activity, "Opening bell ringing...", 15f, DesiTheme.STAT_HAPPY, bold = true, gravity = Gravity.CENTER).apply {
                setPadding(0, DesiTheme.dp(activity, 12), 0, DesiTheme.dp(activity, 16))
            }
            addView(gainBadge)

            val btn = DesiTheme.primaryButton(activity, "🔔  RING BELL & CASH OUT ${DesiLifeProfile.formatInr(cashoutInr.toLong())}") {
                dialog.dismiss()
                save.edit()
                    .putLong("kt_startup_val_lakhs", postVal)
                    .putInt("kt_startup_equity", (eq - cashoutPct).coerceAtLeast(5))
                    .putBoolean("kt_startup_ipo_done", true)
                    .apply()

                engine.applyDelta(
                    cashDelta = cashoutInr,
                    fameDelta = 25,
                    happinessDelta = 22,
                    logText = "🔔 RANG THE NSE/BSE IPO BELL FOR $name! Listing pop: +$listingGainPct% (${formatValuation(postVal)}). Cashed out ${DesiLifeProfile.formatInr(cashoutInr.toLong())}!",
                    celebrate = "🔔 IPO LISTING BOOM!"
                )
                onDone()
            }
            addView(btn, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
        }

        val wrap = LinearLayout(activity).apply {
            setPadding(DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 14))
            addView(card, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
        }
        dialog.setContentView(wrap)
        dialog.window?.setLayout((activity.resources.displayMetrics.widthPixels * 0.95f).toInt(), LinearLayout.LayoutParams.WRAP_CONTENT)
        dialog.show()
        LiveAnimations.popIn(card)

        ValueAnimator.ofFloat(preVal.toFloat(), postVal.toFloat()).apply {
            duration = 1400L
            interpolator = DecelerateInterpolator()
            addUpdateListener { anim ->
                val cur = (anim.animatedValue as Float).toLong()
                tickerVal.text = formatValuation(cur)
                if (cur >= postVal) {
                    gainBadge.text = "🚀 BUMPER LISTING GAIN: +$listingGainPct% ON DAY 1!"
                    LiveAnimations.hapticCelebrate(tickerVal)
                    DesiSoundFX.celebrate()
                }
            }
            start()
        }
    }

    fun onAnnualUpdate(engine: DesiEngine) {
        val save = engine.save
        save.edit()
            .putInt("kt_startup_actions_year", 0)
            .putBoolean("kt_shark_pitched_year", false)
            .apply()

        if (!hasStartup(save)) return
        val valL = getValuationLakhs(save)
        val eq = getEquityPercent(save)
        val econMult = DesiEconomyNewsEngine.getPhase(save).hustleMultiplier
        val driftPct = ((Random.nextInt(-6, 34)) * econMult).toInt()
        val newVal = (valL * (100 + driftPct) / 100L).coerceAtLeast(10L)
        save.edit().putLong("kt_startup_val_lakhs", newVal).apply()

        // Annual founder dividend once startup scales past ₹2 Cr valuation
        if (newVal >= 200L) {
            val dividend = (((newVal * 1_00_000L) * 0.03 * (eq / 100.0)).toLong())
                .coerceIn(50_000L, 5_00_00_000L).toInt()
            engine.money = (engine.money.toLong() + dividend).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
            engine.addLifeEvent("🦄 ${getStartupName(save)} grew to ${formatValuation(newVal)} (Dividend: +${DesiLifeProfile.formatInr(dividend.toLong())}).")
        }
    }
}
