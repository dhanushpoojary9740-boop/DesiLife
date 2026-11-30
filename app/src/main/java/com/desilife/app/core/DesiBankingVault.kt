package com.desilife.app.core

import android.app.Activity
import android.app.Dialog
import android.content.SharedPreferences
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.Window
import android.widget.LinearLayout
import com.desilife.app.engine.DesiLifeProfile
import com.desilife.app.ui.DesiLiveHubAction
import com.desilife.app.ui.DesiLiveStatPill
import com.desilife.app.ui.DesiPremiumFx
import com.desilife.app.ui.DesiSoundFX
import com.desilife.app.ui.DesiTheme
import com.desilife.app.ui.LiveAnimations
import com.desilife.app.ui.LiveCibilGaugeView
import kotlin.math.roundToLong

object DesiBankingVault {

    fun getCibil(save: SharedPreferences): Int =
        save.getInt("kt_cibil_score", 720).coerceIn(300, 900)

    fun getFdBalance(save: SharedPreferences): Long =
        save.getLong("kt_vault_fd", 0L).coerceAtLeast(0L)

    fun getPpfBalance(save: SharedPreferences): Long =
        save.getLong("kt_vault_ppf", 0L).coerceAtLeast(0L)

    fun getLoanOutstanding(save: SharedPreferences): Long =
        save.getLong("kt_vault_loan", 0L).coerceAtLeast(0L)

    fun getTotalDepositsInr(save: SharedPreferences): Long =
        getFdBalance(save) + getPpfBalance(save)

    fun getSummary(save: SharedPreferences): String {
        val cibil = getCibil(save)
        val deps = getTotalDepositsInr(save)
        val loan = getLoanOutstanding(save)
        return "CIBIL $cibil • FD/PPF: ${DesiLifeProfile.formatInr(deps)}" +
            if (loan > 0L) " • Loan: ${DesiLifeProfile.formatInr(loan)}" else " • FY 2026-27 ITR"
    }

    /**
     * Realistic India FY 2026-27 New Tax Regime Calculator (Income Tax Act, 2025):
     * 0-4L Nil | 4-8L 5% | 8-12L 10% | 12-16L 15% | 16-20L 20% | 20-24L 25% | >24L 30%
     * Full Section 87A equivalent rebate makes net taxable income <= ₹12L effectively ₹0 tax + 4% Cess above ₹12L.
     */
    fun computeNewRegimeTaxInr(annualIncome: Long): Long {
        val inc = annualIncome.coerceAtLeast(0L)
        if (inc <= 12_00_000L) return 0L
        var tax = 0.0
        if (inc > 4_00_000L) tax += (minOf(inc, 8_00_000L) - 4_00_000L) * 0.05
        if (inc > 8_00_000L) tax += (minOf(inc, 12_00_000L) - 8_00_000L) * 0.10
        if (inc > 12_00_000L) tax += (minOf(inc, 16_00_000L) - 12_00_000L) * 0.15
        if (inc > 16_00_000L) tax += (minOf(inc, 20_00_000L) - 16_00_000L) * 0.20
        if (inc > 20_00_000L) tax += (minOf(inc, 24_00_000L) - 20_00_000L) * 0.25
        if (inc > 24_00_000L) tax += (inc - 24_00_000L) * 0.30
        return (tax * 1.04).roundToLong() // +4% Health & Education Cess
    }

    fun openBankingVaultHub(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        if (engine.age < 18) {
            DesiTheme.showInfoSheet(activity, "🏦 Desi Banking & CIBIL Vault", "FD, PPF, CIBIL Credit Lines & ITR Filing unlock at age 18!")
            return
        }

        val save = engine.save
        DesiTheme.showLiveActionHub(
            activity = activity,
            title = "🏦 DESI BANKING, CIBIL & ITR VAULT",
            subtitleProvider = {
                val tier = when {
                    getCibil(save) >= 780 -> "Elite Prime Borrower"
                    getCibil(save) >= 700 -> "Good Standing"
                    getCibil(save) >= 600 -> "Fair Credit"
                    else -> "Rebuilding Credit"
                }
                "CIBIL ${getCibil(save)}/900 ($tier) • FD 7.2% p.a. • PPF 7.1% Tax-Free"
            },
            statsProvider = {
                listOf(
                    DesiLiveStatPill("💳 CIBIL", "${getCibil(save)}", if (getCibil(save) >= 740) DesiTheme.STAT_HAPPY else DesiTheme.GOLD),
                    DesiLiveStatPill("🏦 FD+PPF", DesiLifeProfile.formatInr(getTotalDepositsInr(save)), DesiTheme.STAT_SMARTS),
                    DesiLiveStatPill("📉 Loan", DesiLifeProfile.formatInr(getLoanOutstanding(save)), if (getLoanOutstanding(save) > 0L) DesiTheme.STAT_HEALTH else DesiTheme.TEXT_SECONDARY)
                )
            },
            actionsProvider = {
                val fd = getFdBalance(save)
                val ppf = getPpfBalance(save)
                val loan = getLoanOutstanding(save)
                val cibil = getCibil(save)
                val maxLoan = when {
                    cibil >= 780 -> 50_00_000L
                    cibil >= 720 -> 20_00_000L
                    cibil >= 650 -> 5_00_000L
                    else -> 1_00_000L
                }
                val itrDone = save.getBoolean("kt_itr_filed_year", false)
                val actualIncome = DesiWorldSync.getAnnualIncome(save)
                val estTax = computeNewRegimeTaxInr(actualIncome)

                val list = mutableListOf(
                    DesiLiveHubAction("🎛️", "VIEW LIVE 60FPS CIBIL SPEEDOMETER", "Inspect credit health gauge & unlock ₹50L prime loans") {
                        showCibilSpeedometerDialog(activity, save)
                        "💳 Opening live CIBIL Credit Score Gauge..."
                    },
                    DesiLiveHubAction("🏛️", "Open / Add ₹1,00,000 Fixed Deposit (7.2% p.a.)", "Current FD: ${DesiLifeProfile.formatInr(fd)} • Compounds automatically") {
                        if (engine.money < 1_00_000) {
                            DesiSoundFX.alert()
                            "⚠️ Minimum FD deposit slab is ₹1,00,000."
                        } else {
                            save.edit()
                                .putLong("kt_vault_fd", fd + 1_00_000L)
                                .putInt("kt_cibil_score", (cibil + 6).coerceAtMost(900))
                                .apply()
                            engine.applyDelta(cashDelta = -1_00_000, logText = "🏛️ Locked ₹1,00,000 in a 7.2% p.a. Indian Fixed Deposit.")
                            onShellSync()
                            "✅ ₹1,00,000 FD booked at 7.2% p.a.! CIBIL +6."
                        }
                    },
                    DesiLiveHubAction("🛡️", "Deposit ₹50,000 into PPF Tax-Saver (7.1% p.a.)", "Current PPF: ${DesiLifeProfile.formatInr(ppf)} • Sovereign EEE safety") {
                        if (engine.money < 50_000) {
                            DesiSoundFX.alert()
                            "⚠️ Requires ₹50,000 cash for PPF deposit."
                        } else {
                            save.edit()
                                .putLong("kt_vault_ppf", ppf + 50_000L)
                                .putInt("kt_cibil_score", (cibil + 5).coerceAtMost(900))
                                .apply()
                            engine.applyDelta(cashDelta = -50_000, intelDelta = 1, logText = "🛡️ Deposited ₹50,000 into Public Provident Fund (7.1% p.a.).")
                            onShellSync()
                            "🛡️ ₹50,000 added to PPF! CIBIL +5, Smarts +1."
                        }
                    }
                )

                if (fd + ppf > 0L) {
                    list.add(
                        DesiLiveHubAction("💵", "Withdraw All FD & PPF (${DesiLifeProfile.formatInr(fd + ppf)})", "Instant UPI/NEFT credit back to Cash") {
                            val totalInt = (fd + ppf).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
                            save.edit().putLong("kt_vault_fd", 0L).putLong("kt_vault_ppf", 0L).apply()
                            engine.applyDelta(cashDelta = totalInt, logText = "💵 Redeemed FD & PPF deposits totaling ${DesiLifeProfile.formatInr(totalInt.toLong())}.")
                            onShellSync()
                            "💵 Credited ${DesiLifeProfile.formatInr(totalInt.toLong())} straight to Cash!"
                        }
                    )
                }

                list.add(
                    DesiLiveHubAction(
                        "💳",
                        "Instant Personal / Business Loan (₹5,00,000)",
                        "9.5% p.a. • Your CIBIL ($cibil) cap: ${DesiLifeProfile.formatInr(maxLoan)}"
                    ) {
                        if (loan + 5_00_000L > maxLoan) {
                            DesiSoundFX.alert()
                            "⚠️ Exceeds your CIBIL limit (${DesiLifeProfile.formatInr(maxLoan)}). Boost CIBIL or repay existing loans!"
                        } else {
                            save.edit().putLong("kt_vault_loan", loan + 5_00_000L).apply()
                            engine.applyDelta(cashDelta = 5_00_000, logText = "💳 Disbursed ₹5,00,000 instant bank loan (9.5% p.a.).")
                            onShellSync()
                            "💳 ₹5,00,000 disbursed! Repay promptly to skyrocket your CIBIL."
                        }
                    }
                )

                if (loan > 0L) {
                    val repayChunk = minOf(loan, 2_50_000L).toInt()
                    list.add(
                        DesiLiveHubAction("✅", "Repay Loan EMI (${DesiLifeProfile.formatInr(repayChunk.toLong())})", "Boosts CIBIL Score +18 & lowers interest!") {
                            if (engine.money < repayChunk) {
                                DesiSoundFX.alert()
                                "⚠️ Need ${DesiLifeProfile.formatInr(repayChunk.toLong())} cash to make this EMI payment."
                            } else {
                                save.edit()
                                    .putLong("kt_vault_loan", (loan - repayChunk).coerceAtLeast(0L))
                                    .putInt("kt_cibil_score", (cibil + 18).coerceAtMost(900))
                                    .apply()
                                engine.applyDelta(
                                    cashDelta = -repayChunk,
                                    stressDelta = -6,
                                    logText = "✅ Repaid ${DesiLifeProfile.formatInr(repayChunk.toLong())} loan principal (CIBIL jumped to ${getCibil(save)}!)."
                                )
                                onShellSync()
                                "✅ Loan reduced! CIBIL jumped +18 to ${getCibil(save)}!"
                            }
                        }
                    )
                }

                list.add(
                    DesiLiveHubAction(
                        "🧾",
                        "File FY 2026-27 Income Tax Return (New Regime)",
                        if (itrDone) "✅ ITR Filed on ${DesiLifeProfile.formatInr(actualIncome)} income! Zero notice risk."
                        else if (estTax == 0L) "Income: ${DesiLifeProfile.formatInr(actualIncome)} → ₹0 Tax (Under ₹12L Rebate!) • CIBIL +12"
                        else "Income: ${DesiLifeProfile.formatInr(actualIncome)} → Tax: ${DesiLifeProfile.formatInr(estTax)} • CIBIL +12"
                    ) {
                        if (itrDone) {
                            "✅ Already filed your Income Tax Return this year!"
                        } else if (estTax > engine.money.toLong() + fd) {
                            DesiSoundFX.alert()
                            "⚠️ Need ${DesiLifeProfile.formatInr(estTax)} in Cash/FD to settle your ITR tax due!"
                        } else {
                            val fromCash = minOf(engine.money.toLong(), estTax)
                            val fromFd = (estTax - fromCash).coerceAtLeast(0L)
                            val ed = save.edit()
                                .putBoolean("kt_itr_filed_year", true)
                                .putInt("kt_cibil_score", (cibil + 12).coerceAtMost(900))
                            if (fromFd > 0L) ed.putLong("kt_vault_fd", (fd - fromFd).coerceAtLeast(0L))
                            ed.apply()
                            engine.applyDelta(
                                cashDelta = -fromCash.toInt(),
                                karmaDelta = 8,
                                stressDelta = -5,
                                logText = "🧾 Filed FY 2026-27 New Regime ITR (Tax Paid: ${DesiLifeProfile.formatInr(estTax)}, CIBIL: ${getCibil(save)})."
                            )
                            onShellSync()
                            "🧾 ITR Verified! Paid ${DesiLifeProfile.formatInr(estTax)} • CIBIL boosted to ${getCibil(save)}!"
                        }
                    }
                )

                list
            },
            onClose = { onShellSync() }
        )
    }

    private fun showCibilSpeedometerDialog(activity: Activity, save: SharedPreferences) {
        val dialog = Dialog(activity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val gauge = LiveCibilGaugeView(activity).apply {
            setScore(getCibil(save))
        }

        val card = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            background = DesiTheme.rounded(DesiTheme.BG_SURFACE, 24, activity, strokeColor = DesiTheme.GOLD, strokeDp = 1)
            setPadding(DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 18), DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 16))

            addView(DesiTheme.pill(activity, "💳 LIVE CIBIL CREDIT SCORE", DesiTheme.BG_CARD_ALT, DesiTheme.GOLD, strokeColor = DesiTheme.BORDER_GOLD))

            addView(gauge, LinearLayout.LayoutParams(
                DesiTheme.dp(activity, 240),
                DesiTheme.dp(activity, 170)
            ).apply { setMargins(0, DesiTheme.dp(activity, 10), 0, DesiTheme.dp(activity, 6)) })

            addView(DesiTheme.label(
                activity,
                "FD Balance: ${DesiLifeProfile.formatInr(getFdBalance(save))}\nPPF Vault: ${DesiLifeProfile.formatInr(getPpfBalance(save))}\nActive Loan: ${DesiLifeProfile.formatInr(getLoanOutstanding(save))}",
                13f,
                DesiTheme.TEXT_PRIMARY,
                gravity = Gravity.CENTER
            ).apply {
                setLineSpacing(4f, 1.15f)
                setPadding(0, 0, 0, DesiTheme.dp(activity, 14))
            })

            addView(DesiTheme.primaryButton(activity, "CLOSE") { dialog.dismiss() }, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ))
        }

        val wrap = LinearLayout(activity).apply {
            setPadding(DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 14))
            addView(card, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
        }
        dialog.setContentView(wrap)
        dialog.window?.setLayout((activity.resources.displayMetrics.widthPixels * 0.95f).toInt(), LinearLayout.LayoutParams.WRAP_CONTENT)
        dialog.setOnDismissListener { DesiPremiumFx.popModalBlur() }
        DesiPremiumFx.pushModalBlur()
        dialog.show()
        LiveAnimations.popIn(card)
    }

    fun onAnnualUpdate(engine: DesiEngine) {
        val save = engine.save
        save.edit().putBoolean("kt_itr_filed_year", false).apply()

        val fd = getFdBalance(save)
        val ppf = getPpfBalance(save)
        val loan = getLoanOutstanding(save)
        var interestEarned = 0L

        if (fd > 0L) {
            val fdInt = (fd * 0.072).roundToLong()
            save.edit().putLong("kt_vault_fd", fd + fdInt).apply()
            interestEarned += fdInt
        }
        if (ppf > 0L) {
            val ppfInt = (ppf * 0.071).roundToLong()
            save.edit().putLong("kt_vault_ppf", ppf + ppfInt).apply()
            interestEarned += ppfInt
        }
        if (interestEarned >= 1000L) {
            engine.addLifeEvent("🏦 FD & PPF vaults compounded +${DesiLifeProfile.formatInr(interestEarned)} in annual interest!")
        }

        if (loan > 0L) {
            val loanInt = (loan * 0.095).roundToLong()
            save.edit().putLong("kt_vault_loan", loan + loanInt).apply()
        }
    }
}
