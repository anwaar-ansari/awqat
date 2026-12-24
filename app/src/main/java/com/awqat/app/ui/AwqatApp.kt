package com.awqat.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.awqat.app.AppContainer
import com.awqat.app.ui.calendar.CalendarScreen
import com.awqat.app.ui.detail.EntryDetailScreen
import com.awqat.app.ui.path.PathScreen
import com.awqat.app.ui.private_duas.PrivateDuasScreen
import com.awqat.app.ui.queue.AutoQueueKind
import com.awqat.app.ui.queue.AutoQueueScreen
import com.awqat.app.ui.routines.EntryPickerScreen
import com.awqat.app.ui.routines.RoutineEditorScreen
import com.awqat.app.ui.routines.RoutineReaderScreen
import com.awqat.app.ui.routines.RoutinesScreen
import com.awqat.app.ui.saved.SavedScreen
import com.awqat.app.ui.search.SearchScreen
import com.awqat.app.ui.settings.SettingsScreen
import com.awqat.app.ui.situational.MasjidModeScreen
import com.awqat.app.ui.situational.SituationalScreen
import com.awqat.app.ui.sources.SourcesScreen
import com.awqat.app.ui.tasbih.TasbihScreen
import com.awqat.app.ui.timeline.TimelineScreen

private data class TopRoute(val route: String, val label: String, val icon: ImageVector)

private val topRoutes = listOf(
    TopRoute("timeline", "Timeline", Icons.Filled.Home),
    TopRoute("path", "Path", Icons.Filled.MenuBook),
    TopRoute("search", "Search", Icons.Filled.Search),
    TopRoute("favourites", "Saved", Icons.Filled.Bookmark),
    TopRoute("settings", "Settings", Icons.Filled.Settings),
)

@Composable
fun AwqatApp(container: AppContainer) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute == null || topRoutes.any { it.route == currentRoute }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBottomBar) {
                AwqatNavBar(
                    currentRoute = currentRoute,
                    onSelect = { route ->
                        val isHome = route == "timeline"
                        navController.navigate(route) {
                            // Never save/restore the home tab's stack: otherwise a
                            // screen opened from the home button (e.g. Settings) would
                            // be restored when tapping the Timeline tab again.
                            popUpTo(navController.graph.startDestinationId) {
                                saveState = !isHome
                                inclusive = false
                            }
                            launchSingleTop = true
                            restoreState = !isHome
                        }
                    },
                )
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

/** Floating pill navigation bar. */
@Composable
private fun AwqatNavBar(currentRoute: String?, onSelect: (String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.background)
            .navigationBarsPadding()
            .padding(start = 14.dp, end = 14.dp, top = 2.dp, bottom = 10.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = colors.surface,
            border = BorderStroke(1.dp, colors.outlineVariant),
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                topRoutes.forEach { route ->
                    val selected = currentRoute == route.route
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .selectable(
                                selected = selected,
                                onClick = { onSelect(route.route) },
                                role = Role.Tab,
                            )
                            .padding(vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .height(30.dp)
                                .width(50.dp)
                                .clip(RoundedCornerShape(50))
                                .background(if (selected) colors.primaryContainer else Color.Transparent),
                        ) {
                            Icon(
                                route.icon,
                                contentDescription = null,
                                tint = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Spacer(Modifier.height(3.dp))
                        Text(
                            route.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                letterSpacing = 0.3.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            ),
                            color = if (selected) colors.onSurface else colors.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}
