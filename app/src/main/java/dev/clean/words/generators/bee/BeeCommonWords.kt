package dev.clean.words.generators.bee

import java.util.Collections

/** Pinned scoring data, independent of the accepted dictionary and word goal. */
object BeeCommonWords {
    const val assetPath = "generation/bee/common-words-v1.txt"
    const val version = "bee-common-wordfreq-editorial-zipf350-v1"
    const val sha256 = "90426df803c48e62f952d2231ee15cabfd6379cb5a8f99be8e46cc9f50e80fd8"
    private const val wordCount = 2962
    private const val byteCount = 18970
    private val wordPattern = Regex("[A-Z]{4,32}")

    fun parse(text: String, cancelled: () -> Boolean = { false }): Set<String> {
        if (cancelled()) throw BeePreparationCancelled()
        require(text.length == byteCount && beeSha256(text) == sha256) {
            "Bee common-word bank checksum mismatch"
        }
        val words = LinkedHashSet<String>(wordCount)
        var previous = ""
        for (word in text.removeSuffix("\n").lineSequence()) {
            if (cancelled()) throw BeePreparationCancelled()
            require(word > previous && word.matches(wordPattern)) { "Invalid Bee common-word bank entry" }
            words.add(word)
            previous = word
        }
        require(words.size == wordCount) { "Bee common-word bank count mismatch" }
        return Collections.unmodifiableSet(words)
    }
}
