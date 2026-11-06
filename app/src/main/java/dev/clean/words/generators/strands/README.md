# Offline Stranded generation

The pilot has 20 original themes and 201 distinct answer sets. Each theme has an
original clue, an explanation, a spanning answer, and three slots of related
words. Alternatives in a slot have the same length and preserve the theme. The
author selected these English words and phrases for familiarity. Some entries,
such as pottery terms and bird species, may still need player review. The bank
uses original groupings and clues, with no imported puzzle collection or external
dataset. Human fairness and difficulty are pending.

The generator picks an unplayed answer set, then searches a fresh 4×5 or 4×6
layout. The route visits every cell once with neighboring moves. The first
segment crosses the board, and the other three answer placements can change
order. Search checks for reachable opposite edges and connected remaining cells.
It starts from a different edge if a branch uses 400 steps, with a total cap of
20,000 steps. Every accepted layout has a diagonal within an answer and turns in
at least two answers. The existing Stranded rules independently validate the full
partition and accept intended submissions. Existing alternate-route checks
continue to apply.

The answer-set signature is based on sorted words. Grid shapes, paths, titles,
theme labels, and answer order never count as new content. A familiar clue or
some individual words can recur with a distinct set of answers. Each saved board
retains its letters, clue, spanning answer, ordered solution paths, and version
pins. The rules and saved-state representation are the same as for starters.

See [integration](INTEGRATION.md) for the adapter and [qualification](REPORT.md)
for actual test results.
