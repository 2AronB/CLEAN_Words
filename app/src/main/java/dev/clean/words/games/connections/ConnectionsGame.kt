package dev.clean.words.games.connections

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import dev.clean.words.core.GameModule
import dev.clean.words.core.GameResult
import dev.clean.words.core.PlayStatus
import dev.clean.words.core.PuzzleRecord
import dev.clean.words.ui.GameActions
import kotlin.random.Random

private data class BoardColors(
    val tile: Color,
    val selected: Color,
    val selectionOutline: Color,
    val solved: Color,
    val revealed: Color,
    val text: Color,
    val heart: Color,
)

private val LightBoardColors = BoardColors(
    tile = Color(0xFFFFE9B6), selected = Color(0xFFE6D7FF), selectionOutline = Color(0xFF63468F),
    solved = Color(0xFFC8E6DA), revealed = Color(0xFFF0DDD8), text = Color(0xFF352C43), heart = Color(0xFFA43C67),
)

private val DarkBoardColors = BoardColors(
    tile = Color(0xFF383548), selected = Color(0xFF625078), selectionOutline = Color(0xFFC9B9FF),
    solved = Color(0xFF29483F), revealed = Color(0xFF513744), text = Color(0xFFF4EEFF), heart = Color(0xFFFFAFC9),
)

private val TileTextSize = TextAutoSize.StepBased(minFontSize = 5.sp, maxFontSize = 22.sp, stepSize = 0.5.sp)

object ConnectionsGame : GameModule {
    override val id = "connections"
    override val title = "Connektions"
    override val description = "Four of a kind. Four times."
    override val puzzles = ConnectionsContent.puzzles
    override fun result(puzzle: PuzzleRecord, state: Map<String, String>): GameResult = ConnectionsRules.result(state)
    override fun validate(puzzle: PuzzleRecord) = ConnectionsRules.validate(puzzle)

    @Composable
    override fun Play(puzzle: PuzzleRecord, state: Map<String, String>, enabled: Boolean, onChange: (Map<String, String>) -> Unit) {
        var live by remember(puzzle.id) { mutableStateOf(state) }
        var definitionTile by remember(puzzle.id) { mutableStateOf<Int?>(null) }
        fun dispatch(action: (Map<String, String>) -> Map<String, String>) {
            if (!enabled) return
            val next = action(live); live = next; onChange(next)
        }
        val groups = remember(puzzle) { ConnectionsRules.groups(puzzle) }
        val result = result(puzzle, live)
        val active = enabled && result.status == PlayStatus.IN_PROGRESS
        val solved = ConnectionsRules.solved(live)
        val selected = ConnectionsRules.selection(live)
        val revealed = if (result.status == PlayStatus.FAILED) solved.toList() + (0..3).filter { it !in solved } else solved.toList()
        val shuffled = remember(puzzle.id) { (0..15).shuffled(Random(puzzle.id.hashCode())) }
        val orderedTiles = revealed.flatMap { (it * 4 until it * 4 + 4).toList() } + shuffled.filter { it / 4 !in revealed }
        val displayedMessage = live["message"].orEmpty().ifBlank { ConnectionsRules.repeatedGuessFeedback(live).orEmpty() }
        val mistakesLeft = (4 - ConnectionsRules.mistakes(live).size).coerceAtLeast(0)
        val colors = if (MaterialTheme.colorScheme.background.luminance() < 0.5f) DarkBoardColors else LightBoardColors
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(buildAnnotatedString {
                append("Mistakes left")
                withStyle(SpanStyle(color = colors.heart, fontSize = 20.sp)) { repeat(mistakesLeft) { append(" ♥\uFE0E") } }
            }, style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.clearAndSetSemantics { contentDescription = "Mistakes Left: $mistakesLeft" })
            ConnectionsBoard(groups, orderedTiles, solved, revealed, selected, active, colors) { tile ->
                if (tile / 4 in revealed) definitionTile = tile
                else dispatch { ConnectionsRules.select(it, tile) }
            }
            if (result.status == PlayStatus.IN_PROGRESS) {
                if (displayedMessage.isNotBlank()) Text(displayedMessage, style = MaterialTheme.typography.bodyMedium)
                GameActions(onClear = { dispatch(ConnectionsRules::clear) },
                    onEnter = { dispatch { ConnectionsRules.submit(puzzle, it) } },
                    onDelete = { dispatch(ConnectionsRules::delete) }, enabled = active,
                    clearEnabled = selected.isNotEmpty(), enterEnabled = selected.size == 4,
                    deleteEnabled = selected.isNotEmpty())
            }
            if (result.status != PlayStatus.IN_PROGRESS) Text(result.summary, fontWeight = FontWeight.Bold)
        }
        definitionTile?.let { tile ->
            val group = groups[tile / 4]
            AlertDialog(onDismissRequest = { definitionTile = null },
                title = { Text(group.words[tile % 4]) },
                text = { Text(ConnectionsRules.wordExplanation(puzzle, group, tile)) },
                confirmButton = { TextButton(onClick = { definitionTile = null }) { Text("Close") } })
        }
    }
}

@Composable
private fun ConnectionsBoard(
    groups: List<ConnectionsGroup>,
    order: List<Int>,
    solved: Set<Int>,
    revealed: List<Int>,
    selected: Set<Int>,
    active: Boolean,
    colors: BoardColors,
    onTile: (Int) -> Unit,
) {
    val gap = 4.dp
    val textScale = LocalDensity.current.fontScale.coerceAtLeast(1f)
    val tileHeight = 88.dp * textScale
    val titleHeight = 36.dp * textScale
    fun rowTop(row: Int) = (tileHeight + gap) * row

    BoxWithConstraints(Modifier.fillMaxWidth().height(rowTop(4) - gap)) {
        val tileWidth = (maxWidth - gap * 3) / 4
        revealed.forEachIndexed { row, group ->
            Box(Modifier.fillMaxWidth().offset(y = rowTop(row)).height(tileHeight)
                .background(if (group in solved) colors.solved else colors.revealed, MaterialTheme.shapes.medium))
            Box(Modifier.fillMaxWidth().offset(y = rowTop(row)).height(titleHeight).padding(horizontal = 6.dp),
                contentAlignment = Alignment.Center) {
                Text(groups[group].label, fontWeight = FontWeight.Bold, color = colors.text,
                    textAlign = TextAlign.Center, style = MaterialTheme.typography.labelLarge,
                    lineHeight = 16.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
        for (tile in 0..15) key(tile) {
            val index = order.indexOf(tile)
            val row = index / 4
            val isRevealed = tile / 4 in revealed
            val isSelected = tile in selected
            val x by animateDpAsState((tileWidth + gap) * (index % 4), tween(360), label = "tile-column")
            val y by animateDpAsState(rowTop(row) + if (isRevealed) titleHeight else 0.dp, tween(360), label = "tile-row")
            val wordHeight by animateDpAsState(if (isRevealed) tileHeight - titleHeight else tileHeight,
                tween(360), label = "tile-height")
            val color by animateColorAsState(when {
                tile / 4 in solved -> colors.solved
                isRevealed -> colors.revealed
                isSelected -> colors.selected
                else -> colors.tile
            }, tween(220), label = "tile-color")
            Surface(onClick = { onTile(tile) }, enabled = isRevealed || active,
                color = color, contentColor = colors.text, shape = MaterialTheme.shapes.small,
                border = if (isSelected) BorderStroke(2.dp, colors.selectionOutline) else null,
                modifier = Modifier.zIndex(if (isRevealed) 1f else 0f).offset { IntOffset(x.roundToPx(), y.roundToPx()) }
                    .width(tileWidth).height(wordHeight)
                    .semantics { this.selected = isSelected }) {
                Box(Modifier.padding(horizontal = 4.dp), contentAlignment = Alignment.Center) {
                    BasicText(groups[tile / 4].words[tile % 4], autoSize = TileTextSize, maxLines = 1, softWrap = false,
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = colors.text, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center,
                            lineHeight = TextUnit.Unspecified,
                            textDecoration = if (isRevealed) TextDecoration.Underline else TextDecoration.None,
                        ))
                }
            }
        }
    }
}
