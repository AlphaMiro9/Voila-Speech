package app.voilaspeech.models

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StoreInstallTest {
    @Test
    fun knowsTheStores() {
        assertTrue(StoreInstall.isStore("org.fdroid.fdroid"))
        assertTrue(StoreInstall.isStore("org.fdroid.basic"))
        assertTrue(StoreInstall.isStore("dev.zapstore.app"))
    }

    @Test
    fun anythingElseKeepsTheHint() {
        assertFalse(StoreInstall.isStore(null))
        assertFalse(StoreInstall.isStore("com.android.packageinstaller"))
        assertFalse(StoreInstall.isStore("org.mozilla.firefox"))
    }
}
