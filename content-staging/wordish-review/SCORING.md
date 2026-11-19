# Deterministic difficulty heuristic v1

Owner-review checkpoint: P now contains **2,406** answers, all frequency-known.
Current bands: **721 Easy / 722 Medium / 481 Hard / 482 Expert**. AVENS/BORAX
were marked Difficult by the owner; this editorial note does not override numeric
components or tiers. Initial counts below are retained as historical context.

Version: `wordish-review-v1`. This is an explainable initial heuristic, not human
calibration, a win probability or a solver simulation. Eligibility is decided
first. Excluded/nonordinary words are not merely assigned to Expert.

The population P is the sorted set of structurally compatible words whose
effective status is Include after owner overrides. Initially |P| = 2,314.
Unknown-frequency Includes remain in P for letter/competition statistics but get
no total score or tier. Exclude and Undecided words never affect P. Every compatible
row receives diagnostic components against the same P; only Includes are tiered.
Changing choices changes P, so rebuild all scores and retain a new population pin.

All five components are in [0,1]; higher means harder. Let clamp(x) = min(1,max(0,x)).

| Component | Weight | Exact rule |
| --- | ---: | --- |
| Unfamiliarity U | 40% | Zipf z is log10 occurrences per billion tokens. U=clamp((6-z)/4). Thus z>=6 maps to 0 and z<=2 maps to 1. Missing z gives Unknown, not 1. |
| Competition C | 30% | k is the count of **other** words in P with exactly one positional letter difference (Hamming distance 1). C=clamp(log2(1+k)/log2(21)); 20 or more neighbours maps to 1. Anagrams alone do not count. |
| Letters L | 15% | For letter c at position i: p_i(c)=(position count+1)/(|P|+26); p(c)=(all-position count+1)/(5|P|+26). L=clamp(mean_i[(-log2(p_i(c))-log2(p(c)))/2]/8). Counts are unweighted word types, repeated letters contribute each occurrence. Laplace smoothing keeps absent letters and an empty population finite. Eight bits is an explicit fixed anchor. |
| Repeats R | 10% | R=(5-number of distinct letters)/4. Each repeated occurrence adds 0.25. APPLE=0.25; EERIE and QUEUE=0.5. |
| Vowels V | 5% | Count AEIOU occurrences. If zero and Y occurs, effective vowel count=1; otherwise Y does not add to AEIOU. Counts 0,1,2,3,4,5 map to burdens 1,0.5,0,0.5,1,1. NYMPH/GLYPH therefore have one effective vowel; QUEUE has four. This is a spelling rule, not phonetic transcription. |

Total = round(100*(0.40U+0.30C+0.15L+0.10R+0.05V), 6 decimal places).
The normalization anchors, weights, threshold and vowel shape are explicit
provisional design choices. Numeric scores are computed from usage/counts/rules;
no LLM supplies numeric difficulty or fabricated frequency.

Sort scored Includes by rounded total ascending, then uppercase ASCII word
ascending. For N scored words, ranks 1..floor(.30N) are Easy;
floor(.30N)+1..floor(.60N) Medium; floor(.60N)+1..floor(.80N) Hard;
the remainder Expert. Identical totals can cross a boundary using the word tie
break; score ties do not imply a real difference in challenge. Empty/small
populations can have empty bands; the final band receives rounding remainders.
Initial bands: Easy 694 / Medium 694 / Hard 463 / Expert 463.

Hashes in `summary.json` pin model bytes, population, evidence, input answer bank
and overrides. `source-pins.json` pins raw archives and extracted data files;
`source-manifest.json` records the source version and transformations. For exact
reproduction use retained bytes and Node 24.22.1 (existing runtime), not freshly
downloaded or silently upgraded corpora. No historical saved puzzle is rescored.

Limits: competition only captures one-position families, not full feedback-tree
difficulty or anagrams; wordfreq pools senses, names and registers; rarity does
not prove unfamiliarity to this player; repeat/vowel/letter terms are deliberately
simple. Population errors affect neighbour counts and positional statistics.
Next validation can compare a fixed solver's outcome distributions and a small
human play sample, keeping corpus/scoring versions separate. Neither is required
to use this review tool, and neither has been claimed here.
