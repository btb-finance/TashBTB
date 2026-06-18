package com.btb.tash.ui.game.hearts

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.btb.tash.engine.Card
import com.btb.tash.engine.Rank
import com.btb.tash.engine.Suit
import com.btb.tash.model.MatchConfig
import com.btb.tash.ui.game.trick.BaseTrickGame
import com.btb.tash.ui.game.trick.TrickGameCallbacks
import com.btb.tash.ui.game.trick.TrickGameScreen

/**
 * Hearts: no trump. Each heart is 1 point, the Queen of Spades is 13, and you
 * want the fewest points. The 2♣ leads; hearts can't be led until broken; no
 * points may be discarded on the first trick. Shoot the moon to dump 26 on the
 * table. Play until someone reaches 100; the lowest score wins.
 *
 * Note: [trumpBroken] from the base class is reused here to mean "hearts broken".
 */
class HeartsViewModel(config: MatchConfig) : BaseTrickGame(
    config = config,
    trump = null,
    mustCutWhenVoid = false,
    usesBidding = false,
    totalRounds = 0, // play to 100
) {
    private val twoOfClubs = Card(Rank.TWO, Suit.CLUBS)
    private val queenOfSpades = Card(Rank.QUEEN, Suit.SPADES)

    init { startRound() }

    override fun roundStartLeader(): Int =
        hands.indexOfFirst { hand -> hand.contains(twoOfClubs) }.coerceAtLeast(0)

    override fun onCardPlayed(card: Card) {
        if (card.suit == Suit.HEARTS) trumpBroken = true
    }

    override fun legalPlays(seat: Int): List<Card> {
        val hand = hands[seat]
        val firstTrick = tricksPlayedThisRound == 0
        if (trick.isEmpty()) {
            if (firstTrick) return hand.filter { it == twoOfClubs }
            val nonHearts = hand.filter { it.suit != Suit.HEARTS }
            return if (!trumpBroken && nonHearts.isNotEmpty()) nonHearts else hand
        }
        val leadSuit = trick.first().card.suit
        val follow = hand.filter { it.suit == leadSuit }
        if (follow.isNotEmpty()) return follow
        if (firstTrick) {
            val safe = hand.filter { it.suit != Suit.HEARTS && it != queenOfSpades }
            return safe.ifEmpty { hand }
        }
        return hand
    }

    override fun scoreRound(): List<String> {
        val pts = IntArray(players) { heartPoints(taken[it]) }
        val shooter = (0 until players).firstOrNull { pts[it] == 26 }
        val lines = mutableListOf<String>()
        if (shooter != null) {
            lines += "${names[shooter]} shot the moon! 🌙"
            for (i in 0 until players) {
                val gained = if (i == shooter) 0 else 26
                totals[i] += gained
                lines += "${names[i]}: +$gained  (total ${totals[i].toInt()})"
            }
        } else {
            for (i in 0 until players) {
                totals[i] += pts[i]
                lines += "${names[i]}: +${pts[i]}  (total ${totals[i].toInt()})"
            }
        }
        return lines
    }

    override fun isMatchOver(): Boolean = totals.any { it >= 100 }

    override fun buildMatchResult(): String {
        val best = (0 until players).minByOrNull { totals[it] } ?: 0
        return "${names[best]} wins with the lowest score: ${totals[best].toInt()}!"
    }
}

@Composable
fun HeartsScreen(config: MatchConfig, onExit: () -> Unit) {
    val vm: HeartsViewModel = viewModel { HeartsViewModel(config) }
    val ui = vm.ui
    TrickGameScreen(
        title = "Hearts",
        ui = ui,
        bidPrompt = "",
        seatStatus = { i -> "${ui.totals[i].toInt()} pts" },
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
