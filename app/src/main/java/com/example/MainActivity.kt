package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.screens.GameScreen
import com.example.ui.screens.LevelCompleteScreen
import com.example.ui.screens.LevelSelectScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.ArrowEscapeTheme
import com.example.viewmodel.GameViewModel
import com.example.viewmodel.LevelSelectViewModel
import com.example.viewmodel.MainMenuViewModel

class MainActivity : ComponentActivity() {

    private val mainMenuViewModel: MainMenuViewModel by viewModels()
    private val levelSelectViewModel: LevelSelectViewModel by viewModels()
    private val gameViewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ArrowEscapeTheme {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .safeDrawingPadding()
                ) {
                    ArrowEscapeApp(
                        mainMenuViewModel = mainMenuViewModel,
                        levelSelectViewModel = levelSelectViewModel,
                        gameViewModel = gameViewModel
                    )
                }
            }
        }
    }
}

@Composable
fun ArrowEscapeApp(
    mainMenuViewModel: MainMenuViewModel,
    levelSelectViewModel: LevelSelectViewModel,
    gameViewModel: GameViewModel
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "main_menu"
    ) {
        composable("main_menu") {
            MainMenuScreen(
                viewModel = mainMenuViewModel,
                onPlayClick = { level ->
                    navController.navigate("game/$level")
                },
                onLevelSelectClick = {
                    navController.navigate("level_select")
                },
                onSettingsClick = {
                    navController.navigate("settings")
                }
            )
        }

        composable("level_select") {
            LevelSelectScreen(
                viewModel = levelSelectViewModel,
                onLevelSelected = { level ->
                    navController.navigate("game/$level")
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = "game/{levelNumber}",
            arguments = listOf(
                navArgument("levelNumber") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val levelNumber = backStackEntry.arguments?.getInt("levelNumber") ?: 1
            GameScreen(
                levelNumber = levelNumber,
                viewModel = gameViewModel,
                onBackClick = {
                    navController.popBackStack()
                },
                onSettingsClick = {
                    navController.navigate("settings")
                },
                onLevelCompleted = { lvl, moves ->
                    navController.navigate("level_complete/$lvl/$moves") {
                        popUpTo("game/$lvl") { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = "level_complete/{levelNumber}/{moves}",
            arguments = listOf(
                navArgument("levelNumber") { type = NavType.IntType },
                navArgument("moves") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val levelNumber = backStackEntry.arguments?.getInt("levelNumber") ?: 1
            val moves = backStackEntry.arguments?.getInt("moves") ?: 0

            LevelCompleteScreen(
                levelNumber = levelNumber,
                moves = moves,
                onNextLevelClick = {
                    navController.navigate("game/${levelNumber + 1}") {
                        popUpTo("level_complete/$levelNumber/$moves") { inclusive = true }
                    }
                },
                onMainClick = {
                    navController.navigate("main_menu") {
                        popUpTo("main_menu") { inclusive = true }
                    }
                }
            )
        }

        composable("settings") {
            SettingsScreen(
                viewModel = mainMenuViewModel,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}
