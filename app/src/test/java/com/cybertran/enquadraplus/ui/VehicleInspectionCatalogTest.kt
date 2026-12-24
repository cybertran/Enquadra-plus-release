package com.cybertran.enquadraplus.ui

import java.io.File
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class VehicleInspectionCatalogTest {

    private fun bundledAsset(): String =
        File("src/main/assets/tools/equipment_res993.json").readText(Charsets.UTF_8)

    @Test
    fun sourceAndAllSixteenAuditedVehicleOptionsMatchEquipmentMatrix() {
        val json = JSONObject(bundledAsset())
        val index = parseVehicleInspectionIndex(json.toString())
        assertEquals(16, index.vehicles.size)
        assertEquals(
            "https://www.gov.br/transportes/pt-br/assuntos/transito/" +
                "conteudo-contran/resolucoes/Resolucao9932023Anexo.pdf",
            index.sourceUrl,
        )

        val types = json.getJSONObject("annexI").getJSONArray("vehicleTypes")
        assertEquals(
            (0 until types.length()).map { types.getJSONObject(it).getString("id") },
            index.vehicles.map { it.id },
        )
        assertEquals(
            (0 until types.length()).map { types.getJSONObject(it).getString("label") },
            index.vehicles.map { it.label },
        )

        val requirements = json.getJSONObject("annexI").getJSONArray("requirements")
        assertEquals(53, requirements.length())
        index.vehicles.forEach { type ->
            assertTrue((0 until requirements.length()).all { row ->
                requirements.getJSONObject(row)
                    .getJSONObject("cells")
                    .has(type.id)
            })
        }
    }

    @Test
    fun contextSpecificCnhUsesAuditedRulesWithoutPresumingAnInfraction() {
        val quad = requireNotNull(vehicleCnhGuidance("quadriciclo"))
        val closedQuad = requireNotNull(vehicleCnhGuidance("quadriciclo_cabine"))
        assertTrue(quad.heading.contains("categoria B"))
        assertEquals(quad.sourceUrl, closedQuad.sourceUrl)
        assertEquals(QUADRICYCLE_RES_1022_URL, quad.sourceUrl)

        val ciclomotor = requireNotNull(vehicleCnhGuidance("ciclomotor"))
        assertTrue(ciclomotor.heading.contains("ACC ou categoria A"))
        assertEquals(CICLOMOTOR_RES_996_URL, ciclomotor.sourceUrl)

        val tractor = requireNotNull(vehicleCnhGuidance("trator"))
        assertTrue(tractor.explanation.contains("categoria B"))
        assertTrue(tractor.explanation.contains("C, D ou E"))

        val trailer = requireNotNull(vehicleCnhGuidance("reboque_semirreboque"))
        assertTrue(trailer.explanation.contains("unidade tratora"))
        assertTrue(trailer.explanation.contains("não possui condutor independente"))
        assertEquals(null, vehicleCnhGuidance("automovel"))
    }

    @Test
    fun res1022AdditionalEquipmentIsSeparateAndCabinSpecific() {
        val open = additionalEquipmentForVehicle("quadriciclo")
        val closed = additionalEquipmentForVehicle("quadriciclo_cabine")
        assertEquals(2, open.size)
        assertEquals(3, closed.size)
        assertEquals(open.map { it.id }, closed.take(2).map { it.id })
        assertTrue(closed.last().label.contains("Airbag frontal"))
        assertTrue(closed.all { it.legalBasis.contains("1.022/2026") })
        assertEquals(emptyList<AdditionalVehicleEquipment>(), additionalEquipmentForVehicle("automovel"))
        assertEquals(closed.size, closed.map { it.id }.toSet().size)
    }

    @Test
    fun repealed573ReferenceIsLabeledHistoricalWithoutLosingOriginalText() {
        val historical = displayEquipmentReference("CONTRAN 951/22, 573/15")
        assertTrue(historical.contains("573/15"))
        assertTrue(historical.contains("revogada"))
        assertTrue(historical.contains("1.022/2026"))
        assertEquals("CONTRAN 951/22", displayEquipmentReference("CONTRAN 951/22"))
    }

    @Test
    fun invalidSchemaOrUntrustedSourceIsRejected() {
        val wrongVersion = JSONObject(bundledAsset()).put("schemaVersion", 7)
        assertThrows(IllegalArgumentException::class.java) {
            parseVehicleInspectionIndex(wrongVersion.toString())
        }
        val otherSource = JSONObject(bundledAsset())
            .put("sourceUrl", "https://example.com/vehicle-catalog.json")
        assertThrows(IllegalArgumentException::class.java) {
            parseVehicleInspectionIndex(otherSource.toString())
        }
    }

    @Test
    fun truncatedMatrixCannotOpenVehicleInspection() {
        val missingRequirement = JSONObject(bundledAsset())
        val annex = missingRequirement.getJSONObject("annexI")
        val original = annex.getJSONArray("requirements")
        val shortened = org.json.JSONArray()
        for (index in 0 until original.length() - 1) {
            shortened.put(original.getJSONObject(index))
        }
        annex.put("requirements", shortened)
        assertThrows(IllegalArgumentException::class.java) {
            parseVehicleInspectionIndex(missingRequirement.toString())
        }

        val incorrectCellCount = JSONObject(bundledAsset())
        incorrectCellCount.getJSONObject("annexI").put("explicitCellCount", 847)
        assertThrows(IllegalArgumentException::class.java) {
            parseVehicleInspectionIndex(incorrectCellCount.toString())
        }
    }

    @Test
    fun duplicateVehicleOrInvalidClassificationIsRejected() {
        val duplicated = JSONObject(bundledAsset())
        val types = duplicated.getJSONObject("annexI").getJSONArray("vehicleTypes")
        types.getJSONObject(1).put("id", types.getJSONObject(0).getString("id"))
        assertThrows(IllegalArgumentException::class.java) {
            parseVehicleInspectionIndex(duplicated.toString())
        }

        val unsupported = JSONObject(bundledAsset())
        unsupported.getJSONObject("annexI")
            .getJSONArray("vehicleTypes")
            .getJSONObject(0)
            .put("table", 99)
        assertThrows(IllegalArgumentException::class.java) {
            parseVehicleInspectionIndex(unsupported.toString())
        }
    }
}
