package se.sojo.kubikora.ui

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import se.sojo.kubikora.game.PieceType
import se.sojo.kubikora.game.PieceShapes

fun colorFor(type: PieceType): Color = Color(type.blockColor)

/**
 * Draws one rounded glass gem token. Kubikora uses round, polished tokens
 * instead of the square bevelled blocks of classic falling-block games.
 */
fun DrawScope.drawGemToken(
    left: Float,
    top: Float,
    cell: Float,
    color: Color,
    alpha: Float = 1f,
) {
    if (cell <= 0f || alpha <= 0f) return
    val center = Offset(left + cell * 0.5f, top + cell * 0.5f)
    val radius = cell * 0.40f

    // Soft outer glow.
    drawCircle(
        color = color.copy(alpha = 0.16f * alpha),
        radius = radius * 1.16f,
        center = center,
    )

    // Glassy body with a light source towards the upper-left.
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.78f * alpha),
                color.copy(alpha = alpha),
                color.copy(alpha = 0.72f * alpha),
            ),
            center = Offset(left + cell * 0.36f, top + cell * 0.32f),
            radius = radius * 1.4f,
        ),
        radius = radius,
        center = center,
    )

    // Thin rim.
    drawCircle(
        color = Color.White.copy(alpha = 0.24f * alpha),
        radius = radius,
        center = center,
        style = Stroke(width = cell * 0.045f),
    )

    // Specular glint.
    drawCircle(
        color = Color.White.copy(alpha = 0.55f * alpha),
        radius = radius * 0.20f,
        center = Offset(left + cell * 0.35f, top + cell * 0.30f),
    )
}

/** Small helper used by the menu background and preview panels. */
fun DrawScope.drawPieceOutline(
    type: PieceType,
    originX: Float,
    originY: Float,
    cell: Float,
    color: Color,
    alpha: Float = 0.12f,
    strokeWidth: Float = 2f,
) {
    PieceShapes.previewCells(type).forEach { block ->
        drawCircle(
            color = color.copy(alpha = alpha),
            radius = cell * 0.42f,
            center = Offset(
                originX + (block.x + 0.5f) * cell,
                originY + (block.y + 0.5f) * cell,
            ),
            style = Stroke(width = strokeWidth),
        )
    }
}
