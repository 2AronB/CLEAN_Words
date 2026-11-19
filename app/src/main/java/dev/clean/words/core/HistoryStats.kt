package dev.clean.words.core

import dev.clean.words.games.connections.ConnectionsRules
import dev.clean.words.games.crossword.CrosswordRules
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

data class ScorePoint(val date: LocalDate, val value: Float, val label: String, val assisted: Boolean = false)
data class DatedAverage(val date: LocalDate, val guesses: Float)

sealed interface GameTrends {
    data class Wordish(val guesses: List<Int>, val averages: List<DatedAverage>) : GameTrends
    data class Connections(val groups: List<Int>, val mistakeFree: Int) : GameTrends
    data class Crossword(val checkedSolves: Int, val trackedSolves: Int, val typedPercent: Double?) : GameTrends
    data class WordSteps(val shortestSolves: Int, val averageExtraSteps: Double?, val hintedSolves: Int) : GameTrends
}

data class HistoryStats(val started: Int, val solved: Int, val finished: Int, val scores: List<ScorePoint>,
    val trends: GameTrends?) {
    companion object {
        const val WINDOW = 10

        fun from(library: Library, gameId: String, mode: PuzzleMode, zone: ZoneId): HistoryStats {
            val attempts = library.attempts.filter { it.gameId == gameId && it.mode == mode }
            val solved = attempts.filter { it.result.status == PlayStatus.COMPLETED }
            val finished = attempts.filter { it.result.status != PlayStatus.IN_PROGRESS }
            val scores = attempts.sortedByDescending { Instant.parse(it.startedAt) }.asSequence()
                .mapNotNull { score(it, zone) }.take(WINDOW).toList().asReversed()
            val trends = when (gameId) {
                "wordish" -> {
                    val wins = solved.filter { it.result.score in 1..6 }
                    val guesses = wins.groupingBy { it.result.score }.eachCount()
                    val days = wins.groupBy { date(it, zone) }.toSortedMap().entries.toList()
                    val averages = (maxOf(0, days.size - WINDOW) until days.size).map { index ->
                        val scoresInWindow = days.subList(maxOf(0, index - 6), index + 1)
                            .flatMap { day -> day.value.mapNotNull { it.result.score } }
                        DatedAverage(days[index].key, scoresInWindow.average().toFloat())
                    }
                    GameTrends.Wordish((1..6).map { guesses[it] ?: 0 }, averages)
                }
                "connections" -> {
                    val groups = finished.groupingBy { it.result.score }.eachCount()
                    GameTrends.Connections((0..4).map { groups[it] ?: 0 }, solved.count { ConnectionsRules.mistakes(it.state).isEmpty() })
                }
                "crossword" -> {
                    val tracked = solved.mapNotNull { attempt ->
                        val squares = attempt.result.maxScore?.takeIf { it > 0 } ?: return@mapNotNull null
                        val typed = CrosswordRules.lettersTyped(attempt.state)?.takeIf { it >= squares } ?: return@mapNotNull null
                        typed to squares
                    }
                    GameTrends.Crossword(solved.count { it.result.assisted }, tracked.size, tracked.takeIf { it.isNotEmpty() }?.let { sample ->
                        100.0 * sample.sumOf { it.first.toDouble() } / sample.sumOf { it.second.toDouble() }
                    })
                }
                "wordsteps" -> {
                    val extras = solved.mapNotNull { attempt ->
                        val steps = attempt.result.score ?: return@mapNotNull null
                        val par = attempt.result.maxScore?.takeIf { it in 1..steps } ?: return@mapNotNull null
                        steps - par
                    }
                    GameTrends.WordSteps(extras.count { it == 0 }, extras.takeIf { it.isNotEmpty() }?.average(), solved.count { it.result.assisted })
                }
                else -> null
            }
            return HistoryStats(attempts.size, solved.size, finished.size, scores, trends)
        }

        private fun date(attempt: Attempt, zone: ZoneId): LocalDate =
            attempt.puzzleDate?.let(LocalDate::parse) ?: Instant.parse(attempt.startedAt).atZone(zone).toLocalDate()

        private fun score(attempt: Attempt, zone: ZoneId): ScorePoint? {
            val date = date(attempt, zone)
            val result = attempt.result
            val value = result.score
            val maximum = result.maxScore
            return when (attempt.gameId) {
                "bee" -> {
                    val progress = AttemptPresentation.inspect(attempt)
                    val opening = progress.opening?.takeIf { progress.commonOpening && it.recorded } ?: return null
                    ScorePoint(date, opening.percent.toFloat() / 100f, "${opening.wholePercent}%")
                }
                "strands" -> if (value != null && maximum != null && maximum > 0 && value in 0..maximum)
                    ScorePoint(date, value.toFloat() / maximum, "$value/$maximum theme words") else null
                "wordsteps" -> if (result.status == PlayStatus.COMPLETED && value != null && maximum != null && maximum in 1..value)
                    ScorePoint(date, maximum.toFloat() / value,
                        "$value steps · target $maximum${if (result.assisted) " · used hint" else ""}", result.assisted) else null
                else -> null
            }
        }
    }
}
