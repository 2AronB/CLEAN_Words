package dev.clean.words.core

import dev.clean.words.games.bee.BeeOpening
import dev.clean.words.games.bee.BeePuzzle
import dev.clean.words.games.bee.BeeRules
import dev.clean.words.games.bee.BeeState
import dev.clean.words.games.strands.StrandsContent
import dev.clean.words.games.strands.StrandsPuzzle
import dev.clean.words.games.strands.StrandsRules
import dev.clean.words.games.strands.StrandsState
import dev.clean.words.generators.bee.BeeBundledSource
import dev.clean.words.generators.bee.BeeCommonWords
import dev.clean.words.generators.bee.BeeGenerationResult
import dev.clean.words.generators.bee.BeeGenerator
import dev.clean.words.generators.bee.BeeRequest
import dev.clean.words.generators.bee.BeeVocabulary
import dev.clean.words.generators.wordish.WordishGenerator
import org.junit.Assert.*
import org.junit.Test
import java.io.File
import java.util.Locale

class SensitiveWordsTest {
    companion object {
        private fun asset(path: String): String = sequenceOf(File("src/main/assets/$path"), File("app/src/main/assets/$path"))
            .first { it.isFile }.readText(Charsets.UTF_8)
        private val enable by lazy { asset("dictionaries/enable1.txt").lineSequence().map { it.trim().uppercase(Locale.ROOT) }.toSet() }
        private val vocabulary by lazy { BeeVocabulary.fromBundledIndex(asset(BeeBundledSource.indexPath)) }
        private val common by lazy { BeeCommonWords.parse(asset(BeeCommonWords.assetPath)) }
        private val taggedBoard by lazy {
            (0L until 400L).asSequence().map { BeeGenerator(vocabulary).generateCommonOpening(BeeRequest(it), common) }
                .filterIsInstance<BeeGenerationResult.Success>()
                .first { it.puzzle.data.containsKey(BeePuzzle.UNCOUNTED_KEY) }.puzzle
        }
    }

    @Test fun taggedListIsEnableSpellingsAndKeepsInnocentWordsNormal() {
        assertTrue(SensitiveWords.tagged.size > 100)
        assertEquals(emptyList<String>(), SensitiveWords.tagged.filter { it !in enable }.sorted())
        assertTrue(SensitiveWords.tagged.containsAll(SensitiveWords.proposedFullBlock))
        listOf("COON", "CHINK", "COCK", "CRAPS", "CRAPPIE", "BOOBY", "BOOBIES", "WELSH", "WELCH", "BITCH", "DYKE",
            "TIT", "TITS", "HONK", "SQUAWK", "SPICE", "NIGGARD", "SHITTAH", "TURDINE", "WHORL", "ARSENAL", "COOLLY")
            .forEach { assertFalse(it, SensitiveWords.isTagged(it)) }
    }

    /** Full-list scan: no tagged word can be an answer, goal, common, theme or clue word. */
    @Test fun noTaggedWordIsAnAnswerGoalOrCommonWord() {
        val answers = WordishGenerator.bundledSource().words
        assertEquals(emptyList<String>(), answers.filter(SensitiveWords::isTagged))
        assertEquals(emptyList<String>(), common.filter(SensitiveWords::isTagged))
        assertEquals(emptyList<String>(), vocabulary.familiarWords.filter(SensitiveWords::isTagged))
        StrandsContent.puzzles.map { StrandsPuzzle.from(it) }.forEach { board ->
            assertEquals(emptyList<String>(), board.answers.map { it.word }.filter(SensitiveWords::isTagged))
        }
        // Authored Crossita, Connektions and Stranded banks: scan every word in the bundled sources.
        val sources = listOf("generators/crossword", "generators/connections", "generators/strands", "games/crossword", "games/connections")
        val roots = listOf("src/main/java/dev/clean/words", "app/src/main/java/dev/clean/words").map(::File).first { it.isDirectory }
        val hits = sources.flatMap { dir -> File(roots, dir).walk().filter { it.isFile && it.extension == "kt" }.toList() }
            .flatMap { file -> Regex("[A-Za-z]+").findAll(file.readText()).map { it.value.uppercase(Locale.ROOT) }.filter(SensitiveWords::isTagged).map { "${file.name}:$it" } }
        assertEquals(emptyList<String>(), hits)
        // Accepted-guess lists keep tagged words: they may show up, they just never count.
        assertTrue(vocabulary.words.any(SensitiveWords::isTagged))
    }

    @Test fun newBeeBoardsAcceptTaggedWordsWithoutCountingThem() {
        val board = BeePuzzle.from(taggedBoard)
        assertEquals(emptyList<String>(), BeeRules.validate(board))
        val tagged = board.uncountedWords.first()
        assertEquals(board.validWords.filter(SensitiveWords::isTagged).toSet(), board.uncountedWords)
        assertEquals(SensitiveWords.VERSION, taggedBoard.data[BeePuzzle.SENSITIVE_POLICY_KEY])
        assertTrue(board.uncountedWords.none { it in board.goalWords || it in board.commonWords })

        val submitted = BeeRules.submit(board, BeeState(), tagged)
        assertEquals(listOf(tagged), submitted.acceptedOrder)
        assertTrue(submitted.message.contains("doesn't count"))
        val progress = BeeOpening.progress(board, submitted)
        assertEquals(0, progress.foundCount)
        assertEquals(0, progress.allWordPoints)
        assertTrue(progress.words.isEmpty())
        assertEquals(emptySet<String>(), BeeRules.foundWords(board, submitted))
        assertEquals(0, BeeRules.totalScore(board, submitted))
        assertEquals(board.validWords.size - board.uncountedWords.size, BeeRules.lengthProgress(board, submitted).sumOf { it.total })
        assertEquals(PlayStatus.IN_PROGRESS, BeeRules.result(board, submitted).status)
        // Round trip through the saved map keeps the frozen tags.
        val restored = BeePuzzle.from(board.snapshot(taggedBoard.id))
        assertEquals(board.uncountedWords, restored.uncountedWords)
        assertEquals(submitted, BeeState.from(submitted.toMap()))
    }

    @Test fun olderBeeSnapshotsWithoutTagsKeepTheirCounting() {
        val legacy = taggedBoard.copy(data = taggedBoard.data - BeePuzzle.UNCOUNTED_KEY - BeePuzzle.SENSITIVE_POLICY_KEY)
        val board = BeePuzzle.from(legacy)
        assertEquals(emptyList<String>(), BeeRules.validate(board))
        val tagged = BeePuzzle.from(taggedBoard).uncountedWords.first()
        val submitted = BeeRules.submit(board, BeeState(), tagged)
        assertEquals(1, BeeOpening.progress(board, submitted).foundCount)
        assertEquals(setOf(tagged), BeeRules.foundWords(board, submitted))
        // A malformed tag list is reported, never silently reinterpreted.
        val broken = BeePuzzle.from(taggedBoard.copy(data = taggedBoard.data + (BeePuzzle.UNCOUNTED_KEY to "ZZZZ")))
        assertTrue(BeeRules.validate(broken).isNotEmpty())
    }

    @Test fun strandsTaggedBonusWordIsAcceptedWithoutHintPoints() {
        val base = StrandsPuzzle.from(StrandsContent.puzzles.first())
        val path = if (base.columns >= 4) listOf(0, 1, 2, 3) else List(4) { it * base.columns }
        val letters = base.letters.toCharArray().also { chars -> path.forEachIndexed { i, cell -> chars[cell] = "CRAP"[i] } }
        val puzzle = base.copy(letters = String(letters))
        assertTrue(StrandsRules.legalPath(puzzle, path))
        assertTrue(puzzle.answers.none { it.word == "CRAP" })
        val dictionary = StrandsRules.readDictionary("crap\n")
        val state = StrandsRules.submit(puzzle, StrandsState(selected = path), dictionary)
        assertTrue(state.selected.isEmpty())
        assertTrue(state.bonusWords.isEmpty())
        assertEquals(0, StrandsRules.hintPoints(state))
        // Saved bonus words keep the credit they already earned.
        assertEquals(1, StrandsRules.hintPoints(StrandsState(bonusWords = setOf("CRAP"))))
    }
}
