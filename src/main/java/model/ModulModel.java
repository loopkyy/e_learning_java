package model;

/**
 * Model modul pembelajaran.
 * Data disimpan di database via ModulDAO.
 */
public class ModulModel {

    private int id;
    private String paket;
    private String mapel;
    private String namaModul;
    private String deskripsi;
    private String linkMateri;
    private String tipeSumber;
    private String tanggalRilis;

    public ModulModel(String paket, String mapel, String namaModul,
                      String deskripsi, String linkMateri, String tipeSumber,
                      String tanggalRilis) {
        this.paket = paket;
        this.mapel = mapel;
        this.namaModul = namaModul;
        this.deskripsi = deskripsi;
        this.linkMateri = linkMateri;
        this.tipeSumber = tipeSumber;
        this.tanggalRilis = tanggalRilis;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getPaket() { return paket; }
    public void setPaket(String paket) { this.paket = paket; }

    public String getMapel() { return mapel; }
    public void setMapel(String mapel) { this.mapel = mapel; }

    public String getNamaModul() { return namaModul; }
    public void setNamaModul(String namaModul) { this.namaModul = namaModul; }

    public String getDeskripsi() { return deskripsi; }
    public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi; }

    public String getLinkMateri() { return linkMateri; }
    public void setLinkMateri(String linkMateri) { this.linkMateri = linkMateri; }

    public String getTipeSumber() { return tipeSumber; }
    public void setTipeSumber(String tipeSumber) { this.tipeSumber = tipeSumber; }

    public String getTanggalRilis() { return tanggalRilis; }
    public void setTanggalRilis(String tanggalRilis) { this.tanggalRilis = tanggalRilis; }
}