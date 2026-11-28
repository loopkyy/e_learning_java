package dao;

import config.KoneksiDB;
import model.ModulModel;
import java.sql.*;
import java.util.*;

public class ModulDAO {

    /** Insert modul baru */
    public static void insert(ModulModel m) {
        String sql = "INSERT INTO modul (paket, mapel, nama_modul, deskripsi, link_materi, tipe_sumber, tanggal_rilis) VALUES (?,?,?,?,?,?,?)";
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            ps.setString(1, m.getPaket());
            ps.setString(2, m.getMapel());
            ps.setString(3, m.getNamaModul());
            ps.setString(4, m.getDeskripsi());
            ps.setString(5, m.getLinkMateri());
            ps.setString(6, m.getTipeSumber());
            ps.setString(7, m.getTanggalRilis());
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    /** Ambil semua modul (dengan id-nya) */
    public static List<ModulModel> getAll() {
        List<ModulModel> list = new ArrayList<>();
        String sql = "SELECT * FROM modul ORDER BY id";
        try (Statement st = KoneksiDB.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                ModulModel m = new ModulModel(
                    rs.getString("paket"),
                    rs.getString("mapel"),
                    rs.getString("nama_modul"),
                    rs.getString("deskripsi"),
                    rs.getString("link_materi"),
                    rs.getString("tipe_sumber"),
                    rs.getString("tanggal_rilis")
                );
                m.setId(rs.getInt("id"));
                list.add(m);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    /** Ambil modul berdasarkan paket */
    public static List<ModulModel> getByPaket(String paket) {
        List<ModulModel> list = new ArrayList<>();
        String sql = "SELECT * FROM modul WHERE paket=? ORDER BY id";
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            ps.setString(1, paket);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ModulModel m = new ModulModel(
                        rs.getString("paket"),
                        rs.getString("mapel"),
                        rs.getString("nama_modul"),
                        rs.getString("deskripsi"),
                        rs.getString("link_materi"),
                        rs.getString("tipe_sumber"),
                        rs.getString("tanggal_rilis")
                    );
                    m.setId(rs.getInt("id"));
                    list.add(m);
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    /** Update modul */
    public static void update(ModulModel m) {
        String sql = "UPDATE modul SET paket=?, mapel=?, nama_modul=?, deskripsi=?, link_materi=?, tipe_sumber=?, tanggal_rilis=? WHERE id=?";
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            ps.setString(1, m.getPaket());
            ps.setString(2, m.getMapel());
            ps.setString(3, m.getNamaModul());
            ps.setString(4, m.getDeskripsi());
            ps.setString(5, m.getLinkMateri());
            ps.setString(6, m.getTipeSumber());
            ps.setString(7, m.getTanggalRilis());
            ps.setInt(8, m.getId());
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    /** Hapus modul */
    public static void delete(int id) {
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(
                "DELETE FROM modul WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }
}

