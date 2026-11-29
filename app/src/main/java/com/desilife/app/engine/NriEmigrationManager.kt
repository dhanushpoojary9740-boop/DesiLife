package com.desilife.app.engine

import android.app.Activity
import android.content.SharedPreferences
import com.desilife.app.core.DesiWorldSync
import com.desilife.app.ui.DesiDialogChoice
import com.desilife.app.ui.DesiSoundFX
import com.desilife.app.ui.DesiTheme
import kotlin.random.Random

object NriEmigrationManager {

    fun interface NriCallback {
        fun onUpdate(newMoney: Int, newHappiness: Int, eventText: String)
    }

    private data class Destination(
        val country: String,
        val visaFeeInr: Int,
        val annualBonusInr: Int,
        val minIntel: Int,
        val baseApprovalChance: Int
    )

    private val DESTINATIONS = listOf(
        Destination("UAE (Dubai)", 1_20_000, 3_20_000, 40, 78),
        Destination("Canada", 3_50_000, 4_80_000, 55, 65),
        Destination("United Kingdom", 4_00_000, 5_20_000, 60, 62),
        Destination("Germany", 2_80_000, 4_60_000, 60, 68),
        Destination("Singapore", 2_50_000, 5_00_000, 65, 60),
        Destination("Australia", 3_80_000, 5_10_000, 58, 64),
        Destination("United States (H-1B)", 5_50_000, 8_50_000, 70, 45)
    )

    @JvmStatic
    fun openNriHub(
        activity: Activity,
        save: SharedPreferences,
        age: Int,
        money: Int,
        intelligence: Int,
        happiness: Int,
        degreeCompleted: Boolean,
        callback: NriCallback
    ) {
        if (DesiWorldSync.isJailed(save)) {
            DesiSoundFX.alert()
            DesiTheme.showInfoSheet(activity, "⛓️ Passport Impounded", "You cannot apply for visas or leave India while in Central Jail!")
            return
        }
        if (age < 18) {
            DesiTheme.showInfoSheet(activity, "✈️ NRI & Global Migration", "Emigration and international work visas unlock at age 18.")
            return
        }

        val isNri = DesiLifeProfile.isNri(save)
        val country = DesiLifeProfile.getCountry(save)
        val yearsAbroad = save.getInt("kt_nri_years", 0)
        val hasPr = save.getBoolean("kt_has_pr", false)

        if (!isNri) {
            val choices = DESTINATIONS.map { dest ->
                DesiDialogChoice(
                    "✈️",
                    dest.country,
                    "Visa & Flight: ${DesiLifeProfile.formatInr(dest.visaFeeInr.toLong())} • Forex Bonus: +${DesiLifeProfile.formatInr(dest.annualBonusInr.toLong())}/yr (Min Intel ${dest.minIntel})"
                ) {
                    attemptEmigration(activity, save, dest, money, intelligence, happiness, degreeCompleted, callback)
                }
            }
            DesiTheme.showChoiceSheet(
                activity,
                "✈️ APPLY FOR WORK VISA / EMIGRATE",
                "Degree, high Smarts & Coding Talent boost visa approval odds!",
                choices
            )
        } else {
            val statusSub = "Living in $country ($yearsAbroad yrs)" +
                if (hasPr) " • Permanent Residency Granted ✓" else " • Work Visa (PR unlocks at 5 yrs)"
            DesiTheme.showChoiceSheet(
                activity,
                "✈️ NRI LIFE — $country",
                statusSub,
                listOf(
                    DesiDialogChoice("💸", "Send Remittance Home to India (₹50,000)", "Karma +6%, Happiness +6%") {
                        if (money < 50_000) {
                            DesiTheme.showInfoSheet(activity, "Insufficient Funds", "You need ₹50,000 cash to send a family remittance.")
                        } else {
                            DesiLifeProfile.adjustStat(save, "kt_karma", 6)
                            val msg = "Sent ₹50,000 remittance home to family in India (+Karma, +Happiness)."
                            callback.onUpdate(money - 50_000, (happiness + 6).coerceAtMost(100), msg)
                            DesiTheme.showInfoSheet(activity, "💸 Remittance Sent", msg)
                        }
                    },
                    DesiDialogChoice("🇮🇳", "Return to India (Swades Homecoming)", "Move back home after $yearsAbroad years abroad") {
                        save.edit()
                            .putString("kt_country", "India")
                            .putBoolean("kt_is_nri", false)
                            .apply()
                        val msg = "Moved back home to India after $yearsAbroad years in $country."
                        callback.onUpdate(money, (happiness + 8).coerceAtMost(100), msg)
                        DesiTheme.showInfoSheet(activity, "🇮🇳 Welcome Home!", msg)
                    }
                )
            )
        }
    }

    private fun attemptEmigration(
        activity: Activity,
        save: SharedPreferences,
        dest: Destination,
        money: Int,
        intelligence: Int,
        happiness: Int,
        degreeCompleted: Boolean,
        callback: NriCallback
    ) {
        if (money < dest.visaFeeInr) {
            DesiTheme.showInfoSheet(
                activity,
                "Insufficient Cash",
                "Relocating to ${dest.country} requires ${DesiLifeProfile.formatInr(dest.visaFeeInr.toLong())}."
            )
            return
        }
        if (save.getBoolean("criminal_record", false)) {
            DesiTheme.showInfoSheet(
                activity,
                "🚨 Visa Rejected",
                "Your criminal record caused ${dest.country} immigration to reject your visa. Clear your record at the High Court Hub first!"
            )
            return
        }

        var chance = dest.baseApprovalChance
        if (degreeCompleted) chance += 15
        if (intelligence >= dest.minIntel) chance += 10 else chance -= 20
        if (DesiLifeProfile.getTalent(save) == SpecialTalent.CODING) chance += 12
        chance = chance.coerceIn(15, 95)

        val approved = Random.nextInt(100) < chance
        val newMoney = (money - dest.visaFeeInr).coerceAtLeast(0)

        if (approved) {
            save.edit()
                .putString("kt_country", dest.country)
                .putBoolean("kt_is_nri", true)
                .putInt("kt_nri_years", 0)
                .putInt("kt_nri_annual_bonus", dest.annualBonusInr)
                .putBoolean("kt_has_pr", false)
                .apply()

            val msg = "✈️ Visa Approved! You relocated to ${dest.country} as an NRI."
            callback.onUpdate(newMoney, (happiness + 12).coerceAtMost(100), msg)
            DesiTheme.showInfoSheet(activity, "✈️ Visa Approved!", msg)
        } else {
            val msg = "Your visa application for ${dest.country} was rejected (non-refundable fees: ${DesiLifeProfile.formatInr(dest.visaFeeInr.toLong())})."
            callback.onUpdate(newMoney, (happiness - 6).coerceAtLeast(0), msg)
            DesiTheme.showInfoSheet(activity, "Visa Rejected", msg)
        }
    }

    @JvmStatic
    fun applyAnnualNriUpdate(save: SharedPreferences, currentMoney: Int): AnnualTickResult {
        if (!DesiLifeProfile.isNri(save)) return AnnualTickResult(currentMoney, null)

        val years = save.getInt("kt_nri_years", 0) + 1
        val country = DesiLifeProfile.getCountry(save)
        val bonus = save.getInt("kt_nri_annual_bonus", 3_00_000)
        val hadPr = save.getBoolean("kt_has_pr", false)

        val editor = save.edit().putInt("kt_nri_years", years)
        var prMsg = ""
        if (years >= 5 && !hadPr) {
            editor.putBoolean("kt_has_pr", true)
            prMsg = " Earned Permanent Residency in $country!"
        }
        editor.apply()

        val updatedMoney = (currentMoney.toLong() + bonus).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
        return AnnualTickResult(
            updatedMoney,
            "NRI forex savings bonus in $country: +${DesiLifeProfile.formatInr(bonus.toLong())}.$prMsg"
        )
    }
}
