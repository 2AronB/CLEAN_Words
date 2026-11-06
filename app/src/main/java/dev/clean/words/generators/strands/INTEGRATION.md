# Stranded adapter

Use `StrandsGenerator.runtimePolicy` in the shared seed and policy check. It
includes the generator and selection revisions, theme-bank version and canonical
SHA-256, supported dimensions, and production search cap.

Call `StrandsGenerator().generate(seed, recentSignatures, cancelled)` on the
generation worker. `Success` supplies `puzzle`, `signature`, and `searchSteps`.
Pass the complete puzzle snapshot to the existing save-before-open flow.
`Cancelled`, `Exhausted`, and `SearchLimit` are distinct outcomes. Explicitly
report exhaustion or a search limit through the existing error and retry UI.

Use `StrandsGenerator.semanticSignature(puzzle)` for recent saves. It supports
both generated and starter snapshots. Existing saved dailies still win. The
generated data contains the same core `StrandsPuzzle` fields, so input, resume,
history, results, and previously accepted paths keep using the existing rules.

Suggested offline credits wording. Stranded generates compact boards from 20
original theme drafts and 201 possible answer sets. The app uses no external
theme dataset. Player review of clues and difficulty is pending.
