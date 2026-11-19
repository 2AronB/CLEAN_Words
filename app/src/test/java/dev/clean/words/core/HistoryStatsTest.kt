package dev.clean.words.core

import java.time.LocalDate
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Test

class HistoryStatsTest {
    @Test fun wordishCountsWinsAndPlotsRollingAveragesAtPuzzleDates() {
        val library = Library(listOf(
            attempt("wordish", 2, 2), attempt("wordish", 1, 6),
            attempt("wordish", 4, 4), attempt("wordish", 3, 6, status = PlayStatus.FAILED),
            attempt("wordish", 5, 1, mode = PuzzleMode.EXTRA),
        ))
        val stats = HistoryStats.from(library, "wordish", PuzzleMode.DAILY, ZoneOffset.UTC)
        val trends = stats.trends as GameTrends.Wordish
        assertEquals(4, stats.finished)
        assertEquals(listOf(0, 1, 0, 1, 0, 1), trends.guesses)
        assertEquals(listOf(1, 2, 4), trends.averages.map { it.date.dayOfMonth })
        assertEquals(listOf(6f, 4f, 4f), trends.averages.map { it.guesses })
    }

    @Test fun crosswordCountsLegacyOutcomesAndWeightsOnlyFullyTrackedSolves() {
        val library = Library(listOf(
            attempt("crossword", 1, 20, 20),
            attempt("crossword", 2, 20, 20, typed = 30, assisted = true),
            attempt("crossword", 3, 30, 30, typed = 30),
            attempt("crossword", 4, null, 20, status = PlayStatus.IN_PROGRESS, typed = 5),
        ))
        val stats = HistoryStats.from(library, "crossword", PuzzleMode.DAILY, ZoneOffset.UTC)
        assertEquals(4, stats.started)
        assertEquals(3, stats.solved)
        assertEquals(GameTrends.Crossword(checkedSolves = 1, trackedSolves = 2, typedPercent = 120.0), stats.trends)
    }

    private fun attempt(gameId: String, day: Int, score: Int?, maxScore: Int? = null,
        status: PlayStatus = PlayStatus.COMPLETED, mode: PuzzleMode = PuzzleMode.DAILY,
        typed: Int? = null, assisted: Boolean = false): Attempt {
        val date = LocalDate.of(2026, 11, day).toString()
        val time = "${date}T12:00:00Z"
        return Attempt("$gameId-$day", gameId, mode, date.takeIf { mode == PuzzleMode.DAILY },
            PuzzleRecord("fixture", title = "Fixture", data = emptyMap()),
            state = typed?.let { mapOf("lettersTyped" to it.toString()) }.orEmpty(),
            startedAt = time, updatedAt = time,
            result = GameResult(status, score = score, maxScore = maxScore, assisted = assisted))
    }
}
