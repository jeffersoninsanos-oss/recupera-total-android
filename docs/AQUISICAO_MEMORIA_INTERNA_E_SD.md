# Aquisição forense: memória interna e cartão SD

Este documento define a arquitetura necessária para avançar de uma varredura de pastas acessíveis para aquisição e análise forense de armazenamento. Não declara como implementado o que ainda depende de permissões, ROOT, computador ou hardware.

## Objetivo

Permitir análise de memória interna e cartão SD, priorizando aquisição somente leitura, preservação da origem, registro de proveniência e recuperação seletiva de arquivos apagados quando os bytes ainda estiverem disponíveis.

## Modos de aquisição

### 1. Pastas e arquivos acessíveis (Android / SAF)

- Continua disponível sem ROOT.
- Analisa arquivos existentes e backups que o usuário seleciona.
- Detecta divergência entre assinatura binária e extensão.
- Para áudio, reconhece Ogg Opus pelo pacote inicial `OpusHead`, mesmo se o nome terminar em `.mp3`, `.dat` ou outra extensão.
- Exporta cópia com extensão identificada; nunca renomeia nem altera o original.
- Não equivale a recuperação de arquivos apagados.

### 2. Cartão SD removível (imagem forense)

Fluxo recomendado:
1. Desligar o aparelho e remover o cartão, quando aplicável.
2. Conectar o cartão a um leitor no computador.
3. Criar imagem setor a setor, idealmente com bloqueio de escrita; calcular hash SHA-256 da origem e da imagem.
4. Analisar a imagem em modo somente leitura, salvando candidatos em outro dispositivo.
5. Registrar offsets, assinaturas, hashes, estado de integridade e limitações.

O aplicativo Android pode analisar uma imagem que o usuário selecione e para a qual conceda acesso, mas a aquisição integral de cartões grandes exige suporte a arquivos grandes, processamento em fluxo e checkpoints. O carving atual ainda é limitado e não é apresentado como recuperação completa.

### 3. Memória interna Android

Sem ROOT, Android 10 não concede a um aplicativo comum acesso bruto às partições de dados do usuário. SAF/MTP expõem somente conteúdo permitido; não expõem setores apagados.

Com ROOT já existente e autorizado, uma futura aquisição poderá:
- Detectar capacidades sem alterar o dispositivo.
- Identificar dispositivos/partições disponíveis.
- Adquirir somente leitura, quando o kernel e o dispositivo permitirem.
- Registrar partição, tamanho, hash, erros e restrições.
- Analisar a imagem adquirida fora da partição original.

Não executar `su` para escrever, montar em leitura/escrita, desbloquear bootloader, instalar recovery, fazer flash ou alterar partições como parte da aquisição.

**Não desbloquear o bootloader como tentativa de habilitar ROOT:** em muitos aparelhos esse procedimento apaga os dados do usuário. Se os dados são o alvo, preservar o estado atual tem prioridade sobre habilitar acesso.

Mesmo com ROOT, a criptografia baseada em arquivos, chaves protegidas por hardware, TRIM e sobrescrita podem impedir a recuperação. ROOT não descriptografa dados sem as chaves legítimas e não recria blocos descartados.

### 4. Análise de áudio OGG/OPUS

- Reconhecer contêiner Ogg por páginas `OggS`.
- Distinguir Opus verificando o pacote `OpusHead`; não classificar todo Ogg como Opus.
- Validar cabeçalhos, páginas, sequência, CRC quando implementado, lacing e marcador EOS.
- Carvar fluxos completos e fragmentos, preservando offsets e indicando se o fluxo está incompleto.
- Se o arquivo estiver íntegro mas com extensão errada, gerar cópia `.opus`.
- Se apenas fragmentos forem encontrados, salvar como candidato parcial e nunca rotular como áudio íntegro.
- Reconstrução de fluxos fragmentados requer análise de páginas e números de sequência; não concatenar fragmentos apenas por proximidade.

## Segurança e integridade

- Aquisição sempre somente leitura.
- Destino separado da origem.
- Hash antes/depois quando a origem puder ser lida integralmente.
- Não escrever resultados na memória analisada.
- Não prometer recuperação de conteúdo sobrescrito, descartado por TRIM ou inacessível por criptografia.
- Exigir confirmação explícita e explicar riscos antes de qualquer operação que altere estado do aparelho. O fluxo padrão não faz operações destrutivas.

## Estado atual

Já existe varredura SAF de diretórios acessíveis, um verificador simples de ROOT acionado pelo usuário e um carving inicial limitado a JPEG/PNG/PDF em um arquivo selecionado. A identificação de assinatura OPUS foi adicionada ao catálogo e ao scanner da tela principal para arquivos acessíveis com extensão alterada.

Ainda não estão implementados: aquisição bruta de partições internas, imagem integral de SD dentro do Android, carving completo de Ogg/Opus, reconstrução de fluxos Ogg fragmentados, nem recuperação garantida de arquivos apagados. Esses itens exigem desenvolvimento e validação próprios antes de serem anunciados como funcionais.
