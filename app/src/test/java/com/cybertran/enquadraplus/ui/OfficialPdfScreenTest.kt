package com.cybertran.enquadraplus.ui

import com.cybertran.enquadraplus.domain.model.NormativeAct
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OfficialPdfScreenTest {

    @Test
    fun suggestedFileNameRemovesUnsafeCharactersAndAddsExtension() {
        assertEquals(
            "Resolução CONTRAN 1031 2026.pdf",
            suggestedPdfFileName("Resolução CONTRAN 1031/2026"),
        )
    }

    @Test
    fun existingPdfExtensionIsPreserved() {
        assertEquals(
            "manual.pdf",
            suggestedPdfFileName("manual.pdf"),
        )
    }

    @Test
    fun blankTitleFallsBackToSafeName() {
        assertEquals(
            "documento-oficial.pdf",
            suggestedPdfFileName("///"),
        )
    }

    @Test
    fun officialGovBrLandingPdfUsesItsSameOriginBinaryEndpoint() {
        val landing = "https://www.gov.br/transportes/pt-br/assuntos/transito/" +
            "arquivos-senatran/docs/volume-i.pdf"
        val binary = officialPdfBinaryUrl(landing).toString()
        assertEquals(landing + "/@@display-file/file", binary)
        // Official sites may also return PDF bytes directly at the .pdf URL.
        assertEquals(landing, validateOfficialPdfTransferUrl(landing).toString())
        assertEquals(binary, validateOfficialPdfTransferUrl(binary).toString())
        assertEquals(
            landing + "/%40%40display-file/file",
            validateOfficialPdfTransferUrl(
                landing + "/%40%40display-file/file",
            ).toString(),
        )
    }

    @Test
    fun transferUrlRejectsExternalOrUnrelatedPaths() {
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            officialPdfBinaryUrl("https://example.com/manual.pdf")
        }
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            validateOfficialPdfTransferUrl(
                "https://www.gov.br/transportes/pt-br/assuntos/transito/else.html" +
                    "/@@display-file/file",
            )
        }
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            validateOfficialPdfTransferUrl(
                "https://www.gov.br/transportes/pt-br/assuntos/transito/" +
                    "manual.pdf/@@display-file/file?redirect=https://evil.example",
            )
        }
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            validateOfficialPdfTransferUrl(
                "https://www.gov.br/transportes/pt-br/assuntos/transito/" +
                    "manual.pdf/../outro.pdf/@@display-file/file",
            )
        }
    }

    @Test
    fun douAcceptsOnlyAuditedPublicationUrlsAndMatchingActs() {
        for (number in listOf(382, 968, 1064)) {
            val act = NormativeAct(
                id = "senatran-portaria-2026-$number",
                agency = "SENATRAN", actType = "PORTARIA", number = number,
                numberLabel = number.toString(), year = 2026,
                actDate = null, publicationDate = null, subject = "Teste",
                status = null, officialUrl = "https://www.gov.br",
                sourcePageUrl = "https://www.gov.br", lastCheckedAt = "2026-12-15",
            )
            val publication = requireNotNull(act.auditedDouPublication())
            assertEquals(publication.pdfUrl, validateOfficialPdfUrl(publication.pdfUrl).toString())
            assertEquals(publication.pdfUrl, officialPdfBinaryUrl(publication.pdfUrl).toString())
            assertEquals(publication, auditedDouPdf(publication.pdfUrl))
            assertNull(act.copy(year = 2025).auditedDouPublication())
            assertNull(act.copy(agency = "CONTRAN").auditedDouPublication())
            assertNull(act.copy(id = act.id + "-retificacao").auditedDouPublication())
            for (bad in listOf(
                publication.pdfUrl + "&redirect=https://evil.example",
                publication.pdfUrl.replace("https:", "http:"),
                publication.pdfUrl.replace("pesquisa.in.gov.br", "pesquisa.in.gov.br.evil.example"),
                publication.gazetteUrl,
            )) {
                org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
                    validateOfficialPdfTransferUrl(bad)
                }
            }
        }
    }

    @Test
    fun verifiedDouHashRejectsModifiedContent() {
        val file = File.createTempFile("dou-test-", ".pdf")
        try {
            file.writeText("abc")
            val expected = "BA7816BF8F01CFEA414140DE5DAE2223B00361A396177A9CB410FF61F20015AD"
            assertTrue(matchesAuditedDouHash(file, expected))
            file.appendText("changed")
            assertFalse(matchesAuditedDouHash(file, expected))
        } finally {
            file.delete()
        }
    }

    @Test
    fun renderSizeRejectsPathologicalPageDimensions() {
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            calculatePdfRenderSize(
                pageWidth = 1,
                pageHeight = 100_000,
            )
        }
    }

    @Test
    fun renderSizePreservesNormalPageWithinPixelBudget() {
        assertEquals(
            1190 to 1684,
            calculatePdfRenderSize(
                pageWidth = 595,
                pageHeight = 842,
            ),
        )
    }
}
