package com.desilife.app.core

import android.app.Activity
import android.app.Dialog
import android.content.SharedPreferences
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
import com.desilife.app.ui.DesiLiveHubAction
import com.desilife.app.ui.DesiLiveStatPill
import com.desilife.app.ui.DesiPremiumFx
import com.desilife.app.ui.DesiSoundFX
import com.desilife.app.ui.DesiTheme
import com.desilife.app.ui.LiveAnimations
import com.desilife.app.ui.LiveElectionRaceView
import kotlin.random.Random

object DesiElectionArena {

    private data class OfficeTier(
        val level: Int,
        val title: String,
        val minAge: Int,
        val depositInr: Int,
        val annualSalaryInr: Int,
        val fameGain: Int
    )

    private val OFFICES = listOf(
        OfficeTier(1, "City Corporator / Panchayat Head", 21, 50_000, 4_50_000, 8),
        OfficeTier(2, "MLA (Vidhan Sabha)", 25, 4_00_000, 14_00_000, 16),
        OfficeTier(3, "MP (Lok Sabha)", 25, 15_00_000, 26_00_000, 24),
        OfficeTier(4, "Chief Minister", 28, 40_00_000, 48_00_000, 32),
        OfficeTier(5, "🇮🇳 Prime Minister of India", 32, 1_00_00_000, 85_00_000, 45)
    )

    private val SYMBOLS = listOf(
        "🦁 Jan Shakti Party",
        "⚡ Nava Bharat Front",
        "🌾 Kisan & Tech Alliance",
        "🪷 Bharatiya Pragati Dal",
        "⭐ Independent People's Voice"
    )

    private val RIVALS = listOf(
        "Rajeshwar Rao", "Meenakshi Devi", "Pratap Singhania",
        "Subramanya Hegde", "Vikramaditya Deshmukh", "Satyapal Verma"
    )

    fun getOfficeLevel(save: SharedPreferences): Int =
        save.getInt("kt_pol_level", 0).coerceIn(0, 5)

    fun getOfficeTitle(save: SharedPreferences): String {
        val lv = getOfficeLevel(save)
        return OFFICES.firstOrNull { it.level == lv }?.title ?: "Ordinary Citizen"
    }

    fun getApproval(save: SharedPreferences): Int =
        save.getInt("kt_pol_approval", 60).coerceIn(0, 100)

    fun getSummary(save: SharedPreferences): String {
        val lv = getOfficeLevel(save)
        val wins = save.getInt("political_election_wins", 0)
        return if (lv == 0) {
            "Contest Corporator → MLA → MP → CM → Prime Minister (Live EVM Count!)"
        } else {
            "${getOfficeTitle(save)} • Approval: ${getApproval(save)}% • $wins Win(s)"
        }
    }

    fun openElectionArenaHub(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        if (engine.age < 21) {
            DesiTheme.showInfoSheet(activity, "🏛️ Indian Election Arena", "Contesting local & national Indian elections unlocks at age 21!")
            return
        }

        val save = engine.save
        val party = save.getString("kt_pol_party", "") ?: ""

        if (party.isEmpty()) {
            val choices = SYMBOLS.map { sym ->
                DesiDialogChoice("🏛️", sym, "Register your political banner & symbol") {
                    save.edit()
                        .putString("kt_pol_party", sym)
                        .putString("political_party", sym)
                        .putInt("kt_pol_approval", 58)
                        .apply()
                    engine.applyDelta(
                        fameDelta = 3,
                        happinessDelta = 6,
                        logText = "🏛️ Entered Indian politics under the banner of $sym!"
                    )
                    onShellSync()
                    openElectionArenaHub(activity, engine, onShellSync)
                }
            }
            DesiTheme.showChoiceSheet(
                activity,
                "🏛️ CHOOSE YOUR POLITICAL BANNER",
                "Pick a party or launch as an Independent candidate",
                choices
            )
            return
        }

        DesiTheme.showLiveActionHub(
            activity = activity,
            title = "🏛️ BHARAT ELECTION & GOVERNANCE ARENA",
            subtitleProvider = {
                val p = save.getString("kt_pol_party", "Independent") ?: "Independent"
                val wins = save.getInt("political_election_wins", 0)
                "$p • Office: ${getOfficeTitle(save)} • $wins Election Win(s)"
            },
            statsProvider = {
                val lv = getOfficeLevel(save)
                val sal = OFFICES.firstOrNull { it.level == lv }?.annualSalaryInr ?: 0
                listOf(
                    DesiLiveStatPill("📊 Approval", "${getApproval(save)}%", if (getApproval(save) >= 55) DesiTheme.STAT_HAPPY else DesiTheme.STAT_HEALTH),
                    DesiLiveStatPill("🌟 Fame", "${engine.getFame()}%", DesiTheme.GOLD),
                    DesiLiveStatPill("💼 Salary/yr", if (sal > 0) DesiLifeProfile.formatInr(sal.toLong()) else "₹0", DesiTheme.STAT_SMARTS)
                )
            },
            actionsProvider = {
                val list = mutableListOf<DesiLiveHubAction>()
                val curLv = getOfficeLevel(save)
                val nextTier = OFFICES.firstOrNull { it.level == curLv + 1 }

                if (nextTier != null) {
                    val alreadyRan = save.getBoolean("kt_pol_ran_year", false)
                    val eligibility = if (engine.age < nextTier.minAge) {
                        "Unlocks at Age ${nextTier.minAge} • Deposit: ${DesiLifeProfile.formatInr(nextTier.depositInr.toLong())}"
                    } else if (alreadyRan) {
                        "Already contested an election this year — age up for next cycle"
                    } else {
                        "LIVE EVM Vote Counting! Campaign cost: ${DesiLifeProfile.formatInr(nextTier.depositInr.toLong())}"
                    }
                    list.add(
                        DesiLiveHubAction("🗳️", "Contest for ${nextTier.title}", eligibility) {
                            when {
                                engine.age < nextTier.minAge -> {
                                    DesiSoundFX.alert()
                                    "⚠️ Minimum constitutional age for ${nextTier.title} is ${nextTier.minAge}."
                                }
                                alreadyRan -> {
                                    DesiSoundFX.alert()
                                    "⏳ Election cycle already completed this year. Age up!"
                                }
                                engine.money < nextTier.depositInr -> {
                                    DesiSoundFX.alert()
                                    "⚠️ Campaign war-chest needs ${DesiLifeProfile.formatInr(nextTier.depositInr.toLong())}."
                                }
                                else -> {
                                    launchCampaignPicker(activity, engine, nextTier, onShellSync)
                                    "🗳️ Campaign rally launched for ${nextTier.title}!"
                                }
                            }
                        }
                    )
                }

                if (curLv > 0) {
                    val schemes = listOf(
                        Triple("🛣️", "Approve Coastal Highway & Metro Project", "Approval +10%, Fame +4%, Karma +5"),
                        Triple("💻", "Launch Free Youth AI & Skill Mission", "Approval +12%, Smarts +2, Karma +8"),
                        Triple("🚀", "Pass Startup Tax Holiday & UPI Global Bill", "Approval +9%, Fame +5%, Economy Boost")
                    )
                    val billUsed = save.getBoolean("kt_pol_bill_year", false)
                    schemes.forEach { (ico, title, sub) ->
                        list.add(
                            DesiLiveHubAction(ico, title, if (billUsed) "Already passed a flagship bill this year" else sub) {
                                if (billUsed) {
                                    DesiSoundFX.alert()
                                    "⏳ Parliament/Assembly session complete for this year. Age up!"
                                } else {
                                    save.edit()
                                        .putBoolean("kt_pol_bill_year", true)
                                        .putInt("kt_pol_approval", (getApproval(save) + Random.nextInt(7, 14)).coerceAtMost(100))
                                        .apply()
                                    engine.applyDelta(
                                        fameDelta = 4,
                                        karmaDelta = 6,
                                        happinessDelta = 6,
                                        logText = "$ico Passed flagship bill as ${getOfficeTitle(save)}: $title!"
                                    )
                                    onShellSync()
                                    "✅ Bill Passed! Public approval surged to ${getApproval(save)}%!"
                                }
                            }
                        )
                    }
                }

                list.add(
                    DesiLiveHubAction("🎤", "Host Public Townhall & Jansampark (₹25,000)", "Approval +8%, Fame +3%, Karma +4") {
                        if (engine.money < 25_000) {
                            DesiSoundFX.alert()
                            "⚠️ Townhall logistics cost ₹25,000."
                        } else {
                            save.edit().putInt("kt_pol_approval", (getApproval(save) + 8).coerceAtMost(100)).apply()
                            engine.applyDelta(
                                cashDelta = -25_000,
                                fameDelta = 3,
                                karmaDelta = 4,
                                happinessDelta = 4,
                                logText = "🎤 Held a packed public townhall connecting with voters."
                            )
                            onShellSync()
                            "🎤 Great public turnout! Approval is now ${getApproval(save)}%."
                        }
                    }
                )

                list
            },
            onClose = { onShellSync() }
        )
    }

    private fun launchCampaignPicker(
        activity: Activity,
        engine: DesiEngine,
        tier: OfficeTier,
        onShellSync: () -> Unit
    ) {
        val strategies = listOf(
            DesiDialogChoice("📱", "Digital Reels & Youth Manifesto Blitz", "Extra boost from high Fame & Smarts") {
                runLiveElectionNight(activity, engine, tier, strategyBonus = engine.getFame() / 8 + engine.intelligence / 12, onShellSync = onShellSync)
            },
            DesiDialogChoice("🚩", "Mega Padyatra & Grassroots Roadshow", "Extra boost from high Karma & Health") {
                runLiveElectionNight(activity, engine, tier, strategyBonus = engine.getKarma() / 7 + engine.health / 12, onShellSync = onShellSync)
            },
            DesiDialogChoice("📺", "Prime-Time TV Debate Challenge", "Extra boost from Silver Tongue / Speaking Skill") {
                val speak = DesiRealismManager.getSkillLevel(engine.save, "speaking")
                runLiveElectionNight(activity, engine, tier, strategyBonus = speak * 2 + if (engine.getTalent() == SpecialTalent.POLITICS) 16 else 4, onShellSync = onShellSync)
            }
        )
        DesiTheme.showChoiceSheet(
            activity,
            "🗳️ CAMPAIGN STRATEGY — ${tier.title.uppercase()}",
            "Pick your election focus before EVM counting begins!",
            strategies
        )
    }

    private fun runLiveElectionNight(
        activity: Activity,
        engine: DesiEngine,
        tier: OfficeTier,
        strategyBonus: Int,
        onShellSync: () -> Unit
    ) {
        val save = engine.save
        save.edit().putBoolean("kt_pol_ran_year", true).apply()
        engine.money = (engine.money - tier.depositInr).coerceAtLeast(0)
        engine.saveGame()

        val rival = RIVALS.random()
        val hasRecord = save.getBoolean("criminal_record", false)
        val talentBoost = if (engine.getTalent() == SpecialTalent.POLITICS) 14 else 0
        val winChance = (
            38 +
                (getApproval(save) / 4) +
                (engine.getFame() / 5) +
                strategyBonus +
                talentBoost -
                (tier.level * 5) -
                if (hasRecord) 12 else 0
            ).coerceIn(18, 92)

        val playerWins = Random.nextInt(100) < winChance
        val finalPlayerPct = if (playerWins) Random.nextInt(51, 67) else Random.nextInt(33, 49)
        val finalRivalPct = 100 - finalPlayerPct

        val dialog = Dialog(activity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val raceView = LiveElectionRaceView(activity, engine.playerName, rival)
        lateinit var statusText: TextView
        lateinit var finishBtn: TextView

        val card = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            background = DesiTheme.rounded(DesiTheme.BG_SURFACE, 24, activity, strokeColor = DesiTheme.GOLD, strokeDp = 2)
            setPadding(DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 18), DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 18))

            addView(DesiTheme.pill(activity, "📺 LIVE EVM VOTE COUNTING STUDIO", DesiTheme.BG_CARD_ALT, DesiTheme.GOLD, strokeColor = DesiTheme.BORDER_GOLD))
            addView(DesiTheme.label(activity, tier.title.uppercase(), 17f, DesiTheme.TEXT_PRIMARY, bold = true, gravity = Gravity.CENTER).apply {
                setPadding(0, DesiTheme.dp(activity, 10), 0, DesiTheme.dp(activity, 8))
            })

            addView(raceView, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                DesiTheme.dp(activity, 154)
            ).apply { setMargins(0, 0, 0, DesiTheme.dp(activity, 10)) })

            statusText = DesiTheme.label(activity, "Counting Postal Ballots & Round 1 EVMs...", 13.5f, DesiTheme.TEXT_SECONDARY, bold = true, gravity = Gravity.CENTER).apply {
                setPadding(0, 0, 0, DesiTheme.dp(activity, 14))
            }
            addView(statusText)

            finishBtn = DesiTheme.primaryButton(activity, "⏳  EVM COUNTING LIVE...") {}
            finishBtn.isEnabled = false
            finishBtn.alpha = 0.55f
            addView(finishBtn, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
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

        // 8-Round Live Animated EVM Counting Broadcast!
        val handler = Handler(Looper.getMainLooper())
        val totalRounds = 8
        for (r in 1..totalRounds) {
            handler.postDelayed({
                val pPct = if (r == totalRounds) finalPlayerPct else (finalPlayerPct + Random.nextInt(-8, 9)).coerceIn(28, 72)
                val rPct = 100 - pPct
                raceView.updateRound(r, totalRounds, pPct, rPct)
                DesiSoundFX.tap()

                if (r < totalRounds) {
                    statusText.text = if (pPct >= rPct) {
                        "Round $r/$totalRounds: 🔥 ${engine.playerName} LEADS by ${pPct - rPct}%!"
                    } else {
                        "Round $r/$totalRounds: ⚡ Nail-biter! $rival edges ahead..."
                    }
                } else {
                    if (playerWins) {
                        statusText.text = "🎉 VICTORY! ELECTED AS ${tier.title.uppercase()} ($finalPlayerPct% vs $finalRivalPct%)!"
                        statusText.setTextColor(DesiTheme.GOLD)
                        DesiSoundFX.celebrate()
                        LiveAnimations.hapticCelebrate(raceView)
                    } else {
                        statusText.text = "📉 DEFEAT: $rival won with $finalRivalPct% — rebuild momentum for next term!"
                        statusText.setTextColor(DesiTheme.STAT_HEALTH)
                        DesiSoundFX.alert()
                    }
                    finishBtn.isEnabled = true
                    finishBtn.alpha = 1f
                    finishBtn.text = if (playerWins) "🏛️  TAKE OATH OF OFFICE" else "CLOSE BROADCAST"
                    finishBtn.setOnClickListener {
                        dialog.dismiss()
                        if (playerWins) {
                            val wins = save.getInt("political_election_wins", 0) + 1
                            save.edit()
                                .putInt("kt_pol_level", tier.level)
                                .putString("political_office", tier.title)
                                .putInt("political_election_wins", wins)
                                .putInt("kt_pol_approval", (getApproval(save) + 14).coerceAtMost(100))
                                .apply()
                            engine.applyDelta(
                                fameDelta = tier.fameGain,
                                happinessDelta = 18,
                                logText = "🏛️ WON ELECTION! Sworn in as ${tier.title} ($finalPlayerPct% vote share)!",
                                celebrate = "ELECTED ${tier.title.uppercase()}!"
                            )
                        } else {
                            engine.applyDelta(
                                fameDelta = 3,
                                happinessDelta = -6,
                                stressDelta = 8,
                                logText = "🗳️ Lost ${tier.title} election to $rival ($finalPlayerPct% vs $finalRivalPct%)."
                            )
                        }
                        onShellSync()
                    }
                }
            }, r * 360L)
        }
    }

    fun onAnnualUpdate(engine: DesiEngine) {
        val save = engine.save
        save.edit()
            .putBoolean("kt_pol_ran_year", false)
            .putBoolean("kt_pol_bill_year", false)
            .apply()

        val lv = getOfficeLevel(save)
        if (lv <= 0) return

        val office = OFFICES.firstOrNull { it.level == lv } ?: return
        engine.money = (engine.money.toLong() + office.annualSalaryInr).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
        val drift = Random.nextInt(-6, 7)
        val newApp = (getApproval(save) + drift).coerceIn(10, 100)
        save.edit()
            .putInt("kt_pol_approval", newApp)
            .putInt("political_years", save.getInt("political_years", 0) + 1)
            .apply()
        engine.addLifeEvent("🏛️ Served as ${office.title} (Salary: +${DesiLifeProfile.formatInr(office.annualSalaryInr.toLong())}, Approval: $newApp%).")
    }
}
