package dev.clean.words.core

import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit

enum class ThemeChoice { SYSTEM, LIGHT, DARK }

data class HomeLayout(val order: List<String>, val hidden: Set<String> = emptySet()) {
    fun move(id: String, offset: Int): HomeLayout {
        val from = order.indexOf(id)
        val to = from + offset
        if (from < 0 || to !in order.indices) return this
        return copy(order = order.toMutableList().apply { add(to, removeAt(from)) })
    }

    fun setVisible(id: String, visible: Boolean): HomeLayout =
        copy(hidden = if (visible) hidden - id else hidden + id)

    companion object {
        fun restore(defaultOrder: List<String>, savedOrder: List<String>, hidden: Set<String>): HomeLayout {
            // Keep known choices, and show newly added games at the end.
            val known = defaultOrder.toSet()
            val order = (savedOrder.filter { it in known } + defaultOrder).distinct()
            return HomeLayout(order, hidden.intersect(known))
        }
    }
}

data class AppSettings(val theme: ThemeChoice, val home: HomeLayout)

class AppPreferences(private val store: SharedPreferences, private val defaultOrder: List<String>) {
    var settings by mutableStateOf(
        AppSettings(
            store.getString("theme", null).let { saved ->
                ThemeChoice.entries.firstOrNull { it.name == saved } ?: ThemeChoice.SYSTEM
            },
            HomeLayout.restore(
                defaultOrder,
                store.getString("home_order", "").orEmpty().split(','),
                store.getStringSet("home_hidden", emptySet()).orEmpty(),
            ),
        )
    )
        private set

    fun setTheme(theme: ThemeChoice) = update(settings.copy(theme = theme))
    fun moveGame(id: String, offset: Int) = update(settings.copy(home = settings.home.move(id, offset)))
    fun showGame(id: String, visible: Boolean) = update(settings.copy(home = settings.home.setVisible(id, visible)))
    fun restoreHome() = update(settings.copy(home = HomeLayout(defaultOrder)))

    private fun update(next: AppSettings) {
        if (next == settings) return
        store.edit {
            putString("theme", next.theme.name)
            putString("home_order", next.home.order.joinToString(","))
            putStringSet("home_hidden", next.home.hidden)
        }
        settings = next
    }
}
