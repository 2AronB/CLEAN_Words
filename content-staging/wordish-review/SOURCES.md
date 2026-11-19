# Sources, licenses and attribution

Access date: 2026-10-26. Exact archive/member SHA-256 values are in
[source-pins.json](source-pins.json); transformations are in
[source-manifest.json](source-manifest.json). Downloads were data only: no Python
package was installed, no new dependency or service introduced.

## wordfreq 3.1.1

Author: **Robyn Speer**. Release: 2023-11-21. Primary references:
[pinned release](https://pypi.org/project/wordfreq/3.1.1/) and
[download metadata](https://pypi.org/pypi/wordfreq/3.1.1/json).
Archive URL is retained in the manifest; SHA-256:
`7943098975f25c2a70e1151ee5a62083b14a5f86f6cc5703cc9526f716ceb408`.

The extracted English `large_en.msgpack.gz` is gzip-compressed cBpack. The Node
reader follows the released format documentation: after the header, zero-based
bucket i has Zipf=(900-i)/100. Join exact lowercase ASCII five-letter ENABLE tokens;
no multi-token, language or transliteration fallback. Missing words stay null,
not the library's default zero. Name and ordinary uses are casefolded together;
capitalization effects cannot be separated. Frequency describes word forms,
not senses, familiarity or answer quality. Release date is not corpus freshness.

**Data: CC BY-SA 4.0. Code: Apache 2.0.** The complete release README containing
data/source credits, SUBTLEX permission and bibliography is preserved in
[WORDFREQ-NOTICE.md](WORDFREQ-NOTICE.md). The code-license notice is
[WORDFREQ-LICENSE.txt](WORDFREQ-LICENSE.txt); the data-license legal text is
[CC-BY-SA-4.0.txt](CC-BY-SA-4.0.txt).

**Derivative notice:** CLEAN Words staging extracts a five-letter subset,
converts buckets to Zipf, joins lexical evidence and computes heuristic scores.
The wordfreq-derived frequency data and the derived review/scoring database
portions are offered under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/).
Redistribution must retain attribution, license and change notices, and keep
adaptations under the same license without additional restrictions. Do not imply
endorsement. This does not change the application's code license. Owner notes
are private workflow inputs; this task does not publish them.

The **current** [upstream README](https://github.com/rspeer/wordfreq) objects to
CSV conversions, including separate attribution files. That FAQ is absent from
the pinned 3.1.1 release README. This proposal relies on the release's express
CC BY-SA data terms, which allow format adaptations subject to their conditions;
it does not claim upstream endorses this TSV. Keep the complete notices/metadata
package with exports. `frequency.json` embeds attribution/license information.
Do not redistribute a bare numeric table stripped of its notices.

Underlying credits include Google Books Ngrams/Syntactic Ngrams, Leeds Internet
Corpus (University of Leeds Centre for Translation Studies), Wikipedia, ParaCrawl,
OPUS OpenSubtitles 2018/OpenSubtitles and **freely available SUBTLEX** lists by
Marc Brysbaert and collaborators, including Brysbaert and New for SUBTLEX-US.
Full credits/bibliography remain in the copied release notice. The SUBTLEX
attribution and freely-available-data statement must remain clear.

## WordNet 3.0

Copyright 2006 Princeton University, all rights reserved. Download:
[NLTK public mirror](https://raw.githubusercontent.com/nltk/nltk_data/gh-pages/packages/corpora/wordnet.zip),
identified as 3.0 by its [package record](https://raw.githubusercontent.com/nltk/nltk_data/gh-pages/packages/corpora/wordnet.xml).
Archive SHA-256:
`cbda5ea6eef7f36a97a43d4a75f85e07fccbb4f23657d27b4ccbc93e2646ab59`.
The mirror URL is mutable; retained expected hashes must fail on different bytes,
not silently bless a new download.

[Princeton's license](https://wordnet.princeton.edu/license-and-commercial-use)
permits use, modification and redistribution with the copyright, complete notice
and disclaimer on all copies/modifications, without endorsement/advertising
implications. Full notice: [WORDNET-LICENSE.txt](WORDNET-LICENSE.txt).

Transform: exact lowercase index lemmas join ranked synset offsets/glosses;
uppercase-only proper-name senses do not establish ordinary meanings. Exception
files supply morphology evidence. No WordNet code runs. Selected source glosses
are lexical evidence, not newly authored definitions. Explicit AI editorial
exception meanings are labeled separately. All joined senses/exception mappings
remain in `evidence.json`. WordNet is older lexical evidence, not frequency data
or a guarantee of ordinary usage.

## Existing ENABLE and editorial sources

Existing ENABLE SHA-256:
`3f16130220645692ed49c7134e24a18504c2ca55b3c012f7290e3e77c63b1a89`.
It supplies frozen `enable-five-v1` membership only. Preserve existing public-domain
ENABLE author notices/attribution if integrating. The historical source README
discusses a separate `popular.txt`; that file is not the bundled guess bank and
supplies no frequency evidence here. Existing 1,387 answers are AI editorial
selection. Their status and previous exclusion reasons remain visible.
New exception meanings/recommendations are labeled AI editorial; no AI-generated
numeric difficulty or invented frequency enters the estimator.

## Evaluated, not independently included: SUBTLEX-US

The [official Ghent page](https://www.ugent.be/pp/experimentele-psychologie/en/research/documents/subtlexus)
offers the 2009 US subtitle list and later PoS/Zipf data. Word counts, contextual
diversity and lowercase-only counts would help distinguish name-heavy forms.
No explicit general redistribution license was established on that landing page.
Wordfreq's permission statement covers its redistribution; this task does not
assume that it licenses an independent SUBTLEX download. No standalone SUBTLEX
table was downloaded/included. Verify suitable terms before adding one.

[FrequencyWords/OpenSubtitles 2018](https://github.com/hermitdave/FrequencyWords)
was considered as an alternative with explicit CC BY-SA content terms but was
not used. No unpinned sources are mixed into scoring.

## Proposed offline credit-screen addition

If separately authorized for integration, add source names/versions/links,
changed-data notice, license texts and required notices to offline credits before
shipping. Suggested short text, with full notices separately available offline:

> Frequency estimates: wordfreq 3.1.1 by Robyn Speer; five-letter subset and
> heuristic transformations by CLEAN Words, CC BY-SA 4.0. Includes freely
> available SUBTLEX by Marc Brysbaert and collaborators; Google Books, Leeds
> Internet Corpus, Wikipedia, ParaCrawl, OPUS OpenSubtitles/OpenSubtitles.
> Lexical meanings: WordNet 3.0, Copyright 2006 Princeton University; modified
> subset. Full source credits, WordNet disclaimer and licenses available offline.
> Existing ENABLE attribution remains available under its original notice.

This staging task does not edit the attribution screen or authorize ingestion.
