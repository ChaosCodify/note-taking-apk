package com.stickynotes.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.NoteAlt
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.stickynotes.app.StickNotesApp
import com.stickynotes.app.data.UserSettings
import com.stickynotes.app.ui.theme.StickNotesTheme

object Routes {
    const val NOTES = "notes"
    const val CALENDAR = "calendar"
    const val SETTINGS = "settings"
    const val EDITOR = "editor?noteId={noteId}&dueDate={dueDate}"
}

@Composable
fun NotesApp(deepLinkNoteId: Long?, onDeepLinkConsumed: () -> Unit = {}) {
    val context = LocalContext.current
    val app = context.applicationContext as StickNotesApp
    val settings by app.settingsRepository.settings.collectAsState(initial = UserSettings())
    val navController = rememberNavController()

    LaunchedEffect(deepLinkNoteId) {
        if (deepLinkNoteId != null && deepLinkNoteId > 0) {
            navController.navigate("editor?noteId=$deepLinkNoteId") {
                launchSingleTop = true
            }
            onDeepLinkConsumed()
        }
    }

    StickNotesTheme(
        themeMode = settings.themeMode,
        dynamicColor = settings.dynamicColor,
        themeId = settings.themeId,
        fontFamily = settings.fontFamily,
        fontSize = settings.fontSize
    ) {
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route
        val showBottomBar = currentRoute == Routes.NOTES ||
            currentRoute == Routes.CALENDAR ||
            currentRoute == Routes.SETTINGS

        Scaffold(
            bottomBar = {
                if (showBottomBar) {
                    MainBottomBar(
                        currentRoute = currentRoute,
                        onNavigate = { route ->
                            navController.navigate(route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                NavHost(navController = navController, startDestination = Routes.NOTES) {
                    composable(Routes.NOTES) {
                        NotesScreen(
                            onOpenNote = { id -> navController.navigate("editor?noteId=$id") },
                            onNewNote = { navController.navigate("editor") },
                            onOpenSettings = { navController.navigate(Routes.SETTINGS) }
                        )
                    }
                    composable(Routes.CALENDAR) {
                        CalendarScreen(
                            onOpenNote = { id -> navController.navigate("editor?noteId=$id") },
                            onNewNoteForDay = { dayStart ->
                                navController.navigate("editor?noteId=0&dueDate=$dayStart")
                            }
                        )
                    }
                    composable(
                        route = Routes.EDITOR,
                        arguments = listOf(
                            navArgument("noteId") {
                                type = NavType.LongType
                                defaultValue = -1L
                            },
                            navArgument("dueDate") {
                                type = NavType.LongType
                                defaultValue = -1L
                            }
                        )
                    ) { entry ->
                        val noteId = entry.arguments?.getLong("noteId") ?: -1L
                        val dueDate = entry.arguments?.getLong("dueDate")
                        EditorScreen(
                            noteId = noteId,
                            initialDueDate = dueDate?.takeIf { it > 0 },
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(Routes.SETTINGS) {
                        SettingsScreen(onBack = { navController.popBackStack() })
                    }
                }
            }
        }
    }
}

@Composable
private fun MainBottomBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit
) {
    val items = listOf(
        Triple(Routes.NOTES, "Notes", Icons.Rounded.NoteAlt),
        Triple(Routes.CALENDAR, "Calendar", Icons.Rounded.CalendarMonth),
        Triple(Routes.SETTINGS, "Settings", Icons.Rounded.Settings)
    )
    NavigationBar {
        items.forEach { (route, label, icon) ->
            NavigationBarItem(
                selected = currentRoute == route,
                onClick = { onNavigate(route) },
                icon = { Icon(icon, contentDescription = label) },
                label = { Text(label) }
            )
        }
    }
}
