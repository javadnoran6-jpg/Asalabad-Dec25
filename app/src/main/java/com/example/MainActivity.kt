package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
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
import com.example.data.AsalabadDatabase
import com.example.data.AsalabadRepository
import com.example.ui.components.BottomNavTab
import com.example.ui.components.FantasyBottomBar
import com.example.ui.components.RewardToastBanner
import com.example.ui.screens.GamesArcadeScreen
import com.example.ui.screens.GroupsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.MiniGameHostScreen
import com.example.ui.screens.MiniGameType
import com.example.ui.screens.MissionsScreen
import com.example.ui.screens.PrivateChatListScreen
import com.example.ui.screens.PrivateThreadScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.PublicChatScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.theme.AsalabadTheme
import com.example.viewmodel.AsalabadViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AsalabadTheme {
                AppRoot()
            }
        }
    }
}

@Composable
private fun AppRoot() {
    val viewModel: AsalabadViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val localRepo = AsalabadRepository(AsalabadDatabase.getInstance(app).dao())
                AsalabadViewModel(localRepo, cloudRepo = null, currentUserId = "local_player")
            }
        }
    )
    AsalabadApp(viewModel = viewModel)
}

@Composable
fun AsalabadApp(
    viewModel: AsalabadViewModel
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: "home"

    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val conversations by viewModel.conversations.collectAsStateWithLifecycle()
    val groups by viewModel.groups.collectAsStateWithLifecycle()
    val publicRooms by viewModel.publicRooms.collectAsStateWithLifecycle()
    val shopItems by viewModel.shopItems.collectAsStateWithLifecycle()
    val missions by viewModel.missions.collectAsStateWithLifecycle()
    val leaderboard by viewModel.leaderboard.collectAsStateWithLifecycle()
    val purchaseHistory by viewModel.purchaseHistory.collectAsStateWithLifecycle()
    val gameRecords by viewModel.gameRecords.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    val soundEnabled = profile?.soundEnabled ?: true

    val unreadPrivateCount = conversations.sumOf { it.unreadCount }
    val readyMissionCount = missions.count { !it.isClaimed && it.currentCount >= it.targetCount }
    val userRank = (leaderboard.indexOfFirst { it.isCurrentUser }.takeIf { it >= 0 } ?: 0) + 1

    val topLevelRoutes = setOf("home", "public_chat", "private_chat", "games", "profile")
    val showBottomBar = currentRoute in topLevelRoutes

    val navigateTab: (String) -> Unit = { route ->
        if (route in topLevelRoutes) {
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        } else {
            navController.navigate(route) {
                launchSingleTop = true
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.fillMaxSize()
        ) {
            composable("home") {
                HomeScreen(
                    profile = profile,
                    topGroup = groups.firstOrNull { it.isPublicRoom } ?: groups.firstOrNull(),
                    readyMissionCount = readyMissionCount,
                    unreadPrivateCount = unreadPrivateCount,
                    onClaimDaily = { viewModel.claimDailyBonus() },
                    onNavigate = navigateTab
                )
            }

            composable("public_chat") {
                val activeRoomId = profile?.selectedRoomId ?: "pink_world"
                val activeRoom = groups.firstOrNull { it.id == activeRoomId } ?: publicRooms.firstOrNull()
                val roomKey = activeRoom?.id ?: "pink_world"
                val messages by viewModel.observeOnlineMessages(roomKey)
                    .collectAsStateWithLifecycle(initialValue = emptyList())

                PublicChatScreen(
                    profile = profile,
                    currentRoom = activeRoom,
                    availableRooms = if (publicRooms.isNotEmpty()) publicRooms else groups,
                    messages = messages,
                    showBackButton = false,
                    onSelectRoom = { roomId -> viewModel.selectPublicRoom(roomId) },
                    onOpenGroupsDirectory = { navigateTab("groups") },
                    onSendMessage = { text, reply ->
                        viewModel.sendMessage(roomKey, text, reply, isPrivate = false)
                    },
                    onReact = { id, emoji -> viewModel.reactToMessage(id, emoji, isOnlineRoom = true) }
                )
            }

            composable(
                route = "group_chat/{groupId}",
                arguments = listOf(navArgument("groupId") { type = NavType.StringType })
            ) { entry ->
                val groupId = entry.arguments?.getString("groupId") ?: "pink_world"
                val room = groups.firstOrNull { it.id == groupId }
                val messages by viewModel.observeOnlineMessages(groupId)
                    .collectAsStateWithLifecycle(initialValue = emptyList())

                PublicChatScreen(
                    profile = profile,
                    currentRoom = room,
                    availableRooms = groups,
                    messages = messages,
                    showBackButton = true,
                    onBack = { navController.popBackStack() },
                    onSelectRoom = { newId ->
                        navController.navigate("group_chat/$newId") { launchSingleTop = true }
                    },
                    onOpenGroupsDirectory = { navController.popBackStack() },
                    onSendMessage = { text, reply ->
                        viewModel.sendMessage(groupId, text, reply, isPrivate = false)
                    },
                    onReact = { id, emoji -> viewModel.reactToMessage(id, emoji, isOnlineRoom = true) }
                )
            }

            composable("private_chat") {
                PrivateChatListScreen(
                    conversations = conversations,
                    onOpenConversation = { conv ->
                        navController.navigate("dm/${conv.id}")
                    },
                    onToggleFavorite = { id -> viewModel.toggleConversationFavorite(id) }
                )
            }

            composable(
                route = "dm/{convId}",
                arguments = listOf(navArgument("convId") { type = NavType.StringType })
            ) { entry ->
                val convId = entry.arguments?.getString("convId") ?: ""
                val conv = conversations.firstOrNull { it.id == convId }
                val messages by viewModel.observeMessages(convId)
                    .collectAsStateWithLifecycle(initialValue = emptyList())

                LaunchedEffect(convId) {
                    viewModel.markConversationRead(convId)
                }

                PrivateThreadScreen(
                    profile = profile,
                    conversation = conv,
                    messages = messages,
                    onBack = { navController.popBackStack() },
                    onSendMessage = { text, reply ->
                        viewModel.sendMessage(convId, text, reply, isPrivate = true)
                    },
                    onReact = { id, emoji -> viewModel.reactToMessage(id, emoji, isOnlineRoom = false) },
                    onSendGift = { title, cost, boost ->
                        viewModel.sendGift(convId, title, cost, boost)
                    }
                )
            }

            composable("groups") {
                GroupsScreen(
                    groups = groups,
                    onBack = { navController.popBackStack() },
                    onToggleJoin = { id -> viewModel.toggleGroupJoin(id) },
                    onOpenGroupChat = { id -> navController.navigate("group_chat/$id") },
                    onCreateGroup = { name, subtitle, cat, theme ->
                        viewModel.createGroup(name, subtitle, cat, theme) { newId ->
                            navController.navigate("group_chat/$newId")
                        }
                    }
                )
            }

            composable("games") {
                GamesArcadeScreen(
                    profile = profile,
                    gameRecords = gameRecords,
                    soundEnabled = soundEnabled,
                    onToggleSound = { viewModel.toggleSound() },
                    onLaunchGame = { game ->
                        navController.navigate("game/${game.routeKey}")
                    }
                )
            }

            composable(
                route = "game/{gameKey}",
                arguments = listOf(navArgument("gameKey") { type = NavType.StringType })
            ) { entry ->
                val key = entry.arguments?.getString("gameKey") ?: "number_guess"
                val game = MiniGameType.entries.firstOrNull { it.routeKey == key } ?: MiniGameType.NUMBER_GUESS
                MiniGameHostScreen(
                    game = game,
                    soundEnabled = soundEnabled,
                    sound = viewModel.sound,
                    onToggleSound = { viewModel.toggleSound() },
                    onBack = { navController.popBackStack() },
                    onFinishGame = { gameKey, won, stage, score, coins, diamonds, xp ->
                        viewModel.recordGameResult(gameKey, won, stage, score, coins, diamonds, xp)
                    }
                )
            }

            composable("shop") {
                ShopScreen(
                    profile = profile,
                    items = shopItems,
                    purchaseHistory = purchaseHistory,
                    onBack = { navController.popBackStack() },
                    onBuyOrEquip = { id -> viewModel.buyOrEquipShopItem(id) }
                )
            }

            composable("missions") {
                MissionsScreen(
                    profile = profile,
                    missions = missions,
                    onBack = { navController.popBackStack() },
                    onClaim = { id -> viewModel.claimMission(id) }
                )
            }

            composable("leaderboard") {
                LeaderboardScreen(
                    entries = leaderboard,
                    currentUserCustomPhotoUri = profile?.customAvatarUri,
                    onBack = { navController.popBackStack() }
                )
            }

            composable("profile") {
                ProfileScreen(
                    profile = profile,
                    userRank = userRank,
                    onToggleSound = { viewModel.toggleSound() },
                    onUpdateProfile = { name, bio, status, avatarId, customAvatarUri ->
                        viewModel.updateProfile(name, bio, status, avatarId, customAvatarUri)
                    },
                    onOpenShop = { navigateTab("shop") },
                    onOpenMissions = { navigateTab("missions") },
                    onOpenLeaderboard = { navigateTab("leaderboard") },
                    onSignOut = null
                )
            }
        }

        if (showBottomBar) {
            FantasyBottomBar(
                currentRoute = currentRoute,
                unreadPrivateCount = unreadPrivateCount,
                onSelect = { tab: BottomNavTab -> navigateTab(tab.route) },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }

        RewardToastBanner(
            message = toastMessage,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(top = 12.dp)
        )
    }
}
