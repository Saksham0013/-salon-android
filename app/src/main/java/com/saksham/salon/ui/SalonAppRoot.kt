package com.saksham.salon.ui

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Collections
import androidx.compose.material.icons.outlined.ContentCut
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Mail
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.saksham.salon.core.util.ExternalIntents
import com.saksham.salon.ui.components.OfflineBanner
import com.saksham.salon.ui.components.SalonTopBrandMark
import com.saksham.salon.ui.components.WhatsAppFloatingButton
import com.saksham.salon.ui.navigation.SalonDestination
import com.saksham.salon.ui.screens.AboutScreen
import com.saksham.salon.ui.screens.BookingScreen
import com.saksham.salon.ui.screens.ContactScreen
import com.saksham.salon.ui.screens.GalleryScreen
import com.saksham.salon.ui.screens.HomeScreen
import com.saksham.salon.ui.screens.ServicesScreen
import com.saksham.salon.ui.theme.Champagne
import com.saksham.salon.ui.theme.ChampagneMuted
import com.saksham.salon.ui.theme.Clay
import com.saksham.salon.ui.theme.Ink
import com.saksham.salon.ui.theme.Linen
import com.saksham.salon.ui.theme.OutlineWarm
import com.saksham.salon.ui.theme.Pearl
import com.saksham.salon.ui.viewmodel.BookingViewModel
import com.saksham.salon.ui.viewmodel.ContactViewModel
import com.saksham.salon.ui.viewmodel.MainViewModel

private data class NavTab(
    val label: String,
    val destination: SalonDestination,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val primaryTabs = listOf(
    NavTab("Home", SalonDestination.Home, Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    NavTab("Services", SalonDestination.Services, Icons.Filled.ContentCut, Icons.Outlined.ContentCut, "nav_services"),
    NavTab("Gallery", SalonDestination.Gallery, Icons.Filled.Collections, Icons.Outlined.Collections, "nav_gallery"),
    NavTab("Book", SalonDestination.Booking(), Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth, "nav_book"),
    NavTab("Contact", SalonDestination.Contact, Icons.Filled.Mail, Icons.Outlined.Mail, "nav_contact")
)

@Composable
fun SalonAppRoot(
    deepLinkUri: Uri? = null,
    onDeepLinkConsumed: () -> Unit = {},
    mainViewModel: MainViewModel = hiltViewModel()
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDest = backStackEntry?.destination
    val isOnline by mainViewModel.isOnline.collectAsStateWithLifecycle()
    val healthState by mainViewModel.healthState.collectAsStateWithLifecycle()
    val prefs by mainViewModel.preferences.collectAsStateWithLifecycle()
    val pendingCount by mainViewModel.pendingAppointmentsCount.collectAsStateWithLifecycle()
    val context = LocalContext.current

    fun navigateTopLevel(target: SalonDestination) {
        navController.navigate(target) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = target !is SalonDestination.Booking
        }
    }

    // Deep-link routing for luxesalon://app/* and https://luxe-salon.example.com/*
    LaunchedEffect(deepLinkUri) {
        val uri = deepLinkUri ?: return@LaunchedEffect
        val segment = uri.pathSegments.firstOrNull()?.lowercase()
        val serviceParam = uri.getQueryParameter("service")
        when (segment) {
            "services" -> navigateTopLevel(SalonDestination.Services)
            "about" -> navController.navigate(SalonDestination.About) { launchSingleTop = true }
            "gallery" -> navigateTopLevel(SalonDestination.Gallery)
            "book", "booking" -> navigateTopLevel(SalonDestination.Booking(preselectedService = serviceParam))
            "contact" -> navigateTopLevel(SalonDestination.Contact)
            else -> navigateTopLevel(SalonDestination.Home)
        }
        onDeepLinkConsumed()
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Linen)
    ) {
        val useNavRail = maxWidth >= 840.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useNavRail) {
                NavigationRail(
                    containerColor = Pearl,
                    contentColor = Ink,
                    modifier = Modifier
                        .fillMaxHeight()
                        .windowInsetsPadding(WindowInsets.navigationBars)
                ) {
                    primaryTabs.forEach { tab ->
                        val selected = isTabSelected(currentDest, tab.destination)
                        NavigationRailItem(
                            selected = selected,
                            onClick = { navigateTopLevel(tab.destination) },
                            icon = {
                                TabIconWithBadge(
                                    tab = tab,
                                    selected = selected,
                                    pendingCount = if (tab.destination is SalonDestination.Booking) pendingCount else 0
                                )
                            },
                            label = {
                                Text(tab.label, style = MaterialTheme.typography.labelSmall)
                            },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = Ink,
                                selectedTextColor = Clay,
                                indicatorColor = ChampagneMuted,
                                unselectedIconColor = Ink.copy(alpha = 0.6f),
                                unselectedTextColor = Ink.copy(alpha = 0.6f)
                            ),
                            modifier = Modifier.testTag(tab.testTag)
                        )
                    }
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                containerColor = Linen,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    Surface(
                        color = Pearl.copy(alpha = 0.96f),
                        shadowElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.statusBarsPadding()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(64.dp)
                                    .padding(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                SalonTopBrandMark(
                                    onClick = { navigateTopLevel(SalonDestination.Home) }
                                )
                                IconButton(
                                    onClick = {
                                        navController.navigate(SalonDestination.About) {
                                            launchSingleTop = true
                                        }
                                    },
                                    modifier = Modifier.testTag("topbar_about_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Info,
                                        contentDescription = "About Luxe Salon",
                                        tint = if (currentDest?.hasRoute<SalonDestination.About>() == true) {
                                            Clay
                                        } else {
                                            Ink.copy(alpha = 0.78f)
                                        }
                                    )
                                }
                            }
                            HorizontalDivider(color = OutlineWarm, thickness = 1.dp)
                            OfflineBanner(visible = !isOnline)
                        }
                    }
                },
                bottomBar = {
                    if (!useNavRail) {
                        Surface(
                            color = Pearl,
                            shadowElevation = 6.dp
                        ) {
                            Column {
                                HorizontalDivider(color = OutlineWarm, thickness = 1.dp)
                                NavigationBar(
                                    containerColor = Pearl,
                                    tonalElevation = 0.dp,
                                    windowInsets = WindowInsets.navigationBars
                                ) {
                                    primaryTabs.forEach { tab ->
                                        val selected = isTabSelected(currentDest, tab.destination)
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { navigateTopLevel(tab.destination) },
                                            icon = {
                                                TabIconWithBadge(
                                                    tab = tab,
                                                    selected = selected,
                                                    pendingCount = if (tab.destination is SalonDestination.Booking) pendingCount else 0
                                                )
                                            },
                                            label = {
                                                Text(
                                                    text = tab.label,
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        letterSpacing = 0.5.sp
                                                    ),
                                                    maxLines = 1
                                                )
                                            },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = Ink,
                                                selectedTextColor = Clay,
                                                indicatorColor = ChampagneMuted,
                                                unselectedIconColor = Ink.copy(alpha = 0.58f),
                                                unselectedTextColor = Ink.copy(alpha = 0.58f)
                                            ),
                                            modifier = Modifier.testTag(tab.testTag)
                                        )
                                    }
                                }
                            }
                        }
                    }
                },
                floatingActionButton = {
                    val onGallery = currentDest?.hasRoute<SalonDestination.Gallery>() == true
                    if (!onGallery) {
                        WhatsAppFloatingButton(
                            onClick = { ExternalIntents.openWhatsApp(context) }
                        )
                    }
                }
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = SalonDestination.Home,
                    modifier = Modifier.fillMaxSize()
                ) {
                    composable<SalonDestination.Home> {
                        HomeScreen(
                            onBookClick = { service ->
                                navController.navigate(SalonDestination.Booking(service)) {
                                    launchSingleTop = true
                                }
                            },
                            onExploreServicesClick = { navigateTopLevel(SalonDestination.Services) },
                            onMeetTeamClick = {
                                navController.navigate(SalonDestination.About) { launchSingleTop = true }
                            },
                            contentPadding = innerPadding
                        )
                    }

                    composable<SalonDestination.Services> {
                        ServicesScreen(
                            onBookService = { serviceTitle ->
                                navController.navigate(SalonDestination.Booking(serviceTitle)) {
                                    launchSingleTop = true
                                }
                            },
                            contentPadding = innerPadding
                        )
                    }

                    composable<SalonDestination.About> {
                        AboutScreen(
                            healthState = healthState,
                            onRefreshHealth = mainViewModel::refreshBackendHealth,
                            onBackClick = { navController.popBackStack() },
                            onBookClick = { navigateTopLevel(SalonDestination.Booking()) },
                            contentPadding = innerPadding
                        )
                    }

                    composable<SalonDestination.Gallery> {
                        GalleryScreen(contentPadding = innerPadding)
                    }

                    composable<SalonDestination.Booking> { entry ->
                        val args = entry.toRoute<SalonDestination.Booking>()
                        val bookingViewModel: BookingViewModel = hiltViewModel()
                        BookingScreen(
                            viewModel = bookingViewModel,
                            preselectedService = args.preselectedService,
                            notificationsEnabled = prefs.notificationsEnabled,
                            onToggleNotifications = mainViewModel::setNotificationsEnabled,
                            contentPadding = innerPadding
                        )
                    }

                    composable<SalonDestination.Contact> {
                        val contactViewModel: ContactViewModel = hiltViewModel()
                        ContactScreen(
                            viewModel = contactViewModel,
                            healthState = healthState,
                            onRefreshHealth = mainViewModel::refreshBackendHealth,
                            contentPadding = innerPadding
                        )
                    }
                }
            }
        }
    }
}

private fun isTabSelected(
    currentDest: androidx.navigation.NavDestination?,
    tabDestination: SalonDestination
): Boolean {
    if (currentDest == null) return false
    return when (tabDestination) {
        is SalonDestination.Home -> currentDest.hasRoute<SalonDestination.Home>()
        is SalonDestination.Services -> currentDest.hasRoute<SalonDestination.Services>()
        is SalonDestination.Gallery -> currentDest.hasRoute<SalonDestination.Gallery>()
        is SalonDestination.Booking -> currentDest.hasRoute<SalonDestination.Booking>()
        is SalonDestination.Contact -> currentDest.hasRoute<SalonDestination.Contact>()
        is SalonDestination.About -> currentDest.hasRoute<SalonDestination.About>()
    }
}

@Composable
private fun TabIconWithBadge(
    tab: NavTab,
    selected: Boolean,
    pendingCount: Int
) {
    val icon = if (selected) tab.selectedIcon else tab.unselectedIcon
    if (pendingCount > 0) {
        BadgedBox(
            badge = {
                Badge(containerColor = Clay, contentColor = Pearl) {
                    Text(pendingCount.toString())
                }
            }
        ) {
            Icon(imageVector = icon, contentDescription = tab.label)
        }
    } else {
        Icon(imageVector = icon, contentDescription = tab.label)
    }
}
