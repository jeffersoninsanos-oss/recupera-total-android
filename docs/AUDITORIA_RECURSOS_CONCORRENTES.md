# Auditoria comparativa de recursos — RECUPERA TOTAL

Pesquisa de documentação pública consultada em 30/12/2026. O objetivo é mapear recursos observados em produtos comerciais, não reproduzir código, marca, telas ou promessas de terceiros.

## Referências de mercado

- Dr.Fone Android Data Recovery: https://drfone.wondershare.com/android-recovery/7-data-android-recovery.html
- Guia oficial Dr.Fone para recuperação Android, backups e aparelhos danificados: https://drfone.wondershare.com/guide/android-sd-card-data-recovery.html
- Tenorshare UltData Android: https://www.tenorshare.com/products/android-data-recovery.html
- FonePaw Android Data Recovery: https://fonepaw.com/android-data-recovery
- Especificações FonePaw: https://fonepaw.com/android-data-recovery/reference.html
- DiskDigger Pro na Google Play: https://play.google.com/store/apps/details?id=com.defianttech.diskdiggerpro

## Recursos identificados

| Recurso encontrado no mercado | O que significa | Plano de implementação RECUPERA TOTAL |
|---|---|---|
| Recuperação por tipo | Fotos, vídeos, áudio, documentos, contatos, SMS, chamadas e anexos | Categorias específicas e filtros; cada parser só será anunciado quando implementado |
| Varredura rápida/profunda | Diferentes estratégias conforme a fonte e privilégios | Modos separados por fonte; nunca chamar uma varredura de SAF de "deep scan físico" |
| Pré-visualização e recuperação seletiva | Revisar conteúdo e escolher itens individualmente | Evoluir pré-visualização, seleção múltipla e exportação preservando original |
| Memória interna e cartão SD | Fontes distintas com permissões e limitações diferentes | Fluxo dedicado para pasta compartilhada e cartão SD; imagem forense para carving |
| ROOT | Acesso ampliado em aparelhos compatíveis | Diagnóstico de ROOT já existe; depois, adaptador somente leitura, com confirmação e validação por aparelho |
| Google Drive e backups | Localizar/baixar backups com autenticação legítima e extrair conteúdo compatível | Importador de backup fornecido pelo usuário; integração Google Drive só com OAuth e consentimento, sem coletar senha |
| WhatsApp e WhatsApp Business | Conversas e anexos em fontes suportadas | Analisar exportações e backups acessíveis; parsers de formatos documentados e chaves fornecidas legitimamente |
| Outros mensageiros | Dados de apps de mensagens suportados pelo fornecedor | Importadores por arquivo/exportação, priorizados após WhatsApp |
| Navegadores | Histórico, favoritos e artefatos suportados | Analisar exportações, backups e bases selecionadas pelo usuário; sem burlar sandbox ou prometer recuperar modo anônimo |
| Aparelho com tela quebrada | Extração quando o aparelho ainda liga e pode ser autorizado/conectado | Módulo Windows futuro via ADB/USB e fluxo de autorização; tela quebrada não significa acesso garantido |
| Recuperação em computador | Lê imagens de disco, cartões e fontes que o telefone não expõe | Versão Windows futura com leitura de imagem, carving e relatórios |
| Exportação em nuvem/FTP | Salvar arquivos recuperados em outro destino | Primeiro exportação local/SAF; depois provedores opcionais e FTP, com credenciais protegidas |
| Correção de arquivos | Identificar extensão/formato por assinatura | Catálogo maior, validação estrutural e cópias corrigidas, nunca alterar fonte |
| Relatórios e integridade | Inventário, hashes e histórico do trabalho | Relatório de sessão, SHA-256, origem, offsets, confiança e limitações |
| Recuperação de SIM | Dados presentes em SIM compatível | Avaliar separadamente; leitor físico/USB e formatos variam muito |
| Reparo de mídia | Reparar arquivos corrompidos | Módulo separado, cópia de trabalho e validação; não confundir reparo com recuperação de apagados |

## O que já existe no branch

- Interface Android por categorias (áudio, fotos/vídeos, mensagens e arquivos com extensão incompatível).
- Varredura recursiva apenas em pastas que o usuário autorizou via Storage Access Framework.
- Identificação preliminar por assinatura, filtros, seleção, visualização por aplicativo externo, compartilhamento, cópia, hash SHA-256 e CSV.
- Carving inicial JPEG/PNG/PDF em um arquivo ou imagem que o usuário seleciona; não acessa blocos físicos do telefone.
- Verificação não destrutiva de ROOT (su -c id), sem instalar ROOT.
- Nova tela de inventário ZIP: lista nomes, pastas e tamanhos declarados de até 10.000 entradas, sem extrair nem alterar o arquivo.

## Limitações técnicas essenciais

- No Android 10, apps comuns não podem ler livremente os setores físicos da memória interna nem os diretórios privados de outros apps.
- ROOT preexistente pode ampliar acesso, mas não remove criptografia, não recupera chaves descartadas, não desfaz TRIM e não recompõe bytes sobrescritos.
- A presença de uma base SQLite ou de um arquivo .crypt não significa que conversas estejam decifradas.
- A lista de recursos e a compatibilidade dos concorrentes variam por modelo, versão Android, país, modo de recuperação e licença. Alegações de marketing não são garantias técnicas.
- Nunca incluir função de limpeza, wipe, flash, desbloqueio de bootloader ou alteração da origem no fluxo de recuperação.

## Sequência recomendada de desenvolvimento

### Fase A — fortalecer o núcleo local
1. Testes unitários do catálogo de assinaturas e validadores estruturais.
2. Pré-visualização nativa de imagens/áudio/vídeo e metadados.
3. Melhorias no inventário ZIP: detecção de arquivo inválido, criptografado, limites anti-zip-bomb e exportação do índice.
4. Parsers VCF, CSV, HTML, JSON, EML/MBOX e exportações de chat.
5. Mais assinaturas: HEIC/HEIF, WAV, FLAC, AMR, OPUS, 3GP, DOCX/XLSX/PPTX, RTF, EPUB e formatos RAW de câmera.

### Fase B — artefatos de apps e backups
1. Parser de exportação de conversa WhatsApp (TXT + anexos).
2. Inventário de backups locais acessíveis, sem quebrar criptografia.
3. Parser de SQLite com validação, schema detection e relatórios.
4. Importação de backup escolhido pelo usuário; suporte Google Drive apenas por autorização oficial.

### Fase C — análise avançada e ROOT
1. Adaptador de leitura de fontes privilegiadas apenas após validar aparelho, versão, permissões e modo somente leitura.
2. Análise de imagem bruta/cartão SD com carving ampliado e recuperação por fragmentos.
3. Reconstrução de vídeo/container, thumbnails e arquivos parcialmente danificados.
4. Correlação de nomes antigos e versões por metadados, backups, sidecars e registros.

### Fase D — versão Windows
1. Núcleo Java compartilhado.
2. Adaptadores Windows para ADB, dispositivos, discos e cartões.
3. Modo aparelho danificado apenas quando o dispositivo puder ser autorizado ou a fonte puder ser lida.
4. Relatório forense e exportação para computador.

### Fase E — IA local
1. Restauro de mídia corrompida separado de recuperação.
2. Desmosaico somente como estimativa sintética; nunca apresentada como conteúdo original.
3. Sem tentar revelar identidade ou detalhes íntimos deliberadamente ocultados.

## Critérios de aceite

- Cada recurso tem status: implementado, parcial, planejado ou indisponível na fonte.
- Cada resultado identifica a origem, método, integridade, confiança e limitações.
- Nenhuma ação modifica a fonte original.
- Nenhum arquivo privado é enviado a servidor por padrão.
- Testes em Android 10 e em versões mais recentes antes de ampliar compatibilidade.
