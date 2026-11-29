package com.desilife.app.core

import android.app.Activity
import android.content.SharedPreferences
import com.desilife.app.engine.DesiLifeProfile
import com.desilife.app.ui.DesiDialogChoice
import com.desilife.app.ui.DesiLiveHubAction
import com.desilife.app.ui.DesiLiveStatPill
import com.desilife.app.ui.DesiSoundFX
import com.desilife.app.ui.DesiTheme
import kotlin.math.roundToLong
import kotlin.random.Random

object DesiPodcastEmpire {

    private val SHOW_THEMES = listOf(
        "☕ Chai & Chaos (Desi Comedy & Life)",
        "🚀 Founders of Bharat (Startups & Money)",
        "🏏 Cricket Unfiltered (IPL & Match Talks)",
        "🕵️ Midnight Thrillers India (True Stories)"
    )

    private val GUESTS = listOf(
        Triple("🦄 Bengaluru Unicorn Founder", 18_000, 1.45),
        Triple("🎬 Pan-India Film Director", 30_000, 1.75),
        Triple("🏏 Former Team India Captain", 45_000, 2.05),
        Triple("😂 Top Stand-Up Comedian", 12_000, 1.35)
    )

    fun hasPodcast(save: SharedPreferences): Boolean =
        !(save.getString("kt_pod_name", "") ?: "").isEmpty()

    fun getSummary(save: SharedPreferences): String {
        if (!hasPodcast(save)) return "Launch your Indian podcast, interview celebs & sign ₹ Cr deals!"
        val name = save.getString("kt_pod_name", "Podcast") ?: "Podcast"
        val eps = save.getInt("kt_pod_eps", 0)
        val listeners = save.getLong("kt_pod_listeners", 0L)
        return "$name • $eps Ep(s) • ${formatListeners(listeners)} Listeners"
    }

    private fun formatListeners(v: Long): String = when {
        v >= 10_00_000L -> String.format("%.1fM", v / 1_000_000.0)
        v >= 1_000L -> String.format("%.1fK", v / 1_000.0)
        else -> "$v"
    }

    fun openPodcastStudio(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        if (engine.age < 15) {
            DesiTheme.showInfoSheet(activity, "🎙️ Desi Podcast Empire", "Podcast studios unlock at age 15!")
            return
        }

        val save = engine.save
        if (!hasPodcast(save)) {
            val choices = SHOW_THEMES.map { theme ->
                DesiDialogChoice("🎙️", theme, "Setup mic & studio kit: ₹15,000") {
                    if (engine.money < 15_000) {
                        DesiTheme.showInfoSheet(activity, "Studio Setup", "Podcast mic & lighting setup costs ₹15,000.")
                        return@DesiDialogChoice
                    }
                    val title = theme.substringAfter(" ").substringBefore(" (")
                    save.edit()
                        .putString("kt_pod_name", title)
                        .putInt("kt_pod_eps", 0)
                        .putLong("kt_pod_listeners", 250L)
                        .putBoolean("kt_pod_exclusive_deal", false)
                        .apply()
                    engine.applyDelta(
                        cashDelta = -15_000,
                        fameDelta = 3,
                        happinessDelta = 8,
                        logText = "🎙️ Launched your Indian podcast '$title'!",
                        celebrate = "PODCAST LIVE!"
                    )
                    onShellSync()
                    openPodcastStudio(activity, engine, onShellSync)
                }
            }
            DesiTheme.showChoiceSheet(activity, "🎙️ LAUNCH YOUR INDIAN PODCAST", "Pick a show format & start building a media network!", choices)
            return
        }

        DesiTheme.showLiveActionHub(
            activity = activity,
            title = "🎙️ ${save.getString("kt_pod_name", "DESI PODCAST")?.uppercase()}",
            subtitleProvider = {
                val eps = save.getInt("kt_pod_eps", 0)
                val deal = if (save.getBoolean("kt_pod_exclusive_deal", false)) " • 🏆 Exclusive Network Contract ✓" else ""
                "Episodes Recorded: $eps$deal • Recorded this yr: ${save.getInt("kt_pod_eps_year", 0)}/3"
            },
            statsProvider = {
                listOf(
                    DesiLiveStatPill("🎧 Listeners", formatListeners(save.getLong("kt_pod_listeners", 0L)), DesiTheme.STAT_SMARTS),
                    DesiLiveStatPill("🌟 Fame", "${engine.getFame()}%", DesiTheme.GOLD),
                    DesiLiveStatPill("💰 Cash", DesiLifeProfile.formatInr(engine.money.toLong()), DesiTheme.STAT_HAPPY)
                )
            },
            actionsProvider = {
                val epsYr = save.getInt("kt_pod_eps_year", 0)
                val listeners = save.getLong("kt_pod_listeners", 0L)
                val hasDeal = save.getBoolean("kt_pod_exclusive_deal", false)

                val list = mutableListOf(
                    DesiLiveHubAction(
                        "🎤",
                        "Record Solo Story Episode (Free)",
                        if (epsYr >= 3) "Season full (3/3 episodes recorded this year)" else "Grow listeners, Speaking skill & YouTube clips!"
                    ) {
                        if (epsYr >= 3) {
                            DesiSoundFX.alert()
                            "⏳ Recorded 3 episodes this year. Age up for next season!"
                        } else {
                            recordEpisode(engine, "Solo Episode", 0, 1.0, onShellSync)
                        }
                    }
                )

                GUESTS.forEach { (guest, fee, mult) ->
                    list.add(
                        DesiLiveHubAction(
                            "🌟",
                            "Invite $guest (${DesiLifeProfile.formatInr(fee.toLong())})",
                            if (epsYr >= 3) "Season limit reached (3/3)" else "Massive viral reach (${mult}x listener multiplier!)"
                        ) {
                            when {
                                epsYr >= 3 -> {
                                    DesiSoundFX.alert()
                                    "⏳ Recorded 3 episodes this year. Age up!"
                                }
                                engine.money < fee -> {
                                    DesiSoundFX.alert()
                                    "⚠️ Production & guest hospitality costs ${DesiLifeProfile.formatInr(fee.toLong())}."
                                }
                                else -> recordEpisode(engine, guest, fee, mult, onShellSync)
                            }
                        }
                    )
                }

                if (!hasDeal) {
                    list.add(
                        DesiLiveHubAction(
                            "🏆",
                            "Sign Exclusive Streaming Network Deal (₹50L)",
                            if (listeners >= 1_00_000L) "ELIGIBLE ✓ — Tap to sign ₹50 Lakh contract!" else "Unlocks at 100K Listeners (Current: ${formatListeners(listeners)})"
                        ) {
                            if (listeners < 1_00_000L) {
                                DesiSoundFX.alert()
                                "🔒 Grow your show to 100K listeners first!"
                            } else {
                                save.edit().putBoolean("kt_pod_exclusive_deal", true).apply()
                                engine.applyDelta(
                                    cashDelta = 50_00_000,
                                    fameDelta = 14,
                                    happinessDelta = 16,
                                    logText = "🏆 Signed a ₹50 Lakh Exclusive Streaming Contract for '${save.getString("kt_pod_name", "Podcast")}'!",
                                    celebrate = "₹50L PODCAST DEAL!"
                                )
                                onShellSync()
                                "🎉 SIGNED ₹50 LAKH EXCLUSIVE DEAL! Passive royalties unlocked!"
                            }
                        }
                    )
                }

                list
            },
            onClose = { onShellSync() }
        )
    }

    private fun recordEpisode(
        engine: DesiEngine,
        guestLabel: String,
        cost: Int,
        mult: Double,
        onShellSync: () -> Unit
    ): String {
        val save = engine.save
        val speakLv = DesiRealismManager.getSkillLevel(save, "speaking")
        val curL = save.getLong("kt_pod_listeners", 250L)
        val viral = Random.nextInt(100) < (24 + speakLv * 4 + engine.getFame() / 4)

        val baseGain = (450L + (curL * 0.14).roundToLong() + engine.getFame() * 240L)
        val gained = (baseGain * mult * if (viral) Random.nextDouble(2.8, 5.2) else Random.nextDouble(0.8, 1.5)).roundToLong()
        val newL = curL + gained
        val sponsorPay = ((newL * 0.22) * mult).roundToLong().coerceIn(2_000L, 18_00_000L).toInt()
        val netCash = sponsorPay - cost

        save.edit()
            .putInt("kt_pod_eps", save.getInt("kt_pod_eps", 0) + 1)
            .putInt("kt_pod_eps_year", save.getInt("kt_pod_eps_year", 0) + 1)
            .putLong("kt_pod_listeners", newL)
            .apply()

        engine.applyDelta(
            cashDelta = netCash,
            fameDelta = if (viral) 7 else 2,
            happinessDelta = if (viral) 8 else 4,
            logText = "🎙️ Recorded podcast with $guestLabel (+${formatListeners(gained)} listeners, sponsor: ${DesiLifeProfile.formatInr(sponsorPay.toLong())}).",
            celebrate = if (viral) "VIRAL PODCAST CLIP!" else null
        )
        onShellSync()
        return if (viral) "🔥 VIRAL EPISODE! +${formatListeners(gained)} listeners & ${DesiLifeProfile.formatInr(sponsorPay.toLong())} sponsor!"
        else "🎙️ Episode live! +${formatListeners(gained)} listeners & ${DesiLifeProfile.formatInr(sponsorPay.toLong())} ad revenue."
    }

    fun onAnnualUpdate(engine: DesiEngine) {
        val save = engine.save
        save.edit().putInt("kt_pod_eps_year", 0).apply()
        if (!hasPodcast(save)) return
        val listeners = save.getLong("kt_pod_listeners", 0L)
        val hasDeal = save.getBoolean("kt_pod_exclusive_deal", false)
        if (listeners >= 20_000L) {
            val factor = if (hasDeal) 1.4 else 0.45
            val royalty = (listeners * factor).roundToLong().coerceAtMost(40_00_000L).toInt()
            engine.money = (engine.money.toLong() + royalty).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
            engine.addLifeEvent("🎙️ Podcast syndication royalties credited: +${DesiLifeProfile.formatInr(royalty.toLong())}!")
        }
    }
}
