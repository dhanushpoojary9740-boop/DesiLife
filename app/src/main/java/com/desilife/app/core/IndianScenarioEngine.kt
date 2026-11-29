package com.desilife.app.core

import com.desilife.app.engine.DesiLifeProfile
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

    fun pickScenarioForAge(engine: DesiEngine): InteractiveScenario? {
        if (engine.age < 5) return null

        // 25% chance of an iconic Indian festival or cultural season event!
        if (Random.nextInt(100) < 25) {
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
                    val cost = minOf(e.money, 3000)
                    e.applyDelta(cashDelta = -cost, happinessDelta = 10, karmaDelta = 14, stressDelta = -8,
                        logText = "🪷 Shared Diwali sweets and clothes with children in need.")
                    "Deep peace and blessings! Karma +14, Stress -8."
                }
            )
        ),
        InteractiveScenario(
            badge = "🏏 IPL FEVER",
            title = "IPL Final Night",
            prompt = "It is the last over of the IPL Final! Your friends are glued to the big screen at a packed café.",
            choices = listOf(
                ScenarioChoice("Cheer live with friends & treat everyone (₹2,000)", "🎉") { e ->
                    val cost = minOf(e.money, 2000)
                    e.applyDelta(cashDelta = -cost, happinessDelta = 10, stressDelta = -6,
                        logText = "🏏 Watched an unforgettable IPL Final thriller with friends!")
                    "Last-ball six! Unforgettable night. Happiness +10, Stress -6."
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
                    val cost = minOf(e.money, 4000)
                    e.applyDelta(cashDelta = -cost, healthDelta = 11, stressDelta = -12, happinessDelta = 5,
                        logText = "🧘 Completed preventive health checkup and started daily yoga.")
                    "Doctor gave a thumbs-up! Health +11, Stress -12."
                },
                ScenarioChoice("Ignore it — 'I'm totally fine!'", "🤷") { e ->
                    e.applyDelta(healthDelta = -5, stressDelta = 5,
                        logText = "🤷 Skipped annual health checkup due to busy schedule.")
                    "Stress crept up a bit. Health -5."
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
                    val cost = minOf(e.money, 25000)
                    e.applyDelta(cashDelta = -cost, karmaDelta = 18, happinessDelta = 12, fameDelta = 4,
                        logText = "🎓 Sponsored local student scholarships in your hometown!", celebrate = "Legacy Blessing!")
                    "Countless blessings and respect! Karma +18, Fame +4."
                }
            )
        )
    )
}
