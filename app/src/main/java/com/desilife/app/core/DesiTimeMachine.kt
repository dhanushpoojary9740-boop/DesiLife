package com.desilife.app.core

import android.app.Activity
import android.content.Context
import com.desilife.app.engine.DesiLifeProfile
import com.desilife.app.ui.DesiDialogChoice
import com.desilife.app.ui.DesiTheme
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object DesiTimeMachine {

    private const val PREFS_NAME = "DesiLifeTimeMachine"
    private const val KEY_HISTORY = "tm_snapshots_v1"
    private const val MAX_SNAPSHOTS = 3
    private val gson = Gson()

    private val ALL_GAME_PREFS = listOf(
        "DesiLifeSave",
        "desilife_finance_data",
        "desilife_loan_data",
        "desilife_bank_data",
        "desilife_household_data",
        "desilife_insurance_data",
        "desilife_investment_data",
        "desilife_career_data"
    )

    data class TypedPref(
        val type: String,
        val value: String,
        val setValues: List<String>? = null
    )

    data class TimeSnapshot(
        val age: Int,
        val ageMonths: Int,
        val playerName: String,
        val cash: Int,
        val health: Int,
        val happiness: Int,
        val prefDump: Map<String, Map<String, TypedPref>>
    )

    fun clearHistory(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().remove(KEY_HISTORY).apply()
    }

    fun captureSnapshot(context: Context, engine: DesiEngine) {
        if (!engine.hasSavedLife()) return
        engine.saveGame()

        val dump = mutableMapOf<String, Map<String, TypedPref>>()
        for (prefName in ALL_GAME_PREFS) {
            val prefs = context.getSharedPreferences(prefName, Context.MODE_PRIVATE)
            val entries = mutableMapOf<String, TypedPref>()
            for ((k, v) in prefs.all) {
                when (v) {
                    is Boolean -> entries[k] = TypedPref("B", v.toString())
                    is Int -> entries[k] = TypedPref("I", v.toString())
                    is Long -> entries[k] = TypedPref("L", v.toString())
                    is Float -> entries[k] = TypedPref("F", v.toString())
                    is String -> entries[k] = TypedPref("S", v)
                    is Set<*> -> entries[k] = TypedPref("SS", "", v.filterIsInstance<String>())
                }
            }
            dump[prefName] = entries
        }

        val snap = TimeSnapshot(
            age = engine.age,
            ageMonths = engine.ageMonths,
            playerName = engine.playerName,
            cash = engine.money,
            health = engine.health,
            happiness = engine.happiness,
            prefDump = dump
        )

        val list = getSnapshots(context).toMutableList()
        // Avoid duplicating identical age+month snapshot
        list.removeAll { it.age == snap.age && it.ageMonths == snap.ageMonths && it.playerName == snap.playerName }
        list.add(0, snap)
        val trimmed = list.take(MAX_SNAPSHOTS)

        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY_HISTORY, gson.toJson(trimmed)).apply()
    }

    fun getSnapshots(context: Context): List<TimeSnapshot> {
        val json = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_HISTORY, null) ?: return emptyList()
        val type = object : TypeToken<List<TimeSnapshot>>() {}.type
        return runCatching { gson.fromJson<List<TimeSnapshot>>(json, type) }.getOrDefault(emptyList())
    }

    private fun restoreSnapshot(context: Context, snap: TimeSnapshot) {
        for (prefName in ALL_GAME_PREFS) {
            val editor = context.getSharedPreferences(prefName, Context.MODE_PRIVATE).edit()
            editor.clear()
            val entries = snap.prefDump[prefName].orEmpty()
            for ((k, tp) in entries) {
                when (tp.type) {
                    "B" -> editor.putBoolean(k, tp.value.toBoolean())
                    "I" -> editor.putInt(k, tp.value.toIntOrNull() ?: 0)
                    "L" -> editor.putLong(k, tp.value.toLongOrNull() ?: 0L)
                    "F" -> editor.putFloat(k, tp.value.toFloatOrNull() ?: 0f)
                    "S" -> editor.putString(k, tp.value)
                    "SS" -> editor.putStringSet(k, tp.setValues?.toSet() ?: emptySet())
                }
            }
            editor.commit()
        }
        // Keep only snapshots older than the restored point
        val remaining = getSnapshots(context).filter { it.age < snap.age }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY_HISTORY, gson.toJson(remaining)).apply()
    }

    fun openTimeMachineHub(
        activity: Activity,
        engine: DesiEngine,
        onRewound: (Int) -> Unit
    ) {
        val snaps = getSnapshots(activity).filter { it.playerName == engine.playerName }
        if (snaps.isEmpty()) {
            DesiTheme.showInfoSheet(
                activity,
                "⏳ DESI TIME MACHINE",
                "Age up at least once to start recording Time Machine checkpoints!\n\nYour last 3 years are backed up automatically so you can undo any crash, failed exam, or risky choice."
            )
            return
        }

        val choices = snaps.mapIndexed { idx, snap ->
            val yearsBack = (engine.age - snap.age).coerceAtLeast(1)
            val label = "Rewind to Age ${snap.age} (${yearsBack}y ago)"
            val sub = "Cash: ${DesiLifeProfile.formatInr(snap.cash.toLong())} • ❤️ ${snap.health}% • 😊 ${snap.happiness}%"
            DesiDialogChoice("⏳", label, sub) {
                restoreSnapshot(activity, snap)
                onRewound(snap.age)
            }
        }

        DesiTheme.showChoiceSheet(
            activity,
            "⏳ DESI TIME MACHINE",
            "Select a past checkpoint to warp time backward in 0ms!",
            choices
        )
    }
}
