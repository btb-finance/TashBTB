package com.btb.tash.ui.game.bluff

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.btb.tash.model.MatchConfig
import com.btb.tash.ui.components.CardBackView
import com.btb.tash.ui.components.PassDeviceScreen
import com.btb.tash.ui.components.PlayingCardView
import com.btb.tash.ui.components.SeatStatusRow
import com.btb.tash.ui.components.TableBanner

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BluffScreen(config: MatchConfig, onExit: () -> Unit) {
    val vm: BluffViewModel = viewModel { BluffViewModel(config) }
    val ui = vm.ui

    if (ui.phase == BluffPhase.HANDOFF) {
        PassDeviceScreen(
            playerName = ui.seatNames[ui.currentSeat],
            subtitle = "Your turn — you'll place cards claiming they are ${ui.claimRank.short}'s. " +
                "Keep the screen to yourself.",
            onReady = vm::onReady,
        )
        return
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Bluff · Pile ${ui.pileSize}") },
                actions = {
                    IconButton(onClick = onExit) {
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
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SeatStatusRow(
                seatNames = ui.seatNames,
                values = ui.handCounts.map { "$it cards" },
                highlightSeat = ui.currentSeat,
            )

            when (ui.phase) {
                BluffPhase.SELECT -> SelectView(vm = vm, ui = ui)
                BluffPhase.CHALLENGE -> ChallengeView(vm = vm, ui = ui)
                BluffPhase.REVEAL -> RevealView(vm = vm, ui = ui)
                BluffPhase.GAME_OVER -> GameOverView(ui = ui, onExit = onExit)
                BluffPhase.HANDOFF -> Unit
            }
        }
    }
}

@Composable
private fun SelectView(vm: BluffViewModel, ui: BluffUiState) {
    TableBanner(
        "${ui.seatNames[ui.currentSeat]}: place 1–4 cards as ${ui.claimRank.short}'s " +
            "(bluffing is allowed!)",
    )
    Spacer(Modifier.height(8.dp))
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        ui.hand.forEach { card ->
            PlayingCardView(
                card = card,
                width = 58.dp,
                selected = card.id in ui.selection,
                onClick = { vm.toggleCard(card) },
            )
        }
    }
    Spacer(Modifier.height(12.dp))
    Button(
        onClick = vm::placeSelected,
        enabled = ui.selection.isNotEmpty(),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text("Place ${ui.selection.size} card(s) as ${ui.claimRank.short}")
    }
}

@Composable
private fun ChallengeView(vm: BluffViewModel, ui: BluffUiState) {
    Spacer(Modifier.height(8.dp))
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(minOf(ui.placedCount, 4)) { CardBackView(width = 46.dp) }
        }
    }
    Spacer(Modifier.height(8.dp))
    TableBanner(ui.lastClaim + "  ·  Does anyone call bluff?")
    Spacer(Modifier.height(8.dp))
    ui.seatNames.forEachIndexed { i, name ->
        if (i != ui.currentSeat) {
            OutlinedButton(
                onClick = { vm.challenge(i) },
                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
            ) { Text("$name calls bluff!") }
        }
    }
    Spacer(Modifier.height(4.dp))
    Button(onClick = vm::passChallenge, modifier = Modifier.fillMaxWidth()) {
        Text("Nobody challenges — next player")
    }
}

@Composable
private fun RevealView(vm: BluffViewModel, ui: BluffUiState) {
    Spacer(Modifier.height(8.dp))
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        ui.revealCards.forEach { card -> PlayingCardView(card = card, width = 56.dp) }
    }
    Spacer(Modifier.height(12.dp))
    TableBanner(ui.revealText)
    Spacer(Modifier.height(12.dp))
    Button(onClick = vm::continueAfterReveal, modifier = Modifier.fillMaxWidth()) {
        Text("Continue")
    }
}

@Composable
private fun GameOverView(ui: BluffUiState, onExit: () -> Unit) {
    Spacer(Modifier.height(24.dp))
    Text(
        "${ui.winnerName} empties their hand and wins!",
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.primary,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
    )
    Spacer(Modifier.height(24.dp))
    Button(onClick = onExit, modifier = Modifier.fillMaxWidth()) {
        Text("Back to menu")
    }
}
