# Matriz de recuperação e transparência

| Cenário | Método possível | Resultado honesto |
|---|---|---|
| Arquivo acessível | SAF, cópia e hash | Cópia preservada |
| Extensão alterada | Assinatura e validação | Extensão provável |
| Nome alterado | Metadados e correlação | Nome sugerido; original só com evidência |
| Foto apagada em imagem bruta | Carving JPEG/PNG | Recuperável se os bytes existirem |
| Vídeo fragmentado | Parser/container e análise de fragmentos | Parcial ou não recuperável conforme fragmentação |
| Arquivo parcialmente sobrescrito | Validação estrutural | Reconstrução parcial, sem garantia |
| Dados removidos por TRIM | Sem método genérico confiável | Frequentemente irrecuperável |
| Backup exportado | Inventário, ZIP/SQLite e parsers | Conteúdo acessível conforme formato/chave |
| Banco criptografado | Parser após acesso legítimo à chave | Sem chave, não prometer leitura |
| Histórico exportado | Parser do arquivo fornecido | Artefatos encontrados no arquivo |
| Mosaico/pixelização | Restauração generativa local | Estimativa sintética, não recuperação fiel |

## Estados obrigatórios
- FOUND_INTACT: arquivo íntegro encontrado.
- CARVED: bytes encontrados por carving.
- PARTIAL: estrutura ou conteúdo incompleto.
- RENAMED_SUGGESTION: nome/extensão sugeridos por evidência.
- SYNTHETIC_ESTIMATE: saída de IA, não evidência original.
- UNRECOVERABLE_OR_NOT_ACCESSIBLE: não recuperado ou sem acesso.

Nenhum módulo pode converter automaticamente uma estimativa em evidência original.
