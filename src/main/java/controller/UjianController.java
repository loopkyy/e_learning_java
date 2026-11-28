package controller;

import javax.swing.table.DefaultTableModel;
import model.UjianModel;
import model.SesiLogin;
import view.DashboardSiswaView;
import view.ModalUjianView;
import javax.swing.JOptionPane;
import java.awt.FlowLayout;
import java.util.Date;
import java.text.SimpleDateFormat;
import javax.swing.Timer;
import java.util.List;
import java.util.ArrayList;
import dao.UjianDAO;

public class UjianController {

    private DashboardSiswaView view;
    private String tipeAktif = "UTS";
    private SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");
    private Timer timerRefresh;

    public UjianController(DashboardSiswaView view) {
        this.view = view;
        initController();
        tampilkanDataUjian();

        timerRefresh = new Timer(5000, e -> tampilkanDataUjian());
        timerRefresh.start();
    }

    private void initController() {
        view.btnUts.addActionListener(e -> {
            view.btnUts.setSelected(true);
            view.btnUas.setSelected(false);
            tipeAktif = "UTS";
            tampilkanDataUjian();
            clearPanelBawah();
        });

        view.btnUas.addActionListener(e -> {
            view.btnUas.setSelected(true);
            view.btnUts.setSelected(false);
            tipeAktif = "UAS";
            tampilkanDataUjian();
            clearPanelBawah();
        });

        view.tableUjian.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) ubahPanelAksiBawah();
        });
    }

    private void tampilkanDataUjian() {
        DefaultTableModel modelTabel = new DefaultTableModel(
            new String[]{"Mata Pelajaran", "Periode Ujian", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        long skrgMs = System.currentTimeMillis();

        for (UjianModel u : UjianDAO.getAll()) {
            if (!u.getTipe().equalsIgnoreCase(tipeAktif)) continue;
            if (!u.getPaket().equalsIgnoreCase(SesiLogin.TINGKAT_AKTIF)) continue;

            // FIX: cek dari ujian_hasil, bukan skor > 0
            boolean sudahNgerjain = UjianDAO.sudahMengerjakan(u.getIdUjian(), SesiLogin.USERNAME_AKTIF);

            long mulaiMs = u.getTanggalMulai().getTime();
            long tutupMs = u.getTanggalTutup().getTime();

            String statusTampil;
            if (sudahNgerjain) {
                statusTampil = "✅ Selesai";
            } else if (skrgMs > tutupMs) {
                statusTampil = "⏰ Ditutup";
            } else if (skrgMs < mulaiMs) {
                statusTampil = "⏳ Belum Tersedia";
            } else {
                statusTampil = "🟢 Tersedia";
            }

            String periode = u.getTanggalWaktuStr() + " - " + sdf.format(u.getTanggalTutup());
            modelTabel.addRow(new Object[]{u.getMapel(), periode, statusTampil});
        }
        view.tableUjian.setModel(modelTabel);

        // Renderer merah untuk "Ditutup"
        view.tableUjian.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(javax.swing.JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                java.awt.Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                Object statusObj = table.getValueAt(row, 2);
                if (statusObj != null && statusObj.toString().contains("Ditutup")) {
                    if (!isSelected) {
                        c.setForeground(java.awt.Color.RED);
                        c.setFont(c.getFont().deriveFont(java.awt.Font.BOLD));
                    }
                } else if (isSelected) {
                    c.setForeground(table.getSelectionForeground());
                } else {
                    c.setForeground(table.getForeground());
                }
                return c;
            }
        });
    }

    private void ubahPanelAksiBawah() {
        int baris = view.tableUjian.getSelectedRow();
        if (baris == -1) return;

        String mapel = view.tableUjian.getValueAt(baris, 0).toString();
        String status = view.tableUjian.getValueAt(baris, 2).toString();

        clearPanelBawah();
        view.panelAksiUjian.setLayout(new FlowLayout(FlowLayout.CENTER));

        if (status.contains("Selesai") || status.contains("Ditutup") || status.contains("Belum Tersedia")) {
            view.panelAksiUjian.add(new javax.swing.JLabel("⛔ Ujian " + status + ". Akses tidak tersedia."));
        } else {
            javax.swing.JButton btnKerjakan = new javax.swing.JButton("📝 Kerjakan Ujian Sekarang");
            btnKerjakan.putClientProperty("FlatLaf.style", "background: #16A34A; foreground: #FFFFFF; font: bold 14 SansSerif; arc: 10;");

            btnKerjakan.addActionListener(evt -> {
                UjianModel ujianDipilih = null;
                for (UjianModel u : UjianDAO.getAll()) {
                    if (u.getMapel().equalsIgnoreCase(mapel)
                            && u.getTipe().equalsIgnoreCase(tipeAktif)
                            && u.getPaket().equalsIgnoreCase(SesiLogin.TINGKAT_AKTIF)) {
                        ujianDipilih = u;
                        break;
                    }
                }

                if (ujianDipilih == null) return;
                final UjianModel targetUjian = ujianDipilih;
                final String idUjian = targetUjian.getIdUjian();

                // FIX: GUARD — cek sudah mengerjakan
                if (UjianDAO.sudahMengerjakan(idUjian, SesiLogin.USERNAME_AKTIF)) {
                    JOptionPane.showMessageDialog(view,
                        "✅ Anda sudah mengerjakan ujian ini!\nTidak bisa mengerjakan ulang.",
                        "Sudah Mengerjakan", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                long skrgMs = System.currentTimeMillis();
                if (skrgMs < targetUjian.getTanggalMulai().getTime()) {
                    JOptionPane.showMessageDialog(view, "⏳ Ujian belum dimulai!");
                } else if (skrgMs > targetUjian.getTanggalTutup().getTime()) {
                    JOptionPane.showMessageDialog(view, "🚫 Waktu ujian sudah berakhir!");
                } else {
                    // HITUNG DURASI DARI SELISIH
                    long selisihMs = targetUjian.getTanggalTutup().getTime() - targetUjian.getTanggalMulai().getTime();
                    long selisihMenit = selisihMs / (1000 * 60);
                    if (selisihMenit <= 0) selisihMenit = 30;
                    String durasiOtomatis = selisihMenit + " Menit";

                    ModalUjianView modal = new ModalUjianView(
                        (java.awt.Frame) javax.swing.SwingUtilities.getWindowAncestor(view),
                        true,
                        mapel,
                        targetUjian.getListSoal(),
                        durasiOtomatis,
                        targetUjian
                    );

                    modal.getBtnKirimJawaban().addActionListener(e -> {
                        List<String> jawabanSiswa = modal.getJawabanSiswa();
                        List<String[]> listSoal = targetUjian.getListSoal();

                        for (int i = 0; i < jawabanSiswa.size(); i++) {
                            if (jawabanSiswa.get(i).trim().isEmpty()) {
                                JOptionPane.showMessageDialog(modal, "⚠️ Masih ada soal nomor " + (i + 1) + " yang belum diisi!");
                                return;
                            }
                        }

                        int totalPG = 0;
                        int benarPG = 0;
                        StringBuilder jawabanEssay = new StringBuilder();

                        for (int i = 0; i < listSoal.size(); i++) {
                            String[] soal = listSoal.get(i);
                            String jawaban = jawabanSiswa.get(i);

                            boolean isEssay = (soal.length == 1);
                            if (!isEssay && soal.length >= 5) {
                                boolean semuaPilihanKosong =
                                    (soal[1] == null || soal[1].trim().isEmpty()) &&
                                    (soal[2] == null || soal[2].trim().isEmpty()) &&
                                    (soal[3] == null || soal[3].trim().isEmpty()) &&
                                    (soal[4] == null || soal[4].trim().isEmpty());
                                if (semuaPilihanKosong) isEssay = true;
                            }

                            if (isEssay) {
                                jawabanEssay.append("ESSAY_").append(i + 1).append(": ").append(jawaban).append("\n");
                            } else {
                                totalPG++;
                                String kunci = soal[5].replace("[KUNCI] ", "").trim();
                                if (jawaban.equalsIgnoreCase(kunci)) {
                                    benarPG++;
                                }
                            }
                        }

                        int nilaiPG = totalPG > 0 ? (benarPG * 100) / totalPG : 0;

                        if (jawabanEssay.length() > 0) {
                            UjianDAO.simpanJawabanEssay(idUjian, SesiLogin.USERNAME_AKTIF, jawabanEssay.toString());
                            UjianDAO.simpanSkorPG(idUjian, SesiLogin.USERNAME_AKTIF, nilaiPG);
                            UjianDAO.simpanSkor(idUjian, SesiLogin.USERNAME_AKTIF, 0);
                        } else {
                            UjianDAO.simpanSkor(idUjian, SesiLogin.USERNAME_AKTIF, nilaiPG);
                        }

                        modal.matikanMesinTimer();
                        modal.dispose();

                        JOptionPane.showMessageDialog(view, "🎉 Ujian selesai!\n" +
                            "Nilai PG: " + nilaiPG + "\n" +
                            "Jawaban Essay akan dinilai oleh guru.");
                        tampilkanDataUjian();
                        clearPanelBawah();
                    });
                    modal.setVisible(true);
                }
            });
            view.panelAksiUjian.add(btnKerjakan);
        }
        view.panelAksiUjian.revalidate();
        view.panelAksiUjian.repaint();
    }

    private void clearPanelBawah() {
        view.panelAksiUjian.removeAll();
        view.panelAksiUjian.revalidate();
        view.panelAksiUjian.repaint();
    }
}