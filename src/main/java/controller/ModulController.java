package controller;

import java.awt.Desktop;
import java.io.File;
import java.net.URI;
import javax.swing.DefaultListModel;
import javax.swing.JOptionPane;
import dao.ModulDAO;
import model.ModulModel;
import model.SesiLogin;
import view.DashboardSiswaView;

public class ModulController {

    private DashboardSiswaView view;

    public ModulController(DashboardSiswaView view) {
        this.view = view;
        initController();
    }

    private void initController() {
        view.getComboxMapel().addActionListener(e -> refreshListBab());
        view.getListBab().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) tampilkanDetailMateri();
        });
    }

    private void refreshListBab() {
        String mapelTerpilih = (String) view.getComboxMapel().getSelectedItem();
        DefaultListModel<String> listModel = new DefaultListModel<>();

        if (mapelTerpilih == null || mapelTerpilih.contains("--")) {
            view.getListBab().setModel(listModel);
            return;
        }

        String paketSiswaLive = SesiLogin.TINGKAT_AKTIF;

        // Ganti: ModulModel.DATABASE_MODUL → ModulDAO.getByPaket()
        for (ModulModel modul : ModulDAO.getByPaket(paketSiswaLive)) {
            if (modul.getMapel().equalsIgnoreCase(mapelTerpilih)) {
                listModel.addElement(modul.getNamaModul());
            }
        }
        view.getListBab().setModel(listModel);
    }

    private void tampilkanDetailMateri() {
        String babTerpilih = view.getListBab().getSelectedValue();
        if (babTerpilih == null) return;

        // Cari dari DB
        ModulModel data = null;
        for (ModulModel modul : ModulDAO.getByPaket(SesiLogin.TINGKAT_AKTIF)) {
            if (modul.getNamaModul().equals(babTerpilih)) {
                data = modul;
                break;
            }
        }

        if (data == null) return;

        view.getPanelPratinjau().removeAll();
        view.getPanelPratinjau().setLayout(new java.awt.BorderLayout(15, 15));

        javax.swing.JPanel panelInfoAtas = new javax.swing.JPanel(new java.awt.GridLayout(3, 1, 5, 5));
        panelInfoAtas.add(new javax.swing.JLabel("📖 " + data.getNamaModul()));
        panelInfoAtas.add(new javax.swing.JLabel("📌 Tipe: " + data.getTipeSumber()));
        panelInfoAtas.add(new javax.swing.JLabel("📅 Rilis: " + data.getTanggalRilis()));

        javax.swing.JTextArea txtIsi = new javax.swing.JTextArea(data.getDeskripsi());
        txtIsi.setEditable(false);
        txtIsi.setLineWrap(true);
        javax.swing.JScrollPane scrollMateri = new javax.swing.JScrollPane(txtIsi);

        javax.swing.JPanel panelTombol = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));
        final String target = data.getLinkMateri();

        if (data.getTipeSumber().contains("Link")) {
            javax.swing.JButton btnBuka = new javax.swing.JButton("🌐 Buka Link Materi");
            btnBuka.addActionListener(evt -> {
                try { Desktop.getDesktop().browse(new URI(target)); }
                catch (Exception e) { JOptionPane.showMessageDialog(view, "Link gagal dibuka!"); }
            });
            panelTombol.add(btnBuka);
        } else {
            javax.swing.JButton btnBuka = new javax.swing.JButton("📄 Buka Berkas");
            javax.swing.JButton btnDownload = new javax.swing.JButton("📥 Download");

            btnBuka.addActionListener(evt -> {
                try {
                    File file = new File(target);
                    if(file.exists()) Desktop.getDesktop().open(file);
                    else JOptionPane.showMessageDialog(view, "File tidak ditemukan di: " + target);
                } catch (Exception e) { JOptionPane.showMessageDialog(view, "Gagal membuka berkas!"); }
            });

            btnDownload.addActionListener(evt -> {
                try {
                    File fileAsal = new File(target);
                    if(!fileAsal.exists()) {
                        JOptionPane.showMessageDialog(view, "File asal tidak ditemukan!");
                        return;
                    }
                    javax.swing.JFileChooser chooser = new javax.swing.JFileChooser();
                    chooser.setSelectedFile(new File(fileAsal.getName()));
                    if(chooser.showSaveDialog(view) == javax.swing.JFileChooser.APPROVE_OPTION) {
                        java.nio.file.Files.copy(fileAsal.toPath(),
                                                  chooser.getSelectedFile().toPath(),
                                                  java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                        JOptionPane.showMessageDialog(view, "✅ Download Berhasil ke folder tujuan!");
                    }
                } catch (Exception e) { JOptionPane.showMessageDialog(view, "Gagal download!"); }
            });

            panelTombol.add(btnBuka);
            panelTombol.add(btnDownload);
        }

        view.getPanelPratinjau().add(panelInfoAtas, java.awt.BorderLayout.NORTH);
        view.getPanelPratinjau().add(scrollMateri, java.awt.BorderLayout.CENTER);
        view.getPanelPratinjau().add(panelTombol, java.awt.BorderLayout.SOUTH);
        view.getPanelPratinjau().revalidate();
        view.getPanelPratinjau().repaint();
    }
}