package dev.clean.words.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.clean.words.core.AppPreferences
import dev.clean.words.core.ThemeChoice

@Composable
fun SettingsScreen(preferences: AppPreferences, onHomeLayout: () -> Unit, onCredits: () -> Unit,
    onPhilosophy: () -> Unit, onReset: () -> Boolean) {
    var confirmReset by rememberSaveable { mutableStateOf(false) }
    var resetFailed by rememberSaveable { mutableStateOf(false) }
    var resetting by rememberSaveable { mutableStateOf(false) }
    val theme = preferences.settings.theme

    Text("Appearance", style = MaterialTheme.typography.titleLarge)
    Text("System follows your phone’s theme.")
    Column(Modifier.selectableGroup()) {
        listOf(ThemeChoice.SYSTEM to "System", ThemeChoice.LIGHT to "Light", ThemeChoice.DARK to "Dark").forEach { (choice, label) ->
            Row(
                Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    .selectable(theme == choice, role = Role.RadioButton, onClick = { preferences.setTheme(choice) }),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(selected = theme == choice, onClick = null)
                Text(label, Modifier.padding(start = 12.dp))
            }
        }
    }
    HorizontalDivider()
    OutlinedButton(onClick = onHomeLayout, modifier = Modifier.fillMaxWidth()) { Text("Home layout") }
    OutlinedButton(onClick = onPhilosophy, modifier = Modifier.fillMaxWidth()) { Text("CLEAN philosophy") }
    OutlinedButton(onClick = onCredits, modifier = Modifier.fillMaxWidth()) { Text("Credits & licenses") }
    HorizontalDivider()
    Text("Local data", style = MaterialTheme.typography.titleLarge)
    Text("Reset removes saved puzzles, scores, history, and preferences from this device.")
    if (resetFailed) Text("Android couldn’t reset the app. Try again.", color = MaterialTheme.colorScheme.error)
    OutlinedButton(
        onClick = { confirmReset = true },
        enabled = !resetting,
        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
    ) { Text(if (resetting) "Resetting…" else "Reset app") }

    if (confirmReset) AlertDialog(
        onDismissRequest = { confirmReset = false },
        title = { Text("Reset Words?") },
        text = { Text("This permanently deletes your puzzle progress, scores, history, and settings. Words will close. Reopen it to start fresh.") },
        dismissButton = { TextButton(onClick = { confirmReset = false }) { Text("Cancel") } },
        confirmButton = {
            TextButton(
                onClick = {
                    confirmReset = false
                    resetting = onReset()
                    resetFailed = !resetting
                },
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
            ) { Text("Erase local data") }
        },
    )
}

@Composable
fun PhilosophyScreen() {
    Text("A quiet place to play", style = MaterialTheme.typography.headlineSmall)
    Text("A few minutes with a word puzzle should feel like your time. You decide when to start, when to ask for help, and when to put the game down.")
    Text("Your attention stays yours", style = MaterialTheme.typography.titleLarge)
    Text("Ads interrupt the moment you came for. Words stays ad-free so you can sit with a clue or try one more guess at your own pace.")
    Text("Your play stays private", style = MaterialTheme.typography.titleLarge)
    Text("Words works offline. You can play without an account, and your progress and scores live on this device. There are no trackers watching how you play.")
    Text("The whole game is yours to play", style = MaterialTheme.typography.titleLarge)
    Text("Freemium games can turn a hard puzzle into a sales pitch. Hints are part of the game, and extra puzzles are there whenever you want them. Play at your own pace, with no paid unlocks.")
}

@Composable
fun HomeLayoutScreen(preferences: AppPreferences, titleFor: (String) -> String) {
    val layout = preferences.settings.home
    Text("Choose which puzzle cards appear on Home and move them into the order you prefer. Hidden games keep their saved history.")
    OutlinedButton(onClick = preferences::restoreHome) { Text("Restore default layout") }
    layout.order.forEachIndexed { index, id ->
        key(id) {
            val title = titleFor(id)
            HorizontalDivider()
            Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                IconButton(
                    onClick = { preferences.moveGame(id, -1) },
                    enabled = index > 0,
                    modifier = Modifier.semantics { contentDescription = "Move $title up" },
                ) { Text("↑", style = MaterialTheme.typography.titleLarge) }
                IconButton(
                    onClick = { preferences.moveGame(id, 1) },
                    enabled = index < layout.order.lastIndex,
                    modifier = Modifier.semantics { contentDescription = "Move $title down" },
                ) { Text("↓", style = MaterialTheme.typography.titleLarge) }
                Switch(
                    checked = id !in layout.hidden,
                    onCheckedChange = { preferences.showGame(id, it) },
                    modifier = Modifier.semantics { contentDescription = "Show $title on Home" },
                )
            }
        }
    }
}
