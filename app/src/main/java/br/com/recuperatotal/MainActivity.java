package br.com.recuperatotal;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.provider.DocumentsContract;
import android.database.Cursor;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.text.*;
import android.webkit.MimeTypeMap;
import java.io.*;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.*;
import br.com.recuperatotal.core.SignatureCatalog;

public class MainActivity extends Activity {
  static final int SRC=1, DST=2, CSV=3, LIMIT=12000;
  int destinationAction=0; // 0=exportação fiel, 1=cópia reconstruída com extensão identificada
  String activeCategory="TODOS";
  String sourceLabel="Nenhuma origem selecionada";
  boolean scanRequestedAfterSource=false;
  ProgressBar scanProgress;
  LinearLayout root, results;
  TextView status, summary, sourceInfo;
  EditText filter;
  Uri source, destination, report;
  final ArrayList<Item> items=new ArrayList<>();
  final Set<Integer> checked=new HashSet<>();
  final ExecutorService io=Executors.newSingleThreadExecutor();

  static class Item {
    Uri uri; String name,mime,type,extCheck,size,date,hash="";
    Item(Uri u,String n,String m,String t,String e,String s,String d){uri=u;name=n;mime=m;type=t;extCheck=e;size=s;date=d;}
  }

  public void onCreate(Bundle b){super.onCreate(b);ui();}
  int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
  TextView label(String s,int z,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(z);t.setTextColor(0xff20352e);if(bold)t.setTypeface(null,1);return t;}
  void ui(){
    ScrollView sc=new ScrollView(this);
    root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(18),dp(18),dp(18),dp(28));root.setBackgroundColor(0xfff3f7f5);sc.addView(root);
    LinearLayout header=new LinearLayout(this);header.setOrientation(1);header.setPadding(dp(18),dp(20),dp(18),dp(18));header.setBackgroundColor(0xff123f35);
    TextView title=new TextView(this);title.setText("RECUPERA TOTAL");title.setTextSize(25);title.setTypeface(null,1);title.setTextColor(0xffffffff);title.setGravity(Gravity.CENTER);header.addView(title);
    TextView sub=new TextView(this);sub.setText("CENTRAL DE RECUPERAÇÃO E ANÁLISE");sub.setTextSize(11);sub.setTextColor(0xffd8eee5);sub.setGravity(Gravity.CENTER);sub.setPadding(0,dp(5),0,0);header.addView(sub);
    root.addView(header);
    LinearLayout sourcePanel=new LinearLayout(this);sourcePanel.setOrientation(1);sourcePanel.setPadding(dp(13),dp(11),dp(13),dp(11));sourcePanel.setBackgroundColor(0xffe2eee8);
    TextView sourceTitle=label("ORIGEM DA ANÁLISE",11,true);sourceTitle.setTextColor(0xff17644e);sourcePanel.addView(sourceTitle);
    sourceInfo=label(sourceLabel,12,false);sourceInfo.setPadding(0,dp(4),0,dp(7));sourcePanel.addView(sourceInfo);
    Button sourceButton=new Button(this);sourceButton.setText("Escolher pasta / cartão SD");sourceButton.setAllCaps(false);sourceButton.setOnClickListener(v->pick(SRC));sourcePanel.addView(sourceButton);
    root.addView(sourcePanel);
    TextView welcome=label("Restaure extensões alteradas e nomes modificados",21,true);welcome.setPadding(0,dp(22),0,dp(4));root.addView(welcome);
    TextView helper=label("Escolha uma categoria. Depois selecione a origem, analise os resultados e marque o que deseja visualizar ou salvar.",13,false);helper.setTextColor(0xff52665e);helper.setPadding(0,0,0,dp(14));root.addView(helper);
    categoryCard("♫","RECUPERAR ÁUDIOS","Músicas, gravações, mensagens de voz e áudios compatíveis","AUDIOS",0xffe7f2ff);
    categoryCard("▣","RECUPERAR FOTOS","Fotos, vídeos, imagens, miniaturas e formatos reconhecidos","FOTOS",0xfffff0dc);
    categoryCard("▤","RECUPERAR MENSAGENS","Arquivos de conversas, exportações, anexos e backups acessíveis","MENSAGENS",0xffeee8ff);
    categoryCard("⌕","ARQUIVOS ALTERADOS ANTES DE SEREM DELETADOS","Investigar extensões incompatíveis, nomes e vestígios disponíveis","ALTERADOS",0xffe3f3eb);
    info("COMO USAR","1. Toque na categoria.  2. Escolha uma pasta ou cartão SD.  3. Inicie a análise.  4. Selecione os resultados.  5. Visualize, compartilhe ou salve em outra pasta.");
    section("FERRAMENTAS E RESULTADOS");
    button("Analisar todos os tipos de arquivos",v->{activeCategory="TODOS";if(source==null)pick(SRC);else scan();});
    button("Abrir catálogo completo de resultados",v->{activeCategory="TODOS";showCatalog();});
    button("Analisar backup ZIP / exportação (somente leitura)",v->startActivity(new Intent(this,BackupArchiveActivity.class)));
    button("Carving de imagem forense (JPEG / PNG / PDF)",v->startActivity(new Intent(this,CarvingActivity.class)));
    button("Módulo ROOT opcional — verificar acesso",v->startActivity(new Intent(this,RootAccessActivity.class)));
    section("ARQUIVOS ENCONTRADOS");
    summary=label("Nenhuma análise realizada.",14,true);root.addView(summary);
    filter=new EditText(this);filter.setSingleLine(true);filter.setHint("Buscar por nome, formato ou MIME");root.addView(filter);
    filter.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int z,int f){}public void onTextChanged(CharSequence s,int a,int b,int n){render();}public void afterTextChanged(Editable e){}});
    button("Marcar / desmarcar resultados visíveis",v->toggle());
    button("Visualizar arquivo selecionado",v->previewSelected());
    button("Compartilhar arquivos selecionados",v->shareSelected());
    results=new LinearLayout(this);results.setOrientation(1);root.addView(results);
    section("AÇÕES COM OS SELECIONADOS");
    button("Salvar cópias em uma pasta escolhida",v->{destinationAction=0;pick(DST);});
    button("Corrigir extensões e reconstruir cópias dos arquivos selecionados",v->chooseReconstructionDestination());
    button("Calcular integridade SHA-256",v->hashes());
    button("Exportar relatório CSV",v->pick(CSV));
    scanProgress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);scanProgress.setIndeterminate(true);scanProgress.setVisibility(View.GONE);root.addView(scanProgress);
    status=label("Pronto. Escolha uma categoria para começar.",13,false);status.setPadding(0,dp(12),0,dp(12));root.addView(status);
    section("PRIVACIDADE E LIMITAÇÕES");
    info("Análise local","O aplicativo trabalha com os arquivos e pastas que você autorizar. Os originais não são alterados.");
    info("Mensagens e WhatsApp","É possível analisar exportações, mídias, backups e pastas acessíveis. O Android não libera automaticamente bancos privados ou backups criptografados.");
    info("Arquivos excluídos","A busca por arquivos acessíveis não equivale à recuperação física de dados apagados. TRIM, criptografia e sobrescrita podem impedir a recuperação.");
    info("Nomes e extensões antigas","O aplicativo compara a assinatura interna com a extensão atual em todos os formatos reconhecidos. A reconstrução cria uma cópia com a extensão recomendada, preservando o original. A extensão histórica exata e o nome antigo só podem ser confirmados por metadados, registros ou backup.");
    info("ROOT opcional","A verificação não instala ROOT nem desbloqueia o aparelho. Nenhuma operação destrutiva será executada sem autorização específica.");
    setContentView(sc);
  }
  void categoryCard(String symbol,String heading,String detail,String category,int tint){
    LinearLayout card=new LinearLayout(this);card.setOrientation(1);card.setPadding(dp(15),dp(13),dp(15),dp(13));card.setBackgroundColor(tint);
    LinearLayout top=new LinearLayout(this);top.setOrientation(0);top.setGravity(Gravity.CENTER_VERTICAL);
    TextView ico=label(symbol,27,true);ico.setTextColor(0xff17644e);ico.setGravity(Gravity.CENTER);LinearLayout.LayoutParams ip=new LinearLayout.LayoutParams(dp(48),dp(48));top.addView(ico,ip);
    TextView name=label(heading,15,true);name.setTextColor(0xff173e33);name.setPadding(dp(10),0,0,0);top.addView(name,new LinearLayout.LayoutParams(0,-2,1));card.addView(top);
    TextView desc=label(detail,12,false);desc.setTextColor(0xff53665e);desc.setPadding(0,dp(7),0,dp(5));card.addView(desc);
    TextView action=label("TOQUE PARA COMEÇAR  →",11,true);action.setTextColor(0xff12614c);card.addView(action);
    card.setOnClickListener(v->{activeCategory=category;if(filter!=null)filter.setText("");scanRequestedAfterSource=true;if(source==null){status.setText("Escolha a pasta ou cartão SD para analisar "+heading.toLowerCase(Locale.ROOT)+".");pick(SRC);}else scan();});
    LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(10);root.addView(card,lp);
  }
  void showCatalog(){if(items.isEmpty()){toast("Faça uma análise primeiro.");return;}render();summary.setText("Catálogo completo: "+items.size()+" arquivos.");}
  void section(String s){TextView t=label(s,14,true);t.setTextColor(0xff12614c);t.setPadding(0,dp(18),0,dp(7));root.addView(t);}
  void info(String h,String b){LinearLayout p=new LinearLayout(this);p.setOrientation(1);p.setPadding(dp(12),dp(10),dp(12),dp(10));p.setBackgroundColor(0xffe4eee9);TextView a=label(h,14,true),c=label(b,12,false);c.setPadding(0,dp(4),0,0);p.addView(a);p.addView(c);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(7);root.addView(p,lp);}
  void button(String s,View.OnClickListener l){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setOnClickListener(l);root.addView(b);}
  void pick(int request){Intent i=new Intent(request==CSV?Intent.ACTION_CREATE_DOCUMENT:Intent.ACTION_OPEN_DOCUMENT_TREE);if(request==CSV){i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("text/csv");i.putExtra(Intent.EXTRA_TITLE,"recupera-total-relatorio.csv");}else{i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_WRITE_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);}startActivityForResult(i,request);}
  protected void onActivityResult(int req,int res,Intent data){super.onActivityResult(req,res,data);if(res!=RESULT_OK||data==null||data.getData()==null)return;Uri u=data.getData();try{getContentResolver().takePersistableUriPermission(u,data.getFlags()&(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_WRITE_URI_PERMISSION));}catch(Exception ignored){}if(req==SRC){source=u;sourceLabel="Pasta ou cartão SD selecionado";if(sourceInfo!=null)sourceInfo.setText(sourceLabel);if(scanRequestedAfterSource){scanRequestedAfterSource=false;scan();}else status.setText("Origem selecionada. Toque em uma categoria para iniciar.");}else if(req==DST){destination=u;if(destinationAction==1)reconstructSelected();else export();}else if(req==CSV){report=u;writeCsv();}}
  void scan(){if(source==null){scanRequestedAfterSource=true;pick(SRC);return;}items.clear();checked.clear();render();if(scanProgress!=null)scanProgress.setVisibility(View.VISIBLE);status.setText("Analisando arquivos acessíveis…");io.execute(()->{try{Uri rootDoc=DocumentsContract.buildDocumentUriUsingTree(source,DocumentsContract.getTreeDocumentId(source));walk(rootDoc,0);runOnUiThread(()->{if(scanProgress!=null)scanProgress.setVisibility(View.GONE);status.setText("Análise concluída. Confira os resultados e a origem de cada item.");render();});}catch(Exception e){runOnUiThread(()->{if(scanProgress!=null)scanProgress.setVisibility(View.GONE);status.setText("Erro na análise: "+e.getMessage());});}});}
  void walk(Uri parent,int depth)throws Exception{if(depth>18||items.size()>=LIMIT)return;Uri children=DocumentsContract.buildChildDocumentsUriUsingTree(source,DocumentsContract.getDocumentId(parent));String[] cols={DocumentsContract.Document.COLUMN_DOCUMENT_ID,DocumentsContract.Document.COLUMN_DISPLAY_NAME,DocumentsContract.Document.COLUMN_MIME_TYPE,DocumentsContract.Document.COLUMN_SIZE,DocumentsContract.Document.COLUMN_LAST_MODIFIED};try(Cursor c=getContentResolver().query(children,cols,null,null,null)){if(c==null)return;while(c.moveToNext()&&items.size()<LIMIT){String id=c.getString(0),name=c.getString(1),mime=c.getString(2);long bytes=c.isNull(3)?-1:c.getLong(3),time=c.isNull(4)?0:c.getLong(4);Uri u=DocumentsContract.buildDocumentUriUsingTree(source,id);if(DocumentsContract.Document.MIME_TYPE_DIR.equals(mime)){walk(u,depth+1);}else{String n=name==null?"sem_nome":name;String type=magic(u,mime);String ext=extensionCheck(n,type);String sz=bytes<0?"n/d":android.text.format.Formatter.formatFileSize(this,bytes);String dt=time<=0?"n/d":new SimpleDateFormat("yyyy-MM-dd HH:mm",Locale.getDefault()).format(new Date(time));items.add(new Item(u,n,mime,type,ext,sz,dt));}}}}
  String magic(Uri u,String fallback){
    byte[] data=new byte[8192];int n=0;
    try(InputStream in=getContentResolver().openInputStream(u)){if(in!=null){while(n<data.length){int k=in.read(data,n,data.length-n);if(k<0)break;if(k==0)break;n+=k;}}}catch(Exception ignored){}
    byte[] sample=Arrays.copyOf(data,n);
    SignatureCatalog.Detection d=SignatureCatalog.detect(sample,u==null?"":u.getLastPathSegment());
    if(!"UNKNOWN".equals(d.format))return d.format;
    return fallback==null?"Desconhecido":fallback;
  }
  boolean ascii(byte[] b,int p,String s){if(p<0||b.length<p+s.length())return false;for(int i=0;i<s.length();i++)if(b[p+i]!=(byte)s.charAt(i))return false;return true;}
  String extensionCheck(String name,String type){
    String ext=extensionFromType(type);
    if(ext.isEmpty())return "Não identificada — requer análise adicional";
    String current=name!=null&&name.contains(".")?name.substring(name.lastIndexOf('.')+1).toLowerCase(Locale.ROOT):"";
    if(current.equals(ext)||(type.equals("JPEG")&&current.equals("jpeg"))||(type.equals("TIFF")&&current.equals("tiff"))||(type.equals("MIDI")&&current.equals("midi"))||(type.equals("ISO-BMFF/MP4")&&(current.equals("mov")||current.equals("m4v")||current.equals("3gp")||current.equals("heic")||current.equals("heif"))))
      return "Extensão compatível";
    return "ATENÇÃO: formato "+type+" — extensão recomendada ."+ext+(current.isEmpty()?" (sem extensão)":" (atual: ."+current+")");
  }
  boolean visible(Item x){
    String q=filter==null?"":filter.getText().toString().trim().toLowerCase(Locale.ROOT);
    boolean text=q.isEmpty()||x.name.toLowerCase(Locale.ROOT).contains(q)||x.type.toLowerCase(Locale.ROOT).contains(q)||(x.mime!=null&&x.mime.toLowerCase(Locale.ROOT).contains(q));
    if(!text)return false;
    String t=x.type.toLowerCase(Locale.ROOT),m=x.mime==null?"":x.mime.toLowerCase(Locale.ROOT),n=x.name.toLowerCase(Locale.ROOT);
    if(activeCategory.equals("AUDIOS"))return t.contains("audio")||t.equals("mp3")||t.equals("ogg")||t.equals("opus")||t.equals("wav")||t.equals("m4a")||m.startsWith("audio/");
    if(activeCategory.equals("FOTOS"))return t.equals("jpeg")||t.equals("png")||t.equals("gif")||t.equals("webp")||t.equals("heif/heic")||t.equals("bmp")||t.equals("tiff")||t.equals("iso-bmff/mp4")||t.equals("quicktime")||t.equals("3gp")||t.equals("avi")||m.startsWith("image/")||m.startsWith("video/");
    if(activeCategory.equals("MENSAGENS"))return n.contains("whatsapp")||n.contains("msgstore")||n.contains("chat")||n.contains("backup")||m.startsWith("text/")||m.contains("sqlite")||t.equals("sqlite")||n.endsWith(".crypt")||n.endsWith(".txt");
    if(activeCategory.equals("ALTERADOS"))return x.extCheck.startsWith("ATENÇÃO")||!n.contains(".");
    return true;
  }
  void render(){if(results==null)return;results.removeAllViews();int shown=0;for(int i=0;i<items.size();i++){final int k=i;Item x=items.get(i);if(!visible(x))continue;shown++;CheckBox cb=new CheckBox(this);String d=x.type+" • "+x.size+"\n"+x.extCheck+"\nMIME: "+x.mime+" • "+x.date+(x.hash.isEmpty()?"":"\nSHA-256: "+x.hash);cb.setText(x.name+"\n"+d);cb.setTextSize(12);cb.setChecked(checked.contains(i));cb.setOnCheckedChangeListener((v,on)->{if(on)checked.add(k);else checked.remove(k);summary.setText(items.size()+" arquivos • "+checked.size()+" selecionados");});results.addView(cb);}if(shown==0&&!items.isEmpty())results.addView(label("Nenhum resultado para o filtro.",12,false));summary.setText(items.size()+" arquivos catalogados • "+checked.size()+" selecionados • "+shown+" visíveis");}
  void toggle(){boolean all=true;for(int i=0;i<items.size();i++)if(visible(items.get(i))&&!checked.contains(i)){all=false;break;}for(int i=0;i<items.size();i++)if(visible(items.get(i))){if(all)checked.remove(i);else checked.add(i);}render();}
  void hashes(){if(checked.isEmpty()){toast("Marque os arquivos primeiro.");return;}status.setText("Calculando SHA-256…");io.execute(()->{int ok=0;for(int i:new ArrayList<>(checked)){try{MessageDigest md=MessageDigest.getInstance("SHA-256");try(InputStream in=getContentResolver().openInputStream(items.get(i).uri)){byte[] b=new byte[32768];int n;while((n=in.read(b))!=-1)md.update(b,0,n);}StringBuilder s=new StringBuilder();for(byte b:md.digest())s.append(String.format(Locale.US,"%02x",b&255));items.get(i).hash=s.toString();ok++;}catch(Exception ignored){}}final int done=ok;runOnUiThread(()->{status.setText("SHA-256 calculado em "+done+" arquivo(s).");render();});});}
  void chooseReconstructionDestination(){if(checked.isEmpty()){toast("Marque os arquivos que deseja reconstruir.");return;}destinationAction=1;pick(DST);}
  void previewSelected(){if(checked.size()!=1){toast("Selecione exatamente um arquivo para visualizar.");return;}int index=checked.iterator().next();Item x=items.get(index);String mime=x.mime;if(mime==null||mime.equals("application/octet-stream"))mime=guessMime(x.name);if(mime==null||mime.equals("application/octet-stream"))mime=mimeFromType(x.type);try{Intent view=new Intent(Intent.ACTION_VIEW);view.setDataAndType(x.uri,mime);view.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);startActivity(Intent.createChooser(view,"Abrir arquivo com"));}catch(Exception e){toast("Não há aplicativo compatível para abrir este formato. Você ainda pode compartilhar ou salvar o arquivo.");}}
  void shareSelected(){if(checked.isEmpty()){toast("Marque pelo menos um arquivo.");return;}try{ArrayList<Uri> uris=new ArrayList<>();android.content.ClipData clip=null;for(int index:new ArrayList<>(checked)){Uri u=items.get(index).uri;uris.add(u);if(clip==null)clip=android.content.ClipData.newUri(getContentResolver(),items.get(index).name,u);else clip.addItem(new android.content.ClipData.Item(u));}Intent send=new Intent(Intent.ACTION_SEND_MULTIPLE);send.setType("*/*");send.putParcelableArrayListExtra(Intent.EXTRA_STREAM,uris);send.setClipData(clip);send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);startActivity(Intent.createChooser(send,"Compartilhar arquivos selecionados"));}catch(Exception e){toast("Não foi possível abrir o compartilhamento: "+e.getMessage());}}
  String mimeFromType(String type){
    if(type.equals("JPEG"))return "image/jpeg";if(type.equals("PNG"))return "image/png";if(type.equals("GIF"))return "image/gif";if(type.equals("WEBP"))return "image/webp";if(type.equals("BMP"))return "image/bmp";if(type.equals("TIFF"))return "image/tiff";if(type.equals("HEIF/HEIC"))return "image/heic";
    if(type.equals("PDF"))return "application/pdf";if(type.equals("MP3"))return "audio/mpeg";if(type.equals("OGG"))return "audio/ogg";if(type.equals("WAV"))return "audio/wav";if(type.equals("FLAC"))return "audio/flac";if(type.equals("OPUS"))return "audio/opus";if(type.equals("AAC"))return "audio/aac";if(type.equals("AMR"))return "audio/amr";if(type.equals("MIDI"))return "audio/midi";
    if(type.equals("MP4/MOV")||type.equals("ISO-BMFF/MP4")||type.equals("QuickTime")||type.equals("3GP"))return "video/mp4";if(type.equals("AVI"))return "video/x-msvideo";
    if(type.equals("ZIP"))return "application/zip";if(type.equals("RAR"))return "application/vnd.rar";if(type.equals("7-Zip"))return "application/x-7z-compressed";if(type.equals("GZIP"))return "application/gzip";if(type.equals("BZIP2"))return "application/x-bzip2";if(type.equals("XZ"))return "application/x-xz";if(type.equals("TAR"))return "application/x-tar";
    if(type.equals("SQLite"))return "application/vnd.sqlite3";if(type.equals("RTF"))return "application/rtf";if(type.equals("Photoshop"))return "image/vnd.adobe.photoshop";
    return "application/octet-stream";
  }
  String extensionFromType(String type){
    if(type.equals("JPEG"))return "jpg";if(type.equals("PNG"))return "png";if(type.equals("GIF"))return "gif";if(type.equals("WEBP"))return "webp";if(type.equals("BMP"))return "bmp";if(type.equals("TIFF"))return "tif";if(type.equals("HEIF/HEIC"))return "heic";
    if(type.equals("MP4/MOV")||type.equals("ISO-BMFF/MP4"))return "mp4";if(type.equals("QuickTime"))return "mov";if(type.equals("3GP"))return "3gp";if(type.equals("AVI"))return "avi";
    if(type.equals("PDF"))return "pdf";if(type.equals("MP3"))return "mp3";if(type.equals("OGG"))return "ogg";if(type.equals("WAV"))return "wav";if(type.equals("FLAC"))return "flac";if(type.equals("OPUS"))return "opus";if(type.equals("AAC"))return "aac";if(type.equals("AMR"))return "amr";if(type.equals("MIDI"))return "mid";
    if(type.equals("ZIP"))return "zip";if(type.equals("RAR"))return "rar";if(type.equals("7-Zip"))return "7z";if(type.equals("GZIP"))return "gz";if(type.equals("BZIP2"))return "bz2";if(type.equals("XZ"))return "xz";if(type.equals("TAR"))return "tar";
    if(type.equals("SQLite"))return "db";if(type.equals("RTF"))return "rtf";if(type.equals("Photoshop"))return "psd";if(type.equals("OLE Compound"))return "ole";if(type.equals("Windows executable"))return "exe";if(type.equals("ELF"))return "elf";
    return "";
  }
  void reconstructSelected(){if(destination==null){toast("Escolha uma pasta de destino.");return;}if(checked.isEmpty()){toast("Marque os arquivos primeiro.");return;}status.setText("Criando cópias reconstruídas e validando assinaturas…");io.execute(()->{int ok=0,unknown=0,fail=0;for(int i:new ArrayList<>(checked)){try{Item x=items.get(i);String ext=extensionFromType(x.type);if(ext.isEmpty()){unknown++;continue;}String original=x.name;int dot=original.lastIndexOf('.');String base=dot>0?original.substring(0,dot):original;String outputName=safe(base)+"_RECONSTRUIDO."+ext;Uri parent=DocumentsContract.buildDocumentUriUsingTree(destination,DocumentsContract.getTreeDocumentId(destination));Uri out=DocumentsContract.createDocument(getContentResolver(),parent,mimeFromType(x.type),outputName);if(out==null)throw new IOException("Não foi possível criar "+outputName);try(InputStream in=getContentResolver().openInputStream(x.uri);OutputStream os=getContentResolver().openOutputStream(out)){if(in==null||os==null)throw new IOException("Sem acesso");byte[] b=new byte[32768];int n;while((n=in.read(b))!=-1)os.write(b,0,n);}ok++;}catch(Exception e){fail++;}}final int a=ok,b=unknown,z=fail;runOnUiThread(()->status.setText("Cópias reconstruídas: "+a+" • formato não identificado: "+b+" • falhas: "+z+". Atenção: são cópias de arquivos acessíveis com extensão sugerida pela assinatura; não são recuperação de conteúdo apagado."));});}
  void export(){if(checked.isEmpty()){toast("Selecione arquivos antes de exportar.");return;}status.setText("Exportando cópias…");io.execute(()->{int ok=0,fail=0;for(int i:new ArrayList<>(checked)){try{Item x=items.get(i);Uri parent=DocumentsContract.buildDocumentUriUsingTree(destination,DocumentsContract.getTreeDocumentId(destination));String mime=x.mime==null||x.mime.equals("application/octet-stream")?guessMime(x.name):x.mime;Uri out=DocumentsContract.createDocument(getContentResolver(),parent,mime,safe(x.name));if(out==null)throw new IOException("Não foi possível criar");try(InputStream in=getContentResolver().openInputStream(x.uri);OutputStream os=getContentResolver().openOutputStream(out)){if(in==null||os==null)throw new IOException("Sem acesso");byte[] b=new byte[32768];int n;while((n=in.read(b))!=-1)os.write(b,0,n);}ok++;}catch(Exception e){fail++;}}final int a=ok,z=fail;runOnUiThread(()->status.setText("Cópias exportadas: "+a+" • falhas: "+z+". Originais preservados."));});}
  String guessMime(String n){String e=n.contains(".")?n.substring(n.lastIndexOf('.')+1).toLowerCase(Locale.ROOT):"";String m=MimeTypeMap.getSingleton().getMimeTypeFromExtension(e);return m==null?"application/octet-stream":m;}
  String safe(String n){return n.replaceAll("[\\\\/:*?\"<>|]","_");}
  void writeCsv(){io.execute(()->{try(OutputStream os=getContentResolver().openOutputStream(report);OutputStreamWriter w=new OutputStreamWriter(os,"UTF-8")){w.write("nome,tipo_detectado,extensao,mime,tamanho,data_modificacao,sha256\n");for(Item x:items)w.write(csv(x.name)+","+csv(x.type)+","+csv(x.extCheck)+","+csv(x.mime)+","+csv(x.size)+","+csv(x.date)+","+csv(x.hash)+"\n");runOnUiThread(()->status.setText("Relatório CSV salvo."));}catch(Exception e){runOnUiThread(()->status.setText("Falha ao salvar CSV: "+e.getMessage()));}});}
  String csv(String s){return "\""+(s==null?"":s.replace("\"","\"\""))+"\"";}
  void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
  protected void onDestroy(){super.onDestroy();io.shutdownNow();}
}