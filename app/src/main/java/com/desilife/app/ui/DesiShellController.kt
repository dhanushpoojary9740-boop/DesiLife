package com.desilife.app.ui

import android.animation.AnimatorSet
import android.app.Activity
import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import com.desilife.app.LegacyManagerBridge
import com.desilife.app.MainActivity
import com.desilife.app.core.DesiArmedForces
import com.desilife.app.core.DesiAstrologyHub
import com.desilife.app.core.DesiFashionRunway
import com.desilife.app.core.DesiGodMode
import com.desilife.app.core.DesiCivicMovements
import com.desilife.app.core.DesiJobsDirectory
import com.desilife.app.core.DesiHospitalSurgeon
import com.desilife.app.core.DesiMysticAcademy
import com.desilife.app.core.DesiRhythmConcert
import com.desilife.app.core.DesiCruiseCaptain
import com.desilife.app.core.DesiCustomPeople
import com.desilife.app.core.DesiNightLord
import com.desilife.app.core.DesiRoyalDynasty
import com.desilife.app.core.DesiProSportsLeagues
import com.desilife.app.core.DesiUnderworldJobs
import com.desilife.app.core.DesiBankingVault
import com.desilife.app.core.DesiEsportsArena
import com.desilife.app.core.DesiSocialCircle
import com.desilife.app.core.DesiFighterMode
import com.desilife.app.core.DesiFilmProductionStudio
import com.desilife.app.core.DesiWildlifeSanctuary
import com.desilife.app.core.DesiCyberOps
import com.desilife.app.core.DesiMusicProducer
import com.desilife.app.core.DesiOutdoorsHub
import com.desilife.app.core.DesiYogaAshram
import com.desilife.app.core.DesiSpaceAgency
import com.desilife.app.core.DesiSpyAgency
import com.desilife.app.core.DesiDestinyWheel
import com.desilife.app.core.DesiLandlordEmpire
import com.desilife.app.core.DesiPhilanthropyTrust
import com.desilife.app.core.DesiSyndicateEmpire
import com.desilife.app.core.DesiBlackMarket
import com.desilife.app.core.DesiBusinessFranchise
import com.desilife.app.core.DesiDrivingAcademy
import com.desilife.app.core.DesiFamilyStudio
import com.desilife.app.core.DesiFestivalCalendar
import com.desilife.app.core.DesiCareerSuite
import com.desilife.app.core.DesiGoaCasino
import com.desilife.app.core.DesiPodcastEmpire
import com.desilife.app.core.DesiWealthTerminal
import com.desilife.app.core.DesiWorldSync
import com.desilife.app.core.DesiChallengesManager
import com.desilife.app.core.DesiElectionArena
import com.desilife.app.core.DesiPrisonArena
import com.desilife.app.core.DesiCinemaStudio
import com.desilife.app.core.DesiStartupTank
import com.desilife.app.core.DesiCricketCareer
import com.desilife.app.core.DesiEconomyNewsEngine
import com.desilife.app.core.DesiTravelAndFestivals
import com.desilife.app.core.DesiEngine
import com.desilife.app.core.DesiExtrasManager
import com.desilife.app.core.DesiLuxuryGarage
import com.desilife.app.core.DesiRealismManager
import com.desilife.app.core.DesiSocialFeed
import com.desilife.app.core.DesiTimeMachine
import com.desilife.app.core.IndianScenarioEngine
import com.desilife.app.core.StatDelta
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
    private var careerFilter: String = "ALL"
    private var exploreFilter: String = "ALL"
    private var isInShell: Boolean = false
    private var isOnHomeOrCreate: Boolean = false
    private var deathModalShown: Boolean = false

    // Live UI & Animation references
    private var backdropView: LiveBackdropView? = null
    private var newsTickerView: LiveNewsTickerView? = null
    private var bannerOverlay: DesiBannerOverlay? = null
    private var burstView: CelebrationBurstView? = null
    private var ageFlashOverlay: AgeUpFlashOverlay? = null
    private var deltaOverlay: FloatingDeltaOverlay? = null
    private var coinFountainOverlay: CoinFountainOverlay? = null
    private var touchSparkOverlay: TouchSparkOverlay? = null
    private var timeWarpOverlay: TimeWarpOverlay? = null
    private var ecgView: LiveEcgHeartbeatView? = null
    private var livingOrbView: LivingAgeOrbView? = null
    private var slidingTabIndicator: View? = null
    private var navBarContainer: LinearLayout? = null
    private val navTabContainers = mutableMapOf<Tab, LinearLayout>()
    private var orbPulseAnimator: AnimatorSet? = null

    private var tabViewport: FrameLayout? = null
    private var cashValueView: TextView? = null
    private var netWorthSubView: TextView? = null
    private var avatarView: LiveAvatarPortraitView? = null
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
    private var chipSeasonEcon: TextView? = null

    private val navTabViews = mutableMapOf<Tab, Pair<TextView, TextView>>()
    private var lastDisplayedCash: Int = -1

    fun onCreate() {
        DesiTheme.loadSavedPalette(activity)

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

        DesiSoundFX.enabled = engine.isSoundEnabled()
        DesiPremiumFx.ultraFxEnabled = activity.getSharedPreferences(
            DesiLifeProfile.PERMANENT_PREFS, Activity.MODE_PRIVATE
        ).getBoolean("ui_ultra_fx", true)

        engine.onDeltaEvent = { delta ->
            deltaOverlay?.showDelta(delta)
            if (delta.cashDelta >= 5_000) {
                val intensity = when {
                    delta.cashDelta >= 5_00_000 -> 26
                    delta.cashDelta >= 50_000 -> 18
                    else -> 12
                }
                coinFountainOverlay?.triggerShower(intensity)
                DesiSoundFX.coin()
            }
        }

        engine.onCelebration = { bannerTitle ->
            burstView?.triggerBurst()
            LiveAnimations.hapticCelebrate(burstView)
            DesiSoundFX.celebrate()
            bannerOverlay?.showBanner("🎉 $bannerTitle", DesiTheme.GOLD)
        }

        engine.onFatalHealthZero = {
            if (isInShell && !deathModalShown) {
                triggerDeathAndLegacy("Sudden medical collapse")
            }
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

    fun onScreenTouch(rawX: Float, rawY: Float) {
        touchSparkOverlay?.spawnAtRaw(rawX, rawY)
    }

    fun onDestroy() {
        orbPulseAnimator?.cancel()
        backdropView?.stopAnimation()
        DesiPremiumFx.clearAllBlur()
        DesiSoundFX.release()
    }

    fun handleBackPress(): Boolean {
        if (!isInShell && !isOnHomeOrCreate && engine.hasSavedLife()) {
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

    private fun showBanner(message: String, color: Int = DesiTheme.GOLD) {
        bannerOverlay?.showBanner(message, color)
    }

    private fun setShellView(view: View) {
        if (activity is MainActivity) {
            activity.setShellContentView(view)
        } else {
            activity.setContentView(view)
        }
        configureSystemBars()
        view.post {
            runCatching { view.requestApplyInsets() }
        }
    }

    private fun configureSystemBars() {
        runCatching {
            val window = activity.window ?: return
            val decor = window.decorView
            if (Build.VERSION.SDK_INT >= 30) {
                window.setDecorFitsSystemWindows(false)
                // Always access insetsController after DecorView is attached to avoid PhoneWindow NPE
                decor.post {
                    runCatching {
                        window.insetsController?.setSystemBarsAppearance(
                            0,
                            WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS or
                                WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
                        )
                    }
                }
            } else {
                @Suppress("DEPRECATION")
                run {
                    window.statusBarColor = DesiTheme.BG_DEEP
                    window.navigationBarColor = DesiTheme.BG_SURFACE
                    if (Build.VERSION.SDK_INT >= 23) {
                        var flags = decor.systemUiVisibility
                        flags = flags and View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR.inv()
                        decor.systemUiVisibility = flags
                    }
                }
            }
        }
    }

    private fun extractSafeInsets(insets: WindowInsets?, includeIme: Boolean): IntArray {
        if (insets == null) return intArrayOf(0, 0, 0, 0)
        return if (Build.VERSION.SDK_INT >= 30) {
            var mask = WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout()
            if (includeIme) mask = mask or WindowInsets.Type.ime()
            val safe = insets.getInsets(mask)
            intArrayOf(safe.left, safe.top, safe.right, safe.bottom)
        } else {
            @Suppress("DEPRECATION")
            intArrayOf(
                insets.systemWindowInsetLeft,
                insets.systemWindowInsetTop,
                insets.systemWindowInsetRight,
                insets.systemWindowInsetBottom
            )
        }
    }

    private fun bindSafeSystemInsets(
        hostRoot: View,
        targets: List<View>,
        includeIme: Boolean = false
    ) {
        val basePaddings = targets.map {
            intArrayOf(it.paddingLeft, it.paddingTop, it.paddingRight, it.paddingBottom)
        }

        fun applyInsetsNow(insets: WindowInsets?) {
            val safe = extractSafeInsets(insets, includeIme)
            targets.forEachIndexed { idx, target ->
                val b = basePaddings[idx]
                target.setPadding(
                    b[0] + safe[0],
                    b[1] + safe[1],
                    b[2] + safe[2],
                    b[3] + safe[3]
                )
            }
        }

        hostRoot.setOnApplyWindowInsetsListener { _, insets ->
            runCatching { applyInsetsNow(insets) }
            insets
        }

        // Immediate fallback for devices where insets arrived before listener attachment
        hostRoot.post {
            runCatching {
                val rootInsets = hostRoot.rootWindowInsets ?: activity.window?.decorView?.rootWindowInsets
                if (rootInsets != null) {
                    applyInsetsNow(rootInsets)
                }
            }
        }
    }

    // =========================================================================
    // 1. REBUILT ANIMATED TITLE SCREEN WITH LIVE SCORE RING
    // =========================================================================

    private fun showHomeScreen() {
        isInShell = false
        isOnHomeOrCreate = true
        orbPulseAnimator?.cancel()
        DesiPremiumFx.attachBlurTarget(null)

        val rootFrame = FrameLayout(activity)
        val bg = LiveBackdropView(activity).apply {
            setSeason(engine.getSeason())
        }
        backdropView = bg
        rootFrame.addView(bg, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ))

        val content = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(DesiTheme.dp(activity, 22), DesiTheme.dp(activity, 40), DesiTheme.dp(activity, 22), DesiTheme.dp(activity, 28))
        }

        val crest = DesiTheme.label(activity, "🇮🇳", 50f, Color.WHITE, gravity = Gravity.CENTER).apply {
            background = DesiTheme.circle(DesiTheme.BG_CARD_ALT, DesiTheme.BG_SURFACE, activity, strokeColor = DesiTheme.GOLD, strokeDp = 2)
            elevation = DesiTheme.dp(activity, 6).toFloat()
        }
        content.addView(crest, LinearLayout.LayoutParams(DesiTheme.dp(activity, 88), DesiTheme.dp(activity, 88)))
        LiveAnimations.popIn(crest)

        val title = DesiTheme.label(activity, "DESILIFE", 36f, DesiTheme.GOLD, bold = true, gravity = Gravity.CENTER).apply {
            letterSpacing = 0.08f
            setPadding(0, DesiTheme.dp(activity, 14), 0, DesiTheme.dp(activity, 4))
        }
        content.addView(title)

        content.addView(
            DesiTheme.pill(activity, "APNI ZINDAGI  •  APNE FAISLE", DesiTheme.BG_CARD, DesiTheme.GOLD, strokeColor = DesiTheme.BORDER_SUBTLE),
            LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                setMargins(0, DesiTheme.dp(activity, 6), 0, DesiTheme.dp(activity, 16))
            }
        )

        val subtitle = DesiTheme.label(
            activity,
            "Live Indian seasons, Dalal Street economy cycles, Super-Over cricket, NRI visas, pets, gold lockers & generational legacies.",
            13f,
            DesiTheme.TEXT_SECONDARY,
            gravity = Gravity.CENTER
        ).apply {
            setLineSpacing(4f, 1.15f)
            setPadding(DesiTheme.dp(activity, 8), 0, DesiTheme.dp(activity, 8), DesiTheme.dp(activity, 20))
        }
        content.addView(subtitle)

        if (engine.hasSavedLife()) {
            engine.loadGame()
            bg.setSeason(engine.getSeason())
            val previewCard = LinearLayout(activity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                background = DesiTheme.rounded(DesiTheme.BG_CARD, 20, activity, strokeColor = DesiTheme.BORDER_GOLD)
                setPadding(DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 12), DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 12))
                isClickable = true
                setOnClickListener {
                    LiveAnimations.bounceTap(this)
                    openShell(Tab.LIFE)
                }

                val ring = RadialScoreRingView(activity).apply {
                    setScore(engine.getLifeScore(), "SCORE")
                }
                addView(ring, LinearLayout.LayoutParams(DesiTheme.dp(activity, 60), DesiTheme.dp(activity, 60)))

                val info = LinearLayout(activity).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(DesiTheme.dp(activity, 12), 0, DesiTheme.dp(activity, 8), 0)
                    addView(DesiTheme.label(activity, "CONTINUE: ${engine.playerName}", 14.5f, DesiTheme.GOLD, bold = true))
                    addView(DesiTheme.label(
                        activity,
                        "Age ${engine.getFormattedAge()} • Gen #${engine.getGeneration()} • ${DesiLifeProfile.formatInr(engine.money.toLong())}",
                        11.5f,
                        DesiTheme.TEXT_SECONDARY
                    ).apply { setPadding(0, DesiTheme.dp(activity, 3), 0, 0) })
                    addView(DesiTheme.label(activity, engine.getLifeRankTitle(), 11f, DesiTheme.STAT_HAPPY, bold = true).apply {
                        setPadding(0, DesiTheme.dp(activity, 2), 0, 0)
                    })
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
        ).apply { setMargins(0, 0, 0, DesiTheme.dp(activity, 20)) })
        LiveAnimations.staggerSlideIn(ribbonsBtn, 4)

        content.addView(DesiTheme.label(activity, "DESILIFE v13.0 • NIGHT-LORD, OCEAN CAPTAIN & 168K+ SCENARIOS", 11f, DesiTheme.TEXT_SECONDARY, bold = true, gravity = Gravity.CENTER))

        val scroll = ScrollView(activity).apply {
            isFillViewport = true
            clipToPadding = false
            addView(content)
        }
        rootFrame.addView(scroll, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ))
        bindSafeSystemInsets(rootFrame, listOf(scroll), includeIme = false)
        setShellView(rootFrame)
    }

    // =========================================================================
    // 2. CHARACTER CREATOR WITH RANDOMISER
    // =========================================================================

    private fun showCharacterCreator() {
        isInShell = false
        isOnHomeOrCreate = true
        DesiPremiumFx.attachBlurTarget(null)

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
            showBanner("🇮🇳 Welcome to the world, ${engine.playerName}!", DesiTheme.GOLD)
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
            clipToPadding = false
            addView(content)
        }
        rootFrame.addView(scroll, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ))
        bindSafeSystemInsets(rootFrame, listOf(scroll), includeIme = true)
        setShellView(rootFrame)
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
    // 3. MAIN BITLIFE × DESILIFE SHELL (TOP BAR + LIVE TICKER + 4 TABS + STATS + AGE ORB)
    // =========================================================================

    private fun openShell(initialTab: Tab) {
        activeTab = initialTab
        isInShell = true
        isOnHomeOrCreate = false
        deathModalShown = false
        navTabViews.clear()
        navTabContainers.clear()
        orbPulseAnimator?.cancel()

        val rootFrame = FrameLayout(activity)

        // Layer 0: Season & Weather-Reactive Live Backdrop
        val bg = LiveBackdropView(activity).apply {
            setSeason(engine.getSeason())
        }
        backdropView = bg
        rootFrame.addView(bg, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ))

        // Layer 1: Blur-capable Vertical BitLife Architecture (padded cleanly for status bar, camera cutout & nav bar)
        val column = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
        }
        DesiPremiumFx.attachBlurTarget(column)

        column.addView(buildTopIdentityBar(), LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ))

        // Live Breaking Desi News Ticker Bar
        val ticker = LiveNewsTickerView(activity) {
            showEconomyPulseSheet()
        }
        newsTickerView = ticker
        column.addView(ticker, LinearLayout.LayoutParams(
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

        // Layer 3: Sliding Glassmorphism Top Banner Overlay
        val banner = DesiBannerOverlay(activity)
        bannerOverlay = banner
        rootFrame.addView(banner, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ))

        // Layer 4: Golden Age-Up Ripple Flash Overlay
        val ageFlash = AgeUpFlashOverlay(activity)
        ageFlashOverlay = ageFlash
        rootFrame.addView(ageFlash, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ))

        // Layer 5: Physics Spinning Golden ₹ Coin Fountain Overlay
        val coins = CoinFountainOverlay(activity)
        coinFountainOverlay = coins
        rootFrame.addView(coins, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ))

        // Layer 6: Confetti Celebration Burst Overlay
        val burst = CelebrationBurstView(activity)
        burstView = burst
        rootFrame.addView(burst, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ))

        // Layer 7: 60fps Reverse-Clock Time Machine Vortex Overlay
        val warp = TimeWarpOverlay(activity)
        timeWarpOverlay = warp
        rootFrame.addView(warp, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ))

        // Layer 8: Global Stardust Touch Ripple Overlay
        val touchSparks = TouchSparkOverlay(activity)
        touchSparkOverlay = touchSparks
        rootFrame.addView(touchSparks, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ))

        bindSafeSystemInsets(rootFrame, listOf(column, banner), includeIme = false)
        setShellView(rootFrame)
        lastDisplayedCash = engine.money
        refreshShellUI(rebuildTab = true)
    }

    private fun buildTopIdentityBar(): LinearLayout {
        return LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = DesiTheme.rounded(Color.parseColor("#EC10231F"), 0, activity)
            setPadding(DesiTheme.dp(activity, 12), DesiTheme.dp(activity, 9), DesiTheme.dp(activity, 12), DesiTheme.dp(activity, 9))
            elevation = DesiTheme.dp(activity, 4).toFloat()

            val menuBtn = DesiTheme.label(activity, "☰", 20f, DesiTheme.GOLD, bold = true, gravity = Gravity.CENTER).apply {
                background = DesiTheme.rounded(DesiTheme.BG_CARD, 12, activity, strokeColor = DesiTheme.BORDER_SUBTLE)
                isClickable = true
                setOnClickListener {
                    LiveAnimations.bounceTap(this)
                    showTopMenuSheet()
                }
            }
            addView(menuBtn, LinearLayout.LayoutParams(DesiTheme.dp(activity, 36), DesiTheme.dp(activity, 36)))

            val avatar = LiveAvatarPortraitView(activity).apply {
                updatePortrait(engine.getMoodEmoji(), engine.getLifeScore(), engine.health, engine.getStress(), engine.getFame())
                setOnClickListener {
                    LiveAnimations.bounceTap(this)
                    showFullStatsSheet()
                }
            }
            avatarView = avatar
            addView(avatar, LinearLayout.LayoutParams(DesiTheme.dp(activity, 46), DesiTheme.dp(activity, 46)).apply {
                setMargins(DesiTheme.dp(activity, 6), 0, DesiTheme.dp(activity, 6), 0)
            })

            val infoCol = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                val nm = DesiTheme.label(activity, engine.playerName, 15f, DesiTheme.TEXT_PRIMARY, bold = true).apply {
                    maxLines = 1
                }
                nameView = nm
                val sub = DesiTheme.label(activity, "", 10.5f, DesiTheme.TEXT_SECONDARY).apply {
                    maxLines = 1
                    setPadding(0, DesiTheme.dp(activity, 2), 0, 0)
                }
                roleSubView = sub
                addView(nm)
                addView(sub)
            }
            addView(infoCol, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))

            val cashCol = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.END
                isClickable = true
                setOnClickListener {
                    LiveAnimations.bounceTap(this)
                    showNetWorthSheet()
                }

                val cv = DesiTheme.label(activity, DesiLifeProfile.formatInr(engine.money.toLong()), 14.5f, DesiTheme.GOLD, bold = true, gravity = Gravity.END)
                cashValueView = cv
                val nw = DesiTheme.label(activity, "NW ₹0", 10f, DesiTheme.TEXT_SECONDARY, bold = true, gravity = Gravity.END)
                netWorthSubView = nw
                addView(cv)
                addView(nw)
            }
            addView(cashCol, LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                setMargins(DesiTheme.dp(activity, 6), 0, DesiTheme.dp(activity, 6), 0)
            })

            val themeBtn = DesiTheme.label(activity, if (engine.isLightFeedTheme()) "🌙" else "☀️", 15.5f, DesiTheme.GOLD, gravity = Gravity.CENTER).apply {
                background = DesiTheme.rounded(DesiTheme.BG_CARD, 12, activity, strokeColor = DesiTheme.BORDER_SUBTLE)
                isClickable = true
                setOnClickListener {
                    LiveAnimations.bounceTap(this)
                    val light = engine.toggleFeedTheme()
                    text = if (light) "🌙" else "☀️"
                    showBanner(if (light) "☀️ Classic BitLife Light Feed" else "🌙 Royal Desi Dark Feed")
                    if (activeTab == Tab.LIFE) renderActiveTab()
                }
            }
            themeToggleBtn = themeBtn
            addView(themeBtn, LinearLayout.LayoutParams(DesiTheme.dp(activity, 34), DesiTheme.dp(activity, 36)))
        }
    }

    private fun buildLiveStatsStrip(): LinearLayout {
        return LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            background = DesiTheme.rounded(Color.parseColor("#F00E201C"), 0, activity)
            setPadding(DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 6), DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 5))

            val topBorder = View(activity).apply { setBackgroundColor(DesiTheme.BORDER_SUBTLE) }
            addView(topBorder, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, DesiTheme.dp(activity, 1)).apply {
                setMargins(0, 0, 0, DesiTheme.dp(activity, 4))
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

            val chipRow = LinearLayout(activity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(0, DesiTheme.dp(activity, 4), 0, DesiTheme.dp(activity, 2))

                val cFame = DesiTheme.pill(activity, "🌟 Fame 0%", DesiTheme.BG_CARD, DesiTheme.GOLD, strokeColor = DesiTheme.BORDER_SUBTLE)
                val cStress = DesiTheme.pill(activity, "🌿 Stress 20%", DesiTheme.BG_CARD, DesiTheme.STAT_STRESS, strokeColor = DesiTheme.BORDER_SUBTLE).apply {
                    isClickable = true
                    setOnClickListener {
                        LiveAnimations.bounceTap(this)
                        bridge.openMentalHealth()
                    }
                }
                val cSeason = DesiTheme.pill(activity, "☀️ Summer • 📈", DesiTheme.BG_CARD, DesiTheme.TEXT_PRIMARY, strokeColor = DesiTheme.BORDER_SUBTLE).apply {
                    isClickable = true
                    setOnClickListener {
                        LiveAnimations.bounceTap(this)
                        showEconomyPulseSheet()
                    }
                }
                chipFame = cFame
                chipStress = cStress
                chipSeasonEcon = cSeason

                addView(cFame, LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                    setMargins(0, 0, DesiTheme.dp(activity, 6), 0)
                })
                addView(cStress, LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                    setMargins(0, 0, DesiTheme.dp(activity, 6), 0)
                })
                addView(cSeason, LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                    setMargins(0, 0, DesiTheme.dp(activity, 6), 0)
                })

                val ecg = LiveEcgHeartbeatView(activity).apply {
                    updateVitals(engine.health, engine.getStress())
                    isClickable = true
                    setOnClickListener {
                        LiveAnimations.bounceTap(this)
                        bridge.openHealth()
                    }
                }
                ecgView = ecg
                addView(ecg, LinearLayout.LayoutParams(0, DesiTheme.dp(activity, 24), 1f))
            }
            addView(chipRow)
        }
    }

    private fun buildBottomBitLifeDock(): FrameLayout {
        val dockWrapper = FrameLayout(activity).apply {
            clipChildren = false
            clipToPadding = false
        }

        val barFrame = FrameLayout(activity).apply {
            background = DesiPremiumFx.glassCardDrawable(activity, Color.parseColor("#F5142C27"), DesiTheme.BG_SURFACE, 0, DesiTheme.BORDER_SUBTLE)
            elevation = DesiTheme.dp(activity, 8).toFloat()
        }

        val slider = View(activity).apply {
            background = DesiTheme.rounded(Color.parseColor("#38F2BE5C"), 14, activity, strokeColor = DesiTheme.BORDER_GOLD)
        }
        slidingTabIndicator = slider
        barFrame.addView(slider, FrameLayout.LayoutParams(DesiTheme.dp(activity, 68), DesiTheme.dp(activity, 46), Gravity.START or Gravity.CENTER_VERTICAL))

        val bar = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(DesiTheme.dp(activity, 6), DesiTheme.dp(activity, 6), DesiTheme.dp(activity, 6), DesiTheme.dp(activity, 8))
        }
        navBarContainer = bar

        bar.addView(buildNavTabItem(Tab.LIFE, "📖", "Life"), LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        bar.addView(buildNavTabItem(Tab.CAREER, "💼", "Career"), LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        bar.addView(View(activity), LinearLayout.LayoutParams(DesiTheme.dp(activity, 88), DesiTheme.dp(activity, 52)))
        bar.addView(buildNavTabItem(Tab.PEOPLE, "❤️", "People"), LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        bar.addView(buildNavTabItem(Tab.EXPLORE, "⚡", "Explore"), LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))

        barFrame.addView(bar, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.WRAP_CONTENT
        ))

        dockWrapper.addView(barFrame, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.WRAP_CONTENT,
            Gravity.BOTTOM
        ).apply { topMargin = DesiTheme.dp(activity, 18) })

        val orb = LivingAgeOrbView(activity).apply {
            subtitleText = if (engine.isYearlyAgeMode()) "AGE +1Y" else "AGE +1M"
            elevation = DesiTheme.dp(activity, 12).toFloat()
            setOnClickListener {
                LiveAnimations.hapticTick(this)
                DesiSoundFX.tap()
                triggerAgeUp(if (engine.isYearlyAgeMode()) 12 else 1)
            }
            setOnLongClickListener {
                LiveAnimations.hapticTick(this)
                val yearly = engine.toggleAgeMode()
                subtitleText = if (yearly) "AGE +1Y" else "AGE +1M"
                ageModeChip?.text = if (yearly) "1Y" else "1M"
                showBanner(if (yearly) "⏩ Age Orb: +1 Year (BitLife Mode)" else "📅 Age Orb: +1 Month Mode")
                true
            }
        }
        livingOrbView = orb
        val orbSize = DesiTheme.dp(activity, 84)
        dockWrapper.addView(orb, FrameLayout.LayoutParams(orbSize, orbSize, Gravity.TOP or Gravity.CENTER_HORIZONTAL))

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
                livingOrbView?.subtitleText = if (yearly) "AGE +1Y" else "AGE +1M"
                showBanner(if (yearly) "⏩ Mode: +1 Year per tap" else "📅 Mode: +1 Month per tap")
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
            navTabContainers[tab] = this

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
            pair.first.animate()
                .alpha(if (selected) 1f else 0.58f)
                .scaleX(if (selected) 1.12f else 1f)
                .scaleY(if (selected) 1.12f else 1f)
                .setDuration(140L)
                .start()
            pair.second.setTextColor(if (selected) DesiTheme.GOLD else DesiTheme.TEXT_SECONDARY)
        }
        val activeContainer = navTabContainers[activeTab]
        val slider = slidingTabIndicator
        if (activeContainer != null && slider != null) {
            activeContainer.post {
                val targetW = (activeContainer.width - DesiTheme.dp(activity, 8)).coerceAtLeast(DesiTheme.dp(activity, 52))
                if (slider.layoutParams.width != targetW) {
                    slider.layoutParams = slider.layoutParams.apply { width = targetW }
                }
                val targetX = activeContainer.left + (activeContainer.width - targetW) * 0.5f
                slider.animate()
                    .translationX(targetX)
                    .setDuration(200L)
                    .setInterpolator(android.view.animation.OvershootInterpolator(1.1f))
                    .start()
            }
        }
    }

    private fun refreshShellUI(rebuildTab: Boolean) {
        val season = engine.getSeason()
        val phase = engine.getEconomyPhase()

        backdropView?.setSeason(season)
        backdropView?.setVitalsMood(engine.health, engine.getStress())
        ecgView?.updateVitals(engine.health, engine.getStress())
        newsTickerView?.setHeadline(DesiEconomyNewsEngine.getCurrentTicker(engine))

        avatarView?.updatePortrait(engine.getMoodEmoji(), engine.getLifeScore(), engine.health, engine.getStress(), engine.getFame())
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
        chipSeasonEcon?.text = "${season.emoji} ${season.label} • ${phase.emoji}"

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
        view.animate().alpha(1f).setDuration(95L).start()
    }

    // =========================================================================
    // TAB 0: LIFE — BITLIFE CHRONOLOGY FEED + CONTEXTUAL LIVE SHORTCUTS
    // =========================================================================

    private fun buildLifeFeedTab(): View {
        val light = engine.isLightFeedTheme()
        val wrapper = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            if (light) setBackgroundColor(DesiTheme.FEED_LIGHT_BG)
        }

        val shortcutRow = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(DesiTheme.dp(activity, 12), DesiTheme.dp(activity, 7), DesiTheme.dp(activity, 12), DesiTheme.dp(activity, 5))
        }

        fun addShortcut(label: String, highlight: Boolean = false, action: () -> Unit) {
            val chip = DesiTheme.pill(
                activity,
                label,
                if (highlight) DesiTheme.GOLD else if (light) DesiTheme.FEED_LIGHT_CARD else DesiTheme.BG_CARD,
                if (highlight) DesiTheme.TEXT_DARK else if (light) DesiTheme.TEXT_DARK else DesiTheme.GOLD,
                strokeColor = if (highlight) Color.WHITE else if (light) DesiTheme.FEED_LIGHT_BORDER else DesiTheme.BORDER_SUBTLE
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
            ).apply { setMargins(0, 0, DesiTheme.dp(activity, 7), 0) })
        }

        if (engine.age >= 1) {
            val remMoments = IndianScenarioEngine.getRemainingBonusMoments(engine)
            addShortcut(if (remMoments > 0) "🎲 Moment ($remMoments)" else "🎲 Moment", highlight = remMoments > 0) {
                if (IndianScenarioEngine.consumeBonusMoment(engine)) {
                    triggerInteractiveScenario()
                } else {
                    showBanner("⏳ Played all 3 bonus Life Moments this year — tap ＋ AGE!", DesiTheme.GOLD)
                }
            }
        }
        val claimableCh = DesiChallengesManager.getClaimableChallengeCount(activity, engine)
        addShortcut(if (claimableCh > 0) "🏅 Claim ($claimableCh)" else "🏅 Challenges", highlight = claimableCh > 0) {
            DesiChallengesManager.openChallengesHub(activity, engine) { refreshShellUI(rebuildTab = true) }
        }
        val unclaimed = DesiRealismManager.getUnclaimedGoalCount(engine)
        addShortcut(if (unclaimed > 0) "🎁 Goals ($unclaimed)" else "🏆 Goals", highlight = unclaimed > 0) {
            DesiRealismManager.openBucketListHub(activity, engine) { refreshShellUI(rebuildTab = true) }
        }
        if (engine.age >= 18) {
            addShortcut("🦈 Shark Tank") {
                if (DesiWorldSync.guardFreeCitizen(activity, engine, "Startup & Shark Tank")) DesiStartupTank.openStartupTankHub(activity, engine) { refreshShellUI(rebuildTab = true) }
            }
        }
        if (engine.age >= 8) {
            addShortcut("🏏 Super-Over") {
                if (DesiWorldSync.guardFreeCitizen(activity, engine, "Super-Over Cricket Arena")) DesiMiniGames.openCricketSuperOver(activity, engine) { refreshShellUI(rebuildTab = true) }
            }
        }
        if (engine.age >= 18) {
            addShortcut("📈 Flash Trade") {
                DesiMiniGames.openFlashTradeMiniGame(activity, engine) { refreshShellUI(rebuildTab = true) }
            }
        }
        addShortcut("⚡ Skills") {
            if (DesiWorldSync.guardFreeCitizen(activity, engine, "Skills & Side-Hustles")) DesiRealismManager.openSkillsAndHustlesHub(activity, engine) { refreshShellUI(rebuildTab = true) }
        }
        addShortcut("🪙 Gold") {
            DesiRealismManager.openBullionLocker(activity, engine) { refreshShellUI(rebuildTab = true) }
        }
        addShortcut("🐾 Pet") {
            DesiRealismManager.openPetsHub(activity, engine) { refreshShellUI(rebuildTab = true) }
        }
        addShortcut("🧘 Self-Care") {
            if (DesiWorldSync.guardFreeCitizen(activity, engine, "Gym, Salon & Movies")) DesiExtrasManager.openMindAndBodyHub(activity, engine) { refreshShellUI(rebuildTab = true) }
        }
        if (engine.age >= 16) {
            addShortcut("🎥 Cinema") {
                if (DesiWorldSync.guardFreeCitizen(activity, engine, "Indian Cinema Studio")) DesiCinemaStudio.openStudioHub(activity, engine) { refreshShellUI(rebuildTab = true) }
            }
        }
        if (engine.age >= 14) {
            addShortcut("🏟️ IPL Pro") {
                if (DesiWorldSync.guardFreeCitizen(activity, engine, "Pro Cricket & IPL")) DesiCricketCareer.openProCricketHub(activity, engine) { refreshShellUI(rebuildTab = true) }
            }
        }
        if (engine.age >= 12) {
            addShortcut("🏛️ GK Quiz") {
                DesiMiniGames.openSarkariRapidQuiz(activity, engine) { refreshShellUI(rebuildTab = true) }
            }
        }
        addShortcut("🗺️ Travel") {
            if (DesiWorldSync.guardFreeCitizen(activity, engine, "World Travel")) DesiTravelAndFestivals.openTravelPassport(activity, engine) { refreshShellUI(rebuildTab = true) }
        }
        if (engine.age >= 13) {
            addShortcut("📱 DesiGram") {
                if (DesiWorldSync.guardFreeCitizen(activity, engine, "DesiGram & X Live Feed")) DesiSocialFeed.openLiveSocialFeed(activity, engine) { refreshShellUI(rebuildTab = true) }
            }
        }
        if (engine.age >= 18) {
            addShortcut("🏎️ Garage") {
                if (DesiWorldSync.guardFreeCitizen(activity, engine, "Royal Garage & Luxury Showroom")) DesiLuxuryGarage.openShowroomHub(activity, engine) { refreshShellUI(rebuildTab = true) }
            }
        }
        if (engine.age >= 21) {
            addShortcut("🗳️ Elections") {
                if (DesiWorldSync.guardFreeCitizen(activity, engine, "Bharat Election Arena")) DesiElectionArena.openElectionArenaHub(activity, engine) { refreshShellUI(rebuildTab = true) }
            }
        }
        if (engine.age >= 18) {
            addShortcut("📊 Demat") {
                DesiWealthTerminal.openWealthTerminal(activity, engine) { refreshShellUI(rebuildTab = true) }
            }
            addShortcut("🎲 Goa Casino") {
                if (DesiWorldSync.guardFreeCitizen(activity, engine, "Mandovi Goa Casino")) DesiGoaCasino.openCasinoHub(activity, engine) { refreshShellUI(rebuildTab = true) }
            }
            addShortcut("🕶️ Bazaar") {
                if (DesiWorldSync.guardFreeCitizen(activity, engine, "Secret Black Market")) DesiBlackMarket.openBlackMarketHub(activity, engine) { refreshShellUI(rebuildTab = true) }
            }
        }
        if (engine.age >= 15) {
            addShortcut("🎧 Music") {
                DesiMusicProducer.openMusicStudioHub(activity, engine) { refreshShellUI(rebuildTab = true) }
            }
            addShortcut("💻 Cyber") {
                DesiCyberOps.openCyberGridHub(activity, engine) { refreshShellUI(rebuildTab = true) }
            }
            addShortcut("🎙️ Podcast") {
                if (DesiWorldSync.guardFreeCitizen(activity, engine, "Desi Podcast Studio")) DesiPodcastEmpire.openPodcastStudio(activity, engine) { refreshShellUI(rebuildTab = true) }
            }
        }
        val spinReady = DesiDestinyWheel.isAvailableThisYear(engine)
        addShortcut(if (spinReady) "🎡 Spin Wheel!" else "🎡 Wheel", highlight = spinReady) {
            DesiDestinyWheel.openDestinyWheelModal(activity, engine) { refreshShellUI(rebuildTab = true) }
        }
        if (engine.age >= 18) {
            addShortcut("🏠 Landlord") {
                if (DesiWorldSync.guardFreeCitizen(activity, engine, "Real Estate Landlord Empire")) DesiLandlordEmpire.openLandlordHub(activity, engine) { refreshShellUI(rebuildTab = true) }
            }
            addShortcut("♛ Syndicate") {
                DesiSyndicateEmpire.openSyndicateHub(activity, engine) { refreshShellUI(rebuildTab = true) }
            }
        }
        if (engine.age >= 18) {
            addShortcut("🧛 Night-Lord") {
                DesiNightLord.openNightLordHub(activity, engine) { refreshShellUI(rebuildTab = true) }
            }
            addShortcut("🚢 Cruise") {
                DesiCruiseCaptain.openCruiseCaptainHub(activity, engine) { refreshShellUI(rebuildTab = true) }
            }
            addShortcut("👑 Royalty") {
                DesiRoyalDynasty.openRoyalDynastyHub(activity, engine) { refreshShellUI(rebuildTab = true) }
            }
            addShortcut(if (DesiJobsDirectory.hasActiveJob(engine.save)) "💼 Work" else "🌐 100+ Jobs") {
                DesiJobsDirectory.openAllJobsDirectoryHub(activity, engine) { refreshShellUI(rebuildTab = true) }
            }
            addShortcut("🕶️ Illegal") {
                DesiUnderworldJobs.openUnderworldJobsHub(activity, engine) { refreshShellUI(rebuildTab = true) }
            }
            addShortcut("🎖️ Defence") {
                DesiArmedForces.openDefenceAcademyHub(activity, engine) { refreshShellUI(rebuildTab = true) }
            }
        }
        if (engine.age >= 10) {
            addShortcut("🪘 Rhythm") {
                DesiRhythmConcert.openRhythmArenaHub(activity, engine) { refreshShellUI(rebuildTab = true) }
            }
        }
        if (engine.age >= 15) {
            addShortcut("🏅 Leagues") {
                DesiProSportsLeagues.openProSportsHub(activity, engine) { refreshShellUI(rebuildTab = true) }
            }
        }
        if (engine.age >= 16) {
            addShortcut("🔮 Mystic") {
                DesiMysticAcademy.openMysticAcademyHub(activity, engine) { refreshShellUI(rebuildTab = true) }
            }
            addShortcut("🇮🇳 Civic") {
                DesiCivicMovements.openCivicMovementHub(activity, engine) { refreshShellUI(rebuildTab = true) }
            }
            addShortcut("👑 Runway") {
                DesiFashionRunway.openFashionRunwayHub(activity, engine) { refreshShellUI(rebuildTab = true) }
            }
        }
        if (engine.age >= 21) {
            addShortcut("🩺 ER Shift") {
                DesiHospitalSurgeon.openEmergencySurgeonHub(activity, engine) { refreshShellUI(rebuildTab = true) }
            }
            addShortcut("🕵️ R&AW") {
                DesiSpyAgency.openSpyAgencyHub(activity, engine) { refreshShellUI(rebuildTab = true) }
            }
        }
        if (engine.age >= 16) {
            addShortcut("🥊 Fighter") {
                DesiFighterMode.openFighterArenaHub(activity, engine) { refreshShellUI(rebuildTab = true) }
            }
        }
        if (engine.age >= 20) {
            addShortcut("🛰️ ISRO") {
                if (DesiWorldSync.guardFreeCitizen(activity, engine, "ISRO Sriharikota")) DesiSpaceAgency.openSpaceAgencyHub(activity, engine) { refreshShellUI(rebuildTab = true) }
            }
        }
        if (engine.age >= 13) {
            addShortcut("🎮 Esports") {
                if (DesiWorldSync.guardFreeCitizen(activity, engine, "Bharat Esports LAN Arena")) DesiEsportsArena.openEsportsHub(activity, engine) { refreshShellUI(rebuildTab = true) }
            }
        }
        if (engine.age >= 18) {
            addShortcut("🏦 CIBIL Vault") {
                DesiBankingVault.openBankingVaultHub(activity, engine) { refreshShellUI(rebuildTab = true) }
            }
        }
        if (engine.age >= 18) {
            addShortcut("🎬 Director") {
                DesiFilmProductionStudio.openDirectorStudioHub(activity, engine) { refreshShellUI(rebuildTab = true) }
            }
            addShortcut("🐅 Safari") {
                DesiWildlifeSanctuary.openSanctuaryHub(activity, engine) { refreshShellUI(rebuildTab = true) }
            }
            addShortcut("✨ Ashram") {
                DesiYogaAshram.openAshramHub(activity, engine) { refreshShellUI(rebuildTab = true) }
            }
        }
        addShortcut("🪷 Charity") {
            DesiPhilanthropyTrust.openPhilanthropyHub(activity, engine) { refreshShellUI(rebuildTab = true) }
        }
        if (engine.age >= 10) {
            addShortcut("🏔️ Treks") {
                DesiOutdoorsHub.openOutdoorsHub(activity, engine) { refreshShellUI(rebuildTab = true) }
            }
        }
        addShortcut("👥 Custom") {
            DesiCustomPeople.openCustomPeopleHub(activity, engine) { refreshShellUI(rebuildTab = true) }
        }
        addShortcut("🔮 Kundali") {
            DesiAstrologyHub.openAstrologyStudio(activity, engine) { refreshShellUI(rebuildTab = true) }
        }
        addShortcut("⏳ Rewind") { openTimeMachine() }

        val hScroll = HorizontalScrollView(activity).apply {
            isHorizontalScrollBarEnabled = false
            addView(shortcutRow)
        }
        wrapper.addView(hScroll, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ))

        // Realistic Central Jail Alert Banner whenever the player is serving a sentence!
        if (DesiWorldSync.isJailed(engine.save)) {
            val jailBanner = DesiTheme.buildFeaturedSpotlightCard(
                ctx = activity,
                emoji = "⛓️",
                tagText = "CENTRAL JAIL LOCKDOWN • ${DesiWorldSync.getPrisonYearsLeft(engine.save)} YR(S) LEFT",
                title = "You Are Serving a Prison Sentence",
                subtitle = "Outside careers, travel & casino are restricted. Tap here for High Court Bail or LIVE Prison Break!",
                accentColor = DesiTheme.STAT_HEALTH
            ) {
                DesiPrisonArena.openCentralJailHub(activity, engine) { refreshShellUI(rebuildTab = true) }
            }
            wrapper.addView(jailBanner, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(DesiTheme.dp(activity, 12), DesiTheme.dp(activity, 4), DesiTheme.dp(activity, 12), DesiTheme.dp(activity, 4)) })
        }

        // Gambling Addiction Alert Banner -> directs player straight to Mental Wellness Rehab!
        if (!DesiWorldSync.isJailed(engine.save) && DesiWorldSync.isGamblingAddicted(engine.save)) {
            val addBanner = DesiTheme.buildFeaturedSpotlightCard(
                ctx = activity,
                emoji = "🎰",
                tagText = "GAMBLING ADDICTION • ${DesiWorldSync.getGamblingAddiction(engine.save)}% RISK",
                title = "Seeking Rehab Recommended",
                subtitle = "Annual relapses drain your cash & Happiness. Tap to enter Mental Wellness De-Addiction Rehab!",
                accentColor = DesiTheme.SAFFRON
            ) {
                bridge.openMentalHealth()
            }
            wrapper.addView(addBanner, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(DesiTheme.dp(activity, 12), DesiTheme.dp(activity, 4), DesiTheme.dp(activity, 12), DesiTheme.dp(activity, 4)) })
        }

        // Compact Live Chapter & Seasonal Festival Banner inside Life Tab
        val festReady = DesiFestivalCalendar.isFestivalReady(engine)
        val lifeStage = when {
            engine.age < 5 -> "🍼 Early Childhood"
            engine.age <= 14 -> "🏫 School Years"
            engine.age <= 17 -> "📚 Board & PUC Chapter"
            engine.age <= 25 -> "🚀 Youth & Career Launch"
            engine.age <= 55 -> "👑 Prime Empire Building"
            else -> "🪷 Golden Legacy Years"
        }
        val chapterStrip = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = if (light) {
                DesiTheme.rounded(DesiTheme.FEED_LIGHT_CARD, 14, activity, strokeColor = DesiTheme.FEED_LIGHT_BORDER)
            } else {
                DesiPremiumFx.glassCardDrawable(activity, DesiTheme.BG_CARD_ALT, DesiTheme.BG_SURFACE, 14, if (festReady) DesiTheme.BORDER_GOLD else DesiTheme.BORDER_SUBTLE)
            }
            setPadding(DesiTheme.dp(activity, 12), DesiTheme.dp(activity, 8), DesiTheme.dp(activity, 10), DesiTheme.dp(activity, 8))
            isClickable = true
            setOnClickListener {
                LiveAnimations.bounceTap(this)
                if (DesiWorldSync.guardFreeCitizen(activity, engine, "Bharat Utsav Festival")) DesiFestivalCalendar.openFestivalCelebrationModal(activity, engine) { refreshShellUI(rebuildTab = true) }
            }

            val stageText = DesiTheme.label(
                activity,
                "$lifeStage  •  Score ${engine.getLifeScore()}",
                11.5f,
                if (light) DesiTheme.FEED_LIGHT_TEXT else DesiTheme.TEXT_PRIMARY,
                bold = true
            )
            addView(stageText, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))

            val festPill = DesiTheme.pill(
                activity,
                if (festReady) "🎆 ${DesiFestivalCalendar.getCurrentFestivalBadge(engine)}!" else "${engine.getSeason().emoji} ${engine.getSeason().label}",
                if (festReady) DesiTheme.GOLD else DesiTheme.BG_CARD,
                if (festReady) DesiTheme.TEXT_DARK else DesiTheme.GOLD,
                strokeColor = if (festReady) Color.WHITE else DesiTheme.BORDER_SUBTLE
            )
            addView(festPill)
        }
        wrapper.addView(chapterStrip, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { setMargins(DesiTheme.dp(activity, 12), DesiTheme.dp(activity, 2), DesiTheme.dp(activity, 12), DesiTheme.dp(activity, 4)) })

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
                    "Tap the golden ＋ AGE orb below to advance your life, face Indian dilemmas, play live Super-Over cricket, and build a generational legacy!",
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
                            if (yr == 0) "Birth Year • ${engine.city}" else if (isLatest) "Current Chapter • ${engine.getSeason().emoji}" else "Year $yr",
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
                        val accentBarColor = when {
                            body.contains("₹") || body.contains("💰") || body.contains("💵") || body.contains("📈") -> DesiTheme.GOLD
                            body.contains("🚨") || body.contains("⛓️") || body.contains("😬") || body.contains("⚠️") -> DesiTheme.STAT_HEALTH
                            body.contains("💍") || body.contains("❤️") || body.contains("👶") || body.contains("🐾") -> DesiTheme.STAT_LOOKS
                            body.contains("🎓") || body.contains("🏛️") || body.contains("🛰️") || body.contains("💼") -> DesiTheme.STAT_SMARTS
                            else -> DesiTheme.STAT_HAPPY
                        }
                        val eventRow = LinearLayout(activity).apply {
                            orientation = LinearLayout.HORIZONTAL
                            gravity = Gravity.CENTER_VERTICAL
                            setPadding(0, DesiTheme.dp(activity, 3), 0, DesiTheme.dp(activity, 3))

                            val bar = View(activity).apply {
                                background = DesiTheme.rounded(accentBarColor, 99, activity)
                            }
                            addView(bar, LinearLayout.LayoutParams(DesiTheme.dp(activity, 3), DesiTheme.dp(activity, 18)).apply {
                                setMargins(0, 0, DesiTheme.dp(activity, 8), 0)
                            })

                            val line = DesiTheme.label(
                                activity,
                                body,
                                13.5f,
                                if (light) DesiTheme.FEED_LIGHT_TEXT else DesiTheme.TEXT_PRIMARY
                            ).apply {
                                setLineSpacing(3f, 1.12f)
                            }
                            addView(line, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
                        }
                        addView(eventRow)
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
        scroll.post { scroll.fullScroll(View.FOCUS_DOWN) }

        wrapper.addView(scroll, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            0,
            1f
        ))
        return wrapper
    }

    // =========================================================================
    // TAB 1: CAREER — LUXURY HERO KPI + FILTER PILLS + 2-COLUMN BENTO GLASS GRID
    // =========================================================================

    private fun buildCareerTab(): View {
        val col = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 10), DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 24))
        }

        val save = engine.save
        val monthlySal = DesiCareerSuite.getPrimaryMonthlySalary(save)
        val perf = maxOf(
            if (DesiJobsDirectory.hasActiveJob(save)) DesiJobsDirectory.getPerformance(save) else 0,
            save.getInt("employment_performance", 0),
            save.getInt("performance", 0)
        )
        val highestSkill = DesiRealismManager.getHighestSkillLevel(save)

        // 1. Live Career Hero KPI Card
        val hero = DesiTheme.buildKpiHeroCard(
            ctx = activity,
            eyebrow = "💼 PROFESSIONAL COMMAND",
            headline = DesiCareerSuite.getPrimaryOccupationTitle(save),
            subline = "Education: ${engine.educationStatus} • Talent: ${engine.getTalent().displayName}",
            kpis = listOf(
                DesiLiveStatPill("💰 Pay/mo", if (monthlySal > 0) DesiLifeProfile.formatInr(monthlySal.toLong()) else "₹0", DesiTheme.GOLD),
                DesiLiveStatPill("📈 Perf.", "$perf%", if (perf >= 70) DesiTheme.STAT_HAPPY else DesiTheme.STAT_SMARTS),
                DesiLiveStatPill("⚡ Skill", "Lv $highestSkill/10", DesiTheme.STAT_LOOKS)
            ),
            ctaLabel = "💼  OPEN CAREER COMMAND CENTER"
        ) {
            bridge.openCareerDashboard()
        }
        col.addView(hero, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { setMargins(0, 0, 0, DesiTheme.dp(activity, 12)) })

        // 2. Interactive Academic Journey Card
        col.addView(buildEducationCard(), LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { setMargins(0, 0, 0, DesiTheme.dp(activity, 12)) })

        // 3. Instant 0ms Category Filter Pills
        val filterStrip = DesiTheme.buildCategoryFilterStrip(
            ctx = activity,
            categories = listOf(
                "ALL" to "✨ All Paths",
                "JOBS" to "🌐 Legal Jobs",
                "ILLEGAL" to "🕶️ Illegal & Shadow",
                "STARDOM" to "🌟 Pro & Stardom",
                "EMPIRE" to "🚀 Startups & Media"
            ),
            selectedKey = careerFilter
        ) { picked ->
            careerFilter = picked
            renderActiveTab()
        }
        col.addView(filterStrip, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ))

        // Section A: 100+ Legal Careers, Workplace, Gigs, Sarkari & Politics
        if (careerFilter == "ALL" || careerFilter == "JOBS") {
            addSectionHeader(col, "100+ LEGAL CAREERS, GIGS & SARKARI", "Medicine, Law, Tech, Aviation, Trades, Chefs, Freelance & Govt")

            val spotlightAllJobs = DesiTheme.buildFeaturedSpotlightCard(
                ctx = activity,
                emoji = "🌐",
                tagText = if (DesiJobsDirectory.hasActiveJob(save)) "ACTIVE WORKPLACE • TIER ${DesiJobsDirectory.getActiveJobTier(save)}/5" else "100+ CAREERS • 10 SECTORS",
                title = if (DesiJobsDirectory.hasActiveJob(save)) DesiJobsDirectory.getActiveJobTitle(save) else "100+ Indian & Global Legal Careers",
                subtitle = DesiJobsDirectory.getDirectorySummary(save),
                accentColor = DesiTheme.STAT_HAPPY
            ) {
                DesiJobsDirectory.openAllJobsDirectoryHub(activity, engine) { refreshShellUI(rebuildTab = true) }
            }
            col.addView(spotlightAllJobs, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, DesiTheme.dp(activity, 10)) })

            val spotlightElection = DesiTheme.buildFeaturedSpotlightCard(
                ctx = activity,
                emoji = "🗳️",
                tagText = "LIVE EVM COUNTING",
                title = "Bharat Election & Governance Arena",
                subtitle = DesiElectionArena.getSummary(save),
                accentColor = DesiTheme.GOLD
            ) {
                if (DesiWorldSync.guardFreeCitizen(activity, engine, "Bharat Election Arena")) DesiElectionArena.openElectionArenaHub(activity, engine) { refreshShellUI(rebuildTab = true) }
            }
            col.addView(spotlightElection, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, DesiTheme.dp(activity, 10)) })

            DesiTheme.addBentoGrid(
                activity,
                col,
                listOf(
                    BentoTileSpec(
                        "🏛️", "Public Service", "Karnataka & Central Govt Pay-Matrix, transfers & DA",
                        badge = if ((save.getString("department", "") ?: "").isNotEmpty()) "ACTIVE" else "SARKARI",
                        accentColor = DesiTheme.STAT_HAPPY
                    ) { bridge.openPublicService() },
                    BentoTileSpec(
                        "🏢", "Private MNCs", "Bengaluru/Mumbai tech, ESOPs & +35% hikes",
                        badge = if ((save.getString("company", "") ?: "").isNotEmpty()) "MNC" else "CTC",
                        accentColor = DesiTheme.STAT_SMARTS
                    ) { bridge.openPrivateCareer() },
                    BentoTileSpec(
                        "⚡", "Part-Time & Gigs", "12 Indian gigs (Age 15+): Swiggy, Coding, Tuition, Editing",
                        badge = "${DesiJobsDirectory.getTotalGigsDone(save)} DONE",
                        accentColor = DesiTheme.GOLD
                    ) { DesiJobsDirectory.openPartTimeAndFreelanceHub(activity, engine) { refreshShellUI(rebuildTab = true) } },
                    BentoTileSpec(
                        "🛠️", "Quick Salaried", "Fast salaried jobs, overtime sprints & promotions",
                        badge = "0ms",
                        accentColor = DesiTheme.SAFFRON
                    ) { bridge.openGeneralEmployment() },
                    BentoTileSpec(
                        "📝", "UPSC & KPSC", "IAS, KAS, RBI Grade B, SBI PO & SSC CGL",
                        badge = "EXAMS",
                        accentColor = DesiTheme.SAFFRON
                    ) { bridge.openGovernmentExams() },
                    BentoTileSpec(
                        "⚡", "Skills & Hustles", "Train Lv 1–10 skills & earn active ₹ gigs",
                        badge = "LV $highestSkill",
                        accentColor = DesiTheme.STAT_LOOKS
                    ) { if (DesiWorldSync.guardFreeCitizen(activity, engine, "Skills & Side-Hustles")) DesiRealismManager.openSkillsAndHustlesHub(activity, engine) { refreshShellUI(rebuildTab = true) } },
                    BentoTileSpec(
                        "🎓", "UPSC GK Quiz", "4-question lightning round for ₹50K & Smarts",
                        badge = "LIVE",
                        accentColor = DesiTheme.STAT_SMARTS
                    ) { DesiMiniGames.openSarkariRapidQuiz(activity, engine) { refreshShellUI(rebuildTab = true) } }
                )
            )
        }

        // Section A2: Illegal, Underground & Shadow Careers (Fictional High-Risk / Untaxed Cash!)
        if (careerFilter == "ALL" || careerFilter == "ILLEGAL") {
            addSectionHeader(col, "UNDERGROUND & ILLEGAL CAREERS", "High untaxed cash, crew lookouts, laundering & police raid risks")

            val spotlightUnderworld = DesiTheme.buildFeaturedSpotlightCard(
                ctx = activity,
                emoji = "🕶️",
                tagText = if (DesiUnderworldJobs.hasIllegalJob(save)) "RANK ${DesiUnderworldJobs.getRank(save)}/4 • HEAT ${DesiUnderworldJobs.getHeat(save)}%" else "12 ILLEGAL CAREER TRACKS",
                title = if (DesiUnderworldJobs.hasIllegalJob(save)) DesiUnderworldJobs.getRankTitle(save) else "Underground & Illegal Jobs Network",
                subtitle = DesiUnderworldJobs.getSummary(save),
                accentColor = DesiTheme.STAT_HEALTH
            ) {
                DesiUnderworldJobs.openUnderworldJobsHub(activity, engine) { refreshShellUI(rebuildTab = true) }
            }
            col.addView(spotlightUnderworld, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, DesiTheme.dp(activity, 10)) })

            DesiTheme.addBentoGrid(
                activity,
                col,
                listOf(
                    BentoTileSpec(
                        "♛", "Syndicate Turf", DesiSyndicateEmpire.getSummary(save),
                        badge = "60FPS MAP",
                        accentColor = DesiTheme.STAT_HEALTH
                    ) { DesiSyndicateEmpire.openSyndicateHub(activity, engine) { refreshShellUI(rebuildTab = true) } },
                    BentoTileSpec(
                        "💻", "Cyber Hacking", DesiCyberOps.getSummary(save),
                        badge = "60FPS HACK",
                        accentColor = DesiTheme.STAT_SMARTS
                    ) { DesiCyberOps.openCyberGridHub(activity, engine) { refreshShellUI(rebuildTab = true) } },
                    BentoTileSpec(
                        "📦", "Black Market", DesiBlackMarket.getSummary(save),
                        badge = "RELICS",
                        accentColor = DesiTheme.SAFFRON
                    ) { if (DesiWorldSync.guardFreeCitizen(activity, engine, "Secret Black Market")) DesiBlackMarket.openBlackMarketHub(activity, engine) { refreshShellUI(rebuildTab = true) } },
                    BentoTileSpec(
                        "🔐", "Vault Lockpick", "60fps rotating ring heist — crack 3 pins for ₹6.5L!",
                        badge = "HEIST",
                        accentColor = DesiTheme.GOLD
                    ) { if (DesiWorldSync.guardFreeCitizen(activity, engine, "Vault Lockpick Heist")) DesiMiniGames.openVaultLockpickHeist(activity, engine) { refreshShellUI(rebuildTab = true) } }
                )
            )
        }

        // Section B: Stardom, ISRO, IPL & Esports
        if (careerFilter == "ALL" || careerFilter == "STARDOM") {
            addSectionHeader(col, "ISRO, IPL, CINEMA & ESPORTS", "Live 60fps interactive arenas & Pan-India stardom")

            val isroCard = DesiTheme.buildFeaturedSpotlightCard(
                ctx = activity,
                emoji = "🛰️",
                tagText = "60FPS ROCKET LAUNCH",
                title = "ISRO Sriharikota Space Odyssey",
                subtitle = DesiSpaceAgency.getSummary(save),
                accentColor = DesiTheme.STAT_SMARTS
            ) {
                if (DesiWorldSync.guardFreeCitizen(activity, engine, "ISRO Sriharikota")) DesiSpaceAgency.openSpaceAgencyHub(activity, engine) { refreshShellUI(rebuildTab = true) }
            }
            col.addView(isroCard, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, DesiTheme.dp(activity, 10)) })

            DesiTheme.addBentoGrid(
                activity,
                col,
                listOf(
                    BentoTileSpec(
                        "🔨", "Pro Cricket & IPL", "${DesiCricketCareer.getLevelTitle(DesiCricketCareer.getLevel(engine))} • Live Auction",
                        badge = "AUCTION",
                        accentColor = DesiTheme.GOLD
                    ) { if (DesiWorldSync.guardFreeCitizen(activity, engine, "Pro Cricket & IPL")) DesiCricketCareer.openProCricketHub(activity, engine) { refreshShellUI(rebuildTab = true) } },
                    BentoTileSpec(
                        "🏅", "Pro Leagues", DesiProSportsLeagues.getSummary(save),
                        badge = "PKL/ISL/CHESS",
                        accentColor = DesiTheme.STAT_HAPPY
                    ) { DesiProSportsLeagues.openProSportsHub(activity, engine) { refreshShellUI(rebuildTab = true) } },
                    BentoTileSpec(
                        "🎥", "Cinema & OTT", DesiCinemaStudio.getSummary(engine),
                        badge = "ACTING",
                        accentColor = DesiTheme.STAT_LOOKS
                    ) { if (DesiWorldSync.guardFreeCitizen(activity, engine, "Indian Cinema Studio")) DesiCinemaStudio.openStudioHub(activity, engine) { refreshShellUI(rebuildTab = true) } },
                    BentoTileSpec(
                        "🎬", "Director Studio", DesiFilmProductionStudio.getSummary(save),
                        badge = if (DesiFilmProductionStudio.getNationalAwards(save) > 0) "🏆 AWARD" else "PRODUCE",
                        accentColor = DesiTheme.GOLD
                    ) { DesiFilmProductionStudio.openDirectorStudioHub(activity, engine) { refreshShellUI(rebuildTab = true) } },
                    BentoTileSpec(
                        "🎮", "Bharat Esports", DesiEsportsArena.getSummary(save),
                        badge = "60FPS LAN",
                        accentColor = DesiTheme.STAT_SMARTS
                    ) { if (DesiWorldSync.guardFreeCitizen(activity, engine, "Bharat Esports LAN Arena")) DesiEsportsArena.openEsportsHub(activity, engine) { refreshShellUI(rebuildTab = true) } },
                    BentoTileSpec(
                        "🎖️", "Armed Forces", DesiArmedForces.getSummary(save),
                        badge = if (DesiArmedForces.hasEnlisted(save)) "LV ${DesiArmedForces.getRank(save)}/6" else "NDA/IAF",
                        accentColor = DesiTheme.STAT_HAPPY
                    ) { DesiArmedForces.openDefenceAcademyHub(activity, engine) { refreshShellUI(rebuildTab = true) } },
                    BentoTileSpec(
                        "👑", "Fashion Runway", DesiFashionRunway.getSummary(save),
                        badge = if (DesiFashionRunway.getTier(save) >= 3) "COUTURE" else "MODEL",
                        accentColor = DesiTheme.STAT_LOOKS
                    ) { DesiFashionRunway.openFashionRunwayHub(activity, engine) { refreshShellUI(rebuildTab = true) } },
                    BentoTileSpec(
                        "🕵️", "R&AW Secret Agency", DesiSpyAgency.getSummary(save),
                        badge = "COVERT",
                        accentColor = DesiTheme.STAT_HEALTH
                    ) { DesiSpyAgency.openSpyAgencyHub(activity, engine) { refreshShellUI(rebuildTab = true) } },
                    BentoTileSpec(
                        "🥊", "Kushti & MMA Mode", DesiFighterMode.getSummary(save),
                        badge = if (DesiFighterMode.getBelts(save) > 0) "🏆 BELT" else "FIGHT",
                        accentColor = DesiTheme.SAFFRON
                    ) { DesiFighterMode.openFighterArenaHub(activity, engine) { refreshShellUI(rebuildTab = true) } },
                    BentoTileSpec(
                        "🏏", "Super-Over Arena", "Live timing bat swing for massive ₹ prizes",
                        badge = "PLAY",
                        accentColor = DesiTheme.STAT_HAPPY
                    ) { if (DesiWorldSync.guardFreeCitizen(activity, engine, "Super-Over Cricket Arena")) DesiMiniGames.openCricketSuperOver(activity, engine) { refreshShellUI(rebuildTab = true) } }
                )
            )
        }

        // Section C: Startups, Creators, Podcasts & Global NRI
        if (careerFilter == "ALL" || careerFilter == "EMPIRE") {
            addSectionHeader(col, "UNICORNS, CREATORS & GLOBAL NRI", "Found companies, build media networks & move abroad")

            val tankCard = DesiTheme.buildFeaturedSpotlightCard(
                ctx = activity,
                emoji = "🦈",
                tagText = "SHARK TANK + IPO BELL",
                title = "Unicorn Startup & Bharat Shark Tank",
                subtitle = DesiStartupTank.getSummary(engine),
                accentColor = DesiTheme.STAT_HAPPY
            ) {
                if (DesiWorldSync.guardFreeCitizen(activity, engine, "Startup & Shark Tank")) DesiStartupTank.openStartupTankHub(activity, engine) { refreshShellUI(rebuildTab = true) }
            }
            col.addView(tankCard, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, DesiTheme.dp(activity, 10)) })

            DesiTheme.addBentoGrid(
                activity,
                col,
                listOf(
                    BentoTileSpec(
                        "📱", "DesiGram & X", "Live Indian feed, clapbacks, SuperChats & Blue Tick",
                        badge = "TRENDING",
                        accentColor = DesiTheme.STAT_SMARTS
                    ) { if (DesiWorldSync.guardFreeCitizen(activity, engine, "DesiGram & X Live Feed")) DesiSocialFeed.openLiveSocialFeed(activity, engine) { refreshShellUI(rebuildTab = true) } },
                    BentoTileSpec(
                        "🎧", "Music Producer", DesiMusicProducer.getSummary(save),
                        badge = if (DesiMusicProducer.getPlatinumPlaques(save) > 0) "💿 PLATINUM" else "BEATS",
                        accentColor = DesiTheme.STAT_LOOKS
                    ) { DesiMusicProducer.openMusicStudioHub(activity, engine) { refreshShellUI(rebuildTab = true) } },
                    BentoTileSpec(
                        "🪘", "Rhythm Arena", DesiRhythmConcert.getSummary(save),
                        badge = "60FPS STAGE",
                        accentColor = DesiTheme.GOLD
                    ) { DesiRhythmConcert.openRhythmArenaHub(activity, engine) { refreshShellUI(rebuildTab = true) } },
                    BentoTileSpec(
                        "🎙️", "Podcast Network", DesiPodcastEmpire.getSummary(save),
                        badge = "₹50L DEAL",
                        accentColor = DesiTheme.SAFFRON
                    ) { if (DesiWorldSync.guardFreeCitizen(activity, engine, "Desi Podcast Studio")) DesiPodcastEmpire.openPodcastStudio(activity, engine) { refreshShellUI(rebuildTab = true) } },
                    BentoTileSpec(
                        "🎬", "Creator Studio", "Instagram, YouTube brand deals & live tours",
                        badge = "FAME ${engine.getFame()}%",
                        accentColor = DesiTheme.STAT_LOOKS
                    ) { openFameStudio() },
                    BentoTileSpec(
                        "✈️", "NRI Migration", if (DesiLifeProfile.isNri(save)) "Living in ${DesiLifeProfile.getCountry(save)}" else "US, UK, UAE, Canada & PR visas",
                        badge = if (DesiLifeProfile.isNri(save)) "NRI" else "VISA",
                        accentColor = DesiTheme.GOLD
                    ) { openNriEmigration() },
                    BentoTileSpec(
                        "🏪", "Franchise Empire", DesiBusinessFranchise.getSummary(save),
                        badge = "${DesiBusinessFranchise.getOwnedBrandCount(save)} BRANDS",
                        accentColor = DesiTheme.STAT_HAPPY
                    ) { if (DesiWorldSync.guardFreeCitizen(activity, engine, "Indian Franchise Empire")) bridge.openBusiness() },
                    BentoTileSpec(
                        "🎾", "Cricket Club", "Gully tennis-ball cups & quick trials",
                        badge = "CLUB",
                        accentColor = DesiTheme.GOLD
                    ) { if (DesiWorldSync.guardFreeCitizen(activity, engine, "Desi Cricket Club")) DesiExtrasManager.openCricketClub(activity, engine) { refreshShellUI(rebuildTab = true) } }
                )
            )
        }

        return ScrollView(activity).apply {
            isVerticalScrollBarEnabled = false
            addView(col)
        }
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
                        showBanner("📖 ${engine.studyEducation("School")}")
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
                            showBanner("📖 ${engine.studyEducation("PUC")}")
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
                            showBanner("📖 ${engine.studyEducation("Degree")}")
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
                            showBanner("📖 ${engine.studyEducation("Master")}")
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
    // TAB 2: PEOPLE — LUXURY INNER CIRCLE HERO + 2-COLUMN BENTO GRID
    // =========================================================================

    private fun buildPeopleTab(): View {
        val col = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 10), DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 24))
        }

        val save = engine.save
        val married = save.getBoolean("family_married", false)
        val partner = (save.getString("kt_partner_name", "") ?: "").ifEmpty {
            save.getString("family_spouse_name", "") ?: ""
        }
        val bond = save.getInt("kt_partner_bond", 75)
        val children = LegacyRibbonManager.parseChildren(save)
        val avgFriends = DesiSocialCircle.getAverageBond(save)

        val partnerTitle = when {
            partner.isNotEmpty() && married -> "💍 Married to $partner"
            partner.isNotEmpty() -> "💕 Dating $partner"
            else -> "Currently Single • Ready to Mingle"
        }

        val hero = DesiTheme.buildKpiHeroCard(
            ctx = activity,
            eyebrow = "❤️ INNER CIRCLE & DYNASTY",
            headline = partnerTitle,
            subline = "🐾 ${DesiRealismManager.getPetSummary(save)}",
            kpis = listOf(
                DesiLiveStatPill("💖 Partner", if (partner.isNotEmpty()) "$bond%" else "Single", DesiTheme.STAT_LOOKS),
                DesiLiveStatPill("👶 Dynasty", "${children.size}K • ${DesiFamilyStudio.getGrandchildrenCount(save)}G", DesiTheme.GOLD),
                DesiLiveStatPill("🤝 Squad", "$avgFriends%", DesiTheme.STAT_HAPPY)
            ),
            ctaLabel = "🌳  VIEW VISUAL FAMILY DYNASTY TREE"
        ) {
            showDynastyTreeSheet()
        }
        col.addView(hero, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { setMargins(0, 0, 0, DesiTheme.dp(activity, 14)) })

        addSectionHeader(col, "ROMANCE, FRIENDS & PETS", "Build lifelong bonds, plan weddings & adopt companions")
        DesiTheme.addBentoGrid(
            activity,
            col,
            listOf(
                BentoTileSpec(
                    "💍", "Romance & Rishta", "Dating apps, Kundali matches, Indian weddings & drama",
                    badge = if (married) "MARRIED" else "MATCH",
                    accentColor = DesiTheme.STAT_LOOKS
                ) { openMatrimonyDrama() },
                BentoTileSpec(
                    "🤝", "Friends & Rivals", "Bestie, Career Mentor, NRI Uncle, Squad & Rival",
                    badge = "0ms",
                    accentColor = DesiTheme.STAT_HAPPY
                ) { DesiSocialCircle.openSocialCircleHub(activity, engine) { refreshShellUI(rebuildTab = true) } },
                BentoTileSpec(
                    "👥", "Custom People", DesiCustomPeople.getSummary(save),
                    badge = "${DesiCustomPeople.getCount(save)}/6 CUSTOM",
                    accentColor = DesiTheme.GOLD
                ) { DesiCustomPeople.openCustomPeopleHub(activity, engine) { refreshShellUI(rebuildTab = true) } },
                BentoTileSpec(
                    "🐾", "Desi Pets", DesiRealismManager.getPetSummary(save),
                    badge = "COMPANION",
                    accentColor = DesiTheme.GOLD
                ) { DesiRealismManager.openPetsHub(activity, engine) { refreshShellUI(rebuildTab = true) } },
                BentoTileSpec(
                    "👨‍👩‍👧", "Family Household", DesiFamilyStudio.getSummary(save),
                    badge = "0ms",
                    accentColor = DesiTheme.STAT_SMARTS
                ) { bridge.openFamily() }
            )
        )

        addSectionHeader(col, "GENERATIONAL LEGACY & HONOURS", "Plan your Will, inspect Hall of Fame & lineage")
        DesiTheme.addBentoGrid(
            activity,
            col,
            listOf(
                BentoTileSpec(
                    "📜", "Last Will & Heirs", "Split estate, pick sole heir or donate to charity",
                    badge = "GEN #${engine.getGeneration()}",
                    accentColor = DesiTheme.GOLD
                ) { LegacyRibbonManager.openLegacyHub(activity, save) },
                BentoTileSpec(
                    "🏆", "Hall of Fame", "View all completed lives & Indian ribbons earned",
                    badge = "${LegacyRibbonManager.getHallOfFame(activity).size} LIVES",
                    accentColor = DesiTheme.SAFFRON
                ) { LegacyRibbonManager.showHallOfFameDialog(activity) }
            )
        )

        return ScrollView(activity).apply {
            isVerticalScrollBarEnabled = false
            addView(col)
        }
    }

    // =========================================================================
    // TAB 3: EXPLORE — WEALTH HERO + FILTER PILLS + 2-COLUMN BENTO LUXURY GRID
    // =========================================================================

    private fun buildExploreTab(): View {
        val col = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 10), DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 24))
        }

        val save = engine.save
        val netWorth = engine.getNetWorth()
        val cibil = DesiBankingVault.getCibil(save)
        val unclaimedGoals = DesiRealismManager.getUnclaimedGoalCount(engine)
        val chClaim = DesiChallengesManager.getClaimableChallengeCount(activity, engine)
        val chTrophies = DesiChallengesManager.getPermanentTrophyCount(activity)

        // 1. Live Wealth & Empire Hero Card
        val wealthHero = DesiTheme.buildKpiHeroCard(
            ctx = activity,
            eyebrow = "💎 BHARAT EMPIRE OVERVIEW",
            headline = DesiLifeProfile.formatInr(netWorth),
            subline = "${engine.getEconomyPhase().emoji} ${engine.getEconomyPhase().title} • ${engine.getSeason().emoji} ${engine.getSeason().label} • 24K Gold ₹${DesiEconomyNewsEngine.getGoldPricePer10g(save)}/10g",
            kpis = listOf(
                DesiLiveStatPill("💳 CIBIL", "$cibil", if (cibil >= 740) DesiTheme.STAT_HAPPY else DesiTheme.GOLD),
                DesiLiveStatPill("🏆 Goals", "${DesiRealismManager.getCompletedGoalCount(engine)}/35", DesiTheme.GOLD),
                DesiLiveStatPill("🏅 Trophies", "$chTrophies/29", DesiTheme.STAT_SMARTS)
            ),
            ctaLabel = "📊  VIEW NET WORTH GRAPH & BALANCE SHEET"
        ) {
            showNetWorthSheet()
        }
        col.addView(wealthHero, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { setMargins(0, 0, 0, DesiTheme.dp(activity, 12)) })

        // 2. Instant 0ms Category Filter Strip
        val filterStrip = DesiTheme.buildCategoryFilterStrip(
            ctx = activity,
            categories = listOf(
                "ALL" to "✨ All Hubs",
                "WEALTH" to "💰 Wealth & Luxury",
                "FUN" to "🎡 Casino & Fun",
                "WELLNESS" to "🧘 Health & Mind",
                "SHADOW" to "♛ Shadow & System"
            ),
            selectedKey = exploreFilter
        ) { picked ->
            exploreFilter = picked
            renderActiveTab()
        }
        col.addView(filterStrip, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ))

        // Section 1: Wealth, Banking, Real Estate, Garage & Bullion
        if (exploreFilter == "ALL" || exploreFilter == "WEALTH") {
            addSectionHeader(col, "WEALTH, MARKETS & ROYAL ASSETS", "Zero-lag 0ms financial hubs & appreciating Indian assets")

            DesiTheme.addBentoGrid(
                activity,
                col,
                listOf(
                    BentoTileSpec(
                        "🏦", "Banking & CIBIL", "7.2% FD, 7.1% PPF, Loans & FY 26-27 ITR",
                        badge = "CIBIL $cibil",
                        accentColor = DesiTheme.STAT_HAPPY
                    ) { DesiBankingVault.openBankingVaultHub(activity, engine) { refreshShellUI(rebuildTab = true) } },
                    BentoTileSpec(
                        "📊", "Dalal Terminal", "Nifty 50 SIPs, Defence, Banking & Solar ETFs",
                        badge = "0ms DEMAT",
                        accentColor = DesiTheme.STAT_SMARTS
                    ) { DesiWealthTerminal.openWealthTerminal(activity, engine) { refreshShellUI(rebuildTab = true) } },
                    BentoTileSpec(
                        "🏠", "Landlord Empire", "Buy, renovate (+35% rent) & sell Indian estates",
                        badge = "${DesiLandlordEmpire.getOwnedCount(save)} OWNED",
                        accentColor = DesiTheme.GOLD
                    ) { if (DesiWorldSync.guardFreeCitizen(activity, engine, "Real Estate Landlord Empire")) DesiLandlordEmpire.openLandlordHub(activity, engine) { refreshShellUI(rebuildTab = true) } },
                    BentoTileSpec(
                        "👑", "Royal Dynasty", DesiRoyalDynasty.getSummary(save, engine.gender),
                        badge = if (DesiRoyalDynasty.hasRoyalTitle(save)) "PALACE LV ${DesiRoyalDynasty.getPalaceLevel(save)}" else "ROYALTY",
                        accentColor = DesiTheme.GOLD
                    ) { DesiRoyalDynasty.openRoyalDynastyHub(activity, engine) { refreshShellUI(rebuildTab = true) } },
                    BentoTileSpec(
                        "🏎️", "Royal Garage", "Thar, Porsche, Rolls-Royce, Goa Villas & Jets",
                        badge = "${DesiLuxuryGarage.getOwnedCount(save)} ITEMS",
                        accentColor = DesiTheme.SAFFRON
                    ) { if (DesiWorldSync.guardFreeCitizen(activity, engine, "Royal Garage & Luxury Showroom")) DesiLuxuryGarage.openShowroomHub(activity, engine) { refreshShellUI(rebuildTab = true) } },
                    BentoTileSpec(
                        "🚢", "Cruise Captain", DesiCruiseCaptain.getSummary(save),
                        badge = if (DesiCruiseCaptain.hasVessel(save)) "CAPTAIN" else "YACHTS",
                        accentColor = DesiTheme.STAT_SMARTS
                    ) { DesiCruiseCaptain.openCruiseCaptainHub(activity, engine) { refreshShellUI(rebuildTab = true) } },
                    BentoTileSpec(
                        "🪙", "24K Gold Locker", "Live Value: ${DesiLifeProfile.formatInr(engine.getBullionValueInr())}",
                        badge = "BULLION",
                        accentColor = DesiTheme.GOLD
                    ) { DesiRealismManager.openBullionLocker(activity, engine) { refreshShellUI(rebuildTab = true) } },
                    BentoTileSpec(
                        "📈", "Flash Trade", "60fps Dalal Street timing trade — win 2.5x!",
                        badge = "60FPS",
                        accentColor = DesiTheme.STAT_HAPPY
                    ) { DesiMiniGames.openFlashTradeMiniGame(activity, engine) { refreshShellUI(rebuildTab = true) } },
                    BentoTileSpec(
                        "🕶️", "Black Market", DesiBlackMarket.getSummary(save),
                        badge = "MUSEUM",
                        accentColor = DesiTheme.STAT_LOOKS
                    ) { if (DesiWorldSync.guardFreeCitizen(activity, engine, "Secret Black Market")) DesiBlackMarket.openBlackMarketHub(activity, engine) { refreshShellUI(rebuildTab = true) } },
                    BentoTileSpec(
                        "🏡", "Housing Tier", DesiRealismManager.getLifestyleTierName(save),
                        badge = "LIFESTYLE",
                        accentColor = DesiTheme.STAT_SMARTS
                    ) { DesiRealismManager.openLifestyleHousingHub(activity, engine) { refreshShellUI(rebuildTab = true) } }
                )
            )
        }

        // Section 2: Casino, Destiny Wheel, Kundali, Challenges & Travel
        if (exploreFilter == "ALL" || exploreFilter == "FUN") {
            addSectionHeader(col, "CASINO, DESTINY, GOALS & TRAVEL", "60fps wheels, permanent trophies, astrology & world trips")

            val spinReady = DesiDestinyWheel.isAvailableThisYear(engine)
            val wheelSpotlight = DesiTheme.buildFeaturedSpotlightCard(
                ctx = activity,
                emoji = "🎡",
                tagText = if (spinReady) "🎁 FREE YEARLY SPIN READY" else "ANNUAL FORTUNE WHEEL",
                title = "Desi Destiny Wheel (60fps)",
                subtitle = if (spinReady) "Spin now for ₹2.5L Cash, 5g 24K Gold, +12 Smarts or Instant Skill Lv+1!" else "Already spun this year — tap ＋ AGE to unlock next year's spin.",
                accentColor = if (spinReady) DesiTheme.GOLD else DesiTheme.TEXT_SECONDARY
            ) {
                DesiDestinyWheel.openDestinyWheelModal(activity, engine) { refreshShellUI(rebuildTab = true) }
            }
            col.addView(wheelSpotlight, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, DesiTheme.dp(activity, 10)) })

            DesiTheme.addBentoGrid(
                activity,
                col,
                listOf(
                    BentoTileSpec(
                        "🎲", "Goa Casino", "60fps Royal Roulette, VIP Teen Patti & Derby",
                        badge = "60FPS VIP",
                        accentColor = DesiTheme.GOLD
                    ) { if (DesiWorldSync.guardFreeCitizen(activity, engine, "Mandovi Goa Casino")) DesiGoaCasino.openCasinoHub(activity, engine) { refreshShellUI(rebuildTab = true) } },
                    BentoTileSpec(
                        "🔮", "Vedic Kundali", "${DesiAstrologyHub.getRashi(save)} • Horoscope & Gems",
                        badge = "CHAKRA",
                        accentColor = DesiTheme.STAT_LOOKS
                    ) { DesiAstrologyHub.openAstrologyStudio(activity, engine) { refreshShellUI(rebuildTab = true) } },
                    BentoTileSpec(
                        "🏅", "Challenges", "Permanent BitLife-style Indian trophies ($chTrophies/29)",
                        badge = if (chClaim > 0) "🎁 CLAIM" else "$chTrophies/29",
                        accentColor = DesiTheme.SAFFRON
                    ) { DesiChallengesManager.openChallengesHub(activity, engine) { refreshShellUI(rebuildTab = true) } },
                    BentoTileSpec(
                        "🏆", "Bucket List", "${DesiRealismManager.getCompletedGoalCount(engine)}/35 life milestones unlocked",
                        badge = if (unclaimedGoals > 0) "🎁 $unclaimedGoals" else "GOALS",
                        accentColor = DesiTheme.STAT_HAPPY
                    ) { DesiRealismManager.openBucketListHub(activity, engine) { refreshShellUI(rebuildTab = true) } },
                    BentoTileSpec(
                        "🏔️", "Treks & Fishing", DesiOutdoorsHub.getSummary(save),
                        badge = "${DesiOutdoorsHub.getSummitsCount(save)}/6 PEAKS",
                        accentColor = DesiTheme.STAT_HAPPY
                    ) { DesiOutdoorsHub.openOutdoorsHub(activity, engine) { refreshShellUI(rebuildTab = true) } },
                    BentoTileSpec(
                        "🗺️", "Travel Passport", "Goa, Ladakh, Varanasi, Maldives & Europe",
                        badge = "${DesiTravelAndFestivals.getStampCount(engine)}/8",
                        accentColor = DesiTheme.STAT_SMARTS
                    ) { if (DesiWorldSync.guardFreeCitizen(activity, engine, "World Travel")) DesiTravelAndFestivals.openTravelPassport(activity, engine) { refreshShellUI(rebuildTab = true) } },
                    BentoTileSpec(
                        "🛣️", "Highway Racing", DesiDrivingAcademy.getSummary(save),
                        badge = "60FPS RTO",
                        accentColor = DesiTheme.STAT_HAPPY
                    ) { if (DesiWorldSync.guardFreeCitizen(activity, engine, "Coastal Highway Racing")) DesiDrivingAcademy.openDrivingHub(activity, engine) { refreshShellUI(rebuildTab = true) } },
                    BentoTileSpec(
                        "🪔", "Bharat Utsav", "${DesiFestivalCalendar.getCurrentFestivalBadge(engine)} • Live sky lanterns",
                        badge = if (DesiFestivalCalendar.isFestivalReady(engine)) "🎁 LIVE" else "UTSAV",
                        accentColor = DesiTheme.SAFFRON
                    ) { if (DesiWorldSync.guardFreeCitizen(activity, engine, "Bharat Utsav Festival")) DesiFestivalCalendar.openFestivalCelebrationModal(activity, engine) { refreshShellUI(rebuildTab = true) } },
                    BentoTileSpec(
                        "🎰", "Bumper Lottery", "State tickets & Diwali ₹1 Crore jackpot",
                        badge = "₹1 CR",
                        accentColor = DesiTheme.GOLD
                    ) { if (DesiWorldSync.guardFreeCitizen(activity, engine, "Desi Bumper Lottery")) DesiExtrasManager.openDesiLottery(activity, engine) { refreshShellUI(rebuildTab = true) } }
                )
            )
        }

        // Section 3: Wellness, Mind, Body & Philanthropy
        if (exploreFilter == "ALL" || exploreFilter == "WELLNESS") {
            addSectionHeader(col, "HEALTH, MIND & PHILANTHROPY", "Instant 0ms studios for vitality, peace & Padma Honours")

            DesiTheme.addBentoGrid(
                activity,
                col,
                listOf(
                    BentoTileSpec(
                        "🏥", "Health & Hospital", "Jogging, Doctor, Kerala Ayurveda & Recovery",
                        badge = "❤️ ${engine.health}%",
                        accentColor = if (engine.health < 35) DesiTheme.STAT_HEALTH else DesiTheme.STAT_HAPPY
                    ) { bridge.openHealth() },
                    BentoTileSpec(
                        "🩺", "ER Surgeon Shift", DesiHospitalSurgeon.getSummary(save),
                        badge = "60FPS OT",
                        accentColor = DesiTheme.STAT_SMARTS
                    ) { DesiHospitalSurgeon.openEmergencySurgeonHub(activity, engine) { refreshShellUI(rebuildTab = true) } },
                    BentoTileSpec(
                        "🧠", "Mental Wellness", "Meditation, Family, Counselling & Specialists",
                        badge = "🌿 ${engine.getStress()}%",
                        accentColor = DesiTheme.STAT_SMARTS
                    ) { bridge.openMentalHealth() },
                    BentoTileSpec(
                        "🧘", "Mind & Self-Care", "Gym, Yoga, Library, Salon Makeover & Movies",
                        badge = "✨ ${engine.getLooks()}%",
                        accentColor = DesiTheme.STAT_LOOKS
                    ) { if (DesiWorldSync.guardFreeCitizen(activity, engine, "Gym, Salon & Movies")) DesiExtrasManager.openMindAndBodyHub(activity, engine) { refreshShellUI(rebuildTab = true) } },
                    BentoTileSpec(
                        "🐅", "Wildlife Reserve", DesiWildlifeSanctuary.getSummary(save),
                        badge = "${DesiWildlifeSanctuary.getSpeciesCount(save)}/7 WILD",
                        accentColor = DesiTheme.STAT_HAPPY
                    ) { DesiWildlifeSanctuary.openSanctuaryHub(activity, engine) { refreshShellUI(rebuildTab = true) } },
                    BentoTileSpec(
                        "✨", "Yoga Ashram", DesiYogaAshram.getSummary(save),
                        badge = "MYSTIC",
                        accentColor = DesiTheme.SAFFRON
                    ) { DesiYogaAshram.openAshramHub(activity, engine) { refreshShellUI(rebuildTab = true) } },
                    BentoTileSpec(
                        "🔮", "Mystic Guild", DesiMysticAcademy.getSummary(save),
                        badge = "60FPS DUEL",
                        accentColor = DesiTheme.STAT_LOOKS
                    ) { DesiMysticAcademy.openMysticAcademyHub(activity, engine) { refreshShellUI(rebuildTab = true) } },
                    BentoTileSpec(
                        "🇮🇳", "Civic Movement", DesiCivicMovements.getSummary(save),
                        badge = "REFORMS",
                        accentColor = DesiTheme.STAT_SMARTS
                    ) { DesiCivicMovements.openCivicMovementHub(activity, engine) { refreshShellUI(rebuildTab = true) } },
                    BentoTileSpec(
                        "🪷", "Charity Trust", DesiPhilanthropyTrust.getSummary(save),
                        badge = "KARMA ${engine.getKarma()}%",
                        accentColor = DesiTheme.GOLD
                    ) { DesiPhilanthropyTrust.openPhilanthropyHub(activity, engine) { refreshShellUI(rebuildTab = true) } }
                )
            )
        }

        // Section 4: Shadow World, Central Jail, Time Machine & Settings
        if (exploreFilter == "ALL" || exploreFilter == "SHADOW") {
            addSectionHeader(col, "SHADOW WORLD, TIME MACHINE & SYSTEM", "Syndicate map, prison breaks, rewind & luxury themes")

            DesiTheme.addBentoGrid(
                activity,
                col,
                listOf(
                    BentoTileSpec(
                        "🧛", "Night-Lord Mode", DesiNightLord.getSummary(save),
                        badge = if (DesiNightLord.isNightLord(save)) "IMMORTAL" else "SHADOW",
                        accentColor = DesiTheme.STAT_HEALTH
                    ) { DesiNightLord.openNightLordHub(activity, engine) { refreshShellUI(rebuildTab = true) } },
                    BentoTileSpec(
                        "♛", "Syndicate Map", DesiSyndicateEmpire.getSummary(save),
                        badge = "60FPS MAP",
                        accentColor = DesiTheme.STAT_HEALTH
                    ) { DesiSyndicateEmpire.openSyndicateHub(activity, engine) { refreshShellUI(rebuildTab = true) } },
                    BentoTileSpec(
                        "⛓️", "Central Jail", "Yard weights, IPC library, bail & stealth escape",
                        badge = "ESCAPE",
                        accentColor = DesiTheme.SAFFRON
                    ) { DesiPrisonArena.openCentralJailHub(activity, engine) { refreshShellUI(rebuildTab = true) } },
                    BentoTileSpec(
                        "💻", "Cyber Grid", DesiCyberOps.getSummary(save),
                        badge = "60FPS HACK",
                        accentColor = DesiTheme.STAT_SMARTS
                    ) { DesiCyberOps.openCyberGridHub(activity, engine) { refreshShellUI(rebuildTab = true) } },
                    BentoTileSpec(
                        "🔐", "Vault Lockpick", "60fps rotating ring heist — crack 3 pins!",
                        badge = "HEIST",
                        accentColor = DesiTheme.GOLD
                    ) { if (DesiWorldSync.guardFreeCitizen(activity, engine, "Vault Lockpick Heist")) DesiMiniGames.openVaultLockpickHeist(activity, engine) { refreshShellUI(rebuildTab = true) } },
                    BentoTileSpec(
                        "⚖️", "High Court Hub", "Expunge criminal record, law study & legal aid",
                        badge = "LEGAL",
                        accentColor = DesiTheme.STAT_SMARTS
                    ) { DesiRealismManager.openLegalAndBailHub(activity, engine) { refreshShellUI(rebuildTab = true) } },
                    BentoTileSpec(
                        "⏳", "Time Machine", "Warp backward up to 3 years with 60fps vortex",
                        badge = "UNDO 3Y",
                        accentColor = DesiTheme.GOLD
                    ) { openTimeMachine() },
                    BentoTileSpec(
                        "⚡", "Desi God Mode", "Free stat editor, custom hometown & talent swap!",
                        badge = "FREE",
                        accentColor = DesiTheme.GOLD
                    ) { DesiGodMode.openGodModeStudio(activity, engine) { refreshShellUI(rebuildTab = true) } },
                    BentoTileSpec(
                        "🎨", "Theme Studio", DesiTheme.activePalette.title,
                        badge = "4 THEMES",
                        accentColor = DesiTheme.STAT_LOOKS
                    ) { openThemeSwitcherSheet() },
                    BentoTileSpec(
                        "💾", "5 Save Slots", "Backup & switch between 5 concurrent lives",
                        badge = "SLOTS",
                        accentColor = DesiTheme.STAT_HAPPY
                    ) {
                        engine.saveGame()
                        SaveSlotManager.openSlotsDialog(activity) {
                            bridge.resetCachedManagers()
                            engine.loadGame()
                            refreshShellUI(rebuildTab = true)
                        }
                    },
                    BentoTileSpec(
                        "🌟", "Life Profile", "${engine.getLifeRankTitle()} • ${engine.getLifeScore()}/1000",
                        badge = "RADAR",
                        accentColor = DesiTheme.GOLD
                    ) { showFullStatsSheet() }
                )
            )
        }

        return ScrollView(activity).apply {
            isVerticalScrollBarEnabled = false
            addView(col)
        }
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
    // 4. CORE AGE-UP ENGINE LOOP (SEASONS + SCENARIOS + MORTALITY + CELEBRATION)
    // =========================================================================

    private fun triggerAgeUp(monthsToAdvance: Int) {
        if (monthsToAdvance >= 12 || engine.ageMonths == 11) {
            DesiTimeMachine.captureSnapshot(activity, engine)
        }
        val prevCash = engine.money
        val prevAge = engine.age
        var birthdayReached = false
        val examHighlights = mutableListOf<String>()

        repeat(monthsToAdvance) {
            if (engine.age >= 18) {
                bridge.runMonthlyFinanceAndEmployment(engine.age * 12 + engine.ageMonths + 1)
            }
            engine.ageMonths++
            if (monthsToAdvance == 1 && engine.ageMonths % 3 == 0) {
                DesiEconomyNewsEngine.advanceSeasonMonthly(engine.save)
            }
            if (engine.ageMonths >= 12) {
                engine.ageMonths = 0
                engine.age++
                birthdayReached = true
                bridge.runAnnualAssetsAndFinance()
                examHighlights.addAll(engine.processAnnualBirthdayInternals())
            }
            engine.saveGame()
        }

        activeTab = Tab.LIFE
        refreshShellUI(rebuildTab = true)

        val netCashDelta = engine.money - prevCash
        if (netCashDelta != 0) {
            deltaOverlay?.showDelta(StatDelta(cashDelta = netCashDelta))
            if (netCashDelta >= 10_000) {
                coinFountainOverlay?.triggerShower(if (netCashDelta >= 1_00_000) 20 else 12)
            }
        }

        if (birthdayReached) {
            ageFlashOverlay?.flashAge(engine.age, engine.getSeason().emoji)
            DesiSoundFX.coin()
            val causeOfDeath = engine.checkDeath()
            if (causeOfDeath != null) {
                triggerDeathAndLegacy(causeOfDeath)
                return
            }

            if (engine.age == 18 || engine.age == 21 || engine.age == 50 || engine.age % 10 == 0 || examHighlights.isNotEmpty()) {
                burstView?.triggerBurst()
                LiveAnimations.hapticCelebrate(burstView)
            }

            val claimableCh = DesiChallengesManager.getClaimableChallengeCount(activity, engine)
            val unclaimed = DesiRealismManager.getUnclaimedGoalCount(engine)
            if (claimableCh > 0) {
                showBanner("🏅 Challenge Complete! Claim your permanent Trophy!", DesiTheme.GOLD)
            } else if (unclaimed > 0) {
                showBanner("🎁 You have $unclaimed Bucket List reward(s) ready to claim!", DesiTheme.STAT_HAPPY)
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
            if (engine.age >= 1 && (engine.ageMonths % 3 == 0)) {
                triggerInteractiveScenario()
            } else if (prevAge == engine.age) {
                deltaOverlay?.showDelta(StatDelta(highlightText = engine.getFormattedAge()))
            }
        }
    }


    private fun triggerDeathAndLegacy(causeOfDeath: String) {
        if (deathModalShown) return
        deathModalShown = true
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
                    showBanner("👑 Generation #$nextGeneration begins!", DesiTheme.GOLD)
                }

                override fun onStartFreshLife() {
                    showCharacterCreator()
                }
            }
        )
    }

    private fun runPostBirthdayEvents() {
        bridge.runAnnualHealthAndMentalCheck(
            onWarning = { warn ->
                if (!warn.isNullOrBlank()) {
                    showBanner(warn, DesiTheme.STAT_HEALTH)
                }
            },
            onDone = {
                refreshShellUI(rebuildTab = true)
                triggerInteractiveScenario()
            }
        )
    }

    private fun triggerInteractiveScenario() {
        val scenario = IndianScenarioEngine.pickScenarioForAge(engine)
        if (scenario != null) {
            DesiTheme.showScenarioModal(activity, engine, scenario) { outcome ->
                refreshShellUI(rebuildTab = true)
                showBanner(outcome, DesiTheme.GOLD)
            }
        }
    }

    // =========================================================================
    // 5. KOTLIN ENGINE MODULE LAUNCHERS & ANIMATED RADIAL PROFILE SHEET
    // =========================================================================

    private fun openFameStudio() {
        if (!DesiWorldSync.guardFreeCitizen(activity, engine, "Fame & Creator Studio")) return
        FameCreatorManager.openCreatorStudio(
            activity, engine.save, engine.age, engine.money, engine.happiness
        ) { newMoney, newHappiness, eventText ->
            engine.applyExternalDelta(newMoney, engine.health, newHappiness, null, "🎬 $eventText")
            refreshShellUI(rebuildTab = true)
        }
    }

    private fun openNriEmigration() {
        if (!DesiWorldSync.guardFreeCitizen(activity, engine, "NRI Visa & Emigration")) return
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

    private fun showEconomyPulseSheet() {
        DesiTheme.showInfoSheet(
            activity,
            "📰 Live Indian Economy & Market Pulse",
            DesiEconomyNewsEngine.buildEconomyReport(engine)
        )
    }

    private fun showTopMenuSheet() {
        DesiTheme.showChoiceSheet(
            activity,
            "🇮🇳 DESILIFE MENU",
            "${engine.playerName} • ${engine.getLifeRankTitle()} (${engine.getLifeScore()}/1000)",
            listOf(
                DesiDialogChoice("⏳", "Desi Time Machine (Rewind)", "Jump back up to 3 years with reverse-clock warp!") {
                    openTimeMachine()
                },
                DesiDialogChoice("⚡", "Desi God Mode & Custom Hometown", "Edit stats, custom hometown city, talent & bonds (100% Free)") {
                    DesiGodMode.openGodModeStudio(activity, engine) { refreshShellUI(rebuildTab = true) }
                },
                DesiDialogChoice("🎨", "Royal UI Theme (${DesiTheme.activePalette.title})", "4 live luxury Indian palettes — updates instantly") {
                    openThemeSwitcherSheet()
                },
                DesiDialogChoice("🏅", "Indian Challenges & Trophies", "Permanent multi-step BitLife challenges") {
                    DesiChallengesManager.openChallengesHub(activity, engine) { refreshShellUI(rebuildTab = true) }
                },
                DesiDialogChoice("🌳", "Visual Family Dynasty Tree", "Interactive bloodline & heirs visualization") {
                    showDynastyTreeSheet()
                },
                DesiDialogChoice("🏆", "Desi Bucket List Goals", "Claim rewards for unlocked life milestones") {
                    DesiRealismManager.openBucketListHub(activity, engine) { refreshShellUI(rebuildTab = true) }
                },
                DesiDialogChoice("💾", "Save / Load Slots (5 Lives)", "Backup or switch between saved lives") {
                    engine.saveGame()
                    SaveSlotManager.openSlotsDialog(activity) {
                        bridge.resetCachedManagers()
                        engine.loadGame()
                        refreshShellUI(rebuildTab = true)
                    }
                },
                DesiDialogChoice("📰", "Live Indian Economy Report", "Sensex, 24K Gold, Silver & macro phase") {
                    showEconomyPulseSheet()
                },
                DesiDialogChoice("📜", "Last Will & Heirs", "Configure inheritance & view children") {
                    LegacyRibbonManager.openLegacyHub(activity, engine.save)
                },
                DesiDialogChoice("🏅", "Ribbons & Hall of Fame", "See unlocked Indian life ribbons") {
                    LegacyRibbonManager.showHallOfFameDialog(activity)
                },
                DesiDialogChoice("📊", "Net Worth Balance Sheet", "All assets, bullion, investments & debts") {
                    showNetWorthSheet()
                },
                DesiDialogChoice("🌟", "Life Score & Character Profile", "Animated Life Score ring & hidden stats") {
                    showFullStatsSheet()
                },
                DesiDialogChoice(
                    if (DesiPremiumFx.ultraFxEnabled) "✨" else "🔋",
                    if (DesiPremiumFx.ultraFxEnabled) "Ultra Live FX: ON (Frosted Blur & 60fps)" else "Ultra Live FX: Battery Saver",
                    "GPU blur, 24K shimmer, coin fountains, ECG & stardust taps"
                ) {
                    val next = !DesiPremiumFx.ultraFxEnabled
                    DesiPremiumFx.ultraFxEnabled = next
                    if (!next) DesiPremiumFx.clearAllBlur()
                    activity.getSharedPreferences(DesiLifeProfile.PERMANENT_PREFS, Activity.MODE_PRIVATE)
                        .edit().putBoolean("ui_ultra_fx", next).apply()
                    showBanner(if (next) "✨ Ultra Live FX Enabled!" else "🔋 Switched to Battery Saver FX")
                    refreshShellUI(rebuildTab = true)
                },
                DesiDialogChoice(if (engine.isSoundEnabled()) "🔊" else "🔇", if (engine.isSoundEnabled()) "Sound FX: ON (Tap to Mute)" else "Sound FX: OFF (Tap to Enable)", "Tactile taps, coin chimes & milestone fanfare") {
                    val on = engine.toggleSoundEnabled()
                    DesiSoundFX.enabled = on
                    showBanner(if (on) "🔊 Sound FX Enabled" else "🔇 Sound FX Muted")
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

    /**
     * Premium Character Profile Sheet featuring the Animated Radial Life-Score Ring (0–1000).
     */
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
        ) + "\nBullion Locker: ${DesiLifeProfile.formatInr(engine.getBullionValueInr())}" +
            "\nHousing Tier: ${DesiRealismManager.getLifestyleTierName(engine.save)}" +
            "\nHighest Skill: Lv ${DesiRealismManager.getHighestSkillLevel(engine.save)}/10"

        val dialog = Dialog(activity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val card = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            background = DesiTheme.rounded(DesiTheme.BG_SURFACE, 24, activity, strokeColor = DesiTheme.GOLD, strokeDp = 1)
            setPadding(DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 18), DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 18))

            addView(DesiTheme.label(activity, engine.getLifeRankTitle(), 17f, DesiTheme.GOLD, bold = true, gravity = Gravity.CENTER))

            val visualRow = LinearLayout(activity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
                val ring = RadialScoreRingView(activity).apply {
                    setScore(engine.getLifeScore(), "SCORE")
                }
                addView(ring, LinearLayout.LayoutParams(DesiTheme.dp(activity, 108), DesiTheme.dp(activity, 108)).apply {
                    setMargins(0, 0, DesiTheme.dp(activity, 6), 0)
                })
                val radar = StatPentagonRadarView(activity).apply {
                    setStats(engine.happiness, engine.health, engine.intelligence, engine.getLooks(), engine.getFame())
                }
                addView(radar, LinearLayout.LayoutParams(DesiTheme.dp(activity, 178), DesiTheme.dp(activity, 152)))
            }
            addView(visualRow, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, DesiTheme.dp(activity, 6), 0, DesiTheme.dp(activity, 4)) })

            val scroll = ScrollView(activity).apply {
                val body = DesiTheme.label(activity, summary, 13.5f, DesiTheme.TEXT_PRIMARY).apply {
                    setLineSpacing(4f, 1.15f)
                    setPadding(0, DesiTheme.dp(activity, 6), 0, DesiTheme.dp(activity, 14))
                }
                addView(body)
            }
            val maxH = (activity.resources.displayMetrics.heightPixels * 0.42f).toInt()
            addView(scroll, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
            scroll.post {
                if (scroll.height > maxH) {
                    scroll.layoutParams = scroll.layoutParams.apply { height = maxH }
                }
            }

            addView(DesiTheme.primaryButton(activity, "CLOSE") { dialog.dismiss() }, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ))
        }

        val wrap = LinearLayout(activity).apply {
            setPadding(DesiTheme.dp(activity, 16), DesiTheme.dp(activity, 16), DesiTheme.dp(activity, 16), DesiTheme.dp(activity, 16))
            addView(card, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
        }
        dialog.setContentView(wrap)
        dialog.window?.setLayout(
            (activity.resources.displayMetrics.widthPixels * 0.94f).toInt(),
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        dialog.show()
        LiveAnimations.popIn(card)
    }



    private fun openTimeMachine() {
        DesiTimeMachine.openTimeMachineHub(activity, engine) { rewoundAge ->
            bridge.resetCachedManagers()
            engine.loadGame()
            lastDisplayedCash = engine.money
            activeTab = Tab.LIFE
            refreshShellUI(rebuildTab = true)
            timeWarpOverlay?.triggerWarp(rewoundAge)
            LiveAnimations.hapticCelebrate(timeWarpOverlay)
            DesiSoundFX.celebrate()
            showBanner("⏳ Time Warped Back to Age $rewoundAge!", DesiTheme.GOLD)
        }
    }

    private fun openThemeSwitcherSheet() {
        val choices = DesiPalette.entries.map { pal ->
            val activeTag = if (pal == DesiTheme.activePalette) " ✓ ACTIVE" else ""
            DesiDialogChoice(pal.emoji, "${pal.title}$activeTag", "Tap to apply this luxury palette live") {
                DesiTheme.applyPalette(pal, activity)
                configureSystemBars()
                openShell(activeTab)
                showBanner("${pal.emoji} Applied ${pal.title} Theme!", DesiTheme.GOLD)
            }
        }
        DesiTheme.showChoiceSheet(
            activity,
            "🎨 ROYAL UI THEME STUDIO",
            "Instantly transform DesiLife's glass, gold accents & system bars",
            choices
        )
    }

    private fun showDynastyTreeSheet() {
        val hof = LegacyRibbonManager.getHallOfFame(activity)
        val ancestor = if (hof.isNotEmpty()) {
            "Gen #${hof.first().generation}: ${hof.first().fullName}"
        } else {
            "${engine.family} Roots (${engine.city.substringBefore(",")})"
        }
        val partner = (engine.save.getString("kt_partner_name", "") ?: "").ifEmpty {
            engine.save.getString("family_spouse_name", "") ?: ""
        }
        val children = LegacyRibbonManager.parseChildren(engine.save).map { "${it.name} (${it.age})" }
        val pet = engine.save.getString("kt_pet_name", "") ?: ""

        val dialog = Dialog(activity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val card = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            background = DesiTheme.rounded(DesiTheme.BG_SURFACE, 24, activity, strokeColor = DesiTheme.GOLD, strokeDp = 1)
            setPadding(DesiTheme.dp(activity, 18), DesiTheme.dp(activity, 18), DesiTheme.dp(activity, 18), DesiTheme.dp(activity, 16))

            addView(DesiTheme.label(activity, "🌳 FAMILY DYNASTY TREE", 17f, DesiTheme.GOLD, bold = true))
            addView(DesiTheme.label(
                activity,
                "Generation #${engine.getGeneration()}  •  ${hof.size} Past Legend(s) in Hall of Fame",
                11.5f,
                DesiTheme.TEXT_SECONDARY
            ).apply { setPadding(0, DesiTheme.dp(activity, 2), 0, DesiTheme.dp(activity, 10)) })

            val treeView = DynastyTreeCanvasView(activity).apply {
                background = DesiTheme.rounded(DesiTheme.BG_CARD, 18, activity, strokeColor = DesiTheme.BORDER_SUBTLE)
                setDynasty(
                    ancestor = ancestor,
                    selfName = "${engine.playerName} (${engine.age})",
                    partner = partner,
                    children = children,
                    pet = pet
                )
            }
            addView(treeView, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                DesiTheme.dp(activity, 290)
            ).apply { setMargins(0, 0, 0, DesiTheme.dp(activity, 14)) })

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
        dialog.show()
        LiveAnimations.popIn(card)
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

        val bullion = engine.getBullionValueInr()
        val startupEq = engine.getStartupEquityInr()
        val luxuryVal = engine.getLuxuryCollectionInr()
        val museumVal = engine.getMuseumCollectionInr()
        val dematVal = engine.getWealthPortfolioInr()
        val landlordVal = engine.getLandlordPortfolioInr()
        val vaultDeps = engine.getVaultDepositsInr()
        val vaultLoan = engine.getVaultLoanDebtInr()
        val franchiseVal = engine.getFranchiseValuationInr()
        val filmStudioVal = engine.getFilmStudioValuationInr()
        val wildReserveVal = engine.getWildlifeReserveValuationInr()
        val ashramVal = engine.getYogaAshramValuationInr()
        val musicLabelVal = engine.getMusicLabelValuationInr()
        val outdoorVal = engine.getOutdoorGearValuationInr()
        val coutureVal = engine.getCoutureLabelValuationInr()
        val royalTrustVal = engine.getRoyalTrustValuationInr()
        val cruiseVal = engine.getCruiseVesselValuationInr()
        val personal = engine.save.getInt("houseValue", 0).coerceAtLeast(0).toLong() +
            engine.save.getInt("vehicleValue", 0).coerceAtLeast(0).toLong()

        val loanPrefs = activity.getSharedPreferences("desilife_loan_data", Activity.MODE_PRIVATE)
        val debt = engine.save.getInt("loanDebt", 0).coerceAtLeast(0).toLong() +
            engine.save.getInt("business_loan", 0).coerceAtLeast(0).toLong() +
            loanPrefs.getLong("outstanding", 0L).coerceAtLeast(0L)

        val totalAssets = cash + bank + vaultDeps + inv + dematVal + landlordVal + props + biz + franchiseVal + filmStudioVal + wildReserveVal + ashramVal + musicLabelVal + outdoorVal + coutureVal + royalTrustVal + cruiseVal + bullion + startupEq + luxuryVal + museumVal + personal
        val totalDebt = debt + vaultLoan
        val netWorth = DesiWorldSync.computeTrueTotalNetWorth(activity, engine.save, engine.money)
        val inr = NumberFormat.getCurrencyInstance(Locale("en", "IN"))

        val report = buildString {
            append("ASSETS\n")
            append("• Cash on Hand: ${inr.format(cash)}\n")
            append("• Desi Vault FDs & PPF: ${inr.format(vaultDeps)}\n")
            append("• Legacy Bank Balances: ${inr.format(bank)}\n")
            append("• Dalal Street Terminal Portfolio: ${inr.format(dematVal)}\n")
            append("• Legacy Investments & Stocks: ${inr.format(inv)}\n")
            append("• 24K Gold & Silver Locker: ${inr.format(bullion)}\n")
            append("• Landlord Real Estate Empire: ${inr.format(landlordVal)}\n")
            append("• Legacy Properties: ${inr.format(props)}\n")
            append("• Royal Garage, Villas & Jets: ${inr.format(luxuryVal)}\n")
            append("• Private Museum & Rare Relics: ${inr.format(museumVal)}\n")
            append("• Unicorn Startup Equity: ${inr.format(startupEq)}\n")
            append("• Retail Franchise Empire: ${inr.format(franchiseVal)}\n")
            append("• Film Production Studio: ${inr.format(filmStudioVal)}\n")
            append("• Wildlife Safari Reserve: ${inr.format(wildReserveVal)}\n")
            append("• Yoga Ashram Trust: ${inr.format(ashramVal)}\n")
            append("• Record Label & Music Catalogue: ${inr.format(musicLabelVal)}\n")
            append("• Overland Caravan & Outdoor Gear: ${inr.format(outdoorVal)}\n")
            append("• Luxury Couture Fashion House: ${inr.format(coutureVal)}\n")
            append("• Royal Princely Palace Trust: ${inr.format(royalTrustVal)}\n")
            append("• Luxury Cruise Liner / Yacht: ${inr.format(cruiseVal)}\n")
            append("• Legacy Businesses: ${inr.format(biz)}\n")
            append("• House & Vehicles: ${inr.format(personal)}\n")
            append("Total Assets: ${inr.format(totalAssets)}\n\n")
            append("LIABILITIES\n")
            append("• Outstanding Loans & Credit: ${inr.format(totalDebt)}\n\n")
            append("NET WORTH: ${inr.format(netWorth)}")
        }
        val dialog = Dialog(activity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val card = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            background = DesiTheme.rounded(DesiTheme.BG_SURFACE, 24, activity, strokeColor = DesiTheme.GOLD, strokeDp = 1)
            setPadding(DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 18), DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 18))

            addView(DesiTheme.label(activity, "📊 NET WORTH & WEALTH GRAPH", 17f, DesiTheme.GOLD, bold = true))
            addView(DesiTheme.label(activity, "Live Net Worth Trajectory Across Ages", 11.5f, DesiTheme.TEXT_SECONDARY).apply {
                setPadding(0, DesiTheme.dp(activity, 2), 0, DesiTheme.dp(activity, 8))
            })

            val sparkline = WealthSparklineView(activity).apply {
                background = DesiTheme.rounded(DesiTheme.BG_CARD, 16, activity, strokeColor = DesiTheme.BORDER_SUBTLE)
                setHistory(engine.getNetWorthHistory())
            }
            addView(sparkline, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                DesiTheme.dp(activity, 118)
            ).apply { setMargins(0, 0, 0, DesiTheme.dp(activity, 12)) })

            val scroll = ScrollView(activity).apply {
                val body = DesiTheme.label(activity, report, 13.5f, DesiTheme.TEXT_PRIMARY).apply {
                    setLineSpacing(4f, 1.15f)
                    setPadding(0, 0, 0, DesiTheme.dp(activity, 14))
                }
                addView(body)
            }
            val maxH = (activity.resources.displayMetrics.heightPixels * 0.36f).toInt()
            addView(scroll, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
            scroll.post {
                if (scroll.height > maxH) {
                    scroll.layoutParams = scroll.layoutParams.apply { height = maxH }
                }
            }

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
        dialog.show()
        LiveAnimations.popIn(card)
    }
}
