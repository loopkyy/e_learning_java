package model;

import java.util.ArrayList;
import java.util.List;

/**
 * Model tugas (FILE / PG / ESSAY).
 * Data disimpan di database via TugasDAO.
 */
public class TugasModel {

    private int id;
    private String paket;
    private String mapel;
    private String judulTugas;
    private String soalDetail;
    private String fileLampiran;
    private String deadline;
    private String namaSiswa;
    private String status;
    private String fileJawaban;
    private String nilaiSiswa;
    private int nilaiPG;
private int nilaiEssay;

    // FITUR PG & ESSAY
    private String tipeTugas;
    private List<String> kunciJawaban = new ArrayList<>();
    private String jawabanSiswa;
    private List<String> pilihanA = new ArrayList<>();
    private List<String> pilihanB = new ArrayList<>();
    private List<String> pilihanC = new ArrayList<>();
    private List<String> pilihanD = new ArrayList<>();

    // KONSTRUKTOR FILE
    public TugasModel(String paket, String mapel, String judulTugas, String soalDetail,
                      String fileLampiran, String deadline, String namaSiswa) {
        this.paket = paket;
        this.mapel = mapel;
        this.judulTugas = judulTugas;
        this.soalDetail = soalDetail;
        this.fileLampiran = fileLampiran;
        this.deadline = deadline;
        this.namaSiswa = namaSiswa;
        this.status = "Belum Selesai";
        this.fileJawaban = "-";
        this.nilaiSiswa = "-";
        this.tipeTugas = "FILE";
    }

    // KONSTRUKTOR PG
    public TugasModel(String paket, String mapel, String judulTugas, String deadline, String namaSiswa,
                      String soal, List<String> pilihanA, List<String> pilihanB,
                      List<String> pilihanC, List<String> pilihanD, List<String> kunciJawaban) {
        this.paket = paket;
        this.mapel = mapel;
        this.judulTugas = judulTugas;
        this.soalDetail = soal;
        this.deadline = deadline;
        this.namaSiswa = namaSiswa;
        this.pilihanA = pilihanA;
        this.pilihanB = pilihanB;
        this.pilihanC = pilihanC;
        this.pilihanD = pilihanD;
        this.kunciJawaban = kunciJawaban;
        this.tipeTugas = "PG";
        this.status = "Belum Selesai";
        this.nilaiSiswa = "-";
        this.fileJawaban = "-";
        this.fileLampiran = "-";
    }

    // KONSTRUKTOR ESSAY
    public TugasModel(String paket, String mapel, String judulTugas, String deadline, String namaSiswa,
                      String soal, boolean isEssay) {
        this.paket = paket;
        this.mapel = mapel;
        this.judulTugas = judulTugas;
        this.soalDetail = soal;
        this.deadline = deadline;
        this.namaSiswa = namaSiswa;
        this.tipeTugas = "ESSAY";
        this.status = "Belum Selesai";
        this.nilaiSiswa = "-";
        this.fileJawaban = "-";
        this.fileLampiran = "-";
    }

    // GETTER
    public int getId() { return id; }
    public String getPaket() { return paket; }
    public String getMapel() { return mapel; }
    public String getJudulTugas() { return judulTugas; }
    public String getSoalDetail() { return soalDetail; }
    public String getFileLampiran() { return fileLampiran; }
    public String getDeadline() { return deadline; }
    public String getStatus() { return status; }
    public String getFileJawaban() { return fileJawaban; }
    public String getNilaiSiswa() { return nilaiSiswa; }
    public String getNamaSiswa() { return namaSiswa; }
    public String getTipeTugas() { return tipeTugas; }
    public List<String> getKunciJawaban() { return kunciJawaban; }
    public String getJawabanSiswa() { return jawabanSiswa; }
    public List<String> getPilihanA() { return pilihanA; }
    public List<String> getPilihanB() { return pilihanB; }
    public List<String> getPilihanC() { return pilihanC; }
    public List<String> getPilihanD() { return pilihanD; }
    public int getNilaiPG() { return nilaiPG; }
        public int getNilaiEssay() { return nilaiEssay; }
    

    // SETTER
    public void setId(int id) { this.id = id; }

    public void setStatus(String status) { this.status = status; }
    public void setFileJawaban(String fileJawaban) { this.fileJawaban = fileJawaban; }
    public void setNilaiSiswa(String nilaiSiswa) { this.nilaiSiswa = nilaiSiswa; }
    public void setNamaSiswa(String namaSiswa) { this.namaSiswa = namaSiswa; }
    public void setJawabanSiswa(String jawabanSiswa) { this.jawabanSiswa = jawabanSiswa; }
    public void setTipeTugas(String tipeTugas) { this.tipeTugas = tipeTugas; }
    public void setKunciJawaban(List<String> kunciJawaban) { this.kunciJawaban = kunciJawaban; }
      public void setJudulTugas(String judulTugas) { this.judulTugas = judulTugas; }
    public void setDeadline(String deadline) { this.deadline = deadline; }
    public void setNilaiPG(int nilaiPG) { this.nilaiPG = nilaiPG; }
    public void setNilaiEssay(int nilaiEssay) { this.nilaiEssay = nilaiEssay; }
}