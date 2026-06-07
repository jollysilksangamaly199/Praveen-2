package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 16.dp,
    borderWidth: Dp = 1.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val isLight = MaterialTheme.colorScheme.background.red > 0.5f
    
    // True glassmorphic shades matching "Sleek Theme"
    val glassBg = if (isLight) {
        Color(0xAEFFFFFF) // Clean frosted white
    } else {
        Color(0x0DFFFFFF) // White/5% for true dark mode frosted transparency
    }
    
    val glassBorder = if (isLight) {
        Color(0x1B000000) // Soft dark-tinted glass frame
    } else {
        Color(0x1AFFFFFF) // White/10% high-contrast glass boundary
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        glassBg,
                        glassBg.copy(alpha = if (isLight) 0.55f else 0.12f)
                    )
                )
            )
            .border(
                width = borderWidth,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        glassBorder,
                        glassBorder.copy(alpha = 0.05f)
                    )
                ),
                shape = RoundedCornerShape(cornerRadius)
            )
            .padding(16.dp)
    ) {
        Column {
            content()
        }
    }
}

@Composable
fun GlowStatusPill(
    label: String,
    isActive: Boolean,
    activeColor: Color = Color(0xFF39FF14),
    inactiveColor: Color = Color(0xFFFF4D4D)
) {
    val color = if (isActive) activeColor else inactiveColor
    val text = if (isActive) "ACTIVE" else "STOPPED"
    
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.15f))
            .border(1.dp, color.copy(alpha = 0.40f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(RoundedCornerShape(50))
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        androidx.compose.material3.Text(
            text = "$label: $text",
            style = MaterialTheme.typography.labelMedium.copy(
                color = color,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
            )
        )
    }
}
