package view;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.LocalTime;
import dao.SesiAbsensiDAO;

public class AbsenGuruModal extends javax.swing.JDialog {

    public AbsenGuruModal(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        gayaModernAbsenGuru();
    }

    private void gayaModernAbsenGuru() {
        getContentPane().setBackground(java.awt.Color.WHITE);
        panelHeader.setBackground(java.awt.Color.WHITE);
        panelUtama.setBackground(java.awt.Color.WHITE);
        panelFooter.setBackground(java.awt.Color.WHITE);

        ((javax.swing.JPanel)getContentPane()).setBorder(javax.swing.BorderFactory.createEmptyBorder(15, 15, 15, 15));

        jLabel1.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 15));
        jLabel1.setForeground(java.awt.Color.decode("#0F172A"));

        jLabel2.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 13));
        jLabel2.setForeground(java.awt.Color.decode("#475569"));

        jLabel3.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 13));
        jLabel3.setForeground(java.awt.Color.decode("#475569"));

        jLabel4.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 13));
        jLabel4.setForeground(java.awt.Color.decode("#475569"));

        txtWaktuOtomatis.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 13));
        txtWaktuOtomatis.setForeground(java.awt.Color.decode("#2563EB"));
        txtWaktuOtomatis.setEditable(false);

        cbxStatusGuru.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 13));

        btnSimpanAbsenGuru.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 14));
        btnSimpanAbsenGuru.setBackground(java.awt.Color.decode("#10B981"));
        btnSimpanAbsenGuru.setForeground(java.awt.Color.WHITE);
        btnSimpanAbsenGuru.setFocusPainted(false);

        panelFooter.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 0, 10));
        btnSimpanAbsenGuru.setPreferredSize(new java.awt.Dimension(350, 45));

        this.pack();
        this.setLocationRelativeTo(getOwner());
    }

    // ========== METHOD UPDATE STATUS BERDASARKAN WAKTU SESI ==========
    public void updateStatusOptions() {
        // FIX: cek sesi guru dari DB
        if (!SesiAbsensiDAO.isGuruAktif()) {
            javax.swing.DefaultComboBoxModel<String> model = new javax.swing.DefaultComboBoxModel<>();
            model.addElement("-- SESI BELUM DIBUKA --");
            cbxStatusGuru.setModel(model);
            cbxStatusGuru.setEnabled(false);
            btnSimpanAbsenGuru.setEnabled(false);
            txtWaktuOtomatis.setText("Sesi belum dibuka oleh Kepala PKBM");
            return;
        }

        try {
            // FIX: ambil jam sesi dari DB
            Object[] sesiGuru = SesiAbsensiDAO.getGuru();
            String jamMulaiStr = (String) sesiGuru[1];
            String jamSelesaiStr = (String) sesiGuru[2];

            if (jamMulaiStr == null || jamMulaiStr.isEmpty()
                    || jamSelesaiStr == null || jamSelesaiStr.isEmpty()) {
                javax.swing.DefaultComboBoxModel<String> model = new javax.swing.DefaultComboBoxModel<>();
                model.addElement("-- SESI BELUM DIBUKA --");
                cbxStatusGuru.setModel(model);
                cbxStatusGuru.setEnabled(false);
                btnSimpanAbsenGuru.setEnabled(false);
                return;
            }

            LocalTime now = LocalTime.now();
            LocalTime jamMulai = LocalTime.parse(jamMulaiStr);
            LocalTime jamSelesai = LocalTime.parse(jamSelesaiStr);

            txtWaktuOtomatis.setText(LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("dd-MM-yyyy | HH:mm:ss 'WIB'")));

            javax.swing.DefaultComboBoxModel<String> comboModel = new javax.swing.DefaultComboBoxModel<>();

            if (now.isBefore(jamMulai)) {
                comboModel.addElement("-- BELUM DIMULAI --");
                cbxStatusGuru.setModel(comboModel);
                cbxStatusGuru.setEnabled(false);
                btnSimpanAbsenGuru.setEnabled(false);
                return;
            }
            else if (now.isAfter(jamSelesai)) {
                comboModel.addElement("TIDAK HADIR (ALFA)");
                cbxStatusGuru.setModel(comboModel);
                cbxStatusGuru.setEnabled(true);
                btnSimpanAbsenGuru.setEnabled(true);
                return;
            }
            else if (now.isBefore(jamMulai.plusMinutes(20))) {
                comboModel.addElement("HADIR");
                comboModel.addElement("IZIN");
                comboModel.addElement("SAKIT");
                cbxStatusGuru.setModel(comboModel);
                cbxStatusGuru.setEnabled(true);
                btnSimpanAbsenGuru.setEnabled(true);
            }
            else {
                comboModel.addElement("IZIN");
                comboModel.addElement("SAKIT");
                comboModel.addElement("TIDAK HADIR");
                cbxStatusGuru.setModel(comboModel);
                cbxStatusGuru.setEnabled(true);
                btnSimpanAbsenGuru.setEnabled(true);
            }

            cbxStatusGuru.setSelectedIndex(0);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    // ==========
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
        panelUtama = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        txtWaktuOtomatis = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        cbxStatusGuru = new javax.swing.JComboBox<>();
        txtNamaGuruOtomatis = new javax.swing.JTextField();
        panelFooter = new javax.swing.JPanel();
        btnSimpanAbsenGuru = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Absensi Guru/Guru");
        setMinimumSize(new java.awt.Dimension(400, 300));
        setModal(true);
        setResizable(false);

        jLabel1.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N
        jLabel1.setText("📷 PORTAL CHECK-IN KEHADIRAN Guru PKBM");
        panelHeader.add(jLabel1);

        getContentPane().add(panelHeader, java.awt.BorderLayout.PAGE_START);

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel2.setText("Nama Guru / Guru:");

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel3.setText("Waktu Sistem Saat Ini:");

        txtWaktuOtomatis.setText("Auto-Teks: 29-05-2026 | 08:15 WIB");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel4.setText("Status Kehadiran Anda Hari Ini:");

        cbxStatusGuru.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- Pilihan Status --", "Hadir", "Izin", "Sakit" }));

        txtNamaGuruOtomatis.setEditable(false);

        javax.swing.GroupLayout panelUtamaLayout = new javax.swing.GroupLayout(panelUtama);
        panelUtama.setLayout(panelUtamaLayout);
        panelUtamaLayout.setHorizontalGroup(
            panelUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelUtamaLayout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addGroup(panelUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelUtamaLayout.createSequentialGroup()
                        .addGroup(panelUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, panelUtamaLayout.createSequentialGroup()
                                .addComponent(jLabel3)
                                .addGap(0, 0, Short.MAX_VALUE)))
                        .addGap(23, 23, 23))
                    .addGroup(panelUtamaLayout.createSequentialGroup()
                        .addGroup(panelUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(cbxStatusGuru, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel4))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(panelUtamaLayout.createSequentialGroup()
                        .addGroup(panelUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtWaktuOtomatis, javax.swing.GroupLayout.DEFAULT_SIZE, 210, Short.MAX_VALUE)
                            .addComponent(txtNamaGuruOtomatis))
                        .addContainerGap(167, Short.MAX_VALUE))))
        );
        panelUtamaLayout.setVerticalGroup(
            panelUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelUtamaLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(txtNamaGuruOtomatis, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(txtWaktuOtomatis, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(cbxStatusGuru, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(53, Short.MAX_VALUE))
        );

        getContentPane().add(panelUtama, java.awt.BorderLayout.CENTER);

        btnSimpanAbsenGuru.setText("📷 CHECK-IN & LAPOR KE KEPALA PKBM");
        panelFooter.add(btnSimpanAbsenGuru);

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
            java.util.logging.Logger.getLogger(AbsenGuruModal.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(AbsenGuruModal.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(AbsenGuruModal.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(AbsenGuruModal.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                AbsenGuruModal dialog = new AbsenGuruModal(new javax.swing.JFrame(), true);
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
    private javax.swing.JButton btnSimpanAbsenGuru;
    private javax.swing.JComboBox<String> cbxStatusGuru;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JPanel panelFooter;
    private javax.swing.JPanel panelHeader;
    private javax.swing.JPanel panelUtama;
    private javax.swing.JTextField txtNamaGuruOtomatis;
    private javax.swing.JTextField txtWaktuOtomatis;
    // End of variables declaration//GEN-END:variables

     // GETTER METHODS
    public javax.swing.JButton getBtnSimpanAbsenGuru() { return btnSimpanAbsenGuru; }
    public javax.swing.JTextField getTxtNamaGuru() { return txtNamaGuruOtomatis; }
    public javax.swing.JComboBox<String> getCbxStatusGuru() { return cbxStatusGuru; }
    public javax.swing.JTextField getTxtWaktuSistem() { return txtWaktuOtomatis; }
    public javax.swing.JTextField getTxtTanggalSesi() { return txtWaktuOtomatis; }
}

