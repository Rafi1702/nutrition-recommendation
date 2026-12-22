package com.example.nutritiontracker.ui.food.page

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.stringArrayResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import com.example.nutritiontracker.R
import com.example.nutritiontracker.domain.model.GroupedRecommendationFood
import com.example.nutritiontracker.domain.model.MealType
import com.example.nutritiontracker.domain.model.RecommendationFood
import com.example.nutritiontracker.ui.ListSection
import com.example.nutritiontracker.ui.components.Dropdown
import com.example.nutritiontracker.ui.components.DropdownItemProps
import com.example.nutritiontracker.ui.components.rememberAnimatedState
import com.example.nutritiontracker.ui.food.components.FoodCard
import com.example.nutritiontracker.ui.food.viewmodel.FoodRecommendationViewModel
import com.example.nutritiontracker.ui.theme.Spacing
import com.example.nutritiontracker.ui.theme.colorScheme
import com.example.nutritiontracker.ui.theme.typography
import com.example.nutritiontracker.ui.utils.composable.QueryState
import com.example.nutritiontracker.ui.utils.composable.sidedBorder
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FoodRecommendationsPage(
    modifier: Modifier = Modifier,
    viewModel: FoodRecommendationViewModel = hiltViewModel()
) {
    Scaffold(topBar = {
        TopAppBar(title = {
            Text(
                "Food Recommendation",
                style = LocalTextStyle.current.copy(color = colorScheme.onSurface)
            )
        })
    }) { innerPadding ->
        FoodRecommendationsContent(
            foodRecommendation = viewModel.foodsRecommendation,
            foodRecommendationListState = viewModel.uiState,
            modifier = Modifier
                .padding(innerPadding)
                .padding(horizontal = Spacing.s)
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
    foodRecommendation: Flow<PagingData<RecommendationFood>>,
    foodRecommendationListState: StateFlow<QueryState<GroupedRecommendationFood>>
) {
    val foodRecommendationLazyPagingItems = foodRecommendation.collectAsLazyPagingItems()
    val foodRecommendationListItems = foodRecommendationListState.collectAsStateWithLifecycle()

    var selectedFilter by remember { mutableStateOf(FoodRecommendationsFilter.ALL) }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Spacing.s)) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.s)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Food Filter :", style = typography.titleMedium)
                Dropdown(
                    items = FoodRecommendationsFilter.entries.map { filter ->
                        DropdownItemProps(
                            itemLabel = filter.label(),
                        )
                    },
                    selectedLabel = selectedFilter.label()
                )
            }

            Row(
                modifier = Modifier
                    .background(color = colorScheme.surface)
                    .padding(Spacing.s),
                horizontalArrangement = Arrangement.spacedBy(Spacing.s),
            ) {
                Icon(
                    Icons.Default.Info,
                    contentDescription = "food_recommendation_information"
                )
                Text("Based on XXXX food is containing xx% carbs, xx% proteins, xx% fats")
            }
        }

        when (val state = foodRecommendationListItems.value) {
            is QueryState.Success -> {
                MealType.entries.forEach { mealType ->
                    if (mealType == MealType.UNSPECIFIED) return@forEach
                    FoodRecommendationExpansionTile(
                        title = mealType.label,
                        foodRecommendations = state.data[mealType]
                    )
                }
            }

            else -> {}
        }
    }
}


@Composable
private fun FoodRecommendationExpansionTile(
    modifier: Modifier = Modifier,
    title: String,
    foodRecommendations: List<RecommendationFood>
) {
    val animationState = rememberAnimatedState(initialVisible = false)
    Column(
        modifier = modifier
            .sidedBorder(drawBottom = true, drawTop = true)
            .fillMaxWidth()
            .clickable {
                animationState.onClick()
            },
        verticalArrangement = Arrangement.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.s, vertical = Spacing.m),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(title, style = typography.titleMedium)
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                modifier = Modifier.rotate(animationState.degrees),
                contentDescription = "meal_recommendation_tile"
            )
        }
        FoodRecommendationList(
            foodRecommendations = foodRecommendations,
            expanded = animationState.expanded
        )
    }
}

@Composable
private fun FoodRecommendationList(
    modifier: Modifier = Modifier,
    expanded: Boolean = false,
    foodRecommendations: List<RecommendationFood>
) {
    AnimatedVisibility(visible = expanded) {
        Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Spacing.s)) {
            foodRecommendations.forEach { foodRecommendation ->
                foodRecommendation.food?.let { food ->
                    FoodCard(food = food)
                }
            }
        }
    }
}