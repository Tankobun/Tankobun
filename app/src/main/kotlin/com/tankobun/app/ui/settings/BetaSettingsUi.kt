package com.tankobun.app.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tankobun.app.LocalTankobunStyle
import com.tankobun.app.MainViewModel
import com.tankobun.app.R
import com.tankobun.app.state.TankobunUiState
import com.tankobun.app.tankobunString
import com.tankobun.app.ui.components.TankobunPanel
import com.tankobun.app.ui.icons.TankobunIcons

/** Features that are still being tested. Each is off until the user turns it on after a warning. */
private enum class BetaFeature(val title: Int, val description: Int, val warning: Int) {
    NOVEL_READER(R.string.beta_novel_reader, R.string.beta_novel_reader_desc, R.string.beta_novel_reader_warning),
    MANGABAKA(R.string.beta_mangabaka, R.string.beta_mangabaka_desc, R.string.beta_mangabaka_warning),
    COVER_FOCUS(R.string.beta_cover_focus, R.string.beta_cover_focus_desc, R.string.beta_cover_focus_warning),
}

@Composable
internal fun BetaFeaturesSettingsScreen(
    state: TankobunUiState,
    viewModel: MainViewModel,
    modifier: Modifier = Modifier,
) {
    var pendingFeature by rememberSaveable { mutableStateOf<BetaFeature?>(null) }
    fun enabled(feature: BetaFeature) = when (feature) {
        BetaFeature.NOVEL_READER -> state.betaNovelReaderEnabled
        BetaFeature.MANGABAKA -> state.betaMangaBakaEnabled
        BetaFeature.COVER_FOCUS -> state.betaCoverFocusEnabled
    }
    fun set(feature: BetaFeature, enabled: Boolean) = when (feature) {
        BetaFeature.NOVEL_READER -> viewModel.setBetaNovelReaderEnabled(enabled)
        BetaFeature.MANGABAKA -> viewModel.setBetaMangaBakaEnabled(enabled)
        BetaFeature.COVER_FOCUS -> viewModel.setBetaCoverFocusEnabled(enabled)
    }
    SettingsDetailPanel(
        title = tankobunString(R.string.settings_beta),
        subtitle = tankobunString(R.string.settings_beta_subtitle),
        modifier = modifier,
    ) {
        BetaWarningPanel(tankobunString(R.string.settings_beta_warning))
        BetaFeature.entries.forEach { feature ->
            BetaToggleRow(
                title = tankobunString(feature.title),
                subtitle = tankobunString(feature.description),
                checked = enabled(feature),
                // Turning a feature on always goes through its warning; turning it off is immediate.
                onCheckedChange = { checked -> if (checked) pendingFeature = feature else set(feature, false) },
            )
        }
    }
    pendingFeature?.let { feature ->
        AlertDialog(
            onDismissRequest = { pendingFeature = null },
            icon = { Icon(TankobunIcons.Warning, contentDescription = null) },
            title = { Text(tankobunString(R.string.beta_enable_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(tankobunString(feature.warning))
                    Text(
                        tankobunString(R.string.beta_enable_reversible),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    pendingFeature = null
                    set(feature, true)
                }) { Text(tankobunString(R.string.beta_enable_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { pendingFeature = null }) { Text(tankobunString(R.string.common_cancel)) }
            },
        )
    }
}

/** A small "BETA" label for features and settings that are still being tested. */
@Composable
internal fun BetaBadge(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = LocalTankobunStyle.current.themeShapes.indicator,
        color = MaterialTheme.colorScheme.tertiaryContainer,
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
    ) {
        Text(
            tankobunString(R.string.beta_badge),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
        )
    }
}

@Composable
private fun BetaWarningPanel(text: String) {
    TankobunPanel(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(TankobunIcons.Warning, contentDescription = null, modifier = Modifier.size(20.dp))
            Text(text, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun BetaToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    TankobunPanel(
        modifier = Modifier.fillMaxWidth(),
        color = LocalTankobunStyle.current.colors.panel,
        contentColor = LocalTankobunStyle.current.colors.panelContent,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onCheckedChange(!checked) }
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        title,
                        modifier = Modifier.weight(1f, fill = false),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    BetaBadge()
                }
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}
