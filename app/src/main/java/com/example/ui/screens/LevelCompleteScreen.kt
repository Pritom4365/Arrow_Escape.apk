package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.generator.LevelGenerator
import com.example.ui.components.ArrowCanvas
import com.example.ui.components.ConfettiOverlay
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.WinSkyBottom
import com.example.ui.theme.WinSkyTop

@Composable
fun LevelCompleteScreen(
    levelNumber: Int,
    moves: Int,
    onNextLevelClick: () -> Unit,
    onMainClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Generate initial arrows layout for the completed preview thumbnail
    val completedLevel = remember(levelNumber) {
        LevelGenerator.generateLevel(levelNumber)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(WinSkyTop, WinSkyBottom)
                )
            )
            .testTag("level_complete_screen")
    ) {
        // Confetti Particle Canvas
        ConfettiOverlay()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Train",
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Your Brain",
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Level Completed!",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
            }

            // Completed Maze Thumbnail Snapshot Card
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
                modifier = Modifier
                    .fillMaxWidth(0.82f)
                    .aspectRatio(1f)
                    .shadow(12.dp, RoundedCornerShape(24.dp))
                    .testTag("completed_snapshot_card")
            ) {
                ArrowCanvas(
                    rows = completedLevel.params.rows,
                    cols = completedLevel.params.cols,
                    arrows = completedLevel.arrows,
                    isDotGridVisible = false,
                    hintedArrowId = null,
                    slidingArrowId = null,
                    slidingProgress = 0f,
                    shakingArrowId = null,
                    latestTapRipple = null,
                    onArrowTapped = { _, _ -> },
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Buttons
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = onNextLevelClick,
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = BrandBlue
                    ),
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .height(56.dp)
                        .shadow(elevation = 6.dp, shape = RoundedCornerShape(28.dp))
                        .testTag("new_game_button")
                ) {
                    Text(
                        text = "New Game",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandBlue
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                TextButton(
                    onClick = onMainClick,
                    modifier = Modifier.testTag("main_menu_button")
                ) {
                    Text(
                        text = "Main",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}
