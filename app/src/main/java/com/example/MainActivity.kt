package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.repository.RepositoryProvider
import com.example.ui.screens.*
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.MohCodeTheme
import com.example.util.LanguageManager
import com.example.viewmodel.AuthViewModel
import com.example.viewmodel.DashboardViewModel
import com.example.viewmodel.HomeViewModel
import com.example.viewmodel.NewsViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize localized resources and Firestore adapters on boot
        LanguageManager.init(applicationContext)
        RepositoryProvider.initialize(applicationContext)
        
        enableEdgeToEdge()
        setContent {
            MohCodeTheme {
                val navController = rememberNavController()
                
                // Expose distinct ViewModels
                val authViewModel: AuthViewModel = viewModel()
                val homeViewModel: HomeViewModel = viewModel()
                val newsViewModel: NewsViewModel = viewModel()
                val dashboardViewModel: DashboardViewModel = viewModel()
                
                val currentUser by authViewModel.currentUser.collectAsStateWithLifecycle()
                val currentBackStackEntry by navController.currentBackStackEntryAsState()
                
                // Track active route
                val currentRoute = currentBackStackEntry?.destination?.route ?: "home"
                
                // Localized Arabic Layout shift watcher
                val currentLayoutDirection = LanguageManager.layoutDirection
                
                CompositionLocalProvider(LocalLayoutDirection provides currentLayoutDirection) {
                    Scaffold(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(DarkBackground),
                        topBar = {
                            AppHeader(
                                currentRoute = currentRoute,
                                onNavigate = { destination ->
                                    navController.navigate(destination) {
                                        // Avoid building multiple copies of same page
                                        popUpTo("home") { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                currentUser = currentUser,
                                onLanguageToggle = {
                                    LanguageManager.toggleLanguage(applicationContext)
                                },
                                onLogout = {
                                    authViewModel.logout()
                                    navController.navigate("home") {
                                        popUpTo("home") { inclusive = true }
                                    }
                                }
                            )
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                                .background(DarkBackground)
                        ) {
                            NavHost(
                                navController = navController,
                                startDestination = "home",
                                modifier = Modifier.fillMaxSize()
                            ) {
                                composable("home") {
                                    HomeScreen(
                                        viewModel = homeViewModel,
                                        dashboardViewModel = dashboardViewModel,
                                        onNavigate = { dest -> navController.navigate(dest) }
                                    )
                                }
                                
                                composable("news") {
                                    LatestNewsScreen(
                                        viewModel = newsViewModel,
                                        onNavigate = { newsId -> navController.navigate(newsId) }
                                    )
                                }
                                
                                composable(
                                    route = "news_detail/{newsId}",
                                    arguments = listOf(navArgument("newsId") { type = NavType.StringType })
                                ) { backStackEntry ->
                                    val newsId = backStackEntry.arguments?.getString("newsId") ?: ""
                                    NewsDetailsScreen(
                                        newsId = newsId,
                                        viewModel = newsViewModel,
                                        onBack = { navController.popBackStack() }
                                    )
                                }
                                
                                composable("login") {
                                    // Safeguard: Redirect if already admin
                                    if (currentUser != null && currentUser?.role == "admin") {
                                        LaunchedEffect(Unit) {
                                            navController.navigate("dashboard") {
                                                popUpTo("home")
                                            }
                                        }
                                    } else {
                                        LoginScreen(
                                            authViewModel = authViewModel,
                                            onLoginSuccess = {
                                                navController.navigate("dashboard") {
                                                    popUpTo("home")
                                                }
                                            }
                                        )
                                    }
                                }
                                
                                composable("dashboard") {
                                    // Safeguard: Redirect standard users to login / home
                                    if (currentUser == null || currentUser?.role != "admin") {
                                        LaunchedEffect(Unit) {
                                            navController.navigate("login") {
                                                popUpTo("home")
                                            }
                                        }
                                    } else {
                                        AdminDashboardScreen(
                                            authViewModel = authViewModel,
                                            dashboardViewModel = dashboardViewModel,
                                            onLogout = {
                                                authViewModel.logout()
                                                navController.navigate("home") {
                                                    popUpTo("home") { inclusive = true }
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
