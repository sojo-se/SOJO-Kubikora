package se.sojo.kubikora.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import se.sojo.kubikora.game.PieceType
import se.sojo.kubikora.game.PieceShapes
import se.sojo.kubikora.i18n.LocalStrings

@Composable
fun ArcadeBackground(modifier: Modifier = Modifier) {
    Canvas(modifier.fillMaxSize()) {
        drawRect(
            Brush.linearGradient(
                colors = listOf(Color(0xFF080611), Color(0xFF130D26), Color(0xFF080512)),
                start = Offset.Zero,
                end = Offset(size.width, size.height),
            ),
        )

        drawRect(
            Brush.radialGradient(
                colors = listOf(NeonCyan.copy(alpha = 0.10f), Color.Transparent),
                center = Offset(size.width * 0.86f, size.height * 0.06f),
                radius = size.minDimension * 0.9f,
            ),
        )
        drawRect(
            Brush.radialGradient(
                colors = listOf(NeonMagenta.copy(alpha = 0.08f), Color.Transparent),
                center = Offset(size.width * 0.10f, size.height * 0.92f),
                radius = size.minDimension * 0.85f,
            ),
        )

        val grid = 54.dp.toPx()
        var x = 0f
        while (x < size.width) {
            drawLine(
                color = Color.White.copy(alpha = 0.028f),
                start = Offset(x, 0f),
                end = Offset(x, size.height),
                strokeWidth = 1f,
            )
            x += grid
        }
        var y = 0f
        while (y < size.height) {
            drawLine(
                color = Color.White.copy(alpha = 0.028f),
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1f,
            )
            y += grid
        }

        val cell = 26.dp.toPx()
        drawPieceOutline(
            type = PieceType.Cross,
            originX = size.width * 0.035f,
            originY = size.height * 0.18f,
            cell = cell,
            color = NeonMagenta,
            alpha = 0.10f,
            strokeWidth = 2.dp.toPx(),
        )
        drawPieceOutline(
            type = PieceType.Hook,
            originX = size.width * 0.88f,
            originY = size.height * 0.20f,
            cell = cell,
            color = NeonAmber,
            alpha = 0.09f,
            strokeWidth = 2.dp.toPx(),
        )
        drawPieceOutline(
            type = PieceType.Wedge,
            originX = size.width * 0.045f,
            originY = size.height * 0.74f,
            cell = cell,
            color = NeonLime,
            alpha = 0.08f,
            strokeWidth = 2.dp.toPx(),
        )
        drawPieceOutline(
            type = PieceType.Dash,
            originX = size.width * 0.83f,
            originY = size.height * 0.78f,
            cell = cell,
            color = NeonCyan,
            alpha = 0.08f,
            strokeWidth = 2.dp.toPx(),
        )
    }
}

@Composable
fun GlowPanel(
    modifier: Modifier = Modifier,
    accent: Color = NeonCyan,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(PanelTop.copy(alpha = 0.94f), PanelBottom.copy(alpha = 0.96f)),
                ),
            )
            .border(1.dp, accent.copy(alpha = 0.26f), shape)
            .padding(contentPadding),
        content = content,
    )
}

@Composable
fun NeonButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: Color = NeonCyan,
    accentAlt: Color = NeonMagenta,
    primary: Boolean = false,
    subtitle: String? = null,
    enabled: Boolean = true,
) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 52.dp)
            .alpha(if (enabled) 1f else 0.4f)
            .clip(shape)
            .background(
                if (primary) {
                    Brush.horizontalGradient(listOf(accent, accentAlt))
                } else {
                    Brush.linearGradient(
                        listOf(PanelTop.copy(alpha = 0.9f), PanelBottom.copy(alpha = 0.9f)),
                    )
                },
            )
            .border(
                width = if (primary) 0.dp else 1.dp,
                color = accent.copy(alpha = 0.45f),
                shape = shape,
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 22.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = text,
                style = androidx.compose.material3.MaterialTheme.typography.labelLarge,
                color = if (primary) Ink else accent,
            )
            if (subtitle != null) {
                Spacer(Modifier.height(3.dp))
                Text(
                    text = subtitle,
                    style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                    color = if (primary) Ink.copy(alpha = 0.7f) else TextMuted,
                )
            }
        }
    }
}

@Composable
fun SmallAction(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: Color = TextMuted,
) {
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(PanelTop.copy(alpha = 0.6f))
            .border(1.dp, accent.copy(alpha = 0.30f), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = androidx.compose.material3.MaterialTheme.typography.labelMedium,
            color = accent,
        )
    }
}

@Composable
fun Pill(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(color.copy(alpha = 0.12f))
            .border(1.dp, color.copy(alpha = 0.38f), CircleShape)
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(
            text = text,
            style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
            color = color,
        )
    }
}

@Composable
fun PiecePreview(
    type: PieceType?,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier) {
        if (type == null) {
            val cell = size.minDimension / 5.4f
            repeat(4) { y ->
                repeat(4) { x ->
                    drawGemToken(
                        left = (size.width - cell * 4f) / 2f + x * cell,
                        top = (size.height - cell * 2f) / 2f + y * cell * 0.5f,
                        cell = cell,
                        color = TextMuted,
                        alpha = 0.06f,
                    )
                }
            }
            return@Canvas
        }

        val cells = PieceShapes.previewCells(type)
        val minX = cells.minOf { it.x }
        val maxX = cells.maxOf { it.x }
        val minY = cells.minOf { it.y }
        val maxY = cells.maxOf { it.y }
        val columns = maxX - minX + 1
        val rows = maxY - minY + 1
        val cell = minOf(size.width / 4.9f, size.height / 4.3f)
        val originX = (size.width - columns * cell) / 2f - minX * cell
        val originY = (size.height - rows * cell) / 2f - minY * cell
        val color = colorFor(type)
        cells.forEach { block ->
            drawGemToken(
                left = originX + block.x * cell,
                top = originY + block.y * cell,
                cell = cell,
                color = color,
            )
        }
    }
}

@Composable
fun StatRow(
    label: String,
    value: String,
    valueColor: Color = TextPrimary,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
            color = TextMuted,
        )
        Text(
            text = value,
            style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
            color = valueColor,
        )
    }
}

@Composable
fun TargetProgress(
    current: Int,
    target: Int,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    val strings = LocalStrings.current
    val fraction = (current.toFloat() / target.toFloat()).coerceIn(0f, 1f)
    Column(modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                strings.statTarget,
                style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                color = TextMuted,
            )
            Text(
                "$current / $target",
                style = androidx.compose.material3.MaterialTheme.typography.labelMedium,
                color = accent,
            )
        }
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.07f)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(Brush.horizontalGradient(listOf(accent, accent.copy(alpha = 0.55f)))),
            )
        }
    }
}

@Composable
fun KeyCap(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(6.dp))
            .padding(horizontal = 7.dp, vertical = 3.dp),
    ) {
        Text(
            text = text,
            style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
            color = TextPrimary.copy(alpha = 0.8f),
            fontSize = 9.sp,
        )
    }
}

@Composable
fun KeyHint(keys: List<String>, action: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            keys.forEach { KeyCap(it) }
        }
        Spacer(Modifier.width(10.dp))
        Text(
            action,
            style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
            color = TextMuted,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
fun DividerLine(modifier: Modifier = Modifier, color: Color = Color.White.copy(alpha = 0.08f)) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(
                Brush.horizontalGradient(
                    listOf(Color.Transparent, color, Color.Transparent),
                ),
            ),
    )
}

@Composable
fun PiecePreviewPlaceholder(modifier: Modifier = Modifier) {
    Box(modifier = modifier.size(1.dp))
}

@Composable
fun StrokeDot(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(6.dp)) {
        drawCircle(color = color, radius = size.minDimension / 2f)
    }
}

@Composable
fun HorizontalGlow(color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(
                Brush.horizontalGradient(
                    listOf(Color.Transparent, color.copy(alpha = 0.7f), Color.Transparent),
                    startX = 0f,
                    endX = 1000f,
                ),
            ),
    )
}

@Composable
fun CornerAccent(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        drawLine(
            color = color,
            start = Offset(0f, 0f),
            end = Offset(size.width * 0.55f, 0f),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color,
            start = Offset(0f, 0f),
            end = Offset(0f, size.height * 0.55f),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
}

fun formatNumber(value: Int): String {
    val digits = value.toString()
    if (digits.length <= 3) return digits
    return digits.reversed().chunked(3).joinToString(",").reversed()
}

enum class ControlIconType {
    Left,
    Right,
    Down,
    HardDrop,
}

/** Canvas-drawn transport-style icons so every platform looks identical. */
@Composable
fun ControlIcon(
    type: ControlIconType,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val stroke = size.minDimension * 0.115f
        val cap = StrokeCap.Round

        when (type) {
            ControlIconType.Left -> {
                drawLine(tint, Offset(w * 0.84f, h * 0.5f), Offset(w * 0.20f, h * 0.5f), stroke, cap = cap)
                drawLine(tint, Offset(w * 0.20f, h * 0.5f), Offset(w * 0.46f, h * 0.24f), stroke, cap = cap)
                drawLine(tint, Offset(w * 0.20f, h * 0.5f), Offset(w * 0.46f, h * 0.76f), stroke, cap = cap)
            }

            ControlIconType.Right -> {
                drawLine(tint, Offset(w * 0.16f, h * 0.5f), Offset(w * 0.80f, h * 0.5f), stroke, cap = cap)
                drawLine(tint, Offset(w * 0.80f, h * 0.5f), Offset(w * 0.54f, h * 0.24f), stroke, cap = cap)
                drawLine(tint, Offset(w * 0.80f, h * 0.5f), Offset(w * 0.54f, h * 0.76f), stroke, cap = cap)
            }

            ControlIconType.Down -> {
                drawLine(tint, Offset(w * 0.5f, h * 0.16f), Offset(w * 0.5f, h * 0.80f), stroke, cap = cap)
                drawLine(tint, Offset(w * 0.24f, h * 0.54f), Offset(w * 0.5f, h * 0.80f), stroke, cap = cap)
                drawLine(tint, Offset(w * 0.76f, h * 0.54f), Offset(w * 0.5f, h * 0.80f), stroke, cap = cap)
            }

            ControlIconType.HardDrop -> {
                drawLine(tint, Offset(w * 0.5f, h * 0.10f), Offset(w * 0.5f, h * 0.60f), stroke, cap = cap)
                drawLine(tint, Offset(w * 0.27f, h * 0.38f), Offset(w * 0.5f, h * 0.60f), stroke, cap = cap)
                drawLine(tint, Offset(w * 0.73f, h * 0.38f), Offset(w * 0.5f, h * 0.60f), stroke, cap = cap)
                drawLine(tint, Offset(w * 0.5f, h * 0.63f), Offset(w * 0.5f, h * 0.86f), stroke, cap = cap)
                drawLine(tint, Offset(w * 0.22f, h * 0.88f), Offset(w * 0.78f, h * 0.88f), stroke, cap = cap)
            }
        }
    }
}
