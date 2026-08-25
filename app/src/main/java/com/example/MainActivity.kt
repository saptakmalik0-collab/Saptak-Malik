package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.ScreenNav
import com.example.ui.components.TrialAiBottomNavigationBar
import com.example.ui.components.TrialAiTopBar
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PremiumScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.StylistScreen
import com.example.ui.screens.ThreeDViewerScreen
import com.example.ui.screens.TryOnStudioScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.AdminViewModel
import com.example.ui.viewmodel.AuthViewModel
import com.example.ui.viewmodel.StylistViewModel
import com.example.ui.viewmodel.TryOnViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                TrialAiMainApp()
            }
        }
    }
}

@Composable
fun TrialAiMainApp(
    tryOnViewModel: TryOnViewModel = viewModel(),
    stylistViewModel: StylistViewModel = viewModel(),
    authViewModel: AuthViewModel = viewModel(),
    adminViewModel: AdminViewModel = viewModel()
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: ScreenNav.HOME.route

    val tryOnState by tryOnViewModel.uiState.collectAsState()
    val stylistState by stylistViewModel.uiState.collectAsState()
    val currentUser by tryOnViewModel.currentUser.collectAsState()
    val savedHistory by tryOnViewModel.savedHistory.collectAsState()
    val adminStats by adminViewModel.stats.collectAsState()

    Scaffold(
        topBar = {
            TrialAiTopBar(
                user = currentUser,
                onNavigatePremium = { navController.navigate(ScreenNav.PREMIUM.route) },
                onNavigateAdmin = { navController.navigate(ScreenNav.ADMIN.route) }
            )
        },
        bottomBar = {
            TrialAiBottomNavigationBar(
                currentRoute = currentRoute,
                onNavigate = { screen ->
                    navController.navigate(screen.route) {
                        popUpTo(ScreenNav.HOME.route) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = ScreenNav.HOME.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(ScreenNav.HOME.route) {
                HomeScreen(
                    user = currentUser,
                    onNavigate = { screen -> navController.navigate(screen.route) },
                    onSelectSampleModel = { model -> tryOnViewModel.selectSampleModel(model) }
                )
            }

            composable(ScreenNav.TRY_ON.route) {
                TryOnStudioScreen(
                    state = tryOnState,
                    user = currentUser,
                    onUploadPersonUri = { uri -> tryOnViewModel.setCustomPersonUri(uri) },
                    onCapturePersonBitmap = { bmp -> tryOnViewModel.setCustomPersonBitmap(bmp, "Live Camera Portrait") },
                    onSelectSampleModel = { model -> tryOnViewModel.selectSampleModel(model) },
                    onAddSampleGarment = { garment -> tryOnViewModel.addSampleGarment(garment) },
                    onUploadGarmentUri = { uri, name -> tryOnViewModel.addCustomGarmentUri(uri, name) },
                    onCaptureGarmentBitmap = { bmp -> tryOnViewModel.addCustomGarmentBitmap(bmp, "Live Camera Garment") },
                    onRemoveGarment = { id -> tryOnViewModel.removeClothingItem(id) },
                    onClearGarments = { tryOnViewModel.clearAllClothingItems() },
                    onRunTryOn = { tryOnViewModel.runVirtualTryOn() },
                    onDismissError = { tryOnViewModel.dismissError() },
                    onNavigate = { screen -> navController.navigate(screen.route) }
                )
            }

            composable(ScreenNav.THREE_D.route) {
                ThreeDViewerScreen(
                    state = tryOnState,
                    user = currentUser,
                    onNavigate = { screen -> navController.navigate(screen.route) }
                )
            }

            composable(ScreenNav.STYLIST.route) {
                StylistScreen(
                    state = stylistState,
                    currentOutfit = tryOnState.selectedClothingItems,
                    onSendMessage = { text -> stylistViewModel.sendMessage(text, tryOnState.selectedClothingItems) },
                    onAddSuggestedItemToTryOn = { item -> tryOnViewModel.addSampleGarment(item) },
                    onNavigate = { screen -> navController.navigate(screen.route) }
                )
            }

            composable(ScreenNav.HISTORY.route) {
                HistoryScreen(
                    historyList = savedHistory,
                    onDelete = { id -> tryOnViewModel.deleteHistoryItem(id) },
                    onClearAll = { tryOnViewModel.clearAllHistory() },
                    onNavigate = { screen -> navController.navigate(screen.route) }
                )
            }

            composable(ScreenNav.PREMIUM.route) {
                PremiumScreen(
                    user = currentUser,
                    onUpgrade = { plan -> authViewModel.upgradeToPremium(plan) },
                    onCancelSubscription = { authViewModel.cancelSubscription() },
                    onNavigate = { screen -> navController.navigate(screen.route) }
                )
            }

            composable(ScreenNav.PROFILE.route) {
                ProfileScreen(
                    user = currentUser,
                    onNavigate = { screen -> navController.navigate(screen.route) },
                    onSignOut = { authViewModel.signOut() }
                )
            }

            composable(ScreenNav.ADMIN.route) {
                AdminScreen(
                    stats = adminStats,
                    user = currentUser,
                    onGrantCredits = { amount -> adminViewModel.grantCreditsToUser(amount) },
                    onTogglePremium = { adminViewModel.toggleUserPremiumStatus() },
                    onResetQuota = { adminViewModel.resetSystemQuota() },
                    onNavigate = { screen -> navController.navigate(screen.route) }
                )
            }

            composable(ScreenNav.AUTH.route) {
                AuthScreen(
                    onGoogleSignIn = { email, name -> authViewModel.signInWithGoogle(email, name) },
                    onPhoneSignIn = { phone -> authViewModel.signInWithPhone(phone) },
                    onNavigate = { screen -> navController.navigate(screen.route) }
                )
            }
        }
    }
}
