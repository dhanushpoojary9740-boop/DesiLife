package com.desilife.app.core

import android.app.Activity
import com.desilife.app.engine.DesiLifeProfile
import com.desilife.app.ui.DesiLiveHubAction
import com.desilife.app.ui.DesiLiveStatPill
import com.desilife.app.ui.DesiSoundFX
import com.desilife.app.ui.DesiTheme
import kotlin.random.Random

object DesiWellnessStudio {

    fun getMentalCondition(stress: Int): String = when {
        stress >= 80 -> "Severely Stressed"
        stress >= 60 -> "Highly Stressed"
        stress >= 35 -> "Moderately Stressed"
        else -> "Emotionally Stable"
    }

    fun getHealthCondition(health: Int): String = when {
        health >= 85 -> "Peak Vitality"
        health >= 65 -> "Healthy"
        health >= 40 -> "Needs Care"
        health >= 20 -> "Weakened"
        else -> "Critical"
    }

    private fun syncWellnessPrefs(engine: DesiEngine) {
        val stress = engine.getStress()
        val mCond = getMentalCondition(stress)
        val hCond = getHealthCondition(engine.health)
        engine.save.edit()
            .putInt("mental_stress", stress)
            .putInt("happiness", engine.happiness)
            .putString("mental_condition", mCond)
            .putString("health_condition", hCond)
            .apply()
    }

    /**
     * Instant-refresh Mental Wellness Studio — every tap updates Stress, Happiness, Condition & Cash in 0ms!
     */
    fun openMentalWellnessHub(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        syncWellnessPrefs(engine)

        DesiTheme.showLiveActionHub(
            activity = activity,
            title = "🧠 MENTAL WELLNESS STUDIO",
            subtitleProvider = {
                val s = engine.getStress()
                val addTag = if (DesiWorldSync.isGamblingAddicted(engine.save)) "  •  🎰 Gambling Addiction ACTIVE!" else ""
                "Condition: ${getMentalCondition(s)}$addTag"
            },
            statsProvider = {
                val s = engine.getStress()
                listOf(
                    DesiLiveStatPill("😊 Happy", "${engine.happiness}%", DesiTheme.STAT_HAPPY),
                    DesiLiveStatPill("🌿 Stress", "$s%", if (s >= 65) DesiTheme.STAT_HEALTH else DesiTheme.STAT_STRESS),
                    DesiLiveStatPill("💰 Cash", DesiLifeProfile.formatInr(engine.money.toLong()), DesiTheme.GOLD)
                )
            },
            actionsProvider = {
                listOf(
                    DesiLiveHubAction("🧘", "Meditation & Pranayama (Free)", "Stress -15%, Happiness +5%") {
                        val drop = 12 + Random.nextInt(9)
                        engine.applyDelta(
                            stressDelta = -drop,
                            happinessDelta = 5,
                            logText = "🧘 Practised meditation & pranayama (Stress -$drop%)."
                        )
                        syncWellnessPrefs(engine)
                        onShellSync()
                        "🧘 Feeling calmer! Stress is now ${engine.getStress()}%."
                    },
                    DesiLiveHubAction("🌳", "Peaceful Nature Walk (Free)", "Stress -12%, Happiness +7%, Health +2%") {
                        engine.applyDelta(
                            stressDelta = -12,
                            happinessDelta = 7,
                            healthDelta = 2,
                            logText = "🌳 Took a refreshing evening walk in nature."
                        )
                        syncWellnessPrefs(engine)
                        onShellSync()
                        "🌳 Fresh air worked wonders! Stress ${engine.getStress()}%, Happy ${engine.happiness}%."
                    },
                    DesiLiveHubAction("👨‍👩‍👧", "Quality Family Time (Free)", "Stress -15%, Happiness +14%") {
                        engine.applyDelta(
                            stressDelta = -15,
                            happinessDelta = 14,
                            karmaDelta = 2,
                            logText = "👨‍👩‍👧 Spent warm, relaxing time with family."
                        )
                        syncWellnessPrefs(engine)
                        onShellSync()
                        "👨‍👩‍👧 Heart full! Happiness ${engine.happiness}%, Stress ${engine.getStress()}%."
                    },
                    DesiLiveHubAction("🧑‍⚕️", "Counselling Session (₹1,500)", "Stress -25%, Happiness +10%") {
                        if (engine.money < 1500) {
                            DesiSoundFX.alert()
                            "⚠️ Need ₹1,500 for counselling."
                        } else {
                            engine.applyDelta(
                                cashDelta = -1500,
                                stressDelta = -25,
                                happinessDelta = 10,
                                logText = "🧑‍⚕️ Attended a therapy & counselling session (₹1,500)."
                            )
                            syncWellnessPrefs(engine)
                            onShellSync()
                            "🧑‍⚕️ Counselling done! Stress dropped to ${engine.getStress()}%."
                        }
                    },
                    DesiLiveHubAction("🏥", "Specialist Consultation (₹3,000)", "Stress -40%, Happiness +15%") {
                        if (engine.money < 3000) {
                            DesiSoundFX.alert()
                            "⚠️ Need ₹3,000 for specialist consultation."
                        } else {
                            engine.applyDelta(
                                cashDelta = -3000,
                                stressDelta = -40,
                                happinessDelta = 15,
                                logText = "🏥 Completed specialist mental wellness consultation (₹3,000)."
                            )
                            syncWellnessPrefs(engine)
                            onShellSync()
                            "🏥 Specialist consultation complete! Stress: ${engine.getStress()}%, Happy: ${engine.happiness}%."
                        }
                    },
                    DesiLiveHubAction(
                        "🩺",
                        "De-Addiction & Rehab Programme (₹25,000)",
                        if (DesiWorldSync.isGamblingAddicted(engine.save)) "⚠️ ACTIVE ADDICTION — Tap to cure Gambling Addiction, Stress -25%, Karma +8!"
                        else "Reset Gambling Risk (${DesiWorldSync.getGamblingAddiction(engine.save)}%) to 0% & boost mental resilience"
                    ) {
                        if (engine.money < 25_000) {
                            DesiSoundFX.alert()
                            "⚠️ De-addiction rehab programme costs ₹25,000."
                        } else {
                            engine.save.edit().putInt("kt_gamble_addiction", 0).apply()
                            engine.applyDelta(
                                cashDelta = -25_000,
                                stressDelta = -25,
                                happinessDelta = 14,
                                karmaDelta = 8,
                                logText = "🩺 Completed De-Addiction & Rehab Programme! Gambling addiction completely cured!",
                                celebrate = "REHAB COMPLETE!"
                            )
                            syncWellnessPrefs(engine)
                            onShellSync()
                            "🎉 Clean slate! Gambling addiction cured (0%), Stress -25%, Karma +8!"
                        }
                    },
                    DesiLiveHubAction("🏖️", "Quick Coastal Weekend Break (₹3,000)", "Stress -30%, Happiness +18%") {
                        if (engine.money < 3000) {
                            DesiSoundFX.alert()
                            "⚠️ Need ₹3,000 for a weekend break."
                        } else {
                            engine.applyDelta(
                                cashDelta = -3000,
                                stressDelta = -30,
                                happinessDelta = 18,
                                logText = "🏖️ Took a rejuvenating coastal weekend getaway (₹3,000)."
                            )
                            syncWellnessPrefs(engine)
                            onShellSync()
                            "🏖️ Recharged! Stress: ${engine.getStress()}%, Happy: ${engine.happiness}%."
                        }
                    }
                )
            },
            onClose = { onShellSync() }
        )
    }

    /**
     * Instant-refresh Physical Health & Hospital Studio — zero lag, live bars & immediate updates!
     */
    fun openPhysicalHealthHub(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        syncWellnessPrefs(engine)

        DesiTheme.showLiveActionHub(
            activity = activity,
            title = "🏥 PHYSICAL HEALTH & HOSPITAL",
            subtitleProvider = {
                "Status: ${getHealthCondition(engine.health)}  •  Age ${engine.getFormattedAge()}"
            },
            statsProvider = {
                listOf(
                    DesiLiveStatPill("❤️ Health", "${engine.health}%", if (engine.health < 40) DesiTheme.STAT_HEALTH else DesiTheme.STAT_HAPPY),
                    DesiLiveStatPill("😊 Happy", "${engine.happiness}%", DesiTheme.STAT_HAPPY),
                    DesiLiveStatPill("💰 Cash", DesiLifeProfile.formatInr(engine.money.toLong()), DesiTheme.GOLD)
                )
            },
            actionsProvider = {
                listOf(
                    DesiLiveHubAction("🏃", "Morning Jog & Stretch (Free)", "Health +6%, Stress -5%") {
                        engine.applyDelta(
                            healthDelta = 6,
                            stressDelta = -5,
                            happinessDelta = 3,
                            logText = "🏃 Completed a brisk morning jog and stretching routine."
                        )
                        syncWellnessPrefs(engine)
                        onShellSync()
                        "🏃 Feeling energized! Health is now ${engine.health}%."
                    },
                    DesiLiveHubAction("🥗", "Balanced Desi Nutrition Week (₹1,000)", "Health +10%, Looks +2%, Stress -4%") {
                        if (engine.money < 1000) {
                            DesiSoundFX.alert()
                            "⚠️ Need ₹1,000 for fresh nutrition plan."
                        } else {
                            engine.applyDelta(
                                cashDelta = -1000,
                                healthDelta = 10,
                                looksDelta = 2,
                                stressDelta = -4,
                                logText = "🥗 Switched to a clean, protein-rich home meal plan."
                            )
                            syncWellnessPrefs(engine)
                            onShellSync()
                            "🥗 Healthy glow! Health is now ${engine.health}%."
                        }
                    },
                    DesiLiveHubAction("🩺", "Clinic Doctor Checkup (₹1,500)", "Health +18%, Happiness +4%") {
                        if (engine.money < 1500) {
                            DesiSoundFX.alert()
                            "⚠️ Need ₹1,500 for doctor checkup."
                        } else {
                            engine.applyDelta(
                                cashDelta = -1500,
                                healthDelta = 18,
                                happinessDelta = 4,
                                logText = "🩺 Visited a family physician for a medical checkup (₹1,500)."
                            )
                            syncWellnessPrefs(engine)
                            onShellSync()
                            "🩺 Doctor checkup complete! Health jumped to ${engine.health}%."
                        }
                    },
                    DesiLiveHubAction("🌿", "Kerala Ayurveda Wellness Retreat (₹5,000)", "Health +24%, Stress -22%, Happiness +10%") {
                        if (engine.money < 5000) {
                            DesiSoundFX.alert()
                            "⚠️ Need ₹5,000 for Ayurveda retreat."
                        } else {
                            engine.applyDelta(
                                cashDelta = -5000,
                                healthDelta = 24,
                                stressDelta = -22,
                                happinessDelta = 10,
                                logText = "🌿 Completed an authentic Kerala Ayurveda rejuvenation therapy."
                            )
                            syncWellnessPrefs(engine)
                            onShellSync()
                            "🌿 Rejuvenated! Health ${engine.health}%, Stress ${engine.getStress()}%."
                        }
                    },
                    DesiLiveHubAction("🏥", "Private Multispecialty Hospital (₹8,000)", "Health +40%, Restores severe illness") {
                        if (engine.money < 8000) {
                            DesiSoundFX.alert()
                            "⚠️ Need ₹8,000 for hospital treatment."
                        } else {
                            engine.applyDelta(
                                cashDelta = -8000,
                                healthDelta = 40,
                                happinessDelta = 6,
                                logText = "🏥 Received comprehensive multispecialty hospital care (₹8,000)."
                            )
                            syncWellnessPrefs(engine)
                            onShellSync()
                            "🏥 Full recovery care completed! Health is now ${engine.health}%."
                        }
                    }
                )
            },
            onClose = { onShellSync() }
        )
    }

    /**
     * Silent, clean annual wellness update — ZERO stacked AlertDialogs colliding with scenarios!
     * Returns an optional warning banner text if Health is critical or Stress is extreme.
     */
    fun applyAnnualWellnessTick(engine: DesiEngine): String? {
        // 1. Natural stress & happiness drift
        val stressGain = Random.nextInt(3, 12) + if (engine.age >= 60) Random.nextInt(1, 5) else 0
        val newStress = (engine.getStress() + stressGain).coerceIn(0, 100)
        engine.setStress(newStress)

        val happyDrift = Random.nextInt(-3, 5) - if (newStress >= 80) 5 else 0
        engine.happiness = (engine.happiness + happyDrift).coerceIn(0, 100)

        // 2. Natural physical health drift with age
        var healthDrift = when {
            engine.age >= 75 -> -Random.nextInt(3, 9)
            engine.age >= 55 -> -Random.nextInt(1, 5)
            else -> Random.nextInt(-3, 3)
        }
        if (newStress >= 85) healthDrift -= 3
        engine.health = (engine.health + healthDrift).coerceIn(0, 100)

        syncWellnessPrefs(engine)
        engine.saveGame()

        return when {
            engine.health in 1..28 -> {
                engine.addLifeEvent("⚠️ Health Alert: Your physical health dropped to ${engine.health}%. Visit Hospital soon!")
                "⚠️ Low Health (${engine.health}%) — Tap Health to recover!"
            }
            newStress >= 82 -> {
                engine.addLifeEvent("⚠️ Mental Wellness: High stress ($newStress%). Take time for meditation or a specialist!")
                "⚠️ High Stress ($newStress%) — Open Mental Wellness!"
            }
            else -> null
        }
    }
}
