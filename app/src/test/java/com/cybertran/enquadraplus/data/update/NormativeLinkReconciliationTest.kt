package com.cybertran.enquadraplus.data.update

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NormativeLinkReconciliationTest {

    private fun bundled(): NormativeDatasetPayload =
        NormativeUpdateCodec.parse(
            File("src/main/assets/norms/acts.json").readText(Charsets.UTF_8),
        )

    @Test
    fun bulkLinkChurnIsNotMistakenForThousandsOfLegalChanges() {
        val active = bundled()
        val first = active.records.first()
        val raw = active.copy(records = active.records.map {
            it.copy(
                officialUrl = it.sourcePageUrl,
                status = if (it.id == first.id) "Novo estado oficial" else it.status,
                lastCheckedAt = "2026-12-08",
            )
        })
        assertTrue(NormativeUpdateCodec.diff(active, raw).changed > 3_000)

        val result = NormativeUpdateCodec.preserveKnownGoodLinks(active, raw)
        val fixed = result.candidate
        val diff = NormativeUpdateCodec.diff(active, fixed)

        assertTrue(result.retainedOfficialLinks > 3_000)
        assertEquals(1, diff.changed)
        assertEquals(0, diff.removed)
        assertEquals(first.officialUrl, fixed.records.first().officialUrl)
        assertTrue(NormativeUpdateCodec.validate(fixed).isValid)
        assertTrue(NormativeUpdateCodec.validateTransition(active, fixed, diff).isValid)
        assertTrue(NormativeUpdateCodec.hasStableCoreParity(active, raw))
    }

    @Test
    fun linkOnlyChangesProduceNoLegalCandidateWhileKeepingOriginalUrls() {
        val active = bundled()
        val raw = active.copy(records = active.records.map {
            it.copy(officialUrl = it.sourcePageUrl, lastCheckedAt = "2026-12-08")
        })
        val result = NormativeUpdateCodec.preserveKnownGoodLinks(active, raw)
        assertFalse(NormativeUpdateCodec.diff(active, result.candidate).hasSemanticChanges)
        assertTrue(result.retainedOfficialLinks > 3_000)
        assertEquals(
            active.records.map(NormativeUpdateRecord::officialUrl),
            result.candidate.records.map(NormativeUpdateRecord::officialUrl),
        )
    }

    @Test
    fun newActsAreRetainedAndExistingLinksStayIntact() {
        val active = bundled()
        val source = active.sources.first { it.agency == "SENATRAN" && it.year == 2026 }
        val added = active.records.first { it.agency == "SENATRAN" && it.year == 2026 }.copy(
            id = "senatran-portaria-2026-2028",
            number = 2028,
            numberLabel = "2028",
            officialUrl = source.url,
            sourcePageUrl = source.url,
            lastCheckedAt = "2026-12-08",
        )
        val raw = active.copy(
            records = active.records.map {
                it.copy(officialUrl = it.sourcePageUrl, lastCheckedAt = "2026-12-08")
            } + added,
            sources = active.sources.map {
                if (it.url == source.url) it.copy(recordCount = it.recordCount + 1) else it
            },
        )
        val result = NormativeUpdateCodec.preserveKnownGoodLinks(active, raw)
        val diff = NormativeUpdateCodec.diff(active, result.candidate)

        assertEquals(1, diff.added)
        assertEquals(0, diff.changed)
        assertEquals(0, diff.removed)
        assertEquals(added, result.candidate.records.single { it.id == added.id })
        assertTrue(NormativeUpdateCodec.hasStableCoreParity(active, raw))
        assertTrue(NormativeUpdateCodec.validate(result.candidate).isValid)
        assertTrue(NormativeUpdateCodec.validateTransition(active, result.candidate, diff).isValid)
    }

    @Test
    fun changesToKnownLegalSubjectCannotCalibrateParser() {
        val active = bundled()
        val raw = active.copy(records = active.records.mapIndexed { index, record ->
            if (index == 0) record.copy(subject = "Assunto alterado") else record
        })
        assertFalse(NormativeUpdateCodec.hasStableCoreParity(active, raw))
    }

    @Test
    fun lostActAndMissingOfficialPageCannotCalibrateParser() {
        val active = bundled()
        assertFalse(
            NormativeUpdateCodec.hasStableCoreParity(
                active,
                active.copy(records = active.records.drop(1)),
            ),
        )
        assertFalse(
            NormativeUpdateCodec.hasStableCoreParity(
                active,
                active.copy(sources = active.sources.drop(1)),
            ),
        )
    }

    @Test
    fun changedSourcePageOrActDateCannotCalibrateParser() {
        val active = bundled()
        val alteredSource = active.copy(records = active.records.mapIndexed { index, record ->
            if (index == 0) record.copy(
                sourcePageUrl = "https://www.gov.br/transportes/pt-br/assuntos/transito/fonte-alterada",
            ) else record
        })
        val alteredDate = active.copy(records = active.records.mapIndexed { index, record ->
            if (index == 0) record.copy(actDate = "01/01/2026") else record
        })
        assertFalse(NormativeUpdateCodec.hasStableCoreParity(active, alteredSource))
        assertFalse(NormativeUpdateCodec.hasStableCoreParity(active, alteredDate))
    }

    @Test
    fun identityCollisionInExistingActIsBlocked() {
        val active = bundled()
        val raw = active.copy(records = active.records.mapIndexed { index, record ->
            if (index == 0) record.copy(number = record.number + 1) else record
        })
        val error = runCatching {
            NormativeUpdateCodec.preserveKnownGoodLinks(active, raw)
        }.exceptionOrNull()
        assertTrue(error is IllegalArgumentException)
    }

    @Test
    fun bulkChangesToLegalStatusesAreStillBlocked() {
        val active = bundled()
        val raw = active.copy(records = active.records.map {
            it.copy(officialUrl = it.sourcePageUrl, status = "Mudança sem prova")
        })
        val reconciled = NormativeUpdateCodec.preserveKnownGoodLinks(active, raw).candidate
        val diff = NormativeUpdateCodec.diff(active, reconciled)

        assertTrue(diff.changed > 200)
        assertTrue(
            NormativeUpdateCodec.validateTransition(active, reconciled, diff)
                .issues.any { it.code == "norms.mass_change" },
        )
    }
}
