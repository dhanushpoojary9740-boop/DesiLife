package com.desilife.app.engine

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.content.SharedPreferences
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.Window
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Toast
import com.desilife.app.core.DesiFighterMode
import com.desilife.app.core.DesiFilmProductionStudio
import com.desilife.app.core.DesiWildlifeSanctuary
import com.desilife.app.core.DesiArmedForces
import com.desilife.app.core.DesiCyberOps
import com.desilife.app.core.DesiFashionRunway
import com.desilife.app.core.DesiJobsDirectory
import com.desilife.app.core.DesiCivicMovements
import com.desilife.app.core.DesiHospitalSurgeon
import com.desilife.app.core.DesiMysticAcademy
import com.desilife.app.core.DesiRhythmConcert
import com.desilife.app.core.DesiCruiseCaptain
import com.desilife.app.core.DesiNightLord
import com.desilife.app.core.DesiRoyalDynasty
import com.desilife.app.core.DesiProSportsLeagues
import com.desilife.app.core.DesiUnderworldJobs
import com.desilife.app.core.DesiMusicProducer
import com.desilife.app.core.DesiOutdoorsHub
import com.desilife.app.core.DesiYogaAshram
import com.desilife.app.core.DesiPhilanthropyTrust
import com.desilife.app.core.DesiSpaceAgency
import com.desilife.app.core.DesiSpyAgency
import com.desilife.app.core.DesiStartupTank
import com.desilife.app.core.DesiWorldSync
import com.desilife.app.ui.DesiDialogChoice
import com.desilife.app.ui.DesiPremiumFx
import com.desilife.app.ui.DesiTheme
import com.desilife.app.ui.LiveAnimations
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlin.random.Random

object LegacyRibbonManager {

    private val gson = Gson()
    private val CHILD_REGEX = Regex("^(.*?)\\s*\\(Age\\s+(\\d+)\\)$")

    data class ChildHeir(val name: String, val age: Int)

    data class LineageEntry(
        val generation: Int,
        val fullName: String,
        val livedYears: Int,
        val peakNetWorth: Long,
        val ribbon: String,
        val causeOfDeath: String
    )

    interface LegacyCallbacks {
        fun onResetAllGamePrefs()
        fun onStartNextGeneration(
            childName: String,
            childAge: Int,
            inheritedCash: Int,
            newIntelligence: Int,
            nextGeneration: Int,
            inheritedTalent: SpecialTalent,
            parentName: String
        )
        fun onStartFreshLife()
    }

    @JvmStatic
    fun parseChildren(save: SharedPreferences): List<ChildHeir> {
        val raw = save.getString("family_children", "") ?: ""
        if (raw.isBlank()) return emptyList()
        return raw.split("|").mapNotNull { token ->
            val trimmed = token.trim()
            val match = CHILD_REGEX.find(trimmed)
            if (match != null) {
                ChildHeir(match.groupValues[1].trim(), match.groupValues[2].toIntOrNull() ?: 0)
            } else if (trimmed.isNotEmpty()) {
                ChildHeir(trimmed, 18)
            } else null
        }
    }

    @JvmStatic
    fun openLegacyHub(activity: Activity, save: SharedPreferences) {
        val mode = save.getString("kt_will_mode", "SPLIT_EQUALLY") ?: "SPLIT_EQUALLY"
        val chosen = save.getString("kt_chosen_heir", "") ?: ""
        val children = parseChildren(save)
        val grandkids = save.getInt("kt_grandchildren_count", 0)

        DesiTheme.showChoiceSheet(
            activity,
            "📜 LEGACY, WILL & HALL OF FAME",
            "Will Mode: $mode • Children: ${children.size} • Grandchildren: $grandkids",
            listOf(
                DesiDialogChoice("📜", "Edit Last Will & Testament", "Current setting: $mode") {
                    openWillDialog(activity, save)
                },
                DesiDialogChoice("🏆", "View Ribbons & Hall of Fame", "See every completed generation & unlocked Ribbon") {
                    showHallOfFameDialog(activity)
                },
                DesiDialogChoice("👨‍👩‍👧", "View Eligible Heirs (${children.size})", "Heirs inherit cash, Trust FDs & physical Heirlooms") {
                    val msg = if (children.isEmpty()) {
                        "You have no children yet. Start a family in the Family Household studio to continue your Dynasty!"
                    } else {
                        "Current Will Mode: $mode" +
                            (if (mode == "SOLE_HEIR" && chosen.isNotEmpty()) " (Sole Heir: $chosen)" else "") +
                            "\nGrandchildren: $grandkids\n\nEligible Heirs:\n" +
                            children.joinToString("\n") { "• ${it.name} (Age ${it.age})" }
                    }
                    DesiTheme.showInfoSheet(activity, "👨‍👩‍👧 Family Heirs & Lineage", msg)
                }
            )
        )
    }

    @JvmStatic
    fun openWillDialog(activity: Activity, save: SharedPreferences) {
        val currentMode = save.getString("kt_will_mode", "SPLIT_EQUALLY") ?: "SPLIT_EQUALLY"
        val currentHeir = save.getString("kt_chosen_heir", "") ?: ""
        val children = parseChildren(save)

        DesiTheme.showChoiceSheet(
            activity,
            "📜 LAST WILL & TESTAMENT",
            "Current setting: $currentMode",
            listOf(
                DesiDialogChoice("⚖️", "Split Estate Equally Among Children", "Fair share of net worth + physical heirlooms") {
                    save.edit().putString("kt_will_mode", "SPLIT_EQUALLY").apply()
                    Toast.makeText(activity, "Will updated: Split equally.", Toast.LENGTH_SHORT).show()
                },
                DesiDialogChoice("👑", "Leave Entire Estate to One Sole Heir", if (currentHeir.isNotEmpty()) "Current sole heir: $currentHeir" else "Give 100% of your empire to one child") {
                    if (children.isEmpty()) {
                        DesiTheme.showInfoSheet(activity, "No Children Yet", "Welcome or adopt a child first before naming a sole heir.")
                    } else {
                        val heirChoices = children.map { ch ->
                            DesiDialogChoice("👑", "${ch.name} (Age ${ch.age})", "Name ${ch.name} as 100% sole heir") {
                                save.edit()
                                    .putString("kt_will_mode", "SOLE_HEIR")
                                    .putString("kt_chosen_heir", ch.name)
                                    .apply()
                                Toast.makeText(activity, "Sole heir set to ${ch.name}.", Toast.LENGTH_SHORT).show()
                            }
                        }
                        DesiTheme.showChoiceSheet(activity, "👑 SELECT SOLE HEIR", "Who inherits 100% of your Bharat empire?", heirChoices)
                    }
                },
                DesiDialogChoice("🪷", "Donate Entire Estate to Charity", "Karma +10% — children start fresh on their own") {
                    save.edit().putString("kt_will_mode", "CHARITY").apply()
                    DesiLifeProfile.adjustStat(save, "kt_karma", 10)
                    Toast.makeText(activity, "Will updated: Estate pledged to charity (+Karma).", Toast.LENGTH_SHORT).show()
                }
            )
        )
    }

    @JvmStatic
    fun checkMortality(age: Int, health: Int): String? {
        if (health <= 0) return "Severe health failure"
        if (age >= 105) return "Peaceful passing at extreme old age"
        if (age >= 85) {
            val deathChance = ((age - 82) * 3) + ((100 - health) / 5)
            if (Random.nextInt(100) < deathChance) {
                return "Natural causes in old age"
            }
        }
        return null
    }

    @JvmStatic
    fun evaluateRibbon(
        context: Context,
        save: SharedPreferences,
        age: Int,
        cash: Int
    ): Pair<String, String> {
        val netWorth = DesiLifeProfile.computeNetWorth(context, save, cash)
        val peak = maxOf(netWorth, save.getLong("kt_peak_net_worth", netWorth))
        val fame = DesiLifeProfile.getFame(save)
        val karma = DesiLifeProfile.getKarma(save)
        val mafiaRank = save.getInt("mafia_rank", 0)
        val polLevel = save.getInt("kt_pol_level", 0)
        val electionWins = save.getInt("political_election_wins", 0)
        val isroRank = DesiSpaceAgency.getRank(save)
        val spyRank = DesiSpyAgency.getRank(save)
        val fightBelts = DesiFighterMode.getBelts(save)
        val startupValL = DesiStartupTank.getValuationLakhs(save)
        val cinemaTier = save.getInt("kt_cinema_tier", 0)
        val cinemaBoCr = save.getLong("kt_cinema_total_bo_cr", 0L)
        val prodAwards = DesiFilmProductionStudio.getNationalAwards(save)
        val prodBoCr = DesiFilmProductionStudio.getTotalBoxOfficeCr(save)
        val wildSpecies = DesiWildlifeSanctuary.getSpeciesCount(save)
        val ashramDisciples = DesiYogaAshram.getDisciples(save)
        val platinumPlaques = DesiMusicProducer.getPlatinumPlaques(save)
        val summits = DesiOutdoorsHub.getSummitsCount(save)
        val cyberTotal = DesiCyberOps.getTotalOps(save)
        val defRank = DesiArmedForces.getRank(save)
        val hasPvc = DesiArmedForces.hasParamVirChakra(save)
        val modTier = DesiFashionRunway.getTier(save)
        val maxCareerTier = DesiJobsDirectory.getHighestTierReached(save)
        val uwEarnings = DesiUnderworldJobs.getLifetimeBlackEarnings(save)
        val uwRank = if (DesiUnderworldJobs.hasIllegalJob(save)) DesiUnderworldJobs.getRank(save) else 0
        val mysticRank = DesiMysticAcademy.getRank(save)
        val leagueCups = DesiProSportsLeagues.getTrophies(save)
        val civicReforms = DesiCivicMovements.getReformsPassed(save)
        val royalTier = if (DesiRoyalDynasty.hasRoyalTitle(save)) DesiRoyalDynasty.getRoyalTier(save) else 0
        val livesSaved = DesiHospitalSurgeon.getLivesSaved(save)
        val concertsPlayed = DesiRhythmConcert.getConcertsPlayed(save)
        val nlRank = if (DesiNightLord.isNightLord(save)) DesiNightLord.getRank(save) else 0
        val seaVoyages = DesiCruiseCaptain.getVoyagesCount(save)
        val cricketLv = save.getInt("kt_pro_cricket_lv", 0)
        val esportsTier = save.getInt("kt_esports_tier", 0)
        val donated = DesiPhilanthropyTrust.getTotalDonatedInr(save)
        val crimeCount = save.getInt("crime_count", 0)
        val jailYears = save.getInt("jail_years", 0)
        val bizCount = save.getInt("business_count", 0)
        val hasGovtDept = !(save.getString("department", "") ?: "").isEmpty()
        val hasMaster = save.getBoolean("masterCompleted", false)
        val isNri = DesiLifeProfile.isNri(save)

        return when {
            polLevel >= 5 -> "🇮🇳 Prime Minister" to "Led Bharat from the highest office in the land."
            donated >= 5_00_00_000L -> "🇮🇳 Bharat Ratna Icon" to "Transformed millions of lives through selfless philanthropy."
            isroRank >= 3 -> "🛰️ ISRO Space Legend" to "Carried the Tricolour beyond Earth's horizon."
            spyRank >= 4 -> "🕵️ RAW Master Spy" to "Protected India from the shadows with top-secret precision."
            fightBelts >= 2 -> "🥊 World Fight Champion" to "Dominated Kushti, Kabaddi & the World MMA Octagon."
            startupValL >= 10_000L || (bizCount >= 2 && peak >= 10_00_00_000L) -> "🦄 Unicorn Founder" to "Built a ₹100 Cr+ Indian startup empire."
            mafiaRank >= 4 -> "♛ Underworld Don" to "Ruled the coastal syndicate from the shadows."
            cricketLv >= 3 -> "🏏 Cricket Legend" to "Dazzled stadiums from IPL Mega Auctions to Team India."
            prodAwards >= 1 || prodBoCr >= 200L -> "🎬 Master Auteur" to "Directed timeless Indian cinema & conquered global OTT charts."
            wildSpecies >= 5 -> "🐅 Wildlife Guardian" to "Safeguarded India's endangered tigers, elephants & forests."
            ashramDisciples >= 10_000L -> "✨ Himalayan Mystic" to "Inspired thousands worldwide through yoga, pranayama & Ayurveda."
            platinumPlaques >= 2 -> "🎧 Platinum Producer" to "Defined the sound of modern India with chart-shattering beats."
            summits >= 5 -> "🏔️ Himalayan Explorer" to "Conquered India's fiercest mountain peaks & wild trails."
            hasPvc || defRank >= 5 -> "🎖️ Param Vir Legend" to "Served India's Armed Forces with supreme courage and command."
            modTier >= 5 -> "👑 Global Supermodel" to "Conquered Lakmé Fashion Week, Vogue covers & Paris couture runways."
            uwRank >= 4 || uwEarnings >= 2_50_00_000L -> "🕶️ Shadow Kingpin" to "Controlled India's underground networks from the dark alleys to the ports."
            maxCareerTier >= 5 && crimeCount == 0 -> "💼 Career Legend" to "Climbed all 5 tiers to the pinnacle of your chosen profession."
            royalTier >= 2 -> "👑 Royal Maharaja" to "Upheld India's princely heritage, restored palaces & served the people."
            livesSaved >= 8 -> "🩺 Lifesaving Surgeon" to "Saved countless lives in the Emergency Room with steady hands."
            concertsPlayed >= 5 -> "🪘 Ustad Virtuoso" to "Enchanted audiences from classical Sabhas to global concert halls."
            nlRank >= 5 -> "🧛 Yaksha Night-Lord" to "Commanded immortal shadow powers & eclipsed every rival hunter."
            seaVoyages >= 5 -> "🚢 Ocean Sovereign" to "Captained India's grandest luxury liners across the Arabian Sea."
            mysticRank >= 5 -> "🔮 Himalayan Arch-Mystic" to "Mastered ancient Siddha Rasayanas, Mantra Duels & astral wisdom."
            leagueCups >= 2 -> "🏅 Multi-Sport Champion" to "Lifted national franchise trophies across Indian sports arenas."
            civicReforms >= 2 -> "🇮🇳 People's Reformer" to "Led grassroots citizen movements that reshaped India."
            cyberTotal >= 4 -> "💻 Cyber Ghost" to "Mastered India's digital frontier from zero-day bounties to firewalls."
            cinemaTier >= 3 || cinemaBoCr >= 250L -> "🎬 Pan-India Superstar" to "Commanded the Indian box office with iconic blockbusters."
            esportsTier >= 3 -> "🎮 Esports Champion" to "Conquered national & global gaming LAN arenas."
            electionWins >= 2 || polLevel >= 3 -> "🏛️ Kingmaker" to "Shaped Indian governance across multiple election wins."
            peak >= 100_00_00_000L -> "💎 Arabpati" to "Crossed ₹100 Crore in peak unified net worth."
            fame >= 80 -> "🌟 Superstar" to "Became a household name across India."
            isNri && peak >= 5_00_00_000L -> "✈️ NRI Dream" to "Built a prosperous global life overseas."
            hasGovtDept && crimeCount == 0 -> "🏛️ Sarkari Legend" to "Served the public with an unblemished record."
            jailYears >= 6 || crimeCount >= 8 -> "⛓️ Notorious" to "Lived dangerously outside the law."
            hasMaster && save.getInt("intelligence", 0) >= 85 -> "🎓 Scholar" to "Pursued deep academic mastery."
            karma >= 88 && crimeCount == 0 -> "🪷 Karmic Saint" to "Lived with rare kindness and integrity."
            age >= 95 -> "⏳ Geriatric" to "Outlived almost everyone of your era."
            peak >= 1_00_00_000L -> "💰 Crorepati" to "Built lasting financial independence."
            else -> "🇮🇳 Aam Aadmi" to "Lived a grounded, ordinary Indian life."
        }
    }

    @JvmStatic
    fun showDeathAndLegacyScreen(
        activity: Activity,
        save: SharedPreferences,
        playerName: String,
        age: Int,
        cash: Int,
        intelligence: Int,
        causeOfDeath: String,
        callbacks: LegacyCallbacks
    ) {
        val netWorth = DesiLifeProfile.computeNetWorth(activity, save, cash)
        val peak = maxOf(netWorth, save.getLong("kt_peak_net_worth", netWorth))
        val generation = DesiLifeProfile.getGeneration(save)
        val talent = DesiLifeProfile.getTalent(save)
        val willMode = save.getString("kt_will_mode", "SPLIT_EQUALLY") ?: "SPLIT_EQUALLY"
        val chosenHeir = save.getString("kt_chosen_heir", "") ?: ""
        val children = parseChildren(save)
        val grandkids = save.getInt("kt_grandchildren_count", 0)

        val (ribbonTitle, ribbonDesc) = evaluateRibbon(activity, save, age, cash)
        recordToHallOfFame(
            activity,
            LineageEntry(generation, playerName, age, peak, ribbonTitle, causeOfDeath)
        )

        val summary = buildString {
            append("$playerName passed away at age $age.\n")
            append("Cause: $causeOfDeath\n\n")
            append("🏅 RIBBON EARNED: $ribbonTitle\n")
            append("$ribbonDesc\n\n")
            append("Generation: #$generation\n")
            append("Peak Net Worth: ${DesiLifeProfile.formatInr(peak)}\n")
            append("Final Unified Estate: ${DesiLifeProfile.formatInr(netWorth)}\n")
            if (grandkids > 0) append("Grandchildren Left Behind: $grandkids")
        }

        val dialog = Dialog(activity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val card = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            background = DesiTheme.rounded(DesiTheme.BG_SURFACE, 24, activity, strokeColor = DesiTheme.GOLD, strokeDp = 2)
            setPadding(DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 18))

            addView(DesiTheme.pill(activity, "🕯️ END OF LIFE — LEGACY SUMMARY", DesiTheme.BG_CARD_ALT, DesiTheme.GOLD, strokeColor = DesiTheme.BORDER_GOLD))

            addView(DesiTheme.label(activity, ribbonTitle, 21f, DesiTheme.GOLD, bold = true, gravity = Gravity.CENTER).apply {
                setPadding(0, DesiTheme.dp(activity, 12), 0, DesiTheme.dp(activity, 4))
            })

            val scroll = ScrollView(activity).apply {
                val body = DesiTheme.label(activity, summary, 13.5f, DesiTheme.TEXT_PRIMARY, gravity = Gravity.CENTER).apply {
                    setLineSpacing(4f, 1.15f)
                    setPadding(0, DesiTheme.dp(activity, 8), 0, DesiTheme.dp(activity, 16))
                }
                addView(body)
            }
            addView(scroll, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))

            if (children.isNotEmpty()) {
                val contBtn = DesiTheme.primaryButton(activity, "👑  CONTINUE AS CHILD (GEN #${generation + 1})") {
                    dialog.dismiss()
                    val heirChoices = children.map { heir ->
                        DesiDialogChoice("👑", "${heir.name} (Age ${heir.age})", "Inherit physical heirlooms, cash & Trust FD") {
                            val keepsHeirlooms = when (willMode) {
                                "CHARITY" -> false
                                "SOLE_HEIR" -> chosenHeir == heir.name
                                else -> true
                            }
                            val heirlooms = if (keepsHeirlooms) DesiWorldSync.captureHeirloomBundle(save) else null

                            val inheritedLong = when (willMode) {
                                "CHARITY" -> 0L
                                "SOLE_HEIR" -> if (chosenHeir == heir.name) netWorth.coerceAtLeast(0L) else 0L
                                else -> (netWorth.coerceAtLeast(0L) / children.size)
                            }
                            val liquidLong = (inheritedLong - (heirlooms?.estimatedValueInr ?: 0L)).coerceAtLeast(0L)
                            val cashCap = 1_50_00_00_000L
                            val inheritedCash = minOf(liquidLong, cashCap).toInt()
                            val overflowFd = (liquidLong - inheritedCash.toLong()).coerceAtLeast(0L)

                            val childIntel = ((intelligence * 0.5) + Random.nextInt(25, 55)).toInt().coerceIn(25, 100)
                            val childTalent = if (Random.nextInt(100) < 40) talent else SpecialTalent.entries.random()

                            DesiWorldSync.stageInheritance(heirlooms, overflowFd)
                            callbacks.onResetAllGamePrefs()
                            callbacks.onStartNextGeneration(
                                childName = heir.name,
                                childAge = heir.age,
                                inheritedCash = inheritedCash,
                                newIntelligence = childIntel,
                                nextGeneration = generation + 1,
                                inheritedTalent = childTalent,
                                parentName = playerName
                            )
                        }
                    }
                    DesiTheme.showChoiceSheet(
                        activity,
                        "👑 CHOOSE HEIR FOR GENERATION #${generation + 1}",
                        "Your lineage, physical heirlooms & wealth continue!",
                        heirChoices
                    )
                }
                addView(contBtn, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                    setMargins(0, 0, 0, DesiTheme.dp(activity, 8))
                })
            }

            val freshBtn = DesiTheme.secondaryButton(activity, "✦  START A BRAND-NEW LIFE") {
                dialog.dismiss()
                callbacks.onStartFreshLife()
            }
            addView(freshBtn, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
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

    private fun recordToHallOfFame(context: Context, entry: LineageEntry) {
        val prefs = context.getSharedPreferences(DesiLifeProfile.PERMANENT_PREFS, Context.MODE_PRIVATE)
        val list = getHallOfFame(context).toMutableList()
        list.add(0, entry)
        prefs.edit().putString("hall_of_fame", gson.toJson(list.take(50))).apply()
    }

    @JvmStatic
    fun getHallOfFame(context: Context): List<LineageEntry> {
        val prefs = context.getSharedPreferences(DesiLifeProfile.PERMANENT_PREFS, Context.MODE_PRIVATE)
        val json = prefs.getString("hall_of_fame", null) ?: return emptyList()
        val type = object : TypeToken<List<LineageEntry>>() {}.type
        return runCatching { gson.fromJson<List<LineageEntry>>(json, type) }.getOrDefault(emptyList())
    }

    @JvmStatic
    fun showHallOfFameDialog(activity: Activity) {
        val entries = getHallOfFame(activity)
        val msg = if (entries.isEmpty()) {
            "No completed lives yet. Complete a lifetime to unlock your first Indian Ribbon!"
        } else {
            entries.joinToString("\n\n") {
                "Gen #${it.generation} • ${it.fullName} (Age ${it.livedYears})\n" +
                    "Ribbon: ${it.ribbon} • Peak ${DesiLifeProfile.formatInr(it.peakNetWorth)}\n" +
                    "Cause: ${it.causeOfDeath}"
            }
        }
        DesiTheme.showInfoSheet(activity, "🏆 RIBBONS & HALL OF FAME", msg)
    }
}
