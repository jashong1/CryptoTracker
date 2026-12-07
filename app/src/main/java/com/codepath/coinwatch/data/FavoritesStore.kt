package com.codepath.coinwatch.data

import android.content.Context

/** Pinned coin ids, saved in SharedPreferences so they survive app restarts. */
class FavoritesStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("favorites", Context.MODE_PRIVATE)

    fun all(): Set<String> = prefs.getStringSet(KEY, emptySet())!!.toSet()

    fun isFavorite(id: String) = id in all()

    /** Pins or unpins the coin. Returns true if it is now a favorite. */
    fun toggle(id: String): Boolean {
        val updated = all().toMutableSet()
        val nowFavorite = if (id in updated) { updated.remove(id); false } else { updated.add(id); true }
        prefs.edit().putStringSet(KEY, updated).apply()
        return nowFavorite
    }

    private companion object {
        const val KEY = "ids"
    }
}
