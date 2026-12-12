package dev.clean.words.games.strands

import dev.clean.words.core.GameResult
import dev.clean.words.core.PlayStatus
import dev.clean.words.core.PuzzleRecord
import dev.clean.words.core.SensitiveWords
import java.util.Locale
import kotlin.math.abs

data class StrandAnswer(val word: String, val path: List<Int>)

enum class StrandCompletionCheck { SOLVABLE, BLOCKED, LIMIT_REACHED }

data class StrandsPuzzle(
    val rows: Int,
    val columns: Int,
    val letters: String,
    val clue: String,
    val spangram: String,
    val answers: List<StrandAnswer>,
) {
    fun snapshot(id: String): PuzzleRecord = PuzzleRecord(id, title = clue, data = mapOf(
        "rows" to rows.toString(), "columns" to columns.toString(),
        "letters" to letters, "clue" to clue, "spangram" to spangram,
        "answers" to answers.joinToString("|") { "${it.word}:${it.path.joinToString(",")}" },
    ))

    companion object {
        fun from(record: PuzzleRecord): StrandsPuzzle = StrandsPuzzle(
            rows = record.data["rows"]?.toIntOrNull() ?: 0,
            columns = record.data["columns"]?.toIntOrNull() ?: 0,
            letters = record.data["letters"].orEmpty(),
            clue = record.data["clue"].orEmpty(),
            spangram = record.data["spangram"].orEmpty(),
            answers = decodePaths(record.data["answers"].orEmpty()),
        )
    }
}

data class StrandsState(
    val found: List<StrandAnswer> = emptyList(),
    val selected: List<Int> = emptyList(),
    val message: String = "",
    val bonusWords: Set<String> = emptySet(),
    val hintsUsed: Int = 0,
    val hint: StrandAnswer? = null,
    val hintPathShown: Boolean = false,
) {
    fun toMap(): Map<String, String> = buildMap {
        put("found", found.joinToString("|") { it.encode() })
        put("selected", selected.joinToString(","))
        put("message", message)
        if (bonusWords.isNotEmpty()) put("bonusWords", bonusWords.sorted().joinToString(","))
        if (hintsUsed > 0) put("hintsUsed", hintsUsed.toString())
        hint?.let { put("hint", it.encode()) }
        if (hintPathShown) put("hintPathShown", "true")
    }

    companion object {
        fun from(state: Map<String, String>) = StrandsState(
            found = decodePaths(state["found"].orEmpty()),
            selected = decodeIndices(state["selected"].orEmpty()),
            message = state["message"].orEmpty(),
            bonusWords = state["bonusWords"].orEmpty().split(',').filter(::isBonusWordForm).toSet(),
            hintsUsed = state["hintsUsed"]?.toIntOrNull()?.coerceAtLeast(0) ?: 0,
            hint = decodePaths(state["hint"].orEmpty()).singleOrNull(),
            hintPathShown = state["hintPathShown"] == "true",
        )
    }
}

private fun StrandAnswer.encode() = "$word:${path.joinToString(",")}"
private fun isBonusWordForm(word: String) = word.length in 4..100 && word.all { it in 'A'..'Z' }

private fun decodeIndices(text: String): List<Int> {
    if (text.isBlank()) return emptyList()
    val fields = text.split(',')
    return fields.map { it.toIntOrNull() ?: return emptyList() }
}

private fun decodePaths(text: String): List<StrandAnswer> =
    if (text.isBlank()) emptyList() else text.split('|').mapNotNull { field ->
        val parts = field.split(':', limit = 2)
        if (parts.size != 2 || parts[0].isBlank()) null
        else decodeIndices(parts[1]).takeIf { it.isNotEmpty() }?.let { StrandAnswer(parts[0], it) }
    }

/** Pure rules. Board coordinates are flattened row-major positions. */
object StrandsRules {
    const val hintCost = 10

    fun readDictionary(text: String): Set<String> = text.lineSequence()
        .map { it.trim().uppercase(Locale.ROOT) }.filter(::isBonusWordForm).toSet()

    fun hintPoints(state: StrandsState): Int =
        (state.bonusWords.sumOf { it.length.toLong() - 3 } - hintCost.toLong() * state.hintsUsed)
            .coerceIn(0, Int.MAX_VALUE.toLong()).toInt()

    fun visibleHint(puzzle: StrandsPuzzle, state: StrandsState): StrandAnswer? = state.hint?.takeIf { hint ->
        state.hintsUsed > 0 && puzzle.answers.any { it.word == hint.word } &&
            state.found.none { it.word == hint.word || it.path.any(hint.path::contains) } &&
            legalPath(puzzle, hint.path) && spelling(puzzle, hint.path) == hint.word &&
            (hint.word != puzzle.spangram || spans(puzzle, hint.path))
    }

    fun useHint(puzzle: StrandsPuzzle, state: StrandsState): StrandsState {
        if (hintPoints(state) < hintCost || result(puzzle, state).status == PlayStatus.COMPLETED) return state
        val current = visibleHint(puzzle, state)
        if (current != null && state.hintPathShown) return state
        val hint = current ?: completion(puzzle, state.found).paths.firstOrNull()
            ?: return state.copy(message = "Couldn't find a hint for this route. Your points are safe.")
        return state.copy(hintsUsed = state.hintsUsed + 1, hint = hint, hintPathShown = current != null,
            message = if (current == null) "Hint letters highlighted." else "Hint path shown.")
    }

    fun adjacent(a: Int, b: Int, columns: Int): Boolean {
        if (columns <= 0 || a == b || a < 0 || b < 0) return false
        return abs(a / columns - b / columns) <= 1 && abs(a % columns - b % columns) <= 1
    }

    fun legalPath(puzzle: StrandsPuzzle, path: List<Int>): Boolean =
        puzzle.rows > 0 && puzzle.columns > 0 && path.isNotEmpty() && path.all { it in puzzle.letters.indices } &&
            path.toSet().size == path.size && path.zipWithNext().all { adjacent(it.first, it.second, puzzle.columns) }

    fun spelling(puzzle: StrandsPuzzle, path: List<Int>): String =
        if (path.all { it in puzzle.letters.indices }) path.map { puzzle.letters[it] }.joinToString("") else ""

    fun spans(puzzle: StrandsPuzzle, path: List<Int>): Boolean {
        if (!legalPath(puzzle, path)) return false
        return (path.any { it / puzzle.columns == 0 } && path.any { it / puzzle.columns == puzzle.rows - 1 }) ||
            (path.any { it % puzzle.columns == 0 } && path.any { it % puzzle.columns == puzzle.columns - 1 })
    }

    fun validFound(puzzle: StrandsPuzzle, state: StrandsState): Boolean {
        val indices = state.found.flatMap { it.path }
        return state.found.map { it.word }.distinct().size == state.found.size &&
            indices.distinct().size == indices.size && state.found.all { answer ->
                puzzle.answers.any { it.word == answer.word } && legalPath(puzzle, answer.path) &&
                    spelling(puzzle, answer.path) == answer.word &&
                    (answer.word != puzzle.spangram || spans(puzzle, answer.path))
            }
    }

    fun tap(puzzle: StrandsPuzzle, state: StrandsState, index: Int): StrandsState {
        if (index !in puzzle.letters.indices || result(puzzle, state).status == PlayStatus.COMPLETED) return state
        if (state.found.any { index in it.path }) return state.copy(message = "That letter is in a found word. Undo the last word to change its route.")
        val previous = state.selected.indexOf(index)
        if (previous >= 0) {
            val keep = if (previous == state.selected.lastIndex) previous else previous + 1
            return state.copy(selected = state.selected.take(keep), message = "")
        }
        if (state.selected.isNotEmpty() && !adjacent(state.selected.last(), index, puzzle.columns))
            return state.copy(message = "Choose a neighboring letter, including diagonals.")
        return state.copy(selected = state.selected + index, message = "")
    }

    fun submit(puzzle: StrandsPuzzle, state: StrandsState, dictionary: Set<String>? = null): StrandsState {
        if (result(puzzle, state).status == PlayStatus.COMPLETED) return state
        if (!validFound(puzzle, state)) return state.copy(message = "Saved paths are not valid for this puzzle. Your data has not been changed.")
        if (!legalPath(puzzle, state.selected)) return state.copy(message = "Choose a connected path without reusing a letter.")
        val word = spelling(puzzle, state.selected)
        if (state.found.any { it.word == word }) return state.copy(message = "You already found $word.")
        if (state.found.any { found -> found.path.any { it in state.selected } })
            return state.copy(message = "Found words cannot share letters. Clear this path and try another route.")
        if (puzzle.answers.none { it.word == word }) {
            if (word.length < 4) return state.copy(message = "Use at least four letters.")
            if (word in state.bonusWords) return state.copy(message = "Already tried $word.")
            if (dictionary == null) return state.copy(message = "Bonus word list unavailable.")
            if (word !in dictionary) return state.copy(message = "$word isn't in the word list.")
            // Accepted, but a tagged word never earns hint points. Saved bonus words keep their credit.
            if (SensitiveWords.isTagged(word))
                return state.copy(selected = emptyList(), message = "$word is accepted but doesn't earn hint points.")
            return state.copy(bonusWords = state.bonusWords + word, selected = emptyList(),
                message = "$word · +${word.length - 3} hint points")
        }
        if (word == puzzle.spangram && !spans(puzzle, state.selected))
            return state.copy(message = "The spanning answer must connect opposite edges. Try another route.")
        val found = state.found + StrandAnswer(word, state.selected)
        val completion = completion(puzzle, found)
        when (completion.status) {
            StrandCompletionCheck.BLOCKED -> return state.copy(message =
                "$word is a theme word, but this route blocks the remaining words. Try another route; nothing was lost.")
            StrandCompletionCheck.LIMIT_REACHED -> return state.copy(message =
                "This route needs more checking than this board allows. Try another route; your found words are unchanged.")
            StrandCompletionCheck.SOLVABLE -> Unit
        }
        val hint = visibleHint(puzzle, state)?.let { previous -> completion.paths.firstOrNull { it.word == previous.word } }
        val next = state.copy(found = found, selected = emptyList(), hint = hint,
            hintPathShown = hint != null && state.hintPathShown)
        return next.copy(message = if (result(puzzle, next).status == PlayStatus.COMPLETED) "Every letter connected. Puzzle complete!"
            else if (word == puzzle.spangram) "Spanning answer found: $word" else "Theme word found: $word")
    }

    /** Verify a covering solution with all accepted routes fixed, not just their spellings.
     * Authored paths are tried first; bounded search handles genuinely valid alternate routes.
     * Exhaustion is distinct from an impossible route, and never commits an unchecked move.
     */
    fun completionCheck(
        puzzle: StrandsPuzzle,
        found: List<StrandAnswer>,
        maximumSteps: Int = 100_000,
    ): StrandCompletionCheck = completion(puzzle, found, maximumSteps).status

    private data class Completion(val status: StrandCompletionCheck, val paths: List<StrandAnswer> = emptyList())

    private fun completion(puzzle: StrandsPuzzle, found: List<StrandAnswer>, maximumSteps: Int = 100_000): Completion {
        if (validate(puzzle).isNotEmpty()) return Completion(StrandCompletionCheck.BLOCKED)
        if (!validFound(puzzle, StrandsState(found = found))) return Completion(StrandCompletionCheck.BLOCKED)
        if (puzzle.rows * puzzle.columns != puzzle.letters.length || puzzle.letters.length > 100)
            return Completion(StrandCompletionCheck.BLOCKED)
        val occupied = BooleanArray(puzzle.letters.length)
        found.forEach { answer -> answer.path.forEach { occupied[it] = true } }
        val remaining = puzzle.answers.filter { answer -> found.none { it.word == answer.word } }
        if (remaining.isEmpty()) return Completion(if (occupied.all { it }) StrandCompletionCheck.SOLVABLE else StrandCompletionCheck.BLOCKED)
        // The supplied proof of cover is a cheap completion witness for the usual route.
        if (remaining.all { answer -> answer.path.none { occupied[it] } }) return Completion(StrandCompletionCheck.SOLVABLE, remaining)
        if (maximumSteps <= 0) return Completion(StrandCompletionCheck.LIMIT_REACHED)
        var steps = 0
        var exhausted = false
        val neighbors = puzzle.letters.indices.map { cell ->
            puzzle.letters.indices.filter { adjacent(cell, it, puzzle.columns) }
        }
        val failed = mutableSetOf<String>()
        val witness = mutableListOf<StrandAnswer>()

        fun solve(words: List<StrandAnswer>): Boolean {
            if (++steps > maximumSteps) { exhausted = true; return false }
            if (words.isEmpty()) return occupied.all { it }
            val key = words.map { it.word }.sorted().joinToString("|") + ":" +
                occupied.indices.filter { occupied[it] }.joinToString(",")
            if (key in failed) return false
            val answer = words.minWithOrNull(compareBy<StrandAnswer> { candidate ->
                puzzle.letters.indices.count { !occupied[it] && puzzle.letters[it] == candidate.word.first() }
            }.thenByDescending { it.word.length }) ?: return false
            val rest = words.filter { it.word != answer.word }
            val path = ArrayList<Int>(answer.word.length)

            fun visit(cell: Int, at: Int): Boolean {
                if (++steps > maximumSteps) { exhausted = true; return false }
                if (occupied[cell] || puzzle.letters[cell] != answer.word[at]) return false
                occupied[cell] = true; path.add(cell)
                val solved = if (at == answer.word.lastIndex) {
                    (answer.word != puzzle.spangram || spans(puzzle, path)) && solve(rest)
                } else neighbors[cell].any { next -> !exhausted && visit(next, at + 1) }
                if (solved && at == answer.word.lastIndex) witness.add(StrandAnswer(answer.word, path.toList()))
                path.removeAt(path.lastIndex); occupied[cell] = false
                return solved
            }

            // Try the original route first whenever it remains available.
            if (answer.path.none { occupied[it] }) {
                answer.path.forEach { occupied[it] = true }
                val solved = solve(rest)
                answer.path.forEach { occupied[it] = false }
                if (solved) {
                    witness.add(answer)
                    return true
                }
            }
            for (start in puzzle.letters.indices) {
                if (!exhausted && visit(start, 0)) return true
                if (exhausted) return false
            }
            failed += key
            return false
        }

        return if (solve(remaining)) Completion(StrandCompletionCheck.SOLVABLE, witness.sortedBy { remaining.indexOfFirst { original -> original.word == it.word } })
        else Completion(if (exhausted) StrandCompletionCheck.LIMIT_REACHED else StrandCompletionCheck.BLOCKED)
    }

    fun clear(state: StrandsState): StrandsState = state.copy(selected = emptyList(), message = "")

    fun delete(state: StrandsState): StrandsState = state.copy(selected = state.selected.dropLast(1), message = "")

    fun undo(state: StrandsState): StrandsState = if (state.found.isEmpty()) state.copy(selected = emptyList(), message = "")
        else state.copy(found = state.found.dropLast(1), selected = emptyList(), message = "Last word returned to the board. Try a different route.")

    fun result(puzzle: StrandsPuzzle, state: StrandsState): GameResult {
        val valid = validFound(puzzle, state)
        val covered = state.found.flatMap { it.path }.toSet()
        val complete = valid && puzzle.answers.isNotEmpty() && state.found.size == puzzle.answers.size &&
            covered.size == puzzle.letters.length
        return GameResult(
            status = if (complete) PlayStatus.COMPLETED else PlayStatus.IN_PROGRESS,
            summary = if (complete) "All ${puzzle.answers.size} theme words found" else "${if (valid) state.found.size else 0} of ${puzzle.answers.size} theme words",
            score = if (valid) state.found.size else 0, maxScore = puzzle.answers.size, assisted = state.hintsUsed > 0,
        )
    }

    fun validate(puzzle: StrandsPuzzle): List<String> = buildList {
        if (puzzle.rows !in 3..10 || puzzle.columns !in 3..10) add("Board dimensions must be between 3 and 10")
        if (puzzle.rows * puzzle.columns != puzzle.letters.length) add("Board length differs from dimensions")
        if (!puzzle.letters.all { it in 'A'..'Z' }) add("Board requires uppercase English letters")
        if (puzzle.clue.isBlank()) add("Missing theme clue")
        if (puzzle.answers.size < 3) add("At least three themed answers required")
        if (puzzle.answers.map { it.word }.distinct().size != puzzle.answers.size) add("Duplicate answer")
        if (puzzle.answers.any { it.word.length < 4 || !it.word.all { letter -> letter in 'A'..'Z' } }) add("Answers must be uppercase words of four or more letters")
        puzzle.answers.forEach { answer ->
            if (!legalPath(puzzle, answer.path)) add("Illegal path: ${answer.word}")
            if (spelling(puzzle, answer.path) != answer.word) add("Path does not spell ${answer.word}")
        }
        if (puzzle.answers.count { it.word == puzzle.spangram } != 1) add("Exactly one spanning answer required")
        else if (!spans(puzzle, puzzle.answers.first { it.word == puzzle.spangram }.path)) add("Spanning answer does not touch opposite edges")
        val all = puzzle.answers.flatMap { it.path }
        if (all.distinct().size != all.size || all.toSet() != puzzle.letters.indices.toSet()) add("Answer paths must partition every board cell")
    }
}
