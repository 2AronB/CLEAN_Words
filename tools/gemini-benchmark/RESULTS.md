# Crossita pilot results — 2026-11-07

Gemini 3.5 Flash-Lite used one API request through the owner's isolated CLI
0.67.0 launcher. The CLI reported 10.2 seconds of API latency, 13.4 seconds
end to end, 6,501 input tokens (including CLI context), 435 candidate tokens,
4,540 thought tokens and zero tool calls. The unedited response and run stats
are in ignored local files `artifacts/gemini-crossita.tsv` and
`artifacts/gemini-crossita-run.json`.

| Measure | Result | Target |
| --- | ---: | ---: |
| Mechanical eligibility | 60/60 | Clean TSV, achieved |
| Kept as written | 6/60 (10%) | 54/60 |
| Answers with both clues kept | 0/30 | 26/30 |

One editorial pass with the answer key: 6 keep, 51 revise, 3 drop. Review was
roughly 1–2 minutes for the first pass; no timed drafting or repair comparison
was performed. These are editorial judgments; no player solve or calibrated
difficulty measurement was done. Results cover this prompt and run. No clue
was imported into Crossita.

The main miss was style. “Mammal with leathery wings” is accurate for BAT but
reads like a definition. The two AGE clues both rely on counting cake candles.
“Invisible atmospheric layer” implies AIR is a layer. In contrast,
“Tuxedo-patterned waddling bird” (PENGUIN) gives a recognizable visual and an
extra confirming detail in plain language.

Keep local code in charge of deterministic puzzle checks. Before trying more
clue generation, try evidence-backed tWordle candidate triage with a held-out
set of prior owner decisions. Measure precision for proposed keeps and report
how many words were deferred; otherwise a model can look accurate by deferring
everything. Only send a small approved or synthetic batch, and use local
dictionary and policy evidence for the final decision. For a second clue
pilot, use examples of the requested contextual style and compare the rate
of keepable clues and editing time against this baseline.

| Answer | A | B |
| --- | --- | --- |
| ACT | Revise: plain synonym | Revise: plain synonym |
| AGE | Keep: familiar birthday convention | Revise: same candle cue |
| AIR | Drop: air is not a layer | Revise: the hike adds no useful cue |
| ANT | Keep: picnic image | Revise: unclear image of a subterranean hill |
| ASH | Keep: familiar fireplace cleanup context | Revise: same hearth residue cue |
| BAT | Revise: direct traits | Revise: direct traits |
| BOW | Revise: awkward and direct | Revise: direct description |
| BUS | Revise: direct and stilted | Keep: familiar school transport cue |
| CAN | Revise: direct description | Revise: direct description |
| CAP | Revise: direct description | Revise: direct description |
| BAND | Revise: direct synonym with a setting attached | Revise: direct description |
| BARK | Keep: apt skin metaphor | Revise: direct description |
| BEAM | Revise: direct description | Revise: direct and stilted |
| BEAR | Revise: WOLF also fits | Revise: direct traits |
| BOOK | Revise: direct and stilted | Revise: direct description |
| CRANE | Revise: direct description | Revise: direct and near the same angle |
| LIGHT | Revise: direct synonym | Revise: direct synonym |
| SCALE | Revise: direct and stilted | Revise: direct description |
| TRAIN | Revise: direct description | Revise: direct description |
| WATER | Revise: direct traits | Revise: terse description by examples |
| ANCHOR | Revise: overly specific shape and direct wording | Revise: direct and stilted |
| BRIDGE | Revise: direct description | Revise: direct subtype synonym |
| CANDLE | Revise: direct and stilted | Revise: direct description |
| GARDEN | Revise: direct description | Revise: same plot and plant cue |
| KETTLE | Revise: wording implies the tea itself is boiled in it | Revise: direct description |
| PENCIL | Revise: direct and stilted | Revise: direct description |
| COMPASS | Revise: direct description | Drop: a dial could be part of several instruments |
| DOLPHIN | Revise: SEA LION also fits | Revise: broad and direct |
| LANTERN | Revise: unnatural wording | Drop: an outdoor fixture can be fixed in place |
| PENGUIN | Keep: distinctive visual and gait | Revise: broad traits and restrictive habitat |
