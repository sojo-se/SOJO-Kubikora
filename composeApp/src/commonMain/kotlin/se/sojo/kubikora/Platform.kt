package se.sojo.kubikora

import androidx.compose.runtime.Composable

/** Android maps this to the system back gesture; other platforms have no-op. */
@Composable
expect fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit)

/** True on phone/tablet targets where the on-screen control pad is essential. */
expect fun isTouchDevice(): Boolean

/** Returns the preferred system language code, for example "sv" or "en". */
expect fun systemLanguageCode(): String
