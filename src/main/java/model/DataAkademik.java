package model;

import dao.UserDAO;
import dao.MapelDAO;
import dao.PengaturanDAO;
import java.util.ArrayList;
import java.util.List;

public class DataAkademik {

    public static final String[] PAKET = {"Paket B", "Paket C"};
    public static List<Object[]> DATABASE_USER = new ArrayList<>();

    static {
        reloadUsers();
    }

    public static void reloadUsers() {
        DATABASE_USER = UserDAO.getAllUsers();
    }

    public static void setRaportDiterbitkan(boolean status) {
        PengaturanDAO.setRaporDiterbitkan(status);
    }

    public static boolean isRaportDiterbitkan() {
        return PengaturanDAO.isRaporDiterbitkan();
    }

    public static void tambahUser(String usn, String pass, String nama, String role, String tingkat, String mapel) {
        UserDAO.tambahUser(usn, pass, nama, role, tingkat, mapel);
        reloadUsers();
    }

    public static List<Object[]> getDaftarSiswa() {
        return UserDAO.getDaftarSiswa();
    }

    public static List<Object[]> getDaftarGuru() {
        return UserDAO.getDaftarGuru();
    }

    public static String[] getMapelByPaket(String paket) {
        return MapelDAO.getMapelByPaket(paket);
    }

    public static String[] getSiswaByPaket(String paket) {
        return UserDAO.getSiswaByPaket(paket);
    }

    public static void hapusUser(String username, String role, String paket, String mapel) {
        UserDAO.hapusUser(username, role, paket, mapel);
        reloadUsers();
    }

    public static void updateUser(String usernameLama, String usernameBaru, String passwordBaru,
                                  String nama, String roleLama, String paketLama, String mapelLama,
                                  String roleBaru, String paketBaru, String mapelBaru) {
        UserDAO.updateUser(usernameLama, usernameBaru, passwordBaru, nama,
                           roleLama, paketLama, mapelLama, roleBaru, paketBaru, mapelBaru);
        reloadUsers();
    }

    public static Object[] cariUser(String username) {
        for (Object[] u : DATABASE_USER) {
            if (u[0].equals(username)) return u;
        }
        return null;
    }
}