package controller;

import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import dao.RekapNilaiDAO;
import dao.UjianDAO;
import dao.UserDAO;
import dao.MapelDAO;
import model.RekapNilaiModel;
import model.SesiLogin;
import model.UjianModel;
import view.DashboardGuruView;

public class RekapNilaiController {

    private DashboardGuruView view;

    public RekapNilaiController(DashboardGuruView view) {
        this.view = view;
        initController();
    }

    private void initController() {
        view.getCbxPilihPaket().setModel(new javax.swing.DefaultComboBoxModel<>(
            new String[]{"-- Pilih Paket --", "Paket B", "Paket C"}));

        view.getCbxPilihPaket().addActionListener(e -> {
            String paket = (String) view.getCbxPilihPaket().getSelectedItem();
            if (paket == null || paket.startsWith("--")) return;

            String mapelGuru = getMapelGuru(SesiLogin.USERNAME_AKTIF);
            String[] daftarMaster = MapelDAO.getMapelByPaket(paket);
            java.util.List<String> listPilihan = new java.util.ArrayList<>();

            for (String m : daftarMaster) {
                for (String mAmampu : mapelGuru.split(", ")) {
                    if (m.trim().equalsIgnoreCase(mAmampu.trim())) {
                        listPilihan.add(m);
                    }
                }
            }

            view.getCbxPilihMapel().setModel(new javax.swing.DefaultComboBoxModel<>(
                listPilihan.toArray(new String[0])));
            refreshTabelRekap();
        });

        view.getCbxPilihMapel().addActionListener(e -> refreshTabelRekap());

        view.getBtnRilisLaporan().addActionListener(e -> {
            if (view.getTableRekapNilai().getRowCount() == 0) {
                JOptionPane.showMessageDialog(view, "⚠️ Tidak ada data untuk dirilis!");
                return;
            }
            simpanRekapGlobal();
        });
    }

    /** Helper: ambil mapel Guru dari DB */
    private String getMapelGuru(String username) {
        for (Object[] u : UserDAO.getAllUsers()) {
            if (u[0].equals(username)) return u[5] == null ? "" : u[5].toString();
        }
        return "";
    }

    /** Ambil nilai ujian siswa: UTS atau UAS */
    private double getNilaiUjian(String nisn, String mapel, String tipe) {
        String paketAktif = SesiLogin.TINGKAT_AKTIF;
        String mapelTrim = mapel.trim();

        for (UjianModel u : UjianDAO.getAll()) {
            if (u.getMapel() == null || !u.getMapel().trim().equalsIgnoreCase(mapelTrim)) continue;
            if (!u.getTipe().equalsIgnoreCase(tipe)) continue;
            if (!u.getPaket().equalsIgnoreCase(paketAktif)) continue;

            int skorPG = UjianDAO.getSkorPG(u.getIdUjian(), nisn);
            int skor = UjianDAO.getSkor(u.getIdUjian(), nisn);

            if (skor > 0) return (double) skor;
            if (skorPG > 0) return (double) skorPG;
            return 0.0;
        }
        return 0.0;
    }

    /** Ambil nilai rata-rata tugas siswa (JOIN ke tabel tugas) */
private double getNilaiTugas(String nama, String mapel) {
    double total = 0;
    int count = 0;
    String namaTrim = nama.trim();
    String mapelTrim = mapel.trim();

    String sql = "SELECT ts.nilai_siswa, ts.nilai_pg, ts.nilai_essay " +
                 "FROM tugas_siswa ts " +
                 "JOIN tugas t ON ts.id_tugas = t.id " +
                 "WHERE UPPER(ts.nama_siswa) = UPPER(?) " +
                 "AND UPPER(t.mapel) = UPPER(?)";

    try (java.sql.Connection c = config.KoneksiDB.createNewConnection();
         java.sql.PreparedStatement ps = c.prepareStatement(sql)) {
        ps.setString(1, namaTrim);
        ps.setString(2, mapelTrim);

        try (java.sql.ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int nilaiPG = rs.getInt("nilai_pg");
                int nilaiEssay = rs.getInt("nilai_essay");
                String nilaiSiswaStr = rs.getString("nilai_siswa");
                
                double nilai = 0;
                
                // PRIORITAS: hitung dari PG + Essay kalau ada
                if (nilaiPG > 0 && nilaiEssay > 0) {
                    nilai = (nilaiPG + nilaiEssay) / 2.0;
                } else if (nilaiPG > 0) {
                    nilai = nilaiPG;
                } else if (nilaiEssay > 0) {
                    nilai = nilaiEssay;
                } else if (nilaiSiswaStr != null && !nilaiSiswaStr.equals("-") 
                           && !nilaiSiswaStr.trim().isEmpty()) {
                    // Fallback: pakai nilai_siswa kalau PG & Essay kosong
                    try {
                        nilai = Double.parseDouble(nilaiSiswaStr.trim());
                    } catch (Exception e) { nilai = 0; }
                }
                
                if (nilai > 0) {
                    total += nilai;
                    count++;
                }
                
                System.out.println("DEBUG - Tugas: PG=" + nilaiPG + ", Essay=" + nilaiEssay 
                    + ", nilai_siswa=" + nilaiSiswaStr + " → nilai=" + nilai);
            }
        }
    } catch (java.sql.SQLException e) { e.printStackTrace(); }

    return (count > 0) ? (total / count) : 0.0;
}

    public void refreshTabelRekap() {
        String paket = (String) view.getCbxPilihPaket().getSelectedItem();
        String mapel = (String) view.getCbxPilihMapel().getSelectedItem();

        if (paket == null || !paket.equalsIgnoreCase(SesiLogin.TINGKAT_AKTIF)) {
            return;
        }
        if (mapel == null || mapel.trim().isEmpty()) {
            return;
        }

        DefaultTableModel model = (DefaultTableModel) view.getTableRekapNilai().getModel();
        model.setRowCount(0);

        String[] daftarSiswa = UserDAO.getSiswaByPaket(paket);

        for (String nama : daftarSiswa) {
            String nisnSiswa = "";
            for (Object[] u : UserDAO.getAllUsers()) {
                if (u[2].toString().equalsIgnoreCase(nama)) {
                    nisnSiswa = u[0].toString();
                    break;
                }
            }

            double nAbsen = AbsensiController.hitungPersentaseKehadiran(nama, mapel);
            double nUTS = getNilaiUjian(nisnSiswa, mapel, "UTS");
            double nUAS = getNilaiUjian(nisnSiswa, mapel, "UAS");
            double avgTugas = getNilaiTugas(nama, mapel);

            double total = (nAbsen * 0.1) + (nUTS * 0.2) + (nUAS * 0.3) + (avgTugas * 0.4);

            model.addRow(new Object[]{
                nama,
                String.format("%.1f", nAbsen),
                nUTS,
                nUAS,
                String.format("%.1f", avgTugas),
                String.format("%.2f", total)
            });
        }
    }

    // Menghitung nilai akhir (10% Absen + 20% UTS + 30% UAS + 40% Tugas) dan merilis ke rekap_nilai
    public void simpanRekapGlobal() {
        String paket = (String) view.getCbxPilihPaket().getSelectedItem();
        String mapel = (String) view.getCbxPilihMapel().getSelectedItem();

        DefaultTableModel model = (DefaultTableModel) view.getTableRekapNilai().getModel();

        RekapNilaiDAO.deleteByPaketMapel(paket, mapel);

        int tersimpan = 0;
        for (int i = 0; i < model.getRowCount(); i++) {
            String nama = model.getValueAt(i, 0).toString();
            String total = model.getValueAt(i, 5).toString();

            String nisnAsli = "";
            for (Object[] u : UserDAO.getAllUsers()) {
                if (u[2].toString().equalsIgnoreCase(nama)) {
                    nisnAsli = u[0].toString();
                    break;
                }
            }

            RekapNilaiDAO.insert(new RekapNilaiModel(nisnAsli, nama, mapel, total, paket));
            tersimpan++;
        }

        System.out.println("DEBUG - Rekap tersimpan: " + tersimpan + " baris untuk " + paket + " | " + mapel);

        JOptionPane.showMessageDialog(view,
            "✅ Data rekap berhasil dikirim ke Kepala PKBM!\n" +
            "Tersimpan: " + tersimpan + " siswa",
            "Sukses", JOptionPane.INFORMATION_MESSAGE);
    }
}