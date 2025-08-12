package br.uf.photoframe.client;

import br.uf.photoframe.common.FileMeta;
import br.uf.photoframe.common.GaleriaRemote;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.nio.file.Files;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * Cliente Swing para selecionar e enviar imagens ao servidor via RMI.
 */
public class GaleriaClient extends JFrame {

    private JTextField tfSelected;
    private JLabel preview;
    private File selectedFile;
    private GaleriaRemote server;

    public GaleriaClient() {
        super("Galeria — Cliente de Upload");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(500, 400);
        setLocationRelativeTo(null);

        initRMI();
        initUI();
    }

    private void initRMI() {
        try {
            Registry registry = LocateRegistry.getRegistry("localhost");
            server = (GaleriaRemote) registry.lookup("Galeria");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Não conectou ao servidor: " + e.getMessage());
        }
    }

    private void initUI() {
        JPanel p = new JPanel(new BorderLayout(8,8));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tfSelected = new JTextField(25);
        tfSelected.setEditable(false);
        JButton btnSelect = new JButton("Selecionar Arquivo");
        JButton btnSend = new JButton("Enviar");

        btnSelect.addActionListener(e -> onSelect());
        btnSend.addActionListener(e -> onSend());

        top.add(tfSelected);
        top.add(btnSelect);
        top.add(btnSend);

        preview = new JLabel();
        preview.setHorizontalAlignment(JLabel.CENTER);
        preview.setPreferredSize(new Dimension(400, 250));

        p.add(top, BorderLayout.NORTH);
        p.add(new JScrollPane(preview), BorderLayout.CENTER);

        add(p);
    }

    private void onSelect() {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new FileNameExtensionFilter("Imagens", "jpg", "jpeg", "png", "gif"));
        int res = fc.showOpenDialog(this);
        if (res == JFileChooser.APPROVE_OPTION) {
            selectedFile = fc.getSelectedFile();
            tfSelected.setText(selectedFile.getName());
            // pré-visualização simples
            ImageIcon ic = new ImageIcon(selectedFile.getAbsolutePath());
            Image img = ic.getImage().getScaledInstance(preview.getWidth(), preview.getHeight(), Image.SCALE_SMOOTH);
            preview.setIcon(new ImageIcon(img));
        }
    }

    private void onSend() {
        if (selectedFile == null) {
            JOptionPane.showMessageDialog(this, "Selecione um arquivo antes de enviar.");
            return;
        }
        if (server == null) {
            JOptionPane.showMessageDialog(this, "Servidor não conectado.");
            return;
        }

        try {
            byte[] bytes = Files.readAllBytes(selectedFile.toPath());
            // chamada remota dentro de try-catch
            FileMeta meta = server.uploadFile(bytes, selectedFile.getName(), System.getProperty("user.name"));
            if (meta != null) {
                JOptionPane.showMessageDialog(this, "Upload bem-sucedido! id=" + meta.id);
            } else {
                JOptionPane.showMessageDialog(this, "Falha no upload.");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Erro ao enviar: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        // opcional: tenta aplicar LookAndFeel Nimbus
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            new GaleriaClient().setVisible(true);
        });
    }
}