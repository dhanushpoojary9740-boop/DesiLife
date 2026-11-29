package com.desilife.app.engine

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.widget.Toast
import com.google.gson.Gson

object SaveSlotManager {

    private const val SLOT_PREFS = "DesiLifeMultiSlots"
    private const val MAX_SLOTS = 5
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
        val type: String, // B, I, L, F, S, SS
        val value: String,
        val setValues: List<String>? = null
    )

    data class SlotSnapshot(
        val slotNumber: Int,
        val playerName: String,
        val age: Int,
        val city: String,
        val country: String,
        val generation: Int,
        val cash: Int,
        val savedAtMillis: Long,
        val prefDump: Map<String, Map<String, TypedPref>>
    )

    @JvmStatic
    fun saveToSlot(context: Context, slotNumber: Int): Boolean {
        val mainSave = context.getSharedPreferences("DesiLifeSave", Context.MODE_PRIVATE)
        if (!mainSave.getBoolean("created", false)) return false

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
                    is Set<*> -> entries[k] = TypedPref(
                        "SS", "", v.filterIsInstance<String>()
                    )
                }
            }
            dump[prefName] = entries
        }

        val snapshot = SlotSnapshot(
            slotNumber = slotNumber,
            playerName = mainSave.getString("name", "Player") ?: "Player",
            age = mainSave.getInt("age", 0),
            city = mainSave.getString("city", "Bengaluru") ?: "Bengaluru",
            country = mainSave.getString("kt_country", "India") ?: "India",
            generation = mainSave.getInt("kt_generation", 1),
            cash = mainSave.getInt("money", 0),
            savedAtMillis = System.currentTimeMillis(),
            prefDump = dump
        )

        context.getSharedPreferences(SLOT_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString("slot_$slotNumber", gson.toJson(snapshot))
            .apply()
        return true
    }

    @JvmStatic
    fun loadFromSlot(context: Context, slotNumber: Int): Boolean {
        val json = context.getSharedPreferences(SLOT_PREFS, Context.MODE_PRIVATE)
            .getString("slot_$slotNumber", null) ?: return false

        val snapshot = runCatching { gson.fromJson(json, SlotSnapshot::class.java) }.getOrNull()
            ?: return false

        for (prefName in ALL_GAME_PREFS) {
            val editor = context.getSharedPreferences(prefName, Context.MODE_PRIVATE).edit()
            editor.clear()
            val entries = snapshot.prefDump[prefName].orEmpty()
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
        return true
    }

    @JvmStatic
    fun deleteSlot(context: Context, slotNumber: Int) {
        context.getSharedPreferences(SLOT_PREFS, Context.MODE_PRIVATE)
            .edit().remove("slot_$slotNumber").apply()
    }

    @JvmStatic
    fun openSlotsDialog(activity: Activity, onLoaded: Runnable) {
        val slotPrefs = activity.getSharedPreferences(SLOT_PREFS, Context.MODE_PRIVATE)
        val labels = Array(MAX_SLOTS) { idx ->
            val slot = idx + 1
            val json = slotPrefs.getString("slot_$slot", null)
            val snap = json?.let {
                runCatching { gson.fromJson(it, SlotSnapshot::class.java) }.getOrNull()
            }
            if (snap == null) {
                "Slot $slot — [Empty]"
            } else {
                "Slot $slot — ${snap.playerName} (Age ${snap.age}, Gen #${snap.generation}) • ${DesiLifeProfile.formatInr(snap.cash.toLong())}"
            }
        }

        AlertDialog.Builder(activity)
            .setTitle("💾 Save Slots (Up to 5 Lives)")
            .setItems(labels) { _, which ->
                val slot = which + 1
                val hasData = slotPrefs.contains("slot_$slot")
                val actions = if (hasData) {
                    arrayOf("Save Current Life Here", "Load This Life", "Delete Slot")
                } else {
                    arrayOf("Save Current Life Here")
                }

                AlertDialog.Builder(activity)
                    .setTitle("Manage Slot $slot")
                    .setItems(actions) { _, act ->
                        when (act) {
                            0 -> {
                                if (saveToSlot(activity, slot)) {
                                    Toast.makeText(activity, "Saved current life to Slot $slot!", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(activity, "Start a life first before saving.", Toast.LENGTH_SHORT).show()
                                }
                            }
                            1 -> {
                                if (loadFromSlot(activity, slot)) {
                                    Toast.makeText(activity, "Loaded Slot $slot!", Toast.LENGTH_SHORT).show()
                                    onLoaded.run()
                                }
                            }
                            2 -> {
                                deleteSlot(activity, slot)
                                Toast.makeText(activity, "Slot $slot cleared.", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
            .setNegativeButton("Close", null)
            .show()
    }
}
