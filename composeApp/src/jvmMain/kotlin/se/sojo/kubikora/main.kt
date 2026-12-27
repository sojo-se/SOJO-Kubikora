package se.sojo.kubikora

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import se.sojo.kubikora.i18n.AppStrings
import se.sojo.kubikora.i18n.languageForCode

fun main() = application {
    val title = AppStrings(languageForCode(systemLanguageCode())).title
    Window(
        onCloseRequest = ::exitApplication,
        title = title,
        state = rememberWindowState(width = 1180.dp, height = 840.dp),
    ) {
        App()
    }
}
