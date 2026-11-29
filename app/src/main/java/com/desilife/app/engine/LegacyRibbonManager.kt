package com.desilife.app.engine

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.SharedPreferences
import android.widget.Toast
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.desilife.app.core.DesiPhilanthropyTrust
import com.desilife.app.core.DesiSpaceAgency
import com.desilife.app.core.DesiStartupTank
import com.desilife.app.core.DesiWorldSync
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

        val options = arrayOf(
            "📜 Edit Last Will & Testament ($mode)",
            "🏆 View Ribbons & Hall of Fame",
            "👨‍👩‍👧 View Eligible Heirs (${children.size})"
        )

        AlertDialog.Builder(activity)
            .setTitle("📜 Legacy, Will & Hall of Fame")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> openWillDialog(activity, save)
                    1 -> showHallOfFameDialog(activity)
                    2 -> {
                        val msg = if (children.isEmpty()) {
                            "You have no children yet. Marry and start a family to continue your lineage across generations!"
                        } else {
                            "Current Will Mode: $mode" +
                                (if (mode == "SOLE_HEIR" && chosen.isNotEmpty()) " (Sole Heir: $chosen)" else "") +
                                "\n\nHeirs:\n" +
                                children.joinToString("\n") { "• ${it.name} (Age ${it.age})" }
                        }
                        AlertDialog.Builder(activity)
                            .setTitle("Family Heirs")
                            .setMessage(msg)
                            .setPositiveButton("OK", null)
                            .show()
                    }
                }
            }
            .setNegativeButton("Close", null)
            .show()
    }

    @JvmStatic
    fun openWillDialog(activity: Activity, save: SharedPreferences) {
        val currentMode = save.getString("kt_will_mode", "SPLIT_EQUALLY") ?: "SPLIT_EQUALLY"
        val currentHeir = save.getString("kt_chosen_heir", "") ?: ""
        val children = parseChildren(save)

        val options = arrayOf(
            "Split Estate Equally Among Children",
            "Leave Entire Estate to One Child",
            "Donate Entire Estate to Charity (+Karma)"
        )

        AlertDialog.Builder(activity)
            .setTitle("📜 Last Will (Current: $currentMode)")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> {
                        save.edit().putString("kt_will_mode", "SPLIT_EQUALLY").apply()
                        Toast.makeText(activity, "Will updated: Split equally.", Toast.LENGTH_SHORT).show()
                    }
                    1 -> {
                        if (children.isEmpty()) {
                            Toast.makeText(activity, "You do not have any children yet.", Toast.LENGTH_SHORT).show()
                        } else {
                            val names = children.map { "${it.name} (Age ${it.age})" }.toTypedArray()
                            AlertDialog.Builder(activity)
                                .setTitle("Select Sole Heir (Current: $currentHeir)")
                                .setItems(names) { _, idx ->
                                    save.edit()
                                        .putString("kt_will_mode", "SOLE_HEIR")
                                        .putString("kt_chosen_heir", children[idx].name)
                                        .apply()
                                    Toast.makeText(activity, "Sole heir set to ${children[idx].name}.", Toast.LENGTH_SHORT).show()
                                }
                                .show()
                        }
                    }
                    2 -> {
                        save.edit().putString("kt_will_mode", "CHARITY").apply()
                        DesiLifeProfile.adjustStat(save, "kt_karma", 10)
                        Toast.makeText(activity, "Will updated: Estate pledged to charity (+Karma).", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Close", null)
            .show()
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
        val startupValL = DesiStartupTank.getValuationLakhs(save)
        val cinemaTier = save.getInt("kt_cinema_tier", 0)
        val cinemaBoCr = save.getLong("kt_cinema_total_bo_cr", 0L)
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
            startupValL >= 10_000L || (bizCount >= 2 && peak >= 10_00_00_000L) -> "🦄 Unicorn Founder" to "Built a ₹100 Cr+ Indian startup empire."
            mafiaRank >= 4 -> "♛ Underworld Don" to "Ruled the coastal syndicate from the shadows."
            cricketLv >= 3 -> "🏏 Cricket Legend" to "Dazzled stadiums from IPL Mega Auctions to Team India."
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
            append("Final Estate: ${DesiLifeProfile.formatInr(netWorth)}")
        }

        val builder = AlertDialog.Builder(activity)
            .setTitle("🕯️ End of Life — Legacy Summary")
            .setMessage(summary)
            .setCancelable(false)
            .setNegativeButton("Start New Life") { _, _ ->
                callbacks.onStartFreshLife()
            }

        if (children.isNotEmpty()) {
            builder.setPositiveButton("Continue as Child") { _, _ ->
                val labels = children.map { "${it.name} (Age ${it.age})" }.toTypedArray()
                AlertDialog.Builder(activity)
                    .setTitle("Choose Heir for Generation #${generation + 1}")
                    .setCancelable(false)
                    .setItems(labels) { _, idx ->
                        val heir = children[idx]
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
                        // Subtract physical heirloom value from liquid cash share so net worth isn't doubled!
                        val liquidLong = (inheritedLong - (heirlooms?.estimatedValueInr ?: 0L)).coerceAtLeast(0L)
                        val cashCap = 1_50_00_00_000L // Up to ₹150 Cr liquid cash; remainder swept to heir's 7.2% FD!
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
                    .show()
            }
        }

        builder.show()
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
        AlertDialog.Builder(activity)
            .setTitle("🏆 Ribbons & Hall of Fame")
            .setMessage(msg)
            .setPositiveButton("Close", null)
            .show()
    }
}
