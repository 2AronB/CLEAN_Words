package dev.clean.words.games.wordsteps

import dev.clean.words.core.Attempt
import dev.clean.words.core.Library
import dev.clean.words.core.LibraryCodec
import dev.clean.words.core.PlayStatus
import dev.clean.words.core.PuzzleMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WordStepsRulesTest {
    private val puzzle = wordStepsStarters.first()

    @Test fun everyStarterSolvesAtParAndTheFinishedRouteCannotChange() {
        assertEquals(10, wordStepsStarters.map(WordStepsGenerator::signature).distinct().size)
        wordStepsStarters.forEach { puzzle ->
            assertTrue(WordStepsRules.validate(puzzle).isEmpty())
            val shortest = requireNotNull(WordStepsRules.shortestRoute(puzzle))
            val state = shortest.drop(1).fold(emptyMap<String, String>()) { saved, word ->
                WordStepsRules.submit(puzzle, saved, word)
            }
            val result = WordStepsRules.result(puzzle, state)
            assertEquals(PlayStatus.COMPLETED, result.status)
            assertEquals(puzzle.data.getValue("par").toInt(), result.score)
            assertEquals(result.maxScore, result.score)
            assertFalse(result.assisted)
            assertEquals(shortest, WordStepsRules.route(puzzle, state))
            assertEquals(state, WordStepsRules.submit(puzzle, state, shortest[shortest.lastIndex - 1]))
            assertEquals(state, WordStepsRules.undo(puzzle, state))
            assertEquals(state, WordStepsRules.hint(puzzle, state))
        }
    }

    @Test fun movesChangeExactlyOnePositionAndCanUndoOrTrimLoops() {
        val start = mapOf<String, String>()
        val initialRoute = listOf("SHIRT")
        listOf("SHIRT", "STAIR", "SHIRZ", "XXX").forEach { invalid ->
            val state = WordStepsRules.submit(puzzle, start, invalid)
            assertEquals(initialRoute, WordStepsRules.route(puzzle, state))
            assertTrue(state.getValue("message").isNotBlank())
        }
        val one = WordStepsRules.submit(puzzle, start, "short")
        assertEquals(listOf("SHIRT", "SHORT"), WordStepsRules.route(puzzle, one))
        val two = WordStepsRules.submit(puzzle, one, "SHORE")
        val three = WordStepsRules.submit(puzzle, two, "SHIRE")
        assertEquals(initialRoute, WordStepsRules.route(puzzle, WordStepsRules.submit(puzzle, three, "SHIRT")))
        assertEquals(two, WordStepsRules.undo(puzzle, three))
    }

    @Test fun keyboardAttemptsOneLetterAndPreservesTheRouteOnRejection() {
        val state = emptyMap<String, String>()
        assertEquals(state, WordStepsRules.replaceLetter(puzzle, state, 4, 'Z'))
        assertEquals(state, WordStepsRules.replaceLetter(puzzle, state, 0, 'S'))
        val next = WordStepsRules.replaceLetter(puzzle, state, 2, 'O')
        assertEquals(listOf("SHIRT", "SHORT"), WordStepsRules.route(puzzle, next))
    }

    @Test fun aValidStepCanBeADeadEndWhenEarlierWordsAreExcluded() {
        val initial = emptyMap<String, String>()
        val stuck = WordStepsRules.replaceLetter(puzzle, initial, 1, 'K')
        assertEquals(listOf("SHIRT", "SKIRT"), WordStepsRules.route(puzzle, stuck))
        assertTrue(WordStepsRules.shortestRoute(puzzle, "SKIRT")!!.contains("SHIRT"))
        assertTrue(WordStepsRules.isDeadEnd(puzzle, stuck))
        assertEquals("Try SHIRT next.", WordStepsRules.hint(puzzle, stuck)["message"])
        assertFalse(WordStepsRules.isDeadEnd(puzzle, WordStepsRules.undo(puzzle, stuck)))
        assertFalse(WordStepsRules.isDeadEnd(puzzle, WordStepsRules.replaceLetter(puzzle, initial, 2, 'O')))
    }

    @Test fun longerSolvesRecordActualRouteAndHintsSurviveSaveAndUndo() {
        val longerRoute = listOf("SHIRT", "SHIRE", "SHARE", "SHORE", "STORE", "STONE")
        val detour = WordStepsRules.submit(puzzle, emptyMap(), "SHIRE")
        val hint = WordStepsRules.hint(puzzle, detour)
        val suggestion = hint.getValue("message").removePrefix("Try ").removeSuffix(" next.")
        assertEquals(detour["route"], hint["route"])
        assertTrue(WordStepsRules.route(puzzle, WordStepsRules.submit(puzzle, hint, suggestion)) !=
            WordStepsRules.route(puzzle, hint))
        assertTrue(WordStepsRules.result(puzzle, WordStepsRules.undo(puzzle, hint)).assisted)
        val attempt = Attempt("detour", "wordsteps", PuzzleMode.EXTRA, null, puzzle, hint,
            startedAt = "2026-11-05T12:00:00Z", updatedAt = "2026-11-05T12:00:00Z",
            result = WordStepsRules.result(puzzle, hint))
        val restored = LibraryCodec.decode(LibraryCodec.encode(Library(listOf(attempt)))).attempts.single()
        assertEquals(attempt, restored)
        val finished = longerRoute.drop(2).fold(restored.state) { state, word ->
            WordStepsRules.submit(restored.puzzle, state, word)
        }
        val result = WordStepsRules.result(puzzle, finished)
        assertEquals(PlayStatus.COMPLETED, result.status)
        assertEquals(5, result.score)
        assertEquals(4, result.maxScore)
        assertTrue(result.assisted)
    }

    @Test fun suggestionsExcludePinnedWordsWhileUserEntriesRemainAccepted() {
        val beach = wordStepsStarters.first { it.data["start"] == "BEACH" }
        val state = listOf("BENCH", "WENCH", "WINCH", "WITCH", "BITCH")
            .fold(emptyMap<String, String>()) { old, word -> WordStepsRules.submit(beach, old, word) }
        assertEquals("BITCH", WordStepsRules.route(beach, state).last())
        val hint = WordStepsRules.hint(beach, state)
        val suggestion = hint.getValue("message").removePrefix("Try ").removeSuffix(" next.")
        assertTrue(hint["assisted"] == "true")
        assertFalse(suggestion in setOf("BITCH", "CHINK", "GIPSY", "GYPSY", "SQUAW"))
        assertEquals(suggestion, WordStepsRules.route(beach, WordStepsRules.submit(beach, hint, suggestion)).last())
    }

    @Test fun badContentAndMalformedSavedRoutesAreRejected() {
        val wrongPar = puzzle.copy(data = puzzle.data + ("par" to "5"))
        val wrongSource = puzzle.copy(data = puzzle.data + ("sourceSha256" to "unknown"))
        assertTrue(WordStepsRules.validate(wrongPar).isNotEmpty())
        assertTrue(WordStepsRules.validate(wrongSource).isNotEmpty())
        val broken = mapOf("route" to "SHIRT,STONE")
        assertTrue(WordStepsRules.route(puzzle, broken).isEmpty())
        assertEquals(broken, WordStepsRules.submit(puzzle, broken, "STORE"))
        assertEquals(PlayStatus.IN_PROGRESS, WordStepsRules.result(puzzle, broken).status)
    }
}
