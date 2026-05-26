package com.breakdex.ui.component

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import cafe.adriel.voyager.navigator.tab.CurrentTab
import cafe.adriel.voyager.navigator.tab.LocalTabNavigator
import cafe.adriel.voyager.navigator.tab.Tab
import cafe.adriel.voyager.navigator.tab.TabNavigator

data class BottomNavTab(
    val title: String,
    val icon: ImageVector,
    val tab: Tab
)

@Composable
fun BottomNavShell(
    tabs: List<BottomNavTab>,
    modifier: Modifier = Modifier
) {
    val navigator = LocalTabNavigator.current

    Scaffold(
        modifier = modifier,
        bottomBar = {
            NavigationBar {
                tabs.forEach { navTab ->
                    val isSelected = navigator.current == navTab.tab
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { navigator.current = navTab.tab },
                        icon = { Icon(navTab.icon, contentDescription = navTab.title) },
                        label = { Text(navTab.title) }
                    )
                }
            }
        }
        ) { paddingValues ->
            androidx.compose.foundation.layout.Box(modifier = Modifier.padding(paddingValues)) {
                CurrentTab()
            }
        }
}
