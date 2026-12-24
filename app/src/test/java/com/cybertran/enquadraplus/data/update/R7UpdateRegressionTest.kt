package com.cybertran.enquadraplus.data.update

import java.net.SocketException
import java.net.SocketTimeoutException
import javax.net.ssl.SSLHandshakeException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class R7UpdateRegressionTest {
    @Test
    fun adjacentLinksAndThousandSeparatorsReproduceAuditedIdentity() {
        val cases = listOf(
            Triple(2014, listOf("493", "retificação - Maio", "retificação - Agosto"), "493-retificacao-maio-retificacao-agosto"),
            Triple(2018, listOf("740", "Anexo", "Anexo II"), "740-anexo-anexo-ii"),
            Triple(2020, listOf("789", "Compilada", "Integral"), "789-compilada-integral"),
            Triple(2021, listOf("859", "Compilada", "Integral"), "859-compilada-integral"),
            Triple(2021, listOf("870", "Anexo I", "Anexo II"), "870-anexo-i-anexo-ii"),
            Triple(2022, listOf("918", "Compilada", "Integral"), "918-compilada-integral"),
            Triple(2022, listOf("923", "Compilada", "Integral"), "923-compilada-integral"),
            Triple(2026, listOf("1.026", "Retificação", "Circular nº 2"), "1026-retificacao-circular-no-2"),
        )
        cases.forEach { (year, parts, suffix) ->
            val label = parts.joinToString("") { "<a href='doc.pdf'>$it</a>" }
            val row = "<table><tr><td>$label</td><td>01.01.$year</td><td>01.01.$year</td><td>Assunto.</td><td>Em vigor</td></tr></table>"
            val act = NormativeHtmlParser.parseContran(
                OfficialSourcePolicy.CONTRAN_INDEX_URL, row, "2026-12-18",
            ).single()
            assertEquals("contran-resolucao-$year-$suffix", act.id)
            assertEquals(parts.joinToString(" "), act.numberLabel)
            assertEquals("Em vigor", act.status)
        }
    }

    @Test
    fun statusPlaceholdersAreUnknownButLegalStatementsAreNot() {
        val page = "https://www.gov.br/transportes/pt-br/assuntos/transito/senatran/portarias-2026"
        listOf("--", "- -", "<a>-</a><a>-</a>", "—", "–", "" ).forEach { status ->
            val row = "<table><tr><td>1.001</td><td>12/12/2026</td><td>Assunto.</td><td>$status</td></tr></table>"
            val act = NormativeHtmlParser.parseSenatran(page, row, "2026-12-18", 2026).single()
            assertEquals(1001, act.number)
            assertEquals("senatran-portaria-2026-1001", act.id)
            assertNull(act.status)
        }
        val row = "<table><tr><td>1001</td><td>12/12/2026</td><td>Assunto.</td><td>— Revogada</td></tr></table>"
        assertEquals("— Revogada", NormativeHtmlParser.parseSenatran(page, row, "2026-12-18", 2026).single().status)
    }

    @Test
    fun formattedPortariaPdfStillMustMatchActIdentity() {
        val page = "https://www.gov.br/transportes/pt-br/assuntos/transito/senatran/portarias-2026"
        val prefix = "https://www.gov.br/transportes/pt-br/assuntos/transito/arquivos-senatran/portarias/2026/"
        for (name in listOf("portaria1-0012026.pdf", "portaria1.0012026.pdf", "portaria10012026.pdf")) {
            val html = "<table><tr><td><a href='$prefix$name'>1.001</a></td><td>24/11/2026</td><td>Assunto.</td></tr></table>"
            assertEquals(prefix + name, NormativeHtmlParser.parseSenatran(page, html, "2026-12-18", 2026).single().officialUrl)
        }
        val wrong = "<table><tr><td><a href='${prefix}portaria1-0022026.pdf'>1.001</a></td><td>24/11/2026</td><td>Assunto.</td></tr></table>"
        assertEquals(page, NormativeHtmlParser.parseSenatran(page, wrong, "2026-12-18", 2026).single().officialUrl)
    }

    @Test
    fun retriesOnlyAuthorizedCtbEndpointsAndKeepsAllFailures() = runBlocking {
        val spec = OfficialSourcePolicy.ctbSource()
        val visited = mutableListOf<String>()
        val delays = mutableListOf<Long>()
        val result = runCatching {
            fetchOfficialWithRetries(spec, { _, url ->
                visited += url
                when (visited.size) {
                    1 -> throw SocketException("reset")
                    2 -> throw SSLHandshakeException("invalid cert")
                    else -> throw SocketTimeoutException("timeout")
                }
            }, { delays += it })
        }
        assertEquals(listOf(spec.url, OfficialSourcePolicy.retryUrls(spec)[1], spec.url), visited)
        assertEquals(listOf(1000L, 2000L), delays)
        val message = result.exceptionOrNull()?.message.orEmpty()
        assertTrue(message.contains("SocketException"))
        assertTrue(message.contains("HTTPS/TLS"))
        assertTrue(message.contains("Tempo esgotado"))
        assertFalse(message.contains("invalid cert"))
    }

    @Test
    fun retrySucceedsButPolicyFailureNeverRetries() = runBlocking {
        val spec = OfficialSourcePolicy.ctbSource()
        var attempts = 0
        val fetched = fetchOfficialWithRetries(spec, { _, url ->
            if (++attempts == 1) throw SocketException("reset")
            OfficialFetchResult(spec.url, url, "text/html", byteArrayOf(1), "A".repeat(64))
        }, {})
        assertEquals(OfficialSourcePolicy.retryUrls(spec)[1], fetched.finalUrl)
        attempts = 0
        val invalid = runCatching {
            fetchOfficialWithRetries(spec, { _, _ ->
                attempts++
                throw IllegalArgumentException("unexpected source")
            }, { fail("Must not retry policy error") })
        }
        assertTrue(invalid.exceptionOrNull() is IllegalArgumentException)
        assertEquals(1, attempts)
    }

    @Test
    fun mbftRequiresKnownIndexCoverageAndDetectsUnknownAmendment() {
        val index = OfficialSourcePolicy.CONTRAN_INDEX_URL
        fun row(number: Int, year: Int, subject: String) =
            NormativeUpdateRecord("id-$number-$year", "CONTRAN", "RESOLUÇÃO", number,
                number.toString(), year, null, null, subject, null, index, index, "2026-12-18")
        val known = setOf(1031 to 2026)
        val base = row(985, 2022, "Manual")
        val applied = row(1031, 2026, "Assunto resumido sem número da resolução original")
        val unknown = row(1040, 2026, "Altera a Resolução 985/2022")
        assertEquals(listOf(1031 to 2026), MbftIndexDiscovery.inspect(listOf(base), known).missingKnown)
        val inspection = MbftIndexDiscovery.inspect(listOf(base, applied, unknown), known)
        assertTrue(inspection.missingKnown.isEmpty())
        assertEquals(listOf(applied, unknown), inspection.detected)
        assertEquals(listOf(985 to 2022), MbftIndexDiscovery.inspect(listOf(applied), known).missingKnown)
    }

    @Test
    fun unpublishedCurrentYearPortarias404IsSkippedOnlyWhenSafe() {
        val url2027 = "https://www.gov.br/transportes/pt-br/assuntos/transito/senatran/portarias-2027"
        val url2026 = "https://www.gov.br/transportes/pt-br/assuntos/transito/senatran/portarias-2026"
        val spec2027 = OfficialSourceSpec(url2027, OfficialSourceKind.TRANSPORT_HTML, 2_000, 8_000_000)
        val spec2026 = OfficialSourceSpec(url2026, OfficialSourceKind.TRANSPORT_HTML, 2_000, 8_000_000)
        val http404 = SourceUnavailableException(
            "Tentativas HTTPS (3): www.gov.br: Fonte oficial respondeu HTTP 404.",
            SourceUnavailableException("Fonte oficial respondeu HTTP 404."),
        )
        val http500 = SourceUnavailableException(
            "Tentativas HTTPS (3): www.gov.br: Fonte oficial respondeu HTTP 500.",
            SourceUnavailableException("Fonte oficial respondeu HTTP 500."),
        )
        val socketErr = SourceUnavailableException(
            "Tentativas HTTPS (3): www.gov.br: Conexão interrompida durante a consulta (SocketException).",
            SocketException("reset"),
        )

        assertTrue(isUnpublishedCurrentYearSenatranIndex(spec2027, 2027, setOf(url2026), http404))
        assertFalse(isUnpublishedCurrentYearSenatranIndex(spec2027, 2027, setOf(url2026, url2027), http404))
        assertFalse(isUnpublishedCurrentYearSenatranIndex(spec2026, 2027, emptySet(), http404))
        assertFalse(isUnpublishedCurrentYearSenatranIndex(spec2027, 2027, setOf(url2026), http500))
        assertFalse(isUnpublishedCurrentYearSenatranIndex(spec2027, 2027, setOf(url2026), socketErr))
        assertFalse(isUnpublishedCurrentYearSenatranIndex(OfficialSourcePolicy.ctbSource(), 2027, emptySet(), http404))
    }

    @Test
    fun ctbStableCoreParityAllowsCleanInstallDeltaButRejectsCorruption() {
        val required = listOf(
            CtbUpdateRecord("anexo-i", "Anexo I", 10_000, null, "ANEXO I", null, null, "ANEXO I\nACOSTAMENTO - via."),
            CtbUpdateRecord("art-139-a", "Art. 139-A", 139, "A", null, null, null, "Art. 139-A. Texto."),
            CtbUpdateRecord("art-139-b", "Art. 139-B", 139, "B", null, null, null, "Art. 139-B. Texto."),
            CtbUpdateRecord("art-148-a", "Art. 148-A", 148, "A", null, null, null, "Art. 148-A. Texto."),
            CtbUpdateRecord("art-165-a", "Art. 165-A", 165, "A", null, null, null, "Art. 165-A. Texto."),
            CtbUpdateRecord("art-268-a", "Art. 268-A", 268, "A", null, null, null, "Art. 268-A. Texto."),
            CtbUpdateRecord("art-282-a", "Art. 282-A", 282, "A", null, null, null, "Art. 282-A. Texto."),
            CtbUpdateRecord("art-326-c", "Art. 326-C", 326, "C", null, null, null, "Art. 326-C. Texto."),
        )
        val baseRecords = required + (1..302).map { n ->
            CtbUpdateRecord("art-$n", "Art. $n", n, null, "CAPÍTULO I", null, null, "Art. $n. Texto vigente.")
        }
        fun payload(records: List<CtbUpdateRecord>) = CtbDatasetPayload(
            version = "2026-12-14-planalto-000000000000",
            generatedAt = "2026-12-14",
            verifiedAt = "2026-12-14",
            sourceDocument = "CTB",
            sourceUrl = OfficialSourcePolicy.CTB_URL,
            sourceSha256 = "A".repeat(64),
            contentSha256 = "B".repeat(64),
            records = records,
        )
        val active = payload(baseRecords)

        val smallDelta = baseRecords.mapIndexed { idx, rec ->
            if (idx in 10..19) rec.copy(text = rec.text + " Redação atualizada.") else rec
        } + CtbUpdateRecord("art-342", "Art. 342", 342, null, "CAPÍTULO I", null, null, "Art. 342. Novo.")
        assertTrue(CtbUpdateCodec.hasStableCoreParity(active, payload(smallDelta)))

        val withRemoval = baseRecords.dropLast(1) +
            CtbUpdateRecord("art-342", "Art. 342", 342, null, "CAPÍTULO I", null, null, "Art. 342. Novo.")
        assertFalse(CtbUpdateCodec.hasStableCoreParity(active, payload(withRemoval)))

        val massCorruption = baseRecords.mapIndexed { idx, rec ->
            if (idx in 10..69) rec.copy(text = "Art. corrompido.") else rec
        }
        assertFalse(CtbUpdateCodec.hasStableCoreParity(active, payload(massCorruption)))
    }
}
