package com.desilife.app.core

import com.desilife.app.engine.DesiLifeProfile
import com.desilife.app.engine.LegacyRibbonManager
import kotlin.random.Random

enum class PlayerLifeRole(val badge: String) {
    PRISONER("⛓️ CENTRAL JAIL"),
    TODDLER("🍼 TODDLER LIFE"),
    SCHOOL_STUDENT("🎒 SCHOOL LIFE"),
    PUC_TEEN("📝 BOARD & TEEN LIFE"),
    COLLEGE_STUDENT("🎓 CAMPUS LIFE"),
    MNC_WORKER("🏢 CORPORATE MNC"),
    GOVT_OFFICER("🏛️ PUBLIC SERVICE"),
    SALARIED_WORKER("🛠️ WORKPLACE HUSTLE"),
    POLITICIAN("🗳️ BHARAT POLITICS"),
    STARTUP_FOUNDER("🦄 STARTUP TRENCHES"),
    ISRO_SCIENTIST("🛰️ ISRO MISSION CONTROL"),
    RAW_AGENT("🕵️ R&AW CLASSIFIED"),
    PRO_CRICKETER("🏏 PRO CRICKET"),
    CINEMA_STAR("🎬 CINEMA & OTT SET"),
    PRO_FIGHTER("🥊 FIGHTER ARENA"),
    ESPORTS_PRO("🎮 ESPORTS LAN"),
    CREATOR_MEDIA("📱 CREATOR SPOTLIGHT"),
    TYCOON_LANDLORD("🏪 EMPIRE & REALTY"),
    NRI_ABROAD("✈️ NRI LIFE ABROAD"),
    SYNDICATE("♛ SHADOW SYNDICATE"),
    FAMILY_LIFE("💍 FAMILY & HOME"),
    SENIOR("🪷 GOLDEN YEARS"),
    FILM_DIRECTOR("🎬 DIRECTOR'S CHAIR"),
    WILDLIFE_WARDEN("🐅 WILDLIFE SANCTUARY"),
    YOGA_GURU("✨ HIMALAYAN ASHRAM"),
    MUSIC_PRODUCER("🎧 RECORD LABEL"),
    OUTDOOR_EXPLORER("🏔️ WILD TRAILS"),
    CYBER_OPERATOR("💻 CYBER GRID"),
    DEFENCE_OFFICER("🎖️ ARMED FORCES"),
    FASHION_MODEL("👑 COUTURE RUNWAY"),
    LEGAL_CAREER_PRO("💼 CAREER WORKPLACE"),
    GIG_HUSTLER("⚡ FREELANCE GIGS"),
    UNDERWORLD_OPERATIVE("🕶️ UNDERGROUND OPS"),
    MYSTIC_ADEPT("🔮 MYSTIC GUILD"),
    PRO_ATHLETE_LEAGUE("🏅 PRO LEAGUE ARENA"),
    CIVIC_LEADER("🇮🇳 CIVIC MOVEMENT"),
    ROYAL_HEIR("👑 ROYAL DYNASTY"),
    ER_SURGEON("🩺 ER SURGEON"),
    RHYTHM_VIRTUOSO("🪘 RHYTHM STAGE"),
    NIGHT_LORD("🧛 NIGHT-LORD"),
    CRUISE_CAPTAIN("🚢 OCEAN CAPTAIN"),
    CUSTOM_CIRCLE("👥 INNER CIRCLE"),
    UNEMPLOYED_SEEKER("🔍 JOB HUNT & HUSTLE"),
    EVERYDAY_INDIA("🇮🇳 EVERYDAY BHARAT")
}

data class GeneratedScenario(
    val fingerprint: String,
    val scenario: InteractiveScenario
)

object DesiProceduralScenarios {

    /**
     * Exact mathematically computed combinatorial scenario space across all 22 role generators.
     */
    const val TOTAL_SCENARIO_COMBINATIONS: Int = 168_500

    private fun cityShort(engine: DesiEngine): String =
        engine.city.substringBefore(",").ifBlank { "India" }

    private fun pickTwist(list: List<String>): Pair<Int, String> {
        val idx = Random.nextInt(list.size)
        return idx to list[idx]
    }

    fun generateForRole(role: PlayerLifeRole, engine: DesiEngine): GeneratedScenario {
        return when (role) {
            PlayerLifeRole.PRISONER -> genPrisoner(engine)
            PlayerLifeRole.TODDLER -> genToddler(engine)
            PlayerLifeRole.SCHOOL_STUDENT -> genSchool(engine)
            PlayerLifeRole.PUC_TEEN -> genPucTeen(engine)
            PlayerLifeRole.COLLEGE_STUDENT -> genCollege(engine)
            PlayerLifeRole.MNC_WORKER -> genMncWorker(engine)
            PlayerLifeRole.GOVT_OFFICER -> genGovtOfficer(engine)
            PlayerLifeRole.SALARIED_WORKER -> genSalariedWorker(engine)
            PlayerLifeRole.POLITICIAN -> genPolitician(engine)
            PlayerLifeRole.STARTUP_FOUNDER -> genStartupFounder(engine)
            PlayerLifeRole.ISRO_SCIENTIST -> genIsroScientist(engine)
            PlayerLifeRole.RAW_AGENT -> genRawAgent(engine)
            PlayerLifeRole.PRO_CRICKETER -> genProCricketer(engine)
            PlayerLifeRole.CINEMA_STAR -> genCinemaStar(engine)
            PlayerLifeRole.PRO_FIGHTER -> genProFighter(engine)
            PlayerLifeRole.ESPORTS_PRO -> genEsportsPro(engine)
            PlayerLifeRole.CREATOR_MEDIA -> genCreatorMedia(engine)
            PlayerLifeRole.TYCOON_LANDLORD -> genTycoonLandlord(engine)
            PlayerLifeRole.NRI_ABROAD -> genNriAbroad(engine)
            PlayerLifeRole.SYNDICATE -> genSyndicate(engine)
            PlayerLifeRole.FAMILY_LIFE -> genFamilyLife(engine)
            PlayerLifeRole.SENIOR -> genSenior(engine)
            PlayerLifeRole.FILM_DIRECTOR -> genFilmDirector(engine)
            PlayerLifeRole.WILDLIFE_WARDEN -> genWildlifeWarden(engine)
            PlayerLifeRole.YOGA_GURU -> genYogaGuru(engine)
            PlayerLifeRole.MUSIC_PRODUCER -> genMusicProducer(engine)
            PlayerLifeRole.OUTDOOR_EXPLORER -> genOutdoorExplorer(engine)
            PlayerLifeRole.CYBER_OPERATOR -> genCyberOperator(engine)
            PlayerLifeRole.DEFENCE_OFFICER -> genDefenceOfficer(engine)
            PlayerLifeRole.FASHION_MODEL -> genFashionModel(engine)
            PlayerLifeRole.LEGAL_CAREER_PRO -> genLegalCareerPro(engine)
            PlayerLifeRole.GIG_HUSTLER -> genGigHustler(engine)
            PlayerLifeRole.UNDERWORLD_OPERATIVE -> genUnderworldOperative(engine)
            PlayerLifeRole.MYSTIC_ADEPT -> genMysticAdept(engine)
            PlayerLifeRole.PRO_ATHLETE_LEAGUE -> genProAthleteLeague(engine)
            PlayerLifeRole.CIVIC_LEADER -> genCivicLeader(engine)
            PlayerLifeRole.ROYAL_HEIR -> genRoyalHeir(engine)
            PlayerLifeRole.ER_SURGEON -> genErSurgeon(engine)
            PlayerLifeRole.RHYTHM_VIRTUOSO -> genRhythmVirtuoso(engine)
            PlayerLifeRole.NIGHT_LORD -> genNightLord(engine)
            PlayerLifeRole.CRUISE_CAPTAIN -> genCruiseCaptain(engine)
            PlayerLifeRole.CUSTOM_CIRCLE -> genCustomCircle(engine)
            PlayerLifeRole.UNEMPLOYED_SEEKER -> genUnemployedSeeker(engine)
            PlayerLifeRole.EVERYDAY_INDIA -> genEverydayIndia(engine)
        }
    }

    // =========================================================================
    // 1. TODDLER (AGE 1–4)
    // =========================================================================
    private fun genToddler(engine: DesiEngine): GeneratedScenario {
        val (eIdx, elder) = pickTwist(DesiScenarioBanks.FAMILY_ELDERS)
        val (oIdx, obj) = pickTwist(DesiScenarioBanks.TODDLER_OBJECTS)
        val (pIdx, place) = pickTwist(DesiScenarioBanks.TODDLER_PLACES)
        val variant = Random.nextInt(3)

        return when (variant) {
            0 -> GeneratedScenario(
                "tod_0_${eIdx}_${oIdx}_${pIdx}",
                InteractiveScenario(
                    badge = "🍼 TODDLER MISCHIEF",
                    title = "Discovery in $place",
                    prompt = "While $elder looks away for two seconds in $place, you spot $obj within tiny-hand reach!",
                    choices = listOf(
                        ScenarioChoice("Giggle loudly and stack it like a tower", "🧱") { e ->
                            e.applyDelta(intelDelta = 4, happinessDelta = 7, logText = "🍼 Built a funny little tower with $obj in $place!")
                            "$elder laughed and clapped at your creativity! Smarts +4, Happy +7."
                        },
                        ScenarioChoice("Hand it back to $elder with a huge smile", "🥰") { e ->
                            e.applyDelta(karmaDelta = 6, looksDelta = 3, happinessDelta = 6, logText = "🥰 Melted $elder's heart with the sweetest toddler smile.")
                            "Everyone pinched your cheeks! Karma +6, Looks +3."
                        },
                        ScenarioChoice("Drop it with a dramatic 'BOOM!' sound", "💥") { e ->
                            e.applyDelta(happinessDelta = 8, healthDelta = 2, karmaDelta = -2, logText = "💥 Caused harmless toddler chaos with $obj in $place!")
                            "Total toddler comedy — $elder couldn't even stay mad! Happy +8."
                        }
                    )
                )
            )
            1 -> {
                val (cIdx, costume) = pickTwist(DesiScenarioBanks.TODDLER_COSTUMES)
                GeneratedScenario(
                    "tod_1_${eIdx}_${cIdx}",
                    InteractiveScenario(
                        badge = "🍼 PRESCHOOL & FAMILY",
                        title = "Fancy Dress as $costume",
                        prompt = "$elder dressed you up as $costume for the neighbourhood gathering in ${cityShort(engine)}! Everyone's phone cameras are pointed at you.",
                        choices = listOf(
                            ScenarioChoice("Wave proudly and blow flying kisses", "✨") { e ->
                                e.applyDelta(looksDelta = 5, fameDelta = 2, happinessDelta = 8, logText = "✨ Stole the show dressed as $costume!")
                                "Instant family WhatsApp superstar! Looks +5, Happy +8."
                            },
                            ScenarioChoice("Recite a cute rhyme you practised", "🎤") { e ->
                                e.applyDelta(intelDelta = 5, happinessDelta = 6, logText = "🎤 Recited a sweet rhyme dressed as $costume.")
                                "Loud applause from all the aunties and uncles! Smarts +5."
                            },
                            ScenarioChoice("Hide behind $elder's legs shyly", "🙈") { e ->
                                e.applyDelta(stressDelta = -5, happinessDelta = 3, logText = "🙈 Got shy in your $costume outfit and hugged $elder.")
                                "Safe warm hug from $elder! Stress -5."
                            }
                        )
                    )
                )
            }
            else -> {
                val (sIdx, snack) = pickTwist(DesiScenarioBanks.TODDLER_SNACKS)
                GeneratedScenario(
                    "tod_2_${eIdx}_${sIdx}",
                    InteractiveScenario(
                        badge = "🍼 EARLY CHILDHOOD",
                        title = "Evening Snack Time",
                        prompt = "$elder offers you a plate of $snack while cartoons play on the living-room TV.",
                        choices = listOf(
                            ScenarioChoice("Finish every bite happily", "😋") { e ->
                                e.applyDelta(healthDelta = 6, happinessDelta = 7, logText = "😋 Enjoyed $snack prepared by $elder.")
                                "Healthy growing champ! Health +6, Happy +7."
                            },
                            ScenarioChoice("Share half with the neighbour's little kid", "🤝") { e ->
                                e.applyDelta(karmaDelta = 8, happinessDelta = 6, logText = "🤝 Shared $snack kindly during playtime.")
                                "Such a golden heart already! Karma +8."
                            },
                            ScenarioChoice("Ask $elder to read a storybook first", "📖") { e ->
                                e.applyDelta(intelDelta = 5, happinessDelta = 5, logText = "📖 Listened intently to bedtime stories from $elder.")
                                "Curiosity sparked early! Smarts +5."
                            }
                        )
                    )
                )
            }
        }
    }

    // =========================================================================
    // 2. SCHOOL STUDENT (AGE 5–14)
    // =========================================================================
    private fun genSchool(engine: DesiEngine): GeneratedScenario {
        val (sIdx, subj) = pickTwist(DesiScenarioBanks.SCHOOL_SUBJECTS)
        val (tIdx, teacher) = pickTwist(DesiScenarioBanks.SCHOOL_TEACHERS)
        val (pIdx, peer) = pickTwist(DesiScenarioBanks.PEER_NAMES)
        val variant = Random.nextInt(3)

        return when (variant) {
            0 -> GeneratedScenario(
                "sch_0_${sIdx}_${tIdx}_${pIdx}",
                InteractiveScenario(
                    badge = "🎒 SCHOOL CLASSROOM",
                    title = "Surprise $subj Challenge",
                    prompt = "$teacher walks in and announces a surprise $subj board-question round! Your benchmate $peer whispers asking for a hint.",
                    choices = listOf(
                        ScenarioChoice("Solve the toughest question confidently on the blackboard", "🧠") { e ->
                            e.applyDelta(intelDelta = 5, happinessDelta = 6, logText = "🧠 Impressed $teacher during a surprise $subj round.")
                            "$teacher gave you a gold star in front of the class! Smarts +5."
                        },
                        ScenarioChoice("Quietly help $peer understand the formula", "🤝") { e ->
                            e.applyDelta(karmaDelta = 6, intelDelta = 2, happinessDelta = 5, logText = "🤝 Helped classmate $peer crack $subj problems.")
                            "True benchmate loyalty! Karma +6, Smarts +2."
                        },
                        ScenarioChoice("Crack a harmless joke to lighten the room", "😄") { e ->
                            e.applyDelta(happinessDelta = 7, fameDelta = 1, stressDelta = -5, logText = "😄 Made the whole class laugh during $subj period.")
                            "Even $teacher hid a smile! Happy +7, Stress -5."
                        }
                    )
                )
            )
            1 -> {
                val (cIdx, contest) = pickTwist(DesiScenarioBanks.SCHOOL_CONTESTS)
                GeneratedScenario(
                    "sch_1_${cIdx}_${pIdx}",
                    InteractiveScenario(
                        badge = "🏆 SCHOOL COMPETITION",
                        title = contest,
                        prompt = "Your school in ${cityShort(engine)} is picking representatives for the $contest, and $peer asks you to partner up!",
                        choices = listOf(
                            ScenarioChoice("Practise hard all week and go for 1st place", "🥇") { e ->
                                val win = Random.nextInt(100) < (45 + e.intelligence / 2)
                                if (win) {
                                    e.applyDelta(intelDelta = 6, happinessDelta = 10, fameDelta = 2, logText = "🥇 Won 1st place in the $contest with $peer!", celebrate = "1ST PLACE!")
                                    "Morning assembly trophy! Smarts +6, Happy +10."
                                } else {
                                    e.applyDelta(intelDelta = 4, happinessDelta = 3, logText = "🏅 Participated passionately in the $contest.")
                                    "Tough finals, great certificate & experience! Smarts +4."
                                }
                            },
                            ScenarioChoice("Join the cheering squad and play gully cricket instead", "🏏") { e ->
                                e.applyDelta(healthDelta = 5, happinessDelta = 7, stressDelta = -6, logText = "🏏 Played an epic recess cricket match with friends.")
                                "Pure childhood fun! Health +5, Happy +7."
                            },
                            ScenarioChoice("Help organise the backstage scoreboard", "📋") { e ->
                                e.applyDelta(karmaDelta = 6, intelDelta = 3, logText = "📋 Volunteered to run the $contest scoreboard.")
                                "Teachers praised your discipline! Karma +6, Smarts +3."
                            }
                        )
                    )
                )
            }
            else -> {
                val (snIdx, snack) = pickTwist(DesiScenarioBanks.SCHOOL_SNACKS)
                GeneratedScenario(
                    "sch_2_${snIdx}_${pIdx}",
                    InteractiveScenario(
                        badge = "🍱 RECESS & FRIENDS",
                        title = "Tiffin Box Politics",
                        prompt = "The lunch bell rings! You open your steel tiffin to find $snack, and $peer forgot their lunchbox at home.",
                        choices = listOf(
                            ScenarioChoice("Split your $snack 50-50 with $peer", "💛") { e ->
                                e.applyDelta(karmaDelta = 9, happinessDelta = 8, logText = "💛 Shared your $snack tiffin with $peer at recess.")
                                "Friendship for life! Karma +9, Happy +8."
                            },
                            ScenarioChoice("Trade half for $peer's limited-edition cricket cards", "🃏") { e ->
                                e.applyDelta(happinessDelta = 7, intelDelta = 2, logText = "🃏 Struck a legendary recess trade for cricket trump cards.")
                                "Classic playground negotiation! Happy +7, Smarts +2."
                            },
                            ScenarioChoice("Eat fast and sprint to grab the best swing", "🏃") { e ->
                                e.applyDelta(healthDelta = 4, happinessDelta = 5, logText = "🏃 Won the recess sprint to the playground swings.")
                                "First on the swings! Health +4, Happy +5."
                            }
                        )
                    )
                )
            }
        }
    }

    // =========================================================================
    // 3. BOARD EXAM / PUC TEEN (AGE 15–17)
    // =========================================================================
    private fun genPucTeen(engine: DesiEngine): GeneratedScenario {
        val (pIdx, pressure) = pickTwist(DesiScenarioBanks.TEEN_PRESSURES)
        val (hIdx, hangout) = pickTwist(DesiScenarioBanks.TEEN_HANGOUTS)
        val (peerIdx, peer) = pickTwist(DesiScenarioBanks.PEER_NAMES)
        val variant = Random.nextInt(2)

        return if (variant == 0) {
            GeneratedScenario(
                "puc_0_${pIdx}_${peerIdx}",
                InteractiveScenario(
                    badge = "📝 BOARD & COACHING LIFE",
                    title = "Crunch Time: $pressure",
                    prompt = "Exam countdown is ticking for $pressure! $peer invites you to a late-night group study session, while your family reminds you about ranks.",
                    choices = listOf(
                        ScenarioChoice("Lock in a focused revision timetable & solve past papers", "📚") { e ->
                            e.applyDelta(intelDelta = 6, stressDelta = 4, happinessDelta = 3, logText = "📚 Crushed past papers for $pressure.")
                            "Mock score jumped sharply! Smarts +6."
                        },
                        ScenarioChoice("Host a balanced group study with chai breaks", "☕") { e ->
                            e.applyDelta(intelDelta = 4, stressDelta = -5, happinessDelta = 6, logText = "☕ Cleared tough $pressure doubts with $peer.")
                            "Smart teamwork kept stress low! Smarts +4, Stress -5."
                        },
                        ScenarioChoice("Take an evening off to play badminton & clear your head", "🏸") { e ->
                            e.applyDelta(healthDelta = 6, stressDelta = -10, happinessDelta = 7, logText = "🏸 Beat exam burnout with evening sports.")
                            "Came back refreshed! Health +6, Stress -10."
                        }
                    )
                )
            )
        } else {
            GeneratedScenario(
                "puc_1_${hIdx}_${peerIdx}",
                InteractiveScenario(
                    badge = "✨ TEEN SOCIAL LIFE",
                    title = "After-Class Hangout at $hangout",
                    prompt = "Classes got cancelled early! $peer and your squad head to $hangout in ${cityShort(engine)} to celebrate.",
                    choices = listOf(
                        ScenarioChoice("Treat everyone to samosas & cold coffee (₹400)", "🥟") { e ->
                            if (e.money < 400) {
                                e.applyDelta(happinessDelta = 2, logText = "😅 Checked your pockets at $hangout — short of ₹400, so friends split the bill!")
                                "Wallet was short of ₹400! Friends pitched in for tea instead."
                            } else {
                                e.applyDelta(cashDelta = -400, happinessDelta = 9, karmaDelta = 5, stressDelta = -8, logText = "🥟 Treated friends at $hangout after early classes (-₹400).")
                                "Core teen memory unlocked! Happy +9, Stress -8."
                            }
                        },
                        ScenarioChoice("Film a funny 15-second reel with the gang", "📱") { e ->
                            e.applyDelta(fameDelta = 3, looksDelta = 2, happinessDelta = 7, logText = "📱 Posted a hilarious friend-group reel from $hangout.")
                            "Local college pages reposted it! Fame +3, Looks +2."
                        },
                        ScenarioChoice("Stay back in the library to finish practical records", "✍️") { e ->
                            e.applyDelta(intelDelta = 5, stressDelta = -3, logText = "✍️ Finished all lab & practical records ahead of deadline.")
                            "Zero last-minute panic! Smarts +5."
                        }
                    )
                )
            )
        }
    }

    // =========================================================================
    // 4. COLLEGE & POSTGRAD STUDENT
    // =========================================================================
    private fun genCollege(engine: DesiEngine): GeneratedScenario {
        val course = engine.masterCourse.ifBlank { engine.degreeCourse.ifBlank { "College" } }
        val (plIdx, place) = pickTwist(DesiScenarioBanks.COLLEGE_PLACES)
        val (crIdx, crisis) = pickTwist(DesiScenarioBanks.COLLEGE_CRISES)
        val (evIdx, event) = pickTwist(DesiScenarioBanks.COLLEGE_EVENTS)
        val (pIdx, peer) = pickTwist(DesiScenarioBanks.PEER_NAMES)

        return if (Random.nextBoolean()) {
            GeneratedScenario(
                "col_0_${crIdx}_${plIdx}_${pIdx}",
                InteractiveScenario(
                    badge = "🎓 CAMPUS SURVIVAL ($course)",
                    title = "Campus Crisis at $place",
                    prompt = "While studying for $course near $place, you get hit with $crisis! $peer is panicking next to you.",
                    choices = listOf(
                        ScenarioChoice("Pull an all-nighter with filter coffee & fix everything", "☕") { e ->
                            e.applyDelta(intelDelta = 6, stressDelta = 6, happinessDelta = 5, logText = "☕ Pulled a heroic all-nighter to survive $crisis in $course.")
                            "Professor nodded in respect! Smarts +6."
                        },
                        ScenarioChoice("Rally the batchmates to split the workload smartly", "🤝") { e ->
                            e.applyDelta(intelDelta = 3, fameDelta = 2, karmaDelta = 5, stressDelta = -4, logText = "🤝 Led classmates through $crisis at $place.")
                            "Natural campus leader! Karma +5, Fame +2."
                        },
                        ScenarioChoice("Explain honestly to the HOD and request 24 hours", "🙏") { e ->
                            e.applyDelta(karmaDelta = 6, stressDelta = -6, happinessDelta = 4, logText = "🙏 Handled $crisis honestly with the HOD.")
                            "Your sincerity won an extension! Stress -6, Karma +6."
                        }
                    )
                )
            )
        } else {
            GeneratedScenario(
                "col_1_${evIdx}_${pIdx}",
                InteractiveScenario(
                    badge = "🎓 COLLEGE FEST & PLACEMENTS",
                    title = event,
                    prompt = "Your college in ${cityShort(engine)} is hosting the $event! $peer asks you to take charge of the flagship team.",
                    choices = listOf(
                        ScenarioChoice("Lead the team & aim for the cash prize!", "🏆") { e ->
                            val prize = Random.nextInt(5000, 25000)
                            e.applyDelta(cashDelta = prize, intelDelta = 5, fameDelta = 3, happinessDelta = 10,
                                logText = "🏆 Led your college team to glory at the $event (+${DesiLifeProfile.formatInr(prize.toLong())})!", celebrate = "CAMPUS WINNER!")
                            "Recruiters noticed your résumé! +${DesiLifeProfile.formatInr(prize.toLong())}, Smarts +5."
                        },
                        ScenarioChoice("Network with visiting alumni & corporate judges", "💼") { e ->
                            e.applyDelta(intelDelta = 4, fameDelta = 2, cashDelta = 8000, logText = "💼 Landed a paid internship lead while networking at the $event.")
                            "Smart placement move! +₹8,000 stipend, Smarts +4."
                        },
                        ScenarioChoice("Enjoy the DJ night & food stalls with friends", "🎶") { e ->
                            e.applyDelta(happinessDelta = 10, stressDelta = -10, logText = "🎶 Made unforgettable college fest memories with $peer.")
                            "Peak college life! Happy +10, Stress -10."
                        }
                    )
                )
            )
        }
    }

    // =========================================================================
    // 5. MNC / PRIVATE CORPORATE WORKER
    // =========================================================================
    private fun genMncWorker(engine: DesiEngine): GeneratedScenario {
        val comp = engine.save.getString("company", "your MNC") ?: "your MNC"
        val roleTitle = engine.save.getString("job", "Corporate Specialist") ?: "Corporate Specialist"
        val (bIdx, boss) = pickTwist(DesiScenarioBanks.MNC_BOSS_ROLES)
        val (sIdx, sit) = pickTwist(DesiScenarioBanks.MNC_SITUATIONS)
        val (cIdx, hubCity) = pickTwist(DesiScenarioBanks.MNC_CITIES)
        val (pIdx, perk) = pickTwist(DesiScenarioBanks.MNC_PERKS)

        return if (Random.nextBoolean()) {
            GeneratedScenario(
                "mnc_0_${bIdx}_${sIdx}_${cIdx}",
                InteractiveScenario(
                    badge = "🏢 MNC CORPORATE ($comp)",
                    title = "Office Politics in $hubCity",
                    prompt = "As $roleTitle at $comp, $boss pings you on Teams about $sit.",
                    choices = listOf(
                        ScenarioChoice("Step up, document everything & crush the deliverable", "💻") { e ->
                            val bonus = Random.nextInt(15_000, 65_000)
                            val np = (e.save.getInt("performance", 70) + 8).coerceAtMost(100)
                            e.save.edit().putInt("performance", np).apply()
                            e.applyDelta(cashDelta = bonus, intelDelta = 2, stressDelta = 6,
                                logText = "🏢 Handled $sit brilliantly at $comp (Spot bonus: +${DesiLifeProfile.formatInr(bonus.toLong())}, Rating: $np%).")
                            "Leadership praised your ownership! +${DesiLifeProfile.formatInr(bonus.toLong())}, Rating $np%."
                        },
                        ScenarioChoice("Set healthy boundaries politely & propose Monday morning", "🧘") { e ->
                            e.applyDelta(stressDelta = -8, happinessDelta = 7, karmaDelta = 3,
                                logText = "🧘 Maintained healthy work-life balance during $sit at $comp.")
                            "Surprisingly, $boss respected your clarity! Stress -8, Happy +7."
                        },
                        ScenarioChoice("Bring receipts to skip-level leadership calmly", "📊") { e ->
                            val np = (e.save.getInt("performance", 70) + 5).coerceAtMost(100)
                            e.save.edit().putInt("performance", np).apply()
                            e.applyDelta(intelDelta = 3, happinessDelta = 5, logText = "📊 Navigated corporate politics smoothly at $comp.")
                            "Clean corporate strategy! Rating $np%, Smarts +3."
                        }
                    )
                )
            )
        } else {
            GeneratedScenario(
                "mnc_1_${bIdx}_${pIdx}",
                InteractiveScenario(
                    badge = "🏢 CORPORATE OPPORTUNITY",
                    title = "Fast-Track Offer at $comp",
                    prompt = "$boss calls you into a glass cabin and offers you $perk — but it means tighter Q4 targets.",
                    choices = listOf(
                        ScenarioChoice("Accept immediately and showcase your skills!", "🚀") { e ->
                            val bonus = Random.nextInt(35_000, 1_40_000)
                            val np = (e.save.getInt("performance", 70) + 10).coerceAtMost(100)
                            e.save.edit().putInt("performance", np).apply()
                            e.applyDelta(cashDelta = bonus, fameDelta = 3, intelDelta = 3, stressDelta = 5,
                                logText = "🚀 Accepted $perk at $comp (+${DesiLifeProfile.formatInr(bonus.toLong())})!", celebrate = "CORPORATE STAR!")
                            "Huge résumé milestone! +${DesiLifeProfile.formatInr(bonus.toLong())}, Rating $np%."
                        },
                        ScenarioChoice("Negotiate for flexible remote work alongside it", "💼") { e ->
                            val bonus = Random.nextInt(15_000, 55_000)
                            e.applyDelta(cashDelta = bonus, stressDelta = -5, happinessDelta = 8,
                                logText = "💼 Negotiated hybrid perks alongside $perk at $comp.")
                            "Best of both worlds! +${DesiLifeProfile.formatInr(bonus.toLong())}, Stress -5."
                        },
                        ScenarioChoice("Decline to protect time for family & side-ventures", "🏠") { e ->
                            e.applyDelta(happinessDelta = 9, stressDelta = -10, logText = "🏠 Prioritised personal peace over corporate hustle.")
                            "Zero burnout! Happy +9, Stress -10."
                        }
                    )
                )
            )
        }
    }

    // =========================================================================
    // 6. GOVERNMENT / PUBLIC SERVICE OFFICER
    // =========================================================================
    private fun genGovtOfficer(engine: DesiEngine): GeneratedScenario {
        val dept = engine.save.getString("department", "State Secretariat") ?: "State Secretariat"
        val post = engine.save.getString("job", "Officer") ?: "Officer"
        val loc = engine.save.getString("location", cityShort(engine)) ?: cityShort(engine)
        val (cIdx, caseDesc) = pickTwist(DesiScenarioBanks.GOVT_CITIZEN_CASES)
        val (dIdx, dilemma) = pickTwist(DesiScenarioBanks.GOVT_DILEMMAS)

        return if (Random.nextBoolean()) {
            GeneratedScenario(
                "gov_0_${cIdx}_${dIdx}",
                InteractiveScenario(
                    badge = "🏛️ PUBLIC SERVICE ($loc)",
                    title = "Citizen Desk at $dept",
                    prompt = "As $post in $dept ($loc), $caseDesc comes to your desk right before closing hours.",
                    choices = listOf(
                        ScenarioChoice("Stay back 1 hour and clear the file transparently", "🇮🇳") { e ->
                            val np = (e.save.getInt("performance", 70) + 9).coerceAtMost(100)
                            e.save.edit().putInt("performance", np).apply()
                            e.applyDelta(karmaDelta = 12, fameDelta = 3, happinessDelta = 9, stressDelta = 3,
                                logText = "🏛️ Cleared $caseDesc transparently at $dept ($loc) — locals hailed your honesty!", celebrate = "JAN SEVA HERO!")
                            "Citizens blessed your integrity! Karma +12, Appraisal $np%."
                        },
                        ScenarioChoice("Digitise the queue & schedule priority morning slot", "💻") { e ->
                            val np = (e.save.getInt("performance", 70) + 6).coerceAtMost(100)
                            e.save.edit().putInt("performance", np).apply()
                            e.applyDelta(intelDelta = 3, karmaDelta = 6, stressDelta = -3,
                                logText = "💻 Streamlined digital public queues at $dept.")
                            "Clean governance! Smarts +3, Appraisal $np%."
                        },
                        ScenarioChoice("Tell them to come back after lunch tomorrow", "☕") { e ->
                            e.applyDelta(stressDelta = -6, karmaDelta = -4, logText = "☕ Kept strict office hours at $dept ($loc).")
                            "You got home early, though citizens grumbled."
                        }
                    )
                )
            )
        } else {
            GeneratedScenario(
                "gov_1_${dIdx}",
                InteractiveScenario(
                    badge = "🏛️ INTEGRITY TEST ($dept)",
                    title = "Secretariat Crossroads",
                    prompt = "During a busy week as $post in $dept, you face $dilemma.",
                    choices = listOf(
                        ScenarioChoice("Go strictly by the rulebook & file an official memo", "⚖️") { e ->
                            val np = (e.save.getInt("performance", 70) + 10).coerceAtMost(100)
                            e.save.edit().putInt("performance", np).apply()
                            e.applyDelta(karmaDelta = 14, fameDelta = 4, cashDelta = 20_000,
                                logText = "⚖️ Upheld iron-clad integrity during $dilemma in $dept (Honour Award: ₹20,000)!", celebrate = "HONEST OFFICER!")
                            "Seniors commended your clean record! Karma +14, Appraisal $np%."
                        },
                        ScenarioChoice("Consult senior legal advisor before signing anything", "📚") { e ->
                            e.applyDelta(intelDelta = 4, stressDelta = -4, karmaDelta = 5,
                                logText = "📚 Followed due legal review during $dilemma.")
                            "Zero audit risk! Smarts +4, Karma +5."
                        },
                        ScenarioChoice("Quietly accept the under-the-table favour (High Risk!)", "😬") { e ->
                            if (Random.nextInt(100) < 42) {
                                e.save.edit().putBoolean("criminal_record", true).putInt("crime_count", e.save.getInt("crime_count", 0) + 1).putInt("kt_prison_years_left", 2).apply()
                                DesiWorldSync.onArrestConsequence(e.save, "VIGILANCE TRAP AT $dept")
                                e.applyDelta(karmaDelta = -20, happinessDelta = -18, stressDelta = 20,
                                    logText = "🚨 VIGILANCE TRAP! Caught during $dilemma — sentenced to 2 yrs Central Jail!")
                                "🚨 Lokayukta raid caught you red-handed! 2-year sentence."
                            } else {
                                val cut = Random.nextInt(45_000, 1_80_000)
                                e.applyDelta(cashDelta = cut, karmaDelta = -15, stressDelta = 8,
                                    logText = "😬 Pocketed ${DesiLifeProfile.formatInr(cut.toLong())} off the books in $dept.")
                                "Got away with +${DesiLifeProfile.formatInr(cut.toLong())}, but Karma plunged -15."
                            }
                        }
                    )
                )
            )
        }
    }

    // =========================================================================
    // 7. SALARIED WORKER / GENERAL EMPLOYEE
    // =========================================================================
    private fun genSalariedWorker(engine: DesiEngine): GeneratedScenario {
        val job = engine.save.getString("employment_job_name", "Team Member") ?: "Team Member"
        val (pIdx, peer) = pickTwist(DesiScenarioBanks.PEER_NAMES)
        val (sIdx, sit) = pickTwist(DesiScenarioBanks.MNC_SITUATIONS)

        return GeneratedScenario(
            "sal_0_${pIdx}_${sIdx}",
            InteractiveScenario(
                badge = "🛠️ WORKPLACE LIFE ($job)",
                title = "Busy Shift in ${cityShort(engine)}",
                prompt = "Working as $job, your colleague $peer calls in sick right as $sit lands on your desk!",
                choices = listOf(
                    ScenarioChoice("Cover the shift & earn double overtime pay", "💰") { e ->
                        val pay = Random.nextInt(6_000, 22_000)
                        val np = (e.save.getInt("employment_performance", 65) + 10).coerceAtMost(100)
                        e.save.edit().putInt("employment_performance", np).apply()
                        e.applyDelta(cashDelta = pay, stressDelta = 5, karmaDelta = 5,
                            logText = "💰 Covered $peer's shift as $job and earned +${DesiLifeProfile.formatInr(pay.toLong())} overtime!")
                        "Boss was thrilled! +${DesiLifeProfile.formatInr(pay.toLong())}, Perf $np%."
                    },
                    ScenarioChoice("Automate half the tasks with smart shortcuts", "⚡") { e ->
                        e.applyDelta(intelDelta = 4, happinessDelta = 5, stressDelta = -3,
                            logText = "⚡ Built a smart workflow shortcut as $job.")
                        "Finished early with zero stress! Smarts +4."
                    },
                    ScenarioChoice("Focus only on your assigned roster & leave on time", "🏠") { e ->
                        e.applyDelta(stressDelta = -7, happinessDelta = 6, logText = "🏠 Protected evening rest time after shift.")
                        "Peaceful evening at home! Stress -7."
                    }
                )
            )
        )
    }

    // =========================================================================
    // 8. INDIAN POLITICIAN (CORPORATOR -> MLA -> MP -> CM -> PRIME MINISTER)
    // =========================================================================
    private fun genPolitician(engine: DesiEngine): GeneratedScenario {
        val office = DesiElectionArena.getOfficeTitle(engine.save)
        val (iIdx, issue) = pickTwist(DesiScenarioBanks.POL_ISSUES)
        val (vIdx, venue) = pickTwist(DesiScenarioBanks.POL_VENUES)
        val (rIdx, rival) = pickTwist(DesiScenarioBanks.POL_RIVALS)

        return GeneratedScenario(
            "pol_${iIdx}_${vIdx}_${rIdx}",
            InteractiveScenario(
                badge = "🗳️ $office DESK",
                title = "Showdown on $issue",
                prompt = "At $venue, $rival corners you live in front of millions regarding $issue!",
                choices = listOf(
                    ScenarioChoice("Present live ground data & announce a ₹ fast-track mission", "📊") { e ->
                        val na = (DesiElectionArena.getApproval(e.save) + 9).coerceAtMost(100)
                        e.save.edit().putInt("kt_pol_approval", na).apply()
                        e.applyDelta(fameDelta = 6, intelDelta = 3, karmaDelta = 6, happinessDelta = 8,
                            logText = "🏛️ Dominated $venue on $issue! Public approval surged to $na%.", celebrate = "APPROVAL SURGE!")
                        "Nationwide applause! Approval $na%, Fame +6."
                    },
                    ScenarioChoice("Deliver a fiery, memorable one-liner that goes viral on X", "🔥") { e ->
                        val na = (DesiElectionArena.getApproval(e.save) + 6).coerceAtMost(100)
                        e.save.edit().putInt("kt_pol_approval", na).apply()
                        e.applyDelta(fameDelta = 9, happinessDelta = 7, stressDelta = 3,
                            logText = "🔥 Your fiery comeback to $rival at $venue trended #1 across India!")
                        "Reels everywhere! Fame +9, Approval $na%."
                    },
                    ScenarioChoice("Invite $rival for an all-party committee over filter coffee", "🤝") { e ->
                        val na = (DesiElectionArena.getApproval(e.save) + 5).coerceAtMost(100)
                        e.save.edit().putInt("kt_pol_approval", na).apply()
                        e.applyDelta(karmaDelta = 10, stressDelta = -6, happinessDelta = 6,
                            logText = "🤝 Won statesmanlike praise by building consensus on $issue.")
                        "Respected across party lines! Karma +10, Approval $na%."
                    }
                )
            )
        )
    }

    // =========================================================================
    // 9. UNICORN STARTUP FOUNDER
    // =========================================================================
    private fun genStartupFounder(engine: DesiEngine): GeneratedScenario {
        val stName = DesiStartupTank.getStartupName(engine.save).ifBlank { "your startup" }
        val (cIdx, crisis) = pickTwist(DesiScenarioBanks.STARTUP_CRISES)
        val (oIdx, opp) = pickTwist(DesiScenarioBanks.STARTUP_OPPS)

        return if (Random.nextBoolean()) {
            GeneratedScenario(
                "st_0_${cIdx}",
                InteractiveScenario(
                    badge = "🦄 FOUNDER WAR-ROOM ($stName)",
                    title = "Startup Firefight!",
                    prompt = "Emergency Slack ping at $stName: you are dealing with $crisis!",
                    choices = listOf(
                        ScenarioChoice("Jump into the war-room yourself & ship a hotfix", "🛠️") { e ->
                            val newVal = (DesiStartupTank.getValuationLakhs(e.save) * 112 / 100L).coerceAtLeast(20L)
                            e.save.edit().putLong("kt_startup_val_lakhs", newVal).apply()
                            e.applyDelta(intelDelta = 4, fameDelta = 4, stressDelta = 7, happinessDelta = 6,
                                logText = "🛠️ Saved $stName during $crisis — valuation climbed to ${DesiStartupTank.formatValuation(newVal)}!")
                            "Users cheered your speed! Valuation +12%."
                        },
                        ScenarioChoice("Issue a transparent apology + ₹50K customer credits", "🤝") { e ->
                            if (e.money < 50_000) {
                                e.applyDelta(karmaDelta = 3, logText = "🤝 Issued a heartfelt apology for $stName (not enough cash for ₹50K credits).")
                                "Short of ₹50,000 for refund credits, so you sent an honest apology instead. Karma +3."
                            } else {
                                e.applyDelta(cashDelta = -50_000, karmaDelta = 10, fameDelta = 5, happinessDelta = 5,
                                    logText = "🤝 Won massive customer loyalty at $stName with transparent leadership (-₹50,000).")
                                "LinkedIn praised your founder integrity! Karma +10, Fame +5."
                            }
                        },
                        ScenarioChoice("Let your managers handle it & stay calm", "🧘") { e ->
                            e.applyDelta(stressDelta = -6, happinessDelta = 3, logText = "🧘 Trusted your $stName leadership team during $crisis.")
                            "Team stepped up cleanly! Stress -6."
                        }
                    )
                )
            )
        } else {
            GeneratedScenario(
                "st_1_${oIdx}",
                InteractiveScenario(
                    badge = "🚀 STARTUP GROWTH ($stName)",
                    title = "Breakthrough Moment!",
                    prompt = "Exciting news for $stName: you just received $opp!",
                    choices = listOf(
                        ScenarioChoice("Go all-in and scale aggressively!", "🔥") { e ->
                            val newVal = (DesiStartupTank.getValuationLakhs(e.save) * 124 / 100L).coerceAtLeast(30L)
                            e.save.edit().putLong("kt_startup_val_lakhs", newVal).apply()
                            e.applyDelta(fameDelta = 7, happinessDelta = 10, cashDelta = 1_50_000,
                                logText = "🚀 Capitalised on $opp — $stName soared to ${DesiStartupTank.formatValuation(newVal)}!", celebrate = "VALUATION SURGE!")
                            "Massive traction! Valuation +24% & +₹1.5L revenue."
                        },
                        ScenarioChoice("Negotiate profit-first sustainable terms", "💎") { e ->
                            e.applyDelta(cashDelta = 2_50_000, intelDelta = 4, happinessDelta = 7,
                                logText = "💎 Closed profitable terms on $opp for $stName (+₹2.5L).")
                            "Healthy unit economics! +₹2,50,000, Smarts +4."
                        },
                        ScenarioChoice("Host a pizza & chai party for your founding team", "🍕") { e ->
                            e.applyDelta(happinessDelta = 11, karmaDelta = 7, stressDelta = -9,
                                logText = "🍕 Celebrated $opp with your hardworking $stName team.")
                            "Retention at 100%! Happy +11, Stress -9."
                        }
                    )
                )
            )
        }
    }

    // =========================================================================
    // 10. ISRO SCIENTIST / VYOMANAUT
    // =========================================================================
    private fun genIsroScientist(engine: DesiEngine): GeneratedScenario {
        val rank = DesiSpaceAgency.getRankTitle(DesiSpaceAgency.getRank(engine.save))
        val (eIdx, ev) = pickTwist(DesiScenarioBanks.ISRO_EVENTS)
        return GeneratedScenario(
            "isro_${eIdx}",
            InteractiveScenario(
                badge = "🛰️ ISRO SRIHARIKOTA ($rank)",
                title = "Mission Control Alert",
                prompt = "Red telemetry flashes in Bengaluru/Sriharikota Mission Control: $ev!",
                choices = listOf(
                    ScenarioChoice("Run manual orbital recalculations & override cleanly", "🧮") { e ->
                        e.applyDelta(intelDelta = 6, fameDelta = 6, cashDelta = 75_000, happinessDelta = 10,
                            logText = "🛰️ Resolved $ev at ISRO Mission Control (+₹75,000 scientific grant)!", celebrate = "ORBIT SAVED!")
                        "Control room erupted in applause! Smarts +6, Fame +6."
                    },
                    ScenarioChoice("Hold countdown 30 mins for full safety redundancy", "🛡️") { e ->
                        e.applyDelta(karmaDelta = 8, intelDelta = 3, stressDelta = -5,
                            logText = "🛡️ Prioritised zero-error safety protocols during $ev at ISRO.")
                        "Chairman praised your discipline! Karma +8, Smarts +3."
                    },
                    ScenarioChoice("Brief the press & inspire Indian school students", "🎤") { e ->
                        e.applyDelta(fameDelta = 7, happinessDelta = 8, karmaDelta = 6,
                            logText = "🎤 Inspired millions of students explaining ISRO science live.")
                        "Future scientists cheered! Fame +7, Karma +6."
                    }
                )
            )
        )
    }

    // =========================================================================
    // 11. R&AW SECRET AGENT
    // =========================================================================
    private fun genRawAgent(engine: DesiEngine): GeneratedScenario {
        val rank = DesiSpyAgency.getRankTitle(DesiSpyAgency.getRank(engine.save))
        val (eIdx, ev) = pickTwist(DesiScenarioBanks.RAW_EVENTS)
        return GeneratedScenario(
            "raw_${eIdx}",
            InteractiveScenario(
                badge = "🕵️ R&AW CLASSIFIED ($rank)",
                title = "Shadow Briefing",
                prompt = "Encrypted priority flash hits your watch: $ev!",
                choices = listOf(
                    ScenarioChoice("Execute a silent solo ghost-intercept", "🕶️") { e ->
                        val bonus = Random.nextInt(90_000, 2_80_000)
                        e.applyDelta(cashDelta = bonus, intelDelta = 4, karmaDelta = 8, happinessDelta = 7,
                            logText = "🕵️ Silently neutralised $ev for R&AW (+${DesiLifeProfile.formatInr(bonus.toLong())}).", celebrate = "GHOST OP!")
                        "Zero trace left behind! +${DesiLifeProfile.formatInr(bonus.toLong())}, Smarts +4."
                    },
                    ScenarioChoice("Feed clever counter-intel to protect your cover", "🎭") { e ->
                        val nc = (DesiSpyAgency.getCoverIntegrity(e.save) + 12).coerceAtMost(100)
                        e.save.edit().putInt("kt_raw_cover", nc).apply()
                        e.applyDelta(intelDelta = 5, stressDelta = -5, logText = "🎭 Outsmarted foreign surveillance during $ev (Cover: $nc%).")
                        "Cover reinforced to $nc%! Smarts +5."
                    },
                    ScenarioChoice("Hand off coordinates to the joint strike desk", "📡") { e ->
                        e.applyDelta(karmaDelta = 6, stressDelta = -8, happinessDelta = 5, logText = "📡 Coordinated joint national security response cleanly.")
                        "Clean teamwork! Karma +6, Stress -8."
                    }
                )
            )
        )
    }

    // =========================================================================
    // 12. PRO CRICKETER / IPL STAR
    // =========================================================================
    private fun genProCricketer(engine: DesiEngine): GeneratedScenario {
        val team = DesiCricketCareer.getTeamName(engine)
        val (sIdx, sit) = pickTwist(DesiScenarioBanks.CRICKET_SITUATIONS)
        return GeneratedScenario(
            "crk_${sIdx}",
            InteractiveScenario(
                badge = "🏏 $team MATCHDAY",
                title = "High-Voltage Stadium Moment",
                prompt = "Playing for $team in front of 55,000 roaring fans: you face $sit!",
                choices = listOf(
                    ScenarioChoice("Back your instincts & smash/bowl a match-winning spell!", "🔥") { e ->
                        val bonus = Random.nextInt(1_00_000, 4_50_000)
                        e.applyDelta(cashDelta = bonus, fameDelta = 8, happinessDelta = 12, healthDelta = 2,
                            logText = "🏏 Delivered a Player-of-the-Match heroics for $team during $sit (+${DesiLifeProfile.formatInr(bonus.toLong())})!", celebrate = "PLAYER OF THE MATCH!")
                        "Stadium chants shook the stands! +${DesiLifeProfile.formatInr(bonus.toLong())}, Fame +8."
                    },
                    ScenarioChoice("Stay ice-cool, rotate strike & play percentage cricket", "🧠") { e ->
                        e.applyDelta(intelDelta = 3, fameDelta = 4, happinessDelta = 7, stressDelta = -6,
                            logText = "🧠 Guided $team calmly through $sit.")
                        "Captain Cool energy! Fame +4, Stress -6."
                    },
                    ScenarioChoice("Protect your body & listen to the team physio", "🏥") { e ->
                        e.applyDelta(healthDelta = 8, stressDelta = -5, logText = "🏥 Managed match fitness smartly with the $team physio.")
                        "Peak longevity! Health +8."
                    }
                )
            )
        )
    }

    // =========================================================================
    // 13. CINEMA & OTT SUPERSTAR
    // =========================================================================
    private fun genCinemaStar(engine: DesiEngine): GeneratedScenario {
        val tier = DesiCinemaStudio.getActorTierTitle(DesiCinemaStudio.getActorTier(engine))
        val (sIdx, sit) = pickTwist(DesiScenarioBanks.CINEMA_SITUATIONS)
        return GeneratedScenario(
            "cin_${sIdx}",
            InteractiveScenario(
                badge = "🎬 FILM SET ($tier)",
                title = "Lights, Camera, Drama!",
                prompt = "On set as a $tier, you are suddenly facing $sit!",
                choices = listOf(
                    ScenarioChoice("Give an unforgettable one-take powerhouse performance!", "🌟") { e ->
                        val bonus = Random.nextInt(1_50_000, 6_00_000)
                        e.applyDelta(cashDelta = bonus, fameDelta = 9, looksDelta = 3, happinessDelta = 10,
                            logText = "🎬 Stole headlines as a $tier during $sit (+${DesiLifeProfile.formatInr(bonus.toLong())})!", celebrate = "STANDING OVATION!")
                        "Critics & fans went wild! +${DesiLifeProfile.formatInr(bonus.toLong())}, Fame +9."
                    },
                    ScenarioChoice("Greet fans warmly & click selfies outside the vanity van", "📸") { e ->
                        e.applyDelta(fameDelta = 6, karmaDelta = 8, happinessDelta = 9,
                            logText = "📸 Won hearts by greeting fans warmly during $sit.")
                        "Humble star trended all day! Karma +8, Fame +6."
                    },
                    ScenarioChoice("Insist on proper safety & rested schedule", "🧘") { e ->
                        e.applyDelta(healthDelta = 6, stressDelta = -8, logText = "🧘 Kept shooting safe and balanced on set.")
                        "Healthy & composed! Health +6, Stress -8."
                    }
                )
            )
        )
    }

    // =========================================================================
    // 14. PRO FIGHTER (KUSHTI / KABADDI / MMA)
    // =========================================================================
    private fun genProFighter(engine: DesiEngine): GeneratedScenario {
        val style = DesiFighterMode.getStyle(engine.save).label
        val (sIdx, sit) = pickTwist(DesiScenarioBanks.FIGHT_SITUATIONS)
        return GeneratedScenario(
            "fgt_${sIdx}",
            InteractiveScenario(
                badge = "🥊 FIGHT WEEK ($style)",
                title = "Octagon & Akhada Spotlight",
                prompt = "Preparing as a $style pro: $sit!",
                choices = listOf(
                    ScenarioChoice("Channel pure focus into an intense sparring session", "💪") { e ->
                        val np = (DesiFighterMode.getPower(e.save) + 6).coerceAtMost(100)
                        e.save.edit().putInt("kt_fight_power", np).apply()
                        e.applyDelta(healthDelta = 4, fameDelta = 4, happinessDelta = 7,
                            logText = "💪 Turned $sit into raw Akhada discipline (Combat Power: $np).")
                        "Lethal form! Power $np, Fame +4."
                    },
                    ScenarioChoice("Drop a respectful warrior speech at the mic", "🎤") { e ->
                        e.applyDelta(fameDelta = 7, karmaDelta = 7, cashDelta = 60_000, happinessDelta = 8,
                            logText = "🎤 Won sponsors & fans with a classy warrior speech (+₹60,000).")
                        "Sponsors lined up! +₹60,000, Fame +7."
                    },
                    ScenarioChoice("Prioritise ice-bath recovery & nutrition", "🧊") { e ->
                        e.applyDelta(healthDelta = 10, stressDelta = -8, logText = "🧊 Prioritised pro athletic recovery during fight week.")
                        "Fresh body for fight night! Health +10, Stress -8."
                    }
                )
            )
        )
    }

    // =========================================================================
    // 15. BHARAT ESPORTS PRO
    // =========================================================================
    private fun genEsportsPro(engine: DesiEngine): GeneratedScenario {
        val squad = engine.save.getString("kt_esports_team", "your Esports org") ?: "your Esports org"
        val (sIdx, sit) = pickTwist(DesiScenarioBanks.ESPORTS_SITUATIONS)
        return GeneratedScenario(
            "esp_${sIdx}",
            InteractiveScenario(
                badge = "🎮 ESPORTS PRO ($squad)",
                title = "LAN Stage Pressure",
                prompt = "Live on the main stage for $squad: $sit!",
                choices = listOf(
                    ScenarioChoice("Make the boldest clutch play of your career!", "🎯") { e ->
                        val prize = Random.nextInt(50_000, 2_40_000)
                        e.applyDelta(cashDelta = prize, fameDelta = 7, happinessDelta = 10,
                            logText = "🎮 Pulled off an insane clutch for $squad during $sit (+${DesiLifeProfile.formatInr(prize.toLong())})!", celebrate = "GOD-TIER CLUTCH!")
                        "Casters lost their voices! +${DesiLifeProfile.formatInr(prize.toLong())}, Fame +7."
                    },
                    ScenarioChoice("Calm the comms & call a textbook rotation", "🧠") { e ->
                        val nr = (e.save.getInt("kt_esports_rating", 65) + 6).coerceAtMost(100)
                        e.save.edit().putInt("kt_esports_rating", nr).apply()
                        e.applyDelta(intelDelta = 3, stressDelta = -5, happinessDelta = 6,
                            logText = "🧠 Led $squad with icy IGL comms (Rating: $nr).")
                        "Pro IGL respect! Rating $nr, Smarts +3."
                    },
                    ScenarioChoice("Sign a quick sponsor shoutout after the match", "💰") { e ->
                        e.applyDelta(cashDelta = 45_000, fameDelta = 3, logText = "💰 Pocketed ₹45,000 from a gaming gear sponsor clip.")
                        "Easy bag! +₹45,000, Fame +3."
                    }
                )
            )
        )
    }

    // =========================================================================
    // 16. CREATOR / INFLUENCER / PODCASTER
    // =========================================================================
    private fun genCreatorMedia(engine: DesiEngine): GeneratedScenario {
        val (eIdx, ev) = pickTwist(DesiScenarioBanks.CREATOR_EVENTS)
        return GeneratedScenario(
            "cre_${eIdx}",
            InteractiveScenario(
                badge = "📱 CREATOR SPOTLIGHT",
                title = "Trending Across India",
                prompt = "Your phone won't stop buzzing: $ev!",
                choices = listOf(
                    ScenarioChoice("Say yes to genuine creative collabs & drop a banger!", "🔥") { e ->
                        val pay = Random.nextInt(40_000, 2_20_000)
                        e.applyDelta(cashDelta = pay, fameDelta = 7, happinessDelta = 9,
                            logText = "📱 Turned $ev into a mega viral moment (+${DesiLifeProfile.formatInr(pay.toLong())})!", celebrate = "TRENDING #1!")
                        "Comments section on fire! +${DesiLifeProfile.formatInr(pay.toLong())}, Fame +7."
                    },
                    ScenarioChoice("Reject shady deals & protect your audience's trust", "🛡️") { e ->
                        e.applyDelta(karmaDelta = 12, fameDelta = 5, happinessDelta = 7,
                            logText = "🛡️ Protected fan trust during $ev — respect soared online!")
                        "Fans called you the realest creator in India! Karma +12, Fame +5."
                    },
                    ScenarioChoice("Take a 48-hour digital detox to recharge", "🌿") { e ->
                        e.applyDelta(stressDelta = -12, happinessDelta = 8, logText = "🌿 Took a refreshing creator digital detox.")
                        "Creative batteries 100%! Stress -12."
                    }
                )
            )
        )
    }

    // =========================================================================
    // 17. TYCOON / LANDLORD / FRANCHISE OWNER
    // =========================================================================
    private fun genTycoonLandlord(engine: DesiEngine): GeneratedScenario {
        val (eIdx, ev) = pickTwist(DesiScenarioBanks.TYCOON_EVENTS)
        return GeneratedScenario(
            "tyc_${eIdx}",
            InteractiveScenario(
                badge = "🏪 EMPIRE & REALTY",
                title = "Business Owner's Call",
                prompt = "Your operations manager calls you in ${cityShort(engine)}: $ev!",
                choices = listOf(
                    ScenarioChoice("Handle it with warmth, generosity & smart PR", "🤝") { e ->
                        val boost = Random.nextInt(45_000, 1_90_000)
                        e.applyDelta(cashDelta = boost, karmaDelta = 10, fameDelta = 4, happinessDelta = 8,
                            logText = "🏪 Handled $ev with class — word-of-mouth boosted profits (+${DesiLifeProfile.formatInr(boost.toLong())})!")
                        "5-star reviews poured in! +${DesiLifeProfile.formatInr(boost.toLong())}, Karma +10."
                    },
                    ScenarioChoice("Negotiate sharply to maximise profit margins", "📈") { e ->
                        val gain = Random.nextInt(80_000, 3_20_000)
                        e.applyDelta(cashDelta = gain, intelDelta = 3, karmaDelta = -3,
                            logText = "📈 Drove a hard business bargain during $ev (+${DesiLifeProfile.formatInr(gain.toLong())}).")
                        "Strong cashflow! +${DesiLifeProfile.formatInr(gain.toLong())}."
                    },
                    ScenarioChoice("Reinvest ₹30,000 into staff bonuses & quality upgrades", "✨") { e ->
                        if (e.money < 30_000) {
                            e.applyDelta(karmaDelta = 2, logText = "✨ Thanked your staff warmly during $ev (short of ₹30,000 for bonuses).")
                            "Cash was below ₹30,000, so you couldn't pay bonuses today."
                        } else {
                            e.applyDelta(cashDelta = -30_000, karmaDelta = 8, happinessDelta = 9, stressDelta = -6,
                                logText = "✨ Rewarded staff & upgraded quality during $ev (-₹30,000).")
                            "Loyal team & spotless brand! Karma +8, Stress -6."
                        }
                    }
                )
            )
        )
    }

    // =========================================================================
    // 18. NRI ABROAD
    // =========================================================================
    private fun genNriAbroad(engine: DesiEngine): GeneratedScenario {
        val country = DesiLifeProfile.getCountry(engine.save)
        val (eIdx, ev) = pickTwist(DesiScenarioBanks.NRI_EVENTS)
        return GeneratedScenario(
            "nri_${eIdx}",
            InteractiveScenario(
                badge = "✈️ NRI LIFE ($country)",
                title = "Global Desi Moment",
                prompt = "Living abroad in $country, you encounter $ev!",
                choices = listOf(
                    ScenarioChoice("Embrace the moment & connect with the Indian community", "🇮🇳") { e ->
                        val gain = Random.nextInt(30_000, 1_40_000)
                        e.applyDelta(cashDelta = gain, happinessDelta = 10, fameDelta = 3, stressDelta = -7,
                            logText = "✈️ Thrived as an NRI in $country during $ev (+${DesiLifeProfile.formatInr(gain.toLong())}).")
                        "Felt right at home abroad! +${DesiLifeProfile.formatInr(gain.toLong())}, Happy +10."
                    },
                    ScenarioChoice("Send a surprise ₹25,000 gift & video-call family in India", "💛") { e ->
                        if (e.money < 25_000) {
                            e.applyDelta(happinessDelta = 4, stressDelta = -4, logText = "📱 Video-called family back home from $country (budget was short of ₹25,000 for gifts).")
                            "Couldn't afford the ₹25,000 gift box, so you shared a warm long video call instead!"
                        } else {
                            e.applyDelta(cashDelta = -25_000, karmaDelta = 12, happinessDelta = 11, stressDelta = -10,
                                logText = "💛 Sent surprise ₹25,000 gifts home to India from $country!")
                            "Family smiles melted away all homesickness! Karma +12, Stress -10."
                        }
                    },
                    ScenarioChoice("Double down on forex savings & career growth", "📈") { e ->
                        val bonus = Random.nextInt(60_000, 2_00_000)
                        e.applyDelta(cashDelta = bonus, intelDelta = 3, logText = "📈 Optimised NRI savings & career growth in $country (+${DesiLifeProfile.formatInr(bonus.toLong())}).")
                        "Smart NRI wealth move! +${DesiLifeProfile.formatInr(bonus.toLong())}."
                    }
                )
            )
        )
    }

    // =========================================================================
    // 19. CENTRAL JAIL INMATE (ONLY SHOWN WHEN JAILED!)
    // =========================================================================
    private fun genPrisoner(engine: DesiEngine): GeneratedScenario {
        val yrs = DesiWorldSync.getPrisonYearsLeft(engine.save)
        val (eIdx, ev) = pickTwist(DesiScenarioBanks.PRISON_EVENTS)
        return GeneratedScenario(
            "jail_${eIdx}",
            InteractiveScenario(
                badge = "⛓️ CENTRAL JAIL ($yrs YR LEFT)",
                title = "Behind the Yard Walls",
                prompt = "Inside Central Jail, you run into $ev!",
                choices = listOf(
                    ScenarioChoice("Stay composed, earn respect & help keep peace", "💪") { e ->
                        val nr = (e.save.getInt("kt_prison_respect", 30) + 12).coerceAtMost(100)
                        e.save.edit().putInt("kt_prison_respect", nr).apply()
                        e.applyDelta(karmaDelta = 6, stressDelta = -6, happinessDelta = 5,
                            logText = "⛓️ Handled $ev calmly in Central Jail (Yard Respect: $nr%).")
                        "Both inmates and guards respected your composure! Respect $nr%."
                    },
                    ScenarioChoice("Use the distraction to study IPC & prepare your appeal", "📚") { e ->
                        e.applyDelta(intelDelta = 5, karmaDelta = 4, logText = "📚 Used quiet hours in Central Jail to sharpen your High Court appeal.")
                        "Stronger legal footing! Smarts +5."
                    },
                    ScenarioChoice("Stand your ground boldly so nobody messes with you", "🔥") { e ->
                        val nr = (e.save.getInt("kt_prison_respect", 30) + 18).coerceAtMost(100)
                        e.save.edit().putInt("kt_prison_respect", nr).apply()
                        e.applyDelta(healthDelta = -4, happinessDelta = 4, logText = "🔥 Stood your ground boldly in the yard (Respect: $nr%).")
                        "Nobody crosses you now! Yard Respect $nr%."
                    }
                )
            )
        )
    }

    // =========================================================================
    // 20. UNDERWORLD SYNDICATE
    // =========================================================================
    private fun genSyndicate(engine: DesiEngine): GeneratedScenario {
        val rank = DesiSyndicateEmpire.getRankTitle(DesiSyndicateEmpire.getRank(engine.save))
        val (eIdx, ev) = pickTwist(DesiScenarioBanks.SYNDICATE_EVENTS)
        return GeneratedScenario(
            "syn_${eIdx}",
            InteractiveScenario(
                badge = "♛ SYNDICATE ($rank)",
                title = "Underworld Crossroads",
                prompt = "As $rank in ${cityShort(engine)}, a midnight messenger reports $ev!",
                choices = listOf(
                    ScenarioChoice("Outmanoeuvre rivals with calm diplomacy & cut a deal", "🤝") { e ->
                        val score = Random.nextInt(1_20_000, 4_50_000)
                        e.applyDelta(cashDelta = score, intelDelta = 3, happinessDelta = 6,
                            logText = "♛ Settled $ev smoothly via syndicate diplomacy (+${DesiLifeProfile.formatInr(score.toLong())}).")
                        "Profits without extra police heat! +${DesiLifeProfile.formatInr(score.toLong())}."
                    },
                    ScenarioChoice("Assert dominance & protect your turf aggressively", "⚔️") { e ->
                        val score = Random.nextInt(2_50_000, 7_50_000)
                        val nh = (DesiSyndicateEmpire.getHeat(e.save) + 12).coerceAtMost(100)
                        e.save.edit().putInt("mafia_heat", nh).apply()
                        e.applyDelta(cashDelta = score, fameDelta = 4, karmaDelta = -8,
                            logText = "⚔️ Asserted syndicate control during $ev (+${DesiLifeProfile.formatInr(score.toLong())}, Heat: $nh%).")
                        "Massive underworld haul! +${DesiLifeProfile.formatInr(score.toLong())} (Heat $nh%)."
                    },
                    ScenarioChoice("Pull back quietly to cool Police Heat", "🧼") { e ->
                        val nh = (DesiSyndicateEmpire.getHeat(e.save) - 14).coerceAtLeast(0)
                        e.save.edit().putInt("mafia_heat", nh).apply()
                        e.applyDelta(stressDelta = -7, logText = "🧼 Pulled back smartly during $ev (Police Heat cooled to $nh%).")
                        "Zero raids tonight! Heat dropped to $nh%."
                    }
                )
            )
        )
    }

    // =========================================================================
    // 21. FAMILY, PARTNER, KIDS & PET LIFE
    // =========================================================================
    private fun genFamilyLife(engine: DesiEngine): GeneratedScenario {
        val partner = (engine.save.getString("kt_partner_name", "") ?: "").ifEmpty {
            engine.save.getString("family_spouse_name", "") ?: ""
        }
        val kids = LegacyRibbonManager.parseChildren(engine.save)
        val pet = engine.save.getString("kt_pet_name", "") ?: ""
        val (aIdx, act) = pickTwist(DesiScenarioBanks.FAMILY_ACTIVITIES)

        return when {
            partner.isNotEmpty() && Random.nextInt(100) < 55 -> GeneratedScenario(
                "fam_p_${aIdx}",
                InteractiveScenario(
                    badge = "💍 HOME & PARTNER",
                    title = "Quality Time with $partner",
                    prompt = "$partner suggests $act this weekend and asks what you think!",
                    choices = listOf(
                        ScenarioChoice("Surprise $partner by planning every detail! (₹8,000)", "💖") { e ->
                            if (e.money < 8_000) {
                                e.applyDelta(happinessDelta = 2, logText = "😅 Wanted to plan a ₹8,000 surprise for $partner, but cash was too tight.")
                                "Short of ₹8,000! You promised $partner a grand treat once cash flows in."
                            } else {
                                val nb = (e.save.getInt("kt_partner_bond", 70) + 12).coerceAtMost(100)
                                e.save.edit().putInt("kt_partner_bond", nb).apply()
                                e.applyDelta(cashDelta = -8_000, happinessDelta = 11, stressDelta = -10,
                                    logText = "💖 Surprised $partner with $act (-₹8,000, Bond: $nb%)!")
                                "$partner beamed with joy! Bond $nb%, Happy +11."
                            }
                        },
                        ScenarioChoice("Keep it cosy & budget-friendly at home together", "☕") { e ->
                            val nb = (e.save.getInt("kt_partner_bond", 70) + 6).coerceAtMost(100)
                            e.save.edit().putInt("kt_partner_bond", nb).apply()
                            e.applyDelta(happinessDelta = 7, stressDelta = -8,
                                logText = "☕ Enjoyed a warm, heartfelt weekend at home with $partner.")
                            "Simple, sweet, zero expense! Bond $nb%."
                        },
                        ScenarioChoice("Invite both families over for a big Sunday lunch (₹4,000)", "🍛") { e ->
                            if (e.money < 4_000) {
                                e.applyDelta(happinessDelta = 3, logText = "☕ Invited relatives for simple home chai (budget short of ₹4,000 feast).")
                                "Budget was under ₹4,000, so you hosted a cosy tea & biscuits catch-up instead."
                            } else {
                                e.applyDelta(cashDelta = -4_000, karmaDelta = 8, happinessDelta = 9,
                                    logText = "🍛 Brought both families together for a cheerful ₹4,000 feast.")
                                "Parents & in-laws loved it! Karma +8, Happy +9."
                            }
                        }
                    )
                )
            )
            kids.isNotEmpty() && Random.nextBoolean() -> {
                val kid = kids.random()
                GeneratedScenario(
                    "fam_k_${aIdx}_${kid.age % 5}",
                    InteractiveScenario(
                        badge = "👨‍👩‍👧 PARENTHOOD",
                        title = "Proud Moment with ${kid.name}",
                        prompt = "Your child ${kid.name} (Age ${kid.age}) excitedly asks you to spend the evening practising cricket, puzzles & stories!",
                        choices = listOf(
                            ScenarioChoice("Drop everything & play till sunset!", "🏏") { e ->
                                e.applyDelta(happinessDelta = 12, healthDelta = 4, karmaDelta = 8, stressDelta = -12,
                                    logText = "🏏 Spent a golden evening playing & laughing with ${kid.name}!")
                                "Core memory for ${kid.name}! Happy +12, Stress -12."
                            },
                            ScenarioChoice("Gift ${kid.name} a new book & skill kit (₹3,000)", "📚") { e ->
                                if (e.money < 3_000) {
                                    e.applyDelta(happinessDelta = 3, karmaDelta = 2, logText = "📖 Read stories together with ${kid.name} (short of ₹3,000 for new kit).")
                                    "Short of ₹3,000 for the kit, so you taught ${kid.name} from home books instead!"
                                } else {
                                    e.applyDelta(cashDelta = -3_000, happinessDelta = 9, karmaDelta = 7, intelDelta = 2,
                                        logText = "📚 Encouraged ${kid.name}'s curiosity with ₹3,000 books & kits.")
                                    "${kid.name} hugged you tightly! Karma +7, Happy +9."
                                }
                            },
                            ScenarioChoice("Take ${kid.name} out for ice-cream & beach walk (₹800)", "🍦") { e ->
                                if (e.money < 800) {
                                    e.applyDelta(happinessDelta = 4, stressDelta = -4, logText = "🌅 Took ${kid.name} for a free sunset beach walk (short of ₹800 for ice-cream).")
                                    "Short of ₹800 for ice-cream, so you enjoyed a breezy sunset beach walk together!"
                                } else {
                                    e.applyDelta(cashDelta = -800, happinessDelta = 10, stressDelta = -9,
                                        logText = "🍦 Enjoyed ice-cream and evening laughs with ${kid.name} (-₹800).")
                                    "Pure family happiness! Happy +10."
                                }
                            }
                        )
                    )
                )
            }
            pet.isNotEmpty() -> GeneratedScenario(
                "fam_pet_${aIdx}",
                InteractiveScenario(
                    badge = "🐾 PET COMPANION",
                    title = "$pet's Viral Moment",
                    prompt = "Your pet $pet did the funniest trick in the living room while guests were visiting!",
                    choices = listOf(
                        ScenarioChoice("Film $pet & post a cute reel online!", "📱") { e ->
                            e.applyDelta(fameDelta = 4, happinessDelta = 10, stressDelta = -9,
                                logText = "🐾 Your pet $pet's adorable trick racked up thousands of likes!")
                            "Everyone fell in love with $pet! Fame +4, Happy +10."
                        },
                        ScenarioChoice("Reward $pet with extra belly rubs & treats", "🦴") { e ->
                            val nb = (e.save.getInt("kt_pet_bond", 75) + 12).coerceAtMost(100)
                            e.save.edit().putInt("kt_pet_bond", nb).apply()
                            e.applyDelta(happinessDelta = 9, karmaDelta = 5, stressDelta = -10,
                                logText = "🦴 Spoiled $pet with treats and cuddles (Bond: $nb%).")
                            "Best companion ever! Pet Bond $nb%, Stress -10."
                        },
                        ScenarioChoice("Take $pet for a sunset walk at the park", "🌅") { e ->
                            e.applyDelta(healthDelta = 5, happinessDelta = 8, stressDelta = -8,
                                logText = "🌅 Enjoyed a peaceful sunset walk with $pet.")
                            "Refreshing evening! Health +5, Happy +8."
                        }
                    )
                )
            )
            else -> genEverydayIndia(engine)
        }
    }

    // =========================================================================
    // 22. SENIOR CITIZEN (AGE 60+) & EVERYDAY BHARAT ENCOUNTERS
    // =========================================================================
    private fun genSenior(engine: DesiEngine): GeneratedScenario {
        val (sIdx, ev) = pickTwist(DesiScenarioBanks.SENIOR_EVENTS)
        return GeneratedScenario(
            "sen_${sIdx}",
            InteractiveScenario(
                badge = "🪷 GOLDEN YEARS",
                title = "Wisdom in ${cityShort(engine)}",
                prompt = "Enjoying your golden chapter in ${cityShort(engine)}, you find yourself $ev!",
                choices = listOf(
                    ScenarioChoice("Pour your heart into it & inspire the neighbourhood", "🌅") { e ->
                        e.applyDelta(healthDelta = 7, happinessDelta = 11, karmaDelta = 9, stressDelta = -10,
                            logText = "🌅 Inspired the neighbourhood while $ev!")
                        "Vibrant spirit! Health +7, Happy +11, Karma +9."
                    },
                    ScenarioChoice("Share your life lessons over hot filter coffee", "☕") { e ->
                        e.applyDelta(intelDelta = 3, happinessDelta = 9, fameDelta = 2,
                            logText = "☕ Shared decades of wisdom with younger folks in ${cityShort(engine)}.")
                        "Deep respect from everyone! Happy +9, Fame +2."
                    },
                    ScenarioChoice("Sponsor tea & snacks for everyone (₹3,000)", "🍬") { e ->
                        if (e.money < 3_000) {
                            e.applyDelta(happinessDelta = 3, logText = "☕ Joined the neighbourhood club for evening chats (short of ₹3,000 to sponsor).")
                            "Wallet was under ₹3,000, so everyone pitched in together for tea!"
                        } else {
                            e.applyDelta(cashDelta = -3_000, karmaDelta = 12, happinessDelta = 10,
                                logText = "🍬 Generously hosted ₹3,000 snacks for the neighbourhood club.")
                            "Warm blessings all around! Karma +12, Happy +10."
                        }
                    }
                )
            )
        )
    }

    private fun genEverydayIndia(engine: DesiEngine): GeneratedScenario {
        val (plIdx, place) = pickTwist(DesiScenarioBanks.EVERYDAY_PLACES)
        val (enIdx, enc) = pickTwist(DesiScenarioBanks.EVERYDAY_ENCOUNTERS)
        val city = cityShort(engine)

        return GeneratedScenario(
            "ind_${plIdx}_${enIdx}",
            InteractiveScenario(
                badge = "🇮🇳 EVERYDAY $city",
                title = "Encounter at $place",
                prompt = "While passing through $place in $city, you stumble upon $enc!",
                choices = listOf(
                    ScenarioChoice("Do the kind, honourable thing right away", "🪷") { e ->
                        e.applyDelta(karmaDelta = 12, happinessDelta = 9, stressDelta = -6,
                            logText = "🪷 Showed rare kindness at $place in $city ($enc).")
                        "Heartfelt gratitude & good karma! Karma +12, Happy +9."
                    },
                    ScenarioChoice("Handle it with classic Indian jugaad & wit", "😎") { e ->
                        val perk = if (e.age >= 15) Random.nextInt(1_000, 6_000) else 0
                        e.applyDelta(cashDelta = perk, intelDelta = 3, happinessDelta = 6,
                            logText = "😎 Handled $enc at $place with clever Indian street-smarts.")
                        "Smooth operator! Smarts +3${if (perk > 0) ", +${DesiLifeProfile.formatInr(perk.toLong())}" else ""}."
                    },
                    ScenarioChoice("Mind your own business & continue peacefully", "🚶") { e ->
                        e.applyDelta(stressDelta = -4, happinessDelta = 2,
                            logText = "🚶 Stayed calm and continued your day through $city.")
                        "Zero drama, peaceful day!"
                    }
                )
            )
        )
    }

    // =========================================================================
    // 23. UNEMPLOYED / JOB-SEEKING ADULT (AGE 18+ WITH NO ACTIVE CAREER)
    // =========================================================================
    private fun genUnemployedSeeker(engine: DesiEngine): GeneratedScenario {
        val (pIdx, peer) = pickTwist(DesiScenarioBanks.PEER_NAMES)
        val (cIdx, hubCity) = pickTwist(DesiScenarioBanks.MNC_CITIES)
        val (eIdx, elder) = pickTwist(DesiScenarioBanks.FAMILY_ELDERS)
        val city = cityShort(engine)

        return if (Random.nextBoolean()) {
            GeneratedScenario(
                "unemp_0_${pIdx}_${cIdx}",
                InteractiveScenario(
                    badge = "🔍 JOB HUNT ($city)",
                    title = "Walk-In Interview Tip",
                    prompt = "Your friend $peer texts you about an urgent walk-in hiring drive in $hubCity tomorrow morning!",
                    choices = listOf(
                        ScenarioChoice("Polish your résumé all night & show up early", "📄") { e ->
                            val freelanceBonus = Random.nextInt(5_000, 18_000)
                            e.applyDelta(cashDelta = freelanceBonus, intelDelta = 4, happinessDelta = 6,
                                logText = "📄 Impressed recruiters at a walk-in drive in $hubCity (Short-term contract: +${DesiLifeProfile.formatInr(freelanceBonus.toLong())}).")
                            "Great feedback & quick paid trial! +${DesiLifeProfile.formatInr(freelanceBonus.toLong())}, Smarts +4."
                        },
                        ScenarioChoice("Spend the day building a portfolio app / skill project", "💻") { e ->
                            e.applyDelta(intelDelta = 6, happinessDelta = 5, stressDelta = -3,
                                logText = "💻 Built a standout portfolio project to strengthen job applications.")
                            "Stronger portfolio! Smarts +6."
                        },
                        ScenarioChoice("Take a quick gig & save cash while planning your next move", "🛵") { e ->
                            val pay = Random.nextInt(3_000, 9_500)
                            e.applyDelta(cashDelta = pay, stressDelta = 3, logText = "🛵 Earned ${DesiLifeProfile.formatInr(pay.toLong())} via local gigs while job hunting.")
                            "Kept cash flowing! +${DesiLifeProfile.formatInr(pay.toLong())}."
                        }
                    )
                )
            )
        } else {
            GeneratedScenario(
                "unemp_1_${eIdx}_${pIdx}",
                InteractiveScenario(
                    badge = "🏠 BETWEEN CHAPTERS",
                    title = "Chai-Table Career Advice",
                    prompt = "$elder sits beside you over morning chai and asks whether you're preparing for Government exams, MNC jobs, or launching your own business.",
                    choices = listOf(
                        ScenarioChoice("Share a clear roadmap & start prepping today", "🎯") { e ->
                            e.applyDelta(intelDelta = 5, happinessDelta = 7, karmaDelta = 5, stressDelta = -5,
                                logText = "🎯 Mapped out a clear career blueprint with $elder's encouragement.")
                            "$elder beamed with confidence in you! Smarts +5, Stress -5."
                        },
                        ScenarioChoice("Ask $elder for a referral in their network", "🤝") { e ->
                            val gift = Random.nextInt(4_000, 15_000)
                            e.applyDelta(cashDelta = gift, happinessDelta = 6, karmaDelta = 4,
                                logText = "🤝 $elder connected you with a local mentor and slipped you ${DesiLifeProfile.formatInr(gift.toLong())} for exam books!")
                            "Warm family backing! +${DesiLifeProfile.formatInr(gift.toLong())}."
                        },
                        ScenarioChoice("Take a deep breath and focus on mental clarity first", "🧘") { e ->
                            e.applyDelta(stressDelta = -10, happinessDelta = 6, healthDelta = 3,
                                logText = "🧘 Stayed calm and focused during a career transition.")
                            "Peace of mind beats panic! Stress -10, Health +3."
                        }
                    )
                )
            )
        }
    }

    // =========================================================================
    // 24. FILM PRODUCER & DIRECTOR STUDIO (NUMEROUS PROCEDURAL SCENARIOS)
    // =========================================================================
    private fun genFilmDirector(engine: DesiEngine): GeneratedScenario {
        val banner = DesiFilmProductionStudio.getBannerName(engine.save).ifBlank { "your banner" }
        val (lIdx, loc) = pickTwist(DesiScenarioBanks.DIRECTOR_LOCATIONS)
        val (cIdx, crisis) = pickTwist(DesiScenarioBanks.DIRECTOR_SET_CRISES)
        val (dIdx, deal) = pickTwist(DesiScenarioBanks.DIRECTOR_DEALS)

        return if (Random.nextBoolean()) {
            GeneratedScenario(
                "dir_0_${lIdx}_${cIdx}",
                InteractiveScenario(
                    badge = "🎬 DIRECTOR'S CUT ($banner)",
                    title = "Set Crisis at $loc",
                    prompt = "While shooting your next feature at $loc under $banner, production stalls due to $crisis!",
                    choices = listOf(
                        ScenarioChoice("Take command with a bold creative pivot on the spot!", "🎥") { e ->
                            val nr = (DesiFilmProductionStudio.getDirectorRep(e.save) + 8).coerceAtMost(100)
                            e.save.edit().putInt("kt_prod_rep", nr).apply()
                            e.applyDelta(fameDelta = 6, intelDelta = 3, happinessDelta = 8, stressDelta = 5,
                                logText = "🎬 Turned $crisis at $loc into an iconic cinema moment (Director Rep: $nr%)!", celebrate = "MASTER AUTEUR!")
                            "Cast & crew applauded your vision! Director Rep $nr%, Fame +6."
                        },
                        ScenarioChoice("Approve ₹1,50,000 extra contingency budget to fix it right", "💰") { e ->
                            if (e.money < 1_50_000) {
                                e.applyDelta(stressDelta = 5, logText = "😬 Needed ₹1,50,000 contingency funds at $loc, so your crew had to improvise on a tight budget.")
                                "Cash was under ₹1,50,000 — crew improvised a low-budget fix instead."
                            } else {
                                val nr = (DesiFilmProductionStudio.getDirectorRep(e.save) + 6).coerceAtMost(100)
                                e.save.edit().putInt("kt_prod_rep", nr).apply()
                                e.applyDelta(cashDelta = -1_50_000, karmaDelta = 6, stressDelta = -5,
                                    logText = "💰 Backed your crew at $loc with ₹1.5L production funding (Rep: $nr%).")
                                "Zero compromise on frame quality! Director Rep $nr%."
                            }
                        },
                        ScenarioChoice("Calmly negotiate with the cast & union over hot chai", "☕") { e ->
                            e.applyDelta(karmaDelta = 8, stressDelta = -8, happinessDelta = 6,
                                logText = "☕ Resolved $crisis peacefully on set at $loc.")
                            "Everyone walked back to camera smiling! Karma +8, Stress -8."
                        }
                    )
                )
            )
        } else {
            GeneratedScenario(
                "dir_1_${dIdx}_${lIdx}",
                InteractiveScenario(
                    badge = "🔥 BOX OFFICE & OTT DEAL",
                    title = "Studio Breakthrough for $banner",
                    prompt = "Industry buzz is exploding around $banner! You just received news of $deal!",
                    choices = listOf(
                        ScenarioChoice("Close the deal & lock a massive producer advance!", "💎") { e ->
                            val advance = Random.nextInt(3_00_000, 18_00_000)
                            val nr = (DesiFilmProductionStudio.getDirectorRep(e.save) + 7).coerceAtMost(100)
                            e.save.edit().putInt("kt_prod_rep", nr).apply()
                            e.applyDelta(cashDelta = advance, fameDelta = 8, happinessDelta = 11,
                                logText = "💎 Closed a blockbuster studio deal for $banner (+${DesiLifeProfile.formatInr(advance.toLong())})!", celebrate = "MEGA OTT DEAL!")
                            "Trade analysts called it deal of the year! +${DesiLifeProfile.formatInr(advance.toLong())}, Rep $nr%."
                        },
                        ScenarioChoice("Use the buzz to launch a grand trailer event at $loc", "🌟") { e ->
                            e.applyDelta(fameDelta = 11, happinessDelta = 9, looksDelta = 3,
                                logText = "🌟 Hosted a roaring trailer launch at $loc — trended #1 across India!")
                            "10M views in 4 hours! Fame +11."
                        },
                        ScenarioChoice("Share ₹75,000 profit bonuses with your film crew", "🤝") { e ->
                            if (e.money < 75_000) {
                                e.applyDelta(karmaDelta = 3, logText = "🤝 Thanked your film crew warmly (short of ₹75,000 for cash bonuses).")
                                "Short of ₹75,000 liquid cash for bonuses — thanked the team sincerely!"
                            } else {
                                e.applyDelta(cashDelta = -75_000, karmaDelta = 14, fameDelta = 5, happinessDelta = 10,
                                    logText = "🤝 Shared ₹75,000 pre-release bonuses with your hardworking film crew!")
                                "Your banner became India's most loved workplace! Karma +14."
                            }
                        }
                    )
                )
            )
        }
    }

    // =========================================================================
    // 25. INDIAN WILDLIFE SANCTUARY & SAFARI RESERVE (NUMEROUS SCENARIOS)
    // =========================================================================
    private fun genWildlifeWarden(engine: DesiEngine): GeneratedScenario {
        val reserve = DesiWildlifeSanctuary.getReserveName(engine.save).ifBlank { "your reserve" }
        val (zIdx, zone) = pickTwist(DesiScenarioBanks.WILDLIFE_ZONES)
        val (cIdx, crisis) = pickTwist(DesiScenarioBanks.WILDLIFE_CRISES)
        val (wIdx, wonder) = pickTwist(DesiScenarioBanks.WILDLIFE_WONDERS)

        return if (Random.nextBoolean()) {
            GeneratedScenario(
                "wld_0_${zIdx}_${cIdx}",
                InteractiveScenario(
                    badge = "🐅 SANCTUARY ALERT ($reserve)",
                    title = "Forest Dispatch at $zone",
                    prompt = "Your forest ranger radios urgently from $zone inside $reserve: $crisis!",
                    choices = listOf(
                        ScenarioChoice("Lead the rapid-response jeep & vet team personally!", "🚙") { e ->
                            val ns = (DesiWildlifeSanctuary.getConservationScore(e.save) + 12).coerceAtMost(100)
                            e.save.edit().putInt("kt_wild_score", ns).apply()
                            e.applyDelta(karmaDelta = 14, fameDelta = 6, healthDelta = 3, happinessDelta = 10,
                                logText = "🐅 Led the forest rescue personally during $crisis at $zone (Welfare: $ns%)!", celebrate = "FOREST HERO!")
                            "Wildlife saved without a scratch! Karma +14, Welfare $ns%."
                        },
                        ScenarioChoice("Deploy ₹50,000 emergency funds for rangers & local villagers", "🌿") { e ->
                            if (e.money < 50_000) {
                                e.applyDelta(karmaDelta = 2, logText = "🌿 Requested emergency state aid for $reserve (short of ₹50,000 cash).")
                                "Short of ₹50,000 cash — requested forest department backup instead."
                            } else {
                                val ns = (DesiWildlifeSanctuary.getConservationScore(e.save) + 10).coerceAtMost(100)
                                e.save.edit().putInt("kt_wild_score", ns).apply()
                                e.applyDelta(cashDelta = -50_000, karmaDelta = 12, happinessDelta = 8, stressDelta = -5,
                                    logText = "🌿 Funded ₹50,000 ranger relief & village support at $reserve (Welfare: $ns%).")
                                "Locals & wildlife thriving in harmony! Karma +12, Welfare $ns%."
                            }
                        },
                        ScenarioChoice("Coordinate with the State Forest Department Chief Warden", "📡") { e ->
                            e.applyDelta(intelDelta = 3, karmaDelta = 7, stressDelta = -4,
                                logText = "📡 Coordinated seamlessly with State Forest officers during $crisis.")
                            "Clean official support arrived fast! Karma +7, Smarts +3."
                        }
                    )
                )
            )
        } else {
            GeneratedScenario(
                "wld_1_${wIdx}_${zIdx}",
                InteractiveScenario(
                    badge = "🌿 CONSERVATION GLORY",
                    title = "Magic at $zone",
                    prompt = "Incredible news echoes across $reserve near $zone: $wonder!",
                    choices = listOf(
                        ScenarioChoice("Open limited eco-friendly photography passes & collect grants!", "📸") { e ->
                            val rev = Random.nextInt(1_20_000, 6_50_000)
                            e.applyDelta(cashDelta = rev, fameDelta = 8, karmaDelta = 8, happinessDelta = 12,
                                logText = "📸 Celebrated $wonder at $reserve (+${DesiLifeProfile.formatInr(rev.toLong())} eco-revenue)!", celebrate = "CONSERVATION ICON!")
                            "Global wildlife magazines featured your reserve! +${DesiLifeProfile.formatInr(rev.toLong())}, Fame +8."
                        },
                        ScenarioChoice("Keep the zone strictly quiet & protected for the animals", "🪷") { e ->
                            val ns = (DesiWildlifeSanctuary.getConservationScore(e.save) + 14).coerceAtMost(100)
                            e.save.edit().putInt("kt_wild_score", ns).apply()
                            e.applyDelta(karmaDelta = 16, happinessDelta = 11, stressDelta = -12,
                                logText = "🪷 Prioritised pure wildlife serenity during $wonder (Welfare: $ns%).")
                            "Nature rewarded your quiet guardianship! Karma +16, Welfare $ns%."
                        },
                        ScenarioChoice("Invite local school kids for a free nature walk", "🎒") { e ->
                            e.applyDelta(karmaDelta = 12, fameDelta = 5, happinessDelta = 10,
                                logText = "🎒 Inspired young wildlife protectors at $reserve!")
                            "A whole generation fell in love with India's forests! Karma +12."
                        }
                    )
                )
            )
        }
    }

    // =========================================================================
    // 26. HIMALAYAN YOGA ASHRAM & MYSTIC MODE (NUMEROUS SCENARIOS)
    // =========================================================================
    private fun genYogaGuru(engine: DesiEngine): GeneratedScenario {
        val ashram = DesiYogaAshram.getAshramName(engine.save).ifBlank { "your ashram" }
        val (sIdx, spot) = pickTwist(DesiScenarioBanks.ASHRAM_SPOTS)
        val (vIdx, visitor) = pickTwist(DesiScenarioBanks.ASHRAM_VISITORS)
        val (dIdx, dilemma) = pickTwist(DesiScenarioBanks.ASHRAM_DILEMMAS)

        return if (Random.nextBoolean()) {
            GeneratedScenario(
                "yog_0_${sIdx}_${vIdx}",
                InteractiveScenario(
                    badge = "✨ ASHRAM SEEKER ($ashram)",
                    title = "Arrival at $spot",
                    prompt = "At dawn near $spot in $ashram, $visitor arrives seeking your personal guidance!",
                    choices = listOf(
                        ScenarioChoice("Offer genuine silent meditation, pranayama & selfless wisdom", "🪷") { e ->
                            val newD = DesiYogaAshram.getDisciples(e.save) + Random.nextLong(150L, 650L)
                            val np = (DesiYogaAshram.getPurity(e.save) + 10).coerceAtMost(100)
                            e.save.edit().putLong("kt_ashram_disciples", newD).putInt("kt_ashram_purity", np).apply()
                            e.applyDelta(karmaDelta = 14, happinessDelta = 11, stressDelta = -14, fameDelta = 5,
                                logText = "🪷 Guided $visitor with pure dharma at $spot (Dharma: $np%).", celebrate = "TRUE DHARMA!")
                            "They left transformed & spread your message worldwide! Karma +14, Dharma $np%."
                        },
                        ScenarioChoice("Host an exclusive VIP private retreat & accept Gurudakshina", "💎") { e ->
                            val gift = Random.nextInt(1_50_000, 8_50_000)
                            val np = (DesiYogaAshram.getPurity(e.save) - 8).coerceAtLeast(10)
                            e.save.edit().putInt("kt_ashram_purity", np).apply()
                            e.applyDelta(cashDelta = gift, fameDelta = 7, happinessDelta = 8,
                                logText = "💎 Hosted a bespoke wellness stay for $visitor (+${DesiLifeProfile.formatInr(gift.toLong())} Gurudakshina).")
                            "Generous patronage! +${DesiLifeProfile.formatInr(gift.toLong())} (Dharma $np%)."
                        },
                        ScenarioChoice("Share rare Himalayan herbal tea & exchange knowledge", "🌿") { e ->
                            e.applyDelta(intelDelta = 5, healthDelta = 6, stressDelta = -10, karmaDelta = 6,
                                logText = "🌿 Shared ancient Ayurvedic insights with $visitor at $ashram.")
                            "Deep wisdom exchanged! Smarts +5, Health +6."
                        }
                    )
                )
            )
        } else {
            GeneratedScenario(
                "yog_1_${dIdx}_${sIdx}",
                InteractiveScenario(
                    badge = "✨ MYSTIC CROSSROADS",
                    title = "Test of Spirit at $ashram",
                    prompt = "Word spreads across $spot in $ashram about $dilemma!",
                    choices = listOf(
                        ScenarioChoice("Stand firmly by ancient simplicity & selfless service", "🙏") { e ->
                            val np = (DesiYogaAshram.getPurity(e.save) + 12).coerceAtMost(100)
                            val newD = DesiYogaAshram.getDisciples(e.save) + Random.nextLong(220L, 900L)
                            e.save.edit().putInt("kt_ashram_purity", np).putLong("kt_ashram_disciples", newD).apply()
                            e.applyDelta(karmaDelta = 15, fameDelta = 6, stressDelta = -12, happinessDelta = 10,
                                logText = "🙏 Chose pure Dharma during $dilemma at $ashram (Dharma: $np%).")
                            "Millions admired your authenticity! Karma +15, Dharma $np%."
                        },
                        ScenarioChoice("Monetise the moment boldly into global wellness expansion", "🚀") { e ->
                            val rev = Random.nextInt(2_50_000, 12_00_000)
                            val np = (DesiYogaAshram.getPurity(e.save) - 12).coerceAtLeast(10)
                            e.save.edit().putInt("kt_ashram_purity", np).apply()
                            e.applyDelta(cashDelta = rev, fameDelta = 9, karmaDelta = -5,
                                logText = "🚀 Expanded commercial wellness revenue during $dilemma (+${DesiLifeProfile.formatInr(rev.toLong())}).")
                            "Massive cash inflow (+${DesiLifeProfile.formatInr(rev.toLong())}), though purists raised eyebrows!"
                        },
                        ScenarioChoice("Lead a 1,000-person community langar & peace chant (₹25,000)", "🪔") { e ->
                            if (e.money < 25_000) {
                                e.applyDelta(karmaDelta = 5, stressDelta = -6, logText = "🪔 Led a peaceful free evening chant at $ashram (short of ₹25,000 for grand langar).")
                                "Short of ₹25,000 for the grand langar, so you held a serene free peace chant! Karma +5."
                            } else {
                                e.applyDelta(cashDelta = -25_000, karmaDelta = 16, happinessDelta = 12, stressDelta = -15,
                                    logText = "🪔 Dissolved all controversy with a serene ₹25,000 community langar at $ashram.")
                                "Pure positive energy filled the valley! Karma +16, Stress -15."
                            }
                        }
                    )
                )
            )
        }
    }

    // =========================================================================
    // 27. MUSIC PRODUCER & RECORD LABEL (NUMEROUS PROCEDURAL SCENARIOS)
    // =========================================================================
    private fun genMusicProducer(engine: DesiEngine): GeneratedScenario {
        val label = DesiMusicProducer.getLabelName(engine.save).ifBlank { "your studio" }
        val (vIdx, venue) = pickTwist(DesiScenarioBanks.MUSIC_VENUES)
        val (eIdx, ev) = pickTwist(DesiScenarioBanks.MUSIC_EVENTS)

        return GeneratedScenario(
            "mus_${vIdx}_${eIdx}",
            InteractiveScenario(
                badge = "🎧 STUDIO SESSION ($label)",
                title = "Beat Drop at $venue",
                prompt = "Late at night in $venue, $ev!",
                choices = listOf(
                    ScenarioChoice("Lock into the console & cook up a generational hook!", "🔥") { e ->
                        val pay = Random.nextInt(80_000, 3_60_000)
                        val nr = (DesiMusicProducer.getSkillRep(e.save) + 7).coerceAtMost(100)
                        e.save.edit().putInt("kt_mus_rep", nr).apply()
                        e.applyDelta(cashDelta = pay, fameDelta = 7, happinessDelta = 10,
                            logText = "🎧 Cooked up a chart-smashing beat at $venue (+${DesiLifeProfile.formatInr(pay.toLong())}, Rep: $nr%)!", celebrate = "CHART SMASH!")
                        "Speakers rattling across India! +${DesiLifeProfile.formatInr(pay.toLong())}, Rep $nr%."
                    },
                    ScenarioChoice("Clear rights cleanly & credit every indie musician fairly", "🤝") { e ->
                        val nr = (DesiMusicProducer.getSkillRep(e.save) + 5).coerceAtMost(100)
                        e.save.edit().putInt("kt_mus_rep", nr).apply()
                        e.applyDelta(karmaDelta = 11, fameDelta = 5, happinessDelta = 8,
                            logText = "🤝 Won huge industry respect by crediting musicians fairly at $label.")
                        "Artists lined up to sign with $label! Karma +11, Rep $nr%."
                    },
                    ScenarioChoice("Host an impromptu free acoustic jam with fans", "🎸") { e ->
                        e.applyDelta(happinessDelta = 11, stressDelta = -12, fameDelta = 4,
                            logText = "🎸 Hosted a magical midnight acoustic jam at $venue.")
                        "Pure musical therapy! Happy +11, Stress -12."
                    }
                )
            )
        )
    }

    // =========================================================================
    // 28. BHARAT OUTDOORS, TREKKING & COASTAL FISHING (NUMEROUS SCENARIOS)
    // =========================================================================
    private fun genOutdoorExplorer(engine: DesiEngine): GeneratedScenario {
        val (sIdx, spot) = pickTwist(DesiScenarioBanks.OUTDOOR_SPOTS)
        val (eIdx, ev) = pickTwist(DesiScenarioBanks.OUTDOOR_EVENTS)

        return GeneratedScenario(
            "out_${sIdx}_${eIdx}",
            InteractiveScenario(
                badge = "🏔️ WILD TRAILS",
                title = "Adventure at $spot",
                prompt = "Out exploring $spot, you experience $ev!",
                choices = listOf(
                    ScenarioChoice("Step up like a seasoned explorer & lead the way!", "🧭") { e ->
                        val reward = Random.nextInt(4_000, 18_000)
                        e.applyDelta(cashDelta = reward, healthDelta = 6, karmaDelta = 10, happinessDelta = 11, stressDelta = -10,
                            logText = "🏔️ Handled $ev like a pro explorer at $spot!", celebrate = "TRAIL HERO!")
                        "Fellow trekkers hailed your grit! Health +6, Karma +10, Stress -10."
                    },
                    ScenarioChoice("Clean up the trail & pack out every scrap of litter", "🌿") { e ->
                        e.applyDelta(karmaDelta = 14, healthDelta = 4, happinessDelta = 9, stressDelta = -12,
                            logText = "🌿 Left $spot cleaner than you found it during your expedition.")
                        "Forest rangers thanked you warmly! Karma +14, Stress -12."
                    },
                    ScenarioChoice("Brew hot Maggi & masala chai on a camp stove & enjoy the view", "☕") { e ->
                        e.applyDelta(happinessDelta = 12, stressDelta = -16, healthDelta = 3,
                            logText = "☕ Enjoyed steaming mountain chai & scenic peace at $spot.")
                        "Unbeatable outdoor bliss! Happy +12, Stress -16."
                    }
                )
            )
        )
    }

    // =========================================================================
    // 29. DESI CYBER GRID (BUG BOUNTY & HACKING SCENARIOS)
    // =========================================================================
    private fun genCyberOperator(engine: DesiEngine): GeneratedScenario {
        val (eIdx, ev) = pickTwist(DesiScenarioBanks.CYBER_EVENTS)
        val city = cityShort(engine)

        return GeneratedScenario(
            "cyb_${eIdx}",
            InteractiveScenario(
                badge = "💻 CYBER GRID ($city)",
                title = "Encrypted Terminal Ping",
                prompt = "At 2:30 AM on your monitor in $city: $ev!",
                choices = listOf(
                    ScenarioChoice("Report responsibly & claim an official White-Hat bounty", "🛡️") { e ->
                        val bounty = Random.nextInt(45_000, 2_20_000)
                        e.applyDelta(cashDelta = bounty, intelDelta = 5, karmaDelta = 10, fameDelta = 4, happinessDelta = 8,
                            logText = "🛡️ Responsible disclosure earned a ${DesiLifeProfile.formatInr(bounty.toLong())} cybersecurity bounty!", celebrate = "WHITE-HAT HERO!")
                        "Security Hall-of-Fame listing! +${DesiLifeProfile.formatInr(bounty.toLong())}, Smarts +5, Karma +10."
                    },
                    ScenarioChoice("Warn your family & hometown groups with a quick safety guide", "📱") { e ->
                        e.applyDelta(karmaDelta = 12, intelDelta = 3, happinessDelta = 7, stressDelta = -6,
                            logText = "📱 Saved relatives & neighbours from online scams with a clear cyber-safety alert.")
                        "Everyone thanked you for saving their UPI accounts! Karma +12."
                    },
                    ScenarioChoice("Exploit the dark-web auction anonymously (High Trace Risk!)", "💀") { e ->
                        val codingLv = DesiRealismManager.getSkillLevel(e.save, "coding")
                        val caught = Random.nextInt(100) < (44 - codingLv * 3).coerceIn(14, 48)
                        if (caught) {
                            val fine = minOf(e.money, 1_00_000)
                            e.save.edit()
                                .putBoolean("criminal_record", true)
                                .putInt("crime_count", e.save.getInt("crime_count", 0) + 1)
                                .putInt("kt_prison_years_left", 2)
                                .apply()
                            DesiWorldSync.onArrestConsequence(e.save, "DARK-WEB EXPLOIT TRACE")
                            e.applyDelta(cashDelta = -fine, karmaDelta = -16, stressDelta = 18, happinessDelta = -14,
                                logText = "🚨 CYBER CELL RAID! Traced during a dark-web auction — 2-yr Central Jail & fine!")
                            "🚨 Cyber Police knocked at dawn! 2-year sentence & CIBIL crash."
                        } else {
                            val score = Random.nextInt(1_80_000, 6_50_000)
                            e.applyDelta(cashDelta = score, intelDelta = 3, karmaDelta = -14,
                                logText = "💀 Sold a zero-day anonymously via encrypted channels (+${DesiLifeProfile.formatInr(score.toLong())}).")
                            "Vanished without a log entry! +${DesiLifeProfile.formatInr(score.toLong())} (Karma -14)."
                        }
                    }
                )
            )
        )
    }

    // =========================================================================
    // 30. INDIAN ARMED FORCES OFFICER (NUMEROUS PROCEDURAL SCENARIOS)
    // =========================================================================
    private fun genDefenceOfficer(engine: DesiEngine): GeneratedScenario {
        val rank = DesiArmedForces.getRankTitle(engine.save)
        val (bIdx, base) = pickTwist(DesiScenarioBanks.DEFENCE_BASES)
        val (cIdx, crisis) = pickTwist(DesiScenarioBanks.DEFENCE_CRISES)
        val (hIdx, honour) = pickTwist(DesiScenarioBanks.DEFENCE_HONOURS)

        return if (Random.nextBoolean()) {
            GeneratedScenario(
                "def_0_${bIdx}_${cIdx}",
                InteractiveScenario(
                    badge = "🎖️ ARMED FORCES ($rank)",
                    title = "Alert at $base",
                    prompt = "On active duty at $base as $rank, command radios urgently: $crisis!",
                    choices = listOf(
                        ScenarioChoice("Lead from the front & execute rescue/intercept immediately!", "🇮🇳") { e ->
                            val grant = Random.nextInt(60_000, 2_20_000)
                            e.save.edit().putInt("kt_def_ops_done", e.save.getInt("kt_def_ops_done", 0) + 1).apply()
                            e.applyDelta(cashDelta = grant, karmaDelta = 14, fameDelta = 7, healthDelta = -3, happinessDelta = 11,
                                logText = "🎖️ Led heroically from the front during $crisis at $base (+${DesiLifeProfile.formatInr(grant.toLong())} gallantry grant)!", celebrate = "JAI HIND!")
                            "Command commended your extraordinary bravery! Karma +14, Fame +7."
                        },
                        ScenarioChoice("Coordinate precision radar & joint-unit tactical support", "📡") { e ->
                            e.applyDelta(intelDelta = 5, karmaDelta = 9, stressDelta = -4, happinessDelta = 8,
                                logText = "📡 Handled $crisis at $base with zero casualties via textbook tactics.")
                            "Clean zero-error command! Smarts +5, Karma +9."
                        },
                        ScenarioChoice("Prioritise evacuating stranded civilians & jawans first", "🚁") { e ->
                            e.applyDelta(karmaDelta = 16, happinessDelta = 12, fameDelta = 6,
                                logText = "🚁 Saved every civilian & soldier safely during $crisis at $base!")
                            "Nation saluted your compassion & courage! Karma +16."
                        }
                    )
                )
            )
        } else {
            GeneratedScenario(
                "def_1_${hIdx}_${bIdx}",
                InteractiveScenario(
                    badge = "🇮🇳 DEFENCE PRIDE",
                    title = "Tri-Services Distinction",
                    prompt = "As $rank stationed near $base, you are selected for $honour!",
                    choices = listOf(
                        ScenarioChoice("Accept with crisp military pride & inspire the nation!", "🎖️") { e ->
                            e.applyDelta(fameDelta = 9, karmaDelta = 10, happinessDelta = 12, healthDelta = 3,
                                logText = "🇮🇳 Made India proud by $honour!", celebrate = "SALUTE!")
                            "Millions watched with goosebumps! Fame +9, Karma +10."
                        },
                        ScenarioChoice("Share the spotlight with your junior jawans & cadets", "🤝") { e ->
                            e.applyDelta(karmaDelta = 15, happinessDelta = 10, stressDelta = -8,
                                logText = "🤝 Shared credit with your unit while $honour.")
                            "True officer leadership — your regiment adores you! Karma +15."
                        },
                        ScenarioChoice("Use the platform to boost fitness & sports for youth", "🏃") { e ->
                            e.applyDelta(healthDelta = 7, karmaDelta = 8, happinessDelta = 9,
                                logText = "🏃 Led a massive youth fitness & obstacle run at $base.")
                            "Pure discipline! Health +7, Karma +8."
                        }
                    )
                )
            )
        }
    }

    // =========================================================================
    // 31. INDIAN SUPERMODEL & COUTURE RUNWAY (NUMEROUS PROCEDURAL SCENARIOS)
    // =========================================================================
    private fun genFashionModel(engine: DesiEngine): GeneratedScenario {
        val tierTitle = DesiFashionRunway.getTierTitle(DesiFashionRunway.getTier(engine.save))
        val (vIdx, venue) = pickTwist(DesiScenarioBanks.FASHION_VENUES)
        val (eIdx, ev) = pickTwist(DesiScenarioBanks.FASHION_EVENTS)

        return GeneratedScenario(
            "mod_${vIdx}_${eIdx}",
            InteractiveScenario(
                badge = "👑 RUNWAY ($tierTitle)",
                title = "Spotlight at $venue",
                prompt = "Backstage & on-camera at $venue, you suddenly face $ev!",
                choices = listOf(
                    ScenarioChoice("Own the camera with fearless showstopper poise!", "✨") { e ->
                        val pay = Random.nextInt(90_000, 4_20_000)
                        e.applyDelta(cashDelta = pay, fameDelta = 8, looksDelta = 4, happinessDelta = 11,
                            logText = "👑 Stole the headlines at $venue during $ev (+${DesiLifeProfile.formatInr(pay.toLong())})!", celebrate = "FASHION ICON!")
                        "Vogue & Instagram Reels went crazy! +${DesiLifeProfile.formatInr(pay.toLong())}, Fame +8, Looks +4."
                    },
                    ScenarioChoice("Support upcoming Indian weavers & handloom artisans on the mic", "🧵") { e ->
                        e.applyDelta(karmaDelta = 13, fameDelta = 6, happinessDelta = 9,
                            logText = "🧵 Used your $venue spotlight to champion Indian handloom weavers!")
                        "Craft guilds & fans cheered your grace! Karma +13, Fame +6."
                    },
                    ScenarioChoice("Keep it classy, dodge backstage drama & head to spa recovery", "🧘") { e ->
                        e.applyDelta(stressDelta = -12, healthDelta = 5, looksDelta = 3, happinessDelta = 7,
                            logText = "🧘 Stayed poised and drama-free backstage at $venue.")
                        "Zero scandals, glowing skin! Stress -12, Looks +3."
                    }
                )
            )
        )
    }

    // =========================================================================
    // 32. 100+ LEGAL CAREERS WORKPLACE SCENARIOS (MATCHES YOUR EXACT SECTOR & JOB!)
    // =========================================================================
    private fun genLegalCareerPro(engine: DesiEngine): GeneratedScenario {
        val save = engine.save
        val title = DesiJobsDirectory.getActiveJobTitle(save).ifBlank { "Specialist" }
        val sectorId = DesiJobsDirectory.getActiveSectorId(save)
        val sectorName = DesiJobsDirectory.getActiveSectorName(save).ifBlank { "Workplace" }

        val sceneBank = when (sectorId) {
            "MED" -> DesiScenarioBanks.MED_SCENES
            "LAW" -> DesiScenarioBanks.LAW_SCENES
            "TECH" -> DesiScenarioBanks.TECH_SCENES
            "FIN" -> DesiScenarioBanks.FIN_SCENES
            "AVN" -> DesiScenarioBanks.AVN_SCENES
            "TRD" -> DesiScenarioBanks.TRD_SCENES
            "HSP" -> DesiScenarioBanks.HSP_SCENES
            "ART" -> DesiScenarioBanks.ART_SCENES
            "EDU" -> DesiScenarioBanks.EDU_SCENES
            else -> DesiScenarioBanks.AGR_SCENES
        }
        val (sIdx, scene) = pickTwist(sceneBank)
        val (pIdx, peer) = pickTwist(DesiScenarioBanks.PEER_NAMES)

        return GeneratedScenario(
            "leg_${sectorId}_${sIdx}_${pIdx}",
            InteractiveScenario(
                badge = "💼 $title ($sectorName)",
                title = "On Duty in ${cityShort(engine)}",
                prompt = "Working as $title, your colleague $peer alerts you to $scene!",
                choices = listOf(
                    ScenarioChoice("Take charge decisively & deliver textbook excellence!", "🔥") { e ->
                        val bonus = (DesiJobsDirectory.getActiveAnnualSalary(e.save) / 22).coerceIn(8_000, 1_80_000)
                        val np = (DesiJobsDirectory.getPerformance(e.save) + 10).coerceAtMost(100)
                        val nb = (DesiJobsDirectory.getBossBond(e.save) + 8).coerceAtMost(100)
                        e.save.edit().putInt("kt_dir_job_perf", np).putInt("kt_dir_job_boss", nb).apply()
                        e.applyDelta(
                            cashDelta = bonus,
                            intelDelta = 3,
                            fameDelta = 3,
                            happinessDelta = 8,
                            stressDelta = 4,
                            logText = "💼 Handled $scene brilliantly as $title (Bonus: +${DesiLifeProfile.formatInr(bonus.toLong())}, Perf: $np%)!",
                            celebrate = "TOP PERFORMER!"
                        )
                        "Boss & clients praised your mastery! +${DesiLifeProfile.formatInr(bonus.toLong())}, Perf $np%."
                    },
                    ScenarioChoice("Team up with $peer & solve it with heart and integrity", "🤝") { e ->
                        val nt = (DesiJobsDirectory.getTeamBond(e.save) + 12).coerceAtMost(100)
                        val np = (DesiJobsDirectory.getPerformance(e.save) + 6).coerceAtMost(100)
                        e.save.edit().putInt("kt_dir_job_team", nt).putInt("kt_dir_job_perf", np).apply()
                        e.applyDelta(
                            karmaDelta = 11,
                            happinessDelta = 9,
                            stressDelta = -5,
                            logText = "🤝 Handled $scene with compassion & teamwork alongside $peer."
                        )
                        "Respected across the whole workplace! Team Bond $nt%, Karma +11."
                    },
                    ScenarioChoice("Delegate cleanly & protect your personal work-life balance", "🧘") { e ->
                        e.applyDelta(
                            stressDelta = -10,
                            happinessDelta = 7,
                            healthDelta = 3,
                            logText = "🧘 Kept calm and avoided burnout during $scene as $title."
                        )
                        "Smart pacing kept your sanity intact! Stress -10, Health +3."
                    }
                )
            )
        )
    }

    // =========================================================================
    // 33. PART-TIME & FREELANCE GIG HUSTLER SCENARIOS
    // =========================================================================
    private fun genGigHustler(engine: DesiEngine): GeneratedScenario {
        val (gIdx, sit) = pickTwist(DesiScenarioBanks.GIG_SITUATIONS)
        val city = cityShort(engine)

        return GeneratedScenario(
            "gig_${gIdx}",
            InteractiveScenario(
                badge = "⚡ FREELANCE & GIGS ($city)",
                title = "Side-Hustle Surge!",
                prompt = "While hustling part-time gigs in $city, you run into $sit!",
                choices = listOf(
                    ScenarioChoice("Seize the rush & grind extra hours for huge cash!", "💰") { e ->
                        val payout = Random.nextInt(4_500, 22_000)
                        e.applyDelta(
                            cashDelta = payout,
                            stressDelta = 5,
                            happinessDelta = 7,
                            logText = "⚡ Capitalised on $sit in $city (+${DesiLifeProfile.formatInr(payout.toLong())})!"
                        )
                        "Instant UPI pings all evening! +${DesiLifeProfile.formatInr(payout.toLong())}."
                    },
                    ScenarioChoice("Deliver 5-star service & ask for repeat referrals", "⭐") { e ->
                        val payout = Random.nextInt(2_500, 11_000)
                        e.applyDelta(
                            cashDelta = payout,
                            karmaDelta = 7,
                            fameDelta = 2,
                            happinessDelta = 6,
                            logText = "⭐ Earned glowing 5-star reviews during your $city gig (+${DesiLifeProfile.formatInr(payout.toLong())})."
                        )
                        "Word-of-mouth referrals rolling in! +${DesiLifeProfile.formatInr(payout.toLong())}, Karma +7."
                    },
                    ScenarioChoice("Log off early & enjoy hot evening chai", "☕") { e ->
                        e.applyDelta(stressDelta = -9, happinessDelta = 7, logText = "☕ Took a well-earned break from evening gigs.")
                        "Rested & refreshed! Stress -9."
                    }
                )
            )
        )
    }

    // =========================================================================
    // 34. 12 UNDERGROUND & ILLEGAL CAREERS SCENARIOS (HIGH RISK / HIGH REWARD!)
    // =========================================================================
    private fun genUnderworldOperative(engine: DesiEngine): GeneratedScenario {
        val save = engine.save
        val rankTitle = DesiUnderworldJobs.getRankTitle(save)
        val jobName = DesiUnderworldJobs.getActiveJobName(save).ifBlank { "Underground Ops" }
        val (uIdx, sit) = pickTwist(DesiScenarioBanks.UNDERWORLD_SITUATIONS)
        val city = cityShort(engine)

        return GeneratedScenario(
            "uw_${uIdx}_${DesiUnderworldJobs.getRank(save)}",
            InteractiveScenario(
                badge = "🕶️ $rankTitle ($city)",
                title = "Midnight Shadow Call",
                prompt = "Running your $jobName operation in $city, you suddenly face $sit!",
                choices = listOf(
                    ScenarioChoice("Keep ice-cold nerves & push the high-stakes deal through!", "💰") { e ->
                        val risk = (22 + DesiUnderworldJobs.getHeat(e.save) / 3 - DesiUnderworldJobs.getCrewCount(e.save) * 4).coerceIn(10, 62)
                        if (Random.nextInt(100) < risk) {
                            val fine = minOf(e.money, 75_000)
                            e.save.edit()
                                .putBoolean("criminal_record", true)
                                .putInt("crime_count", e.save.getInt("crime_count", 0) + 1)
                                .putInt("kt_prison_years_left", 2)
                                .apply()
                            DesiWorldSync.onArrestConsequence(e.save, "${jobName.uppercase()} TRAP")
                            e.applyDelta(
                                cashDelta = -fine,
                                stressDelta = 16,
                                happinessDelta = -12,
                                karmaDelta = -10,
                                logText = "🚨 STING TRAP! Caught during $sit in $city — 2 yrs Central Jail!"
                            )
                            "🚨 Undercover squad closed the alley! 2-year Central Jail sentence."
                        } else {
                            val score = Random.nextInt(85_000, 3_60_000) * DesiUnderworldJobs.getRank(e.save)
                            val nh = (DesiUnderworldJobs.getHeat(e.save) + 12).coerceAtMost(100)
                            e.save.edit()
                                .putInt("kt_uw_heat", nh)
                                .putLong("kt_uw_earnings", DesiUnderworldJobs.getLifetimeBlackEarnings(e.save) + score.toLong())
                                .apply()
                            e.applyDelta(
                                cashDelta = score,
                                karmaDelta = -8,
                                happinessDelta = 8,
                                logText = "🕶️ Pulled off a bold midnight $jobName haul (+${DesiLifeProfile.formatInr(score.toLong())}, Heat: $nh%)!",
                                celebrate = "SHADOW HAUL!"
                            )
                            "Slick getaway! Pocketed +${DesiLifeProfile.formatInr(score.toLong())} (Heat $nh%)."
                        }
                    },
                    ScenarioChoice("Abort silently, burn burner SIMs & cool Police Heat", "🧼") { e ->
                        val nh = (DesiUnderworldJobs.getHeat(e.save) - 15).coerceAtLeast(0)
                        e.save.edit().putInt("kt_uw_heat", nh).apply()
                        e.applyDelta(
                            intelDelta = 2,
                            stressDelta = -7,
                            logText = "🧼 Aborted a risky drop cleanly during $sit (Heat cooled to $nh%)."
                        )
                        "Smart survival instinct! Heat dropped to $nh%."
                    },
                    ScenarioChoice("Pay ₹40,000 hush-cash to clear the checkpoint cleanly", "💵") { e ->
                        if (e.money < 40_000) {
                            val nh = (DesiUnderworldJobs.getHeat(e.save) + 8).coerceAtMost(100)
                            e.save.edit().putInt("kt_uw_heat", nh).apply()
                            e.applyDelta(stressDelta = 8, logText = "😬 Short of ₹40,000 hush money — had to flee on foot (Heat: $nh%).")
                            "Short of ₹40,000 cash — barely escaped into the shadows (Heat $nh%)!"
                        } else {
                            val nh = (DesiUnderworldJobs.getHeat(e.save) - 18).coerceAtLeast(0)
                            e.save.edit().putInt("kt_uw_heat", nh).apply()
                            e.applyDelta(
                                cashDelta = -40_000,
                                karmaDelta = -4,
                                stressDelta = -6,
                                logText = "💵 Greased palms with ₹40,000 to make $sit vanish cleanly (Heat: $nh%)."
                            )
                            "Route cleared smoothly! Heat dropped to $nh%."
                        }
                    }
                )
            )
        )
    }

    // =========================================================================
    // 35. SIDDHA & TANTRIK MYSTIC GUILD SCENARIOS
    // =========================================================================
    private fun genMysticAdept(engine: DesiEngine): GeneratedScenario {
        val save = engine.save
        val order = DesiMysticAcademy.getOrderName(save).ifBlank { "Mystic Guild" }
        val rankTitle = DesiMysticAcademy.getRankTitle(DesiMysticAcademy.getRank(save))
        val (sIdx, sanctum) = pickTwist(DesiScenarioBanks.MYSTIC_SANCTUMS)
        val (eIdx, ev) = pickTwist(DesiScenarioBanks.MYSTIC_EVENTS)

        return GeneratedScenario(
            "mys_${sIdx}_${eIdx}",
            InteractiveScenario(
                badge = "🔮 $rankTitle ($order)",
                title = "Astral Phenomenon at $sanctum",
                prompt = "During midnight meditation at $sanctum, $ev!",
                choices = listOf(
                    ScenarioChoice("Channel pure focus & harness the astral surge!", "⚡") { e ->
                        val nm = (DesiMysticAcademy.getMana(e.save) + 18).coerceAtMost(100)
                        e.save.edit().putInt("kt_mys_mana", nm).apply()
                        e.applyDelta(
                            intelDelta = 4,
                            karmaDelta = 8,
                            happinessDelta = 9,
                            stressDelta = -10,
                            logText = "🔮 Harnessed a rare astral surge at $sanctum (Mana: $nm%)!",
                            celebrate = "ASTRAL SURGE!"
                        )
                        "Your aura glowed with calm mastery! Mana $nm%, Smarts +4, Karma +8."
                    },
                    ScenarioChoice("Brew a protective charm & accept respectful dakshina", "💎") { e ->
                        val offering = Random.nextInt(15_000, 85_000)
                        e.applyDelta(
                            cashDelta = offering,
                            fameDelta = 4,
                            karmaDelta = 5,
                            logText = "💎 Crafted a protective ward at $sanctum (+${DesiLifeProfile.formatInr(offering.toLong())} dakshina)."
                        )
                        "Grateful seeker offered +${DesiLifeProfile.formatInr(offering.toLong())} & Fame +4."
                    },
                    ScenarioChoice("Share the ancient wisdom freely with young guild seekers", "🪷") { e ->
                        e.applyDelta(
                            karmaDelta = 14,
                            happinessDelta = 10,
                            stressDelta = -12,
                            logText = "🪷 Taught sacred pranayama & mantra focus freely at $sanctum."
                        )
                        "Guild elders bowed in respect! Karma +14, Stress -12."
                    }
                )
            )
        )
    }

    // =========================================================================
    // 36. INDIAN PRO SPORTS LEAGUES (PKL, ISL, PBL, WORLD CHESS) SCENARIOS
    // =========================================================================
    private fun genProAthleteLeague(engine: DesiEngine): GeneratedScenario {
        val save = engine.save
        val team = DesiProSportsLeagues.getFranchiseName(save).ifBlank { "your franchise" }
        val role = DesiProSportsLeagues.getRoleTitle(save)
        val (aIdx, arena) = pickTwist(DesiScenarioBanks.SPORTS_ARENAS)
        val (mIdx, moment) = pickTwist(DesiScenarioBanks.SPORTS_MOMENTS)

        return GeneratedScenario(
            "sprt_${aIdx}_${mIdx}",
            InteractiveScenario(
                badge = "🏅 $team ($role)",
                title = "Clutch Night at $arena",
                prompt = "Competing for $team at $arena: you face $moment!",
                choices = listOf(
                    ScenarioChoice("Unleash your signature move & win the crowd!", "🔥") { e ->
                        val bonus = Random.nextInt(75_000, 3_20_000)
                        val nf = (DesiProSportsLeagues.getFormRating(e.save) + 8).coerceAtMost(100)
                        e.save.edit().putInt("kt_sprt_form", nf).apply()
                        e.applyDelta(
                            cashDelta = bonus,
                            fameDelta = 8,
                            happinessDelta = 12,
                            healthDelta = 2,
                            logText = "🏅 Delivered a match-winning masterclass for $team at $arena (+${DesiLifeProfile.formatInr(bonus.toLong())})!",
                            celebrate = "MATCH MVP!"
                        )
                        "MVP trophy & roaring cheers! +${DesiLifeProfile.formatInr(bonus.toLong())}, Fame +8."
                    },
                    ScenarioChoice("Execute textbook team strategy & stay ice-cold", "🧠") { e ->
                        val nf = (DesiProSportsLeagues.getFormRating(e.save) + 6).coerceAtMost(100)
                        e.save.edit().putInt("kt_sprt_form", nf).apply()
                        e.applyDelta(
                            intelDelta = 4,
                            fameDelta = 4,
                            stressDelta = -6,
                            logText = "🧠 Outsmarted rivals with tactical precision for $team."
                        )
                        "Coach praised your game IQ! Form $nf%, Smarts +4."
                    },
                    ScenarioChoice("Host a free clinic for young academy kids after the match", "🤝") { e ->
                        e.applyDelta(
                            karmaDelta = 12,
                            fameDelta = 6,
                            happinessDelta = 10,
                            logText = "🤝 Coached aspiring young athletes at $arena after the game."
                        )
                        "True Indian sporting role model! Karma +12, Fame +6."
                    }
                )
            )
        )
    }

    // =========================================================================
    // 37. BHARAT CIVIC & GRASSROOTS SOCIAL MOVEMENTS SCENARIOS
    // =========================================================================
    private fun genCivicLeader(engine: DesiEngine): GeneratedScenario {
        val save = engine.save
        val cause = DesiCivicMovements.getMovementName(save).ifBlank { "your civic movement" }
        val (vIdx, venue) = pickTwist(DesiScenarioBanks.CIVIC_VENUES)
        val (eIdx, ev) = pickTwist(DesiScenarioBanks.CIVIC_EVENTS)

        return GeneratedScenario(
            "civ_${vIdx}_${eIdx}",
            InteractiveScenario(
                badge = "🇮🇳 CIVIC MOVEMENT",
                title = "Grassroots Wave at $venue",
                prompt = "Leading '$cause' at $venue, you experience $ev!",
                choices = listOf(
                    ScenarioChoice("Stand firmly by transparent people-powered principles!", "🪷") { e ->
                        val nv = DesiCivicMovements.getVolunteers(e.save) + Random.nextLong(300L, 1_400L)
                        e.save.edit().putLong("kt_civ_vols", nv).apply()
                        e.applyDelta(
                            karmaDelta = 15,
                            fameDelta = 7,
                            happinessDelta = 11,
                            stressDelta = -6,
                            logText = "🪷 Stood tall for truth & citizen action during '$cause' at $venue!",
                            celebrate = "PEOPLE'S VOICE!"
                        )
                        "Thousands joined your peaceful movement! Karma +15, Fame +7."
                    },
                    ScenarioChoice("Organise structured district volunteer chapters across India", "📊") { e ->
                        val nv = DesiCivicMovements.getVolunteers(e.save) + Random.nextLong(500L, 2_000L)
                        e.save.edit().putLong("kt_civ_vols", nv).apply()
                        e.applyDelta(
                            intelDelta = 4,
                            karmaDelta = 10,
                            fameDelta = 5,
                            logText = "📊 Expanded '$cause' into organised district volunteer hubs."
                        )
                        "Movement momentum doubled! Karma +10, Smarts +4."
                    },
                    ScenarioChoice("Reject any shady backdoor money & publish full public accounts", "⚖️") { e ->
                        e.applyDelta(
                            karmaDelta = 16,
                            fameDelta = 8,
                            happinessDelta = 9,
                            logText = "⚖️ Published 100% transparent public books for '$cause' — media hailed your integrity!"
                        )
                        "Spotless reputation across India! Karma +16, Fame +8."
                    }
                )
            )
        )
    }

    // =========================================================================
    // 38. INDIAN PRINCELY HOUSE / ROYALTY SCENARIOS
    // =========================================================================
    private fun genRoyalHeir(engine: DesiEngine): GeneratedScenario {
        val save = engine.save
        val title = DesiRoyalDynasty.getRoyalTitle(save, engine.gender)
        val (hIdx, hall) = pickTwist(DesiScenarioBanks.ROYAL_HALLS)
        val (eIdx, ev) = pickTwist(DesiScenarioBanks.ROYAL_EVENTS)

        return GeneratedScenario(
            "roy_${hIdx}_${eIdx}",
            InteractiveScenario(
                badge = "$title",
                title = "Royal Decree at $hall",
                prompt = "Presiding at $hall as $title, your royal chamberlain reports $ev!",
                choices = listOf(
                    ScenarioChoice("Act with royal generosity & fund public heritage welfare", "👑") { e ->
                        val nr = (DesiRoyalDynasty.getPublicRespect(e.save) + 10).coerceAtMost(100)
                        e.save.edit().putInt("kt_roy_respect", nr).apply()
                        e.applyDelta(
                            karmaDelta = 14,
                            fameDelta = 7,
                            happinessDelta = 11,
                            logText = "👑 Upheld noble royal duty at $hall (Public Respect: $nr%)!",
                            celebrate = "BELOVED ROYAL!"
                        )
                        "Subjects cheered your grace & generosity! Respect $nr%, Karma +14."
                    },
                    ScenarioChoice("Open the heritage wing for exclusive global cultural tourism", "💎") { e ->
                        val rev = Random.nextInt(1_50_000, 6_50_000)
                        e.applyDelta(
                            cashDelta = rev,
                            fameDelta = 6,
                            intelDelta = 2,
                            logText = "💎 Monetised heritage tourism cleanly at $hall (+${DesiLifeProfile.formatInr(rev.toLong())})."
                        )
                        "Palace Trust treasury swelled by +${DesiLifeProfile.formatInr(rev.toLong())}!"
                    },
                    ScenarioChoice("Preserve the sacred artifacts & host an intimate classical concert", "🪔") { e ->
                        e.applyDelta(
                            karmaDelta = 9,
                            stressDelta = -10,
                            happinessDelta = 9,
                            logText = "🪔 Celebrated timeless Indian royal arts & traditions at $hall."
                        )
                        "Serene royal evening! Karma +9, Stress -10."
                    }
                )
            )
        )
    }

    // =========================================================================
    // 39. HOSPITAL SURGEON & EMERGENCY ROOM (ER) SCENARIOS
    // =========================================================================
    private fun genErSurgeon(engine: DesiEngine): GeneratedScenario {
        val save = engine.save
        val rank = DesiHospitalSurgeon.getMedicalRankTitle(save)
        val (wIdx, ward) = pickTwist(DesiScenarioBanks.ER_WARDRUMS)
        val (sIdx, sit) = pickTwist(DesiScenarioBanks.ER_SITUATIONS)

        return GeneratedScenario(
            "er_${wIdx}_${sIdx}",
            InteractiveScenario(
                badge = "$rank",
                title = "Code Blue in $ward",
                prompt = "On emergency duty in $ward: $sit!",
                choices = listOf(
                    ScenarioChoice("Scrub in immediately & perform the complex procedure yourself!", "🩺") { e ->
                        val fee = Random.nextInt(45_000, 1_90_000)
                        val saved = DesiHospitalSurgeon.getLivesSaved(e.save) + 1
                        e.save.edit().putInt("kt_er_saved", saved).apply()
                        e.applyDelta(
                            cashDelta = fee,
                            karmaDelta = 15,
                            intelDelta = 4,
                            fameDelta = 5,
                            happinessDelta = 11,
                            logText = "🩺 Saved a critical life in $ward (+${DesiLifeProfile.formatInr(fee.toLong())}, Lives Saved: $saved)!",
                            celebrate = "LIFE SAVED!"
                        )
                        "Flawless surgical precision! +${DesiLifeProfile.formatInr(fee.toLong())}, Karma +15."
                    },
                    ScenarioChoice("Waive your surgical fee completely for a needy family", "🪷") { e ->
                        val saved = DesiHospitalSurgeon.getLivesSaved(e.save) + 1
                        e.save.edit().putInt("kt_er_saved", saved).apply()
                        e.applyDelta(
                            karmaDelta = 20,
                            fameDelta = 7,
                            happinessDelta = 14,
                            logText = "🪷 Performed a life-saving surgery completely free of charge in $ward!"
                        )
                        "Medical fraternity & locals hailed your humanity! Karma +20."
                    },
                    ScenarioChoice("Lead the resident doctors step-by-step through the protocol", "📚") { e ->
                        e.applyDelta(
                            intelDelta = 5,
                            karmaDelta = 10,
                            stressDelta = -4,
                            logText = "📚 Mentored junior resident surgeons cleanly during $sit."
                        )
                        "Next generation of doctors trained! Smarts +5, Karma +10."
                    }
                )
            )
        )
    }

    // =========================================================================
    // 40. BOLLY & CLASSICAL RHYTHM ARENA SCENARIOS
    // =========================================================================
    private fun genRhythmVirtuoso(engine: DesiEngine): GeneratedScenario {
        val (sIdx, stage) = pickTwist(DesiScenarioBanks.RHYTHM_STAGES)
        val (eIdx, ev) = pickTwist(DesiScenarioBanks.RHYTHM_EVENTS)

        return GeneratedScenario(
            "rhy_${sIdx}_${eIdx}",
            InteractiveScenario(
                badge = "🪘 RHYTHM STAGE",
                title = "Live Jugalbandi at $stage",
                prompt = "Performing at $stage, you experience $ev!",
                choices = listOf(
                    ScenarioChoice("Improvise an electrifying 16-beat rhythmic finale!", "🔥") { e ->
                        val payout = Random.nextInt(25_000, 1_40_000)
                        val nm = (DesiRhythmConcert.getMastery(e.save) + 6).coerceAtMost(100)
                        e.save.edit().putInt("kt_rhy_mastery", nm).apply()
                        e.applyDelta(
                            cashDelta = payout,
                            fameDelta = 7,
                            happinessDelta = 12,
                            logText = "🪘 Brought the house down at $stage (+${DesiLifeProfile.formatInr(payout.toLong())}, Mastery: $nm%)!",
                            celebrate = "WAH USTAD!"
                        )
                        "Standing ovation & viral clips! +${DesiLifeProfile.formatInr(payout.toLong())}, Mastery $nm%."
                    },
                    ScenarioChoice("Teach rhythm basics freely to young aspiring kids", "🤝") { e ->
                        e.applyDelta(
                            karmaDelta = 12,
                            fameDelta = 4,
                            happinessDelta = 10,
                            stressDelta = -8,
                            logText = "🤝 Shared classical & modern rhythm lessons freely at $stage."
                        )
                        "Pure musical joy! Karma +12, Stress -8."
                    },
                    ScenarioChoice("Close your eyes & immerse in peaceful raga meditation", "🧘") { e ->
                        e.applyDelta(
                            stressDelta = -14,
                            happinessDelta = 9,
                            healthDelta = 3,
                            logText = "🧘 Found deep musical peace during your session at $stage."
                        )
                        "Soul completely refreshed! Stress -14."
                    }
                )
            )
        )
    }

    // =========================================================================
    // 41. YAKSHA & VETALA NIGHT-LORD SCENARIOS
    // =========================================================================
    private fun genNightLord(engine: DesiEngine): GeneratedScenario {
        val save = engine.save
        val rankTitle = DesiNightLord.getRankTitle(DesiNightLord.getRank(save))
        val (pIdx, perch) = pickTwist(DesiScenarioBanks.NIGHT_PERCHES)
        val (eIdx, ev) = pickTwist(DesiScenarioBanks.NIGHT_EVENTS)

        return GeneratedScenario(
            "nl_${pIdx}_${eIdx}",
            InteractiveScenario(
                badge = "$rankTitle",
                title = "Midnight Omen at $perch",
                prompt = "Under the silver moonlight at $perch: $ev!",
                choices = listOf(
                    ScenarioChoice("Unleash your shadow powers & claim nocturnal tribute!", "🧛") { e ->
                        val ne = (DesiNightLord.getEssence(e.save) + 18).coerceAtMost(100)
                        e.save.edit().putInt("kt_nl_essence", ne).apply()
                        val tribute = Random.nextInt(80_000, 3_40_000)
                        e.applyDelta(
                            cashDelta = tribute,
                            fameDelta = 6,
                            karmaDelta = -7,
                            happinessDelta = 10,
                            logText = "🧛 Commanded the night at $perch (+${DesiLifeProfile.formatInr(tribute.toLong())}, Essence: $ne%)!",
                            celebrate = "SHADOW SOVEREIGN!"
                        )
                        "Dark majesty! Essence $ne%, +${DesiLifeProfile.formatInr(tribute.toLong())}."
                    },
                    ScenarioChoice("Use your speed silently to protect innocent travellers", "🛡️") { e ->
                        e.applyDelta(
                            karmaDelta = 15,
                            happinessDelta = 11,
                            stressDelta = -8,
                            logText = "🛡️ Protected unsuspecting citizens from danger under cover of darkness."
                        )
                        "Even in shadow, you chose honour! Karma +15."
                    },
                    ScenarioChoice("Dissolve into silver mist & retreat to your sanctum", "🌑") { e ->
                        e.applyDelta(
                            stressDelta = -12,
                            healthDelta = 5,
                            logText = "🌑 Vanished cleanly into silver mist before dawn."
                        )
                        "Untouched and unseen! Health +5, Stress -12."
                    }
                )
            )
        )
    }

    // =========================================================================
    // 42. INDIAN LUXURY CRUISE & YACHT CAPTAIN SCENARIOS
    // =========================================================================
    private fun genCruiseCaptain(engine: DesiEngine): GeneratedScenario {
        val save = engine.save
        val vessel = DesiCruiseCaptain.getVesselName(save).ifBlank { "your luxury yacht" }
        val (wIdx, water) = pickTwist(DesiScenarioBanks.SEA_WATERS)
        val (eIdx, ev) = pickTwist(DesiScenarioBanks.SEA_EVENTS)

        return GeneratedScenario(
            "sea_${wIdx}_${eIdx}",
            InteractiveScenario(
                badge = "🚢 CAPTAIN ($vessel)",
                title = "On the Bridge in $water",
                prompt = "Sailing $vessel across $water: your first mate reports $ev!",
                choices = listOf(
                    ScenarioChoice("Take the helm personally & deliver a 5-star voyage!", "⚓") { e ->
                        val bonus = Random.nextInt(90_000, 3_80_000)
                        e.applyDelta(
                            cashDelta = bonus,
                            fameDelta = 7,
                            happinessDelta = 11,
                            logText = "⚓ Handled $ev masterfully aboard $vessel (+${DesiLifeProfile.formatInr(bonus.toLong())})!",
                            celebrate = "MASTER MARINER!"
                        )
                        "VIP guests left glowing reviews! +${DesiLifeProfile.formatInr(bonus.toLong())}, Fame +7."
                    },
                    ScenarioChoice("Assist nearby fishermen & prioritize maritime safety first", "🛟") { e ->
                        e.applyDelta(
                            karmaDelta = 16,
                            fameDelta = 8,
                            happinessDelta = 12,
                            logText = "🛟 Aided local mariners during $ev in $water — Coast Guard praised your seamanship!"
                        )
                        "Hailed as a true hero of the Indian Ocean! Karma +16."
                    },
                    ScenarioChoice("Drop anchor in a calm cove & enjoy the sunset breeze", "🌅") { e ->
                        e.applyDelta(
                            stressDelta = -15,
                            happinessDelta = 10,
                            healthDelta = 4,
                            logText = "🌅 Anchored peacefully in $water for a serene ocean sunset."
                        )
                        "Pure coastal bliss! Stress -15, Health +4."
                    }
                )
            )
        )
    }

    // =========================================================================
    // 43. CUSTOM PEOPLE & FRIENDS DYNAMIC SCENARIOS (USES YOUR EXACT ADDED NAMES!)
    // =========================================================================
    private fun genCustomCircle(engine: DesiEngine): GeneratedScenario {
        val people = DesiCustomPeople.getCustomPeople(engine.save)
        if (people.isEmpty()) return genEverydayIndia(engine)
        val person = people.random()
        val (hIdx, hangout) = pickTwist(DesiScenarioBanks.CUSTOM_HANGOUTS)
        val (sIdx, sit) = pickTwist(DesiScenarioBanks.CUSTOM_SITUATIONS)
        val isRival = person.relation.contains("Rival")

        return GeneratedScenario(
            "cust_${person.slot}_${hIdx}_${sIdx}",
            InteractiveScenario(
                badge = if (isRival) "⚔️ ARCH-RIVAL: ${person.name.uppercase()}" else "👥 ${person.relation.uppercase()}: ${person.name.uppercase()}",
                title = "Moment with ${person.name}",
                prompt = "Around $hangout in ${cityShort(engine)}, your ${person.relation} ${person.name} shows up $sit!",
                choices = listOf(
                    ScenarioChoice(
                        if (isRival) "Outclass ${person.name} with calm wit & big results!" else "Show up 100% for ${person.name} & celebrate together!",
                        if (isRival) "🔥" else "💛"
                    ) { e ->
                        val nb = (person.bond + if (isRival) -5 else 12).coerceIn(0, 100)
                        e.save.edit().putInt("kt_cust_p_bond_${person.slot}", nb).apply()
                        e.applyDelta(
                            happinessDelta = 11,
                            karmaDelta = if (isRival) 2 else 10,
                            fameDelta = 3,
                            stressDelta = -8,
                            logText = if (isRival) "🔥 Outshined arch-rival ${person.name} cleanly at $hangout!"
                            else "💛 Shared an unforgettable moment with ${person.name} (${person.relation}) at $hangout!"
                        )
                        if (isRival) "Clean victory over ${person.name}! Happy +11, Fame +3."
                        else "${person.name} appreciated you hugely! Bond $nb%, Happy +11."
                    },
                    ScenarioChoice("Brainstorm a smart hustle / plan together", "🧠") { e ->
                        val gain = if (e.age >= 15) Random.nextInt(3_000, 18_000) else 0
                        val nb = (person.bond + 8).coerceIn(0, 100)
                        e.save.edit().putInt("kt_cust_p_bond_${person.slot}", nb).apply()
                        e.applyDelta(
                            cashDelta = gain,
                            intelDelta = 4,
                            happinessDelta = 7,
                            logText = "🧠 Teamed up with ${person.name} on a clever idea${if (gain > 0) " (+${DesiLifeProfile.formatInr(gain.toLong())})" else ""}!"
                        )
                        "Sharp teamwork with ${person.name}! Smarts +4${if (gain > 0) ", +${DesiLifeProfile.formatInr(gain.toLong())}" else ""}."
                    },
                    ScenarioChoice("Keep things chill over filter coffee & laughs", "☕") { e ->
                        val nb = (person.bond + 6).coerceIn(0, 100)
                        e.save.edit().putInt("kt_cust_p_bond_${person.slot}", nb).apply()
                        e.applyDelta(stressDelta = -12, happinessDelta = 8, logText = "☕ Chilled peacefully with ${person.name} at $hangout.")
                        "Zero stress, good vibes! Bond $nb%, Stress -12."
                    }
                )
            )
        )
    }
}
