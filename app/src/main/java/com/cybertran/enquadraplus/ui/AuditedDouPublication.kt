package com.cybertran.enquadraplus.ui

import com.cybertran.enquadraplus.domain.model.NormativeAct

/** Exact recovered primary publications. Catalog URLs remain index provenance. */
internal data class AuditedDouPublication(
    val number: Int,
    val date: String,
    val journal: Int,
    val page: Int,
    val sha256: String,
) {
    val pdfUrl: String
        get() = "https://pesquisa.in.gov.br/imprensa/servlet/INPDFViewer?" +
            "jornal=$journal&pagina=$page&data=$date&captchafield=firstAccess"
    val gazetteUrl: String
        get() = "https://pesquisa.in.gov.br/imprensa/jsp/visualiza/index.jsp?" +
            "data=$date&jornal=$journal&pagina=$page"
}

private val auditedDouPublications = listOf(
    AuditedDouPublication(382, "17/06/2026", 515, 453,
        "E0761965CF5DF7BA0FED41D88D4B010170F7A7108BE19A4987448CF0F0224928"),
    AuditedDouPublication(968, "13/11/2026", 515, 195,
        "8759F81095225E6975BE5570E7E8C2E6E27BF820B1235317988D0FD7E6F7ACE9"),
    AuditedDouPublication(1064, "07/12/2026", 600, 47,
        "8C03F47D59ED82BAC74D69EE2E6E4395672D61954A8F0EA6C8C0A9727516F3EA"),
)

internal fun NormativeAct.auditedDouPublication(): AuditedDouPublication? =
    if (agency == "SENATRAN" && actType == "PORTARIA" && year == 2026 &&
        id == "senatran-portaria-2026-$number"
    ) auditedDouPublications.firstOrNull { it.number == number } else null

/** Exact string equality intentionally rejects alternate hosts, queries, and paths. */
internal fun auditedDouPdf(url: String): AuditedDouPublication? =
    auditedDouPublications.firstOrNull { it.pdfUrl == url }
