package com.desilife.app.data

import android.content.Context
import com.desilife.app.model.GameState
import com.google.gson.Gson

object SaveRepository {

    private const val PREFS_NAME = "desilife_saves_v1"
    private const val KEY_PREFIX = "save_"
    private val gson = Gson()

    @JvmStatic
    fun saveGame(context: Context, state: GameState) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(KEY_PREFIX + state.slotId, gson.toJson(state))
            .apply()
    }

    @JvmStatic
    fun loadGame(context: Context, slotId: String): GameState? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_PREFIX + slotId, null) ?: return null
        return runCatching { gson.fromJson(json, GameState::class.java) }.getOrNull()
    }

    @JvmStatic
    fun listAllSlots(context: Context): List<GameState> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.all.entries
            .filter { it.key.startsWith(KEY_PREFIX) && it.value is String }
            .mapNotNull { runCatching { gson.fromJson(it.value as String, GameState::class.java) }.getOrNull() }
            .sortedBy { it.slotId }
    }

    @JvmStatic
    fun deleteSlot(context: Context, slotId: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().remove(KEY_PREFIX + slotId).apply()
    }
}
