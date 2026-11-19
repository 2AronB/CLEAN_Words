package dev.clean.words.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.clean.words.GameRegistry
import dev.clean.words.core.DatedAverage
import dev.clean.words.core.GameTrends
import dev.clean.words.core.HistoryStats
import dev.clean.words.core.Library
import dev.clean.words.core.PuzzleMode
import dev.clean.words.core.ScorePoint
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

@Composable
fun StatsScreen(library: Library, gameId: String, onGame: (String) -> Unit) {
    var daily by rememberSaveable { mutableStateOf(true) }
    val mode = if (daily) PuzzleMode.DAILY else PuzzleMode.EXTRA
    val zone = ZoneId.systemDefault()
    val stats = remember(library, gameId, mode, zone) { HistoryStats.from(library, gameId, mode, zone) }
    GameRegistry.games.chunked(2).forEach { games ->
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            games.forEach { game -> FilterChip(selected = gameId == game.id, onClick = { onGame(game.id) }, label = { Text(game.title) }) }
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected = daily, onClick = { daily = true }, label = { Text("Daily") })
        FilterChip(selected = !daily, onClick = { daily = false }, label = { Text(if (gameId == "bee") "Additional play" else "Extra") })
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StatTile("Started", stats.started, Modifier.weight(1f), primary = true)
        StatTile(if (gameId == "bee") "Goals met" else "Solved", stats.solved, Modifier.weight(1f), primary = false)
    }
    if (gameId == "bee" && stats.finished > stats.solved) {
        Text("${stats.finished - stats.solved} finished without ${if (gameId == "bee") "reaching the goal" else "a solve"}",
            style = MaterialTheme.typography.bodySmall)
    }

    when (val trends = stats.trends) {
        is GameTrends.Wordish -> {
            Counts("Guesses to solve", trends.guesses.mapIndexed { index, count -> "${index + 1}" to count }, labelWidth = 22)
            if (stats.finished > 0) Text("Win rate · ${wholePercent(100.0 * stats.solved / stats.finished)} of finished puzzles",
                style = MaterialTheme.typography.bodyMedium)
            GuessTrend(trends.averages)
            return
        }
        is GameTrends.Connections -> {
            Counts("Puzzle outcomes", listOf("Completed" to stats.solved, "Incomplete" to stats.started - stats.solved), labelWidth = 108)
            val inProgress = stats.started - stats.finished
            if (inProgress > 0) Text("Incomplete includes $inProgress in progress.", style = MaterialTheme.typography.bodySmall)
            Counts("Groups found in finished puzzles", trends.groups.mapIndexed { index, count -> "$index" to count }, labelWidth = 22)
            if (stats.solved > 0) Text("No-mistake solves · ${trends.mistakeFree} of ${stats.solved}", style = MaterialTheme.typography.bodyMedium)
            return
        }
        is GameTrends.Crossword -> {
            Counts("Attempted puzzles", listOf("Solved" to stats.solved - trends.checkedSolves,
                "Solved with Check" to trends.checkedSolves, "Unsolved" to stats.started - stats.solved), labelWidth = 124)
            ChartCard("Letters typed vs. squares") {
                val percent = trends.typedPercent
                if (percent == null) Text("Available after your first solve with typing tracked.", style = MaterialTheme.typography.bodyMedium)
                else {
                    Text(wholePercent(percent), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text("${trends.trackedSolves} tracked ${if (trends.trackedSolves == 1) "solve" else "solves"} · 100% means one entry per square.",
                        style = MaterialTheme.typography.bodySmall)
                }
            }
            return
        }
        is GameTrends.WordSteps -> trends.averageExtraSteps?.let { average ->
            ChartCard("Route efficiency") {
                Text("Shortest route · ${trends.shortestSolves} of ${stats.solved} solves")
                Text("Average extra steps · ${decimal(average)}")
                Text("Solved without a hint · ${stats.solved - trends.hintedSolves}")
            }
        }
        null -> Unit
    }

    val (title, description) = when (gameId) {
        "bee" -> "Common-word scores" to "Your opening compared with the best ten common words. Earlier scores may have counted only common answers."
        "strands" -> "Theme words found" to "Share of theme words found in each recent puzzle."
        "wordsteps" -> "Steps to solve" to "Full bars reached the target in the fewest steps. The second color marks solves that used a hint."
        else -> return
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
private fun ChartCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}

@Composable
private fun Counts(title: String, rows: List<Pair<String, Int>>, labelWidth: Int) {
    val maximum = rows.maxOf { it.second }.coerceAtLeast(1)
    val colors = MaterialTheme.colorScheme
    ChartCard(title) {
        rows.forEach { (label, count) ->
            Row(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
                horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(label, modifier = Modifier.width(labelWidth.dp), style = MaterialTheme.typography.labelMedium)
                Box(Modifier.weight(1f).height(9.dp).background(colors.surfaceVariant, MaterialTheme.shapes.extraSmall)) {
                    Box(Modifier.fillMaxWidth(count.toFloat() / maximum).fillMaxHeight()
                        .background(colors.primary, MaterialTheme.shapes.extraSmall))
                }
                Text(count.toString(), Modifier.widthIn(min = 30.dp), style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.End)
            }
        }
    }
}

@Composable
private fun GuessTrend(points: List<DatedAverage>) {
    val primary = MaterialTheme.colorScheme.primary
    val grid = MaterialTheme.colorScheme.outlineVariant
    ChartCard("Average guesses over time") {
        if (points.isEmpty()) {
            Text("Solve a puzzle to start the trend.", style = MaterialTheme.typography.bodyMedium)
            return@ChartCard
        }
        Text("Latest ${decimal(points.last().guesses)} · up to 7 solve dates per average", style = MaterialTheme.typography.bodySmall)
        val first = points.first().date
        val last = points.last().date
        val dateFormat = DateTimeFormatter.ofPattern(if (first.year == last.year) "MMM d" else "MMM d, uuuu")
        val values = points.joinToString { "${it.date.format(dateFormat)}, ${decimal(it.guesses)} guesses" }
        Row(Modifier.fillMaxWidth().height(96.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Column(Modifier.fillMaxHeight(), verticalArrangement = Arrangement.SpaceBetween) {
                Text("6", style = MaterialTheme.typography.labelSmall)
                Text("1", style = MaterialTheme.typography.labelSmall)
            }
            Canvas(Modifier.weight(1f).fillMaxHeight().semantics { contentDescription = "Average guesses by date. $values" }) {
                val inset = 5.dp.toPx()
                val days = ChronoUnit.DAYS.between(first, last)
                val dots = points.map { point ->
                    val time = if (days == 0L) .5f else ChronoUnit.DAYS.between(first, point.date).toFloat() / days
                    val y = (6f - point.guesses) / 5f
                    Offset(inset + time * (size.width - 2 * inset), inset + y * (size.height - 2 * inset))
                }
                for (y in listOf(inset, size.height / 2, size.height - inset)) {
                    drawLine(grid, Offset(inset, y), Offset(size.width - inset, y), strokeWidth = 1.dp.toPx())
                }
                dots.zipWithNext { a, b -> drawLine(primary, a, b, strokeWidth = 2.dp.toPx()) }
                dots.forEach { drawCircle(primary, radius = 3.5.dp.toPx(), center = it) }
            }
        }
        Row(Modifier.fillMaxWidth().padding(start = 13.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(first.format(dateFormat), style = MaterialTheme.typography.labelSmall)
            if (last != first) Text(last.format(dateFormat), style = MaterialTheme.typography.labelSmall)
        }
    }
}

private fun decimal(value: Number) = String.format(Locale.getDefault(), "%.1f", value.toDouble())
private fun wholePercent(value: Double) = String.format(Locale.getDefault(), "%.0f%%", value)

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
        val scale = maxOf(1f, points.maxOf { it.value })
        for (fraction in listOf(0f, .5f, 1f)) {
            val y = baseline * (1f - fraction / scale)
            drawLine(grid, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
        }
        val slot = size.width / points.size
        val bar = minOf(slot * .65f, 26.dp.toPx())
        points.forEachIndexed { index, point ->
            val height = (baseline * point.value / scale).coerceAtLeast(2.dp.toPx())
            drawRoundRect(if (point.assisted) assisted else primary,
                topLeft = Offset(slot * (index + .5f) - bar / 2f, baseline - height),
                size = Size(bar, height), cornerRadius = CornerRadius(3.dp.toPx()))
        }
    }
}
