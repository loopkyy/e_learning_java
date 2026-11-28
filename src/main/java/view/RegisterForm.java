package view;

import javax.swing.*;
import javax.swing.DefaultListSelectionModel;
import java.awt.*;
import model.DataAkademik;

/**
 * Form pendaftaran untuk Siswa dan Guru.
 * Data akan otomatis masuk ke DATABASE_USER dan bisa dilihat Kepala PKBM.
 * 
 * @author Rizky Riaadha Rismandana
 */
public class RegisterForm extends javax.swing.JDialog {

    // Flag untuk menyembunyikan/menampilkan mapel
    private boolean isGuruMode = false;
    
    /**
     * Creates new form RegisterForm
     */
    public RegisterForm(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        
        // Posisikan di tengah layar
        this.setLocationRelativeTo(parent);
        
        // Setup styling dan logic
        setupStyling();
        setupListeners();
        
        // Sembunyikan komponen mapel dulu (default untuk Siswa)
        toggleMapelField(false);
    }
    
    /**
     * Setup styling untuk komponen
     */
    private void setupStyling() {
        // Styling untuk text fields (rounded border via FlatLaf)
        txtUsername.putClientProperty("JComponent.roundRect", true);
        txtPassword.putClientProperty("JComponent.roundRect", true);
        txtNama.putClientProperty("JComponent.roundRect", true);
        cbxPeran.putClientProperty("JComponent.roundRect", true);
        cbxPaket.putClientProperty("JComponent.roundRect", true);
        
        // Styling tombol daftar
        btnDaftar.putClientProperty("JButton.buttonType", "roundRect");
        btnDaftar.setBackground(new Color(30, 64, 175));
        btnDaftar.setForeground(Color.WHITE);
        
        // Styling tombol login
        btnSudahLogin.putClientProperty("JButton.buttonType", "roundRect");
        
        // Styling JList untuk mapel
        jList1.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
    }
    
    /**
     * Setup semua event listener
     */
    private void setupListeners() {
        // Listener untuk role (Siswa/Guru)
        cbxPeran.addActionListener(e -> {
            isGuruMode = cbxPeran.getSelectedItem().equals("Guru");
            toggleMapelField(isGuruMode);
            
            // Update label mapel berdasarkan role
            if (isGuruMode) {
                jLabel7.setText("Pilih Mata Pelajaran (bisa lebih dari satu):");
            } else {
                jLabel7.setText("(Untuk Guru: pilih mata pelajaran)");
            }
        });
        
        // Listener untuk paket - update daftar mapel (khusus Guru)
        cbxPaket.addActionListener(e -> {
            if (isGuruMode) {
                refreshDaftarMapel();
            }
        });
        
        // Custom selection model untuk JList (toggle selection)
        jList1.setSelectionModel(new DefaultListSelectionModel() {
            @Override
            public void setSelectionInterval(int index0, int index1) {
                if (isSelectedIndex(index0)) {
                    removeSelectionInterval(index0, index1);
                } else {
                    addSelectionInterval(index0, index1);
                }
            }
        });
        
        // Tombol Daftar
        btnDaftar.addActionListener(e -> prosesRegistrasi());
        
        // Tombol ke Login
        btnSudahLogin.addActionListener(e -> {
            this.dispose();
            new LoginForm().setVisible(true);
        });
    }
    
    /**
     * Menampilkan atau menyembunyikan komponen mapel
     */
    private void toggleMapelField(boolean show) {
        jLabel7.setVisible(show);
        jScrollPane1.setVisible(show);
        jList1.setVisible(show);
        
        // Sesuaikan ukuran dialog
        if (show) {
            setSize(450, 650);
        } else {
            setSize(450, 520);
        }
        setLocationRelativeTo(getOwner());
    }
    
    /**
     * Refresh daftar mapel berdasarkan paket yang dipilih
     */
    private void refreshDaftarMapel() {
        String paket = cbxPaket.getSelectedItem().toString();
        String[] daftarMapel = DataAkademik.getMapelByPaket(paket);
        
        DefaultListModel<String> listModel = new DefaultListModel<>();
        for (String mapel : daftarMapel) {
            listModel.addElement(mapel);
        }
        jList1.setModel(listModel);
    }
    
    /**
     * Proses registrasi user baru
     */
    private void prosesRegistrasi() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        String nama = txtNama.getText().trim();
        String role = cbxPeran.getSelectedItem().toString();
        String paket = cbxPaket.getSelectedItem().toString();
        
        // Validasi input
        if (username.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username tidak boleh kosong!", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Password tidak boleh kosong!", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (password.length() < 4) {
            JOptionPane.showMessageDialog(this, "Password minimal 4 karakter!", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama lengkap tidak boleh kosong!", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Cek username sudah terdaftar atau belum
        for (Object[] user : DataAkademik.DATABASE_USER) {
            if (user[0].equals(username)) {
                JOptionPane.showMessageDialog(this, "Username '" + username + "' sudah terdaftar!\nGunakan username lain.", 
                        "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }
        
        // Proses mapel untuk Guru
        String mapel = "-";
        if (isGuruMode) {
            java.util.List<String> selectedMapel = jList1.getSelectedValuesList();
            if (selectedMapel.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Pilih minimal 1 mata pelajaran untuk Guru!", 
                        "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            mapel = String.join(", ", selectedMapel);
        }
        
        // Simpan ke database
        DataAkademik.tambahUser(username, password, nama, role, paket, mapel);
        
        // Tampilkan pesan sukses
        JOptionPane.showMessageDialog(this, 
            "✅ Pendaftaran berhasil!\n\n" +
            "Username: " + username + "\n" +
            "Nama: " + nama + "\n" +
            "Role: " + role + "\n" +
            "Paket: " + paket + "\n" +
            (isGuruMode ? "Mapel: " + mapel : "") + "\n\n" +
            "Silakan login dengan akun Anda.",
            "Sukses",
            JOptionPane.INFORMATION_MESSAGE);
        
        // Kembali ke login form
        this.dispose();
        new LoginForm().setVisible(true);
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
        jLabel1 = new javax.swing.JLabel();
        panelUtama = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        txtUsername = new javax.swing.JTextField();
        txtNama = new javax.swing.JTextField();
        txtPassword = new javax.swing.JPasswordField();
        cbxPeran = new javax.swing.JComboBox<>();
        cbxPaket = new javax.swing.JComboBox<>();
        jScrollPane1 = new javax.swing.JScrollPane();
        jList1 = new javax.swing.JList<>();
        panelFooter = new javax.swing.JPanel();
        btnDaftar = new javax.swing.JButton();
        btnSudahLogin = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setMaximumSize(new java.awt.Dimension(400, 550));
        setMinimumSize(new java.awt.Dimension(400, 550));
        setModal(true);
        setResizable(false);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setText("Pendaftaran Akun Baru");
        panelHeader.add(jLabel1);

        getContentPane().add(panelHeader, java.awt.BorderLayout.PAGE_START);

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel2.setText("Username        :");

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel3.setText("Password          :");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel4.setText("Nama Lengkap :");

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel5.setText("Daftar Sebagai :");

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel6.setText("Pilih Paket        :");

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel7.setText("Pilih Mata Pelajaran (Bisa lebih dari satu)");

        cbxPeran.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Siswa", "Guru" }));

        cbxPaket.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Paket B", "Paket C" }));

        jScrollPane1.setViewportView(jList1);

        javax.swing.GroupLayout panelUtamaLayout = new javax.swing.GroupLayout(panelUtama);
        panelUtama.setLayout(panelUtamaLayout);
        panelUtamaLayout.setHorizontalGroup(
            panelUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelUtamaLayout.createSequentialGroup()
                .addGap(50, 50, 50)
                .addGroup(panelUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jScrollPane1)
                    .addComponent(jLabel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, panelUtamaLayout.createSequentialGroup()
                        .addComponent(jLabel6)
                        .addGap(18, 18, 18)
                        .addComponent(cbxPaket, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, panelUtamaLayout.createSequentialGroup()
                        .addGroup(panelUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(panelUtamaLayout.createSequentialGroup()
                                .addComponent(jLabel5)
                                .addGap(18, 18, 18)
                                .addComponent(cbxPeran, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addGroup(panelUtamaLayout.createSequentialGroup()
                                .addComponent(jLabel2)
                                .addGap(18, 18, 18)
                                .addComponent(txtUsername, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(panelUtamaLayout.createSequentialGroup()
                                .addComponent(jLabel3)
                                .addGap(18, 18, 18)
                                .addComponent(txtPassword))
                            .addGroup(panelUtamaLayout.createSequentialGroup()
                                .addComponent(jLabel4)
                                .addGap(18, 18, 18)
                                .addComponent(txtNama)))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGap(45, 45, 45))
        );
        panelUtamaLayout.setVerticalGroup(
            panelUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelUtamaLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel2)
                    .addComponent(txtUsername, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(panelUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(txtPassword, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(panelUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(txtNama, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(panelUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(cbxPeran, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(panelUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(cbxPaket, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jLabel7)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(123, Short.MAX_VALUE))
        );

        getContentPane().add(panelUtama, java.awt.BorderLayout.CENTER);

        panelFooter.setLayout(new java.awt.GridLayout(1, 2));

        btnDaftar.setText("Daftar Sekarang");
        panelFooter.add(btnDaftar);

        btnSudahLogin.setText("Sudah Punya Akun? Login");
        panelFooter.add(btnSudahLogin);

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
            java.util.logging.Logger.getLogger(RegisterForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(RegisterForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(RegisterForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(RegisterForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                RegisterForm dialog = new RegisterForm(new javax.swing.JFrame(), true);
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
    private javax.swing.JButton btnDaftar;
    private javax.swing.JButton btnSudahLogin;
    private javax.swing.JComboBox<String> cbxPaket;
    private javax.swing.JComboBox<String> cbxPeran;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JList<String> jList1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JPanel panelFooter;
    private javax.swing.JPanel panelHeader;
    private javax.swing.JPanel panelUtama;
    private javax.swing.JTextField txtNama;
    private javax.swing.JPasswordField txtPassword;
    private javax.swing.JTextField txtUsername;
    // End of variables declaration//GEN-END:variables
}
