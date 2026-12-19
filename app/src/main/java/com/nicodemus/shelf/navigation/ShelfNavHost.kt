package com.nicodemus.shelf.navigation

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.nicodemus.shelf.R
import com.nicodemus.shelf.feature.detail.DetailRoute
import com.nicodemus.shelf.feature.search.SearchRoute
import com.nicodemus.shelf.feature.settings.SettingsRoute
import com.nicodemus.shelf.feature.shelf.ShelfRoute

private const val TRANSITION_MILLIS = 250
private val MAX_CONTENT_WIDTH = 640.dp

private enum class TopLevelDestination(
    val destination: Any,
    @StringRes val labelRes: Int,
    val icon: ImageVector
) {
    SHELF(ShelfDestination, R.string.nav_shelf, Icons.AutoMirrored.Filled.List),
    SEARCH(SearchDestination, R.string.nav_search, Icons.Default.Search),
    SETTINGS(SettingsDestination, R.string.nav_settings, Icons.Default.Settings)
}

@Composable
fun ShelfNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val currentDestination = navController.currentBackStackEntryAsState().value?.destination
    val showBottomBar = TopLevelDestination.entries.any { currentDestination?.hasRoute(it.destination::class) == true }

    Scaffold(
        modifier = modifier,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    TopLevelDestination.entries.forEach { item ->
                        NavigationBarItem(
                            selected = currentDestination?.hasRoute(item.destination::class) == true,
                            onClick = { navController.navigateTopLevel(item.destination) },
                            icon = { Icon(item.icon, contentDescription = null) },
                            label = { Text(stringResource(item.labelRes)) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            ShelfNavGraph(
                navController = navController,
                modifier = Modifier
                    .widthIn(max = MAX_CONTENT_WIDTH)
                    .fillMaxSize()
            )
        }
    }
}

@Composable
private fun ShelfNavGraph(navController: NavHostController, modifier: Modifier = Modifier) {
    NavHost(
        navController = navController,
        startDestination = ShelfDestination,
        enterTransition = { fadeIn(tween(TRANSITION_MILLIS)) },
        exitTransition = { fadeOut(tween(TRANSITION_MILLIS)) },
        popEnterTransition = { fadeIn(tween(TRANSITION_MILLIS)) },
        popExitTransition = { fadeOut(tween(TRANSITION_MILLIS)) },
        modifier = modifier
    ) {
        composable<ShelfDestination> {
            ShelfRoute(onBookClick = { id -> navController.navigate(DetailDestination(bookId = id)) })
        }

        composable<SearchDestination> {
            SearchRoute(onBookClick = { id -> navController.navigate(DetailDestination(bookId = id)) })
        }

        composable<DetailDestination>(
            enterTransition = {
                slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Start, tween(TRANSITION_MILLIS))
            },
            popExitTransition = {
                slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.End, tween(TRANSITION_MILLIS))
            }
        ) {
            DetailRoute(onBack = { navController.popBackStack() })
        }

        composable<SettingsDestination> {
            SettingsRoute()
        }
    }
}

private fun NavHostController.navigateTopLevel(destination: Any) {
    navigate(destination) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
