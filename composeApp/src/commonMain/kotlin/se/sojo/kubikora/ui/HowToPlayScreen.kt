package se.sojo.kubikora.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import se.sojo.kubikora.game.Levels
import se.sojo.kubikora.i18n.LocalStrings

@Composable
fun HowToPlayScreen(onBack: () -> Unit) {
    val strings = LocalStrings.current
    Box(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SmallAction(strings.backToMenu, onBack)
                Text(
                    strings.playerHandbook,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextMuted,
                )
            }

            Spacer(Modifier.height(24.dp))
            Column(
                modifier = Modifier.widthIn(max = 880.dp),
            ) {
                Text(
                    text = strings.howToTitle,
                    style = MaterialTheme.typography.headlineLarge,
                    color = TextPrimary,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = strings.howToSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted,
                )
                Spacer(Modifier.height(20.dp))

                GlowPanel(accent = NeonCyan) {
                    SectionTitle("01", strings.goalSectionTitle, NeonCyan)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = strings.goalText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary.copy(alpha = 0.85f),
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = strings.arenaNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Pill(strings.linesPill(4, 1), NeonCyan)
                        Pill(strings.linesPill(32, 10), NeonAmber)
                    }
                }

                Spacer(Modifier.height(12.dp))

                GlowPanel(accent = NeonMagenta) {
                    SectionTitle("02", strings.controlsSectionTitle, NeonMagenta)
                    Spacer(Modifier.height(14.dp))
                    ControlGrid()
                }

                Spacer(Modifier.height(12.dp))

                GlowPanel(accent = NeonLime) {
                    SectionTitle("03", strings.scoringSectionTitle, NeonLime)
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ScoreTile(strings.single, "100x", NeonCyan, Modifier.weight(1f))
                        ScoreTile(strings.double, "300x", NeonLime, Modifier.weight(1f))
                        ScoreTile(strings.triple, "600x", NeonAmber, Modifier.weight(1f))
                        ScoreTile(strings.quad, "1000x", NeonMagenta, Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = strings.scoringText,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                    )
                }

                Spacer(Modifier.height(12.dp))

                GlowPanel(accent = NeonAmber) {
                    SectionTitle("04", strings.levelsSectionTitle, NeonAmber)
                    Spacer(Modifier.height(12.dp))
                    Levels.forEachIndexed { index, level ->
                        val accent = Color(level.accent)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (index % 2 == 0) Color.White.copy(alpha = 0.025f) else Color.Transparent)
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(accent.copy(alpha = 0.16f))
                                    .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(7.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    level.number.toString(),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = accent,
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Text(
                                strings.levelName(level),
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                strings.levelSpeed(level),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted,
                                modifier = Modifier.width(92.dp),
                            )
                            Text(
                                strings.junkShort(level.garbageRows),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted,
                                modifier = Modifier.width(62.dp),
                            )
                            Text(
                                strings.linesCount(level.targetLines),
                                style = MaterialTheme.typography.labelSmall,
                                color = accent,
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = strings.junkRowsNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                    )
                }

                Spacer(Modifier.height(12.dp))

                GlowPanel(accent = TextMuted) {
                    SectionTitle("05", strings.tipsSectionTitle, TextMuted)
                    Spacer(Modifier.height(10.dp))
                    strings.tips.forEach { tip -> Tip(tip) }
                }

                Spacer(Modifier.height(32.dp))
            }
        }
    }
}

@Composable
private fun SectionTitle(number: String, title: String, accent: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = number,
            style = MaterialTheme.typography.labelMedium,
            color = accent,
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary,
        )
    }
}

@Composable
private fun ControlGrid() {
    val strings = LocalStrings.current
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        KeyHint(listOf("A", "D"), strings.controlMove)
        KeyHint(listOf("S"), strings.controlSoftDrop)
        KeyHint(listOf("W", "X"), strings.controlRotateCw)
        KeyHint(listOf("Z"), strings.controlRotateCcw)
        KeyHint(listOf("SPACE"), strings.controlHardDrop)
        KeyHint(listOf("C", "SHIFT"), strings.controlHold)
        KeyHint(listOf("P", "ESC"), strings.controlPause)
    }
    Spacer(Modifier.height(12.dp))
    Text(
        text = strings.controlsNote,
        style = MaterialTheme.typography.bodySmall,
        color = TextMuted,
    )
}

@Composable
private fun ScoreTile(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(accent.copy(alpha = 0.09f))
            .border(1.dp, accent.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = accent,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
        )
    }
}

@Composable
private fun Tip(text: String) {
    Row(modifier = Modifier.padding(vertical = 3.dp)) {
        Text("•", style = MaterialTheme.typography.bodyMedium, color = NeonLime)
        Spacer(Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted,
        )
    }
}
