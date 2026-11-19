package dev.clean.words.generators.strands

import dev.clean.words.core.PuzzleRecord
import dev.clean.words.games.strands.StrandAnswer
import dev.clean.words.games.strands.StrandsPuzzle
import dev.clean.words.games.strands.StrandsRules
import java.security.MessageDigest
import java.util.Random
import kotlin.math.abs
import kotlin.random.asKotlinRandom

private const val DEFAULT_STEPS = 20_000
private const val ROWS = 8
private const val COLUMNS = 6

data class StrandsProfile(val maximumSteps: Int = DEFAULT_STEPS) {
    init { require(maximumSteps in 0..DEFAULT_STEPS) }
}

sealed interface StrandsGenerationResult {
    data class Success(val puzzle: PuzzleRecord, val signature: String, val searchSteps: Int) : StrandsGenerationResult
    data object Cancelled : StrandsGenerationResult
    data object Exhausted : StrandsGenerationResult
    data class SearchLimit(val searchSteps: Int) : StrandsGenerationResult
}

/** Selects related words and builds a full-cover, diagonally connected layout entirely offline. */
class StrandsGenerator(private val profile: StrandsProfile = StrandsProfile()) {
    companion object {
        const val version = "strands-layout-v2"
        const val selectionPolicy = "semantic-set-random-connected-route-v1"
        private val bankHash by lazy { strandsSha256(StrandsThemes.entries.joinToString("\n") { theme ->
            listOf(theme.id, theme.clue, theme.explanation, theme.spanningAnswer,
                theme.slots.joinToString("/") { it.joinToString(",") }).joinToString("|")
        }) }
        val runtimePolicy: String get() = "$version|$selectionPolicy|${StrandsThemes.version}|$bankHash|${ROWS}x$COLUMNS|$DEFAULT_STEPS"

        /** Placement, clue copy and saved revision cannot disguise a repeated answer set. */
        fun semanticSignature(puzzle: PuzzleRecord): String? {
            val words = StrandsPuzzle.from(puzzle).answers.map { it.word }
            return words.takeIf { it.size >= 3 && it.distinct().size == it.size }?.let(::answerSignature)
        }

        private fun answerSignature(words: List<String>) = "strands:words:${words.sorted().joinToString(",")}"
    }

    private data class Candidate(val theme: StrandsTheme, val words: List<String>) {
        val signature = answerSignature(words)
    }

    private val candidates = StrandsThemes.entries.flatMap { theme ->
        theme.slots.fold(listOf(listOf(theme.spanningAnswer))) { partials, slot ->
            partials.flatMap { words -> slot.map { word -> words + word } }
        }.map { words ->
            check(words.distinct().size == words.size && words.all { word ->
                word.length in 4..10 && word.all { it in 'A'..'Z' }
            })
            check(words.first().length >= COLUMNS && words.sumOf(String::length) == ROWS * COLUMNS)
            Candidate(theme, words)
        }
    }.also { all -> check(all.map { it.signature }.distinct().size == all.size) }

    fun generate(seed: Long, recentSignatures: Set<String> = emptySet(),
        cancelled: () -> Boolean = { false }): StrandsGenerationResult {
        if (cancelled()) return StrandsGenerationResult.Cancelled
        val fresh = candidates.filter { it.signature !in recentSignatures }
        if (fresh.isEmpty()) return StrandsGenerationResult.Exhausted
        val random = Random(seed)
        val candidate = fresh[random.nextInt(fresh.size)]
        // The first segment is the spanning answer. Shuffle the other placements.
        val words = candidate.words.take(1) + candidate.words.drop(1).shuffled(random.asKotlinRandom())
        val search = RouteSearch(ROWS, COLUMNS, words.map(String::length), random, profile.maximumSteps, cancelled)
        val route = search.find()
        if (search.wasCancelled || cancelled()) return StrandsGenerationResult.Cancelled
        if (route == null) return StrandsGenerationResult.SearchLimit(search.steps)

        val letters = CharArray(route.size)
        var offset = 0
        val answers = words.map { word ->
            val path = route.slice(offset until offset + word.length)
            path.forEachIndexed { index, cell -> letters[cell] = word[index] }
            offset += word.length
            StrandAnswer(word, path)
        }
        val theme = candidate.theme
        val board = StrandsPuzzle(ROWS, COLUMNS, letters.concatToString(), theme.clue, theme.spanningAnswer, answers)
        check(StrandsRules.validate(board).isEmpty()) { "Generated Stranded board failed validation" }
        val id = strandsSha256("$runtimePolicy|${profile.maximumSteps}|$seed|${candidate.signature}|${board.letters}")
        val frozen = board.snapshot("strands-generated-$id")
        return StrandsGenerationResult.Success(frozen.copy(data = frozen.data + mapOf(
            "generator" to version, "selectionPolicy" to selectionPolicy, "sourceVersion" to StrandsThemes.version,
            "profile" to "${ROWS}x$COLUMNS|${profile.maximumSteps}",
            "sourceSha256" to bankHash, "themeId" to theme.id, "themeExplanation" to theme.explanation,
            "review" to "original editorial draft; player review pending", "contentSignature" to candidate.signature,
        )), candidate.signature, search.steps)
    }
}

private class RouteSearch(
    private val rows: Int,
    private val columns: Int,
    private val lengths: List<Int>,
    private val random: Random,
    private val limit: Int,
    private val cancelled: () -> Boolean,
) {
    private val cells = rows * columns
    private val full = (1L shl cells) - 1L
    private val route = IntArray(cells)
    private val neighbors = Array(cells) { cell ->
        (0 until cells).filter { StrandsRules.adjacent(cell, it, columns) }.toIntArray()
    }
    private val neighborMasks = LongArray(cells) { cell -> neighbors[cell].fold(0L) { mask, next -> mask or (1L shl next) } }
    private var attemptLimit = 0
    var steps = 0
        private set
    var wasCancelled = false
        private set

    fun find(): IntArray? {
        val starts = (0 until cells).filter { edges(it) != 0 }
        while (steps < limit && !wasCancelled) {
            // Restart from another edge before an unlucky partial route can spend the whole budget.
            attemptLimit = minOf(steps + 400, limit)
            if (search(starts[random.nextInt(starts.size)], 0, full, 0)) return route
        }
        return null
    }

    private fun search(cell: Int, at: Int, open: Long, spanEdges: Int): Boolean {
        if (steps >= attemptLimit || wasCancelled) return false
        if (cancelled()) { wasCancelled = true; return false }
        steps++
        route[at] = cell
        val remaining = open xor (1L shl cell)
        val touched = if (at < lengths.first()) spanEdges or edges(cell) else spanEdges
        if (at < lengths.first()) {
            val remainingSpan = lengths.first() - 1 - at
            val row = cell / columns
            val column = cell % columns
            val vertical = edgeDistance(touched and 3, row, rows - 1)
            val horizontal = edgeDistance(touched shr 2, column, columns - 1)
            if (minOf(vertical, horizontal) > remainingSpan) return false
        }
        if (remaining == 0L) return hasVariedPaths()
        if (!connected(remaining)) return false

        val choices = neighbors[cell].filter { remaining and (1L shl it) != 0L }.shuffled(random.asKotlinRandom())
        // Once the span is placed, visit the most constrained open cells first.
        val ordered = if (at >= lengths.first() - 1) choices.sortedBy { (neighborMasks[it] and remaining).countOneBits() } else choices
        return ordered.any { search(it, at + 1, remaining, touched) }
    }

    private fun connected(open: Long): Boolean {
        var unseen = open
        var frontier = open.takeLowestOneBit()
        while (frontier != 0L) {
            val cell = frontier.countTrailingZeroBits()
            val bit = 1L shl cell
            unseen = unseen xor bit
            frontier = (frontier xor bit) or (neighborMasks[cell] and unseen)
        }
        return unseen == 0L
    }

    private fun edges(cell: Int): Int {
        val row = cell / columns
        val column = cell % columns
        return (if (row == 0) 1 else if (row == rows - 1) 2 else 0) or
            (if (column == 0) 4 else if (column == columns - 1) 8 else 0)
    }

    private fun edgeDistance(touched: Int, position: Int, last: Int): Int = when (touched) {
        0 -> last + minOf(position, last - position)
        1 -> last - position
        2 -> position
        else -> 0
    }

    private fun hasVariedPaths(): Boolean {
        var offset = 0
        var diagonal = false
        var turningWords = 0
        for (length in lengths) {
            var previousDirection = 0
            var turns = false
            for (index in offset + 1 until offset + length) {
                val direction = route[index] - route[index - 1]
                if (abs(direction) == columns + 1 || abs(direction) == columns - 1) diagonal = true
                if (previousDirection != 0 && direction != previousDirection) turns = true
                previousDirection = direction
            }
            if (turns) turningWords++
            offset += length
        }
        return diagonal && turningWords >= 2
    }
}

private fun strandsSha256(text: String): String = MessageDigest.getInstance("SHA-256")
    .digest(text.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }
