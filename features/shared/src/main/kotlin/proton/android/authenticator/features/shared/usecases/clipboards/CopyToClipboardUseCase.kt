/*
 * Copyright (c) 2025 Proton AG
 * This file is part of Proton AG and Proton Authenticator.
 *
 * Proton Authenticator is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Proton Authenticator is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with Proton Authenticator.  If not, see <https://gnu.org>.
 */

package proton.android.authenticator.features.shared.usecases.clipboards

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.os.Build
import android.os.PersistableBundle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

class CopyToClipboardUseCase @Inject constructor(
    private val clipboardManager: ClipboardManager
) {

    operator fun invoke(text: String, isSensitive: Boolean): Boolean {
        val isSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

        val result = if (isSupported) {
            ClipDescription.EXTRA_IS_SENSITIVE
        } else {
            CLIPBOARD_EXTRA_IS_SENSITIVE_KEY_COMPAT
        }
            .let { key ->
                PersistableBundle().apply { putBoolean(key, isSensitive) }
            }
            .let { bundle ->
                ClipData.newPlainText(CLIPBOARD_LABEL, text).apply { description.extras = bundle }
            }
            .also(clipboardManager::setPrimaryClip)
            .let { isSupported }

        if (isSensitive) {
            scheduleClipboardClear(copiedText = text)
        }

        return result
    }

    private fun scheduleClipboardClear(copiedText: String) {
        clearJob?.cancel()
        val clearAfterSeconds = CustomSecurityPrefs.cachedClipboardClearSeconds
        if (clearAfterSeconds <= 0) return

        clearJob = scope.launch {
            delay(clearAfterSeconds * 1_000L)
            val currentClip = clipboardManager.primaryClip?.getItemAt(0)?.text?.toString()
            if (currentClip == copiedText) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    clipboardManager.clearPrimaryClip()
                } else {
                    clipboardManager.setPrimaryClip(ClipData.newPlainText("", ""))
                }
            }
        }
    }

    private companion object {

        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        private var clearJob: Job? = null

        private const val CLIPBOARD_LABEL = "authenticator-contents"

        private const val CLIPBOARD_EXTRA_IS_SENSITIVE_KEY_COMPAT = "android.content.extra.IS_SENSITIVE"

    }

}
