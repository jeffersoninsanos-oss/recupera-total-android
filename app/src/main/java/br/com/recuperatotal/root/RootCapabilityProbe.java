package br.com.recuperatotal.root;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.concurrent.TimeUnit;

/**
 * Diagnóstico não destrutivo: verifica se um gerenciador ROOT concede uid=0.
 * Só deve ser chamado após ação explícita do usuário na tela de consentimento.
 * Não desbloqueia bootloader, não instala root e não altera partições.
 */
public final class RootCapabilityProbe {
    public static final class Result {
        public final boolean available;
        public final String details;
        Result(boolean a,String d){available=a;details=d;}
    }
    public Result checkAfterUserApproval(boolean approved) {
        if(!approved) return new Result(false,"Verificação cancelada: autorização não concedida nesta tela.");
        Process process=null;
        try {
            process=new ProcessBuilder("su","-c","id").redirectErrorStream(true).start();
            boolean finished=process.waitFor(8, TimeUnit.SECONDS);
            if(!finished){process.destroyForcibly();return new Result(false,"Tempo esgotado aguardando resposta do gerenciador ROOT.");}
            StringBuilder output=new StringBuilder();
            try(BufferedReader reader=new BufferedReader(new InputStreamReader(process.getInputStream()))){
                String line;while((line=reader.readLine())!=null)output.append(line).append('\n');
            }
            boolean root=process.exitValue()==0 && output.toString().contains("uid=0");
            return new Result(root,root?"Acesso ROOT confirmado (uid=0). Nenhuma partição foi modificada.": "ROOT não confirmado. Saída: "+output.toString().trim());
        } catch(Exception e) {
            if(process!=null)process.destroyForcibly();
            return new Result(false,"Não foi possível consultar su: "+e.getClass().getSimpleName());
        }
    }
}
