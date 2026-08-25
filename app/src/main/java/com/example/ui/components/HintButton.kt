package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueLight

@Composable
fun HintButton(
    hintsCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(72.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .size(62.dp)
                .shadow(elevation = 6.dp, shape = CircleShape)
                .border(width = 2.5.dp, color = BrandBlue, shape = CircleShape)
                .clip(CircleShape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(bounded = true, color = BrandBlue),
                    onClick = onClick
                )
                .testTag("hint_button"),
            color = Color.White,
            shape = CircleShape
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Outlined.Lightbulb,
                    contentDescription = "Hint",
                    tint = BrandBlue,
                    modifier = Modifier.size(30.dp)
                )
            }
        }

        // Badge at top right
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-2).dp, y = 2.dp)
                .size(24.dp)
                .shadow(3.dp, CircleShape)
                .background(BrandBlue, CircleShape)
                .testTag("hint_badge"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "$hintsCount",
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun GridToggleButton(
    isGridVisible: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .size(62.dp)
            .shadow(elevation = 6.dp, shape = CircleShape)
            .border(
                width = if (isGridVisible) 1.5.dp else 1.dp,
                color = if (isGridVisible) BrandBlueLight.copy(alpha = 0.5f) else Color(0xFFE2E8F0),
                shape = CircleShape
            )
            .clip(CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true, color = BrandBlue),
                onClick = onClick
            )
            .testTag("grid_toggle_button"),
        color = Color.White,
        shape = CircleShape
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = "#",
                color = if (isGridVisible) BrandBlue else Color(0xFF94A3B8),
                fontSize = 32.sp,
                fontWeight = FontWeight.Black
            )
        }
    }
}

