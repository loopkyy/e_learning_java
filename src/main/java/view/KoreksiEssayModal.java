package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.*;
import model.UjianModel;
import model.SesiLogin;
import model.DataAkademik;
import dao.UjianDAO;

public class KoreksiEssayModal extends JDialog {

    private UjianModel ujian;
    private JTable tableSiswa;
    private DefaultTableModel tableModel;
    private JButton btnSimpanSemua;
    private JButton btnTutup;

    // Kolom tabel:
    // 0 = No
    // 1 = NISN
    // 2 = Nama
    // 3 = Nilai PG (readonly)
    // 4 = Jawaban Essay (readonly)
    // 5 = Nilai Essay (editable) ← guru input
    // 6 = Nilai Akhir (readonly, otomatis)
    // 7 = Status

    public KoreksiEssayModal(Frame parent, boolean modal, UjianModel ujian) {
        super(parent, modal);
        this.ujian = ujian;
        setTitle("Koreksi Jawaban Essay - " + ujian.getMapel() + " (" + ujian.getTipe() + ")");
        setSize(1100, 600);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        initComponents();
        loadData();
    }

    private void initComponents() {
        JPanel panelHeader = new JPanel(new BorderLayout());
        panelHeader.setBackground(new Color(30, 58, 138));
        panelHeader.setPreferredSize(new Dimension(1100, 50));

        JLabel lblTitle = new JLabel("📝 KOREKSI JAWABAN ESSAY");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 0));
        panelHeader.add(lblTitle, BorderLayout.WEST);

        JPanel panelInfo = new JPanel(new GridLayout(1, 3, 10, 5));
        panelInfo.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        panelInfo.setBackground(new Color(248, 250, 252));

        panelInfo.add(createInfoPanel("📚 Mata Pelajaran", ujian.getMapel()));
        panelInfo.add(createInfoPanel("📋 Tipe Ujian", ujian.getTipe()));
        panelInfo.add(createInfoPanel("📦 Paket", ujian.getPaket()));

        // ========== KOLOM BARU ==========
        String[] columns = {
            "No", "NISN", "Nama Siswa",
            "Nilai PG",                // readonly
            "Jawaban Essay",           // readonly
            "Nilai Essay (0-100)",     // editable
            "Nilai Akhir",             // readonly (otomatis)
            "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 5;   // ← hanya Nilai Essay yang editable
            }
        };

        tableSiswa = new JTable(tableModel);
        tableSiswa.setRowHeight(60);
        tableSiswa.getColumnModel().getColumn(3).setPreferredWidth(80);   // Nilai PG
        tableSiswa.getColumnModel().getColumn(4).setPreferredWidth(300);  // Jawaban Essay
        tableSiswa.getColumnModel().getColumn(5).setPreferredWidth(100);  // Nilai Essay
        tableSiswa.getColumnModel().getColumn(6).setPreferredWidth(80);   // Nilai Akhir

        // Renderer — warna berbeda untuk kolom readonly
        tableSiswa.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                // Kolom readonly — abu-abu
                if (column == 3 || column == 6) {
                    if (!isSelected) {
                        c.setBackground(new Color(241, 245, 249));
                    }
                }

                if (column == 4 && value != null) {
                    String text = value.toString();
                    if (text.length() > 100) {
                        setText("<html>" + text.substring(0, 100) + "...</html>");
                    }
                }

                if (isSelected) {
                    c.setBackground(table.getSelectionBackground());
                    c.setForeground(table.getSelectionForeground());
                } else {
                    c.setForeground(table.getForeground());
                }
                return c;
            }
        });

        tableSiswa.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = tableSiswa.getSelectedRow();
                    if (row != -1) {
                        String jawaban = (String) tableModel.getValueAt(row, 4);
                        String namaSiswa = (String) tableModel.getValueAt(row, 2);
                        showFullJawaban(jawaban, namaSiswa);
                    }
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(tableSiswa);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Daftar Siswa"));

        // Info bobot
        JLabel lblInfo = new JLabel("💡 Bobot: Nilai PG 40% + Nilai Essay 60% = Nilai Akhir");
        lblInfo.setFont(new Font("SansSerif", Font.ITALIC, 12));
        lblInfo.setForeground(new Color(100, 116, 139));
        lblInfo.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));

        JPanel panelFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        panelFooter.setBackground(new Color(248, 250, 252));
        panelFooter.setPreferredSize(new Dimension(1100, 60));

        btnSimpanSemua = new JButton("💾 Simpan Semua Nilai");
        btnSimpanSemua.setBackground(new Color(34, 197, 94));
        btnSimpanSemua.setForeground(Color.WHITE);
        btnSimpanSemua.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnSimpanSemua.addActionListener(e -> simpanSemuaNilai());

        btnTutup = new JButton("❌ Tutup");
        btnTutup.setBackground(new Color(100, 116, 139));
        btnTutup.setForeground(Color.WHITE);
        btnTutup.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnTutup.addActionListener(e -> dispose());

        panelFooter.add(btnSimpanSemua);
        panelFooter.add(btnTutup);

        JPanel panelTengah = new JPanel(new BorderLayout());
        panelTengah.add(panelInfo, BorderLayout.NORTH);
        panelTengah.add(scrollPane, BorderLayout.CENTER);
        panelTengah.add(lblInfo, BorderLayout.SOUTH);

        add(panelHeader, BorderLayout.NORTH);
        add(panelTengah, BorderLayout.CENTER);
        add(panelFooter, BorderLayout.SOUTH);
    }

    private JPanel createInfoPanel(String label, String value) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(248, 250, 252));
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(203, 213, 225), 1, true),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));

        JLabel lblLabel = new JLabel(label);
        lblLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblLabel.setForeground(new Color(100, 116, 139));

        JLabel lblValue = new JLabel(value);
        lblValue.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblValue.setForeground(new Color(30, 58, 138));

        panel.add(lblLabel, BorderLayout.NORTH);
        panel.add(lblValue, BorderLayout.CENTER);

        return panel;
    }

    private void loadData() {
        tableModel.setRowCount(0);

        String idUjian = ujian.getIdUjian();
        System.out.println("=== LOAD DATA KOREKSI ESSAY ===");
        System.out.println("id_ujian: " + idUjian);

        for (Object[] user : DataAkademik.DATABASE_USER) {
            String nisn       = (String) user[0];
            String nama       = (String) user[2];
            String role       = (String) user[3];
            String paketSiswa = (String) user[4];

            if (!"Siswa".equals(role)) continue;

            boolean cocok = ujian.getPaket() != null
                    && paketSiswa != null
                    && ujian.getPaket().equalsIgnoreCase(paketSiswa);

            if (!cocok) continue;

            // Ambil nilai PG & nilai akhir dari DB
            int nilaiPG = UjianDAO.getSkorPG(idUjian, nisn);
            int nilaiAkhir = UjianDAO.getSkor(idUjian, nisn);
            String jawabanEssay = UjianDAO.getJawabanEssay(idUjian, nisn);

            String status;
            if (nilaiAkhir > 0) {
                status = "✅ Sudah dinilai (" + nilaiAkhir + ")";
            } else if (jawabanEssay != null && !jawabanEssay.isEmpty()) {
                status = "⏳ Perlu dinilai";
            } else {
                status = "❌ Belum mengerjakan";
            }

            String jawabanTampil = (jawabanEssay == null || jawabanEssay.isEmpty()) ? "-" : jawabanEssay;

            // Kolom: No, NISN, Nama, NilaiPG, JawabanEssay, NilaiEssay, NilaiAkhir, Status
            tableModel.addRow(new Object[]{
                tableModel.getRowCount() + 1,
                nisn,
                nama,
                nilaiPG,              // ← Nilai PG (readonly)
                jawabanTampil,
                "",                   // ← Nilai Essay (editable, kosong dulu)
                (nilaiAkhir > 0) ? nilaiAkhir : "",   // ← Nilai Akhir (readonly)
                status
            });
        }
    }

    private void showFullJawaban(String jawaban, String namaSiswa) {
        JDialog dialog = new JDialog(this, "Jawaban Essay - " + namaSiswa, true);
        dialog.setSize(600, 500);
        dialog.setLocationRelativeTo(this);

        JTextArea textArea = new JTextArea(jawaban);
        textArea.setEditable(false);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 13));

        JScrollPane scroll = new JScrollPane(textArea);
        scroll.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton btnTutupDlg = new JButton("Tutup");
        btnTutupDlg.addActionListener(e -> dialog.dispose());

        JPanel panelBtn = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelBtn.add(btnTutupDlg);

        dialog.setLayout(new BorderLayout());
        dialog.add(scroll, BorderLayout.CENTER);
        dialog.add(panelBtn, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void simpanSemuaNilai() {
        int updated = 0;
        int gagal = 0;
        String idUjian = ujian.getIdUjian();

        System.out.println("=== SIMPAN NILAI KOREKSI ===");

        for (int i = 0; i < tableModel.getRowCount(); i++) {
            String nisn = (String) tableModel.getValueAt(i, 1);
            String nama = (String) tableModel.getValueAt(i, 2);

            // Kolom 5 = Nilai Essay (editable)
            Object nilaiEssayObj = tableModel.getValueAt(i, 5);

            if (nilaiEssayObj == null || nilaiEssayObj.toString().trim().isEmpty()) {
                System.out.println("  SKIP " + nama + " (nilai essay kosong)");
                continue;
            }

            try {
                int nilaiEssay = Integer.parseInt(nilaiEssayObj.toString().trim());
                if (nilaiEssay < 0 || nilaiEssay > 100) {
                    JOptionPane.showMessageDialog(this,
                        "Nilai essay untuk " + nama + " harus antara 0-100!",
                        "Validasi Gagal", JOptionPane.WARNING_MESSAGE);
                    gagal++;
                    continue;
                }

                // Ambil nilai PG dari DB
                int nilaiPG = UjianDAO.getSkorPG(idUjian, nisn);

                // Hitung nilai akhir
                int nilaiAkhir;
                if (nilaiPG > 0) {
                    nilaiAkhir = (int) Math.round((nilaiPG * 0.4) + (nilaiEssay * 0.6));
                    System.out.println("  " + nama + ": PG=" + nilaiPG
                        + " Essay=" + nilaiEssay + " -> Final=" + nilaiAkhir);
                } else {
                    nilaiAkhir = nilaiEssay;
                    System.out.println("  " + nama + ": Pure=" + nilaiEssay);
                }

                // Simpan nilai akhir
                UjianDAO.simpanSkor(idUjian, nisn, nilaiAkhir);

                updated++;
                // Update kolom 6 (Nilai Akhir) dan 7 (Status)
                tableModel.setValueAt(nilaiAkhir, i, 6);
                tableModel.setValueAt("✅ Sudah dinilai (" + nilaiAkhir + ")", i, 7);

            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                    "Nilai essay untuk " + nama + " harus berupa angka!",
                    "Validasi Gagal", JOptionPane.WARNING_MESSAGE);
                gagal++;
            }
        }

        if (updated > 0) {
            JOptionPane.showMessageDialog(this,
                "✅ Berhasil menyimpan " + updated + " nilai!" +
                (gagal > 0 ? "\n⚠️ " + gagal + " gagal" : ""),
                "Sukses", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this,
                "Tidak ada nilai yang disimpan.\n" +
                "Pastikan kolom Nilai Essay sudah diisi.",
                "Info", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    public JButton getBtnSimpanSemua() { return btnSimpanSemua; }
    public JButton getBtnTutup() { return btnTutup; }
}