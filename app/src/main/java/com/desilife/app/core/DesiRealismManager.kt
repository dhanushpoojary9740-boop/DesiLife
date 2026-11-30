package com.desilife.app.core

import android.app.Activity
import android.content.SharedPreferences
import com.desilife.app.engine.DesiLifeProfile
import com.desilife.app.engine.LegacyRibbonManager
import com.desilife.app.ui.DesiDialogChoice
import com.desilife.app.ui.DesiLiveHubAction
import com.desilife.app.ui.DesiLiveStatPill
import com.desilife.app.ui.DesiSoundFX
import com.desilife.app.ui.DesiTheme
import kotlin.math.roundToInt
import kotlin.random.Random

object DesiRealismManager {

    // =========================================================================
    // 1. 24K GOLD & SILVER BULLION LOCKER
    // =========================================================================

    fun getBullionValueInr(save: SharedPreferences): Long {
        val goldGrams = save.getInt("kt_gold_grams", 0).coerceAtLeast(0)
        val silverUnits = save.getInt("kt_silver_units", 0).coerceAtLeast(0)
        val goldVal = goldGrams.toLong() * DesiEconomyNewsEngine.getGoldPricePerGram(save).toLong()
        val silverVal = silverUnits.toLong() * DesiEconomyNewsEngine.getSilverPricePer100g(save).toLong()
        return goldVal + silverVal
    }

    fun openBullionLocker(activity: Activity, engine: DesiEngine, onDone: () -> Unit) {
        val save = engine.save
        val gold1g = DesiEconomyNewsEngine.getGoldPricePerGram(save)
        val gold10g = DesiEconomyNewsEngine.getGoldPricePer10g(save)
        val silver100g = DesiEconomyNewsEngine.getSilverPricePer100g(save)
        val ownedGold = save.getInt("kt_gold_grams", 0)
        val ownedSilver = save.getInt("kt_silver_units", 0)
        val totalVal = getBullionValueInr(save)

        val choices = listOf(
            DesiDialogChoice("🪙", "Buy 1g 24K Gold Coin (${DesiLifeProfile.formatInr(gold1g.toLong())})", "Owned: ${ownedGold}g • Safe inflation hedge") {
                if (engine.money < gold1g) {
                    DesiTheme.showInfoSheet(activity, "Insufficient Cash", "1g 24K Gold costs ${DesiLifeProfile.formatInr(gold1g.toLong())}.")
                } else {
                    save.edit().putInt("kt_gold_grams", ownedGold + 1).apply()
                    engine.applyDelta(cashDelta = -gold1g, happinessDelta = 2, logText = "🪙 Bought 1g 24K Gold at ${DesiLifeProfile.formatInr(gold1g.toLong())}.")
                    onDone()
                }
            },
            DesiDialogChoice("✨", "Buy 10g 24K Gold Biscuit (${DesiLifeProfile.formatInr(gold10g.toLong())})", "Classic Indian wealth builder") {
                if (engine.money < gold10g) {
                    DesiTheme.showInfoSheet(activity, "Insufficient Cash", "10g 24K Gold costs ${DesiLifeProfile.formatInr(gold10g.toLong())}.")
                } else {
                    save.edit().putInt("kt_gold_grams", ownedGold + 10).apply()
                    engine.applyDelta(cashDelta = -gold10g, happinessDelta = 5, logText = "✨ Bought 10g 24K Gold biscuit for ${DesiLifeProfile.formatInr(gold10g.toLong())}.", celebrate = "Gold Locker +10g!")
                    onDone()
                }
            },
            DesiDialogChoice("🥈", "Buy 100g Silver Bar (${DesiLifeProfile.formatInr(silver100g.toLong())})", "Owned: ${ownedSilver * 100}g") {
                if (engine.money < silver100g) {
                    DesiTheme.showInfoSheet(activity, "Insufficient Cash", "100g Silver costs ${DesiLifeProfile.formatInr(silver100g.toLong())}.")
                } else {
                    save.edit().putInt("kt_silver_units", ownedSilver + 1).apply()
                    engine.applyDelta(cashDelta = -silver100g, happinessDelta = 2, logText = "🥈 Bought 100g Silver bar for ${DesiLifeProfile.formatInr(silver100g.toLong())}.")
                    onDone()
                }
            },
            DesiDialogChoice("💵", "Sell 5g Gold (or all held)", "Live sell value: ${DesiLifeProfile.formatInr((minOf(5, ownedGold) * gold1g).toLong())}") {
                if (ownedGold <= 0) {
                    DesiTheme.showInfoSheet(activity, "Empty Gold Locker", "You do not hold any 24K Gold yet.")
                } else {
                    val qty = minOf(5, ownedGold)
                    val proceeds = qty * gold1g
                    save.edit().putInt("kt_gold_grams", ownedGold - qty).apply()
                    engine.applyDelta(cashDelta = proceeds, logText = "💵 Sold ${qty}g 24K Gold for ${DesiLifeProfile.formatInr(proceeds.toLong())}.")
                    onDone()
                }
            },
            DesiDialogChoice("🏦", "Liquidate All Silver (${ownedSilver * 100}g)", "Live value: ${DesiLifeProfile.formatInr((ownedSilver * silver100g).toLong())}") {
                if (ownedSilver <= 0) {
                    DesiTheme.showInfoSheet(activity, "No Silver", "You do not hold any Silver bars yet.")
                } else {
                    val proceeds = ownedSilver * silver100g
                    save.edit().putInt("kt_silver_units", 0).apply()
                    engine.applyDelta(cashDelta = proceeds, logText = "💵 Sold ${ownedSilver * 100}g Silver for ${DesiLifeProfile.formatInr(proceeds.toLong())}.")
                    onDone()
                }
            }
        )

        DesiTheme.showChoiceSheet(
            activity,
            "🪙 24K GOLD & SILVER LOCKER",
            "Live Locker Value: ${DesiLifeProfile.formatInr(totalVal)}  •  Gold ₹${gold10g}/10g",
            choices
        )
    }

    // =========================================================================
    // 2. SKILLS (LV 1–10) & INDIAN SIDE-HUSTLES
    // =========================================================================

    private data class SkillDef(val key: String, val emoji: String, val title: String, val hustleName: String, val basePay: Int)

    private val SKILLS = listOf(
        SkillDef("coding", "💻", "Coding & AI Apps", "Freelance Android / AI Gig", 18_000),
        SkillDef("trading", "📈", "Stock & Swing Trading", "Dalal Street Swing Trade", 22_000),
        SkillDef("cricket", "🏏", "Cricket Mastery", "Weekend Club Match Fee", 12_000),
        SkillDef("speaking", "🎤", "Public Speaking & Comedy", "Stand-Up Open Mic / Emcee", 15_000),
        SkillDef("cooking", "🍛", "Desi Culinary Arts", "Weekend Cloud Kitchen Orders", 14_000),
        SkillDef("editing", "🎬", "Video & Reel Editing", "Creator Reel Editing Package", 16_000)
    )

    fun getSkillLevel(save: SharedPreferences, key: String): Int =
        save.getInt("kt_skill_lv_$key", 1).coerceIn(1, 10)

    fun getHighestSkillLevel(save: SharedPreferences): Int =
        SKILLS.maxOf { getSkillLevel(save, it.key) }

    fun openSkillsAndHustlesHub(activity: Activity, engine: DesiEngine, onDone: () -> Unit) {
        val save = engine.save
        val phase = DesiEconomyNewsEngine.getPhase(save)
        val summary = SKILLS.joinToString(" • ") { "${it.emoji} Lv${getSkillLevel(save, it.key)}" }

        val choices = listOf(
            DesiDialogChoice("🧠", "Train a Skill (Lv 1 → 10)", "Up to 3 training sessions/year • Boosts payouts & Smarts") {
                openTrainSkillMenu(activity, engine, onDone)
            },
            DesiDialogChoice("⚡", "Run a Side-Hustle (${(phase.hustleMultiplier * 100).roundToInt()}% Economy Rate)", "Earn extra ₹ cash based on your Skill Level") {
                openSideHustleMenu(activity, engine, onDone)
            },
            DesiDialogChoice("🛵", "Quick Delivery / Tuition Gig (Age 16+)", "Guaranteed ₹4,500–₹9,000 cash, Stress +6") {
                if (engine.age < 16) {
                    DesiTheme.showInfoSheet(activity, "Too Young", "Part-time gigs unlock at age 16.")
                    return@DesiDialogChoice
                }
                val used = save.getInt("kt_hustles_year", 0)
                if (used >= 3) {
                    DesiTheme.showInfoSheet(activity, "Fatigue Limit", "You already did 3 side-hustles this year. Rest until next year!")
                    return@DesiDialogChoice
                }
                save.edit().putInt("kt_hustles_year", used + 1).apply()
                val pay = (Random.nextInt(4500, 9500) * phase.hustleMultiplier).roundToInt()
                engine.applyDelta(
                    cashDelta = pay,
                    stressDelta = 6,
                    happinessDelta = 1,
                    logText = "🛵 Completed weekend delivery & tuition gigs (+${DesiLifeProfile.formatInr(pay.toLong())})."
                )
                onDone()
            }
        )

        DesiTheme.showChoiceSheet(activity, "⚡ SKILLS & INDIAN SIDE-HUSTLES", summary, choices)
    }

    private fun openTrainSkillMenu(activity: Activity, engine: DesiEngine, onDone: () -> Unit) {
        val save = engine.save
        val trained = save.getInt("kt_skill_trains_year", 0)
        if (trained >= 3) {
            DesiTheme.showInfoSheet(activity, "Training Limit", "You already completed 3 skill sessions this year. Age up to train more!")
            return
        }

        val choices = SKILLS.map { sk ->
            val lv = getSkillLevel(save, sk.key)
            val xp = save.getInt("kt_skill_xp_${sk.key}", 0)
            DesiDialogChoice(sk.emoji, "${sk.title} (Lv $lv/10)", "XP: $xp/100 • Course fee: ₹1,000") {
                if (lv >= 10) {
                    DesiTheme.showInfoSheet(activity, "Mastered!", "You already mastered ${sk.title} at Level 10!")
                    return@DesiDialogChoice
                }
                val fee = if (engine.money >= 1000) 1000 else 0
                val gainedXp = Random.nextInt(38, 65) + (engine.intelligence / 5)
                var newXp = xp + gainedXp
                var newLv = lv
                var leveledUp = false
                if (newXp >= 100) {
                    newXp -= 100
                    newLv = (lv + 1).coerceAtMost(10)
                    leveledUp = true
                }
                save.edit()
                    .putInt("kt_skill_lv_${sk.key}", newLv)
                    .putInt("kt_skill_xp_${sk.key}", newXp)
                    .putInt("kt_skill_trains_year", trained + 1)
                    .apply()

                engine.applyDelta(
                    cashDelta = -fee,
                    intelDelta = if (leveledUp) 3 else 1,
                    stressDelta = 3,
                    happinessDelta = if (leveledUp) 6 else 2,
                    logText = if (leveledUp) "⚡ Leveled up ${sk.title} to Level $newLv!" else "📘 Practised ${sk.title} (+$gainedXp XP).",
                    celebrate = if (leveledUp) "${sk.title} Lv $newLv!" else null
                )
                onDone()
            }
        }
        DesiTheme.showChoiceSheet(activity, "🧠 TRAIN A REAL-WORLD SKILL", "Sessions left this year: ${3 - trained}", choices)
    }

    private fun openSideHustleMenu(activity: Activity, engine: DesiEngine, onDone: () -> Unit) {
        if (engine.age < 16) {
            DesiTheme.showInfoSheet(activity, "Age Requirement", "Side-hustles unlock at age 16.")
            return
        }
        val save = engine.save
        val used = save.getInt("kt_hustles_year", 0)
        if (used >= 3) {
            DesiTheme.showInfoSheet(activity, "Burnout Guard", "You already ran 3 side-hustles this year. Age up to recharge!")
            return
        }
        val phase = DesiEconomyNewsEngine.getPhase(save)

        val choices = SKILLS.map { sk ->
            val lv = getSkillLevel(save, sk.key)
            val estPay = ((sk.basePay * (0.65 + lv * 0.35)) * phase.hustleMultiplier).roundToInt()
            DesiDialogChoice(sk.emoji, sk.hustleName, "Requires ${sk.title} (Lv $lv) • Est. ~${DesiLifeProfile.formatInr(estPay.toLong())}") {
                save.edit().putInt("kt_hustles_year", used + 1).apply()
                val actualPay = (estPay * Random.nextDouble(0.80, 1.30)).roundToInt()
                val fameBump = if (sk.key == "speaking" || sk.key == "editing") 2 else 0
                engine.applyDelta(
                    cashDelta = actualPay,
                    stressDelta = 8,
                    fameDelta = fameBump,
                    happinessDelta = 4,
                    logText = "${sk.emoji} Crushed ${sk.hustleName} (Lv $lv) and earned ${DesiLifeProfile.formatInr(actualPay.toLong())}!"
                )
                onDone()
            }
        }
        DesiTheme.showChoiceSheet(activity, "⚡ CHOOSE A SIDE-HUSTLE", "Economy: ${phase.title} • Hustles left: ${3 - used}", choices)
    }

    // =========================================================================
    // 3. DESI PETS & COMPANIONS
    // =========================================================================

    fun getPetSummary(save: SharedPreferences): String {
        val name = save.getString("kt_pet_name", "") ?: ""
        if (name.isEmpty()) return "No pet adopted yet"
        val breed = save.getString("kt_pet_breed", "Pet") ?: "Pet"
        val pAge = save.getInt("kt_pet_age", 1)
        val bond = save.getInt("kt_pet_bond", 75)
        return "$name the $breed (Age $pAge • Bond $bond%)"
    }

    fun openPetsHub(activity: Activity, engine: DesiEngine, onDone: () -> Unit) {
        val save = engine.save
        val petName = save.getString("kt_pet_name", "") ?: ""

        if (petName.isEmpty()) {
            val breeds = listOf(
                Triple("🐕", "Indie Desi Pup (Rescue)", 0 to "Free shelter adoption • +10 Karma!"),
                Triple("🦮", "Golden Retriever", 25_000 to "₹25,000 • Pure joy & loyalty"),
                Triple("🐈", "Persian Cat", 18_000 to "₹18,000 • Calm & aesthetic"),
                Triple("🦜", "Talking Indian Parrot", 8_000 to "₹8,000 • Chatty companion"),
                Triple("🐎", "Royal Marwari Horse", 3_50_000 to "₹3,50,000 • Status & +6 Fame!")
            )
            val petNames = listOf("Bruno", "Sheru", "Coco", "Milo", "Simba", "Chintu", "Rocky", "Moti", "Leo", "Kulfi")

            val choices = breeds.map { (ico, breed, pair) ->
                val (cost, desc) = pair
                DesiDialogChoice(ico, "Adopt $breed", desc) {
                    if (engine.money < cost) {
                        DesiTheme.showInfoSheet(activity, "Insufficient Cash", "Adoption requires ${DesiLifeProfile.formatInr(cost.toLong())}.")
                        return@DesiDialogChoice
                    }
                    val chosenName = petNames.random()
                    save.edit()
                        .putString("kt_pet_name", chosenName)
                        .putString("kt_pet_breed", breed)
                        .putString("kt_pet_emoji", ico)
                        .putInt("kt_pet_age", 1)
                        .putInt("kt_pet_health", 95)
                        .putInt("kt_pet_bond", 75)
                        .apply()

                    engine.applyDelta(
                        cashDelta = -cost,
                        happinessDelta = 12,
                        stressDelta = -10,
                        karmaDelta = if (cost == 0) 10 else 3,
                        fameDelta = if (cost >= 3_50_000) 6 else 0,
                        logText = "$ico Adopted $chosenName the $breed!",
                        celebrate = "Welcome $chosenName!"
                    )
                    onDone()
                }
            }
            DesiTheme.showChoiceSheet(activity, "🐾 ADOPT A DESI COMPANION", "Pets lower stress, boost happiness & unlock milestones", choices)
        } else {
            val breed = save.getString("kt_pet_breed", "Companion") ?: "Companion"
            val ico = save.getString("kt_pet_emoji", "🐕") ?: "🐕"
            val pAge = save.getInt("kt_pet_age", 1)
            val pHealth = save.getInt("kt_pet_health", 90)
            val pBond = save.getInt("kt_pet_bond", 75)

            val choices = listOf(
                DesiDialogChoice("🎾", "Walk & Play Together (Free)", "Bond +10, Stress -8, Happiness +6") {
                    val nb = (pBond + 10).coerceAtMost(100)
                    save.edit().putInt("kt_pet_bond", nb).apply()
                    engine.applyDelta(happinessDelta = 6, stressDelta = -8, healthDelta = 2, logText = "$ico Took $petName for an evening walk & play session.")
                    onDone()
                },
                DesiDialogChoice("🦴", "Gourmet Pet Treats & Grooming (₹1,500)", "Bond +15, Pet Health +8, Looks +1") {
                    if (engine.money < 1500) {
                        DesiTheme.showInfoSheet(activity, "Budget Short", "Requires ₹1,500.")
                    } else {
                        save.edit()
                            .putInt("kt_pet_bond", (pBond + 15).coerceAtMost(100))
                            .putInt("kt_pet_health", (pHealth + 8).coerceAtMost(100))
                            .apply()
                        engine.applyDelta(cashDelta = -1500, happinessDelta = 7, karmaDelta = 3, logText = "🦴 Spoiled $petName with gourmet treats & grooming.")
                        onDone()
                    }
                },
                DesiDialogChoice("🩺", "Visit Veterinary Clinic (₹3,000)", "Restores Pet Health (+25%)") {
                    if (engine.money < 3000) {
                        DesiTheme.showInfoSheet(activity, "Budget Short", "Vet checkup costs ₹3,000.")
                    } else {
                        val nh = (pHealth + 25).coerceAtMost(100)
                        save.edit().putInt("kt_pet_health", nh).apply()
                        engine.applyDelta(cashDelta = -3000, happinessDelta = 4, logText = "🩺 Took $petName for a veterinary checkup (Health: $nh%).")
                        onDone()
                    }
                }
            )
            DesiTheme.showChoiceSheet(
                activity,
                "$ico $petName ($breed)",
                "Age: $pAge yrs  •  Health: $pHealth%  •  Bond: $pBond%",
                choices
            )
        }
    }

    // =========================================================================
    // 4. LIFESTYLE & HOUSING TIER (AGE 18+)
    // =========================================================================

    fun getLifestyleTierName(save: SharedPreferences): String = when (save.getInt("kt_lifestyle_tier", 0)) {
        1 -> "PG / Shared Hostel (₹6k/mo)"
        2 -> "City 2BHK Flat (₹20k/mo)"
        3 -> "Luxury Villa / Penthouse (₹70k/mo)"
        else -> "Living with Family (Free)"
    }

    fun openLifestyleHousingHub(activity: Activity, engine: DesiEngine, onDone: () -> Unit) {
        if (engine.age < 18) {
            DesiTheme.showInfoSheet(activity, "🏡 Lifestyle & Housing", "Independent housing tiers unlock at age 18.")
            return
        }
        val current = engine.save.getInt("kt_lifestyle_tier", 0)
        val tiers = listOf(
            Triple(0, "🏠 Live with Family (₹0/yr)", "Save maximum cash • Zero rent"),
            Triple(1, "🛏️ PG / Shared Hostel (₹72,000/yr)", "Independent budget living"),
            Triple(2, "🏢 City 2BHK Apartment (₹2,40,000/yr)", "Happiness +5, Stress -6 every year"),
            Triple(3, "🏰 Luxury Villa / Penthouse (₹8,40,000/yr)", "Happiness +10, Looks +3, Fame +2, Stress -12/yr")
        )
        val choices = tiers.map { (id, title, sub) ->
            val tag = if (id == current) " ✓ ACTIVE" else ""
            DesiDialogChoice("🏡", "$title$tag", sub) {
                engine.save.edit().putInt("kt_lifestyle_tier", id).apply()
                engine.applyDelta(happinessDelta = if (id > current) 5 else 0, logText = "🏡 Updated living standard to: $title.")
                onDone()
            }
        }
        DesiTheme.showChoiceSheet(activity, "🏡 LIFESTYLE & HOUSING TIER", "Current: ${getLifestyleTierName(engine.save)}", choices)
    }

    // =========================================================================
    // 5. DESI BUCKET LIST GOALS & CLAIMABLE REWARDS (12 MILESTONES)
    // =========================================================================

    private data class BucketGoal(
        val id: String,
        val emoji: String,
        val title: String,
        val rewardCash: Int,
        val rewardDesc: String,
        val isCompleted: (DesiEngine) -> Boolean
    )

    private val GOALS = listOf(
        BucketGoal("first_lakh", "💰", "First ₹1 Lakh Saved", 15_000, "+₹15,000 & +6 Happy") { it.getNetWorth() >= 1_00_000L },
        BucketGoal("crorepati", "💎", "Become a Crorepati (₹1 Cr+)", 2_50_000, "+₹2.5L & +8 Fame") { it.getNetWorth() >= 1_00_00_000L },
        BucketGoal("graduate", "🎓", "Earn a College Degree", 25_000, "+₹25,000 & +5 Smarts") { it.degreeCompleted },
        BucketGoal("postgrad", "🏆", "Complete Master's / PhD", 50_000, "+₹50,000 & +6 Smarts") { it.masterCompleted },
        BucketGoal("married", "💍", "Tie the Knot (Shubh Vivah)", 51_000, "+₹51,000 Shagun & +10 Happy") { it.save.getBoolean("family_married", false) },
        BucketGoal("pet_lover", "🐾", "Adopt a Loyal Pet", 10_000, "+₹10,000 & +8 Karma") { !(it.save.getString("kt_pet_name", "") ?: "").isEmpty() },
        BucketGoal("influencer", "🎬", "Hit 1 Lakh Followers (Verified)", 1_00_000, "+₹1 Lakh & +10 Fame") {
            listOf("Instagram", "YouTube", "X").any { p -> it.save.getLong("kt_followers_$p", 0L) >= 100_000L }
        },
        BucketGoal("nri_life", "✈️", "Live Abroad as an NRI", 1_00_000, "+₹1 Lakh & +8 Happy") { DesiLifeProfile.isNri(it.save) },
        BucketGoal("gold_collector", "🪙", "Hold 50g+ of 24K Gold", 50_000, "+₹50,000 & +5 Happy") { it.save.getInt("kt_gold_grams", 0) >= 50 },
        BucketGoal("skill_master", "⚡", "Reach Level 5 in Any Skill", 35_000, "+₹35,000 & +5 Smarts") { getHighestSkillLevel(it.save) >= 5 },
        BucketGoal("karma_saint", "🪷", "Reach 85+ Hidden Karma", 25_000, "+₹25,000 & +12 Happy") { it.getKarma() >= 85 },
        BucketGoal("golden_50", "🌅", "Reach Golden Age 50+", 50_000, "+₹50,000 & +10 Health") { it.age >= 50 },
        BucketGoal("isro_orbit", "🛰️", "Launch an ISRO Rocket into Orbit", 1_50_000, "+₹1.5L & +10 Fame") { it.save.getInt("kt_isro_launches", 0) >= 1 },
        BucketGoal("elected_leader", "🗳️", "Win an Indian Election", 1_25_000, "+₹1.25L & +8 Fame") { it.save.getInt("political_election_wins", 0) >= 1 },
        BucketGoal("fight_belt", "🥊", "Win a Pro Combat Belt or Esports Cup", 1_50_000, "+₹1.5L & +10 Fame") {
            DesiFighterMode.getBelts(it.save) >= 1 || it.save.getInt("kt_esports_cups", 0) >= 1
        },
        BucketGoal("grandparent", "👶", "Welcome a Grandchild into the Dynasty", 1_00_000, "+₹1 Lakh & +15 Happy") {
            DesiFamilyStudio.getGrandchildrenCount(it.save) >= 1
        },
        BucketGoal("national_award", "🎬", "Direct a Film & Win a National Award", 2_00_000, "+₹2 Lakh & +12 Fame") {
            DesiFilmProductionStudio.getNationalAwards(it.save) >= 1
        },
        BucketGoal("tiger_rescue", "🐅", "Rescue 3+ Endangered Wildlife Species", 1_75_000, "+₹1.75L & +14 Karma") {
            DesiWildlifeSanctuary.getSpeciesCount(it.save) >= 3
        },
        BucketGoal("ashram_guru", "✨", "Guide 2,500+ Himalayan Ashram Seekers", 1_50_000, "+₹1.5L & +15 Karma") {
            DesiYogaAshram.getDisciples(it.save) >= 2_500L
        },
        BucketGoal("platinum_record", "💿", "Earn a Certified Platinum Music Plaque", 1_75_000, "+₹1.75L & +10 Fame") {
            DesiMusicProducer.getPlatinumPlaques(it.save) >= 1
        },
        BucketGoal("himalayan_trekker", "🏔️", "Summit 3+ Iconic Indian Mountain Peaks", 1_25_000, "+₹1.25L & +10 Health") {
            DesiOutdoorsHub.getSummitsCount(it.save) >= 3
        },
        BucketGoal("cyber_bounty", "💻", "Patch 2+ Critical Zero-Day Bug Bounties", 1_50_000, "+₹1.5L & +8 Smarts") {
            DesiCyberOps.getWhiteHatBounties(it.save) >= 2
        },
        BucketGoal("defence_medal", "🎖️", "Earn a Gallantry Medal in the Armed Forces", 2_00_000, "+₹2 Lakh & +12 Karma") {
            DesiArmedForces.getMedals(it.save) >= 1
        },
        BucketGoal("fashion_showstopper", "👑", "Walk as a Lakmé / Paris Showstopper", 1_75_000, "+₹1.75L & +10 Fame") {
            DesiFashionRunway.getTier(it.save) >= 3
        },
        BucketGoal("tier5_exec", "💼", "Reach Tier-5 Executive Pinnacle in Any Job", 2_00_000, "+₹2 Lakh & +10 Fame") {
            DesiJobsDirectory.getHighestTierReached(it.save) >= 5
        },
        BucketGoal("underworld_cr", "🕶️", "Earn ₹1 Crore+ in Underground Operations", 1_50_000, "+₹1.5L & +6 Fame") {
            DesiUnderworldJobs.getLifetimeBlackEarnings(it.save) >= 1_00_00_000L
        },
        BucketGoal("mystic_duel", "🔮", "Win a Mystic Mantra Duel in the Guild", 1_25_000, "+₹1.25L & +6 Smarts") {
            DesiMysticAcademy.getDuelsWon(it.save) >= 1
        },
        BucketGoal("league_cup", "🏅", "Win a PKL, ISL, PBL or World Chess Cup", 1_80_000, "+₹1.8L & +10 Fame") {
            DesiProSportsLeagues.getTrophies(it.save) >= 1
        },
        BucketGoal("civic_reform", "🇮🇳", "Pass a National Civic Policy Reform", 1_50_000, "+₹1.5L & +15 Karma") {
            DesiCivicMovements.getReformsPassed(it.save) >= 1
        },
        BucketGoal("royal_coronation", "👑", "Be Crowned Maharaja / Maharani of a Royal House", 2_50_000, "+₹2.5L & +15 Fame") {
            DesiRoyalDynasty.getRoyalTier(it.save) >= 2
        },
        BucketGoal("er_lifesaver", "🩺", "Save 5+ Critical Patients in the Emergency Room", 1_75_000, "+₹1.75L & +15 Karma") {
            DesiHospitalSurgeon.getLivesSaved(it.save) >= 5
        },
        BucketGoal("rhythm_virtuoso", "🪘", "Perform 3+ Live Classical / Bolly Concerts", 1_25_000, "+₹1.25L & +8 Fame") {
            DesiRhythmConcert.getConcertsPlayed(it.save) >= 3
        },
        BucketGoal("night_lord_ascend", "🧛", "Awaken Night-Lord Bloodline & Win an Eclipse Duel", 2_00_000, "+₹2 Lakh & +10 Fame") {
            DesiNightLord.isNightLord(it.save) && DesiNightLord.getEclipseWins(it.save) >= 1
        },
        BucketGoal("sea_voyager", "🚢", "Captain 3+ Luxury Indian Ocean Voyages", 2_25_000, "+₹2.25L & +10 Fame") {
            DesiCruiseCaptain.getVoyagesCount(it.save) >= 3
        },
        BucketGoal("custom_circle_goal", "👥", "Add 2+ Custom People to Your Inner Circle", 1_00_000, "+₹1 Lakh & +10 Happy") {
            DesiCustomPeople.getCount(it.save) >= 2
        }
    )

    fun getUnclaimedGoalCount(engine: DesiEngine): Int =
        GOALS.count { g -> g.isCompleted(engine) && !engine.save.getBoolean("kt_goal_claimed_${g.id}", false) }

    fun getCompletedGoalCount(engine: DesiEngine): Int =
        GOALS.count { it.isCompleted(engine) }

    fun openBucketListHub(activity: Activity, engine: DesiEngine, onDone: () -> Unit) {
        val choices = GOALS.map { g ->
            val done = g.isCompleted(engine)
            val claimed = engine.save.getBoolean("kt_goal_claimed_${g.id}", false)
            val status = when {
                claimed -> "✅ CLAIMED"
                done -> "🎁 TAP TO CLAIM (${g.rewardDesc})"
                else -> "🔒 Locked • Reward: ${g.rewardDesc}"
            }
            DesiDialogChoice(g.emoji, g.title, status) {
                when {
                    claimed -> DesiTheme.showInfoSheet(activity, "✅ Already Claimed", "You already claimed the reward for '${g.title}'.")
                    done -> {
                        engine.save.edit().putBoolean("kt_goal_claimed_${g.id}", true).apply()
                        engine.applyDelta(
                            cashDelta = g.rewardCash,
                            happinessDelta = 8,
                            fameDelta = if (g.id == "crorepati" || g.id == "influencer") 8 else 2,
                            karmaDelta = if (g.id == "pet_lover") 8 else 2,
                            logText = "🏆 Bucket List Milestone Completed: ${g.title} (+${DesiLifeProfile.formatInr(g.rewardCash.toLong())})!",
                            celebrate = "Goal Unlocked!"
                        )
                        onDone()
                    }
                    else -> DesiTheme.showInfoSheet(activity, "🎯 Keep Going!", "Complete '${g.title}' during this life to claim ${g.rewardDesc}.")
                }
            }
        }
        val doneCount = getCompletedGoalCount(engine)
        DesiTheme.showChoiceSheet(
            activity,
            "🏆 DESI BUCKET LIST ($doneCount/${GOALS.size})",
            "Complete life goals to claim ₹ rewards & boost your Life Score",
            choices
        )
    }

    // =========================================================================
    // 6. LEGAL, BAIL & PRISON APPEALS HUB
    // =========================================================================

    fun openLegalAndBailHub(activity: Activity, engine: DesiEngine, onDone: () -> Unit) {
        val save = engine.save

        DesiTheme.showLiveActionHub(
            activity = activity,
            title = "⚖️ HIGH COURT, LAWSUITS & LEGAL HUB",
            subtitleProvider = {
                val hasRecord = save.getBoolean("criminal_record", false)
                val suitsWon = save.getInt("kt_lawsuits_won", 0)
                if (hasRecord) "⚠️ Criminal Record ACTIVE • Civil Lawsuits Won: $suitsWon"
                else "Clean Citizen Record ✓ • Civil Lawsuits Won: $suitsWon"
            },
            statsProvider = {
                val hasRecord = save.getBoolean("criminal_record", false)
                listOf(
                    DesiLiveStatPill("⚖️ Status", if (hasRecord) "Record ⚠️" else "Clean ✓", if (hasRecord) DesiTheme.STAT_HEALTH else DesiTheme.STAT_HAPPY),
                    DesiLiveStatPill("🏛️ Won", "${save.getInt("kt_lawsuits_won", 0)} Cases", DesiTheme.GOLD),
                    DesiLiveStatPill("💰 Cash", DesiLifeProfile.formatInr(engine.money.toLong()), DesiTheme.STAT_SMARTS)
                )
            },
            actionsProvider = {
                val hasRecord = save.getBoolean("criminal_record", false)
                val suedYear = save.getBoolean("kt_lawsuit_filed_year", false)
                val list = mutableListOf<DesiLiveHubAction>()

                if (hasRecord) {
                    list.add(
                        DesiLiveHubAction("⚖️", "Hire Senior High Court Advocate (₹2,00,000)", "Expunge criminal record → unlocks ISRO, UPSC, Public Service & NRI visas!") {
                            if (engine.money < 2_00_000) {
                                DesiSoundFX.alert()
                                "⚠️ Senior Advocate retainer is ₹2,00,000."
                            } else if (Random.nextInt(100) < 78) {
                                save.edit()
                                    .putBoolean("criminal_record", false)
                                    .putInt("wanted_level", 0)
                                    .putInt("kt_cibil_score", (DesiBankingVault.getCibil(save) + 35).coerceAtMost(900))
                                    .apply()
                                engine.applyDelta(
                                    cashDelta = -2_00_000,
                                    happinessDelta = 15,
                                    stressDelta = -18,
                                    logText = "⚖️ High Court cleared your criminal record! CIBIL +35 & security clearances restored!",
                                    celebrate = "CASE DISMISSED!"
                                )
                                onDone()
                                "🎉 Record completely expunged! CIBIL +35 & all clearances restored!"
                            } else {
                                engine.applyDelta(cashDelta = -2_00_000, stressDelta = 8, logText = "⚖️ High Court appeal adjourned — try again next session.")
                                onDone()
                                "⏳ Appeal adjourned. Try again next hearing!"
                            }
                        }
                    )
                }

                // CIVIL LAWSUITS (BitLife Signature Feature!)
                val lawsuits = listOf(
                    Triple("📱", "Sue Shady Betting App / Fake Brand (Fee ₹35K)", Triple(35_000, 5_00_000, 32_00_000)),
                    Triple("📰", "File Defamation Suit vs Media Trolls (Fee ₹50K)", Triple(50_000, 4_00_000, 26_00_000)),
                    Triple("🏗️", "Sue Fraudulent Real Estate Builder (Fee ₹1L)", Triple(1_00_000, 12_00_000, 65_00_000))
                )
                lawsuits.forEach { (ico, title, nums) ->
                    val (fee, minSettle, maxSettle) = nums
                    list.add(
                        DesiLiveHubAction(
                            ico,
                            title,
                            if (suedYear) "⏳ Already filed a civil lawsuit this year — age up!"
                            else "Potential Settlement: ${DesiLifeProfile.formatInr(minSettle.toLong())}–${DesiLifeProfile.formatInr(maxSettle.toLong())}"
                        ) {
                            when {
                                suedYear -> {
                                    DesiSoundFX.alert()
                                    "⏳ Court docket allows 1 major civil lawsuit per year!"
                                }
                                engine.money < fee -> {
                                    DesiSoundFX.alert()
                                    "⚠️ Court filing & lawyer fee requires ${DesiLifeProfile.formatInr(fee.toLong())}."
                                }
                                else -> {
                                    save.edit().putBoolean("kt_lawsuit_filed_year", true).apply()
                                    val winChance = (42 + engine.intelligence / 3 + engine.getKarma() / 4 - if (hasRecord) 18 else 0).coerceIn(20, 88)
                                    if (Random.nextInt(100) < winChance) {
                                        val payout = Random.nextInt(minSettle, maxSettle)
                                        save.edit().putInt("kt_lawsuits_won", save.getInt("kt_lawsuits_won", 0) + 1).apply()
                                        engine.applyDelta(
                                            cashDelta = payout - fee,
                                            fameDelta = 5,
                                            happinessDelta = 12,
                                            logText = "⚖️ WON HIGH COURT LAWSUIT ($title)! Awarded ${DesiLifeProfile.formatInr(payout.toLong())} damages!",
                                            celebrate = "LAWSUIT WON!"
                                        )
                                        onDone()
                                        "⚖️ VERDICT IN YOUR FAVOUR! Won ${DesiLifeProfile.formatInr(payout.toLong())} damages!"
                                    } else {
                                        engine.applyDelta(
                                            cashDelta = -fee,
                                            stressDelta = 8,
                                            happinessDelta = -5,
                                            logText = "⚖️ High Court dismissed your civil suit (Lost ${DesiLifeProfile.formatInr(fee.toLong())} legal fees)."
                                        )
                                        onDone()
                                        "📉 Judge dismissed the claim (-${DesiLifeProfile.formatInr(fee.toLong())} legal fees)."
                                    }
                                }
                            }
                        }
                    )
                }

                list.add(
                    DesiLiveHubAction("📚", "Study Indian Constitutional Law (Free)", "Smarts +5%, Karma +3%, boosts lawsuit win rate!") {
                        engine.applyDelta(intelDelta = 5, karmaDelta = 3, stressDelta = -3, logText = "📚 Studied Indian legal rights & constitutional law.")
                        onDone()
                        "📚 Legal acumen sharpened! Smarts +5%, Karma +3%."
                    }
                )
                list.add(
                    DesiLiveHubAction("🤝", "Volunteer for Free Legal Aid Clinic (Free)", "Karma +10%, Happiness +5%, Stress -4%") {
                        engine.applyDelta(karmaDelta = 10, happinessDelta = 5, stressDelta = -4, logText = "🤝 Volunteered at a free legal-aid clinic.")
                        onDone()
                        "🪷 Helped citizens know their rights! Karma +10%."
                    }
                )
                list
            },
            onClose = { onDone() }
        )
    }

    // =========================================================================
    // 7. ANNUAL BIRTHDAY TICK FOR ALL REALISM SYSTEMS
    // =========================================================================

    fun onAnnualUpdate(engine: DesiEngine) {
        val save = engine.save
        // Reset yearly skill/hustle counters
        save.edit()
            .putInt("kt_skill_trains_year", 0)
            .putInt("kt_hustles_year", 0)
            .putBoolean("kt_lawsuit_filed_year", false)
            .apply()

        // 1. Lifestyle housing rent & passive bonuses
        if (engine.age >= 18) {
            when (save.getInt("kt_lifestyle_tier", 0)) {
                1 -> {
                    val rent = 72_000
                    if (engine.money >= rent) {
                        engine.money -= rent
                    } else {
                        engine.setStress(engine.getStress() + 5)
                    }
                }
                2 -> {
                    val rent = 2_40_000
                    if (engine.money >= rent) {
                        engine.money -= rent
                        engine.happiness = (engine.happiness + 5).coerceAtMost(100)
                        engine.setStress(engine.getStress() - 6)
                    } else {
                        save.edit().putInt("kt_lifestyle_tier", 1).apply()
                        engine.addLifeEvent("🏠 Could not afford 2BHK rent—moved to a PG hostel.")
                    }
                }
                3 -> {
                    val rent = 8_40_000
                    if (engine.money >= rent) {
                        engine.money -= rent
                        engine.happiness = (engine.happiness + 10).coerceAtMost(100)
                        DesiLifeProfile.adjustStat(save, "kt_looks", 3)
                        DesiLifeProfile.adjustStat(save, "kt_fame", 2)
                        engine.setStress(engine.getStress() - 12)
                    } else {
                        save.edit().putInt("kt_lifestyle_tier", 2).apply()
                        engine.addLifeEvent("🏡 Downsized from Luxury Villa to a 2BHK apartment.")
                    }
                }
            }
        }

        // 2. Pet aging & joy
        val petName = save.getString("kt_pet_name", "") ?: ""
        if (petName.isNotEmpty()) {
            val newPetAge = save.getInt("kt_pet_age", 1) + 1
            val petHealth = (save.getInt("kt_pet_health", 90) - Random.nextInt(3, 9)).coerceAtLeast(0)
            val ico = save.getString("kt_pet_emoji", "🐕") ?: "🐕"
            if (newPetAge >= 14 || petHealth <= 0) {
                save.edit()
                    .putString("kt_pet_name", "")
                    .putString("kt_pet_breed", "")
                    .apply()
                engine.happiness = (engine.happiness - 12).coerceAtLeast(0)
                engine.addLifeEvent("🕯️ Your beloved pet $petName passed away peacefully after $newPetAge wonderful years.")
            } else {
                save.edit()
                    .putInt("kt_pet_age", newPetAge)
                    .putInt("kt_pet_health", petHealth)
                    .apply()
                engine.happiness = (engine.happiness + 3).coerceAtMost(100)
                engine.setStress(engine.getStress() - 4)
                if (newPetAge % 3 == 0) {
                    engine.addLifeEvent("$ico Celebrated $petName's birthday (Age $newPetAge)!")
                }
            }
        }
    }
}
