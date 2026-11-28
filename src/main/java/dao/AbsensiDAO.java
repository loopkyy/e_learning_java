package dao;

import config.KoneksiDB;
import model.AbsensiModel;
import model.AbsensiGuruModel;
import java.sql.*;
import java.util.*;

public class AbsensiDAO {

    // ==================== SISWA ====================

    public static void insertSiswa(AbsensiModel a) {
        String sql = "INSERT INTO absensi_siswa "
                + "(nisn, nama_siswa, waktu_check_in, status_siswa, dampak_nilai, "
                + "jam_ke, mapel, waktu_akses, paket, status) "
                + "VALUES (?,?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            ps.setString(1, a.getNisn());
            ps.setString(2, a.getNamaSiswa());
            ps.setString(3, a.getWaktuCheckIn());
            ps.setString(4, a.getStatusSiswa());
            ps.setString(5, a.getDampakNilai());
            ps.setString(6, a.getJamKe());
            ps.setString(7, a.getMapel());
            ps.setString(8, a.getWaktuAkses());
            ps.setString(9, a.getPaket());
            ps.setString(10, a.getStatus());
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public static List<AbsensiModel> getAllSiswa() {
        List<AbsensiModel> list = new ArrayList<>();
        String sql = "SELECT * FROM absensi_siswa ORDER BY id DESC";
        try (Statement st = KoneksiDB.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new AbsensiModel(
                    rs.getString("nisn"),
                    rs.getString("nama_siswa"),
                    rs.getString("waktu_check_in"),
                    rs.getString("status_siswa"),
                    rs.getString("dampak_nilai"),
                    rs.getString("jam_ke"),
                    rs.getString("mapel"),
                    rs.getString("waktu_akses"),
                    rs.getString("status"),
                    rs.getString("paket")
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public static List<AbsensiModel> getSiswaByPaket(String paket) {
        List<AbsensiModel> list = new ArrayList<>();
        String sql = "SELECT * FROM absensi_siswa WHERE paket=? ORDER BY id DESC";
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            ps.setString(1, paket);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new AbsensiModel(
                        rs.getString("nisn"),
                        rs.getString("nama_siswa"),
                        rs.getString("waktu_check_in"),
                        rs.getString("status_siswa"),
                        rs.getString("dampak_nilai"),
                        rs.getString("jam_ke"),
                        rs.getString("mapel"),
                        rs.getString("waktu_akses"),
                        rs.getString("status"),
                        rs.getString("paket")
                    ));
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public static void deleteAllSiswa() {
        try (Statement st = KoneksiDB.getConnection().createStatement()) {
            st.executeUpdate("DELETE FROM absensi_siswa");
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public static boolean sudahAbsenSiswa(String nisn, String jamKe, String mapel, String tgl) {
        String sql = "SELECT COUNT(*) FROM absensi_siswa WHERE nisn=? AND jam_ke=? AND mapel=? AND waktu_akses=?";
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            ps.setString(1, nisn);
            ps.setString(2, jamKe);
            ps.setString(3, mapel);
            ps.setString(4, tgl);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public static void hapusAbsenSiswa(String nisn, String jamKe, String mapel, String tgl) {
        String sql = "DELETE FROM absensi_siswa WHERE nisn=? AND jam_ke=? AND mapel=? AND waktu_akses=?";
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            ps.setString(1, nisn);
            ps.setString(2, jamKe);
            ps.setString(3, mapel);
            ps.setString(4, tgl);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public static void updateStatusAlfa(String jamKe, String mapel, String tgl) {
        String sql = "UPDATE absensi_siswa SET status_siswa='ALFA', status='ALFA' WHERE jam_ke=? AND mapel=? AND waktu_akses=?";
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            ps.setString(1, jamKe);
            ps.setString(2, mapel);
            ps.setString(3, tgl);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    // ==================== SINKRON JADWAL SISWA ====================

    public static void sinkronJadwalSiswaHariIni(String tanggalDB, String tanggalJadwal, String hariIni) {
        System.out.println("=== SINKRON JADWAL DIPANGGIL ===");
        System.out.println("tanggalDB=" + tanggalDB + ", tanggalJadwal=" + tanggalJadwal + ", hariIni=" + hariIni);

        String sqlJadwal = "SELECT id, paket, mapel, jam_mulai, jam_selesai, hari, tanggal FROM jadwal " +
                           "WHERE ((hari=? AND (tanggal IS NULL OR tanggal='')) OR tanggal=?) " +
                           "AND jam_mulai IS NOT NULL AND jam_selesai IS NOT NULL";
        Connection c = KoneksiDB.getConnection();
        try (PreparedStatement psJadwal = c.prepareStatement(sqlJadwal)) {
            psJadwal.setString(1, hariIni);
            psJadwal.setString(2, tanggalJadwal);
            try (ResultSet rsJadwal = psJadwal.executeQuery()) {
                int totalJadwal = 0;
                while (rsJadwal.next()) {
                    totalJadwal++;
                    String paket = rsJadwal.getString("paket");
                    String mapel = rsJadwal.getString("mapel");
                    String jamMulai = rsJadwal.getString("jam_mulai");
                    String jamSelesai = rsJadwal.getString("jam_selesai");
                    String jamKe = jamMulai + " - " + jamSelesai;

                    String sqlSiswa = "SELECT username, nama FROM users " +
                                      "WHERE role='Siswa' AND UPPER(paket) = UPPER(?)";
                    try (PreparedStatement psSiswa = c.prepareStatement(sqlSiswa)) {
                        psSiswa.setString(1, paket);
                        try (ResultSet rsSiswa = psSiswa.executeQuery()) {
                            while (rsSiswa.next()) {
                                String nisn = rsSiswa.getString("username");
                                String nama = rsSiswa.getString("nama");

                                String sqlInsert = "INSERT IGNORE INTO absensi_siswa " +
                                    "(nisn, nama_siswa, waktu_check_in, status_siswa, dampak_nilai, " +
                                    "jam_ke, mapel, waktu_akses, paket, status) " +
                                    "VALUES (?,?,?,?,?,?,?,?,?,?)";
                                try (PreparedStatement psIns = c.prepareStatement(sqlInsert)) {
                                    psIns.setString(1, nisn);
                                    psIns.setString(2, nama);
                                    psIns.setString(3, "--:--");
                                    psIns.setString(4, "BELUM");
                                    psIns.setString(5, "0 Poin");
                                    psIns.setString(6, jamKe);
                                    psIns.setString(7, mapel);
                                    psIns.setString(8, tanggalDB);
                                    psIns.setString(9, paket);
                                    psIns.setString(10, "BELUM");
                                    psIns.executeUpdate();
                                }
                            }
                        }
                    }
                }
                System.out.println("Total jadwal diproses: " + totalJadwal);
            }
        } catch (SQLException e) { 
            System.out.println("❌ ERROR SINKRON: " + e.getMessage());
            e.printStackTrace(); 
        }
    }

    public static int sinkronJadwalSpesifik(String tanggalDB, String paket, String mapel) {
        int totalInserted = 0;
        String sqlSiswa = "SELECT username, nama FROM users WHERE role='Siswa' AND UPPER(paket) = UPPER(?)";
        try (PreparedStatement psSiswa = KoneksiDB.getConnection().prepareStatement(sqlSiswa)) {
            psSiswa.setString(1, paket);
            try (ResultSet rsSiswa = psSiswa.executeQuery()) {
                while (rsSiswa.next()) {
                    String nisn = rsSiswa.getString("username");
                    String nama = rsSiswa.getString("nama");
                    String jamKe = getJamKeByPaketMapel(paket, mapel, tanggalDB);

                    String sqlInsert = "INSERT IGNORE INTO absensi_siswa " +
                        "(nisn, nama_siswa, waktu_check_in, status_siswa, dampak_nilai, " +
                        "jam_ke, mapel, waktu_akses, paket, status) " +
                        "VALUES (?,?,?,?,?,?,?,?,?,?)";
                    try (PreparedStatement psIns = KoneksiDB.getConnection().prepareStatement(sqlInsert)) {
                        psIns.setString(1, nisn);
                        psIns.setString(2, nama);
                        psIns.setString(3, "--:--");
                        psIns.setString(4, "BELUM");
                        psIns.setString(5, "0 Poin");
                        psIns.setString(6, jamKe);
                        psIns.setString(7, mapel);
                        psIns.setString(8, tanggalDB);
                        psIns.setString(9, paket);
                        psIns.setString(10, "BELUM");
                        int rows = psIns.executeUpdate();
                        if (rows > 0) totalInserted++;
                    }
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return totalInserted;
    }

    private static String getJamKeByPaketMapel(String paket, String mapel, String tanggalDB) {
        String sql = "SELECT jam_mulai, jam_selesai FROM jadwal " +
                     "WHERE UPPER(paket) = UPPER(?) AND UPPER(mapel) = UPPER(?) " +
                     "AND (tanggal = ? OR tanggal IS NULL OR tanggal = '') LIMIT 1";
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            ps.setString(1, paket);
            ps.setString(2, mapel);
            ps.setString(3, tanggalDB);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("jam_mulai") + " - " + rs.getString("jam_selesai");
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return "08:00 - 09:30";
    }

    // ==================== GURU: JAM OPERASIONAL ====================

    public static void setJamOperasional(String tanggal, String jamMulai, String jamSelesai, boolean aktif) {
        upsertSetting("jam_op_tanggal", tanggal);
        upsertSetting("jam_op_mulai", jamMulai);
        upsertSetting("jam_op_selesai", jamSelesai);
        upsertSetting("jam_op_aktif", String.valueOf(aktif));
    }

    private static void upsertSetting(String kunci, String nilai) {
        String sql = "INSERT INTO settings (kunci, nilai) VALUES (?, ?) ON DUPLICATE KEY UPDATE nilai=?";
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            ps.setString(1, kunci);
            ps.setString(2, nilai);
            ps.setString(3, nilai);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public static Object[] getJamOperasional() {
        String sql = "SELECT kunci, nilai FROM settings WHERE kunci IN " +
                     "('jam_op_tanggal','jam_op_mulai','jam_op_selesai','jam_op_aktif')";
        String tgl = null, mulai = null, selesai = null;
        boolean aktif = false;
        try (Statement s = KoneksiDB.getConnection().createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                String k = rs.getString("kunci");
                String v = rs.getString("nilai");
                switch (k) {
                    case "jam_op_tanggal": tgl = v; break;
                    case "jam_op_mulai": mulai = v; break;
                    case "jam_op_selesai": selesai = v; break;
                    case "jam_op_aktif": aktif = "true".equalsIgnoreCase(v); break;
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return new Object[]{ tgl, mulai, selesai, aktif };
    }

    public static boolean isOperasionalAktifHariIni(String tanggalHariIni) {
        Object[] o = getJamOperasional();
        if (o[0] == null) return false;
        return (Boolean) o[3] && tanggalHariIni.equals(o[0].toString());
    }

    // ==================== GURU: SINKRON JADWAL ====================

    public static void sinkronJadwalHariIni(String tanggalDB, String tanggalJadwal, String hariIni) {
        String sql = "INSERT IGNORE INTO absensi_guru " +
            "(jadwal_id, guru, paket, mapel, tanggal, jam_mulai_jadwal, jam_selesai_jadwal, status) " +
            "SELECT id, guru, paket, mapel, ?, jam_mulai, jam_selesai, 'BELUM' FROM jadwal " +
            "WHERE (hari=? OR tanggal=?) AND jam_mulai IS NOT NULL AND jam_selesai IS NOT NULL";
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            ps.setString(1, tanggalDB);
            ps.setString(2, hariIni);
            ps.setString(3, tanggalJadwal);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    // ==================== GURU: AMBIL DATA ====================

    public static List<AbsensiGuruModel> getAbsensiGuruByTanggal(String tanggal) {
        return queryAbsensiGuru("SELECT * FROM absensi_guru WHERE tanggal=? ORDER BY jam_mulai_jadwal ASC",
                            new String[]{tanggal});
    }

    public static List<AbsensiGuruModel> getAbsensiGuruByGuru(String guru, String tanggal) {
        return queryAbsensiGuru("SELECT * FROM absensi_guru WHERE guru=? AND tanggal=? ORDER BY jam_mulai_jadwal ASC",
                            new String[]{guru, tanggal});
    }

    private static List<AbsensiGuruModel> queryAbsensiGuru(String sql, String[] params) {
        List<AbsensiGuruModel> list = new ArrayList<>();
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) ps.setString(i + 1, params[i]);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRowGuru(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    private static AbsensiGuruModel mapRowGuru(ResultSet rs) throws SQLException {
        AbsensiGuruModel m = new AbsensiGuruModel();
        m.setId(rs.getInt("id"));
        m.setJadwalId(rs.getInt("jadwal_id"));
        m.setGuru(rs.getString("guru"));
        m.setPaket(rs.getString("paket"));
        m.setMapel(rs.getString("mapel"));
        m.setTanggal(rs.getString("tanggal"));
        m.setJamMulaiJadwal(rs.getString("jam_mulai_jadwal"));
        m.setJamSelesaiJadwal(rs.getString("jam_selesai_jadwal"));
        m.setJamAbsen(rs.getString("jam_absen"));
        m.setStatus(rs.getString("status"));
        m.setKeterangan(rs.getString("keterangan"));
        return m;
    }

    private static AbsensiGuruModel ambilAbsensiGuru(Connection c, int absensiId, String tanggalDB) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT * FROM absensi_guru WHERE id=? AND tanggal=?")) {
            ps.setInt(1, absensiId);
            ps.setString(2, tanggalDB);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRowGuru(rs) : null;
            }
        }
    }

    // ==================== GURU: ABSEN HADIR ====================

    public static String absenGuruHadir(int absensiId, String tanggalHariIni) {
        if (!isOperasionalAktifHariIni(tanggalHariIni)) {
            return "❌ Jam operasional absen belum dibuka oleh kepala PKBM!";
        }
        Object[] op = getJamOperasional();
        String jamOpMulai = (String) op[1];
        String jamOpSelesai = (String) op[2];

        Connection c = KoneksiDB.getConnection();
        try {
            AbsensiGuruModel m = ambilAbsensiGuru(c, absensiId, tanggalHariIni);
            if (m == null) return "❌ Jadwal tidak ditemukan untuk hari ini!";
            if (!"BELUM".equals(m.getStatus())) {
                return "⚠️ Sudah absen untuk jadwal ini (status: " + m.getStatus() + ")";
            }

            java.time.LocalTime now = java.time.LocalTime.now();
            java.time.LocalTime jm = java.time.LocalTime.parse(m.getJamMulaiJadwal());
            java.time.LocalTime js = java.time.LocalTime.parse(m.getJamSelesaiJadwal());
            java.time.LocalTime opM = java.time.LocalTime.parse(jamOpMulai);
            java.time.LocalTime opS = java.time.LocalTime.parse(jamOpSelesai);

            if (now.isBefore(opM) || now.isAfter(opS)) {
                return "❌ Di luar jam operasional absen (" + jamOpMulai + " - " + jamOpSelesai + ")";
            }
            if (now.isBefore(jm)) {
                return "⏳ Belum waktunya absen. Jadwal mulai pukul " + jm;
            }
            if (now.isAfter(js)) {
                return "⌛ Jadwal sudah selesai. Status otomatis ALPHA.";
            }
            long selisih = java.time.Duration.between(jm, now).toMinutes();
            if (selisih > 15) {
                return "⏰ Lewat 15 menit. HADIR sudah tidak bisa.\n" +
                       "Silakan pilih IZIN atau SAKIT (masih dalam jam jadwal).";
            }

            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE absensi_guru SET jam_absen=?, status='HADIR', keterangan='-' WHERE id=?")) {
                ps.setString(1, now.toString());
                ps.setInt(2, m.getId());
                ps.executeUpdate();
            }
            return null;
        } catch (SQLException e) {
            return "Error DB: " + e.getMessage();
        }
    }

    // ==================== GURU: ABSEN IZIN/SAKIT ====================

    public static String absenGuruIzinSakit(int absensiId, String status, String keterangan) {
        String tglDB = new java.text.SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date());
        if (!isOperasionalAktifHariIni(tglDB)) {
            return "❌ Jam operasional absen belum dibuka oleh kepala PKBM!";
        }
        if (!"IZIN".equals(status) && !"SAKIT".equals(status)) {
            return "❌ Status hanya boleh IZIN atau SAKIT.";
        }
        Object[] op = getJamOperasional();
        String jamOpMulai = (String) op[1];
        String jamOpSelesai = (String) op[2];

        Connection c = KoneksiDB.getConnection();
        try {
            AbsensiGuruModel m = ambilAbsensiGuru(c, absensiId, tglDB);
            if (m == null) return "❌ Jadwal tidak ditemukan untuk hari ini!";
            if (!"BELUM".equals(m.getStatus())) {
                return "⚠️ Sudah absen untuk jadwal ini (status: " + m.getStatus() + ")";
            }

            java.time.LocalTime now = java.time.LocalTime.now();
            java.time.LocalTime jm = java.time.LocalTime.parse(m.getJamMulaiJadwal());
            java.time.LocalTime js = java.time.LocalTime.parse(m.getJamSelesaiJadwal());
            java.time.LocalTime opM = java.time.LocalTime.parse(jamOpMulai);
            java.time.LocalTime opS = java.time.LocalTime.parse(jamOpSelesai);

            if (now.isBefore(opM) || now.isAfter(opS)) {
                return "❌ Di luar jam operasional absen (" + jamOpMulai + " - " + jamOpSelesai + ")";
            }
            if (now.isBefore(jm)) {
                return "⏳ Belum waktunya absen. Jadwal mulai pukul " + jm;
            }
            if (now.isAfter(js)) {
                return "⌛ Jadwal sudah selesai. Status otomatis ALPHA.";
            }
            long selisih = java.time.Duration.between(jm, now).toMinutes();
            if (selisih <= 15) {
                return "ℹ️ Masih dalam 15 menit pertama. Silakan absen HADIR, bukan IZIN/SAKIT.";
            }

            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE absensi_guru SET jam_absen=?, status=?, keterangan=? WHERE id=?")) {
                ps.setString(1, now.toString());
                ps.setString(2, status);
                ps.setString(3, keterangan == null || keterangan.isEmpty() ? "-" : keterangan);
                ps.setInt(4, m.getId());
                ps.executeUpdate();
            }
            return null;
        } catch (SQLException e) {
            return "Error DB: " + e.getMessage();
        }
    }

    // ==================== GURU: AUTO-ALPHA ====================

    public static int autoAlphaGuru(String tanggalDB) {
        String sql = "UPDATE absensi_guru SET status='ALPHA', keterangan='Tidak absen' " +
                     "WHERE tanggal=? AND status='BELUM' AND jam_selesai_jadwal < ?";
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            ps.setString(1, tanggalDB);
            ps.setString(2, java.time.LocalTime.now().toString());
            return ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); return 0; }
    }

    // ==================== GURU: REKAP ====================

    public static int[] rekapGuru(String tanggal) {
        int[] r = new int[6];
        String sql = "SELECT status, COUNT(*) FROM absensi_guru WHERE tanggal=? GROUP BY status";
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            ps.setString(1, tanggal);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String st = rs.getString(1); int n = rs.getInt(2);
                    switch (st) {
                        case "HADIR": r[0]+=n; break;
                        case "IZIN": r[1]+=n; break;
                        case "SAKIT": r[2]+=n; break;
                        case "ALPHA": r[3]+=n; break;
                        case "BELUM": r[4]+=n; break;
                        default: r[5]+=n; break;
                    }
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return r;
    }
    // ==================== SISWA: REKAP ====================

    public static int[] rekapSiswa(String tanggal) {
        int[] r = new int[6];
        String sql = "SELECT UPPER(status_siswa), COUNT(*) FROM absensi_siswa WHERE waktu_akses=? GROUP BY UPPER(status_siswa)";
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            ps.setString(1, tanggal);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String st = rs.getString(1);
                    int n = rs.getInt(2);
                    if (st == null) { r[5] += n; continue; }
                    switch (st) {
                        case "HADIR": r[0] += n; break;
                        case "IZIN":  r[1] += n; break;
                        case "SAKIT": r[2] += n; break;
                        case "ALFA":
                        case "ALPHA": r[3] += n; break;
                        case "BELUM": r[4] += n; break;
                        default:      r[5] += n; break;
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return r;
    }
}