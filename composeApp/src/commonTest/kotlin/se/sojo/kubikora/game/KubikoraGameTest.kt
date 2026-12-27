package se.sojo.kubikora.game

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class KubikoraGameTest {

    @Test
    fun boardIsNineByEighteen() {
        assertEquals(9, BOARD_WIDTH)
        assertEquals(18, BOARD_HEIGHT)
    }

    @Test
    fun pieceRosterHasFiveOriginalShapesAndNoFourCellPieces() {
        assertEquals(
            setOf(PieceType.Dash, PieceType.Wedge, PieceType.Cross, PieceType.Cup, PieceType.Hook),
            PieceType.entries.toSet(),
        )
        PieceType.entries.forEach { type ->
            assertTrue(
                PieceShapes.cellCount(type) in setOf(3, 5),
                "$type should have 3 or 5 gems",
            )
            assertTrue(PieceShapes.cellCount(type) != 4, "$type must not use four cells")
        }
    }

    @Test
    fun tenLevelsAreOrderedFromSlowToFast() {
        assertEquals(10, Levels.size)
        Levels.forEachIndexed { index, level ->
            assertEquals(index + 1, level.number)
            if (index > 0) {
                val previous = Levels[index - 1]
                assertTrue(
                    level.dropIntervalMillis < previous.dropIntervalMillis,
                    "level ${level.number} should be faster than level ${previous.number}",
                )
                assertTrue(level.targetLines >= previous.targetLines)
                assertTrue(level.garbageRows >= previous.garbageRows)
            }
        }
    }

    @Test
    fun everyRotationOfEveryPieceKeepsItsCellCount() {
        PieceType.entries.forEach { type ->
            val count = PieceShapes.cellCount(type)
            repeat(4) { rotation ->
                val cells = PieceShapes.cells(type, rotation)
                assertEquals(count, cells.size, "$type rotation $rotation")
                assertTrue(cells.all { it.x in 0..3 && it.y in 0..3 })
            }
        }
    }

    @Test
    fun piecesSpawnInsideTheVisibleBoard() {
        Levels.forEach { level ->
            val game = KubikoraGame(level, seed = 99)
            val piece = assertNotNull(game.current)
            piece.cells().forEach { cell ->
                assertTrue(cell.x in 0 until BOARD_WIDTH)
                assertTrue(cell.y in 0 until BOARD_HEIGHT)
            }
            assertEquals(GameStatus.Ready, game.status)
        }
    }

    @Test
    fun higherLevelsStartWithTheConfiguredGarbageRows() {
        val game = KubikoraGame(levelByNumber(10), seed = 123)
        for (row in BOARD_HEIGHT - 4 until BOARD_HEIGHT) {
            val filled = (0 until BOARD_WIDTH).count { game.cellAt(it, row) != 0 }
            assertEquals(BOARD_WIDTH - 2, filled, "row $row should have two holes")
        }
    }

    @Test
    fun hardDropLandsThePieceAndSpawnsTheNextOne() {
        val game = KubikoraGame(Levels.first(), seed = 7)
        game.start()
        val first = assertNotNull(game.current)
        game.hardDrop()

        assertTrue(game.score > 0)
        assertNotNull(game.current)
        assertTrue(game.current?.type != first.type)
    }

    @Test
    fun clearingOneLineAwardsPointsAndSpawnsTheNextPiece() {
        val game = KubikoraGame(Levels.first(), seed = 1)
        val board = IntArray(BOARD_WIDTH * BOARD_HEIGHT)
        for (x in 0 until BOARD_WIDTH - 3) {
            board[(BOARD_HEIGHT - 1) * BOARD_WIDTH + x] = 1
        }
        game.debugLoadBoard(board)
        game.debugPlacePiece(
            ActivePiece(PieceType.Dash, rotation = 0, x = BOARD_WIDTH - 3, y = BOARD_HEIGHT - 2),
        )

        game.hardDrop()
        assertEquals(setOf(BOARD_HEIGHT - 1), game.clearingRows)

        game.update(100f)
        game.update(100f)
        assertEquals(1, game.lines)
        assertEquals(emptySet(), game.clearingRows)
        assertTrue(game.score >= 100)
        assertEquals(1, game.lastClear?.rows)
        assertNotNull(game.current)
        assertEquals(GameStatus.Playing, game.status)
    }

    @Test
    fun reachingTheTargetCompletesTheLevel() {
        val level = Levels.first().copy(targetLines = 1)
        val game = KubikoraGame(level, seed = 1)
        val board = IntArray(BOARD_WIDTH * BOARD_HEIGHT)
        for (x in 0 until BOARD_WIDTH - 3) {
            board[(BOARD_HEIGHT - 1) * BOARD_WIDTH + x] = 1
        }
        game.debugLoadBoard(board)
        game.debugPlacePiece(
            ActivePiece(PieceType.Dash, rotation = 0, x = BOARD_WIDTH - 3, y = BOARD_HEIGHT - 2),
        )

        game.hardDrop()
        game.update(100f)
        game.update(100f)

        assertEquals(1, game.lines)
        assertEquals(GameStatus.LevelComplete, game.status)
    }

    @Test
    fun holdCanOnlyBeUsedOncePerPiece() {
        val game = KubikoraGame(Levels.first(), seed = 5)
        game.start()
        assertTrue(game.canHold)

        game.hold()
        assertTrue(!game.canHold)
        assertEquals(3, game.nextTypes.size)

        game.hold()
        assertTrue(!game.canHold)
    }
}
