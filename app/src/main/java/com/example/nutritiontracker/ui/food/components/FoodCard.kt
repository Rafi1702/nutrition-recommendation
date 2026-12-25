package com.example.nutritiontracker.ui.food.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement.spacedBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import com.example.nutritiontracker.R
import com.example.nutritiontracker.data.mocks.MOCK_FOODS
import com.example.nutritiontracker.domain.model.Food
import com.example.nutritiontracker.domain.model.MacroNutrients
import com.example.nutritiontracker.domain.model.MacroType
import com.example.nutritiontracker.ui.components.Chip
import com.example.nutritiontracker.ui.home.components.colors
import com.example.nutritiontracker.ui.theme.NutritionTrackerTheme
import com.example.nutritiontracker.ui.theme.colorScheme
import com.example.nutritiontracker.ui.theme.typography
import kotlin.math.roundToInt

@Preview(showBackground = true)
@Composable
private fun FoodCardPreview() {
    NutritionTrackerTheme {
        FoodCard(
            food = MOCK_FOODS[0],
            action = {}
        )
    }
}

@Composable
internal fun MacroChips(
    macros: List<MacroNutrients>,
    modifier: Modifier = Modifier
) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = spacedBy(4.dp),
        verticalArrangement = spacedBy(4.dp)
    ) {
        macros.forEach { macro ->
            val (type, serve) = macro
            val macroColors = type.colors()
            Chip(
                radius = 12.dp,
                color = macroColors.container,
                contentColor = macroColors.onContainer
            ) {
                Text(
                    text = "${serve.roundToInt()}g ${stringResource(type.label)}",
                    modifier = Modifier.padding(vertical = 2.dp, horizontal = 6.dp),
                    style = typography.labelSmall
                )
            }
        }
    }
}

@Composable
internal fun FoodCard(
    modifier: Modifier = Modifier,
    name: String,
    totalCalories: Int,
    macros: List<MacroNutrients>,
    portionGrams: Float? = null,
    isLoading: Boolean = false,
    action: (() -> Unit)? = null,
    onAddClick: (() -> Unit)? = null
) {
    val totalCaloriesLabel = stringResource(R.string.total_calories_unit)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(
            containerColor = colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SubcomposeAsyncImage(
                    model = name,
                    contentDescription = name,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(10.dp)),
                    contentScale = ContentScale.Crop,
                    loading = {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(colorScheme.primaryContainer.copy(alpha = 0.4f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Fastfood,
                                contentDescription = null,
                                tint = colorScheme.primary
                            )
                        }
                    },
                    error = {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(colorScheme.primaryContainer.copy(alpha = 0.4f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Fastfood,
                                contentDescription = null,
                                tint = colorScheme.primary
                            )
                        }
                    }
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = spacedBy(4.dp)
                ) {
                    Text(
                        text = name,
                        style = typography.titleMedium.copy(
                            color = colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold
                        )
                    )

                    Row(
                        horizontalArrangement = spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "$totalCalories $totalCaloriesLabel",
                            style = typography.labelLarge.copy(
                                color = colorScheme.secondary,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                        portionGrams?.takeIf { it > 0f }?.let { grams ->
                            Text(
                                text = "• ${grams.roundToInt()}g",
                                style = typography.labelLarge.copy(
                                    color = colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                            )
                        }
                    }

                    MacroChips(macros = macros)
                }

                action?.let {
                    Icon(
                        Icons.Default.MoreVert,
                        contentDescription = "food_card_action",
                        modifier = Modifier
                            .align(Alignment.Top)
                            .clickable {
                                action()
                            }
                    )
                }
            }
            onAddClick?.let {
                FilledTonalButton(
                    onClick = onAddClick,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = colorScheme.primaryContainer,
                        contentColor = colorScheme.onPrimaryContainer
                    )
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = colorScheme.onPrimaryContainer,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Row(
                            horizontalArrangement = spacedBy(
                                8.dp,
                                Alignment.CenterHorizontally
                            ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddCircleOutline,
                                contentDescription = "add",
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = stringResource(R.string.add_to_consume_log),
                                style = typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun FoodCard(
    name: String,
    totalCalories: Int,
    carbs: Double,
    protein: Double,
    fat: Double,
    modifier: Modifier = Modifier,
    portionGrams: Float? = null,
    onAddClick: (() -> Unit)? = null
) {
    FoodCard(
        name = name,
        totalCalories = totalCalories,
        macros = listOf(
            MacroNutrients(MacroType.CARBS, carbs),
            MacroNutrients(MacroType.PROTEIN, protein),
            MacroNutrients(MacroType.FAT, fat)
        ),
        modifier = modifier,
        portionGrams = portionGrams,
        onAddClick = onAddClick
    )
}


@Composable
internal fun FoodCard(
    modifier: Modifier = Modifier,
    food: Food,
    portionGrams: Float? = null,
    isLoading: Boolean = false,
    action: (() -> Unit)? = null,
    onAddClick: (() -> Unit)? = null
) {
    FoodCard(
        name = food.name,
        totalCalories = food.totalCalories,
        macros = food.macros,
        modifier = modifier,
        portionGrams = portionGrams,
        isLoading = isLoading,
        action = action,
        onAddClick = onAddClick
    )
}

@Composable
internal fun FoodCardName(title: String) {
    Text(
        text = title,
        style = typography.titleMedium.copy(
            color = colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold
        )
    )
}

