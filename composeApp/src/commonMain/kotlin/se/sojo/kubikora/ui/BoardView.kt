package se.sojo.kubikora.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import se.sojo.kubikora.game.KubikoraGame
import se.sojo.kubikora.game.PieceShapes
import se.sojo.kubikora.game.PieceType

@Composable
fun BoardView(
    game: KubikoraGame,
    modifier: Modifier = Modifier,
) {
    val board = game.board
    val current = game.current
    val clearingRows = game.clearingRows
    val accent = Color(game.level.accent)
    val arena = game.arena

    Canvas(modifier) {
        val columns = arena.columns
        val rows = arena.rows
        val cell = minOf(size.width / columns, size.height / rows)
        val boardWidth = cell * columns
        val boardHeight = cell * rows
        val originX = (size.width - boardWidth) / 2f
        val originY = (size.height - boardHeight) / 2f
        val corner = CornerRadius(cell * 0.42f)

        if (arena.isRectangular) {
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF1A1230), Color(0xFF0D091A)),
                    startY = originY,
                    endY = originY + boardHeight,
                ),
                topLeft = Offset(originX, originY),
                size = Size(boardWidth, boardHeight),
                cornerRadius = corner,
            )
        } else {
            // Shaped arenas render a tile per active cell so the silhouette
            // itself communicates the board outline.
            for (y in 0 until rows) {
                for (x in 0 until columns) {
                    if (!arena.isActive(x, y)) continue
                    val pad = cell * 0.045f
                    drawRoundRect(
                        color = Color(0xFF150F29),
                        topLeft = Offset(
                            originX + x * cell + pad,
                            originY + y * cell + pad,
                        ),
                        size = Size(cell - pad * 2f, cell - pad * 2f),
                        cornerRadius = CornerRadius(cell * 0.28f),
                    )
                }
            }
        }

        // Soft dot markers instead of a classic square grid.
        for (y in 0 until rows) {
            for (x in 0 until columns) {
                if (!arena.isActive(x, y)) continue
                drawCircle(
                    color = Color.White.copy(alpha = 0.055f),
                    radius = cell * 0.055f,
                    center = Offset(
                        originX + (x + 0.5f) * cell,
                        originY + (y + 0.5f) * cell,
                    ),
                )
            }
        }

        // Settled tokens.
        for (y in 0 until rows) {
            for (x in 0 until columns) {
                val value = board[y * columns + x]
                if (value == 0) continue
                val color = if (value == PieceShapes.garbageBoardValue) {
                    GarbageColor
                } else {
                    PieceType.fromBoardValue(value)?.let { colorFor(it) } ?: GarbageColor
                }
                drawGemToken(
                    left = originX + x * cell,
                    top = originY + y * cell,
                    cell = cell,
                    color = color,
                    alpha = if (y in clearingRows) 0.55f else 1f,
                )
            }
        }

        // Active piece.
        current?.cells()?.forEach { block ->
            if (block.y < 0) return@forEach
            drawGemToken(
                left = originX + block.x * cell,
                top = originY + block.y * cell,
                cell = cell,
                color = colorFor(current.type),
            )
        }

        // Flash the completed rows while they collapse.
        clearingRows.forEach { row ->
            val active = arena.activeColumns(row)
            if (!active.isEmpty()) {
                val left = originX + active.first * cell
                val right = originX + (active.last + 1) * cell
                drawRect(
                    color = Color.White.copy(alpha = 0.42f),
                    topLeft = Offset(left, originY + row * cell),
                    size = Size(right - left, cell),
                )
                drawRect(
                    color = accent.copy(alpha = 0.35f),
                    topLeft = Offset(left, originY + row * cell + cell * 0.44f),
                    size = Size(right - left, cell * 0.12f),
                )
            }
        }

        // Danger zone marker just below the visible top.
        val dangerRow = minOf(2, rows - 1)
        val dangerActive = arena.activeColumns(dangerRow)
        if (!dangerActive.isEmpty()) {
            val left = originX + dangerActive.first * cell
            val right = originX + (dangerActive.last + 1) * cell
            drawLine(
                color = Danger.copy(alpha = 0.22f),
                start = Offset(left + 2f, originY + cell * dangerRow),
                end = Offset(right - 2f, originY + cell * dangerRow),
                strokeWidth = 1.5f,
            )
        }

        if (arena.isRectangular) {
            drawRoundRect(
                color = accent.copy(alpha = 0.62f),
                topLeft = Offset(originX, originY),
                size = Size(boardWidth, boardHeight),
                cornerRadius = corner,
                style = Stroke(width = 2.dp.toPx()),
            )
        } else {
            val edge = accent.copy(alpha = 0.58f)
            val stroke = 2.dp.toPx()
            for (y in 0 until rows) {
                for (x in 0 until columns) {
                    if (!arena.isActive(x, y)) continue
                    val left = originX + x * cell
                    val top = originY + y * cell
                    val right = left + cell
                    val bottom = top + cell
                    if (!arena.isActive(x, y - 1)) {
                        drawLine(edge, Offset(left, top), Offset(right, top), stroke)
                    }
                    if (!arena.isActive(x, y + 1)) {
                        drawLine(edge, Offset(left, bottom), Offset(right, bottom), stroke)
                    }
                    if (!arena.isActive(x - 1, y)) {
                        drawLine(edge, Offset(left, top), Offset(left, bottom), stroke)
                    }
                    if (!arena.isActive(x + 1, y)) {
                        drawLine(edge, Offset(right, top), Offset(right, bottom), stroke)
                    }
                }
            }
        }
    }
}
