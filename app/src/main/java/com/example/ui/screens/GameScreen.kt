package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.ArrowCanvas
import com.example.ui.components.GridToggleButton
import com.example.ui.components.HintButton
import com.example.ui.components.NoHeartsDialog
import com.example.ui.components.StatsRow
import com.example.ui.components.TopBar
import com.example.ui.theme.ArrowNavy
import com.example.ui.theme.ScreenBackground
import com.example.viewmodel.GameViewModel

@Composable
fun GameScreen(
    levelNumber: Int,
    viewModel: GameViewModel,
    onBackClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onLevelCompleted: (Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(levelNumber) {
        viewModel.loadLevel(levelNumber)
    }

    LaunchedEffect(state.isLevelWon) {
        if (state.isLevelWon) {
            onLevelCompleted(state.levelNumber, state.moveCount)
        }
    }

    LaunchedEffect(state.toastMessage) {
        state.toastMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.clearToastMessage()
        }
    }

    val headlineText = when {
        state.levelNumber <= 5 -> "Tap Away Arrows"
        state.hintsRemaining == 2 && state.levelNumber > 10 -> "Use Helpful Hints"
        state.levelNumber % 3 == 0 -> "Find the Free Path"
        else -> "Clear the Board"
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ScreenBackground)
            .testTag("game_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Section: Headline + TopBar + StatsRow
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Top headline (matching screenshots)
                Text(
                    text = headlineText,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    color = ArrowNavy,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )

                TopBar(
                    title = "Level ${state.levelNumber}",
                    onBackClick = onBackClick,
                    onSettingsClick = onSettingsClick
                )

                StatsRow(
                    moveCount = state.moveCount,
                    hearts = state.hearts,
                    difficultyLabel = state.params.label
                )
            }

            // Center Section: Puzzle Grid Board Card
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(elevation = 8.dp, shape = RoundedCornerShape(24.dp))
                ) {
                    ArrowCanvas(
                        rows = state.params.rows,
                        cols = state.params.cols,
                        arrows = state.activeArrows,
                        isDotGridVisible = state.isDotGridVisible,
                        hintedArrowId = state.hintedArrowId,
                        slidingArrowId = state.slidingArrowId,
                        slidingProgress = state.slidingProgress,
                        shakingArrowId = state.shakingArrowId,
                        latestTapRipple = state.latestTapRipple,
                        onArrowTapped = { arrow, pos ->
                            viewModel.onArrowTapped(arrow, pos)
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // Bottom Section: Hint & Grid Toggle Buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                HintButton(
                    hintsCount = state.hintsRemaining,
                    onClick = { viewModel.useHint() }
                )

                GridToggleButton(
                    isGridVisible = state.isDotGridVisible,
                    onClick = { viewModel.toggleDotGrid() }
                )
            }
        }

        // Overlay dialog when out of hearts
        if (state.showNoHeartsDialog) {
            NoHeartsDialog(
                secondsUntilRegen = state.secondsUntilRegen,
                isAdWatching = state.isAdWatching,
                onWatchAdClick = { viewModel.watchRewardedAdForHearts() },
                onDismiss = { viewModel.dismissNoHeartsDialog() }
            )
        }
    }
}
