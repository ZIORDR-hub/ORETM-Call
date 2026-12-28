package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.telecom.DialerPermissionsStatus
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.LocalOretmColors
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RubikFamily
import com.example.ui.theme.SuccessGreen

@Composable
fun PermissionsOnboardingDialog(
    status: DialerPermissionsStatus,
    strings: AppStrings,
    onRequestDefaultDialer: () -> Unit,
    onRequestPermissions: () -> Unit,
    onDismiss: () -> Unit
) {
    val extra = LocalOretmColors.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .border(1.dp, extra.glassBorder, RoundedCornerShape(30.dp)),
            shape = RoundedCornerShape(30.dp),
            color = extra.glassCard,
            tonalElevation = 10.dp
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                        .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PhoneAndroid,
                        contentDescription = null,
                        tint = extra.skyAccent,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    text = strings.permissionsTitle,
                    fontFamily = RubikFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = strings.permissionsSubtitle,
                    fontSize = 13.sp,
                    color = extra.subtleText
                )
                Spacer(Modifier.height(16.dp))

                // Button 1: Request ROLE_DIALER
                Button(
                    onClick = onRequestDefaultDialer,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (status.isDefaultDialer) SuccessGreen else MaterialTheme.colorScheme.primary,
                        contentColor = PureWhite
                    ),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("onboarding_default_dialer_btn")
                ) {
                    Icon(
                        imageVector = if (status.isDefaultDialer) Icons.Rounded.CheckCircle else Icons.Rounded.Shield,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (status.isDefaultDialer) strings.defaultDialerActive else strings.setDefaultDialerBtn,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }

                Spacer(Modifier.height(10.dp))

                // Button 2: Request Contacts / CallLog / CallPhone / Mic
                OutlinedButton(
                    onClick = onRequestPermissions,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("onboarding_permissions_btn")
                ) {
                    Icon(
                        imageVector = if (status.allCoreGranted) Icons.Rounded.CheckCircle else Icons.Rounded.Contacts,
                        contentDescription = null,
                        tint = if (status.allCoreGranted) SuccessGreen else extra.skyAccent,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (status.allCoreGranted) strings.permissionsGranted else strings.grantPermissionsBtn,
                        color = if (status.allCoreGranted) SuccessGreen else MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                }

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PermMiniChip("Contacts", status.readContacts, Modifier.weight(1f))
                    PermMiniChip("Logs", status.readCallLog, Modifier.weight(1f))
                    PermMiniChip("Call", status.callPhone, Modifier.weight(1f))
                    PermMiniChip("Mic", status.recordAudio, Modifier.weight(1f))
                }

                Spacer(Modifier.height(12.dp))
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("onboarding_continue_btn")
                ) {
                    Text(
                        text = strings.continueBtn,
                        color = extra.skyAccent,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun PermMiniChip(label: String, granted: Boolean, modifier: Modifier = Modifier) {
    val color = if (granted) SuccessGreen else Color(0xFF94A3B8)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.14f))
            .border(1.dp, color.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
            .padding(vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = color)
    }
}
