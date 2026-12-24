package com.cybertran.enquadraplus.ui

/**
 * Narrow, individually sourced rules complementing the immutable Res. 993/2023
 * equipment matrix. This does not classify the vehicle or select an infraction.
 */
internal const val QUADRICYCLE_RES_1022_URL =
    "https://www.gov.br/transportes/pt-br/assuntos/transito/" +
        "conteudo-contran/resolucoes/resolucao10222026c.pdf"
internal const val CICLOMOTOR_RES_996_URL =
    "https://www.gov.br/transportes/pt-br/assuntos/transito/" +
        "conteudo-contran/resolucoes/Resolucao9962023Anexo.pdf"
internal const val CTB_VEHICLE_HABILITATION_URL =
    "https://www.planalto.gov.br/ccivil_03/leis/l9503compilado.htm"

internal data class AdditionalVehicleEquipment(
    val id: String,
    val label: String,
    val legalBasis: String,
)

internal data class VehicleCnhGuidance(
    val heading: String,
    val explanation: String,
    val legalBasis: String,
    val sourceUrl: String,
)

internal fun additionalEquipmentForVehicle(vehicleId: String): List<AdditionalVehicleEquipment> {
    if (vehicleId !in setOf("quadriciclo", "quadriciclo_cabine")) return emptyList()

    val base = listOf(
        AdditionalVehicleEquipment(
            id = "res1022_differential",
            label = "Eixo(s) de tração com dispositivo que permita às rodas girarem em velocidades angulares diferentes",
            legalBasis = "Resolução CONTRAN 1.022/2026, art. 7º, parágrafo único, I",
        ),
        AdditionalVehicleEquipment(
            id = "res1022_independent_suspension",
            label = "Suspensão independente para cada roda dos eixos dianteiro e traseiro",
            legalBasis = "Resolução CONTRAN 1.022/2026, art. 7º, parágrafo único, II",
        ),
    )
    if (vehicleId != "quadriciclo_cabine") return base

    return base + AdditionalVehicleEquipment(
        id = "res1022_front_airbag",
        label = "Airbag frontal para quadriciclo com cabine fechada",
        legalBasis = "Resolução CONTRAN 1.022/2026, art. 7º, parágrafo único, III",
    )
}

internal fun vehicleCnhGuidance(vehicleId: String): VehicleCnhGuidance? = when (vehicleId) {
    "quadriciclo", "quadriciclo_cabine" -> VehicleCnhGuidance(
        heading = "Quadriciclo — CNH categoria B",
        explanation = "A circulação em via pública exige condutor habilitado na categoria B. " +
            "A Resolução 1.022/2026 também limita as vias de circulação, com exceções " +
            "para cabine fechada e autorizações específicas da autoridade da via. " +
            "Confirme a classificação e as condições do veículo antes de concluir a fiscalização.",
        legalBasis = "Resolução CONTRAN 1.022/2026, arts. 9º, II, e 10",
        sourceUrl = QUADRICYCLE_RES_1022_URL,
    )
    "ciclomotor" -> VehicleCnhGuidance(
        heading = "Ciclomotor — ACC ou categoria A",
        explanation = "A condução de ciclomotor exige Autorização para Conduzir Ciclomotor " +
            "(ACC) ou habilitação na categoria A. Confirme se o veículo corresponde " +
            "à definição legal de ciclomotor antes da consulta de infrações.",
        legalBasis = "Resolução CONTRAN 996/2023, Anexo I; CTB, arts. 141 e 162",
        sourceUrl = CICLOMOTOR_RES_996_URL,
    )
    "trator" -> VehicleCnhGuidance(
        heading = "Tratores e máquinas — regra com exceção",
        explanation = "Em via pública, o art. 144 do CTB prevê categorias C, D ou E para " +
            "tratores e equipamentos abrangidos. O parágrafo único também admite " +
            "categoria B para trator de roda e equipamentos automotores destinados " +
            "a trabalhos agrícolas. Verifique o tipo e a finalidade.",
        legalBasis = "CTB, art. 144 e parágrafo único",
        sourceUrl = CTB_VEHICLE_HABILITATION_URL,
    )
    "reboque_semirreboque" -> VehicleCnhGuidance(
        heading = "Reboque/semirreboque — avaliar o conjunto",
        explanation = "O reboque não possui condutor independente. A categoria é " +
            "avaliada considerando a unidade tratora, o peso bruto total e a " +
            "lotação da unidade acoplada, a capacidade de tração e a quantidade " +
            "de unidades tracionadas. Não é possível decidir a habilitação apenas " +
            "pelo tipo reboque/semirreboque.",
        legalBasis = "CTB, art. 143, V e §§ 3º e 4º",
        sourceUrl = CTB_VEHICLE_HABILITATION_URL,
    )
    else -> null
}

internal fun isQuadricycle(vehicleId: String): Boolean =
    vehicleId == "quadriciclo" || vehicleId == "quadriciclo_cabine"

/**
 * A Res. 993/2023 annex cites a historical regulation. Preserve that
 * provenance while warning the reader about its subsequent repeal.
 */
internal fun displayEquipmentReference(original: String): String =
    if ("573/15" in original || "573/2015" in original) {
        "$original — referência histórica: Resolução CONTRAN 573/2015 revogada " +
            "pela Resolução 1.022/2026, art. 17. Verificar fundamento vigente."
    } else {
        original
    }
