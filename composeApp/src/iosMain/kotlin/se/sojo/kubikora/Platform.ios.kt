package se.sojo.kubikora

import androidx.compose.runtime.Composable
import platform.Foundation.NSLocale

@Composable
actual fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit) {
    // iOS has no hardware back button; the in-app navigation handles it.
}

actual fun isTouchDevice(): Boolean = true

actual fun systemLanguageCode(): String =
    (NSLocale.preferredLanguages.firstOrNull() as? String) ?: "en"
