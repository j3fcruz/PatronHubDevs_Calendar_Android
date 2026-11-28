package com.patronhubdevs.calendar.navigation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.Composable
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.patronhubdevs.calendar.feature.about.AboutScreen
import com.patronhubdevs.calendar.feature.agenda.AgendaRoute
import com.patronhubdevs.calendar.feature.calendar.CalendarRoute
import com.patronhubdevs.calendar.feature.events.EventEditorRoute
import com.patronhubdevs.calendar.feature.holidays.HolidayDetailRoute
import com.patronhubdevs.calendar.feature.holidays.HolidaysRoute
import com.patronhubdevs.calendar.feature.settings.SettingsScreen

@Composable
fun AppNavHost(navController: NavHostController = rememberNavController()) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    fun navigateTopLevel(destination: TopLevelDestination) {
        navController.navigate(destination.route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    NavHost(navController = navController, startDestination = TopLevelDestination.CALENDAR.route) {
        composable(TopLevelDestination.CALENDAR.route) {
            CalendarRoute(
                currentRoute = currentRoute,
                onNavigateTopLevel = ::navigateTopLevel,
                onAddEvent = { date -> navController.navigate(Routes.editor(date = date)) },
                onOpenEvent = { id -> navController.navigate(Routes.editor(eventId = id)) },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                onOpenHoliday = { id -> navController.navigate(Routes.holidayDetail(id)) },
            )
        }
        composable(TopLevelDestination.AGENDA.route) {
            AgendaRoute(
                currentRoute = currentRoute,
                onNavigateTopLevel = ::navigateTopLevel,
                onAddEvent = { date -> navController.navigate(Routes.editor(date = date)) },
                onOpenEvent = { id -> navController.navigate(Routes.editor(eventId = id)) },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
            )
        }
        composable(TopLevelDestination.HOLIDAYS.route) {
            HolidaysRoute(
                currentRoute = currentRoute,
                onNavigateTopLevel = ::navigateTopLevel,
                onOpenHoliday = { id -> navController.navigate(Routes.holidayDetail(id)) },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
            )
        }
        composable(
            route = Routes.HOLIDAY_DETAIL_PATTERN,
            arguments = listOf(navArgument(Routes.ARG_HOLIDAY_ID) { type = NavType.StringType }),
        ) {
            HolidayDetailRoute(onBack = { navController.popBackStack() })
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(
                onBack = { navController.popBackStack() },
                onOpenAbout = { navController.navigate(Routes.ABOUT) },
            )
        }
        composable(Routes.ABOUT) {
            AboutScreen(onBack = { navController.popBackStack() })
        }
        composable(
            route = Routes.EDITOR_PATTERN,
            arguments = listOf(
                navArgument(Routes.ARG_EVENT_ID) { type = NavType.StringType; nullable = true; defaultValue = null },
                navArgument(Routes.ARG_DATE) { type = NavType.StringType; nullable = true; defaultValue = null },
            ),
        ) {
            EventEditorRoute(onFinished = { navController.popBackStack() })
        }
    }
}
