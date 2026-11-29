package view;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import javax.swing.table.DefaultTableModel;
import dao.RekapNilaiDAO;
import model.DataAkademik;
import model.RekapNilaiModel;
import model.SesiLogin;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.view.JasperViewer;

public class RaportView extends javax.swing.JDialog {

    public RaportView(java.awt.Frame parent, boolean modal, String nisn) {
        super(parent, modal);
        setTitle("Raport Siswa");
        setSize(580, 420);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(0, 8));

        // -----------------------------------------------------------------
        // Tabel untuk menampilkan nilai
        // -----------------------------------------------------------------
        String[] kolom = {"Mata Pelajaran", "Nilai Akhir", "Predikat", "Keterangan"};
        DefaultTableModel modelTabel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(modelTabel);
        table.setRowHeight(30);

        // -----------------------------------------------------------------
        // Ambil data nilai siswa dari rekap_nilai (cocokkan NISN & Nama)
        // -----------------------------------------------------------------
        String nisnClean = nisn != null ? nisn.trim() : "";
        String namaClean = SesiLogin.NAMA_AKTIF != null ? SesiLogin.NAMA_AKTIF.trim() : "";
        String paketSiswa = SesiLogin.TINGKAT_AKTIF;

        Map<String, RekapNilaiModel> nilaiPerMapel = new HashMap<>();

        for (RekapNilaiModel r : RekapNilaiDAO.getAll()) {
            boolean cocokNisn = r.getNisn() != null && r.getNisn().trim().equalsIgnoreCase(nisnClean);
            boolean cocokNama = !namaClean.isEmpty() && r.getNamaSiswa() != null
                    && r.getNamaSiswa().trim().equalsIgnoreCase(namaClean);

            if (cocokNisn || cocokNama) {
                if (r.getMapel() != null) {
                    nilaiPerMapel.put(r.getMapel().trim().toLowerCase(), r);
                }
                if ((paketSiswa == null || paketSiswa.trim().isEmpty()) && r.getPaket() != null) {
                    paketSiswa = r.getPaket().trim();
                }
                if (nisnClean.isEmpty() && r.getNisn() != null) {
                    nisnClean = r.getNisn().trim();
                }
            }
        }

        // Fallback ambil paket & nisn langsung dari tabel users jika masih kosong
        if (paketSiswa == null || paketSiswa.trim().isEmpty() || nisnClean.isEmpty()) {
            try (Connection conn = config.KoneksiDB.getConnection();
                 PreparedStatement ps = conn.prepareStatement(
                         "SELECT username, paket FROM users WHERE username = ? OR nama = ? LIMIT 1")) {
                ps.setString(1, nisnClean);
                ps.setString(2, namaClean);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        if (nisnClean.isEmpty()) {
                            nisnClean = rs.getString("username");
                        }
                        if (paketSiswa == null || paketSiswa.trim().isEmpty()) {
                            paketSiswa = rs.getString("paket");
                        }
                    }
                }
            } catch (Exception ignored) { }
        }

        // -----------------------------------------------------------------
        // Tampilkan seluruh mata pelajaran wajib sesuai paket siswa
        // -----------------------------------------------------------------
        String[] mapelWajib = DataAkademik.getMapelByPaket(paketSiswa);
        Set<String> sudahTampil = new HashSet<>();

        for (String mapel : mapelWajib) {
            String key = mapel.trim().toLowerCase();
            sudahTampil.add(key);
            RekapNilaiModel r = nilaiPerMapel.get(key);

            if (r != null && r.getNilaiAkhir() != null && !r.getNilaiAkhir().trim().isEmpty()) {
                double nilai = parseNilaiAman(r.getNilaiAkhir());
                String predikat = hitungPredikat(nilai);
                String ket = (nilai >= 75) ? "Tuntas" : "Belum Tuntas";
                modelTabel.addRow(new Object[]{mapel, String.format("%.2f", nilai), predikat, ket});
            } else {
                modelTabel.addRow(new Object[]{mapel, "0.00", "-", "Belum Dinilai"});
            }
        }

        // Tampilkan juga jika ada mapel di rekap_nilai di luar daftar standar
        for (Map.Entry<String, RekapNilaiModel> entry : nilaiPerMapel.entrySet()) {
            if (!sudahTampil.contains(entry.getKey())) {
                RekapNilaiModel r = entry.getValue();
                double nilai = parseNilaiAman(r.getNilaiAkhir());
                String predikat = hitungPredikat(nilai);
                String ket = (nilai >= 75) ? "Tuntas" : "Belum Tuntas";
                modelTabel.addRow(new Object[]{r.getMapel(), String.format("%.2f", nilai), predikat, ket});
            }
        }

        // -----------------------------------------------------------------
        // Susun UI
        // -----------------------------------------------------------------
        final String nisnFinal = nisnClean;
        JLabel lblJudul = new JLabel(
                "Data Raport Siswa: " + (namaClean.isEmpty() ? nisnFinal : namaClean + " (" + nisnFinal + ")"),
                SwingConstants.CENTER
        );
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblJudul.setBorder(BorderFactory.createEmptyBorder(10, 10, 4, 10));

        add(lblJudul, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // ---------------------------------------------------------------
        // Panel tombol (cetak Jasper & tutup)
        // ---------------------------------------------------------------
        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));

        JButton btnCetakJasper = new JButton("🖨️ Cetak Rapor Resmi (Jasper)");
        btnCetakJasper.setBackground(new Color(16, 185, 129));
        btnCetakJasper.setForeground(Color.WHITE);
        btnCetakJasper.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnCetakJasper.addActionListener(e -> cetakDenganLoading(nisnFinal));

        JButton btnTutup = new JButton("Tutup");
        btnTutup.addActionListener(e -> dispose());

        panelTombol.add(btnCetakJasper);
        panelTombol.add(btnTutup);

        add(panelTombol, BorderLayout.SOUTH);
    }

    private double parseNilaiAman(String raw) {
        if (raw == null) return 0.0;
        try {
            return Double.parseDouble(raw.trim().replace(",", "."));
        } catch (Exception e) {
            return 0.0;
        }
    }

    private String hitungPredikat(double nilai) {
        if (nilai >= 90) return "A";
        if (nilai >= 80) return "B";
        if (nilai >= 70) return "C";
        return "D";
    }

    /** ---------------------------------------------------------------
     *  Proses cetak Jasper dengan loading overlay (SwingWorker)
     * --------------------------------------------------------------- */
    private void cetakDenganLoading(String nisn) {
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        // 1. Tampilkan dialog loading
        Frame parentFrame = (Frame) SwingUtilities.getWindowAncestor(this);
        LoadingDialog loading = new LoadingDialog(parentFrame, "Menyiapkan rapor...");

        // 2. SwingWorker – proses berat di background
        SwingWorker<JasperPrint, Void> worker = new SwingWorker<>() {
            @Override
            protected JasperPrint doInBackground() throws Exception {
                return CetakRapor.siapkanRapor(nisn);
            }

            @Override
            protected void done() {
                loading.dispose();
                setCursor(Cursor.getDefaultCursor());
                try {
                    JasperPrint print = get();
                    if (print != null) {
                        JasperViewer.viewReport(print, false);
                    }
                } catch (Exception ex) {
                    Throwable cause = (ex.getCause() != null) ? ex.getCause() : ex;
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(
                            RaportView.this,
                            "Gagal mencetak rapor:\n" + cause.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        };

        worker.execute();

        // 3. Tampilkan loading (modal) sampai selesai
        loading.setVisible(true);
    }
}