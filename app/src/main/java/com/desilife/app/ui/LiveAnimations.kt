package com.desilife.app.ui

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.view.Gravity
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import com.desilife.app.core.StatDelta
import com.desilife.app.engine.DesiLifeProfile
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Ambient live canvas backdrop: gentle drifting golden diya/bokeh particles + breathing emerald aura.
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
    private val auraPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var running = false
    private var tick = 0f

    private val frameRunnable = object : Runnable {
        override fun run() {
            if (!running) return
            tick += 0.03f
            updateParticles()
            invalidate()
            postDelayed(this, 33L) // Smooth lightweight ~30fps
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (w <= 0 || h <= 0) return
        particles.clear()
        repeat(24) {
            particles.add(
                Particle(
                    x = Random.nextFloat() * w,
                    y = Random.nextFloat() * h,
                    radius = Random.nextFloat() * 4.5f + 1.8f,
                    speedY = Random.nextFloat() * 0.7f + 0.25f,
                    driftX = Random.nextFloat() * 0.5f - 0.25f,
                    alpha = Random.nextInt(35, 115),
                    phase = Random.nextFloat() * 6.28f
                )
            )
        }
        auraPaint.shader = RadialGradient(
            w * 0.5f, h * 0.14f, (w * 0.85f).coerceAtLeast(100f),
            intArrayOf(Color.argb(52, 242, 190, 92), Color.argb(22, 46, 204, 113), Color.TRANSPARENT),
            floatArrayOf(0f, 0.45f, 1f),
            Shader.TileMode.CLAMP
        )
    }

    private fun updateParticles() {
        val w = width.toFloat().coerceAtLeast(1f)
        val h = height.toFloat().coerceAtLeast(1f)
        for (p in particles) {
            p.y -= p.speedY
            p.x += sin(tick + p.phase) * 0.45f + p.driftX
            if (p.y < -12f) {
                p.y = h + 12f
                p.x = Random.nextFloat() * w
            }
            if (p.x < -12f) p.x = w + 12f
            if (p.x > w + 12f) p.x = -12f
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(DesiTheme.BG_DEEP)
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), auraPaint)

        for (p in particles) {
            val shimmer = ((sin(tick * 2f + p.phase) + 1f) * 0.5f)
            particlePaint.color = Color.argb((p.alpha * (0.55f + 0.45f * shimmer)).toInt(), 245, 202, 112)
            canvas.drawCircle(p.x, p.y, p.radius, particlePaint)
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
                s.vy += 0.42f // Gravity
                s.vx *= 0.985f
                s.life -= 0.025f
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
        repeat(42) {
            val angle = Random.nextDouble(0.0, Math.PI * 2)
            val speed = Random.nextFloat() * 14f + 4f
            sparks.add(
                Spark(
                    x = cx,
                    y = cy,
                    vx = (cos(angle) * speed).toFloat(),
                    vy = (sin(angle) * speed).toFloat() - 6f,
                    size = Random.nextFloat() * 7f + 4f,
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

        // Dynamic color warning when stat is critically low
        val dynamicColor = when {
            safeTarget < 25 -> DesiTheme.STAT_HEALTH
            else -> barColor
        }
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
                    duration = 420L
                    interpolator = DecelerateInterpolator()
                    addUpdateListener { anim ->
                        fillView.layoutParams = fillView.layoutParams.apply {
                            width = anim.animatedValue as Int
                        }
                        fillView.requestLayout()
                    }
                    start()
                }
                // Brief highlight pulse on percentage text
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

    fun bounceTap(view: View) {
        view.animate().cancel()
        view.animate()
            .scaleX(0.93f)
            .scaleY(0.93f)
            .setDuration(75L)
            .withEndAction {
                view.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(170L)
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
            .setDuration(240L)
            .setInterpolator(OvershootInterpolator(1.3f))
            .start()
    }

    fun staggerSlideIn(view: View, index: Int) {
        view.alpha = 0f
        view.translationY = DesiTheme.dp(view.context, 16).toFloat()
        view.animate()
            .alpha(1f)
            .translationY(0f)
            .setStartDelay((index * 35L).coerceAtMost(220L))
            .setDuration(240L)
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
            duration = 520L
            interpolator = DecelerateInterpolator()
            addUpdateListener { anim ->
                val v = anim.animatedValue as Int
                textView.text = DesiLifeProfile.formatInr(v.toLong())
            }
            start()
        }
    }
}
