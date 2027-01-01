// SPDX-License-Identifier: LicenseRef-EPIL-1.0
package com.cybertran.enquadraplus.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private enum class LicensePage(val heading: String, val asset: String) {
    PROJECT("Licença do Enquadra+ (EPIL-1.1)", "licenses/EPIL-1.1.txt"),
    HISTORICAL("Licença anterior (EPIL-1.0)", "licenses/EPIL-1.0.txt"),
    THIRD_PARTY("Licenças de terceiros", "licenses/THIRD_PARTY.txt"),
}

@Composable
internal fun LicenseInfo() {
    var selected by rememberSaveable { mutableStateOf<LicensePage?>(null) }
    Column {
        LicensePage.entries.forEach { page ->
            TextButton(onClick = { selected = page }) { Text(page.heading) }
        }
    }
    selected?.let { page -> LicenseReader(page) { selected = null } }
}

@Composable
private fun LicenseReader(page: LicensePage, close: () -> Unit) {
    val assets = LocalContext.current.assets
    val paragraphs by produceState<List<String>?>(null, page, assets) {
        value = withContext(Dispatchers.IO) {
            try {
                // Only read fixed, bundled text. No URI or path supplied by the user.
                assets.open(page.asset).bufferedReader(Charsets.UTF_8).use { reader ->
                    reader.readText().split("\n\n").filter { it.isNotBlank() }
                }
            } catch (_: IOException) {
                emptyList()
            }
        }
    }
    AlertDialog(
        onDismissRequest = close,
        title = { Text(page.heading) },
        text = {
            val lines = paragraphs
            when {
                lines == null -> Text("Carregando texto…")
                lines.isEmpty() -> Text("Não foi possível abrir este texto. Feche e tente novamente.")
                else -> LazyColumn(Modifier.fillMaxWidth().heightIn(max = 420.dp)) {
                    items(lines) { paragraph ->
                        SelectionContainer {
                            Text(text = paragraph + "\n", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = close) { Text("Fechar") } },
    )
}
