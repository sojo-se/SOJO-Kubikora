package se.sojo.kubikora

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import java.util.Locale

@Composable
actual fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit) {
    BackHandler(enabled = enabled, onBack = onBack)
}

actual fun isTouchDevice(): Boolean = true

actual fun systemLanguageCode(): String = Locale.getDefault().language
