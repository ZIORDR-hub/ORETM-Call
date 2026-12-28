package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.telecom.DialerPermissionsStatus
import com.example.ui.theme.DangerRed
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalOretmColors
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RubikFamily
import com.example.ui.theme.SuccessGreen

@Composable
fun DeveloperMenuDialog(
    permissions: DialerPermissionsStatus,
    isServiceBound: Boolean,
    showFpsCounter: Boolean,
    events: List<String>,
    onToggleFps: (Boolean) -> Unit,
    onTestSpamCall: () -> Unit,
    onTestVideoCallerId: () -> Unit,
    onTestHdCall: () -> Unit,
    onResetSettings: () -> Unit,
    onClearLogs: () -> Unit,
    onDismiss: () -> Unit
) {
    val extra = LocalOretmColors.current
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f), RoundedCornerShape(26.dp))
                .testTag("developer_menu_dialog"),
            shape = RoundedCornerShape(26.dp),
            color = extra.glassCard
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text("⚙️ Для разработчиков", fontFamily = RubikFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = extra.skyAccent)
                Text("ZIORDR Studio • TelecomManager Diagnostics", fontSize = 11.sp, color = extra.subtleText)
                Spacer(Modifier.height(10.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(extra.glassCardElevated)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    DevRow("ROLE_DIALER", if (permissions.isDefaultDialer) "ACTIVE" else "NOT SET", permissions.isDefaultDialer)
                    DevRow("InCallService", if (isServiceBound) "BOUND" else "IDLE", isServiceBound)
                    DevRow("READ_CONTACTS", if (permissions.readContacts) "GRANTED" else "DENIED", permissions.readContacts)
                    DevRow("READ_CALL_LOG", if (permissions.readCallLog) "GRANTED" else "DENIED", permissions.readCallLog)
                    DevRow("CALL_PHONE", if (permissions.callPhone) "GRANTED" else "DENIED", permissions.callPhone)
                }

                Spacer(Modifier.height(8.dp))
                SettingsToggleItem("Счётчик FPS на экране", checked = showFpsCounter, onCheckedChange = onToggleFps)

                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(
                        onClick = { onDismiss(); onTestSpamCall() },
                        colors = ButtonDefaults.buttonColors(containerColor = DangerRed, contentColor = PureWhite),
                        modifier = Modifier.weight(1f)
                    ) { Text("Спам", fontSize = 11.sp) }
                    Button(
                        onClick = { onDismiss(); onTestVideoCallerId() },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = PureWhite),
                        modifier = Modifier.weight(1f)
                    ) { Text("Video ID", fontSize = 11.sp) }
                    Button(
                        onClick = { onDismiss(); onTestHdCall() },
                        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen, contentColor = PureWhite),
                        modifier = Modifier.weight(1f)
                    ) { Text("HD", fontSize = 11.sp) }
                }

                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Логи Telecom / InCall", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    TextButton(onClick = onClearLogs) { Text("Очистить", fontSize = 11.sp) }
                }
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 100.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(extra.glassCardElevated)
                        .padding(8.dp)
                ) {
                    if (events.isEmpty()) {
                        item { Text("Нет событий", fontFamily = JetBrainsMonoFamily, fontSize = 10.sp, color = extra.subtleText) }
                    } else {
                        items(events) { ev ->
                            Text(ev, fontFamily = JetBrainsMonoFamily, fontSize = 10.sp, color = extra.subtleText)
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { onResetSettings(); onDismiss() }, modifier = Modifier.weight(1f)) {
                        Text("Сброс", color = DangerRed, fontWeight = FontWeight.Bold)
                    }
                    Button(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text("Закрыть", color = PureWhite)
                    }
                }
            }
        }
    }
}

@Composable
private fun DevRow(label: String, value: String, ok: Boolean) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontFamily = JetBrainsMonoFamily, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontFamily = JetBrainsMonoFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (ok) SuccessGreen else DangerRed)
    }
}
