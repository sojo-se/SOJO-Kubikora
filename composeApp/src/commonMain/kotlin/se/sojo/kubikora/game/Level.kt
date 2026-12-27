package se.sojo.kubikora.game

/**
 * One of the ten playable difficulty levels.
 *
 * Higher levels speed up gravity, shorten the lock delay, add garbage rows at
 * the start and ask the player to clear more lines before the level is won.
 */
data class Level(
    val number: Int,
    val name: String,
    val tagline: String,
    val rank: String,
    val dropIntervalMillis: Long,
    val lockDelayMillis: Long,
    val garbageRows: Int,
    val targetLines: Int,
    val accent: Long,
    val secondary: Long,
) {
    val dropLabel: String
        get() = if (dropIntervalMillis >= 1000) "1.00 s" else "${dropIntervalMillis / 1000.0} s"

    val speedLabel: String
        get() = if (dropIntervalMillis >= 1000) "1.00 s / row" else "${dropIntervalMillis} ms / row"
}

val Levels: List<Level> = listOf(
    Level(
        number = 1,
        name = "First Drop",
        tagline = "Learn the ropes. Plenty of time to think.",
        rank = "ROOKIE",
        dropIntervalMillis = 1000L,
        lockDelayMillis = 650L,
        garbageRows = 0,
        targetLines = 4,
        accent = 0xFF22D3EE,
        secondary = 0xFF0EA5E9,
    ),
    Level(
        number = 2,
        name = "Steady Steps",
        tagline = "A little quicker. Keep your stack flat.",
        rank = "EASY",
        dropIntervalMillis = 850L,
        lockDelayMillis = 620L,
        garbageRows = 0,
        targetLines = 7,
        accent = 0xFF4ADE80,
        secondary = 0xFF16A34A,
    ),
    Level(
        number = 3,
        name = "Picking Up",
        tagline = "The board starts to push back.",
        rank = "CASUAL",
        dropIntervalMillis = 720L,
        lockDelayMillis = 600L,
        garbageRows = 0,
        targetLines = 9,
        accent = 0xFF2DD4BF,
        secondary = 0xFF0D9488,
    ),
    Level(
        number = 4,
        name = "Pressure",
        tagline = "Plan two pieces ahead, not one.",
        rank = "FOCUSED",
        dropIntervalMillis = 600L,
        lockDelayMillis = 560L,
        garbageRows = 0,
        targetLines = 12,
        accent = 0xFFFBBF24,
        secondary = 0xFFF59E0B,
    ),
    Level(
        number = 5,
        name = "Overdrive",
        tagline = "A wall of junk. Make every line count.",
        rank = "SHARP",
        dropIntervalMillis = 500L,
        lockDelayMillis = 520L,
        garbageRows = 1,
        targetLines = 14,
        accent = 0xFFFB923C,
        secondary = 0xFFEA580C,
    ),
    Level(
        number = 6,
        name = "Blitz",
        tagline = "Fast hands required. Combos pay well.",
        rank = "FAST",
        dropIntervalMillis = 400L,
        lockDelayMillis = 480L,
        garbageRows = 1,
        targetLines = 17,
        accent = 0xFFFB7185,
        secondary = 0xFFE11D48,
    ),
    Level(
        number = 7,
        name = "Frenzy",
        tagline = "Two rows of junk and a mean gravity well.",
        rank = "FRANTIC",
        dropIntervalMillis = 320L,
        lockDelayMillis = 440L,
        garbageRows = 2,
        targetLines = 19,
        accent = 0xFFE879F9,
        secondary = 0xFFC026D3,
    ),
    Level(
        number = 8,
        name = "Insanity",
        tagline = "No time to admire your work.",
        rank = "BRUTAL",
        dropIntervalMillis = 250L,
        lockDelayMillis = 400L,
        garbageRows = 2,
        targetLines = 22,
        accent = 0xFFA78BFA,
        secondary = 0xFF7C3AED,
    ),
    Level(
        number = 9,
        name = "Nightmare",
        tagline = "Three rows down before you even start.",
        rank = "SAVAGE",
        dropIntervalMillis = 190L,
        lockDelayMillis = 360L,
        garbageRows = 3,
        targetLines = 27,
        accent = 0xFFF87171,
        secondary = 0xFFDC2626,
    ),
    Level(
        number = 10,
        name = "Grandmaster",
        tagline = "Maximum speed. Maximum junk. Maximum glory.",
        rank = "LEGEND",
        dropIntervalMillis = 130L,
        lockDelayMillis = 320L,
        garbageRows = 4,
        targetLines = 32,
        accent = 0xFFFDE047,
        secondary = 0xFFEAB308,
    ),
)

fun levelByNumber(number: Int): Level = Levels.first { it.number == number }
