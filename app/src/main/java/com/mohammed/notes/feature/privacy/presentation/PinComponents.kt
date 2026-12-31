package com.mohammed.notes.feature.privacy.presentation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mohammed.notes.R
import com.mohammed.notes.ui.components.pressScale
import com.mohammed.notes.ui.theme.Ink
import com.mohammed.notes.ui.theme.Motion
import com.mohammed.notes.ui.theme.Saffron
import com.mohammed.notes.ui.theme.Space
import com.mohammed.notes.ui.theme.rememberAnimationsEnabled
import java.text.DecimalFormatSymbols
import java.util.Locale

/** The lock over each PIN step: it drops in with a bounce and rattles on a wrong PIN. */
@Composable
internal fun PinBadge(hasError: Boolean, modifier: Modifier = Modifier) {
    val animate = rememberAnimationsEnabled() && !LocalInspectionMode.current
    val drop = remember { Animatable(if (animate) 0f else 1f) }
    LaunchedEffect(Unit) { drop.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 180f)) }
    val rattle = rememberShake(hasError)
    val fill by animateColorAsState(
        targetValue = if (hasError) MaterialTheme.colorScheme.error else Saffron,
        label = "pinBadgeFill"
    )
    Surface(
        modifier = modifier
            .size(72.dp)
            .graphicsLayer {
                scaleX = drop.value
                scaleY = drop.value
                rotationZ = (1f - drop.value) * -40f + rattle() * 14f
            },
        shape = MaterialTheme.shapes.large,
        color = fill,
        contentColor = if (hasError) MaterialTheme.colorScheme.onError else Ink
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_lock_24),
            contentDescription = null,
            modifier = Modifier.padding(20.dp)
        )
    }
}

/** Kicks to one side whenever [active] turns true and springs back; ranges about -1..1. */
@Composable
private fun rememberShake(active: Boolean): () -> Float {
    val animationsOn = rememberAnimationsEnabled()
    val shake = remember { Animatable(0f) }
    LaunchedEffect(active) {
        if (active && animationsOn) {
            shake.animateTo(
                targetValue = 0f,
                animationSpec = spring(dampingRatio = 0.18f, stiffness = 900f),
                initialVelocity = 45f
            )
        }
    }
    return { shake.value }
}

@Composable
fun PinDots(
    length: Int,
    filledCount: Int,
    hasError: Boolean,
    modifier: Modifier = Modifier
) {
    val animationsOn = rememberAnimationsEnabled()
    val shake = rememberShake(hasError)
    Row(
        modifier = modifier
            .height(28.dp)
            .graphicsLayer { translationX = shake() * 18.dp.toPx() },
        horizontalArrangement = Arrangement.spacedBy(Space.lg),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(length) { index ->
            val filled = index < filledCount
            val animatedColor by animateColorAsState(
                targetValue = when {
                    hasError -> MaterialTheme.colorScheme.error
                    filled -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.outlineVariant
                },
                animationSpec = if (animationsOn) tween(Motion.exit) else snap(),
                label = "pinDotColor"
            )
            val scale by animateFloatAsState(
                targetValue = if (filled) 1f else 0.6f,
                animationSpec = if (animationsOn) spring(0.35f, 500f) else snap(),
                label = "pinDotScale"
            )
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .background(animatedColor, CircleShape)
            )
        }
    }
}

@Composable
fun PinKeypad(
    onDigit: (Char) -> Unit,
    onClear: () -> Unit,
    onBackspace: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        val rows = listOf(
            listOf('1', '2', '3'),
            listOf('4', '5', '6'),
            listOf('7', '8', '9')
        )
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(Space.xl)) {
                row.forEach { d -> PinKey(d) { onDigit(d) } }
            }
            Spacer(Modifier.height(Space.lg))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Space.xl)) {
            PinTextKey(label = stringResource(R.string.pin_key_clear), onClick = onClear)
            PinKey('0') { onDigit('0') }
            PinTextKey(
                label = "⌫",
                contentDesc = stringResource(R.string.pin_backspace),
                onClick = onBackspace
            )
        }
    }
}

/**
 * Renders a keypad digit in the locale's numeral system (Arabic-Indic under an Arabic
 * locale, Latin otherwise). The keypad keeps emitting ASCII so PIN comparison and
 * storage stay independent of what the user sees — including leading zeros.
 */
private fun digitLabel(digit: Char): String {
    val zeroDigit = DecimalFormatSymbols(Locale.getDefault()).zeroDigit
    if (zeroDigit == '0') return digit.toString()
    return (zeroDigit + (digit - '0')).toString()
}

private val KeySize = 72.dp

@Composable
private fun PinKey(digit: Char, onClick: () -> Unit) {
    val haptics = LocalHapticFeedback.current
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scheme = MaterialTheme.colorScheme
    // The press lands at once and drains slowly, like a key inked by the finger.
    val fill by animateColorAsState(
        targetValue = if (pressed) scheme.primary else scheme.surfaceContainerHigh,
        animationSpec = if (pressed) snap() else tween(Motion.sharedBounds),
        label = "pinKeyFill"
    )
    val ink by animateColorAsState(
        targetValue = if (pressed) scheme.onPrimary else scheme.onSurface,
        animationSpec = if (pressed) snap() else tween(Motion.sharedBounds),
        label = "pinKeyInk"
    )
    Box(
        modifier = Modifier
            .size(KeySize)
            .pressScale(source, 0.86f)
            .clip(CircleShape)
            .background(fill)
            .clickable(interactionSource = source, indication = null, role = Role.Button) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            },
        contentAlignment = Alignment.Center
    ) {
        Text(digitLabel(digit), style = MaterialTheme.typography.headlineLarge, color = ink)
    }
}

@Composable
private fun PinTextKey(label: String, onClick: () -> Unit, contentDesc: String? = null) {
    val source = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .size(KeySize)
            .pressScale(source, 0.86f)
            .clip(CircleShape)
            .then(if (contentDesc != null) Modifier.semantics { contentDescription = contentDesc } else Modifier)
            .clickable(interactionSource = source, indication = null, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
