package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.theme.HeartInactive
import com.example.ui.theme.HeartRed

@Composable
fun HeartsDisplay(
    hearts: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.testTag("hearts_display"),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 1..3) {
            val isFilled = i <= hearts
            val scale by animateFloatAsState(
                targetValue = if (isFilled) 1.0f else 0.85f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                label = "heart_scale_$i"
            )
            val color by animateColorAsState(
                targetValue = if (isFilled) HeartRed else HeartInactive,
                label = "heart_color_$i"
            )

            Icon(
                imageVector = Icons.Default.Favorite,
                contentDescription = if (isFilled) "Active Heart" else "Lost Heart",
                tint = color,
                modifier = Modifier
                    .size(28.dp)
                    .scale(scale)
                    .testTag("heart_icon_$i")
            )
        }
    }
}
