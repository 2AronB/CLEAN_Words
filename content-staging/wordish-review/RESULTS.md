# Initial staged results — 2026-10-26

## Current owner-reviewed result

Owner review imported: **2,406 Include / 6,230 Exclude / 0 Undecided**.
3,627 individual decisions recorded, comprising 92 Includes (two originally
marked Difficult) and 3,535 Excludes. All 2,406 effective answers have frequency.
Current tiers: **721 Easy / 722 Medium / 481 Hard / 482 Expert**.
Raw review archived unchanged; output is `review-applied.tsv` because Excel locked
the input file. AVENS/BORAX retain editorial Difficult notes; scores are unaltered
by editorial labels. Current numbers/hashes/examples are in `summary.json`.
17 tests and source/rebuild checks pass. Runtime integration remains separate.

## Historical initial proposal (before individual review)

All 8,636 accepted guesses are retained. Proposal: **2,314 Include / 2,695 Exclude /
3,627 Undecided**. No individual owner decisions imported. The proposed population
contains **1,023 additions** plus 1,291 existing answers and is **66.8% larger**
than the live 1,387-answer bank. 95 existing answers need review; DOING is the one
existing answer recommended for exclusion as a probable routine inflection.
No live bank changes were applied.

Frequency: **7,042 known (81.54%) / 1,594 Unknown**. All 2,314 initial Includes
have frequency data. Bands: **694 Easy / 694 Medium / 463 Hard / 463 Expert**.
These proportions are proposals, not success rates. `summary.json` regenerates
exact counts, scores, examples and corpus/model/override hashes.

| Example | Score (0–100) | Explanation |
| --- | ---: | --- |
| FIRST | 10.02 | Zipf 6.11, no single-position eligible neighbours, no repeats. |
| UNDER | 10.89 | Zipf 5.73 and no counted neighbours. |
| THREE | 11.47 | High usage offsets repeated E. |
| STUNK | 65.80 | Retained familiar irregular; Zipf 2.39 and six eligible neighbours. |
| BIGHT | 66.98 | Zipf 2.67 and nine eligible neighbours, including the -IGHT family. |
| CLACK | 67.13 | Zipf 2.61, repeated C and seven counted neighbours. |

Surprising outcomes for solver/player review:

- QUEUE and EERIE are Medium despite repeated vowels. Zero counted neighbours
  help; initial guesses and feedback paths are not modeled.
- GLYPH is Medium despite unusual letters/Y: distinctiveness gives zero counted
  neighbours, revealing a limitation of the competition component.
- JAZZY and NYMPH are Hard. Y counts as a vowel only if no AEIOU occurs.
- LAVER is Expert, but eligibility still needs scrutiny: source meanings include
  an ancient ritual basin and edible seaweed; pooled frequency can contain names.
  Specialist markers cannot establish the intended player's ordinary vocabulary.
- LIGHT remains eligible for its ordinary meaning despite an uncomfortable
  secondary source sense. Its dense family puts it around Medium.

Most exclusions are **probable** routine inflections from mechanical base matching
and missing independent lowercase lemmas. They are fallible recommendations,
not individually verified linguistic findings. Specialist, spelling, uncommon,
lexical-inflection and ambiguous-content queues remain explicitly Undecided.
Human fairness, comprehensive content safety and player calibration are unverified.

Checks: pinned archive/member SHA-256s; byte-for-byte evidence/review `--check`;
17 passing Node tests for rules, components, ties, Unknown, owner choices,
source tampering and real CLI import/rebuild in isolated fixtures. No application
build/device checks ran because live app files are outside this task.

Next: review a first batch of ambiguous/inflection rows, import choices, rebuild,
then assess a stratified human sample. Solver validation is useful follow-up;
the working review table and heuristic do not depend on an expensive solver project.
