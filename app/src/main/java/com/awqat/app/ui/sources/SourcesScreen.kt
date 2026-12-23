package com.awqat.app.ui.sources

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.awqat.app.AppContainer
import com.awqat.app.core.model.SourceInfo
import com.awqat.app.core.model.SourceStatus

@Composable
fun SourcesScreen(
    container: AppContainer,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val viewModel: SourcesViewModel = viewModel(
        factory = viewModelFactory {
            initializer { SourcesViewModel(container.sourcesRepository) }
        },
    )
    val sources by viewModel.state.collectAsStateWithLifecycle()
    val uriHandler = LocalUriHandler.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (onBack != null) {
            com.awqat.app.ui.components.BackHeader(
                title = "Sources & licences",
                kicker = "Credits",
                onBack = onBack,
                modifier = Modifier.padding(start = 0.dp),
            )
        } else {
            com.awqat.app.ui.components.ScreenHeading(kicker = "Credits", title = "Sources & licences")
        }
        Text(
            "Every source this app bundles or checks, with its licence and version. " +
                "Nothing ships without confirmed reuse terms and attribution.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        val list = sources
        if (list == null) {
            Text("Loading…")
        } else {
            list.forEach { source ->
                SourceCard(
                    source = source,
                    openUri = { uriHandler.openUri(it) },
                )
            }
        }
    }
}

@Composable
private fun SourceCard(source: SourceInfo, openUri: (String) -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    source.name,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                )
                StatusBadge(source.status)
            }

            Text(
                source.url,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.clickable { openUri(source.url) },
            )

            Text(
                "Licence: ${source.licence}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            source.licenceUrl?.let { url ->
                Text(
                    url,
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.clickable { openUri(url) },
                )
            }
            Text(
                "Version: ${source.version}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    source.attribution,
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            source.audioCredit?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            source.changes?.let {
                Text(
                    "Changes: $it",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            source.notice?.let { notice ->
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        notice,
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusBadge(status: SourceStatus) {
    val (label, color) = when (status) {
        SourceStatus.BUNDLED -> "Bundled" to MaterialTheme.colorScheme.primary
        SourceStatus.PENDING_IMPORT -> "Pending import" to MaterialTheme.colorScheme.tertiary
        SourceStatus.CROSS_CHECK_ONLY -> "Cross-check only" to MaterialTheme.colorScheme.secondary
        SourceStatus.COMPARISON_ONLY -> "Comparison only" to MaterialTheme.colorScheme.outline
    }
    Surface(
        shape = RoundedCornerShape(50),
        color = color.copy(alpha = 0.14f),
    ) {
        Text(
            label,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            color = color,
            style = MaterialTheme.typography.labelSmall,
        )
    }
}
