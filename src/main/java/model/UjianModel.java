package model;

import java.util.Date;
import java.util.List;

/**
 * Model data ujian (UTS/UAS).
 * Data disimpan di database via UjianDAO.
 */
public class UjianModel {

    private String paket;
    private String mapel;
    private Date tanggalMulai;
    private Date tanggalTutup;
    private String durasi;
    private String status;
    private String tipe;
    private List<String[]> listSoal;
    private String idUjian;

    public UjianModel(String paket, String mapel, Date tanggalMulai, Date tanggalTutup,
                      String durasi, String status, String tipe, List<String[]> listSoal) {
        this.paket = paket;
        this.mapel = mapel;
        this.tanggalMulai = tanggalMulai;
        this.tanggalTutup = tanggalTutup;
        this.durasi = durasi;
        this.status = status;
        this.tipe = tipe;
        this.listSoal = listSoal;
        this.idUjian = null;
    }

    // GETTER
    public String getPaket() { return paket; }
    public String getMapel() { return mapel; }
    public Date getTanggalMulai() { return tanggalMulai; }
    public Date getTanggalTutup() { return tanggalTutup; }
    public String getDurasi() { return durasi; }
    public String getStatus() { return status; }
    public String getTipe() { return tipe; }
    public List<String[]> getListSoal() { return listSoal; }
    public String getIdUjian() { return idUjian; }

    public String getTanggalWaktuStr() {
        return new java.text.SimpleDateFormat("dd-MM-yyyy HH:mm").format(this.tanggalMulai);
    }

    // SETTER
    public void setIdUjian(String idUjian) { this.idUjian = idUjian; }
    public void setStatus(String status) { this.status = status; }
}