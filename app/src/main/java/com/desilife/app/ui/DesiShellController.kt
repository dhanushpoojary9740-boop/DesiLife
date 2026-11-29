package com.desilife.app.ui

import android.animation.AnimatorSet
import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.os.Build
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import com.desilife.app.LegacyManagerBridge
import com.desilife.app.core.DesiEngine
import com.desilife.app.core.DesiExtrasManager
import com.desilife.app.core.IndianScenarioEngine
import com.desilife.app.engine.DesiLifeProfile
import com.desilife.app.engine.FameCreatorManager
import com.desilife.app.engine.LegacyRibbonManager
import com.desilife.app.engine.MatrimonyDramaManager
import com.desilife.app.engine.NriEmigrationManager
import com.desilife.app.engine.SaveSlotManager
import com.desilife.app.engine.SpecialTalent
import java.text.NumberFormat
import java.util.Locale

class DesiShellController(private val activity: Activity) {

    enum class Tab { LIFE, CAREER, PEOPLE, EXPLORE }

    private val engine = DesiEngine(activity)
    private lateinit var bridge: LegacyManagerBridge

    private var activeTab: Tab = Tab.LIFE
    private var isInShell: Boolean = false
    private var isOnHomeOrCreate: Boolean = false

    // Live UI references inside the active shell
    private var backdropView: LiveBackdropView? = null
    private var burstView: CelebrationBurstView? = null
    private var deltaOverlay: FloatingDeltaOverlay? = null
    private var orbPulseAnimator: AnimatorSet? = null

    private var tabViewport: FrameLayout? = null
    private var cashValueView: TextView? = null
    private var netWorthSubView: TextView? = null
    private var avatarView: TextView? = null
    private var nameView: TextView? = null
    private var roleSubView: TextView? = null
    private var ageOrbSubtitle: TextView? = null
    private var ageModeChip: TextView? = null
    private var themeToggleBtn: TextView? = null

    private var barHappy: AnimatedStatBar? = null
    private var barHealth: AnimatedStatBar? = null
    private var barSmarts: AnimatedStatBar? = null
    private var barLooks: AnimatedStatBar? = null
    private var chipFame: TextView? = null
    private var chipStress: TextView? = null
    private var chipTalent: TextView? = null

    private val navTabViews = mutableMapOf<Tab, Pair<TextView, TextView>>()
    private var lastDisplayedCash: Int = -1

    fun onCreate() {
        configureSystemBars()

        bridge = LegacyManagerBridge(
            activity = activity,
            engine = engine,
            onReturnToShell = { returnToShell() },
            onRefreshShell = {
                if (isInShell) refreshShellUI(rebuildTab = true)
            },
            onLeavingShell = {
                isInShell = false
            }
        )

        engine.onDeltaEvent = { delta ->
            deltaOverlay?.showDelta(delta)
        }
        engine.onCelebration = { _ ->
            burstView?.triggerBurst()
        }

        if (engine.hasSavedLife()) {
            engine.loadGame()
            openShell(Tab.LIFE)
        } else {
            showHomeScreen()
        }
    }

    fun onResume() {
        backdropView?.startAnimation()
        if (isInShell) {
            refreshShellUI(rebuildTab = false)
        }
    }

    fun onPause() {
        backdropView?.stopAnimation()
    }

    fun onDestroy() {
        orbPulseAnimator?.cancel()
        backdropView?.stopAnimation()
    }

    fun handleBackPress(): Boolean {
        if (!isInShell && !isOnHomeOrCreate && engine.hasSavedLife()) {
            // Returning from a legacy Java manager screen
            returnToShell()
            return true
        }
        if (isInShell && activeTab != Tab.LIFE) {
            selectTab(Tab.LIFE)
            return true
        }
        if (isInShell) {
            DesiTheme.showChoiceSheet(
                activity,
                "🇮🇳 DESILIFE",
                "Your progress is saved automatically. Where would you like to go?",
                listOf(
                    DesiDialogChoice("🏠", "Return to Title Screen", "Switch slots or start a new life") {
                        engine.saveGame()
                        showHomeScreen()
                    },
                    DesiDialogChoice("💾", "Save & Exit App", "Save current life and close DesiLife") {
                        engine.saveGame()
                        activity.finish()
                    }
                )
            )
            return true
        }
        return false
    }

    fun returnToShell() {
        if (engine.hasSavedLife()) {
            engine.loadGame()
            openShell(activeTab)
        } else {
            showHomeScreen()
        }
    }

    private fun configureSystemBars() {
        activity.window.statusBarColor = DesiTheme.BG_DEEP
        activity.window.navigationBarColor = DesiTheme.BG_SURFACE
        if (Build.VERSION.SDK_INT >= 30) {
            activity.window.setDecorFitsSystemWindows(true)
        }
    }

    // =========================================================================
    // 1. REBUILT ANIMATED SPLASH / HOME SCREEN
    // =========================================================================

    private fun showHomeScreen() {
        isInShell = false
        isOnHomeOrCreate = true
        orbPulseAnimator?.cancel()

        val rootFrame = FrameLayout(activity)
        val bg = LiveBackdropView(activity)
        backdropView = bg
        rootFrame.addView(bg, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ))

        val content = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(DesiTheme.dp(activity, 22), DesiTheme.dp(activity, 46), DesiTheme.dp(activity, 22), DesiTheme.dp(activity, 28))
        }

        val crest = DesiTheme.label(activity, "🇮🇳", 52f, Color.WHITE, gravity = Gravity.CENTER).apply {
            background = DesiTheme.circle(DesiTheme.BG_CARD_ALT, DesiTheme.BG_SURFACE, activity, strokeColor = DesiTheme.GOLD, strokeDp = 2)
            elevation = DesiTheme.dp(activity, 6).toFloat()
        }
        content.addView(crest, LinearLayout.LayoutParams(DesiTheme.dp(activity, 92), DesiTheme.dp(activity, 92)))
        LiveAnimations.popIn(crest)

        val title = DesiTheme.label(activity, "DESILIFE", 38f, DesiTheme.GOLD, bold = true, gravity = Gravity.CENTER).apply {
            letterSpacing = 0.08f
            setPadding(0, DesiTheme.dp(activity, 16), 0, DesiTheme.dp(activity, 4))
        }
        content.addView(title)

        content.addView(
            DesiTheme.pill(activity, "APNI ZINDAGI  •  APNE FAISLE", DesiTheme.BG_CARD, DesiTheme.GOLD, strokeColor = DesiTheme.BORDER_SUBTLE),
            LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                setMargins(0, DesiTheme.dp(activity, 6), 0, DesiTheme.dp(activity, 20))
            }
        )

        val subtitle = DesiTheme.label(
            activity,
            "Born in India. Shaped by every choice.\nFrom gully cricket to Dalal Street, Bollywood, NRI dreams, or the Underworld.",
            13.5f,
            DesiTheme.TEXT_SECONDARY,
            gravity = Gravity.CENTER
        ).apply {
            setLineSpacing(4f, 1.15f)
            setPadding(DesiTheme.dp(activity, 8), 0, DesiTheme.dp(activity, 8), DesiTheme.dp(activity, 24))
        }
        content.addView(subtitle)

        if (engine.hasSavedLife()) {
            engine.loadGame()
            val previewCard = LinearLayout(activity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                background = DesiTheme.rounded(DesiTheme.BG_CARD, 20, activity, strokeColor = DesiTheme.BORDER_GOLD)
                setPadding(DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 14))
                isClickable = true
                setOnClickListener {
                    LiveAnimations.bounceTap(this)
                    openShell(Tab.LIFE)
                }

                addView(DesiTheme.label(activity, engine.getMoodEmoji(), 30f, Color.WHITE, gravity = Gravity.CENTER))
                val info = LinearLayout(activity).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(DesiTheme.dp(activity, 12), 0, DesiTheme.dp(activity, 8), 0)
                    addView(DesiTheme.label(activity, "CONTINUE: ${engine.playerName}", 14.5f, DesiTheme.GOLD, bold = true))
                    addView(DesiTheme.label(
                        activity,
                        "Age ${engine.getFormattedAge()} • Gen #${engine.getGeneration()} • ${DesiLifeProfile.formatInr(engine.money.toLong())}",
                        12f,
                        DesiTheme.TEXT_SECONDARY
                    ).apply { setPadding(0, DesiTheme.dp(activity, 3), 0, 0) })
                }
                addView(info, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
                addView(DesiTheme.label(activity, "▶", 20f, DesiTheme.GOLD, bold = true))
            }
            content.addView(previewCard, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, DesiTheme.dp(activity, 12)) })
            LiveAnimations.staggerSlideIn(previewCard, 1)
        }

        val startBtn = DesiTheme.primaryButton(activity, "✦  START A NEW LIFE") {
            showCharacterCreator()
        }
        content.addView(startBtn, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { setMargins(0, 0, 0, DesiTheme.dp(activity, 10)) })
        LiveAnimations.staggerSlideIn(startBtn, 2)

        val slotsBtn = DesiTheme.secondaryButton(activity, "💾  SAVE / LOAD SLOTS (5 LIVES)") {
            SaveSlotManager.openSlotsDialog(activity) {
                bridge.resetCachedManagers()
                engine.loadGame()
                openShell(Tab.LIFE)
            }
        }
        content.addView(slotsBtn, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { setMargins(0, 0, 0, DesiTheme.dp(activity, 10)) })
        LiveAnimations.staggerSlideIn(slotsBtn, 3)

        val ribbonsBtn = DesiTheme.secondaryButton(activity, "🏆  RIBBONS & HALL OF FAME") {
            LegacyRibbonManager.showHallOfFameDialog(activity)
        }
        content.addView(ribbonsBtn, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { setMargins(0, 0, 0, DesiTheme.dp(activity, 24)) })
        LiveAnimations.staggerSlideIn(ribbonsBtn, 4)

        content.addView(DesiTheme.label(activity, "DESILIFE v2.0 • REBUILT KOTLIN ENGINE", 11f, DesiTheme.TEXT_SECONDARY, bold = true, gravity = Gravity.CENTER))

        val scroll = ScrollView(activity).apply {
            isFillViewport = true
            addView(content)
        }
        rootFrame.addView(scroll, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ))
        activity.setContentView(rootFrame)
    }

    // =========================================================================
    // 2. REBUILT CHARACTER CREATOR WITH RANDOMISER
    // =========================================================================

    private fun showCharacterCreator() {
        isInShell = false
        isOnHomeOrCreate = true

        val rootFrame = FrameLayout(activity)
        val bg = LiveBackdropView(activity)
        backdropView = bg
        rootFrame.addView(bg, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ))

        val content = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(DesiTheme.dp(activity, 18), DesiTheme.dp(activity, 24), DesiTheme.dp(activity, 18), DesiTheme.dp(activity, 28))
        }

        val topBar = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            addView(DesiTheme.label(activity, "✨ CREATE YOUR LIFE", 22f, DesiTheme.GOLD, bold = true),
                LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        }

        val genders = arrayOf("Male", "Female")
        val cities = arrayOf(
            "Bengaluru, Karnataka",
            "Udupi, Karnataka",
            "Mangaluru, Karnataka",
            "Mysuru, Karnataka",
            "Mumbai, Maharashtra",
            "Pune, Maharashtra",
            "Delhi NCR",
            "Chennai, Tamil Nadu",
            "Hyderabad, Telangana",
            "Kochi, Kerala",
            "Kolkata, West Bengal",
            "Jaipur, Rajasthan",
            "Ahmedabad, Gujarat",
            "Lucknow, Uttar Pradesh"
        )
        val families = arrayOf("Poor", "Middle Class", "Rich")
        val talents = SpecialTalent.displayLabels()

        val nameInput = EditText(activity).apply {
            hint = "Enter character name (e.g. Aarav Shetty)"
            setTextColor(DesiTheme.TEXT_PRIMARY)
            setHintTextColor(DesiTheme.TEXT_SECONDARY)
            setSingleLine(true)
            textSize = 15.5f
            background = DesiTheme.rounded(DesiTheme.BG_CARD, 14, activity, strokeColor = DesiTheme.BORDER_SUBTLE)
            setPadding(DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 13), DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 13))
        }

        val genderSpinner = createStyledSpinner(genders)
        val citySpinner = createStyledSpinner(cities)
        val familySpinner = createStyledSpinner(families)
        familySpinner.setSelection(1)
        val talentSpinner = createStyledSpinner(talents)

        val randomBtn = DesiTheme.pill(activity, "🎲 RANDOMISE", DesiTheme.BG_CARD_ALT, DesiTheme.GOLD, strokeColor = DesiTheme.BORDER_GOLD).apply {
            isClickable = true
            setOnClickListener {
                LiveAnimations.bounceTap(this)
                val gIdx = (0..1).random()
                genderSpinner.setSelection(gIdx)
                val firstNames = if (gIdx == 0) {
                    listOf("Aarav", "Rohan", "Karthik", "Dhanush", "Vikram", "Kabir", "Arjun", "Siddharth", "Pranav")
                } else {
                    listOf("Ananya", "Meera", "Diya", "Gauri", "Kavya", "Riya", "Sneha", "Aditi", "Tanvi")
                }
                val lastNames = listOf("Shetty", "Kulkarni", "Sharma", "Nair", "Rao", "Patel", "Verma", "Reddy", "Iyer")
                nameInput.setText("${firstNames.random()} ${lastNames.random()}")
                citySpinner.setSelection(cities.indices.random())
                familySpinner.setSelection(families.indices.random())
                talentSpinner.setSelection(talents.indices.random())
            }
        }
        topBar.addView(randomBtn)
        content.addView(topBar, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { setMargins(0, 0, 0, DesiTheme.dp(activity, 16)) })

        val formCard = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            background = DesiTheme.rounded(DesiTheme.BG_SURFACE, 22, activity, strokeColor = DesiTheme.BORDER_SUBTLE)
            setPadding(DesiTheme.dp(activity, 16), DesiTheme.dp(activity, 16), DesiTheme.dp(activity, 16), DesiTheme.dp(activity, 16))

            fun fieldLabel(txt: String) {
                addView(DesiTheme.label(activity, txt, 11.5f, DesiTheme.GOLD, bold = true).apply {
                    setPadding(DesiTheme.dp(activity, 4), DesiTheme.dp(activity, 10), 0, DesiTheme.dp(activity, 5))
                })
            }

            fieldLabel("CHARACTER NAME")
            addView(nameInput, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
            fieldLabel("GENDER")
            addView(genderSpinner, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, DesiTheme.dp(activity, 50)))
            fieldLabel("BIRTHPLACE")
            addView(citySpinner, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, DesiTheme.dp(activity, 50)))
            fieldLabel("FAMILY BACKGROUND")
            addView(familySpinner, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, DesiTheme.dp(activity, 50)))
            fieldLabel("SPECIAL TALENT")
            addView(talentSpinner, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, DesiTheme.dp(activity, 50)))
        }
        content.addView(formCard, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { setMargins(0, 0, 0, DesiTheme.dp(activity, 16)) })

        val createBtn = DesiTheme.primaryButton(activity, "🚀  BEGIN THIS LIFE") {
            val entered = nameInput.text.toString().trim()
            if (entered.isEmpty()) {
                nameInput.error = "Enter a name or tap Randomise"
                nameInput.requestFocus()
                return@primaryButton
            }
            bridge.resetCachedManagers()
            engine.startNewLife(
                name = entered,
                chosenGender = genderSpinner.selectedItem.toString(),
                chosenCity = citySpinner.selectedItem.toString(),
                chosenFamily = familySpinner.selectedItem.toString(),
                chosenTalent = SpecialTalent.fromIndex(talentSpinner.selectedItemPosition)
            )
            lastDisplayedCash = engine.money
            openShell(Tab.LIFE)
            burstView?.triggerBurst()
        }
        content.addView(createBtn, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { setMargins(0, 0, 0, DesiTheme.dp(activity, 10)) })

        val backBtn = DesiTheme.secondaryButton(activity, "←  BACK TO HOME") { showHomeScreen() }
        content.addView(backBtn, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ))

        val scroll = ScrollView(activity).apply {
            isFillViewport = true
            addView(content)
        }
        rootFrame.addView(scroll, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ))
        activity.setContentView(rootFrame)
    }

    private fun createStyledSpinner(items: Array<String>): Spinner {
        return Spinner(activity).apply {
            adapter = object : ArrayAdapter<String>(activity, android.R.layout.simple_spinner_item, items) {
                override fun getView(pos: Int, convertView: View?, parent: ViewGroup): View {
                    return DesiTheme.label(activity, getItem(pos) ?: "", 14.5f, DesiTheme.TEXT_PRIMARY, bold = false, gravity = Gravity.CENTER_VERTICAL).apply {
                        setPadding(DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 10), DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 10))
                    }
                }

                override fun getDropDownView(pos: Int, convertView: View?, parent: ViewGroup): View {
                    return DesiTheme.label(activity, getItem(pos) ?: "", 14.5f, DesiTheme.TEXT_PRIMARY, bold = false, gravity = Gravity.CENTER_VERTICAL).apply {
                        setBackgroundColor(DesiTheme.BG_CARD)
                        setPadding(DesiTheme.dp(activity, 16), DesiTheme.dp(activity, 13), DesiTheme.dp(activity, 16), DesiTheme.dp(activity, 13))
                    }
                }
            }
            background = DesiTheme.rounded(DesiTheme.BG_CARD, 14, activity, strokeColor = DesiTheme.BORDER_SUBTLE)
            setPopupBackgroundDrawable(DesiTheme.rounded(DesiTheme.BG_SURFACE, 14, activity, strokeColor = DesiTheme.BORDER_GOLD))
        }
    }

    // =========================================================================
    // 3. MAIN BITLIFE × DESILIFE SHELL (TOP BAR + 4 TABS + LIVE STATS + AGE ORB)
    // =========================================================================

    private fun openShell(initialTab: Tab) {
        activeTab = initialTab
        isInShell = true
        isOnHomeOrCreate = false
        navTabViews.clear()
        orbPulseAnimator?.cancel()

        val rootFrame = FrameLayout(activity)

        // Layer 0: Ambient Live Golden Particle Backdrop
        val bg = LiveBackdropView(activity)
        backdropView = bg
        rootFrame.addView(bg, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ))

        // Layer 1: Vertical BitLife Architecture
        val column = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
        }

        column.addView(buildTopIdentityBar(), LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ))

        val viewport = FrameLayout(activity)
        tabViewport = viewport
        column.addView(viewport, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            0,
            1f
        ))

        column.addView(buildLiveStatsStrip(), LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ))

        column.addView(buildBottomBitLifeDock(), LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ))

        rootFrame.addView(column, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ))

        // Layer 2: Floating Delta Pills Overlay
        val deltas = FloatingDeltaOverlay(activity)
        deltaOverlay = deltas
        rootFrame.addView(deltas, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ))

        // Layer 3: Confetti Celebration Burst Overlay
        val burst = CelebrationBurstView(activity)
        burstView = burst
        rootFrame.addView(burst, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ))

        activity.setContentView(rootFrame)
        lastDisplayedCash = engine.money
        refreshShellUI(rebuildTab = true)
    }

    private fun buildTopIdentityBar(): LinearLayout {
        return LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = DesiTheme.rounded(Color.parseColor("#E610231F"), 0, activity)
            setPadding(DesiTheme.dp(activity, 12), DesiTheme.dp(activity, 10), DesiTheme.dp(activity, 12), DesiTheme.dp(activity, 10))
            elevation = DesiTheme.dp(activity, 4).toFloat()

            // Menu button
            val menuBtn = DesiTheme.label(activity, "☰", 20f, DesiTheme.GOLD, bold = true, gravity = Gravity.CENTER).apply {
                background = DesiTheme.rounded(DesiTheme.BG_CARD, 12, activity, strokeColor = DesiTheme.BORDER_SUBTLE)
                isClickable = true
                setOnClickListener {
                    LiveAnimations.bounceTap(this)
                    showTopMenuSheet()
                }
            }
            addView(menuBtn, LinearLayout.LayoutParams(DesiTheme.dp(activity, 38), DesiTheme.dp(activity, 38)))

            // Avatar badge
            val avatar = DesiTheme.label(activity, engine.getMoodEmoji(), 24f, Color.WHITE, gravity = Gravity.CENTER).apply {
                background = DesiTheme.circle(DesiTheme.BG_CARD_ALT, DesiTheme.BG_CARD, activity, strokeColor = DesiTheme.GOLD, strokeDp = 1)
                isClickable = true
                setOnClickListener {
                    LiveAnimations.bounceTap(this)
                    showFullStatsSheet()
                }
            }
            avatarView = avatar
            addView(avatar, LinearLayout.LayoutParams(DesiTheme.dp(activity, 42), DesiTheme.dp(activity, 42)).apply {
                setMargins(DesiTheme.dp(activity, 8), 0, DesiTheme.dp(activity, 8), 0)
            })

            // Name & role
            val infoCol = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                val nm = DesiTheme.label(activity, engine.playerName, 15.5f, DesiTheme.TEXT_PRIMARY, bold = true).apply {
                    maxLines = 1
                }
                nameView = nm
                val sub = DesiTheme.label(activity, "", 11f, DesiTheme.TEXT_SECONDARY).apply {
                    maxLines = 1
                    setPadding(0, DesiTheme.dp(activity, 2), 0, 0)
                }
                roleSubView = sub
                addView(nm)
                addView(sub)
            }
            addView(infoCol, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))

            // Cash + Net Worth Box (tappable to open Net Worth Dashboard)
            val cashCol = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.END
                isClickable = true
                setOnClickListener {
                    LiveAnimations.bounceTap(this)
                    showNetWorthSheet()
                }

                val cv = DesiTheme.label(activity, DesiLifeProfile.formatInr(engine.money.toLong()), 15f, DesiTheme.GOLD, bold = true, gravity = Gravity.END)
                cashValueView = cv
                val nw = DesiTheme.label(activity, "NW ₹0", 10f, DesiTheme.TEXT_SECONDARY, bold = true, gravity = Gravity.END)
                netWorthSubView = nw
                addView(cv)
                addView(nw)
            }
            addView(cashCol, LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                setMargins(DesiTheme.dp(activity, 6), 0, DesiTheme.dp(activity, 6), 0)
            })

            // Dark / Classic BitLife Light Journal Theme Toggle
            val themeBtn = DesiTheme.label(activity, if (engine.isLightFeedTheme()) "🌙" else "☀️", 16f, DesiTheme.GOLD, gravity = Gravity.CENTER).apply {
                background = DesiTheme.rounded(DesiTheme.BG_CARD, 12, activity, strokeColor = DesiTheme.BORDER_SUBTLE)
                isClickable = true
                setOnClickListener {
                    LiveAnimations.bounceTap(this)
                    val light = engine.toggleFeedTheme()
                    text = if (light) "🌙" else "☀️"
                    Toast.makeText(activity, if (light) "Classic BitLife Light Feed" else "Royal Desi Dark Feed", Toast.LENGTH_SHORT).show()
                    if (activeTab == Tab.LIFE) renderActiveTab()
                }
            }
            themeToggleBtn = themeBtn
            addView(themeBtn, LinearLayout.LayoutParams(DesiTheme.dp(activity, 34), DesiTheme.dp(activity, 38)))
        }
    }

    private fun buildLiveStatsStrip(): LinearLayout {
        return LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            background = DesiTheme.rounded(Color.parseColor("#F00E201C"), 0, activity)
            setPadding(DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 7), DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 6))

            val topBorder = View(activity).apply { setBackgroundColor(DesiTheme.BORDER_SUBTLE) }
            addView(topBorder, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, DesiTheme.dp(activity, 1)).apply {
                setMargins(0, 0, 0, DesiTheme.dp(activity, 5))
            })

            val h = AnimatedStatBar(activity, "😊", "Happy", DesiTheme.STAT_HAPPY)
            val hl = AnimatedStatBar(activity, "❤️", "Health", DesiTheme.STAT_HEALTH)
            val sm = AnimatedStatBar(activity, "🧠", "Smarts", DesiTheme.STAT_SMARTS)
            val lk = AnimatedStatBar(activity, "✨", "Looks", DesiTheme.STAT_LOOKS)
            barHappy = h
            barHealth = hl
            barSmarts = sm
            barLooks = lk

            addView(h)
            addView(hl)
            addView(sm)
            addView(lk)

            // Secondary compact live status pills (Fame, Stress, Talent)
            val chipRow = LinearLayout(activity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(0, DesiTheme.dp(activity, 5), 0, DesiTheme.dp(activity, 2))

                val cFame = DesiTheme.pill(activity, "🌟 Fame 0%", DesiTheme.BG_CARD, DesiTheme.GOLD, strokeColor = DesiTheme.BORDER_SUBTLE)
                val cStress = DesiTheme.pill(activity, "🌿 Stress 20%", DesiTheme.BG_CARD, DesiTheme.STAT_STRESS, strokeColor = DesiTheme.BORDER_SUBTLE)
                val cTalent = DesiTheme.pill(activity, "🎯 Balanced", DesiTheme.BG_CARD, DesiTheme.TEXT_SECONDARY, strokeColor = DesiTheme.BORDER_SUBTLE)
                chipFame = cFame
                chipStress = cStress
                chipTalent = cTalent

                addView(cFame, LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                    setMargins(0, 0, DesiTheme.dp(activity, 6), 0)
                })
                addView(cStress, LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                    setMargins(0, 0, DesiTheme.dp(activity, 6), 0)
                })
                addView(cTalent)
            }
            addView(chipRow)
        }
    }

    private fun buildBottomBitLifeDock(): FrameLayout {
        val dockWrapper = FrameLayout(activity).apply {
            clipChildren = false
            clipToPadding = false
        }

        // Dock bar background
        val bar = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = DesiTheme.rounded(DesiTheme.BG_SURFACE, 0, activity)
            setPadding(DesiTheme.dp(activity, 6), DesiTheme.dp(activity, 6), DesiTheme.dp(activity, 6), DesiTheme.dp(activity, 8))
            elevation = DesiTheme.dp(activity, 8).toFloat()
        }

        bar.addView(buildNavTabItem(Tab.LIFE, "📖", "Life"), LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        bar.addView(buildNavTabItem(Tab.CAREER, "💼", "Career"), LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))

        // Spacer for raised center +AGE orb
        bar.addView(View(activity), LinearLayout.LayoutParams(DesiTheme.dp(activity, 86), DesiTheme.dp(activity, 52)))

        bar.addView(buildNavTabItem(Tab.PEOPLE, "❤️", "People"), LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        bar.addView(buildNavTabItem(Tab.EXPLORE, "⚡", "Explore"), LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))

        dockWrapper.addView(bar, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.WRAP_CONTENT,
            Gravity.BOTTOM
        ).apply { topMargin = DesiTheme.dp(activity, 14) })

        // Iconic Raised Pulsing Golden Center "+ AGE" Orb
        val orb = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = DesiTheme.circle(DesiTheme.GOLD, DesiTheme.SAFFRON, activity, strokeColor = Color.WHITE, strokeDp = 2)
            elevation = DesiTheme.dp(activity, 12).toFloat()
            isClickable = true
            isFocusable = true

            val plus = DesiTheme.label(activity, "＋", 22f, DesiTheme.TEXT_DARK, bold = true, gravity = Gravity.CENTER)
            val sub = DesiTheme.label(activity, if (engine.isYearlyAgeMode()) "AGE +1Y" else "AGE +1M", 9.5f, DesiTheme.TEXT_DARK, bold = true, gravity = Gravity.CENTER)
            ageOrbSubtitle = sub
            addView(plus)
            addView(sub)

            setOnClickListener {
                LiveAnimations.bounceTap(this)
                triggerAgeUp(if (engine.isYearlyAgeMode()) 12 else 1)
            }
            setOnLongClickListener {
                LiveAnimations.bounceTap(this)
                val yearly = engine.toggleAgeMode()
                ageOrbSubtitle?.text = if (yearly) "AGE +1Y" else "AGE +1M"
                ageModeChip?.text = if (yearly) "1Y" else "1M"
                Toast.makeText(activity, if (yearly) "Age button set to +1 Year (BitLife mode)" else "Age button set to +1 Month", Toast.LENGTH_SHORT).show()
                true
            }
        }
        val orbSize = DesiTheme.dp(activity, 68)
        dockWrapper.addView(orb, FrameLayout.LayoutParams(orbSize, orbSize, Gravity.TOP or Gravity.CENTER_HORIZONTAL))
        orbPulseAnimator = LiveAnimations.startOrbPulse(orb)

        // Small 1Y / 1M mode toggle pill tucked neatly next to the orb
        val modeChip = DesiTheme.pill(
            activity,
            if (engine.isYearlyAgeMode()) "1Y" else "1M",
            DesiTheme.BG_CARD_ALT,
            DesiTheme.GOLD,
            strokeColor = DesiTheme.BORDER_GOLD
        ).apply {
            elevation = DesiTheme.dp(activity, 13).toFloat()
            isClickable = true
            setOnClickListener {
                LiveAnimations.bounceTap(this)
                val yearly = engine.toggleAgeMode()
                text = if (yearly) "1Y" else "1M"
                ageOrbSubtitle?.text = if (yearly) "AGE +1Y" else "AGE +1M"
                Toast.makeText(activity, if (yearly) "Mode: +1 Year per tap" else "Mode: +1 Month per tap", Toast.LENGTH_SHORT).show()
            }
        }
        ageModeChip = modeChip
        dockWrapper.addView(modeChip, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT,
            FrameLayout.LayoutParams.WRAP_CONTENT,
            Gravity.TOP or Gravity.CENTER_HORIZONTAL
        ).apply {
            leftMargin = DesiTheme.dp(activity, 48)
            topMargin = DesiTheme.dp(activity, 2)
        })

        return dockWrapper
    }

    private fun buildNavTabItem(tab: Tab, emoji: String, title: String): LinearLayout {
        return LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(DesiTheme.dp(activity, 2), DesiTheme.dp(activity, 5), DesiTheme.dp(activity, 2), DesiTheme.dp(activity, 5))
            isClickable = true
            isFocusable = true

            val ico = DesiTheme.label(activity, emoji, 19f, DesiTheme.TEXT_SECONDARY, gravity = Gravity.CENTER)
            val lbl = DesiTheme.label(activity, title, 10.5f, DesiTheme.TEXT_SECONDARY, bold = true, gravity = Gravity.CENTER).apply {
                setPadding(0, DesiTheme.dp(activity, 2), 0, 0)
            }
            addView(ico)
            addView(lbl)
            navTabViews[tab] = ico to lbl

            setOnClickListener {
                LiveAnimations.bounceTap(this)
                selectTab(tab)
            }
        }
    }

    private fun selectTab(tab: Tab) {
        activeTab = tab
        updateNavHighlights()
        renderActiveTab()
    }

    private fun updateNavHighlights() {
        for ((tab, pair) in navTabViews) {
            val selected = tab == activeTab
            pair.first.alpha = if (selected) 1f else 0.58f
            pair.second.setTextColor(if (selected) DesiTheme.GOLD else DesiTheme.TEXT_SECONDARY)
        }
    }

    private fun refreshShellUI(rebuildTab: Boolean) {
        avatarView?.text = engine.getMoodEmoji()
        nameView?.text = "${engine.playerName} (${engine.getFormattedAge()})"
        roleSubView?.text = "${engine.getActiveRoleTag()}  •  ${DesiLifeProfile.getLocationBadge(engine.save, engine.city)}"

        cashValueView?.let { tv ->
            LiveAnimations.animateCashRoll(tv, if (lastDisplayedCash < 0) engine.money else lastDisplayedCash, engine.money)
            lastDisplayedCash = engine.money
        }
        netWorthSubView?.text = "NW ${DesiLifeProfile.formatInr(engine.getNetWorth())}"

        barHappy?.setValue(engine.happiness, animate = true)
        barHealth?.setValue(engine.health, animate = true)
        barSmarts?.setValue(engine.intelligence, animate = true)
        barLooks?.setValue(engine.getLooks(), animate = true)

        chipFame?.text = "🌟 Fame ${engine.getFame()}%"
        chipStress?.text = "🌿 Stress ${engine.getStress()}%"
        chipTalent?.text = "🎯 ${engine.getTalent().displayName.substringBefore(" ")}"

        updateNavHighlights()
        if (rebuildTab) {
            renderActiveTab()
        }
    }

    private fun renderActiveTab() {
        val vp = tabViewport ?: return
        vp.removeAllViews()

        val view = when (activeTab) {
            Tab.LIFE -> buildLifeFeedTab()
            Tab.CAREER -> buildCareerTab()
            Tab.PEOPLE -> buildPeopleTab()
            Tab.EXPLORE -> buildExploreTab()
        }
        vp.addView(view, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ))
        view.alpha = 0f
        view.animate().alpha(1f).setDuration(180L).start()
    }

    // =========================================================================
    // TAB 0: LIFE — ICONIC BITLIFE CHRONOLOGY FEED + CONTEXTUAL SHORTCUTS
    // =========================================================================

    private fun buildLifeFeedTab(): View {
        val light = engine.isLightFeedTheme()
        val wrapper = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            if (light) setBackgroundColor(DesiTheme.FEED_LIGHT_BG)
        }

        // Quick Contextual Action Strip (horizontal pill shortcuts)
        val shortcutRow = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(DesiTheme.dp(activity, 12), DesiTheme.dp(activity, 8), DesiTheme.dp(activity, 12), DesiTheme.dp(activity, 6))
        }

        fun addShortcut(label: String, action: () -> Unit) {
            val chip = DesiTheme.pill(
                activity,
                label,
                if (light) DesiTheme.FEED_LIGHT_CARD else DesiTheme.BG_CARD,
                if (light) DesiTheme.TEXT_DARK else DesiTheme.GOLD,
                strokeColor = if (light) DesiTheme.FEED_LIGHT_BORDER else DesiTheme.BORDER_SUBTLE
            ).apply {
                isClickable = true
                setOnClickListener {
                    LiveAnimations.bounceTap(this)
                    action()
                }
            }
            shortcutRow.addView(chip, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, DesiTheme.dp(activity, 8), 0) })
        }

        if (engine.age >= 5 && !engine.masterCompleted) {
            addShortcut("🎓 Education") { selectTab(Tab.CAREER) }
        }
        addShortcut("🧘 Self-Care") {
            DesiExtrasManager.openMindAndBodyHub(activity, engine) { refreshShellUI(rebuildTab = true) }
        }
        if (engine.age >= 8) {
            addShortcut("🏏 Cricket") {
                DesiExtrasManager.openCricketClub(activity, engine) { refreshShellUI(rebuildTab = true) }
            }
        }
        if (engine.age >= 13) {
            addShortcut("🎬 Creator") { openFameStudio() }
        }
        if (engine.age >= 18) {
            addShortcut("💍 Rishta") { openMatrimonyDrama() }
            addShortcut("✈️ NRI") { openNriEmigration() }
        }

        val hScroll = HorizontalScrollView(activity).apply {
            isHorizontalScrollBarEnabled = false
            addView(shortcutRow)
        }
        wrapper.addView(hScroll, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ))

        // Scrollable BitLife Age-Grouped Journal Stream
        val feedColumn = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(DesiTheme.dp(activity, 12), DesiTheme.dp(activity, 4), DesiTheme.dp(activity, 12), DesiTheme.dp(activity, 20))
        }

        val groups = engine.getGroupedJournal()
        if (groups.isEmpty()) {
            val emptyCard = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                background = DesiTheme.rounded(
                    if (light) DesiTheme.FEED_LIGHT_CARD else DesiTheme.BG_CARD,
                    18, activity,
                    strokeColor = if (light) DesiTheme.FEED_LIGHT_BORDER else DesiTheme.BORDER_SUBTLE
                )
                setPadding(DesiTheme.dp(activity, 18), DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 18), DesiTheme.dp(activity, 20))
                addView(DesiTheme.label(activity, "🇮🇳 Your DesiLife Story Begins", 16f, if (light) DesiTheme.TEXT_DARK else DesiTheme.GOLD, bold = true))
                addView(DesiTheme.label(
                    activity,
                    "Tap the golden ＋ AGE orb below to advance your life, face Indian dilemmas, and shape your destiny!",
                    13.5f,
                    if (light) DesiTheme.FEED_LIGHT_MUTED else DesiTheme.TEXT_SECONDARY
                ).apply { setPadding(0, DesiTheme.dp(activity, 6), 0, 0) })
            }
            feedColumn.addView(emptyCard)
        } else {
            val recentGroups = groups.takeLast(14)
            recentGroups.forEachIndexed { gIdx, (yr, events) ->
                val isLatest = gIdx == recentGroups.lastIndex
                val cardBg = if (light) DesiTheme.FEED_LIGHT_CARD else if (isLatest) DesiTheme.BG_CARD_ALT else DesiTheme.BG_CARD
                val cardBorder = if (isLatest) DesiTheme.GOLD else if (light) DesiTheme.FEED_LIGHT_BORDER else DesiTheme.BORDER_SUBTLE

                val ageBlock = LinearLayout(activity).apply {
                    orientation = LinearLayout.VERTICAL
                    background = DesiTheme.rounded(cardBg, 18, activity, strokeColor = cardBorder)
                    setPadding(DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 12), DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 12))

                    val headerRow = LinearLayout(activity).apply {
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER_VERTICAL
                        val agePill = DesiTheme.pill(
                            activity,
                            "AGE $yr",
                            if (isLatest) DesiTheme.GOLD else DesiTheme.BG_SURFACE,
                            if (isLatest) DesiTheme.TEXT_DARK else DesiTheme.GOLD
                        )
                        addView(agePill)

                        val yrLabel = DesiTheme.label(
                            activity,
                            if (yr == 0) "Birth Year • ${engine.city}" else if (isLatest) "Current Chapter" else "Year $yr",
                            11.5f,
                            if (light) DesiTheme.FEED_LIGHT_MUTED else DesiTheme.TEXT_SECONDARY,
                            bold = isLatest
                        ).apply { setPadding(DesiTheme.dp(activity, 10), 0, 0, 0) }
                        addView(yrLabel)
                    }
                    addView(headerRow, LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { setMargins(0, 0, 0, DesiTheme.dp(activity, 8)) })

                    events.forEachIndexed { eIdx, body ->
                        val line = DesiTheme.label(
                            activity,
                            body,
                            13.5f,
                            if (light) DesiTheme.FEED_LIGHT_TEXT else DesiTheme.TEXT_PRIMARY
                        ).apply {
                            setLineSpacing(3f, 1.12f)
                            setPadding(DesiTheme.dp(activity, 2), DesiTheme.dp(activity, 4), DesiTheme.dp(activity, 2), DesiTheme.dp(activity, 4))
                        }
                        addView(line)
                        if (eIdx < events.lastIndex) {
                            val sep = View(activity).apply {
                                setBackgroundColor(if (light) DesiTheme.FEED_LIGHT_BORDER else Color.parseColor("#24443B"))
                            }
                            addView(sep, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, DesiTheme.dp(activity, 1)).apply {
                                setMargins(0, DesiTheme.dp(activity, 3), 0, DesiTheme.dp(activity, 3))
                            })
                        }
                    }
                }

                feedColumn.addView(ageBlock, LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, 0, 0, DesiTheme.dp(activity, 10)) })

                if (isLatest) {
                    LiveAnimations.staggerSlideIn(ageBlock, 0)
                }
            }
        }

        val scroll = ScrollView(activity).apply {
            isVerticalScrollBarEnabled = false
            addView(feedColumn)
        }
        // Auto-scroll smoothly to the latest age entry just like BitLife!
        scroll.post { scroll.fullScroll(View.FOCUS_DOWN) }

        wrapper.addView(scroll, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            0,
            1f
        ))
        return wrapper
    }

    // =========================================================================
    // TAB 1: CAREER & EDUCATION (NATIVE EDUCATION CARD + ALL CAREER PATHS)
    // =========================================================================

    private fun buildCareerTab(): View {
        val col = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 10), DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 22))
        }

        // Native Interactive Indian Education Card
        col.addView(buildEducationCard(), LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { setMargins(0, 0, 0, DesiTheme.dp(activity, 14)) })

        addSectionHeader(col, "JOBS & GOVERNMENT EXAMS", "Build your Indian career ladder")
        addDirectoryItem(col, 0, "💼", "Career Hub", "Unified view of all career tracks") { bridge.openCareerDashboard() }
        addDirectoryItem(col, 1, "📝", "Government Competitive Exams", "UPSC, KPSC, SSC, Banking & Defence") { bridge.openGovernmentExams() }
        addDirectoryItem(col, 2, "🏛️", "Karnataka & Central Govt Service", "Sarkari departments & promotions") { bridge.openPublicService() }
        addDirectoryItem(col, 3, "🏢", "Private Corporate Careers", "IT, Tech, Consulting & MNC ladder") { bridge.openPrivateCareer() }
        addDirectoryItem(col, 4, "🛠️", "General Employment & Part-Time", "Monthly salaried jobs & experience") { bridge.openGeneralEmployment() }
        addDirectoryItem(col, 5, "🇮🇳", "Indian Politics", "Contest elections & rise to power") { bridge.openPolitics() }

        addSectionHeader(col, "ENTREPRENEURSHIP, FAME & GLOBAL", "Break out of the 9-to-5")
        addDirectoryItem(col, 6, "🚀", "Business & Startups", "Found companies, scale & manage profits") { bridge.openBusiness() }
        addDirectoryItem(col, 7, "🎬", "Fame & Creator Studio", "Instagram, YouTube, brand deals & tours") { openFameStudio() }
        addDirectoryItem(col, 8, "✈️", "NRI & Global Migration", "Work visas, PR abroad & remittances") { openNriEmigration() }
        addDirectoryItem(col, 9, "🏏", "Desi Cricket Club & IPL Trials", "Gully tournaments to pro contracts") {
            DesiExtrasManager.openCricketClub(activity, engine) { refreshShellUI(rebuildTab = true) }
        }

        return ScrollView(activity).apply { addView(col) }
    }

    private fun buildEducationCard(): LinearLayout {
        return LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            background = DesiTheme.rounded(DesiTheme.BG_CARD_ALT, 20, activity, strokeColor = DesiTheme.BORDER_GOLD)
            setPadding(DesiTheme.dp(activity, 16), DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 16), DesiTheme.dp(activity, 14))

            addView(DesiTheme.label(activity, "🎓 ACADEMIC JOURNEY", 13f, DesiTheme.GOLD, bold = true))
            addView(DesiTheme.label(activity, engine.educationStatus, 17f, DesiTheme.TEXT_PRIMARY, bold = true).apply {
                setPadding(0, DesiTheme.dp(activity, 4), 0, DesiTheme.dp(activity, 6))
            })

            when {
                engine.age < 5 -> {
                    addView(DesiTheme.label(activity, "Primary school admission opens at age 5.", 12.5f, DesiTheme.TEXT_SECONDARY))
                }
                engine.schoolType.isEmpty() -> {
                    addView(DesiTheme.label(activity, "Time to enrol in primary school!", 12.5f, DesiTheme.TEXT_SECONDARY).apply {
                        setPadding(0, 0, 0, DesiTheme.dp(activity, 10))
                    })
                    addView(DesiTheme.primaryButton(activity, "🏫 ENROL IN SCHOOL") {
                        DesiTheme.showChoiceSheet(
                            activity,
                            "🏫 Choose School",
                            "Select where your academic journey begins",
                            listOf(
                                DesiDialogChoice("🏫", "Government School", "Free tuition • Strong roots") {
                                    engine.schoolType = "Government School"
                                    engine.educationStatus = "Primary School – Class 1"
                                    engine.applyDelta(logText = "🏫 Enrolled in Government School.")
                                    refreshShellUI(rebuildTab = true)
                                },
                                DesiDialogChoice("🏛️", "Private English Medium School", "Admission ₹5,000 • +5 Smarts") {
                                    engine.schoolType = "Private School"
                                    engine.educationStatus = "Primary School – Class 1"
                                    engine.applyDelta(cashDelta = -minOf(engine.money, 5000), intelDelta = 5, logText = "🏛️ Enrolled in Private School.")
                                    refreshShellUI(rebuildTab = true)
                                }
                            )
                        )
                    })
                }
                !engine.sslcPassed -> {
                    val info = if (engine.age <= 14) "Studying at ${engine.schoolType} • Prep: ${engine.schoolStudyEffort}/100"
                    else "Class 10 SSLC Board Exam runs automatically on your next birthday • Prep: ${engine.schoolStudyEffort}/100"
                    addView(DesiTheme.label(activity, info, 12.5f, DesiTheme.TEXT_SECONDARY).apply {
                        setPadding(0, 0, 0, DesiTheme.dp(activity, 10))
                    })
                    addView(DesiTheme.primaryButton(activity, "📖 STUDY HARD FOR SCHOOL / SSLC") {
                        val res = engine.studyEducation("School")
                        Toast.makeText(activity, res, Toast.LENGTH_SHORT).show()
                        refreshShellUI(rebuildTab = true)
                    })
                }
                !engine.pucPassed -> {
                    if (engine.pucStream.isEmpty()) {
                        addView(DesiTheme.label(activity, "SSLC Passed ✓ — Pick your 2-year PUC stream.", 12.5f, DesiTheme.TEXT_SECONDARY).apply {
                            setPadding(0, 0, 0, DesiTheme.dp(activity, 10))
                        })
                        addView(DesiTheme.primaryButton(activity, "🎓 JOIN PUC STREAM") {
                            val fee = if (engine.family == "Poor") 500 else 3000
                            DesiTheme.showChoiceSheet(
                                activity,
                                "🎓 Pre-University Course (PUC)",
                                "2-year programme • Admission fee: ₹$fee",
                                listOf("Science", "Commerce", "Arts / Humanities").map { stream ->
                                    DesiDialogChoice("📘", "PUC $stream", "2-year board track") {
                                        engine.pucStream = stream
                                        engine.pucStartAge = engine.age
                                        engine.pucStudyEffort = 0
                                        engine.pucStudySessions = 0
                                        engine.educationStatus = "PUC $stream – Year 1"
                                        engine.applyDelta(cashDelta = -minOf(engine.money, fee), logText = "🎓 Joined PUC ($stream stream).")
                                        refreshShellUI(rebuildTab = true)
                                    }
                                }
                            )
                        })
                    } else {
                        val yr = (engine.age - 15).coerceIn(1, 2)
                        addView(DesiTheme.label(activity, "${engine.pucStream} • Year $yr/2 • Prep: ${engine.pucStudyEffort}/100", 12.5f, DesiTheme.TEXT_SECONDARY).apply {
                            setPadding(0, 0, 0, DesiTheme.dp(activity, 10))
                        })
                        addView(DesiTheme.primaryButton(activity, "📖 STUDY HARD FOR PUC") {
                            val res = engine.studyEducation("PUC")
                            Toast.makeText(activity, res, Toast.LENGTH_SHORT).show()
                            refreshShellUI(rebuildTab = true)
                        })
                    }
                }
                !engine.degreeCompleted -> {
                    if (engine.degreeCourse.isEmpty()) {
                        addView(DesiTheme.label(activity, "PUC Completed ✓ — Apply for an Indian college degree.", 12.5f, DesiTheme.TEXT_SECONDARY).apply {
                            setPadding(0, 0, 0, DesiTheme.dp(activity, 10))
                        })
                        addView(DesiTheme.primaryButton(activity, "🏛️ JOIN UNDERGRADUATE COLLEGE") {
                            val courses = listOf(
                                "B.Com – Commerce (3 years)",
                                "B.E. – Engineering (4 years)",
                                "BCA – Computer Applications (3 years)",
                                "BBA – Business Administration (3 years)",
                                "B.Sc – Science (3 years)",
                                "B.A. – Arts (3 years)",
                                "MBBS – Medicine (6 years)",
                                "LLB – Law (3 years)",
                                "B.Arch – Architecture (5 years)"
                            )
                            DesiTheme.showChoiceSheet(
                                activity,
                                "🏛️ Select College Degree",
                                "Admission fee: ₹10,000",
                                courses.map { c ->
                                    DesiDialogChoice("🎓", c, "Duration: ${engine.getDegreeDuration(c)} years") {
                                        engine.degreeCourse = c
                                        engine.degreeStartAge = engine.age
                                        engine.degreeStudyEffort = 0
                                        engine.degreeStudySessions = 0
                                        engine.educationStatus = "$c – Year 1"
                                        engine.applyDelta(cashDelta = -minOf(engine.money, 10000), logText = "🏛️ Enrolled in $c.")
                                        refreshShellUI(rebuildTab = true)
                                    }
                                }
                            )
                        })
                    } else {
                        val dur = engine.getDegreeDuration(engine.degreeCourse)
                        val yr = ((engine.age - engine.degreeStartAge).coerceAtLeast(0) + 1).coerceAtMost(dur)
                        addView(DesiTheme.label(activity, "${engine.degreeCourse} • Year $yr/$dur • Prep: ${engine.degreeStudyEffort}/100", 12.5f, DesiTheme.TEXT_SECONDARY).apply {
                            setPadding(0, 0, 0, DesiTheme.dp(activity, 10))
                        })
                        addView(DesiTheme.primaryButton(activity, "📖 STUDY FOR COLLEGE EXAMS") {
                            val res = engine.studyEducation("Degree")
                            Toast.makeText(activity, res, Toast.LENGTH_SHORT).show()
                            refreshShellUI(rebuildTab = true)
                        })
                    }
                }
                !engine.masterCompleted -> {
                    if (engine.masterCourse.isEmpty()) {
                        addView(DesiTheme.label(activity, "Graduated in ${engine.degreeCourse} ✓", 12.5f, DesiTheme.TEXT_SECONDARY).apply {
                            setPadding(0, 0, 0, DesiTheme.dp(activity, 10))
                        })
                        addView(DesiTheme.secondaryButton(activity, "🏆 APPLY FOR MASTER'S / MBA / PhD") {
                            val pgList = listOf(
                                "MBA – Business Administration",
                                "M.Com – Commerce",
                                "M.Tech – Technology",
                                "MCA – Computer Applications",
                                "M.Sc – Science",
                                "LLM – Law",
                                "PhD – Doctorate"
                            )
                            DesiTheme.showChoiceSheet(
                                activity,
                                "🏆 Postgraduate Admission",
                                "Admission fee: ₹15,000",
                                pgList.map { pg ->
                                    DesiDialogChoice("🏆", pg, "Duration: ${engine.getMasterDuration(pg)} years") {
                                        engine.masterCourse = pg
                                        engine.masterStartAge = engine.age
                                        engine.masterStudyEffort = 0
                                        engine.masterStudySessions = 0
                                        engine.educationStatus = "$pg – Year 1"
                                        engine.applyDelta(cashDelta = -minOf(engine.money, 15000), logText = "🏆 Enrolled in $pg.")
                                        refreshShellUI(rebuildTab = true)
                                    }
                                }
                            )
                        })
                    } else {
                        val dur = engine.getMasterDuration(engine.masterCourse)
                        val yr = ((engine.age - engine.masterStartAge).coerceAtLeast(0) + 1).coerceAtMost(dur)
                        addView(DesiTheme.label(activity, "${engine.masterCourse} • Year $yr/$dur • Prep: ${engine.masterStudyEffort}/100", 12.5f, DesiTheme.TEXT_SECONDARY).apply {
                            setPadding(0, 0, 0, DesiTheme.dp(activity, 10))
                        })
                        addView(DesiTheme.primaryButton(activity, "📖 STUDY FOR POSTGRADUATE") {
                            val res = engine.studyEducation("Master")
                            Toast.makeText(activity, res, Toast.LENGTH_SHORT).show()
                            refreshShellUI(rebuildTab = true)
                        })
                    }
                }
                else -> {
                    addView(DesiTheme.label(activity, "🏆 Completed ${engine.degreeCourse} & ${engine.masterCourse}!", 13f, DesiTheme.STAT_HAPPY, bold = true))
                }
            }
        }
    }

    // =========================================================================
    // TAB 2: PEOPLE — RELATIONSHIPS, PARTNER BOND, CHILDREN & LEGACY
    // =========================================================================

    private fun buildPeopleTab(): View {
        val col = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 10), DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 22))
        }

        // Live Partner & Family Snapshot Card
        val married = engine.save.getBoolean("family_married", false)
        val partner = (engine.save.getString("kt_partner_name", "") ?: "").ifEmpty {
            engine.save.getString("family_spouse_name", "") ?: ""
        }
        val bond = engine.save.getInt("kt_partner_bond", 75)
        val children = LegacyRibbonManager.parseChildren(engine.save)

        val familyCard = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            background = DesiTheme.rounded(DesiTheme.BG_CARD_ALT, 20, activity, strokeColor = DesiTheme.BORDER_GOLD)
            setPadding(DesiTheme.dp(activity, 16), DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 16), DesiTheme.dp(activity, 14))

            addView(DesiTheme.label(activity, "❤️ INNER CIRCLE", 13f, DesiTheme.GOLD, bold = true))
            val partnerStatus = when {
                partner.isNotEmpty() && married -> "💍 Married to $partner"
                partner.isNotEmpty() -> "💕 Dating $partner"
                else -> "Currently Single"
            }
            addView(DesiTheme.label(activity, partnerStatus, 16f, DesiTheme.TEXT_PRIMARY, bold = true).apply {
                setPadding(0, DesiTheme.dp(activity, 5), 0, DesiTheme.dp(activity, 4))
            })

            if (partner.isNotEmpty()) {
                val bondBar = AnimatedStatBar(activity, "💖", "Bond", DesiTheme.STAT_LOOKS)
                addView(bondBar)
                bondBar.setValue(bond, animate = false)
            }

            val childText = if (children.isEmpty()) {
                "Children: None yet"
            } else {
                "Children (${children.size}): " + children.joinToString(", ") { "${it.name} (${it.age})" }
            }
            addView(DesiTheme.label(activity, childText, 12.5f, DesiTheme.TEXT_SECONDARY).apply {
                setPadding(0, DesiTheme.dp(activity, 6), 0, 0)
            })
        }
        col.addView(familyCard, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { setMargins(0, 0, 0, DesiTheme.dp(activity, 14)) })

        addSectionHeader(col, "ROMANCE & FAMILY", "Build bonds, weddings & generations")
        addDirectoryItem(col, 0, "💍", "Romance & Arranged Rishta", "Dating apps, Kundali matches, Indian weddings & drama") { openMatrimonyDrama() }
        addDirectoryItem(col, 1, "👨‍👩‍👧", "Family & Household", "Parents, spouse, children & family legacy") { bridge.openFamily() }
        addDirectoryItem(col, 2, "🤝", "Friends & Social Circle", "Manage friendships & social decisions") { bridge.openRelations() }

        addSectionHeader(col, "GENERATIONAL LEGACY", "Plan your Will & track your bloodline")
        addDirectoryItem(col, 3, "📜", "Last Will & Heirs", "Split estate, choose sole heir or donate to charity") { LegacyRibbonManager.openLegacyHub(activity, engine.save) }
        addDirectoryItem(col, 4, "🏆", "Ribbons & Hall of Fame", "View all completed generations & Indian ribbons") { LegacyRibbonManager.showHallOfFameDialog(activity) }

        return ScrollView(activity).apply { addView(col) }
    }

    // =========================================================================
    // TAB 3: EXPLORE — WEALTH, MIND & BODY, INDIAN EXTRAS & SHADOW WORLD
    // =========================================================================

    private fun buildExploreTab(): View {
        val col = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 10), DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 22))
        }

        addSectionHeader(col, "WEALTH, BANKING & ASSETS", "Grow your ₹ Crorepati empire")
        addDirectoryItem(col, 0, "🏦", "Finance, Banking & Loans", "Savings, FDs, CIBIL score, taxes & insurance") { bridge.openFinance() }
        addDirectoryItem(col, 1, "📈", "Indian Stock Market", "Invest in equities & grow wealth") { bridge.openStockMarket() }
        addDirectoryItem(col, 2, "🏠", "Real Estate & Property", "Buy homes, land & earn rental income") { bridge.openProperty() }
        addDirectoryItem(col, 3, "💰", "Personal Assets & Luxury", "Gold, luxury goods & owned assets") { bridge.openAssets() }
        addDirectoryItem(col, 4, "🚗", "Vehicles & Driving", "Bikes, cars & driving licences") { bridge.openVehicle() }
        addDirectoryItem(col, 5, "📊", "Net Worth Breakdown", "Detailed Indian ₹ balance sheet") { showNetWorthSheet() }

        addSectionHeader(col, "MIND, BODY & DESI SPECIALS", "Boost stats, play cricket & test your luck")
        addDirectoryItem(col, 6, "🧘", "Mind, Body & Self-Care", "Gym, Yoga, Library, Salon, Temple & Movies") {
            DesiExtrasManager.openMindAndBodyHub(activity, engine) { refreshShellUI(rebuildTab = true) }
        }
        addDirectoryItem(col, 7, "🏏", "Desi Cricket Club", "Gully tennis-ball cups & IPL franchise trials") {
            DesiExtrasManager.openCricketClub(activity, engine) { refreshShellUI(rebuildTab = true) }
        }
        addDirectoryItem(col, 8, "🎰", "Desi Bumper Lottery", "State tickets & Diwali ₹1 Crore jackpot") {
            DesiExtrasManager.openDesiLottery(activity, engine) { refreshShellUI(rebuildTab = true) }
        }
        addDirectoryItem(col, 9, "🏥", "Physical Health & Hospital", "Treatments, doctors & checkups") { bridge.openHealth() }
        addDirectoryItem(col, 10, "🧠", "Mental Wellness", "Therapy, stress management & clarity") { bridge.openMentalHealth() }
        addDirectoryItem(col, 11, "🎯", "Lifestyle Activities", "Hobbies, outings & everyday activities") { bridge.openActivities() }

        addSectionHeader(col, "SHADOW WORLD", "High risk, high notoriety")
        addDirectoryItem(col, 12, "⚖️", "Crime & Justice", "Risky choices, police & legal consequences") { bridge.openCrime() }
        addDirectoryItem(col, 13, "♛", "Mafia Empire", "Join a syndicate, build territories & dominate") { bridge.openMafiaEmpire() }

        addSectionHeader(col, "GAME SYSTEM", "Multi-slot saves & statistics")
        addDirectoryItem(col, 14, "💾", "Save / Load Slots (5 Lives)", "Switch between up to 5 saved lives anytime") {
            engine.saveGame()
            SaveSlotManager.openSlotsDialog(activity) {
                bridge.resetCachedManagers()
                engine.loadGame()
                refreshShellUI(rebuildTab = true)
            }
        }
        addDirectoryItem(col, 15, "🌟", "Detailed Life Statistics", "View hidden Karma, Peak Net Worth & Talent") { showFullStatsSheet() }

        return ScrollView(activity).apply { addView(col) }
    }

    private fun addSectionHeader(parent: LinearLayout, title: String, subtitle: String) {
        parent.addView(DesiTheme.label(activity, title, 12.5f, DesiTheme.GOLD, bold = true).apply {
            setPadding(DesiTheme.dp(activity, 2), DesiTheme.dp(activity, 8), 0, DesiTheme.dp(activity, 2))
        })
        parent.addView(DesiTheme.label(activity, subtitle, 11f, DesiTheme.TEXT_SECONDARY).apply {
            setPadding(DesiTheme.dp(activity, 2), 0, 0, DesiTheme.dp(activity, 8))
        })
    }

    private fun addDirectoryItem(
        parent: LinearLayout,
        index: Int,
        emoji: String,
        title: String,
        subtitle: String,
        onClick: () -> Unit
    ) {
        val row = DesiTheme.buildActionRow(activity, emoji, title, subtitle, DesiTheme.BG_CARD, onClick)
        parent.addView(row, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { setMargins(0, 0, 0, DesiTheme.dp(activity, 8)) })
        LiveAnimations.staggerSlideIn(row, index)
    }

    // =========================================================================
    // 4. CORE AGE-UP ENGINE LOOP (LIVE ANIMATIONS + INTERACTIVE SCENARIOS + DEATH)
    // =========================================================================

    private fun triggerAgeUp(monthsToAdvance: Int) {
        val prevCash = engine.money
        val prevAge = engine.age
        var birthdayReached = false
        val examHighlights = mutableListOf<String>()

        repeat(monthsToAdvance) {
            if (engine.age >= 18) {
                bridge.runMonthlyFinanceAndEmployment(engine.age * 12 + engine.ageMonths + 1)
            }
            engine.ageMonths++
            if (engine.ageMonths >= 12) {
                engine.ageMonths = 0
                engine.age++
                birthdayReached = true
                bridge.runAnnualAssetsAndFinance()
                examHighlights.addAll(engine.processAnnualBirthdayInternals())
            }
            engine.saveGame()
        }

        // Always bring player back to Life feed on age-up so they see their story unfold live!
        activeTab = Tab.LIFE
        refreshShellUI(rebuildTab = true)

        val netCashDelta = engine.money - prevCash
        if (netCashDelta != 0) {
            deltaOverlay?.showDelta(com.desilife.app.core.StatDelta(cashDelta = netCashDelta))
        }

        if (birthdayReached) {
            // Check mortality first
            val causeOfDeath = engine.checkDeath()
            if (causeOfDeath != null) {
                LegacyRibbonManager.showDeathAndLegacyScreen(
                    activity,
                    engine.save,
                    engine.playerName,
                    engine.age,
                    engine.money,
                    engine.intelligence,
                    causeOfDeath,
                    object : LegacyRibbonManager.LegacyCallbacks {
                        override fun onResetAllGamePrefs() {
                            bridge.resetCachedManagers()
                            engine.resetAllGamePrefs()
                        }

                        override fun onStartNextGeneration(
                            childName: String,
                            childAge: Int,
                            inheritedCash: Int,
                            newIntelligence: Int,
                            nextGeneration: Int,
                            inheritedTalent: SpecialTalent,
                            parentName: String
                        ) {
                            engine.startNextGeneration(
                                childName, childAge, inheritedCash,
                                newIntelligence, nextGeneration, inheritedTalent, parentName
                            )
                            lastDisplayedCash = engine.money
                            openShell(Tab.LIFE)
                            burstView?.triggerBurst()
                        }

                        override fun onStartFreshLife() {
                            showCharacterCreator()
                        }
                    }
                )
                return
            }

            // Celebrate milestone birthdays with confetti!
            if (engine.age == 18 || engine.age == 21 || engine.age == 50 || engine.age % 10 == 0 || examHighlights.isNotEmpty()) {
                burstView?.triggerBurst()
            }

            if (examHighlights.isNotEmpty()) {
                DesiTheme.showInfoSheet(
                    activity,
                    "🎓 Academic Results — Age ${engine.age}",
                    examHighlights.joinToString("\n\n")
                ) {
                    runPostBirthdayEvents()
                }
            } else {
                runPostBirthdayEvents()
            }
        } else {
            // Monthly advance: trigger an interactive Indian scenario occasionally
            if (engine.age >= 5 && (engine.ageMonths % 3 == 0)) {
                triggerInteractiveScenario()
            } else if (prevAge == engine.age) {
                deltaOverlay?.showDelta(com.desilife.app.core.StatDelta(highlightText = engine.getFormattedAge()))
            }
        }
    }

    private fun runPostBirthdayEvents() {
        bridge.runAnnualHealthAndMentalCheck {
            refreshShellUI(rebuildTab = true)
            triggerInteractiveScenario()
        }
    }

    private fun triggerInteractiveScenario() {
        val scenario = IndianScenarioEngine.pickScenarioForAge(engine)
        if (scenario != null) {
            DesiTheme.showScenarioModal(activity, engine, scenario) { outcome ->
                refreshShellUI(rebuildTab = true)
                Toast.makeText(activity, outcome, Toast.LENGTH_LONG).show()
            }
        }
    }

    // =========================================================================
    // 5. KOTLIN ENGINE MODULE LAUNCHERS & SHEETS
    // =========================================================================

    private fun openFameStudio() {
        FameCreatorManager.openCreatorStudio(
            activity, engine.save, engine.age, engine.money, engine.happiness
        ) { newMoney, newHappiness, eventText ->
            engine.applyExternalDelta(newMoney, engine.health, newHappiness, null, "🎬 $eventText")
            refreshShellUI(rebuildTab = true)
        }
    }

    private fun openNriEmigration() {
        NriEmigrationManager.openNriHub(
            activity, engine.save, engine.age, engine.money, engine.intelligence, engine.happiness, engine.degreeCompleted
        ) { newMoney, newHappiness, eventText ->
            engine.applyExternalDelta(newMoney, engine.health, newHappiness, null, "✈️ $eventText")
            refreshShellUI(rebuildTab = true)
        }
    }

    private fun openMatrimonyDrama() {
        MatrimonyDramaManager.openRomanceHub(
            activity, engine.save, engine.age, engine.gender, engine.money, engine.happiness
        ) { newMoney, newHappiness, eventText ->
            engine.applyExternalDelta(newMoney, engine.health, newHappiness, null, "💍 $eventText")
            refreshShellUI(rebuildTab = true)
        }
    }

    private fun showTopMenuSheet() {
        DesiTheme.showChoiceSheet(
            activity,
            "🇮🇳 DESILIFE MENU",
            "${engine.playerName} • Age ${engine.getFormattedAge()} • Gen #${engine.getGeneration()}",
            listOf(
                DesiDialogChoice("💾", "Save / Load Slots (5 Lives)", "Backup or switch between saved lives") {
                    engine.saveGame()
                    SaveSlotManager.openSlotsDialog(activity) {
                        bridge.resetCachedManagers()
                        engine.loadGame()
                        refreshShellUI(rebuildTab = true)
                    }
                },
                DesiDialogChoice("📜", "Last Will & Heirs", "Configure inheritance & view children") {
                    LegacyRibbonManager.openLegacyHub(activity, engine.save)
                },
                DesiDialogChoice("🏆", "Ribbons & Hall of Fame", "See unlocked Indian life ribbons") {
                    LegacyRibbonManager.showHallOfFameDialog(activity)
                },
                DesiDialogChoice("📊", "Net Worth Balance Sheet", "All assets, investments & liabilities") {
                    showNetWorthSheet()
                },
                DesiDialogChoice("🌟", "Full Character Statistics", "Hidden Karma, Talent & lifetime totals") {
                    showFullStatsSheet()
                },
                DesiDialogChoice("✨", "Start New Life", "Create a brand-new character") {
                    showCharacterCreator()
                },
                DesiDialogChoice("🏠", "Title Screen", "Return to animated home screen") {
                    engine.saveGame()
                    showHomeScreen()
                }
            )
        )
    }

    private fun showFullStatsSheet() {
        val summary = DesiLifeProfile.buildDetailedStatsSummary(
            activity,
            engine.save,
            engine.playerName,
            engine.getFormattedAge(),
            engine.health,
            engine.happiness,
            engine.intelligence,
            engine.money,
            engine.educationStatus,
            engine.getEventCount()
        )
        DesiTheme.showInfoSheet(activity, "🌟 Character Profile & Hidden Stats", summary)
    }

    private fun showNetWorthSheet() {
        val cash = engine.money.coerceAtLeast(0).toLong()
        val bankPrefs = activity.getSharedPreferences("desilife_bank_data", Activity.MODE_PRIVATE)
        val bank = bankPrefs.getLong("savings", 0L).coerceAtLeast(0L) +
            bankPrefs.getLong("current", 0L).coerceAtLeast(0L) +
            bankPrefs.getLong("fd_principal", 0L).coerceAtLeast(0L) +
            bankPrefs.getLong("rd_balance", 0L).coerceAtLeast(0L)

        val invPrefs = activity.getSharedPreferences("desilife_investment_data", Activity.MODE_PRIVATE)
        var inv = 0L
        for (i in 0 until invPrefs.getInt("investment_count", 0)) {
            inv += invPrefs.getLong("investment_value_$i", 0L).coerceAtLeast(0L)
        }

        var props = 0L
        for (i in 0 until engine.save.getInt("property_count", 0)) {
            props += engine.save.getInt("property_${i}_value", 0).coerceAtLeast(0).toLong()
        }

        var biz = 0L
        for (i in 0 until engine.save.getInt("business_count", 0)) {
            val fields = (engine.save.getString("business_$i", "") ?: "").split("|")
            if (fields.size > 6) biz += (fields[6].toLongOrNull() ?: 0L).coerceAtLeast(0L)
        }

        val personal = engine.save.getInt("houseValue", 0).coerceAtLeast(0).toLong() +
            engine.save.getInt("vehicleValue", 0).coerceAtLeast(0).toLong()

        val loanPrefs = activity.getSharedPreferences("desilife_loan_data", Activity.MODE_PRIVATE)
        val debt = engine.save.getInt("loanDebt", 0).coerceAtLeast(0).toLong() +
            engine.save.getInt("business_loan", 0).coerceAtLeast(0).toLong() +
            loanPrefs.getLong("outstanding", 0L).coerceAtLeast(0L)

        val totalAssets = cash + bank + inv + props + biz + personal
        val netWorth = totalAssets - debt
        val inr = NumberFormat.getCurrencyInstance(Locale("en", "IN"))

        val report = buildString {
            append("ASSETS\n")
            append("• Cash on Hand: ${inr.format(cash)}\n")
            append("• Bank Balances & FDs: ${inr.format(bank)}\n")
            append("• Investments & Stocks: ${inr.format(inv)}\n")
            append("• Properties: ${inr.format(props)}\n")
            append("• Businesses: ${inr.format(biz)}\n")
            append("• House & Vehicles: ${inr.format(personal)}\n")
            append("Total Assets: ${inr.format(totalAssets)}\n\n")
            append("LIABILITIES\n")
            append("• Outstanding Loans: ${inr.format(debt)}\n\n")
            append("NET WORTH: ${inr.format(netWorth)}")
        }
        DesiTheme.showInfoSheet(activity, "📊 Net Worth Dashboard", report)
    }
}
