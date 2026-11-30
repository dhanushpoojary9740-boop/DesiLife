package com.desilife.app.core

import android.app.Activity
import android.content.Context
import com.desilife.app.engine.DesiLifeProfile
import com.desilife.app.ui.DesiDialogChoice
import com.desilife.app.ui.DesiTheme

object DesiChallengesManager {

    private data class StepCheck(
        val label: String,
        val passed: (DesiEngine) -> Boolean
    )

    private data class DesiChallenge(
        val id: String,
        val trophyEmoji: String,
        val title: String,
        val rewardCash: Int,
        val steps: List<StepCheck>
    )

    private val CHALLENGES = listOf(
        DesiChallenge(
            id = "bengaluru_founder",
            trophyEmoji = "🦄",
            title = "The Bengaluru Founder Challenge",
            rewardCash = 5_00_000,
            steps = listOf(
                StepCheck("Earn an Undergraduate Degree") { it.degreeCompleted },
                StepCheck("Train Coding Skill to Level 3+") { DesiRealismManager.getSkillLevel(it.save, "coding") >= 3 },
                StepCheck("Launch Your Own Indian Startup") { DesiStartupTank.hasStartup(it.save) },
                StepCheck("Close a Bharat Shark Tank Deal") { it.save.getBoolean("kt_startup_shark_deal", false) },
                StepCheck("Reach ₹5 Crore+ Net Worth") { it.getNetWorth() >= 5_00_00_000L }
            )
        ),
        DesiChallenge(
            id = "pan_india_superstar",
            trophyEmoji = "🎬",
            title = "The Pan-India Superstar Challenge",
            rewardCash = 4_00_000,
            steps = listOf(
                StepCheck("Reach 75%+ Looks") { it.getLooks() >= 75 },
                StepCheck("Get Cast in Indian Cinema / OTT") { DesiCinemaStudio.getActorTier(it) >= 1 },
                StepCheck("Release 3+ Films") { it.save.getInt("kt_cinema_films", 0) >= 3 },
                StepCheck("Reach 75%+ Fame") { it.getFame() >= 75 },
                StepCheck("Hold 20g+ of 24K Gold") { it.save.getInt("kt_gold_grams", 0) >= 20 }
            )
        ),
        DesiChallenge(
            id = "ipl_legend",
            trophyEmoji = "🏏",
            title = "The IPL Auction Legend Challenge",
            rewardCash = 4_50_000,
            steps = listOf(
                StepCheck("Join District Cricket Academy") { DesiCricketCareer.getLevel(it) >= 1 },
                StepCheck("Get Sold in Live IPL Mega Auction") { DesiCricketCareer.getLevel(it) >= 3 },
                StepCheck("Score 500+ Career Pro Runs") { it.save.getInt("kt_pro_cricket_runs", 0) >= 500 },
                StepCheck("Reach 50%+ Fame") { it.getFame() >= 50 },
                StepCheck("Reach ₹2 Crore+ Net Worth") { it.getNetWorth() >= 2_00_00_000L }
            )
        ),
        DesiChallenge(
            id = "global_desi_nomad",
            trophyEmoji = "🌍",
            title = "The Global Desi Nomad Challenge",
            rewardCash = 3_00_000,
            steps = listOf(
                StepCheck("Collect 4+ Travel Passport Stamps") { DesiTravelAndFestivals.getStampCount(it) >= 4 },
                StepCheck("Relocate Abroad as an NRI") { DesiLifeProfile.isNri(it.save) },
                StepCheck("Hold 25g+ of 24K Gold") { it.save.getInt("kt_gold_grams", 0) >= 25 },
                StepCheck("Reach ₹1 Crore+ Net Worth") { it.getNetWorth() >= 1_00_00_000L }
            )
        ),
        DesiChallenge(
            id = "karma_saint",
            trophyEmoji = "🪷",
            title = "The Coastal Karma Saint Challenge",
            rewardCash = 2_50_000,
            steps = listOf(
                StepCheck("Adopt a Loyal Pet Companion") { !(it.save.getString("kt_pet_name", "") ?: "").isEmpty() },
                StepCheck("Keep a 100% Clean Legal Record") { !it.save.getBoolean("criminal_record", false) },
                StepCheck("Reach 85%+ Hidden Karma") { it.getKarma() >= 85 },
                StepCheck("Get Married (Shubh Vivah)") { it.save.getBoolean("family_married", false) },
                StepCheck("Live to Age 40+") { it.age >= 40 }
            )
        ),
        DesiChallenge(
            id = "bharatiya_tycoon",
            trophyEmoji = "👑",
            title = "The Bharatiya Tycoon Challenge",
            rewardCash = 10_00_000,
            steps = listOf(
                StepCheck("Reach Life Score 700+/1000") { it.getLifeScore() >= 700 },
                StepCheck("Upgrade to Luxury Villa Housing") { it.save.getInt("kt_lifestyle_tier", 0) >= 3 },
                StepCheck("Hold 50g+ of 24K Gold") { it.save.getInt("kt_gold_grams", 0) >= 50 },
                StepCheck("Complete 6+ Bucket List Goals") { DesiRealismManager.getCompletedGoalCount(it) >= 6 }
            )
        ),
        DesiChallenge(
            id = "isro_pioneer",
            trophyEmoji = "🛰️",
            title = "The ISRO Gaganyaan Pioneer Challenge",
            rewardCash = 8_00_000,
            steps = listOf(
                StepCheck("Earn an Undergraduate Degree") { it.degreeCompleted },
                StepCheck("Join ISRO Sriharikota") { DesiSpaceAgency.getRank(it.save) >= 1 },
                StepCheck("Reach Vyomanaut / Flight Director (Rank 3+)") { DesiSpaceAgency.getRank(it.save) >= 3 },
                StepCheck("Complete 3+ Successful Rocket Launches") { it.save.getInt("kt_isro_launches", 0) >= 3 }
            )
        ),
        DesiChallenge(
            id = "prime_minister",
            trophyEmoji = "🇮🇳",
            title = "The Prime Minister of Bharat Challenge",
            rewardCash = 12_00_000,
            steps = listOf(
                StepCheck("Keep a 100% Clean Legal Record") { !it.save.getBoolean("criminal_record", false) },
                StepCheck("Win 2+ Indian Elections") { it.save.getInt("political_election_wins", 0) >= 2 },
                StepCheck("Be Elected Prime Minister of India") { DesiElectionArena.getOfficeLevel(it.save) >= 5 },
                StepCheck("Maintain 75%+ Public Approval") { DesiElectionArena.getApproval(it.save) >= 75 }
            )
        ),
        DesiChallenge(
            id = "raw_ghost",
            trophyEmoji = "🕵️",
            title = "The R&AW Ghost Operative Challenge",
            rewardCash = 7_50_000,
            steps = listOf(
                StepCheck("Join R&AW Secret Intelligence HQ") { DesiSpyAgency.getRank(it.save) >= 1 },
                StepCheck("Complete 4+ Classified Covert Ops") { it.save.getInt("kt_raw_ops_done", 0) >= 4 },
                StepCheck("Keep Cover Integrity at 80%+") { DesiSpyAgency.getCoverIntegrity(it.save) >= 80 },
                StepCheck("Reach Joint Director / Director-General (Rank 4+)") { DesiSpyAgency.getRank(it.save) >= 4 }
            )
        ),
        DesiChallenge(
            id = "world_fighter",
            trophyEmoji = "🥊",
            title = "The Undisputed World Fighter Challenge",
            rewardCash = 9_00_000,
            steps = listOf(
                StepCheck("Join Pro Kushti / MMA Combat Training") { DesiFighterMode.hasJoined(it.save) },
                StepCheck("Reach 85+ Combat Power") { DesiFighterMode.getPower(it.save) >= 85 },
                StepCheck("Win 5+ Pro Bouts") { DesiFighterMode.getWins(it.save) >= 5 },
                StepCheck("Win 2+ Championship Belts") { DesiFighterMode.getBelts(it.save) >= 2 }
            )
        ),
        DesiChallenge(
            id = "master_auteur",
            trophyEmoji = "🎬",
            title = "The Pan-India Master Director Challenge",
            rewardCash = 10_00_000,
            steps = listOf(
                StepCheck("Launch Your Own Film Production Banner") { DesiFilmProductionStudio.hasBanner(it.save) },
                StepCheck("Direct 3+ Feature Films") { DesiFilmProductionStudio.getFilmsDirected(it.save) >= 3 },
                StepCheck("Cross ₹100 Cr+ Total Box Office") { DesiFilmProductionStudio.getTotalBoxOfficeCr(it.save) >= 100L },
                StepCheck("Win a National Film Award") { DesiFilmProductionStudio.getNationalAwards(it.save) >= 1 }
            )
        ),
        DesiChallenge(
            id = "tiger_guardian",
            trophyEmoji = "🐅",
            title = "The Tiger Guardian of Bharat Challenge",
            rewardCash = 9_00_000,
            steps = listOf(
                StepCheck("Establish an Indian Wildlife Sanctuary") { DesiWildlifeSanctuary.hasReserve(it.save) },
                StepCheck("Rescue 4+ Indian Wildlife Species") { DesiWildlifeSanctuary.getSpeciesCount(it.save) >= 4 },
                StepCheck("Upgrade Eco-Safari & Drones to Level 3+") { DesiWildlifeSanctuary.getSafariLevel(it.save) >= 3 },
                StepCheck("Reach 85%+ Hidden Karma") { it.getKarma() >= 85 }
            )
        ),
        DesiChallenge(
            id = "himalayan_mystic",
            trophyEmoji = "✨",
            title = "The Himalayan Mystic Guru Challenge",
            rewardCash = 8_50_000,
            steps = listOf(
                StepCheck("Found a Yoga Ashram & Mystic Retreat") { DesiYogaAshram.hasAshram(it.save) },
                StepCheck("Guide 5,000+ Global Seekers") { DesiYogaAshram.getDisciples(it.save) >= 5_000L },
                StepCheck("Maintain 75%+ Spiritual Dharma") { DesiYogaAshram.getPurity(it.save) >= 75 },
                StepCheck("Keep Stress Under 25%") { it.getStress() <= 25 }
            )
        ),
        DesiChallenge(
            id = "platinum_beatmaker",
            trophyEmoji = "🎧",
            title = "The Platinum Desi Beatmaker Challenge",
            rewardCash = 8_50_000,
            steps = listOf(
                StepCheck("Launch Your Own Indian Record Label") { DesiMusicProducer.hasLabel(it.save) },
                StepCheck("Drop 3+ Singles / Albums") { DesiMusicProducer.getTracksDropped(it.save) >= 3 },
                StepCheck("Earn 2+ Certified Platinum Plaques") { DesiMusicProducer.getPlatinumPlaques(it.save) >= 2 },
                StepCheck("Reach 60%+ Fame") { it.getFame() >= 60 }
            )
        ),
        DesiChallenge(
            id = "himalayan_summiteer",
            trophyEmoji = "🏔️",
            title = "The Himalayan Summit Explorer Challenge",
            rewardCash = 7_50_000,
            steps = listOf(
                StepCheck("Summit 4+ Iconic Indian Peaks") { DesiOutdoorsHub.getSummitsCount(it.save) >= 4 },
                StepCheck("Land 3+ Coastal / River Fish Catches") { DesiOutdoorsHub.getTrophyFishCount(it.save) >= 3 },
                StepCheck("Buy Custom Overland Expedition Caravan") { it.save.getBoolean("kt_out_caravan", false) },
                StepCheck("Maintain 80%+ Physical Health") { it.health >= 80 }
            )
        ),
        DesiChallenge(
            id = "zeroday_cyber_legend",
            trophyEmoji = "💻",
            title = "The Zero-Day Cyber Legend Challenge",
            rewardCash = 9_50_000,
            steps = listOf(
                StepCheck("Train Coding Skill to Level 5+") { DesiRealismManager.getSkillLevel(it.save, "coding") >= 5 },
                StepCheck("Complete 4+ Bug Bounties or Cyber Ops") { DesiCyberOps.getTotalOps(it.save) >= 4 },
                StepCheck("Reach 85%+ Intelligence") { it.intelligence >= 85 },
                StepCheck("Keep a 100% Clean Legal Record") { !it.save.getBoolean("criminal_record", false) }
            )
        ),
        DesiChallenge(
            id = "param_vir_commander",
            trophyEmoji = "🎖️",
            title = "The Tri-Services Commander Challenge",
            rewardCash = 11_00_000,
            steps = listOf(
                StepCheck("Commission into Indian Army, IAF or Navy") { DesiArmedForces.hasEnlisted(it.save) },
                StepCheck("Earn 2+ Gallantry Medals") { DesiArmedForces.getMedals(it.save) >= 2 },
                StepCheck("Reach Senior Commander Rank (Lv 4+)") { DesiArmedForces.getRank(it.save) >= 4 },
                StepCheck("Keep a 100% Clean Legal Record") { !it.save.getBoolean("criminal_record", false) }
            )
        ),
        DesiChallenge(
            id = "global_supermodel",
            trophyEmoji = "👑",
            title = "The Lakmé to Paris Supermodel Challenge",
            rewardCash = 9_50_000,
            steps = listOf(
                StepCheck("Reach 85%+ Looks") { it.getLooks() >= 85 },
                StepCheck("Walk 3+ Fashion Shows / Magazine Covers") { DesiFashionRunway.getCoversCount(it.save) >= 3 },
                StepCheck("Launch Your Own Indian Couture Label") { DesiFashionRunway.hasCoutureLabel(it.save) },
                StepCheck("Reach Global Couture Supermodel (Tier 5)") { DesiFashionRunway.getTier(it.save) >= 5 }
            )
        ),
        DesiChallenge(
            id = "career_executive_legend",
            trophyEmoji = "💼",
            title = "The Master of Professions Challenge",
            rewardCash = 10_00_000,
            steps = listOf(
                StepCheck("Complete 3+ Part-Time / Freelance Gigs") { DesiJobsDirectory.getTotalGigsDone(it.save) >= 3 },
                StepCheck("Hold a Career from the 100+ Legal Directory") { DesiJobsDirectory.getJobsHeldCount(it.save) >= 1 },
                StepCheck("Reach Pinnacle Tier 5 in Any Legal Career") { DesiJobsDirectory.getHighestTierReached(it.save) >= 5 },
                StepCheck("Earn a Lifetime Retirement Pension") { it.save.getInt("kt_dir_pension_yr", 0) > 0 }
            )
        ),
        DesiChallenge(
            id = "shadow_underworld_kingpin",
            trophyEmoji = "🕶️",
            title = "The Shadow Underworld Kingpin Challenge",
            rewardCash = 12_00_000,
            steps = listOf(
                StepCheck("Enter Any of the 12 Underground Careers") { DesiUnderworldJobs.hasIllegalJob(it.save) },
                StepCheck("Recruit a Full 5/5 Underground Crew") { DesiUnderworldJobs.getCrewCount(it.save) >= 5 },
                StepCheck("Reach Rank 4 (Shadow Kingpin)") { DesiUnderworldJobs.getRank(it.save) >= 4 },
                StepCheck("Accumulate ₹1 Crore+ Underground Earnings") { DesiUnderworldJobs.getLifetimeBlackEarnings(it.save) >= 1_00_00_000L }
            )
        ),
        DesiChallenge(
            id = "himalayan_arch_mystic",
            trophyEmoji = "🔮",
            title = "The Himalayan Arch-Mystic Challenge",
            rewardCash = 9_00_000,
            steps = listOf(
                StepCheck("Join the Siddha or Tantrik Mystic Guild") { DesiMysticAcademy.hasJoined(it.save) },
                StepCheck("Win 3+ Mystic Mantra Duels") { DesiMysticAcademy.getDuelsWon(it.save) >= 3 },
                StepCheck("Reach Arch-Mystic Rank (Lv 5)") { DesiMysticAcademy.getRank(it.save) >= 5 },
                StepCheck("Reach 85%+ Intelligence") { it.intelligence >= 85 }
            )
        ),
        DesiChallenge(
            id = "bharat_league_mvp",
            trophyEmoji = "🏅",
            title = "The Bharat Franchise League MVP Challenge",
            rewardCash = 10_50_000,
            steps = listOf(
                StepCheck("Sign with a PKL, ISL, PBL or Chess Franchise") { DesiProSportsLeagues.hasContract(it.save) },
                StepCheck("Reach 85%+ Match Form") { DesiProSportsLeagues.getFormRating(it.save) >= 85 },
                StepCheck("Win 3+ Franchise Championship Trophies") { DesiProSportsLeagues.getTrophies(it.save) >= 3 },
                StepCheck("Reach 65%+ Fame") { it.getFame() >= 65 }
            )
        ),
        DesiChallenge(
            id = "peoples_reformer",
            trophyEmoji = "🇮🇳",
            title = "The Voice of Bharat Reformer Challenge",
            rewardCash = 8_50_000,
            steps = listOf(
                StepCheck("Launch a Grassroots Bharat Civic Movement") { DesiCivicMovements.hasMovement(it.save) },
                StepCheck("Mobilize 5,000+ Citizen Volunteers") { DesiCivicMovements.getVolunteers(it.save) >= 5_000L },
                StepCheck("Pass 2+ National Policy Reforms via PIL") { DesiCivicMovements.getReformsPassed(it.save) >= 2 },
                StepCheck("Reach 90%+ Hidden Karma") { it.getKarma() >= 90 }
            )
        ),
        DesiChallenge(
            id = "royal_maharaja_crown",
            trophyEmoji = "👑",
            title = "The Royal Heritage Maharaja Challenge",
            rewardCash = 15_00_000,
            steps = listOf(
                StepCheck("Verify Ancestry in an Indian Princely House") { DesiRoyalDynasty.hasRoyalTitle(it.save) },
                StepCheck("Complete the Grand Rajyabhishek Coronation") { DesiRoyalDynasty.getRoyalTier(it.save) >= 2 },
                StepCheck("Restore Heritage Palace to Level 4+") { DesiRoyalDynasty.getPalaceLevel(it.save) >= 4 },
                StepCheck("Maintain 85%+ Public Respect") { DesiRoyalDynasty.getPublicRespect(it.save) >= 85 }
            )
        ),
        DesiChallenge(
            id = "padma_chief_surgeon",
            trophyEmoji = "🩺",
            title = "The Padma Chief Surgeon Challenge",
            rewardCash = 11_00_000,
            steps = listOf(
                StepCheck("Earn an Undergraduate or Postgraduate Degree") { it.degreeCompleted || it.masterCompleted },
                StepCheck("Save 8+ Critical Lives in the Emergency Room") { DesiHospitalSurgeon.getLivesSaved(it.save) >= 8 },
                StepCheck("Reach 85%+ Intelligence") { it.intelligence >= 85 },
                StepCheck("Reach 85%+ Hidden Karma") { it.getKarma() >= 85 }
            )
        ),
        DesiChallenge(
            id = "ustad_rhythm_maestro",
            trophyEmoji = "🪘",
            title = "The Ustad & Bolly Maestro Challenge",
            rewardCash = 8_50_000,
            steps = listOf(
                StepCheck("Reach 80%+ Raga & Beat Mastery") { DesiRhythmConcert.getMastery(it.save) >= 80 },
                StepCheck("Perform 4+ Live Stage Concerts") { DesiRhythmConcert.getConcertsPlayed(it.save) >= 4 },
                StepCheck("Reach 60%+ Celebrity Fame") { it.getFame() >= 60 },
                StepCheck("Keep Stress Under 30%") { it.getStress() <= 30 }
            )
        ),
        DesiChallenge(
            id = "yaksha_night_lord",
            trophyEmoji = "🧛",
            title = "The Immortal Yaksha Night-Lord Challenge",
            rewardCash = 12_00_000,
            steps = listOf(
                StepCheck("Awaken the Yaksha or Vetala Night-Lord Bloodline") { DesiNightLord.isNightLord(it.save) },
                StepCheck("Win 3+ Solar Eclipse Duels") { DesiNightLord.getEclipseWins(it.save) >= 3 },
                StepCheck("Ascend to Yaksha Night-Lord (Rank 5)") { DesiNightLord.getRank(it.save) >= 5 },
                StepCheck("Maintain 80%+ Night Essence") { DesiNightLord.getEssence(it.save) >= 80 }
            )
        ),
        DesiChallenge(
            id = "arabian_ocean_captain",
            trophyEmoji = "🚢",
            title = "The Sovereign Ocean Captain Challenge",
            rewardCash = 14_00_000,
            steps = listOf(
                StepCheck("Acquire a Luxury Yacht or Ocean Liner") { DesiCruiseCaptain.hasVessel(it.save) },
                StepCheck("Command 4+ Safe Sea Voyages") { DesiCruiseCaptain.getVoyagesCount(it.save) >= 4 },
                StepCheck("Keep Hull Integrity at 85%+") { DesiCruiseCaptain.getHullCondition(it.save) >= 85 },
                StepCheck("Reach 70%+ Celebrity Fame") { it.getFame() >= 70 }
            )
        ),
        DesiChallenge(
            id = "custom_squad_legend",
            trophyEmoji = "👥",
            title = "The Legendary Inner Circle Challenge",
            rewardCash = 7_50_000,
            steps = listOf(
                StepCheck("Add 3+ Custom Friends / Rivals to Your Life") { DesiCustomPeople.getCount(it.save) >= 3 },
                StepCheck("Reach 75%+ Happiness") { it.happiness >= 75 },
                StepCheck("Reach 80%+ Hidden Karma") { it.getKarma() >= 80 },
                StepCheck("Reach Life Score 650+/1000") { it.getLifeScore() >= 650 }
            )
        )
    )

    fun getPermanentTrophyCount(context: Context): Int {
        val prefs = context.getSharedPreferences(DesiLifeProfile.PERMANENT_PREFS, Context.MODE_PRIVATE)
        return CHALLENGES.count { prefs.getBoolean("trophy_${it.id}", false) }
    }

    fun getClaimableChallengeCount(activity: Activity, engine: DesiEngine): Int {
        val prefs = activity.getSharedPreferences(DesiLifeProfile.PERMANENT_PREFS, Context.MODE_PRIVATE)
        return CHALLENGES.count { ch ->
            !prefs.getBoolean("trophy_${ch.id}", false) && ch.steps.all { it.passed(engine) }
        }
    }

    fun openChallengesHub(activity: Activity, engine: DesiEngine, onDone: () -> Unit) {
        val perm = activity.getSharedPreferences(DesiLifeProfile.PERMANENT_PREFS, Context.MODE_PRIVATE)
        val unlockedCount = getPermanentTrophyCount(activity)

        val choices = CHALLENGES.map { ch ->
            val unlocked = perm.getBoolean("trophy_${ch.id}", false)
            val doneSteps = ch.steps.count { it.passed(engine) }
            val ready = !unlocked && doneSteps == ch.steps.size

            val sub = when {
                unlocked -> "🏆 TROPHY UNLOCKED PERMANENTLY"
                ready -> "🎁 ALL STEPS DONE! TAP TO CLAIM ${DesiLifeProfile.formatInr(ch.rewardCash.toLong())}"
                else -> "Progress: $doneSteps/${ch.steps.size} steps • Reward: ${DesiLifeProfile.formatInr(ch.rewardCash.toLong())}"
            }

            DesiDialogChoice(ch.trophyEmoji, ch.title, sub) {
                if (ready) {
                    perm.edit().putBoolean("trophy_${ch.id}", true).apply()
                    engine.applyDelta(
                        cashDelta = ch.rewardCash,
                        fameDelta = 12,
                        happinessDelta = 15,
                        logText = "🏆 CHALLENGE COMPLETED: ${ch.title}! Claimed permanent trophy & ${DesiLifeProfile.formatInr(ch.rewardCash.toLong())}!",
                        celebrate = "${ch.trophyEmoji} CHALLENGE COMPLETE!"
                    )
                    onDone()
                } else {
                    val checklist = buildString {
                        append(if (unlocked) "🏆 PERMANENT TROPHY EARNED!\n\n" else "Complete every step below in one life:\n\n")
                        ch.steps.forEach { st ->
                            val ok = st.passed(engine)
                            append("${if (ok) "✅" else "○"}  ${st.label}\n")
                        }
                        append("\nReward: ${DesiLifeProfile.formatInr(ch.rewardCash.toLong())} + Permanent Trophy + Fame")
                    }
                    DesiTheme.showInfoSheet(activity, "${ch.trophyEmoji} ${ch.title}", checklist)
                }
            }
        }

        DesiTheme.showChoiceSheet(
            activity,
            "🏅 INDIAN CHALLENGES ($unlockedCount/${CHALLENGES.size} TROPHIES)",
            "BitLife-style multi-step challenges • Trophies stay forever across lives!",
            choices
        )
    }
}
