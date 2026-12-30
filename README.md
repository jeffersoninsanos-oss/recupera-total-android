# RECUPERA TOTAL — Android

Versão 0.3.0 — ferramenta local de inventário forense e preservação de arquivos para Android 10+.

## Recursos desta compilação
- Seleção manual de pasta de origem pelo seletor oficial do Android (SAF).
- Varredura recursiva de diretórios acessíveis, limitada a 12.000 arquivos e 18 níveis.
- Identificação de formatos por assinaturas internas (Magic Bytes), independente do nome/extensão.
- Detecção preliminar de extensão incompatível com o conteúdo.
- Catálogo com nome, tipo detectado, MIME, tamanho e data de modificação.
- Filtro, seleção manual e seleção dos resultados visíveis.
- Hash SHA-256 para verificar integridade.
- Exportação de cópias para destino escolhido pelo usuário.
- Relatório CSV.
- Processamento local: nenhum arquivo é enviado a servidor.

## Limitações técnicas
Esta versão não faz recuperação física de blocos apagados. Ela cataloga arquivos ainda acessíveis pelas pastas que o usuário autorizou. Não contorna criptografia, bloqueios, permissões do Android ou isolamento de dados privados de aplicativos.

WhatsApp e WhatsApp Business: é possível analisar pastas e mídias que o usuário consiga selecionar. Não há leitura automática de mensagens, bancos privados ou backups criptografados. Histórico privado de navegadores e modo anônimo não são acessíveis automaticamente.

DESMOSAICAR AI, análise de bancos SQLite, parsers especializados de artefatos Android, carving de imagens e recuperação de partições ainda não estão implementados nesta versão. IA não recupera fielmente pixels removidos por mosaico; só pode gerar estimativas identificadas como reconstrução.

ROOT não é solicitado. Mesmo com ROOT, TRIM, criptografia e sobrescrita podem impedir recuperação. O app não ativa ROOT nem altera o aparelho.

## Compilar
O GitHub Actions compila automaticamente em cada push na branch main/master ou manualmente pela aba Actions. Baixe o artefato `recupera-total-android-v0.3.0`, extraia o ZIP e instale `app-debug.apk`. É um APK de teste, não uma versão assinada para publicação.
