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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CallLogItem
import com.example.data.CallType
import com.example.data.RecentsFilter
import com.example.data.SpamCategory
import com.example.data.T9Matcher
import com.example.ui.components.CallLogItemCard
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.LocalOretmColors
import com.example.ui.theme.RubikFamily

@Composable
fun RecentsScreen(
    callLogs: List<CallLogItem>,
    filter: RecentsFilter,
    searchQuery: String,
    strings: AppStrings,
    onFilterChange: (RecentsFilter) -> Unit,
    onSearchChange: (String) -> Unit,
    onCallNative: (String, String) -> Unit,
    onCallDemo: (CallLogItem) -> Unit,
    onSms: (String) -> Unit,
    onBlock: (CallLogItem) -> Unit,
    onDelete: (Long) -> Unit,
    onClearAll: () -> Unit,
    onTestIncoming: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = LocalOretmColors.current
    val filtered = remember(callLogs, filter, searchQuery) {
        callLogs.filter { entry ->
            val matchesFilter = when (filter) {
                RecentsFilter.ALL -> true
                RecentsFilter.MISSED -> entry.callType == CallType.MISSED
                RecentsFilter.OUTGOING -> entry.callType == CallType.OUTGOING
                RecentsFilter.INCOMING -> entry.callType == CallType.INCOMING
                RecentsFilter.BLOCKED -> entry.callType == CallType.BLOCKED || entry.spamCategory != SpamCategory.NONE
            }
            matchesFilter && T9Matcher.matches(searchQuery, entry.name, entry.phone)
        }
    }

    val blockedCount = remember(callLogs) {
        callLogs.count { it.callType == CallType.BLOCKED || it.spamCategory == SpamCategory.SPAM }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Brand Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(R.drawable.ic_oretm_call_icon),
                        contentDescription = "ORETM Call",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(9.dp))
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "ORETM",
                        fontFamily = RubikFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = "Call",
                        fontFamily = RubikFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = "${strings.studioBrand} • ${strings.swipeHint}",
                    fontSize = 11.sp,
                    color = extra.subtleText
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                // 1-tap Demo Incoming test button right in header
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
                        .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                        .clickable { onTestIncoming() }
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                        .testTag("header_demo_incoming_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.PhoneInTalk,
                            contentDescription = strings.testIncomingBtn,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = strings.callDemo,
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                if (callLogs.isNotEmpty()) {
                    IconButton(onClick = onClearAll, modifier = Modifier.testTag("clear_logs_btn")) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteSweep,
                            contentDescription = strings.clearLogs,
                            tint = extra.subtleText
                        )
                    }
                }
            }
        }

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text(strings.searchPlaceholder, color = extra.subtleText, fontSize = 14.sp) },
            leadingIcon = {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            },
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
                .testTag("recents_search_input")
        )

        Spacer(Modifier.height(10.dp))

        // Filter Chips Row
        val filters = listOf(
            RecentsFilter.ALL to strings.filterAll,
            RecentsFilter.MISSED to strings.filterMissed,
            RecentsFilter.OUTGOING to strings.filterOutgoing,
            RecentsFilter.INCOMING to strings.filterIncoming,
            RecentsFilter.BLOCKED to strings.filterBlocked
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filters, key = { it.first.name }) { (itemFilter, label) ->
                val selected = filter == itemFilter
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            if (selected) MaterialTheme.colorScheme.primary else extra.glassCard
                        )
                        .border(
                            1.dp,
                            if (selected) MaterialTheme.colorScheme.primary else extra.glassBorder,
                            RoundedCornerShape(18.dp)
                        )
                        .clickable { onFilterChange(itemFilter) }
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .testTag("filter_${itemFilter.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        fontSize = 13.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // Anti-Spam compact status strip
        if (blockedCount > 0 && filter == RecentsFilter.ALL) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 2.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f), RoundedCornerShape(18.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "${strings.shieldTitle}: $blockedCount ${strings.blockedCountLabel.lowercase()}",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(Modifier.height(8.dp))
        }

        // List or Empty State
        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 120.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = strings.noCallsTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = strings.noCallsSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = extra.subtleText
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 124.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.id }) { item ->
                    CallLogItemCard(
                        item = item,
                        strings = strings,
                        onCallNative = { onCallNative(item.phone, item.name) },
                        onCallDemo = { onCallDemo(item) },
                        onSms = { onSms(item.phone) },
                        onBlock = { onBlock(item) },
                        onDelete = { onDelete(item.id) }
                    )
                }
            }
        }
    }
}
