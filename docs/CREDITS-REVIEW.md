# Credits screen review against bundled notices

Date: 2026-12-05. Docs only: no app text was changed. This is an agent's
reading, not legal advice. The open legal question (whether wordfreq's
CC BY-SA 4.0 reaches the derived tWordle and Bee lists) stays with the owner
(docs/TODO.md, "Licence and notices").

Screen checked: `CreditsScreen` in `app/src/main/java/dev/clean/words/MainActivity.kt`.
Notices checked: `app/src/main/assets/credits/` (`WORDFREQ-NOTICE.md`,
`CC-BY-SA-4.0.txt`, `WORDNET-LICENSE.txt`) and `app/src/main/assets/dictionaries/`
(`ENABLE-NOTICE.txt`, `SOURCE-README.md`).

## Matches

- **ENABLE.** Screen: public domain, compiled by Alan Beale with M. Cooper.
  `ENABLE-NOTICE.txt` places the list in the public domain, credits Alan Beale
  throughout and is signed "M\Cooper". The screen links the bundled notice.
- **wordfreq author and SUBTLEX.** Screen names wordfreq 3.1.1 by Robyn Speer
  and "freely available SUBTLEX lists by Marc Brysbaert and collaborators".
  This meets the two SUBTLEX conditions in the notice: credit the SUBTLEX
  authors, and keep clear that SUBTLEX is freely available.
- **CC BY-SA 4.0.** Screen says the adapted answer and common-word data is
  CC BY-SA 4.0 and links the full licence text (which carries the disclaimer).
  "Adapted" indicates modification, as the licence requires.
- **WordNet.** Screen gives "WordNet 3.0 © 2006 Princeton University" and links
  the full licence. The licence asks that its notice and disclaimer appear on
  all copies; the bundled full text satisfies that.
- **Numbers.** "2,406 selected answers" matches `WordishGeneratorTest`
  (`assertEquals(2406, bank.words.size)`). 20 themes / 201 word sets matches
  docs/CONTINUE.md.
- **"No ads, accounts, analytics or required internet."** Matches the manifest
  (no permissions) and dependencies. See docs/PRIVACY.md.

## Gaps and suggested fixes

Ordered by importance. None is implemented; each needs owner approval.

1. **AndroidX / Compose / Material 3 licence missing.** The screen says
   "Built with Kotlin, AndroidX, Jetpack Compose and Material 3" but no Apache
   License 2.0 text is bundled. Apache 2.0 asks redistributors to include a
   copy of the licence. Suggested fix: add `credits/APACHE-2.0.txt` and a
   "Apache License 2.0" button next to that line. (No new dependency or
   licence plugin is needed.)
2. **wordfreq's other attributed sources are only in the long notice.**
   OpenSubtitles data "may be used with attribution to OpenSubtitles", and
   the CC-licensed Leeds Internet Corpus, Wikipedia and ParaCrawl are listed
   as sources; Google Books Ngrams asks (not requires) acknowledgement. The
   screen links the notice that names them all, which is probably sufficient,
   but one visible sentence is safer. Suggested text: "wordfreq data draws on
   Wikipedia, OpenSubtitles 2018 (opensubtitles.org), SUBTLEX, NewsCrawl,
   GlobalVoices, Google Books Ngrams, the Leeds Internet Corpus, ParaCrawl,
   Twitter and Reddit; see the release notices."
3. **No link to the wordfreq source.** CC BY-SA attribution should give a
   URI for the material where reasonable. Suggested: add
   "github.com/rspeer/wordfreq" to the wordfreq line, matching how the ENABLE
   source is shown.
4. **Stale bundled asset.** `assets/generation/wordish/README.md` describes
   `original-shortlist-v1` with 1,387 answers and "frequency-evidence count 0",
   while runtime uses `wordish-reviewed-answers-v2` with 2,406 answers built
   with wordfreq and WordNet. It is not shown in the app but ships in the APK.
   Suggested: update it or drop it from assets at the release step.
5. **`dictionaries/SOURCE-README.md` is not linked.** It is the upstream
   dolph/dictionary README with no licence terms; harmless, noted only so the
   release step decides whether to keep shipping it.
6. **Working names.** The screen uses "tWordle", "Speling Bee", "Connektions",
   "Crossita", "Stranded" and "Word Steps", and refers to NYT. Revisit when
   R-007 names are chosen.
7. **No privacy line.** Consider adding a short "Privacy: no data collected;
   saves stay on this device" line or a link to the privacy statement once
   approved.

## Not checked

- The full CC BY-SA 4.0 and WordNet texts were not compared word for word with
  the official versions.
- No on-device view of the screen; text was read from source only.
- The app's own licence (no LICENSE file yet) and whether it must be
  compatible with CC BY-SA for the derived lists.
