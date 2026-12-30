package br.com.recuperatotal;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.widget.*;
import java.io.InputStream;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import br.com.recuperatotal.backups.BackupArchiveInspector;

/** Inventário somente leitura de arquivos ZIP e exports compatíveis. */
public class BackupArchiveActivity extends Activity {
  private static final int PICK=71;
  private TextView status,listing;
  private final ExecutorService worker=Executors.newSingleThreadExecutor();

  @Override public void onCreate(Bundle b){
    super.onCreate(b);
    ScrollView sc=new ScrollView(this);
    LinearLayout root=new LinearLayout(this);
    root.setOrientation(1);root.setPadding(24,24,24,32);root.setBackgroundColor(0xfff3f7f5);sc.addView(root);
    TextView title=new TextView(this);title.setText("ANALISAR BACKUPS E ARQUIVOS ZIP");title.setTextSize(21);title.setTypeface(null,1);title.setTextColor(0xff123f35);root.addView(title);
    TextView note=new TextView(this);
    note.setText("Selecione um ZIP, exportação ou backup que você tenha autorização para analisar. O RECUPERA TOTAL lista nomes, pastas e tamanhos sem extrair, alterar ou enviar o conteúdo. Por segurança, a leitura é limitada a 8 MB por entrada e 64 MB por arquivo ZIP.");
    note.setTextSize(14);note.setTextColor(0xff40564d);note.setPadding(0,12,0,16);root.addView(note);
    Button choose=new Button(this);choose.setText("Selecionar arquivo ZIP / backup");choose.setAllCaps(false);choose.setOnClickListener(v->pick());root.addView(choose);
    status=new TextView(this);status.setText("Aguardando arquivo.");status.setTextSize(14);status.setPadding(0,16,0,12);root.addView(status);
    listing=new TextView(this);listing.setTextSize(12);listing.setTextColor(0xff20352e);root.addView(listing);
    setContentView(sc);
  }

  private void pick(){
    Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);
    i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("*/*");
    i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
    startActivityForResult(i,PICK);
  }

  @Override protected void onActivityResult(int req,int res,Intent data){
    super.onActivityResult(req,res,data);
    if(req!=PICK||res!=RESULT_OK||data==null||data.getData()==null)return;
    Uri uri=data.getData();
    try{getContentResolver().takePersistableUriPermission(uri,data.getFlags()&Intent.FLAG_GRANT_READ_URI_PERMISSION);}catch(Exception ignored){}
    status.setText("Analisando índice com limites de segurança…");listing.setText("");
    worker.execute(()->{
      try(InputStream in=getContentResolver().openInputStream(uri)){
        if(in==null)throw new IllegalStateException("Não foi possível abrir o arquivo.");
        List<BackupArchiveInspector.EntryInfo> entries=new BackupArchiveInspector().inspectZip(in,10000);
        StringBuilder out=new StringBuilder();long total=0;int files=0,dirs=0;boolean limited=false;
        for(BackupArchiveInspector.EntryInfo e:entries){
          if(e.directory)dirs++;else files++;
          if(e.declaredSize>0)total+=e.declaredSize;
          if(e.scanLimited)limited=true;
          String name=e.path.replace("\n"," ").replace("\r"," ");
          out.append(e.directory?"📁 ":"📄 ").append(name).append("  •  ")
             .append(e.declaredSize<0?"tamanho não informado":android.text.format.Formatter.formatFileSize(this,e.declaredSize))
             .append("\n");
          if(e.scanLimited)out.append("   Limite de leitura atingido nesta entrada. Demais entradas não foram processadas.\n");
        }
        final String text=out.toString();final int count=entries.size(),f=files,d=dirs;
        final long bytes=total;final boolean capped=limited;
        runOnUiThread(()->{
          String message="Inventário: "+count+" entradas • "+f+" arquivos • "+d+" pastas • tamanho declarado: "+android.text.format.Formatter.formatFileSize(this,bytes);
          if(capped)message+=" • leitura interrompida pelo limite de segurança";
          else if(count>=10000)message+=" • limite de 10.000 entradas atingido";
          status.setText(message);
          listing.setText(text.isEmpty()?"Nenhuma entrada ZIP reconhecida. O arquivo pode não ser ZIP ou estar protegido/criptografado.":text);
        });
      }catch(Exception e){runOnUiThread(()->status.setText("Não foi possível ler como ZIP: "+e.getMessage()));}
    });
  }

  @Override protected void onDestroy(){super.onDestroy();worker.shutdownNow();}
}
