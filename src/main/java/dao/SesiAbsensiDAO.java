package dao;

import config.KoneksiDB;
import java.sql.*;

public class SesiAbsensiDAO {

    /** Update sesi (B / C / GURU) */
    public static void updateSesi(String tipeSesi, String mapelAktif,
                                   String jamMulai, String jamSelesai,
                                   boolean aktif, String tanggal) {
        String sql = "UPDATE sesi_absensi SET mapel_aktif=?, jam_mulai=?, jam_selesai=?, aktif=?, tanggal=? WHERE tipe_sesi=?";
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            ps.setString(1, mapelAktif);
            ps.setString(2, jamMulai);
            ps.setString(3, jamSelesai);
            ps.setInt(4, aktif ? 1 : 0);
            ps.setString(5, tanggal);
            ps.setString(6, tipeSesi);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    /** Ambil sesi: return Object[]{mapelAktif, jamMulai, jamSelesai, aktif, tanggal} */
    public static Object[] getSesi(String tipeSesi) {
        String sql = "SELECT mapel_aktif, jam_mulai, jam_selesai, aktif, tanggal FROM sesi_absensi WHERE tipe_sesi=?";
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            ps.setString(1, tipeSesi);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Object[]{
                        rs.getString("mapel_aktif"),
                        rs.getString("jam_mulai"),
                        rs.getString("jam_selesai"),
                        rs.getInt("aktif") == 1,
                        rs.getString("tanggal")
                    };
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return new Object[]{"", "", "", false, ""};
    }
        // ===== SESSION B =====
    public static boolean isBAktif() {
        Object[] s = getSesi("B");
        return (Boolean) s[3];
    }
    public static void setBAktif(String mapel, String mulai, String selesai, boolean aktif, String tgl) {
        updateSesi("B", mapel, mulai, selesai, aktif, tgl);
    }
    public static Object[] getB() { return getSesi("B"); }

    // ===== SESSION C =====
    public static boolean isCAktif() {
        Object[] s = getSesi("C");
        return (Boolean) s[3];
    }
    public static void setCAktif(String mapel, String mulai, String selesai, boolean aktif, String tgl) {
        updateSesi("C", mapel, mulai, selesai, aktif, tgl);
    }
    public static Object[] getC() { return getSesi("C"); }

    // ===== SESSION GURU =====
    public static boolean isGuruAktif() {
        Object[] s = getSesi("GURU");
        return (Boolean) s[3];
    }
    public static void setGuruAktif(String mulai, String selesai, boolean aktif, String tgl) {
        updateSesi("GURU", "-", mulai, selesai, aktif, tgl);
    }
    public static Object[] getGuru() { return getSesi("GURU"); }
}