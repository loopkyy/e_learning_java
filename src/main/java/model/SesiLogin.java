package model;

/**
 * Kelas untuk mengelola data sesi login pengguna yang sedang aktif.
 * [PBO: Encapsulation] Data sesi disimpan dalam variabel statis yang dapat diakses secara global.
 * 
 * Catatan: Kelas ini menggunakan pendekatan Singleton-like pattern secara sederhana
 * melalui variabel statis, karena hanya satu sesi aktif yang boleh ada dalam satu waktu.
 * 
 * @author Rizky Riaadha Rismandana
 */
public class SesiLogin {
    // DATA SESI AKTIF
    // [PBO: Encapsulation] Variabel statis bersifat shared untuk seluruh aplikasi
    // Data ini menyimpan informasi pengguna yang sedang login
    
    // Username pengguna yang sedang aktif //
    public static String USERNAME_AKTIF = "";
    
    // Nama lengkap pengguna yang sedang aktif //
    public static String NAMA_AKTIF = ""; 
    
    // Tingkatan/paket pengguna (Paket B/C) //
    public static String TINGKAT_AKTIF = "";
    
    // Peran/hak akses pengguna (Kepala / Guru / Siswa) //
    public static String ROLE_AKTIF = ""; 
    
    // METHOD LOGOUT
    /**
     * Melakukan proses logout dengan mengosongkan seluruh data sesi aktif.
     * [PBO: Encapsulation] Method publik untuk mereset data statis secara terpusat.
     * 
     * Penggunaan: Panggil method ini ketika pengguna keluar dari aplikasi
     * atau saat ingin berpindah akun.
     */
    public static void logout() {
        // Mengosongkan semua variabel sesi
        USERNAME_AKTIF = ""; 
        NAMA_AKTIF = "";
        TINGKAT_AKTIF = "";
        ROLE_AKTIF = "";
    }
    
}