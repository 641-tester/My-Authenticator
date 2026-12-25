package proton.android.authenticator.features.shared.usecases.clipboards

import android.content.Context

object CustomSecurityPrefs {

    private const val PREFS_NAME = "custom_security_prefs"
    private const val KEY_APP_LOCK_TIMEOUT_MINUTES = "app_lock_timeout_minutes"
    private const val KEY_CLIPBOARD_CLEAR_SECONDS = "clipboard_clear_seconds"

    @Volatile
    var cachedClipboardClearSeconds: Int = 30

    fun getAppLockTimeoutMinutes(context: Context): Int =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getInt(KEY_APP_LOCK_TIMEOUT_MINUTES, 0)
            .coerceIn(0, 60)

    fun setAppLockTimeoutMinutes(context: Context, minutes: Int) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_APP_LOCK_TIMEOUT_MINUTES, minutes.coerceIn(0, 60))
            .apply()
    }

    fun getClipboardClearSeconds(context: Context): Int =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getInt(KEY_CLIPBOARD_CLEAR_SECONDS, 30)
            .also { cachedClipboardClearSeconds = it }

    fun setClipboardClearSeconds(context: Context, seconds: Int) {
        cachedClipboardClearSeconds = seconds
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_CLIPBOARD_CLEAR_SECONDS, seconds)
            .apply()
    }
}
