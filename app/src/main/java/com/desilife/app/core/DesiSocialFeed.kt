package com.desilife.app.core

import android.app.Activity
import com.desilife.app.engine.DesiLifeProfile
import com.desilife.app.ui.DesiLiveHubAction
import com.desilife.app.ui.DesiLiveStatPill
import com.desilife.app.ui.DesiSoundFX
import com.desilife.app.ui.DesiTheme
import kotlin.math.roundToLong
import kotlin.random.Random

object DesiSocialFeed {

    private data class FeedPost(
        val id: String,
        val handle: String,
        val emoji: String,
        val body: String,
        val likes: Int,
        val actionLabel: String,
        val isHater: Boolean = false
    )

    private fun getTotalFollowers(engine: DesiEngine): Long {
        val save = engine.save
        return listOf("Instagram", "YouTube", "X").sumOf {
            save.getLong("kt_followers_$it", 0L).coerceAtLeast(0L)
        }
    }

    private fun addFollowers(engine: DesiEngine, delta: Long) {
        val save = engine.save
        val cur = save.getLong("kt_followers_Instagram", 0L).coerceAtLeast(0L)
        save.edit().putLong("kt_followers_Instagram", (cur + delta).coerceAtLeast(0L)).apply()
    }

    private fun buildDynamicPosts(engine: DesiEngine): List<FeedPost> {
        val posts = mutableListOf<FeedPost>()
        val name = engine.playerName
        val handleName = name.lowercase().replace(" ", "_")
        val nw = engine.getNetWorth()
        val fame = engine.getFame()

        if (DesiStartupTank.hasStartup(engine.save)) {
            val stName = DesiStartupTank.getStartupName(engine.save)
            val valStr = DesiStartupTank.formatValuation(DesiStartupTank.getValuationLakhs(engine.save))
            posts.add(
                FeedPost(
                    "startup", "@StartupBharat", "🦄",
                    "BREAKING: @$handleName's startup '$stName' hits $valStr valuation! Bengaluru VCs are calling it the next big disruptor.",
                    Random.nextInt(4200, 48000),
                    "🔥 Quote-Tweet & Hype ($stName)"
                )
            )
        }

        if (DesiCinemaStudio.getActorTier(engine) >= 1) {
            val bestTitle = engine.save.getString("kt_cinema_best_title", "their debut") ?: "their debut"
            posts.add(
                FeedPost(
                    "cinema", "@DesiBoxOfficeLive", "🎬",
                    "Fans outside theatres are pouring milk on cutouts of @$handleName after '$bestTitle'! Pure mass hysteria!",
                    Random.nextInt(9500, 95000),
                    "❤️ Thank Fans & Drop BTS Reel"
                )
            )
        }

        if (DesiCricketCareer.getLevel(engine) >= 2) {
            val team = DesiCricketCareer.getTeamName(engine)
            posts.add(
                FeedPost(
                    "cricket", "@CricketAddaIN", "🏏",
                    "What a clutch player! @$handleName is carrying $team in pressure overs this season. National selectors watching closely!",
                    Random.nextInt(6000, 62000),
                    "🏏 Reply 'Ee Sala Cup Namde!'"
                )
            )
        }

        if (DesiLuxuryGarage.getOwnedCount(engine.save) > 0) {
            posts.add(
                FeedPost(
                    "luxury", "@PaparazziMumbai", "🏎️",
                    "SPOTTED! @$handleName pulling up in luxury style worth ${DesiLifeProfile.formatInr(DesiLuxuryGarage.getTotalLuxuryValueInr(engine.save))}! Absolute royal aura!",
                    Random.nextInt(3200, 38000),
                    "📸 Repost to DesiGram Story"
                )
            )
        }

        if (DesiSpaceAgency.getRank(engine.save) >= 1) {
            posts.add(
                FeedPost(
                    "isro", "@ISROFansBharat", "🛰️",
                    "Goosebumps! @$handleName (${DesiSpaceAgency.getRankTitle(DesiSpaceAgency.getRank(engine.save))}) is making every Indian proud at Sriharikota!",
                    Random.nextInt(12000, 95000),
                    "🇮🇳 Reply 'Jai Hind, Jai Vigyan!'"
                )
            )
        }

        if (DesiElectionArena.getOfficeLevel(engine.save) >= 1) {
            posts.add(
                FeedPost(
                    "politics", "@BharatPollsLive", "🏛️",
                    "Approval Poll: ${DesiElectionArena.getOfficeTitle(engine.save)} @$handleName holds ${DesiElectionArena.getApproval(engine.save)}% public support across India!",
                    Random.nextInt(8000, 82000),
                    "🗳️ Share Progress Report Card"
                )
            )
        }

        if (DesiEsportsArena.getTier(engine.save) >= 2) {
            posts.add(
                FeedPost(
                    "esports", "@IndianEsportsGG", "🎮",
                    "WHAT A CLUTCH! @$handleName just dominated the LAN finals with ${engine.save.getInt("kt_esports_cups", 0)} trophy(s)!",
                    Random.nextInt(5500, 58000),
                    "🔥 Drop Sensitivity & Setup Guide"
                )
            )
        }

        if (DesiPhilanthropyTrust.getTotalDonatedInr(engine.save) >= 1_00_000L) {
            posts.add(
                FeedPost(
                    "charity", "@GoodNewsBharat", "🪷",
                    "Respect! @$handleName's foundation (${DesiPhilanthropyTrust.getNationalHonour(engine.save)}) has donated ${DesiLifeProfile.formatInr(DesiPhilanthropyTrust.getTotalDonatedInr(engine.save))} to Indian causes!",
                    Random.nextInt(15000, 120000),
                    "🙏 Urge Youth to Give Back (+Karma)"
                )
            )
        }

        if (DesiFilmProductionStudio.hasBanner(engine.save)) {
            posts.add(
                FeedPost(
                    "director", "@PanIndiaTrade", "🎬",
                    "BLOCKBUSTER UPDATE: @$handleName's ${DesiFilmProductionStudio.getBannerName(engine.save)} has crossed ₹${DesiFilmProductionStudio.getTotalBoxOfficeCr(engine.save)} Cr total box office!",
                    Random.nextInt(14000, 125000),
                    "🎥 Drop Teaser Frame from Next Film"
                )
            )
        }

        if (DesiWildlifeSanctuary.hasReserve(engine.save)) {
            posts.add(
                FeedPost(
                    "wildlife", "@WildBharatOrg", "🐅",
                    "Stunning footage from @$handleName's ${DesiWildlifeSanctuary.getReserveName(engine.save)} — ${DesiWildlifeSanctuary.getSpeciesCount(engine.save)} rescued species thriving in the wild!",
                    Random.nextInt(11000, 96000),
                    "🌿 Share Tiger Cam-Trap Reel (+Karma)"
                )
            )
        }

        if (DesiYogaAshram.hasAshram(engine.save)) {
            posts.add(
                FeedPost(
                    "ashram", "@HimalayanWellness", "✨",
                    "Peaceful sunrise chants at @$handleName's ${DesiYogaAshram.getAshramName(engine.save)} have gone viral across 40 countries!",
                    Random.nextInt(9000, 88000),
                    "🪷 Share Daily Pranayama Tip (+Karma)"
                )
            )
        }

        if (DesiMusicProducer.hasLabel(engine.save)) {
            posts.add(
                FeedPost(
                    "music", "@DesiBeatsLive", "🎧",
                    "Every café & gym in India is blasting @$handleName's beats from ${DesiMusicProducer.getLabelName(engine.save)} (${DesiMusicProducer.getPlatinumPlaques(engine.save)} Platinum)!",
                    Random.nextInt(12000, 110000),
                    "🎵 Drop Behind-the-Beats Breakdown"
                )
            )
        }

        if (DesiOutdoorsHub.getSummitsCount(engine.save) >= 1) {
            posts.add(
                FeedPost(
                    "outdoors", "@HimalayanTrailsIN", "🏔️",
                    "Pure wanderlust! @$handleName just shared sunrise summit photos after conquering ${DesiOutdoorsHub.getSummitsCount(engine.save)} Indian peak(s)!",
                    Random.nextInt(6000, 68000),
                    "⛺ Share Trekking Gear Checklist"
                )
            )
        }

        if (DesiCyberOps.getTotalOps(engine.save) >= 1) {
            posts.add(
                FeedPost(
                    "cyber", "@CyberBharatSec", "💻",
                    "Zero-day wizard! Tech Twitter is buzzing about @$handleName's legendary firewall & bug-bounty skills!",
                    Random.nextInt(7000, 74000),
                    "🛡️ Drop Free UPI Cyber-Safety Thread"
                )
            )
        }

        if (DesiArmedForces.hasEnlisted(engine.save)) {
            posts.add(
                FeedPost(
                    "defence", "@BharatDefenceLive", "🎖️",
                    "Salute! ${DesiArmedForces.getRankTitle(engine.save)} @$handleName is serving Bharat with honour (${DesiArmedForces.getMedals(engine.save)} gallantry medal(s))!",
                    Random.nextInt(15000, 140000),
                    "🇮🇳 Reply 'Jai Hind!' (+Karma)"
                )
            )
        }

        if (DesiFashionRunway.getTier(engine.save) >= 2) {
            posts.add(
                FeedPost(
                    "fashion", "@VogueIndiaPulse", "👑",
                    "SHOWSTOPPER! @$handleName (${DesiFashionRunway.getTierTitle(DesiFashionRunway.getTier(engine.save))}) just broke the internet with tonight's royal couture look!",
                    Random.nextInt(12000, 118000),
                    "✨ Drop Behind-the-Runway Photoshoot"
                )
            )
        }

        if (DesiJobsDirectory.hasActiveJob(engine.save) && DesiJobsDirectory.getActiveJobTier(engine.save) >= 3) {
            posts.add(
                FeedPost(
                    "career_pro", "@LinkedInBharat", "💼",
                    "Inspiring journey! @$handleName climbed to ${DesiJobsDirectory.getActiveJobTitle(engine.save)} in ${DesiJobsDirectory.getActiveSectorName(engine.save)} with ${DesiJobsDirectory.getPerformance(engine.save)}% rating!",
                    Random.nextInt(4500, 52000),
                    "📝 Share Career Tips Thread (+Smarts)"
                )
            )
        }

        if (DesiProSportsLeagues.hasContract(engine.save)) {
            posts.add(
                FeedPost(
                    "sports_league", "@IndianSportsHub", "🏅",
                    "WHAT A SEASON! @$handleName is dominating ${DesiProSportsLeagues.getSportId(engine.save)} for ${DesiProSportsLeagues.getFranchiseName(engine.save)} with ${DesiProSportsLeagues.getTrophies(engine.save)} trophy(s)!",
                    Random.nextInt(9000, 92000),
                    "🔥 Thank Franchise Fans & Drop Highlight Clip"
                )
            )
        }

        if (DesiCivicMovements.hasMovement(engine.save)) {
            posts.add(
                FeedPost(
                    "civic_wave", "@CitizenVoiceIN", "🇮🇳",
                    "People power! @$handleName's '${DesiCivicMovements.getMovementName(engine.save)}' has mobilized ${DesiCivicMovements.getVolunteers(engine.save)} volunteers across India!",
                    Random.nextInt(11000, 105000),
                    "✊ Rally More Volunteers (+Karma)"
                )
            )
        }

        if (DesiRoyalDynasty.hasRoyalTitle(engine.save)) {
            posts.add(
                FeedPost(
                    "royalty", "@RoyalIndiaHeritage", "👑",
                    "Majestic! ${DesiRoyalDynasty.getRoyalTitle(engine.save, engine.gender)} (@$handleName) opened the restored palace galleries to visitors today!",
                    Random.nextInt(16000, 145000),
                    "🏰 Share Royal Heritage Story (+Fame)"
                )
            )
        }

        if (DesiHospitalSurgeon.getLivesSaved(engine.save) >= 1) {
            posts.add(
                FeedPost(
                    "surgeon", "@MedHeroesIndia", "🩺",
                    "Real-life superhero! @$handleName (${DesiHospitalSurgeon.getMedicalRankTitle(engine.save)}) has saved ${DesiHospitalSurgeon.getLivesSaved(engine.save)} critical life(s) in the ER!",
                    Random.nextInt(14000, 130000),
                    "❤️ Share Free First-Aid Awareness Tip (+Karma)"
                )
            )
        }

        if (DesiNightLord.isNightLord(engine.save)) {
            posts.add(
                FeedPost(
                    "nightlord", "@MidnightLegendsIN", "🧛",
                    "Eerie & mesmerizing! Fans spotted @$handleName (${DesiNightLord.getRankTitle(DesiNightLord.getRank(engine.save))}) vanishing into silver mist after midnight!",
                    Random.nextInt(15000, 140000),
                    "🌑 Post Cryptic Midnight Riddle (+Fame)"
                )
            )
        }

        if (DesiCruiseCaptain.hasVessel(engine.save)) {
            posts.add(
                FeedPost(
                    "cruise", "@LuxuryYachtsIndia", "🚢",
                    "Pure Arabian Sea royalty! Captain @$handleName hosted celebrities aboard '${DesiCruiseCaptain.getVesselName(engine.save)}' off Goa & Lakshadweep!",
                    Random.nextInt(12000, 115000),
                    "⚓ Drop Sunset Deck Reel (+Fame)"
                )
            )
        }

        if (DesiPodcastEmpire.hasPodcast(engine.save)) {
            posts.add(
                FeedPost(
                    "podcast", "@PodsOfIndia", "🎙️",
                    "Everyone on Bengaluru & Mumbai commutes is hooked to @$handleName's podcast '${engine.save.getString("kt_pod_name", "Show")}'!",
                    Random.nextInt(3800, 44000),
                    "🎙️ Tease Next Celebrity Guest"
                )
            )
        }

        if (nw >= 1_00_00_000L) {
            posts.add(
                FeedPost(
                    "wealth", "@DalalStreetPulse", "💎",
                    "Wealth Watch: @$handleName quietly built a ${DesiLifeProfile.formatInr(nw)} net worth in ${engine.city.substringBefore(",")}. Drop your investing secret!",
                    Random.nextInt(2500, 29000),
                    "📊 Share Finance Thread (+Smarts & Fame)"
                )
            )
        }

        // Always include a spicy Indian troll / rival post for fun BitLife-style clapbacks!
        posts.add(
            FeedPost(
                "hater", "@RoastMaster_IN", "🌶️",
                "Unpopular opinion: @$handleName is totally overrated! Anybody could get lucky with ${engine.getTalent().displayName} talent 😂",
                Random.nextInt(120, 1400),
                "🔥 Deliver Savage Desi Clapback",
                isHater = true
            )
        )

        posts.add(
            FeedPost(
                "local", "@Namma${engine.city.substringBefore(",").replace(" ", "")}", "🇮🇳",
                "Shoutout to our local star @$handleName (Age ${engine.age}) making ${engine.city.substringBefore(",")} proud today! Keep shining!",
                Random.nextInt(400, 5200 + fame * 120),
                "🙏 Send Heartfelt Gratitude (+Karma)"
            )
        )

        return posts
    }

    fun openLiveSocialFeed(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        if (engine.age < 13) {
            DesiTheme.showInfoSheet(activity, "📱 DesiGram & X Live Feed", "Indian social feeds unlock at age 13!")
            return
        }

        val posts = buildDynamicPosts(engine)
        val interactedIds = mutableSetOf<String>()

        DesiTheme.showLiveActionHub(
            activity = activity,
            title = "📱 DESIGRAM & X — LIVE FEED",
            subtitleProvider = {
                val handle = "@${engine.playerName.lowercase().replace(" ", "_")}"
                val verified = if (getTotalFollowers(engine) >= 100_000L || engine.save.getBoolean("kt_blue_tick_bought", false)) " ✓" else ""
                "$handle$verified • Trending Across India Right Now"
            },
            statsProvider = {
                val fol = getTotalFollowers(engine)
                val folText = when {
                    fol >= 10_00_000L -> String.format("%.1fM", fol / 1_000_000.0)
                    fol >= 1_000L -> String.format("%.1fK", fol / 1_000.0)
                    else -> "$fol"
                }
                listOf(
                    DesiLiveStatPill("👥 Followers", folText, DesiTheme.STAT_SMARTS),
                    DesiLiveStatPill("🌟 Fame", "${engine.getFame()}%", DesiTheme.GOLD),
                    DesiLiveStatPill("🪷 Karma", "${engine.getKarma()}%", DesiTheme.STAT_HAPPY)
                )
            },
            actionsProvider = {
                val list = mutableListOf<DesiLiveHubAction>()

                // Top Live Action: Go Live Stream
                list.add(
                    DesiLiveHubAction("📡", "GO LIVE WITH INDIAN FANS (Q&A Stream)", "Earn SuperChat ₹ tips, Followers & Fame instantly!") {
                        val livesUsed = engine.save.getInt("kt_social_lives_year", 0)
                        if (livesUsed >= 3) {
                            DesiSoundFX.alert()
                            "⏳ Already streamed 3 times this year. Age up to refresh audience hype!"
                        } else {
                            engine.save.edit().putInt("kt_social_lives_year", livesUsed + 1).apply()
                            val gainFol = (250L + (getTotalFollowers(engine) * 0.06).roundToLong() + engine.getFame() * 180L)
                            val superChats = (1_500 + engine.getFame() * 450 + Random.nextInt(500, 6500))
                            addFollowers(engine, gainFol)
                            engine.applyDelta(
                                cashDelta = superChats,
                                fameDelta = Random.nextInt(2, 6),
                                happinessDelta = 6,
                                logText = "📡 Hosted a live DesiGram/YouTube Q&A stream (+$gainFol followers, +${DesiLifeProfile.formatInr(superChats.toLong())} SuperChats)!"
                            )
                            onShellSync()
                            "📡 LIVE STREAM POPPED OFF! +$gainFol followers & +${DesiLifeProfile.formatInr(superChats.toLong())} SuperChats!"
                        }
                    }
                )

                // Verified Blue Tick option if not yet verified
                val alreadyVerified = getTotalFollowers(engine) >= 100_000L || engine.save.getBoolean("kt_blue_tick_bought", false)
                if (!alreadyVerified) {
                    list.add(
                        DesiLiveHubAction("☑️", "Get Blue Tick Verification (₹10,000)", "Instant Verified badge + Fame +5% + Looks +2%") {
                            if (engine.money < 10_000) {
                                DesiSoundFX.alert()
                                "⚠️ Blue Tick PR verification requires ₹10,000."
                            } else {
                                engine.save.edit().putBoolean("kt_blue_tick_bought", true).apply()
                                engine.applyDelta(
                                    cashDelta = -10_000,
                                    fameDelta = 5,
                                    looksDelta = 2,
                                    happinessDelta = 6,
                                    logText = "☑️ Verified your official DesiGram & X handle with a Blue Tick!",
                                    celebrate = "VERIFIED ✓"
                                )
                                onShellSync()
                                "☑️ Official Blue Tick unlocked! Fame +5%!"
                            }
                        }
                    )
                }

                // Dynamic Interactive Timeline Posts
                posts.forEach { post ->
                    val done = interactedIds.contains(post.id)
                    val titleLine = "${post.handle}  •  ❤️ ${post.likes + if (done) 1240 else 0}"
                    val subLine = "\"${post.body}\"\n→ ${if (done) "✅ Replied!" else post.actionLabel}"
                    list.add(
                        DesiLiveHubAction(post.emoji, titleLine, subLine) {
                            if (done) {
                                "Already interacted with ${post.handle}'s post!"
                            } else {
                                interactedIds.add(post.id)
                                val folGain = Random.nextLong(180L, 1800L) + engine.getFame() * 45L
                                addFollowers(engine, folGain)
                                if (post.isHater) {
                                    engine.applyDelta(
                                        fameDelta = 4,
                                        happinessDelta = 7,
                                        karmaDelta = -2,
                                        logText = "🌶️ Your savage clapback to ${post.handle} trended #1 on X (+$folGain followers)!",
                                        celebrate = "TRENDING #1!"
                                    )
                                    onShellSync()
                                    "🔥 RATIO'D ${post.handle}! +$folGain followers & +4 Fame!"
                                } else {
                                    engine.applyDelta(
                                        fameDelta = 2,
                                        happinessDelta = 4,
                                        karmaDelta = if (post.id == "local") 6 else 2,
                                        intelDelta = if (post.id == "wealth") 2 else 0,
                                        logText = "📱 Interacted with ${post.handle}'s trending post (+$folGain followers)."
                                    )
                                    onShellSync()
                                    "✨ Reply went viral on ${post.handle}'s thread! +$folGain followers!"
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

    fun onAnnualReset(engine: DesiEngine) {
        engine.save.edit().putInt("kt_social_lives_year", 0).apply()
    }
}
