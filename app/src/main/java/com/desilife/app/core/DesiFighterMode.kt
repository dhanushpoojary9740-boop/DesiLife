package com.desilife.app.core

import android.app.Activity
import android.content.SharedPreferences
import com.desilife.app.engine.DesiLifeProfile
import com.desilife.app.ui.DesiDialogChoice
import com.desilife.app.ui.DesiLiveHubAction
import com.desilife.app.ui.DesiLiveStatPill
import com.desilife.app.ui.DesiSoundFX
import com.desilife.app.ui.DesiTheme
import kotlin.random.Random

object DesiFighterMode {

    enum class FightStyle(val emoji: String, val label: String, val beats: String) {
        KUSHTI("🤼", "Kushti Grappling", "Beats Striking / Boxing"),
        STRIKING("🥊", "Boxing / Muay Thai", "Beats Kalaripayattu / Agile"),
        KALARI_MMA("🥋", "Kalaripayattu / MMA", "Beats Kushti Grappling");

        companion object {
            fun fromName(name: String?): FightStyle =
                entries.firstOrNull { it.name == name } ?: KUSHTI
        }
    }

    private data class FightOpponent(
        val name: String,
        val league: String,
        val style: FightStyle,
        val difficulty: Int,
        val purseInr: Int,
        val isTitleFight: Boolean
    )

    private val OPPONENTS = listOf(
        FightOpponent("Bheem Pehlwan (Haryana)", "Akhada Dangal", FightStyle.KUSHTI, 42, 45_000, false),
        FightOpponent("Raju 'The Hammer' (Punjab)", "Pro Kabaddi & Combat", FightStyle.STRIKING, 58, 1_80_000, false),
        FightOpponent("Arjun Nair (Kerala)", "Indian MMA Circuit", FightStyle.KALARI_MMA, 70, 5_50_000, true),
        FightOpponent("Viktor 'Iron' Koval (Global)", "Asian Fight Night", FightStyle.STRIKING, 80, 18_00_000, false),
        FightOpponent("Champ 'The Sultan' (World Title)", "World Octagon Championship", FightStyle.KUSHTI, 88, 55_00_000, true)
    )

    fun getStyle(save: SharedPreferences): FightStyle =
        FightStyle.fromName(save.getString("kt_fight_style", ""))

    fun hasJoined(save: SharedPreferences): Boolean =
        !(save.getString("kt_fight_style", "") ?: "").isEmpty()

    fun getWins(save: SharedPreferences): Int = save.getInt("kt_fight_wins", 0)
    fun getLosses(save: SharedPreferences): Int = save.getInt("kt_fight_losses", 0)
    fun getBelts(save: SharedPreferences): Int = save.getInt("kt_fight_belts", 0)
    fun getPower(save: SharedPreferences): Int = save.getInt("kt_fight_power", 45).coerceIn(10, 100)

    fun getSummary(save: SharedPreferences): String {
        if (!hasJoined(save)) return "Kushti, Kabaddi & World MMA Octagon • Style Counters & Belts!"
        return "${getStyle(save).emoji} ${getWins(save)}W-${getLosses(save)}L • 🏆 ${getBelts(save)} Belt(s) • Power ${getPower(save)}"
    }

    fun openFighterArenaHub(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        if (!DesiWorldSync.guardFreeCitizen(activity, engine, "Pro Kushti & MMA Octagon")) return
        if (engine.age < 16) {
            DesiTheme.showInfoSheet(activity, "🥊 Pro Kushti & MMA Mode", "Akhada & Combat Leagues unlock at age 16!")
            return
        }

        val save = engine.save
        if (!hasJoined(save)) {
            val choices = FightStyle.entries.map { st ->
                DesiDialogChoice(st.emoji, "Train ${st.label}", "${st.beats} • Akhada / Gym registration: ₹5,000") {
                    if (engine.money < 5_000) {
                        DesiTheme.showInfoSheet(activity, "Training Fee", "Joining the combat academy costs ₹5,000.")
                        return@DesiDialogChoice
                    }
                    save.edit()
                        .putString("kt_fight_style", st.name)
                        .putInt("kt_fight_power", 50)
                        .apply()
                    engine.applyDelta(
                        cashDelta = -5_000,
                        healthDelta = 8,
                        looksDelta = 4,
                        happinessDelta = 10,
                        logText = "${st.emoji} Entered Pro Combat Training in ${st.label}!",
                        celebrate = "FIGHTER DEBUT!"
                    )
                    onShellSync()
                    openFighterArenaHub(activity, engine, onShellSync)
                }
            }
            DesiTheme.showChoiceSheet(
                activity,
                "🥊 CHOOSE YOUR COMBAT STYLE",
                "Every style has a 'Strong Against' counter edge in the Octagon!",
                choices
            )
            return
        }

        DesiTheme.showLiveActionHub(
            activity = activity,
            title = "🥊 PRO KUSHTI, KABADDI & MMA OCTAGON",
            subtitleProvider = {
                val st = getStyle(save)
                "${st.emoji} ${st.label} (${st.beats}) • Record: ${getWins(save)}W-${getLosses(save)}L • Fights yr: ${save.getInt("kt_fights_year", 0)}/2"
            },
            statsProvider = {
                listOf(
                    DesiLiveStatPill("💪 Power", "${getPower(save)}/100", DesiTheme.GOLD),
                    DesiLiveStatPill("🏆 Belts", "${getBelts(save)}", DesiTheme.STAT_HAPPY),
                    DesiLiveStatPill("❤️ Health", "${engine.health}%", if (engine.health < 40) DesiTheme.STAT_HEALTH else DesiTheme.STAT_SMARTS)
                )
            },
            actionsProvider = {
                val fightsYr = save.getInt("kt_fights_year", 0)
                val list = mutableListOf<DesiLiveHubAction>()

                list.add(
                    DesiLiveHubAction("🏋️", "Akhada Mud-Pit & Sparring Camp (₹3,000)", "Combat Power +10, Health +4, Looks +3 (2/yr)") {
                        val camps = save.getInt("kt_fight_camps_year", 0)
                        when {
                            camps >= 2 -> {
                                DesiSoundFX.alert()
                                "⏳ Already completed 2 brutal fight camps this year!"
                            }
                            engine.money < 3_000 -> {
                                DesiSoundFX.alert()
                                "⚠️ Coach & protein diet camp costs ₹3,000."
                            }
                            else -> {
                                val np = (getPower(save) + 10).coerceAtMost(100)
                                save.edit()
                                    .putInt("kt_fight_power", np)
                                    .putInt("kt_fight_camps_year", camps + 1)
                                    .apply()
                                engine.applyDelta(
                                    cashDelta = -3_000,
                                    healthDelta = 4,
                                    looksDelta = 3,
                                    stressDelta = -4,
                                    logText = "🏋️ Crushed a brutal Akhada & MMA sparring camp (Combat Power: $np/100)."
                                )
                                onShellSync()
                                "💪 Combat Power surged to $np/100!"
                            }
                        }
                    }
                )

                OPPONENTS.forEach { opp ->
                    val diffTag = "Diff ${opp.difficulty} • ${opp.style.emoji} ${opp.style.label}"
                    val titleTag = if (opp.isTitleFight) "🏆 TITLE: " else "🥊 "
                    list.add(
                        DesiLiveHubAction(
                            opp.style.emoji,
                            "$titleTag${opp.name} (${DesiLifeProfile.formatInr(opp.purseInr.toLong())})",
                            "${opp.league} • $diffTag"
                        ) {
                            when {
                                fightsYr >= 2 -> {
                                    DesiSoundFX.alert()
                                    "⏳ Medical suspension: max 2 pro bouts per year. Age up!"
                                }
                                engine.health < 35 -> {
                                    DesiSoundFX.alert()
                                    "🏥 Ringside doctor won't clear you under 35% Health! Visit Hospital first."
                                }
                                else -> {
                                    openBoutStrategySheet(activity, engine, opp, onShellSync)
                                    "🔔 Stepping into the ${opp.league} ring vs ${opp.name}!"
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

    private fun openBoutStrategySheet(
        activity: Activity,
        engine: DesiEngine,
        opp: FightOpponent,
        onShellSync: () -> Unit
    ) {
        val choices = listOf(
            DesiDialogChoice("🤼", "Kushti Takedown & Ground Control", "Strong vs Boxing/Striking • Weak vs Kalari/MMA") {
                resolveBout(activity, engine, opp, FightStyle.KUSHTI, onShellSync)
            },
            DesiDialogChoice("🥊", "Heavy Boxing Combinations & Low Kicks", "Strong vs Kalari/MMA • Weak vs Kushti Grappling") {
                resolveBout(activity, engine, opp, FightStyle.STRIKING, onShellSync)
            },
            DesiDialogChoice("🥋", "Kalaripayattu Counter-Locks & Flying Knee", "Strong vs Kushti Grappling • Weak vs Striking") {
                resolveBout(activity, engine, opp, FightStyle.KALARI_MMA, onShellSync)
            }
        )
        DesiTheme.showChoiceSheet(
            activity,
            "🔔 FIGHT NIGHT VS ${opp.name.uppercase()}",
            "Opponent Style: ${opp.style.emoji} ${opp.style.label} (Diff ${opp.difficulty}) — Pick the right counter move!",
            choices
        )
    }

    private fun resolveBout(
        activity: Activity,
        engine: DesiEngine,
        opp: FightOpponent,
        chosenMove: FightStyle,
        onShellSync: () -> Unit
    ) {
        val save = engine.save
        save.edit().putInt("kt_fights_year", save.getInt("kt_fights_year", 0) + 1).apply()

        val countered = (chosenMove == FightStyle.KUSHTI && opp.style == FightStyle.STRIKING) ||
            (chosenMove == FightStyle.STRIKING && opp.style == FightStyle.KALARI_MMA) ||
            (chosenMove == FightStyle.KALARI_MMA && opp.style == FightStyle.KUSHTI)

        val styleMatchBonus = if (chosenMove == getStyle(save)) 8 else 0
        val counterBonus = if (countered) 18 else if (chosenMove == opp.style) 0 else -10
        val playerScore = (getPower(save) * 0.65 + engine.health * 0.35 + styleMatchBonus + counterBonus).toInt()
        val winChance = (50 + (playerScore - opp.difficulty)).coerceIn(15, 92)
        val won = Random.nextInt(100) < winChance

        if (won) {
            val newWins = getWins(save) + 1
            val newBelts = getBelts(save) + if (opp.isTitleFight) 1 else 0
            save.edit()
                .putInt("kt_fight_wins", newWins)
                .putInt("kt_fight_belts", newBelts)
                .putInt("kt_fight_power", (getPower(save) + 4).coerceAtMost(100))
                .apply()

            if (opp.isTitleFight) {
                DesiWorldSync.pushBreakingHeadline(save, "🏆 KNOCKOUT! ${engine.playerName.uppercase()} WINS ${opp.league.uppercase()} CHAMPIONSHIP BELT!")
            }
            val method = listOf("Round 1 Knockout!", "Unanimous Decision!", "Signature Kushti Submission!").random()
            engine.applyDelta(
                cashDelta = opp.purseInr,
                fameDelta = if (opp.isTitleFight) 18 else 6,
                happinessDelta = if (opp.isTitleFight) 16 else 9,
                healthDelta = -Random.nextInt(4, 11),
                logText = "🥊 VICTORY vs ${opp.name} via $method Purse: ${DesiLifeProfile.formatInr(opp.purseInr.toLong())}" +
                    if (opp.isTitleFight) " 🏆 NEW CHAMPION!" else ".",
                celebrate = if (opp.isTitleFight) "🏆 WORLD CHAMPION!" else "KNOCKOUT WIN!"
            )
            DesiTheme.showInfoSheet(
                activity,
                if (opp.isTitleFight) "🏆 AND NEW CHAMPION!" else "🥊 KNOCKOUT VICTORY!",
                "Defeated ${opp.name} via $method\n${if (countered) "⚡ Perfect Style Counter Bonus!\n" else ""}Fight Purse: ${DesiLifeProfile.formatInr(opp.purseInr.toLong())}"
            )
        } else {
            val showMoney = (opp.purseInr * 0.20).toInt()
            save.edit().putInt("kt_fight_losses", getLosses(save) + 1).apply()
            engine.applyDelta(
                cashDelta = showMoney,
                healthDelta = -Random.nextInt(12, 22),
                happinessDelta = -6,
                stressDelta = 8,
                logText = "🥊 Lost a tough bout against ${opp.name} (Show money: ${DesiLifeProfile.formatInr(showMoney.toLong())})."
            )
            DesiTheme.showInfoSheet(
                activity,
                "🥊 Tough Loss in the Octagon",
                "${opp.name} edged you out! Show purse: ${DesiLifeProfile.formatInr(showMoney.toLong())}.\nTip: Match your counter style & train at the Akhada camp!"
            )
        }
        onShellSync()
    }

    fun onAnnualUpdate(engine: DesiEngine) {
        val save = engine.save
        save.edit()
            .putInt("kt_fights_year", 0)
            .putInt("kt_fight_camps_year", 0)
            .apply()
        val belts = getBelts(save)
        if (belts > 0 && engine.age < 42) {
            val sponsor = belts * 6_00_000
            engine.money = (engine.money.toLong() + sponsor).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
            engine.addLifeEvent("🥊 Pro Fighter PPV & gear endorsements ($belts Belt): +${DesiLifeProfile.formatInr(sponsor.toLong())}.")
        }
    }
}
