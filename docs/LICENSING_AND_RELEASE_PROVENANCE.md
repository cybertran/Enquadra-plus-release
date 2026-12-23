# Histórico de licenciamento e proveniência de releases

Registro de referência: 22/12/2026. Este documento registra fatos históricos e critérios de distribuição; não substitui LICENSE, não modifica licenças nem altera termos de versões anteriores.

## Transição em 23/12/2026

A política do desenvolvimento novo é a EPIL-1.0. O [aviso de licenciamento](../LICENSING.md) identifica a base Apache e o primeiro commit EPIL. A tabela a seguir descreve revisões anteriores, sem reclassificar a Beta 1. O número da próxima versão não foi definido por esta alteração.

## Licença histórica do código

A licença Apache-2.0 foi introduzida no commit [dd05347](https://github.com/cybertran/Enquadra-plus-release/commit/dd05347b626d898b129d62066cafd9181cb64ef1). A importação sanitizada está documentada em [OPEN_SOURCE_IMPORT.md](OPEN_SOURCE_IMPORT.md). O commit de importação é [a1fe55d](https://github.com/cybertran/Enquadra-plus-release/commit/a1fe55d38234b673f9f4581efea04925d26e4bc7).

Em 22/12/2026, foi conferido o mesmo blob de LICENSE nas referências abaixo: `137069b823873b8bcf42979bcf8e9371052d26a2`.

| Referência pública | Versão Gradle no snapshot | Licença na raiz |
|---|---|---|
| v0.2.0-alpha.9 | 0.2.0-alpha.9 (10) | Apache-2.0 |
| v0.2.0-alpha.10 | 0.2.0-alpha.10 (11) | Apache-2.0 |
| v0.2.0-alpha.11 | 0.2.0-alpha.11 (12) | Apache-2.0 |
| v0.2.0-alpha.12 | 0.2.0-alpha.12 (13) | Apache-2.0 |
| v0.2.0-alpha.14 | 0.2.0-alpha.14 (15) | Apache-2.0 |
| v0.3.0-beta.1 | 0.2.0-alpha.15 (16) | Apache-2.0 |
| main (na data da conferência) | 0.3.0-beta.1 (17) | Apache-2.0 |

A lista registra referências examinadas, não delimita todas as cópias licenciadas. Os direitos anteriormente concedidos sobre material licenciado sob Apache-2.0 permanecem nos termos respectivos (https://www.apache.org/licenses/LICENSE-2.0). Alterações editoriais/documentais ou publicação posterior não revogam essas permissões. Componentes de terceiros mantêm suas próprias licenças e avisos. Textos de atos oficiais não são reivindicados como conteúdo exclusivo do projeto. Nome, marca e identidade visual não são automaticamente licenciados pela licença de código, conforme seu escopo e § 6; não afirmar registro marcário não comprovado.

## Exceção histórica: v0.3.0-beta.1

Na tag pública, o Gradle indica alpha.15 (16), RELEASE_STATE.yml registra alpha.15 e app-update.json aponta alpha.14. Na main pública, Gradle, RELEASE_STATE.yml e app-update.json descrevem Beta 1 (17). O PR [#40](https://github.com/cybertran/Enquadra-plus-release/pull/40) registrou atualização dos metadados após publicação. O manifesto público registra SHA-256 do APK FBA588DB433BDA27FE80B69BBF18C907E8844F8E3D100F2EB7396A4740116744 e certificado SHA-256 50:D7:B4:DD:CA:B4:B9:37:62:C1:1A:3E:BB:1C:EF:44:4B:45:F3:EE:8F:F4:79:B7:3F:07:F2:51:15:C9:E1:18. A conferência dos metadados não é uma reprodução independente do APK. A correspondência binário/snapshot da tag permanece não demonstrada. Preservar tag, asset, manifesto aprovado, hash e certificado; não corrigir histórico deslocando tags ou substituindo bytes silenciosamente.

## Critérios para publicações futuras

Complemento ao [runbook](RELEASING.md), sujeito a revisão e integração ao pipeline antes de promoção:

1. Identificar commit público exato, árvore e versão do candidato; verificar que a tag prevista aponta para o mesmo snapshot e que versionName/versionCode em Gradle, artefato, RELEASE_STATE e metadados coincidem. Se o candidato for compilado de outro repositório, documentar e demonstrar equivalência da árvore de produção publicável, sem revelar infraestrutura privada; preferir build do commit público. Não publicar se o vínculo não for comprovado.
2. Preservar LICENSE e avisos históricos; documentar licenças efetivas do snapshot e componentes de terceiros, com SBOM, textos aplicáveis e evidência de avisos incluídos na distribuição.
3. Registrar hash do candidato unsigned, ferramentas, testes e gates; confirmar ausência de segredos e variante lab. Assinar offline segundo o runbook.
4. Verificar assinatura, hash final, versão, package e certificado; testar instalação/upgrade conforme identidade e preservar dados. Registrar evidências; não confundir assinatura com reprodutibilidade.
5. Publicar apenas após os gates aplicáveis, sem alterar releases existentes; atualizar app-update.json e site posteriormente conforme política de distribuição.
6. Em toda mudança de licença, registrar a fronteira exata por commit/tag/versão, preservar texto e direitos anteriores e harmonizar documentos, avisos e site antes de anúncio. Não presumir alteração a partir deste documento.
