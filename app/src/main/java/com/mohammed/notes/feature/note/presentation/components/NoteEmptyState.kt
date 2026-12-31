package com.mohammed.notes.feature.note.presentation.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mohammed.notes.R
import com.mohammed.notes.ui.components.MemoMark
import com.mohammed.notes.ui.components.rememberDriftPhase
import com.mohammed.notes.ui.theme.Coral
import com.mohammed.notes.ui.theme.Ink
import com.mohammed.notes.ui.theme.Motion
import com.mohammed.notes.ui.theme.Saffron
import com.mohammed.notes.ui.theme.Sky
import com.mohammed.notes.ui.theme.Space
import com.mohammed.notes.ui.theme.rememberAnimationsEnabled
import kotlin.math.sin

enum class EmptyReason { NO_NOTES, NO_RESULTS, NO_FILTER_MATCHES }

/**
 * The old list rendered nothing for "no notes yet", "no results" and (once the filter chips
 * landed) "nothing in this chip". These states are drawn from primitives so no image assets
 * are needed, and they crossfade so a change of reason reads as intentional.
 */
@Composable
fun NoteEmptyState(
    reason: EmptyReason,
    modifier: Modifier = Modifier
) {
    AnimatedContent(
        targetState = reason,
        transitionSpec = {
            (fadeIn(tween(Motion.enter)) togetherWith
                fadeOut(tween(Motion.exit))).using(SizeTransform(clip = false))
        },
        label = "emptyState",
        modifier = modifier.fillMaxSize()
    ) { current ->
        val titleRes = when (current) {
            EmptyReason.NO_NOTES -> R.string.empty_no_notes_title
            EmptyReason.NO_RESULTS -> R.string.empty_no_results_title
            EmptyReason.NO_FILTER_MATCHES -> R.string.empty_filter_title
        }
        val bodyRes = when (current) {
            EmptyReason.NO_NOTES -> R.string.empty_no_notes_body
            EmptyReason.NO_RESULTS -> R.string.empty_no_results_body
            EmptyReason.NO_FILTER_MATCHES -> R.string.empty_filter_body
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(Space.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            NoteFanArt {
                if (current == EmptyReason.NO_RESULTS) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        tint = Ink,
                        modifier = Modifier.size(44.dp)
                    )
                } else {
                    MemoMark(modifier = Modifier.size(56.dp), color = Ink)
                }
            }
            Spacer(Modifier.height(Space.xl))
            Text(
                text = stringResource(titleRes),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(Space.sm))
            Text(
                text = stringResource(bodyRes),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Three sheets of ink that fan out from one stack and then sway. [face] is what the front
 * sheet carries: the feather, a search glass, or the vault's lock.
 */
@Composable
internal fun NoteFanArt(face: @Composable () -> Unit) {
    val animate = rememberAnimationsEnabled() && !LocalInspectionMode.current
    val fan = remember { Animatable(if (animate) 0f else 1f) }
    LaunchedEffect(Unit) { fan.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = 90f)) }
    val drift = rememberDriftPhase(periodMillis = 5_000)

    Box(
        modifier = Modifier.size(width = 240.dp, height = 176.dp),
        contentAlignment = Alignment.Center
    ) {
        FanSheet(Sky, Modifier.fanned(fan::value, drift, side = -1f))
        FanSheet(Coral, Modifier.fanned(fan::value, drift, side = 1f))
        FanSheet(Saffron, Modifier.fanned(fan::value, drift, side = 0f), face)
    }
}

private fun Modifier.fanned(fan: () -> Float, drift: () -> Float, side: Float) = graphicsLayer {
    rotationZ = side * 15f * fan()
    translationX = side * 48.dp.toPx() * fan()
    translationY = (if (side == 0f) -6f else 10f) * density * fan() +
        sin(drift() + side) * 4.dp.toPx()
}

@Composable
private fun FanSheet(color: Color, modifier: Modifier, face: @Composable () -> Unit = {}) {
    Surface(
        modifier = modifier.size(width = 104.dp, height = 128.dp),
        shape = MaterialTheme.shapes.large,
        color = color,
        shadowElevation = 6.dp
    ) {
        Box(contentAlignment = Alignment.Center) { face() }
    }
}
