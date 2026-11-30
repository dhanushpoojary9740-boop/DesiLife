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
import com.desilife.app.ui.DesiDialogChoice
import com.desilife.app.ui.DesiLiveHubAction
import com.desilife.app.ui.DesiLiveStatPill
import com.desilife.app.ui.DesiPremiumFx
import com.desilife.app.ui.DesiSoundFX
import com.desilife.app.ui.DesiTheme
import com.desilife.app.ui.LiveAnimations
import com.desilife.app.ui.TimingMeterView
import kotlin.math.abs

object DesiNightLord {

    private val CLANS = listOf(
        Triple("🧛", "Yaksha Royal Bloodline", "Ancient Himalayan immortals of wealth, illusion & silver mist"),
        Triple("🦇", "Vetala Shadow Coven", "Nocturnal masters of speed, telepathy & midnight hunts")
    )

    fun isNightLord(save: SharedPreferences): Boolean =
        save.getBoolean("kt_nl_active", false)

    fun getClanName(save: SharedPreferences): String =
        save.getString("kt_nl_clan", "Yaksha Royal Bloodline") ?: "Yaksha Royal Bloodline"

    fun getRank(save: SharedPreferences): Int =
        save.getInt("kt_nl_rank", 1).coerceIn(1, 5)

    fun getRankTitle(rank: Int): String = when (rank) {
        1 -> "Fledgling Shadow"
        2 -> "Dusk Stalker"
        3 -> "Crimson Noble"
        4 -> "Vetala Elder"
        5 -> "🧛 Yaksha Night-Lord"
        else -> "Mortal"
    }

    fun getEssence(save: SharedPreferences): Int =
        save.getInt("kt_nl_essence", 70).coerceIn(0, 100)

    fun getEclipseWins(save: SharedPreferences): Int =
        save.getInt("kt_nl_duels", 0).coerceAtLeast(0)

    fun getSummary(save: SharedPreferences): String {
        if (!isNightLord(save)) return "Awaken an immortal Yaksha / Vetala Night-Lord Bloodline & shadow powers!"
        return "${getRankTitle(getRank(save))} • Essence ${getEssence(save)}% • ⚔️ ${getEclipseWins(save)} Wins"
    }

    fun openNightLordHub(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        if (!DesiWorldSync.guardFreeCitizen(activity, engine, "Night-Lord Shadow Sanctum")) return
        if (engine.age < 18) {
            DesiTheme.showInfoSheet(activity, "🧛 Night-Lord Sanctum", "Awakening an immortal bloodline unlocks at age 18!")
            return
        }

        val save = engine.save
        if (!isNightLord(save)) {
            val choices = CLANS.map { (ico, name, desc) ->
                DesiDialogChoice(ico, "Awaken $name", desc) {
                    save.edit()
                        .putBoolean("kt_nl_active", true)
                        .putString("kt_nl_clan", name)
                        .putInt("kt_nl_rank", 1)
                        .putInt("kt_nl_essence", 85)
                        .apply()
                    DesiWorldSync.pushBreakingHeadline(
                        save,
                        "🌑 ECLIPSE OMEN: STRANGE NOCTURNAL LEGENDS STIR ACROSS ${engine.city.substringBefore(",").uppercase()}!"
                    )
                    engine.applyDelta(
                        healthDelta = 20,
                        looksDelta = 12,
                        fameDelta = 6,
                        karmaDelta = -10,
                        happinessDelta = 14,
                        logText = "🧛 Awakened into the immortal $name under a crimson eclipse!",
                        celebrate = "🧛 NIGHT-LORD AWAKENED!"
                    )
                    onShellSync()
                    openNightLordHub(activity, engine, onShellSync)
                }
            }
            DesiTheme.showChoiceSheet(
                activity,
                "🧛 AWAKEN IMMORTAL NIGHT-LORD BLOODLINE",
                "Step into the shadows: gain hypnotic allure, shadow flight, rapid regeneration & Eclipse Duels!",
                choices
            )
            return
        }

        DesiTheme.showLiveActionHub(
            activity = activity,
            title = "🧛 ${getClanName(save).uppercase()}",
            subtitleProvider = {
                "${getRankTitle(getRank(save))} • Eclipse Duels Won: ${getEclipseWins(save)} • Hunts yr: ${save.getInt("kt_nl_hunts_yr", 0)}/2"
            },
            statsProvider = {
                val ess = getEssence(save)
                listOf(
                    DesiLiveStatPill("🧛 Rank", "Lv ${getRank(save)}/5", DesiTheme.GOLD),
                    DesiLiveStatPill("🩸 Essence", "$ess%", if (ess >= 40) DesiTheme.STAT_HEALTH else DesiTheme.SAFFRON),
                    DesiLiveStatPill("✨ Allure", "${engine.getLooks()}%", DesiTheme.STAT_LOOKS)
                )
            },
            actionsProvider = {
                val ess = getEssence(save)
                val huntsYr = save.getInt("kt_nl_hunts_yr", 0)
                val duelsYr = save.getInt("kt_nl_duels_yr", 0)
                val list = mutableListOf<DesiLiveHubAction>()

                // 1. Midnight Essence Feast
                list.add(
                    DesiLiveHubAction(
                        "🦇",
                        "Midnight Shadow Hunt (Restore Essence)",
                        if (huntsYr >= 2) "⏳ Already hunted twice this year — wait for next night cycle!"
                        else "Essence +35%, Health +15%, Looks +3%, Karma -8%"
                    ) {
                        if (huntsYr >= 2) {
                            DesiSoundFX.alert()
                            "⏳ Already completed 2 midnight hunts this year. Age up!"
                        } else {
                            val ne = (ess + 35).coerceAtMost(100)
                            save.edit()
                                .putInt("kt_nl_essence", ne)
                                .putInt("kt_nl_hunts_yr", huntsYr + 1)
                                .apply()
                            engine.applyDelta(
                                healthDelta = 15,
                                looksDelta = 3,
                                karmaDelta = -8,
                                stressDelta = -10,
                                logText = "🦇 Glided across moonlit rooftops on a silent shadow hunt (Essence: $ne%)."
                            )
                            onShellSync()
                            "🩸 Immortal vitality surging! Essence $ne%, Health +15%."
                        }
                    }
                )

                // 2. Hypnotic Mesmerize (Costs 25 Essence -> Instant Fame, Partner Bond & Cash Gift!)
                list.add(
                    DesiLiveHubAction(
                        "👁️",
                        "Crimson Hypnotic Gaze (-25 Essence)",
                        "Mesmerize high-society patrons for +₹1.5L Tribute, Fame +8% & Partner Bond +15%!"
                    ) {
                        if (ess < 25) {
                            DesiSoundFX.alert()
                            "⚠️ Need at least 25% Essence! Complete a Midnight Shadow Hunt first."
                        } else {
                            val ed = save.edit().putInt("kt_nl_essence", ess - 25)
                            if ((save.getString("kt_partner_name", "") ?: "").isNotEmpty()) {
                                ed.putInt("kt_partner_bond", (save.getInt("kt_partner_bond", 70) + 15).coerceAtMost(100))
                            }
                            ed.apply()
                            engine.applyDelta(
                                cashDelta = 1_50_000,
                                fameDelta = 8,
                                karmaDelta = -5,
                                happinessDelta = 9,
                                logText = "👁️ Used Crimson Hypnotic Gaze to command +₹1,50,000 in nocturnal tribute!"
                            )
                            onShellSync()
                            "👁️ They obeyed without a word! +₹1,50,000 tribute & Fame +8%."
                        }
                    }
                )

                // 3. Shadow Flight Across Bharat (Costs 15 Essence -> Stress -22%, Happy +12%)
                list.add(
                    DesiLiveHubAction(
                        "🌑",
                        "Mist-Form Shadow Flight Over Himalayas (-15 Essence)",
                        "Soar above the clouds at midnight • Stress -22%, Happiness +12%!"
                    ) {
                        if (ess < 15) {
                            DesiSoundFX.alert()
                            "⚠️ Need at least 15% Essence to dissolve into shadow mist!"
                        } else {
                            save.edit().putInt("kt_nl_essence", ess - 15).apply()
                            engine.applyDelta(
                                stressDelta = -22,
                                happinessDelta = 12,
                                logText = "🌑 Dissolved into silver mist and soared over the moonlit Himalayas!"
                            )
                            onShellSync()
                            "🌑 Pure nocturnal freedom! Stress -22%, Happiness +12%."
                        }
                    }
                )

                // 4. 60fps Solar Eclipse Duel
                list.add(
                    DesiLiveHubAction(
                        "⚔️",
                        "FIGHT 60FPS SOLAR ECLIPSE DUEL!",
                        if (duelsYr >= 2) "⏳ Max 2 Eclipse Duels per year — age up!"
                        else "Battle rival Night-Hunters • Win ₹2L–₹10L & Bloodline Rank-Up!"
                    ) {
                        if (duelsYr >= 2) {
                            DesiSoundFX.alert()
                            "⏳ Already fought 2 Eclipse Duels this year. Age up!"
                        } else {
                            launchEclipseDuelMiniGame(activity, engine, onShellSync)
                            "⚔️ Entering the moonlit arena for a Solar Eclipse Duel..."
                        }
                    }
                )

                // 5. Vedic Dawn Purification Ritual (Cure / Return to Mortal Life — ₹1,00,000 strict cash check)
                list.add(
                    DesiLiveHubAction(
                        "🌅",
                        "Vedic Surya Dawn Purification Ritual (₹1,00,000)",
                        "Return cleanly to mortal human life (+20 Karma, +15 Happiness)"
                    ) {
                        if (engine.money < 1_00_000) {
                            DesiSoundFX.alert()
                            "⚠️ Sacred Himalayan Surya purification herbs & priests cost ₹1,00,000 cash."
                        } else {
                            save.edit()
                                .putBoolean("kt_nl_active", false)
                                .putInt("kt_nl_essence", 0)
                                .apply()
                            engine.applyDelta(
                                cashDelta = -1_00_000,
                                karmaDelta = 20,
                                happinessDelta = 15,
                                stressDelta = -15,
                                logText = "🌅 Completed the Vedic Surya Dawn Ritual and walked back into warm sunlight as a mortal!",
                                celebrate = "🌅 REBORN IN LIGHT!"
                            )
                            onShellSync()
                            "🌅 Sunlight feels warm again! Returned to mortal life (+20 Karma)."
                        }
                    }
                )

                list
            },
            onClose = { onShellSync() }
        )
    }

    private fun launchEclipseDuelMiniGame(
        activity: Activity,
        engine: DesiEngine,
        onShellSync: () -> Unit
    ) {
        val save = engine.save
        val dialog = Dialog(activity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val r = getRank(save).coerceAtLeast(1)
        val speed = (0.025f + r * 0.0024f).coerceAtMost(0.036f)
        val meter = TimingMeterView(activity, speed)
        var locked = false
        lateinit var msgView: TextView
        lateinit var btn: TextView

        val hunter = listOf("Agni Van-Helsing", "Lord Kapalika", "Shadow Inquisitor Dev", "Crimson Duchess Maya").random()

        val card = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            background = DesiTheme.rounded(DesiTheme.BG_SURFACE, 24, activity, strokeColor = DesiTheme.STAT_HEALTH, strokeDp = 2)
            setPadding(DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 18), DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 18))

            addView(DesiTheme.pill(activity, "🧛 SOLAR ECLIPSE DUEL", DesiTheme.BG_CARD_ALT, DesiTheme.GOLD, strokeColor = DesiTheme.BORDER_GOLD))
            addView(DesiTheme.label(activity, "VS ${hunter.uppercase()}", 16f, DesiTheme.TEXT_PRIMARY, bold = true).apply {
                setPadding(0, DesiTheme.dp(activity, 10), 0, DesiTheme.dp(activity, 4))
            })
            msgView = DesiTheme.label(activity, "Strike inside the GOLD or GREEN eclipse window to overpower $hunter!", 12.5f, DesiTheme.TEXT_SECONDARY).apply {
                setPadding(0, 0, 0, DesiTheme.dp(activity, 14))
            }
            addView(msgView)

            addView(meter, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                DesiTheme.dp(activity, 46)
            ).apply { setMargins(0, 0, 0, DesiTheme.dp(activity, 16)) })

            btn = DesiTheme.primaryButton(activity, "⚔️  UNLEASH SHADOW STRIKE!") {
                LiveAnimations.hapticTick(this)
                if (locked) {
                    dialog.dismiss()
                    onShellSync()
                    return@primaryButton
                }
                locked = true
                save.edit().putInt("kt_nl_duels_yr", save.getInt("kt_nl_duels_yr", 0) + 1).apply()
                val dist = abs(meter.stop() - 0.5f)
                if (dist <= 0.21f) {
                    val nextR = (r + 1).coerceAtMost(5)
                    val prize = r * 2_00_000
                    save.edit()
                        .putInt("kt_nl_rank", nextR)
                        .putInt("kt_nl_duels", getEclipseWins(save) + 1)
                        .putInt("kt_nl_essence", (getEssence(save) + 15).coerceAtMost(100))
                        .apply()
                    if (nextR == 5) {
                        DesiWorldSync.pushBreakingHeadline(
                            save,
                            "🧛 NIGHT CROWN: ${engine.playerName.uppercase()} ASCENDS AS SUPREME YAKSHA NIGHT-LORD!"
                        )
                    }
                    DesiSoundFX.celebrate()
                    engine.applyDelta(
                        cashDelta = prize,
                        fameDelta = 8,
                        happinessDelta = 12,
                        logText = "🧛 Defeated $hunter in a Solar Eclipse Duel! Ascended to ${getRankTitle(nextR)} (+${DesiLifeProfile.formatInr(prize.toLong())}).",
                        celebrate = if (nextR == 5) "🧛 YAKSHA NIGHT-LORD!" else "ECLIPSE VICTORY!"
                    )
                    msgView.text = "🔥 SHADOW VICTORY! Ascended to ${getRankTitle(nextR)} (+${DesiLifeProfile.formatInr(prize.toLong())})!"
                    msgView.setTextColor(DesiTheme.GOLD)
                } else {
                    DesiSoundFX.alert()
                    save.edit().putInt("kt_nl_essence", (getEssence(save) - 25).coerceAtLeast(0)).apply()
                    engine.applyDelta(healthDelta = -14, stressDelta = 10, logText = "⚠️ Singed by silver light in an Eclipse Duel vs $hunter (Health -14%).")
                    msgView.text = "⚠️ Silver blade grazed you! Health -14%, Essence -25%."
                    msgView.setTextColor(DesiTheme.STAT_HEALTH)
                }
                btn.text = "VANISH INTO MIST"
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

    fun onAnnualUpdate(engine: DesiEngine) {
        val save = engine.save
        save.edit()
            .putInt("kt_nl_hunts_yr", 0)
            .putInt("kt_nl_duels_yr", 0)
            .apply()
        if (!isNightLord(save)) return

        val nextEss = (getEssence(save) - 10).coerceAtLeast(0)
        save.edit().putInt("kt_nl_essence", nextEss).apply()
        if (nextEss < 20) {
            engine.health = (engine.health - 12).coerceAtLeast(5)
            engine.addLifeEvent("🩸 Nocturnal Hunger: Low Night Essence ($nextEss%) weakened your vitality (-12% Health). Hunt at midnight!")
        } else {
            engine.health = (engine.health + 4).coerceAtMost(100)
        }
    }
}
