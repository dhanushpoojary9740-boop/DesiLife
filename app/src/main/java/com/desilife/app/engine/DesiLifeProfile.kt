package com.desilife.app.engine

import android.content.Context
import android.content.SharedPreferences
import java.text.NumberFormat
import java.util.Locale
import kotlin.random.Random

enum class SpecialTalent(val displayName: String, val bonusSummary: String) {
    NONE("Balanced (None)", "Standard growth across all paths"),
    CRICKET("Cricket Prodigy", "Faster fame & sports creator growth"),
    ACTING("Born Performer", "Higher viral chance & brand payouts"),
    CODING("Tech Genius", "+12 starting Intelligence & NRI visa boost"),
    CRIME("Street Smart", "Higher resilience in risky paths"),
    POLITICS("Silver Tongue", "Bonus charisma & public influence");

    companion object {
        @JvmStatic
        fun displayLabels(): Array<String> = entries.map { it.displayName }.toTypedArray()

        @JvmStatic
        fun fromIndex(index: Int): SpecialTalent = entries.getOrElse(index) { NONE }

        @JvmStatic
        fun fromName(name: String?): SpecialTalent =
            entries.firstOrNull { it.name == name } ?: NONE
    }
}

data class AnnualTickResult(
    @JvmField val newMoney: Int,
    @JvmField val logMessage: String?
)

object DesiLifeProfile {

    const val PERMANENT_PREFS = "DesiLifePermanent"

    @JvmStatic
    fun initNewLifeProfile(save: SharedPreferences, talent: SpecialTalent, generation: Int) {
        save.edit()
            .putString("kt_talent", talent.name)
            .putInt("kt_generation", generation)
            .putInt("kt_looks", Random.nextInt(48, 92))
            .putInt("kt_fame", 0)
            .putInt("kt_karma", Random.nextInt(48, 76))
            .putInt("kt_willpower", Random.nextInt(45, 85))
            .putInt("kt_discipline", Random.nextInt(45, 85))
            .putString("kt_country", "India")
            .putBoolean("kt_is_nri", false)
            .putInt("kt_nri_years", 0)
            .putBoolean("kt_has_pr", false)
            .putString("kt_will_mode", "SPLIT_EQUALLY")
            .putString("kt_chosen_heir", "")
            .putLong("kt_peak_net_worth", save.getInt("money", 0).toLong())
            .apply()
    }

    @JvmStatic
    fun getTalent(save: SharedPreferences): SpecialTalent =
        SpecialTalent.fromName(save.getString("kt_talent", SpecialTalent.NONE.name))

    @JvmStatic
    fun getGeneration(save: SharedPreferences): Int = save.getInt("kt_generation", 1)

    @JvmStatic
    fun getLooks(save: SharedPreferences): Int = save.getInt("kt_looks", 65)

    @JvmStatic
    fun getFame(save: SharedPreferences): Int = save.getInt("kt_fame", 0)

    @JvmStatic
    fun getKarma(save: SharedPreferences): Int = save.getInt("kt_karma", 55)

    @JvmStatic
    fun getCountry(save: SharedPreferences): String =
        save.getString("kt_country", "India") ?: "India"

    @JvmStatic
    fun isNri(save: SharedPreferences): Boolean = save.getBoolean("kt_is_nri", false)

    @JvmStatic
    fun getLocationBadge(save: SharedPreferences, birthCity: String?): String {
        val country = getCountry(save)
        val gen = getGeneration(save)
        val city = if (birthCity.isNullOrBlank()) "India" else birthCity
        return if (isNri(save)) {
            "Gen #$gen  •  NRI in $country"
        } else {
            "Gen #$gen  •  $city"
        }
    }

    @JvmStatic
    fun adjustStat(save: SharedPreferences, key: String, delta: Int) {
        val current = save.getInt(key, 50)
        save.edit().putInt(key, (current + delta).coerceIn(0, 100)).apply()
    }

    @JvmStatic
    fun formatInr(amount: Long): String {
        val nf = NumberFormat.getNumberInstance(Locale("en", "IN"))
        return "₹${nf.format(amount)}"
    }

    @JvmStatic
    fun computeNetWorth(context: Context, save: SharedPreferences, cash: Int): Long {
        var assets = cash.coerceAtLeast(0).toLong()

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

        val loanPrefs = context.getSharedPreferences("desilife_loan_data", Context.MODE_PRIVATE)
        val debt = save.getInt("loanDebt", 0).coerceAtLeast(0).toLong() +
            save.getInt("business_loan", 0).coerceAtLeast(0).toLong() +
            loanPrefs.getLong("outstanding", 0L).coerceAtLeast(0L)

        val netWorth = assets - debt
        val peak = save.getLong("kt_peak_net_worth", 0L)
        if (netWorth > peak) {
            save.edit().putLong("kt_peak_net_worth", netWorth).apply()
        }
        return netWorth
    }

    @JvmStatic
    fun buildDetailedStatsSummary(
        context: Context,
        save: SharedPreferences,
        playerName: String?,
        ageText: String,
        health: Int,
        happiness: Int,
        intelligence: Int,
        money: Int,
        educationStatus: String?,
        eventCount: Int
    ): String {
        val netWorth = computeNetWorth(context, save, money)
        val peak = maxOf(netWorth, save.getLong("kt_peak_net_worth", netWorth))
        val talent = getTalent(save)
        val country = getCountry(save)
        val nriTag = if (isNri(save)) {
            if (save.getBoolean("kt_has_pr", false)) " (PR / Citizen)" else " (NRI)"
        } else ""

        return buildString {
            append("Name: ${playerName ?: "Player"}\n")
            append("Generation: #${getGeneration(save)}\n")
            append("Age: $ageText\n")
            append("Location: $country$nriTag\n")
            append("Special Talent: ${talent.displayName}\n\n")
            append("Health: $health%\n")
            append("Happiness: $happiness%\n")
            append("Intelligence: $intelligence%\n")
            append("Looks: ${getLooks(save)}%\n")
            append("Fame: ${getFame(save)}%\n")
            append("Karma (Hidden): ${getKarma(save)}%\n\n")
            append("Cash on Hand: ${formatInr(money.toLong())}\n")
            append("Current Net Worth: ${formatInr(netWorth)}\n")
            append("Peak Net Worth: ${formatInr(peak)}\n")
            append("Education: ${educationStatus ?: "Not enrolled"}\n")
            append("Recorded Life Events: $eventCount")
        }
    }
}
