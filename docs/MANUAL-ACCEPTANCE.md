## tWordle compact-phone check — 2026-11-15

Install versionCode 23 in place, preserving data. On both phones, open Daily and
Extra and check all six rows, letter keys and Clear / Enter / Delete without
scrolling. Repeat after submitting an incomplete word, with five guesses,
in landscape and at the preferred larger text size. Check readable tile letters
and green-letter locking. Lose with six different accepted wrong guesses: the
answer must appear immediately and remain after Back, history reopen and restart.
Verify an existing unfinished puzzle resumes with its original guesses and locks.

## Speling Bee menu phone check

Open Speling Bee from Home. Check that Daily and Extra are the main choices
and Help, Extra history, Calendar, and Scores & trends are easy to find.
Open Daily and return to the menu. If an older Daily is unfinished, use its
dated shortcut and check that it resumes the saved board. Open Extra and
check that the score card and word goal are visible on the board.

## Home polish phone check

Open Home on the S24 in light and dark mode. Check that all six names and
taglines are easy to scan and the Calendar and Scores buttons fit together.
Start a Daily, return Home and check its progress mark. Open
Settings and hide or reorder a card. Verify TalkBack reads game names,
taglines and Daily status, and try larger system text.

# Word Steps solve screen — 2026-11-06

Update using `artifacts/CLEAN-Words-word-steps-results-debug.apk`. Finish a
Word Steps puzzle and check that the last changed letter stands out. Compare
your saved route with the shortest route and their step counts. Try a longer
solve as well as a solve at par. Reopen from history and confirm the highlight
and comparison return. With TalkBack, check the final correct letter cue.

# Home Settings — 2026-11-06

Install `artifacts/CLEAN-Words-settings-debug.apk` in place. Open **Settings**
from Home and try **Light**, **Dark**, and **System**. In System mode, change the
phone theme and check that Words follows it.

Under **Home layout**, move a game up, hide a different game, and return Home.
Close and reopen Words and check the order and visibility. Check the hidden
game's entry in **Calendar & history** and **Scores & trends**. Restore the
default layout and check that every card returns in the original order.

Open **Credits & licenses** offline and expand a dictionary notice. Open
**Reset app**, choose **Cancel**, then check that progress and preferences
survive. Confirm **Erase local data** only on a disposable installation with
test saves. Words should close, then reopen with no history and default settings.

# Connektions compact row and hearts — 2026-11-06

Update using `artifacts/CLEAN-Words-connektions-debug.apk`. Verify four hearts
at the start, three after the first distinct mistake, and three when repeating
that mistake. Solve a group and check that its title and underlined words fit
in one row of the original height. Tap a solved word to open its explanation.
Check long labels and two-line words with larger text.

# tWordle draft color check — 2026-11-06

Install `artifacts/CLEAN-Words-wordle-cues-debug.apk` over the existing app.
Reuse a gray-only letter in the draft to see red. Reuse a yellow letter in its
old column to see orange, then type it into an untested column. Check that a
letter with both yellow and gray feedback is treated as present. Try deleting,
locking a green letter, reopening the draft, and submitting normally. With
TalkBack, confirm the warning is announced on its tile.

# Cleaner play phone batch — 2026-11-06

Install `artifacts/CLEAN-Words-play-controls-debug.apk` as an update. Use the
following checks on the target phone, including with large text.

1. **Word Steps:** select a tile and try a valid and invalid replacement. The
   invalid letter should flash red and revert in about half a second. Check a
   dead end, then undo. On the SHIRT starter, SKIRT requires backtracking.
2. **Speling Bee:** check whole percentages on the board, in history and in
   trends. Open Help and find Instructions, Open Score Details and Completion
   Score Details. The post-score hint still unlocks after both milestones.
3. **tWordle:** check the larger letters and color feedback, and lock a green
   tile. With TalkBack, check that the tile still announces its status.
4. **Connektions:** select a previously tried set and check the warning before
   Enter. Solve a group and watch its tiles move to the top. Tap an underlined
   solved word to see its explanation. Sample several new boards for variety.
5. **Stranded:** submit distinct valid off-theme words for points. At ten points
   request highlighted cells. Earn ten more to reveal that word's route. Reopen
   midway and check that the points and hint survive. Try a diagonal path.
6. **Crossita:** move in both directions with the arrows and check that filled
   entries are skipped. Check the denser clue list and try several new boards
   for six- and seven-letter entries. Reopen an older puzzle from history.

# Next difficulty sample — pending

Use the latest version 9 APK, `artifacts/CLEAN-Words-bee-hint-debug.apk`, as an
update. Over two or three normal sessions, try fresh Crossita puzzles, a four-step
and a five-step Word Steps puzzle, and Bee with common-word scoring. Record the
game, date or puzzle title, and whether the session felt too easy, satisfying,
or too hard. For a stall or quit, note the exact clue, word or step and what
helped, if anything. Use the play-control and Bee hint checks below on this build.
Older APK names in those batches identify their original checkpoints.

# Speling Bee opening and hint phone check

Install `artifacts/CLEAN-Words-bee-score-guide-debug.apk` over the existing app.
Check that an unfinished common opening counts all previously accepted words
up to ten. In **Another puzzle**, try an invalid word and a repeat, then check
that the score locks on the tenth distinct accepted word and holds through more
play and reopening. The benchmark is the best ten common words on that board.
The invalid word and repeat should both clear the draft and show a short
reason. Check that **Speling Bee - Daily** and **Speling Bee - Extra** identify
the two boards. The opening and goal share one card, with total points beside
the goal. The opening shows how many words count and what sets 100%. Tap
**Word goal** and confirm the popup shows the board's familiar word count,
the rounded-up 70% target, and that every accepted word counts. Dismiss it and
verify the current puzzle stays open. Check that the word field is above the
hive and that Clear, Enter, Delete sit below it and above Shuffle and Show
hint. Confirm the bigger hive
fits, including on a narrower screen, and that the phone keyboard can still
enter and submit a guess. End remains below the play controls.
Check that **Shuffle letters** is teal and distinct from the hive in light and
dark themes. Before both milestones, tap the gray **Show hint** to see why it is
locked. After both, it should turn purple. Open it again to see three letters
and the number of unguessed words containing them. Guess a matching word; the
same run should show one fewer match, including after reopening the attempt.
The hint should leave the draft and score alone.

# Play controls, Crossita and Word Steps phone batch

Update the existing app using `artifacts/CLEAN-Words-word-steps-debug.apk`.
Try the new controls and puzzles in airplane mode.

1. **Speling Bee:** type part of a word and tap **Shuffle letters**. Check that
   the outer tiles move and that the center, typed letters and score stay put.
   Finish the word with the shuffled tiles and check that it is credited once.
2. **tWordle:** tap two or more green tiles from a submitted guess. Type through
   the open positions. Try Clear, Delete and unlocking a tile, then close and
   reopen midway through another guess. Check that the saved locks and draft
   match the board. Solve using a locked letter in the last position if possible.
3. **Crossita:** start several puzzles with **Another puzzle**. For clues that
   stall you, record the clue, answer, and which crossing made it click. Compare
   whether the new clue wording hits the desired challenge. Reopen an old board
   from history and confirm its clue text matches the saved puzzle.
4. **Word Steps:** try a four-step and a five-step puzzle. Attempt a word that
   changes two letters, undo a valid step, and ask for a hint after taking a
   detour. Reopen from history and finish. Check steps, target and hint use on
   the result and in **Scores & trends**.

# Scores and replayability phone batch — pending

Install `artifacts/CLEAN-Words-scores-debug.apk` over the existing app. Use
**Another puzzle** to try the new policies immediately. Check these in airplane mode:

1. Bee: submit an accepted word, open **End puzzle**, then choose **Keep playing**.
   Confirm nothing was revealed. End again and confirm. Compare the found list to
   the remaining words by length, restart, and reopen from additional-play history.
   Repeat after reaching the word goal. Verify the result keeps the goal and any
   recorded score, and Back returns to the list you opened the puzzle from.
2. Bee: ordinary points and word-goal credit accrue on every valid word. With
   the opening correction above, the score records on the tenth valid word.
   Submit more and check that the recorded score stays fixed.
3. Open **Scores & trends**. Switch games and Daily/Additional play. Verify the
   recorded common score appears in the right tab. Try larger text and dark mode.
4. Start several Stranded extras. Try turns and diagonals, resume one after closing
   the app, and note clues that feel unclear. Confirm older daily content survives.
5. Start a tWordle extra. Try a valid guess you know from an older build. Check an
   earlier daily or extra and confirm that its guesses and result still appear.
6. Leave an older daily unfinished through the real 6 a.m. rollover. Reopen it from
   the calendar. Finish it and verify that it stays on its original puzzle date.

# Crossita X1 phone review batch — pending

Install artifacts/CLEAN-Words-crossword-debug.apk as an update, without clearing
data. Choose Crossita → Another puzzle: today's existing daily may still be5×5.
Review several new7×7 boards in airplane mode. Check clue accuracy, familiar
answers, crossing support, layout variety and whether the larger solve feels
involved enough; size is not a calibrated difficulty level. Some short answers
recur in the finite original pilot; report incorrect or repetitive exact clues.

Type rapidly using the puzzle keyboard, switch to phone keyboard and paste a
whole word; fill a wrong word and confirm automatic clue advance without Check.
Delete backward across a clue boundary, tap across/down crossings, Clear one
clue and explicitly Check mistakes near the bottom/right edges. Check alone
marks errors/assistance. Finish a board, reopen history/calendar, restart midway
through another and confirm the exact clues/letters/cursor remain. Confirm older
5×5 saved puzzles/results are intact. Review light/dark, larger text, keyboard
fit and touch comfort on the actual phone. No human acceptance claimed yet.

# S1 phone acceptance — not yet performed

Bee B1 update (0.4.0-bee-opening/versionCode 4): install as update without clearing
data. Old saved daily keeps its rules; choose Another puzzle to try scoring now.
Before submitting, check first-ten instructions/provisional score. Invalid and
duplicate words must not spend slots. Resume after a few words; tenth accepted
word records the score, later words add points/goal credit without changing it.
Review history/calendar and prior-daily resume when the word goal finishes before
ten and when ten finishes before the goal. Check older v1/v2 history unchanged.
Full dictionary accepted, no extra familiarity-ratio filter: judge real score
fairness/word familiarity across several boards. Optional AI supplement is unused.
Check honeycomb, keyboard, ordered actions, light/dark/larger text and quick input.

G1 generated-play update: install artifacts/CLEAN-Words-generation-debug.apk
(0.3.0-generation/versionCode 3) as an update, preserving data. Batch checks:
old saved dailies retain content/progress; new tWordle/Bee daily and additional
play generate offline; additional play does not replace daily; Back/cancel during
generation stays put and creates no finished start; source/save failure has an
honest retry; calendar/history/restart retain the full generated snapshot.
Review representative unfamiliar words/spelling alternatives and Bee goals 9–47
for comfort/fairness. Other three games still disclose 10 repeating starters.
Exercise touch/fast typing, motion, light/dark/larger text and interruption on
the actual phone. No power-loss/incomplete-rollback or device-loss guarantee.

Initial phone playtest was received and drove F1 (FEEDBACK-01). Re-test the new
APK on the same phone without uninstalling/clearing data. In F1 new Bee puzzles
use a unified word-count goal and per-length bars; old snapshots retain rules.
Crossword now defaults to its own keyboard, with optional phone keyboard.
Extra focused checks: tWordle keyboard colors stay selectable; reveal timing
feels pleasant; rapid crossword typing/paste/backspace; auto-clue advance with
Check untouched; honeycomb targets; Strands alternate route rejection/recovery
and line visibility. Full subjective visual/keyboard acceptance remains pending.

Use the debug APK on a test device or retain existing app data when updating it.
Do not uninstall/clear storage as part of this checklist. No device-loss or
reinstall recovery is promised. The five deliberately similar names are temporary.

Batch these checks in one sitting; report game, puzzle/date and observed issue.

1. Disable connectivity before first app launch. Start each game, read Help and
   try a puzzle. Confirm controls/feedback are understandable and comfortable.
2. tWordle: enter a real five-letter guess; inspect repeated-letter feedback.
   Invalid words should explain the rejection without consuming a turn.
3. Connektions: select/deselect four words and submit; try a wrong grouping.
   Read explanations after solving. Note any equally plausible grouping that
   the game unfairly rejects, or any category requiring unexpected knowledge.
4. Speling Bee: find several words, including a repeat and a missing-center
   word. Every accepted word should count equally toward the visible count goal;
   per-length bars must update found/total. Note surprising accepted/rejected
   vocabulary. Old saved puzzles should clearly state original completion rules.
5. Stranded: select paths by tapping neighboring letters; submit, clear and
   undo. Note awkward touch targets or a valid route that appears impossible to
   recover from. Check theme clue fairness and spanning-answer understanding.
6. Mini: enter/correct letters at crossings, switch Across/Down and Check.
   Check must mark errors without deleting them. Try keyboard deletion/pasting;
   note unexpected focus movement or clipped content.
7. Leave every game unfinished. Use Back, switch apps, rotate and close/reopen.
   Confirm saved moves/entries and resumed puzzle identity. Complete a puzzle;
   opening its history should not submit it a second time.
8. Start an extra puzzle after a daily; open extra history to resume one left
   incomplete. Starting another must not overwrite existing progress. Repeats
   are explicitly expected with the ten-record development pool.
9. At a real 6 a.m. rollover (or on a disposable emulator), confirm the new daily
   appears, old daily stays open if currently playing, and "Finish previous
   puzzle?"/calendar resume original inputs under the original date. Do not change
   a personal phone's clock merely to run this test. Unstarted dates stay empty.
10. Open credits offline. Try system light/dark mode and your usual large-text
    setting; inspect board, keyboard, clues, calendar and buttons. Larger-text/
    screen-reader and older-device coverage remain incomplete until reviewed.

Ask the wife per game: too easy, effortful but satisfying, or frustrating/unfair?
Do not equate completion with enjoyment. These starter puzzles are not calibrated
3.5/5 difficulty and do not establish a near-infinite content supply.

Known S1 limits: one standard mode per game, small cycling pool, mostly direct
editorial categories/clues, simple history, no streak calculation, no backup or
export. The remaining MVP work is in TODO/FUTURE-DEVELOPMENT; this checklist
does not waive it.
## Connektions C2 phone/fairness batch — 2026-10-26

Install CLEAN-Words-connections-debug.apk as an update, preserving app data.
Existing saved dailies keep their prior boards; choose Another puzzle to try
generation immediately. Review several extra boards in one session:

- Look for tempting incomplete relationships, then assess whether the four actual
  groups resolve convincingly. Record unintended full groups/alternate solutions
  and unfamiliar senses or cultural prerequisites. Mechanical checks cannot
  decide this; difficulty and fairness remain provisional.
- Confirm selection, Clear/Enter/Delete, first/repeated wrong guesses (selection
  stays; an identical wrong set costs no additional mistake), solved-group
  explanations, recreation/restart and return through calendar/extra history.
- Check tile readability, longer explanations, scrolling and larger system text
  on the actual phone. Generated category variety is currently limited.
- Check older Wordish/Bee/Connections progress remains, Bee scoring still behaves
  as approved, and Stranded/Crossita retain their disclosed starter behavior.

Do not uninstall or clear storage. No public release acceptance is implied.
## Puzzle polish phone check

Install the latest APK over the previous build. Start with an existing Daily
and Extra and check that saved progress reopens. Repeat the following in dark
mode and with larger system text where possible.

- In tWordle, Connektions and Stranded, open Daily, Extra, history, calendar
  and scores from the shorter menus. Check that each play title names its mode.
  In tWordle, check the tall board and larger letters while entering a guess.
- In Connektions, check the longest label and the hearts after a wrong guess.
  Try several fresh boards and note categories or false leads that were too
  obvious or unfair. In Stranded, try a fresh 8×6 board and an older board.
- In Crossita, try a fresh board and navigate the clue list. Check some
  crossings, correct an entry and solve. The typing percentage should count
  the retyped letter and the outcome should reflect any use of Check.
- In Word Steps, make enough moves to scroll the route, undo a step, and
  compare both routes after a solve. Open **CLEAN philosophy** in Settings.
- Switch between Daily and Extra in scores. Check the tWordle guess histogram
  and dated average, Connektions outcomes, Crossita outcomes and typing
  percentage, and Word Steps route efficiency. Enable TalkBack and check tile
  feedback, chart values, and chart and play navigation.
