# Contribuindo com o Enquadra+

## Licença das contribuições

Leia a [EPIL-1.1](LICENSE) e o [aviso de licenciamento](LICENSING.md) antes do envio. Ao propor uma contribuição para integração, confirme que pode licenciá-la sob a EPIL-1.1, informe quais arquivos alterou e identifique código, imagens, fontes e outros materiais preexistentes, sua origem, licença e avisos. As condições anteriores permanecem válidas. Para contribuições anteriores à transição, não se presume aceite de uma licença nova.

A contribuição é licenciada desde o envio intencional informado, sem cessão de titularidade, com as salvaguardas dos itens 8 e 11.6 para revisões futuras, sem relicenciamento automático de contribuições anteriores. Relato de erro ou sugestão por si só não transfere direitos. Não inclua restrições de acesso ao código correspondente nem mecanismos de monetização. Se uma dependência mudar, atualize os avisos e siga [a conferência de licenças](docs/LICENSE_CHECKS.md).

## Fluxo Git

Não faça alterações diretamente em `main`. Crie uma branch específica, mantenha a mudança pequena e revisável e abra um pull request.

Antes do merge, revise o diff e confirme que nenhum arquivo sensível, credencial, dado privado ou material de assinatura foi incluído.

## Validação obrigatória

Quando o código Android estiver presente, uma mudança só deve ser considerada pronta após as verificações aplicáveis: testes, build, Android lint, security policy gate, secret scan, dependency review e CodeQL.

Falhas de segurança não devem ser contornadas desativando controles, reduzindo validações ou ignorando testes.

## Segurança

Nunca envie:

- keystores, chaves privadas ou certificados privados;
- senhas, tokens, chaves de API ou credenciais de nuvem;
- arquivos `.env` com segredos;
- `local.properties`, `google-services.json` ou configurações locais sensíveis;
- dumps, logs ou fixtures contendo dados privados.

Toda entrada externa deve ser tratada como não confiável. Alterações em rede, arquivos, banco, permissões, criptografia, atualização normativa e armazenamento exigem revisão de segurança adicional.

## Dependências

Evite dependências novas quando a plataforma já resolver o problema. Ao adicionar ou atualizar uma dependência, justifique a necessidade e verifique manutenção, origem, licenciamento e vulnerabilidades conhecidas.

## Código gerado por IA

Código gerado ou modificado por IA não é considerado confiável por padrão. Ele precisa passar pelos mesmos testes, revisão e verificações de segurança que código escrito manualmente.

## Vulnerabilidades

Não abra issue pública com detalhes exploráveis, segredos ou material que facilite abuso. Siga [SECURITY.md](SECURITY.md).

Contribuições sob a EPIL-1.0 ou Apache 2.0 mantêm seus direitos e condições. Não altere avisos históricos.
