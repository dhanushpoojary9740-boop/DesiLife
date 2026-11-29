package com.desilife.app.ui

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.media.AudioManager
import android.media.ToneGenerator
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.text.TextUtils
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import com.desilife.app.core.IndianSeason
import com.desilife.app.core.StatDelta
import com.desilife.app.engine.DesiLifeProfile
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Weather & Season-Reactive Live Canvas Backdrop:
 * - MONSOON: diagonal shimmering coastal raindrops + subtle distant lightning glow
 * - DIWALI_AUTUMN: warm rising saffron diya embers + golden bokeh halos
 * - SUMMER: drifting sunlight motes + royal gold aura
 * - WINTER: crisp cool starlight dust + deep peacock aurora
 */
class LiveBackdropView(ctx: Context) : View(ctx) {

    private data class Particle(
        var x: Float,
        var y: Float,
        var radius: Float,
        var speedY: Float,
        var driftX: Float,
        var alpha: Int,
        var phase: Float
    )

    private val particles = mutableListOf<Particle>()
    private val particlePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rainPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        strokeWidth = 2.4f
        strokeCap = Paint.Cap.ROUND
    }
    private val auraPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var season: IndianSeason = IndianSeason.SUMMER
    private var running = false
    private var tick = 0f
    private var lightningAlpha = 0f

    private val frameRunnable = object : Runnable {
        override fun run() {
            if (!running) return
            tick += 0.032f
            updateParticles()
            if (season == IndianSeason.MONSOON) {
                if (lightningAlpha > 0f) {
                    lightningAlpha = (lightningAlpha - 6f).coerceAtLeast(0f)
                } else if (Random.nextInt(260) == 0) {
                    lightningAlpha = 42f
                }
            } else {
                lightningAlpha = 0f
            }
            invalidate()
            postDelayed(this, 33L)
        }
    }

    fun setSeason(newSeason: IndianSeason) {
        if (season == newSeason) return
        season = newSeason
        rebuildAura()
        invalidate()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (w <= 0 || h <= 0) return
        particles.clear()
        repeat(30) {
            particles.add(
                Particle(
                    x = Random.nextFloat() * w,
                    y = Random.nextFloat() * h,
                    radius = Random.nextFloat() * 4.5f + 1.8f,
                    speedY = Random.nextFloat() * 0.85f + 0.30f,
                    driftX = Random.nextFloat() * 0.55f - 0.25f,
                    alpha = Random.nextInt(40, 125),
                    phase = Random.nextFloat() * 6.28f
                )
            )
        }
        rebuildAura()
    }

    private fun rebuildAura() {
        val w = width.toFloat().coerceAtLeast(100f)
        val h = height.toFloat().coerceAtLeast(100f)
        val colors = when (season) {
            IndianSeason.MONSOON -> intArrayOf(
                Color.argb(46, 63, 185, 225),
                Color.argb(26, 26, 130, 118),
                Color.TRANSPARENT
            )
            IndianSeason.DIWALI_AUTUMN -> intArrayOf(
                Color.argb(66, 245, 168, 56),
                Color.argb(30, 232, 108, 45),
                Color.TRANSPARENT
            )
            IndianSeason.WINTER -> intArrayOf(
                Color.argb(48, 122, 198, 245),
                Color.argb(24, 46, 148, 138),
                Color.TRANSPARENT
            )
            IndianSeason.SUMMER -> intArrayOf(
                Color.argb(54, 242, 190, 92),
                Color.argb(24, 46, 204, 113),
                Color.TRANSPARENT
            )
        }
        auraPaint.shader = RadialGradient(
            w * 0.5f, h * 0.14f, (w * 0.88f).coerceAtLeast(120f),
            colors,
            floatArrayOf(0f, 0.45f, 1f),
            Shader.TileMode.CLAMP
        )
    }

    private fun updateParticles() {
        val w = width.toFloat().coerceAtLeast(1f)
        val h = height.toFloat().coerceAtLeast(1f)
        if (season == IndianSeason.MONSOON) {
            for (p in particles) {
                p.y += p.speedY * 14f + 5f
                p.x -= 2.4f
                if (p.y > h + 20f) {
                    p.y = -20f
                    p.x = Random.nextFloat() * (w + 120f)
                }
                if (p.x < -20f) p.x = w + 20f
            }
        } else {
            for (p in particles) {
                p.y -= p.speedY
                p.x += sin(tick + p.phase) * 0.48f + p.driftX
                if (p.y < -14f) {
                    p.y = h + 14f
                    p.x = Random.nextFloat() * w
                }
                if (p.x < -14f) p.x = w + 14f
                if (p.x > w + 14f) p.x = -14f
            }
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(DesiTheme.BG_DEEP)
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), auraPaint)

        if (lightningAlpha > 1f) {
            canvas.drawColor(Color.argb(lightningAlpha.toInt(), 180, 230, 255))
        }

        if (season == IndianSeason.MONSOON) {
            for (p in particles) {
                rainPaint.color = Color.argb((p.alpha * 0.9f).toInt(), 155, 224, 240)
                canvas.drawLine(p.x, p.y, p.x - 7f, p.y + 22f, rainPaint)
            }
        } else {
            for (p in particles) {
                val shimmer = ((sin(tick * 2.1f + p.phase) + 1f) * 0.5f)
                val alpha = (p.alpha * (0.55f + 0.45f * shimmer)).toInt()
                particlePaint.color = when (season) {
                    IndianSeason.DIWALI_AUTUMN -> Color.argb(alpha, 255, 182, 72)
                    IndianSeason.WINTER -> Color.argb(alpha, 195, 232, 255)
                    else -> Color.argb(alpha, 245, 202, 112)
                }
                canvas.drawCircle(p.x, p.y, p.radius, particlePaint)
            }
        }
    }

    fun startAnimation() {
        if (running) return
        running = true
        removeCallbacks(frameRunnable)
        post(frameRunnable)
    }

    fun stopAnimation() {
        running = false
        removeCallbacks(frameRunnable)
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        startAnimation()
    }

    override fun onDetachedFromWindow() {
        stopAnimation()
        super.onDetachedFromWindow()
    }
}

/**
 * Live Breaking Desi News Ticker with pulsing LIVE dot & smooth horizontal marquee.
 */
class LiveNewsTickerView(ctx: Context, onClick: () -> Unit) : LinearLayout(ctx) {

    private val dotView: View
    private val headlineView: TextView
    private var pulseAnim: ObjectAnimator? = null

    init {
        orientation = HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        background = DesiTheme.rounded(Color.parseColor("#CC0D1E1A"), 0, ctx)
        setPadding(DesiTheme.dp(ctx, 10), DesiTheme.dp(ctx, 5), DesiTheme.dp(ctx, 10), DesiTheme.dp(ctx, 5))
        isClickable = true
        isFocusable = true

        dotView = View(ctx).apply {
            background = DesiTheme.circle(Color.parseColor("#FF5252"), Color.parseColor("#D50000"), ctx)
        }
        addView(dotView, LayoutParams(DesiTheme.dp(ctx, 7), DesiTheme.dp(ctx, 7)).apply {
            setMargins(0, 0, DesiTheme.dp(ctx, 5), 0)
        })

        val liveLabel = DesiTheme.label(ctx, "LIVE", 9.5f, DesiTheme.GOLD, bold = true)
        addView(liveLabel, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
            setMargins(0, 0, DesiTheme.dp(ctx, 8), 0)
        })

        headlineView = DesiTheme.label(ctx, "", 11f, DesiTheme.TEXT_PRIMARY, bold = false).apply {
            setSingleLine(true)
            ellipsize = TextUtils.TruncateAt.MARQUEE
            marqueeRepeatLimit = -1
            isSelected = true
            isFocusable = true
            isFocusableInTouchMode = false
        }
        addView(headlineView, LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f))

        setOnClickListener {
            LiveAnimations.hapticTick(this)
            onClick()
        }

        pulseAnim = ObjectAnimator.ofFloat(dotView, View.ALPHA, 1f, 0.2f, 1f).apply {
            duration = 1100L
            repeatCount = ValueAnimator.INFINITE
            start()
        }
    }

    fun setHeadline(text: String) {
        if (headlineView.text.toString() != text) {
            headlineView.text = "   $text   "
            headlineView.isSelected = true
        }
    }

    override fun onDetachedFromWindow() {
        pulseAnim?.cancel()
        super.onDetachedFromWindow()
    }
}

/**
 * Custom Canvas Animated Radial Life-Score Gauge (0–1000) with smooth arc sweep.
 */
class RadialScoreRingView(ctx: Context) : View(ctx) {

    private var animatedScore = 0f
    private var targetScore = 0
    private var rankSubtitle = "LIFE SCORE"

    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        color = Color.parseColor("#1D3B34")
    }
    private val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        color = DesiTheme.GOLD
    }
    private val scoreTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = DesiTheme.TEXT_PRIMARY
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }
    private val subTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = DesiTheme.GOLD
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }
    private val arcRect = RectF()

    fun setScore(score: Int, subtitle: String = "LIFE SCORE") {
        targetScore = score.coerceIn(0, 1000)
        rankSubtitle = subtitle
        ValueAnimator.ofFloat(0f, targetScore.toFloat()).apply {
            duration = 900L
            interpolator = DecelerateInterpolator()
            addUpdateListener {
                animatedScore = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val size = minOf(width, height).toFloat().coerceAtLeast(10f)
        val stroke = size * 0.10f
        trackPaint.strokeWidth = stroke
        arcPaint.strokeWidth = stroke
        val pad = stroke * 0.8f
        val left = (width - size) * 0.5f + pad
        val top = (height - size) * 0.5f + pad
        arcRect.set(left, top, left + size - pad * 2f, top + size - pad * 2f)

        canvas.drawArc(arcRect, 135f, 270f, false, trackPaint)
        val sweep = (animatedScore / 1000f) * 270f
        arcPaint.color = when {
            animatedScore >= 750f -> DesiTheme.GOLD
            animatedScore >= 500f -> DesiTheme.STAT_HAPPY
            else -> DesiTheme.STAT_SMARTS
        }
        canvas.drawArc(arcRect, 135f, sweep, false, arcPaint)

        scoreTextPaint.textSize = size * 0.25f
        subTextPaint.textSize = size * 0.095f
        val cx = width * 0.5f
        val cy = height * 0.5f
        canvas.drawText(animatedScore.toInt().toString(), cx, cy + size * 0.05f, scoreTextPaint)
        canvas.drawText(rankSubtitle, cx, cy + size * 0.22f, subTextPaint)
    }
}

/**
 * Luxury Sliding Top Notification Banner (Glassmorphism Toast replacement).
 */
class DesiBannerOverlay(ctx: Context) : FrameLayout(ctx) {

    init {
        isClickable = false
        isFocusable = false
    }

    fun showBanner(title: String, accentColor: Int = DesiTheme.GOLD) {
        removeAllViews()
        val card = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = DesiTheme.rounded(Color.parseColor("#F2122924"), 18, context, strokeColor = accentColor, strokeDp = 1)
            setPadding(DesiTheme.dp(context, 14), DesiTheme.dp(context, 10), DesiTheme.dp(context, 14), DesiTheme.dp(context, 10))
            elevation = DesiTheme.dp(context, 10).toFloat()

            addView(DesiTheme.label(context, title, 13f, DesiTheme.TEXT_PRIMARY, bold = true))
        }
        val params = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            setMargins(DesiTheme.dp(context, 14), DesiTheme.dp(context, 58), DesiTheme.dp(context, 14), 0)
        }
        addView(card, params)

        val startY = -DesiTheme.dp(context, 70).toFloat()
        card.translationY = startY
        card.alpha = 0f
        card.animate()
            .translationY(0f)
            .alpha(1f)
            .setDuration(260L)
            .setInterpolator(OvershootInterpolator(1.1f))
            .withEndAction {
                card.postDelayed({
                    card.animate()
                        .translationY(startY)
                        .alpha(0f)
                        .setDuration(240L)
                        .withEndAction { removeView(card) }
                        .start()
                }, 2200L)
            }
            .start()
    }
}

/**
 * Custom Canvas confetti / golden spark burst overlay for milestones, birthdays, viral hits & jackpots.
 */
class CelebrationBurstView(ctx: Context) : View(ctx) {

    private data class Spark(
        var x: Float,
        var y: Float,
        var vx: Float,
        var vy: Float,
        var size: Float,
        var color: Int,
        var life: Float
    )

    private val sparks = mutableListOf<Spark>()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var active = false

    private val palette = intArrayOf(
        Color.parseColor("#F2BE5C"),
        Color.parseColor("#2ECC71"),
        Color.parseColor("#F39C38"),
        Color.parseColor("#E57CC0"),
        Color.parseColor("#3FA3F5"),
        Color.WHITE
    )

    private val stepRunnable = object : Runnable {
        override fun run() {
            if (!active) return
            val it = sparks.iterator()
            while (it.hasNext()) {
                val s = it.next()
                s.x += s.vx
                s.y += s.vy
                s.vy += 0.42f
                s.vx *= 0.985f
                s.life -= 0.024f
                if (s.life <= 0f) it.remove()
            }
            invalidate()
            if (sparks.isNotEmpty()) {
                postDelayed(this, 16L)
            } else {
                active = false
            }
        }
    }

    fun triggerBurst() {
        val cx = (width.takeIf { it > 0 } ?: resources.displayMetrics.widthPixels) * 0.5f
        val cy = (height.takeIf { it > 0 } ?: resources.displayMetrics.heightPixels) * 0.35f
        repeat(48) {
            val angle = Random.nextDouble(0.0, Math.PI * 2)
            val speed = Random.nextFloat() * 15f + 4f
            sparks.add(
                Spark(
                    x = cx,
                    y = cy,
                    vx = (cos(angle) * speed).toFloat(),
                    vy = (sin(angle) * speed).toFloat() - 6f,
                    size = Random.nextFloat() * 7.5f + 4f,
                    color = palette.random(),
                    life = 1f
                )
            )
        }
        if (!active) {
            active = true
            post(stepRunnable)
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        for (s in sparks) {
            paint.color = s.color
            paint.alpha = (s.life.coerceIn(0f, 1f) * 255).toInt()
            canvas.drawCircle(s.x, s.y, s.size, paint)
        }
    }
}

/**
 * BitLife-style smooth animated horizontal stat bar with live width transition and change pulse.
 */
class AnimatedStatBar(
    ctx: Context,
    emoji: String,
    labelText: String,
    private val barColor: Int
) : LinearLayout(ctx) {

    private val fillView: View
    private val percentText: TextView
    private val track: FrameLayout
    private var currentValue: Int = -1

    init {
        orientation = HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(0, DesiTheme.dp(ctx, 2), 0, DesiTheme.dp(ctx, 2))

        val title = DesiTheme.label(ctx, "$emoji $labelText", 11.5f, DesiTheme.TEXT_PRIMARY, bold = true)
        addView(title, LayoutParams(DesiTheme.dp(ctx, 88), LayoutParams.WRAP_CONTENT))

        track = FrameLayout(ctx).apply {
            background = DesiTheme.rounded(Color.parseColor("#1D3831"), 99, ctx)
            clipToOutline = true
        }
        fillView = View(ctx).apply {
            background = DesiTheme.rounded(barColor, 99, ctx)
        }
        track.addView(fillView, FrameLayout.LayoutParams(0, LayoutParams.MATCH_PARENT))
        addView(track, LayoutParams(0, DesiTheme.dp(ctx, 10), 1f))

        percentText = DesiTheme.label(ctx, "0%", 11.5f, DesiTheme.TEXT_PRIMARY, bold = true, gravity = Gravity.END)
        addView(percentText, LayoutParams(DesiTheme.dp(ctx, 38), LayoutParams.WRAP_CONTENT))
    }

    fun setValue(target: Int, animate: Boolean = true) {
        val safeTarget = target.coerceIn(0, 100)
        val old = if (currentValue < 0) safeTarget else currentValue
        currentValue = safeTarget
        percentText.text = "$safeTarget%"

        val dynamicColor = if (safeTarget < 25) DesiTheme.STAT_HEALTH else barColor
        fillView.background = DesiTheme.rounded(dynamicColor, 99, context)

        track.post {
            val maxW = track.width.coerceAtLeast(1)
            val fromW = ((old / 100f) * maxW).toInt()
            val toW = ((safeTarget / 100f) * maxW).toInt()

            if (!animate || fromW == toW) {
                fillView.layoutParams = fillView.layoutParams.apply { width = toW }
                fillView.requestLayout()
            } else {
                ValueAnimator.ofInt(fromW, toW).apply {
                    duration = 165L
                    interpolator = DecelerateInterpolator()
                    addUpdateListener { anim ->
                        fillView.layoutParams = fillView.layoutParams.apply {
                            width = anim.animatedValue as Int
                        }
                        fillView.requestLayout()
                    }
                    start()
                }
                percentText.setTextColor(if (safeTarget > old) DesiTheme.STAT_HAPPY else DesiTheme.STAT_HEALTH)
                percentText.postDelayed({ percentText.setTextColor(DesiTheme.TEXT_PRIMARY) }, 650L)
            }
        }
    }
}

/**
 * Floating delta popups (+₹25,000, 😊 +10, 🌟 +6 Fame) that rise and fade above the screen.
 */
class FloatingDeltaOverlay(ctx: Context) : FrameLayout(ctx) {

    init {
        isClickable = false
        isFocusable = false
    }

    fun showDelta(delta: StatDelta) {
        val badges = mutableListOf<Pair<String, Int>>()
        if (!delta.highlightText.isNullOrBlank()) {
            badges.add("✨ ${delta.highlightText}" to DesiTheme.GOLD)
        }
        if (delta.cashDelta != 0) {
            val sign = if (delta.cashDelta > 0) "+" else "-"
            val color = if (delta.cashDelta > 0) DesiTheme.STAT_HAPPY else DesiTheme.STAT_HEALTH
            badges.add("$sign${DesiLifeProfile.formatInr(kotlin.math.abs(delta.cashDelta).toLong())}" to color)
        }
        if (delta.happinessDelta != 0) badges.add("😊 ${signed(delta.happinessDelta)}" to pickColor(delta.happinessDelta))
        if (delta.healthDelta != 0) badges.add("❤️ ${signed(delta.healthDelta)}" to pickColor(delta.healthDelta))
        if (delta.intelDelta != 0) badges.add("🧠 ${signed(delta.intelDelta)}" to pickColor(delta.intelDelta))
        if (delta.looksDelta != 0) badges.add("✨ ${signed(delta.looksDelta)}" to pickColor(delta.looksDelta))
        if (delta.fameDelta != 0) badges.add("🌟 ${signed(delta.fameDelta)} Fame" to DesiTheme.GOLD)
        if (delta.karmaDelta != 0) badges.add("🪷 ${signed(delta.karmaDelta)} Karma" to pickColor(delta.karmaDelta))
        if (delta.stressDelta != 0) badges.add("🌿 ${signed(delta.stressDelta)} Stress" to pickColor(-delta.stressDelta))

        badges.take(4).forEachIndexed { idx, (label, color) ->
            postDelayed({ spawnFloatingPill(label, color, idx) }, idx * 130L)
        }
    }

    private fun signed(v: Int): String = if (v > 0) "+$v" else "$v"
    private fun pickColor(v: Int): Int = if (v > 0) DesiTheme.STAT_HAPPY else DesiTheme.STAT_HEALTH

    private fun spawnFloatingPill(text: String, accentColor: Int, slot: Int) {
        val pill = DesiTheme.pill(
            context,
            text,
            Color.parseColor("#E610231F"),
            accentColor,
            strokeColor = accentColor
        )
        val params = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
            gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
            bottomMargin = DesiTheme.dp(context, 150 + slot * 32)
        }
        addView(pill, params)

        pill.alpha = 0f
        pill.scaleX = 0.85f
        pill.scaleY = 0.85f

        val fadeIn = ObjectAnimator.ofFloat(pill, View.ALPHA, 0f, 1f).setDuration(180L)
        val scaleX = ObjectAnimator.ofFloat(pill, View.SCALE_X, 0.85f, 1f).setDuration(200L)
        val scaleY = ObjectAnimator.ofFloat(pill, View.SCALE_Y, 0.85f, 1f).setDuration(200L)
        val rise = ObjectAnimator.ofFloat(pill, View.TRANSLATION_Y, 0f, -DesiTheme.dp(context, 84).toFloat()).setDuration(1250L)
        val fadeOut = ObjectAnimator.ofFloat(pill, View.ALPHA, 1f, 0f).apply {
            startDelay = 850L
            duration = 400L
        }

        AnimatorSet().apply {
            playTogether(fadeIn, scaleX, scaleY, rise, fadeOut)
            start()
        }
        postDelayed({ removeView(pill) }, 1350L)
    }
}

object LiveAnimations {

    fun hapticTick(view: View?) {
        view?.performHapticFeedback(
            HapticFeedbackConstants.VIRTUAL_KEY,
            HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING
        )
    }

    fun hapticCelebrate(view: View?) {
        view?.performHapticFeedback(
            HapticFeedbackConstants.LONG_PRESS,
            HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING
        )
    }

    fun bounceTap(view: View) {
        hapticTick(view)
        DesiSoundFX.tap()
        view.animate().cancel()
        view.animate()
            .scaleX(0.93f)
            .scaleY(0.93f)
            .setDuration(45L)
            .withEndAction {
                view.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(110L)
                    .setInterpolator(OvershootInterpolator(2.2f))
                    .start()
            }
            .start()
    }

    fun popIn(view: View) {
        view.alpha = 0f
        view.scaleX = 0.90f
        view.scaleY = 0.90f
        view.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(140L)
            .setInterpolator(OvershootInterpolator(1.15f))
            .start()
    }

    fun staggerSlideIn(view: View, index: Int) {
        view.alpha = 0f
        view.translationY = DesiTheme.dp(view.context, 16).toFloat()
        view.animate()
            .alpha(1f)
            .translationY(0f)
            .setStartDelay((index * 14L).coerceAtMost(90L))
            .setDuration(135L)
            .setInterpolator(DecelerateInterpolator())
            .start()
    }

    fun startOrbPulse(view: View): AnimatorSet {
        val sx = ObjectAnimator.ofFloat(view, View.SCALE_X, 1f, 1.07f, 1f).apply {
            repeatCount = ValueAnimator.INFINITE
            duration = 1900L
        }
        val sy = ObjectAnimator.ofFloat(view, View.SCALE_Y, 1f, 1.07f, 1f).apply {
            repeatCount = ValueAnimator.INFINITE
            duration = 1900L
        }
        return AnimatorSet().apply {
            playTogether(sx, sy)
            start()
        }
    }

    fun animateCashRoll(textView: TextView, fromValue: Int, toValue: Int) {
        if (fromValue == toValue) {
            textView.text = DesiLifeProfile.formatInr(toValue.toLong())
            return
        }
        ValueAnimator.ofInt(fromValue, toValue).apply {
            duration = 210L
            interpolator = DecelerateInterpolator()
            addUpdateListener { anim ->
                val v = anim.animatedValue as Int
                textView.text = DesiLifeProfile.formatInr(v.toLong())
            }
            start()
        }
    }
}


/**
 * Animated Glowing Emerald & Gold Net Worth Sparkline Graph (Custom Canvas).
 */
class WealthSparklineView(ctx: Context) : View(ctx) {

    private var points: List<Long> = emptyList()
    private var revealProgress = 1f

    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#24443B")
        strokeWidth = 1.5f
    }
    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = DesiTheme.GOLD
        style = Paint.Style.STROKE
        strokeWidth = 5f
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.FILL
    }
    private val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(90, 242, 190, 92)
        style = Paint.Style.FILL
    }
    private val linePath = Path()
    private val fillPath = Path()

    fun setHistory(data: List<Long>) {
        points = if (data.size == 1) listOf(data.first(), data.first()) else data
        ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 850L
            interpolator = DecelerateInterpolator()
            addUpdateListener {
                revealProgress = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat().coerceAtLeast(10f)
        val h = height.toFloat().coerceAtLeast(10f)
        val padX = 18f
        val padY = 18f

        // Subtle horizontal guide lines
        for (i in 0..2) {
            val gy = padY + (h - padY * 2f) * (i / 2f)
            canvas.drawLine(padX, gy, w - padX, gy, gridPaint)
        }

        if (points.size < 2) return

        val minVal = points.minOrNull() ?: 0L
        val maxVal = points.maxOrNull() ?: 1L
        val span = (maxVal - minVal).coerceAtLeast(1L).toFloat()

        val countToDraw = ((points.size - 1) * revealProgress).toInt().coerceIn(1, points.size - 1)
        val stepX = (w - padX * 2f) / (points.size - 1).coerceAtLeast(1)

        linePath.reset()
        fillPath.reset()

        var lastX = padX
        var lastY = h - padY
        for (i in 0..countToDraw) {
            val x = padX + i * stepX
            val norm = (points[i] - minVal).toFloat() / span
            val y = (h - padY) - norm * (h - padY * 2f)
            if (i == 0) {
                linePath.moveTo(x, y)
                fillPath.moveTo(x, h - padY)
                fillPath.lineTo(x, y)
            } else {
                linePath.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
            lastX = x
            lastY = y
        }
        fillPath.lineTo(lastX, h - padY)
        fillPath.close()

        fillPaint.shader = LinearGradient(
            0f, padY, 0f, h - padY,
            Color.argb(115, 242, 190, 92),
            Color.argb(10, 46, 204, 113),
            Shader.TileMode.CLAMP
        )

        canvas.drawPath(fillPath, fillPaint)
        canvas.drawPath(linePath, linePaint)
        canvas.drawCircle(lastX, lastY, 13f, haloPaint)
        canvas.drawCircle(lastX, lastY, 6f, dotPaint)
    }
}

/**
 * Celebratory Golden Ripple + Floating "AGE XX" Milestone Splash Overlay on every birthday.
 */
class AgeUpFlashOverlay(ctx: Context) : FrameLayout(ctx) {

    init {
        isClickable = false
        isFocusable = false
    }

    fun flashAge(age: Int, seasonEmoji: String) {
        removeAllViews()
        val badge = DesiTheme.label(
            context,
            "$seasonEmoji  AGE $age",
            26f,
            DesiTheme.GOLD,
            bold = true,
            gravity = Gravity.CENTER
        ).apply {
            background = DesiTheme.rounded(Color.parseColor("#E610231F"), 99, context, strokeColor = DesiTheme.GOLD, strokeDp = 2)
            setPadding(DesiTheme.dp(context, 24), DesiTheme.dp(context, 12), DesiTheme.dp(context, 24), DesiTheme.dp(context, 12))
            elevation = DesiTheme.dp(context, 14).toFloat()
        }

        val params = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT, Gravity.CENTER)
        addView(badge, params)

        badge.alpha = 0f
        badge.scaleX = 0.65f
        badge.scaleY = 0.65f

        val fadeIn = ObjectAnimator.ofFloat(badge, View.ALPHA, 0f, 1f).setDuration(190L)
        val sx = ObjectAnimator.ofFloat(badge, View.SCALE_X, 0.65f, 1.06f, 1f).setDuration(300L)
        val sy = ObjectAnimator.ofFloat(badge, View.SCALE_Y, 0.65f, 1.06f, 1f).setDuration(300L)
        val drift = ObjectAnimator.ofFloat(badge, View.TRANSLATION_Y, 0f, -DesiTheme.dp(context, 46).toFloat()).apply {
            startDelay = 320L
            duration = 560L
        }
        val fadeOut = ObjectAnimator.ofFloat(badge, View.ALPHA, 1f, 0f).apply {
            startDelay = 480L
            duration = 380L
        }

        AnimatorSet().apply {
            playTogether(fadeIn, sx, sy, drift, fadeOut)
            start()
        }
        postDelayed({ removeView(badge) }, 920L)
    }
}

/**
 * Zero-asset procedural tactile Sound FX using Android's ToneGenerator (100% crash-safe & toggleable).
 */
object DesiSoundFX {
    @Volatile
    var enabled: Boolean = true
    private var toneGen: ToneGenerator? = null

    private fun play(toneType: Int, durationMs: Int) {
        if (!enabled) return
        runCatching {
            if (toneGen == null) {
                toneGen = ToneGenerator(AudioManager.STREAM_MUSIC, 42)
            }
            toneGen?.startTone(toneType, durationMs)
        }
    }

    fun tap() = play(ToneGenerator.TONE_PROP_BEEP, 35)
    fun coin() = play(ToneGenerator.TONE_PROP_ACK, 85)
    fun celebrate() = play(ToneGenerator.TONE_PROP_BEEP2, 160)
    fun alert() = play(ToneGenerator.TONE_PROP_NACK, 110)

    fun release() {
        runCatching { toneGen?.release() }
        toneGen = null
    }
}


/**
 * Animated 5-Axis Glowing Pentagon Radar Chart (Happy, Health, Smarts, Looks, Fame).
 */
class StatPentagonRadarView(ctx: Context) : View(ctx) {

    private val labels = listOf("😊 Happy", "❤️ Health", "🧠 Smarts", "✨ Looks", "🌟 Fame")
    private var values = floatArrayOf(75f, 80f, 60f, 65f, 20f)
    private var animFactor = 0f

    private val webPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f
        color = Color.parseColor("#2A5247")
    }
    private val polyFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.argb(95, 46, 204, 113)
    }
    private val polyStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 4.5f
        color = DesiTheme.GOLD
    }
    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.WHITE
    }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = DesiTheme.TEXT_PRIMARY
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }
    private val polyPath = Path()
    private val webPath = Path()

    fun setStats(happy: Int, health: Int, smarts: Int, looks: Int, fame: Int) {
        values = floatArrayOf(
            happy.coerceIn(5, 100).toFloat(),
            health.coerceIn(5, 100).toFloat(),
            smarts.coerceIn(5, 100).toFloat(),
            looks.coerceIn(5, 100).toFloat(),
            fame.coerceIn(5, 100).toFloat()
        )
        ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 800L
            interpolator = DecelerateInterpolator()
            addUpdateListener {
                animFactor = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat().coerceAtLeast(40f)
        val h = height.toFloat().coerceAtLeast(40f)
        val cx = w * 0.5f
        val cy = h * 0.52f
        val maxR = minOf(w, h) * 0.34f
        labelPaint.textSize = (minOf(w, h) * 0.068f).coerceIn(22f, 34f)

        // Draw 3 concentric pentagon webs
        for (ring in 1..3) {
            val r = maxR * (ring / 3f)
            webPath.reset()
            for (i in 0 until 5) {
                val angle = Math.toRadians((-90.0 + i * 72.0))
                val x = cx + (cos(angle) * r).toFloat()
                val y = cy + (sin(angle) * r).toFloat()
                if (i == 0) webPath.moveTo(x, y) else webPath.lineTo(x, y)
            }
            webPath.close()
            canvas.drawPath(webPath, webPaint)
        }

        // Draw axis spokes + labels
        for (i in 0 until 5) {
            val angle = Math.toRadians((-90.0 + i * 72.0))
            val ex = cx + (cos(angle) * maxR).toFloat()
            val ey = cy + (sin(angle) * maxR).toFloat()
            canvas.drawLine(cx, cy, ex, ey, webPaint)

            val lx = cx + (cos(angle) * (maxR + 34f)).toFloat()
            val ly = cy + (sin(angle) * (maxR + 28f)).toFloat() + 8f
            canvas.drawText(labels[i], lx, ly, labelPaint)
        }

        // Draw animated stat polygon
        polyPath.reset()
        val pts = mutableListOf<Pair<Float, Float>>()
        for (i in 0 until 5) {
            val angle = Math.toRadians((-90.0 + i * 72.0))
            val r = maxR * (values[i] / 100f) * animFactor
            val px = cx + (cos(angle) * r).toFloat()
            val py = cy + (sin(angle) * r).toFloat()
            pts.add(px to py)
            if (i == 0) polyPath.moveTo(px, py) else polyPath.lineTo(px, py)
        }
        polyPath.close()
        canvas.drawPath(polyPath, polyFillPaint)
        canvas.drawPath(polyPath, polyStrokePaint)
        for ((px, py) in pts) {
            canvas.drawCircle(px, py, 6.5f, dotPaint)
        }
    }
}

/**
 * Custom Canvas Visual Indian Family Dynasty Tree showing Ancestors -> You + Partner -> Children & Pet.
 */
class DynastyTreeCanvasView(ctx: Context) : View(ctx) {

    private var ancestorLabel = "Gen #1 Roots"
    private var selfLabel = "You"
    private var partnerLabel: String? = null
    private var childrenLabels: List<String> = emptyList()
    private var petLabel: String? = null

    private val branchPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = DesiTheme.GOLD
        strokeWidth = 4f
        style = Paint.Style.STROKE
    }
    private val nodeFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = DesiTheme.BG_CARD_ALT
        style = Paint.Style.FILL
    }
    private val selfNodeFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#255A4A")
        style = Paint.Style.FILL
    }
    private val nodeStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = DesiTheme.GOLD
        strokeWidth = 3f
        style = Paint.Style.STROKE
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = DesiTheme.TEXT_PRIMARY
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }
    private val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = DesiTheme.GOLD
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }
    private val boxRect = RectF()

    fun setDynasty(
        ancestor: String,
        selfName: String,
        partner: String?,
        children: List<String>,
        pet: String?
    ) {
        ancestorLabel = ancestor
        selfLabel = selfName
        partnerLabel = partner?.takeIf { it.isNotBlank() }
        childrenLabels = children.take(4)
        petLabel = pet?.takeIf { it.isNotBlank() }
        invalidate()
    }

    private fun drawNode(canvas: Canvas, cx: Float, cy: Float, w: Float, h: Float, title: String, sub: String, highlight: Boolean = false) {
        boxRect.set(cx - w * 0.5f, cy - h * 0.5f, cx + w * 0.5f, cy + h * 0.5f)
        canvas.drawRoundRect(boxRect, 22f, 22f, if (highlight) selfNodeFill else nodeFill)
        canvas.drawRoundRect(boxRect, 22f, 22f, nodeStroke)

        val trimmed = if (title.length > 15) title.take(14) + "…" else title
        canvas.drawText(trimmed, cx, cy - 4f, textPaint)
        canvas.drawText(sub, cx, cy + 20f, subPaint)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat().coerceAtLeast(100f)
        val h = height.toFloat().coerceAtLeast(100f)
        textPaint.textSize = (w * 0.033f).coerceIn(22f, 30f)
        subPaint.textSize = (w * 0.025f).coerceIn(17f, 23f)

        val topY = h * 0.16f
        val midY = h * 0.49f
        val botY = h * 0.82f
        val boxW = (w * 0.36f).coerceIn(180f, 320f)
        val boxH = (h * 0.19f).coerceIn(66f, 96f)

        val selfX = if (partnerLabel != null) w * 0.29f else w * 0.5f
        val partnerX = w * 0.71f

        // Connecting branches: Ancestor -> You
        canvas.drawLine(w * 0.5f, topY + boxH * 0.5f, selfX, midY - boxH * 0.5f, branchPaint)

        // You <-> Partner marriage/bond branch
        if (partnerLabel != null) {
            canvas.drawLine(selfX + boxW * 0.5f, midY, partnerX - boxW * 0.5f, midY, branchPaint)
        }

        // Bottom nodes (Children + Pet)
        val bottomNodes = mutableListOf<Pair<String, String>>()
        childrenLabels.forEach { bottomNodes.add(it to "HEIR") }
        petLabel?.let { bottomNodes.add("🐾 $it" to "PET") }

        val originX = if (partnerLabel != null) w * 0.5f else selfX
        if (bottomNodes.isEmpty()) {
            canvas.drawLine(originX, midY + boxH * 0.5f, w * 0.5f, botY - boxH * 0.5f, branchPaint)
            drawNode(canvas, w * 0.5f, botY, boxW * 1.15f, boxH * 0.88f, "Future Heirs", "START A FAMILY")
        } else {
            val count = bottomNodes.size
            val childW = ((w - 40f) / count - 14f).coerceIn(120f, boxW * 0.92f)
            for (i in bottomNodes.indices) {
                val cx = (w / (count + 1)) * (i + 1)
                canvas.drawLine(originX, midY + boxH * 0.5f, cx, botY - boxH * 0.44f, branchPaint)
                drawNode(canvas, cx, botY, childW, boxH * 0.88f, bottomNodes[i].first, bottomNodes[i].second)
            }
        }

        // Draw Ancestor & Self & Partner nodes on top of lines
        drawNode(canvas, w * 0.5f, topY, boxW * 1.1f, boxH * 0.9f, ancestorLabel, "LINEAGE ROOTS")
        drawNode(canvas, selfX, midY, boxW, boxH, selfLabel, "ACTIVE PLAYER", highlight = true)
        partnerLabel?.let { p ->
            drawNode(canvas, partnerX, midY, boxW, boxH, p, "PARTNER")
        }
    }
}
