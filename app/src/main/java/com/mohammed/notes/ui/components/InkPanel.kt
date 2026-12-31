package com.mohammed.notes.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mohammed.notes.ui.theme.NoteInks
import com.mohammed.notes.ui.theme.OnInk
import com.mohammed.notes.ui.theme.inkPanel
import com.mohammed.notes.ui.theme.rememberAnimationsEnabled
import kotlin.math.PI
import kotlin.math.sin

/**
 * How many ink-topped screens are on stage. The activity reads it to keep status-bar icons
 * light over ink even in the light scheme; a count, because two screens overlap while
 * navigation animates between them.
 */
val LocalInkScreens = staticCompositionLocalOf<MutableIntState> { mutableIntStateOf(0) }

/** Call from any screen whose status bar sits on ink. */
@Composable
fun InkStatusBar() {
    val screens = LocalInkScreens.current
    DisposableEffect(screens) {
        screens.intValue++
        onDispose { screens.intValue-- }
    }
}

/** The brand panel: ink ground, rounded foot, ruled lines rippling behind [content]. */
@Composable
fun InkPanel(
    modifier: Modifier = Modifier,
    phase: () -> Float = { 0f },
    content: @Composable BoxScope.() -> Unit
) {
    InkStatusBar()
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp),
        color = MaterialTheme.colorScheme.inkPanel,
        contentColor = OnInk
    ) {
        Box {
            InkWaves(phase = phase, modifier = Modifier.matchParentSize())
            content()
        }
    }
}

private const val LINES = 10
private const val STEPS = 44
private const val TAU = (2 * PI).toFloat()

/**
 * The signature motif: a notebook's ruled lines, set moving like wet ink. [phase] is read
 * while drawing, so animating it never recomposes. It repeats every 2π.
 */
@Composable
fun InkWaves(
    phase: () -> Float,
    modifier: Modifier = Modifier,
    amplitude: Dp = 22.dp,
    alpha: Float = 0.38f,
    /** Where the bundle sits, as a fraction of the height; raise it off text below. */
    center: Float = 0.5f,
    colors: List<Color> = NoteInks
) {
    val path = remember { Path() }
    Canvas(modifier.clipToBounds()) {
        val p = phase()
        val amp = amplitude.toPx()
        val stroke = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
        repeat(LINES) { line ->
            val t = line / (LINES - 1f)
            path.rewind()
            for (step in 0..STEPS) {
                val x = step / STEPS.toFloat()
                // Lines pinch together a third of the way across and fan out at the edges.
                val spread = 0.25f + 1.5f * (x - 0.36f) * (x - 0.36f)
                val y = size.height * (center + (t - 0.5f) * spread * 1.5f) +
                    amp * sin(x * 5.2f + p + t * 1.7f) +
                    amp * 0.45f * sin(x * 9.4f - 2 * p + t * 2.6f)
                if (step == 0) path.moveTo(0f, y) else path.lineTo(x * size.width, y)
            }
            drawPath(
                path = path,
                color = colors[line * colors.size / LINES],
                alpha = alpha * (0.35f + 0.65f * t),
                style = stroke
            )
        }
    }
}

/** A slow endless drift for screens people pass through (splash, sign-in, empty states). */
@Composable
fun rememberDriftPhase(periodMillis: Int = 11_000): () -> Float {
    if (!rememberAnimationsEnabled() || LocalInspectionMode.current) return { 0.6f }
    val drift = rememberInfiniteTransition(label = "inkDrift").animateFloat(
        initialValue = 0f,
        targetValue = TAU,
        animationSpec = infiniteRepeatable(tween(periodMillis, easing = LinearEasing), RepeatMode.Restart),
        label = "inkDriftPhase"
    )
    return { drift.value }
}
