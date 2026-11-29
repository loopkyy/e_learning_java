package controller;

import view.DashboardKepalaView;
import model.JadwalModel;
import dao.JadwalDAO;
import dao.UserDAO;
import dao.MapelDAO;
import model.DataAkademik;
import javax.swing.*;
import java.awt.*;
import javax.swing.table.DefaultTableModel;
import java.util.List;

public class JadwalKepalaController {

    private DashboardKepalaView view;
    private JTable tableJadwal;
    private JComboBox<String> cbxPaket, cbxMapel, cbxGuru, cbxHari;
    private JTextField txtTanggal, txtJamMulai, txtJamSelesai;
    private JButton btnTambah, btnEdit, btnHapus, btnRefresh;

    public JadwalKepalaController(DashboardKepalaView view) {
        this.view = view;
        initUI();
        initController();
        refreshTabel();
    }

    private void initUI() {
        JPanel pageJadwal = new JPanel(new BorderLayout());
        pageJadwal.setBackground(java.awt.Color.WHITE);

        // ===== FORM =====
        JPanel panelForm = new JPanel(new java.awt.GridLayout(0, 2, 10, 5));
        panelForm.setBorder(BorderFactory.createTitledBorder("Tambah / Edit Jadwal"));
        panelForm.setBackground(java.awt.Color.WHITE);

        cbxPaket = new JComboBox<>(new String[]{"-- Pilih Paket --", "Paket B", "Paket C"});
        cbxMapel = new JComboBox<>();
        cbxGuru = new JComboBox<>();   // ← otomatis diisi dari mapel
        cbxHari = new JComboBox<>(new String[]{"-- Pilih Hari --", "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu"});
        txtTanggal = new JTextField();
        txtTanggal.putClientProperty("JTextField.placeholderText", "Opsional: 15-11-2026");
        txtJamMulai = new JTextField();
        txtJamMulai.putClientProperty("JTextField.placeholderText", "08:00");
        txtJamSelesai = new JTextField();
        txtJamSelesai.putClientProperty("JTextField.placeholderText", "10:00");

        panelForm.add(new JLabel("Paket:")); panelForm.add(cbxPaket);
        panelForm.add(new JLabel("Mapel:")); panelForm.add(cbxMapel);
        panelForm.add(new JLabel("Guru:")); panelForm.add(cbxGuru);   // ← readonly
        panelForm.add(new JLabel("Hari (rutin):")); panelForm.add(cbxHari);
        panelForm.add(new JLabel("Tanggal (spesifik):")); panelForm.add(txtTanggal);
        panelForm.add(new JLabel("Jam Mulai:")); panelForm.add(txtJamMulai);
        panelForm.add(new JLabel("Jam Selesai:")); panelForm.add(txtJamSelesai);

        JPanel panelTombol = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));
        btnTambah = new JButton("➕ Tambah");
        btnEdit = new JButton("✏️ Edit");
        btnHapus = new JButton("🗑️ Hapus");
        btnRefresh = new JButton("🔄 Refresh");
        btnTambah.setBackground(new java.awt.Color(34, 197, 94));
        btnTambah.setForeground(java.awt.Color.WHITE);
        btnEdit.setBackground(new java.awt.Color(234, 179, 8));
        btnEdit.setForeground(java.awt.Color.WHITE);
        btnHapus.setBackground(new java.awt.Color(220, 38, 38));
        btnHapus.setForeground(java.awt.Color.WHITE);
        panelTombol.add(btnTambah);
        panelTombol.add(btnEdit);
        panelTombol.add(btnHapus);
        panelTombol.add(btnRefresh);
        panelForm.add(new JLabel()); panelForm.add(panelTombol);

        pageJadwal.add(panelForm, BorderLayout.NORTH);

        // ===== TABEL =====
        tableJadwal = new JTable();
        tableJadwal.setModel(new DefaultTableModel(
            new Object[][]{},
            new String[]{"ID", "Paket", "Mapel", "Guru", "Hari", "Tanggal", "Jam Mulai", "Jam Selesai"}
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        });
        tableJadwal.setRowHeight(30);
        pageJadwal.add(new JScrollPane(tableJadwal), BorderLayout.CENTER);

        view.getPanelKonten().add(pageJadwal, "card_jadwal");
        view.getPanelKonten().revalidate();
        view.getPanelKonten().repaint();
    }

    private void initController() {
        // Paket → Mapel
        cbxPaket.addActionListener(e -> {
            String paket = (String) cbxPaket.getSelectedItem();
            cbxMapel.removeAllItems();
            cbxGuru.removeAllItems();
            if (paket == null || paket.startsWith("--")) {
                return;
            }
            String[] mapelList = MapelDAO.getMapelByPaket(paket);
            for (String m : mapelList) {
                cbxMapel.addItem(m);
            }
        });

        // Mapel → Guru otomatis (dari data users)
        cbxMapel.addActionListener(e -> {
            String paket = (String) cbxPaket.getSelectedItem();
            String mapel = (String) cbxMapel.getSelectedItem();
            cbxGuru.removeAllItems();
            if (paket == null || mapel == null || paket.startsWith("--")) {
                return;
            }

            // Ambil Guru yang ampu mapel ini
            for (Object[] u : UserDAO.getAllUsers()) {
                if ("Guru".equalsIgnoreCase(String.valueOf(u[3]))
                        && paket.equalsIgnoreCase(String.valueOf(u[4]))
                        && mapel.equalsIgnoreCase(String.valueOf(u[5]))) {
                    cbxGuru.addItem(String.valueOf(u[2])); // ← nama Guru
                }
            }

            // Kalau hanya 1 Guru, langsung pilih
            if (cbxGuru.getItemCount() == 1) {
                cbxGuru.setSelectedIndex(0);
            }
        });

       // Tambah
        btnTambah.addActionListener(e -> {
            try {
                String paket = (String) cbxPaket.getSelectedItem();
                String mapel = (String) cbxMapel.getSelectedItem();
                String guru = (String) cbxGuru.getSelectedItem();
                String hari = cbxHari.getSelectedItem().toString().startsWith("--") ? null : (String) cbxHari.getSelectedItem();
                String tanggal = txtTanggal.getText().trim().isEmpty() ? null : txtTanggal.getText().trim();
                String jamMulai = txtJamMulai.getText().trim();
                String jamSelesai = txtJamSelesai.getText().trim();

                if (!validasiInputJadwal(paket, mapel, guru, hari, tanggal, jamMulai, jamSelesai)) {
                    return;
                }

                if (isJadwalBentrok(paket, guru, hari, tanggal, jamMulai, jamSelesai, -1)) {
                    return;
                }

                JadwalModel j = new JadwalModel(
                    paket,
                    mapel,
                    guru,
                    hari,
                    tanggal,
                    jamMulai,
                    jamSelesai
                );
                JadwalDAO.insert(j);
                refreshTabel();
                clearForm();
                JOptionPane.showMessageDialog(view, "✅ Jadwal ditambahkan!");
            } catch (Exception ex) { JOptionPane.showMessageDialog(view, "Error: " + ex.getMessage()); }
        });

        // Edit
        btnEdit.addActionListener(e -> {
            int row = tableJadwal.getSelectedRow();
            if (row == -1) { JOptionPane.showMessageDialog(view, "Pilih jadwal dulu!"); return; }
            try {
                int idJadwal = Integer.parseInt(tableJadwal.getValueAt(row, 0).toString());
                String paket = (String) cbxPaket.getSelectedItem();
                String mapel = (String) cbxMapel.getSelectedItem();
                String guru = (String) cbxGuru.getSelectedItem();
                String hari = cbxHari.getSelectedItem().toString().startsWith("--") ? null : (String) cbxHari.getSelectedItem();
                String tanggal = txtTanggal.getText().trim().isEmpty() ? null : txtTanggal.getText().trim();
                String jamMulai = txtJamMulai.getText().trim();
                String jamSelesai = txtJamSelesai.getText().trim();

                if (!validasiInputJadwal(paket, mapel, guru, hari, tanggal, jamMulai, jamSelesai)) {
                    return;
                }

                if (isJadwalBentrok(paket, guru, hari, tanggal, jamMulai, jamSelesai, idJadwal)) {
                    return;
                }

                JadwalModel j = new JadwalModel(
                    paket,
                    mapel,
                    guru,
                    hari,
                    tanggal,
                    jamMulai,
                    jamSelesai
                );
                j.setId(idJadwal);
                JadwalDAO.update(j);
                refreshTabel();
                clearForm();
                JOptionPane.showMessageDialog(view, "✅ Jadwal diupdate!");
            } catch (Exception ex) { JOptionPane.showMessageDialog(view, "Error: " + ex.getMessage()); }
        });

        // Hapus
        btnHapus.addActionListener(e -> {
            int row = tableJadwal.getSelectedRow();
            if (row == -1) { JOptionPane.showMessageDialog(view, "Pilih jadwal dulu!"); return; }
            int id = Integer.parseInt(tableJadwal.getValueAt(row, 0).toString());
            int konfirmasi = JOptionPane.showConfirmDialog(view, "Yakin hapus jadwal ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (konfirmasi == JOptionPane.YES_OPTION) {
                JadwalDAO.delete(id);
                refreshTabel();
                clearForm();
                JOptionPane.showMessageDialog(view, "✅ Jadwal dihapus!");
            }
        });

        // Refresh
        btnRefresh.addActionListener(e -> refreshTabel());

        // Klik tabel → isi form
        tableJadwal.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = tableJadwal.getSelectedRow();
                if (row == -1) return;
                cbxPaket.setSelectedItem(tableJadwal.getValueAt(row, 1).toString());
                cbxMapel.setSelectedItem(tableJadwal.getValueAt(row, 2).toString());
                cbxGuru.setSelectedItem(tableJadwal.getValueAt(row, 3).toString());
                Object hari = tableJadwal.getValueAt(row, 4);
                if (hari != null && !hari.toString().equals("-")) cbxHari.setSelectedItem(hari.toString());
                Object tgl = tableJadwal.getValueAt(row, 5);
                txtTanggal.setText(tgl == null || tgl.toString().equals("-") ? "" : tgl.toString());
                txtJamMulai.setText(tableJadwal.getValueAt(row, 6).toString());
                txtJamSelesai.setText(tableJadwal.getValueAt(row, 7).toString());
            }
        });
    }

    private void refreshTabel() {
        DefaultTableModel model = (DefaultTableModel) tableJadwal.getModel();
        model.setRowCount(0);
        for (JadwalModel j : JadwalDAO.getAll()) {
            model.addRow(new Object[]{
                j.getId(), j.getPaket(), j.getMapel(), j.getGuru(),
                j.getHari() == null ? "-" : j.getHari(),
                j.getTanggal() == null ? "-" : j.getTanggal(),
                j.getJamMulai(), j.getJamSelesai()
            });
        }
    }

    private void clearForm() {
        cbxPaket.setSelectedIndex(0);
        cbxMapel.removeAllItems();
        cbxGuru.removeAllItems();
        cbxHari.setSelectedIndex(0);
        txtTanggal.setText("");
        txtJamMulai.setText("");
        txtJamSelesai.setText("");
    }
    private boolean isJadwalBentrok(String paket, String guru, String hari, String tanggal, String jamMulaiBaru, String jamSelesaiBaru, int excludeId) {
        final int JEDA_MENIT = 15; // Jeda wajib antar mapel (dalam menit)

        try {
            java.time.LocalTime mulaiBaru = java.time.LocalTime.parse(jamMulaiBaru);
            java.time.LocalTime selesaiBaru = java.time.LocalTime.parse(jamSelesaiBaru);

            if (!selesaiBaru.isAfter(mulaiBaru)) {
                JOptionPane.showMessageDialog(view, "⚠️ Jam selesai harus lebih akhir dari jam mulai!");
                return true;
            }

            for (JadwalModel j : JadwalDAO.getAll()) {
                // Abaikan baris yang sedang diedit sendiri
                if (j.getId() == excludeId) continue;

                // Cek apakah di Hari atau Tanggal yang sama
                boolean waktuSama = false;
                if (tanggal != null && !tanggal.isEmpty() && tanggal.equals(j.getTanggal())) {
                    waktuSama = true;
                } else if (hari != null && !hari.isEmpty() && hari.equalsIgnoreCase(j.getHari())) {
                    waktuSama = true;
                }

                if (waktuSama) {
                    java.time.LocalTime mulaiLama = java.time.LocalTime.parse(j.getJamMulai());
                    java.time.LocalTime selesaiLama = java.time.LocalTime.parse(j.getJamSelesai());

                    // Rentang terlarang termasuk jeda 15 menit sebelum & sesudah jadwal lama
                    java.time.LocalTime batasAwalTerlarang = mulaiLama.minusMinutes(JEDA_MENIT);
                    java.time.LocalTime batasAkhirTerlarang = selesaiLama.plusMinutes(JEDA_MENIT);

                    boolean jamTabrakan = mulaiBaru.isBefore(batasAkhirTerlarang) && selesaiBaru.isAfter(batasAwalTerlarang);

                    if (jamTabrakan) {
                        // 1. Cek bentrok di Paket yang sama
                        if (paket.equalsIgnoreCase(j.getPaket())) {
                            JOptionPane.showMessageDialog(view,
                                    "❌ JADWAL KELAS BENTROK / KURANG JEDA " + JEDA_MENIT + " MENIT!\n\n"
                                    + paket + " sudah memiliki jadwal:\n"
                                    + "• Mapel : " + j.getMapel() + "\n"
                                    + "• Guru  : " + j.getGuru() + "\n"
                                    + "• Jam   : " + j.getJamMulai() + " - " + j.getJamSelesai() + "\n\n"
                                    + "💡 Mulai paling cepat pukul " + batasAkhirTerlarang
                                    + " atau selesai maksimal pukul " + batasAwalTerlarang + ".",
                                    "Peringatan Jadwal Bentrok", JOptionPane.WARNING_MESSAGE);
                            return true;
                        }

                        // 2. Cek bentrok Guru yang sama di Paket berbeda (misal Paket B & Paket C)
                        if (guru.equalsIgnoreCase(j.getGuru())) {
                            JOptionPane.showMessageDialog(view,
                                    "❌ JADWAL GURU BENTROK ANTAR PAKET!\n\n"
                                    + "Guru " + j.getGuru() + " sudah terjadwal mengajar:\n"
                                    + "• Paket : " + j.getPaket() + "\n"
                                    + "• Mapel : " + j.getMapel() + "\n"
                                    + "• Jam   : " + j.getJamMulai() + " - " + j.getJamSelesai() + "\n\n"
                                    + "💡 Beri jeda minimal " + JEDA_MENIT + " menit bagi guru untuk berpindah kelas.",
                                    "Peringatan Bentrok Guru", JOptionPane.WARNING_MESSAGE);
                            return true;
                        }
                    }
                }
            }
        } catch (java.time.format.DateTimeParseException e) {
            JOptionPane.showMessageDialog(view, "⚠️ Format jam salah! Gunakan format HH:MM (contoh: 08:00)");
            return true;
        }
        return false;
    }

    // Memvalidasi kelengkapan form jadwal serta format tanggal (dd-MM-yyyy) dan jam (HH:mm)
    private boolean validasiInputJadwal(String paket, String mapel, String guru,
                                        String hari, String tanggal,
                                        String jamMulai, String jamSelesai) {
        if (paket == null || paket.startsWith("--")) {
            JOptionPane.showMessageDialog(view, "Silakan pilih Paket terlebih dahulu!", "Validasi Jadwal", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (mapel == null || mapel.trim().isEmpty()) {
            JOptionPane.showMessageDialog(view, "Silakan pilih Mata Pelajaran terlebih dahulu!", "Validasi Jadwal", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (guru == null || guru.trim().isEmpty()) {
            JOptionPane.showMessageDialog(view, "⚠️ Tidak ada Guru untuk mapel ini!", "Validasi Jadwal", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (hari == null && tanggal == null) {
            JOptionPane.showMessageDialog(view, "Isi minimal Hari (rutin) atau Tanggal (spesifik)!", "Validasi Jadwal", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (tanggal != null) {
            try {
                java.time.format.DateTimeFormatter fmtTgl = java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy");
                java.time.LocalDate.parse(tanggal, fmtTgl);
            } catch (java.time.format.DateTimeParseException ex) {
                JOptionPane.showMessageDialog(view, "⚠️ Format tanggal salah! Gunakan DD-MM-YYYY (contoh: 15-11-2026).", "Validasi Jadwal", JOptionPane.WARNING_MESSAGE);
                return false;
            }
        }
        if (jamMulai.isEmpty() || jamSelesai.isEmpty()) {
            JOptionPane.showMessageDialog(view, "Jam Mulai dan Jam Selesai wajib diisi!", "Validasi Jadwal", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        try {
            java.time.format.DateTimeFormatter fmtJam = java.time.format.DateTimeFormatter.ofPattern("HH:mm");
            java.time.LocalTime tMulai = java.time.LocalTime.parse(jamMulai, fmtJam);
            java.time.LocalTime tSelesai = java.time.LocalTime.parse(jamSelesai, fmtJam);
            if (!tSelesai.isAfter(tMulai)) {
                JOptionPane.showMessageDialog(view, "Jam Selesai harus lebih besar dari Jam Mulai!", "Validasi Jadwal", JOptionPane.WARNING_MESSAGE);
                return false;
            }
        } catch (java.time.format.DateTimeParseException ex) {
            JOptionPane.showMessageDialog(view, "⚠️ Format jam salah! Gunakan HH:mm (contoh: 08:00).", "Validasi Jadwal", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }
}