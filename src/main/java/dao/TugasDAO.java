package dao;

import config.KoneksiDB;
import model.TugasModel;
import java.sql.*;
import java.util.*;

public class TugasDAO {

    // ============================================================
    // BAGIAN A — HEADER TUGAS
    // ============================================================

    /** Insert header tugas, return id_tugas generated */
    private static int insertHeader(TugasModel t) {
        String sql = "INSERT INTO tugas (paket, mapel, judul_tugas, soal_detail, file_lampiran, deadline, tipe_tugas) VALUES (?,?,?,?,?,?,?)";
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, t.getPaket());
            ps.setString(2, t.getMapel());
            ps.setString(3, t.getJudulTugas());
            ps.setString(4, t.getSoalDetail());
            ps.setString(5, t.getFileLampiran() == null ? "-" : t.getFileLampiran());
            ps.setString(6, t.getDeadline());
            ps.setString(7, t.getTipeTugas());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return -1;
    }

    /** Insert tugas lengkap (header + soal PG kalau tipe PG) */
    public static void insert(TugasModel t) {
        int idTugas = insertHeader(t);
        if (idTugas == -1) return;

        if ("PG".equals(t.getTipeTugas())) {
            List<String> a = t.getPilihanA(), b = t.getPilihanB(),
                         c = t.getPilihanC(), d = t.getPilihanD(),
                         k = t.getKunciJawaban();

            // Jika list pilihan belum terisi dari form, ekstrak otomatis dari soal_detail
            if ((a == null || a.isEmpty()) && t.getSoalDetail() != null) {
                a = new ArrayList<>(); b = new ArrayList<>();
                c = new ArrayList<>(); d = new ArrayList<>();
                k = new ArrayList<>();
                parseSoalPGFromDetail(t.getSoalDetail(), new ArrayList<>(), a, b, c, d, k);
            }

            if (a != null && !a.isEmpty()) {
                List<String> listPertanyaan = new ArrayList<>();
                parseSoalPGFromDetail(t.getSoalDetail(), listPertanyaan,
                        new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>());

                String sqlSoal = "INSERT INTO tugas_soal_pg (id_tugas, no_soal, soal, pilihan_a, pilihan_b, pilihan_c, pilihan_d, kunci) VALUES (?,?,?,?,?,?,?,?)";
                try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sqlSoal)) {
                    int jumlah = a.size();
                    for (int i = 0; i < jumlah; i++) {
                        ps.setInt(1, idTugas);
                        ps.setInt(2, i + 1);
                        String teksSoal = (i < listPertanyaan.size()) ? listPertanyaan.get(i) : t.getSoalDetail();
                        ps.setString(3, teksSoal);
                        ps.setString(4, a.get(i));
                        ps.setString(5, b.get(i));
                        ps.setString(6, c.get(i));
                        ps.setString(7, d.get(i));
                        ps.setString(8, (k != null && i < k.size()) ? k.get(i) : "A");
                        ps.addBatch();
                    }
                    ps.executeBatch();
                } catch (SQLException e) { e.printStackTrace(); }
            }
        }
    }

    /** Parser otomatis dari format soal_detail: [SOAL PG 1] ... [A] ... [B] ... [C] ... [D] ... [KUNCI: X] */
    private static void parseSoalPGFromDetail(String soalDetail,
                                              List<String> pertanyaanOut,
                                              List<String> aOut, List<String> bOut,
                                              List<String> cOut, List<String> dOut,
                                              List<String> kunciOut) {
        if (soalDetail == null || soalDetail.trim().isEmpty()) return;

        String[] blokSoal = soalDetail.split("(?=\\[SOAL\\s+PG\\s+\\d+\\])");
        for (String blok : blokSoal) {
            blok = blok.trim();
            if (blok.isEmpty()) continue;

            String tanya = "", optA = "", optB = "", optC = "", optD = "", kunci = "A";
            StringBuilder sbTanya = new StringBuilder();

            for (String line : blok.split("\\r?\\n")) {
                String trimmed = line.trim();
                if (trimmed.matches("^\\[SOAL\\s+PG\\s+\\d+\\].*")) {
                    continue;
                } else if (trimmed.startsWith("[A]")) {
                    optA = trimmed.substring(3).trim();
                } else if (trimmed.startsWith("[B]")) {
                    optB = trimmed.substring(3).trim();
                } else if (trimmed.startsWith("[C]")) {
                    optC = trimmed.substring(3).trim();
                } else if (trimmed.startsWith("[D]")) {
                    optD = trimmed.substring(3).trim();
                } else if (trimmed.toUpperCase().startsWith("[KUNCI")) {
                    kunci = trimmed.replaceAll("[^A-Da-d]", "").toUpperCase();
                    if (kunci.isEmpty()) kunci = "A";
                } else if (!trimmed.isEmpty()) {
                    if (sbTanya.length() > 0) sbTanya.append("\n");
                    sbTanya.append(trimmed);
                }
            }
            tanya = sbTanya.toString();

            if (!optA.isEmpty() || !optB.isEmpty() || !optC.isEmpty() || !optD.isEmpty()) {
                pertanyaanOut.add(tanya);
                aOut.add(optA);
                bOut.add(optB);
                cOut.add(optC);
                dOut.add(optD);
                kunciOut.add(kunci);
            }
        }
    }

    /** Helper: mapping 1 baris ResultSet ke TugasModel (lengkap dengan soal PG) */
    private static TugasModel mapRowToTugas(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String tipe = rs.getString("tipe_tugas");
        String soalDetail = rs.getString("soal_detail");
        TugasModel t;

        if ("PG".equals(tipe)) {
            List<String> a = new ArrayList<>(), b = new ArrayList<>(),
                         c = new ArrayList<>(), d = new ArrayList<>(),
                         k = new ArrayList<>();
            String sqlSoal = "SELECT * FROM tugas_soal_pg WHERE id_tugas=? ORDER BY no_soal";
            try (PreparedStatement ps2 = KoneksiDB.getConnection().prepareStatement(sqlSoal)) {
                ps2.setInt(1, id);
                try (ResultSet rs2 = ps2.executeQuery()) {
                    while (rs2.next()) {
                        a.add(rs2.getString("pilihan_a"));
                        b.add(rs2.getString("pilihan_b"));
                        c.add(rs2.getString("pilihan_c"));
                        d.add(rs2.getString("pilihan_d"));
                        k.add(rs2.getString("kunci"));
                    }
                }
            }

            // FALLBACK: Jika tabel tugas_soal_pg kosong atau opsinya kosong, parse dari soal_detail
            if (a.isEmpty() || (a.get(0) == null || a.get(0).trim().isEmpty())) {
                a.clear(); b.clear(); c.clear(); d.clear(); k.clear();
                parseSoalPGFromDetail(soalDetail, new ArrayList<>(), a, b, c, d, k);
            }

            t = new TugasModel(
                rs.getString("paket"),
                rs.getString("mapel"),
                rs.getString("judul_tugas"),
                rs.getString("deadline"),
                null,
                soalDetail,
                a, b, c, d, k
            );
        } else if ("ESSAY".equals(tipe)) {
            t = new TugasModel(
                rs.getString("paket"),
                rs.getString("mapel"),
                rs.getString("judul_tugas"),
                rs.getString("deadline"),
                null,
                soalDetail,
                true
            );
        } else {
            t = new TugasModel(
                rs.getString("paket"),
                rs.getString("mapel"),
                rs.getString("judul_tugas"),
                soalDetail,
                rs.getString("file_lampiran"),
                rs.getString("deadline"),
                null
            );
        }
        t.setId(id);
        return t;
    }

    /** Ambil semua tugas (header + soal PG kalau ada) */
    public static List<TugasModel> getAll() {
        List<TugasModel> list = new ArrayList<>();
        String sql = "SELECT * FROM tugas ORDER BY id DESC";
        try (Statement st = KoneksiDB.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRowToTugas(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    /** Ambil header tugas by id */
    public static TugasModel getById(int idTugas) {
        String sql = "SELECT * FROM tugas WHERE id=?";
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            ps.setInt(1, idTugas);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRowToTugas(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    /** Ambil daftar tugas untuk paket + mapel tertentu */
    public static List<TugasModel> getByPaketMapel(String paket, String mapel) {
        List<TugasModel> list = new ArrayList<>();
        String sql = "SELECT * FROM tugas WHERE paket=? AND mapel=? ORDER BY id DESC";
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            ps.setString(1, paket);
            ps.setString(2, mapel);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRowToTugas(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    /** Hapus tugas by id (cascade otomatis hapus soal PG & jawaban siswa) */
    public static void delete(int idTugas) {
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(
                "DELETE FROM tugas WHERE id=?")) {
            ps.setInt(1, idTugas);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    // ============================================================
    // BAGIAN B — JAWABAN SISWA
    // ============================================================

    public static void simpanJawabanSiswa(int idTugas, String namaSiswa,
                                          String status, String fileJawaban,
                                          String jawabanSiswa, String nilaiSiswa) {
        if (idTugas <= 0) {
            System.out.println("DEBUG - simpanJawabanSiswa: idTugas=" + idTugas + " INVALID");
            return;
        }
        if (namaSiswa == null || namaSiswa.trim().isEmpty()) {
            System.out.println("DEBUG - simpanJawabanSiswa: namaSiswa null/empty");
            return;
        }

        String cekSql = "SELECT id FROM tugas_siswa WHERE id_tugas=? AND nama_siswa=?";
        Integer idBaris = null;
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(cekSql)) {
            ps.setInt(1, idTugas);
            ps.setString(2, namaSiswa);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) idBaris = rs.getInt(1);
            }
        } catch (SQLException e) { e.printStackTrace(); }

        if (idBaris == null) {
            String sql = "INSERT INTO tugas_siswa (id_tugas, nama_siswa, status, file_jawaban, jawaban_siswa, nilai_siswa) VALUES (?,?,?,?,?,?)";
            try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
                ps.setInt(1, idTugas);
                ps.setString(2, namaSiswa);
                ps.setString(3, status);
                ps.setString(4, fileJawaban);
                ps.setString(5, jawabanSiswa);
                ps.setString(6, nilaiSiswa);
                ps.executeUpdate();
            } catch (SQLException e) { e.printStackTrace(); }
        } else {
            String sql = "UPDATE tugas_siswa SET status=?, file_jawaban=?, jawaban_siswa=?, nilai_siswa=? WHERE id=?";
            try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
                ps.setString(1, status);
                ps.setString(2, fileJawaban);
                ps.setString(3, jawabanSiswa);
                ps.setString(4, nilaiSiswa);
                ps.setInt(5, idBaris);
                ps.executeUpdate();
            } catch (SQLException e) { e.printStackTrace(); }
        }
    }

    public static List<Object[]> getJawabanByTugas(int idTugas) {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT nama_siswa, status, file_jawaban, jawaban_siswa, nilai_siswa, nilai_pg, nilai_essay FROM tugas_siswa WHERE id_tugas=? ORDER BY nama_siswa";
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            ps.setInt(1, idTugas);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{
                        rs.getString("nama_siswa"),
                        rs.getString("status"),
                        rs.getString("file_jawaban"),
                        rs.getString("jawaban_siswa"),
                        rs.getString("nilai_siswa"),
                        rs.getInt("nilai_pg"),
                        rs.getInt("nilai_essay")
                    });
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public static Object[] getJawabanSiswa(int idTugas, String namaSiswa) {
        String sql = "SELECT nama_siswa, status, file_jawaban, jawaban_siswa, nilai_siswa "
                + "FROM tugas_siswa WHERE id_tugas=? AND nama_siswa=?";
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            ps.setInt(1, idTugas);
            ps.setString(2, namaSiswa);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Object[]{
                        rs.getString("nama_siswa"),
                        rs.getString("status"),
                        rs.getString("file_jawaban"),
                        rs.getString("jawaban_siswa"),
                        rs.getString("nilai_siswa")
                    };
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    // ============================================================
    // FIX: NILAI PG & ESSAY TERPISAH
    // ============================================================

    public static void simpanNilaiPG(int idTugas, String namaSiswa, int nilaiPG) {
        String sqlPG = "UPDATE tugas_siswa SET nilai_pg=? WHERE id_tugas=? AND nama_siswa=?";
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sqlPG)) {
            ps.setInt(1, nilaiPG);
            ps.setInt(2, idTugas);
            ps.setString(3, namaSiswa);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }

        updateNilaiSiswaAkhir(idTugas, namaSiswa);
    }

    public static void simpanNilaiEssay(int idTugas, String namaSiswa, int nilaiEssay) {
        String sqlEssay = "UPDATE tugas_siswa SET nilai_essay=? WHERE id_tugas=? AND nama_siswa=?";
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sqlEssay)) {
            ps.setInt(1, nilaiEssay);
            ps.setInt(2, idTugas);
            ps.setString(3, namaSiswa);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }

        updateNilaiSiswaAkhir(idTugas, namaSiswa);
    }

    private static void updateNilaiSiswaAkhir(int idTugas, String namaSiswa) {
        String sqlGet = "SELECT nilai_pg, nilai_essay FROM tugas_siswa WHERE id_tugas=? AND nama_siswa=?";
        String sqlUpdate = "UPDATE tugas_siswa SET nilai_siswa=? WHERE id_tugas=? AND nama_siswa=?";
        Connection c = KoneksiDB.getConnection();

        try {
            int pg = 0, essay = 0;
            try (PreparedStatement psGet = c.prepareStatement(sqlGet)) {
                psGet.setInt(1, idTugas);
                psGet.setString(2, namaSiswa);
                try (ResultSet rs = psGet.executeQuery()) {
                    if (rs.next()) {
                        pg = rs.getInt("nilai_pg");
                        essay = rs.getInt("nilai_essay");
                    }
                }
            }

            double nilaiAkhir;
            if (pg > 0 && essay > 0) nilaiAkhir = (pg + essay) / 2.0;
            else if (pg > 0) nilaiAkhir = pg;
            else if (essay > 0) nilaiAkhir = essay;
            else nilaiAkhir = 0;

            try (PreparedStatement psUpdate = c.prepareStatement(sqlUpdate)) {
                psUpdate.setString(1, String.valueOf((int) nilaiAkhir));
                psUpdate.setInt(2, idTugas);
                psUpdate.setString(3, namaSiswa);
                psUpdate.executeUpdate();
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public static int getNilaiPG(int idTugas, String namaSiswa) {
        return getInt("SELECT nilai_pg FROM tugas_siswa WHERE id_tugas=? AND nama_siswa=?", idTugas, namaSiswa);
    }

    public static int getNilaiEssay(int idTugas, String namaSiswa) {
        return getInt("SELECT nilai_essay FROM tugas_siswa WHERE id_tugas=? AND nama_siswa=?", idTugas, namaSiswa);
    }

    private static int getInt(String sql, int idTugas, String namaSiswa) {
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            ps.setInt(1, idTugas);
            ps.setString(2, namaSiswa);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }
}