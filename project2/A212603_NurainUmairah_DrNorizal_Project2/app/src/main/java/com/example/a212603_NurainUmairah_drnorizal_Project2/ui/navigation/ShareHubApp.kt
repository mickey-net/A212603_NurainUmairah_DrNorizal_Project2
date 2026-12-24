package com.example.a212603_NurainUmairah_drnorizal_Project2

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.HomeCategory
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.PostCategory
import com.example.a212603_NurainUmairah_drnorizal_Project2.ui.CategoryPostsScreen
import com.example.a212603_NurainUmairah_drnorizal_Project2.ui.FreeTypeScreen
import com.example.a212603_NurainUmairah_drnorizal_Project2.ui.PostDetailScreen
import com.example.a212603_NurainUmairah_drnorizal_Project2.ui.PostFormScreen
import com.example.a212603_NurainUmairah_drnorizal_Project2.ui.PostSuccessScreen
import com.example.a212603_NurainUmairah_drnorizal_Project2.ui.colors
import com.example.a212603_NurainUmairah_drnorizal_Project2.ui.ChatScreen
import kotlinx.coroutines.launch
import androidx.compose.runtime.LaunchedEffect
import com.google.firebase.auth.FirebaseAuth
import com.example.a212603_NurainUmairah_drnorizal_Project2.ui.LoginScreen
import com.example.a212603_NurainUmairah_drnorizal_Project2.ui.RegisterScreen
import com.example.a212603_NurainUmairah_drnorizal_Project2.ui.auth.UserViewModel
import com.example.a212603_NurainUmairah_drnorizal_Project2.ui.ProfileScreen
import com.example.a212603_NurainUmairah_drnorizal_Project2.ui.SearchScreen
import com.example.a212603_NurainUmairah_drnorizal_Project2.ui.NotificationScreen
import com.example.a212603_NurainUmairah_drnorizal_Project2.ui.listing.ListingViewModel
import com.example.a212603_NurainUmairah_drnorizal_Project2.ui.notification.NotificationViewModel
import com.example.a212603_NurainUmairah_drnorizal_Project2.ui.ChatDetailScreen
import com.example.a212603_NurainUmairah_drnorizal_Project2.ui.chat.ChatViewModel
import com.example.a212603_NurainUmairah_drnorizal_Project2.ui.location.LocationViewModel
import androidx.compose.ui.platform.LocalContext

/** Task 1: clear routes. The bottom sheet is an overlay, so it is not a route. */
enum class ShareHubRoute {
    Login,
    Register,
    Home,
    Notifications,
    Search,
    Chat,
    Profile,
    ChatDetail,
    FreeType,   // Free -> choose Food / Non-food
    PostForm,   // fill in the form
    Success,    // confirmation after submit
    CategoryPosts, // history of one Home category (takes a category argument)
    PostDetail     // one listing in full (takes a cloudId argument)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareHubApp(
    viewModel: ListingViewModel = viewModel(),
    userViewModel: UserViewModel = viewModel(),
    navController: NavHostController = rememberNavController()
) {
    val chatViewModel: ChatViewModel = viewModel()
    val locationViewModel: LocationViewModel = viewModel()
    val locationUiState by locationViewModel.uiState.collectAsState()
    val context = LocalContext.current
    val requestLocationPermission = rememberLocationPermissionLauncher(
        onPermissionGranted = {
            locationViewModel.getCurrentLocation()
        },
        onPermissionDenied = {
            locationViewModel.setMessage(
                "Location permission is required to use GPS."
            )
        }
    )
    val messages by chatViewModel.messages.collectAsState()
    val chats by chatViewModel.chats.collectAsState()
    val draft by viewModel.draft.collectAsState()
    val posts by viewModel.posted.collectAsState()
    val notificationViewModel: NotificationViewModel = viewModel()
    val isLoggedIn by userViewModel.isLoggedIn.collectAsState()
    val authMessage by userViewModel.authMessage.collectAsState()
    val currentUser by userViewModel.currentUser.collectAsState()
    val unreadCounts by chatViewModel.unreadCounts.collectAsState()
    val isCommunityMember by userViewModel.isCommunityMember.collectAsState()
    val hasUnreadMessages = unreadCounts.any {
        it.unreadCount > 0
    }
    val pickupSearchResults by viewModel.pickupSearchResults.collectAsState()
    val isSearchingPickupLocation by viewModel.isSearchingPickupLocation.collectAsState()
    LaunchedEffect(currentUser?.id, currentUser?.firebaseUid) {

        notificationViewModel.setCurrentUser(
            userId = currentUser?.id,
            firebaseUid = currentUser?.firebaseUid
        )

        val id = currentUser?.id
        if (id != null) chatViewModel.loadUserChats(id) else chatViewModel.stopSync()
    }

    var showSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()
    val scope = rememberCoroutineScope()

    LaunchedEffect(isLoggedIn) {
        if (isLoggedIn) {
            navController.navigate(ShareHubRoute.Profile.name) {
                popUpTo(ShareHubRoute.Login.name) {
                    inclusive = true
                }
                launchSingleTop = true
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = ShareHubRoute.Home.name,
        // Slide + fade between screens (needs Navigation Compose 2.7.0 or newer)
        enterTransition = {
            slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(300)) +
                    fadeIn(tween(300))
        },
        exitTransition = {
            slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(300)) +
                    fadeOut(tween(300))
        },
        popEnterTransition = {
            slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(300)) +
                    fadeIn(tween(300))
        },
        popExitTransition = {
            slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(300)) +
                    fadeOut(tween(300))
        }
    )
    {
        composable(route = ShareHubRoute.Login.name) {
            LoginScreen(
                authMessage = authMessage,
                onLogin = { email, password ->
                    userViewModel.login(email, password)
                },
                onRegisterClick = {
                    userViewModel.clearMessage()
                    navController.navigate(ShareHubRoute.Register.name)
                }
            )
        }

        composable(route = ShareHubRoute.Register.name) {
            RegisterScreen(
                authMessage = authMessage,
                onRegister = { fullName, email, password, confirmPassword ->
                    userViewModel.register(
                        fullName,
                        email,
                        password,
                        confirmPassword
                    )
                },
                onLoginClick = {
                    userViewModel.clearMessage()
                    navController.popBackStack()
                }
            )
        }

        composable(route = ShareHubRoute.Home.name) {
            ShareHubScreen(
                posts = posts,
                isLoggedIn = isLoggedIn,
                isCommunityMember = isCommunityMember,
                locationMessage = locationUiState.message,
                currentLocation = locationUiState.location,
                isLoadingLocation = locationUiState.isLoading,
                onUseCurrentLocationClick = {
                    if (LocationHelper.hasLocationPermission(context)) {
                        locationViewModel.getCurrentLocation()
                    } else {
                        requestLocationPermission()
                    }
                },
                hasUnreadMessages = hasUnreadMessages,
                onJoinCommunityClick = {
                    userViewModel.joinCommunity()
                },
                onLoginRequired = {
                    userViewModel.clearMessage()
                    navController.navigate(ShareHubRoute.Login.name) {
                        launchSingleTop = true
                    }
                },
                onAddClick = { showSheet = true },
                onSearchClick = { navController.navigate(ShareHubRoute.Search.name) },
                onChatClick = { navController.navigate(ShareHubRoute.Chat.name) },
                onProfileClick = { navController.navigate(ShareHubRoute.Profile.name) },
                onCategoryClick = { category -> navController.navigate(
                    "${ShareHubRoute.CategoryPosts.name}/${category.name}" )
                },
                onNotificationClick = { navController.navigate(ShareHubRoute.Notifications.name) }
            )
        }

        composable(ShareHubRoute.Search.name) {
            // Get the user's location if we don't have it yet
            LaunchedEffect(Unit) {
                if (locationUiState.latitude == null) {
                    if (LocationHelper.hasLocationPermission(context)) {
                        locationViewModel.getCurrentLocation()
                    } else {
                        requestLocationPermission()
                    }
                }
            }

            SearchScreen(
                posts = posts,
                currentLatitude = locationUiState.latitude,
                currentLongitude = locationUiState.longitude,
                onBack = { navController.navigateUp() },
                onPostClick = { post ->
                    navController.navigate("${ShareHubRoute.PostDetail.name}/${post.cloudId}")
                }
            )
        }

        composable(route = ShareHubRoute.Profile.name) {
            ProfileScreen(
                currentUser = currentUser,
                onLoginClick = {
                    userViewModel.clearMessage()
                    navController.navigate(ShareHubRoute.Login.name)
                },
                onLogoutClick = { userViewModel.logout() },
                onBackClick = { navController.navigateUp() }
            )
        }

        composable(route = ShareHubRoute.Chat.name) {
            ChatScreen(
                chats = chats,
                unreadCounts = unreadCounts,
                currentUserId = currentUser?.id,
                onBack = { navController.navigateUp() },
                onChatClick = { selectedChat ->
                    val userId = currentUser?.id
                    if (userId != null) {
                        chatViewModel.openChatFromInbox(
                            chat = selectedChat,
                            currentUserId = userId
                        ) { chatId -> navController.navigate(
                            "${ShareHubRoute.ChatDetail.name}/$chatId")
                        }
                    } else { userViewModel.clearMessage()
                        navController.navigate(ShareHubRoute.Login.name)
                    }
                }
            )
        }

        composable(
            route = "${ShareHubRoute.ChatDetail.name}/{chatId}",
            arguments = listOf(
                navArgument("chatId") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->
            val chatId = backStackEntry.arguments?.getInt("chatId")

            DisposableEffect(chatId) {
                chatViewModel.setVisibleChat(chatId)
                onDispose { chatViewModel.setVisibleChat(null) }
            }

            ChatDetailScreen(
                otherUserName = chats.firstOrNull { it.chatId == chatId }?.otherUserName
                    ?: "Conversation",
                messages = messages,
                currentFirebaseUid = FirebaseAuth.getInstance().currentUser?.uid.orEmpty(),
                onSendMessage = { message -> chatViewModel.sendMessage(message) },
                onBack = { navController.navigateUp() }
            )
        }

        composable(route = ShareHubRoute.Notifications.name) {
            NotificationScreen(
                viewModel = notificationViewModel,
                onBackClick = { navController.navigateUp() }
            )
        }

        composable(
            route = "${ShareHubRoute.CategoryPosts.name}/{category}",
            arguments = listOf(navArgument("category") { type = NavType.StringType })
        ) { backStackEntry ->
            val key = backStackEntry.arguments?.getString("category")
            val category = HomeCategory.entries.firstOrNull { it.name == key }
                ?: HomeCategory.FreeFood
            CategoryPostsScreen(
                category = category,
                posts = posts.filter { category.matches(it) }.asReversed(),
                onBack = { navController.navigateUp() },
                onPostClick = { post ->
                    navController.navigate("${ShareHubRoute.PostDetail.name}/${post.cloudId}")
                }
            )
        }

        composable(
            route = "${ShareHubRoute.PostDetail.name}/{cloudId}",
            arguments = listOf(
                navArgument("cloudId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val cloudId = backStackEntry.arguments?.getString("cloudId")

            PostDetailScreen(
                listing = posts.firstOrNull { it.cloudId == cloudId },
                currentUserId = currentUser?.id,
                onBack = { navController.navigateUp() },

                onChatClick = { selectedListing ->
                    val userId = currentUser?.id
                    if (userId != null) {
                        chatViewModel.openChat(
                            currentUserId = userId,
                            ownerUid = selectedListing.ownerUid,
                            listingId = selectedListing.id,
                            listingTitle = selectedListing.title
                        ) { chatId ->
                            navController.navigate("${ShareHubRoute.ChatDetail.name}/$chatId")
                        }
                    } else {
                        userViewModel.clearMessage()
                        navController.navigate(ShareHubRoute.Login.name)
                    }
                },

                onDelete = {
                    cloudId?.let { id ->
                        viewModel.deletePost(id) { deletedListing ->
                            notificationViewModel.addNotification(
                                title = "Listing Deleted",
                                message = "Your listing '${deletedListing.title}' has been successfully deleted.",
                                type = "DELETED"
                            )
                            navController.navigateUp()
                        }
                    }
                }
            )
        }

        composable(route = ShareHubRoute.FreeType.name) {
            FreeTypeScreen(
                onTypeSelected = { type ->
                    viewModel.setItemType(type)
                    navController.navigate(ShareHubRoute.PostForm.name)
                },
                onBack = { navController.navigateUp() }
            )
        }

        composable(route = ShareHubRoute.PostForm.name) {
            PostFormScreen(
                draft = draft,
                onTitleChange = viewModel::setTitle,
                onDescriptionChange = viewModel::setDescription,
                onLocationChange = viewModel::setLocation,
                onPriceChange = { viewModel.setPrice(it.toFloatOrNull() ?: 0f) },
                onPickupTimeChange = viewModel::setPickupTime,
                pickupSearchResults = pickupSearchResults,
                isSearchingPickupLocation = isSearchingPickupLocation,
                onSearchPickupLocation = viewModel::searchPickupLocation,
                onPickupLocationSelected = viewModel::setPickupLocation,
                onClearPickupSearchResults = viewModel::clearPickupSearchResults,
                onSubmit = {
                    val userId = currentUser?.id

                    if (userId != null) {
                        viewModel.submit(userId) { submittedListing ->

                            notificationViewModel.addNotification(
                                title = "Listing Submitted",
                                message = "Your listing '${submittedListing.title}' has been successfully added.",
                                type = "SUBMITTED"
                            )

                            navController.navigate(ShareHubRoute.Success.name) {
                                popUpTo(ShareHubRoute.Home.name)
                            }
                        }
                    } else {
                        userViewModel.clearMessage()
                        navController.navigate(ShareHubRoute.Login.name) {
                            launchSingleTop = true
                        }
                    }
                },
                onBack = { navController.navigateUp() }
            )
        }

        composable(route = ShareHubRoute.Success.name) {
            PostSuccessScreen(
                listing = draft,
                onDone = {
                    viewModel.reset()
                    navController.popBackStack(ShareHubRoute.Home.name, inclusive = false)
                }
            )
        }
    }

    // The pop-up menu: slides up from the bottom and dims the page behind it.
    if (showSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSheet = false },
            sheetState = sheetState
        ) {
            PostCategorySheet(
                onCategorySelected = { category ->
                    scope.launch { sheetState.hide() }.invokeOnCompletion {
                        showSheet = false
                        viewModel.startPost(category)
                        val next = if (category == PostCategory.Free) {
                            ShareHubRoute.FreeType
                        } else {
                            ShareHubRoute.PostForm
                        }
                        navController.navigate(next.name)
                    }
                }
            )
        }
    }
}

@Composable
private fun PostCategorySheet(onCategorySelected: (PostCategory) -> Unit) {
    Column(
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "What would you like to do?",
            style = MaterialTheme.typography.titleLarge
        )

        PostCategory.entries.forEach { category ->
            val colors = category.colors()

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onCategorySelected(category) },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = colors.container,
                    contentColor = colors.content
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = category.label,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = category.description,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}