package dev.clean.words.games.wordsteps

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.clean.words.core.GameModule
import dev.clean.words.core.PlayStatus
import dev.clean.words.core.PuzzleRecord
import kotlinx.coroutines.delay

private class RejectedLetter(val column: Int, val letter: Char)

object WordStepsGame : GameModule {
    override val id = "wordsteps"
    override val title = "Word Steps"
    override val description = "Change a letter. Take a step."

    override val puzzles = wordStepsStarters

    override fun result(puzzle: PuzzleRecord, state: Map<String, String>) = WordStepsRules.result(puzzle, state)
    override fun validate(puzzle: PuzzleRecord) = WordStepsRules.validate(puzzle)

    @Composable
    override fun Play(puzzle: PuzzleRecord, state: Map<String, String>, enabled: Boolean, onChange: (Map<String, String>) -> Unit) {
        val errors = remember(puzzle) { validate(puzzle) }
        val board = remember(puzzle) { WordStepsBoard.from(puzzle) }
        if (board == null || errors.isNotEmpty()) {
            Text("This saved Word Steps puzzle can't be read.")
            return
        }
        var live by remember(puzzle.id) { mutableStateOf(state) }
        val route = remember(puzzle, live) { WordStepsRules.route(puzzle, live) }
        val current = route.lastOrNull()
        if (current == null) {
            Text("This saved Word Steps route can't be read.")
            return
        }
        var selectedColumn by rememberSaveable(puzzle.id) { mutableIntStateOf(-1) }
        var rejected by remember(puzzle.id) { mutableStateOf<RejectedLetter?>(null) }
        val feedback = rejected
        LaunchedEffect(feedback) {
            if (feedback != null) {
                delay(500)
                if (rejected === feedback) rejected = null
            }
        }
        val complete = current == board.target
        val canPlay = enabled && !complete
        val deadEnd = remember(puzzle, route) { WordStepsRules.isDeadEnd(puzzle, live) }
        val winningColumn = if (complete && route.size > 1) {
            val previous = route[route.lastIndex - 1]
            current.indices.singleOrNull { current[it] != previous[it] }
        } else null
        val shortest = remember(puzzle, complete) { if (complete) WordStepsRules.shortestRoute(puzzle) else null }

        fun dispatch(next: Map<String, String>) {
            if (!canPlay || next == live) return
            rejected = null
            live = next
            onChange(next)
        }

        fun typeLetter(letter: Char) {
            if (!canPlay || selectedColumn !in current.indices) return
            val previous = WordStepsRules.route(puzzle, live).lastOrNull() ?: return
            if (previous[selectedColumn] == letter || previous == board.target) return
            val next = WordStepsRules.replaceLetter(puzzle, live, selectedColumn, letter)
            if (next == live) rejected = RejectedLetter(selectedColumn, letter) else dispatch(next)
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = MaterialTheme.shapes.large) {
                Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("Target word", style = MaterialTheme.typography.labelLarge)
                        Text(board.target, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    }
                    Text(if (complete) "Solved" else "Shortest route\n${board.par} steps", style = MaterialTheme.typography.bodyMedium)
                }
            }
            if (!complete && route.size > 1) RouteTiles(route.dropLast(1), "Route · ${route.lastIndex} steps", followLatest = true)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                current.forEachIndexed { index, letter ->
                    val failed = rejected?.takeIf { it.column == index }
                    val isWinningLetter = index == winningColumn
                    val isSelected = !complete && index == selectedColumn
                    Surface(
                        onClick = { selectedColumn = index },
                        enabled = canPlay,
                        modifier = Modifier.weight(1f).semantics {
                            contentDescription = "Letter ${index + 1}, ${failed?.letter ?: letter}"
                            if (isWinningLetter) stateDescription = "Final correct letter"
                            else if (failed != null) stateDescription = "Invalid word"
                            else if (isSelected) stateDescription = "Selected"
                        },
                        shape = MaterialTheme.shapes.small,
                        color = when {
                            isWinningLetter -> MaterialTheme.colorScheme.primary
                            failed != null -> MaterialTheme.colorScheme.errorContainer
                            isSelected -> MaterialTheme.colorScheme.primaryContainer
                            letter == board.target[index] -> MaterialTheme.colorScheme.tertiaryContainer
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        },
                        contentColor = if (isWinningLetter) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                    ) {
                        Box(Modifier.heightIn(min = 48.dp), contentAlignment = Alignment.Center) {
                            Text((failed?.letter ?: letter).toString(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            if (!complete) {
                listOf("QWERTYUIOP", "ASDFGHJKL", "ZXCVBNM").forEach { keys ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        keys.forEach { letter ->
                            OutlinedButton(onClick = { typeLetter(letter) }, enabled = canPlay && selectedColumn >= 0,
                                contentPadding = PaddingValues(0.dp), modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                    .semantics { contentDescription = "Type $letter" }) { Text(letter.toString(), fontSize = 14.sp) }
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { dispatch(WordStepsRules.undo(puzzle, live)) },
                        enabled = canPlay && route.size > 1, modifier = Modifier.weight(1f)) { Text("Undo step") }
                    OutlinedButton(onClick = { dispatch(WordStepsRules.hint(puzzle, live)) },
                        enabled = canPlay, modifier = Modifier.weight(1f)) { Text("Show next step") }
                }
            }
            live["message"]?.takeIf(String::isNotBlank)?.let { message ->
                Text(message, color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
            }
            if (deadEnd) Text("Dead end. Undo a step to try another route.", color = MaterialTheme.colorScheme.error,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
            if (complete) RouteTiles(route, "Your route · ${route.lastIndex} steps")
            shortest?.let {
                RouteTiles(it, "Shortest route · ${it.lastIndex} steps")
            }
        }
    }
}

@Composable
private fun RouteTiles(route: List<String>, title: String, followLatest: Boolean = false) {
    val scroll = rememberScrollState()
    val bottom = scroll.maxValue
    LaunchedEffect(route.size, bottom) {
        if (followLatest && bottom != Int.MAX_VALUE) scroll.scrollTo(bottom)
    }
    val colors = MaterialTheme.colorScheme
    Text(title, style = MaterialTheme.typography.titleMedium)
    Column(Modifier.fillMaxWidth().heightIn(max = 132.dp).verticalScroll(scroll),
        verticalArrangement = Arrangement.spacedBy(4.dp)) {
        route.forEachIndexed { step, word ->
            val previous = route.getOrNull(step - 1)
            Row(Modifier.fillMaxWidth().semantics(mergeDescendants = true) { contentDescription = "Step $step, $word" },
                horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                word.forEachIndexed { index, letter ->
                    val changed = previous != null && previous[index] != letter
                    Surface(Modifier.weight(1f), shape = MaterialTheme.shapes.small,
                        color = if (changed) colors.primaryContainer else colors.surfaceVariant,
                        contentColor = if (changed) colors.onPrimaryContainer else colors.onSurfaceVariant) {
                        Box(Modifier.heightIn(min = 32.dp), contentAlignment = Alignment.Center) {
                            Text(letter.toString(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
