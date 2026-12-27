package se.sojo.kubikora.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import se.sojo.kubikora.game.Arena
import se.sojo.kubikora.game.Arenas
import se.sojo.kubikora.game.Level
import se.sojo.kubikora.game.Levels
import se.sojo.kubikora.i18n.LocalStrings

@Composable
fun LevelSelectScreen(
    arena: Arena,
    bestScores: Map<Int, Int>,
    onArenaSelected: (Arena) -> Unit,
    onBack: () -> Unit,
    onLevelSelected: (Level) -> Unit,
) {
    val strings = LocalStrings.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SmallAction(strings.backToMenu, onBack)
            Text(
                text = strings.clearedPill(bestScores.size),
                style = MaterialTheme.typography.labelMedium,
                color = if (bestScores.isEmpty()) TextMuted else NeonLime,
            )
        }

        Spacer(Modifier.height(22.dp))
        Text(
            text = strings.selectLevelTitle,
            style = MaterialTheme.typography.headlineLarge,
            color = TextPrimary,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = strings.levelSelectDescription,
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted,
            modifier = Modifier.fillMaxWidth(0.9f),
        )
        Spacer(Modifier.height(14.dp))

        ArenaPicker(
            arena = arena,
            onArenaSelected = onArenaSelected,
        )

        Spacer(Modifier.height(16.dp))

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 186.dp),
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
        ) {
            items(Levels, key = { it.number }) { level ->
                LevelCard(
                    level = level,
                    bestScore = bestScores[level.number],
                    onClick = { onLevelSelected(level) },
                )
            }
        }
    }
}

@Composable
private fun ArenaPicker(
    arena: Arena,
    onArenaSelected: (Arena) -> Unit,
) {
    val strings = LocalStrings.current
    GlowPanel(
        accent = NeonCyan,
        contentPadding = PaddingValues(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                strings.arenaLabel,
                style = MaterialTheme.typography.labelMedium,
                color = NeonCyan,
            )
            Pill(strings.arenaName(arena), NeonLime)
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Arenas.forEach { option ->
                ArenaChip(
                    arena = option,
                    label = strings.arenaName(option),
                    selected = option.id == arena.id,
                    onClick = { onArenaSelected(option) },
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = strings.arenaIntro,
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted,
        )
    }
}

@Composable
private fun ArenaChip(
    arena: Arena,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val accent = if (selected) NeonCyan else TextMuted
    val shape = RoundedCornerShape(12.dp)
    Column(
        modifier = Modifier
            .width(94.dp)
            .clip(shape)
            .background(
                if (selected) NeonCyan.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.03f),
            )
            .border(
                1.dp,
                accent.copy(alpha = if (selected) 0.75f else 0.25f),
                shape,
            )
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Canvas(Modifier.size(42.dp)) {
            val cell = minOf(size.width / arena.columns, size.height / arena.rows)
            val boardWidth = cell * arena.columns
            val boardHeight = cell * arena.rows
            val originX = (size.width - boardWidth) / 2f
            val originY = (size.height - boardHeight) / 2f
            val color = if (selected) NeonCyan else TextMuted.copy(alpha = 0.7f)
            for (y in 0 until arena.rows) {
                for (x in 0 until arena.columns) {
                    if (!arena.isActive(x, y)) continue
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(
                            originX + x * cell + cell * 0.08f,
                            originY + y * cell + cell * 0.08f,
                        ),
                        size = Size(cell * 0.84f, cell * 0.84f),
                        cornerRadius = CornerRadius(cell * 0.28f),
                    )
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun LevelCard(
    level: Level,
    bestScore: Int?,
    onClick: () -> Unit,
) {
    val strings = LocalStrings.current
    val accent = Color(level.accent)
    val secondary = Color(level.secondary)
    val shape = RoundedCornerShape(18.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(214.dp)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(accent.copy(alpha = 0.15f), PanelBottom.copy(alpha = 0.96f)),
                    start = Offset.Zero,
                    end = Offset(420f, 520f),
                ),
            )
            .border(1.dp, accent.copy(alpha = 0.32f), shape)
            .clickable(onClick = onClick)
            .padding(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.linearGradient(listOf(accent, secondary)))
                    .padding(2.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = level.number.toString().padStart(2, '0'),
                    style = MaterialTheme.typography.titleLarge,
                    color = Ink,
                )
            }
            if (bestScore != null) {
                Pill(strings.bestPill(formatNumber(bestScore)), NeonLime)
            } else {
                Pill(strings.levelRank(level), accent)
            }
        }

        Spacer(Modifier.height(14.dp))
        Text(
            text = strings.levelName(level),
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = strings.levelTagline(level),
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted,
            maxLines = 2,
            minLines = 2,
            overflow = TextOverflow.Ellipsis,
        )

        Spacer(Modifier.weight(1f))
        DividerLine(color = accent.copy(alpha = 0.25f))
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            CardStat(strings.statSpeed, strings.levelDrop(level), accent)
            CardStat(strings.statJunk, strings.junkRowsUpper(level.garbageRows), TextPrimary)
            CardStat(strings.statGoal, strings.linesCountUpper(level.targetLines), TextPrimary)
        }
    }
}

@Composable
private fun CardStat(label: String, value: String, color: Color) {
    Column {
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = color,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
        )
    }
}
