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
import kotlin.math.roundToInt
import kotlin.random.Random

object DesiUnderworldJobs {

    private data class IllegalCareer(
        val id: String,
        val emoji: String,
        val name: String,
        val ranks: List<String>, // 4 notoriety ranks
        val baseOpMin: Int,
        val baseOpMax: Int,
        val baseRaidRisk: Int, // %
        val heatGain: Int,
        val flavor: String
    )

    private val CAREERS = listOf(
        IllegalCareer("satta", "🃏", "Underground Satta & Match Bookie", listOf("Street Odds Runner", "Gully Bookie", "City Satta Operator", "National Betting Kingpin"), 55_000, 1_90_000, 14, 14, "Run high-stakes underground IPL & street odds books"),
        IllegalCareer("forger", "📄", "Fake Document & Passport Forger", listOf("Back-Alley Printer", "ID & Degree Forger", "Shadow Visa Broker", "Master Counterfeiter"), 75_000, 2_40_000, 16, 15, "Craft forged degrees, permits & shadow identity papers"),
        IllegalCareer("smuggler", "📦", "Coastal Port & Gold Smuggler", listOf("Harbour Runner", "Night Boat Mule", "Container Smuggler", "Arabian Sea Smuggling Baron"), 1_20_000, 4_20_000, 20, 18, "Slip undeclared gold & luxury crates past coastal customs"),
        IllegalCareer("chopshop", "🚗", "Exotic Car Jacker & Chop-Shop", listOf("Parking Lot Booster", "Night Stripper", "VIN Swap Mechanic", "Luxury Auto Ring Leader"), 95_000, 3_40_000, 18, 17, "Boost high-end SUVs & supercars for underground export"),
        IllegalCareer("hawala", "💰", "Hawala Shadow Cash Courier", listOf("Cash Bag Mule", "Bazaar Hawala Agent", "Cross-Border Broker", "Offshore Shadow Banker"), 1_10_000, 3_90_000, 17, 16, "Move untraceable cash packets across cities via code tokens"),
        IllegalCareer("conartist", "🎭", "Street Con-Artist & Scam Operator", listOf("Chit-Fund Trickster", "Fake Caller Agent", "Social Engineer", "Master Con-Artist"), 60_000, 2_20_000, 15, 14, "Run high-drama confidence tricks & phantom investment pitches"),
        IllegalCareer("burglar", "🔐", "Master Safe-Cracker & Burglar", listOf("Night Prowler", "Alarm Bypass Tech", "Penthouse Thief", "Ghost Vault Phantom"), 1_00_000, 3_60_000, 21, 18, "Crack luxury mansion safes & silent security grids"),
        IllegalCareer("scalper", "🎟️", "IPL & Concert Black-Ticket Scalper", listOf("Gate Scalper", "VIP Pass Hoarder", "Tour Ticket Broker", "National Scalping Mogul"), 45_000, 1_65_000, 11, 11, "Corner sold-out stadium & concert VIP tickets for 5x cash"),
        IllegalCareer("bootleg", "🥃", "Dry-State Country Bootlegger", listOf("Backyard Distiller", "Highway Truck Runner", "Warehouse Supplier", "Dry-State Liquor Baron"), 80_000, 2_90_000, 17, 16, "Supply secret crates across border checkposts at midnight"),
        IllegalCareer("corp_spy", "🕶️", "Corporate Espionage & Data Broker", listOf("Office Snooper", "Insider Leak Dealer", "Tender Bid Spy", "Shadow Corporate Broker"), 1_30_000, 4_60_000, 18, 17, "Trade rival corporate bids, blueprints & secret pitch decks"),
        IllegalCareer("fixer", "⚖️", "Corrupt Permit & Tender Fixer", listOf("Office Tout", "File Middleman", "Municipal Fixer", "Shadow Power Broker"), 1_15_000, 4_10_000, 16, 15, "Grease wheels & broker backdoor contracts for hefty cuts"),
        IllegalCareer("fence", "💎", "Stolen Art & Antique Fence", listOf("Alley Pawnbroker", "Relic Appraiser", "Underground Dealer", "Black-Auction Mastermind"), 1_05_000, 3_80_000, 17, 16, "Move hot diamonds, rare watches & stolen heritage pieces")
    )

    fun hasIllegalJob(save: SharedPreferences): Boolean =
        !(save.getString("kt_uw_job_id", "") ?: "").isEmpty()

    private fun getActiveCareer(save: SharedPreferences): IllegalCareer? {
        val id = save.getString("kt_uw_job_id", "") ?: ""
        return CAREERS.firstOrNull { it.id == id }
    }

    fun getActiveJobName(save: SharedPreferences): String =
        getActiveCareer(save)?.name ?: ""

    fun getRank(save: SharedPreferences): Int =
        save.getInt("kt_uw_rank", 1).coerceIn(1, 4)

    fun getRankTitle(save: SharedPreferences): String {
        val c = getActiveCareer(save) ?: return "Clean Citizen"
        return c.ranks.getOrElse(getRank(save) - 1) { c.ranks.first() }
    }

    fun getHeat(save: SharedPreferences): Int =
        save.getInt("kt_uw_heat", 0).coerceIn(0, 100)

    fun getCrewCount(save: SharedPreferences): Int =
        save.getInt("kt_uw_crew", 0).coerceIn(0, 5)

    fun getLifetimeBlackEarnings(save: SharedPreferences): Long =
        save.getLong("kt_uw_earnings", 0L).coerceAtLeast(0L)

    fun getSummary(save: SharedPreferences): String {
        val c = getActiveCareer(save)
        return if (c == null) {
            "12 Deep Underground & Illegal Careers • Bookie, Smuggler, Hawala, Forger & More!"
        } else {
            "${c.emoji} ${getRankTitle(save)} (Lv ${getRank(save)}/4) • Heat: ${getHeat(save)}%"
        }
    }

    fun openUnderworldJobsHub(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        if (!DesiWorldSync.guardFreeCitizen(activity, engine, "Underground & Illegal Jobs")) return
        if (engine.age < 18) {
            DesiTheme.showInfoSheet(activity, "🕶️ Underground Careers", "Underground & illegal operations unlock at age 18!")
            return
        }

        if (hasIllegalJob(engine.save)) {
            openActiveUnderworldDesk(activity, engine, onShellSync)
        } else {
            openUnderworldCatalog(activity, engine, onShellSync)
        }
    }

    private fun openUnderworldCatalog(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        val save = engine.save
        val choices = CAREERS.map { c ->
            DesiDialogChoice(
                c.emoji,
                c.name,
                "${c.flavor} • Risk: ${c.baseRaidRisk}% • Pay: ${DesiLifeProfile.formatInr(c.baseOpMin.toLong())}–${DesiLifeProfile.formatInr(c.baseOpMax.toLong())}/op"
            ) {
                save.edit()
                    .putString("kt_uw_job_id", c.id)
                    .putInt("kt_uw_rank", 1)
                    .putInt("kt_uw_ops_done", 0)
                    .putInt("kt_uw_heat", maxOf(getHeat(save), 12))
                    .apply()
                engine.applyDelta(
                    karmaDelta = -8,
                    happinessDelta = 5,
                    logText = "${c.emoji} Entered the fictional underground as a ${c.ranks.first()} (${c.name})!",
                    celebrate = "SHADOW CAREER BEGINS!"
                )
                onShellSync()
                openActiveUnderworldDesk(activity, engine, onShellSync)
            }
        }
        DesiTheme.showChoiceSheet(
            activity,
            "🕶️ 12 UNDERGROUND & ILLEGAL CAREERS",
            "High untaxed cash, 4 notoriety ranks, crew lookouts & laundering — watch out for Police Stings!",
            choices
        )
    }

    private fun openActiveUnderworldDesk(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        val save = engine.save
        val career = getActiveCareer(save) ?: run {
            openUnderworldCatalog(activity, engine, onShellSync)
            return
        }

        DesiTheme.showLiveActionHub(
            activity = activity,
            title = "${career.emoji} ${getRankTitle(save).uppercase()}",
            subtitleProvider = {
                "${career.name} • Rank ${getRank(save)}/4 • Lifetime Haul: ${DesiLifeProfile.formatInr(getLifetimeBlackEarnings(save))}"
            },
            statsProvider = {
                val h = getHeat(save)
                listOf(
                    DesiLiveStatPill("🚨 Heat", "$h%", if (h >= 60) DesiTheme.STAT_HEALTH else DesiTheme.SAFFRON),
                    DesiLiveStatPill("👥 Crew", "${getCrewCount(save)}/5", DesiTheme.GOLD),
                    DesiLiveStatPill("💰 Cash", DesiLifeProfile.formatInr(engine.money.toLong()), DesiTheme.STAT_HAPPY)
                )
            },
            actionsProvider = {
                val r = getRank(save)
                val heat = getHeat(save)
                val crew = getCrewCount(save)
                val opsYr = save.getInt("kt_uw_ops_yr", 0)
                val hasMole = save.getBoolean("kt_uw_mole_yr", false)
                val list = mutableListOf<DesiLiveHubAction>()

                // 1. Execute Underground Operation
                val effectiveRisk = computeRaidRisk(engine, career, heat, crew, hasMole)
                list.add(
                    DesiLiveHubAction(
                        "⚡",
                        "Execute Operation: ${career.name}",
                        if (opsYr >= 3) "⏳ Cooldown: 3/3 underground ops done this year — age up!"
                        else "Raid Risk: $effectiveRisk% • Untaxed Payout scales with Rank Lv $r & $crew Crew!"
                    ) {
                        if (opsYr >= 3) {
                            DesiSoundFX.alert()
                            "⏳ Lay low — max 3 underground operations per year!"
                        } else {
                            executeOperation(engine, career, onShellSync)
                        }
                    }
                )

                // 2. Climb Underworld Rank (Lv 1 -> Lv 4)
                if (r < 4) {
                    val reqOps = r * 3
                    val nextRankTitle = career.ranks.getOrElse(r) { "Shadow Kingpin" }
                    list.add(
                        DesiLiveHubAction(
                            "📈",
                            "Claim Higher Notoriety → $nextRankTitle (Lv ${r + 1}/4)",
                            "Needs $reqOps+ Successful Ops (Current: ${save.getInt("kt_uw_ops_done", 0)}) • +50% Payouts!"
                        ) {
                            val done = save.getInt("kt_uw_ops_done", 0)
                            if (done < reqOps) {
                                DesiSoundFX.alert()
                                "⚠️ Complete $reqOps successful ops first (Current: $done)."
                            } else {
                                val nextR = r + 1
                                save.edit().putInt("kt_uw_rank", nextR).apply()
                                if (nextR == 4) {
                                    DesiWorldSync.pushBreakingHeadline(
                                        save,
                                        "🚨 SHADOW ALERT: MYSTERIOUS '${nextRankTitle.uppercase()}' DOMINATES ${engine.city.substringBefore(",").uppercase()} UNDERGROUND!"
                                    )
                                }
                                engine.applyDelta(
                                    fameDelta = 6,
                                    karmaDelta = -6,
                                    happinessDelta = 10,
                                    logText = "${career.emoji} Rose to $nextRankTitle (Rank $nextR/4 in ${career.name})!",
                                    celebrate = if (nextR == 4) "🕶️ SHADOW KINGPIN!" else "RANK UP!"
                                )
                                onShellSync()
                                "🔥 Fear & respect! You are now $nextRankTitle!"
                            }
                        }
                    )
                }

                // 3. Recruit Crew Lookout (₹35,000 strict cash check)
                list.add(
                    DesiLiveHubAction(
                        "👥",
                        if (crew < 5) "Recruit Lookout / Crew Member (₹35,000)" else "Underground Crew MAXED (5/5) ✓",
                        if (crew < 5) "Cuts Raid Risk -5% & boosts Op Payouts +15% per crew!" else "Full 5-member street network active (-25% raid risk)!"
                    ) {
                        when {
                            crew >= 5 -> "✅ Your underground crew is already maxed at 5/5!"
                            engine.money < 35_000 -> {
                                DesiSoundFX.alert()
                                "⚠️ Recruiting a reliable street lookout requires ₹35,000 cash."
                            }
                            else -> {
                                save.edit().putInt("kt_uw_crew", crew + 1).apply()
                                engine.applyDelta(cashDelta = -35_000, logText = "👥 Recruited Crew Member #${crew + 1} for your ${career.name} operation.")
                                onShellSync()
                                "👥 Crew expanded to ${crew + 1}/5! Raid risk dropped & payouts increased."
                            }
                        }
                    }
                )

                // 4. Launder Cash & Cool Heat (₹50,000 strict cash check)
                list.add(
                    DesiLiveHubAction("🧼", "Launder Cash via Shell Front (₹50,000)", "Drops Police Heat -30% & protects against raids!") {
                        if (engine.money < 50_000) {
                            DesiSoundFX.alert()
                            "⚠️ Shell-front laundering fee requires ₹50,000 cash."
                        } else {
                            val nh = (heat - 30).coerceAtLeast(0)
                            save.edit().putInt("kt_uw_heat", nh).apply()
                            engine.applyDelta(cashDelta = -50_000, stressDelta = -8, logText = "🧼 Washed cash through shell fronts — Police Heat cooled to $nh%.")
                            onShellSync()
                            "🧼 Clean trail! Police Heat dropped to $nh%."
                        }
                    }
                )

                // 5. Bribe / Plant Inside Tip-Off Mole (₹80,000 strict cash check)
                list.add(
                    DesiLiveHubAction(
                        "🕵️",
                        if (hasMole) "Inside Tip-Off Network ACTIVE ✓ (Half Raid Risk)" else "Pay Inside Tip-Off Network (₹80,000)",
                        if (hasMole) "Active for the rest of this year!" else "Halves Police Raid probability across all ops this year!"
                    ) {
                        when {
                            hasMole -> "✅ Inside tip-off network is already protecting you this year!"
                            engine.money < 80_000 -> {
                                DesiSoundFX.alert()
                                "⚠️ Paying off an insider tip-off costs ₹80,000 cash."
                            }
                            else -> {
                                save.edit().putBoolean("kt_uw_mole_yr", true).apply()
                                engine.applyDelta(cashDelta = -80_000, karmaDelta = -5, logText = "🕵️ Secured an insider tip-off network to warn against raids.")
                                onShellSync()
                                "🕵️ Tip-off network active — raid risk halved for this year!"
                            }
                        }
                    }
                )

                // 6. Switch Underground Career
                list.add(
                    DesiLiveHubAction("🔄", "Switch to Another Illegal Career (12 Tracks)", "Explore Bookie, Smuggler, Hawala, Forger, Burglar & more") {
                        openUnderworldCatalog(activity, engine, onShellSync)
                        "🕶️ Opening Underground Career Catalog..."
                    }
                )

                // 7. Turn Police Approver (Informant Deal)
                list.add(
                    DesiLiveHubAction("⚖️", "Turn Police Approver (Exit & Witness Deal)", "Quit underground, drop Heat to 0% & attempt clean record (+8 Karma)") {
                        val cleared = Random.nextInt(100) < 70
                        save.edit()
                            .putString("kt_uw_job_id", "")
                            .putInt("kt_uw_heat", 0)
                            .putInt("kt_uw_crew", 0)
                            .apply()
                        if (cleared) {
                            save.edit().putBoolean("criminal_record", false).apply()
                            engine.applyDelta(
                                karmaDelta = 8,
                                stressDelta = -12,
                                happinessDelta = 8,
                                logText = "⚖️ Turned Police Approver — walked away from the underground with a clean slate!"
                            )
                            onShellSync()
                            "⚖️ Approver deal accepted! Underground exited & legal record cleared."
                        } else {
                            engine.applyDelta(
                                healthDelta = -12,
                                stressDelta = 10,
                                karmaDelta = 6,
                                logText = "⚠️ Turned Police Approver — old rivals roughed you up before you vanished cleanly!"
                            )
                            onShellSync()
                            "⚠️ Out of the underground, though old rivals ambushed you on the way out (Health -12%)."
                        }
                    }
                )

                // 8. Quit & Go Straight
                list.add(
                    DesiLiveHubAction("🚪", "Quit & Go Straight", "Walk away from ${career.name} cleanly") {
                        save.edit().putString("kt_uw_job_id", "").apply()
                        engine.applyDelta(karmaDelta = 5, stressDelta = -10, logText = "🚪 Walked away from ${career.name} to live a straight life.")
                        onShellSync()
                        "🚪 Left ${career.name} behind!"
                    }
                )

                list
            },
            onClose = { onShellSync() }
        )
    }

    private fun computeRaidRisk(
        engine: DesiEngine,
        career: IllegalCareer,
        heat: Int,
        crew: Int,
        hasMole: Boolean
    ): Int {
        val talentEdge = if (engine.getTalent() == SpecialTalent.CRIME) 10 else 0
        val raw = (career.baseRaidRisk + (heat / 2) - (crew * 5) - (engine.intelligence / 12) - talentEdge).coerceIn(5, 82)
        return if (hasMole) (raw / 2).coerceAtLeast(4) else raw
    }

    private fun executeOperation(engine: DesiEngine, career: IllegalCareer, onShellSync: () -> Unit): String {
        val save = engine.save
        val r = getRank(save)
        val heat = getHeat(save)
        val crew = getCrewCount(save)
        val hasMole = save.getBoolean("kt_uw_mole_yr", false)
        val risk = computeRaidRisk(engine, career, heat, crew, hasMole)

        save.edit().putInt("kt_uw_ops_yr", save.getInt("kt_uw_ops_yr", 0) + 1).apply()

        if (Random.nextInt(100) < risk) {
            val fine = minOf(engine.money, (career.baseOpMax * r / 2).coerceAtLeast(50_000))
            val jailYrs = (1 + r).coerceIn(2, 4)
            save.edit()
                .putInt("kt_uw_heat", (heat - 25).coerceAtLeast(10))
                .putBoolean("criminal_record", true)
                .putInt("crime_count", save.getInt("crime_count", 0) + 1)
                .putInt("kt_prison_years_left", jailYrs)
                .apply()
            DesiWorldSync.onArrestConsequence(save, "${career.name.uppercase()} BUST")
            engine.applyDelta(
                cashDelta = -fine,
                stressDelta = 18,
                happinessDelta = -14,
                karmaDelta = -12,
                logText = "🚨 POLICE STING! Busted running ${career.name} — sentenced to $jailYrs yrs Central Jail & fine ${DesiLifeProfile.formatInr(fine.toLong())}!"
            )
            onShellSync()
            return "🚨 BUSTED IN A POLICE STING! $jailYrs-yr Central Jail sentence & ${DesiLifeProfile.formatInr(fine.toLong())} fine!"
        }

        val basePay = Random.nextInt(career.baseOpMin, career.baseOpMax + 1)
        val rankMult = 1.0 + (r - 1) * 0.55
        val crewMult = 1.0 + crew * 0.15
        val payout = (basePay * rankMult * crewMult).roundToInt().coerceAtMost(45_00_000)
        val newHeat = (heat + career.heatGain).coerceAtMost(100)
        val totalEarned = getLifetimeBlackEarnings(save) + payout.toLong()

        save.edit()
            .putInt("kt_uw_heat", newHeat)
            .putInt("kt_uw_ops_done", save.getInt("kt_uw_ops_done", 0) + 1)
            .putLong("kt_uw_earnings", totalEarned)
            .apply()

        engine.applyDelta(
            cashDelta = payout,
            karmaDelta = -7,
            happinessDelta = 6,
            stressDelta = 4,
            logText = "${career.emoji} Pulled off a clean ${career.name} score: +${DesiLifeProfile.formatInr(payout.toLong())} (Heat: $newHeat%).",
            celebrate = if (payout >= 5_00_000) "BIG UNDERGROUND SCORE!" else null
        )
        onShellSync()
        return "💰 Clean score! Pocketed +${DesiLifeProfile.formatInr(payout.toLong())} (Police Heat: $newHeat%)."
    }

    fun onAnnualUpdate(engine: DesiEngine) {
        val save = engine.save
        save.edit()
            .putInt("kt_uw_ops_yr", 0)
            .putBoolean("kt_uw_mole_yr", false)
            .apply()

        val heat = getHeat(save)
        if (heat > 0) {
            save.edit().putInt("kt_uw_heat", (heat - 10).coerceAtLeast(0)).apply()
        }

        // Passive crew street cut if active & free
        val crew = getCrewCount(save)
        if (hasIllegalJob(save) && crew > 0 && !DesiWorldSync.isJailed(save)) {
            val passive = (crew * 55_000 * getRank(save)).coerceAtMost(25_00_000)
            engine.money = (engine.money.toLong() + passive).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
            save.edit().putLong("kt_uw_earnings", getLifetimeBlackEarnings(save) + passive.toLong()).apply()
            engine.addLifeEvent("🕶️ Your $crew-member underground crew delivered +${DesiLifeProfile.formatInr(passive.toLong())} in annual street cuts.")
        }
    }
}
