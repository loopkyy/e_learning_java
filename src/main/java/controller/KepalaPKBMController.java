package controller;

import view.DashboardKepalaView;
import view.UserModalView;
import view.DetailNilaiModal;
import model.*;
import dao.UserDAO;
import dao.RekapNilaiDAO;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.RowFilter;

public class KepalaPKBMController {

    private DashboardKepalaView view;

    public KepalaPKBMController(DashboardKepalaView view) {
        this.view = view;
        refreshDashboard();
        refreshTabel();
        initController();
    }

    private void initController() {
        setupSearch();
        setupFilter();

        view.getCbxPilihPaket().addActionListener(e -> {
            String paket = (String) view.getCbxPilihPaket().getSelectedItem();
            view.getCbxPilihMapel().removeAllItems();
            if (paket == null || paket.startsWith("--")) return;

            String[] mapelList = DataAkademik.getMapelByPaket(paket);
            for (String m : mapelList) {
                view.getCbxPilihMapel().addItem(m);
            }
        });

        view.getBtnTampilkanRekap().addActionListener(e -> {
            String paket = (String) view.getCbxPilihPaket().getSelectedItem();
            Object mapelObj = view.getCbxPilihMapel().getSelectedItem();
            if (paket == null || paket.startsWith("--") || mapelObj == null || mapelObj.toString().startsWith("--")) {
                JOptionPane.showMessageDialog(view, "Pilih Tingkat Paket dan Mata Pelajaran terlebih dahulu!", "Validasi Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            prosesRekapGlobal(paket, mapelObj.toString());
        });

        view.getBtnTambahUser().addActionListener(e -> bukaModal(null, true));

        // ========== HAPUS USER ==========
        view.getBtnHapus().addActionListener(e -> {
            int tabIndex = view.getJTabbedPaneUser().getSelectedIndex();
            javax.swing.JTable tabelAktif = (tabIndex == 0) ? view.getTableSiswa() : view.getTableGuru();
            int row = tabelAktif.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(view, "Pilih baris data pada tabel terlebih dahulu!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int modelRow = tabelAktif.convertRowIndexToModel(row);

            List<Object[]> daftar = (tabIndex == 0)
                    ? UserDAO.getDaftarSiswa() : UserDAO.getDaftarGuru();
            if (modelRow < 0 || modelRow >= daftar.size()) {
                refreshTabel();
                return;
            }
            Object[] data = daftar.get(modelRow);

            String username = data[0].toString();
            String nama = data[2].toString();
            String role = data[3].toString();
            String paket = data[4].toString();
            String mapel = data[5] == null ? "-" : data[5].toString();

            if (username.equals(SesiLogin.USERNAME_AKTIF)) {
                JOptionPane.showMessageDialog(view, "Tidak dapat menghapus akun yang sedang aktif login!", "Akses Ditolak", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String infoTambahan = role.equals("Guru")
                    ? "\nPaket: " + paket + " | Mapel: " + mapel
                    : "\nNISN: " + username + " | Paket: " + paket;

            int konfirmasi = JOptionPane.showConfirmDialog(
                    view,
                    "Yakin ingin menghapus " + role + " '" + nama + "'?" + infoTambahan,
                    "Konfirmasi Hapus",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
            if (konfirmasi != JOptionPane.YES_OPTION) return;

            DataAkademik.hapusUser(username, role, paket, mapel);

            refreshTabel();
            refreshDashboard();
            JOptionPane.showMessageDialog(view, "✅ Data " + role + " berhasil dihapus!");
        });

        // ========== EDIT USER (KEPALA BOLEH EDIT USERNAME / NISN & PASSWORD TERLIHAT) ==========
        view.getBtnEdit().addActionListener(e -> {
            int tabIndex = view.getJTabbedPaneUser().getSelectedIndex();
            javax.swing.JTable tabelAktif = (tabIndex == 0) ? view.getTableSiswa() : view.getTableGuru();
            int row = tabelAktif.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(view, "Pilih data yang ingin diedit terlebih dahulu!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int modelRow = tabelAktif.convertRowIndexToModel(row);

            List<Object[]> daftar = (tabIndex == 0)
                    ? UserDAO.getDaftarSiswa() : UserDAO.getDaftarGuru();
            if (modelRow < 0 || modelRow >= daftar.size()) {
                refreshTabel();
                return;
            }
            Object[] dataUser = daftar.get(modelRow);

            String usernameLama = dataUser[0].toString();
            String passwordLama = dataUser[1] != null ? dataUser[1].toString() : "";
            String namaLama = dataUser[2].toString();
            String roleLama = dataUser[3].toString();
            String paketLama = dataUser[4].toString();
            String mapelLama = dataUser[5] != null ? dataUser[5].toString() : "-";

            UserModalView modal = new UserModalView(null, true);
            modal.setLocationRelativeTo(view);
            modal.setAlwaysOnTop(true);
            modal.setModeEdit(usernameLama, passwordLama, namaLama, roleLama, paketLama, mapelLama);
            modal.setVisible(true);

            if (modal.isDataSaved()) {
                String errorValidasi = validasiDataModalUser(modal, false, dataUser);
                if (errorValidasi != null) {
                    JOptionPane.showMessageDialog(view, errorValidasi, "Validasi Edit Gagal", JOptionPane.ERROR_MESSAGE);
                    return;
                }

String usernameBaru = modal.getUsername().trim();
            String passwordBaru = modal.getPassword().trim();
            String roleBaru = modal.getRole().trim();
            String paketBaru = formatPaketStandar(modal.getTingkat());
            String mapelBaru = roleBaru.equals("Siswa") ? "-" : modal.getMapel();

            DataAkademik.updateUser(
                usernameLama, usernameBaru, passwordBaru,
                modal.getNama().trim(),
                roleLama, paketLama, mapelLama,
                roleBaru, paketBaru, mapelBaru
            );
                refreshTabel();
                refreshDashboard();
                JOptionPane.showMessageDialog(view, "✅ Data berhasil diperbarui!");
            }
        });

        view.getJTabbedPaneUser().addChangeListener(e -> {
            int tabIndex = view.getJTabbedPaneUser().getSelectedIndex();
            boolean isSiswa = (tabIndex == 0);
            view.getCbxFilter().setVisible(isSiswa);
            if (!isSiswa) {
                TableRowSorter<?> sorter = (TableRowSorter<?>) view.getTableSiswa().getRowSorter();
                if (sorter != null) sorter.setRowFilter(null);
            }
            refreshTabel();
        });

        view.getTableRekapGlobal().addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    int row = view.getTableRekapGlobal().getSelectedRow();
                    if (row != -1) {
                        String nisn = view.getTableRekapGlobal().getValueAt(row, 0).toString();
                        String nama = view.getTableRekapGlobal().getValueAt(row, 1).toString();
                        bukaModalDetail(nisn, nama);
                    }
                }
            }
        });
    }

    /** Validasi menyeluruh input dari UserModalView (Tambah maupun Edit oleh Kepala PKBM) */
    private String validasiDataModalUser(UserModalView modal, boolean isTambah, Object[] dataLama) {
        String usn = modal.getUsername() == null ? "" : modal.getUsername().trim();
        String pass = modal.getPassword() == null ? "" : modal.getPassword();
        String nama = modal.getNama() == null ? "" : modal.getNama().trim();
        String role = modal.getRole() == null ? "" : modal.getRole().trim();
        String tingkat = modal.getTingkat() == null ? "" : modal.getTingkat().trim();
        String mapel = modal.getMapel() == null ? "-" : modal.getMapel().trim();

        String usernameLama = (dataLama != null && dataLama[0] != null) ? dataLama[0].toString() : "";

        // 1. Validasi Username / NISN (NISN wajib tepat 10 digit angka)
        if (usn.isEmpty()) {
            return (role.equals("Siswa") ? "NISN" : "Username") + " tidak boleh kosong!";
        }
        if (usn.contains(" ")) {
            return (role.equals("Siswa") ? "NISN" : "Username") + " tidak boleh mengandung spasi!";
        }
        if (role.equals("Siswa")) {
            if (!usn.matches("^[0-9]+$")) {
                return "NISN Siswa hanya boleh berisi angka!";
            }
            if (usn.length() != 10) {
                return "NISN Siswa wajib tepat 10 digit angka! (Input saat ini: " + usn.length() + " digit)";
            }
        } else {
            if (usn.length() < 4) {
                return "Username Guru minimal 4 karakter!";
            }
        }

        // 2. Validasi Password
        if (pass.isEmpty()) {
            return "Password tidak boleh kosong!";
        }
        if (pass.length() < 4 || pass.contains(" ")) {
            return "Password minimal 4 karakter dan tidak boleh mengandung spasi!";
        }

        // 3. Validasi Nama Lengkap
        if (nama.isEmpty() || nama.length() < 3) {
            return "Nama lengkap wajib diisi (minimal 3 karakter)!";
        }
        if (!nama.matches("^[a-zA-Z\\s.,']+$")) {
            return "Nama lengkap hanya boleh berisi huruf, spasi, titik, koma, atau tanda petik!";
        }

        // 4. Validasi Paket & Mapel
        if (tingkat.isEmpty() || tingkat.startsWith("--")) {
            return "Tingkat Paket (Paket B / Paket C) wajib dipilih!";
        }
        if (role.equals("Guru") && (mapel.isEmpty() || mapel.equals("-") || mapel.startsWith("--"))) {
            return "Mata Pelajaran wajib dipilih untuk role Guru!";
        }

// 5. Cek Duplikasi Username / NISN & Mapel di Database
        boolean usernameBerubah = isTambah || !usn.equalsIgnoreCase(usernameLama);

        for (Object[] u : UserDAO.getAllUsers()) {
            String dbUsn = u[0].toString();
            String dbNama = u[2].toString();
            String dbRole = u[3].toString();
            String dbPaket = u[4].toString();
            String dbMapel = u[5] == null ? "-" : u[5].toString();

            // Cek duplikasi Username / NISN
            if (usernameBerubah && dbUsn.equalsIgnoreCase(usn)) {
                String labelId = role.equals("Siswa") ? "NISN" : "Username";
                return labelId + " '" + usn + "' sudah terdaftar digunakan oleh " + dbRole + " (" + dbNama + ")!";
            }

            // Cek jika mapel pada paket tersebut sudah diampu guru lain
            if (role.equals("Guru") && dbRole.equals("Guru") && dbPaket.equalsIgnoreCase(tingkat)) {
                // Abaikan baris milik user yang sedang diedit
                if (!isTambah && dbUsn.equalsIgnoreCase(usernameLama)) continue;

                for (String mBaru : mapel.split(", ")) {
                    for (String mDb : dbMapel.split(", ")) {
                        if (mBaru.trim().equalsIgnoreCase(mDb.trim())) {
                            return "Mapel '" + mBaru.trim() + "' pada " + tingkat + " sudah diampu oleh " + dbNama + "!";
                        }
                    }
                }
            }
        }
        return null;
    }

    public void refreshTabel() {
        DefaultTableModel modelSiswa = (DefaultTableModel) view.getTableSiswa().getModel();
        modelSiswa.setRowCount(0);
        for (Object[] s : UserDAO.getDaftarSiswa()) {
            if (modelSiswa.getColumnCount() >= 4) {
                modelSiswa.addRow(new Object[]{ s[0], s[1], s[2], s[4] }); // NISN, Password, Nama, Paket
            } else {
                modelSiswa.addRow(new Object[]{ s[0], s[2], s[4] });
            }
        }

        DefaultTableModel modelGuru = (DefaultTableModel) view.getTableGuru().getModel();
        modelGuru.setRowCount(0);
        for (Object[] g : UserDAO.getDaftarGuru()) {
            if (modelGuru.getColumnCount() >= 5) {
                modelGuru.addRow(new Object[]{ g[0], g[1], g[2], g[4], g[5] != null ? g[5] : "-" }); // Username, Password, Nama, Paket, Mapel
            } else {
                modelGuru.addRow(new Object[]{ g[0], g[2], g[4], g[5] != null ? g[5] : "-" });
            }
        }
    }

    private void bukaModal(Integer modelRow, boolean isTambah) {
        UserModalView modal = new UserModalView(null, true);
        modal.setLocationRelativeTo(view);
        modal.setAlwaysOnTop(true);
        int tabIndex = view.getJTabbedPaneUser().getSelectedIndex();
        modal.getCbxRole().setSelectedItem(tabIndex == 0 ? "Siswa" : "Guru");
        modal.setVisible(true);

        if (modal.isDataSaved() && isTambah) {
            String errorValidasi = validasiDataModalUser(modal, true, null);
            if (errorValidasi != null) {
                JOptionPane.showMessageDialog(view, errorValidasi, "Validasi Tambah User Gagal", JOptionPane.ERROR_MESSAGE);
                return;
            }

            DataAkademik.tambahUser(
                modal.getUsername().trim(),
                modal.getPassword(),
                modal.getNama().trim(),
                modal.getRole().trim(),
                formatPaketStandar(modal.getTingkat()),
                modal.getRole().trim().equals("Siswa") ? "-" : modal.getMapel()
            );
            refreshTabel();
            refreshDashboard();
            JOptionPane.showMessageDialog(view, "✅ Akun '" + modal.getNama().trim() + "' berhasil ditambahkan!");
        }
    }

    private void setupSearch() {
        String placeholder = "Cari data...";
        view.getTxtCari().setText(placeholder);
        view.getTxtCari().setForeground(java.awt.Color.GRAY);

        view.getTxtCari().addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                if (view.getTxtCari().getText().equals(placeholder)) {
                    view.getTxtCari().setText("");
                    view.getTxtCari().setForeground(java.awt.Color.BLACK);
                }
            }
            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                if (view.getTxtCari().getText().isEmpty()) {
                    view.getTxtCari().setText(placeholder);
                    view.getTxtCari().setForeground(java.awt.Color.GRAY);
                }
            }
        });

        TableRowSorter<DefaultTableModel> sorterSiswa = new TableRowSorter<>((DefaultTableModel) view.getTableSiswa().getModel());
        TableRowSorter<DefaultTableModel> sorterGuru = new TableRowSorter<>((DefaultTableModel) view.getTableGuru().getModel());
        view.getTableSiswa().setRowSorter(sorterSiswa);
        view.getTableGuru().setRowSorter(sorterGuru);

        view.getTxtCari().addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent e) {
                String text = view.getTxtCari().getText();
                if (text.equals(placeholder) || text.trim().isEmpty()) {
                    sorterSiswa.setRowFilter(null);
                    sorterGuru.setRowFilter(null);
                } else {
                    String safeRegex = "(?i)" + java.util.regex.Pattern.quote(text);
                    sorterSiswa.setRowFilter(RowFilter.regexFilter(safeRegex));
                    sorterGuru.setRowFilter(RowFilter.regexFilter(safeRegex));
                }
            }
        });
    }

    private void setupFilter() {
        view.getCbxFilter().addActionListener(e -> {
            if (view.getCbxFilter().getSelectedItem() == null) return;
            String filter = view.getCbxFilter().getSelectedItem().toString();
            TableRowSorter<?> sorter = (TableRowSorter<?>) view.getTableSiswa().getRowSorter();
            if (sorter == null) return;
           if (filter.equals("Siswa Paket B"))
                sorter.setRowFilter(RowFilter.regexFilter("(?i)Paket B"));
            else if (filter.equals("Siswa Paket C"))
                sorter.setRowFilter(RowFilter.regexFilter("(?i)Paket C"));
            else
                sorter.setRowFilter(null);
        });
    }

    public void refreshDashboard() {
        int b = DataAkademik.getSiswaByPaket("Paket B").length;
        int c = DataAkademik.getSiswaByPaket("Paket C").length;

        int guruHadir = 0;
        int totalGuru = 0;
        try {
            String tglDB = new java.text.SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date());
            int[] rekap = dao.AbsensiDAO.rekapGuru(tglDB);
            guruHadir = rekap[0];

            Set<String> guruUnik = new HashSet<>();
            for (Object[] g : UserDAO.getDaftarGuru()) {
                if (g[0] != null) guruUnik.add(g[0].toString());
            }
            totalGuru = guruUnik.size();
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        double totalNilai = 0;
        int countSiswa = 0;
        for (Object[] siswa : UserDAO.getDaftarSiswa()) {
            String nisn = (String) siswa[0];
            double totalNilaiSiswa = 0;
            int jumlahMapel = 0;
            for (RekapNilaiModel r : RekapNilaiDAO.getAll()) {
                if (r.getNisn().equalsIgnoreCase(nisn)) {
                    try {
                        totalNilaiSiswa += Double.parseDouble(r.getNilaiAkhir());
                        jumlahMapel++;
                    } catch (Exception e) { }
                }
            }
            if (jumlahMapel > 0) {
                totalNilai += (totalNilaiSiswa / jumlahMapel);
                countSiswa++;
            }
        }
        double rataRataPKBM = (countSiswa > 0) ? (totalNilai / countSiswa) : 0;

        view.setStatSiswa(b, c);
        view.setStatGuru(guruHadir, totalGuru);
        view.setStatNilai(rataRataPKBM);
    }

    private String hitungPredikat(double nilai) {
        if (nilai >= 85) return "A";
        if (nilai >= 75) return "B";
        if (nilai >= 65) return "C";
        return "D";
    }

    private void bukaModalDetail(String nisn, String namaSiswa) {
        DetailNilaiModal modal = new DetailNilaiModal(this.view, true);
        modal.setTitle("Detail Nilai: " + namaSiswa);

        DefaultTableModel modelDetail = (DefaultTableModel) modal.getTableDetail().getModel();
        modelDetail.setRowCount(0);

        for (RekapNilaiModel r : RekapNilaiDAO.getAll()) {
            if (r.getNisn().equalsIgnoreCase(nisn)) {
                double nilai = 0;
                try { nilai = Double.parseDouble(r.getNilaiAkhir()); } catch (Exception e) { }
                modelDetail.addRow(new Object[]{ r.getMapel(), r.getNilaiAkhir(), hitungPredikat(nilai) });
            }
        }

        modal.setLocationRelativeTo(view);
        modal.setVisible(true);
    }

    private void prosesRekapGlobal(String paket, String mapel) {
        DefaultTableModel model = (DefaultTableModel) view.getTableRekapGlobal().getModel();
        model.setRowCount(0);

        for (RekapNilaiModel r : RekapNilaiDAO.getAll()) {
            if (r.getPaket().equalsIgnoreCase(paket)
                    && r.getMapel().equalsIgnoreCase(mapel)) {

                double nilai = 0;
                try {
                    nilai = Double.parseDouble(r.getNilaiAkhir());
                } catch (Exception e) { }

                model.addRow(new Object[]{
                    r.getNisn(),
                    r.getNamaSiswa(),
                    r.getNilaiAkhir(),
                    hitungPredikat(nilai)
                });
            }
        }

        if (model.getRowCount() == 0) {
            JOptionPane.showMessageDialog(view,
                "⚠️ Belum ada laporan dari guru untuk paket " + paket + " mapel " + mapel + ".\n\n" +
                "Minta guru kirim laporan dulu lewat menu 'Laporan Akhir'.",
                "Data Kosong", JOptionPane.WARNING_MESSAGE);
        }
    }
    private String formatPaketStandar(String paket) {
        if (paket == null) return "";
        if (paket.equalsIgnoreCase("Paket B")) return "Paket B";
        if (paket.equalsIgnoreCase("Paket C")) return "Paket C";
        return paket.trim();
    }
}