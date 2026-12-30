# ROOT opcional — política de autorização

O usuário autorizou incluir o módulo ROOT no produto. A autorização de desenvolvimento não equivale a rootear o telefone.

## Implementação inicial
- A tela ROOT pede uma confirmação específica no próprio aparelho.
- Após o toque, o diagnóstico executa somente `su -c id` e verifica `uid=0`.
- Nenhuma partição, bootloader, firmware ou arquivo do sistema é alterado.
- Se não houver ROOT, o modo normal continua disponível.
- O app nunca tenta instalar ROOT, desbloquear bootloader ou contornar controles do aparelho.

## Próximas fases privilegiadas
Qualquer leitura raw deverá ser uma operação separada, com escopo, origem e destino exibidos antes da execução. A origem será montada somente para leitura quando tecnicamente possível. Nenhuma gravação será feita na origem. O usuário terá de confirmar cada operação no dispositivo.

ROOT não supera TRIM, criptografia por arquivo, descarte de chaves, controladora flash ou sobrescrita física. Não se deve prometer recuperação desses dados.
