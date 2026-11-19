# tWordle candidate triage — 2026-11-07

Gemini 3.5 Flash-Lite flagged 11 of 48 words. All 11 matched prior owner
exclusions. It kept all 24 owner-approved words and also kept 13 owner
exclusions. It returned a valid row for every word and never used DEFER.

| Measure | Gemini | Local frequency rule |
| --- | ---: | ---: |
| Keep recommendations that matched an Include | 24/37 (65%) | 14/23 (61%) |
| Owner Includes kept | 24/24 (100%) | 14/24 (58%) |
| Flag recommendations that matched an Exclude | 11/11 (100%) | 15/25 (60%) |
| Owner Excludes flagged | 11/24 (46%) | 15/24 (63%) |
| Overall agreement | 35/48 (73%) | 29/48 (60%) |

Examples of useful flags were LOTIC for specialized vocabulary and VELDT
for regional usage. Gemini kept RHEUM as a familiar medical term and SANDS
as a familiar plural. The owner excluded both. The score measures agreement
with the owner's decisions, including cases where reasonable editors differ.
It does not independently validate every explanation.

Gemini met the pilot's 75% target for retaining owner Includes. It fell short
of the 90% precision target for keep recommendations. Its flags were selective
and worth testing as a way to put likely exclusions first in a review queue.
The pilot supports retaining human review of both keeps and flags.

## Setup

One API request via the existing isolated CLI. Wall time was 13.2 seconds and
API latency was 10.2 seconds. Gemini used zero tools.

The fixed hash draw sampled only words the existing review had marked
Undecided and the owner had explicitly labeled. Each label contributed 10
uncommon vocabulary, five lexical inflection, four specialist or spelling,
three ambiguous content, and two spelling or regional cases. The draw was
shuffled again before prompting. This deliberately balanced sample represents
five kinds of borderline decisions. In the full historical queue, exclusions
outnumbered inclusions, so the precision figures should not be extrapolated.

Gemini received the word, a usage frequency band, and whether WordNet 3.0
recorded a lowercase lemma. All 48 sampled words had that lemma indicator.
The frequency bands use wordfreq 3.1.1 with attribution and license in the
prompt. Owner labels, notes, and categories stayed local. The simple baseline
kept words with a lowercase lemma and Zipf of at least 2.5 and flagged the rest.
The staged review itself had deferred every word in the batch.

Run `node tools/gemini-benchmark/word-review.mjs --prepare` from the project root
with a fresh `artifacts/gemini-word-review/` directory. Send only `prompt.txt`
through the existing launcher. Save the raw result as `response.tsv` and run
`node tools/gemini-benchmark/word-review.mjs --score`. The original raw result,
local scoring key, CLI statistics, and per-word scores remain in that ignored
directory. No vocabulary or app code was changed. Editing time and savings
remain unmeasured.
