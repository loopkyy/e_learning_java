package model;

/**
 * Model data absensi siswa dan guru.
 * Data disimpan di database via AbsensiDAO.
 */
public class AbsensiModel {

    // ATRIBUT ABSENSI SISWA & GURU
    private String nisn;
    private String namaSiswa;
    private String waktuCheckIn;
    private String statusSiswa;
    private String dampakNilai;
    private String jamKe;
    private String mapel;
    private String waktuAkses;
    private String paket;
    private String status;
    private String jamMasukGuru;

    // KONSTRUKTOR SISWA
    public AbsensiModel(String nisn, String namaSiswa, String waktuCheckIn, String statusSiswa,
                        String dampakNilai, String jamKe, String mapel, String tanggal,
                        String status, String paket) {
        this.nisn = nisn;
        this.namaSiswa = namaSiswa;
        this.waktuCheckIn = waktuCheckIn;
        this.statusSiswa = statusSiswa;
        this.dampakNilai = dampakNilai;
        this.jamKe = jamKe;
        this.mapel = mapel;
        this.status = status;
        this.waktuAkses = tanggal;
        this.paket = paket;
    }

    // KONSTRUKTOR GURU
    public AbsensiModel(String mapel, String statusGuru, String jamMasukGuru) {
        this.mapel = mapel;
        this.status = statusGuru;
        this.jamMasukGuru = jamMasukGuru;
    }

    // GETTER
    public String getNisn() { return nisn; }
    public String getNamaSiswa() { return namaSiswa; }
    public String getWaktuCheckIn() { return waktuCheckIn; }
    public String getStatusSiswa() { return statusSiswa; }
    public String getDampakNilai() { return dampakNilai; }
    public String getMapel() { return mapel; }
    public String getJamKe() { return jamKe; }
    public String getWaktuAkses() { return waktuAkses; }
    public String getStatus() { return status; }
    public String getJamMasukGuru() { return jamMasukGuru; }
    public String getPaket() { return paket; }

    // SETTER
    public void setStatus(String status) {
        this.status = status;
        this.statusSiswa = status;
    }
    public void setNamaSiswa(String namaSiswa) { this.namaSiswa = namaSiswa; }
    public void setWaktuAkses(String waktuAkses) { this.waktuAkses = waktuAkses; }
}