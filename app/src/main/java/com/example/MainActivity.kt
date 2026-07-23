package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.db.ConfideDatabase
import com.example.data.repository.ConfideRepository
import com.example.ui.AuthViewModel
import com.example.ui.CafeViewModel
import com.example.ui.CallViewModel
import com.example.ui.ChatViewModel
import com.example.ui.CoachDashboardViewModel
import com.example.ui.MatchProfilesViewModel
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CafeFeedScreen
import com.example.ui.screens.CallScreen
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.CoachDashboardScreen
import com.example.ui.screens.MatrimonialMatchesScreen
import com.example.ui.screens.SessionsHistoryScreen
import com.example.ui.theme.ConfideTheme
import com.example.ui.theme.EditorialBrand
import com.example.ui.theme.EditorialInk
import com.example.ui.theme.EditorialInkSoft
import com.example.ui.theme.EditorialSurface

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = ConfideDatabase.getDatabase(applicationContext)
        val repository = ConfideRepository(
            userDao = db.userDao(),
            coachDao = db.coachDao(),
            callSessionDao = db.callSessionDao(),
            chatMessageDao = db.chatMessageDao(),
            paymentDao = db.paymentDao(),
            matchProfileDao = db.matchProfileDao()
        )

        setContent {
            ConfideTheme {
                ConfideApp(repository = repository)
            }
        }
    }
}

@Composable
fun ConfideApp(repository: ConfideRepository) {
    val navController = rememberNavController()

    val authViewModel: AuthViewModel = viewModel(
        factory = GenericViewModelFactory { AuthViewModel(repository) }
    )
    val cafeViewModel: CafeViewModel = viewModel(
        factory = GenericViewModelFactory { CafeViewModel(repository) }
    )
    val callViewModel: CallViewModel = viewModel(
        factory = GenericViewModelFactory { CallViewModel(repository) }
    )
    val chatViewModel: ChatViewModel = viewModel(
        factory = GenericViewModelFactory { ChatViewModel(repository) }
    )
    val coachDashboardViewModel: CoachDashboardViewModel = viewModel(
        factory = GenericViewModelFactory { CoachDashboardViewModel(repository) }
    )
    val matchProfilesViewModel: MatchProfilesViewModel = viewModel(
        factory = GenericViewModelFactory { MatchProfilesViewModel(repository) }
    )

    val currentUser by authViewModel.currentUser.collectAsState()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val isUserLoggedIn = currentUser != null

    // Determine bottom bar visibility (Hide on full-screen call and auth)
    val showBottomBar = currentRoute in listOf("cafe", "matches", "console", "wallet")

    val userSessions by repository.getUserCallSessionsFlow(currentUser?.id ?: "user_demo")
        .collectAsState(initial = emptyList())

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (showBottomBar && isUserLoggedIn) {
                NavigationBar(
                    containerColor = EditorialSurface,
                    contentColor = EditorialInk
                ) {
                    NavigationBarItem(
                        selected = currentRoute == "cafe",
                        onClick = { navController.navigate("cafe") { popUpTo("cafe") { saveState = true } } },
                        icon = { Icon(imageVector = Icons.Default.Psychology, contentDescription = "Café") },
                        label = { Text("Café", fontWeight = FontWeight.Bold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = EditorialBrand,
                            selectedTextColor = EditorialBrand,
                            indicatorColor = EditorialBrand.copy(alpha = 0.15f),
                            unselectedIconColor = EditorialInkSoft,
                            unselectedTextColor = EditorialInkSoft
                        )
                    )

                    NavigationBarItem(
                        selected = currentRoute == "matches",
                        onClick = { navController.navigate("matches") { popUpTo("cafe") { saveState = true } } },
                        icon = { Icon(imageVector = Icons.Default.Favorite, contentDescription = "Matches") },
                        label = { Text("Matches", fontWeight = FontWeight.Bold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = EditorialBrand,
                            selectedTextColor = EditorialBrand,
                            indicatorColor = EditorialBrand.copy(alpha = 0.15f),
                            unselectedIconColor = EditorialInkSoft,
                            unselectedTextColor = EditorialInkSoft
                        )
                    )

                    NavigationBarItem(
                        selected = currentRoute == "console",
                        onClick = { navController.navigate("console") { popUpTo("cafe") { saveState = true } } },
                        icon = { Icon(imageVector = Icons.Default.Dashboard, contentDescription = "Console") },
                        label = { Text("Console", fontWeight = FontWeight.Bold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = EditorialBrand,
                            selectedTextColor = EditorialBrand,
                            indicatorColor = EditorialBrand.copy(alpha = 0.15f),
                            unselectedIconColor = EditorialInkSoft,
                            unselectedTextColor = EditorialInkSoft
                        )
                    )

                    NavigationBarItem(
                        selected = currentRoute == "wallet",
                        onClick = { navController.navigate("wallet") { popUpTo("cafe") { saveState = true } } },
                        icon = { Icon(imageVector = Icons.Default.AccountBalanceWallet, contentDescription = "Wallet") },
                        label = { Text("Wallet", fontWeight = FontWeight.Bold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = EditorialBrand,
                            selectedTextColor = EditorialBrand,
                            indicatorColor = EditorialBrand.copy(alpha = 0.15f),
                            unselectedIconColor = EditorialInkSoft,
                            unselectedTextColor = EditorialInkSoft
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "cafe",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("auth") {
                AuthScreen(
                    onLoginSuccess = { email, role ->
                        authViewModel.login(email, role)
                        navController.navigate(if (role == "coach") "console" else "cafe") {
                            popUpTo("auth") { inclusive = true }
                        }
                    }
                )
            }

            composable("cafe") {
                CafeFeedScreen(
                    user = currentUser,
                    cafeViewModel = cafeViewModel,
                    onOpenCallScreen = { sessionId ->
                        navController.navigate("call/$sessionId")
                    },
                    onOpenChatScreen = { roomId ->
                        val coach = cafeViewModel.activeChatRoom.value?.second
                        if (coach != null) {
                            chatViewModel.setRoom(roomId, coach)
                            navController.navigate("chat/$roomId")
                        }
                    },
                    onSwitchRole = { targetRole ->
                        authViewModel.switchRole(targetRole)
                        if (targetRole == "coach") navController.navigate("console")
                    }
                )
            }

            composable("matches") {
                MatrimonialMatchesScreen(
                    matchProfilesViewModel = matchProfilesViewModel,
                    onConsultAstrologerClick = {
                        navController.navigate("cafe")
                    }
                )
            }

            composable("console") {
                CoachDashboardScreen(
                    coachViewModel = coachDashboardViewModel,
                    onSwitchRole = { targetRole ->
                        authViewModel.switchRole(targetRole)
                        navController.navigate("cafe")
                    }
                )
            }

            composable("wallet") {
                SessionsHistoryScreen(
                    user = currentUser,
                    sessions = userSessions
                )
            }

            composable(
                route = "call/{sessionId}",
                arguments = listOf(navArgument("sessionId") { type = NavType.StringType })
            ) { backStackEntry ->
                val sessionId = backStackEntry.arguments?.getString("sessionId") ?: ""
                CallScreen(
                    sessionId = sessionId,
                    userId = currentUser?.id ?: "user_demo",
                    callViewModel = callViewModel,
                    onCallEnded = {
                        navController.popBackStack()
                    }
                )
            }

            composable(
                route = "chat/{roomId}",
                arguments = listOf(navArgument("roomId") { type = NavType.StringType })
            ) {
                ChatScreen(
                    user = currentUser,
                    chatViewModel = chatViewModel,
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}

class GenericViewModelFactory<T : ViewModel>(
    private val creator: () -> T
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return creator() as T
    }
}
