package com.example.a212603_NurainUmairah_drnorizal_Project1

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
import com.example.a212603_NurainUmairah_drnorizal_Project1.data.HomeCategory
import com.example.a212603_NurainUmairah_drnorizal_Project1.data.PostCategory
import com.example.a212603_NurainUmairah_drnorizal_Project1.ui.CategoryPostsScreen
import com.example.a212603_NurainUmairah_drnorizal_Project1.ui.ListingViewModel
import com.example.a212603_NurainUmairah_drnorizal_Project1.ui.FreeTypeScreen
import com.example.a212603_NurainUmairah_drnorizal_Project1.ui.PostDetailScreen
import com.example.a212603_NurainUmairah_drnorizal_Project1.ui.PostFormScreen
import com.example.a212603_NurainUmairah_drnorizal_Project1.ui.PostSuccessScreen
import com.example.a212603_NurainUmairah_drnorizal_Project1.ui.colors
import kotlinx.coroutines.launch

/** Task 1: clear routes. The bottom sheet is an overlay, so it is not a route. */
enum class ShareHubRoute {
    Home,
    FreeType,   // Free -> choose Food / Non-food
    PostForm,   // fill in the form
    Success,    // confirmation after submit
    CategoryPosts, // history of one Home category (takes a category argument)
    PostDetail     // one listing in full (takes a post id argument)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareHubApp(
    viewModel: ListingViewModel = viewModel(),
    navController: NavHostController = rememberNavController()
) {
    val draft by viewModel.draft.collectAsState()
    val posts by viewModel.posted.collectAsState()

    var showSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()
    val scope = rememberCoroutineScope()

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
    ) {
        composable(route = ShareHubRoute.Home.name) {
            ShareHubScreen(
                posts = posts,
                onAddClick = { showSheet = true },
                onCategoryClick = { category ->
                    navController.navigate("${ShareHubRoute.CategoryPosts.name}/${category.name}")
                }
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
                    navController.navigate("${ShareHubRoute.PostDetail.name}/${post.id}")
                }
            )
        }

        composable(
            route = "${ShareHubRoute.PostDetail.name}/{postId}",
            arguments = listOf(
                navArgument("postId") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->

            val postId = backStackEntry.arguments?.getInt("postId")

            PostDetailScreen(
                listing = posts.firstOrNull { it.id == postId },
                onBack = {
                    navController.navigateUp()
                },
                onDelete = {
                    viewModel.deletePost(postId!!)
                    navController.navigateUp()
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
                onPriceChange = viewModel::setPrice,
                onPickupTimeChange = viewModel::setPickupTime,
                onSubmit = {
                    viewModel.submit()
                    // popUpTo(Home): pressing back on Success goes to Home, not back to the form
                    navController.navigate(ShareHubRoute.Success.name) {
                        popUpTo(ShareHubRoute.Home.name)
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