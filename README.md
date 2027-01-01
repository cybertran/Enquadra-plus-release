# Enquadra+

Repositório público do Enquadra+, aplicativo Android para consulta rápida de informações oficiais de trânsito e apoio à fiscalização.

## Estado

A versão oficial assinada publicada é a **v0.3.0-beta.2** (`versionCode = 18`). Esta branch preserva o código efetivamente publicado e o fluxo de segurança/release próprio deste repositório. O manifesto `app-update.json` só é atualizado após a publicação oficial e verificação do `Enquadra.apk` assinado.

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

## Licença

O código já publicado sob a [Apache License 2.0](LICENSE) permanece com suas permissões. O APK Beta 2 verificado contém a [EPIL-1.0](docs/licencas/EPIL-1.0.txt) para material expressamente abrangido, enquanto a revisão indicada pela tag pública da Beta 2 conserva a licença raiz Apache 2.0. A correspondência integral entre o código público e o APK precisa ser reconciliada; não se alteram tag, binário ou direitos concedidos.

A [EPIL-1.1](docs/licencas/EPIL-1.1.txt), de 1º de janeiro de 2027, aplica-se apenas a novos materiais expressamente licenciados sob ela por seus titulares, não ao código anteriormente publicado. O mantenedor oferece os novos acréscimos próprios a esta documentação sob a EPIL-1.1, sem revogar as permissões preexistentes. O aplicativo é gratuito, independente, sem anúncios nem recursos pagos.

Leia a [licença no site oficial](https://enquadramais.com.br/licenca.html), os [Termos de Uso](TERMS.md) e a [Política de Privacidade](PRIVACY.md).
