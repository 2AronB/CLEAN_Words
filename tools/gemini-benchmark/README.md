# Gemini benchmark: Crossita clue drafting

This is a one-prompt authoring experiment using 30 existing Crossita answers
and 60 new draft clues. It sends only the [fixed prompt](crossita-prompt.txt).
Existing clues are compared locally. No app files, puzzle bank, or saves are
updated. Nothing from the response is published or imported.

Send the prompt in a fresh session with
[Gemini 3.5 Flash-Lite](https://ai.google.dev/gemini-api/docs/models/gemini-3.5-flash-lite).
On the owner's machine use the existing isolated Gemini launcher; it handles the
key. From the project root (choose a fresh output name for each run):

```powershell
$prompt = Get-Content tools/gemini-benchmark/crossita-prompt.txt -Raw -Encoding utf8
$output = pwsh -NoProfile -File $launcher -Model 'gemini-3.5-flash-lite' -Prompt $prompt
if ($LASTEXITCODE -ne 0) { throw "Gemini CLI failed with code $LASTEXITCODE" }
$result = ($output -join [Environment]::NewLine) | ConvertFrom-Json
[IO.File]::WriteAllText((Join-Path (Get-Location) 'artifacts/gemini-crossita.tsv'), $result.response)
```

Save the unedited response as UTF-8 in the ignored `artifacts/` directory.
Record model, token, and timing details when available. Run the offline checker:

```powershell
node tools/gemini-benchmark/crossita.mjs --check artifacts/gemini-crossita.tsv
```

Score the first response before asking for fixes. The script reports format
problems, rejects missing or malformed answer rows, invalid clue text, common
answer leaks, and normalized repeats (against other candidates and the local
clue bank). Mechanical eligibility is out of 60. Report whole-file format
separately; reordering or stripping a wrapper still counts as cleanup.

For each mechanically eligible clue, record **keep**, **revise**, or **drop**
with a short reason for each miss. A **keep** must pass all three:

1. **Accurate:** Clues the specified sense and part of speech; facts are correct
   and the clue contains no obvious answer derivative that the script missed.
2. **Fair:** A solver with some crossings has enough specific evidence to
   prefer this answer over plausible alternatives of the same length. Uses
   everyday language and knowledge.
3. **Ready:** Moderate rather than a bare definition, natural wording, and no
   edits needed. If both clues use the same idea, keep the stronger one and
   mark the other for revision.

Primary score: **kept as written ÷ 60**. Report mechanical eligibility,
kept/revised/dropped counts, answers with both clues kept, examples of misses,
and review time. Rejected, missing, and revised clues earn zero in the primary
score. Record repair time separately if repairs are attempted. Compare active
review and repair time with drafting the same number of usable clues; API
latency is separate. A short timed drafting sample can estimate the baseline,
but do not claim measured token or time savings without the comparison.

Pilot target: **at least 54/60 kept**, **at least 26/30 complete pairs**, and
clean TSV on the first try. Passing supports supervised drafting only. Repeat
on fresh batches before relying on it regularly, and keep player difficulty
and fairness testing separate. This pilot does not score word-review accuracy
or grid construction.
