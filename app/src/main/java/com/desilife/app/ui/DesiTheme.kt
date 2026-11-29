package com.desilife.app.ui

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.Window
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.desilife.app.core.DesiEngine
import com.desilife.app.core.InteractiveScenario

data class DesiDialogChoice(
    val emoji: String,
    val title: String,
    val subtitle: String,
    val onSelect: () -> Unit
)


data class DesiLiveStatPill(
    val label: String,
    val value: String,
    val accentColor: Int
)


data class BentoTileSpec(
    val emoji: String,
    val title: String,
    val detail: String,
    val badge: String? = null,
    val accentColor: Int = DesiTheme.GOLD,
    val onClick: () -> Unit
)

data class DesiLiveHubAction(
    val emoji: String,
    val title: String,
    val subtitle: String,
    val onExecute: () -> String
)


enum class DesiPalette(
    val title: String,
    val emoji: String,
    val bgDeep: String,
    val bgSurface: String,
    val bgCard: String,
    val bgCardAlt: String,
    val borderSubtle: String,
    val borderGold: String,
    val gold: String,
    val saffron: String
) {
    ROYAL_PEACOCK(
        "Royal Peacock Gold", "🦚",
        "#081311", "#10231F", "#16302A", "#1B3B34", "#2A5247", "#D9A443", "#F2BE5C", "#F39C38"
    ),
    MUMBAI_NEON(
        "Mumbai Midnight Neon", "🌃",
        "#090B1A", "#121633", "#181E42", "#202857", "#34417A", "#68B5FF", "#7CE0FF", "#A97BFF"
    ),
    JAIPUR_CRIMSON(
        "Jaipur Royal Crimson", "🏰",
        "#17090D", "#261018", "#341620", "#421D2A", "#632C3F", "#E6AF4B", "#FFD073", "#FF7F50"
    ),
    CYBER_EMERALD(
        "Bengaluru Cyber Obsidian", "💻",
        "#060C0A", "#0C1814", "#12241E", "#183028", "#234D3F", "#30E39B", "#47F5AE", "#1EC98B"
    );

    companion object {
        fun fromName(name: String?): DesiPalette =
            entries.firstOrNull { it.name == name } ?: ROYAL_PEACOCK
    }
}

object DesiTheme {

    var activePalette: DesiPalette = DesiPalette.ROYAL_PEACOCK
        private set

    // Live Swappable Luxury Palette (defaults to Royal Desi Peacock & Saffron Gold)
    var BG_DEEP = Color.parseColor("#081311")
    var BG_SURFACE = Color.parseColor("#10231F")
    var BG_CARD = Color.parseColor("#16302A")
    var BG_CARD_ALT = Color.parseColor("#1B3B34")
    var BORDER_SUBTLE = Color.parseColor("#2A5247")
    var BORDER_GOLD = Color.parseColor("#D9A443")

    var GOLD = Color.parseColor("#F2BE5C")
    var GOLD_DARK = Color.parseColor("#C98924")
    var SAFFRON = Color.parseColor("#F39C38")

    fun applyPalette(palette: DesiPalette, ctx: Context? = null) {
        activePalette = palette
        BG_DEEP = Color.parseColor(palette.bgDeep)
        BG_SURFACE = Color.parseColor(palette.bgSurface)
        BG_CARD = Color.parseColor(palette.bgCard)
        BG_CARD_ALT = Color.parseColor(palette.bgCardAlt)
        BORDER_SUBTLE = Color.parseColor(palette.borderSubtle)
        BORDER_GOLD = Color.parseColor(palette.borderGold)
        GOLD = Color.parseColor(palette.gold)
        SAFFRON = Color.parseColor(palette.saffron)
        ctx?.getSharedPreferences(com.desilife.app.engine.DesiLifeProfile.PERMANENT_PREFS, Context.MODE_PRIVATE)
            ?.edit()?.putString("ui_palette", palette.name)?.apply()
    }

    fun loadSavedPalette(ctx: Context) {
        val saved = ctx.getSharedPreferences(
            com.desilife.app.engine.DesiLifeProfile.PERMANENT_PREFS,
            Context.MODE_PRIVATE
        ).getString("ui_palette", DesiPalette.ROYAL_PEACOCK.name)
        applyPalette(DesiPalette.fromName(saved), null)
    }
    val TEXT_PRIMARY = Color.parseColor("#F5F8F6")
    val TEXT_SECONDARY = Color.parseColor("#A7BEB6")
    val TEXT_DARK = Color.parseColor("#142822")

    // Classic BitLife Light Feed Palette
    val FEED_LIGHT_BG = Color.parseColor("#F7F3E9")
    val FEED_LIGHT_CARD = Color.parseColor("#FFFFFF")
    val FEED_LIGHT_BORDER = Color.parseColor("#E3DAC8")
    val FEED_LIGHT_TEXT = Color.parseColor("#1D2E28")
    val FEED_LIGHT_MUTED = Color.parseColor("#5F716A")

    // Semantic Stat Colors
    val STAT_HAPPY = Color.parseColor("#2ECC71")
    val STAT_HEALTH = Color.parseColor("#EB5757")
    val STAT_SMARTS = Color.parseColor("#3FA3F5")
    val STAT_LOOKS = Color.parseColor("#E57CC0")
    val STAT_FAME = Color.parseColor("#F2BE5C")
    val STAT_STRESS = Color.parseColor("#F39C38")

    fun dp(ctx: Context, value: Int): Int =
        TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            ctx.resources.displayMetrics
        ).toInt()

    fun rounded(
        fillColor: Int,
        radiusDp: Int,
        ctx: Context,
        strokeColor: Int? = null,
        strokeDp: Int = 1
    ): GradientDrawable = GradientDrawable().apply {
        setColor(fillColor)
        cornerRadius = dp(ctx, radiusDp).toFloat()
        if (strokeColor != null) {
            setStroke(dp(ctx, strokeDp).coerceAtLeast(1), strokeColor)
        }
    }

    fun gradient(
        startColor: Int,
        endColor: Int,
        radiusDp: Int,
        ctx: Context,
        orientation: GradientDrawable.Orientation = GradientDrawable.Orientation.TL_BR,
        strokeColor: Int? = null
    ): GradientDrawable = GradientDrawable(orientation, intArrayOf(startColor, endColor)).apply {
        cornerRadius = dp(ctx, radiusDp).toFloat()
        if (strokeColor != null) {
            setStroke(dp(ctx, 1).coerceAtLeast(1), strokeColor)
        }
    }

    fun circle(
        startColor: Int,
        endColor: Int,
        ctx: Context,
        strokeColor: Int? = null,
        strokeDp: Int = 2
    ): GradientDrawable = GradientDrawable(
        GradientDrawable.Orientation.TL_BR,
        intArrayOf(startColor, endColor)
    ).apply {
        shape = GradientDrawable.OVAL
        if (strokeColor != null) {
            setStroke(dp(ctx, strokeDp), strokeColor)
        }
    }

    fun label(
        ctx: Context,
        text: String,
        sp: Float,
        color: Int,
        bold: Boolean = false,
        gravity: Int = Gravity.START
    ): TextView = TextView(ctx).apply {
        this.text = text
        setTextSize(TypedValue.COMPLEX_UNIT_SP, sp)
        setTextColor(color)
        this.gravity = gravity
        typeface = Typeface.create("sans-serif", if (bold) Typeface.BOLD else Typeface.NORMAL)
        includeFontPadding = false
    }

    fun pill(
        ctx: Context,
        text: String,
        bgColor: Int,
        textColor: Int,
        strokeColor: Int? = null
    ): TextView = label(ctx, text, 11f, textColor, bold = true, gravity = Gravity.CENTER).apply {
        background = rounded(bgColor, 99, ctx, strokeColor = strokeColor)
        setPadding(dp(ctx, 10), dp(ctx, 5), dp(ctx, 10), dp(ctx, 5))
    }

    fun primaryButton(ctx: Context, text: String, onClick: () -> Unit): TextView {
        return ShimmerGoldButton(ctx, text).apply {
            setOnClickListener {
                LiveAnimations.bounceTap(this)
                onClick()
            }
        }
    }

    fun secondaryButton(ctx: Context, text: String, onClick: () -> Unit): TextView {
        return label(ctx, text, 14f, GOLD, bold = true, gravity = Gravity.CENTER).apply {
            background = DesiPremiumFx.glassCardDrawable(ctx, BG_CARD_ALT, BG_CARD, 16, BORDER_SUBTLE)
            setPadding(dp(ctx, 14), dp(ctx, 13), dp(ctx, 14), dp(ctx, 13))
            isClickable = true
            isFocusable = true
            DesiPremiumFx.attach3DTiltPhysics(this)
            setOnClickListener {
                LiveAnimations.bounceTap(this)
                onClick()
            }
        }
    }

    fun buildActionRow(
        ctx: Context,
        emoji: String,
        title: String,
        subtitle: String,
        accentBg: Int = BG_CARD,
        onClick: () -> Unit
    ): LinearLayout {
        return LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = DesiPremiumFx.glassCardDrawable(ctx, BG_CARD_ALT, accentBg, 16, BORDER_SUBTLE)
            elevation = dp(ctx, 2).toFloat()
            DesiPremiumFx.attach3DTiltPhysics(this)
            setPadding(dp(ctx, 13), dp(ctx, 12), dp(ctx, 13), dp(ctx, 12))
            isClickable = true
            isFocusable = true

            val iconBadge = label(ctx, emoji, 20f, TEXT_PRIMARY, bold = false, gravity = Gravity.CENTER).apply {
                background = rounded(BG_SURFACE, 12, ctx, strokeColor = BORDER_SUBTLE)
            }
            val iconParams = LinearLayout.LayoutParams(dp(ctx, 42), dp(ctx, 42))
            addView(iconBadge, iconParams)

            val textCol = LinearLayout(ctx).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(ctx, 12), 0, dp(ctx, 8), 0)
                addView(label(ctx, title, 14.5f, TEXT_PRIMARY, bold = true))
                val sub = label(ctx, subtitle, 11.5f, TEXT_SECONDARY, bold = false)
                sub.setPadding(0, dp(ctx, 2), 0, 0)
                addView(sub)
            }
            addView(textCol, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))

            addView(label(ctx, "›", 22f, GOLD, bold = true, gravity = Gravity.CENTER))

            setOnClickListener {
                LiveAnimations.bounceTap(this)
                onClick()
            }
        }
    }

    fun showInfoSheet(activity: Activity, title: String, message: String, onDismiss: (() -> Unit)? = null) {
        val dialog = Dialog(activity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val card = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(BG_SURFACE, 22, activity, strokeColor = BORDER_GOLD, strokeDp = 1)
            setPadding(dp(activity, 20), dp(activity, 20), dp(activity, 20), dp(activity, 18))

            addView(label(activity, title, 18f, GOLD, bold = true))

            val scroll = ScrollView(activity).apply {
                val body = label(activity, message, 14f, TEXT_PRIMARY).apply {
                    setLineSpacing(4f, 1.15f)
                    setPadding(0, dp(activity, 12), 0, dp(activity, 16))
                }
                addView(body)
            }
            val maxH = (activity.resources.displayMetrics.heightPixels * 0.52f).toInt()
            addView(scroll, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                height = LinearLayout.LayoutParams.WRAP_CONTENT
            })
            scroll.post {
                if (scroll.height > maxH) {
                    scroll.layoutParams = scroll.layoutParams.apply { height = maxH }
                }
            }

            val okBtn = primaryButton(activity, "CONTINUE") {
                dialog.dismiss()
                onDismiss?.invoke()
            }
            addView(okBtn, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
        }

        val wrapper = LinearLayout(activity).apply {
            setPadding(dp(activity, 18), dp(activity, 18), dp(activity, 18), dp(activity, 18))
            addView(card, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
        }
        dialog.setContentView(wrapper)
        dialog.window?.setLayout(
            (activity.resources.displayMetrics.widthPixels * 0.94f).toInt(),
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        dialog.setOnDismissListener { DesiPremiumFx.popModalBlur() }
        DesiPremiumFx.pushModalBlur()
        dialog.show()
        LiveAnimations.popIn(card)
    }

    fun showChoiceSheet(
        activity: Activity,
        title: String,
        subtitle: String,
        choices: List<DesiDialogChoice>
    ) {
        val dialog = Dialog(activity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val card = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(BG_SURFACE, 24, activity, strokeColor = BORDER_GOLD, strokeDp = 1)
            setPadding(dp(activity, 18), dp(activity, 18), dp(activity, 18), dp(activity, 16))

            addView(label(activity, title, 17f, GOLD, bold = true))
            val sub = label(activity, subtitle, 12.5f, TEXT_SECONDARY)
            sub.setPadding(0, dp(activity, 4), 0, dp(activity, 12))
            addView(sub)

            val listContainer = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                choices.forEach { ch ->
                    val row = buildActionRow(activity, ch.emoji, ch.title, ch.subtitle, BG_CARD) {
                        dialog.dismiss()
                        ch.onSelect()
                    }
                    addView(row, LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { setMargins(0, 0, 0, dp(activity, 8)) })
                }
            }

            val scroll = ScrollView(activity).apply { addView(listContainer) }
            addView(scroll, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            ))

            val closeBtn = secondaryButton(activity, "CLOSE") { dialog.dismiss() }
            addView(closeBtn, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, dp(activity, 6), 0, 0) })
        }

        val wrapper = LinearLayout(activity).apply {
            setPadding(dp(activity, 14), dp(activity, 14), dp(activity, 14), dp(activity, 14))
            addView(card, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ))
        }
        dialog.setContentView(wrapper)
        dialog.window?.setLayout(
            (activity.resources.displayMetrics.widthPixels * 0.95f).toInt(),
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        dialog.setOnDismissListener { DesiPremiumFx.popModalBlur() }
        DesiPremiumFx.pushModalBlur()
        dialog.show()
        LiveAnimations.popIn(card)
    }

    fun showScenarioModal(
        activity: Activity,
        engine: DesiEngine,
        scenario: InteractiveScenario,
        onComplete: (String) -> Unit
    ) {
        val dialog = Dialog(activity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val card = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(BG_SURFACE, 24, activity, strokeColor = GOLD, strokeDp = 1)
            setPadding(dp(activity, 20), dp(activity, 18), dp(activity, 20), dp(activity, 18))

            val badgeView = pill(activity, scenario.badge, BG_CARD_ALT, GOLD, strokeColor = BORDER_GOLD)
            addView(badgeView, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ))

            val titleView = label(activity, scenario.title, 19f, TEXT_PRIMARY, bold = true).apply {
                setPadding(0, dp(activity, 10), 0, dp(activity, 8))
            }
            addView(titleView)

            val promptView = label(activity, scenario.prompt, 14f, TEXT_SECONDARY).apply {
                setLineSpacing(4f, 1.15f)
                setPadding(0, 0, 0, dp(activity, 16))
            }
            addView(promptView)

            scenario.choices.forEach { choice ->
                val btn = LinearLayout(activity).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    background = rounded(BG_CARD, 16, activity, strokeColor = BORDER_SUBTLE)
                    setPadding(dp(activity, 14), dp(activity, 13), dp(activity, 14), dp(activity, 13))
                    isClickable = true
                    isFocusable = true

                    addView(label(activity, choice.emoji, 20f, TEXT_PRIMARY))
                    val txt = label(activity, choice.label, 14f, TEXT_PRIMARY, bold = true).apply {
                        setPadding(dp(activity, 12), 0, 0, 0)
                    }
                    addView(txt, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))

                    setOnClickListener {
                        LiveAnimations.bounceTap(this)
                        dialog.dismiss()
                        val outcome = choice.apply(engine)
                        onComplete(outcome)
                    }
                }
                addView(btn, LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, 0, 0, dp(activity, 9)) })
            }
        }

        val wrapper = LinearLayout(activity).apply {
            setPadding(dp(activity, 14), dp(activity, 14), dp(activity, 14), dp(activity, 14))
            addView(card, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ))
        }
        dialog.setContentView(wrapper)
        dialog.window?.setLayout(
            (activity.resources.displayMetrics.widthPixels * 0.95f).toInt(),
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        dialog.setOnDismissListener { DesiPremiumFx.popModalBlur() }
        DesiPremiumFx.pushModalBlur()
        dialog.show()
        LiveAnimations.popIn(card)
    }

    /**
     * Zero-lag Live Action Hub: tapping any action executes immediately and updates
     * the stats header, feedback banner, and action list in-place in 0ms without closing!
     */
    fun showLiveActionHub(
        activity: Activity,
        title: String,
        subtitleProvider: () -> String,
        statsProvider: () -> List<DesiLiveStatPill>,
        actionsProvider: () -> List<DesiLiveHubAction>,
        onClose: (() -> Unit)? = null
    ) {
        val dialog = Dialog(activity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        lateinit var subtitleView: TextView
        lateinit var statsStrip: LinearLayout
        lateinit var feedbackView: TextView
        lateinit var listContainer: LinearLayout

        fun renderLiveContent() {
            subtitleView.text = subtitleProvider()

            statsStrip.removeAllViews()
            statsProvider().forEach { st ->
                val box = LinearLayout(activity).apply {
                    orientation = LinearLayout.VERTICAL
                    gravity = Gravity.CENTER
                    background = rounded(BG_CARD, 14, activity, strokeColor = BORDER_SUBTLE)
                    setPadding(dp(activity, 8), dp(activity, 8), dp(activity, 8), dp(activity, 8))
                    addView(label(activity, st.label, 10.5f, TEXT_SECONDARY, bold = true, gravity = Gravity.CENTER))
                    addView(label(activity, st.value, 13.5f, st.accentColor, bold = true, gravity = Gravity.CENTER).apply {
                        setPadding(0, dp(activity, 2), 0, 0)
                    })
                }
                statsStrip.addView(box, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                    setMargins(dp(activity, 3), 0, dp(activity, 3), 0)
                })
            }

            listContainer.removeAllViews()
            actionsProvider().forEach { act ->
                val row = buildActionRow(activity, act.emoji, act.title, act.subtitle, BG_CARD) {
                    val feedback = act.onExecute()
                    feedbackView.text = feedback
                    feedbackView.visibility = View.VISIBLE
                    feedbackView.alpha = 0.6f
                    feedbackView.animate().alpha(1f).setDuration(120L).start()
                    renderLiveContent()
                }
                listContainer.addView(row, LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, 0, 0, dp(activity, 8)) })
            }
        }

        val card = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(BG_SURFACE, 24, activity, strokeColor = GOLD, strokeDp = 1)
            setPadding(dp(activity, 18), dp(activity, 18), dp(activity, 18), dp(activity, 16))

            addView(label(activity, title, 17f, GOLD, bold = true))

            subtitleView = label(activity, "", 12f, TEXT_SECONDARY).apply {
                setPadding(0, dp(activity, 3), 0, dp(activity, 10))
            }
            addView(subtitleView)

            statsStrip = LinearLayout(activity).apply {
                orientation = LinearLayout.HORIZONTAL
            }
            addView(statsStrip, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(activity, 10)) })

            feedbackView = label(activity, "", 12.5f, STAT_HAPPY, bold = true, gravity = Gravity.CENTER).apply {
                background = rounded(BG_CARD_ALT, 12, activity, strokeColor = BORDER_GOLD)
                setPadding(dp(activity, 10), dp(activity, 8), dp(activity, 10), dp(activity, 8))
                visibility = View.GONE
            }
            addView(feedbackView, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(activity, 10)) })

            listContainer = LinearLayout(activity).apply { orientation = LinearLayout.VERTICAL }
            val scroll = ScrollView(activity).apply { addView(listContainer) }
            addView(scroll, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            ))

            val doneBtn = primaryButton(activity, "DONE") {
                dialog.dismiss()
                onClose?.invoke()
            }
            addView(doneBtn, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, dp(activity, 6), 0, 0) })
        }

        renderLiveContent()

        val wrapper = LinearLayout(activity).apply {
            setPadding(dp(activity, 14), dp(activity, 14), dp(activity, 14), dp(activity, 14))
            addView(card, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ))
        }
        dialog.setContentView(wrapper)
        dialog.setOnCancelListener { onClose?.invoke() }
        dialog.window?.setLayout(
            (activity.resources.displayMetrics.widthPixels * 0.95f).toInt(),
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        dialog.setOnDismissListener { DesiPremiumFx.popModalBlur() }
        DesiPremiumFx.pushModalBlur()
        dialog.show()
        LiveAnimations.popIn(card)
    }

    /**
     * Premium 2-Column Frosted Glass Bento Card with colored accent badge,
     * status pill, 2-line detailed metric subtitle, accent bottom strip & 3D tilt physics.
     */
    fun buildBentoTile(ctx: Context, spec: BentoTileSpec): LinearLayout {
        return LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            background = DesiPremiumFx.glassCardDrawable(ctx, BG_CARD_ALT, BG_CARD, 18, BORDER_SUBTLE)
            setPadding(dp(ctx, 12), dp(ctx, 12), dp(ctx, 12), dp(ctx, 11))
            elevation = dp(ctx, 3).toFloat()
            isClickable = true
            isFocusable = true
            DesiPremiumFx.attach3DTiltPhysics(this)

            // Top row: Glowing Emoji Orb + Right Status Pill
            val topRow = LinearLayout(ctx).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL

                val icoBadge = label(ctx, spec.emoji, 19f, TEXT_PRIMARY, gravity = Gravity.CENTER).apply {
                    background = rounded(
                        Color.argb(46, Color.red(spec.accentColor), Color.green(spec.accentColor), Color.blue(spec.accentColor)),
                        12,
                        ctx,
                        strokeColor = Color.argb(120, Color.red(spec.accentColor), Color.green(spec.accentColor), Color.blue(spec.accentColor))
                    )
                }
                addView(icoBadge, LinearLayout.LayoutParams(dp(ctx, 38), dp(ctx, 38)))

                addView(View(ctx), LinearLayout.LayoutParams(0, 1, 1f))

                if (!spec.badge.isNullOrBlank()) {
                    val bdg = label(ctx, spec.badge, 9.5f, spec.accentColor, bold = true, gravity = Gravity.CENTER).apply {
                        background = rounded(
                            Color.argb(38, Color.red(spec.accentColor), Color.green(spec.accentColor), Color.blue(spec.accentColor)),
                            99,
                            ctx,
                            strokeColor = Color.argb(125, Color.red(spec.accentColor), Color.green(spec.accentColor), Color.blue(spec.accentColor))
                        )
                        setPadding(dp(ctx, 7), dp(ctx, 3), dp(ctx, 7), dp(ctx, 3))
                        maxLines = 1
                    }
                    addView(bdg)
                }
            }
            addView(topRow, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ))

            // Title
            addView(label(ctx, spec.title, 13.5f, TEXT_PRIMARY, bold = true).apply {
                maxLines = 2
                setPadding(0, dp(ctx, 9), 0, dp(ctx, 3))
            })

            // Rich Detail Line
            addView(label(ctx, spec.detail, 11f, TEXT_SECONDARY).apply {
                maxLines = 2
                setLineSpacing(2f, 1.08f)
            })

            // Subtle colored bottom accent bar
            val glowBar = View(ctx).apply {
                background = rounded(
                    Color.argb(165, Color.red(spec.accentColor), Color.green(spec.accentColor), Color.blue(spec.accentColor)),
                    99,
                    ctx
                )
            }
            addView(glowBar, LinearLayout.LayoutParams(dp(ctx, 28), dp(ctx, 3)).apply {
                setMargins(0, dp(ctx, 8), 0, 0)
            })

            setOnClickListener {
                LiveAnimations.bounceTap(this)
                spec.onClick()
            }
        }
    }

    /**
     * Renders a clean 2-column Bento Grid with staggered entrance animations.
     */
    fun addBentoGrid(ctx: Context, parent: LinearLayout, tiles: List<BentoTileSpec>) {
        var idx = 0
        while (idx < tiles.size) {
            val row = LinearLayout(ctx).apply {
                orientation = LinearLayout.HORIZONTAL
            }
            val leftTile = buildBentoTile(ctx, tiles[idx])
            row.addView(leftTile, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f).apply {
                setMargins(0, 0, dp(ctx, 4), 0)
            })
            LiveAnimations.staggerSlideIn(leftTile, idx)

            if (idx + 1 < tiles.size) {
                val rightTile = buildBentoTile(ctx, tiles[idx + 1])
                row.addView(rightTile, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f).apply {
                    setMargins(dp(ctx, 4), 0, 0, 0)
                })
                LiveAnimations.staggerSlideIn(rightTile, idx + 1)
            } else {
                row.addView(View(ctx), LinearLayout.LayoutParams(0, 1, 1f).apply {
                    setMargins(dp(ctx, 4), 0, 0, 0)
                })
            }

            parent.addView(row, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(ctx, 8)) })
            idx += 2
        }
    }

    /**
     * Full-width Featured Spotlight Card with gold rim, tag pill & bold action cue.
     */
    fun buildFeaturedSpotlightCard(
        ctx: Context,
        emoji: String,
        tagText: String,
        title: String,
        subtitle: String,
        accentColor: Int = GOLD,
        onClick: () -> Unit
    ): LinearLayout {
        return LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = DesiPremiumFx.glassCardDrawable(ctx, BG_CARD_ALT, BG_SURFACE, 20, accentColor)
            setPadding(dp(ctx, 14), dp(ctx, 13), dp(ctx, 14), dp(ctx, 13))
            elevation = dp(ctx, 4).toFloat()
            isClickable = true
            isFocusable = true
            DesiPremiumFx.attach3DTiltPhysics(this)

            val orb = label(ctx, emoji, 24f, TEXT_PRIMARY, gravity = Gravity.CENTER).apply {
                background = circle(
                    Color.argb(65, Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor)),
                    BG_SURFACE,
                    ctx,
                    strokeColor = accentColor,
                    strokeDp = 1
                )
            }
            addView(orb, LinearLayout.LayoutParams(dp(ctx, 48), dp(ctx, 48)))

            val col = LinearLayout(ctx).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(ctx, 12), 0, dp(ctx, 8), 0)
                val tag = pill(
                    ctx,
                    tagText,
                    Color.argb(40, Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor)),
                    accentColor,
                    strokeColor = accentColor
                )
                addView(tag, LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT))
                addView(label(ctx, title, 15f, TEXT_PRIMARY, bold = true).apply {
                    setPadding(0, dp(ctx, 5), 0, dp(ctx, 2))
                })
                addView(label(ctx, subtitle, 11.5f, TEXT_SECONDARY).apply { maxLines = 2 })
            }
            addView(col, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))

            addView(label(ctx, "›", 24f, accentColor, bold = true, gravity = Gravity.CENTER))

            setOnClickListener {
                LiveAnimations.bounceTap(this)
                onClick()
            }
        }
    }

    /**
     * Rich Hero KPI Summary Banner with 3 live metric boxes inside a frosted-glass card.
     */
    fun buildKpiHeroCard(
        ctx: Context,
        eyebrow: String,
        headline: String,
        subline: String,
        kpis: List<DesiLiveStatPill>,
        ctaLabel: String? = null,
        onCtaClick: (() -> Unit)? = null
    ): LinearLayout {
        return LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            background = DesiPremiumFx.glassCardDrawable(ctx, BG_CARD_ALT, BG_SURFACE, 22, BORDER_GOLD)
            setPadding(dp(ctx, 16), dp(ctx, 14), dp(ctx, 16), dp(ctx, 14))
            elevation = dp(ctx, 4).toFloat()

            addView(label(ctx, eyebrow, 11f, GOLD, bold = true))
            addView(label(ctx, headline, 17f, TEXT_PRIMARY, bold = true).apply {
                setPadding(0, dp(ctx, 4), 0, dp(ctx, 2))
            })
            addView(label(ctx, subline, 11.5f, TEXT_SECONDARY).apply {
                setPadding(0, 0, 0, dp(ctx, 10))
            })

            val kpiRow = LinearLayout(ctx).apply { orientation = LinearLayout.HORIZONTAL }
            kpis.forEach { st ->
                val box = LinearLayout(ctx).apply {
                    orientation = LinearLayout.VERTICAL
                    gravity = Gravity.CENTER
                    background = rounded(BG_CARD, 14, ctx, strokeColor = BORDER_SUBTLE)
                    setPadding(dp(ctx, 8), dp(ctx, 8), dp(ctx, 8), dp(ctx, 8))
                    addView(label(ctx, st.label, 10f, TEXT_SECONDARY, bold = true, gravity = Gravity.CENTER))
                    addView(label(ctx, st.value, 13.5f, st.accentColor, bold = true, gravity = Gravity.CENTER).apply {
                        maxLines = 1
                        setPadding(0, dp(ctx, 2), 0, 0)
                    })
                }
                kpiRow.addView(box, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                    setMargins(dp(ctx, 3), 0, dp(ctx, 3), 0)
                })
            }
            addView(kpiRow, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ))

            if (!ctaLabel.isNullOrBlank() && onCtaClick != null) {
                addView(primaryButton(ctx, ctaLabel, onCtaClick), LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, dp(ctx, 10), 0, 0) })
            }
        }
    }

    /**
     * Sleek horizontal Category Filter Pill Strip for instant 0ms section switching inside tabs.
     */
    fun buildCategoryFilterStrip(
        ctx: Context,
        categories: List<Pair<String, String>>, // (key, label)
        selectedKey: String,
        onSelect: (String) -> Unit
    ): HorizontalScrollView {
        val row = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(ctx, 2), dp(ctx, 2), dp(ctx, 2), dp(ctx, 10))
        }
        categories.forEach { (key, title) ->
            val active = key == selectedKey
            val chip = pill(
                ctx,
                title,
                if (active) GOLD else BG_CARD,
                if (active) TEXT_DARK else TEXT_SECONDARY,
                strokeColor = if (active) Color.WHITE else BORDER_SUBTLE
            ).apply {
                isClickable = true
                setOnClickListener {
                    LiveAnimations.bounceTap(this)
                    onSelect(key)
                }
            }
            row.addView(chip, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, dp(ctx, 7), 0) })
        }
        return HorizontalScrollView(ctx).apply {
            isHorizontalScrollBarEnabled = false
            addView(row)
        }
    }
}
