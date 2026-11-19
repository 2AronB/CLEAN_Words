## Wordplay mix qualification — 2026-11-08

The v3 selector requires one or two wordplay groups per board. It keeps the
v2 bank, two cross-group decoy triples, and one modeled partition. The v2
selector is available for reproducing the baseline. Saved puzzles still use
their frozen words, senses, order, and rules.

An offline 1,000-seed probe with a rolling 100-board exclusion window found
233 boards with zero wordplay groups and 37 with three under v2. The v3 mix
produced 229 boards with one wordplay group and 771 with two. All starts
succeeded under both selectors. Distinct signatures went from 978 to 973,
intended categories from 12 to 11, and worst search from 1,114 to 1,118 steps
against the 250,000-step limit. These counts describe the board structure.
Phone play is needed to judge the opening foothold and the fairness of the
decoys, including familiar compounds that fit a plausible wrong group.

All 26 focused JVM tests passed. The independent 200-seed and rolling-100
qualification runs each generated 200 distinct boards with both decoys and the
required mix. The slowest search used 1,067 steps in these runs.

## Mixed-groups qualification — 2026-11-06

The v2 bank has 24 intended categories and six decoy relations. It adds
letter patterns, cutting verbs, LIGHT suffix compounds and the STICK decoy.
The selector shuffles filler categories and allows at most two compounds per
board. Every board still requires two distinct cross-group decoy triples and
one modeled partition. The canonical bank SHA-256 is
`e2ced1ee32fed5d856313afdf5d1ae614123a5ed87120df7bb8b4c50541eefb9`.

The independent 200-seed and rolling-100 runs each produced 200 distinct
boards with zero failures. Each pass used 12 intended categories and all
four types across 800 groups: 490 semantic, 258 compound, 34 sense and 18
letter pattern. The STICK decoy appeared in 48 boards per pass. The slowest
search took 986 counted steps. These are machine checks. Player fairness
and perceived variety still need review.

Node validation and pinned conversion passed. Standalone JUnit passed 26
rules, generator and qualification tests. The host app build and emulator
checks belong to the coordinated integration run.

# Connections composer qualification — 2026-10-26

Input: 20 original AI-authored intended categories/121 member records and five
decoy relations/30 members, all unreviewed by a human. No external dataset,
published puzzle collection or new SDK/service was used. Runtime conversion
excludes the two authored board examples. They are validator fixtures only.

Pins:

- Generator: `connections-decoy-composer-v1`.
- Selection: `two-triples-java-random-dfs-v1`.
- Bank: `connections-pilot-2026-10-26-v1`.
- JSON SHA-256: `6278aa8d8c77eb9612276fa8d0c621d8cb3674fce40d9d0d46490aa678c7a2bb`.
- Typed bank SHA-256: `4910c764db422f9b7aa81ede9e87ad3199f1826eb628b40f795a5891427a8c63`.

Run from repository root with process-local JAVA_HOME pointing to Android Studio
jbr, using existing approved dependencies only:

```text
node tools/generation/connections/validate.mjs --self-test
node tools/generation/connections/prepare-test-bank.mjs --check
.\gradlew.bat --offline :app:testDebugUnitTest
.\gradlew.bat --offline :app:assembleDebug :app:assembleDebugAndroidTest :app:lintDebug
```

| Real-source evaluation | Independent seeds 0–199 | Sequential seeds 0–199, latest 100 exclusions |
| --- | --- | --- |
| Successful starts | 200 | 200 |
| Distinct semantic boards | 198 | 200 |
| Failures | 0 | 0 |
| Minimum three-member decoys | 2 | 2 |
| Worst counted search steps | 548 | 548 |
| Worst evaluated boards/request | 1 | 2 |
| Host p50 / p95 / maximum latency | 800 / 3169 / 50786 microseconds | 614 / 3214 / 13314 microseconds |

Timing includes generation, not independent verification. Every successful board
also passes separate set-based enumeration of all modeled quartets and complete
partitions in the test harness. Raw metrics: [qualification.txt](../../../../../../../../../tools/generation/connections/qualification.txt).

Each evaluation uses categories: body 148, book 97, cleaning 51, containers 148,
cookware 51, fire 104, instruments 47, paper 104, tooth 50. Eleven other input
categories were unused. Decoy pairs: ball+cake 51, ball+ear 45, ball+house 52,
ear+house 52. Rejects: 170 assignments with a decoy inside only one intended group;
the rolling run additionally rejected two recent boards. More bank categories
alone do not establish useful overlap or category variety. The unused eat decoy
does not form a qualifying pair under these selections. No calibrated difficulty,
category-reuse cooldown or unlimited novelty is claimed.

Fifteen focused composer tests cover canonical source ordering, reproducibility,
six diverse seeds, genuine composition beyond two fixtures, source/profile errors,
exact-three enforcement, competing-partition rejection, tiny-pool exhaustion,
budget-versus-exhaustion distinction, cancellation before/during work, semantic
exclusions, caller-list detachment and generated/legacy codec round-trips.
The full JVM suite currently passes 171 tests, zero failures. Offline APK builds
and lint pass; lint retains the prior target SDK warning. Full offline Android
update suite passes 14/14 in 175.357 seconds; generated-board screenshot inspected.
Exact APK/hash/signer and remaining device/manual gaps: docs/VERIFICATION/CONTINUE.

Frozen content includes intended words/senses/explanations, category/review and
source/policy pins, both decoy triples/senses/context and every tested modeled
quartet. Extra novelty ignores tile/group order, labels, IDs and versions; legacy
snapshot signatures use the same canonical member partition. Daily history is
independent of extra play under the existing shared coordinator/save behavior.

Human ambiguity, vocabulary/prerequisite comfort, phone layout/input and desired
challenge remain unverified. The checker cannot find relationships missing from
its bank. Expansion toward the separate prompt's 120 categories/five pilot boards
is still unmet and is a content follow-up, not a prerequisite silently waived by
claiming this small provisional bank is reviewed or abundant.
