package com.cybertran.enquadraplus.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * A small reference centre, not a second copy of the official infractions or
 * normative databases. No source content is promoted to a new authoritative DB.
 */
@Composable
internal fun ComplementaryToolsScreen(
    contentPadding: PaddingValues,
    selectedTopicId: String?,
    onSelectTopic: (String?) -> Unit,
    onOpenVehicleInspection: () -> Unit,
    onOpenTom: () -> Unit,
    onOpenGuided: (String?) -> Unit,
) {
    val selected = selectedTopicId?.let(ComplementaryReferenceCatalog::find)
    val uriHandler = LocalUriHandler.current

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(contentPadding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (selected == null) {
            item {
                Text(
                    text = "Consultas complementares",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            item {
                Text(
                    text = "Orientações curtas produzidas a partir das normas e acesso " +
                        "a consultas oficiais. A ficha MBFT e o texto vigente devem " +
                        "ser conferidos antes de qualquer autuação.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            items(ComplementaryReferenceCatalog.topics, key = { it.id }) { topic ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onSelectTopic(topic.id) },
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = topic.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = topic.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        } else {
            item {
                TextButton(onClick = { onSelectTopic(null) }) {
                    Text("Voltar às consultas")
                }
            }
            item {
                Text(
                    text = selected.title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            item {
                Text(
                    text = selected.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (selected.id == "tom") {
                item {
                    OutlinedButton(
                        onClick = onOpenTom,
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("Pesquisar códigos TOM no aplicativo") }
                }
            }
            if (selected.id in listOf("motofrete", "mobility", "groups")) {
                item {
                    OutlinedButton(
                        onClick = {
                            onOpenGuided(
                                if (selected.id == "motofrete") "motofrete" else null,
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("Abrir fiscalização guiada") }
                }
            }
            if (selected.id == "groups") {
                item { VehicleGroupReferenceSection() }
            }
            if (selected.id == "films") {
                item { GlassTransmittanceQuickCheck() }
            }
            if (selected.id == "children") {
                item { ChildRestraintQuickCheck() }
            }
            items(selected.notes) { note ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ),
                ) {
                    Text(
                        text = note,
                        modifier = Modifier.padding(14.dp),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
            if (selected.warning.isNotBlank()) {
                item {
                    Text(
                        text = selected.warning,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            item {
                Text(
                    text = "Consultar fontes e serviços oficiais",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            items(selected.sources, key = { it.url }) { source ->
                OutlinedButton(
                    onClick = { uriHandler.openUri(source.url) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(source.label)
                }
            }
            if (selected.id == "groups") {
                item {
                    OutlinedButton(
                        onClick = onOpenVehicleInspection,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Abrir seleção de veículos (matriz 993/2023)")
                    }
                }
            }
        }
    }
}
