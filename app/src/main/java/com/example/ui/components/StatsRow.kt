package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ChipBackground
import com.example.ui.theme.ChipText

@Composable
fun StatsRow(
    moveCount: Int,
    hearts: Int,
    difficultyLabel: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Move Count Badge (Left)
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(ChipBackground)
                .padding(horizontal = 14.dp, vertical = 8.dp)
                .testTag("move_count_badge"),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Moves",
                    tint = ChipText,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "$moveCount",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = ChipText
                )
            }
        }

        // 3 Hearts in Center
        HeartsDisplay(
            hearts = hearts
        )

        // Difficulty Badge (Right)
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(ChipBackground)
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .testTag("difficulty_badge"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = difficultyLabel,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = ChipText
            )
        }
    }
}
