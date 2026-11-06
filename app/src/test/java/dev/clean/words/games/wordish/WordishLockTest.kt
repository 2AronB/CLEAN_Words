package dev.clean.words.games.wordish

import dev.clean.words.core.PuzzleRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WordishLockTest {
    private val puzzle = PuzzleRecord("lock-fixture", title = "Word locks", data = mapOf("answer" to "STORE"))
    private val firstGuess = mapOf("guesses" to "STALE")

    @Test fun lockedGreensFillOnlyTheirColumnsAndCarryIntoTheNextGuess() {
        val locked = listOf(0, 1, 4).fold(firstGuess) { state, column -> WordishRules.toggleLock(puzzle, state, column) }
        assertEquals("ST__E", WordishRules.draftCells(puzzle, locked))
        assertFalse(WordishRules.hasEditableLetters(puzzle, locked))
        val next = WordishRules.input(puzzle, locked, 'O')
        assertEquals("STO_E", WordishRules.draftCells(puzzle, next))
        assertTrue(WordishRules.hasEditableLetters(puzzle, next))
        assertEquals("ST__E", WordishRules.draftCells(puzzle, WordishRules.delete(puzzle, next)))
        assertEquals("ST__E", WordishRules.draftCells(puzzle, WordishRules.clear(puzzle, next)))
        val full = WordishRules.input(puzzle, next, 'V')
        assertEquals("STOVE", WordishRules.draftCells(puzzle, full))
        val submitted = WordishRules.submit(puzzle, full)
        assertEquals(listOf("STALE", "STOVE"), WordishRules.guesses(submitted))
        assertEquals("ST__E", WordishRules.draftCells(puzzle, submitted))
        assertEquals("014", submitted["locks"])
    }

    @Test fun togglingPreservesLegacyTypedPositionsAndPositionalDraftRoundTrips() {
        val legacy = firstGuess + ("draft" to "ABCD")
        assertEquals("ABCD_", WordishRules.draftCells(puzzle, legacy))
        val locked = WordishRules.toggleLock(puzzle, legacy, 1)
        assertEquals("ATCD_", WordishRules.draftCells(puzzle, locked))
        val unlocked = WordishRules.toggleLock(puzzle, locked, 1)
        assertEquals("ABCD_", WordishRules.draftCells(puzzle, unlocked))

        val hole = WordishRules.input(puzzle, WordishRules.toggleLock(puzzle, firstGuess, 0), 'O')
        val restored = hole.toMap()
        assertEquals("_O", restored["draft"])
        assertEquals("SO___", WordishRules.draftCells(puzzle, restored))
        val afterUnlock = WordishRules.toggleLock(puzzle, restored, 0)
        assertEquals("_O___", WordishRules.draftCells(puzzle, afterUnlock))
        assertEquals("RO___", WordishRules.draftCells(puzzle, WordishRules.input(puzzle, afterUnlock, 'R')))
    }

    @Test fun incorrectOrUnseenPositionsCannotBeLocked() {
        assertEquals(emptyMap<String, String>(), WordishRules.toggleLock(puzzle, emptyMap(), 0))
        assertEquals(firstGuess, WordishRules.toggleLock(puzzle, firstGuess, 2))
        assertEquals(mapOf(0 to 'S', 1 to 'T', 4 to 'E'), WordishRules.lockedLetters(puzzle, firstGuess + ("locks" to "012349x")))
        val finished = mapOf("guesses" to "STORE")
        assertEquals(finished, WordishRules.toggleLock(puzzle, finished, 0))
    }
}
