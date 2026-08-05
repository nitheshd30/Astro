package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.ChatbotScreen
import com.example.ui.screens.CreateKundaliScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.HoroscopeScreen
import com.example.ui.screens.KundaliDetailScreen
import com.example.ui.screens.MatchingScreen
import com.example.ui.screens.SavedProfilesScreen
import com.example.ui.theme.AstroKundaliTheme
import com.example.viewmodel.KundaliViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AstroKundaliTheme {
                MainAppScreen()
            }
        }
    }
}

@Composable
fun MainAppScreen(
    kundaliViewModel: KundaliViewModel = viewModel()
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomNavRoutes = listOf("home", "chat", "matching", "horoscope")
    val isKeyboardOpen = WindowInsets.ime.asPaddingValues().calculateBottomPadding() > 0.dp
    val showBottomBar = currentRoute in bottomNavRoutes && !isKeyboardOpen

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary,
                    tonalElevation = 8.dp
                ) {
                    NavigationBarItem(
                        selected = currentRoute == "home",
                        onClick = {
                            navController.navigate("home") {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                        label = { Text("Kundali", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.Black,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primary
                        )
                    )

                    NavigationBarItem(
                        selected = currentRoute == "chat",
                        onClick = {
                            navController.navigate("chat") {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = "AI Chat") },
                        label = { Text("Ask AI", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.Black,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primary
                        )
                    )

                    NavigationBarItem(
                        selected = currentRoute == "matching",
                        onClick = {
                            navController.navigate("matching") {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Default.Favorite, contentDescription = "Match") },
                        label = { Text("Matching", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.Black,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primary
                        )
                    )

                    NavigationBarItem(
                        selected = currentRoute == "horoscope",
                        onClick = {
                            navController.navigate("horoscope") {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Default.AutoAwesome, contentDescription = "Horoscope") },
                        label = { Text("Horoscope", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.Black,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("home") {
                HomeScreen(
                    viewModel = kundaliViewModel,
                    onNavigateToChart = { navController.navigate("chart_detail") },
                    onNavigateToProfiles = { navController.navigate("profiles") },
                    onNavigateToCreate = { navController.navigate("create_profile") },
                    onNavigateToChat = { navController.navigate("chat") },
                    onNavigateToHoroscope = { navController.navigate("horoscope") }
                )
            }

            composable("chart_detail") {
                KundaliDetailScreen(
                    viewModel = kundaliViewModel,
                    onBack = { navController.popBackStack() },
                    onAskAI = { navController.navigate("chat") }
                )
            }

            composable("profiles") {
                SavedProfilesScreen(
                    viewModel = kundaliViewModel,
                    onBack = { navController.popBackStack() },
                    onNavigateToCreate = { navController.navigate("create_profile") },
                    onNavigateToChart = { navController.navigate("chart_detail") },
                    onNavigateToChat = { navController.navigate("chat") }
                )
            }

            composable("create_profile") {
                CreateKundaliScreen(
                    viewModel = kundaliViewModel,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }

            composable("chat") {
                ChatbotScreen(
                    viewModel = kundaliViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable("horoscope") {
                HoroscopeScreen(
                    viewModel = kundaliViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable("matching") {
                MatchingScreen(
                    viewModel = kundaliViewModel,
                    onBack = { navController.popBackStack() },
                    onNavigateToCreate = { navController.navigate("create_profile") }
                )
            }
        }
    }
}
