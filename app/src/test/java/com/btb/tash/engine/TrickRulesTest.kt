package com.btb.tash.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class TrickRulesTest {

    @Test
    fun deck_has_52_unique_cards() {
        val deck = standardDeck()
        assertEquals(52, deck.size)
        assertEquals(52, deck.toSet().size)
    }

    @Test
    fun deal_splits_evenly_and_uses_every_card() {
        val hands = TrickRules.deal(4, Random(1))
        assertEquals(4, hands.size)
        assertTrue(hands.all { it.size == 13 })
        assertEquals(52, hands.flatten().toSet().size)
    }

    @Test
    fun trump_beats_lead_suit() {
        val plays = listOf(
            PlayedCard(0, Card(Rank.ACE, Suit.HEARTS)),
            PlayedCard(1, Card(Rank.TWO, Suit.SPADES)),
            PlayedCard(2, Card(Rank.KING, Suit.HEARTS)),
            PlayedCard(3, Card(Rank.THREE, Suit.CLUBS)),
        )
        assertEquals(1, TrickRules.winningSeat(plays, Suit.SPADES))
    }

    @Test
    fun without_trump_highest_lead_suit_wins() {
        val plays = listOf(
            PlayedCard(0, Card(Rank.ACE, Suit.HEARTS)),
            PlayedCard(1, Card(Rank.TWO, Suit.SPADES)),
            PlayedCard(2, Card(Rank.KING, Suit.HEARTS)),
        )
        assertEquals(0, TrickRules.winningSeat(plays, null))
    }

    @Test
    fun must_follow_suit_when_able() {
        val hand = listOf(
            Card(Rank.TWO, Suit.HEARTS), Card(Rank.KING, Suit.HEARTS),
            Card(Rank.ACE, Suit.SPADES),
        )
        val trick = listOf(PlayedCard(0, Card(Rank.NINE, Suit.HEARTS)))
        val moves = TrickRules.legalFollowMoves(hand, trick, Suit.SPADES, mustCutWhenVoid = true)
        assertEquals(2, moves.size)
        assertTrue(moves.all { it.suit == Suit.HEARTS })
    }

    @Test
    fun must_cut_with_trump_when_void() {
        val hand = listOf(Card(Rank.ACE, Suit.SPADES), Card(Rank.FIVE, Suit.CLUBS))
        val trick = listOf(PlayedCard(0, Card(Rank.NINE, Suit.HEARTS)))
        val moves = TrickRules.legalFollowMoves(hand, trick, Suit.SPADES, mustCutWhenVoid = true)
        assertEquals(1, moves.size)
        assertEquals(Suit.SPADES, moves.first().suit)
    }

    @Test
    fun no_must_cut_allows_any_card_when_void() {
        val hand = listOf(Card(Rank.ACE, Suit.SPADES), Card(Rank.FIVE, Suit.CLUBS))
        val trick = listOf(PlayedCard(0, Card(Rank.NINE, Suit.HEARTS)))
        val moves = TrickRules.legalFollowMoves(hand, trick, Suit.SPADES, mustCutWhenVoid = false)
        assertEquals(2, moves.size)
    }
}
