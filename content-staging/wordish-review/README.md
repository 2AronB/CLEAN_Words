# Wordish answer review

## Owner review applied — 2026-10-26

Current results: **[review-applied.tsv](review-applied.tsv)** and
`proposed-answers.txt`: **2,406 Include / 6,230 Exclude / 0 Undecided**.
All included words have frequency evidence. Your 3,627 decisions were imported:
90 Include, 3,535 Exclude, and AVENS/BORAX marked Difficult. Those two are Include
with the original difficulty intent preserved in owner notes; numeric scores
and percentile tiers remain computed. The other 5,009 blank decisions keep the
original recommendations. Future harder-word expansion is deferred.

Excel locked your edited `review.tsv`; it remains unchanged. Generated review
output now defaults to `review-applied.tsv`, recorded in owner-overrides.json.
Rebuilds and `--check` use that filename. Original input and normalized import
are archived; see [review-import-normalization.json](review-import-normalization.json).
Use the applied table for further review, save an edited copy, then import it
with the same commands below. `--review-output review-applied.tsv` can select a
different generated filename without overwriting an open owner input file.
This applies the staging review; no live app bank or saves were changed.

## Original proposal and review instructions

Start with **[review.tsv](review.tsv)**. Open it as UTF-8 tab-separated text in
Excel, LibreOffice or another spreadsheet editor. It contains every one of the
8,636 accepted five-letter guesses, including exclusions and unresolved words.
The first columns put `owner_decision` and `owner_notes` beside each proposal.
No dependencies were added to create this text table.

The initial proposal has **2,314 Include / 2,695 Exclude / 3,627 Undecided**.
These are recommendations, not individual human decisions. The 2,314 proposed
answers comprise 1,291 existing answers and **1,023 additions**. Relative to the
existing 1,387-word bank this is 927 more answers (66.8% larger); 95 existing
answers need review and one is recommended for exclusion. The live bank is untouched.

Frequency is known for **7,042 / 8,636 (81.54%)** and Unknown for 1,594.
All initially included words have frequency evidence. No individual word has
received owner approval through this workflow yet; the owner has approved the
category boundaries in [POLICY.md](POLICY.md).

## Enter choices

1. Save a copy of `review.tsv` as `my-review.tsv` within this staging folder.
2. Filter or sort by proposal, category, tier or word. Enter exactly `Include`,
   `Exclude` or `Undecided` in `owner_decision`, and optional notes.
3. Export UTF-8 TSV (CSV also works), retaining column names and `word`.
4. Import it using the command below. A smaller file containing just `word`,
   `owner_decision`, `owner_notes` is also accepted.

Blank decision means no new override; it preserves any earlier choice. Explicit
Undecided overrides the proposal and removes the word from the scoring population.
Include overrides editorial exclusions. Exclude removes it. Other edited columns
are ignored: evidence and scores are rebuilt from pinned inputs. Omitted words
keep prior choices; if `owner_notes` is supplied, its value replaces prior notes,
including an empty value. Blank notes with an existing decision therefore clear
notes. To retain notes in a subset import, omit the notes column entirely.

Added ASCII words of 1–40 letters are retained for review. Wrong length or absent
from the frozen guess list is an **Integration issue**, even after Include. This
tool cannot change guess acceptance. Invalid decisions, duplicate words or malformed
tables fail before changing choices. Notes support quotes, tabs and newlines.
Leading formula characters and apostrophes are escaped on export and unescaped on
import. Inspect the saved TSV if your spreadsheet editor itself removes apostrophes.

Imports are archived by SHA-256 in `imports/`; changes retain prior and new values
in [owner-overrides.json](owner-overrides.json). Rebuilds overwrite generated review
outputs, so import a saved edited copy before rebuilding. The original input bank,
raw candidates and imported choices are never silently edited to fit counts.

## Commands from repository root

```powershell
node tools/wordish-review/build.mjs
node tools/wordish-review/build.mjs --check
node tools/wordish-review/build.mjs --import "content-staging/wordish-review/my-review.tsv"
node --test tools/wordish-review/review.test.mjs
```

Recreate evidence from the retained source archives/extractions:

```powershell
tar -xzf content-staging/wordish-review/sources/wordfreq-3.1.1.tar.gz -C content-staging/wordish-review/sources
Expand-Archive -LiteralPath content-staging/wordish-review/sources/wordnet.zip -DestinationPath content-staging/wordish-review/sources/wordnet-3.0 -Force
node tools/wordish-review/prepare-evidence.mjs
node tools/wordish-review/prepare-evidence.mjs --check
node tools/wordish-review/build.mjs
```

Archives are development evidence; do not bundle them in the app. Normal review
rebuilds use offline `evidence.json` and require no archive extraction or downloads.
`frequency.json` is a small offline frequency-only subset with embedded provenance.
`source-pins.json` pins source bytes; `source-manifest.json` describes transformations.
`summary.json` records counts, examples and hashes of the scoring implementation,
population, evidence, existing answers and owner choices. `proposed-answers.txt`
is the effective candidate population, **not an authorized runtime bank**.

See [SCORING.md](SCORING.md), [SOURCES.md](SOURCES.md), [RESULTS.md](RESULTS.md)
and the integration/continuation record [HANDOFF.md](HANDOFF.md).
