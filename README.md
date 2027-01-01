# Enquadra+

Repositório público do Enquadra+, aplicativo Android gratuito e com código-fonte disponível para consulta rápida de informações oficiais de trânsito e apoio à fiscalização.

## Estado

A **v0.3.0-beta.2** (`versionCode = 18`) é a versão oficial publicada. Esta linha contém uma candidata e uma revisão documental para a próxima distribuição; não é o commit da tag pública do APK assinado. O manifesto `app-update.json` só é atualizado após a publicação oficial e verificação do `Enquadra.apk` assinado.

O projeto usa fontes públicas e oficiais, como CTB, MBFT, Resoluções CONTRAN, atos da Senatran e demais normas aplicáveis. O Enquadra+ é independente e não incorpora análises jurídicas, comentários, resumos de jurisprudência ou outros conteúdos autorais de produtos de terceiros.

A arquitetura é Android nativo com Kotlin, Jetpack Compose e Material Design 3, com funcionamento local-first e pesquisa offline. O roteiro funcional está em [docs/FUNCTIONAL_ROADMAP.md](docs/FUNCTIONAL_ROADMAP.md).

## Documentação

Consulte [docs/PRODUCT.md](docs/PRODUCT.md), [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md), [docs/DATA_MODEL.md](docs/DATA_MODEL.md), [docs/SOURCES.md](docs/SOURCES.md), [docs/IMPORTER.md](docs/IMPORTER.md) e [docs/SAFE_NORMATIVE_UPDATE_DOSSIER.md](docs/SAFE_NORMATIVE_UPDATE_DOSSIER.md).

O processo da primeira importação pública está registrado em [docs/OPEN_SOURCE_IMPORT.md](docs/OPEN_SOURCE_IMPORT.md).

## Builds oficiais

O código-fonte pode ser compilado por qualquer pessoa. Isso não transforma uma build de terceiros em build oficial do Enquadra+.

A identidade criptográfica oficial do aplicativo a partir da **v0.3.0-beta.1** é verificada pelo certificado de assinatura. Fingerprint SHA-256 oficial:

```text
50:D7:B4:DD:CA:B4:B9:37:62:C1:1A:3E:BB:1C:EF:44:4B:45:F3:EE:8F:F4:79:B7:3F:07:F2:51:15:C9:E1:18
```

A chave privada de assinatura e sua senha não fazem parte deste repositório e não devem ser enviadas em issues, pull requests, workflows ou commits.

O fluxo público gera apenas um candidato de release **não assinado**. A assinatura oficial continua sendo feita fora do GitHub com a chave privada mantida offline. Depois da publicação da primeira release oficial, o arquivo para usuários será sempre chamado `Enquadra.apk`, permitindo usar o endereço permanente:

```text
https://github.com/cybertran/Enquadra-plus-release/releases/latest/download/Enquadra.apk
```

O arquivo [app-update.json](app-update.json) é o manifesto consumido pela verificação manual de atualização do aplicativo. Ele aponta **somente para uma release oficial já assinada e publicada**; nunca deve ser antecipado para uma versão que exista apenas no código-fonte ou no CI.

O procedimento completo está em [docs/RELEASING.md](docs/RELEASING.md).

## Segurança

Leia [SECURITY.md](SECURITY.md), [SECURITY_BASELINE.md](SECURITY_BASELINE.md) e [SECURITY_CHECKLIST.md](SECURITY_CHECKLIST.md) antes de contribuir. Código produzido ou alterado por IA é tratado como não confiável até passar pelas verificações aplicáveis.

## Contribuição

Consulte [CONTRIBUTING.md](CONTRIBUTING.md). Alterações devem ser feitas por branch e pull request; mudanças diretas na branch principal não fazem parte do fluxo normal de desenvolvimento.

## Desenvolvimento e licenciamento

O Enquadra+ é gratuito em todas as funcionalidades, inclusive no trabalho remunerado. Sem anúncios, patrocínio vinculado, venda de dados, assinatura, recursos pagos ou cadastro obrigatório. O projeto adota o modelo de **código-fonte disponível** com colaboração sob a [EPIL-1.1](LICENSE), para novos acréscimos expressamente abrangidos. A licença proíbe monetizar o material abrangido e as derivações que dele dependam.

Consulte o [aviso de licenciamento](LICENSING.md) para distinguir as partes novas do histórico [Apache 2.0](LICENSES/Apache-2.0.txt). As permissões anteriores continuam válidas, inclusive para o código já publicado da Beta 1. Bibliotecas de terceiros mantêm suas próprias condições. Textos de atos oficiais não são exclusivos do projeto.

## Documentos e preparação da Beta 2

- [Política de Privacidade](PRIVACY.md) · [Termos de Uso](TERMS.md) · [Identificação institucional](https://enquadramais.com.br/responsavel).
- Suporte: suporte@enquadramais.com.br.
- Para preparar a compilação local, execute `python3 tools/ci/stage_legal_r6_for_android_lab.py` antes do Gradle. Esse comando reconstitui e confere os mesmos arquivos jurídicos do APK oficial Beta 1; não busca novos dados. Consulte [a proveniência](docs/BETA2_SOURCE_PROVENANCE.md).

A [EPIL-1.1](LICENSE) aplica-se prospectivamente a material autorizado e identificado no [aviso de licenciamento](LICENSING.md). A [EPIL-1.0](docs/licencas/EPIL-1.0.txt) permanece disponível, assim como os direitos concedidos sob Apache 2.0. Consulte os [Termos](TERMS.md) e a [Política de Privacidade](PRIVACY.md).
