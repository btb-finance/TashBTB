package com.btb.tash.model

/** Player setup shared across games: who is playing in this pass-and-play match. */
data class MatchConfig(
    val game: GameType,
    val playerNames: List<String>,
) {
    val playerCount: Int get() = playerNames.size
}
