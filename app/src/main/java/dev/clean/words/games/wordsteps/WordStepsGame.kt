package dev.clean.words.games.wordsteps

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import dev.clean.words.core.GameModule
import dev.clean.words.core.PlayStatus
import dev.clean.words.core.PuzzleRecord
import java.util.Locale

object WordStepsGame : GameModule {
    override val id = "wordsteps"
    override val title = "Word Steps"
    override val description = "Change one letter at a time to reach the target word."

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
        var draft by rememberSaveable(puzzle.id, stateSaver = TextFieldValue.Saver) {
            mutableStateOf(TextFieldValue(current, TextRange(0, current.length)))
        }
        val focus = remember { FocusRequester() }
        val focusManager = LocalFocusManager.current
        val keyboard = LocalSoftwareKeyboardController.current
        val complete = current == board.target
        val canPlay = enabled && !complete

        fun dispatch(next: Map<String, String>) {
            if (!canPlay || next == live) return
            val nextWord = WordStepsRules.route(puzzle, next).lastOrNull()
            if (nextWord != null && nextWord != WordStepsRules.route(puzzle, live).lastOrNull()) {
                draft = TextFieldValue(nextWord, TextRange(0, nextWord.length))
                if (nextWord == board.target) focusManager.clearFocus()
            }
            live = next
            onChange(next)
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = MaterialTheme.shapes.large) {
                Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("Target word", style = MaterialTheme.typography.labelLarge)
                        Text(board.target, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    }
                    Text("Shortest route\n${board.par} steps", style = MaterialTheme.typography.bodyMedium)
                }
            }
            Text("Current word", style = MaterialTheme.typography.titleMedium)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                current.forEachIndexed { index, letter ->
                    Surface(
                        onClick = {
                            draft = TextFieldValue(current, TextRange(index, index + 1))
                            focus.requestFocus()
                            keyboard?.show()
                        },
                        enabled = canPlay,
                        modifier = Modifier.weight(1f).semantics {
                            contentDescription = "Letter ${index + 1}, $letter"
                        },
                        shape = MaterialTheme.shapes.small,
                        color = if (letter == board.target[index]) MaterialTheme.colorScheme.tertiaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant,
                    ) {
                        Box(Modifier.heightIn(min = 48.dp), contentAlignment = Alignment.Center) {
                            Text(letter.toString(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            if (!complete) {
                Text("Tap a letter to replace it, or type the next word. Keep the other four letters in place.",
                    style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(
                    value = draft,
                    onValueChange = { changed ->
                        val text = changed.text.uppercase(Locale.ROOT)
                        if (text.length <= 5 && text.all { it in 'A'..'Z' }) draft = changed.copy(text = text)
                    },
                    enabled = canPlay,
                    singleLine = true,
                    label = { Text("Your next word") },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters,
                        autoCorrectEnabled = false, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { dispatch(WordStepsRules.submit(puzzle, live, draft.text)) }),
                    modifier = Modifier.fillMaxWidth().focusRequester(focus),
                )
                Button(onClick = { dispatch(WordStepsRules.submit(puzzle, live, draft.text)) },
                    enabled = canPlay && draft.text.length == 5 && draft.text != current,
                    modifier = Modifier.fillMaxWidth()) { Text("Add step") }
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
            val outcome = remember(puzzle, live) { result(puzzle, live) }
            Text(outcome.summary, fontWeight = FontWeight.SemiBold)
            if (outcome.assisted) Text("Hint used", style = MaterialTheme.typography.bodySmall)
            Text("Your route", style = MaterialTheme.typography.labelLarge)
            Text(route.joinToString(" → "), style = MaterialTheme.typography.bodyLarge)
        }
    }
}
