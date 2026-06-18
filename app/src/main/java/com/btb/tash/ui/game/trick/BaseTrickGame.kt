package com.btb.tash.ui.game.trick

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.btb.tash.engine.Card
import com.btb.tash.engine.PlayedCard
import com.btb.tash.engine.Suit
import com.btb.tash.engine.TrickRules
import com.btb.tash.model.MatchConfig

enum class TrickPhase { HANDOFF, BID, PLAY, TRICK_RESULT, ROUND_RESULT, GAME_OVER }

/** Immutable snapshot the Compose screens render. */
data class TrickUiState(
    val phase: TrickPhase,
    val currentSeat: Int,
    val seatNames: List<String>,
    val hand: List<Card>,
    val legalCards: Set<Card>,
    val trick: List<PlayedCard>,
    val bids: List<Int?>,
    val tricksWon: List<Int>,
    val totals: List<Double>,
    val bidOptions: List<Int>,
    val roundNumber: Int,
    val totalRounds: Int,
    val trickWinnerSeat: Int?,
    val roundSummary: List<String>,
    val matchResult: String,
)

/**
 * Drives a generic trick-taking match for pass-and-play. Subclasses supply the
 * trump suit, optional bidding, lead restrictions, scoring and match length.
 *
 * Fixed per-game configuration is passed through the constructor (rather than
 * overridden vals) so it is available before [startRound] runs — subclasses call
 * [startRound] from their own `init` block once their state is initialised.
 */
abstract class BaseTrickGame(
    protected val config: MatchConfig,
    protected val trump: Suit?,
    protected val mustCutWhenVoid: Boolean,
    protected val usesBidding: Boolean,
    /** Number of rounds for fixed-length games; 0 means "play until a score target". */
    protected val totalRounds: Int,
) : ViewModel() {

    protected val players = config.playerCount
    protected val names = config.playerNames

    protected val hands = MutableList(players) { mutableListOf<Card>() }
    protected val taken = MutableList(players) { mutableListOf<Card>() }
    protected val bids = MutableList<Int?>(players) { null }
    protected val tricksWon = IntArray(players)
    protected val totals = DoubleArray(players)
    protected val trick = mutableListOf<PlayedCard>()

    protected var currentSeat = 0
    protected var trickLeader = 0
    protected var roundNumber = 1
    protected var tricksPlayedThisRound = 0
    protected var trumpBroken = false
    private var bidsMade = 0
    private var inBidding = false
    private var phase = TrickPhase.HANDOFF
    private var trickWinnerSeat: Int? = null
    private var roundSummary: List<String> = emptyList()
    private var matchResult: String = ""

    var ui by mutableStateOf(buildState())
        private set

    // ----- Subclass configuration hooks -----

    /** Seat that leads the first trick of a round. */
    protected open fun roundStartLeader(): Int = (roundNumber - 1) % players

    /** Bid choices for [seat]; default 1..13. */
    protected open fun bidOptionsFor(seat: Int): List<Int> = (1..13).toList()

    /** Legal cards for [seat] given the current trick. */
    protected open fun legalPlays(seat: Int): List<Card> {
        val hand = hands[seat]
        if (trick.isEmpty()) return openingLeadOptions(hand)
        return TrickRules.legalFollowMoves(hand, trick, trump, mustCutWhenVoid)
    }

    /** Cards a seat may lead with (used when the trick is empty). */
    protected open fun openingLeadOptions(hand: List<Card>): List<Card> = hand

    /** Side effects when a card hits the table (e.g. marking trump broken). */
    protected open fun onCardPlayed(card: Card) {
        if (trump != null && card.suit == trump && trick.firstOrNull()?.card?.suit != trump) {
            trumpBroken = true
        }
    }

    /** Score the completed round, mutate [totals], and return summary lines. */
    protected abstract fun scoreRound(): List<String>

    protected abstract fun isMatchOver(): Boolean

    protected abstract fun buildMatchResult(): String

    // ----- Lifecycle -----

    /** Subclasses must call this from their own `init` block to deal the first round. */
    protected fun startRound() {
        val dealt = TrickRules.deal(players)
        for (i in 0 until players) {
            hands[i] = dealt[i].toMutableList()
            taken[i].clear()
            bids[i] = null
            tricksWon[i] = 0
        }
        trick.clear()
        trumpBroken = false
        tricksPlayedThisRound = 0
        bidsMade = 0
        inBidding = usesBidding
        trickLeader = roundStartLeader()
        currentSeat = trickLeader
        trickWinnerSeat = null
        phase = TrickPhase.HANDOFF
        refresh()
    }

    // ----- Player actions called from the UI -----

    /** Called from the pass-the-phone screen once the next player is ready. */
    fun onReady() {
        phase = if (inBidding && bids[currentSeat] == null) TrickPhase.BID else TrickPhase.PLAY
        refresh()
    }

    fun submitBid(value: Int) {
        if (phase != TrickPhase.BID) return
        bids[currentSeat] = value
        bidsMade++
        if (bidsMade >= players) {
            inBidding = false
            currentSeat = trickLeader
        } else {
            currentSeat = (currentSeat + 1) % players
        }
        phase = TrickPhase.HANDOFF
        refresh()
    }

    fun playCard(card: Card) {
        if (phase != TrickPhase.PLAY) return
        if (card !in legalPlays(currentSeat)) return
        hands[currentSeat].remove(card)
        trick.add(PlayedCard(currentSeat, card))
        onCardPlayed(card)
        if (trick.size < players) {
            currentSeat = (currentSeat + 1) % players
            phase = TrickPhase.HANDOFF
        } else {
            resolveTrick()
        }
        refresh()
    }

    private fun resolveTrick() {
        val winner = TrickRules.winningSeat(trick, trump)
        tricksWon[winner]++
        taken[winner].addAll(trick.map { it.card })
        tricksPlayedThisRound++
        trickLeader = winner
        currentSeat = winner
        trickWinnerSeat = winner
        phase = TrickPhase.TRICK_RESULT
    }

    /** Advance past the trick-result banner. */
    fun continueAfterTrick() {
        if (phase != TrickPhase.TRICK_RESULT) return
        trick.clear()
        trickWinnerSeat = null
        val roundOver = hands.all { it.isEmpty() }
        if (roundOver) {
            roundSummary = scoreRound()
            if (isMatchOver()) {
                matchResult = buildMatchResult()
                phase = TrickPhase.GAME_OVER
            } else {
                phase = TrickPhase.ROUND_RESULT
            }
        } else {
            phase = TrickPhase.HANDOFF
        }
        refresh()
    }

    /** Start the next round from the round-summary screen. */
    fun continueAfterRound() {
        if (phase != TrickPhase.ROUND_RESULT) return
        roundNumber++
        startRound()
    }

    // ----- State assembly -----

    private fun refresh() {
        ui = buildState()
    }

    private fun buildState(): TrickUiState = TrickUiState(
        phase = phase,
        currentSeat = currentSeat,
        seatNames = names,
        hand = hands[currentSeat].toList(),
        legalCards = if (phase == TrickPhase.PLAY) legalPlays(currentSeat).toSet() else emptySet(),
        trick = trick.toList(),
        bids = bids.toList(),
        tricksWon = tricksWon.toList(),
        totals = totals.toList(),
        bidOptions = if (phase == TrickPhase.BID) bidOptionsFor(currentSeat) else emptyList(),
        roundNumber = roundNumber,
        totalRounds = totalRounds,
        trickWinnerSeat = trickWinnerSeat,
        roundSummary = roundSummary,
        matchResult = matchResult,
    )

    // Helpers shared by subclasses.
    protected fun heartPoints(cards: List<Card>): Int {
        var total = 0
        for (card in cards) {
            total += when {
                card.suit == Suit.HEARTS -> 1
                card.rank.name == "QUEEN" && card.suit == Suit.SPADES -> 13
                else -> 0
            }
        }
        return total
    }
}
