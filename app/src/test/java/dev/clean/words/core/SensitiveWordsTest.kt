package dev.clean.words.core

import dev.clean.words.games.bee.BeePuzzle
import dev.clean.words.games.wordish.WordishRules
import dev.clean.words.generators.bee.BeeBundledSource
import dev.clean.words.generators.bee.BeeGenerationResult
import dev.clean.words.generators.bee.BeeGenerator
import dev.clean.words.generators.bee.BeeRequest
import dev.clean.words.generators.bee.BeeVocabulary
import dev.clean.words.generators.wordish.BundledWordishAnswers
import dev.clean.words.generators.wordish.WordishGenerationResult
import dev.clean.words.generators.wordish.WordishGenerator
import dev.clean.words.generators.wordish.WordishRequest
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class SensitiveWordsTest {
    companion object {
        private fun asset(path: String): String = sequenceOf(File("src/main/assets/$path"), File("app/src/main/assets/$path"))
            .first { it.isFile }.readText(Charsets.UTF_8)
        private val enable by lazy { asset("dictionaries/enable1.txt").lineSequence()
            .map { it.trim().uppercase(java.util.Locale.ROOT) }.filter { it.isNotEmpty() }.toSet() }
        private val beeVocabulary by lazy { BeeVocabulary.fromBundledIndex(asset(BeeBundledSource.indexPath)) }
    }

    @Test fun blocksSlursProfanityAndInflections() {
        listOf("WENCH", "WENCHES", "GYPSY", "GIPSY", "SQUAW", "BITCH", "BITCHY", "FUCKING", "MOTHERFUCKER",
            "SHITTY", "CHINK", "LYNCHING", "WELSHED", "fag", " cock ").forEach { assertTrue(it, SensitiveWords.isBlocked(it)) }
    }

    @Test fun keepsInnocentWordsThatShareLetters() {
        listOf("SPICE", "SPICY", "COCKPIT", "COCKATOO", "GYPSUM", "DICKER", "PRICKLY", "ASSESS", "CLASSIC",
            "TITLE", "SCRAPE", "BUTCHER", "HOMOGENEOUS", "PENITENT","COONSKIN", "ORGAN", "DIKE", "THERAPIST",
            "GRAPE", "DRAPED", "JAPAN", "WELCOME", "SPERMACETI").forEach { assertFalse(it, SensitiveWords.isBlocked(it)) }
    }

    /** Full scan of the guess/Bee dictionary: the list is live (every exact entry is a real word) and hits are bounded. */
    @Test fun fullDictionaryScanFindsBoundedHits() {
        val hits = SensitiveWords.scan(enable.sorted())
        assertTrue("Scan found only ${hits.size} words", hits.size >= 100)
        // A runaway prefix/root would wipe out ordinary vocabulary; keep the loss well under 1%.
        assertTrue("Scan blocks ${hits.size} of ${enable.size} words", hits.size < enable.size / 100)
        listOf("WENCH", "BITCH", "SQUAW", "GYPSY", "CHINK", "COCK", "RAPE").forEach { assertTrue(it, it in hits) }
    }

    /** Full scan of the tWordle answer bank: known hits are found, and no seed ever picks one. */
    @Test fun wordishAnswersScanAndGeneratorNeverPicksBlocked() {
        val hits = SensitiveWords.scan(BundledWordishAnswers.words).toSet()
        assertTrue(hits.containsAll(listOf("WENCH", "WELCH", "WELSH", "GYPSY", "GIPSY", "SQUAW", "BITCH", "CHINK", "LYNCH")))
        assertTrue("Answer bank lost too much: ${hits.size}", hits.size < 60)
        val generator = WordishGenerator()
        repeat(400) { seed ->
            val success = generator.generate(WordishRequest(seed.toLong())) as WordishGenerationResult.Success
            assertFalse(success.puzzle.data.getValue("answer") in hits)
        }
        // A bank of only blocked words never yields an answer.
        val onlyBlocked = WordishGenerator(dev.clean.words.generators.wordish.WordishAnswerSource(listOf("WENCH", "SQUAW"), "test-v1", "Original test"))
        assertTrue(onlyBlocked.generate(WordishRequest(3)) is WordishGenerationResult.Exhausted)
    }

    /** Bee boards list every accepted word on reveal, so none of them may be blocked. */
    @Test fun beeBoardsNeverAcceptOrRevealBlockedWords() {
        val blockedInIndex = SensitiveWords.scan(beeVocabulary.words)
        assertTrue("Bee index scan found ${blockedInIndex.size}", blockedInIndex.size >= 50)
        val generator = BeeGenerator(beeVocabulary)
        var boards = 0
        for (seed in 0L until 12L) {
            val result = generator.generate(BeeRequest(seed)) as? BeeGenerationResult.Success ?: continue
            boards++
            val puzzle = BeePuzzle.from(result.puzzle)
            assertEquals(emptyList<String>(), SensitiveWords.scan(puzzle.validWords + puzzle.goalWords))
        }
        assertTrue(boards > 0)
    }

    /** Old saves freeze their answer; a blocked answer saved before this change must still load and validate. */
    @Test fun oldSavedWordishAnswerStillValid() {
        val saved = (WordishGenerator().generate(WordishRequest(0)) as WordishGenerationResult.Success).puzzle
        val legacy = saved.copy(data = saved.data + ("answer" to "WENCH") + ("answerSignature" to WordishGenerator.answerSignature("WENCH")))
        assertEquals(emptyList<String>(), WordishRules.validate(legacy))
    }
}
