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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val TOM_UFS = listOf(
    "AC", "AL", "AP", "AM", "BA", "CE", "DF", "ES", "GO", "MA", "MT", "MS",
    "MG", "PA", "PB", "PR", "PE", "PI", "RJ", "RN", "RS", "RO", "RR", "SC", "SP", "SE", "TO",
)

@Composable
internal fun TomMunicipalityScreen(contentPadding: PaddingValues) {
    val context = LocalContext.current
    val repo = remember(context) { TomMunicipalityRepository(context) }
    val scope = rememberCoroutineScope()
    val handler = LocalUriHandler.current
    var rows by remember { mutableStateOf<List<TomMunicipality>>(emptyList()) }
    var cacheTimestamp by remember { mutableStateOf<Long?>(null) }
    var busy by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var query by rememberSaveable { mutableStateOf("") }
    var uf by rememberSaveable { mutableStateOf("all") }

    LaunchedEffect(repo) {
        try {
            val cached = withContext(Dispatchers.IO) { repo.readCached() }
            if (cached != null) {
                rows = cached.first
                cacheTimestamp = cached.second
            } else {
                val fresh = withContext(Dispatchers.IO) { repo.downloadAndCache() }
                rows = fresh.first
                cacheTimestamp = fresh.second
            }
        } catch (cancel: CancellationException) {
            throw cancel
        } catch (_: Exception) {
            error = "Não foi possível obter a tabela da Receita Federal. " +
                "Confira a conexão e tente novamente."
        } finally {
            busy = false
        }
    }

    val matches = remember(rows, query, uf) {
        searchTomMunicipalities(rows, query, uf.takeUnless { it == "all" })
    }
    val timestamp = cacheTimestamp?.takeIf { it > 0 }?.let {
        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("pt", "BR")).format(Date(it))
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(contentPadding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Text(
                "Códigos de municípios — TOM",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
        }
        item {
            Text(
                "Consulta por nome, código TOM, código IBGE ou UF. Os códigos TOM e IBGE " +
                    "são campos diferentes; confira qual o procedimento exige.",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        item {
            Text(
                TOM_PUBLICATION_LABEL + (timestamp?.let {
                    " • Base salva no aparelho em $it"
                } ?: " • Dados ainda não baixados"),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        item {
            OutlinedButton(
                onClick = {
                    if (busy) return@OutlinedButton
                    busy = true
                    error = null
                    scope.launch {
                        try {
                            val next = withContext(Dispatchers.IO) { repo.downloadAndCache() }
                            rows = next.first
                            cacheTimestamp = next.second
                        } catch (cancel: CancellationException) {
                            throw cancel
                        } catch (_: Exception) {
                            error = "Atualização indisponível. " +
                                "A base salva permanece para consulta, se houver."
                        } finally {
                            busy = false
                        }
                    }
                },
                enabled = !busy,
                modifier = Modifier.fillMaxWidth(),
            ) { Text(if (busy) "Carregando tabela…" else "Atualizar tabela TOM") }
        }
        if (error != null) {
            item {
                Text(
                    error.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { if (it.length <= 80) query = it },
                label = { Text("Município ou código TOM / IBGE") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        item {
            HorizontalChoicePills(
                options = listOf("all" to "Todas as UFs") + TOM_UFS.map { it to it },
                selectedId = uf,
                onSelect = { uf = it },
            )
        }
        if (matches.isEmpty()) {
            item {
                Text(
                    if (rows.isEmpty()) {
                        "A tabela TOM ainda não está disponível neste aparelho."
                    } else if (query.isBlank() && uf == "all") {
                        "Digite um nome ou código, ou selecione uma UF."
                    } else {
                        "Nenhum município encontrado nesta base. Confira o código ou a grafia."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        items(matches, key = { it.tomCode }) { row ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        (row.ibgeName.ifBlank { row.tomName }) + " — " + row.uf,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text("TOM: " + row.tomCode, style = MaterialTheme.typography.bodyMedium)
                    Text("IBGE: " + row.ibgeCode, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        if (matches.size == 60) {
            item {
                Text(
                    "Exibindo até 60 resultados. Refine a busca para localizar o município.",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
        item {
            Text(
                "A tabela publicada em 2023 pode estar desatualizada. " +
                    "Para confirmar o código vigente, use também a consulta " +
                    "oficial TOM-Web, que exige acesso à internet.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        item {
            OutlinedButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    handler.openUri(
                        "https://www.tomweb.receita.fazenda.gov.br/TomWeb/" +
                            "municipio/consultarMunicipioPorCodigoNome.jsf",
                    )
                },
            ) { Text("Conferir código atual no TOM-Web") }
        }
        item {
            OutlinedButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = { handler.openUri(TOM_CSV_SOURCE_PAGE) },
            ) { Text("Ver dataset oficial da Receita Federal") }
        }
    }
}
