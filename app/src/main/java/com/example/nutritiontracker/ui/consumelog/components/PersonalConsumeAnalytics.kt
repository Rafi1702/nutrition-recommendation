package com.example.nutritiontracker.ui.consumelog.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.nutritiontracker.ui.theme.Spacing
import com.example.nutritiontracker.ui.theme.colorScheme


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
    title: String,
    labelContent: (@Composable ColumnScope.() -> Unit)? = null
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(Spacing.xxs),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(24.dp)) {
                icon?.let {
                    Icon(
                        icon,
                        contentDescription = "${title}_analytics_icon",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

            }
            Text(title)
        }

        labelContent?.invoke(this)
    }
}


@Preview(showBackground = true)
@Composable
private fun PersonalConsumeAnalyticsPreview() {
    PersonalConsumeAnalytics()
}

@Composable
internal fun PersonalConsumeAnalytics() {
    Surface(
        modifier = Modifier.background(
            color = colorScheme.surface,
            shape = RoundedCornerShape(8.dp)
        )
    ) {
        Row(
            modifier = Modifier
                .padding(Spacing.m)
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(Spacing.s)
        ) {
            PersonalAnalyticsContent(
                modifier = Modifier.weight(1f),
                title = "Test",
                icon = Icons.Default.Home,
            ) {
                Text("Something/Something")
            }
            VerticalDivider(modifier = Modifier.fillMaxHeight())
            PersonalAnalyticsContent(
                modifier = Modifier.weight(1f),
                title = "Test",
                icon = Icons.Default.Home,
            )
            VerticalDivider(modifier = Modifier.fillMaxHeight())
            PersonalAnalyticsContent(
                modifier = Modifier.weight(1f),
                title = "Test",
                icon = Icons.Default.Home,
            ) {
                Text("Something/Something")
            }
        }
    }
}