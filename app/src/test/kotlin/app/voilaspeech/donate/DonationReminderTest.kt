package app.voilaspeech.donate

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DonationReminderTest {
    private val now = 1_800_000_000_000L

    @Test
    fun acceptsDatesUpToOneIntervalAhead() {
        assertTrue(DonationReminder.plausible(now, now))
        assertTrue(DonationReminder.plausible(now - 1, now))
        assertTrue(DonationReminder.plausible(now + DonationReminder.INTERVAL_MS, now))
    }

    @Test
    fun startsOverWhenUnsetOrTheClockWasWrong() {
        assertFalse(DonationReminder.plausible(0, now))
        assertFalse(DonationReminder.plausible(now + DonationReminder.INTERVAL_MS + 1, now))
    }
}
