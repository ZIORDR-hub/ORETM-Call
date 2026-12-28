package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.SuccessGreen

@Composable
fun FpsOverlayBadge(modifier: Modifier = Modifier) {
    var fps by remember { mutableIntStateOf(60) }

    LaunchedEffect(Unit) {
        var frames = 0
        var lastTime = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            frames++
            val elapsed = now - lastTime
            if (elapsed >= 1_000_000_000L) {
                fps = ((frames * 1_000_000_000L) / elapsed).toInt().coerceIn(1, 144)
                frames = 0
                lastTime = now
            }
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xCC111318))
            .border(1.dp, SuccessGreen.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = "$fps FPS",
            fontFamily = JetBrainsMonoFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = SuccessGreen
        )
    }
}
