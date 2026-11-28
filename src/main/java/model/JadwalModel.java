package model;

public class JadwalModel {

    private int id;
    private String paket;
    private String mapel;
    private String Guru;
    private String hari;
    private String tanggal;
    private String jamMulai;
    private String jamSelesai;

    public JadwalModel(String paket, String mapel, String Guru,
                       String hari, String tanggal,
                       String jamMulai, String jamSelesai) {
        this.paket = paket;
        this.mapel = mapel;
        this.Guru = Guru;
        this.hari = hari;
        this.tanggal = tanggal;
        this.jamMulai = jamMulai;
        this.jamSelesai = jamSelesai;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getPaket() { return paket; }
    public void setPaket(String paket) { this.paket = paket; }

    public String getMapel() { return mapel; }
    public void setMapel(String mapel) { this.mapel = mapel; }

    public String getGuru() { return Guru; }
    public void setGuru(String Guru) { this.Guru = Guru; }

    public String getHari() { return hari; }
    public void setHari(String hari) { this.hari = hari; }

    public String getTanggal() { return tanggal; }
    public void setTanggal(String tanggal) { this.tanggal = tanggal; }

    public String getJamMulai() { return jamMulai; }
    public void setJamMulai(String jamMulai) { this.jamMulai = jamMulai; }

    public String getJamSelesai() { return jamSelesai; }
    public void setJamSelesai(String jamSelesai) { this.jamSelesai = jamSelesai; }
}