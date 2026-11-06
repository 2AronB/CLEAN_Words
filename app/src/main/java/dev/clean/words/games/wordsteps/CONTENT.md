# Word Steps v1

Change exactly one letter at a time to turn a five-letter start into a target.
Both the endpoints and every intermediate word belong to the 2,406-word
`wordish-reviewed-answers-v2` bank already bundled for tWordle. Its source
SHA-256 is `5b5d5589013e4fe87372e22de9fe9143946467f53a42d7aee324b9f75ce43732`.
See the tWordle source report and the app's offline notices for ENABLE,
wordfreq 3.1.1, WordNet 3.0 and the adapted word data under CC BY-SA 4.0.
No separate puzzle bank, authoring service, download or dependency is needed.

The graph joins words that match in four positions. A breadth-first search
measures each shortest route and counts whether it has an alternative of the
same length. The generator picks a start and target using the request seed.
Each pair has a shortest route of four or five changes and at least two routes
of that length using words the app can suggest. Pair novelty ignores direction.
The board shows the shortest-route length as a target, and longer ladders also
count as solves. Undo removes a step, re-entering an earlier adjacent word
trims the loop, and the recorded score counts steps in the final ladder.

`word-steps-suggestions-v1` keeps BITCH, CHINK, GIPSY, GYPSY and SQUAW out of
app-generated endpoints and hints. Those words remain valid when entered by
the player. The hint searches from the current word, even after a detour, and
marks the attempt assisted if it reveals a word. If the search can provide no
suggestion, it offers Undo. The full graph still establishes the actual
shortest route, so a user-entered word cannot shorten the displayed target.

Independent neighbor substitution and breadth-first search over the bundled
words found 9,499 unordered qualifying pairs, with 3,611 at four moves and
5,888 at five. These are structural measures. Familiarity and whether the
four- and five-step games feel moderately challenging need player feedback.

Each snapshot pins the endpoints, shortest length, lexicon and suggestion
policy. Saved attempts retain the original graph policy and history. If the
tWordle bank changes later, retain these exact v1 words for saved Word Steps
attempts. The starter fixtures are ten original pair selections from the same
graph. For example, SHIRT → SHORT → SHORE → STORE → STONE takes four changes.
