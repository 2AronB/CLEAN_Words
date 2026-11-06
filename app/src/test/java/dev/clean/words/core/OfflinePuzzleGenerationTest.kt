package dev.clean.words.core

import dev.clean.words.GameRegistry
import dev.clean.words.games.bee.BeePuzzle
import dev.clean.words.games.bee.BeeRules
import dev.clean.words.games.bee.BeeState
import dev.clean.words.games.wordish.WordishGame
import dev.clean.words.games.strands.StrandsGame
import dev.clean.words.games.crossword.CrosswordGame
import dev.clean.words.games.crossword.CrosswordRules
import dev.clean.words.generators.crossword.BundledCrosswordBank
import dev.clean.words.games.connections.ConnectionsGame
import dev.clean.words.generators.connections.BundledConnectionsBank
import dev.clean.words.generators.bee.BeeBundledSource
import dev.clean.words.generators.bee.BeeGenerator
import dev.clean.words.generators.bee.BeeVocabulary
import dev.clean.words.generators.bee.BeeRequest
import dev.clean.words.generators.bee.BeeGenerationResult
import dev.clean.words.games.bee.BeeOpening
import dev.clean.words.games.bee.BeeOpeningQuality
import org.junit.Assert.*
import org.junit.Test
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class OfflinePuzzleGenerationTest {
    private val day = LocalDate.of(2026,10,25)
    private fun readAsset(name: String): String {
        val file = listOf(File("src/main/assets/$name"), File("app/src/main/assets/$name")).first { it.exists() }
        return file.readText(Charsets.UTF_8)
    }
    private fun request(engine: OfflinePuzzleGeneration, game: String, mode: PuzzleMode = PuzzleMode.DAILY, id: String = "id", recent: Set<String> = emptySet()): GenerationRequest {
        val policy = engine.policy(game)
        return GenerationRequest(game, mode, day,
            if (mode == PuzzleMode.DAILY) GenerationSeeds.daily(game, policy, day) else GenerationSeeds.extra(game, policy, id),
            id, policy, recent)
    }

    @Test fun crosswordRuntimePinsAndLegacyDailyArePreserved() {
        assertEquals(BundledCrosswordBank.contentSha256, BundledCrosswordBank.bank.contentSha256)
        val engine = OfflinePuzzleGeneration { error("Crossword must use its bundled original bank offline") }
        assertTrue(engine.policy("crossword").contains(BundledCrosswordBank.sourceSha256))
        val generated = (engine.generate(request(engine, "crossword")) { false } as GenerationOutcome.Ready).puzzle
        val board = requireNotNull(CrosswordRules.board(generated))
        assertEquals(7, board.width); assertEquals(7, board.height)
        assertTrue(board.entries().size >= 10)
        assertEquals(emptyList<String>(), CrosswordRules.validate(generated))
        assertEquals(BundledCrosswordBank.contentSha256, generated.data["bankSha256"])
        val now = Instant.parse("2026-10-25T12:00:00Z"); val zone = ZoneId.of("UTC")
        val old = AttemptRules.create(Library(), CrosswordGame, PuzzleMode.DAILY, now, zone)
        assertEquals(old, AttemptRules.createSnapshot(Library(listOf(old)), CrosswordGame, PuzzleMode.DAILY, generated, now, zone))
        assertNotNull(engine.signature("crossword", old.puzzle))
        assertEquals(GenerationOutcome.Cancelled, engine.generate(request(engine, "crossword")) { true })
        assertTrue(engine.generate(request(engine, "crossword").copy(policy = "future-source")) { false } is GenerationOutcome.Unavailable)
    }

    @Test fun connectionsRuntimePinsMatchTypedInputsAndLegacyDailyStillWins() {
        assertEquals("4910c764db422f9b7aa81ede9e87ad3199f1826eb628b40f795a5891427a8c63", BundledConnectionsBank.bank.contentSha256)
        assertEquals(BundledConnectionsBank.contentSha256, BundledConnectionsBank.bank.contentSha256)
        assertEquals(BundledConnectionsBank.sourceSha256, BundledConnectionsBank.bank.sourceSha256)
        val engine = OfflinePuzzleGeneration { error("Compiled Connections must not require an asset download/read") }
        assertTrue(engine.policy("connections").contains(BundledConnectionsBank.contentSha256))
        val now = Instant.parse("2026-10-25T12:00:00Z"); val zone = ZoneId.of("UTC")
        val old = AttemptRules.create(Library(), ConnectionsGame, PuzzleMode.DAILY, now, zone)
        val generated = (engine.generate(request(engine,"connections")) { false } as GenerationOutcome.Ready).puzzle
        assertEquals(old, AttemptRules.createSnapshot(Library(listOf(old)), ConnectionsGame, PuzzleMode.DAILY, generated, now, zone))
        assertNotNull(engine.signature("connections", old.puzzle))
        assertTrue(engine.generate(request(engine,"connections").copy(policy = "wrong-source")) { false } is GenerationOutcome.Unavailable)
        assertEquals(GenerationOutcome.Cancelled, engine.generate(request(engine,"connections")) { true })
    }

    @Test fun activeOpeningThousandSeedsRetainBaseVarietyAndApprovedZeroFilter() {
        val generator = BeeGenerator(BeeVocabulary.fromBundledIndex(readAsset(BeeBundledSource.indexPath)))
        val signatures = mutableSetOf<String>(); val sets = mutableSetOf<String>()
        var inspected = 0; var minGoal = Int.MAX_VALUE; var maxGoal = 0
        repeat(1000) { seed ->
            val result = generator.generateOpening(BeeRequest(seed.toLong()),
                BeeOpeningQuality(0, OfflinePuzzleGeneration.beeOpeningApproval)) as BeeGenerationResult.Success
            val board = BeePuzzle.from(result.puzzle)
            assertEquals(emptyList<String>(), BeeRules.validate(board))
            assertEquals("0", result.puzzle.data["minimumFamiliarRatioPermille"])
            assertEquals(0, BeeOpening.progress(board, BeeState()).words.size)
            signatures += result.signature; sets += board.letters
            inspected = maxOf(inspected, result.diagnostics.inspected)
            minGoal = minOf(minGoal, board.wordTarget); maxGoal = maxOf(maxGoal, board.wordTarget)
        }
        println("BEE_ACTIVE_OPENING trials=1000 distinctSetCenters=${signatures.size} distinctSets=${sets.size} failures=0 worstInspected=$inspected goalRange=$minGoal..$maxGoal ratioPermille=0")
        assertEquals(719, signatures.size); assertEquals(266, sets.size)
    }

    @Test fun realAdaptersPinDailyIndependentOfExtrasAndExcludeMeaningfulContent() {
        val e = OfflinePuzzleGeneration(::readAsset)
        GameRegistry.games.map { it.id }.forEach { game ->
            val req = request(e, game)
            val daily = (e.generate(req) { false } as GenerationOutcome.Ready).puzzle
            val signatures = mutableSetOf(e.signature(game, daily)!!)
            repeat(12) { index ->
                val extra = e.generate(request(e, game, PuzzleMode.EXTRA, "extra-$index", signatures)) { false } as GenerationOutcome.Ready
                assertTrue(signatures.add(e.signature(game, extra.puzzle)!!))
                assertEquals(emptyList<String>(), GameRegistry.get(game).validate(extra.puzzle))
            }
            assertEquals(daily, (e.generate(req) { false } as GenerationOutcome.Ready).puzzle)
            assertEquals(daily, (OfflinePuzzleGeneration(::readAsset).generate(req) { false } as GenerationOutcome.Ready).puzzle)
        }
    }

    @Test fun frozenSnapshotsSurvivePolicyChangesAndLegacyDailyAlwaysWins() {
        val e = OfflinePuzzleGeneration(::readAsset)
        val now = Instant.parse("2026-10-25T12:00:00Z"); val zone = ZoneId.of("UTC")
        val old = AttemptRules.create(Library(), WordishGame, PuzzleMode.DAILY, now, zone)
        val library = Library(listOf(old))
        val new = (e.generate(request(e, "wordish")) { false } as GenerationOutcome.Ready).puzzle
        assertEquals(old, AttemptRules.createSnapshot(library, WordishGame, PuzzleMode.DAILY, new, now, zone))
        val bee = (e.generate(request(e, "bee")) { false } as GenerationOutcome.Ready).puzzle
        val board = BeePuzzle.from(bee)
        var state = BeeState()
        board.goalWords.take(board.wordTarget).forEach { state = BeeRules.submit(board, state, it) }
        assertEquals(PlayStatus.COMPLETED, BeeRules.result(board, state).status)
        val a = AttemptRules.createSnapshot(library, GameRegistry.get("bee"), PuzzleMode.EXTRA, bee, now, zone).let {
            AttemptRules.update(it, state.toMap(), GameRegistry.get("bee"), now)
        }
        val roundTrip = LibraryCodec.decode(LibraryCodec.encode(Library(listOf(old, a))))
        assertEquals(bee, roundTrip.attempts.last().puzzle)
        assertEquals(BeeRules.result(board, state), GameRegistry.get("bee").result(roundTrip.attempts.last().puzzle, state.toMap()))
        assertTrue(e.generate(request(e, "bee").copy(policy = "future-source")) { false } is GenerationOutcome.Unavailable)
        assertEquals(old, roundTrip.attempts.first())
    }

    @Test fun sourceFailuresAreVisibleAndRetryDoesNotCacheFailure() {
        var broken = true; var reads = 0
        val e = OfflinePuzzleGeneration { reads++; if (broken) "bad index" else readAsset(it) }
        assertThrows(IllegalArgumentException::class.java) { e.generate(request(e, "bee")) { false } }
        broken = false
        assertTrue(e.generate(request(e, "bee")) { false } is GenerationOutcome.Ready)
        e.generate(request(e, "bee")) { false }
        assertEquals(3, reads)
        assertEquals(GenerationOutcome.Cancelled, e.generate(request(e, "bee")) { true })
    }

    @Test fun canonicalBeeSignatureIgnoresLetterOrder() {
        val e = OfflinePuzzleGeneration(::readAsset)
        assertEquals(BeeGenerator.signature("CENTRAL", 'A'), BeeGenerator.signature("LARTNEC", 'A'))
        assertNotEquals(BeeGenerator.signature("CENTRAL", 'A'), BeeGenerator.signature("LARTNEC", 'E'))
        assertTrue(e.policy("bee").contains(BeeBundledSource.indexSha256))
    }

    @Test fun generatedStrandedKeepsLegacyDailyAndRejectsUnsupportedGames() {
        val e = OfflinePuzzleGeneration(::readAsset)
        val now = Instant.parse("2026-10-25T12:00:00Z")
        val zone = ZoneId.of("UTC")
        val old = AttemptRules.create(Library(), StrandsGame, PuzzleMode.DAILY, now, zone)
        val board = (e.generate(request(e, "strands")) { false } as GenerationOutcome.Ready).puzzle
        assertEquals(old, AttemptRules.createSnapshot(Library(listOf(old)), StrandsGame, PuzzleMode.DAILY, board, now, zone))
        assertNotNull(e.signature("strands", old.puzzle))
        assertEquals(board.data["contentSignature"], e.signature("strands", board))
        assertTrue(e.generate(request(e, "missing")) { false } is GenerationOutcome.Unavailable)
    }
}
