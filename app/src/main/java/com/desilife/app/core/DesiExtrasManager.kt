package com.desilife.app.core

import android.app.Activity
import com.desilife.app.engine.DesiLifeProfile
import com.desilife.app.engine.SpecialTalent
import com.desilife.app.ui.DesiDialogChoice
import com.desilife.app.ui.DesiTheme
import kotlin.random.Random

object DesiExtrasManager {

    fun openMindAndBodyHub(activity: Activity, engine: DesiEngine, onDone: () -> Unit) {
        val choices = listOf(
            DesiDialogChoice("🏋️", "Hit the Gym (₹1,500)", "Health +7, Looks +5, Stress -6") {
                val sessions = engine.save.getInt("kt_gym_sessions_year", 0)
                if (sessions >= 3) {
                    DesiTheme.showInfoSheet(activity, "🏋️ Rest Day Needed", "You already trained 3 times this year. Rest up until next year!")
                } else if (engine.money < 1500) {
                    DesiTheme.showInfoSheet(activity, "Budget Short", "You need ₹1,500 for gym training.")
                } else {
                    engine.save.edit().putInt("kt_gym_sessions_year", sessions + 1).apply()
                    engine.applyDelta(cashDelta = -1500, healthDelta = 7, looksDelta = 5, stressDelta = -6, happinessDelta = 4,
                        logText = "🏋️ Crushed a workout at the gym!")
                    onDone()
                }
            },
            DesiDialogChoice("🧘", "Yoga & Meditation (Free)", "Stress -12, Health +4, Karma +3") {
                engine.applyDelta(healthDelta = 4, stressDelta = -12, happinessDelta = 5, karmaDelta = 3,
                    logText = "🧘 Practised Surya Namaskar and meditation.")
                onDone()
            },
            DesiDialogChoice("📚", "Read Books at Library (Free)", "Smarts +6, Stress -4") {
                engine.applyDelta(intelDelta = 6, stressDelta = -4, happinessDelta = 3,
                    logText = "📚 Read psychology, finance & fiction books at the library.")
                onDone()
            },
            DesiDialogChoice("💈", "Salon & Styling Makeover (₹3,000)", "Looks +8, Happiness +6") {
                if (engine.money < 3000) {
                    DesiTheme.showInfoSheet(activity, "Budget Short", "You need ₹3,000 for a salon makeover.")
                } else {
                    engine.applyDelta(cashDelta = -3000, looksDelta = 8, happinessDelta = 6,
                        logText = "💈 Got a sharp salon makeover and fresh outfit!")
                    onDone()
                }
            },
            DesiDialogChoice("🪷", "Visit Temple / Donate Charity (₹2,000)", "Karma +12, Stress -10, Happiness +6") {
                if (engine.money < 2000) {
                    DesiTheme.showInfoSheet(activity, "Budget Short", "Temple annadanam donation requires ₹2,000 cash.")
                    return@DesiDialogChoice
                }
                engine.applyDelta(cashDelta = -2000, karmaDelta = 12, stressDelta = -10, happinessDelta = 6,
                    logText = "🪷 Visited a serene temple and donated ₹2,000 to annadanam.")
                onDone()
            },
            DesiDialogChoice("🎬", "Catch a First-Day-First-Show Movie (₹600)", "Happiness +9, Stress -7") {
                if (engine.money < 600) {
                    DesiTheme.showInfoSheet(activity, "Budget Short", "Movie tickets & popcorn cost ₹600.")
                } else {
                    engine.applyDelta(cashDelta = -600, happinessDelta = 9, stressDelta = -7,
                        logText = "🎬 Enjoyed a blockbuster movie with popcorn!")
                    onDone()
                }
            }
        )
        DesiTheme.showChoiceSheet(activity, "🧘 MIND, BODY & SELF-CARE", "Level up your looks, smarts, health & inner peace", choices)
    }

    fun openCricketClub(activity: Activity, engine: DesiEngine, onDone: () -> Unit) {
        if (engine.age < 8) {
            DesiTheme.showInfoSheet(activity, "🏏 Desi Cricket Club", "Local cricket tournaments open at age 8!")
            return
        }
        val matchesPlayed = engine.save.getInt("kt_cricket_matches_year", 0)
        val isProdigy = engine.getTalent() == SpecialTalent.CRICKET
        val skill = ((engine.health * 0.45) + (engine.happiness * 0.25) + if (isProdigy) 28.0 else 5.0).toInt().coerceIn(20, 98)

        val choices = listOf(
            DesiDialogChoice("🎾", "Play Local Tennis-Ball Tournament (₹500 entry)", "Win cash prize, Health +5, Fame +2 (Skill: $skill%)") {
                if (matchesPlayed >= 2) {
                    DesiTheme.showInfoSheet(activity, "🏏 Match Limit", "You already played 2 tournaments this year. Age up for the next season!")
                    return@DesiDialogChoice
                }
                if (engine.money < 500) {
                    DesiTheme.showInfoSheet(activity, "Entry Fee", "Entry fee is ₹500.")
                    return@DesiDialogChoice
                }
                engine.save.edit().putInt("kt_cricket_matches_year", matchesPlayed + 1).apply()
                val win = Random.nextInt(100) < skill
                if (win) {
                    val prize = Random.nextInt(3000, 15000)
                    engine.applyDelta(cashDelta = prize - 500, healthDelta = 5, happinessDelta = 10, fameDelta = 3,
                        logText = "🏆 Player of the Match! Won a local tennis-ball cricket cup (+${DesiLifeProfile.formatInr(prize.toLong())}).",
                        celebrate = "Tournament MVP!")
                    DesiTheme.showInfoSheet(activity, "🏆 Match Winner!", "You took 3 wickets and smashed a quickfire 42*!\nPrize Money: ${DesiLifeProfile.formatInr(prize.toLong())}")
                } else {
                    engine.applyDelta(cashDelta = -500, healthDelta = 4, happinessDelta = 2,
                        logText = "🏏 Played hard in a local tennis-ball cricket tournament.")
                    DesiTheme.showInfoSheet(activity, "🏏 Close Match!", "Your squad fought hard till the final over but fell short by 6 runs. Health +4!")
                }
                onDone()
            },
            DesiDialogChoice("🏟️", "Attend State / IPL Franchise Trials (Age 16+)", "Break into pro cricket for huge ₹ contracts & Fame!") {
                if (engine.age < 16) {
                    DesiTheme.showInfoSheet(activity, "Too Young", "State & IPL trials open at age 16.")
                    return@DesiDialogChoice
                }
                if (matchesPlayed >= 2) {
                    DesiTheme.showInfoSheet(activity, "Season Done", "Trials reopen next year!")
                    return@DesiDialogChoice
                }
                engine.save.edit().putInt("kt_cricket_matches_year", matchesPlayed + 1).apply()
                val chance = (skill - 35 + if (isProdigy) 22 else 0).coerceIn(10, 82)
                if (Random.nextInt(100) < chance) {
                    val contract = Random.nextInt(5_00_000, 35_00_000)
                    engine.applyDelta(cashDelta = contract, fameDelta = 18, happinessDelta = 18, healthDelta = 5,
                        logText = "🏟️ SELECTED IN PRO CRICKET AUCTION! Signed a ${DesiLifeProfile.formatInr(contract.toLong())} contract!",
                        celebrate = "IPL Auction Pick!")
                    DesiTheme.showInfoSheet(activity, "🏟️ SOLD IN AUCTION!", "Scouts loved your bowling & finishing skills!\nContract: ${DesiLifeProfile.formatInr(contract.toLong())}\nFame +18!")
                } else {
                    engine.applyDelta(healthDelta = 4, happinessDelta = -2,
                        logText = "🏏 Attended state cricket trials — scouts told you to keep grinding.")
                    DesiTheme.showInfoSheet(activity, "Keep Grinding", "Tough competition at the nets! Boost your Health & try again next season.")
                }
                onDone()
            }
        )
        DesiTheme.showChoiceSheet(activity, "🏏 DESI CRICKET CLUB", "From gully tennis-ball tournaments to franchise auctions", choices)
    }

    fun openDesiLottery(activity: Activity, engine: DesiEngine, onDone: () -> Unit) {
        if (engine.age < 18) {
            DesiTheme.showInfoSheet(activity, "🎰 Desi Lottery", "State lottery tickets unlock at age 18.")
            return
        }
        val bought = engine.save.getInt("kt_lottery_tickets_year", 0)
        val karmaBoost = (engine.getKarma() - 50) / 10

        val choices = listOf(
            DesiDialogChoice("🎟️", "Weekly State Ticket (₹500)", "Jackpot up to ₹5,00,000") {
                playLottery(activity, engine, bought, 500, 12 + karmaBoost, 5000, 5_00_000, "State Lottery", onDone)
            },
            DesiDialogChoice("🪔", "Diwali Bumper Draw (₹5,000)", "Mega Jackpot up to ₹1 Crore!") {
                playLottery(activity, engine, bought, 5000, 7 + karmaBoost, 25000, 1_00_00_000, "Diwali Bumper Draw", onDone)
            }
        )
        DesiTheme.showChoiceSheet(activity, "🎰 DESI BUMPER LOTTERY", "Higher hidden Karma improves your luck!", choices)
    }

    private fun playLottery(
        activity: Activity,
        engine: DesiEngine,
        bought: Int,
        cost: Int,
        winPercent: Int,
        minWin: Int,
        maxWin: Int,
        label: String,
        onDone: () -> Unit
    ) {
        if (bought >= 3) {
            DesiTheme.showInfoSheet(activity, "Limit Reached", "Maximum 3 lottery tickets per year.")
            return
        }
        if (engine.money < cost) {
            DesiTheme.showInfoSheet(activity, "Insufficient Cash", "Ticket costs ${DesiLifeProfile.formatInr(cost.toLong())}.")
            return
        }
        engine.save.edit().putInt("kt_lottery_tickets_year", bought + 1).apply()
        val roll = Random.nextInt(100)
        if (roll < winPercent.coerceIn(3, 25)) {
            val jackpot = if (roll == 0) maxWin else Random.nextInt(minWin, (maxWin / 4).coerceAtLeast(minWin + 1000))
            engine.applyDelta(cashDelta = jackpot - cost, happinessDelta = 15,
                logText = "🎰 WON ${DesiLifeProfile.formatInr(jackpot.toLong())} in the $label!",
                celebrate = "JACKPOT!")
            DesiTheme.showInfoSheet(activity, "🎉 LOTTERY WINNER!", "Your ticket matched!\nPrize: ${DesiLifeProfile.formatInr(jackpot.toLong())}")
        } else {
            engine.applyDelta(cashDelta = -cost, happinessDelta = -1,
                logText = "🎟️ Bought a $label ticket (${DesiLifeProfile.formatInr(cost.toLong())}) — no luck.")
            DesiTheme.showInfoSheet(activity, "Better Luck Next Time", "Your numbers didn't match this draw.")
        }
        onDone()
    }
}
