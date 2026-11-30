package com.desilife.app.core

import android.app.Activity
import android.app.Dialog
import android.content.SharedPreferences
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Window
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import com.desilife.app.engine.DesiLifeProfile
import com.desilife.app.ui.DesiLiveHubAction
import com.desilife.app.ui.DesiLiveStatPill
import com.desilife.app.ui.DesiPremiumFx
import com.desilife.app.ui.DesiSoundFX
import com.desilife.app.ui.DesiTheme
import com.desilife.app.ui.LiveAnimations

object DesiCustomPeople {

    data class CustomPerson(
        val slot: Int,
        val name: String,
        val relation: String,
        val bond: Int
    )

    private val RELATIONS = arrayOf(
        "Best Friend",
        "Childhood Buddy",
        "Office Colleague",
        "Cricket Teammate",
        "Startup Co-Founder",
        "Arch-Rival"
    )

    fun getCustomPeople(save: SharedPreferences): List<CustomPerson> {
        val list = mutableListOf<CustomPerson>()
        for (slot in 1..6) {
            val name = save.getString("kt_cust_p_name_$slot", "") ?: ""
            if (name.isNotBlank()) {
                val rel = save.getString("kt_cust_p_rel_$slot", "Best Friend") ?: "Best Friend"
                val bond = save.getInt("kt_cust_p_bond_$slot", 75).coerceIn(0, 100)
                list.add(CustomPerson(slot, name, rel, bond))
            }
        }
        return list
    }

    fun getCount(save: SharedPreferences): Int = getCustomPeople(save).size

    fun getSummary(save: SharedPreferences): String {
        val people = getCustomPeople(save)
        return if (people.isEmpty()) "Add your own custom friends, colleagues & rivals into your life story!"
        else "${people.size}/6 Custom People • ${people.joinToString(", ") { it.name }}"
    }

    fun openCustomPeopleHub(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        val save = engine.save
        var selectedSlot = 0

        DesiTheme.showLiveActionHub(
            activity = activity,
            title = "👥 CUSTOM PEOPLE & INNER CIRCLE",
            subtitleProvider = {
                val list = getCustomPeople(save)
                if (list.isEmpty()) "Create up to 6 custom friends, teammates or rivals — they appear in your life events!"
                else "Active Custom Characters: ${list.size}/6 (They appear dynamically in your life scenarios!)"
            },
            statsProvider = {
                val list = getCustomPeople(save)
                val avg = if (list.isEmpty()) 0 else list.sumOf { it.bond } / list.size
                listOf(
                    DesiLiveStatPill("👥 Added", "${list.size}/6", DesiTheme.GOLD),
                    DesiLiveStatPill("💛 Avg Bond", "$avg%", DesiTheme.STAT_HAPPY),
                    DesiLiveStatPill("😊 Happy", "${engine.happiness}%", DesiTheme.STAT_SMARTS)
                )
            },
            actionsProvider = {
                val people = getCustomPeople(save)
                val list = mutableListOf<DesiLiveHubAction>()

                if (selectedSlot > 0 && people.any { it.slot == selectedSlot }) {
                    val person = people.first { it.slot == selectedSlot }
                    list.add(
                        DesiLiveHubAction("⬅️", "Back to Custom People Roster (${people.size}/6)", "Currently interacting with ${person.name} (${person.relation})") {
                            selectedSlot = 0
                            "Viewing all custom characters."
                        }
                    )
                    list.add(
                        DesiLiveHubAction("☕", "Filter Coffee & Catch-Up with ${person.name} (₹300)", "Bond +12%, Happiness +7%, Stress -8%") {
                            if (engine.money < 300) {
                                DesiSoundFX.alert()
                                "⚠️ Coffee & snacks cost ₹300 cash."
                            } else {
                                val nb = (person.bond + 12).coerceAtMost(100)
                                save.edit().putInt("kt_cust_p_bond_${person.slot}", nb).apply()
                                engine.applyDelta(
                                    cashDelta = -300,
                                    happinessDelta = 7,
                                    stressDelta = -8,
                                    logText = "☕ Caught up with your ${person.relation} ${person.name} over filter coffee (Bond: $nb%)."
                                )
                                onShellSync()
                                "☕ Great chat with ${person.name}! Bond rose to $nb%."
                            }
                        }
                    )
                    list.add(
                        DesiLiveHubAction("🏏", "Weekend Hangout / Cricket with ${person.name} (₹1,000)", "Bond +16%, Health +4%, Happiness +10%") {
                            if (engine.money < 1_000) {
                                DesiSoundFX.alert()
                                "⚠️ Outing & turf booking costs ₹1,000 cash."
                            } else {
                                val nb = (person.bond + 16).coerceAtMost(100)
                                save.edit().putInt("kt_cust_p_bond_${person.slot}", nb).apply()
                                engine.applyDelta(
                                    cashDelta = -1_000,
                                    healthDelta = 4,
                                    happinessDelta = 10,
                                    stressDelta = -10,
                                    logText = "🏏 Spent an awesome weekend hanging out with ${person.name} (Bond: $nb%)!"
                                )
                                onShellSync()
                                "🏏 Unforgettable hangout with ${person.name}! Bond $nb%."
                            }
                        }
                    )
                    list.add(
                        DesiLiveHubAction("🧠", "Brainstorm & Share Advice with ${person.name} (Free)", "Smarts +3%, Bond +8%, Stress -5%") {
                            val nb = (person.bond + 8).coerceAtMost(100)
                            save.edit().putInt("kt_cust_p_bond_${person.slot}", nb).apply()
                            engine.applyDelta(
                                intelDelta = 3,
                                stressDelta = -5,
                                logText = "🧠 Brainstormed life & career ideas with ${person.name}."
                            )
                            onShellSync()
                            "🧠 Sharp perspective from ${person.name}! Smarts +3%, Bond $nb%."
                        }
                    )
                    list.add(
                        DesiLiveHubAction("🗑️", "Remove ${person.name} from Custom List", "Frees up Slot #${person.slot}") {
                            save.edit()
                                .remove("kt_cust_p_name_${person.slot}")
                                .remove("kt_cust_p_rel_${person.slot}")
                                .remove("kt_cust_p_bond_${person.slot}")
                                .apply()
                            selectedSlot = 0
                            onShellSync()
                            "Removed ${person.name} from your custom roster."
                        }
                    )
                } else {
                    if (people.size < 6) {
                        val freeSlot = (1..6).first { s -> (save.getString("kt_cust_p_name_$s", "") ?: "").isBlank() }
                        list.add(
                            DesiLiveHubAction("➕", "Create New Custom Person (Slot #$freeSlot of 6)", "Add your own friend, colleague, teammate or rival!") {
                                openCreatePersonDialog(activity, engine, freeSlot, onShellSync)
                                "✏️ Opening Custom Character Creator..."
                            }
                        )
                    }

                    people.forEach { p ->
                        val ico = if (p.relation.contains("Rival")) "⚔️" else "🤝"
                        list.add(
                            DesiLiveHubAction(ico, "${p.name} — ${p.relation}", "Bond: ${p.bond}% • Tap to interact or manage") {
                                selectedSlot = p.slot
                                "Selected ${p.name} (${p.relation})."
                            }
                        )
                    }
                }

                list
            },
            onClose = { onShellSync() }
        )
    }

    private fun openCreatePersonDialog(
        activity: Activity,
        engine: DesiEngine,
        slot: Int,
        onShellSync: () -> Unit
    ) {
        val dialog = Dialog(activity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val nameInput = EditText(activity).apply {
            hint = "Enter Name (e.g. Sharath, Gauri, Rahul)"
            setTextColor(DesiTheme.TEXT_PRIMARY)
            setHintTextColor(DesiTheme.TEXT_SECONDARY)
            background = DesiTheme.rounded(DesiTheme.BG_CARD, 14, activity, strokeColor = DesiTheme.BORDER_SUBTLE)
            setPadding(DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 12), DesiTheme.dp(activity, 14), DesiTheme.dp(activity, 12))
            isSingleLine = true
        }

        val relSpinner = Spinner(activity).apply {
            adapter = ArrayAdapter(activity, android.R.layout.simple_spinner_dropdown_item, RELATIONS)
            background = DesiTheme.rounded(DesiTheme.BG_CARD, 14, activity, strokeColor = DesiTheme.BORDER_SUBTLE)
        }

        val card = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            background = DesiTheme.rounded(DesiTheme.BG_SURFACE, 24, activity, strokeColor = DesiTheme.GOLD, strokeDp = 1)
            setPadding(DesiTheme.dp(activity, 18), DesiTheme.dp(activity, 18), DesiTheme.dp(activity, 18), DesiTheme.dp(activity, 16))

            addView(DesiTheme.pill(activity, "👥 ADD CUSTOM PERSON (SLOT #$slot)", DesiTheme.BG_CARD_ALT, DesiTheme.GOLD, strokeColor = DesiTheme.BORDER_GOLD))
            addView(DesiTheme.label(activity, "PERSON'S NAME", 11f, DesiTheme.GOLD, bold = true).apply {
                setPadding(0, DesiTheme.dp(activity, 12), 0, DesiTheme.dp(activity, 5))
            })
            addView(nameInput, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))

            addView(DesiTheme.label(activity, "RELATIONSHIP TO YOU", 11f, DesiTheme.GOLD, bold = true).apply {
                setPadding(0, DesiTheme.dp(activity, 12), 0, DesiTheme.dp(activity, 5))
            })
            addView(relSpinner, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                setMargins(0, 0, 0, DesiTheme.dp(activity, 16))
            })

            addView(DesiTheme.primaryButton(activity, "✨  ADD TO MY LIFE") {
                val pName = nameInput.text.toString().trim()
                if (pName.isEmpty()) {
                    DesiSoundFX.alert()
                    return@primaryButton
                }
                val rel = RELATIONS[relSpinner.selectedItemPosition]
                val startBond = if (rel == "Arch-Rival") 20 else 78
                engine.save.edit()
                    .putString("kt_cust_p_name_$slot", pName)
                    .putString("kt_cust_p_rel_$slot", rel)
                    .putInt("kt_cust_p_bond_$slot", startBond)
                    .apply()
                engine.addLifeEvent("👥 Added $pName ($rel) into your personal circle!")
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
