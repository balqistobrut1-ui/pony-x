package com.example.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.DashboardCustomize
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.data.AuthConstants
import com.example.data.PinHornRepository
import com.example.data.authStateFlow
import com.example.data.signOutUser
import com.example.model.Pin
import com.example.model.UiState
import com.example.ui.components.Adult18PlusVerifyDialog
import com.example.ui.components.CreateBoardDialog
import com.example.ui.components.EditProfileDialog
import com.example.ui.components.PinHornLogo
import com.example.ui.components.SafeModeDisableDialog
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CreatePinScreen
import com.example.ui.screens.DeveloperPanelScreen
import com.example.ui.screens.ExploreSearchScreen
import com.example.ui.screens.HomeFeedScreen
import com.example.ui.screens.PinDetailScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ReportPinBottomSheet
import com.example.ui.screens.SaveToBoardBottomSheet
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.UpdatesScreen
import com.example.ui.theme.PinHornTheme
import com.example.ui.theme.PinRed
import com.example.viewmodel.PinHornViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

object PinHornRoutes {
    const val HOME = "home"
    const val EXPLORE = "explore"
    const val UPDATES = "updates"
    const val PROFILE = "profile"
    const val CREATE_PIN = "create_pin"
    const val PIN_DETAIL = "pin_detail/{pinId}"
    const val SETTINGS = "settings"
    const val DEVELOPER_PANEL = "developer_panel"

    fun pinDetail(pinId: String): String = "pin_detail/$pinId"
}

@Composable
fun PinHornApp() {
    val auth = remember { Firebase.auth }
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

    val user = currentUser
    if (user == null) {
        PinHornTheme {
            AuthScreen(onAuthSuccess = {})
        }
    } else {
        key(user.uid) {
            AuthenticatedPinHornShell(user = user)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthenticatedPinHornShell(user: FirebaseUser) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    val isDeveloperAdmin = remember(user.uid, user.email, user.isEmailVerified) {
        AuthConstants.isVerifiedDeveloperAdmin(user)
    }

    val viewModel: PinHornViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                PinHornViewModel(
                    repository = PinHornRepository(db),
                    currentUserId = user.uid,
                    currentUserEmail = user.email ?: "",
                    isDeveloperAdmin = isDeveloperAdmin
                )
            }
        }
    )

    LaunchedEffect(user.uid) {
        viewModel.bootstrapProfile(user)
    }

    val profileUi by viewModel.userProfileState.collectAsStateWithLifecycle()
    val activePinsUi by viewModel.activePinsState.collectAsStateWithLifecycle()
    val filteredFeedPins by viewModel.filteredFeedPins.collectAsStateWithLifecycle()
    val filteredSearchPins by viewModel.filteredSearchPins.collectAsStateWithLifecycle()
    val myCreatedPinsUi by viewModel.myCreatedPinsState.collectAsStateWithLifecycle()
    val boardsUi by viewModel.boardsState.collectAsStateWithLifecycle()
    val savedPinsUi by viewModel.savedPinsState.collectAsStateWithLifecycle()
    val adminReportsUi by viewModel.adminReportsState.collectAsStateWithLifecycle()
    val adminLogsUi by viewModel.adminLogsState.collectAsStateWithLifecycle()
    val adminAllPinsUi by viewModel.adminAllPinsState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    val userProfile = (profileUi as? UiState.Success)?.data
    val activePins = (activePinsUi as? UiState.Success)?.data ?: emptyList()
    val myCreatedPins = (myCreatedPinsUi as? UiState.Success)?.data ?: emptyList()
    val boards = (boardsUi as? UiState.Success)?.data ?: emptyList()
    val savedPins = (savedPinsUi as? UiState.Success)?.data ?: emptyList()
    val savedPinIds = remember(savedPins) { savedPins.map { it.pinId }.toSet() }

    val unreadDevAlertCount = remember(isDeveloperAdmin, userProfile, adminLogsUi) {
        if (!isDeveloperAdmin || userProfile?.devModerationAlertsEnabled == false) 0
        else ((adminLogsUi as? UiState.Success)?.data ?: emptyList()).count { !it.readByDev }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showMainChrome = currentRoute in setOf(
        PinHornRoutes.HOME,
        PinHornRoutes.EXPLORE,
        PinHornRoutes.UPDATES,
        PinHornRoutes.PROFILE
    )

    var showCreateChooserSheet by remember { mutableStateOf(false) }
    var showCreateBoardDialog by remember { mutableStateOf(false) }
    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showSafeModeDisableDialog by remember { mutableStateOf(false) }
    var showAdult18PlusVerifyDialog by remember { mutableStateOf(false) }
    var quickActionPin by remember { mutableStateOf<Pin?>(null) }
    var quickSavePin by remember { mutableStateOf<Pin?>(null) }
    var quickReportPin by remember { mutableStateOf<Pin?>(null) }

    fun navigateTopTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    PinHornTheme(darkThemeMode = userProfile?.darkThemeMode ?: "system") {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 700.dp

            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    if (showMainChrome && !useRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.background,
                            tonalElevation = 0.dp
                        ) {
                            NavigationBarItem(
                                selected = currentRoute == PinHornRoutes.HOME,
                                onClick = { navigateTopTab(PinHornRoutes.HOME) },
                                icon = {
                                    Icon(
                                        imageVector = if (currentRoute == PinHornRoutes.HOME) Icons.Filled.Home else Icons.Outlined.Home,
                                        contentDescription = "Beranda"
                                    )
                                },
                                label = { Text("Beranda") },
                                colors = NavigationBarItemDefaults.colors(
                                    indicatorColor = MaterialTheme.colorScheme.surfaceVariant,
                                    selectedIconColor = MaterialTheme.colorScheme.onBackground,
                                    selectedTextColor = MaterialTheme.colorScheme.onBackground
                                ),
                                modifier = Modifier.testTag("nav_home")
                            )
                            NavigationBarItem(
                                selected = currentRoute == PinHornRoutes.EXPLORE,
                                onClick = { navigateTopTab(PinHornRoutes.EXPLORE) },
                                icon = {
                                    Icon(
                                        imageVector = if (currentRoute == PinHornRoutes.EXPLORE) Icons.Filled.Search else Icons.Outlined.Search,
                                        contentDescription = "Cari"
                                    )
                                },
                                label = { Text("Cari") },
                                colors = NavigationBarItemDefaults.colors(
                                    indicatorColor = MaterialTheme.colorScheme.surfaceVariant
                                ),
                                modifier = Modifier.testTag("nav_explore")
                            )
                            NavigationBarItem(
                                selected = false,
                                onClick = { showCreateChooserSheet = true },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Buat"
                                    )
                                },
                                label = { Text("Buat") },
                                modifier = Modifier.testTag("nav_create")
                            )
                            NavigationBarItem(
                                selected = currentRoute == PinHornRoutes.UPDATES,
                                onClick = { navigateTopTab(PinHornRoutes.UPDATES) },
                                icon = {
                                    BadgedBox(
                                        badge = {
                                            if (unreadDevAlertCount > 0) {
                                                Badge(containerColor = PinRed) {
                                                    Text("$unreadDevAlertCount", color = Color.White)
                                                }
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (currentRoute == PinHornRoutes.UPDATES) Icons.Filled.Notifications else Icons.Outlined.Notifications,
                                            contentDescription = "Pembaruan"
                                        )
                                    }
                                },
                                label = { Text("Info") },
                                colors = NavigationBarItemDefaults.colors(
                                    indicatorColor = MaterialTheme.colorScheme.surfaceVariant
                                ),
                                modifier = Modifier.testTag("nav_updates")
                            )
                            NavigationBarItem(
                                selected = currentRoute == PinHornRoutes.PROFILE,
                                onClick = { navigateTopTab(PinHornRoutes.PROFILE) },
                                icon = {
                                    Icon(
                                        imageVector = if (currentRoute == PinHornRoutes.PROFILE) Icons.Filled.Person else Icons.Outlined.Person,
                                        contentDescription = "Profil"
                                    )
                                },
                                label = { Text("Profil") },
                                colors = NavigationBarItemDefaults.colors(
                                    indicatorColor = MaterialTheme.colorScheme.surfaceVariant
                                ),
                                modifier = Modifier.testTag("nav_profile")
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (showMainChrome && useRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.background,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            Spacer(modifier = Modifier.height(12.dp))
                            PinHornLogo(size = 36.dp)
                            Spacer(modifier = Modifier.height(18.dp))
                            NavigationRailItem(
                                selected = currentRoute == PinHornRoutes.HOME,
                                onClick = { navigateTopTab(PinHornRoutes.HOME) },
                                icon = { Icon(Icons.Outlined.Home, contentDescription = "Beranda") },
                                label = { Text("Beranda") }
                            )
                            NavigationRailItem(
                                selected = currentRoute == PinHornRoutes.EXPLORE,
                                onClick = { navigateTopTab(PinHornRoutes.EXPLORE) },
                                icon = { Icon(Icons.Outlined.Search, contentDescription = "Cari") },
                                label = { Text("Cari") }
                            )
                            NavigationRailItem(
                                selected = false,
                                onClick = { showCreateChooserSheet = true },
                                icon = { Icon(Icons.Default.Add, contentDescription = "Buat") },
                                label = { Text("Buat") }
                            )
                            NavigationRailItem(
                                selected = currentRoute == PinHornRoutes.UPDATES,
                                onClick = { navigateTopTab(PinHornRoutes.UPDATES) },
                                icon = { Icon(Icons.Outlined.Notifications, contentDescription = "Info") },
                                label = { Text("Info") }
                            )
                            NavigationRailItem(
                                selected = currentRoute == PinHornRoutes.PROFILE,
                                onClick = { navigateTopTab(PinHornRoutes.PROFILE) },
                                icon = { Icon(Icons.Outlined.Person, contentDescription = "Profil") },
                                label = { Text("Profil") }
                            )
                        }
                    }

                    NavHost(
                        navController = navController,
                        startDestination = PinHornRoutes.HOME,
                        modifier = Modifier.weight(1f)
                    ) {
                        composable(PinHornRoutes.HOME) {
                            HomeFeedScreen(
                                pinsState = activePinsUi,
                                filteredPins = filteredFeedPins,
                                savedPinIds = savedPinIds,
                                selectedCategory = selectedCategory,
                                userProfile = userProfile,
                                onSelectCategory = viewModel::selectCategory,
                                onPinClick = { pin ->
                                    navController.navigate(PinHornRoutes.pinDetail(pin.id))
                                },
                                onPinMoreClick = { pin -> quickActionPin = pin },
                                onToggleSafeModeRequest = { targetOn ->
                                    if (targetOn) {
                                        viewModel.setSafeMode(true)
                                    } else {
                                        showSafeModeDisableDialog = true
                                    }
                                },
                                onUnlockAdult18PlusRequest = {
                                    showAdult18PlusVerifyDialog = true
                                },
                                onNavigateCreate = {
                                    navController.navigate(PinHornRoutes.CREATE_PIN)
                                }
                            )
                        }

                        composable(PinHornRoutes.EXPLORE) {
                            ExploreSearchScreen(
                                searchQuery = searchQuery,
                                searchResults = filteredSearchPins,
                                savedPinIds = savedPinIds,
                                userProfile = userProfile,
                                onQueryChange = viewModel::updateSearchQuery,
                                onPinClick = { pin ->
                                    navController.navigate(PinHornRoutes.pinDetail(pin.id))
                                },
                                onPinMoreClick = { pin -> quickActionPin = pin }
                            )
                        }

                        composable(PinHornRoutes.UPDATES) {
                            UpdatesScreen(
                                isDeveloperAdmin = isDeveloperAdmin,
                                userProfile = userProfile,
                                savedPins = savedPins,
                                myCreatedPins = myCreatedPins,
                                adminLogsState = adminLogsUi,
                                onOpenDeveloperPanel = {
                                    navController.navigate(PinHornRoutes.DEVELOPER_PANEL)
                                },
                                onOpenPinId = { pinId ->
                                    navController.navigate(PinHornRoutes.pinDetail(pinId))
                                }
                            )
                        }

                        composable(PinHornRoutes.PROFILE) {
                            ProfileScreen(
                                userProfile = userProfile,
                                boards = boards,
                                savedPins = savedPins,
                                myCreatedPins = myCreatedPins,
                                isDeveloperAdmin = isDeveloperAdmin,
                                onOpenSettings = {
                                    navController.navigate(PinHornRoutes.SETTINGS)
                                },
                                onOpenDeveloperPanel = {
                                    navController.navigate(PinHornRoutes.DEVELOPER_PANEL)
                                },
                                onOpenCreateBoard = { showCreateBoardDialog = true },
                                onOpenCreatePin = {
                                    navController.navigate(PinHornRoutes.CREATE_PIN)
                                },
                                onOpenEditProfile = { showEditProfileDialog = true },
                                onPinClick = { pin ->
                                    navController.navigate(PinHornRoutes.pinDetail(pin.id))
                                },
                                onSavedPinClick = { saved ->
                                    navController.navigate(PinHornRoutes.pinDetail(saved.pinId))
                                },
                                onRemoveSavedPin = viewModel::removeSavedPin
                            )
                        }

                        composable(PinHornRoutes.CREATE_PIN) {
                            CreatePinScreen(
                                isBusy = isBusy,
                                authorName = userProfile?.displayName ?: user.displayName ?: "Kreator",
                                authorPhotoUrl = userProfile?.photoUrl ?: user.photoUrl?.toString(),
                                onBack = { navController.popBackStack() },
                                onUploadPin = { uri, title, desc, cat, tags, sensitive, adult18 ->
                                    viewModel.uploadPin(
                                        context = context,
                                        imageUri = uri,
                                        title = title,
                                        description = desc,
                                        category = cat,
                                        tagsRaw = tags,
                                        sensitive = sensitive,
                                        adult18Plus = adult18,
                                        authorName = userProfile?.displayName ?: user.displayName ?: "Kreator",
                                        authorPhotoUrl = userProfile?.photoUrl ?: user.photoUrl?.toString(),
                                        onSuccess = { navController.popBackStack() }
                                    )
                                }
                            )
                        }

                        composable(
                            route = PinHornRoutes.PIN_DETAIL,
                            arguments = listOf(navArgument("pinId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val pinId = backStackEntry.arguments?.getString("pinId") ?: ""
                            val pin = remember(pinId, activePins, myCreatedPins) {
                                activePins.firstOrNull { it.id == pinId }
                                    ?: myCreatedPins.firstOrNull { it.id == pinId }
                            }
                            if (pin == null) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Text(
                                            text = "Pin tidak tersedia atau sedang dalam karantina moderasi.",
                                            style = MaterialTheme.typography.bodyLarge
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = PinRed,
                                            modifier = Modifier.clickable { navController.popBackStack() }
                                        ) {
                                            Text(
                                                text = "Kembali ke Beranda",
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                                            )
                                        }
                                    }
                                }
                            } else {
                                val allow18 = userProfile?.allowAdult18Plus ?: false
                                val related = remember(pin.id, activePins, allow18) {
                                    activePins
                                        .filter { it.id != pin.id && (allow18 || !it.adult18Plus) }
                                        .sortedByDescending { it.category == pin.category }
                                        .take(6)
                                }
                                PinDetailScreen(
                                    pin = pin,
                                    relatedPins = related,
                                    boards = boards,
                                    savedPinIds = savedPinIds,
                                    userProfile = userProfile,
                                    onBack = { navController.popBackStack() },
                                    onPinClick = { nextPin ->
                                        navController.navigate(PinHornRoutes.pinDetail(nextPin.id))
                                    },
                                    onTagClick = { tag ->
                                        viewModel.updateSearchQuery(tag)
                                        navigateTopTab(PinHornRoutes.EXPLORE)
                                    },
                                    onSaveToBoard = viewModel::savePinToBoard,
                                    onOpenCreateBoard = { showCreateBoardDialog = true },
                                    onReportSubmit = { targetPin, reason, details ->
                                        viewModel.reportAndQuarantinePin(
                                            pin = targetPin,
                                            reason = reason,
                                            details = details,
                                            onReported = { navController.popBackStack() }
                                        )
                                    },
                                    onRequestDisableSafeMode = {
                                        showSafeModeDisableDialog = true
                                    }
                                )
                            }
                        }

                        composable(PinHornRoutes.SETTINGS) {
                            SettingsScreen(
                                userProfile = userProfile,
                                isDeveloperAdmin = isDeveloperAdmin,
                                onBack = { navController.popBackStack() },
                                onToggleSafeModeRequest = { targetOn ->
                                    if (targetOn) {
                                        viewModel.setSafeMode(true)
                                    } else {
                                        showSafeModeDisableDialog = true
                                    }
                                },
                                onToggleAdult18PlusRequest = { targetOn ->
                                    if (!targetOn) {
                                        viewModel.setAdult18Plus(enabled = false)
                                    } else {
                                        showAdult18PlusVerifyDialog = true
                                    }
                                },
                                onThemeModeChange = viewModel::setDarkThemeMode,
                                onOpenDeveloperPanel = {
                                    navController.navigate(PinHornRoutes.DEVELOPER_PANEL)
                                },
                                onSignOut = {
                                    signOutUser(
                                        credentialManager = credentialManager,
                                        scope = scope
                                    )
                                }
                            )
                        }

                        composable(PinHornRoutes.DEVELOPER_PANEL) {
                            DeveloperPanelScreen(
                                isDeveloperAdmin = isDeveloperAdmin,
                                currentUserEmail = user.email ?: "",
                                userProfile = userProfile,
                                reportsState = adminReportsUi,
                                logsState = adminLogsUi,
                                allPinsState = adminAllPinsUi,
                                isBusy = isBusy,
                                onBack = { navController.popBackStack() },
                                onToggleDevNotifications = viewModel::setDevModerationAlerts,
                                onRestorePin = viewModel::restorePin,
                                onDeletePinPermanently = viewModel::deletePinPermanently,
                                onMarkLogRead = viewModel::markLogAsRead
                            )
                        }
                    }
                }
            }

            // Pinterest "+" Create Modal Bottom Sheet
            if (showCreateChooserSheet) {
                ModalBottomSheet(onDismissRequest = { showCreateChooserSheet = false }) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp)
                            .navigationBarsPadding()
                            .padding(bottom = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        Text(
                            text = "Mulai berkreasi sekarang",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(28.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .testTag("chooser_create_pin")
                                    .clickable {
                                        showCreateChooserSheet = false
                                        navController.navigate(PinHornRoutes.CREATE_PIN)
                                    }
                                    .padding(10.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.size(64.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Outlined.AddPhotoAlternate,
                                            contentDescription = "Buat Pin",
                                            tint = PinRed,
                                            modifier = Modifier.size(30.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("Pin", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .testTag("chooser_create_board")
                                    .clickable {
                                        showCreateChooserSheet = false
                                        showCreateBoardDialog = true
                                    }
                                    .padding(10.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.size(64.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Outlined.DashboardCustomize,
                                            contentDescription = "Buat Papan",
                                            modifier = Modifier.size(30.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("Papan", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Classic Pinterest "..." Pin Quick Action Sheet
            val actionPin = quickActionPin
            if (actionPin != null) {
                ModalBottomSheet(onDismissRequest = { quickActionPin = null }) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .navigationBarsPadding()
                            .padding(bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = actionPin.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    quickActionPin = null
                                    quickSavePin = actionPin
                                }
                                .padding(horizontal = 12.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Icon(Icons.Outlined.BookmarkAdd, contentDescription = null)
                            Text("Simpan ke Papan", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    quickActionPin = null
                                    quickReportPin = actionPin
                                }
                                .padding(horizontal = 12.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Icon(Icons.Outlined.Flag, contentDescription = null, tint = PinRed)
                            Text("Laporkan Pin", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, color = PinRed)
                        }
                    }
                }
            }

            val saveTarget = quickSavePin
            if (saveTarget != null) {
                SaveToBoardBottomSheet(
                    pin = saveTarget,
                    boards = boards,
                    onDismiss = { quickSavePin = null },
                    onSelectBoard = { board ->
                        quickSavePin = null
                        viewModel.savePinToBoard(saveTarget, board)
                    },
                    onCreateBoardClick = {
                        quickSavePin = null
                        showCreateBoardDialog = true
                    }
                )
            }

            val reportTarget = quickReportPin
            if (reportTarget != null) {
                ReportPinBottomSheet(
                    pin = reportTarget,
                    onDismiss = { quickReportPin = null },
                    onSubmit = { reason, details ->
                        quickReportPin = null
                        viewModel.reportAndQuarantinePin(reportTarget, reason, details)
                    }
                )
            }

            if (showCreateBoardDialog) {
                CreateBoardDialog(
                    onDismiss = { showCreateBoardDialog = false },
                    onCreate = { title, desc, secret ->
                        showCreateBoardDialog = false
                        viewModel.createBoard(title, desc, secret)
                    }
                )
            }

            if (showEditProfileDialog) {
                EditProfileDialog(
                    initialName = userProfile?.displayName ?: user.displayName ?: "",
                    initialBio = userProfile?.bio ?: "",
                    onDismiss = { showEditProfileDialog = false },
                    onSave = { name, bio ->
                        showEditProfileDialog = false
                        viewModel.updateProfileInfo(name, bio)
                    }
                )
            }

            if (showSafeModeDisableDialog) {
                SafeModeDisableDialog(
                    userEmail = user.email ?: "",
                    onDismiss = { showSafeModeDisableDialog = false },
                    onVerifiedAndConfirmed = {
                        showSafeModeDisableDialog = false
                        viewModel.setSafeMode(false)
                    }
                )
            }

            if (showAdult18PlusVerifyDialog) {
                Adult18PlusVerifyDialog(
                    userEmail = user.email ?: "",
                    onDismiss = { showAdult18PlusVerifyDialog = false },
                    onVerifiedAndEnabled = {
                        showAdult18PlusVerifyDialog = false
                        viewModel.setAdult18Plus(enabled = true, verifiedNow = true)
                    }
                )
            }
        }
    }
}
