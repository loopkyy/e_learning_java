package controller;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import dao.AbsensiDAO;
import dao.SesiAbsensiDAO;
import dao.UserDAO;
import model.AbsensiModel;
import model.SesiLogin;
import model.DataAkademik;
import view.DashboardSiswaView;
import view.DashboardGuruView;
import view.ModalAbsenView;
import view.BukaSesiAbsenSiswaModal;

public class AbsensiController {

    private DashboardSiswaView viewSiswa;
    private DashboardGuruView viewGuru;
    private BukaSesiAbsenSiswaModal modalBukaSesi;

    public AbsensiController(DashboardSiswaView viewSiswa) {
        this.viewSiswa = viewSiswa;
        initControllerSiswa();
        tampilkanDataTabelSiswa();
    }

    public AbsensiController(DashboardGuruView viewGuru) {
        this.viewGuru = viewGuru;
        viewGuru.getCbxFilterPaketGuru().setModel(new DefaultComboBoxModel<>(DataAkademik.PAKET));
        initControllerGuru();
        refreshTabelAbsensiSiswaDiGuru();
    }

    // ==================== SISWA ====================
    private void initControllerSiswa() {
    viewSiswa.getAbsenbtn().addActionListener(e -> tampilkanDataTabelSiswa());

    viewSiswa.getTableAbsensi().addMouseListener(new java.awt.event.MouseAdapter() {
        @Override
        public void mouseClicked(java.awt.event.MouseEvent evt) {
            int barisTerpilih = viewSiswa.getTableAbsensi().getSelectedRow();
            if (barisTerpilih == -1) return;

            String jamKe = viewSiswa.getTableAbsensi().getValueAt(barisTerpilih, 0).toString();
            String mapel = viewSiswa.getTableAbsensi().getValueAt(barisTerpilih, 1).toString();
            String tgl = viewSiswa.getTableAbsensi().getValueAt(barisTerpilih, 2).toString();
            String status = viewSiswa.getTableAbsensi().getValueAt(barisTerpilih, 3).toString();

            // === CEK: SUDAH ABSEN BELUM? ===
            String statusUpper = (status == null) ? "" : status.trim().toUpperCase();
            boolean sudahAbsen = !statusUpper.isEmpty()
                    && !statusUpper.equals("BELUM")
                    && !statusUpper.equals("BELUM ABSEN")
                    && !statusUpper.equals("-");

            if (sudahAbsen) {
                JOptionPane.showMessageDialog(viewSiswa,
                    "⚠️ ANDA SUDAH ABSEN untuk jadwal ini!\n\n" +
                    "📅 Tanggal: " + tgl + "\n" +
                    "🕐 Jam: " + jamKe + "\n" +
                    "📚 Mapel: " + mapel + "\n" +
                    "📊 Status: " + statusUpper + "\n\n" +
                    "Absen hanya bisa dilakukan 1x per jadwal.\n" +
                    "Hubungi guru jika ada kesalahan.",
                    "Sudah Absen", JOptionPane.WARNING_MESSAGE);
                viewSiswa.getTableAbsensi().clearSelection();
                return;
            }

            // === VALIDASI JAM ===
            try {
                String[] jamSplit = jamKe.split(" - ");
                java.time.LocalTime waktuMulai = java.time.LocalTime.parse(jamSplit[0].trim());
                java.time.LocalTime sekarang = java.time.LocalTime.now();

                if (sekarang.isBefore(waktuMulai)) {
                    JOptionPane.showMessageDialog(viewSiswa,
                        "⏰ Sesi absen dimulai pukul " + jamSplit[0] + "\nSilakan tunggu hingga sesi dimulai.",
                        "Info", JOptionPane.INFORMATION_MESSAGE);
                    viewSiswa.getTableAbsensi().clearSelection();
                    return;
                }

                long selisihMenit = java.time.Duration.between(waktuMulai, sekarang).toMinutes();

                if (selisihMenit > 30) {
                    AbsensiDAO.updateStatusAlfa(jamKe, mapel, tgl);
                    tampilkanDataTabelSiswa();
                    JOptionPane.showMessageDialog(viewSiswa,
                        "❌ SESI ABSEN TELAH DITUTUP!\n\n" +
                        "Sesi dimulai pukul: " + jamSplit[0] + "\n" +
                        "Waktu sekarang: " + sekarang.format(DateTimeFormatter.ofPattern("HH:mm")) + "\n" +
                        "Batas akhir absen adalah 30 menit setelah sesi dimulai.\n\n" +
                        "Status Anda otomatis: ALFA",
                        "Peringatan", JOptionPane.WARNING_MESSAGE);
                    viewSiswa.getTableAbsensi().clearSelection();
                    return;
                }
            } catch (Exception ex) { }

            // === BUKA MODAL ABSEN ===
            AbsensiModel dataLiveKlik = new AbsensiModel(
                SesiLogin.USERNAME_AKTIF, SesiLogin.NAMA_AKTIF, "--:--", status, "0 Poin",
                jamKe, mapel, tgl, status, SesiLogin.TINGKAT_AKTIF
            );

            ModalAbsenView modal = new ModalAbsenView((java.awt.Frame) viewSiswa, true, dataLiveKlik);
            modal.setVisible(true);

            if (modal.isSuksesAbsen()) {
                String statusTerpilih = modal.btnAksi.getText();
                String waktuCheckInLive = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
                String dampak = statusTerpilih.equalsIgnoreCase("HADIR") ? "+5 Poin" : "0 Poin";

                // Update (bukan hapus-insert) biar aman
                AbsensiDAO.hapusAbsenSiswa(SesiLogin.USERNAME_AKTIF, jamKe, mapel, tgl);
                AbsensiDAO.insertSiswa(new AbsensiModel(
                    SesiLogin.USERNAME_AKTIF, SesiLogin.NAMA_AKTIF, waktuCheckInLive,
                    statusTerpilih, dampak, jamKe, mapel, tgl, statusTerpilih, SesiLogin.TINGKAT_AKTIF
                ));
                tampilkanDataTabelSiswa();
                JOptionPane.showMessageDialog(viewSiswa, "✅ Status kehadiran berhasil disimpan!");
                if (viewGuru != null) refreshTabelAbsensiSiswaDiGuru();
            }
            viewSiswa.getTableAbsensi().clearSelection();
        }
    });
}

    public void tampilkanDataTabelSiswa() {
        DefaultTableModel modelTabel = new DefaultTableModel(
            new String[]{"Jam Pelajaran", "Mata Pelajaran", "Tanggal", "Status Kehadiran"}, 0);

        for (AbsensiModel s : AbsensiDAO.getAllSiswa()) {
            if (s.getNisn() != null && s.getNisn().equals(SesiLogin.USERNAME_AKTIF)) {
                modelTabel.addRow(new Object[]{
                    s.getJamKe(), s.getMapel(), s.getWaktuAkses(),
                    s.getStatusSiswa() == null ? "" : s.getStatusSiswa().toUpperCase()
                });
            }
        }
        viewSiswa.getTableAbsensi().setModel(modelTabel);
    }

    // ==================== GURU ====================
    private void initControllerGuru() {
        // ===== TOMBOL BUKA SESI ABSEN SISWA (AUTO DARI JADWAL) =====
    viewGuru.getBtnPanggilModalSiswa().addActionListener(e -> {
    try {
        // Ambil paket & mapel yang dipilih guru
        String paket = (String) viewGuru.getCbxFilterPaketGuru().getSelectedItem();
        String mapel = (String) viewGuru.getCbxFilterMapelGuru().getSelectedItem();

        if (paket == null || paket.startsWith("--") || mapel == null || mapel.startsWith("--") || mapel.equals("Tidak ada mapel")) {
            JOptionPane.showMessageDialog(viewGuru, "⚠️ Pilih Paket dan Mapel terlebih dahulu di filter atas!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String tglDB = new java.text.SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date());
        String tglJadwal = new java.text.SimpleDateFormat("dd-MM-yyyy").format(new java.util.Date());

        // Panggil method sinkron spesifik
        int baru = AbsensiDAO.sinkronJadwalSpesifik(tglDB, paket, mapel);

        if (baru > 0) {
            JOptionPane.showMessageDialog(viewGuru,
                "✅ SESI ABSEN DIBUKA!\n\n" +
                "📅 Tanggal: " + tglJadwal + "\n" +
                "📚 Mapel: " + mapel + "\n" +
                "🎒 Paket: " + paket + "\n" +
                "📊 " + baru + " data absensi siswa ditambahkan.");
        } else {
            JOptionPane.showMessageDialog(viewGuru,
                "ℹ️ SESI SUDAH ADA / TIDAK ADA SISWA!\n\n" +
                "📅 Tanggal: " + tglJadwal + "\n" +
                "📚 Mapel: " + mapel + "\n" +
                "🎒 Paket: " + paket + "\n" +
                "📊 Tidak ada data baru (sudah dibuka atau siswa kosong).");
        }

        refreshTabelAbsensiSiswaDiGuru();
    } catch (Exception ex) {
        JOptionPane.showMessageDialog(viewGuru, "Error: " + ex.getMessage());
    }
});

        // Filter paket → isi mapel (pakai MapelDAO + fallback split, sama seperti ModulGuruController)
viewGuru.getCbxFilterPaketGuru().addActionListener(e -> {
    String paket = viewGuru.getCbxFilterPaketGuru().getSelectedItem().toString();
    if (paket == null || paket.startsWith("--")) {
        viewGuru.getCbxFilterMapelGuru().setModel(new DefaultComboBoxModel<>(new String[]{}));
        return;
    }

    String mapelGuru = getMapelGuru(SesiLogin.USERNAME_AKTIF);
    String[] daftarMaster = dao.MapelDAO.getMapelByPaket(paket);

    // Pecah mapel Guru berdasarkan koma
    java.util.List<String> mapelGuruList = new java.util.ArrayList<>();
    for (String m : mapelGuru.split(",")) {
        mapelGuruList.add(m.trim().toLowerCase());
    }

    java.util.List<String> listPilihan = new java.util.ArrayList<>();
    for (String mapelMaster : daftarMaster) {
        if (mapelGuruList.contains(mapelMaster.trim().toLowerCase())) {
            listPilihan.add(mapelMaster);
        }
    }

    // Debug
    System.out.println("=== FILTER ABSENSI ===");
    System.out.println("Paket: " + paket);
    System.out.println("Mapel Guru (raw): " + mapelGuru);
    System.out.println("Mapel Guru List: " + mapelGuruList);
    System.out.println("Daftar Master: " + java.util.Arrays.toString(daftarMaster));
    System.out.println("Mapel Pilihan: " + listPilihan);

    if (listPilihan.isEmpty()) {
        viewGuru.getCbxFilterMapelGuru().setModel(new DefaultComboBoxModel<>(new String[]{"Tidak ada mapel"}));
    } else {
        viewGuru.getCbxFilterMapelGuru().setModel(new DefaultComboBoxModel<>(listPilihan.toArray(new String[0])));
    }
    filterTabelAbsensi();
});
    }

    // ==================== ABSEN SAYA (GURU) ====================
    public void refreshAbsenSaya() {
        if (viewGuru == null || viewGuru.getTableAbsenSaya() == null) return;

        String tglDB = new java.text.SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date());
        String tglJadwal = new java.text.SimpleDateFormat("dd-MM-yyyy").format(new java.util.Date());
        String hariIni = new java.text.SimpleDateFormat("EEEE", new java.util.Locale("id", "ID")).format(new java.util.Date());

        AbsensiDAO.sinkronJadwalHariIni(tglDB, tglJadwal, hariIni);
        AbsensiDAO.autoAlphaGuru(tglDB);

        DefaultTableModel model = (DefaultTableModel) viewGuru.getTableAbsenSaya().getModel();
        model.setRowCount(0);

        java.util.List<model.AbsensiGuruModel> list = AbsensiDAO.getAbsensiGuruByGuru(SesiLogin.NAMA_AKTIF, tglDB);
        for (model.AbsensiGuruModel m : list) {
            boolean belum = "BELUM".equals(m.getStatus());
            model.addRow(new Object[]{
                m.getId(),
                m.getJamMulaiJadwal() + " - " + m.getJamSelesaiJadwal(),
                m.getMapel(), m.getPaket(), m.getStatus(),
                m.getKeterangan() == null ? "-" : m.getKeterangan(),
                belum ? "Hadir" : "-",
                belum ? "Izin" : "-",
                belum ? "Sakit" : "-"
            });
        }
    }

    // ==================== HELPER ====================
   private String getMapelGuru(String username) {
    java.util.List<String> semuaMapel = new java.util.ArrayList<>();
    for (Object[] u : UserDAO.getAllUsers()) {
        if (u[0] != null && u[0].toString().equalsIgnoreCase(username)) {
            String m = (u[5] == null) ? "" : u[5].toString().trim();
            if (!m.isEmpty() && !semuaMapel.contains(m)) {
                semuaMapel.add(m);
            }
        }
    }
    return String.join(", ", semuaMapel);
}

    public void filterTabelAbsensi() {
    String mapelFilter = viewGuru.getCbxFilterMapelGuru().getSelectedItem() != null
                         ? viewGuru.getCbxFilterMapelGuru().getSelectedItem().toString().trim() : "";
    String paketFilter = viewGuru.getCbxFilterPaketGuru().getSelectedItem() != null
                         ? viewGuru.getCbxFilterPaketGuru().getSelectedItem().toString().trim() : "";

    DefaultTableModel modelTabel = (DefaultTableModel) viewGuru.getTableAbsensiSiswa().getModel();
    modelTabel.setRowCount(0);

    System.out.println("=== FILTER TABEL ABSENSI ===");
    System.out.println("Paket Filter: [" + paketFilter + "]");
    System.out.println("Mapel Filter: [" + mapelFilter + "]");

    if (mapelFilter.equals("-- Pilih Mapel --") || mapelFilter.isEmpty()
            || paketFilter.startsWith("--") || paketFilter.isEmpty()) {
        System.out.println("Filter belum valid, keluar.");
        return;
    }

    int count = 0;
    for (AbsensiModel s : AbsensiDAO.getAllSiswa()) {
        String paketData = s.getPaket() != null ? s.getPaket().trim() : "";
        String mapelData = s.getMapel() != null ? s.getMapel().trim() : "";

        if (mapelData.equalsIgnoreCase(mapelFilter)
                && paketData.equalsIgnoreCase(paketFilter)) {
            modelTabel.addRow(new Object[]{
                s.getNisn(), s.getNamaSiswa(), s.getWaktuAkses(),
                s.getWaktuCheckIn(), s.getStatusSiswa(), s.getDampakNilai()
            });
            count++;
        }
    }
    System.out.println("Baris ditemukan: " + count);
}

   public static double hitungPersentaseKehadiran(String namaSiswa, String mapel) {
    int totalSesi = 0, hadir = 0;
    boolean pernahDiabsen = false;
    
    for (AbsensiModel s : AbsensiDAO.getAllSiswa()) {
        if (s.getNamaSiswa() != null 
                && s.getNamaSiswa().equalsIgnoreCase(namaSiswa)
                && s.getMapel() != null 
                && s.getMapel().equalsIgnoreCase(mapel)) {  // ← FILTER PER MAPEL
            pernahDiabsen = true;
            totalSesi++;
            if ("HADIR".equalsIgnoreCase(s.getStatusSiswa())) hadir++;
        }
    }
    
    if (!pernahDiabsen || totalSesi == 0) return 0.0;
    
    // Persentase kehadiran (0 - 100)
    return ((double) hadir / totalSesi) * 100;
}

    public void refreshTabelAbsensiSiswaDiGuru() {
        filterTabelAbsensi();
    }
}