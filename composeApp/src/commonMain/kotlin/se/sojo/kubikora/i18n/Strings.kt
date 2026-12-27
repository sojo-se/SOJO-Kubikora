package se.sojo.kubikora.i18n

import androidx.compose.runtime.staticCompositionLocalOf
import se.sojo.kubikora.game.Arena
import se.sojo.kubikora.game.ArenaId
import se.sojo.kubikora.game.ClearEvent
import se.sojo.kubikora.game.GameStatus
import se.sojo.kubikora.game.Level

enum class AppLanguage {
    English,
    Swedish,
}

/** Picks Swedish for any `sv` locale (sv, sv-SE, sv-FI) and English otherwise. */
fun languageForCode(code: String?): AppLanguage {
    val primary = code
        ?.trim()
        ?.lowercase()
        ?.replace('_', '-')
        ?.substringBefore('-')
        .orEmpty()
    return if (primary == "sv") AppLanguage.Swedish else AppLanguage.English
}

val LocalStrings = staticCompositionLocalOf { AppStrings(AppLanguage.English) }

/** All user-visible copy, selected from the system language. */
class AppStrings(val language: AppLanguage) {
    private val swedish = language == AppLanguage.Swedish

    private fun t(english: String, swedishText: String): String =
        if (swedish) swedishText else english

    // ---------------------------------------------------------------------
    // Branding
    // ---------------------------------------------------------------------
    val appName: String = "Kubikora"
    val byline: String = t("– by SOJO", "– av SOJO")
    val title: String = "$appName $byline"

    // ---------------------------------------------------------------------
    // Menu
    // ---------------------------------------------------------------------
    val menuBadge: String = t("BUILT WITH KOTLIN MULTIPLATFORM", "BYGGD MED KOTLIN MULTIPLATFORM")
    val menuTagline: String = t("TEN LEVELS  •  FIVE SHAPES", "TIO NIVÅER  •  FEM FORMER")
    val menuDescription: String = t(
        "Stack the falling glass gems in five original 3–5 gem constellations, clear full rows and survive all ten hand-tuned difficulty levels, from a gentle first drop to Grandmaster speed.",
        "Stapla de fallande glaspärlorna i fem egna konstellationer med 3–5 pärlor, rensa fulla rader och överlev alla tio handjusterade nivåer, från ett mjukt första släpp till stormästartempo.",
    )
    val play: String = t("PLAY", "SPELA")
    val playSubtitle: String = t("START AT LEVEL 1", "BÖRJA PÅ NIVÅ 1")
    val selectLevel: String = t("SELECT LEVEL", "VÄLJ NIVÅ")
    val selectLevelSubtitle: String = t("TEN DIFFICULTIES UNLOCKED", "TIO SVÅRIGHETSGRADER ÖPPNA")
    val howToPlay: String = t("HOW TO PLAY", "SÅ SPELAR DU")
    val howToPlaySubtitle: String = t("CONTROLS, SCORING & TIPS", "KONTROLLER, POÄNG & TIPS")
    val stackTitle: String = t("THE STACK", "STAPELN")
    val liveDemo: String = t("LIVE DEMO", "LEVANDE DEMO")
    val statLevels: String = t("LEVELS", "NIVÅER")
    val statMaxSpeed: String = t("MAX SPEED", "MAXFART")
    val statGoal: String = t("GOAL", "MÅL")
    val statGoalValue: String = t("32 LINES", "32 RADER")
    val statMaxSpeedValue: String = "130 ms"

    // ---------------------------------------------------------------------
    // Arena / board shape selection
    // ---------------------------------------------------------------------
    val arenaLabel: String = t("ARENA", "BANA")
    val arenaIntro: String = t(
        "Pick any arena before choosing a level. Every level works on every board shape, and best scores are tracked per arena.",
        "Välj valfri bana innan du väljer nivå. Varje nivå fungerar på alla brädformer och bästa poäng sparas per bana.",
    )
    val arenaNote: String = t(
        "You can also choose between five arenas: classic 9×18, compact 8×16, wide 12×22, a hexagon and a circle. Shaped arenas only count their active cells when a row is cleared.",
        "Du kan också välja mellan fem banor: klassisk 9×18, kompakt 8×16, bred 12×22, en hexagon och en cirkel. Formade banor räknar bara sina aktiva rutor när en rad rensas.",
    )
    val arenaClassicName: String = t("Classic 9×18", "Klassisk 9×18")
    val arenaCompactName: String = t("Compact 8×16", "Kompakt 8×16")
    val arenaWideName: String = t("Wide 12×22", "Bred 12×22")
    val arenaHexagonName: String = t("Hexagon", "Hexagon")
    val arenaCircleName: String = t("Circle", "Cirkel")

    fun arenaName(arena: Arena): String = when (arena.id) {
        ArenaId.Classic -> arenaClassicName
        ArenaId.Compact -> arenaCompactName
        ArenaId.Wide -> arenaWideName
        ArenaId.Hexagon -> arenaHexagonName
        ArenaId.Circle -> arenaCircleName
    }

    fun playSubtitleForArena(arena: Arena): String {
        val name = arenaName(arena).uppercase()
        return t("LEVEL 1  •  $name", "NIVÅ 1  •  $name")
    }

    fun clearedPill(cleared: Int, total: Int = 10): String =
        t("$cleared / $total CLEARED", "$cleared / $total KLARADE")

    fun bestPill(scoreText: String): String = t("BEST $scoreText", "BÄST $scoreText")

    // ---------------------------------------------------------------------
    // Level select
    // ---------------------------------------------------------------------
    val backToMenu: String = t("< MENU", "< MENY")
    val selectLevelTitle: String = t("SELECT LEVEL", "VÄLJ NIVÅ")
    val levelSelectDescription: String = t(
        "All ten levels are unlocked. The higher the level, the faster the drop, the shorter the lock delay and the more junk on the board.",
        "Alla tio nivåer är öppna. Ju högre nivå, desto snabbare fall, kortare låsningsfördröjning och mer skräp på brädan.",
    )
    val statSpeed: String = t("SPEED", "FART")
    val statJunk: String = t("JUNK", "SKRÄP")
    val statTarget: String = t("TARGET", "MÅL")
    val statLock: String = t("LOCK", "LÅS")
    val statScore: String = t("SCORE", "POÄNG")
    val statLines: String = t("LINES", "RADER")
    val statBest: String = t("BEST", "BÄST")
    val statCombo: String = t("COMBO", "KOMBO")
    val statStatus: String = t("STATUS", "STATUS")

    // ---------------------------------------------------------------------
    // How to play
    // ---------------------------------------------------------------------
    val playerHandbook: String = t("PLAYER HANDBOOK", "SPELARHANDBOK")
    val howToTitle: String = t("HOW TO PLAY", "SÅ SPELAR DU")
    val howToSubtitle: String = t(
        "Everything you need to know before the first piece drops.",
        "Allt du behöver veta innan första pjäsen faller.",
    )
    val goalSectionTitle: String = t("THE GOAL", "MÅLET")
    val goalText: String = t(
        "Clear the target number of rows shown for your chosen level without letting the stack reach the top of the board. Every level has a different gravity speed, lock delay, amount of starting junk and row target.",
        "Rensa målantalet rader för din valda nivå utan att låta stapeln nå brädans överkant. Varje nivå har olika fallfart, låsningsfördröjning, mängd startskräp och radmål.",
    )
    val controlsSectionTitle: String = t("CONTROLS", "KONTROLLER")
    val scoringSectionTitle: String = t("SCORING", "POÄNG")
    val levelsSectionTitle: String = t("THE TEN LEVELS", "TIO NIVÅER")
    val junkRowsNote: String = t(
        "Junk rows are pre-filled blocks at the bottom of the board. Higher levels start with more of them.",
        "Skräprader är förfyllda block längst ner på brädan. Högre nivåer börjar med fler av dem.",
    )
    val tipsSectionTitle: String = t("SURVIVAL TIPS", "ÖVERLEVNADSTIPS")
    val tips: List<String> = listOf(
        t(
            "Keep the middle of the stack low and leave room for a straight Dash or a flat Cup.",
            "Håll mitten av stapeln låg och lämna plats för en rak Dash eller en platt Cup.",
        ),
        t(
            "Use hold to park an awkward piece instead of forcing it into a bad spot.",
            "Använd håll för att parkera en besvärlig pjäs i stället för att tvinga in den på fel plats.",
        ),
        t(
            "Hard drop is fast, but a soft drop gives you one last chance to adjust.",
            "Hårt släpp går snabbt, men ett mjukt släpp ger dig en sista chans att justera.",
        ),
        t(
            "Clearing four rows at once is worth more than four singles, and it builds combos.",
            "Att rensa fyra rader samtidigt är värt mer än fyra enkla och bygger kombo.",
        ),
    )
    val controlMove: String = t("Move left / right", "Flytta vänster / höger")
    val controlSoftDrop: String = t("Soft drop (1 point per row)", "Mjukt släpp (1 poäng per rad)")
    val controlRotateCw: String = t("Rotate clockwise", "Rotera medurs")
    val controlRotateCcw: String = t("Rotate counter-clockwise", "Rotera moturs")
    val controlHardDrop: String = t("Hard drop (2 points per row)", "Hårt släpp (2 poäng per rad)")
    val controlHold: String = t("Hold / swap the current piece", "Håll / byt aktuell pjäs")
    val controlPause: String = t("Pause or resume", "Pausa eller fortsätt")
    val controlsNote: String = t(
        "You can also use the arrow keys for movement and rotation. On phones and tablets, use the on-screen control pad below the board. Hold the move and drop buttons to repeat.",
        "Du kan också använda piltangenterna för att flytta och rotera. På telefon och surfplatta använder du styrknapparna under brädan. Håll in flytt- och släppknapparna för att upprepa.",
    )
    val single: String = t("SINGLE", "ENKEL")
    val double: String = t("DOUBLE", "DUBBEL")
    val triple: String = t("TRIPLE", "TRIPPEL")
    val quad: String = t("QUAD", "FYRVARV")
    val scoringText: String = t(
        "Row scores are multiplied by the level number. Consecutive clears build a combo worth an extra 50 x combo x level. Soft drop earns 1 point per row; hard drop earns 2 points per row.",
        "Radpoängen multipliceras med nivånumret. Flera rensningar i följd bygger en kombo värd extra 50 x kombo x nivå. Mjukt släpp ger 1 poäng per rad, hårt släpp 2 poäng per rad.",
    )

    // ---------------------------------------------------------------------
    // Gameplay HUD and overlays
    // ---------------------------------------------------------------------
    val holdLabel: String = t("HOLD", "HÅLL")
    val holdReady: String = t("READY", "REDO")
    val holdUsed: String = t("USED", "ANVÄND")
    val scoreLabel: String = t("SCORE", "POÄNG")
    val linesLabel: String = t("LINES", "RADER")
    val nextLabel: String = t("NEXT", "NÄSTA")
    val levelBriefLabel: String = t("LEVEL BRIEF", "NIVÅINFO")
    val keyboardLabel: String = t("KEYBOARD", "TANGENTBORD")
    val keyMove: String = t("Move (arrow keys too)", "Flytta (piltangenter går också)")
    val keyRotate: String = t("Rotate", "Rotera")
    val keyHardDrop: String = t("Hard drop", "Hårt släpp")
    val keyHold: String = t("Hold", "Håll")
    val keyPause: String = t("Pause", "Pausa")

    val padRotateCcw: String = t("ROTATE CCW", "MOTURS")
    val padRotateCw: String = t("ROTATE CW", "MEDURS")
    val padSwap: String = t("SWAP", "BYT")
    val padPause: String = t("PAUSE", "PAUSA")
    val padLeft: String = t("LEFT", "VÄNSTER")
    val padSoft: String = t("SOFT", "MJUKT")
    val padRight: String = t("RIGHT", "HÖGER")
    val padDrop: String = t("DROP", "SLÄPP")

    val pausedTitle: String = t("PAUSED", "PAUSAD")
    val pause: String = t("PAUSE", "PAUSA")
    val resume: String = t("RESUME", "FORTSÄTT")
    val resumeSubtitle: String = t("PRESS P OR ESC", "TRYCK P ELLER ESC")
    val restartLevel: String = t("RESTART LEVEL", "BÖRJA OM NIVÅN")
    val gameOverTitle: String = t("GAME OVER", "SPEL ÖVER")
    val gameOverSubtitle: String = t(
        "The stack reached the top.",
        "Stapeln nådde taket.",
    )
    val tryAgain: String = t("TRY AGAIN", "FÖRSÖK IGEN")
    val levelClearTitle: String = t("LEVEL CLEAR", "NIVÅ KLAR")
    val nextLevel: String = t("NEXT LEVEL", "NÄSTA NIVÅ")
    val playAgain: String = t("PLAY AGAIN", "SPELA IGEN")
    val allLevelsBeaten: String = t(
        "You have beaten every level. Grandmaster status achieved.",
        "Du har klarat alla nivåer. Stormästarstatus uppnådd.",
    )
    val startLevel: String = t("START LEVEL", "STARTA NIVÅ")
    val startLevelSubtitle: String = t("PRESS SPACE", "TRYCK MELLANSLAG")
    val levelsButton: String = t("LEVELS", "NIVÅER")
    val menuButton: String = t("MENU", "MENY")

    val statusLive: String = t("LIVE", "AKTIV")

    fun statusText(status: GameStatus): String = when (status) {
        GameStatus.Ready -> t("READY", "REDO")
        GameStatus.Playing -> statusLive
        GameStatus.Paused -> t("PAUSED", "PAUSAD")
        GameStatus.GameOver -> t("GAME OVER", "SPEL ÖVER")
        GameStatus.LevelComplete -> t("LEVEL CLEAR", "NIVÅ KLAR")
    }

    // ---------------------------------------------------------------------
    // Levels (English copy lives in Level.kt; Swedish is translated here)
    // ---------------------------------------------------------------------
    private val svLevelNames = mapOf(
        1 to "Första släppet",
        2 to "Stadiga steg",
        3 to "Tar fart",
        4 to "Press",
        5 to "Övervarv",
        6 to "Blixt",
        7 to "Uppjagad",
        8 to "Vansinne",
        9 to "Mardröm",
        10 to "Stormästare",
    )

    private val svLevelTaglines = mapOf(
        1 to "Lär dig grunderna. Gott om tid att tänka.",
        2 to "Lite snabbare. Håll stapeln jämn.",
        3 to "Brädan börjar trycka tillbaka.",
        4 to "Planera två pjäser i förväg, inte en.",
        5 to "En vägg av skräp. Låt varje rad räknas.",
        6 to "Snabba händer krävs. Kombo ger bra poäng.",
        7 to "Två rader skräp och en elak gravitation.",
        8 to "Ingen tid att beundra ditt verk.",
        9 to "Tre rader ner innan du ens börjat.",
        10 to "Maximal fart. Maximalt skräp. Maximal ära.",
    )

    private val svLevelRanks = mapOf(
        1 to "NYBÖRJARE",
        2 to "LÄTT",
        3 to "LUGN",
        4 to "FOKUSERAD",
        5 to "VASS",
        6 to "SNABB",
        7 to "FRANTISK",
        8 to "BRUTAL",
        9 to "RÅ",
        10 to "LEGEND",
    )

    fun levelName(level: Level): String =
        if (swedish) svLevelNames[level.number] ?: level.name else level.name

    fun levelTagline(level: Level): String =
        if (swedish) svLevelTaglines[level.number] ?: level.tagline else level.tagline

    fun levelRank(level: Level): String =
        if (swedish) svLevelRanks[level.number] ?: level.rank else level.rank

    fun levelDrop(level: Level): String =
        if (level.dropIntervalMillis >= 1000) "1.00 s" else "${level.dropIntervalMillis / 1000.0} s"

    fun levelSpeed(level: Level): String =
        if (level.dropIntervalMillis >= 1000) {
            t("1.00 s / row", "1.00 s / rad")
        } else {
            t("${level.dropIntervalMillis} ms / row", "${level.dropIntervalMillis} ms / rad")
        }

    fun linesCount(count: Int): String =
        if (swedish) {
            if (count == 1) "1 rad" else "$count rader"
        } else {
            if (count == 1) "1 line" else "$count lines"
        }

    fun linesCountUpper(count: Int): String = linesCount(count).uppercase()

    fun junkRows(count: Int): String =
        if (swedish) {
            if (count == 1) "1 skräprad" else "$count skräprader"
        } else {
            if (count == 1) "1 junk row" else "$count junk rows"
        }

    fun junkRowsUpper(count: Int): String =
        if (swedish) {
            if (count == 1) "1 SKRÄPRAD" else "$count SKRÄPRADER"
        } else {
            if (count == 1) "1 ROW" else "$count ROWS"
        }

    fun junkShort(count: Int): String =
        if (swedish) "$count skräp" else "$count junk"

    fun levelLabel(level: Level): String =
        t("LEVEL ${level.number}", "NIVÅ ${level.number}")

    fun levelLabelPadded(level: Level): String =
        t("LEVEL ${level.number.toString().padStart(2, '0')}", "NIVÅ ${level.number.toString().padStart(2, '0')}")

    fun levelHeader(level: Level): String =
        "${levelLabelPadded(level)}  •  ${levelRank(level)}"

    fun levelWithNameUpper(level: Level): String =
        "${levelLabel(level)} • ${levelName(level).uppercase()}"

    fun linesProgress(lines: Int, target: Int): String = "$lines / $target"

    fun linesProgressLabel(lines: Int, target: Int): String =
        "$lines / $target ${if (swedish) "RADER" else "LINES"}"

    fun pausedSummary(level: Level, scoreText: String): String =
        t(
            "${levelName(level)} • $scoreText points",
            "${levelName(level)} • $scoreText poäng",
        )

    fun levelCompleteSummary(level: Level, lines: Int): String =
        t(
            "${levelName(level)} conquered with $lines lines cleared.",
            "${levelName(level)} klarat med $lines rensade rader.",
        )

    fun clearName(rows: Int): String = when (rows) {
        1 -> single
        2 -> double
        3 -> triple
        else -> quad
    }

    fun clearToast(event: ClearEvent): String = buildString {
        append(clearName(event.rows))
        append("  +")
        append(event.points)
        if (event.combo > 1) {
            append(t("  •  COMBO x", "  •  KOMBO x"))
            append(event.combo)
        }
    }

    fun linesPill(count: Int, levelNumber: Int): String =
        t("$count LINES • LEVEL $levelNumber", "$count RADER • NIVÅ $levelNumber")
}
