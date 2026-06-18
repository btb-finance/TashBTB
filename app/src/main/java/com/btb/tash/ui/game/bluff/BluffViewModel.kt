package com.btb.tash.ui.game.bluff

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.btb.tash.engine.Card
import com.btb.tash.engine.Rank
import com.btb.tash.engine.sortedForHand
import com.btb.tash.engine.standardDeck
import com.btb.tash.model.MatchConfig

enum class BluffPhase { HANDOFF, SELECT, CHALLENGE, REVEAL, GAME_OVER }

data class BluffUiState(
    val phase: BluffPhase,
    val currentSeat: Int,
    val seatNames: List<String>,
    val handCounts: List<Int>,
    val hand: List<Card>,
    val selection: Set<String>,
    val claimRank: Rank,
    val pileSize: Int,
    val placedCount: Int,
    val lastClaim: String,
    val revealCards: List<Card>,
    val revealText: String,
    val winnerName: String?,
)

/**
 * Bluff (a.k.a. Cheat). Each turn the active player must place 1–4 cards face
 * down, claiming they are all of the current rank (which climbs 2→A→2…). Anyone
 * may call bluff: if the claim was a lie the bluffer takes the pile, otherwise
 * the challenger does. First to empty their hand wins.
 */
class BluffViewModel(config: MatchConfig) : ViewModel() {

    private val players = config.playerCount
    private val names = config.playerNames
    private val ranks = Rank.entries.toList() // 2..A

    private val hands: MutableList<MutableList<Card>>
    private val pile = mutableListOf<Card>()
    private val selected = linkedSetOf<Card>()

    private var currentSeat = 0
    private var turnIndex = 0
    private var phase = BluffPhase.HANDOFF

    private var lastSeat = 0
    private var lastCards = listOf<Card>()
    private var lastClaimRank = ranks.first()

    private var revealCards = listOf<Card>()
    private var revealText = ""
    private var winner: Int? = null

    var ui by mutableStateOf<BluffUiState>(placeholder())
        private set

    init {
        val deck = standardDeck().shuffled()
        hands = MutableList(players) { mutableListOf() }
        deck.forEachIndexed { i, card -> hands[i % players].add(card) }
        hands.forEach { it.sortWith(compareBy({ c -> c.suit.ordinal }, { c -> -c.rank.order })) }
        refresh()
    }

    private fun claimRank(): Rank = ranks[turnIndex % ranks.size]

    fun onReady() {
        phase = BluffPhase.SELECT
        selected.clear()
        refresh()
    }

    fun toggleCard(card: Card) {
        if (phase != BluffPhase.SELECT) return
        if (card in selected) {
            selected.remove(card)
        } else if (selected.size < 4) {
            selected.add(card)
        }
        refresh()
    }

    fun placeSelected() {
        if (phase != BluffPhase.SELECT || selected.isEmpty()) return
        lastSeat = currentSeat
        lastCards = selected.toList()
        lastClaimRank = claimRank()
        hands[currentSeat].removeAll(selected)
        selected.clear()
        phase = BluffPhase.CHALLENGE
        refresh()
    }

    /** Nobody challenged the claim. */
    fun passChallenge() {
        if (phase != BluffPhase.CHALLENGE) return
        pile.addAll(lastCards)
        if (hands[lastSeat].isEmpty()) {
            winner = lastSeat
            phase = BluffPhase.GAME_OVER
        } else {
            advanceTurn()
            phase = BluffPhase.HANDOFF
        }
        refresh()
    }

    /** [challenger] calls bluff on the last claim. */
    fun challenge(challenger: Int) {
        if (phase != BluffPhase.CHALLENGE) return
        val truthful = lastCards.all { it.rank == lastClaimRank }
        revealCards = lastCards
        val claimText = "${lastCards.size} × ${lastClaimRank.short}"
        val loser: Int
        if (truthful) {
            loser = challenger
            revealText = "The claim was TRUE ($claimText)! ${names[challenger]} was wrong and takes the pile."
        } else {
            loser = lastSeat
            revealText = "Bluff caught! ${names[lastSeat]} claimed $claimText. They take the pile."
        }
        // Loser collects the pile plus the disputed cards.
        val collected = pile.toList() + lastCards
        pile.clear()
        hands[loser].addAll(collected)
        hands[loser].sortWith(compareBy({ it.suit.ordinal }, { -it.rank.order }))

        // A truthful final play empties the placer's hand: they win.
        if (truthful && hands[lastSeat].isEmpty()) {
            winner = lastSeat
        }
        phase = BluffPhase.REVEAL
        refresh()
    }

    fun continueAfterReveal() {
        if (phase != BluffPhase.REVEAL) return
        revealCards = emptyList()
        if (winner != null) {
            phase = BluffPhase.GAME_OVER
        } else {
            advanceTurn()
            phase = BluffPhase.HANDOFF
        }
        refresh()
    }

    private fun advanceTurn() {
        currentSeat = (lastSeat + 1) % players
        turnIndex++
    }

    private fun refresh() {
        ui = BluffUiState(
            phase = phase,
            currentSeat = currentSeat,
            seatNames = names,
            handCounts = hands.map { it.size },
            hand = hands[currentSeat].toList().sortedForHand(),
            selection = selected.map { it.id }.toSet(),
            claimRank = claimRank(),
            pileSize = pile.size,
            placedCount = lastCards.size,
            lastClaim = "${names[lastSeat]} claims ${lastCards.size} × ${lastClaimRank.short}",
            revealCards = revealCards,
            revealText = revealText,
            winnerName = winner?.let { names[it] },
        )
    }

    private fun placeholder(): BluffUiState = BluffUiState(
        phase = BluffPhase.HANDOFF,
        currentSeat = 0,
        seatNames = names,
        handCounts = List(players) { 13 },
        hand = emptyList(),
        selection = emptySet(),
        claimRank = ranks.first(),
        pileSize = 0,
        placedCount = 0,
        lastClaim = "",
        revealCards = emptyList(),
        revealText = "",
        winnerName = null,
    )
}
