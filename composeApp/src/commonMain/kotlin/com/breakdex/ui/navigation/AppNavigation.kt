package com.breakdex.ui.navigation

import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.Navigator
import cafe.adriel.voyager.navigator.currentOrThrow
import cafe.adriel.voyager.navigator.tab.CurrentTab
import cafe.adriel.voyager.navigator.tab.LocalTabNavigator
import cafe.adriel.voyager.navigator.tab.Tab as VoyagerTab
import cafe.adriel.voyager.navigator.tab.TabNavigator as VoyagerTabNavigator
import cafe.adriel.voyager.navigator.tab.TabOptions
import cafe.adriel.voyager.transitions.SlideTransition
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import cafe.adriel.voyager.navigator.tab.CurrentTab
import cafe.adriel.voyager.navigator.tab.LocalTabNavigator
import cafe.adriel.voyager.navigator.tab.Tab
import cafe.adriel.voyager.navigator.tab.TabNavigator
import androidx.compose.material3.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.breakdex.design.BreakColors
import com.breakdex.ui.screen.home.HomeScreen
import com.breakdex.ui.screen.add.AddScreen
import com.breakdex.ui.screen.review.ReviewScreen
import com.breakdex.ui.screen.settings.SettingsScreen

sealed class BreakTab(
    val title: String,
    val icon: @Composable () -> Unit
) : VoyagerTab {
    override val options @Composable get() = remember { TabOptions(index = 0u, title = title) }

    data object Home : BreakTab("Arsenal", { Icon(Icons.Rounded.GridView, null) })
    data object Add : BreakTab("Add", { Icon(Icons.Rounded.Add, null) })
    data object Review : BreakTab("Drill", { Icon(Icons.Rounded.Loop, null) })
    data object Settings : BreakTab("Settings", { Icon(Icons.Rounded.Tune, null) })

    @Composable
    override fun Content() {
        val screen: Screen = when (this) {
            is Home -> HomeTabScreen
            is Add -> AddTabScreen
            is Review -> ReviewTabScreen
            is Settings -> SettingsTabScreen
            else -> HomeTabScreen
        }
        Navigator(screen) { navigator ->
            SlideTransition(navigator)
        }
    }
}

private object HomeTabScreen : Screen {
    @Composable
    override fun Content() { HomeScreen() }
}

private object AddTabScreen : Screen {
    @Composable
    override fun Content() { AddScreen() }
}

private object ReviewTabScreen : Screen {
    @Composable
    override fun Content() { ReviewScreen() }
}

private object SettingsTabScreen : Screen {
    @Composable
    override fun Content() { SettingsScreen() }
}

@Composable
fun AppNavigation() {
    VoyagerTabNavigator(BreakTab.Home) { tabNavigator ->
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    tonalElevation = 0.dp,
                    windowInsets = WindowInsets(0, 0, 0, 0)
                ) {
                    listOf(
                        BreakTab.Home, BreakTab.Add, BreakTab.Review, BreakTab.Settings
                    ).forEach { tab ->
                        NavigationBarItem(
                            selected = tabNavigator.current == tab,
                            onClick = { tabNavigator.current = tab },
                            icon = { tab.icon() },
                            label = {
                                Text(
                                    tab.title,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            alwaysShowLabel = false,
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = BreakColors.accent,
                                selectedTextColor = BreakColors.accent,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                indicatorColor = BreakColors.accent.copy(alpha = 0.10f)
                            )
                        )
                    }
                }
            }
        ) { padding ->
            Box(modifier = Modifier.padding(padding)) {
                CurrentTab()
            }
        }
    }
}
