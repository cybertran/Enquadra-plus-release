package com.cybertran.enquadraplus.data.update

import com.cybertran.enquadraplus.data.local.NormativeActEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class NormativeDependentRetentionTest {

    private fun installed(): NormativeActEntity = NormativeActEntity(
        id = "contran-resolucao-2026-1031",
        agency = "CONTRAN",
        actType = "RESOLUÇÃO",
        number = 1031,
        numberLabel = "1031",
        year = 2026,
        actDate = "18.08.26",
        publicationDate = "18.08.26",
        subject = "Dispõe sobre fiscalização.",
        status = "Em vigor",
        officialUrl = "https://www.gov.br/transportes/pt-br/assuntos/transito/resolucao1031.pdf",
        sourcePageUrl = OfficialSourcePolicy.CONTRAN_INDEX_URL,
        lastCheckedAt = "2026-10-17",
    )

    private fun fresh(previous: NormativeActEntity): NormativeUpdateRecord =
        NormativeUpdateRecord(
            id = previous.id,
            agency = previous.agency,
            actType = previous.actType,
            number = previous.number,
            numberLabel = previous.numberLabel,
            year = previous.year,
            actDate = previous.actDate,
            publicationDate = previous.publicationDate,
            subject = previous.subject,
            status = previous.status,
            officialUrl = previous.officialUrl,
            sourcePageUrl = previous.sourcePageUrl,
            lastCheckedAt = "2026-12-08",
        )

    @Test
    fun checkedAtAloneNeverDeletesAuditedFullTextOrLinks() {
        val previous = installed()
        assertEquals(
            emptyList<String>(),
            NormativeDependentRetention.invalidatedActIds(
                listOf(previous),
                listOf(fresh(previous)),
            ),
        )
    }

    @Test
    fun statusPublicationDateAndDisplayLabelChangesKeepOriginalDocument() {
        val previous = installed()
        val updated = fresh(previous).copy(
            status = "Revogada",
            publicationDate = "09.12.26",
            numberLabel = "Resolução 1031",
        )
        assertEquals(
            emptyList<String>(),
            NormativeDependentRetention.invalidatedActIds(
                listOf(previous),
                listOf(updated),
            ),
        )
    }

    @Test
    fun actualSubjectChangeInvalidatesOnlyAffectedAct() {
        val first = installed()
        val second = first.copy(id = "contran-resolucao-2026-1032", number = 1032)
        val current = listOf(
            fresh(first).copy(subject = "Novo assunto"),
            fresh(second),
        )
        assertEquals(
            listOf(first.id),
            NormativeDependentRetention.invalidatedActIds(
                listOf(first, second),
                current,
            ),
        )
    }

    @Test
    fun documentUrlChangeInvalidatesOldFullTextIfItIsEverAudited() {
        val previous = installed()
        assertEquals(
            listOf(previous.id),
            NormativeDependentRetention.invalidatedActIds(
                listOf(previous),
                listOf(fresh(previous).copy(officialUrl = previous.sourcePageUrl)),
            ),
        )
    }

    @Test
    fun rollbackRemovesOnlyChildrenOfActsNotPresentInTargetSnapshot() {
        val first = installed()
        val second = first.copy(id = "contran-resolucao-2026-1032", number = 1032)
        assertEquals(
            listOf(second.id),
            NormativeDependentRetention.invalidatedActIds(
                listOf(first, second),
                listOf(fresh(first)),
            ),
        )
    }
}
