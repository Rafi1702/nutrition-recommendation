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
)

@Composable
fun rememberAnimatedState(
    initialDegrees: Float = 0f,
    coroutineScope: CoroutineScope = rememberCoroutineScope(),
): AnimatedStateHolder {
    var savedDegrees by rememberSaveable { mutableFloatStateOf(initialDegrees) }
    val rotation = remember { Animatable(savedDegrees) }

    LaunchedEffect(savedDegrees) {
        if (rotation.value != savedDegrees) {
            rotation.snapTo(savedDegrees)
        }
    }

    return remember(rotation.value) {
        AnimatedStateHolder(
            degrees = rotation.value,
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