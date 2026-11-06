# Integration entry point

Use `WordishGenerator.runtimePolicy` in daily seed identity. This pins generator,
selection policy, bank version/source hash, standard profile and accepted guesses.
Initialize the source and generate on the separate generation lane; no file or
dictionary scanning belongs in Compose/input/save callbacks. The generated
Kotlin bank is reproducibly compiled from the pinned review output. Runtime needs no
download or asset parsing for Wordish.

Daily requests have no history-dependent exclusions. Additional requests pass
recent meaningful answer signatures (include answers in legacy starter snapshots).
Save the full Success.puzzle before opening it. Resume a saved daily by identity
before generating, regardless of future policy/source changes. Empty/fully
excluded banks must show exhaustion/retry, never a silent starter as success.

Retain the ENABLE notice and credit wordfreq 3.1.1 by Robyn Speer, including the
freely available SUBTLEX sources, and WordNet 3.0, Copyright 2006 Princeton
University. Make complete source notices and licenses available offline. Credit
the changed selection and distribute its answer data under CC BY-SA 4.0.
