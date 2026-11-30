package com.desilife.app.core

import android.app.Activity
import android.app.Dialog
import android.content.SharedPreferences
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Window
import android.widget.LinearLayout
import android.widget.TextView
import com.desilife.app.engine.DesiLifeProfile
import com.desilife.app.engine.SpecialTalent
import com.desilife.app.ui.DesiLiveHubAction
import com.desilife.app.ui.DesiLiveStatPill
import com.desilife.app.ui.DesiPremiumFx
import com.desilife.app.ui.DesiSoundFX
import com.desilife.app.ui.DesiTheme
import com.desilife.app.ui.LiveAnimations
import com.desilife.app.ui.TimingMeterView
import kotlin.math.abs

object DesiRhythmConcert {

    private data class StageTier(
        val id: String,
        val emoji: String,
        val title: String,
        val minMastery: Int,
        val rewardInr: Int,
        val speed: Float,
        val fameGain: Int
    )

    private val STAGES = listOf(
        StageTier("busk", "🪕", "Street Busking at Marine Drive / Brigade Road", 0, 14_000, 0.022f, 2),
        StageTier("sabha", "🪘", "Chennai Margazhi & Sawai Gandharva Classical Sabha", 25, 1_10_000, 0.026f, 6),
        StageTier("bolly", "🎤", "Bollywood Awards Live Jugalbandi Telecast", 50, 4_50_000, 0.030f, 11),
        StageTier("global", "🌍", "Royal Albert Hall & Global Fusion World Tour", 75, 16_00_000, 0.034f, 18)
    )

    fun getMastery(save: SharedPreferences): Int =
        save.getInt("kt_rhy_mastery", 15).coerceIn(0, 100)

    fun getConcertsPlayed(save: SharedPreferences): Int =
        save.getInt("kt_rhy_concerts", 0).coerceAtLeast(0)

    fun hasPerformed(save: SharedPreferences): Boolean =
        getConcertsPlayed(save) > 0 || getMastery(save) >= 25

    fun getSummary(save: SharedPreferences): String {
        val c = getConcertsPlayed(save)
        return if (c == 0) "60fps Tabla/Sitar & Bolly Rhythm Arena • Street Busking to World Tours!"
        else "Mastery ${getMastery(save)}% • 🪘 $c Live Concert(s)"
    }

    fun openRhythmArenaHub(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        if (!DesiWorldSync.guardFreeCitizen(activity, engine, "Bolly & Classical Rhythm Arena")) return
        if (engine.age < 10) {
            DesiTheme.showInfoSheet(activity, "🪘 Bolly & Classical Rhythm Arena", "Riyaz practice & live performances unlock at age 10!")
            return
        }

        val save = engine.save
        DesiTheme.showLiveActionHub(
            activity = activity,
            title = "🪘 BOLLY & CLASSICAL RHYTHM ARENA",
            subtitleProvider = {
                "Raga & Beat Mastery: ${getMastery(save)}% • Concerts: ${getConcertsPlayed(save)} • Gigs yr: ${save.getInt("kt_rhy_gigs_yr", 0)}/2"
            },
            statsProvider = {
                listOf(
                    DesiLiveStatPill("🎵 Mastery", "${getMastery(save)}%", DesiTheme.GOLD),
                    DesiLiveStatPill("🪘 Shows", "${getConcertsPlayed(save)}", DesiTheme.STAT_SMARTS),
                    DesiLiveStatPill("🌟 Fame", "${engine.getFame()}%", DesiTheme.STAT_LOOKS)
                )
            },
            actionsProvider = {
                val mastery = getMastery(save)
                val gigsYr = save.getInt("kt_rhy_gigs_yr", 0)
                val riyazYr = save.getInt("kt_rhy_riyaz_yr", 0)
                val list = mutableListOf<DesiLiveHubAction>()

                list.add(
                    DesiLiveHubAction(
                        "🎶",
                        "Morning Tabla / Sitar / Vocal Riyaz Practice (Free)",
                        if (riyazYr >= 2) "⏳ Already completed 2 riyaz sessions this year"
                        else "Mastery +12%, Stress -12%, Happiness +6%!"
                    ) {
                        if (riyazYr >= 2) {
                            DesiSoundFX.alert()
                            "⏳ Already completed 2 riyaz sessions this year. Age up!"
                        } else {
                            val nm = (mastery + 12).coerceAtMost(100)
                            save.edit().putInt("kt_rhy_mastery", nm).putInt("kt_rhy_riyaz_yr", riyazYr + 1).apply()
                            engine.applyDelta(stressDelta = -12, happinessDelta = 6, logText = "🎶 Completed soulful morning riyaz practice (Mastery: $nm%).")
                            onShellSync()
                            "🎵 Crisp taans & rhythm! Mastery jumped to $nm%."
                        }
                    }
                )

                STAGES.forEach { st ->
                    val unlocked = mastery >= st.minMastery
                    val sub = when {
                        !unlocked -> "🔒 Requires Mastery ${st.minMastery}%+ (Current: $mastery%)"
                        gigsYr >= 2 -> "⏳ Max 2 live stage shows per year — age up!"
                        else -> "60fps Beat-Drop Timing • Payout: ${DesiLifeProfile.formatInr(st.rewardInr.toLong())} • Fame +${st.fameGain}"
                    }
                    list.add(
                        DesiLiveHubAction(st.emoji, "PERFORM: ${st.title}", sub) {
                            when {
                                !unlocked -> {
                                    DesiSoundFX.alert()
                                    "🔒 Practice Riyaz to reach ${st.minMastery}% Mastery first!"
                                }
                                gigsYr >= 2 -> {
                                    DesiSoundFX.alert()
                                    "⏳ Tour calendar full (2/2 shows this year). Age up!"
                                }
                                else -> {
                                    launchRhythmBeatMiniGame(activity, engine, st, onShellSync)
                                    "🪘 Tuning instruments & stepping onto the stage..."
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

    private fun launchRhythmBeatMiniGame(
        activity: Activity,
        engine: DesiEngine,
        stage: StageTier,
        onShellSync: () -> Unit
    ) {
        val save = engine.save
        val dialog = Dialog(activity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val talentMult = if (engine.getTalent() == SpecialTalent.ACTING) 0.85f else 1.0f
        val meter = TimingMeterView(activity, stage.speed * talentMult)
        var locked = false
        lateinit var msgView: TextView
        lateinit var btn: TextView

        val card = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            background = DesiTheme.rounded(DesiTheme.BG_SURFACE, 24, activity, strokeColor = DesiTheme.GOLD, strokeDp = 2)
            setPadding(DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 18), DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 18))

            addView(DesiTheme.pill(activity, "🪘 LIVE JUGALBANDI BEAT DROP", DesiTheme.BG_CARD_ALT, DesiTheme.GOLD, strokeColor = DesiTheme.BORDER_GOLD))
            addView(DesiTheme.label(activity, stage.title, 14.5f, DesiTheme.TEXT_PRIMARY, bold = true).apply {
                setPadding(0, DesiTheme.dp(activity, 10), 0, DesiTheme.dp(activity, 4))
            })
            msgView = DesiTheme.label(
                activity,
                "Strike the Tabla 'SAM' beat right inside the GOLD or GREEN center!",
                12.5f,
                DesiTheme.TEXT_SECONDARY
            ).apply { setPadding(0, 0, 0, DesiTheme.dp(activity, 14)) }
            addView(msgView)

            addView(meter, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                DesiTheme.dp(activity, 46)
            ).apply { setMargins(0, 0, 0, DesiTheme.dp(activity, 16)) })

            btn = DesiTheme.primaryButton(activity, "🪘  HIT THE SAM BEAT!") {
                LiveAnimations.hapticTick(this)
                if (locked) {
                    dialog.dismiss()
                    onShellSync()
                    return@primaryButton
                }
                locked = true
                save.edit().putInt("kt_rhy_gigs_yr", save.getInt("kt_rhy_gigs_yr", 0) + 1).apply()
                val dist = abs(meter.stop() - 0.5f)
                if (dist <= 0.22f) {
                    val encore = dist <= 0.07f
                    val payout = if (encore) (stage.rewardInr * 1.35).toInt() else stage.rewardInr
                    val nm = (getMastery(save) + 8).coerceAtMost(100)
                    save.edit()
                        .putInt("kt_rhy_concerts", getConcertsPlayed(save) + 1)
                        .putInt("kt_rhy_mastery", nm)
                        .apply()
                    if (stage.id == "global" && encore) {
                        DesiWorldSync.pushBreakingHeadline(
                            save,
                            "🪘 STANDING OVATION IN LONDON: ${engine.playerName.uppercase()} BRINGING INDIAN RHYTHMS TO THE WORLD!"
                        )
                    }
                    DesiSoundFX.celebrate()
                    engine.applyDelta(
                        cashDelta = payout,
                        fameDelta = if (encore) stage.fameGain + 3 else stage.fameGain,
                        happinessDelta = 12,
                        karmaDelta = 4,
                        logText = "${stage.emoji} Electrified ${stage.title}${if (encore) " (WAH USTAD ENCORE!)" else ""} (+${DesiLifeProfile.formatInr(payout.toLong())}).",
                        celebrate = if (encore) "WAH USTAD! ENCORE!" else "STANDING OVATION!"
                    )
                    msgView.text = "🔥 WAH USTAD! Crowd roared for an encore! +${DesiLifeProfile.formatInr(payout.toLong())}."
                    msgView.setTextColor(DesiTheme.GOLD)
                } else {
                    DesiSoundFX.alert()
                    engine.applyDelta(cashDelta = stage.rewardInr / 5, stressDelta = 5, logText = "🎵 Missed the rhythm drop during ${stage.title} — earned small appearance fee.")
                    msgView.text = "😬 Missed the Sam beat! Earned small fee (${DesiLifeProfile.formatInr((stage.rewardInr / 5).toLong())})."
                    msgView.setTextColor(DesiTheme.SAFFRON)
                }
                btn.text = "BOW & EXIT STAGE"
            }
            addView(btn, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
        }

        val wrap = LinearLayout(activity).apply {
            setPadding(DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 14))
            addView(card, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
        }
        dialog.setContentView(wrap)
        dialog.window?.setLayout((activity.resources.displayMetrics.widthPixels * 0.95f).toInt(), LinearLayout.LayoutParams.WRAP_CONTENT)
        dialog.setOnDismissListener { DesiPremiumFx.popModalBlur() }
        DesiPremiumFx.pushModalBlur()
        dialog.show()
        LiveAnimations.popIn(card)
        meter.start()
    }

    fun onAnnualReset(engine: DesiEngine) {
        engine.save.edit()
            .putInt("kt_rhy_gigs_yr", 0)
            .putInt("kt_rhy_riyaz_yr", 0)
            .apply()
    }
}
