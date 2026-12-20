package com.alphacount.mensa

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.alphacount.mensa.data.AppDatabase
import com.alphacount.mensa.data.MealRepository
import com.alphacount.mensa.ui.MealViewModel
import com.alphacount.mensa.ui.MealViewModelFactory
import com.alphacount.mensa.ui.assets.CustomBackgroundContainer
import com.alphacount.mensa.ui.assets.CustomUiAssets
import com.alphacount.mensa.ui.screens.QueueScreen
import com.alphacount.mensa.ui.screens.RegistrationScreen
import com.alphacount.mensa.ui.screens.StatsExportScreen
import com.alphacount.mensa.ui.theme.AlphaCountMensaTheme
import com.alphacount.mensa.ui.theme.NavyOnPrimary
import com.alphacount.mensa.ui.theme.NavyPrimary
import com.alphacount.mensa.ui.theme.NavyPrimaryContainer
import com.alphacount.mensa.ui.theme.PendingAmber
import com.alphacount.mensa.ui.theme.SurfaceWhite

private enum class AppDestination(
    val title: String,
    val icon: ImageVector
) {
    REGISTER("Registra", Icons.Filled.Restaurant),
    QUEUE("Coda", Icons.AutoMirrored.Filled.List),
    STATS("Statistiche", Icons.Filled.BarChart)
}

class MainActivity : ComponentActivity() {

    private val viewModel: MealViewModel by viewModels {
        val db = AppDatabase.getInstance(applicationContext)
        MealViewModelFactory(MealRepository(db))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AlphaCountMensaTheme {
                MensaRootApp(viewModel = viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshDateIfChanged()
    }
}

@Composable
private fun MensaRootApp(viewModel: MealViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var currentTab by rememberSaveable { mutableStateOf(AppDestination.REGISTER) }

    val hasCustomBackground = remember {
        CustomUiAssets.loadAsset(context, CustomUiAssets.BG_MAIN).hasVisiblePixels
    }

    LaunchedEffect(uiState.statusBannerMessage) {
        val message = uiState.statusBannerMessage
        if (!message.isNullOrBlank()) {
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
            viewModel.dismissStatusBanner()
        }
    }

    CustomBackgroundContainer {
        Scaffold(
            containerColor = if (hasCustomBackground) Color.Transparent else MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                NavigationBar(
                    containerColor = SurfaceWhite
                ) {
                    AppDestination.entries.forEach { destination ->
                        val isSelected = currentTab == destination
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { currentTab = destination },
                            icon = {
                                if (destination == AppDestination.QUEUE && uiState.waitingCount > 0) {
                                    BadgedBox(
                                        badge = {
                                            Badge(
                                                containerColor = PendingAmber,
                                                contentColor = NavyOnPrimary
                                            ) {
                                                Text(text = uiState.waitingCount.toString())
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = destination.icon,
                                            contentDescription = destination.title
                                        )
                                    }
                                } else {
                                    Icon(
                                        imageVector = destination.icon,
                                        contentDescription = destination.title
                                    )
                                }
                            },
                            label = {
                                Text(
                                    text = destination.title,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = NavyPrimary,
                                selectedTextColor = NavyPrimary,
                                indicatorColor = NavyPrimaryContainer
                            )
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (currentTab) {
                    AppDestination.REGISTER -> RegistrationScreen(
                        uiState = uiState,
                        onTempNameChange = viewModel::onTempNameChange,
                        onClearTempName = viewModel::clearTempNameInput,
                        onRegisterFirstMeal = viewModel::registerFirstMealOneTap,
                        onRegisterBis = viewModel::registerBisOneTap,
                        onUndoLastRegistration = viewModel::undoLastRegistration
                    )

                    AppDestination.QUEUE -> QueueScreen(
                        uiState = uiState,
                        onFilterChange = viewModel::setQueueFilter,
                        onSearchQueryChange = viewModel::setQueueSearchQuery,
                        onToggleDelivered = viewModel::toggleMealDelivered
                    )

                    AppDestination.STATS -> StatsExportScreen(
                        uiState = uiState,
                        suggestedFileName = viewModel::suggestedCsvFileName,
                        onExportScopeChange = viewModel::setExportOnlyToday,
                        onSaveCsvToUri = { uri -> viewModel.saveCsvToUri(context, uri) },
                        onRequestShareCsv = { callback -> viewModel.shareCsv(context, callback) },
                        onClearPastNames = viewModel::clearPastTempNames
                    )
                }
            }
        }
    }
}
