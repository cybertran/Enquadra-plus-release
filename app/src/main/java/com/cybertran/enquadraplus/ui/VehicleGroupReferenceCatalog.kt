package com.cybertran.enquadraplus.ui

/** Nine readable group entrances, not homologation, type or violation inference. */
internal data class VehicleGroupReference(
    val id: String,
    val title: String,
    val description: String,
    val checks: List<String>,
    val sourceUrl: String,
)

internal object VehicleGroupReferenceCatalog {
    private const val OFFICIAL_CLASSES =
        "https://www.gov.br/transportes/pt-br/assuntos/transito/" +
            "conteudo-contran/resolucao-contran-no-915-de-28-de-marco-de-2022"
    private const val CTB =
        "https://www.planalto.gov.br/ccivil_03/leis/l9503compilado.htm"

    val groups = listOf(
        VehicleGroupReference(
            id = "l1_l2",
            title = "L1/L2 — ciclomotores de duas/três rodas",
            description = "L1 possui duas rodas; L2, três. São classes técnicas de homologação.",
            checks = listOf(
                "Motor térmico: cilindrada até 50 cm³; propulsão elétrica: potência nominal máxima até 4 kW.",
                "Velocidade máxima de projeto até 50 km/h. Verifique classificação e ficha do fabricante.",
                "Não agrupar bicicletas elétricas e autopropelidos por mera aparência; consulte a Res. 996/2023.",
            ),
            sourceUrl = OFFICIAL_CLASSES,
        ),
        VehicleGroupReference(
            id = "l3_l4_l5",
            title = "L3/L4/L5 — motocicletas, sidecar e triciclos",
            description = "L3 duas rodas; L4 três rodas assimétricas (sidecar); L5 três rodas simétricas.",
            checks = listOf(
                "A cilindrada, potência e velocidade de projeto distinguem essas classes de L1/L2.",
                "Examine configuração assimétrica ou simétrica quando houver três rodas.",
                "Classe técnica isolada não decide CNH, equipamentos ou infração.",
            ),
            sourceUrl = OFFICIAL_CLASSES,
        ),
        VehicleGroupReference(
            id = "l6_l7",
            title = "L6/L7 — quadriciclos",
            description = "Duas classes de veículos de quatro rodas com limites técnicos distintos.",
            checks = listOf(
                "L6: massa sem carga até 350 kg, velocidade de projeto até 45 km/h, com limites de cilindrada/potência conforme motor.",
                "L7: exclui L6; massa sem carga até 400 kg ou até 550 kg para carga e potência nominal máxima contínua até 15 kW.",
                "Para circulação, habilitação e equipamentos adicionais de quadriciclos, verificar também a Res. 1.022/2026.",
            ),
            sourceUrl = OFFICIAL_CLASSES,
        ),
        VehicleGroupReference(
            id = "m1_n1",
            title = "M1/N1 — passageiros e carga leves",
            description = "M1 passageiros; N1 carga. Não são uma categoria única de veículos.",
            checks = listOf(
                "M1: até oito assentos de passageiros além do condutor.",
                "N1: transporte de carga com massa até 3,5 toneladas.",
                "Confirmar a finalidade projetada e a categoria documentada; não presumir equivalência com automóvel/utilitário.",
            ),
            sourceUrl = OFFICIAL_CLASSES,
        ),
        VehicleGroupReference(
            id = "o1_o2",
            title = "O1/O2 — reboques e semirreboques leves",
            description = "Classes de unidades acopladas diferenciadas por massa.",
            checks = listOf(
                "O1: massa de até 0,75 tonelada.",
                "O2: massa superior a 0,75 tonelada e até 3,5 toneladas.",
                "Habilitação do condutor deve considerar o conjunto e o CTB art. 143, não apenas o reboque.",
            ),
            sourceUrl = OFFICIAL_CLASSES,
        ),
        VehicleGroupReference(
            id = "n2_n3",
            title = "N2/N3 — veículos de carga",
            description = "Classes técnicas de transporte de carga por massa.",
            checks = listOf(
                "N2: massa superior a 3,5 toneladas até 12 toneladas.",
                "N3: massa superior a 12 toneladas.",
                "A habilitação e os equipamentos dependem de condições adicionais, inclusive espécie, lotação e conjunto.",
            ),
            sourceUrl = OFFICIAL_CLASSES,
        ),
        VehicleGroupReference(
            id = "o3_o4",
            title = "O3/O4 — reboques e semirreboques pesados",
            description = "Unidades acopladas acima de 3,5 toneladas.",
            checks = listOf(
                "O3: massa superior a 3,5 toneladas até 10 toneladas.",
                "O4: massa superior a 10 toneladas.",
                "Regra de CNH exige análise da combinação tratora/acoplada; não existe condutor isolado do reboque.",
            ),
            sourceUrl = OFFICIAL_CLASSES,
        ),
        VehicleGroupReference(
            id = "m2_m3",
            title = "M2/M3 — veículos de passageiros",
            description = "Mais de oito assentos além do motorista, diferenciados por massa.",
            checks = listOf(
                "M2: massa de até 5 toneladas.",
                "M3: massa superior a 5 toneladas.",
                "A categoria de habilitação do condutor deve seguir o CTB com as demais condições da operação.",
            ),
            sourceUrl = OFFICIAL_CLASSES,
        ),
        VehicleGroupReference(
            id = "tractors",
            title = "Tratores e máquinas — consulta específica",
            description = "Agrupamento de referência, não classificação T validada no quadro L/M/N/O aqui utilizado.",
            checks = listOf(
                "CTB art. 144 e parágrafo único: avaliar espécie e finalidade do trator/equipamento.",
                "A matriz de equipamentos 993/2023 tem grupo próprio de tratores e máquinas.",
                "Não atribuir uma classe de homologação T automaticamente.",
            ),
            sourceUrl = CTB,
        ),
    )

    fun find(id: String): VehicleGroupReference? = groups.firstOrNull { it.id == id }
}
