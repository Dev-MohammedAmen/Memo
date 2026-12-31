package com.mohammed.notes.feature.note.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mohammed.notes.R
import com.mohammed.notes.ui.components.InkPanel
import com.mohammed.notes.ui.components.pressScale
import com.mohammed.notes.ui.theme.OnInk
import com.mohammed.notes.ui.theme.Space
import com.mohammed.notes.ui.theme.accent
import com.mohammed.notes.ui.theme.disabledContent

/**
 * Contextual bar shown instead of the app bar while selecting.
 *
 * The previous version used filled `Button`s with a transparent container and no alpha
 * change when disabled, so Pin and Delete looked fully live with nothing selected. The
 * disabled state is explicit now, and the row mirrors for RTL automatically. Actions
 * size themselves from their content (with a comfortable minimum) so labels stay readable
 * at large system font scales instead of overflowing a fixed-height box.
 */
@Composable
fun SelectModeTopBar(
    selectedCount: Int,
    onClose: () -> Unit,
    onToggleSelectAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    InkPanel(modifier = modifier, phase = { 1.2f }) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(
                    WindowInsets.systemBars
                        .union(WindowInsets.displayCutout)
                        .only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
                )
                .padding(horizontal = Space.sm, vertical = Space.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onClose) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = stringResource(R.string.action_clear_selection),
                    tint = OnInk
                )
            }
            Text(
                text = pluralStringResource(R.plurals.selected_count, selectedCount, selectedCount),
                style = MaterialTheme.typography.titleMedium,
                color = OnInk,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onToggleSelectAll) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.List,
                    contentDescription = stringResource(R.string.action_select_all),
                    tint = OnInk
                )
            }
        }
    }
}

@Composable
fun SelectModeActionBar(
    selectedCount: Int,
    allSelected: Boolean,
    onPinClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
    primaryLabel: String = stringResource(
        if (allSelected) R.string.action_unpin else R.string.action_pin
    ),
    primaryIcon: @Composable () -> Unit = {
        Icon(
            painter = painterResource(
                if (allSelected) R.drawable.ic_pin_24 else R.drawable.ic_pin_outline_24
            ),
            contentDescription = null,
            modifier = Modifier.size(22.dp)
        )
    },
    /** Present only on the note list — the private area has nothing left to hide into. */
    onSecondaryClick: (() -> Unit)? = null,
    secondaryLabel: String = "",
    secondaryIcon: (@Composable () -> Unit)? = null
) {
    val enabled = selectedCount > 0

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 12.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(
                    WindowInsets.systemBars
                        .union(WindowInsets.displayCutout)
                        .only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)
                )
                .padding(horizontal = Space.md, vertical = Space.sm),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            SelectAction(
                label = primaryLabel,
                enabled = enabled,
                tint = MaterialTheme.colorScheme.accent,
                onClick = onPinClick,
                icon = primaryIcon
            )
            if (onSecondaryClick != null && secondaryIcon != null) {
                SelectAction(
                    label = secondaryLabel,
                    enabled = enabled,
                    tint = MaterialTheme.colorScheme.accent,
                    onClick = onSecondaryClick,
                    icon = secondaryIcon
                )
            }
            SelectAction(
                label = stringResource(R.string.action_delete),
                enabled = enabled,
                tint = MaterialTheme.colorScheme.error,
                onClick = onDeleteClick,
                icon = {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                }
            )
        }
    }
}

@Composable
private fun SelectAction(
    label: String,
    enabled: Boolean,
    tint: Color,
    onClick: () -> Unit,
    icon: @Composable () -> Unit
) {
    val resolved = if (enabled) tint else MaterialTheme.colorScheme.disabledContent
    val source = remember { MutableInteractionSource() }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Space.xs, Alignment.CenterVertically),
        modifier = Modifier
            .sizeIn(minWidth = 96.dp, minHeight = 64.dp)
            .pressScale(source, 0.9f)
            .clip(MaterialTheme.shapes.medium)
            .clickable(
                interactionSource = source,
                indication = ripple(),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
    ) {
        CompositionLocalProvider(LocalContentColor provides resolved) { icon() }
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = resolved
        )
    }
}
