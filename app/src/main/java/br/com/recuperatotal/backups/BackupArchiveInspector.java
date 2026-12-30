package br.com.recuperatotal.backups;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/** Inventário ZIP somente leitura com limites contra arquivos compactados abusivos. */
public final class BackupArchiveInspector {
    public static final long MAX_ENTRY_BYTES = 8L * 1024L * 1024L;
    public static final long MAX_TOTAL_BYTES = 64L * 1024L * 1024L;

    public static final class EntryInfo {
        public final String path;
        public final long declaredSize;
        public final boolean directory;
        public final long inspectedBytes;
        public final boolean scanLimited;

        EntryInfo(String path, long declaredSize, boolean directory, long inspectedBytes, boolean scanLimited) {
            this.path = path;
            this.declaredSize = declaredSize;
            this.directory = directory;
            this.inspectedBytes = inspectedBytes;
            this.scanLimited = scanLimited;
        }
    }

    public List<EntryInfo> inspectZip(InputStream input, int maxEntries) throws IOException {
        if (input == null) throw new IllegalArgumentException("entrada ausente");
        if (maxEntries < 1) throw new IllegalArgumentException("limite inválido");

        List<EntryInfo> out = new ArrayList<>();
        byte[] buffer = new byte[8192];
        long totalRead = 0;
        try (ZipInputStream zip = new ZipInputStream(input)) {
            ZipEntry entry;
            while (out.size() < maxEntries && (entry = zip.getNextEntry()) != null) {
                long entryRead = 0;
                boolean limited = false;
                if (!entry.isDirectory()) {
                    while (true) {
                        long entryRemaining = MAX_ENTRY_BYTES - entryRead;
                        long totalRemaining = MAX_TOTAL_BYTES - totalRead;
                        if (entryRemaining <= 0 || totalRemaining <= 0) {
                            limited = true;
                            break;
                        }
                        int allowed = (int) Math.min(buffer.length, Math.min(entryRemaining, totalRemaining));
                        int n = zip.read(buffer, 0, allowed);
                        if (n < 0) break;
                        if (n == 0) continue;
                        entryRead += n;
                        totalRead += n;
                    }
                }
                String name = entry.getName() == null ? "" : entry.getName();
                out.add(new EntryInfo(name, entry.getSize(), entry.isDirectory(), entryRead, limited));
                // Não avançar para a próxima entrada quando o limite for atingido:
                // getNextEntry/closeEntry poderia descompactar o restante sem controle.
                if (limited) break;
            }
        }
        return Collections.unmodifiableList(out);
    }
}
