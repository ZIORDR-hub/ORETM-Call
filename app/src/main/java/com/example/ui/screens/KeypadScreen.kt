package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.Message
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ContactItem
import com.example.data.KeypadStyle
import com.example.data.T9Matcher
import com.example.ui.components.ContactAvatar
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalOretmColors
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RubikFamily
import com.example.ui.theme.SuccessGreen

private data class KeypadButtonData(
    val digit: String,
    val ru: String,
    val en: String
)

private val keypadRows = listOf(
    listOf(
        KeypadButtonData("1", "", "∞"),
        KeypadButtonData("2", "АБВГ", "ABC"),
        KeypadButtonData("3", "ДЕЖЗ", "DEF")
    ),
    listOf(
        KeypadButtonData("4", "ИЙКЛ", "GHI"),
        KeypadButtonData("5", "МНОП", "JKL"),
        KeypadButtonData("6", "РСТУ", "MNO")
    ),
    listOf(
        KeypadButtonData("7", "ФХЦЧ", "PQRS"),
        KeypadButtonData("8", "ШЩЪЫ", "TUV"),
        KeypadButtonData("9", "ЬЭЮЯ", "WXYZ")
    ),
    listOf(
        KeypadButtonData("*", "", ""),
        KeypadButtonData("0", "+", "+"),
        KeypadButtonData("#", "", "")
    )
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun KeypadScreen(
    digits: String,
    contacts: List<ContactItem>,
    keypadStyle: KeypadStyle,
    speedDial: Map<String, String>,
    isDefaultDialer: Boolean,
    strings: AppStrings,
    onLogoTap: () -> Unit,
    onDigit: (String) -> Unit,
    onLongPressDigit: (String) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onCall: (String, String?) -> Unit,
    onDemoCall: (String, String, Int, Boolean) -> Unit,
    onSms: (String) -> Unit,
    onCreateContact: (String, String) -> Unit,
    onRequestDefault: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = LocalOretmColors.current
    val matches = remember(digits, contacts) {
        if (digits.isBlank()) emptyList()
        else contacts.filter { T9Matcher.matches(digits, it.name, it.phone) }.take(6)
    }
    var showCreateContact by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .padding(top = 10.dp, bottom = 96.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Brand Header (3 taps on logo opens Secret Developer Menu!)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onLogoTap() }
                    .padding(horizontal = 4.dp, vertical = 4.dp)
                    .testTag("oretm_logo_header")
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_oretm_call_icon),
                    contentDescription = "ORETM Call Logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "ORETM",
                    fontFamily = RubikFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 23.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Call",
                    fontFamily = RubikFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 23.sp,
                    color = extra.skyAccent
                )
            }

            // Default Dialer status chip
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        if (isDefaultDialer) SuccessGreen.copy(alpha = 0.16f)
                        else MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                    )
                    .border(
                        1.dp,
                        if (isDefaultDialer) SuccessGreen.copy(alpha = 0.45f)
                        else MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                        RoundedCornerShape(16.dp)
                    )
                    .clickable { onRequestDefault() }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = null,
                    tint = if (isDefaultDialer) SuccessGreen else extra.skyAccent,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = if (isDefaultDialer) "TELECOM" else "DEFAULT",
                    color = if (isDefaultDialer) SuccessGreen else PureWhite,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(Modifier.weight(1f))

        // Instant T9 search matches
        AnimatedVisibility(visible = matches.isNotEmpty()) {
            LazyRow(
                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 2.dp)
            ) {
                items(matches, key = { it.id }) { contact ->
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(extra.glassCardElevated)
                            .border(1.dp, extra.glassBorder, RoundedCornerShape(18.dp))
                            .clickable { onCall(contact.phone, contact.name) }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ContactAvatar(
                            name = contact.name,
                            colorIndex = contact.avatarColorIndex,
                            size = 32.dp,
                            useStudioAvatar = contact.useStudioAvatar
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = contact.name,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = contact.phone,
                                style = MaterialTheme.typography.labelSmall,
                                color = extra.subtleText
                            )
                        }
                    }
                }
            }
        }

        // Quick action chips when digits are entered (Create Contact & Send SMS)
        AnimatedVisibility(visible = digits.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(extra.glassCard)
                        .border(1.dp, extra.glassBorder, RoundedCornerShape(16.dp))
                        .clickable { showCreateContact = true }
                        .padding(horizontal = 12.dp)
                        .testTag("keypad_create_contact"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PersonAdd,
                        contentDescription = strings.addContact,
                        tint = extra.skyAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = strings.addContact,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(extra.glassCard)
                        .border(1.dp, extra.glassBorder, RoundedCornerShape(16.dp))
                        .clickable { onSms(digits) }
                        .padding(horizontal = 12.dp)
                        .testTag("keypad_send_sms"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Message,
                        contentDescription = strings.smsAction,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = strings.smsAction,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Dialed Number Display
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(extra.glassCard)
                .border(1.dp, extra.glassBorder, RoundedCornerShape(22.dp))
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = digits.ifEmpty { strings.enterNumber },
                fontFamily = if (digits.isEmpty()) RubikFamily else JetBrainsMonoFamily,
                fontSize = when {
                    digits.isEmpty() -> 18.sp
                    digits.length > 14 -> 20.sp
                    digits.length > 10 -> 24.sp
                    else -> 30.sp
                },
                fontWeight = FontWeight.Bold,
                color = if (digits.isEmpty()) extra.subtleText else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (digits.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .combinedClickable(onClick = onBackspace, onLongClick = onClear)
                        .testTag("keypad_backspace"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Backspace,
                        contentDescription = strings.delete,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Large Ergonomic Keypad Grid
        keypadRows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                row.forEach { key ->
                    val shape = when (keypadStyle) {
                        KeypadStyle.HYPEROS_GLASS -> RoundedCornerShape(24.dp)
                        KeypadStyle.IOS_CIRCLE -> CircleShape
                        KeypadStyle.PIXEL_OVAL -> RoundedCornerShape(40.dp)
                    }
                    val bg = when (keypadStyle) {
                        KeypadStyle.HYPEROS_GLASS -> extra.glassCardElevated
                        KeypadStyle.IOS_CIRCLE -> extra.glassCard
                        KeypadStyle.PIXEL_OVAL -> MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                    }
                    val borderColor = when (keypadStyle) {
                        KeypadStyle.PIXEL_OVAL -> MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                        else -> extra.glassBorder
                    }
                    val hasSpeedDial = speedDial.containsKey(key.digit)

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(68.dp)
                            .clip(shape)
                            .background(bg)
                            .border(1.dp, borderColor, shape)
                            .combinedClickable(
                                onClick = { onDigit(key.digit) },
                                onLongClick = { onLongPressDigit(key.digit) }
                            )
                            .testTag("main_key_${key.digit}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = key.digit,
                                    fontFamily = RubikFamily,
                                    fontSize = 27.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (hasSpeedDial) {
                                    Spacer(Modifier.width(4.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(extra.skyAccent)
                                    )
                                }
                            }
                            if (key.ru.isNotEmpty() || key.en.isNotEmpty()) {
                                Text(
                                    text = listOf(key.ru, key.en).filter { it.isNotEmpty() }.joinToString(" • "),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = extra.subtleText,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }

        Spacer(Modifier.height(10.dp))

        // Bottom Call Action Row: Demo UI, Big Call Button (TelecomManager), SMS
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(extra.glassCardElevated)
                    .border(1.dp, extra.glassBorder, CircleShape)
                    .clickable {
                        val first = matches.firstOrNull()
                        val phone = digits.ifEmpty { first?.phone ?: "+49 151 0000 0000" }
                        val name = first?.name ?: if (digits.isEmpty()) "ZIORDR Test Line" else digits
                        onDemoCall(name, phone, first?.avatarColorIndex ?: 0, first?.useStudioAvatar ?: digits.isEmpty())
                    }
                    .testTag("keypad_demo_call"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = strings.callDemo,
                    tint = extra.skyAccent,
                    modifier = Modifier.size(24.dp)
                )
            }

            // Flagship Call button -> triggers real TelecomManager.placeCall(...)
            Box(
                modifier = Modifier
                    .width(116.dp)
                    .height(66.dp)
                    .shadow(16.dp, RoundedCornerShape(33.dp), ambientColor = SuccessGreen, spotColor = SuccessGreen)
                    .clip(RoundedCornerShape(33.dp))
                    .background(SuccessGreen)
                    .clickable {
                        val target = digits.ifEmpty { matches.firstOrNull()?.phone ?: "+49 151 0000 0000" }
                        val resolvedName = matches.firstOrNull()?.name ?: if (digits.isEmpty()) "ZIORDR Test Line" else null
                        onCall(target, resolvedName)
                    }
                    .testTag("keypad_call_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Call,
                    contentDescription = strings.callNative,
                    tint = PureWhite,
                    modifier = Modifier.size(30.dp)
                )
            }

            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(extra.glassCardElevated)
                    .border(1.dp, extra.glassBorder, CircleShape)
                    .clickable { onSms(digits.ifEmpty { matches.firstOrNull()?.phone ?: "+49 151 0000 0000" }) }
                    .testTag("keypad_sms_fab"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Message,
                    contentDescription = strings.smsAction,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }

    if (showCreateContact) {
        var name by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf(digits) }
        AlertDialog(
            onDismissRequest = { showCreateContact = false },
            title = { Text(strings.addContact, fontFamily = RubikFamily) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(strings.contactName) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text(strings.phoneNumber) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank() && phone.isNotBlank()) {
                            onCreateContact(name, phone)
                            showCreateContact = false
                        }
                    }
                ) { Text(strings.save) }
            },
            dismissButton = {
                TextButton(onClick = { showCreateContact = false }) { Text(strings.cancel) }
            }
        )
    }
}
