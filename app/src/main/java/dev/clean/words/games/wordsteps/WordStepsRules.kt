package dev.clean.words.games.wordsteps

import dev.clean.words.core.GameResult
import dev.clean.words.core.PlayStatus
import dev.clean.words.core.PuzzleRecord
import java.util.Locale

internal val wordStepsStarters = listOf(
    WordStepsBoard("SHIRT", "STONE", 4),
    WordStepsBoard("PLANE", "SCARE", 5),
    WordStepsBoard("CRANE", "TRADE", 4),
    WordStepsBoard("FLAME", "GRAPE", 5),
    WordStepsBoard("DREAM", "GREEN", 5),
    WordStepsBoard("WHITE", "SHARP", 5),
    WordStepsBoard("SCALE", "STORM", 4),
    WordStepsBoard("SHORT", "CHARM", 5),
    WordStepsBoard("BEACH", "WATCH", 5),
    WordStepsBoard("BLACK", "STAGE", 5),
).mapIndexed { index, board -> board.snapshot("wordsteps-original-${index + 1}") }

internal data class WordStepsBoard(val start: String, val target: String, val par: Int) {
    fun snapshot(id: String, seed: Long? = null): PuzzleRecord {
        val fields = mapOf(
            "start" to start, "target" to target, "par" to par.toString(),
            "lexicon" to WordStepsLexicon.VERSION, "sourceSha256" to WordStepsLexicon.SOURCE_HASH,
            "suggestions" to WordStepsLexicon.SUGGESTION_POLICY,
        )
        val generated = if (seed == null) emptyMap() else mapOf(
            "generator" to WordStepsGenerator.VERSION, "seed" to seed.toString(),
        )
        return PuzzleRecord(id, title = "$start to $target", data = fields + generated)
    }

    companion object {
        fun from(puzzle: PuzzleRecord): WordStepsBoard? {
            if (puzzle.revision != 1 || puzzle.data["lexicon"] != WordStepsLexicon.VERSION ||
                puzzle.data["sourceSha256"] != WordStepsLexicon.SOURCE_HASH ||
                puzzle.data["suggestions"] != WordStepsLexicon.SUGGESTION_POLICY) return null
            val start = puzzle.data["start"] ?: return null
            val target = puzzle.data["target"] ?: return null
            val par = puzzle.data["par"]?.toIntOrNull() ?: return null
            val graph = WordStepsLexicon.graph
            return if (par in 4..5 && start != target && graph.index(start) != null && graph.index(target) != null)
                WordStepsBoard(start, target, par) else null
        }
    }
}

object WordStepsRules {
    fun validate(puzzle: PuzzleRecord): List<String> {
        val board = WordStepsBoard.from(puzzle) ?: return listOf("Unsupported Word Steps puzzle")
        val graph = WordStepsLexicon.graph
        val start = checkNotNull(graph.index(board.start))
        val target = checkNotNull(graph.index(board.target))
        val search = checkNotNull(graph.search(start, maxDepth = board.par))
        val suggested = checkNotNull(graph.search(start, maxDepth = board.par, safeSuggestions = true))
        return if (graph.canSuggest(start) && search.distance[target] == board.par &&
            suggested.distance[target] == board.par && suggested.paths[target] >= 2) emptyList()
            else listOf("Word Steps endpoints do not match the saved target")
    }

    fun shortestRoute(puzzle: PuzzleRecord, from: String = puzzle.data["start"].orEmpty()): List<String>? =
        WordStepsBoard.from(puzzle)?.let { WordStepsLexicon.graph.shortestRoute(from, it.target) }

    fun route(puzzle: PuzzleRecord, state: Map<String, String>): List<String> =
        WordStepsBoard.from(puzzle)?.let { readRoute(it, state) }.orEmpty()

    fun replaceLetter(puzzle: PuzzleRecord, state: Map<String, String>, column: Int, letter: Char): Map<String, String> {
        val current = route(puzzle, state).lastOrNull() ?: return state
        if (column !in current.indices || letter !in 'A'..'Z' || current[column] == letter) return state
        val next = submit(puzzle, state, current.replaceRange(column, column + 1, letter.toString()))
        return if (next["route"] == state["route"]) state else next
    }

    fun isDeadEnd(puzzle: PuzzleRecord, state: Map<String, String>): Boolean {
        val board = WordStepsBoard.from(puzzle) ?: return false
        val route = readRoute(board, state) ?: return false
        if (route.size == 1 || route.last() == board.target) return false
        val graph = WordStepsLexicon.graph
        val start = checkNotNull(graph.index(route.last()))
        val target = checkNotNull(graph.index(board.target))
        val search = checkNotNull(graph.search(start, excluded = earlierWords(graph, route)))
        return search.distance[target] == -1
    }

    fun submit(puzzle: PuzzleRecord, state: Map<String, String>, word: String): Map<String, String> {
        val board = WordStepsBoard.from(puzzle) ?: return state
        val route = readRoute(board, state) ?: return state
        if (route.last() == board.target) return state
        val candidate = word.trim().uppercase(Locale.ROOT)
        return when {
            !wordPattern.matches(candidate) -> state + ("message" to "Enter a five-letter word.")
            !oneChange(route.last(), candidate) -> state + ("message" to "Change exactly one letter and leave the others in place.")
            WordStepsLexicon.graph.index(candidate) == null -> state + ("message" to "That word isn't in the Word Steps list.")
            else -> {
                val previous = route.indexOf(candidate)
                val next = if (previous >= 0) route.take(previous + 1) else route + candidate
                saveRoute(state, next)
            }
        }
    }

    fun undo(puzzle: PuzzleRecord, state: Map<String, String>): Map<String, String> {
        val board = WordStepsBoard.from(puzzle) ?: return state
        val route = readRoute(board, state) ?: return state
        return if (route.size > 1 && route.last() != board.target) saveRoute(state, route.dropLast(1)) else state
    }

    fun hint(puzzle: PuzzleRecord, state: Map<String, String>): Map<String, String> {
        val board = WordStepsBoard.from(puzzle) ?: return state
        val route = readRoute(board, state) ?: return state
        if (route.last() == board.target) return state
        val graph = WordStepsLexicon.graph
        val next = (graph.shortestRoute(route.last(), board.target, earlierWords(graph, route))
            ?: graph.shortestRoute(route.last(), board.target))?.getOrNull(1)
            ?: return state + ("message" to "No suggestion from this word. Try undoing a step.")
        return state + mapOf("assisted" to "true", "message" to "Try $next next.")
    }

    fun result(puzzle: PuzzleRecord, state: Map<String, String>): GameResult {
        val board = WordStepsBoard.from(puzzle) ?: return GameResult(summary = "Unsupported Word Steps puzzle")
        val route = readRoute(board, state) ?: return GameResult(summary = "Saved Word Steps route is invalid")
        val steps = route.lastIndex
        val complete = route.last() == board.target
        val count = if (steps == 1) "1 step" else "$steps steps"
        return GameResult(
            status = if (complete) PlayStatus.COMPLETED else PlayStatus.IN_PROGRESS,
            summary = if (complete) "Reached ${board.target} in $count · shortest ${board.par}"
                else "$count · shortest ${board.par}",
            score = steps.takeIf { complete }, maxScore = board.par, assisted = state["assisted"] == "true",
        )
    }

    private fun readRoute(board: WordStepsBoard, state: Map<String, String>): List<String>? {
        val graph = WordStepsLexicon.graph
        val saved = state["route"] ?: return listOf(board.start)
        if (saved.length > graph.words.size * 6) return null
        val route = saved.split(',')
        if (route.first() != board.start || route.size != route.toSet().size ||
            route.any { graph.index(it) == null } ||
            route.zipWithNext().any { (from, to) -> from == board.target || !oneChange(from, to) }) return null
        return route
    }

    private fun saveRoute(state: Map<String, String>, route: List<String>) =
        state + mapOf("route" to route.joinToString(","), "message" to "")

    private fun earlierWords(graph: WordStepsGraph, route: List<String>): Set<Int> =
        route.dropLast(1).mapNotNull(graph::index).toSet()

    private fun oneChange(from: String, to: String) = from.indices.count { from[it] != to[it] } == 1
}
