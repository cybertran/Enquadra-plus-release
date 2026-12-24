package com.cybertran.enquadraplus.ui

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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** Verified government or parliamentary originals. External consultation only. */
internal data class OfficialLibraryEntry(
    val id: String,
    val title: String,
    val description: String,
    val url: String,
)
internal object OfficialLibraryCatalog {
    val entries = listOf(
        OfficialLibraryEntry(
            "ctb_changes",
            "CTB — alterações legislativas",
            "O texto compilado do Planalto identifica leis modificadoras junto dos dispositivos; " +
                "não é uma linha do tempo curada no aplicativo.",
            "https://www.planalto.gov.br/ccivil_03/leis/l9503compilado.htm",
        ),
        OfficialLibraryEntry(
            "vienna",
            "Convenção de Viena sobre Trânsito Viário",
            "Decreto nº 86.714/1981: texto promulgado pelo Brasil.",
            "https://www.planalto.gov.br/ccivil_03/decreto/1980-1989/d86714.htm",
        ),
        OfficialLibraryEntry(
            "rbut",
            "Regulamentação Básica Unificada de Trânsito — RBUT",
            "Decreto de 3 de agosto de 1993: acordo internacional; " +
                "consulta do texto original na Câmara dos Deputados.",
            "https://www2.camara.leg.br/legin/fed/decret_sn/1993/decreto-42495-3-agosto-1993-579013-publicacaooriginal-101953-pe.html",
        ),
        OfficialLibraryEntry(
            "constitution",
            "Constituição Federal",
            "Texto oficial com alterações e referências legislativas.",
            "https://www.planalto.gov.br/ccivil_03/constituicao/constituicao.htm",
        ),
        OfficialLibraryEntry(
            "penal",
            "Código Penal Brasileiro",
            "Decreto-Lei nº 2.848/1940, texto compilado.",
            "https://www.planalto.gov.br/ccivil_03/decreto-lei/del2848compilado.htm",
        ),
        OfficialLibraryEntry(
            "contraventions",
            "Lei das Contravenções Penais",
            "Decreto-Lei nº 3.688/1941, com alterações indicadas na fonte.",
            "https://www.planalto.gov.br/ccivil_03/decreto-lei/del3688.htm",
        ),
    )
}

@Composable
internal fun OfficialLibraryReferencesSection() {
    val handler = LocalUriHandler.current
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Biblioteca complementar",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = "Acesso aos textos oficiais pela internet. CTB, MBFT e atos CONTRAN/SENATRAN " +
                "continuam disponíveis nas consultas locais já existentes.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OfficialLibraryCatalog.entries.forEach { item ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = item.description,
                        style = MaterialTheme.typography.bodySmall,
                    )
                    OutlinedButton(
                        onClick = { handler.openUri(item.url) },
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("Abrir fonte oficial") }
                }
            }
        }
    }
}
