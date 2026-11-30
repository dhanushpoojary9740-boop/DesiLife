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

object DesiCivicMovements {

    private val CAUSES = listOf(
        Triple("🌊", "Clean Rivers & Zero-Plastic Bharat", "Restore rivers, lakes & coastal beaches across India"),
        Triple("💻", "Gramin Digital & AI Literacy Mission", "Bring free coding & UPI literacy to 10,000 villages"),
        Triple("⚖️", "RTI Transparency & Civic Reform Front", "Champion clean governance & citizen accountability"),
        Triple("🌳", "Western Ghats & Green Canopy Alliance", "Plant 10 million native trees & protect biodiversity")
    )

    fun hasMovement(save: SharedPreferences): Boolean =
        !(save.getString("kt_civ_name", "") ?: "").isEmpty()

    fun getMovementName(save: SharedPreferences): String =
        save.getString("kt_civ_name", "") ?: ""

    fun getVolunteers(save: SharedPreferences): Long =
        save.getLong("kt_civ_vols", 0L).coerceAtLeast(0L)

    fun getReformsPassed(save: SharedPreferences): Int =
        save.getInt("kt_civ_reforms", 0).coerceAtLeast(0)

    private fun fmtVols(v: Long): String = when {
        v >= 10_00_000L -> String.format("%.1fM", v / 1_000_000.0)
        v >= 1_000L -> String.format("%.1fK", v / 1_000.0)
        else -> "$v"
    }

    fun getSummary(save: SharedPreferences): String {
        if (!hasMovement(save)) return "Lead a Grassroots Civic Movement, mobilize volunteers & pass reforms!"
        return "${getMovementName(save)} • ${fmtVols(getVolunteers(save))} Volunteers • ${getReformsPassed(save)} Reform(s)"
    }

    fun openCivicMovementHub(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        if (!DesiWorldSync.guardFreeCitizen(activity, engine, "Bharat Civic Movement HQ")) return
        if (engine.age < 16) {
            DesiTheme.showInfoSheet(activity, "🇮🇳 Bharat Civic Movements", "Founding a civic movement unlocks at age 16!")
            return
        }

        val save = engine.save
        if (!hasMovement(save)) {
            val choices = CAUSES.map { (ico, title, sub) ->
                DesiDialogChoice(ico, "Launch $title", "$sub • Registration & banners: ₹15,000") {
                    if (engine.money < 15_000) {
                        DesiTheme.showInfoSheet(activity, "Seed Budget", "Launching your civic campaign requires ₹15,000 cash.")
                        return@DesiDialogChoice
                    }
                    save.edit()
                        .putString("kt_civ_name", title)
                        .putLong("kt_civ_vols", 120L)
                        .putInt("kt_civ_reforms", 0)
                        .apply()
                    engine.applyDelta(
                        cashDelta = -15_000,
                        karmaDelta = 14,
                        fameDelta = 5,
                        happinessDelta = 12,
                        logText = "$ico Founded the '$title' grassroots civic movement!",
                        celebrate = "MOVEMENT LAUNCHED!"
                    )
                    onShellSync()
                    openCivicMovementHub(activity, engine, onShellSync)
                }
            }
            DesiTheme.showChoiceSheet(
                activity,
                "🇮🇳 LAUNCH A BHARAT CIVIC MOVEMENT",
                "Mobilize citizens, boost Karma & Political Approval, and pass real reforms!",
                choices
            )
            return
        }

        DesiTheme.showLiveActionHub(
            activity = activity,
            title = "🇮🇳 ${getMovementName(save).uppercase()}",
            subtitleProvider = {
                "Volunteers: ${fmtVols(getVolunteers(save))} • Policy Reforms Won: ${getReformsPassed(save)} • Drives yr: ${save.getInt("kt_civ_drives_yr", 0)}/2"
            },
            statsProvider = {
                listOf(
                    DesiLiveStatPill("🤝 Citizens", fmtVols(getVolunteers(save)), DesiTheme.STAT_HAPPY),
                    DesiLiveStatPill("📜 Reforms", "${getReformsPassed(save)}", DesiTheme.GOLD),
                    DesiLiveStatPill("🪷 Karma", "${engine.getKarma()}%", DesiTheme.STAT_SMARTS)
                )
            },
            actionsProvider = {
                val vols = getVolunteers(save)
                val drivesYr = save.getInt("kt_civ_drives_yr", 0)
                val list = mutableListOf<DesiLiveHubAction>()

                list.add(
                    DesiLiveHubAction(
                        "🚶",
                        "Lead Statewide Citizen Padyatra & Drive (Free)",
                        if (drivesYr >= 2) "⏳ Already led 2 major citizen drives this year"
                        else "Grows Volunteers, Karma +10%, Fame +5%, & Political Approval +6%!"
                    ) {
                        if (drivesYr >= 2) {
                            DesiSoundFX.alert()
                            "⏳ Already organized 2 major citizen drives this year. Age up!"
                        } else {
                            val gained = 250L + (vols * 0.30).roundToLong() + engine.getFame() * 20L
                            val newV = vols + gained
                            val ed = save.edit()
                                .putLong("kt_civ_vols", newV)
                                .putInt("kt_civ_drives_yr", drivesYr + 1)
                            if (DesiElectionArena.getOfficeLevel(save) > 0) {
                                ed.putInt("kt_pol_approval", (DesiElectionArena.getApproval(save) + 6).coerceAtMost(100))
                            }
                            ed.apply()
                            engine.applyDelta(
                                karmaDelta = 10,
                                fameDelta = 5,
                                happinessDelta = 10,
                                logText = "🚶 Led a massive citizen padyatra for ${getMovementName(save)} (+${fmtVols(gained)} volunteers)!"
                            )
                            onShellSync()
                            "🇮🇳 Inspiring turnout! +${fmtVols(gained)} citizens joined, Karma +10%."
                        }
                    }
                )

                list.add(
                    DesiLiveHubAction(
                        "📜",
                        "File Supreme Court PIL & Pass National Reform (₹40,000)",
                        "Needs 2,000+ Volunteers (Current: ${fmtVols(vols)}) • Unlocks National Policy Reform!"
                    ) {
                        when {
                            vols < 2_000L -> {
                                DesiSoundFX.alert()
                                "⚠️ Gather 2,000+ citizen volunteers first before filing a national PIL!"
                            }
                            save.getBoolean("kt_civ_pil_yr", false) -> {
                                DesiSoundFX.alert()
                                "⏳ Already passed a policy reform this year. Age up!"
                            }
                            engine.money < 40_000 -> {
                                DesiSoundFX.alert()
                                "⚠️ PIL drafting & public hearings cost ₹40,000 cash."
                            }
                            else -> {
                                val nextRef = getReformsPassed(save) + 1
                                save.edit()
                                    .putInt("kt_civ_reforms", nextRef)
                                    .putBoolean("kt_civ_pil_yr", true)
                                    .apply()
                                DesiWorldSync.pushBreakingHeadline(
                                    save,
                                    "🇮🇳 CITIZEN VICTORY: ${engine.playerName.uppercase()}'S '${getMovementName(save).uppercase()}' PASSES NATIONAL REFORM #$nextRef!"
                                )
                                engine.applyDelta(
                                    cashDelta = -40_000,
                                    karmaDelta = 18,
                                    fameDelta = 12,
                                    happinessDelta = 16,
                                    logText = "📜 HISTORIC REFORM! ${getMovementName(save)} won Supreme Court & Parliament backing for Reform #$nextRef!",
                                    celebrate = "🇮🇳 NATIONAL REFORM!"
                                )
                                onShellSync()
                                "🎉 LANDMARK VICTORY! National Policy Reform #$nextRef enacted!"
                            }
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
        save.edit()
            .putInt("kt_civ_drives_yr", 0)
            .putBoolean("kt_civ_pil_yr", false)
            .apply()
        if (!hasMovement(save)) return
        val vols = getVolunteers(save)
        if (vols >= 1_000L) {
            val grants = (vols * 35L).coerceAtMost(1_50_00_000L).toInt()
            engine.money = (engine.money.toLong() + grants).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
            engine.addLifeEvent("🇮🇳 ${getMovementName(save)} grassroots CSR & citizen grants: +${DesiLifeProfile.formatInr(grants.toLong())}.")
        }
    }
}
