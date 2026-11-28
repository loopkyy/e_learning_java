package dao;

import config.KoneksiDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class PengaturanDAO {

    public static boolean isRaporDiterbitkan() {
        boolean status = false;
        String sql = "SELECT nilai FROM settings WHERE kunci = 'raport_diterbitkan'";
        Connection conn = KoneksiDB.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                status = Boolean.parseBoolean(rs.getString("nilai"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return status;
    }

    public static void setRaporDiterbitkan(boolean status) {
        String sql = "UPDATE settings SET nilai = ? WHERE kunci = 'raport_diterbitkan'";
        Connection conn = KoneksiDB.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, String.valueOf(status));
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}