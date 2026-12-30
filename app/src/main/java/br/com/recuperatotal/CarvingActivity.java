package br.com.recuperatotal;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.provider.DocumentsContract;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import br.com.recuperatotal.core.CarvingEngine;

/** Carving inicial somente em arquivo/imagem que o usuário selecionou manualmente. */
public class CarvingActivity extends Activity {
    private static final int PICK_SOURCE=41, PICK_DESTINATION=42;
    private static final long MAX_SCAN=512L*1024L*1024L;
    private Uri source, destination;
    private TextView status;
    private final ExecutorService worker=Executors.newSingleThreadExecutor();

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setPadding(32,32,32,32);
        root.setBackgroundColor(0xfff2f6f4);
        TextView title=new TextView(this);title.setText("CARVING FORENSE");title.setTextSize(23);title.setGravity(Gravity.CENTER);root.addView(title);
        TextView note=new TextView(this);note.setText("Analisa uma imagem/arquivo selecionado por você. Não acessa diretamente os setores físicos do celular. Limite inicial: 512 MB. Formatos nesta etapa: JPEG, PNG e PDF.");note.setTextSize(14);note.setPadding(0,20,0,20);root.addView(note);
        addButton(root,"1. Selecionar imagem/arquivo de origem",v->pickSource());
        addButton(root,"2. Escolher pasta de destino",v->pickDestination());
        addButton(root,"3. Iniciar carving",v->startScan());
        status=new TextView(this);status.setText("Aguardando seleção de origem e destino.");status.setTextSize(14);status.setPadding(0,24,0,0);root.addView(status);
        ScrollView scroll=new ScrollView(this);scroll.addView(root);setContentView(scroll);
    }
    private void addButton(LinearLayout root,String text,android.view.View.OnClickListener listener){Button b=new Button(this);b.setText(text);b.setAllCaps(false);b.setOnClickListener(listener);root.addView(b);}
    private void pickSource(){Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("*/*");i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);startActivityForResult(i,PICK_SOURCE);}
    private void pickDestination(){Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_WRITE_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);startActivityForResult(i,PICK_DESTINATION);}
    @Override protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(result!=RESULT_OK||data==null||data.getData()==null)return;Uri u=data.getData();try{getContentResolver().takePersistableUriPermission(u,data.getFlags()&(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_WRITE_URI_PERMISSION));}catch(Exception ignored){}if(request==PICK_SOURCE){source=u;status.setText("Origem selecionada. Escolha o destino.");}else if(request==PICK_DESTINATION){destination=u;status.setText("Destino selecionado. Pronto para iniciar.");}}
    private void startScan(){
        if(source==null||destination==null){toast("Selecione a origem e o destino primeiro.");return;}
        status.setText("Carving em andamento. Mantenha o aplicativo aberto…");
        worker.execute(()->{
            try(InputStream in=getContentResolver().openInputStream(source)){
                if(in==null)throw new IllegalStateException("Não foi possível abrir a origem.");
                final int[] sequence={0};
                CarvingEngine.Summary result=CarvingEngine.scan(in,MAX_SCAN,100,32*1024*1024,candidate->{
                    String name=String.format(Locale.US,"RECUPERADO_%05d_OFFSET_%d.%s",++sequence[0],candidate.offset,candidate.extension);
                    Uri folder=DocumentsContract.buildDocumentUriUsingTree(destination,DocumentsContract.getTreeDocumentId(destination));
                    Uri out=DocumentsContract.createDocument(getContentResolver(),folder,"application/octet-stream",name);
                    if(out==null)throw new java.io.IOException("Não foi possível criar "+name);
                    try(OutputStream stream=getContentResolver().openOutputStream(out)){
                        if(stream==null)throw new java.io.IOException("Destino sem permissão de escrita.");
                        stream.write(candidate.bytes);stream.flush();
                    }
                });
                runOnUiThread(()->status.setText("Concluído. Bytes analisados: "+result.bytesScanned+" • candidatos salvos: "+result.candidates+(result.scanLimitReached?" • limite de 512 MB atingido":"")+". Valide cada arquivo antes de usar: carving não garante integridade."));
            }catch(Exception e){runOnUiThread(()->status.setText("Falha: "+e.getMessage()));}
        });
    }
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
    @Override protected void onDestroy(){super.onDestroy();worker.shutdownNow();}
}
