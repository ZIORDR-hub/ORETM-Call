package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Message
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.PersonSearch
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ContactItem
import com.example.data.ContactSortOrder
import com.example.data.NameDisplayFormat
import com.example.data.T9Matcher
import com.example.ui.components.ContactAvatar
import com.example.ui.components.SpamBadge
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.LocalOretmColors
import com.example.ui.theme.RubikFamily
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber

@Composable
fun ContactsScreen(
    contacts: List<ContactItem>,
    searchQuery: String,
    strings: AppStrings,
    nameFormat: NameDisplayFormat = NameDisplayFormat.FIRST_LAST,
    sortOrder: ContactSortOrder = ContactSortOrder.BY_FIRST_NAME,
    showPhotos: Boolean = true,
    compactMode: Boolean = false,
    onSearchChange: (String) -> Unit,
    onAddContact: (String, String, String, Boolean) -> Unit,
    onToggleFavorite: (ContactItem) -> Unit,
    onCallNative: (ContactItem) -> Unit,
    onCallDemo: (ContactItem) -> Unit,
    onSms: (ContactItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = LocalOretmColors.current
    var showAddDialog by remember { mutableStateOf(false) }
    var showFavoritesOnly by remember { mutableStateOf(false) }

    val favoritesCount = remember(contacts) { contacts.count { it.isFavorite } }

    val filtered = remember(contacts, searchQuery, sortOrder, showFavoritesOnly) {
        contacts
            .filter { (!showFavoritesOnly || it.isFavorite) && T9Matcher.matches(searchQuery, it.name, it.phone) }
            .sortedBy { c ->
                if (sortOrder == ContactSortOrder.BY_LAST_NAME) {
                    val parts = c.name.trim().split(Regex("\\s+"))
                    (if (parts.size > 1) parts.last() else parts.firstOrNull().orEmpty()).lowercase()
                } else {
                    c.name.lowercase()
                }
            }
    }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = strings.tabContacts,
                    fontFamily = RubikFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "${contacts.size}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.primary)
                    .clickable { showAddDialog = true }
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .testTag("add_contact_button"),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = strings.addContact,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = strings.addContact,
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text(strings.searchPlaceholder, color = extra.subtleText, fontSize = 14.sp) },
            leadingIcon = { Icon(Icons.Rounded.Search, null, tint = MaterialTheme.colorScheme.primary) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchChange("") }) {
                        Icon(Icons.Rounded.Clear, contentDescription = strings.cancel, tint = extra.subtleText)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(22.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = extra.glassCard,
                unfocusedContainerColor = extra.glassCard,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = extra.glassBorder
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .testTag("contacts_search_input")
        )

        Spacer(Modifier.height(10.dp))

        // Quick filter chips: All / Favorites
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .height(40.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (!showFavoritesOnly) MaterialTheme.colorScheme.primary else extra.glassCard)
                    .border(
                        1.dp,
                        if (!showFavoritesOnly) extra.skyAccent.copy(alpha = 0.6f) else extra.glassBorder,
                        RoundedCornerShape(16.dp)
                    )
                    .clickable { showFavoritesOnly = false }
                    .padding(horizontal = 14.dp)
                    .testTag("contacts_filter_all"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${strings.filterAll} (${contacts.size})",
                    fontSize = 12.sp,
                    fontWeight = if (!showFavoritesOnly) FontWeight.Bold else FontWeight.Medium,
                    color = if (!showFavoritesOnly) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                )
            }

            Row(
                modifier = Modifier
                    .height(40.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (showFavoritesOnly) MaterialTheme.colorScheme.primary else extra.glassCard)
                    .border(
                        1.dp,
                        if (showFavoritesOnly) extra.skyAccent.copy(alpha = 0.6f) else extra.glassBorder,
                        RoundedCornerShape(16.dp)
                    )
                    .clickable { showFavoritesOnly = true }
                    .padding(horizontal = 14.dp)
                    .testTag("contacts_filter_favorites"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = if (showFavoritesOnly) MaterialTheme.colorScheme.onPrimary else WarningAmber,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = "${strings.tabFavorites} ($favoritesCount)",
                    fontSize = 12.sp,
                    fontWeight = if (showFavoritesOnly) FontWeight.Bold else FontWeight.Medium,
                    color = if (showFavoritesOnly) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(bottom = 120.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.PersonSearch,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(strings.noContactsTitle, style = MaterialTheme.typography.titleMedium)
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 124.dp),
                verticalArrangement = Arrangement.spacedBy(if (compactMode) 6.dp else 10.dp)
            ) {
                items(filtered, key = { it.id }) { contact ->
                    val displayName = remember(contact.name, nameFormat) {
                        if (nameFormat == NameDisplayFormat.LAST_FIRST) {
                            val parts = contact.name.trim().split(Regex("\\s+"))
                            if (parts.size >= 2) "${parts.last()} ${parts.dropLast(1).joinToString(" ")}"
                            else contact.name
                        } else contact.name
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(if (compactMode) 16.dp else 22.dp))
                            .background(extra.glassCard)
                            .border(1.dp, extra.glassBorder.copy(alpha = 0.55f), RoundedCornerShape(if (compactMode) 16.dp else 22.dp))
                            .clickable { onCallDemo(contact) }
                            .padding(horizontal = 14.dp, vertical = if (compactMode) 7.dp else 12.dp)
                            .testTag("contact_card_${contact.id}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (showPhotos) {
                            ContactAvatar(
                                name = contact.name,
                                colorIndex = contact.avatarColorIndex,
                                size = if (compactMode) 38.dp else 48.dp,
                                spamCategory = contact.spamCategory,
                                useStudioAvatar = contact.useStudioAvatar
                            )
                            Spacer(Modifier.width(12.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = displayName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (contact.spamCategory != com.example.data.SpamCategory.NONE) {
                                    Spacer(Modifier.width(6.dp))
                                    SpamBadge(category = contact.spamCategory, strings = strings)
                                }
                            }
                            Text(
                                text = contact.phone,
                                style = MaterialTheme.typography.labelSmall,
                                color = extra.subtleText
                            )
                            if (contact.subtitle.isNotBlank()) {
                                Text(
                                    text = contact.subtitle,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        IconButton(onClick = { onToggleFavorite(contact) }) {
                            Icon(
                                imageVector = if (contact.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                contentDescription = strings.tabFavorites,
                                tint = if (contact.isFavorite) WarningAmber else extra.subtleText
                            )
                        }
                        IconButton(onClick = { onSms(contact) }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Message,
                                contentDescription = strings.smsAction,
                                tint = InfoBlue,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable { onCallNative(contact) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Call,
                                contentDescription = strings.callNative,
                                tint = SuccessGreen,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var name by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        var label by remember { mutableStateOf("") }
        var fav by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text(strings.addContact, fontFamily = RubikFamily) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(strings.contactName) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("input_contact_name")
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text(strings.phoneNumber) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("input_contact_phone")
                    )
                    OutlinedTextField(
                        value = label,
                        onValueChange = { label = it },
                        label = { Text(strings.labelSubtitle) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = fav, onCheckedChange = { fav = it })
                        Text(strings.tabFavorites)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank() && phone.isNotBlank()) {
                            onAddContact(name, phone, label, fav)
                            showAddDialog = false
                        }
                    },
                    modifier = Modifier.testTag("save_contact_button")
                ) {
                    Text(strings.save)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}
