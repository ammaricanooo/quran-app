package com.ammaricano.quran.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ammaricano.quran.ui.theme.BgPrimary2

sealed class NavItem(val route: String, val title: String, val icon: ImageVector) {
    object Quran : NavItem("quran_home", "Home", Icons.Rounded.Home)
    object Jadwal : NavItem("jadwal", "Jadwal", Icons.Rounded.Schedule)
    object Lainnya : NavItem("lainnya_sheet", "Lainnya", Icons.Rounded.Menu)
    object Profil : NavItem("profil", "Profil", Icons.Rounded.Person)
}

@Composable
fun BottomNavBar(
    currentRoute: String,
    isLainnyaOpen: Boolean = false,
    onNavigate: (String) -> Unit,
    onOpenLainnyaSheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val items = listOf(
        NavItem.Quran,
        NavItem.Jadwal,
        NavItem.Lainnya,
        NavItem.Profil
    )

    val containerShape = RoundedCornerShape(28.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = 440.dp)
                .fillMaxWidth()
                .clip(containerShape)
                .background(BgPrimary2.copy(alpha = 0.94f))
                .border(1.dp, Color.White.copy(alpha = 0.15f), containerShape)
                .padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                val isSelected = if (item == NavItem.Lainnya) isLainnyaOpen else currentRoute == item.route
                val itemShape = RoundedCornerShape(20.dp)

                val bgColor by animateColorAsState(
                    targetValue = if (isSelected) Color.White.copy(alpha = 0.15f) else Color.Transparent,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "navItemBg"
                )
                val borderColor by animateColorAsState(
                    targetValue = if (isSelected) Color.White.copy(alpha = 0.20f) else Color.Transparent,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "navItemBorder"
                )
                val contentColor by animateColorAsState(
                    targetValue = if (isSelected) Color.White else Color.White.copy(alpha = 0.60f),
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "navItemContent"
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .weight(1f)
                        .clip(itemShape)
                        .background(bgColor)
                        .border(1.dp, borderColor, itemShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            if (item == NavItem.Lainnya) {
                                onOpenLainnyaSheet()
                            } else {
                                onNavigate(item.route)
                            }
                        }
                        .padding(vertical = 8.dp, horizontal = 4.dp)
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.title,
                        tint = contentColor,
                        modifier = Modifier.size(20.dp)
                    )

                    Spacer(modifier = Modifier.height(3.dp))

                    Text(
                        text = item.title,
                        fontSize = 10.sp,
                        lineHeight = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = contentColor
                    )
                }
            }
        }
    }
}
