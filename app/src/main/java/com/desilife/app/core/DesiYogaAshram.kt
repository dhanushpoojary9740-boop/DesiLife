package com.desilife.app.core

import android.app.Activity
import android.content.SharedPreferences
import com.desilife.app.engine.DesiLifeProfile
import com.desilife.app.ui.DesiDialogChoice
import com.desilife.app.ui.DesiLiveHubAction
import com.desilife.app.ui.DesiLiveStatPill
import com.desilife.app.ui.DesiSoundFX
import com.desilife.app.ui.DesiTheme
import kotlin.math.roundToLong
import kotlin.random.Random

object DesiYogaAshram {

    private val LOCATIONS = listOf(
        "🏔️ Rishikesh Ganga Ashram",
        "🌊 Gokarna Coastal Yoga Peetha",
        "🌲 Coorg Misty Dhyana Sanctuary",
        "🪷 Varanasi Veda & Pranayama Retreat"
    )

    private data class AyurvedicElixir(
        val id: String,
        val emoji: String,
        val name: String,
        val costInr: Int,
        val effectDesc: String,
        val health: Int,
        val happy: Int,
        val intel: Int,
        val looks: Int,
        val stress: Int,
        val karma: Int
    )

    private val ELIXIRS = listOf(
        AyurvedicElixir("ashwagandha", "🌿", "Himalayan Ashwagandha Vitality Tonic", 3_500, "Health +14%, Stress -22%, Happy +6%", 14, 6, 0, 0, -22, 2),
        AyurvedicElixir("brahmi", "🧠", "Pure Brahmi & Shankhpushpi Focus Elixir", 4_500, "Smarts +10%, Stress -10%, Clarity boost", 2, 4, 10, 0, -10, 3),
        AyurvedicElixir("kumkumadi", "✨", "Kashmiri Saffron Kumkumadi Glow Lepam", 5_500, "Looks +12%, Happiness +8%", 0, 8, 0, 12, -6, 1),
        AyurvedicElixir("soma_tea", "🪷", "Sacred Himalayan Tulsi & Soma Bliss Tea", 4_000, "Happiness +16%, Karma +12%, Stress -25%", 4, 16, 2, 2, -25, 12)
    )

    fun hasAshram(save: SharedPreferences): Boolean =
        !(save.getString("kt_ashram_name", "") ?: "").isEmpty()

    fun getAshramName(save: SharedPreferences): String =
        save.getString("kt_ashram_name", "") ?: ""

    fun getDisciples(save: SharedPreferences): Long =
        save.getLong("kt_ashram_disciples", 0L).coerceAtLeast(0L)

    fun getPurity(save: SharedPreferences): Int =
        save.getInt("kt_ashram_purity", 85).coerceIn(0, 100)

    fun getAshramValuationInr(save: SharedPreferences): Long {
        if (!hasAshram(save)) return 0L
        return 6_00_000L + (getDisciples(save) * 450L).coerceAtMost(50_00_00_000L)
    }

    private fun fmtCount(v: Long): String = when {
        v >= 10_00_000L -> String.format("%.1fM", v / 1_000_000.0)
        v >= 1_000L -> String.format("%.1fK", v / 1_000.0)
        else -> "$v"
    }

    fun getSummary(save: SharedPreferences): String {
        if (!hasAshram(save)) return "Build a Himalayan Yoga Ashram, brew Ayurvedic Elixirs & guide disciples!"
        return "${getAshramName(save)} • ${fmtCount(getDisciples(save))} Disciples • Dharma ${getPurity(save)}%"
    }

    fun openAshramHub(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        if (!DesiWorldSync.guardFreeCitizen(activity, engine, "Himalayan Yoga Ashram")) return
        if (engine.age < 18) {
            DesiTheme.showInfoSheet(activity, "✨ Himalayan Yoga Ashram", "Founding a wellness ashram & Ayurvedic apothecary unlocks at age 18!")
            return
        }

        val save = engine.save
        if (!hasAshram(save)) {
            val choices = LOCATIONS.map { loc ->
                DesiDialogChoice("🪷", "Found $loc", "Land & meditation hall setup: ₹3,50,000") {
                    if (engine.money < 3_50_000) {
                        DesiTheme.showInfoSheet(activity, "Ashram Trust", "Setting up your meditation sanctuary requires ₹3,50,000.")
                        return@DesiDialogChoice
                    }
                    val clean = loc.substringAfter(" ")
                    save.edit()
                        .putString("kt_ashram_name", clean)
                        .putLong("kt_ashram_disciples", 65L)
                        .putInt("kt_ashram_purity", 88)
                        .apply()
                    engine.applyDelta(
                        cashDelta = -3_50_000,
                        karmaDelta = 15,
                        stressDelta = -20,
                        happinessDelta = 14,
                        fameDelta = 4,
                        logText = "🪷 Founded '$clean' — seekers from across India began arriving!",
                        celebrate = "ASHRAM FOUNDED!"
                    )
                    onShellSync()
                    openAshramHub(activity, engine, onShellSync)
                }
            }
            DesiTheme.showChoiceSheet(
                activity,
                "✨ FOUND YOUR YOGA ASHRAM & MYSTIC SANCTUARY",
                "Walk the path of Pure Dharma or build a Global Wellness Movement!",
                choices
            )
            return
        }

        DesiTheme.showLiveActionHub(
            activity = activity,
            title = "✨ ${getAshramName(save).uppercase()}",
            subtitleProvider = {
                val pathTag = if (getPurity(save) >= 60) "🪷 Pure Spiritual Dharma" else "💎 Commercial Mega-Guru"
                "$pathTag • Disciples: ${fmtCount(getDisciples(save))} • Elixirs brewed yr: ${save.getInt("kt_ashram_elixirs_yr", 0)}/2"
            },
            statsProvider = {
                listOf(
                    DesiLiveStatPill("🙏 Seekers", fmtCount(getDisciples(save)), DesiTheme.GOLD),
                    DesiLiveStatPill("🪷 Dharma", "${getPurity(save)}%", if (getPurity(save) >= 60) DesiTheme.STAT_HAPPY else DesiTheme.SAFFRON),
                    DesiLiveStatPill("🌿 Stress", "${engine.getStress()}%", DesiTheme.STAT_SMARTS)
                )
            },
            actionsProvider = {
                val curD = getDisciples(save)
                val purity = getPurity(save)
                val retreatsYr = save.getInt("kt_ashram_retreats_yr", 0)
                val elixirsYr = save.getInt("kt_ashram_elixirs_yr", 0)
                val list = mutableListOf<DesiLiveHubAction>()

                list.add(
                    DesiLiveHubAction(
                        "🧘",
                        "Host Free Sunrise Pranayama & Satsang (Pure Dharma)",
                        if (retreatsYr >= 2) "Max 2 major retreats per year — age up!"
                        else "Grows loyal disciples, Dharma +10%, Karma +12%, Stress -18%"
                    ) {
                        if (retreatsYr >= 2) {
                            DesiSoundFX.alert()
                            "⏳ Already hosted 2 major ashram retreats this year!"
                        } else {
                            val gained = (120L + (curD * 0.28).roundToLong() + engine.getFame() * 15L)
                            val newD = curD + gained
                            save.edit()
                                .putLong("kt_ashram_disciples", newD)
                                .putInt("kt_ashram_purity", (purity + 10).coerceAtMost(100))
                                .putInt("kt_ashram_retreats_yr", retreatsYr + 1)
                                .apply()
                            engine.applyDelta(
                                karmaDelta = 12,
                                stressDelta = -18,
                                happinessDelta = 10,
                                fameDelta = 4,
                                logText = "🧘 Led a serene Sunrise Pranayama Satsang at ${getAshramName(save)} (+${fmtCount(gained)} seekers)!"
                            )
                            onShellSync()
                            "🪷 Deep peace! +${fmtCount(gained)} seekers joined, Karma +12, Stress -18%."
                        }
                    }
                )

                list.add(
                    DesiLiveHubAction(
                        "💎",
                        "Launch Global VIP Wellness Summit & Merch",
                        if (retreatsYr >= 2) "Max 2 major retreats per year — age up!"
                        else "Huge ₹ Gurudakshina donations & Fame (+8), lowers Dharma (-14%)"
                    ) {
                        if (retreatsYr >= 2) {
                            DesiSoundFX.alert()
                            "⏳ Already hosted 2 major events this year!"
                        } else {
                            val gained = (260L + (curD * 0.42).roundToLong() + engine.getFame() * 25L)
                            val newD = curD + gained
                            val donation = (75_000L + newD * 95L).coerceAtMost(2_50_00_000L).toInt()
                            val newP = (purity - 14).coerceAtLeast(10)
                            save.edit()
                                .putLong("kt_ashram_disciples", newD)
                                .putInt("kt_ashram_purity", newP)
                                .putInt("kt_ashram_retreats_yr", retreatsYr + 1)
                                .apply()
                            if (newD >= 25_000L) {
                                DesiWorldSync.pushBreakingHeadline(
                                    save,
                                    "✨ GLOBAL WELLNESS WAVE: ${engine.playerName.uppercase()}'S ${getAshramName(save).uppercase()} REACHES ${fmtCount(newD)} FOLLOWERS!"
                                )
                            }
                            engine.applyDelta(
                                cashDelta = donation,
                                fameDelta = 8,
                                happinessDelta = 9,
                                karmaDelta = -4,
                                logText = "💎 Hosted a packed Global VIP Wellness Summit (+${DesiLifeProfile.formatInr(donation.toLong())}, +${fmtCount(gained)} followers).",
                                celebrate = "GLOBAL RETREAT!"
                            )
                            onShellSync()
                            "✨ Global summit sold out! +${DesiLifeProfile.formatInr(donation.toLong())} & +${fmtCount(gained)} followers!"
                        }
                    }
                )

                // Ayurvedic & Mystic Elixirs Apothecary
                ELIXIRS.forEach { el ->
                    list.add(
                        DesiLiveHubAction(
                            el.emoji,
                            "Brew & Drink: ${el.name} (${DesiLifeProfile.formatInr(el.costInr.toLong())})",
                            if (elixirsYr >= 2) "⏳ Already brewed 2 mystic elixirs this year" else el.effectDesc
                        ) {
                            when {
                                elixirsYr >= 2 -> {
                                    DesiSoundFX.alert()
                                    "⏳ Max 2 potent Ayurvedic elixirs per year to keep body balanced!"
                                }
                                engine.money < el.costInr -> {
                                    DesiSoundFX.alert()
                                    "⚠️ Rare Himalayan herbs cost ${DesiLifeProfile.formatInr(el.costInr.toLong())}."
                                }
                                else -> {
                                    save.edit().putInt("kt_ashram_elixirs_yr", elixirsYr + 1).apply()
                                    engine.applyDelta(
                                        cashDelta = -el.costInr,
                                        healthDelta = el.health,
                                        happinessDelta = el.happy,
                                        intelDelta = el.intel,
                                        looksDelta = el.looks,
                                        stressDelta = el.stress,
                                        karmaDelta = el.karma,
                                        logText = "${el.emoji} Brewed and consumed ${el.name} at ${getAshramName(save)}!"
                                    )
                                    onShellSync()
                                    "✨ Pure Himalayan alchemy! ${el.effectDesc}"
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

    fun onAnnualUpdate(engine: DesiEngine) {
        val save = engine.save
        save.edit()
            .putInt("kt_ashram_retreats_yr", 0)
            .putInt("kt_ashram_elixirs_yr", 0)
            .apply()
        if (!hasAshram(save)) return

        val disciples = getDisciples(save)
        val purity = getPurity(save)
        val ratePerSeeker = if (purity >= 60) 65L else 145L
        val annualOfferings = (disciples * ratePerSeeker).coerceIn(25_000L, 4_50_00_000L).toInt()
        engine.money = (engine.money.toLong() + annualOfferings).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
        engine.addLifeEvent("✨ ${getAshramName(save)} annual Gurudakshina & retreat offerings (${fmtCount(disciples)} seekers): +${DesiLifeProfile.formatInr(annualOfferings.toLong())}!")

        // Media scrutiny risk if running purely commercial low-Dharma ashram
        if (purity < 35 && Random.nextInt(100) < 28) {
            val legalCost = minOf(engine.money, 2_50_000)
            engine.money -= legalCost
            engine.setStress(engine.getStress() + 10)
            engine.addLifeEvent("📺 Media Controversy: Critics questioned commercial pricing at ${getAshramName(save)} (-${DesiLifeProfile.formatInr(legalCost.toLong())} PR/audit).")
        }
    }
}
