# Crossita crossing generator

Pure Kotlin, offline bounded seeded constraint filling. `CrosswordGenerator(bank)`
accepts `generate(seed, CrosswordProfile(), recentSignatures, cancelled)` and returns
`CrosswordGenerationResult.Success`, `NoCandidate(reason)` or `Cancelled`.
Default dimensions are 7×7; a 5×5 profile remains supported for qualification.
There is no completed-board catalog. Bundled inputs are answer/sense/clue records
and blank grid masks, filled at request time using crossing constraints.

The AI-authored clues use general American English. The 424 answers have two
clues each in `tools/generation/crossword/moderate.tsv` and `long.tsv`. The clues
aim for a mix of approachable starting points and entries that benefit from
crossing letters. Player difficulty calibration is pending. The app bundles
the bank locally.

Templates span their full dimensions and have connected open cells, both
directions, minimum three-letter runs and complete clue coverage. Single-cell
cross-runs are not entries; cells need not be checked in both directions. Grid
symmetry is optional. The 14 current 7×7 masks each use 30–33 playable squares
and 10–13 clues, including two or three entries of six or seven letters.

Search uses Java Random under pinned versions, minimum remaining candidates,
unique answers, 250,000 recursive states and at most 32 template attempts. The
caller may lower limits; invalid/oversized profiles and sources fail explicitly.
Cancellation is checked before work and within search. No file or UI work occurs
inside this generator. The runtime must call it on the existing generation lane.

Snapshots freeze dimensions, grid, actual clue text, clue/answer/sense identities,
rule/profile/generator/selection/source versions and hashes. Existing 25-cell
records without dimensions remain 5×5. Resume uses snapshots, never this generator.

`semanticSignature` reconstructs legacy records as well as generated ones. It
contains a dimension tag, filled-grid hash, sorted answer texts and corresponding
clue-text hashes. Recent exact fills are excluded even if clues change. The
immediately preceding board's exact clues are forbidden; answers and clues from
the wider recent window are softer selection preferences. Recent `Set` iteration
must be newest-first; the existing AppSession uses ordered `toSet()` after sorting.
Daily generation passes no history, retaining deterministic daily scheduling.
Old answers can recur with other clues. A finite pilot cannot promise endless
novelty; failure/exhaustion never weakens constraints or opens a starter silently.

Qualification and limitations are in REPORT.md. Next bounded content work:
human review and correction, broader answer coverage and distinct clue variants.
No numeric difficulty is advertised.
