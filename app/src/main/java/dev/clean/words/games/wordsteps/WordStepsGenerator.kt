package dev.clean.words.games.wordsteps

import dev.clean.words.core.PuzzleRecord
import dev.clean.words.generators.wordish.WordishGenerator
import java.util.Collections
import java.util.Random

sealed interface WordStepsGenerationResult {
    data class Ready(val puzzle: PuzzleRecord, val signature: String) : WordStepsGenerationResult
    data object Exhausted : WordStepsGenerationResult
    data object Cancelled : WordStepsGenerationResult
}

class WordStepsGenerator {
    companion object {
        const val VERSION = "word-steps-v1"
        const val runtimePolicy = "$VERSION|${WordStepsLexicon.VERSION}|${WordStepsLexicon.SOURCE_HASH}|4-5-steps|two-shortest-paths|${WordStepsLexicon.SUGGESTION_POLICY}"

        fun signature(puzzle: PuzzleRecord): String? {
            val start = puzzle.data["start"] ?: return null
            val target = puzzle.data["target"] ?: return null
            return if (wordPattern.matches(start) && wordPattern.matches(target) && start != target)
                pairSignature(start, target) else null
        }

        private fun pairSignature(start: String, target: String) =
            "wordsteps:${minOf(start, target)}:${maxOf(start, target)}"
    }

    /** Seeded search of a finite graph, with one depth-limited BFS per candidate start. */
    fun generate(
        seed: Long,
        recentSignatures: Set<String> = emptySet(),
        cancelled: () -> Boolean = { false },
    ): WordStepsGenerationResult {
        if (cancelled()) return WordStepsGenerationResult.Cancelled
        val graph = WordStepsLexicon.graph
        val random = Random(seed)
        val starts = graph.words.indices.filter { graph.canSuggest(it) }.toMutableList()
        Collections.shuffle(starts, random)
        for (start in starts) {
            val search = graph.search(start, maxDepth = 5, cancelled = cancelled)
                ?: return WordStepsGenerationResult.Cancelled
            val suggested = graph.search(start, maxDepth = 5, safeSuggestions = true, cancelled = cancelled)
                ?: return WordStepsGenerationResult.Cancelled
            val startWord = graph.words[start]
            val targets = suggested.reached.filter { target ->
                search.distance[target] in 4..5 && suggested.distance[target] == search.distance[target] &&
                    suggested.paths[target] >= 2 &&
                    pairSignature(startWord, graph.words[target]) !in recentSignatures
            }
            if (cancelled()) return WordStepsGenerationResult.Cancelled
            if (targets.isEmpty()) continue
            val target = targets[random.nextInt(targets.size)]
            val targetWord = graph.words[target]
            return WordStepsGenerationResult.Ready(
                WordStepsBoard(startWord, targetWord, search.distance[target])
                    .snapshot("wordsteps-$seed-$startWord-$targetWord", seed),
                pairSignature(startWord, targetWord),
            )
        }
        return WordStepsGenerationResult.Exhausted
    }
}

internal val wordPattern = Regex("[A-Z]{5}")

internal object WordStepsLexicon {
    // Retain this exact bank for v1 saves if the tWordle source changes in the future.
    const val VERSION = "wordish-reviewed-answers-v2"
    const val SOURCE_HASH = "5b5d5589013e4fe87372e22de9fe9143946467f53a42d7aee324b9f75ce43732"
    const val SUGGESTION_POLICY = "word-steps-suggestions-v1"
    val graph by lazy {
        val source = WordishGenerator.bundledSource()
        check(source.version == VERSION && WordishGenerator.sourceSha256 == SOURCE_HASH)
        WordStepsGraph(source.words)
    }
}

internal class WordStepsGraph(val words: List<String>) {
    private val indices = words.withIndex().associate { (index, word) -> word to index }
    // Keep potentially sensitive dual-use words in accepted player moves only.
    private val suppressed = setOf("BITCH", "CHINK", "GIPSY", "GYPSY", "SQUAW").mapNotNull(indices::get).toSet()

    private val neighbors: List<IntArray> = run {
        fun pattern(word: String, column: Int) = word.replaceRange(column, column + 1, "*")
        val buckets = HashMap<String, MutableList<Int>>()
        words.forEachIndexed { index, word ->
            word.indices.forEach { column -> buckets.getOrPut(pattern(word, column), ::mutableListOf).add(index) }
        }
        words.mapIndexed { index, word ->
            word.indices.flatMap { column -> buckets.getValue(pattern(word, column)) }
                .filter { it != index }.sorted().toIntArray()
        }
    }

    fun index(word: String): Int? = indices[word]
    fun canSuggest(index: Int): Boolean = index !in suppressed

    data class Search(val distance: IntArray, val paths: IntArray, val parent: IntArray, val reached: IntArray)

    /** Saturate counts at two because generation only needs to know if a second route exists. */
    fun search(
        start: Int, maxDepth: Int = words.size, safeSuggestions: Boolean = false,
        excluded: Set<Int> = emptySet(),
        cancelled: () -> Boolean = { false },
    ): Search? {
        val distance = IntArray(words.size) { -1 }
        val paths = IntArray(words.size)
        val parent = IntArray(words.size) { -1 }
        val queue = IntArray(words.size)
        var head = 0
        var tail = 1
        queue[0] = start
        distance[start] = 0
        paths[start] = 1
        while (head < tail) {
            if (cancelled()) return null
            val from = queue[head++]
            if (distance[from] == maxDepth) continue
            val nextDistance = distance[from] + 1
            for (to in neighbors[from]) {
                if (to in excluded || safeSuggestions && !canSuggest(to)) continue
                if (distance[to] == -1) {
                    queue[tail++] = to
                    distance[to] = nextDistance
                    paths[to] = paths[from]
                    parent[to] = from
                } else if (distance[to] == nextDistance) {
                    paths[to] = minOf(2, paths[to] + paths[from])
                }
            }
        }
        return Search(distance, paths, parent, queue.copyOf(tail))
    }

    fun shortestRoute(from: String, to: String, excluded: Set<Int> = emptySet()): List<String>? {
        val start = index(from) ?: return null
        val target = index(to) ?: return null
        val search = checkNotNull(search(start, safeSuggestions = true, excluded = excluded))
        if (search.distance[target] == -1) return null
        return generateSequence(target) { search.parent[it].takeIf { index -> index >= 0 } }
            .map(words::get).toList().asReversed()
    }
}
