package com.desilife.app.core

import android.app.Activity
import android.content.SharedPreferences
import com.desilife.app.engine.DesiLifeProfile
import com.desilife.app.ui.DesiLiveHubAction
import com.desilife.app.ui.DesiLiveStatPill
import com.desilife.app.ui.DesiSoundFX
import com.desilife.app.ui.DesiTheme

object DesiPhilanthropyTrust {

    private data class IndianCause(
        val id: String,
        val emoji: String,
        val title: String,
        val costInr: Int,
        val karmaGain: Int,
        val fameGain: Int,
        val impactNote: String
    )

    private val CAUSES = listOf(
        IndianCause("annadanam", "🍛", "Mid-Day Annadanam Community Kitchen", 25_000, 10, 2, "Fed 1,000+ school children & elders"),
        IndianCause("mangrove", "🌿", "Coastal Mangrove & Clean River Drive", 1_00_000, 12, 4, "Planted 10,000 coastal saplings"),
        IndianCause("sports", "🏏", "Rural Youth Cricket & Badminton Academy", 5_00_000, 14, 7, "Built floodlit turf & free coaching kits"),
        IndianCause("schools", "🏫", "Build Rural Smart Classrooms (10 Villages)", 25_00_000, 18, 12, "Equipped 10 government schools with digital labs"),
        IndianCause("hospital", "🏥", "Free Coastal Heart & Trauma Hospital Wing", 1_00_00_000, 25, 18, "Opened a world-class free cardiac care wing")
    )

    fun getTotalDonatedInr(save: SharedPreferences): Long =
        save.getLong("kt_trust_donated", 0L).coerceAtLeast(0L)

    fun getNationalHonour(save: SharedPreferences): String {
        val donated = getTotalDonatedInr(save)
        return when {
            donated >= 5_00_00_000L -> "🇮🇳 Bharat Ratna Nominee"
            donated >= 1_50_00_000L -> "🏅 Padma Bhushan"
            donated >= 30_00_000L -> "🪷 Padma Shri"
            donated >= 1_00_000L -> "🤝 Philanthropist"
            else -> "None yet"
        }
    }

    fun getSummary(save: SharedPreferences): String {
        val d = getTotalDonatedInr(save)
        return if (d <= 0L) {
            "Launch your Charitable Trust & earn Padma Shri → Bharat Ratna!"
        } else {
            "${getNationalHonour(save)} • Donated: ${DesiLifeProfile.formatInr(d)}"
        }
    }

    fun openPhilanthropyHub(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        val save = engine.save
        val trustName = "${engine.playerName.substringBefore(" ")} Foundation"

        DesiTheme.showLiveActionHub(
            activity = activity,
            title = "🪷 $trustName — PHILANTHROPY",
            subtitleProvider = {
                "National Honour: ${getNationalHonour(save)} • Lifetime Giving: ${DesiLifeProfile.formatInr(getTotalDonatedInr(save))}"
            },
            statsProvider = {
                listOf(
                    DesiLiveStatPill("🪷 Karma", "${engine.getKarma()}%", DesiTheme.STAT_HAPPY),
                    DesiLiveStatPill("🌟 Fame", "${engine.getFame()}%", DesiTheme.GOLD),
                    DesiLiveStatPill("💰 Cash", DesiLifeProfile.formatInr(engine.money.toLong()), DesiTheme.STAT_SMARTS)
                )
            },
            actionsProvider = {
                CAUSES.map { c ->
                    DesiLiveHubAction(
                        c.emoji,
                        "${c.title} (${DesiLifeProfile.formatInr(c.costInr.toLong())})",
                        "${c.impactNote} • Karma +${c.karmaGain}, Fame +${c.fameGain}"
                    ) {
                        if (engine.money < c.costInr) {
                            DesiSoundFX.alert()
                            "⚠️ Funding '${c.title}' requires ${DesiLifeProfile.formatInr(c.costInr.toLong())}."
                        } else {
                            val oldHonour = getNationalHonour(save)
                            val newTotal = getTotalDonatedInr(save) + c.costInr.toLong()
                            save.edit().putLong("kt_trust_donated", newTotal).apply()
                            val newHonour = getNationalHonour(save)
                            val upgraded = oldHonour != newHonour && newHonour != "None yet"

                            engine.applyDelta(
                                cashDelta = -c.costInr,
                                karmaDelta = c.karmaGain,
                                fameDelta = c.fameGain + if (upgraded) 10 else 0,
                                happinessDelta = 12,
                                stressDelta = -12,
                                logText = "${c.emoji} $trustName funded '${c.title}' (${DesiLifeProfile.formatInr(c.costInr.toLong())})!" +
                                    if (upgraded) " 🏅 Honoured with $newHonour!" else "",
                                celebrate = if (upgraded) newHonour else "BLESSED GIVING!"
                            )
                            onShellSync()
                            if (upgraded) "🇮🇳 NATIONAL HONOUR UNLOCKED: $newHonour!"
                            else "🪷 ${c.impactNote}! Karma +${c.karmaGain}, Stress -12."
                        }
                    }
                }
            },
            onClose = { onShellSync() }
        )
    }
}
