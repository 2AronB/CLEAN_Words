package dev.clean.words.games.wordish

import dev.clean.words.core.GameResult
import dev.clean.words.core.PlayStatus
import dev.clean.words.core.PuzzleRecord

enum class LetterFeedback(val meaning: String) {
    CORRECT("correct place"), ELSEWHERE("elsewhere"), ABSENT("absent")
}

enum class DraftWarning(val meaning: String) {
    WRONG_POSITION("In the word, but not in this position"), NOT_IN_WORD("Not in the word")
}

object WordishRules {
    const val attempts = 6
    private val columns = 0 until 5
    private const val blank = '_'

    fun answer(puzzle: PuzzleRecord) = puzzle.data["answer"].orEmpty()
    fun guesses(state: Map<String, String>): List<String> = state["guesses"].orEmpty().split(',').filter { it.matches(Regex("[A-Z]{5}")) }.take(attempts)
    fun draft(state: Map<String, String>) = typedCells(state).filter { it != blank }
    fun isAccepted(word: String) = word in WordishDictionary.words

    // Old drafts are a prefix. An underscore records a hole created by typing around a lock.
    private fun typedCells(state: Map<String, String>) = state["draft"].orEmpty()
        .filter { it in 'A'..'Z' || it == blank }.take(5).padEnd(5, blank)

    private fun confirmedLetter(puzzle: PuzzleRecord, guesses: List<String>, column: Int): Char? {
        val letter = answer(puzzle).getOrNull(column) ?: return null
        return letter.takeIf { guesses.any { guess -> guess[column] == letter } }
    }

    fun lockedLetters(puzzle: PuzzleRecord, state: Map<String, String>): Map<Int, Char> {
        val guesses = guesses(state)
        return state["locks"].orEmpty().mapNotNull { it.digitToIntOrNull() }.distinct()
            .filter { it in columns }.mapNotNull { column ->
                confirmedLetter(puzzle, guesses, column)?.let { column to it }
            }.toMap()
    }

    fun draftCells(puzzle: PuzzleRecord, state: Map<String, String>): String {
        val locks = lockedLetters(puzzle, state)
        return typedCells(state).mapIndexed { column, letter -> locks[column] ?: letter }.joinToString("")
    }

    fun hasEditableLetters(puzzle: PuzzleRecord, state: Map<String, String>): Boolean {
        val locks = lockedLetters(puzzle, state)
        return typedCells(state).withIndex().any { it.value != blank && it.index !in locks }
    }

    fun toggleLock(puzzle: PuzzleRecord, state: Map<String, String>, column: Int): Map<String, String> {
        if (column !in columns || result(puzzle, state).status != PlayStatus.IN_PROGRESS ||
            confirmedLetter(puzzle, guesses(state), column) == null) return state
        val locks = lockedLetters(puzzle, state).keys
        val next = if (column in locks) locks - column else locks + column
        return state + mapOf("locks" to next.sorted().joinToString(""), "message" to "")
    }

    fun keyboardFeedback(puzzle: PuzzleRecord, state: Map<String, String>): Map<Char, LetterFeedback> {
        val evidence = mutableMapOf<Char, LetterFeedback>()
        fun strength(value: LetterFeedback) = when (value) {
            LetterFeedback.CORRECT -> 3; LetterFeedback.ELSEWHERE -> 2; LetterFeedback.ABSENT -> 1
        }
        guesses(state).forEach { guess ->
            feedback(answer(puzzle), guess).forEachIndexed { index, mark ->
                val old = evidence[guess[index]]
                if (old == null || strength(mark) > strength(old)) evidence[guess[index]] = mark
            }
        }
        return evidence
    }

    fun draftWarnings(puzzle: PuzzleRecord, state: Map<String, String>): List<DraftWarning?> {
        val history = guesses(state).map { guess -> guess to feedback(answer(puzzle), guess) }
        val knownPresent = history.flatMap { (guess, marks) ->
            columns.filter { marks[it] != LetterFeedback.ABSENT }.map { guess[it] }
        }.toSet()
        return draftCells(puzzle, state).mapIndexed { column, letter ->
            when {
                letter == blank -> null
                letter !in knownPresent && history.any { (guess, _) -> letter in guess } -> DraftWarning.NOT_IN_WORD
                letter in knownPresent && history.any { (guess, marks) ->
                    if (marks[column] == LetterFeedback.CORRECT) guess[column] != letter else guess[column] == letter
                } -> DraftWarning.WRONG_POSITION
                else -> null
            }
        }
    }

    fun clear(puzzle: PuzzleRecord, state: Map<String, String>): Map<String, String> {
        if (result(puzzle, state).status != PlayStatus.IN_PROGRESS) return state
        val locks = lockedLetters(puzzle, state)
        return saveDraft(state, typedCells(state).mapIndexed { column, letter ->
            if (column in locks) letter else blank
        }.joinToString(""))
    }

    fun feedback(answer: String, guess: String): List<LetterFeedback> {
        require(answer.length == 5 && guess.length == 5) { "Feedback needs five-letter strings" }
        val result = MutableList(5) { LetterFeedback.ABSENT }
        val counts = mutableMapOf<Char, Int>()
        for (i in 0..4) {
            if (answer[i] == guess[i]) result[i] = LetterFeedback.CORRECT
            else counts[answer[i]] = (counts[answer[i]] ?: 0) + 1
        }
        for (i in 0..4) if (result[i] != LetterFeedback.CORRECT && (counts[guess[i]] ?: 0) > 0) {
            result[i] = LetterFeedback.ELSEWHERE
            counts[guess[i]] = counts.getValue(guess[i]) - 1
        }
        return result
    }

    fun result(puzzle: PuzzleRecord, state: Map<String, String>): GameResult {
        val guesses = guesses(state)
        val won = guesses.indexOf(answer(puzzle))
        return when {
            won >= 0 -> GameResult(PlayStatus.COMPLETED, "Solved in ${won + 1} of 6 guesses", won + 1, attempts)
            guesses.size >= attempts -> GameResult(PlayStatus.FAILED, "Out of guesses. Answer: ${answer(puzzle)}", attempts, attempts)
            else -> GameResult(PlayStatus.IN_PROGRESS, "${guesses.size} of 6 guesses used", guesses.size, attempts)
        }
    }

    fun input(puzzle: PuzzleRecord, state: Map<String, String>, letter: Char): Map<String, String> {
        val upper = letter.uppercaseChar()
        if (result(puzzle, state).status != PlayStatus.IN_PROGRESS || upper !in 'A'..'Z') return state
        val slot = draftCells(puzzle, state).indexOf(blank)
        if (slot < 0) return state
        return saveDraft(state, typedCells(state).replaceRange(slot, slot + 1, upper.toString()))
    }

    fun delete(puzzle: PuzzleRecord, state: Map<String, String>): Map<String, String> {
        if (result(puzzle, state).status != PlayStatus.IN_PROGRESS) return state
        val locks = lockedLetters(puzzle, state)
        val typed = typedCells(state)
        val slot = columns.lastOrNull { typed[it] != blank && it !in locks } ?: return state
        return saveDraft(state, typed.replaceRange(slot, slot + 1, blank.toString()))
    }

    private fun saveDraft(state: Map<String, String>, cells: String): Map<String, String> =
        state + mapOf("draft" to cells.trimEnd(blank), "message" to "")

    fun submit(puzzle: PuzzleRecord, state: Map<String, String>): Map<String, String> {
        if (result(puzzle, state).status != PlayStatus.IN_PROGRESS) return state
        val word = draftCells(puzzle, state)
        if (blank in word) return state + ("message" to "Enter five letters. No guess used.")
        if (!isAccepted(word)) return state + ("message" to "Not in the bundled guess dictionary. No guess used.")
        if (word in guesses(state)) return state + ("message" to "You already guessed $word. No guess used.")
        return state + mapOf("guesses" to (guesses(state) + word).joinToString(","), "draft" to "", "message" to "")
    }

    fun validate(puzzle: PuzzleRecord): List<String> = buildList {
        if (puzzle.id.isBlank()) add("Missing puzzle identity")
        if (!answer(puzzle).matches(Regex("[A-Z]{5}"))) add("Answer must contain five uppercase English letters")
        if (!isAccepted(answer(puzzle))) add("Answer is missing from accepted dictionary")
        if (puzzle.data["dictionary"] != WordishDictionary.version) add("Unrecognized dictionary version")
        if (puzzle.data["origin"].isNullOrBlank()) add("Missing provenance")
    }
}
