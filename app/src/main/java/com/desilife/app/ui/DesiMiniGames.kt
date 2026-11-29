package com.desilife.app.ui

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.View
import android.view.Window
import android.widget.LinearLayout
import android.widget.TextView
import com.desilife.app.core.DesiEngine
import com.desilife.app.engine.DesiLifeProfile
import com.desilife.app.engine.SpecialTalent
import kotlin.math.abs

/**
 * Real-time 60fps custom Canvas oscillating timing bar for interactive cricket & trading mini-games.
 */
class TimingMeterView(ctx: Context, private val speed: Float = 0.026f) : View(ctx) {

    private var pos = 0.1f
    private var dir = 1f
    private var running = false

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#1D3831") }
    private val goodPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#2ECC71") }
    private val perfectPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F2BE5C") }
    private val dangerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#EB5757") }
    private val needlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(110, 255, 255, 255) }
    private val rect = RectF()

    private val loop = object : Runnable {
        override fun run() {
            if (!running) return
            pos += dir * speed
            if (pos >= 1f) {
                pos = 1f
                dir = -1f
            } else if (pos <= 0f) {
                pos = 0f
                dir = 1f
            }
            invalidate()
            postDelayed(this, 16L)
        }
    }

    fun start() {
        if (running) return
        running = true
        removeCallbacks(loop)
        post(loop)
    }

    fun stop(): Float {
        running = false
        removeCallbacks(loop)
        return pos
    }

    fun resetAndStart() {
        pos = 0.05f
        dir = 1f
        start()
    }

    override fun onDetachedFromWindow() {
        running = false
        removeCallbacks(loop)
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat().coerceAtLeast(1f)
        val h = height.toFloat().coerceAtLeast(1f)
        val r = h * 0.45f

        // Base track (Red outer edges)
        rect.set(0f, h * 0.18f, w, h * 0.82f)
        canvas.drawRoundRect(rect, r, r, dangerPaint)

        // Inner dark band
        rect.set(w * 0.14f, h * 0.18f, w * 0.86f, h * 0.82f)
        canvas.drawRoundRect(rect, r * 0.5f, r * 0.5f, bgPaint)

        // Green Good Zone (30% to 70%)
        rect.set(w * 0.30f, h * 0.18f, w * 0.70f, h * 0.82f)
        canvas.drawRoundRect(rect, r * 0.4f, r * 0.4f, goodPaint)

        // Gold Perfect Sweet Spot (44% to 56%)
        rect.set(w * 0.44f, h * 0.16f, w * 0.56f, h * 0.84f)
        canvas.drawRoundRect(rect, r * 0.4f, r * 0.4f, perfectPaint)

        // Moving white-gold needle
        val nx = (pos * w).coerceIn(w * 0.03f, w * 0.97f)
        rect.set(nx - 10f, h * 0.04f, nx + 10f, h * 0.96f)
        canvas.drawRoundRect(rect, 10f, 10f, glowPaint)
        rect.set(nx - 4.5f, h * 0.06f, nx + 4.5f, h * 0.94f)
        canvas.drawRoundRect(rect, 6f, 6f, needlePaint)
    }
}

object DesiMiniGames {

    /**
     * Live Interactive 3-Ball Cricket Super-Over Mini-Game.
     */
    fun openCricketSuperOver(activity: Activity, engine: DesiEngine, onFinished: () -> Unit) {
        if (engine.age < 8) {
            DesiTheme.showInfoSheet(activity, "🏏 Super-Over Arena", "Cricket Super-Over unlocks at age 8!")
            return
        }
        val played = engine.save.getInt("kt_superover_year", 0)
        if (played >= 2) {
            DesiTheme.showInfoSheet(activity, "🏏 Season Cooldown", "You already played 2 Super-Overs this year. Age up for a new season!")
            return
        }

        val isProdigy = engine.getTalent() == SpecialTalent.CRICKET
        val speed = if (isProdigy) 0.022f else 0.029f

        val dialog = Dialog(activity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        var ball = 1
        var runs = 0
        val logLines = mutableListOf<String>()
        val meter = TimingMeterView(activity, speed)

        lateinit var scoreLabel: TextView
        lateinit var commentaryLabel: TextView
        lateinit var actionBtn: TextView

        val card = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            background = DesiTheme.rounded(DesiTheme.BG_SURFACE, 24, activity, strokeColor = DesiTheme.GOLD, strokeDp = 1)
            setPadding(DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 18), DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 18))

            addView(DesiTheme.pill(activity, "🏏 LIVE SUPER-OVER ARENA", DesiTheme.BG_CARD_ALT, DesiTheme.GOLD, strokeColor = DesiTheme.BORDER_GOLD))

            scoreLabel = DesiTheme.label(activity, "Ball 1 of 3  •  Score: 0 Runs", 18f, DesiTheme.TEXT_PRIMARY, bold = true).apply {
                setPadding(0, DesiTheme.dp(activity, 10), 0, DesiTheme.dp(activity, 4))
            }
            addView(scoreLabel)

            commentaryLabel = DesiTheme.label(
                activity,
                "Tap SWING BAT when the white needle hits the GOLD center for a MASSIVE SIX!",
                13f,
                DesiTheme.TEXT_SECONDARY
            ).apply {
                setLineSpacing(3f, 1.12f)
                setPadding(0, 0, 0, DesiTheme.dp(activity, 14))
            }
            addView(commentaryLabel)

            addView(meter, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                DesiTheme.dp(activity, 46)
            ).apply { setMargins(0, 0, 0, DesiTheme.dp(activity, 16)) })

            actionBtn = DesiTheme.primaryButton(activity, "🏏  SWING BAT!") {
                LiveAnimations.hapticTick(this)
                if (ball > 3) {
                    dialog.dismiss()
                    finishSuperOver(engine, runs, onFinished)
                    return@primaryButton
                }
                val hit = meter.stop()
                val dist = abs(hit - 0.5f)
                val outcome = when {
                    dist <= 0.07f -> {
                        runs += 6
                        "Ball $ball: 💥 BOOM! MAXIMUM SIX (+6)!"
                    }
                    dist <= 0.20f -> {
                        runs += 4
                        "Ball $ball: 🔥 CRACKING COVER DRIVE! FOUR (+4)!"
                    }
                    dist <= 0.34f -> {
                        runs += 1
                        "Ball $ball: 🏃 Quick single (+1)."
                    }
                    else -> {
                        "Ball $ball: 💨 Swing and a miss! Dot ball (0)."
                    }
                }
                logLines.add(outcome)
                ball++

                if (ball <= 3) {
                    scoreLabel.text = "Ball $ball of 3  •  Score: $runs Runs"
                    commentaryLabel.text = logLines.joinToString("\n")
                    meter.postDelayed({ meter.resetAndStart() }, 450L)
                } else {
                    scoreLabel.text = "INNINGS COMPLETE  •  $runs / 18 Runs!"
                    commentaryLabel.text = logLines.joinToString("\n")
                    actionBtn.text = "🏆  COLLECT PRIZE & FINISH"
                }
            }
            addView(actionBtn, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ))
        }

        val wrap = LinearLayout(activity).apply {
            setPadding(DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 14))
            addView(card, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ))
        }
        dialog.setContentView(wrap)
        dialog.window?.setLayout(
            (activity.resources.displayMetrics.widthPixels * 0.95f).toInt(),
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        dialog.show()
        LiveAnimations.popIn(card)
        meter.start()
    }

    private fun finishSuperOver(engine: DesiEngine, runs: Int, onFinished: () -> Unit) {
        val played = engine.save.getInt("kt_superover_year", 0)
        engine.save.edit().putInt("kt_superover_year", played + 1).apply()

        when {
            runs >= 14 -> {
                val prize = 25_000 + runs * 1500
                engine.applyDelta(
                    cashDelta = prize,
                    fameDelta = 6,
                    happinessDelta = 12,
                    healthDelta = 4,
                    logText = "🏏 Smashed $runs runs in the Super-Over Arena! Won ${DesiLifeProfile.formatInr(prize.toLong())}.",
                    celebrate = "SUPER-OVER HERO!"
                )
            }
            runs >= 8 -> {
                val prize = 8_000 + runs * 600
                engine.applyDelta(
                    cashDelta = prize,
                    fameDelta = 2,
                    happinessDelta = 6,
                    healthDelta = 3,
                    logText = "🏏 Scored $runs runs in the Super-Over Arena (+${DesiLifeProfile.formatInr(prize.toLong())})."
                )
            }
            else -> {
                engine.applyDelta(
                    healthDelta = 2,
                    happinessDelta = 1,
                    logText = "🏏 Practised in the Super-Over Arena ($runs runs scored)."
                )
            }
        }
        onFinished()
    }

    /**
     * Live Interactive Dalal Street Flash Trade Mini-Game (Age 18+).
     */
    fun openFlashTradeMiniGame(activity: Activity, engine: DesiEngine, onFinished: () -> Unit) {
        if (engine.age < 18) {
            DesiTheme.showInfoSheet(activity, "📈 Dalal Street Flash Trade", "Live market trading unlocks at age 18.")
            return
        }
        val stake = minOf(25_000, engine.money)
        if (stake < 5_000) {
            DesiTheme.showInfoSheet(activity, "Insufficient Margin", "You need at least ₹5,000 cash to enter a Dalal Street Flash Trade.")
            return
        }
        val used = engine.save.getInt("kt_flashtrade_year", 0)
        if (used >= 2) {
            DesiTheme.showInfoSheet(activity, "Market Closed", "Maximum 2 Flash Trades per year to prevent over-trading.")
            return
        }

        val dialog = Dialog(activity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val tradingLv = com.desilife.app.core.DesiRealismManager.getSkillLevel(engine.save, "trading")
        val speed = (0.032f - tradingLv * 0.0012f).coerceIn(0.018f, 0.032f)
        val meter = TimingMeterView(activity, speed)
        var locked = false

        lateinit var statusText: TextView
        lateinit var tradeBtn: TextView

        val card = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            background = DesiTheme.rounded(DesiTheme.BG_SURFACE, 24, activity, strokeColor = DesiTheme.GOLD, strokeDp = 1)
            setPadding(DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 18), DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 18))

            addView(DesiTheme.pill(activity, "📈 DALAL STREET FLASH TRADE", DesiTheme.BG_CARD_ALT, DesiTheme.GOLD, strokeColor = DesiTheme.BORDER_GOLD))

            addView(DesiTheme.label(activity, "Stake: ${DesiLifeProfile.formatInr(stake.toLong())} (Trading Lv $tradingLv)", 17f, DesiTheme.TEXT_PRIMARY, bold = true).apply {
                setPadding(0, DesiTheme.dp(activity, 10), 0, DesiTheme.dp(activity, 4))
            })

            statusText = DesiTheme.label(
                activity,
                "Gold Center = 2.5x Jackpot • Green = 1.4x Profit • Red = Stop-Loss!",
                13f,
                DesiTheme.TEXT_SECONDARY
            ).apply { setPadding(0, 0, 0, DesiTheme.dp(activity, 14)) }
            addView(statusText)

            addView(meter, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                DesiTheme.dp(activity, 46)
            ).apply { setMargins(0, 0, 0, DesiTheme.dp(activity, 16)) })

            tradeBtn = DesiTheme.primaryButton(activity, "⚡  LOCK IN TRADE!") {
                LiveAnimations.hapticTick(this)
                if (locked) {
                    dialog.dismiss()
                    onFinished()
                    return@primaryButton
                }
                locked = true
                engine.save.edit().putInt("kt_flashtrade_year", used + 1).apply()
                val hit = meter.stop()
                val dist = abs(hit - 0.5f)
                when {
                    dist <= 0.07f -> {
                        val profit = (stake * 1.5).toInt()
                        engine.applyDelta(
                            cashDelta = profit,
                            happinessDelta = 10,
                            intelDelta = 2,
                            logText = "📈 Nailed a PERFECT Dalal Street Flash Trade! Profit: +${DesiLifeProfile.formatInr(profit.toLong())}.",
                            celebrate = "2.5x FLASH TRADE!"
                        )
                        statusText.text = "🔥 PERFECT ENTRY! Net Profit: +${DesiLifeProfile.formatInr(profit.toLong())}!"
                    }
                    dist <= 0.21f -> {
                        val profit = (stake * 0.4).toInt()
                        engine.applyDelta(
                            cashDelta = profit,
                            happinessDelta = 5,
                            logText = "📈 Closed a green Dalal Street trade (+${DesiLifeProfile.formatInr(profit.toLong())})."
                        )
                        statusText.text = "✅ Solid green trade! Profit: +${DesiLifeProfile.formatInr(profit.toLong())}."
                    }
                    else -> {
                        val loss = (stake * 0.45).toInt()
                        engine.applyDelta(
                            cashDelta = -loss,
                            stressDelta = 8,
                            happinessDelta = -5,
                            logText = "📉 Stop-loss hit on a Dalal Street Flash Trade (-${DesiLifeProfile.formatInr(loss.toLong())})."
                        )
                        statusText.text = "❌ Stop-loss triggered! Lost ${DesiLifeProfile.formatInr(loss.toLong())}."
                    }
                }
                tradeBtn.text = "CLOSE"
            }
            addView(tradeBtn, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ))
        }

        val wrap = LinearLayout(activity).apply {
            setPadding(DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 14))
            addView(card, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ))
        }
        dialog.setContentView(wrap)
        dialog.window?.setLayout(
            (activity.resources.displayMetrics.widthPixels * 0.95f).toInt(),
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        dialog.show()
        LiveAnimations.popIn(card)
        meter.start()
    }
}
