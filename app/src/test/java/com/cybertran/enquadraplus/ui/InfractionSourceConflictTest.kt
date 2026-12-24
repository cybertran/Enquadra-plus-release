package com.cybertran.enquadraplus.ui

import com.cybertran.enquadraplus.domain.model.InfractionClassification
import com.cybertran.enquadraplus.domain.model.InfractionContentStatus
import com.cybertran.enquadraplus.domain.model.InfractionFilters
import com.cybertran.enquadraplus.domain.model.TrafficInfraction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InfractionSourceConflictTest {
    private fun sample(
        article: String = "Art. 165",
        code: String = "516-91",
        conflicts: List<String> = listOf(
            "A ficha registra recolhimento da habilitação, enquanto o art. 12 " +
                "da Resolução 1.031/2026 determina que o agente não fará o recolhimento.",
        ),
    ): TrafficInfraction = TrafficInfraction(
        id = "test",
        code = code,
        article = article,
        shortDescription = "Dirigir sob influência",
        description = "Descrição oficial",
        contentStatus = InfractionContentStatus.SOURCE_CONFLICT,
        classification = InfractionClassification.VERY_SERIOUS,
        points = null,
        offenderResponsibility = "Condutor",
        authority = "Autoridade de trânsito",
        verificationMethod = "Abordagem",
        penalty = "Multa",
        administrativeMeasure = "Recolhimento do documento de habilitação e retenção do veículo",
        canConfigureTrafficCrime = true,
        legalBasis = listOf(article),
        whenToCite = emptyList(),
        whenNotToCite = emptyList(),
        definitionsAndProcedures = emptyList(),
        aitOfficialObservations = emptyList(),
        sourceConflicts = conflicts,
        relatedCodes = emptyList(),
        relatedInfractions = emptyList(),
        sources = emptyList(),
    )

    @Test
    fun article165And165AExplainProvenAdministrativeMeasureConflict() {
        for ((code, article) in mapOf(
            "516-91" to "Art. 165", "516-92" to "Art. 165",
            "757-91" to "Art. 165-A", "757-92" to "Art. 165-A",
        )) {
            val infraction = sample(article, code)
            assertTrue(infraction.hasReviewedAlcoholMeasureConflict)
            assertTrue(infraction.administrativeMeasure.orEmpty().contains("retenção"))
            assertTrue(CONTRAN_ALCOHOL_DOCUMENT_PROCEDURE.contains("não promoverá"))
            assertEquals(
                "Divergência na medida administrativa",
                sourceConflictHeading(infraction),
            )
            val explanation = sourceConflictSummary(infraction)
            assertTrue(explanation.contains("art. 12"))
            assertTrue(explanation.contains("recolhimento"))
        }
    }

    @Test
    fun unverifiedOrOtherConflictsAreNotMislabelled() {
        val infraction = sample(
            article = "Art. 230",
            conflicts = listOf("Há divergência em outro campo."),
        )
        assertEquals("Conflito entre fontes oficiais", sourceConflictHeading(infraction))
        assertTrue(sourceConflictSummary(infraction).contains("referências"))
        assertFalse(sample(code = "757-91").hasReviewedAlcoholMeasureConflict)
        assertFalse(sample(conflicts = emptyList()).hasReviewedAlcoholMeasureConflict)
        assertFalse(sample().copy(contentStatus = InfractionContentStatus.VERIFIED).hasReviewedAlcoholMeasureConflict)
        assertFalse(sample().copy(administrativeMeasure = "Retenção").hasReviewedAlcoholMeasureConflict)
    }

    @Test
    fun points61140UseCtbInDetailAndSearchWithoutOverwritingMbft() {
        val infraction = sample("Art. 213, II", "611-40").copy(
            classification = InfractionClassification.SERIOUS,
            points = 7,
            sourceConflicts = listOf("MBFT: 7 pontos. CTB, art. 259, II: 5 pontos."),
        )
        assertEquals(7, infraction.points)
        assertEquals(5, infraction.operationalPoints)
        assertEquals("Divergência na pontuação", sourceConflictHeading(infraction))
        assertTrue(sourceConflictSummary(infraction).contains("7 pontos"))
        assertTrue(sourceConflictSummary(infraction).contains("5 pontos"))
        // Offline repository summaries omit notes; filtering must still agree with the detail.
        for (record in listOf(infraction, infraction.copy(sourceConflicts = emptyList()))) {
            assertTrue(InfractionFilters(points = setOf(5)).matches(record))
            assertFalse(InfractionFilters(points = setOf(7)).matches(record))
        }
        assertEquals(7, infraction.copy(code = "611-41").operationalPoints)
        assertEquals(7, infraction.copy(article = "Art. 213, I").operationalPoints)
        assertEquals(7, infraction.copy(classification = InfractionClassification.VERY_SERIOUS).operationalPoints)
        assertEquals(7, infraction.copy(contentStatus = InfractionContentStatus.VERIFIED).operationalPoints)
        assertEquals(5, infraction.copy(points = 5, contentStatus = InfractionContentStatus.VERIFIED).operationalPoints)
    }
}
