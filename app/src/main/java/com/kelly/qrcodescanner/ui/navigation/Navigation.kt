package com.kelly.qrcodescanner.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.kelly.qrcodescanner.ui.generator.GeneratorScreen
import com.kelly.qrcodescanner.ui.history.HistoryScreen
import com.kelly.qrcodescanner.ui.home.HomeScreen
import com.kelly.qrcodescanner.ui.result.ScanResultScreen
import com.kelly.qrcodescanner.ui.scanner.ScannerScreen
import com.kelly.qrcodescanner.ui.settings.SettingsScreen
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

/**
 * All app navigation routes as sealed class for type-safety.
 */
sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Scanner : Screen("scanner")
    object ScanResult : Screen("scan_result/{encodedContent}") {
        fun createRoute(content: String): String {
            val encoded = URLEncoder.encode(content, StandardCharsets.UTF_8.toString())
            return "scan_result/$encoded"
        }
    }
    object History : Screen("history")
    object Generator : Screen("generator")
    object Settings : Screen("settings")
}

/**
 * The app's central NavHost that wires all screens together.
 */
@Composable
fun QRScannerNavHost(
    navController: NavHostController,
    startDestination: String = Screen.Home.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // ── Home ──────────────────────────────────────────────────────────
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToScanner = { navController.navigate(Screen.Scanner.route) },
                onNavigateToGenerator = { navController.navigate(Screen.Generator.route) },
                onNavigateToHistory = { navController.navigate(Screen.History.route) },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) }
            )
        }

        // ── Scanner ───────────────────────────────────────────────────────
        composable(Screen.Scanner.route) {
            ScannerScreen(
                onScanResult = { content ->
                    navController.navigate(Screen.ScanResult.createRoute(content)) {
                        popUpTo(Screen.Scanner.route) { inclusive = true }
                    }
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // ── Scan Result ───────────────────────────────────────────────────
        composable(
            route = Screen.ScanResult.route,
            arguments = listOf(
                navArgument("encodedContent") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val encoded = backStackEntry.arguments?.getString("encodedContent") ?: ""
            val content = URLDecoder.decode(encoded, StandardCharsets.UTF_8.toString())
            ScanResultScreen(
                scannedContent = content,
                onScanAgain = {
                    navController.navigate(Screen.Scanner.route) {
                        popUpTo(Screen.Home.route)
                    }
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // ── History ───────────────────────────────────────────────────────
        composable(Screen.History.route) {
            HistoryScreen(
                onItemClick = { content ->
                    navController.navigate(Screen.ScanResult.createRoute(content))
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // ── Generator ─────────────────────────────────────────────────────
        composable(Screen.Generator.route) {
            GeneratorScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // ── Settings ──────────────────────────────────────────────────────
        composable(Screen.Settings.route) {
            SettingsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
