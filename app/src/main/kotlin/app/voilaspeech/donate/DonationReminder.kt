package app.voilaspeech.donate

import android.content.Context
import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import java.util.concurrent.TimeUnit

/** Where donations go. */
object Donations {
    // TODO: the page's real address; do not merge before
    const val KOFI = "ko-fi.com"
    const val LIGHTNING = "m.g@cake.cash"
}

/**
 * Asks for a small donation every two months, in place of the voice keyboard; the first time two months after the
 * keyboard was first used. Kept apart from the settings: nothing here is for the user to set.
 */
class DonationReminder(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("donate", Context.MODE_PRIVATE)
    private var openedAt = 0L

    /** The request is on screen. */
    var open by mutableStateOf(false)
        private set

    /** Opens the request if it is time; whether it did. */
    fun openIfDue(): Boolean {
        val now = System.currentTimeMillis()
        val next = prefs.getLong(NEXT, 0)
        if (!plausible(next, now)) postpone(now)
        open = plausible(next, now) && now >= next
        openedAt = SystemClock.elapsedRealtime()
        return open
    }

    /** The user dismissed it: the next one is two months away. */
    fun dismiss() {
        postpone(System.currentTimeMillis())
        open = false
    }

    /** The keyboard went away. Apps may close it right after opening: that does not count as seen. */
    fun keyboardHidden() {
        if (open && SystemClock.elapsedRealtime() - openedAt >= SEEN_MS) postpone(System.currentTimeMillis())
        open = false
    }

    /** For tests: the request comes the next time the keyboard opens. */
    fun makeDue() = prefs.edit { putLong(NEXT, System.currentTimeMillis()) }

    private fun postpone(now: Long) = prefs.edit { putLong(NEXT, now + INTERVAL_MS) }

    companion object {
        private const val NEXT = "next"
        private const val SEEN_MS = 2_000L
        internal val INTERVAL_MS = TimeUnit.DAYS.toMillis(60)

        /** Not set yet, or further away than it can be (the clock was wrong): starts over. */
        internal fun plausible(next: Long, now: Long): Boolean = next > 0 && next <= now + INTERVAL_MS
    }
}
