# tWordle difficulty prediction — 2026-11-07

Gemini 3.5 Flash-Lite chose the harder answer in **14 of 24 pairs (58%)**.
The existing staged tWordle difficulty heuristic got **15 of 24 (63%)**.

| Method | Correct | Wrong | No pick |
| --- | ---: | ---: | ---: |
| Gemini 3.5 Flash-Lite | 14 | 10 | 0 |
| Staged tWordle heuristic | 15 | 9 | 0 |
| More one-letter neighbors | 10 | 12 | 2 ties |
| Always pick A | 12 | 12 | 0 |

Gemini returned all 24 choices in valid TSV. It corrected two of the
heuristic's misses and got three pairs wrong that the heuristic got right.
For example, it correctly picked WINDY over BESET. The solver took 5, 4, and
4 guesses for WINDY and 3, 3, and 3 for BESET. Gemini picked CEASE over EVOKE,
but CEASE took two guesses from every opener and EVOKE took four.

The isolated CLI took 29.2 seconds end to end. One submitted prompt resulted
in two API calls. Gemini attempted a shell tool call, which failed because
the tool was unavailable, and then returned the TSV. No tool ran successfully.

## How the test was scored

The local reference used the 2,406 eligible answers from the staged review.
After a fixed opener of CRANE, SLATE, or TRACE, it guessed only among remaining
possible answers. It chose the guess that left the fewest expected survivors
under a uniform prior, breaking ties alphabetically. It applied ordinary
duplicate-letter rules and counted a miss after six turns as seven.

The 24 disjoint pairs were drawn in fixed hash order from candidates with
Zipf frequency of at least 3. Each pair had a difference of at least two total
guesses across the three starts. The prompt contained only the two word
spellings and each word's number of one-letter neighbors. The outcome, staged
heuristic, vocabulary pool and owner decisions stayed local. A separate
solver checked all 144 sampled game outcomes and all 48 neighbor counts.

The reference measures one solver with three similar openers. It gives
useful labels for those plays, while human vocabulary familiarity, other
opening strategies and the effect of UI aids need separate measurements.
The small sample shows no advantage over the staged heuristic. For this solver
metric, use the simulation directly when the full answer pool is available.

From the project root, `node tools/gemini-benchmark/wordle.mjs --prepare`
generates a prompt and a separate key under the ignored
`artifacts/gemini-wordle/` directory. The preparation command preserves prior
output by requiring fresh paths. For a model run, send only `prompt.txt`, save
the unedited text as `response.tsv`, and run
`node tools/gemini-benchmark/wordle.mjs --score`. The original run metadata
and detailed scores are `run.json` and `score.json` in the same directory.
