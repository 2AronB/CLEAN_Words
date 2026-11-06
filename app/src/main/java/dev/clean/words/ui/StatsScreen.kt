package dev.clean.words.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.clean.words.GameRegistry
import dev.clean.words.core.HistoryStats
import dev.clean.words.core.Library
import dev.clean.words.core.PuzzleMode
import dev.clean.words.core.ScorePoint
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun StatsScreen(library: Library, gameId: String, onGame: (String) -> Unit) {
    var daily by rememberSaveable { mutableStateOf(true) }
    val mode = if (daily) PuzzleMode.DAILY else PuzzleMode.EXTRA
    val zone = ZoneId.systemDefault()
    val stats = remember(library, gameId, mode, zone) { HistoryStats.from(library, gameId, mode, zone) }
    Text("How your puzzles have been going", style = MaterialTheme.typography.bodyLarge)
    GameRegistry.games.chunked(2).forEach { games ->
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            games.forEach { game -> FilterChip(selected = gameId == game.id, onClick = { onGame(game.id) }, label = { Text(game.title) }) }
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected = daily, onClick = { daily = true }, label = { Text("Daily") })
        FilterChip(selected = !daily, onClick = { daily = false }, label = { Text("Additional play") })
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StatTile("Started", stats.started, Modifier.weight(1f), primary = true)
        StatTile(if (gameId == "bee") "Goals met" else "Solved", stats.solved, Modifier.weight(1f), primary = false)
    }
    if (stats.finished > stats.solved) {
        Text("${stats.finished - stats.solved} finished without ${if (gameId == "bee") "reaching the goal" else "a solve"}",
            style = MaterialTheme.typography.bodySmall)
    }

    val (title, description) = when (gameId) {
        "bee" -> "Common-word scores" to "Recorded scores from ten common words. Older Bee scores use a different benchmark."
        "wordish" -> "Guesses to solve" to "Successful puzzles only. Shorter bars mean fewer guesses."
        "connections" -> "Groups found" to "Groups found out of four when a puzzle finishes."
        "strands" -> "Theme words found" to "Share of theme words found in each recent puzzle."
        "wordsteps" -> "Steps to solve" to "Full bars reached the target in the fewest steps. The second color marks solves that used a hint."
        else -> "Crossita solves" to "Each bar is a solve. The second color marks puzzles where Check was used."
    }
    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge)
            Text(description, style = MaterialTheme.typography.bodySmall)
            if (stats.scores.isEmpty()) Text("No scores to show yet.")
            else {
                Text("Latest ${stats.scores.size} · oldest to newest", style = MaterialTheme.typography.labelLarge)
                ScoreChart(stats.scores)
                HorizontalDivider()
                stats.scores.asReversed().forEach { point ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(point.date.format(DateTimeFormatter.ofPattern("MMM d, uuuu")), style = MaterialTheme.typography.bodySmall)
                        Text(point.label, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatTile(label: String, value: Int, modifier: Modifier, primary: Boolean) {
    Surface(modifier, shape = MaterialTheme.shapes.large,
        color = if (primary) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.tertiaryContainer) {
        Column(Modifier.padding(14.dp)) {
            Text(label, style = MaterialTheme.typography.labelLarge)
            Text(value.toString(), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ScoreChart(points: List<ScorePoint>) {
    val primary = MaterialTheme.colorScheme.primary
    val assisted = MaterialTheme.colorScheme.secondary
    val grid = MaterialTheme.colorScheme.outlineVariant
    Canvas(Modifier.fillMaxWidth().height(96.dp).semantics { contentDescription = "Recent results chart. Values are listed below." }) {
        val baseline = size.height - 2.dp.toPx()
        for (fraction in listOf(0f, .5f, 1f)) {
            val y = baseline * (1f - fraction)
            drawLine(grid, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
        }
        val slot = size.width / points.size
        val bar = minOf(slot * .65f, 26.dp.toPx())
        points.forEachIndexed { index, point ->
            val height = (baseline * point.value).coerceAtLeast(2.dp.toPx())
            drawRoundRect(if (point.assisted) assisted else primary,
                topLeft = Offset(slot * (index + .5f) - bar / 2f, baseline - height),
                size = Size(bar, height), cornerRadius = CornerRadius(3.dp.toPx()))
        }
    }
}
