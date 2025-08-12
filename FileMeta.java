package br.uf.photoframe.common;

import java.io.Serializable;
import java.time.Instant;

/**
 * Metadados leves para identificar imagens no servidor.
 */
public class FileMeta implements Serializable {
    private static final long serialVersionUID = 1L;

    public final String id;       // id único (por ex: timestamp + random)
    public final String fileName; // nome original
    public final String path;     // caminho relativo no servidor
    public final String md5;      // hash MD5 do arquivo salvo
    public final Instant ts;      // timestamp de upload
    public final String uploader; // quem enviou

    public FileMeta(String id, String fileName, String path, String md5, Instant ts, String uploader) {
        this.id = id;
        this.fileName = fileName;
        this.path = path;
        this.md5 = md5;
        this.ts = ts;
        this.uploader = uploader;
    }
}
