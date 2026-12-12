# Sensitive words

Updated 2026-12-12 (Token Burner mission). Owner rule from 2026-12-12; the
tag list and the block proposal below are AI drafts awaiting owner review.

## Rule (owner requirement)

- Words stay allowed and can show up.
- Never-innocent words (slurs, profanity, vulgar sexual slang) are **tagged**:
  still accepted, but they never count towards a puzzle's word totals or
  anything needed to finish.
- Words that also have an innocent meaning are normal words: COON, CHINK, COCK,
  CRAPS, BOOBY, WELSH, and by the same rule BITCH, DYKE, FAG, FAGGOT, KAFFIR,
  GYPSY, QUEER, RETARD, HOMO, DICK, PRICK, PUSSY, TIT, GOOKY.
- Only the very worst slurs may be fully blocked, after owner review.

## What the code does (verified by unit tests, not on a device)

- The list is `SensitiveWords.tagged` in
  `app/src/main/java/dev/clean/words/core/SensitiveWords.kt`, version
  `never-innocent-tags-v1`, about 190 ENABLE spellings.
- **Speling Bee:** new boards freeze `uncountedWords` and `sensitivePolicy` in
  the snapshot when they contain tagged words. A tagged word is accepted and kept
  in the submission order, but it adds no points, word-goal progress, opening
  words, length totals, hint matches or end-screen "remaining" words. The player
  sees "WORD is accepted but doesn't count."
- **Stranded:** a tagged off-theme word is accepted but earns no hint points.
  Bonus words already in saves keep their credit.
- **tWordle, Word Steps, Crossita, Connektions, Stranded themes:** the full scan
  found no tagged word among answers, clues, themes, Bee familiar words or Bee
  common words, so no change was needed. Tagged words remain valid tWordle
  guesses. `SensitiveWordsTest` repeats this scan on every test run.

## Saves

Old puzzles keep their rules: a Bee snapshot without `uncountedWords` counts
every accepted word as before, and starter records are unchanged. A malformed
tag list is reported as an invalid snapshot, never silently reinterpreted.
Changing the list later affects new puzzles only.

## Scan results (2026-12-12)

Tagged words found in bundled lists outside the full ENABLE dictionary:

- Bee accepted index (`words-v1.tsv`): many, as expected; none flagged familiar.
- tWordle guess list (`WordishDictionary.kt`): 5-letter forms such as WHORE,
  SLUTS, KRAUT, PORNO, SQUAW. Guesses only; never answers.
- Bee starter records (`BeeContent.kt`): KIKE, TITTIE, CRAP, CRAPPER appear as
  accepted words in old starter boards. Left unchanged to keep old saves exact.
- tWordle answers, Bee common words, Crossita, Connektions, Stranded banks: none.

## Proposed full block (owner review, not active)

Rejected outright instead of accepted without credit:
NIGGER(S), KIKE(S), SPIC(S), SPICK(S), WETBACK(S), GOOK(S), JIGABOO(S).

The proposal is stored as `SensitiveWords.proposedFullBlock` and is not used by
any game. If approved, the change would make these words "not in my word list"
for new puzzles only.

## Judgment calls to review

- Tagged despite a minor innocent sense: GOOK (also "goo"), KRAUT, SAMBO,
  COOLIE, SQUAW, ARSE, CRAP, GODDAMN, PORN.
- Left normal despite mostly offensive use: FAG, FAGGOT, KAFFIR, GYPSY, DYKE.
