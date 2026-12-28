package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Message
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.AfterCallSummary
import com.example.data.SpamCategory
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.DangerRed
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalOretmColors
import com.example.ui.theme.RubikFamily

@Composable
fun AfterCallDialog(
    summary: AfterCallSummary,
    strings: AppStrings,
    onSaveContact: () -> Unit,
    onBlock: () -> Unit,
    onSendSms: () -> Unit,
    onScheduleReminder: (Int) -> Unit = {},
    onDismiss: () -> Unit
) {
    val extra = LocalOretmColors.current
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f), RoundedCornerShape(28.dp)),
            shape = RoundedCornerShape(28.dp),
            color = extra.glassCard
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Информация после звонка",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = extra.skyAccent
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = strings.cancel, tint = extra.subtleText)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ContactAvatar(
                        name = summary.name,
                        colorIndex = summary.avatarColorIndex,
                        size = 54.dp,
                        spamCategory = summary.spamCategory
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = summary.name,
                            fontFamily = RubikFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${summary.phone} • ${formatDuration(summary.durationSec)}",
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 12.sp,
                            color = extra.subtleText
                        )
                        if (summary.spamCategory != SpamCategory.NONE) {
                            Spacer(Modifier.height(4.dp))
                            SpamBadge(category = summary.spamCategory, strings = strings)
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuickPostCallAction(
                        icon = Icons.Rounded.PersonAdd,
                        label = "Сохранить",
                        tint = extra.skyAccent,
                        onClick = { onSaveContact(); onDismiss() },
                        modifier = Modifier.weight(1f)
                    )
                    QuickPostCallAction(
                        icon = Icons.AutoMirrored.Rounded.Message,
                        label = "SMS",
                        tint = MaterialTheme.colorScheme.primary,
                        onClick = { onSendSms(); onDismiss() },
                        modifier = Modifier.weight(1f)
                    )
                    QuickPostCallAction(
                        icon = Icons.Rounded.Block,
                        label = "Блок",
                        tint = DangerRed,
                        onClick = { onBlock(); onDismiss() },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(14.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.Schedule, contentDescription = null, tint = extra.skyAccent, modifier = Modifier.size(16.dp))
                    Text(
                        text = "Напомнить перезвонить:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = extra.subtleText
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(15, 30, 60).forEach { min ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(extra.glassCardElevated)
                                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                                .clickable { onScheduleReminder(min); onDismiss() },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$min мин",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickPostCallAction(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(tint.copy(alpha = 0.14f))
            .border(1.dp, tint.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(4.dp))
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
    }
}
