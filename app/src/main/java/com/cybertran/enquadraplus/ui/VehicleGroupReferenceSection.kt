package com.cybertran.enquadraplus.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** Interactive source-linked groups, not vehicle-to-MBFT mapping. */
@Composable
internal fun VehicleGroupReferenceSection() {
    var expandedId by rememberSaveable { mutableStateOf<String?>(null) }
    val handler = LocalUriHandler.current
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Grupos técnicos — consulta", style = MaterialTheme.typography.titleMedium)
        Text(
            "Selecione um grupo. A classe não substitui a classificação cadastral " +
                "nem o checklist da Resolução 993/2023.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        VehicleGroupReferenceCatalog.groups.forEach { group ->
            Card(
                modifier = Modifier.fillMaxWidth().clickable {
                    expandedId = if (expandedId == group.id) null else group.id
                },
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        group.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(group.description, style = MaterialTheme.typography.bodySmall)
                    if (expandedId == group.id) {
                        group.checks.forEach { check ->
                            Text(check, style = MaterialTheme.typography.bodyMedium)
                        }
                        OutlinedButton(
                            onClick = { handler.openUri(group.sourceUrl) },
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text("Abrir critério na fonte oficial") }
                        Text(
                            "Referência técnica: não classifica automaticamente " +
                                "veículo nem determina infração.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
