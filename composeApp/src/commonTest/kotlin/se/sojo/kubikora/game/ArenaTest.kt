package se.sojo.kubikora.game

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class ArenaTest {

    @Test
    fun arenaLineupContainsFiveDifferentBoards() {
        assertEquals(
            listOf(ArenaId.Classic, ArenaId.Compact, ArenaId.Wide, ArenaId.Hexagon, ArenaId.Circle),
            Arenas.map { it.id },
        )
        assertTrue(Arenas.all { it.columns != 10 || it.rows != 20 })
        assertEquals(9, arenaById(ArenaId.Classic).columns)
        assertEquals(18, arenaById(ArenaId.Classic).rows)
        assertEquals(8, arenaById(ArenaId.Compact).columns)
        assertEquals(16, arenaById(ArenaId.Compact).rows)
        assertEquals(12, arenaById(ArenaId.Wide).columns)
        assertEquals(22, arenaById(ArenaId.Wide).rows)
    }

    @Test
    fun shapedArenasAreNotRectangular() {
        val hex = arenaById(ArenaId.Hexagon)
        val circle = arenaById(ArenaId.Circle)
        assertFalse(hex.isRectangular)
        assertFalse(circle.isRectangular)
        assertFalse(hex.isActive(0, 0))
        assertFalse(circle.isActive(0, 0))
        assertTrue(hex.isActive(5, 9))
        assertTrue(circle.isActive(4, 9))
        assertTrue(hex.isActive(0, 8))
        assertFalse(hex.isActive(0, 0))
    }

    @Test
    fun everyArenaHasACenteredTopRowWideEnoughToSpawn() {
        Arenas.forEach { arena ->
            val top = arena.activeColumns(0)
            assertTrue(top.count() >= 3, "${arena.id} top row is too narrow")
            val leftGap = top.first
            val rightGap = arena.columns - 1 - top.last
            assertTrue(abs(leftGap - rightGap) <= 1, "${arena.id} top row is not centred")
        }
    }

    @Test
    fun everyArenaSpawnsPiecesAndCanDropThem() {
        Arenas.forEach { arena ->
            val game = KubikoraGame(Levels.first(), arena, seed = 42)
            val piece = assertNotNull(game.current)
            piece.cells().forEach { cell ->
                assertTrue(
                    arena.isActive(cell.x, cell.y),
                    "${arena.id} spawn cell $cell is not active",
                )
            }
            game.start()
            game.hardDrop()
            assertEquals(GameStatus.Playing, game.status, "${arena.id} should stay playable")
            if (game.clearingRows.isNotEmpty()) {
                game.update(100f)
                game.update(100f)
            }
            assertNotNull(game.current)
        }
    }

    @Test
    fun maskedArenaClearsOnlyActiveCellsInARow() {
        val circle = arenaById(ArenaId.Circle)
        val game = KubikoraGame(Levels.first(), circle, seed = 1)
        val board = IntArray(circle.columns * circle.rows)
        val bottomRow = circle.rows - 1
        val activeCols = circle.activeColumns(bottomRow).toList()
        for (x in activeCols.dropLast(1)) {
            board[bottomRow * circle.columns + x] = 1
        }
        game.debugLoadBoard(board)
        game.debugPlacePiece(
            ActivePiece(
                type = PieceType.Dash,
                rotation = 0,
                x = activeCols.first(),
                y = circle.rows - 2,
            ),
        )

        game.hardDrop()
        assertEquals(setOf(bottomRow), game.clearingRows)

        game.update(100f)
        game.update(100f)
        assertEquals(1, game.lines)
        assertEquals(emptySet(), game.clearingRows)
        assertNotNull(game.current)
        assertEquals(GameStatus.Playing, game.status)
    }
}
