package com.cybertran.enquadraplus.ui

import com.cybertran.enquadraplus.domain.model.NormativeAct
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NormativeLegalExceptionsTest {
    private fun act(number: Int, year: Int = 2022, agency: String = "CONTRAN") =
        NormativeAct(
            id = "contran-resolucao-$year-$number",
            agency = agency,
            actType = "RESOLUÇÃO",
            number = number,
            numberLabel = number.toString(),
            year = year,
            actDate = null,
            publicationDate = "28/10/2026",
            subject = "Vistoria de identificação veicular",
            status = "Revogada pela 1.032/2026",
            officialUrl = VISTORIA_RESOLUTION_1032_SOURCE,
            sourcePageUrl = VISTORIA_RESOLUTION_1032_SOURCE,
            lastCheckedAt = "2026-12-10",
        )

    @Test
    fun specialVistoriaTransitionIsVisibleOnlyForTheTwoAffectedActs() {
        for (number in listOf(941, 977)) {
            val caveat = act(number).vistoriaTransitionWarning()
            assertTrue(caveat.orEmpty().contains("art. 72"))
            assertTrue(caveat.orEmpty().contains("Unidade Federativa"))
            assertTrue(caveat.orEmpty().contains("SISV"))
            assertFalse(caveat.orEmpty().contains("não se aplica em nenhuma situação"))
        }
        assertNull(act(985).vistoriaTransitionWarning())
        assertNull(act(941, agency = "SENATRAN").vistoriaTransitionWarning())
        assertNull(act(941, year = 2021).vistoriaTransitionWarning())
    }

    @Test
    fun publishedPloneBinaryPdfKeepsSecureViewerLandingUrl() {
        val original = VISTORIA_RESOLUTION_1032_SOURCE
        assertEquals(original, original.officialPdfViewerLandingUrl())
        assertEquals(
            original,
            "$original/@@display-file/file".officialPdfViewerLandingUrl(),
        )
        assertEquals(
            original,
            "$original/%40%40display-file/file".officialPdfViewerLandingUrl(),
        )
        assertNull(
            "https://www.gov.br.evil.test/transportes/pt-br/assuntos/transito/"
                .plus("resolucao10322026.pdf/@@display-file/file")
                .officialPdfViewerLandingUrl(),
        )
        assertNull("$original?redirect=evil".officialPdfViewerLandingUrl())
        assertNull(original.replace(".pdf", ".doc").officialPdfViewerLandingUrl())
    }
}
