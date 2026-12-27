package se.sojo.kubikora

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import se.sojo.kubikora.game.Arena
import se.sojo.kubikora.game.Arenas
import se.sojo.kubikora.game.Level
import se.sojo.kubikora.game.levelByNumber
import se.sojo.kubikora.i18n.AppStrings
import se.sojo.kubikora.i18n.LocalStrings
import se.sojo.kubikora.i18n.languageForCode
import se.sojo.kubikora.ui.ArcadeBackground
import se.sojo.kubikora.ui.GameScreen
import se.sojo.kubikora.ui.HowToPlayScreen
import se.sojo.kubikora.ui.Ink
import se.sojo.kubikora.ui.KubikoraTheme
import se.sojo.kubikora.ui.LevelSelectScreen
import se.sojo.kubikora.ui.MenuScreen

private sealed interface Screen {
    data object Menu : Screen
    data object Levels : Screen
    data object HowTo : Screen
    data class Play(val level: Level, val arena: Arena) : Screen
}

@Composable
fun App() {
    var screen by remember { mutableStateOf<Screen>(Screen.Menu) }
    var selectedArena by remember { mutableStateOf(Arenas.first()) }
    val bestScores = remember { mutableStateMapOf<String, Int>() }
    val strings = remember { AppStrings(languageForCode(systemLanguageCode())) }

    fun scoreKey(arena: Arena, levelNumber: Int): String = "${arena.id.name}:$levelNumber"

    fun scoresFor(arena: Arena): Map<Int, Int> = buildMap {
        val prefix = "${arena.id.name}:"
        bestScores.forEach { (key, score) ->
            if (key.startsWith(prefix)) {
                put(key.removePrefix(prefix).toInt(), score)
            }
        }
    }

    fun goBack() {
        screen = when (screen) {
            Screen.Menu -> Screen.Menu
            Screen.Levels, Screen.HowTo -> Screen.Menu
            is Screen.Play -> Screen.Levels
        }
    }

    CompositionLocalProvider(LocalStrings provides strings) {
        KubikoraTheme {
            Box(Modifier.fillMaxSize().background(Ink)) {
                ArcadeBackground()
                Box(
                    Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing),
                ) {
                    when (val active = screen) {
                        Screen.Menu -> MenuScreen(
                            arena = selectedArena,
                            bestScores = scoresFor(selectedArena),
                            onPlay = { screen = Screen.Play(levelByNumber(1), selectedArena) },
                            onLevels = { screen = Screen.Levels },
                            onHowTo = { screen = Screen.HowTo },
                        )

                        Screen.Levels -> LevelSelectScreen(
                            arena = selectedArena,
                            bestScores = scoresFor(selectedArena),
                            onArenaSelected = { selectedArena = it },
                            onBack = { screen = Screen.Menu },
                            onLevelSelected = { screen = Screen.Play(it, selectedArena) },
                        )

                        Screen.HowTo -> HowToPlayScreen(
                            onBack = { screen = Screen.Menu },
                        )

                        is Screen.Play -> GameScreen(
                            level = active.level,
                            arena = active.arena,
                            bestScore = bestScores[scoreKey(active.arena, active.level.number)],
                            onExit = { screen = Screen.Menu },
                            onLevelSelect = { screen = Screen.Levels },
                            onNextLevel = { screen = Screen.Play(it, active.arena) },
                            onComplete = { levelNumber, score ->
                                val key = scoreKey(active.arena, levelNumber)
                                val previous = bestScores[key] ?: 0
                                if (score > previous) bestScores[key] = score
                            },
                        )
                    }
                }
            }

            PlatformBackHandler(enabled = screen != Screen.Menu, onBack = ::goBack)
        }
    }
}
