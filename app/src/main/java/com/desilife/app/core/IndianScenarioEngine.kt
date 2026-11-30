package com.desilife.app.core

import com.desilife.app.engine.DesiLifeProfile
import com.desilife.app.engine.LegacyRibbonManager
import kotlin.random.Random

data class ScenarioChoice(
    val label: String,
    val emoji: String,
    val apply: (DesiEngine) -> String
)

data class InteractiveScenario(
    val badge: String,
    val title: String,
    val prompt: String,
    val choices: List<ScenarioChoice>
)

object IndianScenarioEngine {

    private const val RECENT_PREF_KEY = "kt_recent_scenario_ids"
    private const val MAX_RECENT_MEMORY = 45
    private const val MAX_BONUS_MOMENTS_PER_YEAR = 3

    fun getTotalScenarioSpace(): Int = DesiProceduralScenarios.TOTAL_SCENARIO_COMBINATIONS + 24

    fun getRemainingBonusMoments(engine: DesiEngine): Int {
        val lastAge = engine.save.getInt("kt_moments_age", -1)
        val used = if (lastAge == engine.age) engine.save.getInt("kt_moments_used", 0) else 0
        return (MAX_BONUS_MOMENTS_PER_YEAR - used).coerceAtLeast(0)
    }

    fun consumeBonusMoment(engine: DesiEngine): Boolean {
        val rem = getRemainingBonusMoments(engine)
        if (rem <= 0) return false
        val usedNow = MAX_BONUS_MOMENTS_PER_YEAR - rem + 1
        engine.save.edit()
            .putInt("kt_moments_age", engine.age)
            .putInt("kt_moments_used", usedNow)
            .apply()
        return true
    }

    /**
     * Detects EVERY active role the player currently holds so scenarios always mirror
     * who you are right now (Toddler, School Kid, PUC Teen, College Student, MNC Worker,
     * Sarkari Officer, Politician, Startup Founder, ISRO, R&AW, Cricketer, Actor, Fighter,
     * Esports Pro, Creator, Tycoon, NRI, Syndicate, Prisoner, Spouse/Parent, or Senior).
     */
    fun detectActiveRoles(engine: DesiEngine): List<PlayerLifeRole> {
        val save = engine.save

        // 1. Strict Prison Lockdown: while jailed, ONLY prison scenarios fire!
        if (DesiWorldSync.isJailed(save)) {
            return listOf(PlayerLifeRole.PRISONER)
        }

        // 2. Toddler & Preschooler (Age 1–4): 100% Toddler scenarios!
        if (engine.age in 1..4) {
            return listOf(PlayerLifeRole.TODDLER)
        }

        // 3. School Student (Age 5–14)
        if (engine.age in 5..14) {
            val roles = mutableListOf(PlayerLifeRole.SCHOOL_STUDENT, PlayerLifeRole.SCHOOL_STUDENT)
            if (DesiEsportsArena.getTier(save) > 0) roles.add(PlayerLifeRole.ESPORTS_PRO)
            if (DesiCricketCareer.getLevel(engine) > 0) roles.add(PlayerLifeRole.PRO_CRICKETER)
            if (engine.getFame() >= 25) roles.add(PlayerLifeRole.CREATOR_MEDIA)
            if ((save.getString("kt_pet_name", "") ?: "").isNotEmpty()) roles.add(PlayerLifeRole.FAMILY_LIFE)
            return roles
        }

        // 4. PUC / High School Board Teen (Age 15–17)
        if (engine.age in 15..17) {
            val roles = mutableListOf(PlayerLifeRole.PUC_TEEN, PlayerLifeRole.PUC_TEEN)
            if (DesiCricketCareer.getLevel(engine) > 0) roles.add(PlayerLifeRole.PRO_CRICKETER)
            if (DesiEsportsArena.getTier(save) > 0) roles.add(PlayerLifeRole.ESPORTS_PRO)
            if (DesiFighterMode.hasJoined(save)) roles.add(PlayerLifeRole.PRO_FIGHTER)
            if (DesiCinemaStudio.getActorTier(engine) > 0) roles.add(PlayerLifeRole.CINEMA_STAR)
            if (engine.getFame() >= 20 || DesiPodcastEmpire.hasPodcast(save)) roles.add(PlayerLifeRole.CREATOR_MEDIA)
            if (DesiMusicProducer.hasLabel(save)) roles.add(PlayerLifeRole.MUSIC_PRODUCER)
            if (DesiOutdoorsHub.hasOutdoorActivity(save)) roles.add(PlayerLifeRole.OUTDOOR_EXPLORER)
            if (DesiCyberOps.getTotalOps(save) > 0) roles.add(PlayerLifeRole.CYBER_OPERATOR)
            if (DesiFashionRunway.getTier(save) > 0) roles.add(PlayerLifeRole.FASHION_MODEL)
            if (DesiJobsDirectory.getTotalGigsDone(save) > 0) roles.add(PlayerLifeRole.GIG_HUSTLER)
            if (DesiMysticAcademy.hasJoined(save)) roles.add(PlayerLifeRole.MYSTIC_ADEPT)
            if (DesiProSportsLeagues.hasContract(save)) roles.add(PlayerLifeRole.PRO_ATHLETE_LEAGUE)
            if (DesiCivicMovements.hasMovement(save)) roles.add(PlayerLifeRole.CIVIC_LEADER)
            if (DesiRhythmConcert.hasPerformed(save)) roles.add(PlayerLifeRole.RHYTHM_VIRTUOSO)
            if (DesiCustomPeople.getCount(save) > 0) roles.add(PlayerLifeRole.CUSTOM_CIRCLE)
            return roles
        }

        // 5. Adult & Senior Dynamic Multi-Role Pool (Age 18+)
        val activeRoles = mutableListOf<PlayerLifeRole>()

        // Education (Active College / Master's / PhD Student)
        val inCollege = (engine.degreeCourse.isNotEmpty() && !engine.degreeCompleted) ||
            (engine.masterCourse.isNotEmpty() && !engine.masterCompleted)
        if (inCollege) {
            activeRoles.add(PlayerLifeRole.COLLEGE_STUDENT)
            activeRoles.add(PlayerLifeRole.COLLEGE_STUDENT)
        }

        // Regular Careers (100+ Legal Careers Directory + Corporate / Public / Salaried)
        if (DesiJobsDirectory.hasActiveJob(save)) {
            activeRoles.add(PlayerLifeRole.LEGAL_CAREER_PRO)
            activeRoles.add(PlayerLifeRole.LEGAL_CAREER_PRO)
        }
        if (DesiJobsDirectory.getTotalGigsDone(save) > 0) {
            activeRoles.add(PlayerLifeRole.GIG_HUSTLER)
        }
        if (DesiUnderworldJobs.hasIllegalJob(save)) {
            activeRoles.add(PlayerLifeRole.UNDERWORLD_OPERATIVE)
            activeRoles.add(PlayerLifeRole.UNDERWORLD_OPERATIVE)
        }
        if ((save.getString("company", "") ?: "").isNotEmpty()) {
            activeRoles.add(PlayerLifeRole.MNC_WORKER)
            activeRoles.add(PlayerLifeRole.MNC_WORKER)
        }
        if ((save.getString("department", "") ?: "").isNotEmpty()) {
            activeRoles.add(PlayerLifeRole.GOVT_OFFICER)
            activeRoles.add(PlayerLifeRole.GOVT_OFFICER)
        }
        if ((save.getString("employment_job_name", "") ?: "").isNotEmpty()) {
            activeRoles.add(PlayerLifeRole.SALARIED_WORKER)
            activeRoles.add(PlayerLifeRole.SALARIED_WORKER)
        }

        // Specialised & High-Prestige Indian Roles (weighted strongly so your headline life shines!)
        if (DesiElectionArena.getOfficeLevel(save) > 0) {
            activeRoles.add(PlayerLifeRole.POLITICIAN)
            activeRoles.add(PlayerLifeRole.POLITICIAN)
        }
        if (DesiStartupTank.hasStartup(save)) {
            activeRoles.add(PlayerLifeRole.STARTUP_FOUNDER)
            activeRoles.add(PlayerLifeRole.STARTUP_FOUNDER)
        }
        if (DesiSpaceAgency.getRank(save) > 0) {
            activeRoles.add(PlayerLifeRole.ISRO_SCIENTIST)
            activeRoles.add(PlayerLifeRole.ISRO_SCIENTIST)
        }
        if (DesiSpyAgency.getRank(save) > 0) {
            activeRoles.add(PlayerLifeRole.RAW_AGENT)
            activeRoles.add(PlayerLifeRole.RAW_AGENT)
        }
        if (DesiCricketCareer.getLevel(engine) > 0) {
            activeRoles.add(PlayerLifeRole.PRO_CRICKETER)
            activeRoles.add(PlayerLifeRole.PRO_CRICKETER)
        }
        if (DesiCinemaStudio.getActorTier(engine) > 0) {
            activeRoles.add(PlayerLifeRole.CINEMA_STAR)
            activeRoles.add(PlayerLifeRole.CINEMA_STAR)
        }
        if (DesiFilmProductionStudio.hasBanner(save)) {
            activeRoles.add(PlayerLifeRole.FILM_DIRECTOR)
            activeRoles.add(PlayerLifeRole.FILM_DIRECTOR)
        }
        if (DesiWildlifeSanctuary.hasReserve(save)) {
            activeRoles.add(PlayerLifeRole.WILDLIFE_WARDEN)
            activeRoles.add(PlayerLifeRole.WILDLIFE_WARDEN)
        }
        if (DesiYogaAshram.hasAshram(save)) {
            activeRoles.add(PlayerLifeRole.YOGA_GURU)
            activeRoles.add(PlayerLifeRole.YOGA_GURU)
        }
        if (DesiMusicProducer.hasLabel(save)) {
            activeRoles.add(PlayerLifeRole.MUSIC_PRODUCER)
            activeRoles.add(PlayerLifeRole.MUSIC_PRODUCER)
        }
        if (DesiOutdoorsHub.hasOutdoorActivity(save)) {
            activeRoles.add(PlayerLifeRole.OUTDOOR_EXPLORER)
        }
        if (DesiCyberOps.getTotalOps(save) > 0) {
            activeRoles.add(PlayerLifeRole.CYBER_OPERATOR)
            activeRoles.add(PlayerLifeRole.CYBER_OPERATOR)
        }
        if (DesiArmedForces.hasEnlisted(save)) {
            activeRoles.add(PlayerLifeRole.DEFENCE_OFFICER)
            activeRoles.add(PlayerLifeRole.DEFENCE_OFFICER)
        }
        if (DesiFashionRunway.getTier(save) > 0) {
            activeRoles.add(PlayerLifeRole.FASHION_MODEL)
            activeRoles.add(PlayerLifeRole.FASHION_MODEL)
        }
        if (DesiMysticAcademy.hasJoined(save)) {
            activeRoles.add(PlayerLifeRole.MYSTIC_ADEPT)
            activeRoles.add(PlayerLifeRole.MYSTIC_ADEPT)
        }
        if (DesiProSportsLeagues.hasContract(save)) {
            activeRoles.add(PlayerLifeRole.PRO_ATHLETE_LEAGUE)
            activeRoles.add(PlayerLifeRole.PRO_ATHLETE_LEAGUE)
        }
        if (DesiCivicMovements.hasMovement(save)) {
            activeRoles.add(PlayerLifeRole.CIVIC_LEADER)
            activeRoles.add(PlayerLifeRole.CIVIC_LEADER)
        }
        if (DesiRoyalDynasty.hasRoyalTitle(save)) {
            activeRoles.add(PlayerLifeRole.ROYAL_HEIR)
            activeRoles.add(PlayerLifeRole.ROYAL_HEIR)
        }
        if (DesiHospitalSurgeon.getLivesSaved(save) > 0 ||
            DesiJobsDirectory.getActiveSectorId(save) == "MED"
        ) {
            activeRoles.add(PlayerLifeRole.ER_SURGEON)
            activeRoles.add(PlayerLifeRole.ER_SURGEON)
        }
        if (DesiRhythmConcert.hasPerformed(save)) {
            activeRoles.add(PlayerLifeRole.RHYTHM_VIRTUOSO)
        }
        if (DesiNightLord.isNightLord(save)) {
            activeRoles.add(PlayerLifeRole.NIGHT_LORD)
            activeRoles.add(PlayerLifeRole.NIGHT_LORD)
        }
        if (DesiCruiseCaptain.hasVessel(save)) {
            activeRoles.add(PlayerLifeRole.CRUISE_CAPTAIN)
            activeRoles.add(PlayerLifeRole.CRUISE_CAPTAIN)
        }
        if (DesiCustomPeople.getCount(save) > 0) {
            activeRoles.add(PlayerLifeRole.CUSTOM_CIRCLE)
            activeRoles.add(PlayerLifeRole.CUSTOM_CIRCLE)
        }
        if (DesiFighterMode.hasJoined(save)) {
            activeRoles.add(PlayerLifeRole.PRO_FIGHTER)
            activeRoles.add(PlayerLifeRole.PRO_FIGHTER)
        }
        if (DesiEsportsArena.getTier(save) > 0) {
            activeRoles.add(PlayerLifeRole.ESPORTS_PRO)
            activeRoles.add(PlayerLifeRole.ESPORTS_PRO)
        }
        if (engine.getFame() >= 25 || DesiPodcastEmpire.hasPodcast(save)) {
            activeRoles.add(PlayerLifeRole.CREATOR_MEDIA)
        }
        if (DesiBusinessFranchise.getOwnedBrandCount(save) > 0 ||
            DesiLandlordEmpire.getOwnedCount(save) > 0 ||
            engine.getNetWorth() >= 1_00_00_000L
        ) {
            activeRoles.add(PlayerLifeRole.TYCOON_LANDLORD)
        }
        if (DesiLifeProfile.isNri(save)) {
            activeRoles.add(PlayerLifeRole.NRI_ABROAD)
            activeRoles.add(PlayerLifeRole.NRI_ABROAD)
        }
        if (DesiSyndicateEmpire.getRank(save) > 0) {
            activeRoles.add(PlayerLifeRole.SYNDICATE)
        }

        // Personal & Family Life
        val hasPartner = (save.getString("kt_partner_name", "") ?: "").isNotEmpty() ||
            save.getBoolean("family_married", false)
        val hasKids = LegacyRibbonManager.parseChildren(save).isNotEmpty()
        val hasPet = (save.getString("kt_pet_name", "") ?: "").isNotEmpty()
        if (hasPartner || hasKids || hasPet) {
            activeRoles.add(PlayerLifeRole.FAMILY_LIFE)
        }

        // Senior Life
        if (engine.age >= 60) {
            activeRoles.add(PlayerLifeRole.SENIOR)
            activeRoles.add(PlayerLifeRole.SENIOR)
        }

        // Unemployed adult seeking direction
        if (activeRoles.none {
                it != PlayerLifeRole.FAMILY_LIFE && it != PlayerLifeRole.SENIOR
            } && engine.age < 60
        ) {
            activeRoles.add(PlayerLifeRole.UNEMPLOYED_SEEKER)
            activeRoles.add(PlayerLifeRole.UNEMPLOYED_SEEKER)
        }

        return activeRoles
    }

    fun pickScenarioForAge(engine: DesiEngine): InteractiveScenario? {
        if (engine.age < 1) return null
        val save = engine.save

        // Strict Prison or Toddler mode: always pick directly from their exact role!
        if (DesiWorldSync.isJailed(save)) {
            return generateUniqueFromRoles(engine, listOf(PlayerLifeRole.PRISONER))
        }
        if (engine.age in 1..4) {
            return generateUniqueFromRoles(engine, listOf(PlayerLifeRole.TODDLER))
        }

        // For age 5+: 76% Exact Active Role(s), 12% Everyday City Encounter, 12% Iconic Handcrafted / Festival
        val roll = Random.nextInt(100)
        return when {
            roll < 76 -> {
                val activeRoles = detectActiveRoles(engine)
                generateUniqueFromRoles(engine, activeRoles)
            }
            roll < 88 -> {
                generateUniqueFromRoles(engine, listOf(PlayerLifeRole.EVERYDAY_INDIA))
            }
            else -> {
                pickHandcraftedForAge(engine)
            }
        }
    }

    private fun generateUniqueFromRoles(engine: DesiEngine, roles: List<PlayerLifeRole>): InteractiveScenario {
        val recent = loadRecentIds(engine)
        var chosen: GeneratedScenario? = null

        // Try up to 10 draws to guarantee a scenario not seen recently
        repeat(10) {
            val role = roles.random()
            val candidate = DesiProceduralScenarios.generateForRole(role, engine)
            if (candidate.fingerprint !in recent) {
                chosen = candidate
                return@repeat
            }
            if (chosen == null) chosen = candidate
        }

        val finalPick = chosen ?: DesiProceduralScenarios.generateForRole(roles.first(), engine)
        rememberScenarioId(engine, finalPick.fingerprint)
        return finalPick.scenario
    }

    private fun loadRecentIds(engine: DesiEngine): Set<String> {
        val raw = engine.save.getString(RECENT_PREF_KEY, "") ?: ""
        return if (raw.isBlank()) emptySet() else raw.split("|").toSet()
    }

    private fun rememberScenarioId(engine: DesiEngine, id: String) {
        val raw = engine.save.getString(RECENT_PREF_KEY, "") ?: ""
        val list = if (raw.isBlank()) mutableListOf() else raw.split("|").toMutableList()
        list.remove(id)
        list.add(id)
        val trimmed = if (list.size > MAX_RECENT_MEMORY) list.takeLast(MAX_RECENT_MEMORY) else list
        engine.save.edit().putString(RECENT_PREF_KEY, trimmed.joinToString("|")).apply()
    }

    private fun pickHandcraftedForAge(engine: DesiEngine): InteractiveScenario {
        if (Random.nextInt(100) < 35) {
            return festivalScenarios().random()
        }
        val pool = when {
            engine.age in 5..12 -> childhoodScenarios()
            engine.age in 13..17 -> teenScenarios()
            engine.age in 18..25 -> youngAdultScenarios()
            engine.age in 26..58 -> adultScenarios()
            else -> seniorScenarios()
        }
        return pool.random()
    }

    private fun festivalScenarios(): List<InteractiveScenario> = listOf(
        InteractiveScenario(
            badge = "🪔 DIWALI SEASON",
            title = "Diwali Celebrations & Bonus",
            prompt = "The whole neighbourhood is lit up with diyas and fairy lights. Relatives are visiting and sweets are everywhere!",
            choices = listOf(
                ScenarioChoice("Host a grand family dinner & buy gifts (₹8,000)", "🪔") { e ->
                    if (e.money >= 8000) {
                        e.applyDelta(cashDelta = -8000, happinessDelta = 12, karmaDelta = 8, fameDelta = 1,
                            logText = "🪔 Hosted a memorable Diwali feast for family & neighbours!", celebrate = "Happy Diwali!")
                        "Everyone praised your warmth! Happiness +12, Karma +8."
                    } else {
                        e.applyDelta(happinessDelta = 6, karmaDelta = 4, logText = "🪔 Celebrated a cosy, heartfelt Diwali at home.")
                        "Budget was tight, so you celebrated simply at home with homemade sweets!"
                    }
                },
                ScenarioChoice("Play Teen Patti with cousins for fun", "🃏") { e ->
                    val win = Random.nextInt(100) < 55
                    if (win) {
                        val prize = Random.nextInt(2500, 18000)
                        e.applyDelta(cashDelta = prize, happinessDelta = 8, logText = "🃏 Won ${DesiLifeProfile.formatInr(prize.toLong())} in Diwali Teen Patti!", celebrate = "Diwali Jackpot!")
                        "Lucky night! You won ${DesiLifeProfile.formatInr(prize.toLong())} at the Diwali table."
                    } else {
                        val loss = minOf(e.money, Random.nextInt(1500, 8000))
                        e.applyDelta(cashDelta = -loss, happinessDelta = -3, logText = "🃏 Lost ${DesiLifeProfile.formatInr(loss.toLong())} playing Diwali Teen Patti.")
                        "Tough luck—lost ${DesiLifeProfile.formatInr(loss.toLong())}, but the banter was fun."
                    }
                },
                ScenarioChoice("Donate sweets & clothes to an orphanage (₹3,000)", "🪷") { e ->
                    if (e.money < 3000) {
                        e.applyDelta(happinessDelta = 3, karmaDelta = 3, logText = "🪷 Volunteered time at a local orphanage on Diwali (short of ₹3,000 cash).")
                        "Short of ₹3,000 cash, so you volunteered your time & lit diyas with the kids instead! Karma +3."
                    } else {
                        e.applyDelta(cashDelta = -3000, happinessDelta = 10, karmaDelta = 14, stressDelta = -8,
                            logText = "🪷 Shared ₹3,000 of Diwali sweets and clothes with children in need.")
                        "Deep peace and blessings! Karma +14, Stress -8."
                    }
                }
            )
        ),
        InteractiveScenario(
            badge = "🏏 IPL FEVER",
            title = "IPL Final Night",
            prompt = "It is the last over of the IPL Final! Your friends are glued to the big screen at a packed café.",
            choices = listOf(
                ScenarioChoice("Cheer live with friends & treat everyone (₹2,000)", "🎉") { e ->
                    if (e.money < 2000) {
                        e.applyDelta(happinessDelta = 4, logText = "📺 Watched the IPL Final thriller on TV at home (short of ₹2,000 café treat).")
                        "Wallet was under ₹2,000, so you cheered from the living room sofa instead! Happy +4."
                    } else {
                        e.applyDelta(cashDelta = -2000, happinessDelta = 10, stressDelta = -6,
                            logText = "🏏 Watched an unforgettable IPL Final thriller & treated friends (-₹2,000)!")
                        "Last-ball six! Unforgettable night. Happiness +10, Stress -6."
                    }
                },
                ScenarioChoice("Upload a passionate post-match rant reel", "📱") { e ->
                    val viral = Random.nextInt(100) < 40
                    if (viral) {
                        e.applyDelta(fameDelta = 7, happinessDelta = 9, cashDelta = 12000,
                            logText = "🔥 Your IPL Final reaction reel went viral across India!", celebrate = "Viral Reel!")
                        "Your cricket breakdown reel blew up! Fame +7, +₹12,000."
                    } else {
                        e.applyDelta(fameDelta = 1, happinessDelta = 3, logText = "📱 Posted an IPL match reaction video online.")
                        "Got solid engagement and fun comments from cricket fans."
                    }
                },
                ScenarioChoice("Skip the match and sleep early", "😴") { e ->
                    e.applyDelta(healthDelta = 5, stressDelta = -5, logText = "😴 Skipped IPL chaos for a full 8-hour rest.")
                    "Woke up refreshed while everyone else was groggy. Health +5."
                }
            )
        ),
        InteractiveScenario(
            badge = "🎨 HOLI FESTIVAL",
            title = "Rang Barse — Holi Morning",
            prompt = "Your friends show up outside your gate with water balloons, gulal, and thandai!",
            choices = listOf(
                ScenarioChoice("Jump right in and play all morning", "🎨") { e ->
                    e.applyDelta(happinessDelta = 11, stressDelta = -9, looksDelta = -1,
                        logText = "🎨 Played Holi with gulal, music and friends!", celebrate = "Happy Holi!")
                    "Covered in neon pink gulal and grinning ear to ear! Happiness +11, Stress -9."
                },
                ScenarioChoice("Stick to organic colours & click aesthetic photos", "📸") { e ->
                    e.applyDelta(happinessDelta = 6, looksDelta = 4, fameDelta = 2,
                        logText = "📸 Shared festive Holi portraits online.")
                    "Your festive photos looked straight out of a movie! Looks +4, Fame +2."
                },
                ScenarioChoice("Stay indoors and work on self-improvement", "📚") { e ->
                    e.applyDelta(intelDelta = 4, happinessDelta = -2, logText = "📚 Used the Holi holiday to study and plan ahead.")
                    "Productive quiet day! Smarts +4."
                }
            )
        )
    )

    private fun childhoodScenarios(): List<InteractiveScenario> = listOf(
        InteractiveScenario(
            badge = "🏏 GULLY CRICKET",
            title = "Broken Neighbour's Window!",
            prompt = "You smashed a huge six during gully cricket and shattered Sharma Uncle's balcony glass!",
            choices = listOf(
                ScenarioChoice("Admit it honestly and apologise", "🙏") { e ->
                    e.applyDelta(karmaDelta = 10, happinessDelta = 2,
                        logText = "🙏 Apologised honestly to Sharma Uncle for breaking his window.")
                    "Sharma Uncle was surprised by your honesty and forgave you! Karma +10."
                },
                ScenarioChoice("Sprint away with the bat!", "🏃") { e ->
                    e.applyDelta(karmaDelta = -6, healthDelta = 2, happinessDelta = 5,
                        logText = "🏃 Ran away after smashing a gully cricket six through a window.")
                    "You escaped at lightning speed! Health +2, Karma -6."
                },
                ScenarioChoice("Blame the bowler for bowling a full toss", "😅") { e ->
                    e.applyDelta(karmaDelta = -3, intelDelta = 2,
                        logText = "😅 Talked your way out of a gully cricket glass-breaking incident.")
                    "Somehow your fast talking worked, though your friend glared at you."
                }
            )
        ),
        InteractiveScenario(
            badge = "🏫 SCHOOL LIFE",
            title = "Annual Science Exhibition",
            prompt = "Your teacher asks who wants to build a working model for the school Science Fair.",
            choices = listOf(
                ScenarioChoice("Build a solar-powered smart village model", "🔋") { e ->
                    e.applyDelta(intelDelta = 7, happinessDelta = 6, fameDelta = 1,
                        logText = "🏆 Won first prize at the school Science Exhibition!", celebrate = "1st Prize!")
                    "The principal applauded your project! Smarts +7, Happiness +6."
                },
                ScenarioChoice("Join the school cricket / sports team instead", "🏏") { e ->
                    e.applyDelta(healthDelta = 7, happinessDelta = 8, looksDelta = 2,
                        logText = "🏏 Represented your school in inter-school sports.")
                    "Great stamina and teamwork! Health +7, Happiness +8."
                },
                ScenarioChoice("Skip it and play video games at home", "🎮") { e ->
                    e.applyDelta(happinessDelta = 5, intelDelta = -1,
                        logText = "🎮 Spent the weekend gaming instead of attending the science fair.")
                    "Relaxing weekend, though you missed out on bonus marks."
                }
            )
        ),
        InteractiveScenario(
            badge = "🍬 FAMILY MOMENT",
            title = "Grandparents' Visit",
            prompt = "Your Ajja and Ajji visit with homemade snacks and slip a crisp ₹500 note into your pocket!",
            choices = listOf(
                ScenarioChoice("Save every rupee in your piggy bank", "🐷") { e ->
                    e.applyDelta(cashDelta = 500, intelDelta = 3, happinessDelta = 4,
                        logText = "🐷 Saved ₹500 gifted by grandparents.")
                    "Smart habit early in life! +₹500, Smarts +3."
                },
                ScenarioChoice("Buy ice-cream & samosas for all your friends", "🍦") { e ->
                    e.applyDelta(happinessDelta = 10, karmaDelta = 6,
                        logText = "🍦 Treated your friends to ice-cream with pocket money.")
                    "Instant playground legend! Happiness +10, Karma +6."
                }
            )
        )
    )

    private fun teenScenarios(): List<InteractiveScenario> = listOf(
        InteractiveScenario(
            badge = "📚 BOARD EXAM PRESSURE",
            title = "Sharmaji Ka Beta Comparison",
            prompt = "At a family wedding, a relative loudly compares your marks to their son who scored 98%.",
            choices = listOf(
                ScenarioChoice("Use it as fuel and study harder", "🔥") { e ->
                    e.applyDelta(intelDelta = 6, stressDelta = 4, happinessDelta = 2,
                        logText = "🔥 Turned relative comparisons into pure study motivation.")
                    "Silent grind mode activated! Smarts +6."
                },
                ScenarioChoice("Smile politely and change the topic with charm", "😎") { e ->
                    e.applyDelta(happinessDelta = 6, stressDelta = -6, looksDelta = 2,
                        logText = "😎 Handled nosy relatives at a wedding with effortless charm.")
                    "Everyone laughed at your witty comeback! Stress -6, Happiness +6."
                },
                ScenarioChoice("Roast them back in front of the buffet", "🌶️") { e ->
                    e.applyDelta(happinessDelta = 8, karmaDelta = -5, fameDelta = 1,
                        logText = "🌶️ Delivered a legendary comeback to a nosy relative.")
                    "Cousins cheered, parents gasped! Happiness +8, Karma -5."
                }
            )
        ),
        InteractiveScenario(
            badge = "📱 TEEN CREATOR",
            title = "College Fest Reels",
            prompt = "Your friend asks you to star in a comedy skit reel during your school/PUC fest.",
            choices = listOf(
                ScenarioChoice("Give it your all on stage", "🎬") { e ->
                    e.applyDelta(fameDelta = 5, looksDelta = 3, happinessDelta = 8,
                        logText = "🎬 Stole the show at the annual fest skit!")
                    "The whole auditorium erupted! Fame +5, Looks +3."
                },
                ScenarioChoice("Edit the video & run the tech booth", "💻") { e ->
                    e.applyDelta(intelDelta = 5, cashDelta = 2000, happinessDelta = 5,
                        logText = "💻 Ran video editing and tech production for the fest (+₹2,000).")
                    "Organisers paid you for your editing skills! +₹2,000, Smarts +5."
                },
                ScenarioChoice("Watch from the back row with samosas", "🥟") { e ->
                    e.applyDelta(happinessDelta = 4, stressDelta = -5,
                        logText = "🥟 Enjoyed the fest peacefully from the audience.")
                    "Zero stress, maximum snacks!"
                }
            )
        ),
        InteractiveScenario(
            badge = "🏋️ FITNESS",
            title = "Morning Workout Invite",
            prompt = "Your senior invites you to join 6 AM badminton and gym sessions before classes.",
            choices = listOf(
                ScenarioChoice("Commit to the 6 AM routine", "🏸") { e ->
                    e.applyDelta(healthDelta = 9, looksDelta = 5, stressDelta = -6,
                        logText = "🏸 Started a disciplined 6 AM badminton & fitness routine.")
                    "Energy levels through the roof! Health +9, Looks +5."
                },
                ScenarioChoice("Snooze the alarm — sleep is sacred", "🛌") { e ->
                    e.applyDelta(happinessDelta = 3, healthDelta = -2,
                        logText = "🛌 Chose extra sleep over 6 AM workouts.")
                    "Comfy blanket won today."
                }
            )
        ),
        InteractiveScenario(
            badge = "🛰️ ISRO YUVIKA",
            title = "ISRO Student Space Hackathon",
            prompt = "ISRO announces a national student satellite coding & robotics challenge in Bengaluru!",
            choices = listOf(
                ScenarioChoice("Stay up 48 hours and submit a lunar rover prototype", "🚀") { e ->
                    e.applyDelta(intelDelta = 9, happinessDelta = 9, fameDelta = 4, stressDelta = 5, cashDelta = 15000,
                        logText = "🛰️ Won a national medal at the ISRO Student Space Hackathon (+₹15,000)!", celebrate = "ISRO MEDALIST!")
                    "ISRO scientists praised your design! Smarts +9, Fame +4, +₹15,000."
                },
                ScenarioChoice("Join as the team presenter & pitch lead", "🎤") { e ->
                    e.applyDelta(fameDelta = 5, looksDelta = 2, happinessDelta = 7, intelDelta = 3,
                        logText = "🎤 Delivered a standout pitch at the ISRO Student Hackathon.")
                    "Judges loved your stage presence! Fame +5, Smarts +3."
                },
                ScenarioChoice("Watch the live launch stream from home", "📺") { e ->
                    e.applyDelta(happinessDelta = 4, intelDelta = 2, logText = "📺 Cheered on an ISRO rocket launch live with family.")
                    "Pure goosebumps watching the rocket lift off!"
                }
            )
        ),
        InteractiveScenario(
            badge = "💃 WEDDING SANGEET",
            title = "Big Fat Cousin's Sangeet Dance-Off",
            prompt = "The DJ drops a classic Bollywood banger at your cousin's wedding and everyone drags you onto the stage!",
            choices = listOf(
                ScenarioChoice("Go full Bollywood hero/heroine & own the stage!", "🕺") { e ->
                    e.applyDelta(happinessDelta = 12, looksDelta = 4, fameDelta = 4, stressDelta = -10,
                        logText = "🕺 Stole the spotlight during a cousin's wedding Sangeet dance-off!", celebrate = "SANGEET STAR!")
                    "Aunties clapped, cousins cheered, and the reel hit 10k views!"
                },
                ScenarioChoice("Quietly slip away to the gulab jamun counter", "🍮") { e ->
                    e.applyDelta(happinessDelta = 6, stressDelta = -5, logText = "🍮 Enjoyed hot gulab jamun while watching the Sangeet.")
                    "Zero embarrassment, maximum dessert."
                }
            )
        )
    )

    private fun youngAdultScenarios(): List<InteractiveScenario> = listOf(
        InteractiveScenario(
            badge = "🚀 STARTUP SPARK",
            title = "Chai Tapri Startup Idea",
            prompt = "Over cutting chai at 11 PM, your college buddy pitches a hyperlocal delivery app and asks you to chip in ₹25,000.",
            choices = listOf(
                ScenarioChoice("Invest ₹25,000 as an early co-founder", "🚀") { e ->
                    if (e.money < 25000) {
                        e.applyDelta(intelDelta = 3, logText = "💡 Brainstormed a startup idea over cutting chai.")
                        "You didn't have ₹25,000 yet, so you helped with strategy instead (+3 Smarts)."
                    } else if (Random.nextInt(100) < 48) {
                        val payout = Random.nextInt(75000, 220000)
                        e.applyDelta(cashDelta = payout - 25000, intelDelta = 5, happinessDelta = 12, fameDelta = 4,
                            logText = "🚀 Your chai-tapri startup got angel-funded! Profit: ${DesiLifeProfile.formatInr((payout - 25000).toLong())}.",
                            celebrate = "Startup Funded!")
                        "Angel investors loved the prototype! Net gain: +${DesiLifeProfile.formatInr((payout - 25000).toLong())}."
                    } else {
                        e.applyDelta(cashDelta = -25000, intelDelta = 6, stressDelta = 6,
                            logText = "📉 The college startup folded, but you learned real product lessons.")
                        "The app ran out of runway (-₹25,000), but your experience boosted Smarts +6."
                    }
                },
                ScenarioChoice("Build a side freelance gig instead", "💻") { e ->
                    val earned = Random.nextInt(12000, 45000)
                    e.applyDelta(cashDelta = earned, intelDelta = 4, stressDelta = 4,
                        logText = "💻 Completed freelance projects and earned ${DesiLifeProfile.formatInr(earned.toLong())}.")
                    "Smart risk-free hustle! Earned +${DesiLifeProfile.formatInr(earned.toLong())}."
                },
                ScenarioChoice("Just enjoy the chai and pass", "☕") { e ->
                    e.applyDelta(happinessDelta = 4, stressDelta = -4,
                        logText = "☕ Enjoyed late-night cutting chai and laughs with friends.")
                    "Good memories, zero financial risk."
                }
            )
        ),
        InteractiveScenario(
            badge = "🚨 CYBER ALERT",
            title = "Suspicious UPI 'Cashback' Call",
            prompt = "A caller claiming to be from your bank says you won ₹50,000 cashback and asks you to enter your UPI PIN to 'receive' it.",
            choices = listOf(
                ScenarioChoice("Hang up & report the scammer on 1930", "🛡️") { e ->
                    e.applyDelta(intelDelta = 4, karmaDelta = 8, happinessDelta = 4,
                        logText = "🛡️ Spotted and reported a UPI scammer immediately.")
                    "Never enter a PIN to receive money! Smarts +4, Karma +8."
                },
                ScenarioChoice("Record a funny prank video exposing them", "🎥") { e ->
                    e.applyDelta(fameDelta = 5, happinessDelta = 7, karmaDelta = 5,
                        logText = "🎥 Exposed a UPI scammer in a viral awareness reel!")
                    "People loved your scam-buster clip! Fame +5."
                },
                ScenarioChoice("Fall for it and enter your UPI PIN", "😬") { e ->
                    val lost = minOf(e.money, Random.nextInt(5000, 25000))
                    e.applyDelta(cashDelta = -lost, happinessDelta = -10, stressDelta = 10,
                        logText = "😬 Lost ${DesiLifeProfile.formatInr(lost.toLong())} to a UPI phishing scam.")
                    "Ouch! Lost ${DesiLifeProfile.formatInr(lost.toLong())}. Hard lesson learned."
                }
            )
        ),
        InteractiveScenario(
            badge = "🛵 ROAD TRIP",
            title = "Spontaneous Goa / Coorg Plan",
            prompt = "For once, the WhatsApp group Goa trip is actually happening! Cost: ₹12,000.",
            choices = listOf(
                ScenarioChoice("Pack your bags and go! (₹12,000)", "🏖️") { e ->
                    if (e.money >= 12000) {
                        e.applyDelta(cashDelta = -12000, happinessDelta = 15, stressDelta = -15, looksDelta = 2,
                            logText = "🏖️ Finally made the legendary friends' road trip happen!", celebrate = "Trip Approved!")
                        "Sunsets, coastal highways and zero regrets! Happiness +15, Stress -15."
                    } else {
                        e.applyDelta(happinessDelta = -3, logText = "😔 Had to skip the road trip due to tight cash.")
                        "Not enough cash this time—next year for sure."
                    }
                },
                ScenarioChoice("Cancel last minute like a true legend", "📱") { e ->
                    e.applyDelta(happinessDelta = 2, cashDelta = 0,
                        logText = "📱 Cancelled the Goa trip at the last minute (classic move).")
                    "Your wallet survived, though the group chat roasted you for a week."
                }
            )
        ),
        InteractiveScenario(
            badge = "🚦 BENGALURU TRAFFIC",
            title = "Stuck at Silk Board Junction",
            prompt = "Your cab hasn't moved in 45 minutes. You notice a startup angel investor working on a laptop in the car right next to you!",
            choices = listOf(
                ScenarioChoice("Roll down the window & give a 30-second elevator pitch!", "🚀") { e ->
                    val hit = Random.nextInt(100) < 60
                    if (hit) {
                        e.applyDelta(cashDelta = 35000, intelDelta = 4, fameDelta = 4, happinessDelta = 10,
                            logText = "🚦 Pitched an investor mid-traffic at Silk Board and landed a ₹35,000 advisory gig!", celebrate = "PEAK BENGALURU!")
                        "Peak Bengaluru moment! They loved your grit and hired you for a sprint (+₹35,000)."
                    } else {
                        e.applyDelta(happinessDelta = 3, intelDelta = 2, logText = "🚦 Made a funny LinkedIn post about Silk Board traffic.")
                        "They laughed and exchanged LinkedIn profiles!"
                    }
                },
                ScenarioChoice("Listen to a finance podcast & chill", "🎧") { e ->
                    e.applyDelta(intelDelta = 4, stressDelta = -6, logText = "🎧 Turned heavy city traffic into a calm podcast learning session.")
                    "Zero road rage, Smarts +4, Stress -6."
                }
            )
        ),
        InteractiveScenario(
            badge = "🌮 STREET FOOD",
            title = "Legendary Midnight Dosa / Chaat Stall",
            prompt = "You discover a tiny hidden roadside stall serving the crispiest ghee roast dosa in town.",
            choices = listOf(
                ScenarioChoice("Shoot a heartfelt food-vlog reel supporting the uncle", "🎥") { e ->
                    e.applyDelta(karmaDelta = 12, fameDelta = 6, happinessDelta = 10,
                        logText = "🎥 Your food-vlog reel made a humble dosa uncle famous overnight!", celebrate = "HEART OF GOLD!")
                    "Huge queues formed the next day! Karma +12, Fame +6."
                },
                ScenarioChoice("Eat two plates in peace & tip ₹500 (₹700)", "🍽️") { e ->
                    if (e.money < 700) {
                        e.applyDelta(happinessDelta = 2, logText = "😅 Craved midnight ghee roast dosa, but pockets were short of ₹700.")
                        "Wallet was short of ₹700 — saved the stall location for payday!"
                    } else {
                        e.applyDelta(cashDelta = -700, happinessDelta = 9, karmaDelta = 6, stressDelta = -7,
                            logText = "🍽️ Enjoyed heavenly midnight ghee roast dosa and left a generous tip (-₹700).")
                        "Pure soul food! Happiness +9, Karma +6."
                    }
                }
            )
        ),
        InteractiveScenario(
            badge = "🏟️ WORLD CUP FINAL",
            title = "Last-Minute Stadium Ticket Offer",
            prompt = "A friend has an extra ticket to the India vs Australia World Cup Final tonight for ₹15,000!",
            choices = listOf(
                ScenarioChoice("Buy it & paint the tricolour on your cheeks! (₹15,000)", "🇮🇳") { e ->
                    if (e.money >= 15000) {
                        e.applyDelta(cashDelta = -15000, happinessDelta = 18, stressDelta = -16, fameDelta = 3,
                            logText = "🇮🇳 Watched India lift the trophy live from the stadium stands!", celebrate = "BLEED BLUE!")
                        "Your face flashed on the giant stadium screen! Happiness +18, Stress -16."
                    } else {
                        e.applyDelta(happinessDelta = 5, logText = "📺 Watched the thrilling World Cup Final with family at home.")
                        "Cash was tight, so you roared from the living room sofa!"
                    }
                },
                ScenarioChoice("Host a screening party at home instead", "🎉") { e ->
                    e.applyDelta(happinessDelta = 10, karmaDelta = 4, stressDelta = -8,
                        logText = "🎉 Hosted a loud, joyful World Cup watch party at home.")
                    "Best atmosphere without stadium traffic!"
                }
            )
        )
    )

    private fun adultScenarios(): List<InteractiveScenario> = listOf(
        InteractiveScenario(
            badge = "📈 DALAL STREET",
            title = "Hot Stock Tip from Uncle",
            prompt = "At Sunday lunch, your uncle whispers about a 'guaranteed multibagger' small-cap stock.",
            choices = listOf(
                ScenarioChoice("Invest ₹50,000 in the tip", "📊") { e ->
                    if (e.money < 50000) {
                        e.applyDelta(intelDelta = 2, logText = "📊 Listened politely to your uncle's stock market tips.")
                        "You didn't have ₹50,000 spare cash—probably for the best!"
                    } else if (Random.nextInt(100) < 42) {
                        val gain = Random.nextInt(45000, 180000)
                        e.applyDelta(cashDelta = gain, happinessDelta = 10,
                            logText = "📈 Uncle's small-cap tip actually surged! Profit: +${DesiLifeProfile.formatInr(gain.toLong())}.",
                            celebrate = "Multibagger!")
                        "Shockingly, Uncle was right! Profit: +${DesiLifeProfile.formatInr(gain.toLong())}."
                    } else {
                        e.applyDelta(cashDelta = -32000, stressDelta = 9, happinessDelta = -7,
                            logText = "📉 Uncle's stock tip hit lower circuit (-₹32,000).")
                        "Lower circuit! Lost ₹32,000. Always research before buying."
                    }
                },
                ScenarioChoice("Put ₹25,000 into steady Index SIP / Gold instead", "🪙") { e ->
                    if (e.money >= 25000) {
                        val gain = Random.nextInt(3500, 12000)
                        e.applyDelta(cashDelta = gain, intelDelta = 4, stressDelta = -3,
                            logText = "🪙 Stayed disciplined with Index & Gold investing (+${DesiLifeProfile.formatInr(gain.toLong())}).")
                        "Steady compounding beats hype! Net return: +${DesiLifeProfile.formatInr(gain.toLong())}."
                    } else {
                        e.applyDelta(intelDelta = 3, logText = "📚 Studied long-term investing basics.")
                        "Smart financial discipline! Smarts +3."
                    }
                },
                ScenarioChoice("Smile, nod, and ask for more biryani", "🍛") { e ->
                    e.applyDelta(happinessDelta = 5, stressDelta = -4,
                        logText = "🍛 Enjoyed Sunday family biryani without taking risky stock tips.")
                    "Best return on investment: second helping of biryani."
                }
            )
        ),
        InteractiveScenario(
            badge = "🌧️ MONSOON LIFE",
            title = "Heavy Coastal Monsoon",
            prompt = "Non-stop monsoon rain floods the main highway right before an important meeting.",
            choices = listOf(
                ScenarioChoice("Brave the rain and still show up on time", "☔") { e ->
                    e.applyDelta(cashDelta = 15000, healthDelta = -4, karmaDelta = 5, fameDelta = 1,
                        logText = "☔ Showed up through heavy monsoon rain and earned a ₹15,000 bonus!")
                    "Your dedication impressed everyone! +₹15,000 bonus (Health -4)."
                },
                ScenarioChoice("Switch to remote call & sip hot filter coffee", "☕") { e ->
                    e.applyDelta(happinessDelta = 7, stressDelta = -6, healthDelta = 3,
                        logText = "☕ Handled work smoothly from home during monsoon rains.")
                    "Smart, dry, and stress-free! Happiness +7, Stress -6."
                },
                ScenarioChoice("Help a stranded elder cross the flooded street", "🤝") { e ->
                    e.applyDelta(karmaDelta = 14, happinessDelta = 9, healthDelta = -2,
                        logText = "🤝 Helped a stranded neighbour safely home during heavy rain.")
                    "They blessed you wholeheartedly! Karma +14, Happiness +9."
                }
            )
        ),
        InteractiveScenario(
            badge = "🏥 WELLNESS CHECK",
            title = "Annual Full-Body Health Checkup",
            prompt = "Your family insists you get a preventive health checkup and cut down on late-night stress.",
            choices = listOf(
                ScenarioChoice("Complete full checkup & start yoga (₹4,000)", "🧘") { e ->
                    if (e.money < 4000) {
                        e.applyDelta(healthDelta = 3, stressDelta = -4, logText = "🧘 Started free morning yoga at home (short of ₹4,000 for lab checkup).")
                        "Short of ₹4,000 for private lab tests, so you started free home yoga instead! Health +3."
                    } else {
                        e.applyDelta(cashDelta = -4000, healthDelta = 11, stressDelta = -12, happinessDelta = 5,
                            logText = "🧘 Completed ₹4,000 preventive health checkup and started daily yoga.")
                        "Doctor gave a thumbs-up! Health +11, Stress -12."
                    }
                },
                ScenarioChoice("Ignore it — 'I'm totally fine!'", "🤷") { e ->
                    e.applyDelta(healthDelta = -5, stressDelta = 5,
                        logText = "🤷 Skipped annual health checkup due to busy schedule.")
                    "Stress crept up a bit. Health -5."
                }
            )
        ),
        InteractiveScenario(
            badge = "📜 ANCESTRAL LAND",
            title = "Village Ancestral Property Settlement",
            prompt = "Your extended family gathers at the Taluk office to settle an old ancestral coconut-grove boundary record.",
            choices = listOf(
                ScenarioChoice("Verify survey records & settle fairly with everyone", "🤝") { e ->
                    val share = Random.nextInt(1_20_000, 4_50_000)
                    e.applyDelta(cashDelta = share, karmaDelta = 12, happinessDelta = 10,
                        logText = "📜 Settled ancestral land records peacefully and received your fair share (${DesiLifeProfile.formatInr(share.toLong())})!",
                        celebrate = "PEACEFUL SETTLEMENT!")
                    "Clean paperwork and family unity! +${DesiLifeProfile.formatInr(share.toLong())}, Karma +12."
                },
                ScenarioChoice("Fight aggressively in court for a bigger slice", "⚖️") { e ->
                    val won = Random.nextInt(100) < 45
                    if (won) {
                        val share = Random.nextInt(3_50_000, 9_00_000)
                        e.applyDelta(cashDelta = share, karmaDelta = -10, stressDelta = 12,
                            logText = "⚖️ Won a heated ancestral property dispute (+${DesiLifeProfile.formatInr(share.toLong())}).")
                        "Big payout (+${DesiLifeProfile.formatInr(share.toLong())}), though relatives stopped calling."
                    } else {
                        val fee = minOf(e.money, 45_000)
                        e.applyDelta(cashDelta = -fee, karmaDelta = -8, stressDelta = 14, happinessDelta = -8,
                            logText = "⚖️ Ancestral land litigation dragged on with ₹45,000 in legal fees.")
                        "Case adjourned for another year. Stress +14."
                    }
                },
                ScenarioChoice("Gift your share to build a village library", "📚") { e ->
                    e.applyDelta(karmaDelta = 20, fameDelta = 6, happinessDelta = 14,
                        logText = "📚 Donated your ancestral land share to build a free community library!", celebrate = "VILLAGE HERO!")
                    "The whole taluk honoured your generosity! Karma +20, Fame +6."
                }
            )
        ),
        InteractiveScenario(
            badge = "💼 APPRAISAL SEASON",
            title = "Annual Bonus & Hike Negotiation",
            prompt = "It's March appraisal week! Management offers a modest 7% hike, even though you carried the toughest projects all year.",
            choices = listOf(
                ScenarioChoice("Present your numbers calmly & negotiate for a performance bonus", "📊") { e ->
                    val bonus = Random.nextInt(45_000, 1_80_000)
                    e.applyDelta(cashDelta = bonus, intelDelta = 3, happinessDelta = 10,
                        logText = "💼 Negotiated a well-deserved ${DesiLifeProfile.formatInr(bonus.toLong())} performance bonus!", celebrate = "BONUS SECURED!")
                    "Data never lies! Management approved a ${DesiLifeProfile.formatInr(bonus.toLong())} bonus."
                },
                ScenarioChoice("Accept quietly and focus on your side-hustle/startup", "⚡") { e ->
                    e.applyDelta(intelDelta = 4, stressDelta = -4,
                        logText = "⚡ Kept stress low at work and channelled energy into building your own future.")
                    "Smart long-term move! Smarts +4, Stress -4."
                }
            )
        ),
        InteractiveScenario(
            badge = "🍛 MIDNIGHT DILEMMA",
            title = "Late-Night Biryani App Notification",
            prompt = "It is 11:30 PM. A food delivery app pings you with 'FLAT 50% OFF Hyderabadi Biryani' — right after you swore to eat clean!",
            choices = listOf(
                ScenarioChoice("Order the Biryani & enjoy every bite (₹450)", "🍛") { e ->
                    if (e.money < 450) {
                        e.applyDelta(happinessDelta = 1, logText = "🍜 UPI balance was under ₹450 for midnight Biryani — made home snacks instead!")
                        "UPI balance was under ₹450! Raided the kitchen for biscuits instead."
                    } else {
                        e.applyDelta(cashDelta = -450, happinessDelta = 8, healthDelta = -2, stressDelta = -6,
                            logText = "🍛 Gave in to a glorious midnight Hyderabadi Biryani craving (-₹450).")
                        "Zero regrets! Happiness +8, Stress -6."
                    }
                },
                ScenarioChoice("Close the app, drink warm water & hit tomorrow's workout", "💪") { e ->
                    e.applyDelta(healthDelta = 5, looksDelta = 3, happinessDelta = 2,
                        logText = "💪 Resisted midnight junk food and stayed locked into your fitness goals.")
                    "Discipline pays off! Health +5, Looks +3."
                }
            )
        )
    )

    private fun seniorScenarios(): List<InteractiveScenario> = listOf(
        InteractiveScenario(
            badge = "🪷 GOLDEN YEARS",
            title = "Morning Park Laughter Club",
            prompt = "The neighbourhood senior club invites you to lead morning walks, yoga, and chai talks.",
            choices = listOf(
                ScenarioChoice("Join daily & become club president", "🌅") { e ->
                    e.applyDelta(healthDelta = 10, happinessDelta = 12, stressDelta = -10, karmaDelta = 6,
                        logText = "🌅 Became a beloved leader of the morning park laughter club!")
                    "Vibrant health and great company! Health +10, Happiness +12."
                },
                ScenarioChoice("Write your life memoirs for future generations", "📖") { e ->
                    e.applyDelta(intelDelta = 5, happinessDelta = 9, fameDelta = 3,
                        logText = "📖 Penned your life story and wisdom for your descendants.")
                    "Your family treasures every page! Happiness +9, Fame +3."
                },
                ScenarioChoice("Sponsor scholarships for local students (₹25,000)", "🎓") { e ->
                    if (e.money < 25000) {
                        e.applyDelta(karmaDelta = 5, happinessDelta = 4, logText = "📚 Offered free mentoring to hometown students (short of ₹25,000 for scholarship fund).")
                        "Short of ₹25,000 cash, so you offered free wisdom & mentoring instead! Karma +5."
                    } else {
                        e.applyDelta(cashDelta = -25000, karmaDelta = 18, happinessDelta = 12, fameDelta = 4,
                            logText = "🎓 Sponsored ₹25,000 local student scholarships in your hometown!", celebrate = "Legacy Blessing!")
                        "Countless blessings and respect! Karma +18, Fame +4."
                    }
                }
            )
        )
    )
}
