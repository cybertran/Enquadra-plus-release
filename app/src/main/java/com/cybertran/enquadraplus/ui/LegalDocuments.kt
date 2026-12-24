// SPDX-License-Identifier: LicenseRef-EPIL-1.0
package com.cybertran.enquadraplus.ui

import android.content.Context
import android.widget.Toast
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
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

private enum class LegalPage(val heading: String, val asset: String) {
    PRIVACY("Política de Privacidade", "privacy/notice.txt"),
    TERMS("Termos de Uso", "privacy/terms.txt"),
}

@Composable
internal fun LegalDocuments() {
    var selected by rememberSaveable { mutableStateOf<LegalPage?>(null) }
    Column {
        LegalPage.entries.forEach { page ->
            TextButton(onClick = { selected = page }) { Text(page.heading) }
        }
    }
    selected?.let { page -> LegalReader(page) { selected = null } }
}

@Composable
private fun LegalReader(page: LegalPage, close: () -> Unit) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val assets = context.assets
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
        dismissButton = { TextButton(onClick = { openLegalUri(context, uriHandler, RESPONSIBLE_URL) }) { Text("Identificação") } },
        confirmButton = { TextButton(onClick = close) { Text("Fechar") } },
    )
}

internal fun openLegalUri(context: Context, uriHandler: UriHandler, uri: String) {
    try {
        uriHandler.openUri(uri)
    } catch (_: IllegalArgumentException) {
        Toast.makeText(context, "Não foi possível abrir o endereço neste aparelho.", Toast.LENGTH_LONG).show()
    }
}
