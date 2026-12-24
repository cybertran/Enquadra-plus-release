package com.cybertran.enquadraplus.ui

/**
 * New short, editorial field references compiled from the cited primary sources.
 * No item automatically determines an offence, classification or penalty.
 * Web links are fixed, known public institutions; no user-provided URL is opened.
 */
internal data class FieldReferenceSource(val label: String, val url: String)
internal data class FieldReferenceTopic(
    val id: String,
    val title: String,
    val subtitle: String,
    val notes: List<String>,
    val sources: List<FieldReferenceSource>,
    val warning: String = "",
)

internal object ComplementaryReferenceCatalog {
    private const val RESOLUTIONS =
        "https://www.gov.br/transportes/pt-br/assuntos/transito/conteudo-contran/resolucoes/"
    private const val CTB = "https://www.planalto.gov.br/ccivil_03/leis/l9503compilado.htm"

    val topics: List<FieldReferenceTopic> = listOf(
        FieldReferenceTopic(
            "films", "Películas e vidros", "Transmitância luminosa e condições de medição",
            listOf(
                "Para-brisa e vidros laterais dianteiros indispensáveis à dirigibilidade: transmitância luminosa mínima de 70% para o conjunto vidro-película (Res. 960/2022, art. 4º, I).",
                "Vidros que não integram as áreas indispensáveis à dirigibilidade: a Res. 989/2022 admite índice inferior ao do inciso I quando houver espelhos retrovisores externos em ambos os lados.",
                "Películas refletivas são vedadas; também são vedadas bolhas na área crítica de visão e nas áreas indispensáveis à dirigibilidade (Res. 960/2022, art. 10).",
                "A fiscalização deve observar o método e as condições do medidor de transmitância, a área envidraçada e as exceções normativas; não se conclui infração apenas pela aparência da película.",
            ),
            listOf(
                FieldReferenceSource("Resolução CONTRAN 960/2022", RESOLUTIONS + "Resolucao9602022.pdf"),
                FieldReferenceSource("Alteração — Resolução 989/2022", RESOLUTIONS + "Resolucao9892022.pdf"),
            ),
            "Há regimes específicos para vidros blindados e exceções no texto da norma. Não é calculadora de autuação.",
        ),
        FieldReferenceTopic(
            "children", "Retenção de crianças", "Conferência da Resolução 819/2021",
            listOf(
                "Para crianças com menos de dez anos e altura inferior a 1,45 m, a regra geral é transporte no banco traseiro usando o dispositivo ou cinto adequado, observadas as exceções (art. 2º).",
                "Bebê conforto/conversível: até um ano ou até 13 kg, conforme limites do fabricante (Anexo).",
                "Cadeirinha: acima de um e até quatro anos ou 9–18 kg, conforme limites do fabricante (Anexo).",
                "Assento de elevação: acima de quatro e até sete anos e meio ou até 1,45 m e 15–36 kg, conforme limites do fabricante (Anexo).",
                "Cinto do veículo: acima de sete anos e meio e até dez anos, ou altura superior a 1,45 m (Anexo).",
                "Há exceções relacionadas ao banco dianteiro, airbag, tipo de serviço/veículo e cintos originais de dois pontos (arts. 2º–5º).",
            ),
            listOf(FieldReferenceSource("Resolução CONTRAN 819/2021 e Anexo", RESOLUTIONS + "Resolucao8192021.pdf")),
            "Peso, altura, idade e limites do fabricante devem ser avaliados conjuntamente; não use apenas uma faixa etária para autuar.",
        ),
        FieldReferenceTopic(
            "motofrete", "Motofrete e mototáxi", "Requisitos de condutor, veículo e modalidade",
            listOf(
                "Condutor: mínimo de 21 anos, categoria A há pelo menos dois anos, curso especializado e colete retrorrefletivo (Res. 943/2022, art. 6º).",
                "Veículo autorizado para o serviço: registro na categoria aluguel, protetor de pernas e motor, aparador de linha e dispositivo adequado à modalidade (arts. 2º e 3º).",
                "Mototáxi: alças traseira e laterais e os requisitos do art. 329 do CTB; observar regulamento local (art. 8º).",
                "Motofrete: autorização estadual/DF, equipamentos de carga e limites dimensionais/peso previstos nos arts. 9º–12.",
                "Inspeção semestral dos equipamentos (art. 5º). Há proibições e exceções específicas para determinados produtos transportados (art. 13).",
            ),
            listOf(
                FieldReferenceSource("Resolução CONTRAN 943/2022", RESOLUTIONS + "Resolucao9432022.pdf"),
                FieldReferenceSource("Lei Federal 12.009/2009", "https://www.planalto.gov.br/ccivil_03/_ato2007-2010/2009/lei/l12009.htm"),
            ),
            "A MP 1.360/2026 perdeu eficácia em 15/09/2026. Para fatos pretéritos, " +
                "consulte o histórico de vigência. Esta síntese não substitui " +
                "requisitos locais ou a norma vigente na data da ocorrência.",
        ),
        FieldReferenceTopic(
            "mobility", "Ciclomotores, bicicletas elétricas e autopropelidos",
            "Definições da Resolução 996/2023",
            listOf(
                "Ciclomotores: duas ou três rodas, motor térmico até 50 cm³ ou elétrico até 4 kW, velocidade máxima de fabricação de até 50 km/h; exigem registro/licenciamento e ACC ou A.",
                "Bicicleta elétrica: motor auxiliar de até 1.000 W, acionado pelo pedalar, sem acelerador, e assistência limitada em regra a 32 km/h; a norma contempla exceção específica para uso esportivo.",
                "Autopropelido: uma ou mais rodas, até 1.000 W e até 32 km/h, largura máxima de 70 cm e entre-eixos de até 130 cm; monociclos autoequilibrados possuem exceção expressa de potência até 4 kW.",
                "Bicicletas elétricas e autopropelidos enquadrados na norma não exigem CNH, placa ou registro; os ciclomotores exigem. A circulação e os espaços permitidos dependem também da regulamentação da autoridade da via.",
                "O enquadramento depende das especificações originais do veículo/equipamento, não apenas da aparência ou de limitador ajustado pelo usuário.",
            ),
            listOf(
                FieldReferenceSource("Resolução CONTRAN 996/2023", RESOLUTIONS + "Resolucao9962023.pdf"),
                FieldReferenceSource("Quadro comparativo — Anexo", RESOLUTIONS + "Resolucao9962023Anexo.pdf"),
            ),
            "Não converter essas definições diretamente em códigos L1/L2 da homologação nem na matriz de equipamentos 993/2023.",
        ),
        FieldReferenceTopic(
            "tom", "Códigos de municípios (TOM)", "Consulta na Receita Federal",
            listOf(
                "A Tabela de Órgãos e Municípios (TOM) é uma codificação mantida pela Receita Federal.",
                "Pesquise por nome, UF, código TOM ou código IBGE dentro do Enquadra+ depois do primeiro download oficial. O arquivo disponível da Receita Federal foi publicado em 08/03/2023.",
                "O código TOM não é o mesmo campo que o código de sete dígitos do IBGE. Não substitua um pelo outro.",
            ),
            listOf(
                FieldReferenceSource("TOM — dados abertos da Receita Federal", "https://www.gov.br/receitafederal/pt-br/acesso-a-informacao/dados-abertos/orgaos-e-municipios/"),
                FieldReferenceSource("Consulta TOM — Receita Federal", "https://www.tomweb.receita.fazenda.gov.br/TomWeb/municipio/consultarMunicipioPorCodigoNome.jsf"),
            ),
            "A primeira carga da tabela exige internet; depois, a cópia local pode ser pesquisada offline. O arquivo publicado em 2023 pode estar desatualizado. Confira a situação vigente no TOM-Web.",
        ),
        FieldReferenceTopic(
            "tachograph", "Consultar cronotacógrafo", "Certificados e verificação no Inmetro",
            listOf(
                "A verificação metrológica e seus certificados são administrados pelo Inmetro.",
                "Abra o portal oficial de certificados para verificar o documento e a situação declarada na base de origem.",
                "A exigibilidade de cronotacógrafo para o veículo concreto depende das condições da Resolução 938/2022 e demais normas aplicáveis.",
            ),
            listOf(
                FieldReferenceSource("Consultar certificados — Inmetro", "https://cronotacografo.rbmlq.gov.br/certificados/consultar"),
                FieldReferenceSource("Resolução CONTRAN 938/2022", RESOLUTIONS + "Resolucao9382022.pdf"),
            ),
            "Consulta online externa; o Enquadra+ não acessa nem autentica-se na base do Inmetro.",
        ),
        FieldReferenceTopic(
            "phonetic", "Alfabeto fonético internacional", "Referência de soletração radiotelefônica ICAO",
            listOf(
                "A Alfa · B Bravo · C Charlie · D Delta · E Echo · F Foxtrot · G Golf",
                "H Hotel · I India · J Juliett · K Kilo · L Lima · M Mike · N November",
                "O Oscar · P Papa · Q Quebec · R Romeo · S Sierra · T Tango",
                "U Uniform · V Victor · W Whiskey · X X-ray · Y Yankee · Z Zulu",
            ),
            listOf(FieldReferenceSource("Histórico do alfabeto radiotelefônico — ICAO", "https://www.icao.int/sites/default/files/postalhistory/annex_10_aeronautical_telecommunications.htm")),
            "Referência de soletração; não substitui os procedimentos específicos do rádio ou órgão de atuação.",
        ),
        FieldReferenceTopic(
            "qcodes", "Código Q", "Consulta introdutória de abreviações de radiocomunicação",
            listOf(
                "QTH — localização/posição da estação.",
                "QRM — interferência de outras estações.",
                "QRV — pronto/disponível para comunicação.",
                "QSL — confirmação de recebimento.",
                "QRT — interromper ou encerrar a transmissão.",
                "O emprego operacional varia entre serviços. Antes de usar, siga o protocolo de radiocomunicação da instituição.",
            ),
            listOf(FieldReferenceSource("Recomendação UIT-R M.1172 — abreviações", "https://www.itu.int/rec/R-REC-M.1172/en")),
            "Seleção introdutória, não é catálogo exaustivo nem protocolo oficial brasileiro de radiopatrulha.",
        ),
        FieldReferenceTopic(
            "groups", "Classes veiculares L, M, N e O", "Consulta de classificação — não é equivalência automática",
            listOf(
                "L1/L2 — ciclomotores de duas/três rodas segundo os limites técnicos de homologação. NÃO são sinônimos de patinetes e bicicletas elétricas.",
                "L3/L4/L5 — motocicletas e triciclos, com critérios de configuração e propulsão específicos.",
                "L6/L7 — quadriciclos com distinções por velocidade, massa e potência.",
                "M1 — passageiros com até oito assentos além do motorista; M2/M3 — passageiros com mais de oito assentos, diferenciados por massa até/acima de 5 t.",
                "N1 — carga até 3,5 t; N2 — acima de 3,5 t até 12 t; N3 — acima de 12 t.",
                "O1/O2 — reboques/semirreboques até 0,75 t e acima de 0,75 t até 3,5 t; O3/O4 — acima de 3,5 t até 10 t e acima de 10 t.",
                "Tratores e máquinas têm critérios específicos; consulte CTB art. 144 e Anexo I da Resolução 993/2023.",
            ),
            listOf(
                FieldReferenceSource("Categorias técnicas L/M/N/O — CONTRAN 915/2022", "https://www.gov.br/transportes/pt-br/assuntos/transito/conteudo-contran/resolucao-contran-no-915-de-28-de-marco-de-2022"),
                FieldReferenceSource("CTB — art. 144", CTB),
            ),
            "A categoria homologatória não determina, sem análise adicional, o tipo cadastral, a habilitação, os equipamentos ou o enquadramento MBFT.",
        ),
    )

    fun find(id: String): FieldReferenceTopic? = topics.firstOrNull { it.id == id }
}
