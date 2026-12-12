package dev.clean.words.games.bee

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import dev.clean.words.core.GameModule
import dev.clean.words.core.GameResult
import dev.clean.words.core.PlayStatus
import dev.clean.words.core.PuzzleRecord
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object BeeGame : GameModule {
    override val id = "bee"
    override val title = "Speling Bee"
    override val description = "One letter rules the hive."
    override val puzzles = BeeContent.puzzles
    override fun result(puzzle: PuzzleRecord, state: Map<String, String>): GameResult =
        BeeRules.result(BeePuzzle.from(puzzle), BeeState.from(state))
    override fun validate(puzzle: PuzzleRecord): List<String> = BeeRules.validate(BeePuzzle.from(puzzle))

    @Composable
    override fun Play(puzzle: PuzzleRecord, state: Map<String, String>, enabled: Boolean, onChange: (Map<String, String>) -> Unit) {
        PlayWithReveal(puzzle, state, enabled, revealReady = true, onChange = onChange)
    }

    @Composable
    fun PlayWithReveal(
        puzzle: PuzzleRecord,
        state: Map<String, String>,
        enabled: Boolean,
        revealReady: Boolean,
        onChange: (Map<String, String>) -> Unit,
    ) {
        val board = remember(puzzle) { BeePuzzle.from(puzzle) }
        var outerLetters by rememberSaveable(puzzle.id) { mutableStateOf(board.letters.filter { it != board.center }) }
        val input = remember(puzzle.id) { BeeInputBuffer(BeeState.from(state), ordered = board.opening) }
        var progress by remember(puzzle.id) { mutableStateOf(input.current) }
        var confirmEnd by remember(puzzle.id) { mutableStateOf(false) }
        var showHint by rememberSaveable(puzzle.id) { mutableStateOf(false) }
        var showGoal by rememberSaveable(puzzle.id) { mutableStateOf(false) }
        SideEffect { progress = input.acceptExternal(BeeState.from(state)) }
        fun edit(transform: (BeeState) -> BeeState) {
            if (!enabled || input.current.ended) return
            progress = input.edit(transform)
            onChange(progress.toMap())
        }
        val boardErrors = remember(board) { BeeRules.validate(board) }
        val errors = boardErrors + if (board.opening) BeeOpening.stateErrors(board, progress)
            else if (progress.decodeError != null || progress.statePolicy != null || progress.acceptedOrder != null) listOf("Unsupported or malformed saved state") else emptyList()
        if (errors.isNotEmpty()) {
            Text("This saved puzzle cannot be played: ${errors.joinToString()}. Your progress has not been erased.")
            return
        }
        val found = remember(board, progress.found) { BeeRules.foundWords(board, progress) }
        val opening = if (board.opening) remember(board, progress.acceptedOrder, progress.ended) {
            BeeOpening.progress(board, progress)
        } else null
        val goalReached = opening?.goalReached ?: (BeeRules.result(board, progress).status == PlayStatus.COMPLETED)
        if (progress.ended) {
            if (!revealReady || state["ended"] != "true")
                Text("Saving before revealing words…", style = MaterialTheme.typography.bodyMedium)
            else
                EndedBee(board, progress, found, goalReached, opening)
            return
        }
        val focus = LocalFocusManager.current
        val hintLocked = opening?.recorded != true || !goalReached
        if (showGoal) {
            AlertDialog(onDismissRequest = { showGoal = false },
                title = { Text(if (board.legacy) "Points goal" else "Word goal") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (board.legacy) {
                            Text("This older Bee’s goal is 70% of the points available from its ${board.goalWords.size} familiar words, rounded up: ${board.target} points.")
                            Text("Only those words earn goal points. Other accepted words still add to your total.")
                        } else {
                            Text("This Bee has ${board.goalWords.size} familiar words. The goal is 70% of that list, rounded up: ${board.wordTarget} words.")
                            Text(if (board.uncountedWords.isEmpty()) "Every accepted word counts toward the goal."
                                else "Every accepted word counts toward the goal, except a few offensive words that are accepted without credit.")
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { showGoal = false }) { Text("OK") } })
        }
        if (showHint) {
            val run = progress.hintRun
            val text = when {
                run != null -> {
                    val count = BeeRules.remainingWithRun(board, progress, run)
                    "_${run}_ is in $count unguessed ${if (count == 1) "word" else "words"}."
                }
                hintLocked -> "Hint unlocks after the opening score and word goal."
                else -> "You found every word."
            }
            AlertDialog(onDismissRequest = { showHint = false }, title = { Text("Hint") },
                text = { Text(text) }, confirmButton = { TextButton(onClick = { showHint = false }) { Text("OK") } })
        }
        if (confirmEnd) {
            AlertDialog(
                onDismissRequest = { confirmEnd = false },
                title = { Text("End this puzzle?") },
                text = { Text("Ending reveals every word you missed and closes this puzzle to new guesses. Your progress stays in history.") },
                confirmButton = {
                    TextButton(enabled = enabled, onClick = {
                        confirmEnd = false
                        edit { BeeRules.end(board, it) }
                    }) { Text("End and show words") }
                },
                dismissButton = { TextButton(onClick = { confirmEnd = false }) { Text("Keep playing") } },
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.primaryContainer) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (opening != null) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            Text("Opening score", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            Text("${opening.wholePercent}%", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        }
                        val length = BeeOpening.LENGTH
                        val commonOnly = board.scoringVersion == BeeOpening.LEGACY_COMMON_SCORING
                        val status = if (opening.recorded) "Locked after $length ${if (commonOnly) "common words" else "words"}"
                            else "${opening.words.size}/$length ${if (commonOnly) "common words" else "accepted"}"
                        val benchmark = if (board.commonOpening) "common words" else "accepted words"
                        Text("$status · Best $length $benchmark = 100%", style = MaterialTheme.typography.bodySmall)
                    }
                    val goalScore = if (board.legacy) BeeRules.goalScore(board, progress) else found.size
                    val goal = if (board.legacy) board.target else board.wordTarget
                    val animated by animateFloatAsState((goalScore.toFloat() / goal).coerceIn(0f, 1f), tween(450), label = "Bee daily progress")
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Text(if (board.legacy) "Goal · $goalScore/$goal points" else "Word goal · $goalScore/$goal",
                            style = MaterialTheme.typography.bodyMedium, textDecoration = TextDecoration.Underline,
                            modifier = Modifier.weight(1f).clickable(role = Role.Button, onClickLabel = "Explain the goal") {
                                focus.clearFocus()
                                showGoal = true
                            }.padding(vertical = 4.dp))
                        Text("${BeeRules.totalScore(board, progress)} points", style = MaterialTheme.typography.labelLarge)
                    }
                    LinearProgressIndicator(progress = { animated }, modifier = Modifier.fillMaxWidth(),
                        trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = .18f))
                }
            }
            OutlinedTextField(value = progress.entry, onValueChange = { value ->
                edit { it.copy(entry = value.uppercase(Locale.ROOT).filter { c -> c in 'A'..'Z' }.take(32), message = "") }
            }, enabled = enabled, singleLine = true, label = { Text("Your word") },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters, autoCorrectEnabled = false, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { edit { BeeRules.submit(board, it) } }),
                modifier = Modifier.fillMaxWidth())
            Honeycomb(board.center, outerLetters, enabled) { letter ->
                edit { it.copy(entry = (it.entry + letter).take(32), message = "") }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(enabled = enabled && progress.entry.isNotEmpty(), onClick = { edit { it.copy(entry = "", message = "") } }, modifier = Modifier.weight(1f)) { Text("Clear") }
                Button(enabled = enabled && progress.entry.isNotBlank(), onClick = { edit { BeeRules.submit(board, it) } },
                    modifier = Modifier.weight(1f).semantics { contentDescription = "Enter word" }) { Text("Enter") }
                OutlinedButton(enabled = enabled && progress.entry.isNotEmpty(), onClick = { edit { it.copy(entry = it.entry.dropLast(1), message = "") } }, modifier = Modifier.weight(1f)) { Text("Delete") }
            }
            AnimatedContent(targetState = progress.message, label = "Bee word feedback") { message ->
                if (message.isNotBlank()) Text(message, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
            }
            Row(Modifier.align(Alignment.CenterHorizontally), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val colors = MaterialTheme.colorScheme
                Button(enabled = enabled,
                    colors = ButtonDefaults.buttonColors(containerColor = colors.tertiary, contentColor = colors.onTertiary),
                    onClick = {
                        val shuffled = outerLetters.toList().shuffled().joinToString("")
                        outerLetters = if (shuffled == outerLetters) shuffled.drop(1) + shuffled.first() else shuffled
                    }) { Text("Shuffle letters") }
                if (board.commonOpening) {
                    Button(enabled = enabled,
                        modifier = Modifier.semantics { stateDescription = if (hintLocked) "Locked" else "Unlocked" },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (hintLocked) colors.surfaceVariant else colors.primary,
                            contentColor = if (hintLocked) colors.onSurfaceVariant else colors.onPrimary,
                        ),
                        onClick = {
                            focus.clearFocus()
                            if (!hintLocked && input.current.hintRun == null && found.size < BeeRules.countedWords(board).size)
                                edit { BeeRules.revealHint(board, it) }
                            showHint = true
                        }) { Text("Show hint") }
                }
            }
            TextButton(enabled = enabled, onClick = {
                focus.clearFocus()
                confirmEnd = true
            }) { Text("End puzzle") }
            Text("Words by length", style = MaterialTheme.typography.titleMedium)
            val lengths = remember(board, found) { BeeRules.lengthProgress(board, progress) }
            lengths.forEach { bucket ->
                val fraction by animateFloatAsState(bucket.found.toFloat() / bucket.total, tween(450), label = "${bucket.length}-letter progress")
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${bucket.length} letters", style = MaterialTheme.typography.bodyMedium)
                        Text("${bucket.found}/${bucket.total}", style = MaterialTheme.typography.labelLarge)
                    }
                    LinearProgressIndicator(progress = { fraction }, modifier = Modifier.fillMaxWidth())
                }
            }
            Text("Found words", style = MaterialTheme.typography.titleMedium)
            AnimatedContent(targetState = (if (board.opening) progress.acceptedOrder.orEmpty() else found.sorted()).joinToString(" · ").ifEmpty { "None yet" }, label = "Found Bee words") {
                Text(it)
            }
        }
    }
}

@Composable
private fun EndedBee(board: BeePuzzle, state: BeeState, found: Set<String>, goalReached: Boolean, opening: BeeOpeningProgress?) {
    val remaining = remember(board, found) { BeeRules.countedWords(board) - found }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.primaryContainer) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Puzzle ended", style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
                Text(if (goalReached) "Goal reached ✓" else "Goal unfinished", style = MaterialTheme.typography.titleMedium)
                val goal = if (board.legacy) "${BeeRules.goalScore(board, state)}/${board.target} goal points"
                    else "${found.size}/${board.wordTarget} toward the word goal"
                Text("$goal · ${BeeRules.totalScore(board, state)} total points")
                if (opening != null) {
                    val label = if (board.commonOpening) "Common opening" else "Opening"
                    Text(if (opening.recorded) "$label score: ${opening.wholePercent}%"
                        else "$label unfinished · ${opening.words.size}/10 words", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        Text("Remaining words", style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
        Text("${found.size} found · ${remaining.size} remaining", style = MaterialTheme.typography.bodyMedium)
        if (remaining.isEmpty()) {
            Text("You found every word.")
        } else if (board.commonOpening) {
            val common = remaining.intersect(board.commonWords)
            val other = remaining - common
            if (common.isNotEmpty()) {
                Text("Common words (${common.size})", style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.semantics { heading() })
                MissedWordsByLength(common)
            }
            if (other.isNotEmpty()) {
                Text("Other valid words (${other.size})", style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.semantics { heading() })
                MissedWordsByLength(other)
            }
        } else {
            MissedWordsByLength(remaining)
        }
        if (found.isNotEmpty()) {
            Text("Found words", style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
            Text(found.sorted().joinToString(" · "))
        }
    }
}

@Composable
private fun MissedWordsByLength(words: Set<String>) {
    val groups = remember(words) { words.sorted().groupBy(String::length).toSortedMap() }
    groups.forEach { (length, group) ->
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("$length letters · ${group.size} words", style = MaterialTheme.typography.labelLarge)
            Text(group.joinToString(" · "), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

private val hexagon = GenericShape { size, _ ->
    repeat(6) { index ->
        val angle = -PI / 2 + index * PI / 3
        val x = size.width / 2 + size.width / 2 * cos(angle).toFloat()
        val y = size.height / 2 + size.height / 2 * sin(angle).toFloat()
        if (index == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

@Composable
private fun Honeycomb(center: Char, outerLetters: String, enabled: Boolean, onLetter: (Char) -> Unit) {
    val letters = center + outerLetters
    val locations = remember { BeeGeometry.positions(6) }
    val colors = listOf(Color(0xFFFFD56B), Color(0xFFB9C8FF), Color(0xFFC5EBC6), Color(0xFFFFC3D4),
        Color(0xFFC7DDF6), Color(0xFFD8C2F0), Color(0xFFFFD4AF))
    BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        val side = minOf(maxWidth, 321.dp)
        val cellSize = side * BeeGeometry.diameter(6)
        Box(Modifier.size(side)) {
            locations.forEachIndexed { index, position ->
                val interaction = remember { MutableInteractionSource() }
                val pressed by interaction.collectIsPressedAsState()
                val scale by animateFloatAsState(if (pressed) .91f else 1f, tween(100), label = "Bee letter press")
                val color by animateColorAsState(if (pressed) colors[index].copy(alpha = .80f) else colors[index], tween(120), label = "Bee letter color")
                Surface(onClick = { onLetter(letters[index]) }, enabled = enabled,
                    interactionSource = interaction, shape = hexagon, color = color,
                    contentColor = Color(0xFF253044), shadowElevation = 3.dp,
                    modifier = Modifier.offset(x = side * position.x - cellSize / 2, y = side * position.y - cellSize / 2)
                        .size(cellSize).graphicsLayer(scaleX = scale, scaleY = scale)
                        .semantics { contentDescription = if (index == 0) "${letters[index]}, required center letter" else letters[index].toString() }) {
                    Box(contentAlignment = Alignment.Center) { Text(letters[index].toString(), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}
