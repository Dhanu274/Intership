package com.surakshasetu.v2.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.surakshasetu.v2.ui.screens.auth.LoginScreen
import com.surakshasetu.v2.ui.screens.auth.SignupScreen
import com.surakshasetu.v2.ui.screens.dashboard.DashboardScreen
import com.surakshasetu.v2.ui.screens.onboarding.OnboardingScreen
import com.surakshasetu.v2.ui.screens.splash.SplashScreen
import com.surakshasetu.v2.ui.screens.guardian.GuardianNetworkScreen
import com.surakshasetu.v2.ui.screens.response.EmergencyMapScreen
import com.surakshasetu.v2.ui.screens.response.ResponderRegistrationScreen
import com.surakshasetu.v2.ui.screens.response.ResponseGridScreen
import com.surakshasetu.v2.ui.screens.ai.AIAnalyticsDashboard

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        enterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(500)
            )
        },
        exitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(500)
            )
        },
        popEnterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(500)
            )
        },
        popExitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(500)
            )
        }
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(onNavigateToNext = {
                navController.navigate(Screen.Onboarding.route) {
                    popUpTo(Screen.Splash.route) { inclusive = true }
                }
            })
        }
        composable(Screen.Onboarding.route) {
            OnboardingScreen(onNavigateToLogin = {
                navController.navigate(Screen.Login.route) {
                    popUpTo(Screen.Onboarding.route) { inclusive = true }
                }
            })
        }
        composable(Screen.Login.route) {
            LoginScreen(
                onNavigateToSignup = { navController.navigate(Screen.Signup.route) },
                onNavigateToDashboard = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Signup.route) {
            SignupScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToDashboard = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Signup.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Dashboard.route) {
            DashboardScreen(
                onNavigateToGuardians = { navController.navigate(Screen.GuardianNetwork.route) },
                onNavigateToResponseGrid = { navController.navigate(Screen.ResponseGrid.route) },
                onNavigateToEnlist = { navController.navigate(Screen.ResponderRegistration.route) },
                onNavigateToAI = { navController.navigate(Screen.AIDashboard.route) }
            )
        }
        composable(Screen.GuardianNetwork.route) {
            GuardianNetworkScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(Screen.ResponseGrid.route) {
            ResponseGridScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToMap = { navController.navigate(Screen.EmergencyMap.route) }
            )
        }
        composable(Screen.EmergencyMap.route) {
            EmergencyMapScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(Screen.ResponderRegistration.route) {
            ResponderRegistrationScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(Screen.AIDashboard.route) {
            AIAnalyticsDashboard(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}

