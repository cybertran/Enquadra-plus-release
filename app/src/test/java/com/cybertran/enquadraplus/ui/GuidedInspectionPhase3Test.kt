package com.cybertran.enquadraplus.ui

import java.net.URI
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class GuidedInspectionPhase3Test {
    @Test
    fun tomCsvRejectsTruncationBadHeadersAndDuplicateCodes() {
        val validCsv = fakeOfficialCsv()
        val rows = parseOfficialTomCsv(validCsv)
        assertEquals(5_000, rows.size)
        assertEquals("1", rows.first().tomCode)
        assertEquals("1000001", rows.first().ibgeCode)
        assertEquals("MT", rows.first().uf)
        assertTrue(rows.none { it.uf == "EX" })
        assertThrows(IllegalArgumentException::class.java) {
            parseOfficialTomCsv(validCsv.lineSequence().take(1_001).joinToString("\n"))
        }
        assertThrows(IllegalArgumentException::class.java) {
            parseOfficialTomCsv(validCsv.replaceFirst("MUNICIPIO - TOM", "NADA"))
        }
        assertThrows(IllegalArgumentException::class.java) {
            parseOfficialTomCsv(validCsv + "1;1900001;REPETIDO;Repetido;MT\n")
        }
    }

    @Test
    fun tomSearchAcceptsAccentsUfTomAndIbgeButDoesNotInventMatches() {
        val rows = parseOfficialTomCsv(fakeOfficialCsv())
        assertEquals("1", searchTomMunicipalities(rows, "CUIABA", "MT").first().tomCode)
        assertEquals("1", searchTomMunicipalities(rows, "Cuiabá", "MT").first().tomCode)
        assertEquals("2", searchTomMunicipalities(rows, "2", null).first().tomCode)
        assertEquals("2", searchTomMunicipalities(rows, "1000002", null).first().tomCode)
        assertTrue(searchTomMunicipalities(rows, "Cuiabá", "SP").isEmpty())
        assertTrue(searchTomMunicipalities(rows, "", null).isEmpty())
        assertEquals(10, searchTomMunicipalities(rows, "", "MT", limit = 10).size)
        assertEquals("https", URI(TOM_CSV_SOURCE).scheme)
        assertEquals("www.gov.br", URI(TOM_CSV_SOURCE).host)
    }

    @Test
    fun fourteenFlowsAreDistinctAndEachHasSourceAndChecklist() {
        val flows = GuidedInspectionCatalog.flows
        assertEquals(14, flows.size)
        assertEquals(flows.size, flows.map { it.id }.toSet().size)
        assertEquals(9, flows.count { it.id.startsWith("class_") })
        for (flow in flows) {
            assertTrue(flow.checks.size >= 4)
            assertEquals(flow.checks.size, flow.checks.map { it.id }.toSet().size)
            assertTrue(flow.checks.all { it.legalBasis.isNotBlank() })
            assertTrue(flow.checks.all { it.why.isNotBlank() })
            val uri = URI(flow.sourceUrl)
            assertEquals("https", uri.scheme)
            assertTrue(uri.host in setOf("www.gov.br", "www.planalto.gov.br"))
            assertNull(uri.userInfo)
        }
        assertNull(GuidedInspectionCatalog.find("unknown"))
    }

    @Test
    fun motofreteAndMototaxiCoverSourceConditionsAndExpiredMp() {
        val freight = requireNotNull(GuidedInspectionCatalog.find("motofrete"))
        val taxi = requireNotNull(GuidedInspectionCatalog.find("mototaxi"))
        assertTrue(freight.checks.any { it.id == "inspection" })
        assertTrue(freight.checks.any { it.id == "dimensions" })
        assertTrue(freight.checks.any { it.id == "cargo" })
        assertTrue(taxi.checks.any { it.id == "handles" })
        assertTrue(freight.caveat.contains("15/09/2026"))
        assertTrue(taxi.caveat.contains("15/09/2026"))
        assertEquals("https", URI(MP1360_EXPIRED).scheme)
        assertEquals("www.congressonacional.leg.br", URI(MP1360_EXPIRED).host)
    }

    @Test
    fun mobilityIncludesDisablingConditionsWithoutAutoReclassification() {
        val bike = requireNotNull(GuidedInspectionCatalog.find("ebike"))
        val auto = requireNotNull(GuidedInspectionCatalog.find("selfprop"))
        val moped = requireNotNull(GuidedInspectionCatalog.find("ciclomotor"))
        assertTrue(bike.checks.any { it.id == "pedals" })
        assertTrue(bike.checks.any { it.id == "walk" })
        assertTrue(auto.checks.any { it.id == "power" && "4 kW" in it.why })
        assertTrue(auto.checks.any { it.id == "size" })
        assertTrue(moped.checks.any { it.id == "registration" })
        assertTrue(moped.caveat.contains("31/12/2025"))
        assertTrue(bike.caveat.contains("não"))
        assertFalse(auto.checks.any { "autuação obrigatória" in it.why })
    }

    private fun fakeOfficialCsv(): String = buildString {
        append("CODIGO DO MUNICIPIO - TOM;CODIGO DO MUNICIPIO - IBGE;")
        append("MUNICIPIO - TOM;MUNICIPIO - IBGE;UF\n")
        for (i in 1..5_000) {
            val name = when (i) {
                1 -> "Cuiabá"
                2 -> "Sorriso"
                else -> "Localidade " + i
            }
            append(i).append(';').append(1_000_000 + i).append(';')
                .append(name.uppercase()).append(';').append(name).append(";MT\n")
        }
        // Special record present in the real Receita file; NOT a municipality.
        append("9707;0;EXTERIOR;;EX\n")
    }
}
