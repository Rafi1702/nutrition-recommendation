package com.example.nutritiontracker.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Immutable
data class AnimatedStateHolder(
    val degrees: Float,
    val onClick: () -> Unit,

    //in case it is expandable item
    val expanded: Boolean,
)

@Composable
fun rememberAnimatedState(
    coroutineScope: CoroutineScope = rememberCoroutineScope(),
    initialVisible: Boolean = false
): AnimatedStateHolder {
    var savedDegrees by rememberSaveable { mutableFloatStateOf(if(initialVisible) 180f else 0f) }
    val rotation = remember { Animatable(savedDegrees) }

    LaunchedEffect(savedDegrees) {
        if (rotation.value != savedDegrees) {
            rotation.snapTo(savedDegrees)
        }
    }

    return remember(rotation.value) {
        AnimatedStateHolder(
            degrees = rotation.value,
            expanded = rotation.value >= 180 ,
            onClick = {
                coroutineScope.launch {
                    val target = if (rotation.value <= 0f) 180f else 0f
                    savedDegrees = target
                    rotation.animateTo(target)
                }
            },
        )
    }
}