package view;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import dao.UserDAO;
import model.SesiLogin;

public class ModalBuatSoalManual extends JDialog {

    // Komponen form
    private JComboBox<String> cbxPaket, cbxMapel;
    private JTextField txtJudul;
    private JSpinner spinDeadline;
    private JPanel panelSoal;
    private List<Object> daftarSoal = new ArrayList<>();
    private JButton btnTambahPG, btnTambahEssay, btnSimpan;

    private boolean saved = false;

    // Data hasil
    private String hasilPaket, hasilMapel, hasilJudul, hasilSoal, hasilTipeTugas;
    private Date hasilDeadline;

    public ModalBuatSoalManual(Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        setupListeners();
        setSize(750, 650);
        setLocationRelativeTo(parent);
    }

    private void initComponents() {
        setTitle("Buat Tugas Manual (PG / Essay)");
        setLayout(new BorderLayout());

        // Panel form atas
        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Paket
        gbc.gridx = 0; gbc.gridy = 0;
        panelForm.add(new JLabel("Tingkat Paket:"), gbc);
        gbc.gridx = 1;
        cbxPaket = new JComboBox<>(new String[]{"-- Pilih Paket --", "Paket B", "Paket C"});
        cbxPaket.setPreferredSize(new Dimension(250, 30));
        panelForm.add(cbxPaket, gbc);

        // Mapel
        gbc.gridx = 0; gbc.gridy = 1;
        panelForm.add(new JLabel("Mata Pelajaran:"), gbc);
        gbc.gridx = 1;
        cbxMapel = new JComboBox<>();
        cbxMapel.setPreferredSize(new Dimension(250, 30));
        panelForm.add(cbxMapel, gbc);

        // Judul
        gbc.gridx = 0; gbc.gridy = 2;
        panelForm.add(new JLabel("Judul Tugas:"), gbc);
        gbc.gridx = 1;
        txtJudul = new JTextField(25);
        panelForm.add(txtJudul, gbc);

        // Deadline (default +1 hari dari sekarang agar tidak langsung lewat)
        gbc.gridx = 0; gbc.gridy = 3;
        panelForm.add(new JLabel("Deadline:"), gbc);
        gbc.gridx = 1;
        Date besok = new Date(System.currentTimeMillis() + 24L * 60 * 60 * 1000);
        spinDeadline = new JSpinner(new SpinnerDateModel(besok, null, null, java.util.Calendar.MINUTE));
        JSpinner.DateEditor de = new JSpinner.DateEditor(spinDeadline, "dd-MM-yyyy HH:mm");
        spinDeadline.setEditor(de);
        panelForm.add(spinDeadline, gbc);

        // Panel tombol tambah soal
        JPanel panelTombolSoal = new JPanel(new FlowLayout());
        btnTambahPG = new JButton("+ Tambah Soal PG");
        btnTambahEssay = new JButton("+ Tambah Soal Essay");
        btnTambahPG.setBackground(new Color(59, 130, 246));
        btnTambahPG.setForeground(Color.WHITE);
        btnTambahEssay.setBackground(new Color(16, 185, 129));
        btnTambahEssay.setForeground(Color.WHITE);
        panelTombolSoal.add(btnTambahPG);
        panelTombolSoal.add(btnTambahEssay);

        // Panel daftar soal (scroll)
        panelSoal = new JPanel();
        panelSoal.setLayout(new BoxLayout(panelSoal, BoxLayout.Y_AXIS));
        JScrollPane scrollSoal = new JScrollPane(panelSoal);
        scrollSoal.setBorder(BorderFactory.createTitledBorder("Daftar Soal"));
        scrollSoal.setPreferredSize(new Dimension(700, 350));

        // Panel tombol simpan
        JPanel panelSimpan = new JPanel(new FlowLayout());
        btnSimpan = new JButton("💾 Simpan & Lanjutkan");
        btnSimpan.setBackground(new Color(34, 197, 94));
        btnSimpan.setForeground(Color.WHITE);
        btnSimpan.setPreferredSize(new Dimension(200, 40));
        panelSimpan.add(btnSimpan);

        // Susun layout utama
        JPanel panelCenter = new JPanel(new BorderLayout());
        panelCenter.add(panelTombolSoal, BorderLayout.NORTH);
        panelCenter.add(scrollSoal, BorderLayout.CENTER);

        add(panelForm, BorderLayout.NORTH);
        add(panelCenter, BorderLayout.CENTER);
        add(panelSimpan, BorderLayout.SOUTH);
    }

    private void setupListeners() {
        // Filter mapel berdasarkan paket & mapel yang diampu Guru via UserDAO.getDetailByUsername
        cbxPaket.addActionListener(e -> {
            String paket = (String) cbxPaket.getSelectedItem();
            if (paket == null || paket.contains("--")) {
                cbxMapel.setModel(new DefaultComboBoxModel<>(new String[]{"-- Pilih Mata Pelajaran --"}));
                return;
            }

            String mapelGuru = "";
            try {
                String[] detail = UserDAO.getDetailByUsername(SesiLogin.USERNAME_AKTIF);
                if (detail != null && detail.length > 1 && detail[1] != null) {
                    mapelGuru = detail[1];
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }

            String[] daftarMapel = getMapelByPaket(paket);
            List<String> listPilihan = new ArrayList<>();
            listPilihan.add("-- Pilih Mata Pelajaran --");

            for (String m : daftarMapel) {
                if (mapelGuru.isEmpty() || mapelGuru.equals("-") || mapelGuru.toLowerCase().contains(m.toLowerCase())) {
                    listPilihan.add(m);
                }
            }

            // Jika Guru mengampu mapel spesifik di luar daftar standar paket, tetap masukkan
            if (listPilihan.size() == 1 && !mapelGuru.isEmpty() && !mapelGuru.equals("-")) {
                for (String m : mapelGuru.split(",")) {
                    if (!m.trim().isEmpty()) {
                        listPilihan.add(m.trim());
                    }
                }
            }

            cbxMapel.setModel(new DefaultComboBoxModel<>(listPilihan.toArray(new String[0])));
        });

        btnTambahPG.addActionListener(e -> tambahSoalPG());
        btnTambahEssay.addActionListener(e -> tambahSoalEssay());
        btnSimpan.addActionListener(e -> {
            if (validasiForm()) {
                saved = true;
                dispose();
            }
        });

        // Trigger awal filter mapel
        cbxPaket.setSelectedIndex(0);
    }

    private String[] getMapelByPaket(String paket) {
        if ("Paket A".equalsIgnoreCase(paket)) {
            return new String[]{"Bahasa Indonesia", "Matematika", "IPA", "IPS", "PKn", "Pendidikan Agama"};
        } else if ("Paket B".equalsIgnoreCase(paket)) {
            return new String[]{"Bahasa Indonesia", "Bahasa Inggris", "Matematika", "IPA", "IPS", "PKn", "Informatika"};
        } else {
            return new String[]{"Bahasa Indonesia", "Bahasa Inggris", "Matematika", "Fisika", "Kimia", "Biologi", "Ekonomi", "Sosiologi", "Sejarah", "Informatika"};
        }
    }

    private void tambahSoalPG() {
        SoalPanelPG panel = new SoalPanelPG(daftarSoal.size() + 1);
        daftarSoal.add(panel);
        panelSoal.add(panel);
        panelSoal.revalidate();
        panelSoal.repaint();

        SwingUtilities.invokeLater(() -> {
            JScrollPane sp = (JScrollPane) SwingUtilities.getAncestorOfClass(JScrollPane.class, panelSoal);
            if (sp != null) {
                sp.getVerticalScrollBar().setValue(sp.getVerticalScrollBar().getMaximum());
            }
        });
    }

    private void tambahSoalEssay() {
        SoalPanelEssay panel = new SoalPanelEssay(daftarSoal.size() + 1);
        daftarSoal.add(panel);
        panelSoal.add(panel);
        panelSoal.revalidate();
        panelSoal.repaint();

        SwingUtilities.invokeLater(() -> {
            JScrollPane sp = (JScrollPane) SwingUtilities.getAncestorOfClass(JScrollPane.class, panelSoal);
            if (sp != null) {
                sp.getVerticalScrollBar().setValue(sp.getVerticalScrollBar().getMaximum());
            }
        });
    }

    private void perbaruiNomorSoal() {
        for (int i = 0; i < daftarSoal.size(); i++) {
            Object obj = daftarSoal.get(i);
            int nomorBaru = i + 1;
            if (obj instanceof SoalPanelPG) {
                ((SoalPanelPG) obj).setNomor(nomorBaru);
            } else if (obj instanceof SoalPanelEssay) {
                ((SoalPanelEssay) obj).setNomor(nomorBaru);
            }
        }
    }

    private boolean validasiForm() {
        String judul = txtJudul.getText().trim();
        String paket = (String) cbxPaket.getSelectedItem();
        String mapel = (String) cbxMapel.getSelectedItem();

        if (judul.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Judul tugas tidak boleh kosong!");
            return false;
        }

        if (paket == null || paket.contains("--")) {
            JOptionPane.showMessageDialog(this, "Pilih paket terlebih dahulu!");
            return false;
        }

        if (mapel == null || mapel.contains("--")) {
            JOptionPane.showMessageDialog(this, "Pilih mata pelajaran terlebih dahulu!");
            return false;
        }

        if (daftarSoal.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Minimal buat 1 soal!");
            return false;
        }

        // Validasi kelengkapan tiap soal
        int jumlahPG = 0;
        int jumlahEssay = 0;
        for (int i = 0; i < daftarSoal.size(); i++) {
            Object obj = daftarSoal.get(i);
            if (obj instanceof SoalPanelPG) {
                SoalPanelPG pg = (SoalPanelPG) obj;
                if (!pg.isLengkap()) {
                    JOptionPane.showMessageDialog(this, "Soal PG #" + (i + 1) + " belum lengkap (isi pertanyaan dan pilihan A-D)!");
                    return false;
                }
                jumlahPG++;
            } else if (obj instanceof SoalPanelEssay) {
                SoalPanelEssay es = (SoalPanelEssay) obj;
                if (!es.isLengkap()) {
                    JOptionPane.showMessageDialog(this, "Soal Essay #" + (i + 1) + " belum diisi pertanyaannya!");
                    return false;
                }
                jumlahEssay++;
            }
        }

        if (jumlahPG > 0 && jumlahEssay > 0) {
            hasilTipeTugas = "Campuran";
        } else if (jumlahPG > 0) {
            hasilTipeTugas = "Pilihan Ganda";
        } else {
            hasilTipeTugas = "Essay";
        }

        hasilJudul = judul;
        hasilPaket = paket;
        hasilMapel = mapel;
        hasilDeadline = (Date) spinDeadline.getValue();
        hasilSoal = kumpulkanSoal();

        return true;
    }

    private String kumpulkanSoal() {
        StringBuilder sb = new StringBuilder();
        for (Object obj : daftarSoal) {
            sb.append(obj.toString()).append("\n\n");
        }
        return sb.toString().trim();
    }

    // ========== GETTER UNTUK CONTROLLER ==========
    public boolean isSaved() { return saved; }
    public String getPaket() { return hasilPaket; }
    public String getMapel() { return hasilMapel; }
    public String getJudul() { return hasilJudul; }
    public Date getDeadline() { return hasilDeadline; }
    public String getSoal() { return hasilSoal; }
    public String getTipeTugas() { return hasilTipeTugas != null ? hasilTipeTugas : "Campuran"; }
    public String getFilePath() { return ""; }
    public String getPilihanA() { return ""; }
    public String getPilihanB() { return ""; }
    public String getPilihanC() { return ""; }
    public String getPilihanD() { return ""; }
    public String getKunciJawaban() { return ""; }

    // ========== PANEL SOAL PG ==========
    class SoalPanelPG extends JPanel {
        private JTextArea txtSoal;
        private JTextField txtA, txtB, txtC, txtD;
        private JComboBox<String> cbKunci;
        private int nomor;

        public SoalPanelPG(int nomor) {
            this.nomor = nomor;
            setLayout(new GridBagLayout());
            setBorder(BorderFactory.createTitledBorder("Soal PG #" + nomor));
            setBackground(new Color(240, 248, 255));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 5, 5, 5);
            gbc.fill = GridBagConstraints.HORIZONTAL;

            gbc.gridx = 0; gbc.gridy = 0;
            add(new JLabel("Soal:"), gbc);
            gbc.gridx = 1;
            txtSoal = new JTextArea(3, 40);
            txtSoal.setLineWrap(true);
            txtSoal.setWrapStyleWord(true);
            add(new JScrollPane(txtSoal), gbc);

            gbc.gridx = 0; gbc.gridy = 1;
            add(new JLabel("A:"), gbc);
            gbc.gridx = 1;
            txtA = new JTextField(30);
            add(txtA, gbc);

            gbc.gridx = 0; gbc.gridy = 2;
            add(new JLabel("B:"), gbc);
            gbc.gridx = 1;
            txtB = new JTextField(30);
            add(txtB, gbc);

            gbc.gridx = 0; gbc.gridy = 3;
            add(new JLabel("C:"), gbc);
            gbc.gridx = 1;
            txtC = new JTextField(30);
            add(txtC, gbc);

            gbc.gridx = 0; gbc.gridy = 4;
            add(new JLabel("D:"), gbc);
            gbc.gridx = 1;
            txtD = new JTextField(30);
            add(txtD, gbc);

            gbc.gridx = 0; gbc.gridy = 5;
            add(new JLabel("Kunci Jawaban:"), gbc);
            gbc.gridx = 1;
            cbKunci = new JComboBox<>(new String[]{"A", "B", "C", "D"});
            add(cbKunci, gbc);

            JButton btnHapus = new JButton("Hapus Soal");
            btnHapus.setBackground(new Color(239, 68, 68));
            btnHapus.setForeground(Color.WHITE);
            btnHapus.addActionListener(ev -> {
                panelSoal.remove(this);
                daftarSoal.remove(this);
                perbaruiNomorSoal();
                panelSoal.revalidate();
                panelSoal.repaint();
            });
            gbc.gridx = 1; gbc.gridy = 6;
            add(btnHapus, gbc);
        }

        public void setNomor(int nomor) {
            this.nomor = nomor;
            setBorder(BorderFactory.createTitledBorder("Soal PG #" + nomor));
        }

        public boolean isLengkap() {
            return !txtSoal.getText().trim().isEmpty()
                    && !txtA.getText().trim().isEmpty()
                    && !txtB.getText().trim().isEmpty()
                    && !txtC.getText().trim().isEmpty()
                    && !txtD.getText().trim().isEmpty();
        }

        @Override
        public String toString() {
            return "[SOAL PG " + nomor + "]\n" + txtSoal.getText().trim()
                    + "\n[A] " + txtA.getText().trim()
                    + "\n[B] " + txtB.getText().trim()
                    + "\n[C] " + txtC.getText().trim()
                    + "\n[D] " + txtD.getText().trim()
                    + "\n[KUNCI] " + cbKunci.getSelectedItem();
        }
    }

    // ========== PANEL SOAL ESSAY ==========
    class SoalPanelEssay extends JPanel {
        private JTextArea txtSoal;
        private int nomor;

        public SoalPanelEssay(int nomor) {
            this.nomor = nomor;
            setLayout(new BorderLayout(5, 5));
            setBorder(BorderFactory.createTitledBorder("Soal Essay #" + nomor));
            setBackground(new Color(255, 250, 240));

            txtSoal = new JTextArea(3, 50);
            txtSoal.setLineWrap(true);
            txtSoal.setWrapStyleWord(true);
            add(new JScrollPane(txtSoal), BorderLayout.CENTER);

            JButton btnHapus = new JButton("Hapus Soal");
            btnHapus.setBackground(new Color(239, 68, 68));
            btnHapus.setForeground(Color.WHITE);
            btnHapus.addActionListener(ev -> {
                panelSoal.remove(this);
                daftarSoal.remove(this);
                perbaruiNomorSoal();
                panelSoal.revalidate();
                panelSoal.repaint();
            });
            add(btnHapus, BorderLayout.SOUTH);
        }

        public void setNomor(int nomor) {
            this.nomor = nomor;
            setBorder(BorderFactory.createTitledBorder("Soal Essay #" + nomor));
        }

        public boolean isLengkap() {
            return !txtSoal.getText().trim().isEmpty();
        }

        @Override
        public String toString() {
            return "[SOAL ESSAY " + nomor + "]\n" + txtSoal.getText().trim() + "\n[KUNCI_ESSAY] (Dinilai manual)";
        }
    }
}