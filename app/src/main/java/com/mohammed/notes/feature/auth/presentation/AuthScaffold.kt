package com.mohammed.notes.feature.auth.presentation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mohammed.notes.R
import com.mohammed.notes.ui.components.InkStatusBar
import com.mohammed.notes.ui.components.InkWaves
import com.mohammed.notes.ui.components.MemoMark
import com.mohammed.notes.ui.components.rememberDriftPhase
import com.mohammed.notes.ui.theme.FormMeasure
import com.mohammed.notes.ui.theme.OnInk
import com.mohammed.notes.ui.theme.OnInkMuted
import com.mohammed.notes.ui.theme.Space
import com.mohammed.notes.ui.theme.inkPanel
import com.mohammed.notes.ui.theme.rememberAnimationsEnabled
import com.mohammed.notes.ui.theme.staggeredAppear

private val HeroMinHeight = 236.dp

/**
 * The stage both auth screens share: moving ink with the feather and a large greeting, and
 * the form on a sheet that slides up over it. The hero gives up its height first when the
 * keyboard opens; past that the whole page scrolls.
 */
@Composable
internal fun AuthScaffold(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    form: @Composable ColumnScope.() -> Unit
) {
    InkStatusBar()

    val animate = rememberAnimationsEnabled() && !LocalInspectionMode.current
    val sheet = remember { Animatable(if (animate) 1f else 0f) }
    LaunchedEffect(Unit) { sheet.animateTo(0f, spring(dampingRatio = 0.82f, stiffness = 170f)) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.inkPanel)
            .imePadding()
    ) {
        val heroHeight = (maxHeight * 0.42f).coerceAtLeast(HeroMinHeight)
        val sheetHeight = (maxHeight - heroHeight).coerceAtLeast(0.dp)

        InkWaves(
            phase = rememberDriftPhase(),
            amplitude = 34.dp,
            alpha = 0.55f,
            center = 0.2f,
            modifier = Modifier
                .fillMaxWidth()
                .height(heroHeight + 32.dp)
        )

        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = heroHeight)
                    .statusBarsPadding()
            ) {
                if (onBack != null) {
                    IconButton(onClick = onBack, modifier = Modifier.padding(Space.sm)) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                            tint = OnInk
                        )
                    }
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = Space.xl, end = Space.xl, top = 56.dp, bottom = Space.xl)
                ) {
                    MemoMark(Modifier.size(64.dp))
                    Spacer(Modifier.height(Space.md))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.displayMedium,
                        color = OnInk,
                        modifier = Modifier.staggeredAppear(0)
                    )
                    Spacer(Modifier.height(Space.xs))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyLarge,
                        color = OnInkMuted,
                        modifier = Modifier.staggeredAppear(1)
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = sheetHeight)
                    .graphicsLayer { translationY = sheet.value.coerceAtLeast(0f) * size.height },
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                color = MaterialTheme.colorScheme.background
            ) {
                Box(contentAlignment = Alignment.TopCenter) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = FormMeasure)
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = Space.xl, vertical = Space.xxl),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        content = form
                    )
                }
            }
        }
    }
}

/** "No account? Sign up": the way across to the other auth screen. */
@Composable
internal fun AuthSwitchRow(
    prompt: String,
    action: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = prompt,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        TextButton(onClick = onClick) {
            Text(text = action, style = MaterialTheme.typography.labelLarge)
        }
    }
}
