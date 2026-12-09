package com.example.nutritiontracker.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.nutritiontracker.R
import com.example.nutritiontracker.ui.theme.Spacing
import com.example.nutritiontracker.ui.theme.colorScheme

data class ItemMutationsState<out T>(
    val data: T,
    val isLoading: Boolean,
)

enum class SelectionMode(val index: Int) {
    SINGLE(0),
    BULK(1)
}

val SelectionMode.label: String
    @Composable get() {
        val labels = stringArrayResource(R.array.selection_mode_array)
        return labels.getOrElse(this.index) { this.name }
    }


class SelectableState<T : Any>(
    selectionMode: SelectionMode = SelectionMode.SINGLE,
    initialValue: Set<T> = emptySet(),
) {
    private val _items = mutableStateOf(initialValue)
    private val selectionModeState = mutableStateOf(selectionMode)
    val selectionMode get() = selectionModeState.value

    val items get() = _items.value
    val isSelectableMode get() = selectionModeState.value == SelectionMode.BULK && items.isNotEmpty()
    val itemCount get() = _items.value.size

    val isDirty: Boolean by derivedStateOf { _items.value != initialValue }


    fun onSelectionModeChange(selectionMode: SelectionMode) {
        selectionModeState.value = selectionMode
        if (selectionMode == SelectionMode.SINGLE) {
            _items.value = emptySet()
        }
    }

    /*
    *
    * Specific for Toggleable SelectableItem
    * */
    fun toggleSelectableMode(item: T? = null) {
        if (selectionModeState.value == SelectionMode.BULK) {
            _items.value = emptySet()
            selectionModeState.value = SelectionMode.SINGLE
        } else {
            selectionModeState.value = SelectionMode.BULK
            item?.let {
                _items.value += item
            }
        }
    }

    fun addItems(item: T) {
        if (selectionModeState.value == SelectionMode.SINGLE) return

        if (_items.value.contains(item)) {
            _items.value -= item
        } else {
            _items.value += item
        }
    }

    fun resetState() {
        _items.value = emptySet()
        selectionModeState.value = SelectionMode.SINGLE
    }
}

@Composable
fun <T : Any> rememberSelectableState(initialValue: Set<T>): SelectableState<T> {
    return remember { SelectableState(initialValue = initialValue) }
}

@Composable
fun <T : Any> rememberSelectableState(
    key: SelectionMode,
    initialValue: Set<T>,
): SelectableState<T> {
    return remember(key) {
        SelectableState(
            initialValue = initialValue,
            selectionMode = key,
        )
    }
}


/*
* TODO: Fix the Rebuilding issue later
* */
@Composable
fun <T : Any> SelectableItemsWrapper(
    initialValue: Set<T> = emptySet(),
    onFloatingButtonClicked: (SelectableState<T>) -> Unit = {},
    isLoading: Boolean? = null,
    content: @Composable (SelectableState<T>) -> Unit
) {
    val selectableState = rememberSelectableState(initialValue = initialValue)

    Box(modifier = Modifier.fillMaxSize()) {
        Column {
            if (selectableState.isSelectableMode) Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.s),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.item_selected_format, selectableState.itemCount))
                Checkbox(checked = true, onCheckedChange = {
                    selectableState.toggleSelectableMode()
                })
            }

            content.invoke(selectableState)
        }

        if (selectableState.isSelectableMode) Button(
            modifier = Modifier.align(Alignment.BottomCenter),
            onClick = { onFloatingButtonClicked(selectableState) }) {
            if (isLoading == true) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp))
            } else {
                Text(stringResource(R.string.add_all))
            }
        }
    }
}

@Composable
fun <T : Any> SelectableItemsWrapper(
    initialValue: Set<T> = emptySet(),
    selectionMode: SelectionMode = SelectionMode.SINGLE,
    header: @Composable ((SelectableState<T>) -> Unit)? = null,
    floatingButton: @Composable ((SelectableState<T>) -> Unit)? = null,
    content: @Composable (SelectableState<T>) -> Unit
) {
    val selectableState = rememberSelectableState(key = selectionMode, initialValue = initialValue)
    var visible by remember {
        mutableStateOf(true)
    }
    val animatedAlpha by animateFloatAsState(
        targetValue = if (visible) 1.0f else 0f,
        label = "alpha"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Column {
            header?.invoke(selectableState)
            content.invoke(selectableState)
        }

        AnimatedVisibility(
            selectionMode == SelectionMode.BULK,
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Box(Modifier.graphicsLayer {
                alpha = animatedAlpha
            }) {
                floatingButton?.invoke(
                    selectableState
                )
            }
        }
    }
}

@Composable
fun <T : Any> SelectableItemsWrapper(
    initialState: SelectableState<T>,
    header: @Composable (() -> Unit)? = null,
    floatingButton: @Composable (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    var visible by remember {
        mutableStateOf(true)
    }
    val animatedAlpha by animateFloatAsState(
        targetValue = if (visible) 1.0f else 0f,
        label = "alpha"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Column {
            header?.invoke()
            content.invoke()
        }

        AnimatedVisibility(
            initialState.isSelectableMode,
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Box(Modifier.graphicsLayer {
                alpha = animatedAlpha
            }) {
                floatingButton?.invoke()
            }
        }
    }
}

@Composable
fun <T : Any> Modifier.selectableItem(
    selectableState: SelectableState<T>,
    item: T,
    selectedColor: Color = colorScheme.primaryContainer,
    enableLongClick: Boolean = true,
    /**
     * @param additionalCondition this is for special case if the selectable state
     * need to surpass the selectable mode condition
     */
    additionalCondition: Boolean = true,
    onItemClick: ((T) -> Unit)? = null
): Modifier {
    return this
        .combinedClickable(
            interactionSource = null,
            indication = null,
            onLongClick = {
                if (enableLongClick) {
                    selectableState.toggleSelectableMode(item)
                }
            },
            onClick = {
                onItemClick?.invoke(item)
                if (selectableState.isSelectableMode || additionalCondition) {
                    selectableState.addItems(item)
                }
            }
        )
        .background(if (selectableState.items.contains(item)) selectedColor else Color.Unspecified)
}

@Composable
fun <T : Any> SelectableItem(
    modifier: Modifier = Modifier,
    item: T,
    selectableState: SelectableState<T>,
    enableLongClick: Boolean = true,
    /**
     * @param onItemClick in case the parent/caller need hoisting the state
     */
    onItemClick: (T) -> Unit = {},
    itemContent: @Composable (isSelected: Boolean) -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .selectableItem(
                selectableState = selectableState,
                item = item,
                selectedColor = colorScheme.primaryContainer,
            ) {
                onItemClick(item)
            }
    ) {
        itemContent(selectableState.items.contains(item))
    }
}

@Preview(showBackground = true)
@Composable
private fun ExampleUse() {
    val name = List(10) { index ->
        "item-$index"
    }
    SelectableItemsWrapper(initialValue = setOf("item-1")) { state ->
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.m)) {
            name.forEach { item ->
                SelectableItem(
                    selectableState = state,
                    modifier = Modifier.fillMaxWidth(),
                    item = item
                ) {
                    Text(item)
                }
            }
        }
    }
}

@Composable
private fun BarItem(selected: Boolean = false) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .background(
                    color = if (selected) colorScheme.tertiaryContainer else Color.Unspecified,
                    shape = (RoundedCornerShape(Spacing.l))
                )
                .padding(horizontal = Spacing.m, vertical = Spacing.xs)
        ) {
            Icon(
                Icons.Default.Home,
                contentDescription = null
            )
        }
        Text("Label")
    }
}

@Preview(showBackground = true)
@Composable
private fun ExampleContainer() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .background(colorScheme.primaryContainer),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        List(3) { index -> BarItem(selected = index == 1) }
    }
}
