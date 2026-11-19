# Wordish review handoff — 2026-10-26

## Latest checkpoint: owner review applied

Owner saved edits over review.tsv and requested implementation of the review.
Imported all 3,627 decisions: 90 Include, 3,535 Exclude, and two Difficult labels
(AVENS/BORAX) normalized to Include with editorial notes, without changing the
numeric heuristic. Original bytes preserved under imports; normalization mapping
and SHA-256 recorded in review-import-normalization.json. The 5,009 blanks preserve
recommendations. **Effective bank: 2,406 Include / 6,230 Exclude / 0 Undecided.**
All Includes have frequency evidence. Bands: 721/722/481/482 Easy/Medium/Hard/Expert.
Owner accepted this as a starting point; future harder vocabulary is deferred.

Excel locked the original review.tsv. Import choices persisted safely, but the
first generated-table write failed EBUSY. Resolved by selecting review-applied.tsv
as the persisted generated output (owner-overrides.json reviewOutput). The edited
input stays unchanged. Rebuild/--check now target review-applied.tsv. Test fixture
verifies alternate output leaves owner input unchanged. No failure was hidden.

17 tests pass, including command-line imports; source byte and generated checks
pass. Only owned staging/tool paths changed. This turn applies choices to the
staged bank, not runtime integration or old saves; no builds/commits/pushes.

Exact next action: primary chat reviews proposed-answers.txt and the latest
summary.json, then integrates under its app ownership/new bank version when
authorized. Further owner edits should start from review-applied.tsv and be
imported as a saved copy. Do not re-request the answered policy preferences.

## Previous delivery checkpoint (historical)

## Scope and owner decisions

Only this folder and `tools/wordish-review/` were edited. Authorized: isolated
content review, source research/downloads, preprocessing, heuristic and tests.
No live game rules, guesses, answer bank, integration, saves, dependencies,
permissions or global settings changed. No staging/commits/pushes/branch switches.
No app implementation is authorized or verified by this task. The pre-existing
Gradle JVM file remains untouched.

Owner answered all three questions: broad ordinary vocabulary with specialist/
spelling flags; allow established adjectives and familiar irregulars; exclude
strong profanity, primary demeaning slurs and graphic violence alongside sexual
explicitness, flag ambiguity. Neutral topics and sensitive secondary meanings
are not blanket exclusions. Do not re-ask category preferences. Individual word
decisions remain open.

This file is the scoped continuation record. Explicit OWN ONLY prevents editing
`docs/CONTINUE.md`; the primary chat should copy relevant status there when it
owns shared documentation.

## Delivery and checks

Start at [README.md](README.md) and [review.tsv](review.tsv). All 8,636 candidates
remain, with decision/notes columns near the front. **2,314 Include / 2,695 Exclude /
3,627 Undecided.** The population adds 1,023 candidates and retains 1,291 existing
answers. 95 existing answers need review; DOING is recommended for exclusion.
No live bank changes. Frequency: 7,042 known / 1,594 Unknown (81.54%).
Zero individual owner word decisions imported; Includes are proposals.

`frequency.json` is the 164 KB offline subset; `evidence.json` preserves lexical
senses/exception mappings. Archives/extractions under `sources/` are development
evidence, not APK assets. Raw candidates, effective proposed answers, summary,
source manifest/pins, full notices and policy/scoring/results docs are included.
Version `wordish-review-v1` uses 40/30/15/10/5 explicit components; bands are
694/694/463/463 Easy/Medium/Hard/Expert. Summary pins model/population/input/override
hashes. Missing frequency gives no total/tier. Choices rebuild the population.

Existing Node 24.22.1, built-ins only. Commands from repository root:

```powershell
node tools/wordish-review/prepare-evidence.mjs --check
node tools/wordish-review/build.mjs --check
node --test tools/wordish-review/review.test.mjs
```

17 tests pass: real CLI imports in isolated owned fixtures, preservation, Include
over exclusion, Unknown after Include, structural issues, rejected invalid imports,
tampered sources, inflection exceptions, ordinary dual-use senses, repeated letters,
Y and percentile ties. Both byte checks pass. Documentation local-link and
whitespace checks pass. No app/device tests were needed or run for isolated staging.

## Integration requests and limitations

1. Import review choices using README commands. Include overrides editorial
   recommendations; incompatible words stay integration issues without widening
   guesses. Preserve owner-overrides and archived imports/audit history.
2. Review uncertain boundaries and surprising outliers. Morphology, specialist
   and content markers are incomplete/fallible; frequency pools names/senses.
   No human fairness/content-safety signoff, solver calibration or player acceptance.
3. If separately authorized to integrate, use a **new** bank/scoring/profile
   version for newly generated puzzles only. Preserve frozen enable-five-v1,
   old answers/daily snapshots/rules/saves/scores. No runtime difficulty UI or
   selectable profile is provided or authorized here.
4. Add offline credits/notices from SOURCES before including derived data.
   wordfreq data is CC BY-SA 4.0; retain attribution/share-alike/change notices.
   WordNet has separate notice requirements. Current upstream CSV objections
   are candidly documented; do not claim endorsement. No independently licensed
   SUBTLEX file was established/included. Case/name effects remain Unknown.

Exact next action: copy `review.tsv` to `my-review.tsv`, mark a first batch of
Include/Exclude/Undecided choices, import with
`node tools/wordish-review/build.mjs --import "content-staging/wordish-review/my-review.tsv"`,
then run both byte checks and the 17-test suite. Hand the versioned proposal to
the primary integration chat; do not automatically edit the app.
