package view;

import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

public class UserModalView extends javax.swing.JDialog {

    private boolean dataSaved = false;
    private java.util.Map<String, String> mapelTerpakai = new java.util.HashMap<>();
    private String usernameSedangDiedit = null;

    public UserModalView(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        try {
            initComponents();
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("ERROR di initComponents: " + e.getMessage());
        }

        // SETUP UKURAN KOMPONEN
        java.awt.Dimension lebarField = new java.awt.Dimension(300, 30);
        txtUsername.setPreferredSize(lebarField);
        txtNama.setPreferredSize(lebarField);
        txtPassword.setPreferredSize(lebarField);
        cbxRole.setPreferredSize(lebarField);
        cbxTingkat.setPreferredSize(lebarField);

        // Atur ukuran pada JScrollPane agar scrollbar muncul saat item banyak
        jScrollPane1.setPreferredSize(new java.awt.Dimension(300, 140));
        txtList.setVisibleRowCount(6);

        setMinimumSize(new java.awt.Dimension(420, 520));
        this.setLocationRelativeTo(parent);

        // PASSWORD SELALU TERLIHAT JELAS (TIDAK DISEMBUNYIKAN)
        txtPassword.setEchoChar((char) 0);

        // SETUP DATA COMBOBOX
        cbxRole.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"Siswa", "Guru"}));
        cbxTingkat.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"Paket B", "Paket C"}));

        // Muat daftar mapel yang sudah ada gurunya dari database
        muatMapelTerpakai();

        // LISTENER COMBOBOX PAKET
        cbxTingkat.addActionListener(e -> {
            String paket = cbxTingkat.getSelectedItem().toString();
            String[] daftarMapel = model.DataAkademik.getMapelByPaket(paket);
            javax.swing.DefaultListModel<String> listModel = new javax.swing.DefaultListModel<>();
            for (String m : daftarMapel) {
                listModel.addElement(m);
            }
            txtList.setModel(listModel);
        });

        // CUSTOM CELL RENDERER: Tampilkan abu-abu jika mapel sudah diampu guru lain
        txtList.setCellRenderer(new javax.swing.DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(
                    javax.swing.JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                javax.swing.JLabel lbl = (javax.swing.JLabel) super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);

                String paket = cbxTingkat.getSelectedItem().toString();
                String mapel = value.toString();
                String pengampu = mapelTerpakai.get(paket + "|" + mapel);

                if (pengampu != null) {
                    lbl.setText(mapel + "  (Sudah ada: " + pengampu + ")");
                    lbl.setForeground(java.awt.Color.GRAY);
                    lbl.setBackground(new java.awt.Color(241, 245, 249));
                }
                return lbl;
            }
        });

        // CUSTOM LIST SELECTION MODEL: Multi-selection + blokir mapel yang sudah ada gurunya
        txtList.setSelectionModel(new javax.swing.DefaultListSelectionModel() {
            @Override
            public void setSelectionInterval(int index0, int index1) {
                String paket = cbxTingkat.getSelectedItem().toString();
                String mapel = txtList.getModel().getElementAt(index0);

                // Jika sudah diampu guru lain, tolak pemilihan
                if (mapelTerpakai.containsKey(paket + "|" + mapel)) {
                    return;
                }

                if (isSelectedIndex(index0)) {
                    removeSelectionInterval(index0, index1);
                } else {
                    addSelectionInterval(index0, index1);
                }
            }
        });

        // Filter input Username/NISN: jika Siswa, wajib angka maksimal 10 digit
        pasangFilterInputUsername();

        // Trigger pertama kali
        cbxTingkat.getActionListeners()[0].actionPerformed(null);
        toggleRoleMode(false);

        cbxRole.addActionListener(e -> {
            boolean isGuru = "Guru".equals(cbxRole.getSelectedItem());
            toggleRoleMode(isGuru);
        });

        btnBatal.addActionListener(e -> dispose());

        btnSimpan.addActionListener(e -> {
            String role = cbxRole.getSelectedItem().toString();
            String usn = txtUsername.getText().trim();

            if (usn.isEmpty()) {
                javax.swing.JOptionPane.showMessageDialog(this,
                        (role.equals("Siswa") ? "NISN" : "Username") + " tidak boleh kosong!");
                txtUsername.requestFocus();
                return;
            }
            if (role.equals("Siswa") && !usn.matches("^[0-9]{10}$")) {
                javax.swing.JOptionPane.showMessageDialog(this,
                        "NISN Siswa wajib tepat 10 digit angka! (Saat ini: " + usn.length() + " digit)");
                txtUsername.requestFocus();
                return;
            }
            if (txtNama.getText().trim().isEmpty()) {
                javax.swing.JOptionPane.showMessageDialog(this, "Nama tidak boleh kosong!");
                txtNama.requestFocus();
                return;
            }
            if (new String(txtPassword.getPassword()).trim().isEmpty()) {
                javax.swing.JOptionPane.showMessageDialog(this, "Password tidak boleh kosong!");
                txtPassword.requestFocus();
                return;
            }
            if (role.equals("Guru") && txtList.getSelectedValuesList().isEmpty()) {
                javax.swing.JOptionPane.showMessageDialog(this, "Mata Pelajaran tidak boleh kosong!");
                return;
            }
            this.dataSaved = true;
            dispose();
        });

        panelUtama.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 20, 10, 20));
    }

    private void muatMapelTerpakai() {
        mapelTerpakai.clear();
        for (Object[] g : dao.UserDAO.getDaftarGuru()) {
            String usn = String.valueOf(g[0]);
            String namaGuru = String.valueOf(g[2]);
            String paket = String.valueOf(g[4]);
            String mapelStr = g[5] == null ? "-" : String.valueOf(g[5]);

            // Jika sedang mode edit, abaikan mapel milik guru ini sendiri
            if (usernameSedangDiedit != null && usernameSedangDiedit.equalsIgnoreCase(usn)) {
                continue;
            }

            if (!mapelStr.equals("-")) {
                for (String m : mapelStr.split(", ")) {
                    mapelTerpakai.put(paket + "|" + m.trim(), namaGuru);
                }
            }
        }
    }

    private void pasangFilterInputUsername() {
        ((AbstractDocument) txtUsername.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
                    throws BadLocationException {
                if (text == null) return;
                boolean isSiswa = "Siswa".equals(cbxRole.getSelectedItem());
                if (isSiswa) {
                    if (!text.matches("[0-9]*")) return;
                    int panjangBaru = fb.getDocument().getLength() - length + text.length();
                    if (panjangBaru > 10) return;
                } else {
                    if (text.contains(" ")) return;
                }
                super.replace(fb, offset, length, text, attrs);
            }

            @Override
            public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr)
                    throws BadLocationException {
                replace(fb, offset, 0, string, attr);
            }
        });
    }

    private void toggleRoleMode(boolean isGuru) {
        jLabel3.setText(isGuru ? "Username:" : "NISN (10 Digit):");
        jLabel7.setVisible(isGuru);
        jScrollPane1.setVisible(isGuru);
        txtList.setVisible(isGuru);

        if (!isGuru) {
            txtList.clearSelection();
        }

        setSize(400, isGuru ? 650 : 500);
        setLocationRelativeTo(getOwner());
    }

    /** Mode Edit untuk Kepala PKBM — Username/NISN tetap bisa diedit dan Password langsung tampil */
    public void setModeEdit(String username, String password, String nama, String role, String tingkat, String mapel) {
        this.usernameSedangDiedit = username;
        muatMapelTerpakai();

        this.setTitle("Edit User");
        jLabel1.setText("Edit Data User");

        cbxRole.setSelectedItem(role);
        toggleRoleMode("Guru".equalsIgnoreCase(role));

        txtUsername.setEditable(true);
        txtUsername.setEnabled(true);
        txtUsername.setText(username);
        txtNama.setText(nama);
        txtPassword.setText(password != null ? password : "");
        txtPassword.setEchoChar((char) 0);

        // Cocokkan Paket B / Paket C secara case-insensitive
        if (tingkat != null) {
            if (tingkat.equalsIgnoreCase("Paket B")) {
                cbxTingkat.setSelectedItem("Paket B");
            } else if (tingkat.equalsIgnoreCase("Paket C")) {
                cbxTingkat.setSelectedItem("Paket C");
            }
        }

        // Bersihkan seleksi lama sebelum menandai mapel milik guru
        txtList.clearSelection();
        if ("Guru".equalsIgnoreCase(role) && mapel != null && !mapel.equals("-")) {
            String[] mapelArray = mapel.split(", ");
            for (int i = 0; i < txtList.getModel().getSize(); i++) {
                String itemList = txtList.getModel().getElementAt(i);
                for (String m : mapelArray) {
                    if (itemList.equalsIgnoreCase(m.trim())) {
                        txtList.addSelectionInterval(i, i);
                    }
                }
            }
        }
    }

    public String getMapel() {
        if (!cbxRole.getSelectedItem().equals("Guru")) {
            return "-";
        }
        java.util.List<String> terpilih = txtList.getSelectedValuesList();
        if (terpilih.isEmpty()) {
            return "-";
        }
        return String.join(", ", terpilih);
    }

    public boolean isDataSaved() { return dataSaved; }
    public String getUsername() { return txtUsername.getText().trim(); }
    public String getNama() { return txtNama.getText().trim(); }
    public String getPassword() { return new String(txtPassword.getPassword()); }
    public String getRole() { return cbxRole.getSelectedItem().toString(); }
    public String getTingkat() { return cbxTingkat.getSelectedItem().toString(); }
    public javax.swing.JButton getBtnSimpan() { return btnSimpan; }
    public javax.swing.JComboBox<String> getCbxRole() { return cbxRole; }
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
        cbxRole = new javax.swing.JComboBox<>();
        jLabel3 = new javax.swing.JLabel();
        txtUsername = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        txtNama = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        cbxTingkat = new javax.swing.JComboBox<>();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        txtPassword = new javax.swing.JPasswordField();
        jScrollPane1 = new javax.swing.JScrollPane();
        txtList = new javax.swing.JList<>();
        panelFooter = new javax.swing.JPanel();
        btnBatal = new javax.swing.JButton();
        btnSimpan = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setMaximumSize(new java.awt.Dimension(400, 450));
        setMinimumSize(new java.awt.Dimension(400, 450));
        setModal(true);
        setPreferredSize(new java.awt.Dimension(400, 450));
        setResizable(false);

        jLabel1.setFont(new java.awt.Font("SansSerif", 1, 16)); // NOI18N
        jLabel1.setText("Tambah User Baru");
        panelHeader.add(jLabel1);

        getContentPane().add(panelHeader, java.awt.BorderLayout.PAGE_START);

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel2.setText("Pilih Role:");

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel3.setText("Username:");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel4.setText("Nama:");

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel5.setText("Pilih Tingkat");

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel6.setText("Password");

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel7.setText("Mata Pelajaran:");

        jScrollPane1.setViewportView(txtList);

        javax.swing.GroupLayout panelUtamaLayout = new javax.swing.GroupLayout(panelUtama);
        panelUtama.setLayout(panelUtamaLayout);
        panelUtamaLayout.setHorizontalGroup(
            panelUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelUtamaLayout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addGroup(panelUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(cbxRole, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtUsername)
                    .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtNama)
                    .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(cbxTingkat, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel7, javax.swing.GroupLayout.DEFAULT_SIZE, 300, Short.MAX_VALUE)
                    .addComponent(jLabel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtPassword)
                    .addComponent(jScrollPane1))
                .addContainerGap(77, Short.MAX_VALUE))
        );
        panelUtamaLayout.setVerticalGroup(
            panelUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelUtamaLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cbxRole, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtUsername, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtNama, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cbxTingkat, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel7)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 134, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel6)
                .addGap(12, 12, 12)
                .addComponent(txtPassword, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        getContentPane().add(panelUtama, java.awt.BorderLayout.CENTER);

        panelFooter.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));

        btnBatal.setText("Batal");
        panelFooter.add(btnBatal);

        btnSimpan.setText("Simpan");
        panelFooter.add(btnSimpan);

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
            java.util.logging.Logger.getLogger(UserModalView.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(UserModalView.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(UserModalView.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(UserModalView.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                UserModalView dialog = new UserModalView(new javax.swing.JFrame(), true);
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
    private javax.swing.JButton btnBatal;
    private javax.swing.JButton btnSimpan;
    private javax.swing.JComboBox<String> cbxRole;
    private javax.swing.JComboBox<String> cbxTingkat;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JPanel panelFooter;
    private javax.swing.JPanel panelHeader;
    private javax.swing.JPanel panelUtama;
    private javax.swing.JList<String> txtList;
    private javax.swing.JTextField txtNama;
    private javax.swing.JPasswordField txtPassword;
    private javax.swing.JTextField txtUsername;
    // End of variables declaration//GEN-END:variables
// SETTER UNTUK EDIT DATA
    public void setUsername(String username) { txtUsername.setText(username); }
    public void setNama(String nama) { txtNama.setText(nama); }
    public void setPassword(String password) { txtPassword.setText(password); }
    public void setTingkat(String tingkat) { cbxTingkat.setSelectedItem(tingkat); }
    public void setSelectedMapel(String mapelString) {
        if (mapelString == null || mapelString.equals("-")) return;
        String[] mapelArray = mapelString.split(", ");
        txtList.clearSelection();
        for (int i = 0; i < txtList.getModel().getSize(); i++) {
            for (String m : mapelArray) {
                if (txtList.getModel().getElementAt(i).equals(m)) {
                    txtList.addSelectionInterval(i, i);
                }
            }
        }
    }
}
