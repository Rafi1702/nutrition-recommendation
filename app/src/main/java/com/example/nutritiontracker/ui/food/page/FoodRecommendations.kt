package com.example.nutritiontracker.ui.food.page

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.nutritiontracker.R
import com.example.nutritiontracker.domain.model.FoodGroup
import com.example.nutritiontracker.domain.model.GroupedRecommendationFood
import com.example.nutritiontracker.domain.model.MealType
import com.example.nutritiontracker.domain.model.RecommendationFood
import com.example.nutritiontracker.domain.model.UserDailyNeeds
import com.example.nutritiontracker.ui.components.Dropdown
import com.example.nutritiontracker.ui.components.DropdownItemProps
import com.example.nutritiontracker.ui.components.rememberAnimatedState
import com.example.nutritiontracker.ui.food.components.FoodCard
import com.example.nutritiontracker.ui.food.viewmodel.FoodRecommendationViewModel
import com.example.nutritiontracker.ui.theme.Spacing
import com.example.nutritiontracker.ui.theme.colorScheme
import com.example.nutritiontracker.ui.theme.extendedColorScheme
import com.example.nutritiontracker.ui.theme.typography
import com.example.nutritiontracker.ui.theme.userProfile
import com.example.nutritiontracker.ui.utils.composable.QueryState
import com.example.nutritiontracker.ui.utils.composable.sidedBorder
import kotlinx.coroutines.flow.StateFlow
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FoodRecommendationsPage(
    modifier: Modifier = Modifier,
    viewModel: FoodRecommendationViewModel = hiltViewModel(),
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Food Recommendation",
                        style = LocalTextStyle.current.copy(color = colorScheme.onSurface),
                    )
                },
            )
        },
    ) { innerPadding ->
        val dailyNeeds = userProfile?.data?.needs ?: UserDailyNeeds()
        FoodRecommendationsContent(
            foodRecommendationListState = viewModel.uiState,
            userDailyNeeds = dailyNeeds,
            onRetry = viewModel::getFoodRecommendation,
            modifier = Modifier
                .padding(innerPadding)
                .padding(horizontal = Spacing.s),
        )
    }
}


enum class FoodRecommendationsFilter {
    ALL,
    ONLY_RECOMMENDED;

    @Composable
    fun label(): String {
        val resources = stringArrayResource(R.array.food_recommendation_filter)
        return try {
            when (this) {
                ALL -> resources[0]
                ONLY_RECOMMENDED -> resources[1]
            }
        } catch (_: IndexOutOfBoundsException) {
            "Placeholder"
        }
    }
}


@Composable
internal fun FoodRecommendationsContent(
    modifier: Modifier = Modifier,
    foodRecommendationListState: StateFlow<QueryState<GroupedRecommendationFood>>,
    userDailyNeeds: UserDailyNeeds = UserDailyNeeds(),
    onRetry: () -> Unit = {},
) {
    val foodRecommendationListItems = foodRecommendationListState.collectAsStateWithLifecycle()

    var selectedFilter by remember { mutableStateOf(FoodRecommendationsFilter.ALL) }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(bottom = Spacing.m),
        verticalArrangement = Arrangement.spacedBy(Spacing.s),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.s)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Food Filter :", style = typography.titleMedium)
                Dropdown(
                    items = FoodRecommendationsFilter.entries.map { filter ->
                        DropdownItemProps(
                            itemLabel = filter.label(),
                        )
                    },
                    selectedLabel = selectedFilter.label(),
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(color = colorScheme.surface)
                    .padding(Spacing.s),
                horizontalArrangement = Arrangement.spacedBy(Spacing.s),
            ) {
                Icon(
                    Icons.Default.Info,
                    contentDescription = "food_recommendation_information",
                )
                Text("Based on XXXX food is containing xx% carbs, xx% proteins, xx% fats")
            }
        }

        when (val state = foodRecommendationListItems.value) {
            is QueryState.Initial, is QueryState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = Spacing.l),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(32.dp))
                }
            }

            is QueryState.Error -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = Spacing.l, horizontal = Spacing.s),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(Spacing.s),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_error_system),
                        contentDescription = "Error",
                        modifier = Modifier.size(32.dp),
                        tint = extendedColorScheme.error,
                    )
                    Text(
                        text = state.error.message ?: "Failed to load recommendations",
                        style = typography.bodyMedium.copy(color = extendedColorScheme.error),
                    )
                    TextButton(onClick = onRetry) {
                        Text("Retry")
                    }
                }
            }

            is QueryState.Success -> {
                MealType.entries.forEach { mealType ->
                    if (mealType == MealType.UNSPECIFIED) return@forEach
                    FoodRecommendationExpansionTile(
                        title = mealType.label,
                        mealCalories = userDailyNeeds[mealType],
                        foodRecommendations = state.data[mealType],
                        initiallyExpanded = mealType == MealType.BREAKFAST,
                    )
                }
            }
        }
    }
}


@Composable
private fun FoodGroup.label(): String? {
    val resources = stringArrayResource(R.array.food_plate)
    return when (this) {
        FoodGroup.MAIN_DISH -> resources.getOrElse(0) { name }
        FoodGroup.SIDE_DISH -> resources.getOrElse(1) { name }
        FoodGroup.VEGGIE -> resources.getOrElse(2) { name }
        FoodGroup.FRUIT -> resources.getOrElse(3) { name }
        else -> null
    }
}

private val FOOD_GROUP_DISPLAY_ORDER = listOf(
    FoodGroup.MAIN_DISH,
    FoodGroup.SIDE_DISH,
    FoodGroup.VEGGIE,
    FoodGroup.FRUIT,
)

@Composable
private fun FoodRecommendationExpansionTile(
    modifier: Modifier = Modifier,
    title: String,
    mealCalories: Float,
    foodRecommendations: Map<FoodGroup, List<RecommendationFood>>,
    initiallyExpanded: Boolean = false,
) {
    val animationState = rememberAnimatedState(initialVisible = initiallyExpanded)
    Column(
        modifier = modifier
            .sidedBorder(drawBottom = true, drawTop = true)
            .fillMaxWidth(),
        verticalArrangement = Arrangement.Center,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    animationState.onClick()
                }
                .padding(horizontal = Spacing.s, vertical = Spacing.m),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(title, style = typography.titleMedium)
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                modifier = Modifier.rotate(animationState.degrees),
                contentDescription = "meal_recommendation_tile",
            )
        }
        FoodRecommendationList(
            mealCalories = mealCalories,
            foodRecommendations = foodRecommendations,
            expanded = animationState.expanded,
        )
    }
}

@Composable
private fun FoodRecommendationList(
    modifier: Modifier = Modifier,
    expanded: Boolean = false,
    mealCalories: Float,
    foodRecommendations: Map<FoodGroup, List<RecommendationFood>>,
) {
    AnimatedVisibility(visible = expanded) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.s)
                .padding(bottom = Spacing.s),
            verticalArrangement = Arrangement.spacedBy(Spacing.m),
        ) {
            FOOD_GROUP_DISPLAY_ORDER.forEach { foodGroup ->
                val items = foodRecommendations[foodGroup].orEmpty()
                val percentageLabel = "${(foodGroup.percentage * 100).roundToInt()}%"
                val allocatedCalories = foodGroup.allocatedCalories(mealCalories)
                val allocationLabel = if (allocatedCalories > 0f) {
                    "$percentageLabel • ${allocatedCalories.roundToInt()} kcal"
                } else {
                    percentageLabel
                }
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(Spacing.s),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        foodGroup.label()?.let { label ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(Spacing.s),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = label,
                                    style = typography.titleSmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        color = colorScheme.primary,
                                    ),
                                )
                                Text(
                                    text = allocationLabel,
                                    style = typography.labelSmall.copy(
                                        color = colorScheme.onSurfaceVariant,
                                    ),
                                )
                            }
                        }

                        Text(
                            text = "${items.size}",
                            style = typography.labelMedium.copy(
                                color = colorScheme.onSurfaceVariant,
                            ),
                        )
                    }
                    if (items.isEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = Spacing.xs),
                            horizontalArrangement = Arrangement.spacedBy(Spacing.s),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_empty_state),
                                contentDescription = "No data",
                                modifier = Modifier.size(18.dp),
                                tint = colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            )
                            Text(
                                text = "No recommendations",
                                style = typography.labelMedium.copy(
                                    color = colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                                ),
                            )
                        }
                    } else {
                        items.forEach { foodRecommendation ->
                            foodRecommendation.food?.let { food ->
                                FoodCard(
                                    food = food,
                                    portionGrams = foodGroup.calculatePortionGrams(
                                        mealCalories = mealCalories,
                                        caloriesPer100g = food.totalCalories,
                                    ),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}