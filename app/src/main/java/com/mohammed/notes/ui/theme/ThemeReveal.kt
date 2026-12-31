package com.mohammed.notes.ui.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntSize
import kotlin.math.hypot
import kotlinx.coroutines.CancellationException

/**
 * Spills the new colour scheme over the old one from wherever the user last touched. The
 * outgoing frame is captured once, held on top, and a growing circle is cut out of it.
 */
@Stable
class ThemeReveal internal constructor(internal val layer: GraphicsLayer) {
    internal var outgoing by mutableStateOf<ImageBitmap?>(null)
        private set
    internal var touch = Offset.Unspecified
    internal val progress = Animatable(0f)

    /** Runs [change], animated when a frame can be captured and applied plainly when not. */
    suspend fun play(change: () -> Unit) {
        val frame = if (outgoing != null || layer.size == IntSize.Zero) null else capture()
        if (frame == null) {
            change()
            return
        }
        progress.snapTo(0f)
        outgoing = frame
        change()
        try {
            // Let the new scheme compose and draw underneath before uncovering it.
            repeat(2) { withFrameNanos { } }
            progress.animateTo(1f, tween(Motion.themeReveal, easing = FastOutSlowInEasing))
        } finally {
            outgoing = null
        }
    }

    private suspend fun capture(): ImageBitmap? = try {
        layer.toImageBitmap()
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        null
    }
}

@Composable
fun rememberThemeReveal(): ThemeReveal {
    val layer = rememberGraphicsLayer()
    return remember(layer) { ThemeReveal(layer) }
}

@Composable
fun ThemeRevealHost(reveal: ThemeReveal, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            // Observes on the Initial pass and consumes nothing.
            .pointerInput(reveal) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        event.changes.firstOrNull { it.pressed && !it.previousPressed }
                            ?.let { reveal.touch = it.position }
                    }
                }
            }
            .drawWithContent {
                reveal.layer.record { this@drawWithContent.drawContent() }
                drawLayer(reveal.layer)
                reveal.outgoing?.let { frame ->
                    val origin = reveal.touch.takeIf { it != Offset.Unspecified } ?: center
                    val reach = hypot(
                        maxOf(origin.x, size.width - origin.x),
                        maxOf(origin.y, size.height - origin.y)
                    )
                    val hole = Path().apply { addOval(Rect(origin, reach * reveal.progress.value)) }
                    clipPath(hole, ClipOp.Difference) { drawImage(frame) }
                }
            }
            .background(MaterialTheme.colorScheme.background)
    ) { content() }
}
