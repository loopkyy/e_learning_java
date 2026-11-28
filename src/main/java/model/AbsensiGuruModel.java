package model;

public class AbsensiGuruModel {
    private int id;
    private int jadwalId;
    private String Guru;
    private String paket;
    private String mapel;
    private String tanggal;
    private String jamMulaiJadwal;
    private String jamSelesaiJadwal;
    private String jamAbsen;
    private String status;
    private String keterangan;

    public AbsensiGuruModel() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getJadwalId() { return jadwalId; }
    public void setJadwalId(int jadwalId) { this.jadwalId = jadwalId; }
    public String getGuru() { return Guru; }
    public void setGuru(String Guru) { this.Guru = Guru; }
    public String getPaket() { return paket; }
    public void setPaket(String paket) { this.paket = paket; }
    public String getMapel() { return mapel; }
    public void setMapel(String mapel) { this.mapel = mapel; }
    public String getTanggal() { return tanggal; }
    public void setTanggal(String tanggal) { this.tanggal = tanggal; }
    public String getJamMulaiJadwal() { return jamMulaiJadwal; }
    public void setJamMulaiJadwal(String jamMulaiJadwal) { this.jamMulaiJadwal = jamMulaiJadwal; }
    public String getJamSelesaiJadwal() { return jamSelesaiJadwal; }
    public void setJamSelesaiJadwal(String jamSelesaiJadwal) { this.jamSelesaiJadwal = jamSelesaiJadwal; }
    public String getJamAbsen() { return jamAbsen; }
    public void setJamAbsen(String jamAbsen) { this.jamAbsen = jamAbsen; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getKeterangan() { return keterangan; }
    public void setKeterangan(String keterangan) { this.keterangan = keterangan; }
}