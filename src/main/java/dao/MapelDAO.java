package dao;

import config.KoneksiDB;
import java.sql.*;
import java.util.*;

public class MapelDAO {

    /** Ambil semua mapel untuk 1 paket. Return array nama mapel. */
    public static String[] getMapelByPaket(String paket) {
        List<String> list = new ArrayList<>();
        String sql = "SELECT nama_mapel FROM mapel WHERE paket=? ORDER BY id";
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            ps.setString(1, paket);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(rs.getString(1));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list.toArray(new String[0]);
    }

    /** Ambil semua mapel (semua paket). Return list Object[]{paket, nama_mapel} */
    public static List<Object[]> getAllMapel() {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT paket, nama_mapel FROM mapel ORDER BY paket, id";
        try (Statement st = KoneksiDB.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Object[]{ rs.getString("paket"), rs.getString("nama_mapel") });
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
}