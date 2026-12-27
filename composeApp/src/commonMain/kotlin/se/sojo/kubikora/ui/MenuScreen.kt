package se.sojo.kubikora.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import se.sojo.kubikora.game.Arena
import se.sojo.kubikora.game.PieceType
import se.sojo.kubikora.i18n.LocalStrings

@Composable
fun MenuScreen(
    arena: Arena,
    bestScores: Map<Int, Int>,
    onPlay: () -> Unit,
    onLevels: () -> Unit,
    onHowTo: () -> Unit,
) {
    val strings = LocalStrings.current
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val wide = maxWidth >= 880.dp && maxHeight >= 600.dp
        if (wide) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 64.dp, vertical = 40.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f).padding(end = 40.dp)) {
                    TitleBlock(compact = false, bestScores = bestScores, arena = arena)
                    Spacer(Modifier.height(36.dp))
                    MenuActions(
                        arena = arena,
                        onPlay = onPlay,
                        onLevels = onLevels,
                        onHowTo = onHowTo,
                        modifier = Modifier.widthIn(max = 380.dp),
                    )
                }
                MenuArtPanel(Modifier.width(340.dp))
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp, vertical = 36.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    TitleBlock(compact = true, bestScores = bestScores, arena = arena)
                    Spacer(Modifier.height(32.dp))
                    MenuActions(
                        arena = arena,
                        onPlay = onPlay,
                        onLevels = onLevels,
                        onHowTo = onHowTo,
                        modifier = Modifier.widthIn(max = 380.dp),
                    )
                    Spacer(Modifier.height(28.dp))
                    PlatformStrip()
                }
            }
        }
    }
}

@Composable
private fun TitleBlock(compact: Boolean, bestScores: Map<Int, Int>, arena: Arena) {
    val strings = LocalStrings.current
    val best = bestScores.values.maxOrNull() ?: 0
    val accent = if (bestScores.isEmpty()) TextMuted else NeonLime

    Column(horizontalAlignment = if (compact) Alignment.CenterHorizontally else Alignment.Start) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            StrokeDot(NeonCyan)
            Spacer(Modifier.width(8.dp))
            Text(
                text = strings.menuBadge,
                style = MaterialTheme.typography.labelMedium,
                color = NeonCyan,
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = strings.appName.uppercase(),
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = if (compact) 44.sp else 78.sp,
                lineHeight = if (compact) 50.sp else 84.sp,
                brush = Brush.horizontalGradient(
                    listOf(NeonCyan, NeonLime, NeonAmber, NeonMagenta),
                ),
            ),
            maxLines = 1,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = strings.byline,
            style = MaterialTheme.typography.titleLarge.copy(
                fontSize = if (compact) 18.sp else 22.sp,
                letterSpacing = 2.sp,
            ),
            color = TextPrimary.copy(alpha = 0.78f),
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = strings.menuTagline,
            style = MaterialTheme.typography.labelLarge,
            color = TextPrimary.copy(alpha = 0.72f),
        )
        Spacer(Modifier.height(8.dp))
        Pill("${strings.arenaLabel}  •  ${strings.arenaName(arena)}", NeonCyan)
        Spacer(Modifier.height(16.dp))
        Text(
            text = strings.menuDescription,
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted,
            textAlign = if (compact) TextAlign.Center else TextAlign.Start,
            modifier = Modifier.widthIn(max = 460.dp),
        )
        Spacer(Modifier.height(18.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Pill(strings.clearedPill(bestScores.size), accent)
            if (best > 0) Pill(strings.bestPill(formatNumber(best)), NeonAmber)
        }
    }
}

@Composable
private fun MenuActions(
    arena: Arena,
    onPlay: () -> Unit,
    onLevels: () -> Unit,
    onHowTo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalStrings.current
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        NeonButton(
            text = strings.play,
            subtitle = strings.playSubtitleForArena(arena),
            onClick = onPlay,
            primary = true,
            modifier = Modifier.fillMaxWidth(),
        )
        NeonButton(
            text = strings.selectLevel,
            subtitle = strings.selectLevelSubtitle,
            onClick = onLevels,
            accent = NeonMagenta,
            modifier = Modifier.fillMaxWidth(),
        )
        NeonButton(
            text = strings.howToPlay,
            subtitle = strings.howToPlaySubtitle,
            onClick = onHowTo,
            accent = NeonLime,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun PlatformStrip() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.padding(top = 2.dp),
    ) {
        listOf("ANDROID", "iOS", "JVM", "JS", "WASM").forEach {
            Pill(it, TextMuted)
        }
    }
}

private const val ART_ROWS = 18
private const val ART_COLUMNS = 9

private val menuArt: List<String> = listOf(
    ".........",
    ".........",
    ".........",
    ".........",
    ".........",
    "....X....",
    "...XXX...",
    "....X....",
    ".........",
    "..C.C....",
    "..CCC....",
    ".........",
    "WW...HH..",
    "W....HH..",
    "DDD..H...",
    ".........",
    "###......",
    "########.",
)

@Composable
private fun MenuArtPanel(modifier: Modifier = Modifier) {
    val strings = LocalStrings.current
    GlowPanel(
        modifier = modifier,
        accent = NeonCyan,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(20.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                strings.stackTitle,
                style = MaterialTheme.typography.labelMedium,
                color = NeonCyan,
            )
            Pill(strings.liveDemo, NeonLime)
        }
        Spacer(Modifier.height(16.dp))
        Canvas(Modifier.fillMaxWidth().height(344.dp)) {
            val cell = minOf(size.width / ART_COLUMNS, size.height / ART_ROWS)
            val boardWidth = cell * ART_COLUMNS
            val boardHeight = cell * ART_ROWS
            val originX = (size.width - boardWidth) / 2f
            val originY = (size.height - boardHeight) / 2f

            drawRoundRect(
                brush = Brush.verticalGradient(
                    listOf(Color(0xFF1A1230), Color(0xFF0D091A)),
                    startY = originY,
                    endY = originY + boardHeight,
                ),
                topLeft = Offset(originX, originY),
                size = Size(boardWidth, boardHeight),
                cornerRadius = CornerRadius(cell * 0.42f),
            )

            for (y in 0 until ART_ROWS) {
                for (x in 0 until ART_COLUMNS) {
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

            menuArt.forEachIndexed { row, line ->
                line.forEachIndexed { column, symbol ->
                    val type = when (symbol) {
                        'D' -> PieceType.Dash
                        'W' -> PieceType.Wedge
                        'X' -> PieceType.Cross
                        'C' -> PieceType.Cup
                        'H' -> PieceType.Hook
                        else -> null
                    }
                    if (type != null) {
                        drawGemToken(
                            left = originX + column * cell,
                            top = originY + row * cell,
                            cell = cell,
                            color = colorFor(type),
                        )
                    } else if (symbol == '#') {
                        drawGemToken(
                            left = originX + column * cell,
                            top = originY + row * cell,
                            cell = cell,
                            color = GarbageColor,
                        )
                    }
                }
            }

            drawRoundRect(
                color = NeonCyan.copy(alpha = 0.45f),
                topLeft = Offset(originX, originY),
                size = Size(boardWidth, boardHeight),
                cornerRadius = CornerRadius(cell * 0.42f),
                style = Stroke(width = 2.dp.toPx()),
            )
        }
        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            ArtStat(strings.statLevels, "10")
            ArtStat(strings.statMaxSpeed, strings.statMaxSpeedValue)
            ArtStat(strings.statGoal, strings.statGoalValue)
        }
    }
}

@Composable
private fun ArtStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = NeonCyan,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
        )
    }
}
