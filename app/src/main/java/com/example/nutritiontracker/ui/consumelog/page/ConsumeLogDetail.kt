package com.example.nutritiontracker.ui.consumelog.page

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import com.example.nutritiontracker.R
import com.example.nutritiontracker.domain.model.ConsumeLog
import com.example.nutritiontracker.domain.model.GroupedConsumeLog
import com.example.nutritiontracker.domain.model.MealType
import com.example.nutritiontracker.domain.model.NutrientsSubTotal
import com.example.nutritiontracker.domain.model.nutrientsSubTotal
import com.example.nutritiontracker.ui.ListPagingSection
import com.example.nutritiontracker.ui.components.Chip
import com.example.nutritiontracker.ui.components.Dropdown
import com.example.nutritiontracker.ui.components.DropdownItemProps
import com.example.nutritiontracker.ui.components.FilledChipStyle
import com.example.nutritiontracker.ui.components.LoadingLottieAnimation
import com.example.nutritiontracker.ui.components.MealTypeSelectionChip
import com.example.nutritiontracker.ui.components.Menu
import com.example.nutritiontracker.ui.components.MenuItem
import com.example.nutritiontracker.ui.components.MultiSelectOptions
import com.example.nutritiontracker.ui.components.SelectableItemsWrapper
import com.example.nutritiontracker.ui.components.SelectableState
import com.example.nutritiontracker.ui.components.SelectionMode
import com.example.nutritiontracker.ui.components.defaultColor
import com.example.nutritiontracker.ui.components.rememberAnimatedState
import com.example.nutritiontracker.ui.components.rememberSelectableState
import com.example.nutritiontracker.ui.components.selectableItem
import com.example.nutritiontracker.ui.consumelog.components.PersonalConsumeAnalytics
import com.example.nutritiontracker.ui.consumelog.model.ConsumeLogUiState
import com.example.nutritiontracker.ui.consumelog.viewmodel.ConsumeLogDetailViewModel
import com.example.nutritiontracker.ui.consumelog.viewmodel.TimeRangeFilterInDays
import com.example.nutritiontracker.ui.food.components.FoodCard
import com.example.nutritiontracker.ui.theme.LocalSnackBarHost
import com.example.nutritiontracker.ui.theme.Spacing
import com.example.nutritiontracker.ui.theme.colorScheme
import com.example.nutritiontracker.ui.theme.extended
import com.example.nutritiontracker.ui.theme.extendedColorScheme
import com.example.nutritiontracker.ui.theme.typography
import com.example.nutritiontracker.ui.utils.composable.MutationState
import com.example.nutritiontracker.ui.utils.composable.plus
import com.example.nutritiontracker.ui.utils.composable.sidedBorder
import com.example.nutritiontracker.ui.utils.composable.withStyle
import com.example.nutritiontracker.ui.utils.currentLocalDate
import com.example.nutritiontracker.ui.utils.formatCurrentDateWithContext
import com.example.nutritiontracker.ui.utils.toLocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlin.collections.set
import kotlin.math.abs
import kotlin.time.ExperimentalTime

@Composable
fun String.consumeLogHeaderDisplay(context: Context = LocalContext.current): String? {
    if (this.isBlank()) return null
    return try {
        val date = this.toLocalDate().formatCurrentDateWithContext(context).split(" ")
        require(date.size >= 3)

        date.reduceIndexed { index, acc, str ->
            val formattedStr = if (index == 1) str.take(3) else str
            "$acc $formattedStr"
        }

    } catch (_: Exception) {
        null
    }
}

private const val TOTAL_DAY_IN_MONTH = 30

fun Int.text(): String {
    //TODO: Replace the Time Unit (day/month/year) with Resource String
    return when {
        this > 365 -> "${this / 365} Year"
        this > TOTAL_DAY_IN_MONTH -> "${this / TOTAL_DAY_IN_MONTH} Month"
        else -> "$this Day"
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConsumeLogDetail(
    viewModel: ConsumeLogDetailViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {}
) {
    val personalConsumeLogsFilter =
        viewModel.personalConsumeLogsFilter.collectAsStateWithLifecycle()

    val snackBarState = LocalSnackBarHost.current
    val selectableState =
        rememberSelectableState(initialValue = emptySet<GroupedConsumeLog>())

    LaunchedEffect(Unit) {
        viewModel.eventMutation.collectLatest { mutationState ->
            when (mutationState) {
                is MutationState.Error -> {
                    if (selectableState.selectionMode == SelectionMode.SINGLE) {
                        snackBarState.showSnackbar(
                            message = mutationState.error.message ?: "Unknown"
                        )
                    }
                }

                is MutationState.Success<*> -> {
                    if (selectableState.selectionMode == SelectionMode.BULK) {
                        selectableState.resetState()
                    }
                    snackBarState.showSnackbar("Success Delete")
                }

                else -> return@collectLatest
            }
        }
    }


    var showBottomSheet by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(Spacing.s)) {
        ConsumeLogHeader(
            modifier = Modifier.padding(top = Spacing.m, start = Spacing.m, end = Spacing.m),
            selectedFilterValues = personalConsumeLogsFilter.value.selectedTimeFilterValues.text(),
            onTimeRangeFilterChange = { updatedValue ->
                viewModel.onSelectedTimeFilterValues(updatedValue)
            },
            onSelectedMealTypeValuesChange = { updatedMealTypes ->
                if (updatedMealTypes.isEmpty()) return@ConsumeLogHeader

                viewModel.onSelectedMealTypesChange(updatedMealTypes)
            }
        )
        PersonalConsumeAnalytics(modifier = Modifier.padding(horizontal = Spacing.m))
        PersonalConsumeList(
            consumeLogs = viewModel.consumeLogsFlow,
            selectableState = selectableState,
            selectedFilterValues = personalConsumeLogsFilter.value.selectedTimeFilterValues
        )
    }
}

@Composable
internal fun ConsumeLogHeader(
    modifier: Modifier = Modifier,
    selectedFilterValues: String = TimeRangeFilterInDays.first().text(),
    selectedMealTypeValues: List<MealType> = emptyList(),
    onSelectedMealTypeValuesChange: (List<MealType>) -> Unit = {},
    onTimeRangeFilterChange: (Int) -> Unit = {}
) {

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Spacing.s)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(Spacing.s),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "A complete record of your daily nutritional intake",
                style = typography.titleSmall,
                modifier = Modifier.weight(1.5f)
            )
            Dropdown(
                modifier = Modifier.weight(1f),
                selectedLabel = selectedFilterValues,
                items = TimeRangeFilterInDays.map { day ->
                    DropdownItemProps(
                        itemLabel = day.text(),
                        onClick = {
                            onTimeRangeFilterChange(day)
                        }
                    )
                },
                prefixIcon = {
                    Icon(Icons.Default.CalendarToday, contentDescription = "date_filter_icon")
                }
            )
        }
        MultiSelectOptions(
            items = MealType.entries,
            initialSelectedValues = selectedMealTypeValues,
            onValuesChanged = onSelectedMealTypeValuesChange,
            scrollable = true,
        ) { mealType, selected ->
            MealTypeSelectionChip(
                mealType = mealType,
                selected = selected
            )
        }
    }
}

@OptIn(ExperimentalTime::class)
@Composable
internal fun PersonalConsumeList(
    innerPadding: PaddingValues = PaddingValues.Zero,
    selectedFilterValues: Int,
    selectableState: SelectableState<GroupedConsumeLog>,
    consumeLogs: Flow<PagingData<ConsumeLogUiState>>
) {
    val consumeLogLazyItems = consumeLogs.collectAsLazyPagingItems()


    val leadingItemText = { consumedAt: String ->
        val parsedString = try {
            consumedAt.toLocalDate()
        } catch (_: Exception) {
            null
        }

        parsedString?.let { _ ->
            "Hari " + when {
                listOf(
                    parsedString.day == currentLocalDate().day,
                    parsedString.month == currentLocalDate().month,
                    parsedString.year == currentLocalDate().year,
                ).all { it } -> "ini"

                else -> "ke - ${abs(currentLocalDate().day - parsedString.day)}"
            }
        }
    }

    SelectableItemsWrapper(initialState = selectableState, floatingButton = {
        Button(
            modifier = Modifier.padding(bottom = Spacing.m),
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.outlinedButtonColors()
                .copy(
                    contentColor = colorScheme.onSurface,
                    containerColor = colorScheme.surface
                ),
            border = BorderStroke(1.dp, extendedColorScheme.error),
            onClick = {

            },
        ) {
            Text("Delete Item")
        }
    }) {
        ListPagingSection(
            modifier = Modifier.fillMaxSize(),
            paddingValues = innerPadding + PaddingValues(Spacing.s),
            pagingItems = consumeLogLazyItems,
            itemKey = { consumeLogStatus -> consumeLogStatus.id },
            loadingContent = {
                LoadingLottieAnimation(resId = R.raw.food_loading)
            },
            initialDataError = {
                Text("Initial Data Error")
            }) { index, consumeLog ->
            val consumeLogs = consumeLog.groupedConsumeLog
            val animatedState = rememberAnimatedState()
            val expanded = animatedState.degrees >= 180
            Column(
                modifier = Modifier
                    .sidedBorder(),
                verticalArrangement = Arrangement.spacedBy(Spacing.s)
            ) {

                //TODO: fix the selectable mode on SelectableState later
                GroupedConsumeLogItemTitle(
                    modifier = Modifier.selectableItem(
                        selectableState = selectableState,
                        item = consumeLogs,
                        additionalCondition = false,
                        onItemClick = {
                            if (!selectableState.isSelectableMode) {
                                animatedState.onClick()
                            }
                        }
                    ),
                    leadingText = leadingItemText.invoke(consumeLogs.consumedAt) ?: "",
                    date = consumeLogs.consumedAt.consumeLogHeaderDisplay(),
                    nutrients = consumeLogs.consumes.nutrientsSubTotal(),
                    expanded = expanded
                )

                GroupedConsumeLogItemContent(consumes = consumeLogs.consumes, expanded = expanded)
            }
        }
    }
}


@Composable
fun GroupedConsumeLogItemTitle(
    modifier: Modifier = Modifier,
    leadingText: String,
    expanded: Boolean,
    date: String?,
    nutrients: NutrientsSubTotal,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(if (expanded) Color.Black.copy(alpha = 0.1f) else Color.Unspecified)
            .padding(Spacing.s + Spacing.xs),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = buildAnnotatedString {
            withStyle(
                style = typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = colorScheme.primary
            ) {
                append("$leadingText\t\t")
            }
            date?.let {
                withStyle(
                    style = typography.titleMedium,
                    color = colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                ) {
                    append(date)
                }
            }
        })

        Chip(
            colors = FilledChipStyle.defaultColor().copy(
                backgroundColor = colorScheme.surfaceContainer,
                contentColor = colorScheme.surfaceTint
            ),
            radius = 16.dp
        ) {
            Text(
                "${nutrients.calories}/ 2000 kkal",
                style = typography.labelMedium.copy(fontWeight = FontWeight.Bold)
            )
        }


        Menu(
            menuItems = listOf(
                MenuItem(
                    title = "Delete",
                    icon = Icons.Default.Delete,
                    isDestructive = true,
                ),
                MenuItem(
                    title = "Add"
                )
            ),
        ) {
            Icon(Icons.Default.MoreVert, contentDescription = "single_action")
        }


    }
}

@Composable
internal fun GroupedConsumeLogItemContent(
    consumes: List<ConsumeLog>,
    expanded: Boolean,
) {
    AnimatedVisibility(expanded, modifier = Modifier.fillMaxHeight()) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
            consumes.forEach { consume ->
                val food = consume.consumeLogDetail.food
                FoodCard(food = food, action = {})
            }
        }
    }
}
