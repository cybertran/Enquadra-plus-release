# Correspondência do código-fonte e da base jurídica

A candidata Beta 2 deriva da versão Beta 1 efetivamente distribuída. Revisão de origem: 0b1acebc4a89092bdf369812a860b61ffbd1bbac.

O código Android, os testes e os recursos da candidata estão neste repositório. Os arquivos jurídicos R6 são materializados de partes binárias imutáveis (exclusivamente conteúdo distribuído no APK), por `python3 tools/ci/stage_legal_r6_for_android_lab.py`. Os nomes históricos dos scripts contêm "lab", mas a materialização desta release usa precisamente os dados da Beta 1, sem atualização jurídica. O script valida hashes SHA-256, tamanho, entradas permitidas e contagens; 3290 textos normativos, 415 fichas MBFT, 1606 relações e 1234 vínculos. O CI materializa antes de compilar e verifica os textos integrais e documentos do APK gerado. Nenhum material interno de auditoria ou credencial de assinatura está inserido nessa distribuição.

Os documentos offline devem corresponder byte a byte a PRIVACY.md e TERMS.md. A versão publicada continua Beta 1 até que o APK Beta 2 seja assinado e validado; a tag e o manifesto público só devem ser atualizados então.
