package view;

import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import model.TugasModel;
import dao.TugasDAO;

public class ModalTugasView extends JDialog {

    private TugasModel tugas;
    private List<SoalItem> daftarSoal = new ArrayList<>();
    private int indexSekarang = 0;
    private boolean selesai = false;

    private JPanel panelSoal;
    private JButton btnPrev, btnNext, btnSubmit;
    private JTextArea txtJawabanEssay;
    private JPanel panelRadio;
    private ButtonGroup group;
    private JRadioButton rbA, rbB, rbC, rbD;

    public ModalTugasView(Frame parent, boolean modal, TugasModel tugas) {
        super(parent, modal);
        this.tugas = tugas;
        setTitle("Kerjakan Tugas: " + tugas.getJudulTugas());
        setSize(750, 600);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        System.out.println("DEBUG MODAL - id_tugas=" + tugas.getId()
                + ", nama=" + tugas.getNamaSiswa()
                + ", tipe=" + tugas.getTipeTugas());

        parseSoal();
        setupUI();
    }

    private void parseSoal() {
        String soalDetail = tugas.getSoalDetail();
        if (soalDetail == null) soalDetail = "";
        System.out.println("DEBUG - Parse soal, panjang: " + soalDetail.length());

        daftarSoal.clear();

        // 1. Parse Soal Pilihan Ganda (PG)
        if (soalDetail.contains("[SOAL PG")) {
            String[] pgParts = soalDetail.split("\\[SOAL PG");
            for (int i = 1; i < pgParts.length; i++) {
                String part = pgParts[i];
                SoalItem soal = new SoalItem();
                soal.tipe = "PG";
                soal.nomor = daftarSoal.size() + 1;

                int endSoal = part.indexOf("[A]");
                if (endSoal != -1) {
                    String soalText = part.substring(0, endSoal).trim();
                    int bracketIdx = soalText.indexOf("]");
                    if (bracketIdx != -1 && bracketIdx + 1 < soalText.length()) {
                        soalText = soalText.substring(bracketIdx + 1).trim();
                    }
                    soal.soal = soalText;

                    soal.pilihanA = extractText(part, "[A]", "[B]");
                    soal.pilihanB = extractText(part, "[B]", "[C]");
                    soal.pilihanC = extractText(part, "[C]", "[D]");

                    // Batas akhir opsi D adalah tag [KUNCI (baik [KUNCI: A] maupun [KUNCI])
                    int idxKunci = part.indexOf("[KUNCI");
                    if (idxKunci != -1) {
                        int startD = part.indexOf("[D]");
                        if (startD != -1 && startD + 3 <= idxKunci) {
                            soal.pilihanD = part.substring(startD + 3, idxKunci).trim();
                        }
                        String rawKunci = extractText(part, "[KUNCI", "]");
                        soal.kunciJawaban = rawKunci.replaceAll("[^A-Da-d]", "").toUpperCase();
                    } else {
                        soal.pilihanD = extractText(part, "[D]", "\n");
                    }

                    // Fallback dari list TugasModel jika ada pilihan yang masih kosong
                    int pgIdx = i - 1;
                    if (soal.pilihanA.isEmpty() && tugas.getPilihanA() != null && pgIdx < tugas.getPilihanA().size()) {
                        soal.pilihanA = tugas.getPilihanA().get(pgIdx);
                    }
                    if (soal.pilihanB.isEmpty() && tugas.getPilihanB() != null && pgIdx < tugas.getPilihanB().size()) {
                        soal.pilihanB = tugas.getPilihanB().get(pgIdx);
                    }
                    if (soal.pilihanC.isEmpty() && tugas.getPilihanC() != null && pgIdx < tugas.getPilihanC().size()) {
                        soal.pilihanC = tugas.getPilihanC().get(pgIdx);
                    }
                    if (soal.pilihanD.isEmpty() && tugas.getPilihanD() != null && pgIdx < tugas.getPilihanD().size()) {
                        soal.pilihanD = tugas.getPilihanD().get(pgIdx);
                    }
                    if (soal.kunciJawaban.isEmpty() && tugas.getKunciJawaban() != null && pgIdx < tugas.getKunciJawaban().size()) {
                        soal.kunciJawaban = tugas.getKunciJawaban().get(pgIdx);
                    }

                    daftarSoal.add(soal);
                }
            }
        }

        // 2. Parse Soal Essay (mendukung soal multi-baris / multi-paragraf)
        if (soalDetail.contains("[SOAL ESSAY")) {
            String[] essayParts = soalDetail.split("\\[SOAL ESSAY");
            for (int i = 1; i < essayParts.length; i++) {
                String part = essayParts[i];
                SoalItem soal = new SoalItem();
                soal.tipe = "ESSAY";
                soal.nomor = daftarSoal.size() + 1;

                int startIdx = part.indexOf("]");
                String isiSoal = (startIdx != -1 && startIdx + 1 < part.length())
                        ? part.substring(startIdx + 1)
                        : part;

                int endTagIdx = isiSoal.indexOf("[");
                if (endTagIdx != -1) {
                    isiSoal = isiSoal.substring(0, endTagIdx);
                }

                soal.soal = isiSoal.trim();
                daftarSoal.add(soal);
            }
        }

        System.out.println("DEBUG - Total soal: " + daftarSoal.size());
    }

    private String extractText(String text, String start, String end) {
        int startIdx = text.indexOf(start);
        if (startIdx == -1) return "";
        startIdx += start.length();
        int endIdx = text.indexOf(end, startIdx);
        if (endIdx == -1) endIdx = text.length();
        return text.substring(startIdx, endIdx).trim();
    }

    private void setupUI() {
        JPanel panelInfo = new JPanel(new GridLayout(0, 1, 5, 5));
        panelInfo.setBorder(BorderFactory.createTitledBorder("Informasi Tugas"));
        panelInfo.add(new JLabel("📚 Mata Pelajaran: " + tugas.getMapel()));
        panelInfo.add(new JLabel("📝 Judul: " + tugas.getJudulTugas()));

        JLabel lblDeadline = new JLabel("⏰ Deadline: " + tugas.getDeadline());
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("EEEE, dd MMMM yyyy · HH:mm 'WIB'", new Locale("id", "ID"));
            Date deadline = sdf.parse(tugas.getDeadline());
            Date sekarang = new Date();
            long selisihJam = (deadline.getTime() - sekarang.getTime()) / (1000 * 60 * 60);

            if (selisihJam < 0) {
                lblDeadline.setForeground(Color.RED);
                lblDeadline.setFont(lblDeadline.getFont().deriveFont(Font.BOLD));
            } else if (selisihJam < 24) {
                lblDeadline.setForeground(Color.ORANGE);
            }
        } catch (Exception e) { }

        panelInfo.add(lblDeadline);

        panelSoal = new JPanel(new BorderLayout());
        panelSoal.setBorder(BorderFactory.createTitledBorder("📖 Soal Tugas"));

        JPanel panelBottom = new JPanel(new BorderLayout());
        JPanel panelNav = new JPanel(new FlowLayout());
        btnPrev = new JButton("◀ Sebelumnya");
        btnNext = new JButton("Berikutnya ▶");
        btnSubmit = new JButton("📤 SUBMIT SEMUA JAWABAN");
        btnSubmit.setBackground(new Color(34, 197, 94));
        btnSubmit.setForeground(Color.WHITE);
        btnSubmit.setFont(new Font("SansSerif", Font.BOLD, 14));

        btnPrev.addActionListener(e -> {
            simpanJawabanSaatIni();
            if (indexSekarang > 0) {
                indexSekarang--;
                tampilkanSoal(indexSekarang);
            }
        });

        btnNext.addActionListener(e -> {
            simpanJawabanSaatIni();
            if (indexSekarang < daftarSoal.size() - 1) {
                indexSekarang++;
                tampilkanSoal(indexSekarang);
            }
        });

        btnSubmit.addActionListener(e -> submitSemuaJawaban());

        panelNav.add(btnPrev);
        panelNav.add(btnNext);
        panelBottom.add(panelNav, BorderLayout.CENTER);
        panelBottom.add(btnSubmit, BorderLayout.SOUTH);

        add(panelInfo, BorderLayout.NORTH);
        add(panelSoal, BorderLayout.CENTER);
        add(panelBottom, BorderLayout.SOUTH);

        if (!daftarSoal.isEmpty()) {
            tampilkanSoal(0);
        } else {
            panelSoal.add(new JLabel("Tidak ada soal!", SwingConstants.CENTER));
        }
    }

    private void simpanJawabanSaatIni() {
        if (indexSekarang >= 0 && indexSekarang < daftarSoal.size()) {
            SoalItem soal = daftarSoal.get(indexSekarang);

            if (soal.tipe.equals("PG")) {
                if (rbA != null && rbA.isSelected()) soal.jawaban = "A";
                else if (rbB != null && rbB.isSelected()) soal.jawaban = "B";
                else if (rbC != null && rbC.isSelected()) soal.jawaban = "C";
                else if (rbD != null && rbD.isSelected()) soal.jawaban = "D";
            } else if (soal.tipe.equals("ESSAY") && txtJawabanEssay != null) {
                soal.jawaban = txtJawabanEssay.getText();
            }
        }
    }

    private void tampilkanSoal(int index) {
        panelSoal.removeAll();
        SoalItem soal = daftarSoal.get(index);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel lblSoalInfo = new JLabel("Soal " + (index + 1) + " dari " + daftarSoal.size() + " (" + soal.tipe + ")");
        lblSoalInfo.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblSoalInfo.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(lblSoalInfo);
        mainPanel.add(Box.createVerticalStrut(10));

        JTextArea txtSoal = new JTextArea(5, 50);
        txtSoal.setText(soal.soal);
        txtSoal.setEditable(false);
        txtSoal.setLineWrap(true);
        txtSoal.setWrapStyleWord(true);
        txtSoal.setFont(new Font("SansSerif", Font.PLAIN, 13));
        JScrollPane scrollSoal = new JScrollPane(txtSoal);
        scrollSoal.setBorder(BorderFactory.createTitledBorder("📖 Soal #" + soal.nomor));
        mainPanel.add(scrollSoal);
        mainPanel.add(Box.createVerticalStrut(15));

        JPanel panelJawab = new JPanel(new BorderLayout());
        panelJawab.setBorder(BorderFactory.createTitledBorder("✏️ Jawaban Anda"));

        if (soal.tipe.equals("PG")) {
            panelRadio = new JPanel(new GridLayout(4, 1, 5, 5));
            panelRadio.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            group = new ButtonGroup();
            rbA = new JRadioButton("A. " + soal.pilihanA);
            rbB = new JRadioButton("B. " + soal.pilihanB);
            rbC = new JRadioButton("C. " + soal.pilihanC);
            rbD = new JRadioButton("D. " + soal.pilihanD);

            group.add(rbA); group.add(rbB); group.add(rbC); group.add(rbD);
            panelRadio.add(rbA); panelRadio.add(rbB); panelRadio.add(rbC); panelRadio.add(rbD);

            if (soal.jawaban != null) {
                if (soal.jawaban.equals("A")) rbA.setSelected(true);
                else if (soal.jawaban.equals("B")) rbB.setSelected(true);
                else if (soal.jawaban.equals("C")) rbC.setSelected(true);
                else if (soal.jawaban.equals("D")) rbD.setSelected(true);
            }

            panelJawab.add(panelRadio, BorderLayout.CENTER);
            txtJawabanEssay = null;
        } else {
            txtJawabanEssay = new JTextArea(6, 50);
            txtJawabanEssay.setLineWrap(true);
            txtJawabanEssay.setWrapStyleWord(true);
            txtJawabanEssay.setFont(new Font("SansSerif", Font.PLAIN, 13));
            if (soal.jawaban != null) txtJawabanEssay.setText(soal.jawaban);
            panelJawab.add(new JScrollPane(txtJawabanEssay), BorderLayout.CENTER);
            panelRadio = null;
        }

        mainPanel.add(panelJawab);
        panelSoal.add(mainPanel, BorderLayout.CENTER);

        btnPrev.setEnabled(index > 0);
        btnNext.setEnabled(index < daftarSoal.size() - 1);

        panelSoal.revalidate();
        panelSoal.repaint();
    }

    private void submitSemuaJawaban() {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("EEEE, dd MMMM yyyy · HH:mm 'WIB'", new Locale("id", "ID"));
            Date deadline = sdf.parse(tugas.getDeadline());
            if (new Date().after(deadline)) {
                JOptionPane.showMessageDialog(this,
                        "⛔ MAAF, BATAS WAKTU TELAH BERAKHIR! ⛔\n\n"
                        + "Deadline: " + tugas.getDeadline() + "\n"
                        + "Anda sudah tidak dapat mengirim jawaban.",
                        "Deadline Lewat", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (Exception e) { }

        simpanJawabanSaatIni();

        int belumDijawab = 0;
        for (SoalItem soal : daftarSoal) {
            if (soal.jawaban == null || soal.jawaban.trim().isEmpty()) {
                belumDijawab++;
            }
        }

        String pesanKonfirmasi = (belumDijawab > 0)
                ? "Masih ada " + belumDijawab + " soal yang belum dijawab.\nYakin ingin mengumpulkan tugas sekarang?"
                : "Apakah Anda yakin ingin mengumpulkan semua jawaban?";

        int konfirmasi = JOptionPane.showConfirmDialog(this, pesanKonfirmasi,
                "Konfirmasi Pengumpulan", JOptionPane.YES_NO_OPTION);
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        StringBuilder semuaJawaban = new StringBuilder();
        int totalPG = 0;
        int benarPG = 0;
        int totalEssay = 0;

        for (SoalItem soal : daftarSoal) {
            if (soal.tipe.equals("PG")) {
                totalPG++;
                String jwbPG = (soal.jawaban == null) ? "-" : soal.jawaban.trim();
                if (jwbPG.equalsIgnoreCase(soal.kunciJawaban)) {
                    benarPG++;
                }
                semuaJawaban.append("PG_").append(soal.nomor).append(": ").append(jwbPG).append("\n");
            } else if (soal.tipe.equals("ESSAY")) {
                totalEssay++;
                String jwbEssay = (soal.jawaban == null || soal.jawaban.trim().isEmpty())
                        ? "-"
                        : soal.jawaban.trim().replace("\r\n", " ").replace("\n", " ");
                semuaJawaban.append("ESSAY_").append(soal.nomor).append(": ").append(jwbEssay).append("\n");
            }
        }

        int nilaiPG = totalPG > 0 ? (benarPG * 100) / totalPG : 0;

        tugas.setJawabanSiswa(semuaJawaban.toString());
        tugas.setStatus("Selesai");

        if (totalPG > 0 && totalEssay == 0) {
            tugas.setNilaiSiswa(String.valueOf(nilaiPG));
        } else if (totalPG > 0 && totalEssay > 0) {
            tugas.setNilaiSiswa(String.valueOf(nilaiPG));
        } else {
            tugas.setNilaiSiswa("0");
        }

        if (tugas.getId() <= 0) {
            JOptionPane.showMessageDialog(this,
                    "⚠️ Gagal menyimpan: ID tugas tidak valid (0).\n"
                    + "Silakan hubungi guru untuk rilis ulang tugas.",
                    "Error ID Tugas", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (tugas.getNamaSiswa() == null || tugas.getNamaSiswa().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "⚠️ Gagal menyimpan: nama siswa kosong.\n"
                    + "Silakan logout dan login ulang.",
                    "Error Nama", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            TugasDAO.simpanJawabanSiswa(
                    tugas.getId(),
                    tugas.getNamaSiswa(),
                    tugas.getStatus(),
                    tugas.getFileJawaban() == null ? "-" : tugas.getFileJawaban(),
                    tugas.getJawabanSiswa(),
                    tugas.getNilaiSiswa() == null ? "-" : tugas.getNilaiSiswa()
            );

            TugasDAO.simpanNilaiPG(tugas.getId(), tugas.getNamaSiswa(), nilaiPG);

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "⚠️ Gagal menyimpan jawaban ke database:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        selesai = true;

        String pesan = "✅ Jawaban disimpan!\n\n";
        if (totalPG > 0 && totalEssay == 0) {
            pesan += "Nilai PG: " + nilaiPG;
        } else if (totalEssay > 0 && totalPG == 0) {
            pesan += "Jawaban essay akan dinilai oleh guru.";
        } else {
            pesan += "Nilai PG: " + nilaiPG + "\n"
                    + "Nilai essay akan ditambahkan oleh guru.";
        }
        JOptionPane.showMessageDialog(this, pesan);
        dispose();
    }

    public boolean isSelesai() { return selesai; }

    class SoalItem {
        String tipe;
        int nomor;
        String soal;
        String pilihanA = "", pilihanB = "", pilihanC = "", pilihanD = "";
        String kunciJawaban = "";
        String jawaban;
    }
}