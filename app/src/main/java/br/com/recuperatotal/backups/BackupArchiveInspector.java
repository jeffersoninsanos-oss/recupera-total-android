package br.com.recuperatotal.backups;
import java.io.IOException;import java.io.InputStream;import java.util.ArrayList;import java.util.Collections;import java.util.List;import java.util.zip.ZipEntry;import java.util.zip.ZipInputStream;

/** Lista entradas de ZIP/exports sem extrair nem modificar o original. */
public final class BackupArchiveInspector {
    public static final class EntryInfo { public final String path; public final long declaredSize; public final boolean directory; EntryInfo(String p,long s,boolean d){path=p;declaredSize=s;directory=d;} }
    public List<EntryInfo> inspectZip(InputStream input,int maxEntries)throws IOException{
        if(input==null)throw new IllegalArgumentException("entrada ausente");if(maxEntries<1)throw new IllegalArgumentException("limite inválido");
        List<EntryInfo> out=new ArrayList<>();try(ZipInputStream zip=new ZipInputStream(input)){ZipEntry e;while((e=zip.getNextEntry())!=null&&out.size()<maxEntries){out.add(new EntryInfo(e.getName()==null?"":e.getName(),e.getSize(),e.isDirectory()));zip.closeEntry();}}
        return Collections.unmodifiableList(out);
    }
}
