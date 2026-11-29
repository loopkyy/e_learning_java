package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class KoneksiDB {

    private static final String URL  = "jdbc:mysql://localhost:3306/pkbm_alimutamad_praktikum"
            + "?useSSL=false&serverTimezone=Asia/Jakarta&autoReconnect=true";
    private static final String USER = "root";
    private static final String PASS = "";

    private static Connection conn;

    // Mengambil koneksi tunggal MySQL (membuat ulang jika null, tertutup, atau tidak valid)
    public static synchronized Connection getConnection() {
        try {
            if (conn == null || conn.isClosed() || !conn.isValid(2)) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                conn = DriverManager.getConnection(URL, USER, PASS);
                System.out.println("Koneksi database BERHASIL");
            }
        } catch (ClassNotFoundException e) {
            System.out.println("Driver MySQL tidak ditemukan: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Gagal koneksi database: " + e.getMessage());
        }
        return conn;
    }

    // Membuat koneksi baru terpisah (dipakai untuk proses background seperti JasperReports)
    public static Connection createNewConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver MySQL tidak ditemukan", e);
        }
        return DriverManager.getConnection(URL, USER, PASS);
    }
}