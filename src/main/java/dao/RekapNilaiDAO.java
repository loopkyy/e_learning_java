package dao;

import config.KoneksiDB;
import model.RekapNilaiModel;
import java.sql.*;
import java.util.*;

public class RekapNilaiDAO {

    /** Insert 1 rekap nilai */
    public static void insert(RekapNilaiModel r) {
        String sql = "INSERT INTO rekap_nilai (nisn, nama_siswa, mapel, nilai_akhir, paket) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            ps.setString(1, r.getNisn());
            ps.setString(2, r.getNamaSiswa());
            ps.setString(3, r.getMapel());
            ps.setString(4, r.getNilaiAkhir());
            ps.setString(5, r.getPaket());
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    /** Ambil semua rekap nilai */
    public static List<RekapNilaiModel> getAll() {
        List<RekapNilaiModel> list = new ArrayList<>();
        String sql = "SELECT * FROM rekap_nilai ORDER BY id";
        try (Statement st = KoneksiDB.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new RekapNilaiModel(
                    rs.getString("nisn"),
                    rs.getString("nama_siswa"),
                    rs.getString("mapel"),
                    rs.getString("nilai_akhir"),
                    rs.getString("paket")
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    /** Ambil rekap nilai per paket */
    public static List<RekapNilaiModel> getByPaket(String paket) {
        List<RekapNilaiModel> list = new ArrayList<>();
        String sql = "SELECT * FROM rekap_nilai WHERE paket=? ORDER BY nama_siswa";
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            ps.setString(1, paket);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new RekapNilaiModel(
                        rs.getString("nisn"),
                        rs.getString("nama_siswa"),
                        rs.getString("mapel"),
                        rs.getString("nilai_akhir"),
                        rs.getString("paket")
                    ));
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    /** Hapus semua rekap nilai (untuk reset / terbitkan raport ulang) */
    public static void deleteAll() {
        try (Statement st = KoneksiDB.getConnection().createStatement()) {
            st.executeUpdate("DELETE FROM rekap_nilai");
        } catch (SQLException e) { e.printStackTrace(); }
    }
    
        /** Hapus rekap by paket + mapel (untuk replace saat rilis ulang) */
    public static void deleteByPaketMapel(String paket, String mapel) {
        String sql = "DELETE FROM rekap_nilai WHERE paket=? AND mapel=?";
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            ps.setString(1, paket);
            ps.setString(2, mapel);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }
}