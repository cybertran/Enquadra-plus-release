# Licenciamento de uma distribuição Android

A [EPIL-1.1](../LICENSE), a [EPIL-1.0 histórica](licencas/EPIL-1.0.txt) e o [aviso](../LICENSING.md) definem o alcance. Em **Sobre**, o leitor usa os arquivos locais de `app/src/main/assets/licenses/`. Para o código-base anterior, `LICENSES/Apache-2.0.txt` preserva o blob `137069b823873b8bcf42979bcf8e9371052d26a2`.

## Quando mudar uma dependência ou recurso

1. Gere o relatório de dependências com `gradle :app:dependencies --configuration releaseRuntimeClasspath` e `gradle :app:dependencies --configuration coreLibraryDesugaring`. Confira os artefatos efetivos, inclusive transitivos, e as fontes, ícones e demais recursos do pacote. Separe ferramentas de compilação e testes.
2. Compare POM, arquivos de atribuição, licenças e exceções dos artefatos resolvidos com os textos em `LICENSES/`. Verifique separadamente obrigações de oferta de fonte. Para jsoup 1.23.2 a origem é [LICENSE](https://github.com/jhy/jsoup/blob/jsoup-1.23.2/LICENSE). O texto de referência do [desugar](https://github.com/google/desugar_jdk_libs/blob/master/LICENSE) corresponde ao blob `8b400c7ab81b7b18baff3f81d597f5e511883134`. Conferir as designações da exceção e os arquivos efetivamente incluídos em cada versão. A presença do texto não certifica a abrangência da exceção.
3. Atualize `LICENSES/NOTICES.txt`, acrescente os textos aplicáveis em arquivos `.txt` e execute `python tools/licenses.py --sync`. Revise as alterações geradas. Não altere silenciosamente os termos de uma versão da EPIL já distribuída.
4. Execute `python tools/licenses.py`, `gradle :app:testDebugUnitTest :app:lintDebug :app:assembleDebug` e os controles do runbook. A suíte unitária confere os textos, sem resolver a cobertura jurídica. A configuração de empacotamento mescla AL2.0 e LGPL2.1 quando presentes. A regra não implica que o APK contenha código LGPL.
5. Antes da distribuição, execute `python tools/licenses.py --apk caminho/Enquadra.apk` no candidato e no APK final. O comando verifica presença única e conteúdo das duas versões da EPIL e dos avisos de terceiros, não a assinatura, o inventário transitivo ou a correspondência do código inteiro. Teste **Sobre → Licença do Enquadra+**, **Sobre → Licença anterior** e **Sobre → Licenças de terceiros** em modo avião, rolagem, rotação e retorno.
6. Registre os identificadores exatos de código e pacote, licenças, inventário e resultados. Não promova se faltar permissão, atribuição obrigatória, fonte correspondente ou evidência da versão. Distribua a licença antes do acesso ao download, com destaque aos itens 4, 6 e 9.

Use `python3` se necessário. Os scripts não acessam a rede nem assinam ou publicam o APK.

O leitor e o script acima são da próxima distribuição. Para conferir o APK Beta 2 histórico, use o script da revisão que o gerou, sem exigir a presença da EPIL-1.1 nesse pacote. Não promova uma nova versão antes de demonstrar a correspondência entre a fonte pública e o pacote assinado.
