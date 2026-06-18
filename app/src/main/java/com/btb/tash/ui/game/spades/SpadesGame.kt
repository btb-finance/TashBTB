package com.btb.tash.ui.game.spades

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.btb.tash.engine.Card
import com.btb.tash.engine.Suit
import com.btb.tash.model.MatchConfig
import com.btb.tash.ui.game.trick.BaseTrickGame
import com.btb.tash.ui.game.trick.TrickGameCallbacks
import com.btb.tash.ui.game.trick.TrickGameScreen

/**
 * Spades: partners are seats {0,2} (Team A) and {1,3} (Team B). Bid 0 for Nil.
 * Spades can't be led until broken. Teams score 10 per bid trick, +1 per bag,
 * and ten accumulated bags costs 100 points.
 */
class SpadesViewModel(config: MatchConfig) : BaseTrickGame(
    config = config,
    trump = Suit.SPADES,
    mustCutWhenVoid = false,
    usesBidding = true,
    totalRounds = 5,
) {
    private val teamBags = intArrayOf(0, 0)

    init { startRound() }

    override fun bidOptionsFor(seat: Int): List<Int> = (0..13).toList()

    override fun openingLeadOptions(hand: List<Card>): List<Card> {
        if (!trumpBroken) {
            val nonSpades = hand.filter { it.suit != Suit.SPADES }
            if (nonSpades.isNotEmpty()) return nonSpades
        }
        return hand
    }

    override fun scoreRound(): List<String> {
        val lines = mutableListOf<String>()
        for (t in 0..1) {
            val seats = listOf(t, t + 2)
            val nilSeats = seats.filter { bids[it] == 0 }
            val contractBid = seats.filter { bids[it] != 0 }.sumOf { bids[it] ?: 0 }
            val teamTricks = seats.sumOf { tricksWon[it] }
            var score = 0

            if (contractBid > 0) {
                if (teamTricks >= contractBid) {
                    val bags = teamTricks - contractBid
                    score += contractBid * 10 + bags
                    teamBags[t] += bags
                } else {
                    score -= contractBid * 10
                }
            } else {
                // Whole team went nil: every trick is a bag.
                teamBags[t] += teamTricks
                score += teamTricks
            }

            for (n in nilSeats) {
                score += if (tricksWon[n] == 0) 100 else -100
            }

            while (teamBags[t] >= 10) {
                score -= 100
                teamBags[t] -= 10
            }

            totals[seats[0]] += score
            totals[seats[1]] += score

            val label = if (t == 0) "Team A" else "Team B"
            val who = "${names[seats[0]]} & ${names[seats[1]]}"
            val nilNote = if (nilSeats.isNotEmpty()) " (nil)" else ""
            lines += "$label ($who): bid $contractBid$nilNote, won $teamTricks  →  ${signed(score)}  " +
                "(total ${totals[seats[0]].toInt()}, bags ${teamBags[t]})"
        }
        return lines
    }

    override fun isMatchOver(): Boolean = roundNumber >= totalRounds

    override fun buildMatchResult(): String {
        val teamA = totals[0].toInt()
        val teamB = totals[1].toInt()
        return when {
            teamA > teamB -> "Team A wins $teamA–$teamB!"
            teamB > teamA -> "Team B wins $teamB–$teamA!"
            else -> "It's a tie at $teamA each!"
        }
    }

    private fun signed(v: Int): String = (if (v >= 0) "+" else "") + v
}

@Composable
fun SpadesScreen(config: MatchConfig, onExit: () -> Unit) {
    val vm: SpadesViewModel = viewModel { SpadesViewModel(config) }
    val ui = vm.ui
    TrickGameScreen(
        title = "Spades",
        ui = ui,
        bidPrompt = "bid your tricks (0 = Nil)",
        seatStatus = { i ->
            val bid = ui.bids[i]?.let { if (it == 0) "Nil" else it.toString() } ?: "–"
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
