package se.sojo.kubikora.game

/**
 * The five original Kubikora constellations.
 *
 * No piece uses four cells: two are 3-gem shapes (a bar and a corner)
 * and three are 5-gem constellations. The mix keeps the falling-piece
 * puzzle familiar while giving Kubikora its own silhouette.
 */
enum class PieceType(val blockColor: Long) {
    Dash(0xFFF43F5E), // 3-gem bar
    Wedge(0xFF8B5CF6), // 3-gem corner
    Cross(0xFFFBBF24), // 5-gem plus
    Cup(0xFF2DD4BF), // 5-gem U/arch
    Hook(0xFF38BDF8); // 5-gem hook

    companion object {
        fun fromBoardValue(value: Int): PieceType? =
            entries.getOrNull(value - 1)
    }
}

data class Cell(val x: Int, val y: Int)

/**
 * Rotation states: rotation 0 is the spawn orientation and each step rotates
 * clockwise inside a per-shape square bounding box.
 */
object PieceShapes {
    private const val GARBAGE = 6

    const val garbageBoardValue: Int = GARBAGE

    private data class ShapeDef(
        val cells: List<Cell>,
        val boxSize: Int,
    )

    private val defs: Map<PieceType, ShapeDef> = mapOf(
        PieceType.Dash to ShapeDef(
            cells = listOf(Cell(0, 1), Cell(1, 1), Cell(2, 1)),
            boxSize = 3,
        ),
        PieceType.Wedge to ShapeDef(
            cells = listOf(Cell(0, 0), Cell(1, 0), Cell(0, 1)),
            boxSize = 2,
        ),
        PieceType.Cross to ShapeDef(
            cells = listOf(Cell(1, 0), Cell(0, 1), Cell(1, 1), Cell(2, 1), Cell(1, 2)),
            boxSize = 3,
        ),
        PieceType.Cup to ShapeDef(
            cells = listOf(Cell(0, 0), Cell(2, 0), Cell(0, 1), Cell(1, 1), Cell(2, 1)),
            boxSize = 3,
        ),
        PieceType.Hook to ShapeDef(
            cells = listOf(Cell(0, 0), Cell(1, 0), Cell(0, 1), Cell(1, 1), Cell(0, 2)),
            boxSize = 3,
        ),
    )

    private val rotations: Map<PieceType, List<List<Cell>>> = PieceType.entries.associateWith { type ->
        val def = defs.getValue(type)
        val size = def.boxSize
        var current = def.cells
        buildList {
            add(current)
            repeat(3) {
                current = current.map { Cell(size - 1 - it.y, it.x) }
                add(current)
            }
        }
    }

    fun cells(type: PieceType, rotation: Int): List<Cell> =
        rotations.getValue(type)[rotation.mod(4)]

    fun cellCount(type: PieceType): Int = defs.getValue(type).cells.size

    /** Spawn columns centred for the given playfield width. */
    fun spawnX(type: PieceType, boardWidth: Int = BOARD_WIDTH): Int {
        val cells = defs.getValue(type).cells
        val minX = cells.minOf { it.x }
        val maxX = cells.maxOf { it.x }
        val width = maxX - minX + 1
        return (boardWidth - width) / 2 - minX
    }

    fun previewCells(type: PieceType): List<Cell> = cells(type, 0)
}
