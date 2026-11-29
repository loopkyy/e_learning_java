package view;
import javax.swing.*;
import java.awt.*;
import dao.PengaturanDAO;
import model.DataAkademik;

public class DetailNilaiModal extends javax.swing.JDialog {

    private JButton btnTerbitkan;
    private String paketSiswa = "";

    public DetailNilaiModal(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        setupTombol();
        this.setLocationRelativeTo(parent);
    }

    public DetailNilaiModal(java.awt.Frame parent, boolean modal, String paketSiswa) {
        super(parent, modal);
        this.paketSiswa = paketSiswa != null ? paketSiswa : "";
        initComponents();
        setupTombol();
        this.setLocationRelativeTo(parent);
    }

    public void setPaketSiswa(String paket) {
        this.paketSiswa = paket != null ? paket : "";
    }

    private void perbaruiTampilanTombolTerbit() {
        if (btnTerbitkan == null) return;
        boolean sudahTerbit = PengaturanDAO.isRaporDiterbitkan();
        if (sudahTerbit) {
            btnTerbitkan.setText("🔒 Batalkan Terbit Raport");
            btnTerbitkan.setBackground(new Color(220, 38, 38));
            btnTerbitkan.setForeground(Color.WHITE);
        } else {
            btnTerbitkan.setText("🚀 Terbitkan Raport");
            btnTerbitkan.setBackground(new Color(16, 185, 129));
            btnTerbitkan.setForeground(Color.WHITE);
        }
    }

    private String deteksiPaketDariTabel() {
        if (paketSiswa != null && !paketSiswa.trim().isEmpty()) {
            return paketSiswa.trim();
        }
        // Deteksi otomatis berdasarkan mapel yang ada di tabel
        String[] mapelB = DataAkademik.getMapelByPaket("Paket B");
        String[] mapelC = DataAkademik.getMapelByPaket("Paket C");
        int cocokB = 0, cocokC = 0;

        for (int i = 0; i < jTable1.getRowCount(); i++) {
            Object val = jTable1.getValueAt(i, 0);
            if (val == null) continue;
            String m = val.toString().trim();
            for (String b : mapelB) {
                if (b.equalsIgnoreCase(m)) cocokB++;
            }
            for (String c : mapelC) {
                if (c.equalsIgnoreCase(m)) cocokC++;
            }
        }
        return (cocokC > cocokB) ? "Paket C" : "Paket B";
    }

    private void setupTombol() {
        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));

        btnTerbitkan = new JButton();
        perbaruiTampilanTombolTerbit();

        btnTerbitkan.addActionListener(e -> {
            // 1. Jika rapor SUDAH TERBIT -> tawarkan untuk membatalkan / set ke false
            if (PengaturanDAO.isRaporDiterbitkan()) {
                int batal = JOptionPane.showConfirmDialog(
                        this,
                        "Status raport saat ini SUDAH DITERBITKAN.\nApakah Anda ingin menarik kembali / membatalkan penerbitan raport?",
                        "Batalkan Penerbitan Raport",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE
                );
                if (batal == JOptionPane.YES_OPTION) {
                    PengaturanDAO.setRaporDiterbitkan(false);
                    DataAkademik.setRaportDiterbitkan(false);
                    perbaruiTampilanTombolTerbit();
                    JOptionPane.showMessageDialog(this,
                            "Status raport diubah menjadi BELUM DITERBITKAN.");
                }
                return;
            }

            // 2. Pastikan tabel UI tidak kosong
            if (jTable1.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this,
                        "⚠️ Tidak ada data nilai untuk diterbitkan!",
                        "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // 3. Cek kelengkapan mata pelajaran berdasarkan paket
            String paketAktif = deteksiPaketDariTabel();
            String[] mapelWajib = DataAkademik.getMapelByPaket(paketAktif);

            java.util.Set<String> mapelSudahDinilai = new java.util.HashSet<>();
            for (int i = 0; i < jTable1.getRowCount(); i++) {
                Object objMapel = jTable1.getValueAt(i, 0);
                Object objNilai = jTable1.getValueAt(i, 1);
                if (objMapel != null && objNilai != null) {
                    String namaMapel = objMapel.toString().trim();
                    String strNilai = objNilai.toString().trim();
                    if (!namaMapel.isEmpty() && !strNilai.isEmpty() && !strNilai.equals("-") && !strNilai.equals("0") && !strNilai.equals("0.0")) {
                        mapelSudahDinilai.add(namaMapel.toLowerCase());
                    }
                }
            }

            java.util.List<String> sisaMapel = new java.util.ArrayList<>();
            for (String wajib : mapelWajib) {
                if (!mapelSudahDinilai.contains(wajib.toLowerCase())) {
                    sisaMapel.add("• " + wajib);
                }
            }

            // 4. Konfirmasi jika nilai mapel belum lengkap (bisa paksa terbit atau tidak)
            if (!sisaMapel.isEmpty()) {
                String daftarSisa = String.join("\n", sisaMapel);
                String pesan = String.format(
                        "⚠️ Data nilai raport belum lengkap (%d dari %d mata pelajaran %s terisi).\n\n"
                        + "Sisa mata pelajaran yang belum dinilai:\n%s\n\n"
                        + "Apakah Anda tetap ingin memaksa terbitkan raport sekarang?",
                        (mapelWajib.length - sisaMapel.size()),
                        mapelWajib.length,
                        paketAktif,
                        daftarSisa
                );

                Object[] opsi = {"Ya, Paksa Terbit", "Tidak"};
                int pilih = JOptionPane.showOptionDialog(
                        this,
                        pesan,
                        "Konfirmasi Paksa Terbit Raport",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE,
                        null,
                        opsi,
                        opsi[1]
                );

                if (pilih != JOptionPane.YES_OPTION) {
                    return;
                }
            } else {
                int konfirmasiPublish = JOptionPane.showConfirmDialog(
                        this,
                        "Semua nilai mata pelajaran sudah lengkap.\nYakin ingin menerbitkan raport untuk semua siswa?",
                        "Konfirmasi Terbit Raport",
                        JOptionPane.YES_NO_OPTION
                );
                if (konfirmasiPublish != JOptionPane.YES_OPTION) {
                    return;
                }
            }

            // 5. Terbitkan raport
            PengaturanDAO.setRaporDiterbitkan(true);
            DataAkademik.setRaportDiterbitkan(true);
            perbaruiTampilanTombolTerbit();

            JOptionPane.showMessageDialog(this,
                    "✅ Raport berhasil diterbitkan!\nSiswa sekarang sudah dapat melihat dan mencetak rapornya.");
            dispose();
        });

        // Tombol Tutup
        jButton1.addActionListener(e -> dispose());

        panelTombol.add(btnTerbitkan);
        panelTombol.add(jButton1);

        getContentPane().remove(jButton1);
        getContentPane().add(panelTombol, BorderLayout.SOUTH);
    }

    public javax.swing.JTable getTableDetail() {
        return jTable1;
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jButton1 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setMaximumSize(new java.awt.Dimension(400, 450));
        setMinimumSize(new java.awt.Dimension(400, 450));
        setModal(true);
        setResizable(false);

        jLabel1.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N
        jLabel1.setText("Rincian Nilai Siswa");
        getContentPane().add(jLabel1, java.awt.BorderLayout.PAGE_START);

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "Mata Pelajaran", "Nilai Akhir", "Predikat"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(jTable1);

        getContentPane().add(jScrollPane1, java.awt.BorderLayout.CENTER);

        jButton1.setText("Tutup");
        getContentPane().add(jButton1, java.awt.BorderLayout.PAGE_END);

        pack();
    }// </editor-fold>

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        // <editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(DetailNilaiModal.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(DetailNilaiModal.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(DetailNilaiModal.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(DetailNilaiModal.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        // </editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(() -> {
            DetailNilaiModal dialog = new DetailNilaiModal(new javax.swing.JFrame(), true);
            dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosing(java.awt.event.WindowEvent e) {
                    System.exit(0);
                }
            });
            dialog.setVisible(true);
        });
    }

    // Variables declaration - do not modify
    private javax.swing.JButton jButton1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    // End of variables declaration
}
