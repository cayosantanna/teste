package br.uf.photoframe.common;

import java.io.Serializable;

/**
 * Estrutura contendo os bytes do arquivo e os metadados para exibição.
 */
public class FileData implements Serializable {
    private static final long serialVersionUID = 1L;

    public final byte[] data;    // bytes da imagem
    public final FileMeta meta;  // metadados associados

    public FileData(byte[] data, FileMeta meta) {
        this.data = data;
        this.meta = meta;
    }
}
