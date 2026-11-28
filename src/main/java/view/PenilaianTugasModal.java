package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import model.TugasModel;
import dao.TugasDAO;
import java.util.List;

public class PenilaianTugasModal extends javax.swing.JDialog {

    private java.util.List<TugasModel> daftarTugasAktif;
    private boolean updatingNilaiAkhir = false;   // flag anti-rekursif

    public PenilaianTugasModal(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        this.setLocationRelativeTo(parent);
        setupStyle();
    }

    private void setupStyle() {
        panelHeader.setBackground(java.awt.Color.decode("#1E3A8A"));
        jLabel1.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 15));
        jLabel1.setForeground(java.awt.Color.WHITE);
        panelFooter.setBackground(java.awt.Color.decode("#F8FAFC"));
        btnTutupModal.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 12));
        TablePenilaianMassal.setRowHeight(45);

        // ========== FIX: KUNCI KOLOM SELAIN NILAI ESSAY (INDEKS 6) ==========
        DefaultTableModel existingModel = (DefaultTableModel) TablePenilaianMassal.getModel();
        String[] columnNames = new String[existingModel.getColumnCount()];
        for (int i = 0; i < columnNames.length; i++) {
            columnNames[i] = existingModel.getColumnName(i);
        }

        TablePenilaianMassal.setModel(new DefaultTableModel(new Object[][]{}, columnNames) {
            @Override
            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return columnIndex == 6;
            }
        });
        TablePenilaianMassal.getModel().addTableModelListener(e -> {
            if (e.getColumn() != 6) return;   // hanya kolom Nilai Essay

            int row = e.getFirstRow();
            if (row < 0) return;

            DefaultTableModel dtm = (DefaultTableModel) TablePenilaianMassal.getModel();
            Object nilaiEssayObj = TablePenilaianMassal.getValueAt(row, 6);
            Object nilaiPGObj = TablePenilaianMassal.getValueAt(row, 5);

            try {
                int nilaiEssay = 0;
                if (nilaiEssayObj != null && !nilaiEssayObj.toString().trim().isEmpty()) {
                    nilaiEssay = Integer.parseInt(nilaiEssayObj.toString().trim());
                    if (nilaiEssay < 0 || nilaiEssay > 100) {
                        JOptionPane.showMessageDialog(this,
                                "Nilai Essay harus berada di antara 0 sampai 100!",
                                "Validasi Nilai", JOptionPane.WARNING_MESSAGE);
                        dtm.setValueAt("", row, 6);
                        return;
                    }
                }

                int nilaiPG = 0;
                if (nilaiPGObj != null && !nilaiPGObj.toString().trim().isEmpty()) {
                    nilaiPG = Integer.parseInt(nilaiPGObj.toString().trim());
                }

                int nilaiAkhir;
                if (nilaiPG > 0 && nilaiEssay > 0) {
                    nilaiAkhir = (int) Math.round((nilaiPG * 0.4) + (nilaiEssay * 0.6));
                } else if (nilaiEssay > 0) {
                    nilaiAkhir = nilaiEssay;
                } else if (nilaiPG > 0) {
                    nilaiAkhir = nilaiPG;
                } else {
                    nilaiAkhir = 0;
                }

                if (!updatingNilaiAkhir) {
                    updatingNilaiAkhir = true;
                    dtm.setValueAt((nilaiAkhir > 0) ? nilaiAkhir : "", row, 7);
                    updatingNilaiAkhir = false;
                }

                System.out.println("  Auto-hitung row " + row
                        + ": PG=" + nilaiPG + " Essay=" + nilaiEssay + " -> Akhir=" + nilaiAkhir);

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                        "Masukkan angka bulat yang valid untuk Nilai Essay!",
                        "Validasi Nilai", JOptionPane.WARNING_MESSAGE);
                dtm.setValueAt("", row, 6);
            }
        });
        // =====================================================================

        // Klik di kolom Aksi (4)
        TablePenilaianMassal.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int col = TablePenilaianMassal.getSelectedColumn();
                int row = TablePenilaianMassal.getSelectedRow();
                if (col == 4 && row != -1) {
                    String aksiVal = TablePenilaianMassal.getValueAt(row, 4).toString();
                    String namaSiswa = TablePenilaianMassal.getValueAt(row, 1).toString();

                    if (daftarTugasAktif == null) return;
                    for (TugasModel t : daftarTugasAktif) {
                        if (t.getNamaSiswa().equals(namaSiswa)) {
                            if (aksiVal.equals("👁️ Lihat")) {
                                String jawaban = t.getJawabanSiswa();
                                if (jawaban != null && !jawaban.isEmpty()) {
                                    if (jawaban.contains("ESSAY_")) {
                                        String[] parts = jawaban.split("\n");
                                        StringBuilder sb = new StringBuilder();
                                        for (String part : parts) {
                                            if (part.contains("ESSAY_")) {
                                                int idx = part.indexOf(":");
                                                if (idx != -1) {
                                                    sb.append(part.substring(idx + 1).trim()).append("\n\n");
                                                }
                                            } else {
                                                sb.append(part).append("\n\n");
                                            }
                                        }
                                        jawaban = sb.toString();
                                    }
                                    JTextArea textArea = new JTextArea(jawaban);
                                    textArea.setEditable(false);
                                    textArea.setLineWrap(true);
                                    textArea.setWrapStyleWord(true);
                                    JScrollPane scroll = new JScrollPane(textArea);
                                    scroll.setPreferredSize(new Dimension(500, 400));
                                    JOptionPane.showMessageDialog(PenilaianTugasModal.this,
                                            scroll, "Jawaban Essay - " + namaSiswa, JOptionPane.INFORMATION_MESSAGE);
                                }
                            } else if (aksiVal.equals("📂 Buka File")) {
                                try {
                                    String filePath = t.getFileJawaban();
                                    if (filePath != null && !filePath.equals("-")) {
                                        Desktop.getDesktop().open(new File(filePath));
                                    }
                                } catch (Exception ex) {
                                    JOptionPane.showMessageDialog(PenilaianTugasModal.this, "Gagal membuka file!");
                                }
                            }
                            break;
                        }
                    }
                }
            }
        });
    }

    public void isiTabel(java.util.List<TugasModel> daftarTugasSiswa) {
        this.daftarTugasAktif = daftarTugasSiswa;

        javax.swing.table.DefaultTableModel dtm = (javax.swing.table.DefaultTableModel) TablePenilaianMassal.getModel();
        dtm.setRowCount(0);

        int no = 1;
        for (TugasModel t : daftarTugasSiswa) {
            String jawaban = t.getJawabanSiswa();
            String jawabanTampil = "-";
            String aksi = "-";

            // Ambil nilai dari DB
            int nilaiPG = TugasDAO.getNilaiPG(t.getId(), t.getNamaSiswa());
            int nilaiEssay = TugasDAO.getNilaiEssay(t.getId(), t.getNamaSiswa());
            int nilaiAkhir = 0;
            try {
                nilaiAkhir = Integer.parseInt(t.getNilaiSiswa());
            } catch (Exception e) {
                nilaiAkhir = 0;
            }

            if (jawaban != null && jawaban.contains("ESSAY_")) {
                // ESSAY
                String[] lines = jawaban.split("\n");
                StringBuilder sb = new StringBuilder();
                for (String line : lines) {
                    if (line.contains("ESSAY_")) {
                        int idx = line.indexOf(":");
                        if (idx != -1) {
                            String jawabanPart = line.substring(idx + 1).trim();
                            if (!jawabanPart.isEmpty()) {
                                if (sb.length() > 0) sb.append("; ");
                                sb.append(jawabanPart);
                            }
                        }
                    }
                }
                jawabanTampil = sb.toString();
                if (jawabanTampil.isEmpty()) jawabanTampil = "[Lihat detail]";
                aksi = "👁️ Lihat";
            } else if (jawaban != null && jawaban.contains("PG_")) {
                // PG
                String[] lines = jawaban.split("\n");
                StringBuilder shortJawab = new StringBuilder();
                for (String line : lines) {
                    if (line.startsWith("PG_")) {
                        shortJawab.append(line.substring(line.indexOf(":") + 1).trim()).append(" ");
                    }
                }
                jawabanTampil = "Jawaban: " + shortJawab.toString().trim();
                aksi = "-";
            } else if (jawaban != null && !jawaban.isEmpty() && !jawaban.equals("null")) {
                jawabanTampil = "Sudah dijawab";
                aksi = "-";
            } else {
                jawabanTampil = "Belum menjawab";
                aksi = "-";
            }

            // Kolom: No, Nama, Status, Berkas, Aksi, NilaiPG, NilaiEssay, NilaiAkhir
            dtm.addRow(new Object[]{
                no++,
                t.getNamaSiswa(),
                t.getStatus(),
                jawabanTampil,
                aksi,
                (nilaiPG > 0) ? nilaiPG : "",         // Nilai PG (readonly)
                (nilaiEssay > 0) ? nilaiEssay : "",   // Nilai Essay (editable)
                (nilaiAkhir > 0) ? nilaiAkhir : ""    // Nilai Akhir (readonly, otomatis)
            });
        }
    }

    /** Simpan semua nilai essay + hitung nilai akhir */
    public void simpanNilai(java.util.List<TugasModel> daftarTugasSiswa) {
        // Pastikan sel yang sedang diketik berhenti editing agar nilai terakhir terbaca
        if (TablePenilaianMassal.isEditing()) {
            TablePenilaianMassal.getCellEditor().stopCellEditing();
        }

        javax.swing.table.DefaultTableModel dtm = (javax.swing.table.DefaultTableModel) TablePenilaianMassal.getModel();

        System.out.println("========== SIMPAN NILAI TUGAS ==========");

        int updated = 0;
        int gagal = 0;

        for (int i = 0; i < daftarTugasSiswa.size(); i++) {
            TugasModel t = daftarTugasSiswa.get(i);
            Object nilaiEssayObj = dtm.getValueAt(i, 6);

            if (nilaiEssayObj == null || nilaiEssayObj.toString().trim().isEmpty()) {
                continue;
            }

            try {
                int nilaiEssay = Integer.parseInt(nilaiEssayObj.toString().trim());
                if (nilaiEssay < 0 || nilaiEssay > 100) {
                    JOptionPane.showMessageDialog(this,
                            "Nilai essay untuk " + t.getNamaSiswa() + " harus 0-100!",
                            "Validasi Gagal", JOptionPane.WARNING_MESSAGE);
                    gagal++;
                    continue;
                }

                int nilaiPG = TugasDAO.getNilaiPG(t.getId(), t.getNamaSiswa());

                int nilaiAkhir;
                if (nilaiPG > 0) {
                    nilaiAkhir = (int) Math.round((nilaiPG * 0.4) + (nilaiEssay * 0.6));
                } else {
                    nilaiAkhir = nilaiEssay;
                }

                TugasDAO.simpanNilaiEssay(t.getId(), t.getNamaSiswa(), nilaiEssay);
                TugasDAO.simpanJawabanSiswa(t.getId(), t.getNamaSiswa(),
                        t.getStatus(), t.getFileJawaban(), t.getJawabanSiswa(), String.valueOf(nilaiAkhir));

                t.setNilaiEssay(nilaiEssay);
                t.setNilaiSiswa(String.valueOf(nilaiAkhir));

                dtm.setValueAt(nilaiEssay, i, 6);
                dtm.setValueAt(nilaiAkhir, i, 7);

                System.out.println("  ✅ " + t.getNamaSiswa() + ": PG=" + nilaiPG
                        + " Essay=" + nilaiEssay + " -> Final=" + nilaiAkhir);
                updated++;

            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                        "Nilai essay untuk " + t.getNamaSiswa() + " harus angka!",
                        "Validasi Gagal", JOptionPane.WARNING_MESSAGE);
                gagal++;
            }
        }

        System.out.println("Total: berhasil=" + updated + ", gagal=" + gagal);

        if (updated > 0) {
            JOptionPane.showMessageDialog(this,
                    "✅ Berhasil menyimpan " + updated + " nilai!"
                    + (gagal > 0 ? "\n⚠️ " + gagal + " gagal" : ""),
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    public javax.swing.JLabel getLblJudulTugas() { return jLabel1; }
    public javax.swing.JTable getTablePenilaianMassal() { return TablePenilaianMassal; }
    public javax.swing.JButton getBtnTutupModal() { return btnTutupModal; }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        panelHeader = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        TablePenilaianMassal = new javax.swing.JTable();
        panelFooter = new javax.swing.JPanel();
        btnTutupModal = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setModal(true);
        setResizable(false);

        panelHeader.setPreferredSize(new java.awt.Dimension(800, 40));

        jLabel1.setText("PERIKSA JAWABAN SISWA");

        javax.swing.GroupLayout panelHeaderLayout = new javax.swing.GroupLayout(panelHeader);
        panelHeader.setLayout(panelHeaderLayout);
        panelHeaderLayout.setHorizontalGroup(
            panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelHeaderLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addContainerGap(652, Short.MAX_VALUE))
        );
        panelHeaderLayout.setVerticalGroup(
            panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelHeaderLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addContainerGap(18, Short.MAX_VALUE))
        );

        getContentPane().add(panelHeader, java.awt.BorderLayout.PAGE_START);

        TablePenilaianMassal.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "No", "Nama Siswa", "Status", "Berkas Jawaban", "Aksi", "Nilai PG", "Nilai Essay", "Nilai Akhir"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, true, true, true
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(TablePenilaianMassal);

        getContentPane().add(jScrollPane1, java.awt.BorderLayout.CENTER);

        panelFooter.setPreferredSize(new java.awt.Dimension(800, 50));

        btnTutupModal.setText("Selesai");

        javax.swing.GroupLayout panelFooterLayout = new javax.swing.GroupLayout(panelFooter);
        panelFooter.setLayout(panelFooterLayout);
        panelFooterLayout.setHorizontalGroup(
            panelFooterLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelFooterLayout.createSequentialGroup()
                .addContainerGap(722, Short.MAX_VALUE)
                .addComponent(btnTutupModal)
                .addContainerGap())
        );
        panelFooterLayout.setVerticalGroup(
            panelFooterLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelFooterLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(btnTutupModal)
                .addContainerGap(14, Short.MAX_VALUE))
        );

        getContentPane().add(panelFooter, java.awt.BorderLayout.PAGE_END);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/Guruial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(PenilaianTugasModal.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(PenilaianTugasModal.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(PenilaianTugasModal.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(PenilaianTugasModal.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                PenilaianTugasModal dialog = new PenilaianTugasModal(new javax.swing.JFrame(), true);
                dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override
                    public void windowClosing(java.awt.event.WindowEvent e) {
                        System.exit(0);
                    }
                });
                dialog.setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    public javax.swing.JTable TablePenilaianMassal;
    public javax.swing.JButton btnTutupModal;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JPanel panelFooter;
    private javax.swing.JPanel panelHeader;
    // End of variables declaration//GEN-END:variables
}