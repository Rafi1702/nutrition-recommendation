package com.example.nutritiontracker.ui.home.page

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.nutritiontracker.domain.model.MealType
import com.example.nutritiontracker.ui.consumelog.page.ConsumeLogNav
import com.example.nutritiontracker.ui.food.page.FoodPath
import com.example.nutritiontracker.ui.home.components.DialogEvent
import com.example.nutritiontracker.ui.home.components.FoodSelectionConfirmation
import com.example.nutritiontracker.ui.theme.ScreenSize
import com.example.nutritiontracker.ui.theme.Spacing
import com.example.nutritiontracker.ui.theme.colorScheme
import com.example.nutritiontracker.ui.theme.screenSize
import com.example.nutritiontracker.ui.utils.currentLocalDate
import com.example.nutritiontracker.ui.utils.formatWith
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.time.ExperimentalTime
import androidx.compose.material3.NavigationBarItem as M3NavigationBarItem

data class DrawerRequirementProps(
    val drawerState: DrawerState,
    val coroutineScope: CoroutineScope,
)

@OptIn(ExperimentalTime::class)
@Preview
@Composable
fun MainPage(
    modifier: Modifier = Modifier,
    navController: NavHostController? = null,
    snackBarHostState: SnackbarHostState? = null,
    pickedDate: String = currentLocalDate().formatWith(),
    isSelectedFoodsNotEmpty: Boolean? = null,
    onResetSelectedFoods: () -> Unit = {},
    showChrome: Boolean = true,
    content: @Composable (PaddingValues) -> Unit = {},
) {
    val isMobile = screenSize == ScreenSize.MOBILE

    when {
        !showChrome || isMobile -> {
            MainScaffold(
                modifier = modifier,
                navController = navController,
                snackBarHostState = snackBarHostState,
                pickedDate = pickedDate,
                isSelectedFoodsNotEmpty = isSelectedFoodsNotEmpty,
                onResetSelectedFoods = onResetSelectedFoods,
                showChrome = showChrome,
                content = content,
            )
        }

        else -> {
            val drawerRequirementProps = DrawerRequirementProps(
                drawerState = rememberDrawerState(initialValue = DrawerValue.Closed),
                coroutineScope = rememberCoroutineScope(),
            )
            ModalNavigationDrawer(
                drawerState = drawerRequirementProps.drawerState,
                drawerContent = {
                    ModalDrawerSheet {
                        Text("Drawer title", modifier = Modifier.padding(Spacing.m))
                        HorizontalDivider()
                        NavigationDrawerItem(
                            label = { Text(text = "Drawer Item") },
                            selected = false,
                            onClick = { },
                        )
                    }
                },
            ) {
                MainScaffold(
                    modifier = modifier,
                    navController = navController,
                    snackBarHostState = snackBarHostState,
                    drawerProps = drawerRequirementProps,
                    pickedDate = pickedDate,
                    isSelectedFoodsNotEmpty = isSelectedFoodsNotEmpty,
                    onResetSelectedFoods = onResetSelectedFoods,
                    showChrome = true,
                    content = content,
                )
            }
        }
    }
}

@OptIn(ExperimentalTime::class)
@Composable
private fun MainScaffold(
    modifier: Modifier = Modifier,
    navController: NavHostController? = null,
    snackBarHostState: SnackbarHostState? = null,
    drawerProps: DrawerRequirementProps? = null,
    pickedDate: String = currentLocalDate().formatWith(),
    isSelectedFoodsNotEmpty: Boolean? = null,
    onResetSelectedFoods: () -> Unit = {},
    showChrome: Boolean = true,
    content: @Composable (PaddingValues) -> Unit = {},
) {
    var pendingRoute by remember { mutableStateOf<String?>(null) }

    val showFoodConfirmationDialog =
        isSelectedFoodsNotEmpty == true && pendingRoute != null

    fun navigateTo(route: String) {
        val currentDestinationRoute = navController?.currentBackStackEntry?.destination?.route
        val normalizedCurrentRoute = currentDestinationRoute?.let { current ->
            when {
                current.startsWith(FoodPath.FOOD_LIST_BASE) -> FoodPath.createFoodListRoute(
                    consumedAt = pickedDate,
                    mealType = MealType.UNSPECIFIED.label,
                )

                else -> current
            }
        }

        val targetRoute = when {
            route.startsWith(FoodPath.FOOD_LIST_BASE) -> FoodPath.createFoodListRoute(
                consumedAt = pickedDate,
                mealType = MealType.UNSPECIFIED.label,
            )

            else -> route
        }
        if (normalizedCurrentRoute == targetRoute) return

        if (isSelectedFoodsNotEmpty == true) {
            pendingRoute = targetRoute
        } else {
            navController?.navigate(targetRoute) {
                launchSingleTop = true
            }
        }
    }

    fun confirmNavigation() {
        onResetSelectedFoods()

        pendingRoute?.let { route ->
            navController?.navigate(route) {
                launchSingleTop = true
            }
        }

        pendingRoute = null
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = {
            snackBarHostState?.let { SnackbarHost(it) }
        },
        topBar = {
            if (showChrome) {
                AdaptiveTopBar(
                    navController = navController,
                    drawerProps = drawerProps,
                )
            }
        },
        bottomBar = {
            if (showChrome && screenSize == ScreenSize.MOBILE) {
                navController?.let { controller ->
                    BottomNavBar(
                        navController = controller,
                        onNavBarItemPressed = ::navigateTo,
                    )
                }
            }
        },
    ) { innerPadding ->
        val contentPadding = if (showChrome) innerPadding else PaddingValues(Spacing.none)
        content(contentPadding)

        if (showFoodConfirmationDialog) {
            FoodSelectionConfirmation(
                object : DialogEvent {
                    override fun onDismissRequest() {
                        pendingRoute = null
                    }

                    override fun onConfirm() {
                        confirmNavigation()
                    }
                }
            )
        }
    }
}

data class TopAppBarComponents(
    val navigationIcon: @Composable (() -> Unit)? = null,
    val title: @Composable () -> Unit,
    val actions: @Composable (() -> Unit)? = null,
)

@OptIn(ExperimentalMaterial3Api::class)
@Preview
@Composable
private fun AdaptiveTopBar(
    navController: NavHostController? = null,
    drawerProps: DrawerRequirementProps? = null,
) {
    val navBackStackEntry = navController?.currentBackStackEntryAsState()?.value
    val currentRoute = navBackStackEntry?.destination?.route

    val components = when {
        currentRoute == HomePath.HOME -> TopAppBarComponents(
            title = { Text("Home") },
            actions = {
                IconButton(onClick = {}) {
                    Icon(Icons.Default.Settings, contentDescription = "settings_button")
                }
            },
        )

        currentRoute?.startsWith(FoodPath.FOOD_LIST_BASE) == true -> TopAppBarComponents(
            title = { Text("Food List") }
        )

        currentRoute == MainNavigation.USER_PROFILE.route -> TopAppBarComponents(
            title = { Text("Profile") }
        )

        currentRoute == ConsumeLogNav.CONSUME_LIST -> TopAppBarComponents(
            title = { Text("Consume Logs") }
        )

        else -> TopAppBarComponents({}, {}, {})
    }

    TopAppBar(
        title = {
            drawerProps?.let {
                val (drawerState, coroutineScope) = it
                Icon(
                    Icons.Default.Menu,
                    modifier = Modifier.clickable {
                        coroutineScope.launch {
                            drawerState.apply {
                                if (isClosed) open() else close()
                            }
                        }
                    },
                    contentDescription = "side_bar_menu",
                )
            }
            if (navController != null && drawerProps == null) {
                components.title()
            }
        },
        actions = { components.actions?.invoke() },
    )
}

@Composable
private fun BottomNavBar(
    onNavBarItemPressed: (currentRoute: String) -> Unit = {},
    navController: NavHostController,
) {
    NavigationBar(containerColor = colorScheme.surfaceContainer) {
        MainNavigation.entries.forEach { entry ->
            val props = entry.toMainNavigationProps(navController)
            M3NavigationBarItem(
                selected = props.selected,
                label = { Text(props.label) },
                onClick = { onNavBarItemPressed(props.route) },
                icon = {
                    Icon(
                        props.icon,
                        contentDescription = "main_bottom_nav_bar_${props.label.lowercase()}",
                    )
                },
            )
        }
    }
}



