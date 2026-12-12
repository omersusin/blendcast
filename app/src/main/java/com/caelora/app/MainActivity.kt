package com.caelora.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.rememberNavController
import com.caelora.app.ui.navigation.CaeloraNavGraph
import com.caelora.app.ui.navigation.Routes
import com.caelora.app.ui.theme.BlendcastTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            val mainViewModel: MainViewModel = hiltViewModel()
            val isOnboardingCompleted by mainViewModel.isOnboardingCompleted.collectAsState()
            val themeMode by mainViewModel.themeMode.collectAsState()

            val isDark = when (themeMode) {
                "dark" -> true
                "light" -> false
                else -> null
            }

            BlendcastTheme(
                darkTheme = isDark ?: androidx.compose.foundation.isSystemInDarkTheme()
            ) {
                val navController = rememberNavController()
                val startDestination = if (isOnboardingCompleted) Routes.HOME else Routes.ONBOARDING

                CaeloraNavGraph(
                    navController = navController,
                    startDestination = startDestination
                )
            }
        }
    }
}
