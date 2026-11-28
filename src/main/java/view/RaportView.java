package view;

import javax.swing.*;
import java.awt.*;
import javax.swing.table.DefaultTableModel;
import dao.RekapNilaiDAO;
import model.RekapNilaiModel;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.view.JasperViewer;

public class RaportView extends javax.swing.JDialog {

    public RaportView(java.awt.Frame parent, boolean modal, String nisn) {
        super(parent, modal);
        setTitle("Raport Siswa");
        setSize(500, 400);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        // Tabel untuk menampilkan nilai
        String[] kolom = {"Mata Pelajaran", "Nilai", "Predikat"};
        DefaultTableModel modelTabel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(modelTabel);

        // Ambil data dari DB via RekapNilaiDAO
        for (RekapNilaiModel r : RekapNilaiDAO.getAll()) {
            if (r.getNisn() != null && r.getNisn().equalsIgnoreCase(nisn)) {
                double nilai = 0;
                try {
                    nilai = Double.parseDouble(r.getNilaiAkhir());
                } catch (Exception e) { }

                // FIX: Rumus disamain sama yang di Jasper
                String predikat = (nilai >= 90) ? "A" :
                        (nilai >= 80) ? "B" :
                        (nilai >= 70) ? "C" : "D";

                modelTabel.addRow(new Object[]{r.getMapel(), r.getNilaiAkhir(), predikat});
            }
        }

        add(new JLabel("Data Raport Siswa: " + nisn, SwingConstants.CENTER), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // =========================================================
        // PANEL TOMBOL BUAT JASPER & TUTUP
        // =========================================================
        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton btnCetakJasper = new JButton("🖨️ Cetak Rapor Resmi (Jasper)");
        btnCetakJasper.setBackground(new Color(16, 185, 129)); // Hijau
        btnCetakJasper.setForeground(Color.WHITE);
        btnCetakJasper.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnCetakJasper.addActionListener(e -> cetakDenganLoading(nisn));

        JButton btnTutup = new JButton("Tutup");
        btnTutup.addActionListener(e -> dispose());

        panelTombol.add(btnCetakJasper);
        panelTombol.add(btnTutup);

        add(panelTombol, BorderLayout.SOUTH);
    }

    /**
     * Proses cetak Jasper dengan loading overlay Java 2D + SwingWorker.
     */
    private void cetakDenganLoading(String nisn) {
        // cursor tunggu
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        // 1. Tampilkan loading dialog (Java 2D spinner)
        Frame parentFrame = (Frame) SwingUtilities.getWindowAncestor(this);
        LoadingDialog loading = new LoadingDialog(parentFrame, "Menyiapkan rapor...");

        // 2. SwingWorker — proses berat di background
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

        // 3. Tampilkan loading (modal) — eksekusi berhenti di sini sampai dispose()
        loading.setVisible(true);
    }
}