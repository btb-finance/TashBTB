package com.btb.tash.model

/** The catalogue of games available in the app. */
enum class GameType(
    val displayName: String,
    val tagline: String,
    val players: Int,
    val partnership: Boolean,
    val rulesSummary: String,
) {
    CALLBREAK(
        displayName = "Callbreak",
        tagline = "Bid your tricks · Spades are trump",
        players = 4,
        partnership = false,
        rulesSummary = "Each of 4 players bids how many of the 13 tricks they will win. " +
            "Spades are always trump and you must cut with a spade when you can't follow suit. " +
            "Make your bid to score it (plus a little for overtricks); miss it and you lose the bid.",
    ),
    SPADES(
        displayName = "Spades",
        tagline = "Partners · Bid & nil · Spades trump",
        players = 4,
        partnership = true,
        rulesSummary = "Partners sit across from each other (you + player 3 vs the others). " +
            "Each player bids their tricks; bid 0 for a risky Nil. Spades can't be led until 'broken'. " +
            "Teams score 10 per bid trick, +1 per overtrick (bag). Ten bags costs 100 points.",
    ),
    HEARTS(
        displayName = "Hearts",
        tagline = "Avoid hearts & the Queen of Spades",
        players = 4,
        partnership = false,
        rulesSummary = "No trumps. Every heart is 1 point and the Queen of Spades is 13 — and you " +
            "want as few points as possible. The 2♣ leads, hearts can't be led until broken. " +
            "Take all 26 to 'shoot the moon' and dump 26 on everyone else. Lowest score wins.",
    ),
    BLUFF(
        displayName = "Bluff",
        tagline = "Lie about your cards · Call the cheats",
        players = 4,
        partnership = false,
        rulesSummary = "Players take turns claiming to place cards of the called rank face down. " +
            "Anyone can call 'Bluff!'. If the claim was a lie the liar takes the pile, otherwise the " +
            "challenger does. First to empty their hand wins.",
    ),
}
