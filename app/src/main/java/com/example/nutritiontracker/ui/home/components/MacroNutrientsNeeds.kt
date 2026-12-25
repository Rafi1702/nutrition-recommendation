package com.example.nutritiontracker.ui.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.nutritiontracker.R
import com.example.nutritiontracker.domain.model.MacroType
import com.example.nutritiontracker.ui.theme.NutritionTrackerTheme
import com.example.nutritiontracker.ui.theme.Spacing
import com.example.nutritiontracker.ui.theme.colorScheme
import com.example.nutritiontracker.ui.theme.typography
import com.example.nutritiontracker.ui.utils.composable.withStyle

data class MacroColors(
    val main: Color,
    val container: Color,
    val onContainer: Color
)

@Composable
fun MacroType.colors(): MacroColors = when (this) {
    MacroType.PROTEIN -> MacroColors(
        main = colorScheme.tertiary,
        container = colorScheme.tertiaryContainer,
        onContainer = colorScheme.onTertiaryContainer
    )

    MacroType.CARBS -> MacroColors(
        main = colorScheme.primary,
        container = colorScheme.primaryContainer,
        onContainer = colorScheme.onPrimaryContainer
    )

    MacroType.FAT -> MacroColors(
        main = colorScheme.secondary,
        container = colorScheme.secondaryContainer,
        onContainer = colorScheme.onSecondaryContainer
    )
}

@Composable
fun MacroType.Icon(modifier: Modifier = Modifier) {
    val iconVector = when (this) {
        MacroType.PROTEIN -> R.drawable.ic_protein_logo
        MacroType.CARBS -> R.drawable.ic_carbs_logo
        MacroType.FAT -> R.drawable.ic_fat_logo
    }
    Icon(
        painter = painterResource(iconVector),
        contentDescription = "${this.name}-icon",
        modifier = modifier.size(Spacing.m),
        tint = this.colors().main
    )
}


@Preview(showBackground = true)
@Composable
private fun MacroNutrientsNeedPreview() {
    NutritionTrackerTheme {
        FlowRow(
            modifier = Modifier.padding(Spacing.m),
            horizontalArrangement = Arrangement.spacedBy(Spacing.s + Spacing.xs),
            verticalArrangement = Arrangement.spacedBy(Spacing.m)
        ) {
            MacroNutrientsNeed(
                label = MacroType.PROTEIN,
                current = 45f,
                target = 120f,
                unit = "g"
            )
            MacroNutrientsNeed(
                label = MacroType.CARBS,
                current = 150f,
                target = 250f,
                unit = "g"
            )
            MacroNutrientsNeed(
                label = MacroType.FAT,
                current = 30f,
                target = 65f,
                unit = "g"
            )
        }
    }
}

@Composable
internal fun MacroNutrientsNeed(
    label: MacroType,
    current: Float,
    target: Float,
    unit: String,
    modifier: Modifier = Modifier
) {
    val macroColors = label.colors()

    Card(
        modifier = modifier
            .sizeIn(maxWidth = 130.dp)
            .clip(RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(
            containerColor = macroColors.container.copy(alpha = 0.4f)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.height(IntrinsicSize.Min),
        ) {
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .background(macroColors.main)
                    .fillMaxHeight()
            )
            Column(
                modifier = Modifier.padding(Spacing.s + Spacing.xs),
                verticalArrangement = Arrangement.spacedBy(Spacing.xs + Spacing.xxs)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(label.label),
                        style = typography.labelMedium.copy(
                            color = colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    label.Icon()
                }
                Text(text = buildAnnotatedString {
                    withStyle(
                        style = typography.headlineSmall,
                        color = colorScheme.onSurface
                    ) {
                        append(current.toInt().toString())
                    }

                    withStyle(
                        style = typography.labelSmall,
                        color = colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    ) {
                        append("/${target.toInt()}$unit")
                    }
                })
                val remaining = (target - current).toInt().coerceAtLeast(0)
                Text(
                    text = "Sisa $remaining$unit",
                    style = typography.bodySmall.copy(color = colorScheme.onSurfaceVariant)
                )
                LinearProgressIndicator(
                    progress = { (current / target).coerceIn(0f, 1f) },
                    color = macroColors.main,
                    trackColor = macroColors.container,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                )
            }
        }
    }
}
