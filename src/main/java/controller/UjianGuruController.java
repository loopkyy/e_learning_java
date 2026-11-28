package controller;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import dao.UjianDAO;
import dao.UserDAO;
import dao.MapelDAO;
import model.DataAkademik;
import model.SesiLogin;
import model.UjianModel;
import view.DashboardGuruView;
import view.InputSoalManualModal;
import view.KoreksiEssayModal;

public class UjianGuruController {

    private DashboardGuruView view;
    private SimpleDateFormat penataFormat = new SimpleDateFormat("EEEE, dd MMMM yyyy · HH:mm 'WIB'", new java.util.Locale("id", "ID"));
    private List<String[]> listTampunganManualMassal = new ArrayList<>();
    private String tipeSoalTerakhir = "";

    public UjianGuruController(DashboardGuruView view) {
        this.view = view;
        aturKondisiFormUjianDinamis();
        refreshTabelUjian();
        initUjianEvents();
        setDefaultTanggalUjian();
    }

    /** Set default tanggal + jam saat form pertama kali dibuka */
    private void setDefaultTanggalUjian() {
        Date now = new Date();
        Calendar calEnd = Calendar.getInstance();
        calEnd.setTime(now);
        calEnd.add(Calendar.MINUTE, 90); // Default durasi 90 menit ke depan

        view.getJdTanggalMulai().setDate(now);
        view.getJdTanggalBerakhir().setDate(calEnd.getTime());
        view.getSpinWaktuUjian().setValue(now);
        view.getSpinWaktuBerakhir().setValue(calEnd.getTime());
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

    private void resetOutlineForm() {
        view.getCbxPaketUjian().putClientProperty("JComponent.outline", null);
        view.getCbxMapelUjian().putClientProperty("JComponent.outline", null);
        view.getCbxCaraInputUjian().putClientProperty("JComponent.outline", null);
        view.getJdTanggalMulai().putClientProperty("JComponent.outline", null);
        view.getJdTanggalBerakhir().putClientProperty("JComponent.outline", null);
    }

    private void initUjianEvents() {
        view.getCbxPaketUjian().setModel(new DefaultComboBoxModel<>(DataAkademik.PAKET));

        view.getCbxPaketUjian().addActionListener(e -> {
            if (view.getCbxPaketUjian().getSelectedItem() == null) return;
            String paketTerpilih = view.getCbxPaketUjian().getSelectedItem().toString().trim();
            view.getCbxMapelUjian().setModel(new DefaultComboBoxModel<>(new String[]{"-- Memuat --"}));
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
                view.getCbxMapelUjian().setModel(new DefaultComboBoxModel<>(new String[]{"Tidak ada mapel"}));
            } else {
                view.getCbxMapelUjian().setModel(new DefaultComboBoxModel<>(listPilihan.toArray(new String[0])));
            }
        });

        view.getCbxCaraInputUjian().addActionListener(e -> aturKondisiFormUjianDinamis());
        view.getBtnSetupManualUjian().addActionListener(e -> bukaModalInputManual());
        view.getBtnRilisUjian().addActionListener(e -> prosesRilisUjianBaru());
        view.getBtnUts().addActionListener(e -> refreshTabelUjian());
        view.getBtnUas().addActionListener(e -> refreshTabelUjian());

        view.getTableUjian().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = view.getTableUjian().getSelectedRow();
                    if (row != -1) {
                        String mapel = view.getTableUjian().getValueAt(row, 0).toString();
                        String paket = view.getTableUjian().getValueAt(row, 1).toString();
                        String tipe = view.getBtnUts().isSelected() ? "UTS" : "UAS";

                        UjianModel ujianDipilih = null;
                        for (UjianModel u : UjianDAO.getAll()) {
                            if (u.getMapel().equals(mapel)
                                    && u.getPaket().equals(paket)
                                    && u.getTipe().equals(tipe)) {
                                ujianDipilih = u;
                                break;
                            }
                        }

                        if (ujianDipilih != null) {
                            KoreksiEssayModal modal = new KoreksiEssayModal(view, true, ujianDipilih);
                            modal.setVisible(true);
                        } else {
                            JOptionPane.showMessageDialog(view, "Data ujian tidak ditemukan!");
                        }
                    }
                }
            }
        });

        // Trigger load mapel awal
        if (view.getCbxPaketUjian().getItemCount() > 0) {
            view.getCbxPaketUjian().setSelectedIndex(0);
        }
    }

    private void aturKondisiFormUjianDinamis() {
        String metode = (String) view.getCbxCaraInputUjian().getSelectedItem();

        view.getTxtNamaFileUjian().setVisible(false);
        view.getBtnBrowseUjian().setVisible(false);
        view.getBtnSetupManualUjian().setVisible(true);

        // Jika ganti tipe soal (misal PG -> Essay), bersihkan tampungan lama agar tidak campur
        if (metode != null && !metode.equals(tipeSoalTerakhir)) {
            if (!listTampunganManualMassal.isEmpty()) {
                listTampunganManualMassal.clear();
            }
            tipeSoalTerakhir = metode;
        }

        if (metode != null && !metode.contains("--")) {
            view.getBtnSetupManualUjian().setText("⚙️ Setup Soal (" + listTampunganManualMassal.size() + " Soal)");
        } else {
            view.getBtnSetupManualUjian().setText("⚙️ Setup Soal & Kunci Manual");
        }
    }

    private void bukaModalInputManual() {
        String tipeSoal = (String) view.getCbxCaraInputUjian().getSelectedItem();

        if (tipeSoal == null || tipeSoal.contains("--")) {
            view.getCbxCaraInputUjian().putClientProperty("JComponent.outline", "error");
            JOptionPane.showMessageDialog(view, "Pilih tipe soal ujian terlebih dahulu!", "Validasi Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        view.getCbxCaraInputUjian().putClientProperty("JComponent.outline", null);

        InputSoalManualModal modal = new InputSoalManualModal(view, true, tipeSoal);
        view.getBtnSetupManualUjian().setText("⚙️ Setup Soal (" + listTampunganManualMassal.size() + " Soal)");

        if (tipeSoal.equals("Campuran (PG + Essay)")) {
            JOptionPane.showMessageDialog(modal,
                "💡 MODE CAMPURAN\n\n" +
                "• Untuk soal PG: isi semua pilihan A-D + kunci\n" +
                "• Untuk soal Essay: KOSONGKAN semua pilihan A-D\n\n" +
                "Sistem akan otomatis mendeteksi tipe soal.",
                "Info Campuran", JOptionPane.INFORMATION_MESSAGE);
        }

        java.util.function.Consumer<Integer> resetForm = (nomor) -> {
            modal.getTxtSoalManual().setText("");
            modal.getTxtPilA().setText("");
            modal.getTxtPilB().setText("");
            modal.getTxtPilC().setText("");
            modal.getTxtPilD().setText("");

            if (tipeSoal.equals("Essay")) {
                modal.getTxtPilA().setVisible(false);
                modal.getTxtPilB().setVisible(false);
                modal.getTxtPilC().setVisible(false);
                modal.getTxtPilD().setVisible(false);
                if (modal.getLblKunci() != null) modal.getLblKunci().setVisible(false);
                if (modal.getCmbKunci() != null) modal.getCmbKunci().setVisible(false);
            } else {
                modal.getTxtPilA().setVisible(true);
                modal.getTxtPilB().setVisible(true);
                modal.getTxtPilC().setVisible(true);
                modal.getTxtPilD().setVisible(true);
                if (modal.getLblKunci() != null) modal.getLblKunci().setVisible(true);
                if (modal.getCmbKunci() != null) modal.getCmbKunci().setVisible(true);
            }

            modal.getBtnSimpanManual().setText("💾 Simpan Soal Nomor " + nomor);
        };

        resetForm.accept(listTampunganManualMassal.size() + 1);

        modal.getBtnSimpanManual().addActionListener(e -> {
            String soal = modal.getTxtSoalManual().getText().trim();
            if (soal.isEmpty()) {
                JOptionPane.showMessageDialog(modal, "Pertanyaan soal tidak boleh kosong!", "Validasi Error", JOptionPane.WARNING_MESSAGE);
                modal.getTxtSoalManual().requestFocus();
                return;
            }
            if (soal.length() < 5) {
                JOptionPane.showMessageDialog(modal, "Pertanyaan soal terlalu singkat (minimal 5 karakter)!", "Validasi Error", JOptionPane.WARNING_MESSAGE);
                modal.getTxtSoalManual().requestFocus();
                return;
            }

            // Cek duplikat teks soal di ujian yang sama
            for (String[] item : listTampunganManualMassal) {
                if (item[0].equalsIgnoreCase(soal)) {
                    JOptionPane.showMessageDialog(modal, "Soal ini sudah pernah dimasukkan sebelumnya!", "Soal Duplikat", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            }

            if (tipeSoal.equals("PG (Pilihan Ganda)")) {
                String errorPG = validasiInputPG(modal);
                if (errorPG != null) {
                    JOptionPane.showMessageDialog(modal, errorPG, "Validasi PG Gagal", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                String pilihanA = modal.getTxtPilA().getText().trim();
                String pilihanB = modal.getTxtPilB().getText().trim();
                String pilihanC = modal.getTxtPilC().getText().trim();
                String pilihanD = modal.getTxtPilD().getText().trim();
                String kunci = modal.getCmbKunci().getSelectedItem().toString().trim().toUpperCase();

                listTampunganManualMassal.add(new String[]{
                    soal, "A. " + pilihanA, "B. " + pilihanB,
                    "C. " + pilihanC, "D. " + pilihanD, kunci
                });
            } else if (tipeSoal.equals("Essay")) {
                listTampunganManualMassal.add(new String[]{soal});
            } else {
                String pilihanA = modal.getTxtPilA().getText().trim();
                String pilihanB = modal.getTxtPilB().getText().trim();
                String pilihanC = modal.getTxtPilC().getText().trim();
                String pilihanD = modal.getTxtPilD().getText().trim();

                boolean semuaPilihanKosong = pilihanA.isEmpty() && pilihanB.isEmpty()
                                          && pilihanC.isEmpty() && pilihanD.isEmpty();

                if (semuaPilihanKosong) {
                    listTampunganManualMassal.add(new String[]{soal});
                } else {
                    String errorPG = validasiInputPG(modal);
                    if (errorPG != null) {
                        JOptionPane.showMessageDialog(modal,
                            errorPG + "\n\n(Atau kosongkan semua pilihan A-D jika ingin menyimpan sebagai soal Essay)",
                            "Validasi Campuran Gagal", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    String kunci = modal.getCmbKunci().getSelectedItem().toString().trim().toUpperCase();
                    listTampunganManualMassal.add(new String[]{
                        soal, "A. " + pilihanA, "B. " + pilihanB,
                        "C. " + pilihanC, "D. " + pilihanD, kunci
                    });
                }
            }

            view.getBtnSetupManualUjian().setText("⚙️ Setup Soal (" + listTampunganManualMassal.size() + " Soal)");
            int lanjut = JOptionPane.showConfirmDialog(modal,
                    "Soal nomor " + listTampunganManualMassal.size() + " tersimpan! Tambah soal berikutnya?",
                    "Lanjut?", JOptionPane.YES_NO_OPTION);

            if (lanjut == JOptionPane.YES_OPTION) {
                resetForm.accept(listTampunganManualMassal.size() + 1);
            } else {
                view.getBtnSetupManualUjian().setText("⚙️ Edit Setup (" + listTampunganManualMassal.size() + " Soal)");
                modal.dispose();
            }
        });
        modal.setVisible(true);
    }

    /** Validasi pilihan ganda A-D tidak kosong, tidak kembar, dan kunci valid */
    private String validasiInputPG(InputSoalManualModal modal) {
        String a = modal.getTxtPilA().getText().trim();
        String b = modal.getTxtPilB().getText().trim();
        String c = modal.getTxtPilC().getText().trim();
        String d = modal.getTxtPilD().getText().trim();

        if (a.isEmpty() || b.isEmpty() || c.isEmpty() || d.isEmpty()) {
            return "Semua pilihan jawaban (A, B, C, dan D) wajib diisi!";
        }

        Set<String> unik = new HashSet<>();
        unik.add(a.toLowerCase());
        unik.add(b.toLowerCase());
        unik.add(c.toLowerCase());
        unik.add(d.toLowerCase());
        if (unik.size() < 4) {
            return "Pilihan jawaban A, B, C, dan D tidak boleh ada yang sama persis!";
        }

        Object kunciObj = modal.getCmbKunci().getSelectedItem();
        if (kunciObj == null || !kunciObj.toString().trim().toUpperCase().matches("^[ABCD]$")) {
            return "Pilih kunci jawaban yang valid (A, B, C, atau D)!";
        }
        return null;
    }

    private void prosesRilisUjianBaru() {
        resetOutlineForm();

        String paket = view.getCbxPaketUjian().getSelectedItem() != null
                ? view.getCbxPaketUjian().getSelectedItem().toString().trim() : "";
        String mapel = view.getCbxMapelUjian().getSelectedItem() != null
                ? view.getCbxMapelUjian().getSelectedItem().toString().trim() : "";
        String tipeSoal = (String) view.getCbxCaraInputUjian().getSelectedItem();
        String tipeUjian = view.getBtnUts().isSelected() ? "UTS" : "UAS";

        // 1. Validasi Paket & Mapel
        if (paket.isEmpty() || paket.startsWith("--")) {
            view.getCbxPaketUjian().putClientProperty("JComponent.outline", "error");
            JOptionPane.showMessageDialog(view, "Pilih Tingkat Paket terlebih dahulu!", "Validasi Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (mapel.isEmpty() || mapel.startsWith("--") || mapel.equals("Tidak ada mapel")) {
            view.getCbxMapelUjian().putClientProperty("JComponent.outline", "error");
            JOptionPane.showMessageDialog(view, "Mata pelajaran tidak valid atau Anda tidak mengampu mapel pada " + paket + "!", "Validasi Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 2. Validasi Tipe Soal & Daftar Soal
        if (tipeSoal == null || tipeSoal.contains("--")) {
            view.getCbxCaraInputUjian().putClientProperty("JComponent.outline", "error");
            JOptionPane.showMessageDialog(view, "Pilih tipe soal ujian terlebih dahulu!", "Validasi Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (listTampunganManualMassal.isEmpty()) {
            JOptionPane.showMessageDialog(view, "Belum ada soal yang dibuat! Klik 'Setup Soal' terlebih dahulu.", "Soal Kosong", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 3. Validasi Tanggal & Jam Mulai
        Date tglMulai = view.getJdTanggalMulai().getDate();
        Date jamMulai = (Date) view.getSpinWaktuUjian().getValue();
        if (tglMulai == null || jamMulai == null) {
            view.getJdTanggalMulai().putClientProperty("JComponent.outline", "error");
            JOptionPane.showMessageDialog(view, "Pilih tanggal dan jam mulai ujian!", "Validasi Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Calendar calMulai = Calendar.getInstance();
        calMulai.setTime(tglMulai);
        Calendar calJamMulai = Calendar.getInstance();
        calJamMulai.setTime(jamMulai);
        calMulai.set(Calendar.HOUR_OF_DAY, calJamMulai.get(Calendar.HOUR_OF_DAY));
        calMulai.set(Calendar.MINUTE, calJamMulai.get(Calendar.MINUTE));
        calMulai.set(Calendar.SECOND, 0);
        calMulai.set(Calendar.MILLISECOND, 0);
        Date waktuMulai = calMulai.getTime();

        // 4. Validasi Tanggal & Jam Berakhir
        Date tglBerakhir = view.getJdTanggalBerakhir().getDate();
        Date jamBerakhir = (Date) view.getSpinWaktuBerakhir().getValue();
        if (tglBerakhir == null || jamBerakhir == null) {
            view.getJdTanggalBerakhir().putClientProperty("JComponent.outline", "error");
            JOptionPane.showMessageDialog(view, "Pilih tanggal dan jam berakhir ujian!", "Validasi Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Calendar calBerakhir = Calendar.getInstance();
        calBerakhir.setTime(tglBerakhir);
        Calendar calJamBerakhir = Calendar.getInstance();
        calJamBerakhir.setTime(jamBerakhir);
        calBerakhir.set(Calendar.HOUR_OF_DAY, calJamBerakhir.get(Calendar.HOUR_OF_DAY));
        calBerakhir.set(Calendar.MINUTE, calJamBerakhir.get(Calendar.MINUTE));
        calBerakhir.set(Calendar.SECOND, 0);
        calBerakhir.set(Calendar.MILLISECOND, 0);
        Date waktuTutup = calBerakhir.getTime();

        if (!waktuTutup.after(new Date())) {
            view.getJdTanggalBerakhir().putClientProperty("JComponent.outline", "error");
            JOptionPane.showMessageDialog(view,
                "Waktu berakhir ujian tidak boleh sudah lewat dari waktu sekarang!",
                "Waktu Tidak Valid", JOptionPane.WARNING_MESSAGE);
            return;
        }

        long selisihMs = waktuTutup.getTime() - waktuMulai.getTime();
        long selisihMenit = selisihMs / (1000 * 60);

        if (selisihMenit < 5) {
            view.getJdTanggalBerakhir().putClientProperty("JComponent.outline", "error");
            JOptionPane.showMessageDialog(view,
                "⚠️ Waktu berakhir harus minimal 5 menit setelah waktu mulai!\n\n" +
                "Mulai: " + new SimpleDateFormat("dd-MM-yyyy HH:mm").format(waktuMulai) + "\n" +
                "Berakhir: " + new SimpleDateFormat("dd-MM-yyyy HH:mm").format(waktuTutup),
                "Durasi Tidak Valid", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String durasi = selisihMenit + " Menit";

        // 5. Validasi Arsip & Timpa Ujian Lama
        UjianModel ujianLama = null;
        for (UjianModel u : UjianDAO.getAll()) {
            if (u.getPaket().equals(paket)
                    && u.getMapel().equals(mapel)
                    && u.getTipe().equals(tipeUjian)) {
                ujianLama = u;
                break;
            }
        }

        if (ujianLama != null) {
            int pilihan = JOptionPane.showConfirmDialog(view,
                "⚠️ UJIAN SUDAH ADA!\n\n" +
                "Ujian " + tipeUjian + " untuk " + mapel + " (" + paket + ") sudah pernah dirilis.\n\n" +
                "Jika Anda melanjutkan, soal dan NILAI SISWA pada ujian lama akan DIHAPUS dan diganti dengan yang baru.\n\n" +
                "Apakah Anda yakin ingin mengganti ujian ini?",
                "Konfirmasi Ganti Ujian",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

            if (pilihan == JOptionPane.YES_OPTION) {
                UjianDAO.delete(ujianLama.getIdUjian());
            } else {
                return;
            }
        }

        int konfirmasi = JOptionPane.showConfirmDialog(view,
            "Rilis ujian baru?\n\n" +
            "Paket: " + paket + "\n" +
            "Mapel: " + mapel + "\n" +
            "Tipe: " + tipeUjian + "\n" +
            "Jumlah Soal: " + listTampunganManualMassal.size() + "\n" +
            "Mulai: " + new SimpleDateFormat("dd-MM-yyyy HH:mm").format(waktuMulai) + "\n" +
            "Berakhir: " + new SimpleDateFormat("dd-MM-yyyy HH:mm").format(waktuTutup) + "\n" +
            "Durasi: " + durasi + " (otomatis)",
            "Konfirmasi", JOptionPane.YES_NO_OPTION);

        if (konfirmasi != JOptionPane.YES_OPTION) return;

        UjianModel ujian = new UjianModel(
            paket, mapel, waktuMulai, waktuTutup, durasi,
            "Tersedia", tipeUjian, new ArrayList<>(listTampunganManualMassal)
        );

        UjianDAO.insert(ujian);

        listTampunganManualMassal.clear();
        tipeSoalTerakhir = "";
        view.getBtnSetupManualUjian().setText("⚙️ Setup Soal & Kunci Manual");
        view.getCbxCaraInputUjian().setSelectedIndex(0);

        refreshTabelUjian();
        JOptionPane.showMessageDialog(view, "✅ Ujian " + tipeUjian + " berhasil dirilis untuk " + mapel + " (" + paket + ")!\nDurasi: " + durasi);
    }

    public void refreshTabelUjian() {
        DefaultTableModel model = (DefaultTableModel) view.getTableUjian().getModel();
        model.setRowCount(0);

        List<String> mapelGuruList = getDaftarMapelGuru(SesiLogin.USERNAME_AKTIF);
        String filterTipe = view.getBtnUts().isSelected() ? "UTS" : "UAS";
        Date sekarang = new Date();

        for (UjianModel uj : UjianDAO.getAll()) {
            boolean cocokMapel = false;
            for (String mGuru : mapelGuruList) {
                if (mGuru.equalsIgnoreCase(uj.getMapel()) || mGuru.contains(uj.getMapel())) {
                    cocokMapel = true;
                    break;
                }
            }
            boolean cocokTipe = uj.getTipe().equalsIgnoreCase(filterTipe);

            if (cocokMapel && cocokTipe) {
                String statusTampil = uj.getStatus();
                if ("Selesai".equals(uj.getStatus()) || (uj.getTanggalTutup() != null && sekarang.after(uj.getTanggalTutup()))) {
                    statusTampil = "⏰ Ditutup";
                }

                model.addRow(new Object[]{
                    uj.getMapel(), uj.getPaket(), uj.getTanggalWaktuStr(),
                    uj.getDurasi(), statusTampil
                });
            }
        }

        view.getTableUjian().setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(javax.swing.JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                java.awt.Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                Object statusObj = table.getValueAt(row, 4);

                if (statusObj != null && statusObj.toString().contains("Ditutup")) {
                    if (!isSelected) {
                        c.setForeground(java.awt.Color.RED);
                        c.setFont(c.getFont().deriveFont(java.awt.Font.BOLD));
                    }
                } else if (!isSelected) {
                    c.setForeground(java.awt.Color.BLACK);
                    c.setFont(c.getFont().deriveFont(java.awt.Font.PLAIN));
                }
                return c;
            }
        });
    }
}