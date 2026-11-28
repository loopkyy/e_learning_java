package dao;

import config.KoneksiDB;
import java.sql.*;
import java.util.*;

public class UserDAO {

    /** Login: return null kalau gagal, atau Object[]{usn, nama, role, paket} */
    public static Object[] login(String username, String password) {
        String sql = "SELECT username, nama, role, paket FROM users WHERE username=? AND password=? LIMIT 1";
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Object[]{
                        rs.getString("username"),
                        rs.getString("nama"),
                        rs.getString("role"),
                        rs.getString("paket")
                    };
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    /** Semua user: Object[]{username, password, nama, role, paket, mapel} */
    public static List<Object[]> getAllUsers() {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT username, password, nama, role, paket, mapel FROM users ORDER BY id";
        try (Statement st = KoneksiDB.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Object[]{
                    rs.getString("username"),
                    rs.getString("password"),
                    rs.getString("nama"),
                    rs.getString("role"),
                    rs.getString("paket"),
                    rs.getString("mapel")
                });
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    /** Daftar siswa */
    public static List<Object[]> getDaftarSiswa() {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT username, password, nama, role, paket, mapel FROM users WHERE role='Siswa' ORDER BY nama";
        try (Statement st = KoneksiDB.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Object[]{
                    rs.getString("username"),
                    rs.getString("password"),
                    rs.getString("nama"),
                    rs.getString("role"),
                    rs.getString("paket"),
                    rs.getString("mapel")
                });
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    /** Daftar Guru */
    public static List<Object[]> getDaftarGuru() {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT username, password, nama, role, paket, mapel FROM users WHERE role='Guru' ORDER BY nama";
        try (Statement st = KoneksiDB.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Object[]{
                    rs.getString("username"),
                    rs.getString("password"),
                    rs.getString("nama"),
                    rs.getString("role"),
                    rs.getString("paket"),
                    rs.getString("mapel")
                });
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    /** Nama-nama siswa dalam 1 paket */
    public static String[] getSiswaByPaket(String paket) {
        List<String> list = new ArrayList<>();
        String sql = "SELECT nama FROM users WHERE role='Siswa' AND paket=? ORDER BY nama";
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            ps.setString(1, paket);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(rs.getString(1));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list.toArray(new String[0]);
    }

    /** Tambah user baru */
    public static void tambahUser(String usn, String pass, String nama,
                                  String role, String tingkat, String mapel) {
        String sql = "INSERT INTO users (username, password, nama, role, paket, mapel) VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            ps.setString(1, usn);
            ps.setString(2, pass);
            ps.setString(3, nama);
            ps.setString(4, role.trim());
            ps.setString(5, tingkat);
            ps.setString(6, mapel);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    /** Hapus user by username + role + paket + mapel (karena 1 user bisa multi-mapel) */
    public static void hapusUser(String username, String role, String paket, String mapel) {
        String sql = "DELETE FROM users WHERE username=? AND role=? AND paket=? AND mapel=?";
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, role);
            ps.setString(3, paket);
            ps.setString(4, mapel == null ? "-" : mapel);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    /** Update user oleh Kepala PKBM — mendukung perubahan username/NISN */
    public static void updateUser(String usernameLama, String usernameBaru, String passwordBaru,
                                  String nama, String roleLama, String paketLama, String mapelLama,
                                  String roleBaru, String paketBaru, String mapelBaru) {
        String sql;
        boolean gantiPassword = passwordBaru != null && !passwordBaru.trim().isEmpty();

        if (gantiPassword) {
            sql = "UPDATE users SET username=?, password=?, nama=?, role=?, paket=?, mapel=? "
                + "WHERE username=? AND role=? AND paket=? AND mapel=?";
        } else {
            sql = "UPDATE users SET username=?, nama=?, role=?, paket=?, mapel=? "
                + "WHERE username=? AND role=? AND paket=? AND mapel=?";
        }

        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            int i = 1;
            ps.setString(i++, usernameBaru);
            if (gantiPassword) ps.setString(i++, passwordBaru);
            ps.setString(i++, nama);
            ps.setString(i++, roleBaru);
            ps.setString(i++, paketBaru);
            ps.setString(i++, mapelBaru == null ? "-" : mapelBaru);
            // WHERE berdasarkan data lama
            ps.setString(i++, usernameLama);
            ps.setString(i++, roleLama);
            ps.setString(i++, paketLama);
            ps.setString(i, mapelLama == null ? "-" : mapelLama);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    /** 1. Ambil password lama & semua mapel (jika Guru multi-baris) berdasarkan username */
    public static String[] getDetailByUsername(String username) {
        String sql = "SELECT password, mapel FROM users WHERE username = ?";
        String password = "";
        List<String> mapelList = new ArrayList<>();

        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    password = rs.getString("password");
                    String m = rs.getString("mapel");
                    if (m != null && !m.equals("-") && !m.trim().isEmpty() && !mapelList.contains(m)) {
                        mapelList.add(m);
                    }
                }
            }
            if (!password.isEmpty()) {
                String mapelGabung = mapelList.isEmpty() ? "-" : String.join(", ", mapelList);
                return new String[]{password, mapelGabung};
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /** 2. Cek apakah username baru sudah dipakai user lain */
    public static boolean isUsernameExist(String username) {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /** 3. Update profil user (otomatis update semua baris jika Guru punya multi-mapel) */
    public static boolean updateProfil(String oldUsername, String newUsername, String namaBaru, String passwordBaru) {
        boolean gantiPassword = (passwordBaru != null && !passwordBaru.isEmpty());
        String sql = gantiPassword
                ? "UPDATE users SET username = ?, nama = ?, password = ? WHERE username = ?"
                : "UPDATE users SET username = ?, nama = ? WHERE username = ?";

        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            ps.setString(1, newUsername);
            ps.setString(2, namaBaru);
            if (gantiPassword) {
                ps.setString(3, passwordBaru);
                ps.setString(4, oldUsername);
            } else {
                ps.setString(3, oldUsername);
            }
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean resetPassword(String username, String role, String passwordBaru) {
        String sql = "UPDATE users SET password = ? WHERE username = ? AND role = ?";
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            ps.setString(1, passwordBaru);
            ps.setString(2, username);
            ps.setString(3, role);
            int affected = ps.executeUpdate();
            if (affected > 0) {
                model.DataAkademik.reloadUsers();
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}