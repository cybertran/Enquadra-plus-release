package com.cybertran.enquadraplus.ui

/**
 * Evidence gathering only. "Conferido" does not mean legally compliant.
 * Conditions may depend on type/registration, date, municipal regulation,
 * manufacturer documents or facts not entered in this app.
 */
internal data class GuidedCheck(
    val id: String,
    val title: String,
    val why: String,
    val legalBasis: String,
)
internal data class GuidedFlow(
    val id: String,
    val title: String,
    val group: String,
    val sourceUrl: String,
    val caveat: String,
    val checks: List<GuidedCheck>,
)
private const val RES943 =
    "https://www.gov.br/transportes/pt-br/assuntos/transito/conteudo-contran/resolucoes/Resolucao9432022.pdf"
private const val RES996 =
    "https://www.gov.br/transportes/pt-br/assuntos/transito/conteudo-contran/resolucoes/Resolucao9962023.pdf"
private const val LAW12009 =
    "https://www.planalto.gov.br/ccivil_03/_ato2007-2010/2009/lei/l12009.htm"
internal const val MP1360_EXPIRED =
    "https://www.congressonacional.leg.br/materias/medidas-provisorias/-/mpv/174221"

private fun check(id: String, title: String, why: String, basis: String) =
    GuidedCheck(id, title, why, basis)

internal object GuidedInspectionCatalog {
    private val motofrete = GuidedFlow(
        id = "motofrete",
        title = "Motofrete — conferência guiada",
        group = "Motofrete e mototáxi",
        sourceUrl = RES943,
        caveat = "Aplicar a norma vigente na data do fato. A MP 1.360/2026 perdeu eficácia " +
            "em 15/09/2026; situações pretéritas exigem análise temporal. " +
            "Autorização local e requisitos do fabricante podem variar. " +
            "Este checklist não determina infração.",
        checks = listOf(
            check("service", "Confirmar serviço remunerado", "Distinguir motofrete de transporte particular de carga.", "Res. 943/2022, arts. 1º e 15"),
            check("age", "Conferir idade do condutor", "Verificar mínimo de 21 anos na regra geral vigente.", "Lei 12.009/2009, art. 2º, I; Res. 943/2022, art. 6º, I"),
            check("cnh", "Conferir CNH A há pelo menos dois anos", "Verificar validade e tempo de habilitação.", "Lei 12.009/2009, art. 2º, II; Res. 943/2022, art. 6º, II"),
            check("course", "Conferir curso especializado", "Verificar certificado de conclusão nos termos da regulamentação.", "Res. 943/2022, art. 6º, III; Res. 1.020/2025 — cursos especializados"),
            check("vest", "Verificar colete retrorrefletivo", "Conferir conformidade e uso efetivo.", "Res. 943/2022, art. 6º, IV e Anexo II"),
            check("rental", "Conferir categoria aluguel", "Conferir registro e situação documental.", "Res. 943/2022, art. 2º"),
            check("permit", "Conferir autorização do órgão competente", "Verificar documentação e eventuais requisitos locais.", "CTB, art. 139-A; Res. 943/2022, art. 9º"),
            check("inspection", "Conferir inspeção semestral", "Verificar cumprimento e documentação exigível ao caso.", "CTB, art. 139-A, IV; Res. 943/2022, art. 5º"),
            check("protectors", "Verificar protetor de motor/pernas e corta-pipas", "Equipamentos fixados conforme norma e fabricante.", "Res. 943/2022, art. 3º, I e II"),
            check("helmet", "Verificar capacete e proteção ocular", "Incluir condições de uso e dispositivos retrorrefletivos.", "Res. 943/2022, art. 7º"),
            check("rack", "Conferir dispositivo e fixação de carga", "Baú, grelha, alforjes, bolsas ou caixas laterais e limite do fabricante.", "Res. 943/2022, arts. 3º, III, e 10"),
            check("dimensions", "Conferir dimensões do dispositivo", "Medir largura, comprimento e altura conforme o tipo; considerar espelhos e exceções.", "Res. 943/2022, art. 10, §§ 1º–6º"),
            check("reflectors", "Conferir faixas retrorrefletivas do baú", "Aplicável quando houver equipamento fechado.", "Res. 943/2022, art. 12 e Anexo IV"),
            check("cargo", "Conferir natureza e limites da carga", "Considerar proibições e exceções para gás/água, sidecar e semirreboque.", "Res. 943/2022, arts. 13–15; CTB, art. 139-A"),
            check("local", "Conferir regulamentação local", "Municipal/estadual, conforme competência e modalidade.", "CTB, art. 139-B; Res. 943/2022, art. 17"),
        ),
    )

    private val mototaxi = GuidedFlow(
        id = "mototaxi",
        title = "Mototáxi — conferência guiada",
        group = "Motofrete e mototáxi",
        sourceUrl = RES943,
        caveat = "Verificar autorização do poder concedente e regulamentos locais. " +
            "A MP 1.360/2026 perdeu eficácia em 15/09/2026. Regras e fatos " +
            "anteriores a essa data exigem revisão temporal.",
        checks = listOf(
            check("service", "Confirmar transporte remunerado de passageiro", "Distinguir mototáxi do transporte não remunerado.", "Res. 943/2022, arts. 1º e 2º"),
            check("age", "Verificar 21 anos e CNH A há dois anos", "Confirmar requisitos pessoais da norma vigente.", "Lei 12.009/2009, art. 2º; Res. 943/2022, art. 6º"),
            check("course", "Conferir curso especializado e colete", "Verificar formação e vestimenta retrorrefletiva.", "Res. 943/2022, art. 6º; Res. 1.020/2025"),
            check("rental", "Conferir registro na categoria aluguel", "Documento e poder concedente.", "Res. 943/2022, art. 2º"),
            check("vehicle", "Conferir protetor de pernas/motor e aparador de linha", "Conforme especificação e fixação.", "Res. 943/2022, art. 3º, I e II"),
            check("handles", "Conferir alças traseiras e laterais", "Dispositivo para apoio do passageiro.", "Res. 943/2022, arts. 3º, III, b, e 8º"),
            check("helmets", "Conferir capacetes de condutor e passageiro", "Viseira/óculos e material retrorrefletivo.", "Res. 943/2022, art. 7º e Anexo III"),
            check("inspection", "Conferir inspeção semestral", "Verificar os equipamentos obrigatórios e documentos correspondentes.", "Res. 943/2022, art. 5º"),
            check("background", "Conferir requisitos próprios da atividade", "Art. 329 do CTB e normas da administração competente.", "Res. 943/2022, art. 8º, parágrafo único"),
            check("local", "Conferir normas complementares do município", "Licença, permissão, itinerário e peculiaridades da atividade.", "Res. 943/2022, art. 17"),
        ),
    )

    private val ebike = GuidedFlow(
        "ebike", "Bicicleta elétrica — identificação e equipamentos",
        "Mobilidade elétrica", RES996,
        "Este fluxo identifica características declaradas e equipamentos; " +
            "não comprova homologação nem determina enquadramento. " +
            "Verificar exceções de uso esportivo e assistência a pé.",
        listOf(
            check("wheels", "Verificar bicicleta de duas rodas com propulsão humana", "Conferir estrutura e função dos pedais.", "Res. 996/2023, art. 2º, III"),
            check("power", "Conferir motor auxiliar até 1.000 W", "Usar especificação original do fabricante.", "Res. 996/2023, art. 2º, III, a"),
            check("pedals", "Conferir assistência ligada ao pedalar", "Não confundir com acionamento livre por acelerador.", "Res. 996/2023, art. 2º, III, b e c"),
            check("speed", "Verificar assistência até 32 km/h", "Analisar exceção de uso esportivo até 45 km/h nos termos da norma.", "Res. 996/2023, art. 2º, III, d e § 3º"),
            check("walk", "Se houver auxílio de caminhada, verificar 6 km/h", "Exceção específica não substitui pedal assistido.", "Res. 996/2023, art. 2º, § 4º"),
            check("indicator", "Conferir indicador ou limitador de velocidade", "Pode ser dispositivo alternativo previsto no art. 4º.", "Res. 996/2023, art. 4º, I e parágrafo único"),
            check("bell", "Conferir campainha", "Equipamento previsto na norma.", "Res. 996/2023, art. 4º, II"),
            check("lights", "Conferir sinalização noturna e pedais", "Dianteira, traseira, lateral e pedais.", "Res. 996/2023, art. 4º, III"),
            check("mirror", "Conferir retrovisor esquerdo", "Conforme o veículo e a norma.", "Res. 996/2023, art. 4º, IV"),
            check("tyres", "Conferir condições dos pneus", "Condições mínimas de segurança.", "Res. 996/2023, art. 4º, V"),
            check("road", "Conferir regras da via", "Restrições, autorização especial e velocidade no local.", "Res. 996/2023, arts. 6º–8º e 11"),
        ),
    )
    private val selfProp = GuidedFlow(
        "selfprop", "Autopropelido — identificação e equipamentos",
        "Mobilidade elétrica", RES996,
        "A exceção para monociclos autoequilibrados de até 4 kW exige confirmar " +
            "as demais características. Não equiparar automaticamente a bicicleta " +
            "elétrica ou ciclomotor.",
        listOf(
            check("wheels", "Conferir equipamento com uma ou mais rodas", "Identificar configuração original e autoequilíbrio, quando existente.", "Res. 996/2023, art. 2º, II, a e b"),
            check("power", "Conferir potência nominal até 1.000 W", "Monociclo autoequilibrado pode ter exceção até 4 kW.", "Res. 996/2023, art. 2º, II, c e § 2º"),
            check("speed", "Conferir velocidade de fábrica até 32 km/h", "Usar dados originais de projeto.", "Res. 996/2023, art. 2º, II, d"),
            check("size", "Conferir largura até 70 cm e entre-eixos até 130 cm", "Considerar configuração técnica e medidas disponíveis.", "Res. 996/2023, art. 2º, II, e"),
            check("indicator", "Conferir indicador/limitador de velocidade", "Admite aviso sonoro ou aplicativo conforme a norma.", "Res. 996/2023, art. 3º, I e parágrafo único"),
            check("bell", "Conferir campainha", "Equipamento obrigatório.", "Res. 996/2023, art. 3º, II"),
            check("lights", "Conferir iluminação noturna dianteira, traseira e lateral", "Equipamento obrigatório.", "Res. 996/2023, art. 3º, III"),
            check("local", "Conferir via e limites autorizados", "6 km/h em área de pedestre só quando autorizada; demais condições locais.", "Res. 996/2023, arts. 6º, 9º e 10"),
        ),
    )
    private val moped = GuidedFlow(
        "ciclomotor", "Ciclomotor — identificação e regularidade documental",
        "Mobilidade elétrica", RES996,
        "O prazo transitório de regularização do art. 14 findou em 31/12/2025. " +
            "Distinguir veículos antigos sem CAT, veículos novos, alterações " +
            "artesanais e categoria técnica comprovada pelo fabricante.",
        listOf(
            check("wheels", "Conferir duas ou três rodas", "Base na definição legal de ciclomotor.", "Res. 996/2023, art. 2º, IV"),
            check("engine", "Conferir motor térmico até 50 cm³ ou elétrico até 4 kW", "Verificar dados de fabricação.", "Res. 996/2023, art. 2º, IV"),
            check("speed", "Conferir velocidade máxima de fabricação até 50 km/h", "Não considerar apenas limite programado depois da fabricação.", "Res. 996/2023, art. 2º, IV"),
            check("license", "Conferir ACC ou CNH categoria A", "A consulta genérica de CNH não substitui condição específica.", "CTB e Res. 996/2023"),
            check("registration", "Conferir registro, placa e licenciamento", "Não confundir com bicicleta elétrica/autopropelido.", "Res. 996/2023, arts. 12–14"),
            check("legacy", "Verificar hipótese de registro sem CAT", "Art. 14 e transição encerrada em 31/12/2025.", "Res. 996/2023, art. 14"),
            check("safety", "Conferir capacete e equipamentos da categoria", "Consultar CTB e atos específicos do CONTRAN.", "Res. 996/2023, art. 5º"),
            check("local", "Conferir circulação no local", "Respeitar a autoridade com circunscrição sobre a via.", "Res. 996/2023, art. 6º"),
        ),
    )

    private val classes = VehicleGroupReferenceCatalog.groups.map { group ->
        GuidedFlow(
            id = "class_" + group.id,
            title = group.title,
            group = "Classes de veículos L/M/N/O",
            sourceUrl = group.sourceUrl,
            caveat = "Roteiro de coleta de evidências para a classificação técnica. " +
                "Exige documentação do fabricante e dados do veículo; a categoria " +
                "L/M/N/O não define sozinha infração, CNH ou conjunto de equipamentos. " +
                "Para tratores, consulte o art. 144 do CTB.",
            checks = listOf(
                check(
                    "documents", "Conferir identificação e homologação do veículo",
                    "Reunir dados de projeto e documentação, sem presumir categoria pela aparência.",
                    "CONTRAN 915/2022 — tabela de classificação; CTB",
                ),
                check(
                    "configuration", "Conferir rodas, finalidade e configuração",
                    "Identificar pessoas/carga, carro lateral, simetria e unidade acoplada.",
                    "CONTRAN 915/2022 — tabela de classificação",
                ),
            ) + group.checks.mapIndexed { index, line ->
                check(
                    "criteria_$index", "Verificar critério técnico " + (index + 1),
                    line, "CONTRAN 915/2022 — classe " + group.title.substringBefore(' '),
                )
            } + listOf(
                check(
                    "conditions", "Conferir normas adicionais efetivamente aplicáveis",
                    "Usar categoria cadastral, ano, espécie, massa, lotação e uso antes do checklist de equipamentos.",
                    "CONTRAN 993/2023; outras resoluções específicas",
                ),
                check(
                    "mbft", "Conferir a ficha MBFT somente após constatar um fato",
                    "O app não seleciona infração nem substitui requisitos de constatação.",
                    "MBFT/CTB — consulta manual",
                ),
            ),
        )
    }

    val flows: List<GuidedFlow> = listOf(motofrete, mototaxi, ebike, selfProp, moped) + classes
    fun find(id: String): GuidedFlow? = flows.firstOrNull { it.id == id }
}
