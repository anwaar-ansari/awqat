package com.adhkar.app.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.adhkar.app.AppContainer
import com.adhkar.app.ui.detail.EntryDetailScreen
import com.adhkar.app.ui.favourites.FavouritesScreen
import com.adhkar.app.ui.search.SearchScreen
import com.adhkar.app.ui.settings.SettingsScreen
import com.adhkar.app.ui.sources.SourcesScreen
import com.adhkar.app.ui.tasbih.TasbihScreen
import com.adhkar.app.ui.timeline.TimelineScreen

private data class TopRoute(val route: String, val label: String, val icon: ImageVector)

private val topRoutes = listOf(
    TopRoute("timeline", "Timeline", Icons.Filled.Home),
    TopRoute("search", "Search", Icons.Filled.Search),
    TopRoute("favourites", "Favourites", Icons.Filled.Favorite),
    TopRoute("settings", "Settings", Icons.Filled.Settings),
)

@Composable
fun AdhkarApp(container: AppContainer) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute == null || topRoutes.any { it.route == currentRoute }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    topRoutes.forEach { route ->
                        NavigationBarItem(
                            selected = currentRoute == route.route,
                            onClick = {
                                navController.navigate(route.route) {
                                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(route.icon, contentDescription = route.label) },
                            label = { Text(route.label) },
                        )
                    }
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = "timeline",
            modifier = Modifier.padding(padding),
        ) {
            composable("timeline") {
                TimelineScreen(
                    container = container,
                    onOpenSettings = { navController.navigate("settings") },
                    onOpenTasbih = { navController.navigate("tasbih") },
                )
            }
            composable("search") {
                SearchScreen(
                    container = container,
                    onOpenEntry = { entryId -> navController.navigate("entry/$entryId") },
                )
            }
            composable("favourites") {
                FavouritesScreen(
                    container = container,
                    onOpenEntry = { entryId -> navController.navigate("entry/$entryId") },
                )
            }
            composable("settings") {
                SettingsScreen(
                    container = container,
                    onOpenSources = { navController.navigate("sources") },
                )
            }
            composable("sources") {
                SourcesScreen(container = container, onBack = { navController.popBackStack() })
            }
            composable("tasbih") {
                TasbihScreen(onBack = { navController.popBackStack() })
            }
            composable(
                route = "entry/{entryId}",
                arguments = listOf(navArgument("entryId") { type = NavType.StringType }),
            ) { entry ->
                val entryId = entry.arguments?.getString("entryId").orEmpty()
                EntryDetailScreen(
                    container = container,
                    entryId = entryId,
                    onBack = { navController.popBackStack() },
                )
            }
        }
    }
}
