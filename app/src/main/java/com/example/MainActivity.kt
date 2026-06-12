package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.with
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.TipsScreen
import com.example.ui.theme.LifeDropTheme
import com.example.ui.viewmodel.MainViewModel

sealed class AppScreen {
    object Auth : AppScreen()
    object Dashboard : AppScreen()
    object Chat : AppScreen()
    object Tips : AppScreen()
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val viewModel: MainViewModel = viewModel()
            val isDark by viewModel.isDarkMode.collectAsState()
            val currentUser by viewModel.currentUser.collectAsState()

            // State-based navigation router (Ultra robust and fast)
            var currentScreen by remember { mutableStateOf<AppScreen>(AppScreen.Auth) }

            // Automatic Session Watcher
            LaunchedEffect(currentUser) {
                if (currentUser == null) {
                    currentScreen = AppScreen.Auth
                } else if (currentScreen == AppScreen.Auth) {
                    currentScreen = AppScreen.Dashboard
                }
            }

            LifeDropTheme(darkTheme = isDark) {
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    AnimatedContent(
                        targetState = currentScreen,
                        label = "ScreenTransition"
                    ) { screen ->
                        when (screen) {
                            is AppScreen.Auth -> {
                                AuthScreen(
                                    viewModel = viewModel,
                                    onAuthSuccess = {
                                        currentScreen = AppScreen.Dashboard
                                    }
                                )
                            }
                            is AppScreen.Dashboard -> {
                                DashboardScreen(
                                    viewModel = viewModel,
                                    onNavigateToChat = {
                                        currentScreen = AppScreen.Chat
                                    },
                                    onNavigateToTips = {
                                        currentScreen = AppScreen.Tips
                                    }
                                )
                            }
                            is AppScreen.Chat -> {
                                ChatScreen(
                                    viewModel = viewModel,
                                    onBack = {
                                        currentScreen = AppScreen.Dashboard
                                    }
                                )
                            }
                            is AppScreen.Tips -> {
                                TipsScreen(
                                    onBack = {
                                        currentScreen = AppScreen.Dashboard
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
