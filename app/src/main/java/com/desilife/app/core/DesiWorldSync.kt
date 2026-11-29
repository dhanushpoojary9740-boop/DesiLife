package com.desilife.app.core

import android.app.Activity
import android.content.Context
import android.content.SharedPreferences
import com.desilife.app.ui.DesiSoundFX
import com.desilife.app.ui.DesiTheme
import kotlin.math.roundToInt

/**
 * Central Single-Player Synchronization Coordinator.
 * Guarantees that every section in DesiLife shares ONE unified player state:
 * - True Unified Net Worth (all 8 modern empires + legacy balances - all loans)
 * - Prison Lockdown Enforcement across outside-world hubs
 * - Criminal Record Security Clearance & CIBIL impact
 * - Real Annual Taxable Income tracking for FY 2026-27 ITR
 * - All 4 Vedic Horoscope Buffs (LAKSHMI, VIDYA, RAJ, SHANTI) active everywhere
 * - Education Degree / Master's salary & progression multipliers
 * - Instant Cross-System Breaking News Ticker updates
 */
object DesiWorldSync {

    // =========================================================================
    // 1. SINGLE SOURCE OF TRUTH — TRUE UNIFIED NET WORTH
    // =========================================================================

    @JvmStatic
    fun computeTrueTotalNetWorth(context: Context, save: SharedPreferences, cash: Int): Long {
        var assets = cash.coerceAtLeast(0).toLong()

        // Legacy Bank, Investments, Properties, Businesses & Personal Assets
        val bankPrefs = context.getSharedPreferences("desilife_bank_data", Context.MODE_PRIVATE)
        assets += bankPrefs.getLong("savings", 0L).coerceAtLeast(0L)
        assets += bankPrefs.getLong("current", 0L).coerceAtLeast(0L)
        assets += bankPrefs.getLong("fd_principal", 0L).coerceAtLeast(0L)
        assets += bankPrefs.getLong("rd_balance", 0L).coerceAtLeast(0L)

        val invPrefs = context.getSharedPreferences("desilife_investment_data", Context.MODE_PRIVATE)
        val invCount = invPrefs.getInt("investment_count", 0)
        for (i in 0 until invCount) {
            assets += invPrefs.getLong("investment_value_$i", 0L).coerceAtLeast(0L)
        }

        val propCount = save.getInt("property_count", 0)
        for (i in 0 until propCount) {
            assets += save.getInt("property_${i}_value", 0).coerceAtLeast(0).toLong()
        }

        val bizCount = save.getInt("business_count", 0)
        for (i in 0 until bizCount) {
            val fields = (save.getString("business_$i", "") ?: "").split("|")
            if (fields.size > 6) {
                assets += (fields[6].toLongOrNull() ?: 0L).coerceAtLeast(0L)
            }
        }

        assets += save.getInt("houseValue", 0).coerceAtLeast(0).toLong()
        assets += save.getInt("vehicleValue", 0).coerceAtLeast(0).toLong()

        // ALL 8 Modern Kotlin Empires (100% synced for Dashboard, Profile, Ribbons & Heir Inheritance!)
        assets += DesiRealismManager.getBullionValueInr(save)
        assets += DesiStartupTank.getFounderEquityValueInr(save)
        assets += DesiLuxuryGarage.getTotalLuxuryValueInr(save)
        assets += DesiBlackMarket.getMuseumValueInr(save)
        assets += DesiWealthTerminal.getPortfolioValueInr(save)
        assets += DesiLandlordEmpire.getTotalRealEstateValueInr(save)
        assets += DesiBankingVault.getTotalDepositsInr(save)
        assets += DesiBusinessFranchise.getTotalValuationInr(save)

        // All Liabilities (Legacy + Modern Banking Vault Loans)
        val loanPrefs = context.getSharedPreferences("desilife_loan_data", Context.MODE_PRIVATE)
        val debt = save.getInt("loanDebt", 0).coerceAtLeast(0).toLong() +
            save.getInt("business_loan", 0).coerceAtLeast(0).toLong() +
            loanPrefs.getLong("outstanding", 0L).coerceAtLeast(0L) +
            DesiBankingVault.getLoanOutstanding(save)

        val netWorth = assets - debt
        val peak = save.getLong("kt_peak_net_worth", 0L)
        if (netWorth > peak) {
            save.edit().putLong("kt_peak_net_worth", netWorth).apply()
        }
        return netWorth
    }

    // =========================================================================
    // 2. PRISON LOCKDOWN & CRIMINAL RECORD REALISM
    // =========================================================================

    @JvmStatic
    fun getPrisonYearsLeft(save: SharedPreferences): Int =
        save.getInt("kt_prison_years_left", 0).coerceAtLeast(0)

    @JvmStatic
    fun isJailed(save: SharedPreferences): Boolean = getPrisonYearsLeft(save) > 0

    @JvmStatic
    fun hasCriminalRecord(save: SharedPreferences): Boolean =
        save.getBoolean("criminal_record", false)

    /**
     * Blocks outside-world activities while the player is locked inside Central Jail.
     * Returns true if allowed to proceed; false if blocked (and shows realistic prison notice).
     */
    fun guardFreeCitizen(activity: Activity, engine: DesiEngine, activityName: String): Boolean {
        val yrs = getPrisonYearsLeft(engine.save)
        if (yrs <= 0) return true
        DesiSoundFX.alert()
        DesiTheme.showInfoSheet(
            activity,
            "⛓️ Locked in Central Jail ($yrs yr${if (yrs == 1) "" else "s"} left)",
            "You cannot access $activityName while serving a prison sentence!\n\n" +
                "Open Central Jail to file Emergency High Court Bail, attempt a 60fps Prison Break, or age up to complete your sentence."
        )
        return false
    }

    /**
     * Propagates criminal arrest consequences across Banking (CIBIL), Relationships & Breaking News.
     */
    fun onArrestConsequence(save: SharedPreferences, reason: String) {
        val oldCibil = DesiBankingVault.getCibil(save)
        val newCibil = (oldCibil - 55).coerceAtLeast(300)
        val oldPartnerBond = save.getInt("kt_partner_bond", 70)
        save.edit()
            .putInt("kt_cibil_score", newCibil)
            .putInt("kt_partner_bond", (oldPartnerBond - 12).coerceAtLeast(0))
            .putString("kt_breaking_headline", "🚨 BREAKING: ${save.getString("name", "CITIZEN")?.uppercase()} ARRESTED — $reason  •  CIBIL DROPPED TO $newCibil")
            .apply()
    }

    // =========================================================================
    // 3. REAL ANNUAL TAXABLE INCOME TRACKER (Feeds FY 2026-27 ITR!)
    // =========================================================================

    @JvmStatic
    fun recordAnnualIncome(save: SharedPreferences, amountInr: Long) {
        if (amountInr <= 0L) return
        val cur = save.getLong("kt_annual_income_earned", 0L).coerceAtLeast(0L)
        save.edit().putLong("kt_annual_income_earned", cur + amountInr).apply()
    }

    @JvmStatic
    fun getAnnualIncome(save: SharedPreferences): Long =
        save.getLong("kt_annual_income_earned", 0L).coerceAtLeast(0L)

    @JvmStatic
    fun resetAnnualIncome(save: SharedPreferences) {
        save.edit().putLong("kt_annual_income_earned", 0L).apply()
    }

    // =========================================================================
    // 4. EDUCATION & VEDIC YOGA GLOBAL MODIFIERS
    // =========================================================================

    fun getEducationSalaryMultiplier(engine: DesiEngine): Double = when {
        engine.masterCompleted -> 1.30
        engine.degreeCompleted -> 1.15
        engine.pucPassed -> 1.05
        else -> 1.00
    }

    /**
     * Transforms raw stat deltas using active Vedic Horoscope Yogas so astrology genuinely shapes your entire life!
     */
    fun applyActiveYogaToDeltas(
        save: SharedPreferences,
        cashDelta: Int,
        intelDelta: Int,
        fameDelta: Int,
        stressDelta: Int
    ): IntArray {
        val buff = DesiAstrologyHub.getActiveBuff(save)
        var c = cashDelta
        var i = intelDelta
        var f = fameDelta
        var s = stressDelta

        when (buff) {
            "LAKSHMI" -> if (c > 0) c = (c * 1.15).roundToInt()
            "VIDYA" -> if (i > 0) i = (i * 1.40).roundToInt().coerceAtLeast(i + 1)
            "RAJ" -> if (f > 0) f = (f * 1.35).roundToInt().coerceAtLeast(f + 1)
            "SHANTI" -> if (s > 0) s = (s * 0.60).roundToInt()
        }
        return intArrayOf(c, i, f, s)
    }

    // =========================================================================
    // 5. LIVE BREAKING NEWS BROADCASTER (Cross-Section Live Ticker Sync)
    // =========================================================================

    fun pushBreakingHeadline(save: SharedPreferences, headline: String) {
        if (headline.isBlank()) return
        save.edit().putString("kt_breaking_headline", headline.trim()).apply()
    }
}
