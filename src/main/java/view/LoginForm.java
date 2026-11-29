package view;

import dao.UserDAO;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class LoginForm extends javax.swing.JFrame {

    private JButton btnLupaPassword;
    private JButton btnRegister;

    public LoginForm() {
        try {
            com.formdev.flatlaf.FlatLightLaf.setup();
        } catch (Exception ex) {
            System.err.println("Gagal memuat FlatLaf");
        }

        initComponents();

        // SETUP LOGO
        try {
            int lebarLabel = lblLogo.getPreferredSize().width;
            int tinggiLabel = lblLogo.getPreferredSize().height;
            javax.swing.ImageIcon iconLogo = util.IconHelper.loadScaledIcon("Logo pkbm.png", lebarLabel, tinggiLabel);
            if (iconLogo != null) {
                lblLogo.setIcon(iconLogo);
                lblLogo.setText("");
            }
        } catch (Exception e) {
            System.err.println("Gagal sinkronisasi logo: " + e.getMessage());
        }

        this.setLocationRelativeTo(null);

        // STYLING KOMPONEN (FlatLaf Properties)
        txtUsername.putClientProperty("JComponent.roundRect", true);
        txtUsername.putClientProperty("JTextField.placeholderText", "Masukkan username / NISN");

        txtPassword.putClientProperty("JComponent.roundRect", true);
        txtPassword.putClientProperty("JTextField.placeholderText", "Masukkan password");
        // Ikon mata Show/Hide Password bawaan FlatLaf
        txtPassword.putClientProperty("FlatLaf.style", "showRevealButton: true");

        cbRole.putClientProperty("JComponent.roundRect", true);

        btnLogin.putClientProperty("JButton.buttonType", "roundRect");
        btnLogin.setBackground(new java.awt.Color(30, 64, 175));
        btnLogin.setForeground(java.awt.Color.WHITE);

        btnBatal.putClientProperty("JButton.buttonType", "roundRect");

        // Setup tombol Lupa Password & link Daftar di dalam panelsub
        setupLupaPassword();
    }

  

    private void setupLupaPassword() {
        btnLupaPassword = new JButton("Lupa Password?");
        btnLupaPassword.putClientProperty("JButton.buttonType", "borderless");
        btnLupaPassword.setForeground(new Color(37, 99, 235));
        btnLupaPassword.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnLupaPassword.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLupaPassword.setBounds(215, 192, 130, 24);
        btnLupaPassword.addActionListener(e -> bukaDialogLupaPassword());

        panelsub.add(btnLupaPassword);
        panelsub.revalidate();
        panelsub.repaint();
    }

    // Membuka dialog reset password dengan verifikasi username, nama lengkap, dan peran
    private void bukaDialogLupaPassword() {
        JTextField txtResetUser = new JTextField();
        JTextField txtResetNama = new JTextField();
        JComboBox<String> cbResetRole = new JComboBox<>(new String[]{"-- Pilih Peran --", "Siswa", "Guru"});
        JPasswordField txtPassBaru = new JPasswordField();
        JPasswordField txtKonfirmasiPass = new JPasswordField();

        txtPassBaru.putClientProperty("FlatLaf.style", "showRevealButton: true");
        txtKonfirmasiPass.putClientProperty("FlatLaf.style", "showRevealButton: true");

        if (!txtUsername.getText().trim().isEmpty()) {
            txtResetUser.setText(txtUsername.getText().trim());
        }
        if (cbRole.getSelectedIndex() > 0 && !"Kepala".equals(cbRole.getSelectedItem())) {
            cbResetRole.setSelectedItem(cbRole.getSelectedItem());
        }

        JPanel panelForm = new JPanel(new GridLayout(0, 1, 5, 6));
        panelForm.add(new JLabel("Username / NISN:"));
        panelForm.add(txtResetUser);
        panelForm.add(new JLabel("Nama Lengkap (sesuai akun):"));
        panelForm.add(txtResetNama);
        panelForm.add(new JLabel("Peran Akun (Kepala PKBM silakan hubungi admin DB):"));
        panelForm.add(cbResetRole);
        panelForm.add(new JLabel("Password Baru (min. 4 karakter):"));
        panelForm.add(txtPassBaru);
        panelForm.add(new JLabel("Konfirmasi Password Baru:"));
        panelForm.add(txtKonfirmasiPass);

        int result = JOptionPane.showConfirmDialog(
                this, panelForm, "Reset Password Akun",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result != JOptionPane.OK_OPTION) return;

        String usn = txtResetUser.getText().trim();
        String nama = txtResetNama.getText().trim();
        String role = cbResetRole.getSelectedItem().toString();
        String passBaru = new String(txtPassBaru.getPassword());
        String passKonf = new String(txtKonfirmasiPass.getPassword());

        // Validasi input form reset
        if (usn.isEmpty() || nama.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username/NISN dan Nama Lengkap tidak boleh kosong!", "Validasi Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (role.equals("-- Pilih Peran --")) {
            JOptionPane.showMessageDialog(this, "Pilih peran akun terlebih dahulu!", "Validasi Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (passBaru.isEmpty() || passKonf.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Password baru dan konfirmasi wajib diisi!", "Validasi Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (passBaru.length() < 4) {
            JOptionPane.showMessageDialog(this, "Password baru minimal 4 karakter!", "Validasi Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (passBaru.contains(" ")) {
            JOptionPane.showMessageDialog(this, "Password tidak boleh mengandung spasi!", "Validasi Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!passBaru.equals(passKonf)) {
            JOptionPane.showMessageDialog(this, "Konfirmasi password tidak cocok!", "Validasi Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Cek apakah akun ada & nama cocok & password baru tidak sama dengan password lama
        Object[] userDitemukan = null;
        for (Object[] user : model.DataAkademik.DATABASE_USER) {
            if (usn.equals(user[0]) && role.equals(user[3])
                    && user[2] != null && nama.equalsIgnoreCase(user[2].toString().trim())) {
                userDitemukan = user;
                break;
            }
        }

        if (userDitemukan == null) {
            JOptionPane.showMessageDialog(this,
                    "Data akun tidak cocok atau tidak ditemukan di database!",
                    "Verifikasi Gagal", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (passBaru.equals(userDitemukan[1])) {
            JOptionPane.showMessageDialog(this,
                    "Password baru tidak boleh sama dengan password lama!",
                    "Validasi Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Eksekusi update ke database MySQL + refresh cache
        if (UserDAO.resetPassword(usn, role, passBaru)) {
            JOptionPane.showMessageDialog(this,
                    "✅ Password berhasil diperbarui di database!\nSilakan login menggunakan password baru Anda.",
                    "Reset Berhasil", JOptionPane.INFORMATION_MESSAGE);
            txtPassword.setText("");
        } else {
            JOptionPane.showMessageDialog(this,
                    "❌ Gagal memperbarui password ke database. Cek koneksi MySQL!",
                    "Error Database", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        panelLogin = new javax.swing.JPanel();
        lblLogo = new javax.swing.JLabel();
        lblJudul = new javax.swing.JLabel();
        lblSub = new javax.swing.JLabel();
        panelsub = new javax.swing.JPanel();
        lblUsername = new javax.swing.JLabel();
        txtUsername = new javax.swing.JTextField();
        lblPassword = new javax.swing.JLabel();
        cbRole = new javax.swing.JComboBox<>();
        lblRole = new javax.swing.JLabel();
        txtPassword = new javax.swing.JPasswordField();
        btnBatal = new javax.swing.JButton();
        btnLogin = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Login - E-Learning PKBM");
        setResizable(false);
        getContentPane().setLayout(new java.awt.GridBagLayout());

        panelLogin.setBackground(new java.awt.Color(255, 255, 255));
        panelLogin.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(204, 204, 204)));
        panelLogin.setPreferredSize(new java.awt.Dimension(400, 550));

        lblLogo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblLogo.setPreferredSize(new java.awt.Dimension(150, 150));

        lblJudul.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblJudul.setText("E-Learning PKBM");

        lblSub.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblSub.setText("ALIMMUTAMAD");

        panelsub.setBackground(new java.awt.Color(255, 255, 255));
        panelsub.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Kredensial Login", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 12), new java.awt.Color(204, 204, 204))); // NOI18N
        panelsub.setToolTipText("");
        panelsub.setPreferredSize(new java.awt.Dimension(360, 280));

        lblUsername.setText("Username      :");

        lblPassword.setText("Password      :");

        cbRole.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- Pilih Peran --", "Siswa", "Guru", "Kepala" }));
        cbRole.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cbRoleActionPerformed(evt);
            }
        });

        lblRole.setText("Login Sebagai:");

        javax.swing.GroupLayout panelsubLayout = new javax.swing.GroupLayout(panelsub);
        panelsub.setLayout(panelsubLayout);
        panelsubLayout.setHorizontalGroup(
            panelsubLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelsubLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelsubLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblUsername)
                    .addComponent(lblPassword)
                    .addComponent(lblRole))
                .addGap(67, 67, 67)
                .addGroup(panelsubLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(cbRole, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtUsername, javax.swing.GroupLayout.DEFAULT_SIZE, 180, Short.MAX_VALUE)
                    .addComponent(txtPassword))
                .addContainerGap(20, Short.MAX_VALUE))
        );
        panelsubLayout.setVerticalGroup(
            panelsubLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelsubLayout.createSequentialGroup()
                .addGap(27, 27, 27)
                .addGroup(panelsubLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblUsername)
                    .addComponent(txtUsername, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(27, 27, 27)
                .addGroup(panelsubLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblPassword)
                    .addComponent(txtPassword, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(36, 36, 36)
                .addGroup(panelsubLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cbRole, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblRole))
                .addContainerGap(56, Short.MAX_VALUE))
        );

        btnBatal.setText("Batal");
        btnBatal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBatalActionPerformed(evt);
            }
        });

        btnLogin.setText("Masuk");
        btnLogin.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLoginActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panelLoginLayout = new javax.swing.GroupLayout(panelLogin);
        panelLogin.setLayout(panelLoginLayout);
        panelLoginLayout.setHorizontalGroup(
            panelLoginLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelLoginLayout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(btnLogin, javax.swing.GroupLayout.PREFERRED_SIZE, 84, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(43, 43, 43)
                .addComponent(btnBatal, javax.swing.GroupLayout.PREFERRED_SIZE, 84, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(85, 85, 85))
            .addGroup(panelLoginLayout.createSequentialGroup()
                .addGap(124, 124, 124)
                .addGroup(panelLoginLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(lblJudul)
                    .addComponent(lblLogo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelLoginLayout.createSequentialGroup()
                .addContainerGap(22, Short.MAX_VALUE)
                .addGroup(panelLoginLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelLoginLayout.createSequentialGroup()
                        .addComponent(panelsub, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(16, 16, 16))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelLoginLayout.createSequentialGroup()
                        .addComponent(lblSub)
                        .addGap(141, 141, 141))))
        );
        panelLoginLayout.setVerticalGroup(
            panelLoginLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelLoginLayout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addComponent(lblLogo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblJudul)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblSub)
                .addGap(18, 18, 18)
                .addComponent(panelsub, javax.swing.GroupLayout.PREFERRED_SIZE, 235, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelLoginLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnBatal, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnLogin, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(19, Short.MAX_VALUE))
        );

        getContentPane().add(panelLogin, new java.awt.GridBagConstraints());

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnBatalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBatalActionPerformed
        this.dispose();
    }//GEN-LAST:event_btnBatalActionPerformed

    // Memvalidasi input login, mengecek kredensial ke database, lalu membuka dashboard sesuai role
    private void btnLoginActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLoginActionPerformed
    // Reset border outline error sebelum validasi ulang
        txtUsername.putClientProperty("JComponent.outline", null);
        txtPassword.putClientProperty("JComponent.outline", null);
        cbRole.putClientProperty("JComponent.outline", null);

        String inputUsn = txtUsername.getText().trim();
        String inputPass = new String(txtPassword.getPassword());
        String role = cbRole.getSelectedItem().toString();

        // 1. Validasi field kosong satu per satu
        if (inputUsn.isEmpty()) {
            txtUsername.putClientProperty("JComponent.outline", "error");
            txtUsername.requestFocus();
            JOptionPane.showMessageDialog(this, "Username / NISN tidak boleh kosong!", "Validasi Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (inputUsn.contains(" ")) {
            txtUsername.putClientProperty("JComponent.outline", "error");
            txtUsername.requestFocus();
            JOptionPane.showMessageDialog(this, "Username tidak boleh mengandung spasi!", "Validasi Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (inputPass.isEmpty()) {
            txtPassword.putClientProperty("JComponent.outline", "error");
            txtPassword.requestFocus();
            JOptionPane.showMessageDialog(this, "Password tidak boleh kosong!", "Validasi Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (role.equals("-- Pilih Peran --")) {
            cbRole.putClientProperty("JComponent.outline", "error");
            cbRole.requestFocus();
            JOptionPane.showMessageDialog(this, "Silakan pilih peran login (Siswa / Guru / Kepala)!", "Validasi Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 2. Cek kecocokan akun dengan pesan error yang spesifik
        boolean usernameAda = false;
        boolean passwordCocok = false;

        for (Object[] user : model.DataAkademik.DATABASE_USER) {
            String dbUsn = (String) user[0];
            String dbPass = (String) user[1];
            String dbNama = (String) user[2];
            String dbRole = (String) user[3];
            String dbTingkat = (String) user[4];

            if (inputUsn.equals(dbUsn)) {
                usernameAda = true;
                if (inputPass.equals(dbPass)) {
                    passwordCocok = true;
                    if (role.equals(dbRole)) {
                        // LOGIN BERHASIL
                        model.SesiLogin.USERNAME_AKTIF = dbUsn;
                        model.SesiLogin.NAMA_AKTIF = dbNama;
                        model.SesiLogin.TINGKAT_AKTIF = dbTingkat;
                        model.SesiLogin.ROLE_AKTIF = dbRole;

                        if (role.equals("Kepala")) {
                            new view.DashboardKepalaView().setVisible(true);
                        } else if (role.equals("Siswa")) {
                            new view.DashboardSiswaView().setVisible(true);
                        } else {
                            new view.DashboardGuruView().setVisible(true);
                        }
                        this.dispose();
                        return;
                    }
                }
            }
        }

        // 3. Tampilkan pesan error sesuai penyebab kegagalan
        if (!usernameAda) {
            txtUsername.putClientProperty("JComponent.outline", "error");
            txtUsername.requestFocus();
            JOptionPane.showMessageDialog(this, "Username '" + inputUsn + "' tidak terdaftar!", "Login Gagal", JOptionPane.ERROR_MESSAGE);
        } else if (!passwordCocok) {
            txtPassword.putClientProperty("JComponent.outline", "error");
            txtPassword.setText("");
            txtPassword.requestFocus();
            JOptionPane.showMessageDialog(this, "Password yang Anda masukkan salah!", "Login Gagal", JOptionPane.ERROR_MESSAGE);
        } else {
            cbRole.putClientProperty("JComponent.outline", "error");
            cbRole.requestFocus();
            JOptionPane.showMessageDialog(this, "Akun '" + inputUsn + "' tidak terdaftar sebagai " + role + "!", "Role Tidak Sesuai", JOptionPane.ERROR_MESSAGE);
        }

    }//GEN-LAST:event_btnLoginActionPerformed

    private void cbRoleActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbRoleActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cbRoleActionPerformed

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
            java.util.logging.Logger.getLogger(LoginForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(LoginForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(LoginForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(LoginForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new LoginForm().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBatal;
    private javax.swing.JButton btnLogin;
    private javax.swing.JComboBox<String> cbRole;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblLogo;
    private javax.swing.JLabel lblPassword;
    private javax.swing.JLabel lblRole;
    private javax.swing.JLabel lblSub;
    private javax.swing.JLabel lblUsername;
    private javax.swing.JPanel panelLogin;
    private javax.swing.JPanel panelsub;
    private javax.swing.JPasswordField txtPassword;
    private javax.swing.JTextField txtUsername;
    // End of variables declaration//GEN-END:variables
}
