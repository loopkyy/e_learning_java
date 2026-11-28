package view;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import model.SesiLogin;

public class ProfilView extends javax.swing.JDialog {
    
    private String originalUsername;
    private String originalRole;
    private String originalPassword;
    private boolean showPassword = false; // Untuk toggle show/hide
    
    public ProfilView(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        this.setLocationRelativeTo(parent);
        
        applyStyling();
        loadProfilData();
        setupListeners();
        applyRoleValidation();
    }
    
    private void applyStyling() {
        txtNama.putClientProperty("JComponent.roundRect", true);
        txtPasswordBaru.putClientProperty("JComponent.roundRect", true);
        txtPasswordBaru.putClientProperty("FlatLaf.style", "showRevealButton: true");
        txtKonfirmasiPassword.putClientProperty("JComponent.roundRect", true);
        txtKonfirmasiPassword.putClientProperty("FlatLaf.style", "showRevealButton: true");
        txtPasswordLama.putClientProperty("JComponent.roundRect", true);
        txtUsername.putClientProperty("JComponent.roundRect", true);

        btnSimpan.putClientProperty("JButton.buttonType", "roundRect");
        btnSimpan.setBackground(new Color(16, 185, 129));
        btnSimpan.setForeground(Color.WHITE);

        btnBatal.putClientProperty("JButton.buttonType", "roundRect");
        btnBatal.setBackground(new Color(100, 116, 139));
        btnBatal.setForeground(Color.WHITE);

        btnLihatPassword.putClientProperty("JButton.buttonType", "borderless");
        btnLihatPassword.setForeground(new Color(37, 99, 235));
        btnLihatPassword.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        // Readonly fields
        txtRole.setEditable(false);
        txtRole.setBackground(new Color(241, 245, 249));

        txtPaket.setEditable(false);
        txtPaket.setBackground(new Color(241, 245, 249));

        txtMapel.setEditable(false);
        txtMapel.setBackground(new Color(241, 245, 249));

        txtPasswordLama.setEditable(false);
        txtPasswordLama.setBackground(new Color(241, 245, 249));

        panelHeader.setBackground(new Color(30, 58, 138));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));

        panelForm.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
    }
    
    private void loadProfilData() {
    originalUsername = SesiLogin.USERNAME_AKTIF;
    originalRole = SesiLogin.ROLE_AKTIF;

    txtUsername.setText(SesiLogin.USERNAME_AKTIF);
    txtNama.setText(SesiLogin.NAMA_AKTIF);
    txtRole.setText(SesiLogin.ROLE_AKTIF);
    txtPaket.setText(SesiLogin.TINGKAT_AKTIF);

    // Ambil password lama & mapel langsung dari MySQL via UserDAO
    String[] detail = dao.UserDAO.getDetailByUsername(originalUsername);
    if (detail != null) {
        originalPassword = detail[0];
        txtPasswordLama.setText(originalPassword);
        txtMapel.setText(originalRole.equals("Guru") ? detail[1] : "-");
    } else {
        txtPasswordLama.setText("");
        txtMapel.setText("-");
    }

    txtPasswordLama.setEchoChar(showPassword ? (char) 0 : '*');
}
    
    private void applyRoleValidation() {
        if (originalRole.equals("Siswa")) {
            // Siswa: username TIDAK BISA diubah
            txtUsername.setEditable(false);
            txtUsername.setBackground(new Color(241, 245, 249));
            lblCatatan.setText("ℹ️ Catatan: Username siswa tidak dapat diubah. Hubungi Kepala PKBM untuk perubahan username.");
            lblCatatan.setForeground(new Color(220, 38, 38));
            lblCatatan.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        } else if (originalRole.equals("Guru")) {
            // Guru: username BISA diubah
            txtUsername.setEditable(true);
            txtUsername.setBackground(Color.WHITE);
            lblCatatan.setText("ℹ️ Catatan: Username Guru dapat diubah. Pastikan memberitahu siswa jika username berubah.");
            lblCatatan.setForeground(new Color(37, 99, 235));
            lblCatatan.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        } else if (originalRole.equals("Kepala")) {
            // Kepala: username BISA diubah
            txtUsername.setEditable(true);
            txtUsername.setBackground(Color.WHITE);
            lblCatatan.setText("ℹ️ Catatan: Username Kepala dapat diubah.");
            lblCatatan.setForeground(new Color(37, 99, 235));
            lblCatatan.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        }
    }
    
    private void setupListeners() {
        btnSimpan.addActionListener(e -> simpanProfil());
        btnBatal.addActionListener(e -> dispose());
        
        // Toggle show/hide password
        btnLihatPassword.addActionListener(e -> {
            showPassword = !showPassword;
            if (showPassword) {
                txtPasswordLama.setEchoChar((char) 0); // Tampilkan teks asli
                btnLihatPassword.setText("🙈 Sembunyikan");
            } else {
                txtPasswordLama.setEchoChar('*'); // Sembunyikan
                btnLihatPassword.setText("👁️ Lihat Password");
            }
        });
    }
    
    private void simpanProfil() {
        // Reset outline merah FlatLaf sebelum validasi ulang
        txtUsername.putClientProperty("JComponent.outline", null);
        txtNama.putClientProperty("JComponent.outline", null);
        txtPasswordBaru.putClientProperty("JComponent.outline", null);
        txtKonfirmasiPassword.putClientProperty("JComponent.outline", null);

        String usernameBaru = txtUsername.getText().trim();
        String namaBaru = txtNama.getText().trim();
        String passwordBaru = new String(txtPasswordBaru.getPassword());
        String konfirmasiPassword = new String(txtKonfirmasiPassword.getPassword());

        // 1. Validasi Username (khusus Kepala / Guru)
        if (originalRole.equals("Kepala") || originalRole.equals("Guru")) {
            if (usernameBaru.isEmpty()) {
                txtUsername.putClientProperty("JComponent.outline", "error");
                txtUsername.requestFocus();
                JOptionPane.showMessageDialog(this, "Username tidak boleh kosong!", "Validasi Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (usernameBaru.length() < 4) {
                txtUsername.putClientProperty("JComponent.outline", "error");
                txtUsername.requestFocus();
                JOptionPane.showMessageDialog(this, "Username minimal 4 karakter!", "Validasi Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (usernameBaru.contains(" ")) {
                txtUsername.putClientProperty("JComponent.outline", "error");
                txtUsername.requestFocus();
                JOptionPane.showMessageDialog(this, "Username tidak boleh mengandung spasi!", "Validasi Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!usernameBaru.equals(originalUsername) && dao.UserDAO.isUsernameExist(usernameBaru)) {
                txtUsername.putClientProperty("JComponent.outline", "error");
                txtUsername.requestFocus();
                JOptionPane.showMessageDialog(this,
                        "Username '" + usernameBaru + "' sudah dipakai pengguna lain!",
                        "Username Terdaftar", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        // 2. Validasi Nama Lengkap
        if (namaBaru.isEmpty()) {
            txtNama.putClientProperty("JComponent.outline", "error");
            txtNama.requestFocus();
            JOptionPane.showMessageDialog(this, "Nama lengkap tidak boleh kosong!", "Validasi Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (namaBaru.length() < 3) {
            txtNama.putClientProperty("JComponent.outline", "error");
            txtNama.requestFocus();
            JOptionPane.showMessageDialog(this, "Nama lengkap minimal 3 karakter!", "Validasi Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!namaBaru.matches("^[a-zA-Z\\s.,']+$")) {
            txtNama.putClientProperty("JComponent.outline", "error");
            txtNama.requestFocus();
            JOptionPane.showMessageDialog(this, "Nama lengkap hanya boleh berisi huruf, spasi, titik, koma, atau petik!", "Validasi Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 3. Validasi Password Baru & Konfirmasi
        if (passwordBaru.isEmpty() && !konfirmasiPassword.isEmpty()) {
            txtPasswordBaru.putClientProperty("JComponent.outline", "error");
            txtPasswordBaru.requestFocus();
            JOptionPane.showMessageDialog(this, "Isi kolom Password Baru terlebih dahulu!", "Validasi Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!passwordBaru.isEmpty()) {
            if (passwordBaru.length() < 4) {
                txtPasswordBaru.putClientProperty("JComponent.outline", "error");
                txtPasswordBaru.requestFocus();
                JOptionPane.showMessageDialog(this, "Password baru minimal 4 karakter!", "Validasi Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (passwordBaru.contains(" ")) {
                txtPasswordBaru.putClientProperty("JComponent.outline", "error");
                txtPasswordBaru.requestFocus();
                JOptionPane.showMessageDialog(this, "Password baru tidak boleh mengandung spasi!", "Validasi Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (passwordBaru.equals(originalPassword)) {
                txtPasswordBaru.putClientProperty("JComponent.outline", "error");
                txtPasswordBaru.requestFocus();
                JOptionPane.showMessageDialog(this, "Password baru tidak boleh sama dengan password lama!", "Validasi Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!passwordBaru.equals(konfirmasiPassword)) {
                txtKonfirmasiPassword.putClientProperty("JComponent.outline", "error");
                txtKonfirmasiPassword.requestFocus();
                JOptionPane.showMessageDialog(this, "Konfirmasi password tidak cocok dengan password baru!", "Validasi Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        String targetUsername = originalRole.equals("Siswa") ? originalUsername : usernameBaru;

        // Cek apakah ada perubahan data sama sekali
        if (targetUsername.equals(originalUsername)
                && namaBaru.equals(SesiLogin.NAMA_AKTIF)
                && passwordBaru.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tidak ada perubahan data yang disimpan.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // Simpan perubahan ke MySQL & refresh cache DataAkademik
        boolean sukses = dao.UserDAO.updateProfil(originalUsername, targetUsername, namaBaru, passwordBaru);

        if (sukses) {
            model.DataAkademik.reloadUsers();
            SesiLogin.USERNAME_AKTIF = targetUsername;
            SesiLogin.NAMA_AKTIF = namaBaru;

            JOptionPane.showMessageDialog(this, "✅ Profil berhasil diperbarui di database!", "Sukses", JOptionPane.INFORMATION_MESSAGE);

            if (!originalRole.equals("Siswa") && !targetUsername.equals(originalUsername)) {
                int pilihan = JOptionPane.showConfirmDialog(this,
                        "Username berubah. Apakah ingin login ulang sekarang?",
                        "Login Ulang", JOptionPane.YES_NO_OPTION);
                if (pilihan == JOptionPane.YES_OPTION) {
                    SesiLogin.logout();
                    new LoginForm().setVisible(true);
                    ((JFrame) getParent()).dispose();
                    dispose();
                    return;
                }
            }
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "❌ Gagal menyimpan perubahan ke database!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    @SuppressWarnings("unchecked")
    private void initComponents() {
        panelHeader = new JPanel();
        lblTitle = new JLabel();
        panelForm = new JPanel();
        lblUsername = new JLabel();
        txtUsername = new JTextField();
        lblNama = new JLabel();
        txtNama = new JTextField();
        lblPasswordLama = new JLabel();
        panelPasswordLama = new JPanel();
        txtPasswordLama = new JPasswordField();
        btnLihatPassword = new JButton();
        lblPasswordBaru = new JLabel();
        txtPasswordBaru = new JPasswordField();
        lblKonfirmasiPassword = new JLabel();
        txtKonfirmasiPassword = new JPasswordField();
        lblRole = new JLabel();
        txtRole = new JTextField();
        lblPaket = new JLabel();
        txtPaket = new JTextField();
        lblMapel = new JLabel();
        txtMapel = new JTextField();
        lblCatatan = new JLabel();
        panelFooter = new JPanel();
        btnSimpan = new JButton();
        btnBatal = new JButton();
        
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setTitle("Profil Saya");
        setMinimumSize(new Dimension(500, 680));
        setModal(true);
        setResizable(false);
        getContentPane().setLayout(new BorderLayout());
        
        // Header
        panelHeader.setPreferredSize(new Dimension(500, 50));
        panelHeader.setLayout(new FlowLayout(FlowLayout.CENTER));
        lblTitle.setText("👤 Profil Saya");
        panelHeader.add(lblTitle);
        getContentPane().add(panelHeader, BorderLayout.NORTH);
        
        // Form
        panelForm.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 5, 8, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Baris 0: Username
        gbc.gridx = 0; gbc.gridy = 0;
        lblUsername.setText("Username:");
        panelForm.add(lblUsername, gbc);
        gbc.gridx = 1;
        txtUsername.setPreferredSize(new Dimension(280, 30));
        panelForm.add(txtUsername, gbc);
        
        // Baris 1: Nama
        gbc.gridx = 0; gbc.gridy = 1;
        lblNama.setText("Nama Lengkap:");
        panelForm.add(lblNama, gbc);
        gbc.gridx = 1;
        txtNama.setPreferredSize(new Dimension(280, 30));
        panelForm.add(txtNama, gbc);
        
        // Baris 2: Password Lama (dengan tombol lihat)
        gbc.gridx = 0; gbc.gridy = 2;
        lblPasswordLama.setText("Password Lama:");
        panelForm.add(lblPasswordLama, gbc);
        gbc.gridx = 1;
        panelPasswordLama.setLayout(new BorderLayout());
        panelPasswordLama.setOpaque(false);
        txtPasswordLama.setPreferredSize(new Dimension(200, 30));
        btnLihatPassword.setText("👁️ Lihat Password");
        btnLihatPassword.setPreferredSize(new Dimension(110, 28));
        panelPasswordLama.add(txtPasswordLama, BorderLayout.CENTER);
        panelPasswordLama.add(btnLihatPassword, BorderLayout.EAST);
        panelForm.add(panelPasswordLama, gbc);
        
        // Baris 3: Password Baru
        gbc.gridx = 0; gbc.gridy = 3;
        lblPasswordBaru.setText("Password Baru:");
        panelForm.add(lblPasswordBaru, gbc);
        gbc.gridx = 1;
        txtPasswordBaru.setPreferredSize(new Dimension(280, 30));
        panelForm.add(txtPasswordBaru, gbc);
        
        // Baris 4: Konfirmasi Password
        gbc.gridx = 0; gbc.gridy = 4;
        lblKonfirmasiPassword.setText("Konfirmasi Password:");
        panelForm.add(lblKonfirmasiPassword, gbc);
        gbc.gridx = 1;
        txtKonfirmasiPassword.setPreferredSize(new Dimension(280, 30));
        panelForm.add(txtKonfirmasiPassword, gbc);
        
        // Baris 5: Role
        gbc.gridx = 0; gbc.gridy = 5;
        lblRole.setText("Role:");
        panelForm.add(lblRole, gbc);
        gbc.gridx = 1;
        txtRole.setPreferredSize(new Dimension(280, 30));
        panelForm.add(txtRole, gbc);
        
        // Baris 6: Paket
        gbc.gridx = 0; gbc.gridy = 6;
        lblPaket.setText("Tingkat/Paket:");
        panelForm.add(lblPaket, gbc);
        gbc.gridx = 1;
        txtPaket.setPreferredSize(new Dimension(280, 30));
        panelForm.add(txtPaket, gbc);
        
        // Baris 7: Mapel
        gbc.gridx = 0; gbc.gridy = 7;
        lblMapel.setText("Mata Pelajaran:");
        panelForm.add(lblMapel, gbc);
        gbc.gridx = 1;
        txtMapel.setPreferredSize(new Dimension(280, 30));
        panelForm.add(txtMapel, gbc);
        
        // Baris 8: Catatan
        gbc.gridx = 0; gbc.gridy = 8;
        gbc.gridwidth = 2;
        lblCatatan.setForeground(new Color(100, 116, 139));
        lblCatatan.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        panelForm.add(lblCatatan, gbc);
        gbc.gridwidth = 1;
        
        getContentPane().add(panelForm, BorderLayout.CENTER);
        
        // Footer
        panelFooter.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 15));
        btnSimpan.setText("💾 Simpan Perubahan");
        btnSimpan.setPreferredSize(new Dimension(160, 40));
        btnBatal.setText("Tutup");
        btnBatal.setPreferredSize(new Dimension(100, 40));
        panelFooter.add(btnSimpan);
        panelFooter.add(btnBatal);
        getContentPane().add(panelFooter, BorderLayout.SOUTH);
        
        pack();
    }
    
    // Variables declaration
    private JPanel panelHeader, panelForm, panelFooter, panelPasswordLama;
    private JLabel lblTitle, lblUsername, lblNama, lblPasswordLama, lblPasswordBaru, lblKonfirmasiPassword;
    private JLabel lblRole, lblPaket, lblMapel, lblCatatan;
    private JTextField txtUsername, txtNama, txtRole, txtPaket, txtMapel;
    private JPasswordField txtPasswordLama, txtPasswordBaru, txtKonfirmasiPassword;
    private JButton btnSimpan, btnBatal, btnLihatPassword;
}