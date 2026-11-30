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
import kotlin.random.Random

object DesiMysticAcademy {

    private data class MysticPotion(
        val id: String,
        val emoji: String,
        val name: String,
        val costInr: Int,
        val summary: String,
        val health: Int,
        val happy: Int,
        val intel: Int,
        val looks: Int,
        val stress: Int,
        val karma: Int
    )

    private val COVEN_ORDERS = listOf(
        Triple("🪷", "Agastya Siddha Guild (Light Dharma)", "Healing Rasayanas, protective charms & high Karma"),
        Triple("🔥", "Kaali Tantrik Order (Shadow Arts)", "Potent hexes, high-stakes duels & fierce power")
    )

    private val FAMILIARS = listOf(
        "🦅 Garuda Golden Hawk",
        "🐍 Naga Sacred Cobra",
        "🦉 Himalayan White Owl",
        "🐂 Nandi Temple Bull"
    )

    private val POTIONS = listOf(
        MysticPotion("amrita", "🧪", "Amrita Vitality Rasayana", 4_000, "Health +18%, Stress -15%, Happy +8%", 18, 8, 0, 0, -15, 3),
        MysticPotion("saraswati", "📘", "Saraswati Vidya Elixir", 5_000, "Smarts +12%, Stress -10%", 0, 5, 12, 0, -10, 4),
        MysticPotion("mohini", "✨", "Mohini Celestial Glow Draught", 6_000, "Looks +14%, Happiness +10%", 0, 10, 0, 14, -5, 2),
        MysticPotion("shanti", "🕊️", "Nirvana Shanti Mist", 4_500, "Stress -28%, Karma +12%, Happy +12%", 4, 12, 2, 0, -28, 12)
    )

    fun hasJoined(save: SharedPreferences): Boolean =
        !(save.getString("kt_mys_order", "") ?: "").isEmpty()

    fun getOrderName(save: SharedPreferences): String =
        save.getString("kt_mys_order", "") ?: ""

    fun getRank(save: SharedPreferences): Int =
        save.getInt("kt_mys_rank", 0).coerceIn(0, 5)

    fun getRankTitle(rank: Int): String = when (rank) {
        1 -> "Novice Seeker"
        2 -> "Mantra Adept"
        3 -> "Siddha Alchemist"
        4 -> "Tantrik Grandmaster"
        5 -> "🔮 Himalayan Arch-Mystic"
        else -> "Uninitiated"
    }

    fun getMana(save: SharedPreferences): Int =
        save.getInt("kt_mys_mana", 60).coerceIn(0, 100)

    fun getDuelsWon(save: SharedPreferences): Int =
        save.getInt("kt_mys_duels_won", 0).coerceAtLeast(0)

    fun getFamiliar(save: SharedPreferences): String =
        save.getString("kt_mys_familiar", "") ?: ""

    fun getSummary(save: SharedPreferences): String {
        if (!hasJoined(save)) return "Siddha & Tantrik Coven, Spirit Familiars, Potions & 60fps Mantra Duels!"
        val fam = getFamiliar(save)
        return "${getRankTitle(getRank(save))} • Mana ${getMana(save)}%${if (fam.isNotEmpty()) " • $fam" else ""}"
    }

    fun openMysticAcademyHub(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        if (!DesiWorldSync.guardFreeCitizen(activity, engine, "Siddha & Tantrik Mystic Guild")) return
        if (engine.age < 16) {
            DesiTheme.showInfoSheet(activity, "🔮 Mystic Guild & Alchemy", "Initiation into the Siddha & Tantrik Guild unlocks at age 16!")
            return
        }

        val save = engine.save
        if (!hasJoined(save)) {
            val choices = COVEN_ORDERS.map { (ico, title, sub) ->
                DesiDialogChoice(ico, "Join $title", sub) {
                    val clean = title.substringBefore(" (")
                    val fam = FAMILIARS.random()
                    save.edit()
                        .putString("kt_mys_order", clean)
                        .putInt("kt_mys_rank", 1)
                        .putInt("kt_mys_mana", 75)
                        .putString("kt_mys_familiar", fam)
                        .putInt("kt_mys_fam_bond", 70)
                        .apply()
                    engine.applyDelta(
                        intelDelta = 4,
                        karmaDelta = if (clean.contains("Agastya")) 10 else -4,
                        happinessDelta = 12,
                        logText = "🔮 Initiated into $clean! Bonded with your spirit familiar: $fam.",
                        celebrate = "MYSTIC AWAKENING!"
                    )
                    onShellSync()
                    openMysticAcademyHub(activity, engine, onShellSync)
                }
            }
            DesiTheme.showChoiceSheet(
                activity,
                "🔮 CHOOSE YOUR MYSTIC COVEN ORDER",
                "Walk the path of Siddha Light Dharma or Tantrik Shadow Arts!",
                choices
            )
            return
        }

        DesiTheme.showLiveActionHub(
            activity = activity,
            title = "🔮 ${getOrderName(save).uppercase()}",
            subtitleProvider = {
                val fam = getFamiliar(save)
                val fBond = save.getInt("kt_mys_fam_bond", 70)
                "${getRankTitle(getRank(save))} • Familiar: $fam ($fBond%) • Duels Won: ${getDuelsWon(save)}"
            },
            statsProvider = {
                listOf(
                    DesiLiveStatPill("🔮 Rank", "Lv ${getRank(save)}/5", DesiTheme.GOLD),
                    DesiLiveStatPill("⚡ Mana", "${getMana(save)}%", DesiTheme.STAT_SMARTS),
                    DesiLiveStatPill("🪷 Karma", "${engine.getKarma()}%", DesiTheme.STAT_HAPPY)
                )
            },
            actionsProvider = {
                val r = getRank(save)
                val mana = getMana(save)
                val brewsYr = save.getInt("kt_mys_brews_yr", 0)
                val duelsYr = save.getInt("kt_mys_duels_yr", 0)
                val list = mutableListOf<DesiLiveHubAction>()

                // 1. Meditate & Channel Familiar Energy
                list.add(
                    DesiLiveHubAction("🦅", "Channel Energy with ${getFamiliar(save)} (Free)", "Restores Mana +35%, Familiar Bond +12%, Stress -12% (2/yr)") {
                        val chanYr = save.getInt("kt_mys_chan_yr", 0)
                        if (chanYr >= 2) {
                            DesiSoundFX.alert()
                            "⏳ Already channeled familiar energy twice this year!"
                        } else {
                            val nm = (mana + 35).coerceAtMost(100)
                            val nb = (save.getInt("kt_mys_fam_bond", 70) + 12).coerceAtMost(100)
                            save.edit()
                                .putInt("kt_mys_mana", nm)
                                .putInt("kt_mys_fam_bond", nb)
                                .putInt("kt_mys_chan_yr", chanYr + 1)
                                .apply()
                            engine.applyDelta(stressDelta = -12, happinessDelta = 7, logText = "🔮 Channeled ancient mantra energy with ${getFamiliar(save)} (Mana: $nm%).")
                            onShellSync()
                            "⚡ Astral energy restored! Mana $nm%, Familiar Bond $nb%."
                        }
                    }
                )

                // 2. Cast Sacred Charm / Nazar Ward / Hex (Costs 25 Mana)
                list.add(
                    DesiLiveHubAction("✨", "Cast Nazar-Shield & Prosperity Charm (-25 Mana)", "Sets Lakshmi Wealth Yoga buff + Karma +8% + Happiness +8%!") {
                        if (mana < 25) {
                            DesiSoundFX.alert()
                            "⚠️ Need at least 25% Mana! Channel energy with your Familiar first."
                        } else {
                            save.edit()
                                .putInt("kt_mys_mana", mana - 25)
                                .putString("kt_astro_buff", "LAKSHMI")
                                .apply()
                            engine.applyDelta(
                                karmaDelta = 8,
                                happinessDelta = 8,
                                fameDelta = 2,
                                logText = "✨ Cast a sacred Nazar-Shield & Lakshmi Prosperity Charm for the year!"
                            )
                            onShellSync()
                            "✨ Lakshmi Wealth Blessing activated across your entire year! (-25 Mana)"
                        }
                    }
                )

                // 3. 60fps Mystic Mantra Duel
                list.add(
                    DesiLiveHubAction(
                        "⚔️",
                        "ENTER 60FPS MYSTIC MANTRA DUEL!",
                        if (duelsYr >= 2) "⏳ Cooldown: 2/2 duels fought this year — age up!"
                        else "Face a rival mystic • Win ₹1.2L–₹8L, Guild Rank-Up & Mana mastery!"
                    ) {
                        if (duelsYr >= 2) {
                            DesiSoundFX.alert()
                            "⏳ Already fought 2 Mystic Mantra Duels this year. Age up!"
                        } else {
                            launchMysticDuelMiniGame(activity, engine, onShellSync)
                            "🔮 Stepping into the sacred fire-circle for a Mantra Duel..."
                        }
                    }
                )

                // 4. Brew Potions & Rasayanas
                POTIONS.forEach { pot ->
                    list.add(
                        DesiLiveHubAction(
                            pot.emoji,
                            "Brew: ${pot.name} (${DesiLifeProfile.formatInr(pot.costInr.toLong())})",
                            if (brewsYr >= 2) "⏳ Cauldron resting (2/2 potions brewed this year)" else pot.summary
                        ) {
                            when {
                                brewsYr >= 2 -> {
                                    DesiSoundFX.alert()
                                    "⏳ Cauldron limit: max 2 mystic brews per year!"
                                }
                                engine.money < pot.costInr -> {
                                    DesiSoundFX.alert()
                                    "⚠️ Rare herbs & minerals cost ${DesiLifeProfile.formatInr(pot.costInr.toLong())}."
                                }
                                else -> {
                                    save.edit().putInt("kt_mys_brews_yr", brewsYr + 1).apply()
                                    engine.applyDelta(
                                        cashDelta = -pot.costInr,
                                        healthDelta = pot.health,
                                        happinessDelta = pot.happy,
                                        intelDelta = pot.intel,
                                        looksDelta = pot.looks,
                                        stressDelta = pot.stress,
                                        karmaDelta = pot.karma,
                                        logText = "${pot.emoji} Brewed and drank ${pot.name} in the ${getOrderName(save)}!"
                                    )
                                    onShellSync()
                                    "🧪 Potent alchemy! ${pot.summary}"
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

    private fun launchMysticDuelMiniGame(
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
        val speed = (0.024f + r * 0.0025f).coerceAtMost(0.036f)
        val meter = TimingMeterView(activity, speed)
        var locked = false
        lateinit var msgView: TextView
        lateinit var btn: TextView

        val rival = listOf("Tantrik Bhairav", "Acharya Vashistha", "Mystic Zoya", "Sage Rudranath").random()

        val card = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            background = DesiTheme.rounded(DesiTheme.BG_SURFACE, 24, activity, strokeColor = DesiTheme.GOLD, strokeDp = 2)
            setPadding(DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 18), DesiTheme.dp(activity, 20), DesiTheme.dp(activity, 18))

            addView(DesiTheme.pill(activity, "🔮 MYSTIC MANTRA DUEL", DesiTheme.BG_CARD_ALT, DesiTheme.GOLD, strokeColor = DesiTheme.BORDER_GOLD))
            addView(DesiTheme.label(activity, "VS ${rival.uppercase()}", 16f, DesiTheme.TEXT_PRIMARY, bold = true).apply {
                setPadding(0, DesiTheme.dp(activity, 10), 0, DesiTheme.dp(activity, 4))
            })
            msgView = DesiTheme.label(activity, "Channel your Mantra beam into the GOLD or GREEN chakra center!", 12.5f, DesiTheme.TEXT_SECONDARY).apply {
                setPadding(0, 0, 0, DesiTheme.dp(activity, 14))
            }
            addView(msgView)

            addView(meter, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                DesiTheme.dp(activity, 46)
            ).apply { setMargins(0, 0, 0, DesiTheme.dp(activity, 16)) })

            btn = DesiTheme.primaryButton(activity, "🔮  UNLEASH MANTRA!") {
                LiveAnimations.hapticTick(this)
                if (locked) {
                    dialog.dismiss()
                    onShellSync()
                    return@primaryButton
                }
                locked = true
                save.edit().putInt("kt_mys_duels_yr", save.getInt("kt_mys_duels_yr", 0) + 1).apply()
                val dist = abs(meter.stop() - 0.5f)
                if (dist <= 0.21f) {
                    val nextR = (r + 1).coerceAtMost(5)
                    val prize = r * 1_65_000
                    save.edit()
                        .putInt("kt_mys_rank", nextR)
                        .putInt("kt_mys_duels_won", getDuelsWon(save) + 1)
                        .putInt("kt_mys_mana", (getMana(save) + 15).coerceAtMost(100))
                        .apply()
                    DesiSoundFX.celebrate()
                    engine.applyDelta(
                        cashDelta = prize,
                        fameDelta = 7,
                        intelDelta = 3,
                        happinessDelta = 12,
                        logText = "🔮 Defeated $rival in a Mystic Mantra Duel! Promoted to ${getRankTitle(nextR)} (+${DesiLifeProfile.formatInr(prize.toLong())}).",
                        celebrate = "MANTRA VICTORY!"
                    )
                    msgView.text = "🔥 DUEL WON! Ascended to ${getRankTitle(nextR)} (+${DesiLifeProfile.formatInr(prize.toLong())})!"
                    msgView.setTextColor(DesiTheme.GOLD)
                } else {
                    DesiSoundFX.alert()
                    save.edit().putInt("kt_mys_mana", (getMana(save) - 20).coerceAtLeast(0)).apply()
                    engine.applyDelta(healthDelta = -8, stressDelta = 8, logText = "😬 Outmatched by $rival in a Mystic Mantra Duel (-20% Mana).")
                    msgView.text = "😬 Out-chanted by $rival! Mana -20%, Health -8%."
                    msgView.setTextColor(DesiTheme.STAT_HEALTH)
                }
                btn.text = "LEAVE CIRCLE"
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
            .putInt("kt_mys_brews_yr", 0)
            .putInt("kt_mys_duels_yr", 0)
            .putInt("kt_mys_chan_yr", 0)
            .apply()
    }
}
