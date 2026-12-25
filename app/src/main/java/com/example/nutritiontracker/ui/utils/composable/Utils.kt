package com.example.nutritiontracker.ui.utils.composable

import android.content.res.Configuration
import android.util.Log
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import com.example.nutritiontracker.domain.model.UserProfile
import com.example.nutritiontracker.domain.model.UserProfileData
import com.example.nutritiontracker.ui.theme.LocalUserProfile
import kotlinx.coroutines.delay
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path

fun AnnotatedString.Builder.withStyle(
    style: TextStyle,
    color: Color,
    block: AnnotatedString.Builder.() -> Unit,
) {
    withStyle(
        style = SpanStyle(
            color = color,
            fontSize = style.fontSize,
            fontWeight = style.fontWeight,
            fontStyle = style.fontStyle,
            fontFamily = style.fontFamily,
            letterSpacing = style.letterSpacing,
        ), block = block
    )
}


@Composable
fun Debounce(query: String, delayInMillis: Long = 300L, callback: suspend (String) -> Unit) {
    val currentCallback by rememberUpdatedState(callback)

    LaunchedEffect(query) {
        if (query.isNotEmpty()) {
            delay(delayInMillis)
            currentCallback(query)
        }
    }
}

operator fun PaddingValues.plus(other: PaddingValues): PaddingValues = object : PaddingValues {
    override fun calculateLeftPadding(layoutDirection: LayoutDirection): Dp {
        return this@plus.calculateLeftPadding(layoutDirection) + other.calculateLeftPadding(
            layoutDirection
        )
    }

    override fun calculateTopPadding(): Dp {
        return this@plus.calculateTopPadding() + other.calculateTopPadding()
    }

    override fun calculateRightPadding(layoutDirection: LayoutDirection): Dp {
        return this@plus.calculateRightPadding(layoutDirection) + other.calculateRightPadding(
            layoutDirection
        )
    }

    override fun calculateBottomPadding(): Dp {
        return this@plus.calculateBottomPadding() + other.calculateBottomPadding()
    }
}

sealed class MutationState<out T> {
    data object Idle : MutationState<Nothing>()
    data object Pending : MutationState<Nothing>()
    data class Success<out T>(val data: T) : MutationState<T>()
    data class Error(val error: Throwable) : MutationState<Nothing>()
}

sealed class QueryState<out T> {
    data class Initial<out T>(val initial: T? = null) : QueryState<T>()
    data object Loading : QueryState<Nothing>()
    data class Success<out T>(val data: T) : QueryState<T>()
    data class Error(val error: Throwable) : QueryState<Nothing>()
}

@Composable
internal inline fun <reified VM : ViewModel, reified VMF> AssistedUserViewModel(noinline creationCallback: (VMF, UserProfileData<UserProfile>?) -> VM): VM {
    val currentUser = LocalUserProfile.current.value
    return hiltViewModel<VM, VMF>(
        creationCallback = { factory -> creationCallback(factory, currentUser) }
    )
}


@Composable
fun MutationEffect(
    vararg mutationStates: MutationState<*>,
    activeWhen: Boolean = true,
    onSuccess: (suspend (Any) -> Unit)? = null,
    onFailure: suspend (Throwable) -> Unit,
) {
    if (!activeWhen) return
    val onFailureState by rememberUpdatedState(onFailure)
    LaunchedEffect(mutationStates) {
        mutationStates.forEach { state ->
            when (state) {
                is MutationState.Success -> {
                    onSuccess?.invoke( state.data ?: Unit)
                }

                is MutationState.Error -> {
                    onFailureState(state.error)
                }

                else -> {}
            }
        }
    }
}


@Preview(
    name = "Phone - Portrait",
    device = "spec:width=411dp,height=891dp",
    uiMode = Configuration.UI_MODE_NIGHT_NO,
    showBackground = true
)
@Preview(
    name = "Tablet - Portrait",
    device = "spec:width=1280dp,height=800dp,dpi=240",
    uiMode = Configuration.UI_MODE_NIGHT_NO,
    showBackground = true
)
@Preview(
    name = "Dark Mode",
    device = "spec:width=411dp,height=891dp",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
annotation class DevicePreviews

@Composable
fun NavigationListener(
    navController: NavHostController,
    tag: String,
    onNavigationChange: ((Boolean) -> Unit)? = null
) {

    val currentCallback by rememberUpdatedState(onNavigationChange)

    DisposableEffect(Unit) {
        val listener = NavController.OnDestinationChangedListener { controller, destination, _ ->
            val previousRoute = controller.previousBackStackEntry?.destination?.route
            Log.d(
                "[NAVIGATION]",
                """
                       CURRENT_DESTINATION: ${tag.uppercase()}_${controller.currentDestination}
                       CURRENT_BACKSTACK_ENTRY: ${controller.currentBackStackEntry}                    
                       DESTINATION: ${destination.route}
                """.trimIndent()
            )

            currentCallback?.invoke(previousRoute != destination.route)
        }
        navController.addOnDestinationChangedListener(listener)


        onDispose { navController.removeOnDestinationChangedListener(listener) }
    }
}

fun Modifier.sidedBorder(
    strokeWidth: Dp = 1.dp,
    color: Color = Color.LightGray,
    cornerRadius: Dp = 0.dp,
    dashIntervals: FloatArray? = null,
    dashPhase: Float = 0f,
    drawTop: Boolean = false,
    drawBottom: Boolean = false,
    drawStart: Boolean = false,
    drawEnd: Boolean = false,
): Modifier = this.drawBehind {
    val strokePx = strokeWidth.toPx()
    if (strokePx <= 0f || size.width <= 0f || size.height <= 0f) return@drawBehind

    val halfStroke = strokePx / 2f
    val pathEffect = dashIntervals?.let { PathEffect.dashPathEffect(it, dashPhase) }
    val strokeStyle = Stroke(
        width = strokePx,
        cap = StrokeCap.Butt,
        pathEffect = pathEffect,
    )

    val radiusPx = cornerRadius.toPx().coerceAtMost(
        minOf(size.width, size.height) / 2f - halfStroke
    ).coerceAtLeast(0f)

    val left = halfStroke
    val right = size.width - halfStroke
    val top = halfStroke
    val bottom = size.height - halfStroke

    if (radiusPx > 0f) {
        val path = Path().apply {
            val diameter = radiusPx * 2f

            if (drawTop) {
                val startX = if (drawStart) left + radiusPx else left
                val endX = if (drawEnd) right - radiusPx else right
                if (endX > startX) {
                    moveTo(startX, top)
                    lineTo(endX, top)
                }
            }

            if (drawEnd) {
                if (drawTop) {
                    arcTo(
                        rect = androidx.compose.ui.geometry.Rect(
                            left = right - diameter,
                            top = top,
                            right = right,
                            bottom = top + diameter,
                        ),
                        startAngleDegrees = -90f,
                        sweepAngleDegrees = 90f,
                        forceMoveTo = false,
                    )
                }
                val startY = if (drawTop) top + radiusPx else top
                val endY = if (drawBottom) bottom - radiusPx else bottom
                if (endY > startY) {
                    moveTo(right, startY)
                    lineTo(right, endY)
                }
            }

            if (drawBottom) {
                if (drawEnd) {
                    arcTo(
                        rect = androidx.compose.ui.geometry.Rect(
                            left = right - diameter,
                            top = bottom - diameter,
                            right = right,
                            bottom = bottom,
                        ),
                        startAngleDegrees = 0f,
                        sweepAngleDegrees = 90f,
                        forceMoveTo = false,
                    )
                }
                val startX = if (drawEnd) right - radiusPx else right
                val endX = if (drawStart) left + radiusPx else left
                if (startX > endX) {
                    moveTo(startX, bottom)
                    lineTo(endX, bottom)
                }
            }

            if (drawStart) {
                if (drawBottom) {
                    arcTo(
                        rect = androidx.compose.ui.geometry.Rect(
                            left = left,
                            top = bottom - diameter,
                            right = left + diameter,
                            bottom = bottom,
                        ),
                        startAngleDegrees = 90f,
                        sweepAngleDegrees = 90f,
                        forceMoveTo = false,
                    )
                }
                val startY = if (drawBottom) bottom - radiusPx else bottom
                val endY = if (drawTop) top + radiusPx else top
                if (startY > endY) {
                    moveTo(left, startY)
                    lineTo(left, endY)
                }
            }
        }

        drawPath(
            path = path,
            color = color,
            style = strokeStyle,
        )
    } else {
        if (drawTop) {
            drawLine(
                color = color,
                start = Offset(x = left, y = top),
                end = Offset(x = right, y = top),
                strokeWidth = strokePx,
                pathEffect = pathEffect,
            )
        }
        if (drawBottom) {
            drawLine(
                color = color,
                start = Offset(x = left, y = bottom),
                end = Offset(x = right, y = bottom),
                strokeWidth = strokePx,
                pathEffect = pathEffect,
            )
        }
        if (drawStart) {
            drawLine(
                color = color,
                start = Offset(x = left, y = top),
                end = Offset(x = left, y = bottom),
                strokeWidth = strokePx,
                pathEffect = pathEffect,
            )
        }
        if (drawEnd) {
            drawLine(
                color = color,
                start = Offset(x = right, y = top),
                end = Offset(x = right, y = bottom),
                strokeWidth = strokePx,
                pathEffect = pathEffect,
            )
        }
    }
}

