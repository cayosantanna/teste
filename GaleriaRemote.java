package br.uf.photoframe.common;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

/**
 * Interface remota exposta via RMI.
 * Métodos remotos devem declarar RemoteException.
 */
public interface GaleriaRemote extends Remote {

    /**
     * Envia um arquivo ao servidor.
     * @param data bytes do arquivo (imagem)
     * @param fileName nome original do arquivo (ex: foto.jpg)
     * @param uploader identificador simples do usuário (ex: "Camila")
     * @return meta do arquivo salvo (id) ou null em falha
     * @throws RemoteException em caso de erro de comunicação
     */
    FileMeta uploadFile(byte[] data, String fileName, String uploader) throws RemoteException;

    /**
     * Retorna a lista de metadados dos arquivos disponíveis no servidor.
     * @return lista ordenada por tempo (mais recente primeiro)
     * @throws RemoteException em caso de erro de comunicação
     */
    List<FileMeta> getFileList() throws RemoteException;

    /**
     * Retorna os bytes do próximo arquivo para exibição no slideshow.
     * Para simplicidade, o servidor recebe o id do último arquivo mostrado e devolve o próximo.
     * @param lastId id do arquivo que foi mostrado por último (pode ser null)
     * @return FileData contendo bytes + metadados ou null se não houver arquivos
     * @throws RemoteException em caso de erro de comunicação
     */
    FileData getNextDisplayFile(String lastId) throws RemoteException;

}