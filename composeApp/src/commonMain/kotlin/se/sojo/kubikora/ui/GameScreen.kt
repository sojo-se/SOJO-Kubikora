package se.sojo.kubikora.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import se.sojo.kubikora.game.Arena
import se.sojo.kubikora.game.GameStatus
import se.sojo.kubikora.game.KubikoraGame
import se.sojo.kubikora.game.Level
import se.sojo.kubikora.game.Levels
import se.sojo.kubikora.i18n.LocalStrings
import se.sojo.kubikora.isTouchDevice

@Composable
fun GameScreen(
    level: Level,
    arena: Arena,
    bestScore: Int?,
    onExit: () -> Unit,
    onLevelSelect: () -> Unit,
    onNextLevel: (Level) -> Unit,
    onComplete: (levelNumber: Int, score: Int) -> Unit,
) {
    val strings = LocalStrings.current
    val game = remember(level, arena) { KubikoraGame(level, arena) }
    val accent = Color(level.accent)
    val touchDevice = remember { isTouchDevice() }
    val focusRequester = remember { FocusRequester() }
    var showClearToast by remember { mutableStateOf(false) }
    val clearText = game.lastClear?.let { strings.clearToast(it) }.orEmpty()

    LaunchedEffect(game) {
        var previousFrame = 0L
        while (true) {
            withFrameNanos { now ->
                if (previousFrame != 0L) {
                    game.update((now - previousFrame) / 1_000_000f)
                }
                previousFrame = now
            }
        }
    }

    LaunchedEffect(game.clearSerial) {
        if (game.clearSerial > 0) {
            showClearToast = true
            delay(950)
            showClearToast = false
        }
    }

    LaunchedEffect(game.status) {
        if (game.status == GameStatus.LevelComplete || game.status == GameStatus.GameOver) {
            onComplete(level.number, game.score)
        }
        if (game.status == GameStatus.Playing) {
            focusRequester.requestFocus()
        }
    }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    fun handleKey(key: Key): Boolean {
        if (key == Key.P || key == Key.Escape) {
            game.togglePause()
            return true
        }
        if (game.status == GameStatus.Ready && (key == Key.Spacebar || key == Key.Enter)) {
            game.start()
            return true
        }
        if (game.status != GameStatus.Playing) return false

        return when (key) {
            Key.DirectionLeft, Key.A -> {
                game.moveLeft()
                true
            }

            Key.DirectionRight, Key.D -> {
                game.moveRight()
                true
            }

            Key.DirectionDown, Key.S -> {
                game.softDrop()
                true
            }

            Key.DirectionUp, Key.X -> {
                game.rotateClockwise()
                true
            }

            Key.Z -> {
                game.rotateCounterClockwise()
                true
            }

            Key.Spacebar -> {
                game.hardDrop()
                true
            }

            Key.C, Key.ShiftLeft -> {
                game.hold()
                true
            }

            else -> false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .focusRequester(focusRequester)
            .focusable()
            .onPreviewKeyEvent { event ->
                event.type == KeyEventType.KeyDown && handleKey(event.key)
            },
    ) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val wide = maxWidth >= 920.dp && maxHeight >= 700.dp
            if (wide) {
                WideGameLayout(
                    game = game,
                    level = level,
                    accent = accent,
                    showTouchControls = touchDevice,
                    onExit = onExit,
                    onLevelSelect = onLevelSelect,
                )
            } else {
                CompactGameLayout(
                    game = game,
                    level = level,
                    accent = accent,
                    onLevelSelect = onLevelSelect,
                )
            }
        }

        AnimatedVisibility(
            visible = showClearToast,
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = (-110).dp)
                .zIndex(2f),
            enter = fadeIn() + scaleIn(initialScale = 0.82f),
            exit = fadeOut() + scaleOut(targetScale = 1.08f),
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.horizontalGradient(listOf(accent, Color(level.secondary))))
                    .padding(horizontal = 18.dp, vertical = 10.dp),
            ) {
                Text(
                    text = clearText,
                    style = MaterialTheme.typography.labelLarge,
                    color = Ink,
                )
            }
        }

        if (game.status != GameStatus.Playing) {
            GameOverlay(
                game = game,
                level = level,
                bestScore = bestScore,
                accent = accent,
                onExit = onExit,
                onLevelSelect = onLevelSelect,
                onNextLevel = onNextLevel,
            )
        }
    }
}

@Composable
private fun CompactGameLayout(
    game: KubikoraGame,
    level: Level,
    accent: Color,
    onLevelSelect: () -> Unit,
) {
    val strings = LocalStrings.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 2.dp),
    ) {
        CompactTopBar(
            level = level,
            accent = accent,
            paused = game.status == GameStatus.Paused,
            onPause = { game.togglePause() },
            onLevelSelect = onLevelSelect,
        )
        Spacer(Modifier.height(6.dp))
        CompactHud(game = game, level = level, accent = accent)
        Spacer(Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            BoxWithConstraints(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                val aspect = game.arena.columns.toFloat() / game.arena.rows.toFloat()
                val boardHeight = minOf(maxHeight - 4.dp, maxWidth / aspect)
                BoardView(
                    game = game,
                    modifier = Modifier.size(width = boardHeight * aspect, height = boardHeight),
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        ControlPad(
            game = game,
            accent = accent,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun CompactTopBar(
    level: Level,
    accent: Color,
    paused: Boolean,
    onPause: () -> Unit,
    onLevelSelect: () -> Unit,
) {
    val strings = LocalStrings.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SmallAction("< ${strings.levelsButton}", onLevelSelect)
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = strings.levelHeader(level),
                style = MaterialTheme.typography.labelSmall,
                color = accent,
            )
            Text(
                text = strings.levelName(level).uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = TextPrimary,
            )
        }
        SmallAction(
            text = if (paused) ">" else "II",
            onClick = onPause,
            accent = accent,
        )
    }
}

@Composable
private fun CompactHud(
    game: KubikoraGame,
    level: Level,
    accent: Color,
) {
    val strings = LocalStrings.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                strings.holdLabel,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
            )
            PiecePreview(
                type = game.holdType,
                modifier = Modifier
                    .size(44.dp)
                    .alpha(if (game.canHold) 1f else 0.4f),
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                strings.scoreLabel,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
            )
            Text(
                text = formatNumber(game.score),
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
            )
            Text(
                text = strings.linesProgressLabel(game.lines, level.targetLines),
                style = MaterialTheme.typography.labelSmall,
                color = accent,
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                strings.nextLabel,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                game.nextTypes.take(3).forEach { type ->
                    PiecePreview(type = type, modifier = Modifier.size(34.dp))
                }
            }
        }
    }
    Spacer(Modifier.height(6.dp))
    TargetProgress(
        current = game.lines,
        target = level.targetLines,
        accent = accent,
    )
}

@Composable
private fun WideGameLayout(
    game: KubikoraGame,
    level: Level,
    accent: Color,
    showTouchControls: Boolean,
    onExit: () -> Unit,
    onLevelSelect: () -> Unit,
) {
    val strings = LocalStrings.current
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Column(
            modifier = Modifier
                .width(212.dp)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                HoldPanel(game = game, accent = accent)
                Spacer(Modifier.height(12.dp))
                ScorePanel(game = game, level = level, accent = accent)
                Spacer(Modifier.height(12.dp))
                LevelPanel(level = level, accent = accent)
            }
            KeyboardLegend()
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                BoxWithConstraints(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    val aspect = game.arena.columns.toFloat() / game.arena.rows.toFloat()
                    val boardHeight = minOf(maxHeight, maxWidth / aspect)
                    BoardView(
                        game = game,
                        modifier = Modifier.size(width = boardHeight * aspect, height = boardHeight),
                    )
                }
            }
            if (showTouchControls) {
                ControlPad(
                    game = game,
                    accent = accent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                )
            }
        }

        Column(
            modifier = Modifier
                .width(232.dp)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                NextPanel(game = game, accent = accent)
                Spacer(Modifier.height(12.dp))
                TargetPanel(game = game, level = level, accent = accent)
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                NeonButton(
                    text = if (game.status == GameStatus.Paused) strings.resume else strings.pause,
                    onClick = { game.togglePause() },
                    accent = accent,
                    primary = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SmallAction(
                        text = strings.levelsButton,
                        onClick = onLevelSelect,
                        modifier = Modifier.weight(1f),
                    )
                    SmallAction(
                        text = strings.menuButton,
                        onClick = onExit,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun HoldPanel(game: KubikoraGame, accent: Color) {
    val strings = LocalStrings.current
    GlowPanel(accent = accent, contentPadding = PaddingValues(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                strings.holdLabel,
                style = MaterialTheme.typography.labelMedium,
                color = TextMuted,
            )
            Text(
                if (game.canHold) strings.holdReady else strings.holdUsed,
                style = MaterialTheme.typography.labelSmall,
                color = if (game.canHold) accent else TextMuted,
            )
        }
        Spacer(Modifier.height(6.dp))
        PiecePreview(
            type = game.holdType,
            modifier = Modifier
                .fillMaxWidth()
                .height(82.dp)
                .alpha(if (game.canHold) 1f else 0.45f),
        )
        Spacer(Modifier.height(6.dp))
        Text(
            "C / SHIFT",
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
        )
    }
}

@Composable
private fun ScorePanel(game: KubikoraGame, level: Level, accent: Color) {
    val strings = LocalStrings.current
    GlowPanel(accent = accent, contentPadding = PaddingValues(14.dp)) {
        Text(
            strings.scoreLabel,
            style = MaterialTheme.typography.labelMedium,
            color = TextMuted,
        )
        Text(
            text = formatNumber(game.score),
            style = MaterialTheme.typography.displayMedium.copy(fontSize = 38.sp, lineHeight = 44.sp),
            color = TextPrimary,
        )
        Spacer(Modifier.height(8.dp))
        DividerLine(color = accent.copy(alpha = 0.22f))
        Spacer(Modifier.height(8.dp))
        StatRow(strings.statLines, strings.linesProgress(game.lines, level.targetLines), accent)
        Spacer(Modifier.height(4.dp))
        StatRow(
            label = strings.statCombo,
            value = if (game.combo > 1) "x${game.combo}" else "-",
            valueColor = if (game.combo > 1) NeonAmber else TextMuted,
        )
        Spacer(Modifier.height(4.dp))
        StatRow(strings.statStatus, strings.statusText(game.status), TextMuted)
    }
}

@Composable
private fun LevelPanel(level: Level, accent: Color) {
    val strings = LocalStrings.current
    GlowPanel(accent = accent, contentPadding = PaddingValues(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Pill(strings.levelRank(level), accent)
            Text(
                strings.levelLabel(level),
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = strings.levelName(level),
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = strings.levelTagline(level),
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted,
            maxLines = 2,
        )
    }
}

@Composable
private fun NextPanel(game: KubikoraGame, accent: Color) {
    val strings = LocalStrings.current
    GlowPanel(accent = accent, contentPadding = PaddingValues(14.dp)) {
        Text(
            strings.nextLabel,
            style = MaterialTheme.typography.labelMedium,
            color = TextMuted,
        )
        Spacer(Modifier.height(6.dp))
        game.nextTypes.take(3).forEachIndexed { index, type ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = (index + 1).toString(),
                    style = MaterialTheme.typography.labelMedium,
                    color = accent.copy(alpha = if (index == 0) 1f else 0.55f),
                    modifier = Modifier.width(18.dp),
                )
                PiecePreview(
                    type = type,
                    modifier = Modifier
                        .weight(1f)
                        .height(62.dp)
                        .alpha(if (index == 0) 1f else 0.62f),
                )
            }
            if (index < 2) {
                DividerLine(color = Color.White.copy(alpha = 0.06f))
            }
        }
    }
}

@Composable
private fun TargetPanel(game: KubikoraGame, level: Level, accent: Color) {
    val strings = LocalStrings.current
    GlowPanel(accent = accent, contentPadding = PaddingValues(14.dp)) {
        Text(
            strings.levelBriefLabel,
            style = MaterialTheme.typography.labelMedium,
            color = TextMuted,
        )
        Spacer(Modifier.height(8.dp))
        TargetProgress(game.lines, level.targetLines, accent)
        Spacer(Modifier.height(10.dp))
        StatRow(strings.statSpeed, strings.levelSpeed(level))
        Spacer(Modifier.height(3.dp))
        StatRow(strings.statLock, "${level.lockDelayMillis} ms")
        Spacer(Modifier.height(3.dp))
        StatRow(strings.statJunk, strings.junkRows(level.garbageRows))
    }
}

@Composable
private fun KeyboardLegend() {
    val strings = LocalStrings.current
    GlowPanel(accent = TextMuted, contentPadding = PaddingValues(12.dp)) {
        Text(
            strings.keyboardLabel,
            style = MaterialTheme.typography.labelMedium,
            color = TextMuted,
        )
        Spacer(Modifier.height(8.dp))
        KeyHint(listOf("A", "D"), strings.keyMove)
        Spacer(Modifier.height(5.dp))
        KeyHint(listOf("W", "Z"), strings.keyRotate)
        Spacer(Modifier.height(5.dp))
        KeyHint(listOf("SPACE"), strings.keyHardDrop)
        Spacer(Modifier.height(5.dp))
        KeyHint(listOf("C"), strings.keyHold)
        Spacer(Modifier.height(5.dp))
        KeyHint(listOf("P"), strings.keyPause)
    }
}

@Composable
private fun ControlPad(
    game: KubikoraGame,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    val strings = LocalStrings.current
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PadButton(
                label = "Z",
                caption = strings.padRotateCcw,
                enabled = game.status == GameStatus.Playing,
                onClick = game::rotateCounterClockwise,
                modifier = Modifier.weight(1f),
            )
            PadButton(
                label = "X",
                caption = strings.padRotateCw,
                enabled = game.status == GameStatus.Playing,
                onClick = game::rotateClockwise,
                modifier = Modifier.weight(1f),
                accent = accent,
            )
            PadButton(
                label = strings.holdLabel,
                caption = strings.padSwap,
                enabled = game.status == GameStatus.Playing && game.canHold,
                onClick = game::hold,
                modifier = Modifier.weight(1f),
                accent = NeonMagenta,
            )
            PadButton(
                label = "II",
                caption = strings.padPause,
                enabled = game.status != GameStatus.GameOver && game.status != GameStatus.LevelComplete,
                onClick = game::togglePause,
                modifier = Modifier.weight(1f),
                accent = TextMuted,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            RepeatPadButton(
                label = "",
                caption = strings.padLeft,
                icon = ControlIconType.Left,
                enabled = game.status == GameStatus.Playing,
                onClick = game::moveLeft,
                modifier = Modifier.weight(1f),
            )
            RepeatPadButton(
                label = "",
                caption = strings.padSoft,
                icon = ControlIconType.Down,
                enabled = game.status == GameStatus.Playing,
                onClick = game::softDrop,
                modifier = Modifier.weight(1f),
            )
            RepeatPadButton(
                label = "",
                caption = strings.padRight,
                icon = ControlIconType.Right,
                enabled = game.status == GameStatus.Playing,
                onClick = game::moveRight,
                modifier = Modifier.weight(1f),
            )
            PadButton(
                label = "",
                caption = strings.padDrop,
                icon = ControlIconType.HardDrop,
                enabled = game.status == GameStatus.Playing,
                onClick = game::hardDrop,
                modifier = Modifier.weight(1f),
                accent = accent,
                primary = true,
            )
        }
    }
}

@Composable
private fun PadButton(
    label: String,
    caption: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: Color = NeonCyan,
    primary: Boolean = false,
    enabled: Boolean = true,
    icon: ControlIconType? = null,
) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = modifier
            .height(44.dp)
            .alpha(if (enabled) 1f else 0.35f)
            .clip(shape)
            .background(
                if (primary) {
                    Brush.horizontalGradient(listOf(accent, accent.copy(alpha = 0.7f)))
                } else {
                    Brush.verticalGradient(listOf(PanelTop.copy(alpha = 0.95f), PanelBottom))
                },
            )
            .border(1.dp, accent.copy(alpha = 0.32f), shape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (icon != null) {
                ControlIcon(
                    type = icon,
                    tint = if (primary) Ink else accent,
                    modifier = Modifier.size(21.dp),
                )
            } else {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleLarge,
                    color = if (primary) Ink else accent,
                )
            }
            Text(
                text = caption,
                style = MaterialTheme.typography.labelSmall,
                color = if (primary) Ink.copy(alpha = 0.75f) else TextMuted,
            )
        }
    }
}

@Composable
private fun RepeatPadButton(
    label: String,
    caption: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: Color = NeonCyan,
    icon: ControlIconType? = null,
) {
    val shape = RoundedCornerShape(12.dp)
    val clickAction = onClick
    val scope = rememberCoroutineScope()

    Box(
        modifier = modifier
            .height(44.dp)
            .alpha(if (enabled) 1f else 0.35f)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(PanelTop.copy(alpha = 0.95f), PanelBottom)))
            .border(1.dp, accent.copy(alpha = 0.32f), shape)
            .semantics {
                role = Role.Button
                contentDescription = caption
                onClick {
                    if (enabled) clickAction()
                    true
                }
            }
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                detectTapGestures(
                    onPress = {
                        onClick()
                        val repeatJob = scope.launch {
                            delay(180)
                            while (true) {
                                onClick()
                                delay(55)
                            }
                        }
                        tryAwaitRelease()
                        repeatJob.cancel()
                    },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (icon != null) {
                ControlIcon(
                    type = icon,
                    tint = accent,
                    modifier = Modifier.size(21.dp),
                )
            } else {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleLarge,
                    color = accent,
                )
            }
            Text(
                text = caption,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
            )
        }
    }
}

@Composable
private fun GameOverlay(
    game: KubikoraGame,
    level: Level,
    bestScore: Int?,
    accent: Color,
    onExit: () -> Unit,
    onLevelSelect: () -> Unit,
    onNextLevel: (Level) -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(1f)
            .background(Ink.copy(alpha = 0.80f))
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        // A separate scrim consumes taps without merging the dialog semantics.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures { }
                },
        )
        GlowPanel(
            modifier = Modifier
                .widthIn(max = 400.dp)
                .fillMaxWidth(),
            accent = accent,
            contentPadding = PaddingValues(24.dp),
        ) {
            when (game.status) {
                GameStatus.Ready -> ReadyContent(game, level, accent, onExit, onLevelSelect)
                GameStatus.Paused -> PausedContent(game, level, accent, onExit, onLevelSelect)
                GameStatus.GameOver -> GameOverContent(game, level, bestScore, accent, onExit, onLevelSelect)
                GameStatus.LevelComplete -> LevelCompleteContent(game, level, bestScore, accent, onExit, onLevelSelect, onNextLevel)
                GameStatus.Playing -> Unit
            }
        }
    }
}

@Composable
private fun ColumnScope.ReadyContent(
    game: KubikoraGame,
    level: Level,
    accent: Color,
    onExit: () -> Unit,
    onLevelSelect: () -> Unit,
) {
    val strings = LocalStrings.current
    Text(
        text = strings.levelLabelPadded(level),
        style = MaterialTheme.typography.labelMedium,
        color = accent,
    )
    Spacer(Modifier.height(6.dp))
    Text(
        text = strings.levelName(level),
        style = MaterialTheme.typography.headlineLarge,
        color = TextPrimary,
    )
    Spacer(Modifier.height(8.dp))
    Text(
        text = strings.levelTagline(level),
        style = MaterialTheme.typography.bodyMedium,
        color = TextMuted,
    )
    Spacer(Modifier.height(16.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OverlayStat(strings.statSpeed, strings.levelDrop(level), Modifier.weight(1f))
        OverlayStat(strings.statJunk, "${level.garbageRows}", Modifier.weight(1f))
        OverlayStat(strings.statTarget, "${level.targetLines}", Modifier.weight(1f))
    }
    Spacer(Modifier.height(20.dp))
    NeonButton(
        text = strings.startLevel,
        subtitle = strings.startLevelSubtitle,
        onClick = game::start,
        primary = true,
        accent = accent,
        accentAlt = Color(level.secondary),
        modifier = Modifier.fillMaxWidth(),
    )
    Spacer(Modifier.height(10.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SmallAction(strings.levelsButton, onLevelSelect, Modifier.weight(1f))
        SmallAction(strings.menuButton, onExit, Modifier.weight(1f))
    }
}

@Composable
private fun ColumnScope.PausedContent(
    game: KubikoraGame,
    level: Level,
    accent: Color,
    onExit: () -> Unit,
    onLevelSelect: () -> Unit,
) {
    val strings = LocalStrings.current
    Text(
        strings.pausedTitle,
        style = MaterialTheme.typography.displayMedium,
        color = accent,
    )
    Spacer(Modifier.height(4.dp))
    Text(
        strings.pausedSummary(level, formatNumber(game.score)),
        style = MaterialTheme.typography.bodyMedium,
        color = TextMuted,
    )
    Spacer(Modifier.height(20.dp))
    NeonButton(
        text = strings.resume,
        subtitle = strings.resumeSubtitle,
        onClick = game::resume,
        primary = true,
        accent = accent,
        accentAlt = Color(level.secondary),
        modifier = Modifier.fillMaxWidth(),
    )
    Spacer(Modifier.height(10.dp))
    NeonButton(
        text = strings.restartLevel,
        onClick = game::restart,
        accent = NeonCyan,
        modifier = Modifier.fillMaxWidth(),
    )
    Spacer(Modifier.height(10.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SmallAction(strings.levelsButton, onLevelSelect, Modifier.weight(1f))
        SmallAction(strings.menuButton, onExit, Modifier.weight(1f))
    }
}

@Composable
private fun ColumnScope.GameOverContent(
    game: KubikoraGame,
    level: Level,
    bestScore: Int?,
    accent: Color,
    onExit: () -> Unit,
    onLevelSelect: () -> Unit,
) {
    val strings = LocalStrings.current
    Text(
        strings.gameOverTitle,
        style = MaterialTheme.typography.displayMedium,
        color = Danger,
    )
    Spacer(Modifier.height(4.dp))
    Text(
        strings.gameOverSubtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = TextMuted,
    )
    Spacer(Modifier.height(18.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OverlayStat(strings.statScore, formatNumber(game.score), Modifier.weight(1f))
        OverlayStat(strings.statLines, "${game.lines}", Modifier.weight(1f))
        OverlayStat(strings.statBest, formatNumber(maxOf(bestScore ?: 0, game.score)), Modifier.weight(1f), NeonLime)
    }
    Spacer(Modifier.height(18.dp))
    NeonButton(
        text = strings.tryAgain,
        subtitle = strings.levelWithNameUpper(level),
        onClick = game::restart,
        primary = true,
        accent = accent,
        accentAlt = Color(level.secondary),
        modifier = Modifier.fillMaxWidth(),
    )
    Spacer(Modifier.height(10.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SmallAction(strings.levelsButton, onLevelSelect, Modifier.weight(1f))
        SmallAction(strings.menuButton, onExit, Modifier.weight(1f))
    }
}

@Composable
private fun ColumnScope.LevelCompleteContent(
    game: KubikoraGame,
    level: Level,
    bestScore: Int?,
    accent: Color,
    onExit: () -> Unit,
    onLevelSelect: () -> Unit,
    onNextLevel: (Level) -> Unit,
) {
    val strings = LocalStrings.current
    Text(
        strings.levelClearTitle,
        style = MaterialTheme.typography.headlineLarge,
        color = NeonLime,
    )
    Spacer(Modifier.height(4.dp))
    Text(
        strings.levelCompleteSummary(level, game.lines),
        style = MaterialTheme.typography.bodyMedium,
        color = TextMuted,
    )
    Spacer(Modifier.height(18.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OverlayStat(strings.statScore, formatNumber(game.score), Modifier.weight(1f), accent)
        OverlayStat(strings.statBest, formatNumber(maxOf(bestScore ?: 0, game.score)), Modifier.weight(1f), NeonLime)
    }
    Spacer(Modifier.height(18.dp))

    val next = Levels.getOrNull(level.number)
    if (next != null) {
        val nextAccent = Color(next.accent)
        NeonButton(
            text = strings.nextLevel,
            subtitle = strings.levelWithNameUpper(next),
            onClick = { onNextLevel(next) },
            primary = true,
            accent = nextAccent,
            accentAlt = Color(next.secondary),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(10.dp))
    } else {
        Text(
            strings.allLevelsBeaten,
            style = MaterialTheme.typography.bodyMedium,
            color = NeonAmber,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(14.dp))
    }

    NeonButton(
        text = strings.playAgain,
        onClick = game::restart,
        accent = accent,
        modifier = Modifier.fillMaxWidth(),
    )
    Spacer(Modifier.height(10.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SmallAction(strings.levelsButton, onLevelSelect, Modifier.weight(1f))
        SmallAction(strings.menuButton, onExit, Modifier.weight(1f))
    }
}

@Composable
private fun OverlayStat(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    color: Color = TextPrimary,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White.copy(alpha = 0.04f))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(10.dp))
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = color,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
        )
    }
}
