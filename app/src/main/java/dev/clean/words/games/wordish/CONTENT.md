# Wordish content and provenance

## Reviewed answer bank

New starts use the 2,406-answer `wordish-reviewed-answers-v2` bank. It incorporates
owner review decisions, wordfreq 3.1.1 usage evidence and WordNet 3.0 lexical
evidence. The standard game keeps six guesses and uses `enable-five-v1` guess
eligibility. Old starts use their saved answers. See the generator README and
integration notes for reproducibility and attribution. Player difficulty remains
uncalibrated.

Ten original answer selections: APPLE, CRANE, PLANT, BRICK, SHORE, LIGHT, MUSIC,
DREAM, FLUTE, GHOST. Selected for CLEAN Words on 2026-10-25 as familiar words;
not taken from a proprietary answer sequence. Difficulty is not calibrated.

Accepted guesses: 8,636 distinct uppercase five-letter ASCII entries derived
from the bundled ENABLE enable1.txt, version enable-five-v1. Original ENABLE
word list is public domain according to the bundled ENABLE-NOTICE.txt, attributed
there to Alan Beale. Retain the parent app's offline dataset credits and notice.

Source SHA-256:
3f16130220645692ed49c7134e24a18504c2ca55b3c012f7290e3e77c63b1a89

Transformation is reproducible with tools/prepare-wordish-dictionary.mjs. It
filters lowercase ASCII five-letter lines, uppercases, deduplicates and sorts.
The generated Kotlin contains small chunks to avoid JVM constant-string limits.
The input asset and notice are maintained by the primary agent; this game does
not access a network service or Android asset API during validation/play.

The guess dictionary is intentionally broader than the ten familiar answers;
ENABLE contains uncommon and potentially sensitive words. Inclusion as a valid
guess is not endorsement or eligibility as a future answer. This is a finite
starter answer bank, not unlimited unique content. Repeats and archive/daily
identity are managed by the parent app, not this module.

Device fairness acceptance is pending. Preserve dictionary versions and existing
puzzle snapshots when upgrading content.
