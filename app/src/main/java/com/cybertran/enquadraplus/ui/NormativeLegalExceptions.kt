package com.cybertran.enquadraplus.ui

import com.cybertran.enquadraplus.domain.model.NormativeAct
import java.net.URI

internal const val VISTORIA_RESOLUTION_1032_SOURCE =
    "https://www.gov.br/transportes/pt-br/assuntos/transito/conteudo-contran/" +
        "resolucoes/resolucao10322026.pdf"

/**
 * The published article 72 expressly retains exceptional, temporary applicability
 * of Resolutions 941/2022 and 977/2022, depending on UF, activity and SISV rollout.
 * The index's "revoked" status alone is insufficient to infer a concrete case.
 */
internal fun NormativeAct.vistoriaTransitionWarning(): String? =
    if (
        agency == "CONTRAN" &&
        actType == "RESOLUÇÃO" &&
        year == 2022 &&
        number in setOf(941, 977)
    ) {
        "A Resolução CONTRAN 1.032/2026 revogou este ato, mas seu art. 72, " +
            "parágrafo único, preserva aplicação transitória no que couber aos " +
            "procedimentos do art. 67, § 3º, e aos agentes do art. 68. " +
            "É necessário verificar a data, a Unidade Federativa, a obrigação " +
            "e o início da integração no SISV ou o término do prazo aplicável. " +
            "A simples situação 'revogada' não decide casos transitórios."
    } else {
        null
    }

/**
 * gov.br/Plone official links sometimes end in .pdf/@@display-file/file.
 * The app's secure PDF viewer expects the original .pdf landing URL and
 * already follows that specific same-origin binary link after HTML detection.
 */
internal fun String.officialPdfViewerLandingUrl(): String? {
    val original = runCatching { URI(this) }.getOrNull() ?: return null
    if (
        !original.scheme.equals("https", ignoreCase = true) ||
        original.host?.lowercase() !in setOf("gov.br", "www.gov.br") ||
        original.rawUserInfo != null || original.port !in setOf(-1, 443) ||
        original.rawFragment != null || original.rawQuery != null
    ) return null
    val suffixes = listOf("/@@display-file/file", "/%40%40display-file/file")
    val normalizedUrl = suffixes.firstOrNull { endsWith(it, ignoreCase = true) }
        ?.let { dropLast(it.length) } ?: this
    val normalized = runCatching { URI(normalizedUrl) }.getOrNull() ?: return null
    if (!normalized.path.startsWith("/transportes/pt-br/assuntos/transito/") ||
        normalized.rawPath.contains("..") ||
        !normalized.path.endsWith(".pdf", ignoreCase = true)
    ) return null
    return normalized.toString()
}
