package com.desilife.app.core

import android.app.Activity
import android.content.SharedPreferences
import com.desilife.app.engine.DesiLifeProfile
import com.desilife.app.engine.SpecialTalent
import com.desilife.app.ui.DesiDialogChoice
import com.desilife.app.ui.DesiLiveHubAction
import com.desilife.app.ui.DesiLiveStatPill
import com.desilife.app.ui.DesiSoundFX
import com.desilife.app.ui.DesiTheme
import kotlin.math.roundToLong
import kotlin.random.Random

object DesiMusicProducer {

    private data class GenrePack(
        val id: String,
        val emoji: String,
        val name: String,
        val studioCostInr: Int,
        val baseStreamsK: Int,
        val titles: List<String>
    )

    private val LABELS = listOf(
        "🎧 Desi Bass Records",
        "🎵 Swara Wave Music",
        "🔥 Gully & Gold Audio",
        "🌟 Royal Raga Studios"
    )

    private val GENRES = listOf(
        GenrePack("hiphop", "🎤", "Desi Hip-Hop / Punjabi Rap Single", 1_50_000, 420, listOf("Gully Crown", "Midnight Bengaluru", "Chai & Chains", "Desi Drift")),
        GenrePack("lofi", "🌙", "Monsoon Indie & Lo-Fi EP", 1_00_000, 320, listOf("Udupi Raindrops", "Filter Kaapi Nights", "Marine Drive Echoes", "Paper Boats")),
        GenrePack("bollywood", "🎬", "Bollywood Dance / Wedding Anthem", 6_50_000, 1_450, listOf("Nachle Bharat", "Sangeet Storm", "Dil Diwana 2.0", "Diwali Dhol")),
        GenrePack("fusion", "🎻", "Carnatic-EDM Global Festival Album", 14_00_000, 2_800, listOf("Raga Horizon", "Sacred Bass", "Temple Pulse", "Kaveri Symphony"))
    )

    fun hasLabel(save: SharedPreferences): Boolean =
        !(save.getString("kt_mus_label", "") ?: "").isEmpty()

    fun getLabelName(save: SharedPreferences): String =
        save.getString("kt_mus_label", "") ?: ""

    fun getSkillRep(save: SharedPreferences): Int =
        save.getInt("kt_mus_rep", 25).coerceIn(0, 100)

    fun getTracksDropped(save: SharedPreferences): Int =
        save.getInt("kt_mus_tracks", 0).coerceAtLeast(0)

    fun getPlatinumPlaques(save: SharedPreferences): Int =
        save.getInt("kt_mus_platinum", 0).coerceAtLeast(0)

    fun getTotalStreamsK(save: SharedPreferences): Long =
        save.getLong("kt_mus_streams_k", 0L).coerceAtLeast(0L)

    fun getLabelValuationInr(save: SharedPreferences): Long {
        if (!hasLabel(save)) return 0L
        return 4_00_000L +
            getTracksDropped(save) * 3_50_000L +
            getPlatinumPlaques(save) * 45_00_000L +
            (getTotalStreamsK(save) * 1_200L).coerceAtMost(40_00_00_000L)
    }

    private fun fmtStreams(k: Long): String = when {
        k >= 1_000_000L -> String.format("%.1fB", k / 1_000_000.0)
        k >= 1_000L -> String.format("%.1fM", k / 1_000.0)
        else -> "${k}K"
    }

    fun getSummary(save: SharedPreferences): String {
        if (!hasLabel(save)) return "Drop Desi beats, sign artists, earn Platinum plaques & royalties!"
        return "${getLabelName(save)} • ${fmtStreams(getTotalStreamsK(save))} Streams • 💿 ${getPlatinumPlaques(save)} Platinum"
    }

    fun openMusicStudioHub(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        if (!DesiWorldSync.guardFreeCitizen(activity, engine, "Music Producer & Record Label")) return
        if (engine.age < 15) {
            DesiTheme.showInfoSheet(activity, "🎧 Desi Music Producer Studio", "Music production & beat labs unlock at age 15!")
            return
        }

        val save = engine.save
        if (!hasLabel(save)) {
            val choices = LABELS.map { lb ->
                DesiDialogChoice("🎧", "Launch $lb", "DAW, studio monitors & soundproofing: ₹1,20,000") {
                    if (engine.money < 1_20_000) {
                        DesiTheme.showInfoSheet(activity, "Studio Gear Needed", "Setting up your recording studio requires ₹1,20,000 cash.")
                        return@DesiDialogChoice
                    }
                    val clean = lb.substringAfter(" ")
                    save.edit()
                        .putString("kt_mus_label", clean)
                        .putInt("kt_mus_rep", 28)
                        .putInt("kt_mus_tracks", 0)
                        .putInt("kt_mus_platinum", 0)
                        .putLong("kt_mus_streams_k", 0L)
                        .apply()
                    engine.applyDelta(
                        cashDelta = -1_20_000,
                        fameDelta = 4,
                        happinessDelta = 12,
                        logText = "🎧 Launched your Indian record label '$clean'!",
                        celebrate = "STUDIO LIVE!"
                    )
                    onShellSync()
                    openMusicStudioHub(activity, engine, onShellSync)
                }
            }
            DesiTheme.showChoiceSheet(
                activity,
                "🎧 LAUNCH YOUR RECORD LABEL",
                "Drop chart-topping Desi beats, collaborate with singers & chase Platinum plaques!",
                choices
            )
            return
        }

        DesiTheme.showLiveActionHub(
            activity = activity,
            title = "🎧 ${getLabelName(save).uppercase()}",
            subtitleProvider = {
                "Tracks: ${getTracksDropped(save)} • Streams: ${fmtStreams(getTotalStreamsK(save))} • Drops yr: ${save.getInt("kt_mus_drops_yr", 0)}/2"
            },
            statsProvider = {
                listOf(
                    DesiLiveStatPill("🎛️ Rep", "${getSkillRep(save)}%", DesiTheme.GOLD),
                    DesiLiveStatPill("💿 Platinum", "${getPlatinumPlaques(save)}", DesiTheme.STAT_SMARTS),
                    DesiLiveStatPill("💰 Cash", DesiLifeProfile.formatInr(engine.money.toLong()), DesiTheme.STAT_HAPPY)
                )
            },
            actionsProvider = {
                val dropsYr = save.getInt("kt_mus_drops_yr", 0)
                val rep = getSkillRep(save)
                val list = mutableListOf<DesiLiveHubAction>()

                list.add(
                    DesiLiveHubAction("🎹", "Late-Night Beat-Making & Mixing Session (₹25,000)", "Producer Rep +10%, Smarts +2, boosts Platinum hit rate! (2/yr)") {
                        val sessions = save.getInt("kt_mus_mix_yr", 0)
                        when {
                            sessions >= 2 -> {
                                DesiSoundFX.alert()
                                "⏳ Already completed 2 mastering sessions this year!"
                            }
                            engine.money < 25_000 -> {
                                DesiSoundFX.alert()
                                "⚠️ Studio plugins & mastering engineers cost ₹25,000."
                            }
                            else -> {
                                val nr = (rep + 10).coerceAtMost(100)
                                save.edit()
                                    .putInt("kt_mus_rep", nr)
                                    .putInt("kt_mus_mix_yr", sessions + 1)
                                    .apply()
                                engine.applyDelta(
                                    cashDelta = -25_000,
                                    intelDelta = 2,
                                    happinessDelta = 6,
                                    logText = "🎹 Crafted signature Desi drum & sitar samples at ${getLabelName(save)} (Rep: $nr%)."
                                )
                                onShellSync()
                                "🔥 Clean mix! Producer Reputation jumped to $nr%."
                            }
                        }
                    }
                )

                list.add(
                    DesiLiveHubAction(
                        "🏟️",
                        "Headline Sunburn / NH7 Stadium Concert",
                        if (getPlatinumPlaques(save) < 1) "🔒 Unlocks after earning 1+ Platinum Plaque"
                        else if (save.getBoolean("kt_mus_concert_yr", false)) "⏳ Already headlined a concert tour this year"
                        else "Massive live ticket payout (₹12L–₹85L) & Fame +10!"
                    ) {
                        when {
                            getPlatinumPlaques(save) < 1 -> {
                                DesiSoundFX.alert()
                                "🔒 Drop a Platinum hit track first to headline Indian stadium tours!"
                            }
                            save.getBoolean("kt_mus_concert_yr", false) -> {
                                DesiSoundFX.alert()
                                "⏳ Already completed your annual concert tour. Age up!"
                            }
                            else -> {
                                save.edit().putBoolean("kt_mus_concert_yr", true).apply()
                                val payout = (12_00_000 + getPlatinumPlaques(save) * 8_50_000 + engine.getFame() * 18_000).coerceAtMost(1_50_00_000)
                                engine.applyDelta(
                                    cashDelta = payout,
                                    fameDelta = 10,
                                    happinessDelta = 14,
                                    stressDelta = -6,
                                    logText = "🏟️ Sold out a thunderous Indian stadium DJ & live concert tour (+${DesiLifeProfile.formatInr(payout.toLong())})!",
                                    celebrate = "SOLD OUT STADIUM!"
                                )
                                onShellSync()
                                "🔥 40,000 phone flashlights in the air! Earned ${DesiLifeProfile.formatInr(payout.toLong())}!"
                            }
                        }
                    }
                )

                GENRES.forEach { g ->
                    val sub = if (dropsYr >= 2) {
                        "⏳ Max 2 major releases per year — age up!"
                    } else {
                        "Studio Cost: ${DesiLifeProfile.formatInr(g.studioCostInr.toLong())} • Spotify/YouTube Royalties & Platinum Chance!"
                    }
                    list.add(
                        DesiLiveHubAction(g.emoji, "DROP: ${g.name}", sub) {
                            when {
                                dropsYr >= 2 -> {
                                    DesiSoundFX.alert()
                                    "⏳ Already dropped 2 major music releases this year!"
                                }
                                engine.money < g.studioCostInr -> {
                                    DesiSoundFX.alert()
                                    "⚠️ Production & video budget requires ${DesiLifeProfile.formatInr(g.studioCostInr.toLong())}."
                                }
                                else -> produceRelease(engine, g, onShellSync)
                            }
                        }
                    )
                }

                list
            },
            onClose = { onShellSync() }
        )
    }

    private fun produceRelease(engine: DesiEngine, g: GenrePack, onShellSync: () -> Unit): String {
        val save = engine.save
        val rep = getSkillRep(save)
        val editSkill = DesiRealismManager.getSkillLevel(save, "editing")
        val talentBoost = if (engine.getTalent() == SpecialTalent.ACTING) 12 else 0
        val quality = (30 + rep / 3 + editSkill * 3 + engine.getFame() / 5 + talentBoost + Random.nextInt(-10, 26)).coerceIn(20, 100)

        val title = g.titles.random()
        val mult = when {
            quality >= 84 -> Random.nextDouble(4.2, 7.5)
            quality >= 68 -> Random.nextDouble(2.0, 3.8)
            else -> Random.nextDouble(0.6, 1.5)
        }
        val streamsK = (g.baseStreamsK * mult).roundToLong().coerceAtLeast(80L)
        val isPlatinum = quality >= 82 || streamsK >= 2_500L
        val upfrontSync = (streamsK * 360L).coerceAtMost(3_50_00_000L).toInt()
        val netCash = upfrontSync - g.studioCostInr

        val newRep = (rep + if (isPlatinum) 10 else if (quality >= 65) 5 else -3).coerceIn(10, 100)
        save.edit()
            .putInt("kt_mus_drops_yr", save.getInt("kt_mus_drops_yr", 0) + 1)
            .putInt("kt_mus_tracks", getTracksDropped(save) + 1)
            .putInt("kt_mus_rep", newRep)
            .putLong("kt_mus_streams_k", getTotalStreamsK(save) + streamsK)
            .putString("kt_mus_last_track", title)
            .putInt("kt_mus_platinum", getPlatinumPlaques(save) + if (isPlatinum) 1 else 0)
            .apply()

        if (isPlatinum) {
            DesiWorldSync.pushBreakingHeadline(
                save,
                "💿 PLATINUM CHARTBUSTER: ${engine.playerName.uppercase()}'S '$title' SMASHES ${fmtStreams(streamsK)} STREAMS!"
            )
        }

        engine.applyDelta(
            cashDelta = netCash,
            fameDelta = if (isPlatinum) 11 else 4,
            happinessDelta = if (isPlatinum) 14 else 6,
            logText = "${g.emoji} Dropped '$title' (${getLabelName(save)}) — ${fmtStreams(streamsK)} streams (Sync & Streaming: +${DesiLifeProfile.formatInr(upfrontSync.toLong())})${if (isPlatinum) " 💿 CERTIFIED PLATINUM!" else "."}",
            celebrate = if (isPlatinum) "💿 CERTIFIED PLATINUM!" else null
        )
        onShellSync()
        return if (isPlatinum) "💿 PLATINUM HIT! '$title' exploded to ${fmtStreams(streamsK)} streams (+${DesiLifeProfile.formatInr(upfrontSync.toLong())})!"
        else "🎵 Released '$title'! Hit ${fmtStreams(streamsK)} streams & earned ${DesiLifeProfile.formatInr(upfrontSync.toLong())}."
    }

    fun onAnnualUpdate(engine: DesiEngine) {
        val save = engine.save
        save.edit()
            .putInt("kt_mus_drops_yr", 0)
            .putInt("kt_mus_mix_yr", 0)
            .putBoolean("kt_mus_concert_yr", false)
            .apply()

        if (!hasLabel(save)) return
        val streams = getTotalStreamsK(save)
        if (streams >= 400L) {
            val royalty = (streams * 240L).coerceAtMost(4_00_00_000L).toInt()
            engine.money = (engine.money.toLong() + royalty).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
            engine.addLifeEvent("🎧 ${getLabelName(save)} annual Spotify/YouTube music royalties: +${DesiLifeProfile.formatInr(royalty.toLong())}!")
        }
    }
}
