# RECUPERA TOTAL — arquitetura-alvo

## Princípios
- Processamento local/offline por padrão; nenhuma mídia enviada a servidor.
- Origem e destino escolhidos pelo usuário. Nunca gravar sobre a origem.
- Preservar evidências: SHA-256, tamanho, offset, origem, horário e método.
- Separar recuperação real, reconstrução parcial e estimativa sintética.
- ROOT opcional, nunca solicitado sem autorização explícita.
- Núcleo modular reaproveitável no Android e Windows.

## Camadas
1. Access: Android Storage Access Framework, pastas autorizadas, cartão SD e imagens forenses importadas.
2. Inventory: inventário, metadados, assinaturas binárias e hashes.
3. Carving: varredura de imagens/arquivos autorizados em busca de assinaturas e estruturas conhecidas.
4. Reconstruction: validação estrutural, reparo seguro e relatório de limitações.
5. Correlations: metadados, miniaturas, bancos exportados e registros fornecidos pelo usuário para sugerir nomes.
6. Artifacts: parsers de backups e artefatos Android/WhatsApp selecionados pelo usuário.
7. AI Lab: restauração visual estimativa; nunca rotular resultado sintético como recuperação.
8. Export: pré-visualização, seleção manual e destino diferente da origem.
9. Audit: relatórios CSV/JSON, hashes, cadeia de custódia e limitações.

## Limites
- Android 10 não concede acesso irrestrito aos blocos físicos internos a um app comum.
- TRIM, criptografia, controladora flash, descarte de chaves e sobrescrita podem tornar dados irrecuperáveis.
- ROOT não garante leitura de blocos descartados nem quebra criptografia.
- Backups criptografados exigem credenciais/chaves legítimas.
- Histórico privado de outros aplicativos não é acessível automaticamente.
- Mosaicos removem informação; IA só pode estimar conteúdo plausível.
- O app não contorna bloqueios, controles de acesso ou isolamento de dados de terceiros.

## Fases
A. Núcleo de assinaturas, evidências, carving e inspeção de arquivos compactados.
B. Parsers de metadados, SQLite, Android, WhatsApp e WhatsApp Business em dados exportados/selecionados.
C. Reparo de mídia, correlação de nomes e relatório de confiança.
D. Restauração visual local com modelo licenciado e resultados sintéticos.
E. Importação forense avançada e adaptador ROOT opcional após autorização explícita.
F. Portar o núcleo Java puro para Windows, com adaptadores de plataforma separados.

Cada fase exige testes com arquivos de amostra antes de ser declarada concluída.
