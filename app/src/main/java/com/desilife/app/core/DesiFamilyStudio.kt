package com.desilife.app.core

import android.app.Activity
import android.content.SharedPreferences
import com.desilife.app.engine.DesiLifeProfile
import com.desilife.app.engine.LegacyRibbonManager
import com.desilife.app.ui.DesiLiveHubAction
import com.desilife.app.ui.DesiLiveStatPill
import com.desilife.app.ui.DesiSoundFX
import com.desilife.app.ui.DesiTheme
import kotlin.random.Random

object DesiFamilyStudio {

    private val CHILD_NAMES = listOf(
        "Aarav", "Vihaan", "Anaya", "Diya", "Reyansh", "Myra",
        "Advik", "Kiara", "Atharv", "Saanvi", "Vivaan", "Prisha"
    )

    private fun ensureFamilyInitialized(save: SharedPreferences) {
        if (!save.contains("kt_fam_parents_bond")) {
            save.edit()
                .putInt("kt_fam_parents_bond", 82)
                .putInt("kt_fam_sibling_bond", 74)
                .putBoolean("kt_fam_parents_alive", true)
                .putString("kt_fam_sibling_name", listOf("Akka (Elder Sister)", "Anna (Elder Brother)", "Chinnu (Younger Sibling)").random())
                .apply()
        }
    }

    fun getParentsBond(save: SharedPreferences): Int {
        ensureFamilyInitialized(save)
        return save.getInt("kt_fam_parents_bond", 82).coerceIn(0, 100)
    }

    fun getSiblingBond(save: SharedPreferences): Int {
        ensureFamilyInitialized(save)
        return save.getInt("kt_fam_sibling_bond", 74).coerceIn(0, 100)
    }

    fun getGrandchildrenCount(save: SharedPreferences): Int =
        save.getInt("kt_grandchildren_count", 0).coerceAtLeast(0)

    fun getSummary(save: SharedPreferences): String {
        ensureFamilyInitialized(save)
        val kids = LegacyRibbonManager.parseChildren(save).size
        val gkids = getGrandchildrenCount(save)
        val pAlive = save.getBoolean("kt_fam_parents_alive", true)
        return "Parents: ${if (pAlive) "${getParentsBond(save)}%" else "In Memory"} • Kids: $kids" +
            if (gkids > 0) " • Grandkids: $gkids" else ""
    }

    fun openFamilyHouseholdHub(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        val save = engine.save
        ensureFamilyInitialized(save)

        DesiTheme.showLiveActionHub(
            activity = activity,
            title = "👨‍👩‍👧 INDIAN FAMILY & HOUSEHOLD",
            subtitleProvider = {
                val married = save.getBoolean("family_married", false)
                val spouse = save.getString("family_spouse_name", "") ?: ""
                val kids = LegacyRibbonManager.parseChildren(save)
                val spouseTag = if (married && spouse.isNotEmpty()) "Spouse: $spouse" else "Unmarried"
                "$spouseTag • Children: ${kids.size} • Sibling: ${save.getString("kt_fam_sibling_name", "Sibling")}"
            },
            statsProvider = {
                val pAlive = save.getBoolean("kt_fam_parents_alive", true)
                val kids = LegacyRibbonManager.parseChildren(save).size
                listOf(
                    DesiLiveStatPill("🙏 Parents", if (pAlive) "${getParentsBond(save)}%" else "Rest", DesiTheme.GOLD),
                    DesiLiveStatPill("💛 Sibling", "${getSiblingBond(save)}%", DesiTheme.STAT_HAPPY),
                    DesiLiveStatPill("👶 Heirs", "$kids", DesiTheme.STAT_LOOKS)
                )
            },
            actionsProvider = {
                val pAlive = save.getBoolean("kt_fam_parents_alive", true)
                val married = save.getBoolean("family_married", false)
                val kids = LegacyRibbonManager.parseChildren(save)
                val sibName = save.getString("kt_fam_sibling_name", "Sibling") ?: "Sibling"
                val list = mutableListOf<DesiLiveHubAction>()

                if (pAlive) {
                    list.add(
                        DesiLiveHubAction("🙏", "Seek Parents' Blessings & Chai Talk (Free)", "Parents Bond +10%, Karma +6, Stress -10%") {
                            val nb = (getParentsBond(save) + 10).coerceAtMost(100)
                            save.edit().putInt("kt_fam_parents_bond", nb).apply()
                            engine.applyDelta(
                                karmaDelta = 6,
                                stressDelta = -10,
                                happinessDelta = 7,
                                logText = "🙏 Spent a warm evening chatting with Mom & Dad (Bond: $nb%)."
                            )
                            onShellSync()
                            "🙏 Warm blessings from home! Parents Bond $nb%, Stress -10%."
                        }
                    )

                    list.add(
                        DesiLiveHubAction("🎁", "Sponsor Parents' Pilgrimage / Health Checkup (₹15,000)", "Parents Bond +18%, Karma +14, Happiness +12%") {
                            if (engine.money < 15_000) {
                                DesiSoundFX.alert()
                                "⚠️ Requires ₹15,000 cash."
                            } else {
                                val nb = (getParentsBond(save) + 18).coerceAtMost(100)
                                save.edit().putInt("kt_fam_parents_bond", nb).apply()
                                engine.applyDelta(
                                    cashDelta = -15_000,
                                    karmaDelta = 14,
                                    happinessDelta = 12,
                                    stressDelta = -10,
                                    logText = "🎁 Sponsored a joyful pilgrimage & full health checkup for your parents!",
                                    celebrate = "PROUD PARENTS!"
                                )
                                onShellSync()
                                "🪷 Parents are beaming with pride! Karma +14, Bond $nb%."
                            }
                        }
                    )
                }

                list.add(
                    DesiLiveHubAction("🎉", "Hang Out & Treat $sibName (₹1,500)", "Sibling Bond +14%, Happiness +8%, Stress -8%") {
                        if (engine.money < 1_500) {
                            DesiSoundFX.alert()
                            "⚠️ Treating $sibName requires ₹1,500 cash."
                        } else {
                            val nb = (getSiblingBond(save) + 14).coerceAtMost(100)
                            save.edit().putInt("kt_fam_sibling_bond", nb).apply()
                            engine.applyDelta(
                                cashDelta = -1_500,
                                happinessDelta = 8,
                                stressDelta = -8,
                                logText = "🎉 Treated $sibName to food and laughs (Sibling Bond: $nb%)."
                            )
                            onShellSync()
                            "💛 Best sibling energy! Bond rose to $nb%."
                        }
                    }
                )

                if (engine.age >= 20) {
                    val childActionTitle = if (married) "👶 Welcome a Child into the Family!" else "🏠 Adopt a Child (Single Parent)"
                    val childCost = if (married) 12_000 else 35_000
                    list.add(
                        DesiLiveHubAction(
                            "👶",
                            childActionTitle,
                            if (kids.size >= 5) "Blessed with a full house (5 children)!"
                            else "Hospital / paperwork: ${DesiLifeProfile.formatInr(childCost.toLong())} • Continues your Dynasty!"
                        ) {
                            when {
                                kids.size >= 5 -> {
                                    DesiSoundFX.alert()
                                    "You already have 5 wonderful children!"
                                }
                                save.getBoolean("kt_fam_child_year", false) -> {
                                    DesiSoundFX.alert()
                                    "⏳ Already welcomed a child this year. Age up first!"
                                }
                                engine.money < childCost -> {
                                    DesiSoundFX.alert()
                                    "⚠️ Requires ${DesiLifeProfile.formatInr(childCost.toLong())} cash."
                                }
                                else -> {
                                    val existingNames = kids.map { it.name }.toSet()
                                    val newName = CHILD_NAMES.firstOrNull { it !in existingNames } ?: "Aryan"
                                    val raw = save.getString("family_children", "") ?: ""
                                    val token = "$newName (Age 0)"
                                    val updated = if (raw.isBlank()) token else "$raw|$token"
                                    save.edit()
                                        .putString("family_children", updated)
                                        .putBoolean("kt_fam_child_year", true)
                                        .apply()
                                    engine.applyDelta(
                                        cashDelta = -childCost,
                                        happinessDelta = 18,
                                        karmaDelta = 8,
                                        logText = "👶 NAMAKARANA JOY! Welcomed baby $newName into the family!",
                                        celebrate = "WELCOME BABY $newName!"
                                    )
                                    onShellSync()
                                    "🎉 Congratulations! Baby $newName joined your Dynasty!"
                                }
                            }
                        }
                    )
                }

                val gkids = getGrandchildrenCount(save)
                if (gkids > 0) {
                    list.add(
                        DesiLiveHubAction("🍬", "Spoil Your $gkids Grandchild(ren) with Sweets & Toys (₹5,000)", "Happiness +14%, Karma +10%, Stress -14%") {
                            if (engine.money < 5_000) {
                                DesiSoundFX.alert()
                                "⚠️ Gifts & sweets cost ₹5,000."
                            } else {
                                engine.applyDelta(
                                    cashDelta = -5_000,
                                    happinessDelta = 14,
                                    karmaDelta = 10,
                                    stressDelta = -14,
                                    logText = "🍬 Spoiled your $gkids grandchild(ren) with toys, cricket bats & laddoos!"
                                )
                                onShellSync()
                                "💛 Pure grandparent joy! Happiness +14%, Karma +10%, Stress -14%."
                            }
                        }
                    )
                }

                if (kids.isNotEmpty()) {
                    list.add(
                        DesiLiveHubAction("🎓", "Invest in Children's Coaching & Cricket Kit (₹8,000)", "Boosts family pride, Happiness +10%, Karma +6%") {
                            if (engine.money < 8_000) {
                                DesiSoundFX.alert()
                                "⚠️ Requires ₹8,000 cash."
                            } else {
                                engine.applyDelta(
                                    cashDelta = -8_000,
                                    happinessDelta = 10,
                                    karmaDelta = 6,
                                    logText = "🎓 Enrolled your children in top coaching & sports academy!"
                                )
                                onShellSync()
                                "🎓 Your kids are thriving! Happiness +10%, Karma +6%."
                            }
                        }
                    )
                }

                list.add(
                    DesiLiveHubAction("🍛", "Host Grand Sunday Family Feast (₹4,000)", "All family bonds +10%, Stress -12%, Happiness +10%") {
                        if (engine.money < 4_000) {
                            DesiSoundFX.alert()
                            "⚠️ Feast catering costs ₹4,000."
                        } else {
                            save.edit()
                                .putInt("kt_fam_parents_bond", (getParentsBond(save) + 10).coerceAtMost(100))
                                .putInt("kt_fam_sibling_bond", (getSiblingBond(save) + 10).coerceAtMost(100))
                                .apply()
                            engine.applyDelta(
                                cashDelta = -4_000,
                                happinessDelta = 10,
                                stressDelta = -12,
                                karmaDelta = 5,
                                logText = "🍛 Hosted a memorable Sunday family biryani & sweets feast!"
                            )
                            onShellSync()
                            "🍛 Full hearts & full plates! All family bonds boosted!"
                        }
                    }
                )

                list
            },
            onClose = { onShellSync() }
        )
    }

    fun onAnnualUpdate(engine: DesiEngine) {
        val save = engine.save
        ensureFamilyInitialized(save)
        save.edit().putBoolean("kt_fam_child_year", false).apply()

        if (save.getBoolean("kt_fam_parents_alive", true) && engine.age >= 58) {
            if (Random.nextInt(100) < (engine.age - 54) * 3) {
                save.edit().putBoolean("kt_fam_parents_alive", false).apply()
                engine.happiness = (engine.happiness - 14).coerceAtLeast(0)
                engine.addLifeEvent("🕯️ Paid final respects to your beloved parents after a long, blessed life together.")
            }
        }

        // Adult Children Life Milestones & Grandchildren!
        val adultKids = LegacyRibbonManager.parseChildren(save).filter { it.age >= 24 }
        if (adultKids.isNotEmpty()) {
            val gkids = getGrandchildrenCount(save)
            if (gkids < adultKids.size * 2 && Random.nextInt(100) < 22) {
                val parentKid = adultKids.random()
                save.edit().putInt("kt_grandchildren_count", gkids + 1).apply()
                engine.happiness = (engine.happiness + 12).coerceAtMost(100)
                engine.addLifeEvent("👶 GRANDPARENT JOY! Your child ${parentKid.name} (Age ${parentKid.age}) welcomed a baby — you now have ${gkids + 1} grandchild(ren)!")
            }
        }
    }
}
