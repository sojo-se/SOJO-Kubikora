package se.sojo.kubikora

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import kotlinx.browser.document
import se.sojo.kubikora.i18n.AppStrings
import se.sojo.kubikora.i18n.languageForCode

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    document.title = AppStrings(languageForCode(systemLanguageCode())).title
    ComposeViewport(document.body!!) {
        App()
    }
}
