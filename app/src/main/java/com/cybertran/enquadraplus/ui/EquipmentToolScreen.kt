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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.json.JSONObject

private data class EquipmentVehicle(
    val id: String,
    val label: String,
    val table: Int,
)

private data class EquipmentCell(
    val required: Boolean,
    val noteRefs: List<Int>,
)

private data class EquipmentRequirement(
    val id: String,
    val label: String,
    val reference: String,
    val cells: Map<String, EquipmentCell>,
)

private data class EquipmentCatalog(
    val sourceUrl: String,
    val sourcePageCount: Int,
    val explicitCellCount: Int,
    val requiredCellCount: Int,
    val vehicles: List<EquipmentVehicle>,
    val notes: Map<Int, String>,
    val requirements: List<EquipmentRequirement>,
)

@Composable
fun EquipmentToolScreen(
    contentPadding: PaddingValues,
    initialVehicleId: String? = null,
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val catalogResult = remember {
        runCatching {
            context.assets.open("tools/equipment_res993.json").bufferedReader().use { reader ->
                parseEquipmentCatalog(reader.readText())
            }
        }
    }
    val catalog = catalogResult.getOrNull()

    if (catalog == null) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding),
            contentPadding = PaddingValues(16.dp),
        ) {
            item {
                Text(
                    text = "Não foi possível carregar a matriz oficial de equipamentos.",
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
        return
    }

    // Reuse the audited matrix selection passed by the vehicle-first flow.
    // Unknown identifiers fail closed to the regular first option.
    var selectedId by rememberSaveable(initialVehicleId) {
        mutableStateOf(
            catalog.vehicles.firstOrNull { it.id == initialVehicleId }?.id
                ?: catalog.vehicles.first().id,
        )
    }
    val checked = remember { mutableStateListOf<String>() }
    val selected = catalog.vehicles.firstOrNull { it.id == selectedId } ?: catalog.vehicles.first()
    val applicable = catalog.requirements.mapNotNull { requirement ->
        val cell = requirement.cells[selected.id] ?: return@mapNotNull null
        if (cell.required) requirement to cell else null
    }
    // Additional equipment is sourced separately: never rewrite the Res. 993
    // matrix or claim that its 53 rows include the later Res. 1022 rules.
    val additional = additionalEquipmentForVehicle(selected.id)
    val visibleIds = (applicable.map { it.first.id } + additional.map { it.id }).toSet()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Text(
                text = "Equipamentos obrigatórios",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
        }

        item {
            Text(
                text = "Selecione o tipo de veículo.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        item {
            SearchableSingleChoiceSelector(
                label = "Tipo de veículo",
                options = catalog.vehicles.map { it.id to it.label },
                selectedId = selected.id,
                onSelect = { vehicleId ->
                    selectedId = vehicleId
                    checked.clear()
                },
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = selected.label,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = applicable.size.toString() +
                            " item(ns) assinalado(s) no Anexo I da Res. 993/2023",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    if (additional.isNotEmpty()) {
                        Text(
                            text = additional.size.toString() +
                                " equipamento(s) adicional(is) da Res. 1.022/2026",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                    Text(
                        text = "As marcações da matriz dependem das condições e exceções " +
                            "normativas. Confirme ano de fabricação, configuração, " +
                            "peso, lotação e uso antes de afirmar exigibilidade.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "Marcados nesta consulta: " +
                            checked.count { it in visibleIds } + "/" + visibleIds.size +
                            " (não comprova regularidade do veículo)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        items(
            items = applicable,
            key = { it.first.id },
        ) { (requirement, cell) ->
            val isChecked = requirement.id in checked
            ChecklistRow(
                title = requirement.label,
                checked = isChecked,
                onClick = {
                    if (isChecked) checked.remove(requirement.id)
                    else checked.add(requirement.id)
                },
                supportingLines = buildList {
                    if (requirement.reference.isNotBlank()) {
                        add(displayEquipmentReference(requirement.reference))
                    }
                    if (cell.noteRefs.isNotEmpty()) {
                        add("Confira as notas para verificar condições e exceções.")
                    }
                    cell.noteRefs.forEach { noteRef ->
                        catalog.notes[noteRef]?.let { note ->
                            add("Nota " + noteRef + ": " + note)
                        }
                    }
                },
            )
        }

        if (additional.isNotEmpty()) {
            item {
                Text(
                    text = "Equipamentos adicionais — Res. CONTRAN 1.022/2026",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
            items(
                items = additional,
                key = { it.id },
            ) { requirement ->
                val isChecked = requirement.id in checked
                ChecklistRow(
                    title = requirement.label,
                    checked = isChecked,
                    onClick = {
                        if (isChecked) checked.remove(requirement.id)
                        else checked.add(requirement.id)
                    },
                    supportingLines = listOf(requirement.legalBasis),
                )
            }
            if (selected.id == "quadriciclo_cabine") {
                item {
                    Text(
                        text = "Se for quadriciclo elétrico com cabine fechada, " +
                            "a Res. 1.022/2026, art. 8º, prevê dispensa de ABS/CBS " +
                            "nas condições ali definidas.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            item {
                Text(
                    text = "Ver fonte complementar — Resolução 1.022/2026",
                    modifier = Modifier.clickable {
                        uriHandler.openUri(QUADRICYCLE_RES_1022_URL)
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }

        item {
            Text(
                text = "Ver fonte — matriz 993/2023",
                modifier = Modifier.clickable {
                    uriHandler.openUri(catalog.sourceUrl)
                },
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

private fun parseEquipmentCatalog(raw: String): EquipmentCatalog {
    val root = JSONObject(raw)
    require(root.getInt("schemaVersion") == 1)
    require(root.getString("sourceUrl") == EQUIPMENT_RES_993_SOURCE_URL)
    require(root.getInt("sourcePageCount") == 53)

    val annex = root.getJSONObject("annexI")
    val explicitCellCount = annex.getInt("explicitCellCount")
    val requiredCellCount = annex.getInt("requiredCellCount")

    val vehiclesJson = annex.getJSONArray("vehicleTypes")
    val vehicles = buildList {
        repeat(vehiclesJson.length()) { index ->
            val item = vehiclesJson.getJSONObject(index)
            add(
                EquipmentVehicle(
                    id = item.getString("id"),
                    label = item.getString("label"),
                    table = item.getInt("table"),
                ),
            )
        }
    }

    val notesJson = annex.getJSONObject("notes")
    val notes = buildMap {
        notesJson.keys().forEach { key ->
            put(key.toInt(), notesJson.getString(key))
        }
    }

    val requirementsJson = annex.getJSONArray("requirements")
    val requirements = buildList {
        repeat(requirementsJson.length()) { index ->
            val item = requirementsJson.getJSONObject(index)
            val cellsJson = item.getJSONObject("cells")
            val cells = buildMap {
                vehicles.forEach { vehicle ->
                    put(vehicle.id, parseEquipmentCell(cellsJson.getString(vehicle.id)))
                }
            }
            add(
                EquipmentRequirement(
                    id = item.getString("id"),
                    label = item.getString("label"),
                    reference = item.optString("reference"),
                    cells = cells,
                ),
            )
        }
    }

    require(vehicles.size == 16 && vehicles.map { it.id }.toSet().size == 16)
    require(requirements.size == 53 && requirements.map { it.id }.toSet().size == 53)
    require(notes.keys == (1..49).toSet())
    require(explicitCellCount == requirements.size * vehicles.size)
    require(
        requiredCellCount == requirements.sumOf { requirement ->
            requirement.cells.values.count { it.required }
        },
    )
    require(
        requirements.all { requirement ->
            requirement.cells.keys == vehicles.map { it.id }.toSet()
        },
    )
    require(
        requirements
            .flatMap { it.cells.values }
            .flatMap { it.noteRefs }
            .all { it in notes },
    )

    return EquipmentCatalog(
        sourceUrl = root.getString("sourceUrl"),
        sourcePageCount = root.getInt("sourcePageCount"),
        explicitCellCount = explicitCellCount,
        requiredCellCount = requiredCellCount,
        vehicles = vehicles,
        notes = notes,
        requirements = requirements,
    )
}

private fun parseEquipmentCell(value: String): EquipmentCell {
    if (value == "-") return EquipmentCell(required = false, noteRefs = emptyList())
    require(value == "X" || value.startsWith("X:"))

    val notes = value
        .substringAfter(':', missingDelimiterValue = "")
        .takeIf { it.isNotBlank() }
        ?.split(',')
        ?.map { it.toInt() }
        .orEmpty()

    return EquipmentCell(required = true, noteRefs = notes)
}
