# Bee common words v1

`bee-common-wordfreq-editorial-zipf350-v1` uses exact English word forms from
wordfreq 3.1.1. A word must be in the original Bee editorial shortlist or its
editorial supplement and have a wordfreq Zipf score of at least 3.50. This
is about 3.16 occurrences per million words in the source estimate. The
editorial check helps screen out names and specialist vocabulary that can rank
high by frequency alone. The frequency check screens out less frequent
forms from both shortlists. For example, `APPLE` (4.76) and `ACCESSIBLE` (4.18)
qualify. `ETIQUETTE` (3.40) falls below the cutoff and remains a valid regular
word on a matching board. The estimate pools capitalization and senses, and
the editorial lists are AI authored. Actual player familiarity is unverified.

The scoring bank is separate from the accepted ENABLE vocabulary and existing
Bee goal. New scored boards need at least ten members of this bank. The audit
enumerates all 1,489 previously qualifying boards and finds 1,406 eligible
boards across 278 letter sets. The other 83 have seven to nine common words.
The bank contains 2,962 words, with 2,796 from the original shortlist and 166
from the supplement. Median coverage across the existing boards is 18 words.
Zipf 4.00 would exclude 393 boards. Zipf 3.00 would exclude one board and
qualify words estimated at one occurrence per million. The selected cutoff
keeps 94.4% of the existing boards while requiring stronger frequency evidence.
See the [coverage report](../../../../../../../../../tools/generation/bee/common-words-report.json)
for all below-ten boards and threshold comparisons.

The release input is the English large list in [wordfreq 3.1.1](https://pypi.org/project/wordfreq/3.1.1/)
by Robyn Speer. The exact archive and English member hashes are in the coverage
report. To rebuild, extract the member `wordfreq/data/large_en.msgpack.gz` from
the pinned release tarball. The tool defaults to the copy in local tWordle
review staging and accepts `--wordfreq-input=<path>` for another local copy.
Run the verification command from the repository root.

```powershell
node tools/generation/bee/prepare-common-words.mjs --check
```

Omit `--check` to regenerate the bank and report, then update the version and
checksum pins in `BeeCommonWords.kt` as appropriate. The generated asset contains
one uppercase ASCII word per line and uses LF line endings. Runtime reads the
19 KB asset offline, checks its exact hash and freezes the intersection with the
selected board in the new puzzle snapshot.

The adapted common-word bank is distributed under
[CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). CLEAN Words
selected English single-token forms at the documented Zipf cutoff, intersected
them with the Bee editorial lists and outputs uppercase spellings. Full
wordfreq 3.1.1 credits and the CC BY-SA 4.0 license accompany the asset in
`assets/credits/`. The wordfreq data includes freely available SUBTLEX lists
by Marc Brysbaert and collaborators. The full release notice contains the
underlying corpus credits and SUBTLEX terms.
