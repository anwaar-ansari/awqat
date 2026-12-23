package com.adhkar.app.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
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
import com.adhkar.app.ui.calendar.CalendarScreen
import com.adhkar.app.ui.detail.EntryDetailScreen
import com.adhkar.app.ui.path.PathScreen
import com.adhkar.app.ui.private_duas.PrivateDuasScreen
import com.adhkar.app.ui.queue.AutoQueueKind
import com.adhkar.app.ui.queue.AutoQueueScreen
import com.adhkar.app.ui.routines.EntryPickerScreen
import com.adhkar.app.ui.routines.RoutineEditorScreen
import com.adhkar.app.ui.routines.RoutineReaderScreen
import com.adhkar.app.ui.routines.RoutinesScreen
import com.adhkar.app.ui.saved.SavedScreen
import com.adhkar.app.ui.search.SearchScreen
import com.adhkar.app.ui.settings.SettingsScreen
import com.adhkar.app.ui.situational.MasjidModeScreen
import com.adhkar.app.ui.situational.SituationalScreen
import com.adhkar.app.ui.sources.SourcesScreen
import com.adhkar.app.ui.tasbih.TasbihScreen
import com.adhkar.app.ui.timeline.TimelineScreen

private data class TopRoute(val route: String, val label: String, val icon: ImageVector)

private val topRoutes = listOf(
    TopRoute("timeline", "Timeline", Icons.Filled.Home),
    TopRoute("path", "Path", Icons.Filled.MenuBook),
    TopRoute("search", "Search", Icons.Filled.Search),
    TopRoute("favourites", "Saved", Icons.Filled.Bookmark),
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
                    onOpenRoutines = { navController.navigate("routines") },
                    onOpenPrivateDuas = { navController.navigate("private-duas") },
                    onOpenCalendar = { navController.navigate("calendar") },
                    onOpenSituation = { set -> navController.navigate("situations/${set.id}") },
                    onOpenCommute = { navController.navigate("commute") },
                    onOpenHandsFree = { navController.navigate("hands-free") },
                    onOpenMasjid = { navController.navigate("masjid") },
                )
            }
            composable("path") {
                PathScreen(container = container)
            }
            composable("search") {
                SearchScreen(
                    container = container,
                    onOpenEntry = { entryId -> navController.navigate("entry/$entryId") },
                )
            }
            composable("favourites") {
                SavedScreen(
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
            composable("private-duas") {
                PrivateDuasScreen(container = container, onBack = { navController.popBackStack() })
            }
            composable("calendar") {
                CalendarScreen(container = container, onBack = { navController.popBackStack() })
            }
            composable("commute") {
                AutoQueueScreen(
                    container = container,
                    kind = AutoQueueKind.COMMUTE,
                    onBack = { navController.popBackStack() },
                )
            }
            composable("hands-free") {
                AutoQueueScreen(
                    container = container,
                    kind = AutoQueueKind.HANDS_FREE,
                    onBack = { navController.popBackStack() },
                )
            }
            composable("masjid") {
                MasjidModeScreen(container = container, onBack = { navController.popBackStack() })
            }
            composable(
                route = "situations/{setId}",
                arguments = listOf(navArgument("setId") { type = NavType.StringType }),
            ) { entry ->
                val setId = entry.arguments?.getString("setId").orEmpty()
                SituationalScreen(
                    container = container,
                    setId = setId,
                    onBack = { navController.popBackStack() },
                    onOpenEntry = { entryId -> navController.navigate("entry/$entryId") },
                )
            }
            composable("routines") {
                RoutinesScreen(
                    container = container,
                    onBack = { navController.popBackStack() },
                    onOpenRoutine = { id -> navController.navigate("routine/$id") },
                    onStartRoutine = { id -> navController.navigate("routine/$id/read") },
                )
            }
            composable(
                route = "routine/{routineId}",
                arguments = listOf(navArgument("routineId") { type = NavType.LongType }),
            ) { entry ->
                val routineId = entry.arguments?.getLong("routineId") ?: 0L
                RoutineEditorScreen(
                    container = container,
                    routineId = routineId,
                    onBack = { navController.popBackStack() },
                    onAddEntry = { navController.navigate("routine/$routineId/picker") },
                    onStart = { navController.navigate("routine/$routineId/read") },
                )
            }
            composable(
                route = "routine/{routineId}/picker",
                arguments = listOf(navArgument("routineId") { type = NavType.LongType }),
            ) { entry ->
                val routineId = entry.arguments?.getLong("routineId") ?: 0L
                EntryPickerScreen(
                    container = container,
                    routineId = routineId,
                    onBack = { navController.popBackStack() },
                )
            }
            composable(
                route = "routine/{routineId}/read",
                arguments = listOf(navArgument("routineId") { type = NavType.LongType }),
            ) { entry ->
                val routineId = entry.arguments?.getLong("routineId") ?: 0L
                RoutineReaderScreen(
                    container = container,
                    routineId = routineId,
                    onBack = { navController.popBackStack() },
                )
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
