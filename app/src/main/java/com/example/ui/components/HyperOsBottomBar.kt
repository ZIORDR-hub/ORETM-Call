package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material.icons.outlined.Dialpad
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MainTab
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.LocalOretmColors

private data class NavEntry(
    val tab: MainTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

@Composable
fun HyperOsBottomBar(
    activeTab: MainTab,
    strings: AppStrings,
    onSelectTab: (MainTab) -> Unit,
    unreadMessagesCount: Int = 0,
    modifier: Modifier = Modifier
) {
    val extra = LocalOretmColors.current
    val items = listOf(
        NavEntry(MainTab.KEYPAD, strings.tabKeypad, Icons.Rounded.Dialpad, Icons.Outlined.Dialpad, "tab_keypad"),
        NavEntry(MainTab.RECENTS, strings.tabRecents, Icons.Rounded.History, Icons.Outlined.History, "tab_recents"),
        NavEntry(MainTab.MESSAGES, strings.tabMessages, Icons.Rounded.ChatBubble, Icons.Outlined.ChatBubbleOutline, "tab_messages"),
        NavEntry(MainTab.CONTACTS, strings.tabContacts, Icons.Rounded.Contacts, Icons.Outlined.Contacts, "tab_contacts"),
        NavEntry(MainTab.SHIELD, strings.tabShield, Icons.Rounded.Settings, Icons.Outlined.Settings, "tab_shield")
    )
    val selectedIndex = items.indexOfFirst { it.tab == activeTab }.coerceAtLeast(0)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .shadow(
                    elevation = if (extra.isDark) 20.dp else 10.dp,
                    shape = RoundedCornerShape(34.dp),
                    ambientColor = Color(0xFF141821).copy(alpha = 0.45f),
                    spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                )
                .clip(RoundedCornerShape(34.dp))
                .background(extra.glassCard.copy(alpha = 0.96f))
                .border(1.dp, extra.glassBorder, RoundedCornerShape(34.dp))
                .padding(5.dp)
        ) {
            val slotWidth = maxWidth / items.size
            val indicatorOffset by animateDpAsState(
                targetValue = slotWidth * selectedIndex,
                animationSpec = spring(
                    dampingRatio = 0.74f,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "hyperos_indicator"
            )

            // Cornflower Blue floating sliding capsule indicator
            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(slotWidth)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(29.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.48f),
                        RoundedCornerShape(29.dp)
                    )
            )

            Row(
                modifier = Modifier.fillMaxWidth().fillMaxHeight(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { entry ->
                    val isSelected = entry.tab == activeTab
                    val tint by animateColorAsState(
                        targetValue = if (isSelected) extra.skyAccent else extra.subtleText,
                        label = "nav_tint"
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(29.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onSelectTab(entry.tab) }
                            .testTag(entry.tag),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(contentAlignment = Alignment.TopEnd) {
                            Icon(
                                imageVector = if (isSelected) entry.selectedIcon else entry.unselectedIcon,
                                contentDescription = entry.label,
                                tint = tint,
                                modifier = Modifier.size(21.dp)
                            )
                            if (entry.tab == MainTab.MESSAGES && unreadMessagesCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .offset(x = 5.dp, y = (-3).dp)
                                        .size(8.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color(0xFF38BDF8))
                                )
                            }
                        }
                        Text(
                            text = entry.label,
                            color = if (isSelected) MaterialTheme.colorScheme.onSurface else extra.subtleText,
                            fontSize = 10.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
