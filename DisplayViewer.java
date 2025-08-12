package br.uf.photoframe.viewer;

import br.uf.photoframe.common.FileData;
import br.uf.photoframe.common.GaleriaRemote;

import javax.swing.*;
import java.awt.*;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Timer;
import java.util.TimerTask;

/**
 * Apresenta slideshow em tela cheia, buscando imagens a cada 5 segundos.
 */
public class DisplayViewer extends JFrame {

    private JLabel label;
    private GaleriaRemote server;
    private String lastId = null; // último arquivo exibido

    public DisplayViewer() {
        super("PhotoFrame — Display");
        setUndecorated(false);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        label = new JLabel();
        label.setHorizontalAlignment(JLabel.CENTER);
        getContentPane().add(label);

        connectRMI();
        startTimer();
    }

    private void connectRMI() {
        try {
            Registry reg = LocateRegistry.getRegistry("localhost");
            server = (GaleriaRemote) reg.lookup("Galeria");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Não foi possível conectar ao servidor: " + e.getMessage());
            server = null;
        }
    }

    private void startTimer() {
        Timer t = new Timer(true);
        t.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                SwingUtilities.invokeLater(() -> fetchAndShow());
            }
        }, 0, 5000); // 5 segundos
    }

    private void fetchAndShow() {
        if (server == null) return;
        try {
            FileData fd = server.getNextDisplayFile(lastId);
            if (fd == null) return; // nada a mostrar

            // verifica integridade MD5 localmente: calcula md5 de fd.data e compara com fd.meta.md5
            String md5 = calcMD5(fd.data);
            if (!md5.equals(fd.meta.md5)) {
                System.err.println("[DISPLAY] Falha de integridade para " + fd.meta.fileName);
                return;
            }

            // converte bytes para ImageIcon e redimensiona mantendo proporção
            ImageIcon ic = new ImageIcon(fd.data);
            Image img = ic.getImage();

            int w = getContentPane().getWidth();
            int h = getContentPane().getHeight();

            // calcula escala mantendo proporção
            double rw = (double) w / img.getWidth(null);
            double rh = (double) h / img.getHeight(null);
            double r = Math.min(rw, rh);

            int nw = (int) (img.getWidth(null) * r);
            int nh = (int) (img.getHeight(null) * r);

            Image scaled = img.getScaledInstance(nw, nh, Image.SCALE_SMOOTH);
            label.setIcon(new ImageIcon(scaled));

            // atualiza lastId para o id atual
            lastId = fd.meta.id;

        } catch (Exception e) {
            e.printStackTrace();
            // tenta reconectar caso de RemoteException
            connectRMI();
        }
    }

    private String calcMD5(byte[] data) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(data);
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            return "";
        }
    }

    public static void main(String[] args) {
        try {
        // Inicia o servidor em processo separado
        ProcessBuilder pb = new ProcessBuilder(
            "java", "-cp", "target/classes", "br.uf.photoframe.server.ServerMain"
        );
        pb.inheritIO(); // mostra logs do servidor no mesmo console
        pb.start();

        // Aguarda 2 segundos para o servidor iniciar
        Thread.sleep(2000);

    } catch (Exception e) {
        e.printStackTrace();
    }

    // Inicia o viewer na thread principal da Swing
    SwingUtilities.invokeLater(() -> {
        DisplayViewer v = new DisplayViewer();
        v.setVisible(true);
    });
    }
}