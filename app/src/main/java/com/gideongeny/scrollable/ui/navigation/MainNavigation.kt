package com.gideongeny.scrollable.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.gideongeny.scrollable.ads.AdManager
import com.gideongeny.scrollable.ui.library.LibraryScreen
import com.gideongeny.scrollable.ui.listen.ListenScreen
import com.gideongeny.scrollable.ui.news.ArticleWebViewScreen
import com.gideongeny.scrollable.ui.news.NewsScreen
import com.gideongeny.scrollable.ui.theme.PrimaryGradientEnd
import com.gideongeny.scrollable.ui.theme.SurfaceColor
import com.gideongeny.scrollable.ui.watch.WatchScreen

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object News    : Screen("news",    "Home",    Icons.Default.Home)
    object Watch   : Screen("watch",   "Watch",   Icons.Default.PlayCircle)
    object Listen  : Screen("listen",  "Listen",  Icons.Default.Mic)
    object Library : Screen("library", "Library", Icons.Default.List)
}

val bottomNavItems = listOf(Screen.News, Screen.Watch, Screen.Listen, Screen.Library)
val mainScreenRoutes = setOf(Screen.News.route, Screen.Watch.route, Screen.Listen.route, Screen.Library.route)

@Composable
fun MainAppScreen(adManager: AdManager) {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route

            if (currentRoute in mainScreenRoutes) {
                NavigationBar(
                    containerColor = SurfaceColor,
                    contentColor = Color.White
                ) {
                    bottomNavItems.forEach { item ->
                        NavigationBarItem(
                            selected = currentRoute == item.route,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = item.title) },
                            label = { Text(item.title) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = PrimaryGradientEnd,
                                selectedTextColor = PrimaryGradientEnd,
                                indicatorColor = SurfaceColor,
                                unselectedIconColor = Color.Gray,
                                unselectedTextColor = Color.Gray
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.News.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.News.route) {
                NewsScreen(
                    adManager = adManager,
                    onNavigateToArticle = { url ->
                        navController.navigate("article/${url}")
                    }
                )
            }
            composable(Screen.Watch.route) {
                WatchScreen()
            }
            composable(Screen.Listen.route) {
                ListenScreen()
            }
            composable(Screen.Library.route) {
                LibraryScreen(
                    onNavigateToArticle = { url ->
                        navController.navigate("article/${url}")
                    }
                )
            }
            composable(
                route = "article/{url}",
                arguments = listOf(navArgument("url") { type = NavType.StringType })
            ) { backStackEntry ->
                val url = backStackEntry.arguments?.getString("url") ?: ""
                ArticleWebViewScreen(
                    url = url,
                    onBack = { navController.navigateUp() }
                )
            }
        }
    }
}
