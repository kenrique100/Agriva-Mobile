package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.AgrivaBottomNavBar
import com.example.ui.components.AgrivaSidebar
import com.example.ui.screens.AuthMode
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.FarmScreen
import com.example.ui.screens.FinanceScreen
import com.example.ui.screens.MoreScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.TeamScreen
import com.example.ui.state.AgrivaUiState
import com.example.ui.state.AgrivaViewModel
import com.example.ui.state.AppSection
import com.example.ui.state.FarmTab
import com.example.ui.state.FeedingSubTab
import com.example.ui.state.FinanceTab
import com.example.ui.state.TeamTab
import com.example.ui.theme.AgrivaTheme

object AgrivaRoutes {
    const val SPLASH = "splash"
    const val SIGN_IN = "signin"
    const val SIGN_UP = "signup"
    const val MAIN = "main"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        setContent {
            AgrivaTheme(darkTheme = false) {
                val viewModel: AgrivaViewModel = viewModel()
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                AgrivaAppRoot(uiState = uiState, viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun AgrivaAppRoot(
    uiState: AgrivaUiState,
    viewModel: AgrivaViewModel
) {
    val navController = rememberNavController()
    var initialRouteHandled by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.isLoaded, uiState.session.isSignedIn) {
        if (uiState.isLoaded && !initialRouteHandled) {
            initialRouteHandled = true
            if (uiState.session.isSignedIn) {
                navController.navigate(AgrivaRoutes.MAIN) {
                    popUpTo(AgrivaRoutes.SPLASH) { inclusive = true }
                }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = AgrivaRoutes.SPLASH
    ) {
        composable(AgrivaRoutes.SPLASH) {
            SplashScreen(
                farmName = uiState.session.farmName,
                currency = uiState.session.currency,
                onContinueToSignIn = {
                    navController.navigate(AgrivaRoutes.SIGN_IN)
                },
                onCreateAccount = {
                    navController.navigate(AgrivaRoutes.SIGN_UP)
                }
            )
        }

        composable(AgrivaRoutes.SIGN_IN) {
            AuthScreen(
                initialMode = AuthMode.SIGN_IN,
                defaultEmail = uiState.session.email,
                defaultFarmName = uiState.session.farmName,
                onSignInSubmit = { identifier ->
                    viewModel.signIn(identifier) {
                        navController.navigate(AgrivaRoutes.MAIN) {
                            popUpTo(AgrivaRoutes.SPLASH) { inclusive = true }
                        }
                    }
                },
                onCreateAccountSubmit = { fullName, username, email, farmName, currency ->
                    viewModel.createAccount(fullName, username, email, farmName, currency) {
                        navController.navigate(AgrivaRoutes.MAIN) {
                            popUpTo(AgrivaRoutes.SPLASH) { inclusive = true }
                        }
                    }
                },
                onBackToSplash = { navController.popBackStack() }
            )
        }

        composable(AgrivaRoutes.SIGN_UP) {
            AuthScreen(
                initialMode = AuthMode.SIGN_UP,
                defaultEmail = uiState.session.email,
                defaultFarmName = uiState.session.farmName,
                onSignInSubmit = { identifier ->
                    viewModel.signIn(identifier) {
                        navController.navigate(AgrivaRoutes.MAIN) {
                            popUpTo(AgrivaRoutes.SPLASH) { inclusive = true }
                        }
                    }
                },
                onCreateAccountSubmit = { fullName, username, email, farmName, currency ->
                    viewModel.createAccount(fullName, username, email, farmName, currency) {
                        navController.navigate(AgrivaRoutes.MAIN) {
                            popUpTo(AgrivaRoutes.SPLASH) { inclusive = true }
                        }
                    }
                },
                onBackToSplash = { navController.popBackStack() }
            )
        }

        composable(AgrivaRoutes.MAIN) {
            AgrivaWorkspaceShell(
                uiState = uiState,
                viewModel = viewModel,
                onSignOut = {
                    viewModel.signOut {
                        navController.navigate(AgrivaRoutes.SIGN_IN) {
                            popUpTo(AgrivaRoutes.MAIN) { inclusive = true }
                        }
                    }
                }
            )
        }
    }
}

@Composable
private fun AgrivaWorkspaceShell(
    uiState: AgrivaUiState,
    viewModel: AgrivaViewModel,
    onSignOut: () -> Unit
) {
    val colors = AgrivaTheme.colors
    var currentSection by remember { mutableStateOf(AppSection.DASHBOARD) }
    var financeTab by remember { mutableStateOf(FinanceTab.TRANSACTIONS) }
    var farmTab by remember { mutableStateOf(FarmTab.POULTRY) }
    var feedingSubTab by remember { mutableStateOf(FeedingSubTab.INGREDIENTS) }
    var teamTab by remember { mutableStateOf(TeamTab.PERSONNEL) }

    BackHandler(enabled = currentSection != AppSection.DASHBOARD) {
        currentSection = AppSection.DASHBOARD
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.canvasBg)
    ) {
        val isExpanded = maxWidth >= 840.dp

        val activeScreenContent: @Composable (Modifier) -> Unit = { contentModifier ->
            Box(modifier = contentModifier) {
                when (currentSection) {
                    AppSection.DASHBOARD -> DashboardScreen(
                        uiState = uiState,
                        isExpanded = isExpanded,
                        onSetScope = viewModel::setWorkspaceScope,
                        onAddTransaction = viewModel::addTransaction,
                        onNavigateFinance = { tab ->
                            financeTab = tab
                            currentSection = AppSection.FINANCE
                        },
                        onNavigateFarm = { tab ->
                            farmTab = tab
                            currentSection = AppSection.FARM
                        },
                        onNavigateTeam = {
                            teamTab = TeamTab.PERSONNEL
                            currentSection = AppSection.TEAM
                        },
                        onNavigateMore = {
                            currentSection = AppSection.MORE
                        }
                    )

                    AppSection.FINANCE -> FinanceScreen(
                        uiState = uiState,
                        activeTab = financeTab,
                        isExpanded = isExpanded,
                        onSelectTab = { financeTab = it },
                        onAddTransaction = viewModel::addTransaction,
                        onToggleTransactionStatus = viewModel::toggleTransactionStatus,
                        onAddInvestment = viewModel::addInvestment,
                        onLogInvestmentSpend = viewModel::logInvestmentSpend
                    )

                    AppSection.FARM -> FarmScreen(
                        uiState = uiState,
                        activeTab = farmTab,
                        feedingSubTab = feedingSubTab,
                        isExpanded = isExpanded,
                        onSelectTab = { farmTab = it },
                        onSelectFeedingSubTab = { feedingSubTab = it },
                        onAddBatch = viewModel::addPoultryBatch,
                        onAddHouse = viewModel::addPoultryHouse,
                        onLogBatchMortality = viewModel::logPoultryMortality,
                        onAddCrop = viewModel::addCropCycle,
                        onAdvanceCrop = viewModel::advanceCropProgress,
                        onAddPond = viewModel::addFishPond,
                        onLogPondSample = viewModel::logPondGrowthSample,
                        onAddIngredient = viewModel::addFeedIngredient,
                        onRestockIngredient = viewModel::restockIngredient,
                        onAddFormulation = viewModel::addFeedFormulation,
                        onAddProduction = viewModel::addFeedProduction,
                        onAddForecast = viewModel::addFeedForecast,
                        onAddStoreItem = viewModel::addFeedStoreItem,
                        onToggleStoreStatus = viewModel::toggleFeedStoreStatus
                    )

                    AppSection.TEAM -> TeamScreen(
                        uiState = uiState,
                        activeTab = teamTab,
                        isExpanded = isExpanded,
                        onSelectTab = { teamTab = it },
                        onAddPersonnel = viewModel::addPersonnel,
                        onUpdatePersonnel = viewModel::updatePersonnel,
                        onAddTask = viewModel::addTask,
                        onUpdateTask = viewModel::updateTask,
                        onBulkUploadTasks = viewModel::bulkUploadSampleTasks,
                        onAddPayroll = viewModel::addPayroll,
                        onRetryPayroll = viewModel::retryPayroll
                    )

                    AppSection.MORE -> MoreScreen(
                        uiState = uiState,
                        isExpanded = isExpanded,
                        onNotifyMe = viewModel::markHelpNotifyRequested,
                        onSignOut = onSignOut
                    )
                }
            }
        }

        if (isExpanded) {
            Row(modifier = Modifier.fillMaxSize()) {
                AgrivaSidebar(
                    currentSection = currentSection,
                    financeTab = financeTab,
                    farmTab = farmTab,
                    teamTab = teamTab,
                    onSelectDashboard = { currentSection = AppSection.DASHBOARD },
                    onSelectFinance = { tab ->
                        financeTab = tab
                        currentSection = AppSection.FINANCE
                    },
                    onSelectFarm = { tab ->
                        farmTab = tab
                        currentSection = AppSection.FARM
                    },
                    onSelectTeam = { tab ->
                        teamTab = tab
                        currentSection = AppSection.TEAM
                    },
                    onSelectMore = { currentSection = AppSection.MORE },
                    onSignOut = onSignOut
                )
                activeScreenContent(
                    Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .statusBarsPadding()
                )
            }
        } else {
            Scaffold(
                containerColor = colors.canvasBg,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    AgrivaBottomNavBar(
                        currentSection = currentSection,
                        onSelectSection = { currentSection = it }
                    )
                }
            ) { innerPadding ->
                activeScreenContent(
                    Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .statusBarsPadding()
                )
            }
        }
    }
}
