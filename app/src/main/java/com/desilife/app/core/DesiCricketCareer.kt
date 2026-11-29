package com.desilife.app.core

import android.app.Activity
import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.Window
import android.widget.LinearLayout
import android.widget.TextView
import com.desilife.app.engine.DesiLifeProfile
import com.desilife.app.engine.SpecialTalent
import com.desilife.app.ui.DesiDialogChoice
import com.desilife.app.ui.DesiTheme
import com.desilife.app.ui.LiveAnimations
import kotlin.random.Random

object DesiCricketCareer {

    private val FRANCHISES = listOf(
        "🔴 Bengaluru Royals",
        "🔵 Mumbai Titans",
        "🟡 Chennai Kings",
        "🟣 Kolkata Knights",
        "🧡 Hyderabad Sunrisers",
        "💗 Jaipur Royals",
        "❤️ Punjab Lions",
        "🔷 Delhi Capitals"
    )

    fun getLevel(engine: DesiEngine): Int = engine.save.getInt("kt_pro_cricket_lv", 0)

    fun getLevelTitle(lv: Int): String = when (lv) {
        1 -> "District Tennis-Ball Star"
        2 -> "Ranji Trophy State Player"
        3 -> "IPL Franchise Star"
        4 -> "🇮🇳 Team India International"
        else -> "Amateur"
    }

    fun getTeamName(engine: DesiEngine): String =
        engine.save.getString("kt_pro_cricket_team", "No Franchise") ?: "No Franchise"

    fun openProCricketHub(activity: Activity, engine: DesiEngine, onDone: () -> Unit) {
        if (engine.age < 14) {
            DesiTheme.showInfoSheet(activity, "🏟️ Pro Cricket & IPL Career", "Pro cricket academies & trials unlock at age 14!")
            return
        }

        val save = engine.save
        val lv = getLevel(engine)
        val team = getTeamName(engine)
        val runs = save.getInt("kt_pro_cricket_runs", 0)
        val wickets = save.getInt("kt_pro_cricket_wkts", 0)
        val trophies = save.getInt("kt_pro_cricket_trophies", 0)
        val contract = save.getInt("kt_pro_cricket_salary", 0)

        val subtitle = if (lv == 0) {
            "Join District League → Ranji Trophy → LIVE IPL Auction → Team India!"
        } else {
            "${getLevelTitle(lv)} • $team • $runs Runs / $wickets Wkts • 🏆 $trophies"
        }

        val choices = mutableListOf<DesiDialogChoice>()

        if (lv == 0) {
            choices.add(
                DesiDialogChoice("🎾", "Join District Cricket Academy (₹2,000)", "Kickstart your path toward the IPL Auction") {
                    if (engine.money < 2000) {
                        DesiTheme.showInfoSheet(activity, "Kit Fee", "Academy kit & registration costs ₹2,000.")
                        return@DesiDialogChoice
                    }
                    save.edit()
                        .putInt("kt_pro_cricket_lv", 1)
                        .putString("kt_pro_cricket_team", "District Strikers XI")
                        .putInt("kt_pro_cricket_salary", 60_000)
                        .apply()
                    engine.applyDelta(
                        cashDelta = -2000,
                        healthDelta = 6,
                        happinessDelta = 10,
                        logText = "🏏 Signed for District Strikers XI as an all-rounder!",
                        celebrate = "CRICKET CAREER BEGINS!"
                    )
                    onDone()
                }
            )
        } else {
            choices.add(
                DesiDialogChoice("🏏", "Play This Year's Season", "Earn runs, wickets, match bonus & chase the Trophy!") {
                    playCricketSeason(activity, engine, onDone)
                }
            )
            if (lv == 1) {
                choices.add(
                    DesiDialogChoice("🏅", "Try Out for State Ranji Trophy Squad", "Needs Health 65%+ or Cricket Skill Lv 3+") {
                        val skill = DesiRealismManager.getSkillLevel(save, "cricket")
                        if (engine.health >= 65 || skill >= 3 || engine.getTalent() == SpecialTalent.CRICKET) {
                            save.edit()
                                .putInt("kt_pro_cricket_lv", 2)
                                .putString("kt_pro_cricket_team", "Karnataka State Ranji XI")
                                .putInt("kt_pro_cricket_salary", 4_50_000)
                                .apply()
                            engine.applyDelta(
                                fameDelta = 8,
                                happinessDelta = 12,
                                logText = "🏅 Selected for the Ranji Trophy State Squad (₹4.5L/yr)!",
                                celebrate = "RANJI TROPHY CAP!"
                            )
                            onDone()
                        } else {
                            DesiTheme.showInfoSheet(activity, "Selectors' Note", "Improve your Health (65%+) or train Cricket Skill to Lv 3 first!")
                        }
                    }
                )
            }
            if (lv == 2 && engine.age >= 17) {
                choices.add(
                    DesiDialogChoice("🔨", "ENTER LIVE IPL MEGA AUCTION!", "Watch rival franchises bid for you live in ₹ Crores!") {
                        launchLiveIplAuction(activity, engine, onDone)
                    }
                )
            }
            if (lv == 3 && (runs >= 1200 || wickets >= 40 || engine.getFame() >= 55)) {
                choices.add(
                    DesiDialogChoice("🇮🇳", "Earn Team India National Cap!", "Represent India in World Cups & Bilateral Series") {
                        save.edit()
                            .putInt("kt_pro_cricket_lv", 4)
                            .putInt("kt_pro_cricket_salary", maxOf(contract, 3_50_00_000))
                            .apply()
                        engine.applyDelta(
                            fameDelta = 22,
                            happinessDelta = 20,
                            logText = "🇮🇳 DREAM COME TRUE! Earned the Team India Blue Cap!",
                            celebrate = "TEAM INDIA CAP!"
                        )
                        onDone()
                    }
                )
            }
        }

        choices.add(
            DesiDialogChoice("📊", "View Career Cricket Scorecard", "Salary: ${DesiLifeProfile.formatInr(contract.toLong())}/yr") {
                val card = buildString {
                    append("Rank: ${getLevelTitle(lv)}\n")
                    append("Team / Franchise: $team\n")
                    append("Annual Contract: ${DesiLifeProfile.formatInr(contract.toLong())}\n\n")
                    append("Career Runs: $runs\n")
                    append("Career Wickets: $wickets\n")
                    append("Championship Trophies: 🏆 $trophies")
                }
                DesiTheme.showInfoSheet(activity, "🏏 Pro Cricket Scorecard", card)
            }
        )

        DesiTheme.showChoiceSheet(activity, "🏟️ PRO CRICKET & IPL CAREER", subtitle, choices)
    }

    private fun launchLiveIplAuction(activity: Activity, engine: DesiEngine, onDone: () -> Unit) {
        val dialog = Dialog(activity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val isProdigy = engine.getTalent() == SpecialTalent.CRICKET
        val skillLv = DesiRealismManager.getSkillLevel(engine.save, "cricket")
        val targetLakhs = (
            Random.nextInt(40, 280) +
                skillLv * 45 +
                engine.getFame() * 4 +
                if (isProdigy) 350 else 0
            ).coerceIn(50, 1850) // ₹50 Lakh to ₹18.50 Crore!

        val contenders = FRANCHISES.shuffled().take(3)
        val winner = contenders.first()

        lateinit var priceView: TextView
        lateinit var bidderView: TextView
        lateinit var doneBtn: TextView

        val card = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            background = DesiTheme.rounded(DesiTheme.BG_SURFACE, 24, activity, strokeColor = DesiTheme.GOLD, strokeDp = 1)
            setPadding(DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 18))

            addView(DesiTheme.pill(activity, "🔨 LIVE IPL MEGA AUCTION", DesiTheme.BG_CARD_ALT, DesiTheme.GOLD, strokeColor = DesiTheme.BORDER_GOLD))
            addView(DesiTheme.label(activity, engine.playerName.uppercase(), 20f, DesiTheme.TEXT_PRIMARY, bold = true, gravity = Gravity.CENTER).apply {
                setPadding(0, DesiTheme.dp(activity, 10), 0, DesiTheme.dp(activity, 4))
            })
            addView(DesiTheme.label(activity, "All-Rounder • Base Price ₹20 Lakh", 12f, DesiTheme.TEXT_SECONDARY, gravity = Gravity.CENTER).apply {
                setPadding(0, 0, 0, DesiTheme.dp(activity, 14))
            })

            priceView = DesiTheme.label(activity, "₹20 Lakh", 34f, DesiTheme.GOLD, bold = true, gravity = Gravity.CENTER).apply {
                background = DesiTheme.rounded(DesiTheme.BG_CARD, 18, activity, strokeColor = DesiTheme.BORDER_SUBTLE)
                setPadding(DesiTheme.dp(activity, 18), DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 18), DesiTheme.dp(activity, 14))
            }
            addView(priceView, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))

            bidderView = DesiTheme.label(activity, "Opening bid on the floor...", 14f, DesiTheme.STAT_HAPPY, bold = true, gravity = Gravity.CENTER).apply {
                setPadding(0, DesiTheme.dp(activity, 12), 0, DesiTheme.dp(activity, 16))
            }
            addView(bidderView)

            doneBtn = DesiTheme.primaryButton(activity, "⏳  BIDDING IN PROGRESS...") {}
            doneBtn.isEnabled = false
            doneBtn.alpha = 0.55f
            addView(doneBtn, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
        }

        val wrap = LinearLayout(activity).apply {
            setPadding(DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 14))
            addView(card, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
        }
        dialog.setContentView(wrap)
        dialog.window?.setLayout((activity.resources.displayMetrics.widthPixels * 0.95f).toInt(), LinearLayout.LayoutParams.WRAP_CONTENT)
        dialog.show()
        LiveAnimations.popIn(card)

        // Step-by-step live paddle bidding animation!
        val handler = Handler(Looper.getMainLooper())
        val steps = 7
        for (step in 1..steps) {
            handler.postDelayed({
                val curLakhs = if (step == steps) targetLakhs else (20 + ((targetLakhs - 20) * step / steps))
                val formatted = if (curLakhs >= 100) {
                    val cr = curLakhs / 100.0
                    String.format("₹%.2f Crore", cr)
                } else {
                    "₹$curLakhs Lakh"
                }
                priceView.text = formatted
                LiveAnimations.bounceTap(priceView)

                if (step < steps) {
                    val bidder = contenders[step % contenders.size]
                    bidderView.text = "🙋 Paddle raised by $bidder!"
                } else {
                    bidderView.text = "🔨 SOLD TO $winner!"
                    bidderView.setTextColor(DesiTheme.GOLD)
                    LiveAnimations.hapticCelebrate(priceView)
                    doneBtn.isEnabled = true
                    doneBtn.alpha = 1f
                    doneBtn.text = "🏆  SIGN FRANCHISE CONTRACT"
                    doneBtn.setOnClickListener {
                        dialog.dismiss()
                        val salaryInr = (targetLakhs.toLong() * 1_00_000L).coerceAtMost(20_00_00_000L).toInt()
                        val signingBonus = (salaryInr * 0.35).toInt()
                        engine.save.edit()
                            .putInt("kt_pro_cricket_lv", 3)
                            .putString("kt_pro_cricket_team", winner)
                            .putInt("kt_pro_cricket_salary", salaryInr)
                            .apply()
                        engine.applyDelta(
                            cashDelta = signingBonus,
                            fameDelta = 18,
                            happinessDelta = 18,
                            logText = "🔨 SOLD IN IPL AUCTION to $winner for $formatted/yr! Signing bonus: ${DesiLifeProfile.formatInr(signingBonus.toLong())}.",
                            celebrate = "SOLD TO $winner!"
                        )
                        onDone()
                    }
                }
            }, step * 420L)
        }
    }

    private fun playCricketSeason(activity: Activity, engine: DesiEngine, onDone: () -> Unit) {
        val save = engine.save
        if (save.getBoolean("kt_pro_cricket_played_year", false)) {
            DesiTheme.showInfoSheet(activity, "Season Finished", "You already played this year's tournament season. Age up for the next season!")
            return
        }
        save.edit().putBoolean("kt_pro_cricket_played_year", true).apply()

        val lv = getLevel(engine)
        val skill = DesiRealismManager.getSkillLevel(save, "cricket")
        val runsAdded = Random.nextInt(180, 520) + skill * 35 + (lv * 40)
        val wktsAdded = Random.nextInt(6, 22) + skill * 2
        val wonCup = Random.nextInt(100) < (16 + skill * 4 + if (engine.getTalent() == SpecialTalent.CRICKET) 18 else 0)

        val salary = save.getInt("kt_pro_cricket_salary", 60_000)
        val bonus = if (wonCup) (salary * 0.30).toInt() else 0
        val totalEarned = (salary.toLong() + bonus).coerceAtMost(25_00_00_000L).toInt()

        save.edit()
            .putInt("kt_pro_cricket_runs", save.getInt("kt_pro_cricket_runs", 0) + runsAdded)
            .putInt("kt_pro_cricket_wkts", save.getInt("kt_pro_cricket_wkts", 0) + wktsAdded)
            .putInt("kt_pro_cricket_trophies", save.getInt("kt_pro_cricket_trophies", 0) + if (wonCup) 1 else 0)
            .apply()

        val team = getTeamName(engine)
        val cupText = if (wonCup) " 🏆 CHAMPIONS! Lifted the trophy with $team!" else ""
        engine.applyDelta(
            cashDelta = totalEarned,
            healthDelta = 4,
            fameDelta = if (wonCup) 12 else 4,
            happinessDelta = if (wonCup) 15 else 6,
            logText = "🏏 Pro Season ($team): $runsAdded runs & $wktsAdded wickets (+${DesiLifeProfile.formatInr(totalEarned.toLong())}).$cupText",
            celebrate = if (wonCup) "🏆 CHAMPIONS!" else null
        )
        DesiTheme.showInfoSheet(
            activity,
            if (wonCup) "🏆 SEASON CHAMPIONS!" else "🏏 Season Summary",
            "Team: $team\nRuns Scored: $runsAdded\nWickets Taken: $wktsAdded\nEarnings: ${DesiLifeProfile.formatInr(totalEarned.toLong())}$cupText"
        )
        onDone()
    }

    fun onAnnualReset(engine: DesiEngine) {
        engine.save.edit().putBoolean("kt_pro_cricket_played_year", false).apply()
        // Retirement at age 40
        if (getLevel(engine) > 0 && engine.age >= 40) {
            val team = getTeamName(engine)
            engine.save.edit().putInt("kt_pro_cricket_lv", 0).putString("kt_pro_cricket_team", "Retired Legend").apply()
            engine.addLifeEvent("🏏 Retired from professional cricket ($team) to a standing ovation!")
        }
    }
}
