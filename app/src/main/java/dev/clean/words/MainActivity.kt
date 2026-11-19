package dev.clean.words

import android.app.ActivityManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.expandVertically
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.Animatable
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import dev.clean.words.core.*
import dev.clean.words.games.bee.BeeGame
import dev.clean.words.games.connections.ConnectionsGame
import dev.clean.words.games.crossword.CrosswordGame
import dev.clean.words.games.strands.StrandsGame
import dev.clean.words.games.strands.StrandsRules
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import dev.clean.words.games.wordish.WordishGame
import dev.clean.words.games.wordsteps.WordStepsGame
import dev.clean.words.ui.HomeLayoutScreen
import dev.clean.words.ui.PhilosophyScreen
import dev.clean.words.ui.SettingsScreen
import dev.clean.words.ui.StatsScreen
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter

object GameRegistry {
    val games: List<GameModule> = listOf(WordishGame, ConnectionsGame, BeeGame, StrandsGame, CrosswordGame, WordStepsGame)
    fun get(id: String) = games.first { it.id == id }
    fun contentErrors() = games.flatMap { game ->
        val counts = if (game.puzzles.size < 10) listOf("${game.title} needs ten samples") else emptyList()
        counts + game.puzzles.flatMap { puzzle -> game.validate(puzzle).map { "${game.id}/${puzzle.id}: $it" } }
    }
}

class MainActivity : ComponentActivity() {
    private var activeSession: AppSession? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val appContext = applicationContext
        val session = ViewModelProvider(this, object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                AppSession(File(appContext.filesDir, "play-library")) { name ->
                    appContext.assets.open(name).bufferedReader().use { it.readText() }
                } as T
        })[AppSession::class.java]
        activeSession = session
        val preferences = AppPreferences(getSharedPreferences("app-settings", MODE_PRIVATE), GameRegistry.games.map { it.id })
        setContent {
            val dark = when (preferences.settings.theme) {
                ThemeChoice.SYSTEM -> isSystemInDarkTheme()
                ThemeChoice.LIGHT -> false
                ThemeChoice.DARK -> true
            }
            CleanTheme(dark) {
                val background = MaterialTheme.colorScheme.background
                SideEffect { styleSystemBars(dark, background.toArgb()) }
                CleanWords(session, preferences, onReset = ::clearLocalData) { name ->
                    assets.open(name).bufferedReader().use { it.readText() }
                }
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun styleSystemBars(dark: Boolean, background: Int) {
        if (Build.VERSION.SDK_INT < 35) {
            window.statusBarColor = background
            window.navigationBarColor = background
        }
        val bars = WindowCompat.getInsetsController(window, window.decorView)
        bars.isAppearanceLightStatusBars = !dark
        bars.isAppearanceLightNavigationBars = !dark
    }

    private fun clearLocalData(): Boolean = runCatching {
        getSystemService(ActivityManager::class.java).clearApplicationUserData()
    }.getOrDefault(false)

    override fun onStop() {
        activeSession?.cancelStart()
        activeSession?.flush()
        super.onStop()
    }
}

@Composable
private fun CleanTheme(dark: Boolean, content: @Composable () -> Unit) {
    val colors = if (dark) darkColorScheme(
        primary = Color(0xFFC9B9FF), secondary = Color(0xFFFFB8CC), tertiary = Color(0xFFB5E9DE),
        background = Color(0xFF191824), surface = Color(0xFF211F30),
        primaryContainer = Color(0xFF514065), secondaryContainer = Color(0xFF633D50), tertiaryContainer = Color(0xFF315E54),
    ) else lightColorScheme(
        primary = Color(0xFF63468F), secondary = Color(0xFF9D4764), tertiary = Color(0xFF2D6B60),
        background = Color(0xFFFFF8F4), surface = Color(0xFFFFF8F4),
        primaryContainer = Color(0xFFDFCEFF), secondaryContainer = Color(0xFFFFCBDC), tertiaryContainer = Color(0xFFB5E9DE),
    )
    MaterialTheme(colorScheme = colors, content = content)
}

@Composable
private fun CleanWords(session: AppSession, preferences: AppPreferences, onReset: () -> Boolean, readAsset: (String) -> String) {
    var page by rememberSaveable { mutableStateOf("home") }
    var gameId by rememberSaveable { mutableStateOf(WordishGame.id) }
    var attemptId by rememberSaveable { mutableStateOf("") }
    var playOrigin by rememberSaveable { mutableStateOf("hub") }
    var statsOrigin by rememberSaveable { mutableStateOf("home") }
    var help by rememberSaveable { mutableStateOf(false) }
    var clock by remember { mutableStateOf(Instant.now()) }
    LaunchedEffect(Unit) {
        while (true) { kotlinx.coroutines.delay(1000); clock = Instant.now() }
    }
    val today = AttemptRules.puzzleDate(clock, ZoneId.systemDefault())
    LaunchedEffect(today) { session.checkBoundary(today) }
    LaunchedEffect(page, gameId) { if (page != "hub") session.cancelStart() }
    LaunchedEffect(session.openedAttemptId) {
        session.openedAttemptId?.let { id ->
            session.library.attempts.firstOrNull { it.id == id }?.let {
                gameId = it.gameId; attemptId = id; playOrigin = "hub"; page = "play"
            }
            session.consumeOpenedAttempt()
        }
    }
    val contentErrors = remember { GameRegistry.contentErrors() }
    val game = GameRegistry.get(gameId)
    val attempt = if (page == "play") session.library.attempts.firstOrNull { it.id == attemptId } else null
    val playing = page == "play"
    val beePlay = playing && gameId == BeeGame.id
    val compact = page == "play" && gameId == "crossword"
    val simpleHub = page == "hub" && gameId in setOf(WordishGame.id, ConnectionsGame.id, BeeGame.id, StrandsGame.id)
    val pageScroll = remember(page, gameId, attemptId) { ScrollState(0) }
    val entrance = remember(page, gameId, attemptId) { Animatable(0f) }
    LaunchedEffect(entrance) { entrance.animateTo(1f, tween(230)) }
    fun back() {
        session.cancelStart()
        page = when (page) {
            "play" -> playOrigin
            "extras" -> "hub"
            "stats" -> statsOrigin
            "homeLayout", "credits", "philosophy" -> "settings"
            else -> "home"
        }
    }
    fun navigate(destination: String) {
        session.cancelStart()
        if (destination == "stats") statsOrigin = page
        page = destination
    }
    fun showAttempt(attempt: Attempt) {
        session.cancelStart(); gameId = attempt.gameId; attemptId = attempt.id; playOrigin = page; page = "play"
    }
    BackHandler(enabled = page != "home") { back() }
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.safeDrawingPadding().imePadding().fillMaxSize()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = if ((playing && !beePlay) || simpleHub) 12.dp else 20.dp,
                vertical = if ((playing && !beePlay) || simpleHub) 2.dp else 12.dp),
                verticalAlignment = Alignment.CenterVertically) {
                if (page != "home") TextButton(onClick = { back() }) { Text("‹ Back") }
                Column(Modifier.weight(1f)) {
                    if (page != "home" && !playing && !simpleHub) Text("CLEAN WORDS", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold)
                    Text(when (page) { "home" -> "A little word time."; "hub", "extras" -> game.title
                        "play" -> if (attempt != null)
                            "${game.title} - ${if (attempt.mode == PuzzleMode.DAILY) "Daily" else "Extra"}" else game.title
                        "calendar" -> "Your puzzle calendar"; "stats" -> "Scores & trends"; "settings" -> "Settings"
                        "homeLayout" -> "Home layout"; "philosophy" -> "CLEAN philosophy"; else -> "Credits & licenses" },
                        style = when {
                            compact -> MaterialTheme.typography.titleMedium
                            playing || simpleHub -> MaterialTheme.typography.titleLarge
                            else -> MaterialTheme.typography.headlineSmall
                        })
                }
                if (page == "home") TextButton(onClick = { navigate("settings") }) { Text("Settings") }
                if (page == "play" || page == "hub") TextButton(onClick = { help = true }) { Text("Help") }
            }
            HorizontalDivider()
            Column(Modifier.weight(1f).graphicsLayer {
                alpha = entrance.value
                translationY = (1f - entrance.value) * 10.dp.toPx()
            }.then(if (playing && game.id == "wordish") Modifier else Modifier.verticalScroll(pageScroll)).padding(
                horizontal = if (compact) 12.dp else if (playing && !beePlay) 14.dp else 20.dp,
                vertical = if (compact || (playing && !beePlay) || page == "home") 12.dp else 20.dp),
                verticalArrangement = Arrangement.spacedBy(when {
                    compact -> 6.dp
                    page == "home" -> 10.dp
                    else -> 14.dp
                })) {
                session.notice?.let { message ->
                    Note(message) { TextButton(onClick = session::dismissNotice) { Text("Dismiss") } }
                }
                if (session.error != null) {
                    Note(session.error!!) { Button(onClick = session::retrySave) { Text("Retry save / load") } }
                }
                session.launching?.let { progress ->
                    Note(progress.phase) {
                        if (progress.phase != "Cancelling start…") TextButton(onClick = session::cancelStart) { Text("Cancel start") }
                    }
                }
                if (page == "settings") {
                    SettingsScreen(preferences, onHomeLayout = { navigate("homeLayout") }, onCredits = { navigate("credits") },
                        onPhilosophy = { navigate("philosophy") }, onReset = onReset)
                } else if (page == "homeLayout") {
                    HomeLayoutScreen(preferences) { GameRegistry.get(it).title }
                } else if (page == "credits") {
                    CreditsScreen(readAsset)
                } else if (page == "philosophy") {
                    PhilosophyScreen()
                } else if (contentErrors.isNotEmpty()) {
                    Text("Content checks failed. Play is disabled; saved data has not been erased.", color = MaterialTheme.colorScheme.error)
                    contentErrors.forEach { Text(it) }
                } else if (!session.blocked) {
                    when (page) {
                        "home" -> {
                            Text(today.format(DateTimeFormatter.ofPattern("EEE, MMM d")), style = MaterialTheme.typography.labelLarge)
                            val layout = preferences.settings.home
                            val visibleGames = layout.order.filterNot { it in layout.hidden }
                            if (visibleGames.isEmpty()) Text("All puzzle cards are hidden. Show games in Settings under Home layout.")
                            visibleGames.forEach { id ->
                                val module = GameRegistry.get(id)
                                val index = GameRegistry.games.indexOf(module)
                                val saved = AttemptRules.daily(session.library, module, today)
                                val progress = remember(saved) { saved?.let(AttemptPresentation::inspect) }
                                val cardColor = listOf(Color(0xFFC7EAC6), Color(0xFFFFE398), Color(0xFFFFD2A1),
                                    Color(0xFFBDE7F4), Color(0xFFDBC8FF), Color(0xFFF4CCE3))[index]
                                Card(onClick = { gameId = module.id; navigate("hub") }, modifier = Modifier.fillMaxWidth().animateContentSize(tween(220)),
                                    colors = CardDefaults.cardColors(containerColor = cardColor, contentColor = Color(0xFF2D2938))) {
                                    Row(Modifier.heightIn(min = 76.dp).padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically) {
                                        Text(listOf("W", "••", "B", "S", "+", "↗")[index],
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = Color(0xFF594168), modifier = Modifier.width(42.dp).clearAndSetSemantics {})
                                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Text(module.title, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.SemiBold)
                                                progress?.let { daily ->
                                                    Text(daily.calendarMark, color = Color(0xFF594168), style = MaterialTheme.typography.titleMedium,
                                                        modifier = Modifier.clearAndSetSemantics { contentDescription = "Daily. ${daily.label}" })
                                                }
                                            }
                                            Text(module.description, style = MaterialTheme.typography.bodyMedium)
                                        }
                                    }
                                }
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { navigate("calendar") }, modifier = Modifier.weight(1f)
                                    .semantics { contentDescription = "Calendar & history" }) { Text("Calendar") }
                                OutlinedButton(onClick = { navigate("stats") }, modifier = Modifier.weight(1f)
                                    .semantics { contentDescription = "Scores & trends" }) { Text("Scores") }
                            }
                        }
                        "hub" -> {
                            val current = AttemptRules.daily(session.library, game, today)
                            val currentProgress = current?.let { AttemptPresentation.inspect(it) }
                            val previous = AttemptRules.previousUnfinished(session.library, gameId, today)
                            val ready = !session.pendingSave && session.launching == null
                            session.launchError?.let { message ->
                                Note(message) { TextButton(onClick = { session.retryGeneration(game) },
                                    enabled = ready) { Text("Retry local generation") } }
                            }
                            if (simpleHub) {
                                val date = today.format(DateTimeFormatter.ofPattern("MMM d"))
                                val dailyAction = when {
                                    current == null -> "Play"
                                    currentProgress?.needsResume == true -> "Continue"
                                    else -> "View result"
                                }
                                PuzzleChoice("Daily", "$date · $dailyAction", ready, primary = true) {
                                    session.open(game, PuzzleMode.DAILY)
                                }
                                PuzzleChoice("Extra", "Another puzzle", ready, primary = false) {
                                    session.open(game, PuzzleMode.EXTRA)
                                }
                                previous?.let { old ->
                                    OutlinedButton(onClick = { showAttempt(old) }, modifier = Modifier.fillMaxWidth()) {
                                        Text("Continue ${LocalDate.parse(old.puzzleDate).format(DateTimeFormatter.ofPattern("MMM d"))}")
                                    }
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = { navigate("extras") }, modifier = Modifier.weight(1f)) { Text("Extra history") }
                                    OutlinedButton(onClick = { navigate("calendar") }, modifier = Modifier.weight(1f)) { Text("Calendar") }
                                }
                                OutlinedButton(onClick = { navigate("stats") }, modifier = Modifier.fillMaxWidth()) { Text("Scores & trends") }
                            } else {
                                Text("Daily · ${today.format(DateTimeFormatter.ofPattern("MMM d"))}", style = MaterialTheme.typography.headlineMedium)
                                Text("Generated offline from a finite word bank. Saved dailies keep their original puzzle.")
                                if (gameId == "crossword") Text("New puzzles use varied 7×7 layouts with more indirect clues. Choose Another puzzle to try the new clues.")
                                Button(onClick = {
                                    session.open(game, PuzzleMode.DAILY)
                                }, enabled = !session.pendingSave && session.launching == null, modifier = Modifier.fillMaxWidth()) {
                                    Text(if (current == null) "Play today's puzzle" else if (currentProgress?.needsResume == true)
                                        "Continue today's puzzle" else "View today's result")
                                }
                                previous?.let { old ->
                                    OutlinedButton(onClick = { showAttempt(old) }, modifier = Modifier.fillMaxWidth()) {
                                        Text("Finish previous puzzle? · ${old.puzzleDate}")
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Text("Stay a little longer", style = MaterialTheme.typography.titleLarge)
                                Text(if (gameId == "crossword")
                                    "Generate another 7×7 fill. Recent fills are excluded, the previous puzzle’s exact clues are avoided, and older answers and clues are deprioritized. Common answers may recur; the pilot is finite."
                                    else "Generate another puzzle, avoiding content from your latest 100 starts for this game.")
                                Button(onClick = { session.open(game, PuzzleMode.EXTRA) },
                                    enabled = !session.pendingSave && session.launching == null, modifier = Modifier.fillMaxWidth()) { Text("Another puzzle") }
                                OutlinedButton(onClick = { navigate("extras") }, modifier = Modifier.fillMaxWidth()) { Text("Additional-play history") }
                                TextButton(onClick = { navigate("stats") }) { Text("Scores & trends") }
                                TextButton(onClick = { navigate("calendar") }) { Text("Open calendar & history") }
                            }
                        }
                        "play" -> {
                            if (attempt == null) Text("This attempt is unavailable. Return to the game list; saved files were not changed.")
                            else {
                                val progress = remember(attempt) { AttemptPresentation.inspect(attempt) }
                                val savedErrors = remember(attempt.puzzle, attempt.state) {
                                    runCatching {
                                        game.validate(attempt.puzzle) + progress.errors +
                                            if (runCatching { game.result(attempt.puzzle, attempt.state) }.isFailure)
                                                listOf("Saved game state is unsupported") else emptyList()
                                    }.getOrElse { listOf("Saved puzzle revision cannot be read") }
                                }
                                if (savedErrors.isEmpty()) key(attempt.id) {
                                    val canEdit = !session.pendingSave && session.launching == null && !progress.ended &&
                                        (attempt.result.status == PlayStatus.IN_PROGRESS || game.id == "bee")
                                    val onChange: (Map<String, String>) -> Unit = { session.change(attempt.id, it, game) }
                                    if (game.id == "bee") BeeGame.PlayWithReveal(attempt.puzzle, attempt.state, canEdit,
                                        revealReady = !session.saving && !session.pendingSave, onChange = onChange)
                                    else if (game.id == "strands") {
                                        val dictionary by produceState<Set<String>?>(null) {
                                            value = withContext(Dispatchers.IO) {
                                                runCatching { StrandsRules.readDictionary(readAsset("dictionaries/enable1.txt")) }.getOrNull()
                                            }
                                        }
                                        StrandsGame.PlayWithDictionary(attempt.puzzle, attempt.state, canEdit, dictionary = dictionary, onChange = onChange)
                                    }
                                    else if (game.id == "wordish") Box(Modifier.weight(1f).fillMaxWidth()) {
                                        game.Play(attempt.puzzle, attempt.state, canEdit, onChange)
                                    }
                                    else game.Play(attempt.puzzle, attempt.state, canEdit, onChange)
                                }
                                else Text("This saved puzzle cannot be opened: ${savedErrors.joinToString()}. Its files and progress are preserved.",
                                    color = MaterialTheme.colorScheme.error)
                                AnimatedVisibility(savedErrors.isEmpty() && (progress.ended || (game.id != "bee" && attempt.result.status != PlayStatus.IN_PROGRESS)),
                                    enter = fadeIn(tween(260)) + expandVertically(tween(300))) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        HorizontalDivider(Modifier.padding(top = 8.dp))
                                        OutlinedButton(onClick = { navigate("hub") }) { Text("Back to daily & more") }
                                    }
                                }
                            }
                        }
                        "calendar" -> CalendarScreen(session.library, gameId, onGame = { gameId = it }, onOpen = ::showAttempt, today = today)
                        "stats" -> StatsScreen(session.library, gameId, onGame = { gameId = it })
                        "extras" -> {
                            Text("Additional play", style = MaterialTheme.typography.titleLarge)
                            val extra = session.library.attempts.filter { it.gameId == gameId && it.mode == PuzzleMode.EXTRA }.reversed()
                            if (extra.isEmpty()) Text("No additional puzzles started yet. Your daily puzzle has separate progress.")
                            extra.forEach { a -> AttemptCard(a) { showAttempt(a) } }
                        }
                    }
                }
            }
        }
    }
    if (help) AlertDialog(onDismissRequest = { help = false }, title = { Text(game.title) }, text = {
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (gameId == "bee") {
                Text("Instructions", style = MaterialTheme.typography.titleMedium)
                Text(helpFor(gameId))
                Text("Open Score Details", style = MaterialTheme.typography.titleMedium)
                Text("Your first ten accepted words score against the best ten common words on the board. The score locks on the tenth and can exceed 100% if you beat the benchmark. Previously recorded scores keep their original rules.")
                Text("Completion Score Details", style = MaterialTheme.typography.titleMedium)
                Text("Every accepted word advances the word goal. Four letters earn 1 point. Longer words earn their length. Using all seven letters adds 7. Older boards may use a goal based on points. On common-word boards, finish both milestones to get a three-letter hint.")
            } else Text(helpFor(gameId))
        }
    }, confirmButton = { TextButton(onClick = { help = false }) { Text("Got it") } })
}

@Composable
private fun PuzzleChoice(title: String, detail: String, enabled: Boolean, primary: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Card(onClick = onClick, enabled = enabled, modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (primary) colors.primaryContainer else colors.tertiaryContainer,
            contentColor = if (primary) colors.onPrimaryContainer else colors.onTertiaryContainer,
        )) {
        Row(Modifier.fillMaxWidth().heightIn(min = 96.dp).padding(horizontal = 22.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                Text(detail, style = MaterialTheme.typography.bodyMedium)
            }
            Text("›", style = MaterialTheme.typography.headlineSmall)
        }
    }
}

@Composable
private fun Note(message: String, content: @Composable () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.tertiaryContainer, shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(16.dp)) { Text(message); content() }
    }
}

private fun PlayStatus.label() = when (this) {
    PlayStatus.IN_PROGRESS -> "In progress"; PlayStatus.COMPLETED -> "Completed"; PlayStatus.FAILED -> "Finished · not solved"
}

@Composable
private fun AttemptCard(attempt: Attempt, onClick: () -> Unit) {
    val progress = remember(attempt) { AttemptPresentation.inspect(attempt) }
    OutlinedCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp)) {
            Text(if (attempt.mode == PuzzleMode.DAILY) "Daily · ${attempt.puzzleDate}" else attempt.puzzle.title,
                style = MaterialTheme.typography.titleMedium)
            Text(progress.label)
            OpeningSummary(progress)
            if (progress.opening == null) Text(attempt.result.summary, style = MaterialTheme.typography.bodySmall)
            progress.errors.takeIf { it.isNotEmpty() }?.let { Text("Saved inputs preserved; open for recovery details.") }
            attempt.completedAt?.let {
                val date = Instant.parse(it).atZone(ZoneId.systemDefault()).toLocalDate()
                val label = if (progress.opening?.goalReached == true) "Word goal reached" else "Finished"
                Text("$label $date", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun OpeningSummary(progress: AttemptProgress) {
    progress.openingLabel?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
    progress.goalLabel?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
}

@Composable
private fun CalendarScreen(library: Library, gameId: String, onGame: (String) -> Unit, onOpen: (Attempt) -> Unit, today: LocalDate) {
    var monthText by rememberSaveable { mutableStateOf(YearMonth.from(today).toString()) }
    var selectedDate by rememberSaveable { mutableStateOf(today.toString()) }
    val month = YearMonth.parse(monthText)
    Text("Started daily puzzles", style = MaterialTheme.typography.titleLarge)
    Text("Choose a game and date. Unstarted dates are empty; additional play has its own history.")
    GameRegistry.games.chunked(2).forEach { row ->
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            row.forEach { game -> FilterChip(selected = game.id == gameId, onClick = { onGame(game.id) }, label = { Text(game.title) }) }
        }
    }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        TextButton(onClick = { monthText = month.minusMonths(1).toString() },
            modifier = Modifier.semantics { contentDescription = "Previous month" }) { Text("‹") }
        Text(month.format(DateTimeFormatter.ofPattern("MMMM yyyy")), Modifier.weight(1f), textAlign = TextAlign.Center,
            style = MaterialTheme.typography.titleMedium)
        TextButton(onClick = { monthText = month.plusMonths(1).toString() },
            modifier = Modifier.semantics { contentDescription = "Next month" }) { Text("›") }
    }
    val attempts = remember(library, gameId) {
        library.attempts.filter { it.gameId == gameId && it.mode == PuzzleMode.DAILY }.associateBy { it.puzzleDate }
    }
    Row(Modifier.fillMaxWidth()) { listOf("M", "T", "W", "T", "F", "S", "S").forEach {
        Text(it, Modifier.weight(1f), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelMedium)
    } }
    val offset = month.atDay(1).dayOfWeek.value - 1
    val cellCount = ((offset + month.lengthOfMonth() + 6) / 7) * 7
    (0 until cellCount).chunked(7).forEach { week ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            week.forEach { index ->
                val day = index - offset + 1
                if (day !in 1..month.lengthOfMonth()) Spacer(Modifier.weight(1f).height(60.dp))
                else {
                    val date = month.atDay(day).toString()
                    val saved = attempts[date]
                    val chosen = selectedDate == date
                    val progress = remember(saved) { saved?.let(AttemptPresentation::inspect) }
                    val mark = progress?.calendarMark.orEmpty()
                    Column(Modifier.weight(1f).heightIn(min = 60.dp)
                        .background(if (chosen) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                        .clickable { selectedDate = date }
                        .semantics { contentDescription = "$date, ${progress?.label ?: "no saved puzzle"}" }
                        .padding(4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(day.toString()); Text(mark, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
    Text("… unfinished (including Bee opening)   ✓ completed   × not solved   ! recovery", style = MaterialTheme.typography.bodySmall)
    Text(selectedDate, style = MaterialTheme.typography.titleMedium)
    val selected = attempts[selectedDate]
    if (selected == null) Text("No daily puzzle was started for this game on this date.")
    else AttemptCard(selected) { onOpen(selected) }
}

@Composable
private fun CreditsScreen(readAsset: (String) -> String) {
    Text("Words with a history", style = MaterialTheme.typography.headlineMedium)
    Text("ENABLE · Enhanced North American Benchmark Lexicon", style = MaterialTheme.typography.titleMedium)
    Text("Public-domain word list compiled by Alan Beale with M. Cooper and contributors. Used for tWordle guesses, Bee vocabulary, and Stranded bonus words.")
    Text("Source: github.com/dolph/dictionary · enable1.txt\nPublic-domain notice: github.com/BartMassey/wordlists · README-enable2k.txt\nRetrieved October 25, 2026. Exact source hashes and transformations are recorded in the project.")
    var expanded by rememberSaveable { mutableStateOf(false) }
    TextButton(onClick = { expanded = !expanded }) { Text(if (expanded) "Hide source notice" else "Read bundled source notice") }
    if (expanded) Text(remember { runCatching { readAsset("dictionaries/ENABLE-NOTICE.txt") }.getOrDefault("Bundled notice unavailable. Please report this packaging error.") },
        style = MaterialTheme.typography.bodySmall)
    HorizontalDivider()
    Text("Original starter content", style = MaterialTheme.typography.titleMedium)
    Text("Ten puzzles per game were selected or authored for CLEAN Words during development. Category explanations, themes and crossword clues are original starter drafts; they are not copied NYT puzzle collections. Mechanical checks do not establish final fairness or difficulty.")
    Text("Generated word games", style = MaterialTheme.typography.titleMedium)
    Text("tWordle draws from 2,406 selected answers. CLEAN Words used English frequency evidence and WordNet senses to propose candidates and applied the owner’s review decisions. ENABLE remains the accepted guess list.")
    Text("Speling Bee enumerates accepted words from ENABLE. Its common-word score uses an editorial list filtered with English word-frequency data. Frequency estimates usage across many texts. Individual familiarity varies.")
    Text("wordfreq 3.1.1 by Robyn Speer includes freely available SUBTLEX lists by Marc Brysbaert and collaborators. The adapted answer and common-word data is licensed under CC BY-SA 4.0. WordNet 3.0 © 2006 Princeton University.")
    var notice by rememberSaveable { mutableStateOf<String?>(null) }
    listOf("wordfreq release notices" to "WORDFREQ-NOTICE.md", "CC BY-SA 4.0 license" to "CC-BY-SA-4.0.txt",
        "WordNet license" to "WORDNET-LICENSE.txt").forEach { (label, asset) ->
        TextButton(onClick = { notice = if (notice == asset) null else asset }) { Text(label) }
        if (notice == asset) Text(remember(asset) { runCatching { readAsset("credits/$asset") }.getOrDefault("Bundled notice unavailable.") },
            style = MaterialTheme.typography.bodySmall)
    }
    Text("Connektions uses 24 original draft categories and six decoy relationships. It checks for two three-word near-matches and for competing solutions in the recorded relationship model. Human ambiguity review is pending.")
    Text("Crossita fills varied 7×7 layouts offline from an original AI-authored clue and answer pilot. Clues, dimensions and answers are saved with each puzzle; older 5×5 games keep their exact content. The finite pilot has no human fairness or difficulty review, and some answers recur. No published puzzle archive, external clue dataset or first-run download is used.")
    Text("Stranded generates layouts from 20 original draft themes and 201 word sets. Each board saves its clue, words and routes. Theme fairness still needs player review.")
    Text("Word Steps uses the selected tWordle answer list. The app links words that differ by one letter and checks the shortest route before offering a puzzle. The same wordfreq and WordNet credits apply to this vocabulary.")
    Text("Built with Kotlin, AndroidX, Jetpack Compose and Material 3. No ads, accounts, analytics or required internet.")
}

private fun helpFor(id: String): String = when (id) {
    "wordish" -> "Guess a five-letter word in six tries. Green means the letter is in the right place, yellow means it belongs elsewhere, and gray means it has no match. While typing, orange means earlier guesses ruled out that position and red means they ruled out the letter. Tap a green tile to lock it or tap a locked tile to unlock it. Invalid words do not consume a guess."
    "connections" -> "Select four words with a shared connection. Four distinct incorrect guesses end the puzzle. A repeated selection shows its previous feedback. Tap an underlined word in a solved or revealed group to see its explanation."
    "bee" -> "Use four or more letters and always include the center. Letters can repeat. Shuffle rearranges the outer tiles. End puzzle reveals the remaining words and closes the board."
    "strands" -> "Connect neighboring letters, including diagonals, and tap Enter. Find the theme words to fill the board. A distinct valid bonus word earns 1 hint point for four letters, plus 1 per extra letter. Each hint costs 10 points. The first marks a word's cells and the next shows the path."
    "wordsteps" -> "Tap a tile, then its replacement letter on the keyboard. A valid word advances the route. A rejected letter flashes red. A dead end means reaching the target would require revisiting an earlier word. Undo or try another route."
    else -> "Tap a square or clue to choose an entry. The arrows move between unfinished clues. Clear erases the active clue, Enter advances, and Delete moves backward. The phone keyboard supports paste. Check entries marks incorrect letters and records assistance."
}
