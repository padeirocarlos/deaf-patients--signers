package org.pontedesinais

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import org.pontedesinais.content.CardContentException
import org.pontedesinais.content.CardRepository
import org.pontedesinais.content.CardType
import org.pontedesinais.content.LoadedCards
import org.pontedesinais.content.resolveCardOptions
import org.pontedesinais.content.resolveFollowUpOptions
import org.pontedesinais.kiosk.KioskController
import org.pontedesinais.rules.FlagRules
import org.pontedesinais.rules.buildSummary
import org.pontedesinais.session.SessionState
import org.pontedesinais.stats.SessionCount
import org.pontedesinais.stats.SessionCounter
import org.pontedesinais.ui.AnswerSpec
import org.pontedesinais.ui.CardScreen
import org.pontedesinais.ui.EndScreen
import org.pontedesinais.ui.HomeScreen
import org.pontedesinais.ui.SummaryScreen
import org.pontedesinais.ui.theme.PonteDeSinaisTheme
import java.io.File
import java.time.LocalDate

class MainActivity : ComponentActivity() {

    private var session: SessionState? = null
    private lateinit var kiosk: KioskController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        kiosk = KioskController(this)

        // FR-1: load the cards. If the file is broken, refuse to run a session and tell
        // the technician plainly (this is a tablet setup error, not a patient-flow error).
        val loaded: Result<LoadedCards> = runCatching {
            CardRepository { assets.open("content/cards.json") }.load()
        }

        setContent {
            PonteDeSinaisTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    loaded.fold(
                        onSuccess = { cards ->
                            PonteDeSinaisApp(
                                loaded = cards,
                                onExitKiosk = { kiosk.disable() },
                                registerSession = { s -> session = s }
                            )
                        },
                        onFailure = { ContentError(it) }
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // NFR-5: lock the tablet to this app. No-op unless this app is the device owner,
        // so ordinary devices (and tests) are unaffected.
        kiosk.enable()
    }

    override fun onStop() {
        super.onStop()
        // App closing → wipe answers (constitution rule 5, FR-11).
        if (isFinishing) session?.clear()
    }

    override fun onDestroy() {
        session?.clear()
        super.onDestroy()
    }
}

private sealed interface Screen {
    data object Home : Screen
    data object InSession : Screen
    data object Summary : Screen
    data object Ended : Screen
}

// Facility code format is still an open question in the spec; a placeholder until the
// health directorate decides (specs/001-video-cards/spec.md, Open questions).
private const val FACILITY_CODE = "DEMO"

@Composable
private fun PonteDeSinaisApp(
    loaded: LoadedCards,
    onExitKiosk: () -> Unit,
    registerSession: (SessionState) -> Unit
) {
    val context = LocalContext.current
    var screen by remember { mutableStateOf<Screen>(Screen.Home) }
    var startedAtMillis by remember { mutableLongStateOf(0L) }
    val session = remember { SessionState(loaded.cards).also(registerSession) }
    val counter = remember { SessionCounter(File(context.filesDir, "session_counts.jsonl")) }

    // FR-12 + FR-11 + AC-9: save one anonymous count, then wipe every answer.
    fun endAndClear() {
        val minutes = if (startedAtMillis == 0L) 0
            else ((System.currentTimeMillis() - startedAtMillis) / 60_000L).toInt()
        counter.record(
            SessionCount(
                date = LocalDate.now().toString(),
                facilityCode = FACILITY_CODE,
                cardsShown = session.cardsShown,
                minutes = minutes
            )
        )
        session.clear()
        screen = Screen.Ended
    }

    when (screen) {
        Screen.Home -> HomeScreen(
            onStartCards = {
                session.clear()
                startedAtMillis = System.currentTimeMillis()
                screen = Screen.InSession
            },
            onStartInterpreter = { /* spec 002 — live interpreter, separate feature */ },
            onExitKiosk = onExitKiosk
        )

        Screen.InSession -> {
            val card = session.current
            // Past the last card: go to the nurse summary (answers stay in memory until the
            // nurse taps "Terminar e apagar" there).
            LaunchedEffect(card == null) {
                if (card == null) screen = Screen.Summary
            }
            // FR-7: an answer may start a live call. Spec 002 is a separate feature, so for
            // now we just clear the pending action; the session continues.
            LaunchedEffect(session.pendingAction) {
                if (session.pendingAction != null) session.consumeAction()
            }
            if (card != null) {
                val sets = loaded.optionSets
                val spec: AnswerSpec
                val subtitle: String
                when (session.mode) {
                    SessionState.Mode.QUESTION -> {
                        spec = AnswerSpec(card.type, resolveCardOptions(card, sets), card.multiple)
                        // An instruction with blanks (__) shows its filled sentence inside the
                        // answer area once the nurse sets the numbers, so hide the raw subtitle.
                        subtitle = if (card.type == CardType.INSTRUCTION && card.textPt.contains("__")) {
                            ""
                        } else {
                            card.textPt
                        }
                    }
                    SessionState.Mode.FOLLOW_UP -> {
                        val fu = card.followUp!!
                        spec = AnswerSpec(fu.type, resolveFollowUpOptions(card, sets), multiple = false)
                        subtitle = fu.summaryLabelPt
                    }
                }
                CardScreen(
                    card = card,
                    spec = spec,
                    subtitle = subtitle,
                    canGoBack = !session.isFirst,
                    onAnswer = { session.submitAnswer(it) },
                    onAdvance = { session.next() },
                    onBack = { session.back() },
                    onInterpreter = { /* spec 002 */ },
                    onFinish = { screen = Screen.Summary }
                )
            }
        }

        Screen.Summary -> {
            val answers = session.answersSnapshot()
            SummaryScreen(
                rows = buildSummary(loaded.cards, answers, loaded.optionSets),
                flags = FlagRules.evaluate(loaded.cards, answers),
                onEnd = { endAndClear() },
                onInterpreter = { /* spec 002 */ }
            )
        }

        Screen.Ended -> EndScreen(onReturnHome = { screen = Screen.Home })
    }
}

@Composable
private fun ContentError(error: Throwable, modifier: Modifier = Modifier) {
    val message = (error as? CardContentException)?.message ?: error.message ?: "Erro de conteúdo"
    Column(
        modifier = modifier.fillMaxSize().padding(40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Problema no conteúdo do tablet",
            style = MaterialTheme.typography.headlineMedium
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(top = 16.dp)
        )
    }
}
