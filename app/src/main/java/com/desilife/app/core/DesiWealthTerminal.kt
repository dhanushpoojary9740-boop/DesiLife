package com.desilife.app.core

import android.app.Activity
import android.content.SharedPreferences
import com.desilife.app.engine.DesiLifeProfile
import com.desilife.app.ui.DesiLiveHubAction
import com.desilife.app.ui.DesiLiveStatPill
import com.desilife.app.ui.DesiSoundFX
import com.desilife.app.ui.DesiTheme
import kotlin.math.roundToInt
import kotlin.random.Random

object DesiWealthTerminal {

    private data class IndianTicker(
        val id: String,
        val symbol: String,
        val emoji: String,
        val name: String,
        val basePrice: Int,
        val annualDividendPct: Double,
        val volatility: Int
    )

    private val TICKERS = listOf(
        IndianTicker("nifty50", "NIFTY50", "🇮🇳", "Nifty 50 Index SIP Fund", 2_500, 1.4, 9),
        IndianTicker("defence", "BHARATDEF", "🛡️", "Bharat Defence & Aerospace", 3_200, 1.8, 16),
        IndianTicker("bank", "MUMBAIBNK", "🏦", "Mumbai Premier Banking", 1_750, 2.2, 11),
        IndianTicker("solar", "SURYAEV", "☀️", "Surya Renewable & Solar Power", 2_900, 0.8, 24),
        IndianTicker("metals", "DESISTEEL", "⚙️", "Bharat Steel & Aluminium", 1_450, 2.5, 18),
        IndianTicker("metal_etf", "GOLDSILV", "🪙", "Gold & Silver Precious ETF", 8_200, 0.0, 10)
    )

    private fun getPrice(save: SharedPreferences, t: IndianTicker): Int =
        save.getInt("kt_stk_px_${t.id}", t.basePrice).coerceIn(300, 5_00_000)

    private fun getUnits(save: SharedPreferences, t: IndianTicker): Int =
        save.getInt("kt_stk_qty_${t.id}", 0).coerceAtLeast(0)

    private fun getAvgCost(save: SharedPreferences, t: IndianTicker): Int =
        save.getInt("kt_stk_avg_${t.id}", t.basePrice).coerceAtLeast(1)

    fun getPortfolioValueInr(save: SharedPreferences): Long =
        TICKERS.sumOf { t -> getUnits(save, t).toLong() * getPrice(save, t).toLong() }

    private fun getTotalInvestedInr(save: SharedPreferences): Long =
        TICKERS.sumOf { t -> getUnits(save, t).toLong() * getAvgCost(save, t).toLong() }

    fun getSummary(save: SharedPreferences): String {
        val valInr = getPortfolioValueInr(save)
        return if (valInr <= 0L) {
            "Instant 0ms Nifty 50 SIPs, Defence, Banking, Solar & Metal ETFs"
        } else {
            val inv = getTotalInvestedInr(save).coerceAtLeast(1L)
            val pnlPct = (((valInr - inv).toDouble() / inv.toDouble()) * 100.0)
            val sign = if (pnlPct >= 0.0) "▲ +" else "▼ "
            "Portfolio: ${DesiLifeProfile.formatInr(valInr)} ($sign${String.format("%.1f", kotlin.math.abs(pnlPct))}%)"
        }
    }

    fun openWealthTerminal(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        if (engine.age < 18) {
            DesiTheme.showInfoSheet(activity, "📊 Dalal Street Wealth Terminal", "Demat & Mutual Fund investing unlocks at age 18!")
            return
        }

        val save = engine.save
        var tradeMode = "BUY_5" // Cycles: BUY_5 -> BUY_25 -> SELL_ALL

        DesiTheme.showLiveActionHub(
            activity = activity,
            title = "📊 DALAL STREET WEALTH TERMINAL",
            subtitleProvider = {
                val phase = DesiEconomyNewsEngine.getPhase(save)
                "${phase.emoji} ${phase.title} • Sensex ${DesiEconomyNewsEngine.getSensexLevel(save)} • Instant 0ms Orders"
            },
            statsProvider = {
                val curVal = getPortfolioValueInr(save)
                val inv = getTotalInvestedInr(save)
                val pnl = curVal - inv
                val pnlLabel = if (pnl >= 0L) "+${DesiLifeProfile.formatInr(pnl)}" else "-${DesiLifeProfile.formatInr(-pnl)}"
                listOf(
                    DesiLiveStatPill("💰 Cash", DesiLifeProfile.formatInr(engine.money.toLong()), DesiTheme.GOLD),
                    DesiLiveStatPill("📈 Portfolio", DesiLifeProfile.formatInr(curVal), DesiTheme.STAT_SMARTS),
                    DesiLiveStatPill("💹 Total P&L", pnlLabel, if (pnl >= 0L) DesiTheme.STAT_HAPPY else DesiTheme.STAT_HEALTH)
                )
            },
            actionsProvider = {
                val list = mutableListOf<DesiLiveHubAction>()

                val nextMode = when (tradeMode) {
                    "BUY_5" -> "BUY_25"
                    "BUY_25" -> "SELL_ALL"
                    else -> "BUY_5"
                }
                val modeDesc = when (tradeMode) {
                    "BUY_5" -> "Order Mode: 🟢 BUY 5 Units per tap (Tap to switch)"
                    "BUY_25" -> "Order Mode: 🚀 BUY 25 Units per tap (Tap to switch)"
                    else -> "Order Mode: 🔴 SELL ALL Units per tap (Tap to switch)"
                }
                list.add(
                    DesiLiveHubAction("⚡", modeDesc, "Cycle quickly between Buy 5, Buy 25 & Book Profits") {
                        tradeMode = nextMode
                        "Switched order mode to $tradeMode!"
                    }
                )

                TICKERS.forEach { t ->
                    val px = getPrice(save, t)
                    val qty = getUnits(save, t)
                    val avg = getAvgCost(save, t)
                    val lastPct = save.getInt("kt_stk_chg_${t.id}", 0)
                    val chgTag = if (lastPct >= 0) "▲+$lastPct%" else "▼$lastPct%"
                    val holdingTag = if (qty > 0) "Owned: $qty (Avg ₹$avg)" else "Not held • Div ${t.annualDividendPct}%"

                    val actionHint = when (tradeMode) {
                        "BUY_5" -> "Tap to Buy 5 (${DesiLifeProfile.formatInr((px * 5L))})"
                        "BUY_25" -> "Tap to Buy 25 (${DesiLifeProfile.formatInr((px * 25L))})"
                        else -> if (qty > 0) "Tap to Sell All (${DesiLifeProfile.formatInr((px.toLong() * qty))})" else "No units to sell"
                    }

                    list.add(
                        DesiLiveHubAction(
                            t.emoji,
                            "${t.symbol} — ₹$px ($chgTag)",
                            "${t.name}\n$holdingTag • $actionHint"
                        ) {
                            when (tradeMode) {
                                "BUY_5", "BUY_25" -> {
                                    val units = if (tradeMode == "BUY_25") 25 else 5
                                    val totalCostLong = px.toLong() * units.toLong()
                                    if (totalCostLong > engine.money.toLong()) {
                                        DesiSoundFX.alert()
                                        "⚠️ Need ${DesiLifeProfile.formatInr(totalCostLong)} to buy $units ${t.symbol}."
                                    } else {
                                        val totalCost = totalCostLong.toInt()
                                        val newQty = qty + units
                                        val newAvg = (((qty.toLong() * avg) + totalCostLong) / newQty).toInt().coerceAtLeast(1)
                                        save.edit()
                                            .putInt("kt_stk_qty_${t.id}", newQty)
                                            .putInt("kt_stk_avg_${t.id}", newAvg)
                                            .putInt("kt_stk_px_${t.id}", px)
                                            .apply()
                                        engine.applyDelta(
                                            cashDelta = -totalCost,
                                            intelDelta = if (qty == 0) 1 else 0,
                                            logText = "📈 Invested ${DesiLifeProfile.formatInr(totalCostLong)} in $units units of ${t.symbol} @ ₹$px."
                                        )
                                        onShellSync()
                                        "✅ Bought $units ${t.symbol}! Total held: $newQty units."
                                    }
                                }
                                else -> {
                                    if (qty <= 0) {
                                        DesiSoundFX.alert()
                                        "You don't hold any ${t.symbol} units right now."
                                    } else {
                                        val proceedsLong = (px.toLong() * qty.toLong()).coerceAtMost(Int.MAX_VALUE.toLong())
                                        val proceeds = proceedsLong.toInt()
                                        val profit = proceedsLong - (avg.toLong() * qty.toLong())
                                        save.edit()
                                            .putInt("kt_stk_qty_${t.id}", 0)
                                            .apply()
                                        engine.applyDelta(
                                            cashDelta = proceeds,
                                            happinessDelta = if (profit > 0) 5 else -2,
                                            logText = "💵 Sold $qty ${t.symbol} for ${DesiLifeProfile.formatInr(proceedsLong)} (P&L: ${if (profit >= 0) "+" else "-"}${DesiLifeProfile.formatInr(kotlin.math.abs(profit))}).",
                                            celebrate = if (profit >= 1_00_000L) "DALAL STREET PROFIT!" else null
                                        )
                                        onShellSync()
                                        "💵 Sold $qty ${t.symbol} for ${DesiLifeProfile.formatInr(proceedsLong)}!"
                                    }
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
        val phase = DesiEconomyNewsEngine.getPhase(save)
        val macroDrift = when (phase) {
            EconomyPhase.BULL_RUN -> 16
            EconomyPhase.FESTIVE_BOOM -> 11
            EconomyPhase.STEADY_GROWTH -> 8
            EconomyPhase.MONSOON_INFLATION -> 3
            EconomyPhase.MARKET_DIP -> -12
        }

        var totalDividend = 0L
        val editor = save.edit()

        for (t in TICKERS) {
            val oldPx = getPrice(save, t)
            val pctChange = if (t.id == "metal_etf") {
                phase.goldDriftPercent + Random.nextInt(-4, 9)
            } else {
                macroDrift + Random.nextInt(-t.volatility, t.volatility + 6)
            }
            val newPx = (oldPx * (100.0 + pctChange) / 100.0).roundToInt().coerceIn(400, 4_50_000)
            editor.putInt("kt_stk_px_${t.id}", newPx)
            editor.putInt("kt_stk_chg_${t.id}", pctChange)

            val qty = getUnits(save, t)
            if (qty > 0 && t.annualDividendPct > 0.0) {
                totalDividend += ((qty.toLong() * newPx.toLong()) * (t.annualDividendPct / 100.0)).toLong()
            }
        }
        editor.apply()

        if (totalDividend >= 500L) {
            val safe = totalDividend.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
            engine.money = (engine.money.toLong() + safe).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
            engine.addLifeEvent("💹 Dalal Street Dividends credited: +${DesiLifeProfile.formatInr(safe.toLong())} (Portfolio: ${DesiLifeProfile.formatInr(getPortfolioValueInr(save))}).")
        }
    }
}
