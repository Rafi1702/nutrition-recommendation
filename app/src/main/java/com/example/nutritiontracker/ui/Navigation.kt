package com.example.nutritiontracker.ui

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navigation
import com.example.nutritiontracker.data.model.consumelog.toMealType
import com.example.nutritiontracker.domain.model.MealType
import com.example.nutritiontracker.domain.model.UserProfile
import com.example.nutritiontracker.domain.model.UserProfileData
import com.example.nutritiontracker.ui.authentication.page.AuthPageRoute
import com.example.nutritiontracker.ui.authentication.page.AuthPath
import com.example.nutritiontracker.ui.authentication.viewmodel.AuthenticationViewModel
import com.example.nutritiontracker.ui.consumelog.page.ConsumeLogDetail
import com.example.nutritiontracker.ui.consumelog.page.consumeGraph
import com.example.nutritiontracker.ui.consumelog.viewmodel.ConsumeLogDetailViewModel
import com.example.nutritiontracker.ui.food.page.FoodListPage
import com.example.nutritiontracker.ui.food.page.FoodPath
import com.example.nutritiontracker.ui.food.page.FoodRecommendationsPage
import com.example.nutritiontracker.ui.food.viewmodel.FoodListViewModel
import com.example.nutritiontracker.ui.home.page.HomePage
import com.example.nutritiontracker.ui.home.page.HomePath
import com.example.nutritiontracker.ui.home.page.MainNavigation
import com.example.nutritiontracker.ui.home.page.MainPage
import com.example.nutritiontracker.ui.profile.page.ProfileNav
import com.example.nutritiontracker.ui.profile.page.UserProfilePageRoute
import com.example.nutritiontracker.ui.profile.viewmodel.UserProfileViewModel
import com.example.nutritiontracker.ui.theme.LocalNavController
import com.example.nutritiontracker.ui.theme.LocalUserProfile
import com.example.nutritiontracker.ui.theme.ScreenSize
import com.example.nutritiontracker.ui.theme.Spacing
import com.example.nutritiontracker.ui.theme.screenSize
import com.example.nutritiontracker.ui.utils.composable.AssistedUserViewModel
import com.example.nutritiontracker.ui.utils.composable.NavigationListener
import com.example.nutritiontracker.ui.utils.currentLocalDate
import com.example.nutritiontracker.ui.utils.formatWith
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalTime::class)
@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: String = "/",
    snackBarHostState: SnackbarHostState,
) {
    val entryViewModel: EntryScreenViewModel = hiltViewModel()
    val entryScreenUiState = entryViewModel.entryNavigationState.collectAsStateWithLifecycle().value
    val userProfileState = remember { mutableStateOf<UserProfileData<UserProfile>?>(null) }

    var pickedDate by remember { mutableStateOf(currentLocalDate().formatWith()) }
    var isSelectedFoodsNotEmpty by remember { mutableStateOf<Boolean?>(null) }

    val currentBackStackEntry = navController.currentBackStackEntryAsState().value
    val currentRoute = currentBackStackEntry?.destination?.route
    val showMainChrome = currentRoute == MainNavigation.HOME.route ||
        currentRoute == MainNavigation.USER_PROFILE.route ||
        currentRoute == MainNavigation.CONSUME_LOG_LIST.route ||
        currentRoute?.startsWith(FoodPath.FOOD_LIST_BASE) == true

    LaunchedEffect(entryScreenUiState) {
        when (entryScreenUiState) {
            is EntryScreenUiState.Navigate -> {
                val (route, data) = entryScreenUiState
                navController.navigate(route)
                data?.let {
                    userProfileState.value = UserProfileData(
                        fromLocal = data.fromLocal,
                        data = data.data?.userProfile
                    )
                }
            }

            else -> {}
        }
    }

    NavigationListener(navController = navController, tag = "main")

    CompositionLocalProvider(
        LocalUserProfile provides userProfileState,
        LocalNavController provides navController
    ) {
        MainPage(
            modifier = modifier,
            navController = navController,
            snackBarHostState = snackBarHostState,
            pickedDate = pickedDate,
            isSelectedFoodsNotEmpty = isSelectedFoodsNotEmpty,
            onResetSelectedFoods = { isSelectedFoodsNotEmpty = false },
            showChrome = showMainChrome,
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = startDestination,
                modifier = Modifier.padding(innerPadding),
            ) {
                composable("/") {
                    EntryScreen(entryScreenUiState, onRefresh = {
                        entryViewModel.initEntry()
                    })
                }

                composable(AuthPath.AUTH) {
                    val authenticationViewModel: AuthenticationViewModel = hiltViewModel()
                    AuthPageRoute(
                        viewModel = authenticationViewModel,
                        onNavigateToNext = { fromLocal, userProfile ->
                            userProfileState.value = UserProfileData(fromLocal, userProfile)
                            if (fromLocal) {
                                navController.navigate(ProfileNav.USER_PROFILE)
                            } else {
                                navController.navigate(HomePath.BASE_HOME_PATH)
                            }
                        },
                    )
                }

                navigation(
                    route = HomePath.BASE_HOME_PATH,
                    startDestination = MainNavigation.HOME.route,
                ) {
                    composable(MainNavigation.HOME.route) {
                        when (screenSize) {
                            ScreenSize.MOBILE -> {
                                HomePage(
                                    onNavigateToRecommendedFoodList = {
                                        navController.navigate(FoodPath.FOOD_RECOMMENDATIONS)
                                    },
                                    pickedDate = pickedDate,
                                    onDateChanged = { date ->
                                        if (pickedDate != date) {
                                            pickedDate = date
                                        }
                                    },
                                )
                            }

                            ScreenSize.FOLDABLE, ScreenSize.TABLET -> {
                                val foodListViewModel =
                                    hiltViewModel<FoodListViewModel, FoodListViewModel.Factory>(
                                        creationCallback = { factory ->
                                            factory.create(consumedAt = pickedDate)
                                        }
                                    )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(Spacing.s),
                                ) {
                                    Spacer(modifier = Modifier.weight(.5f))
                                    HomePage(
                                        modifier = Modifier.weight(2f),
                                        pickedDate = pickedDate,
                                        onDateChanged = { date ->
                                            if (pickedDate != date) {
                                                pickedDate = date
                                            }
                                        },
                                        onNavigateToRecommendedFoodList = {
                                            navController.navigate(FoodPath.FOOD_RECOMMENDATIONS)
                                        },
                                    )
                                    Spacer(modifier = Modifier.width(Spacing.m))
                                    FoodListPage(
                                        modifier = Modifier.weight(2f),
                                        viewModel = foodListViewModel,
                                    )
                                    Spacer(modifier = Modifier.weight(.5f))
                                }
                            }
                        }
                    }

                    composable(MainNavigation.USER_PROFILE.route) {
                        val userProfileViewModel =
                            AssistedUserViewModel<UserProfileViewModel, UserProfileViewModel.Factory> { factory, userProfile ->
                                factory.create(userProfile = userProfile)
                            }
                        UserProfilePageRoute(viewModel = userProfileViewModel)
                    }

                    composable(route = MainNavigation.CONSUME_LOG_LIST.route) {
                        val consumeLogDetailViewModel: ConsumeLogDetailViewModel = hiltViewModel()
                        ConsumeLogDetail(
                            viewModel = consumeLogDetailViewModel,
                            onNavigateBack = { navController.popBackStack() },
                        )
                    }

                    composable(
                        route = MainNavigation.FOOD_LIST.route,
                        arguments = listOf(
                            navArgument("consumedAt") {
                                type = NavType.StringType
                                nullable = true
                            },
                            navArgument("mealType") {
                                type = NavType.StringType
                                nullable = true
                            },
                        ),
                    ) { backStackEntry ->
                        val returnedConsumedAt =
                            backStackEntry.arguments?.getString("consumedAt")
                        val returnedMealType = backStackEntry.arguments?.getString("mealType")
                        val foodListViewModel =
                            hiltViewModel<FoodListViewModel, FoodListViewModel.Factory>(
                                creationCallback = { factory ->
                                    factory.create(
                                        consumedAt = returnedConsumedAt
                                            ?: currentLocalDate().formatWith(),
                                        mealType = returnedMealType?.toMealType()
                                            ?: MealType.UNSPECIFIED,
                                    )
                                }
                            )

                        FoodListPage(
                            viewModel = foodListViewModel,
                            onSelectedFoodPicked = { isSelectedFoods ->
                                isSelectedFoodsNotEmpty = isSelectedFoods
                            },
                        )
                    }
                }

                composable(ProfileNav.USER_PROFILE) {
                    val currentUser = LocalUserProfile.current.value
                    val userProfileViewModel =
                        hiltViewModel<UserProfileViewModel, UserProfileViewModel.Factory>(
                            creationCallback = { factory ->
                                factory.create(userProfile = currentUser)
                            }
                        )
                    UserProfilePageRoute(viewModel = userProfileViewModel)
                }

                consumeGraph(onNavigateBack = { navController.popBackStack() })

                composable(route = FoodPath.FOOD_RECOMMENDATIONS) {
                    FoodRecommendationsPage()
                }
            }
        }
    }
}
