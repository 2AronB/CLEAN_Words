package dev.clean.words.games.wordsteps

import dev.clean.words.generators.wordish.WordishGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WordStepsGeneratorTest {
    private val generator = WordStepsGenerator()

    @Test fun reproducibleStartsUseUnorderedNoveltyAndVerifyExactParIndependently() {
        val first = generator.generate(0L) as WordStepsGenerationResult.Ready
        assertEquals(first, generator.generate(0L))
        val (start, target) = listOf("start", "target").map(first.puzzle.data::getValue)
        val reversed = first.puzzle.copy(data = first.puzzle.data + mapOf("start" to target, "target" to start))
        assertEquals(first.signature, WordStepsGenerator.signature(reversed))

        val recent = linkedSetOf(first.signature)
        val lengths = mutableSetOf<Int>()
        repeat(120) { index ->
            val (puzzle, signature) = generator.generate(index.toLong(), recent) as WordStepsGenerationResult.Ready
            assertTrue(recent.add(signature))
            assertTrue(WordStepsRules.validate(puzzle).isEmpty())
            val par = puzzle.data.getValue("par").toInt()
            lengths.add(par)
            assertEquals(par, independentDistance(puzzle.data.getValue("start"), puzzle.data.getValue("target")))
            assertEquals(par + 1, requireNotNull(WordStepsRules.shortestRoute(puzzle)).size)
        }
        assertEquals(setOf(4, 5), lengths)
    }

    @Test fun searchHonorsCancellationBeforeAndDuringGeneration() {
        assertEquals(WordStepsGenerationResult.Cancelled, generator.generate(1L) { true })
        var checks = 0
        assertEquals(WordStepsGenerationResult.Cancelled, generator.generate(1L) { ++checks >= 3 })
    }

    private val words = WordishGenerator.bundledSource().words.toSet()

    /** Construct neighbors by substitution independently from the generator's wildcard index. */
    private fun independentDistance(start: String, target: String): Int? {
        var frontier = listOf(start)
        val seen = mutableSetOf(start)
        for (distance in 0..5) {
            if (target in frontier) return distance
            frontier = buildList {
                frontier.forEach { word ->
                    for (column in word.indices) for (letter in 'A'..'Z') {
                        val next = word.replaceRange(column, column + 1, letter.toString())
                        if (next in words && seen.add(next)) add(next)
                    }
                }
            }
        }
        return null
    }
}
