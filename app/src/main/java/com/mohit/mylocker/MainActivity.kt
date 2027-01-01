package com.mohit.mylocker

import android.app.Activity
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.mohit.mylocker.ui.navigation.AppNavHost
import com.mohit.mylocker.ui.navigation.Screen
import com.mohit.mylocker.ui.screens.*
import com.mohit.mylocker.ui.theme.MyLockerTheme
import com.mohit.mylocker.ui.viewmodel.ProfileViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

data class BottomNavItem(
    val label: String,
    val icon: ImageVector,
    val route: String,
    val name: String
)

sealed class AppState {
    object Splash : AppState()
    object Onboarding : AppState()
    object SecuritySetup : AppState()
    object Locked : AppState()
    object Unlocked : AppState()
}

@AndroidEntryPoint
class MainActivity : FragmentActivity() {

    private val bottomNavItems = listOf(
        BottomNavItem("Home", Icons.Filled.Home, Screen.Home.route, "Dashboard"),
        BottomNavItem("Notes", Icons.Filled.StickyNote2, Screen.Notes.route, "Your Notes"),
        BottomNavItem("Links", Icons.Filled.Link, Screen.Links.route, "Your Links"),
        BottomNavItem("Credentials", Icons.Filled.Key, Screen.Credentials.route, "Username and Password"),
        BottomNavItem("Profile", Icons.Filled.Person, Screen.Profile.route, "Profile and Intro"),
    )

    private val deviceCredentialLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()
    ) { }

    @OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)

        setContent {
            MyLockerTheme {
                val profileViewModel: ProfileViewModel = hiltViewModel()
                val isOnboarded by profileViewModel.isOnboarded.collectAsState()
                val securityType by profileViewModel.securityType.collectAsState()
                val appPin by profileViewModel.appPin.collectAsState()
                val lastBackgroundTime by profileViewModel.lastBackgroundTime.collectAsState()
                val context = LocalContext.current
                val lifecycleOwner = LocalLifecycleOwner.current
                var appState by remember { mutableStateOf<AppState>(AppState.Splash) }

                // 5 min background lock
                DisposableEffect(lifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        when (event) {
                            Lifecycle.Event.ON_STOP -> {
                                profileViewModel.saveLastBackgroundTime(
                                    System.currentTimeMillis()
                                )
                            }
                            Lifecycle.Event.ON_START -> {
                                if (appState == AppState.Unlocked &&
                                    securityType != SECURITY_NONE
                                ) {
                                    val elapsed = System.currentTimeMillis() -
                                            lastBackgroundTime
                                    if (elapsed >= 5 * 60 * 1000L) {
                                        appState = AppState.Locked
                                    }
                                }
                            }
                            else -> {}
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
                }

                when (appState) {
                    AppState.Splash -> {
                        SplashScreen(
                            onSplashComplete = {
                                appState = when {
                                    !isOnboarded -> AppState.Onboarding
                                    securityType.isEmpty() -> AppState.SecuritySetup
                                    securityType == SECURITY_NONE -> AppState.Unlocked
                                    else -> AppState.Locked
                                }
                            }
                        )
                    }
                    AppState.Onboarding -> {
                        OnboardingScreen(
                            onComplete = { name, email, intro ->
                                profileViewModel.saveName(name)
                                profileViewModel.saveEmail(email)
                                profileViewModel.saveShortIntro(intro)
                                profileViewModel.setOnboarded()
                                appState = AppState.SecuritySetup
                            }
                        )
                    }
                    AppState.SecuritySetup -> {
                        SecuritySetupScreen(
                            onBiometricSelected = {
                                profileViewModel.saveSecurityType(SECURITY_BIOMETRIC)
                                appState = AppState.Unlocked
                            },
                            onPinSetup = { pin ->
                                profileViewModel.saveAppPin(pin)
                                profileViewModel.saveSecurityType(SECURITY_PIN)
                                appState = AppState.Unlocked
                            },
                            onSkip = {
                                profileViewModel.saveSecurityType(SECURITY_NONE)
                                profileViewModel.dismissSecurityWarning()
                                appState = AppState.Unlocked
                            }
                        )
                    }
                    AppState.Locked -> {
                        when (securityType) {
                            SECURITY_BIOMETRIC -> LockScreen(
                                onUnlocked = { appState = AppState.Unlocked },
                                onExit = { (context as? Activity)?.finish() }
                            )
                            SECURITY_PIN -> PinLockScreen(
                                savedPin = appPin,
                                onUnlocked = { appState = AppState.Unlocked },
                                onExit = { (context as? Activity)?.finish() },
 onForgot = { appState = AppState.SecuritySetup }
 )
 else -> { appState = AppState.Unlocked }
                        }
                    }
                    AppState.Unlocked -> {
                        val navController = rememberNavController()
                        val navBackStackEntry by navController.currentBackStackEntryAsState()
                        val currentDestination = navBackStackEntry?.destination
                        val currentRoute = currentDestination?.route

                        val drawerState = rememberDrawerState(DrawerValue.Closed)
                        val scope = rememberCoroutineScope()

                        // Bottom nav routes — top level screens
                        val topLevelRoutes = bottomNavItems.map { it.route }

                        // Full screen routes — hide bottom bar
                        val fullScreenRoutes = listOf(
                            Screen.NoteEditor.route.substringBefore("{"),
                            Screen.IntroEditor.route.substringBefore("{"),
                            Screen.LinkEditor.route.substringBefore("{"),
                            Screen.CredentialEditor.route.substringBefore("{"),
                            Screen.Settings.route,
                            Screen.About.route
                        )

                        val shouldShowBottomBar = fullScreenRoutes.none { prefix ->
                            currentRoute?.startsWith(prefix) == true
                        }

                        // Which drawer item is selected based on current route
                        val drawerSelectedRoute = when {
                            currentRoute?.startsWith(
                                Screen.NoteEditor.route.substringBefore("{")
                            ) == true -> Screen.Notes.route
                            currentRoute?.startsWith(
                                Screen.LinkEditor.route.substringBefore("{")
                            ) == true -> Screen.Links.route
                            currentRoute?.startsWith(
                                Screen.CredentialEditor.route.substringBefore("{")
                            ) == true -> Screen.Credentials.route
                            currentRoute?.startsWith(
                                Screen.IntroEditor.route.substringBefore("{")
                            ) == true -> Screen.Profile.route
                            else -> currentRoute
                        }

                        ModalNavigationDrawer(
                            drawerState = drawerState,
                            // Allow drawer only when bottom bar is visible
                            gesturesEnabled = shouldShowBottomBar,
                            drawerContent = {
                                ModalDrawerSheet(
                                    // Fix full height — zero out insets
                                    windowInsets = WindowInsets(0),
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .width(280.dp),
                                    drawerContainerColor = MaterialTheme.colorScheme.surface,
                                    drawerShape = RoundedCornerShape(
                                        topEnd = 24.dp,
                                        bottomEnd = 24.dp
                                    ),
                                    drawerTonalElevation = 0.dp
                                ) {
                                    // Drawer header
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .statusBarsPadding()
                                            .padding(
                                                horizontal = 20.dp,
                                                vertical = 16.dp
                                            )
                                    ) {
                                        Column {
                                            // App icon
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = MaterialTheme.colorScheme.primaryContainer,
                                                modifier = Modifier.size(58.dp)
                                            ) {
                                                Box(
                                                    contentAlignment = Alignment.Center,
                                                    modifier = Modifier.fillMaxSize()
                                                ) {
                                                    Icon(
                                                        Icons.Filled.Lock,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(36.dp)
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(12.dp))
                                            Text(
                                                text = "MyLocker",
                                                fontSize = 20.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "Your personal vault",
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))

                                    // Main nav items
                                    val mainItems = listOf(
                                        Triple(Icons.Filled.Home, "Home", Screen.Home.route),
                                        Triple(Icons.Filled.StickyNote2, "Notes", Screen.Notes.route),
                                        Triple(Icons.Filled.Link, "Links", Screen.Links.route),
                                        Triple(Icons.Filled.Key, "Credentials", Screen.Credentials.route),
                                        Triple(Icons.Filled.Person, "Profile", Screen.Profile.route),
                                    )

                                    mainItems.forEach { (icon, label, route) ->
                                        NavigationDrawerItem(
                                            icon = { Icon(icon, contentDescription = label) },
                                            label = { Text(label) },
                                            selected = drawerSelectedRoute == route,
                                            onClick = {
                                                scope.launch { drawerState.close() }
                                                if (currentRoute != route) {
                                                    navController.navigate(route) {
                                                        popUpTo(
                                                            navController.graph
                                                                .findStartDestination().id
                                                        ) { saveState = true }
                                                        launchSingleTop = true
                                                        restoreState = true
                                                    }
                                                }
                                            },
                                            modifier = Modifier.padding(
                                                horizontal = 12.dp,
                                                vertical = 2.dp
                                            )
                                        )
                                    }

                                    Spacer(modifier = Modifier.weight(1f))
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))

                                    // Bottom items
                                    NavigationDrawerItem(
                                        icon = {
                                            Icon(Icons.Filled.Settings, contentDescription = "Settings")
                                        },
                                        label = { Text("Settings") },
                                        selected = currentRoute == Screen.Settings.route,
                                        onClick = {
                                            scope.launch { drawerState.close() }
                                            navController.navigate(Screen.Settings.route)
                                        },
                                        modifier = Modifier.padding(
                                            horizontal = 12.dp,
                                            vertical = 2.dp
                                        )
                                    )
                                    NavigationDrawerItem(
                                        icon = {
                                            Icon(Icons.Filled.Info, contentDescription = "About")
                                        },
                                        label = { Text("About") },
                                        selected = currentRoute == Screen.About.route,
                                        onClick = {
                                            scope.launch { drawerState.close() }
                                            navController.navigate(Screen.About.route)
                                        },
                                        modifier = Modifier.padding(
                                            horizontal = 12.dp,
                                            vertical = 2.dp
                                        )
                                    )

                                    Spacer(modifier = Modifier.navigationBarsPadding())
                                    Spacer(modifier = Modifier.height(8.dp))
                                }
                            }
                        ) {
                            Scaffold(
                                contentWindowInsets = WindowInsets(0),
                                bottomBar = {
                                    if (shouldShowBottomBar) {
                                        NavigationBar(
                                            windowInsets = WindowInsets(0),
                                            modifier = Modifier.navigationBarsPadding()
                                        ) {
                                            bottomNavItems.forEach { item ->
                                                // Fix: use hierarchy for correct selection
                                                val selected = currentDestination
                                                    ?.hierarchy
                                                    ?.any { it.route == item.route } == true

                                                NavigationBarItem(
                                                    selected = selected,
                                                    onClick = {
                                                        navController.navigate(item.route) {
                                                            // Fix: use graph start for popUpTo
                                                            popUpTo(
                                                                navController.graph
                                                                    .findStartDestination().id
                                                            ) {
                                                                saveState = true
                                                            }
                                                            launchSingleTop = true
                                                            restoreState = true
                                                        }
                                                    },
                                                    icon = {
                                                        TooltipBox(
                                                            positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
                                                            tooltip = {
                                                                PlainTooltip {
                                                                    Text(item.name)
                                                                }
                                                            },
                                                            state = rememberTooltipState()
                                                        ) {
                                                            Icon(
                                                                item.icon,
                                                                contentDescription = item.label
                                                            )
                                                        }
                                                    },
                                                    label = {
                                                        Text(
                                                            item.label,
                                                            style = TextStyle(
                                                                fontSize = 11.sp
                                                            )
                                                        )
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            ) { innerPadding ->
                                AppNavHost(
                                    navController = navController,
                                    modifier = Modifier.padding(innerPadding).consumeWindowInsets(innerPadding),
                                    onOpenDrawer = {
                                        scope.launch { drawerState.open() }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}