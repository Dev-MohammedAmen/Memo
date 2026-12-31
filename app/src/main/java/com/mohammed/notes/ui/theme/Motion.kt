package com.mohammed.notes.ui.theme

import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/**
 * Motion tokens. `LocalMotionDurationScale` is not exposed in this Compose version, so
 * the "remove animations" accessibility setting is read directly and every animated
 * helper in the app is gated on [rememberAnimationsEnabled].
 */
object Motion {
    const val enter = 220
    const val exit = 160
    const val staggerStep = 55
    const val staggerCap = 9
    const val sharedBounds = 420
    const val screenSlide = 380
    const val themeReveal = 650

    /** After this the list's entrance is over and scrolled-in cards just appear. */
    const val listIntro = 1_100L

    const val emphasizedDamping = 0.8f
    const val emphasizedStiffness = 400f
    const val spatialDamping = 0.9f
    const val spatialStiffness = 300f
}

@Composable
fun rememberAnimationsEnabled(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        try {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) != 0f
        } catch (_: Exception) {
            true
        }
    }
}

private val AppearOffset = 72.dp

/**
 * Deals an item in like a sheet of paper: it rises, untilts and settles on a soft spring,
 * offset by its position. Draw-layer only, so the lazy layout's own bounds never animate.
 * [enabled] is read once, when the item first composes.
 */
@Composable
fun Modifier.staggeredAppear(index: Int, enabled: Boolean = true): Modifier {
    val animate = rememberAnimationsEnabled() && enabled && !LocalInspectionMode.current
    val progress = remember { Animatable(if (animate) 0f else 1f) }

    LaunchedEffect(Unit) {
        if (progress.value == 1f) return@LaunchedEffect
        delay(minOf(index, Motion.staggerCap) * Motion.staggerStep.toLong())
        progress.animateTo(1f, spring(dampingRatio = 0.7f, stiffness = 220f))
    }

    return this.graphicsLayer {
        val p = progress.value
        // Fade per draw call: an offscreen buffer would crop shadows and the tilted corners.
        compositingStrategy = CompositingStrategy.ModulateAlpha
        alpha = (p * 1.6f).coerceIn(0f, 1f)
        translationY = (1f - p) * AppearOffset.toPx()
        rotationZ = (1f - p) * if (index % 2 == 0) -5f else 5f
        val s = 0.9f + 0.1f * p
        scaleX = s
        scaleY = s
    }
}
