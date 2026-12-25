package com.example.nutritiontracker.ui.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.nutritiontracker.R
import com.example.nutritiontracker.domain.model.MacroType
import com.example.nutritiontracker.domain.model.NutrientsSubTotal
import com.example.nutritiontracker.domain.model.UserDailyNeeds
import com.example.nutritiontracker.domain.model.UserProfile
import com.example.nutritiontracker.domain.model.createDefaultUserProfile
import com.example.nutritiontracker.ui.components.Chip
import com.example.nutritiontracker.ui.theme.NutritionTrackerTheme
import com.example.nutritiontracker.ui.theme.Spacing
import com.example.nutritiontracker.ui.theme.colorScheme
import com.example.nutritiontracker.ui.theme.typography
import com.example.nutritiontracker.ui.utils.composable.withStyle

@Preview(showBackground = true)
@Composable
private fun UserNeedsCardPreview() {
    NutritionTrackerTheme {
        UserNeedsCard()
    }
}

@Composable
internal fun UserNeedsCard(
    modifier: Modifier = Modifier,
    user: UserProfile = createDefaultUserProfile(),
    nutrientsSubTotal: NutrientsSubTotal = NutrientsSubTotal()
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Spacing.s + Spacing.xs)),
        colors = CardDefaults.cardColors(
            containerColor = colorScheme.primaryContainer.copy(alpha = 0.3f)
        ),
        shape = RoundedCornerShape(Spacing.s + Spacing.xs)
    ) {
        Row(
            modifier = Modifier
                .padding(Spacing.m)
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(Spacing.m),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Spacing.s),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.LocalFireDepartment,
                        contentDescription = null,
                        tint = colorScheme.secondary,
                    )
                    Text(
                        text = stringResource(R.string.user_needs_card_recorded_daily_energy),
                        style = typography.titleMedium.copy(
                            color = colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold,
                        ),
                    )
                }
                EnergyConsumeIndicator(
                    indicatorColor = colorScheme.secondary,
                    trackColor = colorScheme.secondaryContainer,
                    nutrientsSubTotal = nutrientsSubTotal,
                    userNutrientsNeeds = user.nutritionNeeds,
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(Spacing.s),
            ) {
                Chip(
                    radius = Spacing.s + Spacing.xs,
                    color = colorScheme.primaryContainer,
                    contentColor = colorScheme.onPrimaryContainer,
                ) {
                    Text(
                        text = "72.5% ${stringResource(R.string.user_needs_card_recorded_achieved_percentage)}",
                        modifier = Modifier.padding(
                            vertical = Spacing.xs,
                            horizontal = Spacing.s,
                        ),
                        style = typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.user_needs_card_recorded_daily_nutrition),
                                    style = typography.labelMedium.copy(
                                        color = colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                                Text(text = buildAnnotatedString {
                                    withStyle(
                                        style = typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = colorScheme.onSurface
                                    ) {
                                        append("1400")
                                    }

                                    withStyle(
                                        style = typography.labelSmall,
                                        color = colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                    ) {
                                        append("/${user.nutritionNeeds}")
                                    }
                                })
                            }
                            MacroType.entries.forEach { macroType ->
                                MacroProgress(macroType)
                            }
                        }
                    }
            }
        }
    }
}

@Composable
private fun MacroProgress(macroType: MacroType) {
    Column {
        Text(stringResource(macroType.label), style = typography.labelSmall)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.m),
            verticalAlignment = Alignment.CenterVertically
        ) {

            LinearProgressIndicator(
                modifier = Modifier
                    .weight(2f)
                    .height(8.dp),
                progress = { 0.4f }, color = macroType.colors().main,
            )
            macroType.Icon()
        }
    }
}

@Composable
internal fun EnergyConsumeIndicator(
    modifier: Modifier = Modifier,
    nutrientsSubTotal: NutrientsSubTotal,
    userNutrientsNeeds: Int,
    size: Dp = 104.dp,
    indicatorColor: Color = colorScheme.secondary,
    trackColor: Color = colorScheme.secondaryContainer,
) {
    val strokeWidth = Spacing.s
    val innerPadding = strokeWidth + Spacing.s

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(
            progress = { 0.7f },
            modifier = Modifier.fillMaxSize(),
            strokeWidth = strokeWidth,
            strokeCap = StrokeCap.Round,
            gapSize = Spacing.none,
            color = indicatorColor,
            trackColor = trackColor,
        )
        Text(
            text = "${nutrientsSubTotal.calories}/$userNutrientsNeeds ${stringResource(R.string.total_calories_unit)}",
            modifier = Modifier.padding(innerPadding),
            style = typography.labelMedium.copy(
                color = colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
            ),
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
