package com.nicodemus.shelf.feature.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nicodemus.shelf.R
import com.nicodemus.shelf.core.designsystem.ShelfTheme
import com.nicodemus.shelf.core.model.ShelfSortOrder
import com.nicodemus.shelf.core.model.ThemeMode

@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onAction: (SettingsAction) -> Unit,
    dynamicColorSupported: Boolean,
    modifier: Modifier = Modifier
) {
    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            SectionTitle(R.string.settings_section_appearance)
            ThemePicker(
                selected = state.settings.themeMode,
                onSelect = { onAction(SettingsAction.SelectThemeMode(it)) }
            )

            if (dynamicColorSupported) {
                SwitchRow(
                    title = R.string.settings_dynamic_color,
                    summary = R.string.settings_dynamic_color_summary,
                    checked = state.settings.dynamicColor,
                    onCheckedChange = { onAction(SettingsAction.SetDynamicColor(it)) }
                )
            }

            SectionTitle(R.string.settings_section_shelf)
            SortOrderPicker(
                selected = state.settings.sortOrder,
                onSelect = { onAction(SettingsAction.SelectSortOrder(it)) }
            )
        }
    }
}

@Composable
private fun SectionTitle(@StringRes title: Int) {
    Text(
        text = stringResource(title),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 16.dp)
    )
}

@Composable
private fun ThemePicker(selected: ThemeMode, onSelect: (ThemeMode) -> Unit) {
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        ThemeMode.entries.forEachIndexed { index, mode ->
            SegmentedButton(
                selected = mode == selected,
                onClick = { onSelect(mode) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = ThemeMode.entries.size)
            ) {
                Text(stringResource(mode.labelRes()))
            }
        }
    }
}

@Composable
private fun SwitchRow(
    @StringRes title: Int,
    @StringRes summary: Int,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
            .padding(vertical = 8.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = stringResource(title), style = MaterialTheme.typography.bodyLarge)
            Text(
                text = stringResource(summary),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = null)
    }
}

@Composable
private fun SortOrderPicker(selected: ShelfSortOrder, onSelect: (ShelfSortOrder) -> Unit) {
    Column(modifier = Modifier.selectableGroup()) {
        ShelfSortOrder.entries.forEach { order ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(selected = order == selected, role = Role.RadioButton, onClick = { onSelect(order) })
                    .padding(vertical = 8.dp)
            ) {
                RadioButton(selected = order == selected, onClick = null)
                Text(
                    text = stringResource(order.labelRes()),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(start = 16.dp)
                )
            }
        }
    }
}

@StringRes
private fun ThemeMode.labelRes(): Int = when (this) {
    ThemeMode.SYSTEM -> R.string.settings_theme_system
    ThemeMode.LIGHT -> R.string.settings_theme_light
    ThemeMode.DARK -> R.string.settings_theme_dark
}

@StringRes
private fun ShelfSortOrder.labelRes(): Int = when (this) {
    ShelfSortOrder.RECENTLY_ADDED -> R.string.settings_sort_recent
    ShelfSortOrder.TITLE -> R.string.settings_sort_title
    ShelfSortOrder.AUTHOR -> R.string.settings_sort_author
}

@Preview(showBackground = true)
@Composable
private fun SettingsScreenPreview() {
    ShelfTheme(dynamicColor = false) {
        SettingsScreen(
            state = SettingsUiState(isLoading = false),
            onAction = {},
            dynamicColorSupported = true
        )
    }
}
