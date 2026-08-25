package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBackIos
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.HeartsDisplay
import com.example.ui.theme.ArrowNavy
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.ChipBackground
import com.example.ui.theme.ScreenBackground
import com.example.viewmodel.LevelSelectViewModel

@Composable
fun LevelSelectScreen(
    viewModel: LevelSelectViewModel,
    onLevelSelected: (Int) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ScreenBackground)
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("level_select_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBackIos,
                    contentDescription = "Back",
                    tint = BrandBlue,
                    modifier = Modifier.size(24.dp)
                )
            }

            Text(
                text = "Select Level",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = ArrowNavy
            )

            HeartsDisplay(hearts = state.hearts)
        }

        // Infinite lazy grid (e.g. 500 levels loaded on scroll)
        val levelList = (1..500).toList()

        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .testTag("level_grid")
        ) {
            items(levelList, key = { it }) { levelNum ->
                val isUnlocked = levelNum <= state.highestLevelReached
                val isCurrent = levelNum == state.highestLevelReached
                val isCompleted = levelNum < state.highestLevelReached
                val bestMoves = state.bestMoves[levelNum]

                LevelItemCard(
                    levelNumber = levelNum,
                    isUnlocked = isUnlocked,
                    isCurrent = isCurrent,
                    isCompleted = isCompleted,
                    bestMoves = bestMoves,
                    onClick = {
                        if (isUnlocked) {
                            onLevelSelected(levelNum)
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun LevelItemCard(
    levelNumber: Int,
    isUnlocked: Boolean,
    isCurrent: Boolean,
    isCompleted: Boolean,
    bestMoves: Int?,
    onClick: () -> Unit
) {
    val bgColor = when {
        isCurrent -> BrandBlue
        isUnlocked -> Color.White
        else -> ChipBackground
    }

    val textColor = when {
        isCurrent -> Color.White
        isUnlocked -> ArrowNavy
        else -> Color(0xFF94A3B8)
    }

    val borderColor = when {
        isCurrent -> BrandBlue
        isUnlocked -> Color(0xFFE2E8F0)
        else -> Color.Transparent
    }

    Surface(
        modifier = Modifier
            .aspectRatio(1f)
            .shadow(
                elevation = if (isUnlocked) 4.dp else 0.dp,
                shape = RoundedCornerShape(16.dp)
            )
            .border(width = 1.5.dp, color = borderColor, shape = RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .clickable(enabled = isUnlocked, onClick = onClick)
            .testTag("level_item_$levelNumber"),
        color = bgColor,
        shape = RoundedCornerShape(16.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            if (!isUnlocked) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Locked",
                    tint = Color(0xFF94A3B8),
                    modifier = Modifier.size(24.dp)
                )
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "$levelNumber",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = textColor
                    )

                    if (isCompleted && bestMoves != null) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${bestMoves}m",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (isCurrent) Color.White.copy(alpha = 0.8f) else BrandBlue
                        )
                    } else if (isCurrent) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Play",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        }
    }
}
