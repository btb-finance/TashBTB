package com.btb.tash.engine

/** The four suits of a standard deck. */
enum class Suit(val symbol: String, val isRed: Boolean) {
    SPADES("♠", false),
    HEARTS("♥", true),
    DIAMONDS("♦", true),
    CLUBS("♣", false);
}

/**
 * Card ranks ordered from low (TWO) to high (ACE). [order] is used for
 * comparing strength within a suit; Ace is high in every game here.
 */
enum class Rank(val short: String, val order: Int) {
    TWO("2", 2),
    THREE("3", 3),
    FOUR("4", 4),
    FIVE("5", 5),
    SIX("6", 6),
    SEVEN("7", 7),
    EIGHT("8", 8),
    NINE("9", 9),
    TEN("10", 10),
    JACK("J", 11),
    QUEEN("Q", 12),
    KING("K", 13),
    ACE("A", 14);
}

/** A single playing card. Immutable and comparable within a suit by rank order. */
data class Card(val rank: Rank, val suit: Suit) {
    val isRed: Boolean get() = suit.isRed
    val label: String get() = "${rank.short}${suit.symbol}"

    /** Stable id used as a Compose key. */
    val id: String get() = "${rank.name}_${suit.name}"
}

/** A fresh, ordered 52-card deck. */
fun standardDeck(): List<Card> =
    Suit.entries.flatMap { suit -> Rank.entries.map { rank -> Card(rank, suit) } }

/** A sensible display order: group by suit, high rank first. */
fun List<Card>.sortedForHand(): List<Card> =
    sortedWith(compareBy({ it.suit.ordinal }, { -it.rank.order }))
