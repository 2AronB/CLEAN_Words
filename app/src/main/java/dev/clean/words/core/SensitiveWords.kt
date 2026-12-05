package dev.clean.words.core

import java.util.Locale

/**
 * Words new puzzles must never use as answers or show on reveal screens: slurs, profanity,
 * explicit sexual terms, targeted insults and violent hate terms. Applied when a puzzle is
 * generated, so existing saved puzzles (which freeze their own word lists) are read unchanged.
 *
 * AI-drafted list (owner review pending). It errs toward blocking: some blocked words also have
 * an innocent sense (CHINK of light, COCK as rooster). Change [version] whenever the lists change.
 */
object SensitiveWords {
    const val version = "sensitive-words-v1"

    /** Blocked anywhere inside a word; no ordinary English word contains these. */
    private val roots = listOf("FUCK", "CUNT", "NIGGER", "FAGGOT", "WHORE", "SHIT", "MOTHERF")

    /** Blocked at the start of a word, covering inflections (WENCH, WENCHES, WENCHING...). */
    private val prefixes = listOf(
        "BITCH", "BASTARD", "ASSHOLE", "ARSEHOLE", "SLUT", "TWAT", "SKANK", "DILDO", "ORGASM",
        "CLITOR", "VAGINA", "PENIS", "SODOM", "BUGGER", "PEDERAST", "PEDOPHIL", "PAEDOPHIL",
        "MOLEST", "INCEST", "RAPIST", "LYNCH", "NAZI", "NIGGA", "FAGOT", "KIKE", "DYKE",
        "WETBACK", "REDSKIN", "PICKANINN", "SQUAW", "GYPSY", "GIPSY", "GYPSIES", "GIPSIES",
        "WENCH", "WELSH", "WELCH", "PIGMY", "PYGMY", "PYGMIES", "PIGMIES", "MIDGET", "SPASTIC",
        "MONGOLOID", "RETARDED", "PISS", "TURD", "COCKSUCK", "JISM", "JIZZ", "BIMBO",
    )

    /** Blocked only as exact words, because the same letters start innocent words. */
    private val exact = setOf(
        "FAG", "FAGS", "FAGGY", "FAGGIER", "FAGGIEST", "SPIC", "SPICS", "SPIK", "SPIKS",
        "CHINK", "CHINKS", "CHINKY", "GOOK", "GOOKS", "JAP", "JAPS", "JAPPED", "JAPPING",
        "WOP", "WOPS", "DAGO", "DAGOS", "DAGOES", "COON", "COONS", "HONKY", "HONKIE", "HONKIES",
        "HONKEY", "HONKEYS", "GYP", "GYPS", "GYPPED", "GYPPER", "GYPPERS", "GYPPING",
        "HOMO", "HOMOS", "LEZ", "LEZZES", "LEZZIE", "LEZZIES", "LEZZY", "LESBO", "LESBOS",
        "RETARD", "RETARDS", "RAPE", "RAPES", "RAPED", "RAPER", "RAPERS", "RAPING",
        "COCK", "COCKS", "DICK", "DICKS", "DICKED", "DICKING", "DICKY", "DICKEY", "DICKEYS",
        "DICKIE", "DICKIES", "PRICK", "PRICKS", "PUSSY", "PUSSIES", "PUSSIER", "PUSSIEST",
        "BOOB", "BOOBS", "BOOBY", "BOOBIES", "BONER", "BONERS", "TITTY", "TITTIES", "CLIT", "CLITS",
        "ORGY", "ORGIES", "ORGIAST", "ORGIASTS", "ORGIASTIC", "HORNY", "HORNIER", "HORNIEST",
        "KINKY", "KINKIER", "KINKIEST", "BUSTY", "BUSTIER", "BUSTIEST", "BOOTY", "BOOTIES",
        "BUTCH", "BUTCHES", "FANNY", "FANNIES", "PONCE", "PONCES", "SISSY", "SISSIES", "SISSIER",
        "SISSIEST", "ARSE", "ARSES", "CRAP", "CRAPS", "CRAPPED", "CRAPPING", "CRAPPY", "CRAPPIER",
        "CRAPPIEST", "SCROTUM", "SCROTA", "SCROTUMS", "SPERM", "SPERMS", "PUBIC",
    )

    fun isBlocked(word: String): Boolean {
        val w = word.trim().uppercase(Locale.ROOT)
        return w in exact || prefixes.any { w.startsWith(it) } || roots.any { it in w }
    }

    /** Every entry that is blocked, in input order; used by the full-list scans in tests. */
    fun scan(words: Iterable<String>): List<String> = words.filter(::isBlocked)
}
