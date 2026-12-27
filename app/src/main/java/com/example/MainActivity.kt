package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.firebase.AureonRepository
import com.example.data.firebase.attemptAutoSignIn
import com.example.data.firebase.authStateFlow
import com.example.data.model.DecorationSetup
import com.example.data.model.Product
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.ContactScreen
import com.example.ui.screens.CustomSetupBuilderScreen
import com.example.ui.screens.EnquiriesScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.SetupDetailScreen
import com.example.ui.screens.SetupsScreen
import com.example.ui.theme.AureonTheme
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldLight
import com.example.ui.theme.NeutralGrey
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianCharcoal
import com.example.ui.theme.StatusDangerBg
import com.example.ui.theme.WarmIvory
import com.example.ui.viewmodel.AureonViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

enum class MainTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    HOME("Home", Icons.Filled.Home, Icons.Outlined.Home),
    EXPLORE("Explore", Icons.Filled.GridView, Icons.Outlined.GridView),
    SETUPS("Setups", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome),
    ENQUIRIES("Enquiries", Icons.Filled.ReceiptLong, Icons.Outlined.ReceiptLong),
    CONTACT("Contact", Icons.Filled.Call, Icons.Outlined.Call)
}

sealed interface SubRoute {
    data object None : SubRoute
    data class ProductDetail(val product: Product) : SubRoute
    data class SetupDetail(val setup: DecorationSetup) : SubRoute
    data object CustomBuilder : SubRoute
    data object AdminDashboard : SubRoute
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AureonTheme {
                AureonRootApp()
            }
        }
    }
}

@Composable
private fun AureonRootApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: AureonViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                AureonViewModel(AureonRepository(app))
            }
        }
    )

    val auth = remember { Firebase.auth }
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {},
            onUnauthenticated = {},
            scope = scope
        )
    }

    LaunchedEffect(currentUser?.uid) {
        viewModel.onAuthChanged(currentUser)
    }

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val products by viewModel.products.collectAsStateWithLifecycle()
    val publishedProducts = remember(products) { products.filter { it.readyForCustomerListing } }
    val setups by viewModel.setups.collectAsStateWithLifecycle()
    val setupMaterials by viewModel.setupMaterials.collectAsStateWithLifecycle()
    val filter by viewModel.exploreFilter.collectAsStateWithLifecycle()
    val customSelection by viewModel.customSelection.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val userEnquiries by viewModel.userEnquiries.collectAsStateWithLifecycle()
    val userBookings by viewModel.userBookings.collectAsStateWithLifecycle()
    val userQuotations by viewModel.userQuotations.collectAsStateWithLifecycle()

    val adminCategories by viewModel.adminCategories.collectAsStateWithLifecycle()
    val adminProducts by viewModel.adminProducts.collectAsStateWithLifecycle()
    val adminSetups by viewModel.adminSetups.collectAsStateWithLifecycle()
    val adminSetupMaterials by viewModel.adminSetupMaterials.collectAsStateWithLifecycle()
    val adminEnquiries by viewModel.adminEnquiries.collectAsStateWithLifecycle()
    val adminBookings by viewModel.adminBookings.collectAsStateWithLifecycle()
    val adminQuotations by viewModel.adminQuotations.collectAsStateWithLifecycle()
    val adminCustomers by viewModel.adminCustomers.collectAsStateWithLifecycle()
    val inventoryLogs by viewModel.inventoryLogs.collectAsStateWithLifecycle()
    val selectedEnquiryNotes by viewModel.selectedEnquiryNotes.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(MainTab.HOME) }
    var subRoute by remember { mutableStateOf<SubRoute>(SubRoute.None) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.feedback.collect { fb ->
            snackbarHostState.showSnackbar(
                message = fb.message,
                duration = SnackbarDuration.Short
            )
        }
    }

    val showChrome = subRoute == SubRoute.None

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 840.dp

        Scaffold(
            containerColor = ObsidianBlack,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = ObsidianCharcoal,
                        contentColor = WarmIvory,
                        actionColor = ChampagneGoldLight
                    )
                }
            },
            bottomBar = {
                if (showChrome && !isExpanded) {
                    NavigationBar(
                        containerColor = ObsidianCharcoal,
                        contentColor = WarmIvory,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab; subRoute = SubRoute.None },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ObsidianBlack,
                                    selectedTextColor = ChampagneGoldLight,
                                    indicatorColor = ChampagneGold,
                                    unselectedIconColor = NeutralGrey,
                                    unselectedTextColor = NeutralGrey
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showChrome && isExpanded) {
                    NavigationRail(
                        containerColor = ObsidianCharcoal,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab; subRoute = SubRoute.None },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (val active = subRoute) {
                        is SubRoute.ProductDetail -> {
                            val latest = products.firstOrNull { it.id == active.product.id } ?: active.product
                            ProductDetailScreen(
                                product = latest,
                                settings = settings,
                                isSignedIn = currentUser != null,
                                isSaved = latest.id in (userProfile?.savedProductIds ?: emptyList()),
                                defaultCustomerName = currentUser?.displayName.orEmpty(),
                                onBack = { subRoute = SubRoute.None },
                                onToggleSave = { viewModel.toggleSavedProduct(latest.id) },
                                onSubmitEnquiry = { enq, cb -> viewModel.submitEnquiry(enq, cb) },
                                onAuthError = { viewModel.notifyMessage(it, true) },
                                onAddToCustomBuilder = {
                                    viewModel.addOrIncrementCustomProduct(it)
                                    subRoute = SubRoute.CustomBuilder
                                }
                            )
                        }
                        is SubRoute.SetupDetail -> {
                            val latest = setups.firstOrNull { it.id == active.setup.id } ?: active.setup
                            SetupDetailScreen(
                                setup = latest,
                                materials = setupMaterials,
                                products = products,
                                settings = settings,
                                isSignedIn = currentUser != null,
                                isSaved = latest.id in (userProfile?.savedSetupIds ?: emptyList()),
                                defaultCustomerName = currentUser?.displayName.orEmpty(),
                                onBack = { subRoute = SubRoute.None },
                                onToggleSave = { viewModel.toggleSavedSetup(latest.id) },
                                onSubmitEnquiry = { enq, cb -> viewModel.submitEnquiry(enq, cb) },
                                onAuthError = { viewModel.notifyMessage(it, true) }
                            )
                        }
                        SubRoute.CustomBuilder -> {
                            CustomSetupBuilderScreen(
                                products = publishedProducts,
                                selection = customSelection,
                                settings = settings,
                                isSignedIn = currentUser != null,
                                defaultCustomerName = currentUser?.displayName.orEmpty(),
                                onBack = { subRoute = SubRoute.None },
                                onAddProduct = viewModel::addOrIncrementCustomProduct,
                                onUpdateQuantity = viewModel::updateCustomQuantity,
                                onClearSelection = viewModel::clearCustomSelection,
                                onSubmitEnquiry = { enq, cb -> viewModel.submitEnquiry(enq, cb) },
                                onAuthError = { viewModel.notifyMessage(it, true) }
                            )
                        }
                        SubRoute.AdminDashboard -> {
                            AdminDashboardScreen(
                                isAdmin = isAdmin,
                                settings = settings,
                                categories = adminCategories,
                                products = adminProducts,
                                setups = adminSetups,
                                setupMaterials = adminSetupMaterials,
                                enquiries = adminEnquiries,
                                bookings = adminBookings,
                                quotations = adminQuotations,
                                customers = adminCustomers,
                                inventoryLogs = inventoryLogs,
                                selectedEnquiryNotes = selectedEnquiryNotes,
                                onObserveNotes = viewModel::observeNotesForEnquiry,
                                onBack = { subRoute = SubRoute.None },
                                onSeedDefaultCategories = viewModel::seedDefaultCategories,
                                onSeedInitialInventory = viewModel::seedInitialRealInventory,
                                onLoadDemoData = viewModel::loadDemoData,
                                onClearDemoData = viewModel::clearDemoData,
                                onSaveCategory = viewModel::saveCategory,
                                onSaveProduct = { viewModel.saveProduct(it) },
                                onDeleteProduct = viewModel::deleteProduct,
                                onAdjustInventory = viewModel::adjustInventory,
                                onSaveSetup = { viewModel.saveSetup(it) },
                                onDeleteSetup = viewModel::deleteSetup,
                                onAddSetupMaterial = viewModel::addSetupMaterial,
                                onDeleteSetupMaterial = viewModel::deleteSetupMaterial,
                                onUpdateEnquiryStatus = viewModel::updateEnquiryStatus,
                                onAddAdminNote = viewModel::addAdminNote,
                                onConfirmBooking = viewModel::confirmBooking,
                                onUpdateBookingStatus = viewModel::updateBookingStatus,
                                onSaveQuotation = { viewModel.saveQuotation(it) },
                                onSaveSettings = viewModel::saveSettings,
                                onMessage = viewModel::notifyMessage
                            )
                        }
                        SubRoute.None -> {
                            when (currentTab) {
                                MainTab.HOME -> HomeScreen(
                                    settings = settings,
                                    categories = categories,
                                    products = publishedProducts,
                                    setups = setups,
                                    onExploreCollection = { catId ->
                                        viewModel.updateFilter { it.copy(selectedCategoryId = catId) }
                                        currentTab = MainTab.EXPLORE
                                    },
                                    onExploreSetups = { currentTab = MainTab.SETUPS },
                                    onOpenProduct = { subRoute = SubRoute.ProductDetail(it) },
                                    onOpenSetup = { subRoute = SubRoute.SetupDetail(it) },
                                    onOpenCustomBuilder = { subRoute = SubRoute.CustomBuilder },
                                    onOpenAdmin = { subRoute = SubRoute.AdminDashboard },
                                    isAdmin = isAdmin
                                )
                                MainTab.EXPLORE -> ExploreScreen(
                                    categories = categories,
                                    products = publishedProducts,
                                    filter = filter,
                                    onUpdateFilter = viewModel::updateFilter,
                                    onClearFilters = viewModel::clearFilters,
                                    onOpenProduct = { subRoute = SubRoute.ProductDetail(it) },
                                    onOpenCustomBuilder = { subRoute = SubRoute.CustomBuilder },
                                    isAdmin = isAdmin,
                                    draftCount = adminProducts.count { !it.readyForCustomerListing },
                                    onOpenAdmin = { subRoute = SubRoute.AdminDashboard }
                                )
                                MainTab.SETUPS -> SetupsScreen(
                                    setups = setups,
                                    onOpenSetup = { subRoute = SubRoute.SetupDetail(it) },
                                    onOpenCustomBuilder = { subRoute = SubRoute.CustomBuilder }
                                )
                                MainTab.ENQUIRIES -> EnquiriesScreen(
                                    isSignedIn = currentUser != null,
                                    userDisplayName = currentUser?.displayName.orEmpty(),
                                    userEmail = currentUser?.email.orEmpty(),
                                    profile = userProfile,
                                    enquiries = userEnquiries,
                                    bookings = userBookings,
                                    quotations = userQuotations,
                                    products = products,
                                    setups = setups,
                                    settings = settings,
                                    onCancelEnquiry = viewModel::cancelOwnEnquiry,
                                    onOpenProduct = { subRoute = SubRoute.ProductDetail(it) },
                                    onOpenSetup = { subRoute = SubRoute.SetupDetail(it) },
                                    onExploreCollection = { currentTab = MainTab.EXPLORE },
                                    onAuthError = { viewModel.notifyMessage(it, true) },
                                    onMessage = viewModel::notifyMessage
                                )
                                MainTab.CONTACT -> ContactScreen(
                                    settings = settings,
                                    isSignedIn = currentUser != null,
                                    isAdmin = isAdmin,
                                    onOpenAdmin = { subRoute = SubRoute.AdminDashboard },
                                    onAuthError = { viewModel.notifyMessage(it, true) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
