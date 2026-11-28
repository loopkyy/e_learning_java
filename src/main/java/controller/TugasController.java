package controller;

import java.awt.Frame;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import dao.TugasDAO;
import model.TugasModel;
import model.SesiLogin;
import view.DashboardSiswaView;
import view.ModalTugasView;

public class TugasController {
    private DashboardSiswaView view;
    private boolean sedangProses = false;

    public TugasController(DashboardSiswaView view) {
        this.view = view;
        initController();
        tampilkanDataTabel();
    }

    private void initController() {
        // Listener seleksi tabel — aktifkan/nonaktifkan tombol
        view.getTableTugas().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) updateTombolKerjakan();
        });

        // Tombol Kerjakan
        view.getBtnKerjakanTugas().addActionListener(e -> bukaModalTugas());
    }

    /** Update status tombol Kerjakan berdasarkan baris terpilih + deadline */
    private void updateTombolKerjakan() {
        int row = view.getTableTugas().getSelectedRow();
        if (row == -1) {
            view.getBtnKerjakanTugas().setEnabled(false);
            return;
        }

        String status = view.getTableTugas().getValueAt(row, 3).toString();

        // Kalau status EXPIRED atau sudah Selesai → disable
        if (status.contains("EXPIRED") || status.equalsIgnoreCase("Selesai")) {
            view.getBtnKerjakanTugas().setEnabled(false);
            view.getBtnKerjakanTugas().setText(
                status.contains("EXPIRED") ? "⛔ Deadline Lewat" : "✅ Sudah Dikerjakan"
            );
            return;
        }

        // Aktif
        view.getBtnKerjakanTugas().setEnabled(true);
        view.getBtnKerjakanTugas().setText("📝 Kerjakan Tugas");
    }

    /** Buka modal tugas */
    private void bukaModalTugas() {
        if (sedangProses) return;
        sedangProses = true;

        try {
            int row = view.getTableTugas().getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(view, "Pilih tugas di tabel terlebih dahulu!");
                return;
            }

            String judul = view.getTableTugas().getValueAt(row, 1).toString();
            String mapel = view.getTableTugas().getValueAt(row, 0).toString();
            String status = view.getTableTugas().getValueAt(row, 3).toString();

            // Cari tugas
            TugasModel tActive = null;
            for (TugasModel t : TugasDAO.getAll()) {
                if (t.getJudulTugas().equals(judul)
                        && t.getMapel().equals(mapel)
                        && t.getPaket().equalsIgnoreCase(SesiLogin.TINGKAT_AKTIF)) {
                    tActive = t;
                    break;
                }
            }

            if (tActive == null) {
                JOptionPane.showMessageDialog(view, "Tugas tidak ditemukan!");
                return;
            }

            tActive.setNamaSiswa(SesiLogin.NAMA_AKTIF);

            // Validasi ID
            if (tActive.getId() <= 0) {
                JOptionPane.showMessageDialog(view,
                    "⚠️ ID tugas tidak valid.\nSilakan hubungi guru.",
                    "Error ID Tugas", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Validasi deadline
            if (isDeadlineLewat(tActive.getDeadline())) {
                JOptionPane.showMessageDialog(view,
                    "❌ Deadline sudah lewat!\n\n" +
                    "Deadline: " + tActive.getDeadline(),
                    "Deadline Lewat", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Validasi status
            if (status.contains("EXPIRED")) {
                JOptionPane.showMessageDialog(view,
                    "⛔ Tugas sudah melewati deadline!\n\n" +
                    "Deadline: " + tActive.getDeadline(),
                    "Tugas Expired", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (status.equalsIgnoreCase("Selesai")) {
                JOptionPane.showMessageDialog(view,
                    "✅ Anda sudah mengerjakan tugas ini!",
                    "Info", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            // Buka modal
            ModalTugasView modal = new ModalTugasView((Frame) view, true, tActive);
            modal.setVisible(true);

            if (modal.isSelesai()) {
                tampilkanDataTabel();
                JOptionPane.showMessageDialog(view, "✅ Tugas berhasil dikerjakan!");
            }

        } finally {
            sedangProses = false;
        }
    }

    private void tampilkanDataTabel() {
        String[] kolom = {"Mata Pelajaran", "Judul Tugas", "Deadline", "Status"};
        DefaultTableModel model = new DefaultTableModel(kolom, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        SimpleDateFormat sdf = new SimpleDateFormat("EEEE, dd MMMM yyyy · HH:mm 'WIB'", new Locale("id", "ID"));

        for (TugasModel t : TugasDAO.getAll()) {
            if (!t.getPaket().equalsIgnoreCase(SesiLogin.TINGKAT_AKTIF)) continue;

            Object[] jawaban = TugasDAO.getJawabanSiswa(t.getId(), SesiLogin.NAMA_AKTIF);
            String status = (jawaban == null) ? "Belum Selesai" : (String) jawaban[1];

            boolean expired = false;
            try {
                Date deadline = sdf.parse(t.getDeadline());
                expired = new Date().after(deadline);
            } catch (Exception e) { }

            if (expired && "Belum Selesai".equals(status)) {
                status = "⛔ EXPIRED";
            }

            model.addRow(new Object[]{t.getMapel(), t.getJudulTugas(), t.getDeadline(), status});
        }
        view.getTableTugas().setModel(model);

        // Renderer
        view.getTableTugas().setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(javax.swing.JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                java.awt.Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String status = table.getValueAt(row, 3).toString();
                if (status.contains("EXPIRED") && !isSelected) {
                    c.setForeground(java.awt.Color.RED);
                    c.setFont(c.getFont().deriveFont(java.awt.Font.BOLD));
                } else if (isSelected) {
                    c.setForeground(table.getSelectionForeground());
                } else {
                    c.setForeground(java.awt.Color.BLACK);
                }
                return c;
            }
        });

        // Reset tombol
        view.getBtnKerjakanTugas().setEnabled(false);
        view.getBtnKerjakanTugas().setText("📝 Kerjakan Tugas");
    }

    private boolean isDeadlineLewat(String deadlineStr) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("EEEE, dd MMMM yyyy · HH:mm 'WIB'", new Locale("id", "ID"));
            Date deadlineDate = sdf.parse(deadlineStr);
            return new Date().after(deadlineDate);
        } catch (Exception e) {
            return false;
        }
    }
}