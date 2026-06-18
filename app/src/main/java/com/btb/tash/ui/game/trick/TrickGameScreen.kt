package com.btb.tash.ui.game.trick

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.btb.tash.engine.Card
import com.btb.tash.ui.components.HandRow
import com.btb.tash.ui.components.PassDeviceScreen
import com.btb.tash.ui.components.SeatStatusRow
import com.btb.tash.ui.components.TableBanner
import com.btb.tash.ui.components.TrickArea

/** Callbacks the concrete game screens wire to their ViewModel. */
class TrickGameCallbacks(
    val onReady: () -> Unit,
    val onBid: (Int) -> Unit,
    val onPlay: (Card) -> Unit,
    val onContinueTrick: () -> Unit,
    val onContinueRound: () -> Unit,
    val onExit: () -> Unit,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrickGameScreen(
    title: String,
    ui: TrickUiState,
    bidPrompt: String,
    seatStatus: (Int) -> String,
    callbacks: TrickGameCallbacks,
) {
    // The handoff screen replaces everything so the next player sees nothing else.
    if (ui.phase == TrickPhase.HANDOFF) {
        PassDeviceScreen(
            playerName = ui.seatNames[ui.currentSeat],
            subtitle = "It's your turn. Keep the screen to yourself, then continue.",
            onReady = callbacks.onReady,
        )
        return
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    val rounds = if (ui.totalRounds > 0) " · Round ${ui.roundNumber}/${ui.totalRounds}"
                    else " · Round ${ui.roundNumber}"
                    Text("$title$rounds")
                },
                actions = {
                    IconButton(onClick = callbacks.onExit) {
                        Icon(Icons.Filled.Close, contentDescription = "Exit to menu")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            )
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when (ui.phase) {
                TrickPhase.ROUND_RESULT, TrickPhase.GAME_OVER ->
                    SummaryView(ui = ui, callbacks = callbacks)
                else ->
                    TableView(ui = ui, bidPrompt = bidPrompt, seatStatus = seatStatus, callbacks = callbacks)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TableView(
    ui: TrickUiState,
    bidPrompt: String,
    seatStatus: (Int) -> String,
    callbacks: TrickGameCallbacks,
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SeatStatusRow(
            seatNames = ui.seatNames,
            values = ui.seatNames.indices.map(seatStatus),
            highlightSeat = ui.currentSeat,
        )
        TrickArea(plays = ui.trick, seatNames = ui.seatNames)

        Spacer(Modifier.height(0.dp))

        when (ui.phase) {
            TrickPhase.BID -> {
                TableBanner("${ui.seatNames[ui.currentSeat]}: $bidPrompt")
                Spacer(Modifier.height(4.dp))
                Text(
                    "Your hand:",
                    color = MaterialTheme.colorScheme.onBackground,
                    style = MaterialTheme.typography.labelLarge,
                )
                HandRow(
                    cards = ui.hand,
                    legalCards = emptySet(),
                    onPlay = {},
                    enabled = false,
                )
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ui.bidOptions.forEach { value ->
                        FilledTonalButton(onClick = { callbacks.onBid(value) }) {
                            Text(if (value == 0) "Nil" else value.toString())
                        }
                    }
                }
            }

            TrickPhase.PLAY -> {
                TableBanner("${ui.seatNames[ui.currentSeat]}, play a card")
                Spacer(Modifier.weight(1f))
                HandRow(
                    cards = ui.hand,
                    legalCards = ui.legalCards,
                    onPlay = callbacks.onPlay,
                )
            }

            TrickPhase.TRICK_RESULT -> {
                val winner = ui.trickWinnerSeat?.let { ui.seatNames[it] } ?: ""
                TableBanner("$winner wins the trick")
                Spacer(Modifier.weight(1f))
                Button(
                    onClick = callbacks.onContinueTrick,
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Continue") }
            }

            else -> Unit
        }
    }
}

@Composable
private fun SummaryView(ui: TrickUiState, callbacks: TrickGameCallbacks) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val gameOver = ui.phase == TrickPhase.GAME_OVER
        Text(
            if (gameOver) "Game over" else "Round ${ui.roundNumber} complete",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.height(16.dp))

        Surface(
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.padding(16.dp)) {
                ui.roundSummary.forEach { line ->
                    Text(
                        line,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(vertical = 2.dp),
                    )
                }
            }
        }

        if (gameOver && ui.matchResult.isNotEmpty()) {
            Spacer(Modifier.height(16.dp))
            Text(
                ui.matchResult,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
            )
        }

        Spacer(Modifier.height(24.dp))
        Button(
            onClick = if (gameOver) callbacks.onExit else callbacks.onContinueRound,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(if (gameOver) "Back to menu" else "Next round")
        }
    }
}
