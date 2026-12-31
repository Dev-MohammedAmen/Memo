package com.mohammed.notes.feature.core.presentation.startup

import android.os.SystemClock
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mohammed.notes.R
import com.mohammed.notes.ui.components.InkStatusBar
import com.mohammed.notes.ui.components.InkWaves
import com.mohammed.notes.ui.components.MemoMark
import com.mohammed.notes.ui.components.rememberDriftPhase
import com.mohammed.notes.ui.theme.Ink
import com.mohammed.notes.ui.theme.NotesTheme
import com.mohammed.notes.ui.theme.OnInk
import com.mohammed.notes.ui.theme.OnInkMuted
import com.mohammed.notes.ui.theme.Saffron
import com.mohammed.notes.ui.theme.Size
import com.mohammed.notes.ui.theme.Space
import com.mohammed.notes.ui.theme.rememberAnimationsEnabled
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * The Startup back-stack entry. Shows the branded splash while the session resolves
 * (a local store read, so a handful of milliseconds) and then hands off exactly once to
 * Auth or Notes through the callbacks. The failure case offers a localised Retry instead
 * of either an indefinite splash or a silent sign-out.
 *
 * The handoff waits out only the reveal itself — a fast resolution still plays the mark
 * in whole, a slow one fires the moment it lands — so there is never a held splash beyond
 * the animation and authenticated users crossfade straight to Notes without seeing Login.
 */
@Composable
fun StartupScreen(
    onSignedOut: () -> Unit,
    onAuthenticated: () -> Unit,
    viewModel: StartupViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val failureMessage = stringResource(R.string.error_startup_failed)

    val animationsOn = rememberAnimationsEnabled()
    val startedAt = remember { SystemClock.elapsedRealtime() }
    // Reduced motion gets out of the way instantly — there is no reveal to finish.
    val splashFloor = if (animationsOn) REVEAL_MS else 0L

    when (val current = state) {
        StartupState.Loading -> StartupSplash()

        StartupState.SignedOut -> {
            LaunchedEffect(current) {
                holdSplash(splashFloor, startedAt)
                onSignedOut()
            }
            StartupSplash()
        }

        StartupState.Authenticated -> {
            LaunchedEffect(current) {
                holdSplash(splashFloor, startedAt)
                onAuthenticated()
            }
            StartupSplash()
        }

        StartupState.Failed -> StartupSplash(
            message = failureMessage,
            onRetry = viewModel::retry
        )
    }
}

private suspend fun holdSplash(floorMs: Long, startedAt: Long) {
    val remaining = floorMs - (SystemClock.elapsedRealtime() - startedAt)
    if (remaining > 0) delay(remaining)
}

/**
 * The branded loading surface, on the same ink the launch window opens with: the feather is
 * written stroke by stroke, floods with ink, and the name rises beneath it while the ruled
 * lines drift behind. When system animations are off (and in previews) it renders the
 * finished state statically.
 */
@Composable
fun StartupSplash(
    modifier: Modifier = Modifier,
    message: String? = null,
    onRetry: (() -> Unit)? = null,
) {
    InkStatusBar()
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Ink),
        contentAlignment = Alignment.Center
    ) {
        InkWaves(
            phase = rememberDriftPhase(),
            modifier = Modifier.fillMaxSize(),
            amplitude = 48.dp,
            alpha = 0.34f
        )
        Column(
            modifier = Modifier.padding(Space.xl),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            MemoMark(modifier = Modifier.size(Size.splashLogo), durationMillis = MARK_MS)
            Spacer(Modifier.height(Space.lg))
            SplashName()

            if (message != null) {
                Spacer(Modifier.height(Space.xl))
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnInkMuted,
                    textAlign = TextAlign.Center
                )
            }

            if (onRetry != null) {
                Spacer(Modifier.height(Space.lg))
                Button(
                    onClick = onRetry,
                    colors = ButtonDefaults.buttonColors(containerColor = Saffron, contentColor = Ink)
                ) {
                    Text(text = stringResource(R.string.action_retry))
                }
            }
        }
    }
}

@Composable
private fun SplashName() {
    val animate = rememberAnimationsEnabled() && !LocalInspectionMode.current
    val progress = remember { Animatable(if (animate) 0f else 1f) }
    LaunchedEffect(Unit) {
        if (!animate) return@LaunchedEffect
        delay(NAME_DELAY_MS)
        progress.animateTo(1f, spring(dampingRatio = 0.7f, stiffness = 260f))
    }
    Text(
        text = stringResource(R.string.app_name),
        style = MaterialTheme.typography.displayMedium,
        color = OnInk,
        modifier = Modifier.graphicsLayer {
            alpha = progress.value.coerceIn(0f, 1f)
            translationY = (1f - progress.value) * 24.dp.toPx()
        }
    )
}

private const val MARK_MS = 1_000
private const val NAME_DELAY_MS = 650L

/** Long enough for the mark to finish and the name to settle; the handoff waits out this. */
private const val REVEAL_MS = 1_250L

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun StartupSplashLightPreview() {
    NotesTheme(darkTheme = false) {
        StartupSplash(
            message = "Couldn't start Memo.",
            onRetry = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun StartupSplashDarkPreview() {
    NotesTheme(darkTheme = true) {
        StartupSplash()
    }
}
