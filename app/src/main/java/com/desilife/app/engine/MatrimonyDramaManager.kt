package com.desilife.app.engine

import android.app.Activity
import android.content.SharedPreferences
import com.desilife.app.core.DesiBankingVault
import com.desilife.app.core.DesiWorldSync
import com.desilife.app.ui.DesiDialogChoice
import com.desilife.app.ui.DesiSoundFX
import com.desilife.app.ui.DesiTheme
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
        if (DesiWorldSync.isJailed(save)) {
            DesiSoundFX.alert()
            DesiTheme.showInfoSheet(
                activity,
                "⛓️ Restricted in Central Jail",
                "Dating, weddings, and couple getaways are locked while serving a prison sentence!"
            )
            return
        }
        if (age < 18) {
            DesiTheme.showInfoSheet(activity, "💍 Romance & Matrimony", "Dating apps and arranged marriage matches unlock at age 18.")
            return
        }

        val isMarried = save.getBoolean("family_married", false)
        var partnerName = save.getString("kt_partner_name", "") ?: ""
        val exName = save.getString("kt_ex_partner_name", "") ?: ""

        if (isMarried && partnerName.isEmpty()) {
            partnerName = save.getString("family_spouse_name", "Partner") ?: "Partner"
            save.edit()
                .putString("kt_partner_name", partnerName)
                .putInt("kt_partner_age", age.coerceAtLeast(18))
                .putInt("kt_partner_bond", 75)
                .putInt("kt_partner_loyalty", 70)
                .putInt("kt_partner_craziness", 35)
                .apply()
        }

        if (partnerName.isEmpty()) {
            val choices = mutableListOf(
                DesiDialogChoice("📱", "Browse Dating App (Modern Match)", "Meet someone new with organic chemistry") {
                    proposeMatch(activity, save, age, playerGender, isArranged = false, money, happiness, callback)
                },
                DesiDialogChoice("🪔", "Family Arranged Marriage / Matrimony Rishta", "Kundali compatibility check & family-approved match") {
                    proposeMatch(activity, save, age, playerGender, isArranged = true, money, happiness, callback)
                }
            )
            if (exName.isNotEmpty()) {
                val exBond = save.getInt("kt_ex_bond", 40)
                choices.add(
                    DesiDialogChoice("💔", "Contact Ex-Partner: $exName (Bond: $exBond%)", "Coffee & reconcile, co-parent kids, or settle custody") {
                        openExPartnerHub(activity, save, exName, money, happiness, callback)
                    }
                )
            }
            DesiTheme.showChoiceSheet(
                activity,
                "💍 ROMANCE & MATRIMONY",
                "Find love, review arranged Rishtas, or reconnect with an Ex",
                choices
            )
        } else {
            val bond = save.getInt("kt_partner_bond", 70)
            val pAge = save.getInt("kt_partner_age", age.coerceAtLeast(18))
            val hasPrenup = save.getBoolean("kt_has_prenup", false)
            val statusSub = if (isMarried) {
                "Married to $partnerName (Age $pAge) • Bond: $bond%${if (hasPrenup) " • 📜 Prenup ✓" else ""}"
            } else {
                "Dating $partnerName (Age $pAge) • Bond: $bond%${if (hasPrenup) " • 📜 Prenup ✓" else ""}"
            }

            val choices = mutableListOf(
                DesiDialogChoice("☕", "Cafe Date Night (₹2,000)", "Bond +8%, Happiness +5%") {
                    spendTime(activity, save, partnerName, 2_000, 8, 5, "Cafe Date Night", money, happiness, callback)
                },
                DesiDialogChoice("🏖️", "Goa / Manali Couple Getaway (₹35,000)", "Bond +18%, Happiness +10%") {
                    spendTime(activity, save, partnerName, 35_000, 18, 10, "Goa/Manali Getaway", money, happiness, callback)
                },
                DesiDialogChoice("💎", "Gift Gold Jewellery (₹75,000)", "Bond +22%, Happiness +8%") {
                    spendTime(activity, save, partnerName, 75_000, 22, 8, "Gold Jewellery Gift", money, happiness, callback)
                },
                DesiDialogChoice("💬", "Deep Heart-to-Heart Talk (Free)", "Bond +5%, Happiness +3%") {
                    spendTime(activity, save, partnerName, 0, 5, 3, "Heart-to-Heart Talk", money, happiness, callback)
                }
            )

            if (!isMarried) {
                if (!hasPrenup) {
                    choices.add(
                        DesiDialogChoice("📜", "Propose Prenuptial Agreement (₹10,000)", "Protects your ₹ empire — cuts divorce alimony from 25% to 3%!") {
                            proposePrenup(activity, save, partnerName, money, happiness, callback)
                        }
                    )
                }
                choices.add(
                    DesiDialogChoice("💒", "Propose & Plan Indian Wedding", "Court Marriage, Big Fat Wedding, or Royal Udaipur Destination") {
                        showWeddingOptions(activity, save, partnerName, money, happiness, callback)
                    }
                )
                choices.add(
                    DesiDialogChoice("💔", "Break Up with $partnerName", "End relationship & move $partnerName to Ex-Partners") {
                        handleBreakupOrDivorce(activity, save, partnerName, false, money, happiness, callback)
                    }
                )
            } else {
                choices.add(
                    DesiDialogChoice("⚖️", "File for Divorce", if (hasPrenup) "Protected by Prenup (3% legal settlement)" else "Unprotected! 25% cash alimony + possible custody battle") {
                        handleBreakupOrDivorce(activity, save, partnerName, true, money, happiness, callback)
                    }
                )
            }

            DesiTheme.showChoiceSheet(activity, "❤️ PARTNER — $partnerName", statusSub, choices)
        }
    }

    private fun proposePrenup(
        activity: Activity,
        save: SharedPreferences,
        partnerName: String,
        money: Int,
        happiness: Int,
        callback: RomanceCallback
    ) {
        if (money < 10_000) {
            DesiTheme.showInfoSheet(activity, "Legal Fee", "Drafting a notarised Prenuptial Agreement costs ₹10,000.")
            return
        }
        val loyalty = save.getInt("kt_partner_loyalty", 65)
        val bond = save.getInt("kt_partner_bond", 70)
        val acceptChance = (35 + loyalty / 2 + bond / 4).coerceIn(25, 92)
        if (Random.nextInt(100) < acceptChance) {
            save.edit()
                .putBoolean("kt_has_prenup", true)
                .putInt("kt_partner_bond", (bond - 6).coerceAtLeast(15))
                .apply()
            val msg = "📜 $partnerName signed the Prenuptial Agreement! Your assets are protected (Bond -6%)."
            callback.onUpdate(money - 10_000, happiness, msg)
            DesiTheme.showInfoSheet(activity, "📜 Prenup Signed", msg)
        } else {
            val newBond = (bond - 18).coerceAtLeast(5)
            save.edit().putInt("kt_partner_bond", newBond).apply()
            val msg = "😬 $partnerName was deeply hurt by the Prenup request and refused (Bond dropped to $newBond%)."
            callback.onUpdate(money - 10_000, (happiness - 8).coerceAtLeast(0), msg)
            DesiTheme.showInfoSheet(activity, "Prenup Refused", msg)
        }
    }

    private fun openExPartnerHub(
        activity: Activity,
        save: SharedPreferences,
        exName: String,
        money: Int,
        happiness: Int,
        callback: RomanceCallback
    ) {
        val exBond = save.getInt("kt_ex_bond", 40)
        val kids = LegacyRibbonManager.parseChildren(save)
        val choices = mutableListOf(
            DesiDialogChoice("☕", "Meet for Coffee & Reconcile (₹1,500)", "Attempt to rekindle romance with $exName (Bond: $exBond%)") {
                if (money < 1_500) {
                    DesiTheme.showInfoSheet(activity, "Budget Short", "Coffee meet costs ₹1,500.")
                } else if (Random.nextInt(100) < (32 + exBond / 2).coerceIn(20, 88)) {
                    save.edit()
                        .putString("kt_partner_name", exName)
                        .putString("kt_ex_partner_name", "")
                        .putInt("kt_partner_bond", (exBond + 25).coerceAtMost(85))
                        .apply()
                    val msg = "💕 Reconciled with $exName over coffee! You are dating again!"
                    callback.onUpdate(money - 1_500, (happiness + 12).coerceAtMost(100), msg)
                    DesiTheme.showInfoSheet(activity, "💕 Second Chance!", msg)
                } else {
                    save.edit().putInt("kt_ex_bond", (exBond + 12).coerceAtMost(100)).apply()
                    val msg = "☕ Had a polite catch-up with $exName. Not ready to date yet, but bond warmed up!"
                    callback.onUpdate(money - 1_500, (happiness + 2).coerceAtMost(100), msg)
                    DesiTheme.showInfoSheet(activity, "Friendly Catch-up", msg)
                }
            }
        )
        if (kids.isNotEmpty()) {
            choices.add(
                DesiDialogChoice("👨‍👩‍👧", "Peaceful Co-Parenting & Kids Support (₹10,000)", "Boosts ex bond +18%, Karma +8 & avoids custody battles") {
                    if (money < 10_000) {
                        DesiTheme.showInfoSheet(activity, "Budget Short", "Requires ₹10,000.")
                    } else {
                        save.edit().putInt("kt_ex_bond", (exBond + 18).coerceAtMost(100)).apply()
                        DesiLifeProfile.adjustStat(save, "kt_karma", 8)
                        val msg = "👨‍👩‍👧 Handled co-parenting gracefully with $exName (+8 Karma, Bond boosted)."
                        callback.onUpdate(money - 10_000, (happiness + 6).coerceAtMost(100), msg)
                        DesiTheme.showInfoSheet(activity, "Healthy Co-Parenting", msg)
                    }
                }
            )
        }
        DesiTheme.showChoiceSheet(activity, "💔 EX-PARTNER — $exName", "Current Ex Bond: $exBond%", choices)
    }

    private fun proposeMatch(
        activity: Activity,
        save: SharedPreferences,
        playerAge: Int,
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

        DesiTheme.showChoiceSheet(
            activity,
            if (isArranged) "🪔 ARRANGED RISHTA MATCH" else "📱 DATING APP MATCH",
            desc,
            listOf(
                DesiDialogChoice("💖", if (isArranged) "Accept Rishta & Get Engaged" else "Start Dating $candidate", "Begin a relationship with $candidate") {
                    val partnerAge = (playerAge + Random.nextInt(-3, 4)).coerceIn(18, 85)
                    save.edit()
                        .putString("kt_partner_name", candidate)
                        .putInt("kt_partner_age", partnerAge)
                        .putBoolean("kt_has_prenup", false)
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
                },
                DesiDialogChoice("👋", "Pass on this Match", "Keep looking for someone else") {}
            )
        )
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
            DesiTheme.showInfoSheet(activity, "Insufficient Cash", "You need ${DesiLifeProfile.formatInr(cost.toLong())} for $label.")
            return
        }
        val bond = (save.getInt("kt_partner_bond", 70) + bondGain).coerceIn(0, 100)
        save.edit().putInt("kt_partner_bond", bond).apply()
        val msg = "$label with $partnerName! Bond is now $bond%."
        callback.onUpdate(money - cost, (happiness + happyGain).coerceAtMost(100), msg)
        DesiTheme.showInfoSheet(activity, label, msg)
    }

    private fun showWeddingOptions(
        activity: Activity,
        save: SharedPreferences,
        partnerName: String,
        money: Int,
        happiness: Int,
        callback: RomanceCallback
    ) {
        val tiers = listOf(
            Triple("⚖️", "Registered Court Marriage (₹15,000)", 15_000 to 0),
            Triple("🪔", "Big Fat Indian Wedding (₹5,00,000)", 5_00_000 to 4),
            Triple("🏰", "Royal Udaipur Destination Wedding (₹25,00,000)", 25_00_000 to 12)
        )
        val choices = tiers.map { (ico, label, pair) ->
            val (cost, fameBoost) = pair
            DesiDialogChoice(ico, label, if (fameBoost > 0) "Happiness +18, Fame +$fameBoost" else "Simple & debt-free • Happiness +18") {
                if (money < cost) {
                    DesiTheme.showInfoSheet(activity, "Budget Short", "You need ${DesiLifeProfile.formatInr(cost.toLong())} for this wedding.")
                } else {
                    save.edit()
                        .putBoolean("family_married", true)
                        .putString("family_spouse_name", partnerName)
                        .putString("family_spouse_status", "Married")
                        .putInt("kt_partner_bond", (save.getInt("kt_partner_bond", 70) + 15).coerceAtMost(100))
                        .apply()
                    if (fameBoost > 0) {
                        DesiLifeProfile.adjustStat(save, "kt_fame", fameBoost)
                    }
                    val msg = "💍 Married $partnerName via $label!"
                    callback.onUpdate(money - cost, (happiness + 18).coerceAtMost(100), msg)
                    DesiTheme.showInfoSheet(activity, "💍 Shubh Vivah!", msg)
                }
            }
        }
        DesiTheme.showChoiceSheet(activity, "💒 CHOOSE WEDDING STYLE", "Marrying $partnerName", choices)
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
        val hasPrenup = save.getBoolean("kt_has_prenup", false)
        val kidsCount = LegacyRibbonManager.parseChildren(save).size
        val rate = if (!isMarried) 0.0 else if (hasPrenup) 0.03 else 0.25
        val fdBal = DesiBankingVault.getFdBalance(save)
        val combinedLiquid = money.toLong() + fdBal
        val custodyFee = if (isMarried && kidsCount > 0) minOf(combinedLiquid / 10L, 1_00_000L) else 0L
        val totalAlimony = ((combinedLiquid * rate).toLong() + custodyFee).coerceAtMost(combinedLiquid)

        val paidFromCash = minOf(money.toLong(), totalAlimony)
        val paidFromFd = (totalAlimony - paidFromCash).coerceAtLeast(0L)
        if (paidFromFd > 0L) {
            save.edit().putLong("kt_vault_fd", (fdBal - paidFromFd).coerceAtLeast(0L)).apply()
        }
        val alimony = totalAlimony
        val newMoney = (money.toLong() - paidFromCash).coerceAtLeast(0L).toInt()

        save.edit()
            .putString("kt_ex_partner_name", partnerName)
            .putInt("kt_ex_bond", if (isMarried) 25 else 42)
            .putString("kt_partner_name", "")
            .putBoolean("kt_has_prenup", false)
            .putBoolean("family_married", false)
            .putString("family_spouse_name", "")
            .putString("family_spouse_status", "Single")
            .apply()

        val msg = if (isMarried) {
            val prenupNote = if (hasPrenup) " (Prenup saved your empire!)" else ""
            val custodyNote = if (kidsCount > 0) " Shared custody settled for $kidsCount child(ren)." else ""
            "Divorced $partnerName. Settlement paid: ${DesiLifeProfile.formatInr(alimony.toLong())}$prenupNote.$custodyNote"
        } else {
            "Broke up with $partnerName. They are now in your Ex-Partners list."
        }
        callback.onUpdate(newMoney, (happiness - 12).coerceAtLeast(0), msg)
        DesiTheme.showInfoSheet(activity, if (isMarried) "⚖️ Divorce Finalised" else "💔 Relationship Ended", msg)
    }

    @JvmStatic
    fun applyAnnualRomanceUpdate(save: SharedPreferences, currentMoney: Int): AnnualTickResult {
        val partner = save.getString("kt_partner_name", "") ?: ""
        if (partner.isEmpty()) return AnnualTickResult(currentMoney, null)

        val newPartnerAge = save.getInt("kt_partner_age", save.getInt("age", 25)) + 1
        save.edit().putInt("kt_partner_age", newPartnerAge).apply()

        // Realistic partner old-age mortality (widowhood)
        if (newPartnerAge >= 82 && Random.nextInt(100) < ((newPartnerAge - 80) * 4)) {
            val wasMarried = save.getBoolean("family_married", false)
            save.edit()
                .putString("kt_partner_name", "")
                .putBoolean("family_married", false)
                .putString("family_spouse_name", "")
                .putString("family_spouse_status", "Widowed")
                .apply()
            val role = if (wasMarried) "spouse" else "partner"
            return AnnualTickResult(
                currentMoney,
                "🕯️ Your beloved $role $partner passed away peacefully at age $newPartnerAge."
            )
        }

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
}
