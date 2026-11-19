package dev.clean.words.games.wordish

import android.graphics.Rect
import android.os.SystemClock
import android.view.accessibility.AccessibilityNodeInfo
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.clean.words.MainActivity
import dev.clean.words.core.PlayStatus
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

/** Isolated Compose fixtures: no attempts are created or player saves changed. */
@RunWith(AndroidJUnit4::class)
class WordishLayoutAndroidTest {
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private val puzzle = WordishGame.puzzles.first()
    private var viewportName = ""
    private var viewportSequence = 0

    @Test fun boardKeyboardAndActionsFitBoundedPortraitLandscapeAndLargeText() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            listOf(Triple(292, 420, 1f), Triple(332, 650, 1f),
                Triple(600, 240, 1f), Triple(292, 420, 1.5f)).forEach { (width, height, fontScale) ->
                mount(scenario, width, height, fontScale, emptyMap())
                assertControlsFit("${width}x$height font=$fontScale")
                click("Enter")
                eventually { find("Enter five letters. No guess used.") != null }
                assertControlsFit("rejected guess ${width}x$height font=$fontScale")
                assertFullyInside(requireNotNull(find("Enter five letters. No guess used.")), "rejection feedback")
                screenshot("wordle-layout-$width-$height-$fontScale.png")
            }
        }
    }

    @Test fun sixthWrongGuessShowsFrozenAnswerAndReopenedFailureKeepsIt() {
        val fiveGuesses = mapOf("guesses" to "CRANE,PLANT,BRICK,SHORE,LIGHT", "draft" to "MUSIC")
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            val live = mount(scenario, 292, 420, 1f, fiveGuesses)
            assertControlsFit("sixth guess")
            click("Enter")
            eventually { findContaining("Answer: APPLE") != null }
            assertEquals(PlayStatus.FAILED, WordishRules.result(puzzle, live.value).status)
            assertNull(find("Enter"))
            assertFullyInside(findContaining("Answer: APPLE")!!, "loss answer")
            screenshot("wordle-loss.png")
            val failed = live.value.toMap()
            scenario.recreate()
            mount(scenario, 292, 420, 1f, failed)
            eventually { findContaining("Answer: APPLE") != null }
            assertFullyInside(findContaining("Answer: APPLE")!!, "reopened loss answer")
            assertNull(find("Enter"))
        }
    }

    private fun mount(scenario: ActivityScenario<MainActivity>, width: Int, height: Int,
        fontScale: Float, initial: Map<String, String>): androidx.compose.runtime.MutableState<Map<String, String>> {
        val live = mutableStateOf(initial)
        val mountedName = "Wordle test viewport ${++viewportSequence}"
        viewportName = mountedName
        scenario.onActivity { activity ->
            activity.setContent {
                MaterialTheme {
                    BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding(), contentAlignment = Alignment.Center) {
                        val native = LocalDensity.current
                        // Fit the simulated viewport on the host display, retaining its logical dp geometry.
                        val scale = minOf(1f, maxWidth.value / width, maxHeight.value / height)
                        CompositionLocalProvider(LocalDensity provides Density(native.density * scale, fontScale)) {
                            Box(Modifier.requiredSize(width.dp, height.dp).semantics {
                                contentDescription = mountedName
                            }) {
                                key(live) {
                                    WordishGame.Play(puzzle, live.value, true) { live.value = it }
                                }
                            }
                        }
                    }
                }
            }
        }
        eventually { find(viewportName) != null && find("tWordle board") != null }
        instrumentation.waitForIdleSync()
        return live
    }

    private fun assertControlsFit(label: String) {
        assertFullyInside(requireNotNull(find("tWordle board")), "$label board")
        ("ABCDEFGHIJKLMNOPQRSTUVWXYZ".map { it.toString() } + listOf("Clear", "Enter", "Delete")).forEach { text ->
            val node = requireNotNull(find(if (text.length == 1) "Type $text" else text, button = true)) { "$label: missing $text" }
            assertButtonFits(node, "$label $text")
        }
    }

    private fun assertFullyInside(node: AccessibilityNodeInfo, label: String) {
        val viewport = Rect().also { requireNotNull(find(viewportName)).getBoundsInScreen(it) }
        val bounds = Rect().also { node.getBoundsInScreen(it) }
        assertFalse("$label has empty bounds", bounds.isEmpty)
        assertTrue("$label $bounds outside $viewport", viewport.contains(bounds))
    }

    private fun assertButtonFits(node: AccessibilityNodeInfo, label: String) {
        val viewport = Rect().also { requireNotNull(find(viewportName)).getBoundsInScreen(it) }
        val bounds = Rect().also { node.getBoundsInScreen(it) }
        val host = Rect().also { requireNotNull(instrumentation.uiAutomation.rootInActiveWindow).getBoundsInScreen(it) }
        assertFalse("$label has empty bounds", bounds.isEmpty)
        // Material expands narrow keyboard targets toward 48dp. Horizontal hit slop can
        // extend into this fixture's outer margin; it is valid while on the host screen.
        // Vertical overflow still means the gameplay would require scrolling.
        assertTrue("$label $bounds outside vertical viewport $viewport",
            bounds.top >= viewport.top - 1 && bounds.bottom <= viewport.bottom + 1)
        assertTrue("$label $bounds outside horizontal host $host",
            bounds.left >= host.left && bounds.right <= host.right)
    }

    private fun find(text: String, button: Boolean = false): AccessibilityNodeInfo? = visit { node ->
        val matches = node.text?.toString() == text || node.contentDescription?.toString() == text
        matches && (!button || clickable(node)?.let {
            it.contentDescription?.toString()?.startsWith("Lock ") != true &&
                it.contentDescription?.toString()?.startsWith("Unlock ") != true
        } == true)
    }?.let { if (button) clickable(it) else it }

    private fun findContaining(text: String) = visit { it.text?.toString()?.contains(text) == true }

    private fun clickable(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        var candidate: AccessibilityNodeInfo? = node
        while (candidate != null && !candidate.isClickable) candidate = candidate.parent
        return candidate
    }

    private fun visit(predicate: (AccessibilityNodeInfo) -> Boolean): AccessibilityNodeInfo? {
        if (android.os.Build.VERSION.SDK_INT >= 33) instrumentation.uiAutomation.clearCache()
        fun walk(node: AccessibilityNodeInfo?): AccessibilityNodeInfo? {
            if (node == null) return null
            if (node.isVisibleToUser && predicate(node)) return node
            repeat(node.childCount) { walk(node.getChild(it))?.let { found -> return found } }
            return null
        }
        return walk(instrumentation.uiAutomation.rootInActiveWindow)
    }

    private fun click(text: String) {
        // Deliberately no scroll or ACTION_SHOW_ON_SCREEN: fit is part of this regression.
        val node = requireNotNull(find(text, button = true))
        assertTrue(node.isEnabled)
        assertTrue(node.performAction(AccessibilityNodeInfo.ACTION_CLICK))
        instrumentation.waitForIdleSync()
    }

    private fun screenshot(name: String) {
        val bitmap = requireNotNull(instrumentation.uiAutomation.takeScreenshot())
        try {
            java.io.FileOutputStream(java.io.File(instrumentation.targetContext.cacheDir, name)).use {
                assertTrue(bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it))
            }
        } finally { bitmap.recycle() }
    }

    private fun eventually(condition: () -> Boolean) {
        repeat(100) {
            instrumentation.waitForIdleSync()
            if (condition()) return
            SystemClock.sleep(100)
        }
        assertTrue("Timed out waiting for Wordle fixture", condition())
    }
}
