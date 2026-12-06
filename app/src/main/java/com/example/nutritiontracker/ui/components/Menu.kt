package com.example.nutritiontracker.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Preview
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp


data class MenuItem(
    val icon: ImageVector? = null,
    val title: String,
    val visible: Boolean = true,
    val onClick: (() -> Unit)? = null,
)

@Composable
fun Menu(
    menuItems: List<MenuItem>,
    expanded: Boolean = false,
    onMenuDismiss: (() -> Unit)? = null,
    surfaceContent: (@Composable () -> Unit)? = null
) {
    var surfaceWidth by remember { mutableStateOf(0.dp) }
    val density = LocalDensity.current
    Box(modifier = Modifier.onSizeChanged { size ->
        surfaceWidth = with(density) { size.width.toDp() }
    }) {
        surfaceContent?.invoke()

        if (menuItems.isNotEmpty()) {
            DropdownMenu(
                modifier = Modifier.width(surfaceWidth),
                expanded = expanded,
                onDismissRequest = onMenuDismiss ?: {}
            ) {
                menuItems.forEach { menuItem ->
                    MenuItemContent(menuItem)
                }
            }

        }
    }
}

@Composable
fun MenuItemContent(menuItem: MenuItem) {
    DropdownMenuItem(
        text = { Text(menuItem.title) },
        leadingIcon = {
            Box(modifier = Modifier.size(24.dp)) {
                menuItem.icon?.let {
                    Icon(menuItem.icon, contentDescription = "${menuItem.title}_item_icon")
                }
            }
        },
        onClick = menuItem.onClick ?: {},
    )
}


@Preview(showBackground = true)
@Composable
private fun MenuItemContentPreview() {
    MenuItemContent(
        menuItem = MenuItem(
            icon = Icons.Default.Preview,
            title = "Test",
        )

    )
}

@Preview(showBackground = true)
@Composable
fun MenuPreview() {
    Menu(menuItems = emptyList()) {

    }
}