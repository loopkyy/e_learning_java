package view;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import model.ModulModel;

public class ModalEditModul extends JDialog {

    private ModulModel modul;
    private boolean saved = false;

    private JTextField txtJudul;
    private JTextArea txtDeskripsi;
    private JComboBox<String> cbxTipe;

    private JTextField txtFile;
    private JButton btnBrowseFile;
    private JTextField txtLink;

    public ModalEditModul(Frame parent, boolean modal, ModulModel modul) {
        super(parent, modal);
        this.modul = modul;
        setTitle("Edit Modul Materi");
        setSize(720, 600);
        setMinimumSize(new Dimension(680, 560));
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Color.WHITE);

        // Header
        JPanel panelHeader = new JPanel(new BorderLayout());
        panelHeader.setBackground(new Color(234, 179, 8));
        panelHeader.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));
        JLabel lblTitle = new JLabel("✏️ Edit Modul Materi");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblTitle.setForeground(Color.WHITE);
        panelHeader.add(lblTitle, BorderLayout.WEST);
        add(panelHeader, BorderLayout.NORTH);

        // Form (Langsung di CENTER tanpa JScrollPane luar agar tidak terpotong)
        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBackground(Color.WHITE);
        panelForm.setBorder(BorderFactory.createEmptyBorder(20, 24, 15, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 6, 8, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Paket (readonly)
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        panelForm.add(new JLabel("Tingkat Paket:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        JTextField txtPaket = new JTextField(modul.getPaket());
        txtPaket.setEditable(false);
        txtPaket.setPreferredSize(new Dimension(0, 32));
        txtPaket.setBackground(new Color(241, 245, 249));
        panelForm.add(txtPaket, gbc);

        // Mapel (readonly)
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        panelForm.add(new JLabel("Mata Pelajaran:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        JTextField txtMapel = new JTextField(modul.getMapel());
        txtMapel.setEditable(false);
        txtMapel.setPreferredSize(new Dimension(0, 32));
        txtMapel.setBackground(new Color(241, 245, 249));
        panelForm.add(txtMapel, gbc);

        // Judul
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        panelForm.add(new JLabel("Judul Modul:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtJudul = new JTextField(modul.getNamaModul());
        txtJudul.setPreferredSize(new Dimension(0, 32));
        panelForm.add(txtJudul, gbc);

        // Deskripsi
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        panelForm.add(new JLabel("Deskripsi:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtDeskripsi = new JTextArea(modul.getDeskripsi(), 4, 20);
        txtDeskripsi.setLineWrap(true);
        txtDeskripsi.setWrapStyleWord(true);
        JScrollPane scrollDeskripsi = new JScrollPane(txtDeskripsi);
        scrollDeskripsi.setPreferredSize(new Dimension(0, 85));
        panelForm.add(scrollDeskripsi, gbc);

        // Tipe Sumber
        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.WEST;
        panelForm.add(new JLabel("Tipe Sumber:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        cbxTipe = new JComboBox<>(new String[]{
            "File Dokumen (PDF/Word)",
            "Link Video (YouTube/Drive)"
        });
        cbxTipe.setPreferredSize(new Dimension(0, 32));
        panelForm.add(cbxTipe, gbc);

        // ========== FIELD FILE ==========
        gbc.gridx = 0; gbc.gridy = 5; gbc.weightx = 0;
        panelForm.add(new JLabel("Path File:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        JPanel panelFile = new JPanel(new BorderLayout(8, 0));
        panelFile.setOpaque(false);
        txtFile = new JTextField(15); // Batasi kolom agar tidak mendorong tombol ke kanan
        txtFile.setEditable(false);
        txtFile.setPreferredSize(new Dimension(0, 32));

        btnBrowseFile = new JButton("📂 Cari File...");
        btnBrowseFile.setPreferredSize(new Dimension(130, 32));
        btnBrowseFile.setFocusPainted(false);

        panelFile.add(txtFile, BorderLayout.CENTER);
        panelFile.add(btnBrowseFile, BorderLayout.EAST);
        panelForm.add(panelFile, gbc);

        // ========== FIELD LINK ==========
        gbc.gridx = 0; gbc.gridy = 6; gbc.weightx = 0;
        panelForm.add(new JLabel("Link / URL:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtLink = new JTextField();
        txtLink.setPreferredSize(new Dimension(0, 32));
        panelForm.add(txtLink, gbc);

        add(panelForm, BorderLayout.CENTER);

        // Footer
        JPanel panelFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        panelFooter.setBackground(new Color(248, 250, 252));
        panelFooter.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(226, 232, 240)));

        JButton btnBatal = new JButton("❌ Batal");
        btnBatal.setPreferredSize(new Dimension(110, 36));
        btnBatal.addActionListener(e -> dispose());

        JButton btnSimpan = new JButton("💾 Simpan Perubahan");
        btnSimpan.setPreferredSize(new Dimension(165, 36));
        btnSimpan.setBackground(new Color(34, 197, 94));
        btnSimpan.setForeground(Color.WHITE);
        btnSimpan.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnSimpan.addActionListener(e -> simpanPerubahan());

        panelFooter.add(btnBatal);
        panelFooter.add(btnSimpan);
        add(panelFooter, BorderLayout.SOUTH);

        // ========== ISI DATA LAMA ==========
        String tipeLama = modul.getTipeSumber();
        String linkLama = modul.getLinkMateri();

        if (tipeLama != null && tipeLama.toLowerCase().contains("link")) {
            cbxTipe.setSelectedIndex(1);
            txtLink.setText(linkLama != null ? linkLama : "");
        } else {
            cbxTipe.setSelectedIndex(0);
            txtFile.setText(linkLama != null ? linkLama : "");
        }

        // ========== EVENT LISTENER ==========
        cbxTipe.addActionListener(e -> aturKondisiField());
        btnBrowseFile.addActionListener(e -> pilihFileBaru());

        aturKondisiField();
    }

    private void pilihFileBaru() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Pilih Dokumen Materi (PDF / Word / PPT)");
        chooser.setAcceptAllFileFilterUsed(false);
        chooser.addChoosableFileFilter(new FileNameExtensionFilter(
                "Dokumen Materi (*.pdf, *.doc, *.docx, *.ppt, *.pptx)",
                "pdf", "doc", "docx", "ppt", "pptx"
        ));

        if (!txtFile.getText().trim().isEmpty()) {
            File fileLama = new File(txtFile.getText().trim());
            if (fileLama.getParentFile() != null && fileLama.getParentFile().exists()) {
                chooser.setCurrentDirectory(fileLama.getParentFile());
            }
        }

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File f = chooser.getSelectedFile();
            txtFile.setText(f.getAbsolutePath());
            txtFile.setCaretPosition(txtFile.getText().length());
        }
    }

    private void aturKondisiField() {
        String tipe = (String) cbxTipe.getSelectedItem();

        if (tipe != null && tipe.contains("File")) {
            txtFile.setEnabled(true);
            txtFile.setBackground(Color.WHITE);
            btnBrowseFile.setEnabled(true);

            txtLink.setEnabled(false);
            txtLink.setBackground(new Color(241, 245, 249));
        } else {
            txtLink.setEnabled(true);
            txtLink.setBackground(Color.WHITE);

            txtFile.setEnabled(false);
            txtFile.setBackground(new Color(241, 245, 249));
            btnBrowseFile.setEnabled(false);
        }
    }

    private void simpanPerubahan() {
        String judulBaru = txtJudul.getText().trim();
        if (judulBaru.length() < 4) {
            JOptionPane.showMessageDialog(this, "Judul modul minimal 4 karakter!", "Validasi Error", JOptionPane.WARNING_MESSAGE);
            txtJudul.requestFocus();
            return;
        }

        String tipeBaru = (String) cbxTipe.getSelectedItem();
        String linkBaru;

        if (tipeBaru != null && tipeBaru.contains("File")) {
            linkBaru = txtFile.getText().trim();
            if (linkBaru.isEmpty()) {
                JOptionPane.showMessageDialog(this, "⚠️ Klik 'Cari File...' untuk memilih dokumen terlebih dahulu!", "Validasi Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            File f = new File(linkBaru);
            if (!f.exists() || !f.isFile()) {
                JOptionPane.showMessageDialog(this, "File tidak ditemukan di laptop! Silakan pilih ulang file yang valid.", "File Tidak Ditemukan", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } else {
            linkBaru = txtLink.getText().trim();
            if (linkBaru.isEmpty()) {
                JOptionPane.showMessageDialog(this, "⚠️ Masukkan link/URL terlebih dahulu!", "Validasi Error", JOptionPane.WARNING_MESSAGE);
                txtLink.requestFocus();
                return;
            }
            if (!linkBaru.matches("^(https?://)([\\w.-]+)(:[0-9]+)?(/.*)?$")) {
                JOptionPane.showMessageDialog(this, "Format URL tidak valid! Harus diawali http:// atau https://", "Link Tidak Valid", JOptionPane.WARNING_MESSAGE);
                txtLink.requestFocus();
                return;
            }
        }

        modul.setNamaModul(judulBaru);
        modul.setDeskripsi(txtDeskripsi.getText().trim());
        modul.setTipeSumber(tipeBaru);
        modul.setLinkMateri(linkBaru);

        saved = true;
        dispose();
    }

    public boolean isSaved() { return saved; }
    public ModulModel getModul() { return modul; }
}