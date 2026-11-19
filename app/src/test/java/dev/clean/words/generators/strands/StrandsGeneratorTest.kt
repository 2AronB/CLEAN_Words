package dev.clean.words.generators.strands

import dev.clean.words.core.PlayStatus
import dev.clean.words.games.strands.StrandsContent
import dev.clean.words.games.strands.StrandsPuzzle
import dev.clean.words.games.strands.StrandsRules
import dev.clean.words.games.strands.StrandsState
import org.junit.Assert.*
import org.junit.Test

class StrandsGeneratorTest {
    private val generator = StrandsGenerator()

    @Test fun equalInputsReproduceFrozenPuzzleAndExclusionIgnoresPresentation() {
        val first = success(74)
        assertEquals(first, success(74))
        val reordered = first.puzzle.copy(id = "different", title = "Different clue", data = first.puzzle.data +
            ("answers" to first.puzzle.data.getValue("answers").split('|').reversed().joinToString("|")))
        assertEquals(first.signature, StrandsGenerator.semanticSignature(reordered))
        val excluded = success(74, setOf(first.signature))
        assertNotEquals(first.signature, excluded.signature)
        assertTrue(StrandsContent.puzzles.all { StrandsGenerator.semanticSignature(it) != null })
    }

    @Test fun cancellationAndBudgetExhaustionAreDistinct() {
        assertEquals(StrandsGenerationResult.Cancelled, generator.generate(3) { true })
        var checks = 0
        assertEquals(StrandsGenerationResult.Cancelled, generator.generate(3) { ++checks >= 5 })
        assertEquals(StrandsGenerationResult.SearchLimit(1), StrandsGenerator(StrandsProfile(1)).generate(3))
    }

    @Test fun realBankSupportsRollingExclusionAndEveryBoardSolvesThroughPlay() {
        val recent = ArrayDeque<String>()
        val themes = mutableSetOf<String>()
        val semanticSets = mutableSetOf<String>()
        val layouts = mutableSetOf<String>()
        val steps = mutableListOf<Int>()
        val times = mutableListOf<Long>()
        repeat(200) { seed ->
            val started = System.nanoTime()
            val result = success(seed * 104729L, recent.toSet())
            times += System.nanoTime() - started
            assertTrue("repeated within the latest 100 starts", result.signature !in recent)
            recent.addLast(result.signature)
            if (recent.size > 100) recent.removeFirst()
            steps += result.searchSteps
            themes += result.puzzle.data.getValue("themeId")
            semanticSets += result.signature
            val board = StrandsPuzzle.from(result.puzzle)
            assertEquals(8, board.rows)
            assertEquals(6, board.columns)
            layouts += "${board.columns}:${board.answers.joinToString("|") { it.path.joinToString(",") }}"
            assertEquals(emptyList<String>(), StrandsRules.validate(board))
            assertTrue(board.answers.any { answer -> answer.path.zipWithNext().any { (a, b) ->
                a / board.columns != b / board.columns && a % board.columns != b % board.columns
            } })
            val solved = board.answers.reversed().fold(StrandsState()) { progress, answer ->
                StrandsState.from(StrandsRules.submit(board, progress.copy(selected = answer.path)).toMap())
            }
            assertEquals(PlayStatus.COMPLETED, StrandsRules.result(board, solved).status)
        }
        assertEquals(20, themes.size)
        assertTrue(layouts.size >= 190)
        println("Stranded rolling-100: 200 successes, ${themes.size} themes, ${semanticSets.size} answer sets, ${layouts.size} distinct layouts, " +
            "max ${steps.max()} search steps; p50 ${times.sorted()[100] / 1000}us, " +
            "p95 ${times.sorted()[190] / 1000}us, max ${times.max() / 1000}us")
    }

    @Test fun everySemanticSetCanBeDealtAndTheFiniteBankReportsExhaustion() {
        val all = mutableSetOf<String>()
        repeat(201) { index -> assertTrue(all.add(success(index * 7919L, all).signature)) }
        assertEquals(StrandsGenerationResult.Exhausted, generator.generate(0, all))
    }

    private fun success(seed: Long, recent: Set<String> = emptySet()): StrandsGenerationResult.Success {
        val result = generator.generate(seed, recent)
        assertTrue("seed=$seed result=$result", result is StrandsGenerationResult.Success)
        return result as StrandsGenerationResult.Success
    }
}
