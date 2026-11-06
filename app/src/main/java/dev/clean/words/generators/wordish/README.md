# tWordle seeded generation

`WordishGenerator().generate(WordishRequest(seed, profile, recentSignatures),
isCancelled)` is pure bounded CPU work. Run it on the generation worker. Success
contains a complete PuzzleRecord and diagnostics; Exhausted, Cancelled and
InvalidInput are explicit. The standard profile is one five-letter answer/six
valid guesses. There is no shared-guess six-board variant in this implementation.

Sorted reservoir selection uses java.util.Random with the supplied Long seed,
with at most 20,000 bank entries (2,406 bundled). Every eligible answer is in the
unchanged `enable-five-v1` accepted-guess policy. Unknown policies, malformed or
duplicate entries fail instead of silently weakening answer eligibility.
`wordish:answer:APPLE` is the meaningful signature, independent of seed, ID or
display. Exclusions remove answers before selection; a drained bank is exhausted.

Snapshots freeze answer, guess policy, source version/hash, generator/selection
policy, seed, profile and review caveat. Existing starter and saved snapshots
are untouched. Keep legacy guess-policy implementations if a future version
expands acceptance; a new bank cannot change historical answers or six-guess rules.

## Source and quality

The `wordish-reviewed-answers-v2` bank incorporates the owner's 3,627 decisions
and the staged review recommendations for rows left blank. ENABLE provides
eligibility, wordfreq 3.1.1 provides usage evidence and WordNet 3.0 provides
lexical evidence. The compiled bank holds spellings only. The app provides
source credits and licenses offline. Difficulty still needs player calibration.

With the local review handoff present, run
`node tools/generation/wordish/prepare-reviewed-bank.mjs --check` to verify the
pinned review output and the compiled spelling list. The earlier 1,387-answer
source remains reproducible with `node tools/generation/wordish/prepare-bank.mjs --check`.

## Next bounded work

Human review for ordinary vocabulary, spelling alternatives and subjective
challenge; any revised bank gets a new version. For a future named six-board
profile, draw six answers by adding each answer signature to a local exclusion
set, freeze all six, and fail if fewer than six qualify. Shared budgets, UI and
scoring require separate rules/authorization; the current profile stays intact.
