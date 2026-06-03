package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.example.ui.EventFlowViewModel
import com.example.ui.screens.*
import com.example.ui.theme.DeepViolet
import com.example.ui.theme.MyApplicationTheme

enum class AppScreen {
    ONBOARDING,
    MAIN_WORKSPACE,
    SETUP_WIZARD,
    VENDOR_ONBOARDING,
    CORPORATE_LANE
}

enum class NavigationTab(val route: String, val title: String, val icon: ImageVector) {
    HOME("home", "Home", Icons.Default.Home),
    PLAN("plan", "Plan", Icons.Default.AutoAwesome),
    VENDORS("vendors", "Vendors", Icons.Default.Storefront),
    BUDGET("budget", "Budget", Icons.Default.AccountBalanceWallet),
    PROFILE("profile", "Profile", Icons.Default.AccountCircle)
}

class MainActivity : ComponentActivity() {
    private val viewModelByClass: EventFlowViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                var currentScreen by remember { mutableStateOf(AppScreen.MAIN_WORKSPACE) }
                var currentTab by remember { mutableStateOf(NavigationTab.HOME) }

                val uiState by viewModelByClass.uiState.collectAsState()

                // Route security: Check if logged in on start
                LaunchedEffect(uiState.user.isLoggedIn) {
                    if (!uiState.user.isLoggedIn) {
                        currentScreen = AppScreen.ONBOARDING
                    } else {
                        currentScreen = AppScreen.MAIN_WORKSPACE
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    when (currentScreen) {
                        AppScreen.ONBOARDING -> {
                            OnboardingScreen(
                                viewModel = viewModelByClass,
                                onLoginSuccess = {
                                    currentScreen = AppScreen.MAIN_WORKSPACE
                                    currentTab = NavigationTab.HOME
                                }
                            )
                        }

                        AppScreen.SETUP_WIZARD -> {
                            SetupWizardScreen(
                                viewModel = viewModelByClass,
                                onPlanGenerated = {
                                    currentScreen = AppScreen.MAIN_WORKSPACE
                                    currentTab = NavigationTab.HOME
                                }
                            )
                        }

                        AppScreen.VENDOR_ONBOARDING -> {
                            VendorDashboardScreen(
                                viewModel = viewModelByClass,
                                onBack = {
                                    currentScreen = AppScreen.MAIN_WORKSPACE
                                    currentTab = NavigationTab.PROFILE
                                }
                            )
                        }

                        AppScreen.CORPORATE_LANE -> {
                            CorporateScreen(
                                viewModel = viewModelByClass,
                                onBack = {
                                    currentScreen = AppScreen.MAIN_WORKSPACE
                                    currentTab = NavigationTab.HOME
                                }
                            )
                        }

                        AppScreen.MAIN_WORKSPACE -> {
                            when (uiState.user.role) {
                                com.example.data.UserRole.VENDOR -> {
                                    VendorWorkspaceScreen(
                                        viewModel = viewModelByClass,
                                        onLogout = {
                                            viewModelByClass.logout()
                                            currentScreen = AppScreen.ONBOARDING
                                        }
                                    )
                                }
                                com.example.data.UserRole.ADMIN -> {
                                    AdminWorkspaceScreen(
                                        viewModel = viewModelByClass,
                                        onLogout = {
                                            viewModelByClass.logout()
                                            currentScreen = AppScreen.ONBOARDING
                                        }
                                    )
                                }
                                com.example.data.UserRole.CLIENT -> {
                                    Scaffold(
                                        bottomBar = {
                                            NavigationBar(
                                                containerColor = MaterialTheme.colorScheme.surface,
                                                tonalElevation = 8.dp,
                                                modifier = Modifier.testTag("bottom_nav_bar")
                                            ) {
                                                NavigationTab.values().forEach { tab ->
                                                    val isSelected = currentTab == tab
                                                    NavigationBarItem(
                                                        selected = isSelected,
                                                        onClick = { currentTab = tab },
                                                        icon = {
                                                            Icon(
                                                                imageVector = tab.icon,
                                                                contentDescription = tab.title,
                                                                tint = if (isSelected) DeepViolet else Color.Gray
                                                            )
                                                        },
                                                        label = {
                                                            Text(
                                                                text = tab.title,
                                                                color = if (isSelected) DeepViolet else Color.Gray,
                                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                                            )
                                                        },
                                                        colors = NavigationBarItemDefaults.colors(
                                                            indicatorColor = DeepViolet.copy(alpha = 0.1f)
                                                        ),
                                                        modifier = Modifier.testTag("nav_tab_${tab.route}")
                                                    )
                                                }
                                            }
                                        }
                                    ) { innerPadding ->
                                        Box(modifier = Modifier.padding(innerPadding)) {
                                            when (currentTab) {
                                                NavigationTab.HOME -> {
                                                    DashboardScreen(
                                                        viewModel = viewModelByClass,
                                                        onNavigateToPlanEvent = {
                                                            currentScreen = AppScreen.SETUP_WIZARD
                                                        },
                                                        onNavigateToTasks = {
                                                            currentTab = NavigationTab.PLAN
                                                        },
                                                        onNavigateToVendors = {
                                                            currentTab = NavigationTab.VENDORS
                                                        },
                                                        onNavigateToBudget = {
                                                            currentTab = NavigationTab.BUDGET
                                                        },
                                                        onNavigateToCorporate = {
                                                            currentScreen = AppScreen.CORPORATE_LANE
                                                        }
                                                    )
                                                }

                                                NavigationTab.PLAN -> {
                                                    PlanningScreen(viewModel = viewModelByClass)
                                                }

                                                NavigationTab.VENDORS -> {
                                                    VendorsScreen(viewModel = viewModelByClass)
                                                }

                                                NavigationTab.BUDGET -> {
                                                    BudgetScreen(viewModel = viewModelByClass)
                                                }

                                                NavigationTab.PROFILE -> {
                                                    ProfileScreen(
                                                        viewModel = viewModelByClass,
                                                        onNavigateToVendorOnboarding = {
                                                            currentScreen = AppScreen.VENDOR_ONBOARDING
                                                        },
                                                        onLogout = {
                                                            viewModelByClass.logout()
                                                            currentScreen = AppScreen.ONBOARDING
                                                        }
                                                    )
                                                }
                                            }

                                            // Special Floating B2B Action overlay context for corporate users inside the home screen
                                            if (currentTab == NavigationTab.HOME && !uiState.isLoadingAiPlan) {
                                                // We render floating assistant B2B trigger
                                                FloatingActionButton(
                                                    onClick = { currentScreen = AppScreen.CORPORATE_LANE },
                                                    containerColor = DeepViolet,
                                                    contentColor = Color.White,
                                                    modifier = Modifier
                                                        .align(androidx.compose.ui.Alignment.BottomEnd)
                                                        .padding(bottom = 72.dp, end = 16.dp)
                                                        .testTag("floating_corporate_trigger")
                                                ) {
                                                    Icon(Icons.Default.Business, "B2B")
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
        }
    }
}
