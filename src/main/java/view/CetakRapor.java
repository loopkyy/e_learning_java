package view;

import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.design.*;
import net.sf.jasperreports.engine.type.CalculationEnum;
import net.sf.jasperreports.engine.type.HorizontalTextAlignEnum;
import net.sf.jasperreports.engine.type.ModeEnum;
import net.sf.jasperreports.engine.type.ScaleImageEnum;
import net.sf.jasperreports.engine.type.VerticalTextAlignEnum;
import net.sf.jasperreports.view.JasperViewer;

import java.awt.Color;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import javax.swing.JOptionPane;

public class CetakRapor {

    /**
     * Method lama tetap ada — dipanggil langsung (sinkron).
     * Tetap kompatibel jika ada kode lain yang memanggilnya.
     */
    public static void tampilkan(String nisnSiswa) {
        try {
            JasperPrint print = siapkanRapor(nisnSiswa);
            if (print != null) {
                JasperViewer.viewReport(print, false);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null,
                    "Gagal mencetak rapor: \n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Proses berat: validasi, desain report, compile, fill.
     * Dikembalikan JasperPrint — TIDAK menampilkan viewer.
     * Dipanggil dari background thread (SwingWorker).
     *
     * @return JasperPrint jika berhasil, null jika rapor belum diterbitkan.
     * @throws Exception jika terjadi error Jasper / DB.
     */
  public static JasperPrint siapkanRapor(String nisnSiswa) throws Exception {

        // 1. VALIDASI STATUS TERBIT
        if (!dao.PengaturanDAO.isRaporDiterbitkan()) {
            throw new IllegalStateException(
                    "⛔ Rapor belum diterbitkan oleh Kepala Sekolah.\nSilakan hubungi pihak sekolah.");
        }

        // 2. GUNAKAN KONEKSI KHUSUS JASPER (AMAN DARI CONNECTION CLOSED)
        try (Connection conn = config.KoneksiDB.createNewConnection()) {

            JasperDesign design = new JasperDesign();
            design.setName("rapor_pkbm_alimmutamad");
            design.setPageWidth(595);
            design.setPageHeight(842);
            design.setColumnWidth(535);
            design.setLeftMargin(30);
            design.setRightMargin(30);
            design.setTopMargin(25);
            design.setBottomMargin(25);

            JRDesignParameter paramNisn = new JRDesignParameter();
            paramNisn.setName("NISN_SISWA");
            paramNisn.setValueClass(String.class);
            design.addParameter(paramNisn);

            JRDesignParameter paramTgl = new JRDesignParameter();
            paramTgl.setName("TANGGAL_CETAK");
            paramTgl.setValueClass(String.class);
            design.addParameter(paramTgl);

            JRDesignParameter paramLogo = new JRDesignParameter();
            paramLogo.setName("LOGO_PKBM");
            paramLogo.setValueClass(InputStream.class);
            design.addParameter(paramLogo);

            JRDesignParameter paramKepala = new JRDesignParameter();
            paramKepala.setName("NAMA_KEPALA");
            paramKepala.setValueClass(String.class);
            design.addParameter(paramKepala);

            JRDesignParameter paramGuru = new JRDesignParameter();
            paramGuru.setName("NAMA_Guru");
            paramGuru.setValueClass(String.class);
            design.addParameter(paramGuru);

            JRDesignQuery query = new JRDesignQuery();
            query.setText("SELECT u.username AS nisn, u.nama, u.paket, m.nama_mapel AS mapel, "
                    + "COALESCE(r.nilai_akhir, 0) AS nilai_akhir "
                    + "FROM users u "
                    + "JOIN mapel m ON u.paket = m.paket "
                    + "LEFT JOIN rekap_nilai r ON u.username = r.nisn AND m.nama_mapel = r.mapel "
                    + "WHERE u.username = $P{NISN_SISWA} AND u.role = 'Siswa' "
                    + "ORDER BY m.nama_mapel");
            design.setQuery(query);

            String[] stringFields = {"nisn", "nama", "paket", "mapel"};
            for (String f : stringFields) {
                JRDesignField field = new JRDesignField();
                field.setName(f);
                field.setValueClass(String.class);
                design.addField(field);
            }

            JRDesignField fieldNilai = new JRDesignField();
            fieldNilai.setName("nilai_akhir");
            fieldNilai.setValueClass(Double.class);
            design.addField(fieldNilai);

            JRDesignVariable varRataRata = new JRDesignVariable();
            varRataRata.setName("RATA_RATA");
            varRataRata.setValueClass(Double.class);
            varRataRata.setCalculation(CalculationEnum.AVERAGE);
            JRDesignExpression expVar = new JRDesignExpression();
            expVar.setText("$F{nilai_akhir}");
            varRataRata.setExpression(expVar);
            design.addVariable(varRataRata);

            // ================= TITLE =================
            JRDesignBand title = new JRDesignBand();
            title.setHeight(110);

            InputStream logoStream = null;
            java.io.File fileLogo = new java.io.File("src/main/java/elearning/resources/images/Logo pkbm.png");
            if (fileLogo.exists()) {
                logoStream = new java.io.FileInputStream(fileLogo);
            } else {
                System.out.println("WARNING: File logo GAK KETEMU di path: " + fileLogo.getAbsolutePath());
            }

            if (logoStream != null) {
                JRDesignImage imgLogo = new JRDesignImage(design);
                imgLogo.setX(10);
                imgLogo.setY(2);
                imgLogo.setWidth(65);
                imgLogo.setHeight(65);
                imgLogo.setScaleImage(ScaleImageEnum.RETAIN_SHAPE);
                JRDesignExpression expLogo = new JRDesignExpression();
                expLogo.setText("$P{LOGO_PKBM}");
                imgLogo.setExpression(expLogo);
                title.addElement(imgLogo);
            }

            JRDesignStaticText textYayasan = new JRDesignStaticText();
            textYayasan.setText("YAYASAN PENDIDIKAN NONFORMAL & KESETARAAN");
            textYayasan.setX(75);
            textYayasan.setY(0);
            textYayasan.setWidth(450);
            textYayasan.setHeight(16);
            textYayasan.setFontSize(10f);
            textYayasan.setBold(true);
            textYayasan.setHorizontalTextAlign(HorizontalTextAlignEnum.CENTER);
            title.addElement(textYayasan);

            JRDesignStaticText textKop = new JRDesignStaticText();
            textKop.setText("PKBM ALIMMUTAMAD");
            textKop.setX(75);
            textKop.setY(16);
            textKop.setWidth(450);
            textKop.setHeight(24);
            textKop.setFontSize(16f);
            textKop.setBold(true);
            textKop.setForecolor(new Color(15, 45, 90));
            textKop.setHorizontalTextAlign(HorizontalTextAlignEnum.CENTER);
            title.addElement(textKop);

            JRDesignStaticText textAlamat = new JRDesignStaticText();
            textAlamat.setText("Program Pendidikan Kesetaraan Paket B (Setara SMP) & Paket C (Setara SMA)\n"
                    + "Kabupaten Kuningan, Jawa Barat • Email: info@pkbmalimmutamad.sch.id");
            textAlamat.setX(75);
            textAlamat.setY(40);
            textAlamat.setWidth(450);
            textAlamat.setHeight(26);
            textAlamat.setFontSize(8.5f);
            textAlamat.setHorizontalTextAlign(HorizontalTextAlignEnum.CENTER);
            title.addElement(textAlamat);

            JRDesignLine lineTebal = new JRDesignLine();
            lineTebal.setX(0);
            lineTebal.setY(72);
            lineTebal.setWidth(535);
            lineTebal.setHeight(0);
            lineTebal.getLinePen().setLineWidth(2f);
            title.addElement(lineTebal);

            JRDesignLine lineTipis = new JRDesignLine();
            lineTipis.setX(0);
            lineTipis.setY(75);
            lineTipis.setWidth(535);
            lineTipis.setHeight(0);
            lineTipis.getLinePen().setLineWidth(0.75f);
            title.addElement(lineTipis);

            JRDesignStaticText textJudulRapor = new JRDesignStaticText();
            textJudulRapor.setText("LAPORAN HASIL BELAJAR PESERTA DIDIK (RAPOR)");
            textJudulRapor.setX(0);
            textJudulRapor.setY(83);
            textJudulRapor.setWidth(535);
            textJudulRapor.setHeight(20);
            textJudulRapor.setFontSize(11.5f);
            textJudulRapor.setBold(true);
            textJudulRapor.setHorizontalTextAlign(HorizontalTextAlignEnum.CENTER);
            title.addElement(textJudulRapor);

            design.setTitle(title);

            // ================= PAGE HEADER =================
            JRDesignBand pageHeader = new JRDesignBand();
            pageHeader.setHeight(65);

            addLabelValue(pageHeader, "Nama Peserta Didik", "$F{nama}", 0, 5, 105, 190);
            addLabelValue(pageHeader, "NISN / ID Siswa", "$F{nisn}", 0, 24, 105, 190);
            addLabelValue(pageHeader, "Nama Lembaga", "\"PKBM Alimmutamad\"", 0, 43, 105, 190);

            addLabelValue(pageHeader, "Program Paket", "$F{paket} != null ? $F{paket} : \"-\"", 315, 5, 95, 125);
            addLabelValue(pageHeader, "Tahun Pelajaran", "\"2026 / 2027\"", 315, 24, 95, 125);
            addLabelValue(pageHeader, "Semester", "\"Ganjil\"", 315, 43, 95, 125);

            design.setPageHeader(pageHeader);

            // ================= COLUMN HEADER =================
            JRDesignBand colHeader = new JRDesignBand();
            colHeader.setHeight(28);
            Color headerBg = new Color(225, 235, 248);

            addHeaderCell(colHeader, "No", 0, 35, 28, headerBg);
            addHeaderCell(colHeader, "Mata Pelajaran", 35, 270, 28, headerBg);
            addHeaderCell(colHeader, "Nilai Akhir", 305, 70, 28, headerBg);
            addHeaderCell(colHeader, "Predikat", 375, 60, 28, headerBg);
            addHeaderCell(colHeader, "Keterangan", 435, 100, 28, headerBg);

            design.setColumnHeader(colHeader);

            // ================= DETAIL =================
            JRDesignBand detail = new JRDesignBand();
            detail.setHeight(22);

            addDetailCell(detail, "$V{REPORT_COUNT}", 0, 35, 22, HorizontalTextAlignEnum.CENTER, 0);
            addDetailCell(detail, "$F{mapel} != null ? $F{mapel} : \"Belum ada data mata pelajaran\"",
                    35, 270, 22, HorizontalTextAlignEnum.LEFT, 8);
            addDetailCell(detail, "$F{nilai_akhir} != null ? String.format(\"%.1f\", $F{nilai_akhir}) : \"-\"",
                    305, 70, 22, HorizontalTextAlignEnum.CENTER, 0);

            String expPredikat = "$F{nilai_akhir} == null ? \"-\" : "
                    + "($F{nilai_akhir} >= 90 ? \"A\" : "
                    + "($F{nilai_akhir} >= 80 ? \"B\" : "
                    + "($F{nilai_akhir} >= 70 ? \"C\" : \"D\")))";
            addDetailCell(detail, expPredikat, 375, 60, 22, HorizontalTextAlignEnum.CENTER, 0);

            String expKet = "$F{nilai_akhir} == null ? \"-\" : ($F{nilai_akhir} >= 75 ? \"Tuntas\" : \"Perlu Remedial\")";
            addDetailCell(detail, expKet, 435, 100, 22, HorizontalTextAlignEnum.CENTER, 0);

            ((JRDesignSection) design.getDetailSection()).addBand(detail);

            // ================= SUMMARY =================
            JRDesignBand summary = new JRDesignBand();
            summary.setHeight(155);

            JRDesignTextField catatanBox = new JRDesignTextField();
            catatanBox.setX(0);
            catatanBox.setY(12);
            catatanBox.setWidth(535);
            catatanBox.setHeight(26);
            catatanBox.setFontSize(8.5f);
            catatanBox.setItalic(true);
            catatanBox.setVerticalTextAlign(VerticalTextAlignEnum.MIDDLE);
            catatanBox.getLineBox().setLeftPadding(6);
            catatanBox.getLineBox().getPen().setLineWidth(0.5f);

            JRDesignExpression expCatatan = new JRDesignExpression();
            expCatatan.setText("\"Catatan Akademik: Rata-rata nilai \" + ($V{RATA_RATA} != null ? String.format(\"%.1f\", $V{RATA_RATA}) : \"0.0\") + \" - \" + "
                    + "($V{RATA_RATA} != null && $V{RATA_RATA} >= 80 ? \"Sangat Baik, pertahankan prestasi!\" : "
                    + "($V{RATA_RATA} != null && $V{RATA_RATA} >= 70 ? \"Baik, tingkatkan lagi belajarnya!\" : \"Perlu bimbingan dan remedial.\"))");
            catatanBox.setExpression(expCatatan);
            summary.addElement(catatanBox);

            JRDesignStaticText ttdKiriAtas = new JRDesignStaticText();
            ttdKiriAtas.setText("Mengetahui,\nGuru / Wali Kelas");
            ttdKiriAtas.setX(20);
            ttdKiriAtas.setY(52);
            ttdKiriAtas.setWidth(180);
            ttdKiriAtas.setHeight(28);
            ttdKiriAtas.setFontSize(9.5f);
            ttdKiriAtas.setHorizontalTextAlign(HorizontalTextAlignEnum.CENTER);
            summary.addElement(ttdKiriAtas);

            JRDesignTextField ttdKiriNama = new JRDesignTextField();
            ttdKiriNama.setX(20);
            ttdKiriNama.setY(120);
            ttdKiriNama.setWidth(180);
            ttdKiriNama.setHeight(28);
            ttdKiriNama.setFontSize(9.5f);
            ttdKiriNama.setBold(true);
            ttdKiriNama.setHorizontalTextAlign(HorizontalTextAlignEnum.CENTER);
            JRDesignExpression expGuru = new JRDesignExpression();
            expGuru.setText("$P{NAMA_Guru} != null && $P{NAMA_Guru}.length() > 0 ? $P{NAMA_Guru} : \"( ......................................... )\"");
            ttdKiriNama.setExpression(expGuru);
            summary.addElement(ttdKiriNama);

            JRDesignTextField ttdKananAtas = new JRDesignTextField();
            ttdKananAtas.setX(325);
            ttdKananAtas.setY(45);
            ttdKananAtas.setWidth(195);
            ttdKananAtas.setHeight(35);
            ttdKananAtas.setFontSize(9.5f);
            ttdKananAtas.setHorizontalTextAlign(HorizontalTextAlignEnum.CENTER);
            JRDesignExpression expTtdKanan = new JRDesignExpression();
            expTtdKanan.setText("\"Kuningan, \" + $P{TANGGAL_CETAK} + \"\\nKepala PKBM Alimmutamad\"");
            ttdKananAtas.setExpression(expTtdKanan);
            summary.addElement(ttdKananAtas);

            JRDesignTextField ttdKananNama = new JRDesignTextField();
            ttdKananNama.setX(325);
            ttdKananNama.setY(120);
            ttdKananNama.setWidth(195);
            ttdKananNama.setHeight(28);
            ttdKananNama.setFontSize(9.5f);
            ttdKananNama.setBold(true);
            ttdKananNama.setHorizontalTextAlign(HorizontalTextAlignEnum.CENTER);
            JRDesignExpression expKepala = new JRDesignExpression();
            expKepala.setText("$P{NAMA_KEPALA} != null && $P{NAMA_KEPALA}.length() > 0 ? $P{NAMA_KEPALA} : \"( ......................................... )\"");
            ttdKananNama.setExpression(expKepala);
            summary.addElement(ttdKananNama);

            design.setSummary(summary);

            // ================= PARAMETER VALUES =================
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMMM yyyy", new Locale("id", "ID"));
            String tanggalHariIni = sdf.format(new Date());

            String namaKepala = "";
            String namaGuru = "";
            String paketSiswa = "";

            try (java.sql.PreparedStatement ps = conn.prepareStatement("SELECT paket FROM users WHERE username = ?")) {
                ps.setString(1, nisnSiswa);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) paketSiswa = rs.getString("paket");
                }
            }

            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT nama FROM users WHERE role = 'Kepala' LIMIT 1")) {
                if (rs.next()) namaKepala = rs.getString("nama");
            }

            if (paketSiswa != null && !paketSiswa.isEmpty()) {
                try (java.sql.PreparedStatement ps = conn.prepareStatement(
                        "SELECT nama FROM users WHERE role = 'Guru' AND paket = ? LIMIT 1")) {
                    ps.setString(1, paketSiswa);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) namaGuru = rs.getString("nama");
                    }
                }
            }

            Map<String, Object> parameter = new HashMap<>();
            parameter.put("NISN_SISWA", nisnSiswa);
            parameter.put("TANGGAL_CETAK", tanggalHariIni);
            parameter.put("LOGO_PKBM", logoStream);
            parameter.put("NAMA_KEPALA", namaKepala);
            parameter.put("NAMA_Guru", namaGuru);

            JasperReport jasperReport = JasperCompileManager.compileReport(design);
            return JasperFillManager.fillReport(jasperReport, parameter, conn);
        }
    }

    private static void addLabelValue(JRDesignBand band, String label, String expText,
                                      int x, int y, int labelWidth, int valWidth) {
        JRDesignStaticText lbl = new JRDesignStaticText();
        lbl.setText(label);
        lbl.setX(x);
        lbl.setY(y);
        lbl.setWidth(labelWidth);
        lbl.setHeight(16);
        lbl.setFontSize(9.5f);
        lbl.setBold(true);
        band.addElement(lbl);

        JRDesignTextField val = new JRDesignTextField();
        val.setX(x + labelWidth);
        val.setY(y);
        val.setWidth(valWidth);
        val.setHeight(16);
        val.setFontSize(9.5f);
        JRDesignExpression exp = new JRDesignExpression();
        exp.setText("\": \" + (" + expText + ")");
        val.setExpression(exp);
        band.addElement(val);
    }

    private static void addHeaderCell(JRDesignBand band, String text, int x, int width,
                                      int height, Color bgColor) {
        JRDesignStaticText cell = new JRDesignStaticText();
        cell.setText(text);
        cell.setX(x);
        cell.setY(0);
        cell.setWidth(width);
        cell.setHeight(height);
        cell.setFontSize(9.5f);
        cell.setBold(true);
        cell.setMode(ModeEnum.OPAQUE);
        cell.setBackcolor(bgColor);
        cell.setHorizontalTextAlign(HorizontalTextAlignEnum.CENTER);
        cell.setVerticalTextAlign(VerticalTextAlignEnum.MIDDLE);
        cell.getLineBox().getPen().setLineWidth(0.75f);
        band.addElement(cell);
    }

    private static void addDetailCell(JRDesignBand band, String expression, int x, int width,
                                      int height, HorizontalTextAlignEnum align, int leftPad) {
        JRDesignTextField cell = new JRDesignTextField();
        cell.setX(x);
        cell.setY(0);
        cell.setWidth(width);
        cell.setHeight(height);
        cell.setFontSize(9.5f);
        cell.setHorizontalTextAlign(align);
        cell.setVerticalTextAlign(VerticalTextAlignEnum.MIDDLE);
        if (leftPad > 0) {
            cell.getLineBox().setLeftPadding(leftPad);
        }
        cell.getLineBox().getPen().setLineWidth(0.75f);
        JRDesignExpression exp = new JRDesignExpression();
        exp.setText(expression);
        cell.setExpression(exp);
        band.addElement(cell);
    }

    public static void main(String[] args) {
        tampilkan("0108803844");
    }
}