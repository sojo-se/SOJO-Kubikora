package se.sojo.kubikora.game

/**
 * Identifiers for the selectable playfield shapes.
 *
 * Arenas are chosen independently of difficulty: every level can be played
 * on every board shape.
 */
enum class ArenaId {
    Classic,
    Compact,
    Wide,
    Hexagon,
    Circle,
}

/**
 * A playfield shape described on a rectangular grid.
 *
 * Rectangular arenas accept every cell. Shaped arenas provide an active
 * horizontal range per row, which lets the same rules engine, collision
 * checks and board renderer support hexagon and circle outlines.
 */
data class Arena(
    val id: ArenaId,
    val columns: Int,
    val rows: Int,
    private val rowRanges: List<IntRange>? = null,
) {
    val isRectangular: Boolean get() = rowRanges == null

    fun isActive(x: Int, y: Int): Boolean {
        if (x !in 0 until columns || y !in 0 until rows) return false
        val ranges = rowRanges ?: return true
        return x in ranges[y]
    }

    /** Inclusive active column range for [row], or an empty range if the row is outside the board. */
    fun activeColumns(row: Int): IntRange {
        if (row !in 0 until rows) return IntRange.EMPTY
        return rowRanges?.get(row) ?: (0 until columns)
    }
}

private fun centeredRanges(columns: Int, widths: List<Int>): List<IntRange> =
    widths.map { width ->
        val start = (columns - width) / 2
        start until (start + width)
    }

private val hexagonRanges: List<IntRange> = centeredRanges(
    columns = 11,
    widths = listOf(
        3, 5, 7, 9,
        11, 11, 11, 11, 11, 11, 11, 11, 11, 11,
        9, 7, 5, 3,
    ),
)

private val circleRanges: List<IntRange> = centeredRanges(
    columns = 9,
    widths = listOf(
        3, 5, 5, 7, 7, 7, 7, 9, 9,
        9, 9, 7, 7, 7, 7, 5, 5, 3,
    ),
)

val Arenas: List<Arena> = listOf(
    Arena(ArenaId.Classic, BOARD_WIDTH, BOARD_HEIGHT),
    Arena(ArenaId.Compact, columns = 8, rows = 16),
    Arena(ArenaId.Wide, columns = 12, rows = 22),
    Arena(ArenaId.Hexagon, columns = 11, rows = 18, rowRanges = hexagonRanges),
    Arena(ArenaId.Circle, columns = 9, rows = 18, rowRanges = circleRanges),
)

fun arenaById(id: ArenaId): Arena = Arenas.first { it.id == id }
