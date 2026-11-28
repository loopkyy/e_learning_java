package model;

public class RekapNilaiModel {

    private String nisn;
    private String namaSiswa;
    private String mapel;
    private String nilaiAkhir;
    private String paket;

    public RekapNilaiModel(String nisn, String namaSiswa, String mapel,
                           String nilaiAkhir, String paket) {
        this.nisn = nisn;
        this.namaSiswa = namaSiswa;
        this.mapel = mapel;
        this.nilaiAkhir = nilaiAkhir;
        this.paket = paket;
    }

    public String getNisn() { return nisn; }
    public String getNamaSiswa() { return namaSiswa; }
    public String getMapel() { return mapel; }
    public String getNilaiAkhir() { return nilaiAkhir; }
    public String getPaket() { return paket; }
}