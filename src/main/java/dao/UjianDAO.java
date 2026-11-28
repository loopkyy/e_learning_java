package dao;

import config.KoneksiDB;
import model.UjianModel;
import java.sql.*;
import java.util.*;

public class UjianDAO {

    // ============================================================
    // BAGIAN A — HEADER + SOAL
    // ============================================================

    /** Insert ujian lengkap (header + semua soal) */
    public static void insert(UjianModel u) {
        // Generate id di DAO (bukan di model)
        String idUjian = "UJ_" + System.currentTimeMillis() + "_" + (int)(Math.random() * 1000);
        u.setIdUjian(idUjian);

        // 1. Header
        String sql = "INSERT INTO ujian (id_ujian, paket, mapel, tanggal_mulai, tanggal_tutup, durasi, status, tipe) VALUES (?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            ps.setString(1, u.getIdUjian());
            ps.setString(2, u.getPaket());
            ps.setString(3, u.getMapel());
            ps.setTimestamp(4, new Timestamp(u.getTanggalMulai().getTime()));
            ps.setTimestamp(5, new Timestamp(u.getTanggalTutup().getTime()));
            ps.setString(6, u.getDurasi());
            ps.setString(7, u.getStatus());
            ps.setString(8, u.getTipe());
            ps.executeUpdate();
            System.out.println("DEBUG - ✅ Ujian di-insert: id=" + u.getIdUjian());
        } catch (SQLException e) { e.printStackTrace(); return; }

        // 2. Soal
        String sqlSoal = "INSERT INTO ujian_soal (id_ujian, no_soal, pertanyaan, pilihan_a, pilihan_b, pilihan_c, pilihan_d, kunci) VALUES (?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sqlSoal)) {
            int no = 1;
            for (String[] s : u.getListSoal()) {
                ps.setString(1, u.getIdUjian());
                ps.setInt(2, no++);
                ps.setString(3, s.length > 0 ? s[0] : "");
                ps.setString(4, s.length > 1 ? s[1] : "");
                ps.setString(5, s.length > 2 ? s[2] : "");
                ps.setString(6, s.length > 3 ? s[3] : "");
                ps.setString(7, s.length > 4 ? s[4] : "");
                ps.setString(8, s.length > 5 ? s[5] : "");
                ps.addBatch();
            }
            ps.executeBatch();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    /** Ambil semua ujian (header + soal). Set idUjian dari DB. */
    public static List<UjianModel> getAll() {
        List<UjianModel> list = new ArrayList<>();
        String sql = "SELECT * FROM ujian ORDER BY tanggal_mulai DESC";
        try (Statement st = KoneksiDB.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                String id = rs.getString("id_ujian");

                // Load soal
                List<String[]> soal = new ArrayList<>();
                String sqlSoal = "SELECT * FROM ujian_soal WHERE id_ujian=? ORDER BY no_soal";
                try (PreparedStatement ps2 = KoneksiDB.getConnection().prepareStatement(sqlSoal)) {
                    ps2.setString(1, id);
                    try (ResultSet rs2 = ps2.executeQuery()) {
                        while (rs2.next()) {
                            soal.add(new String[]{
                                rs2.getString("pertanyaan"),
                                rs2.getString("pilihan_a"),
                                rs2.getString("pilihan_b"),
                                rs2.getString("pilihan_c"),
                                rs2.getString("pilihan_d"),
                                rs2.getString("kunci")
                            });
                        }
                    }
                }

                UjianModel u = new UjianModel(
                    rs.getString("paket"),
                    rs.getString("mapel"),
                    rs.getTimestamp("tanggal_mulai"),
                    rs.getTimestamp("tanggal_tutup"),
                    rs.getString("durasi"),
                    rs.getString("status"),
                    rs.getString("tipe"),
                    soal
                );

                u.setIdUjian(id);
                list.add(u);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    /** Ambil ujian by id (untuk controller yang butuh) */
    public static UjianModel getById(String idUjian) {
        String sql = "SELECT * FROM ujian WHERE id_ujian=?";
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            ps.setString(1, idUjian);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    // Load soal
                    List<String[]> soal = new ArrayList<>();
                    String sqlSoal = "SELECT * FROM ujian_soal WHERE id_ujian=? ORDER BY no_soal";
                    try (PreparedStatement ps2 = KoneksiDB.getConnection().prepareStatement(sqlSoal)) {
                        ps2.setString(1, idUjian);
                        try (ResultSet rs2 = ps2.executeQuery()) {
                            while (rs2.next()) {
                                soal.add(new String[]{
                                    rs2.getString("pertanyaan"),
                                    rs2.getString("pilihan_a"),
                                    rs2.getString("pilihan_b"),
                                    rs2.getString("pilihan_c"),
                                    rs2.getString("pilihan_d"),
                                    rs2.getString("kunci")
                                });
                            }
                        }
                    }

                    UjianModel u = new UjianModel(
                        rs.getString("paket"),
                        rs.getString("mapel"),
                        rs.getTimestamp("tanggal_mulai"),
                        rs.getTimestamp("tanggal_tutup"),
                        rs.getString("durasi"),
                        rs.getString("status"),
                        rs.getString("tipe"),
                        soal
                    );
                    u.setIdUjian(idUjian);
                    return u;
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    /** Hapus ujian by id_ujian (cascade hapus soal & hasil) */
    public static void delete(String idUjian) {
        // Gunakan Connection dari KoneksiDB tanpa di-close (Singleton pattern)
        try (java.sql.Connection c = KoneksiDB.getConnection()) {
            // 1. Hapus hasil ujian siswa (nilai & jawaban)
            try (PreparedStatement ps = c.prepareStatement("DELETE FROM ujian_hasil WHERE id_ujian=?")) {
                ps.setString(1, idUjian);
                ps.executeUpdate();
            }
            // 2. Hapus soal ujian
            try (PreparedStatement ps = c.prepareStatement("DELETE FROM ujian_soal WHERE id_ujian=?")) {
                ps.setString(1, idUjian);
                ps.executeUpdate();
            }
            // 3. Hapus header ujian
            try (PreparedStatement ps = c.prepareStatement("DELETE FROM ujian WHERE id_ujian=?")) {
                ps.setString(1, idUjian);
                ps.executeUpdate();
            }
            System.out.println("DEBUG - ✅ Ujian dihapus total (cascade): " + idUjian);
        } catch (SQLException e) { 
            e.printStackTrace(); 
        }
    }

    // ============================================================
    // BAGIAN B — HASIL (skor + essay)
    // ============================================================

    public static void simpanSkorPG(String idUjian, String nisn, int skor) {
        upsertHasil(idUjian, nisn, null, skor, null);
    }

    public static void simpanSkor(String idUjian, String nisn, int skor) {
        upsertHasil(idUjian, nisn, skor, null, null);
    }

    public static void simpanJawabanEssay(String idUjian, String nisn, String jawaban) {
        upsertHasil(idUjian, nisn, null, null, jawaban);
    }

    private static void upsertHasil(String idUjian, String nisn,
                                    Integer skor, Integer skorPG, String essay) {
        // Guard: idUjian wajib ada
        if (idUjian == null || idUjian.trim().isEmpty()) {
            System.out.println("DEBUG - upsertHasil: idUjian null, SKIP");
            return;
        }

        String sql = "INSERT INTO ujian_hasil (id_ujian, nisn, skor, skor_pg, jawaban_essay) "
                + "VALUES (?,?,?,?,?) "
                + "ON DUPLICATE KEY UPDATE "
                + "skor = COALESCE(?, skor), "
                + "skor_pg = COALESCE(?, skor_pg), "
                + "jawaban_essay = COALESCE(?, jawaban_essay)";
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            ps.setString(1, idUjian);
            ps.setString(2, nisn);
            ps.setObject(3, skor);
            ps.setObject(4, skorPG);
            ps.setObject(5, essay);
            ps.setObject(6, skor);
            ps.setObject(7, skorPG);
            ps.setObject(8, essay);
            ps.executeUpdate();
            System.out.println("DEBUG - ✅ upsertHasil: id=" + idUjian + " nisn=" + nisn);
        } catch (SQLException e) {
            System.out.println("DEBUG - ❌ upsertHasil GAGAL: id=" + idUjian + " nisn=" + nisn);
            e.printStackTrace();
        }
    }

    public static int getSkorPG(String idUjian, String nisn) {
        return getInt("SELECT skor_pg FROM ujian_hasil WHERE id_ujian=? AND nisn=?", idUjian, nisn);
    }

    public static int getSkor(String idUjian, String nisn) {
        return getInt("SELECT skor FROM ujian_hasil WHERE id_ujian=? AND nisn=?", idUjian, nisn);
    }

    public static String getJawabanEssay(String idUjian, String nisn) {
        String sql = "SELECT jawaban_essay FROM ujian_hasil WHERE id_ujian=? AND nisn=?";
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            ps.setString(1, idUjian);
            ps.setString(2, nisn);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getString(1);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return "";
    }

    public static List<Object[]> getHasilByUjian(String idUjian) {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT nisn, skor, skor_pg, jawaban_essay FROM ujian_hasil WHERE id_ujian=? ORDER BY nisn";
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            ps.setString(1, idUjian);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{
                        rs.getString("nisn"),
                        rs.getInt("skor"),
                        rs.getInt("skor_pg"),
                        rs.getString("jawaban_essay")
                    });
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    // ============================================================
    // FIX: CEK SUDAH MENGERJAKAN
    // ============================================================
    /** Cek apakah siswa sudah mengerjakan ujian (ada baris di ujian_hasil) */
    public static boolean sudahMengerjakan(String idUjian, String nisn) {
        String sql = "SELECT COUNT(*) FROM ujian_hasil WHERE id_ujian=? AND nisn=?";
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            ps.setString(1, idUjian);
            ps.setString(2, nisn);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }
    // ============================================================

    private static int getInt(String sql, String a, String b) {
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            ps.setString(1, a);
            ps.setString(2, b);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }
}