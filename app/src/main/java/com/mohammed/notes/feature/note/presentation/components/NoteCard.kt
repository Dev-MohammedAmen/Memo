package com.mohammed.notes.feature.note.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mohammed.notes.R
import com.mohammed.notes.feature.core.data.data_source.local.db.notes_db.entity.Note
import com.mohammed.notes.feature.core.presentation.util.formatNoteDate
import com.mohammed.notes.ui.components.InkWaves
import com.mohammed.notes.ui.theme.Ink
import com.mohammed.notes.ui.theme.Motion
import com.mohammed.notes.ui.theme.Size
import com.mohammed.notes.ui.theme.Space
import com.mohammed.notes.ui.theme.noteInk
import com.mohammed.notes.ui.theme.rememberAnimationsEnabled
import java.time.LocalDate

/**
 * A note in the list: a sheet of its own ink, as tall as its text needs. [featured] is the
 * wide sheet the newest pinned note gets at the top of the grid.
 *
 * Long-press enters selection mode, where a 24dp circle opens in the card's bottom-end
 * corner beside the pin. The row is always as tall as that circle, so the card keeps its
 * size and text positions. Selected cards shrink a little inside a heavy
 * border; the whole card (indicator included) is the tap target and toggles
 * selection once per tap without opening the note.
 *
 * [today] is the shared calendar day the date label buckets against; [labelTick] bumps
 * on resume and at local midnight so visible cards re-derive their label.
 */
@Composable
fun NoteCard(
    note: Note,
    today: LocalDate,
    labelTick: Int,
    selected: Boolean,
    selectMode: Boolean,
    onOpen: () -> Unit,
    onToggleSelect: () -> Unit,
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier,
    featured: Boolean = false
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val animationsOn = rememberAnimationsEnabled()
    val scale by animateFloatAsState(
        targetValue = if (pressed || selected) 0.95f else 1f,
        animationSpec = if (animationsOn) {
            spring(dampingRatio = 0.55f, stiffness = Motion.emphasizedStiffness)
        } else {
            snap()
        },
        label = "cardPress"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onBackground else Color.Transparent,
        animationSpec = if (animationsOn) tween(Motion.enter) else snap(),
        label = "cardSelectionBorder"
    )
    val muted = Ink.copy(alpha = 0.76f)

    // A note saved with no title borrows its first line so the card is never blank.
    val hasTitle = note.title.isNotBlank()
    val displayTitle = if (hasTitle) {
        note.title
    } else {
        note.text.lineSequence().firstOrNull { it.isNotBlank() }.orEmpty()
    }
    val preview = if (hasTitle) {
        note.text
    } else {
        note.text.lines().drop(1).joinToString("\n").trimStart('\n')
    }
    val titleText = displayTitle.ifBlank { stringResource(R.string.note_untitled) }
    val timeText = remember(note.timestamp, today, labelTick) {
        formatNoteDate(context, note.timestamp, today)
    }
    val pinnedLabel = stringResource(R.string.cd_note_pinned)

    val description = buildString {
        append(titleText)
        append(", ")
        append(timeText)
        if (note.pinned) {
            append(", ")
            append(pinnedLabel)
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .semantics(mergeDescendants = true) {
                contentDescription = description
                this.selected = selected
                role = Role.Button
            }
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    if (selectMode) onToggleSelect() else onOpen()
                },
                onLongClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLongPress()
                }
            ),
        shape = MaterialTheme.shapes.large,
        color = noteInk(note.id),
        contentColor = Ink,
        border = BorderStroke(width = 3.dp, color = borderColor)
    ) {
        Box {
            if (featured) {
                InkWaves(
                    phase = { 2.4f },
                    modifier = Modifier.matchParentSize(),
                    alpha = 0.1f,
                    colors = listOf(Ink)
                )
            }
            Column(
                modifier = Modifier
                    .heightIn(min = if (featured) 156.dp else 128.dp)
                    .padding(if (featured) 20.dp else Space.lg),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = titleText,
                        style = if (featured) {
                            MaterialTheme.typography.headlineMedium
                        } else {
                            MaterialTheme.typography.titleLarge
                        },
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (preview.isNotBlank()) {
                        Spacer(Modifier.height(Space.xs))
                        Text(
                            text = preview,
                            style = MaterialTheme.typography.bodyMedium,
                            color = muted,
                            maxLines = if (featured) 3 else 6,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.height(Space.lg))
                }
                Row(
                    modifier = Modifier.heightIn(min = Size.selectionIndicator),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = timeText,
                        style = MaterialTheme.typography.labelMedium,
                        color = muted,
                        // Longer labels (date + year, Arabic) shrink to one line instead of
                        // wrapping or crowding the pin icon.
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (note.pinned) {
                        Spacer(Modifier.width(Space.sm))
                        Icon(
                            painter = painterResource(R.drawable.ic_pin_24),
                            contentDescription = null,
                            modifier = Modifier.size(Size.iconSm)
                        )
                    }
                    SelectionSlot(visible = selectMode) {
                        SelectionIndicator(
                            visible = selectMode,
                            selected = selected,
                            color = Ink,
                            checkColor = noteInk(note.id),
                            idleColor = muted
                        )
                    }
                }
            }
        }
    }
}

/** Opens room for the select-mode circle at the end of a card's timestamp row. */
@Composable
internal fun RowScope.SelectionSlot(visible: Boolean, indicator: @Composable () -> Unit) {
    val animationsOn = rememberAnimationsEnabled()
    AnimatedVisibility(
        visible = visible,
        enter = if (animationsOn) expandHorizontally(tween(Motion.enter)) else EnterTransition.None,
        exit = if (animationsOn) shrinkHorizontally(tween(Motion.exit)) else ExitTransition.None
    ) {
        Box(Modifier.padding(start = Space.sm)) { indicator() }
    }
}

/**
 * The select-mode circle in the card's bottom-end corner. Motion is tweened (no overshoot) and
 * snaps instantly when the system's remove-animations setting is on; cards composed
 * mid-scroll land on their final value because `animate*AsState` seeds from the first
 * target it sees rather than replaying an entrance.
 */
/** Shared with the hidden list's card so both lists animate selection identically. */
@Composable
internal fun SelectionIndicator(
    visible: Boolean,
    selected: Boolean,
    color: Color = MaterialTheme.colorScheme.primary,
    checkColor: Color = MaterialTheme.colorScheme.onPrimary,
    idleColor: Color = MaterialTheme.colorScheme.outline
) {
    val animationsOn = rememberAnimationsEnabled()

    val appear by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = if (animationsOn) tween(Motion.enter) else snap(),
        label = "selectionAppear"
    )
    val check by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = if (animationsOn) tween(Motion.enter) else snap(),
        label = "selectionCheck"
    )
    val circleColor by animateColorAsState(
        targetValue = if (selected) color else Color.Transparent,
        animationSpec = if (animationsOn) tween(Motion.enter) else snap(),
        label = "selectionCircle"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) color else idleColor,
        animationSpec = if (animationsOn) tween(Motion.enter) else snap(),
        label = "selectionBorder"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(Size.selectionIndicator)
            .graphicsLayer {
                alpha = appear
                scaleX = 0.85f + 0.15f * appear
                scaleY = 0.85f + 0.15f * appear
            }
    ) {
        Surface(
            shape = CircleShape,
            color = circleColor,
            border = BorderStroke(
                width = Size.hairline,
                color = borderColor
            ),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                if (selected || check > 0f) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        tint = checkColor,
                        modifier = Modifier
                            .size(Size.iconSm)
                            .graphicsLayer {
                                alpha = check
                                scaleX = 0.6f + 0.4f * check
                                scaleY = 0.6f + 0.4f * check
                            }
                    )
                }
            }
        }
    }
}
