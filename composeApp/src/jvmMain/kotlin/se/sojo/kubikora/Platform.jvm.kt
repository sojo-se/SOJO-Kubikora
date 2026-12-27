package se.sojo.kubikora

import androidx.compose.runtime.Composable
import java.util.Locale

@Composable
actual fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit) {
    // Desktop applications use the in-app navigation and window close button.
}

actual fun isTouchDevice(): Boolean = false

actual fun systemLanguageCode(): String = Locale.getDefault().language
