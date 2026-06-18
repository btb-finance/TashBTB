package com.btb.tash.ui.game.callbreak

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.btb.tash.engine.Suit
import com.btb.tash.model.MatchConfig
import com.btb.tash.ui.game.trick.BaseTrickGame
import com.btb.tash.ui.game.trick.TrickGameCallbacks
import com.btb.tash.ui.game.trick.TrickGameScreen

/** Callbreak: 4 players, spades trump, you must cut when void, bid 1–13. */
class CallbreakViewModel(config: MatchConfig) : BaseTrickGame(
    config = config,
    trump = Suit.SPADES,
    mustCutWhenVoid = true,
    usesBidding = true,
    totalRounds = 5,
) {
    init { startRound() }

    override fun bidOptionsFor(seat: Int): List<Int> = (1..13).toList()

    override fun scoreRound(): List<String> {
        val lines = mutableListOf<String>()
        for (i in 0 until players) {
            val bid = bids[i] ?: 0
            val won = tricksWon[i]
            val delta = if (won >= bid) bid + (won - bid) * 0.1 else -bid.toDouble()
            totals[i] += delta
            lines += "${names[i]}: bid $bid, won $won  →  ${signed(delta)}  (total ${oneDp(totals[i])})"
        }
        return lines
    }

    override fun isMatchOver(): Boolean = roundNumber >= totalRounds

    override fun buildMatchResult(): String {
        val best = (0 until players).maxByOrNull { totals[it] } ?: 0
        return "${names[best]} wins with ${oneDp(totals[best])} points!"
    }

    private fun oneDp(v: Double): String = "%.1f".format(v)
    private fun signed(v: Double): String = (if (v >= 0) "+" else "") + oneDp(v)
}

@Composable
fun CallbreakScreen(config: MatchConfig, onExit: () -> Unit) {
    val vm: CallbreakViewModel = viewModel { CallbreakViewModel(config) }
    val ui = vm.ui
    TrickGameScreen(
        title = "Callbreak",
        ui = ui,
        bidPrompt = "how many tricks will you win?",
        seatStatus = { i ->
            val bid = ui.bids[i]?.toString() ?: "–"
            "${ui.tricksWon[i]}/$bid"
        },
        callbacks = TrickGameCallbacks(
            onReady = vm::onReady,
            onBid = vm::submitBid,
            onPlay = vm::playCard,
            onContinueTrick = vm::continueAfterTrick,
            onContinueRound = vm::continueAfterRound,
            onExit = onExit,
        ),
    )
}
