package br.uf.photoframe.server;

import br.uf.photoframe.common.FileData;
import br.uf.photoframe.common.FileMeta;
import br.uf.photoframe.common.GaleriaRemote;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Implementação do serviço RMI.
 * Mantém um índice em memória (lista de FileMeta) para servir clientes rapidamente.
 */
public class GaleriaServer implements GaleriaRemote {

    // índice em memória: id -> FileMeta (thread-safe)
    private final ConcurrentMap<String, FileMeta> index = new ConcurrentHashMap<>();
    private final List<FileMeta> ordered = Collections.synchronizedList(new ArrayList<>());
    private final FileManager fileManager;

    public GaleriaServer(String baseDir) throws Exception {
        this.fileManager = new FileManager(baseDir);
    }

    /**
     * Upload do arquivo. synchronized para proteger seção crítica que atualiza índice e lista.
     */
    @Override
    public synchronized FileMeta uploadFile(byte[] data, String fileName, String uploader) throws RemoteException {
        try {
            // salva no disco e obtém metadados
            FileMeta meta = fileManager.saveFile(data, fileName, uploader);

            // registra no índice
            index.put(meta.id, meta);
            ordered.add(meta);

            // ordena por timestamp decrescente (mais recente primeiro)
            ordered.sort(Comparator.comparing((FileMeta m) -> m.ts).reversed());

            System.out.println("[SERVER] Upload recebido: " + meta.fileName + " por " + uploader + " id=" + meta.id);
            return meta;
        } catch (Exception e) {
            e.printStackTrace();
            throw new RemoteException("Erro ao salvar arquivo: " + e.getMessage());
        }
    }

    @Override
    public List<FileMeta> getFileList() throws RemoteException {
        // retornamos uma cópia para evitar exposição da lista interna
        synchronized (ordered) {
            return new ArrayList<>(ordered);
        }
    }

    @Override
    public FileData getNextDisplayFile(String lastId) throws RemoteException {
        try {
            // encontra próximo após lastId; se lastId == null, retorna o primeiro (mais recente)
            synchronized (ordered) {
                if (ordered.isEmpty()) return null;
                if (lastId == null) {
                    FileMeta m = ordered.get(0);
                    byte[] bytes = fileManager.readBytes(m.path);
                    return new FileData(bytes, m);
                }

                for (int i = 0; i < ordered.size(); i++) {
                    if (ordered.get(i).id.equals(lastId)) {
                        int next = (i + 1) % ordered.size(); // loop circular
                        FileMeta m = ordered.get(next);
                        byte[] bytes = fileManager.readBytes(m.path);
                        return new FileData(bytes, m);
                    }
                }

                // se não encontrou lastId, retorna primeiro
                FileMeta m = ordered.get(0);
                byte[] bytes = fileManager.readBytes(m.path);
                return new FileData(bytes, m);
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new RemoteException("Erro ao obter arquivo: " + e.getMessage());
        }
    }

    // método de inicialização do servidor RMI
    public static void main(String[] args) throws Exception {
        String dir = "uploads"; // diretório base padrão
        if (args.length > 0) dir = args[0];

        GaleriaServer server = new GaleriaServer(dir);

        // exporta stub RMI
        GaleriaRemote stub = (GaleriaRemote) UnicastRemoteObject.exportObject(server, 0);

        // tenta criar o registry local se não existir
        try {
            Registry reg = LocateRegistry.getRegistry();
            reg.list(); // se não lançar, existe
        } catch (Exception e) {
            LocateRegistry.createRegistry(1099);
        }

        // registra o serviço com o nome "Galeria"
        Registry registry = LocateRegistry.getRegistry();
        registry.rebind("Galeria", stub);

        System.out.println("[SERVER] Galeria RMI registrada e pronta. BaseDir=" + dir);
    }
}