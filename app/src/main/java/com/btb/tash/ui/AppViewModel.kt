package com.btb.tash.ui

import androidx.lifecycle.ViewModel
import com.btb.tash.model.GameType
import com.btb.tash.model.MatchConfig

/**
 * Activity-scoped holder for the match being set up, so the setup screen can
 * hand a [MatchConfig] to the game screens without serializing it through nav args.
 */
class AppViewModel : ViewModel() {
    var selectedGame: GameType = GameType.CALLBREAK
        private set

    var matchConfig: MatchConfig? = null
        private set

    fun chooseGame(game: GameType) {
        selectedGame = game
    }

    fun startMatch(names: List<String>) {
        matchConfig = MatchConfig(selectedGame, names)
    }
}
