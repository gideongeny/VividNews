package com.gideongeny.scrollable.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import com.gideongeny.scrollable.ui.components.LiquidGlassBox
import com.gideongeny.scrollable.ui.theme.EditorialRed
import com.gideongeny.scrollable.ui.weather.WeatherScreen
import androidx.compose.material3.*
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.gideongeny.scrollable.MainActivity
import kotlinx.coroutines.flow.MutableStateFlow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.compose.material.icons.filled.Settings
import androidx.hilt.navigation.compose.hiltViewModel
import com.gideongeny.scrollable.ads.AdManager
import com.gideongeny.scrollable.data.local.UserPreferences
import com.gideongeny.scrollable.ui.library.LibraryScreen
import com.gideongeny.scrollable.ui.listen.ListenScreen
import com.gideongeny.scrollable.ui.news.ArticleWebViewScreen
import com.gideongeny.scrollable.ui.news.NewsScreen
import com.gideongeny.scrollable.ui.news.NewsViewModel
import com.gideongeny.scrollable.ui.settings.SettingsScreen
import com.gideongeny.scrollable.ui.theme.PrimaryGradientEnd
import com.gideongeny.scrollable.ui.theme.SurfaceColor
import com.gideongeny.scrollable.ui.watch.WatchScreen
import com.gideongeny.scrollable.ui.auth.SplashLoginScreen
import com.gideongeny.scrollable.ui.weather.WeatherViewModel

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object News    : Screen("news",    "Home",    Icons.Default.Home)
    object Watch   : Screen("watch",   "TV",      Icons.Default.PlayCircle)
    object Listen  : Screen("listen",  "Audio",   Icons.Default.Mic)
    object Weather : Screen("weather", "Weather", Icons.Default.WbSunny)
    object Library : Screen("library", "Saved",   Icons.AutoMirrored.Filled.List)
}

val bottomNavItems = listOf(Screen.News, Screen.Watch, Screen.Listen, Screen.Weather, Screen.Library)
val mainScreenRoutes = setOf(Screen.News.route, Screen.Watch.route, Screen.Listen.route, Screen.Weather.route, Screen.Library.route)

@Composable
fun MainAppScreen(adManager: AdManager, userPreferences: UserPreferences) {
    val navController = rememberNavController()
    val activity = LocalContext.current as? MainActivity
    val inPipMode by remember(activity) {
        activity?.inPipMode ?: MutableStateFlow(false)
    }.collectAsState(initial = false)

    // ─── Activity-scoped ViewModels ─────────────────────────────────
    // By calling hiltViewModel() here (outside composable {}), the VMs
    // are scoped to this composable's lifecycle (= the Activity),
    // so news data NEVER reloads just from tab switching.
    val newsViewModel: NewsViewModel = hiltViewModel()
    val weatherViewModel: WeatherViewModel = hiltViewModel()

    Scaffold(
        bottomBar = {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route

            if (!inPipMode && currentRoute in mainScreenRoutes) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    LiquidGlassBox(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(26.dp),
                        alpha = 0.62f
                    ) {
                        NavigationBar(
                            containerColor = Color.Transparent,
                            tonalElevation = 0.dp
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
                                    label = { Text(item.title, maxLines = 1) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = EditorialRed,
                                        selectedTextColor = EditorialRed,
                                        indicatorColor = EditorialRed.copy(alpha = 0.14f),
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.62f),
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.62f)
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "splash",
            modifier = Modifier.padding(if (inPipMode) PaddingValues(0.dp) else innerPadding)
        ) {
            composable("splash") {
                SplashLoginScreen(
                    onNavigateToMain = {
                        navController.navigate(Screen.News.route) {
                            popUpTo("splash") { inclusive = true }
                        }
                    }
                )
            }
            composable(Screen.News.route) {
                // Pass the activity-scoped ViewModel — no re-creation on tab switch
                NewsScreen(
                    viewModel = newsViewModel,
                    weatherViewModel = weatherViewModel,
                    adManager = adManager,
                    onNavigateToArticle = { url -> navController.navigate("article/${url}") },
                    onNavigateToContact  = { navController.navigate("contact_us") },
                    onNavigateToSettings = { navController.navigate("settings") },
                    onNavigateToWeather = { city ->
                        val encoded = java.net.URLEncoder.encode(city, "UTF-8")
                        navController.navigate("weather/$encoded")
                    }
                )
            }
            composable("settings") {
                SettingsScreen(
                    userPreferences = userPreferences,
                    onBack = { navController.navigateUp() },
                    onNavigateToLogin = {
                        // Navigate to splash (login page) — pops everything off the back stack
                        navController.navigate("splash") {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
            composable("contact_us") {
                com.gideongeny.scrollable.ui.settings.ContactUsScreen(
                    onBack = { navController.navigateUp() }
                )
            }
            composable(Screen.Watch.route) {
                WatchScreen(
                    onNavigateToPlayer = { url, name ->
                        val encodedUrl  = java.net.URLEncoder.encode(url,  "UTF-8")
                        val encodedName = java.net.URLEncoder.encode(name, "UTF-8")
                        navController.navigate("player/$encodedUrl/$encodedName")
                    }
                )
            }
            composable(
                route = "player/{url}/{name}",
                arguments = listOf(
                    navArgument("url")  { type = NavType.StringType },
                    navArgument("name") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val url  = backStackEntry.arguments?.getString("url")  ?: ""
                val name = backStackEntry.arguments?.getString("name") ?: ""
                com.gideongeny.scrollable.ui.watch.PlayerScreen(
                    streamUrl   = java.net.URLDecoder.decode(url,  "UTF-8"),
                    channelName = java.net.URLDecoder.decode(name, "UTF-8"),
                    onBack = { navController.navigateUp() }
                )
            }
            composable(Screen.Listen.route) { ListenScreen() }
            composable(Screen.Weather.route) {
                WeatherScreen()
            }
            composable(
                route = "weather/{city}",
                arguments = listOf(navArgument("city") { type = NavType.StringType })
            ) { backStackEntry ->
                val city = java.net.URLDecoder.decode(
                    backStackEntry.arguments?.getString("city") ?: "Nairobi",
                    "UTF-8"
                )
                WeatherScreen(
                    initialCityName = city,
                    onBack = { navController.navigateUp() }
                )
            }
            composable(Screen.Library.route) {
                LibraryScreen(
                    onNavigateToArticle = { url -> navController.navigate("article/${url}") }
                )
            }
            composable(
                route = "article/{url}",
                arguments = listOf(navArgument("url") { type = NavType.StringType })
            ) { backStackEntry ->
                val url = backStackEntry.arguments?.getString("url") ?: ""
                ArticleWebViewScreen(url = url, onBack = { navController.navigateUp() })
            }
        }
    }
}
