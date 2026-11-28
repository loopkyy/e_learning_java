package dao;

import config.KoneksiDB;
import model.JadwalModel;
import java.sql.*;
import java.util.*;

public class JadwalDAO {

    public static void insert(JadwalModel j) {
        String sql = "INSERT INTO jadwal (paket, mapel, guru, hari, tanggal, jam_mulai, jam_selesai) VALUES (?,?,?,?,?,?,?)";
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            ps.setString(1, j.getPaket());
            ps.setString(2, j.getMapel());
            ps.setString(3, j.getGuru());
            ps.setString(4, j.getHari());
            ps.setString(5, j.getTanggal());
            ps.setString(6, j.getJamMulai());
            ps.setString(7, j.getJamSelesai());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static List<JadwalModel> getAll() {
        List<JadwalModel> list = new ArrayList<>();
        String sql = "SELECT * FROM jadwal ORDER BY paket, mapel, jam_mulai";
        try (Statement st = KoneksiDB.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                JadwalModel j = new JadwalModel(
                    rs.getString("paket"),
                    rs.getString("mapel"),
                    rs.getString("guru"),        // ← "guru"
                    rs.getString("hari"),
                    rs.getString("tanggal"),
                    rs.getString("jam_mulai"),
                    rs.getString("jam_selesai")
                );
                j.setId(rs.getInt("id"));
                list.add(j);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static List<JadwalModel> getJadwalHariIni() {
        List<JadwalModel> list = new ArrayList<>();
        String hariIni = getHariIndonesia();
        String tglIni = new java.text.SimpleDateFormat("dd-MM-yyyy").format(new java.util.Date());

        String sql = "SELECT * FROM jadwal WHERE (tanggal=? AND tanggal IS NOT NULL) OR (hari=? AND tanggal IS NULL) ORDER BY jam_mulai";
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            ps.setString(1, tglIni);
            ps.setString(2, hariIni);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    JadwalModel j = new JadwalModel(
                        rs.getString("paket"),
                        rs.getString("mapel"),
                        rs.getString("guru"),    // ← "guru"
                        rs.getString("hari"),
                        rs.getString("tanggal"),
                        rs.getString("jam_mulai"),
                        rs.getString("jam_selesai")
                    );
                    j.setId(rs.getInt("id"));
                    list.add(j);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static void update(JadwalModel j) {
        String sql = "UPDATE jadwal SET paket=?, mapel=?, guru=?, hari=?, tanggal=?, jam_mulai=?, jam_selesai=? WHERE id=?";
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            ps.setString(1, j.getPaket());
            ps.setString(2, j.getMapel());
            ps.setString(3, j.getGuru());
            ps.setString(4, j.getHari());
            ps.setString(5, j.getTanggal());
            ps.setString(6, j.getJamMulai());
            ps.setString(7, j.getJamSelesai());
            ps.setInt(8, j.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void delete(int id) {
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(
                "DELETE FROM jadwal WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static String getHariIndonesia() {
        String[] hari = {"Minggu", "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu"};
        java.util.Calendar cal = java.util.Calendar.getInstance();
        return hari[cal.get(java.util.Calendar.DAY_OF_WEEK) - 1];
    }
}