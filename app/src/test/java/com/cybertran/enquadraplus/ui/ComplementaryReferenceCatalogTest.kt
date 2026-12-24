package com.cybertran.enquadraplus.ui

import java.net.URI
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class ComplementaryReferenceCatalogTest {
    @Test
    fun allNewConsultationsHaveUniqueIdsAndAuditableOfficialLinks() {
        val topics = ComplementaryReferenceCatalog.topics
        assertEquals(9, topics.size)
        assertEquals(topics.size, topics.map { it.id }.toSet().size)
        topics.forEach { topic ->
            assertTrue(topic.id.matches(Regex("[a-z_]+")))
            assertTrue(topic.title.isNotBlank())
            assertTrue(topic.subtitle.isNotBlank())
            assertFalse(topic.notes.isEmpty())
            assertFalse(topic.sources.isEmpty())
            topic.sources.forEach { source ->
                val uri = URI(source.url)
                assertEquals("https", uri.scheme)
                assertTrue(source.label.isNotBlank())
                assertTrue(
                    uri.host in setOf(
                        "www.gov.br",
                        "www.planalto.gov.br",
                        "www.tomweb.receita.fazenda.gov.br",
                        "cronotacografo.rbmlq.gov.br",
                        "www.icao.int",
                        "www.itu.int",
                    ),
                )
                assertNull(uri.userInfo)
                assertNull(uri.fragment)
            }
        }
    }

    @Test
    fun highRiskTopicsGiveConditionsRatherThanAutomaticInfractionConclusions() {
        val films = requireNotNull(ComplementaryReferenceCatalog.find("films"))
        val children = requireNotNull(ComplementaryReferenceCatalog.find("children"))
        val mobility = requireNotNull(ComplementaryReferenceCatalog.find("mobility"))
        assertTrue(films.notes.any { "70%" in it })
        assertTrue(films.sources.any { "989/2022" in it.label })
        assertTrue(children.notes.any { "airbag" in it })
        assertTrue(children.warning.contains("fabricante"))
        assertTrue(mobility.notes.any { "ACC ou A" in it })
        assertTrue(mobility.warning.contains("não", ignoreCase = true))
        assertNull(ComplementaryReferenceCatalog.find("not_a_real_topic"))
    }

    @Test
    fun tomShowsOfflineCacheLimitsWhileTachographRemainsOnlineOnly() {
        val tom = requireNotNull(ComplementaryReferenceCatalog.find("tom"))
        assertTrue(tom.warning.contains("offline"))
        assertTrue(tom.warning.contains("2023"))
        assertTrue(tom.warning.contains("TOM-Web"))
        val tachograph = requireNotNull(ComplementaryReferenceCatalog.find("tachograph"))
        assertTrue(tachograph.warning.contains("online"))
        assertTrue(
            ComplementaryReferenceCatalog.find("groups")!!.warning
                .contains("não determina"),
        )
    }

    @Test
    fun libraryUsesOfficialHttpsWithoutInventingLocalCopies() {
        val entries = OfficialLibraryCatalog.entries
        assertEquals(6, entries.size)
        assertEquals(entries.size, entries.map { it.id }.toSet().size)
        assertTrue(entries.any { it.id == "rbut" && it.url.contains("camara.leg.br") })
        entries.forEach {
            val uri = URI(it.url)
            assertEquals("https", uri.scheme)
            assertTrue(uri.host in setOf("www.planalto.gov.br", "www2.camara.leg.br"))
            assertNull(uri.userInfo)
            assertTrue(it.description.isNotBlank())
        }
    }

    @Test
    fun allNineVehicleGroupsHaveIndividualSourcesWithoutClassifyingAFine() {
        val groups = VehicleGroupReferenceCatalog.groups
        assertEquals(9, groups.size)
        assertEquals(groups.size, groups.map { it.id }.toSet().size)
        val ids = listOf(
            "l1_l2", "l3_l4_l5", "l6_l7", "m1_n1", "o1_o2",
            "n2_n3", "o3_o4", "m2_m3", "tractors",
        )
        assertEquals(ids, groups.map { it.id })
        for (group in groups) {
            assertTrue(group.title.isNotBlank())
            assertTrue(group.checks.isNotEmpty())
            assertEquals("https", URI(group.sourceUrl).scheme)
            assertTrue(
                URI(group.sourceUrl).host in setOf(
                    "www.gov.br", "www.planalto.gov.br",
                ),
            )
            assertTrue(group.checks.none { "autuação automática" in it })
        }
        assertTrue(
            VehicleGroupReferenceCatalog.find("l1_l2")!!.checks.any {
                "Não agrupar bicicletas elétricas" in it
            },
        )
        assertTrue(
            VehicleGroupReferenceCatalog.find("tractors")!!.description.contains(
                "não classificação T validada",
            ),
        )
        assertNull(VehicleGroupReferenceCatalog.find("fake"))
    }

    @Test
    fun advisoryChecksNeverDecideLegalComplianceAutomatically() {
        val low = interpretMeasuredTransmittance(
            69.9, VehicleGlassArea.ESSENTIAL, mirrorsOnBothSides = null,
        )
        val threshold = interpretMeasuredTransmittance(
            70.0, VehicleGlassArea.ESSENTIAL, mirrorsOnBothSides = null,
        )
        assertTrue(low.contains("abaixo de 70%"))
        assertTrue(low.contains("ficha MBFT"))
        assertTrue(threshold.contains("não atesta regularidade"))
        assertTrue(interpretMeasuredTransmittance(
            10.0, VehicleGlassArea.OTHER, mirrorsOnBothSides = true,
        ).contains("Não há conclusão automática"))
        assertTrue(interpretMeasuredTransmittance(
            10.0, VehicleGlassArea.OTHER, mirrorsOnBothSides = null,
        ).contains("depende"))
        assertTrue(interpretMeasuredTransmittance(
            -1.0, VehicleGlassArea.ESSENTIAL, null,
        ).contains("inválido"))
        assertTrue(interpretMeasuredTransmittance(
            Double.NaN, VehicleGlassArea.ESSENTIAL, null,
        ).contains("inválido"))
        assertTrue(interpretMeasuredTransmittance(
            100.01, VehicleGlassArea.ESSENTIAL, null,
        ).contains("inválido"))
    }

    @Test
    fun infantDeviceCandidatesDoNotPretendToBeFinalDeterminations() {
        val infant = possibleChildRestraints(0.8, 10.0, 65.0)
        assertTrue("Bebê conforto ou dispositivo conversível" in infant)
        assertTrue("Cadeirinha" in infant) // overlap: the annex has age OR weight clauses
        val school = possibleChildRestraints(8.0, 28.0, 132.0)
        assertTrue("Cinto de segurança do veículo" in school)
        assertTrue("Assento de elevação" in school)
        assertEquals(emptyList<String>(), possibleChildRestraints(null, null, null))
        assertEquals(emptyList<String>(), possibleChildRestraints(-1.0, 18.0, 100.0))
        assertEquals(emptyList<String>(), possibleChildRestraints(5.0, 170.0, 110.0))
        assertEquals(emptyList<String>(), possibleChildRestraints(5.0, 17.0, Double.NaN))
        val distinct = possibleChildRestraints(2.0, 11.0, 92.0)
        assertEquals(distinct.size, distinct.toSet().size)
    }

    @Test
    fun magneticHeadingCardinalDirectionsAndInvalidInputs() {
        assertEquals("N", compassCardinalDirection(0f))
        assertEquals("L", compassCardinalDirection(90f))
        assertEquals("S", compassCardinalDirection(180f))
        assertEquals("O", compassCardinalDirection(270f))
        assertEquals("N", compassCardinalDirection(359f))
        assertEquals("O", compassCardinalDirection(-90f))
        assertThrows(IllegalArgumentException::class.java) {
            compassCardinalDirection(Float.NaN)
        }
    }
}
