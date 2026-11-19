package dev.clean.words.core

import org.junit.Assert.assertEquals
import org.junit.Test

class HomeLayoutTest {
    @Test fun savedLayoutRetainsKnownChoicesAndAppendsNewGames() {
        val layout = HomeLayout.restore(
            defaultOrder = listOf("wordish", "bee", "wordsteps"),
            savedOrder = listOf("bee", "retired", "wordish", "bee"),
            hidden = setOf("bee", "retired"),
        )
        assertEquals(listOf("bee", "wordish", "wordsteps"), layout.order)
        assertEquals(setOf("bee"), layout.hidden)
        assertEquals(layout, layout.move("bee", -1))
        assertEquals(listOf("wordish", "bee", "wordsteps"), layout.move("bee", 1).order)
    }
}
