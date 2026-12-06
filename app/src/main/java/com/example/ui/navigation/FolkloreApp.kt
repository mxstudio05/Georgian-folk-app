package com.example.ui.navigation

import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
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
import com.example.data.FolkloreRepository
import com.example.data.SubmissionType
import com.example.data.UiState
import com.example.data.performSafeSignOut
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ChoreographerDetailScreen
import com.example.ui.screens.EnsembleDetailScreen
import com.example.ui.screens.EnsemblesCatalogScreen
import com.example.ui.screens.EventDetailScreen
import com.example.ui.screens.EventsScreen
import com.example.ui.screens.ExploreCatalogsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MediaGalleryScreen
import com.example.ui.screens.OrganizationDetailScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RegionDetailScreen
import com.example.ui.screens.SubmissionFormScreen
import com.example.ui.theme.FolkloreGeorgiaTheme
import com.example.ui.theme.GeorgianGold
import com.example.viewmodel.FolkloreViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

private data class TopLevelDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val topLevelDestinations = listOf(
    TopLevelDestination("home", "მთავარი", Icons.Filled.Home, Icons.Outlined.Home),
    TopLevelDestination("catalog", "ანსამბლები", Icons.Filled.Groups, Icons.Outlined.Groups),
    TopLevelDestination("explore/0", "კატალოგი", Icons.Filled.Explore, Icons.Outlined.Explore),
    TopLevelDestination("events", "კალენდარი", Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth),
    TopLevelDestination("media", "მედია", Icons.Filled.PhotoLibrary, Icons.Outlined.PhotoLibrary),
    TopLevelDestination("profile", "პროფილი", Icons.Filled.Person, Icons.Outlined.Person)
)

@Composable
fun FolkloreRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null || user.uid.isBlank()) {
        FolkloreGeorgiaTheme(darkTheme = true) {
            AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
        }
    } else {
        val uid = user.uid
        key(uid) {
            val appContext = LocalContext.current.applicationContext
            val vm: FolkloreViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        FolkloreViewModel(
                            repository = FolkloreRepository(appContext),
                            currentUserId = uid
                        )
                    }
                }
            )
            val darkTheme by vm.darkTheme.collectAsStateWithLifecycle()
            FolkloreGeorgiaTheme(darkTheme = darkTheme) {
                AuthenticatedAppShell(viewModel = vm)
            }
        }
    }
}

@Composable
private fun AuthenticatedAppShell(viewModel: FolkloreViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val snackbarMsg by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    LaunchedEffect(snackbarMsg) {
        if (snackbarMsg != null) {
            snackbarHostState.showSnackbar(snackbarMsg!!)
            viewModel.clearSnackbar()
        }
    }

    val darkTheme by viewModel.darkTheme.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val activeRole by viewModel.activeRole.collectAsStateWithLifecycle()
    val profile by viewModel.userProfile.collectAsStateWithLifecycle()
    val settings by viewModel.homeSettings.collectAsStateWithLifecycle()
    val regionsState by viewModel.regionsState.collectAsStateWithLifecycle()
    val categoriesState by viewModel.categoriesState.collectAsStateWithLifecycle()
    val ensemblesState by viewModel.ensemblesState.collectAsStateWithLifecycle()
    val publishedEnsembles by viewModel.publishedEnsembles.collectAsStateWithLifecycle()
    val filteredEnsembles by viewModel.filteredEnsembles.collectAsStateWithLifecycle()
    val catalogFilter by viewModel.catalogFilter.collectAsStateWithLifecycle()
    val globalQuery by viewModel.globalSearchQuery.collectAsStateWithLifecycle()
    val choreographersState by viewModel.choreographersState.collectAsStateWithLifecycle()
    val organizationsState by viewModel.organizationsState.collectAsStateWithLifecycle()
    val eventsState by viewModel.eventsState.collectAsStateWithLifecycle()
    val mediaState by viewModel.mediaItemsState.collectAsStateWithLifecycle()
    val newsState by viewModel.newsState.collectAsStateWithLifecycle()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()
    val ownSubmissions by viewModel.ownSubmissions.collectAsStateWithLifecycle()

    val adminSubmissions by viewModel.adminSubmissions.collectAsStateWithLifecycle()
    val adminUsers by viewModel.adminUsers.collectAsStateWithLifecycle()
    val adminRoles by viewModel.adminRoleAssignments.collectAsStateWithLifecycle()
    val adminLogs by viewModel.adminAuditLogs.collectAsStateWithLifecycle()

    val allRegions = (regionsState as? UiState.Success)?.data.orEmpty()
    val activeRegions = remember(allRegions) { allRegions.filter { it.active } }
    val allCategories = (categoriesState as? UiState.Success)?.data.orEmpty()
    val activeCategories = remember(allCategories) { allCategories.filter { it.active } }
    val allEnsembles = (ensemblesState as? UiState.Success)?.data.orEmpty()
    val allChoreographers = (choreographersState as? UiState.Success)?.data.orEmpty()
    val pubChoreographers = remember(allChoreographers) { allChoreographers.filter { it.publicationStatus == "published" } }
    val allOrganizations = (organizationsState as? UiState.Success)?.data.orEmpty()
    val pubOrganizations = remember(allOrganizations) { allOrganizations.filter { it.publicationStatus == "published" } }
    val allEvents = (eventsState as? UiState.Success)?.data.orEmpty()
    val pubEvents = remember(allEvents) { allEvents.filter { it.publicationStatus == "published" } }
    val allMedia = (mediaState as? UiState.Success)?.data.orEmpty()
    val pubMedia = remember(allMedia) { allMedia.filter { it.publicationStatus == "published" } }
    val allNews = (newsState as? UiState.Success)?.data.orEmpty()
    val pubNews = remember(allNews) { allNews.filter { it.publicationStatus == "published" } }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val isTopLevel = currentRoute in setOf("home", "catalog", "explore/{tab}", "events", "media", "profile")

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = false
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useRail && isTopLevel) {
                NavigationRail(
                    modifier = Modifier.fillMaxHeight().safeDrawingPadding(),
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    topLevelDestinations.forEach { dest ->
                        val selected = currentRoute == dest.route ||
                            (dest.route.startsWith("explore") && currentRoute == "explore/{tab}")
                        NavigationRailItem(
                            selected = selected,
                            onClick = { navigateTopLevel(dest.route) },
                            icon = { Icon(if (selected) dest.selectedIcon else dest.unselectedIcon, dest.label) },
                            label = { Text(dest.label, style = MaterialTheme.typography.labelSmall, maxLines = 1) }
                        )
                    }
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f).fillMaxSize(),
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (!useRail && isTopLevel) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            tonalElevation = 6.dp
                        ) {
                            topLevelDestinations.forEach { dest ->
                                val selected = currentRoute == dest.route ||
                                    (dest.route.startsWith("explore") && currentRoute == "explore/{tab}")
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(dest.route) },
                                    modifier = Modifier.testTag("nav_${dest.route.substringBefore("/")}"),
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            dest.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = GeorgianGold,
                                        selectedTextColor = GeorgianGold,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                    )
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Box(modifier = Modifier.fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = "home"
                    ) {
                        composable("home") {
                            HomeScreen(
                                settings = settings,
                                activeRole = activeRole,
                                ensembles = publishedEnsembles,
                                regions = activeRegions,
                                categories = activeCategories,
                                choreographers = pubChoreographers,
                                organizations = pubOrganizations,
                                events = pubEvents,
                                mediaItems = pubMedia,
                                newsArticles = pubNews,
                                favoriteIds = favoriteIds,
                                searchQuery = globalQuery,
                                onSearchQueryChange = viewModel::setGlobalSearchQuery,
                                onSubmitSearch = { q ->
                                    viewModel.applyQuickCatalogFilter(query = q)
                                    navigateTopLevel("catalog")
                                },
                                onOpenCatalog = {
                                    viewModel.applyQuickCatalogFilter()
                                    navigateTopLevel("catalog")
                                },
                                onOpenEnsemble = { id -> navController.navigate("ensemble/$id") },
                                onToggleFavorite = viewModel::toggleFavorite,
                                onOpenRegions = { navigateTopLevel("explore/0") },
                                onOpenRegion = { id -> navController.navigate("region/$id") },
                                onSelectCategory = { catId ->
                                    viewModel.applyQuickCatalogFilter(categoryId = catId)
                                    navigateTopLevel("catalog")
                                },
                                onOpenEvents = { navigateTopLevel("events") },
                                onOpenEvent = { id -> navController.navigate("event/$id") },
                                onOpenChoreographers = { navigateTopLevel("explore/1") },
                                onOpenChoreographer = { id -> navController.navigate("choreographer/$id") },
                                onOpenOrganizations = { navigateTopLevel("explore/2") },
                                onOpenOrganization = { id -> navController.navigate("organization/$id") },
                                onOpenMedia = { navigateTopLevel("media") },
                                onOpenAddEnsemble = { navController.navigate("submit/new_ensemble") },
                                onOpenAdmin = { navController.navigate("admin") },
                                onSeedDemoCatalog = viewModel::seedDemoCatalog,
                                contentPadding = innerPadding
                            )
                        }

                        composable("catalog") {
                            EnsemblesCatalogScreen(
                                ensembles = filteredEnsembles,
                                regions = activeRegions,
                                categories = activeCategories,
                                filterState = catalogFilter,
                                favoriteIds = favoriteIds,
                                onUpdateFilter = viewModel::updateCatalogFilter,
                                onLoadMore = viewModel::loadMoreCatalogItems,
                                onOpenEnsemble = { id -> navController.navigate("ensemble/$id") },
                                onToggleFavorite = viewModel::toggleFavorite,
                                onOpenAddEnsemble = { navController.navigate("submit/new_ensemble") },
                                contentPadding = innerPadding
                            )
                        }

                        composable(
                            route = "explore/{tab}",
                            arguments = listOf(navArgument("tab") { type = NavType.IntType; defaultValue = 0 })
                        ) { entry ->
                            val tab = entry.arguments?.getInt("tab") ?: 0
                            ExploreCatalogsScreen(
                                initialTab = tab,
                                regions = activeRegions,
                                ensembles = publishedEnsembles,
                                choreographers = pubChoreographers,
                                organizations = pubOrganizations,
                                onOpenRegion = { id -> navController.navigate("region/$id") },
                                onOpenChoreographer = { id -> navController.navigate("choreographer/$id") },
                                onOpenOrganization = { id -> navController.navigate("organization/$id") },
                                contentPadding = innerPadding
                            )
                        }

                        composable("events") {
                            EventsScreen(
                                events = pubEvents,
                                regions = activeRegions,
                                onOpenEvent = { id -> navController.navigate("event/$id") },
                                contentPadding = innerPadding
                            )
                        }

                        composable("media") {
                            MediaGalleryScreen(
                                mediaItems = pubMedia,
                                contentPadding = innerPadding
                            )
                        }

                        composable("profile") {
                            ProfileScreen(
                                profile = profile,
                                activeRole = activeRole,
                                darkTheme = darkTheme,
                                favorites = favorites,
                                ownSubmissions = ownSubmissions,
                                onToggleTheme = viewModel::toggleTheme,
                                onUpdateProfile = viewModel::updateProfile,
                                onOpenEnsemble = { id -> navController.navigate("ensemble/$id") },
                                onOpenAddEnsemble = { navController.navigate("submit/new_ensemble") },
                                onOpenContactAdmin = { navController.navigate("submit/message") },
                                onDeletePendingSubmission = viewModel::deleteSubmission,
                                onOpenAdminPanel = { navController.navigate("admin") },
                                onSignOut = {
                                    performSafeSignOut(
                                        credentialManager = credentialManager,
                                        scope = scope
                                    )
                                },
                                contentPadding = innerPadding
                            )
                        }

                        composable("ensemble/{id}") { entry ->
                            val id = entry.arguments?.getString("id").orEmpty()
                            val ensemble = allEnsembles.firstOrNull { it.id == id }
                            val related = pubEvents.filter { evt ->
                                ensemble != null && evt.participatingEnsembles.any {
                                    it.contains(ensemble.name, ignoreCase = true) || ensemble.name.contains(it, ignoreCase = true)
                                }
                            }
                            EnsembleDetailScreen(
                                ensemble = ensemble,
                                relatedEvents = related,
                                isFavorite = id in favoriteIds,
                                onBack = { navController.popBackStack() },
                                onToggleFavorite = viewModel::toggleFavorite,
                                onRequestCorrection = { ens ->
                                    val encoded = Uri.encode(ens.name)
                                    navController.navigate("submit/correction?prefill=$encoded")
                                },
                                onOpenEvent = { evtId -> navController.navigate("event/$evtId") }
                            )
                        }

                        composable("region/{id}") { entry ->
                            val id = entry.arguments?.getString("id").orEmpty()
                            RegionDetailScreen(
                                region = allRegions.firstOrNull { it.id == id },
                                ensembles = publishedEnsembles,
                                favoriteIds = favoriteIds,
                                onBack = { navController.popBackStack() },
                                onOpenEnsemble = { ensId -> navController.navigate("ensemble/$ensId") },
                                onToggleFavorite = viewModel::toggleFavorite
                            )
                        }

                        composable("choreographer/{id}") { entry ->
                            val id = entry.arguments?.getString("id").orEmpty()
                            ChoreographerDetailScreen(
                                person = allChoreographers.firstOrNull { it.id == id },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable("organization/{id}") { entry ->
                            val id = entry.arguments?.getString("id").orEmpty()
                            OrganizationDetailScreen(
                                org = allOrganizations.firstOrNull { it.id == id },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable("event/{id}") { entry ->
                            val id = entry.arguments?.getString("id").orEmpty()
                            EventDetailScreen(
                                event = allEvents.firstOrNull { it.id == id },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(
                            route = "submit/{type}?prefill={prefill}",
                            arguments = listOf(
                                navArgument("type") { type = NavType.StringType; defaultValue = "new_ensemble" },
                                navArgument("prefill") { type = NavType.StringType; defaultValue = "" }
                            )
                        ) { entry ->
                            val sType = SubmissionType.fromKey(entry.arguments?.getString("type"))
                            val prefill = entry.arguments?.getString("prefill").orEmpty()
                            SubmissionFormScreen(
                                initialType = sType,
                                prefillEnsembleName = prefill,
                                regions = activeRegions,
                                categories = activeCategories,
                                isBusy = isBusy,
                                onBack = { navController.popBackStack() },
                                onSubmit = viewModel::submitRequest
                            )
                        }

                        composable("admin") {
                            AdminPanelScreen(
                                activeRole = activeRole,
                                settings = settings,
                                ensembles = allEnsembles,
                                submissions = adminSubmissions,
                                users = adminUsers,
                                roleAssignments = adminRoles,
                                choreographers = allChoreographers,
                                organizations = allOrganizations,
                                events = allEvents,
                                mediaItems = allMedia,
                                regions = allRegions,
                                categories = allCategories,
                                newsArticles = allNews,
                                auditLogs = adminLogs,
                                onBack = { navController.popBackStack() },
                                onSeedDemo = viewModel::seedDemoCatalog,
                                onSaveEnsemble = viewModel::saveEnsemble,
                                onDeleteEnsemble = viewModel::deleteEnsemble,
                                onModerateSubmission = viewModel::moderateSubmission,
                                onDeleteSubmission = viewModel::deleteSubmission,
                                onAssignRole = viewModel::assignRole,
                                onSaveChoreographer = viewModel::saveChoreographer,
                                onDeleteChoreographer = viewModel::deleteChoreographer,
                                onSaveOrganization = viewModel::saveOrganization,
                                onDeleteOrganization = viewModel::deleteOrganization,
                                onSaveEvent = viewModel::saveEvent,
                                onDeleteEvent = viewModel::deleteEvent,
                                onSaveMedia = viewModel::saveMediaItem,
                                onDeleteMedia = viewModel::deleteMediaItem,
                                onSaveRegion = viewModel::saveRegion,
                                onDeleteRegion = viewModel::deleteRegion,
                                onSaveCategory = viewModel::saveCategory,
                                onDeleteCategory = viewModel::deleteCategory,
                                onSaveNews = viewModel::saveNewsArticle,
                                onDeleteNews = viewModel::deleteNewsArticle,
                                onSaveSettings = viewModel::saveHomeSettings
                            )
                        }
                    }
                }
            }
        }
    }
}
