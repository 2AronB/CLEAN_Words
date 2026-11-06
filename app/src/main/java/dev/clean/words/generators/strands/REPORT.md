# Stranded pilot qualification

The standalone check compiled the new generator and its tests with the locally
cached Kotlin 2.2.10 compiler against the existing debug rule classes. JUnit
4.13.2 ran `dev.clean.words.generators.strands.StrandsGeneratorTest` and
`dev.clean.words.games.strands.StrandsRulesTest`. All 17 tests passed. To repeat
the same suites through the app build, run:

```powershell
.\gradlew.bat --offline :app:testDebugUnitTest --tests '*StrandsGeneratorTest' --tests '*StrandsRulesTest'
```

The rolling-100 run used 200 seeds (`index * 104729`) and dealt 200 layouts
across all 20 themes and 165 distinct answer sets, with zero excluded repeats
within the rolling window and zero generation failures. Each board passed
validation and solved using its real submission rules with progress encoded and
restored between answers. Across the run, the maximum was 839 search steps.
The last local JVM run measured roughly 0.17 ms median and 0.43 ms p95 for the
generator call. These are desktop measurements and include neither app startup
nor Android storage. The exhaustive pass used `index * 7919` with cumulative
exclusions and dealt all 201 answer sets before reporting exhaustion.

The first layout-search run exhausted the 20,000-step budget for a few seeds.
Restarts and geometric reachability pruning resolved those failures in the
repeated test suites. Focused tests also cover cancellation before and during
search, a one-step limit, deterministic replay, semantic exclusion after
reordering, and legacy alternate-path acceptance and rejection. Generated
content still needs phone input, clue fairness, and difficulty playtesting.

Next content work should follow playtest notes. Track recurring theme clues,
replace obscure terms, and grow theme variety ahead of adding larger boards.
