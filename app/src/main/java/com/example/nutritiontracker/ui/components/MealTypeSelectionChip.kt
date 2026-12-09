package com.example.nutritiontracker.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Pending
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.nutritiontracker.domain.model.MealType
import com.example.nutritiontracker.ui.consumelog.components.properties
import com.example.nutritiontracker.ui.theme.NutritionTrackerTheme
import com.example.nutritiontracker.ui.theme.Spacing
import com.example.nutritiontracker.ui.theme.colorScheme
import com.example.nutritiontracker.ui.theme.typography

@Composable
fun MealTypeSelectionChip(
    mealType: MealType,
    selected: Boolean,
    modifier: Modifier = Modifier,
) {
    val mealsProperties = mealType.properties()
    val defaultSelectedBg = colorScheme.primaryContainer
    val defaultSelectedContent = colorScheme.onPrimaryContainer

    val targetBgColor = if (selected) {
        if (mealType == MealType.UNSPECIFIED) defaultSelectedBg else mealsProperties.containerColor
    } else {
        colorScheme.surfaceContainerLow
    }

    val targetContentColor = if (selected) {
        if (mealType == MealType.UNSPECIFIED) defaultSelectedContent else mealsProperties.contentColor
    } else {
        colorScheme.onSurfaceVariant
    }

    val targetBorderColor = if (selected) {
        if (mealType == MealType.UNSPECIFIED) colorScheme.primary.copy(alpha = 0.4f) else mealsProperties.containerColor
    } else {
        colorScheme.outlineVariant.copy(alpha = 0.5f)
    }

    val animatedBgColor by animateColorAsState(
        targetValue = targetBgColor,
        animationSpec = tween(durationMillis = 200),
        label = "chip_bg_color"
    )
    val animatedContentColor by animateColorAsState(
        targetValue = targetContentColor,
        animationSpec = tween(durationMillis = 200),
        label = "chip_content_color"
    )
    val animatedBorderColor by animateColorAsState(
        targetValue = targetBorderColor,
        animationSpec = tween(durationMillis = 200),
        label = "chip_border_color"
    )
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.02f else 1.0f,
        animationSpec = tween(durationMillis = 150),
        label = "chip_scale"
    )

    val icon = when (mealType) {
        MealType.UNSPECIFIED -> Icons.Default.Restaurant
        else -> mealsProperties.icon ?: Icons.Default.Pending
    }

    val labelText = if (mealType == MealType.UNSPECIFIED) "All" else mealType.label

    Surface(
        modifier = modifier.scale(scale),
        shape = RoundedCornerShape(16.dp),
        color = animatedBgColor,
        contentColor = animatedContentColor,
        border = BorderStroke(1.dp, animatedBorderColor),
        shadowElevation = if (selected) 2.dp else 0.dp
    ) {
        Row(
            modifier = Modifier.padding(vertical = Spacing.xs, horizontal = Spacing.s + 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.xs + 2.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(
                        if (selected) animatedContentColor.copy(alpha = 0.15f)
                        else colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = animatedContentColor
                )
            }

            Text(
                text = labelText,
                style = typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = animatedContentColor
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MealTypeSelectionChipSelectedPreview() {
    NutritionTrackerTheme {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MealTypeSelectionChip(mealType = MealType.BREAKFAST, selected = true)
            MealTypeSelectionChip(mealType = MealType.LUNCH, selected = false)
            MealTypeSelectionChip(mealType = MealType.UNSPECIFIED, selected = true)
        }
    }
}
