# Eligibility policy v1

Owner confirmed on 2026-10-26:

- Broad ordinary vocabulary is welcome; flag specialist vocabulary and spelling cases.
- Allow independently established adjectives and familiar irregular forms.
- Exclude strong profanity, slurs primarily used to demean, and graphic violence
  alongside sexual explicitness. Flag ambiguous cases.
- Ordinary non-explicit meanings can justify dual-use words. Names, insults or
  uncomfortable secondary senses are not automatic exclusions. Neutral illness,
  death, disability, crime, alcohol, anatomy and conflict are not banned topics.

These are category approvals, not approval of each generated row.

## Definitions and implementation

**Ordinary English** means a current English lexical item with an independently
usable meaning. Dictionary membership and frequency are evidence, neither is proof
of ordinary use. The broad automatic screen requires an exact lowercase WordNet
3.0 lemma with an unflagged meaning and wordfreq Zipf >= 2.5 (about 0.316 occurrences
per million tokens). This is an openly chosen review threshold, not a measured
familiarity boundary. Explicit editorial lexical exceptions can bypass that
frequency screen; their actual frequency still determines scoring.

GUAVA, TAPIR, FUGUE and SPORE are explicitly retained as ordinary subject vocabulary.
ILEUM and XYLAN illustrate specialist terms needing owner review. Source gloss
domain/region markers and a small explicit domain list flag further candidates.
These screens are incomplete. Low-frequency lexical items remain Undecided;
they are not automatically non-English or Exclude. Missing lexical evidence is
also Undecided: ENABLE alone cannot establish an ordinary meaning.

**Routine inflections** add grammatical number/person/tense without an independently
established meaning: CLAWS from CLAW and SHIED from SHY are explicit examples.
For a word with no independent lowercase lemma, stripping regular s/es/ies/ed/ied/ing
and finding its base in the **whole** ENABLE lexicon yields a *probable* routine
inflection recommendation. Double-consonant ed and restored e/y are supported.
This morphology is fallible and incomplete: it does not purport to be a complete
English morphological analyzer. Rejected candidates and the inferred base remain
visible for correction, especially rare independent words missing from WordNet.

A suffix is never enough to establish a routine inflection. GLASS, SPEED, DRESS
and BRASS remain independent words. Morphology-linked WordNet lemmas such as BOXED,
LOVED, SAVED, USING and WORDS are Undecided until lexical independence is reviewed.
TIRED, MIXED, FIXED, NOTED, DRIED, MUTED and BAKED have explicit independently
established adjective meanings in the editorial exceptions. STANK, STUNK, WOMEN,
TEETH and GEESE are explicitly familiar irregular exceptions. Other WordNet
exception mappings are review flags; an irregular form is not automatically familiar.

**Archaic** means the surviving standalone sense/spelling is obsolete or dated,
not merely that its referent is historical. SOOTH and the adverb NEEDS (as in
"must needs") are explicit exclusions. All available lowercase WordNet meanings
marked archaic/obsolete/old-fashioned also yield a recommendation to exclude.
NEEDS as a regular plural/verb is not an independent current answer sense.
Current independent meanings defeat blanket archaic classification. Source
labels and the explicit list are not an exhaustive historical dictionary.

**Explicit content** covers words whose primary use is strong profanity, a
demeaning slur, an explicit sexual act/object or a graphic bodily-violence
description. DILDO and PORNO are explicit sexual-object/media exclusions; SHITS
is strong profanity. Exact-word exclusions and gloss markers are visible in
`tools/wordish-review/model.mjs`. The source glossary screening is deliberately
separate from numeric difficulty and is not a complete moderation dictionary.

VIXEN (fox), SCALP (head skin), BLIND (sight/window covering), BOOZE (drink), CRIME
(unlawful act), SKULL and WIDOW are explicitly retained ordinary meanings. Other
words with an unambiguous ordinary sense and sensitive secondary meanings may
be Include, labeled `ordinary dual-use word` (LIGHT is an example). SPUNK, GIPSY,
IDIOT, MAMMY and similar culturally or regionally ambiguous cases are Undecided,
with their ordinary meanings preserved where available. Neutral anatomy is not
automatically explicit; uncertain source senses remain reviewable.

**Spelling and regional ambiguity** affects fairness, not moral suitability.
VELDT, TEPEE, WRACK, SABER, MOULD, DEBUT and MELEE are flagged for variants,
regional use or accent removal; none is automatically banned. Recommendation:
resolve variants consistently before integration and test them with the intended
player. There is no blanket ban on loanwords, informal English, names with common
lowercase senses, technical-looking letter patterns, S endings or ED endings.

Machine proposals can miss rare words, label neutral senses too conservatively,
or admit specialist words lacking domain markers. Every such judgment is labeled
as a proposal and can be overridden without discarding source evidence.
