package com.example.nutritiontracker.ui.consumelog.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DonutLarge
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.nutritiontracker.R
import com.example.nutritiontracker.ui.theme.Spacing
import com.example.nutritiontracker.ui.theme.colorScheme
import com.example.nutritiontracker.ui.theme.typography
import com.example.nutritiontracker.ui.utils.composable.withStyle


@Preview(showBackground = true)
@Composable
private fun PersonalAnalyticsContentIconPreview() {
    PersonalAnalyticsContent(
        title = "Test",
        icon = Icons.Default.Home,
    ) {
        Text("Something/Something")
    }
}

@Preview(showBackground = true)
@Composable
private fun PersonalAnalyticsContentNoIconPreview() {
    PersonalAnalyticsContent(
        title = "Test No Icon",
    ) {
        Text("Something/Something")
    }
}


@Composable
private fun PersonalAnalyticsContent(
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    iconColor: Color = Color.Unspecified,
    title: String,
    labelContent: (@Composable ColumnScope.() -> Unit)? = null
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.SpaceBetween) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(Spacing.xxs),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(24.dp)) {
                icon?.let {
                    Icon(
                        icon,
                        tint = iconColor,
                        contentDescription = "${title}_analytics_icon",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

            }
            Text(title, style = typography.titleSmall)
        }

        Spacer(modifier = Modifier.height(Spacing.xs))

        labelContent?.invoke(this)
    }
}


@Preview(showBackground = true)
@Composable
private fun PersonalConsumeAnalyticsPreview() {
    PersonalConsumeAnalytics()
}

@Composable
private fun AnalyticsLabelContent(target: Int, currentTargetValue: Int, suffixUnit: String) {
    Text(text = buildAnnotatedString {
        withStyle(
            style = typography.headlineSmall,
            color = colorScheme.onSurface
        ) {
            append("$currentTargetValue")
        }

        withStyle(
            style = typography.labelSmall,
            color = colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
        ) {
            append("/${target}\t$suffixUnit")
        }
    })
}

@Composable
private fun AnalyticsLabelContent(currentTargetValueLabel: String, suffixText: String) {
    Text(text = buildAnnotatedString {
        withStyle(
            style = typography.labelLarge,
            color = colorScheme.onSurface
        ) {
            append(currentTargetValueLabel)
        }

        withStyle(
            style = typography.labelSmall,
            color = colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
        ) {
            append("\t$suffixText")
        }
    })
}

@Composable
internal fun PersonalConsumeAnalytics(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.background(
            color = colorScheme.surface,
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(Spacing.m)
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(Spacing.s)
        ) {
            PersonalAnalyticsContent(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                title = stringResource(R.string.consume_log_analytics_daily_average_title),
                icon = Icons.Default.LocalFireDepartment,
                iconColor = colorScheme.primary,
            ) {
                AnalyticsLabelContent(currentTargetValueLabel = "2000", suffixText = "kkal/hari")

            }
            VerticalDivider(modifier = Modifier.fillMaxHeight())
            PersonalAnalyticsContent(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                title = stringResource(R.string.consume_log_analytics_consistency_title),
                icon = Icons.Outlined.Verified,
                iconColor = colorScheme.secondary

            ) {
                AnalyticsLabelContent(currentTargetValueLabel = "92%", suffixText = "Aktif")
            }
            VerticalDivider(modifier = Modifier.fillMaxHeight())
            PersonalAnalyticsContent(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                title = stringResource(R.string.consume_log_analytics_macro_target_title),
                icon = Icons.Default.DonutLarge,
                iconColor = colorScheme.tertiary
            ) {
                AnalyticsLabelContent(currentTargetValueLabel = "3/3", suffixText = "Optimal")
            }
        }
    }
}