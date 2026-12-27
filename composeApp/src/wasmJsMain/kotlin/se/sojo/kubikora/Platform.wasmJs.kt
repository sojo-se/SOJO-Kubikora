package se.sojo.kubikora

import androidx.compose.runtime.Composable
import kotlinx.browser.window

@Composable
actual fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit) {
    // Browser navigation is handled by the in-app back controls.
}

actual fun isTouchDevice(): Boolean = false

actual fun systemLanguageCode(): String = window.navigator.language
