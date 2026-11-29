package controller;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import dao.ModulDAO;
import dao.UserDAO;
import dao.MapelDAO;
import model.ModulModel;
import model.SesiLogin;
import view.DashboardGuruView;
import view.ModalEditModul;

public class ModulGuruController {

    private DashboardGuruView view;

    public ModulGuruController(DashboardGuruView view) {
        this.view = view;
        aturKondisiFormDinamis();
        refreshTabelMateriGuru();
        initControllerEvents();
    }

    private void initControllerEvents() {
        view.getCbxTipeMateri().addActionListener(e -> aturKondisiFormDinamis());

        view.getCbxPaketMateri().addActionListener(e -> {
            String paketTerpilih = (String) view.getCbxPaketMateri().getSelectedItem();
            view.getCbxMapelGuru().setModel(new DefaultComboBoxModel<>(new String[]{"-- Memuat --"}));

            if (paketTerpilih == null || paketTerpilih.equals("-- Pilih Paket --")) {
                view.getCbxMapelGuru().setModel(new DefaultComboBoxModel<>(new String[]{"-- Pilih Paket Dulu --"}));
                return;
            }

            List<String> mapelGuruList = getDaftarMapelGuru(SesiLogin.USERNAME_AKTIF);
            String[] daftarMaster = MapelDAO.getMapelByPaket(paketTerpilih);

            List<String> listPilihan = new ArrayList<>();
            for (String mapelMaster : daftarMaster) {
                for (String mGuru : mapelGuruList) {
                    if (mGuru.equalsIgnoreCase(mapelMaster) || mGuru.contains(mapelMaster) || mapelMaster.contains(mGuru)) {
                        if (!listPilihan.contains(mapelMaster)) {
                            listPilihan.add(mapelMaster);
                        }
                    }
                }
            }

            if (listPilihan.isEmpty()) {
                view.getCbxMapelGuru().setModel(new DefaultComboBoxModel<>(new String[]{"Tidak ada mapel"}));
            } else {
                view.getCbxMapelGuru().setModel(new DefaultComboBoxModel<>(listPilihan.toArray(new String[0])));
            }
        });

        view.getBtnRilisMateri().addActionListener(e -> prosesRilisMateriBaru());
        view.getBtnBrowseMateri().addActionListener(e -> prosesBrowseFileLaptop());

        // Listener seleksi tabel — aktifkan/nonaktifkan tombol
        view.getTableMateriGuru().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = view.getTableMateriGuru().getSelectedRow();
                boolean adaBarisTerpilih = (row != -1);
                view.getBtnEdit().setEnabled(adaBarisTerpilih);
                view.getBtnHapus().setEnabled(adaBarisTerpilih);
            }
        });

        view.getBtnEdit().addActionListener(e -> editModulTerpilih());
        view.getBtnHapus().addActionListener(e -> hapusModulTerpilih());

        view.getTableMateriGuru().addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    editModulTerpilih();
                }
            }
        });
    }

    /** Helper: ambil SEMUA mapel yang diajar Guru dari DB (mendukung multi-mapel) */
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

    private void aturKondisiFormDinamis() {
        String tipeTerpilih = (String) view.getCbxTipeMateri().getSelectedItem();

        if (tipeTerpilih == null || tipeTerpilih.equals("-- Pilih Tipe --")) {
            view.getBtnBrowseMateri().setEnabled(false);
            view.getTxtNamaFileMateri().setEnabled(false);
            view.getTxtLinkMateri().setEnabled(false);
            view.getTxtNamaFileMateri().setText("");
            view.getTxtLinkMateri().setText("");
        } else if (tipeTerpilih.equals("File Dokumen (PDF/Word)")) {
            view.getBtnBrowseMateri().setEnabled(true);
            view.getTxtNamaFileMateri().setEnabled(true);
            view.getTxtLinkMateri().setEnabled(false);
            view.getTxtLinkMateri().setText("");
        } else if (tipeTerpilih.equals("Link Video (YouTube/Drive)")) {
            view.getBtnBrowseMateri().setEnabled(false);
            view.getTxtNamaFileMateri().setEnabled(false);
            view.getTxtLinkMateri().setEnabled(true);
            view.getTxtNamaFileMateri().setText("");
        }
    }

    private void resetOutlineForm() {
        view.getCbxPaketMateri().putClientProperty("JComponent.outline", null);
        view.getCbxMapelGuru().putClientProperty("JComponent.outline", null);
        view.getTxtJudulMateri().putClientProperty("JComponent.outline", null);
        view.getCbxTipeMateri().putClientProperty("JComponent.outline", null);
        view.getTxtNamaFileMateri().putClientProperty("JComponent.outline", null);
        view.getTxtLinkMateri().putClientProperty("JComponent.outline", null);
    }

    // Memvalidasi input form materi baru (file/link) lalu menyimpannya ke database
    private void prosesRilisMateriBaru() {
        resetOutlineForm();

        String paket = (String) view.getCbxPaketMateri().getSelectedItem();
        String mapel = (String) view.getCbxMapelGuru().getSelectedItem();
        String judul = view.getTxtJudulMateri().getText().trim();
        String tipe = (String) view.getCbxTipeMateri().getSelectedItem();
        String lokasiBerkas = "";

        // 1. Validasi Tingkat Paket
        if (paket == null || paket.equals("-- Pilih Paket --")) {
            view.getCbxPaketMateri().putClientProperty("JComponent.outline", "error");
            view.getCbxPaketMateri().requestFocus();
            JOptionPane.showMessageDialog(view, "Silakan pilih Tingkat Paket terlebih dahulu!", "Validasi Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 2. Validasi Mata Pelajaran
        if (mapel == null || mapel.startsWith("--") || mapel.equals("Tidak ada mapel")) {
            view.getCbxMapelGuru().putClientProperty("JComponent.outline", "error");
            view.getCbxMapelGuru().requestFocus();
            JOptionPane.showMessageDialog(view, "Mata pelajaran tidak valid atau Anda tidak mengampu mapel pada " + paket + "!", "Validasi Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 3. Validasi Judul Bab / Materi
        if (judul.isEmpty()) {
            view.getTxtJudulMateri().putClientProperty("JComponent.outline", "error");
            view.getTxtJudulMateri().requestFocus();
            JOptionPane.showMessageDialog(view, "Judul Bab / Materi tidak boleh kosong!", "Validasi Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (judul.length() < 4) {
            view.getTxtJudulMateri().putClientProperty("JComponent.outline", "error");
            view.getTxtJudulMateri().requestFocus();
            JOptionPane.showMessageDialog(view, "Judul Bab / Materi terlalu singkat (minimal 4 karakter)!", "Validasi Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Cek duplikat judul modul di paket & mapel yang sama
        for (ModulModel m : ModulDAO.getByPaket(paket)) {
            if (m.getMapel().equalsIgnoreCase(mapel) && m.getNamaModul().equalsIgnoreCase(judul)) {
                view.getTxtJudulMateri().putClientProperty("JComponent.outline", "error");
                view.getTxtJudulMateri().requestFocus();
                JOptionPane.showMessageDialog(view, "Modul dengan judul '" + judul + "' sudah ada pada mapel " + mapel + " (" + paket + ")!", "Judul Duplikat", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        // 4. Validasi Tipe Sumber Konten
        if (tipe == null || tipe.equals("-- Pilih Tipe --")) {
            view.getCbxTipeMateri().putClientProperty("JComponent.outline", "error");
            view.getCbxTipeMateri().requestFocus();
            JOptionPane.showMessageDialog(view, "Silakan pilih Tipe Sumber Konten terlebih dahulu!", "Validasi Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 5. Validasi File Dokumen atau Link Video
        if (tipe.equals("File Dokumen (PDF/Word)")) {
            lokasiBerkas = view.getTxtNamaFileMateri().getText().trim();
            if (lokasiBerkas.isEmpty()) {
                view.getTxtNamaFileMateri().putClientProperty("JComponent.outline", "error");
                JOptionPane.showMessageDialog(view, "Silakan klik 'Cari File...' untuk memilih dokumen PDF/Word terlebih dahulu!", "File Belum Dipilih", JOptionPane.WARNING_MESSAGE);
                return;
            }
            File fileCek = new File(lokasiBerkas);
            if (!fileCek.exists() || !fileCek.isFile()) {
                view.getTxtNamaFileMateri().putClientProperty("JComponent.outline", "error");
                JOptionPane.showMessageDialog(view, "File tidak ditemukan di laptop! Silakan pilih ulang file yang valid.", "File Tidak Ditemukan", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (fileCek.length() == 0) {
                view.getTxtNamaFileMateri().putClientProperty("JComponent.outline", "error");
                JOptionPane.showMessageDialog(view, "File dokumen kosong (0 KB)! Pilih file lain yang berisi materi.", "File Kosong", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String namaLower = fileCek.getName().toLowerCase();
            if (!(namaLower.endsWith(".pdf") || namaLower.endsWith(".doc") || namaLower.endsWith(".docx") || namaLower.endsWith(".ppt") || namaLower.endsWith(".pptx"))) {
                view.getTxtNamaFileMateri().putClientProperty("JComponent.outline", "error");
                JOptionPane.showMessageDialog(view, "Format file tidak didukung! Gunakan file PDF, Word (.doc/.docx), atau PowerPoint (.ppt/.pptx).", "Format Salah", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } else {
            lokasiBerkas = view.getTxtLinkMateri().getText().trim();
            if (lokasiBerkas.isEmpty()) {
                view.getTxtLinkMateri().putClientProperty("JComponent.outline", "error");
                view.getTxtLinkMateri().requestFocus();
                JOptionPane.showMessageDialog(view, "Silakan masukkan URL Link Video (YouTube / Google Drive)!", "Link Kosong", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!lokasiBerkas.matches("^(https?://)([\\w.-]+)(:[0-9]+)?(/.*)?$")) {
                view.getTxtLinkMateri().putClientProperty("JComponent.outline", "error");
                view.getTxtLinkMateri().requestFocus();
                JOptionPane.showMessageDialog(view, "Format URL tidak valid! Link harus diawali dengan http:// atau https://", "Link Tidak Valid", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        SimpleDateFormat formatHariMewah = new SimpleDateFormat("EEEE, dd MMMM yyyy", new Locale("id", "ID"));
        String tanggalOtomatis = formatHariMewah.format(new Date());

        ModulModel materiBaru = new ModulModel(paket, mapel, judul, "Modul materi baru dirilis oleh Guru.", lokasiBerkas, tipe, tanggalOtomatis);
        ModulDAO.insert(materiBaru);

        view.getTxtJudulMateri().setText("");
        view.getCbxTipeMateri().setSelectedIndex(0);
        view.getCbxPaketMateri().setSelectedIndex(0);
        aturKondisiFormDinamis();

        refreshTabelMateriGuru();
        JOptionPane.showMessageDialog(view, "✅ Modul '" + judul + " [" + paket + "]' berhasil dirilis!", "Sukses Merilis", JOptionPane.INFORMATION_MESSAGE);
    }

    private void prosesBrowseFileLaptop() {
        JFileChooser pencariFile = new JFileChooser();
        pencariFile.setDialogTitle("Pilih Dokumen Materi (PDF / Word / PPT)");
        pencariFile.setAcceptAllFileFilterUsed(false);
        pencariFile.addChoosableFileFilter(new FileNameExtensionFilter(
                "Dokumen Materi (*.pdf, *.doc, *.docx, *.ppt, *.pptx)",
                "pdf", "doc", "docx", "ppt", "pptx"
        ));

        int hasilPilihan = pencariFile.showOpenDialog(view);
        if (hasilPilihan == JFileChooser.APPROVE_OPTION) {
            File fileTerpilih = pencariFile.getSelectedFile();
            view.getTxtNamaFileMateri().setText(fileTerpilih.getAbsolutePath());
            view.getTxtNamaFileMateri().putClientProperty("JComponent.outline", null);
        }
    }

    private void refreshTabelMateriGuru() {
        DefaultTableModel tabelModel = (DefaultTableModel) view.getTableMateriGuru().getModel();
        tabelModel.setRowCount(0);

        List<String> mapelGuruList = getDaftarMapelGuru(SesiLogin.USERNAME_AKTIF);

        int nomorBaris = 1;
        for (String paket : new String[]{"Paket B", "Paket C"}) {
            for (ModulModel modul : ModulDAO.getByPaket(paket)) {
                boolean cocokMapel = false;
                for (String mGuru : mapelGuruList) {
                    if (mGuru.equalsIgnoreCase(modul.getMapel()) || mGuru.contains(modul.getMapel())) {
                        cocokMapel = true;
                        break;
                    }
                }
                if (cocokMapel) {
                    tabelModel.addRow(new Object[]{
                        nomorBaris++,
                        modul.getMapel(),
                        modul.getNamaModul(),
                        modul.getPaket(),
                        modul.getTipeSumber(),
                        modul.getTanggalRilis()
                    });
                }
            }
        }

        view.getBtnEdit().setEnabled(false);
        view.getBtnHapus().setEnabled(false);
    }

    private ModulModel getModulTerpilih() {
        int row = view.getTableMateriGuru().getSelectedRow();
        if (row == -1) return null;

        String mapel = view.getTableMateriGuru().getValueAt(row, 1).toString();
        String judul = view.getTableMateriGuru().getValueAt(row, 2).toString();
        String paket = view.getTableMateriGuru().getValueAt(row, 3).toString();

        for (ModulModel m : ModulDAO.getByPaket(paket)) {
            if (m.getNamaModul().equals(judul) && m.getMapel().equals(mapel)) {
                return m;
            }
        }
        return null;
    }

    // Membuka modal edit untuk memperbarui data modul yang dipilih di tabel
    private void editModulTerpilih() {
        ModulModel m = getModulTerpilih();
        if (m == null) {
            JOptionPane.showMessageDialog(view, "Pilih modul di tabel terlebih dahulu!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        ModalEditModul modal = new ModalEditModul(view, true, m);
        modal.setVisible(true);

        if (modal.isSaved()) {
            ModulDAO.update(modal.getModul());
            refreshTabelMateriGuru();
            JOptionPane.showMessageDialog(view, "✅ Modul berhasil diperbarui!");
        }
    }

    // Menghapus modul yang dipilih di tabel setelah konfirmasi pengguna
    private void hapusModulTerpilih() {
        ModulModel m = getModulTerpilih();
        if (m == null) {
            JOptionPane.showMessageDialog(view, "Pilih modul di tabel terlebih dahulu!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(view,
                "Yakin hapus modul '" + m.getNamaModul() + "'?\n\n" +
                "Modul akan hilang dari siswa paket " + m.getPaket() + ".",
                "Konfirmasi Hapus Modul",
                JOptionPane.YES_NO_OPTION);

        if (konfirmasi == JOptionPane.YES_OPTION) {
            ModulDAO.delete(m.getId());
            refreshTabelMateriGuru();
            JOptionPane.showMessageDialog(view, "✅ Modul berhasil dihapus!");
        }
    }
}