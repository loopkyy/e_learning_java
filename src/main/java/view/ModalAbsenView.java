package view;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import javax.swing.JOptionPane;

/**
 * Modal untuk konfirmasi absensi siswa.
 * [PBO: Inheritance] Class ini mewarisi javax.swing.JDialog.
 * [PBO: Encapsulation] Komponen GUI dan data diprivat, diakses via getter.
 * [PBO: Polymorphism] Perilaku berbeda berdasarkan status absensi (Belum Absen/Sudah Absen/ALFA).
 *
 * @author Rizky Riaadha Rismandana
 */
public class ModalAbsenView extends javax.swing.JDialog {

    // ATRIBUT - ENCAPSULATION
    private boolean suksesAbsen = false;
    private model.AbsensiModel dataGlobal;

    // KONSTRUKTOR DEFAULT
    public ModalAbsenView(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
    }

    // KONSTRUKTOR UTAMA - POLYMORPHISM (CONSTRUCTOR OVERLOADING)
    public ModalAbsenView(java.awt.Frame parent, boolean modal, model.AbsensiModel data) {
        super(parent, modal);
        initComponents();
        this.setLocationRelativeTo(parent);

        this.dataGlobal = data;

        lblJudul.setText("📝 Konfirmasi Kehadiran");
        lblSesi.setText(dataGlobal.getJamKe() + "  ·  " + dataGlobal.getMapel() + " (" + dataGlobal.getWaktuAkses() + ")");

        gayaModernAbsen(dataGlobal.getStatus());
    }

    // METHOD - STYLING & LOGIKA DINAMIS
    private void gayaModernAbsen(String status) {
        getContentPane().setBackground(java.awt.Color.WHITE);
        panelHeader.setBackground(java.awt.Color.WHITE);
        panelCenter.setBackground(java.awt.Color.WHITE);
        panelFooter.setBackground(java.awt.Color.WHITE);
        ((javax.swing.JPanel) getContentPane()).setBorder(javax.swing.BorderFactory.createEmptyBorder(25, 25, 25, 25));

        lblJudul.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 20));
        lblJudul.setForeground(java.awt.Color.decode("#0F172A"));
        lblSesi.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 13));
        lblSesi.setForeground(java.awt.Color.decode("#64748B"));
        lblPesan.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));
        lblPesan.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        // Hapus listener tombol lama agar tidak menumpuk
        for (java.awt.event.ActionListener al : btnAksi.getActionListeners()) {
            btnAksi.removeActionListener(al);
        }

        // Pindahkan btnAksi ke panelFooter
        panelCenter.remove(btnAksi);
        panelFooter.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 0, 10));
        panelFooter.add(btnAksi);
        btnAksi.setPreferredSize(new java.awt.Dimension(400, 45));
        btnAksi.setFocusPainted(false);

        // 1. KONDISI BELUM ABSEN → Tampilkan pilihan sesuai toleransi waktu
        if (status != null && status.equalsIgnoreCase("Belum Absen")) {
            updateStatusOptionsByTime();
        }
        // 2. KONDISI SUDAH ABSEN (HADIR / IZIN / SAKIT) → Terkunci
        else if (status != null && (status.equalsIgnoreCase("HADIR") || status.equalsIgnoreCase("IZIN") || status.equalsIgnoreCase("SAKIT"))) {
            lblPesan.setText("<html><center>✅ <b>Data Kehadiran Terkunci</b><br>Status kehadiran Anda (<b>" + status + "</b>) sudah tersimpan aman di server PKBM.</center></html>");
            lblPesan.setForeground(java.awt.Color.decode("#16A34A"));

            btnAksi.setText("OK, Keluar");
            btnAksi.setBackground(java.awt.Color.decode("#10B981"));
            btnAksi.setForeground(java.awt.Color.WHITE);
            btnAksi.setVisible(true);
            btnAksi.addActionListener(e -> dispose());
        }
        // 3. KONDISI ALFA / SESI DITUTUP
        else {
            lblPesan.setText("<html><center>❌ <b>Sesi Absensi Ditutup!</b><br>Status Anda tercatat sebagai <b>" + status + "</b>.</center></html>");
            lblPesan.setForeground(java.awt.Color.decode("#DC2626"));

            btnAksi.setText("Tutup Aplikasi Absen");
            btnAksi.setBackground(java.awt.Color.decode("#EF4444"));
            btnAksi.setForeground(java.awt.Color.WHITE);
            btnAksi.setVisible(true);
            btnAksi.addActionListener(e -> dispose());
        }

        panelCenter.revalidate();
        panelCenter.repaint();
        panelFooter.revalidate();
        panelFooter.repaint();
    }

    private void updateStatusOptionsByTime() {
        try {
            String[] jamSplit = dataGlobal.getJamKe().split("-");
            String jamMulaiStr = jamSplit[0].trim().replace(".", ":");
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("H:mm");
            LocalTime waktuMulai = LocalTime.parse(jamMulaiStr, fmt);
            LocalTime sekarang = LocalTime.now();

            long selisihMenit = java.time.Duration.between(waktuMulai, sekarang).toMinutes();

            // Jika sesi belum dimulai
            if (selisihMenit < 0) {
                lblPesan.setText("<html><center>⏳ <b>Sesi Belum Dimulai</b><br>Absensi baru dapat diisi mulai pukul <b>" + jamMulaiStr + " WIB</b>.</center></html>");
                lblPesan.setForeground(java.awt.Color.decode("#D97706"));
                btnAksi.setText("Tutup");
                btnAksi.setBackground(java.awt.Color.decode("#64748B"));
                btnAksi.setForeground(java.awt.Color.WHITE);
                btnAksi.setVisible(true);
                btnAksi.addActionListener(e -> dispose());
                return;
            }

            // Jika > 30 menit: otomatis ALFA dan kirim status ke controller
            if (selisihMenit > 30) {
                suksesAbsen = true;
                btnAksi.setText("ALFA");
                JOptionPane.showMessageDialog(this,
                        "❌ SESI ABSEN DITUTUP!\n\n"
                        + "Waktu absen sudah melebihi 30 menit (" + selisihMenit + " menit).\n"
                        + "Status Anda otomatis tercatat: ALFA",
                        "Batas Waktu Habis", JOptionPane.WARNING_MESSAGE);
                dispose();
                return;
            }

            // Sembunyikan tombol tunggal, tampilkan 3 tombol pilihan
            btnAksi.setVisible(false);

            javax.swing.JPanel panelPilihan = new javax.swing.JPanel(new java.awt.GridLayout(1, 3, 10, 10));
            panelPilihan.setBackground(java.awt.Color.WHITE);

            javax.swing.JButton btnHadir = new javax.swing.JButton("✅ HADIR");
            javax.swing.JButton btnIzin = new javax.swing.JButton("📝 IZIN");
            javax.swing.JButton btnSakit = new javax.swing.JButton("🤒 SAKIT");
            javax.swing.JButton btnAlfa = new javax.swing.JButton("❌ ALFA");

            btnHadir.setBackground(new java.awt.Color(16, 185, 129));
            btnHadir.setForeground(java.awt.Color.WHITE);
            btnIzin.setBackground(new java.awt.Color(245, 158, 11));
            btnIzin.setForeground(java.awt.Color.WHITE);
            btnSakit.setBackground(new java.awt.Color(139, 92, 246));
            btnSakit.setForeground(java.awt.Color.WHITE);
            btnAlfa.setBackground(new java.awt.Color(239, 68, 68));
            btnAlfa.setForeground(java.awt.Color.WHITE);

            if (selisihMenit <= 15) {
                // 0 - 15 menit: Hadir, Izin, Sakit
                panelPilihan.add(btnHadir);
                panelPilihan.add(btnIzin);
                panelPilihan.add(btnSakit);
                lblPesan.setText("<html><center>✅ <b>Sesi Aktif (0–15 menit)</b><br>Silakan pilih status kehadiran Anda hari ini.</center></html>");
            } else {
                // 16 - 30 menit: Izin, Sakit, Alfa
                panelPilihan.add(btnIzin);
                panelPilihan.add(btnSakit);
                panelPilihan.add(btnAlfa);
                lblPesan.setText("<html><center>⚠️ <b>Anda Terlambat (" + selisihMenit + " menit)</b><br>Pilihan HADIR sudah ditutup. Silakan pilih status yang tersedia.</center></html>");
                lblPesan.setForeground(java.awt.Color.decode("#D97706"));
            }

            btnHadir.addActionListener(e -> pilihStatus("HADIR"));
            btnIzin.addActionListener(e -> pilihStatus("IZIN"));
            btnSakit.addActionListener(e -> pilihStatus("SAKIT"));
            btnAlfa.addActionListener(e -> pilihStatus("ALFA"));

            panelCenter.add(panelPilihan, java.awt.BorderLayout.SOUTH);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void pilihStatus(String statusDipilih) {
        suksesAbsen = true;
        btnAksi.setText(statusDipilih);
        JOptionPane.showMessageDialog(this, "🎉 Berhasil menyimpan status: " + statusDipilih);
        dispose();
    }

    // GETTER METHODS - ENCAPSULATION
    public boolean isSuksesAbsen() {
        return suksesAbsen;
    }

    public javax.swing.JButton getBtnAksi() {
        return btnAksi;
    }

    public model.AbsensiModel getDataGlobal() {
        return dataGlobal;
    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        panelHeader = new javax.swing.JPanel();
        lblJudul = new javax.swing.JLabel();
        lblSesi = new javax.swing.JLabel();
        panelCenter = new javax.swing.JPanel();
        lblPesan = new javax.swing.JLabel();
        btnAksi = new javax.swing.JButton();
        panelFooter = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setMaximumSize(new java.awt.Dimension(500, 350));
        setMinimumSize(new java.awt.Dimension(500, 350));
        setModal(true);
        setResizable(false);

        panelHeader.setBackground(new java.awt.Color(255, 255, 255));
        panelHeader.setLayout(new java.awt.GridLayout(2, 1));

        lblJudul.setText("📝 Konfirmasi Kehadiran");
        panelHeader.add(lblJudul);

        lblSesi.setText("Sesi Pelajaran | Jam Masuk");
        panelHeader.add(lblSesi);

        getContentPane().add(panelHeader, java.awt.BorderLayout.PAGE_START);

        panelCenter.setBackground(new java.awt.Color(255, 255, 255));
        panelCenter.setLayout(new java.awt.BorderLayout());

        lblPesan.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblPesan.setText("Status absensi Anda akan muncul di sini");
        panelCenter.add(lblPesan, java.awt.BorderLayout.CENTER);

        btnAksi.setText("Kirim Absen");
        panelCenter.add(btnAksi, java.awt.BorderLayout.PAGE_END);

        getContentPane().add(panelCenter, java.awt.BorderLayout.CENTER);

        panelFooter.setBackground(new java.awt.Color(255, 255, 255));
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
            java.util.logging.Logger.getLogger(ModalAbsenView.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(ModalAbsenView.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(ModalAbsenView.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(ModalAbsenView.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                ModalAbsenView dialog = new ModalAbsenView(new javax.swing.JFrame(), true);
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
    public javax.swing.JButton btnAksi;
    public javax.swing.JLabel lblJudul;
    public javax.swing.JLabel lblPesan;
    public javax.swing.JLabel lblSesi;
    private javax.swing.JPanel panelCenter;
    private javax.swing.JPanel panelFooter;
    private javax.swing.JPanel panelHeader;
    // End of variables declaration//GEN-END:variables
}
