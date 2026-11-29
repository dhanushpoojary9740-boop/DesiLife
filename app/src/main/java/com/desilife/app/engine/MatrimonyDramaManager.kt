package com.desilife.app.engine

import android.app.Activity
import android.app.AlertDialog
import android.content.SharedPreferences
import kotlin.random.Random

object MatrimonyDramaManager {

    fun interface RomanceCallback {
        fun onUpdate(newMoney: Int, newHappiness: Int, eventText: String)
    }

    private val FEMALE_NAMES = listOf("Ananya", "Meera", "Diya", "Kavya", "Riya", "Sneha", "Nisha", "Aditi", "Pooja", "Tanvi")
    private val MALE_NAMES = listOf("Rohan", "Karthik", "Vikram", "Arjun", "Siddharth", "Nikhil", "Aditya", "Rahul", "Varun", "Pranav")
    private val SURNAMES = listOf("Nair", "Kulkarni", "Shetty", "Sharma", "Verma", "Reddy", "Iyer", "Patel", "Rao", "Kapoor")

    @JvmStatic
    fun openRomanceHub(
        activity: Activity,
        save: SharedPreferences,
        age: Int,
        playerGender: String,
        money: Int,
        happiness: Int,
        callback: RomanceCallback
    ) {
        if (age < 18) {
            showAlert(activity, "💍 Romance & Matrimony", "Dating apps and arranged marriage matches unlock at age 18.")
            return
        }

        val isMarried = save.getBoolean("family_married", false)
        var partnerName = save.getString("kt_partner_name", "") ?: ""
        if (isMarried && partnerName.isEmpty()) {
            partnerName = save.getString("family_spouse_name", "Partner") ?: "Partner"
            save.edit()
                .putString("kt_partner_name", partnerName)
                .putInt("kt_partner_bond", 75)
                .putInt("kt_partner_loyalty", 70)
                .putInt("kt_partner_craziness", 35)
                .apply()
        }

        if (partnerName.isEmpty()) {
            val options = arrayOf(
                "📱 Browse Dating App (Modern Match)",
                "🪔 Family Arranged Marriage / Matrimony Rishta"
            )
            AlertDialog.Builder(activity)
                .setTitle("💍 Romance & Matrimony")
                .setItems(options) { _, which ->
                    proposeMatch(activity, save, playerGender, isArranged = (which == 1), money, happiness, callback)
                }
                .setNegativeButton("Close", null)
                .show()
        } else {
            val bond = save.getInt("kt_partner_bond", 70)
            val statusLabel = if (isMarried) "Married to $partnerName • Bond: $bond%" else "Dating $partnerName • Bond: $bond%"
            val actions = mutableListOf(
                statusLabel,
                "☕ Cafe Date Night (₹2,000)",
                "🏖️ Goa / Manali Couple Getaway (₹35,000)",
                "💎 Gift Gold Jewellery (₹75,000)",
                "💬 Deep Heart-to-Heart Talk (Free)"
            )
            if (!isMarried) {
                actions.add("💒 Propose & Plan Indian Wedding")
                actions.add("💔 Break Up")
            } else {
                actions.add("⚖️ File for Divorce")
            }

            AlertDialog.Builder(activity)
                .setTitle("❤️ Partner — $partnerName")
                .setItems(actions.toTypedArray()) { _, which ->
                    when (which) {
                        1 -> spendTime(activity, save, partnerName, 2_000, 8, 5, "Cafe Date Night", money, happiness, callback)
                        2 -> spendTime(activity, save, partnerName, 35_000, 18, 10, "Goa/Manali Trip", money, happiness, callback)
                        3 -> spendTime(activity, save, partnerName, 75_000, 22, 8, "Gold Jewellery Gift", money, happiness, callback)
                        4 -> spendTime(activity, save, partnerName, 0, 5, 3, "Heart-to-Heart Talk", money, happiness, callback)
                        5 -> {
                            if (!isMarried) {
                                showWeddingOptions(activity, save, partnerName, money, happiness, callback)
                            } else {
                                handleBreakupOrDivorce(activity, save, partnerName, true, money, happiness, callback)
                            }
                        }
                        6 -> {
                            if (!isMarried) {
                                handleBreakupOrDivorce(activity, save, partnerName, false, money, happiness, callback)
                            }
                        }
                    }
                }
                .setNegativeButton("Close", null)
                .show()
        }
    }

    private fun proposeMatch(
        activity: Activity,
        save: SharedPreferences,
        playerGender: String,
        isArranged: Boolean,
        money: Int,
        happiness: Int,
        callback: RomanceCallback
    ) {
        val pool = if (playerGender.equals("Female", ignoreCase = true)) MALE_NAMES else FEMALE_NAMES
        val candidate = "${pool.random()} ${SURNAMES.random()}"
        val loyalty = Random.nextInt(35, 96)
        val craziness = Random.nextInt(10, 86)
        val kundaliScore = Random.nextInt(18, 36)

        val desc = if (isArranged) {
            "Your family brought a Rishta with $candidate.\nKundali Compatibility: $kundaliScore / 36.\nFamily vibe: ${if (loyalty >= 65) "Warm & grounded" else "Strong-willed & dramatic"}."
        } else {
            "You matched with $candidate on a dating app!\nInitial spark: ${Random.nextInt(65, 98)}%."
        }

        AlertDialog.Builder(activity)
            .setTitle(if (isArranged) "🪔 Arranged Rishta Match" else "📱 Dating App Match")
            .setMessage(desc)
            .setPositiveButton(if (isArranged) "Accept Rishta & Get Engaged" else "Start Dating") { _, _ ->
                save.edit()
                    .putString("kt_partner_name", candidate)
                    .putInt("kt_partner_bond", if (isArranged) 68 else 74)
                    .putInt("kt_partner_loyalty", loyalty)
                    .putInt("kt_partner_craziness", craziness)
                    .apply()
                val msg = if (isArranged) {
                    "Accepted an arranged Rishta with $candidate (Kundali $kundaliScore/36)."
                } else {
                    "Started dating $candidate!"
                }
                callback.onUpdate(money, (happiness + 8).coerceAtMost(100), msg)
            }
            .setNegativeButton("Pass", null)
            .show()
    }

    private fun spendTime(
        activity: Activity,
        save: SharedPreferences,
        partnerName: String,
        cost: Int,
        bondGain: Int,
        happyGain: Int,
        label: String,
        money: Int,
        happiness: Int,
        callback: RomanceCallback
    ) {
        if (money < cost) {
            showAlert(activity, "Insufficient Cash", "You need ${DesiLifeProfile.formatInr(cost.toLong())} for $label.")
            return
        }
        val bond = (save.getInt("kt_partner_bond", 70) + bondGain).coerceIn(0, 100)
        save.edit().putInt("kt_partner_bond", bond).apply()
        val msg = "$label with $partnerName! Bond is now $bond%."
        callback.onUpdate(money - cost, (happiness + happyGain).coerceAtMost(100), msg)
        showAlert(activity, label, msg)
    }

    private fun showWeddingOptions(
        activity: Activity,
        save: SharedPreferences,
        partnerName: String,
        money: Int,
        happiness: Int,
        callback: RomanceCallback
    ) {
        val tiers = arrayOf(
            "Registered Court Marriage (₹15,000)",
            "Big Fat Indian Wedding (₹5,00,000)",
            "Royal Udaipur Destination Wedding (₹25,00,000)"
        )
        val costs = intArrayOf(15_000, 5_00_000, 25_00_000)
        val fameBonus = intArrayOf(0, 3, 10)

        AlertDialog.Builder(activity)
            .setTitle("💒 Choose Wedding Style")
            .setItems(tiers) { _, idx ->
                val cost = costs[idx]
                if (money < cost) {
                    showAlert(activity, "Budget Short", "You need ${DesiLifeProfile.formatInr(cost.toLong())} for this wedding.")
                    return@setItems
                }
                save.edit()
                    .putBoolean("family_married", true)
                    .putString("family_spouse_name", partnerName)
                    .putString("family_spouse_status", "Married")
                    .putInt("kt_partner_bond", (save.getInt("kt_partner_bond", 70) + 15).coerceAtMost(100))
                    .apply()
                if (fameBonus[idx] > 0) {
                    DesiLifeProfile.adjustStat(save, "kt_fame", fameBonus[idx])
                }
                val msg = "💍 Married $partnerName via ${tiers[idx]}!"
                callback.onUpdate(money - cost, (happiness + 18).coerceAtMost(100), msg)
                showAlert(activity, "Shubh Vivah!", msg)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun handleBreakupOrDivorce(
        activity: Activity,
        save: SharedPreferences,
        partnerName: String,
        isMarried: Boolean,
        money: Int,
        happiness: Int,
        callback: RomanceCallback
    ) {
        val alimony = if (isMarried) (money * 0.25).toInt() else 0
        val newMoney = (money - alimony).coerceAtLeast(0)
        save.edit()
            .putString("kt_partner_name", "")
            .putBoolean("family_married", false)
            .putString("family_spouse_name", "")
            .putString("family_spouse_status", "Single")
            .apply()

        val msg = if (isMarried) {
            "Divorced $partnerName. Settlement paid: ${DesiLifeProfile.formatInr(alimony.toLong())}."
        } else {
            "Broke up with $partnerName."
        }
        callback.onUpdate(newMoney, (happiness - 12).coerceAtLeast(0), msg)
        showAlert(activity, if (isMarried) "Divorce Finalised" else "Relationship Ended", msg)
    }

    @JvmStatic
    fun applyAnnualRomanceUpdate(save: SharedPreferences, currentMoney: Int): AnnualTickResult {
        val partner = save.getString("kt_partner_name", "") ?: ""
        if (partner.isEmpty()) return AnnualTickResult(currentMoney, null)

        val bond = save.getInt("kt_partner_bond", 70)
        val craziness = save.getInt("kt_partner_craziness", 35)
        val roll = Random.nextInt(100)

        return when {
            roll < craziness / 4 -> {
                val newBond = (bond - 12).coerceAtLeast(0)
                save.edit().putInt("kt_partner_bond", newBond).apply()
                AnnualTickResult(
                    currentMoney,
                    "Family drama & a heated argument with $partner lowered your bond to $newBond%."
                )
            }
            roll > 82 -> {
                val gift = Random.nextInt(5_000, 35_000)
                val newBond = (bond + 6).coerceAtMost(100)
                save.edit().putInt("kt_partner_bond", newBond).apply()
                AnnualTickResult(
                    (currentMoney.toLong() + gift).coerceAtMost(Int.MAX_VALUE.toLong()).toInt(),
                    "$partner surprised you with a thoughtful anniversary gift worth ${DesiLifeProfile.formatInr(gift.toLong())}!"
                )
            }
            else -> AnnualTickResult(currentMoney, null)
        }
    }

    private fun showAlert(activity: Activity, title: String, msg: String) {
        AlertDialog.Builder(activity)
            .setTitle(title)
            .setMessage(msg)
            .setPositiveButton("OK", null)
            .show()
    }
}
