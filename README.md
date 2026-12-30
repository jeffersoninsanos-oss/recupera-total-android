# RECUPERA TOTAL — Android

Versão 0.4.0 — base modular de análise local e carving inicial.

## Recursos disponíveis
- Seleção manual de pastas pelo Android Storage Access Framework.
- Varredura recursiva de arquivos acessíveis, catálogo e filtros.
- Identificação preliminar por assinaturas binárias e detecção de extensões incompatíveis.
- Hash SHA-256, exportação manual de cópias e relatório CSV.
- Novo módulo de carving em arquivo/imagem forense selecionado pelo usuário: procura assinaturas JPEG, PNG e PDF, com limite inicial de 512 MB e salvamento em pasta escolhida.
- Núcleo modular para evidências, assinaturas, sugestão de nomes e inspeção inicial de arquivos ZIP.
- Nenhum arquivo é enviado para servidores; nenhuma escrita na origem.

## O que ainda NÃO está implementado
- A versão 0.4.0 não lê diretamente setores físicos do armazenamento interno Android.
- Não recupera automaticamente arquivos apagados da memória do aparelho ou de cartão SD; o carving atual só analisa um arquivo/imagem selecionado pelo usuário.
- Não reconstrói vídeos MP4 fragmentados nem arquivos parcialmente sobrescritos.
- Não recupera nomes originais sem evidências correlacionáveis; existe apenas uma base de sugestão.
- O inspetor ZIP lista entradas, mas ainda não interpreta bancos ou mensagens de WhatsApp.
- Ainda não há parsers especializados completos para WhatsApp/WhatsApp Business, Android, navegadores ou SQLite.
- DESMOSAICAR IA ainda não está implementado. Qualquer futura saída generativa será identificada como sintética.
- ROOT não é solicitado nem ativado. Acesso privilegiado depende de autorização explícita e não garante recuperação.

## Limites técnicos
Android 10 restringe o acesso a dados privados e blocos físicos. TRIM, criptografia, descarte de chaves e sobrescrita podem tornar os dados irrecuperáveis. O aplicativo nunca deve apresentar uma estimativa como evidência original.

## Compilação
O GitHub Actions compila o APK debug em cada push nas branches configuradas ou manualmente. Artefato: recupera-total-android-v0.4.0. APK debug para testes, não assinado para distribuição pública.


## Módulo ROOT opcional — 0.4.1
- Tela própria com consentimento explícito no aparelho.
- Diagnóstico não destrutivo por `su -c id`, sem instalar ROOT ou modificar o sistema.
- ROOT ainda não habilita recuperação raw automática; isso depende de implementação e validação posteriores.

## Escopo de desenvolvimento completo
O plano inclui recuperação de fotos e vídeos apagados em imagens/fontes acessíveis, análise de arquivos parcialmente sobrescritos, reconstrução de nomes por evidências, restauração de extensões, parsers de backups/WhatsApp/WhatsApp Business, artefatos de navegadores e módulo DESMOSAICAR IA local com saída sintética identificada.

Esses módulos ainda não estão todos concluídos na versão atual. Cada um será entregue apenas após implementação, testes e indicação transparente de limitações. O app não consegue reconstruir bytes fisicamente substituídos ou descartados por TRIM.
