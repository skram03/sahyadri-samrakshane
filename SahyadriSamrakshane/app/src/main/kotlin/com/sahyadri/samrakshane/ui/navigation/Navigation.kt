package com.sahyadri.samrakshane.ui.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.sahyadri.samrakshane.ui.auth.login.LoginScreen
import com.sahyadri.samrakshane.ui.auth.onboarding.OnboardingScreen
import com.sahyadri.samrakshane.ui.auth.signup.SignupScreen
import com.sahyadri.samrakshane.ui.auth.splash.SplashScreen
import com.sahyadri.samrakshane.ui.education.EcoEducationScreen
import com.sahyadri.samrakshane.ui.home.HomeScreen
import com.sahyadri.samrakshane.ui.map.MapScreen
import com.sahyadri.samrakshane.ui.profile.ProfileScreen
import com.sahyadri.samrakshane.ui.report.ReportDetailScreen
import com.sahyadri.samrakshane.ui.report.ReportScreen
import com.sahyadri.samrakshane.ui.settings.SettingsScreen

// ─── Route Constants ──────────────────────────────────────────────────────────

object Routes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val LOGIN = "login"
    const val SIGNUP = "signup"
    const val HOME = "home"
    const val REPORT = "report"
    const val REPORT_DETAIL = "report_detail/{reportId}"
    const val MAP = "map"
    const val EDUCATION = "education"
    const val PROFILE = "profile"
    const val SETTINGS = "settings"

    fun reportDetail(reportId: String) = "report_detail/$reportId"
}

// ─── Main Nav Graph ───────────────────────────────────────────────────────────

@Composable
fun SahyadriNavGraph(
    navController: NavHostController = rememberNavController(),
    startDestination: String = Routes.SPLASH
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = {
            slideInHorizontally(
                initialOffsetX = { it },
                animationSpec = tween(300)
            ) + fadeIn(animationSpec = tween(300))
        },
        exitTransition = {
            slideOutHorizontally(
                targetOffsetX = { -it / 3 },
                animationSpec = tween(300)
            ) + fadeOut(animationSpec = tween(200))
        },
        popEnterTransition = {
            slideInHorizontally(
                initialOffsetX = { -it / 3 },
                animationSpec = tween(300)
            ) + fadeIn(animationSpec = tween(300))
        },
        popExitTransition = {
            slideOutHorizontally(
                targetOffsetX = { it },
                animationSpec = tween(300)
            ) + fadeOut(animationSpec = tween(200))
        }
    ) {
        // ── Auth Flow ──
        composable(Routes.SPLASH) {
            SplashScreen(
                onNavigateToOnboarding = {
                    navController.navigate(Routes.ONBOARDING) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                },
                onNavigateToHome = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.ONBOARDING) {
            OnboardingScreen(
                onNavigateToLogin = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.ONBOARDING) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.LOGIN) {
            LoginScreen(
                onNavigateToHome = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateToSignup = { navController.navigate(Routes.SIGNUP) }
            )
        }

        composable(Routes.SIGNUP) {
            SignupScreen(
                onNavigateToHome = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // ── Main App Flow ──
        composable(Routes.HOME) {
            HomeScreen(
                onNavigateToReport = { navController.navigate(Routes.REPORT) },
                onNavigateToMap = { navController.navigate(Routes.MAP) },
                onNavigateToEducation = { navController.navigate(Routes.EDUCATION) },
                onNavigateToProfile = { navController.navigate(Routes.PROFILE) },
                onNavigateToSettings = { navController.navigate(Routes.SETTINGS) },
                onNavigateToReportDetail = { id ->
                    navController.navigate(Routes.reportDetail(id))
                }
            )
        }

        composable(Routes.REPORT) {
            ReportScreen(
                onNavigateBack = { navController.popBackStack() },
                onReportSubmitted = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.HOME) { inclusive = false }
                    }
                }
            )
        }

        composable(
            route = Routes.REPORT_DETAIL,
            arguments = listOf(navArgument("reportId") { type = NavType.StringType })
        ) { backStack ->
            val reportId = backStack.arguments?.getString("reportId") ?: return@composable
            ReportDetailScreen(
                reportId = reportId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.MAP) {
            MapScreen(onNavigateBack = { navController.popBackStack() })
        }

        composable(Routes.EDUCATION) {
            EcoEducationScreen(onNavigateBack = { navController.popBackStack() })
        }

        composable(Routes.PROFILE) {
            ProfileScreen(
                onNavigateBack = { navController.popBackStack() },
                onLogout = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(onNavigateBack = { navController.popBackStack() })
        }
    }
}
