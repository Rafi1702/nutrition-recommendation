package com.example.nutritiontracker.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Preview
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import com.example.nutritiontracker.ui.theme.colorScheme
import com.example.nutritiontracker.ui.theme.extendedColorScheme
import com.example.nutritiontracker.ui.theme.typography


data class MenuItemColor(
    val contentColor: Color = Color.Unspecified,
    val containerColor: Color = Color.Unspecified,
)

data class MenuItem(
    val icon: ImageVector? = null,
    val title: String,
    val visible: Boolean = true,
    val isDestructive: Boolean = false,
    val onClick: (() -> Unit)? = null,
) {

    @Composable
    fun color(): MenuItemColor {
        return if (!this.isDestructive) MenuItemColor(
            contentColor = LocalContentColor.current,
            containerColor = MenuDefaults.containerColor,
        )
        else MenuItemColor(
            contentColor = extendedColorScheme.error,
            containerColor = MenuDefaults.containerColor,
        )
    }
}

@Composable
fun Menu(
    menuItems: List<MenuItem>,
    onMenuDismiss: (() -> Unit)? = null,
    forceParentWidth: Boolean = false,
    surfaceContent: (@Composable () -> Unit)? = null
) {
    var expanded by remember { mutableStateOf(false) }
    var surfaceWidth by remember { mutableStateOf(0.dp) }
    val density = LocalDensity.current

    Box(
        modifier = Modifier
            .onSizeChanged { size ->
                surfaceWidth = with(density) {
                    if (forceParentWidth) size.width.dp else max(
                        size.width.toDp(),
                        120.dp
                    )
                }
            }
    ) {
        Box(modifier = Modifier.clickable {
            expanded = !expanded
        }) {
            surfaceContent?.invoke()
        }

        if (menuItems.isNotEmpty()) {
            DropdownMenu(
                modifier = Modifier.width(surfaceWidth),
                expanded = expanded,
                shape = RoundedCornerShape(8.dp),
                containerColor = colorScheme.surface,
                onDismissRequest = {
                    expanded = false
                    onMenuDismiss?.invoke()
                }
            ) {
                menuItems.forEachIndexed { index, menuItem ->
                    MenuItemContent(menuItem = menuItem)
                    if(index < menuItems.size - 1) HorizontalDivider()
                }
            }

        }
    }
}

@Composable
fun MenuItemContent(modifier: Modifier = Modifier, menuItem: MenuItem) {
    DropdownMenuItem(
        modifier = modifier,
        text = {
            Text(
                menuItem.title,
                style = typography.labelLarge.copy(color = menuItem.color().contentColor)
            )
        },
        leadingIcon = {
            Box(modifier = Modifier.size(24.dp)) {
                menuItem.icon?.let {
                    Icon(
                        menuItem.icon,
                        tint = menuItem.color().contentColor,
                        contentDescription = "${menuItem.title}_menu_item"
                    )
                }
            }
        },
        onClick = menuItem.onClick ?: {},
    )
}


@Preview(showBackground = true)
@Composable
private fun MenuItemContentPreview() {
    Column {
        MenuItemContent(
            menuItem = MenuItem(
                icon = Icons.Default.Preview,
                title = "Test",
            )
        )
        MenuItemContent(
            menuItem = MenuItem(
                icon = Icons.Default.Preview,
                title = "Destructive Action",
                isDestructive = true,
            )
        )
    }

}

@Preview(showBackground = true)
@Composable
fun MenuPreview() {
    Menu(menuItems = emptyList()) {

    }
}