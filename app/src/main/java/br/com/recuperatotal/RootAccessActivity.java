package br.com.recuperatotal;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import br.com.recuperatotal.root.RootCapabilityProbe;

/** Tela de consentimento específico e diagnóstico ROOT não destrutivo. */
public class RootAccessActivity extends Activity {
    private TextView result;
    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        LinearLayout layout=new LinearLayout(this);layout.setOrientation(1);layout.setPadding(28,32,28,28);
        layout.setBackgroundColor(0xfff2f6f4);
        TextView title=new TextView(this);title.setText("MÓDULO ROOT OPCIONAL");title.setTextSize(23);title.setGravity(Gravity.CENTER);layout.addView(title);
        TextView explanation=new TextView(this);
        explanation.setText("Este módulo apenas verifica se o aparelho já possui ROOT e se o gerenciador concede acesso.\n\nEle NÃO faz root, NÃO desbloqueia bootloader, NÃO instala binários, NÃO altera partições e NÃO recupera dados por si só.\n\nAcesso ROOT não garante recuperação de arquivos apagados: criptografia, TRIM e sobrescrita continuam sendo limitações.");
        explanation.setTextSize(15);explanation.setPadding(0,24,0,24);layout.addView(explanation);
        Button check=new Button(this);check.setText("AUTORIZO AGORA: verificar acesso ROOT");check.setAllCaps(false);layout.addView(check);
        result=new TextView(this);result.setText("Nenhuma verificação executada.");result.setTextSize(14);result.setPadding(0,24,0,0);layout.addView(result);
        check.setOnClickListener(v->{check.setEnabled(false);result.setText("Aguardando resposta do gerenciador ROOT…");new Thread(()->{
            RootCapabilityProbe.Result r=new RootCapabilityProbe().checkAfterUserApproval(true);
            runOnUiThread(()->{result.setText(r.details);check.setEnabled(true);});
        }).start();});
        setContentView(layout);
    }
}
