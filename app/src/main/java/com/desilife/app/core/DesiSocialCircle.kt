package com.desilife.app.core

import android.app.Activity
import android.content.SharedPreferences
import com.desilife.app.engine.DesiLifeProfile
import com.desilife.app.ui.DesiLiveHubAction
import com.desilife.app.ui.DesiLiveStatPill
import com.desilife.app.ui.DesiSoundFX
import com.desilife.app.ui.DesiTheme
import kotlin.random.Random

object DesiSocialCircle {

    private data class NpcSlot(
        val id: String,
        val emoji: String,
        val role: String,
        val defaultName: String,
        val defaultBond: Int
    )

    private val SLOTS = listOf(
        NpcSlot("bestie", "🤜", "Childhood Best Friend", "Rohan Deshmukh", 82),
        NpcSlot("mentor", "🎓", "Senior Career Mentor", "Arvind Joshi", 68),
        NpcSlot("rival", "⚡", "Office / College Rival", "Siddharth Kapoor", 28),
        NpcSlot("rich_uncle", "💎", "NRI / Rich Uncle", "Prakash Hegde", 64),
        NpcSlot("gym_buddy", "🏋️", "Cricket & Gym Buddy", "Vikram Nair", 74)
    )

    private fun getBond(save: SharedPreferences, slot: NpcSlot): Int =
        save.getInt("kt_npc_bond_${slot.id}", slot.defaultBond).coerceIn(0, 100)

    private fun setBond(save: SharedPreferences, slot: NpcSlot, value: Int) {
        save.edit().putInt("kt_npc_bond_${slot.id}", value.coerceIn(0, 100)).apply()
    }

    fun getAverageBond(save: SharedPreferences): Int =
        (SLOTS.sumOf { getBond(save, it) } / SLOTS.size)

    fun getSummary(save: SharedPreferences): String =
        "5 Persistent Connections (Bestie, Mentor, Rival, Uncle & Squad) • Avg Bond ${getAverageBond(save)}%"

    fun openSocialCircleHub(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        val save = engine.save
        var selectedNpc = SLOTS.first()

        DesiTheme.showLiveActionHub(
            activity = activity,
            title = "🤝 FRIENDS, MENTORS & RIVALS",
            subtitleProvider = {
                "Selected: ${selectedNpc.emoji} ${selectedNpc.defaultName} (${selectedNpc.role}) • Bond: ${getBond(save, selectedNpc)}%"
            },
            statsProvider = {
                val b = getBond(save, selectedNpc)
                listOf(
                    DesiLiveStatPill("💖 Bond", "$b%", if (b >= 60) DesiTheme.STAT_HAPPY else if (b >= 35) DesiTheme.GOLD else DesiTheme.STAT_HEALTH),
                    DesiLiveStatPill("😊 Happy", "${engine.happiness}%", DesiTheme.STAT_HAPPY),
                    DesiLiveStatPill("🌿 Stress", "${engine.getStress()}%", DesiTheme.SAFFRON)
                )
            },
            actionsProvider = {
                val list = mutableListOf<DesiLiveHubAction>()

                // Quick cycle through all 5 Indian NPCs
                val curIdx = SLOTS.indexOf(selectedNpc)
                val nextNpc = SLOTS[(curIdx + 1) % SLOTS.size]
                list.add(
                    DesiLiveHubAction(
                        "🔄",
                        "Switch Person → ${nextNpc.emoji} ${nextNpc.defaultName} (${getBond(save, nextNpc)}%)",
                        "Current: ${selectedNpc.defaultName} (${selectedNpc.role}) • Tap to switch"
                    ) {
                        selectedNpc = nextNpc
                        "Switched to ${selectedNpc.defaultName} (${selectedNpc.role})!"
                    }
                )

                val name = selectedNpc.defaultName
                val bond = getBond(save, selectedNpc)

                list.add(
                    DesiLiveHubAction("☕", "Cutting Chai & Samosa Catch-up (₹300)", "Bond +10%, Happiness +6%, Stress -8%") {
                        if (engine.money < 300) {
                            DesiSoundFX.alert()
                            "⚠️ Cutting chai & samosas cost ₹300 cash."
                        } else {
                            setBond(save, selectedNpc, bond + 10)
                            engine.applyDelta(
                                cashDelta = -300,
                                happinessDelta = 6,
                                stressDelta = -8,
                                logText = "☕ Caught up with $name over hot filter coffee & samosas (Bond: ${getBond(save, selectedNpc)}%)."
                            )
                            onShellSync()
                            "☕ Great banter with $name! Bond rose to ${getBond(save, selectedNpc)}%."
                        }
                    }
                )

                if (selectedNpc.id == "mentor") {
                    list.add(
                        DesiLiveHubAction("🧠", "Ask Mentor for Career & Strategy Advice", "Needs Bond 65%+ • Smarts +5%, Skill XP boost!") {
                            if (bond < 65) {
                                DesiSoundFX.alert()
                                "⚠️ Build Bond to 65%+ with $name first!"
                            } else if (save.getBoolean("kt_npc_mentor_year", false)) {
                                DesiSoundFX.alert()
                                "⏳ Already had a mentoring session this year. Age up!"
                            } else {
                                save.edit().putBoolean("kt_npc_mentor_year", true).apply()
                                engine.applyDelta(
                                    intelDelta = 5,
                                    happinessDelta = 4,
                                    logText = "🎓 $name shared insider career & investing wisdom (+5 Smarts)!"
                                )
                                onShellSync()
                                "🎓 Goldmine advice from $name! Smarts +5%."
                            }
                        }
                    )
                }

                if (selectedNpc.id == "rich_uncle") {
                    list.add(
                        DesiLiveHubAction("🎁", "Seek Blessings & Festival Shagun Gift", "Needs Bond 75%+ • Receive ₹10,000–₹75,000 gift!") {
                            if (bond < 75) {
                                DesiSoundFX.alert()
                                "⚠️ Reach 75%+ Bond with $name to receive generous Shagun!"
                            } else if (save.getBoolean("kt_npc_uncle_year", false)) {
                                DesiSoundFX.alert()
                                "⏳ Already received Uncle's Shagun gift this year!"
                            } else {
                                save.edit().putBoolean("kt_npc_uncle_year", true).apply()
                                val gift = Random.nextInt(10_000, 75_000)
                                engine.applyDelta(
                                    cashDelta = gift,
                                    happinessDelta = 8,
                                    logText = "🎁 $name blessed you with ${DesiLifeProfile.formatInr(gift.toLong())} festival Shagun!"
                                )
                                onShellSync()
                                "🎁 Uncle gifted you ${DesiLifeProfile.formatInr(gift.toLong())}!"
                            }
                        }
                    )
                }

                if (selectedNpc.id == "rival") {
                    list.add(
                        DesiLiveHubAction("🔥", "Roast Rival in Front of Everyone", "Bond -15%, Happiness +7%, Fame +3%, Karma -4") {
                            setBond(save, selectedNpc, bond - 15)
                            engine.applyDelta(
                                happinessDelta = 7,
                                fameDelta = 3,
                                karmaDelta = -4,
                                logText = "🔥 Dropped a legendary roast on your rival $name in front of the whole crowd!"
                            )
                            onShellSync()
                            "🔥 Savage comeback! Crowd loved it (+3 Fame, Bond ${getBond(save, selectedNpc)}%)."
                        }
                    )
                    list.add(
                        DesiLiveHubAction("🤝", "Squash the Beef & Make Peace", "Bond +22%, Karma +10%, Stress -8%") {
                            setBond(save, selectedNpc, bond + 22)
                            engine.applyDelta(
                                karmaDelta = 10,
                                stressDelta = -8,
                                happinessDelta = 6,
                                logText = "🤝 Made peace with rival $name — turned competition into mutual respect!"
                            )
                            onShellSync()
                            "🤝 Respect earned! Bond jumped to ${getBond(save, selectedNpc)}% & Karma +10."
                        }
                    )
                } else {
                    list.add(
                        DesiLiveHubAction("🏏", "Play Weekend Turf Cricket / Hangout (₹1,000)", "Bond +14%, Health +5%, Stress -10%") {
                            if (engine.money < 1_000) {
                                DesiSoundFX.alert()
                                "⚠️ Turf booking requires ₹1,000 cash."
                            } else {
                                setBond(save, selectedNpc, bond + 14)
                                engine.applyDelta(
                                    cashDelta = -1_000,
                                    healthDelta = 5,
                                    stressDelta = -10,
                                    happinessDelta = 8,
                                    logText = "🏏 Played floodlit box cricket & chilled with $name!"
                                )
                                onShellSync()
                                "🏏 Epic turf match with $name! Bond ${getBond(save, selectedNpc)}%, Health +5%."
                            }
                        }
                    )
                }

                list
            },
            onClose = { onShellSync() }
        )
    }

    fun onAnnualReset(engine: DesiEngine) {
        engine.save.edit()
            .putBoolean("kt_npc_mentor_year", false)
            .putBoolean("kt_npc_uncle_year", false)
            .apply()
    }
}
