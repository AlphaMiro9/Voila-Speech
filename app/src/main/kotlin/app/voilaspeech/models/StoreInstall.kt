package app.voilaspeech.models

import android.content.Context
import android.os.Build

/** Whether an app store installed Voilà Speech: the store then brings new versions, not this app's own hint. */
object StoreInstall {
    private val STORES = setOf("org.fdroid.fdroid", "org.fdroid.basic", "dev.zapstore.app")

    fun fromStore(context: Context): Boolean = isStore(runCatching { installer(context) }.getOrNull())

    internal fun isStore(installer: String?): Boolean = installer in STORES

    private fun installer(context: Context): String? {
        val packages = context.packageManager
        return if (Build.VERSION.SDK_INT >= 30) {
            packages.getInstallSourceInfo(context.packageName).installingPackageName
        } else {
            @Suppress("DEPRECATION")
            packages.getInstallerPackageName(context.packageName)
        }
    }
}
