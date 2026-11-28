package controller;

import java.awt.Desktop;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import dao.TugasDAO;
import dao.UserDAO;
import dao.MapelDAO;
import model.TugasModel;
import model.SesiLogin;
import model.DataAkademik;
import view.DashboardGuruView;
import view.ModalBuatSoalManual;
import view.ModalEditTugas;
import view.PenilaianTugasModal;

public class TugasGuruController {

    private DashboardGuruView view;
    private SimpleDateFormat penataFormat = new SimpleDateFormat("EEEE, dd MMMM yyyy · HH:mm 'WIB'", new Locale("id", "ID"));

    public TugasGuruController(DashboardGuruView view) {
        this.view = view;
        initControllerEvents();
        view.getCbxPaketTugas().setSelectedItem("Paket B");
        refreshTabelTugasGuru();
    }

    /** Ambil semua mapel milik guru (mendukung multi-mapel) */
    private List<String> getDaftarMapelGuru(String username) {
        List<String> hasil = new ArrayList<>();
        for (Object[] u : UserDAO.getAllUsers()) {
            if (u[0].equals(username) && u[5] != null) {
                String m = u[5].toString().trim();
                if (!m.isEmpty() && !m.equals("-") && !hasil.contains(m)) {
                    hasil.add(m);
                }
            }
        }
        return hasil;
    }

    /** Cek apakah deadline sudah lewat */
    private boolean isDeadlineLewat(String deadlineStr) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("EEEE, dd MMMM yyyy · HH:mm 'WIB'", new Locale("id", "ID"));
            Date deadline = sdf.parse(deadlineStr);
            return new Date().after(deadline);
        } catch (Exception e) {
            return false;
        }
    }

    private void resetOutlineForm() {
        view.getCbxPaketTugas().putClientProperty("JComponent.outline", null);
        view.getCbxMapelTugas().putClientProperty("JComponent.outline", null);
        view.getTxtJudulTugas().putClientProperty("JComponent.outline", null);
        view.getCbxCaraInputTugas().putClientProperty("JComponent.outline", null);
        view.getTxtSoalTugas().putClientProperty("JComponent.outline", null);
        view.getTxtNamaFileTugas().putClientProperty("JComponent.outline", null);
        view.getJdDeadline().putClientProperty("JComponent.outline", null);
    }

    private void initControllerEvents() {
        view.getCbxPaketTugas().setModel(new DefaultComboBoxModel<>(DataAkademik.PAKET));

        view.getCbxPaketTugas().addActionListener(e -> {
            if (view.getCbxPaketTugas().getSelectedItem() == null) return;
            String paketTerpilih = view.getCbxPaketTugas().getSelectedItem().toString().trim();
            view.getCbxMapelTugas().setModel(new DefaultComboBoxModel<>(new String[]{"-- Memuat --"}));
            if (paketTerpilih.contains("--")) return;

            List<String> mapelGuruList = getDaftarMapelGuru(SesiLogin.USERNAME_AKTIF);
            String[] daftarMasterPaket = MapelDAO.getMapelByPaket(paketTerpilih);

            List<String> listPilihan = new ArrayList<>();
            for (String mapelMaster : daftarMasterPaket) {
                for (String mGuru : mapelGuruList) {
                    if (mGuru.equalsIgnoreCase(mapelMaster) || mGuru.contains(mapelMaster) || mapelMaster.contains(mGuru)) {
                        if (!listPilihan.contains(mapelMaster)) {
                            listPilihan.add(mapelMaster);
                        }
                    }
                }
            }

            if (listPilihan.isEmpty()) {
                view.getCbxMapelTugas().setModel(new DefaultComboBoxModel<>(new String[]{"Tidak ada mapel"}));
            } else {
                view.getCbxMapelTugas().setModel(new DefaultComboBoxModel<>(listPilihan.toArray(new String[0])));
            }
            refreshTabelTugasGuru();
        });

        view.getCbxCaraInputTugas().addActionListener(e -> {
            String caraInput = (String) view.getCbxCaraInputTugas().getSelectedItem();
            if (caraInput == null) return;

            if (caraInput.equals("Ketik Soal Manual")) {
                try {
                    ModalBuatSoalManual modal = new ModalBuatSoalManual(view, true);
                    modal.setVisible(true);

                    if (modal.isSaved()) {
                        view.getCbxPaketTugas().setSelectedItem(modal.getPaket());
                        view.getCbxMapelTugas().setSelectedItem(modal.getMapel());
                        view.getTxtJudulTugas().setText(modal.getJudul());
                        view.getTxtSoalTugas().setText(modal.getSoal());
                        view.getJdDeadline().setDate(modal.getDeadline());
                        view.getJsWaktu().setValue(modal.getDeadline());
                        JOptionPane.showMessageDialog(view, "✅ Soal berhasil dibuat!\nSilakan klik Rilis Tugas untuk mengirim ke siswa.");
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(view, "Error: " + ex.getMessage());
                }
            } else if (caraInput.equals("Upload Berkas File Saja")) {
                view.getTxtSoalTugas().setText("");
                view.getTxtNamaFileTugas().setText("");
                JOptionPane.showMessageDialog(view,
                    "📁 MODE UPLOAD FILE\n\n" +
                    "1. Isi judul tugas\n" +
                    "2. Klik 'Cari File...' untuk membuat/memilih template .txt\n" +
                    "3. Klik 'Rilis Tugas Baru'",
                    "Info Upload File", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        view.getBtnBrowseTugas().addActionListener(e -> {
            try {
                File folder = new File("C:\\ModulElearning\\");
                if (!folder.exists()) folder.mkdirs();

                String[] templates = {"PG Only", "Essay Only", "Campuran (PG + Essay)"};
                int pilihan = JOptionPane.showOptionDialog(view,
                    "Pilih jenis template soal:",
                    "Pilih Template Tugas",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                    null, templates, templates[0]);

                File fileTemplate = null;
                String templateName = "";

                if (pilihan == 0) {
                    fileTemplate = new File("C:\\ModulElearning\\template_tugas_pg.txt");
                    templateName = "PG Only";
                    try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileTemplate))) {
                        writer.write("[SOAL] Contoh soal pilihan ganda?\n");
                        writer.write("[A] Pilihan A\n");
                        writer.write("[B] Pilihan B\n");
                        writer.write("[C] Pilihan C\n");
                        writer.write("[D] Pilihan D\n");
                        writer.write("[KUNCI] A\n\n");
                    }
                } else if (pilihan == 1) {
                    fileTemplate = new File("C:\\ModulElearning\\template_tugas_essay.txt");
                    templateName = "Essay Only";
                    try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileTemplate))) {
                        writer.write("[ESSAY] Contoh soal essay pertama?\n\n");
                        writer.write("[ESSAY] Contoh soal essay kedua?\n");
                    }
                } else if (pilihan == 2) {
                    fileTemplate = new File("C:\\ModulElearning\\template_tugas_campuran.txt");
                    templateName = "Campuran (PG + Essay)";
                    try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileTemplate))) {
                        writer.write("[SOAL] Contoh PG?\n[A] A\n[B] B\n[C] C\n[D] D\n[KUNCI] A\n\n");
                        writer.write("[ESSAY] Contoh essay?\n");
                    }
                } else {
                    return;
                }

                Desktop.getDesktop().open(fileTemplate);
                view.getTxtNamaFileTugas().setText(fileTemplate.getAbsolutePath());

                JOptionPane.showMessageDialog(view,
                    "✅ Template '" + templateName + "' dibuat!\n" +
                    "📁 " + fileTemplate.getAbsolutePath() + "\n" +
                    "Edit lalu simpan, kemudian klik 'Rilis Tugas Baru'.",
                    "Template Dibuat", JOptionPane.INFORMATION_MESSAGE);

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(view, "Error: " + ex.getMessage());
            }
        });

        // ========== RILIS TUGAS DENGAN VALIDASI KETAT ==========
        view.getBtnRilisTugas().addActionListener(e -> {
            resetOutlineForm();

            String paket = view.getCbxPaketTugas().getSelectedItem() != null
                    ? view.getCbxPaketTugas().getSelectedItem().toString().trim() : "";
            String mapel = view.getCbxMapelTugas().getSelectedItem() != null
                    ? view.getCbxMapelTugas().getSelectedItem().toString().trim() : "";
            String judul = view.getTxtJudulTugas().getText().trim();
            String caraInput = view.getCbxCaraInputTugas().getSelectedItem() != null
                    ? view.getCbxCaraInputTugas().getSelectedItem().toString() : "-- Pilih Cara --";

            // 1. Validasi Paket & Mapel
            if (paket.isEmpty() || paket.startsWith("--")) {
                view.getCbxPaketTugas().putClientProperty("JComponent.outline", "error");
                JOptionPane.showMessageDialog(view, "Pilih Tingkat Paket terlebih dahulu!", "Validasi Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (mapel.isEmpty() || mapel.startsWith("--") || mapel.equals("Tidak ada mapel")) {
                view.getCbxMapelTugas().putClientProperty("JComponent.outline", "error");
                JOptionPane.showMessageDialog(view, "Mata pelajaran tidak valid atau Anda tidak mengampu mapel pada " + paket + "!", "Validasi Error", JOptionPane.
                        WARNING_MESSAGE);
                return;
            }

            // 2. Validasi Judul Tugas
            if (judul.isEmpty()) {
                view.getTxtJudulTugas().putClientProperty("JComponent.outline", "error");
                view.getTxtJudulTugas().requestFocus();
                JOptionPane.showMessageDialog(view, "Judul Tugas tidak boleh kosong!", "Validasi Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (judul.length() < 4) {
                view.getTxtJudulTugas().putClientProperty("JComponent.outline", "error");
                view.getTxtJudulTugas().requestFocus();
                JOptionPane.showMessageDialog(view, "Judul Tugas terlalu singkat (minimal 4 karakter)!", "Validasi Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            // Cek duplikat judul tugas pada paket & mapel yang sama
            for (TugasModel t : TugasDAO.getByPaketMapel(paket, mapel)) {
                if (t.getJudulTugas().equalsIgnoreCase(judul)) {
                    view.getTxtJudulTugas().putClientProperty("JComponent.outline", "error");
                    view.getTxtJudulTugas().requestFocus();
                    JOptionPane.showMessageDialog(view, "Tugas dengan judul '" + judul + "' sudah ada pada mapel " + mapel + " (" + paket + ")!", "Judul Duplikat", 
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }
            }

            // 3. Validasi Metode Input & Isi Soal
            if (caraInput.equals("-- Pilih Cara --")) {
                view.getCbxCaraInputTugas().putClientProperty("JComponent.outline", "error");
                JOptionPane.showMessageDialog(view, "Pilih Metode Input Soal terlebih dahulu!", "Validasi Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String soalFinal = "";
            String tipeTugasFinal = "FILE";

            if (caraInput.equals("Upload Berkas File Saja")) {
                String filePath = view.getTxtNamaFileTugas().getText().trim();
                if (filePath.isEmpty()) {
                    view.getTxtNamaFileTugas().putClientProperty("JComponent.outline", "error");
                    JOptionPane.showMessageDialog(view, "Pilih file soal (.txt) melalui tombol 'Cari File...' terlebih dahulu!", "File Belum Dipilih", JOptionPane.
                            WARNING_MESSAGE);
                    return;
                }
                File f = new File(filePath);
                if (!f.exists() || !f.isFile() || !filePath.toLowerCase().endsWith(".txt")) {
                    view.getTxtNamaFileTugas().putClientProperty("JComponent.outline", "error");
                    JOptionPane.showMessageDialog(view, "File tidak ditemukan atau bukan berformat .txt!", "File Tidak Valid", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                soalFinal = parseFileTugas(filePath);
                if (soalFinal.isEmpty()) {
                    view.getTxtNamaFileTugas().putClientProperty("JComponent.outline", "error");
                    JOptionPane.showMessageDialog(view, "Format isi file .txt tidak valid! Pastikan menggunakan tag [SOAL]/[KUNCI] atau [ESSAY] sesuai template.", 
                            "Format Soal Salah", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                tipeTugasFinal = detectTipeDariSoal(soalFinal);
                view.getTxtSoalTugas().setText(soalFinal);
            } else {
                soalFinal = view.getTxtSoalTugas().getText().trim();
                if (soalFinal.isEmpty()) {
                    view.getTxtSoalTugas().putClientProperty("JComponent.outline", "error");
                    view.getTxtSoalTugas().requestFocus();
                    JOptionPane.showMessageDialog(view, "Isi soal tugas masih kosong!", "Validasi Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                tipeTugasFinal = detectTipeDariSoal(soalFinal);
            }

            // Validasi struktur soal PG (kunci wajib A/B/C/D dan opsi tidak kosong)
            String errorStruktur = validasiStrukturSoal(soalFinal);
            if (errorStruktur != null) {
                JOptionPane.showMessageDialog(view, errorStruktur, "Struktur Soal Tidak Valid", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int jumlahSoal = hitungJumlahSoal(soalFinal);
            if (jumlahSoal <= 0) {
                JOptionPane.showMessageDialog(view, "Tidak ditemukan butir soal yang valid! Gunakan format [SOAL] atau [ESSAY].", "Validasi Error", JOptionPane.
                        WARNING_MESSAGE);
                return;
            }

            // 4. Validasi Tanggal & Jam Deadline tidak boleh di masa lalu
            Date tglDeadline = view.getJdDeadline().getDate();
            Date jamDeadline = (Date) view.getJsWaktu().getValue();

            if (tglDeadline == null || jamDeadline == null) {
                view.getJdDeadline().putClientProperty("JComponent.outline", "error");
                JOptionPane.showMessageDialog(view, "Pilih tanggal dan jam deadline terlebih dahulu!", "Validasi Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Calendar cal = Calendar.getInstance();
            cal.setTime(tglDeadline);
            Calendar calJam = Calendar.getInstance();
            calJam.setTime(jamDeadline);
            cal.set(Calendar.HOUR_OF_DAY, calJam.get(Calendar.HOUR_OF_DAY));
            cal.set(Calendar.MINUTE, calJam.get(Calendar.MINUTE));
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);

            Date waktuDeadlineGabung = cal.getTime();
            if (!waktuDeadlineGabung.after(new Date())) {
                view.getJdDeadline().putClientProperty("JComponent.outline", "error");
                JOptionPane.showMessageDialog(view,
                    "Waktu deadline tidak boleh sudah lewat dari waktu sekarang!\nSilakan atur tanggal atau jam ke depan.",
                    "Deadline Tidak Valid", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String deadline = penataFormat.format(waktuDeadlineGabung);

            // 5. Cek apakah ada siswa di paket tersebut
            String[] daftarSiswa = UserDAO.getSiswaByPaket(paket);
            if (daftarSiswa.length == 0) {
                JOptionPane.showMessageDialog(view,
                    "Tidak ada siswa terdaftar pada " + paket + "!\nTambahkan data siswa terlebih dahulu sebelum merilis tugas.",
                    "Siswa Kosong", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int konfirmasi = JOptionPane.showConfirmDialog(view,
                "Yakin akan merilis tugas?\n\n" +
                "Paket: " + paket + "\n" +
                "Mapel: " + mapel + "\n" +
                "Judul: " + judul + "\n" +
                "Tipe: " + tipeTugasFinal + "\n" +
                "Deadline: " + deadline + "\n" +
                "Jumlah Soal: " + jumlahSoal + "\n\n" +
                "Tugas akan dikirim ke " + daftarSiswa.length + " siswa dalam paket " + paket,
                "Konfirmasi Rilis Tugas", JOptionPane.YES_NO_OPTION);

            if (konfirmasi != JOptionPane.YES_OPTION) return;

            TugasModel header;
            if ("PG".equals(tipeTugasFinal)) {
                List<String> kunciList = new ArrayList<>();
                List<String> aList = new ArrayList<>(), bList = new ArrayList<>(),
                             cList = new ArrayList<>(), dList = new ArrayList<>();

                String[] lines = soalFinal.split("\n");
                for (String line : lines) {
                    line = line.trim();
                    if (line.startsWith("[KUNCI]")) kunciList.add(line.substring(7).trim().toUpperCase());
                    else if (line.startsWith("[A]")) aList.add(line.substring(3).trim());
                    else if (line.startsWith("[B]")) bList.add(line.substring(3).trim());
                    else if (line.startsWith("[C]")) cList.add(line.substring(3).trim());
                    else if (line.startsWith("[D]")) dList.add(line.substring(3).trim());
                }

                header = new TugasModel(paket, mapel, judul, deadline, null,
                    soalFinal, aList, bList, cList, dList, kunciList);
            } else if ("ESSAY".equals(tipeTugasFinal)) {
                header = new TugasModel(paket, mapel, judul, deadline, null, soalFinal, true);
            } else {
                header = new TugasModel(paket, mapel, judul, soalFinal,
                    view.getTxtNamaFileTugas().getText(), deadline, null);
            }

            TugasDAO.insert(header);

            int idTugasBaru = -1;
            for (TugasModel t : TugasDAO.getByPaketMapel(paket, mapel)) {
                if (t.getJudulTugas().equals(judul)) {
                    idTugasBaru = t.getId();
                    break;
                }
            }

            if (idTugasBaru == -1) {
                JOptionPane.showMessageDialog(view, "⚠️ Gagal mengambil ID tugas dari database!", "Error Database", JOptionPane.ERROR_MESSAGE);
                return;
            }

            for (String namaSiswa : daftarSiswa) {
                TugasDAO.simpanJawabanSiswa(idTugasBaru, namaSiswa,
                    "Belum Selesai", "-", "", "-");
            }

            refreshTabelTugasGuru();
            resetFormTugas();
            JOptionPane.showMessageDialog(view,
                "✅ Tugas '" + judul + "' berhasil dirilis ke " + daftarSiswa.length + " siswa!");
        });

        // ========== SELEKSI TABEL ==========
        // Single-click hanya mengaktifkan tombol Edit & Hapus; Double-click membuka Penilaian Siswa
        view.getTableTugasGuru().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = view.getTableTugasGuru().getSelectedRow();
                boolean adaBarisTerpilih = (row != -1);

                boolean deadlineLewat = false;
                if (adaBarisTerpilih) {
                    Object deadlineObj = view.getTableTugasGuru().getValueAt(row, 4);
                    if (deadlineObj != null) {
                        deadlineLewat = isDeadlineLewat(deadlineObj.toString());
                    }
                }

                view.getBtnTugasEdit().setEnabled(adaBarisTerpilih && !deadlineLewat);
                view.getBtnTugasHapus().setEnabled(adaBarisTerpilih);
            }
        });

        view.getBtnTugasEdit().addActionListener(e -> editTugasTerpilih());
        view.getBtnTugasHapus().addActionListener(e -> hapusTugasTerpilih());

        // Double-click baris tabel untuk memeriksa & menilai jawaban siswa
        view.getTableTugasGuru().addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    ubahPanelKiriJadiPemeriksa();
                }
            }
        });
    }

    /** Validasi kunci jawaban PG harus A/B/C/D dan opsi tidak kosong */
    private String validasiStrukturSoal(String soal) {
        int nomor = 0;
        for (String line : soal.split("\n")) {
            line = line.trim();
            if (line.startsWith("[SOAL")) {
                nomor++;
            } else if (line.startsWith("[A]") || line.startsWith("[B]") || line.startsWith("[C]") || line.startsWith("[D]")) {
                if (line.substring(3).trim().isEmpty()) {
                    return "Opsi pilihan ganda pada soal nomor " + nomor + " tidak boleh kosong!";
                }
            } else if (line.startsWith("[KUNCI]")) {
                String kunci = line.substring(7).trim().toUpperCase();
                if (!kunci.matches("^[ABCD]$")) {
                    return "Kunci jawaban pada soal nomor " + nomor + " tidak valid ('" + kunci + "'). Kunci wajib A, B, C, atau D!";
                }
            }
        }
        return null;
    }

    private String detectTipeDariSoal(String soal) {
        boolean adaPG = soal.contains("[KUNCI]");
        boolean adaEssay = soal.contains("[ESSAY]");
        if (adaPG && !adaEssay) return "PG";
        if (adaEssay && !adaPG) return "ESSAY";
        if (adaPG && adaEssay) return "PG";
        return "FILE";
    }

    private int hitungJumlahSoal(String soal) {
        int count = 0;
        for (String line : soal.split("\n")) {
            line = line.trim();
            if (line.startsWith("[SOAL PG") || line.startsWith("[SOAL ESSAY")
                    || line.startsWith("[SOAL]") || line.startsWith("[ESSAY]")) {
                count++;
            }
        }
        return count;
    }

    private void resetFormTugas() {
        view.getTxtJudulTugas().setText("");
        view.getTxtSoalTugas().setText("");
        view.getTxtNamaFileTugas().setText("");
        view.getJdDeadline().setDate(new Date());
        view.getJsWaktu().setValue(new Date());
        view.getCbxCaraInputTugas().setSelectedIndex(0);
    }

    private void refreshTabelTugasGuru() {
        DefaultTableModel model = (DefaultTableModel) view.getTableTugasGuru().getModel();
        model.setRowCount(0);

        String filterPaket = view.getCbxPaketTugas().getSelectedItem() != null
                             ? view.getCbxPaketTugas().getSelectedItem().toString() : "";
        if (filterPaket.contains("--")) return;

        List<String> mapelGuruList = getDaftarMapelGuru(SesiLogin.USERNAME_AKTIF);
        java.util.Set<String> tugasSudahDitambahkan = new java.util.HashSet<>();

        for (TugasModel t : TugasDAO.getAll()) {
            boolean cocokMapel = false;
            for (String mGuru : mapelGuruList) {
                if (mGuru.equalsIgnoreCase(t.getMapel()) || mGuru.contains(t.getMapel())) {
                    cocokMapel = true;
                    break;
                }
            }
            if (t.getPaket().equalsIgnoreCase(filterPaket) && cocokMapel) {
                String kunciTugas = t.getPaket() + "|" + t.getMapel() + "|" + t.getJudulTugas();
                if (!tugasSudahDitambahkan.contains(kunciTugas)) {
                    model.addRow(new Object[]{
                        model.getRowCount() + 1,
                        t.getPaket(),
                        t.getMapel(),
                        t.getJudulTugas(),
                        t.getDeadline()
                    });
                    tugasSudahDitambahkan.add(kunciTugas);
                }
            }
        }

        view.getTableTugasGuru().setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(javax.swing.JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                java.awt.Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                Object deadlineObj = table.getValueAt(row, 4);
                if (deadlineObj != null && isDeadlineLewat(deadlineObj.toString())) {
                    if (!isSelected) {
                        c.setForeground(java.awt.Color.RED);
                        c.setFont(c.getFont().deriveFont(java.awt.Font.BOLD));
                    }
                } else if (isSelected) {
                    c.setForeground(table.getSelectionForeground());
                    c.setFont(c.getFont().deriveFont(java.awt.Font.PLAIN));
                } else {
                    c.setForeground(table.getForeground());
                    c.setFont(c.getFont().deriveFont(java.awt.Font.PLAIN));
                }
                return c;
            }
        });

        view.getBtnTugasEdit().setEnabled(false);
        view.getBtnTugasHapus().setEnabled(false);
    }

    private String parseFileTugas(String filePath) {
        StringBuilder hasil = new StringBuilder();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            String currentSoal = "";
            String currentA = "", currentB = "", currentC = "", currentD = "", currentKunci = "";
            boolean isPG = false;
            int nomorPG = 1, nomorEssay = 1;

            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                if (line.startsWith("[SOAL]")) {
                    if (isPG && !currentSoal.isEmpty()) {
                        hasil.append("[SOAL PG ").append(nomorPG++).append("]\n");
                        hasil.append(currentSoal).append("\n");
                        hasil.append("[A] ").append(currentA).append("\n");
                        hasil.append("[B] ").append(currentB).append("\n");
                        hasil.append("[C] ").append(currentC).append("\n");
                        hasil.append("[D] ").append(currentD).append("\n");
                        hasil.append("[KUNCI] ").append(currentKunci).append("\n\n");
                    }
                    currentSoal = line.substring(6).trim();
                    currentA = currentB = currentC = currentD = currentKunci = "";
                    isPG = true;
                } else if (line.startsWith("[ESSAY]")) {
                    if (!isPG && !currentSoal.isEmpty()) {
                        hasil.append("[SOAL ESSAY ").append(nomorEssay++).append("]\n");
                        hasil.append(currentSoal).append("\n\n");
                    }
                    currentSoal = line.substring(7).trim();
                    isPG = false;
                } else if (line.startsWith("[A]") && isPG) currentA = line.substring(3).trim();
                else if (line.startsWith("[B]") && isPG) currentB = line.substring(3).trim();
                else if (line.startsWith("[C]") && isPG) currentC = line.substring(3).trim();
                else if (line.startsWith("[D]") && isPG) currentD = line.substring(3).trim();
                else if (line.startsWith("[KUNCI]") && isPG) {
                    currentKunci = line.substring(7).trim();
                    hasil.append("[SOAL PG ").append(nomorPG++).append("]\n");
                    hasil.append(currentSoal).append("\n");
                    hasil.append("[A] ").append(currentA).append("\n");
                    hasil.append("[B] ").append(currentB).append("\n");
                    hasil.append("[C] ").append(currentC).append("\n");
                    hasil.append("[D] ").append(currentD).append("\n");
                    hasil.append("[KUNCI] ").append(currentKunci).append("\n\n");
                    currentSoal = "";
                    isPG = false;
                }
            }
            if (!currentSoal.isEmpty()) {
                if (isPG) {
                    hasil.append("[SOAL PG ").append(nomorPG).append("]\n");
                    hasil.append(currentSoal).append("\n");
                    hasil.append("[A] ").append(currentA).append("\n");
                    hasil.append("[B] ").append(currentB).append("\n");
                    hasil.append("[C] ").append(currentC).append("\n");
                    hasil.append("[D] ").append(currentD).append("\n");
                    hasil.append("[KUNCI] ").append(currentKunci).append("\n\n");
                } else {
                    hasil.append("[SOAL ESSAY ").append(nomorEssay).append("]\n");
                    hasil.append(currentSoal).append("\n\n");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(view, "Error membaca file: " + e.getMessage());
            return "";
        }
        return hasil.toString();
    }

    private void ubahPanelKiriJadiPemeriksa() {
        int row = view.getTableTugasGuru().getSelectedRow();
        if (row == -1) return;

        String paketTabel = view.getTableTugasGuru().getValueAt(row, 1).toString();
        String mapelTabel = view.getTableTugasGuru().getValueAt(row, 2).toString();
        String judulTabel = view.getTableTugasGuru().getValueAt(row, 3).toString();

        TugasModel header = null;
        for (TugasModel t : TugasDAO.getAll()) {
            if (t.getPaket().equals(paketTabel)
                    && t.getMapel().equals(mapelTabel)
                    && t.getJudulTugas().equals(judulTabel)) {
                header = t;
                break;
            }
        }

        if (header == null) return;

        int idTugas = header.getId();
        if (idTugas <= 0) {
            JOptionPane.showMessageDialog(view,
                "⚠️ ID tugas tidak valid (id=" + idTugas + ").\nSilakan rilis ulang tugas.",
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        List<TugasModel> daftarTugasSiswa = new ArrayList<>();
        for (Object[] j : TugasDAO.getJawabanByTugas(idTugas)) {
            String namaSiswa = (String) j[0];
            if (namaSiswa == null) continue;

            TugasModel t = new TugasModel(
                header.getPaket(), header.getMapel(),
                header.getJudulTugas(), header.getSoalDetail(),
                "-", header.getDeadline(), namaSiswa
            );
            t.setTipeTugas(header.getTipeTugas());
            t.setStatus((String) j[1]);
            t.setFileJawaban((String) j[2]);
            t.setJawabanSiswa((String) j[3]);
            t.setNilaiSiswa((String) j[4]);
            t.setId(idTugas);
            daftarTugasSiswa.add(t);
        }

        if (daftarTugasSiswa.isEmpty()) {
            JOptionPane.showMessageDialog(view, "Belum ada siswa yang mengerjakan tugas ini.");
            return;
        }

        PenilaianTugasModal modal = new PenilaianTugasModal(this.view, true);
        modal.isiTabel(daftarTugasSiswa);

        modal.getBtnTutupModal().addActionListener(e -> {
            modal.simpanNilai(daftarTugasSiswa);

            int berhasil = 0;
            int gagal = 0;
            for (TugasModel t : daftarTugasSiswa) {
                try {
                    if (t.getNamaSiswa() == null || t.getNamaSiswa().trim().isEmpty() || t.getId() <= 0) {
                        gagal++;
                        continue;
                    }
                    TugasDAO.simpanJawabanSiswa(
                        t.getId(),
                        t.getNamaSiswa(),
                        t.getStatus() == null ? "Belum Selesai" : t.getStatus(),
                        t.getFileJawaban() == null ? "-" : t.getFileJawaban(),
                        t.getJawabanSiswa() == null ? "" : t.getJawabanSiswa(),
                        t.getNilaiSiswa() == null ? "-" : t.getNilaiSiswa()
                    );
                    berhasil++;
                } catch (Exception ex) {
                    ex.printStackTrace();
                    gagal++;
                }
            }

            if (gagal > 0) {
                JOptionPane.showMessageDialog(view,
                    "🎉 Nilai tersimpan: " + berhasil + " siswa\n⚠️ Gagal: " + gagal + " siswa",
                    "Hasil Simpan", JOptionPane.WARNING_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(view, "🎉 Nilai berhasil disimpan untuk " + berhasil + " siswa!");
            }

            modal.dispose();
            refreshTabelTugasGuru();
        });

        modal.setVisible(true);
    }

    private TugasModel getTugasTerpilih() {
        int row = view.getTableTugasGuru().getSelectedRow();
        if (row == -1) return null;

        String paket = view.getTableTugasGuru().getValueAt(row, 1).toString();
        String mapel = view.getTableTugasGuru().getValueAt(row, 2).toString();
        String judul = view.getTableTugasGuru().getValueAt(row, 3).toString();

        for (TugasModel t : TugasDAO.getAll()) {
            if (t.getPaket().equals(paket)
                    && t.getMapel().equals(mapel)
                    && t.getJudulTugas().equals(judul)) {
                return t;
            }
        }
        return null;
    }

    private void editTugasTerpilih() {
        TugasModel t = getTugasTerpilih();
        if (t == null) {
            JOptionPane.showMessageDialog(view, "Pilih tugas di tabel terlebih dahulu!");
            return;
        }

        if (isDeadlineLewat(t.getDeadline())) {
            JOptionPane.showMessageDialog(view,
                "⚠️ Tugas sudah melewati deadline!\n\nDeadline: " + t.getDeadline() +
                "\n\nTidak bisa diedit karena siswa sudah tidak bisa mengumpulkan.",
                "Deadline Lewat", JOptionPane.WARNING_MESSAGE);
            return;
        }

        ModalEditTugas modal = new ModalEditTugas(view, true, t);
        modal.setVisible(true);

        if (modal.isSaved()) {
            try (java.sql.PreparedStatement ps = config.KoneksiDB.getConnection().prepareStatement(
                    "UPDATE tugas SET judul_tugas=?, deadline=? WHERE id=?")) {
                ps.setString(1, t.getJudulTugas());
                ps.setString(2, t.getDeadline());
                ps.setInt(3, t.getId());
                ps.executeUpdate();
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(view, "⚠️ Gagal update: " + ex.getMessage());
                return;
            }

            refreshTabelTugasGuru();
            JOptionPane.showMessageDialog(view, "✅ Tugas berhasil diupdate!");
        }
    }

    private void hapusTugasTerpilih() {
        TugasModel t = getTugasTerpilih();
        if (t == null) {
            JOptionPane.showMessageDialog(view, "Pilih tugas di tabel terlebih dahulu!");
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(view,
            "Yakin hapus tugas '" + t.getJudulTugas() + "'?\n\n" +
            "⚠️ PERHATIAN: Semua jawaban siswa untuk tugas ini\n" +
            "akan HILANG PERMANEN!\n\n" +
            "Paket: " + t.getPaket() + "\n" +
            "Mapel: " + t.getMapel(),
            "Konfirmasi Hapus Tugas",
            JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (konfirmasi == JOptionPane.YES_OPTION) {
            TugasDAO.delete(t.getId());
            refreshTabelTugasGuru();
            JOptionPane.showMessageDialog(view, "✅ Tugas berhasil dihapus!");
        }
    }
}