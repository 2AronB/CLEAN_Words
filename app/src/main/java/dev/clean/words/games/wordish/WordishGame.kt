package dev.clean.words.games.wordish

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import dev.clean.words.ui.GameActions
import kotlinx.coroutines.delay
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.clean.words.core.GameModule
import dev.clean.words.core.GameResult
import dev.clean.words.core.PlayStatus
import dev.clean.words.core.PuzzleRecord

object WordishGame : GameModule {
    override val id = "wordish"
    override val title = "tWordle"
    override val description = "Six shots at five letters."
    override val puzzles = listOf("APPLE", "CRANE", "PLANT", "BRICK", "SHORE", "LIGHT", "MUSIC", "DREAM", "FLUTE", "GHOST").mapIndexed { index, answer ->
        PuzzleRecord("wordish-original-${index + 1}", title = "Original word ${index + 1}", data = mapOf(
            "answer" to answer, "dictionary" to WordishDictionary.version,
            "origin" to "Original CLEAN Words answer selection, 2026-10-25; accepted guesses derived from public-domain ENABLE"))
    }
    override fun result(puzzle: PuzzleRecord, state: Map<String, String>): GameResult = WordishRules.result(puzzle, state)
    override fun validate(puzzle: PuzzleRecord) = WordishRules.validate(puzzle)

    @Composable
    override fun Play(puzzle: PuzzleRecord, state: Map<String, String>, enabled: Boolean, onChange: (Map<String, String>) -> Unit) {
        // Immediate local reducer prevents rapid key callbacks reading a stale parent map.
        var live by remember(puzzle.id) { mutableStateOf(state) }
        var revealingRow by remember(puzzle.id) { mutableIntStateOf(-1) }
        var revealedColumns by remember(puzzle.id) { mutableIntStateOf(5) }
        fun dispatch(action: (Map<String, String>) -> Map<String, String>) {
            val next = action(live); live = next; onChange(next)
        }
        val guesses = WordishRules.guesses(live)
        val result = result(puzzle, live)
        val active = enabled && result.status == PlayStatus.IN_PROGRESS
        val keyboard = WordishRules.keyboardFeedback(puzzle, live)
        val locks = WordishRules.lockedLetters(puzzle, live)
        val draft = WordishRules.draftCells(puzzle, live)
        val warnings = WordishRules.draftWarnings(puzzle, live)
        val canEditLetters = WordishRules.hasEditableLetters(puzzle, live)

        val darkText = Color(0xFF24332E)
        fun color(mark: LetterFeedback?) = when (mark) {
            LetterFeedback.CORRECT -> Color(0xFF99D8A5)
            LetterFeedback.ELSEWHERE -> Color(0xFFFFDC78)
            LetterFeedback.ABSENT -> Color(0xFFB6B9C3)
            null -> Color(0xFFE9E2FA)
        }
        LaunchedEffect(revealingRow, guesses.size) {
            if (revealingRow >= 0) {
                for (column in 1..5) { delay(85); revealedColumns = column }
                delay(180); revealingRow = -1
            }
        }
        @Composable fun Board(modifier: Modifier) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = modifier.semantics { contentDescription = "tWordle board" }) {
                for (row in 0 until WordishRules.attempts) {
                    val draftRow = row == guesses.size && result.status == PlayStatus.IN_PROGRESS
                    val word = guesses.getOrNull(row) ?: if (draftRow) draft else ""
                    val feedback = guesses.getOrNull(row)?.let { WordishRules.feedback(WordishRules.answer(puzzle), it) }
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth().weight(1f)) {
                        for (i in 0..4) {
                            val shown = revealingRow != row || i < revealedColumns
                            val mark = feedback?.get(i)?.takeIf { shown }
                            val draftLocked = draftRow && i in locks
                            val letter = word.getOrNull(i)?.takeIf { it != '_' } ?: ' '
                            val lockAction = if (i in locks) "Unlock $letter in column ${i + 1}" else "Lock $letter in column ${i + 1}"
                            val lockControl = if (active && (mark == LetterFeedback.CORRECT || draftLocked)) {
                                Modifier.clickable(role = Role.Button, onClickLabel = lockAction) {
                                    dispatch { WordishRules.toggleLock(puzzle, it, i) }
                                }.semantics { contentDescription = lockAction }
                            } else Modifier
                            val warning = warnings[i].takeIf { draftRow && !draftLocked }
                            val tileStatus = if (draftLocked) "Locked" else warning?.meaning ?: mark?.meaning
                            val tileColor = when {
                                draftLocked -> color(LetterFeedback.CORRECT)
                                warning == DraftWarning.WRONG_POSITION -> Color(0xFFFFB475)
                                warning == DraftWarning.NOT_IN_WORD -> Color(0xFFFF969D)
                                else -> color(mark)
                            }
                            val background by animateColorAsState(tileColor, tween(220), label = "tile-color")
                            val rotation by animateFloatAsState(if (shown) 0f else 85f, tween(210), label = "tile-reveal")
                            BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxHeight()
                                .graphicsLayer { rotationX = rotation; cameraDistance = 12 * density }
                                .background(background, MaterialTheme.shapes.small).then(lockControl)
                                .semantics { if (tileStatus != null) stateDescription = tileStatus }
                                .padding(2.dp), contentAlignment = Alignment.Center) {
                                Text(letter.toString(), color = darkText, textAlign = TextAlign.Center,
                                    fontSize = with(LocalDensity.current) { minOf(36.sp.toPx(), maxHeight.toPx() * 0.70f, maxWidth.toPx() * 0.75f).toSp() },
                                    lineHeight = with(LocalDensity.current) { maxHeight.toSp() }, fontWeight = FontWeight.Bold)
                                if (draftLocked) Text("🔒", fontSize = 10.sp, modifier = Modifier.align(Alignment.TopEnd))
                            }
                        }
                    }
                }
            }
        }
        @Composable fun Controls(modifier: Modifier) {
          Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (result.status == PlayStatus.IN_PROGRESS) {
                listOf("QWERTYUIOP", "ASDFGHJKL", "ZXCVBNM").forEach { letters ->
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.fillMaxWidth()) {
                        letters.forEach { letter ->
                            val keyColor by animateColorAsState(color(keyboard[letter]), tween(250), label = "key-evidence")
                            OutlinedButton(onClick = { if (active) dispatch { WordishRules.input(puzzle, it, letter) } }, enabled = active,
                                colors = ButtonDefaults.outlinedButtonColors(containerColor = keyColor, contentColor = darkText),
                                contentPadding = PaddingValues(0.dp), modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                    .semantics {
                                        contentDescription = "Type $letter"
                                        keyboard[letter]?.let { stateDescription = it.meaning }
                                    }) {
                                Text(letter.toString(), fontSize = 14.sp)
                            }
                        }
                    }
                }
                GameActions(onClear = { dispatch { WordishRules.clear(puzzle, it) } },
                    onEnter = {
                        val next = WordishRules.submit(puzzle, live)
                        if (WordishRules.guesses(next).size > guesses.size) { revealingRow = guesses.size; revealedColumns = 0 }
                        live = next; onChange(next)
                    }, onDelete = { dispatch { WordishRules.delete(puzzle, it) } }, enabled = active,
                    clearEnabled = canEditLetters, deleteEnabled = canEditLetters,
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp))
            }
            if (result.status != PlayStatus.IN_PROGRESS) {
                Text(result.summary, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            } else live["message"]?.takeIf { it.isNotBlank() }?.let {
                Text(it, style = MaterialTheme.typography.bodySmall)
            }
          }
        }
        BoxWithConstraints(Modifier.fillMaxSize()) {
            // Measure the space remaining after system bars, header and notices.
            if (maxWidth > maxHeight && maxHeight < 360.dp) {
                Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Board(Modifier.weight(1f).fillMaxHeight())
                    Controls(Modifier.weight(1.2f))
                }
            } else {
                Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Board(Modifier.weight(1f).fillMaxWidth())
                    Controls(Modifier.fillMaxWidth())
                }
            }
        }
    }
}
