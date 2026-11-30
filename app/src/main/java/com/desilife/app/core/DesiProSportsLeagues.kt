package com.desilife.app.core

import android.app.Activity
import android.content.SharedPreferences
import com.desilife.app.engine.DesiLifeProfile
import com.desilife.app.engine.SpecialTalent
import com.desilife.app.ui.DesiDialogChoice
import com.desilife.app.ui.DesiLiveHubAction
import com.desilife.app.ui.DesiLiveStatPill
import com.desilife.app.ui.DesiSoundFX
import com.desilife.app.ui.DesiTheme
import kotlin.random.Random

object DesiProSportsLeagues {

    private data class LeagueSport(
        val id: String,
        val emoji: String,
        val leagueName: String,
        val roleTitle: String,
        val franchises: List<String>,
        val baseAnnualContract: Int,
        val needsHighIntel: Boolean = false
    )

    private val SPORTS = listOf(
        LeagueSport("PKL", "🤼", "Pro Kabaddi League (PKL)", "Star Kabaddi Raider", listOf("Bengaluru Bulls", "U Mumba", "Patna Pirates", "Jaipur Pink Panthers"), 14_00_000),
        LeagueSport("ISL", "⚽", "Indian Super League (ISL)", "ISL Pro Footballer", listOf("Bengaluru FC", "Mohun Bagan SG", "Mumbai City FC", "Kerala Blasters"), 18_00_000),
        LeagueSport("PBL", "🏸", "Premier Badminton League (PBL)", "National Shuttle Ace", listOf("Hyderabad Hunters", "Bengaluru Raptors", "Mumbai Rockets", "Chennai Superstarz"), 16_00_000),
        LeagueSport("CHESS", "♟️", "World Chess Grandmaster Circuit", "Indian Chess Grandmaster", listOf("Chennai Chess Kings", "Bengaluru Mind Masters", "Mumbai Knights", "Delhi Gambit Club"), 22_00_000, needsHighIntel = true)
    )

    fun hasContract(save: SharedPreferences): Boolean =
        !(save.getString("kt_sprt_id", "") ?: "").isEmpty()

    private fun getActiveSport(save: SharedPreferences): LeagueSport? {
        val id = save.getString("kt_sprt_id", "") ?: ""
        return SPORTS.firstOrNull { it.id == id }
    }

    fun getSportId(save: SharedPreferences): String =
        save.getString("kt_sprt_id", "") ?: ""

    fun getFranchiseName(save: SharedPreferences): String =
        save.getString("kt_sprt_team", "") ?: ""

    fun getRoleTitle(save: SharedPreferences): String =
        getActiveSport(save)?.roleTitle ?: "Pro Athlete"

    fun getFormRating(save: SharedPreferences): Int =
        save.getInt("kt_sprt_form", 62).coerceIn(10, 100)

    fun getTrophies(save: SharedPreferences): Int =
        save.getInt("kt_sprt_trophies", 0).coerceAtLeast(0)

    fun getAnnualContract(save: SharedPreferences): Int =
        save.getInt("kt_sprt_salary", 0).coerceAtLeast(0)

    fun getSummary(save: SharedPreferences): String {
        val sp = getActiveSport(save)
        return if (sp == null) {
            "Pro Kabaddi (PKL), ISL Football, Badminton & World Chess Grandmaster!"
        } else {
            "${sp.emoji} ${getFranchiseName(save)} (${sp.id}) • 🏆 ${getTrophies(save)} Trophy(s)"
        }
    }

    fun openProSportsHub(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        if (!DesiWorldSync.guardFreeCitizen(activity, engine, "Indian Pro Sports Leagues")) return
        if (engine.age < 15) {
            DesiTheme.showInfoSheet(activity, "🏅 Pro Indian Sports Leagues", "Franchise league trials unlock at age 15!")
            return
        }

        val save = engine.save
        if (!hasContract(save)) {
            val choices = SPORTS.map { sp ->
                val reqNote = if (sp.needsHighIntel) "Needs Smarts 72%+" else "Needs Health 65%+"
                DesiDialogChoice(sp.emoji, "${sp.leagueName} Trials", "$reqNote • Base Contract: ${DesiLifeProfile.formatInr(sp.baseAnnualContract.toLong())}/yr") {
                    val ok = if (sp.needsHighIntel) engine.intelligence >= 72 else engine.health >= 65
                    if (!ok) {
                        DesiSoundFX.alert()
                        DesiTheme.showInfoSheet(activity, "Trial Requirements", "${sp.leagueName} requires ${if (sp.needsHighIntel) "72%+ Intelligence" else "65%+ Physical Health"}.")
                    } else {
                        val team = sp.franchises.random()
                        val bonus = if (engine.getTalent() == SpecialTalent.CRICKET) 1.20 else 1.0
                        val sal = (sp.baseAnnualContract * bonus).toInt()
                        save.edit()
                            .putString("kt_sprt_id", sp.id)
                            .putString("kt_sprt_team", team)
                            .putInt("kt_sprt_salary", sal)
                            .putInt("kt_sprt_form", 66)
                            .apply()
                        engine.applyDelta(
                            cashDelta = sal / 4,
                            fameDelta = 7,
                            happinessDelta = 14,
                            logText = "${sp.emoji} Drafted by $team in the ${sp.leagueName} (${DesiLifeProfile.formatInr(sal.toLong())}/yr)!",
                            celebrate = "DRAFTED TO $team!"
                        )
                        onShellSync()
                        openProSportsHub(activity, engine, onShellSync)
                    }
                }
            }
            DesiTheme.showChoiceSheet(
                activity,
                "🏅 INDIAN FRANCHISE SPORTS LEAGUES",
                "Sign with a pro Kabaddi, Football, Badminton, or World Chess franchise!",
                choices
            )
            return
        }

        val sp = getActiveSport(save)!!
        DesiTheme.showLiveActionHub(
            activity = activity,
            title = "${sp.emoji} ${getFranchiseName(save).uppercase()} (${sp.id})",
            subtitleProvider = {
                "${sp.roleTitle} • Trophies: 🏆 ${getTrophies(save)} • Season Matches: ${save.getInt("kt_sprt_matches_yr", 0)}/2"
            },
            statsProvider = {
                listOf(
                    DesiLiveStatPill("⚡ Form", "${getFormRating(save)}%", DesiTheme.GOLD),
                    DesiLiveStatPill("🏆 Cups", "${getTrophies(save)}", DesiTheme.STAT_HAPPY),
                    DesiLiveStatPill("💰 Pay/yr", DesiLifeProfile.formatInr(getAnnualContract(save).toLong()), DesiTheme.STAT_SMARTS)
                )
            },
            actionsProvider = {
                val form = getFormRating(save)
                val matchesYr = save.getInt("kt_sprt_matches_yr", 0)
                val trainYr = save.getInt("kt_sprt_train_yr", 0)
                val list = mutableListOf<DesiLiveHubAction>()

                list.add(
                    DesiLiveHubAction(
                        "🏋️",
                        if (sp.id == "CHESS") "Grandmaster Endgame Prep & Engine Analysis (Free)" else "High-Performance Conditioning & Drills (Free)",
                        if (trainYr >= 2) "⏳ Already completed 2 training camps this year"
                        else "Form +12%, ${if (sp.id == "CHESS") "Smarts +4%" else "Health +5%"}!"
                    ) {
                        if (trainYr >= 2) {
                            DesiSoundFX.alert()
                            "⏳ Max 2 intense training camps per year. Age up!"
                        } else {
                            val nf = (form + 12).coerceAtMost(100)
                            save.edit().putInt("kt_sprt_form", nf).putInt("kt_sprt_train_yr", trainYr + 1).apply()
                            engine.applyDelta(
                                healthDelta = if (sp.id == "CHESS") 1 else 5,
                                intelDelta = if (sp.id == "CHESS") 4 else 1,
                                stressDelta = -4,
                                logText = "🏋️ Sharpened form with ${getFranchiseName(save)} (Match Form: $nf%)."
                            )
                            onShellSync()
                            "⚡ Peak form! Match Rating climbed to $nf%."
                        }
                    }
                )

                list.add(
                    DesiLiveHubAction(
                        "🏆",
                        "PLAY ${sp.id} CHAMPIONSHIP FINALS & ASIAN CUP!",
                        if (matchesYr >= 2) "⏳ Season matches completed (2/2) — age up!"
                        else "Win the Franchise Trophy + ₹4L–₹18L Match Bonus + Fame!"
                    ) {
                        if (matchesYr >= 2) {
                            DesiSoundFX.alert()
                            "⏳ Already played 2 championship fixtures this year. Age up!"
                        } else {
                            save.edit().putInt("kt_sprt_matches_yr", matchesYr + 1).apply()
                            val winChance = (35 + form / 2 + if (engine.getTalent() == SpecialTalent.CRICKET) 10 else 0).coerceIn(25, 92)
                            if (Random.nextInt(100) < winChance) {
                                val cups = getTrophies(save) + 1
                                val bonus = 4_00_000 + cups * 1_80_000
                                val newSalary = (getAnnualContract(save) * 1.18).toInt().coerceAtMost(2_50_00_000)
                                save.edit()
                                    .putInt("kt_sprt_trophies", cups)
                                    .putInt("kt_sprt_salary", newSalary)
                                    .apply()
                                DesiWorldSync.pushBreakingHeadline(
                                    save,
                                    "🏆 ${sp.id} CHAMPIONS: ${engine.playerName.uppercase()} LEADS ${getFranchiseName(save).uppercase()} TO GLORY!"
                                )
                                engine.applyDelta(
                                    cashDelta = bonus,
                                    fameDelta = 12,
                                    happinessDelta = 15,
                                    logText = "🏆 WON THE ${sp.leagueName.uppercase()} TITLE WITH ${getFranchiseName(save)}! Prize: ${DesiLifeProfile.formatInr(bonus.toLong())}!",
                                    celebrate = "🏆 ${sp.id} CHAMPION!"
                                )
                                onShellSync()
                                "🏆 CHAMPIONS! Lifted Trophy #$cups (+${DesiLifeProfile.formatInr(bonus.toLong())}) & contract boosted!"
                            } else {
                                engine.applyDelta(
                                    cashDelta = 1_00_000,
                                    fameDelta = 3,
                                    happinessDelta = -3,
                                    logText = "🏅 Reached the ${sp.id} Semifinals with ${getFranchiseName(save)} (Runner-up share: ₹1,00,000)."
                                )
                                onShellSync()
                                "🏅 Hard-fought semifinal run! Earned ₹1,00,000 appearance bonus."
                            }
                        }
                    }
                )

                list.add(
                    DesiLiveHubAction("🚪", "Retire from ${sp.leagueName}", "Step down from active franchise play") {
                        save.edit().putString("kt_sprt_id", "").putInt("kt_sprt_salary", 0).apply()
                        engine.applyDelta(stressDelta = -10, logText = "🚪 Retired from active ${sp.leagueName} competition.")
                        onShellSync()
                        "Retired cleanly from ${sp.leagueName}."
                    }
                )

                list
            },
            onClose = { onShellSync() }
        )
    }

    fun onAnnualUpdate(engine: DesiEngine) {
        val save = engine.save
        save.edit()
            .putInt("kt_sprt_matches_yr", 0)
            .putInt("kt_sprt_train_yr", 0)
            .apply()

        if (!hasContract(save) || DesiWorldSync.isJailed(save)) return
        val sal = getAnnualContract(save)
        if (sal > 0 && engine.age < 42) {
            engine.money = (engine.money.toLong() + sal).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
            engine.addLifeEvent("🏅 ${getFranchiseName(save)} (${getSportId(save)}) annual pro contract: +${DesiLifeProfile.formatInr(sal.toLong())}.")
        }
    }
}
