package dev.clean.words

import android.content.pm.PackageManager
import android.os.SystemClock
import android.view.KeyEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.clean.words.core.*
import dev.clean.words.games.bee.*
import dev.clean.words.games.connections.*
import dev.clean.words.games.crossword.*
import dev.clean.words.games.strands.*
import dev.clean.words.games.wordish.*
import dev.clean.words.games.wordsteps.WordStepsRules
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.time.Instant
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class OfflineIntegrationTest {
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private val context get() = instrumentation.targetContext

    @Test fun allStarterPuzzlesCompleteThroughRulesAndPersistOnAndroid() {
        val store = AtomicLibraryStore(File(context.cacheDir, "s1-test-${UUID.randomUUID()}"))
        var library = Library()
        assertEquals(emptyList<String>(), GameRegistry.contentErrors())
        GameRegistry.games.forEach { game ->
            assertEquals(10, game.puzzles.size)
            game.puzzles.forEach { record ->
                val now = Instant.now().toString()
                var attempt = Attempt(UUID.randomUUID().toString(), game.id, PuzzleMode.EXTRA, null, record,
                    startedAt = now, updatedAt = now, result = game.result(record, emptyMap()))
                fun persist(state: Map<String,String>) {
                    attempt = AttemptRules.update(attempt, state, game, Instant.now())
                    library = AttemptRules.upsert(library, attempt)
                    store.save(library)
                    val restored = store.load()
                    assertFalse(restored.blocked)
                    assertEquals(library, restored.library)
                }
                when (game.id) {
                    "wordish" -> {
                        var state = emptyMap<String,String>()
                        WordishRules.answer(record).forEach { state = WordishRules.input(record, state, it); persist(state) }
                        persist(WordishRules.submit(record, state))
                    }
                    "connections" -> {
                        var state = emptyMap<String,String>()
                        repeat(4) { group ->
                            repeat(4) { tile -> state = ConnectionsRules.select(state, group * 4 + tile); persist(state) }
                            state = ConnectionsRules.submit(record, state); persist(state)
                        }
                    }
                    "bee" -> {
                        val board = BeePuzzle.from(record)
                        var state = BeeState()
                        board.goalWords.forEach { word -> state = BeeRules.submit(board, state, word); persist(state.toMap()) }
                    }
                    "strands" -> {
                        val board = StrandsPuzzle.from(record)
                        var state = StrandsState()
                        board.answers.forEach { answer ->
                            answer.path.forEach { cell -> state = StrandsRules.tap(board, state, cell); persist(state.toMap()) }
                            state = StrandsRules.submit(board, state); persist(state.toMap())
                        }
                    }
                    "crossword" -> {
                        val board = CrosswordRules.board(record)!!
                        var state = emptyMap<String,String>()
                        board.grid.forEachIndexed { index, letter -> if (letter != '#') {
                            state = CrosswordRules.enter(board, state, index, letter.toString()); persist(state)
                        } }
                    }
                    "wordsteps" -> {
                        var state = emptyMap<String, String>()
                        requireNotNull(WordStepsRules.shortestRoute(record)).drop(1).forEach { word ->
                            state = WordStepsRules.submit(record, state, word)
                            persist(state)
                        }
                    }
                }
                assertEquals("${game.id}/${record.id}", PlayStatus.COMPLETED, attempt.result.status)
                assertNotNull(attempt.completedAt)
                assertEquals(record, store.load().library!!.attempts.first { it.id == attempt.id }.puzzle)
            }
        }
        assertEquals(60, library.attempts.size)
        assertTrue(library.attempts.all { it.result.status == PlayStatus.COMPLETED })
    }

    @Test fun manifestRequiresNoInternetOrOtherRuntimePermissionsAndCreditsAreBundled() {
        @Suppress("DEPRECATION")
        val info = context.packageManager.getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
        assertTrue(info.requestedPermissions.orEmpty().none { it == "android.permission.INTERNET" })
        assertTrue(info.requestedPermissions.orEmpty().none { permission ->
            @Suppress("DEPRECATION")
            (context.packageManager.getPermissionInfo(permission, 0).protectionLevel and 0xf) == 1
        })
        assertTrue(context.assets.open("dictionaries/ENABLE-NOTICE.txt").bufferedReader().use { it.readText() }.contains("Public Domain"))
    }

    @Test fun allSixBoardsNavigateRenderAndSurviveActivityRecreation() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            // The cold API-37 emulator can show a System UI ANR unrelated to this app.
            if (has("System UI isn't responding")) click("Wait", exact = true)
            eventually("home") { has("A little word time.") }
            GameRegistry.games.forEach { game ->
                click(game.title)
                eventually("${game.title} hub") { has("Stay a little longer") }
                val dailyLabel = when {
                    has("Play today's puzzle") -> "Play today's puzzle"
                    has("Continue today's puzzle") -> "Continue today's puzzle"
                    else -> "View today's result"
                }
                click(dailyLabel)
                val boardMarker = when (game.id) {
                    "wordish" -> "correct place"; "connections" -> "Mistakes remaining";
                    "bee" -> "Center letter:"; "strands" -> "theme words"; "wordsteps" -> "Target word"; else -> "Tap a square or clue"
                }
                eventually("${game.title} actual board") { has(boardMarker) }
                eventually("game help") { has("Help") }
                click("Help")
                eventually("help dialog") { has("Got it") }
                click("Got it")
                scenario.recreate()
                eventually("restored ${game.title}") { has(game.title) && has("Daily ·") }
                instrumentation.sendKeyDownUpSync(KeyEvent.KEYCODE_BACK)
                eventually("hub") { has("Another puzzle") }
                instrumentation.sendKeyDownUpSync(KeyEvent.KEYCODE_BACK)
                eventually("home") { has("A little word time.") }
            }
            // Touch input is real Compose accessibility interaction, then check app-private disk state.
            click("tWordle")
            eventually("tWordle hub") { has("Stay a little longer") }
            click("Another puzzle")
            eventually("tWordle board") { has("correct place") }
            click("A", exact = true)
            eventually("saved typed letter") {
                AtomicLibraryStore(File(context.filesDir, "play-library")).load().library?.attempts
                    ?.any { it.gameId == "wordish" && it.mode == PuzzleMode.EXTRA && it.state["draft"] == "A" } == true
            }
            scenario.recreate()
            eventually("restored draft") { has("A", exact = true) }
        }
    }

    @Test fun allSixGeneratedGamesStartThroughUiAndResumeTheirFrozenContent() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            eventually("home") { has("A little word time.") }
            GameRegistry.games.forEach { game ->
                click(game.title)
                eventually("hub") { has("Stay a little longer") }
                val dailyLabel = when {
                    has("Play today's puzzle") -> "Play today's puzzle"
                    has("Continue today's puzzle") -> "Continue today's puzzle"
                    else -> "View today's result"
                }
                click(dailyLabel)
                eventually("daily board") { has(when(game.id) {"wordish" -> "correct place"; "bee" -> "Center letter:"; "crossword" -> "Tap a square or clue"; "strands" -> "theme words"; "wordsteps" -> "Target word"; else -> "Mistakes remaining"}) }
                instrumentation.sendKeyDownUpSync(KeyEvent.KEYCODE_BACK)
                eventually("daily hub") { has("Another puzzle") }
                click("Another puzzle")
                eventually("${game.id} generated board") {
                    if (has("Generated locally · provisional content quality")) true
                    else { scroll(backward = true); false }
                }
                val disk = AtomicLibraryStore(File(context.filesDir, "play-library"))
                val attempt = disk.load().library!!.attempts.last { it.gameId == game.id && it.mode == PuzzleMode.EXTRA }
                assertNotNull(attempt.puzzle.data["generator"])
                val signature = OfflinePuzzleGeneration { "unused" }.signature(game.id, attempt.puzzle)
                assertNotNull(signature)
                if (game.id == "wordish") {
                    val answer = WordishRules.answer(attempt.puzzle)
                    val guess = WordishDictionary.words.first { word -> word != answer && word.indices.any { word[it] == answer[it] } }
                    val green = guess.indices.filter { guess[it] == answer[it] }
                    guess.forEach { click(it.toString(), exact = true) }
                    click("Enter", exact = true)
                    green.forEach { index -> click("Lock ${guess[index]} in column ${index + 1}", exact = true) }
                    val unlocked = answer.indices.filter { it !in green }
                    unlocked.take(1).forEach { click(answer[it].toString(), exact = true) }
                    val filled = green + unlocked.first()
                    val expected = answer.mapIndexed { index, letter -> if (index in filled) letter else '_' }.joinToString("")
                    eventually("locked draft persisted") {
                        val saved = disk.load().library!!.attempts.first { it.id == attempt.id }
                        WordishRules.draftCells(attempt.puzzle, saved.state) == expected &&
                            saved.state["locks"] == green.joinToString("")
                    }
                } else if (game.id == "bee") {
                    val board = BeePuzzle.from(attempt.puzzle)
                    val word = board.goalWords.minBy { it.length }
                    click(word.first().toString(), exact = true)
                    eventually("first Bee letter saved") {
                        BeeState.from(disk.load().library!!.attempts.first { it.id == attempt.id }.state).entry == word.take(1)
                    }
                    val before = beeTileOrder(board)
                    assertEquals(6, before.size)
                    click("Shuffle letters", exact = true)
                    eventually("six outer tiles changed order") {
                        val after = beeTileOrder(board)
                        if (after.size != 6) { scroll(backward = true); false }
                        else after.toSet() == before.toSet() && after != before
                    }
                    word.drop(1).forEach { click(it.toString(), exact = true) }
                    click("Enter word", exact = true)
                    eventually("generated Bee word accepted and saved") {
                        word in BeeState.from(disk.load().library!!.attempts.first { it.id == attempt.id }.state).found
                    }
                } else if (game.id == "crossword") {
                    val board = requireNotNull(CrosswordRules.board(attempt.puzzle))
                    assertEquals(7, board.width); assertEquals(7, board.height)
                    assertTrue(board.entries().size >= 10)
                    click("Q", exact = true)
                    val expected = CrosswordInput.type(board, attempt.state, "Q")
                    eventually("generated crossword letter and cursor saved") {
                        val state = disk.load().library!!.attempts.first { it.id == attempt.id }.state
                        CrosswordRules.cells(board, state) == CrosswordRules.cells(board, expected) &&
                            CrosswordInput.selected(board, state) == CrosswordInput.selected(board, expected)
                    }
                } else if (game.id == "strands") {
                    val board = StrandsPuzzle.from(attempt.puzzle)
                    val first = board.answers.first()
                    first.path.forEachIndexed { index, cell ->
                        click("Row ${cell / board.columns + 1}, column ${cell % board.columns + 1}, letter ${board.letters[cell]}")
                        eventually("selected route cell ${index + 1}") {
                            StrandsState.from(disk.load().library!!.attempts.first { it.id == attempt.id }.state).selected == first.path.take(index + 1)
                        }
                    }
                    click("Enter", exact = true)
                    eventually("generated theme word accepted and saved") {
                        StrandsState.from(disk.load().library!!.attempts.first { it.id == attempt.id }.state).found.singleOrNull()?.word == first.word
                    }
                } else if (game.id == "wordsteps") {
                    val route = requireNotNull(WordStepsRules.shortestRoute(attempt.puzzle))
                    assertEquals(attempt.puzzle.data.getValue("par").toInt(), route.size - 1)
                    click("Show next step", exact = true)
                    setWordField(route[1])
                    click("Add step", exact = true)
                    eventually("Word Steps move and hint saved") {
                        val saved = disk.load().library!!.attempts.first { it.id == attempt.id }
                        WordStepsRules.route(attempt.puzzle, saved.state) == route.take(2) && saved.result.assisted
                    }
                } else {
                    val groups = ConnectionsRules.groups(attempt.puzzle)
                    val triple = attempt.puzzle.data.getValue("decoy.0.members").split('|')
                    val wrong = triple + groups.flatMap { it.words }.first { it !in triple }
                    repeat(2) {
                        wrong.forEachIndexed { index, word ->
                            click(word, exact = true)
                            eventually("selected wrong-set tile ${index + 1}") {
                                ConnectionsRules.selection(disk.load().library!!.attempts.first { it.id == attempt.id }.state).size == index + 1
                            }
                        }
                        click("Enter", exact = true)
                        eventually("same wrong set counts once") {
                            val state = disk.load().library!!.attempts.first { it.id == attempt.id }.state
                            ConnectionsRules.mistakes(state).size == 1 &&
                                ConnectionsRules.selection(state).size == 4
                        }
                        click("Clear", exact = true) // wrong submissions preserve selection under existing rules
                        eventually("selection cleared before next submission") {
                            ConnectionsRules.selection(disk.load().library!!.attempts.first { it.id == attempt.id }.state).isEmpty()
                        }
                    }
                    groups.first().words.forEach { click(it, exact = true) }
                    click("Enter", exact = true)
                    eventually("generated group solved and saved") {
                        ConnectionsRules.solved(disk.load().library!!.attempts.first { it.id == attempt.id }.state) == setOf(0)
                    }
                }
                val beforeRecreate = disk.load().library!!.attempts.first { it.id == attempt.id }
                scenario.recreate()
                eventually("restored generated content") {
                    if (has("Generated locally · provisional content quality")) true
                    else { scroll(backward = true); false }
                }
                instrumentation.uiAutomation.takeScreenshot()?.let { screenshot ->
                    java.io.FileOutputStream(File(context.cacheDir, "generation-${game.id}.png")).use {
                        assertTrue(screenshot.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it))
                    }
                    screenshot.recycle()
                }
                assertEquals(attempt.puzzle, disk.load().library!!.attempts.first { it.id == attempt.id }.puzzle)
                assertEquals(beforeRecreate.state, disk.load().library!!.attempts.first { it.id == attempt.id }.state)
                instrumentation.sendKeyDownUpSync(KeyEvent.KEYCODE_BACK)
                eventually("hub after generated play") { has("Another puzzle") }
                instrumentation.sendKeyDownUpSync(KeyEvent.KEYCODE_BACK)
                eventually("home after generated play") { has("A little word time.") }
            }
            click("Calendar & history")
            eventually("calendar") { has("Started daily puzzles") }
            click("tWordle", exact = true)
            val today = AttemptRules.puzzleDate(Instant.now(), java.time.ZoneId.systemDefault())
            click("Daily · $today", exact = true)
            eventually("frozen daily reopened from calendar") { has("correct place") && has("Daily · $today") }
            scenario.recreate()
            eventually("calendar-opened daily restored") { has("correct place") && has("Daily · $today") }
        }
    }

    @Test fun beeOpeningRecordsTenThroughUiAndKeepsScoreDuringExplorationAndHistory() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            eventually("home") { has("A little word time.") }
            click("Speling Bee")
            eventually("Bee hub") { has("Stay a little longer") }
            click("Another puzzle")
            eventually("active common opening") { has("Common opening 0/10") }
            val disk = AtomicLibraryStore(File(context.filesDir, "play-library"))
            val attempt = disk.load().library!!.attempts.last { it.gameId == "bee" && it.mode == PuzzleMode.EXTRA }
            val board = BeePuzzle.from(attempt.puzzle)
            assertTrue(board.commonOpening)
            fun saved() = disk.load().library!!.attempts.first { it.id == attempt.id }
            fun submit(word: String, expectedCount: Int) {
                setWordField(word)
                eventually("draft persisted") { BeeState.from(saved().state).entry == word }
                click("Enter word", exact = true)
                eventually("accepted count $expectedCount") {
                    val state = BeeState.from(saved().state)
                    state.acceptedOrder.orEmpty().size == expectedCount && (state.entry.isEmpty() || state.message.isNotEmpty())
                }
            }
            val ten = BeeOpening.bestTen(board, board.commonWords)
            val uncommon = (board.validWords - board.commonWords).first()
            submit("ZZZZ", 0)
            submit(uncommon, 1)
            assertEquals(0, AttemptPresentation.inspect(saved()).opening!!.words.size)
            submit(ten.first(), 2)
            submit(ten.first(), 2) // duplicate spends no additional opening slot
            ten.drop(1).take(7).forEachIndexed { index, word -> submit(word, index + 3) }
            assertEquals(listOf(uncommon) + ten.take(8), BeeState.from(saved().state).acceptedOrder)
            scenario.recreate()
            eventually("restored eight-word opening") { has("Common opening 8/10") }
            ten.drop(8).forEachIndexed { index, word -> submit(word, index + 10) }
            val recorded = requireNotNull(AttemptPresentation.inspect(saved()).opening)
            assertTrue(recorded.recorded); assertEquals("100.00", recorded.percent.toPlainString())
            val more = board.validWords.filter { it !in ten && it != uncommon }.sorted().take(2)
            more.forEachIndexed { index, word -> submit(word, index + 12) }
            val explored = saved()
            val after = requireNotNull(AttemptPresentation.inspect(explored).opening)
            assertEquals(recorded.words, after.words); assertEquals(recorded.percent, after.percent)
            assertTrue(after.allWordPoints > recorded.allWordPoints)
            val order = listOf(uncommon) + ten + more
            assertEquals(order, BeeState.from(explored.state).acceptedOrder)
            scenario.recreate()
            eventually("restored recorded opening") { has("Common opening: 100.00%") }
            instrumentation.uiAutomation.takeScreenshot()?.let { screenshot ->
                java.io.FileOutputStream(File(context.cacheDir, "bee-opening-recorded.png")).use {
                    assertTrue(screenshot.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it))
                }
                screenshot.recycle()
            }
            instrumentation.sendKeyDownUpSync(KeyEvent.KEYCODE_BACK)
            eventually("hub") { has("Another puzzle") }
            click("Additional-play history")
            eventually("recorded opening in history") { has("Common-word score: 100.00% · recorded") }
            click("Common-word score: 100.00% · recorded", exact = true)
            eventually("same opening reopened") { has("Common opening: 100.00%") }
            assertEquals(explored.puzzle, saved().puzzle)
            assertEquals(order, BeeState.from(saved().state).acceptedOrder)

            click("End puzzle", exact = true)
            click("Keep playing", exact = true)
            assertFalse(BeeState.from(saved().state).ended)
            click("End puzzle", exact = true)
            click("End and show words", exact = true)
            eventually("remaining words revealed after disk save") { BeeState.from(saved().state).ended && has("Remaining words") }
            assertFalse(has("Enter word"))
            val ended = saved()
            assertEquals(order, BeeState.from(ended.state).acceptedOrder)
            assertEquals(recorded.percent, AttemptPresentation.inspect(ended).opening!!.percent)
            scenario.recreate()
            eventually("remaining words after recreation") { has("Remaining words") }
            assertEquals(ended, saved())
            instrumentation.sendKeyDownUpSync(KeyEvent.KEYCODE_BACK)
            eventually("returned to extra history") { has("Additional play") }
            instrumentation.sendKeyDownUpSync(KeyEvent.KEYCODE_BACK)
            eventually("returned to Bee hub") { has("Another puzzle") }
            click("Scores & trends", exact = true)
            click("Additional play", exact = true)
            eventually("recorded common score in trends") { has("Common-word scores") && has("100%", exact = true) }
        }
    }

    @Test fun beeHintUnlocksAfterBothMilestonesAndReopensWithTheSameWord() {
        val disk = AtomicLibraryStore(File(context.filesDir, "play-library"))
        val engine = OfflinePuzzleGeneration { path -> context.assets.open(path).bufferedReader().use { it.readText() } }
        val now = Instant.now()
        val zone = java.time.ZoneId.systemDefault()
        val date = AttemptRules.puzzleDate(now, zone)
        val record = (0L..20L).asSequence().map { seed ->
            val request = GenerationRequest("bee", PuzzleMode.EXTRA, date, seed, "hint-fixture", engine.policy("bee"))
            (engine.generate(request) { false } as GenerationOutcome.Ready).puzzle
        }.first { record ->
            val board = BeePuzzle.from(record)
            board.commonWords.size > 10 && (board.validWords - board.commonWords).size >= board.wordTarget
        }.copy(title = "Bee hint test ${now.toEpochMilli()}")
        val board = BeePuzzle.from(record)
        val library = requireNotNull(disk.load().library)
        val attempt = AttemptRules.createSnapshot(library, BeeGame, PuzzleMode.EXTRA, record, now, zone)
        val shortCommon = board.commonWords.sortedBy(String::length).take(10)
        val goalOnly = ((board.validWords - board.commonWords).take(board.wordTarget) + shortCommon.take(9))
            .fold(BeeState()) { state, word -> BeeRules.submit(board, state, word) }
        val before = AttemptRules.update(attempt, goalOnly.toMap(), BeeGame, now)
        disk.save(AttemptRules.upsert(library, before))
        fun saved() = disk.load().library!!.attempts.single { it.id == attempt.id }
        fun showHintText(text: String) {
            repeat(12) { step ->
                instrumentation.waitForIdleSync()
                if (android.os.Build.VERSION.SDK_INT >= 33) instrumentation.uiAutomation.clearCache()
                if (has(text, exact = true)) return
                scroll(backward = step >= 6)
                SystemClock.sleep(300)
            }
            assertTrue("Hint text was not visible: $text", has(text, exact = true))
        }
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            eventually("home") { has("A little word time.") }
            click("Speling Bee")
            click("Additional-play history")
            click(record.title, exact = true)
            eventually("hint fixture opened at nine common words") { has("Common opening 9/10") }
            showHintText("Hint unlocks after the opening score and word goal.")
            assertNull(saved().state["hintWord"])
            setWordField(shortCommon.last())
            click("Enter word", exact = true)
            eventually("both milestones reached") { AttemptPresentation.inspect(saved()).opening?.recorded == true }
            val scored = saved()
            val expected = requireNotNull(BeeRules.availableHint(board, BeeState.from(scored.state)))
            click("Show hint", exact = true)
            eventually("hint saved") { saved().state["hintWord"] == expected }
            showHintText("Hint: $expected")
            assertEquals(scored.result, saved().result)
            assertEquals(scored.completedAt, saved().completedAt)
            scenario.recreate()
            eventually("hint fixture reopened") { has("Common opening:") }
            showHintText("Hint: $expected")
        }
    }

    private fun setWordField(word: String) {
        fun editable(node: AccessibilityNodeInfo?): AccessibilityNodeInfo? {
            if (node == null) return null
            if (node.isVisibleToUser && node.isEditable) return node
            repeat(node.childCount) { editable(node.getChild(it))?.let { found -> return found } }
            return null
        }
        repeat(15) {
            val field = editable(instrumentation.uiAutomation.rootInActiveWindow)
            if (field != null) {
                val args = android.os.Bundle().apply {
                    putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, word)
                }
                if (field.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)) return
            }
            scroll(); SystemClock.sleep(100)
        }
        error("Word input field unavailable")
    }

    private fun beeTileOrder(board: BeePuzzle): List<Char> {
        if (android.os.Build.VERSION.SDK_INT >= 33) instrumentation.uiAutomation.clearCache()
        val cells = mutableMapOf<Char, android.graphics.Rect>()
        fun collect(node: AccessibilityNodeInfo?) {
            if (node == null) return
            val letter = node.contentDescription?.toString()?.singleOrNull()
            if (node.isVisibleToUser && letter != null && letter in board.letters && letter != board.center) {
                cells[letter] = android.graphics.Rect().also(node::getBoundsInScreen)
            }
            repeat(node.childCount) { collect(node.getChild(it)) }
        }
        collect(instrumentation.uiAutomation.rootInActiveWindow)
        return cells.entries.sortedWith(compareBy({ it.value.centerY() }, { it.value.centerX() })).map { it.key }
    }

    private fun has(text: String, exact: Boolean = false) = find(text, exact) != null
    private fun find(text: String, exact: Boolean = false): AccessibilityNodeInfo? {
        fun visit(node: AccessibilityNodeInfo?): AccessibilityNodeInfo? {
            if (node == null) return null
            val value = node.text?.toString().orEmpty()
            if ((if (exact) value == text else value.contains(text)) && node.isVisibleToUser) return node
            repeat(node.childCount) { index -> visit(node.getChild(index))?.let { return it } }
            return null
        }
        return visit(instrumentation.uiAutomation.rootInActiveWindow)
    }
    private fun scroll(backward: Boolean = false): Boolean {
        fun visit(node: AccessibilityNodeInfo?): Boolean {
            if (node == null) return false
            if (node.isScrollable && node.performAction(if (backward) AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD else AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)) return true
            repeat(node.childCount) { if (visit(node.getChild(it))) return true }
            return false
        }
        return visit(instrumentation.uiAutomation.rootInActiveWindow)
    }
    private fun click(text: String, exact: Boolean = false) {
        fun clickableMatch(node: AccessibilityNodeInfo?): AccessibilityNodeInfo? {
            if (node == null) return null
            val values = listOf(node.text?.toString().orEmpty(), node.contentDescription?.toString().orEmpty())
            if (node.isVisibleToUser && values.any { if (exact) it == text else it.contains(text) }) {
                var target: AccessibilityNodeInfo? = node
                while (target != null && !target.isClickable) target = target.parent
                if (target != null && target.isVisibleToUser && target.isEnabled) return target
            }
            repeat(node.childCount) { clickableMatch(node.getChild(it))?.let { found -> return found } }
            return null
        }
        repeat(10) {
            instrumentation.waitForIdleSync()
            if (android.os.Build.VERSION.SDK_INT >= 33) instrumentation.uiAutomation.clearCache()
            val node = clickableMatch(instrumentation.uiAutomation.rootInActiveWindow)
            if (node != null) {
                node.performAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SHOW_ON_SCREEN.id)
                SystemClock.sleep(100)
                if (android.os.Build.VERSION.SDK_INT >= 33) instrumentation.uiAutomation.clearCache()
                val refreshed = clickableMatch(instrumentation.uiAutomation.rootInActiveWindow)
                if (refreshed?.performAction(AccessibilityNodeInfo.ACTION_CLICK) == true) {
                    SystemClock.sleep(250); return
                }
                // Use the visible rendered target when a recreated card rejects its
                // accessibility action. Disabled targets never receive a forced tap.
                if (refreshed != null && refreshed.isVisibleToUser && refreshed.isEnabled) {
                    val bounds = android.graphics.Rect()
                    refreshed.getBoundsInScreen(bounds)
                    val display = context.resources.displayMetrics
                    if (bounds.intersect(0, 0, display.widthPixels, display.heightPixels) && !bounds.isEmpty) {
                        val now = SystemClock.uptimeMillis()
                        val down = android.view.MotionEvent.obtain(now, now, android.view.MotionEvent.ACTION_DOWN,
                            bounds.exactCenterX(), bounds.exactCenterY(), 0)
                        val up = android.view.MotionEvent.obtain(now, now + 80, android.view.MotionEvent.ACTION_UP,
                            bounds.exactCenterX(), bounds.exactCenterY(), 0)
                        try {
                            val sent = instrumentation.uiAutomation.injectInputEvent(down, true) &&
                                instrumentation.uiAutomation.injectInputEvent(up, true)
                            if (sent) { SystemClock.sleep(300); return }
                        } finally { down.recycle(); up.recycle() }
                    }
                }
            }
            scroll(backward = it >= 5); SystemClock.sleep(200)
        }
        fun texts(node: AccessibilityNodeInfo?): String {
            if (node == null) return "null root"
            return node.text?.toString().orEmpty() + " | " + (0 until node.childCount).joinToString(" | ") { texts(node.getChild(it)) }
        }
        error("Clickable text not found: $text; screen=${texts(instrumentation.uiAutomation.rootInActiveWindow)}")
    }
    private fun eventually(label: String, condition: () -> Boolean) {
        repeat(120) {
            if (has("System UI isn't responding")) click("Wait", exact = true)
            if (condition()) return
            SystemClock.sleep(100)
        }
        assertTrue("Timed out waiting for $label", condition())
    }
}
