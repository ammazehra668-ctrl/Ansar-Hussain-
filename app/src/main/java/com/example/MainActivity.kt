package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.firebase.AcademyRepository
import com.example.data.firebase.attemptAutoSignIn
import com.example.data.firebase.authStateFlow
import com.example.data.local.ToolkitPreferences
import com.example.ui.components.SacredGeometryBackdrop
import com.example.ui.screens.AcademyPortalScreen
import com.example.ui.screens.AcademyPublicShowcase
import com.example.ui.screens.DuasLibraryScreen
import com.example.ui.screens.QiblaTasbeehScreen
import com.example.ui.screens.QuranReaderScreen
import com.example.ui.screens.SanctuaryHomeScreen
import com.example.ui.theme.AlSadiqTheme
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.ObsidianEmerald
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.SoftTealMint
import com.example.ui.theme.VelvetEmerald
import com.example.ui.viewmodel.AcademyViewModel
import com.example.ui.viewmodel.ToolkitViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private data class NavDestinationItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val topDestinations = listOf(
    NavDestinationItem("home", "Home", Icons.Rounded.Home, Icons.Outlined.Home),
    NavDestinationItem("quran", "Quran", Icons.AutoMirrored.Rounded.MenuBook, Icons.AutoMirrored.Outlined.MenuBook),
    NavDestinationItem("duas", "Duas", Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome),
    NavDestinationItem("qibla", "Qibla", Icons.Rounded.Explore, Icons.Outlined.Explore),
    NavDestinationItem("academy", "Academy", Icons.Rounded.School, Icons.Outlined.School)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AlSadiqTheme(darkTheme = true) {
                AlSadiqRootApp()
            }
        }
    }
}

@Composable
fun AlSadiqRootApp() {
    val context = LocalContext.current
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val toolkitViewModel: ToolkitViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                ToolkitViewModel(ToolkitPreferences(app))
            }
        }
    )
    val toolkitState by toolkitViewModel.uiState.collectAsStateWithLifecycle()

    val currentUser by Firebase.auth.authStateFlow()
        .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    LaunchedEffect(Unit) {
        val credentialManager = CredentialManager.create(context)
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {},
            onUnauthenticated = {},
            scope = this
        )
    }

    LaunchedEffect(toolkitState.statusMessage) {
        val msg = toolkitState.statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            toolkitViewModel.clearStatusMessage()
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: "home"

    fun navigateTop(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 700.dp

        Box(modifier = Modifier.fillMaxSize()) {
            SacredGeometryBackdrop()

            Row(modifier = Modifier.fillMaxSize()) {
                if (useNavigationRail) {
                    NavigationRail(
                        containerColor = VelvetEmerald.copy(alpha = 0.94f),
                        contentColor = RadiantGold
                    ) {
                        topDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTop(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = ObsidianEmerald,
                                    selectedTextColor = RadiantGold,
                                    indicatorColor = BurnishedGold,
                                    unselectedIconColor = SoftTealMint,
                                    unselectedTextColor = SoftTealMint
                                ),
                                modifier = Modifier.testTag("nav_rail_${dest.route}")
                            )
                        }
                    }
                }

                Scaffold(
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    bottomBar = {
                        if (!useNavigationRail) {
                            NavigationBar(
                                containerColor = VelvetEmerald.copy(alpha = 0.96f),
                                tonalElevation = 8.dp
                            ) {
                                topDestinations.forEach { dest ->
                                    val selected = currentRoute == dest.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateTop(dest.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.label
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = dest.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = ObsidianEmerald,
                                            selectedTextColor = RadiantGold,
                                            indicatorColor = BurnishedGold,
                                            unselectedIconColor = SoftTealMint,
                                            unselectedTextColor = SoftTealMint
                                        ),
                                        modifier = Modifier.testTag("nav_bar_${dest.route}")
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "home",
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        composable("home") {
                            SanctuaryHomeScreen(
                                uiState = toolkitState,
                                onNavigateQuran = { navigateTop("quran") },
                                onNavigateDuas = { navigateTop("duas") },
                                onNavigateQibla = { navigateTop("qibla") },
                                onNavigateAcademy = { navigateTop("academy") },
                                onSelectCity = toolkitViewModel::selectCity,
                                onDetectLocation = { toolkitViewModel.detectDeviceLocation(context) }
                            )
                        }
                        composable("quran") {
                            QuranReaderScreen(
                                uiState = toolkitState,
                                onFontSizeChange = toolkitViewModel::setQuranFontSize,
                                onLastSurahChange = toolkitViewModel::setLastSurah,
                                onToggleFavorite = toolkitViewModel::toggleFavorite
                            )
                        }
                        composable("duas") {
                            DuasLibraryScreen(
                                uiState = toolkitState,
                                onToggleFavorite = toolkitViewModel::toggleFavorite
                            )
                        }
                        composable("qibla") {
                            QiblaTasbeehScreen(
                                uiState = toolkitState,
                                onIncrementTasbeeh = toolkitViewModel::incrementTasbeeh,
                                onResetTasbeeh = toolkitViewModel::resetTasbeeh,
                                onSelectTasbeehPreset = toolkitViewModel::selectTasbeehPreset,
                                onDetectLocation = { toolkitViewModel.detectDeviceLocation(context) }
                            )
                        }
                        composable("academy") {
                            val user = currentUser
                            if (user == null) {
                                AcademyPublicShowcase(
                                    onAuthSuccess = {}
                                )
                            } else {
                                val uid = user.uid
                                key(uid) {
                                    val academyViewModel: AcademyViewModel = viewModel(
                                        key = uid,
                                        factory = viewModelFactory {
                                            initializer {
                                                val app = checkNotNull(this[APPLICATION_KEY])
                                                val dbId = app.getString(R.string.firestore_database_id)
                                                val db = FirebaseFirestore.getInstance(dbId)
                                                AcademyViewModel(
                                                    repository = AcademyRepository(db),
                                                    currentUserId = uid,
                                                    currentUserEmail = user.email,
                                                    isEmailVerified = user.isEmailVerified
                                                )
                                            }
                                        }
                                    )
                                    AcademyPortalScreen(
                                        viewModel = academyViewModel,
                                        userDisplayName = user.displayName ?: ""
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
