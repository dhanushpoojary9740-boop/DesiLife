package com.desilife.app.core

import android.app.Activity
import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.Window
import android.widget.EditText
import android.widget.LinearLayout
import com.desilife.app.engine.DesiLifeProfile
import com.desilife.app.engine.SpecialTalent
import com.desilife.app.ui.DesiDialogChoice
import com.desilife.app.ui.DesiLiveHubAction
import com.desilife.app.ui.DesiLiveStatPill
import com.desilife.app.ui.DesiPremiumFx
import com.desilife.app.ui.DesiTheme
import com.desilife.app.ui.LiveAnimations

object DesiGodMode {

    fun openGodModeStudio(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        val save = engine.save

        DesiTheme.showLiveActionHub(
            activity = activity,
            title = "⚡ DESI GOD MODE & CUSTOM EDITOR",
            subtitleProvider = {
                "${engine.playerName} • ${engine.city} • Talent: ${engine.getTalent().displayName} (100% Free Sandbox)"
            },
            statsProvider = {
                listOf(
                    DesiLiveStatPill("❤️ Health", "${engine.health}%", DesiTheme.STAT_HAPPY),
                    DesiLiveStatPill("🧠 Smarts", "${engine.intelligence}%", DesiTheme.STAT_SMARTS),
                    DesiLiveStatPill("✨ Looks", "${engine.getLooks()}%", DesiTheme.STAT_LOOKS)
                )
            },
            actionsProvider = {
                listOf(
                    DesiLiveHubAction("🏙️", "Edit Custom Hometown & Character Name", "Current: ${engine.playerName} • ${engine.city}") {
                        openCustomIdentityEditor(activity, engine, onShellSync)
                        "✏️ Opening Custom Hometown & Name Editor..."
                    },
                    DesiLiveHubAction("🌟", "Switch Special Talent (${engine.getTalent().displayName})", "Swap anytime between Cricket, Coding, Acting, Politics, Crime or Balanced") {
                        val choices = SpecialTalent.entries.map { t ->
                            DesiDialogChoice("✨", t.displayName, t.bonusSummary) {
                                save.edit().putString("kt_talent", t.name).apply()
                                engine.addLifeEvent("⚡ God Mode: Awakened ${t.displayName} special talent!")
                                onShellSync()
                            }
                        }
                        DesiTheme.showChoiceSheet(activity, "✨ CHOOSE SPECIAL TALENT", "Applies immediately across all careers & mini-games!", choices)
                        "✨ Select your new Special Talent..."
                    },
                    DesiLiveHubAction("⚡", "Maximize All Core Stats to 100% & Zero Stress", "Sets Health, Happy, Smarts, Looks & Karma to 100% and Stress to 0%") {
                        engine.health = 100
                        engine.happiness = 100
                        engine.intelligence = 100
                        engine.setStress(0)
                        save.edit()
                            .putInt("kt_looks", 100)
                            .putInt("kt_karma", 100)
                            .apply()
                        engine.saveGame()
                        engine.addLifeEvent("⚡ God Mode: Restored all core stats to 100% & Stress to 0%.")
                        onShellSync()
                        "⚡ Peak human mode active! All core stats set to 100%."
                    },
                    DesiLiveHubAction("💖", "Maximize Partner, Family & Pet Bonds (100%)", "Instant harmony with Partner, Parents, Sibling & Pet") {
                        save.edit()
                            .putInt("kt_partner_bond", 100)
                            .putInt("kt_fam_parents_bond", 100)
                            .putInt("kt_fam_sibling_bond", 100)
                            .putInt("kt_pet_bond", 100)
                            .apply()
                        engine.saveGame()
                        onShellSync()
                        "💖 All family, partner & pet bonds maximized to 100%!"
                    },
                    DesiLiveHubAction("💳", "Boost CIBIL Score to 900 & Clear Criminal Record", "Unlocks prime ₹50L credit lines & all security clearances") {
                        save.edit()
                            .putInt("kt_cibil_score", 900)
                            .putBoolean("criminal_record", false)
                            .putInt("kt_prison_years_left", 0)
                            .putInt("kt_gamble_addiction", 0)
                            .apply()
                        engine.saveGame()
                        onShellSync()
                        "🛡️ CIBIL set to 900/900 & clean citizen record restored!"
                    },
                    DesiLiveHubAction("🌟", "Boost Celebrity Fame (+25%)", "Current Fame: ${engine.getFame()}%") {
                        DesiLifeProfile.adjustStat(save, "kt_fame", 25)
                        engine.saveGame()
                        onShellSync()
                        "🌟 Fame surged to ${engine.getFame()}%!"
                    }
                )
            },
            onClose = { onShellSync() }
        )
    }

    private fun openCustomIdentityEditor(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        val dialog = Dialog(activity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val nameInput = EditText(activity).apply {
            setText(engine.playerName)
            hint = "Character Name"
            setTextColor(DesiTheme.TEXT_PRIMARY)
            setHintTextColor(DesiTheme.TEXT_SECONDARY)
            background = DesiTheme.rounded(DesiTheme.BG_CARD, 14, activity, strokeColor = DesiTheme.BORDER_SUBTLE)
            setPadding(DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 12), DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 12))
            isSingleLine = true
        }

        val cityInput = EditText(activity).apply {
            setText(engine.city)
            hint = "Custom Hometown (e.g. Brahmavara, Udupi)"
            setTextColor(DesiTheme.TEXT_PRIMARY)
            setHintTextColor(DesiTheme.TEXT_SECONDARY)
            background = DesiTheme.rounded(DesiTheme.BG_CARD, 14, activity, strokeColor = DesiTheme.BORDER_SUBTLE)
            setPadding(DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 12), DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 12))
            isSingleLine = true
        }

        val card = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            background = DesiTheme.rounded(DesiTheme.BG_SURFACE, 24, activity, strokeColor = DesiTheme.GOLD, strokeDp = 1)
            setPadding(DesiTheme.dp(activity, 18), DesiTheme.dp(activity, 18), DesiTheme.dp(activity, 18), DesiTheme.dp(activity, 16))

            addView(DesiTheme.pill(activity, "🏙️ CUSTOM IDENTITY & HOMETOWN", DesiTheme.BG_CARD_ALT, DesiTheme.GOLD, strokeColor = DesiTheme.BORDER_GOLD))
            addView(DesiTheme.label(activity, "CHARACTER NAME", 11f, DesiTheme.GOLD, bold = true).apply {
                setPadding(0, DesiTheme.dp(activity, 12), 0, DesiTheme.dp(activity, 5))
            })
            addView(nameInput, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))

            addView(DesiTheme.label(activity, "CUSTOM HOMETOWN CITY", 11f, DesiTheme.GOLD, bold = true).apply {
                setPadding(0, DesiTheme.dp(activity, 12), 0, DesiTheme.dp(activity, 5))
            })
            addView(cityInput, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                setMargins(0, 0, 0, DesiTheme.dp(activity, 16))
            })

            addView(DesiTheme.primaryButton(activity, "✨  SAVE IDENTITY") {
                val newName = nameInput.text.toString().trim().ifEmpty { engine.playerName }
                val newCity = cityInput.text.toString().trim().ifEmpty { engine.city }
                engine.playerName = newName
                engine.city = newCity
                engine.saveGame()
                engine.addLifeEvent("🏙️ Updated identity to $newName from $newCity.")
                dialog.dismiss()
                onShellSync()
            }, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                setMargins(0, 0, 0, DesiTheme.dp(activity, 8))
            })

            addView(DesiTheme.secondaryButton(activity, "CANCEL") { dialog.dismiss() }, LinearLayout.LayoutParams(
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
        dialog.setOnDismissListener { DesiPremiumFx.popModalBlur() }
        DesiPremiumFx.pushModalBlur()
        dialog.show()
        LiveAnimations.popIn(card)
    }
}
