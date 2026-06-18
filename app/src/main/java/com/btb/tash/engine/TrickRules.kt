package com.btb.tash.engine

import kotlin.random.Random

/** One card played into the current trick by a given seat. */
data class PlayedCard(val seat: Int, val card: Card)

/** Shared helpers for trick-taking games (Callbreak, Spades, Hearts). */
object TrickRules {

    /** Deal a shuffled 52-card deck evenly to [players] hands (4 players -> 13 each). */
    fun deal(players: Int, random: Random = Random.Default): List<List<Card>> {
        val deck = standardDeck().shuffled(random)
        val hands = List(players) { mutableListOf<Card>() }
        deck.forEachIndexed { index, card -> hands[index % players].add(card) }
        return hands.map { it.sortedForHand() }
    }

    /**
     * Index into [plays] of the winning card.
     * Lead suit is the suit of the first card. If a [trump] suit is supplied and
     * any trump was played, the highest trump wins; otherwise the highest card of
     * the lead suit wins.
     */
    fun winningSeat(plays: List<PlayedCard>, trump: Suit?): Int {
        require(plays.isNotEmpty())
        val leadSuit = plays.first().card.suit
        val trumpPlays = if (trump != null) plays.filter { it.card.suit == trump } else emptyList()
        val contenders = trumpPlays.ifEmpty { plays.filter { it.card.suit == leadSuit } }
        return contenders.maxBy { it.card.rank.order }.seat
    }

    /**
     * Cards a player may legally play given the current [hand] and the cards
     * already in the trick. Pass [trump] for must-cut games (Callbreak); pass
     * null when there is no must-trump obligation (Spades, Hearts).
     *
     * @param mustCutWhenVoid when true and the player cannot follow suit, they
     *        must play a trump if they hold one (Callbreak behaviour).
     */
    fun legalFollowMoves(
        hand: List<Card>,
        trickSoFar: List<PlayedCard>,
        trump: Suit?,
        mustCutWhenVoid: Boolean,
    ): List<Card> {
        if (trickSoFar.isEmpty()) return hand
        val leadSuit = trickSoFar.first().card.suit
        val sameSuit = hand.filter { it.suit == leadSuit }
        if (sameSuit.isNotEmpty()) return sameSuit
        if (mustCutWhenVoid && trump != null) {
            val trumps = hand.filter { it.suit == trump }
            if (trumps.isNotEmpty()) return trumps
        }
        return hand
    }
}
