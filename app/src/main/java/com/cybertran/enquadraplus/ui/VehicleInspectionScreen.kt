package com.cybertran.enquadraplus.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.json.JSONObject

/**
 * Vehicle categories are read from the same already-audited Res. 993/2023
 * equipment matrix as EquipmentToolScreen, never from a third-party catalog.
 * These are equipment-table types, NOT L/M/N/O homologation classifications.
 */
internal data class VehicleInspectionType(
    val id: String,
    val label: String,
)

internal data class VehicleInspectionIndex(
    val sourceUrl: String,
    val vehicles: List<VehicleInspectionType>,
)

internal fun parseVehicleInspectionIndex(raw: String): VehicleInspectionIndex {
    val json = JSONObject(raw)
    require(json.getInt("schemaVersion") == 1) {
        "Versão da matriz de equipamentos incompatível."
    }
    val sourceUrl = json.getString("sourceUrl")
    require(sourceUrl == EQUIPMENT_RES_993_SOURCE_URL) {
        "A origem da matriz não corresponde à fonte oficial auditada."
    }
    val annex = json.getJSONObject("annexI")
    val types = annex.getJSONArray("vehicleTypes")
    val vehicles = buildList {
        repeat(types.length()) { index ->
            val type = types.getJSONObject(index)
            val id = type.getString("id")
            val label = type.getString("label")
            val table = type.getInt("table")
            require(id.matches(Regex("[a-z][a-z0-9_]*"))) {
                "Identificador de veículo inválido."
            }
            require(label.isNotBlank() && label.length <= 120 && table in 1..4) {
                "Tipo de veículo sem referência válida na matriz."
            }
            add(VehicleInspectionType(id, label))
        }
    }
    require(vehicles.size == 16 && vehicles.map { it.id }.toSet().size == 16) {
        "Matriz de veículos incompleta ou com identificadores repetidos."
    }
    // Do not expose a category selector backed by a truncated equipment annex.
    val rows = annex.getJSONArray("requirements")
    require(rows.length() == 53 && annex.getInt("explicitCellCount") == 848) {
        "Matriz de equipamentos incompleta."
    }
    require((0 until rows.length()).all { row ->
        val cells = rows.getJSONObject(row).getJSONObject("cells")
        vehicles.all { type -> cells.has(type.id) }
    }) {
        "Células da matriz de equipamentos incompletas."
    }
    return VehicleInspectionIndex(sourceUrl, vehicles)
}

@Composable
internal fun VehicleInspectionScreen(
    contentPadding: PaddingValues,
    selectedVehicleId: String?,
    onSelectVehicle: (String) -> Unit,
    onOpenEquipment: (String) -> Unit,
    onOpenCnh: () -> Unit,
    onSearchInfractions: () -> Unit,
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val index = remember {
        runCatching {
            context.assets.open("tools/equipment_res993.json")
                .bufferedReader()
                .use { parseVehicleInspectionIndex(it.readText()) }
        }.getOrNull()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (index == null) {
            item {
                Text(
                    text = "Não foi possível carregar os tipos de veículos da base oficial.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.error,
                )
            }
            return@LazyColumn
        }

        item {
            Text(
                text = "Selecione o tipo de veículo para iniciar a consulta.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        item {
            SearchableSingleChoiceSelector(
                label = "Tipo de veículo",
                options = index.vehicles.map { it.id to it.label },
                selectedId = selectedVehicleId.orEmpty(),
                onSelect = onSelectVehicle,
            )
        }

        val selected = index.vehicles.firstOrNull { it.id == selectedVehicleId }
        if (selected != null) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = selected.label,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Button(
                            onClick = { onOpenEquipment(selected.id) },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Conferir equipamentos obrigatórios")
                        }
                        OutlinedButton(
                            onClick = onOpenCnh,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Consultar habilitação")
                        }
                        if (isQuadricycle(selected.id)) {
                            Text(
                                text = "Quadriciclo: a Resolução CONTRAN 1.022/2026 " +
                                    "traz equipamentos e regras de habilitação e circulação " +
                                    "adicionais. Consulte os detalhes antes da fiscalização.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        OutlinedButton(
                            onClick = onSearchInfractions,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Pesquisar infrações")
                        }
                        Text(
                            text = "A seleção organiza a consulta; nenhuma infração ou " +
                                "irregularidade é concluída automaticamente.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        TextButton(onClick = { uriHandler.openUri(index.sourceUrl) }) {
                            Text("Ver fonte oficial dos equipamentos")
                        }
                    }
                }
            }
        }
    }
}

internal const val EQUIPMENT_RES_993_SOURCE_URL =
    "https://www.gov.br/transportes/pt-br/assuntos/transito/conteudo-contran/resolucoes/Resolucao9932023Anexo.pdf"
