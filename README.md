# RECUPERA TOTAL — Android

Versão 0.5.2 — interface de recuperação reorganizada com fluxo por categoria, seleção de origem e resultados.

## Recursos disponíveis
- Seleção manual de pastas pelo Android Storage Access Framework.
- Varredura recursiva de arquivos acessíveis, catálogo e filtros.
- Tela inicial organizada por quatro áreas principais, com escolha da origem e início automático da análise após selecionar a pasta.
- Resultados em linhas organizadas com ícones por tipo, seleção individual e filtros por categoria; a categoria de fotos também inclui vídeos.
- Identificação preliminar por assinaturas binárias e detecção de extensões incompatíveis.
- Hash SHA-256, exportação manual de cópias e relatório CSV.
- Visualização de um arquivo selecionado por aplicativo compatível do Android.
- Compartilhamento nativo de vários arquivos selecionados.
- Criação de cópias em pasta escolhida com extensão sugerida pela assinatura identificada, sem alterar o original.
- Novo módulo de carving em arquivo/imagem forense selecionado pelo usuário: procura assinaturas JPEG, PNG e PDF, com limite inicial de 512 MB e salvamento em pasta escolhida.
- Núcleo modular para evidências, assinaturas, sugestão de nomes e inspeção inicial de arquivos ZIP.
- Nenhum arquivo é enviado para servidores; nenhuma escrita na origem.

## Limitações importantes desta versão
- A ação “Reconstruir cópias” não recupera dados apagados: ela copia arquivos ainda acessíveis e corrige a extensão somente quando uma assinatura reconhecida permite sugerir um formato.
- A visualização depende de um aplicativo compatível instalado no Android; formatos desconhecidos podem ser salvos ou compartilhados sem pré-visualização.
- O compartilhamento usa o seletor nativo do Android e respeita as permissões concedidas pelo usuário.

## O que ainda NÃO está implementado
- A versão atual não lê diretamente setores físicos do armazenamento interno Android.
- Não recupera automaticamente arquivos apagados da memória do aparelho ou de cartão SD; o carving atual só analisa um arquivo/imagem selecionado pelo usuário.
- Não reconstrói vídeos MP4 fragmentados nem arquivos parcialmente sobrescritos.
- Não recupera nomes originais sem evidências correlacionáveis; existe apenas uma base de sugestão.
- O inspetor ZIP lista entradas, mas ainda não interpreta bancos ou mensagens de WhatsApp.
- Ainda não há parsers especializados completos para WhatsApp/WhatsApp Business, Android, navegadores ou SQLite.
- DESMOSAICAR IA ainda não está implementado. Qualquer futura saída generativa será identificada como sintética.
- A tela ROOT opcional apenas verifica se já existe acesso `su` após ação explícita do usuário; não instala ROOT nem garante recuperação.

## Limites técnicos
Android 10 restringe o acesso a dados privados e blocos físicos. TRIM, criptografia, descarte de chaves e sobrescrita podem tornar os dados irrecuperáveis. O aplicativo nunca deve apresentar uma estimativa como evidência original.

## Compilação
O GitHub Actions compila o APK debug em cada push nas branches configuradas ou manualmente. Artefato: recupera-total-android-v0.5.2. APK debug para testes, não assinado para distribuição pública.


## Módulo ROOT opcional (mantido na 0.5.1)
- Tela própria com consentimento explícito no aparelho.
- Diagnóstico não destrutivo por `su -c id`, sem instalar ROOT ou modificar o sistema.
- ROOT ainda não habilita recuperação raw automática; isso depende de implementação e validação posteriores.

## Escopo de desenvolvimento completo
O plano inclui recuperação de fotos e vídeos apagados em imagens/fontes acessíveis, análise de arquivos parcialmente sobrescritos, reconstrução de nomes por evidências, restauração de extensões, parsers de backups/WhatsApp/WhatsApp Business, artefatos de navegadores e módulo DESMOSAICAR IA local com saída sintética identificada.

Esses módulos ainda não estão todos concluídos na versão atual. Cada um será entregue apenas após implementação, testes e indicação transparente de limitações. O app não consegue reconstruir bytes fisicamente substituídos ou descartados por TRIM.


## Auditoria de recursos comerciais
Consulte [AUDITORIA_RECURSOS_CONCORRENTES.md](docs/AUDITORIA_RECURSOS_CONCORRENTES.md) para a comparação documentada de recursos pagos, limites técnicos e roteiro de implementação.

## Interface 0.5.2
- Tela inicial reorganizada em quatro entradas principais: Recuperar áudios, Recuperar fotos, Recuperar mensagens e Arquivos alterados antes de serem deletados.
- Cada categoria aplica um filtro ao catálogo após o usuário escolher a origem e iniciar a análise.
- A tela reúne instruções de uso, ferramentas avançadas e ações para visualizar, selecionar, compartilhar e salvar arquivos.
- As categorias organizam arquivos acessíveis; não representam garantia de recuperação de dados fisicamente apagados.


## Ferramenta de backup 0.5.2
- Inventário somente leitura de arquivos ZIP/exports escolhidos pelo usuário, com lista de entradas, pastas e tamanhos declarados (limite de 10.000 entradas). Não extrai nem descriptografa conteúdo.
