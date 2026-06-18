package com.btb.tash.ui

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.btb.tash.model.GameType
import com.btb.tash.ui.game.bluff.BluffScreen
import com.btb.tash.ui.game.callbreak.CallbreakScreen
import com.btb.tash.ui.game.hearts.HeartsScreen
import com.btb.tash.ui.game.spades.SpadesScreen
import com.btb.tash.ui.home.HomeScreen
import com.btb.tash.ui.setup.PlayerSetupScreen

object Routes {
    const val HOME = "home"
    const val SETUP = "setup"
    const val GAME = "game"
}

@Composable
fun TashApp() {
    val navController = rememberNavController()
    val appViewModel: AppViewModel = viewModel()

    NavHost(navController = navController, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            HomeScreen(
                onPlay = { game ->
                    appViewModel.chooseGame(game)
                    navController.navigate(Routes.SETUP)
                },
            )
        }
        composable(Routes.SETUP) {
            PlayerSetupScreen(
                game = appViewModel.selectedGame,
                onBack = { navController.popBackStack() },
                onStart = { names ->
                    appViewModel.startMatch(names)
                    navController.navigate(Routes.GAME)
                },
            )
        }
        composable(Routes.GAME) {
            val config = appViewModel.matchConfig
            val backToHome = {
                navController.popBackStack(Routes.HOME, inclusive = false)
            }
            if (config != null) {
                when (config.game) {
                    GameType.CALLBREAK -> CallbreakScreen(config, onExit = { backToHome() })
                    GameType.SPADES -> SpadesScreen(config, onExit = { backToHome() })
                    GameType.HEARTS -> HeartsScreen(config, onExit = { backToHome() })
                    GameType.BLUFF -> BluffScreen(config, onExit = { backToHome() })
                }
            }
        }
    }
}
