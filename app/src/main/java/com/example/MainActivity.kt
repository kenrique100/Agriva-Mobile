package com.example

import android.app.Application
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.auth.attemptAutoSignIn
import com.example.auth.authStateFlow
import com.example.auth.configureAppCheck
import com.example.auth.signOut
import com.example.data.local.AgrivaDatabase
import com.example.data.local.LocalCropScheduleRepository
import com.example.data.remote.AgrivaFirestoreRepository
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
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

object AgrivaRoutes {
    const val SPLASH = "splash"
    const val SIGN_IN = "signin"
    const val SIGN_UP = "signup"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        setContent {
            AgrivaTheme(darkTheme = false) {
                val context = LocalContext.current
                val currentUser by remember { Firebase.auth.authStateFlow() }
                    .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

                var pendingFarmName by remember { mutableStateOf("Mfou Integrated Farm") }
                var pendingCurrency by remember { mutableStateOf("XAF") }
                var applyPendingSetup by remember { mutableStateOf(false) }

                LaunchedEffect(Unit) {
                    attemptAutoSignIn(context)
                }

                if (currentUser == null) {
                    AgrivaAuthFlow(
                        defaultFarmName = pendingFarmName,
                        defaultCurrency = pendingCurrency,
                        onPrepareFarmSetup = { name, curr, override ->
                            pendingFarmName = name
                            pendingCurrency = curr
                            applyPendingSetup = override
                        }
                    )
                } else {
                    val user = currentUser!!
                    val scope = rememberCoroutineScope()
                    key(user.uid) {
                        val app = context.applicationContext as Application
                        val firestoreDb = remember(app) {
                            FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                        }
                        val repository = remember(firestoreDb) {
                            AgrivaFirestoreRepository(firestoreDb)
                        }
                        val localDatabase = remember(app) {
                            AgrivaDatabase.getInstance(app)
                        }
                        val localCropRepository = remember(localDatabase) {
                            LocalCropScheduleRepository(localDatabase.cropScheduleDao())
                        }
                        val factory = remember(
                            user.uid,
                            pendingFarmName,
                            pendingCurrency,
                            applyPendingSetup
                        ) {
                            viewModelFactory {
                                initializer {
                                    AgrivaViewModel(
                                        repository = repository,
                                        currentUserId = user.uid,
                                        initialDisplayName = user.displayName ?: "Kenrique Anyere",
                                        initialEmail = user.email ?: "",
                                        initialFarmName = pendingFarmName,
                                        initialCurrency = pendingCurrency,
                                        applyPendingSetup = applyPendingSetup,
                                        onPendingSetupConsumed = { applyPendingSetup = false },
                                        localCropRepository = localCropRepository
                                    )
                                }
                            }
                        }
                        val viewModel: AgrivaViewModel = viewModel(
                            key = user.uid,
                            factory = factory
                        )
                        val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                        AgrivaWorkspaceShell(
                            uiState = uiState,
                            viewModel = viewModel,
                            onSignOut = {
                                signOut(context = context, scope = scope) {
                                    applyPendingSetup = false
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AgrivaAuthFlow(
    defaultFarmName: String,
    defaultCurrency: String,
    onPrepareFarmSetup: (farmName: String, currency: String, overrideSettings: Boolean) -> Unit
) {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = AgrivaRoutes.SPLASH
    ) {
        composable(AgrivaRoutes.SPLASH) {
            SplashScreen(
                farmName = defaultFarmName,
                currency = defaultCurrency,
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
                defaultFarmName = defaultFarmName,
                defaultCurrency = defaultCurrency,
                onPrepareFarmSetup = onPrepareFarmSetup,
                onBackToSplash = { navController.popBackStack() }
            )
        }

        composable(AgrivaRoutes.SIGN_UP) {
            AuthScreen(
                initialMode = AuthMode.SIGN_UP,
                defaultFarmName = defaultFarmName,
                defaultCurrency = defaultCurrency,
                onPrepareFarmSetup = onPrepareFarmSetup,
                onBackToSplash = { navController.popBackStack() }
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
            Column(modifier = contentModifier) {
                uiState.errorMessage?.let { errorMsg ->
                    Surface(
                        color = colors.errorContainer,
                        border = BorderStroke(1.dp, colors.error.copy(alpha = 0.35f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = if (isExpanded) 24.dp else 16.dp, vertical = 8.dp)
                            .testTag("cloud_error_banner")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = errorMsg,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.error,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            TextButton(
                                onClick = viewModel::retrySync,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                colors = ButtonDefaults.textButtonColors(contentColor = colors.error)
                            ) {
                                Text("Retry", style = MaterialTheme.typography.labelLarge)
                            }
                            TextButton(
                                onClick = viewModel::clearError,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                colors = ButtonDefaults.textButtonColors(contentColor = colors.mutedText)
                            ) {
                                Text("Dismiss", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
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
                            onToggleStoreStatus = viewModel::toggleFeedStoreStatus,
                            onUpdateFeedCalculator = viewModel::updatePoultryFeedCalculator,
                            onSaveFeedEstimateToForecast = viewModel::saveCalculatorEstimateToForecast,
                            onEstimatePoultryGrowthAi = viewModel::estimatePoultryGrowthWithAi,
                            onEstimateFishGrowthAi = viewModel::estimateFishGrowthWithAi,
                            onClearGrowthAi = viewModel::clearGrowthAiState,
                            onAddCropSchedule = viewModel::addCropSchedule,
                            onLogCropYieldProjection = viewModel::logCropYieldProjection,
                            onRecordCropActualHarvest = viewModel::recordCropActualHarvest,
                            onDeleteCropSchedule = viewModel::deleteCropSchedule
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
