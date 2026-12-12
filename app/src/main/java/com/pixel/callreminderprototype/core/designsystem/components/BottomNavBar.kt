package com.pixel.callreminderprototype.core.designsystem.components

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixel.callreminderprototype.core.designsystem.RemindoColors

enum class RemindoMainTab(val label: String) {
    REMINDO("ReminDO"),
    TODO("To-Do"),
    AUTOMATION("Automation"),
    SETTINGS("Settings")
}

@Composable
fun RemindoBottomNavBar(
    activeTab: RemindoMainTab,
    onSelectTab: (RemindoMainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .shadow(14.dp, RoundedCornerShape(999.dp))
                .clip(RoundedCornerShape(999.dp))
                .background(RemindoColors.EspressoDark)
                .border(1.5.dp, RemindoColors.EspressoBorder, RoundedCornerShape(999.dp))
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavPillItem(
                label = RemindoMainTab.REMINDO.label,
                icon = Icons.Rounded.NotificationsActive,
                selected = activeTab == RemindoMainTab.REMINDO,
                onClick = { onSelectTab(RemindoMainTab.REMINDO) },
                modifier = Modifier.weight(1f)
            )
            BottomNavPillItem(
                label = RemindoMainTab.TODO.label,
                icon = Icons.Rounded.CheckBox,
                selected = activeTab == RemindoMainTab.TODO,
                onClick = { onSelectTab(RemindoMainTab.TODO) },
                modifier = Modifier.weight(1f)
            )
            BottomNavPillItem(
                label = RemindoMainTab.AUTOMATION.label,
                icon = Icons.Rounded.AutoMode,
                selected = activeTab == RemindoMainTab.AUTOMATION,
                onClick = { onSelectTab(RemindoMainTab.AUTOMATION) },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        val settingsSelected = activeTab == RemindoMainTab.SETTINGS
        Box(
            modifier = Modifier
                .size(56.dp)
                .shadow(14.dp, CircleShape)
                .clip(CircleShape)
                .background(
                    if (settingsSelected) RemindoColors.ActiveNavTan else RemindoColors.EspressoDark
                )
                .border(
                    width = 1.5.dp,
                    color = if (settingsSelected) RemindoColors.EspressoBorder else RemindoColors.PaperTan.copy(alpha = 0.55f),
                    shape = CircleShape
                )
                .clickable { onSelectTab(RemindoMainTab.SETTINGS) },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Settings,
                contentDescription = "Settings",
                tint = if (settingsSelected) RemindoColors.EspressoText else RemindoColors.NavInactiveTan,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
private fun BottomNavPillItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = if (selected) RemindoColors.ActiveNavTan else Color.Transparent
    val contentColor = if (selected) RemindoColors.EspressoText else RemindoColors.NavInactiveTan

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = contentColor,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            color = contentColor,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1
        )
    }
}
