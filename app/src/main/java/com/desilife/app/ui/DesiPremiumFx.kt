package com.desilife.app.ui

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.RenderEffect
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.os.Build
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.animation.LinearInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.TextView
import java.lang.ref.WeakReference
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Global Ultra Live FX switch & hardware-accelerated GPU Frosted Glass Blur Controller (Android 12+).
 */
object DesiPremiumFx {

    @Volatile
    var ultraFxEnabled: Boolean = true

    private var blurTargetRef: WeakReference<View>? = null
    private var activeBlurCount: Int = 0

    fun attachBlurTarget(view: View?) {
        clearAllBlur()
        blurTargetRef = if (view != null) WeakReference(view) else null
    }

    fun pushModalBlur() {
        if (!ultraFxEnabled) return
        activeBlurCount++
        if (activeBlurCount == 1) {
            applyBlur(true)
        }
    }

    fun popModalBlur() {
        if (activeBlurCount > 0) activeBlurCount--
        if (activeBlurCount == 0) {
            applyBlur(false)
        }
    }

    fun clearAllBlur() {
        activeBlurCount = 0
        applyBlur(false)
    }

    private fun applyBlur(enable: Boolean) {
        val target = blurTargetRef?.get() ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            target.setRenderEffect(
                if (enable) RenderEffect.createBlurEffect(18f, 18f, Shader.TileMode.CLAMP)
                else null
            )
        }
        target.animate().cancel()
        target.animate()
            .scaleX(if (enable) 0.975f else 1f)
            .scaleY(if (enable) 0.975f else 1f)
            .setDuration(150L)
            .start()
    }

    /**
     * Multi-layer Realistic Frosted Glass Card with top-edge light bevel reflection.
     */
    fun glassCardDrawable(
        ctx: Context,
        topColor: Int,
        bottomColor: Int,
        radiusDp: Int,
        borderColor: Int = DesiTheme.BORDER_SUBTLE
    ): Drawable {
        val base = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(topColor, bottomColor)
        ).apply {
            cornerRadius = DesiTheme.dp(ctx, radiusDp).toFloat()
            setStroke(DesiTheme.dp(ctx, 1).coerceAtLeast(1), borderColor)
        }

        val topSheen = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(Color.argb(42, 255, 245, 220), Color.TRANSPARENT)
        ).apply {
            cornerRadius = DesiTheme.dp(ctx, radiusDp).toFloat()
        }

        val layer = LayerDrawable(arrayOf(base, topSheen))
        layer.setLayerInset(1, DesiTheme.dp(ctx, 1), DesiTheme.dp(ctx, 1), DesiTheme.dp(ctx, 1), DesiTheme.dp(ctx, 18))
        return layer
    }

    /**
     * Tactile 3D micro-tilt & spring physics on card touch (never consumes click events).
     */
    fun attach3DTiltPhysics(view: View) {
        view.setOnTouchListener { v, event ->
            if (!ultraFxEnabled) return@setOnTouchListener false
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    val w = v.width.toFloat().coerceAtLeast(1f)
                    val h = v.height.toFloat().coerceAtLeast(1f)
                    val nx = ((event.x / w) - 0.5f).coerceIn(-0.5f, 0.5f)
                    val ny = ((event.y / h) - 0.5f).coerceIn(-0.5f, 0.5f)
                    v.animate().cancel()
                    v.animate()
                        .scaleX(0.968f)
                        .scaleY(0.968f)
                        .rotationY(nx * 5.5f)
                        .rotationX(-ny * 4.5f)
                        .setDuration(65L)
                        .start()
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    v.animate().cancel()
                    v.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .rotationX(0f)
                        .rotationY(0f)
                        .setDuration(170L)
                        .setInterpolator(OvershootInterpolator(1.8f))
                        .start()
                }
            }
            false
        }
    }
}

/**
 * Brushed 24K Metallic Gold CTA Button with real-time sweeping specular light reflection.
 */
class ShimmerGoldButton(ctx: Context, labelText: String) : TextView(ctx) {

    private var shimmerOffset = -1f
    private val shimmerPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val bevelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.2f
        color = Color.argb(120, 255, 252, 235)
    }
    private val shaderMatrix = Matrix()
    private val clipRect = RectF()
    private val clipPath = Path()
    private var shimmerShader: LinearGradient? = null
    private var animator: ValueAnimator? = null
    private val radiusPx = DesiTheme.dp(ctx, 16).toFloat()

    init {
        text = labelText
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
        setTextColor(DesiTheme.TEXT_DARK)
        gravity = Gravity.CENTER
        typeface = Typeface.create("sans-serif", Typeface.BOLD)
        includeFontPadding = false
        background = DesiTheme.gradient(DesiTheme.GOLD, DesiTheme.SAFFRON, 16, ctx, strokeColor = Color.parseColor("#FFE4A3"))
        setPadding(DesiTheme.dp(ctx, 16), DesiTheme.dp(ctx, 14), DesiTheme.dp(ctx, 16), DesiTheme.dp(ctx, 14))
        elevation = DesiTheme.dp(ctx, 5).toFloat()
        isClickable = true
        isFocusable = true
        DesiPremiumFx.attach3DTiltPhysics(this)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (w <= 0 || h <= 0) return
        clipRect.set(0f, 0f, w.toFloat(), h.toFloat())
        clipPath.reset()
        clipPath.addRoundRect(clipRect, radiusPx, radiusPx, Path.Direction.CW)
        val bandW = (w * 0.42f).coerceAtLeast(80f)
        shimmerShader = LinearGradient(
            0f, 0f, bandW, h.toFloat() * 0.6f,
            intArrayOf(
                Color.TRANSPARENT,
                Color.argb(135, 255, 255, 245),
                Color.TRANSPARENT
            ),
            floatArrayOf(0f, 0.5f, 1f),
            Shader.TileMode.CLAMP
        )
        shimmerPaint.shader = shimmerShader
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (!DesiPremiumFx.ultraFxEnabled) return
        animator?.cancel()
        animator = ValueAnimator.ofFloat(-0.6f, 2.2f).apply {
            duration = 2600L
            repeatCount = ValueAnimator.INFINITE
            interpolator = LinearInterpolator()
            addUpdateListener {
                shimmerOffset = it.animatedValue as Float
                if (shimmerOffset in -0.5f..1.4f) invalidate()
            }
            start()
        }
    }

    override fun onDetachedFromWindow() {
        animator?.cancel()
        animator = null
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (!DesiPremiumFx.ultraFxEnabled || width <= 0 || height <= 0) return
        canvas.save()
        canvas.clipPath(clipPath)
        val dx = shimmerOffset * width
        shaderMatrix.setTranslate(dx, 0f)
        shimmerShader?.setLocalMatrix(shaderMatrix)
        canvas.drawRect(clipRect, shimmerPaint)
        canvas.drawLine(radiusPx, 2f, width - radiusPx, 2f, bevelPaint)
        canvas.restore()
    }
}

/**
 * Cinema-grade Living Raised "+ AGE" Orb:
 * - Expanding glowing radar rings
 * - Rotating dashed golden orbital halo
 * - 3D spherical radial gradient + glass dome specular highlight + sweeping sheen
 */
class LivingAgeOrbView(ctx: Context) : View(ctx) {

    var subtitleText: String = "AGE +1Y"
        set(value) {
            field = value
            invalidate()
        }

    private var phase = 0f
    private var pressedScale = 1f
    private var running = false

    private val orbPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3.5f
        color = Color.argb(235, 255, 250, 232)
    }
    private val haloDashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3f
        color = Color.argb(185, 242, 190, 92)
        pathEffect = DashPathEffect(floatArrayOf(14f, 10f), 0f)
    }
    private val radarPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.6f
    }
    private val glossPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val plusPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = DesiTheme.TEXT_DARK
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create("sans-serif", Typeface.BOLD)
    }
    private val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = DesiTheme.TEXT_DARK
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create("sans-serif", Typeface.BOLD)
    }
    private val glossRect = RectF()

    private val loop = object : Runnable {
        override fun run() {
            if (!running) return
            phase = (phase + 0.022f) % 6.28318f
            invalidate()
            postDelayed(this, if (DesiPremiumFx.ultraFxEnabled) 24L else 60L)
        }
    }

    init {
        isClickable = true
        isFocusable = true
        setOnTouchListener { _, ev ->
            when (ev.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    pressedScale = 0.90f
                    invalidate()
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    pressedScale = 1f
                    invalidate()
                }
            }
            false
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        running = true
        removeCallbacks(loop)
        post(loop)
    }

    override fun onDetachedFromWindow() {
        running = false
        removeCallbacks(loop)
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val size = minOf(width, height).toFloat().coerceAtLeast(20f)
        val cx = width * 0.5f
        val cy = height * 0.5f
        val coreR = size * 0.37f

        // 1. Expanding radar pulse rings
        if (DesiPremiumFx.ultraFxEnabled) {
            for (ring in 0..1) {
                val p = ((phase / 6.28318f) + ring * 0.5f) % 1f
                val r = coreR + p * (size * 0.14f)
                val alpha = ((1f - p) * 145f).toInt().coerceIn(0, 255)
                radarPaint.color = Color.argb(alpha, 242, 190, 92)
                canvas.drawCircle(cx, cy, r, radarPaint)
            }

            // 2. Rotating dashed orbital halo
            canvas.save()
            canvas.rotate(phase * 28f, cx, cy)
            canvas.drawCircle(cx, cy, coreR + size * 0.055f, haloDashPaint)
            canvas.restore()
        }

        // 3. Breathing + tactile scaled 3D golden orb
        val breath = if (DesiPremiumFx.ultraFxEnabled) (1f + sin(phase * 2f) * 0.025f) else 1f
        val s = breath * pressedScale
        canvas.save()
        canvas.scale(s, s, cx, cy)

        orbPaint.shader = RadialGradient(
            cx - coreR * 0.28f,
            cy - coreR * 0.30f,
            coreR * 1.45f,
            intArrayOf(
                Color.parseColor("#FFF0B8"),
                DesiTheme.GOLD,
                DesiTheme.SAFFRON,
                Color.parseColor("#C47214")
            ),
            floatArrayOf(0f, 0.35f, 0.78f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx, cy, coreR, orbPaint)
        canvas.drawCircle(cx, cy, coreR, rimPaint)

        // Top glass dome specular reflection
        glossRect.set(cx - coreR * 0.62f, cy - coreR * 0.84f, cx + coreR * 0.62f, cy - coreR * 0.10f)
        glossPaint.shader = LinearGradient(
            cx, glossRect.top, cx, glossRect.bottom,
            intArrayOf(Color.argb(145, 255, 255, 255), Color.TRANSPARENT),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawOval(glossRect, glossPaint)

        // Crisp + and AGE text
        plusPaint.textSize = coreR * 0.80f
        subPaint.textSize = coreR * 0.31f
        canvas.drawText("＋", cx, cy + coreR * 0.08f, plusPaint)
        canvas.drawText(subtitleText, cx, cy + coreR * 0.48f, subPaint)

        canvas.restore()
    }
}

/**
 * Real-time 60fps Biomedical ECG Heartbeat Monitor (adapts speed & glow color to Health & Stress).
 */
class LiveEcgHeartbeatView(ctx: Context) : View(ctx) {

    private var scanX = 0f
    private var pulseColor = DesiTheme.STAT_HAPPY
    private var speedPx = 2.2f
    private var running = false

    private val baselinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(45, 167, 190, 182)
        strokeWidth = 1.5f
    }
    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3.2f
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val glowDotPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val wavePath = Path()

    private val loop = object : Runnable {
        override fun run() {
            if (!running) return
            val w = width.toFloat().coerceAtLeast(100f)
            scanX = (scanX + speedPx) % w
            invalidate()
            postDelayed(this, if (DesiPremiumFx.ultraFxEnabled) 24L else 70L)
        }
    }

    fun updateVitals(health: Int, stress: Int) {
        when {
            health < 30 -> {
                pulseColor = DesiTheme.STAT_HEALTH
                speedPx = 3.4f
            }
            stress >= 75 -> {
                pulseColor = DesiTheme.SAFFRON
                speedPx = 3.0f
            }
            else -> {
                pulseColor = DesiTheme.STAT_HAPPY
                speedPx = 2.0f
            }
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        running = true
        removeCallbacks(loop)
        post(loop)
    }

    override fun onDetachedFromWindow() {
        running = false
        removeCallbacks(loop)
        super.onDetachedFromWindow()
    }

    private fun ecgAmplitude(u: Float): Float {
        // Classic P-QRS-T cardiac waveform over normalized cycle [0, 1)
        val t = u % 1f
        return when {
            t in 0.14f..0.22f -> sin(((t - 0.14f) / 0.08f) * Math.PI).toFloat() * 0.22f
            t in 0.30f..0.33f -> -0.20f
            t in 0.33f..0.38f -> sin(((t - 0.33f) / 0.05f) * Math.PI).toFloat() * 1.0f
            t in 0.38f..0.42f -> -0.35f
            t in 0.52f..0.66f -> sin(((t - 0.52f) / 0.14f) * Math.PI).toFloat() * 0.34f
            else -> 0f
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat().coerceAtLeast(10f)
        val h = height.toFloat().coerceAtLeast(10f)
        val midY = h * 0.56f
        val amp = h * 0.42f

        canvas.drawLine(0f, midY, w, midY, baselinePaint)

        linePaint.color = pulseColor
        val trailLen = w * 0.65f
        wavePath.reset()
        val steps = 40
        var headX = scanX
        var headY = midY
        for (i in 0..steps) {
            val frac = i.toFloat() / steps
            val x = scanX - trailLen * (1f - frac)
            if (x < 0f) continue
            val cycle = (x / (w * 0.48f))
            val y = midY - ecgAmplitude(cycle) * amp
            if (wavePath.isEmpty) wavePath.moveTo(x, y) else wavePath.lineTo(x, y)
            if (i == steps) {
                headX = x
                headY = y
            }
        }
        canvas.drawPath(wavePath, linePaint)

        glowDotPaint.color = Color.argb(110, Color.red(pulseColor), Color.green(pulseColor), Color.blue(pulseColor))
        canvas.drawCircle(headX, headY, 8f, glowDotPaint)
        glowDotPaint.color = Color.WHITE
        canvas.drawCircle(headX, headY, 3.5f, glowDotPaint)
    }
}

/**
 * Global Stardust Touch Ripple Overlay — spawns delicate golden ripples + micro-sparks on every tap!
 */
class TouchSparkOverlay(ctx: Context) : View(ctx) {

    private data class Ripple(val x: Float, val y: Float, var progress: Float)
    private data class MicroSpark(var x: Float, var y: Float, var vx: Float, var vy: Float, var life: Float)

    private val ripples = mutableListOf<Ripple>()
    private val sparks = mutableListOf<MicroSpark>()
    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3f
    }
    private val sparkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private var active = false
    private val loc = IntArray(2)

    private val step = object : Runnable {
        override fun run() {
            if (!active) return
            val rIt = ripples.iterator()
            while (rIt.hasNext()) {
                val r = rIt.next()
                r.progress += 0.085f
                if (r.progress >= 1f) rIt.remove()
            }
            val sIt = sparks.iterator()
            while (sIt.hasNext()) {
                val s = sIt.next()
                s.x += s.vx
                s.y += s.vy
                s.vx *= 0.92f
                s.vy *= 0.92f
                s.life -= 0.075f
                if (s.life <= 0f) sIt.remove()
            }
            invalidate()
            if (ripples.isNotEmpty() || sparks.isNotEmpty()) {
                postDelayed(this, 16L)
            } else {
                active = false
            }
        }
    }

    init {
        isClickable = false
        isFocusable = false
    }

    fun spawnAtRaw(rawX: Float, rawY: Float) {
        if (!DesiPremiumFx.ultraFxEnabled || !isAttachedToWindow) return
        getLocationOnScreen(loc)
        val x = rawX - loc[0]
        val y = rawY - loc[1]
        if (ripples.size > 6) ripples.removeAt(0)
        ripples.add(Ripple(x, y, 0f))
        repeat(5) {
            val ang = Random.nextDouble(0.0, Math.PI * 2.0)
            val spd = Random.nextFloat() * 4.2f + 1.8f
            sparks.add(MicroSpark(x, y, (cos(ang) * spd).toFloat(), (sin(ang) * spd).toFloat(), 1f))
        }
        if (!active) {
            active = true
            post(step)
        }
    }

    override fun onDetachedFromWindow() {
        active = false
        removeCallbacks(step)
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        for (r in ripples) {
            val radius = 12f + r.progress * 64f
            val alpha = ((1f - r.progress) * 165f).toInt().coerceIn(0, 255)
            ringPaint.color = Color.argb(alpha, 242, 190, 92)
            canvas.drawCircle(r.x, r.y, radius, ringPaint)
        }
        for (s in sparks) {
            val alpha = (s.life.coerceIn(0f, 1f) * 220f).toInt()
            sparkPaint.color = Color.argb(alpha, 255, 232, 168)
            canvas.drawCircle(s.x, s.y, 3.2f * s.life + 1f, sparkPaint)
        }
    }
}

/**
 * Physics-Driven Spinning Golden ₹ Coin Fountain Overlay for income, salary, deals & jackpots!
 */
class CoinFountainOverlay(ctx: Context) : View(ctx) {

    private data class Coin(
        var x: Float,
        var y: Float,
        var vx: Float,
        var vy: Float,
        var radius: Float,
        var spin: Float,
        var spinSpeed: Float,
        var life: Float
    )

    private val coins = mutableListOf<Coin>()
    private val goldFill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rimStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.4f
        color = Color.parseColor("#FFF4C2")
    }
    private val rupeePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#5C3300")
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create("sans-serif", Typeface.BOLD)
    }
    private val oval = RectF()
    private var active = false

    private val step = object : Runnable {
        override fun run() {
            if (!active) return
            val it = coins.iterator()
            while (it.hasNext()) {
                val c = it.next()
                c.x += c.vx
                c.y += c.vy
                c.vy += 0.62f // Realistic gravity
                c.vx *= 0.99f
                c.spin += c.spinSpeed
                c.life -= 0.018f
                if (c.life <= 0f || c.y > height + 60f) it.remove()
            }
            invalidate()
            if (coins.isNotEmpty()) {
                postDelayed(this, 16L)
            } else {
                active = false
            }
        }
    }

    init {
        isClickable = false
        isFocusable = false
    }

    fun triggerShower(intensity: Int = 14) {
        if (!DesiPremiumFx.ultraFxEnabled) return
        val w = (width.takeIf { it > 0 } ?: resources.displayMetrics.widthPixels).toFloat()
        val h = (height.takeIf { it > 0 } ?: resources.displayMetrics.heightPixels).toFloat()
        val count = intensity.coerceIn(8, 28)
        repeat(count) {
            coins.add(
                Coin(
                    x = w * 0.5f + Random.nextFloat() * 140f - 70f,
                    y = h * 0.78f,
                    vx = Random.nextFloat() * 14f - 7f,
                    vy = -(Random.nextFloat() * 16f + 12f),
                    radius = Random.nextFloat() * 7f + 13f,
                    spin = Random.nextFloat() * 6.28f,
                    spinSpeed = Random.nextFloat() * 0.28f + 0.14f,
                    life = 1f
                )
            )
        }
        if (!active) {
            active = true
            post(step)
        }
    }

    override fun onDetachedFromWindow() {
        active = false
        removeCallbacks(step)
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        for (c in coins) {
            val alpha = (c.life.coerceIn(0f, 1f) * 255f).toInt()
            val flip = (cos(c.spin.toDouble()).toFloat()).let { if (kotlin.math.abs(it) < 0.22f) 0.22f else kotlin.math.abs(it) }
            val rx = c.radius * flip
            val ry = c.radius

            oval.set(c.x - rx, c.y - ry, c.x + rx, c.y + ry)
            goldFill.color = Color.argb(alpha, 245, 192, 72)
            rimStroke.alpha = alpha
            canvas.drawOval(oval, goldFill)
            canvas.drawOval(oval, rimStroke)

            if (flip > 0.45f) {
                rupeePaint.alpha = alpha
                rupeePaint.textSize = ry * 1.15f
                canvas.drawText("₹", c.x, c.y + ry * 0.38f, rupeePaint)
            }
        }
    }
}


/**
 * Cinema-Grade Animated Portrait Avatar with Rotating Prestige Aura Halo,
 * Vitality Pulse Ring & Orbiting Stardust Sparkles for High-Fame / Rich Characters.
 */
class LiveAvatarPortraitView(ctx: Context) : View(ctx) {

    private var emojiText: String = "👨🏽"
    private var auraColor: Int = DesiTheme.GOLD
    private var prestigeTier: Int = 1 // 1=Bronze, 2=Emerald, 3=Gold, 4=Cosmic Diamond
    private var phase = 0f
    private var running = false

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3.6f
    }
    private val orbitPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.4f
        pathEffect = DashPathEffect(floatArrayOf(10f, 8f), 0f)
    }
    private val sparkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.WHITE
    }
    private val emojiPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
    }

    private val loop = object : Runnable {
        override fun run() {
            if (!running) return
            phase = (phase + 0.035f) % 6.28318f
            invalidate()
            postDelayed(this, if (DesiPremiumFx.ultraFxEnabled) 28L else 75L)
        }
    }

    init {
        isClickable = true
        isFocusable = true
    }

    fun updatePortrait(emoji: String, lifeScore: Int, health: Int, stress: Int, fame: Int) {
        emojiText = emoji
        prestigeTier = when {
            lifeScore >= 820 || fame >= 75 -> 4
            lifeScore >= 620 || fame >= 45 -> 3
            lifeScore >= 420 -> 2
            else -> 1
        }
        auraColor = when {
            health < 25 -> DesiTheme.STAT_HEALTH
            stress >= 82 -> DesiTheme.SAFFRON
            prestigeTier == 4 -> Color.parseColor("#7CE0FF")
            prestigeTier == 3 -> DesiTheme.GOLD
            prestigeTier == 2 -> DesiTheme.STAT_HAPPY
            else -> DesiTheme.BORDER_GOLD
        }
        invalidate()
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        running = true
        removeCallbacks(loop)
        post(loop)
    }

    override fun onDetachedFromWindow() {
        running = false
        removeCallbacks(loop)
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val size = minOf(width, height).toFloat().coerceAtLeast(24f)
        val cx = width * 0.5f
        val cy = height * 0.5f
        val coreR = size * 0.39f

        // Rotating prestige outer orbit
        if (DesiPremiumFx.ultraFxEnabled && prestigeTier >= 2) {
            orbitPaint.color = Color.argb(175, Color.red(auraColor), Color.green(auraColor), Color.blue(auraColor))
            canvas.save()
            canvas.rotate(phase * 36f, cx, cy)
            canvas.drawCircle(cx, cy, coreR + size * 0.075f, orbitPaint)
            canvas.restore()
        }

        // Core portrait disc
        val breath = if (DesiPremiumFx.ultraFxEnabled) (1f + sin(phase * 2f) * 0.03f) else 1f
        canvas.save()
        canvas.scale(breath, breath, cx, cy)

        bgPaint.shader = RadialGradient(
            cx - coreR * 0.2f, cy - coreR * 0.2f, coreR * 1.3f,
            intArrayOf(DesiTheme.BG_CARD_ALT, DesiTheme.BG_SURFACE),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx, cy, coreR, bgPaint)

        ringPaint.color = auraColor
        canvas.drawCircle(cx, cy, coreR, ringPaint)

        emojiPaint.textSize = coreR * 1.18f
        canvas.drawText(emojiText, cx, cy + coreR * 0.42f, emojiPaint)
        canvas.restore()

        // Orbiting superstar sparkles for Gold / Cosmic tier
        if (DesiPremiumFx.ultraFxEnabled && prestigeTier >= 3) {
            val sparkCount = if (prestigeTier == 4) 3 else 2
            for (i in 0 until sparkCount) {
                val ang = phase * 1.6f + i * (6.28318f / sparkCount)
                val sx = cx + cos(ang) * (coreR + size * 0.08f)
                val sy = cy + sin(ang) * (coreR + size * 0.08f)
                sparkPaint.color = if (i % 2 == 0) Color.WHITE else DesiTheme.GOLD
                canvas.drawCircle(sx, sy, 3.2f, sparkPaint)
            }
        }
    }
}

/**
 * 60fps Reverse-Clock Vortex Animation Overlay played when using the Desi Time Machine!
 */
class TimeWarpOverlay(ctx: Context) : View(ctx) {

    private var progress = 0f
    private var active = false
    private var targetAgeLabel = ""

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 4.5f
    }
    private val handPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        color = Color.WHITE
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = DesiTheme.GOLD
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create("sans-serif", Typeface.BOLD)
    }

    private val step = object : Runnable {
        override fun run() {
            if (!active) return
            progress += 0.032f
            if (progress >= 1f) {
                active = false
                progress = 0f
                visibility = GONE
            } else {
                invalidate()
                postDelayed(this, 16L)
            }
        }
    }

    init {
        visibility = GONE
        isClickable = false
        isFocusable = false
    }

    fun triggerWarp(rewoundToAge: Int) {
        targetAgeLabel = "⏳ REWOUND TO AGE $rewoundToAge"
        progress = 0f
        active = true
        visibility = VISIBLE
        removeCallbacks(step)
        post(step)
    }

    override fun onDetachedFromWindow() {
        active = false
        removeCallbacks(step)
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (!active) return
        val w = width.toFloat().coerceAtLeast(10f)
        val h = height.toFloat().coerceAtLeast(10f)
        val cx = w * 0.5f
        val cy = h * 0.46f
        val fade = if (progress < 0.75f) 1f else (1f - (progress - 0.75f) / 0.25f)

        bgPaint.color = Color.argb((fade * 175f).toInt(), 8, 16, 28)
        canvas.drawRect(0f, 0f, w, h, bgPaint)

        // Collapsing golden time-vortex rings
        for (i in 0..3) {
            val rp = ((1f - progress) + i * 0.25f) % 1f
            val r = rp * minOf(w, h) * 0.46f
            ringPaint.color = Color.argb((fade * (1f - rp) * 230f).toInt(), 242, 190, 92)
            canvas.drawCircle(cx, cy, r, ringPaint)
        }

        // Rapid counter-clockwise spinning clock hands
        val clockR = minOf(w, h) * 0.16f
        ringPaint.color = Color.argb((fade * 255f).toInt(), 242, 190, 92)
        canvas.drawCircle(cx, cy, clockR, ringPaint)

        val minAngle = Math.toRadians((-progress * 1080.0) - 90.0)
        val hrAngle = Math.toRadians((-progress * 270.0) - 90.0)
        handPaint.alpha = (fade * 255f).toInt()
        handPaint.strokeWidth = 6f
        canvas.drawLine(cx, cy, cx + (cos(minAngle) * clockR * 0.76f).toFloat(), cy + (sin(minAngle) * clockR * 0.76f).toFloat(), handPaint)
        handPaint.strokeWidth = 9f
        canvas.drawLine(cx, cy, cx + (cos(hrAngle) * clockR * 0.48f).toFloat(), cy + (sin(hrAngle) * clockR * 0.48f).toFloat(), handPaint)

        textPaint.alpha = (fade * 255f).toInt()
        textPaint.textSize = (w * 0.055f).coerceIn(32f, 54f)
        canvas.drawText(targetAgeLabel, cx, cy + clockR + 72f, textPaint)
    }
}


/**
 * 60fps Animated Indian Election Night EVM Vote-Counting Race Board.
 */
class LiveElectionRaceView(
    ctx: Context,
    private val playerName: String,
    private val rivalName: String
) : View(ctx) {

    private var roundNum = 0
    private var totalRounds = 8
    private var playerPct = 50f
    private var rivalPct = 50f
    private var animPlayerPct = 50f
    private var animRivalPct = 50f

    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#162E28")
    }
    private val playerBarPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = DesiTheme.GOLD
    }
    private val rivalBarPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#EB5757")
    }
    private val majorityLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(140, 255, 255, 255)
        strokeWidth = 2.5f
        pathEffect = DashPathEffect(floatArrayOf(8f, 6f), 0f)
    }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = DesiTheme.TEXT_PRIMARY
        typeface = Typeface.create("sans-serif", Typeface.BOLD)
    }
    private val pctPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = DesiTheme.GOLD
        textAlign = Paint.Align.RIGHT
        typeface = Typeface.create("sans-serif", Typeface.BOLD)
    }
    private val roundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = DesiTheme.TEXT_SECONDARY
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create("sans-serif", Typeface.BOLD)
    }
    private val rect = RectF()

    fun updateRound(round: Int, total: Int, targetPlayerPct: Int, targetRivalPct: Int) {
        roundNum = round
        totalRounds = total
        val startP = animPlayerPct
        val startR = animRivalPct
        playerPct = targetPlayerPct.toFloat()
        rivalPct = targetRivalPct.toFloat()

        ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 280L
            addUpdateListener { anim ->
                val f = anim.animatedValue as Float
                animPlayerPct = startP + (playerPct - startP) * f
                animRivalPct = startR + (rivalPct - startR) * f
                invalidate()
            }
            start()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat().coerceAtLeast(100f)
        val h = height.toFloat().coerceAtLeast(100f)
        val pad = 16f
        val barW = w - pad * 2f
        val barH = h * 0.19f
        val rad = barH * 0.5f

        labelPaint.textSize = (h * 0.115f).coerceIn(22f, 34f)
        pctPaint.textSize = (h * 0.12f).coerceIn(24f, 36f)
        roundPaint.textSize = (h * 0.095f).coerceIn(19f, 28f)

        // Player row
        val y1Label = h * 0.16f
        canvas.drawText("🇮🇳 ${playerName.take(18)}", pad, y1Label, labelPaint)
        pctPaint.color = DesiTheme.GOLD
        canvas.drawText("${animPlayerPct.toInt()}%", w - pad, y1Label, pctPaint)

        val y1Bar = h * 0.22f
        rect.set(pad, y1Bar, pad + barW, y1Bar + barH)
        canvas.drawRoundRect(rect, rad, rad, trackPaint)
        val pFillW = (barW * (animPlayerPct / 100f)).coerceAtLeast(barH)
        rect.set(pad, y1Bar, pad + pFillW, y1Bar + barH)
        canvas.drawRoundRect(rect, rad, rad, playerBarPaint)

        // Rival row
        val y2Label = h * 0.57f
        canvas.drawText("🔴 ${rivalName.take(18)}", pad, y2Label, labelPaint)
        pctPaint.color = Color.parseColor("#FF8A80")
        canvas.drawText("${animRivalPct.toInt()}%", w - pad, y2Label, pctPaint)

        val y2Bar = h * 0.63f
        rect.set(pad, y2Bar, pad + barW, y2Bar + barH)
        canvas.drawRoundRect(rect, rad, rad, trackPaint)
        val rFillW = (barW * (animRivalPct / 100f)).coerceAtLeast(barH)
        rect.set(pad, y2Bar, pad + rFillW, y2Bar + barH)
        canvas.drawRoundRect(rect, rad, rad, rivalBarPaint)

        // 50% Majority marker dashed line
        val midX = pad + barW * 0.5f
        canvas.drawLine(midX, y1Bar - 6f, midX, y2Bar + barH + 6f, majorityLinePaint)

        // Footer counting status
        val roundLabel = if (roundNum == 0) "EVM SEAL BREAKING..."
        else if (roundNum >= totalRounds) "FINAL EVM COUNT DECLARED (50% MAJORITY MARK)"
        else "EVM COUNTING ROUND $roundNum OF $totalRounds"
        canvas.drawText(roundLabel, w * 0.5f, h * 0.96f, roundPaint)
    }
}


/**
 * 60fps Luxury Goa Floating Casino Roulette Wheel with 12 Red/Black/Gold Pockets,
 * Brass Bevel Rim & Counter-Orbiting Ivory Ball Physics.
 */
class LiveRouletteWheelView(ctx: Context) : View(ctx) {

    private var wheelAngle = 0f
    private var ballAngle = 0f
    private var ballRadiusFrac = 0.42f
    private var spinning = false

    private val brassRimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 10f
        color = DesiTheme.GOLD
    }
    private val pocketPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.5f
        color = Color.parseColor("#FFE4A3")
    }
    private val hubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val ballPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.WHITE
    }
    private val ballGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.argb(120, 255, 240, 185)
    }
    private val numPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create("sans-serif", Typeface.BOLD)
    }
    private val wheelRect = RectF()
    private var spinAnimator: ValueAnimator? = null

    fun spinToPocket(targetPocket: Int, onLanded: () -> Unit) {
        spinAnimator?.cancel()
        spinning = true
        val safePocket = targetPocket.coerceIn(0, 11)
        val pocketCenterDeg = safePocket * 30f + 15f
        val startWheel = wheelAngle % 360f
        val endWheel = startWheel + 720f + Random.nextInt(40, 180)
        // Compute final ball angle so the ball lands squarely inside targetPocket after wheel stops
        val finalBallWorld = (endWheel + pocketCenterDeg) % 360f
        val startBall = finalBallWorld + 1440f

        spinAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 2600L
            interpolator = android.view.animation.DecelerateInterpolator(2.6f)
            addUpdateListener { anim ->
                val f = anim.animatedValue as Float
                wheelAngle = startWheel + (endWheel - startWheel) * f
                ballAngle = startBall + (finalBallWorld - startBall) * f
                ballRadiusFrac = 0.43f - (0.11f * f)
                invalidate()
                if (f >= 1f && spinning) {
                    spinning = false
                    onLanded()
                }
            }
            start()
        }
    }

    override fun onDetachedFromWindow() {
        spinAnimator?.cancel()
        spinning = false
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val size = minOf(width, height).toFloat().coerceAtLeast(60f)
        val cx = width * 0.5f
        val cy = height * 0.5f
        val outerR = size * 0.44f
        val innerR = size * 0.17f
        wheelRect.set(cx - outerR, cy - outerR, cx + outerR, cy + outerR)
        numPaint.textSize = (size * 0.062f).coerceIn(18f, 28f)

        canvas.save()
        canvas.rotate(wheelAngle, cx, cy)
        for (i in 0 until 12) {
            pocketPaint.color = when {
                i == 0 -> Color.parseColor("#D99B26")
                i % 2 == 1 -> Color.parseColor("#B71C1C")
                else -> Color.parseColor("#111B19")
            }
            val startDeg = i * 30f
            canvas.drawArc(wheelRect, startDeg, 30f, true, pocketPaint)
            canvas.drawArc(wheelRect, startDeg, 30f, true, dividerPaint)

            val midRad = Math.toRadians((startDeg + 15f).toDouble())
            val tx = cx + (cos(midRad) * (outerR * 0.77f)).toFloat()
            val ty = cy + (sin(midRad) * (outerR * 0.77f)).toFloat() + numPaint.textSize * 0.35f
            canvas.drawText(i.toString(), tx, ty, numPaint)
        }
        canvas.restore()

        // Outer luxury brass bevel rim
        canvas.drawCircle(cx, cy, outerR, brassRimPaint)

        // Center golden spinner turret
        hubPaint.shader = RadialGradient(
            cx - innerR * 0.25f, cy - innerR * 0.25f, innerR * 1.4f,
            intArrayOf(Color.parseColor("#FFF0B8"), DesiTheme.GOLD, Color.parseColor("#9C6310")),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx, cy, innerR, hubPaint)
        canvas.drawCircle(cx, cy, innerR, dividerPaint)

        // Orbiting ivory roulette ball
        val bRad = Math.toRadians(ballAngle.toDouble())
        val bx = cx + (cos(bRad) * (size * ballRadiusFrac)).toFloat()
        val by = cy + (sin(bRad) * (size * ballRadiusFrac)).toFloat()
        canvas.drawCircle(bx, by, 13f, ballGlowPaint)
        canvas.drawCircle(bx, by, 7.5f, ballPaint)
    }
}

/**
 * 60fps Rotating Vedic Kundali & Sacred Chakra Birth-Chart Wheel.
 */
class LiveKundaliWheelView(ctx: Context) : View(ctx) {

    private var rashiShort = "SIMHA"
    private var nakshatraShort = "ROHINI"
    private var karmaVal = 60
    private var angle = 0f
    private var running = false

    private val outerRingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3.5f
        color = DesiTheme.GOLD
    }
    private val spokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f
        color = Color.argb(135, 242, 190, 92)
    }
    private val auraFill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val starPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FFF2C2")
        style = Paint.Style.FILL
    }
    private val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = DesiTheme.GOLD
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create("sans-serif", Typeface.BOLD)
    }
    private val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = DesiTheme.TEXT_PRIMARY
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create("sans-serif", Typeface.BOLD)
    }
    private val diamondPath = Path()

    private val loop = object : Runnable {
        override fun run() {
            if (!running) return
            angle = (angle + 0.55f) % 360f
            invalidate()
            postDelayed(this, if (DesiPremiumFx.ultraFxEnabled) 28L else 70L)
        }
    }

    fun setChart(rashi: String, nakshatra: String, karma: Int) {
        rashiShort = rashi.substringAfter(" ").substringBefore(" ").uppercase()
        nakshatraShort = nakshatra.uppercase()
        karmaVal = karma.coerceIn(0, 100)
        invalidate()
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        running = true
        removeCallbacks(loop)
        post(loop)
    }

    override fun onDetachedFromWindow() {
        running = false
        removeCallbacks(loop)
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val size = minOf(width, height).toFloat().coerceAtLeast(60f)
        val cx = width * 0.5f
        val cy = height * 0.5f
        val outerR = size * 0.44f
        val innerR = size * 0.25f

        auraFill.shader = RadialGradient(
            cx, cy, outerR * 1.1f,
            intArrayOf(Color.argb(75, 242, 190, 92), Color.argb(28, 46, 204, 113), Color.TRANSPARENT),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx, cy, outerR * 1.05f, auraFill)

        // Rotating 12-house Vedic zodiac ring & planetary stars
        canvas.save()
        canvas.rotate(angle, cx, cy)
        canvas.drawCircle(cx, cy, outerR, outerRingPaint)
        for (i in 0 until 12) {
            val rad = Math.toRadians((i * 30.0))
            val x1 = cx + (cos(rad) * innerR).toFloat()
            val y1 = cy + (sin(rad) * innerR).toFloat()
            val x2 = cx + (cos(rad) * outerR).toFloat()
            val y2 = cy + (sin(rad) * outerR).toFloat()
            canvas.drawLine(x1, y1, x2, y2, spokePaint)

            if (i % 2 == 0) {
                val sx = cx + (cos(rad + 0.26) * (outerR * 0.80f)).toFloat()
                val sy = cy + (sin(rad + 0.26) * (outerR * 0.80f)).toFloat()
                canvas.drawCircle(sx, sy, 4.2f, starPaint)
            }
        }
        canvas.restore()

        // Counter-rotating inner North-Indian Kundali diamond chakra
        canvas.save()
        canvas.rotate(-angle * 0.6f, cx, cy)
        diamondPath.reset()
        diamondPath.moveTo(cx, cy - innerR * 1.15f)
        diamondPath.lineTo(cx + innerR * 1.15f, cy)
        diamondPath.lineTo(cx, cy + innerR * 1.15f)
        diamondPath.lineTo(cx - innerR * 1.15f, cy)
        diamondPath.close()
        canvas.drawPath(diamondPath, outerRingPaint)
        canvas.restore()

        // Center Rashi & Karma badge
        titlePaint.textSize = (size * 0.088f).coerceIn(22f, 34f)
        subPaint.textSize = (size * 0.058f).coerceIn(16f, 24f)
        canvas.drawText(rashiShort, cx, cy + 2f, titlePaint)
        canvas.drawText("★ $nakshatraShort", cx, cy + subPaint.textSize * 1.35f, subPaint)
        canvas.drawText("KARMA $karmaVal%", cx, cy - titlePaint.textSize * 0.95f, subPaint)
    }
}


/**
 * 60fps Interactive Glowing City Syndicate Territory Grid with animated radar sweep,
 * glowing supply routes & pulsing emerald/crimson control nodes.
 */
class LiveTerritoryMapView(ctx: Context) : View(ctx) {

    private var zoneLabels: List<String> = listOf("Port", "Bazaar", "Toll", "Film", "Cyber", "Harbour")
    private var zoneControlled: List<Boolean> = listOf(false, false, false, false, false, false)
    private var heatPct: Int = 0
    private var sweepAngle: Float = 0f
    private var pulseTick: Float = 0f
    private var running = false

    // Relative (x, y) coordinates for 6 coastal metro zones
    private val nodeCoords = listOf(
        0.20f to 0.24f,
        0.52f to 0.18f,
        0.82f to 0.28f,
        0.24f to 0.68f,
        0.54f to 0.78f,
        0.80f to 0.66f
    )
    private val edges = listOf(
        0 to 1, 1 to 2, 0 to 3, 1 to 4, 2 to 5, 3 to 4, 4 to 5, 1 to 3, 1 to 5
    )

    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(42, 46, 204, 113)
        strokeWidth = 1.5f
    }
    private val edgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        strokeWidth = 3.2f
        style = Paint.Style.STROKE
    }
    private val radarPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val nodeFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val nodeHalo = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3f
    }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = DesiTheme.TEXT_PRIMARY
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create("sans-serif", Typeface.BOLD)
    }
    private val radarRect = RectF()

    private val loop = object : Runnable {
        override fun run() {
            if (!running) return
            sweepAngle = (sweepAngle + 2.4f) % 360f
            pulseTick = (pulseTick + 0.08f) % 6.28318f
            invalidate()
            postDelayed(this, if (DesiPremiumFx.ultraFxEnabled) 24L else 70L)
        }
    }

    fun setMapState(labels: List<String>, controlled: List<Boolean>, heatPercent: Int) {
        if (labels.size == 6) zoneLabels = labels
        if (controlled.size == 6) zoneControlled = controlled
        heatPct = heatPercent.coerceIn(0, 100)
        invalidate()
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        running = true
        removeCallbacks(loop)
        post(loop)
    }

    override fun onDetachedFromWindow() {
        running = false
        removeCallbacks(loop)
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat().coerceAtLeast(80f)
        val h = height.toFloat().coerceAtLeast(80f)
        val cx = w * 0.5f
        val cy = h * 0.5f
        val radarR = minOf(w, h) * 0.45f

        // Background map panel
        canvas.drawRoundRect(RectF(0f, 0f, w, h), 24f, 24f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0A1A16")
        })

        // Tactical grid lines
        for (i in 1..4) {
            val gx = w * (i / 5f)
            val gy = h * (i / 5f)
            canvas.drawLine(gx, 0f, gx, h, gridPaint)
            canvas.drawLine(0f, gy, w, gy, gridPaint)
        }

        // Rotating tactical radar sweep cone
        radarRect.set(cx - radarR, cy - radarR, cx + radarR, cy + radarR)
        val radarCol = if (heatPct >= 65) Color.argb(65, 235, 87, 87) else Color.argb(55, 242, 190, 92)
        radarPaint.color = radarCol
        canvas.drawArc(radarRect, sweepAngle, 42f, true, radarPaint)

        // Supply route edges
        for ((a, b) in edges) {
            val ax = nodeCoords[a].first * w
            val ay = nodeCoords[a].second * h
            val bx = nodeCoords[b].first * w
            val by = nodeCoords[b].second * h
            val bothHeld = zoneControlled[a] && zoneControlled[b]
            edgePaint.color = if (bothHeld) DesiTheme.GOLD else Color.argb(85, 110, 145, 135)
            canvas.drawLine(ax, ay, bx, by, edgePaint)
        }

        // Territory nodes
        labelPaint.textSize = (w * 0.033f).coerceIn(20f, 30f)
        val pulse = (sin(pulseTick.toDouble()).toFloat() + 1f) * 0.5f

        for (i in 0 until 6) {
            val nx = nodeCoords[i].first * w
            val ny = nodeCoords[i].second * h
            val held = zoneControlled[i]

            if (held) {
                nodeHalo.color = Color.argb((95 + pulse * 145).toInt(), 242, 190, 92)
                canvas.drawCircle(nx, ny, 22f + pulse * 8f, nodeHalo)
                nodeFill.color = DesiTheme.GOLD
            } else {
                nodeHalo.color = Color.argb(115, 235, 87, 87)
                canvas.drawCircle(nx, ny, 18f, nodeHalo)
                nodeFill.color = Color.parseColor("#3B2024")
            }
            canvas.drawCircle(nx, ny, 14f, nodeFill)
            canvas.drawText(zoneLabels[i], nx, ny + 40f, labelPaint)
        }
    }
}

/**
 * 60fps 8-Slice Golden Desi Destiny & Fortune Wheel with Top Pointer & Deceleration Physics.
 */
class LiveDestinyWheelView(
    ctx: Context,
    private val labels: List<String>,
    private val colors: List<Int>
) : View(ctx) {

    private var wheelAngle = 0f
    private var spinning = false
    private var spinAnim: ValueAnimator? = null

    private val slicePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3f
        color = Color.parseColor("#FFE4A3")
    }
    private val outerRimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 10f
        color = DesiTheme.GOLD
    }
    private val hubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val pointerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.WHITE
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create("sans-serif", Typeface.BOLD)
    }
    private val oval = RectF()
    private val pointerPath = Path()

    fun spinToSlice(targetIndex: Int, onFinished: () -> Unit) {
        if (spinning || labels.isEmpty()) return
        spinAnim?.cancel()
        spinning = true

        val sliceSweep = 360f / labels.size
        // Top pointer sits at 270 degrees (12 o'clock). We want targetIndex's midpoint to land at 270 degrees.
        val sliceMid = targetIndex * sliceSweep + sliceSweep * 0.5f
        val desiredFinalMod = ((270f - sliceMid) % 360f + 360f) % 360f
        val startAngle = wheelAngle % 360f
        val extraTurns = 1800f // 5 crisp spins
        val targetAngle = startAngle + extraTurns + (((desiredFinalMod - startAngle) % 360f + 360f) % 360f)

        spinAnim = ValueAnimator.ofFloat(startAngle, targetAngle).apply {
            duration = 2700L
            interpolator = android.view.animation.DecelerateInterpolator(2.8f)
            addUpdateListener { anim ->
                wheelAngle = anim.animatedValue as Float
                invalidate()
                if (anim.animatedFraction >= 1f && spinning) {
                    spinning = false
                    onFinished()
                }
            }
            start()
        }
    }

    override fun onDetachedFromWindow() {
        spinAnim?.cancel()
        spinning = false
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val size = minOf(width, height).toFloat().coerceAtLeast(80f)
        val cx = width * 0.5f
        val cy = height * 0.52f
        val r = size * 0.43f
        oval.set(cx - r, cy - r, cx + r, cy + r)
        val sweep = 360f / labels.size.coerceAtLeast(1)
        textPaint.textSize = (size * 0.046f).coerceIn(16f, 24f)

        canvas.save()
        canvas.rotate(wheelAngle, cx, cy)
        for (i in labels.indices) {
            slicePaint.color = colors.getOrElse(i) { DesiTheme.GOLD }
            val startDeg = i * sweep
            canvas.drawArc(oval, startDeg, sweep, true, slicePaint)
            canvas.drawArc(oval, startDeg, sweep, true, borderPaint)

            // Draw slice text radially
            canvas.save()
            canvas.rotate(startDeg + sweep * 0.5f, cx, cy)
            canvas.drawText(labels[i], cx + r * 0.62f, cy + textPaint.textSize * 0.35f, textPaint)
            canvas.restore()
        }
        canvas.restore()

        canvas.drawCircle(cx, cy, r, outerRimPaint)

        // Golden center hub
        val hubR = r * 0.22f
        hubPaint.shader = RadialGradient(
            cx - hubR * 0.2f, cy - hubR * 0.2f, hubR * 1.4f,
            intArrayOf(Color.parseColor("#FFF0B8"), DesiTheme.GOLD, DesiTheme.SAFFRON),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx, cy, hubR, hubPaint)
        canvas.drawCircle(cx, cy, hubR, borderPaint)

        // Top 12-o'clock white-gold pointer arrow
        pointerPath.reset()
        val topY = cy - r - 10f
        pointerPath.moveTo(cx, topY + 26f)
        pointerPath.lineTo(cx - 14f, topY - 2f)
        pointerPath.lineTo(cx + 14f, topY - 2f)
        pointerPath.close()
        canvas.drawPath(pointerPath, pointerPaint)
    }
}


/**
 * 60fps Sriharikota ISRO Rocket Launch & Orbital Telemetry Visualizer
 * with thrust exhaust particles, scrolling starfield & live altitude km readout.
 */
class LiveRocketLaunchView(
    ctx: Context,
    private val vehicleName: String,
    private val targetKm: Int
) : View(ctx) {

    private data class Flame(var x: Float, var y: Float, var vx: Float, var vy: Float, var size: Float, var life: Float)
    private data class Star(var xFrac: Float, var yFrac: Float, val r: Float)

    private val stars = List(34) { Star(Random.nextFloat(), Random.nextFloat(), Random.nextFloat() * 2.5f + 1f) }
    private val flames = mutableListOf<Flame>()
    private var progress = 0f
    private var missionOk = true
    private var running = false
    private var callback: (() -> Unit)? = null

    private val skyPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val starPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(200, 235, 248, 255) }
    private val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F5F8F6") }
    private val saffronStripe = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = DesiTheme.SAFFRON }
    private val greenStripe = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = DesiTheme.STAT_HAPPY }
    private val flamePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val hudPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = DesiTheme.GOLD
        typeface = Typeface.create("sans-serif", Typeface.BOLD)
    }
    private val nosePath = Path()
    private val finPath = Path()

    private val loop = object : Runnable {
        override fun run() {
            if (!running) return
            progress += 0.011f
            val w = width.toFloat().coerceAtLeast(100f)
            val h = height.toFloat().coerceAtLeast(100f)
            val rx = w * 0.5f + if (progress < 0.25f) (Random.nextFloat() * 5f - 2.5f) else 0f
            val ry = h * (0.78f - progress * 0.50f)

            // Scroll stars downward faster as altitude climbs
            for (s in stars) {
                s.yFrac += 0.004f + progress * 0.025f
                if (s.yFrac > 1f) {
                    s.yFrac = 0f
                    s.xFrac = Random.nextFloat()
                }
            }

            // Spawn rocket exhaust flames
            repeat(3) {
                flames.add(
                    Flame(
                        x = rx + Random.nextFloat() * 14f - 7f,
                        y = ry + 34f,
                        vx = Random.nextFloat() * 3f - 1.5f,
                        vy = Random.nextFloat() * 7f + 5f,
                        size = Random.nextFloat() * 9f + 5f,
                        life = 1f
                    )
                )
            }
            val it = flames.iterator()
            while (it.hasNext()) {
                val f = it.next()
                f.x += f.vx
                f.y += f.vy
                f.life -= 0.075f
                if (f.life <= 0f) it.remove()
            }

            invalidate()
            val stopAt = if (missionOk) 1.0f else 0.68f
            if (progress >= stopAt) {
                running = false
                callback?.invoke()
            } else {
                postDelayed(this, 16L)
            }
        }
    }

    fun startLaunch(willSucceed: Boolean, onDone: () -> Unit) {
        missionOk = willSucceed
        callback = onDone
        progress = 0f
        flames.clear()
        running = true
        removeCallbacks(loop)
        post(loop)
    }

    override fun onDetachedFromWindow() {
        running = false
        removeCallbacks(loop)
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat().coerceAtLeast(80f)
        val h = height.toFloat().coerceAtLeast(80f)

        skyPaint.shader = LinearGradient(
            0f, 0f, 0f, h,
            intArrayOf(Color.parseColor("#040914"), Color.parseColor("#0B1F2A"), Color.parseColor("#132D2B")),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(RectF(0f, 0f, w, h), 22f, 22f, skyPaint)

        // Starfield
        for (s in stars) {
            canvas.drawCircle(s.xFrac * w, s.yFrac * h, s.r, starPaint)
        }

        // Exhaust plume
        for (f in flames) {
            val alpha = (f.life.coerceIn(0f, 1f) * 240f).toInt()
            flamePaint.color = if (f.life > 0.55f) Color.argb(alpha, 255, 240, 160) else Color.argb(alpha, 243, 120, 42)
            canvas.drawCircle(f.x, f.y, f.size * f.life + 2f, flamePaint)
        }

        // Stylized Indian Launch Vehicle (PSLV / LVM3)
        val cx = w * 0.5f + if (running && progress < 0.28f) (Random.nextFloat() * 4f - 2f) else 0f
        val cy = h * (0.78f - progress * 0.50f)

        // Side boosters
        canvas.drawRoundRect(RectF(cx - 24f, cy - 8f, cx - 14f, cy + 32f), 5f, 5f, bodyPaint)
        canvas.drawRoundRect(RectF(cx + 14f, cy - 8f, cx + 24f, cy + 32f), 5f, 5f, bodyPaint)
        // Core fuselage
        canvas.drawRoundRect(RectF(cx - 12f, cy - 30f, cx + 12f, cy + 34f), 6f, 6f, bodyPaint)
        // Tricolour bands
        canvas.drawRect(cx - 12f, cy - 12f, cx + 12f, cy - 6f, saffronStripe)
        canvas.drawRect(cx - 12f, cy, cx + 12f, cy + 6f, greenStripe)
        // Nose cone
        nosePath.reset()
        nosePath.moveTo(cx, cy - 54f)
        nosePath.lineTo(cx - 12f, cy - 28f)
        nosePath.lineTo(cx + 12f, cy - 28f)
        nosePath.close()
        canvas.drawPath(nosePath, bodyPaint)
        // Fins
        finPath.reset()
        finPath.moveTo(cx - 24f, cy + 20f)
        finPath.lineTo(cx - 32f, cy + 36f)
        finPath.lineTo(cx - 24f, cy + 34f)
        finPath.close()
        canvas.drawPath(finPath, saffronStripe)
        finPath.reset()
        finPath.moveTo(cx + 24f, cy + 20f)
        finPath.lineTo(cx + 32f, cy + 36f)
        finPath.lineTo(cx + 24f, cy + 34f)
        finPath.close()
        canvas.drawPath(finPath, saffronStripe)

        // Telemetry HUD
        hudPaint.textSize = (w * 0.036f).coerceIn(22f, 32f)
        val altNow = (targetKm * (progress * progress)).toInt()
        val mach = String.format("%.1f", progress * 22.5f)
        canvas.drawText("VEHICLE: $vehicleName", 22f, 38f, hudPaint)
        canvas.drawText("ALT: ${altNow} km  •  MACH $mach", 22f, 70f, hudPaint)
    }
}

/**
 * 60fps Interactive Bharat Esports Reflex Target-Lock Arena (Touch-driven tactical mini-game).
 */
class LiveEsportsTargetView(ctx: Context) : View(ctx) {

    private var active = false
    private var totalTargets = 8
    private var spawned = 0
    private var hits = 0
    private var targetX = 0.5f
    private var targetY = 0.5f
    private var targetLife = 0f // 1f -> 0f
    private var hitFlash = 0f
    private var hitX = 0f
    private var hitY = 0f

    private var onHitCb: ((Int, Int) -> Unit)? = null
    private var onCompleteCb: ((Int, Int) -> Unit)? = null

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0A1715") }
    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(45, 63, 163, 245)
        strokeWidth = 1.5f
    }
    private val outerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 5f
        color = DesiTheme.GOLD
    }
    private val innerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = DesiTheme.SAFFRON
    }
    private val centerDot = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.WHITE
    }
    private val burstPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 4f
    }
    private val hudPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = DesiTheme.TEXT_PRIMARY
        typeface = Typeface.create("sans-serif", Typeface.BOLD)
    }

    private val loop = object : Runnable {
        override fun run() {
            if (!active) return
            targetLife -= 0.016f
            if (hitFlash > 0f) hitFlash = (hitFlash - 0.08f).coerceAtLeast(0f)

            if (targetLife <= 0f) {
                if (spawned >= totalTargets) {
                    active = false
                    invalidate()
                    onCompleteCb?.invoke(hits, totalTargets)
                    return
                } else {
                    spawnNextTarget()
                }
            }
            invalidate()
            postDelayed(this, 16L)
        }
    }

    private fun spawnNextTarget() {
        spawned++
        targetX = Random.nextFloat() * 0.68f + 0.16f
        targetY = Random.nextFloat() * 0.56f + 0.24f
        targetLife = 1f
    }

    fun startMatch(
        totalTargets: Int,
        onHitFeedback: (Int, Int) -> Unit,
        onComplete: (Int, Int) -> Unit
    ) {
        this.totalTargets = totalTargets
        this.onHitCb = onHitFeedback
        this.onCompleteCb = onComplete
        spawned = 0
        hits = 0
        hitFlash = 0f
        active = true
        spawnNextTarget()
        removeCallbacks(loop)
        post(loop)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!active || event.actionMasked != MotionEvent.ACTION_DOWN) return super.onTouchEvent(event)
        val tx = targetX * width
        val ty = targetY * height
        val dx = event.x - tx
        val dy = event.y - ty
        val hitRadius = (minOf(width, height) * 0.17f).coerceAtLeast(62f)
        if (dx * dx + dy * dy <= hitRadius * hitRadius) {
            hits++
            hitX = tx
            hitY = ty
            hitFlash = 1f
            onHitCb?.invoke(hits, totalTargets)
            if (spawned >= totalTargets) {
                active = false
                removeCallbacks(loop)
                invalidate()
                onCompleteCb?.invoke(hits, totalTargets)
            } else {
                spawnNextTarget()
            }
            invalidate()
            return true
        }
        return true
    }

    override fun onDetachedFromWindow() {
        active = false
        removeCallbacks(loop)
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat().coerceAtLeast(80f)
        val h = height.toFloat().coerceAtLeast(80f)

        canvas.drawRoundRect(RectF(0f, 0f, w, h), 22f, 22f, bgPaint)
        for (i in 1..4) {
            canvas.drawLine(w * (i / 5f), 0f, w * (i / 5f), h, gridPaint)
            canvas.drawLine(0f, h * (i / 5f), w, h * (i / 5f), gridPaint)
        }

        if (active && targetLife > 0f) {
            val tx = targetX * w
            val ty = targetY * h
            val baseR = minOf(w, h) * 0.12f
            val ringR = baseR * (0.55f + targetLife * 0.85f)
            canvas.drawCircle(tx, ty, ringR, outerPaint)
            canvas.drawCircle(tx, ty, baseR * 0.62f, innerPaint)
            canvas.drawCircle(tx, ty, baseR * 0.22f, centerDot)
        }

        if (hitFlash > 0f) {
            burstPaint.color = Color.argb((hitFlash * 230).toInt(), 46, 204, 113)
            canvas.drawCircle(hitX, hitY, (1.2f - hitFlash) * 90f + 22f, burstPaint)
        }

        hudPaint.textSize = (w * 0.036f).coerceIn(22f, 32f)
        canvas.drawText("TARGET $spawned/$totalTargets  •  HITS: $hits", 20f, 38f, hudPaint)
    }
}

/**
 * 60fps Animated CIBIL Credit Score Speedometer Gauge (300 to 900) with Colour Arcs & Sweeping Needle.
 */
class LiveCibilGaugeView(ctx: Context) : View(ctx) {

    private var animatedScore = 300f
    private var targetScore = 720
    private var anim: ValueAnimator? = null

    private val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val needlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        strokeWidth = 6f
        strokeCap = Paint.Cap.ROUND
    }
    private val hubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = DesiTheme.GOLD }
    private val scorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = DesiTheme.TEXT_PRIMARY
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create("sans-serif", Typeface.BOLD)
    }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = DesiTheme.GOLD
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create("sans-serif", Typeface.BOLD)
    }
    private val arcRect = RectF()

    fun setScore(score: Int) {
        targetScore = score.coerceIn(300, 900)
        anim?.cancel()
        anim = ValueAnimator.ofFloat(300f, targetScore.toFloat()).apply {
            duration = 950L
            interpolator = android.view.animation.DecelerateInterpolator(2.2f)
            addUpdateListener {
                animatedScore = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    override fun onDetachedFromWindow() {
        anim?.cancel()
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat().coerceAtLeast(80f)
        val h = height.toFloat().coerceAtLeast(80f)
        val r = minOf(w * 0.42f, h * 0.72f)
        val cx = w * 0.5f
        val cy = h * 0.76f
        arcPaint.strokeWidth = r * 0.16f
        arcRect.set(cx - r, cy - r, cx + r, cy + r)

        // 4 Indian CIBIL Credit Zones across 180° semi-circle (180° to 360°)
        arcPaint.color = Color.parseColor("#EB5757") // 300-550 Poor
        canvas.drawArc(arcRect, 180f, 65f, false, arcPaint)
        arcPaint.color = Color.parseColor("#F39C38") // 550-680 Fair
        canvas.drawArc(arcRect, 248f, 44f, false, arcPaint)
        arcPaint.color = Color.parseColor("#2ECC71") // 680-780 Good
        canvas.drawArc(arcRect, 295f, 38f, false, arcPaint)
        arcPaint.color = DesiTheme.GOLD              // 780-900 Elite
        canvas.drawArc(arcRect, 336f, 24f, false, arcPaint)

        // Sweeping needle
        val norm = ((animatedScore - 300f) / 600f).coerceIn(0f, 1f)
        val angleRad = Math.toRadians((180.0 + norm * 180.0))
        val nx = cx + (cos(angleRad) * (r * 0.78f)).toFloat()
        val ny = cy + (sin(angleRad) * (r * 0.78f)).toFloat()
        canvas.drawLine(cx, cy, nx, ny, needlePaint)
        canvas.drawCircle(cx, cy, 11f, hubPaint)

        scorePaint.textSize = (r * 0.36f).coerceIn(32f, 56f)
        labelPaint.textSize = (r * 0.14f).coerceIn(18f, 26f)
        canvas.drawText(animatedScore.toInt().toString(), cx, cy - r * 0.24f, scorePaint)
        val tier = when {
            animatedScore >= 780f -> "ELITE PRIME"
            animatedScore >= 700f -> "GOOD STANDING"
            animatedScore >= 600f -> "FAIR CREDIT"
            else -> "REBUILDING"
        }
        canvas.drawText(tier, cx, cy + r * 0.24f, labelPaint)
    }
}


/**
 * 60fps Top-Down 3-Lane Indian Coastal Highway Driving & Traffic Dodge Simulator.
 */
class LiveRoadDriveView(
    ctx: Context,
    private val targetDodges: Int = 12,
    private val baseSpeed: Float = 11f
) : View(ctx) {

    private data class Obstacle(var lane: Int, var y: Float, val isAuto: Boolean)

    private var playerLane = 1 // 0, 1, 2
    private var playerVisualX = -1f
    private var dashOffset = 0f
    private var dodgedCount = 0
    private var spawnCounter = 0
    private var active = false
    private val obstacles = mutableListOf<Obstacle>()
    private var onEndCb: ((Boolean, Int) -> Unit)? = null

    private val shoulderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0C261D") }
    private val asphaltPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#1A2224") }
    private val laneLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(180, 242, 190, 92)
        strokeWidth = 5f
    }
    private val playerCarPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = DesiTheme.GOLD }
    private val windshieldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0B2A36") }
    private val autoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#2ECC71") }
    private val autoRoofPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F5C438") }
    private val truckPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#EB5757") }
    private val hudPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        typeface = Typeface.create("sans-serif", Typeface.BOLD)
    }
    private val rect = RectF()

    private val loop = object : Runnable {
        override fun run() {
            if (!active) return
            val w = width.toFloat().coerceAtLeast(120f)
            val h = height.toFloat().coerceAtLeast(120f)
            val roadLeft = w * 0.14f
            val roadW = w * 0.72f
            val laneW = roadW / 3f

            val targetX = roadLeft + laneW * playerLane + laneW * 0.5f
            if (playerVisualX < 0f) playerVisualX = targetX
            playerVisualX += (targetX - playerVisualX) * 0.34f

            val speed = baseSpeed + (dodgedCount * 0.25f)
            dashOffset = (dashOffset + speed) % 64f

            spawnCounter++
            val spawnInterval = (32 - dodgedCount / 3).coerceIn(18, 32)
            if (spawnCounter >= spawnInterval) {
                spawnCounter = 0
                val lane = Random.nextInt(3)
                obstacles.add(Obstacle(lane, -56f, Random.nextBoolean()))
            }

            val playerY = h * 0.80f
            val it = obstacles.iterator()
            while (it.hasNext()) {
                val ob = it.next()
                ob.y += speed
                val obX = roadLeft + laneW * ob.lane + laneW * 0.5f
                if (kotlin.math.abs(ob.y - playerY) < 46f && kotlin.math.abs(obX - playerVisualX) < laneW * 0.38f) {
                    active = false
                    invalidate()
                    onEndCb?.invoke(false, dodgedCount)
                    return
                }
                if (ob.y > h + 56f) {
                    it.remove()
                    dodgedCount++
                    if (dodgedCount >= targetDodges) {
                        active = false
                        invalidate()
                        onEndCb?.invoke(true, dodgedCount)
                        return
                    }
                }
            }

            invalidate()
            postDelayed(this, 16L)
        }
    }

    fun moveLeft() {
        if (!active) return
        playerLane = (playerLane - 1).coerceAtLeast(0)
    }

    fun moveRight() {
        if (!active) return
        playerLane = (playerLane + 1).coerceAtMost(2)
    }

    fun startDrive(onFinished: (Boolean, Int) -> Unit) {
        onEndCb = onFinished
        playerLane = 1
        playerVisualX = -1f
        dodgedCount = 0
        spawnCounter = 18
        obstacles.clear()
        active = true
        removeCallbacks(loop)
        post(loop)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!active || event.actionMasked != MotionEvent.ACTION_DOWN) return super.onTouchEvent(event)
        val laneIdx = ((event.x / width.coerceAtLeast(1)) * 3f).toInt().coerceIn(0, 2)
        playerLane = laneIdx
        return true
    }

    override fun onDetachedFromWindow() {
        active = false
        removeCallbacks(loop)
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat().coerceAtLeast(100f)
        val h = height.toFloat().coerceAtLeast(100f)
        val roadLeft = w * 0.14f
        val roadW = w * 0.72f
        val laneW = roadW / 3f

        // Coastal palms shoulder + highway asphalt
        canvas.drawRoundRect(RectF(0f, 0f, w, h), 22f, 22f, shoulderPaint)
        canvas.drawRect(roadLeft, 0f, roadLeft + roadW, h, asphaltPaint)

        // Scrolling golden dashed lane dividers
        var y = -64f + dashOffset
        while (y < h) {
            canvas.drawLine(roadLeft + laneW, y, roadLeft + laneW, y + 32f, laneLinePaint)
            canvas.drawLine(roadLeft + laneW * 2f, y, roadLeft + laneW * 2f, y + 32f, laneLinePaint)
            y += 64f
        }

        // Traffic obstacles (Green-Yellow Indian Auto-Rickshaws & Red Highway Trucks)
        for (ob in obstacles) {
            val ox = roadLeft + laneW * ob.lane + laneW * 0.5f
            if (ob.isAuto) {
                rect.set(ox - 20f, ob.y - 24f, ox + 20f, ob.y + 24f)
                canvas.drawRoundRect(rect, 12f, 12f, autoPaint)
                rect.set(ox - 16f, ob.y - 12f, ox + 16f, ob.y + 16f)
                canvas.drawRoundRect(rect, 8f, 8f, autoRoofPaint)
            } else {
                rect.set(ox - 24f, ob.y - 34f, ox + 24f, ob.y + 34f)
                canvas.drawRoundRect(rect, 10f, 10f, truckPaint)
                rect.set(ox - 18f, ob.y + 12f, ox + 18f, ob.y + 28f)
                canvas.drawRoundRect(rect, 6f, 6f, windshieldPaint)
            }
        }

        // Player's Golden Sports Car
        val px = if (playerVisualX < 0f) (roadLeft + laneW * 1.5f) else playerVisualX
        val py = h * 0.80f
        rect.set(px - 22f, py - 32f, px + 22f, py + 32f)
        canvas.drawRoundRect(rect, 14f, 14f, playerCarPaint)
        rect.set(px - 15f, py - 18f, px + 15f, py - 2f)
        canvas.drawRoundRect(rect, 6f, 6f, windshieldPaint)

        // HUD Progress Counter
        hudPaint.textSize = (w * 0.036f).coerceIn(22f, 30f)
        canvas.drawText("DODGED: $dodgedCount / $targetDodges", roadLeft + 14f, 36f, hudPaint)
    }
}

/**
 * 60fps Indian Festival Sky Canvas — Floating Glowing Saffron Sky Lanterns & Fireworks.
 */
class LiveFestivalSkyView(ctx: Context) : View(ctx) {

    private data class Lantern(var x: Float, var y: Float, var speedY: Float, var phase: Float, var size: Float)
    private data class FireSpark(var x: Float, var y: Float, var vx: Float, var vy: Float, var color: Int, var life: Float)

    private val lanterns = mutableListOf<Lantern>()
    private val sparks = mutableListOf<FireSpark>()
    private var tick = 0f
    private var running = false

    private val skyPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val lanternPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val sparkPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rect = RectF()

    private val fwColors = intArrayOf(
        Color.parseColor("#FFD166"),
        Color.parseColor("#FF7F50"),
        Color.parseColor("#E57CC0"),
        Color.parseColor("#47F5AE"),
        Color.parseColor("#7CE0FF")
    )

    private val loop = object : Runnable {
        override fun run() {
            if (!running) return
            tick += 0.04f
            val w = width.toFloat().coerceAtLeast(100f)
            val h = height.toFloat().coerceAtLeast(100f)

            for (l in lanterns) {
                l.y -= l.speedY
                l.x += sin(tick + l.phase) * 0.65f
                if (l.y < -28f) {
                    l.y = h + 24f
                    l.x = Random.nextFloat() * w
                }
            }

            if (Random.nextInt(38) == 0 && sparks.size < 45) {
                val fx = Random.nextFloat() * w * 0.72f + w * 0.14f
                val fy = Random.nextFloat() * h * 0.45f + h * 0.14f
                val col = fwColors.random()
                repeat(16) {
                    val ang = Random.nextDouble(0.0, Math.PI * 2.0)
                    val spd = Random.nextFloat() * 4.5f + 1.5f
                    sparks.add(FireSpark(fx, fy, (cos(ang) * spd).toFloat(), (sin(ang) * spd).toFloat(), col, 1f))
                }
            }

            val it = sparks.iterator()
            while (it.hasNext()) {
                val s = it.next()
                s.x += s.vx
                s.y += s.vy
                s.vy += 0.08f
                s.life -= 0.035f
                if (s.life <= 0f) it.remove()
            }

            invalidate()
            postDelayed(this, if (DesiPremiumFx.ultraFxEnabled) 24L else 60L)
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (w <= 0 || h <= 0) return
        lanterns.clear()
        repeat(12) {
            lanterns.add(
                Lantern(
                    x = Random.nextFloat() * w,
                    y = Random.nextFloat() * h,
                    speedY = Random.nextFloat() * 0.9f + 0.45f,
                    phase = Random.nextFloat() * 6.28f,
                    size = Random.nextFloat() * 7f + 10f
                )
            )
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        running = true
        removeCallbacks(loop)
        post(loop)
    }

    override fun onDetachedFromWindow() {
        running = false
        removeCallbacks(loop)
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat().coerceAtLeast(40f)
        val h = height.toFloat().coerceAtLeast(40f)

        skyPaint.shader = LinearGradient(
            0f, 0f, 0f, h,
            intArrayOf(Color.parseColor("#0D0A1E"), Color.parseColor("#1D1629"), Color.parseColor("#12241F")),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(RectF(0f, 0f, w, h), 20f, 20f, skyPaint)

        for (s in sparks) {
            sparkPaint.color = s.color
            sparkPaint.alpha = (s.life.coerceIn(0f, 1f) * 255f).toInt()
            canvas.drawCircle(s.x, s.y, 3.8f * s.life + 1f, sparkPaint)
        }

        for (l in lanterns) {
            glowPaint.color = Color.argb(65, 255, 175, 65)
            canvas.drawCircle(l.x, l.y, l.size * 1.9f, glowPaint)
            lanternPaint.color = Color.parseColor("#FFA73B")
            rect.set(l.x - l.size * 0.55f, l.y - l.size * 0.72f, l.x + l.size * 0.55f, l.y + l.size * 0.72f)
            canvas.drawRoundRect(rect, 7f, 7f, lanternPaint)
            lanternPaint.color = Color.parseColor("#FFF4C2")
            canvas.drawCircle(l.x, l.y + l.size * 0.25f, l.size * 0.26f, lanternPaint)
        }
    }
}
