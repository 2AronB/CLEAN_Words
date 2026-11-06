package dev.clean.words.core

import dev.clean.words.games.bee.BeeOpening
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

data class ScorePoint(val date: LocalDate, val value: Float, val label: String, val assisted: Boolean = false)

data class HistoryStats(val started: Int, val solved: Int, val finished: Int, val scores: List<ScorePoint>) {
    companion object {
        const val WINDOW = 10

        fun from(library: Library, gameId: String, mode: PuzzleMode, zone: ZoneId): HistoryStats {
            val attempts = library.attempts.filter { it.gameId == gameId && it.mode == mode }
            val scores = attempts.sortedByDescending { Instant.parse(it.startedAt) }.asSequence()
                .mapNotNull { score(it, zone) }.take(WINDOW).toList().asReversed()
            return HistoryStats(attempts.size, attempts.count { it.result.status == PlayStatus.COMPLETED },
                attempts.count { it.result.status != PlayStatus.IN_PROGRESS }, scores)
        }

        private fun score(attempt: Attempt, zone: ZoneId): ScorePoint? {
            val date = attempt.puzzleDate?.let(LocalDate::parse) ?: Instant.parse(attempt.startedAt).atZone(zone).toLocalDate()
            val result = attempt.result
            val value = result.score
            val maximum = result.maxScore
            return when (attempt.gameId) {
                "bee" -> {
                    if (attempt.puzzle.data["scoringVersion"] != BeeOpening.COMMON_SCORING) return null
                    val opening = AttemptPresentation.inspect(attempt).opening?.takeIf { it.recorded } ?: return null
                    ScorePoint(date, opening.percent.toFloat() / 100f, "${opening.percent.stripTrailingZeros().toPlainString()}%")
                }
                "wordish" -> if (result.status == PlayStatus.COMPLETED && value in 1..6)
                    ScorePoint(date, value!! / 6f, "$value guesses") else null
                "connections" -> if (result.status != PlayStatus.IN_PROGRESS && value != null && value in 0..4)
                    ScorePoint(date, value / 4f, "$value/4 groups") else null
                "strands" -> if (value != null && maximum != null && maximum > 0 && value in 0..maximum)
                    ScorePoint(date, value.toFloat() / maximum, "$value/$maximum theme words") else null
                "crossword" -> if (result.status == PlayStatus.COMPLETED && maximum != null && maximum > 0)
                    ScorePoint(date, 1f, "$maximum letters · ${if (result.assisted) "used Check" else "no Check"}", result.assisted) else null
                "wordsteps" -> if (result.status == PlayStatus.COMPLETED && value != null && maximum != null && maximum in 1..value)
                    ScorePoint(date, maximum.toFloat() / value,
                        "$value steps · target $maximum${if (result.assisted) " · used hint" else ""}", result.assisted) else null
                else -> null
            }
        }
    }
}
