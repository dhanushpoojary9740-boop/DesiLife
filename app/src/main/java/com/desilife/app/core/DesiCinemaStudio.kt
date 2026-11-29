package com.desilife.app.core

import android.animation.ValueAnimator
import android.app.Activity
import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.Window
import android.view.animation.DecelerateInterpolator
import android.widget.LinearLayout
import android.widget.TextView
import com.desilife.app.engine.DesiLifeProfile
import com.desilife.app.engine.SpecialTalent
import com.desilife.app.ui.DesiDialogChoice
import com.desilife.app.ui.DesiTheme
import com.desilife.app.ui.LiveAnimations
import kotlin.random.Random

object DesiCinemaStudio {

    private val INDUSTRIES = listOf(
        "🎬 Sandalwood (Kannada Cinema)",
        "🎥 Bollywood (Hindi Cinema)",
        "🔥 Tollywood (Telugu Cinema)",
        "🎭 Kollywood (Tamil Cinema)",
        "📺 Pan-India OTT Web Series"
    )

    private val GENRES = listOf(
        Triple("💥", "Mass Action Entertainer", 1.35),
        Triple("❤️", "Romantic Comedy / Love Story", 1.05),
        Triple("🕵️", "Crime & Psycho Thriller", 1.15),
        Triple("🏹", "Mythological / Historical Epic", 1.55),
        Triple("🎭", "Realistic Drama / Biopic", 0.95)
    )

    private val FILM_PREFIXES = listOf(
        "Kantara", "Vikram", "Shiddat", "Yodha", "Raja", "KGF", "Surya",
        "Dil", "Mafia", "Agni", "Namma", "Karavali", "Rudra", "Baasha"
    )
    private val FILM_SUFFIXES = listOf(
        "Returns", "Chronicles", "Rising", "Legacy", "Express", "Empire",
        "Chapter 2", "Diaries", "Rebellion", "Saga", "Reloaded", "Forever"
    )

    fun getActorTier(engine: DesiEngine): Int = engine.save.getInt("kt_cinema_tier", 0)

    fun getActorTierTitle(tier: Int): String = when (tier) {
        1 -> "Junior Artist"
        2 -> "Supporting Actor"
        3 -> "Lead Star"
        4 -> "Pan-India Superstar"
        else -> "Not Signed"
    }

    fun getSummary(engine: DesiEngine): String {
        val tier = getActorTier(engine)
        val films = engine.save.getInt("kt_cinema_films", 0)
        val awards = engine.save.getInt("kt_cinema_awards", 0)
        return if (tier == 0) {
            "Audition for Sandalwood, Bollywood, Tollywood, OTT & Music!"
        } else {
            "${getActorTierTitle(tier)} • $films Film(s) • 🏆 $awards Award(s)"
        }
    }

    fun openStudioHub(activity: Activity, engine: DesiEngine, onDone: () -> Unit) {
        if (engine.age < 16) {
            DesiTheme.showInfoSheet(activity, "🎬 Indian Cinema & OTT Studio", "Auditions & music releases unlock at age 16!")
            return
        }

        val save = engine.save
        val tier = getActorTier(engine)
        val films = save.getInt("kt_cinema_films", 0)
        val hits = save.getInt("kt_cinema_hits", 0)
        val awards = save.getInt("kt_cinema_awards", 0)
        val singles = save.getInt("kt_music_singles", 0)
        val industry = save.getString("kt_cinema_industry", "Not joined") ?: "Not joined"

        val subtitle = if (tier == 0) {
            "Looks: ${engine.getLooks()}% • Fame: ${engine.getFame()}% • Talent: ${engine.getTalent().displayName}"
        } else {
            "$industry • ${getActorTierTitle(tier)} • $films Films ($hits Hits) • 🏆 $awards Awards"
        }

        val choices = mutableListOf<DesiDialogChoice>()

        if (tier == 0) {
            choices.add(
                DesiDialogChoice("🎭", "Audition for Film / OTT Industry", "Choose Sandalwood, Bollywood, Tollywood, Kollywood or OTT") {
                    openIndustrySelection(activity, engine, onDone)
                }
            )
        } else {
            choices.add(
                DesiDialogChoice("🎥", "Sign & Release a New Film / OTT Series", "Live Box Office Collection reveal + ₹ fee & profit share!") {
                    openFilmGenrePicker(activity, engine, onDone)
                }
            )
            if (tier < 4) {
                choices.add(
                    DesiDialogChoice("⭐", "Pitch for Promotion → ${getActorTierTitle(tier + 1)}", "Requires strong hits, Fame & Looks") {
                        attemptTierUpgrade(activity, engine, onDone)
                    }
                )
            }
            choices.add(
                DesiDialogChoice("🔄", "Cross Over to Another Industry", "Expand your Pan-India market reach") {
                    openIndustrySelection(activity, engine, onDone)
                }
            )
        }

        choices.add(
            DesiDialogChoice("🎵", "Drop a Kannada / Hindi Indie Music Single", "Singles released: $singles • Earns streaming royalties & Fame") {
                releaseMusicSingle(activity, engine, onDone)
            }
        )

        choices.add(
            DesiDialogChoice("🏆", "View Filmography & Box Office Records", "Total Box Office: ₹${save.getLong("kt_cinema_total_bo_cr", 0L)} Cr") {
                val totalCr = save.getLong("kt_cinema_total_bo_cr", 0L)
                val bestCr = save.getLong("kt_cinema_best_bo_cr", 0L)
                val bestTitle = save.getString("kt_cinema_best_title", "None yet") ?: "None yet"
                val report = buildString {
                    append("Industry: $industry\n")
                    append("Star Rank: ${getActorTierTitle(tier)}\n")
                    append("Films Released: $films\n")
                    append("Box Office Hits: $hits\n")
                    append("National / Film Awards: 🏆 $awards\n")
                    append("Music Singles Dropped: 🎵 $singles\n\n")
                    append("Career Box Office Gross: ₹$totalCr Crore\n")
                    append("Biggest Blockbuster: $bestTitle (₹$bestCr Cr)")
                }
                DesiTheme.showInfoSheet(activity, "🎬 Star Filmography & Records", report)
            }
        )

        DesiTheme.showChoiceSheet(activity, "🎬 INDIAN CINEMA, OTT & MUSIC", subtitle, choices)
    }

    private fun openIndustrySelection(activity: Activity, engine: DesiEngine, onDone: () -> Unit) {
        val choices = INDUSTRIES.map { ind ->
            DesiDialogChoice("🎬", ind, "Audition & sign talent contract") {
                val isActorTalent = engine.getTalent() == SpecialTalent.ACTING
                val chance = (36 + engine.getLooks() / 2 + engine.getFame() / 3 + if (isActorTalent) 26 else 0).coerceIn(25, 96)
                val currentTier = getActorTier(engine)
                if (currentTier > 0 || Random.nextInt(100) < chance) {
                    val newTier = maxOf(1, currentTier)
                    engine.save.edit()
                        .putString("kt_cinema_industry", ind.substringAfter(" "))
                        .putInt("kt_cinema_tier", newTier)
                        .apply()
                    engine.applyDelta(
                        fameDelta = 6,
                        happinessDelta = 12,
                        logText = "🎬 Cast in ${ind.substringAfter(" ")} as a ${getActorTierTitle(newTier)}!",
                        celebrate = "CASTING CONFIRMED!"
                    )
                    onDone()
                } else {
                    engine.applyDelta(
                        happinessDelta = -4,
                        stressDelta = 4,
                        logText = "🎭 Auditioned for ${ind.substringAfter(" ")} — directors asked to improve Looks/Fame."
                    )
                    DesiTheme.showInfoSheet(activity, "Audition Feedback", "Tough competition! Boost your Looks (Salon/Gym) or Fame and audition again.")
                    onDone()
                }
            }
        }
        DesiTheme.showChoiceSheet(activity, "🎭 CHOOSE YOUR INDUSTRY", "Pick where you want to build your cinema empire", choices)
    }

    private fun openFilmGenrePicker(activity: Activity, engine: DesiEngine, onDone: () -> Unit) {
        if (engine.save.getBoolean("kt_cinema_shot_year", false)) {
            DesiTheme.showInfoSheet(activity, "Shooting Schedule Full", "You already released a major film/series this year. Age up for your next release!")
            return
        }
        val choices = GENRES.map { (ico, genre, mult) ->
            DesiDialogChoice(ico, genre, "Box-office potential multiplier: ${mult}x") {
                shootAndReleaseFilm(activity, engine, genre, mult, onDone)
            }
        }
        DesiTheme.showChoiceSheet(activity, "🎥 PICK YOUR NEXT SCRIPT", "Choose the genre for your upcoming release", choices)
    }

    private fun shootAndReleaseFilm(
        activity: Activity,
        engine: DesiEngine,
        genre: String,
        genreMult: Double,
        onDone: () -> Unit
    ) {
        val save = engine.save
        save.edit().putBoolean("kt_cinema_shot_year", true).apply()

        val tier = getActorTier(engine).coerceAtLeast(1)
        val isActor = engine.getTalent() == SpecialTalent.ACTING
        val filmTitle = "${FILM_PREFIXES.random()} ${FILM_SUFFIXES.random()}"

        val qualityScore = (
            (engine.getLooks() * 0.30) +
                (engine.getFame() * 0.35) +
                (engine.intelligence * 0.15) +
                (if (isActor) 18.0 else 0.0) +
                Random.nextInt(5, 38)
            ).toInt().coerceIn(15, 115)

        val baseCr = when (tier) {
            1 -> Random.nextInt(4, 22)
            2 -> Random.nextInt(15, 65)
            3 -> Random.nextInt(45, 210)
            else -> Random.nextInt(120, 560)
        }
        val grossCr = (baseCr * genreMult * (qualityScore / 68.0)).toInt().coerceAtLeast(3)

        val verdict = when {
            grossCr >= 400 -> "👑 ALL-TIME INDUSTRY HIT!"
            grossCr >= 180 -> "🔥 PAN-INDIA BLOCKBUSTER!"
            grossCr >= 75 -> "🎉 SUPER HIT!"
            grossCr >= 30 -> "✅ SEMI-HIT"
            else -> "📉 BOX OFFICE FLOP"
        }

        val wonAward = qualityScore >= 92 && grossCr >= 70
        val remuneration = when (tier) {
            1 -> Random.nextInt(1_50_000, 4_50_000)
            2 -> Random.nextInt(8_00_000, 25_00_000)
            3 -> Random.nextInt(40_00_000, 1_50_00_000)
            else -> Random.nextInt(2_00_00_000, 6_00_00_000)
        }
        val profitBonus = if (grossCr >= 100) (grossCr * 45_000L).coerceAtMost(3_50_00_000L).toInt() else 0
        val totalPay = (remuneration.toLong() + profitBonus).coerceAtMost(9_00_00_000L).toInt()

        val totalFilms = save.getInt("kt_cinema_films", 0) + 1
        val totalHits = save.getInt("kt_cinema_hits", 0) + if (grossCr >= 75) 1 else 0
        val totalAwards = save.getInt("kt_cinema_awards", 0) + if (wonAward) 1 else 0
        val careerBo = save.getLong("kt_cinema_total_bo_cr", 0L) + grossCr
        val prevBest = save.getLong("kt_cinema_best_bo_cr", 0L)

        val editor = save.edit()
            .putInt("kt_cinema_films", totalFilms)
            .putInt("kt_cinema_hits", totalHits)
            .putInt("kt_cinema_awards", totalAwards)
            .putLong("kt_cinema_total_bo_cr", careerBo)
        if (grossCr > prevBest) {
            editor.putLong("kt_cinema_best_bo_cr", grossCr.toLong())
            editor.putString("kt_cinema_best_title", filmTitle)
        }
        editor.apply()

        val fameDelta = when {
            grossCr >= 350 -> 18
            grossCr >= 150 -> 12
            grossCr >= 60 -> 7
            grossCr >= 25 -> 3
            else -> -3
        }
        val happyDelta = if (grossCr >= 60) 12 else -4

        // Show Live Animated Box Office Opening Ticker Modal!
        showLiveBoxOfficeModal(
            activity = activity,
            filmTitle = filmTitle,
            genre = genre,
            grossCr = grossCr,
            verdict = verdict,
            wonAward = wonAward,
            totalPay = totalPay
        ) {
            engine.applyDelta(
                cashDelta = totalPay,
                fameDelta = fameDelta,
                happinessDelta = happyDelta,
                stressDelta = 5,
                logText = "🎬 Released '$filmTitle' ($genre) — ₹$grossCr Cr Worldwide ($verdict). Earned ${DesiLifeProfile.formatInr(totalPay.toLong())}." +
                    if (wonAward) " 🏆 Won Best Actor Award!" else "",
                celebrate = if (grossCr >= 150 || wonAward) verdict else null
            )
            onDone()
        }
    }

    private fun showLiveBoxOfficeModal(
        activity: Activity,
        filmTitle: String,
        genre: String,
        grossCr: Int,
        verdict: String,
        wonAward: Boolean,
        totalPay: Int,
        onCollect: () -> Unit
    ) {
        val dialog = Dialog(activity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        lateinit var counterText: TextView
        lateinit var verdictText: TextView
        lateinit var detailsText: TextView

        val card = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            background = DesiTheme.rounded(DesiTheme.BG_SURFACE, 24, activity, strokeColor = DesiTheme.GOLD, strokeDp = 1)
            setPadding(DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 18))

            addView(DesiTheme.pill(activity, "🎬 WORLDWIDE BOX OFFICE TRACKER", DesiTheme.BG_CARD_ALT, DesiTheme.GOLD, strokeColor = DesiTheme.BORDER_GOLD))

            addView(DesiTheme.label(activity, filmTitle.uppercase(), 21f, DesiTheme.TEXT_PRIMARY, bold = true, gravity = Gravity.CENTER).apply {
                setPadding(0, DesiTheme.dp(activity, 12), 0, DesiTheme.dp(activity, 2))
            })
            addView(DesiTheme.label(activity, genre, 12.5f, DesiTheme.TEXT_SECONDARY, gravity = Gravity.CENTER).apply {
                setPadding(0, 0, 0, DesiTheme.dp(activity, 14))
            })

            counterText = DesiTheme.label(activity, "₹0 Cr", 36f, DesiTheme.GOLD, bold = true, gravity = Gravity.CENTER).apply {
                background = DesiTheme.rounded(DesiTheme.BG_CARD, 18, activity, strokeColor = DesiTheme.BORDER_SUBTLE)
                setPadding(DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 14))
            }
            addView(counterText, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ))

            verdictText = DesiTheme.label(activity, "Counting Opening Weekend...", 15f, DesiTheme.STAT_HAPPY, bold = true, gravity = Gravity.CENTER).apply {
                setPadding(0, DesiTheme.dp(activity, 12), 0, DesiTheme.dp(activity, 6))
            }
            addView(verdictText)

            val awardLine = if (wonAward) "\n🏆 NATIONAL FILM AWARD WINNER!" else ""
            detailsText = DesiTheme.label(
                activity,
                "Your Fee + Profit Share: ${DesiLifeProfile.formatInr(totalPay.toLong())}$awardLine",
                13f,
                DesiTheme.TEXT_PRIMARY,
                gravity = Gravity.CENTER
            ).apply {
                alpha = 0f
                setPadding(0, 0, 0, DesiTheme.dp(activity, 16))
            }
            addView(detailsText)

            val collectBtn = DesiTheme.primaryButton(activity, "💰  COLLECT EARNINGS") {
                dialog.dismiss()
                onCollect()
            }
            addView(collectBtn, LinearLayout.LayoutParams(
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

        // Animate the live Crore collection climbing smoothly!
        ValueAnimator.ofInt(0, grossCr).apply {
            duration = 1400L
            interpolator = DecelerateInterpolator()
            addUpdateListener { anim ->
                val cur = anim.animatedValue as Int
                counterText.text = "₹$cur Crore"
                if (cur >= grossCr) {
                    verdictText.text = verdict
                    verdictText.setTextColor(if (grossCr >= 75) DesiTheme.GOLD else if (grossCr >= 30) DesiTheme.STAT_HAPPY else DesiTheme.STAT_HEALTH)
                    detailsText.animate().alpha(1f).setDuration(350L).start()
                    LiveAnimations.hapticCelebrate(counterText)
                }
            }
            start()
        }
    }

    private fun attemptTierUpgrade(activity: Activity, engine: DesiEngine, onDone: () -> Unit) {
        val tier = getActorTier(engine)
        val hits = engine.save.getInt("kt_cinema_hits", 0)
        val reqFame = tier * 20
        if (engine.getFame() < reqFame && hits < tier) {
            DesiTheme.showInfoSheet(
                activity,
                "Build More Buzz First",
                "To become a ${getActorTierTitle(tier + 1)}, reach at least $reqFame% Fame or deliver $tier Box Office Hit(s)."
            )
            return
        }
        val next = (tier + 1).coerceAtMost(4)
        engine.save.edit().putInt("kt_cinema_tier", next).apply()
        engine.applyDelta(
            fameDelta = 10,
            happinessDelta = 14,
            logText = "⭐ Promoted in Indian Cinema to ${getActorTierTitle(next)}!",
            celebrate = getActorTierTitle(next)
        )
        onDone()
    }

    private fun releaseMusicSingle(activity: Activity, engine: DesiEngine, onDone: () -> Unit) {
        if (engine.save.getBoolean("kt_music_dropped_year", false)) {
            DesiTheme.showInfoSheet(activity, "Album Cooldown", "You already released a music track this year. Age up for your next single!")
            return
        }
        engine.save.edit().putBoolean("kt_music_dropped_year", true).apply()
        val count = engine.save.getInt("kt_music_singles", 0) + 1
        engine.save.edit().putInt("kt_music_singles", count).apply()

        val chartTopper = Random.nextInt(100) < (24 + engine.getFame() / 3 + if (engine.getTalent() == SpecialTalent.ACTING) 18 else 0)
        val streamsLakhs = if (chartTopper) Random.nextInt(50, 450) else Random.nextInt(2, 35)
        val royalty = streamsLakhs * 6_500

        engine.applyDelta(
            cashDelta = royalty,
            fameDelta = if (chartTopper) 9 else 2,
            happinessDelta = if (chartTopper) 10 else 4,
            logText = "🎵 Dropped music single #$count (${streamsLakhs}L streams, +${DesiLifeProfile.formatInr(royalty.toLong())}).",
            celebrate = if (chartTopper) "CHART TOPPER!" else null
        )
        DesiTheme.showInfoSheet(
            activity,
            if (chartTopper) "🔥 CHART-TOPPING HIT!" else "🎵 Music Single Released",
            "Your track racked up $streamsLakhs Lakh streams across India!\nStreaming Royalties: ${DesiLifeProfile.formatInr(royalty.toLong())}"
        )
        onDone()
    }

    fun onAnnualReset(engine: DesiEngine) {
        engine.save.edit()
            .putBoolean("kt_cinema_shot_year", false)
            .putBoolean("kt_music_dropped_year", false)
            .apply()
    }
}
