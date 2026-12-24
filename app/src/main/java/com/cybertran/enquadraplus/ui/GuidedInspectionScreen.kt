package com.cybertran.enquadraplus.ui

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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val CHECK_STATUS = listOf(
    "reviewed" to "Conferido",
    "doubt" to "Dúvida",
    "na" to "Não se aplica",
    "none" to "Limpar",
)

/** Offline, ephemeral evidence checklist, never a legal compliance decision. */
@Composable
internal fun GuidedInspectionScreen(
    contentPadding: PaddingValues,
    selectedFlowId: String?,
    onSelectFlow: (String?) -> Unit,
) {
    val selected = selectedFlowId?.let(GuidedInspectionCatalog::find)
    var answers by rememberSaveable(selectedFlowId) {
        mutableStateOf<Map<String, String>>(emptyMap())
    }
    val handler = LocalUriHandler.current

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(contentPadding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (selected == null) {
            item {
                Text(
                    "Fiscalização guiada — consultas",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
            }
            item {
                Text(
                    "Selecione um roteiro para conferência dos fatos. " +
                        "Os itens são verificações documentais e técnicas, não " +
                        "autorizações nem enquadramentos automáticos.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            GuidedInspectionCatalog.flows.groupBy { it.group }.forEach { (group, flows) ->
                item(key = "header_" + group) {
                    Text(
                        group,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
                items(flows, key = { it.id }) { flow ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onSelectFlow(flow.id) },
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                flow.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                flow.checks.size.toString() + " etapas de conferência",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        } else {
            item {
                TextButton(onClick = { onSelectFlow(null) }) { Text("Voltar aos roteiros") }
            }
            item {
                Text(
                    selected.title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
            }
            item {
                Text(
                    selected.caveat,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            item {
                Text(
                    "Itens examinados: " + answers.count { it.value == "reviewed" } +
                        "/" + selected.checks.size + ". Dúvidas: " +
                        answers.count { it.value == "doubt" } + ". Não aplicáveis: " +
                        answers.count { it.value == "na" } +
                        ". Esses números não certificam regularidade.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            items(selected.checks, key = { it.id }) { step ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(9.dp),
                    ) {
                        Text(
                            step.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(step.why, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            step.legalBasis,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        HorizontalChoicePills(
                            options = CHECK_STATUS,
                            selectedId = answers[step.id] ?: "none",
                            onSelect = { code ->
                                answers = if (code == "none") {
                                    answers - step.id
                                } else {
                                    answers + (step.id to code)
                                }
                            },
                        )
                    }
                }
            }
            item {
                OutlinedButton(
                    onClick = { handler.openUri(selected.sourceUrl) },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Abrir fundamento oficial") }
            }
            if (selected.id == "motofrete" || selected.id == "mototaxi") {
                item {
                    OutlinedButton(
                        onClick = { handler.openUri(LAW12009_SOURCE) },
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("Lei 12.009/2009 — texto compilado") }
                }
                item {
                    OutlinedButton(
                        onClick = { handler.openUri(MP1360_EXPIRED) },
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("Histórico de vigência da MP 1.360/2026") }
                }
            }
            item {
                Text(
                    "Os estados são pessoais e temporários, não são gravados " +
                        "como prova, laudo ou autuação. Para qualquer infração, " +
                        "confira a ficha MBFT vigente e os fatos concretos.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

internal const val LAW12009_SOURCE =
    "https://www.planalto.gov.br/ccivil_03/_ato2007-2010/2009/lei/l12009.htm"
