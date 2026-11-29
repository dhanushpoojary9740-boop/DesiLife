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
import com.desilife.app.core.DesiWorldSync
import com.desilife.app.engine.DesiLifeProfile
import com.desilife.app.engine.SpecialTalent
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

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


/**
 * 60fps Custom Canvas Rotating Concentric Golden Vault Lockpick Ring Mini-Game.
 */
class RotatingLockpickView(ctx: Context) : View(ctx) {

    private var angleDeg = 0f
    private var targetDeg = 90f
    private var speedDeg = 3.8f
    private var unlockedPins = 0
    private var running = false

    private val outerRingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 18f
        color = Color.parseColor("#1D3831")
    }
    private val targetArcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 22f
        strokeCap = Paint.Cap.ROUND
        color = DesiTheme.GOLD
    }
    private val pointerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.FILL
    }
    private val pinOkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = DesiTheme.STAT_HAPPY
        style = Paint.Style.FILL
    }
    private val pinIdlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#2A5247")
        style = Paint.Style.FILL
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = DesiTheme.TEXT_PRIMARY
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }
    private val oval = RectF()

    private val loop = object : Runnable {
        override fun run() {
            if (!running) return
            angleDeg = (angleDeg + speedDeg) % 360f
            invalidate()
            postDelayed(this, 16L)
        }
    }

    fun startRound(pinIndex: Int) {
        unlockedPins = pinIndex
        targetDeg = Random.nextInt(40, 320).toFloat()
        speedDeg = 3.5f + pinIndex * 1.15f
        if (!running) {
            running = true
            removeCallbacks(loop)
            post(loop)
        }
    }

    fun stopAndCheckHit(): Boolean {
        val diffRaw = abs(angleDeg - targetDeg) % 360f
        val diff = minOf(diffRaw, 360f - diffRaw)
        return diff <= 26f
    }

    fun halt() {
        running = false
        removeCallbacks(loop)
    }

    override fun onDetachedFromWindow() {
        halt()
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val size = minOf(width, height).toFloat().coerceAtLeast(40f)
        val cx = width * 0.5f
        val cy = height * 0.5f
        val radius = size * 0.38f
        oval.set(cx - radius, cy - radius, cx + radius, cy + radius)

        canvas.drawCircle(cx, cy, radius, outerRingPaint)
        canvas.drawArc(oval, targetDeg - 22f, 44f, false, targetArcPaint)

        // Rotating indicator orb
        val rad = Math.toRadians(angleDeg.toDouble())
        val px = cx + (cos(rad) * radius).toFloat()
        val py = cy + (sin(rad) * radius).toFloat()
        canvas.drawCircle(px, py, 14f, pointerPaint)

        // 3 Pin indicators in center
        val pinSpacing = 32f
        for (i in 0 until 3) {
            val ix = cx + (i - 1) * pinSpacing
            canvas.drawCircle(ix, cy - 10f, 9f, if (i < unlockedPins) pinOkPaint else pinIdlePaint)
        }
        textPaint.textSize = size * 0.11f
        canvas.drawText("PIN ${minOf(unlockedPins + 1, 3)} / 3", cx, cy + 28f, textPaint)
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

    /**
     * Live Interactive 60fps Rotating Vault Lockpick Heist Mini-Game (Age 18+).
     */
    fun openVaultLockpickHeist(activity: Activity, engine: DesiEngine, onFinished: () -> Unit) {
        if (engine.age < 18) {
            DesiTheme.showInfoSheet(activity, "🔐 Vault Lockpick Challenge", "Unlocks at age 18!")
            return
        }
        val used = engine.save.getInt("kt_lockpick_year", 0)
        if (used >= 2) {
            DesiTheme.showInfoSheet(activity, "Heat Too High", "Maximum 2 Vault Lockpick runs per year. Age up to cool down!")
            return
        }

        val dialog = Dialog(activity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val lockView = RotatingLockpickView(activity)
        var pinsCracked = 0
        var finished = false

        lateinit var statusLabel: TextView
        lateinit var tapBtn: TextView

        val card = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            background = DesiTheme.rounded(DesiTheme.BG_SURFACE, 24, activity, strokeColor = DesiTheme.GOLD, strokeDp = 1)
            setPadding(DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 18), DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 18))

            addView(DesiTheme.pill(activity, "🔐 VAULT LOCKPICK CHALLENGE", DesiTheme.BG_CARD_ALT, DesiTheme.GOLD, strokeColor = DesiTheme.BORDER_GOLD))

            statusLabel = DesiTheme.label(
                activity,
                "Tap PICK PIN when the white orb enters the GOLD zone! Crack all 3 pins for a huge ₹ Vault Score.",
                13f,
                DesiTheme.TEXT_SECONDARY,
                gravity = Gravity.CENTER
            ).apply {
                setLineSpacing(3f, 1.12f)
                setPadding(0, DesiTheme.dp(activity, 10), 0, DesiTheme.dp(activity, 10))
            }
            addView(statusLabel)

            addView(lockView, LinearLayout.LayoutParams(
                DesiTheme.dp(activity, 210),
                DesiTheme.dp(activity, 210)
            ).apply { setMargins(0, DesiTheme.dp(activity, 4), 0, DesiTheme.dp(activity, 12)) })

            tapBtn = DesiTheme.primaryButton(activity, "🔓  PICK PIN!") {
                LiveAnimations.hapticTick(this)
                if (finished) {
                    dialog.dismiss()
                    onFinished()
                    return@primaryButton
                }
                if (lockView.stopAndCheckHit()) {
                    DesiSoundFX.coin()
                    pinsCracked++
                    if (pinsCracked >= 3) {
                        finished = true
                        lockView.halt()
                        engine.save.edit().putInt("kt_lockpick_year", used + 1).apply()
                        val loot = Random.nextInt(1_50_000, 6_50_000)
                        engine.applyDelta(
                            cashDelta = loot,
                            happinessDelta = 10,
                            karmaDelta = -10,
                            logText = "🔐 Cracked all 3 vault pins! Pocketed ${DesiLifeProfile.formatInr(loot.toLong())}.",
                            celebrate = "VAULT CRACKED!"
                        )
                        statusLabel.text = "🔥 ALL 3 PINS CRACKED! Loot: ${DesiLifeProfile.formatInr(loot.toLong())}!"
                        statusLabel.setTextColor(DesiTheme.GOLD)
                        tapBtn.text = "💰  TAKE LOOT & ESCAPE"
                    } else {
                        statusLabel.text = "✅ Pin $pinsCracked unlocked! Speed increasing..."
                        lockView.startRound(pinsCracked)
                    }
                } else {
                    DesiSoundFX.alert()
                    finished = true
                    lockView.halt()
                    engine.save.edit().putInt("kt_lockpick_year", used + 1).apply()
                    val fine = minOf(engine.money, Random.nextInt(15_000, 50_000))
                    engine.save.edit()
                        .putBoolean("criminal_record", true)
                        .putInt("crime_count", engine.save.getInt("crime_count", 0) + 1)
                        .putInt("kt_prison_years_left", 1)
                        .apply()
                    DesiWorldSync.onArrestConsequence(engine.save, "VAULT LOCKPICK ALARM")
                    engine.applyDelta(
                        cashDelta = -fine,
                        stressDelta = 12,
                        happinessDelta = -6,
                        karmaDelta = -6,
                        logText = "🚨 Lockpick pin snapped! Arrested on scene (1-yr jail sentence, Fine: ${DesiLifeProfile.formatInr(fine.toLong())})."
                    )
                    statusLabel.text = "🚨 BUSTED! Alarm triggered — 1-yr Central Jail & Fine ${DesiLifeProfile.formatInr(fine.toLong())}."
                    statusLabel.setTextColor(DesiTheme.STAT_HEALTH)
                    tapBtn.text = "CLOSE"
                }
            }
            addView(tapBtn, LinearLayout.LayoutParams(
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
        dialog.show()
        LiveAnimations.popIn(card)
        lockView.startRound(0)
    }

    /**
     * Live Interactive Indian GK / UPSC / KPSC Rapid-Fire Quiz (Age 12+).
     */
    private data class QuizQ(val question: String, val options: List<String>, val answerIndex: Int)

    private val INDIAN_QUIZ_BANK = listOf(
        QuizQ("Which Article of the Indian Constitution abolishes Untouchability?", listOf("Article 14", "Article 17", "Article 21", "Article 32"), 1),
        QuizQ("Which Indian city is known as the 'Silicon Valley of India'?", listOf("Hyderabad", "Pune", "Bengaluru", "Chennai"), 2),
        QuizQ("Who is known as the 'Missile Man of India'?", listOf("Vikram Sarabhai", "Homi Bhabha", "Dr. A.P.J. Abdul Kalam", "C.V. Raman"), 2),
        QuizQ("Which river is known as the 'Dakshin Ganga'?", listOf("Krishna", "Kaveri", "Godavari", "Narmada"), 2),
        QuizQ("Where is the headquarters of ISRO located?", listOf("Sriharikota", "Bengaluru", "Thiruvananthapuram", "Mumbai"), 1),
        QuizQ("What is the minimum age to contest Lok Sabha elections in India?", listOf("21 years", "25 years", "30 years", "35 years"), 1),
        QuizQ("Which Indian state has the longest coastline?", listOf("Maharashtra", "Tamil Nadu", "Gujarat", "Karnataka"), 2),
        QuizQ("The Reserve Bank of India (RBI) was established in which year?", listOf("1935", "1947", "1950", "1969"), 0),
        QuizQ("In which year did India win its first Cricket World Cup?", listOf("1979", "1983", "1987", "2007"), 1),
        QuizQ("Which Indian classical dance form originates from Karnataka's coastal theatre?", listOf("Kathakali", "Yakshagana", "Bharatanatyam", "Kuchipudi"), 1),
        QuizQ("UPI (Unified Payments Interface) was developed by which organisation?", listOf("SEBI", "NPCI", "NITI Aayog", "SBI"), 1),
        QuizQ("Which Schedule of the Constitution lists India's official languages?", listOf("5th Schedule", "7th Schedule", "8th Schedule", "10th Schedule"), 2)
    )

    fun openSarkariRapidQuiz(activity: Activity, engine: DesiEngine, onFinished: () -> Unit) {
        if (engine.age < 12) {
            DesiTheme.showInfoSheet(activity, "🏛️ Bharat GK & UPSC Quiz", "Quiz Arena unlocks at age 12!")
            return
        }
        val used = engine.save.getInt("kt_quiz_year", 0)
        if (used >= 2) {
            DesiTheme.showInfoSheet(activity, "Quiz Limit Reached", "You already competed in 2 Bharat Quiz rounds this year. Age up for new sets!")
            return
        }

        val questions = INDIAN_QUIZ_BANK.shuffled().take(4)
        var qIndex = 0
        var correctCount = 0

        val dialog = Dialog(activity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        lateinit var headerPill: TextView
        lateinit var qText: TextView
        lateinit var optionsBox: LinearLayout

        fun renderQuestion() {
            optionsBox.removeAllViews()
            if (qIndex >= questions.size) {
                engine.save.edit().putInt("kt_quiz_year", used + 1).apply()
                val prize = when (correctCount) {
                    4 -> 50_000
                    3 -> 20_000
                    2 -> 6_000
                    else -> 0
                }
                val intelGain = correctCount * 3
                dialog.dismiss()
                engine.applyDelta(
                    cashDelta = prize,
                    intelDelta = intelGain,
                    happinessDelta = if (correctCount >= 3) 8 else 1,
                    fameDelta = if (correctCount == 4) 3 else 0,
                    logText = "🏛️ Bharat UPSC/GK Quiz: Scored $correctCount/4 (+$intelGain Smarts${if (prize > 0) ", +${DesiLifeProfile.formatInr(prize.toLong())}" else ""}).",
                    celebrate = if (correctCount == 4) "PERFECT 4/4 SCHOLAR!" else null
                )
                DesiTheme.showInfoSheet(
                    activity,
                    if (correctCount >= 3) "🎓 Quiz Champion!" else "📚 Quiz Complete",
                    "You answered $correctCount out of 4 correctly!\nSmarts: +$intelGain\nScholarship Prize: ${DesiLifeProfile.formatInr(prize.toLong())}"
                )
                onFinished()
                return
            }

            val q = questions[qIndex]
            headerPill.text = "🏛️ BHARAT GK QUIZ  •  Q${qIndex + 1}/4  •  Score: $correctCount"
            qText.text = q.question

            q.options.forEachIndexed { idx, opt ->
                val btn = DesiTheme.secondaryButton(activity, "${('A' + idx)}.  $opt") {
                    if (idx == q.answerIndex) {
                        correctCount++
                        DesiSoundFX.coin()
                    } else {
                        DesiSoundFX.alert()
                    }
                    qIndex++
                    renderQuestion()
                }
                optionsBox.addView(btn, LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, 0, 0, DesiTheme.dp(activity, 8)) })
            }
        }

        val card = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            background = DesiTheme.rounded(DesiTheme.BG_SURFACE, 24, activity, strokeColor = DesiTheme.GOLD, strokeDp = 1)
            setPadding(DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 18), DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 18))

            headerPill = DesiTheme.pill(activity, "🏛️ BHARAT GK QUIZ", DesiTheme.BG_CARD_ALT, DesiTheme.GOLD, strokeColor = DesiTheme.BORDER_GOLD)
            addView(headerPill, LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT))

            qText = DesiTheme.label(activity, "", 16f, DesiTheme.TEXT_PRIMARY, bold = true).apply {
                setLineSpacing(4f, 1.15f)
                setPadding(0, DesiTheme.dp(activity, 14), 0, DesiTheme.dp(activity, 16))
            }
            addView(qText)

            optionsBox = LinearLayout(activity).apply { orientation = LinearLayout.VERTICAL }
            addView(optionsBox, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
        }

        val wrap = LinearLayout(activity).apply {
            setPadding(DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 14))
            addView(card, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
        }
        dialog.setContentView(wrap)
        dialog.window?.setLayout((activity.resources.displayMetrics.widthPixels * 0.95f).toInt(), LinearLayout.LayoutParams.WRAP_CONTENT)
        dialog.show()
        LiveAnimations.popIn(card)
        renderQuestion()
    }
}
