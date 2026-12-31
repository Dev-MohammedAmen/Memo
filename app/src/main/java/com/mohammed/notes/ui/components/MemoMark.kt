package com.mohammed.notes.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.VectorPath
import androidx.compose.ui.graphics.vector.toPath
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.vectorResource
import com.mohammed.notes.R
import com.mohammed.notes.ui.theme.Mint
import com.mohammed.notes.ui.theme.rememberAnimationsEnabled

/** Share of the animation spent drawing the outline; the ink then floods in. */
private const val TRACE_SHARE = 0.68f

/**
 * The Memo feather, written rather than shown: a pen line travels its outline, then ink
 * fills it. [play] false shows it finished, for screens the user returns to. Decorative, so it carries no semantics; the app name is always beside it.
 */
@Composable
fun MemoMark(
    modifier: Modifier = Modifier,
    color: Color = Mint,
    durationMillis: Int = 1_100,
    play: Boolean = true
) {
    val vector = ImageVector.vectorResource(R.drawable.memo_logo)
    val mark = remember(vector) {
        Path().apply {
            for (node in vector.root) {
                if (node is VectorPath) addPath(node.pathData.toPath())
            }
            fillType = PathFillType.EvenOdd
        }
    }
    val measure = remember(mark) { PathMeasure().apply { setPath(mark, false) } }
    val trace = remember { Path() }

    val animate = rememberAnimationsEnabled() && play && !LocalInspectionMode.current
    val progress = remember { Animatable(if (animate) 0f else 1f) }
    LaunchedEffect(Unit) {
        progress.animateTo(1f, tween(durationMillis, easing = FastOutSlowInEasing))
    }

    Canvas(modifier) {
        val p = progress.value
        val factor = size.minDimension / vector.viewportWidth
        scale(factor, pivot = Offset.Zero) {
            val drawn = (p / TRACE_SHARE).coerceAtMost(1f)
            val filled = ((p - TRACE_SHARE) / (1f - TRACE_SHARE)).coerceIn(0f, 1f)
            if (filled < 1f) {
                trace.rewind()
                measure.getSegment(0f, measure.length * drawn, trace, true)
                drawPath(
                    path = trace,
                    color = color,
                    style = Stroke(18f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
            if (filled > 0f) drawPath(mark, color, alpha = filled)
        }
    }
}
