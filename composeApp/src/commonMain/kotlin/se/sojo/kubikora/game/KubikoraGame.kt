package se.sojo.kubikora.game

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlin.random.Random

/** Default rectangular playfield; selectable arenas live in [Arenas]. */
const val BOARD_WIDTH = 9
const val BOARD_HEIGHT = 18

private const val CLEAR_DELAY_MILLIS = 150f
private const val NEXT_QUEUE_SIZE = 3

enum class GameStatus {
    Ready,
    Playing,
    Paused,
    GameOver,
    LevelComplete,
}

data class ActivePiece(
    val type: PieceType,
    val rotation: Int,
    val x: Int,
    val y: Int,
) {
    fun cells(): List<Cell> = PieceShapes.cells(type, rotation)
        .map { Cell(x + it.x, y + it.y) }
}

/** Structured result of the latest row clear so the UI can localise its toast. */
data class ClearEvent(
    val rows: Int,
    val points: Int,
    val combo: Int,
)

/**
 * The complete Kubikora rules engine, shared by every platform.
 *
 * The class exposes Compose snapshot state so a composable reading a value is
 * automatically invalidated when the game changes. All timing is driven by
 * [update], which the UI calls once per frame.
 *
 * The playfield can be any shape in [Arenas]: classic rectangle, compact or
 * wide rectangles, hexagon or circle. Inactive cells are never occupied and
 * are ignored when checking whether a row is full.
 */
class KubikoraGame(
    val level: Level,
    val arena: Arena = Arenas.first(),
    seed: Int = Random.nextInt(),
) {
    private val columns = arena.columns
    private val rowCount = arena.rows
    private val random = Random(seed)
    private val bag = PieceBag(random)

    var board by mutableStateOf(IntArray(columns * rowCount))
        private set

    var current by mutableStateOf<ActivePiece?>(null)
        private set

    var nextTypes by mutableStateOf(emptyList<PieceType>())
        private set

    var holdType by mutableStateOf<PieceType?>(null)
        private set

    var canHold by mutableStateOf(true)
        private set

    var score by mutableStateOf(0)
        private set

    var lines by mutableStateOf(0)
        private set

    var combo by mutableStateOf(0)
        private set

    var status by mutableStateOf(GameStatus.Ready)
        private set

    var clearingRows by mutableStateOf(emptySet<Int>())
        private set

    var lastClear by mutableStateOf<ClearEvent?>(null)
        private set

    var clearSerial by mutableStateOf(0)
        private set

    private var gravityAccumulator = 0f
    private var lockAccumulator = 0f
    private var clearAccumulator = 0f

    init {
        reset()
    }

    fun reset() {
        board = IntArray(columns * rowCount)
        fillGarbage()
        nextTypes = List(NEXT_QUEUE_SIZE) { bag.next() }
        current = null
        holdType = null
        canHold = true
        score = 0
        lines = 0
        combo = 0
        clearingRows = emptySet()
        lastClear = null
        clearSerial = 0
        gravityAccumulator = 0f
        lockAccumulator = 0f
        clearAccumulator = 0f
        spawnNext()
        status = GameStatus.Ready
    }

    fun start() {
        when (status) {
            GameStatus.Ready -> {
                gravityAccumulator = 0f
                lockAccumulator = 0f
                status = GameStatus.Playing
            }

            GameStatus.Paused -> resume()
            else -> Unit
        }
    }

    fun restart() {
        reset()
        start()
    }

    fun togglePause() {
        when (status) {
            GameStatus.Playing -> status = GameStatus.Paused
            GameStatus.Paused -> resume()
            else -> Unit
        }
    }

    fun pause() {
        if (status == GameStatus.Playing) status = GameStatus.Paused
    }

    fun resume() {
        if (status == GameStatus.Paused) {
            gravityAccumulator = 0f
            lockAccumulator = 0f
            status = GameStatus.Playing
        }
    }

    fun moveLeft() = moveHorizontal(-1)

    fun moveRight() = moveHorizontal(1)

    private fun moveHorizontal(dx: Int) {
        if (!isPlayable()) return
        val piece = current ?: return
        val candidate = piece.copy(x = piece.x + dx)
        if (isValid(candidate)) {
            current = candidate
            lockAccumulator = 0f
        }
    }

    fun softDrop() {
        if (!isPlayable()) return
        val piece = current ?: return
        val candidate = piece.copy(y = piece.y + 1)
        if (isValid(candidate)) {
            current = candidate
            score += 1
            gravityAccumulator = 0f
            lockAccumulator = 0f
        }
    }

    fun hardDrop() {
        if (!isPlayable()) return
        var piece = current ?: return
        var distance = 0
        while (isValid(piece.copy(y = piece.y + 1))) {
            piece = piece.copy(y = piece.y + 1)
            distance += 1
        }
        current = piece
        score += distance * 2
        lockPiece()
    }

    fun rotateClockwise() = rotate(1)

    fun rotateCounterClockwise() = rotate(-1)

    private fun rotate(direction: Int) {
        if (!isPlayable()) return
        val piece = current ?: return
        val newRotation = (piece.rotation + direction).mod(4)
        // A small, custom kick set unique to Kubikora.
        val kicks = if (piece.type == PieceType.Dash) {
            listOf(
                0 to 0, -1 to 0, 1 to 0, -2 to 0, 2 to 0,
            )
        } else {
            listOf(
                0 to 0, -1 to 0, 1 to 0, 0 to -1,
            )
        }
        for ((dx, dy) in kicks) {
            val candidate = piece.copy(
                rotation = newRotation,
                x = piece.x + dx,
                y = piece.y + dy,
            )
            if (isValid(candidate)) {
                current = candidate
                lockAccumulator = 0f
                return
            }
        }
    }

    fun hold() {
        if (!isPlayable() || !canHold) return
        val piece = current ?: return

        val heldType = holdType
        val incoming = heldType ?: nextTypes.first()
        val candidate = ActivePiece(
            type = incoming,
            rotation = 0,
            x = PieceShapes.spawnX(incoming, columns),
            y = 0,
        )
        if (!isValid(candidate)) return

        if (heldType == null) {
            nextTypes = nextTypes.drop(1) + bag.next()
        }
        holdType = piece.type
        current = candidate
        canHold = false
        gravityAccumulator = 0f
        lockAccumulator = 0f
    }

    /** Advances the game clock. Called once per rendered frame by the UI. */
    fun update(deltaMillis: Float) {
        if (status != GameStatus.Playing) return
        val delta = deltaMillis.coerceIn(0f, 100f)

        if (clearingRows.isNotEmpty()) {
            clearAccumulator += delta
            if (clearAccumulator >= CLEAR_DELAY_MILLIS) {
                finishLineClear()
            }
            return
        }

        val piece = current ?: return
        val canFall = isValid(piece.copy(y = piece.y + 1))

        if (canFall) {
            lockAccumulator = 0f
            gravityAccumulator += delta
            while (gravityAccumulator >= level.dropIntervalMillis) {
                gravityAccumulator -= level.dropIntervalMillis
                val falling = current ?: break
                val next = falling.copy(y = falling.y + 1)
                if (isValid(next)) {
                    current = next
                } else {
                    gravityAccumulator = 0f
                    break
                }
            }
        } else {
            gravityAccumulator = 0f
            lockAccumulator += delta
            if (lockAccumulator >= level.lockDelayMillis) {
                lockPiece()
            }
        }
    }

    fun cellAt(x: Int, y: Int): Int {
        if (!arena.isActive(x, y)) return 0
        return board[y * columns + x]
    }

    fun isClearing(row: Int): Boolean = row in clearingRows

    private fun isPlayable(): Boolean =
        status == GameStatus.Playing && clearingRows.isEmpty() && current != null

    private fun spawnNext() {
        val type = nextTypes.first()
        nextTypes = nextTypes.drop(1) + bag.next()
        val piece = ActivePiece(
            type = type,
            rotation = 0,
            x = PieceShapes.spawnX(type, columns),
            y = 0,
        )
        current = piece
        canHold = true
        gravityAccumulator = 0f
        lockAccumulator = 0f
        if (!isValid(piece)) {
            status = GameStatus.GameOver
        }
    }

    private fun lockPiece() {
        val piece = current ?: return
        val locked = board.copyOf()
        var toppedOut = false

        for (cell in piece.cells()) {
            if (cell.y < 0) {
                toppedOut = true
                continue
            }
            if (cell.y < rowCount && cell.x in 0 until columns && arena.isActive(cell.x, cell.y)) {
                locked[cell.y * columns + cell.x] = piece.type.ordinal + 1
            }
        }

        board = locked
        current = null

        if (toppedOut) {
            status = GameStatus.GameOver
            return
        }

        val fullRows = (0 until rowCount).filter { y ->
            val active = arena.activeColumns(y)
            !active.isEmpty() && active.all { x -> locked[y * columns + x] != 0 }
        }

        if (fullRows.isEmpty()) {
            combo = 0
            spawnNext()
        } else {
            clearingRows = fullRows.toSet()
            clearAccumulator = 0f
        }
    }

    private fun finishLineClear() {
        val clearedRows = clearingRows
        val compacted = IntArray(columns * rowCount)

        // Shift each column's active cells down, preserving gaps and keeping
        // the result inside the arena's active cells on shaped boards.
        for (x in 0 until columns) {
            val activeRows = (0 until rowCount).filter { y -> arena.isActive(x, y) }
            if (activeRows.isEmpty()) continue
            val remaining = activeRows
                .filter { y -> y !in clearedRows }
                .map { y -> board[y * columns + x] }
            val removed = activeRows.size - remaining.size
            val shifted = List(removed) { 0 } + remaining
            activeRows.forEachIndexed { index, y ->
                compacted[y * columns + x] = shifted[index]
            }
        }

        board = compacted
        val cleared = clearedRows.size
        combo += 1

        val base = when (cleared) {
            1 -> 100
            2 -> 300
            3 -> 600
            else -> 1000
        }
        val comboBonus = if (combo > 1) 50 * (combo - 1) * level.number else 0
        val gained = base * level.number + comboBonus
        score += gained
        lines += cleared
        lastClear = ClearEvent(rows = cleared, points = gained, combo = combo)
        clearSerial += 1
        clearingRows = emptySet()
        clearAccumulator = 0f

        if (lines >= level.targetLines) {
            status = GameStatus.LevelComplete
        } else {
            spawnNext()
        }
    }

    private fun isValid(piece: ActivePiece): Boolean {
        for (cell in piece.cells()) {
            if (cell.x !in 0 until columns) return false
            if (cell.y >= rowCount) return false
            if (cell.y >= 0) {
                if (!arena.isActive(cell.x, cell.y)) return false
                if (board[cell.y * columns + cell.x] != 0) return false
            }
        }
        return true
    }

    private fun fillGarbage() {
        val rows = level.garbageRows.coerceAtMost(rowCount - 4)
        repeat(rows) { index ->
            val y = rowCount - 1 - index
            val active = arena.activeColumns(y).toList()
            if (active.isNotEmpty()) {
                val holes = buildSet {
                    val wanted = minOf(2, active.size)
                    while (size < wanted) add(active[random.nextInt(active.size)])
                }
                for (x in active) {
                    if (x !in holes) {
                        board[y * columns + x] = PieceShapes.garbageBoardValue
                    }
                }
            }
        }
    }

    // Test hooks. They are internal so only the shared test source set can use them.
    internal fun debugLoadBoard(cells: IntArray) {
        require(cells.size == columns * rowCount)
        board = cells.copyOf()
    }

    internal fun debugPlacePiece(piece: ActivePiece) {
        current = piece
        status = GameStatus.Playing
        gravityAccumulator = 0f
        lockAccumulator = 0f
        canHold = true
    }
}

private class PieceBag(private val random: Random) {
    private val bag = ArrayDeque<PieceType>()

    fun next(): PieceType {
        if (bag.isEmpty()) {
            PieceType.entries.shuffled(random).forEach { bag.addLast(it) }
        }
        return bag.removeFirst()
    }
}
