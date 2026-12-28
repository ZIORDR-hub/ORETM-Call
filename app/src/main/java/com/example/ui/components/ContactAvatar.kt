package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.SpamCategory
import com.example.ui.theme.AvatarGradients
import com.example.ui.theme.DangerRed
import com.example.ui.theme.RubikFamily
import com.example.ui.theme.WarningAmber

@Composable
fun ContactAvatar(
    name: String,
    colorIndex: Int,
    size: Dp = 48.dp,
    spamCategory: SpamCategory = SpamCategory.NONE,
    useStudioAvatar: Boolean = false,
    modifier: Modifier = Modifier
) {
    val safeIndex = (colorIndex.coerceAtLeast(0)) % AvatarGradients.size
    val (c1, c2) = AvatarGradients[safeIndex]

    if (useStudioAvatar && spamCategory == SpamCategory.NONE) {
        val previewPainter = if (LocalInspectionMode.current) {
            painterResource(R.drawable.img_avatar_studio_1798301131662)
        } else null
        Box(
            modifier = modifier
                .size(size)
                .clip(CircleShape)
                .border(1.5.dp, Color(0x6600D2B8), CircleShape)
        ) {
            AsyncImage(
                model = R.drawable.img_avatar_studio_1798301131662,
                contentDescription = name,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        return
    }

    val brush = when (spamCategory) {
        SpamCategory.SPAM, SpamCategory.HIDDEN -> Brush.linearGradient(listOf(DangerRed, Color(0xFF9F1239)))
        SpamCategory.BANK, SpamCategory.ADS -> Brush.linearGradient(listOf(WarningAmber, Color(0xFFB45309)))
        SpamCategory.NONE -> Brush.linearGradient(listOf(c1, c2))
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(brush)
            .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (spamCategory != SpamCategory.NONE) {
            Icon(
                imageVector = Icons.Rounded.Shield,
                contentDescription = name,
                tint = Color.White,
                modifier = Modifier.size(size * 0.48f)
            )
        } else {
            Text(
                text = getInitials(name),
                color = Color.White,
                fontFamily = RubikFamily,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.34f).sp
            )
        }
    }
}
