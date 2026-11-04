package com.jamiecarl.droneside.data.storage

import android.content.Context
import android.content.SharedPreferences

/** Which AUFPV club site the Live tab is watching (its base URL). */
class LiveClubStore(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("droneside_prefs", Context.MODE_PRIVATE)

    fun get(): String? = prefs.getString(KEY, null)

    fun set(baseUrl: String) {
        prefs.edit().putString(KEY, baseUrl).apply()
    }

    /** Asks the Live tab to open [eventId] next time it shows [baseUrl], instead of the club's current event. */
    fun setPendingEvent(baseUrl: String, eventId: Int) {
        prefs.edit().putString(KEY_PENDING_URL, baseUrl).putInt(KEY_PENDING_EVENT, eventId).apply()
    }

    /** The pending event for [baseUrl], cleared once read. Any other club's pending event is dropped too. */
    fun takePendingEvent(baseUrl: String): Int? {
        val url = prefs.getString(KEY_PENDING_URL, null) ?: return null
        val eventId = prefs.getInt(KEY_PENDING_EVENT, -1)
        prefs.edit().remove(KEY_PENDING_URL).remove(KEY_PENDING_EVENT).apply()
        return eventId.takeIf { url == baseUrl && it >= 0 }
    }

    fun hasPendingEvent(): Boolean = prefs.contains(KEY_PENDING_URL)

    private companion object {
        const val KEY = "liveClubUrl"
        const val KEY_PENDING_URL = "liveClubPendingUrl"
        const val KEY_PENDING_EVENT = "liveClubPendingEvent"
    }
}
